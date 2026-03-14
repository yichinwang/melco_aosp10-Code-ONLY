/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHECC_NOTIFY_CALL_STATUS_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * Implementation of IECallCanceller for AtlHi architecture
 */
public final class AtlHiECallCanceller implements IECallCanceller {
    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiECallCanceller(IIpcManagerAdapter ipcManagerAdapter) {
        mIpcManagerAdapter = Objects.requireNonNull(ipcManagerAdapter,
                                                    "IpcManagerAdapter can't be null");
    }

    /**
     * @return true if call status is successfully notified to IPC Manager,
     * otherwise return false
     */
    @Override
    public boolean cancelECall() {
        boolean result = true;

        try {
            mIpcManagerAdapter.notifyCallStatus(ECallRequest.CALL_REQUEST_E_CALL,
                    ECallAction.CANCEL);
        } catch (RemoteException | IllegalStateException e) {
            logException(AHECC_NOTIFY_CALL_STATUS_FAIL, e);
            result = false;
        }

        return result;
    }

}
