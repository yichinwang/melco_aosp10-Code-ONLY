/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import java.util.Objects;

/**
 * This class implements processing of TERMINATE IVA Call Action request.
 */
public final class IVACallTerminator implements IIVACallTerminator {
    private final ICallRequestSender mCallRequestSender;

    public IVACallTerminator(ICallRequestSender callRequestSender) {
        mCallRequestSender = Objects.requireNonNull(callRequestSender,
                "TBM. IVACallTerminator. CallRequestSender can't be null");
    }

    @Override
    public boolean terminateIVACall() {
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_IVA_CALL,
                ECallAction.TERMINATE);
        return true;
    }
}
