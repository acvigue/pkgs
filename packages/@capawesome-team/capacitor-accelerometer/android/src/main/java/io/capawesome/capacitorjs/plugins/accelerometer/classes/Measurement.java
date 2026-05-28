package io.capawesome.capacitorjs.plugins.accelerometer.classes;

import android.hardware.SensorEvent;
import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.accelerometer.classes.interfaces.Result;

public class Measurement implements Result {

    final double x;
    final double y;
    final double z;

    public Measurement(@NonNull SensorEvent sensorEvent) {
        this.x = Math.round((sensorEvent.values[0] / 9.81) * 100.0) / 100.0;
        this.y = Math.round((sensorEvent.values[1] / 9.81) * 100.0) / 100.0;
        this.z = Math.round((sensorEvent.values[2] / 9.81) * 100.0) / 100.0;
    }

    @Override
    public JSObject toJSObject() {
        JSObject obj = new JSObject();
        obj.put("x", x);
        obj.put("y", y);
        obj.put("z", z);
        return obj;
    }
}
