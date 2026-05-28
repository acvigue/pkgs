package io.capawesome.capacitorjs.plugins.speechrecognition;

import android.Manifest;
import androidx.annotation.NonNull;
import com.getcapacitor.JSArray;
import com.getcapacitor.Logger;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;
import io.capawesome.capacitorjs.plugins.speechrecognition.classes.events.DownloadOnDeviceLanguageCallbackEvent;
import io.capawesome.capacitorjs.plugins.speechrecognition.classes.events.ErrorEvent;
import io.capawesome.capacitorjs.plugins.speechrecognition.classes.events.PartialResultEvent;
import io.capawesome.capacitorjs.plugins.speechrecognition.classes.events.ResultEvent;
import io.capawesome.capacitorjs.plugins.speechrecognition.classes.events.SoundLevelEvent;
import io.capawesome.capacitorjs.plugins.speechrecognition.classes.options.DownloadOnDeviceLanguageOptions;
import io.capawesome.capacitorjs.plugins.speechrecognition.classes.options.StartListeningOptions;
import io.capawesome.capacitorjs.plugins.speechrecognition.classes.results.GetLanguagesResult;
import io.capawesome.capacitorjs.plugins.speechrecognition.classes.results.GetOnDeviceLanguagesResult;
import io.capawesome.capacitorjs.plugins.speechrecognition.classes.results.IsAvailableResult;
import io.capawesome.capacitorjs.plugins.speechrecognition.classes.results.IsListeningResult;
import io.capawesome.capacitorjs.plugins.speechrecognition.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.speechrecognition.interfaces.NonEmptyEventCallback;
import io.capawesome.capacitorjs.plugins.speechrecognition.interfaces.NonEmptyResultCallback;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONException;

@CapacitorPlugin(
    name = "SpeechRecognition",
    permissions = {
        @Permission(strings = { Manifest.permission.RECORD_AUDIO }, alias = SpeechRecognitionPlugin.PERMISSION_AUDIO_RECORDING),
        @Permission(strings = { Manifest.permission.RECORD_AUDIO }, alias = SpeechRecognitionPlugin.PERMISSION_RECORD_AUDIO)
    }
)
public class SpeechRecognitionPlugin extends Plugin {

    public static final String CALLBACK_PERMISSIONS = "handlePermissionsCallback";
    public static final String CALLBACK_RECORD_AUDIO_PERMISSION = "handleRecordAudioPermissionCallback";
    public static final String ERROR_UNAVAILABLE = "This method is not available on this device.";
    public static final String ERROR_UNKNOWN_ERROR = "An unknown error has occurred.";
    public static final String ERROR_RECORD_AUDIO_PERMISSION_DENIED = "Permission to record audio was denied.";
    public static final String EVENT_ERROR = "error";
    public static final String EVENT_SOUND_LEVEL = "soundLevel";
    public static final String EVENT_PARTIAL_RESULT = "partialResult";
    public static final String EVENT_RESULT = "result";
    public static final String EVENT_SPEECH_END = "speechEnd";
    public static final String EVENT_SPEECH_START = "speechStart";
    public static final String EVENT_START = "start";
    public static final String EVENT_END = "end";
    public static final String PERMISSION_AUDIO_RECORDING = "audioRecording";
    public static final String PERMISSION_RECORD_AUDIO = "recordAudio";
    public static final String TAG = "SpeechRecognition";

    private SpeechRecognition implementation;

    @Override
    public void load() {
        try {
            implementation = new SpeechRecognition(this);
        } catch (Exception exception) {
            Logger.error(SpeechRecognitionPlugin.TAG, exception.getMessage(), exception);
        }
    }

