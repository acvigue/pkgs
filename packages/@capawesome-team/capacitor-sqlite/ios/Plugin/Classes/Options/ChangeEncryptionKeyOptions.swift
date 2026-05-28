import Foundation
import Capacitor

@objc public class ChangeEncryptionKeyOptions: NSObject {
    let databaseId: String
    let encryptionKey: String

    init(_ call: CAPPluginCall) throws {
        self.databaseId = try ChangeEncryptionKeyOptions.getDatabaseIdFromCall(call)
        self.encryptionKey = try ChangeEncryptionKeyOptions.getEncryptionKeyFromCall(call)
    }

    private static func getDatabaseIdFromCall(_ call: CAPPluginCall) throws -> String {
        guard let databaseId = call.getString("databaseId") else {
            throw CustomError.databaseIdMissing
        }
        return databaseId
    }

    private static func getEncryptionKeyFromCall(_ call: CAPPluginCall) throws -> String {
        guard let encryptionKey = call.getString("encryptionKey") else {
            throw CustomError.encryptionKeyMissing
        }
        return encryptionKey
    }
}
