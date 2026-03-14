/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTFUS_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTFUS_REM_EXC_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionFotaUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.processor.ISystemStateTransitionFotaUpdateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class is responsible for notifying external listeners about status of pressing Power Button
 * during FOTA update.
 */
public final class SystemStateTransitionFotaUpdateSubscription
        implements ISystemStateTransitionFotaUpdateProcessorListener,
                ISystemStateTransitionFotaUpdateSubscription {
    private final RemoteCallbackList<ISystemStateTransitionFotaUpdateListener> mCallBackList;

    public SystemStateTransitionFotaUpdateSubscription(
            RemoteCallbackList<ISystemStateTransitionFotaUpdateListener> listeners) {
        mCallBackList =
                Objects.requireNonNull(
                        listeners,
                        "ISM. "
                                + "SystemStateTransitionFotaUpdateSubscription(): Remote callback list is NULL");
    }

    @Override
    public synchronized void notifyPowerButtonPressedFotaUpdate() {
        notifyAllListeners();
    }

    @Override
    public synchronized void subscribeSystemStateTransitionFotaUpdate(
            ISystemStateTransitionFotaUpdateListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SSTFUS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeSystemStateTransitionFotaUpdate(
            ISystemStateTransitionFotaUpdateListener listener) {
        if (listener != null) {
            mCallBackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SSTFUS_LISTENER_NULL);
        }
    }

    private void notifyListener(ISystemStateTransitionFotaUpdateListener listener) {
        try {
            listener.notifyPowerButtonPressedFotaUpdate();
        } catch (RemoteException e) {
            logException(SSTFUS_REM_EXC_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners() {
        final int listenersCount = mCallBackList.beginBroadcast();

        try {
            for (int i = 0; i < listenersCount; i++) {
                ISystemStateTransitionFotaUpdateListener listener =
                        mCallBackList.getBroadcastItem(i);
                notifyListener(listener);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }
}
