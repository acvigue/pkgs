import Capacitor

@objc public class GeocodeOptions: NSObject {
    let address: String
    let locale: String?

    init(_ call: CAPPluginCall) throws {
        self.address = try GeocodeOptions.getAddressFromCall(call)
        self.locale = GeocodeOptions.getLocaleFromCall(call)
    }

    private static func getAddressFromCall(_ call: CAPPluginCall) throws -> String {
        guard let address = call.getString("address") else {
            throw CustomError.addressMissing
        }
        return address
    }

    private static func getLocaleFromCall(_ call: CAPPluginCall) -> String? {
        return call.getString("locale")
    }
}
