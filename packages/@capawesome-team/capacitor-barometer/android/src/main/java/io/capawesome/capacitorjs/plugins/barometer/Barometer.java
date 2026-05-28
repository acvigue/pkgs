package io.capawesome.capacitorjs.plugins.barometer;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import io.capawesome.capacitorjs.plugins.barometer.classes.Measurement;
import io.capawesome.capacitorjs.plugins.barometer.classes.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.barometer.classes.interfaces.NonEmptyResultCallback;
import io.capawesome.capacitorjs.plugins.barometer.classes.results.CheckPermissionsResult;
import io.capawesome.capacitorjs.plugins.barometer.classes.results.GetMeasurementResult;
import io.capawesome.capacitorjs.plugins.barometer.classes.results.IsAvailableResult;

public class Barometer {

    @NonNull
    private final BarometerPlugin plugin;

    private boolean measurementUpdatesActive = false;

    @Nullable
    private SensorEventListener sensorEventListener;

    public Barometer(@NonNull BarometerPlugin plugin) {
        this.plugin = plugin;
    }

    public void getMeasurement(@NonNull NonEmptyResultCallback<GetMeasurementResult> callback) throws Exception {
        SensorManager sensorManager = (SensorManager) plugin.getContext().getSystemService(Context.SENSOR_SERVICE);
        Sensor pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE);

        if (pressureSensor == null) {
            throw new Exception(BarometerPlugin.ERROR_BAROMETER_UNAVAILABLE);
        }

        final SensorEventListener listener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                sensorManager.unregisterListener(this);
                Measurement measurement = new Measurement(event);
                callback.success(new GetMeasurementResult(measurement));
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {}
        };

        sensorManager.registerListener(listener, pressureSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    public void isAvailable(@NonNull NonEmptyResultCallback<IsAvailableResult> callback) {
        SensorManager sensorManager = (SensorManager) plugin.getContext().getSystemService(Context.SENSOR_SERVICE);
        Sensor pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE);
        boolean isAvailable = pressureSensor != null;
        callback.success(new IsAvailableResult(isAvailable));
    }

    public void startMeasurementUpdates(@NonNull EmptyCallback callback) {
        if (measurementUpdatesActive) {
            callback.success();
            return;
        }

        SensorManager sensorManager = (SensorManager) plugin.getContext().getSystemService(Context.SENSOR_SERVICE);
        Sensor pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE);
        if (pressureSensor == null) {
            callback.error(new Exception(BarometerPlugin.ERROR_BAROMETER_UNAVAILABLE));
            return;
        }

        sensorEventListener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                Measurement measurement = new Measurement(event);
                plugin.notifyMeasurementEventListeners(measurement);
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {}
        };

        sensorManager.registerListener(sensorEventListener, pressureSensor, SensorManager.SENSOR_DELAY_NORMAL);
        measurementUpdatesActive = true;
        callback.success();
    }

    public void stopMeasurementUpdates(@Nullable EmptyCallback callback) {
        SensorManager sensorManager = (SensorManager) plugin.getContext().getSystemService(Context.SENSOR_SERVICE);
        sensorManager.unregisterListener(sensorEventListener);
        measurementUpdatesActive = false;
        if (callback != null) {
            callback.success();
        }
    }

    public void checkPermissions(@NonNull NonEmptyResultCallback<CheckPermissionsResult> callback) throws Exception {
        SensorManager sensorManager = (SensorManager) plugin.getContext().getSystemService(Context.SENSOR_SERVICE);
        Sensor pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE);

        if (pressureSensor == null) {
            throw new Exception(BarometerPlugin.ERROR_BAROMETER_UNAVAILABLE);
        }

        callback.success(new CheckPermissionsResult("granted"));
    }
}
