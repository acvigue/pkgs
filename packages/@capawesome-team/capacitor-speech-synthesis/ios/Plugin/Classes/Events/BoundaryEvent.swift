import Foundation
import Capacitor
import Speech

@objc public class BoundaryEvent: NSObject, Result {
    private let endIndex: Int
    private let startIndex: Int
    private let utteranceId: String
    private let word: String

    init(endIndex: Int, startIndex: Int, utteranceId: String, word: String) {
        self.endIndex = endIndex
        self.startIndex = startIndex
        self.utteranceId = utteranceId
        self.word = word
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["endIndex"] = endIndex
        result["startIndex"] = startIndex
        result["utteranceId"] = utteranceId
        result["word"] = word
        return result as AnyObject
    }
}
