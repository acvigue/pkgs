import Foundation
import Capacitor

@objc public class OpenOptions: NSObject {
    let encryptionKey: String?
    let readOnly: Bool
    let path: String?
    let upgradeStatements: [UpgradeStatement]?
    let version: Int?

    init(_ call: CAPPluginCall) throws {
        self.encryptionKey = call.getString("encryptionKey")
        self.readOnly = call.getBool("readOnly") ?? false
        self.path = call.getString("path")
        self.upgradeStatements = OpenOptions.getUpgradeStatementsFromCall(call)
        self.version = OpenOptions.getVersionFromCall(call, self.upgradeStatements)
    }

    private static func getUpgradeStatementsFromCall(_ call: CAPPluginCall) -> [UpgradeStatement]? {
        guard let upgradeStatementsArray = call.getArray("upgradeStatements") else {
            return nil
        }

        var upgradeStatements: [UpgradeStatement] = []
        for item in upgradeStatementsArray.capacitor.replacingNullValues() {
            if let upgradeStatementObject = item as? [String: Any],
               let version = upgradeStatementObject["version"] as? Int,
               let statements = upgradeStatementObject["statements"] as? [String] {
                upgradeStatements.append(UpgradeStatement(version: version, statements: statements))
            }
        }
        // Sort the upgrade statements by version
        return upgradeStatements.isEmpty ? nil : upgradeStatements.sorted(by: { $0.version < $1.version })
    }

    private static func getVersionFromCall(_ call: CAPPluginCall, _ upgradeStatements: [UpgradeStatement]?) -> Int? {
        if let version = call.getInt("version") as Int? {
            return version
        }

        if let highestSchemaVersion = upgradeStatements?.map({ $0.version }).max() {
            return highestSchemaVersion
        }

        return nil
    }

    @objc public class UpgradeStatement: NSObject {
        let version: Int
        let statements: [String]

        init(version: Int, statements: [String]) {
            self.version = version
            self.statements = statements
        }
    }
}
