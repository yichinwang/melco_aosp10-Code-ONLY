/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.AVS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.AVS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.AVS_REM_CB_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor.IAvailabilityStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Performs subscription logic on availability state. Implements IAvailabilityStateProcessorListener
 * and IAvailabilityStateSubscription.
 */
public class AvailabilityStateSubscription
        implements IAvailabilityStateProcessorListener, IAvailabilityStateSubscription {
    private final RemoteCallbackList<IAvailabilityChangeListener> mCallbackList;

    private final Map<EAvailabilityType, Boolean> mLastAvailabilityTypeMap;

    public AvailabilityStateSubscription(
            RemoteCallbackList<IAvailabilityChangeListener> callbackList) {
        mCallbackList =
                Objects.requireNonNull(
                        callbackList,
                        "ISM. AvailabilityStateSubscription:"
                                + " RemoteCallbackList<IAvailabilityChangeListener> is NULL.");
        mLastAvailabilityTypeMap = new HashMap<>();

        mLastAvailabilityTypeMap.put(EAvailabilityType.BtWifiOnOff, null);
        mLastAvailabilityTypeMap.put(EAvailabilityType.ScreenOnOff, null);
        mLastAvailabilityTypeMap.put(EAvailabilityType.UserOnOff, null);
    }

    @Override
    public synchronized void onStateChanged(EAvailabilityType availabilityType, boolean state) {
        mLastAvailabilityTypeMap.put(availabilityType, state);
        notifyAllListeners(availabilityType, state);
    }

    @Override
    public synchronized void subscribeAvailability(IAvailabilityChangeListener listener) {
        if (null != listener) {
            mCallbackList.register(listener);

            for (EAvailabilityType availabilityType : mLastAvailabilityTypeMap.keySet()) {
                if (mLastAvailabilityTypeMap.get(availabilityType) != null) {
                    notifyListener(
                            listener,
                            availabilityType,
                            mLastAvailabilityTypeMap.get(availabilityType));
                }
            }
        } else {
            MLog.w(ISM_FUNCTION_ID, AVS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeAvailabilityWoNotification(
            IAvailabilityChangeListener listener) {
        if (null != listener) {
            mCallbackList.register(listener);

        } else {
            MLog.w(ISM_FUNCTION_ID, AVS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeAvailability(IAvailabilityChangeListener listener) {
        if (null != listener) {
            mCallbackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, AVS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    @Override
    public synchronized EAvailabilityState getAvailability(EAvailabilityType availabilityType) {
        Boolean lastAvailability = mLastAvailabilityTypeMap.get(availabilityType);
        if (lastAvailability == null) {
            return EAvailabilityState.UNKNOWN;
        } else if (lastAvailability == Boolean.FALSE) {
            return EAvailabilityState.UNAVAILABLE;
        } else {
            return EAvailabilityState.AVAILABLE;
        }
    }

    private void notifyListener(
            IAvailabilityChangeListener listener,
            EAvailabilityType availabilityType,
            boolean state) {
        try {
            listener.onAvailabilityChange(availabilityType, state);
        } catch (RemoteException e) {
            logException(AVS_REM_CB_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(EAvailabilityType availabilityType, boolean state) {
        int listenersCount = mCallbackList.beginBroadcast();
        try {
            for (int index = 0; index < listenersCount; index++) {
                IAvailabilityChangeListener listener = mCallbackList.getBroadcastItem(index);
                notifyListener(listener, availabilityType, state);
            }
        } finally {
            mCallbackList.finishBroadcast();
        }
    }
}
