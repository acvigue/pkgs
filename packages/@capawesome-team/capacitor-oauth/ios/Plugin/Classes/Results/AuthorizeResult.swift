import Foundation
import Capacitor

@objc public class AuthorizeResult: NSObject, Result {
    private let callbackUrl: String

    init(callbackUrl: String) {
        self.callbackUrl = callbackUrl
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["callbackUrl"] = callbackUrl
        return result as AnyObject
    }
}
