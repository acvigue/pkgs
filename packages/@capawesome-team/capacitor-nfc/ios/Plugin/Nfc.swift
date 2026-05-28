/**
 * Copyright (c) 2022 Robin Genz
 */
import Foundation
import Capacitor
import CoreNFC

@objc public class Nfc: NSObject {
    private let plugin: NfcPlugin
    private var tagReaderSession: NFCTagReaderSession?
    private var ndefReaderSession: NFCNDEFReaderSession?

    init(plugin: NfcPlugin) {
        self.plugin = plugin
    }

    public func startScanSession(pollingOption: NFCTagReaderSession.PollingOption, alertMessage: String?, compatibilityMode: Bool) {
        if compatibilityMode {
            ndefReaderSession = NFCNDEFReaderSession(delegate: self, queue: nil, invalidateAfterFirstRead: false)
            ndefReaderSession?.alertMessage = alertMessage ?? ""
            ndefReaderSession?.begin()
        } else {
            tagReaderSession = NFCTagReaderSession(pollingOption: pollingOption, delegate: self, queue: nil)
            tagReaderSession?.alertMessage = alertMessage ?? ""
            tagReaderSession?.begin()
        }
    }

    public func stopScanSession(errorMessage: String?) {
        if let tagReaderSession = tagReaderSession {
            if let errorMessage = errorMessage {
                tagReaderSession.invalidate(errorMessage: errorMessage)
            } else {
                tagReaderSession.invalidate()
            }
        }
        if let ndefReaderSession = ndefReaderSession {
            if let errorMessage = errorMessage {
                ndefReaderSession.invalidate(errorMessage: errorMessage)
            } else {
                ndefReaderSession.invalidate()
            }
        }
    }

    public func write(message: NFCNDEFMessage, completion: @escaping (String?) -> Void) {
        guard let tag = tagReaderSession?.connectedTag else {
            completion(plugin.errorNoTagDetected)
            return
        }
        guard let ndefTag = NfcHelper.getNfcNdefTagFromNfcTag(tag: tag) else {
            completion(plugin.errorNdefNotSupported)
            return
        }
        ndefTag.writeNDEF(message, completionHandler: { error in
            if let error = error {
                completion(error.localizedDescription)
                return
            }
            completion(nil)
        })
    }

    public func makeReadOnly(completion: @escaping (String?) -> Void) {
        guard let tag = tagReaderSession?.connectedTag else {
            completion(plugin.errorNoTagDetected)
            return
        }
        guard let ndefTag = NfcHelper.getNfcNdefTagFromNfcTag(tag: tag) else {
            completion(plugin.errorNdefNotSupported)
            return
        }
        ndefTag.writeLock(completionHandler: { error in
            if let error = error {
                completion(error.localizedDescription)
                return
            }
            completion(nil)
        })
    }

    public func erase(completion: @escaping (String?) -> Void) {
        let ndefRecord = NfcHelper.createEmptyNdefRecord()
        let ndefMessage = NFCNDEFMessage(records: [ndefRecord])
        write(message: ndefMessage, completion: completion)
    }

    public func transceive(techType: String, call: CAPPluginCall, completion: @escaping ([UInt8]?, String?) -> Void) {
        guard let tag = tagReaderSession?.connectedTag else {
            completion(nil, plugin.errorNoTagDetected)
            return
        }
        switch techType {
        case "ISO_7816":
            guard let iso7816Tag = NfcHelper.getNfcIso7816TagFromNfcTag(tag: tag) else {
                completion(nil, plugin.errorTechTypeUnsupported)
                return
            }
            transceive(iso7816Tag: iso7816Tag, call: call, completion: completion)
            return
        case "NFC_F":
            guard let felicaTag = NfcHelper.getNfcFelicaTagFromNfcTag(tag: tag) else {
                completion(nil, plugin.errorTechTypeUnsupported)
                return
            }
            transceive(felicaTag: felicaTag, call: call, completion: completion)
            return
        case "NFC_V":
            guard let iso15693Tag = NfcHelper.getNfcIso15693TagFromNfcTag(tag: tag) else {
                completion(nil, plugin.errorTechTypeUnsupported)
                return
            }
            transceive(iso15693Tag: iso15693Tag, call: call, completion: completion)
            return
        case "MIFARE_DESFIRE", "MIFARE_PLUS", "MIFARE_ULTRALIGHT":
            guard let mifareTag = NfcHelper.getNfcMifareTagFromNfcTag(tag: tag) else {
                completion(nil, plugin.errorTechTypeUnsupported)
                return
            }
            transceive(mifareTag: mifareTag, call: call, completion: completion)
            return
        default:
            completion(nil, plugin.errorTechTypeUnsupported)
        }
    }

