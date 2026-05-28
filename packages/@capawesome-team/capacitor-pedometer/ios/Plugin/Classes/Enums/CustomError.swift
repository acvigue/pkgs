import Foundation

enum CustomError: Error {
    case dataNotReceived
    case endMissing
    case privacyDescriptionsMissing
    case startMissing
    case unknown
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .dataNotReceived:
            return NSLocalizedString("No pedometer data received.", comment: "dataNotReceived")
        case .endMissing:
            return NSLocalizedString("end must be provided.", comment: "endMissing")
        case .privacyDescriptionsMissing:
            return NSLocalizedString("One or more privacy descriptions are missing.", comment: "privacyDescriptionsMissing")
        case .startMissing:
            return NSLocalizedString("start must be provided.", comment: "startMissing")
        case .unknown:
            return NSLocalizedString("An unknown error occurred.", comment: "unknown")
        }
    }
}
