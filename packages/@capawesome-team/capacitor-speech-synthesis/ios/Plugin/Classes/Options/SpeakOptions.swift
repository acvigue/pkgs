import Foundation
import Capacitor

@objc public class SpeakOptions: NSObject {
    public let audioSessionCategory: AudioSessionCategory
    public let language: String?
    public let pitch: Float
    public let queueStrategy: QueueStrategy
    public let rate: Float
    public let text: String
    public let voiceId: String?
    public let volume: Float

    init(_ call: CAPPluginCall) throws {
        self.audioSessionCategory = AudioSessionCategory.fromString(call.getString("audioSessionCategory"))
        self.language = call.getString("language")
        self.pitch = call.getFloat("pitch") ?? 1.0
        self.queueStrategy = call.getInt("queueStrategy") == 1 ? .flush : .add
        self.rate = call.getFloat("rate") ?? 1.0
        if let text = call.getString("text") {
            self.text = text
        } else {
            throw CustomError.textMissing
        }
        self.voiceId = call.getString("voiceId")
        self.volume = call.getFloat("volume") ?? 1.0
    }
}
