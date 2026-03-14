/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

import java.util.Objects;

public final class CallStatePair {

    private final ECallType mCallType;
    private final ECallStatus mCallStatus;

    public CallStatePair(ECallType callType, ECallStatus callStatus) {
        mCallType = callType;
        mCallStatus = callStatus;
    }

    public ECallStatus getCallStatus() {
        return mCallStatus;
    }

    public ECallType getCallType() {
        return mCallType;
    }

    @Override
    public boolean equals(Object obj) {
        boolean result;
        if (this == obj) {
            result = true;
        } else if (obj == null) {
            result = false;
        } else if (getClass() != obj.getClass()) {
            result = false;
        } else {
            CallStatePair that = (CallStatePair) obj;
            result = mCallType == that.mCallType
                    && mCallStatus == that.mCallStatus;
        }
        return result;
    }

    @Override
    public int hashCode() {
        return Objects.hash(mCallType, mCallStatus);
    }
}
