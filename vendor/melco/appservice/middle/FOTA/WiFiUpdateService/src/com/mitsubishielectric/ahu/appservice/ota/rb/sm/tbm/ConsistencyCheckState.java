/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Message;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

public class ConsistencyCheckState extends AbstractState {

    public ConsistencyCheckState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        // Enable USB update after WiFi update finished
        getFacade().getUpdateArbiter().unlockFOTAUpdate();
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) return HANDLED;
        switch (SMMessage.from(message.what)) {
        // If update sync started before FOTA initialized SYSTEM_STATE_STANDBY_EXIT
        // instead ISM_RESUMED will be received
        case SM_MESSAGE_SYSTEM_STATE_STANDBY_EXIT:
        case SM_MESSAGE_ISM_RESUMED:
            logState("defer message: SM_MESSAGE_ISM_RESUMED to next state's queue after consistency check");
            //Defer message to UpdateFinishedState for showing Whats new.
            getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_ISM_RESUMED);
            getFacade().getConsistencyChecker().checkLastVersionFilesPresent();
            return HANDLED;
        case SM_MESSAGE_SW_CONSISTENCY_FILES_PRESENT:
            getFacade().getConsistencyChecker().checkVcpuMode();
            return HANDLED;
        case SM_MESSAGE_VCPU_IN_OFFICIAL_MODE:
            getFacade().getConsistencyChecker().checkSwMcpuConsistency();
            return HANDLED;
        case SM_MESSAGE_VCPU_IN_PBL_MODE:
            logState("Consistency check skipped");
            return HANDLED;
        case SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_PASSED:
            getFacade().getConsistencyChecker().checkSwVcpuConsistency();
            return HANDLED;
        case SM_MESSAGE_SW_CONSISTENCY_FILES_NOT_PRESENT:
            // for migration purposes, skip consistency check, if no last sw version files available
            logState("Consistency check skipped, migration mode");
            getStateMachine().transitionToPersistable(UpdateFinishedState.class);
            return HANDLED;
        case SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_PASSED:
            getFacade().getConsistencyChecker().checkPackageVersionConsistency();
            return HANDLED;
        case SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CHECK_PASSED:
            getFacade().getVersionStore().clear();
            getStateMachine().transitionToPersistable(UpdateFinishedState.class);
            return HANDLED;
        case SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CAN_BE_RECOVERED:
            getFacade()
                    .getPackageInfoHelper()
                    .updatePackageVersion(getFacade().getVersionStore().restorePackageVersion());
            getFacade().getVersionStore().clear();
            getStateMachine().transitionToPersistable(UpdateFinishedState.class);
            return HANDLED;
        case SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_FAILED:
        case SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_FAILED:
        case SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CHECK_FAILED:
            getStateMachine().errorMessageToHMI(String.valueOf(Error.ERROR_SW_CONSISTENCY_CHECK), Error.ERROR_SW_CONSISTENCY_CHECK);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
        case SM_MESSAGE_B2D_SCOMO_INSTALL_DONE:
        case SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST:
        case SM_MESSAGE_B2D_FINAL_DP_RESULT_UI:
            logState("defer message: " + SMMessage.from(message.what) + " to next state's queue");
            getStateMachine().deferMessage(message);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
