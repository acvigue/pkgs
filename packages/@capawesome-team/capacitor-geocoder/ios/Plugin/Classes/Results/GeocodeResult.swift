import Capacitor
import CoreLocation

@objc public class GeocodeResult: NSObject, Result {
    private let coordinate: CLLocationCoordinate2D

    init(coordinate: CLLocationCoordinate2D) {
        self.coordinate = coordinate
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["latitude"] = coordinate.latitude
        result["longitude"] = coordinate.longitude
        return result as AnyObject
    }
}
