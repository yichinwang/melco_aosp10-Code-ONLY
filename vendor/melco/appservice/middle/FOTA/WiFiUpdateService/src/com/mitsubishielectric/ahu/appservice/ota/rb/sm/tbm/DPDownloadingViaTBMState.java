/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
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

import static com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine.DP_DESCRIPTION_START_REG_EXPR;

public class DPDownloadingViaTBMState extends AbstractState {
    private static final String DEFAULT_WHATS_NEW_STR = "Update successful";

    public DPDownloadingViaTBMState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_ISM_CONNECTED:
        case SM_MESSAGE_7_DAYS_FOR_DOWNLOADING_VIA_WIFI_PASSED:
            getStateMachine().transitionTo(TBMConnectionPendingState.class);
            return HANDLED;
        case SM_MESSAGE_ISM_RESUMED:
            // Notify SMM about HU boot up
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            getStateMachine().transitionTo(TBMConnectionPendingState.class);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_ACCEPT");
            return HANDLED;
        case SM_MESSAGE_SYSTEM_STATE_STANDBY_ENTER:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_PAUSE");
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_INIT:
            getFacade().getTBMFreeUpdateTrigger().setUpdateAvailableOnServer(true);
            return HANDLED;
        case SM_MESSAGE_B2D_DNLD_FAILURE:
            DLNDFailure b2dDnldFailure = (DLNDFailure)message.obj;
            if (b2dDnldFailure.mWillRetry == 0) {
                MelcoPL.updateDownloadHistory("Failed");
                getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            }
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_PROGRESS:
            OtaLog.d(OtaWifiRBUpdateLog.LogID.DPDownloadProgress, message.arg1);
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
        case SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON:
            logState("Drop retry counts");
            getFacade().getDownloadRetryCounter().resetCount();
            return HANDLED;
        case SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE:
            if (message.arg1 == 200) {
                getFacade().getWhatsNew().write(parseOTAServerResponse(message.obj.toString()));
            } else {
                getFacade().getWhatsNew().write(DEFAULT_WHATS_NEW_STR);
            }
            MelcoPL.updateDownloadHistory("Success");
            getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_DOWNLOAD_VIA_TBM_COMPLETED);
            getStateMachine().transitionToPersistable(DPDownloadedState.class);
            return HANDLED;
        // Unexpected messages for this state
        case SM_MESSAGE_B2D_ECU_READY_TO_SYNC:
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DM_STARTED_UI:
            ResettingStateMachine.setNextState(DMStartedState.class);
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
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
