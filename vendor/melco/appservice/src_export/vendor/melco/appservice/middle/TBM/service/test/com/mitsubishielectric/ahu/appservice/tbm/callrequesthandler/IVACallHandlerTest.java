/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_DIALING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_IDLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_INCOMING_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_LOADING;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class IVACallHandlerTest {
    @Mock
    private IIVACallMaker mIVACallMakerMock;

    @Mock
    private IIVACallStarter mIVACallStarterMock;

    @Mock
    private IIVACallCanceler mIVACallCancelerMock;

    @Mock
    private IIVACallTerminator mIVACallTerminatorMock;

    private IVACallHandler uut;

    @Before
    public void createIVACallHandler() {
        uut = new IVACallHandler(mIVACallMakerMock, mIVACallStarterMock,
                mIVACallCancelerMock, mIVACallTerminatorMock);
    }

    @Test
    public void testIVACallSwSuccess() {
        when(mIVACallMakerMock.makeIVACall()).thenReturn(true);
        uut.makeIVACall();
        uut.startIVACall();
        uut.cancelIVACall();
        uut.terminateIVACall();

        verify(mIVACallMakerMock, times(1)).makeIVACall();
        verify(mIVACallStarterMock, times(1)).startIVACall();
        verify(mIVACallCancelerMock, times(1)).cancelIVACall();
        verify(mIVACallTerminatorMock, times(0)).terminateIVACall();
    }

    @Test
    public void testIVACallHwSuccess() {
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_LOADING);
        uut.startIVACall();
        uut.cancelIVACall();
        uut.terminateIVACall();

        verify(mIVACallStarterMock, times(1)).startIVACall();
        verify(mIVACallCancelerMock, times(1)).cancelIVACall();
        verify(mIVACallTerminatorMock, times(1)).terminateIVACall();
    }

    @Test
    public void testIVACallFail() {
        when(mIVACallCancelerMock.cancelIVACall()).thenReturn(false);
        uut.makeIVACall();
        uut.startIVACall();
        uut.cancelIVACall();
        uut.terminateIVACall();

        verify(mIVACallMakerMock, times(1)).makeIVACall();
        verify(mIVACallStarterMock, times(1)).startIVACall();
        verify(mIVACallCancelerMock, times(1)).cancelIVACall();
        verify(mIVACallTerminatorMock, times(0)).terminateIVACall();
    }

    @Test
    public void testResetIVACall() {
        when(mIVACallMakerMock.makeIVACall()).thenReturn(true);
        uut.makeIVACall();
        uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_IDLE);
        uut.startIVACall();
        uut.cancelIVACall();
        uut.terminateIVACall();

        verify(mIVACallMakerMock, times(1)).makeIVACall();
        verify(mIVACallStarterMock, times(1)).startIVACall();
        verify(mIVACallCancelerMock, times(1)).cancelIVACall();
        verify(mIVACallTerminatorMock, times(0)).terminateIVACall();
    }

    @Test
    public void testCancelIVACallSuccess() {
        when(mIVACallCancelerMock.cancelIVACall()).thenReturn(true);
        Assert.assertTrue(uut.cancelIVACall());
    }

    @Test
    public void testCancelIVACallFail() {
        when(mIVACallCancelerMock.cancelIVACall()).thenReturn(false);
        Assert.assertFalse(uut.cancelIVACall());
    }

    @Test
    public void testTerminateCallComplex() {
        final List<ECallStatus> givenEnablingStatuses = Arrays.asList(
                STATE_CALL_LOADING,
                STATE_CALL_DIALING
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
            uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, enbStatus);
            uut.terminateIVACall();

            // then
            verify(mIVACallTerminatorMock).terminateIVACall();
            reset(mIVACallTerminatorMock);

            for (ECallStatus anthStatus : givenAnotherStatuses) {
                // when
                uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, anthStatus);
                uut.terminateIVACall();

                // then
                verify(mIVACallTerminatorMock).terminateIVACall();
                reset(mIVACallTerminatorMock);
            }

            for (ECallStatus disbStatus : givenDisablingStatuses) {
                // when
                uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, disbStatus);
                uut.terminateIVACall();

                // then
                verifyZeroInteractions(mIVACallTerminatorMock);
                reset(mIVACallTerminatorMock);

                for (ECallStatus anthStatus : givenAnotherStatuses) {
                    // when
                    uut.onCallStateChanged(ECallType.TYPE_CALL_IVA, anthStatus);
                    uut.terminateIVACall();

                    // then
                    verifyZeroInteractions(mIVACallTerminatorMock);
                    reset(mIVACallTerminatorMock);
                }
            }
        }
    }

    @Test
    public void testTerminateAfterNoCall() {
        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_SNA);
        uut.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, STATE_CALL_IDLE);
        Assert.assertFalse(uut.terminateIVACall());
    }
}
