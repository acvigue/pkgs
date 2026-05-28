import Capacitor
import AVFAudio

@objc public class StartRecordingOptions: NSObject {
    let audioSessionCategoryOptions: AVAudioSession.CategoryOptions
    let audioSessionMode: AudioSessionMode
    let autoResumeAfterInterruption: Bool
    let bitRate: Int
    let sampleRate: Int
    let uri: String?

    init(_ call: CAPPluginCall) {
        self.audioSessionCategoryOptions = StartRecordingOptions.getCategoryOptionsFromCall(call)
        if let audioSessionModeString = call.getString("audioSessionMode"),
           let audioSessionMode = AudioSessionMode(rawValue: audioSessionModeString) {
            self.audioSessionMode = audioSessionMode
        } else {
            self.audioSessionMode = .default
        }
        self.autoResumeAfterInterruption = call.getBool("autoResumeAfterInterruption") ?? false
        self.bitRate = call.getInt("bitRate") ?? 192000
        self.sampleRate = call.getInt("sampleRate") ?? 44100
        self.uri = call.getString("uri")
    }

    private static func getCategoryOptionsFromCall(_ call: CAPPluginCall) -> AVAudioSession.CategoryOptions {
        if let audioSessionCategoryOptionsStrings = call.getArray("audioSessionCategoryOptions") as? [String] {
            var optionsArray: AVAudioSession.CategoryOptions = []

            for opt in audioSessionCategoryOptionsStrings {
                switch opt {
                case "ALLOW_AIR_PLAY": optionsArray.insert(.allowAirPlay)
                case "ALLOW_BLUETOOTH": optionsArray.insert(.allowBluetooth)
                case "ALLOW_BLUETOOTH_A2DP": optionsArray.insert(.allowBluetoothA2DP)
                case "DEFAULT_TO_SPEAKER": optionsArray.insert(.defaultToSpeaker)
                case "DUCK_OTHERS": optionsArray.insert(.duckOthers)
                case "INTERRUPT_SPOKEN_AUDIO_AND_MIX_WITH_OTHERS": optionsArray.insert(.interruptSpokenAudioAndMixWithOthers)
                case "MIX_WITH_OTHERS": optionsArray.insert(.mixWithOthers)
                case "OVERRIDE_MUTED_MICROPHONE_INTERRUPTION":
                    optionsArray.insert(.overrideMutedMicrophoneInterruption)
                default: break
                }
            }

            return optionsArray
        } else {
            return .duckOthers
        }
    }
}
