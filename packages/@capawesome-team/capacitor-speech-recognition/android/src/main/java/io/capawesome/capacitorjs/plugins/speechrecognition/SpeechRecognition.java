package io.capawesome.capacitorjs.plugins.speechrecognition;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.speech.ModelDownloadListener;
import android.speech.RecognitionListener;
import android.speech.RecognitionSupport;
import android.speech.RecognitionSupportCallback;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import com.getcapacitor.Logger;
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
import java.util.concurrent.atomic.AtomicBoolean;

public class SpeechRecognition extends BroadcastReceiver {

    private final List<NonEmptyResultCallback<GetLanguagesResult>> getSupportedLanguagesCallbacks = new ArrayList<>();

    @NonNull
    private final SpeechRecognitionPlugin plugin;

    @NonNull
    private final List<EmptyCallback> startListeningCallbacks = new ArrayList<>();

    @NonNull
    private boolean isListening = false;

    // Fallback for the final result when stopListening is called manually before
    // onSegmentResults/onResults fires (e.g. on-device recognizer doesn't finalize segments on stop).
    @Nullable
    private String lastPartialResult;

    @NonNull
    private ArrayList<String> segmentResults = new ArrayList<>();

    @Nullable
    private List<String> supportedLanguagesList;

    @Nullable
    private SpeechRecognizer speechRecognizer;

    public SpeechRecognition(SpeechRecognitionPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Bundle extras = getResultExtras(true);

        if (extras.containsKey(RecognizerIntent.EXTRA_SUPPORTED_LANGUAGES)) {
            supportedLanguagesList = extras.getStringArrayList(RecognizerIntent.EXTRA_SUPPORTED_LANGUAGES);

            for (NonEmptyResultCallback<GetLanguagesResult> callback : getSupportedLanguagesCallbacks) {
                GetLanguagesResult result = new GetLanguagesResult(supportedLanguagesList);
                callback.success(result);
            }
        }
    }

