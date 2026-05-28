import Foundation
import Capacitor

@objc public class ExecuteOptions: NSObject {
    let databaseId: String
    let returnChanges: Bool
    let returnRowId: Bool
    let statement: String
    let values: [Any]?

    init(_ call: CAPPluginCall) throws {
        self.databaseId = try ExecuteOptions.getDatabaseIdFromCall(call)
        self.returnChanges = ExecuteOptions.getReturnChangesFromCall(call)
        self.returnRowId = ExecuteOptions.getReturnRowIdFromCall(call)
        self.statement = try ExecuteOptions.getStatementFromCall(call)
        self.values = try ExecuteOptions.getValuesFromCall(call)
    }

    private static func getDatabaseIdFromCall(_ call: CAPPluginCall) throws -> String {
        guard let databaseId = call.getString("databaseId") else {
            throw CustomError.databaseIdMissing
        }
        return databaseId
    }

    private static func getReturnChangesFromCall(_ call: CAPPluginCall) -> Bool {
        return call.getBool("returnChanges", true)
    }

    private static func getReturnRowIdFromCall(_ call: CAPPluginCall) -> Bool {
        return call.getBool("returnRowId", true)
    }

    private static func getStatementFromCall(_ call: CAPPluginCall) throws -> String {
        guard let statement = call.getString("statement") else {
            throw CustomError.statementMissing
        }
        return statement
    }

    private static func getValuesFromCall(_ call: CAPPluginCall) throws -> [Any]? {
        if let rawValues = call.getArray("values") {
            if rawValues.isEmpty {
                return nil
            }

            var values: [Any] = []
            for value in rawValues {
                if let value = value as? String {
                    values.append(value)
                } else if let value = value as? Int {
                    values.append(value)
                } else if let value = value as? Float {
                    values.append(value)
                } else if let value = value as? Double {
                    values.append(value)
                } else if let value = value as? [JSValue] {
                    var byteArray: [UInt8] = []
                    for byte in value {
                        if let byteValue = byte as? Int {
                            byteArray.append(UInt8(byteValue))
                        } else {
                            throw CustomError.invalidValueType
                        }
                    }
                    values.append(byteArray)
                } else if let _ = value as? NSNull {
                    values.append(NSNull())
                } else {
                    throw CustomError.invalidValueType
                }
            }

            return values
        }
        return nil
    }
}
