/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import java.util.Objects;

/**
 * Implementation of IECallCanceller for AtlMi/PNet architecture
 */
public final class ECallCanceller implements IECallCanceller {
    private final ICallRequestSender mCallRequestSender;

    public ECallCanceller(ICallRequestSender callRequestSender) {
        mCallRequestSender = Objects.requireNonNull(callRequestSender,
                "CallRequestSender can't be null");
    }

    /**
     * Cancels a pending ECall.
     *
     * @return true
     */
    @Override
    public boolean cancelECall() {
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_E_CALL, ECallAction.CANCEL);
        return true;
    }
}
