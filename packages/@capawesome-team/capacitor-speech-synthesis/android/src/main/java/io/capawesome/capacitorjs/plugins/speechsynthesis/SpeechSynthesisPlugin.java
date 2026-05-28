package io.capawesome.capacitorjs.plugins.speechsynthesis;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.Logger;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.events.BoundaryEvent;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.events.EndEvent;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.events.ErrorEvent;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.events.StartEvent;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.options.IsLanguageAvailableOptions;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.options.IsVoiceAvailableOptions;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.options.SpeakOptions;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.options.SynthesizeToFileOptions;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results.GetLanguagesResult;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results.GetVoicesResult;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results.IsAvailableResult;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results.IsLanguageAvailableResult;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results.IsSpeakingResult;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results.IsVoiceAvailableResult;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results.SpeakResult;
import io.capawesome.capacitorjs.plugins.speechsynthesis.classes.results.SynthesizeToFileResult;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.NonEmptyResultCallback;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.Result;

@CapacitorPlugin(name = "SpeechSynthesis")
public class SpeechSynthesisPlugin extends Plugin {

    public static final String ERROR_SPEAK_FAILED = "Speak failed.";
    public static final String ERROR_SYNTHESIZE_TO_FILE_FAILED = "Synthesizing to file failed.";
    public static final String ERROR_INITIALIZATION_FAILED = "Initialization failed.";
    public static final String ERROR_LANGUAGE_MISSING = "language must be provided.";
    public static final String ERROR_NOT_INITIALIZED = "The plugin is not yet initialized. Call the initialize method first.";
    public static final String ERROR_TEXT_MISSING = "text must be provided.";
    public static final String ERROR_UNKNOWN_ERROR = "An unknown error has occurred.";
    public static final String ERROR_VOICE_ID_MISSING = "voiceId must be provided.";
    public static final String EVENT_BOUNDARY = "boundary";
    public static final String EVENT_END = "end";
    public static final String EVENT_ERROR = "error";
    public static final String EVENT_START = "start";
    public static final String TAG = "SpeechSynthesisPlugin";

    @Nullable
    private SpeechSynthesis implementation;

    @Override
    public void load() {
        try {
            implementation = new SpeechSynthesis(this);
        } catch (Exception exception) {
            Logger.error(SpeechSynthesisPlugin.TAG, exception.getMessage(), exception);
        }
    }

    @PluginMethod
    public void activateAudioSession(PluginCall call) {
        rejectCallAsUnimplemented(call);
    }

