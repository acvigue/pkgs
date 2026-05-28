import Capacitor

@objc class SetMetadataOptions: NSObject {
    let album: String
    let artwork: [MediaMetadataArtwork]
    let artist: String
    let title: String

    init(_ call: CAPPluginCall) throws {
        guard let album = call.getString("album") else {
            throw CustomError.albumMissing
        }
        guard let artist = call.getString("artist") else {
            throw CustomError.artistMissing
        }
        guard let title = call.getString("title") else {
            throw CustomError.titleMissing
        }

        self.album = album
        self.artist = artist
        self.title = title

        if let artworkArray = call.getArray("artwork", [String: Any].self) {
            self.artwork = try artworkArray.compactMap { try MediaMetadataArtwork(from: $0) }
        } else {
            self.artwork = []
        }
    }
}
