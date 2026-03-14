/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTSAPRS_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTSAPRS_REM_EXC_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionSecondAppPopupRequestListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.processor.ISystemStateTransitionSecondAppPopupRequestProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class is responsible for notifying external listeners about status of pressing Power Button
 * or opening door in Timed during Second App Popup Request (Pending || Displayed).
 */
public final class SystemStateTransitionSecondAppPopupRequestSubscription
        implements ISystemStateTransitionSecondAppPopupRequestProcessorListener,
                ISystemStateTransitionSecondAppPopupRequestSubscription {
    private final RemoteCallbackList<ISystemStateTransitionSecondAppPopupRequestListener>
            mCallBackList;

    public SystemStateTransitionSecondAppPopupRequestSubscription(
            RemoteCallbackList<ISystemStateTransitionSecondAppPopupRequestListener> listeners) {
        mCallBackList =
                Objects.requireNonNull(
                        listeners,
                        "ISM. "
                                + "SystemStateTransitionSecondAppPopupRequestSubscription(): listeners is NULL");
    }

    @Override
    public synchronized void notifyPowerButtonPressedOrDoorOpenedInTimed() {
        notifyAllListeners();
    }

    @Override
    public synchronized void subscribeSystemStateTransitionSecondAppPopupRequest(
            ISystemStateTransitionSecondAppPopupRequestListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SSTSAPRS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeSystemStateTransitionSecondAppPopupRequest(
            ISystemStateTransitionSecondAppPopupRequestListener listener) {
        if (listener != null) {
            mCallBackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SSTSAPRS_LISTENER_NULL);
        }
    }

    private void notifyListener(ISystemStateTransitionSecondAppPopupRequestListener listener) {
        try {
            listener.notifyPowerButtonPressedOrDoorOpenedInTimed();
        } catch (RemoteException e) {
            logException(SSTSAPRS_REM_EXC_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners() {
        final int listenersCount = mCallBackList.beginBroadcast();

        try {
            for (int i = 0; i < listenersCount; i++) {
                ISystemStateTransitionSecondAppPopupRequestListener listener =
                        mCallBackList.getBroadcastItem(i);
                notifyListener(listener);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }
}
