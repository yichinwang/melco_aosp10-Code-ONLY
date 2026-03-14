package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

import org.junit.Test;

import static org.junit.Assert.*;

public class CallStateDataTest {

    private static final ECallType mCallType = ECallType.TYPE_CALL_ASSIST;
    private static final ECallStatus mCallStatus = ECallStatus.STATE_CALL_CALL_ENDED;

    private CallStateData mCallStateData = new CallStateData(mCallType, mCallStatus);

    @Test
    public void getCallType() {
        assertEquals(mCallStateData.getCallType(), mCallType);
    }

    @Test
    public void getCallStatus() {
        assertEquals(mCallStateData.getCallStatus(), mCallStatus);
    }
}
