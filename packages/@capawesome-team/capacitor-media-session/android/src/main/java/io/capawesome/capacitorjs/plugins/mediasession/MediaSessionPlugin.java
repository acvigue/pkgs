package io.capawesome.capacitorjs.plugins.mediasession;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.Logger;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import io.capawesome.capacitorjs.plugins.mediasession.classes.ActionResult;
import io.capawesome.capacitorjs.plugins.mediasession.classes.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.mediasession.classes.options.RegisterActionHandlerOptions;
import io.capawesome.capacitorjs.plugins.mediasession.classes.options.SetMetadataOptions;
import io.capawesome.capacitorjs.plugins.mediasession.classes.options.SetPlaybackStateOptions;
import io.capawesome.capacitorjs.plugins.mediasession.classes.options.SetPositionStateOptions;
import io.capawesome.capacitorjs.plugins.mediasession.classes.options.SetSeekOffsetOptions;

@CapacitorPlugin(name = "MediaSession")
public class MediaSessionPlugin extends Plugin {

    public static final String ERROR_ACTION_MISSING = "action must be provided.";
    public static final String ERROR_ACTION_NOT_SUPPORTED = "Action not supported.";
    public static final String ERROR_ALBUM_MISSING = "album must be provided.";
    public static final String ERROR_ARTIST_MISSING = "artist must be provided.";
    public static final String ERROR_PLAYBACK_STATE_MISSING = "playbackState must be provided.";
    public static final String ERROR_PLUGIN_NOT_INITIALIZED = "Plugin not properly initialized.";
    public static final String ERROR_TITLE_MISSING = "title must be provided.";
    public static final String ERROR_UNKNOWN_ERROR = "An unknown error has occurred.";

    public static final String EVENT_ACTION = "action";

    public static final String TAG = "MediaSessionPlugin";

    @Nullable
    private MediaSessionConfig config;

    private MediaSession implementation;

    @Override
    public void load() {
        try {
            config = getMediaSessionConfig();
            implementation = new MediaSession(config, this);
        } catch (Exception exception) {
            String message = exception.getMessage();
            if (message == null) {
                message = ERROR_UNKNOWN_ERROR;
            }
            Logger.error(TAG, message, exception);
        }
    }

    @PluginMethod
    public void registerActionHandler(PluginCall call) {
        if (implementation == null) {
            rejectCall(call, new Exception(ERROR_PLUGIN_NOT_INITIALIZED));
            return;
        }
        try {
            RegisterActionHandlerOptions options = new RegisterActionHandlerOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.registerActionHandler(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void setCameraActive(PluginCall call) {
        rejectCallAsUnimplemented(call);
    }

    @PluginMethod
    public void setMetadata(PluginCall call) {
        if (implementation == null) {
            rejectCall(call, new Exception(ERROR_PLUGIN_NOT_INITIALIZED));
            return;
        }
        try {
            SetMetadataOptions options = new SetMetadataOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.setMetadataOptions(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void setMicrophoneActive(PluginCall call) {
        rejectCallAsUnimplemented(call);
    }

    @PluginMethod
    public void setPlaybackState(PluginCall call) {
        if (implementation == null) {
            rejectCall(call, new Exception(ERROR_PLUGIN_NOT_INITIALIZED));
            return;
        }
        try {
            SetPlaybackStateOptions options = new SetPlaybackStateOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.setPlaybackState(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void setPositionState(PluginCall call) {
        if (implementation == null) {
            rejectCall(call, new Exception(ERROR_PLUGIN_NOT_INITIALIZED));
            return;
        }
        try {
            SetPositionStateOptions options = new SetPositionStateOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.setPositionState(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void setSeekOffset(PluginCall call) {
        if (implementation == null) {
            rejectCall(call, new Exception(ERROR_PLUGIN_NOT_INITIALIZED));
            return;
        }
        try {
            SetSeekOffsetOptions options = new SetSeekOffsetOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.setSeekOffset(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void unregisterActionHandler(PluginCall call) {
        if (implementation == null) {
            rejectCall(call, new Exception(ERROR_PLUGIN_NOT_INITIALIZED));
            return;
        }
        try {
            RegisterActionHandlerOptions options = new RegisterActionHandlerOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.unregisterActionHandler(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @Override
    protected void handleOnDestroy() {
        implementation.destroy();
        super.handleOnDestroy();
    }

    public void notifyMeasurementEventListeners(@NonNull ActionResult data) {
        notifyListeners(MediaSessionPlugin.EVENT_ACTION, data.toJSObject());
    }

    private void rejectCall(@NonNull PluginCall call, @NonNull Exception exception) {
        String message = exception.getMessage();
        if (message == null) {
            message = ERROR_UNKNOWN_ERROR;
        }
        Logger.error(TAG, message, exception);
        call.reject(message);
    }

    private void rejectCallAsUnimplemented(@NonNull PluginCall call) {
        call.reject("Not implemented on Android.");
    }

    private void resolveCall(@NonNull PluginCall call) {
        call.resolve();
    }

    private MediaSessionConfig getMediaSessionConfig() {
        MediaSessionConfig config = new MediaSessionConfig();

        String smallIcon = getConfig().getString("smallIcon", config.getSmallIcon());
        config.setSmallIcon(smallIcon);

        return config;
    }
}
