/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.sync.IUpdateSyncListener;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;

public class UpdateListenerMCPU implements IUpdateListener, IUpdateSyncListener {
    private USBAbstractSM mSateMachine;

    public UpdateListenerMCPU(USBAbstractSM sateMachine) {
        mSateMachine = sateMachine;
    }

    @Override
    public void onUpdateProgress(EEcuType type, int percent, int phase) {
        mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_PROGRESS, type.ordinal(), percent);
    }
    @Override
    public void onUpdateProgress(EEcuType type, int percent) {
        mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_PROGRESS, type.ordinal(), percent);
    }
    @Override
    public void onUpdateCompletion(EEcuType type, int phase) {
        mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_COMPLETED, type.ordinal(), phase);
    }
    @Override
    public void onUpdateError(EEcuType type, String message, int code) {
        mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_ERROR, type.ordinal(), code);
    }
    @Override
    public void onSyncFinished(int status) {
        // update_engine/update_status.h UpdateStatus {VERIFYING=4, FINALIZING=5, REPORTING_ERROR_EVENT=7}
        if (status == 4) {
            mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_MCPU_UPDATE_AB_SYNC_HASH_VERIFY_SUCESS,  status, 0);
        } else if (status == 5) {
            mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_MCPU_UPDATE_AB_SYNC_FINISHED,  status, 0);
        } else if (status == 7) {
            mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_MCPU_UPDATE_AB_SYNC_HASH_VERIFY_FAILED,  status, 0);
        } else {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "onSyncFinished: " + status);
        }
    }
}
