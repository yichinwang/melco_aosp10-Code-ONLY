package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.RegularUpdateHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.util.LogToFilesystem;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import static com.mitsubishielectric.ahu.appservice.ota.common.persist.InstallRetryCounter.INSTALL_RETRY_MAX_VALUE;

class InstallingSXMState extends AbstractState {
    public InstallingSXMState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getUpdateSyncLock().lockUpdateSync();
        getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_SXM_INSTALLATION_STATE_STUCKED,
                FOTAStateMachine.INSTALL_STATE_STUCK_TIMEOUT_MSEC);
    }

    @Override
    public void exit() {
        super.exit();
        getFacade().getUpdateSyncLock().unlockUpdateSync();
        getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_SXM_INSTALLATION_STATE_STUCKED);
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_HMI_EVENT_USER_INACTIVITY_TIMER_EXPIRED:
        case SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED:
            getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.AVAILABLE_USER_OFF);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
            LogToFilesystem.init();
            getFacade().getBootControl().printBootControlInfo();
            logState("VCPU version: " + getFacade().getVcpuInFoManager().getVcpuVersion().getDisplayableString());
            // ArbiterService->installationRequest()->AVAILABLE to ISM
            getFacade().getArbitrationController().installationRequest();
            return HANDLED;
        case SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED:
        case SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED:
            PackageVersionInfo packageInfo = getFacade().getPackageInfoHelper().restorePackageVersionInfo();
            getFacade().getPackageInfoHelper().setPackageInfo(packageInfo);
            // Setup ProgressNormilizer
            IHMINotifier hmiNotifier = getFacade().getHMINotifier();
            if (hmiNotifier instanceof RegularUpdateHMINotifier) {
                ((RegularUpdateHMINotifier) hmiNotifier).setUpProgressNormilizer(getFacade().getPackageInfoHelper());
            }
            getFacade().getSiriusXMUpdater().startUpdate(null);
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_START:
            getFacade().getSiriusXMUpdater().startUpdate(null);
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_PROGRESS:
            getFacade().getHMINotifier().progressMessageToHMI(message.arg2, EEcuType.SXM.ordinal(), 0);
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_ERROR:
            if (message.arg1 == EEcuType.SXM.ordinal()) {
                if (getFacade().getInstallRetryCounter().getCount() < INSTALL_RETRY_MAX_VALUE) {
                    getFacade().getInstallRetryCounter().addCount();
                    // Start SXM update One more time, value of useLDT should be set
                    getFacade().getSiriusXMUpdater().startUpdate(null);
                } else {
                    getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_ROLL_BACK_START);
                    getStateMachine().transitionToPersistable(RollBackSXMState.class);
                    return HANDLED;
                }
            }
            else {
                logUnexpectedMessage(message.what);
            }
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_COMPLETED:
            if (getFacade().getPackageInfoHelper().getPackageInfo().isEthernetEndpointUpdatePresent &&
                    MelcoPL.isVehicleModelSupportsEndpointUpdate()) {
                getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_START);
                getStateMachine().transitionToPersistable(InstallingEthernetEndpointState.class);

            } else {
                getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_START);
                getStateMachine().transitionToPersistable(InstallingVCPUFWState.class);
            }
            return HANDLED;
        case SM_MESSAGE_ISM_CONNECTED:
            // Enters here if power loss happened during SXM update
            // Will wait for the B2D_ECU_INSTALL_COMP_REQUEST until it reached
            // or Non Idle watchdog triggers
            return HANDLED;
        case SM_MESSAGE_SXM_INSTALLATION_STATE_STUCKED:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_ISM_RESUMED:
            // Notify SMM about HU boot up (power loss during SXM installation happened case)
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
