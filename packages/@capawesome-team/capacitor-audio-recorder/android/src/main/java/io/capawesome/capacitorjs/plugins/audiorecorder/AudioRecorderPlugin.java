package io.capawesome.capacitorjs.plugins.audiorecorder;

import android.Manifest;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.Logger;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;
import io.capawesome.capacitorjs.plugins.audiorecorder.classes.events.RecordingErrorEvent;
import io.capawesome.capacitorjs.plugins.audiorecorder.classes.events.RecordingStoppedEvent;
import io.capawesome.capacitorjs.plugins.audiorecorder.classes.options.StartRecordingOptions;
import io.capawesome.capacitorjs.plugins.audiorecorder.classes.results.GetRecordingStatusResult;
import io.capawesome.capacitorjs.plugins.audiorecorder.classes.results.StopRecordingResult;
import io.capawesome.capacitorjs.plugins.audiorecorder.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.audiorecorder.interfaces.NonEmptyResultCallback;
import io.capawesome.capacitorjs.plugins.audiorecorder.interfaces.Result;
import java.util.ArrayList;
import java.util.List;

@CapacitorPlugin(
    name = "AudioRecorder",
    permissions = { @Permission(strings = { Manifest.permission.RECORD_AUDIO }, alias = AudioRecorderPlugin.PERMISSION_RECORD_AUDIO) }
)
public class AudioRecorderPlugin extends Plugin {

    public static final String ERROR_RECORD_AUDIO_PERMISSION_DENIED = "recordAudio permission denied.";
    public static final String ERROR_RECORDING_NOT_STARTED = "Recording not started.";
    public static final String ERROR_UNKNOWN_ERROR = "An unknown error has occurred.";
    public static final String PERMISSION_RECORD_AUDIO = "recordAudio";

    private static final String CALLBACK_PERMISSIONS = "handlePermissionsCallback";
    private static final String CALLBACK_RECORD_AUDIO_PERMISSION = "handleRecordAudioPermissionCallback";
    private static final String EVENT_RECORDING_ERROR = "recordingError";
    private static final String EVENT_RECORDING_PAUSED = "recordingPaused";
    private static final String EVENT_RECORDING_STOPPED = "recordingStopped";
    private static final String TAG = "AudioRecorder";

    @Nullable
    private AudioRecorder implementation;

    public void load() {
        try {
            implementation = new AudioRecorder(this);
        } catch (Exception exception) {
            Logger.error(TAG, exception.getMessage(), exception);
        }
    }

    @Override
    protected void handleOnDestroy() {
        if (implementation != null) {
            implementation.handleOnDestroy();
        }
        super.handleOnDestroy();
    }

