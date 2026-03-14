/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static com.fca.uconnect.managers.IUserDataManager.BTProfile.A2DP;
import static com.fca.uconnect.managers.IUserDataManager.BTProfile.HFP;
import static com.fca.uconnect.managers.IUserDataManager.BTProfile.PBAP;
import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.ACTIVE;
import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.DIALING;
import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.IDLE;
import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.ON_HOLD;
import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.RINGING;
import static com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus.WAITING;
import static com.mitsubishielectric.ahu.appservice.fcauserdataservice.LogUtil.ordinalToBtProfileString;
import static com.mitsubishielectric.ahu.appservice.fcauserdataservice.LogUtil.ordinalToDmPhoneStatusString;
import static com.mitsubishielectric.ahu.appservice.fcauserdataservice.LogUtil.ordinalToPhoneCallStatusString;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.CALL_ACTIVED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.CALL_ENDED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.CALL_HELD;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.INCOMING_CALL;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.OUTGOING_CALL;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.PHONE_DISCONNECTED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus.PHONE_READY;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import static java.lang.Integer.MAX_VALUE;
import static java.lang.Integer.MIN_VALUE;

import android.util.Pair;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;

@RunWith(PowerMockRunner.class)
public class LogUtilTest {

    /** <first is input, second is expected_output> */
    private static final ArrayList<Pair<Integer, String>> BT_TEST_DATA =
            new ArrayList<Pair<Integer, String>>() {{
                add(new Pair<>(HFP.ordinal(), HFP.toString()));
                add(new Pair<>(A2DP.ordinal(), A2DP.toString()));
                add(new Pair<>(PBAP.ordinal(), PBAP.toString()));
                add(new Pair<>(MIN_VALUE, "BTProfile(" + MIN_VALUE + ")"));
                add(new Pair<>(MAX_VALUE, "BTProfile(" + MAX_VALUE + ")"));
            }};

    /** <first is input, second is expected_output> */
    private static final ArrayList<Pair<Integer, String>> PHONE_CALL_STS_TEST_DATA =
            new ArrayList<Pair<Integer, String>>() {{
                add(new Pair<>(IDLE.ordinal(), IDLE.toString()));
                add(new Pair<>(DIALING.ordinal(), DIALING.toString()));
                add(new Pair<>(ACTIVE.ordinal(), ACTIVE.toString()));
                add(new Pair<>(ON_HOLD.ordinal(), ON_HOLD.toString()));
                add(new Pair<>(RINGING.ordinal(), RINGING.toString()));
                add(new Pair<>(WAITING.ordinal(), WAITING.toString()));
                add(new Pair<>(MIN_VALUE, "PhoneCallStatus(" + MIN_VALUE + ")"));
                add(new Pair<>(MAX_VALUE, "PhoneCallStatus(" + MAX_VALUE + ")"));
            }};

    /** <first is input, second is expected_output> */
    private static final ArrayList<Pair<Integer, String>> DM_PHONE_STS_TEST_DATA =
            new ArrayList<Pair<Integer, String>>() {{
                add(new Pair<>(PHONE_READY.toNumber(), PHONE_READY.toString()));
                add(new Pair<>(PHONE_DISCONNECTED.toNumber(), PHONE_DISCONNECTED.toString()));
                add(new Pair<>(INCOMING_CALL.toNumber(), INCOMING_CALL.toString()));
                add(new Pair<>(OUTGOING_CALL.toNumber(), OUTGOING_CALL.toString()));
                add(new Pair<>(CALL_ACTIVED.toNumber(), CALL_ACTIVED.toString()));
                add(new Pair<>(CALL_HELD.toNumber(), CALL_HELD.toString()));
                add(new Pair<>(CALL_ENDED.toNumber(), CALL_ENDED.toString()));
                add(new Pair<>(MIN_VALUE, "PhoneStatus(" + MIN_VALUE + ")"));
                add(new Pair<>(MAX_VALUE, "PhoneStatus(" + MAX_VALUE + ")"));
            }};

    @Test
    public void REF_19464_UT_001_LogUtil_constructor() {
        assertNotNull(new LogUtil());
    }

    @Test
    public void REF_19464_UT_002_LogUtil_ordinalToBtProfileString() {
        for (Pair<Integer, String> entry : BT_TEST_DATA) {
            assertEquals(entry.second, ordinalToBtProfileString(entry.first));
        }
    }

    @Test
    public void REF_19464_UT_003_LogUtil_ordinalToPhoneCallStatusString() {
        for (Pair<Integer, String> entry : PHONE_CALL_STS_TEST_DATA) {
            assertEquals(entry.second, ordinalToPhoneCallStatusString(entry.first));
        }
    }

    @Test
    public void REF_19464_UT_004_LogUtil_ordinalToDmPhoneStatusString() {
        for (Pair<Integer, String> entry : DM_PHONE_STS_TEST_DATA) {
            assertEquals(entry.second, ordinalToDmPhoneStatusString(entry.first));
        }
    }

}
