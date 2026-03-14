/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Matchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.notNull;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;
import static org.powermock.api.mockito.PowerMockito.when;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.SystemClock;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioMicService.class, VehiclePowerServiceManager.class, ExtSrvManager.class,
        IAudioMicService.class, Parcel.class, DLog.class})
public class AudioMicServiceTest {
    private final int LOW_PRIORITY_ID =
            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL;
    private final int HIGH_PRIORITY_ID =
            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;
    private final int MID_PRIORITY_ID =
            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION;
    private final int TEST_SOURCE_ID_NOT_ALLOWED =
            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK;
    private final int TEST_CLIENT_ID_1 = this.hashCode();
    private final int TEST_CLIENT_ID_2 = TEST_CLIENT_ID_1 + 1;
    private final int TEST_CLIENT_ID_3 = TEST_CLIENT_ID_2 + 1;
    private IAudioMicService iAudioMicService = null;
    private AudioMicService mAudioMicService = null;
    private IVehiclePowerServiceListener mIVehiclePowerServiceListener;
    @Mock
    private IAudioMicDispatcher IAudioMicDispatcherMock;
    @Mock
    private IAudioMicDispatcher IAudioMicDispatcherMockLowPriority;
    @Mock
    private IAudioMicDispatcher IAudioMicDispatcherMockHighPriority;
    @Mock
    private IAudioMicDispatcher IAudioMicDispatcherMockMidPriority;

    @Mock
    private DLog mLogMock;

    @Mock
    private ExtSrvManager mMockedESM;

    @Mock
    private VehiclePowerServiceManager mVehiclePowerServiceManager;


    @Before
    public void init() {
        // Mock static classes
        mockStatic(ExtSrvManager.class);
        mockStatic(VehiclePowerServiceManager.class);

        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        when(ExtSrvManager.getInstance()).thenReturn(mMockedESM);
        AudioMicService impl = new AudioMicService();
        mAudioMicService = spy(impl);
        iAudioMicService = Whitebox.getInternalState(mAudioMicService, TestConstants.BINDER);
        mIVehiclePowerServiceListener = Whitebox.getInternalState(
                mAudioMicService, TestConstants.VEHICLE_POWER_SERVICE_LISTENER);
        Whitebox.setInternalState(mAudioMicService, TestConstants.M_DLOG, mLogMock);
        Whitebox.setInternalState(impl, TestConstants.M_DLOG, mLogMock);
        AudioManager.setParametersForGet("AUDIO_SIGNAL_PROCESSING_MIC_OPEN=false");
    }

    @After
    public void clearStub(){
        SystemClock.resetElapsedRealtimeStub();
        AudioManager.resetAudioManagerStub();
    }

    @Test
    public void MRL_369_UT_001_test_onBindReturnNull() {
        assertNull(mAudioMicService.onBind(new Intent()));
    }

