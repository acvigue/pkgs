package io.capawesome.capacitorjs.plugins.speechsynthesis;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.Logger;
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
import io.capawesome.capacitorjs.plugins.speechsynthesis.enums.QueueStrategy;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.speechsynthesis.interfaces.NonEmptyResultCallback;
import java.io.File;
import java.util.HashMap;
import java.util.Locale;
import java.util.Set;

public class SpeechSynthesis {

    private static boolean isInitialized = false;

    @Nullable
    private static TextToSpeech textToSpeechInstance;

    @NonNull
    private final SpeechSynthesisPlugin plugin;

    @NonNull
    private final HashMap<String, String> utteranceIdTextMap = new HashMap<>();

    public SpeechSynthesis(@NonNull SpeechSynthesisPlugin plugin) {
        this.plugin = plugin;
    }

    public void cancel(@NonNull EmptyCallback callback) {
        if (textToSpeechInstance == null || !isInitialized) {
            callback.error(new Exception(SpeechSynthesisPlugin.ERROR_NOT_INITIALIZED));
            return;
        }

        textToSpeechInstance.stop();
        callback.success();
    }

    public void getLanguages(@NonNull NonEmptyResultCallback<GetLanguagesResult> callback) {
        if (textToSpeechInstance == null || !isInitialized) {
            callback.error(new Exception(SpeechSynthesisPlugin.ERROR_NOT_INITIALIZED));
            return;
        }

        Set<Locale> languages = textToSpeechInstance.getAvailableLanguages();
        GetLanguagesResult result = new GetLanguagesResult(languages);
        callback.success(result);
    }

    public void getVoices(@NonNull NonEmptyResultCallback<GetVoicesResult> callback) {
        if (textToSpeechInstance == null || !isInitialized) {
            callback.error(new Exception(SpeechSynthesisPlugin.ERROR_NOT_INITIALIZED));
            return;
        }

        Set<Voice> voices = textToSpeechInstance.getVoices();
        GetVoicesResult result = new GetVoicesResult(voices);
        callback.success(result);
    }

