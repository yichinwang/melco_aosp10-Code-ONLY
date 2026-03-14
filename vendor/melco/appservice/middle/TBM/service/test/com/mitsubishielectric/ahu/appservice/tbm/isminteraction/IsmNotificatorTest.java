/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.NoCallHandler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class IsmNotificatorTest {
    @Mock
    private IIsmCallNotification mCallNotificationMock;

    @Mock
    private NoCallHandler mNoCallHandler;

    private IsmNotificator uut;

    @Before
    public void init() {
        uut = new IsmNotificator(mCallNotificationMock, mNoCallHandler);
    }

    @Test(expected = NullPointerException.class)
    public void invalidIsmCallNotificationTest() {
        new IsmNotificator(null, mNoCallHandler);
    }

    @Test
    public void aCallOffTest() {
        // B_CALL
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);
        // B1_CALL
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_IDLE);
        // B2_CALL
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_IDLE);
        // B3_CALL
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_IDLE);
        // IVA_CALL
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_IDLE);

        verify(mCallNotificationMock, times(5)).aCallStateChanged(EACallStatus.OFF);
    }

    @Test
    public void aCallOnTest() {
        // B_CALL
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_DIALING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_ATTEMPT_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_ENDED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALLBACK_WAIT);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_INCOMING_CALL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_MENU);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_SNA);

        // B1_CALL
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_DIALING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_ATTEMPT_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_CALL_ENDED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_CALLBACK_WAIT);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_INCOMING_CALL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_MENU);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_CALL_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_SNA);
        // B2_CALL
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_DIALING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_ATTEMPT_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_CALL_ENDED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_CALLBACK_WAIT);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_INCOMING_CALL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_MENU);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_CALL_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_SNA);
        // B3_CALL
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_DIALING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_ATTEMPT_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_CALL_ENDED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_CALLBACK_WAIT);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_INCOMING_CALL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_MENU);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_CALL_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_SNA);

        // IVA_CALL
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_DIALING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_ATTEMPT_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_CALL_ENDED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_CALLBACK_WAIT);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_INCOMING_CALL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_MENU);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_CALL_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_SNA);

        verify(mCallNotificationMock, times(55)).aCallStateChanged(EACallStatus.ON);
    }

    @Test
    public void eCallOffTriggeredByCallStateTest() {
        // E_Call
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_IDLE);

        // ACN_Call
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_IDLE);


        verify(mCallNotificationMock, times(2)).eCallStateChanged(EECallStatus.OFF);
    }

    @Test
    public void eCallPrivateOnTest() {
        // E_Call
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_ATTEMPT_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ENDED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALLBACK_WAIT);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_INCOMING_CALL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_MENU);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_SNA);
        // ACN_Call
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_DIALING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_ATTEMPT_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_CALL_ENDED);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_CALLBACK_WAIT);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_INCOMING_CALL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_MENU);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_CALL_FAIL);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_SNA);

        verify(mCallNotificationMock, times(22)).eCallStateChanged(EECallStatus.PRIVATE_ON);
    }

    @Test
    public void eCallOffTriggeredBySosCallTypeTest() {
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        uut.onSosCallStateChanged(
                SOSCallType.TYPE_SOSCALL_INITIALIZATION, SOSCallStatus.STATE_SOSCALL_SNA);
        uut.onSosCallStateChanged(
                SOSCallType.TYPE_SOSCALL_NO_ACTIVE_SOS_CALL, SOSCallStatus.STATE_SOSCALL_SNA);
        uut.onSosCallStateChanged(
                SOSCallType.TYPE_SOSCALL_CALLBACK_WAIT, SOSCallStatus.STATE_SOSCALL_SNA);
        verify(mCallNotificationMock).eCallStateChanged(EECallStatus.PRIVATE_ON);
        verifyNoMoreInteractions(mCallNotificationMock);

        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        verify(mCallNotificationMock).eCallStateChanged(EECallStatus.OFF);
        verify(mCallNotificationMock).aCallStateChanged(EACallStatus.OFF);
        verifyNoMoreInteractions(mCallNotificationMock);

        uut.onSosCallStateChanged(
                SOSCallType.TYPE_SOSCALL_MANUAL_SOS_CALL, SOSCallStatus.STATE_SOSCALL_SNA);
        verify(mCallNotificationMock).eCallStateChanged(EECallStatus.LEGISLATIVE_ON);
        verifyNoMoreInteractions(mCallNotificationMock);

        uut.onSosCallStateChanged(
                SOSCallType.TYPE_SOSCALL_INITIALIZATION, SOSCallStatus.STATE_SOSCALL_SNA);
        verify(mCallNotificationMock, times(2)).eCallStateChanged(EECallStatus.OFF);
        verifyNoMoreInteractions(mCallNotificationMock);
    }

    @Test
    public void eCallLegislativeOnTest() {
        uut.onSosCallStateChanged(
                SOSCallType.TYPE_SOSCALL_MANUAL_SOS_CALL, SOSCallStatus.STATE_SOSCALL_SNA);
        uut.onSosCallStateChanged(
                SOSCallType.TYPE_SOSCALL_AUTOMATIC_SOS_CALL, SOSCallStatus.STATE_SOSCALL_SNA);
        uut.onSosCallStateChanged(
                SOSCallType.TYPE_SOSCALL_CALLBACK_SOS_CALL, SOSCallStatus.STATE_SOSCALL_SNA);
        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);

        verify(mCallNotificationMock, times(3)).eCallStateChanged(EECallStatus.LEGISLATIVE_ON);
        verify(mCallNotificationMock, times(1)).aCallStateChanged(EACallStatus.OFF);
        verifyNoMoreInteractions(mCallNotificationMock);
    }

    @Test
    public void testOnCallStateChangedNoCall() {
        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_DIALING);
        verifyZeroInteractions(mCallNotificationMock);

        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_MENU);
        verify(mCallNotificationMock, times(1)).aCallStateChanged(EACallStatus.ON);

        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        verify(mCallNotificationMock, times(1)).eCallStateChanged(EECallStatus.OFF);
        verify(mCallNotificationMock, times(1)).aCallStateChanged(EACallStatus.OFF);
    }

    @Test
    public void testOnCallStateChangedInvalidCallType() {
        uut.onCallStateChanged(ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_SNA);
        verifyZeroInteractions(mCallNotificationMock);
    }

    @Test
    public void testTransitionFromLegislativeOnToOff() {
        uut.onSosCallStateChanged(
                SOSCallType.TYPE_SOSCALL_MANUAL_SOS_CALL, SOSCallStatus.STATE_SOSCALL_SNA);
        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        verifyZeroInteractions(mNoCallHandler);
        verify(mCallNotificationMock, times(1)).eCallStateChanged(EECallStatus.LEGISLATIVE_ON);
        verify(mCallNotificationMock, times(1)).aCallStateChanged(EACallStatus.OFF);
        verifyNoMoreInteractions(mCallNotificationMock);

        uut.onSosCallStateChanged(
                SOSCallType.TYPE_SOSCALL_NO_ACTIVE_SOS_CALL, SOSCallStatus.STATE_SOSCALL_SNA);
        verify(mCallNotificationMock, times(1)).eCallStateChanged(EECallStatus.OFF);
        verifyNoMoreInteractions(mCallNotificationMock);
    }

    @Test
    public void testActualECallEnd() {
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_IDLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        verify(mNoCallHandler, times(1)).resetCallRequest();
        verifyNoMoreInteractions(mNoCallHandler);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_DIALING);
        verifyNoMoreInteractions(mNoCallHandler);
    }

    @Test
    public void testActualACallEnd() {
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_DIALING);
        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        verify(mNoCallHandler, times(1)).resetCallRequest();
        verifyNoMoreInteractions(mNoCallHandler);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
        verifyNoMoreInteractions(mNoCallHandler);
    }

    @Test
    public void testIvaCallCollisionResolution() {
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_IDLE);
        uut.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        verify(mCallNotificationMock).eCallStateChanged(EECallStatus.PRIVATE_ON);
        verify(mCallNotificationMock).aCallStateChanged(EACallStatus.OFF);
        verifyNoMoreInteractions(mCallNotificationMock);

        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_IDLE);
        verify(mCallNotificationMock, times(2)).aCallStateChanged(EACallStatus.OFF);
        verify(mCallNotificationMock).eCallStateChanged(EECallStatus.OFF);
        verifyNoMoreInteractions(mCallNotificationMock);
    }
}
