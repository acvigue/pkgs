/**
 * Copyright (c) 2022 Robin Genz
 */
import Foundation
import Capacitor

@objc(NfcPlugin)
public class NfcPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "NfcPlugin"
    public let jsName = "Nfc"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "startScanSession", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "stopScanSession", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "write", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "respond", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "makeReadOnly", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "erase", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "format", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "transceive", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "connect", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "close", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isSupported", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isEnabled", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "openSettings", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getAntennaInfo", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "setAlertMessage", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "checkPermissions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "requestPermissions", returnType: CAPPluginReturnPromise)
    ]
    public let tag = "Nfc"
    public let nfcTagScannedEvent = "nfcTagScanned"
    public let scanSessionCanceledEvent = "scanSessionCanceled"
    public let scanSessionErrorEvent = "scanSessionError"
    public let errorNoTagDetected = "No NFC tag was detected."
    public let errorNdefNotSupported = "The NFC tag does not support NDEF tag technology."
    public let errorTechTypeUnsupported = "The NFC tag does not support the selected techType."
    public let errorTechTypeMissing = "techType must be provided."
    public let errorDataMissing = "data must be provided."
    public let errorMessageMissing = "message must be provided."
    public let errorDataInvalid = "data must be a valid value."
    public let errorRequestFlagsMissing = "requestFlags must be provided."
    public let errorCommandCodeMissing = "commandCode must be provided."
    public let errorBlockRangeMissing = "Data does not contain enough information for block range"
    public let errorPrivacyDescriptionMissing = "One or more privacy descriptions are missing."
    private var implementation: Nfc?

    override public func load() {
        implementation = Nfc(plugin: self)
    }

    @objc override public func checkPermissions(_ call: CAPPluginCall) {
        call.resolve([
            "nfc": "granted"
        ])
    }

    @objc override public func requestPermissions(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NFCReaderUsageDescription") {
            call.reject(errorPrivacyDescriptionMissing)
            return
        }

        call.resolve([
            "nfc": "granted"
        ])
    }

    @objc func startScanSession(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NFCReaderUsageDescription") {
            call.reject(errorPrivacyDescriptionMissing)
            return
        }

        let alertMessage = call.getString("alertMessage", "")
        let compatibilityMode = call.getBool("compatibilityMode", false)
        let pollingOptions = call.getArray("pollingOptions", String.self) ?? ["iso14443", "iso15693"]

        implementation?.startScanSession(pollingOption: NfcHelper.createPollingOptionFromStringArray(values: pollingOptions),
                                         alertMessage: alertMessage, compatibilityMode: compatibilityMode)
        call.resolve()
    }

    @objc func stopScanSession(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NFCReaderUsageDescription") {
            call.reject(errorPrivacyDescriptionMissing)
            return
        }

        let errorMessage = call.getString("errorMessage")

        implementation?.stopScanSession(errorMessage: errorMessage)
        call.resolve()
    }

    @objc func write(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NFCReaderUsageDescription") {
            call.reject(errorPrivacyDescriptionMissing)
            return
        }

        let jsonMessage = call.getObject("message", JSObject())
        let message = NfcHelper.createNdefMessageFromJsonObject(json: jsonMessage)

        implementation?.write(message: message, completion: { errorMessage in
            if let errorMessage = errorMessage {
                call.reject(errorMessage)
                return
            }
            call.resolve()
        })
    }

    @objc func respond(_ call: CAPPluginCall) {
        call.unimplemented()
    }

    @objc func makeReadOnly(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NFCReaderUsageDescription") {
            call.reject(errorPrivacyDescriptionMissing)
            return
        }

        implementation?.makeReadOnly(completion: { errorMessage in
            if let errorMessage = errorMessage {
                call.reject(errorMessage)
                return
            }
            call.resolve()
        })
    }

    @objc func erase(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NFCReaderUsageDescription") {
            call.reject(errorPrivacyDescriptionMissing)
            return
        }

        implementation?.erase(completion: { errorMessage in
            if let errorMessage = errorMessage {
                call.reject(errorMessage)
                return
            }
            call.resolve()
        })
    }

    @objc func format(_ call: CAPPluginCall) {
        call.unimplemented()
    }

    @objc func transceive(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NFCReaderUsageDescription") {
            call.reject(errorPrivacyDescriptionMissing)
            return
        }

        guard let techType = call.getString("techType") else {
            call.reject(errorTechTypeMissing)
            return
        }

        implementation?.transceive(techType: techType, call: call, completion: { response, errorMessage in
            if let errorMessage = errorMessage {
                call.reject(errorMessage)
                return
            }
            call.resolve([
                "response": response ?? []
            ])
        })
    }

    @objc func connect(_ call: CAPPluginCall) {
        call.unimplemented()
    }

    @objc func close(_ call: CAPPluginCall) {
        call.unimplemented()
    }

    @objc func isAvailable(_ call: CAPPluginCall) {
        let isSupported = implementation?.isSupported()
        call.resolve([
            "hce": false,
            "nfc": isSupported ?? false
        ])
    }

    @objc func isSupported(_ call: CAPPluginCall) {
        let isSupported = implementation?.isSupported()
        call.resolve([
            "isSupported": isSupported ?? false,
            "hce": false,
            "nfc": isSupported ?? false
        ])
    }

    @objc func isEnabled(_ call: CAPPluginCall) {
        let isEnabled = implementation?.isEnabled()
        call.resolve([
            "isEnabled": isEnabled ?? false
        ])
    }

    @objc func openSettings(_ call: CAPPluginCall) {
        call.unimplemented()
    }

    @objc func getAntennaInfo(_ call: CAPPluginCall) {
        call.unimplemented()
    }

    @objc func setAlertMessage(_ call: CAPPluginCall) {
        if !hasUsageDescription(forKey: "NFCReaderUsageDescription") {
            call.reject(errorPrivacyDescriptionMissing)
            return
        }

        guard let message = call.getString("message") else {
            call.reject(errorMessageMissing)
            return
        }

        implementation?.setAlertMessage(message)
        call.resolve()
    }

    func notifyNfcTagScannedListener(nfcTag: JSObject) {
        var result = JSObject()
        result["nfcTag"] = nfcTag
        notifyListeners(nfcTagScannedEvent, data: result, retainUntilConsumed: true)
    }

    func notifyScanSessionCanceledListener() {
        notifyListeners(scanSessionCanceledEvent, data: nil)
    }

    func notifyScanSessionErrorListener(message: String) {
        var result = JSObject()
        result["message"] = message
        notifyListeners(scanSessionErrorEvent, data: result)
    }

    private func hasUsageDescription(forKey key: String) -> Bool {
        guard let value = Bundle.main.object(forInfoDictionaryKey: key) as? String else {
            return false
        }
        return true
    }
}
