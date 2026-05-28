import Foundation
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(BiometricsPlugin)
public class BiometricsPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "BiometricsPlugin"
    public let jsName = "Biometrics"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "authenticate", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "cancelAuthentication", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "enroll", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getAuthenticationType", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getBiometricStrengthLevel", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getBiometricType", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "hasDeviceCredential", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isEnrolled", returnType: CAPPluginReturnPromise)
    ]

    public let tag = "Biometrics"

    private let implementation = Biometrics()

    @objc func authenticate(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSFaceIDUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        let options = AuthenticateOptions(call)
        implementation.authenticate(options) { error in
            if let error = error {
                self.rejectCall(call, error)
                return
            }
            self.resolveCall(call)
        }
    }

    @objc func cancelAuthentication(_ call: CAPPluginCall) {
        implementation.cancelAuthentication { error in
            if let error = error {
                self.rejectCall(call, error)
                return
            }
            self.resolveCall(call)
        }
    }

    @objc func enroll(_ call: CAPPluginCall) {
        rejectCallAsUnimplemented(call)
    }

    @objc func getAuthenticationType(_ call: CAPPluginCall) {
        rejectCallAsUnimplemented(call)
    }

    @objc func getBiometricStrengthLevel(_ call: CAPPluginCall) {
        rejectCallAsUnimplemented(call)
    }

    @objc func getBiometricType(_ call: CAPPluginCall) {
        implementation.getBiometricType { result in
            if let result = result.toJSObject() as? JSObject {
                self.resolveCall(call, result)
            }
        }
    }

    @objc func hasDeviceCredential(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSFaceIDUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        implementation.hasDeviceCredential { result in
            if let result = result.toJSObject() as? JSObject {
                self.resolveCall(call, result)
            }
        }
    }

    @objc func isAvailable(_ call: CAPPluginCall) {

        implementation.isAvailable { result in
            if let result = result.toJSObject() as? JSObject {
                self.resolveCall(call, result)
            }
        }
    }

    @objc func isEnrolled(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSFaceIDUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        implementation.isEnrolled { result in
            if let result = result.toJSObject() as? JSObject {
                self.resolveCall(call, result)
            }
        }
    }

    private func hasUsageDescription(forKey key: String) -> Bool {
        return Bundle.main.object(forInfoDictionaryKey: key) is String
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", self.tag, "] ", error)
        if let error = error as? CustomError {
            call.reject(error.localizedDescription, error.code)
        } else {
            call.reject(error.localizedDescription)
        }
    }

    private func rejectCallAsUnimplemented(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on this platform.")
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
