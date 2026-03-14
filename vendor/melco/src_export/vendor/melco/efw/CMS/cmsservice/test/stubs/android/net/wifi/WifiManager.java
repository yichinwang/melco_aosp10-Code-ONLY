/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.net.wifi;

import android.annotation.Nullable;
import android.os.Handler;
import java.util.ArrayList;
import java.util.List;

public class WifiManager {
    public static final String WIFI_STATE_CHANGED_ACTION = "android.net.wifi.WIFI_STATE_CHANGED";
    public static final String WIFI_AP_STATE_CHANGED_ACTION =
            "android.net.wifi.WIFI_AP_STATE_CHANGED";
    public static final String EXTRA_WIFI_AP_STATE = "wifi_state";

    public static final String EXTRA_WIFI_STATE = "wifi_state";
    public static final int ERROR = 0;

    public static final int WIFI_FREQUENCY_BAND_AUTO = 0;
    public static final int WIFI_FREQUENCY_BAND_5GHZ = 1;
    public static final int WIFI_FREQUENCY_BAND_2GHZ = 2;

    public static final int WIFI_STATE_DISABLING = 0;
    public static final int WIFI_STATE_DISABLED = 1;
    public static final int WIFI_STATE_ENABLING = 2;
    public static final int WIFI_STATE_ENABLED = 3;
    public static final int WIFI_STATE_UNKNOWN = 4;

    public static final int WIFI_AP_STATE_DISABLING = 10;
    public static final int WIFI_AP_STATE_DISABLED = 11;
    public static final int WIFI_AP_STATE_ENABLING = 12;
    public static final int WIFI_AP_STATE_ENABLED = 13;
    public static final int WIFI_AP_STATE_FAILED = 14;

    public interface SoftApCallback {
        void onStateChanged(int state, int failureReason);

        void onNumClientsChanged(int numClients);
    }

    public interface SoftApVendorCallback {
        void onConnect(String mac, String txMac);

        void onDisconnect(String mac, String txMac, int reason);
    }

    public interface ActionListener {
        void onSuccess();

        void onFailure(int reason);
    }

    public int getWifiApState() {
        return 0;
    }

    public WifiConfiguration getWifiApConfiguration() {
        return null;
    }

    public boolean setWifiApConfiguration(WifiConfiguration config) {
        return false;
    }

    public boolean stopSoftAp() {
        return false;
    }

    public boolean setWifiEnabled(boolean b) {
        return false;
    }

    public int getWifiState() {
        return 0;
    }

    public void setCountryCode(String countryCode) {}

    public boolean startSoftAp(WifiConfiguration config) {
        return false;
    }

    public boolean isWifiApEnabled() {
        return false;
    }

    public List<WifiDevice> getConnectedStations() {
        return new ArrayList<>();
    }

    public void registerSoftApCallback(SoftApCallback callback, Handler handler) {}

    public void unregisterSoftApCallback(SoftApCallback callback) {}

    public void registerSoftApVendorCallback(SoftApVendorCallback callback, Handler handler) {}

    public void unregisterSoftApVendorCallback(SoftApVendorCallback callback) {}

    public boolean startScan() {
        return false;
    }

    public List<WifiConfiguration> getConfiguredNetworks() {
        return null;
    }

    public List<WifiConfiguration> getPrivilegedConfiguredNetworks() {
        return null;
    }

    public WifiInfo getConnectionInfo() {
        return null;
    }

    public List<ScanResult> getScanResults() {
        return null;
    }

    public void forget(int netId, @Nullable ActionListener listener) {}
}
