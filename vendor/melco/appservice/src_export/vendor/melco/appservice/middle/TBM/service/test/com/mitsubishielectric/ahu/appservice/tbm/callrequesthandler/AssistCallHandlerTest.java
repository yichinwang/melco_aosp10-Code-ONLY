/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_DIALING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_IDLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_INCOMING_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_LOADING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_MENU;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_NO_CALL;

import static junit.framework.Assert.assertFalse;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

import junit.framework.Assert;

@RunWith(MockitoJUnitRunner.class)
public class AssistCallHandlerTest {
    @Mock
    private IAssistCallMaker mAssistCallMakerMock;

    @Mock
    private IAssistCallStarter mAssistCallStarterMock;

    @Mock
    private IAssistCallCanceller mAssistCallCancellerMock;

    @Mock
    private IAssistCallTerminator mAssistCallTerminatorMock;

    @Mock
    private IACallEnableControl mACallEnableControlMock;

    private AssistCallHandler uut;


    @Before
    public void setUp() {
        uut = new AssistCallHandler(mAssistCallMakerMock, mAssistCallStarterMock,
                mAssistCallCancellerMock, mAssistCallTerminatorMock, mACallEnableControlMock,
                EArchitectureType.ATL_MI);
    }

    @Test(expected = NullPointerException.class)
    public void testNullArguments() {
        uut = new AssistCallHandler(null, null, null, null, null, EArchitectureType.ATL_MI);
    }

