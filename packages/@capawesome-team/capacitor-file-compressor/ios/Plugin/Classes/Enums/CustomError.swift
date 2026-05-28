import Foundation

public enum CustomError: Error {
    case fileNotExist
    case mimeTypeNotSupported
    case pathMissing
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .fileNotExist:
            return NSLocalizedString("File does not exist.", comment: "fileNotExist")
        case .mimeTypeNotSupported:
            return NSLocalizedString("mimeType is not supported.", comment: "mimeTypeNotSupported")
        case .pathMissing:
            return NSLocalizedString("path must be provided.", comment: "pathMissing")
        }
    }
}
