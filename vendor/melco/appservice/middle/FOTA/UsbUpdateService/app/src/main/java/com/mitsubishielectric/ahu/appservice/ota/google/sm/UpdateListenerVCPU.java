/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;

public class UpdateListenerVCPU implements IUpdateListener {
    private USBAbstractSM mSateMachine;

    public UpdateListenerVCPU(USBAbstractSM sateMachine) {
        mSateMachine = sateMachine;
    }

    @Override
    public void onUpdateProgress(EEcuType type, int percent, int phase) {
        mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_PROGRESS, type.ordinal(), percent);
    }
    @Override
    public void onUpdateProgress(EEcuType type, int percent) {
        mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_PROGRESS, type.ordinal(), percent);
    }
    @Override
    public void onUpdateCompletion(EEcuType type, int phase) {
        mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED, type.ordinal(), phase);
    }
    @Override
    public void onUpdateError(EEcuType type, String message, int code) {
        mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_ERROR, type.ordinal(), code);
    }
}
