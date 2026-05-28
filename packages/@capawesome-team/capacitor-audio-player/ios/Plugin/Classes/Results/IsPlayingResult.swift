import Capacitor

@objc public class IsPlayingResult: NSObject, Result {
    private let isPlaying: Bool

    init(isPlaying: Bool) {
        self.isPlaying = isPlaying
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["isPlaying"] = isPlaying
        return result as AnyObject
    }
}