    public void getLanguages(@NonNull NonEmptyResultCallback<GetLanguagesResult> callback) {
        if (supportedLanguagesList != null) {
            GetLanguagesResult result = new GetLanguagesResult(supportedLanguagesList);
            callback.success(result);
            return;
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_GET_LANGUAGE_DETAILS);
        intent.putExtra("android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES", new String[] { "en" });
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            intent.setPackage("com.google.android.googlequicksearchbox");
        }
        plugin.getBridge().getActivity().sendOrderedBroadcast(intent, null, this, null, Activity.RESULT_OK, null, null);
    }

    public void getOnDeviceLanguages(@NonNull NonEmptyResultCallback<GetOnDeviceLanguagesResult> callback) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            callback.error(new Exception(SpeechRecognitionPlugin.ERROR_UNAVAILABLE));
            return;
        }

        plugin
            .getBridge()
            .getWebView()
            .post(() -> {
                SpeechRecognizer tempRecognizer = null;
                try {
                    tempRecognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(plugin.getContext());
                    Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                    intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

                    SpeechRecognizer finalTempRecognizer = tempRecognizer;
                    AtomicBoolean isHandled = new AtomicBoolean(false);
                    tempRecognizer.checkRecognitionSupport(
                        intent,
                        ContextCompat.getMainExecutor(plugin.getContext()),
                        new RecognitionSupportCallback() {
                            @Override
                            public void onSupportResult(@NonNull RecognitionSupport recognitionSupport) {
                                if (isHandled.getAndSet(true)) {
                                    return;
                                }
                                List<String> installed = recognitionSupport.getInstalledOnDeviceLanguages();
                                List<String> pending = recognitionSupport.getPendingOnDeviceLanguages();
                                List<String> supported = recognitionSupport.getSupportedOnDeviceLanguages();
                                GetOnDeviceLanguagesResult result = new GetOnDeviceLanguagesResult(installed, pending, supported);
                                callback.success(result);
                                finalTempRecognizer.destroy();
                            }

                            @Override
                            public void onError(int error) {
                                if (error == SpeechRecognizer.ERROR_CANNOT_CHECK_SUPPORT) {
                                    // Some services fire onError(14) before onSupportResult with valid data.
                                    // Do not treat this as terminal — let onSupportResult handle it.
                                    return;
                                }
                                if (isHandled.getAndSet(true)) {
                                    return;
                                }
                                callback.error(new Exception("Failed to check recognition support. Error code: " + error));
                                finalTempRecognizer.destroy();
                            }
                        }
                    );
                } catch (Exception exception) {
                    if (tempRecognizer != null) {
                        tempRecognizer.destroy();
                    }
                    callback.error(exception);
                }
            });
    }

    public void downloadOnDeviceLanguage(
        @NonNull DownloadOnDeviceLanguageOptions options,
        @NonNull NonEmptyEventCallback<DownloadOnDeviceLanguageCallbackEvent> callback
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            callback.error(new Exception(SpeechRecognitionPlugin.ERROR_UNAVAILABLE));
            return;
        }

        String language = options.getLanguage();

        plugin
            .getBridge()
            .getWebView()
            .post(() -> {
                SpeechRecognizer tempRecognizer = null;
                try {
                    tempRecognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(plugin.getContext());
                    Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                    intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, language);

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        SpeechRecognizer finalTempRecognizer = tempRecognizer;
                        AtomicBoolean isHandled = new AtomicBoolean(false);
                        tempRecognizer.triggerModelDownload(
                            intent,
                            ContextCompat.getMainExecutor(plugin.getContext()),
                            new ModelDownloadListener() {
                                @Override
                                public void onSuccess() {
                                    if (isHandled.getAndSet(true)) {
                                        return;
                                    }
                                    DownloadOnDeviceLanguageCallbackEvent result = new DownloadOnDeviceLanguageCallbackEvent(1.0, true);
                                    callback.success(result);
                                    callback.release();
                                    finalTempRecognizer.destroy();
                                }

                                @Override
                                public void onScheduled() {
                                    Logger.debug("SpeechRecognition", "Model download scheduled.");
                                }

                                @Override
                                public void onProgress(int completedPercent) {
                                    DownloadOnDeviceLanguageCallbackEvent result = new DownloadOnDeviceLanguageCallbackEvent(
                                        completedPercent / 100.0,
                                        false
                                    );
                                    callback.success(result);
                                }

                                @Override
                                public void onError(int error) {
                                    if (isHandled.getAndSet(true)) {
                                        return;
                                    }
                                    callback.error(new Exception("Failed to download on-device language model. Error code: " + error));
                                    callback.release();
                                    finalTempRecognizer.destroy();
                                }
                            }
                        );
                    } else {
                        // SDK 33: use the fire-and-forget variant.
                        // Progress tracking is not available, so the callback is never invoked.
                        // Consumers should use getOnDeviceLanguages() to verify completion.
                        tempRecognizer.triggerModelDownload(intent);
                        tempRecognizer.destroy();
                        callback.release();
                    }
                } catch (Exception exception) {
                    if (tempRecognizer != null) {
                        tempRecognizer.destroy();
                    }
                    callback.error(exception);
                    callback.release();
                }
            });
    }

    public void isAvailable(@NonNull NonEmptyResultCallback<IsAvailableResult> callback) {
        boolean isAvailable = SpeechRecognizer.isRecognitionAvailable(plugin.getContext());
        IsAvailableResult result = new IsAvailableResult(isAvailable);
        callback.success(result);
    }

    public void isListening(@NonNull NonEmptyResultCallback<IsListeningResult> callback) {
        IsListeningResult result = new IsListeningResult(isListening);
        callback.success(result);
    }

    public void startListening(@NonNull StartListeningOptions options, @NonNull EmptyCallback callback) {
        String language = options.getLanguage();
        boolean enableFormatting = options.getEnableFormatting();
        int silenceThreshold = options.getSilenceThreshold();
        List<String> contextualStrings = options.getContextualStrings();
        boolean requireOnDeviceRecognition = options.getRequireOnDeviceRecognition();

        plugin
            .getBridge()
            .getWebView()
            .post(() -> {
                try {
                    // Stop speech recognizer if it is already running
                    stopListening();
                    // Start speech recognizer
                    startListening(language, enableFormatting, silenceThreshold, contextualStrings, requireOnDeviceRecognition);
                    // Save callback
                    startListeningCallbacks.add(callback);
                } catch (Exception exception) {
                    callback.error(exception);
                }
            });
    }

    public void stopListening(@NonNull EmptyCallback callback) {
        plugin
            .getBridge()
            .getWebView()
            .post(() -> {
                try {
                    // Stop speech recognizer
                    stopListening();
                    // Notify success
                    callback.success();
                } catch (Exception exception) {
                    callback.error(exception);
                }
            });
    }

    /**
     * This method must be called on the main thread.
     */
    private void startListening(
        @Nullable String language,
        boolean enableFormatting,
        int silenceThreshold,
        @Nullable List<String> contextualStrings,
        boolean requireOnDeviceRecognition
    ) throws Exception {
        // Create intent
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        if (language != null) {
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, language);
        }
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        if (Build.VERSION.SDK_INT >= 33) {
            if (enableFormatting) {
                intent.putExtra(RecognizerIntent.EXTRA_ENABLE_FORMATTING, RecognizerIntent.FORMATTING_OPTIMIZE_QUALITY);
            }
            intent.putExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION, RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS);
            intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, silenceThreshold);
            intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, silenceThreshold);
            if (contextualStrings != null && !contextualStrings.isEmpty()) {
                intent.putExtra(RecognizerIntent.EXTRA_BIASING_STRINGS, contextualStrings.toArray(new String[0]));
            }
        }

        if (requireOnDeviceRecognition) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                speechRecognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(plugin.getContext());
            } else {
                throw new Exception(SpeechRecognitionPlugin.ERROR_UNAVAILABLE);
            }
        } else {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(plugin.getContext());
        }
        speechRecognizer.setRecognitionListener(createRecognitionListener());
        speechRecognizer.startListening(intent);
        // Notify listeners
        notifyStartListeners();
        // Set listening flag
        isListening = true;
    }

    /**
     * This method must be called on the main thread.
     */
    private void stopListening() {
        if (isListening) {
            if (speechRecognizer != null) {
                speechRecognizer.stopListening();
                speechRecognizer.cancel();
                speechRecognizer.destroy();
                speechRecognizer = null;
            }
            // Notify listeners
            String finalResult = String.join(" ", segmentResults);
            if (finalResult.isEmpty() && lastPartialResult != null) {
                finalResult = lastPartialResult;
            }
            notifyResultListeners(finalResult);
            notifyEndListeners();
        }
        // Clear cache
        segmentResults.clear();
        lastPartialResult = null;
        // Reset listening flag
        isListening = false;
    }

    private RecognitionListener createRecognitionListener() {
        return new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                for (EmptyCallback callback : startListeningCallbacks) {
                    callback.success();
                }
            }

            @Override
            public void onBeginningOfSpeech() {
                plugin.notifySpeechStartListeners();
            }

            @Override
            public void onRmsChanged(float rmsdB) {
                // Normalize Android RMS dB (-2 to 10 range) to 0-100 scale
                double normalizedValue = Math.max(0.0, Math.min(100.0, ((rmsdB + 2.0) / 12.0) * 100.0));
                int level = (int) Math.round(normalizedValue);
                SoundLevelEvent event = new SoundLevelEvent(level);
                plugin.notifySoundLevelListeners(event);
            }

            @Override
            public void onBufferReceived(byte[] buffer) {
                // No op
            }

            @Override
            public void onEndOfSpeech() {
                plugin.notifySpeechEndListeners();
            }

            @Override
            public void onError(int error) {
                String message;
                switch (error) {
                    case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                        message = "A network timeout occurred.";
                        break;
                    case SpeechRecognizer.ERROR_NETWORK:
                        message = "A network error occurred.";
                        break;
                    case SpeechRecognizer.ERROR_AUDIO:
                        message = "An audio error occurred.";
                        break;
                    case SpeechRecognizer.ERROR_SERVER:
                        message = "A server error occurred.";
                        break;
                    case SpeechRecognizer.ERROR_CLIENT:
                        message = "A client error occurred.";
                        break;
                    case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                        message = "Speech recognition timed out.";
                        break;
                    case SpeechRecognizer.ERROR_NO_MATCH:
                        // No speech detected. Only called on SDK < 33.
                        // On SDK >= 33, `onSegmentResults` is called instead.
                        stopListening();
                        return;
                    case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                        message = "The recognition service is busy.";
                        break;
                    case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                        message = "Insufficient permissions.";
                        break;
                    case SpeechRecognizer.ERROR_TOO_MANY_REQUESTS:
                        message = "Too many requests.";
                        break;
                    case SpeechRecognizer.ERROR_SERVER_DISCONNECTED:
                        message = "Server disconnected.";
                        break;
                    case SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED:
                        message = "Language not supported.";
                        break;
                    case SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE:
                        message = "Language unavailable.";
                        break;
                    case SpeechRecognizer.ERROR_CANNOT_CHECK_SUPPORT:
                        message = "Cannot check support.";
                        break;
                    case SpeechRecognizer.ERROR_CANNOT_LISTEN_TO_DOWNLOAD_EVENTS:
                        message = "Cannot listen to download events.";
                        break;
                    default:
                        message = SpeechRecognitionPlugin.ERROR_UNKNOWN_ERROR;
                        break;
                }
                if (startListeningCallbacks.isEmpty()) {
                    notifyErrorListeners(message);
                } else {
                    for (EmptyCallback callback : startListeningCallbacks) {
                        callback.error(new Exception(message));
                    }
                }
            }

            @Override
            public void onResults(Bundle bundle) {
                // This method is only called below Android 13 (API 33)
                ArrayList<String> results = bundle.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (results != null && !results.isEmpty()) {
                    String result = results.get(0);
                    segmentResults.add(result);
                    String mergedResult = String.join(" ", segmentResults);
                    notifyPartialResultListeners(mergedResult);
                }
                stopListening();
            }

            @Override
            public void onPartialResults(Bundle bundle) {
                // This method is called every time the user speaks a word
                ArrayList<String> results = bundle.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (results == null || results.isEmpty()) {
                    return;
                }
                String result = results.get(0);
                if (result.isEmpty()) {
                    return;
                }
                ArrayList<String> mergedResults = new ArrayList<>(segmentResults);
                mergedResults.add(result);
                String mergedResult = String.join(" ", mergedResults);
                lastPartialResult = mergedResult;
                notifyPartialResultListeners(mergedResult);
            }

            @Override
            public void onEvent(int eventType, Bundle params) {
                // No op
            }

            @Override
            public void onSegmentResults(@NonNull Bundle bundle) {
                // This method is called when the recognizer has partial results
                ArrayList<String> results = bundle.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (results == null || results.isEmpty()) {
                    stopListening();
                } else {
                    String result = results.get(0);
                    segmentResults.add(result);
                    String mergedResult = String.join(" ", segmentResults);
                    notifyPartialResultListeners(mergedResult);
                }
            }

            @Override
            public void onEndOfSegmentedSession() {
                // This method is called when the threshold of silence is reached
                stopListening();
            }
        };
    }

    private void notifyEndListeners() {
        plugin.notifyEndListeners();
    }

    private void notifyErrorListeners(String message) {
        ErrorEvent event = new ErrorEvent(message);
        plugin.notifyErrorListeners(event);
    }

    private void notifyPartialResultListeners(String result) {
        PartialResultEvent event = new PartialResultEvent(result);
        plugin.notifyPartialResultListeners(event);
    }

    private void notifyResultListeners(String result) {
        ResultEvent event = new ResultEvent(result);
        plugin.notifyResultListeners(event);
    }

    private void notifyStartListeners() {
        plugin.notifyStartListeners();
    }
}
