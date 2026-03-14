/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import static com.mitsubishielectric.ahu.appservice.ota.google.sm.USBAbstractSM.AB_SYNC_FINISH_TIMEOUT_MSEC;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.services.FeatureSet;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.ProgressNormalizer;
import com.mitsubishielectric.ahu.appservice.ota.common.util.LogToFilesystem;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

class UnpackingState extends AbstractState {

    boolean mIsTimeoutForAbSyncPassed;

    public UnpackingState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);

    }
    @Override
    public void enter() {
        super.enter();
        LogToFilesystem.init();
        getFacade().getBootControl().printBootControlInfo();
        logState("VCPU version: " + getFacade().getVcpuInFoManager().getVcpuVersion().getDisplayableString());
        getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_ONGOING);
        mIsTimeoutForAbSyncPassed = false;
        getFacade().getUnpacker().unpack();
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_PACKAGE_UNPACK_SUCCESS:
            getFacade().getPackageInfoHelper().setPackageInfo(getFacade().getUnpackProxy().getPackageVersionInfo());
            // Setup ProgressNormilizer
            getFacade().getHMINotifier().setUpProgressNormilizer(getFacade().getPackageInfoHelper());
            // request unpack status message
            getFacade().getConditionChecker().isMCPUunpacked();
            return HANDLED;
        case SM_MESSAGE_PACKAGE_UNPACK_ERROR:
            getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_FAILURE");
            logState("Notify WiFi service about USB update finished");
            getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
            getFacade().getArbitrationController().finishUsbSystemUpdate();
            getStateMachine().errorMessageToHMI(message.arg1);
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_MCPU_IS_NOT_UNPACKED:
        case SM_MESSAGE_USB_SYSTEM_INSTALLATION_NOT_ALLOWED:
            logState("Notify WiFi service about USB update finished");
            getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
            getFacade().getArbitrationController().finishUsbSystemUpdate();
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_MCPU_IS_UNPACKED:
            if (getStateMachine().isABSyncInProgress()) {
                logState("A/B Sync still in progress, waiting till the process will be finished");
                getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_TIMEOUT_FOR_AB_SYNC_FINISH_PASSED,
                        AB_SYNC_FINISH_TIMEOUT_MSEC);
            } else if (mIsTimeoutForAbSyncPassed) {
                logState("TIMEOUT_FOR_AB_SYNC_FINISH_PASSED, installation request");
                getFacade().getArbitrationController().installationRequest();
            } else {
                logState("Installation request");
                getFacade().getArbitrationController().installationRequest();
            }
            return HANDLED;
        case SM_MESSAGE_TIMEOUT_FOR_AB_SYNC_FINISH_PASSED:
            mIsTimeoutForAbSyncPassed = true;
            getFacade().getConditionChecker().isMCPUunpacked();
            return HANDLED;
        case SM_MESSAGE_USB_SYSTEM_INSTALLATION_ALLOWED:
        case SM_MESSAGE_USB_SYSTEM_INSTALLATION_GRANTED:
            PackageVersionInfo packageVersionInfo = getFacade().getUnpackProxy().getPackageVersionInfo();
            getFacade().getVersionStore().saveSWVersion(packageVersionInfo.getMcpuSoftware_PN_MCPU());
            getFacade().getVersionStore().saveSWVersion(packageVersionInfo.getVcpuSoftware_PN_VCPU());
            getFacade().getVersionStore().savePackageVersion(packageVersionInfo.getMcpuPackageVersion());
            getStateMachine().transitionTo(InstallationMCPUState.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
