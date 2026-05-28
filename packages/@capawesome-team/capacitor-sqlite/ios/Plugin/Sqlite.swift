import Foundation
import SQLite
import Capacitor

@objc public class Sqlite: NSObject {
    private let plugin: SqlitePlugin

    init(plugin: SqlitePlugin) {
        self.plugin = plugin
        #if CAPAWESOME_INCLUDE_SQLCIPHER
        CAPLog.print("[", SqlitePlugin.tag, "] ", "SQLCipher support is enabled.")
        #else
        CAPLog.print("[", SqlitePlugin.tag, "] ", "SQLCipher support is disabled.")
        #endif
    }

    private var databases: [String: Connection] = [:]

    // Helper function to escape SQL strings for PRAGMA statements
    private func escapeSQLString(_ value: String) -> String {
        // Replace single quotes with double single quotes and wrap in quotes
        let escaped = value.replacingOccurrences(of: "'", with: "''")
        return "'\(escaped)'"
    }

    @objc public func beginTransaction(_ options: BeginTransactionOptions, completion: @escaping (_ error: Error?) -> Void) throws {
        let databaseId = options.databaseId
        guard let connection = databases[databaseId] else {
            throw CustomError.databaseNotFound
        }

        do {
            try connection.run("BEGIN TRANSACTION;")
            completion(nil)
        } catch {
            completion(error)
        }
    }

    @objc public func changeEncryptionKey(_ options: ChangeEncryptionKeyOptions, completion: @escaping (_ error: Error?) -> Void) throws {
        let databaseId = options.databaseId
        let encryptionKey = options.encryptionKey

        guard let connection = databases[databaseId] else {
            throw CustomError.databaseNotFound
        }

        do {
            #if CAPAWESOME_INCLUDE_SQLCIPHER
            try connection.rekey(encryptionKey)
            completion(nil)
            #else
            throw CustomError.unavailable
            #endif
        } catch {
            completion(error)
        }
    }

    @objc public func close(_ options: CloseOptions, completion: @escaping (_ error: Error?) -> Void) throws {
        let databaseId = options.databaseId
        guard databases[databaseId] != nil else {
            throw CustomError.databaseNotFound
        }

        databases.removeValue(forKey: databaseId)
        completion(nil)
    }

    @objc public func commitTransaction(_ options: CommitTransactionOptions, completion: @escaping (_ error: Error?) -> Void) throws {
        let databaseId = options.databaseId
        guard let connection = databases[databaseId] else {
            throw CustomError.databaseNotFound
        }

        do {
            try connection.run("COMMIT TRANSACTION;")
            completion(nil)
        } catch {
            completion(error)
        }
    }

    @objc public func execute(_ options: ExecuteOptions, completion: @escaping (_ result: ExecuteResult?, _ error: Error?) -> Void) throws {
        let databaseId = options.databaseId
        let returnChanges = options.returnChanges
        let returnRowId = options.returnRowId
        let statement = options.statement
        let values = options.values

        guard let connection = databases[databaseId] else {
            throw CustomError.databaseNotFound
        }

        do {
            var rowId: Int64?
            var changes: Int?
            let trimmedStatement = statement.trimmingCharacters(in: .whitespacesAndNewlines).uppercased()
            let isInsert = trimmedStatement.hasPrefix("INSERT")
            let isModifying = isInsert || trimmedStatement.hasPrefix("UPDATE") || trimmedStatement.hasPrefix("DELETE")

            if let values = values, !values.isEmpty {
                let stmt = try connection.prepare(statement)
                _ = try stmt.run(values.map { value in
                    if let array = value as? [UInt8] {
                        let data = Blob(bytes: array)
                        return data
                    } else if let number = value as? NSNumber {
                        // Handle NSNumber conversion to appropriate binding type
                        let numberType = CFNumberGetType(number)
                        switch numberType {
                        case .charType, .sInt8Type, .sInt16Type, .sInt32Type, .sInt64Type, .shortType, .intType, .longType, .longLongType, .cfIndexType, .nsIntegerType:
                            return number.int64Value
                        case .float32Type, .float64Type, .floatType, .doubleType, .cgFloatType:
                            return number.doubleValue
                        default:
                            return number.stringValue
                        }
                    } else {
                        return value as? Binding
                    }
                })

                if isInsert {
                    if returnRowId {
                        rowId = connection.lastInsertRowid
                    }
                    if returnChanges {
                        changes = connection.changes
                    }
                } else if isModifying {
                    if returnChanges {
                        changes = connection.changes
                    }
                }
            } else {
                try connection.run(statement)

                if isInsert {
                    if returnRowId {
                        rowId = connection.lastInsertRowid
                    }
                    if returnChanges {
                        changes = connection.changes
                    }
                } else if isModifying {
                    if returnChanges {
                        changes = connection.changes
                    }
                }
            }

            let result = ExecuteResult(changes: changes, rowId: rowId)
            completion(result, nil)
        } catch {
            completion(nil, error)
        }
    }

    @objc public func getVersion(completion: @escaping (_ result: GetVersionResult?, _ error: Error?) -> Void) throws {
        do {
            // Query SQLite version dynamically
            let connection = try Connection()
            let version = try connection.scalar("SELECT sqlite_version()") as! String
            let result = GetVersionResult(version: version)
            completion(result, nil)
        } catch {
            completion(nil, error)
        }
    }