    public void initialize(@NonNull EmptyCallback callback) {
        if (textToSpeechInstance != null && isInitialized) {
            callback.success();
            return;
        }

        textToSpeechInstance = new TextToSpeech(plugin.getContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                textToSpeechInstance.setOnUtteranceProgressListener(createUtteranceProgressListener());
                isInitialized = true;
                callback.success();
            } else {
                textToSpeechInstance = null;
                callback.error(new Exception(SpeechSynthesisPlugin.ERROR_INITIALIZATION_FAILED));
            }
        });
    }

    public void isAvailable(@NonNull NonEmptyResultCallback<IsAvailableResult> callback) {
        boolean isAvailable = textToSpeechInstance != null && isInitialized;
        IsAvailableResult result = new IsAvailableResult(isAvailable);
        callback.success(result);
    }

    public boolean isInitialized() {
        return textToSpeechInstance != null;
    }

    public void isSpeaking(@NonNull NonEmptyResultCallback<IsSpeakingResult> callback) {
        if (textToSpeechInstance == null || !isInitialized) {
            callback.error(new Exception(SpeechSynthesisPlugin.ERROR_NOT_INITIALIZED));
            return;
        }

        boolean isSpeaking = textToSpeechInstance.isSpeaking();
        IsSpeakingResult result = new IsSpeakingResult(isSpeaking);
        callback.success(result);
    }

    public void isLanguageAvailable(
        @NonNull IsLanguageAvailableOptions options,
        @NonNull NonEmptyResultCallback<IsLanguageAvailableResult> callback
    ) {
        if (textToSpeechInstance == null || !isInitialized) {
            callback.error(new Exception(SpeechSynthesisPlugin.ERROR_NOT_INITIALIZED));
            return;
        }

        String language = options.getLanguage();

        Locale locale = Locale.forLanguageTag(language);
        int code = textToSpeechInstance.isLanguageAvailable(locale);
        boolean isAvailable =
            code == TextToSpeech.LANG_AVAILABLE ||
            code == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
            code == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE;

        IsLanguageAvailableResult result = new IsLanguageAvailableResult(isAvailable);
        callback.success(result);
    }

    public void isVoiceAvailable(
        @NonNull IsVoiceAvailableOptions options,
        @NonNull NonEmptyResultCallback<IsVoiceAvailableResult> callback
    ) {
        if (textToSpeechInstance == null || !isInitialized) {
            callback.error(new Exception(SpeechSynthesisPlugin.ERROR_NOT_INITIALIZED));
            return;
        }

        String voiceId = options.getVoiceId();

        Voice voice = getVoiceById(voiceId);
        boolean isAvailable = voice != null;

        IsVoiceAvailableResult result = new IsVoiceAvailableResult(isAvailable);
        callback.success(result);
    }

    public void speak(@NonNull SpeakOptions options, @NonNull NonEmptyResultCallback<SpeakResult> callback) {
        if (textToSpeechInstance == null || !isInitialized) {
            callback.error(new Exception(SpeechSynthesisPlugin.ERROR_NOT_INITIALIZED));
            return;
        }

        String callbackId = options.getCallbackId();
        Locale language = options.getLanguage();
        float pitch = options.getPitch();
        QueueStrategy queueStrategy = options.getQueueStrategy();
        float rate = options.getRate();
        String text = options.getText();
        String voiceId = options.getVoiceId();
        float volume = options.getVolume();

        utteranceIdTextMap.put(callbackId, text);

        Voice voice = getVoiceById(voiceId);

        Bundle ttsParams = new Bundle();
        ttsParams.putSerializable(android.speech.tts.TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, callbackId);
        ttsParams.putSerializable(android.speech.tts.TextToSpeech.Engine.KEY_PARAM_VOLUME, volume);

        textToSpeechInstance.setLanguage(language);
        textToSpeechInstance.setSpeechRate(rate);
        textToSpeechInstance.setPitch(pitch);
        if (voice != null) {
            textToSpeechInstance.setVoice(voice);
        }

        int resultCode = textToSpeechInstance.speak(text, queueStrategy == QueueStrategy.FLUSH ? 0 : 1, ttsParams, callbackId);
        if (resultCode == TextToSpeech.ERROR) {
            callback.error(new Exception(SpeechSynthesisPlugin.ERROR_SPEAK_FAILED));
            return;
        }

        SpeakResult result = new SpeakResult(callbackId);
        callback.success(result);
    }

    public void synthesizeToFile(
        @NonNull SynthesizeToFileOptions options,
        @NonNull NonEmptyResultCallback<SynthesizeToFileResult> callback
    ) {
        if (textToSpeechInstance == null || !isInitialized) {
            callback.error(new Exception(SpeechSynthesisPlugin.ERROR_NOT_INITIALIZED));
            return;
        }

        String callbackId = options.getCallbackId();
        Locale language = options.getLanguage();
        float pitch = options.getPitch();
        QueueStrategy queueStrategy = options.getQueueStrategy();
        float rate = options.getRate();
        String text = options.getText();
        String voiceId = options.getVoiceId();
        float volume = options.getVolume();

        utteranceIdTextMap.put(callbackId, text);

        Voice voice = getVoiceById(voiceId);

        Bundle ttsParams = new Bundle();
        ttsParams.putSerializable(android.speech.tts.TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, callbackId);
        ttsParams.putSerializable(android.speech.tts.TextToSpeech.Engine.KEY_PARAM_VOLUME, volume);

        textToSpeechInstance.setLanguage(language);
        textToSpeechInstance.setSpeechRate(rate);
        textToSpeechInstance.setPitch(pitch);
        if (voice != null) {
            textToSpeechInstance.setVoice(voice);
        }

        String fileName = System.currentTimeMillis() + ".wav";
        File file = new File(plugin.getContext().getCacheDir(), fileName);

        if (queueStrategy == QueueStrategy.FLUSH) {
            textToSpeechInstance.stop();
        }

        int resultCode = textToSpeechInstance.synthesizeToFile(text, ttsParams, file, callbackId);
        if (resultCode == TextToSpeech.ERROR) {
            callback.error(new Exception(SpeechSynthesisPlugin.ERROR_SYNTHESIZE_TO_FILE_FAILED));
            return;
        }

        SynthesizeToFileResult synthesizeToFileResult = new SynthesizeToFileResult(file.getAbsolutePath(), callbackId);
        callback.success(synthesizeToFileResult);
    }

    private UtteranceProgressListener createUtteranceProgressListener() {
        return new UtteranceProgressListener() {
            @Override
            public void onStart(String utteranceId) {
                StartEvent event = new StartEvent(utteranceId);
                plugin.notifyStartListeners(event);
            }

            @Override
            public void onStop(String utteranceId, boolean interrupted) {
                if (interrupted) {
                    EndEvent event = new EndEvent(utteranceId);
                    plugin.notifyEndListeners(event);
                }
                // Remove the cached text
                utteranceIdTextMap.remove(utteranceId);
            }

            @Override
            public void onDone(String utteranceId) {
                EndEvent event = new EndEvent(utteranceId);
                plugin.notifyEndListeners(event);
                // Remove the cached text
                utteranceIdTextMap.remove(utteranceId);
            }

            @Override
            public void onError(String utteranceId) {
                ErrorEvent event = new ErrorEvent(utteranceId, SpeechSynthesisPlugin.ERROR_UNKNOWN_ERROR);
                plugin.notifyErrorListeners(event);
                // Remove the cached text
                utteranceIdTextMap.remove(utteranceId);
            }

            @Override
            public void onError(String utteranceId, int errorCode) {
                String message =
                    switch (errorCode) {
                        case TextToSpeech.ERROR_NETWORK -> "Network error.";
                        case TextToSpeech.ERROR_NETWORK_TIMEOUT -> "Network timeout.";
                        case TextToSpeech.ERROR_NOT_INSTALLED_YET -> "Not installed yet.";
                        case TextToSpeech.ERROR_OUTPUT -> "Output error.";
                        case TextToSpeech.ERROR_SERVICE -> "Service error.";
                        case TextToSpeech.ERROR_SYNTHESIS -> "Synthesis error.";
                        default -> SpeechSynthesisPlugin.ERROR_UNKNOWN_ERROR;
                    };
                ErrorEvent event = new ErrorEvent(utteranceId, message);
                plugin.notifyErrorListeners(event);
                // Remove the cached text
                utteranceIdTextMap.remove(utteranceId);
            }

            @Override
            public void onRangeStart(String utteranceId, int start, int end, int frame) {
                String text = utteranceIdTextMap.get(utteranceId) == null ? "" : utteranceIdTextMap.get(utteranceId);
                assert text != null;
                String word = text.substring(start, end);
                BoundaryEvent event = new BoundaryEvent(end, start, utteranceId, word);
                plugin.notifyBoundaryListeners(event);
            }
        };
    }

    @Nullable
    private Voice getVoiceById(String voiceId) {
        if (textToSpeechInstance == null || !isInitialized) {
            return null;
        }
        Set<Voice> voices = textToSpeechInstance.getVoices();
        for (Voice voice : voices) {
            if (voice.getName().equals(voiceId)) {
                return voice;
            }
        }
        return null;
    }
}
