import Foundation

enum CustomError: Error {
    case appCanceled
    case notEnrolled
    case lockout
    case notActive
    case privacyDescriptionsMissing
    case systemCanceled
    case timeout
    case userCanceled
    case unavailable

    var code: String? {
        switch self {
        case .appCanceled:
            return "APP_CANCELED"
        case .notEnrolled:
            return "NOT_ENROLLED"
        case .lockout:
            return "LOCKOUT"
        case .notActive:
            return "NOT_ACTIVE"
        case .privacyDescriptionsMissing:
            return nil
        case .systemCanceled:
            return "SYSTEM_CANCELED"
        case .timeout:
            return "TIMEOUT"
        case .userCanceled:
            return "USER_CANCELED"
        case .unavailable:
            return "UNAVAILABLE"
        }
    }
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .appCanceled:
            return NSLocalizedString("App canceled the authentication.", comment: "appCanceled")
        case .notEnrolled:
            return NSLocalizedString("No biometric enrolled.", comment: "notEnrolled")
        case .lockout:
            return NSLocalizedString("Authentication is locked out.", comment: "lockout")
        case .notActive:
            return NSLocalizedString("No active authentication session to cancel.", comment: "notActive")
        case .privacyDescriptionsMissing:
            return NSLocalizedString("One or more privacy descriptions are missing.", comment: "privacyDescriptionsMissing")
        case .systemCanceled:
            return NSLocalizedString("System canceled the authentication.", comment: "systemCanceled")
        case .timeout:
            return NSLocalizedString("Authentication timed out.", comment: "timeout")
        case .userCanceled:
            return NSLocalizedString("User canceled the operation.", comment: "userCanceled")
        case .unavailable:
            return NSLocalizedString("Not available on this device.", comment: "unavailable")
        }
    }
}
