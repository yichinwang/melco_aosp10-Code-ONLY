/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_IDLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_SNA;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_IVA;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

import org.junit.Assert;
import org.junit.Test;

public class CallStatePairTest {

    @Test
    public void testEqualsTheSameObject() {
        CallStatePair pair = new CallStatePair(TYPE_CALL_ASSIST, STATE_CALL_IDLE);
        Assert.assertEquals(pair, pair);
    }

    @Test
    public void testEqualsNull() {
        CallStatePair pair = new CallStatePair(TYPE_CALL_ASSIST, STATE_CALL_IDLE);
        Assert.assertNotEquals(pair, null);
    }

    @Test
    public void testEqualsInstanceOfAnotherClass() {
        CallStatePair pair = new CallStatePair(TYPE_CALL_ASSIST, STATE_CALL_IDLE);
        Assert.assertNotEquals(pair, ECallType.TYPE_CALL_ACNCALL);
    }

    @Test
    public void testEqualsClassFieldsDoesNotMatch() {
        CallStatePair firstPair = new CallStatePair(TYPE_CALL_ASSIST, STATE_CALL_IDLE);
        CallStatePair secondPair = new CallStatePair(TYPE_CALL_IVA, STATE_CALL_IDLE);
        CallStatePair thirdPair = new CallStatePair(TYPE_CALL_ASSIST, STATE_CALL_SNA);
        Assert.assertNotEquals(firstPair, secondPair);
        Assert.assertNotEquals(firstPair, thirdPair);
    }
}
