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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

import org.junit.Test;

public class CallStateStorageTest {

    @Test
    public void testECallInProgressMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_LOADING, true, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertEquals(SOS_CALL_IN_PROGRESS, CallStateStorage.getPopupNameByState(mask));
    }

    @Test
    public void testECallInProgressEmeaMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_DIALING,  false, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertEquals(SOS_CALL_IN_PROGRESS_NATIONAL, CallStateStorage.getPopupNameByState(mask));
    }

    @Test
    public void testECallRetyingMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_ATTEMPT_FAIL, true, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertEquals(SOS_CALL_RETRYING, CallStateStorage.getPopupNameByState(mask));
    }

    @Test
    public void testECallEndedMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_CALL_ENDED, false, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertEquals(SOS_CALL_ENDED, CallStateStorage.getPopupNameByState(mask));
    }

    @Test
    public void testECallFailedMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_CALL_FAIL, true, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertEquals(SOS_CALL_FAILED, CallStateStorage.getPopupNameByState(mask));
    }

    @Test
    public void testECallUnavailableInNaftaApacRegionMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertEquals(SOS_CALL_FEATURE_NOT_AVAILABLE, CallStateStorage.getPopupNameByState(mask));
    }

    @Test
    public void testECallSystemErrorMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_DIALING, true, EFailStatus.FAIL_STATUS_PRESENT);
        assertEquals(SOS_CALL_ERROR, CallStateStorage.getPopupNameByState(mask));
    }

    @Test
    public void testACallInProgressMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_IVA,
                ECallStatus.STATE_CALL_DIALING, true, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertEquals(ASSIST_CALL_IN_PROGRESS, CallStateStorage.getPopupNameByState(mask));
    }

    @Test
    public void testACallRetryingMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_ASSIST_2,
                ECallStatus.STATE_CALL_ATTEMPT_FAIL, false, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertEquals(ASSIST_CALL_RETRYING, CallStateStorage.getPopupNameByState(mask));
    }

    @Test
    public void testACallFailedMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_ASSIST_3,
                ECallStatus.STATE_CALL_CALL_FAIL, false, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertEquals(ASSIST_CALL_FAILED, CallStateStorage.getPopupNameByState(mask));
    }

    @Test
    public void testACallEndedMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_ASSIST,
                ECallStatus.STATE_CALL_CALL_ENDED, false, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertEquals(ASSIST_CALL_ENDED, CallStateStorage.getPopupNameByState(mask));
    }

    @Test
    public void testUnavailableMask() {
        CallStateMask mask = new CallStateMask(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_IDLE, false, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertNull(CallStateStorage.getPopupNameByState(mask));

        mask = new CallStateMask(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE,
                false, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertNull(CallStateStorage.getPopupNameByState(mask));

        mask = new CallStateMask(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_LOADING,
                true, EFailStatus.FAIL_STATUS_NOT_PRESENT);
        assertNull(CallStateStorage.getPopupNameByState(mask));
    }
}
