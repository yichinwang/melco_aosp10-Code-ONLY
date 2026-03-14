/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFDSC_GET_WIFI_SSID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFDSC_SET_WIFI_SSID;

/**
 * This class handles requests related to WiFi SSID in case when WiFi is disabled
 */
public final class WiFiDisabledSsidController implements IWiFiSsidControl {
    @Override
    public String getWifiSSID() {
        MLog.i(TBM_FUNCTION_ID, WFDSC_GET_WIFI_SSID);
        return null;
    }

    @Override
    public boolean setWifiSSID(String ssid) {
        MLog.i(TBM_FUNCTION_ID, WFDSC_SET_WIFI_SSID);
        return false;
    }

}
