/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.ServiceInfoDataStorage;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMCRS_SENDCALLREQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMCRS_SENDCALLREQUEST_WITH_NULL_CALL_STATUS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMCRS_SENDCALLREQUEST_WITH_NULL_CALL_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * Interact with VCPU to notify about CallRequest
 */
public final class AtlMiCallRequestSender implements ICallRequestSender {

    /*
     * External dependencies
     */
    private final ICpuComSender mCpuComSender;
    private final ICallCommandFactory mCommandBuilder;

    /**
     * @param cpuComSender - using for send CPU command. Should be NotNull
     * @param commandBuilder - using for obtain CPU command. Should be NotNull
     */
    public AtlMiCallRequestSender(ICpuComSender cpuComSender,
                             ICallCommandFactory commandBuilder) {
        mCpuComSender = Objects.requireNonNull(cpuComSender,
            "TBM.CallRequestSender: External dependent ICpuNotificationReceiver is null");

        mCommandBuilder = Objects.requireNonNull(commandBuilder,
            "TBM.CallRequestSender: External dependent ICallCommandFactory is null");
    }

    /**
     * Send CPU command to VCPU if {@param callType} and {@param callAction} not null,
     * in other case print warning message
     */
    @Override
    public void sendCallRequest(ECallRequest callRequest, ECallAction callAction) {
        if (callRequest == null) {
            MLog.w(TBM_FUNCTION_ID, TBMCRS_SENDCALLREQUEST_WITH_NULL_CALL_REQUEST);
            return;
        }

        if (callAction == null) {
            MLog.w(TBM_FUNCTION_ID, TBMCRS_SENDCALLREQUEST_WITH_NULL_CALL_STATUS);
            return;
        }

        MLog.i(TBM_FUNCTION_ID, TBMCRS_SENDCALLREQUEST, "Invoke sendCallRequest with " +
                "callRequest: " + callRequest.toString() + "; callStatus: " + callAction.toString());

        ServiceInfoDataStorage.setCallRequest(callRequest);
        ServiceInfoDataStorage.setCallAction(callAction);
        mCpuComSender.sendCommand(
                mCommandBuilder.createCallRequestCommand(callRequest, callAction));
    }
}
