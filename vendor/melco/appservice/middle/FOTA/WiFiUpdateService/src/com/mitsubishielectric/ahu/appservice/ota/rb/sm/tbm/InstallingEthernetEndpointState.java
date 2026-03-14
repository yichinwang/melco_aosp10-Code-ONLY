/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;


import static com.mitsubishielectric.ahu.appservice.ota.common.persist.InstallRetryCounter.INSTALL_RETRY_MAX_VALUE;

import android.os.Message;
import android.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.RegularUpdateHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.util.LogToFilesystem;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import java.util.Timer;
import java.util.TimerTask;

class InstallingEthernetEndpointState extends AbstractState {
    private static final int FAKE_PROGRESS_INITIAL_PROGRESS_VAL = 1;
    private static final int FAKE_PROGRESS_DELAY_MSEC = 0; // 0 sec
    private static final int FAKE_PROGRESS_PERIOD_MSEC = 1000; // 1 sec
    private Timer fakeProgressTimer;

    public InstallingEthernetEndpointState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getUpdateSyncLock().lockUpdateSync();
        getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_ENDPOINT_INSTALLATION_STATE_STUCKED,
                FOTAStateMachine.INSTALL_STATE_STUCK_TIMEOUT_MSEC);
    }

    @Override
    public void exit() {
        super.exit();
        getFacade().getUpdateSyncLock().unlockUpdateSync();
        getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_ENDPOINT_INSTALLATION_STATE_STUCKED);
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
            case SM_MESSAGE_HMI_EVENT_USER_INACTIVITY_TIMER_EXPIRED:
            case SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED:
                getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.AVAILABLE_USER_OFF);
                return HANDLED;
            case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
                LogToFilesystem.init();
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
                startFakeProgress();
                getFacade().getEthernetEndpointUpdater().startUpdate(null);
                return HANDLED;
            case SM_MESSAGE_ECU_UPDATE_START:
                startFakeProgress();
                getFacade().getEthernetEndpointUpdater().startUpdate(null);
                return HANDLED;
            case SM_MESSAGE_ECU_UPDATE_PROGRESS:
                getStateMachine().progressMessageToHMI(message.arg2, EEcuType.ENDPOINT.ordinal());
                return HANDLED;
            case SM_MESSAGE_ECU_UPDATE_ERROR:
                if (message.arg1 == EEcuType.ENDPOINT.ordinal()) {
                    fakeProgressTimer.cancel();
                     if (getFacade().getInstallRetryCounter().getCount() < INSTALL_RETRY_MAX_VALUE) {
                         getFacade().getInstallRetryCounter().addCount();
                         // Start Ethernet Endpoint update One more time
                         startFakeProgress();
                         getFacade().getEthernetEndpointUpdater().startUpdate(null);
                     } else {
                        getFacade().getFOTAErrorStore().save(message.arg2);
                        getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_ROLL_BACK_START);
                        getStateMachine().transitionToPersistable(RollBackEthernetEndpointState.class);
                     }
                } else {
                    logUnexpectedMessage(message.what);
                }
                return HANDLED;
            case SM_MESSAGE_ECU_UPDATE_COMPLETED:
                fakeProgressTimer.cancel();
                getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_START);
                getStateMachine().transitionToPersistable(InstallingVCPUFWState.class);
                return HANDLED;
            case SM_MESSAGE_ISM_CONNECTED:
                // Enters here if power loss happened during MCPU update
                // Will wait for the B2D_ECU_INSTALL_COMP_REQUEST until it reached
                // or Non Idle watchdog triggers
                return HANDLED;
            case SM_MESSAGE_ENDPOINT_INSTALLATION_STATE_STUCKED:
                getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
                getStateMachine().transitionToPersistable(ResettingStateMachine.class);
                return HANDLED;
            case SM_MESSAGE_ISM_RESUMED:
                // Notify SMM about HU boot up (power loss during Ethernet Endpoint installation happened case)
                getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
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
                    getStateMachine().sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS, EEcuType.ENDPOINT.ordinal(), progress);
                    progress += 10;
                } else {
                    fakeProgressTimer.cancel();
                }
            }
        }, FAKE_PROGRESS_DELAY_MSEC, FAKE_PROGRESS_PERIOD_MSEC);
    }
}
