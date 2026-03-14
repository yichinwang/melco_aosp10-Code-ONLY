/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.annotation.NonNull;
import android.os.Message;

import java.util.Timer;
import java.util.TimerTask;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;

class InstallationEthernetEndpointState extends AbstractState {
    private static final int FAKE_PROGRESS_INITIAL_PROGRESS_VAL = 1;
    private static final int FAKE_PROGRESS_DELAY_MSEC = 0; // 0 sec
    private static final int FAKE_PROGRESS_PERIOD_MSEC = 1000; // 1 sec
    private Timer fakeProgressTimer;

    public InstallationEthernetEndpointState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        startFakeProgress();
        getFacade().getEthernetEndpointUpdater().startUpdate(null);
    }

    @Override
    public void exit() {
        super.exit();
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
            case SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_PROGRESS:
                getFacade().getHMINotifier().progressMessageToHMI(message.arg2, EEcuType.ENDPOINT.ordinal(), 0);
                return HANDLED;
            case SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_ERROR:
                fakeProgressTimer.cancel();
                getStateMachine().errorMessageToHMI(message.arg2);
                // Arbiter change status to: 'Finished'
                getFacade().getArbitrationController().installationFinished();
                MelcoPL.setUpdateStatus(UpdateStatus.FAILED);
                getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_FAILURE");
                getFacade().getVersionStore().clear();
                getStateMachine().transitionTo(UpdateFinishedState.class);
                MelcoPL.deleteTempSWDLArtifacts();
                return HANDLED;
            case SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_COMPLETED:
                fakeProgressTimer.cancel();
                getStateMachine().sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_PROGRESS, EEcuType.ENDPOINT.ordinal(), 100);
                getFacade().getConditionChecker().isVCPUunpacked();
                return HANDLED;
            case SM_MESSAGE_VCPU_IS_UNPACKED:
                getStateMachine().mIsRevertBootOnError = true;
                getStateMachine().transitionTo(InstallationVCPUState.class);
                return HANDLED;
            case SM_MESSAGE_VCPU_IS_NOT_UNPACKED:
                final int MCPU_UPDATE_REBOOT_TIMEOUT_MSEC = 10000;
                getStateMachine().progressMessageToHMI(100, EEcuType.ENDPOINT.ordinal());
                getFacade().getWhatsNew().write(getFacade().getPackageInfoHelper().getPackageInfo().whatsNewInformation);
                getFacade().getPackageInfoHelper().updatePackageVersion();
                getFacade().getPackageInfoHelper().printDataVersion(PackageInfoHelper.PRINT_DATA_AFTER_UPDATE);
                getStateMachine().completionRebootRequest(MCPU_UPDATE_REBOOT_TIMEOUT_MSEC, UpdateStatus.FAILED);
                getStateMachine().transitionTo(UpdateFinishedState.class);
                return HANDLED;
            default:
                return NOT_HANDLED;
        }
    }

    /**
     * The method is used to simulate the progress of the installation.
     * Every second overall progress of update will be increased by 1% until it reaches 9%.
     * If the Ether Endpoint update has been completed, the fake progress stops and
     * the progress rate immediately changes to the Ether Endpoint's maximum progress rate.
     * When state machine receives the following message "SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_ERROR"
     * fake progress ends.
     * "progress" initial value is 1 percent.
     * After "progress" is over 100%, there will be a check in the loop whether the update completed.
     * EthernetEndpointUpdater has time out error, which protects us from the eternal loop.
     */
    private void startFakeProgress() {
        fakeProgressTimer = new Timer();
        fakeProgressTimer.schedule(new TimerTask() {
            int progress = FAKE_PROGRESS_INITIAL_PROGRESS_VAL;
            @Override
            public void run() {
                if (progress > 0 && progress < 100) {
                    getStateMachine().sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_PROGRESS, EEcuType.ENDPOINT.ordinal(), progress);
                    progress += 10;
                } else {
                    fakeProgressTimer.cancel();
                }
            }
        }, FAKE_PROGRESS_DELAY_MSEC, FAKE_PROGRESS_PERIOD_MSEC);
    }
}
