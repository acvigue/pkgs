import Foundation
import Capacitor
import AVFoundation

@objc public class GetLanguagesResult: NSObject, Result {
    let languages: Set<String>

    init(languages: Set<String>) {
        self.languages = languages
    }

    public func toJSObject() -> AnyObject {
        var languagesResult = JSArray()
        for language in languages {
            languagesResult.append(language)
        }

        var result = JSObject()
        result["languages"] = languagesResult
        return result as AnyObject
    }
}
