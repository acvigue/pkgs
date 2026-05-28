import Foundation
import Capacitor

@objc public class StopListeningOptions: NSObject {
    private var deactivateAudioSession: Bool

    init(call: CAPPluginCall) {
        self.deactivateAudioSession = call.getBool("deactivateAudioSession") ?? true
    }

    public func getDeactivateAudioSession() -> Bool {
        return deactivateAudioSession
    }
}
