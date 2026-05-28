import Capacitor

@objc public class SetOptions: NSObject {
    let key: String
    let value: String

    init(_ call: CAPPluginCall) throws {
        guard let key = call.getString("key") else {
            throw CustomError.keyMissing
        }
        self.key = key

        guard let value = call.getString("value") else {
            throw CustomError.valueMissing
        }
        self.value = value

    }
}
