package io.capawesome.capacitorjs.plugins.securepreferences;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.Logger;
import io.capawesome.capacitorjs.plugins.securepreferences.classes.options.GetOptions;
import io.capawesome.capacitorjs.plugins.securepreferences.classes.options.RemoveOptions;
import io.capawesome.capacitorjs.plugins.securepreferences.classes.options.SetOptions;
import io.capawesome.capacitorjs.plugins.securepreferences.classes.results.GetResult;
import io.capawesome.capacitorjs.plugins.securepreferences.classes.results.KeysResult;
import io.capawesome.capacitorjs.plugins.securepreferences.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.securepreferences.interfaces.NonEmptyCallback;
import io.capawesome.capacitorjs.plugins.securepreferences.interfaces.Result;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.InvalidAlgorithmParameterException;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.util.Set;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class SecurePreferences {

    private static final String AES_MODE =
        KeyProperties.KEY_ALGORITHM_AES + "/" + KeyProperties.BLOCK_MODE_GCM + "/" + KeyProperties.ENCRYPTION_PADDING_NONE;
    private static final String ANDROID_KEY_STORE = "AndroidKeyStore";
    private static final int GCM_TAG_LENGTH = 128; // Authentication tag length in bits
    private static final int GCM_IV_LENGTH = 12; // IV length in bytes
    private static final String KEY_NAME = "CAPAWESOME_SECURE_PREFERENCES_KEY"; // DO NOT CHANGE
    private static final String PREF_NAME = "CAPAWESOME_SECURE_PREFERENCES"; // DO NOT CHANGE

    @NonNull
    private final SecurePreferencesPlugin plugin;

    @Nullable
    private KeyStore keyStore;

    @Nullable
    private SecretKey secretKey;

    @Nullable
    private SharedPreferences preferences;

    public SecurePreferences(@NonNull SecurePreferencesPlugin plugin) {
        this.plugin = plugin;
    }

    public void clear(@NonNull EmptyCallback callback) {
        try {
            SharedPreferences preferences = getSharedPreferences();
            SharedPreferences.Editor editor = preferences.edit();
            editor.clear().apply();
            callback.success();
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void get(@NonNull GetOptions options, @NonNull NonEmptyCallback<Result> callback) {
        try {
            SharedPreferences preferences = getSharedPreferences();
            String encryptedValue = preferences.getString(options.getKey(), null);
            String value = null;
            try {
                value = decryptString(encryptedValue);
            } catch (Exception exception) {
                // If decryption fails, it might be because the key is not found or the value is not encrypted.
                // In this case, we should return null to indicate that the value is not available.
                // However, we should log the error for debugging purposes.
                Logger.error(SecurePreferencesPlugin.TAG, exception);
            }
            GetResult result = new GetResult(value);
            callback.success(result);
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void keys(@NonNull NonEmptyCallback<Result> callback) {
        try {
            SharedPreferences preferences = getSharedPreferences();
            Set<String> keys = preferences.getAll().keySet();
            KeysResult result = new KeysResult(keys);
            callback.success(result);
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void remove(@NonNull RemoveOptions options, @NonNull EmptyCallback callback) {
        try {
            SharedPreferences preferences = getSharedPreferences();
            SharedPreferences.Editor editor = preferences.edit();
            editor.remove(options.getKey()).apply();
            callback.success();
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    public void set(@NonNull SetOptions options, @NonNull EmptyCallback callback) {
        try {
            String encryptedValue = encryptString(options.getValue());

            SharedPreferences preferences = getSharedPreferences();
            SharedPreferences.Editor editor = preferences.edit();
            editor.putString(options.getKey(), encryptedValue).apply();
            callback.success();
        } catch (Exception exception) {
            callback.error(exception);
        }
    }

    @NonNull
    private SharedPreferences getSharedPreferences() {
        if (preferences == null) {
            Context context = plugin.getContext();
            preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
        return preferences;
    }

    private String encryptString(@Nullable String value) throws GeneralSecurityException {
        if (value == null) {
            return null;
        }

        Cipher cipher = getCipher();
        SecretKey secretKey = getSecretKey();

        // Generate a random IV
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] iv = cipher.getIV();

        // Encrypt the value
        byte[] encryptedBytes = cipher.doFinal(value.getBytes());

        // Combine IV and ciphertext
        byte[] combinedPayload = new byte[iv.length + encryptedBytes.length];
        System.arraycopy(iv, 0, combinedPayload, 0, iv.length);
        System.arraycopy(encryptedBytes, 0, combinedPayload, iv.length, encryptedBytes.length);

        return Base64.encodeToString(combinedPayload, Base64.DEFAULT);
    }

    private String decryptString(@Nullable String value) throws GeneralSecurityException {
        if (value == null) {
            return null;
        }

        byte[] decodedBytes = Base64.decode(value, Base64.DEFAULT);
        Cipher cipher = getCipher();
        SecretKey secretKey = getSecretKey();
        int ivSize = GCM_IV_LENGTH;

        // Extract IV
        byte[] iv = new byte[ivSize];
        System.arraycopy(decodedBytes, 0, iv, 0, ivSize);
        GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);

        // Extract ciphertext (includes auth tag)
        byte[] encryptedBytes = new byte[decodedBytes.length - ivSize];
        System.arraycopy(decodedBytes, ivSize, encryptedBytes, 0, encryptedBytes.length);

        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmParameterSpec);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
        return new String(decryptedBytes);
    }

    @NonNull
    private SecretKey generateSecretKey() throws NoSuchAlgorithmException, NoSuchProviderException, InvalidAlgorithmParameterException {
        try {
            return generateSecretKey(256);
        } catch (Exception exception) {
            // Fallback to 128 bits if 256 bits is not supported
            return generateSecretKey(128);
        }
    }

    @NonNull
    private SecretKey generateSecretKey(int keySize)
        throws NoSuchAlgorithmException, NoSuchProviderException, InvalidAlgorithmParameterException {
        KeyGenParameterSpec keyGenParameterSpec = new KeyGenParameterSpec.Builder(
            KEY_NAME,
            KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM) // Use GCM
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE) // No padding with GCM
            .setKeySize(keySize)
            .setUserAuthenticationRequired(false)
            .build();
        KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE);
        keyGenerator.init(keyGenParameterSpec);
        return keyGenerator.generateKey();
    }

    @NonNull
    private Cipher getCipher() throws NoSuchPaddingException, NoSuchAlgorithmException {
        return Cipher.getInstance(AES_MODE);
    }

    @NonNull
    private KeyStore getKeyStore() throws GeneralSecurityException, IOException {
        if (keyStore == null) {
            keyStore = KeyStore.getInstance(ANDROID_KEY_STORE);
            keyStore.load(null);
        }
        return keyStore;
    }

    @NonNull
    private SecretKey getSecretKey() throws InvalidAlgorithmParameterException, NoSuchAlgorithmException, NoSuchProviderException {
        if (secretKey == null) {
            try {
                secretKey = (SecretKey) getKeyStore().getKey(KEY_NAME, null);
            } catch (Exception exception) {
                // No-op
            }
            if (secretKey == null) {
                secretKey = generateSecretKey();
            }
        }
        return secretKey;
    }
}
