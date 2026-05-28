import Foundation
import Capacitor
import Speech

@objc public class ErrorEvent: NSObject, Result {
    private let message: String
    private let utteranceId: String

    init(message: String, utteranceId: String) {
        self.message = message
        self.utteranceId = utteranceId
    }

    public func toJSObject() -> AnyObject {
        var res = JSObject()
        res["message"] = message
        res["utteranceId"] = utteranceId
        return res as AnyObject
    }
}
