var capacitorGeocoder = (function (exports, core, UniversalGeocoder) {
    'use strict';

    const Geocoder = core.registerPlugin('Geocoder', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.GeocoderWeb()),
    });

    class GeocoderWeb extends core.WebPlugin {
        async geocode(options) {
            var _a, _b;
            const provider = (_a = options.webProvider) !== null && _a !== void 0 ? _a : 'openstreetmap';
            let coordinates;
            if (provider === 'googlemaps') {
                if (!options.webApiKey) {
                    throw new Error(GeocoderWeb.ERROR_WEB_API_KEY_MISSING);
                }
                const geocoder = UniversalGeocoder.createGeocoder({
                    provider: provider,
                    apiKey: options.webApiKey,
                    useSsl: true,
                    useJsonp: false,
                });
                const locale = (_b = options.locale) !== null && _b !== void 0 ? _b : Intl.DateTimeFormat().resolvedOptions().locale;
                const result = await geocoder.geocode({
                    text: options.address,
                    locale: locale,
                });
                if (!result || result.length < 1) {
                    throw new Error(GeocoderWeb.ERROR_NO_RESULTS);
                }
                coordinates = result[0].getCoordinates();
            }
            else {
                if (!options.webUserAgent) {
                    throw new Error(GeocoderWeb.ERROR_WEB_USER_AGENT_MISSING);
                }
                const geocoder = UniversalGeocoder.createGeocoder({
                    provider,
                    userAgent: options.webUserAgent,
                    useSsl: true,
                });
                const result = await (geocoder === null || geocoder === void 0 ? void 0 : geocoder.geocode(options.address));
                if (!result || result.length < 1) {
                    throw new Error(GeocoderWeb.ERROR_NO_RESULTS);
                }
                coordinates = result[0].getCoordinates();
            }
            if (!coordinates) {
                throw new Error(GeocoderWeb.ERROR_NO_RESULTS);
            }
            let latitude;
            let longitude;
            if (typeof coordinates.latitude === 'string') {
                latitude = parseFloat(coordinates.latitude);
            }
            else {
                latitude = coordinates.latitude;
            }
            if (typeof coordinates.longitude === 'string') {
                longitude = parseFloat(coordinates.longitude);
            }
            else {
                longitude = coordinates.longitude;
            }
            return { latitude, longitude };
        }
        async geodecode(options) {
            var _a, _b;
            const provider = (_a = options.webProvider) !== null && _a !== void 0 ? _a : 'openstreetmap';
            if (provider === 'googlemaps') {
                if (!options.webApiKey) {
                    throw new Error(GeocoderWeb.ERROR_WEB_API_KEY_MISSING);
                }
                const geocoder = UniversalGeocoder.createGeocoder({
                    provider,
                    apiKey: options.webApiKey,
                    useSsl: true,
                    useJsonp: false,
                });
                const reverseQuery = UniversalGeocoder.GoogleMapsReverseQuery.create({
                    limit: (_b = options.limit) !== null && _b !== void 0 ? _b : 5,
                    coordinates: {
                        latitude: `${options.latitude}`,
                        longitude: `${options.longitude}`,
                    },
                });
                const result = await geocoder.geodecode(reverseQuery);
                return result.reduce((acc, current) => {
                    const address = this.mapGeocodedToAddress(current);
                    acc.addresses.push(address);
                    return acc;
                }, { addresses: [] });
            }
            else {
                if (!options.webUserAgent) {
                    throw new Error(GeocoderWeb.ERROR_WEB_USER_AGENT_MISSING);
                }
                const geocoder = UniversalGeocoder.createGeocoder({
                    provider,
                    userAgent: options.webUserAgent,
                    useSsl: true,
                });
                const result = await (geocoder === null || geocoder === void 0 ? void 0 : geocoder.geodecode(options.latitude, options.longitude));
                return (result !== null && result !== void 0 ? result : []).reduce((acc, current) => {
                    const address = this.mapGeocodedToAddress(current);
                    acc.addresses.push(address);
                    return acc;
                }, { addresses: [] });
            }
        }
        mapGeocodedToAddress(data) {
            return {
                adminArea: this.pickAdminArea(data),
                subAdminArea: this.pickSubAdminArea(data),
                countryCode: data.getCountryCode(),
                countryName: data.getCountry(),
                phoneNumber: undefined,
                postalCode: data.getPostalCode(),
                url: undefined,
                addressLines: this.buildAddressLines(data),
            };
        }
        pickAdminArea(data) {
            var _a;
            const region = data.getRegion();
            if (region) {
                return region;
            }
            else {
                const adminLevels = data.getAdminLevels();
                return (_a = adminLevels.find(level => level.getLevel() === 1)) === null || _a === void 0 ? void 0 : _a.getName();
            }
        }
        pickSubAdminArea(data) {
            var _a;
            const adminLevels = data.getAdminLevels();
            const subLevel = (_a = adminLevels
                .find(level => level.getLevel() === 1)) === null || _a === void 0 ? void 0 : _a.getName();
            return subLevel || data.getSubLocality() || undefined;
        }
        buildAddressLines(data) {
            var _a, _b, _c, _d, _e, _f;
            const line1Parts = [
                (_a = data.getStreetNumber()) === null || _a === void 0 ? void 0 : _a.trim(),
                (_b = data.getStreetName()) === null || _b === void 0 ? void 0 : _b.trim(),
            ].filter(part => part !== '' && part !== undefined);
            const line2Parts = [
                (_c = data.getPostalCode()) === null || _c === void 0 ? void 0 : _c.trim(),
                (_d = data.getLocality()) === null || _d === void 0 ? void 0 : _d.trim(),
            ].filter(part => part !== '' && part !== undefined);
            const line3Parts = [
                (_e = data.getRegion()) === null || _e === void 0 ? void 0 : _e.trim(),
                (_f = data.getCountry()) === null || _f === void 0 ? void 0 : _f.trim(),
            ].filter(part => part !== '' && part !== undefined);
            const lines = [];
            if (line1Parts.length) {
                lines.push(line1Parts.join(' '));
            }
            if (line2Parts.length) {
                lines.push(line2Parts.join(' '));
            }
            if (line3Parts.length) {
                lines.push(line3Parts.join(', '));
            }
            // Fallback
            if (!lines.length) {
                const formattedAddress = data.getFormattedAddress();
                if (formattedAddress) {
                    lines.push(formattedAddress);
                }
            }
            return lines;
        }
    }
    GeocoderWeb.ERROR_NO_RESULTS = 'No results found.';
    GeocoderWeb.ERROR_WEB_API_KEY_MISSING = 'webApiKey must be provided.';
    GeocoderWeb.ERROR_WEB_USER_AGENT_MISSING = 'webUserAgent must be provided.';

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        GeocoderWeb: GeocoderWeb
    });

    exports.Geocoder = Geocoder;

    return exports;

})({}, capacitorExports, UniversalGeocoder);
//# sourceMappingURL=plugin.js.map
