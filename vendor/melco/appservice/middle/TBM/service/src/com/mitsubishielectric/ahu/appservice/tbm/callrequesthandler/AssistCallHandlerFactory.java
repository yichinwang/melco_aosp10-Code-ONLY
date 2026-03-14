/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

/**
 * Implementation of IAssistCallHandlerFactory for AtlMi/PNet architecture
 */
public class AssistCallHandlerFactory implements IAssistCallHandlerFactory {

    private final ICallRequestSender mCallRequestSender;

    public AssistCallHandlerFactory(ICallRequestSender callRequestSender) {
        mCallRequestSender = callRequestSender;
    }

    @Override
    public IAssistCallMaker createCallMaker() {
        return new AssistCallMaker(mCallRequestSender);
    }

    @Override
    public IAssistCallStarter createCallStarter() {
        return new AssistCallStarter(mCallRequestSender);
    }

    @Override
    public IAssistCallCanceller createCallCanceller() {
        return new AssistCallCanceller(mCallRequestSender);
    }

    @Override
    public IAssistCallTerminator createCallTerminator() {
        return new AssistCallTerminator(mCallRequestSender);
    }
}
