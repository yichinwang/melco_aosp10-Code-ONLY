/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTTFUS_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTTFUS_REM_EXC_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionTbmFotaUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.processor.ISystemStateTransitionTbmFotaUpdateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * Keeps subscribed listeners to power button press notification during TBM FOTA update and notifies
 * subscribed listeners when power button pressed
 */
public final class SystemStateTransitionTbmFotaUpdateSubscription
        implements ISystemStateTransitionTbmFotaUpdateProcessorListener,
                ISystemStateTransitionTbmFotaUpdateSubscription {
    private final RemoteCallbackList<ISystemStateTransitionTbmFotaUpdateListener> mCallBackList;

    public SystemStateTransitionTbmFotaUpdateSubscription(
            RemoteCallbackList<ISystemStateTransitionTbmFotaUpdateListener> listeners) {
        mCallBackList =
                Objects.requireNonNull(
                        listeners,
                        "ISM. "
                                + "SystemStateTransitionTbmFotaUpdateSubscription(): Remote callback list is NULL");
    }

    @Override
    public synchronized void notifyPowerButtonPressedTbmFotaUpdate() {
        notifyAllListeners();
    }

    @Override
    public synchronized void subscribeSystemStateTransitionTbmFotaUpdate(
            ISystemStateTransitionTbmFotaUpdateListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SSTTFUS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeSystemStateTransitionTbmFotaUpdate(
            ISystemStateTransitionTbmFotaUpdateListener listener) {
        if (listener != null) {
            mCallBackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SSTTFUS_LISTENER_NULL);
        }
    }

    private void notifyListener(ISystemStateTransitionTbmFotaUpdateListener listener) {
        try {
            listener.notifyPowerButtonPressedTbmFotaUpdate();
        } catch (RemoteException e) {
            logException(SSTTFUS_REM_EXC_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners() {
        final int listenersCount = mCallBackList.beginBroadcast();

        try {
            for (int i = 0; i < listenersCount; i++) {
                ISystemStateTransitionTbmFotaUpdateListener listener =
                        mCallBackList.getBroadcastItem(i);
                notifyListener(listener);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }
}
