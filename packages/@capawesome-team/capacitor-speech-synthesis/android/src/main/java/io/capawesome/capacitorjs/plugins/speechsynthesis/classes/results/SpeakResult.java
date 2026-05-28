package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.Result;

public class SpeakResult implements Result {

    private final String utteranceId;

    public SpeakResult(String utteranceId) {
        this.utteranceId = utteranceId;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("utteranceId", utteranceId);
        return result;
    }
}
