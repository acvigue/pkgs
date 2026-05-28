import Capacitor
import UIKit

@objc public class IsEnrolledResult: NSObject, Result {
    private let isEnrolled: Bool

    init(_ isEnrolled: Bool) {
        self.isEnrolled = isEnrolled
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["isEnrolled"] = isEnrolled
        return result as AnyObject
    }
}
