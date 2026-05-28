package io.capawesome.capacitorjs.plugins.pedometer.classes.results;

import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.pedometer.classes.interfaces.Result;

public class IsAvailableResult implements Result {

    private final boolean stepCounting;

    public IsAvailableResult(boolean stepCounting) {
        this.stepCounting = stepCounting;
    }

    @Override
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("cadence", false);
        result.put("distance", false);
        result.put("floorCounting", false);
        result.put("pace", false);
        result.put("stepCounting", stepCounting);
        return result;
    }
}
