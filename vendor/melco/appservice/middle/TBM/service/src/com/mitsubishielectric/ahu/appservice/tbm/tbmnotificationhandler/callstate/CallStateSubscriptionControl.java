/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IRearCameraStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IsmACallStatusHelper;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CSSC_CALL_STATUS_CHANGED_DURING_RVC;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

public final class CallStateSubscriptionControl implements ICallStateProcessorListener,
                                                           IRearCameraStatusProcessorListener {
    private final ICallStateSubscriptionControlListener mCallStateSubscription;
    private ECallType mCallType = ECallType.TYPE_CALL_SNA;
    private ECallStatus mCallState = ECallStatus.STATE_CALL_SNA;
    private ECallType mCallTypeLast;
    private ECallStatus mCallStateLast;
    private boolean mRearCameraIsActive;

    public CallStateSubscriptionControl(ICallStateSubscriptionControlListener callStateSubscription) {
        mCallStateSubscription = Objects.requireNonNull(callStateSubscription, "TBM. "
                + "CallStateSubscriptionControl. CallStateSubscription is null");
        mCallStateLast = mCallState;
        mCallTypeLast = mCallType;
    }

    @Override
    public synchronized void onCallStateChanged(ECallType callType, ECallStatus callState) {
        mCallState = callState;
        mCallType = callType;
        if (IsmACallStatusHelper.isACallOff()
                && mRearCameraIsActive
                && isAssistCall(callType)) {
            MLog.i(TBM_FUNCTION_ID, CSSC_CALL_STATUS_CHANGED_DURING_RVC, "CallType = "
                    + callType.name() + "; CallState = " + callState.name());
        } else if (mCallTypeLast != mCallType || mCallStateLast != mCallState) {
            notifyCallState(callType, callState);
        }
    }

    @Override
    public synchronized void onRearCameraStatusChanged(ERearCameraDisplayState state) {
        mRearCameraIsActive = state == ERearCameraDisplayState.REAR_CAMERA_DISPLAYED;
        if (!mRearCameraIsActive && (mCallTypeLast != mCallType || mCallStateLast != mCallState)) {
            notifyCallState(mCallType, mCallState);
        }
    }

    private void notifyCallState(ECallType callType, ECallStatus callState) {
        mCallStateSubscription.onCallStateChanged(callType, callState);
        mCallStateLast = callState;
        mCallTypeLast = callType;
        IsmACallStatusHelper.updateCallState(callType, callState);
    }

    private boolean isAssistCall(ECallType callType) {
        return callType.isAssistCall() || callType == ECallType.TYPE_CALL_IVA;
    }
}
