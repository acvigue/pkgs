import Foundation
import Capacitor

@objc public class StartAdvertisingOptions: NSObject {
    public let name: String
    public let services: [Service]

    init(_ call: CAPPluginCall) throws {
        self.name = call.getString("name") ?? "Unknown"
        self.services = try StartAdvertisingOptions.getServicesFromPluginCall(call)
    }

    private static func getServicesFromPluginCall(_ call: CAPPluginCall) throws -> [Service] {
        let services = call.getArray("services", JSObject.self) ?? []
        return try services.map { try Service($0) }
    }

    func getServices() -> [Service] {
        return services
    }
}
