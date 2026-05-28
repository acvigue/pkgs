import Foundation
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(SecurePreferencesPlugin)
public class SecurePreferencesPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "SecurePreferencesPlugin"
    public let jsName = "SecurePreferences"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "clear", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "get", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "keys", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "remove", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "set", returnType: CAPPluginReturnPromise)
    ]
    public static let tag = "SecurePreferencesPlugin"

    private var implementation: SecurePreferences?

    override public func load() {
        self.implementation = SecurePreferences(plugin: self)
    }

    @objc func clear(_ call: CAPPluginCall) {
        implementation?.clear { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        }
    }

    @objc func get(_ call: CAPPluginCall) {
        do {
            let options = try GetOptions(call)
            implementation?.get(options) { result in
                if let result = result?.toJSObject() as? JSObject {
                    self.resolveCall(call, result)
                }
            }
        } catch let error {
            rejectCall(call, error)
        }
    }

    @objc func keys(_ call: CAPPluginCall) {
        implementation?.keys { result in
            if let result = result?.toJSObject() as? JSObject {
                self.resolveCall(call, result)
            }
        }
    }

    @objc func remove(_ call: CAPPluginCall) {
        do {
            let options = try RemoveOptions(call)
            implementation?.remove(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            }
        } catch let error {
            rejectCall(call, error)
        }
    }

    @objc func set(_ call: CAPPluginCall) {
        do {
            let options = try SetOptions(call)
            implementation?.set(options) { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            }
        } catch let error {
            rejectCall(call, error)
        }
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", SecurePreferencesPlugin.tag, "] ", error)
        call.reject(error.localizedDescription)
    }

    private func resolveCall(_ call: CAPPluginCall) {
        call.resolve()
    }

    private func resolveCall(_ call: CAPPluginCall, _ result: JSObject?) {
        if let result {
            call.resolve(result)
        } else {
            call.resolve()
        }
    }
}
