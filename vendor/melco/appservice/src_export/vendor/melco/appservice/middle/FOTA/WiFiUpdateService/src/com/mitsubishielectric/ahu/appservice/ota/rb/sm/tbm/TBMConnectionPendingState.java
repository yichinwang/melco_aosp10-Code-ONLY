/*
 *  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Message;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.DLNDFailure;

public class TBMConnectionPendingState extends AbstractState {

    public TBMConnectionPendingState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getNetworkSelectionManager().selectTBMConnection();
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_TBM_CONNECTION_ESTABLISHED:
            resumeDownload();
            return HANDLED;
        case SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED:
            if (getFacade().getEngModeDatabase().getNetworkPath() == ENetPath.WIFI) {
                resumeDownload();
            }
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_ACCEPT");
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI:
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DNLD_FAILURE:
            DLNDFailure b2dDnldFailure = (DLNDFailure)message.obj;
            logState("TBM connection error\n" + b2dDnldFailure.toString());
            if (b2dDnldFailure.mWillRetry == 0) {
                getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            }
            return HANDLED;
        case SM_MESSAGE_B2D_DL_INST_ERROR_UI:
            logStateError("TBM connection error B2D_DL_INST_ERROR_UI: " + message.arg1);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }

    private void resumeDownload() {
        if (getFacade().getUpdateStateManager().isDownloadPaused()) {
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_RESUME");
        } else {
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_ACCEPT");
        }
        getStateMachine().transitionToPersistable(DPDownloadingViaTBMState.class);
    }
}
