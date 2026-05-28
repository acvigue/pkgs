package io.capawesome.capacitorjs.plugins.geocoder;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.Logger;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import io.capawesome.capacitorjs.plugins.geocoder.classes.interfaces.NonEmptyResultCallback;
import io.capawesome.capacitorjs.plugins.geocoder.classes.interfaces.Result;
import io.capawesome.capacitorjs.plugins.geocoder.classes.options.GeocodeOptions;
import io.capawesome.capacitorjs.plugins.geocoder.classes.options.GeodecodeOptions;

@CapacitorPlugin(name = "Geocoder")
public class GeocoderPlugin extends Plugin {

    public static final String ERROR_ADDRESS_MISSING = "address must be provided.";
    public static final String ERROR_LATITUDE_MISSING = "latitude must be provided";
    public static final String ERROR_LONGITUDE_MISSING = "longitude must be provided";
    public static final String ERROR_NO_RESULTS_FOUND = "No results found.";
    public static final String ERROR_UNAVAILABLE = "Geocoder is not available on this device.";
    public static final String ERROR_UNKNOWN_ERROR = "An unknown error has occurred.";

    public static final String TAG = "GeocoderPlugin";

    private Geocoder implementation;

    @Override
    public void load() {
        super.load();
        this.implementation = new Geocoder(this);
    }

    @PluginMethod
    public void geocode(PluginCall call) {
        try {
            GeocodeOptions options = new GeocodeOptions(call);
            NonEmptyResultCallback<Result> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull Result result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.geocode(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void geodecode(PluginCall call) {
        try {
            GeodecodeOptions options = new GeodecodeOptions(call);
            NonEmptyResultCallback<Result> callback = new NonEmptyResultCallback<Result>() {
                @Override
                public void success(@NonNull Result result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.geodecode(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    private void rejectCall(@NonNull PluginCall call, @NonNull Exception exception) {
        String message = exception.getMessage();
        if (message == null) {
            message = ERROR_UNKNOWN_ERROR;
        }
        Logger.error(TAG, message, exception);
        call.reject(message);
    }

    private void resolveCall(@NonNull PluginCall call) {
        call.resolve();
    }

    private void resolveCall(@NonNull PluginCall call, @Nullable Result result) {
        if (result == null) {
            call.resolve();
        } else {
            call.resolve(result.toJSObject());
        }
    }
}
