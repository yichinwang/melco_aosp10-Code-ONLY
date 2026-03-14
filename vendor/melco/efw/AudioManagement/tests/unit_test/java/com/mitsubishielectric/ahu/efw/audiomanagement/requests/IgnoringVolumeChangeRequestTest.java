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
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIgnoringVolumeChangeCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeIgnoringResponse;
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
@PrepareForTest({DLog.class,
        VolumeChangeIgnoringResponse.class, IAudioModeServiceIgnoringVolumeChangeCallback.class})
public class IgnoringVolumeChangeRequestTest {

    private IAudioModeServiceIgnoringVolumeChangeCallback
            mIAudioModeServiceIgnoringVolumeChangeCallback;
    @Mock
    private AmmConnector mAmmConnector;
    @Mock
    private AmmService mAmmService;
    @Mock
    private CpuComManager mCpuComManager;
    @Mock
    private SynchronousQueue<VolumeChangeIgnoringResponse> mVolumeChangeIgnoringResponseQueue;
    @Mock
    private DLog mDlog;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        mIAudioModeServiceIgnoringVolumeChangeCallback = PowerMockito.spy(
                new IAudioModeServiceIgnoringVolumeChangeCallback.Stub() {
                    @Override
                    public void onSuccess(
                            AudioModeManager.ResultIgnoringVolumeChange ignoringVolumeChange) {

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
        VolumeChangeIgnoringResponse mVolumeChangeIgnoringResponse = mock(
                VolumeChangeIgnoringResponse.class);

        when(mVolumeChangeIgnoringResponseQueue.poll(anyInt(), any())).thenReturn(
                mVolumeChangeIgnoringResponse);

        IgnoringVolumeChangeRequest mIgnoringVolumeChangeRequest = new IgnoringVolumeChangeRequest(
                1, 0,
                mIAudioModeServiceIgnoringVolumeChangeCallback, mCpuComManager, mDlog,
                mVolumeChangeIgnoringResponseQueue,
                mAmmService);

        mIgnoringVolumeChangeRequest.run();

        verify(mIAudioModeServiceIgnoringVolumeChangeCallback).onSuccess(any());
    }

    @Test
    public void MRL_16211_UT_002_runResponseNull() throws RemoteException, InterruptedException {
        when(mVolumeChangeIgnoringResponseQueue.poll(anyInt(), any())).thenReturn(
                null);

        IgnoringVolumeChangeRequest mIgnoringVolumeChangeRequest = new IgnoringVolumeChangeRequest(
                1, 0,
                mIAudioModeServiceIgnoringVolumeChangeCallback, mCpuComManager, mDlog,
                mVolumeChangeIgnoringResponseQueue,
                mAmmService);

        mIgnoringVolumeChangeRequest.run();
        verify(mIAudioModeServiceIgnoringVolumeChangeCallback).onFailure(any());

        verify(mDlog).w(DLog.LOG_ID_AUDIOMODESERVICE_2172);
    }

    @Test
    public void MRL_16211_UT_003_runRemoteException() throws RemoteException, InterruptedException {
        VolumeChangeIgnoringResponse mVolumeChangeIgnoringResponse = mock(
                VolumeChangeIgnoringResponse.class);
        mIAudioModeServiceIgnoringVolumeChangeCallback = PowerMockito.spy(
                new IAudioModeServiceIgnoringVolumeChangeCallback.Stub() {
                    @Override
                    public void onSuccess(
                            AudioModeManager.ResultIgnoringVolumeChange ignoringVolumeChange) {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });

        when(mVolumeChangeIgnoringResponseQueue.poll(anyInt(), any())).thenReturn(
                null);

        IgnoringVolumeChangeRequest mIgnoringVolumeChangeRequest = new IgnoringVolumeChangeRequest(
                1, 0,
                mIAudioModeServiceIgnoringVolumeChangeCallback, mCpuComManager, mDlog,
                mVolumeChangeIgnoringResponseQueue,
                mAmmService);

        mIgnoringVolumeChangeRequest.run();

        verify(mDlog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2173), anyObject());
    }

    @Test
    public void MRL_16211_UT_004_runInterruptedException() throws InterruptedException {
        when(mVolumeChangeIgnoringResponseQueue.poll(anyInt(), any())).thenThrow(
                new InterruptedException());

        IgnoringVolumeChangeRequest mIgnoringVolumeChangeRequest = new IgnoringVolumeChangeRequest(
                1, 0,
                mIAudioModeServiceIgnoringVolumeChangeCallback, mCpuComManager, mDlog,
                mVolumeChangeIgnoringResponseQueue,
                mAmmService);

        mIgnoringVolumeChangeRequest.run();

        verify(mDlog).w(DLog.LOG_ID_AUDIOMODESERVICE_2170);
        assertTrue(Thread.interrupted());
    }

    @Test
    public void MRL_16211_UT_005_runRemoteException() throws RemoteException, InterruptedException {
        VolumeChangeIgnoringResponse mVolumeChangeIgnoringResponse = mock(
                VolumeChangeIgnoringResponse.class);

        when(mVolumeChangeIgnoringResponseQueue.poll(anyInt(), any())).thenReturn(
                mVolumeChangeIgnoringResponse);

        when(mAmmService.isAudioModeManagerStarted()).thenReturn(false);

        IgnoringVolumeChangeRequest mIgnoringVolumeChangeRequest = new IgnoringVolumeChangeRequest(
                1, 0,
                mIAudioModeServiceIgnoringVolumeChangeCallback, mCpuComManager, mDlog,
                mVolumeChangeIgnoringResponseQueue,
                mAmmService);

        mIgnoringVolumeChangeRequest.run();

        verify(mIAudioModeServiceIgnoringVolumeChangeCallback).onFailure(any());
    }

    @Test
    public void MRL_33439_UT_015_ignoredIgnoringVolumeChangeRequest() {
        IgnoringVolumeChangeRequest mIgnoringVolumeChangeRequest = new IgnoringVolumeChangeRequest(
                1, 0,
                mIAudioModeServiceIgnoringVolumeChangeCallback, mCpuComManager, mDlog,
                mVolumeChangeIgnoringResponseQueue,
                mAmmService);
        Thread.currentThread().interrupt();
        mIgnoringVolumeChangeRequest.run();
        verify(mDlog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C1);
        assertFalse(Thread.interrupted());
    }

    @Test
    public void MRL_33439_UT_016_ignoredIgnoringVolumeChangeRequest_RemoteException() {
        mIAudioModeServiceIgnoringVolumeChangeCallback = PowerMockito.spy(
                new IAudioModeServiceIgnoringVolumeChangeCallback.Stub() {
                    @Override
                    public void onSuccess(
                            AudioModeManager.ResultIgnoringVolumeChange ignoringVolumeChange) {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });
        IgnoringVolumeChangeRequest mIgnoringVolumeChangeRequest = new IgnoringVolumeChangeRequest(
                1, 0,
                mIAudioModeServiceIgnoringVolumeChangeCallback, mCpuComManager, mDlog,
                mVolumeChangeIgnoringResponseQueue,
                mAmmService);
        Thread.currentThread().interrupt();
        mIgnoringVolumeChangeRequest.run();
        verify(mDlog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C1);
        verify(mDlog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21CE), anyObject());
        assertFalse(Thread.interrupted());
    }
}
