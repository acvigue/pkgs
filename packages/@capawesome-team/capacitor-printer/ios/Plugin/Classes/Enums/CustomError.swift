import Foundation

public enum CustomError: Error {
    case dataInvalid
    case pathInvalid
    case mimeTypeInvalid
    case htmlMissing
    case pathMissing
    case fileNotExist
    case dataMissing
    case mimeTypeMissing
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .dataInvalid:
            return NSLocalizedString("data is invalid.", comment: "dataInvalid")
        case .pathInvalid:
            return NSLocalizedString("path is invalid.", comment: "pathInvalid")
        case .mimeTypeInvalid:
            return NSLocalizedString("mimeType is invalid.", comment: "mimeTypeInvalid")
        case .htmlMissing:
            return NSLocalizedString("html must be provided.", comment: "htmlMissing")
        case .pathMissing:
            return NSLocalizedString("path must be provided.", comment: "pathMissing")
        case .fileNotExist:
            return NSLocalizedString("File does not exist.", comment: "fileNotExist")
        case .dataMissing:
            return NSLocalizedString("data must be provided.", comment: "dataMissing")
        case .mimeTypeMissing:
            return NSLocalizedString("mimeType must be provided.", comment: "mimeTypeMissing")
        }
    }
}
