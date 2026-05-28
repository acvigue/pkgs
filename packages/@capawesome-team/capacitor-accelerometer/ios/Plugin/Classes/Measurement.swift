import Capacitor
import CoreMotion

@objc public class Measurement: NSObject, Result {
    let x: Double
    let y: Double
    let z: Double

    init(_ data: CMAccelerometerData) {
        self.x = round(-data.acceleration.x * 100) / 100
        self.y = round(-data.acceleration.y * 100) / 100
        self.z = round(-data.acceleration.z * 100) / 100
    }

    func toJSObject() -> AnyObject {
        var value = JSObject()
        value["x"] = x
        value["y"] = y
        value["z"] = z
        return value as AnyObject
    }
}
