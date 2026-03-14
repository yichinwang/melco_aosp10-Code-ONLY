/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.os.Message;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

class ConsistencyCheckState extends AbstractState {

    public ConsistencyCheckState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_ONGOING);
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_ISM_CONNECTED:
            getFacade().getConsistencyChecker().checkLastVersionFilesPresent();
            return HANDLED;
        case SM_MESSAGE_SW_CONSISTENCY_FILES_PRESENT:
            getFacade().getConsistencyChecker().checkSwMcpuConsistency();
            return HANDLED;
        case SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_PASSED:
            getFacade().getConsistencyChecker().checkSwVcpuConsistency();
            return HANDLED;
        case SM_MESSAGE_SW_CONSISTENCY_FILES_NOT_PRESENT:
            // for migration purposes, skip consistency check, if no last sw version files available
            logState("Consistency check skipped, migration mode");
            getStateMachine().transitionTo(WhatsNewState.class);
            return HANDLED;
        case SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_PASSED:
            getFacade().getConsistencyChecker().checkPackageVersionConsistency();
            return HANDLED;
        case SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CHECK_PASSED:
            getFacade().getVersionStore().clear();
            getStateMachine().transitionTo(WhatsNewState.class);
            return HANDLED;
        case SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CAN_BE_RECOVERED:
            getFacade()
                    .getPackageInfoHelper()
                    .updatePackageVersion(getFacade().getVersionStore().restorePackageVersion());
            getFacade().getVersionStore().clear();
            getStateMachine().transitionTo(WhatsNewState.class);
            return HANDLED;
        case SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_FAILED:
        case SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_FAILED:
        case SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CHECK_FAILED:
            getStateMachine().transitionTo(ConsistencyCheckFailedState.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
