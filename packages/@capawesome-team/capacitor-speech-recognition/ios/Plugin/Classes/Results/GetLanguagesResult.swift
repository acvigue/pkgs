import Foundation
import CoreBluetooth
import Capacitor

@objc public class GetLanguagesResult: NSObject, Result {
    let languages: [String]

    init(languages: [String]) {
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
