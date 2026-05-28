import Foundation
import Capacitor

@objc public class GetUnfinishedTransactionsResult: NSObject, Result {
    let transactions: [Transaction]

    init(transactions: [Transaction]) {
        self.transactions = transactions
    }

    public func toJSObject() -> JSObject {
        var transactionsResult = JSArray()
        for transaction in transactions {
            transactionsResult.append(transaction.toJSObject())
        }

        var result = JSObject()
        result["transactions"] = transactionsResult
        return result
    }
}
