/**
 * @since 0.2.0
 */
export var AuthenticationType;
(function (AuthenticationType) {
    /**
     * The user authenticated using a biometric credential.
     *
     * @since 0.2.0
     */
    AuthenticationType["Biometric"] = "BIOMETRIC";
    /**
     * The user authenticated using a device credential (e.g., PIN, password).
     *
     * @since 0.2.0
     */
    AuthenticationType["DeviceCredential"] = "DEVICE_CREDENTIAL";
    /**
     * The user authenticated via an unknown method.
     *
     * This value may be returned on older Android versions
     * due to partial incompatibility with a newer API.
     *
     * @since 0.2.0
     */
    AuthenticationType["Unknown"] = "UNKNOWN";
})(AuthenticationType || (AuthenticationType = {}));
/**
 * @since 0.1.0
 */
export var BiometricStrength;
(function (BiometricStrength) {
    /**
     * @since 0.1.0
     */
    BiometricStrength["Strong"] = "STRONG";
    /**
     * @since 0.1.0
     */
    BiometricStrength["Weak"] = "WEAK";
})(BiometricStrength || (BiometricStrength = {}));
/**
 * @since 0.5.1
 */
export var BiometricType;
(function (BiometricType) {
    /**
     * Face authentication (Face ID on iOS, face recognition on Android).
     *
     * @since 0.5.1
     */
    BiometricType["Face"] = "FACE";
    /**
     * Fingerprint authentication (Touch ID on iOS, fingerprint on Android).
     *
     * @since 0.5.1
     */
    BiometricType["Fingerprint"] = "FINGERPRINT";
    /**
     * Iris authentication.
     *
     * Only available on Android.
     *
     * @since 0.5.1
     */
    BiometricType["Iris"] = "IRIS";
    /**
     * No biometric authentication available on the device.
     *
     * @since 0.5.1
     */
    BiometricType["None"] = "NONE";
})(BiometricType || (BiometricType = {}));
/**
 * @since 0.1.0
 */
export var ErrorCode;
(function (ErrorCode) {
    /**
     * The user cancelled the authentication.
     *
     * Only available on iOS.
     *
     * @since 0.1.0
     */
    ErrorCode["AppCanceled"] = "APP_CANCELED";
    /**
     * The user already has at least one biometric enrollment.
     *
     * Only available on Android.
     *
     * @since 7.0.0
     */
    ErrorCode["EnrollmentExists"] = "ENROLLMENT_EXISTS";
    /**
     * Biometric authentication is locked out due to too many failed attempts.
     *
     * @since 0.1.0
     */
    ErrorCode["Lockout"] = "LOCKOUT";
    /**
     * There is no active authentication session to cancel.
     *
     * @since 7.0.0
     */
    ErrorCode["NotActive"] = "NOT_ACTIVE";
    /**
     * The user has no biometric authentication enrolled on the device.
     *
     * @since 0.1.0
     */
    ErrorCode["NotEnrolled"] = "NOT_ENROLLED";
    /**
     * The device does not support biometric authentication.
     *
     * @since 0.1.0
     */
    ErrorCode["Unavailable"] = "UNAVAILABLE";
    /**
     * The system canceled the authentication.
     *
     * @since 0.1.0
     */
    ErrorCode["SystemCanceled"] = "SYSTEM_CANCELED";
    /**
     * The authentication timed out.
     *
     * Only available on Android.
     *
     * @since 0.1.0
     */
    ErrorCode["Timeout"] = "TIMEOUT";
    /**
     * The user canceled the operation.
     *
     * @since 0.1.0
     */
    ErrorCode["UserCanceled"] = "USER_CANCELED";
})(ErrorCode || (ErrorCode = {}));
//# sourceMappingURL=definitions.js.map