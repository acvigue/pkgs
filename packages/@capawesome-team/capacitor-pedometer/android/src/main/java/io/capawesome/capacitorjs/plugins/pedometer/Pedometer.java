package io.capawesome.capacitorjs.plugins.pedometer;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.SystemClock;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import io.capawesome.capacitorjs.plugins.pedometer.classes.Measurement;
import io.capawesome.capacitorjs.plugins.pedometer.classes.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.pedometer.classes.interfaces.NonEmptyResultCallback;
import io.capawesome.capacitorjs.plugins.pedometer.classes.results.GetMeasurementResult;
import io.capawesome.capacitorjs.plugins.pedometer.classes.results.IsAvailableResult;

public class Pedometer {

    @NonNull
    private final PedometerPlugin plugin;

    private boolean measurementUpdatesActive = false;

    @Nullable
    private SensorEventListener sensorEventListener;

    public Pedometer(@NonNull PedometerPlugin plugin) {
        this.plugin = plugin;
    }

    public void getMeasurement(@NonNull NonEmptyResultCallback<GetMeasurementResult> callback) throws Exception {
        SensorManager sensorManager = (SensorManager) plugin.getContext().getSystemService(Context.SENSOR_SERVICE);
        Sensor pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        long currentTimeMillis = System.currentTimeMillis();
        long elapsedRealtime = SystemClock.elapsedRealtime();
        long start = currentTimeMillis - elapsedRealtime;

        if (pressureSensor == null) {
            throw new Exception(PedometerPlugin.ERROR_PEDOMETER_UNAVAILABLE);
        }

        final SensorEventListener listener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                sensorManager.unregisterListener(this);

                if (event == null) {
                    callback.error(new Exception(PedometerPlugin.ERROR_DATA_NOT_RECEIVED));
                    return;
                }

                Measurement measurement = new Measurement(event, start);
                callback.success(new GetMeasurementResult(measurement));
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {}
        };

        sensorManager.registerListener(listener, pressureSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    public void isAvailable(@NonNull NonEmptyResultCallback<IsAvailableResult> callback) {
        SensorManager sensorManager = (SensorManager) plugin.getContext().getSystemService(Context.SENSOR_SERVICE);
        Sensor stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        boolean isAvailable = stepCounter != null;
        callback.success(new IsAvailableResult(isAvailable));
    }

    public void startMeasurementUpdates(@NonNull EmptyCallback callback) {
        if (measurementUpdatesActive) {
            callback.success();
            return;
        }

        SensorManager sensorManager = (SensorManager) plugin.getContext().getSystemService(Context.SENSOR_SERVICE);
        Sensor pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        if (pressureSensor == null) {
            callback.error(new Exception(PedometerPlugin.ERROR_PEDOMETER_UNAVAILABLE));
            return;
        }

        long currentTimeMillis = System.currentTimeMillis();
        long elapsedRealtime = SystemClock.elapsedRealtime();
        long start = currentTimeMillis - elapsedRealtime;

        sensorEventListener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                Measurement measurement = new Measurement(event, start);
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
}
