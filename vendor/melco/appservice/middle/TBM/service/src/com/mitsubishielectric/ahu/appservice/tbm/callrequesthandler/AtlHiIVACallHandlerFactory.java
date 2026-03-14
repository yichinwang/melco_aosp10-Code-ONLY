/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

/**
 * Implementation of IIVACallHandlerFactory for AtlHi architecture
 */
public final class AtlHiIVACallHandlerFactory implements IIVACallHandlerFactory {
    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiIVACallHandlerFactory(IIpcManagerAdapter ipcManagerAdapter) {
        mIpcManagerAdapter = ipcManagerAdapter;
    }

    @Override
    public IIVACallMaker createCallMaker() {
        return new AtlHiIVACallMaker(mIpcManagerAdapter);
    }

    @Override
    public IIVACallStarter createCallStarter() {
        return new AtlHiIVACallStarter(mIpcManagerAdapter);
    }

    @Override
    public IIVACallCanceler createCallCanceller() {
        return new AtlHiIVACallCanceler(mIpcManagerAdapter);
    }

    @Override
    public IIVACallTerminator createCallTerminator() {
        return new AtlHiIVACallTerminator(mIpcManagerAdapter);
    }
}
