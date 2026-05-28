import Foundation
import CoreBluetooth
import Capacitor

@objc public class ErrorEvent: NSObject, Result {
    private let message: String

    init(message: String) {
        self.message = message
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["message"] = message
        return result as AnyObject
    }
}
