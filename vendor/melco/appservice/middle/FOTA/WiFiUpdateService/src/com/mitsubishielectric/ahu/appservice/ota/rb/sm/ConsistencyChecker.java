/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.IVCPUModeListener;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.IVcpuVersionListener;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.VcpuInfoManager;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;

import static com.mitsubishielectric.ahu.appservice.ota.common.cpucom.VcpuInfoManager.VCPU_ACTIVATION_TYPE_OFFICIAL;

public class ConsistencyChecker implements IVcpuVersionListener, IVCPUModeListener {
    private final FOTAStateMachine mStateMachine;
    private final VersionStore mVersionStore;
    private final VcpuInfoManager mVcpuInfoManager;

    public ConsistencyChecker(FOTAStateMachine stateMachine, VersionStore versionStore, VcpuInfoManager vcpuInfoManager) {
        mStateMachine = stateMachine;
        mVersionStore = versionStore;
        mVcpuInfoManager = vcpuInfoManager;
    }

    public void checkVcpuMode() {
        mVcpuInfoManager.vcpuModeRequest(this);
    }

    public void checkLastVersionFilesPresent() {
        boolean isAllFilesNotPresent = !mVersionStore.isSWVersionStored(EEcuType.MCPU) &&
                                    !mVersionStore.isSWVersionStored(EEcuType.VCPU) &&
                                    !mVersionStore.isPackageVersionStored();

        if (isAllFilesNotPresent) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SW_CONSISTENCY_FILES_NOT_PRESENT);
        } else  {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SW_CONSISTENCY_FILES_PRESENT);
        }
    }

    public void checkSwMcpuConsistency() {
        boolean result = mVersionStore.isValidSWVersionFiles(EEcuType.MCPU);

        if (result) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_PASSED);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_FAILED);
        }
    }

    public void checkSwVcpuConsistency() {
        mVcpuInfoManager.vcpuVersionRequest(this);
    }

    @Override
    public void onVersionResolved(VCPUVersion version) {
        boolean isValidActualVcpuVersion = version.compareTo(mVersionStore.restoreSWVersion(EEcuType.VCPU)) == 0;

        if (mVersionStore.isValidSWVersionFiles(EEcuType.VCPU) && isValidActualVcpuVersion) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_PASSED);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_FAILED);
        }
    }

    @Override
    public void onVCPUModeResolved(int mode) {
        if (mode == VCPU_ACTIVATION_TYPE_OFFICIAL) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_VCPU_IN_OFFICIAL_MODE);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_VCPU_IN_PBL_MODE);
        }
    }

    public void checkPackageVersionConsistency() {
        boolean isValidPackageVersionOnVehicleConfPresent = MelcoPL.isValidSizeOfPackageVersion();
        boolean isValidPackageVersionOnVersionStorePresent = mVersionStore.isPackageVersionStored()
                && !mVersionStore.isDefaultPackageVersion();

        if (isValidPackageVersionOnVehicleConfPresent) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CHECK_PASSED);
        } else if (isValidPackageVersionOnVersionStorePresent) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CAN_BE_RECOVERED);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CHECK_FAILED);
        }
    }
}
