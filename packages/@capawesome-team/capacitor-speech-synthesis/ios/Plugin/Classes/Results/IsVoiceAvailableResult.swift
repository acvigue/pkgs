import Foundation
import Capacitor

@objc public class IsVoiceAvailableResult: NSObject, Result {
    let isAvailable: Bool

    init(isAvailable: Bool) {
        self.isAvailable = isAvailable
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["isAvailable"] = isAvailable
        return result as AnyObject
    }
}
