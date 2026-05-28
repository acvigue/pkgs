import Foundation
import Capacitor

@objc public class ExecuteResult: NSObject, Result {
    let changes: Int?
    let rowId: Int64?

    init(changes: Int?, rowId: Int64?) {
        self.changes = changes
        self.rowId = rowId
    }

    @objc public func toJSObject() -> AnyObject {
        var result = JSObject()
        if let changes = changes {
            result["changes"] = NSNumber(value: changes)
        }
        if let rowId = rowId {
            result["rowId"] = NSNumber(value: rowId)
        }
        return result as AnyObject
    }
}
