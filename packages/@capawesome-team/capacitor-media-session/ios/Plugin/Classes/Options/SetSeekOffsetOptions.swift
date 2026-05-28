import Capacitor

@objc class SetSeekOffsetOptions: NSObject {
    let seekBackwardOffset: Int?
    let seekForwardOffset: Int?

    init(_ call: CAPPluginCall) throws {
        self.seekBackwardOffset = try SetSeekOffsetOptions.getOffsetFromCall(call, key: "seekBackwardOffset")
        self.seekForwardOffset = try SetSeekOffsetOptions.getOffsetFromCall(call, key: "seekForwardOffset")
    }

    private static func getOffsetFromCall(_ call: CAPPluginCall, key: String) throws -> Int? {
        guard let value = call.getInt(key) else {
            return nil
        }
        if value <= 0 {
            if key == "seekForwardOffset" {
                throw CustomError.seekForwardOffsetInvalid
            } else {
                throw CustomError.seekBackwardOffsetInvalid
            }
        }
        return value
    }
}
