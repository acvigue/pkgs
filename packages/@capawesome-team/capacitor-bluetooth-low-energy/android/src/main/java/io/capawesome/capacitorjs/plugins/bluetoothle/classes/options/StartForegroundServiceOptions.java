package io.capawesome.capacitorjs.plugins.bluetoothle.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;

public class StartForegroundServiceOptions {

    @NonNull
    private final String body;

    @NonNull
    private final Integer id;

    @Nullable
    private final String smallIcon;

    @NonNull
    private final String title;

    public StartForegroundServiceOptions(@NonNull PluginCall call) {
        this.body = getBodyFromCall(call);
        this.id = getIdFromCall(call);
        this.smallIcon = getSmallIconFromCall(call);
        this.title = getTitleFromCall(call);
    }

    @NonNull
    public String getBody() {
        return body;
    }

    @NonNull
    public Integer getId() {
        return id;
    }

    @Nullable
    public String getSmallIcon() {
        return smallIcon;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    @NonNull
    private static String getBodyFromCall(@NonNull PluginCall call) {
        String body = call.getString("body");
        if (body == null) {
            return "App is running in the background to keep Bluetooth connections alive.";
        }
        return body;
    }

    @NonNull
    private static Integer getIdFromCall(@NonNull PluginCall call) {
        Integer id = call.getInt("id");
        if (id == null) {
            return 105;
        }
        return id;
    }

    @Nullable
    private static String getSmallIconFromCall(@NonNull PluginCall call) {
        return call.getString("smallIcon");
    }

    @NonNull
    private static String getTitleFromCall(@NonNull PluginCall call) {
        String title = call.getString("title");
        if (title == null) {
            return "Bluetooth Low Energy";
        }
        return title;
    }
}
