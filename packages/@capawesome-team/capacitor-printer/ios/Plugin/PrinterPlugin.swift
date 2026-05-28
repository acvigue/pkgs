import Foundation
import Capacitor

@objc(PrinterPlugin)
public class PrinterPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "PrinterPlugin"
    public let jsName = "Printer"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "printBase64", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "printFile", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "printPdf", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "printHtml", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "printWebView", returnType: CAPPluginReturnPromise)
    ]
    public static let tag = "PrinterPlugin"

    private var implementation: Printer?

    override public func load() {
        self.implementation = Printer(plugin: self)
    }

    @objc func printBase64(_ call: CAPPluginCall) {
        do {
            let name = call.getString("name") ?? "Document"
            guard let data = call.getString("data") else {
                rejectCall(call, CustomError.dataMissing)
                return
            }
            guard let mimeType = call.getString("mimeType") else {
                rejectCall(call, CustomError.mimeTypeMissing)
                return
            }

            let options = try PrintBase64Options(name: name, data: data, mimeType: mimeType)

            implementation?.printBase64(options, completion: { error in
                if let error = error {
                    self.rejectCall(call, error)
                    return
                }
                self.resolveCall(call)
            })
        } catch let error {
            rejectCall(call, error)
        }
    }

    @objc func printFile(_ call: CAPPluginCall) {
        let name = call.getString("name") ?? "Document"
        guard let path = call.getString("path") else {
            rejectCall(call, CustomError.pathMissing)
            return
        }

        guard let url = implementation?.getFileUrlByPath(path) else {
            rejectCall(call, CustomError.fileNotExist)
            return
        }

        let options = PrintFileOptions(name: name, url: url)

        implementation?.printFile(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
                return
            }
            self.resolveCall(call)
        })
    }

    @objc func printHtml(_ call: CAPPluginCall) {
        let name = call.getString("name") ?? "Document"
        guard let html = call.getString("html") else {
            rejectCall(call, CustomError.htmlMissing)
            return
        }

        let options = PrintHtmlOptions(name: name, html: html)

        implementation?.printHtml(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
                return
            }
            self.resolveCall(call)
        })
    }

    @objc func printPdf(_ call: CAPPluginCall) {
        let name = call.getString("name") ?? "Document"
        guard let path = call.getString("path") else {
            rejectCall(call, CustomError.pathMissing)
            return
        }

        guard let url = implementation?.getFileUrlByPath(path) else {
            rejectCall(call, CustomError.fileNotExist)
            return
        }

        let options = PrintPdfOptions(name: name, url: url)

        implementation?.printPdf(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
                return
            }
            self.resolveCall(call)
        })
    }

    @objc func printWebView(_ call: CAPPluginCall) {
        let name = call.getString("name") ?? "Document"

        let options = PrintWebViewOptions(name: name)

        implementation?.printWebView(options, completion: { error in
            if let error = error {
                self.rejectCall(call, error)
                return
            }
            self.resolveCall(call)
        })
    }

    private func rejectCall(_ call: CAPPluginCall, _ error: Error) {
        CAPLog.print("[", PrinterPlugin.tag, "] ", error)
        call.reject(error.localizedDescription)
    }

    private func resolveCall(_ call: CAPPluginCall) {
        call.resolve()
    }
}
