/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_B4_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_E_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction.START;
import static com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction.TERMINATE;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

import org.junit.Assert;
import org.junit.Test;

public class PNetCallRequestPairTest {

    @Test
    public void testGetters() {
        PNetCallRequestPair pair = new PNetCallRequestPair(CALL_REQUEST_E_CALL, START);
        Assert.assertEquals(CALL_REQUEST_E_CALL, pair.getCallRequest());
        Assert.assertEquals(START, pair.getCallAction());
    }

    @Test
    public void testEqualsTheSameObject() {
        PNetCallRequestPair pair = new PNetCallRequestPair(CALL_REQUEST_E_CALL, START);
        Assert.assertEquals(pair, pair);
    }

    @Test
    public void testEqualsNull() {
        PNetCallRequestPair pair = new PNetCallRequestPair(CALL_REQUEST_E_CALL, START);
        Assert.assertNotEquals(pair, null);
    }

    @Test
    public void testEqualsInstanceOfAnotherClass() {
        PNetCallRequestPair pair = new PNetCallRequestPair(CALL_REQUEST_E_CALL, START);
        Assert.assertNotEquals(pair, ECallType.TYPE_CALL_ACNCALL);
    }

    @Test
    public void testEqualsClassFieldsDoesNotMatch() {
        PNetCallRequestPair firstPair = new PNetCallRequestPair(CALL_REQUEST_E_CALL, START);
        PNetCallRequestPair secondPair = new PNetCallRequestPair(CALL_REQUEST_B4_CALL, START);
        PNetCallRequestPair thirdPair = new PNetCallRequestPair(CALL_REQUEST_E_CALL, TERMINATE);
        Assert.assertNotEquals(firstPair, secondPair);
        Assert.assertNotEquals(firstPair, thirdPair);
    }
}
