import Foundation
import CoreLocation
import MapKit

@objc public class Geocoder: NSObject {
    @objc public func geocode(_ options: GeocodeOptions, completion: @escaping (Result?, Error?) -> Void) throws {
        let address = options.address
        let locale = options.locale

        Task {
            if #available(iOS 26.0, *) {
                let request = MKGeocodingRequest(addressString: address)
                if let locale = locale {
                    request?.preferredLocale = Locale(identifier: locale)
                }
                let items = try await request?.mapItems
                guard let item = items?.first else {
                    throw CustomError.noResults
                }
                let coordinate = item.placemark.coordinate
                completion(GeocodeResult(coordinate: coordinate), nil)
            } else {
                let geocoder = CLGeocoder()
                var preferredLocale: Locale?
                if let locale = locale {
                    preferredLocale = Locale(identifier: locale)
                }
                geocoder.geocodeAddressString(address, in: nil, preferredLocale: preferredLocale) { placemarks, error in
                    guard let first = placemarks?.first, let coordinate = first.location?.coordinate else {
                        completion(nil, CustomError.noResults)
                        return
                    }
                    if let error {
                        completion(nil, error)
                        return
                    }
                    completion(GeocodeResult(coordinate: coordinate), nil)
                }
            }
        }
    }

    @objc public func geodecode(_ options: GeodecodeOptions, completion: @escaping (Result?, Error?) -> Void) {
        let latitude = options.latitude
        let limit = options.limit
        let longitude = options.longitude
        let location = CLLocation(latitude: latitude, longitude: longitude)

        Task {
            if #available(iOS 26.0, *) {
                let request = MKReverseGeocodingRequest(location: location)
                let items: [MKMapItem]
                items = try await request?.mapItems ?? []
                completion(GeodecodeResult(placemarks: items, count: limit), nil)
            } else {
                let geocoder = CLGeocoder()
                geocoder.reverseGeocodeLocation(location) { placemarks, error in
                    if let error {
                        completion(nil, error)
                        return
                    }
                    let items: [MKMapItem]
                    items = placemarks?.map { MKMapItem(placemark: MKPlacemark(placemark: $0)) } ?? []
                    completion(GeodecodeResult(placemarks: items, count: limit), nil)
                }
            }
        }
    }
}
