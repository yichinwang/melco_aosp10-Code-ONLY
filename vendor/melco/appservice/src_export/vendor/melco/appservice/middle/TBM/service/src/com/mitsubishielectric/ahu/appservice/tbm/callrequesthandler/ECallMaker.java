/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import java.util.Objects;

/**
 * Implementation of IECallMaker for AtlMi/PNet architecture
 */
public final class ECallMaker implements IECallMaker {
    private final ICallRequestSender mCallRequestSender;

    public ECallMaker(ICallRequestSender callRequestSender) {
        mCallRequestSender = Objects.requireNonNull(callRequestSender,
                "CallRequestSender can't be null");
    }

    /**
     * Trigger an ECall or SOS call.
     *
     * @return true
     */
    @Override
    public boolean makeECall() {
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_E_CALL, ECallAction.INIZIATE);
        return true;
    }
}
