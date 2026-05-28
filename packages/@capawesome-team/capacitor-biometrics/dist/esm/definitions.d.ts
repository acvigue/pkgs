export interface BiometricsPlugin {
    /**
     * Authenticates the user locally using the device's biometric authentication.
     *
     * This method will show a prompt to the user asking them to authenticate
     * using their biometrics (e.g., fingerprint, face recognition). If the user
     * successfully authenticates, the promise resolves. If the user cancels
     * the authentication or if an error occurs, the promise rejects.
     *
     * It is recommended to check if biometrics is available and enrolled
     * using the `isAvailable()` and `isEnrolled()` methods before calling
     * this method.
     *
     * On **iOS**, the first time the user is prompted to authenticate, they will
     * be asked for permission to use biometrics. If the user denies permission,
     * the promise will reject with an error.
     *
     * Only available on Android and iOS.
     *
     * @since 0.1.0
     */
    authenticate(options?: AuthenticateOptions): Promise<void>;
    /**
     * Cancel the ongoing authentication session and dismisses the prompt.
     *
     * This method is only available on Android (SDK 29+) and iOS.
     *
     * @since 7.0.0
     */
    cancelAuthentication(): Promise<void>;
    /**
     * Prompt the user to enroll their biometrics.
     *
     * This method is only available on Android.
     *
     * @since 7.0.0
     */
    enroll(): Promise<void>;
    /**
     * Check whether the user authenticated using a device credential
     * or a biometric credential.
     *
     * Only available on Android.
     *
     * @since 0.2.0
     */
    getAuthenticationType(): Promise<GetAuthenticationTypeResult>;
    /**
     * Returns the biometric strength level of the device.
     *
     * Only available on Android.
     *
     * @since 0.1.0
     * @see https://source.android.com/docs/security/features/biometric/measure#biometric-classes
     */
    getBiometricStrengthLevel(): Promise<GetBiometricStrengthLevelResult>;
    /**
     * Returns the type of biometric authentication available on the device.
     *
     * If multiple biometric types are available, returns the highest priority type
     * based on the following order: Face > Iris > Fingerprint.
     *
     * Only available on Android and iOS.
     *
     * @since 0.5.1
     */
    getBiometricType(): Promise<GetBiometricTypeResult>;
    /**
     * Check whether or not the device's credential (e.g., PIN, password)
     * has been set up by the current user of the device.
     *
     * Only available on Android and iOS.
     *
     * @since 0.1.0
     */
    hasDeviceCredential(): Promise<HasDeviceCredentialResult>;
    /**
     * Check whether or not biometrics is available on the device.
     *
     * Only available on Android and iOS.
     *
     * @since 0.1.0
     */
    isAvailable(): Promise<IsAvailableResult>;
    /**
     * Check whether or not biometrics is available on the device and
     * has been configured by the current user of the device.
     *
     * Only available on Android and iOS.
     *
     * @since 0.1.0
     */
    isEnrolled(): Promise<IsEnrolledResult>;
}
export interface AuthenticateOptions {
    /**
     * Whether or not to allow the user to authenticate using their device's
     * credential (e.g., PIN, password) if biometric authentication is not
     * available or fails.
     *
     * You can check if the device's credential is set up using the
     * `hasDeviceCredential()` method.
     *
     * @since 0.1.0
     * @example true
     * @default false
     */
    allowDeviceCredential?: boolean;
    /**
     * The Android biometric strength to use for authentication.
     *
     * You can check the supported biometric strength level of the device using
     * the `getBiometricStrengthLevel()` method.
     *
     * **Note**: On Android API Level 28 and 29, this will always be set to
     * `AndroidBiometricStrength.WEAK` regardless of the value passed in if
     * `allowDeviceCredential` is set to `true`. This is a known limitation.
     *
     * Only available on Android.
     *
     * @since 0.1.0
     * @example AndroidBiometricStrength.STRONG
     * @default AndroidBiometricStrength.WEAK
     */
    androidBiometricStrength?: BiometricStrength;
    /**
     * The negative button text of the authentication prompt.
     *
     * @since 0.1.0
     * @example "Cancel"
     */
    cancelButtonText?: string;
    /**
     * The fallback button text of the authentication prompt.
     *
     * Only available on iOS.
     *
     * @since 0.1.0
     * @example "Use Passcode"
     */
    iosFallbackButtonText?: string;
    /**
     * The subtitle of the authentication prompt.
     *
     * @since 0.1.0
     * @example "Please authenticate using your biometrics"
     */
    subtitle?: string;
    /**
     * The title of the authentication prompt.
     *
     * @since 0.1.0
     * @example "Authentication required"
     */
    title?: string;
}
/**
 * @since 0.2.0
 */
