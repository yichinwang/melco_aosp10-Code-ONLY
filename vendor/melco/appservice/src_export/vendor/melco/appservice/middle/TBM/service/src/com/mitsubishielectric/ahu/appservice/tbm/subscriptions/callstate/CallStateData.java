/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

/**
 * This class is responsible to store ECAllTypes and ECAllStatus in pairs
 */
public final class CallStateData {

    private final ECallType mCallType;
    private final ECallStatus mCallStatus;

    public CallStateData(ECallType callType, ECallStatus callStatus) {
        mCallType = callType;
        mCallStatus = callStatus;
    }

    /**
     * Return call type
     */
    public ECallType getCallType() {
        return mCallType;
    }

    /**
     * Return call status
     */
    public ECallStatus getCallStatus() {
        return mCallStatus;
    }
}
