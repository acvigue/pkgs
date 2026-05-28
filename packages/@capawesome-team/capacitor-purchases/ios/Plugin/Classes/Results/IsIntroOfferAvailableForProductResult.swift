import Foundation
import Capacitor

@objc public class IsIntroOfferAvailableForProductResult: NSObject, Result {
    let isIntroOfferAvailable: Bool

    init(isIntroOfferAvailable: Bool) {
        self.isIntroOfferAvailable = isIntroOfferAvailable
    }

    public func toJSObject() -> JSObject {
        var result = JSObject()
        result["isIntroOfferAvailable"] = isIntroOfferAvailable
        return result
    }
}
