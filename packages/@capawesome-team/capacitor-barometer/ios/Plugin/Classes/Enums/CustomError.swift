import Foundation

enum CustomError: Error {
    case dataNotReceived
    case privacyDescriptionsMissing
    case unavailable
    case unknown
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .dataNotReceived:
            return NSLocalizedString("No barometer data received.", comment: "dataNotReceived")
        case .privacyDescriptionsMissing:
            return NSLocalizedString("One or more privacy descriptions are missing.", comment: "privacyDescriptionsMissing")
        case .unavailable:
            return NSLocalizedString("Not available on this device.", comment: "unavailable")
        case .unknown:
            return NSLocalizedString("An unknown error occurred.", comment: "unknown")
        }
    }
}
