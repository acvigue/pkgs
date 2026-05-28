import Capacitor

@objc class IsAvailableResults: NSObject, Result {
    private let cadence: Bool
    private let distance: Bool
    private let floorCounting: Bool
    private let pace: Bool
    private let stepCounting: Bool

    init(cadence: Bool, distance: Bool, floorCounting: Bool, pace: Bool, stepCounting: Bool) {
        self.cadence = cadence
        self.distance = distance
        self.floorCounting = floorCounting
        self.pace = pace
        self.stepCounting = stepCounting
    }

    func toJSObject() -> AnyObject {
        var result = JSObject()
        result["cadence"] = cadence
        result["distance"] = distance
        result["floorCounting"] = floorCounting
        result["pace"] = pace
        result["stepCounting"] = stepCounting
        return result as AnyObject
    }
}
