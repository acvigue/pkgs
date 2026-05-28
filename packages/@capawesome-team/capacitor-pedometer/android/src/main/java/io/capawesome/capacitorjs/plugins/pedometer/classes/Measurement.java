package io.capawesome.capacitorjs.plugins.pedometer.classes;

import android.hardware.SensorEvent;
import android.os.SystemClock;
import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.pedometer.classes.interfaces.Result;

public class Measurement implements Result {

    final long numberOfSteps;
    final double end;
    final double start;

    public Measurement(@NonNull SensorEvent sensorEvent, long start) {
        this.numberOfSteps = (long) sensorEvent.values[0];
        this.end = this.convertTimestampToEpochMillis(sensorEvent.timestamp);
        this.start = this.convertTimestampToEpochMillis(start);
    }

    @Override
    public JSObject toJSObject() {
        JSObject obj = new JSObject();
        obj.put("end", end);
        obj.put("numberOfSteps", numberOfSteps);
        obj.put("start", start);
        return obj;
    }

    private long convertTimestampToEpochMillis(long timestampNs) {
        long elapsedRealtimeNs = SystemClock.elapsedRealtimeNanos();
        long currentTimeMillis = System.currentTimeMillis();

        long deltaNs = timestampNs - elapsedRealtimeNs;

        return currentTimeMillis + (deltaNs / 1_000_000);
    }
}
