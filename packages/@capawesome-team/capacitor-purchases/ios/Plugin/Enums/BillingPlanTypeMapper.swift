import Foundation
import StoreKit

#if compiler(>=6.3)
enum BillingPlanTypeMapper {
    static let monthly = "MONTHLY"
    static let upFront = "UP_FRONT"

    @available(iOS 26.4, macOS 26.4, tvOS 26.4, watchOS 26.4, visionOS 26.4, *)
    static func toString(_ value: StoreKit.Product.SubscriptionInfo.BillingPlanType) -> String? {
        switch value {
        case .monthly: return monthly
        case .upFront: return upFront
        default: return nil
        }
    }

    @available(iOS 26.4, macOS 26.4, tvOS 26.4, watchOS 26.4, visionOS 26.4, *)
    static func fromString(_ value: String) -> StoreKit.Product.SubscriptionInfo.BillingPlanType? {
        switch value {
        case monthly: return .monthly
        case upFront: return .upFront
        default: return nil
        }
    }
}
#endif
