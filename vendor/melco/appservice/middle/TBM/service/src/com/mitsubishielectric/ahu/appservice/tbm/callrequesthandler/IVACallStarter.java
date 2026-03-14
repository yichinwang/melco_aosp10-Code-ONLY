/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import java.util.Objects;

/**
 * This class implements processing of START IVA Call Action request.
 */
public final class IVACallStarter implements IIVACallStarter {
    private final ICallRequestSender mCallRequestSender;

    public IVACallStarter(ICallRequestSender callRequestSender) {
        mCallRequestSender = Objects.requireNonNull(callRequestSender,
                "TBM. IVACallStarter. CallRequestSender can't be null");
    }

    @Override
    public boolean startIVACall() {
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_IVA_CALL,
                ECallAction.START);
        return true;
    }
}
