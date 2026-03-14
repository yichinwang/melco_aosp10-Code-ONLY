/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.content.Intent;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.DLNDFailure;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.InsConfirmUi;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.DlConfirmUi;

import static com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine.DP_DESCRIPTION_START_REG_EXPR;
import static com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm.DPDownloadingViaWifiState.DEFAULT_WHATS_NEW_STR;


public class DDStartedViaWifiState extends AbstractState {

    private String mPackageName;
    private boolean isSwitchWifiToHostModeRequired;

    public DDStartedViaWifiState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
    }

    @Override
    public void exit() {
        super.exit();
        isSwitchWifiToHostModeRequired = false;
    }

    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch(SMMessage.from(message.what)) {
        case SM_MESSAGE_ISM_RESUMED:
            // Notify SMM about HU boot up
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            // This is the case when HU boot up after the download started and was interrupted;
            // it's needed to set AVAILABLE to ISM in order to reach TIMED state and resume download
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.AVAILABLE);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI:
            mPackageName = ((DlConfirmUi)message.obj).mDpDescription.replaceFirst(DP_DESCRIPTION_START_REG_EXPR, "");
            downloadOverTbmIfRequired(mPackageName);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_NOTIFY_DL_UI:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_NOTIFY_DL");
            return HANDLED;
        case SM_MESSAGE_DEFFER_FOTA_UPDATE_STATE_NOT_AVAILABLE:
            isSwitchWifiToHostModeRequired = true;
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
            return HANDLED;
        case SM_MESSAGE_DEFFER_SYSTEM_STATE_STANDBY_EXIT:
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.AVAILABLE);
            isSwitchWifiToHostModeRequired = true;
            return HANDLED;
        case SM_MESSAGE_DEFFER_SYSTEM_STATE_TIMED_EXIT:
            isSwitchWifiToHostModeRequired = true;
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI:
            // In case if shutdown the HU after download finished(SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON)
            // but "Whats new" was not resolved, the HU will boot up in DDStartedViaWifiState.
            logState("Message received in unexpected state. Use default \"What's new\".");
            getFacade().getWhatsNew().write(DEFAULT_WHATS_NEW_STR);
            InsConfirmUi insConfirmUi = (InsConfirmUi)message.obj;
            mPackageName = insConfirmUi.mDpDescription.replaceFirst(DP_DESCRIPTION_START_REG_EXPR, "");
            getFacade().getUpdateStateManager().setUpdatePackageName(mPackageName);
            getFacade().getUpdateStateManager().setInstallationTime(message.arg1);
            getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.NOT_AVAILABLE);
            MelcoPL.updateDownloadHistory("Success");
            getStateMachine().transitionToPersistable(DPDownloadedState.class);
            return HANDLED;
        case SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER:
            boolean isWiFiConfigNeeded = getFacade().getWiFiClientHelper().isWifiConfigNeeded();
            getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_DOWNLOAD_TIME_PASSED,
                    FOTAStateMachine.DOWNLOAD_TIME_PASSED_DELAY_MSEC);
            if (isShutdownRequired(isWiFiConfigNeeded)) {
                // Shutdown the HU if:
                // 1. On WiFi configuration popup user choice "DO NOT SHOW AGAIN"
                // and there is no saved network available
                // 2. Update type is silent and there is no saved network available
                // 3. Driver door open
                // 4. Condition not met
                getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
            } else {
                if (getFacade().getWifiConfig().isDoNotShowAgainEnabled() && !isWiFiConfigNeeded) {
                    // FOTA client should start a download on ignition OFF without WiFI configuration
                    // On WiFi configuration popup user choice "DO NOT SHOW AGAIN" and WiFi network
                    // configured later from menu Vehicle->System settings->Software updates
                    scanWiFiAvailableNetworks();
                } else if (getFacade().getWifiConfig().isConfigPopupDisabled() || isWiFiConfigNeeded) {
                    // Display WiFi configuration popup.
                    // 1. There are no saved network available
                    // 2. 7 unsuccessful connection should be reached
                    // 3. "Enable software downloads over Wi-Fi" checkbox on Available Wi-Fi Popup is OFF
                    getFacade().getHMINotifier().sendEventToHMI(new Intent(Const.ACTION_OTA_UPDATE_CONFIG));
                    getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_ESTIMATED_WIFI_CONNECTION_BY_USER_TIME_PASSED,
                            FOTAStateMachine.WIFI_CONNECTION_BY_USER_TIMEOUT_MSEC);
                } else {
                    // FOTA client should start a download on ignition OFF without WiFI configuration
                    // 1. There is saved network available
                    // 2. 7 unsuccessful connection not reached
                    // 3. "Enable software downloads over Wi-Fi" checkbox on Available Wi-Fi Popup is OFF
                    scanWiFiAvailableNetworks();
                }
                getStateMachine().transitionTo(WiFiConnectionPendingState.class);
            }
            return HANDLED;
        case SM_MESSAGE_B2D_DL_INST_ERROR_UI:
            logStateError("DD session error B2D_DL_INST_ERROR_UI: " + message.arg1);
            // User interaction timeout
            resetDDSession();
            return HANDLED;
        case SM_MESSAGE_B2D_DNLD_FAILURE:
            DLNDFailure b2dDnldFailure = (DLNDFailure)message.obj;
            logState("DD session error\n" + b2dDnldFailure.toString());
            if (b2dDnldFailure.mWillRetry == 0) {
                resetDDSession();
            }
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_PAUSED_UI:
            mPackageName = message.obj.toString().replaceFirst(DP_DESCRIPTION_START_REG_EXPR, "");
            if (isSwitchWifiToHostModeRequired) {
                // Disable WiFi only after RedBend logic paused, otherwise  COMMS_SOCKET_ERROR 25349 may occurred
                logState("Disable WiFi after RedBend logic paused");
                getFacade().getWiFiClientManager().switchWifiToHostMode();
            } else {
                logState("B2D_SCOMO_DL_PAUSED_UI probably reached after shutdown during download," +
                        " switch Wifi to host mode not required");
            }
            downloadOverTbmIfRequired(mPackageName);
            return HANDLED;
        case SM_MESSAGE_ISM_CONNECTED:
        case SM_MESSAGE_B2D_DL_STARTED:
            // Can be reached if shutdown during download
            logState("This message received after shutdown during download");
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_PAUSE");
            return HANDLED;
        case SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED:
            logState("USB update started, cancel DD session");
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
            return HANDLED;
        // Unexpected messages for this state
        case SM_MESSAGE_B2D_DM_STARTED_UI:
            ResettingStateMachine.setNextState(DMStartedState.class);
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            resetDDSession();
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }

    private boolean isShutdownRequired(boolean isWiFiConfigNeeded) {
        boolean result = true;

        if (getFacade().getWifiConfig().isDoNotShowAgainEnabled() && isWiFiConfigNeeded) {
            logState("User choice DO NOT SHOW AGAIN and there is no saved network available");
        } else if (getFacade().getUpdateStateManager().isSilentUpdate() && isWiFiConfigNeeded) {
            logState("Update type is silent and there is no saved network available");
        } else if (getFacade().getDoorStateHandler().isDoorOpen()) {
            logState("Driver door is open");
        } else if (!getFacade().getConditionChecker().isCurrentIgnCycleMetBatteryConditions()) {
            logState("Battery condition were not met");
        } else {
            logState("Downloading condition were met");
            result = false;
        }
        logState("isShutdownRequired: " + result);

        return result;
    }

    private void resetDDSession() {
        MelcoPL.updateDownloadHistory("Failed");
        getStateMachine().transitionToPersistable(ResettingStateMachine.class);
        getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
    }

    private void scanWiFiAvailableNetworks() {
        getFacade().getWiFiClientManager().switchWifiToClientMode();
        getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.AVAILABLE_USER_OFF);
        getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_ESTIMATED_WIFI_CONNECTION_TIME_PASSED,
                FOTAStateMachine.WIFI_CONNECTION_TIMEOUT_MSEC);
    }

    private void downloadOverTbmIfRequired(String packageName) {
        if (((WifiIsmAdapter)getFacade().getIsmAdapter()).getSystemState() != ESystemState.FULL) {
            logState("Ignore check is time passed, download over TBM allowed only in FULL system state");
            return;
        }
        if (getFacade().getDownloadFailedClock().isTimePassed(mPackageName)) {
            // Binding to TBM network required, binding should happen on
            // SM_MESSAGE_7_DAYS_FOR_DOWNLOADING_VIA_WIFI_PASSED in DPDownloadingViaTBMState
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
            getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_7_DAYS_FOR_DOWNLOADING_VIA_WIFI_PASSED);
            getStateMachine().transitionToPersistable(DPDownloadingViaTBMState.class);
        }
    }
}
