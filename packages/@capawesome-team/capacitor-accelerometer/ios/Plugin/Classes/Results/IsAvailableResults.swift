import Capacitor

@objc class IsAvailableResults: NSObject, Result {
    private let accelerometer: Bool

    init(accelerometer: Bool) {
        self.accelerometer = accelerometer
    }

    func toJSObject() -> AnyObject {
        var result = JSObject()
        result["isAvailable"] = accelerometer
        return result as AnyObject
    }
}