    public func isEnabled() -> Bool {
        return NFCTagReaderSession.readingAvailable
    }

    public func isSupported() -> Bool {
        return NFCTagReaderSession.readingAvailable
    }

    public func setAlertMessage(_ message: String) {
        tagReaderSession?.alertMessage = message
    }

    public func transceive(mifareTag: NFCMiFareTag, call: CAPPluginCall, completion: @escaping ([UInt8]?, String?) -> Void) {
        guard let data = call.getArray("data") as? [UInt8] else {
            completion(nil, plugin.errorDataMissing)
            return
        }
        let commandPacket = NfcHelper.convertJsonArrayToData(values: data)
        mifareTag.sendMiFareCommand(commandPacket: commandPacket, completionHandler: { data, error in
            if let error = error {
                completion(nil, error.localizedDescription)
                return
            }
            let response = NfcHelper.convertDataToJsonArray(data: data)
            completion(response, nil)
        })
    }

    public func transceive(felicaTag: NFCFeliCaTag, call: CAPPluginCall, completion: @escaping ([UInt8]?, String?) -> Void) {
        guard let data = call.getArray("data") as? [UInt8] else {
            completion(nil, plugin.errorDataMissing)
            return
        }
        let commandPacket = NfcHelper.convertJsonArrayToData(values: data)
        felicaTag.sendFeliCaCommand(commandPacket: commandPacket, completionHandler: { data, error in
            if let error = error {
                completion(nil, error.localizedDescription)
                return
            }
            let response = NfcHelper.convertDataToJsonArray(data: data)
            completion(response, nil)
        })
    }

    public func transceive(iso7816Tag: NFCISO7816Tag, call: CAPPluginCall, completion: @escaping ([UInt8]?, String?) -> Void) {
        guard let data = call.getArray("data") as? [UInt8] else {
            completion(nil, plugin.errorDataMissing)
            return
        }
        let commandPacket = NfcHelper.convertJsonArrayToData(values: data)
        guard let apdu = NFCISO7816APDU(data: commandPacket) else {
            completion(nil, plugin.errorDataInvalid)
            return
        }
        iso7816Tag.sendCommand(apdu: apdu, completionHandler: { data, sw1, sw2, error in
            if let error = error {
                completion(nil, error.localizedDescription)
                return
            }
            let response = NfcHelper.convertDataToJsonArray(data: data)
            completion(response + [sw1, sw2], nil)
        })
    }

    public func transceive(iso15693Tag: NFCISO15693Tag, call: CAPPluginCall, completion: @escaping ([UInt8]?, String?) -> Void) {
        guard let iso15693RequestFlags = call.getArray("iso15693RequestFlags") as? [String] else {
            completion(nil, plugin.errorRequestFlagsMissing)
            return
        }
        let requestFlags = NfcHelper.convertJsonArrayToNfcIso15693RequestFlags(values: iso15693RequestFlags)
        guard let iso15693CommandCode = call.getInt("iso15693CommandCode") else {
            completion(nil, plugin.errorCommandCodeMissing)
            return
        }
        guard let data = call.getArray("data") as? [UInt8] else {
            completion(nil, plugin.errorDataMissing)
            return
        }

        if iso15693CommandCode == 0x23 {
            guard data.count >= 2 else {
                completion(nil, plugin.errorBlockRangeMissing)
                return
            }

            let startBlock = Int(data[0])
            let numberOfBlocks = Int(data[1])
            let blockRange = NSRange(location: startBlock, length: numberOfBlocks)

            iso15693Tag.readMultipleBlocks(requestFlags: requestFlags, blockRange: blockRange) { (blocks, error) in
                if let error = error {
                    completion(nil, error.localizedDescription)
                    return
                }
                let response = blocks.flatMap { Array($0) }
                completion(response, nil)
            }
        } else if iso15693CommandCode == 0x24 {
            guard data.count >= 3 else {
                completion(nil, plugin.errorBlockRangeMissing)
                return
            }

            let startBlock = Int(data[0])
            let numberOfBlocks = Int(data[1])
            let blockRange = NSRange(location: startBlock, length: numberOfBlocks)

            let blockData: [UInt8] = Array(data.dropFirst(2))

            let blockSize = blockData.count / numberOfBlocks
            let blocksToWrite: [Data] = stride(from: 0, to: blockData.count, by: blockSize).map {
                let end = min($0 + blockSize, blockData.count)
                return Data(blockData[$0..<end])
            }

            iso15693Tag.writeMultipleBlocks(requestFlags: requestFlags, blockRange: blockRange, dataBlocks: blocksToWrite ) { error in
                if let error = error {
                    completion(nil, error.localizedDescription)
                    return
                }
                completion(nil, nil)
            }
        } else {
            let customRequestParameters = NfcHelper.convertJsonArrayToData(values: data)
            iso15693Tag.customCommand(requestFlags: requestFlags, customCommandCode: iso15693CommandCode, customRequestParameters: customRequestParameters) { data, error in
                if let error = error {
                    completion(nil, error.localizedDescription)
                    return
                }
                let response = NfcHelper.convertDataToJsonArray(data: data)
                completion(response, nil)
            }
        }
    }
}

