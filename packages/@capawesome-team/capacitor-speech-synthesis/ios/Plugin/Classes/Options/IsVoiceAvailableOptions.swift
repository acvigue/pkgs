import Foundation
import Capacitor

@objc public class IsVoiceAvailableOptions: NSObject {
    public let voiceId: String

    init(call: CAPPluginCall) throws {
        self.voiceId = try IsVoiceAvailableOptions.getVoiceId(call)
    }

    private static func getVoiceId(_ call: CAPPluginCall) throws -> String {
        guard let voiceId = call.getString("voiceId") else {
            throw CustomError.voiceIdMissing
        }
        return voiceId
    }
}
