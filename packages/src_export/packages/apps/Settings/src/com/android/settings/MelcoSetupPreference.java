package com.android.settings;

import android.content.Context;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.SystemProperties;
import android.provider.Settings;
import androidx.preference.SwitchPreference;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.Preference.OnPreferenceClickListener;
import android.text.format.Formatter;

import com.android.internal.logging.nano.MetricsProto.MetricsEvent;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;

import static android.content.Context.WIFI_SERVICE;
import static android.content.Context.BIND_AUTO_CREATE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.FIREWALL_SERVICE;

public class MelcoSetupPreference extends SettingsPreferenceFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String TAG = MelcoSetupPreference.class.getSimpleName();

    private SwitchPreference mAdbOverTcpIp;
    private EditTextPreference mEditAdbTcpIpPort;

    private int mAdbTcpIpPort;

    public final static String PERSIST_RO_VENDOR_BUILD_PRODUCT = "ro.vendor.build.product";

    private final static String PROP_ENABLE_ADB_OVER_TCP_IP = "persist.adb.over.tcp.ip";
    private final static String PERSIST_PROP_ADB_TCP_PORT = "persist.service.adb.tcp.port";

    private final static int DEFAULT_ADB_TCP_IP_PORT = 5555;

    private FirewallServiceManager mFirewallServiceManager = null;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        addPreferencesFromResource(R.xml.melco_settings);

        // Check if this is PROD signed.
        final boolean roVendorBuildProduct = SystemProperties.getBoolean(PERSIST_RO_VENDOR_BUILD_PRODUCT, false);
        // Setup port setting

        mEditAdbTcpIpPort = (EditTextPreference) findPreference("value_adb_over_tcp_ip");

        mAdbTcpIpPort = SystemProperties.getInt(PERSIST_PROP_ADB_TCP_PORT, DEFAULT_ADB_TCP_IP_PORT);
        final String summary = getString(R.string.settings_dev_option_current_port, mAdbTcpIpPort);

        mEditAdbTcpIpPort.setSummary(summary);
        mEditAdbTcpIpPort.setText(String.valueOf(mAdbTcpIpPort));

        mEditAdbTcpIpPort.setOnPreferenceChangeListener(this);

        // Setup ADB over TCP/IP setting

        mAdbOverTcpIp = (SwitchPreference) findPreference("enable_adb_over_tcp_ip");

        final boolean adbOverTcpEnabled = getAdbOverTcpIpEnabled() && !roVendorBuildProduct;

        mAdbOverTcpIp.setChecked(adbOverTcpEnabled);
        mAdbOverTcpIp.setEnabled(!roVendorBuildProduct);
        mEditAdbTcpIpPort.setEnabled(!roVendorBuildProduct);
        connectToEsm();

        if (adbOverTcpEnabled) {
            if (!getAdbEnabled()) {
                setAdbEnabled(true);
            }
        }

        updateWiFiIp();

        mAdbOverTcpIp.setOnPreferenceChangeListener(this);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object objValue) {
        final Context context = getContext();

        if (preference == mAdbOverTcpIp) {
            processAdbOverTcpIpPref((Boolean) objValue);
        } else if (preference == mEditAdbTcpIpPort) {
            processAdbTcpIpPortPref((String) objValue);
        }

        return true;
    }

    private void processAdbOverTcpIpPref(boolean enabled) {
        setAdbOverTcpIpEnabled(enabled);
    }

    private void processAdbTcpIpPortPref(String port) {
        final int oldPort = mAdbTcpIpPort;

        try {
            mAdbTcpIpPort = Integer.parseInt(port);
        } catch (NumberFormatException e) { }

        if (oldPort == mAdbTcpIpPort) {
            return;
        }

        if (getAdbOverTcpIpEnabled()) {
            setAdbOverTcpIpEnabled(true); // this will just restart adbd with new port
        }

        mEditAdbTcpIpPort.setSummary(getString(R.string.settings_dev_option_current_port, mAdbTcpIpPort));
    }

    private boolean getAdbEnabled() {
        return Settings.Secure.getInt(getContext().getContentResolver(),
                Settings.Global.ADB_ENABLED, 0) == 1;
    }

    private void setAdbEnabled(boolean enabled) {
        final int adbEnabled = enabled ? 1 : 0;
        Settings.Global.putInt(getContext().getContentResolver(),
                Settings.Global.ADB_ENABLED, adbEnabled);
    }

    private void restartAdb() {
        final String PROP_RESTART_ADBD = "service.adb.restart";
        SystemProperties.set(PROP_RESTART_ADBD, String.valueOf(true));
    }

    private boolean getAdbOverTcpIpEnabled() {
        return SystemProperties.getBoolean(PROP_ENABLE_ADB_OVER_TCP_IP, false);
    }

    private void setAdbOverTcpIpEnabled(boolean enabled) {
        if (enabled) {
            if (!getAdbEnabled()) {
                setAdbEnabled(true);
            }
        }

        firewallPin(enabled);

        SystemProperties.set(PERSIST_PROP_ADB_TCP_PORT, String.valueOf(mAdbTcpIpPort));
        SystemProperties.set(PROP_ENABLE_ADB_OVER_TCP_IP, String.valueOf(enabled));

        restartAdb();

        updateWiFiIp();
    }

    private void updateWiFiIp() {
        final String KEY_CURRENT_IP_WI_FI = "current_ip_wi_fi";

        final WifiManager wifiMgr = (WifiManager) getContext().getSystemService(WIFI_SERVICE);
        final WifiInfo wifiInfo = wifiMgr.getConnectionInfo();
        final int ip = wifiInfo.getIpAddress();
        final String ipAddress = Formatter.formatIpAddress(ip);

        final Preference currentIP = findPreference(KEY_CURRENT_IP_WI_FI);
        currentIP.setSummary(ipAddress);
    }


    @Override
    public int getMetricsCategory() {
        return MetricsEvent.DISPLAY;
    }

    private void connectToEsm() {
        final Intent intent = new Intent();
        intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);

        final ServiceConnection serviceConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder binder) {
                if (binder == null) {
                    Log.e(TAG, "ESM binder is null!");
                    return;
                }
                ExtSrvManager.setBinder(binder);
                connectToFirewallService();
                firewallPin(getAdbOverTcpIpEnabled());
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
            }
        };
        getContext().bindService(intent, serviceConnection, BIND_AUTO_CREATE);
    }

    private void connectToFirewallService() {
        final IBinder binder = ExtSrvManager.getInstance().getService(Const.FIREWALL_SERVICE);
        if (binder == null) {
            Log.e(TAG, "FirewallService binder is null!");
            return;
        }
        FirewallServiceManager.setBinder(binder);

        mFirewallServiceManager = FirewallServiceManager.getInstance();
    }


    private void firewallPin(boolean pin) {
        if (mFirewallServiceManager == null) {
            Log.e(TAG, "Not connected to FirewallService!");
            return;
        }

        final String ruleName = FirewallServiceManager.RULE_ADB_OVER_WIFI;
        final String interfaceName = "wlan1";
        try {
            if (pin) {
                final Map<Integer, String> fwParams = new HashMap<>();
                fwParams.put(FirewallServiceManager.PARAM_DST_PORT, Integer.toString(mAdbTcpIpPort));
                fwParams.put(FirewallServiceManager.PARAM_IN_INTERFACE, interfaceName);
                final int result = mFirewallServiceManager.pinRuleset(ruleName, fwParams);
            } else {
                final int result = mFirewallServiceManager.unpinRuleset(ruleName);
            }
        } catch (RemoteException e) {
            Log.e(TAG, "firewallPin: ", e);
        }
    }

}