    @PluginMethod
    public void cancel(PluginCall call) {
        try {
            if (implementation != null && !implementation.isInitialized()) {
                handleSynthesizerInitialization(call);
                return;
            }

            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };
            assert implementation != null;
            implementation.cancel(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void deactivateAudioSession(PluginCall call) {
        rejectCallAsUnimplemented(call);
    }

    @PluginMethod
    public void getLanguages(PluginCall call) {
        try {
            if (implementation != null && !implementation.isInitialized()) {
                handleSynthesizerInitialization(call);
                return;
            }

            NonEmptyResultCallback<GetLanguagesResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull GetLanguagesResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };
            assert implementation != null;
            implementation.getLanguages(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void getVoices(PluginCall call) {
        try {
            if (implementation != null && !implementation.isInitialized()) {
                handleSynthesizerInitialization(call);
                return;
            }

            NonEmptyResultCallback<GetVoicesResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull GetVoicesResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };
            assert implementation != null;
            implementation.getVoices(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void initialize(PluginCall call) {
        try {
            EmptyCallback callback = new EmptyCallback() {
                @Override
                public void success() {
                    resolveCall(call);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };
            assert implementation != null;
            implementation.initialize(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isAvailable(PluginCall call) {
        try {
            NonEmptyResultCallback<IsAvailableResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull IsAvailableResult result) {
                    resolveCall(call);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };
            implementation.isAvailable(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isSpeaking(PluginCall call) {
        try {
            if (implementation != null && !implementation.isInitialized()) {
                handleSynthesizerInitialization(call);
                return;
            }

            NonEmptyResultCallback<IsSpeakingResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull IsSpeakingResult result) {
                    resolveCall(call);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };
            assert implementation != null;
            implementation.isSpeaking(callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isLanguageAvailable(PluginCall call) {
        try {
            if (implementation != null && !implementation.isInitialized()) {
                handleSynthesizerInitialization(call);
                return;
            }

            IsLanguageAvailableOptions options = new IsLanguageAvailableOptions(call);
            NonEmptyResultCallback<IsLanguageAvailableResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull IsLanguageAvailableResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };
            assert implementation != null;
            implementation.isLanguageAvailable(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void isVoiceAvailable(PluginCall call) {
        try {
            if (implementation != null && !implementation.isInitialized()) {
                handleSynthesizerInitialization(call);
                return;
            }

            IsVoiceAvailableOptions options = new IsVoiceAvailableOptions(call);
            NonEmptyResultCallback<IsVoiceAvailableResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull IsVoiceAvailableResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };
            assert implementation != null;
            implementation.isVoiceAvailable(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void pause(PluginCall call) {
        rejectCallAsUnimplemented(call);
    }

    @PluginMethod
    public void resume(PluginCall call) {
        rejectCallAsUnimplemented(call);
    }

    @PluginMethod
    public void speak(PluginCall call) {
        try {
            if (implementation != null && !implementation.isInitialized()) {
                handleSynthesizerInitialization(call);
                return;
            }

            SpeakOptions options = new SpeakOptions(call);
            NonEmptyResultCallback<SpeakResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull SpeakResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };
            assert implementation != null;
            implementation.speak(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    @PluginMethod
    public void synthesizeToFile(PluginCall call) {
        try {
            if (implementation != null && !implementation.isInitialized()) {
                handleSynthesizerInitialization(call);
                return;
            }

            SynthesizeToFileOptions options = new SynthesizeToFileOptions(call);
            NonEmptyResultCallback<SynthesizeToFileResult> callback = new NonEmptyResultCallback<>() {
                @Override
                public void success(@NonNull SynthesizeToFileResult result) {
                    resolveCall(call, result);
                }

                @Override
                public void error(@NonNull Exception exception) {
                    rejectCall(call, exception);
                }
            };
            assert implementation != null;
            implementation.synthesizeToFile(options, callback);
        } catch (Exception exception) {
            rejectCall(call, exception);
        }
    }

    public void notifyBoundaryListeners(@NonNull BoundaryEvent event) {
        notifyListeners(EVENT_BOUNDARY, event.toJSObject());
    }

    public void notifyEndListeners(@NonNull EndEvent event) {
        notifyListeners(EVENT_END, event.toJSObject());
    }

    public void notifyErrorListeners(@NonNull ErrorEvent event) {
        notifyListeners(EVENT_ERROR, event.toJSObject());
    }

    public void notifyStartListeners(@NonNull StartEvent event) {
        notifyListeners(EVENT_START, event.toJSObject());
    }

    private void handleSynthesizerInitialization(PluginCall call) {
        EmptyCallback callback = new EmptyCallback() {
            @Override
            public void success() {
                switch (call.getMethodName()) {
                    case "cancel" -> cancel(call);
                    case "getLanguages" -> getLanguages(call);
                    case "getVoices" -> getVoices(call);
                    case "isSpeaking" -> isSpeaking(call);
                    case "isLanguageAvailable" -> isLanguageAvailable(call);
                    case "isVoiceAvailable" -> isVoiceAvailable(call);
                    case "speak" -> speak(call);
                    case "synthesizeToFile" -> synthesizeToFile(call);
                    default -> rejectCall(call, new Exception(SpeechSynthesisPlugin.ERROR_INITIALIZATION_FAILED));
                }
            }

            @Override
            public void error(@NonNull Exception exception) {
                rejectCall(call, exception);
            }
        };
        assert implementation != null;
        implementation.initialize(callback);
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

    private void rejectCall(@NonNull PluginCall call, @NonNull Exception exception) {
        String message = exception.getMessage();
        if (message == null) {
            message = ERROR_UNKNOWN_ERROR;
        }
        Logger.error(TAG, message, exception);
        call.reject(message);
    }

    private void rejectCallAsUnimplemented(@NonNull PluginCall call) {
        call.unimplemented("This plugin method is not implemented on this platform.");
    }
}
