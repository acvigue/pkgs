import Foundation
import AVFoundation
import Capacitor

@objc public class SpeechSynthesis: NSObject {
    private let plugin: SpeechSynthesisPlugin

    private var activeUtteranceCount: Int = 0
    private var activeUtteranceId: String?
    private var previousAudioSessionCategory: AVAudioSession.Category?
    private var previousAudioSessionMode: AVAudioSession.Mode?
    private var previousAudioSessionCategoryOptions: AVAudioSession.CategoryOptions?
    private var synthesizer: AVSpeechSynthesizer?
    private var utteranceIdMap = [AVSpeechUtterance: String]()
    private var utteranceIdQueue = Queue<String>()

    init(plugin: SpeechSynthesisPlugin) {
        self.plugin = plugin
    }

    @objc public func activateAudioSession(_ options: ActivateAudioSessionOptions, completion: @escaping (_ error: Error?) -> Void) {
        DispatchQueue.global(qos: .userInitiated).async {
            do {
                try AVAudioSession.sharedInstance().setCategory(options.category, mode: .default, options: .duckOthers)
                try AVAudioSession.sharedInstance().setActive(true)
                completion(nil)
            } catch {
                completion(error)
            }
        }
    }

    @objc public func cancel(completion: @escaping (_ error: Error?) -> Void) {
        synthesizer?.stopSpeaking(at: .immediate)
        // Reset audio session when cancelling all utterances
        activeUtteranceCount = 0
        deactivateAudioSessionForUtterance()
        completion(nil)
    }

    @objc public func deactivateAudioSession(completion: @escaping (_ error: Error?) -> Void) {
        DispatchQueue.global(qos: .userInitiated).async {
            do {
                try AVAudioSession.sharedInstance().setActive(false)
                completion(nil)
            } catch {
                completion(error)
            }
        }
    }

    @objc public func getLanguages(completion: @escaping (_ result: GetLanguagesResult?, _ error: Error?) -> Void) {
        let voices = AVSpeechSynthesisVoice.speechVoices()
        let languages = Set(voices.map { $0.language })
        let result = GetLanguagesResult(languages: languages)
        completion(result, nil)
    }

    @objc public func getVoices(completion: @escaping (_ result: GetVoicesResult?, _ error: Error?) -> Void) {
        let voices = AVSpeechSynthesisVoice.speechVoices()
        let result = GetVoicesResult(voices: voices)
        completion(result, nil)
    }

    @objc public func initialize(completion: @escaping (_ error: Error?) -> Void) {
        synthesizer = AVSpeechSynthesizer()
        synthesizer?.delegate = self
        completion(nil)
    }

    @objc public func isAvailable(completion: @escaping (_ result: IsAvailableResult?, _ error: Error?) -> Void) {
        let result = IsAvailableResult(isAvailable: true)
        completion(result, nil)
    }

    @objc public func isInitialized() -> Bool {
        return synthesizer != nil
    }

    @objc public func isSpeaking(completion: @escaping (_ result: IsSpeakingResult?, _ error: Error?) -> Void) {
        let speaking = synthesizer?.isSpeaking ?? false
        let result = IsSpeakingResult(isSpeaking: speaking)
        completion(result, nil)
    }

    @objc public func isLanguageAvailable(_ options: IsLanguageAvailableOptions, completion: @escaping (_ result: IsLanguageAvailableResult?, _ error: Error?) -> Void) {
        let voice = AVSpeechSynthesisVoice(language: options.language)
        let result = IsLanguageAvailableResult(isAvailable: voice != nil)
        completion(result, nil)
    }

    @objc public func isVoiceAvailable(_ options: IsVoiceAvailableOptions, completion: @escaping (_ result: IsVoiceAvailableResult?, _ error: Error?) -> Void) {
        let voice = AVSpeechSynthesisVoice(identifier: options.voiceId)
        let result = IsVoiceAvailableResult(isAvailable: voice != nil)
        completion(result, nil)
    }

    @objc public func pause(completion: @escaping (Error?) -> Void) {
        synthesizer?.pauseSpeaking(at: .immediate)
        completion(nil)
    }

    @objc public func resume(completion: @escaping (Error?) -> Void) {
        synthesizer?.continueSpeaking()
        completion(nil)
    }

    @objc public func speak(_ options: SpeakOptions, completion: @escaping (_ result: SpeakResult?, _ error: Error?) -> Void) {
        let utterance = createUtteranceInstance(options)
        let utteranceId = UUID().uuidString
        utteranceIdMap[utterance] = utteranceId

        if options.queueStrategy == QueueStrategy.flush {
            synthesizer?.stopSpeaking(at: .immediate)
            // Reset utterance count when flushing
            activeUtteranceCount = 0
        }

        do {
            try activateAudioSessionForUtterance(options.audioSessionCategory)
        } catch {
            completion(nil, CustomError.sessionActivationFailed)
            return
        }
        synthesizer?.speak(utterance)

        let result = SpeakResult(utteranceId: utteranceId)
        completion(result, nil)
    }

