package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.events;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.Result;

public class ErrorEvent implements Result {

    @NonNull
    private final String message;

    @NonNull
    private final String utteranceId;

    public ErrorEvent(@NonNull String message, @NonNull String utteranceId) {
        this.message = message;
        this.utteranceId = utteranceId;
    }

    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("message", message);
        result.put("utteranceId", utteranceId);
        return result;
    }
}
