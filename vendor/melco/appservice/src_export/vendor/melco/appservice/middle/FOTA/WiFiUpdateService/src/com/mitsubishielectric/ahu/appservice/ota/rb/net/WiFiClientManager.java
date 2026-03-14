/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.net;

import android.annotation.Nullable;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IActionListener;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CMS_SERVICE;

import java.util.List;

public class WiFiClientManager {
    private final String TAG = getClass().getSimpleName();

    private ConnectionManagementServiceManager mConnectionManagementServiceManager;

    public WiFiClientManager() {
        IBinder cmsBinder = ExtSrvManager.getInstance().getService(CMS_SERVICE);

        if (cmsBinder != null) {
            ConnectionManagementServiceManager.setBinder(cmsBinder);
            mConnectionManagementServiceManager = ConnectionManagementServiceManager.getInstance();
        } else {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.CANT_CONNECT_TO_CMS);
        }
    }

    public void switchWifiToHostMode() {
        int mode = WirelessMode.MODE_WIFI_AP.getMask();
        switchWifiMode(mode);
    }

    public void switchWifiToClientMode() {
        int mode = WirelessMode.MODE_WIFI_STA.getMask();
        switchWifiMode(mode);
    }

    public List<WifiConfiguration> getConfiguredNetworks() {
        return mConnectionManagementServiceManager.getConfiguredNetworks();
    }

    public WifiInfo getConnectionInfo() {
        return mConnectionManagementServiceManager.getConnectionInfo();
    }

    public void forget(int netId, @Nullable IActionListener listener) {
        mConnectionManagementServiceManager.forget(netId, listener);
    }

    private void switchWifiMode(int mode) {
        OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_MODE_SWITCHER, mode);
        if (mConnectionManagementServiceManager != null) {
            mConnectionManagementServiceManager.switchWifiMode(mode, true);
        } else {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.CMS_IS_NULL);
        }
    }
}
