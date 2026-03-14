/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHIVACT_NOTIFY_CALL_STATUS_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;


/**
 * Implementation of IIVACallTerminator for AtlHi architecture
 */
public final class AtlHiIVACallTerminator implements IIVACallTerminator {
    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiIVACallTerminator(IIpcManagerAdapter ipcManagerAdapter){
        mIpcManagerAdapter = Objects.requireNonNull(ipcManagerAdapter,
                "TBM. AtlHiIVACallTerminator. IpcManagerAdapter can't be null");
    }

    @Override
    public boolean terminateIVACall(){
        boolean result = true;
        try{
            mIpcManagerAdapter.notifyCallStatus(ECallRequest.CALL_REQUEST_IVA_CALL,
                    ECallAction.TERMINATE);
        } catch (RemoteException | IllegalArgumentException e) {
            logException(AHIVACT_NOTIFY_CALL_STATUS_FAIL, e);
            result = false;
        }
        return result;
    }
}
