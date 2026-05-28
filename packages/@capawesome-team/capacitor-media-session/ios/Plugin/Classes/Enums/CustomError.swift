import Foundation

public enum CustomError: Error {
    case actionInvalid
    case actionMissing
    case albumMissing
    case artistMissing
    case playbackStateInvalid
    case playbackStateMissing
    case seekBackwardOffsetInvalid
    case seekForwardOffsetInvalid
    case srcMissing
    case titleMissing
    case unavailable
    case unknown
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .actionInvalid:
            return NSLocalizedString("Provided action is not valid.", comment: "actionInvalid")
        case .actionMissing:
            return NSLocalizedString("action must be provided.", comment: "actionMissing")
        case .albumMissing:
            return NSLocalizedString("album must be provided.", comment: "albumMissing")
        case .artistMissing:
            return NSLocalizedString("artist must be provided.", comment: "artistMissing")
        case .playbackStateInvalid:
            return NSLocalizedString("Provided playbackState is not valid.", comment: "playbackStateInvalid")
        case .playbackStateMissing:
            return NSLocalizedString("playbackState must be provided.", comment: "playbackStateMissing")
        case .seekBackwardOffsetInvalid:
            return NSLocalizedString("seekBackwardOffset must be greater than 0.", comment: "seekBackwardOffsetInvalid")
        case .seekForwardOffsetInvalid:
            return NSLocalizedString("seekForwardOffset must be greater than 0.", comment: "seekForwardOffsetInvalid")
        case .srcMissing:
            return NSLocalizedString("src must be provided.", comment: "srcMissing")
        case .titleMissing:
            return NSLocalizedString("title must be provided.", comment: "titleMissing")
        case .unavailable:
            return NSLocalizedString("Not available on this platform.", comment: "unavailable")
        case .unknown:
            return NSLocalizedString("An unknown error occurred.", comment: "unknown")
        }
    }
}
