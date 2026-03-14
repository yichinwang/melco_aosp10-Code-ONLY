/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.IInternalVcpuSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;

import java.util.Objects;

/**
 * Implementation of IECallHandlerFactory for AtlHi architecture
 */
public class AtlHiECallHandlerFactory implements IECallHandlerFactory {
    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiECallHandlerFactory(IIpcManagerAdapter ipcManagerAdapter) {
        mIpcManagerAdapter = ipcManagerAdapter;
    }

    @Override
    public IECallMaker createCallMaker() {
        return new AtlHiECallMaker(mIpcManagerAdapter);
    }

    @Override
    public IECallCanceller createCallCanceller() {
        return new AtlHiECallCanceller(mIpcManagerAdapter);
    }

    @Override
    public IECallTerminator createCallTerminator() {
        return new AtlHiECallTerminator(mIpcManagerAdapter);
    }

}
