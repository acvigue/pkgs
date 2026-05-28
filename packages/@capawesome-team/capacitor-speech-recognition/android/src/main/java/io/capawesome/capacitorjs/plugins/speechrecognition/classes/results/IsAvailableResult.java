package io.capawesome.capacitorjs.plugins.speechrecognition.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechrecognition.interfaces.Result;

public class IsAvailableResult implements Result {

    private boolean isAvailable;

    public IsAvailableResult(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("isAvailable", this.isAvailable);
        return result;
    }
}
