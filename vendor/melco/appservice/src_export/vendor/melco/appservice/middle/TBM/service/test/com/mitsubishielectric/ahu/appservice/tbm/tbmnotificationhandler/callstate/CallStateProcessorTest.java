/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class CallStateProcessorTest {
    @Mock
    private ICallStateProcessorListener mListenerMock1;

    @Mock
    private ICallStateProcessorListener mListenerMock2;

    private CallStateProcessor mCallStateProcessor;

    @Before
    public void setUp() {
        mCallStateProcessor = new CallStateProcessor(EArchitectureType.ATL_MI);
    }

    @Test
    public void twoSameSubscriberTest() {
        mCallStateProcessor.subscribe(mListenerMock1);
        mCallStateProcessor.subscribe(mListenerMock1);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ACNCALL,
                ECallStatus.STATE_CALL_CALL_ESTABLISHED);

        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_SNA);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ACNCALL,
                        ECallStatus.STATE_CALL_CALL_ESTABLISHED);
    }

    @Test
    public void twoSubscribersTest() {
        mCallStateProcessor.subscribe(mListenerMock1);
        mCallStateProcessor.subscribe(mListenerMock2);

        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ASSIST_1,
                                        ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ASSIST_2,
                                        ECallStatus.STATE_CALL_CALLBACK_WAIT);

        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_SNA);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1,
                                    ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2,
                                    ECallStatus.STATE_CALL_CALLBACK_WAIT);

        verify(mListenerMock2, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_SNA);
        verify(mListenerMock2, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1,
                                    ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        verify(mListenerMock2, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ASSIST_2,
                                    ECallStatus.STATE_CALL_CALLBACK_WAIT);
    }

    @Test
    public void testIvaStatusChanged() {
        mCallStateProcessor.subscribe(mListenerMock1);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_LOADING);
        mCallStateProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_IVA);

        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_LOADING);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_LOADING);
    }

    @Test
    public void testIvaStatusNotChanged() {
        mCallStateProcessor.subscribe(mListenerMock1);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_LOADING);
        mCallStateProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_IVA);
        mCallStateProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_IVA);

        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_LOADING);
    }

    @Test
    public void testCallStatusNotChanged() {
        mCallStateProcessor.subscribe(mListenerMock1);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_LOADING);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_LOADING);

        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_LOADING);
    }

    /**
     * If ECall is ongoing, status shouldn't be changed to IVA
     */
    @Test
    public void testIvaStatusNotChangedDuringECall() {
        mCallStateProcessor.subscribe(mListenerMock1);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        mCallStateProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_IVA);

        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        verify(mListenerMock1, times(0))
                .onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_LOADING);
    }

    @Test
    public void testECallStatusChangedDuringIVACall() {
        mCallStateProcessor.subscribe(mListenerMock1);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_LOADING);
        mCallStateProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_IVA);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);

        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_LOADING);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
    }

    @Test
    public void testAssistCallStatusIgnoredDuringIVACall() {
        mCallStateProcessor.subscribe(mListenerMock1);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_LOADING);
        mCallStateProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_IVA);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_LOADING);

        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_DIALING);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_DIALING);
    }

    /* Test to see if Processor would not fail if notified without subscribers */
    @Test
    public void noSubscribersTest() {
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ACNCALL,
                                        ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        mCallStateProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_IVA);
    }

    private void initAssistCallLoadingWithOneSubscriber(ECallType callType) {
        mCallStateProcessor.onCallState(callType, ECallStatus.STATE_CALL_LOADING);
        mCallStateProcessor.subscribe(mListenerMock1);
    }

    @Test
    public void onCallStateChanged_AssistCallActive_ECall_Dialing() {
        List<ECallType> eCallTypeList = Arrays.asList(ECallType.TYPE_CALL_ASSIST,
                ECallType.TYPE_CALL_ASSIST_1, ECallType.TYPE_CALL_ASSIST_2,
                ECallType.TYPE_CALL_ASSIST_3, ECallType.TYPE_CALL_ASSIST_4);

        for (ECallType callType : eCallTypeList) {
            initAssistCallLoadingWithOneSubscriber(callType);
            reset(mListenerMock1);

            mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
            verify(mListenerMock1, times(1))
                    .onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_UPGRADE);
        }
    }

    @Test
    public void testOnCallStateChangedAssistCallActiveECallDialingPNetArchitecture() {
        mCallStateProcessor = new CallStateProcessor(EArchitectureType.PNET);

        List<ECallType> eCallTypeList = Arrays.asList(ECallType.TYPE_CALL_ASSIST,
                ECallType.TYPE_CALL_ASSIST_1, ECallType.TYPE_CALL_ASSIST_2,
                ECallType.TYPE_CALL_ASSIST_3, ECallType.TYPE_CALL_ASSIST_4);

        for (ECallType callType : eCallTypeList) {
            initAssistCallLoadingWithOneSubscriber(callType);
            reset(mListenerMock1);

            mCallStateProcessor.onCallState(
                    ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
            verify(mListenerMock1, times(1))
                    .onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
        }
    }

    @Test
    public void testAcnCallUpgradeDuringAssistCall() {
        List<ECallType> eCallTypeList = Arrays.asList(ECallType.TYPE_CALL_ASSIST,
                ECallType.TYPE_CALL_ASSIST_1, ECallType.TYPE_CALL_ASSIST_2,
                ECallType.TYPE_CALL_ASSIST_3, ECallType.TYPE_CALL_ASSIST_4);

        for (ECallType callType : eCallTypeList) {
            initAssistCallLoadingWithOneSubscriber(callType);
            reset(mListenerMock1);

            mCallStateProcessor.onCallState(
                    ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_DIALING);
            verify(mListenerMock1, times(1)).onCallStateChanged(
                    ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_CALL_UPGRADE);
        }
    }

    @Test
    public void onCallStateChanged_AssistCallActive_ECall_Loading() {
        List<ECallType> eCallTypeList = Arrays.asList(ECallType.TYPE_CALL_ASSIST,
                ECallType.TYPE_CALL_ASSIST_1, ECallType.TYPE_CALL_ASSIST_2,
                ECallType.TYPE_CALL_ASSIST_3, ECallType.TYPE_CALL_ASSIST_4);

        for (ECallType callType : eCallTypeList) {
            initAssistCallLoadingWithOneSubscriber(callType);
            reset(mListenerMock1);

            mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
            verify(mListenerMock1, times(1))
                    .onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        }
    }

    @Test
    public void testOnIvaStatusChanged() {
        mCallStateProcessor.subscribe(mListenerMock1);
        mCallStateProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_NO_CALL);
        mCallStateProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_NO_CALL);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_SNA);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_NO_CALL,
                ECallStatus.STATE_CALL_LOADING);
        mCallStateProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_IVA);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_NO_CALL,
                ECallStatus.STATE_CALL_DIALING);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_LOADING);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_DIALING);
        mCallStateProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_NO_CALL);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_DIALING);
    }

    @Test
    public void testOnCallStateChangedAssistCalls() {
        mCallStateProcessor.subscribe(mListenerMock1);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_SNA);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_SNA);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_LOADING);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_SNA);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_LOADING);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);
        verify(mListenerMock1, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
    }
}
