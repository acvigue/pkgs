import Foundation
import CoreMotion

@objc public class Barometer: NSObject {
    private lazy var altimeter = CMAltimeter()
    private var latestMeasurement: Measurement?
    private var measurementUpdatesActive = false
    private lazy var operationQueue = OperationQueue()
    private let plugin: BarometerPlugin

    init(plugin: BarometerPlugin) {
        self.plugin = plugin
    }

    @objc func getMeasurement(completion: @escaping (GetMeasurementResult?, Error?) -> Void) {
        guard CMAltimeter.isRelativeAltitudeAvailable() else {
            completion(nil, CustomError.unavailable)
            return
        }

        if !measurementUpdatesActive {
            altimeter.startRelativeAltitudeUpdates(to: operationQueue) { (data, error) in
                self.stopMeasurementUpdates()
                if let error = error {
                    completion(nil, error)
                    return
                }
                guard let data = data else {
                    completion(nil, CustomError.dataNotReceived)
                    return
                }

                self.latestMeasurement = Measurement(data: data)
                if let latestMeasurement = self.latestMeasurement {
                    completion(GetMeasurementResult(measurement: latestMeasurement), nil)
                }
            }
            return
        }

        guard let latestMeasurement = latestMeasurement else {
            completion(nil, CustomError.dataNotReceived)
            return
        }
        completion(GetMeasurementResult(measurement: latestMeasurement), nil)
    }

    @objc func isAvailable(completion: @escaping (IsAvailableResult?, Error?) -> Void) {
        guard CMAltimeter.isRelativeAltitudeAvailable() else {
            completion(IsAvailableResult(isAvailable: false), nil)
            return
        }
        completion(IsAvailableResult(isAvailable: true), nil)
    }

    @objc func startMeasurementUpdates(completion: @escaping (Error?) -> Void) {
        guard CMAltimeter.isRelativeAltitudeAvailable() else {
            completion(CustomError.unavailable)
            return
        }
        if measurementUpdatesActive {
            completion(nil)
            return
        }

        altimeter.startRelativeAltitudeUpdates(to: operationQueue) { (data, error) in
            if let error = error {
                completion(error)
                return
            }
            guard let data = data else {
                completion(CustomError.dataNotReceived)
                return
            }
            self.measurementUpdatesActive = true

            self.latestMeasurement = Measurement(data: data)
            if let latestMeasurement = self.latestMeasurement {
                self.plugin.handleMeasurementEvent(latestMeasurement)
            }
        }
    }

    @objc func stopMeasurementUpdates(completion: ((Error?) -> Void)? = nil) {
        altimeter.stopRelativeAltitudeUpdates()
        measurementUpdatesActive = false
        if let completion = completion {
            completion(nil)
        }
    }

    @objc func checkPermissions(completion: @escaping (CheckPermissionsResult?, Error?) -> Void) {
        completion(CheckPermissionsResult(status: CMAltimeter.authorizationStatus()), nil)
    }

    @objc func requestPermissions(completion: @escaping (CheckPermissionsResult?, Error?) -> Void) {
        guard CMAltimeter.isRelativeAltitudeAvailable() else {
            completion(nil, CustomError.unavailable)
            return
        }

        if !measurementUpdatesActive {
            altimeter.startRelativeAltitudeUpdates(to: operationQueue) { (_, _) in
                self.stopMeasurementUpdates()
                self.checkPermissions(completion: completion)
            }
            return
        }
        checkPermissions(completion: completion)
    }
}
