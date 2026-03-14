/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFDPH_GET_PASSWORD;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFDPH_SET_PASSWORD;

/**
 * This class handles requests related to WiFi password in case when WiFi is disabled
 */
public final class WiFiDisabledPasswordHandler implements IWiFiPasswordHandler {
    @Override
    public String getPassword() {
        MLog.i(TBM_FUNCTION_ID, WFDPH_GET_PASSWORD);
        return null;
    }

    @Override
    public boolean setPassword(String password) {
        MLog.i(TBM_FUNCTION_ID, WFDPH_SET_PASSWORD);
        return false;
    }

    @Override
    public void resetPassword() {
        // Wi-Fi functions are disabled, no need to handle it.
    }
}
