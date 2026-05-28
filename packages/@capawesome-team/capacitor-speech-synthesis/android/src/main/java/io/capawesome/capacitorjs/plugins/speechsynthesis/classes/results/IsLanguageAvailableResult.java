package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.Result;

public class IsLanguageAvailableResult implements Result {

    private boolean isAvailable;

    public IsLanguageAvailableResult(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("isAvailable", this.isAvailable);
        return result;
    }
}
