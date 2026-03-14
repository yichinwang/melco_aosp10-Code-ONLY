/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionFotaUpdateListener;

public class SystemStateTransitionBlockedProxy extends ISystemStateTransitionFotaUpdateListener.Stub {
    private FOTAStateMachine mFOTAStateMachine;

    public SystemStateTransitionBlockedProxy(FOTAStateMachine sm) {
        mFOTAStateMachine = sm;
    }

    @Override
    public void notifyPowerButtonPressedFotaUpdate() {
        mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED);
    }
}
