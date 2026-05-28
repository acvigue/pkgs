import Capacitor

@objc public class KeysResult: NSObject, Result {
    private let keys: [String]

    init(_ keys: [String]) {
        self.keys = keys
    }

    public func toJSObject() -> AnyObject {
        var keysResult = JSArray()
        for key in keys {
            keysResult.append(key)
        }

        var result = JSObject()
        result["keys"] = keysResult
        return result as AnyObject
    }
}
