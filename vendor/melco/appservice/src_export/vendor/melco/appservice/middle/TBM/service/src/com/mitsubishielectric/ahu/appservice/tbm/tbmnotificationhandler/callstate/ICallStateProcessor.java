/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

/**
 * This interface is intended to be used for receiving notification on call state from V-Cpu
 */
public interface ICallStateProcessor {
    /**
     * This method is called when call status (either calltype or callstate) is changed.
     * @param callType type of a call
     * @param callState state of a call
     */
    void onCallState(ECallType callType, ECallStatus callState);
}
