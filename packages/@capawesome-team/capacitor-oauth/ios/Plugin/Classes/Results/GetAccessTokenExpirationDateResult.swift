import Foundation
import Capacitor

@objc public class GetAccessTokenExpirationDateResult: NSObject, Result {
    private let date: String

    init(date: String) {
        self.date = date
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["date"] = date
        return result as AnyObject
    }
}
