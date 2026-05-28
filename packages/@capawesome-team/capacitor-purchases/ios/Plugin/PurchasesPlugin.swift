import Foundation
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(PurchasesPlugin)
public class PurchasesPlugin: CAPPlugin, CAPBridgedPlugin {
    public static let tag = "Purchases"

    public let identifier = "PurchasesPlugin" // DO NOT CHANGE THIS
    public let jsName = "Purchases" // DO NOT CHANGE THIS
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "finishTransaction", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getAllTransactions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getCurrentTransactions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getProductById", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getProductsByIds", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getUnfinishedTransactions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isIntroOfferAvailableForProduct", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "purchaseProduct", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "syncTransactions", returnType: CAPPluginReturnPromise)
    ]

    private var implementation: Purchases?

    override public func load() {
        self.implementation = Purchases(plugin: self)
    }

    @objc func finishTransaction(_ call: CAPPluginCall) {
        do {
            let options = try FinishTransactionOptions(call)

            implementation?.finishTransaction(options, completion: { error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call)
                }
            })
        } catch let error {
            rejectCall(call, error)
        }
    }

    @objc func getAllTransactions(_ call: CAPPluginCall) {
        implementation?.getAllTransactions(completion: { result in
            self.resolveCall(call, result)
        })
    }

    @objc func getCurrentTransactions(_ call: CAPPluginCall) {
        implementation?.getCurrentTransactions(completion: { result in
            self.resolveCall(call, result)
        })
    }

    @objc func getUnfinishedTransactions(_ call: CAPPluginCall) {
        implementation?.getUnfinishedTransactions(completion: { result in
            self.resolveCall(call, result)
        })
    }

    @objc func isAvailable(_ call: CAPPluginCall) {
        implementation?.isAvailable(completion: { result in
            self.resolveCall(call, result)
        })
    }

    @objc func getProductById(_ call: CAPPluginCall) {
        do {
            let options = try GetProductByIdOptions(call)

            implementation?.getProductById(options, completion: { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            })
        } catch let error {
            rejectCall(call, error)
        }
    }

    @objc func getProductsByIds(_ call: CAPPluginCall) {
        do {
            let options = try GetProductsByIdsOptions(call)

            implementation?.getProductsByIds(options, completion: { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            })
        } catch let error {
            rejectCall(call, error)
        }
    }

    @objc func isIntroOfferAvailableForProduct(_ call: CAPPluginCall) {
        do {
            let options = try IsIntroOfferAvailableForProductOptions(call)

            implementation?.isIntroOfferAvailableForProduct(options, completion: { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            })
        } catch let error {
            rejectCall(call, error)
        }
    }

    @objc func purchaseProduct(_ call: CAPPluginCall) {
        do {
            let options = try PurchaseProductOptions(call)

            implementation?.purchaseProduct(options, completion: { result, error in
                if let error = error {
                    self.rejectCall(call, error)
                } else {
                    self.resolveCall(call, result)
                }
            })
        } catch let error {
            rejectCall(call, error)
        }
    }

    @objc func syncTransactions(_ call: CAPPluginCall) {
        implementation?.syncTransactions(completion: { error in
            if let error = error {
                self.rejectCall(call, error)
            } else {
                self.resolveCall(call)
            }
        })
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", PurchasesPlugin.tag, "] ", error)
        if let error = error as? CustomError {
            call.reject(error.localizedDescription, error.code)
        } else {
            call.reject(error.localizedDescription)
        }
    }

    private func rejectCallAsUnavailable(_ call: CAPPluginCall) {
        rejectCall(call, CustomError.unavailable)
    }

    private func resolveCall(_ call: CAPPluginCall) {
        resolveCall(call, nil)
    }

    private func resolveCall(_ call: CAPPluginCall, _ result: Result?) {
        if let result = result?.toJSObject() {
            call.resolve(result)
        } else {
            call.resolve()
        }
    }
}
