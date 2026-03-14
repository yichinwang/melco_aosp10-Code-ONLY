/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VUSP_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VUSP_NOTIF_STATE_OK;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IVcpuUpdateStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;
import java.util.Objects;

/** Notifies listeners about V-CPU update state change */
public final class VcpuUpdateStateProcessor
        implements IVcpuUpdateStateProcessor, IVcpuActivationTypeListener {
    private final List<IVcpuUpdateStateProcessorListener> mListeners;
    private EVcpuUpdateState mState = EVcpuUpdateState.OFF;
    private EVcpuActivationType mVcpuType;

    public VcpuUpdateStateProcessor(List<IVcpuUpdateStateProcessorListener> listeners) {
        mListeners =
                Objects.requireNonNull(
                        listeners, "VcpuUpdateStateProcessor: list of listeners is null");
        if (listeners.contains(null)) {
            throw new NullPointerException(
                    "VcpuUpdateStateProcessor: " + "list of listeners contains null");
        }
    }

    @Override
    public synchronized void onVcpuUpdateStateNotification(EVcpuUpdateState state) {
        if (mVcpuType != EVcpuActivationType.PBL && state != mState) {
            mState = state;

            for (IVcpuUpdateStateProcessorListener listener : mListeners) {
                try {
                    listener.onVcpuUpdateStateChanged(state);
                } catch (Exception e) {
                    logException(VUSP_NOTIF_LISTENER_FAIL, e);
                }
            }
            MLog.i(ISM_FUNCTION_ID, VUSP_NOTIF_STATE_OK, state.toString());
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            onVcpuUpdateStateNotification(EVcpuUpdateState.ON);
            mVcpuType = vcpuActivationType;
        }
    }
}
