/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

import org.junit.Test;

public class CallStateMaskTest {

    private final CallStateMask mCallStateMask = new CallStateMask(ECallType.TYPE_CALL_ECALL,
            ECallStatus.STATE_CALL_IDLE, true, EFailStatus.FAIL_STATUS_NOT_PRESENT);

    @Test
    public void testMasksEquality() {
        assertNotEquals(mCallStateMask, null);
        assertEquals(mCallStateMask, mCallStateMask);
        assertNotEquals(mCallStateMask, new Object());
        assertNotEquals(mCallStateMask, new CallStateMask(ECallType.TYPE_CALL_NO_CALL,
                ECallStatus.STATE_CALL_IDLE, false, EFailStatus.FAIL_STATUS_NOT_PRESENT));
    }

    @Test
    public void testInnerMask() {
        assertEquals(275, mCallStateMask.getInnerMask());
    }
}
