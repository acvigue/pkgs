package io.capawesome.capacitorjs.plugins.audioplayer.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.audioplayer.interfaces.Result;

public class GetCurrentPositionResult implements Result {

    private final int position;

    public GetCurrentPositionResult(int position) {
        this.position = position;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("position", position);
        return result;
    }
}
