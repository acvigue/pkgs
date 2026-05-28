package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.events;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.Result;

public class StartEvent implements Result {

    @NonNull
    private final String utteranceId;

    public StartEvent(@NonNull String utteranceId) {
        this.utteranceId = utteranceId;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("utteranceId", utteranceId);
        return result;
    }
}
