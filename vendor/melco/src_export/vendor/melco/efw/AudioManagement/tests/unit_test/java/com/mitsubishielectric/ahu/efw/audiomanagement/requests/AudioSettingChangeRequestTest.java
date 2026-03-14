/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmConnector;
import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingNotification;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.SynchronousQueue;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, AudioSettingNotification.class, AudioModeManager.AudioSettings.class})
public class AudioSettingChangeRequestTest {

    private IAudioModeServiceCallback mIAudioModeServiceCallback;
    @Mock
    private AmmConnector mAmmConnector;
    @Mock
    private AmmService mAmmService;
    @Mock
    private CpuComManager mCpuComManager;
    @Mock
    private SynchronousQueue<AudioSettingNotification> mAudioSettingNotificationQueue;
    @Mock
    private DLog mDlog;
    private AudioModeManager.AudioSettings mAudioSettings;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        mIAudioModeServiceCallback = PowerMockito.spy(
                new IAudioModeServiceCallback.Stub() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onFailure(String msg) {

                    }
                });
        when(mAmmConnector.getSequenceNumber()).thenReturn(1);
        when(mAmmService.isAudioModeManagerStarted()).thenReturn(true);
        mAudioSettings = mock(AudioModeManager.AudioSettings.class);
        when(mAmmService.getAudioSettings()).thenReturn(mAudioSettings);
    }

    @Test
    public void MRL_16211_UT_001_runOK() throws RemoteException, InterruptedException {
        AudioSettingNotification mAudioSettingNotification = mock(
                AudioSettingNotification.class);

        when(mAudioSettingNotificationQueue.poll(anyInt(), any())).thenReturn(
                mAudioSettingNotification);

        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);

        mAudioSettingRequest.run();

        verify(mIAudioModeServiceCallback).onSuccess();
    }

    @Test
    public void MRL_16211_UT_002_requestAudioSettingFromVCPUTrue() throws RemoteException {
        when(mAmmService.requestAudioSettingFromVCPU()).thenReturn(true);

        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);

        mAudioSettingRequest.run();
        verify(mIAudioModeServiceCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_003_audioSettingNull() throws RemoteException {
        when(mAmmService.getAudioSettings()).thenAnswer(new Answer() {
            private int count = 0;

            public Object answer(InvocationOnMock invocation) {
                if (count++ == 0) {
                    return null;
                }

                return mAudioSettings;
            }
        });
        when(mAmmService.requestAudioSettingFromVCPU()).thenReturn(true);

        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);

        mAudioSettingRequest.run();
        verify(mIAudioModeServiceCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_004_audioSettingNullrequestAudioSettingFromVCPUFalse()
            throws RemoteException {
        when(mAmmService.getAudioSettings()).thenReturn(null);
        when(mAmmService.requestAudioSettingFromVCPU()).thenReturn(false);

        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);

        mAudioSettingRequest.run();
        verify(mIAudioModeServiceCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_005_audioSettingNullRemoteException() {
        when(mAmmService.getAudioSettings()).thenReturn(null);
        when(mAmmService.requestAudioSettingFromVCPU()).thenReturn(false);
        mIAudioModeServiceCallback = PowerMockito.spy(
                new IAudioModeServiceCallback.Stub() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });

        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);

        mAudioSettingRequest.run();
        verify(mDlog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2054), anyObject());
    }

    @Test
    public void MRL_16211_UT_006_notificationNull() throws RemoteException, InterruptedException {
        when(mAudioSettingNotificationQueue.poll(anyInt(), any())).thenReturn(
                null);

        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);

        mAudioSettingRequest.run();

        verify(mIAudioModeServiceCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_007_notificationNullRemoteException() throws InterruptedException {
        mIAudioModeServiceCallback = PowerMockito.spy(
                new IAudioModeServiceCallback.Stub() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });

        when(mAudioSettingNotificationQueue.poll(anyInt(), any())).thenReturn(
                null);

        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);

        mAudioSettingRequest.run();

        verify(mDlog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2058), anyObject());
    }

    @Test
    public void MRL_16211_UT_008_isAudioModeManagerStartedFalseRemoteException()
            throws InterruptedException {
        mIAudioModeServiceCallback = PowerMockito.spy(
                new IAudioModeServiceCallback.Stub() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });
        when(mAmmService.isAudioModeManagerStarted()).thenReturn(false);
        when(mAudioSettingNotificationQueue.poll(anyInt(), any())).thenReturn(
                null);

        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);

        mAudioSettingRequest.run();

        verify(mDlog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2058), anyObject());
    }

    @Test
    public void MRL_16211_UT_009_interruptedException() throws InterruptedException {
        when(mAudioSettingNotificationQueue.poll(anyInt(), any())).thenThrow(
                new InterruptedException());

        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);

        mAudioSettingRequest.run();

        verify(mDlog).w(DLog.LOG_ID_AUDIOMODESERVICE_2055);
        assertTrue(Thread.interrupted());
    }

    @Test
    public void MRL_16211_UT_010_isSettingAbsent() throws RemoteException {
        when(mAudioSettings.isSettingAbsent(anyInt())).thenReturn(true);

        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);
        mAudioSettingRequest.run();

        verify(mDlog).i(DLog.LOG_ID_AUDIOMODESERVICE_2053);
        verify(mIAudioModeServiceCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_011_isSettingAbsentRemoteException() throws RemoteException {
        when(mAudioSettings.isSettingAbsent(anyInt())).thenReturn(true);
        mIAudioModeServiceCallback = PowerMockito.spy(
                new IAudioModeServiceCallback.Stub() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });
        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);
        mAudioSettingRequest.run();

        verify(mDlog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2054), anyObject());
        verify(mIAudioModeServiceCallback).onFailure(any());
    }

    @Test
    public void MRL_33439_UT_006_ignoredAudioSettingChangeRequest() {
        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);
        Thread.currentThread().interrupt();
        mAudioSettingRequest.run();
        verify(mDlog).i(DLog.LOG_ID_AUDIOMODESERVICE_21BE);
        assertFalse(Thread.interrupted());
    }

    @Test
    public void MRL_33439_UT_007_ignoredAudioSettingChangeRequest_RemoteException() {
        mIAudioModeServiceCallback = PowerMockito.spy(
                new IAudioModeServiceCallback.Stub() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });
        AudioSettingChangeRequest mAudioSettingRequest = new AudioSettingChangeRequest(
                1, 1,
                mIAudioModeServiceCallback, mAmmService, mDlog, mCpuComManager,
                mAudioSettingNotificationQueue);
        Thread.currentThread().interrupt();
        mAudioSettingRequest.run();
        verify(mDlog).i(DLog.LOG_ID_AUDIOMODESERVICE_21BE);
        verify(mDlog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21CB), anyObject());
        assertFalse(Thread.interrupted());
    }
}
