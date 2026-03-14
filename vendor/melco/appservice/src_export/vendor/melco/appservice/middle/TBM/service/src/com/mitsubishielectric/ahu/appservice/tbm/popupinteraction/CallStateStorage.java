/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.ASSIST_CALL_ENDED;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.ASSIST_CALL_FAILED;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.ASSIST_CALL_IN_PROGRESS;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.ASSIST_CALL_RETRYING;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SOS_CALL_ENDED;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SOS_CALL_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SOS_CALL_FAILED;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SOS_CALL_FEATURE_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SOS_CALL_IN_PROGRESS;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SOS_CALL_IN_PROGRESS_NATIONAL;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SOS_CALL_RETRYING;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

import java.util.HashMap;
import java.util.Map;

final class CallStateStorage {

    private static final Map<CallStateMask, InternalPopupNames> sMaskMap = new HashMap<>();

    static {
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_IN_PROGRESS);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_IN_PROGRESS);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_INCOMING_CALL,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_IN_PROGRESS);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ESTABLISHED,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_IN_PROGRESS);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_UPGRADE,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_IN_PROGRESS);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_IN_PROGRESS_NATIONAL);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_IN_PROGRESS_NATIONAL);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_INCOMING_CALL,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_IN_PROGRESS_NATIONAL);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ESTABLISHED,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_IN_PROGRESS_NATIONAL);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_UPGRADE,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_IN_PROGRESS_NATIONAL);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_ATTEMPT_FAIL,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_RETRYING);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_ATTEMPT_FAIL,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_RETRYING);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ENDED,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_ENDED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ENDED,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_ENDED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_FAIL,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_FAILED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_FAIL,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_FAILED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_FAILED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), SOS_CALL_FEATURE_NOT_AVAILABLE);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE,
                false, EFailStatus.FAIL_STATUS_PRESENT), SOS_CALL_ERROR);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE,
                true, EFailStatus.FAIL_STATUS_PRESENT), SOS_CALL_ERROR);

        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_DIALING,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), ASSIST_CALL_IN_PROGRESS);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_INCOMING_CALL,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), ASSIST_CALL_IN_PROGRESS);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_ESTABLISHED,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), ASSIST_CALL_IN_PROGRESS);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_ATTEMPT_FAIL,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), ASSIST_CALL_RETRYING);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_ATTEMPT_FAIL,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), ASSIST_CALL_RETRYING);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_FAIL,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), ASSIST_CALL_FAILED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_FAIL,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), ASSIST_CALL_FAILED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_ENDED,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT), ASSIST_CALL_ENDED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_ENDED,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT), ASSIST_CALL_ENDED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_DIALING,
                true, EFailStatus.FAIL_STATUS_PRESENT), ASSIST_CALL_IN_PROGRESS);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_INCOMING_CALL,
                true, EFailStatus.FAIL_STATUS_PRESENT), ASSIST_CALL_IN_PROGRESS);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_ESTABLISHED,
                true, EFailStatus.FAIL_STATUS_PRESENT), ASSIST_CALL_IN_PROGRESS);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_ATTEMPT_FAIL,
                false, EFailStatus.FAIL_STATUS_PRESENT), ASSIST_CALL_RETRYING);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_ATTEMPT_FAIL,
                true, EFailStatus.FAIL_STATUS_PRESENT), ASSIST_CALL_RETRYING);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_FAIL,
                false, EFailStatus.FAIL_STATUS_PRESENT), ASSIST_CALL_FAILED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_FAIL,
                true, EFailStatus.FAIL_STATUS_PRESENT), ASSIST_CALL_FAILED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_ENDED,
                false, EFailStatus.FAIL_STATUS_PRESENT), ASSIST_CALL_ENDED);
        sMaskMap.put(new CallStateMask(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_ENDED,
                true, EFailStatus.FAIL_STATUS_PRESENT), ASSIST_CALL_ENDED);
    }

    private CallStateStorage() {
    }

    static InternalPopupNames getPopupNameByState(CallStateMask mask) {
        return sMaskMap.get(mask);
    }
}
