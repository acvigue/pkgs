package io.capawesome.capacitorjs.plugins.mediasession;

import androidx.annotation.NonNull;

public class MediaSessionConfig {

    @NonNull
    private String smallIcon = "ic_media_play";

    @NonNull
    public String getSmallIcon() {
        return smallIcon;
    }

    public void setSmallIcon(@NonNull String smallIcon) {
        this.smallIcon = smallIcon;
    }
}
