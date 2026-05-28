export interface GeocoderPlugin {
    /**
     * Translate an address into geographic coordinates.
     *
     * Only available on Android and iOS.
     *
     * @since 0.0.1
     */
    geocode(options: GeocodeOptions): Promise<GeocodeResult>;
    /**
     * Translate geographic coordinates into a human-readable address.
     *
     * Only available on Android and iOS.
     *
     * @since 0.0.1
     */
    geodecode(options: GeodecodeOptions): Promise<GeodecodeResult>;
}
/**
 * @since 0.0.1
 */
export interface GeocodeOptions {
    /**
     * The address to geocode.
     *
     * @since 0.0.1
     */
    address: string;
    /**
     * The locale (BCP 47 language tag) to use for the geocoding request.
     *
     * By default, the device's locale is used.
     *
     * @since 0.0.1
     * @example "en-US"
     */
    locale?: string;
    /**
     * The API key to use for the geocoding service.
     *
     * Only available on Web.
     *
     * @since 0.0.1
     */
    webApiKey?: string;
    /**
     * The provider to use for the geocoding service.
     *
     * Only available on Web.
     *
     * @since 0.0.1
     * @default 'openstreetmaps'
     */
    webProvider?: 'googlemaps' | 'openstreetmaps';
    /**
     * The User-Agent identifying your application.
     *
     * Only available on the web.
     *
     * @since 0.0.1
     * @example 'my-geocoder-app/1.0 (https://example.com/contact)'
     */
    webUserAgent?: string;
}
/**
 * @since 0.0.1
 */
export interface GeocodeResult {
    /**
     * The latitude of the geocoded location.
     *
     * @since 0.0.1
     */
    latitude: number;
    /**
     * The longitude of the geocoded location.
     *
     * @since 0.0.1
     */
    longitude: number;
}
/**
 * @since 0.0.1
 */
export interface GeodecodeOptions {
    /**
     * The latitude of the location to reverse geocode.
     *
     * @since 0.0.1
     */
    latitude: number;
    /**
     * The maximum number of results to return.
     *
     * @since 0.0.1
     * @example 10
     * @default 5
     */
    limit?: number;
    /**
     * The longitude of the location to reverse geocode.
     *
     * @since 0.0.1
     */
    longitude: number;
    /**
     * The API key to use for the geocoding service.
     *
     * Only available on Web.
     *
     * @since 0.0.1
     */
    webApiKey?: string;
    /**
     * The provider to use for the geocoding service.
     *
     * Only available on Web.
     *
     * @since 0.0.1
     * @default 'openstreetmaps'
     */
    webProvider?: 'googlemaps' | 'openstreetmaps';
    /**
     * The User-Agent identifying your application.
     *
     * Only needed if `webProvider` is set to `openstreetmaps` which uses the Nominatim service
     * (see https://operations.osmfoundation.org/policies/nominatim/). The goal is to be able to
     * limit the number of requests per application.
     *
     * Only available on the web.
     *
     * @since 0.0.1
     * @example 'my-geocoder-app/1.0 (https://example.com/contact)'
     */
    webUserAgent?: string;
}
/**
 * @since 0.0.1
 */
export interface GeodecodeResult {
    /**
     * The list of addresses that match the given coordinates.
     *
     * The number of addresses returned is limited by the `limit` option.
     *
     * @since 0.0.1
     */
    addresses: Address[];
}
/**
 * @since 0.0.1
 */
export interface Address {
    /**
     * The administrative area (e.g. state or province) of the address.
     *
     * @since 0.0.1
     * @example "CA"
     */
    adminArea?: string;
    /**
     * The lines of the address.
     *
     * @since 0.0.1
     * @example ["101 Reykjavík", "Iceland"]
     */
    addressLines?: string[];
    /**
     * The country code of the address.
     *
     * @since 0.0.1
     * @example "US"
     */
    countryCode?: string;
    /**
     * The name of the country.
     *
     * @since 0.0.1
     * @example "Iceland"
     */
    countryName?: string;
    /**
     * The phone number of the address.
     *
     * @since 0.0.1
     * @example "+354 123 4567"
     */
    phoneNumber?: string;
    /**
     * The postal code of the address.
     *
     * @since 0.0.1
     * @example "94110"
     */
    postalCode?: string;
    /**
     * The sub-administrative area (e.g. county) of the address.
     *
     * @since 0.0.1
     * @example "Santa Clara County"
     */
    subAdminArea?: string;
    /**
     * The URL of the address.
     *
     * @since 0.0.1
     * @example "https://example.com"
     */
    url?: string;
}
