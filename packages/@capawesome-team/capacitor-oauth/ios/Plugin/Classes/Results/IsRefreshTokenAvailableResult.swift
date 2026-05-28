import Foundation
import Capacitor

@objc public class IsRefreshTokenAvailableResult: NSObject, Result {
    private let isAvailable: Bool

    init(_ isAvailable: Bool) {
        self.isAvailable = isAvailable
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["isAvailable"] = isAvailable
        return result as AnyObject
    }
}
