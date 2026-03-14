/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSP_NEW_SYS_STATE;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateNewNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Processes notifications on SystemState and calls listeners which implement
 * ISystemStateProcessorListener interface. Implements ISystemStateNewNotificationProcessor.
 */
public final class SystemStateNotificationProcessor
        implements ISystemStateNewNotificationProcessor, IVcpuActivationTypeListener {

    private ESystemState mLastSystemState = null;
    private List<ISystemStateProcessorListener> mListenerList = new ArrayList<>();
    private EVcpuActivationType mVcpuType;

    public void addListener(ISystemStateProcessorListener listener) {
        mListenerList.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "SystemStateNotificationProcessor(): "
                                + "ISystemStateProcessorListener is NULL."));
    }

    @Override
    public synchronized void onSystemStateNewNotification(ESystemState state) {
        if (mVcpuType != EVcpuActivationType.PBL && mLastSystemState != state) {
            MLog.i(ISM_FUNCTION_ID, SSP_NEW_SYS_STATE, state.toString());

            for (int i = 0; i < mListenerList.size(); i++) {
                mListenerList.get(i).onStateChanged(state);
            }

            mLastSystemState = state;
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            onSystemStateNewNotification(ESystemState.TIMED);
            mVcpuType = vcpuActivationType;
        }
    }
}
