import Capacitor
import CoreMotion

@objc class CheckPermissionsResult: NSObject, Result {
    private let status: CMAuthorizationStatus

    init(status: CMAuthorizationStatus) {
        self.status = status
    }

    func toJSObject() -> AnyObject {
        var result = JSObject()
        switch self.status {
        case .notDetermined:
            result["barometer"] = "prompt"
        case .restricted:
            result["barometer"] = "limited"
        case .denied:
            result["barometer"] = "denied"
        case .authorized:
            result["barometer"] = "granted"
        @unknown default:
            result["barometer"] = "prompt"
        }
        return result as AnyObject
    }
}
