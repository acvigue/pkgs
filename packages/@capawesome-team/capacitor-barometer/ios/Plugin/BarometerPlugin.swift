import Foundation
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(BarometerPlugin)
public class BarometerPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "BarometerPlugin"
    public let jsName = "Barometer"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "getMeasurement", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "startMeasurementUpdates", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "stopMeasurementUpdates", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "checkPermissions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "requestPermissions", returnType: CAPPluginReturnPromise)
    ]

    public static let measurementEvent = "measurement"

    public static let tag = "BarometerPlugin"

    private var implementation: Barometer?

    override public func load() {
        self.implementation = Barometer(plugin: self)
    }

    @objc func getMeasurement(_ call: CAPPluginCall) {
        do {
            if !hasUsageDescription(forKey: "NSMotionUsageDescription") {
                rejectCall(call, CustomError.privacyDescriptionsMissing)
                return
            }

            implementation?.getMeasurement { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call, result)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func isAvailable(_ call: CAPPluginCall) {
        do {
            if !hasUsageDescription(forKey: "NSMotionUsageDescription") {
                rejectCall(call, CustomError.privacyDescriptionsMissing)
                return
            }

            implementation?.isAvailable { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call, result)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func startMeasurementUpdates(_ call: CAPPluginCall) {
        do {
            if !hasUsageDescription(forKey: "NSMotionUsageDescription") {
                rejectCall(call, CustomError.privacyDescriptionsMissing)
                return
            }

            implementation?.startMeasurementUpdates { error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func stopMeasurementUpdates(_ call: CAPPluginCall) {
        do {
            implementation?.stopMeasurementUpdates { error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc override public func checkPermissions(_ call: CAPPluginCall) {
        do {
            if !hasUsageDescription(forKey: "NSMotionUsageDescription") {
                rejectCall(call, CustomError.privacyDescriptionsMissing)
                return
            }

            implementation?.checkPermissions { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call, result)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc override public func removeAllListeners(_ call: CAPPluginCall) {
        super.removeAllListeners(call)
        implementation?.stopMeasurementUpdates()
    }

    @objc override public func requestPermissions(_ call: CAPPluginCall) {
        do {
            if !hasUsageDescription(forKey: "NSMotionUsageDescription") {
                rejectCall(call, CustomError.privacyDescriptionsMissing)
                return
            }

            implementation?.requestPermissions { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call, result)
            }
        } catch {
            rejectCall(call, error)
        }
    }

    @objc func handleMeasurementEvent(_ event: Measurement) {
        if let data = event.toJSObject() as? JSObject {
            notifyListeners(BarometerPlugin.measurementEvent, data: data)
        }
    }

    private func hasUsageDescription(forKey key: String) -> Bool {
        return Bundle.main.object(forInfoDictionaryKey: key) is String
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", BarometerPlugin.tag, "] ", error)
        call.reject(error.localizedDescription)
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
