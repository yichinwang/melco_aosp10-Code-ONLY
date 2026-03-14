/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import java.util.Objects;

/**
 * This class implements processing of CANCEL IVA Call Action request.
 */
public final class IVACallCanceler implements IIVACallCanceler {
    private final ICallRequestSender mCallRequestSender;

    public IVACallCanceler(ICallRequestSender callRequestSender) {
        mCallRequestSender = Objects.requireNonNull(callRequestSender,
                "TBM. IVACallCanceler. CallRequestSender can't be null");
    }

    @Override
    public boolean cancelIVACall() {
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_IVA_CALL,
                ECallAction.CANCEL);
        return true;
    }
}
