package io.capawesome.capacitorjs.plugins.speechrecognition.classes.options;

import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSArray;
import com.getcapacitor.PluginCall;
import java.util.List;
import java.util.Objects;
import org.json.JSONException;

public class StartListeningOptions {

    @Nullable
    private List<String> contextualStrings;

    private final boolean enableFormatting;

    @Nullable
    private String language;

    private final boolean requireOnDeviceRecognition;

    @NonNull
    private Integer silenceThreshold;

    public StartListeningOptions(@NonNull PluginCall call) {
        this.contextualStrings = getContextualStringsFromCall(call);
        this.enableFormatting = getEnableFormattingFromCall(call);
        this.language = call.getString("language", null);
        this.requireOnDeviceRecognition = getRequireOnDeviceRecognitionFromCall(call);
        this.silenceThreshold = Objects.requireNonNull(call.getInt("silenceThreshold", 2000));
    }

    @Nullable
    public List<String> getContextualStrings() {
        return contextualStrings;
    }

    public boolean getEnableFormatting() {
        return enableFormatting;
    }

    @Nullable
    public String getLanguage() {
        return language;
    }

    public boolean getRequireOnDeviceRecognition() {
        return requireOnDeviceRecognition;
    }

    @NonNull
    public Integer getSilenceThreshold() {
        return silenceThreshold;
    }

    @Nullable
    private List<String> getContextualStringsFromCall(@NonNull PluginCall call) {
        JSArray contextualStrings = call.getArray("contextualStrings");
        if (contextualStrings == null) {
            return null;
        } else {
            try {
                return contextualStrings.toList();
            } catch (JSONException e) {
                return null;
            }
        }
    }

    private static boolean getEnableFormattingFromCall(@NonNull PluginCall call) {
        Boolean enableFormatting = call.getBoolean("enableFormatting");
        return Objects.requireNonNullElse(enableFormatting, false);
    }

    private static boolean getRequireOnDeviceRecognitionFromCall(@NonNull PluginCall call) {
        Boolean requireOnDeviceRecognition = call.getBoolean("requireOnDeviceRecognition");
        return Objects.requireNonNullElse(requireOnDeviceRecognition, false);
    }
}