extension Nfc: NFCNDEFReaderSessionDelegate {
    public func readerSession(_ session: NFCNDEFReaderSession, didInvalidateWithError error: Error) {
        let message = error.localizedDescription
        if message.contains("Session invalidated by user") {
            self.plugin.notifyScanSessionCanceledListener()
        } else {
            self.plugin.notifyScanSessionErrorListener(message: message)
        }
    }

    public func readerSession(_ session: NFCNDEFReaderSession, didDetectNDEFs messages: [NFCNDEFMessage]) {
        for message in messages {
            let nfcTagResult = NfcHelper.createReadingResultForNdefMessage(message: message)
            self.plugin.notifyNfcTagScannedListener(nfcTag: nfcTagResult)
        }
    }
}

extension Nfc: NFCTagReaderSessionDelegate {

    public func tagReaderSessionDidBecomeActive(_ session: NFCTagReaderSession) {
        // no op
    }

    public func tagReaderSession(_ session: NFCTagReaderSession, didInvalidateWithError error: Error) {
        let message = error.localizedDescription
        if message.contains("Session invalidated by user") {
            self.plugin.notifyScanSessionCanceledListener()
        } else {
            self.plugin.notifyScanSessionErrorListener(message: message)
        }
    }

    public func tagReaderSession(_ session: NFCTagReaderSession, didDetect tags: [NFCTag]) {
        let firstTag = tags.first!
        session.connect(to: firstTag) { error in
            guard error == nil else {
                session.invalidate(errorMessage: "Could not connect to tag.")
                return
            }

            var groupError: Error?
            var status: NFCNDEFStatus?
            var ndefMessage: NFCNDEFMessage?
            var capacity: Int?

            let group = DispatchGroup()
            if let ndefTag = NfcHelper.getNfcNdefTagFromNfcTag(tag: firstTag) {
                group.enter()
                ndefTag.readNDEF(completionHandler: { ndefMessageResult, error in
                    ndefMessage = ndefMessageResult
                    if groupError == nil {
                        if let error = error as NSError?, error.code == 403 {
                            // Error Code=403 "NDEF tag does not contain any NDEF message" is not an error for this plugin
                            // See https://github.com/capawesome-team/capacitor-plugins/issues/439
                        } else if let error = error as NSError?, error.domain == NFCErrorDomain, error.code == 102 {
                            // NFCError Code=102 "Tag Not NDEF formatted" is not an error for this plugin
                            // See https://github.com/capawesome-team/capacitor-plugins/issues/464
                        } else {
                            groupError = error
                        }
                    }
                    group.leave()
                })
                group.enter()
                ndefTag.queryNDEFStatus(completionHandler: { statusResult, capacityResult, error in
                    status = statusResult
                    capacity = capacityResult
                    if groupError == nil {
                        groupError = error
                    }
                    group.leave()
                })
            }

            group.notify(queue: .main) {
                if let error = groupError {
                    self.plugin.notifyScanSessionErrorListener(message: error.localizedDescription)
                } else {
                    let nfcTagResult = NfcHelper.createReadingResultForNdefTag(tag: firstTag, status: status, capacity: capacity, message: ndefMessage)
                    self.plugin.notifyNfcTagScannedListener(nfcTag: nfcTagResult)
                }
                // slow down polling, because iOS can read tags very fast,
                // so moving the tag away sometimes results in corrupted reads
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                    session.restartPolling()
                }
            }
        }
    }
}
