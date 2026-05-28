import Foundation
import KeychainSwift

@objc public class SecurePreferences: NSObject {
    private let plugin: SecurePreferencesPlugin
    private let keychain: KeychainSwift
    private let keyPrefix = "CAPAWESOME_SECURE_PREFERENCES_" // DO NOT CHANGE THIS VALUE

    init(plugin: SecurePreferencesPlugin) {
        self.plugin = plugin
        self.keychain = KeychainSwift()
        self.keychain.synchronizable = false
    }

    @objc public func clear(completion: @escaping (Error?) -> Void) {
        for key in keychain.allKeys {
            let success = keychain.delete(key)
            if !success {
                let errorCode = keychain.lastResultCode
                let errorMessage = CustomError.keychainErrorMessage(for: errorCode)
                completion(CustomError.clearFailed(code: errorCode, message: errorMessage))
                return
            }
        }
        completion(nil)
    }

    @objc public func get(_ options: GetOptions, completion: @escaping (Result?) -> Void) {
        let value = keychain.get(keyPrefix + options.key)
        completion(GetResult(value))
    }

    @objc public func keys(completion: @escaping (Result?) -> Void) {
        let keys = keychain.allKeys.filter { $0.hasPrefix(keyPrefix) }.map { $0.replacingOccurrences(of: keyPrefix, with: "") }
        let result = KeysResult(keys)
        completion(result)
    }

    @objc public func remove(_ options: RemoveOptions, completion: @escaping (Error?) -> Void) {
        let success = keychain.delete(keyPrefix + options.key)
        if !success {
            let errorCode = keychain.lastResultCode
            let errorMessage = CustomError.keychainErrorMessage(for: errorCode)
            completion(CustomError.removeFailed(code: errorCode, message: errorMessage))
            return
        }
        completion(nil)
    }

    @objc public func set(_ options: SetOptions, completion: @escaping (Error?) -> Void) {
        let success = keychain.set(options.value, forKey: keyPrefix + options.key)
        if !success {
            let errorCode = keychain.lastResultCode
            let errorMessage = CustomError.keychainErrorMessage(for: errorCode)
            completion(CustomError.setFailed(code: errorCode, message: errorMessage))
            return
        }
        completion(nil)
    }
}
