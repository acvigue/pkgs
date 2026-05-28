import Foundation
import AVFAudio
import Speech
import Capacitor

@objc public class StartListeningOptions: NSObject {
    private var audioSessionCategory: AVAudioSession.Category
    private var audioSessionMode: AudioSessionMode
    private var contextualStrings: [String]?
    private var deactivateAudioSessionOnStop: Bool
    private let enableFormatting: Bool
    private var language: Locale
    private let requireOnDeviceRecognition: Bool
    private var silenceThreshold: Int
    private var taskHint: SFSpeechRecognitionTaskHint?
    private let useSpeechTranscriber: Bool

    init(call: CAPPluginCall) {
        self.audioSessionCategory = StartListeningOptions.getAudioSessionCategoryFromCall(call)
        if let audioSessionModeString = call.getString("audioSessionMode"),
           let audioSessionMode = AudioSessionMode(rawValue: audioSessionModeString) {
            self.audioSessionMode = audioSessionMode
        } else {
            self.audioSessionMode = .measurement
        }
        self.contextualStrings = call.getArray("contextualStrings", String.self)
        self.deactivateAudioSessionOnStop = call.getBool("deactivateAudioSessionOnStop") ?? true
        if let language = call.getString("language") {
            self.language = Locale(identifier: language)
        } else {
            self.language = Locale(identifier: Locale.preferredLanguages.first ?? Locale.current.identifier)
        }
        self.enableFormatting = call.getBool("enableFormatting") ?? false
        self.requireOnDeviceRecognition = call.getBool("requireOnDeviceRecognition") ?? false
        self.silenceThreshold = call.getInt("silenceThreshold") ?? 2000
        self.taskHint = StartListeningOptions.getTaskHintFromCall(call)
        self.useSpeechTranscriber = call.getBool("useSpeechTranscriber") ?? false
    }

    public func getContextualStrings() -> [String]? {
        return contextualStrings
    }

    public func getAudioSessionCategory() -> AVAudioSession.Category {
        return audioSessionCategory
    }

    public func getAudioSessionMode() -> AudioSessionMode {
        return audioSessionMode
    }

    public func getDeactivateAudioSessionOnStop() -> Bool {
        return deactivateAudioSessionOnStop
    }

    public func getEnableFormatting() -> Bool {
        return enableFormatting
    }

    public func getLanguage() -> Locale {
        return language
    }

    public func getRequireOnDeviceRecognition() -> Bool {
        return requireOnDeviceRecognition
    }

    public func getSilenceThreshold() -> Int {
        return silenceThreshold
    }

    public func getTaskHint() -> SFSpeechRecognitionTaskHint? {
        return taskHint
    }

    public func getUseSpeechTranscriber() -> Bool {
        return useSpeechTranscriber
    }

    private static func getAudioSessionCategoryFromCall(_ call: CAPPluginCall) -> AVAudioSession.Category {
        if let audioSessionCategory = call.getString("audioSessionCategory") {
            switch audioSessionCategory {
            case "PLAY_AND_RECORD":
                return .playAndRecord
            default:
                return .record
            }
        } else {
            return .record
        }
    }

    private static func getTaskHintFromCall(_ call: CAPPluginCall) -> SFSpeechRecognitionTaskHint? {
        if let taskHint = call.getString("taskHint") {
            switch taskHint {
            case "CONFIRMATION":
                return .confirmation
            case "DICTATION":
                return .dictation
            case "SEARCH":
                return .search
            case "UNSPECIFIED":
                return .unspecified
            default:
                return nil
            }
        }
        return nil
    }
}
