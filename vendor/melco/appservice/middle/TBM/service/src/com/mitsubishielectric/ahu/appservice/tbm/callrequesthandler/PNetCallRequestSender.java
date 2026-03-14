/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B1_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B2_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B3_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B4_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_NO_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction.CANCEL;
import static com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction.NO_ACTION;
import static com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction.START;

import com.mitsubishielectric.ahu.appservice.tbm.GlobLtmDataStorage;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.PNetGlobLtmCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Timer;
import java.util.TimerTask;

public final class PNetCallRequestSender implements ICallRequestSender {

    private static final long CALL_REQUEST_RESET_DELAY_MS = 2000;
    private static final int CALL_REQUEST_DATA_INDEX = 0;
    private static final int END_CALL_DATA_INDEX = 1;
    private static final int PHONE_NUMBER_DATA_INDEX = 2;

    private final ICpuComSender mCpuComSender;
    private final EACallButtonConfig mCallButtonConfig;
    private final PNetCallRequestDataStorage mCallRequestDataStorage;

    public PNetCallRequestSender(ICpuComSender cpuComSender,
            EACallButtonConfig aCallButtonConfig) {
        mCpuComSender = cpuComSender;
        mCallButtonConfig = aCallButtonConfig;
        mCallRequestDataStorage = new PNetCallRequestDataStorage(aCallButtonConfig);
    }

    @Override
    public void sendCallRequest(ECallRequest callRequest, ECallAction callAction) {
        PNetCallRequestPair callRequestPair = new PNetCallRequestPair(callRequest, callAction);
        sendInterCpuData(callRequestPair);
        if (isCallCancellation(callAction)
                || isAssistCallStartHuSelection(callRequest, callAction)) {
            TimerTask timerTask = new TimerTask() {
                @Override
                public void run() {
                    sendInterCpuData(new PNetCallRequestPair(CALL_REQUEST_NO_CALL, NO_ACTION));
                }
            };
            Timer timer = new Timer();
            timer.schedule(timerTask, CALL_REQUEST_RESET_DELAY_MS);
        }
    }

    private void sendInterCpuData(PNetCallRequestPair callRequestPair) {
        byte[] requestData = mCallRequestDataStorage.getCallRequestData(callRequestPair);
        if (requestData != null) {
            GlobLtmDataStorage.setCallRequest(requestData[CALL_REQUEST_DATA_INDEX]);
            GlobLtmDataStorage.setEndCall(requestData[END_CALL_DATA_INDEX]);
            GlobLtmDataStorage.setPhoneNumber(requestData[PHONE_NUMBER_DATA_INDEX]);
            CpuCommand cmd = new PNetGlobLtmCommand();
            mCpuComSender.sendCommand(cmd);
        }
    }

    private boolean isCallCancellation(ECallAction callAction) {
        return callAction == CANCEL;
    }

    private boolean isAssistCallStartHuSelection(ECallRequest callRequest, ECallAction callAction) {
        return isACallButtonHuSelection()
                && isAssistRequest(callRequest)
                && callAction == START;
    }

    private boolean isAssistRequest(ECallRequest callRequest) {
        return callRequest == CALL_REQUEST_B_CALL
                || callRequest == CALL_REQUEST_B1_CALL
                || callRequest == CALL_REQUEST_B2_CALL
                || callRequest == CALL_REQUEST_B3_CALL
                || callRequest == CALL_REQUEST_B4_CALL;
    }

    private boolean isACallButtonHuSelection() {
        return mCallButtonConfig == EACallButtonConfig.REMOTE_HU_SELECTION
                || mCallButtonConfig == EACallButtonConfig.HARD_WIRED_HU_SELECTION;
    }
}
