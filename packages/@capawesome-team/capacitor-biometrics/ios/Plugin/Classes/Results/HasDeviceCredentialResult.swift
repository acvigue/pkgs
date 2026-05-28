import Capacitor
import UIKit

@objc public class HasDeviceCredentialResult: NSObject, Result {
    private let hasDeviceCredential: Bool

    init(_ hasDeviceCredential: Bool) {
        self.hasDeviceCredential = hasDeviceCredential
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["hasDeviceCredential"] = hasDeviceCredential
        return result as AnyObject
    }
}
