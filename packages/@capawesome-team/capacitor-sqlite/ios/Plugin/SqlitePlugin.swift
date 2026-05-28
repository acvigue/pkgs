import Foundation
import Capacitor

@objc(SqlitePlugin)
public class SqlitePlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "SqlitePlugin"
    public let jsName = "Sqlite"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "beginTransaction", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "changeEncryptionKey", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "close", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "commitTransaction", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "execute", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getVersion", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "initialize", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "open", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "query", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "rollbackTransaction", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "vacuum", returnType: CAPPluginReturnPromise)
    ]

    public static let tag = "SqlitePlugin"

    private var implementation: Sqlite?

    override public func load() {
        implementation = Sqlite(plugin: self)
    }

    @objc func beginTransaction(_ call: CAPPluginCall) {
        do {
            let options = try BeginTransactionOptions(call)

            try implementation?.beginTransaction(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func changeEncryptionKey(_ call: CAPPluginCall) {
        do {
            let options = try ChangeEncryptionKeyOptions(call)

            try implementation?.changeEncryptionKey(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            }
        } catch {
            self.rejectCallAsUnimplemented(call)
        }
    }

    @objc func close(_ call: CAPPluginCall) {
        do {
            let options = try CloseOptions(call)

            try implementation?.close(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func commitTransaction(_ call: CAPPluginCall) {
        do {
            let options = try CommitTransactionOptions(call)

            try implementation?.commitTransaction(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func execute(_ call: CAPPluginCall) {
        do {
            let options = try ExecuteOptions(call)

            try implementation?.execute(options) { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func getVersion(_ call: CAPPluginCall) {
        do {
            try implementation?.getVersion { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func initialize(_ call: CAPPluginCall) {
        do {
            let options = try InitializeOptions(call)

            try implementation?.initialize(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func open(_ call: CAPPluginCall) {
        do {
            let options = try OpenOptions(call)

            try implementation?.open(options) { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func query(_ call: CAPPluginCall) {
        do {
            let options = try QueryOptions(call)

            try implementation?.query(options) { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func rollbackTransaction(_ call: CAPPluginCall) {
        do {
            let options = try RollbackTransactionOptions(call)

            try implementation?.rollbackTransaction(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func vacuum(_ call: CAPPluginCall) {
        do {
            let options = try VacuumOptions(call)

            try implementation?.vacuum(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            }
        } catch {
            self.rejectCall(call, error)
        }
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", SqlitePlugin.tag, "] ", error)
        call.reject(error.localizedDescription)
    }

    private func rejectCallAsUnavailable(_ call: CAPPluginCall) {
        call.unavailable("This method is not available on this platform.")
    }

    private func rejectCallAsUnimplemented(_ call: CAPPluginCall) {
        call.unimplemented("This method is not available on this platform.")
    }

    private func resolveCall(_ call: CAPPluginCall) {
        call.resolve()
    }

    private func resolveCall(_ call: CAPPluginCall, _ result: Result?) {
        if let result = result?.toJSObject() as? JSObject {
            call.resolve(result)
        } else {
            call.resolve()
        }
    }
}
