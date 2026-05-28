import Foundation

enum CustomError: Error {
    case authorizationEndpointMissing
    case clientIdMissing
    case discoveryFailed
    case endSessionEndpointMissing
    case invalidIdToken
    case invalidUrl
    case redirectUrlMissing
    case refreshTokenMissing
    case tokenEndpointMissing
    case tokenMissing
    case userCanceled

    var code: String? {
        switch self {
        case .authorizationEndpointMissing:
            return nil
        case .clientIdMissing:
            return nil
        case .discoveryFailed:
            return "DISCOVERY_FAILED"
        case .endSessionEndpointMissing:
            return nil
        case .invalidIdToken:
            return "INVALID_ID_TOKEN"
        case .invalidUrl:
            return nil
        case .redirectUrlMissing:
            return nil
        case .refreshTokenMissing:
            return nil
        case .tokenEndpointMissing:
            return nil
        case .tokenMissing:
            return nil
        case .userCanceled:
            return "USER_CANCELED"
        }
    }
}

extension CustomError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .authorizationEndpointMissing:
            return NSLocalizedString("Either issuerUrl or authorizationEndpoint must be provided.", comment: "authorizationEndpointMissing")
        case .clientIdMissing:
            return NSLocalizedString("clientId must be provided.", comment: "clientIdMissing")
        case .discoveryFailed:
            return NSLocalizedString("Failed to fetch the OpenID Connect discovery document.", comment: "discoveryFailed")
        case .endSessionEndpointMissing:
            return NSLocalizedString("Either issuerUrl or endSessionEndpoint must be provided.", comment: "endSessionEndpointMissing")
        case .invalidIdToken:
            return NSLocalizedString("The JWT ID token is malformed and could not be decoded.", comment: "invalidIdToken")
        case .invalidUrl:
            return NSLocalizedString("The provided URL is invalid.", comment: "invalidUrl")
        case .redirectUrlMissing:
            return NSLocalizedString("redirectUrl must be provided.", comment: "redirectUrlMissing")
        case .refreshTokenMissing:
            return NSLocalizedString("refreshToken must be provided.", comment: "refreshTokenMissing")
        case .tokenEndpointMissing:
            return NSLocalizedString("Either issuerUrl or tokenEndpoint must be provided.", comment: "tokenEndpointMissing")
        case .tokenMissing:
            return NSLocalizedString("token must be provided.", comment: "tokenMissing")
        case .userCanceled:
            return NSLocalizedString("User canceled the operation.", comment: "userCanceled")
        }
    }
}
