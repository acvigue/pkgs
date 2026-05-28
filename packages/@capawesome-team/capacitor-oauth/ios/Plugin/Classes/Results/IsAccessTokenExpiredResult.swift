import Foundation
import Capacitor

@objc public class IsAccessTokenExpiredResult: NSObject, Result {
    private let isExpired: Bool

    init(_ isExpired: Bool) {
        self.isExpired = isExpired
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["isExpired"] = isExpired
        return result as AnyObject
    }
}
