/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_DIALING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_IDLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_SNA;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ECALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_IVA;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_NO_CALL;

import org.junit.Assert;
import org.junit.Test;

public class IsmACallStatusHelperTest {

    @Test
    public void testIsACallOff() {
        IsmACallStatusHelper.updateCallState(TYPE_CALL_NO_CALL, STATE_CALL_IDLE);
        Assert.assertTrue(IsmACallStatusHelper.isACallOff());
        IsmACallStatusHelper.updateCallState(TYPE_CALL_ECALL, STATE_CALL_DIALING);
        Assert.assertTrue(IsmACallStatusHelper.isACallOff());
        IsmACallStatusHelper.updateCallState(TYPE_CALL_ASSIST, STATE_CALL_IDLE);
        Assert.assertTrue(IsmACallStatusHelper.isACallOff());
        IsmACallStatusHelper.updateCallState(TYPE_CALL_ASSIST, STATE_CALL_SNA);
        Assert.assertTrue(IsmACallStatusHelper.isACallOff());
        IsmACallStatusHelper.updateCallState(TYPE_CALL_ASSIST, STATE_CALL_DIALING);
        Assert.assertFalse(IsmACallStatusHelper.isACallOff());
        IsmACallStatusHelper.updateCallState(TYPE_CALL_IVA, STATE_CALL_DIALING);
        Assert.assertFalse(IsmACallStatusHelper.isACallOff());
    }
}
