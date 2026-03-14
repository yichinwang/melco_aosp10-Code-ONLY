/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VUSS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VUSS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VUSS_REM_CB_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IVcpuUpdateStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.processor.IVcpuUpdateStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class VcpuUpdateStateSubscription
        implements IVcpuUpdateStateSubscription, IVcpuUpdateStateProcessorListener {
    private RemoteCallbackList<IVcpuUpdateStateListener> mCallBackList;
    private EVcpuUpdateState mLastVcpuUpdateState = EVcpuUpdateState.OFF;

    public VcpuUpdateStateSubscription(RemoteCallbackList<IVcpuUpdateStateListener> callbackList) {
        mCallBackList = callbackList;
    }

    @Override
    public synchronized void onVcpuUpdateStateChanged(EVcpuUpdateState vcpuUpdateState) {
        mLastVcpuUpdateState = vcpuUpdateState;
        notifyAllListeners(vcpuUpdateState);
    }

    @Override
    public synchronized EVcpuUpdateState getVcpuUpdateState() {
        return mLastVcpuUpdateState;
    }

    @Override
    public synchronized void subscribeVcpuUpdateState(
            IVcpuUpdateStateListener vcpuUpdateStateListener) {
        if (vcpuUpdateStateListener != null) {
            mCallBackList.register(vcpuUpdateStateListener);
            notifyListener(vcpuUpdateStateListener, mLastVcpuUpdateState);
        } else {
            MLog.w(ISM_FUNCTION_ID, VUSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeVcpuUpdateStateWoNotification(
            IVcpuUpdateStateListener vcpuUpdateStateListener) {
        if (vcpuUpdateStateListener != null) {
            mCallBackList.register(vcpuUpdateStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, VUSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeVcpuUpdateState(
            IVcpuUpdateStateListener vcpuUpdateStateListener) {
        if (vcpuUpdateStateListener != null) {
            mCallBackList.unregister(vcpuUpdateStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, VUSS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    private void notifyListener(IVcpuUpdateStateListener listener, EVcpuUpdateState state) {
        try {
            listener.onVcpuUpdateStateChanged(state);
        } catch (RemoteException e) {
            logException(VUSS_REM_CB_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(EVcpuUpdateState state) {
        int callbackCount = mCallBackList.beginBroadcast();
        try {
            for (int i = 0; i < callbackCount; i++) {
                notifyListener(mCallBackList.getBroadcastItem(i), state);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }
}