export interface GetAuthenticationTypeResult {
    /**
     * The type of authentication used by the user.
     *
     * @since 0.2.0
     * @example AuthenticationType.DeviceCredential
     */
    authenticationType: AuthenticationType;
}
/**
 * @since 0.1.0
 */
export interface GetBiometricStrengthLevelResult {
    /**
     * The supported biometric strength level of the device.
     *
     * @since 0.1.0
     * @example AndroidBiometricStrength.STRONG
     */
    strengthLevel: BiometricStrength;
}
/**
 * @since 0.5.1
 */
export interface GetBiometricTypeResult {
    /**
     * The type of biometric authentication available on the device.
     *
     * @since 0.5.1
     * @example BiometricType.Fingerprint
     */
    biometricType: BiometricType;
}
/**
 * @since 0.1.0
 */
export interface HasDeviceCredentialResult {
    /**
     * Whether or not the device's credential (e.g., PIN, password) has been
     * set up by the current user of the device.
     *
     * @since 0.1.0
     * @example true
     */
    hasDeviceCredential: boolean;
}
/**
 * @since 0.1.0
 */
export interface IsEnrolledResult {
    /**
     * Whether or not biometrics is supported by the device and
     * has been configured by the current user of the device.
     *
     * @since 0.1.0
     * @example true
     */
    isEnrolled: boolean;
}
/**
 * @since 0.1.0
 */
export interface IsAvailableResult {
    /**
     * Whether or not biometric authentication is available on the device.
     *
     * @since 0.1.0
     * @example true
     */
    isAvailable: boolean;
}
/**
 * @since 0.2.0
 */
export declare enum AuthenticationType {
    /**
     * The user authenticated using a biometric credential.
     *
     * @since 0.2.0
     */
    Biometric = "BIOMETRIC",
    /**
     * The user authenticated using a device credential (e.g., PIN, password).
     *
     * @since 0.2.0
     */
    DeviceCredential = "DEVICE_CREDENTIAL",
    /**
     * The user authenticated via an unknown method.
     *
     * This value may be returned on older Android versions
     * due to partial incompatibility with a newer API.
     *
     * @since 0.2.0
     */
    Unknown = "UNKNOWN"
}
/**
 * @since 0.1.0
 */
export declare enum BiometricStrength {
    /**
     * @since 0.1.0
     */
    Strong = "STRONG",
    /**
     * @since 0.1.0
     */
    Weak = "WEAK"
}
/**
 * @since 0.5.1
 */
export declare enum BiometricType {
    /**
     * Face authentication (Face ID on iOS, face recognition on Android).
     *
     * @since 0.5.1
     */
    Face = "FACE",
    /**
     * Fingerprint authentication (Touch ID on iOS, fingerprint on Android).
     *
     * @since 0.5.1
     */
    Fingerprint = "FINGERPRINT",
    /**
     * Iris authentication.
     *
     * Only available on Android.
     *
     * @since 0.5.1
     */
    Iris = "IRIS",
    /**
     * No biometric authentication available on the device.
     *
     * @since 0.5.1
     */
    None = "NONE"
}
/**
 * @since 0.1.0
 */
export declare enum ErrorCode {
    /**
     * The user cancelled the authentication.
     *
     * Only available on iOS.
     *
     * @since 0.1.0
     */
    AppCanceled = "APP_CANCELED",
    /**
     * The user already has at least one biometric enrollment.
     *
     * Only available on Android.
     *
     * @since 7.0.0
     */
    EnrollmentExists = "ENROLLMENT_EXISTS",
    /**
     * Biometric authentication is locked out due to too many failed attempts.
     *
     * @since 0.1.0
     */
    Lockout = "LOCKOUT",
    /**
     * There is no active authentication session to cancel.
     *
     * @since 7.0.0
     */
    NotActive = "NOT_ACTIVE",
    /**
     * The user has no biometric authentication enrolled on the device.
     *
     * @since 0.1.0
     */
    NotEnrolled = "NOT_ENROLLED",
    /**
     * The device does not support biometric authentication.
     *
     * @since 0.1.0
     */
    Unavailable = "UNAVAILABLE",
    /**
     * The system canceled the authentication.
     *
     * @since 0.1.0
     */
    SystemCanceled = "SYSTEM_CANCELED",
    /**
     * The authentication timed out.
     *
     * Only available on Android.
     *
     * @since 0.1.0
     */
    Timeout = "TIMEOUT",
    /**
     * The user canceled the operation.
     *
     * @since 0.1.0
     */
    UserCanceled = "USER_CANCELED"
}
