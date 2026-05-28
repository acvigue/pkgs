import Foundation
import CoreBluetooth
import Capacitor

@objc public class Characteristic: NSObject {
    public let descriptors: [Descriptor]
    public let id: CBUUID
    public let permissions: CBAttributePermissions?
    public let properties: CBCharacteristicProperties

    init(_ characteristic: CBCharacteristic) {
        self.descriptors = characteristic.descriptors?.map { Descriptor($0) } ?? []
        self.id = characteristic.uuid
        self.permissions = nil
        self.properties = characteristic.properties
    }

    init(_ characteristic: JSObject) throws {
        self.descriptors = []
        self.id = try Characteristic.getIdFromJSObject(characteristic)
        self.permissions = try Characteristic.getPermissionsFromJSObject(characteristic)
        self.properties = try Characteristic.getPropertiesFromJSObject(characteristic)
    }

    private static func getIdFromJSObject(_ characteristic: JSObject) throws -> CBUUID {
        if let id = characteristic["id"] as? String {
            return CBUUID(string: id)
        } else {
            throw CustomError.idMissing
        }
    }

    private static func getPermissionsFromJSObject(_ characteristic: JSObject) throws -> CBAttributePermissions {
        var permissions: CBAttributePermissions = []
        if let permissionsObject = characteristic["permissions"] as? JSObject {
            if let read = permissionsObject["read"] as? Bool, read {
                permissions.insert(.readable)
            }
            if let readEncrypted = permissionsObject["readEncrypted"] as? Bool, readEncrypted {
                permissions.insert(.readEncryptionRequired)
            }
            if let write = permissionsObject["write"] as? Bool, write {
                permissions.insert(.writeable)
            }
            if let writeEncrypted = permissionsObject["writeEncrypted"] as? Bool, writeEncrypted {
                permissions.insert(.writeEncryptionRequired)
            }
        }
        return permissions
    }

    private static func getPropertiesFromJSObject(_ characteristic: JSObject) throws -> CBCharacteristicProperties {
        var properties: CBCharacteristicProperties = []
        if let propertiesObject = characteristic["properties"] as? JSObject {
            if let broadcast = propertiesObject["broadcast"] as? Bool, broadcast {
                properties.insert(.broadcast)
            }
            if let read = propertiesObject["read"] as? Bool, read {
                properties.insert(.read)
            }
            if let write = propertiesObject["write"] as? Bool, write {
                properties.insert(.write)
            }
            if let writeWithoutResponse = propertiesObject["writeWithoutResponse"] as? Bool, writeWithoutResponse {
                properties.insert(.writeWithoutResponse)
            }
            if let notify = propertiesObject["notify"] as? Bool, notify {
                properties.insert(.notify)
            }
            if let indicate = propertiesObject["indicate"] as? Bool, indicate {
                properties.insert(.indicate)
            }
            if let authenticatedSignedWrites = propertiesObject["authenticatedSignedWrites"] as? Bool, authenticatedSignedWrites {
                properties.insert(.authenticatedSignedWrites)
            }
            if let extendedProperties = propertiesObject["extendedProperties"] as? Bool, extendedProperties {
                properties.insert(.extendedProperties)
            }
            if let notifyEncryptionRequired = propertiesObject["notifyEncryptionRequired"] as? Bool, notifyEncryptionRequired {
                properties.insert(.notifyEncryptionRequired)
            }
            if let indicateEncryptionRequired = propertiesObject["indicateEncryptionRequired"] as? Bool, indicateEncryptionRequired {
                properties.insert(.indicateEncryptionRequired)
            }
        }
        return properties
    }

    public func toCBMutableCharacteristicWithoutCBDescriptor() -> CBMutableCharacteristic {
        return CBMutableCharacteristic(type: id, properties: properties, value: nil, permissions: permissions ?? [])
    }

    public func toJSObject() -> JSObject {
        var descriptorsResult = JSArray()
        for descriptor in descriptors {
            descriptorsResult.append(descriptor.toJSObject())
        }

        var propertiesResult = JSObject()
        propertiesResult["broadcast"] = properties.contains(.broadcast)
        propertiesResult["read"] = properties.contains(.read)
        propertiesResult["writeWithoutResponse"] = properties.contains(.writeWithoutResponse)
        propertiesResult["write"] = properties.contains(.write)
        propertiesResult["notify"] = properties.contains(.notify)
        propertiesResult["indicate"] = properties.contains(.indicate)
        propertiesResult["authenticatedSignedWrites"] = properties.contains(.authenticatedSignedWrites)
        propertiesResult["extendedProperties"] = properties.contains(.extendedProperties)
        propertiesResult["notifyEncryptionRequired"] = properties.contains(.notifyEncryptionRequired)
        propertiesResult["indicateEncryptionRequired"] = properties.contains(.indicateEncryptionRequired)

        var result = JSObject()
        result["id"] = id.uuidString
        result["descriptors"] = descriptorsResult
        result["properties"] = propertiesResult
        return result
    }
}
