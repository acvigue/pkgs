import Foundation
import Capacitor

@objc public class GetResult: NSObject, Result {
    private let value: String?

    init(_ value: String?) {
        self.value = value
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["value"] = value == nil ? NSNull() : value
        return result as AnyObject
    }
}
