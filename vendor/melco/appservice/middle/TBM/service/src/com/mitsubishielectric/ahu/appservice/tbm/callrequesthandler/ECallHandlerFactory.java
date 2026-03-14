/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

/**
 * Implementation of IECallHandlerFactory for AtlMi/PNet architecture
 */
public class ECallHandlerFactory implements IECallHandlerFactory {

    private final ICallRequestSender mCallRequestSender;

    public ECallHandlerFactory(ICallRequestSender callRequestSender) {
        mCallRequestSender = callRequestSender;
    }

    @Override
    public IECallMaker createCallMaker() {
        return new ECallMaker(mCallRequestSender);
    }

    @Override
    public IECallCanceller createCallCanceller() {
        return new ECallCanceller(mCallRequestSender);
    }

    @Override
    public IECallTerminator createCallTerminator() {
        return new ECallTerminator(mCallRequestSender);
    }
}
