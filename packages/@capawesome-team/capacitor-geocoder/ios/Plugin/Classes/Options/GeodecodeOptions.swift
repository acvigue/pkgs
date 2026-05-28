import Capacitor

@objc public class GeodecodeOptions: NSObject {
    let latitude: Double
    let limit: Double
    let longitude: Double

    init(_ call: CAPPluginCall) throws {
        self.latitude = try GeodecodeOptions.getLatitudeFromCall(call)
        self.limit = call.getDouble("limit") ?? 5.0
        self.longitude = try GeodecodeOptions.getLongitudeFromCall(call)
    }

    private static func getLatitudeFromCall(_ call: CAPPluginCall) throws -> Double {
        guard let latitude = call.getDouble("latitude") else {
            throw CustomError.latitudeMissing
        }
        return latitude
    }

    private static func getLongitudeFromCall(_ call: CAPPluginCall) throws -> Double {
        guard let longitude = call.getDouble("longitude") else {
            throw CustomError.longitudeMissing
        }
        return longitude
    }
}
