import Capacitor
import MapKit

@objc public class GeodecodeResult: NSObject, Result {
    private let count: Double
    private let placemarks: [MKMapItem]

    init(placemarks: [MKMapItem], count: Double) {
        self.count = count
        self.placemarks = placemarks
    }

    public func toJSObject() -> AnyObject {
        var result = JSObject()
        result["addresses"] = placemarks.map { makeAddressDict(from: $0) }
        return result as AnyObject
    }

    private func makeAddressDict(from item: MKMapItem) -> [String: Any] {
        let placemark = item.placemark

        var result: [String: Any] = [:]
        if let admin = placemark.administrativeArea {
            result["adminArea"] = admin
        }
        if let subAdmin = placemark.subAdministrativeArea {
            result["subAdminArea"] = subAdmin
        }
        if let postal = placemark.postalCode {
            result["postalCode"] = postal
        }
        if let country = placemark.country {
            result["countryName"] = country
        }
        if let code = placemark.isoCountryCode {
            result["countryCode"] = code
        }
        if let phone = item.phoneNumber {
            result["phoneNumber"] = phone
        }
        if let url = item.url?.absoluteString {
            result["url"] = url
        }

        let lines = addressLines(from: item)
        if lines.isEmpty == false {
            result["addressLines"] = lines
        }

        return result
    }

    private func addressLines(from item: MKMapItem) -> [String] {
        if #available(iOS 26.0, *) {
            if let representations = item.addressRepresentations {
                if let fullAddress = representations.fullAddress(includingRegion: true, singleLine: false) {
                    return fullAddress.components(separatedBy: .newlines).filter { $0.isEmpty == false }
                }
            }

            if let address = item.address {
                if address.fullAddress.isEmpty == false {
                    return address.fullAddress.components(separatedBy: .newlines).filter { $0.isEmpty == false }
                }
                if let shortAddress = address.shortAddress {
                    return shortAddress.components(separatedBy: .newlines).filter { $0.isEmpty == false }
                }
            }
        }

        var lines: [String] = []
        let placemark = item.placemark
        if let thoroughfare = placemark.thoroughfare, let subThoroughfare = placemark.subThoroughfare {
            lines.append("\(subThoroughfare) \(thoroughfare)")
        } else if let thoroughfare = placemark.thoroughfare {
            lines.append(thoroughfare)
        }
        var cityLine: [String] = []
        if let postal = placemark.postalCode {
            cityLine.append(postal)
        }
        if let locality = placemark.locality {
            cityLine.append(locality)
        }
        if cityLine.isEmpty == false {
            lines.append(cityLine.joined(separator: " "))
        }
        if let country = placemark.country {
            lines.append(country)
        }
        return lines
    }
}
