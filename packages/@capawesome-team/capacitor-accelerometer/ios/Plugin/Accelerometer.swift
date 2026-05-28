import Foundation
import CoreMotion

@objc public class Accelerometer: NSObject {
    private var isRunning = false
    private var lastMeasurement: Measurement?
    private lazy var motionManager = CMMotionManager()
    private let plugin: AccelerometerPlugin
    private let queue = OperationQueue()
    private var updateInterval: TimeInterval = 0.25

    init(plugin: AccelerometerPlugin) {
        self.plugin = plugin
    }

    @objc func getMeasurement(completion: @escaping (Measurement?, Error?) -> Void) {
        guard motionManager.isAccelerometerAvailable else {
            completion(nil, CustomError.notAvailable)
            return
        }

        if isRunning, let lastMeasurement = lastMeasurement {
            completion(lastMeasurement, nil)
            return
        }

        motionManager.accelerometerUpdateInterval = updateInterval
        motionManager.startAccelerometerUpdates(to: queue) { data, error in
            if let error = error {
                self.motionManager.stopAccelerometerUpdates()
                completion(nil, error)
                return
            }

            guard let data = data else {
                self.motionManager.stopAccelerometerUpdates()
                completion(nil, CustomError.dataNotReceived)
                return
            }

            self.lastMeasurement = Measurement(data)
            self.motionManager.stopAccelerometerUpdates()
            completion(self.lastMeasurement, nil)
        }
    }

    @objc func isAvailable(completeion: @escaping (IsAvailableResults?, Error?) -> Void) {
        let accelerometer = motionManager.isAccelerometerAvailable
        completeion(IsAvailableResults(accelerometer: accelerometer), nil)
    }

    @objc public func startMeasurementUpdates(completion: @escaping (Error?) -> Void) {
        guard motionManager.isAccelerometerAvailable else {
            completion(CustomError.notAvailable)
            return
        }
        guard !isRunning else {
            completion(nil)
            return
        }

        motionManager.accelerometerUpdateInterval = updateInterval
        motionManager.startAccelerometerUpdates(to: queue) { data, _ in
            if let data = data {
                self.lastMeasurement = Measurement(data)
                if let measurement = self.lastMeasurement {
                    self.plugin.handleMeasurementEvent(measurement)
                }
            }
        }

        isRunning = true
        completion(nil)
    }

    @objc func stopMeasurementUpdates(completion: ((Error?) -> Void)? = nil) {
        guard motionManager.isAccelerometerAvailable else {
            completion?(CustomError.notAvailable)
            return
        }

        motionManager.stopAccelerometerUpdates()
        if let completion = completion {
            isRunning = false
            completion(nil)
        }
    }
}
