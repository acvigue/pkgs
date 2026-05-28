package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results;

import android.speech.tts.Voice;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.Result;
import java.util.Locale;
import java.util.Set;

public class GetVoicesResult implements Result {

    @NonNull
    private final Set<Voice> voices;

    public GetVoicesResult(@Nullable Set<Voice> voices) {
        if (voices == null) {
            this.voices = Set.of();
        } else {
            this.voices = voices;
        }
    }

    @Override
    public JSObject toJSObject() {
        JSArray voicesResult = new JSArray();
        for (Voice voice : voices) {
            Locale locale = voice.getLocale();
            JSObject voiceResult = new JSObject();
            voiceResult.put("id", voice.getName());
            voiceResult.put("language", locale.toLanguageTag());
            voiceResult.put("isNetworkConnectionRequired", voice.isNetworkConnectionRequired());
            voiceResult.put("name", locale.getDisplayLanguage() + " " + locale.getDisplayCountry());
            voicesResult.put(voiceResult);
        }

        JSObject result = new JSObject();
        result.put("voices", voicesResult);
        return result;
    }
}
