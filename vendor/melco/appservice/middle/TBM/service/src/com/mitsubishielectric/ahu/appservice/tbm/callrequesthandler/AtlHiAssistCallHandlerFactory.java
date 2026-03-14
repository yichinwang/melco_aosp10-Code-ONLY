/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

/**
 * Implementation of IAssistCallHandlerFactory for AtlHi architecture
 */
public class AtlHiAssistCallHandlerFactory implements IAssistCallHandlerFactory {
    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiAssistCallHandlerFactory(IIpcManagerAdapter ipcManagerAdapter) {
        mIpcManagerAdapter = ipcManagerAdapter;
    }

    @Override
    public IAssistCallMaker createCallMaker() {
        return new AtlHiAssistCallMaker(mIpcManagerAdapter);
    }

    @Override
    public IAssistCallStarter createCallStarter() {
        return new AtlHiAssistCallStarter(mIpcManagerAdapter);
    }

    @Override
    public IAssistCallCanceller createCallCanceller() {
        return new AtlHiAssistCallCanceller(mIpcManagerAdapter);
    }

    @Override
    public IAssistCallTerminator createCallTerminator() {
        return new AtlHiAssistCallTerminator(mIpcManagerAdapter);
    }

}
