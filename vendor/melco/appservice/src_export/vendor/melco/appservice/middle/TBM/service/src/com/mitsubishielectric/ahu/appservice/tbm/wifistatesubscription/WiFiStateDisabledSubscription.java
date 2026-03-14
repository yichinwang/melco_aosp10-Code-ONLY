/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatesubscription;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaWiFiStateChange;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFSDS_SUBSCR_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFSDS_UNSUBSCR_LISTENER_FAIL;

/**
 * This class handles requests related to WiFi state in case when WiFi is disabled
 */
public final class WiFiStateDisabledSubscription implements IWiFiStateSubscription {
    @Override
    public boolean subscribe(IFcaWiFiStateChange listener) {
        MLog.i(TBM_FUNCTION_ID, WFSDS_SUBSCR_LISTENER_FAIL);
        return false;
    }

    @Override
    public boolean unsubscribe(IFcaWiFiStateChange listener) {
        MLog.i(TBM_FUNCTION_ID, WFSDS_UNSUBSCR_LISTENER_FAIL);
        return false;
    }

}
