import Foundation
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(BluetoothLowEnergyPlugin)
public class BluetoothLowEnergyPlugin: CAPPlugin, CAPBridgedPlugin {
    public static let tag = "BluetoothLowEnergyPlugin"

    public let identifier = "BluetoothLowEnergyPlugin"
    public let jsName = "BluetoothLowEnergy"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "connect", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "createBond", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "disconnect", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "discoverServices", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getConnectedDevices", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getServices", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "initialize", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isBonded", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isEnabled", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isLocationEnabled", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "openAppSettings", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "openBluetoothSettings", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "openLocationSettings", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "readCharacteristic", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "readDescriptor", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "readRssi", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "requestConnectionPriority", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "requestMtu", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "setCharacteristicValue", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "startAdvertising", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "startCharacteristicNotifications", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "startForegroundService", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "startScan", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "stopAdvertising", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "stopCharacteristicNotifications", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "stopForegroundService", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "stopScan", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "writeCharacteristic", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "writeDescriptor", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "checkPermissions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "requestPermissions", returnType: CAPPluginReturnPromise)
    ]
    public let eventCharacteristicChanged = "characteristicChanged"
    public let eventCharacteristicWriteRequest = "characteristicWriteRequest"
    public let eventDeviceConnected = "deviceConnected"
    public let eventDeviceDisconnected = "deviceDisconnected"
    public let eventDeviceScanned = "deviceScanned"

    private var implementation: BluetoothLowEnergy?

    override public func load() {
        implementation = BluetoothLowEnergy(plugin: self)
    }

    @objc func connect(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        guard let deviceId = call.getString("deviceId") else {
            call.reject(CustomError.deviceIdMissing.localizedDescription)
            return
        }

        let autoReconnect = call.getBool("autoReconnect") ?? false

        let options = ConnectOptions(deviceId: deviceId, autoReconnect: autoReconnect)

        implementation?.connect(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func createBond(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc func disconnect(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        guard let deviceId = call.getString("deviceId") else {
            call.reject(CustomError.deviceIdMissing.localizedDescription)
            return
        }

        let options = DisconnectOptions(deviceId: deviceId)

        implementation?.disconnect(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func discoverServices(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        guard let deviceId = call.getString("deviceId") else {
            call.reject(CustomError.deviceIdMissing.localizedDescription)
            return
        }

        let options = DiscoverServicesOptions(deviceId: deviceId)

        implementation?.discoverServices(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func getConnectedDevices(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        implementation?.getConnectedDevices(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func getServices(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        guard let deviceId = call.getString("deviceId") else {
            call.reject(CustomError.deviceIdMissing.localizedDescription)
            return
        }

        let options = GetServicesOptions(deviceId: deviceId)

        implementation?.getServices(options, completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func initialize(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        let options = InitializeOptions(call)

        implementation?.initialize(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func isAvailable(_ call: CAPPluginCall) {
        let result = IsAvailableResult(isAvailable: true)
        resolveCall(call, result)
    }

    @objc func isBonded(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc func isEnabled(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }

        implementation?.isEnabled(completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func isLocationEnabled(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc func openAppSettings(_ call: CAPPluginCall) {
        implementation?.openAppSettings(completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func openBluetoothSettings(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc func openLocationSettings(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc func readCharacteristic(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        guard let characteristicId = call.getString("characteristicId") else {
            call.reject(CustomError.characteristicIdMissing.localizedDescription)
            return
        }
        guard let deviceId = call.getString("deviceId") else {
            call.reject(CustomError.deviceIdMissing.localizedDescription)
            return
        }
        guard let serviceId = call.getString("serviceId") else {
            call.reject(CustomError.serviceIdMissing.localizedDescription)
            return
        }

        let options = ReadCharacteristicOptions(characteristicId: characteristicId, deviceId: deviceId, serviceId: serviceId)

        implementation?.readCharacteristic(options, completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func readDescriptor(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        guard let characteristicId = call.getString("characteristicId") else {
            call.reject(CustomError.characteristicIdMissing.localizedDescription)
            return
        }
        guard let descriptorId = call.getString("descriptorId") else {
            call.reject(CustomError.descriptorIdMissing.localizedDescription)
            return
        }
        guard let deviceId = call.getString("deviceId") else {
            call.reject(CustomError.deviceIdMissing.localizedDescription)
            return
        }
        guard let serviceId = call.getString("serviceId") else {
            call.reject(CustomError.serviceIdMissing.localizedDescription)
            return
        }

        let options = ReadDescriptorOptions(characteristicId: characteristicId, descriptorId: descriptorId, deviceId: deviceId, serviceId: serviceId)

        implementation?.readDescriptor(options, completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func readRssi(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        guard let deviceId = call.getString("deviceId") else {
            call.reject(CustomError.deviceIdMissing.localizedDescription)
            return
        }

        let options = ReadRssiOptions(deviceId: deviceId)

        implementation?.readRssi(options, completion: { result, error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call, result)
            }
        })
    }

    @objc func requestConnectionPriority(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc func requestMtu(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc func setCharacteristicValue(_ call: CAPPluginCall) {
        do {
            if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
                rejectCall(call, CustomError.privacyDescriptionsMissing)
                return
            }
            if let implementation = implementation, !implementation.isAdvertiserInitialized() {
                handleAdvertiserInitialization(call)
                return
            }

            let options = try SetCharacteristicValueOptions(call)

            implementation?.setCharacteristicValue(options, completion: { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            })
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func startAdvertising(_ call: CAPPluginCall) {
        do {
            if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
                rejectCall(call, CustomError.privacyDescriptionsMissing)
                return
            }
            if let implementation = implementation, !implementation.isAdvertiserInitialized() {
                handleAdvertiserInitialization(call)
                return
            }

            let options = try StartAdvertisingOptions(call)

            implementation?.startAdvertising(options, completion: { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            })
        } catch {
            self.rejectCall(call, error)
        }
    }

    @objc func startCharacteristicNotifications(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        guard let characteristicId = call.getString("characteristicId") else {
            call.reject(CustomError.characteristicIdMissing.localizedDescription)
            return
        }
        guard let deviceId = call.getString("deviceId") else {
            call.reject(CustomError.deviceIdMissing.localizedDescription)
            return
        }
        guard let serviceId = call.getString("serviceId") else {
            call.reject(CustomError.serviceIdMissing.localizedDescription)
            return
        }

        let options = StartCharacteristicNotificationsOptions(characteristicId: characteristicId, deviceId: deviceId, serviceId: serviceId)

        implementation?.startCharacteristicNotifications(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func startForegroundService(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc func startScan(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        let serviceIds = call.getArray("serviceIds") as? [String]

        let options = StartScanOptions(serviceIds: serviceIds)

        implementation?.startScan(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func stopAdvertising(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isAdvertiserInitialized() {
            handleAdvertiserInitialization(call)
            return
        }

        implementation?.stopAdvertising(completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func stopCharacteristicNotifications(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        guard let characteristicId = call.getString("characteristicId") else {
            call.reject(CustomError.characteristicIdMissing.localizedDescription)
            return
        }
        guard let deviceId = call.getString("deviceId") else {
            call.reject(CustomError.deviceIdMissing.localizedDescription)
            return
        }
        guard let serviceId = call.getString("serviceId") else {
            call.reject(CustomError.serviceIdMissing.localizedDescription)
            return
        }

        let options = StopCharacteristicNotificationsOptions(characteristicId: characteristicId, deviceId: deviceId, serviceId: serviceId)

        implementation?.stopCharacteristicNotifications(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func stopForegroundService(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
    }

    @objc func stopScan(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        implementation?.stopScan(completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func writeCharacteristic(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        guard let characteristicId = call.getString("characteristicId") else {
            call.reject(CustomError.characteristicIdMissing.localizedDescription)
            return
        }
        guard let deviceId = call.getString("deviceId") else {
            call.reject(CustomError.deviceIdMissing.localizedDescription)
            return
        }
        guard let serviceId = call.getString("serviceId") else {
            call.reject(CustomError.serviceIdMissing.localizedDescription)
            return
        }
        let type = call.getString("type")
        guard let value = call.getArray("value") as? [UInt8] else {
            call.reject(CustomError.valueMissing.localizedDescription)
            return
        }

        let options = WriteCharacteristicOptions(characteristicId: characteristicId, deviceId: deviceId, serviceId: serviceId, type: type, value: value)

        implementation?.writeCharacteristic(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc func writeDescriptor(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NSBluetoothAlwaysUsageDescription") {
            rejectCall(call, CustomError.privacyDescriptionsMissing)
            return
        }
        if let implementation = implementation, !implementation.isCbCentralManagerInitialized() {
            handleCbCentralManagerInitialization(call)
            return
        }

        guard let characteristicId = call.getString("characteristicId") else {
            call.reject(CustomError.characteristicIdMissing.localizedDescription)
            return
        }
        guard let descriptorId = call.getString("descriptorId") else {
            call.reject(CustomError.descriptorIdMissing.localizedDescription)
            return
        }
        guard let deviceId = call.getString("deviceId") else {
            call.reject(CustomError.deviceIdMissing.localizedDescription)
            return
        }
        guard let serviceId = call.getString("serviceId") else {
            call.reject(CustomError.serviceIdMissing.localizedDescription)
            return
        }
        guard let value = call.getArray("value") as? [UInt8] else {
            call.reject(CustomError.valueMissing.localizedDescription)
            return
        }

        let options = WriteDescriptorOptions(characteristicId: characteristicId, descriptorId: descriptorId, deviceId: deviceId, serviceId: serviceId, value: value)

        implementation?.writeDescriptor(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    @objc override public func checkPermissions(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
        // implementation?.checkPermissions(completion: { permission in
        //     call.resolve([
        //         "bluetooth": permission
        //     ])
        // })
    }

    @objc override public func requestPermissions(_ call: CAPPluginCall) {
        call.unimplemented("Not implemented on iOS.")
        // implementation?.requestPermissions(completion: { granted, error in
        //     if let error = error {
        //         CAPLog.print("[", self.tag, "] ", error)
        //         call.reject(error.localizedDescription)
        //         return
        //     }
        //     call.resolve(["receive": granted ? "granted" : "denied"])
        // })
    }

    func notifyCharacteristicChangedListener(event: CharacteristicChangedEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(eventCharacteristicChanged, data: event)
        }
    }

    func notifyCharacteristicWriteRequestListener(event: CharacteristicWriteRequestEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(eventCharacteristicWriteRequest, data: event)
        }
    }

    func notifyDeviceConnectedListener(event: DeviceConnectedEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(eventDeviceConnected, data: event)
        }
    }

    func notifyDeviceDisconnectedListener(event: DeviceDisconnectedEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(eventDeviceDisconnected, data: event)
        }
    }

    func notifyDeviceScannedListener(event: DeviceScannedEvent) {
        if let event = event.toJSObject() as? JSObject {
            notifyListeners(eventDeviceScanned, data: event)
        }
    }

    private func hasUsageDescription(forKey key: String) -> Bool {
        return Bundle.main.object(forInfoDictionaryKey: key) is String
    }

    private func handleAdvertiserInitialization(_ call: CAPPluginCall) {
        implementation?.initialize(InitializeOptions(isPeripheralMode: true)) { error in
            if let error = error {
                self.rejectCall(call, error)
                return
            }

            switch call.methodName {
            case "setCharacteristicValue":
                self.setCharacteristicValue(call)
            case "startAdvertising":
                self.startAdvertising(call)
            case "stopAdvertising":
                self.stopAdvertising(call)
            default:
                self.rejectCall(call, CustomError.initializationFailed)
            }
        }
    }

    private func handleCbCentralManagerInitialization(_ call: CAPPluginCall) {
        implementation?.initialize(InitializeOptions(isPeripheralMode: false)) { error in
            if let error = error {
                self.rejectCall(call, error)
                return
            }

            switch call.methodName {
            case "connect":
                self.connect(call)
            case "disconnect":
                self.disconnect(call)
            case "discoverServices":
                self.discoverServices(call)
            case "getConnectedDevices":
                self.getConnectedDevices(call)
            case "getServices":
                self.getServices(call)
            case "readCharacteristic":
                self.readCharacteristic(call)
            case "readDescriptor":
                self.readDescriptor(call)
            case "readRssi":
                self.readRssi(call)
            case "startCharacteristicNotifications":
                self.startCharacteristicNotifications(call)
            case "startScan":
                self.startScan(call)
            case "stopCharacteristicNotifications":
                self.stopCharacteristicNotifications(call)
            case "stopScan":
                self.stopScan(call)
            case "writeCharacteristic":
                self.writeCharacteristic(call)
            case "writeDescriptor":
                self.writeDescriptor(call)
            default:
                self.rejectCall(call, CustomError.initializationFailed)
            }
        }
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", BluetoothLowEnergyPlugin.tag, "] ", error)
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
