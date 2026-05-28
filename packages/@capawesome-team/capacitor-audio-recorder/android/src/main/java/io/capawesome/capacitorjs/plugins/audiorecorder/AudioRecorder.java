package io.capawesome.capacitorjs.plugins.audiorecorder;

import android.media.MediaRecorder;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import com.getcapacitor.Logger;
import io.capawesome.capacitorjs.plugins.audiorecorder.classes.events.RecordingErrorEvent;
import io.capawesome.capacitorjs.plugins.audiorecorder.classes.events.RecordingStoppedEvent;
import io.capawesome.capacitorjs.plugins.audiorecorder.classes.options.StartRecordingOptions;
import io.capawesome.capacitorjs.plugins.audiorecorder.classes.results.GetRecordingStatusResult;
import io.capawesome.capacitorjs.plugins.audiorecorder.classes.results.StopRecordingResult;
import io.capawesome.capacitorjs.plugins.audiorecorder.enums.RecordingStatus;
import io.capawesome.capacitorjs.plugins.audiorecorder.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.audiorecorder.interfaces.NonEmptyResultCallback;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class AudioRecorder {

    private long accumulatedTime = 0;

    @NonNull
    private final AudioRecorderPlugin plugin;

    @Nullable
    private MediaRecorder mediaRecorder;

    @Nullable
    private File outputFile;

    @NonNull
    private RecordingStatus recordingStatus = RecordingStatus.INACTIVE;

    @Nullable
    private Long startTime = null;

    public AudioRecorder(@NonNull AudioRecorderPlugin plugin) {
        this.plugin = plugin;
    }

    public void cancelRecording(@NonNull EmptyCallback callback) {
        // Check if recording has been started
        if (recordingStatus == RecordingStatus.INACTIVE) {
            callback.error(new Exception(AudioRecorderPlugin.ERROR_RECORDING_NOT_STARTED));
            return;
        }
        // Cancel recording
        cancelRecording();
        // Return success
        callback.success();
    }

    public void getRecordingStatus(@NonNull NonEmptyResultCallback<GetRecordingStatusResult> callback) {
        GetRecordingStatusResult result = new GetRecordingStatusResult(recordingStatus);
        callback.success(result);
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    public void pauseRecording(@NonNull EmptyCallback callback) {
        // Check if recording has been started
        if (recordingStatus == RecordingStatus.INACTIVE) {
            callback.error(new Exception(AudioRecorderPlugin.ERROR_RECORDING_NOT_STARTED));
            return;
        }
        // Pause recording
        pauseRecording();
        // Return success
        callback.success();
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    public void resumeRecording(@NonNull EmptyCallback callback) {
        // Resume recording
        resumeRecording();
        // Return success
        callback.success();
    }

    public void startRecording(@NonNull StartRecordingOptions options, @NonNull EmptyCallback callback) throws IOException {
        // Check if recording has already been started
        if (recordingStatus != RecordingStatus.INACTIVE) {
            cancelRecording();
        }

        outputFile = buildOutputFile(options.getUri());
        File parentFile = outputFile.getParentFile();
        if (parentFile != null) {
            parentFile.mkdirs();
        }

        this.mediaRecorder = new MediaRecorder();
        this.mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        this.mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        this.mediaRecorder.setOutputFile(outputFile.getAbsolutePath());
        this.mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        this.mediaRecorder.setAudioEncodingBitRate(options.getBitRate());
        this.mediaRecorder.setAudioSamplingRate(options.getSampleRate());
        this.mediaRecorder.setOnErrorListener(this::handleMediaRecorderError);

        this.mediaRecorder.prepare();
        startRecording();
        callback.success();
    }

    public void stopRecording(@NonNull NonEmptyResultCallback<StopRecordingResult> callback) {
        // Check if recording has been started
        if (recordingStatus == RecordingStatus.INACTIVE) {
            callback.error(new Exception(AudioRecorderPlugin.ERROR_RECORDING_NOT_STARTED));
            return;
        }
        // Stop recording
        stopRecording();
        // Return result
        if (outputFile != null) {
            StopRecordingResult result = new StopRecordingResult(outputFile, accumulatedTime);
            callback.success(result);
            notifyRecordingStoppedListeners(outputFile, accumulatedTime);
        }
    }

    public void handleOnDestroy() {
        if (recordingStatus != RecordingStatus.INACTIVE) {
            stopRecording();
        }
    }

    private File buildOutputFile(@Nullable String uri) {
        if (uri != null) {
            String path = uri.replace("file://", "");
            return new File(path);
        }
        String fileName = UUID.randomUUID().toString() + ".aac";
        return new File(plugin.getContext().getCacheDir(), fileName);
    }

    private void cancelRecording() {
        // Stop recording
        stopRecording();
        // Delete the generated output file
        deleteOutputFile();
    }

    private int convertAmplitudeToDbfs(int amplitude) {
        if (amplitude == 0) {
            return -160; // Minimum value
        }

        double maxAmplitude = 32767.0;
        double normalizedAmplitude = (double) amplitude / maxAmplitude;
        return (int) (20 * Math.log10(normalizedAmplitude));
    }

    private void deleteOutputFile() {
        if (outputFile != null) {
            outputFile.delete();
            outputFile = null;
        }
    }

    private void handleMediaRecorderError(MediaRecorder mr, int what, int extra) {
        try {
            cancelRecording();
        } catch (Exception e) {
            // No-op
        }
        notifyRecordingErrorListeners(AudioRecorderPlugin.ERROR_UNKNOWN_ERROR);
    }

    private void notifyRecordingErrorListeners(@NonNull final String message) {
        RecordingErrorEvent event = new RecordingErrorEvent(message);
        plugin.notifyRecordingErrorListeners(event);
    }

    private void notifyRecordingPausedListeners() {
        plugin.notifyRecordingPausedListeners();
    }

    private void notifyRecordingStoppedListeners(@NonNull final File outputFile, @NonNull final long duration) {
        RecordingStoppedEvent event = new RecordingStoppedEvent(outputFile, duration);
        plugin.notifyRecordingStoppedListeners(event);
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    private void pauseRecording() {
        if (mediaRecorder == null) {
            return;
        }
        mediaRecorder.pause();
        recordingStatus = RecordingStatus.PAUSED;

        if (startTime == null) {
            return;
        }
        accumulatedTime += (System.currentTimeMillis() - startTime);
        startTime = null;
        notifyRecordingPausedListeners();
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    private void resumeRecording() {
        if (mediaRecorder == null) {
            return;
        }
        mediaRecorder.resume();
        recordingStatus = RecordingStatus.RECORDING;
        startTime = System.currentTimeMillis();
    }

    private void startRecording() {
        if (mediaRecorder == null) {
            return;
        }
        mediaRecorder.start();
        recordingStatus = RecordingStatus.RECORDING;
        accumulatedTime = 0;
        startTime = System.currentTimeMillis();
    }

    private void stopRecording() {
        if (mediaRecorder == null) {
            return;
        }
        mediaRecorder.stop();
        mediaRecorder.release();
        mediaRecorder = null;
        recordingStatus = RecordingStatus.INACTIVE;

        if (startTime == null) {
            return;
        }
        accumulatedTime += (System.currentTimeMillis() - startTime);
    }
}
