/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

public final class CallFinalizer implements ICallFinalizer {

    private final ICallRequestSender mCallRequestSender;

    public CallFinalizer(ICallRequestSender callRequestSender) {
        mCallRequestSender = callRequestSender;
    }

    @Override
    public void onCallEnded() {
        mCallRequestSender.sendCallRequest(
                ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.NO_ACTION);
    }
}
