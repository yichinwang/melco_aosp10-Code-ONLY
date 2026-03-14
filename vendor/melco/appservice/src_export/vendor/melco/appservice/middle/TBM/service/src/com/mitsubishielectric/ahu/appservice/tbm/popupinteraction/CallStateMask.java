/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

import java.util.Arrays;
import java.util.List;

final class CallStateMask {

    private static final List<ECallStatus> ALLOWED_E_CALL_ERROR_STATUSES = Arrays.asList(
            ECallStatus.STATE_CALL_LOADING,
            ECallStatus.STATE_CALL_DIALING,
            ECallStatus.STATE_CALL_INCOMING_CALL,
            ECallStatus.STATE_CALL_CALL_ESTABLISHED,
            ECallStatus.STATE_CALL_ATTEMPT_FAIL,
            ECallStatus.STATE_CALL_CALL_ENDED,
            ECallStatus.STATE_CALL_CALL_FAIL,
            ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE,
            ECallStatus.STATE_CALL_CALL_UPGRADE
    );

    private static final int CALL_TYPE_BIT_SIZE = 4;
    private static final int CALL_STATUS_BIT_SIZE = 4;
    private static final int PROVISIONING_BIT_SIZE = 1;

    private static final int CALL_STATUS_OFFSET = CALL_TYPE_BIT_SIZE;
    private static final int PROVISIONING_OFFSET = CALL_STATUS_OFFSET + CALL_STATUS_BIT_SIZE;
    private static final int FAIL_STATUS_OFFSET = PROVISIONING_OFFSET + PROVISIONING_BIT_SIZE;

    private final int mInnerMask;

    CallStateMask(ECallType type, ECallStatus callState,
            boolean provisioning, EFailStatus sosState) {
        ECallType filteredType = filterCallType(type);
        ECallStatus filteredStatus = isECallErrorStatus(filteredType, callState, sosState)
                ? ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE
                : callState;
        mInnerMask = filteredType.ordinal()
                | (filteredStatus.ordinal() << CALL_STATUS_OFFSET)
                | ((provisioning ? 1 : 0) << PROVISIONING_OFFSET)
                | (sosState.ordinal() << FAIL_STATUS_OFFSET);
    }

    int getInnerMask() {
        return mInnerMask;
    }

    @Override
    public int hashCode() {
        return mInnerMask;
    }

    @Override
    public boolean equals(Object obj) {
        boolean result;
        if (this == obj) {
            result = true;
        } else if (obj == null) {
            result = false;
        } else if (getClass() != obj.getClass()) {
            result = false;
        } else {
            CallStateMask mask = (CallStateMask) obj;
            result = this.mInnerMask == mask.mInnerMask;
        }
        return result;
    }

    private ECallType filterCallType(ECallType type) {
        ECallType result = type;
        if (type.isAssistCall() || type == ECallType.TYPE_CALL_IVA) {
            result = ECallType.TYPE_CALL_ASSIST;
        }
        if (type == ECallType.TYPE_CALL_ACNCALL) {
            result = ECallType.TYPE_CALL_ECALL;
        }
        return result;
    }

    private boolean isECallErrorStatus(
            ECallType callType, ECallStatus callStatus, EFailStatus status) {
        return callType == ECallType.TYPE_CALL_ECALL
                && ALLOWED_E_CALL_ERROR_STATUSES.contains(callStatus)
                && status == EFailStatus.FAIL_STATUS_PRESENT;
    }
}
