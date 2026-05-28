import Capacitor

@objc public class SeekToOptions: NSObject {
    let position: TimeInterval

    init(_ call: CAPPluginCall) throws {
        self.position = try SeekToOptions.getPositionFromCall(call)
    }

    private static func getPositionFromCall(_ call: CAPPluginCall) throws -> TimeInterval {
        guard let positionMs = call.getInt("position") else {
            throw CustomError.positionMissing
        }
        return TimeInterval(Double(positionMs) / 1000.0)
    }

}
