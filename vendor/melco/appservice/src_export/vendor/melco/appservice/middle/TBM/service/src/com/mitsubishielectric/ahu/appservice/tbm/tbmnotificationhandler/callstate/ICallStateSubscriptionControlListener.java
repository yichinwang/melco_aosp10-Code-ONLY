/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

/**
 * This interface is intended to be used to manage the CallType and CallState
 * notified to external subscribers
 */
public interface ICallStateSubscriptionControlListener {
    /**
     * This method is called when call status (either callType or callState) is changed.
     * @param callType {@link ECallType}
     * @param callState {@link ECallStatus}
     */
    void onCallStateChanged(ECallType callType, ECallStatus callState);
}
