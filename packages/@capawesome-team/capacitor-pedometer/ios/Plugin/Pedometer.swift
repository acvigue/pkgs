import Foundation
import CoreMotion

@objc public class Pedometer: NSObject {
    private lazy var pedometer: CMPedometer = CMPedometer()
    private let plugin: PedometerPlugin

    init(plugin: PedometerPlugin) {
        self.plugin = plugin
    }

    @objc func getMeasurement(_ options: GetMeasurementOptions, completion: @escaping (Measurement?, Error?) -> Void) {
        pedometer.queryPedometerData(from: options.start, to: options.end) { (data, error) in
            if let error = error {
                completion(nil, error)
                return
            }
            if let data = data {
                completion(Measurement(data), nil)
                return
            }

            completion(nil, CustomError.dataNotReceived)
        }
    }

    @objc func isAvailable(completeion: @escaping (IsAvailableResults?, Error?) -> Void) {
        let cadence = CMPedometer.isCadenceAvailable()
        let distance = CMPedometer.isDistanceAvailable()
        let floorCounting = CMPedometer.isFloorCountingAvailable()
        let pace = CMPedometer.isPaceAvailable()
        let stepCounting = CMPedometer.isStepCountingAvailable()
        completeion(IsAvailableResults(cadence: cadence, distance: distance, floorCounting: floorCounting, pace: pace, stepCounting: stepCounting), nil)
    }

    @objc public func startMeasurementUpdates(completion: @escaping (Error?) -> Void) {
        pedometer.startUpdates(from: Date()) { data, _ in
            if let data = data {
                let measurement = Measurement(data)
                self.plugin.handleMeasurementEvent(measurement)
            }
        }
        completion(nil)
    }

    @objc func stopMeasurementUpdates(completion: ((Error?) -> Void)? = nil) {
        pedometer.stopUpdates()
        if let completion = completion {
            completion(nil)
        }
    }

    @objc func checkPermissions(completion: @escaping (CheckPermissionsResult, Error?) -> Void) {
        let status = CMPedometer.authorizationStatus()
        completion(CheckPermissionsResult(status: status), nil)
    }

    @objc func requestPermissions(completion: @escaping (CheckPermissionsResult?, Error?) -> Void) {
        pedometer.queryPedometerData(from: Date(), to: Date()) { (_, error) in
            if let error = error {
                completion(nil, error)
                return
            }
            self.checkPermissions(completion: completion)
        }
    }
}
