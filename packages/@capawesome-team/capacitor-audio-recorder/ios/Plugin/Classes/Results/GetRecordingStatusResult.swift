import Foundation
import Capacitor

@objc public class GetRecordingStatusResult: NSObject, Result {
    let status: RecordingStatus

    init(status: RecordingStatus) {
        self.status = status
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["status"] = status.rawValue
        return result as AnyObject
    }
}
