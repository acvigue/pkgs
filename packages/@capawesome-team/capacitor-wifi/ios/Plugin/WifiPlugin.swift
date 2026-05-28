import Foundation
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(WifiPlugin)
public class WifiPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "WifiPlugin"
    public let jsName = "Wifi"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "addNetwork", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "connect", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "disconnect", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getAvailableNetworks", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getIpAddress", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getRssi", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getScanResult", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getSsid", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isEnabled", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "startScan", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "checkPermissions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "requestPermissions", returnType: CAPPluginReturnPromise)
    ]
    public static let tag = "Wifi"
    public static let permissionLocation = "location"

    private var implementation: Wifi?

    override public func load() {
        self.implementation = Wifi(plugin: self)
    }

    @objc override public func checkPermissions(_ call: CAPPluginCall) {
        var locationResult: String
        switch implementation?.checkLocationPermission() {
        case .notDetermined:
            locationResult = "prompt"
        case .none, .restricted, .denied:
            locationResult = "denied"
        case .authorizedAlways, .authorizedWhenInUse:
            locationResult = "granted"
        @unknown default:
            locationResult = "prompt"
        }

        var result = JSObject()
        result[WifiPlugin.permissionLocation] = locationResult
        call.resolve(result)
    }

    @objc override public func requestPermissions(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSLocationWhenInUseUsageDescription") || !hasUsageDescription(forKey: "NSLocationAlwaysAndWhenInUseUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        var permissions = call.getArray("permissions", String.self) ?? []
        if permissions.isEmpty {
            permissions = [WifiPlugin.permissionLocation]
        }

        let group = DispatchGroup()
        if permissions.contains(WifiPlugin.permissionLocation) {
            if implementation?.checkLocationPermission() == .notDetermined {
                group.enter()
                implementation?.requestLocationPermission { _ in
                    group.leave()
                }
            }
        }

        group.notify(queue: DispatchQueue.main) {
            self.checkPermissions(call)
        }
    }

    @objc public func addNetwork(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSLocationWhenInUseUsageDescription") || !hasUsageDescription(forKey: "NSLocationAlwaysAndWhenInUseUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        if !isLocationPermissionGranted() {
            requestMissingPermission(call)
            return
        }

        guard let ssid = call.getString("ssid") else {
            call.reject(CustomError.ssidMissing.localizedDescription)
            return
        }
        let password = call.getString("password")

        let options = ConnectOptions(ssid: ssid, password: password)

        implementation?.connect(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, nil)
            }
        })
    }

    @objc public func connect(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSLocationWhenInUseUsageDescription") || !hasUsageDescription(forKey: "NSLocationAlwaysAndWhenInUseUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        if !isLocationPermissionGranted() {
            requestMissingPermission(call)
            return
        }

        guard let ssid = call.getString("ssid") else {
            call.reject(CustomError.ssidMissing.localizedDescription)
            return
        }
        let password = call.getString("password")

        let options = ConnectOptions(ssid: ssid, password: password)

        implementation?.connect(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, nil)
            }
        })
    }

    @objc public func disconnect(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSLocationWhenInUseUsageDescription") || !hasUsageDescription(forKey: "NSLocationAlwaysAndWhenInUseUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        if !isLocationPermissionGranted() {
            requestMissingPermission(call)
            return
        }

        let ssid = call.getString("ssid")

        let options = DisconnectOptions(ssid: ssid)

        implementation?.disconnect(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, nil)
            }
        })
    }

    @objc public func getAvailableNetworks(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc public func getIpAddress(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSLocationWhenInUseUsageDescription") || !hasUsageDescription(forKey: "NSLocationAlwaysAndWhenInUseUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        if !isLocationPermissionGranted() {
            requestMissingPermission(call)
            return
        }

        implementation?.getIpAddress(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc public func getRssi(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc public func getScanResult(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc public func getSsid(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSLocationWhenInUseUsageDescription") || !hasUsageDescription(forKey: "NSLocationAlwaysAndWhenInUseUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        if !isLocationPermissionGranted() {
            requestMissingPermission(call)
            return
        }

        switch implementation?.checkLocationPermission() {
        case .authorizedAlways, .authorizedWhenInUse:
            implementation?.getSsid(completion: { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            })
        case .notDetermined:
            implementation?.requestLocationPermission { _ in
                self.getSsid(call)
            }
        case .none, .restricted, .denied:
            self.rejectCall(call, CustomError.locationPermissionDenied)
        @unknown default:
            self.rejectCall(call, CustomError.locationPermissionDenied)
        }
    }

    @objc public func isEnabled(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc public func startScan(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    private func isLocationPermissionGranted() -> Bool {
        switch implementation?.checkLocationPermission() {
        case .authorizedAlways, .authorizedWhenInUse:
            return true
        default:
            return false
        }
    }

    private func requestMissingPermission(_ call: CAPPluginCall) {
        let status = implementation?.checkLocationPermission()

        if status == .denied || status == .restricted {
            rejectCall(call, CustomError.locationPermissionDenied)
        }

        if implementation?.checkLocationPermission() == .notDetermined {
            implementation?.requestLocationPermission { _ in
                let resolvedStatus = self.implementation?.checkLocationPermission()
                if resolvedStatus == .authorizedAlways || resolvedStatus == .authorizedWhenInUse {
                    switch call.methodName {
                    case "addNetwork":
                        self.addNetwork(call)
                    case "connect":
                        self.connect(call)
                    case "disconnect":
                        self.disconnect(call)
                    case "getIpAddress":
                        self.getIpAddress(call)
                    case "getSsid":
                        self.getSsid(call)
                    default:
                        break
                    }
                } else {
                    self.rejectCall(call, CustomError.locationPermissionDenied)
                }
            }
        }
    }

    private func hasUsageDescription(forKey key: String) -> Bool {
        return Bundle.main.object(forInfoDictionaryKey: key) is String
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", WifiPlugin.tag, "] ", error)
        call.reject(error.localizedDescription)
    }

    private func resolveCall(_ call: CAPPluginCall, _ result: Result?) {
        if let result = result?.toJSObject() as? JSObject {
            call.resolve(result)
        } else {
            call.resolve()
        }
    }
}
