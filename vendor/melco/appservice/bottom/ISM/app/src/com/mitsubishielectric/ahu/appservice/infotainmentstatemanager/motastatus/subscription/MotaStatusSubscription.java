/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.MSS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.MSS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.MSS_REM_CB_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IMotaUpdateStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor.IMotaStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

public final class MotaStatusSubscription
        implements IMotaStatusProcessorListener, IMotaUpdateSubscription {
    private RemoteCallbackList<IMotaUpdateStatusListener> mListeners;
    private EMotaUpdateStatus mLastMotaStatus = EMotaUpdateStatus.NOT_AVAILABLE;

    public MotaStatusSubscription(RemoteCallbackList<IMotaUpdateStatusListener> listeners) {
        mListeners =
                Objects.requireNonNull(
                        listeners, "ISM. MotaStatusSubscription: " + "RemoteCallbackList is NULL.");
    }

    @Override
    public synchronized void onMotaStatusChanged(EMotaUpdateStatus status) {
        mLastMotaStatus = status;
        notifyAllListeners(status);
    }

    @Override
    public synchronized void subscribeMotaStatus(
            IMotaUpdateStatusListener motaUpdateStatusListener) {
        if (motaUpdateStatusListener != null) {
            mListeners.register(motaUpdateStatusListener);
            notifyListener(motaUpdateStatusListener, mLastMotaStatus);
        } else {
            MLog.w(ISM_FUNCTION_ID, MSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeMotaStatusWoNotification(
            IMotaUpdateStatusListener motaUpdateStatusListener) {
        if (motaUpdateStatusListener != null) {
            mListeners.register(motaUpdateStatusListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, MSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeMotaStatus(
            IMotaUpdateStatusListener motaUpdateStatusListener) {
        if (motaUpdateStatusListener != null) {
            mListeners.unregister(motaUpdateStatusListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, MSS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    @Override
    public synchronized EMotaUpdateStatus getMotaLastStatus() {
        return mLastMotaStatus;
    }

    private void notifyAllListeners(EMotaUpdateStatus status) {
        int callbackCount = mListeners.beginBroadcast();
        try {
            for (int i = 0; i < callbackCount; i++) {
                notifyListener(mListeners.getBroadcastItem(i), status);
            }
        } finally {
            mListeners.finishBroadcast();
        }
    }

    private void notifyListener(IMotaUpdateStatusListener listener, EMotaUpdateStatus state) {
        try {
            listener.onMotaStatusChanged(state);
        } catch (RemoteException e) {
            logException(MSS_REM_CB_CALL_FAIL, e);
        }
    }
}
