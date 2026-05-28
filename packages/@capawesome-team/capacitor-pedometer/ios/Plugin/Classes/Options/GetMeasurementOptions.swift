import Capacitor

@objc public class GetMeasurementOptions: NSObject {
    let end: Date
    let start: Date

    init(_ call: CAPPluginCall) throws {
        guard let end = call.getDouble("end") else {
            throw CustomError.endMissing
        }
        self.end = Date(timeIntervalSince1970: end / 1000.0)
        guard let start = call.getDouble("start") else {
            throw CustomError.startMissing
        }
        self.start = Date(timeIntervalSince1970: start / 1000.0)
    }
}
