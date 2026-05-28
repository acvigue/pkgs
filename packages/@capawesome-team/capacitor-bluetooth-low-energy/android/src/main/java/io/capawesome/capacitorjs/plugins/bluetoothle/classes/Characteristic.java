package io.capawesome.capacitorjs.plugins.bluetoothle.classes;

import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import androidx.annotation.NonNull;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.bluetoothle.BluetoothLowEnergyPlugin;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class Characteristic {

    @NonNull
    private UUID id;

    @NonNull
    private List<Descriptor> descriptors;

    private int permissions;

    private int properties;

    public Characteristic(@NonNull BluetoothGattCharacteristic characteristic) {
        this.id = characteristic.getUuid();
        this.descriptors = new ArrayList<>();
        for (BluetoothGattDescriptor descriptor : characteristic.getDescriptors()) {
            this.descriptors.add(new Descriptor(descriptor));
        }
        this.permissions = characteristic.getPermissions();
        this.properties = characteristic.getProperties();
    }

    public Characteristic(@NonNull JSObject data) throws Exception {
        this.id = UUID.fromString(data.getString("id"));
        this.descriptors = getDescriptorsFromJSObject(data);
        this.permissions = getPermissionsFromJSObject(data);
        this.properties = getPropertiesFromJSObject(data);
    }

    @NonNull
    public static Characteristic fromJSONObject(JSONObject data) throws Exception {
        return new Characteristic(JSObject.fromJSONObject(data));
    }

    @NonNull
    public BluetoothGattCharacteristic toBluetoothGattCharacteristic() {
        return new BluetoothGattCharacteristic(id, properties, permissions);
    }

    @NonNull
    public JSObject toJSObject() {
        JSArray descriptorsResult = new JSArray();
        for (Descriptor descriptor : descriptors) {
            descriptorsResult.put(descriptor.toJSObject());
        }

        JSObject result = new JSObject();
        result.put("id", id.toString());
        result.put("descriptors", descriptorsResult);
        result.put("permissions", createPermissionsResult());
        result.put("properties", createPropertiesResult());
        return result;
    }

    @NonNull
    private JSObject createPermissionsResult() {
        JSObject result = new JSObject();
        result.put("read", (permissions & BluetoothGattCharacteristic.PERMISSION_READ) > 0);
        result.put("readEncrypted", (permissions & BluetoothGattCharacteristic.PERMISSION_READ_ENCRYPTED) > 0);
        result.put("readEncryptedMitm", (permissions & BluetoothGattCharacteristic.PERMISSION_READ_ENCRYPTED_MITM) > 0);
        result.put("write", (permissions & BluetoothGattCharacteristic.PERMISSION_WRITE) > 0);
        result.put("writeEncrypted", (permissions & BluetoothGattCharacteristic.PERMISSION_WRITE_ENCRYPTED) > 0);
        result.put("writeEncryptedMitm", (permissions & BluetoothGattCharacteristic.PERMISSION_WRITE_ENCRYPTED_MITM) > 0);
        result.put("writeSigned", (permissions & BluetoothGattCharacteristic.PERMISSION_WRITE_SIGNED) > 0);
        result.put("writeSignedMitm", (permissions & BluetoothGattCharacteristic.PERMISSION_WRITE_SIGNED_MITM) > 0);
        return result;
    }

    @NonNull
    private JSObject createPropertiesResult() {
        JSObject result = new JSObject();
        result.put("broadcast", (properties & BluetoothGattCharacteristic.PROPERTY_BROADCAST) > 0);
        result.put("read", (properties & BluetoothGattCharacteristic.PROPERTY_READ) > 0);
        result.put("writeWithoutResponse", (properties & BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) > 0);
        result.put("write", (properties & BluetoothGattCharacteristic.PROPERTY_WRITE) > 0);
        result.put("notify", (properties & BluetoothGattCharacteristic.PROPERTY_NOTIFY) > 0);
        result.put("indicate", (properties & BluetoothGattCharacteristic.PROPERTY_INDICATE) > 0);
        result.put("authenticatedSignedWrites", (properties & BluetoothGattCharacteristic.PROPERTY_SIGNED_WRITE) > 0);
        result.put("extendedProperties", (properties & BluetoothGattCharacteristic.PROPERTY_EXTENDED_PROPS) > 0);
        return result;
    }

    @NonNull
    private List<Descriptor> getDescriptorsFromJSObject(JSObject data) throws Exception {
        List<JSObject> valueAsList = new ArrayList<>();
        try {
            JSONArray valueAsJSONArray = data.getJSONArray("descriptors");
            for (int i = 0; i < valueAsJSONArray.length(); i++) {
                JSONObject value = valueAsJSONArray.getJSONObject(i);
                valueAsList.add(JSObject.fromJSONObject(value));
            }
        } catch (JSONException e) {
            throw new Exception(BluetoothLowEnergyPlugin.ERROR_DESCRIPTORS_INVALID);
        }
        ArrayList<Descriptor> emailAddresses = new ArrayList<>();
        for (JSONObject value : valueAsList) {
            Descriptor emailAddress = Descriptor.fromJSONObject(value);
            emailAddresses.add(emailAddress);
        }
        return emailAddresses;
    }

    @NonNull
    private int getPermissionsFromJSObject(JSObject data) throws JSONException {
        JSONObject valueAsJSONObject = data.getJSONObject("permissions");
        JSObject value = JSObject.fromJSONObject(valueAsJSONObject);
        int permissions = 0;
        if (Boolean.TRUE.equals(value.getBoolean("read", null))) {
            permissions |= BluetoothGattCharacteristic.PERMISSION_READ;
        }
        if (Boolean.TRUE.equals(value.getBoolean("readEncrypted", null))) {
            permissions |= BluetoothGattCharacteristic.PERMISSION_READ_ENCRYPTED;
        }
        if (Boolean.TRUE.equals(value.getBoolean("readEncryptedMitm", null))) {
            permissions |= BluetoothGattCharacteristic.PERMISSION_READ_ENCRYPTED_MITM;
        }
        if (Boolean.TRUE.equals(value.getBoolean("write", null))) {
            permissions |= BluetoothGattCharacteristic.PERMISSION_WRITE;
        }
        if (Boolean.TRUE.equals(value.getBoolean("writeEncrypted", null))) {
            permissions |= BluetoothGattCharacteristic.PERMISSION_WRITE_ENCRYPTED;
        }
        if (Boolean.TRUE.equals(value.getBoolean("writeEncryptedMitm", null))) {
            permissions |= BluetoothGattCharacteristic.PERMISSION_WRITE_ENCRYPTED_MITM;
        }
        if (Boolean.TRUE.equals(value.getBoolean("writeSigned", null))) {
            permissions |= BluetoothGattCharacteristic.PERMISSION_WRITE_SIGNED;
        }
        if (Boolean.TRUE.equals(value.getBoolean("writeSignedMitm", null))) {
            permissions |= BluetoothGattCharacteristic.PERMISSION_WRITE_SIGNED_MITM;
        }
        return permissions;
    }

    @NonNull
    private int getPropertiesFromJSObject(JSObject data) throws JSONException {
        JSONObject valueAsJSONObject = data.getJSONObject("properties");
        JSObject value = JSObject.fromJSONObject(valueAsJSONObject);
        int properties = 0;
        if (Boolean.TRUE.equals(value.getBoolean("broadcast", null))) {
            properties |= BluetoothGattCharacteristic.PROPERTY_BROADCAST;
        }
        if (Boolean.TRUE.equals(value.getBoolean("read", null))) {
            properties |= BluetoothGattCharacteristic.PROPERTY_READ;
        }
        if (Boolean.TRUE.equals(value.getBoolean("writeWithoutResponse", null))) {
            properties |= BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE;
        }
        if (Boolean.TRUE.equals(value.getBoolean("write", null))) {
            properties |= BluetoothGattCharacteristic.PROPERTY_WRITE;
        }
        if (Boolean.TRUE.equals(value.getBoolean("notify", null))) {
            properties |= BluetoothGattCharacteristic.PROPERTY_NOTIFY;
        }
        if (Boolean.TRUE.equals(value.getBoolean("indicate", null))) {
            properties |= BluetoothGattCharacteristic.PROPERTY_INDICATE;
        }
        if (Boolean.TRUE.equals(value.getBoolean("authenticatedSignedWrites", null))) {
            properties |= BluetoothGattCharacteristic.PROPERTY_SIGNED_WRITE;
        }
        if (Boolean.TRUE.equals(value.getBoolean("extendedProperties", null))) {
            properties |= BluetoothGattCharacteristic.PROPERTY_EXTENDED_PROPS;
        }
        return properties;
    }
}
