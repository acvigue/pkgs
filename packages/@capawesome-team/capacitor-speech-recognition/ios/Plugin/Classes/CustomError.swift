import Foundation

public enum CustomError: Error {
    case allPermissionsDenied
    case audioRecordingPermissionDenied
    case languageMissing
    case languageUnavailable
    case privacyDescriptionsMissing
    case sessionActivationFailed
    case speechRecognitionPermissionDenied
    case unavailable
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .allPermissionsDenied:
            return NSLocalizedString("All permissions denied.", comment: "allPermissionsDenied")
        case .audioRecordingPermissionDenied:
            return NSLocalizedString("audioRecording permission denied.", comment: "audioRecordingPermissionDenied")
        case .languageMissing:
            return NSLocalizedString("language must be provided.", comment: "languageMissing")
        case .languageUnavailable:
            return NSLocalizedString("Language unavailable.", comment: "languageUnavailable")
        case .privacyDescriptionsMissing:
            return NSLocalizedString("One or more privacy descriptions are missing.", comment: "privacyDescriptionsMissing")
        case .sessionActivationFailed:
            return NSLocalizedString("Failed to activate the audio session.", comment: "sessionActivationFailed")
        case .speechRecognitionPermissionDenied:
            return NSLocalizedString("speechRecognition permission denied.", comment: "speechRecognitionPermissionDenied")
        case .unavailable:
            return NSLocalizedString("This method is not available on this device.", comment: "unavailable")
        }
    }
}
