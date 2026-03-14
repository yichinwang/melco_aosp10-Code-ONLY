/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMGP_ADD_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMGP_ADD_LISTENER_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMGP_ON_GPS_FAIL_STATUS_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * GpsFailProcessor state notifications processor implementation. It's responsibility is to provide
 * internal subscription for changes in GpsFail state notifications from V-Cpu
 */
public final class GpsFailProcessor implements IGpsFailProcessor {

    private List<IGpsFailProcessorListener> mListeners = new ArrayList<>();
    private EFailStatus mCurrentStatus = EFailStatus.DEFAULT;

    /**
     * Gps fail status notifications processor implementation. It's responsibility is to
     * provide internal subscription for changes in Gps fail status notifications from V-Cpu
     */
    @Override
    public void onGpsFail(EFailStatus status) {
        if (status != mCurrentStatus) {
            MLog.i(TBM_FUNCTION_ID, TBMGP_ON_GPS_FAIL_STATUS_CHANGE,
                    String.format("from: %s to %s", mCurrentStatus.toString(), status.toString()));

            mCurrentStatus = status;

            for (IGpsFailProcessorListener listener : mListeners) {
                listener.onGpsFailChanged(mCurrentStatus);
            }
        }
    }

    public void subscribe(IGpsFailProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM.GpsFailProcessor: Invoke subscribe with null ptr");

        if (mListeners.contains(listener)) {
            MLog.w(TBM_FUNCTION_ID, TBMGP_ADD_LISTENER_ERROR, listener.toString());
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMGP_ADD_LISTENER, listener.toString());

            mListeners.add(listener);
            listener.onGpsFailChanged(mCurrentStatus);
        }
    }

}
