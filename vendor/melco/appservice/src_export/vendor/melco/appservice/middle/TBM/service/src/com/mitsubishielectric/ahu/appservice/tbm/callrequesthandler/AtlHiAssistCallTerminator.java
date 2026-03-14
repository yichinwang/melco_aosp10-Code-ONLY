/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHACT_NOTIFY_CALL_STATUS_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * Implementation of IAssistCallTerminator for AtlHi architecture
 */
public final class AtlHiAssistCallTerminator implements IAssistCallTerminator {
    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiAssistCallTerminator(IIpcManagerAdapter ipcManagerAdapter) {
        mIpcManagerAdapter = Objects.requireNonNull(ipcManagerAdapter,
                                                    "IpcManagerAdapter can't be null");
    }

    @Override
    public boolean terminateAssistCall(ECallRequest callRequest) {
        try{
            mIpcManagerAdapter.notifyCallStatus(callRequest, ECallAction.TERMINATE);
        } catch (RemoteException | IllegalStateException e) {
            logException(AHACT_NOTIFY_CALL_STATUS_FAIL, e);
            return false;
        }
        return true;
    }
}
