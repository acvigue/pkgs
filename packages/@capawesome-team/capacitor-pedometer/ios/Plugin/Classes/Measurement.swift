import Capacitor
import CoreMotion

@objc public class Measurement: NSObject, Result {
    let averageActivePace: NSNumber?
    let currentCadence: NSNumber?
    let currentPace: NSNumber?
    let distance: NSNumber?
    let end: Double
    let floorAscended: NSNumber?
    let floorDescended: NSNumber?
    let numberOfSteps: NSNumber
    let start: Double

    init(_ data: CMPedometerData) {
        self.averageActivePace = data.averageActivePace
        self.currentCadence = data.currentCadence
        self.currentPace = data.currentPace
        self.distance = data.distance
        self.end = data.endDate.timeIntervalSince1970 * 1000
        self.floorAscended = data.floorsAscended
        self.floorDescended = data.floorsDescended
        self.numberOfSteps = data.numberOfSteps
        self.start = data.startDate.timeIntervalSince1970 * 1000
    }

    func toJSObject() -> AnyObject {
        var value = JSObject()
        value["averageActivePace"] = averageActivePace
        value["currentCadence"] = currentCadence
        value["currentPace"] = currentPace
        value["distance"] = distance
        value["end"] = Int(end.rounded())
        value["floorAscended"] = floorAscended
        value["floorDescended"] = floorDescended
        value["numberOfSteps"] = numberOfSteps
        value["start"] = Int(start.rounded())
        return value as AnyObject
    }
}
