import Foundation

enum CustomError: Error {
    case invalidPlanType
    case pending
    case productIdMissing
    case productIdsMissing
    case productNotASubscription
    case productNotFound
    case transactionNotFound
    case transactionIdMissing
    case unavailable
    case unknown
    case userCanceled

    var code: String? {
        switch self {
        case .invalidPlanType:
            return "INVALID_PLAN_TYPE"
        case .pending:
            return "PENDING"
        case .productIdMissing:
            return nil
        case .productIdsMissing:
            return nil
        case .productNotASubscription:
            return nil
        case .productNotFound:
            return nil
        case .transactionNotFound:
            return nil
        case .transactionIdMissing:
            return nil
        case .unavailable:
            return "UNAVAILABLE"
        case .unknown:
            return nil
        case .userCanceled:
            return "USER_CANCELED"
        }
    }
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .invalidPlanType:
            return NSLocalizedString("Invalid planType.", comment: "invalidPlanType")
        case .pending:
            return NSLocalizedString("Operation is pending.", comment: "pending")
        case .productIdMissing:
            return NSLocalizedString("productId must be provided.", comment: "productIdMissing")
        case .productIdsMissing:
            return NSLocalizedString("productIds must be provided.", comment: "productIdsMissing")
        case .productNotASubscription:
            return NSLocalizedString("The product is not a subscription.", comment: "productNotASubscription")
        case .productNotFound:
            return NSLocalizedString("Product not found.", comment: "productNotFound")
        case .transactionNotFound:
            return NSLocalizedString("Transaction not found.", comment: "transactionNotFound")
        case .transactionIdMissing:
            return NSLocalizedString("transactionId must be provided.", comment: "transactionIdMissing")
        case .unavailable:
            return NSLocalizedString("Not available on this device.", comment: "unavailable")
        case .unknown:
            return NSLocalizedString("An unknown error occurred.", comment: "unknown")
        case .userCanceled:
            return NSLocalizedString("User canceled the operation.", comment: "userCanceled")
        }
    }
}
