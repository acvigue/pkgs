import Foundation
import Capacitor

@objc public class CloseOptions: NSObject {
    let databaseId: String

    init(_ call: CAPPluginCall) throws {
        self.databaseId = try CloseOptions.getDatabaseIdFromCall(call)
    }

    private static func getDatabaseIdFromCall(_ call: CAPPluginCall) throws -> String {
        guard let databaseId = call.getString("databaseId") else {
            throw CustomError.databaseIdMissing
        }
        return databaseId
    }
}
