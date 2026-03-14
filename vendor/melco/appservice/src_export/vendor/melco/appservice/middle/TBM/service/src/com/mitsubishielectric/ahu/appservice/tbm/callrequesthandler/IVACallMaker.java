/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import java.util.Objects;

/**
 * This class implements processing of MAKE IVA Call Action request.
 */
public final class IVACallMaker implements IIVACallMaker {
    private final ICallRequestSender mCallRequestSender;

    public IVACallMaker(ICallRequestSender callRequestSender) {
        mCallRequestSender = Objects.requireNonNull(callRequestSender,
                "TBM. IVACallMaker. CallRequestSender can't be null");
    }

    @Override
    public boolean makeIVACall() {
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_IVA_CALL,
                ECallAction.INIZIATE);
        return true;
    }
}
