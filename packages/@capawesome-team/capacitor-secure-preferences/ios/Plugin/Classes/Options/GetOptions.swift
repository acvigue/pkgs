import Capacitor

@objc public class GetOptions: NSObject {
    let key: String

    init(_ call: CAPPluginCall) throws {
        guard let key = call.getString("key") else {
            throw CustomError.keyMissing
        }
        self.key = key
    }
}
