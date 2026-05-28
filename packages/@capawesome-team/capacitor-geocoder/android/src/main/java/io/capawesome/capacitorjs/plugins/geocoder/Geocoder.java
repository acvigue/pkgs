package io.capawesome.capacitorjs.plugins.geocoder;

import android.content.Context;
import android.location.Address;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import io.capawesome.capacitorjs.plugins.geocoder.classes.interfaces.NonEmptyResultCallback;
import io.capawesome.capacitorjs.plugins.geocoder.classes.interfaces.Result;
import io.capawesome.capacitorjs.plugins.geocoder.classes.options.GeocodeOptions;
import io.capawesome.capacitorjs.plugins.geocoder.classes.options.GeodecodeOptions;
import io.capawesome.capacitorjs.plugins.geocoder.classes.results.GeocodeResult;
import io.capawesome.capacitorjs.plugins.geocoder.classes.results.GeodecodeResult;
import java.util.List;
import java.util.Locale;

public class Geocoder {

    @NonNull
    private final Context context;

    public Geocoder(@NonNull GeocoderPlugin plugin) {
        this.context = plugin.getContext();
    }

    public void geocode(@NonNull GeocodeOptions options, @NonNull NonEmptyResultCallback<Result> callback) {
        if (!android.location.Geocoder.isPresent()) {
            callback.error(new Exception(GeocoderPlugin.ERROR_UNAVAILABLE));
            return;
        }

        String address = options.address;
        Locale locale = options.locale;
        final android.location.Geocoder geocoder = (locale != null)
            ? new android.location.Geocoder(context, locale)
            : new android.location.Geocoder(context);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            geocoder.getFromLocationName(
                address,
                1,
                new android.location.Geocoder.GeocodeListener() {
                    @Override
                    public void onGeocode(@NonNull List<Address> addresses) {
                        if (addresses.isEmpty()) {
                            callback.error(new Exception(GeocoderPlugin.ERROR_NO_RESULTS_FOUND));
                            return;
                        }
                        callback.success(new GeocodeResult(addresses));
                    }

                    @Override
                    public void onError(@Nullable String errorMessage) {
                        callback.error(new Exception(errorMessage));
                    }
                }
            );
        } else {
            try {
                List<Address> addressList = geocoder.getFromLocationName(address, 1);
                if (addressList == null || addressList.isEmpty()) {
                    callback.error(new Exception(GeocoderPlugin.ERROR_NO_RESULTS_FOUND));
                    return;
                }
                callback.success(new GeocodeResult(addressList));
            } catch (Exception exception) {
                callback.error(exception);
            }
        }
    }

    public void geodecode(@NonNull GeodecodeOptions options, @NonNull NonEmptyResultCallback<Result> callback) {
        if (!android.location.Geocoder.isPresent()) {
            callback.error(new Exception(GeocoderPlugin.ERROR_UNAVAILABLE));
            return;
        }

        final android.location.Geocoder geocoder = new android.location.Geocoder(context);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            geocoder.getFromLocation(
                options.latitude,
                options.longitude,
                options.limit,
                new android.location.Geocoder.GeocodeListener() {
                    @Override
                    public void onGeocode(@NonNull List<Address> addresses) {
                        if (addresses.isEmpty()) {
                            callback.error(new Exception(GeocoderPlugin.ERROR_NO_RESULTS_FOUND));
                            return;
                        }
                        callback.success(new GeodecodeResult(addresses));
                    }

                    @Override
                    public void onError(@Nullable String errorMessage) {
                        callback.error(new Exception(errorMessage));
                    }
                }
            );
        } else {
            try {
                List<Address> addressList = geocoder.getFromLocation(options.latitude, options.longitude, options.limit);
                if (addressList == null || addressList.isEmpty()) {
                    callback.error(new Exception(GeocoderPlugin.ERROR_NO_RESULTS_FOUND));
                    return;
                }
                callback.success(new GeodecodeResult(addressList));
            } catch (Exception exception) {
                callback.error(exception);
            }
        }
    }
}
