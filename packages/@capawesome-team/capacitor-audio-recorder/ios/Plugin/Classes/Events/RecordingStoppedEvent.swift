import Foundation
import Capacitor

@objc public class RecordingStoppedEvent: NSObject, Result {
    private let duration: Double
    private let uri: String

    init(uri: String, duration: Double) {
        self.duration = duration
        self.uri = uri
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["duration"] = duration
        result["uri"] = uri
        return result as AnyObject
    }
}
