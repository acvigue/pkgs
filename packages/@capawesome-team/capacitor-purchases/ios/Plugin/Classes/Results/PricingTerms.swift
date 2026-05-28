import Foundation
import Capacitor
import StoreKit

#if compiler(>=6.3)
@available(iOS 26.4, macOS 26.4, tvOS 26.4, watchOS 26.4, visionOS 26.4, *)
@objc public class PricingTerms: NSObject, Result {
    let terms: StoreKit.Product.SubscriptionInfo.PricingTerms

    init(terms: StoreKit.Product.SubscriptionInfo.PricingTerms) {
        self.terms = terms
    }

    public func toJSObject() -> JSObject {
        var result = JSObject()
        if let planType = BillingPlanTypeMapper.toString(terms.billingPlanType) {
            result["planType"] = planType
        }
        result["price"] = NSDecimalNumber(decimal: terms.billingPrice).doubleValue
        result["displayPrice"] = terms.billingDisplayPrice
        result["period"] = PricingTerms.periodToJSObject(terms.billingPeriod)
        result["commitmentInfo"] = PricingTerms.commitmentInfoToJSObject(terms.commitmentInfo)
        return result
    }

    static func periodToJSObject(_ period: StoreKit.Product.SubscriptionPeriod) -> JSObject {
        var result = JSObject()
        result["value"] = period.value
        result["unit"] = periodUnitToString(period.unit)
        return result
    }

    private static func periodUnitToString(_ unit: StoreKit.Product.SubscriptionPeriod.Unit) -> String {
        switch unit {
        case .day: return "DAY"
        case .week: return "WEEK"
        case .month: return "MONTH"
        case .year: return "YEAR"
        @unknown default: return "UNKNOWN"
        }
    }

    private static func commitmentInfoToJSObject(_ info: StoreKit.Product.SubscriptionInfo.CommitmentInfo) -> JSObject {
        var result = JSObject()
        result["price"] = NSDecimalNumber(decimal: info.price).doubleValue
        result["displayPrice"] = info.displayPrice
        result["period"] = periodToJSObject(info.period)
        return result
    }
}
#endif
