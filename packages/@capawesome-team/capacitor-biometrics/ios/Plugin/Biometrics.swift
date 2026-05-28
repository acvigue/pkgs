import Foundation
import LocalAuthentication

@objc public class Biometrics: NSObject {
    private var context: LAContext?

    @objc public func authenticate(_ options: AuthenticateOptions, completion: @escaping (Error?) -> Void) {
        context = LAContext()

        guard let context = context else {
            completion(CustomError.systemCanceled)
            return
        }

        context.localizedCancelTitle = options.cancelButtonText
        context.localizedFallbackTitle = options.iosFallbackButtonText
        context.localizedReason = options.subtitle
        let policy: LAPolicy = options.allowDeviceCredential ? .deviceOwnerAuthentication : .deviceOwnerAuthenticationWithBiometrics

        var error: NSError?
        guard context.canEvaluatePolicy(policy, error: &error) else {
            if let policyError = error as? LAError {
                if let customError = mapLAErrorToCustomError(policyError) {
                    completion(customError)
                } else {
                    completion(error)
                }
            } else {
                completion(CustomError.unavailable)
            }

            self.context = nil
            return
        }

        Task {
            do {
                try await context.evaluatePolicy(policy, localizedReason: options.title)
                completion(nil)
            } catch let error {
                if let policyError = error as? LAError {
                    if let customError = mapLAErrorToCustomError(policyError) {
                        completion(customError)
                    } else {
                        completion(error)
                    }
                } else {
                    completion(error)
                }
            }

            self.context = nil
        }
    }

    @objc public func cancelAuthentication(completion: @escaping (Error?) -> Void) {
        guard let context = context else {
            completion(CustomError.notActive)
            return
        }

        context.invalidate()
        completion(nil)
        self.context = nil
    }

    @objc public func hasDeviceCredential(completion: @escaping (Result) -> Void) {
        guard LAContext().canEvaluatePolicy(.deviceOwnerAuthentication, error: nil) else {
            completion(HasDeviceCredentialResult(false))
            return
        }

        completion(HasDeviceCredentialResult(true))
    }

    @objc public func isAvailable(completion: @escaping (Result) -> Void) {
        var error: NSError?

        guard LAContext().canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error) else {
            if let policyError = error as? LAError {
                if policyError.code == .biometryNotEnrolled {
                    completion(IsAvailableResult(true))
                } else {
                    completion(IsAvailableResult(false))
                }
            } else {
                completion(IsAvailableResult(false))
            }
            return
        }

        completion(IsAvailableResult(true))
    }

    @objc public func isEnrolled(completion: @escaping (Result) -> Void) {
        guard LAContext().canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: nil) else {
            completion(IsEnrolledResult(false))
            return
        }

        completion(IsEnrolledResult(true))
    }

    @objc public func getBiometricType(completion: @escaping (Result) -> Void) {
        let context = LAContext()
        var error: NSError?

        // Need to call canEvaluatePolicy to populate biometryType
        _ = context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error)

        switch context.biometryType {
        case .none:
            completion(GetBiometricTypeResult("NONE"))
        case .touchID:
            completion(GetBiometricTypeResult("FINGERPRINT"))
        case .faceID:
            completion(GetBiometricTypeResult("FACE"))
        case .opticID:
            // Vision Pro uses optic ID, treat as face-based biometric
            completion(GetBiometricTypeResult("FACE"))
        @unknown default:
            completion(GetBiometricTypeResult("NONE"))
        }
    }

    private func mapLAErrorToCustomError(_ error: LAError) -> CustomError? {
        switch error.code {
        case .appCancel:
            return .appCanceled
        case .biometryLockout:
            return .lockout
        case .biometryNotAvailable:
            return .unavailable
        case .biometryNotEnrolled:
            return .notEnrolled
        case .systemCancel:
            return .systemCanceled
        case .userCancel:
            return .userCanceled
        default:
            return nil
        }
    }
}
