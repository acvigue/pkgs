import Foundation
import Capacitor
import AVFoundation
import QuartzCore

@objc public class AudioRecorder: NSObject {
    private var accumulatedTime: Double = 0.0
    private var audioRecorder: AVAudioRecorder?
    private var autoResumeAfterInterruption: Bool = false
    private let cachesDirectoryUrl = FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask).first
    private let plugin: AudioRecorderPlugin
    private var previousAudioSessionCategory: AVAudioSession.Category?
    private var previousAudioSessionCategoryOptions: AVAudioSession.CategoryOptions?
    private var previousAudioSessionMode: AVAudioSession.Mode?
    private var recordingStatus: RecordingStatus = .inactive
    private var startTime: Double?
    private var wasPausedByInterruption: Bool = false

    init(plugin: AudioRecorderPlugin) {
        self.plugin = plugin

        super.init()

        let nc = NotificationCenter.default
        nc.addObserver(self, selector: #selector(handleInterruption), name: AVAudioSession.interruptionNotification, object: nil)
    }

    deinit {
        let nc = NotificationCenter.default
        nc.removeObserver(self, name: AVAudioSession.interruptionNotification, object: nil)
    }

    @objc public func cancelRecording(completion: @escaping (_ error: Error?) -> Void) {
        wasPausedByInterruption = false
        cancelRecording()
        completion(nil)
    }

    @objc public func getRecordingStatus(completion: @escaping (_ result: GetRecordingStatusResult?, _ error: Error?) -> Void) {
        let result = GetRecordingStatusResult(status: recordingStatus)
        completion(result, nil)
    }

    @objc public func pauseRecording(completion: @escaping (_ error: Error?) -> Void) {
        wasPausedByInterruption = false
        pauseRecording()
        completion(nil)
    }

    @objc public func resumeRecording(completion: @escaping (_ error: Error?) -> Void) {
        wasPausedByInterruption = false
        resumeRecording()
        completion(nil)
    }

    @objc public func startRecording(_ options: StartRecordingOptions, completion: @escaping (_ error: Error?) -> Void) {
        if recordingStatus != .inactive {
            cancelRecording()
        }

        let settings = [
            AVFormatIDKey: Int(kAudioFormatMPEG4AAC),
            AVEncoderBitRateKey: options.bitRate,
            AVSampleRateKey: options.sampleRate,
            AVNumberOfChannelsKey: 1
        ]

        let audioFilename: URL
        if let uri = options.uri {
            let path = uri.replacingOccurrences(of: "file://", with: "")
            audioFilename = URL(fileURLWithPath: path)
        } else {
            // Check if the caches directory URL exists
            guard let cachesDirectoryUrl = cachesDirectoryUrl else {
                completion(CustomError.unknown)
                return
            }
            audioFilename = cachesDirectoryUrl.appendingPathComponent("\(UUID().uuidString).aac")
        }

        do {
            try FileManager.default.createDirectory(at: audioFilename.deletingLastPathComponent(), withIntermediateDirectories: true)
            audioRecorder = try AVAudioRecorder(url: audioFilename, settings: settings)
            audioRecorder?.delegate = self
            startRecording(options: options, completion: completion)
        } catch {
            completion(error)
        }
    }

    @objc public func stopRecording(completion: @escaping (_ result: StopRecordingResult?, _ error: Error?) -> Void) {
        if recordingStatus == .inactive {
            completion(nil, CustomError.recordingNotStarted)
            return
        }

        wasPausedByInterruption = false
        let url = stopRecording()

        if let url = url {
            let result = StopRecordingResult(uri: url.absoluteString, duration: accumulatedTime)
            completion(result, nil)
        }
    }

    private func cancelRecording() {
        _ = stopRecording(deleteRecording: true)
    }

    @objc func handleInterruption(notification: Notification) {
        guard let userInfo = notification.userInfo,
              let typeValue = userInfo[AVAudioSessionInterruptionTypeKey] as? UInt,
              let type = AVAudioSession.InterruptionType(rawValue: typeValue) else {
            return
        }

        switch type {
        case .began:
            pauseRecording()
            wasPausedByInterruption = true
        case .ended:
            guard wasPausedByInterruption else { return }
            wasPausedByInterruption = false
            guard autoResumeAfterInterruption else { return }
            guard let optionsValue = userInfo[AVAudioSessionInterruptionOptionKey] as? UInt else { return }
            let interruptionOptions = AVAudioSession.InterruptionOptions(rawValue: optionsValue)
            guard interruptionOptions.contains(.shouldResume) else { return }
            do {
                try AVAudioSession.sharedInstance().setActive(true)
            } catch {
                CAPLog.print("[", AudioRecorderPlugin.tag, "] ", error)
                return
            }
            resumeRecording()
        default: ()
        }
    }

    private func notifyRecordingErrorListeners(_ message: String) {
        let event = RecordingErrorEvent(message: message)
        plugin.notifyRecordingErrorListeners(event: event)
    }

    private func notifyRecordingPausedListeners() {
        plugin.notifyRecordingPausedListeners()
    }

    private func notifyRecordingResumedListeners() {
        plugin.notifyRecordingResumedListeners()
    }

    private func notifyRecordingStoppedListeners(_ audioRecorder: AVAudioRecorder) {
        if let startTime = startTime {
            accumulatedTime += (CACurrentMediaTime() - startTime)
            self.startTime = nil
        }

        let event = RecordingStoppedEvent(uri: audioRecorder.url.absoluteString, duration: accumulatedTime)
        plugin.notifyRecordingStoppedListeners(event: event)
    }

    private func pauseRecording() {
        audioRecorder?.pause()
        recordingStatus = .paused
        if let startTime = startTime {
            accumulatedTime += (CACurrentMediaTime() - startTime)
        }
        startTime = nil
        notifyRecordingPausedListeners()
    }

    private func restorePreviousAudioSession() {
        if let previousAudioSessionCategory = previousAudioSessionCategory,
           let previousAudioSessionCategoryOptions = previousAudioSessionCategoryOptions,
           let previousAudioSessionMode = previousAudioSessionMode {
            try? AVAudioSession.sharedInstance().setCategory(previousAudioSessionCategory, mode: previousAudioSessionMode, options: previousAudioSessionCategoryOptions)
        }
    }

    private func resumeRecording() {
        audioRecorder?.record()
        recordingStatus = .recording
        startTime = CACurrentMediaTime()
        notifyRecordingResumedListeners()
    }

    private func saveCurrentAudioSession() {
        previousAudioSessionCategory = AVAudioSession.sharedInstance().category
        previousAudioSessionCategoryOptions = AVAudioSession.sharedInstance().categoryOptions
        previousAudioSessionMode = AVAudioSession.sharedInstance().mode
    }

    private func startRecording(options: StartRecordingOptions, completion: @escaping (_ error: Error?) -> Void) {
        // Save the current audio session
        saveCurrentAudioSession()
        // Activate the audio session
        do {
            let sessionMode = options.audioSessionMode.toAVAudioSessionMode()
            try AVAudioSession.sharedInstance().setCategory(.playAndRecord, mode: sessionMode, options: options.audioSessionCategoryOptions)
            try AVAudioSession.sharedInstance().setActive(true)
        } catch {
            CAPLog.print("[", AudioRecorderPlugin.tag, "] ", error)
            completion(CustomError.sessionActivationFailed)
            return
        }
        // Start recording
        autoResumeAfterInterruption = options.autoResumeAfterInterruption
        wasPausedByInterruption = false
        audioRecorder?.record()
        recordingStatus = .recording
        accumulatedTime = 0
        startTime = CACurrentMediaTime()
        completion(nil)
    }

    private func stopRecording(deleteRecording: Bool = false) -> URL? {
        wasPausedByInterruption = false
        // Stop recording
        audioRecorder?.stop()
        // Check if the recording should be deleted
        var url: URL?
        if deleteRecording {
            // Delete the recorded audio
            audioRecorder?.deleteRecording()
        } else {
            // Save the URL of the recorded audio
            url = audioRecorder?.url
        }
        audioRecorder = nil
        // Update the recording status
        recordingStatus = .inactive
        // Restore the previous audio session
        restorePreviousAudioSession()

        if let startTime = startTime {
            accumulatedTime += (CACurrentMediaTime() - startTime)
            self.startTime = nil
        }

        // Return the URL of the recorded audio
        return url
    }
}

extension AudioRecorder: AVAudioRecorderDelegate {
    public func audioRecorderEncodeErrorDidOccur(_ recorder: AVAudioRecorder, error: Error?) {
        notifyRecordingErrorListeners(error?.localizedDescription ?? CustomError.unknown.localizedDescription)
    }

    public func audioRecorderDidFinishRecording(_ recorder: AVAudioRecorder, successfully flag: Bool) {
        if flag {
            notifyRecordingStoppedListeners(recorder)
        } else {
            notifyRecordingErrorListeners(CustomError.unknown.localizedDescription)
        }
    }
}
