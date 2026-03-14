/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.soscallstate;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SCSS_NOTIFY_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SCSS_SUBSCRIBE_NULL_CB;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SCSS_UNSUBSCRIBE_NULL_CB;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.ISosCallStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public final class SosCallStateSubscription implements
        ISosCallStateProvider,
        ISosCallStateSubscription,
        ISosCallStateProcessorListener {

    private final RemoteCallbackList<ISosCallStateChange> mListeners;
    private SOSCallType mLastSosCallType = SOSCallType.TYPE_SOSCALL_SNA;
    private SOSCallStatus mLastSosCallStatus = SOSCallStatus.STATE_SOSCALL_SNA;

    public SosCallStateSubscription(RemoteCallbackList<ISosCallStateChange> listeners) {
        mListeners = listeners;
    }

    @Override
    public SOSCallType getSosCallType() {
        return mLastSosCallType;
    }

    @Override
    public SOSCallStatus getSosCallStatus() {
        return mLastSosCallStatus;
    }

    @Override
    public synchronized boolean subscribe(ISosCallStateChange listener) {
        boolean result = false;
        if (listener != null) {
            result = mListeners.register(listener);
            if (result) {
                notifyListener(listener);
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, SCSS_SUBSCRIBE_NULL_CB);
        }
        return result;
    }

    @Override
    public synchronized boolean unsubscribe(ISosCallStateChange listener) {
        boolean result = false;
        if (listener != null) {
            result = mListeners.unregister(listener);
        } else {
            MLog.w(TBM_FUNCTION_ID, SCSS_UNSUBSCRIBE_NULL_CB);
        }
        return result;
    }

    @Override
    public synchronized void onSosCallStateChanged(SOSCallType type, SOSCallStatus status) {
        mLastSosCallType = type;
        mLastSosCallStatus = status;
        notifyAllListeners();
    }

    private void notifyAllListeners() {
        int listenersCount = mListeners.beginBroadcast();
        for (int index = 0; index < listenersCount; index++) {
            ISosCallStateChange listener = mListeners.getBroadcastItem(index);
            notifyListener(listener);
        }
        mListeners.finishBroadcast();
    }

    private void notifyListener(ISosCallStateChange listener) {
        try {
            listener.onSosCallStatusChanged(mLastSosCallType, mLastSosCallStatus);
        } catch (RemoteException e) {
            logException(SCSS_NOTIFY_REMOTE_EXCEPTION, e);
        }
    }
}
