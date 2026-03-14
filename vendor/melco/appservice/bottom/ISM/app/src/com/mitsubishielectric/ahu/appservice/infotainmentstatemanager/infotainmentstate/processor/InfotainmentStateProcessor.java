/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISP_ADD_INFOTAINMENT_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISP_NEW_INFO_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISP_ON_INFO_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISP_REMOVE_INFOTAINMENT_STATE;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handles notifications from CpuComm and ExternalInputKey to determine InfotainmentState Implements
 * IInfotainmentStateProcessor interface and IExternalInputKeyProcessor interface
 */
public class InfotainmentStateProcessor
        implements IInfotainmentStateControl, IVcpuActivationTypeListener {
    private static final List<EISState> sStatePriorityList =
            Arrays.asList(
                    EISState.Abnormal,
                    EISState.Emergency,
                    EISState.CameraRear,
                    EISState.VcpuUpdate,
                    EISState.OtaLock,
                    EISState.ScreenOff,
                    EISState.AntiTheft,
                    EISState.MMI_OFF,
                    EISState.LoadShed,
                    EISState.Splash,
                    EISState.Default);
    private final List<IInfotainmentStateProcessorListener> mListenerList = new ArrayList<>();
    private final Set<EISState> mActiveStates = new HashSet<>();
    private EISState mLastState = EISState.Default;
    private EVcpuActivationType mVcpuType;

    public synchronized void addListener(IInfotainmentStateProcessorListener listener) {
        mListenerList.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "InfotainmentStateProcessor(): "
                                + "IInfotainmentStateProcessorListener is NULL."));
    }

    @Override
    public synchronized void addState(EISState infotainmentState) {
        if (mVcpuType != EVcpuActivationType.PBL) {
            MLog.i(ISM_FUNCTION_ID, ISP_ADD_INFOTAINMENT_STATE, infotainmentState.toString());
            if (!mActiveStates.contains(infotainmentState)) {
                mActiveStates.add(infotainmentState);
                processUpdates();
            }
        }
    }

    @Override
    public synchronized void removeState(EISState infotainmentState) {
        if (mVcpuType != EVcpuActivationType.PBL) {
            MLog.i(ISM_FUNCTION_ID, ISP_REMOVE_INFOTAINMENT_STATE, infotainmentState.toString());
            if (mActiveStates.contains(infotainmentState)) {
                mActiveStates.remove(infotainmentState);
                processUpdates();
            }
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            mActiveStates.clear();
            mActiveStates.add(EISState.Default);
            addState(EISState.VcpuUpdate);
            processUpdates();
            mVcpuType = vcpuActivationType;
        }
    }

    public static boolean isLessPriorityState(EISState state, EISState currentState) {
        return sStatePriorityList.indexOf(currentState) > sStatePriorityList.indexOf(state);
    }

    private void processUpdates() {
        MLog.i(
                ISM_FUNCTION_ID,
                ISP_ON_INFO_STATE,
                String.join(
                        ", ",
                        mActiveStates.stream().map(Object::toString).collect(Collectors.toList())));
        EISState currentState = getHighestPriorityState(mActiveStates);
        if (currentState != mLastState) {
            MLog.i(ISM_FUNCTION_ID, ISP_NEW_INFO_STATE, currentState.toString());
            mLastState = currentState;
            notifyListeners(currentState);
        }
    }

    private EISState getHighestPriorityState(Set<EISState> states) {
        for (EISState s : sStatePriorityList) {
            if (states.contains(s)) {
                return s;
            }
        }
        return EISState.Default;
    }

    private void notifyListeners(EISState state) {
        if (mListenerList != null) {
            for (IInfotainmentStateProcessorListener listener : mListenerList) {
                listener.onStateChanged(state);
            }
        }
    }
}
