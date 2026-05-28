import Foundation
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(GeocoderPlugin)
public class GeocoderPlugin: CAPPlugin, CAPBridgedPlugin {
    public static let tag = "GeocoderPlugin"

    public let identifier = "GeocoderPlugin"
    public let jsName = "Geocoder"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "geocode", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "geodecode", returnType: CAPPluginReturnPromise)
    ]
    private let implementation = Geocoder()

    @objc func geocode(_ call: CAPPluginCall) {
        do {
            let options = try GeocodeOptions(call)
            try implementation.geocode(options) { result, error in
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

    @objc func geodecode(_ call: CAPPluginCall) {
        do {
            let options = try GeodecodeOptions(call)
            implementation.geodecode(options) { result, error in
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

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", GeocoderPlugin.tag, "] ", error)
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
