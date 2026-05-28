package io.capawesome.capacitorjs.plugins.speechrecognition.classes.events;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechrecognition.interfaces.Result;

public class ResultEvent implements Result {

    @NonNull
    private final String result;

    public ResultEvent(String result) {
        this.result = result;
    }

    public JSObject toJSObject() {
        JSObject res = new JSObject();
        res.put("result", result);
        return res;
    }
}