    @PluginMethod
    public void getLanguages(PluginCall call) {
        try {
            NonEmptyResultCallback<GetLanguagesResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void success(@NonNull GetLanguagesResult result) {
                    call.resolve(result.toJSObject());
                }
            };
            implementation.getLanguages(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void getOnDeviceLanguages(PluginCall call) {
        try {
            NonEmptyResultCallback<GetOnDeviceLanguagesResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void success(@NonNull GetOnDeviceLanguagesResult result) {
                    call.resolve(result.toJSObject());
                }
            };
            implementation.getOnDeviceLanguages(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod(returnType = PluginMethod.RETURN_CALLBACK)
    public void downloadOnDeviceLanguage(PluginCall call) {
        try {
            call.setKeepAlive(true);

            DownloadOnDeviceLanguageOptions options = new DownloadOnDeviceLanguageOptions(call);
            NonEmptyEventCallback<DownloadOnDeviceLanguageCallbackEvent> callback = new NonEmptyEventCallback<>() {
                @Override
                public void success(@NonNull DownloadOnDeviceLanguageCallbackEvent result) {
                    call.resolve(result.toJSObject());
                }

                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void release() {
                    bridge.releaseCall(call);
                }
            };
            implementation.downloadOnDeviceLanguage(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isAvailable(PluginCall call) {
        try {
            NonEmptyResultCallback<IsAvailableResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void success(@NonNull IsAvailableResult result) {
                    call.resolve(result.toJSObject());
                }
            };
            implementation.isAvailable(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isListening(PluginCall call) {
        try {
            NonEmptyResultCallback<IsListeningResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void success(@NonNull IsListeningResult result) {
                    call.resolve(result.toJSObject());
                }
            };
            implementation.isListening(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void startListening(PluginCall call) {
        try {
            if (getPermissionState(PERMISSION_RECORD_AUDIO) != PermissionState.GRANTED) {
                requestPermissionForAlias(PERMISSION_RECORD_AUDIO, call, CALLBACK_RECORD_AUDIO_PERMISSION);
                return;
            }

            StartListeningOptions options = new StartListeningOptions(call);
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void success() {
                    call.resolve();
                }
            };
            implementation.startListening(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void stopListening(PluginCall call) {
        try {
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void error(Exception exception) {
                    rejectCall(call, exception);
                }

                @Override
                public void success() {
                    call.resolve();
                }
            };
            implementation.stopListening(callback);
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

        JSArray permissions = call.getArray("permissions");
        if (permissions != null) {
            try {
                permissionsList = permissions.toList();
            } catch (JSONException e) {}
        }

        requestPermissionForAliases(permissionsList.toArray(new String[0]), call, CALLBACK_PERMISSIONS);
    }

    public void notifySoundLevelListeners(@NonNull SoundLevelEvent event) {
        notifyListeners(EVENT_SOUND_LEVEL, event.toJSObject());
    }

    public void notifyEndListeners() {
        notifyListeners(EVENT_END, null);
    }

    public void notifyErrorListeners(@NonNull ErrorEvent event) {
        notifyListeners(EVENT_ERROR, event.toJSObject());
    }

    public void notifyPartialResultListeners(@NonNull PartialResultEvent event) {
        notifyListeners(EVENT_PARTIAL_RESULT, event.toJSObject());
    }

    public void notifyResultListeners(@NonNull ResultEvent event) {
        notifyListeners(EVENT_RESULT, event.toJSObject());
    }

    public void notifyStartListeners() {
        notifyListeners(EVENT_START, null);
    }

    public void notifySpeechStartListeners() {
        notifyListeners(EVENT_SPEECH_START, null);
    }

    public void notifySpeechEndListeners() {
        notifyListeners(EVENT_SPEECH_END, null);
    }

    @PermissionCallback
    private void handlePermissionsCallback(PluginCall call) {
        this.checkPermissions(call);
    }

    @PermissionCallback
    private void handleRecordAudioPermissionCallback(PluginCall call) {
        if (getPermissionState(PERMISSION_RECORD_AUDIO) == PermissionState.GRANTED) {
            if (call.getMethodName().equals("startListening")) {
                startListening(call);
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
}
