import Capacitor

@objc public class GetDurationResult: NSObject, Result {
    private let duration: Double

    init(duration: Double) {
        self.duration = duration
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["duration"] = duration
        return result as AnyObject
    }
}
