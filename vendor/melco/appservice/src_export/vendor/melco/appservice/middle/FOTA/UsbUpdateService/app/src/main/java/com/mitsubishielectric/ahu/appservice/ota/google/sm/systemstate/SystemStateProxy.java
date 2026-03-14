/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm.systemstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.USBAbstractSM;

public class SystemStateProxy extends ISystemStateListener.Stub {
    private ESystemState mCurrentState;
    private USBAbstractSM mStateMachine;

    public SystemStateProxy(USBAbstractSM sm) {
        mStateMachine = sm;
    }

    @Override
    public void onSystemStateChange(ESystemState newState) {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.SystemStateProxy, String.valueOf((Object)mCurrentState)  + ", new state " + newState);

        switch (newState) {
            case FULL:
                mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_FULL_ENTER);
                break;
            case STANDBY:
                mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_STANDBY_ENTER);
                break;
            default:
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.SystemStateProxy, "State doesn't require handling: state " + newState);
        }
        mCurrentState = newState;
    }
}
