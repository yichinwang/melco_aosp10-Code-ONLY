/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATP_AVAIL_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATP_AVAIL_ON;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATP_NEW_RADIO_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATP_NEW_USER_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.InfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IBtAndWifiNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IUserNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Processes availability type notifications. Implements IBtAndWifiNotificationProcessor,
 * IScreenNotificationProcessor and IUserNotificationProcessor.
 */
public final class AvailabilityTypeProcessor
        implements IBtAndWifiNotificationProcessor,
                IUserNotificationProcessor,
                IInfotainmentStateProcessorListener,
                IVcpuActivationTypeListener {

    private EAvailabilityState mLastBtAndWifiState = EAvailabilityState.UNKNOWN;
    private EAvailabilityState mLastScreenState = EAvailabilityState.UNKNOWN;
    private EAvailabilityState mLastUserState = EAvailabilityState.UNKNOWN;
    private List<IAvailabilityStateProcessorListener> mListenerList = new ArrayList<>();
    private EVcpuActivationType mVcpuType;

    public void addListener(IAvailabilityStateProcessorListener listener) {
        mListenerList.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "AvailabilityTypeProcessor(): "
                                + "IAvailabilityStateProcessorListener is NULL."));
    }

    @Override
    public synchronized void onBtAndWifiNotification(boolean state) {
        if (mVcpuType != EVcpuActivationType.PBL
                && mapBooleanToAvailabilityState(state) != mLastBtAndWifiState) {
            MLog.i(ISM_FUNCTION_ID, ATP_NEW_RADIO_STATE, String.valueOf(state));

            if (mListenerList != null) {
                for (int i = 0; i < mListenerList.size(); i++) {
                    mListenerList.get(i).onStateChanged(EAvailabilityType.BtWifiOnOff, state);
                }
            }
            mLastBtAndWifiState = mapBooleanToAvailabilityState(state);
        }
    }

    @Override
    public synchronized void onUserNotification(boolean state) {
        if (mVcpuType != EVcpuActivationType.PBL
                && mapBooleanToAvailabilityState(state) != mLastUserState) {
            MLog.i(ISM_FUNCTION_ID, ATP_NEW_USER_STATE, String.valueOf(state));
            if (mListenerList != null) {
                for (int i = 0; i < mListenerList.size(); i++) {
                    mListenerList.get(i).onStateChanged(EAvailabilityType.UserOnOff, state);
                }
            }
            mLastUserState = mapBooleanToAvailabilityState(state);
        }
    }

    @Override
    public void onStateChanged(EISState state) {
        if (state == EISState.ScreenOff) {
            if (mLastScreenState != EAvailabilityState.OFF) {
                MLog.i(ISM_FUNCTION_ID, ATP_AVAIL_OFF);

                mLastScreenState = EAvailabilityState.OFF;
                notifyScreenStateChanged(false);
            }
        } else if (mLastScreenState != EAvailabilityState.ON
                && !InfotainmentStateProcessor.isLessPriorityState(state, EISState.ScreenOff)) {
            MLog.i(ISM_FUNCTION_ID, ATP_AVAIL_ON);

            mLastScreenState = EAvailabilityState.ON;
            notifyScreenStateChanged(true);
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            onUserNotification(true);
            onBtAndWifiNotification(false);
            mVcpuType = vcpuActivationType;
        }
    }

    private EAvailabilityState mapBooleanToAvailabilityState(boolean state) {
        if (state) {
            return EAvailabilityState.ON;
        } else {
            return EAvailabilityState.OFF;
        }
    }

    private void notifyScreenStateChanged(boolean state) {
        if (mListenerList != null) {
            for (int i = 0; i < mListenerList.size(); i++) {
                mListenerList.get(i).onStateChanged(EAvailabilityType.ScreenOnOff, state);
            }
        }
    }

    private enum EAvailabilityState {
        UNKNOWN,
        OFF,
        ON
    }
}
