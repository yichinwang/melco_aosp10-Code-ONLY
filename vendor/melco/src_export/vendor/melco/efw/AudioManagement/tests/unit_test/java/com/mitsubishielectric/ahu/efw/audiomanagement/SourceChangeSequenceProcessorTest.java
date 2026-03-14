/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;


import static com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService.VCPU_TIMEOUT_SECONDS;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.internal.ResponseSynchronousQueue;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SourceChangeRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SourceChangeStartNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Matchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;


@RunWith(PowerMockRunner.class)
@PrepareForTest({SourceChangeSequenceProcessor.class, CpuComManager.class, AudioModeConnector.class,
        AudioSourceIdUtil.class, SourceChangeStartNotification.class, DLog.class})
public class SourceChangeSequenceProcessorTest {

    @Spy
    private SourceChangeSequenceProcessor mSourceChangeSequenceProcessor
            = new SourceChangeSequenceProcessor(Mockito.mock(CpuComManager.class));

    @Mock
    private SourceChangeSequenceProcessor.Callback mCallback = null;

    @Before
    public void init() {
    }

    @Test
    public void MRL_2508_UT_001_test_sourceChangeStart() throws InterruptedException {
        int sequenceNumber = TestConstants.STANDARD_SEQUENCE_NUMBER_1;
        ResponseSynchronousQueue<SourceChangeStartNotification> mSourceChangeStartNotifications =
                mock(
                        ResponseSynchronousQueue.class);
        when(mSourceChangeStartNotifications.poll(eq(VCPU_TIMEOUT_SECONDS),
                eq(TimeUnit.SECONDS))).thenReturn(null);
        Whitebox.setInternalState(mSourceChangeSequenceProcessor, "mSourceChangeStartNotifications",
                mSourceChangeStartNotifications);

        assertFalse(mSourceChangeSequenceProcessor.sourceChange(sequenceNumber,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback));
        // mSourceChangeSequenceProcessor = spy(new SourceChangeSequenceProcessor(Mockito.mock
        // (CpuComManager.class)));
    }

    @Test
    public void MRL_2508_UT_002_test_sourceChangeStart() {
        doAnswer((InvocationOnMock invocation) -> {
            mCallback.onSourceChangeStart();
            return null;
        }).when(mSourceChangeSequenceProcessor).sourceChange(
                TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);

        boolean result = mSourceChangeSequenceProcessor.sourceChange(
                TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);
        assertFalse(result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2508_UT_003_test_sourceChangeException() {
        doAnswer((InvocationOnMock invocation) -> {
            throw new IllegalArgumentException();
        }).when(mSourceChangeSequenceProcessor).sourceChange(TestConstants.ILLEGAL_VALUE_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);

        mSourceChangeSequenceProcessor.sourceChange(TestConstants.ILLEGAL_VALUE_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);
    }

    @Test
    public void MRL_2547_UT_002_test_sourceChange2ndNotifyIsAlsoStart()
            throws InterruptedException {
        ResponseSynchronousQueue<SourceChangeStartNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));

        doAnswer(new Answer() {
            private int count = 0;

            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                SourceChangeStartNotification sourceChangeStartNotification =
                        new SourceChangeStartNotification();
                if (count == 0) {
                    sourceChangeStartNotification.setNotifyType(
                            SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
                    count++;
                    return sourceChangeStartNotification;
                } else if (count == 1) {
                    sourceChangeStartNotification.setNotifyType(
                            SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
                    count++;
                    return sourceChangeStartNotification;
                } else if (count == 2) {
                    sourceChangeStartNotification.setNotifyType(
                            SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE);
                    count++;
                    return sourceChangeStartNotification;
                } else {
                    count++;
                    return null;
                }
            }
        }).when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, mockedQueue);

        mSourceChangeSequenceProcessor.sourceChange(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);
        verify(mCallback).onSourceChangeStart();
        verify(mCallback).onPathChangeFinish();
    }

