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
            result["activityRecognition"] = "prompt"
        case .restricted:
            result["activityRecognition"] = "limited"
        case .denied:
            result["activityRecognition"] = "denied"
        case .authorized:
            result["activityRecognition"] = "granted"
        @unknown default:
            result["activityRecognition"] = "prompt"
        }
        return result as AnyObject
    }
}
