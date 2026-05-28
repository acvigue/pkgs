import Foundation
import Capacitor

@objc public class QueryResult: NSObject, Result {
    let columns: [String]
    let rows: [[Any]]

    init(columns: [String], rows: [[Any]]) {
        self.columns = columns
        self.rows = rows
    }

    @objc public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["columns"] = columns
        result["rows"] = rows
        return result as AnyObject
    }
}
