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
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeStateNotification;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.SynchronousQueue;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, AudioModeStateRequest.class,
        AudioModeStateNotification.class})
public class AudioModeStateRequestTest {

    private IAudioModeServiceIntegerCallback mIAudioModeServiceIntegerCallback;
    @Mock
    private AmmConnector mAmmConnector;
    @Mock
    private AmmService mAmmService;
    @Mock
    private CpuComManager mCpuComManager;
    @Mock
    private SynchronousQueue<AudioModeStateNotification> mAudioModeStateNotificationQueue;
    @Mock
    private DLog mDlog;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        mIAudioModeServiceIntegerCallback = PowerMockito.spy(
                new IAudioModeServiceIntegerCallback.Stub() {
                    @Override
                    public void onSuccess(int result) {

                    }

                    @Override
                    public void onFailure(String msg) {

                    }
                });
        when(mAmmConnector.getSequenceNumber()).thenReturn(1);
        when(mAmmService.isAudioModeManagerStarted()).thenReturn(true);
    }

    @Test
    public void MRL_16211_UT_001_runOK() throws RemoteException, InterruptedException {
        AudioModeStateNotification mAudioModeStateNotification = mock(
                AudioModeStateNotification.class);
        when(mAudioModeStateNotification.getAudioMode()).thenReturn(1);

        when(mAudioModeStateNotificationQueue.poll(anyInt(), any())).thenReturn(
                mAudioModeStateNotification);

        AudioModeStateRequest mAudioModeStateRequest = new AudioModeStateRequest(
                mIAudioModeServiceIntegerCallback, mAmmConnector, mAmmService, mCpuComManager,
                mAudioModeStateNotificationQueue, mDlog);

        mAudioModeStateRequest.run();

        verify(mIAudioModeServiceIntegerCallback).onSuccess(anyInt());
    }

    @Test
    public void MRL_16211_UT_002_tryInterruptedException()
            throws InterruptedException {

        AudioModeStateRequest mAudioModeStateRequest = new AudioModeStateRequest(
                mIAudioModeServiceIntegerCallback, mAmmConnector, mAmmService, mCpuComManager,
                mAudioModeStateNotificationQueue, mDlog);

        when(mAudioModeStateNotificationQueue.poll(anyInt(), any())).thenThrow(
                new InterruptedException());
        mAudioModeStateRequest.run();

        verify(mDlog).w(DLog.LOG_ID_AUDIOMODESERVICE_2064);
        assertTrue(Thread.interrupted());
    }

    @Test
    public void MRL_16211_UT_003_isAudioModeManagerStartedFalse()
            throws RemoteException {
        when(mAmmService.isAudioModeManagerStarted()).thenReturn(false);
        AudioModeStateRequest mAudioModeStateRequest = new AudioModeStateRequest(
                mIAudioModeServiceIntegerCallback, mAmmConnector, mAmmService, mCpuComManager,
                mAudioModeStateNotificationQueue, mDlog);

        mAudioModeStateRequest.run();

        verify(mIAudioModeServiceIntegerCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_004_notificationNull()
            throws RemoteException, InterruptedException {
        when(mAudioModeStateNotificationQueue.poll(anyInt(), any())).thenReturn(null);

        AudioModeStateRequest mAudioModeStateRequest = new AudioModeStateRequest(
                mIAudioModeServiceIntegerCallback, mAmmConnector, mAmmService, mCpuComManager,
                mAudioModeStateNotificationQueue, mDlog);

        mAudioModeStateRequest.run();

        verify(mIAudioModeServiceIntegerCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_005_tryRemoteException() {
        mIAudioModeServiceIntegerCallback = PowerMockito.spy(
                new IAudioModeServiceIntegerCallback.Stub() {
                    @Override
                    public void onSuccess(int result) {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });

        AudioModeStateRequest mAudioModeStateRequest = new AudioModeStateRequest(
                mIAudioModeServiceIntegerCallback, mAmmConnector, mAmmService, mCpuComManager,
                mAudioModeStateNotificationQueue, mDlog);

        mAudioModeStateRequest.run();
        verify(mDlog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2065), anyObject());
    }

    @Test
    public void MRL_33439_UT_004_ignoredAudioModeStateRequest() {
        AudioModeStateRequest mAudioModeStateRequest = new AudioModeStateRequest(
                mIAudioModeServiceIntegerCallback, mAmmConnector, mAmmService, mCpuComManager,
                mAudioModeStateNotificationQueue, mDlog);
        Thread.currentThread().interrupt();
        mAudioModeStateRequest.run();
        verify(mDlog).i(DLog.LOG_ID_AUDIOMODESERVICE_21BD);
        assertFalse(Thread.interrupted());
    }

    @Test
    public void MRL_33439_UT_005_ignoredAudioModeStateRequest_RemoteException() {
        mIAudioModeServiceIntegerCallback = PowerMockito.spy(
                new IAudioModeServiceIntegerCallback.Stub() {
                    @Override
                    public void onSuccess(int result) {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });
        AudioModeStateRequest mAudioModeStateRequest = new AudioModeStateRequest(
                mIAudioModeServiceIntegerCallback, mAmmConnector, mAmmService, mCpuComManager,
                mAudioModeStateNotificationQueue, mDlog);
        Thread.currentThread().interrupt();
        mAudioModeStateRequest.run();
        verify(mDlog).i(DLog.LOG_ID_AUDIOMODESERVICE_21BD);
        assertFalse(Thread.interrupted());
        verify(mDlog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21CA), anyObject());
    }
}
