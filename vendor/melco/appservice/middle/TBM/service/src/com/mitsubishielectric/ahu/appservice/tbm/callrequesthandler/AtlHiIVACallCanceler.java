/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHIVACC_NOTIFY_CALL_STATUS_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * This class implements processing of CANCEL IVA Call Action request for AtlHi architecture
 */
public final class AtlHiIVACallCanceler implements IIVACallCanceler {
    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiIVACallCanceler(IIpcManagerAdapter ipcManagerAdapter) {
        mIpcManagerAdapter = Objects.requireNonNull(ipcManagerAdapter,
                "TBM. AtlHiIVACallCanceler. IpcManagerAdapter can't be null");
    }

    @Override
    public boolean cancelIVACall() {
        boolean result = true;
        try {
            mIpcManagerAdapter.notifyCallStatus(ECallRequest.CALL_REQUEST_IVA_CALL,
                    ECallAction.CANCEL);
        } catch (RemoteException | IllegalArgumentException e) {
            logException(AHIVACC_NOTIFY_CALL_STATUS_FAIL, e);
            result = false;
        }
        return result;
    }
}
