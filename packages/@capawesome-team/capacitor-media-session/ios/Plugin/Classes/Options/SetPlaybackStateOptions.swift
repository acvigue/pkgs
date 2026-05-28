import Capacitor

@objc class SetPlaybackStateOptions: NSObject {
    let playbackState: MediaSessionPlayback

    init(_ call: CAPPluginCall) throws {
        self.playbackState = try SetPlaybackStateOptions.getPlaybackStateFromCall(call)
    }

    private static func getPlaybackStateFromCall(_ call: CAPPluginCall) throws -> MediaSessionPlayback {
        guard let playbackStateString = call.getString("playbackState") else {
            throw CustomError.playbackStateMissing
        }
        guard let playbackState = MediaSessionPlayback(rawValue: playbackStateString) else {
            throw CustomError.playbackStateInvalid
        }
        return playbackState
    }
}
