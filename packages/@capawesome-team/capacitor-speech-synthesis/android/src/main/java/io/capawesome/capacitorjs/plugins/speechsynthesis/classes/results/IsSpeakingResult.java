package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.Result;

public class IsSpeakingResult implements Result {

    private boolean isSpeaking;

    public IsSpeakingResult(boolean isSpeaking) {
        this.isSpeaking = isSpeaking;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("isSpeaking", this.isSpeaking);
        return result;
    }
}
