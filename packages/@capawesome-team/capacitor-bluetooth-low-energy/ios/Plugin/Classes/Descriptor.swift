import Foundation
import CoreBluetooth
import Capacitor

@objc public class Descriptor: NSObject {
    private var id: String

    init(_ descriptor: CBDescriptor) {
        self.id = BluetoothLowEnergyHelper.convertCBUUIDToString(uuid: descriptor.uuid)
    }

    init(_ descriptor: JSObject) throws {
        self.id = try Descriptor.getIdFromJSObject(descriptor)
    }

    private static func getIdFromJSObject(_ descriptor: JSObject) throws -> String {
        if let id = descriptor["id"] as? String {
            return id
        } else {
            throw CustomError.idMissing
        }
    }

    public func toJSObject() -> JSObject {
        var result = JSObject()
        result["id"] = id
        return result
    }
}
