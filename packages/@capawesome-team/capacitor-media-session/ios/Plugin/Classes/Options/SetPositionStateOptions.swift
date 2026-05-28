import Capacitor

@objc class SetPositionStateOptions: NSObject {
    let duration: Double?
    let playbackRate: Double
    let position: Double

    init(_ call: CAPPluginCall) {
        self.duration = call.getDouble("duration")
        self.playbackRate = call.getDouble("playbackRate") ?? 1
        self.position = call.getDouble("position") ?? 0
    }
}
