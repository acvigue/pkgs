import Foundation
import Capacitor

@objc public class GetProductByIdResult: NSObject, Result {
    let product: Product

    init(product: Product) {
        self.product = product
    }

    public func toJSObject() -> JSObject {
        var result = JSObject()
        result["product"] = product.toJSObject()
        return result
    }
}
