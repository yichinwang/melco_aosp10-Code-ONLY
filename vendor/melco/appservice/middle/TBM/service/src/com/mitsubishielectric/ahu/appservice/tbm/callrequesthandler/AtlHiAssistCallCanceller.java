/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHACC_NOTIFY_CALL_STATUS_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * Implementation of IAssistCallCanceller for AtlHi architecture
 */
public final class AtlHiAssistCallCanceller implements IAssistCallCanceller {
    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiAssistCallCanceller(IIpcManagerAdapter ipcManagerAdapter) {
        mIpcManagerAdapter = Objects.requireNonNull(ipcManagerAdapter,
                                                    "IpcManagerAdapter can't be null");
    }

    @Override
    public boolean cancelAssistCall(ECallRequest callRequest) {
        try{
            mIpcManagerAdapter.notifyCallStatus(callRequest, ECallAction.CANCEL);
        } catch (RemoteException | IllegalStateException e) {
            logException(AHACC_NOTIFY_CALL_STATUS_FAIL, e);
            return false;
        }
        return true;
    }
}
