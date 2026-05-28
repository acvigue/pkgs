import Capacitor

@objc public class GetCurrentPosition: NSObject, Result {
    private let position: Double

    init(position: Double) {
        self.position = position
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["position"] = position
        return result as AnyObject
    }
}
