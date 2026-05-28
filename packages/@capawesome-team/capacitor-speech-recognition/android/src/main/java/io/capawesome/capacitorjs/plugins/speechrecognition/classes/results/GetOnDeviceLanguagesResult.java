package io.capawesome.capacitorjs.plugins.speechrecognition.classes.results;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechrecognition.interfaces.Result;
import java.util.List;

public class GetOnDeviceLanguagesResult implements Result {

    private List<String> installedLanguages;
    private List<String> pendingLanguages;
    private List<String> supportedLanguages;

    public GetOnDeviceLanguagesResult(List<String> installedLanguages, List<String> pendingLanguages, List<String> supportedLanguages) {
        this.installedLanguages = installedLanguages;
        this.pendingLanguages = pendingLanguages;
        this.supportedLanguages = supportedLanguages;
    }

    public JSObject toJSObject() {
        JSArray installedLanguagesResult = new JSArray();
        for (String language : this.installedLanguages) {
            installedLanguagesResult.put(language);
        }

        JSArray pendingLanguagesResult = new JSArray();
        for (String language : this.pendingLanguages) {
            pendingLanguagesResult.put(language);
        }

        JSArray supportedLanguagesResult = new JSArray();
        for (String language : this.supportedLanguages) {
            supportedLanguagesResult.put(language);
        }

        JSObject result = new JSObject();
        result.put("installedLanguages", installedLanguagesResult);
        result.put("pendingLanguages", pendingLanguagesResult);
        result.put("supportedLanguages", supportedLanguagesResult);
        return result;
    }
}
