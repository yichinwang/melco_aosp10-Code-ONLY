/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.content.Intent;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.ConnectionCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.xml.ReleaseNote;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.DLNDFailure;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.InsConfirmUi;

import org.xmlpull.v1.XmlPullParserException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.ota.common.persist.DownloadRetryCounter.DOWNLOAD_RETRY_MAX_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine.DP_DESCRIPTION_START_REG_EXPR;

public class DPDownloadingViaWifiState extends AbstractState {
    public static final String DEFAULT_WHATS_NEW_STR = "Update successful";
    private boolean isDataReceived = false;

    public DPDownloadingViaWifiState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_DATA_RECEIVING_TIME_PASSED,
                FOTAStateMachine.DATA_RECEIVING_TIME_PASSED_DELAY_MSEC);
    }

    @Override
    public void exit() {
        super.exit();
        getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_DATA_RECEIVING_TIME_PASSED);
        getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_DOWNLOAD_TIME_PASSED);
    }

    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_B2D_SCOMO_DL_INIT:
            getFacade().getTBMFreeUpdateTrigger().setUpdateAvailableOnServer(true);
            return HANDLED;
        case SM_MESSAGE_B2D_DNLD_FAILURE:
            DLNDFailure b2dDnldFailure = (DLNDFailure)message.obj;
            logState("DP session error\n" + b2dDnldFailure.toString());
            if (b2dDnldFailure.mWillRetry == 0) {
                handleDownloadFailure();
                getStateMachine().transitionToPersistable(ResettingStateMachine.class);
                getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
            }
            return HANDLED;
        case SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT:
            getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_DEFFER_SYSTEM_STATE_TIMED_EXIT);
            suspendDownload(false);
            return HANDLED;
        case SM_MESSAGE_SYSTEM_STATE_STANDBY_EXIT:
            getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_DEFFER_SYSTEM_STATE_STANDBY_EXIT);
            suspendDownload(false);
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_USER_INACTIVITY_TIMER_EXPIRED:
        case SM_MESSAGE_HMI_EVENT_WIFI_OPERATION_SUSPENDED:
        case SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_CANCELLED:
        case SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED:
            getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.AVAILABLE_USER_OFF);
            return HANDLED;
        case SM_MESSAGE_DATA_RECEIVING_TIME_PASSED:
        case SM_MESSAGE_DOWNLOAD_TIME_PASSED:
            ConnectionCounter connectionCounter = getFacade().getConnectionCounter();
            if (isDataReceived) {
                connectionCounter.resetCount();
            } else {
                connectionCounter.addCount();
            }
            handleDownloadFailure();
            suspendDownload(true);
            return HANDLED;
        case SM_MESSAGE_TIMED_FAILSAFE_TIMEOUT_PASSED:
        case SM_MESSAGE_STANDBY_FAILSAFE_TIMEOUT_PASSED:
            suspendDownload(true);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_PROGRESS:
            isDataReceived = true;
            OtaLog.d(OtaWifiRBUpdateLog.LogID.DPDownloadProgress, message.arg1);
            getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_DATA_RECEIVING_TIME_PASSED);
            getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_DATA_RECEIVING_TIME_PASSED,
                    FOTAStateMachine.DATA_RECEIVING_TIME_PASSED_DELAY_MSEC);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_PAUSED_UI:
            // Disable WiFi only after RedBend logic paused, otherwise  COMMS_SOCKET_ERROR 25349 may occurred
            logState("Disable WiFi after RedBend logic paused");
            getFacade().getWiFiClientManager().switchWifiToHostMode();
            return HANDLED;
        case SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON:
            logState("Drop retry counts");
            getFacade().getDownloadRetryCounter().resetCount();
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI:
            if (getFacade().getArbitrationController().isUsbSystemUpdateStarted()) {
                logState("USB update in progress, cancel DP session");
                getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
                getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            } else {
                InsConfirmUi insConfirmUi = (InsConfirmUi)message.obj;
                String packageName = insConfirmUi.mDpDescription.replaceFirst(DP_DESCRIPTION_START_REG_EXPR, "");
                getFacade().getUpdateStateManager().setUpdatePackageName(packageName);
                getFacade().getUpdateStateManager().setInstallationTime(insConfirmUi.mInstallationTime);
                getFacade().getSmmAdapter().sendEventToSmm(getStateMachine().createD2bHttpCommandReq(insConfirmUi.mDpInfoURL));
            }
            return HANDLED;
        case SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE:
            if (message.arg1 == 200) {
                getFacade().getWhatsNew().write(parseOTAServerResponse(message.obj.toString()));
            } else {
                getFacade().getWhatsNew().write(DEFAULT_WHATS_NEW_STR);
            }
            getFacade().getWiFiClientManager().switchWifiToHostMode();
            MelcoPL.updateDownloadHistory("Success");
            getStateMachine().transitionToPersistable(DPDownloadedState.class);
            // ISM change status to: 'NOT_AVAILABLE: Update file is downloaded'
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
            return HANDLED;
        // Unexpected messages for this state
        case SM_MESSAGE_B2D_ECU_READY_TO_SYNC:
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
            return HANDLED;
        case SM_MESSAGE_B2D_DM_STARTED_UI:
            MelcoPL.updateDownloadHistory("Failed");
            ResettingStateMachine.setNextState(DMStartedState.class);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }

    private void suspendDownload(boolean isShutdownRequired) {
        getFacade().getHMINotifier().sendEventToHMI(new Intent(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED));
        getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_PAUSE");
        if (isShutdownRequired) {
            getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_DEFFER_FOTA_UPDATE_STATE_NOT_AVAILABLE);
        }
        getStateMachine().transitionToPersistable(DDStartedViaWifiState.class);
    }

    private void handleDownloadFailure() {
        String lastConnectedWiFiSSID = getFacade().getWiFiClientHelper().getLastConnectedWiFiNetworkSSID();
        getFacade().getDownloadRetryCounter().addCount(lastConnectedWiFiSSID);
        int downloadRetryCounter = getFacade().getDownloadRetryCounter().getCount(lastConnectedWiFiSSID);
        logState("handleDownloadFailure: downloadRetryCounter = " + downloadRetryCounter);
        if (downloadRetryCounter >= DOWNLOAD_RETRY_MAX_VALUE) {
            getFacade().getWiFiClientHelper().forgetLastConnectedWiFiNetwork();
            logState("Drop retry counts only for specific bad network SSID: " + lastConnectedWiFiSSID);
            getFacade().getDownloadRetryCounter().resetCount(lastConnectedWiFiSSID);
        }
    }

    private String parseOTAServerResponse(String xmlString) {
        String result = DEFAULT_WHATS_NEW_STR;
        InputStream is = new ByteArrayInputStream(StandardCharsets.UTF_8.encode(xmlString).array());
        try {
            List<ReleaseNote> releaseNotes = getFacade().getReleaseNotesXMLParser().parse(is).getReleaseNotes();
            if (!releaseNotes.isEmpty()) {
                result = releaseNotes.get(0).getRN();
            }
        } catch (XmlPullParserException | IOException e) {
            logState(e.toString());
        }
        logState("Whats new str: " + result);

        return result;
    }
}
