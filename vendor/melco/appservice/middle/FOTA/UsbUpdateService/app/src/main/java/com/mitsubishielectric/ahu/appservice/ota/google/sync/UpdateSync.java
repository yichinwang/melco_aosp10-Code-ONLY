/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.google.sync;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.UpdateSyncRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PartNumberVersion;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.USBAbstractSM;

import java.io.File;
import java.io.IOException;

import static com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl.SLOT_A;
import static com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl.SLOT_B;

public class UpdateSync {
    private USBAbstractSM mStateMachine;
    private UpdateSyncRetryCounter mUpdateSyncRetryCounter;
    private PartNumberVersion mNewMcpuVersion;
    private int mNotActiveSlot;
    // This variable not going to be released as far as A/B sync may be started only once per boot
    private boolean mIsSynchronizationStarted;

    private BootControl mBootService;

    public UpdateSync(USBAbstractSM stateMachine, UpdateSyncRetryCounter updateSyncRetryCounter, BootControl bootControl) {
        mStateMachine = stateMachine;
        mUpdateSyncRetryCounter = updateSyncRetryCounter;
        mBootService = bootControl;
    }

    public boolean isSyncRequired() {
        return !mIsSynchronizationStarted && (!isSlotsVersionEqual() ||
                isSyncRequiredForEqualSlotVersion());
    }

    private boolean isSlotsVersionEqual() {
        PartNumberVersion aVersion = MelcoPL.readSoftwareVersion(MelcoPL.SW_PN_MCPU_A);
        PartNumberVersion bVersion = MelcoPL.readSoftwareVersion(MelcoPL.SW_PN_MCPU_B);

        if ((aVersion.isDefault()) && (bVersion.isDefault())) {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.ABSlotAreDefault);
            return true;
        }

        int currentSlot = mBootService.getCurrentSlot();
        if (currentSlot == SLOT_A) {
            if (aVersion.isDefault()) {
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.SlotADefaultVersion);
                return false;
            } else {
                int compareResult = bVersion.compareTo(aVersion);
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.CompareBWithA, compareResult);
                return (compareResult == 0);
            }
        } else {
            if (bVersion.isDefault()) {
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.SlotBDefaultVersion);
                return false;
            } else {
                int compareResult = aVersion.compareTo(bVersion);
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.CompareAWithB, compareResult);
                return (compareResult == 0);
            }
        }
    }

    /**
     * Check for the condition when sync required for the same A/B slots version.
     * Condition occurs when slots contain same version,
     * SW_UPDATE_STATUS is not set as successful and inactive slot is unbootable
     */
    private boolean isSyncRequiredForEqualSlotVersion() {
        return isSlotsVersionEqual()
                && isLastUpdateUnsuccessful()
                && isInactiveSlotUnbootable();
    }

    private boolean isLastUpdateUnsuccessful() {
        return UpdateStatus.SUCCESSFUL != MelcoPL.getUpdateStatus();
    }

    private boolean isInactiveSlotUnbootable() {
        int inactiveSlot = mBootService.getInactiveSlot();
        return !mBootService.isSlotBootable(inactiveSlot);
    }

    public void synchronize() {
        if (mIsSynchronizationStarted) {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.SynchronizeIgnored);
            return;
        }
        mIsSynchronizationStarted = true;
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.Synchronize);

        createSyncResultFileIfNeeded();

        int currentSlot = mBootService.getCurrentSlot();
        mNotActiveSlot = mBootService.getInactiveSlot();
        mNewMcpuVersion = MelcoPL.readSoftwareVersion(currentSlot == SLOT_A ?
                MelcoPL.SW_PN_MCPU_A : MelcoPL.SW_PN_MCPU_B);
        if (mBootService.isSlotBootable(mNotActiveSlot)) {
            mBootService.setSlotAsUnbootable(mNotActiveSlot);
        }

        UsbOtaLog.d(OtaUsbUpdateLog.LogID.SyncFromToOnVersion, currentSlot, mNotActiveSlot, mNewMcpuVersion.getDisplayableString());

        mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_MCPU_UPDATE_AB_SYNC_START);
    }

    public void finish() {
        if (mIsSynchronizationStarted) {
            if (mNotActiveSlot == SLOT_A) {
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.FinishSyncFromBToA, mNewMcpuVersion.getDisplayableString());
                MelcoPL.writeSoftwareVersion(MelcoPL.SW_PN_MCPU_A, mNewMcpuVersion);
                mBootService.setActiveBootSlot(SLOT_A);
            } else {
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.FinishSyncFromAToB, mNewMcpuVersion.getDisplayableString());
                MelcoPL.writeSoftwareVersion(MelcoPL.SW_PN_MCPU_B, mNewMcpuVersion);
                mBootService.setActiveBootSlot(SLOT_B);
            }
        } else {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.AbstractState,
                    "UpdateSync: Sync was not started, not allowed to switch active slots");
        }
        mUpdateSyncRetryCounter.resetCount();
    }

    private boolean createSyncResultFileIfNeeded() {
        boolean result = false;
        String fileName = "/data/vendor/ota/usbupdateservice/sync_result.txt";
        File file = new File(fileName);
        if (!file.exists()) {
            try {
                result = file.createNewFile();
                file.setWritable(true, false);
                file.setReadable(true, false);
            } catch (IOException e) {
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral,
                        "UpdateSync: Creation of sync result file failed. "
                                + e.toString());
            }
        }

        return result;
    }
}
