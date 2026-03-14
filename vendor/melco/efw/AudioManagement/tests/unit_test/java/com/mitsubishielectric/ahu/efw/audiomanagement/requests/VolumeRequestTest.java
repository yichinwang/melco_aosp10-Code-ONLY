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

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceVolumeInfoCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeGettingResponse;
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
@PrepareForTest({DLog.class, VolumeGettingResponse.class, AmmService.class,
        RequestObject.class})
public class VolumeRequestTest {

    private IAudioModeServiceVolumeInfoCallback mAudioModeServiceVolumeInfoCallback;

    @Mock
    private DLog mDLog;

    @Mock
    private AmmService mAmmService;

    @Mock
    private CpuComManager mCpuComManager;

    @Mock
    private SynchronousQueue<VolumeGettingResponse> mVolumeGettingResponseQueue;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);

        mAudioModeServiceVolumeInfoCallback = PowerMockito.spy(
                new IAudioModeServiceVolumeInfoCallback.Stub() {

                    @Override
                    public void onSuccess(AudioModeManager.VolumeInfo volumeInfo) {

                    }

                    @Override
                    public void onFailure(String msg) {

                    }
                });
        when(mAmmService.isAudioModeManagerStarted()).thenReturn(true);
    }

    @Test
    public void MRL_16211_UT_001_runOk() throws Exception {
        VolumeGettingResponse mVolumeGettingResponse = mock(
                VolumeGettingResponse.class);

        when(mVolumeGettingResponseQueue.poll(anyInt(), any())).thenReturn(
                mVolumeGettingResponse);

        VolumeRequest mVolumeRequest =
                new VolumeRequest(mAudioModeServiceVolumeInfoCallback, mCpuComManager,
                        mVolumeGettingResponseQueue, mDLog, mAmmService);

        mVolumeRequest.run();
        verify(mAudioModeServiceVolumeInfoCallback).onSuccess(any());
    }

    @Test
    public void MRL_16211_UT_002_tryInterruptedException() throws InterruptedException {
        when(mVolumeGettingResponseQueue.poll(anyInt(), any())).thenThrow(
                new InterruptedException());

        VolumeRequest mVolumeRequest =
                new VolumeRequest(mAudioModeServiceVolumeInfoCallback, mCpuComManager,
                        mVolumeGettingResponseQueue, mDLog, mAmmService);

        mVolumeRequest.run();

        verify(mDLog).w(DLog.LOG_ID_AUDIOMODESERVICE_2042);
        assertTrue(Thread.interrupted());
    }

    @Test
    public void MRL_16211_UT_003_runRequestObjectNull() throws Exception {

        when(mVolumeGettingResponseQueue.poll(anyInt(), any())).thenReturn(
                null);

        VolumeRequest mVolumeRequest =
                new VolumeRequest(mAudioModeServiceVolumeInfoCallback, mCpuComManager,
                        mVolumeGettingResponseQueue, mDLog, mAmmService);

        mVolumeRequest.run();

        verify(mAudioModeServiceVolumeInfoCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_004_runIsAudioModeManagerStartedFalse() throws Exception {

        when(mAmmService.isAudioModeManagerStarted()).thenReturn(false);

        VolumeRequest mVolumeRequest =
                new VolumeRequest(mAudioModeServiceVolumeInfoCallback, mCpuComManager,
                        mVolumeGettingResponseQueue, mDLog, mAmmService);

        mVolumeRequest.run();

        verify(mAudioModeServiceVolumeInfoCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_005_runIsAudioModeManagerStartedFalseResponseNull() throws Exception {

        when(mAmmService.isAudioModeManagerStarted()).thenReturn(false);

        when(mVolumeGettingResponseQueue.poll(anyInt(), any())).thenReturn(
                null);

        VolumeRequest mVolumeRequest =
                new VolumeRequest(mAudioModeServiceVolumeInfoCallback, mCpuComManager,
                        mVolumeGettingResponseQueue, mDLog, mAmmService);

        mVolumeRequest.run();

        verify(mAudioModeServiceVolumeInfoCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_006_runRemoteException() throws Exception {
        mAudioModeServiceVolumeInfoCallback = PowerMockito.spy(
                new IAudioModeServiceVolumeInfoCallback.Stub() {
                    @Override
                    public void onSuccess(AudioModeManager.VolumeInfo volumeInfo)
                            throws RemoteException {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });

        when(mVolumeGettingResponseQueue.poll(anyInt(), any())).thenReturn(
                null);

        VolumeRequest mVolumeRequest =
                new VolumeRequest(mAudioModeServiceVolumeInfoCallback, mCpuComManager,
                        mVolumeGettingResponseQueue, mDLog, mAmmService);

        mVolumeRequest.run();

        verify(mDLog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2043), anyObject());
    }

    @Test
    public void MRL_33439_UT_026_ignoredTAVolumeRequest() {
        VolumeRequest mVolumeRequest =
                new VolumeRequest(mAudioModeServiceVolumeInfoCallback, mCpuComManager,
                        mVolumeGettingResponseQueue, mDLog, mAmmService);

        Thread.currentThread().interrupt();
        mVolumeRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C9);
        assertFalse(Thread.interrupted());
    }

    @Test
    public void MRL_33439_UT_027_ignoredTAVolumeRequest_RemoteException() {
        mAudioModeServiceVolumeInfoCallback = PowerMockito.spy(
                new IAudioModeServiceVolumeInfoCallback.Stub() {
                    @Override
                    public void onSuccess(AudioModeManager.VolumeInfo volumeInfo)
                            throws RemoteException {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });
        VolumeRequest mVolumeRequest =
                new VolumeRequest(mAudioModeServiceVolumeInfoCallback, mCpuComManager,
                        mVolumeGettingResponseQueue, mDLog, mAmmService);

        Thread.currentThread().interrupt();
        mVolumeRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C9);
        verify(mDLog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21D1), anyObject());
        assertFalse(Thread.interrupted());
    }
}
