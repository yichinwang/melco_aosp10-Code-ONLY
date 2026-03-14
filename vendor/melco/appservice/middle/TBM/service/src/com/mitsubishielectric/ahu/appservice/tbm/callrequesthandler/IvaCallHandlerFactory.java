/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

/**
 * Implementation of IIVACallHandlerFactory for AtlMi/PNet architecture
 */
public final class IvaCallHandlerFactory implements IIVACallHandlerFactory {

    private final ICallRequestSender mCallRequestSender;

    public IvaCallHandlerFactory(ICallRequestSender callRequestSender){
        mCallRequestSender = callRequestSender;
    }

    @Override
    public IIVACallMaker createCallMaker(){
        return new IVACallMaker(mCallRequestSender);
    }

    @Override
    public IIVACallStarter createCallStarter(){
        return new IVACallStarter(mCallRequestSender);
    }

    @Override
    public IIVACallCanceler createCallCanceller(){
        return new IVACallCanceler(mCallRequestSender);
    }

    @Override
    public IIVACallTerminator createCallTerminator(){
        return new IVACallTerminator(mCallRequestSender);
    }
}
