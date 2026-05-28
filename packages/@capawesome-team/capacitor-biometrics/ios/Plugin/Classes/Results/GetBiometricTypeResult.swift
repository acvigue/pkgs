import Capacitor
import UIKit

@objc public class GetBiometricTypeResult: NSObject, Result {
    private let biometricType: String

    init(_ biometricType: String) {
        self.biometricType = biometricType
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["biometricType"] = biometricType
        return result as AnyObject
    }
}
