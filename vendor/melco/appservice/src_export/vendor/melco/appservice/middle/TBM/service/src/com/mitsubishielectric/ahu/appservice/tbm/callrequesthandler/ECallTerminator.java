/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import java.util.Objects;

/**
 * Implementation of IECallTerminator for AtlMi/PNet architecture
 */
public final class ECallTerminator implements IECallTerminator {

    private final ICallRequestSender mCallRequestSender;

    public ECallTerminator(ICallRequestSender callRequestSender) {
        mCallRequestSender = Objects.requireNonNull(callRequestSender,
                "CallRequestSender can't be null");
    }

    /**
     * Terminates an ECall after the call is ended.
     * Terminate indicates to the TBM that there will not be any recall. Terminate closes all
     * call sessions when the customer enters declines to start another ECall.
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     *
     * @return true
     */
    @Override
    public boolean terminateECall() {
        mCallRequestSender.sendCallRequest(ECallRequest.CALL_REQUEST_E_CALL, ECallAction.TERMINATE);
        return true;
    }
}
