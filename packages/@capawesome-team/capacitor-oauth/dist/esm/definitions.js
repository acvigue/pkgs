/**
 * @since 0.1.0
 */
export var ErrorCode;
(function (ErrorCode) {
    /**
     * The user canceled the OAuth flow.
     *
     * @since 0.1.0
     */
    ErrorCode["UserCanceled"] = "USER_CANCELED";
    /**
     * Failed to fetch the OpenID Connect discovery document.
     *
     * @since 0.1.0
     */
    ErrorCode["DiscoveryFailed"] = "DISCOVERY_FAILED";
    /**
     * The JWT ID token is malformed and could not be decoded.
     *
     * @since 0.1.0
     */
    ErrorCode["InvalidIdToken"] = "INVALID_ID_TOKEN";
})(ErrorCode || (ErrorCode = {}));
//# sourceMappingURL=definitions.js.map