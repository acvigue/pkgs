import Foundation
import Capacitor

@objc public class DecodeIdTokenResult: NSObject, Result {
    private let header: [String: Any]
    private let payload: [String: Any]

    init(header: [String: Any], payload: [String: Any]) {
        self.header = header
        self.payload = payload
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["header"] = JSTypes.coerceDictionaryToJSObject(header)
        result["payload"] = JSTypes.coerceDictionaryToJSObject(payload)
        return result as AnyObject
    }
}
