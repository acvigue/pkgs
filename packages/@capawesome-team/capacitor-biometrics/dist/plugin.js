var capacitorBiometrics = (function (exports, core) {
    'use strict';

    /**
     * @since 0.2.0
     */
    exports.AuthenticationType = void 0;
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
    })(exports.AuthenticationType || (exports.AuthenticationType = {}));
    /**
     * @since 0.1.0
     */
    exports.BiometricStrength = void 0;
    (function (BiometricStrength) {
        /**
         * @since 0.1.0
         */
        BiometricStrength["Strong"] = "STRONG";
        /**
         * @since 0.1.0
         */
        BiometricStrength["Weak"] = "WEAK";
    })(exports.BiometricStrength || (exports.BiometricStrength = {}));
    /**
     * @since 0.5.1
     */
    exports.BiometricType = void 0;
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
    })(exports.BiometricType || (exports.BiometricType = {}));
    /**
     * @since 0.1.0
     */
    exports.ErrorCode = void 0;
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
    })(exports.ErrorCode || (exports.ErrorCode = {}));

    const Biometrics = core.registerPlugin('Biometrics', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.BiometricsWeb()),
    });

    class BiometricsWeb extends core.WebPlugin {
        async authenticate(_options) {
            throw this.createUnimplementedError();
        }
        async cancelAuthentication() {
            throw this.createUnimplementedError();
        }
        async enroll() {
            throw this.createUnimplementedError();
        }
        async getAuthenticationType() {
            throw this.createUnimplementedError();
        }
        async getBiometricStrengthLevel() {
            throw this.createUnimplementedError();
        }
        async getBiometricType() {
            throw this.createUnimplementedError();
        }
        async hasDeviceCredential() {
            throw this.createUnimplementedError();
        }
        async isEnrolled() {
            throw this.createUnimplementedError();
        }
        async isAvailable() {
            throw this.createUnimplementedError();
        }
        createUnimplementedError() {
            return new core.CapacitorException('This plugin method is not implemented on this platform.', core.ExceptionCode.Unimplemented);
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        BiometricsWeb: BiometricsWeb
    });

    exports.Biometrics = Biometrics;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
