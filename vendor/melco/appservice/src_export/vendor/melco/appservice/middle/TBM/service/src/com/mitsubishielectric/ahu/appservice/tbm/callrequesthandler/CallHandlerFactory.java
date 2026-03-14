/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.IArchitectureProvider;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import java.util.Objects;

/**
 * Create call handler factories depending on CAN architecture
 */
public final class CallHandlerFactory implements ICallHandlerFactory {

    private final IAssistCallHandlerFactory mAssistCallHandlerFactory;
    private final IECallHandlerFactory mEcallHandlerFactory;
    private final IIVACallHandlerFactory mIVACallHandlerFactory;

    public CallHandlerFactory(IArchitectureProvider architectureProvider,
                              IIpcManagerAdapter ipcManagerAdapter,
                              ICallRequestSender callRequestSender) {
        Objects.requireNonNull(architectureProvider,
                "TBM. ArchitectureProvider parameter is null");
        Objects.requireNonNull(ipcManagerAdapter,
                "TBM. IpcManagerAdapter parameter is null");

        final EArchitectureType architecture = architectureProvider.getArchitecture();
        switch (architecture) {
            case ATL_MI:
            case PNET:
                mAssistCallHandlerFactory = new AssistCallHandlerFactory(callRequestSender);
                mEcallHandlerFactory = new ECallHandlerFactory(callRequestSender);
                mIVACallHandlerFactory = new IvaCallHandlerFactory(callRequestSender);
                break;
            case ATL_HI:
                mAssistCallHandlerFactory = new AtlHiAssistCallHandlerFactory(ipcManagerAdapter);
                mEcallHandlerFactory = new AtlHiECallHandlerFactory(ipcManagerAdapter);
                mIVACallHandlerFactory = new AtlHiIVACallHandlerFactory(ipcManagerAdapter);
                break;
            default:
                mAssistCallHandlerFactory = null;
                mEcallHandlerFactory = null;
                mIVACallHandlerFactory = null;
                break;
        }
    }

    @Override
    public IECallHandlerFactory getECallHandlerFactory() {
        return mEcallHandlerFactory;
    }

    @Override
    public IAssistCallHandlerFactory getAssistCallHandlerFactory() {
        return mAssistCallHandlerFactory;
    }

    @Override
    public IIVACallHandlerFactory getIVACallHandlerFactory() {
        return mIVACallHandlerFactory;
    }
}
