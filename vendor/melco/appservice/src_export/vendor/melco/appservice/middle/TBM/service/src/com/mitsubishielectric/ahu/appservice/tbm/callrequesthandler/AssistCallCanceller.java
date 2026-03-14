/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import java.util.Objects;

public final class AssistCallCanceller implements IAssistCallCanceller {
    private final ICallRequestSender mCallRequestSender;

    public AssistCallCanceller(ICallRequestSender callRequestSender) {
        mCallRequestSender = Objects.requireNonNull(callRequestSender,
                                                    "CallRequestSender can't be null");
    }

    @Override
    public boolean cancelAssistCall(ECallRequest callRequest) {
        mCallRequestSender.sendCallRequest(callRequest, ECallAction.CANCEL);
        return true;
    }
}
