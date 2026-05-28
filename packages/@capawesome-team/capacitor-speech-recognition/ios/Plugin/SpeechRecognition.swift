import Foundation
import Capacitor
import Speech

@objc public class SpeechRecognition: NSObject {
    private let plugin: SpeechRecognitionPlugin

    private var audioEngine: AVAudioEngine?
    private var previousAudioSessionCategory: AVAudioSession.Category?
    private var previousAudioSessionCategoryOptions: AVAudioSession.CategoryOptions?
    private var previousAudioSessionMode: AVAudioSession.Mode?
    private var speechAudioBufferRecognitionRequest: SFSpeechAudioBufferRecognitionRequest?
    private var speechRecognitionTask: SFSpeechRecognitionTask?
    private var speechRecognition: SFSpeechRecognizer?
    private var speechTimerDispatchWorkItem: DispatchWorkItem?

    private var hasNotifiedFinalResult = false
    private var lastTranscriptionString: String?
    private var segmentResults: [String] = []
    private var usingSpeechTranscriber = false
    private var speechTranscriberTask: Task<Void, Error>?
    // Stored for proper cleanup in stopListening (iOS 26+ SpeechTranscriber path).
    // Typed as Any? because SpeechAnalyzer/AsyncStream.Continuation are only available on iOS 26+.
    private var speechAnalyzerInstance: Any?
    private var speechTranscriberInputContinuation: Any?

    init(plugin: SpeechRecognitionPlugin) {
        self.plugin = plugin
    }

    @objc public func getLanguages(completion: @escaping (_ result: GetLanguagesResult?, _ error: Error?) -> Void) {
        let languages = SFSpeechRecognizer.supportedLocales().map { $0.identifier }
        let result = GetLanguagesResult(languages: languages)
        completion(result, nil)
    }

