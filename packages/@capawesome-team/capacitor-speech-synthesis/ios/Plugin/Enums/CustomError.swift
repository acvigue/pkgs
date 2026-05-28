import Foundation

public enum CustomError: Error {
    case categoryInvalid
    case categoryMissing
    case initializationFailed
    case languageMissing
    case notInitialized
    case sessionActivationFailed
    case textMissing
    case voiceIdMissing
    case unknown
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .categoryInvalid:
            return NSLocalizedString("category is invalid.", comment: "categoryInvalid")
        case .categoryMissing:
            return NSLocalizedString("category must be provided.", comment: "categoryMissing")
        case .initializationFailed:
            return NSLocalizedString("Initialization failed.", comment: "initializationFailed")
        case .languageMissing:
            return NSLocalizedString("language must be provided.", comment: "languageMissing")
        case .notInitialized:
            return NSLocalizedString("The plugin is not yet initialized. Call the initialize method first.", comment: "notInitialized")
        case .sessionActivationFailed:
            return NSLocalizedString("Failed to activate the audio session.", comment: "sessionActivationFailed")
        case .textMissing:
            return NSLocalizedString("text must be provided.", comment: "textMissing")
        case .voiceIdMissing:
            return NSLocalizedString("voiceId must be provided.", comment: "voiceIdMissing")
        case .unknown:
            return NSLocalizedString("An unknown error occurred.", comment: "unknown")
        }
    }
}
