package io.capawesome.capacitorjs.plugins.audioplayer.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.audioplayer.interfaces.Result;

public class GetDurationResult implements Result {

    private final int duration;

    public GetDurationResult(int duration) {
        this.duration = duration;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("duration", duration);
        return result;
    }
}
