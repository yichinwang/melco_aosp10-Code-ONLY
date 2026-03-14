/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Matchers.isNull;
import static org.mockito.Matchers.notNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.SystemClock;

import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.CanMuteChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteControlRequest;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioModeConnector.class, AudioStateMachine.class,
        InformationSequenceProcessor.class, SourceChangeSequenceProcessor.class,
        AudioModeManager.ReasonInfo.class, RequestObject.class, android.os.Process.class,
        SystemClock.class})
public class AudioModeConnectorTest {
    private AudioModeConnector mAudioModeConnector;
    private LinkedList<RequestObject> mResultList;
    private RequestObject mReturnRequestObject;
    private RequestObject mInactiveRequestObject;
    private RequestObject mNewRequestObject;

    /**
     * Need to use because we have two Executors in AudioModeConnector, so we have to wait for the
     * end of method that passed to {@link Executor#execute(Runnable)} implementation
     */
    private static final int TIMEOUT = 100;
    private static final int DEFAULT_SOURCE_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA;

    @Mock
    private Executor mSequentialExecutor;

    @Mock
    private Executor mExecutor;

    @Mock
    private SourceChangeSequenceProcessor mSourceChangeSequenceProcessor;

    @Mock
    private InformationSequenceProcessor mInformationSequenceProcessor;

    @Mock
    private CpuComManager mCpuComManager;

    @Mock
    private AudioModeConnector.IAudioStatus mListener;

    @Mock
    private AudioStateMachine mAudioStateMachine;

    @Mock
    private List<AudioModeManager.AudioSourceStateInfo> mMockedList;

    @Mock
    private AudioModeManager.ReasonInfo mMockedReasonInfo;


