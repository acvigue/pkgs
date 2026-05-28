import Foundation
import CoreBluetooth
import Capacitor

@objc public class CharacteristicWriteRequestEvent: NSObject, Result {
    private var characteristicId: String
    private var serviceId: String
    private var value: [UInt8]

    init(characteristicId: String, serviceId: String, value: Data) {
        self.characteristicId = characteristicId
        self.serviceId = serviceId
        self.value = BluetoothLowEnergyHelper.convertDataToJsonArray(data: value)
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["characteristicId"] = characteristicId
        result["serviceId"] = serviceId
        result["value"] = value
        return result as AnyObject
    }
}
