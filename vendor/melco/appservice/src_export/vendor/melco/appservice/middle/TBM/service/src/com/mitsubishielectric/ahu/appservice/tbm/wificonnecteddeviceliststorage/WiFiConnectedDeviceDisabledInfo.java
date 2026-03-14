/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wificonnecteddeviceliststorage;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaDeviceListChange;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFCDDI_GET_WIFI_CONNECTED_DEVICES_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFCDDI_SUBSCR_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFCDDI_UNSUBSCR_LISTENER_FAIL;

/**
 * This class handles requests related to WiFi connected devices in case when WiFi is disabled
 */
public final class WiFiConnectedDeviceDisabledInfo implements IWiFiConnectedDeviceInfo {
    @Override
    public String[] getWifiConnectedDeviceList() {
        MLog.i(TBM_FUNCTION_ID, WFCDDI_GET_WIFI_CONNECTED_DEVICES_FAIL);
        return null;
    }

    @Override
    public boolean subscribe(IFcaDeviceListChange listener) {
        MLog.i(TBM_FUNCTION_ID, WFCDDI_SUBSCR_LISTENER_FAIL);
        return false;
    }

    @Override
    public boolean unsubscribe(IFcaDeviceListChange listener) {
        MLog.i(TBM_FUNCTION_ID, WFCDDI_UNSUBSCR_LISTENER_FAIL);
        return false;
    }
}
