import Foundation
import Capacitor

@objc public class SharedFile: NSObject, Result {
    private let mimeType: String?
    private let name: String?
    private let uri: String

    init(mimeType: String? = nil, name: String? = nil, uri: String) {
        self.mimeType = mimeType
        self.name = name
        self.uri = uri
    }

    @objc public func getMimeType() -> String? {
        return mimeType
    }

    @objc public func getName() -> String? {
        return name
    }

    @objc public func getUri() -> String {
        return uri
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["mimeType"] = mimeType
        result["name"] = name
        result["uri"] = uri
        return result as AnyObject
    }
}
