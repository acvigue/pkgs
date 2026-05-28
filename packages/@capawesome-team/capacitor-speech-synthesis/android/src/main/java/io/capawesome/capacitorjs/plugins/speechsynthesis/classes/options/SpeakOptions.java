package io.capawesome.capacitorjs.plugins.speechsynthesis.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.speechsynthesis.SpeechSynthesisPlugin;
import io.capawesome.capacitorjs.plugins.speechsynthesis.enums.QueueStrategy;
import java.util.Locale;
import java.util.Objects;

public class SpeakOptions {

    @NonNull
    private final String callbackId;

    @Nullable
    private final Locale language;

    private final float pitch;

    @NonNull
    private final QueueStrategy queueStrategy;

    private final float rate;

    @NonNull
    private final String text;

    @Nullable
    private final String voiceId;

    private final float volume;

    public SpeakOptions(@NonNull PluginCall call) throws Exception {
        this.callbackId = call.getCallbackId();
        this.language = getLanguage(call);
        this.pitch = Objects.requireNonNull(call.getFloat("pitch", 1.0f));
        this.queueStrategy = getQueueStrategy(call);
        this.rate = Objects.requireNonNull(call.getFloat("rate", 1.0f));
        this.text = getText(call);
        this.voiceId = call.getString("voiceId");
        this.volume = Objects.requireNonNull(call.getFloat("volume", 1.0f));
    }

    @NonNull
    public String getCallbackId() {
        return this.callbackId;
    }

    @NonNull
    public Locale getLanguage() {
        return this.language;
    }

    public float getPitch() {
        return this.pitch;
    }

    @NonNull
    public QueueStrategy getQueueStrategy() {
        return this.queueStrategy;
    }

    public float getRate() {
        return this.rate;
    }

    @NonNull
    public String getText() {
        return this.text;
    }

    @Nullable
    public String getVoiceId() {
        return this.voiceId;
    }

    public float getVolume() {
        return this.volume;
    }

    @NonNull
    private Locale getLanguage(@NonNull PluginCall call) {
        String language = call.getString("language", null);
        if (language == null) {
            return Locale.getDefault();
        }
        return Locale.forLanguageTag(language);
    }

    private QueueStrategy getQueueStrategy(@NonNull PluginCall call) {
        float value = Objects.requireNonNull(call.getInt("queueStrategy", 0));
        if (value == 0) {
            return QueueStrategy.ADD;
        } else {
            return QueueStrategy.FLUSH;
        }
    }

    @NonNull
    private String getText(@NonNull PluginCall call) throws Exception {
        String text = call.getString("text");
        if (text == null) {
            throw new Exception(SpeechSynthesisPlugin.ERROR_TEXT_MISSING);
        }
        return text;
    }
}
