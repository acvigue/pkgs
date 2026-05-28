package io.capawesome.capacitorjs.plugins.pedometer;

import android.Manifest;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.Logger;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;
import io.capawesome.capacitorjs.plugins.pedometer.classes.Measurement;
import io.capawesome.capacitorjs.plugins.pedometer.classes.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.pedometer.classes.interfaces.NonEmptyResultCallback;
import io.capawesome.capacitorjs.plugins.pedometer.classes.interfaces.Result;
import io.capawesome.capacitorjs.plugins.pedometer.classes.results.CheckPermissionsResult;
import io.capawesome.capacitorjs.plugins.pedometer.classes.results.GetMeasurementResult;
import io.capawesome.capacitorjs.plugins.pedometer.classes.results.IsAvailableResult;

@CapacitorPlugin(
    name = "Pedometer",
    permissions = {
        @Permission(alias = PedometerPlugin.PERMISSION_ACTIVITY_RECOGNITION, strings = { Manifest.permission.ACTIVITY_RECOGNITION })
    }
)
public class PedometerPlugin extends Plugin {

    public static final String CALLBACK_ACTIVITY_RECOGNITION = "activityRecognitionPermissionCallback";
    public static final String ERROR_DATA_NOT_RECEIVED = "No pedometer data received.";
    public static final String ERROR_PEDOMETER_UNAVAILABLE = "Not available on this device.";
    public static final String ERROR_UNKNOWN_ERROR = "An unknown error has occurred.";
    public static final String PERMISSION_ACTIVITY_RECOGNITION = "activityRecognition";
    public static final String PERMISSION_DENIED = "Activity recognition permission denied.";
    public static final String EVENT_MEASUREMENT = "measurement";
    public static final String TAG = "PedometerPlugin";

    private final Pedometer implementation = new Pedometer(this);

    @PluginMethod
    public void getMeasurement(PluginCall call) {
        try {
            if (getPermissionState(PERMISSION_ACTIVITY_RECOGNITION) != PermissionState.GRANTED) {
                requestPermissionForAlias(PERMISSION_ACTIVITY_RECOGNITION, call, CALLBACK_ACTIVITY_RECOGNITION);
                return;
            }

            NonEmptyResultCallback<GetMeasurementResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull GetMeasurementResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.getMeasurement(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isAvailable(PluginCall call) {
        try {
            NonEmptyResultCallback<IsAvailableResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull IsAvailableResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.isAvailable(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void startMeasurementUpdates(PluginCall call) {
        try {
            if (getPermissionState(PERMISSION_ACTIVITY_RECOGNITION) != PermissionState.GRANTED) {
                requestPermissionForAlias(PERMISSION_ACTIVITY_RECOGNITION, call, CALLBACK_ACTIVITY_RECOGNITION);
                return;
            }

            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call, null);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.startMeasurementUpdates(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void stopMeasurementUpdates(PluginCall call) {
        try {
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call, null);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.stopMeasurementUpdates(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void checkPermissions(PluginCall call) {
        try {
            PermissionState state = getPermissionState("activityRecognition");
            resolveCall(call, new CheckPermissionsResult(state));
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void removeAllListeners(PluginCall call) {
        super.removeAllListeners(call);
        implementation.stopMeasurementUpdates(null);
    }

    @PluginMethod
    public void requestPermissions(PluginCall call) {
        try {
            requestPermissionForAlias("activityRecognition", call, "activityRecognitionPermissionCallback");
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PermissionCallback
    private void activityRecognitionPermissionCallback(PluginCall call) {
        try {
            String methodName = call.getMethodName();

            if (methodName == null) {
                checkPermissions(call);
                return;
            }

            switch (methodName) {
                case "getMeasurement":
                    if (getPermissionState(PERMISSION_ACTIVITY_RECOGNITION) != PermissionState.GRANTED) {
                        rejectCall(call, new Exception(PERMISSION_DENIED));
                        return;
                    }
                    getMeasurement(call);
                    break;
                case "startMeasurementUpdates":
                    if (getPermissionState(PERMISSION_ACTIVITY_RECOGNITION) != PermissionState.GRANTED) {
                        rejectCall(call, new Exception(PERMISSION_DENIED));
                        return;
                    }
                    startMeasurementUpdates(call);
                    break;
                case "checkPermissions":
                default:
                    checkPermissions(call);
                    break;
            }
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    public void notifyMeasurementEventListeners(@NonNull Measurement measurement) {
        notifyListeners(PedometerPlugin.EVENT_MEASUREMENT, measurement.toJSObject());
    }

    private void rejectCall(@NonNull PluginCall call, @NonNull Exception exception) {
        String message = exception.getMessage();
        if (message == null) {
            message = ERROR_UNKNOWN_ERROR;
        }
        Logger.error(TAG, message, exception);
        call.reject(message);
    }

    private void resolveCall(@NonNull PluginCall call, @Nullable Result result) {
        if (result == null) {
            call.resolve();
        } else {
            call.resolve(result.toJSObject());
        }
    }
}
