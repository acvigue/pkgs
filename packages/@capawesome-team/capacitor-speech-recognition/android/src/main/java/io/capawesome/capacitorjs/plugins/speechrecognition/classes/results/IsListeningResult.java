package io.capawesome.capacitorjs.plugins.speechrecognition.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechrecognition.interfaces.Result;

public class IsListeningResult implements Result {

    private boolean isListening;

    public IsListeningResult(boolean isListening) {
        this.isListening = isListening;
    }

    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("isListening", this.isListening);
        return result;
    }
}
