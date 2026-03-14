/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SCTP_CONTAINS_THIS_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * This class responsibility is to provide internal subscription on SOS call state updates.
 */
public final class SosCallStateProcessor implements ISosCallStateProcessor {

    private final List<ISosCallStateProcessorListener> mListeners = new ArrayList<>();
    private SOSCallType mPreviousCallType = SOSCallType.TYPE_SOSCALL_SNA;
    private SOSCallStatus mPreviousCallStatus = SOSCallStatus.STATE_SOSCALL_SNA;

    @Override
    public void onSosCallState(SOSCallType type, SOSCallStatus status) {
        if (type != mPreviousCallType || status != mPreviousCallStatus) {
            for (ISosCallStateProcessorListener listener : mListeners) {
                listener.onSosCallStateChanged(type, status);
            }
            mPreviousCallType = type;
            mPreviousCallStatus = status;
        }
    }

    /**
     * Internal subscription on SosCallType updates
     * @param listener callback to be subscribed to notifications
     */
    public void subscribe(ISosCallStateProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM.SosCallTypeProcessor: callback provided in " +
                "subscription method is null");
        if (!mListeners.contains(listener)) {
            mListeners.add(listener);
            listener.onSosCallStateChanged(mPreviousCallType, mPreviousCallStatus);
        } else {
            MLog.w(TBM_FUNCTION_ID, SCTP_CONTAINS_THIS_LISTENER);
        }
    }
}
