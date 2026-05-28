import Foundation
import Capacitor

public protocol Result {
    func toJSObject() -> JSObject
}