    @objc public func synthesizeToFile(_ options: SynthesizeToFileOptions, completion: @escaping (_ result: SynthesizeToFileResult?, _ error: Error?) -> Void) {
        let utterance = createUtteranceInstance(options)
        let utteranceId = UUID().uuidString
        utteranceIdMap[utterance] = utteranceId

        if options.queueStrategy == QueueStrategy.flush {
            synthesizer?.stopSpeaking(at: .immediate)
        }

        let fileName = String(Int(NSDate().timeIntervalSince1970 * 1000.0)) + ".wav"
        let filePath = NSTemporaryDirectory() + fileName
        let fileUrl = URL.init(fileURLWithPath: filePath)

        var output: AVAudioFile?
        synthesizer?.write(utterance) { (buffer: AVAudioBuffer) in
            do {
                guard let pcmBuffer = buffer as? AVAudioPCMBuffer else {
                    return
                }
                if pcmBuffer.frameLength != 0 {
                    if output == nil {
                        output = try AVAudioFile(
                            forWriting: fileUrl,
                            settings: pcmBuffer.format.settings,
                            commonFormat: .pcmFormatInt16,
                            interleaved: false)
                    }
                    try output?.write(from: pcmBuffer)
                }
            } catch {
                let event = ErrorEvent(message: error.localizedDescription, utteranceId: utteranceId)
                self.plugin.notifyErrorListeners(event)
            }
        }

        let result = SynthesizeToFileResult(path: filePath, utteranceId: utteranceId)
        completion(result, nil)
    }

    private func activateAudioSessionForUtterance(_ category: AudioSessionCategory) throws {
        // Only save and activate if this is the first utterance
        if activeUtteranceCount == 0 {
            // Save current audio session state
            previousAudioSessionCategory = AVAudioSession.sharedInstance().category
            previousAudioSessionMode = AVAudioSession.sharedInstance().mode
            previousAudioSessionCategoryOptions = AVAudioSession.sharedInstance().categoryOptions

            // Activate with new category
            let avCategory = category.toAVAudioSessionCategory()
            try AVAudioSession.sharedInstance().setCategory(avCategory, mode: .default, options: .duckOthers)
            try AVAudioSession.sharedInstance().setActive(true)
        }
        activeUtteranceCount += 1
    }

    /**
     * Adjusts the rate for a closer match to other platforms.
     */
    private func adjustRate(_ rate: Float) -> Float {
        let baseRate: Float = AVSpeechUtteranceDefaultSpeechRate
        if rate >= 1.0 {
            return (0.1 * rate) + (baseRate - 0.1)
        }
        return rate * baseRate
    }

    private func createUtteranceInstance(_ options: SpeakOptions) -> AVSpeechUtterance {
        let utterance = AVSpeechUtterance(string: options.text)
        if let language = options.language {
            utterance.voice = AVSpeechSynthesisVoice(language: language)
        }
        if let voiceId = options.voiceId {
            if let voice = getVoiceById(voiceId) {
                utterance.voice = voice
            }
        }
        utterance.pitchMultiplier = options.pitch
        utterance.rate = adjustRate(options.rate)
        utterance.volume = options.volume
        return utterance
    }

    private func deactivateAudioSessionForUtterance() {
        activeUtteranceCount = max(0, activeUtteranceCount - 1)

        // Only deactivate when all utterances are done
        if activeUtteranceCount == 0, let previousCategory = previousAudioSessionCategory {
            do {
                // Restore previous audio session state
                try AVAudioSession.sharedInstance().setCategory(
                    previousCategory,
                    mode: previousAudioSessionMode ?? .default,
                    options: previousAudioSessionCategoryOptions ?? []
                )
                try AVAudioSession.sharedInstance().setActive(false)

                // Clear saved state
                previousAudioSessionCategory = nil
                previousAudioSessionMode = nil
                previousAudioSessionCategoryOptions = nil
            } catch {
                // Log error but don't crash
                CAPLog.print("Failed to restore previous audio session state", error)
            }
        }
    }

    private func getVoiceById(_ id: String) -> AVSpeechSynthesisVoice? {
        return AVSpeechSynthesisVoice(identifier: id)
    }
}

extension SpeechSynthesis: AVSpeechSynthesizerDelegate {
    public func speechSynthesizer(_ synthesizer: AVSpeechSynthesizer, didCancel utterance: AVSpeechUtterance) {
        guard let utteranceId = utteranceIdMap[utterance] else {
            return
        }
        if utteranceId == activeUtteranceId {
            let event = EndEvent(utteranceId: utteranceId)
            plugin.notifyEndListeners(event)
            activeUtteranceId = nil
        }
        deactivateAudioSessionForUtterance()
    }

    public func speechSynthesizer(_ synthesizer: AVSpeechSynthesizer, didFinish utterance: AVSpeechUtterance) {
        guard let utteranceId = utteranceIdMap[utterance] else {
            return
        }
        let event = EndEvent(utteranceId: utteranceId)
        plugin.notifyEndListeners(event)
        activeUtteranceId = nil
        deactivateAudioSessionForUtterance()
    }

    public func speechSynthesizer(_ synthesizer: AVSpeechSynthesizer, didStart utterance: AVSpeechUtterance) {
        guard let utteranceId = utteranceIdMap[utterance] else {
            return
        }
        let event = StartEvent(utteranceId: utteranceId)
        plugin.notifyStartListeners(event)
        activeUtteranceId = utteranceId
    }

    public func speechSynthesizer(_ synthesizer: AVSpeechSynthesizer, willSpeakRangeOfSpeechString characterRange: NSRange, utterance: AVSpeechUtterance) {
        guard let utteranceId = utteranceIdMap[utterance] else {
            return
        }
        let range = Range(characterRange, in: utterance.speechString)!
        let word = String(utterance.speechString[range])
        let event = BoundaryEvent(endIndex: characterRange.upperBound, startIndex: characterRange.lowerBound, utteranceId: utteranceId, word: word)
        plugin.notifyBoundaryListeners(event)
    }
}
