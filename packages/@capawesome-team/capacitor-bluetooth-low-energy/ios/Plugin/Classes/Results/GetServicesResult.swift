import Foundation
import CoreBluetooth
import Capacitor

@objc public class GetServicesResult: NSObject, Result {
    let services: [Service]

    init(services: [CBService]) {
        self.services = services.map { Service($0) }
    }

    public func toJSObject() -> AnyObject {
        var servicesResult = JSArray()
        for service in services {
            servicesResult.append(service.toJSObject())
        }

        var result = JSObject()
        result["services"] = servicesResult
        return result as AnyObject
    }
}
