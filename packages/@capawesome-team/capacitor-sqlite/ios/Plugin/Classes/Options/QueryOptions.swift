import Foundation
import Capacitor

@objc public class QueryOptions: NSObject {
    let databaseId: String
    let statement: String
    let values: [Any]?

    init(_ call: CAPPluginCall) throws {
        self.databaseId = try QueryOptions.getDatabaseIdFromCall(call)
        self.statement = try QueryOptions.getStatementFromCall(call)
        self.values = QueryOptions.getValuesFromCall(call)
    }

    private static func getDatabaseIdFromCall(_ call: CAPPluginCall) throws -> String {
        guard let databaseId = call.getString("databaseId") else {
            throw CustomError.databaseIdMissing
        }
        return databaseId
    }

    private static func getStatementFromCall(_ call: CAPPluginCall) throws -> String {
        guard let statement = call.getString("statement") else {
            throw CustomError.statementMissing
        }
        return statement
    }

    private static func getValuesFromCall(_ call: CAPPluginCall) -> [Any]? {
        return call.getArray("values")?.capacitor.replacingNullValues()
    }
}