    @objc public func getOnDeviceLanguages(completion: @escaping (_ result: GetOnDeviceLanguagesResult?, _ error: Error?) -> Void) {
        if #available(iOS 26, *) {
            Task {
                let supported = await SpeechTranscriber.supportedLocales
                let installed = await SpeechTranscriber.installedLocales
                let supportedLanguages = supported.map { $0.identifier }
                let installedLanguages = installed.map { $0.identifier }
                let result = GetOnDeviceLanguagesResult(installedLanguages: installedLanguages, supportedLanguages: supportedLanguages)
                completion(result, nil)
            }
        } else {
            completion(nil, CustomError.unavailable)
        }
    }

    @objc public func downloadOnDeviceLanguage(_ options: DownloadOnDeviceLanguageOptions, completion: @escaping (_ result: Result?, _ error: Error?, _ releaseCall: Bool) -> Void) {
        if #available(iOS 26, *) {
            Task {
                do {
                    let locale = Locale(identifier: options.getLanguage())
                    let transcriber = SpeechTranscriber(locale: locale, preset: .transcription)
                    if let downloader = try await AssetInventory.assetInstallationRequest(supporting: [transcriber]) {
                        let observation = downloader.progress.observe(\.fractionCompleted) { progress, _ in
                            let event = DownloadOnDeviceLanguageCallbackEvent(progress: progress.fractionCompleted, completed: false)
                            completion(event, nil, false)
                        }
                        defer {
                            observation.invalidate()
                        }
                        try await downloader.downloadAndInstall()
                    }
                    let event = DownloadOnDeviceLanguageCallbackEvent(progress: 1.0, completed: true)
                    completion(event, nil, true)
                } catch {
                    completion(nil, error, true)
                }
            }
        } else {
            completion(nil, CustomError.unavailable, true)
        }
    }

    @objc public func isAvailable(completion: @escaping (_ result: IsAvailableResult?, _ error: Error?) -> Void) {
        var isAvailable = false
        if let recognizer = SFSpeechRecognizer() {
            if recognizer.isAvailable {
                isAvailable = true
            }
        }
        let result = IsAvailableResult(isAvailable: isAvailable)
        completion(result, nil)
    }

    @objc public func isListening(completion: @escaping (_ result: IsListeningResult?, _ error: Error?) -> Void) {
        let isListening = audioEngine?.isRunning ?? false
        let result = IsListeningResult(isListening: isListening)
        completion(result, nil)
    }

    @objc public func startListening(_ options: StartListeningOptions, completion: @escaping (_ error: Error?) -> Void) {
        // Clear cache
        hasNotifiedFinalResult = false
        lastTranscriptionString = nil
        segmentResults = []
        usingSpeechTranscriber = false

        let useSpeechTranscriber = options.getUseSpeechTranscriber()
        if useSpeechTranscriber {
            if #available(iOS 26, *) {
                startListeningWithSpeechTranscriber(options, completion: completion)
            } else {
                completion(CustomError.unavailable)
            }
            return
        }

        startListeningWithSFSpeechRecognizer(options, completion: completion)
    }

    private func startListeningWithSFSpeechRecognizer(_ options: StartListeningOptions, completion: @escaping (_ error: Error?) -> Void) {
        Task {
            let audioSessionCategory = options.getAudioSessionCategory()
            let audioSessionMode = options.getAudioSessionMode().toAVAudioSessionMode()
            let contextualStrings = options.getContextualStrings()
            let deactivateAudioSessionOnStop = options.getDeactivateAudioSessionOnStop()
            let enableFormatting = options.getEnableFormatting()
            let language = options.getLanguage()
            let silenceThreshold = options.getSilenceThreshold()
            let taskHint = options.getTaskHint()

            // Stop listening if already listening
            await stopListening(deactivateAudioSession: deactivateAudioSessionOnStop)

            audioEngine = AVAudioEngine()
            speechRecognition = SFSpeechRecognizer(locale: language)

            let requireOnDeviceRecognition = options.getRequireOnDeviceRecognition()
            if requireOnDeviceRecognition && speechRecognition?.supportsOnDeviceRecognition != true {
                completion(CustomError.languageUnavailable)
                return
            }

            // Save the current audio session
            saveCurrentAudioSession()
            // Activate the audio session
            do {
                try AVAudioSession.sharedInstance().setCategory(audioSessionCategory, mode: audioSessionMode, options: .duckOthers)
                try AVAudioSession.sharedInstance().setActive(true)
            } catch {
                completion(CustomError.sessionActivationFailed)
                return
            }

            let inputNode = audioEngine!.inputNode
            let recordingFormat = inputNode.outputFormat(forBus: 0)

            speechAudioBufferRecognitionRequest = SFSpeechAudioBufferRecognitionRequest()
            if requireOnDeviceRecognition {
                speechAudioBufferRecognitionRequest?.requiresOnDeviceRecognition = true
            }
            if #available(iOS 16, *) {
                speechAudioBufferRecognitionRequest?.addsPunctuation = enableFormatting
            }
            speechAudioBufferRecognitionRequest?.shouldReportPartialResults = true
            if let taskHint = taskHint, let speechAudioBufferRecognitionRequest = speechAudioBufferRecognitionRequest {
                speechAudioBufferRecognitionRequest.taskHint = taskHint
            }
            if let contextualStrings = contextualStrings {
                speechAudioBufferRecognitionRequest?.contextualStrings = contextualStrings
            }

            speechRecognitionTask = speechRecognition?.recognitionTask(with: speechAudioBufferRecognitionRequest!) { result, error in
                if let error = error {
                    let event = ErrorEvent(message: error.localizedDescription)
                    self.plugin.notifyErrorListeners(event)
                }
                if let result = result {
                    // Skip empty transcriptions: the on-device recognizer may deliver
                    // an empty isFinal result after endAudio(), which would overwrite
                    // the last valid partial result.
                    let transcription = result.bestTranscription.formattedString
                    if !transcription.isEmpty {
                        // Detect segment reset: the on-device recognizer resets
                        // bestTranscription between speech segments instead of accumulating.
                        // If the new transcription doesn't extend the previous one,
                        // the previous was a completed segment that needs to be saved.
                        if let previous = self.lastTranscriptionString, !previous.isEmpty,
                           !transcription.hasPrefix(previous), !previous.hasPrefix(transcription) {
                            self.segmentResults.append(previous)
                        }
                        self.lastTranscriptionString = transcription
                    }

                    if result.isFinal {
                        // Stop listening (which fires result and end events)
                        Task { await self.stopListening(deactivateAudioSession: deactivateAudioSessionOnStop) }
                    } else {
                        // Notify listeners
                        self.notifyPartialResultListeners()
                        // Restart the speech timer
                        self.restartSpeechTimer(silenceThreshold, deactivateAudioSession: deactivateAudioSessionOnStop)
                    }
                }
            }

            startAudioEngine(inputNode: inputNode, recordingFormat: recordingFormat, completion: completion)
        }
    }

    @available(iOS 26, *)
    private func startListeningWithSpeechTranscriber(_ options: StartListeningOptions, completion: @escaping (_ error: Error?) -> Void) {
        let audioSessionCategory = options.getAudioSessionCategory()
        let audioSessionMode = options.getAudioSessionMode().toAVAudioSessionMode()
        let deactivateAudioSessionOnStop = options.getDeactivateAudioSessionOnStop()
        let language = options.getLanguage()
        let silenceThreshold = options.getSilenceThreshold()

        speechTranscriberTask = Task {
            // Stop listening if already listening
            await stopListening(deactivateAudioSession: deactivateAudioSessionOnStop)

            usingSpeechTranscriber = true

            // Save the current audio session
            saveCurrentAudioSession()
            // Activate the audio session
            do {
                try AVAudioSession.sharedInstance().setCategory(audioSessionCategory, mode: audioSessionMode, options: .duckOthers)
                try AVAudioSession.sharedInstance().setActive(true)
            } catch {
                completion(CustomError.sessionActivationFailed)
                return
            }

            audioEngine = AVAudioEngine()
            do {
                let transcriber = SpeechTranscriber(locale: language, preset: .progressiveTranscription)
                let analyzer = SpeechAnalyzer(modules: [transcriber])
                self.speechAnalyzerInstance = analyzer
                guard let analyzerFormat = await SpeechAnalyzer.bestAvailableAudioFormat(compatibleWith: [transcriber]) else {
                    await MainActor.run {
                        completion(CustomError.unavailable)
                    }
                    return
                }

                let (inputStream, inputContinuation) = AsyncStream<AnalyzerInput>.makeStream()
                self.speechTranscriberInputContinuation = inputContinuation

                let inputNode = self.audioEngine!.inputNode
                let micFormat = inputNode.outputFormat(forBus: 0)
                let converter = AVAudioConverter(from: micFormat, to: analyzerFormat)

                inputNode.installTap(onBus: 0, bufferSize: 4096, format: micFormat) { buffer, _ in
                    // Convert audio buffer to analyzer format
                    if let converter = converter {
                        let frameCount = AVAudioFrameCount(
                            Double(buffer.frameLength) * analyzerFormat.sampleRate / micFormat.sampleRate
                        )
                        if let convertedBuffer = AVAudioPCMBuffer(pcmFormat: analyzerFormat, frameCapacity: frameCount) {
                            var error: NSError?
                            converter.convert(to: convertedBuffer, error: &error) { _, outStatus in
                                outStatus.pointee = .haveData
                                return buffer
                            }
                            if error == nil {
                                inputContinuation.yield(AnalyzerInput(buffer: convertedBuffer))
                            }
                        }
                    }

                    self.notifySoundLevel(buffer: buffer)
                }

                self.audioEngine!.prepare()
                try self.audioEngine!.start()

                // Start consuming results before starting analyzer
                let resultsTask = Task {
                    for try await result in transcriber.results {
                        // SpeechTranscriber may deliver buffered results after stopListening
                        // has already fired the final result and end events. Without this guard,
                        // partial result events would leak after the end event.
                        guard !self.hasNotifiedFinalResult else { break }
                        let transcription = String(result.text.characters)
                        if !transcription.isEmpty {
                            if let previous = self.lastTranscriptionString, !previous.isEmpty,
                               !transcription.hasPrefix(previous), !previous.hasPrefix(transcription) {
                                self.segmentResults.append(previous)
                            }
                            self.lastTranscriptionString = transcription
                        }
                        if result.isFinal {
                            await self.stopListening(deactivateAudioSession: deactivateAudioSessionOnStop)
                        } else {
                            self.notifyPartialResultListeners()
                            self.restartSpeechTimer(silenceThreshold, deactivateAudioSession: deactivateAudioSessionOnStop)
                        }
                    }
                }

                try await analyzer.start(inputSequence: inputStream)

                // Notify listeners
                await MainActor.run {
                    self.plugin.notifyStartListeners()
                    completion(nil)
                }

                // Wait for results task to finish
                try await resultsTask.value
            } catch {
                if !Task.isCancelled {
                    let event = ErrorEvent(message: error.localizedDescription)
                    self.plugin.notifyErrorListeners(event)
                }
            }
        }
    }

    @objc public func stopListening(_ options: StopListeningOptions, completion: @escaping (_ error: Error?) -> Void) {
        let deactivateAudioSession = options.getDeactivateAudioSession()

        Task {
            await stopListening(deactivateAudioSession: deactivateAudioSession)
            completion(nil)
        }
    }

    private func buildFullTranscription() -> String? {
        var parts = segmentResults
        if let last = lastTranscriptionString {
            parts.append(last)
        }
        let fullText = parts.joined(separator: " ")
        return fullText.isEmpty ? nil : fullText
    }

    private func notifyPartialResultListeners() {
        if let fullText = buildFullTranscription() {
            let event = PartialResultEvent(result: fullText)
            plugin.notifyPartialResultListeners(event)
        }
    }

    private func notifyResultListeners() {
        if let fullText = buildFullTranscription() {
            let event = ResultEvent(result: fullText)
            plugin.notifyResultListeners(event)
        }
    }

    private func startAudioEngine(inputNode: AVAudioNode, recordingFormat: AVAudioFormat, completion: @escaping (_ error: Error?) -> Void) {
        inputNode.installTap(onBus: 0, bufferSize: 1024, format: recordingFormat) { buffer, _ in
            self.speechAudioBufferRecognitionRequest?.append(buffer)
            self.notifySoundLevel(buffer: buffer)
        }

        audioEngine!.prepare()
        do {
            try audioEngine!.start()
            plugin.notifyStartListeners()
            completion(nil)
        } catch {
            completion(error)
        }
    }

    private func notifySoundLevel(buffer: AVAudioPCMBuffer) {
        let channelData = buffer.floatChannelData?[0]
        let frameLength = Int(buffer.frameLength)
        var sum: Float = 0
        if let channelData = channelData {
            for i in 0..<frameLength {
                sum += channelData[i] * channelData[i]
            }
        }
        let rms = sqrt(sum / Float(frameLength))
        let rmsDb = 20 * log10(rms + 1e-10)
        let clampedRmsDb = max(-90.0, min(-20.0, Double(rmsDb.isFinite ? rmsDb : -90.0)))
        let normalizedValue = ((clampedRmsDb + 90.0) / 70.0) * 100.0
        let level = Int(normalizedValue.rounded())
        let event = SoundLevelEvent(level: level)
        plugin.notifySoundLevelListeners(event)
    }

    private func restartSpeechTimer(_ threshold: Int, deactivateAudioSession: Bool) {
        stopSpeechTimer()
        startSpeechTimer(threshold, deactivateAudioSession: deactivateAudioSession)
    }

    private func restorePreviousAudioSession() {
        if let previousAudioSessionCategory = previousAudioSessionCategory,
           let previousAudioSessionCategoryOptions = previousAudioSessionCategoryOptions,
           let previousAudioSessionMode = previousAudioSessionMode {
            try? AVAudioSession.sharedInstance().setCategory(previousAudioSessionCategory, mode: previousAudioSessionMode, options: previousAudioSessionCategoryOptions)
        }
    }

    private func saveCurrentAudioSession() {
        previousAudioSessionCategory = AVAudioSession.sharedInstance().category
        previousAudioSessionCategoryOptions = AVAudioSession.sharedInstance().categoryOptions
        previousAudioSessionMode = AVAudioSession.sharedInstance().mode
    }

    private func startSpeechTimer(_ threshold: Int, deactivateAudioSession: Bool) {
        stopSpeechTimer()
        speechTimerDispatchWorkItem = DispatchWorkItem { [weak self] in
            Task { await self?.stopListening(deactivateAudioSession: deactivateAudioSession) }
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + DispatchTimeInterval.milliseconds(threshold), execute: speechTimerDispatchWorkItem!)
    }

    private func stopListening(deactivateAudioSession: Bool) async {
        // Stop the speech timer
        stopSpeechTimer()
        // Stop the SpeechTranscriber (iOS 26+)
        if #available(iOS 26, *) {
            if let continuation = speechTranscriberInputContinuation as? AsyncStream<AnalyzerInput>.Continuation {
                continuation.finish()
            }
            speechTranscriberInputContinuation = nil
            if let analyzer = speechAnalyzerInstance as? SpeechAnalyzer {
                await analyzer.cancelAndFinishNow()
            }
            speechAnalyzerInstance = nil
        }
        speechTranscriberTask?.cancel()
        speechTranscriberTask = nil
        // End the recognition request
        speechAudioBufferRecognitionRequest?.endAudio()
        speechAudioBufferRecognitionRequest = nil
        // Stop the audio engine
        if let audioEngine = audioEngine {
            if audioEngine.isRunning {
                audioEngine.stop()
            }
            audioEngine.inputNode.removeTap(onBus: 0)
            // Notify listeners
            if !hasNotifiedFinalResult {
                hasNotifiedFinalResult = true
                notifyResultListeners()
            }
            plugin.notifyEndListeners()
        }
        audioEngine = nil
        // Restore the previous audio session
        restorePreviousAudioSession()
        // Deactivate the audio session
        if deactivateAudioSession {
            try? AVAudioSession.sharedInstance().setActive(false)
        }
    }

    private func stopSpeechTimer() {
        speechTimerDispatchWorkItem?.cancel()
    }
}
