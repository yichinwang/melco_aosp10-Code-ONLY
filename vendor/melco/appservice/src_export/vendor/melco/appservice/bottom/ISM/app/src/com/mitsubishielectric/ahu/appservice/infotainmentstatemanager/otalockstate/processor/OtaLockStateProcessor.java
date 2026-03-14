/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLSP_NEW_CONFIG_OTA_LOCK_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLSP_NEW_OTA_LOCK_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLSP_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IOtaLockConfigStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IOtaLockStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/** Notifies listeners about OTA lock state change */
public final class OtaLockStateProcessor
        implements IOtaLockStateProcessor,
                IOtaLockConfigStateProcessor,
                IVcpuActivationTypeListener {
    private final List<IOtaLockStateProcessorListener> mListeners;

    private EOtaLockState mState = EOtaLockState.OFF;
    private boolean mIgnoreConfigValue;
    private EVcpuActivationType mVcpuType;

    public OtaLockStateProcessor(List<IOtaLockStateProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "OtaLockStateProcessor: " + "list of listeners contains null");
        }
    }

    @Override
    public synchronized void onOtaLockConfigProviderNotification(EOtaLockState state) {
        if (!mIgnoreConfigValue) {
            MLog.i(ISM_FUNCTION_ID, OLSP_NEW_CONFIG_OTA_LOCK_STATE, state.toString());
            mState = state;
            notifyOtaLockState(state);
        }
    }

    @Override
    public synchronized void onOtaLockStateNotification(EOtaLockState state) {
        mIgnoreConfigValue = true;
        if (mVcpuType != EVcpuActivationType.PBL && state != mState) {
            MLog.i(ISM_FUNCTION_ID, OLSP_NEW_OTA_LOCK_STATE, state.toString());
            mState = state;
            notifyOtaLockState(state);
        }
    }

    private void notifyOtaLockState(EOtaLockState state) {
        for (IOtaLockStateProcessorListener listener : mListeners) {
            try {
                listener.onOtaLockStateChanged(state);
            } catch (Exception e) {
                logException(OLSP_NOTIF_LISTENER_FAIL, e);
            }
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            onOtaLockStateNotification(EOtaLockState.OFF);
            mVcpuType = vcpuActivationType;
        }
    }
}
