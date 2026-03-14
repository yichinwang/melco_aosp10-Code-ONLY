/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHECT_NOTIFY_CALL_STATUS_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * Implementation of IECallTerminator for AtlHi architecture
 */
public final class AtlHiECallTerminator implements IECallTerminator {
    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiECallTerminator(IIpcManagerAdapter ipcManagerAdapter) {
        mIpcManagerAdapter = Objects.requireNonNull(ipcManagerAdapter,
                                                    "IpcManagerAdapter can't be null");
    }

    /**
     * Terminates an ECall after the call is ended.
     * Terminate indicates to the TBM that there will not be any recall. Terminate closes all
     * call sessions when the customer enters declines to start another ECall.
     *
     * @return true if E-Call status is successfully notified to IPC Manager,
     * otherwise return false
     */
    @Override
    public boolean terminateECall() {
        boolean result = true;
        try {
            mIpcManagerAdapter.notifyCallStatus(ECallRequest.CALL_REQUEST_E_CALL,
                    ECallAction.TERMINATE);
        } catch (RemoteException | IllegalStateException e) {
            logException(AHECT_NOTIFY_CALL_STATUS_FAIL, e);
            result = false;
        }
        return result;
    }
}
