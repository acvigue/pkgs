import Capacitor

@objc public class PrintBase64Options: PrintOptions {
    private var data: Data
    private var mimeType: String

    init(name: String, data: String, mimeType: String) throws {
        self.data = try PrintBase64Options.getDataFromString(data)
        self.mimeType = mimeType
        super.init(name: name)
    }

    func getData() -> Data {
        return data
    }

    func getMimeType() -> String {
        return mimeType
    }

    private static func getDataFromString(_ data: String) throws -> Data {
        let base64 = data.replacingOccurrences(of: #"data:[a-zA-Z+/]+;base64,"#, with: "", options: .regularExpression)
        guard let decodedData = Data(base64Encoded: base64, options: .ignoreUnknownCharacters) else {
            throw CustomError.dataInvalid
        }
        return decodedData
    }
}
