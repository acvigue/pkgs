import Foundation
import CoreBluetooth
import Capacitor
import Speech

@objc public class PartialResultEvent: NSObject, Result {
    private let result: String

    init(result: String) {
        self.result = result
    }

    public func toJSObject() -> AnyObject {
        var res = JSObject()
        res["result"] = result
        return res as AnyObject
    }
}
