import Capacitor

@objc class ActionEvent: NSObject, Result {
    private let action: String
    private let faskSeek: Bool?
    private let seekOffset: Double?
    private let seekTime: Double?

    init(action: String, fastSeek: Bool?, seekOffset: Double?, seekTime: Double?) {
        self.action = action
        self.faskSeek = fastSeek
        self.seekOffset = seekOffset
        self.seekTime = seekTime
    }

    func toJSObject() -> AnyObject {
        var result = JSObject()
        result["action"] = action
        result["fastSeek"] = faskSeek
        result["seekOffset"] = seekOffset
        result["seekTime"] = seekTime
        return result as AnyObject
    }
}
