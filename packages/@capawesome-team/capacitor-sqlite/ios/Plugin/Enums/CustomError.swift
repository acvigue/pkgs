import Foundation

enum CustomError: Error {
    case databaseIdMissing
    case statementMissing
    case databaseNotFound
    case encryptionKeyMissing
    case invalidValueType
    case pathMissing
    case invalidPath
    case unavailable
    case unknownError

    var code: String? {
        switch self {
        case .databaseIdMissing:
            return nil
        case .statementMissing:
            return nil
        case .databaseNotFound:
            return nil
        case .encryptionKeyMissing:
            return nil
        case .invalidValueType:
            return nil
        case .pathMissing:
            return nil
        case .invalidPath:
            return nil
        case .unavailable:
            return "UNAVAILABLE"
        case .unknownError:
            return nil
        }
    }
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .databaseIdMissing:
            return NSLocalizedString("databaseId must be provided.", comment: "databaseIdMissing")
        case .statementMissing:
            return NSLocalizedString("statement must be provided.", comment: "statementMissing")
        case .databaseNotFound:
            return NSLocalizedString("Database not found.", comment: "databaseNotFound")
        case .encryptionKeyMissing:
            return NSLocalizedString("encryptionKey must be provided.", comment: "encryptionKeyMissing")
        case .invalidValueType:
            return NSLocalizedString("Invalid value type provided.", comment: "invalidValueType")
        case .pathMissing:
            return NSLocalizedString("path must be provided.", comment: "pathMissing")
        case .invalidPath:
            return NSLocalizedString("Invalid path provided.", comment: "invalidPath")
        case .unavailable:
            return NSLocalizedString("This plugin method is not available on this platform.", comment: "unavailable")
        case .unknownError:
            return NSLocalizedString("An unknown error occurred.", comment: "unknownError")
        }
    }
}
