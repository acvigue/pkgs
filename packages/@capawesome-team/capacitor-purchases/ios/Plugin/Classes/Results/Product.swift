import Foundation
import Capacitor
import StoreKit

@objc public class Product: NSObject, Result {
    let product: StoreKit.Product
    let id: String
    let displayName: String
    let productDescription: String
    let displayPrice: String
    let price: Decimal
    let currencyCode: String
    let type: String

    init(product: StoreKit.Product) {
        self.product = product
        self.id = product.id
        self.displayName = product.displayName
        self.productDescription = product.description
        self.displayPrice = product.displayPrice
        self.price = product.price
        self.currencyCode = product.priceFormatStyle.currencyCode

        switch product.type {
        case .consumable:
            self.type = "CONSUMABLE"
        case .nonConsumable:
            self.type = "NON_CONSUMABLE"
        case .autoRenewable:
            self.type = "AUTO_RENEWABLE_SUBSCRIPTION"
        case .nonRenewable:
            self.type = "NON_RENEWABLE_SUBSCRIPTION"
        default:
            self.type = "NON_CONSUMABLE"
        }
    }

    public func toJSObject() -> JSObject {
        var result = JSObject()
        result["id"] = id
        result["displayName"] = displayName
        result["description"] = productDescription
        result["displayPrice"] = displayPrice
        result["price"] = NSDecimalNumber(decimal: price).doubleValue
        result["currencyCode"] = currencyCode
        result["type"] = type
        #if compiler(>=6.3)
        if #available(iOS 26.4, macOS 26.4, tvOS 26.4, watchOS 26.4, visionOS 26.4, *),
           let pricingTerms = product.subscription?.pricingTerms, !pricingTerms.isEmpty {
            result["pricingTerms"] = pricingTerms.map { PricingTerms(terms: $0).toJSObject() } as JSArray
        }
        #endif
        return result
    }
}
