import Foundation

public enum CustomError: Error {
    case privacyDescriptionsMissing
    case recordAudioPermissionDenied
    case recordingNotStarted
    case sessionActivationFailed
    case unknown
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .privacyDescriptionsMissing:
            return NSLocalizedString("One or more privacy descriptions are missing.", comment: "privacyDescriptionsMissing")
        case .recordAudioPermissionDenied:
            return NSLocalizedString("recordAudio permission denied.", comment: "recordAudioPermissionDenied")
        case .recordingNotStarted:
            return NSLocalizedString("Recording not started.", comment: "recordingNotStarted")
        case .sessionActivationFailed:
            return NSLocalizedString("Failed to activate the audio session.", comment: "sessionActivationFailed")
        case .unknown:
            return NSLocalizedString("An unknown error occurred.", comment: "unknown")
        }
    }
}
