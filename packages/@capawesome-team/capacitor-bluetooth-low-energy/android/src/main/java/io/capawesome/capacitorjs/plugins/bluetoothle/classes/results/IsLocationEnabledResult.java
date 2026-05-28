package io.capawesome.capacitorjs.plugins.bluetoothle.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.bluetoothle.interfaces.Result;

public class IsLocationEnabledResult implements Result {

    private boolean isEnabled;

    public IsLocationEnabledResult(boolean isEnabled) {
        this.isEnabled = isEnabled;
    }

    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("enabled", isEnabled);
        return result;
    }
}
