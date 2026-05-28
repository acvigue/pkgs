package io.capawesome.capacitorjs.plugins.audioplayer;

import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.Logger;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.options.PlayOptions;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.options.SeekToOptions;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.options.SetRateOptions;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.options.SetVolumeOptions;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.options.StopOptions;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.results.GetCurrentPositionResult;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.results.GetDurationResult;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.results.IsPlayingResult;
import io.capawesome.capacitorjs.plugins.audioplayer.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.audioplayer.interfaces.NonEmptyResultCallback;
import io.capawesome.capacitorjs.plugins.audioplayer.interfaces.Result;

@CapacitorPlugin(name = "AudioPlayer")
public class AudioPlayerPlugin extends Plugin {

    public static final String ERROR_AUDIO_FOCUS_FAILED = "Failed to gain audio focus.";
    public static final String ERROR_POSITION_MISSING = "position must be provided.";
    public static final String ERROR_RATE_MISSING = "rate must be provided.";
    public static final String ERROR_SRC_OR_URI_MISSING = "src or uri must be provided.";
    public static final String ERROR_VOLUME_MISSING = "volume must be provided.";
    public static final String ERROR_UNKNOWN_ERROR = "An unknown error has occurred.";
    public static final String EVENT_STOP = "stop";

    public static final String TAG = "AudioPlayerPlugin";

    private AudioPlayer implementation;

    @Override
    public void load() {
        this.implementation = new AudioPlayer(this);
    }

    @Override
    protected void handleOnDestroy() {
        if (implementation != null) {
            implementation.handleOnDestroy();
        }
        super.handleOnDestroy();
    }

    @PluginMethod
    public void getCurrentPosition(PluginCall call) {
        try {
            NonEmptyResultCallback<GetCurrentPositionResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull GetCurrentPositionResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.getCurrentPosition(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void getDuration(PluginCall call) {
        try {
            NonEmptyResultCallback<GetDurationResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull GetDurationResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.getDuration(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isPlaying(PluginCall call) {
        try {
            NonEmptyResultCallback<IsPlayingResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull IsPlayingResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.isPlaying(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void pause(PluginCall call) {
        try {
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call, null);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };
            implementation.pause(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void play(PluginCall call) {
        try {
            PlayOptions options = new PlayOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call, null);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.play(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void resume(PluginCall call) {
        try {
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call, null);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };
            implementation.resume(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void seekTo(PluginCall call) {
        try {
            SeekToOptions options = new SeekToOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call, null);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.seekTo(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void setRate(PluginCall call) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            rejectCallAsUnavailable(call);
            return;
        }
        try {
            SetRateOptions options = new SetRateOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call, null);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.setRate(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void setVolume(PluginCall call) {
        try {
            SetVolumeOptions options = new SetVolumeOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call, null);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.setVolume(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void stop(PluginCall call) {
        try {
            StopOptions options = new StopOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call, null);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };

            implementation.stop(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    public void notifyStopListeners() {
        notifyListeners(EVENT_STOP, null);
    }

    private void rejectCall(@NonNull PluginCall call, @NonNull Exception exception) {
        String message = exception.getMessage();
        if (message == null) {
            message = ERROR_UNKNOWN_ERROR;
        }
        Logger.error(TAG, message, exception);
        call.reject(message);
    }

    private void resolveCall(@NonNull PluginCall call) {
        call.resolve();
    }

    private void rejectCallAsUnavailable(@NonNull PluginCall call) {
        call.unavailable("This method is not available on this device.");
    }

    private void resolveCall(@NonNull PluginCall call, @Nullable Result result) {
        if (result == null) {
            call.resolve();
        } else {
            call.resolve(result.toJSObject());
        }
    }
}
