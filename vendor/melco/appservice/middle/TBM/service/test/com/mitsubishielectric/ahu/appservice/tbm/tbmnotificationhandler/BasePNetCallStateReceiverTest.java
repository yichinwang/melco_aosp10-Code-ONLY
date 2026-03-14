/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_ATTEMPT_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALLBACK_WAIT;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALL_ENDED;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALL_ESTABLISHED;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALL_UPGRADE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_DIALING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_IDLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_INCOMING_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_LOADING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_MENU;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_SNA;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ACNCALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST_1;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST_2;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST_3;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST_4;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_CALLBACK;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_CONCIERGE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ECALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_NO_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_SNA;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Test;

public class BasePNetCallStateReceiverTest {

    private final TestReceiver mTestReceiver = new TestReceiver();

    @Test
    public void testBaseCallStateReceiver() {
        Assert.assertFalse(mTestReceiver.getProvisioningFromByte((byte) 0));
        Assert.assertTrue(mTestReceiver.getProvisioningFromByte((byte) 1));

        Assert.assertEquals(TYPE_CALL_SNA, mTestReceiver.getCallTypeFromByte((byte) -1));
        Assert.assertEquals(TYPE_CALL_NO_CALL, mTestReceiver.getCallTypeFromByte((byte) 0));
        Assert.assertEquals(TYPE_CALL_ASSIST, mTestReceiver.getCallTypeFromByte((byte) 1));
        Assert.assertEquals(TYPE_CALL_CONCIERGE, mTestReceiver.getCallTypeFromByte((byte) 2));
        Assert.assertEquals(TYPE_CALL_ECALL, mTestReceiver.getCallTypeFromByte((byte) 3));
        Assert.assertEquals(TYPE_CALL_CALLBACK, mTestReceiver.getCallTypeFromByte((byte) 4));
        Assert.assertEquals(TYPE_CALL_ACNCALL, mTestReceiver.getCallTypeFromByte((byte) 5));
        Assert.assertEquals(TYPE_CALL_ASSIST_1, mTestReceiver.getCallTypeFromByte((byte) 7));
        Assert.assertEquals(TYPE_CALL_ASSIST_2, mTestReceiver.getCallTypeFromByte((byte) 8));
        Assert.assertEquals(TYPE_CALL_ASSIST_3, mTestReceiver.getCallTypeFromByte((byte) 9));
        Assert.assertEquals(TYPE_CALL_ASSIST_4, mTestReceiver.getCallTypeFromByte((byte) 10));
        Assert.assertEquals(TYPE_CALL_SNA, mTestReceiver.getCallTypeFromByte((byte) 15));

        Assert.assertEquals(STATE_CALL_SNA,
                mTestReceiver.getCallStatusFromByte((byte) -1));
        Assert.assertEquals(STATE_CALL_CALL_NOT_AVAILABLE,
                mTestReceiver.getCallStatusFromByte((byte) 0));
        Assert.assertEquals(STATE_CALL_IDLE,
                mTestReceiver.getCallStatusFromByte((byte) 1));
        Assert.assertEquals(STATE_CALL_DIALING,
                mTestReceiver.getCallStatusFromByte((byte) 2));
        Assert.assertEquals(STATE_CALL_ATTEMPT_FAIL,
                mTestReceiver.getCallStatusFromByte((byte) 3));
        Assert.assertEquals(STATE_CALL_CALL_ESTABLISHED,
                mTestReceiver.getCallStatusFromByte((byte) 4));
        Assert.assertEquals(STATE_CALL_CALL_FAIL,
                mTestReceiver.getCallStatusFromByte((byte) 5));
        Assert.assertEquals(STATE_CALL_CALL_ENDED,
                mTestReceiver.getCallStatusFromByte((byte) 6));
        Assert.assertEquals(STATE_CALL_CALLBACK_WAIT,
                mTestReceiver.getCallStatusFromByte((byte) 7));
        Assert.assertEquals(STATE_CALL_INCOMING_CALL,
                mTestReceiver.getCallStatusFromByte((byte) 8));
        Assert.assertEquals(STATE_CALL_LOADING,
                mTestReceiver.getCallStatusFromByte((byte) 9));
        Assert.assertEquals(STATE_CALL_MENU,
                mTestReceiver.getCallStatusFromByte((byte) 10));
        Assert.assertEquals(STATE_CALL_CALL_UPGRADE,
                mTestReceiver.getCallStatusFromByte((byte) 11));
        Assert.assertEquals(STATE_CALL_SNA,
                mTestReceiver.getCallStatusFromByte((byte) 15));
    }

    private static class TestReceiver extends BasePNetCallStateReceiver {

        @Override
        public void onCpuCommand(CpuCommand command) {
        }
    }
}
