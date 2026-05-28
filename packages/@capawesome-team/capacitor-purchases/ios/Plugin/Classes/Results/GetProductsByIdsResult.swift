import Foundation
import Capacitor

@objc public class GetProductsByIdsResult: NSObject, Result {
    let products: [Product]

    init(products: [Product]) {
        self.products = products
    }

    public func toJSObject() -> JSObject {
        var productsArray: [JSObject] = []
        for product in products {
            productsArray.append(product.toJSObject())
        }
        var result = JSObject()
        result["products"] = productsArray
        return result
    }
}
