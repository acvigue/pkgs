import Foundation

enum CustomError: Error {
    case dataNotReceived
    case notAvailable
    case privacyDescriptionsMissing
    case unknown
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .dataNotReceived:
            return NSLocalizedString("No accelerometer data received.", comment: "dataNotReceived")
        case .notAvailable:
            return NSLocalizedString("Accelerometer not available on this device.", comment: "notAvailable")
        case .privacyDescriptionsMissing:
            return NSLocalizedString("One or more privacy descriptions are missing.", comment: "privacyDescriptionsMissing")
        case .unknown:
            return NSLocalizedString("An unknown error occurred.", comment: "unknown")
        }
    }
}
