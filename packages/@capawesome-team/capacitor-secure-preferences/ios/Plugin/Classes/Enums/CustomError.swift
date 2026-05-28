import Foundation

public enum CustomError: Error {
    case clearFailed(code: OSStatus, message: String)
    case keyMissing
    case removeFailed(code: OSStatus, message: String)
    case setFailed(code: OSStatus, message: String)
    case valueMissing

    /// Maps OSStatus error codes from the Security framework to user-friendly error messages.
    ///
    /// - Parameter code: The OSStatus error code from KeychainSwift's lastResultCode.
    /// - Returns: A user-friendly error message describing the failure.
    static func keychainErrorMessage(for code: OSStatus) -> String {
        switch code {
        case 0:
            return "Operation succeeded (unexpected error path)"
        case -4:
            return "Operation not implemented"
        case -50:
            return "Invalid parameters provided"
        case -108:
            return "Memory allocation failed"
        case -128:
            return "Operation canceled by user"
        case -25291:
            return "Keychain is not available on this device"
        case -25293:
            return "Authentication failed"
        case -25299:
            return "Item already exists"
        case -25300:
            return "Item not found"
        case -25308:
            return "Keychain access not allowed (device may be locked)"
        case -26275:
            return "Unable to decode keychain data"
        case -67853:
            return "Invalid encoding in stored data"
        default:
            return "Keychain operation failed with code \(code)"
        }
    }
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .clearFailed(let code, let message):
            return NSLocalizedString("\(message) (code: \(code))", comment: "clearFailed")
        case .keyMissing:
            return NSLocalizedString("key must be provided.", comment: "keyMissing")
        case .removeFailed(let code, let message):
            return NSLocalizedString("\(message) (code: \(code))", comment: "removeFailed")
        case .setFailed(let code, let message):
            return NSLocalizedString("\(message) (code: \(code))", comment: "setFailed")
        case .valueMissing:
            return NSLocalizedString("value must be provided.", comment: "valueMissing")
        }
    }
}
