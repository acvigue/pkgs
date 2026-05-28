import Foundation
import Capacitor

@objc public class PurchaseProductResult: NSObject, Result {
    let transaction: Transaction

    init(transaction: Transaction) {
        self.transaction = transaction
    }

    public func toJSObject() -> JSObject {
        var result = JSObject()
        result["transaction"] = transaction.toJSObject()
        return result
    }
}
