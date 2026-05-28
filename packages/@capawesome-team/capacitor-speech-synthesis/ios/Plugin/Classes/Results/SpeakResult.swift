import Foundation
import Capacitor

@objc public class SpeakResult: NSObject, Result {
    let utteranceId: String

    init(utteranceId: String) {
        self.utteranceId = utteranceId
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["utteranceId"] = utteranceId
        return result as AnyObject
    }
}