    @Test
    public void testMakeCallDisabled() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(false);
        assertFalse(uut.makeAssistCall(ECallType.TYPE_CALL_ASSIST));
        verifyZeroInteractions(mAssistCallMakerMock);
    }

    @Test
    public void testMakeCallSuccess() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallMakerMock.makeAssistCall(any(ECallRequest.class))).thenReturn(true);
        assertTrue(uut.makeAssistCall(ECallType.TYPE_CALL_ASSIST));
    }

    @Test
    public void testMakeCallFail() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallMakerMock.makeAssistCall(any(ECallRequest.class))).thenReturn(false);
        assertFalse(uut.makeAssistCall(ECallType.TYPE_CALL_ASSIST_1));
    }

    @Test
    public void testMakeCallWrongRequest() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        assertFalse(uut.makeAssistCall(ECallType.TYPE_CALL_ECALL));
    }

    @Test
    public void testStartCallDisabled() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(false);
        assertFalse(uut.startAssistCall());
        verifyZeroInteractions(mAssistCallStarterMock);
    }

    @Test
    public void testStartUninitialisedCall() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        assertFalse(uut.startAssistCall());
    }

    @Test
    public void testStartCallFail() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallStarterMock.startAssistCall(any(ECallRequest.class))).thenReturn(false);

        // when
        final boolean actual = uut.startAssistCall();

        // then
        assertFalse(actual);
        verify(mAssistCallStarterMock).startAssistCall(ECallRequest.CALL_REQUEST_NO_CALL);
    }

    @Test
    public void testStartCallSwSuccess() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallStarterMock.startAssistCall(any(ECallRequest.class))).thenReturn(true);
        uut.makeAssistCall(ECallType.TYPE_CALL_ASSIST);
        assertTrue(uut.startAssistCall());
        verify(mAssistCallStarterMock).startAssistCall(ECallRequest.CALL_REQUEST_B_CALL);
    }

    @Test
    public void testStartCallHwSuccess() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallStarterMock.startAssistCall(any(ECallRequest.class))).thenReturn(true);
        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, STATE_CALL_LOADING);
        assertTrue(uut.startAssistCall());
        verify(mAssistCallStarterMock).startAssistCall(ECallRequest.CALL_REQUEST_B_CALL);
    }

    @Test
    public void testCancelCallDisabled() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(false);
        assertFalse(uut.cancelAssistCall());
        verifyZeroInteractions(mAssistCallCancellerMock);
    }

    @Test
    public void testCancelCallFail() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallCancellerMock.cancelAssistCall(any(ECallRequest.class))).thenReturn(false);
        assertFalse(uut.cancelAssistCall());
        verify(mAssistCallCancellerMock).cancelAssistCall(ECallRequest.CALL_REQUEST_NO_CALL);
    }

    @Test
    public void testCancelCallSuccess() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallCancellerMock.cancelAssistCall(any(ECallRequest.class))).thenReturn(true);
        uut.onCallStateChanged(TYPE_CALL_NO_CALL, STATE_CALL_CALL_NOT_AVAILABLE);
        assertTrue(uut.cancelAssistCall());
        verify(mAssistCallCancellerMock).cancelAssistCall(ECallRequest.CALL_REQUEST_NO_CALL);
    }

    @Test
    public void testCancelCallSuccessFromAssistMenuHkCase() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallCancellerMock.cancelAssistCall(any(ECallRequest.class))).thenReturn(true);
        uut.onCallStateChanged(TYPE_CALL_NO_CALL, STATE_CALL_MENU);
        assertTrue(uut.cancelAssistCall());
        verify(mAssistCallCancellerMock).cancelAssistCall(ECallRequest.CALL_REQUEST_B_CALL);
    }

    @Test
    public void testCancelCallSuccessFromAssistMenuSkCase() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallCancellerMock.cancelAssistCall(any(ECallRequest.class))).thenReturn(true);
        uut.onCallStateChanged(TYPE_CALL_NO_CALL, STATE_CALL_IDLE);
        assertTrue(uut.cancelAssistCall());
        verify(mAssistCallCancellerMock).cancelAssistCall(ECallRequest.CALL_REQUEST_B_CALL);
    }

    @Test
    public void testTerminateCallDisabled() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(false);
        assertFalse(uut.terminateAssistCall());
        verifyZeroInteractions(mAssistCallTerminatorMock);
    }

    @Test
    public void testTerminateUninitialisedCall() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);

        // when
        final boolean actual = uut.terminateAssistCall();

        // then
        assertFalse(actual);
        verifyZeroInteractions(mAssistCallTerminatorMock);
    }

    @Test
    public void testTerminateCallFail() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallTerminatorMock.terminateAssistCall(any(ECallRequest.class))).
                thenReturn(false);

        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, STATE_CALL_LOADING);

        // when
        final boolean actual = uut.terminateAssistCall();

        // then
        assertFalse(actual);
        verify(mAssistCallTerminatorMock).terminateAssistCall(any());
    }

    @Test
    public void testTerminateCallSuccess() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallTerminatorMock.terminateAssistCall(any(ECallRequest.class))).
                thenReturn(true);

        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, STATE_CALL_LOADING);

        // when
        final boolean actual = uut.terminateAssistCall();

        // then
        assertTrue(actual);
        verify(mAssistCallTerminatorMock).terminateAssistCall(any());
    }

    @Test
    public void testTerminateCallComplex() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);

        final List<ECallStatus> givenEnablingStatuses = Arrays.asList(
            STATE_CALL_LOADING,
            STATE_CALL_MENU,
            STATE_CALL_DIALING,
            STATE_CALL_INCOMING_CALL
        );

        final List<ECallStatus> givenAnotherStatuses =
                new ArrayList<>(Arrays.asList(ECallStatus.values()));
        givenAnotherStatuses.removeAll(givenEnablingStatuses);

        for (ECallStatus enbStatus : givenEnablingStatuses) {
            // when
            uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, enbStatus);
            uut.terminateAssistCall();

            // then
            verify(mAssistCallTerminatorMock).terminateAssistCall(any());
            reset(mAssistCallTerminatorMock);

            for (ECallStatus anthStatus : givenAnotherStatuses) {
                // when
                uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, anthStatus);
                uut.terminateAssistCall();

                // then
                verify(mAssistCallTerminatorMock).terminateAssistCall(any());
                reset(mAssistCallTerminatorMock);
            }
        }
    }

    @Test
    public void testStartB1CallSuccess() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallStarterMock.startAssistCall(any(ECallRequest.class))).thenReturn(true);

        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, STATE_CALL_LOADING);

        // when
        final boolean actual = uut.startAssistCall();

        assertTrue(actual);
        verify(mAssistCallStarterMock).startAssistCall(ECallRequest.CALL_REQUEST_B1_CALL);
    }

    @Test
    public void testStartB2CallSuccess() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallStarterMock.startAssistCall(any(ECallRequest.class))).thenReturn(true);

        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2, STATE_CALL_LOADING);

        // when
        final boolean actual = uut.startAssistCall();

        assertTrue(actual);
        verify(mAssistCallStarterMock).startAssistCall(ECallRequest.CALL_REQUEST_B2_CALL);
    }

    @Test
    public void testStartB3CallSuccess() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallStarterMock.startAssistCall(any(ECallRequest.class))).thenReturn(true);

        uut.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, STATE_CALL_LOADING);

        // when
        final boolean actual = uut.startAssistCall();

        assertTrue(actual);
        verify(mAssistCallStarterMock).startAssistCall(ECallRequest.CALL_REQUEST_B3_CALL);
    }

    @Test
    public void testTerminateAfterNoCall() {
        uut.onCallStateChanged(TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_SNA);
        uut.onCallStateChanged(TYPE_CALL_NO_CALL, STATE_CALL_IDLE);
        Assert.assertFalse(uut.terminateAssistCall());
    }

    @Test
    public void testAssistCallHandlerPNet() {
        when(mACallEnableControlMock.isACallEnabled()).thenReturn(true);
        when(mAssistCallMakerMock.makeAssistCall(any(ECallRequest.class))).thenReturn(true);
        when(mAssistCallStarterMock.startAssistCall(any(ECallRequest.class))).thenReturn(true);
        uut = new AssistCallHandler(mAssistCallMakerMock, mAssistCallStarterMock,
                mAssistCallCancellerMock, mAssistCallTerminatorMock, mACallEnableControlMock,
                EArchitectureType.PNET);
        Assert.assertTrue(uut.makeAssistCall(ECallType.TYPE_CALL_ASSIST_4));
        Assert.assertTrue(uut.startAssistCall());
    }
}
