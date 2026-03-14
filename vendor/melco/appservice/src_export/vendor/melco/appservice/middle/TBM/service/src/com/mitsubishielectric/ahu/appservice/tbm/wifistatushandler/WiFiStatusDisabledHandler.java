/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFSDH_GET_WIFI_STATUS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFSDH_SET_WIFI_ON_OFF;

/**
 * This class handles requests related to WiFi status in case when WiFi is disabled
 */
public final class WiFiStatusDisabledHandler implements IWiFiStatusHandler {
    @Override
    public EWifiStatus getWifiStatus() {
        MLog.i(TBM_FUNCTION_ID, WFSDH_GET_WIFI_STATUS);
        return null;
    }

    @Override
    public boolean setWiFiOnOff(boolean isOn) {
        MLog.i(TBM_FUNCTION_ID, WFSDH_SET_WIFI_ON_OFF);
        return false;
    }

}
