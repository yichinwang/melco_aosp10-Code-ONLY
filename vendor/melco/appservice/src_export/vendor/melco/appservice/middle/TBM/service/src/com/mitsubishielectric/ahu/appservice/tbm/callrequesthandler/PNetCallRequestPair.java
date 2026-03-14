/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;

import java.util.Objects;

public final class PNetCallRequestPair {

    private final ECallRequest mCallRequest;
    private final ECallAction mCallAction;

    public PNetCallRequestPair(ECallRequest callRequest, ECallAction callAction) {
        mCallRequest = callRequest;
        mCallAction = callAction;
    }

    public ECallAction getCallAction() {
        return mCallAction;
    }

    public ECallRequest getCallRequest() {
        return mCallRequest;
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
            PNetCallRequestPair that = (PNetCallRequestPair) obj;
            result = mCallRequest == that.mCallRequest
                    && mCallAction == that.mCallAction;
        }
        return result;
    }

    @Override
    public int hashCode() {
        return Objects.hash(mCallRequest, mCallAction);
    }
}
