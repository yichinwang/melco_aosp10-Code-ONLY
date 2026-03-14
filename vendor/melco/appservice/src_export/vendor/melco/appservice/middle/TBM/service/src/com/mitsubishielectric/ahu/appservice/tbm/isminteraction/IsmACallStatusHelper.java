/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

public final class IsmACallStatusHelper {

    private static ECallType sCallType = ECallType.TYPE_CALL_SNA;
    private static ECallStatus sCallStatus = ECallStatus.STATE_CALL_SNA;

    private IsmACallStatusHelper() {
    }

    public static void updateCallState(ECallType callType, ECallStatus callStatus) {
        sCallType = callType;
        sCallStatus = callStatus;
    }

    public static boolean isACallOff() {
        boolean status = false;
        if (sCallType.isAssistCall() || sCallType == ECallType.TYPE_CALL_IVA) {
            if (sCallStatus == ECallStatus.STATE_CALL_IDLE
                    || sCallStatus == ECallStatus.STATE_CALL_SNA) {
                status = true;
            }
        } else {
            status = true;
        }
        return status;
    }
}
