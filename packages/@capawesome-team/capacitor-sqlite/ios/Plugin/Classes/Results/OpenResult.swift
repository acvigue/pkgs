import Foundation
import Capacitor

@objc public class OpenResult: NSObject, Result {
    let databaseId: String

    init(databaseId: String) {
        self.databaseId = databaseId
    }

    @objc public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["databaseId"] = databaseId
        return result as AnyObject
    }
}
