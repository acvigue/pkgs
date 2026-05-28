import Foundation
import WebKit
import UIKit

@objc public class Printer: NSObject {
    private let plugin: PrinterPlugin

    private var printHtmlCompletion: ((Error?) -> Void)?
    private var printHtmlOptions: PrintHtmlOptions?
    private var webView: WKWebView?

    init(plugin: PrinterPlugin) {
        self.plugin = plugin
    }

    @objc public func printBase64(_ options: PrintBase64Options, completion: @escaping (Error?) -> Void) {
        let name = options.getName()
        let data = options.getData()
        let mimeType = options.getMimeType()

        DispatchQueue.main.async {
            let controller = UIPrintInteractionController.shared
            controller.delegate = self
            let printInfo = UIPrintInfo(dictionary: nil)

            switch mimeType {
            case "image/gif", "image/heic", "image/heif", "image/jpeg", "image/png":
                guard let image = UIImage(data: data) else {
                    completion(CustomError.dataInvalid)
                    return
                }
                controller.printingItem = image
                printInfo.outputType = .photo
            case "application/pdf":
                controller.printingItem = data
                printInfo.outputType = .general
            default:
                completion(CustomError.mimeTypeInvalid)
                return
            }

            printInfo.jobName = name
            controller.printInfo = printInfo
            controller.present(animated: true) { _, _, error in
                completion(error)
            }
        }
    }

    @objc public func printFile(_ options: PrintFileOptions, completion: @escaping (Error?) -> Void) {
        let name = options.getName()
        let url = options.getUrl()

        DispatchQueue.main.async {
            let controller = UIPrintInteractionController.shared
            controller.delegate = self
            let printInfo = UIPrintInfo(dictionary: nil)
            controller.printingItem = url
            printInfo.outputType = .general
            printInfo.jobName = name
            controller.printInfo = printInfo
            controller.present(animated: true) { _, _, error in
                completion(error)
            }
        }
    }

    @objc public func printHtml(_ options: PrintHtmlOptions, completion: @escaping (Error?) -> Void) {
        let html = options.getHtml()

        printHtmlOptions = options
        printHtmlCompletion = completion

        DispatchQueue.main.async {
            guard let window = UIApplication.shared.delegate?.window else { return }
            let aWebView = WKWebView(frame: window!.bounds)
            window!.addSubview(aWebView)
            aWebView.navigationDelegate = self
            aWebView.isHidden = true
            aWebView.loadHTMLString(html, baseURL: nil)
            self.webView = aWebView
        }
    }

    @objc public func printPdf(_ options: PrintPdfOptions, completion: @escaping (Error?) -> Void) {
        let name = options.getName()
        let url = options.getUrl()

        DispatchQueue.main.async {
            let controller = UIPrintInteractionController.shared
            controller.delegate = self
            controller.printInfo?.jobName = name
            controller.printingItem = url
            controller.present(animated: true, completionHandler: { _, _, error in
                completion(error)
            })
        }
    }

    @objc public func printWebView(_ options: PrintWebViewOptions, completion: @escaping (Error?) -> Void) {
        let name = options.getName()

        DispatchQueue.main.async {
            let controller = UIPrintInteractionController.shared
            controller.delegate = self
            controller.printInfo?.jobName = name
            controller.printFormatter = self.plugin.webView?.viewPrintFormatter()
            controller.present(animated: true, completionHandler: { _, _, error in
                completion(error)
            })
        }
    }

    @objc public func getFileUrlByPath(_ path: String) -> URL? {
        guard let url = URL.init(string: path) else {
            return nil
        }
        if FileManager.default.fileExists(atPath: url.path) {
            return url
        } else {
            return nil
        }
    }
}

extension Printer: UIPrintInteractionControllerDelegate {

}

extension Printer: WKNavigationDelegate {
    public func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        let name = printHtmlOptions?.getName()

        let controller = UIPrintInteractionController.shared
        controller.delegate = self
        controller.printInfo?.jobName = name ?? ""
        controller.printFormatter = webView.viewPrintFormatter()
        controller.present(animated: true, completionHandler: { _, _, error in
            self.printHtmlCompletion?(error)
        })

        self.webView?.navigationDelegate = nil
        self.webView?.removeFromSuperview()
    }
}
