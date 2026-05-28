import Foundation
import CoreBluetooth
import Capacitor

@objc public class IsListeningResult: NSObject, Result {
    let isListening: Bool

    init(isListening: Bool) {
        self.isListening = isListening
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["isListening"] = isListening
        return result as AnyObject
    }
}
