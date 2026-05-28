import Capacitor

@objc public class SetRateOptions: NSObject {
    let rate: Float

    init(_ call: CAPPluginCall) throws {
        self.rate = try SetRateOptions.getRateFromCall(call)
    }

    private static func getRateFromCall(_ call: CAPPluginCall) throws -> Float {
        guard let rate = call.getFloat("rate") else {
            throw CustomError.rateMissing
        }
        return rate
    }
}
