/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CPST_START_TIMER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class starts timer when provisioning status changes to true (call enabled)
 */
public final class CallProvisioningStatusTimerStartHandler implements IProvisioningProcessorListener {
    private final ICommonAppEnablerTimerStartTrigger mTimerController;

    public CallProvisioningStatusTimerStartHandler(ICommonAppEnablerTimerStartTrigger timerController) {
        mTimerController = Objects.requireNonNull(timerController, "TBM. " +
                "CallProvisioningStatusTimerStartHandler. TimerController is null");
    }

    @Override
    public void onProvisioningChanged(boolean provisioningStatus, ECallType callType) {
        if (callType == ECallType.TYPE_CALL_ECALL && provisioningStatus) {
            MLog.i(TBM_FUNCTION_ID, CPST_START_TIMER);
            mTimerController.onProvisioningTrue();
        }
    }
}
