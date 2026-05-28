import Capacitor
import CoreMotion

@objc class Measurement: NSObject, Result {
    let pressure: Double
    let relativeAltitude: Double
    let timestamp: Double

    init(data: CMAltitudeData) {
        self.pressure = data.pressure.doubleValue * 10
        self.relativeAltitude = data.relativeAltitude.doubleValue
        self.timestamp = Date().timeIntervalSince1970 * 1000
    }

    func toJSObject() -> AnyObject {
        var value = JSObject()
        value["pressure"] = pressure
        value["relativeAltitude"] = relativeAltitude
        value["timestamp"] = Int(timestamp.rounded())
        return value as AnyObject
    }
}
