/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.listeners;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaCallStateChange;

public final class CallStateListener extends IFcaCallStateChange.Stub {

    private ECallType mCallType = ECallType.TYPE_CALL_SNA;
    private ECallStatus mCallStatus = ECallStatus.STATE_CALL_SNA;

    @Override
    public void onCallStateChanged(ECallType callType, ECallStatus status)
            throws RemoteException {
        mCallType = callType;
        mCallStatus = status;
    }

    public ECallType getCallType() {
        return mCallType;
    }

    public ECallStatus getCallStatus() {
        return mCallStatus;
    }
}
