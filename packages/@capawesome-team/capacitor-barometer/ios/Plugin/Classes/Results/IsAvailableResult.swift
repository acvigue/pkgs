import Capacitor

@objc class IsAvailableResult: NSObject, Result {
    private var isAvailable: Bool

    init(isAvailable: Bool) {
        self.isAvailable = isAvailable
    }

    func toJSObject() -> AnyObject {
        var result = JSObject()
        result["isAvailable"] = isAvailable
        return result as AnyObject
    }
}
