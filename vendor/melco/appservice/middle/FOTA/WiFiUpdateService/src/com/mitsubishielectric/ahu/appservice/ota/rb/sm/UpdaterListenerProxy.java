/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;


public class UpdaterListenerProxy implements IUpdateListener {
    private final FOTAStateMachine mFOTAStateMachine;

    public UpdaterListenerProxy(FOTAStateMachine sm) {
        mFOTAStateMachine = sm;
    }

    @Override
    public void onUpdateProgress(EEcuType type, int percent, int phase) {
        mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS, type.ordinal(), percent);
    }
    @Override
    public void onUpdateProgress(EEcuType type, int percent) {
        mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS, type.ordinal(), percent);
    }
    @Override
    public void onUpdateCompletion(EEcuType type, int phase) {
        mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED, type.ordinal(), phase);
    }
    @Override
    public void onUpdateError(EEcuType type, String message, int code) {
        mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR, type.ordinal(), code);
    }

    @Override
    public void onRollbackProgress(EEcuType type, int percent) {
        mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ROLL_BACK_PROGRESS, type.ordinal(), percent);
    }

    @Override
    public void onRollbackCompletion(EEcuType type, int phase) {
        mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ROLL_BACK_COMPLETED, type.ordinal(), phase);
    }

    @Override
    public void onRollbackError(EEcuType type, String message, int code) {
        mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ROLL_BACK_FAILED, type.ordinal(), code);
    }
}
