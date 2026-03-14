/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor.IACallStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor.IECallStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IEmergencyStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import java.util.Objects;

public final class EmergencyInfotainmentStateProcessor
        implements IECallStatusProcessorListener, IACallStatusProcessorListener {
    private EECallStatus mECallStatus = EECallStatus.OFF;
    private EACallStatus mACallStatus = EACallStatus.OFF;
    private final IInfotainmentStateControl mInfotainmentStateController;
    private final IEmergencyStateListener mEmergencyStateListener;

    public EmergencyInfotainmentStateProcessor(
            IInfotainmentStateControl infotainmentStateController,
            IEmergencyStateListener emergencyStateListener) {
        mInfotainmentStateController =
                Objects.requireNonNull(
                        infotainmentStateController,
                        "ISM. EmergencyInfotainmentStateProcessor: "
                                + "IInfotainmentStateControl parameter is null");
        mEmergencyStateListener =
                Objects.requireNonNull(
                        emergencyStateListener,
                        "ISM. EmergencyInfotainmentStateProcessor: "
                                + "IEmergencyStateListener parameter is null");
    }

    @Override
    public void onACallStatusChanged(EACallStatus status) {
        mACallStatus = status;
        if (status == EACallStatus.ON) {
            processEmergencyState(true);
        } else if (mECallStatus == EECallStatus.LEGISLATIVE_ON
                || mECallStatus == EECallStatus.OFF) {
            processEmergencyState(false);
        }
    }

    @Override
    public void onECallStatusChanged(EECallStatus status) {
        mECallStatus = status;
        if (status == EECallStatus.PRIVATE_ON) {
            processEmergencyState(true);
        } else if (mACallStatus == EACallStatus.OFF) {
            processEmergencyState(false);
        }
    }

    private void processEmergencyState(boolean state) {
        if (state) {
            mInfotainmentStateController.addState(EISState.Emergency);
        } else {
            mInfotainmentStateController.removeState(EISState.Emergency);
        }
        mEmergencyStateListener.onEmergencyStateChanged(state);
    }
}