    @objc public func initialize(_ options: InitializeOptions, completion: @escaping (_ error: Error?) -> Void) throws {
        // This method is a no-op on iOS as the Worker parameter is only used on Web platform
        completion(nil)
    }

    @objc public func open(_ options: OpenOptions, completion: @escaping (_ result: OpenResult?, _ error: Error?) -> Void) throws {
        let encryptionKey = options.encryptionKey
        let path = options.path
        let readOnly = options.readOnly
        let upgradeStatements = options.upgradeStatements
        let version = options.version

        let databaseId = UUID().uuidString

        do {
            let connection: Connection

            if let path = path, !path.isEmpty {
                let databasePath: String

                // Check if path is a file:// URL
                if path.hasPrefix("file://") {
                    if let url = URL.init(string: path) {
                        databasePath = url.path
                    } else {
                        throw CustomError.invalidPath
                    }
                } else {
                    // Relative path - append to Documents directory
                    let documentsPath = NSSearchPathForDirectoriesInDomains(.documentDirectory, .userDomainMask, true).first!
                    databasePath = URL(fileURLWithPath: documentsPath).appendingPathComponent(path).path
                }

                if readOnly {
                    connection = try Connection(databasePath, readonly: true)
                } else {
                    connection = try Connection(databasePath)
                }
            } else {
                connection = try Connection()
            }

            // Set encryption key if provided
            if let encryptionKey = encryptionKey {
                #if CAPAWESOME_INCLUDE_SQLCIPHER
                CAPLog.print("[", SqlitePlugin.tag, "] ", "Cipher version: ", connection.cipherVersion ?? "Unknown")
                try connection.key(encryptionKey)
                #else
                throw CustomError.unavailable
                #endif
            }

            if let upgradeStatements = upgradeStatements, let version = version {
                let currentVersion = try connection.scalar("PRAGMA user_version;") as? Int64 ?? 0

                for upgradeStatement in upgradeStatements {
                    if upgradeStatement.version > Int(currentVersion) && upgradeStatement.version <= version {
                        for statement in upgradeStatement.statements {
                            try connection.run(statement)
                        }
                    }
                }
            }

            // Set user version AFTER applying upgrade statements (only if version is provided)
            if let version = version {
                let escapedVersion = escapeSQLString("\(version)")
                try connection.run("PRAGMA user_version = \(escapedVersion);")
            }

            databases[databaseId] = connection

            let result = OpenResult(databaseId: databaseId)
            completion(result, nil)
        } catch {
            completion(nil, error)
        }
    }

    @objc public func query(_ options: QueryOptions, completion: @escaping (_ result: QueryResult?, _ error: Error?) -> Void) throws {
        let databaseId = options.databaseId
        let statement = options.statement
        let values = options.values

        guard let connection = databases[databaseId] else {
            throw CustomError.databaseNotFound
        }

        do {
            var columns: [String] = []
            var rows: [[Any]] = []

            let stmt: Statement
            if let values = values, !values.isEmpty {
                let bindingValues = values.map { value -> Binding? in
                    if let array = value as? [UInt8] {
                        return Blob(bytes: array)
                    } else if let number = value as? NSNumber {
                        // Handle NSNumber conversion to appropriate binding type
                        let numberType = CFNumberGetType(number)
                        switch numberType {
                        case .charType, .sInt8Type, .sInt16Type, .sInt32Type, .sInt64Type, .shortType, .intType, .longType, .longLongType, .cfIndexType, .nsIntegerType:
                            return number.int64Value
                        case .float32Type, .float64Type, .floatType, .doubleType, .cgFloatType:
                            return number.doubleValue
                        default:
                            return number.stringValue
                        }
                    } else {
                        return value as? Binding
                    }
                }
                stmt = try connection.prepare(statement, bindingValues)
            } else {
                stmt = try connection.prepare(statement)
            }

            // Get column names from the statement
            columns = stmt.columnNames

            // Execute the statement and collect rows
            for row in stmt {
                var rowData: [Any] = []
                for i in 0..<row.count {
                    if let val = row[i] {
                        if let blob = val as? Blob {
                            let byteArray = blob.bytes
                            rowData.append(byteArray)
                        } else {
                            rowData.append(val)
                        }
                    } else {
                        rowData.append(NSNull())
                    }
                }
                rows.append(rowData)
            }

            let result = QueryResult(columns: columns, rows: rows)
            completion(result, nil)
        } catch {
            completion(nil, error)
        }
    }

    @objc public func rollbackTransaction(_ options: RollbackTransactionOptions, completion: @escaping (_ error: Error?) -> Void) throws {
        let databaseId = options.databaseId
        guard let connection = databases[databaseId] else {
            throw CustomError.databaseNotFound
        }

        do {
            try connection.run("ROLLBACK TRANSACTION;")
            completion(nil)
        } catch {
            completion(error)
        }
    }

    @objc public func vacuum(_ options: VacuumOptions, completion: @escaping (_ error: Error?) -> Void) throws {
        let databaseId = options.databaseId
        guard let connection = databases[databaseId] else {
            throw CustomError.databaseNotFound
        }

        do {
            try connection.run("VACUUM;")
            completion(nil)
        } catch {
            completion(error)
        }
    }
}
