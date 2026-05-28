import Foundation
import Capacitor
import Speech

@objc public class StartEvent: NSObject, Result {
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
