package io.capawesome.capacitorjs.plugins.bluetoothle;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattServer;
import android.bluetooth.BluetoothGattServerCallback;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.le.AdvertiseCallback;
import android.bluetooth.le.AdvertiseData;
import android.bluetooth.le.AdvertiseSettings;
import android.bluetooth.le.BluetoothLeAdvertiser;
import android.content.Context;
import android.os.ParcelUuid;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import com.getcapacitor.Logger;
import io.capawesome.capacitorjs.plugins.bluetoothle.classes.Characteristic;
import io.capawesome.capacitorjs.plugins.bluetoothle.classes.Service;
import io.capawesome.capacitorjs.plugins.bluetoothle.classes.events.CharacteristicWriteRequestEvent;
import io.capawesome.capacitorjs.plugins.bluetoothle.classes.options.SetCharacteristicValueOptions;
import io.capawesome.capacitorjs.plugins.bluetoothle.classes.options.StartAdvertisingOptions;
import io.capawesome.capacitorjs.plugins.bluetoothle.interfaces.EmptyCallback;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BluetoothLowEnergyAdvertiser {

    /**
     * The UUID of the Client Characteristic Configuration Descriptor (0x2902).
     *
     * @see <a href="https://www.bluetooth.com/specifications/gatt/descriptors">Bluetooth GATT Descriptors</a>
     */
    private static final UUID CLIENT_CHARACTERISTIC_CONFIGURATION_UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");

    @NonNull
    private final AdvertiseCallback advertiseCallback = createAdvertiseCallback();

    @NonNull
    private final BluetoothAdapter bluetoothAdapter;

    @NonNull
    private final Map<UUID, BluetoothGattService> bluetoothGattServices = new HashMap<>();

    @NonNull
    private final BluetoothGattServer gattServer;

    private final Set<BluetoothDevice> registeredBluetoothDevices = new HashSet<>();

    @Nullable
    private EmptyCallback savedStartAdvertisingCallback;

    @NonNull
    private final BluetoothLowEnergyService service;

    @RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
    public BluetoothLowEnergyAdvertiser(@NonNull BluetoothLowEnergyService service, @NonNull BluetoothAdapter bluetoothAdapter) {
        this.service = service;
        this.bluetoothAdapter = bluetoothAdapter;
        BluetoothManager bluetoothManager = (BluetoothManager) service.getApplication().getSystemService(Context.BLUETOOTH_SERVICE);
        this.gattServer = bluetoothManager.openGattServer(service.getApplicationContext(), createBluetoothGattServerCallback());
    }

    @RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
    public void setCharacteristicValue(@NonNull SetCharacteristicValueOptions options, @NonNull EmptyCallback callback) {
        BluetoothGattService service = bluetoothGattServices.get(options.getServiceId());
        if (service == null) {
            callback.error(new Exception(BluetoothLowEnergyPlugin.ERROR_SERVICE_NOT_FOUND));
            return;
        }
        BluetoothGattCharacteristic characteristic = service.getCharacteristic(options.getCharacteristicId());
        if (characteristic == null) {
            callback.error(new Exception(BluetoothLowEnergyPlugin.ERROR_CHARACTERISTIC_NOT_FOUND));
            return;
        }
        // Set the value of the characteristic
        characteristic.setValue(options.getValue());
        // Check if registered devices need to be notified of the change
        if (hasPropertyIndicate(characteristic) || hasPropertyNotify(characteristic)) {
            notifyRegisteredBluetoothDevices(characteristic);
        }

        callback.success();
    }

    @RequiresPermission(allOf = { android.Manifest.permission.BLUETOOTH_ADVERTISE, android.Manifest.permission.BLUETOOTH_CONNECT })
    public void startAdvertising(@NonNull StartAdvertisingOptions options, @NonNull EmptyCallback callback) {
        BluetoothLeAdvertiser bluetoothLeAdvertiser = bluetoothAdapter.getBluetoothLeAdvertiser();

        if (bluetoothLeAdvertiser == null) {
            callback.error(new Exception(BluetoothLowEnergyPlugin.ERROR_ADVERTISER_NOT_AVAILABLE));
            return;
        }

        for (Service service : options.getServices()) {
            BluetoothGattService bluetoothGattService = new BluetoothGattService(
                service.getId(),
                BluetoothGattService.SERVICE_TYPE_PRIMARY
            );
            for (Characteristic characteristic : service.getCharacteristics()) {
                BluetoothGattCharacteristic bluetoothGattCharacteristic = characteristic.toBluetoothGattCharacteristic();
                // Check if the characteristic has the property INDICATE or NOTIFY
                if (hasPropertyIndicate(bluetoothGattCharacteristic) || hasPropertyNotify(bluetoothGattCharacteristic)) {
                    // Add the Client Characteristic Configuration Descriptor
                    bluetoothGattCharacteristic.addDescriptor(createClientCharacteristicConfigurationDescriptor());
                }
                // Add the characteristic to the service
                bluetoothGattService.addCharacteristic(bluetoothGattCharacteristic);
            }
            bluetoothGattServices.put(service.getId(), bluetoothGattService);
            gattServer.addService(bluetoothGattService);
        }

        AdvertiseData advertisementData = buildAdvertisementData(options);
        AdvertiseData scanResponseData = buildScanResponseData(options);
        AdvertiseSettings advertiseSettings = buildAdvertiseSettings();

        bluetoothLeAdvertiser.startAdvertising(advertiseSettings, advertisementData, scanResponseData, advertiseCallback);

        savedStartAdvertisingCallback = callback;
    }

    @RequiresPermission(android.Manifest.permission.BLUETOOTH_ADVERTISE)
    public void stopAdvertising(@NonNull EmptyCallback callback) {
        BluetoothLeAdvertiser bluetoothLeAdvertiser = bluetoothAdapter.getBluetoothLeAdvertiser();
        bluetoothLeAdvertiser.stopAdvertising(advertiseCallback);
        bluetoothGattServices.clear();
        callback.success();
    }

    private AdvertiseData buildAdvertisementData(@NonNull StartAdvertisingOptions options) {
        AdvertiseData.Builder builder = new AdvertiseData.Builder();
        builder.setIncludeTxPowerLevel(false);
        builder.setIncludeDeviceName(false);
        for (Service service : options.getServices()) {
            builder.addServiceUuid(new ParcelUuid(service.getId()));
        }
        return builder.build();
    }

    private AdvertiseData buildScanResponseData(@NonNull StartAdvertisingOptions options) {
        AdvertiseData.Builder builder = new AdvertiseData.Builder();
        builder.setIncludeDeviceName(true);
        if (options.getManufacturerData() != null) {
            for (Map.Entry<Integer, byte[]> entry : options.getManufacturerData().entrySet()) {
                builder.addManufacturerData(entry.getKey(), entry.getValue());
            }
        }
        return builder.build();
    }

    private AdvertiseSettings buildAdvertiseSettings() {
        AdvertiseSettings.Builder builder = new AdvertiseSettings.Builder();
        builder.setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY);
        builder.setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH);
        builder.setConnectable(true);
        return builder.build();
    }

    private AdvertiseCallback createAdvertiseCallback() {
        return new AdvertiseCallback() {
            @Override
            public void onStartSuccess(AdvertiseSettings settingsInEffect) {
                super.onStartSuccess(settingsInEffect);
                savedStartAdvertisingCallback.success();
            }

            @Override
            public void onStartFailure(int errorCode) {
                super.onStartFailure(errorCode);
                String errorDetails = getAdvertiseErrorMessage(errorCode);
                String errorMessage = BluetoothLowEnergyPlugin.ERROR_START_ADVERTISING_FAILED + " " + errorDetails;
                Exception exception = new Exception(errorMessage);
                Logger.error(BluetoothLowEnergyPlugin.TAG, errorMessage, exception);
                savedStartAdvertisingCallback.error(exception);
            }
        };
    }

    private BluetoothGattServerCallback createBluetoothGattServerCallback() {
        return new BluetoothGattServerCallback() {
            @Override
            public void onConnectionStateChange(BluetoothDevice device, int status, int newState) {
                Logger.debug(BluetoothLowEnergyPlugin.TAG, "onConnectionStateChange: " + device.getAddress() + " " + newState);
                super.onConnectionStateChange(device, status, newState);
                if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    registeredBluetoothDevices.remove(device);
                }
            }

            @Override
            public void onServiceAdded(int status, BluetoothGattService service) {
                super.onServiceAdded(status, service);
            }

            @RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
            @Override
            public void onCharacteristicReadRequest(
                BluetoothDevice device,
                int requestId,
                int offset,
                BluetoothGattCharacteristic characteristic
            ) {
                Logger.debug(BluetoothLowEnergyPlugin.TAG, "onCharacteristicReadRequest: " + characteristic.getUuid());
                super.onCharacteristicReadRequest(device, requestId, offset, characteristic);
                gattServer.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, characteristic.getValue());
            }

            @RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
            @Override
            public void onCharacteristicWriteRequest(
                BluetoothDevice device,
                int requestId,
                BluetoothGattCharacteristic characteristic,
                boolean preparedWrite,
                boolean responseNeeded,
                int offset,
                byte[] value
            ) {
                Logger.debug(BluetoothLowEnergyPlugin.TAG, "onCharacteristicWriteRequest: " + characteristic.getUuid());
                super.onCharacteristicWriteRequest(device, requestId, characteristic, preparedWrite, responseNeeded, offset, value);
                // Notify the listeners
                notifyCharacteristicWriteRequestListener(characteristic, value);
                // Send the response if needed
                if (responseNeeded) {
                    gattServer.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value);
                }
            }

            @Override
            public void onNotificationSent(BluetoothDevice device, int status) {
                Logger.debug(BluetoothLowEnergyPlugin.TAG, "onNotificationSent: " + device.getAddress() + " " + status);
                super.onNotificationSent(device, status);
            }

            @RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
            @Override
            public void onDescriptorWriteRequest(
                BluetoothDevice device,
                int requestId,
                BluetoothGattDescriptor descriptor,
                boolean preparedWrite,
                boolean responseNeeded,
                int offset,
                byte[] value
            ) {
                Logger.debug(BluetoothLowEnergyPlugin.TAG, "onDescriptorWriteRequest: " + descriptor.getUuid());
                super.onDescriptorWriteRequest(device, requestId, descriptor, preparedWrite, responseNeeded, offset, value);
                if (CLIENT_CHARACTERISTIC_CONFIGURATION_UUID.equals(descriptor.getUuid())) {
                    if (Arrays.equals(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE, value)) {
                        registeredBluetoothDevices.add(device);
                    } else if (Arrays.equals(BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE, value)) {
                        registeredBluetoothDevices.remove(device);
                    }

                    if (responseNeeded) {
                        gattServer.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, null);
                    }
                } else {
                    if (responseNeeded) {
                        gattServer.sendResponse(device, requestId, BluetoothGatt.GATT_FAILURE, 0, null);
                    }
                }
            }

            @RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
            @Override
            public void onDescriptorReadRequest(BluetoothDevice device, int requestId, int offset, BluetoothGattDescriptor descriptor) {
                Logger.debug(BluetoothLowEnergyPlugin.TAG, "onDescriptorReadRequest: " + descriptor.getUuid());
                super.onDescriptorReadRequest(device, requestId, offset, descriptor);
                gattServer.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, descriptor.getValue());
            }

            @Override
            public void onExecuteWrite(BluetoothDevice device, int requestId, boolean execute) {
                Logger.debug(BluetoothLowEnergyPlugin.TAG, "onExecuteWrite: " + execute);
                super.onExecuteWrite(device, requestId, execute);
            }
        };
    }

    private BluetoothGattDescriptor createClientCharacteristicConfigurationDescriptor() {
        return new BluetoothGattDescriptor(
            CLIENT_CHARACTERISTIC_CONFIGURATION_UUID,
            BluetoothGattDescriptor.PERMISSION_READ | BluetoothGattDescriptor.PERMISSION_WRITE
        );
    }

    private boolean hasPropertyIndicate(BluetoothGattCharacteristic characteristic) {
        return (characteristic.getProperties() & BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0;
    }

    private boolean hasPropertyNotify(BluetoothGattCharacteristic characteristic) {
        return (characteristic.getProperties() & BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0;
    }

    private void notifyCharacteristicWriteRequestListener(BluetoothGattCharacteristic characteristic, byte[] value) {
        CharacteristicWriteRequestEvent event = new CharacteristicWriteRequestEvent(
            characteristic.getUuid(),
            characteristic.getService().getUuid(),
            value
        );
        service.notifyCharacteristicWriteRequestListener(event);
    }

    @RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
    private void notifyRegisteredBluetoothDevices(BluetoothGattCharacteristic characteristic) {
        boolean confirm = hasPropertyIndicate(characteristic);

        for (BluetoothDevice device : registeredBluetoothDevices) {
            gattServer.notifyCharacteristicChanged(device, characteristic, confirm);
        }
    }

    private String getAdvertiseErrorMessage(int errorCode) {
        switch (errorCode) {
            case AdvertiseCallback.ADVERTISE_FAILED_DATA_TOO_LARGE:
                return "Data too large (error code: " + errorCode + ")";
            case AdvertiseCallback.ADVERTISE_FAILED_TOO_MANY_ADVERTISERS:
                return "Too many advertisers (error code: " + errorCode + ")";
            case AdvertiseCallback.ADVERTISE_FAILED_ALREADY_STARTED:
                return "Already started (error code: " + errorCode + ")";
            case AdvertiseCallback.ADVERTISE_FAILED_INTERNAL_ERROR:
                return "Internal error (error code: " + errorCode + ")";
            case AdvertiseCallback.ADVERTISE_FAILED_FEATURE_UNSUPPORTED:
                return "Feature unsupported (error code: " + errorCode + ")";
            default:
                return "Unknown error (error code: " + errorCode + ")";
        }
    }
}
