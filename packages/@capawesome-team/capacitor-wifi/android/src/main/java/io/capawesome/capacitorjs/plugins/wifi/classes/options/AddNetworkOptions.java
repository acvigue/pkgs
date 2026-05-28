package io.capawesome.capacitorjs.plugins.wifi.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.wifi.WifiPlugin;

public class AddNetworkOptions {

    @NonNull
    private String ssid;

    @Nullable
    private String password;

    private int securityType;

    private boolean isHiddenSsid;

    public AddNetworkOptions(@NonNull PluginCall call) throws Exception {
        this.ssid = getSsidFromCall(call);
        this.password = call.getString("password");
        this.securityType = call.getInt("securityType", 2);
        this.isHiddenSsid = call.getBoolean("isHiddenSsid", false);
    }

    @NonNull
    public String getSsid() {
        return this.ssid;
    }

    @Nullable
    public String getPassword() {
        return this.password;
    }

    public int getSecurityType() {
        return this.securityType;
    }

    public boolean isHiddenSsid() {
        return this.isHiddenSsid;
    }

    @NonNull
    private String getSsidFromCall(@NonNull PluginCall call) throws Exception {
        String ssid = call.getString("ssid");
        if (ssid == null || ssid.isEmpty()) {
            throw new Exception(WifiPlugin.ERROR_SSID_MISSING);
        }
        return ssid;
    }
}
