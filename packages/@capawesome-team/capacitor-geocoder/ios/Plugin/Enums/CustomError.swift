import Foundation

public enum CustomError: Error {
    case addressMissing
    case latitudeMissing
    case longitudeMissing
    case noResults
    case unknown
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .addressMissing:
            return NSLocalizedString("address must be provided.", comment: "addressMissing")
        case .latitudeMissing:
            return NSLocalizedString("latitude must be provided.", comment: "latitudeMissing")
        case .longitudeMissing:
            return NSLocalizedString("longitude must be provided.", comment: "longitudeMissing")
        case .noResults:
            return NSLocalizedString("No results found.", comment: "noResults")
        case .unknown:
            return NSLocalizedString("An unknown error occurred.", comment: "unknown")
        }
    }
}
