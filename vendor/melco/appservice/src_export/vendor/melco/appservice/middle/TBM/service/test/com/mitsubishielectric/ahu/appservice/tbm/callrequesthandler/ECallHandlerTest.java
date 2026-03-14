/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_DIALING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_IDLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_INCOMING_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_LOADING;

import static junit.framework.Assert.assertFalse;
import static junit.framework.TestCase.assertTrue;

import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.hmiinteraction.PhoneIconSwitcher;
import com.mitsubishielectric.ahu.appservice.tbm.timercontroller.TimerController;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class ECallHandlerTest {
    @Mock
    private IECallMaker mECallMakerMock;

    @Mock
    private IECallCanceller mECallCancellerMock;

    @Mock
    private IECallTerminator mECallTerminatorMock;

    @Mock
    private TimerController mTimerControllerMock;

    @Mock
    private PhoneIconSwitcher mPhoneIconSwitcher;

    private ECallHandler uut;

    @Test(expected = NullPointerException.class)
    public void testCallMakerIsNull() {
        uut = new ECallHandler(null, mECallCancellerMock,
                mECallTerminatorMock, mTimerControllerMock, false, mPhoneIconSwitcher);
    }

    @Test(expected = NullPointerException.class)
    public void testCallCancellerIsNull() {
        uut = new ECallHandler(mECallMakerMock, null,
                mECallTerminatorMock, mTimerControllerMock, false, mPhoneIconSwitcher);
    }

    @Test(expected = NullPointerException.class)
    public void testCallTerminatorIsNull() {
        uut = new ECallHandler(mECallMakerMock, mECallCancellerMock,
                null, mTimerControllerMock, false, mPhoneIconSwitcher);
    }

    @Test(expected = NullPointerException.class)
    public void testTimerControllerIsNull() {
        uut = new ECallHandler(mECallMakerMock, mECallCancellerMock,
                mECallTerminatorMock, null, false, mPhoneIconSwitcher);
    }

    @Test
    public void testMakeCallSuccess() {
        initECallHandler(true);
        when(mECallMakerMock.makeECall()).thenReturn(true);
        assertTrue(uut.makeECall());
        verify(mTimerControllerMock, times(1)).onCallActionMake();
    }

    @Test
    public void testMakeCallFail() {
        initECallHandler(true);
        when(mECallMakerMock.makeECall()).thenReturn(false);
        assertFalse(uut.makeECall());
        verifyZeroInteractions(mTimerControllerMock);
    }

    @Test
    public void testMakeCallDisabled() {
        initECallHandler(false);
        assertFalse(uut.makeECall());
        verifyZeroInteractions(mTimerControllerMock);
        verifyZeroInteractions(mECallMakerMock);
    }

    @Test
    public void testCancelCallFail() {
        initECallHandler(true);
        assertFalse(uut.cancelECall());
        verifyZeroInteractions(mECallCancellerMock);
        verifyZeroInteractions(mTimerControllerMock);
    }

    @Test
    public void testCancelCallDisabled() {
        initECallHandler(false);
        assertFalse(uut.cancelECall());
        verifyZeroInteractions(mECallCancellerMock);
        verifyZeroInteractions(mTimerControllerMock);
    }

    @Test
    public void testTerminateECallSuccess() {
        initECallHandler(true);
        assertFalse(uut.terminateECall());
    }

    @Test
    public void testTerminateECallAfterInitWithCallStsLoadingAndTerminateResultIsTrue() {
        final ECallType callType = ECallType.TYPE_CALL_ECALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_LOADING;

        initECallHandler(true);
        uut.onCallStateChanged(callType, callStatus);

        when(mECallTerminatorMock.terminateECall()).thenReturn(true);
        assertTrue(uut.terminateECall());
    }

    @Test
    public void testTerminateECallAfterInitWithCallStsLoadingAndTerminateResultIsFalse() {
        final ECallType callType = ECallType.TYPE_CALL_ECALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_LOADING;

        initECallHandler(true);
        uut.onCallStateChanged(callType, callStatus);

        when(mECallTerminatorMock.terminateECall()).thenReturn(false);
        assertFalse(uut.terminateECall());
    }

    @Test
    public void testTerminateECallAfterInitWithCallStsDialingAndTerminateResultIsTrue() {
        final ECallType callType = ECallType.TYPE_CALL_ECALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_DIALING;

        initECallHandler(true);
        uut.onCallStateChanged(callType, callStatus);

        when(mECallTerminatorMock.terminateECall()).thenReturn(true);
        assertTrue(uut.terminateECall());
    }

    @Test
    public void testTerminateECallAfterInitWithCallStsDialingAndTerminateResultIsFalse() {
        final ECallType callType = ECallType.TYPE_CALL_ECALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_DIALING;

        initECallHandler(true);
        uut.onCallStateChanged(callType, callStatus);

        when(mECallTerminatorMock.terminateECall()).thenReturn(false);
        assertFalse(uut.terminateECall());
    }

    @Test
    public void testCancelECallAfterInitWithCallStsLoadingAndCancelResultIsTrue() {
        final ECallType callType = ECallType.TYPE_CALL_ECALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_LOADING;

        initECallHandler(true);
        uut.onCallStateChanged(callType, callStatus);

        when(mECallCancellerMock.cancelECall()).thenReturn(true);
        assertTrue(uut.cancelECall());
        verify(mTimerControllerMock, times(1)).onCallActionCancel();
    }

    @Test
    public void testCancelACNCallAfterInitWithCallStsLoadingAndCancelResultIsTrue() {
        final ECallType callType = ECallType.TYPE_CALL_ACNCALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_LOADING;

        initECallHandler(true);
        uut.onCallStateChanged(callType, callStatus);

        when(mECallCancellerMock.cancelECall()).thenReturn(true);
        assertTrue(uut.cancelECall());
        verify(mTimerControllerMock, times(1)).onCallActionCancel();
    }

    @Test
    public void testCancelECallAfterInitWithCallStsLoadingAndCancelResultIsFalse() {
        final ECallType callType = ECallType.TYPE_CALL_ECALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_LOADING;

        initECallHandler(true);
        uut.onCallStateChanged(callType, callStatus);

        when(mECallCancellerMock.cancelECall()).thenReturn(false);
        assertFalse(uut.cancelECall());
        verifyZeroInteractions(mTimerControllerMock);
    }

    @Test
    public void testCancelECallAfterInitWithCallStsDialingAndCancelResultIsTrue() {
        final ECallType callType = ECallType.TYPE_CALL_ECALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_DIALING;

        initECallHandler(true);
        uut.onCallStateChanged(callType, callStatus);

        when(mECallCancellerMock.cancelECall()).thenReturn(true);
        assertTrue(uut.cancelECall());
        verify(mTimerControllerMock, times(1)).onCallActionCancel();
    }

    @Test
    public void testCancelECallAfterInitWithCallStsDialingAndCancelResultIsFalse() {
        final ECallType callType = ECallType.TYPE_CALL_ECALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_DIALING;

        initECallHandler(true);
        uut.onCallStateChanged(callType, callStatus);

        when(mECallCancellerMock.cancelECall()).thenReturn(false);
        assertFalse(uut.cancelECall());
        verifyZeroInteractions(mTimerControllerMock);
    }

    @Test
    public void testCancelECallAfterInitWithCallStsIncomingCallAndCancelResultIsTrue() {
        final ECallType callType = ECallType.TYPE_CALL_ECALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_INCOMING_CALL;

        initECallHandler(true);
        uut.onCallStateChanged(callType, callStatus);

        assertFalse(uut.cancelECall());
        verifyZeroInteractions(mECallCancellerMock, mTimerControllerMock);
    }

    @Test
    public void testTerminateECallNotInitialised() {
        initECallHandler(true);
        assertFalse(uut.terminateECall());
        verifyZeroInteractions(mTimerControllerMock);
        verifyZeroInteractions(mECallTerminatorMock);
    }

    @Test
    public void testTerminateECallFail() {
        initECallHandler(true);
        assertFalse(uut.terminateECall());
        verifyZeroInteractions(mTimerControllerMock);
    }

    @Test
    public void testTerminateECallDisabled() {
        initECallHandler(false);
        assertFalse(uut.terminateECall());
        verifyZeroInteractions(mTimerControllerMock);
        verifyZeroInteractions(mECallTerminatorMock);
    }

    @Test
    public void testTerminateCallComplex() {
        initECallHandler(true);

        final List<ECallStatus> givenEnablingStatuses = Arrays.asList(
                STATE_CALL_LOADING,
                STATE_CALL_DIALING,
                STATE_CALL_INCOMING_CALL
        );

        final List<ECallStatus> givenDisablingStatuses = Arrays.asList(
                STATE_CALL_IDLE
        );

        final List<ECallStatus> givenAnotherStatuses =
                new ArrayList<>(Arrays.asList(ECallStatus.values()));
        givenAnotherStatuses.removeAll(givenEnablingStatuses);
        givenAnotherStatuses.removeAll(givenDisablingStatuses);

        for (ECallStatus enbStatus : givenEnablingStatuses) {
            // when
            uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, enbStatus);
            uut.terminateECall();

            // then
            verify(mECallTerminatorMock).terminateECall();
            reset(mECallTerminatorMock);

            for (ECallStatus anthStatus : givenAnotherStatuses) {
                // when
                uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, anthStatus);
                uut.terminateECall();

                // then
                verify(mECallTerminatorMock).terminateECall();
                reset(mECallTerminatorMock);
            }

            for (ECallStatus disbStatus : givenDisablingStatuses) {
                // when
                uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, disbStatus);
                uut.terminateECall();

                // then
                verifyZeroInteractions(mECallTerminatorMock);
                reset(mECallTerminatorMock);

                for (ECallStatus anthStatus : givenAnotherStatuses) {
                    // when
                    uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, anthStatus);
                    uut.terminateECall();

                    // then
                    verifyZeroInteractions(mECallTerminatorMock);
                    reset(mECallTerminatorMock);
                }
            }
        }
    }

    @Test
    public void testCallReset() {
        initECallHandler(true);
        when(mECallMakerMock.makeECall()).thenReturn(true);

        uut.makeECall();
        uut.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_IDLE);

        assertFalse(uut.cancelECall());
        assertFalse(uut.terminateECall());

    }

    @Test
    public void testTerminateAfterNoCall() {
        initECallHandler(true);
        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, STATE_CALL_IDLE);
        assertFalse(uut.terminateECall());
    }

    private void initECallHandler(boolean enabled) {
        uut = new ECallHandler(mECallMakerMock, mECallCancellerMock,
                mECallTerminatorMock, mTimerControllerMock, enabled, mPhoneIconSwitcher);
    }
}
