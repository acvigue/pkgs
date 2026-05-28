import Foundation
import Capacitor
import Speech

@objc public class EndEvent: NSObject, Result {
    private let utteranceId: String

    init(utteranceId: String) {
        self.utteranceId = utteranceId
    }

    public func toJSObject() -> AnyObject {
        var res = JSObject()
        res["utteranceId"] = utteranceId
        return res as AnyObject
    }
}
