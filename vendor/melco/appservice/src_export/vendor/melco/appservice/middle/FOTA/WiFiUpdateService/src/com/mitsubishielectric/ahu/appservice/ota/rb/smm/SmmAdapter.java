/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.smm;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;

/**
 * Smm events receiver
 *
 * Adapter listens for the Smm emitted intents and send
 * corresponding message to the state machine
 */
public class SmmAdapter extends SmmAdapterBase {

    private FOTAStateMachine mFOTAStateMachine;
    private OuterFacade mFacade;

    public SmmAdapter(FOTAStateMachine sm, OuterFacade facade) {
        super(sm.getContext());
        mFOTAStateMachine = sm;
        mFacade = facade;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String eventName = null;
        if (intent != null) {
            eventName = intent.getStringExtra("event_name");
            OtaLog.d(OtaWifiRBUpdateLog.LogID.GotEvent, eventName);

            switch (eventName) {
                case "B2D_HTTP_COMMAND_RESPONSE": {
                    int var = intent.getIntExtra("DMA_VAR_RESULT_CODE", -1);
                    String responseData = intent.getStringExtra("DMA_VAR_RESPONSE_DATA");
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE, var, 0, responseData);
                    break;
                }
                case "B2D_USER_SESSION_TRIGGERED": {
                    int var = intent.getIntExtra("DMA_VAR_LOADING_MSG_TYPE", -1);
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_USER_SESSION_TRIGGERED, var, 0);
                    break;
                }
                case "B2D_DM_ERROR_UI": {
                    int var = intent.getIntExtra("DMA_VAR_ERROR", -1);
                    OtaLog.d(OtaWifiRBUpdateLog.LogID.DMA_VAR_ERROR, var);
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_DM_ERROR_UI, var, 0);
                    break;
                }
                case "B2D_DM_ABORTED_UI": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_DM_ABORTED_UI);
                    break;
                }
                case "B2D_SCOMO_DL_CONFIRM_UI": {
                    final String DELIMETER     = "\u001F";
                    final long INVALID_SIZE    = -1;
                    String dpSizeMulti         = intent.getStringExtra("DMA_VAR_DP_SIZE_MULTI");
                    String dpVendor            = intent.getStringExtra("DMA_VAR_FUMO_DP_VENDOR");
                    String dpDescription       = intent.getStringExtra("DMA_VAR_FUMO_DP_DESCRIPTION");
                    String dpX                 = intent.getStringExtra("DMA_VAR_SCOMO_DP_X");
                    String dpInfoURL           = intent.getStringExtra("DMA_VAR_DP_INFO_URL");
                    String dpInstallParam      = intent.getStringExtra("DMA_VAR_DP_INSTALL_PARAM");
                    String dpUiInfo            = intent.getStringExtra("DMA_VAR_DP_UI_INFO");
                    String dpEnvType           = intent.getStringExtra("DMA_VAR_DP_ENV_TYPE");
                    String dpObjectId          = intent.getStringExtra("DMA_VAR_DP_OBJECT_ID");
                    String dpObjectVersion     = intent.getStringExtra("DMA_VAR_DP_OBJECT_VERSION");
                    String dpName              = intent.getStringExtra("DMA_VAR_FUMO_DP_NAME");
                    String instanceVar         = intent.getStringExtra("INSTANCE_VAR");
                    String campaignName        = intent.getStringExtra("DMA_VAR_CAMPAIGN_NAME");
                    String campaignDescription = intent.getStringExtra("DMA_VAR_CAMPAIGN_DESCRIPTION");
                    int triggerMode            = intent.getIntExtra("DMA_VAR_SCOMO_TRIGGER_MODE", 0);
                    int isSilent               = intent.getIntExtra("DMA_VAR_SCOMO_ISSILENT", 0);
                    int isPostponeEnabled      = intent.getIntExtra("DMA_VAR_IS_POSTPONE_ENABLED", 0);

                    long sizeMulti = INVALID_SIZE;
                    try {
                        for (String size : dpSizeMulti.split(DELIMETER, 0)) {
                            sizeMulti += Long.parseLong(size);
                        }
                    } catch (NumberFormatException e) {
                        OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "SmmAdapter:B2D_SCOMO_DL_CONFIRM_UI:dpSizeMulti: " + e);
                    }

                    DlConfirmUi dlConfirmUi = new DlConfirmUi(triggerMode, isSilent, isPostponeEnabled, dpSizeMulti,
                            dpVendor, dpDescription, dpX, dpInfoURL, dpInstallParam, dpUiInfo, dpEnvType, dpObjectId,
                            dpObjectVersion, dpName, instanceVar, campaignName, campaignDescription, sizeMulti);

                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI, isSilent, -1 /* not used */, dlConfirmUi);
                    break;
                }
                case "B2D_SET_DL_COMPLETED_ICON": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON);
                    break;
                }
                case "B2D_SCOMO_DL_PROGRESS": {
                    int var = intent.getIntExtra("DMA_VAR_DL_PROGRESS", -1);
                    OtaLog.d(OtaWifiRBUpdateLog.LogID.DMA_VAR_DL_PROGRESS, var);
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PROGRESS, var, 0);
                    break;
                }
                case "B2D_SCOMO_INS_CONFIRM_UI": {
                    int estimatedInstallationTime;

                    String estInstTimeString = intent.getStringExtra("DMA_VAR_ESTIMATED_INSTALLATION_TIME");
                    String dpDescription     = intent.getStringExtra("DMA_VAR_FUMO_DP_DESCRIPTION");
                    String dpInfoURL         = intent.getStringExtra("DMA_VAR_DP_INFO_URL");
                    int isCritical           = intent.getIntExtra("DMA_VAR_SCOMO_CRITICAL", 0);
                    try {
                        // Estimated installation time from server in seconds. We also should convert to minutes as expected at HMI.
                        estimatedInstallationTime = Integer.valueOf(estInstTimeString) / 60;
                    } catch (NumberFormatException e) {
                        // On receive bad value from server we should set DEFAULT
                        estimatedInstallationTime = MelcoPL.DEFAULT_ESTIMATED_INSTALLATION_TIME;
                    }
                    InsConfirmUi insConfirmUi = new InsConfirmUi(estimatedInstallationTime, isCritical, dpDescription, dpInfoURL);
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI, insConfirmUi);
                    break;
                }
                case "B2D_DM_COMPLETED_UI": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_DM_COMPLETED_UI);
                    break;
                }
                case "B2D_SCOMO_FLOW_END_UI": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_FLOW_END_UI);
                    break;
                }
                case "B2D_SCOMO_DL_INIT": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_INIT);
                    break;
                }
                case "B2D_DM_STARTED_UI": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI);
                    break;
                }
                case "B2D_SCOMO_DL_CANCELED_UI": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI);
                    break;
                }
                case "B2D_DL_INST_ERROR_UI": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_DL_INST_ERROR_UI);
                    break;
                }
                case "B2D_DNLD_FAILURE": {
                    int error = intent.getIntExtra("DMA_VAR_ERROR", 0);
                    int networkReason = intent.getIntExtra("DMA_VAR_NETWORK_UI_REASONS", 0);
                    int willRetry = intent.getIntExtra("DMA_VAR_DL_WILL_RETRY", 0);
                    int retryCounter = intent.getIntExtra("DMA_VAR_DL_RETRY_COUNTER", 0);
                    Object b2dDnldFailure = new DLNDFailure(error, networkReason, willRetry, retryCounter);
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_DNLD_FAILURE, b2dDnldFailure);
                    break;
                }
                case "B2D_ECU_READY_TO_SYNC": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC);
                    break;
                }
                case "B2D_SYNC_ECU_HW_REQUEST": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_SYNC_ECU_HW_REQUEST);
                    break;
                }
                case "B2D_HW_SYNC_INV_DONE": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_HW_SYNC_INV_DONE);
                    break;
                }
                case "B2D_DL_STARTED": {
                    mFacade.getUpdateStateManager().setDownloadPaused(false);
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED);
                    break;
                }
                case "B2D_ECU_GET_NEXT_COMP_REQUEST": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_ECU_GET_NEXT_COMP_REQUEST);
                    break;
                }
                case "B2D_ECU_GET_ATTR_REQUEST": {
                    int var = intent.getIntExtra("DMA_VAR_ATTR_TYPE", -1);
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST, var, 0);
                    break;
                }
                case "B2D_ECU_INSTALL_COMP_REQUEST": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST);
                    break;
                }
                case "B2D_SCOMO_NOTIFY_DL_UI": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_NOTIFY_DL_UI);
                    break;
                }
                case "B2D_SCOMO_INSTALL_DONE": {
                    int reportResult = intent.getIntExtra("DMA_VAR_REPORT_RESULT", 0);
                    Object installDone = new InstallDone(reportResult);
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INSTALL_DONE, installDone);
                    break;
                }
                case "B2D_FINAL_DP_RESULT_UI": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_FINAL_DP_RESULT_UI);
                    break;
                }
                case "B2D_SCOMO_DL_PAUSED_UI": {
                    String dpDescription = intent.getStringExtra("DMA_VAR_FUMO_DP_DESCRIPTION");
                    mFacade.getUpdateStateManager().setDownloadPaused(true);
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PAUSED_UI, dpDescription);
                    break;
                }
                case "B2D_NON_IDLE_MONITOR_RESET_NEEDED": {
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_NON_IDLE_MONITOR_RESET);
                    break;
                }
                default:
                    break;
            }
        }
     }
}
