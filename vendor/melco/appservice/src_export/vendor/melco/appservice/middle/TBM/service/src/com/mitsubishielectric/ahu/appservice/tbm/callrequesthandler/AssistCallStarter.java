/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import java.util.Objects;

public final class AssistCallStarter implements IAssistCallStarter {
    private final ICallRequestSender mCallRequestSender;

    public AssistCallStarter(ICallRequestSender callRequestSender) {
        mCallRequestSender = Objects.requireNonNull(callRequestSender,
                                                    "CallRequestSender can't be null");
    }

    @Override
    public boolean startAssistCall(ECallRequest callRequest) {
        mCallRequestSender.sendCallRequest(callRequest, ECallAction.START);
        return true;
    }
}
