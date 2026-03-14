package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class CallStateCollectorTest {

    private CallStateCollector mCollector = new CallStateCollector();

    @Test
    public void finish_expectedFalseStatusNotChanged() {
        final ECallType callType1 = ECallType.TYPE_CALL_ASSIST;
        final ECallType callType2 = ECallType.TYPE_CALL_ASSIST_1;

        final ECallStatus callStatus1 = ECallStatus.STATE_CALL_ATTEMPT_FAIL;
        final ECallStatus callStatus2 = ECallStatus.STATE_CALL_ATTEMPT_FAIL;

        mCollector.addItem(callType1, callStatus1);
        mCollector.addItem(callType2, callStatus2);

        assertFalse(mCollector.finished());
    }

    @Test
    public void finish_expectedFalseTypeNotChanged() {
        final ECallType callType1 = ECallType.TYPE_CALL_ASSIST;
        final ECallType callType2 = ECallType.TYPE_CALL_ASSIST;

        final ECallStatus callStatus1 = ECallStatus.STATE_CALL_ATTEMPT_FAIL;
        final ECallStatus callStatus2 = ECallStatus.STATE_CALL_CALL_ENDED;

        mCollector.addItem(callType1, callStatus1);
        mCollector.addItem(callType2, callStatus2);

        assertFalse(mCollector.finished());
    }

    @Test
    public void finish_expectedTrue() {
        final ECallType callType1 = ECallType.TYPE_CALL_ASSIST;
        final ECallType callType2 = ECallType.TYPE_CALL_ASSIST_1;

        final ECallStatus callStatus1 = ECallStatus.STATE_CALL_ATTEMPT_FAIL;
        final ECallStatus callStatus2 = ECallStatus.STATE_CALL_CALL_ESTABLISHED;

        mCollector.addItem(callType1, callStatus1);
        mCollector.addItem(callType2, callStatus2);

        assertTrue(mCollector.finished());
    }

    @Test
    public void getWaitList() {
        final int IDX = 0;
        final int expectedSize = 1;

        final ECallType callType = ECallType.TYPE_CALL_ASSIST;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_ATTEMPT_FAIL;

        mCollector.addItem(callType, callStatus);

        List<CallStateData> result = mCollector.getWaitList();

        assertEquals(result.size(), expectedSize);
        assertEquals(result.get(IDX).getCallType(), callType);
        assertEquals(result.get(IDX).getCallStatus(), callStatus);
    }

    @Test
    public void initialize() {
        final int expectedSize = 1;
        final int expectedIdx = 0;

        final ECallType callType1 = ECallType.TYPE_CALL_ASSIST;
        final ECallType callType2 = ECallType.TYPE_CALL_ASSIST_1;

        final ECallStatus callStatus1 = ECallStatus.STATE_CALL_ATTEMPT_FAIL;
        final ECallStatus callStatus2 = ECallStatus.STATE_CALL_CALL_ESTABLISHED;

        mCollector.addItem(callType1, callStatus1);
        mCollector.initialize(callType2, callStatus2);


        List<CallStateData> result = mCollector.getWaitList();

        assertEquals(result.size(), expectedSize);
        assertEquals(result.get(expectedIdx).getCallType(), callType2);
        assertEquals(result.get(expectedIdx).getCallStatus(), callStatus2);
    }
}
