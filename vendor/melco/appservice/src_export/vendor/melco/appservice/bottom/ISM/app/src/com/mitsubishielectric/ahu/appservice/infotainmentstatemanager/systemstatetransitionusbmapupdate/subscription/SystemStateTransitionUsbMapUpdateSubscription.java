/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTFUS_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTFUS_REM_EXC_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionUsbMapUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.processor.ISystemStateTransitionUsbMapUpdateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class is responsible for notifying external listeners about status of pressing Power Button
 * during USB map update.
 */
public final class SystemStateTransitionUsbMapUpdateSubscription
        implements ISystemStateTransitionUsbMapUpdateProcessorListener,
                ISystemStateTransitionUsbMapUpdateSubscription {
    private final RemoteCallbackList<ISystemStateTransitionUsbMapUpdateListener> mCallBackList;

    public SystemStateTransitionUsbMapUpdateSubscription(
            RemoteCallbackList<ISystemStateTransitionUsbMapUpdateListener> listeners) {
        mCallBackList =
                Objects.requireNonNull(
                        listeners,
                        "ISM. "
                                + "SystemStateTransitionUsbMapUpdateSubscription(): Remote callback list is NULL");
    }

    @Override
    public synchronized void notifyPowerButtonPressedUsbMapUpdate() {
        notifyAllListeners();
    }

    @Override
    public synchronized void subscribeSystemStateTransitionUsbMapUpdate(
            ISystemStateTransitionUsbMapUpdateListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SSTFUS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeSystemStateTransitionUsbMapUpdate(
            ISystemStateTransitionUsbMapUpdateListener listener) {
        if (listener != null) {
            mCallBackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SSTFUS_LISTENER_NULL);
        }
    }

    private void notifyListener(ISystemStateTransitionUsbMapUpdateListener listener) {
        try {
            listener.notifyPowerButtonPressedUsbMapUpdate();
        } catch (RemoteException e) {
            logException(SSTFUS_REM_EXC_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners() {
        final int listenersCount = mCallBackList.beginBroadcast();

        try {
            for (int i = 0; i < listenersCount; i++) {
                ISystemStateTransitionUsbMapUpdateListener listener =
                        mCallBackList.getBroadcastItem(i);
                notifyListener(listener);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }
}
