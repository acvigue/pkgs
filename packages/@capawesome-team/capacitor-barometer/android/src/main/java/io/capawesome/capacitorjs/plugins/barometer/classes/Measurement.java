package io.capawesome.capacitorjs.plugins.barometer.classes;

import android.hardware.SensorEvent;
import android.os.SystemClock;
import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.barometer.classes.interfaces.Result;

public class Measurement implements Result {

    final double pressure;
    final double timestamp;

    public Measurement(@NonNull SensorEvent sensorEvent) {
        this.pressure = sensorEvent.values[0];
        this.timestamp = this.convertTimestampToEpochMillis(sensorEvent.timestamp);
    }

    @Override
    public JSObject toJSObject() {
        JSObject obj = new JSObject();
        obj.put("pressure", pressure);
        obj.put("timestamp", timestamp);
        return obj;
    }

    private long convertTimestampToEpochMillis(long timestampNs) {
        long elapsedRealtimeNs = SystemClock.elapsedRealtimeNanos();
        long currentTimeMillis = System.currentTimeMillis();

        long deltaNs = timestampNs - elapsedRealtimeNs;

        return currentTimeMillis + (deltaNs / 1_000_000);
    }
}
