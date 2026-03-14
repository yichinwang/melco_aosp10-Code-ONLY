/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHCF_NOTIFY_CALL_STATUS_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

public final class AtlHiCallFinalizer implements ICallFinalizer {

    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiCallFinalizer(IIpcManagerAdapter ipcManagerAdapter) {
        mIpcManagerAdapter = ipcManagerAdapter;
    }

    @Override
    public void onCallEnded() {
        try {
            // Two sequential requests are required to ensure correct CallRequest setting
            mIpcManagerAdapter.notifyCallStatus(ECallRequest.CALL_REQUEST_NO_CALL,
                    ECallAction.NO_ACTION);
            mIpcManagerAdapter.notifyCallStatus(ECallRequest.CALL_REQUEST_NO_CALL,
                    ECallAction.NO_ACTION);
        } catch (RemoteException | IllegalStateException e) {
            logException(AHCF_NOTIFY_CALL_STATUS_FAIL, e);
        }
    }
}