    @Before
    public void before() throws Exception {
        reset(mListener);
        CpuComManager.setInstance(mCpuComManager);
        mockStatic(AudioStateMachine.class);
        when(AudioStateMachine.getInstance()).thenReturn(mAudioStateMachine);
        mAudioModeConnector = spy(AudioModeConnector.class);
        when(mListener.isAudioModeManagerStarted()).thenReturn(true);
        mAudioModeConnector.addListener(mListener);
        whenNew(SourceChangeSequenceProcessor.class).withAnyArguments().thenReturn(
                mSourceChangeSequenceProcessor);
        whenNew(InformationSequenceProcessor.class).withAnyArguments().thenReturn(
                mInformationSequenceProcessor);
        mAudioModeConnector.startConnector();

        mReturnRequestObject = spy(new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                DEFAULT_SOURCE_ID, TestConstants.CLIENT_ID_1));
        mReturnRequestObject.setSourceChanged(true);
        mNewRequestObject = spy(new RequestObject(
                TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIO_SOURCE_OFF, TestConstants.CLIENT_ID_2));
        mInactiveRequestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION, TestConstants.CLIENT_ID_3);
        mResultList = new LinkedList<>();
        mResultList.add(mReturnRequestObject);
        mResultList.add(mInactiveRequestObject);
        when(mAudioStateMachine.gettingRequest()).thenReturn(mResultList);
        LinkedList<RequestObject> rollbackList = new LinkedList<>();
        rollbackList.add(new RequestObject(mReturnRequestObject));
        doAnswer((args) -> {
            rollbackList.get(0).setCurrentStatus(args.getArgumentAt(1, Integer.class));
            return rollbackList;
        }).when(mAudioStateMachine).rollbackStartedAudioSource(anyInt(), anyInt());
    }

    public void switchGen5Features(Object obj, boolean isActive) {
        Whitebox.setInternalState(obj, TestConstants.IS_GEN5_FEATURES_ACTIVE, isActive);
    }

    /**
     * Cover request processing with null msgObject
     */
    @Test
    public void MRL_2508_UT_001_test_requestNullMsgObject() {
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.EXECUTOR,
                mExecutor);
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.SEQUENTIAL_EXECUTOR,
                mSequentialExecutor);
        mAudioModeConnector.runCmd(null);
        verifyNoMoreInteractions(mAudioStateMachine, mExecutor, mSequentialExecutor);
    }

    @Test
    public void MRL_18377_UT_001_test_runCmdAmmIsNotStarted() {
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);
        reset(mListener); // isAudioModeManagerStarted returns false
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.EXECUTOR,
                mExecutor);
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.SEQUENTIAL_EXECUTOR,
                mSequentialExecutor);

        mAudioModeConnector.runCmd(mNewRequestObject);
        verifyNoMoreInteractions(mAudioStateMachine, mExecutor, mSequentialExecutor);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_18377_UT_002_test_runCmdIllegalRequestType() {
        mNewRequestObject.setRequestType(TestConstants.ILLEGAL_VALUE_1);
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.EXECUTOR,
                mExecutor);
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.SEQUENTIAL_EXECUTOR,
                mSequentialExecutor);

        mAudioModeConnector.runCmd(mNewRequestObject);
        verifyNoMoreInteractions(mAudioStateMachine, mExecutor, mSequentialExecutor);
    }

    /**
     * Set executor mock and verify that this mock was called
     */
    private void testRunCmdWithFixedThreadPool(RequestObject requestObject) {
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.EXECUTOR, mExecutor);
        mAudioModeConnector.runCmd(requestObject);
        verify(mExecutor).execute(any());
    }


    /**
     * Set executor mock and verify that this mock was called
     */
    private void testRunCmdWithSingleThreadExecutor(RequestObject requestObject) {
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.SEQUENTIAL_EXECUTOR,
                mSequentialExecutor);
        mAudioModeConnector.runCmd(requestObject);
        verify(mSequentialExecutor).execute(any());
    }

    @Test
    public void MRL_18377_UT_003_test_runCmdSourceChangeStart() {
        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).requestAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_004_test_runCmdSourceChangeStartWait() {
        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);
        // This state should be changed in StateMachine
        // So we change it like it changed called in StateMachine
        mReturnRequestObject.setCurrentStatus(AudioModeManager.ACTION_WAIT);
        mReturnRequestObject.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);

        testRunCmdWithFixedThreadPool(mReturnRequestObject);
        verify(mAudioStateMachine).requestAudioOutput(mReturnRequestObject);
    }

    @Test
    public void MRL_18377_UT_005_test_runCmdSourceChangeStartDeny() {
        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);
        // This state should be changed in StateMachine
        // So we change it like it changed called in StateMachine
        mReturnRequestObject.setCurrentStatus(AudioModeManager.ACTION_DENY);
        mReturnRequestObject.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);

        mAudioModeConnector.runCmd(mReturnRequestObject);
        verify(mAudioStateMachine).requestAudioOutput(any());
        verify(mListener, timeout(TIMEOUT)).doAction(eq(AudioModeManager.ACTION_DENY),
                eq(DEFAULT_SOURCE_ID), eq(TestConstants.CLIENT_ID_1), any(), isNull());
    }

    @Test
    public void MRL_18377_UT_006_test_runCmdInterruptStart() {
        // Information type
        mReturnRequestObject.setAudioSourceId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE);
        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).requestAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_007_test_runCmdSignalSourceActive() {
        mReturnRequestObject.setAudioSourceId(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL);
        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).requestAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_008_test_runCmdConfirmationToneStart() {
        mReturnRequestObject.setAudioSourceId(AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION);
        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_START);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).requestAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_009_test_runCmdAlertPlayStart() {
        mReturnRequestObject.setAudioSourceId(AudioSourceIdConstants.AUDIO_SOURCE_ALERT);
        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_ALERT_PLAY_START);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).requestAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_010_test_runCmd3RdRequestFocus() {
        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_3RD_REQUEST_FOCUS);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).requestAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_011_test_runCmdSourceChangeEnd() {
        when(mAudioStateMachine.cancelAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_END);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).cancelAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_012_test_runCmdInterruptStop() {
        when(mAudioStateMachine.cancelAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_STOP);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).cancelAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_013_test_runCmdSignalSourceInactive() {
        mReturnRequestObject.setAudioSourceId(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL);
        when(mAudioStateMachine.cancelAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_INACTIVE);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).cancelAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_014_test_runCmdConfirmationTonePlayStop() {
        mReturnRequestObject.setAudioSourceId(AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION);
        when(mAudioStateMachine.cancelAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_STOP);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).cancelAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_015_test_runCmdAlertPlayStop() {
        mReturnRequestObject.setAudioSourceId(AudioSourceIdConstants.AUDIO_SOURCE_ALERT);
        when(mAudioStateMachine.cancelAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_ALERT_PLAY_STOP);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).cancelAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_016_test_runCmd3RdAbandonFocus() {
        when(mAudioStateMachine.cancelAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_3RD_ABANDON_FOCUS);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).cancelAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_017_test_runCmdTaCancel() {
        when(mAudioStateMachine.cancelAudioOutput(any())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_TA_CANCEL);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).cancelAudioOutput(mNewRequestObject);
    }

    @Test
    public void MRL_18377_UT_018_test_runCmdInterruptCancel() {
        when(mAudioStateMachine.cancelInterruptPriority(anyInt())).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_CANCEL);
        mNewRequestObject.setParameter(AudioModeManager.PRIORITY_TYPE_VR);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).cancelInterruptPriority(AudioModeManager.PRIORITY_TYPE_VR);
    }

    @Test
    public void MRL_18377_UT_019_test_runCmdStopAll() {
        when(mAudioStateMachine.requestStopAll()).thenReturn(mResultList);
        mReturnRequestObject.setCurrentStatus(AudioModeManager.ACTION_STOP);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_STOP_ALL);

        mAudioModeConnector.runCmd(mNewRequestObject);
        verify(mAudioStateMachine).requestStopAll();
        verify(mSourceChangeSequenceProcessor).interrupt();
        verify(mInformationSequenceProcessor).interrupt();
        verify(mListener, timeout(TIMEOUT)).doAction(eq(AudioModeManager.ACTION_STOP),
                eq(DEFAULT_SOURCE_ID), eq(TestConstants.CLIENT_ID_1), any(), isNull());
    }

    @Test
    public void MRL_18377_UT_020_test_runCmdInterruptCancelNoRequests() {
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_STOP_ALL);
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.SEQUENTIAL_EXECUTOR,
                mSequentialExecutor);

        mAudioModeConnector.runCmd(mNewRequestObject);
        verify(mAudioStateMachine).requestStopAll();
        verify(mSequentialExecutor, never()).execute(any());
    }

    @Test
    public void MRL_18377_UT_021_test_runCmdNewAudioModeOff() {
        when(mAudioStateMachine.requestAudioModeOff()).thenReturn(mResultList);
        when(mAudioStateMachine.getCurrentAudioModeStatus()).thenReturn(
                AudioStateMachine.AUDIO_MODE_ON);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_AUDIO_MODE_OFF);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).requestAudioModeOff();
        verify(mSourceChangeSequenceProcessor).interrupt();
        verify(mInformationSequenceProcessor).interrupt();
    }

    @Test
    public void MRL_18377_UT_022_test_runCmdNewAudioModeOffIsEqualToCurrent() {
        when(mAudioStateMachine.requestAudioModeOff()).thenReturn(mResultList);
        when(mAudioStateMachine.getCurrentAudioModeStatus()).thenReturn(
                AudioStateMachine.AUDIO_MODE_OFF);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_AUDIO_MODE_OFF);
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.SEQUENTIAL_EXECUTOR,
                mSequentialExecutor);

        mAudioModeConnector.runCmd(mNewRequestObject);
        verify(mAudioStateMachine, never()).requestAudioModeOff();
        verify(mSourceChangeSequenceProcessor, never()).interrupt();
        verify(mInformationSequenceProcessor, never()).interrupt();
        verify(mSequentialExecutor, never()).execute(any());
    }

    @Test
    public void MRL_18377_UT_023_test_runCmdNewAudioModeOn() {
        when(mAudioStateMachine.requestAudioModeOn()).thenReturn(mResultList);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_AUDIO_MODE_ON);

        testRunCmdWithSingleThreadExecutor(mNewRequestObject);
        verify(mAudioStateMachine).requestAudioModeOn();
    }

    @Test
    public void MRL_18377_UT_022_test_runCmdNewAudioModeOnIsEqualToCurrent() {
        when(mAudioStateMachine.requestAudioModeOn()).thenReturn(mResultList);
        when(mAudioStateMachine.getCurrentAudioModeStatus()).thenReturn(
                AudioStateMachine.AUDIO_MODE_ON);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_AUDIO_MODE_ON);
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.SEQUENTIAL_EXECUTOR,
                mSequentialExecutor);

        mAudioModeConnector.runCmd(mNewRequestObject);
        verify(mAudioStateMachine, never()).requestAudioModeOn();
        verify(mSequentialExecutor, never()).execute(any());
    }

    @Test
    public void MRL_18377_UT_024_test_runCmdNewAudioModeOnNse() {
        when(mAudioStateMachine.requestAudioModeOnNotStartEntertainment()).thenReturn(mResultList);
        mNewRequestObject.setRequestType(
                RequestObject.REQUEST_TYPE_AUDIO_MODE_ON_NOT_START_ENTERTAINMENT);

        testRunCmdWithFixedThreadPool(mNewRequestObject);
        verify(mAudioStateMachine).requestAudioModeOnNotStartEntertainment();
    }

    @Test
    public void MRL_18377_UT_025_test_runCmdNewAudioModeOnNseIsEqualToCurrent() {
        when(mAudioStateMachine.requestAudioModeOnNotStartEntertainment()).thenReturn(mResultList);
        when(mAudioStateMachine.getCurrentAudioModeStatus()).thenReturn(
                AudioStateMachine.AUDIO_MODE_ON_NSE);
        mNewRequestObject.setRequestType(
                RequestObject.REQUEST_TYPE_AUDIO_MODE_ON_NOT_START_ENTERTAINMENT);
        Whitebox.setInternalState(mAudioModeConnector, TestConstants.EXECUTOR,
                mExecutor);

        mAudioModeConnector.runCmd(mNewRequestObject);
        verify(mAudioStateMachine, never()).requestAudioModeOnNotStartEntertainment();
        verify(mExecutor, never()).execute(any());
    }

    @Test
    public void MRL_18377_UT_026_test_runCmdEntertainmentMuteControl() {
        mNewRequestObject.setRequestType(RequestObject.REQUEST_ENTERTAINMENT_MUTE_CONTROL);
        mNewRequestObject.setParameter(AudioModeManager.MUTE_ON);

        mAudioModeConnector.runCmd(mNewRequestObject);
        verify(mCpuComManager, timeout(TIMEOUT)).sendCmd(notNull(MuteControlRequest.class));
        verifyNoMoreInteractions(mAudioStateMachine, mExecutor);
    }

    @Test
    public void MRL_18377_UT_027_test_processArbitrationResultSourceChangeWithError() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        RequestObject reqObj = spy(new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_3,
                AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION, TestConstants.CLIENT_ID_3));
        reqObj.setCurrentStatus(AudioModeManager.ACTION_STOP);
        mResultList.add(reqObj);
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor).sourceChange(eq(sequenceNumber),
                eq(DEFAULT_SOURCE_ID), any());
        verify(mListener, never()).notifyAudioSourceStateListeners(any());
        verify(mListener).doAction(AudioModeManager.ACTION_DENY, DEFAULT_SOURCE_ID,
                TestConstants.CLIENT_ID_1, mMockedReasonInfo, null);
    }

    @Test
    public void MRL_18377_UT_028_test_processArbitrationResultSourceChangeWithoutError() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        doAnswer((args) -> {
            SourceChangeSequenceProcessor.Callback callback = args.getArgumentAt(2,
                    SourceChangeSequenceProcessor.Callback.class);
            callback.onSourceChangeStart();
            callback.onPathChangeFinish();
            return true;
        }).when(mSourceChangeSequenceProcessor).sourceChange(anyInt(), anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor).sourceChange(eq(sequenceNumber),
                eq(DEFAULT_SOURCE_ID), any());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
        verify(mListener).doAction(AudioModeManager.ACTION_START, DEFAULT_SOURCE_ID,
                TestConstants.CLIENT_ID_1, mMockedReasonInfo, null);
    }

    @Test
    public void MRL_18377_UT_029_test_processArbitrationResultSourceChangeEnd() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        doReturn(true).when(mSourceChangeSequenceProcessor).sourceChange(anyInt(), anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_END,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor).sourceChange(eq(sequenceNumber),
                eq(DEFAULT_SOURCE_ID), any());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_029_test_processArbitrationResultSourceChangeEndWithError() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_END,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor).sourceChange(eq(sequenceNumber),
                eq(DEFAULT_SOURCE_ID), any());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_030_test_processArbitrationResultSourceChangeEndNoActiveSources() {
        mResultList.clear();
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_END,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor, never()).sourceChange(anyInt(), anyInt(), any());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_031_test_processArbitrationResultInterruptStartWithError() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 2;
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_START,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener, never()).notifyAudioSourceStateListeners(any());
        verify(mListener).doAction(AudioModeManager.ACTION_DENY, DEFAULT_SOURCE_ID,
                TestConstants.CLIENT_ID_1, mMockedReasonInfo, null);

    }

    @Test
    public void MRL_18377_UT_032_test_processArbitrationResultInterruptStartWithoutError() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 2;
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), eq(mResultList));
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_START,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
        verify(mListener).doAction(AudioModeManager.ACTION_START, DEFAULT_SOURCE_ID,
                TestConstants.CLIENT_ID_1, mMockedReasonInfo, null);
    }

    @Test
    public void MRL_18377_UT_033_test_processArbitrationResultInterruptStopWithNextEntSource() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        doReturn(true).when(mSourceChangeSequenceProcessor).sourceChange(anyInt(), anyInt(), any());
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), eq(mResultList));
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_STOP,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        // sequenceNumber + 1 because sourceChangeRequest was called
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber + 1), eq(mResultList));
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_034_test_processArbitrationResultInterruptStopWithoutNextEntSource() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        mResultList.clear();
        mResultList.add(mInactiveRequestObject);
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_STOP,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_035_test_processArbitrationResultInterruptStopProcessorsError() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        // source change done with error
        doReturn(false).when(mSourceChangeSequenceProcessor).sourceChange(anyInt(), anyInt(),
                any());
        doReturn(false).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_STOP,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        // sequenceNumber + 1 because sourceChangeRequest was called
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber + 1), eq(mResultList));
        verify(mListener, never()).notifyAudioSourceStateListeners(any());
    }

    @Test
    public void MRL_18377_UT_036_test_processArbitrationResultInterruptCancelWithError() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_CANCEL,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener, never()).notifyAudioSourceStateListeners(any());
    }

    @Test
    public void MRL_18377_UT_037_test_processArbitrationResultInterruptCancelWithoutError() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_CANCEL,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_038_test_processArbitrationResultAudioModeOnWithSourceChangeStart() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        doReturn(true).when(mSourceChangeSequenceProcessor).sourceChange(anyInt(), anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_AUDIO_MODE_ON,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor).sourceChange(eq(sequenceNumber),
                eq(DEFAULT_SOURCE_ID), any());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_038_test_processArbitrationResultAudioModeOnSourceChangeStartFailed() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_AUDIO_MODE_ON,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor).sourceChange(eq(sequenceNumber),
                eq(DEFAULT_SOURCE_ID), any());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
        verify(mAudioStateMachine).rollbackStartedAudioSource(anyInt(), anyInt());
    }

    @Test
    public void MRL_18377_UT_040_test_processArbitrationResultAudioModeOnWithNoSource() {
        mReturnRequestObject.setCurrentStatus(AudioModeManager.ACTION_RESUME);
        mResultList.clear();
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_AUDIO_MODE_ON,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor, never()).sourceChange(anyInt(), anyInt(), any());
        verify(mListener, never()).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_041_test_processArbitrationResultAudioModeOffWithNoInfSource() {
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_AUDIO_MODE_OFF,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor, never()).sourceChange(anyInt(), anyInt(), any());
        verify(mListener).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_042_test_processArbitrationResultAudioModeOffWithInfSource() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        // Information type
        final int SOURCE_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE;
        mReturnRequestObject.setAudioSourceId(SOURCE_ID);
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_AUDIO_MODE_OFF,
                SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_043_test_processArbitrationResultAudioModeOffWithInfSourceError() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        // Information type
        final int SOURCE_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE;
        mReturnRequestObject.setAudioSourceId(SOURCE_ID);
        doReturn(false).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_AUDIO_MODE_OFF,
                SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_044_test_processArbitrationResultAudioModeNse() {
        mAudioModeConnector.processArbitrationResult(
                RequestObject.REQUEST_TYPE_AUDIO_MODE_ON_NOT_START_ENTERTAINMENT,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor, never()).sourceChange(anyInt(), anyInt(), any());
        verify(mListener).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    /**
     * These requests have the equal behaviour:
     * RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE
     * RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_INACTIVE
     * RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_START
     * RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_STOP
     * RequestObject.REQUEST_TYPE_ALERT_PLAY_START
     * RequestObject.REQUEST_TYPE_ALERT_PLAY_STOP
     *
     * @param request one of these request
     */
    private void testProcessArbitrationResultUpdateAudioPathNoInfSource(final int request) {
        mAudioModeConnector.processArbitrationResult(request, DEFAULT_SOURCE_ID, mResultList,
                mMockedReasonInfo, mMockedList);
        verify(mListener).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
        verify(mInformationSequenceProcessor, never()).process(anyInt(), any());
        verify(mListener, never()).notifyAudioSourceStateListeners(mMockedList);
    }

    /**
     * These requests have the equal behaviour:
     * RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE
     * RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_INACTIVE
     * RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_START
     * RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_STOP
     * RequestObject.REQUEST_TYPE_ALERT_PLAY_START
     * RequestObject.REQUEST_TYPE_ALERT_PLAY_STOP
     *
     * @param request one of these request
     */
    private void testProcessArbitrationResultUpdateAudioPathWithInfSource(final int request) {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        // Information type
        final int SOURCE_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE;
        mReturnRequestObject.setAudioSourceId(SOURCE_ID);
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(request,
                SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    /**
     * These requests have the equal behaviour:
     * RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE
     * RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_INACTIVE
     * RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_START
     * RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_STOP
     * RequestObject.REQUEST_TYPE_ALERT_PLAY_START
     * RequestObject.REQUEST_TYPE_ALERT_PLAY_STOP
     *
     * @param request one of these request
     */
    private void testProcessArbitrationResultUpdateAudioPathWithInfSourceErrorInProcessor(
            final int request) {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        // Information type
        final int SOURCE_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE;
        mReturnRequestObject.setAudioSourceId(SOURCE_ID);
        doReturn(false).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(request,
                SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
        verify(mListener, never()).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_045_test_processArbitrationResultSignalSourceActive()
            throws Exception {
        final int request = RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE;
        testProcessArbitrationResultUpdateAudioPathNoInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSourceErrorInProcessor(request);
    }

    @Test
    public void MRL_18377_UT_046_test_processArbitrationResultSignalSourceInactive()
            throws Exception {
        final int request = RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_INACTIVE;
        testProcessArbitrationResultUpdateAudioPathNoInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSourceErrorInProcessor(request);
    }

    @Test
    public void MRL_18377_UT_047_test_processArbitrationResultConfirmationTonePlayStart()
            throws Exception {
        final int request = RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_START;
        testProcessArbitrationResultUpdateAudioPathNoInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSourceErrorInProcessor(request);
    }

    @Test
    public void MRL_18377_UT_048_test_processArbitrationResultConfirmationTonePlayStop()
            throws Exception {
        final int request = RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_STOP;
        testProcessArbitrationResultUpdateAudioPathNoInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSourceErrorInProcessor(request);
    }

    @Test
    public void MRL_18377_UT_049_test_processArbitrationResultAlertPlayStart() throws Exception {
        final int request = RequestObject.REQUEST_TYPE_ALERT_PLAY_START;
        testProcessArbitrationResultUpdateAudioPathNoInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSourceErrorInProcessor(request);
    }

    @Test
    public void MRL_18377_UT_050_test_processArbitrationResultAlertPlayStop() throws Exception {
        final int request = RequestObject.REQUEST_TYPE_ALERT_PLAY_STOP;
        testProcessArbitrationResultUpdateAudioPathNoInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSource(request);
        before();
        testProcessArbitrationResultUpdateAudioPathWithInfSourceErrorInProcessor(request);
    }

    @Test
    public void MRL_18377_UT_051_test_processArbitrationResult3RdRequestFocusEnt() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        final int SOURCE_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN;
        mReturnRequestObject.setAudioSourceId(SOURCE_ID);
        doReturn(true).when(mSourceChangeSequenceProcessor).sourceChange(anyInt(), anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_3RD_REQUEST_FOCUS,
                SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor).sourceChange(
                eq(sequenceNumber), eq(SOURCE_ID), any());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_052_test_processArbitrationResult3RdRequestFocusInf() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        // Information type
        final int SOURCE_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN;
        mReturnRequestObject.setAudioSourceId(SOURCE_ID);
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_3RD_REQUEST_FOCUS,
                SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_053_test_processArbitrationResult3RdRequestFocusUnknown() {
        // Wrong type
        final int SOURCE_ID = AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL;
        mReturnRequestObject.setAudioSourceId(SOURCE_ID);
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_3RD_REQUEST_FOCUS,
                SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor, never()).sourceChange(anyInt(), anyInt(), any());
        verify(mInformationSequenceProcessor, never()).process(anyInt(), any());
        verify(mListener, never()).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
        verify(mListener, never()).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_054_test_processArbitrationResult3RdAbandonFocusEnt() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        doReturn(true).when(mSourceChangeSequenceProcessor).sourceChange(anyInt(), anyInt(), any());
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_3RD_ABANDON_FOCUS,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor).sourceChange(
                eq(sequenceNumber), eq(DEFAULT_SOURCE_ID), any());
        // sequenceNumber + 1 because sourceChangeRequest was called
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber + 1), eq(mResultList));
        // should be called in mSourceChangeSequenceProcessor
        verify(mListener, never()).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
    }

    @Test
    public void MRL_18377_UT_055_test_processArbitrationResult3RdAbandonFocusErrorsInProcessors() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        doReturn(false).when(mSourceChangeSequenceProcessor).sourceChange(anyInt(), anyInt(),
                any());
        doReturn(false).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_3RD_ABANDON_FOCUS,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor).sourceChange(
                eq(sequenceNumber), eq(DEFAULT_SOURCE_ID), any());
        // sequenceNumber + 1 because sourceChangeRequest was called
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber + 1), eq(mResultList));
        // should be called in mSourceChangeSequenceProcessor
        verify(mListener).doAction(AudioModeManager.ACTION_DENY, DEFAULT_SOURCE_ID,
                TestConstants.CLIENT_ID_1, mMockedReasonInfo, null);
        verify(mListener, never()).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_056_test_processArbitrationResult3RdAbandonFocusInf() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        // Information type
        final int SOURCE_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN;
        mReturnRequestObject.setAudioSourceId(SOURCE_ID);
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_3RD_ABANDON_FOCUS,
                SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).doAction(anyInt(), anyInt(), anyString(), any(), isNull());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test
    public void MRL_18377_UT_057_test_processArbitrationResultTaCancel() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_TA_CANCEL,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
        verify(mSourceChangeSequenceProcessor).sourceChange(eq(sequenceNumber),
                eq(DEFAULT_SOURCE_ID), any());
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_18377_UT_058_test_processArbitrationResultIllegalArgument() {
        mAudioModeConnector.processArbitrationResult(TestConstants.ILLEGAL_VALUE_1,
                DEFAULT_SOURCE_ID, mResultList, mMockedReasonInfo, mMockedList);
    }

    @Test
    public void MRL_18377_UT_059_test_updateConnectorAfterCpuComRestart() {
        mAudioModeConnector.updateConnectorAfterCpuComRestart();
        verify(mSourceChangeSequenceProcessor).resubscribeToCpuComManager();
        verify(mInformationSequenceProcessor).resubscribeToCpuComManager();
    }

    @Test
    public void MRL_21510_UT_001_test_sourceChangeRequest_onSourceChangeStart_Clb()
            throws Exception {
        final int source = 77;
        final int dummySequence = 1;
        final int ONCE = 1;
        AudioModeConnector testConn = spy(AudioModeConnector.class);
        SourceChangeSequenceProcessor testProc = mock(SourceChangeSequenceProcessor.class);
        AudioModeConnector.IAudioStatus testListener = mock(AudioModeConnector.IAudioStatus.class);
        ArgumentCaptor<SourceChangeSequenceProcessor.Callback> argument = ArgumentCaptor.forClass(
                SourceChangeSequenceProcessor.Callback.class);

        when(testConn.getSequenceNumber()).thenReturn(dummySequence);
        when(testProc.sourceChange(eq(dummySequence), eq(source), argument.capture())).thenReturn(
                true);

        Whitebox.setInternalState(testConn, TestConstants.SOURCE_CHANGE_SEQ_PROCESSOR, testProc);
        Whitebox.setInternalState(testConn, TestConstants.LISTENER, testListener);

        Whitebox.invokeMethod(testConn, TestConstants.SOURCE_CHANGE_REQUEST, source, mResultList,
                mMockedReasonInfo);

        argument.getValue().onSourceChangeStart();

        verifyPrivate(testConn, times(ONCE)).invoke(TestConstants.DO_ACTION, mResultList,
                mMockedReasonInfo, AudioModeManager.ACTION_STOP, AudioModeManager.ACTION_PAUSE);
    }

    @Test
    public void MRL_21510_UT_002_test_sourceChangeRequest_onPathChangeFinish_Clb()
            throws Exception {
        final int source = 77;
        final int dummySequence = 1;
        final int ONCE = 1;
        AudioModeConnector testConn = spy(AudioModeConnector.class);
        SourceChangeSequenceProcessor testProc = mock(SourceChangeSequenceProcessor.class);
        AudioModeConnector.IAudioStatus testListener = mock(AudioModeConnector.IAudioStatus.class);
        ArgumentCaptor<SourceChangeSequenceProcessor.Callback> argument = ArgumentCaptor.forClass(
                SourceChangeSequenceProcessor.Callback.class);

        when(testConn.getSequenceNumber()).thenReturn(dummySequence);
        when(testProc.sourceChange(eq(dummySequence), eq(source), argument.capture())).thenReturn(
                true);

        Whitebox.setInternalState(testConn, TestConstants.SOURCE_CHANGE_SEQ_PROCESSOR, testProc);
        Whitebox.setInternalState(testConn, TestConstants.LISTENER, testListener);

        Whitebox.invokeMethod(testConn, TestConstants.SOURCE_CHANGE_REQUEST, source, mResultList,
                mMockedReasonInfo);

        argument.getValue().onPathChangeFinish();

        verifyPrivate(testConn, times(ONCE)).invoke(TestConstants.DO_ACTION, mResultList,
                mMockedReasonInfo, AudioModeManager.ACTION_RESUME, AudioModeManager.ACTION_START);
    }

    @Test
    public void MRL_21510_UT_003_test_mSequentialExecutor() {
        AudioModeConnector testAMConnector = new AudioModeConnector();
        ExecutorService testSequentialExecutor = Whitebox.getInternalState(testAMConnector,
                TestConstants.SEQUENTIAL_EXECUTOR);

        testSequentialExecutor.execute(Mockito::doNothing);
        testSequentialExecutor.shutdownNow();

        verifyStatic(android.os.Process.class);
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_URGENT_AUDIO);
    }

    @Test
    public void MRL_21510_UT_004_test_mExecutor() {
        AudioModeConnector testAMConnector = new AudioModeConnector();

        ExecutorService testMExecutor = Whitebox.getInternalState(testAMConnector,
                TestConstants.EXECUTOR);

        testMExecutor.execute(Mockito::doNothing);
        testMExecutor.shutdownNow();

        verifyStatic(android.os.Process.class);
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_URGENT_AUDIO);
    }

    /**
     * Request with force source change start (check sequential executor invoked)
     */
    @Test
    public void MRL_22415_UT_01_requestForcedSourceChangeStart() {
        final int INVOKE_ONCE = 1;
        LinkedList<RequestObject> resultList = new LinkedList<>();
        /* add object to STOP */
        RequestObject objectToStop = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA, TestConstants.CLIENT_ID_1);
        objectToStop.setCurrentStatus(AudioModeManager.ACTION_STOP);

        resultList.add(objectToStop);
        /* add object to START forcibly */
        RequestObject objectToStart = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3, TestConstants.CLIENT_ID_1);
        objectToStart.setCurrentStatus(AudioModeManager.ACTION_START);
        resultList.add(objectToStart);

        /* object to request force source change */
        when(mAudioStateMachine.requestForceAudioOutput(any())).thenReturn(resultList);

        mNewRequestObject.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
        mNewRequestObject.setRequestType(RequestObject.REQUEST_TYPE_FORCE_SOURCE_CHANGE_START);

        Whitebox.setInternalState(mAudioModeConnector, TestConstants.SEQUENTIAL_EXECUTOR,
                mSequentialExecutor);
        mAudioModeConnector.runCmd(mNewRequestObject);
        verify(mSequentialExecutor, times(INVOKE_ONCE)).execute(any());
        verify(mAudioStateMachine, times(INVOKE_ONCE)).requestForceAudioOutput(
                mNewRequestObject);
    }

    /**
     * Request with force source change start ( check processArbitrationResult call)
     */
    @Test
    public void MRL_22415_UT_02_requestForcedSourceChangeStartProcessArbitrationResult() {
        LinkedList<RequestObject> resultList = new LinkedList<>();
        /* add object to STOP */
        RequestObject objectToStop = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA, TestConstants.CLIENT_ID_1);
        objectToStop.setCurrentStatus(AudioModeManager.ACTION_STOP);

        resultList.add(objectToStop);
        /* add object to START forcibly */
        RequestObject objectToStart = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3, TestConstants.CLIENT_ID_1);
        objectToStart.setCurrentStatus(AudioModeManager.ACTION_START);
        resultList.add(objectToStart);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;

        LinkedList<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfos =
                new LinkedList<>();

        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;
        doAnswer((args) -> {
            SourceChangeSequenceProcessor.Callback callback = args.getArgumentAt(2,
                    SourceChangeSequenceProcessor.Callback.class);
            callback.onSourceChangeStart();
            callback.onPathChangeFinish();
            return true;
        }).when(mSourceChangeSequenceProcessor).sourceChange(anyInt(), anyInt(), any());
        mAudioModeConnector.processArbitrationResult(
                RequestObject.REQUEST_TYPE_FORCE_SOURCE_CHANGE_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3, resultList, reasonInfo,
                audioSourceStateInfos);
        verify(mAudioModeConnector).forceSourceChangeStart(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3, resultList, reasonInfo,
                audioSourceStateInfos);
        verify(mSourceChangeSequenceProcessor).sourceChange(eq(sequenceNumber),
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3), any());
        verify(mListener).notifyAudioSourceStateListeners(audioSourceStateInfos);
    }

    @Test
    public void MRL_33081_UT_001_test_processTAMuteControl() throws Exception {
        mSourceChangeSequenceProcessor = mock(SourceChangeSequenceProcessor.class);
        Whitebox.setInternalState(mAudioModeConnector, "mSourceChangeSequenceProcessor",
                mSourceChangeSequenceProcessor);
        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.PROCESS_TA_MUTE_CONTROL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM);
        verify(mSourceChangeSequenceProcessor, times(1)).setShouldKeepMuteState(true);
        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.PROCESS_TA_MUTE_CONTROL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_HD_FM);
        verify(mSourceChangeSequenceProcessor, times(1)).setShouldKeepMuteState(true);
    }

    @Test
    public void CACAQ_14402_UT1_notifySourceStateInfo_onInterruptStop()
            throws Exception {
        LinkedList<RequestObject> resultList = new LinkedList<>();

        RequestObject intReq = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR,
                TestConstants.CLIENT_ID_1);
        intReq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_STOP);
        intReq.setCurrentStatus(AudioModeManager.ACTION_STOP);
        intReq.setSourceChanged(true);

        resultList.add(intReq);

        doReturn(resultList).when(mAudioStateMachine).cancelAudioOutput(intReq);

        when(mAudioStateMachine.getCurrentAudioModeStatus()).thenReturn(
                AudioStateMachine.AUDIO_MODE_ON);

        List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo = new ArrayList<>();
        when(mListener.getCurrentActiveSources()).thenReturn(audioSourceStateInfo);
        mAudioModeConnector.runCmd(intReq);

        verify(mAudioStateMachine).cancelAudioOutput(intReq);
        assertFalse(audioSourceStateInfo.isEmpty());
        assertEquals(AudioModeManager.AUDIOSOURCE_STATE_STOP,
                audioSourceStateInfo.get(0).audioSourceState);
    }

    @Test
    public void MRL_56127_UT_001_testReverseMute_VR() {
        LinkedList<RequestObject> resultList = new LinkedList<>();

        RequestObject intReq = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR,
                TestConstants.CLIENT_ID_1);
        intReq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);
        intReq.setCurrentStatus(AudioModeManager.ACTION_DENY);
        intReq.setSourceChanged(true);
        resultList.add(intReq);

        when(mAudioStateMachine.requestAudioOutput(intReq)).thenReturn(resultList);
        when(mAudioStateMachine.isReverseMuteOn()).thenReturn(true);
        mAudioModeConnector.runCmd(intReq);
        verify(mListener, timeout(1000)).doAction(eq(AudioModeManager.ACTION_DENY),
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR), anyString(),
                any(), any());

        verify(mAudioModeConnector, times(0)).processArbitrationResult(
                eq(RequestObject.REQUEST_TYPE_INTERRUPT_START),
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR), any(), any(),
                any());
    }

    @Test
    public void MRL_56127_UT_002_testReverseMute_Siri() {
        LinkedList<RequestObject> resultList = new LinkedList<>();

        RequestObject intReq = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR,
                TestConstants.CLIENT_ID_1);
        intReq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);
        intReq.setCurrentStatus(AudioModeManager.ACTION_START);
        intReq.setSourceChanged(true);
        resultList.add(intReq);

        when(mAudioStateMachine.requestAudioOutput(intReq)).thenReturn(resultList);
        when(mAudioStateMachine.isReverseMuteOn()).thenReturn(true);
        mAudioModeConnector.runCmd(intReq);

        verify(mListener, timeout(1000)).doAction(eq(AudioModeManager.ACTION_START),
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR), anyString(), any(),
                any());
        verify(mAudioModeConnector, times(0)).processArbitrationResult(
                eq(RequestObject.REQUEST_TYPE_INTERRUPT_START),
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR), any(), any(), any());
    }

    @Test
    public void MRL_56127_UT_003_testReverseMute_OtherInterrupt() {
        LinkedList<RequestObject> resultList = new LinkedList<>();

        RequestObject intReq = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT,
                TestConstants.CLIENT_ID_1);
        intReq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);
        intReq.setCurrentStatus(AudioModeManager.ACTION_START);
        intReq.setSourceChanged(true);
        resultList.add(intReq);

        when(mAudioStateMachine.requestAudioOutput(intReq)).thenReturn(resultList);
        when(mAudioStateMachine.isReverseMuteOn()).thenReturn(true);
        mAudioModeConnector.runCmd(intReq);

        verify(mAudioModeConnector, times(0)).processArbitrationResult(
                eq(RequestObject.REQUEST_TYPE_INTERRUPT_START),
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT), any(), any(), any());
    }

    @Test
    public void REF_799_UT_001_test_getNextEntertainmentPriority_NoStatuses() throws Exception {
        RequestObject reqObj = spy(new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_3,
                AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION, TestConstants.CLIENT_ID_3));
        reqObj.setCurrentStatus(AudioModeManager.ACTION_STOP);
        mResultList.add(reqObj);

        assertEquals(0,(int)Whitebox.invokeMethod(mAudioModeConnector,
                "getNextEntertainmentPriority", mResultList, new int[]{}));
    }

    @Test
    public void MRL_58330_UT_032_test_interruptStartEcall() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 2;
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), eq(mResultList));

        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
        verify(mListener).doAction(AudioModeManager.ACTION_START, DEFAULT_SOURCE_ID,
                TestConstants.CLIENT_ID_1, mMockedReasonInfo, null);
        //verify(mListener).notifyEndPointService(AudioModeManager.END_POINT_START);
    }

    @Test
    public void MRL_58330_UT_032_test_interruptStartRcall() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 2;
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), eq(mResultList));

        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
        verify(mListener).doAction(AudioModeManager.ACTION_START, DEFAULT_SOURCE_ID,
                TestConstants.CLIENT_ID_1, mMockedReasonInfo, null);
        //verify(mListener).notifyEndPointService(AudioModeManager.END_POINT_START);
    }

    @Test
    public void MRL_58330_UT_034_test_interruptStopWithEcallActive() {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;

       RequestObject intReq = new RequestObject(0,
               AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL,
               TestConstants.CLIENT_ID_1);
       intReq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);
       intReq.setCurrentStatus(AudioModeManager.ACTION_START);
       intReq.setSourceChanged(true);


        RequestObject intReq2 = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR,
                TestConstants.CLIENT_ID_1);
        intReq2.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_STOP);
        intReq2.setCurrentStatus(AudioModeManager.ACTION_STOP);
        intReq2.setSourceChanged(true);


        mResultList.clear();
        mResultList.add(intReq);
        mResultList.add(intReq2);
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
        verify(mListener, never()).notifyEndPointService(AudioModeManager.END_POINT_STOP);
    }


    @Test
    public void MRL_58330_UT_034_test_interruptStopEcall() throws InterruptedException {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;

        RequestObject intReq = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL,
                TestConstants.CLIENT_ID_1);
        intReq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_STOP);
        intReq.setCurrentStatus(AudioModeManager.ACTION_STOP);
        intReq.setSourceChanged(true);

        mResultList.clear();
        mResultList.add(intReq);
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
        //verify(mListener).notifyEndPointService(AudioModeManager.END_POINT_STOP);
    }

    @Test
    public void MRL_58330_UT_034_test_interruptStopRcall() throws InterruptedException {
        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;

        RequestObject intReq = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                TestConstants.CLIENT_ID_1);
        intReq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_STOP);
        intReq.setCurrentStatus(AudioModeManager.ACTION_STOP);
        intReq.setSourceChanged(true);

        mResultList.clear();
        mResultList.add(intReq);
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, mResultList, mMockedReasonInfo, mMockedList);
        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener).notifyAudioSourceStateListeners(mMockedList);
        //verify(mListener).notifyEndPointService(AudioModeManager.END_POINT_STOP);
    }

    @Test
    public void MRL_68187_UT_001_test_interruptStart() throws Exception {
        RequestObject rqTA = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM,
                TestConstants.CLIENT_ID_1);
        rqTA.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);
        rqTA.setCurrentStatus(AudioModeManager.ACTION_STOP);
        rqTA.setSourceChanged(true);

        RequestObject rqENT = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS, TestConstants.CLIENT_ID_1);
        rqENT.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);
        rqENT.setCurrentStatus(AudioModeManager.ACTION_PAUSE);

        RequestObject rq = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_3,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL, TestConstants.CLIENT_ID_1);
        rq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);

        LinkedList<RequestObject> mResultList = new LinkedList<>();
        mResultList.add(rqENT);
        mResultList.add(rqTA);
        mResultList.add(rq);

        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);

        LinkedList<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfos =
                new LinkedList<>();

        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.INTERRUPT_START,
                rq.getAudioSourceId(), mResultList, mMockedReasonInfo, audioSourceStateInfos);

        verify(mSourceChangeSequenceProcessor).sourceChange(anyInt(), eq(rqENT.getAudioSourceId()));
    }

    @Test
    public void MRL_68187_UT_002_test_interruptStart() throws Exception {
        //No TAs in stop status route
        RequestObject rqTA = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM,
                TestConstants.CLIENT_ID_1);
        rqTA.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);
        rqTA.setCurrentStatus(AudioModeManager.ACTION_WAIT);

        RequestObject rqENT = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS, TestConstants.CLIENT_ID_1);
        rqENT.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);
        rqENT.setCurrentStatus(AudioModeManager.ACTION_PAUSE);

        RequestObject rq = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_3,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL, TestConstants.CLIENT_ID_1);
        rq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);

        LinkedList<RequestObject> mResultList = new LinkedList<>();
        mResultList.add(rqENT);
        mResultList.add(rqTA);
        mResultList.add(rq);

        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);

        LinkedList<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfos =
                new LinkedList<>();

        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.INTERRUPT_START,
                rq.getAudioSourceId(), mResultList, mMockedReasonInfo, audioSourceStateInfos);

        verify(mSourceChangeSequenceProcessor, times(0)).sourceChange(anyInt(),
                eq(rqENT.getAudioSourceId()));
    }

    @Test
    public void MRL_68187_UT_003_test_interruptStart() throws Exception {
        RequestObject rqTA = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM,
                TestConstants.CLIENT_ID_1);
        rqTA.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);
        rqTA.setCurrentStatus(AudioModeManager.ACTION_STOP);

        RequestObject rq = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_3,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL, TestConstants.CLIENT_ID_1);
        rq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);

        LinkedList<RequestObject> mResultList = new LinkedList<>();

        mResultList.add(rqTA);
        mResultList.add(rq);

        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);

        LinkedList<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfos =
                new LinkedList<>();

        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.INTERRUPT_START,
                rq.getAudioSourceId(), mResultList, mMockedReasonInfo, audioSourceStateInfos);

        verify(mSourceChangeSequenceProcessor, times(0)).sourceChange(anyInt(),
                anyInt());
    }

    @Test
    public void MRL_68187_UT_004_test_interruptStart() throws Exception {
        RequestObject rqTA = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM,
                TestConstants.CLIENT_ID_1);
        rqTA.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);
        rqTA.setCurrentStatus(AudioModeManager.ACTION_STOP);

        RequestObject rqENT = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS, TestConstants.CLIENT_ID_1);
        rqENT.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);
        rqENT.setCurrentStatus(AudioModeManager.ACTION_PAUSE);

        RequestObject rq = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_3,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL, TestConstants.CLIENT_ID_1);
        rq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);

        LinkedList<RequestObject> mResultList = new LinkedList<>();
        mResultList.add(rqENT);
        mResultList.add(rqTA);
        mResultList.add(rq);

        when(mAudioStateMachine.requestAudioOutput(any())).thenReturn(mResultList);

        LinkedList<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfos =
                new LinkedList<>();

        when(mSourceChangeSequenceProcessor.sourceChange(anyInt(), anyInt())).thenReturn(true);

        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.INTERRUPT_START,
                rq.getAudioSourceId(), mResultList, mMockedReasonInfo, audioSourceStateInfos);

        verify(mSourceChangeSequenceProcessor).sourceChange(anyInt(), eq(rqENT.getAudioSourceId()));
    }

    @Test
    public void REF_23662_UT_002_test_getPausedEntertainment() throws Exception {
        LinkedList<RequestObject> retAction = new LinkedList<>();
        RequestObject requestObject = mock(RequestObject.class);
        retAction.add(requestObject);
        int currentStatus = AudioModeManager.ACTION_PAUSE;
        int id = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK;

        when(requestObject.getCurrentStatus()).thenReturn(currentStatus);
        when(requestObject.getAudioSourceId()).thenReturn(id);

        assertEquals(0, (int) Whitebox.invokeMethod(mAudioModeConnector,
                TestConstants.GET_PAUSED_ENTERTAINMENT, retAction));
    }

    public void MRL_30779_UT_001_getNextEntertainmentPriorityZeroIdBranch() throws Exception {
        AudioModeConnector audioModeConnector = spy(AudioModeConnector.class);
        LinkedList<RequestObject> list = spy(new LinkedList<>());
        RequestObject requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL, "test");
        requestObject.setCurrentStatus(AudioModeManager.ACTION_WAIT);
        requestObject.setSourceChanged(true);
        list.add(requestObject);
        int sourceId = Whitebox.invokeMethod(audioModeConnector,
                TestConstants.GET_NEXT_ENTERTAINMENT_PRIORITY,
                list, AudioModeManager.ACTION_START);
        assertEquals(0, sourceId);
    }

    @Test
    public void MRL_73302_UT_001_updateAudioPathForSignalSource_NoChangedEnt_ChangedInf()
            throws Exception {
        RequestObject objInfo = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION,
                TestConstants.CLIENT_ID_1);
        objInfo.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);
        objInfo.setCurrentStatus(AudioModeManager.ACTION_STOP);
        objInfo.setSourceChanged(true);

        RequestObject objEnt = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA, TestConstants.CLIENT_ID_1);
        objEnt.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);
        objEnt.setCurrentStatus(AudioModeManager.ACTION_WAIT);
        objEnt.setSourceChanged(false);

        RequestObject objSignal = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_3,
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, TestConstants.CLIENT_ID_1);
        objSignal.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);
        objSignal.setCurrentStatus(AudioModeManager.ACTION_START);
        objSignal.setSourceChanged(true);

        LinkedList<RequestObject> retAction = new LinkedList<>();
        retAction.add(objInfo);
        retAction.add(objEnt);
        retAction.add(objSignal);
        LinkedList<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfos =
                new LinkedList<>();

        when(mInformationSequenceProcessor.process(anyInt(), any())).thenReturn(true);

        Whitebox.invokeMethod(mAudioModeConnector, "updateAudioPath", retAction,
                new AudioModeManager.ReasonInfo(), audioSourceStateInfos);

        verify(mSourceChangeSequenceProcessor, never()).sourceChange(anyInt(), anyInt());

        verify(mListener, times(1)).notifyAudioSourceStateListeners
                (eq(audioSourceStateInfos));

    }

    @Test
    public void MRL_73302_UT_002_updateAudioPathForSignalSource_ChangedEnt()
            throws Exception {
        RequestObject objEnt = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA, TestConstants.CLIENT_ID_1);
        objEnt.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);
        objEnt.setCurrentStatus(AudioModeManager.ACTION_START);
        objEnt.setSourceChanged(true);

        RequestObject objSignal = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_3,
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, TestConstants.CLIENT_ID_1);
        objSignal.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);
        objSignal.setCurrentStatus(AudioModeManager.ACTION_START);
        objSignal.setSourceChanged(true);

        LinkedList<RequestObject> retAction = new LinkedList<>();
        retAction.add(objEnt);
        retAction.add(objSignal);
        LinkedList<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfos =
                new LinkedList<>();

        when(mSourceChangeSequenceProcessor.sourceChange(anyInt(), anyInt())).thenReturn(true);

        Whitebox.invokeMethod(mAudioModeConnector, "updateAudioPathForSignalSource",
                retAction, new AudioModeManager.ReasonInfo(), audioSourceStateInfos);

        verify(mSourceChangeSequenceProcessor).sourceChange(anyInt(), anyInt());

        verify(mListener, times(1)).notifyAudioSourceStateListeners
                (eq(audioSourceStateInfos));

    }

    @Test
    public void MRL_73302_UT_003_updateAudioPathForSignalSource_ChangedEnt()
            throws Exception {
        RequestObject objEnt = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA, TestConstants.CLIENT_ID_1);
        objEnt.setRequestType(RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);
        objEnt.setCurrentStatus(AudioModeManager.ACTION_START);
        objEnt.setSourceChanged(true);

        RequestObject objSignal = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_3,
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, TestConstants.CLIENT_ID_1);
        objSignal.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_START);
        objSignal.setCurrentStatus(AudioModeManager.ACTION_START);
        objSignal.setSourceChanged(true);

        LinkedList<RequestObject> retAction = new LinkedList<>();
        retAction.add(objEnt);
        retAction.add(objSignal);
        LinkedList<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfos =
                new LinkedList<>();

        when(mSourceChangeSequenceProcessor.sourceChange(anyInt(), anyInt())).thenReturn(false);

        Whitebox.invokeMethod(mAudioModeConnector, "updateAudioPathForSignalSource",
                retAction, new AudioModeManager.ReasonInfo(), audioSourceStateInfos);

        verify(mSourceChangeSequenceProcessor).sourceChange(anyInt(), anyInt());

        verify(mListener, never()).notifyAudioSourceStateListeners(eq(audioSourceStateInfos));

    }

    @Test
    public void CACSS_16124_UT_001_test_isAudioSourceActive() {
        LinkedList<RequestObject> rqList = new LinkedList() {
            {
                RequestObject rq = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                        "sessId");
                rq.setCurrentStatus(AudioModeManager.ACTION_START);
                add(rq);
            }
        };
        when(mAudioStateMachine.gettingRequest()).thenReturn(rqList);
        assertTrue(mAudioModeConnector.isAudioSourceActive(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL));
    }

    @Test
    public void CACSS_16124_UT_002_test_isAudioSourceActive() {
        LinkedList<RequestObject> rqList = new LinkedList() {
            {
                RequestObject rq = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM,
                        "sessId");
                rq.setCurrentStatus(AudioModeManager.ACTION_START);
                add(rq);
            }
        };
        when(mAudioStateMachine.gettingRequest()).thenReturn(rqList);
        assertFalse(mAudioModeConnector.isAudioSourceActive(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL));
    }

    @Test
    public void CACSS_16124_UT_003_test_isAudioSourceActive() {
        LinkedList<RequestObject> rqList = new LinkedList() {
            {
                RequestObject rq = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                        "sessId");
                rq.setCurrentStatus(AudioModeManager.ACTION_DENY);
                add(rq);
            }
        };
        when(mAudioStateMachine.gettingRequest()).thenReturn(rqList);
        assertFalse(mAudioModeConnector.isAudioSourceActive(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL));
    }

    @Test
    public void CACSS_16124_UT_004_test_interruptStart() throws Exception {
        switchGen5Features(mAudioModeConnector, true);
        /*when(mListener.notifyEndPointService(anyInt())).thenReturn(
                AudioModeManager.END_POINT_OTHER_ERROR);*/

        Object mEndPointStreamChangeResultLock = mock(Object.class);
        doAnswer((InvocationOnMock invocation) -> {
            mAudioModeConnector.setEndPointStreamChangeResult(
                    AudioModeManager.END_POINT_OTHER_ERROR);
            return 0;
        }).when(mEndPointStreamChangeResultLock).wait(anyInt());
        Whitebox.setInternalState(mAudioModeConnector, "mEndPointStreamChangeResultLock",
                mEndPointStreamChangeResultLock);

        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.INTERRUPT_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, mResultList, mMockedReasonInfo,
                mock(LinkedList.class));
        verify(mAudioStateMachine).rollbackStartedAudioSource(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, AudioModeManager.ACTION_DENY);
    }

    @Test
    public void CACSS_16124_UT_005_test_interruptStart() throws Exception {
        switchGen5Features(mAudioModeConnector, true);
        Object mEndPointStreamChangeResultLock = mock(Object.class);
        doAnswer((InvocationOnMock invocation) -> {
            mAudioModeConnector.setEndPointStreamChangeResult(AudioModeManager.END_POINT_NO_ERROR);
            return 0;
        }).when(mEndPointStreamChangeResultLock).wait(anyInt());
        Whitebox.setInternalState(mAudioModeConnector, "mEndPointStreamChangeResultLock",
                mEndPointStreamChangeResultLock);

        RequestObject rq = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM,
                "sessId");
        rq.setCurrentStatus(AudioModeManager.ACTION_START);
        mResultList.add(rq);
        when(mSourceChangeSequenceProcessor.sourceChange(anyInt(), anyInt())).thenReturn(true);
        when(mInformationSequenceProcessor.process(anyInt(), any())).thenReturn(true);
        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.INTERRUPT_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, mResultList, mMockedReasonInfo,
                mock(LinkedList.class));
        verify(mAudioStateMachine, never()).rollbackStartedAudioSource(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, AudioModeManager.ACTION_DENY);
    }

    @Test
    public void CACSS_16124_UT_006_test_interruptStart() throws Exception {
        switchGen5Features(mAudioModeConnector, true);
        RequestObject rq = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM,
                "sessId");
        rq.setCurrentStatus(AudioModeManager.ACTION_START);
        mResultList.add(rq);
        when(mSourceChangeSequenceProcessor.sourceChange(anyInt(), anyInt())).thenReturn(true);
        when(mInformationSequenceProcessor.process(anyInt(), any())).thenReturn(false);
        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.INTERRUPT_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL, mResultList, mMockedReasonInfo,
                mock(LinkedList.class));
        verify(mAudioStateMachine).rollbackStartedAudioSource(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL, AudioModeManager.ACTION_DENY);
    }

    @Test
    public void CACSS_16124_UT_007_test_interruptStop() throws Exception {
        mockStatic(SystemClock.class);
        when(SystemClock.elapsedRealtime()).thenReturn(
                (long) 0, (long) 251,
                (long) 0, (long) 251,
                (long) 0, (long) 251);

        int sequenceNumber = mAudioModeConnector.getSequenceNumber() + 1;

        switchGen5Features(mAudioModeConnector, true);
        RequestObject intReq = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                TestConstants.CLIENT_ID_1);
        intReq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_STOP);
        intReq.setCurrentStatus(AudioModeManager.ACTION_STOP);
        intReq.setSourceChanged(true);

        mResultList.clear();
        mResultList.add(intReq);
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());
        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_INTERRUPT_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                mResultList, mMockedReasonInfo, mMockedList);

        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_STOP_ALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                mResultList, mMockedReasonInfo, mMockedList);

        mAudioModeConnector.processArbitrationResult(RequestObject.REQUEST_TYPE_AUDIO_MODE_OFF,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                mResultList, mMockedReasonInfo, mMockedList);

        verify(mInformationSequenceProcessor).process(eq(sequenceNumber), eq(mResultList));
        verify(mListener, times(2)).notifyAudioSourceStateListeners(mMockedList);
        verify(mListener, times(3)).notifyEndPointService(AudioModeManager.END_POINT_STOP);
    }

    @Test
    public void CACSS_16124_UT_007_test_notifyEndPointAndWaitForResult_timeout() throws Exception {
        mockStatic(SystemClock.class);
        when(SystemClock.elapsedRealtime()).thenReturn((long) 0, (long) 251);

        switchGen5Features(mAudioModeConnector, true);

        mAudioModeConnector.setEndPointStreamChangeResult(AudioModeManager.END_POINT_OTHER_ERROR);
        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.INTERRUPT_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, mResultList, mMockedReasonInfo,
                mock(LinkedList.class));
        verify(mAudioStateMachine).rollbackStartedAudioSource(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL, AudioModeManager.ACTION_DENY);
    }

    @Test
    public void CACSS_16124_UT_008_test_shouldNotifyEndPointService() throws Exception {
        switchGen5Features(mAudioModeConnector, true);

        RequestObject intReq = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                TestConstants.CLIENT_ID_1);
        intReq.setCurrentStatus(AudioModeManager.ACTION_STOP);
        mResultList.clear();
        mResultList.add(intReq);

        Assert.assertFalse(
                Whitebox.invokeMethod(mAudioModeConnector, TestConstants.SHOULD_NOTIFY_END_POINT,
                        mResultList));

        intReq.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL);
        Assert.assertTrue(
                Whitebox.invokeMethod(mAudioModeConnector, TestConstants.SHOULD_NOTIFY_END_POINT,
                        mResultList));

        intReq.setAudioSourceId(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL);
        Assert.assertTrue(
                Whitebox.invokeMethod(mAudioModeConnector, TestConstants.SHOULD_NOTIFY_END_POINT,
                        mResultList));

        intReq.setCurrentStatus(AudioModeManager.ACTION_DENY);
        Assert.assertFalse(
                Whitebox.invokeMethod(mAudioModeConnector, TestConstants.SHOULD_NOTIFY_END_POINT,
                        mResultList));
    }

    @Test
    public void CACSS_16124_UT_009_test_interruptCancel() throws Exception {
        mockStatic(SystemClock.class);
        when(SystemClock.elapsedRealtime()).thenReturn((long) 0, (long) 251);
        switchGen5Features(mAudioModeConnector, true);

        RequestObject intReq = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL,
                TestConstants.CLIENT_ID_1);
        intReq.setRequestType(RequestObject.REQUEST_TYPE_INTERRUPT_CANCEL);
        intReq.setCurrentStatus(AudioModeManager.ACTION_STOP);
        intReq.setSourceChanged(true);

        mResultList.clear();
        mResultList.add(intReq);
        doReturn(true).when(mInformationSequenceProcessor).process(anyInt(), any());

        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.INTERRUPT_CANCEL, mResultList,
                mMockedReasonInfo, mMockedList);

        verify(mListener).notifyEndPointService(AudioModeManager.END_POINT_STOP);
    }

    @Test
    public void CACSS_16124_UT_010_test_interruptStart() throws Exception {
        switchGen5Features(mAudioModeConnector, true);
        Object mEndPointStreamChangeResultLock = mock(Object.class);
        doAnswer((InvocationOnMock invocation) -> {
            mAudioModeConnector.setEndPointStreamChangeResult(AudioModeManager.END_POINT_NO_ERROR);
            return 0;
        }).when(mEndPointStreamChangeResultLock).wait(anyInt());
        Whitebox.setInternalState(mAudioModeConnector, "mEndPointStreamChangeResultLock",
                mEndPointStreamChangeResultLock);

        RequestObject intReq = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL,
                TestConstants.CLIENT_ID_1);
        intReq.setCurrentStatus(AudioModeManager.ACTION_STOP);
        intReq.setSourceChanged(true);

        mResultList.clear();
        mResultList.add(intReq);
        doReturn(false).when(mInformationSequenceProcessor).process(anyInt(), any());

        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.INTERRUPT_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                mResultList, mMockedReasonInfo, mMockedList);

        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.INTERRUPT_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL,
                mResultList, mMockedReasonInfo, mMockedList);

        verify(mListener, times(4)).notifyEndPointService(AudioModeManager.END_POINT_STOP);
    }

    @Test
    public void CACDF_173975_UT_001_3rdEntTransientTest() throws Exception {
        RequestObject thirdReq = new RequestObject(0,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT,
                TestConstants.CLIENT_ID_1);
        thirdReq.setCurrentStatus(AudioModeManager.ACTION_START);
        thirdReq.setSourceChanged(true);

        mResultList.clear();
        mResultList.add(thirdReq);

        assertEquals(AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION,
                AudioSourceIdUtil.audioSourceTypeById(thirdReq.getAudioSourceId()));

        Whitebox.invokeMethod(mAudioModeConnector, TestConstants.ON_3RD_PARTY_FOCUS_REQUEST,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT, mResultList,
                mMockedReasonInfo, mMockedList);

        verify(mSourceChangeSequenceProcessor, times(1)).sourceChange(anyInt(),
                anyInt(), any());
        verify(mInformationSequenceProcessor, times(0)).process(anyInt(), any());
    }
}
