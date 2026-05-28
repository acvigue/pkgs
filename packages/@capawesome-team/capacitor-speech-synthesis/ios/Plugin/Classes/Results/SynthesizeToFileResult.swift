import Foundation
import Capacitor

@objc public class SynthesizeToFileResult: NSObject, Result {
    let path: String
    let utteranceId: String

    init(path: String, utteranceId: String) {
        self.path = path
        self.utteranceId = utteranceId
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["path"] = path
        result["utteranceId"] = utteranceId
        return result as AnyObject
    }
}
