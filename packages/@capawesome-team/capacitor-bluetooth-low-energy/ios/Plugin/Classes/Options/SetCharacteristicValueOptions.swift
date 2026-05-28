import Foundation
import CoreBluetooth
import Capacitor

@objc public class SetCharacteristicValueOptions: NSObject {
    public let characteristicId: CBUUID
    public let serviceId: CBUUID
    public let value: Data

    init(_ call: CAPPluginCall) throws {
        self.characteristicId = try SetCharacteristicValueOptions.getCharacteristicIdFromCall(call)
        self.serviceId = try SetCharacteristicValueOptions.getServiceIdFromCall(call)
        self.value = try SetCharacteristicValueOptions.getValueFromCall(call)
    }

    private static func getCharacteristicIdFromCall(_ call: CAPPluginCall) throws -> CBUUID {
        if let characteristicId = call.getString("characteristicId") {
            return CBUUID(string: characteristicId)
        } else {
            throw CustomError.characteristicIdMissing
        }
    }

    private static func getServiceIdFromCall(_ call: CAPPluginCall) throws -> CBUUID {
        if let serviceId = call.getString("serviceId") {
            return CBUUID(string: serviceId)
        } else {
            throw CustomError.serviceIdMissing
        }
    }

    private static func getValueFromCall(_ call: CAPPluginCall) throws -> Data {
        if let value = call.getArray("value") as? [UInt8] {
            return BluetoothLowEnergyHelper.convertJsonArrayToData(values: value)
        } else {
            throw CustomError.valueMissing
        }
    }
}
