/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.UpdateType;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.DLNDFailure;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.DlConfirmUi;

import static com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine.DP_DESCRIPTION_START_REG_EXPR;

public class DDStartedViaTBMState extends AbstractState {

    public DDStartedViaTBMState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getLogSnapshotCounter().resetCount();
    }

    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_B2D_SCOMO_NOTIFY_DL_UI:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_NOTIFY_DL");
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI:
            DlConfirmUi dlConfirmUi = (DlConfirmUi)message.obj;
            boolean isSilent = message.arg1 == 1;
            long updateFileSize = dlConfirmUi.mDpSizeTotal;
            UpdateType updateType = isSilent ? UpdateType.SILENT : UpdateType.REGULAR;
            // May not be available from the logdog output as have to big size, but will be printed with logcat on userdebug build
            logState(dlConfirmUi.toString());
            logState("DMA_VAR_SCOMO_TRIGGER_MODE: " + dlConfirmUi.getDescription_DMA_VAR_SCOMO_TRIGGER_MODE());
            logState("DMA_VAR_SCOMO_ISSILENT: " + dlConfirmUi.mIsSilent);
            logState("DMA_VAR_DP_SIZE_MULTI: " + dlConfirmUi.mDpSizeMulti);
            logState("DMA_VAR_FUMO_DP_VENDOR: " + dlConfirmUi.mDpVendor);
            logState("DMA_VAR_FUMO_DP_DESCRIPTION: " + dlConfirmUi.mDpDescription);
            logState("DMA_VAR_SCOMO_DP_X: " + dlConfirmUi.mDpX);
            logState("DMA_VAR_DP_INFO_URL: " + dlConfirmUi.mDpInfoURL);
            getFacade().getUpdateStateManager().setUpdateType(updateType);
            getFacade().setSilentUpdateEnabled(isSilent);
            String packageName = dlConfirmUi.mDpDescription.replaceFirst(DP_DESCRIPTION_START_REG_EXPR, "");
            getFacade().getUpdateStateManager().setUpdatePackageName(packageName);
            getFacade().getDownloadFailedClock().startClockIfNotStarted(packageName);
            if (MelcoPL.isEnoughFreeSpaceAvailable() && MelcoPL.isFOTAPackageSizeAcceptable(updateFileSize)) {
                if (getFacade().getArbitrationController().isUsbSystemUpdateStarted()) {
                    logState("USB update in progress, cancel DD session");
                    getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
                    getStateMachine().transitionToPersistable(ResettingStateMachine.class);
                } else if (getFacade().getDownloadFailedClock().isTimePassed(packageName)) {
                    // Does not require binding to TBM network as far as DM session only via TBM
                    getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_ACCEPT");
                    getStateMachine().transitionToPersistable(DPDownloadingViaTBMState.class);
                } else {
                    getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.AVAILABLE);
                    getStateMachine().transitionToPersistable(DDStartedViaWifiState.class);
                }
            } else {
                OtaLog.e(OtaWifiRBUpdateLog.LogID.NoFreeSpaceAvailable);
                getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
            }
            return HANDLED;
        case SM_MESSAGE_B2D_DL_INST_ERROR_UI:
            logStateError("DD session error B2D_DL_INST_ERROR_UI: " + message.arg1);
            // User interaction timeout
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI:
            logState("No enough space on the device for update package");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DNLD_FAILURE:
            DLNDFailure b2dDnldFailure = (DLNDFailure)message.obj;
            logState("DD session error\n" + b2dDnldFailure.toString());
            if (b2dDnldFailure.mWillRetry == 0) {
                getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            }
            return HANDLED;
        case SM_MESSAGE_B2D_DL_STARTED:
            // Can be reached if shutdown during download or in case of Critical update
            if (getFacade().getUpdateStateManager().getUpdateType() == UpdateType.UNKNOWN ||
                    getFacade().getUpdateStateManager().getUpdateType() == UpdateType.CRITICAL) {
                getFacade().getUpdateStateManager().setUpdateType(UpdateType.CRITICAL);
                if (((WifiIsmAdapter)getFacade().getIsmAdapter()).getSystemState() != ESystemState.FULL) {
                    getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_PAUSE");
                }
                getStateMachine().transitionToPersistable(DPDownloadingViaTBMState.class);
            } else {
                getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_PAUSE");
                getStateMachine().transitionToPersistable(DDStartedViaWifiState.class);
            }
            return HANDLED;
        // Unexpected messages for this state
        case SM_MESSAGE_B2D_ECU_READY_TO_SYNC:
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DM_STARTED_UI:
            ResettingStateMachine.setNextState(DMStartedState.class);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
