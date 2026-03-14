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
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.ResponseSynchronousQueue;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.LastAudioInformationNotification;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, LastAudioInformationNotification.class, AmmService.class,
        RequestObject.class})
public class LastAudioRequestTest {

    private IAudioModeServiceIntegerCallback mAudioModeServiceIntegerCallback;

    @Mock
    private DLog mDLog;

    @Mock
    private AmmService mAmmService;

    @Mock
    private CpuComManager mCpuComManager;

    @Mock
    private ResponseSynchronousQueue<LastAudioInformationNotification>
            mLastAudioInformationNotificationQueue;

    private String clientId = "clientId";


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

        LastAudioInformationNotification mLastAudioInformationNotification = mock(
                LastAudioInformationNotification.class);

        when(mLastAudioInformationNotificationQueue.poll(anyInt(), any())).thenReturn(
                mLastAudioInformationNotification);

        LastAudioRequest mLastAudioRequest =
                new LastAudioRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mLastAudioInformationNotificationQueue, mDLog, mAmmService);

        mLastAudioRequest.run();

        verify(mAudioModeServiceIntegerCallback).onSuccess(anyInt());
    }

    @Test
    public void MRL_16211_UT_002_tryInterruptedException() throws InterruptedException {
        LastAudioRequest mLastAudioRequest =
                new LastAudioRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mLastAudioInformationNotificationQueue, mDLog, mAmmService);

        when(mLastAudioInformationNotificationQueue.poll(anyInt(), any())).thenThrow(
                new InterruptedException());
        mLastAudioRequest.run();

        verify(mDLog).w(DLog.LOG_ID_AUDIOMODESERVICE_2038);
        assertTrue(Thread.interrupted());
    }

    @Test
    public void MRL_16211_UT_003_notificationNull()
            throws RemoteException, InterruptedException {
        when(mLastAudioInformationNotificationQueue.poll(anyInt(), any())).thenReturn(null);

        LastAudioRequest mLastAudioRequest =
                new LastAudioRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mLastAudioInformationNotificationQueue, mDLog, mAmmService);

        mLastAudioRequest.run();

        verify(mAudioModeServiceIntegerCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_004_isAudioModeManagerStartedFalse()
            throws RemoteException, InterruptedException {
        LastAudioInformationNotification mLastAudioInformationNotification = mock(
                LastAudioInformationNotification.class);
        when(mAmmService.isAudioModeManagerStarted()).thenReturn(false);

        when(mLastAudioInformationNotificationQueue.poll(anyInt(), any())).thenReturn(
                mLastAudioInformationNotification);

        LastAudioRequest mLastAudioRequest =
                new LastAudioRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mLastAudioInformationNotificationQueue, mDLog, mAmmService);

        mLastAudioRequest.run();

        verify(mAudioModeServiceIntegerCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_005_isAudioModeManagerStartedFalseNotificationNull()
            throws RemoteException, InterruptedException {
        when(mAmmService.isAudioModeManagerStarted()).thenReturn(false);

        when(mLastAudioInformationNotificationQueue.poll(anyInt(), any())).thenReturn(
                null);

        LastAudioRequest mLastAudioRequest =
                new LastAudioRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mLastAudioInformationNotificationQueue, mDLog, mAmmService);

        mLastAudioRequest.run();

        verify(mAudioModeServiceIntegerCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_006_runRemoteException() throws Exception {
        mAudioModeServiceIntegerCallback = PowerMockito.spy(
                new IAudioModeServiceIntegerCallback.Stub() {

                    @Override
                    public void onSuccess(int result) throws RemoteException {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });

        when(mLastAudioInformationNotificationQueue.poll(anyInt(), any())).thenReturn(null);

        LastAudioRequest mLastAudioRequest =
                new LastAudioRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mLastAudioInformationNotificationQueue, mDLog, mAmmService);

        mLastAudioRequest.run();

        verify(mAudioModeServiceIntegerCallback).onFailure(any());
        verify(mDLog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2039), anyObject());
    }

    @Test
    public void MRL_33439_UT_019_ignoredLastAudioRequest() {
        LastAudioRequest mLastAudioRequest =
                new LastAudioRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mLastAudioInformationNotificationQueue, mDLog, mAmmService);
        Thread.currentThread().interrupt();
        mLastAudioRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C4);
        assertFalse(Thread.interrupted());
    }

    @Test
    public void MRL_33439_UT_020_ignoredLastAudioRequest_RemoteException() {
        mAudioModeServiceIntegerCallback = PowerMockito.spy(
                new IAudioModeServiceIntegerCallback.Stub() {

                    @Override
                    public void onSuccess(int result) throws RemoteException {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });
        LastAudioRequest mLastAudioRequest =
                new LastAudioRequest(mAudioModeServiceIntegerCallback,
                        mCpuComManager,
                        mLastAudioInformationNotificationQueue, mDLog, mAmmService);
        Thread.currentThread().interrupt();
        mLastAudioRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C4);
        verify(mDLog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21CF), anyObject());
        assertFalse(Thread.interrupted());
    }
}
