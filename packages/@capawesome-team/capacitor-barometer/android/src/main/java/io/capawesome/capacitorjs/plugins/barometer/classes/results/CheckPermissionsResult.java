package io.capawesome.capacitorjs.plugins.barometer.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.barometer.classes.interfaces.Result;

public class CheckPermissionsResult implements Result {

    @NonNull
    private final String barometerStatus;

    public CheckPermissionsResult(@NonNull String barometerStatus) {
        this.barometerStatus = barometerStatus;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("barometer", barometerStatus);
        return result;
    }
}
