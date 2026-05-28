import Foundation

@objc class MediaMetadataArtwork: NSObject {
    let src: String
    let sizes: String?
    let type: String?

    init?(from dict: [String: Any]) throws {
        guard let src = dict["src"] as? String else {
            throw CustomError.srcMissing
        }
        self.src = src
        self.sizes = dict["sizes"] as? String
        self.type = dict["type"] as? String
    }
}
