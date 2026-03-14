/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHECM_NOTIFY_CALL_STATUS_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

import java.util.Objects;

/**
 * Implementation of IECallMaker for AtlHi architecture
 */
public final class AtlHiECallMaker implements IECallMaker {
    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiECallMaker(IIpcManagerAdapter ipcManagerAdapter) {
        mIpcManagerAdapter = Objects.requireNonNull(ipcManagerAdapter,
                                                    "IpcManagerAdapter can't be null");
    }

    /**
     * Trigger an ECall or SOS call.
     *
     * @return true if E-Call status is successfully notified to IPC Manager,
     * otherwise return false
     */
    @Override
    public boolean makeECall() {
        boolean result = true;
        try {
            mIpcManagerAdapter.notifyCallStatus(ECallRequest.CALL_REQUEST_E_CALL,
                    ECallAction.INIZIATE);
        } catch (RemoteException | IllegalStateException e) {
            logException(AHECM_NOTIFY_CALL_STATUS_FAIL, e);
            result = false;
        }
        return result;
    }
}
