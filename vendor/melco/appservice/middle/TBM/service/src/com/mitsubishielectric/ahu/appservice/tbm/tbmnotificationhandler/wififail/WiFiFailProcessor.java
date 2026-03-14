/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMWFP_ADD_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMWFP_ADD_LISTENER_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMWFP_ON_WIFI_FAIL_STATUS_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * WiFiFailProcessor state notifications processor implementation. It's responsibility is to provide
 * internal subscription for changes in WiFiFail state notifications from V-Cpu
 */
public final class WiFiFailProcessor implements IWiFiFailProcessor {

    private List<IWiFiFailProcessorListener> mListeners = new ArrayList<>();
    private EFailStatus mCurrentStatus = EFailStatus.DEFAULT;

    /**
     * WiFi fail status notifications processor implementation. It's responsibility is to
     * provide internal subscription for changes in WiFi fail status notifications from V-Cpu
     */
    @Override
    public void onWiFiFail(EFailStatus status) {
        if (status != mCurrentStatus) {
            MLog.i(TBM_FUNCTION_ID, TBMWFP_ON_WIFI_FAIL_STATUS_CHANGE,
                String.format("from: %s to %s", mCurrentStatus.toString(), status.toString()));

            mCurrentStatus = status;

            for (IWiFiFailProcessorListener listener : mListeners) {
                listener.onWiFiFailChanged(mCurrentStatus);
            }
        }
    }

    public void subscribe(IWiFiFailProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM.WiFiFailProcessor: Invoke subscribe with null ptr");

        if (mListeners.contains(listener)) {
            MLog.w(TBM_FUNCTION_ID, TBMWFP_ADD_LISTENER_ERROR, listener.toString());
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMWFP_ADD_LISTENER, listener.toString());

            mListeners.add(listener);
            listener.onWiFiFailChanged(mCurrentStatus);
        }
    }

}
