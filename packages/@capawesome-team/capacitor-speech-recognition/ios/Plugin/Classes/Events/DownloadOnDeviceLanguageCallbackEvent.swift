import Foundation
import Capacitor

@objc public class DownloadOnDeviceLanguageCallbackEvent: NSObject, Result {
    let progress: Double
    let completed: Bool

    init(progress: Double, completed: Bool) {
        self.progress = progress
        self.completed = completed
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["progress"] = progress
        result["completed"] = completed
        return result as AnyObject
    }
}
