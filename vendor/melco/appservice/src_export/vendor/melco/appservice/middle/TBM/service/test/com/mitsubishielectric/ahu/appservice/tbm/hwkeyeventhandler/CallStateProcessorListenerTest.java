/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hwkeyeventhandler;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

import org.junit.Test;

public class CallStateProcessorListenerTest {

    private IExtInputKeyInterceptor mIExtInputKeyInterceptorMock = mock(
            IExtInputKeyInterceptor.class);

    private CallStateProcessorListener mCallStateProcessorListener;

    public CallStateProcessorListenerTest() {
        mCallStateProcessorListener = new CallStateProcessorListener(
                mIExtInputKeyInterceptorMock);
    }

    @Test(expected = NullPointerException.class)
    public void emergencyCallStatusHandlerNullArg() {
        new CallStateProcessorListener(null);
    }

    @Test
    public void onCallStateChangedAssistCall() {
        mCallStateProcessorListener.onCallStateChanged(ECallType.TYPE_CALL_ASSIST,
                ECallStatus.STATE_CALL_IDLE);
        mCallStateProcessorListener.onCallStateChanged(ECallType.TYPE_CALL_ASSIST,
                ECallStatus.STATE_CALL_LOADING);
        verify(mIExtInputKeyInterceptorMock, times(1)).keyInterceptionOn();
    }

    @Test
    public void onCallStateChangedIVACall() {
        mCallStateProcessorListener.onCallStateChanged(ECallType.TYPE_CALL_IVA,
                ECallStatus.STATE_CALL_LOADING);
        verify(mIExtInputKeyInterceptorMock, times(1)).keyInterceptionOn();
    }

    @Test
    public void onCallStateChangedECall() {
        mCallStateProcessorListener.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_LOADING);
        verify(mIExtInputKeyInterceptorMock, times(1)).keyInterceptionOn();
    }

    @Test
    public void onCallStateChangedCallUnnecessaryInterceptionOff() {
        mCallStateProcessorListener.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL,
                ECallStatus.STATE_CALL_CALL_FAIL);
        mCallStateProcessorListener.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL,
                ECallStatus.STATE_CALL_IDLE);
        verifyZeroInteractions(mIExtInputKeyInterceptorMock);
    }

    @Test
    public void onCallStateChangedCallInterceptionOff() {
        mCallStateProcessorListener.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_LOADING);
        mCallStateProcessorListener.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL,
                ECallStatus.STATE_CALL_IDLE);
        verify(mIExtInputKeyInterceptorMock, times(1)).keyInterceptionOff();
    }

    @Test
    public void resubscribeToExtInpKeyMustResubscribe() {
        final ECallType callType = ECallType.TYPE_CALL_ECALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_LOADING;

        mCallStateProcessorListener.onCallStateChanged(callType, callStatus);
        reset(mIExtInputKeyInterceptorMock);

        mCallStateProcessorListener.resubscribeToExtInpKey();
        verify(mIExtInputKeyInterceptorMock, times(1)).keyInterceptionOn();
        verifyNoMoreInteractions(mIExtInputKeyInterceptorMock);
    }

    @Test
    public void resubscribeToExtInpKeyMustNotResubscribe() {
        mCallStateProcessorListener.resubscribeToExtInpKey();
        verifyZeroInteractions(mIExtInputKeyInterceptorMock);
    }

    @Test
    public void testOnCallStateChangedInvalidECallState() {
        mCallStateProcessorListener.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_ATTEMPT_FAIL);
        verifyZeroInteractions(mIExtInputKeyInterceptorMock);
    }

    @Test
    public void testOnCallStateChangedAcnCall() {
        mCallStateProcessorListener.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL,
                ECallStatus.STATE_CALL_LOADING);
        verify(mIExtInputKeyInterceptorMock, times(1)).keyInterceptionOn();
    }
}
