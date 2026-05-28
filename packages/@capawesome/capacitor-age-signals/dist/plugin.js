var capacitorAgeSignals = (function (exports, core) {
    'use strict';

    /**
     * @since 0.0.1
     */
    exports.UserStatus = void 0;
    (function (UserStatus) {
        /**
         * The user is over 18. Google verified the user's age using a commercially reasonable method such as a government-issued ID, credit card, or facial age estimation.
         *
         * @since 0.0.1
         */
        UserStatus["Verified"] = "VERIFIED";
        /**
         * The user has a supervised Google Account managed by a parent who sets their age.
         * Use `ageLower` and `ageUpper` to determine the user's age range.
         *
         * @since 0.0.1
         */
        UserStatus["Supervised"] = "SUPERVISED";
        /**
         * The user has a supervised Google Account, and their supervising parent has not yet approved one or more pending significant changes.
         * Use `ageLower` and `ageUpper` to determine the user's age range.
         * Use `mostRecentApprovalDate` to determine the last significant change that was approved.
         *
         * @since 0.0.1
         */
        UserStatus["SupervisedApprovalPending"] = "SUPERVISED_APPROVAL_PENDING";
        /**
         * The user has a supervised Google Account, and their supervising parent denied approval for one or more significant changes.
         * Use `ageLower` and `ageUpper` to determine the user's age range.
         * Use `mostRecentApprovalDate` to determine the last significant change that was approved.
         *
         * @since 0.0.1
         */
        UserStatus["SupervisedApprovalDenied"] = "SUPERVISED_APPROVAL_DENIED";
        /**
         * The user's age is unknown and the user is in an applicable jurisdiction or region.
         * To obtain an age signal from Google Play, ask the user to visit the Play Store to resolve their status.
         *
         * @since 0.0.1
         */
        UserStatus["Unknown"] = "UNKNOWN";
        /**
         * The user has self-declared or guardian-declared their age.
         *
         * Only available on Android.
         *
         * @since 0.4.0
         */
        UserStatus["Declared"] = "DECLARED";
        /**
         * The user is either not in an applicable jurisdiction or region, or the user does not share their age with apps.
         *
         * @since 0.0.1
         */
        UserStatus["Empty"] = "EMPTY";
    })(exports.UserStatus || (exports.UserStatus = {}));
    /**
     * @since 0.0.1
     */
    exports.ErrorCode = void 0;
    (function (ErrorCode) {
        /**
         * The Play Age Signals API is not available. The Play Store app version installed on the device might be old.
         *
         * @since 0.0.1
         */
        ErrorCode["ApiNotAvailable"] = "API_NOT_AVAILABLE";
        /**
         * No Play Store app is found on the device.
         *
         * @since 0.0.1
         */
        ErrorCode["PlayStoreNotFound"] = "PLAY_STORE_NOT_FOUND";
        /**
         * No available network is found.
         *
         * @since 0.0.1
         */
        ErrorCode["NetworkError"] = "NETWORK_ERROR";
        /**
         * Play Services is not available or its version is too old.
         *
         * @since 0.0.1
         */
        ErrorCode["PlayServicesNotFound"] = "PLAY_SERVICES_NOT_FOUND";
        /**
         * Binding to the service in the Play Store has failed. This can be due to having an old Play Store version installed on the device or device memory is overloaded.
         *
         * @since 0.0.1
         */
        ErrorCode["CannotBindToService"] = "CANNOT_BIND_TO_SERVICE";
        /**
         * The Play Store app needs to be updated.
         *
         * @since 0.0.1
         */
        ErrorCode["PlayStoreVersionOutdated"] = "PLAY_STORE_VERSION_OUTDATED";
        /**
         * Play Services needs to be updated.
         *
         * @since 0.0.1
         */
        ErrorCode["PlayServicesVersionOutdated"] = "PLAY_SERVICES_VERSION_OUTDATED";
        /**
         * There was a transient error in the client device.
         *
         * @since 0.0.1
         */
        ErrorCode["ClientTransientError"] = "CLIENT_TRANSIENT_ERROR";
        /**
         * The app was not installed by Google Play.
         *
         * @since 0.0.1
         */
        ErrorCode["AppNotOwned"] = "APP_NOT_OWNED";
        /**
         * Unknown internal error.
         *
         * @since 0.0.1
         */
        ErrorCode["InternalError"] = "INTERNAL_ERROR";
        /**
         * The Age Signals SDK version is outdated.
         *
         * Only available on Android.
         *
         * @since 0.4.0
         */
        ErrorCode["SdkVersionOutdated"] = "SDK_VERSION_OUTDATED";
    })(exports.ErrorCode || (exports.ErrorCode = {}));
    /**
     * @since 0.4.0
     */
    exports.AgeRangeDeclaration = void 0;
    (function (AgeRangeDeclaration) {
        /**
         * The age range was self-declared by the user without external verification.
         *
         * @since 0.4.0
         */
        AgeRangeDeclaration["SelfDeclared"] = "SELF_DECLARED";
        /**
         * The age range was declared by a guardian without external verification.
         *
         * @since 0.4.0
         */
        AgeRangeDeclaration["GuardianDeclared"] = "GUARDIAN_DECLARED";
        /**
         * The age range was set using a scrutinized method, like a credit card or government ID.
         *
         * @since 0.4.0
         */
        AgeRangeDeclaration["Confirmed"] = "CONFIRMED";
    })(exports.AgeRangeDeclaration || (exports.AgeRangeDeclaration = {}));

    const AgeSignals = core.registerPlugin('AgeSignals', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.AgeSignalsWeb()),
    });

    class AgeSignalsWeb extends core.WebPlugin {
        async checkAgeSignals(_options) {
            throw this.unimplemented('Not implemented on web.');
        }
        async checkEligibility() {
            throw this.unimplemented('Not implemented on web.');
        }
        async setUseFakeManager(_options) {
            throw this.unimplemented('Not implemented on web.');
        }
        async setNextAgeSignalsResult(_options) {
            throw this.unimplemented('Not implemented on web.');
        }
        async setNextAgeSignalsException(_options) {
            throw this.unimplemented('Not implemented on web.');
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        AgeSignalsWeb: AgeSignalsWeb
    });

    exports.AgeSignals = AgeSignals;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
