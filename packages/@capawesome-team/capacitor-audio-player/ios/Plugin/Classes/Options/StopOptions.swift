import Capacitor

@objc public class StopOptions: NSObject {
    let deactivateAudioSession: Bool

    init(_ call: CAPPluginCall) throws {
        self.deactivateAudioSession = call.getBool("deactivateAudioSession") ?? true
    }
}
