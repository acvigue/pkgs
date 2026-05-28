import Foundation
import Capacitor

@objc public class IsSpeakingResult: NSObject, Result {
    let isSpeaking: Bool

    init(isSpeaking: Bool) {
        self.isSpeaking = isSpeaking
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["isSpeaking"] = isSpeaking
        return result as AnyObject
    }
}
