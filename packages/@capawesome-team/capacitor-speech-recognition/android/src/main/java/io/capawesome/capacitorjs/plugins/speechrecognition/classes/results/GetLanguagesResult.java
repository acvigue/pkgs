package io.capawesome.capacitorjs.plugins.speechrecognition.classes.results;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechrecognition.interfaces.Result;
import java.util.List;

public class GetLanguagesResult implements Result {

    private List<String> supportedLanguages;

    public GetLanguagesResult(List<String> supportedLanguages) {
        this.supportedLanguages = supportedLanguages;
    }

    public JSObject toJSObject() {
        JSArray supportedLanguagesResult = new JSArray();
        for (String language : this.supportedLanguages) {
            supportedLanguagesResult.put(language);
        }

        JSObject result = new JSObject();
        result.put("supportedLanguages", supportedLanguagesResult);
        return result;
    }
}
