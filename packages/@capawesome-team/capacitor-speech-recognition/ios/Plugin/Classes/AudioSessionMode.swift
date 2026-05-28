import Foundation
import AVFoundation

public enum AudioSessionMode: String {
    case `default` = "DEFAULT"
    case gameChat = "GAME_CHAT"
    case measurement = "MEASUREMENT"
    case spokenAudio = "SPOKEN_AUDIO"
    case videoChat = "VIDEO_CHAT"
    case videoRecording = "VIDEO_RECORDING"
    case voiceChat = "VOICE_CHAT"

    func toAVAudioSessionMode() -> AVAudioSession.Mode {
        switch self {
        case .`default`:
            return .default
        case .gameChat:
            return .gameChat
        case .measurement:
            return .measurement
        case .spokenAudio:
            return .spokenAudio
        case .videoChat:
            return .videoChat
        case .videoRecording:
            return .videoRecording
        case .voiceChat:
            return .voiceChat
        }
    }
}
