import Foundation
import CoreBluetooth
import Capacitor

@objc public class Service: NSObject {
    public let characteristics: [Characteristic]
    public let id: CBUUID

    init(_ service: CBService) {
        self.characteristics = service.characteristics?.map { Characteristic($0) } ?? []
        self.id = service.uuid
    }

    init(_ service: JSObject) throws {
        self.characteristics = try Service.getCharacteristicsFromJSObject(service)
        self.id = try Service.getIdFromJSObject(service)
    }

    private static func getCharacteristicsFromJSObject(_ service: JSObject) throws -> [Characteristic] {
        if let characteristics = service["characteristics"] as? [JSObject] {
            return try characteristics.map { try Characteristic($0) }
        } else {
            return []
        }
    }

    private static func getIdFromJSObject(_ characteristic: JSObject) throws -> CBUUID {
        if let id = characteristic["id"] as? String {
            return CBUUID(string: id)
        } else {
            throw CustomError.idMissing
        }
    }

    public func toCBMutableServiceWithoutCBCharacteristics() -> CBMutableService {
        return CBMutableService(type: id, primary: true)
    }

    public func toJSObject() -> JSObject {
        var characteristicsResult = JSArray()
        for characteristic in characteristics {
            characteristicsResult.append(characteristic.toJSObject())
        }

        var result = JSObject()
        result["id"] = id.uuidString
        result["characteristics"] = characteristicsResult
        return result
    }
}