    @PluginMethod
    public void cancelRecording(PluginCall call) {
        // Check the permission state
        if (getPermissionState(PERMISSION_RECORD_AUDIO) != PermissionState.GRANTED) {
            requestPermissionForAlias(PERMISSION_RECORD_AUDIO, call, CALLBACK_RECORD_AUDIO_PERMISSION);
            return;
        }
        try {
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void success() {
                    resolveCall(call);
                }
            };
            assert implementation != null;
            implementation.cancelRecording(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void getRecordingStatus(PluginCall call) {
        // Check the permission state
        if (getPermissionState(PERMISSION_RECORD_AUDIO) != PermissionState.GRANTED) {
            requestPermissionForAlias(PERMISSION_RECORD_AUDIO, call, CALLBACK_RECORD_AUDIO_PERMISSION);
            return;
        }
        try {
            NonEmptyResultCallback<GetRecordingStatusResult> callback = new NonEmptyResultCallback<GetRecordingStatusResult>() {
                @Override
                public void success(@NonNull GetRecordingStatusResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }
            };
            assert implementation != null;
            implementation.getRecordingStatus(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void pauseRecording(PluginCall call) {
        // Check if the method is available
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            rejectCallAsUnavailable(call);
            return;
        }
        // Check the permission state
        if (getPermissionState(PERMISSION_RECORD_AUDIO) != PermissionState.GRANTED) {
            requestPermissionForAlias(PERMISSION_RECORD_AUDIO, call, CALLBACK_RECORD_AUDIO_PERMISSION);
            return;
        }
        try {
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void success() {
                    resolveCall(call);
                }
            };
            assert implementation != null;
            implementation.pauseRecording(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void resumeRecording(PluginCall call) {
        // Check if the method is available
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            rejectCallAsUnavailable(call);
            return;
        }
        // Check the permission state
        if (getPermissionState(PERMISSION_RECORD_AUDIO) != PermissionState.GRANTED) {
            requestPermissionForAlias(PERMISSION_RECORD_AUDIO, call, CALLBACK_RECORD_AUDIO_PERMISSION);
            return;
        }
        try {
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void success() {
                    resolveCall(call);
                }
            };
            assert implementation != null;
            implementation.resumeRecording(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void startRecording(PluginCall call) {
        // Check the permission state
        if (getPermissionState(PERMISSION_RECORD_AUDIO) != PermissionState.GRANTED) {
            requestPermissionForAlias(PERMISSION_RECORD_AUDIO, call, CALLBACK_RECORD_AUDIO_PERMISSION);
            return;
        }
        try {
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void success() {
                    resolveCall(call);
                }
            };
            StartRecordingOptions options = new StartRecordingOptions(call);
            assert implementation != null;
            implementation.startRecording(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void stopRecording(PluginCall call) {
        // Check the permission state
        if (getPermissionState(PERMISSION_RECORD_AUDIO) != PermissionState.GRANTED) {
            requestPermissionForAlias(PERMISSION_RECORD_AUDIO, call, CALLBACK_RECORD_AUDIO_PERMISSION);
            return;
        }
        try {
            NonEmptyResultCallback<StopRecordingResult> callback = new NonEmptyResultCallback<StopRecordingResult>() {
                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void success(@NonNull StopRecordingResult result) {
                    resolveCall(call, result);
                }
            };
            assert implementation != null;
            implementation.stopRecording(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @Override
    @PluginMethod
    public void checkPermissions(PluginCall call) {
        super.checkPermissions(call);
    }

    @Override
    @PluginMethod
    public void requestPermissions(PluginCall call) {
        List<String> permissionsList = new ArrayList<>();
        permissionsList.add(PERMISSION_RECORD_AUDIO);
        requestPermissionForAliases(permissionsList.toArray(new String[0]), call, CALLBACK_PERMISSIONS);
    }

    public void notifyRecordingErrorListeners(@NonNull RecordingErrorEvent event) {
        notifyListeners(EVENT_RECORDING_ERROR, event.toJSObject());
    }

    public void notifyRecordingPausedListeners() {
        notifyListeners(EVENT_RECORDING_PAUSED, null);
    }

    public void notifyRecordingStoppedListeners(@NonNull RecordingStoppedEvent event) {
        notifyListeners(EVENT_RECORDING_STOPPED, event.toJSObject());
    }

    @PermissionCallback
    private void handlePermissionsCallback(PluginCall call) {
        this.checkPermissions(call);
    }

    @PermissionCallback
    private void handleRecordAudioPermissionCallback(PluginCall call) {
        if (getPermissionState(PERMISSION_RECORD_AUDIO) == PermissionState.GRANTED) {
            if (call.getMethodName().equals("cancelRecording")) {
                cancelRecording(call);
            } else if (call.getMethodName().equals("pauseRecording")) {
                pauseRecording(call);
            } else if (call.getMethodName().equals("resumeRecording")) {
                resumeRecording(call);
            } else if (call.getMethodName().equals("startRecording")) {
                startRecording(call);
            } else if (call.getMethodName().equals("stopRecording")) {
                stopRecording(call);
            }
        } else {
            rejectCall(call, new Exception(ERROR_RECORD_AUDIO_PERMISSION_DENIED));
        }
    }

    private void rejectCall(@NonNull PluginCall call, @NonNull Exception exception) {
        String message = exception.getMessage();
        if (message == null) {
            message = ERROR_UNKNOWN_ERROR;
        }
        Logger.error(TAG, message, exception);
        call.reject(message);
    }

    private void rejectCallAsUnavailable(@NonNull PluginCall call) {
        call.unavailable("Not available on this platform.");
    }

    private void resolveCall(@NonNull PluginCall call) {
        call.resolve();
    }

    private void resolveCall(@NonNull PluginCall call, @Nullable Result result) {
        if (result == null) {
            call.resolve();
        } else {
            call.resolve(result.toJSObject());
        }
    }
}
