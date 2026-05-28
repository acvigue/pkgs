package io.capawesome.capacitorjs.plugins.audiorecorder.classes.events;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.audiorecorder.interfaces.Result;

public class RecordingErrorEvent implements Result {

    @NonNull
    private String message;

    public RecordingErrorEvent(String message) {
        this.message = message;
    }

    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("message", message);
        return result;
    }
}
