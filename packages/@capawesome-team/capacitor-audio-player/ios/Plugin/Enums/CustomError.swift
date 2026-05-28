import Foundation

public enum CustomError: Error {
    case invalidSrc
    case invalidUri
    case playerNotReady
    case positionMissing
    case rateMissing
    case srcOrUriMissing
    case volumeMissing
    case unknown
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .invalidSrc:
            return NSLocalizedString("Invalid src provided.", comment: "invalidSrc")
        case .invalidUri:
            return NSLocalizedString("Invalid URI provided.", comment: "invalidUri")
        case .playerNotReady:
            return NSLocalizedString("Player is not ready.", comment: "playerNotReady")
        case .positionMissing:
            return NSLocalizedString("position must be provided.", comment: "positionMissing")
        case .rateMissing:
            return NSLocalizedString("rate must be provided.", comment: "rateMissing")
        case .srcOrUriMissing:
            return NSLocalizedString("src or uri must be provided.", comment: "srcOrUriMissing")
        case .volumeMissing:
            return NSLocalizedString("volume must be provided.", comment: "volumeMissing")
        case .unknown:
            return NSLocalizedString("An unknown error occurred.", comment: "unknown")
        }
    }
}
