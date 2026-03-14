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
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateGettingResponse;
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
@PrepareForTest({DLog.class, MuteStateGettingResponse.class, AmmService.class})
public class MuteStateRequestTest {

    private IAudioModeServiceIntegerCallback mAudioModeServiceIntegerCallback;

    @Mock
    private DLog mDLog;

    @Mock
    private AmmService mAmmService;

    @Mock
    private CpuComManager mCpuComManager;

    @Mock
    private SynchronousQueue<MuteStateGettingResponse>
            mMuteStateGettingResponseQueue;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        mAudioModeServiceIntegerCallback = PowerMockito.spy(
                new IAudioModeServiceIntegerCallback.Stub() {

                    @Override
                    public void onSuccess(int result) {

                    }

                    @Override
                    public void onFailure(String msg) {

                    }
                });
        when(mAmmService.isAudioModeManagerStarted()).thenReturn(true);
    }

    @Test
    public void MRL_16211_UT_001_runOk() throws Exception {

        MuteStateGettingResponse mMuteStateGettingResponse = mock(
                MuteStateGettingResponse.class);

        when(mMuteStateGettingResponseQueue.poll(anyInt(), any())).thenReturn(
                mMuteStateGettingResponse);

        MuteStateRequest mMuteStateRequest =
                new MuteStateRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mMuteStateGettingResponseQueue, mDLog, mAmmService);

        mMuteStateRequest.run();

        verify(mAudioModeServiceIntegerCallback).onSuccess(anyInt());
    }

    @Test
    public void MRL_16211_UT_002_tryInterruptedException() throws InterruptedException {
        MuteStateRequest mMuteStateRequest =
                new MuteStateRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mMuteStateGettingResponseQueue, mDLog, mAmmService);

        when(mMuteStateGettingResponseQueue.poll(anyInt(), any())).thenThrow(
                new InterruptedException());
        mMuteStateRequest.run();

        verify(mDLog).w(DLog.LOG_ID_AUDIOMODESERVICE_2084);
        assertTrue(Thread.interrupted());
    }

    @Test
    public void MRL_16211_UT_003_notificationNull()
            throws RemoteException, InterruptedException {
        when(mMuteStateGettingResponseQueue.poll(anyInt(), any())).thenReturn(null);

        MuteStateRequest mMuteStateRequest =
                new MuteStateRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mMuteStateGettingResponseQueue, mDLog, mAmmService);

        mMuteStateRequest.run();

        verify(mAudioModeServiceIntegerCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_004_isAudioModeManagerStartedFalse()
            throws RemoteException, InterruptedException {
        MuteStateGettingResponse mMuteStateGettingResponse = mock(
                MuteStateGettingResponse.class);
        when(mAmmService.isAudioModeManagerStarted()).thenReturn(false);

        when(mMuteStateGettingResponseQueue.poll(anyInt(), any())).thenReturn(
                mMuteStateGettingResponse);

        MuteStateRequest mMuteStateRequest =
                new MuteStateRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mMuteStateGettingResponseQueue, mDLog, mAmmService);

        mMuteStateRequest.run();

        verify(mAudioModeServiceIntegerCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_005_isAudioModeManagerStartedFalseNotificationNull()
            throws RemoteException, InterruptedException {
        when(mAmmService.isAudioModeManagerStarted()).thenReturn(false);

        when(mMuteStateGettingResponseQueue.poll(anyInt(), any())).thenReturn(
                null);

        MuteStateRequest mMuteStateRequest =
                new MuteStateRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mMuteStateGettingResponseQueue, mDLog, mAmmService);

        mMuteStateRequest.run();

        verify(mAudioModeServiceIntegerCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_006_runRemoteException() throws Exception {
        mAudioModeServiceIntegerCallback = PowerMockito.spy(
                new IAudioModeServiceIntegerCallback.Stub() {

                    @Override
                    public void onSuccess(int result) {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });

        when(mMuteStateGettingResponseQueue.poll(anyInt(), any())).thenReturn(null);

        MuteStateRequest mMuteStateRequest =
                new MuteStateRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mMuteStateGettingResponseQueue, mDLog, mAmmService);

        mMuteStateRequest.run();

        verify(mAudioModeServiceIntegerCallback).onFailure(any());

        verify(mDLog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2085), anyObject());
    }

    @Test
    public void MRL_33439_UT_021_ignoredMuteStateRequest() {
        MuteStateRequest mMuteStateRequest =
                new MuteStateRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mMuteStateGettingResponseQueue, mDLog, mAmmService);
        Thread.currentThread().interrupt();
        mMuteStateRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C5);
        assertFalse(Thread.interrupted());
    }

    @Test
    public void MRL_33439_UT_022_ignoredMuteStateRequest_RemoteException() {
        mAudioModeServiceIntegerCallback = PowerMockito.spy(
                new IAudioModeServiceIntegerCallback.Stub() {

                    @Override
                    public void onSuccess(int result) {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });
        MuteStateRequest mMuteStateRequest =
                new MuteStateRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mMuteStateGettingResponseQueue, mDLog, mAmmService);
        Thread.currentThread().interrupt();
        mMuteStateRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C5);
        verify(mDLog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21D0), anyObject());
        assertFalse(Thread.interrupted());
    }
}