    @Test
    public void MRL_2547_UT_001_test_sourceChange1stNotifyIsEnd() throws InterruptedException {
        ResponseSynchronousQueue<SourceChangeStartNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));

        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE);

        doAnswer((InvocationOnMock invocation) -> sourceChangeStartNotification)
                .when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, mockedQueue);

        mSourceChangeSequenceProcessor.sourceChange(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);
        verify(mCallback, never()).onSourceChangeStart();
        verify(mCallback, never()).onPathChangeFinish();
    }

    @Test
    public void MRL_2547_UT_002_test_sourceChangeAllNotifiesIsNotNull() {
        ResponseSynchronousQueue<SourceChangeStartNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));

        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);

        mSourceChangeSequenceProcessor.setShouldKeepMuteState(true);

        try {
            doAnswer((InvocationOnMock invocation) -> {
                sourceChangeStartNotification.setNotifyType(
                        SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
                return sourceChangeStartNotification;
            }).doAnswer((InvocationOnMock invocation) -> {
                sourceChangeStartNotification.setNotifyType(
                        SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE);
                return sourceChangeStartNotification;
            }).when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }

        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, mockedQueue);

        boolean res;
        res = mSourceChangeSequenceProcessor.sourceChange(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);

        try {
            final int TWICE = 2;
            Mockito.verify(mockedQueue, Mockito.times(TWICE)).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
        Assert.assertTrue(res);
    }

    @Test
    public void MRL_2547_UT_003_test_sourceChangeStart1stNotifyIsNotNull()
            throws InterruptedException {
        ResponseSynchronousQueue<SourceChangeStartNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));

        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
        final boolean[] flagSelectObject = {false};

        doAnswer((InvocationOnMock invocation) -> {
            flagSelectObject[0] = !flagSelectObject[0];
            if (flagSelectObject[0]) {
                return sourceChangeStartNotification;
            } else {
                return null;
            }
        }).when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, mockedQueue);

        mSourceChangeSequenceProcessor.sourceChange(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);
    }

    @Test
    public void MRL_2547_UT_004_test_sourceChangeStartPathToEnd()
            throws RemoteException {
        mockStatic(AudioSourceIdUtil.class);
        try {
            when(AudioSourceIdUtil.class, "getFadeoutTimeByAudioSourceId",
                    anyInt()).thenReturn(SourceChangeRequest.FADEOUT_MINIMUM_TIME);
        } catch (Exception e) {
            throw new RemoteException();
        }

        ResponseSynchronousQueue<SourceChangeStartNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));

        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
        try {
            doAnswer((InvocationOnMock invocation) -> {
                sourceChangeStartNotification.setNotifyType(
                        SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
                return sourceChangeStartNotification;
            }).doAnswer((InvocationOnMock invocation) -> {
                sourceChangeStartNotification.setNotifyType(
                        SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE);
                return sourceChangeStartNotification;
            }).when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }

        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, mockedQueue);
        boolean res;
        res = mSourceChangeSequenceProcessor.sourceChange(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);

        Assert.assertTrue(res);
        try {
            final int TWICE = 2;
            Mockito.verify(mockedQueue, Mockito.times(TWICE)).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
    }

    @Test
    public void MRL_2547_UT_005_test_sourceChangeStartException1() throws InterruptedException {
        ResponseSynchronousQueue<SourceChangeStartNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));

        doThrow(new InterruptedException()).when(mockedQueue).poll(
                AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, mockedQueue);

        mSourceChangeSequenceProcessor.sourceChange(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);
    }

    @Test
    public void MRL_2508_UT_004_test_sourceChange_Exception() throws InterruptedException {
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);

        ResponseSynchronousQueue<SourceChangeStartNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));

        doReturn(sourceChangeStartNotification).doThrow(new InterruptedException())
                .when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, mockedQueue);

        mSourceChangeSequenceProcessor.sourceChange(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);
    }

    @Test
    public void MRL_21510_UT_016_test_sourceChange_InterrupterSleep()
            throws Exception {
        final int sleepTime = 100;
        final int ONCE = 1;
        final int TWICE = 2;
        mockStatic(AudioSourceIdUtil.class);
        DLog mockDLog = mock(DLog.class);

        when(AudioSourceIdUtil.class, "getFadeoutTimeByAudioSourceId",
                anyInt()).thenReturn(SourceChangeRequest.FADEOUT_MINIMUM_TIME);

        ResponseSynchronousQueue<SourceChangeStartNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));

        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);

        doAnswer((InvocationOnMock invocation) -> {
            sourceChangeStartNotification.setNotifyType(
                    SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
            return sourceChangeStartNotification;
        }).doAnswer((InvocationOnMock invocation) -> {
            sourceChangeStartNotification.setNotifyType(
                    SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE);
            return sourceChangeStartNotification;
        }).when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        mockStatic(Thread.class);
        doThrow(new InterruptedException()).when(Thread.class);
        Thread.sleep(sleepTime);

        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, mockedQueue);
        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.M_DLOG, mockDLog);

        mSourceChangeSequenceProcessor.sourceChange(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback);

        Mockito.verify(mockedQueue, Mockito.times(TWICE)).poll(
                AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        verify(mockDLog, times(ONCE)).w(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6020);
    }

    @Test
    public void MRL_21510_UT_017_test_ICpuComServiceListener_SrcChangeStart() throws Exception {
        int ONCE = 1;
        long THREE_SEC = 3;
        CpuComManager testCpuCom = mock(CpuComManager.class);
        ArgumentCaptor<ICpuComServiceListener> argument = ArgumentCaptor.forClass(
                ICpuComServiceListener.class);
        ResponseSynchronousQueue queue = mock(ResponseSynchronousQueue.class);

        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION;
        command.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE
        };

        doNothing().when(testCpuCom).subscribeCB(anyObject(), argument.capture());
        SourceChangeSequenceProcessor testProc = new SourceChangeSequenceProcessor(testCpuCom);

        ICpuComServiceListener listener = argument.getValue();
        Whitebox.setInternalState(testProc,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, queue);

        listener.onReceiveCmd(command);

        verify(queue, times(ONCE)).offer(Matchers.any(), Matchers.eq(THREE_SEC),
                Matchers.eq(TimeUnit.SECONDS));
    }

    @Test
    public void MRL_21510_UT_018_test_ICpuComServiceListener_NotSrcChange() throws Exception {
        long THREE_SEC = 3;
        CpuComManager testCpuCom = mock(CpuComManager.class);
        ArgumentCaptor<ICpuComServiceListener> argument = ArgumentCaptor.forClass(
                ICpuComServiceListener.class);
        ResponseSynchronousQueue queue = mock(ResponseSynchronousQueue.class);

        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_AUX_DETECTION_INFO_NOTIFICATION;
        command.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE
        };

        doNothing().when(testCpuCom).subscribeCB(anyObject(), argument.capture());
        SourceChangeSequenceProcessor testProc = new SourceChangeSequenceProcessor(testCpuCom);

        Whitebox.setInternalState(testProc,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, queue);

        ICpuComServiceListener listener = argument.getValue();
        listener.onReceiveCmd(command);

        verify(queue, never()).offer(Matchers.any(), Matchers.eq(THREE_SEC),
                Matchers.eq(TimeUnit.SECONDS));
    }

    @Test
    public void MRL_21510_UT_019_test_ICpuComServiceListener_SrcChange_Exception()
            throws Exception {
        int ONCE = 1;
        long THREE_SEC = 3;
        CpuComManager testCpuCom = mock(CpuComManager.class);
        ArgumentCaptor<ICpuComServiceListener> argument = ArgumentCaptor.forClass(
                ICpuComServiceListener.class);
        ResponseSynchronousQueue<SourceChangeStartNotification> queue = spy(
                new ResponseSynchronousQueue<>());
        DLog mockDLog = mock(DLog.class);

        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION;
        command.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE
        };

        doNothing().when(testCpuCom).subscribeCB(anyObject(), argument.capture());
        SourceChangeSequenceProcessor testProc = new SourceChangeSequenceProcessor(testCpuCom);

        doThrow(new InterruptedException()).when(queue).offer(anyObject(), Matchers.eq(THREE_SEC),
                Matchers.eq(TimeUnit.SECONDS));

        ICpuComServiceListener listener = argument.getValue();
        Whitebox.setInternalState(testProc,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, queue);
        Whitebox.setInternalState(testProc,
                TestConstants.M_DLOG, mockDLog);

        listener.onReceiveCmd(command);

        verify(queue, times(ONCE)).offer(Matchers.any(), Matchers.eq(THREE_SEC),
                Matchers.eq(TimeUnit.SECONDS));
        verify(mockDLog, times(ONCE)).w(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6002);
    }

    @Test
    public void MRL_9608_UT_test_01_interrupt() {
        /* test interrupt() call */
        AtomicBoolean isInterrupted = Whitebox.getInternalState(mSourceChangeSequenceProcessor,
                TestConstants.FIELD_IS_INTERRUPTED);
        assertFalse(isInterrupted.get());

        mSourceChangeSequenceProcessor.interrupt();

        isInterrupted = Whitebox.getInternalState(mSourceChangeSequenceProcessor,
                TestConstants.FIELD_IS_INTERRUPTED);
        assertTrue(isInterrupted.get());
    }

    @Test
    public void MRL_9608_UT_test_02_interrupt() throws InterruptedException {
        /* test first mIsInterrupted check */
        ResponseSynchronousQueue<SourceChangeStartNotification> queue = spy(
                new ResponseSynchronousQueue<>());
        doAnswer((InvocationOnMock invocation) -> {
            mSourceChangeSequenceProcessor.interrupt();
            return null;
        }).when(queue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, queue);

        assertFalse(mSourceChangeSequenceProcessor.sourceChange(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM,
                mCallback));
        AtomicBoolean isInterrupted = Whitebox.getInternalState(mSourceChangeSequenceProcessor,
                TestConstants.FIELD_IS_INTERRUPTED);
        assertFalse(isInterrupted.get());
    }

    @Test
    public void MRL_9608_UT_test_03_interrupt() throws InterruptedException {
        /* test second mIsInterrupted check */

        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);

        final int[] counter = {0};
        ResponseSynchronousQueue<SourceChangeStartNotification> queue = spy(
                new ResponseSynchronousQueue<>());
        doAnswer((InvocationOnMock invocation) -> {
            if (counter[0]++ == 0) {
                return sourceChangeStartNotification;
            } else {
                mSourceChangeSequenceProcessor.interrupt();
                return null;
            }
        }).when(queue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, queue);

        assertFalse(mSourceChangeSequenceProcessor.sourceChange(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM,
                mCallback));
        AtomicBoolean isInterrupted = Whitebox.getInternalState(mSourceChangeSequenceProcessor,
                TestConstants.FIELD_IS_INTERRUPTED);
        assertFalse(isInterrupted.get());
    }

    @Test
    public void CACDF_31552_UT_test_interrupt_during_shutdown_on_start()
            throws InterruptedException {
        final int INVOCATIONS = 1;
        final int NOT_INVOCED = 0;
        /* test first mIsInterrupted check during shutdown */
        ResponseSynchronousQueue<SourceChangeStartNotification> queue = spy(
                new ResponseSynchronousQueue<>());
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();

        doAnswer((InvocationOnMock invocation) -> {
            sourceChangeStartNotification.setNotifyType(
                    SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
            mSourceChangeSequenceProcessor.interrupt();
            final AtomicBoolean isInterruptedCallbackCheck = Whitebox.getInternalState(
                    mSourceChangeSequenceProcessor,
                    TestConstants.FIELD_IS_INTERRUPTED);
            assertTrue(isInterruptedCallbackCheck.get());
            return sourceChangeStartNotification;
        }).when(queue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, queue);

        AtomicBoolean isInterrupted = Whitebox.getInternalState(mSourceChangeSequenceProcessor,
                TestConstants.FIELD_IS_INTERRUPTED);
        assertFalse(isInterrupted.get());

        assertFalse(mSourceChangeSequenceProcessor.sourceChange(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM,
                mCallback));

        verify(mCallback, times(INVOCATIONS)).onSourceChangeStart();
        verify(mCallback, times(NOT_INVOCED)).onPathChangeFinish();
    }

    @Test
    public void CACDF_31552_UT_test_interrupt_during_shutdown_min_fadeout()
            throws InterruptedException {
        final int INVOCATIONS = 1;
        final int NOT_INVOCED = 0;
        /* test first mIsInterrupted check during shutdown */
        ResponseSynchronousQueue<SourceChangeStartNotification> queue = spy(
                new ResponseSynchronousQueue<>());
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();

        doAnswer((InvocationOnMock invocation) -> {
            sourceChangeStartNotification.setNotifyType(
                    SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
            mSourceChangeSequenceProcessor.interrupt();
            final AtomicBoolean isInterruptedCallbackCheck = Whitebox.getInternalState(
                    mSourceChangeSequenceProcessor,
                    TestConstants.FIELD_IS_INTERRUPTED);
            assertTrue(isInterruptedCallbackCheck.get());
            return sourceChangeStartNotification;
        }).when(queue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, queue);

        AtomicBoolean isInterrupted = Whitebox.getInternalState(mSourceChangeSequenceProcessor,
                TestConstants.FIELD_IS_INTERRUPTED);
        assertFalse(isInterrupted.get());

        assertFalse(mSourceChangeSequenceProcessor.sourceChange(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA,
                mCallback));

        verify(mCallback, times(INVOCATIONS)).onSourceChangeStart();
        verify(mCallback, times(NOT_INVOCED)).onPathChangeFinish();
    }

    @Test
    public void CACDF_31552_UT_test_interrupt_during_shutdown_on_finish()
            throws InterruptedException {
        final int INVOCATIONS = 1;
        final int NOT_INVOCED = 0;
        /* test second mIsInterrupted check during shutdown */
        ResponseSynchronousQueue<SourceChangeStartNotification> queue = spy(
                new ResponseSynchronousQueue<>());
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();

        doAnswer((InvocationOnMock invocation) -> {
            sourceChangeStartNotification.setNotifyType(
                    SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
            return sourceChangeStartNotification;
        }).doAnswer((InvocationOnMock invocation) -> {
            sourceChangeStartNotification.setNotifyType(
                    SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE);
            mSourceChangeSequenceProcessor.interrupt();
            final AtomicBoolean isInterruptedCallbackCheck = Whitebox.getInternalState(
                    mSourceChangeSequenceProcessor,
                    TestConstants.FIELD_IS_INTERRUPTED);
            assertTrue(isInterruptedCallbackCheck.get());
            return sourceChangeStartNotification;
        }).when(queue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(mSourceChangeSequenceProcessor,
                TestConstants.SOURCE_CHANGE_START_NOTIFICATIONS, queue);

        AtomicBoolean isInterrupted = Whitebox.getInternalState(mSourceChangeSequenceProcessor,
                TestConstants.FIELD_IS_INTERRUPTED);
        assertFalse(isInterrupted.get());

        assertFalse(mSourceChangeSequenceProcessor.sourceChange(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM,
                mCallback));

        verify(mCallback, times(INVOCATIONS)).onSourceChangeStart();
        verify(mCallback, times(NOT_INVOCED)).onPathChangeFinish();
    }

    @Test
    public void test_LastAudioSourceId() {
        int sequenceNumber = TestConstants.STANDARD_SEQUENCE_NUMBER_1;
        mSourceChangeSequenceProcessor.setLastAudioSourceId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM);
        assertTrue(mSourceChangeSequenceProcessor.sourceChange(sequenceNumber,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM, mCallback));
        verify(mCallback, times(0)).onSourceChangeStart();
        verify(mCallback, times(1)).onPathChangeFinish();
    }

    @Test
    public void MRL_21510_UT_020_test_resubscribeToCpuComManager() {
        final int ONCE = 1;
        final int TWICE = 2;
        CpuComManager cpuComManager = mock(CpuComManager.class);
        ICpuComServiceListener testListener = mock(ICpuComServiceListener.class);
        SourceChangeSequenceProcessor testProc = new SourceChangeSequenceProcessor(cpuComManager);

        Whitebox.setInternalState(testProc, TestConstants.CPU_COM_SERVICE_LISTENER, testListener);

        verify(cpuComManager, times(ONCE)).subscribeCB(anyObject(), anyObject());
        testProc.resubscribeToCpuComManager();
        verify(cpuComManager, times(TWICE)).subscribeCB(anyObject(), anyObject());
    }
}
