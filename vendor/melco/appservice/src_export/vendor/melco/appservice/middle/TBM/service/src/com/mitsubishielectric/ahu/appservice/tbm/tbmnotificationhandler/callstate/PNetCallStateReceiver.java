/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PNET_CALL_STATE_IGNORED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PNET_CALL_STS_RECEIVER_UNEXPECTED_CMD;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CmdValidatorConstants.CommandId.PNET_GLOB_CON;
import static com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CmdValidatorConstants.CommandId.PNET_GLOB_CON2;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.BasePNetCallStateReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public final class PNetCallStateReceiver extends BasePNetCallStateReceiver {

    private static final int CALL_TYPE_DATA_INDEX = 1;
    private static final int CALL_STATUS_DATA_INDEX = 0;
    private static final int IVA_STATUS_DATA_INDEX = 1;
    private static final int IVA_ACTIVE_VALUE = 1;
    private static final byte AUTO_ASSIST_CALL = 6;

    private final ICallStateProcessor mCallStateProcessor;
    private final ICpuCommandValidator mValidator;

    private ECallType mCallType = ECallType.TYPE_CALL_SNA;
    private ECallStatus mCallStatus = ECallStatus.STATE_CALL_SNA;
    private boolean mIvaActive;
    private byte mCachedCallTypeRawData;

    public PNetCallStateReceiver(ICallStateProcessor listener, ICpuCommandValidator validator) {
        mCallStateProcessor = listener;
        mValidator = validator;
    }

    @Override
    public synchronized void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            int subCmd = command.subCmd;
            if (subCmd == PNET_GLOB_CON.subId) {
                handleCallTypeChange(command);
            } else if (subCmd == PNET_GLOB_CON2.subId) {
                handleCallStatusChange(command);
            } else {
                MLog.w(TBM_FUNCTION_ID, PNET_CALL_STS_RECEIVER_UNEXPECTED_CMD);
            }
        }
    }

    private void handleCallTypeChange(CpuCommand command) {
        byte callTypeData = command.data[CALL_TYPE_DATA_INDEX];
        mCachedCallTypeRawData = callTypeData;
        mCallType = getCallTypeFromByte(callTypeData);
        notifyProcessorIfNeeded();
    }

    private void handleCallStatusChange(CpuCommand command) {
        byte callStatusData = command.data[CALL_STATUS_DATA_INDEX];
        byte ivaStatusData = command.data[IVA_STATUS_DATA_INDEX];
        mCallStatus = getCallStatusFromByte(callStatusData);
        mIvaActive = ivaStatusData == IVA_ACTIVE_VALUE;
        notifyProcessorIfNeeded();
    }

    private void notifyProcessorIfNeeded() {
        CallStatePair callStatePair = new CallStatePair(mCallType, mCallStatus);
        if (mIvaActive && callStatePair.getCallType() == ECallType.TYPE_CALL_NO_CALL) {
            mCallStateProcessor.onCallState(
                    callStatePair.getCallType(), callStatePair.getCallStatus());
        } else {
            callStatePair = convertAutoAssistCallIfNeeded(callStatePair);
            if (!IgnoredCallStateStorage.contains(callStatePair)) {
                mCallStateProcessor.onCallState(
                        callStatePair.getCallType(), callStatePair.getCallStatus());
            } else {
                MLog.i(TBM_FUNCTION_ID, PNET_CALL_STATE_IGNORED,
                        "callType=" + callStatePair.getCallType()
                                + "; callStatus=" + callStatePair.getCallStatus());
            }
        }
    }

    private CallStatePair convertAutoAssistCallIfNeeded(CallStatePair pair) {
        CallStatePair converted = pair;
        if (mCachedCallTypeRawData == AUTO_ASSIST_CALL
                && pair.getCallStatus() == ECallStatus.STATE_CALL_LOADING) {
            converted = new CallStatePair(ECallType.TYPE_CALL_ASSIST,
                    ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        }
        return converted;
    }
}
