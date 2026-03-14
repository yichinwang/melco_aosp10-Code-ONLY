/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EASS_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EASS_REM_EXC_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IEmergencyAudioStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.processor.IEmergencyAudioStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

public final class EmergencyAudioStatusSubscription
        implements IEmergencyAudioStatusProcessorListener, IEmergencyAudioStatusSubscription {
    private final RemoteCallbackList<IEmergencyAudioStatusListener> mCallBackList;

    private EmergencyAudioStatus mLastEmergencyAudioStatus = EmergencyAudioStatus.OFF;

    public EmergencyAudioStatusSubscription(
            RemoteCallbackList<IEmergencyAudioStatusListener> listeners) {
        mCallBackList =
                Objects.requireNonNull(
                        listeners,
                        "ISM. EmergencyAudioStatusSubscription(): Remote callback list is NULL");
    }

    @Override
    public synchronized void onStateChanged(EmergencyAudioStatus status) {
        if (status != mLastEmergencyAudioStatus) {
            mLastEmergencyAudioStatus = status;
            notifyAllListeners(status);
        }
    }

    @Override
    public synchronized void subscribeEmergencyAudioStatus(IEmergencyAudioStatusListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
            notifyListener(listener, mLastEmergencyAudioStatus);
        } else {
            MLog.w(ISM_FUNCTION_ID, EASS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void subscribeEmergencyAudioStatusWoNotification(
            IEmergencyAudioStatusListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, EASS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeEmergencyAudioStatus(
            IEmergencyAudioStatusListener listener) {
        if (listener != null) {
            mCallBackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, EASS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized EmergencyAudioStatus getEmergencyAudioStatus() {
        return mLastEmergencyAudioStatus;
    }

    private void notifyListener(
            IEmergencyAudioStatusListener listener, EmergencyAudioStatus status) {
        try {
            listener.onEmergencyAudioStatusChanged(status);
        } catch (RemoteException e) {
            logException(EASS_REM_EXC_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(EmergencyAudioStatus status) {
        final int listenersCount = mCallBackList.beginBroadcast();

        try {
            for (int i = 0; i < listenersCount; i++) {
                IEmergencyAudioStatusListener listener = mCallBackList.getBroadcastItem(i);
                notifyListener(listener, status);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }
}
