import Capacitor

@objc class GetMeasurementResult: NSObject, Result {
    private let measurement: Measurement

    init(measurement: Measurement) {
        self.measurement = measurement
    }

    func toJSObject() -> AnyObject {
        let result = measurement.toJSObject()
        return result
    }
}
