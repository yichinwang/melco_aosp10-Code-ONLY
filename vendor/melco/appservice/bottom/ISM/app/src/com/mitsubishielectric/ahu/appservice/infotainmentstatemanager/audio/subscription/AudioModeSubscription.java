/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.AMS_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.AMS_REM_EXC_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAudioModeChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.processor.IAudioModeProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class AudioModeSubscription implements IAudioModeProcessorListener, IAudioModeSubscription {
    private final RemoteCallbackList<IAudioModeChangeListener> mCallBackList =
            new RemoteCallbackList<>();

    private EAudioMode mLastAudioMode = EAudioMode.Unknown;

    @Override
    public synchronized void onStateChanged(EAudioMode mode) {
        mLastAudioMode = mode;
        notifyAllListeners(mode);
    }

    @Override
    public synchronized void subscribeAudioMode(IAudioModeChangeListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);

            notifyListener(listener, mLastAudioMode);
        } else {
            MLog.w(ISM_FUNCTION_ID, AMS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void subscribeAudioModeWoNotification(IAudioModeChangeListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, AMS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeAudioMode(IAudioModeChangeListener listener) {
        if (listener != null) {
            mCallBackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, AMS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized EAudioMode getAudioMode() {
        return mLastAudioMode;
    }

    private void notifyListener(IAudioModeChangeListener listener, EAudioMode mode) {
        try {
            listener.onAudioModeChange(mode);
        } catch (RemoteException e) {
            logException(AMS_REM_EXC_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(EAudioMode mode) {
        int listenersCount = mCallBackList.beginBroadcast();
        try {
            for (int i = 0; i < listenersCount; ++i) {
                IAudioModeChangeListener listener = mCallBackList.getBroadcastItem(i);
                notifyListener(listener, mode);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }
}
