import Foundation
import AVFoundation

public enum AudioSessionCategory: String {
    case ambient = "AMBIENT"
    case multiRoute = "MULTI_ROUTE"
    case playAndRecord = "PLAY_AND_RECORD"
    case playback = "PLAYBACK"
    case record = "RECORD"
    case soloAmbient = "SOLO_AMBIENT"

    func toAVAudioSessionCategory() -> AVAudioSession.Category {
        switch self {
        case .ambient:
            return .ambient
        case .multiRoute:
            return .multiRoute
        case .playAndRecord:
            return .playAndRecord
        case .playback:
            return .playback
        case .record:
            return .record
        case .soloAmbient:
            return .soloAmbient
        }
    }

    static func fromString(_ string: String?) -> AudioSessionCategory {
        guard let string = string else {
            return .soloAmbient
        }
        return AudioSessionCategory(rawValue: string) ?? .soloAmbient
    }
}