    @Test
    public void MRL_369_UT_002_test_requestMicMicGRANTED() throws RemoteException {
        //call the regular Mic request
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, LOW_PRIORITY_ID);
    }

    @Test
    public void MRL_369_UT_003_test_requestMicMicNOT_GRANTED() throws RemoteException {
        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, HIGH_PRIORITY_ID);

        //verify the situation, when Mic would not be granted
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_NOT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
    }

    @Test
    public void MRL_369_UT_004_test_requestMicMicNOTIFICATON() throws RemoteException {
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        //check that correct notifications given with correct clientId
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_2, HIGH_PRIORITY_ID);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, HIGH_PRIORITY_ID);
    }

    @Test
    public void MRL_369_UT_005_test_requestMicERROR() throws RemoteException {
        //the Error invoked when we try to use wrong AudioSourceId
        iAudioMicService.requestMic(TEST_SOURCE_ID_NOT_ALLOWED, IAudioMicDispatcherMock,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_ERROR, TEST_CLIENT_ID_1, TEST_SOURCE_ID_NOT_ALLOWED);
    }

    @Test
    public void MRL_369_UT_006_test_requestMicDoNothingWithSameRequester() throws RemoteException {
        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        //verify that with the same caller no reaction while mic in use
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(anyInt(), anyInt(),
                eq(HIGH_PRIORITY_ID));
    }

    @Test
    public void MRL_369_UT_007_test_releaseMicWhenMicInUse() throws RemoteException {
        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        iAudioMicService.releaseMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        reset(IAudioMicDispatcherMock);
        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        //verify that the dispatcher will be called again, so the mic was released
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, HIGH_PRIORITY_ID);
    }

    @Test
    public void HAC_109_UT_001_test_transientReleaseMic_OK() throws RemoteException {
        iAudioMicService.setTransient(LOW_PRIORITY_ID, true);
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_2, HIGH_PRIORITY_ID);

        verify(IAudioMicDispatcherMockHighPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, HIGH_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);
        reset(IAudioMicDispatcherMockHighPriority);

        iAudioMicService.releaseMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockHighPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);
        reset(IAudioMicDispatcherMockHighPriority);

        iAudioMicService.setTransient(LOW_PRIORITY_ID, false);
        iAudioMicService.releaseMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMockLowPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_2);

        iAudioMicService.setTransient(LOW_PRIORITY_ID, true);
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);
        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);
        iAudioMicService.releaseMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMockHighPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_2);
    }

    @Test
    public void HAC_109_UT_002_test_NotTransientReleaseMic() throws RemoteException {
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_2, HIGH_PRIORITY_ID);

        verify(IAudioMicDispatcherMockHighPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, HIGH_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);
        reset(IAudioMicDispatcherMockHighPriority);

        iAudioMicService.releaseMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockHighPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockLowPriority, never()).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
    }

    @Test
    public void HAC_109_UT_003_test_SetTransientAfterRequestMic() throws RemoteException {
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);
        iAudioMicService.setTransient(LOW_PRIORITY_ID, true);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_2, HIGH_PRIORITY_ID);

        verify(IAudioMicDispatcherMockHighPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, HIGH_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);
        reset(IAudioMicDispatcherMockHighPriority);

        iAudioMicService.releaseMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockHighPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.setTransient(LOW_PRIORITY_ID, false);
        iAudioMicService.releaseMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMockLowPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_2);
    }

    @Test
    public void HAC_109_UT_004_test_SetReleaseAfterRequestMic() throws RemoteException {
        iAudioMicService.setTransient(LOW_PRIORITY_ID, true);

        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_2, HIGH_PRIORITY_ID);

        verify(IAudioMicDispatcherMockHighPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, HIGH_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);
        reset(IAudioMicDispatcherMockHighPriority);

        iAudioMicService.setTransient(LOW_PRIORITY_ID, false);
        iAudioMicService.releaseMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMockLowPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_2);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.releaseMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockHighPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockLowPriority, never()).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, HIGH_PRIORITY_ID);
    }

    @Test
    public void HAC_109_UT_005_test_ReleaseMicDuringTransient() throws RemoteException {
        iAudioMicService.setTransient(LOW_PRIORITY_ID, true);

        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.releaseMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMockLowPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_2);
        reset(IAudioMicDispatcherMockLowPriority);
    }

    @Test
    public void HAC_109_UT_006_test_ReleaseMicDuringTransientRequest() throws RemoteException {
        iAudioMicService.setTransient(LOW_PRIORITY_ID, true);
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.requestMic(MID_PRIORITY_ID, IAudioMicDispatcherMockMidPriority,
                TEST_CLIENT_ID_3);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_2, MID_PRIORITY_ID);

        verify(IAudioMicDispatcherMockMidPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_3, MID_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);
        reset(IAudioMicDispatcherMockMidPriority);

        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);

        verify(IAudioMicDispatcherMockMidPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_3, HIGH_PRIORITY_ID);
        verify(IAudioMicDispatcherMockHighPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, HIGH_PRIORITY_ID);
        reset(IAudioMicDispatcherMockHighPriority);
        reset(IAudioMicDispatcherMockMidPriority);

        iAudioMicService.releaseMic(MID_PRIORITY_ID, IAudioMicDispatcherMockMidPriority,
                TEST_CLIENT_ID_3);
        verify(IAudioMicDispatcherMockMidPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_3);
        verify(IAudioMicDispatcherMockLowPriority, never()).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, MID_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);


        iAudioMicService.releaseMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockHighPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.setTransient(LOW_PRIORITY_ID, false);
        iAudioMicService.releaseMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMockLowPriority).dispatchReleaseMic(true,
                TEST_CLIENT_ID_2);
    }

    @Test
    public void HAC_109_UT_007_test_ReleaseMicTrueTransientRemoteException()
            throws RemoteException {
        iAudioMicService.setTransient(LOW_PRIORITY_ID, true);

        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);

        Mockito.doThrow(new RemoteException()).when(
                IAudioMicDispatcherMockLowPriority).dispatchReleaseMic(
                        anyBoolean(), anyInt());
        iAudioMicService.releaseMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);

        verify(mLogMock).w(eq(DLog.LOG_ID_AUDIOMICSERVICE_45), any());
    }

    @Test
    public void HAC_109_UT_008_test_ReleaseMicFalseTransientRemoteException()
            throws RemoteException {

        iAudioMicService.setTransient(LOW_PRIORITY_ID, true);

        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.setTransient(LOW_PRIORITY_ID, false);
        Mockito.doThrow(new RemoteException()).when(
                IAudioMicDispatcherMockLowPriority).dispatchReleaseMic(
                        anyBoolean(), anyInt());
        iAudioMicService.releaseMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);

        verify(mLogMock).w(eq(DLog.LOG_ID_AUDIOMICSERVICE_45), any());
    }

    @Test
    public void HAC_109_UT_009_test_ReleaseMicTransient() throws RemoteException {
        iAudioMicService.setTransient(LOW_PRIORITY_ID, true);
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);

        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_2, HIGH_PRIORITY_ID);
        verify(IAudioMicDispatcherMockHighPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, HIGH_PRIORITY_ID);
        reset(IAudioMicDispatcherMockLowPriority);
        reset(IAudioMicDispatcherMockHighPriority);

        iAudioMicService.releaseMic(LOW_PRIORITY_ID, IAudioMicDispatcherMockLowPriority,
                TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMockLowPriority).dispatchReleaseMic(false,
                TEST_CLIENT_ID_2);
        reset(IAudioMicDispatcherMockLowPriority);

        iAudioMicService.releaseMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMockHighPriority,
                TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockHighPriority).dispatchReleaseMic(
                true, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMockLowPriority).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
    }

    @Test
    public void HAC_109_UT_010_test_NotAllowedTransient() throws RemoteException {
        iAudioMicService.setTransient(1, true);
        verify(mLogMock).w(eq(DLog.LOG_ID_AUDIOMICSERVICE_47));
    }

    @Test
    public void MRL_369_UT_008_test_releaseMicWhenMicNotInUse() throws RemoteException {
        iAudioMicService.releaseMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        //verify that when mic is not in use, no reaction
        verify(IAudioMicDispatcherMock, never()).dispatchAudioMicChange(anyInt(), anyInt(),
                anyInt());
    }

    @Test
    public void MRL_369_UT_009_test_releaseMicTryToReleaseMicFromListenerThatNotUsingMic()
            throws RemoteException {
        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        iAudioMicService.releaseMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        //verify that when mic is not in use, no reaction
        verify(IAudioMicDispatcherMock, never()).dispatchAudioMicChange(
                anyInt(), eq(TEST_CLIENT_ID_2), eq(HIGH_PRIORITY_ID));
    }

    @Test
    public void MRL_369_UT_010_test_requestSameClientRequestLowPriorityId() throws RemoteException {
        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, HIGH_PRIORITY_ID);
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_NOT_GRANTED, TEST_CLIENT_ID_1, LOW_PRIORITY_ID);
    }

    @Test
    public void MRL_2508_UT_001_test_interface() {
        assertNull(IAudioMicDispatcherMock.asBinder());
        assertNull(IAudioMicService.Stub.asInterface(null));

        assertNotNull(IAudioMicService.Stub.asInterface(new Binder()));
    }

    private Intent setupForServiceOnCreate(boolean toReturnMockBundle,
            boolean toReturnNewBinder, boolean toReturnVehiclePowerBinder) {
        Intent mockedIntent = mock(Intent.class);
        if (toReturnMockBundle) {
            Bundle mockedBundle = mock(Bundle.class);
            when(mockedIntent.getExtras()).thenReturn(mockedBundle);
            if (toReturnNewBinder) {
                when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
                if (toReturnVehiclePowerBinder) {
                    when(mMockedESM.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(
                            new Binder());
                }
            }
        }
        return mockedIntent;
    }

    @Test
    public void MRL_2547_001_test_serviceStartAllOk() throws RemoteException {
        Intent mockedIntent = setupForServiceOnCreate(true, true, true);
        mAudioMicService.onCreate();
        verify(mAudioMicService).registerReceiver(notNull(BroadcastReceiver.class), notNull(
                IntentFilter.class), eq(Const.ACCESS_MELCO_SERVICES), isNull(Handler.class));
        assertEquals(Service.START_STICKY,
                mAudioMicService.onStartCommand(mockedIntent, 0, 0));
        verify(mMockedESM).addService(Const.AUDIO_MIC_SERVICE, (IBinder) iAudioMicService);
        verify(mVehiclePowerServiceManager).subscribeFWService(
                eq(mIVehiclePowerServiceListener), anyString());
        mAudioMicService.onDestroy();
        verify(mLogMock).logOnDestroy(AudioMicService.class.getSimpleName());
        verify(mLogMock).terminate();
    }

    @Test
    public void MRL_2547_002_test_serviceOnCreateNullExtService() throws Exception {
        Intent mockedIntent = setupForServiceOnCreate(false, false, false);
        mAudioMicService.onStartCommand(mockedIntent, 0, 0);
        verifyPrivate(mAudioMicService, times(1)).invoke(
                TestConstants.REGISTER_TO_EXTENDED_SERVICE_MANAGER, any());
        verifyPrivate(mAudioMicService, times(1)).invoke(
                TestConstants.CONNECT_TO_VEHICLE_POWER_SERVICE);
        verify(mMockedESM, times(1)).getService(Const.VEHICLE_POWER_SERVICE);
    }

    @Test
    public void MRL_2547_003_test_serviceOnCreateNullExtBinder() throws Exception {
        Intent mockedIntent = setupForServiceOnCreate(true, false, false);
        mAudioMicService.onStartCommand(mockedIntent, 0, 0);
        verifyPrivate(mAudioMicService, times(1)).invoke(
                TestConstants.REGISTER_TO_EXTENDED_SERVICE_MANAGER, any());
        verifyPrivate(mAudioMicService, times(1)).invoke(
                TestConstants.CONNECT_TO_VEHICLE_POWER_SERVICE);
        verify(mMockedESM, times(1)).getService(Const.VEHICLE_POWER_SERVICE);
    }

    @Test
    public void MRL_2547_004_test_serviceNullVehiclePM() throws Exception {
        Intent mockedIntent = setupForServiceOnCreate(true, true, false);
        mAudioMicService.onStartCommand(mockedIntent, 0, 0);
        verifyPrivate(mAudioMicService).invoke(
                TestConstants.REGISTER_TO_EXTENDED_SERVICE_MANAGER, any());
        verifyPrivate(mAudioMicService).invoke(TestConstants.CONNECT_TO_VEHICLE_POWER_SERVICE);
        verify(mVehiclePowerServiceManager, never()).subscribeFWService(
                eq(mIVehiclePowerServiceListener), anyString());
    }

    @Test
    public void MRL_2547_005_test_serviceOnCreateNullIntent() throws Exception {
        mAudioMicService.onStartCommand(null, 0, 0);
        verifyPrivate(mAudioMicService, times(1)).invoke(
                TestConstants.REGISTER_TO_EXTENDED_SERVICE_MANAGER, any());
        verifyPrivate(mAudioMicService, times(1)).invoke(
                TestConstants.CONNECT_TO_VEHICLE_POWER_SERVICE);
        verify(mMockedESM, times(1)).getService(Const.VEHICLE_POWER_SERVICE);
    }

    @Test(expected = Test.None.class /* no exception expected */)
    public void MRL_5645_UT_test_connectToVehiclePowerService() throws Exception {
        Intent mockedIntent = setupForServiceOnCreate(true, true, true);
        doThrow(new RemoteException()).when(
                mVehiclePowerServiceManager).subscribeFWService(anyObject(), anyString());

        mAudioMicService.onStartCommand(mockedIntent, 0, 0);
        verify(mVehiclePowerServiceManager).subscribeFWService(eq(mIVehiclePowerServiceListener),
                anyString());
    }

    @Test
    public void MRL_2547_UT_007_test_releaseMicIdFail() throws Exception {
        Object currentMicInfo = Whitebox.getInternalState(
                mAudioMicService, TestConstants.M_CURRENT_MIC_INFO);

        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMock,
                TEST_CLIENT_ID_1);
        int currentUserIdBefore = Whitebox.invokeMethod(currentMicInfo, TestConstants.GET_USER_ID);
        iAudioMicService.releaseMic(TEST_SOURCE_ID_NOT_ALLOWED, IAudioMicDispatcherMock,
                TEST_CLIENT_ID_1);
        int currentUserIdAfter = Whitebox.invokeMethod(currentMicInfo, TestConstants.GET_USER_ID);
        assertEquals(currentUserIdBefore, currentUserIdAfter);
    }

    @Test
    public void MRL_5645_UT_test_onReceive() {
        Intent mockedIntent = setupForServiceOnCreate(true, true, false);
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioMicService, TestConstants.ESM_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), mockedIntent);
        verify(mMockedESM).addService(Const.AUDIO_MIC_SERVICE, (Binder) iAudioMicService);
    }

    @Test
    public void MRL_5645_UT_02_test_onReceive_null_binder() {
        Whitebox.setInternalState(mAudioMicService, TestConstants.M_DLOG, mLogMock);
        Intent mockedIntent = setupForServiceOnCreate(true, false, false);
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioMicService, TestConstants.ESM_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), mockedIntent);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOMICSERVICE_43);
    }

    @Test
    public void MRL_5645_UT_03_test_onReceive_null_bundle() {
        Whitebox.setInternalState(mAudioMicService, TestConstants.M_DLOG, mLogMock);
        Intent mockedIntent = setupForServiceOnCreate(false, false, false);
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioMicService, TestConstants.ESM_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), mockedIntent);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOMICSERVICE_43);
    }

    @Test
    public void MRL_5645_UT_04_test_onReceive_null_intent() {
        Whitebox.setInternalState(mAudioMicService, TestConstants.M_DLOG, mLogMock);
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioMicService, TestConstants.ESM_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), null);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOMICSERVICE_43);
    }

    @Test
    public void MRL_5645_UT_01_test_requestMicErrorRemoteException() throws RemoteException {
        doThrow(new RemoteException()).
                when(IAudioMicDispatcherMock).dispatchAudioMicChange(anyInt(), anyInt(), anyInt());
        iAudioMicService.requestMic(
                TestConstants.ILLEGAL_VALUE_1, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_ERROR, TEST_CLIENT_ID_1, TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_5645_UT_02_test_requestMicRemoteException() throws RemoteException {
        doThrow(new RemoteException()).
                when(IAudioMicDispatcherMock).dispatchAudioMicChange(anyInt(), anyInt(), anyInt());
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, LOW_PRIORITY_ID);
    }

    @Test
    public void MRL_5645_UT_01_test_onAppStart() throws RemoteException {
        mIVehiclePowerServiceListener.onAppStart();
        verify(VehiclePowerServiceManager.getInstance()).startComplete(anyString());
    }

    @Test(expected = Test.None.class /* no exception expected */)
    public void MRL_5645_UT_02_test_onAppStartException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager).startComplete(anyString());
        mIVehiclePowerServiceListener.onAppStart();
        verify(VehiclePowerServiceManager.getInstance()).startComplete(anyString());
    }

    @Test
    public void MRL_5645_UT_03_test_onAppRestart() throws RemoteException {
        mIVehiclePowerServiceListener.onAppRestart();
        verify(VehiclePowerServiceManager.getInstance(), never()).startComplete(anyString());
        verify(VehiclePowerServiceManager.getInstance(), never()).stopCompleteEfw(anyString());
    }

    @Test
    public void MRL_5645_UT_04_test_onAppStop() throws RemoteException {
        mIVehiclePowerServiceListener.onAppStop();
        verify(VehiclePowerServiceManager.getInstance()).stopCompleteEfw(anyString());
    }

    @Test(expected = Test.None.class /* no exception expected */)
    public void MRL_5645_UT_05_test_onAppStopException() throws RemoteException {
        doThrow(new RemoteException()).when(mVehiclePowerServiceManager).stopCompleteEfw(anyString());
        mIVehiclePowerServiceListener.onAppStop();
        verify(VehiclePowerServiceManager.getInstance()).stopCompleteEfw(anyString());
    }

    @Test(expected = Test.None.class /* no exception expected */)
    public void MRL_5645_UT_06_test_onAppResume() throws RemoteException {
        mIVehiclePowerServiceListener.onAppResume();
        verify(VehiclePowerServiceManager.getInstance(), never()).startComplete(anyString());
        verify(VehiclePowerServiceManager.getInstance(), never()).stopCompleteEfw(anyString());
    }

    @Test
    public void MRL_5645_UT_07_requestMicReleaseNotificationRemoteException()
            throws RemoteException {
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, LOW_PRIORITY_ID);

        Mockito.doThrow(new RemoteException()).when(IAudioMicDispatcherMock).dispatchAudioMicChange(
                anyInt(), anyInt(), anyInt());
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
    }

    @Test
    public void MRL_5645_UT_08_requestMicNotGrantedRemoteException() throws RemoteException {
        iAudioMicService.requestMic(HIGH_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1, HIGH_PRIORITY_ID);

        Mockito.doThrow(new RemoteException()).when(IAudioMicDispatcherMock).dispatchAudioMicChange(
                anyInt(), anyInt(), anyInt());
        iAudioMicService.requestMic(LOW_PRIORITY_ID, IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_NOT_GRANTED, TEST_CLIENT_ID_2, LOW_PRIORITY_ID);
    }

    @Test
    public void MRL_27558_UT_08_requestMicRcall() throws RemoteException {
        iAudioMicService.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL);
    }

    /*Tests for isMicRequestGranted:
      If a VR session (non-phone, phone or NAV) is active and a
      HFP, E-Call/R-Call initiates then the VR session shall be canceled.*/
    @Test
    public void MRL_36154_UT_01_requestMicFromVRtoHFP() throws RemoteException {
        iAudioMicService.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR);

        iAudioMicService.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);

    }

    // Grant/Cancel
    @Test
    public void MRL_36154_UT_02_requestMicFromHFPtoVR() throws RemoteException {
        iAudioMicService.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL);

        iAudioMicService.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR);

    }

    // Grant/Cancel
    @Test
    public void MRL_36154_UT_03_requestMicFromVRtoVR() throws RemoteException {
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION);

        iAudioMicService.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR);
    }

    // Grant/Cancel
    @Test
    public void MRL_36154_UT_04_requestMicFromHFPtoHFP() throws RemoteException {
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL);

        iAudioMicService.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME);
    }

    @Test
    public void MRL_46009_UT_01_releaseHfpMic() throws RemoteException {
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
        assertEquals(AudioManager.sParameters, "hfp_start=true");
        iAudioMicService.releaseMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        assertEquals(AudioManager.sParameters, "hfp_start=false");
    }

    @Test
    public void MRL_54719_UT_01_startHfpMic_waitMic() throws RemoteException {
        SystemClock.resetElapsedRealtimeStub();
        AudioManager.resetAudioManagerStub();
        SystemClock.setTimer(800);
        AudioManager.setParametersForGet("AUDIO_SIGNAL_PROCESSING_MIC_OPEN=false");

        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE);
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_2);

        assertEquals(AudioManager.sParameters, "hfp_start=true");
        assertTrue(AudioManager.sIsGetParametersInvoked);
        SystemClock.resetElapsedRealtimeStub();
        AudioManager.resetAudioManagerStub();
    }

    @Test
    public void MRL_54719_UT_02_startHfpMic_waitMicTimeout() throws RemoteException {
        SystemClock.resetElapsedRealtimeStub();
        AudioManager.resetAudioManagerStub();
        SystemClock.setTimer(800);
        AudioManager.setParametersForGet("AUDIO_SIGNAL_PROCESSING_MIC_OPEN=true",
                "AUDIO_SIGNAL_PROCESSING_MIC_OPEN=false");
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE);

        AudioManager.resetAudioManagerStub();
        AudioManager.setParametersForGet("AUDIO_SIGNAL_PROCESSING_MIC_OPEN=true");
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_2);

        assertEquals(AudioManager.sParameters, "hfp_start=true");
        assertTrue(AudioManager.sIsGetParametersInvoked);
        SystemClock.resetElapsedRealtimeStub();
        AudioManager.resetAudioManagerStub();
    }

    @Test
    public void MRL_54719_UT_03_startHfpMic_waitMic_Interrupt()
            throws RemoteException, InterruptedException {
        SystemClock.resetElapsedRealtimeStub();
        AudioManager.resetAudioManagerStub();
        SystemClock.setTimer(0);
        AudioManager.setParametersForGet("AUDIO_SIGNAL_PROCESSING_MIC_OPEN=true");
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE);
        Thread requestThread = new Thread (()->{
            try {
                iAudioMicService.requestMic(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                        IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        });
        requestThread.start();
        requestThread.interrupt();
        Thread.sleep(100);
        assertEquals( "hfp_start=true",AudioManager.sParameters);
        assertTrue(AudioManager.sIsGetParametersInvoked);
        SystemClock.resetElapsedRealtimeStub();
        AudioManager.resetAudioManagerStub();
    }
    @Test
    public void MRL_54719_UT_04_startHfpMic_AudioManagerNull() throws RemoteException {
        SystemClock.resetElapsedRealtimeStub();
        AudioManager.resetAudioManagerStub();
        SystemClock.setTimer(900);
        AudioManager.setParametersForGet("AUDIO_SIGNAL_PROCESSING_MIC_OPEN=true",
                "AUDIO_SIGNAL_PROCESSING_MIC_OPEN=false");
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);

        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);

        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        assertEquals( "hfp_start=true",AudioManager.sParameters);
        SystemClock.resetElapsedRealtimeStub();
        AudioManager.resetAudioManagerStub();

    }

    @Test
    public void MRL_54719_UT_05_checkLock()
            throws RemoteException, InterruptedException {
        SystemClock.resetElapsedRealtimeStub();
        AudioManager.resetAudioManagerStub();
        SystemClock.setTimer(0);
        AudioManager.setParametersForGet("AUDIO_SIGNAL_PROCESSING_MIC_OPEN=true",
                "AUDIO_SIGNAL_PROCESSING_MIC_OPEN=false");

        Thread requestThreadAA = new Thread (()->{
            try {
                iAudioMicService.requestMic(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                        IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        });

        Thread requestThreadHfp = new Thread (()->{
            try {
                iAudioMicService.requestMic(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                        IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        });

        Thread releaseThreadHfp = new Thread (()->{
            try {
                iAudioMicService.releaseMic(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                        IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        });

        Thread requestThreadAA2 = new Thread (()->{
            try {
                iAudioMicService.requestMic(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                        IAudioMicDispatcherMock, TEST_CLIENT_ID_3);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        });

        requestThreadAA.start();
        Thread.sleep(5);
        requestThreadHfp.start();
        releaseThreadHfp.start();
        requestThreadAA2.start();

        requestThreadAA.join();
        requestThreadHfp.join();
        releaseThreadHfp.join();
        requestThreadAA2.join();

        assertEquals( "hfp_start=false",AudioManager.sParameters);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_3,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE);

        SystemClock.resetElapsedRealtimeStub();
        AudioManager.resetAudioManagerStub();
    }

    @Test
    public void MRL_63864_UT_001_test_setHfpStart() throws Exception {
        //mAudioManager == null branch
        AudioManager.resetAudioManagerStub();
        boolean status = true;
        Whitebox.setInternalState(mAudioMicService, "mAudioManager",
                (Object) null);
        Whitebox.invokeMethod(mAudioMicService, "setHfpStart", status);
        assertEquals(AudioManager.sParameters, "hfp_start=" + status);
    }

    @Test
    public void CACAQ_23638_UT_01_requestMicFromAlexaVRtoCP() throws RemoteException {
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY);

        iAudioMicService.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_NOT_GRANTED, TEST_CLIENT_ID_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
    }

    @Test
    public void CACAQ_23638_UT_02_requestMicFromNotAlexaVRtoCP() throws RemoteException {
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY);

        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE);
    }

    @Test
    public void CACAQ_23638_UT_03_requestMicFromTomTomVRtoCP() throws RemoteException {
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY);

        iAudioMicService.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_NOT_GRANTED, TEST_CLIENT_ID_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR);
    }

    @Test
    public void CACAQ_23638_UT_03_requestMicFromTomTomVRtoHFT() throws RemoteException {
        iAudioMicService.requestMic(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_1);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);

        iAudioMicService.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR,
                IAudioMicDispatcherMock, TEST_CLIENT_ID_2);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_RELEASE_NOTIFICATION, TEST_CLIENT_ID_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR);
        verify(IAudioMicDispatcherMock).dispatchAudioMicChange(
                AudioMicManager.EVENT_GRANTED, TEST_CLIENT_ID_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR);
    }

    @Test
    public void CACAQ_23843_UT_01_isMicRequestGranted() throws Exception {
        int currentAudioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL;
        int newAudioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        Assert.assertFalse(
                Whitebox.invokeMethod(mAudioMicService, TestConstants.MIC_REQUEST_GRANTED,
                        newAudioSourceId, currentAudioSourceId));
    }

    @Test
    public void CACAQ_23843_UT_02_isMicRequestGranted() throws Exception {
        int currentAudioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        int newAudioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        Assert.assertTrue(
                Whitebox.invokeMethod(mAudioMicService, TestConstants.MIC_REQUEST_GRANTED,
                        newAudioSourceId, currentAudioSourceId));
    }

    @Test
    public void CACAQ_23968_UT_01_isMicRequestGranted() throws Exception {
        int currentAudioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR;
        int newAudioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        Assert.assertFalse(
                Whitebox.invokeMethod(mAudioMicService, TestConstants.MIC_REQUEST_GRANTED,
                        newAudioSourceId, currentAudioSourceId));
    }

    @Test
    public void CACAQ_23968_UT_02_isMicRequestGranted() throws Exception {
        int currentAudioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;
        int newAudioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        Assert.assertFalse(
                Whitebox.invokeMethod(mAudioMicService, TestConstants.MIC_REQUEST_GRANTED,
                        newAudioSourceId, currentAudioSourceId));
    }
}
