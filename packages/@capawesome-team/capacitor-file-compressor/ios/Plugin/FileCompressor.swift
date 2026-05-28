import Foundation
import UIKit

@objc public class FileCompressor: NSObject {
    private let plugin: FileCompressorPlugin
    private var interactionController: UIDocumentInteractionController?

    init(plugin: FileCompressorPlugin) {
        self.plugin = plugin
    }

    @objc public func compressImage(_ options: CompressImageOptions, completion: @escaping (String) -> Void) {
        let outputFileName = String(Int(NSDate().timeIntervalSince1970 * 1000.0)) + "." + FileCompressorHelper.mapMimeTypeToExtension(options.mimeType)
        let outputFilePath = NSTemporaryDirectory() + outputFileName
        let outputFileUrl = URL.init(fileURLWithPath: outputFilePath)

        var image = UIImage.init(contentsOfFile: options.url.path)
        if let originalImage = image {
            image = FileCompressor.resizeImage(originalImage, width: options.width, height: options.height)
        }

        let data = image?.jpegData(compressionQuality: CGFloat(options.quality))
        try? data?.write(to: outputFileUrl)
        completion(outputFileUrl.absoluteString)
    }

    private static func resizeImage(_ image: UIImage, width: Double?, height: Double?) -> UIImage {
        let originalSize = image.size
        var targetWidth: Double
        var targetHeight: Double

        if let width = width, let height = height {
            targetWidth = width
            targetHeight = height
        } else if let width = width {
            let scaleFactor = width / originalSize.width
            targetWidth = width
            targetHeight = originalSize.height * scaleFactor
        } else if let height = height {
            let scaleFactor = height / originalSize.height
            targetHeight = height
            targetWidth = originalSize.width * scaleFactor
        } else {
            return image
        }

        let format = UIGraphicsImageRendererFormat.default()
        format.scale = 1.0
        format.opaque = false

        let newSize = CGSize(width: targetWidth, height: targetHeight)
        let renderer = UIGraphicsImageRenderer(size: newSize, format: format)
        return renderer.image { _ in
            image.draw(in: CGRect(origin: .zero, size: newSize))
        }
    }
}
