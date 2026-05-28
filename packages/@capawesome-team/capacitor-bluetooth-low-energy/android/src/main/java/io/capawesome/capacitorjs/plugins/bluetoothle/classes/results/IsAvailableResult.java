package io.capawesome.capacitorjs.plugins.bluetoothle.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.bluetoothle.interfaces.Result;

public class IsAvailableResult implements Result {

    private final boolean isAvailable;

    public IsAvailableResult(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("isAvailable", isAvailable);
        return result;
    }
}
