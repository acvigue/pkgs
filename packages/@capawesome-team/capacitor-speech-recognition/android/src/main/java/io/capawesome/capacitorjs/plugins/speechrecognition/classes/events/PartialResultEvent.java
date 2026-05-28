package io.capawesome.capacitorjs.plugins.speechrecognition.classes.events;

import androidx.annotation.NonNull;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechrecognition.interfaces.Result;
import java.util.List;

public class PartialResultEvent implements Result {

    @NonNull
    private final String result;

    public PartialResultEvent(String result) {
        this.result = result;
    }

    public JSObject toJSObject() {
        JSObject res = new JSObject();
        res.put("result", result);
        return res;
    }
}
