/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

/**
 * This inteface is intended to be used when call state is changed
 */
public interface ICallStateProcessorListener {
    /**
     * This method is called when call status (either calltype or callstate) is changed.
     * @param callType type of a call
     * @param callstate state of a call
     */
    void onCallStateChanged(ECallType callType, ECallStatus callstate);
}
