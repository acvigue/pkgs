import Foundation
import Capacitor
import CoreBluetooth

@objc public class BluetoothLowEnergyAdvertiser: NSObject {
    private let implementation: BluetoothLowEnergy

    private var manager: CBPeripheralManager?
    private var savedInitializeCallback: ((Error?) -> Void)?
    private var savedStartAdvertisingCallback: ((Error?) -> Void)?
    private var mutableCharacteristics: [CBUUID: CBMutableCharacteristic] = [:] // We need to keep a reference to the mutable characteristics

    init(implementation: BluetoothLowEnergy) {
        self.implementation = implementation
    }

    @objc public func initialize(completion: @escaping (_ error: Error?) -> Void) {
        manager = CBPeripheralManager(delegate: self, queue: nil)
        savedInitializeCallback = completion
    }

    @objc public func isEnabled() -> Bool {
        return manager?.state == .poweredOn
    }

    @objc public func setCharacteristicValue(_ options: SetCharacteristicValueOptions, completion: @escaping (_ error: Error?) -> Void) {
        let mutableCharacteristic = mutableCharacteristics[options.characteristicId]
        guard let mutableCharacteristic = mutableCharacteristic else {
            completion(CustomError.characteristicNotFound)
            return
        }
        // Update the value of the characteristic
        mutableCharacteristic.value = options.value
        // Notify subscribed centrals that the value has been updated
        manager?.updateValue(options.value, for: mutableCharacteristic, onSubscribedCentrals: nil)
        // Call the completion callback
        completion(nil)
    }

    @objc public func startAdvertising(_ options: StartAdvertisingOptions, completion: @escaping (_ error: Error?) -> Void) {
        if let manager = manager {
            for service in options.services {
                var mutableCharacteristics: [CBMutableCharacteristic] = []
                for characteristic in service.characteristics {
                    let mutableCharacteristic = characteristic.toCBMutableCharacteristicWithoutCBDescriptor()
                    mutableCharacteristics.append(mutableCharacteristic)
                    self.mutableCharacteristics[characteristic.id] = mutableCharacteristic
                }
                let mutableService = service.toCBMutableServiceWithoutCBCharacteristics()
                mutableService.characteristics = mutableCharacteristics
                manager.add(mutableService)
            }
            // Set the completion callback
            savedStartAdvertisingCallback = completion
            // Start advertising
            manager.startAdvertising([
                CBAdvertisementDataLocalNameKey: options.name,
                CBAdvertisementDataServiceUUIDsKey: options.services.map { $0.id }
            ])
        }
    }

    @objc public func stopAdvertising(completion: @escaping (_ error: Error?) -> Void) {
        if let manager = manager {
            manager.removeAllServices()
            manager.stopAdvertising()
        }
        completion(nil)
    }
}

extension BluetoothLowEnergyAdvertiser: CBPeripheralManagerDelegate {
    public func peripheralManagerDidUpdateState(_ peripheral: CBPeripheralManager) {
        CAPLog.print("[", BluetoothLowEnergyPlugin.tag, "] ", "Bluetooth state updated to: ", peripheral.state.rawValue)
        switch peripheral.state {
        case .poweredOn:
            savedInitializeCallback?(nil)
        case .poweredOff:
            savedInitializeCallback?(CustomError.bluetoothOff)
        case .resetting:
            break
        case .unauthorized:
            savedInitializeCallback?(CustomError.bluetoothUnauthorized)
        case .unknown:
            break
        case .unsupported:
            savedInitializeCallback?(CustomError.bluetoothUnsupported)
        @unknown default:
            CAPLog.print("Bluetooth is unknown")
        }
    }

    public func peripheralManager(_ peripheral: CBPeripheralManager, didAdd service: CBService, error: Error?) {
        CAPLog.print("[", BluetoothLowEnergyPlugin.tag, "] ", "Service added: ", service.uuid.uuidString)
    }

    public func peripheralManagerDidStartAdvertising(_ peripheral: CBPeripheralManager, error: Error?) {
        CAPLog.print("[", BluetoothLowEnergyPlugin.tag, "] ", "Advertising started")
        savedStartAdvertisingCallback?(error)
    }

    public func peripheralManager(_ peripheral: CBPeripheralManager, central: CBCentral, didSubscribeTo characteristic: CBCharacteristic) {
        CAPLog.print("[", BluetoothLowEnergyPlugin.tag, "] ", "Central subscribed to characteristic: ", characteristic.uuid.uuidString)
    }

    public func peripheralManager(_ peripheral: CBPeripheralManager, didReceiveWrite requests: [CBATTRequest]) {
        CAPLog.print("[", BluetoothLowEnergyPlugin.tag, "] ", "Received write requests: ", requests.count)
        for request in requests {
            let characteristic = request.characteristic
            guard let service = request.characteristic.service else {
                continue
            }
            guard let value = request.value else {
                continue
            }
            let event = CharacteristicWriteRequestEvent(
                characteristicId: characteristic.uuid.uuidString,
                serviceId: service.uuid.uuidString,
                value: value
            )
            implementation.notifyCharacteristicWriteRequestListener(event: event)
        }
        if let request = requests.first {
            // This should only called onc, see https://developer.apple.com/documentation/corebluetooth/cbperipheralmanagerdelegate/peripheralmanager(_:didreceivewrite:)
            peripheral.respond(to: request, withResult: .success)
        }
    }

    public func peripheralManager(_ peripheral: CBPeripheralManager, didReceiveRead request: CBATTRequest) {
        CAPLog.print("[", BluetoothLowEnergyPlugin.tag, "] ", "Received read request: ", request.characteristic.uuid.uuidString)
        let characteristic = request.characteristic
        // Set the value of the characteristic as the response value
        request.value = characteristic.value
        // Respond to the request
        peripheral.respond(to: request, withResult: .success)
    }

    public func peripheralManager(_ peripheral: CBPeripheralManager, central: CBCentral, didUnsubscribeFrom characteristic: CBCharacteristic) {
        CAPLog.print("[", BluetoothLowEnergyPlugin.tag, "] ", "Central unsubscribed from characteristic: ", characteristic.uuid.uuidString)
    }

    public func peripheralManagerIsReady(toUpdateSubscribers peripheral: CBPeripheralManager) {
        CAPLog.print("[", BluetoothLowEnergyPlugin.tag, "] ", "Peripheral manager is ready to update subscribers")
    }
}
