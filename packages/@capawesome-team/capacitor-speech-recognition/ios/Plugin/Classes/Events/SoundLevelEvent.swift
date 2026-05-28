import Foundation
import Capacitor

@objc public class SoundLevelEvent: NSObject, Result {
    let level: Int

    init(level: Int) {
        self.level = level
    }

    @objc public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["level"] = level
        return result as AnyObject
    }
}
