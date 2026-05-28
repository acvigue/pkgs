package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.Result;
import java.util.Locale;
import java.util.Set;

public class GetLanguagesResult implements Result {

    @NonNull
    private final Set<Locale> languages;

    public GetLanguagesResult(@Nullable Set<Locale> languages) {
        if (languages == null) {
            this.languages = Set.of();
        } else {
            this.languages = languages;
        }
    }

    @Override
    public JSObject toJSObject() {
        JSArray languagesResult = new JSArray();
        for (Locale language : languages) {
            languagesResult.put(language.toLanguageTag());
        }

        JSObject result = new JSObject();
        result.put("languages", languagesResult);
        return result;
    }
}
