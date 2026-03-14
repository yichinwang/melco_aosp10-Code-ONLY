/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import static com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService.EXTRA_BEEP_TYPE;
import static com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService.VCPU_TIMEOUT_SECONDS;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyLong;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.eq;
import static org.mockito.Matchers.isNull;
import static org.mockito.Matchers.notNull;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.isA;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioFocusInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.audiopolicy.AudioPolicy;
import android.os.Binder;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.SparseArray;

import com.mitsubishielectric.ahu.efw.audiomanagement.internal.PausableThreadPoolExecutor;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.ResponseSynchronousQueue;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.GenericRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractVolumeGroupCommand;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AmpSurroundAvailableNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeManagerControlNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeManagerControlResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeStateNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingControlRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.CanMuteChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.ConfirmationTonesPlayRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.ConfirmationTonesPlayResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EntertainmentAndInformationAlertsPlayResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EqParameterResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InfoControl;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InformationInterruptResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.LastAudioInformationNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteControlRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateGettingResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.RingtoneMuteStateChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SignalSourceChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SignalSourceStateGettingResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SourceChangeStartNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeIgnoringRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeIgnoringResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeGettingResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VrBlowerSettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VrBlowerSettingResponse;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.BDDMockito;
import org.mockito.Matchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.IOException;
import java.rmi.Remote;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;


@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioModeService.class, CpuComManager.class, ExtSrvManager.class,
        AudioModeConnector.class, VehiclePowerServiceManager.class, DLog.class, ReentrantLock.class,
        IAudioModeServiceEntertainmentCallback.class, IAudioModeServiceInformationCallback.class,
        IAudioModeServiceTACallback.class, AudioModeManagerControlResponse.class,
        AudioStateMachine.class, TextUtils.class, AudioModeStateNotification.class,
        EntertainmentAndInformationAlertsPlayResponse.class, SourceChangeSequenceProcessor.class,
        PausableThreadPoolExecutor.class, ConfirmationTonesPlayResponse.class, EQToolConnector.class,
        SystemProperties.class, Environment.class, VehicleConfigManager.class})
public class AudioModeServiceTest {

    @Rule
    public Timeout globalTimeout = Timeout.seconds(100);

    @Mock
    private CpuComManager mCpuComManager = null;

    @Mock
    private VehiclePowerServiceManager mVehiclePowerServiceManager = null;

    @Mock
    private IAudioModeService.Stub mAudioModeService = null;

    @Mock
    private ExtSrvManager mMockedESM;

    @Mock
    private AudioModeConnector mAudioModeConnector = null;

    @Mock
    private DLog mLogMock;

    @Mock
    private PausableThreadPoolExecutor mSingleThreadPoolExecutor;

    @Mock
    private PausableThreadPoolExecutor mThreadPoolExecutor;

    private AudioModeService service = null;

    private ICpuComServiceListener.Stub mICpuComServiceListener = null;
    private ICpuComServiceListener.Stub mSCPLAudioModeConnector = null;
    private ICpuComServiceListener.Stub mICCSLAudioModeConnector = null;
    private IVehiclePowerServiceListener.Stub mIVehiclePowerServiceListener = null;

    @Before
    public void before() throws RemoteException, IllegalAccessException {

        mCpuComManager = mock(CpuComManager.class);
        mVehiclePowerServiceManager = mock(VehiclePowerServiceManager.class);
        mockStatic(CpuComManager.class);
        mockStatic(VehiclePowerServiceManager.class);

        doAnswer((InvocationOnMock invocation) -> {
            mICpuComServiceListener = (ICpuComServiceListener.Stub) invocation.getArguments()[1];
            return null;
        }).when(mCpuComManager).subscribeListCB(anyObject(), notNull(ICpuComServiceListener.class));

        doAnswer((InvocationOnMock invocation) -> {
            mICCSLAudioModeConnector = (ICpuComServiceListener.Stub) invocation.getArguments()[1];
            return null;
        }).when(mCpuComManager).subscribeCB(isA(InformationInterruptResponse.class),
                notNull(ICpuComServiceListener.class));

        doAnswer((InvocationOnMock invocation) -> {
            mSCPLAudioModeConnector = (ICpuComServiceListener.Stub) invocation.getArguments()[1];
            return null;
        }).when(mCpuComManager).subscribeCB(isA(SourceChangeStartNotification.class),
                notNull(ICpuComServiceListener.class));

        doAnswer((InvocationOnMock invocation) -> {
            mIVehiclePowerServiceListener =
                    (IVehiclePowerServiceListener.Stub) invocation.getArguments()[0];
            return null;
        }).when(mVehiclePowerServiceManager).subscribeFWService(
                notNull(IVehiclePowerServiceListener.class), anyString());

        when(CpuComManager.getInstance()).thenReturn(mCpuComManager);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);

        service = new AudioModeService();

        mAudioModeConnector = spy(new AudioModeConnector());
        mAudioModeConnector.startConnector();
        service.onCreate();
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_CONNECTOR, mAudioModeConnector);

        Whitebox.setInternalState(service, TestConstants.CPU_COM_MANAGER, mCpuComManager);

        try {
            Whitebox.invokeMethod(service, TestConstants.SUBSCRIBE_TO_VCPU_RESPONSES);
        } catch (Exception e) {
            throw new RemoteException();
        }
        service.onCreate();
        mAudioModeService = spy((IAudioModeService.Stub) Whitebox
                .getField(AudioModeService.class, TestConstants.BINDER).get(service));

        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);
        Whitebox.setInternalState(service, TestConstants.THREADPOOLEXECUTOR,
                mThreadPoolExecutor);
        Whitebox.setInternalState(service, TestConstants.SINGETHREADPOOLEXECUTOR,
                mSingleThreadPoolExecutor);
    }

    @After
    public void after() {
        Whitebox.setInternalState(AudioStateMachine.class, "sAudioMachine", isNull());
    }

    private ResponseSynchronousQueue<AbstractCommand> mockQueueWithResponse(String queueName,
            AbstractCommand response) {
        ResponseSynchronousQueue<AbstractCommand> queueMock = mock(ResponseSynchronousQueue.class);
        try {
            when(queueMock.poll(anyInt(), any(TimeUnit.class))).thenReturn(response);
        } catch (InterruptedException e) {
            fail(e.getMessage());
        }
        Whitebox.setInternalState(service, queueName, queueMock);
        return queueMock;
    }

    public void switchGen5Features(Object obj, boolean isActive) {
        Whitebox.setInternalState(obj, TestConstants.IS_GEN5_FEATURES_ACTIVE, isActive);
    }

    @Test
    public void MRL_16211_isAudioModeManagerStarted() {
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        assertTrue(service.isAudioModeManagerStarted());
        assertFalse(service.isAudioModeManagerStopped());
    }

    @Test
    public void MRL_16211_isAudioModeManagerStopped() {
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        assertFalse(service.isAudioModeManagerStarted());
        assertTrue(service.isAudioModeManagerStopped());
    }

    @Test
    public void MRL_16211_setAudioModeManagerState() {
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        verify(mSingleThreadPoolExecutor, times(1)).pause();
        verify(mSingleThreadPoolExecutor, times(1)).clear();
        verify(mThreadPoolExecutor, times(1)).pause();
        verify(mThreadPoolExecutor, times(1)).clear();

        service.setAudioModeManagerState(AudioModeService.AMM_STARTING);
        verify(mSingleThreadPoolExecutor, times(2)).pause();
        verify(mSingleThreadPoolExecutor, times(2)).clear();
        verify(mThreadPoolExecutor, times(2)).pause();
        verify(mThreadPoolExecutor, times(2)).clear();

        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        verify(mSingleThreadPoolExecutor, times(1)).resume();
        verify(mThreadPoolExecutor, times(1)).resume();
    }

    @Test
    public void MRL_16211_setAudioModeManagerState_default() {
        // default case - unexpected state value
        service.setAudioModeManagerState(-1);

        verify(mSingleThreadPoolExecutor, times(1)).pause();
        verify(mSingleThreadPoolExecutor, times(1)).clear();
        verify(mSingleThreadPoolExecutor, times(0)).resume();
        verify(mThreadPoolExecutor, times(1)).pause();
        verify(mThreadPoolExecutor, times(1)).clear();
        verify(mThreadPoolExecutor, times(0)).resume();
    }

    @Test
    public void MRL_16211_getAudioSettings() {
        AudioModeManager.AudioSettings settings = new AudioModeManager.AudioSettings();
        settings.balancePresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
        Whitebox.setInternalState(service, "mAudioSettings", settings);

        assertEquals(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED,
                service.getAudioSettings().balancePresent);
    }

    /**
     * Inner class for emulation response from V-cpu.
     * This class need for tests of methods, which don't wait (invoke poll())
     * executing of all threads.
     *
     * How to:
     * Create new instance with argument - number of sendCommandToListener or receiveRequest calls
     * invoke sendCommandToListener or receiveRequest inside doAnswer()
     * invoke waitingEnd after method which calls sendCmd(...)
     */
    private class VcpuResponseEmulation {
        private ExecutorService executor;
        private AtomicInteger numberOfRequests;
        private int timeToWait = 15;

        /**
         * Number of Responses need for correctly shutdown
         * When all response receive to executor shutdown will be invoke
         *
         * @param numberOfRequests number of sendCmd calls
         */
        VcpuResponseEmulation(int numberOfRequests) {
            this.numberOfRequests = new AtomicInteger(numberOfRequests);
            executor = Executors.newSingleThreadExecutor();
        }

        /**
         * Emulation response from V-CPU
         *
         * @param command  Command from V-cpu to M-CPU (response or notification)
         * @param listener Listener which subscribe to V-CPU (3 type
         *                 of listener for different commands: AudioModeService,
         *                 SourceChangeSequenceProcessor and InformationSequenceProcessor listeners)
         */
        void sendCommandToListener(CpuCommand command,
                ICpuComServiceListener.Stub listener) {
            executor.submit(() -> {
                try {
                    Thread.sleep(TestConstants.TIME_TO_SLEEP);
                    listener.onReceiveCmd(command);
                } catch (Exception e) {
                    e.printStackTrace();
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
            });
            if (numberOfRequests.compareAndSet(0, numberOfRequests.decrementAndGet())) {
                executor.shutdown();
            }
        }

        /**
         * Set shutdown waiting time
         *
         * @param time time in seconds
         */
        void setTimeToWait(int time) {
            timeToWait = time;
        }

        /**
         * For processing requests which need no response.
         * That need for pause before test ending (pause in order to wait until all threads
         * are finished)
         */
        void receiveRequest() {
            if (numberOfRequests.compareAndSet(0, numberOfRequests.decrementAndGet())) {
                executor.shutdown();
            }
        }

        /**
         * This is blocking method, waiting for shutdown, which will be called by the executor
         * after the execution of "numberOfResponses" tasks.
         * If numberOfResponse is greater than sendCmd calls - AssertionError is thrown
         */
        void waitingEnd() {
            try {
                if (!executor.awaitTermination(timeToWait, TimeUnit.SECONDS)) {
                    fail("Timeout waiting for Termination. Please check numberOfRequests");
                }

            } catch (InterruptedException e) {
                e.printStackTrace();
                Thread.currentThread().interrupt();
            } finally {
                executor.shutdownNow();
            }
        }

    }

    @Test
    public void MRL_551_UT_001_test_requestChangeEntertainmentMute() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        mAudioModeService.requestChangeEntertainmentMute(AudioModeManager.MUTE_OFF);
        verify(mLogMock, times(1)).i(Matchers.anyInt());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestChangeEntertainmentMute(AudioModeManager.MUTE_OFF);
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_551_UT_002_test_requestMuteState() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        mAudioModeService.requestMuteState(callback);
        verify(callback, times(1)).onFailure(Matchers.anyString());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestMuteState(callback);
        verify(mThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_386_UT_001_test_requestChangeVolume() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        mAudioModeService.requestChangeVolume(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, 0x01);
        verify(mLogMock, times(1)).i(Matchers.anyInt());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestChangeVolume(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, 0x01);
        verify(mThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_386_UT_002_test_requestVolume() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        IAudioModeServiceVolumeInfoCallback callback = mock(
                IAudioModeServiceVolumeInfoCallback.class);
        mAudioModeService.requestVolume(callback);
        verify(callback, times(1)).onFailure(Matchers.anyString());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestVolume(callback);
        verify(mThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_385_UT_001_test_patternOne() throws RemoteException {
        final int NUMBER_OF_INVOCATIONS = 1;
        AudioModeService testService = spy(new AudioModeService());
        testService.onCreate();
        MockedObjectsRoutingSettings mockedObjects;
        try {
            mockedObjects = new MockedObjectsRoutingSettings(testService);

            // Mock getting AudioManager method
            when(testService.getSystemService(Context.AUDIO_SERVICE))
                    .thenReturn(mockedObjects.mAudioManagerMocked);
            when(testService, TestConstants.GET_PATTERN).thenReturn(1);


            // Test pattern 1
            Whitebox.invokeMethod(testService, TestConstants.SETUP_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }
        verify(mockedObjects.mAudioManagerMocked, times(NUMBER_OF_INVOCATIONS))
                .getDevices(AudioManager.GET_DEVICES_OUTPUTS);
        verify(mockedObjects.mAudioMixBuilderMock, times(mockedObjects.ADDRESSES.length))
                .setDevice(notNull(AudioDeviceInfo.class));
        verify(mockedObjects.mAudioMixBuilderMock, times(mockedObjects.ADDRESSES.length)).build();
        verify(mockedObjects.mAudioPolicyBuilderMocked, times(NUMBER_OF_INVOCATIONS)).build();
        verify(mockedObjects.mAudioManagerMocked, times(NUMBER_OF_INVOCATIONS))
                .registerAudioPolicy(mockedObjects.mAudioPolicyMocked);
    }

    @Test
    public void MRL_385_UT_002_test_patternTwo() throws Exception {
        final int SECOND_PATTERN = 2;
        AudioModeService testService = spy(new AudioModeService());
        testService.onCreate();
        MockedObjectsRoutingSettings mockedObjects;
        try {
            mockedObjects = new MockedObjectsRoutingSettings(testService);

            // Mock getting AudioManager method
            when(testService.getSystemService(Context.AUDIO_SERVICE))
                    .thenReturn(mockedObjects.mAudioManagerMocked);
            when(testService, TestConstants.GET_PATTERN).thenReturn(SECOND_PATTERN);

            // Test pattern 2
            Whitebox.invokeMethod(testService, TestConstants.SETUP_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }
        verify(mockedObjects.mAudioManagerMocked, times(1))
                .getDevices(AudioManager.GET_DEVICES_OUTPUTS);

        // Check that each attrubute was used
        for (final int usage : mockedObjects.USAGES_ARRAY) {
            verify(mockedObjects.mAttributesBuilderMock, times(1))
                    .setUsage(usage);
        }

        verify(mockedObjects.mAudioMixBuilderMock, times(mockedObjects.ADDRESSES.length))
                .setDevice(notNull(AudioDeviceInfo.class));
        verify(mockedObjects.mAudioMixBuilderMock,
                times(mockedObjects.ADDRESSES.length)).build();

        verify(mockedObjects.mAudioPolicyBuilderMocked, times(1)).build();
        verify(mockedObjects.mAudioManagerMocked, times(1))
                .registerAudioPolicy(mockedObjects.mAudioPolicyMocked);
    }

    @Test
    public void MRL_2163_UT_001_test_requestAudioSetting_1() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);

        IAudioModeServiceAudioSettingsCallback callback
                = mock(IAudioModeServiceAudioSettingsCallback.class);

        mAudioModeService.requestAudioSetting(callback);

        verify(callback, times(0)).onSuccess(any());
        verify(callback, times(1)).onFailure(anyString());
    }


    @Test
    public void MRL_2163_UT_001_test_requestAudioSetting_2() throws RemoteException {
        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);

        AudioModeManager.AudioSettings settings = new AudioModeManager.AudioSettings();
        settings.balancePresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;

        Whitebox.setInternalState(service, "mAudioSettings", settings);

        IAudioModeServiceAudioSettingsCallback callback
                = mock(IAudioModeServiceAudioSettingsCallback.class);

        mAudioModeService.requestAudioSetting(callback);

        verify(callback, times(1)).onSuccess(settings);
        verify(callback, times(0)).onFailure(anyString());
    }

    @Test
    public void MRL_2163_UT_001_test_requestAudioSetting_3() throws RemoteException {
        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);

        IAudioModeServiceAudioSettingsCallback callback
                = mock(IAudioModeServiceAudioSettingsCallback.class);
        mAudioModeService.requestAudioSetting(callback);
        verify(mThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_2163_UT_002_test_requestChangeAudioSetting() throws RemoteException {
        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);

        IAudioModeServiceCallback callback = mock(IAudioModeServiceCallback.class);
        mAudioModeService.requestChangeAudioSetting(AudioSettingControlRequest.REQUEST_LOUDNESS, 1,
                callback);
        verify(mThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_2163_UT_003_test_requestAudioModeState() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        mAudioModeService.requestAudioModeState(callback);
        verify(callback, times(1)).onFailure(Matchers.anyString());

        // RemoteException case
        doThrow(new RemoteException()).when(callback).onFailure("AMM not started");
        mAudioModeService.requestAudioModeState(callback);
        verify(callback, times(2)).onFailure(Matchers.anyString());
        verify(mLogMock, times(1)).w(Matchers.anyInt(), anyObject());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestAudioModeState(callback);
        verify(mThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_2163_UT_005_test_routeForUsage() throws Exception {
        final int PATTERN_ONE = 1;
        final int PATTERN_TWO = 2;
        AudioModeService testService = spy(new AudioModeService());
        testService.onCreate();

        final String METHOD = TestConstants.ROUTE_FOR_USAGE;

        try {
            when(testService, TestConstants.GET_PATTERN).thenReturn(PATTERN_ONE);
            for (final int USAGE : AudioAttributes.SDK_USAGES) {
                String route = Whitebox.invokeMethod(testService, METHOD, USAGE);
                assertEquals(AudioModeManager.ENTERTAINMENT, route);
            }
            when(testService, TestConstants.GET_PATTERN).thenReturn(PATTERN_TWO);
        } catch (Exception e) {
            throw e;
        }

        final int[] ENTERTAINMENT_USAGES = {
                AudioAttributes.USAGE_UNKNOWN,
                AudioAttributes.USAGE_MEDIA,
                AudioAttributes.USAGE_GAME,
                AudioAttributes.USAGE_VIRTUAL_SOURCE
        };

        final int[] NAVI_USAGES = {
                AudioAttributes.USAGE_ALARM,
                AudioAttributes.USAGE_NOTIFICATION,
                AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_REQUEST,
                AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT,
                AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_DELAYED,
                AudioAttributes.USAGE_NOTIFICATION_EVENT,
                AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE,
                AudioAttributes.USAGE_ASSISTANCE_SONIFICATION
        };

        final int[] TEL_16_USAGES = {
                AudioAttributes.USAGE_VOICE_COMMUNICATION,
                AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING,
                AudioAttributes.USAGE_NOTIFICATION_RINGTONE,
                AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY,
                AudioAttributes.USAGE_ASSISTANT
        };

        try {
            for (final int USAGE : ENTERTAINMENT_USAGES) {
                String route = Whitebox.invokeMethod(testService, METHOD, USAGE);
                assertEquals(AudioModeManager.ENTERTAINMENT, route);
            }

            for (final int USAGE : NAVI_USAGES) {
                String route = Whitebox.invokeMethod(testService, METHOD, USAGE);
                assertEquals(AudioModeManager.NAVI, route);
            }

            for (final int USAGE : TEL_16_USAGES) {
                String route = Whitebox.invokeMethod(testService, METHOD, USAGE);
                assertEquals(AudioModeManager.TEL_16, route);
            }
        } catch (Exception e) {
            throw e;
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2163_UT_006_test_audioSourceIdForFocusInfoENT() throws RemoteException {
        AudioModeService testService = spy(new AudioModeService());
        testService.onCreate();

        final String METHOD = TestConstants.AUDIO_SOURCE_ID_FOR_FOCUS_INFO;
        final int USAGE = AudioAttributes.USAGE_MEDIA;

        try {
            int source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_NONE);
            assertEquals(AudioSourceIdConstants.AUDIO_SOURCE_OFF, source);
            source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_GAIN);
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN, source);
            source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT, source);
            source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK);
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_MAYDUCK, source);
            Whitebox.invokeMethod(testService, METHOD, USAGE, TestConstants.ILLEGAL_VALUE_1);
        } catch (IllegalArgumentException e) {
            // ok case
            throw new IllegalArgumentException();
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2163_UT_007_test_audioSourceIdForFocusInfoNAVI() throws RemoteException {
        AudioModeService testService = spy(new AudioModeService());
        testService.onCreate();

        final String METHOD = TestConstants.AUDIO_SOURCE_ID_FOR_FOCUS_INFO;
        final int USAGE = AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE;

        try {
            int source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_NONE);
            assertEquals(AudioSourceIdConstants.AUDIO_SOURCE_OFF, source);
            source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_GAIN);
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN, source);
            source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT, source);
            source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK);
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK, source);
            Whitebox.invokeMethod(testService, METHOD, USAGE, TestConstants.ILLEGAL_VALUE_1);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException();
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2163_UT_008_test_audioSourceIdForFocusInfoTEL() throws RemoteException {
        AudioModeService testService = spy(new AudioModeService());
        testService.onCreate();

        final String METHOD = TestConstants.AUDIO_SOURCE_ID_FOR_FOCUS_INFO;
        final int USAGE = AudioAttributes.USAGE_VOICE_COMMUNICATION;

        try {
            int source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_NONE);
            assertEquals(AudioSourceIdConstants.AUDIO_SOURCE_OFF, source);
            source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_GAIN);
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN, source);
            source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT, source);
            source = Whitebox.invokeMethod(testService, METHOD, USAGE,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK);
            assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK, source);
            Whitebox.invokeMethod(testService, METHOD, USAGE, TestConstants.ILLEGAL_VALUE_1);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException();
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    /**
     * Expected no exceptions
     */
    @Test
    public void MRL_363_UT_001_test_AudioModeServiceStartUp() throws InterruptedException {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Intent mockedIntent = mock(Intent.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);
        when(mockedESM.getService(
                Const.VEHICLE_POWER_SERVICE))
                .thenReturn(new Binder());
        when(mockedESM.getService(
                Const.CPU_COM_SERVICE))
                .thenReturn(new Binder());
        when(CpuComManager.getInstance()).thenReturn(new CpuComManager());
        ResponseSynchronousQueue<AudioSettingNotification> mockedQueue = spy(new ResponseSynchronousQueue<>(true));
        Whitebox.setInternalState(service, TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE,
                mockedQueue);

        doReturn(new AudioSettingNotification()).when(mockedQueue).poll(
                AudioModeService.VCPU_TIMEOUT_SECONDS,
                TimeUnit.SECONDS);
        service.onCreate();
        service.onStartCommand(mockedIntent, 0, 0);
        service.onDestroy();
    }

    @Test
    public void MRL_386_UT_003_test_requestLastAudio() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        mAudioModeService.requestLastAudio(callback);
        verify(callback, times(1)).onFailure(Matchers.anyString());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestLastAudio(callback);
        verify(mThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    /**
     * Expected no exceptions
     */
    @Test
    public void MRL_381_UT_002_test_cancelInterrupt() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        mAudioModeService.cancelInterrupt(AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT);
        verify(mLogMock, times(1)).i(Matchers.anyInt());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.cancelInterrupt(AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT);
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_3796_UT_001_test_sourceChangeStart() throws RemoteException {
        final int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO;

        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        IAudioModeServiceEntertainmentCallback callback = mock(
                IAudioModeServiceEntertainmentCallback.class);
        mAudioModeService.requestEntertainmentSourceChangeStart(audioSourceId, callback,
                TestConstants.CLIENT_ID_1);
        verify(mLogMock, times(1)).i(Matchers.anyInt());

        // AMM starting state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTING);
        mAudioModeService.requestEntertainmentSourceChangeStart(audioSourceId, callback,
                TestConstants.CLIENT_ID_1);
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestEntertainmentSourceChangeStart(audioSourceId, callback,
                TestConstants.CLIENT_ID_1);
        verify(mSingleThreadPoolExecutor, times(2)).execute(Matchers.any());
    }

    /**
     * Testing case when there is no object with given
     * audioSourceId and clientId in AudioStateMachine
     *
     * Test passed if new object is given to AudioModeConnector
     */
    @Test
    public void MRL_3143_UT_001_test_requestTASourceChangeStart() throws RemoteException {
        final int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM;

        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        IAudioModeServiceTACallback callback = mock(IAudioModeServiceTACallback.class);
        mAudioModeService.requestTASourceChangeStart(audioSourceId, callback,
                TestConstants.CLIENT_ID_1);
        verify(mLogMock, times(1)).i(Matchers.anyInt());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestTASourceChangeStart(audioSourceId, callback,
                TestConstants.CLIENT_ID_1);
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    /**
     * Testing case when there is no object with given
     * audioSourceId and clientId in AudioStateMachine
     *
     * New object shouldn't be created and AudioModeConnector shouldn't be called
     */
    @Test
    public void MRL_5645_UT_01_test_requestTASourceChangeEnd() throws RemoteException {
        final int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM;
        final String clientId = TestConstants.CLIENT_ID_1;

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);

        IAudioModeServiceTACallback callback = new IAudioModeServiceTACallback.Stub() {
            @Override
            public void dispatchAction(int audioSourceId, String clientId, int action,
                    AudioModeManager.ReasonInfo reasonInfo) throws RemoteException {
                fail();
            }
        };

        mAudioModeService.requestTASourceChangeEnd(audioSourceId, callback, clientId);

        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    /**
     * Tests case when isAudioModeManagerStopped()
     */
    @Test
    public void MRL_5645_UT_02_test_requestTASourceChangeEnd() throws RemoteException {
        final int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM;
        final String clientId = TestConstants.CLIENT_ID_1;

        IAudioModeServiceTACallback callback = new IAudioModeServiceTACallback.Stub() {
            @Override
            public void dispatchAction(int audioSourceId, String clientId, int action,
                    AudioModeManager.ReasonInfo reasonInfo) throws RemoteException {
                fail();
            }
        };

        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        mAudioModeService.requestTASourceChangeEnd(audioSourceId, callback, clientId);
        Mockito.verify(mLogMock, Mockito.times(1)).i(Matchers.anyInt());
    }

    @Test
    public void MRL_5645_UT_01_requestTACancel() throws RemoteException {
        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestTACancel();
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_5645_UT_02_requestTACancel() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        mAudioModeService.requestTACancel();
        verify(mLogMock, times(1)).i(Matchers.anyInt());
    }

    @Test
    public void MRL_2163_UT_012_test_requestConfirmationPlayTone() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        mAudioModeService.requestConfirmationPlayTone(AudioModeManager.CONFIRMATION_TONE_1);
        verify(mLogMock, times(1)).i(Matchers.anyInt());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestConfirmationPlayTone(AudioModeManager.CONFIRMATION_TONE_1);
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_2163_UT_013_test_setArbitrationTableCondition() throws RemoteException {
        assertEquals(AudioModeManager.ARBITRATION_CONDITION_GRANT_CANCEL,
                mAudioModeService.getArbitrationTableCondition(
                        AudioModeManager.ARBITRATION_TYPE_VR_CARPLAY,
                        AudioModeManager.ARBITRATION_TYPE_VR_CARPLAY));
        mAudioModeService.setArbitrationTableCondition(
                AudioModeManager.ARBITRATION_TYPE_VR_CARPLAY,
                AudioModeManager.ARBITRATION_TYPE_VR_CARPLAY,
                AudioModeManager.ARBITRATION_CONDITION_GRANT_SUSPEND);
        assertEquals(AudioModeManager.ARBITRATION_CONDITION_GRANT_SUSPEND,
                mAudioModeService.getArbitrationTableCondition(
                        AudioModeManager.ARBITRATION_TYPE_VR_CARPLAY,
                        AudioModeManager.ARBITRATION_TYPE_VR_CARPLAY));
    }

    @Test
    public void MRL_2163_UT_014_test_getArbitrationTableCondition() throws RemoteException {
        assertEquals(AudioModeManager.ARBITRATION_CONDITION_GRANT_CANCEL,
                mAudioModeService.getArbitrationTableCondition(
                        AudioModeManager.ARBITRATION_TYPE_HFP_MULTI_INCOMING,
                        AudioModeManager.ARBITRATION_TYPE_VR_CARLIFE));
        mAudioModeService.setArbitrationTableCondition(
                AudioModeManager.ARBITRATION_TYPE_HFP_MULTI_INCOMING,
                AudioModeManager.ARBITRATION_TYPE_VR_CARLIFE,
                AudioModeManager.ARBITRATION_CONDITION_GRANT_SUSPEND);
        assertEquals(AudioModeManager.ARBITRATION_CONDITION_GRANT_SUSPEND,
                mAudioModeService.getArbitrationTableCondition(
                        AudioModeManager.ARBITRATION_TYPE_HFP_MULTI_INCOMING,
                        AudioModeManager.ARBITRATION_TYPE_VR_CARLIFE));
    }

    @Test
    public void MRL_2163_UT_015_test_lastAudio() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        mAudioModeService.requestLastAudio(callback);
        verify(callback, times(1)).onFailure(Matchers.anyString());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestLastAudio(callback);
        verify(mThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_2163_UT_016_test_playAlert() throws Exception {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        mAudioModeService.requestEntertainmentAndInformationAlertsPlay(
                AudioModeManager.ALERT_TYPE_1);
        verify(mLogMock, times(1)).i(Matchers.anyInt());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestEntertainmentAndInformationAlertsPlay(
                AudioModeManager.ALERT_TYPE_1);
        verify(mSingleThreadPoolExecutor).execute(Matchers.any(GenericRequest.class));
    }

    @Test
    public void MRL_2566_UT_001_test_requestChangeRingtoneMute() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        mAudioModeService.requestChangeRingtoneMute(AudioModeManager.RINGTONE_MUTE_OFF);
        verify(mLogMock, times(1)).i(Matchers.anyInt());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestChangeRingtoneMute(AudioModeManager.RINGTONE_MUTE_OFF);
        verify(mThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_2547_UT_001_test_onStartCommandTestNullBranches() throws Exception {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Intent mockedIntent = mock(Intent.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);
        when(mockedIntent.getExtras()).thenReturn(null);
        when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        ResponseSynchronousQueue<AudioSettingNotification> mAudioSettingNotificationQueue =
                mock(ResponseSynchronousQueue.class);
        when(mAudioSettingNotificationQueue.poll(eq(VCPU_TIMEOUT_SECONDS),
                eq(TimeUnit.SECONDS))).thenReturn(null);
        Whitebox.setInternalState(service, "mAudioSettingNotificationQueue",
                mAudioSettingNotificationQueue);
        service.onStartCommand(mockedIntent, 0, 0);
        verify(mockedESM).addService(eq(Const.AUDIO_MODE_SERVICE),
                any(IAudioModeService.Stub.class));
    }

    @Test
    public void MRL_2547_UT_002_test_AudioModeServiceStartUpWithNullValueBranches() {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Intent mockedIntent = mock(Intent.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);
        when(mockedESM.getService(
                Const.VEHICLE_POWER_SERVICE))
                .thenReturn(null);
        when(mockedESM.getService(
                Const.CPU_COM_SERVICE))
                .thenReturn(null);

        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(1);
        PowerMockito.doAnswer((InvocationOnMock invocation) -> {
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION;
            cpuCommand.data = new byte[]{0, 0, 0, 0, 0, 0x01, 0x00, 0x00, 0};
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(mCpuComManager).sendCmd(isA(AudioSettingGettingRequest.class));
        service.onCreate();
        service.onStartCommand(mockedIntent, 0, 0);
        service.onDestroy();
    }

    @Test
    public void MRL_2547_UT_003_test_AudioModeServiceStartUpWithNullValueBranches2() {
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);

        PowerMockito.mockStatic(ExtSrvManager.class);
        CpuComManager spyCpuComManager = spy(new CpuComManager());
        Intent mockedIntent = mock(Intent.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        VehiclePowerServiceManager mockedVSPM = mock(VehiclePowerServiceManager.class);
        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);
        when(mockedESM.getService(
                Const.VEHICLE_POWER_SERVICE))
                .thenReturn(new Binder());
        when(mockedESM.getService(
                Const.CPU_COM_SERVICE))
                .thenReturn(new Binder());
        when(CpuComManager.getInstance()).thenReturn(spyCpuComManager);

        when(VehiclePowerServiceManager.getInstance()).thenReturn(mockedVSPM);
        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(1);
        PowerMockito.doAnswer((InvocationOnMock invocation) -> {
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION;
            cpuCommand.data = new byte[]{0, 0, 0, 0, 0, 0x01, 0x00, 0x00, 0};
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(spyCpuComManager).sendCmd(isA(AudioSettingGettingRequest.class));

        service.onCreate();
        service.onStartCommand(mockedIntent, 0, 0);
        service.onDestroy();
    }

    @Test
    public void MRL_16211_onStartCommandNullIntentAudioSettingsRequestTrue() {
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);

        PowerMockito.mockStatic(ExtSrvManager.class);
        CpuComManager spyCpuComManager = spy(new CpuComManager());
        Intent mockedIntent = null;
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        VehiclePowerServiceManager mockedVSPM = mock(VehiclePowerServiceManager.class);
        when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);
        when(mockedESM.getService(
                Const.VEHICLE_POWER_SERVICE))
                .thenReturn(new Binder());
        when(mockedESM.getService(
                Const.CPU_COM_SERVICE))
                .thenReturn(new Binder());
        when(CpuComManager.getInstance()).thenReturn(spyCpuComManager);

        when(VehiclePowerServiceManager.getInstance()).thenReturn(mockedVSPM);
        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(1);
        PowerMockito.doAnswer((InvocationOnMock invocation) -> {
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION;
            cpuCommand.data = new byte[]{0, 0, 0, 0, 0, 0x01, 0x00, 0x00, 0};
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(spyCpuComManager).sendCmd(isA(AudioSettingGettingRequest.class));

        service.onCreate();
        service.onStartCommand(mockedIntent, 0, 0);
        service.onDestroy();
    }

    @Test
    public void MRL_2547_UT_004_test_onStartCommandTestNullESMBranches() throws Exception {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Intent mockedIntent = mock(Intent.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(null);
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);
        when(mockedESM.getService(
                Const.VEHICLE_POWER_SERVICE))
                .thenReturn(null);
        when(mockedESM.getService(
                Const.CPU_COM_SERVICE))
                .thenReturn(null);

        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(1);
        PowerMockito.doAnswer((InvocationOnMock invocation) -> {
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION;
            cpuCommand.data = new byte[]{0, 0, 0, 0, 0, 0x01, 0x00, 0x00, 0};
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(mCpuComManager).sendCmd(isA(AudioSettingGettingRequest.class));
        service.onStartCommand(mockedIntent, 0, 0);

        verify(mockedESM).addService(eq(Const.AUDIO_MODE_SERVICE),
                any(IAudioModeService.Stub.class));
    }

    @Test
    public void MRL_2547_UT_05_test_onStartCommandTestNullBranches() throws Exception {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Intent mockedIntent = mock(Intent.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);
        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(null);
        ResponseSynchronousQueue<AudioSettingNotification> mAudioSettingNotificationQueue =
                mock(ResponseSynchronousQueue.class);
        when(mAudioSettingNotificationQueue.poll(eq(VCPU_TIMEOUT_SECONDS),
                eq(TimeUnit.SECONDS))).thenReturn(null);
        Whitebox.setInternalState(service, "mAudioSettingNotificationQueue",
                mAudioSettingNotificationQueue);
        service.onStartCommand(mockedIntent, 0, 0);
        verify(mockedESM).addService(eq(Const.AUDIO_MODE_SERVICE),
                any(IAudioModeService.Stub.class));
    }

    @Test
    public void MRL_2508_UT_001_test_onSignalSourceStateChanged() throws RemoteException {
        try {
            Whitebox.invokeMethod(service,
                    TestConstants.ON_SIGNAL_SOURCE_STATE_CHANGED, 1);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_002_test_do3rdPartyAppAction() throws Exception {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                AudioModeServiceTest.class.getPackage().getName(),
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);
        AudioManager audioManager = mock(AudioManager.class);
        PowerMockito.whenNew(AudioManager.class).withAnyArguments().thenReturn(audioManager);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<AudioFocusInfo> afiCaptor = ArgumentCaptor.forClass(AudioFocusInfo.class);
        ArgumentCaptor<AudioPolicy> policyCaptor = ArgumentCaptor.forClass(AudioPolicy.class);

        // ACTION_DENY
        Whitebox.invokeMethod(service, TestConstants.DO_3RD_RARTY_ACTION, 1,
                AudioModeManager.ACTION_DENY, audioFocusEnt);
        verify(audioManager, times(1)).setFocusRequestResult(
                afiCaptor.capture(), captor.capture(), policyCaptor.capture());
        assertEquals(AudioManager.AUDIOFOCUS_REQUEST_FAILED, captor.getValue().intValue());

        // ACTION_WAIT
        Whitebox.invokeMethod(service, TestConstants.DO_3RD_RARTY_ACTION, 1,
                AudioModeManager.ACTION_WAIT, audioFocusEnt);
        verify(audioManager, times(2)).setFocusRequestResult(
                afiCaptor.capture(), captor.capture(), policyCaptor.capture());
        assertEquals(AudioManager.AUDIOFOCUS_REQUEST_FAILED, captor.getValue().intValue());

        // ACTION_PAUSE
        Whitebox.invokeMethod(service, TestConstants.DO_3RD_RARTY_ACTION, 1,
                AudioModeManager.ACTION_PAUSE, audioFocusEnt);
        verify(audioManager, times(1))
                .dispatchAudioFocusChange(Matchers.any(), Matchers.anyInt(), Matchers.any());

        // ACTION_RESUME
        Whitebox.invokeMethod(service, TestConstants.DO_3RD_RARTY_ACTION, 1,
                AudioModeManager.ACTION_RESUME, audioFocusEnt);
        verify(audioManager, times(2))
                .dispatchAudioFocusChange(Matchers.any(), Matchers.anyInt(), Matchers.any());

        // ACTION_START
        Whitebox.invokeMethod(service, TestConstants.DO_3RD_RARTY_ACTION, 1,
                AudioModeManager.ACTION_START, audioFocusEnt);
        verify(audioManager, times(3)).setFocusRequestResult(
                afiCaptor.capture(), captor.capture(), policyCaptor.capture());
        assertEquals(AudioManager.AUDIOFOCUS_REQUEST_GRANTED, captor.getValue().intValue());

        // ACTION_STOP
        Whitebox.invokeMethod(service, TestConstants.DO_3RD_RARTY_ACTION, 1,
                AudioModeManager.ACTION_STOP, audioFocusEnt);
        verify(audioManager, times(3))
                .dispatchAudioFocusChange(Matchers.any(), Matchers.anyInt(), Matchers.any());
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2508_UT_003_test_do3rdPartyAppAction() throws Exception {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                AudioModeServiceTest.class.getPackage().getName(),
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);
        Whitebox.invokeMethod(service,
                TestConstants.DO_3RD_RARTY_ACTION, AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                TestConstants.ILLEGAL_VALUE_1, audioFocusEnt);
        Mockito.verify(service, Mockito.times(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2508_UT_005_test_audioSourceIdForFocusInfo() {
        try {
            Whitebox.invokeMethod(service,
                    TestConstants.ROUTE_FOR_USAGE, TestConstants.ILLEGAL_VALUE_1);
            Mockito.verify(service, Mockito.times(1));
        } catch (Exception e) {
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_2508_UT_007_test_onAudioFocusAbandon()
            throws IllegalArgumentException {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                TestConstants.TEST_PACKAGE,
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener;
        try {
            policyFocusListener = (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(
                    AudioModeService.class,
                    TestConstants.SYSTEM_FOCUS_LISTENER).get(service);
            policyFocusListener.onAudioFocusAbandon(audioFocusEnt);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            throw new IllegalArgumentException();
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2508_UT_008_test_onAudioFocusRequest() {
        try {
            AudioPolicy.AudioPolicyFocusListener policyFocusListener =
                    (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(AudioModeService.class,
                            TestConstants.SYSTEM_FOCUS_LISTENER).get(service);
            policyFocusListener.onAudioFocusRequest(null, 1);
            Mockito.verify(service, Mockito.times(1));
        } catch (Exception e) {
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_2508_UT_009_test_onAudioFocusRequest() {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                TestConstants.TEST_PACKAGE,
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener;
        try {
            policyFocusListener = (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(
                    AudioModeService.class,
                    TestConstants.SYSTEM_FOCUS_LISTENER).get(service);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            throw new IllegalArgumentException();
        }
        policyFocusListener.onAudioFocusRequest(audioFocusEnt, 1);
    }

    @Test
    public void MRL_2508_UT_010_test_onAudioFocusRequest() throws IllegalArgumentException {
        // AudioManager.AUDIOFOCUS_NONE branch
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                AudioModeServiceTest.class.getPackage().getName(),
                AudioManager.AUDIOFOCUS_NONE, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener;
        try {
            policyFocusListener = (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(
                    AudioModeService.class,
                    TestConstants.SYSTEM_FOCUS_LISTENER).get(service);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException();
        }
        policyFocusListener.onAudioFocusRequest(audioFocusEnt,
                AudioManager.AUDIOFOCUS_REQUEST_DELAYED);
    }

    @Test
    public void MRL_2508_UT_010_test_onAudioFocusRequest_2() throws IllegalArgumentException {
        // AudioManager.AUDIOFOCUS_GAIN branch
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                AudioModeServiceTest.class.getPackage().getName(),
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener;
        try {
            policyFocusListener = (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(
                    AudioModeService.class,
                    TestConstants.SYSTEM_FOCUS_LISTENER).get(service);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException();
        }
        policyFocusListener.onAudioFocusRequest(audioFocusEnt,
                AudioManager.AUDIOFOCUS_REQUEST_DELAYED);
    }

    @Test
    public void MRL_2508_UT_011_test_getActiveSources() throws Exception {
        LinkedList<RequestObject> resultList = new LinkedList<>();
        RequestObject requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, TestConstants.CLIENT_ID_1);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_WAIT);
        resultList.add(requestObject);

        requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3, TestConstants.CLIENT_ID_1);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_PAUSE);
        resultList.add(requestObject);

        requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIO_SOURCE_ALERT, TestConstants.CLIENT_ID_2);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_WAIT);
        resultList.add(requestObject);

        requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIO_SOURCE_OFF, TestConstants.CLIENT_ID_3);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_DENY);
        resultList.add(requestObject);

        requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, TestConstants.CLIENT_ID_4);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_START);
        resultList.add(requestObject);

        PowerMockito.mockStatic(AudioStateMachine.class);
        AudioStateMachine machine = Mockito.mock(AudioStateMachine.class);
        Mockito.doReturn(resultList).when(machine).gettingRequest();
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);

        List<AudioModeManager.AudioSourceStateInfo> stateInfos
                = Whitebox.invokeMethod(service, "getActiveSources");

        assertEquals(4, stateInfos.size());
    }

    @Test
    public void MRL_25564_UT_001_test_getActiveSources_content() throws Exception {
        LinkedList<RequestObject> resultList = new LinkedList<>();
        RequestObject requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3, TestConstants.CLIENT_ID_1);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_WAIT);
        requestObject.setReason(AudioModeManager.REASON_SOURCE_CHANGE);
        resultList.add(requestObject);

        requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ALARM,
                TestConstants.CLIENT_ID_2);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_START);
        requestObject.setReason(AudioModeManager.REASON_INTERRUPT);
        resultList.add(requestObject);

        PowerMockito.mockStatic(AudioStateMachine.class);
        AudioStateMachine machine = Mockito.mock(AudioStateMachine.class);
        Mockito.doReturn(resultList).when(machine).gettingRequest();
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);

        List<AudioModeManager.AudioSourceStateInfo> stateInfos
                = Whitebox.invokeMethod(service, "getActiveSources");

        assertEquals(2, stateInfos.size());

        AudioModeManager.AudioSourceStateInfo audio = stateInfos.get(0);
        assertEquals(audio.audioSourceId, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
        assertEquals(audio.audioSourceState, AudioModeManager.AUDIOSOURCE_STATE_WAIT);
        assertEquals(audio.audioSourceType, AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT);
        assertEquals(audio.priorityType, AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(audio.reason, AudioModeManager.REASON_SOURCE_CHANGE);
        assertFalse(audio.isTA);

        audio = stateInfos.get(1);
        assertEquals(audio.audioSourceId,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ALARM);
        assertEquals(audio.audioSourceState, AudioModeManager.AUDIOSOURCE_STATE_PLAY);
        assertEquals(audio.audioSourceType, AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT);
        assertEquals(audio.priorityType, AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT);
        assertEquals(audio.reason, AudioModeManager.REASON_INTERRUPT);
        assertTrue(audio.isTA);
    }

    @Test
    public void MRL_2508_UT_013_test_unlockEntertainmentAndInformationAlerts()
            throws RemoteException {
        ReentrantLock reentrantLock = new ReentrantLock();
        reentrantLock.lock();
        Whitebox.setInternalState(service, "mEntertainmentAndInformationAlertsLock", reentrantLock);
        try {
            Whitebox.invokeMethod(service, "unlockEntertainmentAndInformationAlerts");
            assertFalse(reentrantLock.isLocked());
        } catch (Exception e) {
            throw new RemoteException();
        } finally {
            if (reentrantLock.isHeldByCurrentThread()) {
                reentrantLock.unlock();
            }
        }
    }

    @Test
    public void MRL_2508_UT_014_test_audioModeServiceBroadcastReceiver()
            throws IllegalArgumentException {
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        when(mockedIntent.getAction()).thenReturn(
                TestConstants.PLAY_BEEP_PACKAGE);
        when(mockedIntent.getIntExtra(anyString(), anyInt())).thenReturn(1);
        try {
            BroadcastReceiver broadcastReceiver =
                    (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                            TestConstants.AUDIO_MODE_SERVICE_BROADCAST_RECEIVER).get(service);
            broadcastReceiver.onReceive(mockedContext, mockedIntent);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_2508_UT_015_test_audioModeServiceBroadcastReceiver()
            throws IllegalArgumentException {
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        when(mockedIntent.getAction()).thenReturn(
                TestConstants.PLAY_BEEP_PACKAGE);
        when(mockedIntent.getIntExtra(anyString(), anyInt())).thenReturn(
                Whitebox.getInternalState(AudioModeService.class, "BEEP2"));
        try {
            BroadcastReceiver broadcastReceiver =
                    (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                            TestConstants.AUDIO_MODE_SERVICE_BROADCAST_RECEIVER).get(service);
            broadcastReceiver.onReceive(mockedContext, mockedIntent);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_2508_UT_016_test_audioModeServiceBroadcastReceiver()
            throws IllegalArgumentException {
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        when(mockedIntent.getAction()).thenReturn(
                TestConstants.PLAY_BEEP_PACKAGE);
        when(mockedIntent.getIntExtra(anyString(), anyInt())).thenReturn(
                Whitebox.getInternalState(AudioModeService.class, "BEEP3"));
        try {
            BroadcastReceiver broadcastReceiver =
                    (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                            TestConstants.AUDIO_MODE_SERVICE_BROADCAST_RECEIVER).get(service);
            broadcastReceiver.onReceive(mockedContext, mockedIntent);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_2508_UT_017_test_audioModeServiceBroadcastReceiver()
            throws IllegalArgumentException {
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        when(mockedIntent.getAction()).thenReturn(
                TestConstants.PLAY_BEEP_PACKAGE);
        when(mockedIntent.getIntExtra(anyString(), anyInt())).thenReturn(
                TestConstants.ILLEGAL_VALUE_1);
        try {
            BroadcastReceiver broadcastReceiver =
                    (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                            TestConstants.AUDIO_MODE_SERVICE_BROADCAST_RECEIVER).get(service);
            broadcastReceiver.onReceive(mockedContext, mockedIntent);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_2508_UT_018_test_audioModeServiceBroadcastReceiver()
            throws IllegalArgumentException {
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        when(mockedIntent.getAction()).thenReturn("com.test.test");
        when(mockedIntent.getIntExtra(anyString(), anyInt())).thenReturn(1);
        try {
            BroadcastReceiver broadcastReceiver =
                    (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                            TestConstants.AUDIO_MODE_SERVICE_BROADCAST_RECEIVER).get(service);
            broadcastReceiver.onReceive(mockedContext, mockedIntent);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_2508_UT_019_test_iCpuComServiceListener()
            throws RemoteException, InterruptedException {
        ICpuComServiceListener.Stub stub =
                Whitebox.getInternalState(service, TestConstants.CPU_COM_SERVICE_LISTENER);
        mAudioModeService.registerOnSignalSourceNotification(
                mock(IAudioModeServiceIntegerCallback.class));
        mAudioModeService.registerOnConfirmationToneNotification(
                mock(IAudioModeServiceIntegerCallback.class));
        mAudioModeService.registerOnAlertNotification(
                mock(IAudioModeServiceIntegerCallback.class));
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = VCpuCommands.SUBCMD_AUDIO_AUX_DETECTION_INFO_NOTIFICATION;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION;
        cpuCommand.data = new byte[]{
                0x00,
                0x00,

                0x00,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1,
                InfoControl.PRIORITY_TYPE_NAV,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                InfoControl.VOLUME_GROUP_NAVIGATION,

                0b00,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                InfoControl.PRIORITY_TYPE_HFP_CALL_RCALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
                InfoControl.VOLUME_GROUP_TEL,

                0b00,
                InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2,
                InfoControl.PRIORITY_TYPE_NAV,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK,
                InfoControl.VOLUME_GROUP_NAVIGATION
        };
        // command.cmd != VCpuCommands.CMD_AUDIO
        stub.onReceiveCmd(cpuCommand);
        verify(mLogMock, times(1)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2167), anyString());

        // SUBCMD_AUDIO_MODE_STATE_NOTIFICATION != AudioModeStateNotification
        // .SEQUENCE_NUMBER_NOTIFICATION
        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
        ResponseSynchronousQueue<AudioModeStateNotification> mAudioModeStateNotificationQueue
                = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mAudioModeStateNotificationQueue",
                mAudioModeStateNotificationQueue);
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION;
        cpuCommand.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_2,
                AudioModeStateNotification.AUDIO_MODE_ON
        };
        stub.onReceiveCmd(cpuCommand);
        verify(mAudioModeStateNotificationQueue, timeout(1000))
                .offer(isA(AudioModeStateNotification.class), anyInt(), any(TimeUnit.class));

        // SUBCMD_AUDIO_MODE_STATE_NOTIFICATION == AudioModeStateNotification
        // .SEQUENCE_NUMBER_NOTIFICATION
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION;
        cpuCommand.data = new byte[]{
                AudioModeStateNotification.SEQUENCE_NUMBER_NOTIFICATION,
                AudioModeStateNotification.AUDIO_MODE_ON
        };
        stub.onReceiveCmd(cpuCommand);
        verify(mLogMock, timeout(1000))
                .i(eq(DLog.LOG_ID_AUDIOMODESERVICE_2192),
                        eq(AudioModeStateNotification.AUDIO_MODE_ON));

        // SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION;
        cpuCommand.data = new byte[]{MuteStateChangeNotification.MUTE_STATE_ON};
        stub.onReceiveCmd(cpuCommand);
        verify(mLogMock, timeout(1000))
                .d(eq(DLog.LOG_ID_AUDIOMODESERVICE_2120),
                        eq(MuteStateChangeNotification.MUTE_STATE_ON));

        // SUBCMD_AUDIO_MUTE_STATE_GETTING_RESPONSE
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_GETTING_RESPONSE;
        ResponseSynchronousQueue<MuteStateGettingResponse> mMuteStateGettingResponseQueue
                = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mMuteStateGettingResponseQueue",
                mMuteStateGettingResponseQueue);
        stub.onReceiveCmd(cpuCommand);
        verify(mMuteStateGettingResponseQueue, timeout(1000))
                .offer(isA(MuteStateGettingResponse.class), anyInt(), any(TimeUnit.class));

        // SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE;
        cpuCommand.data = new byte[]{AudioModeManagerControlResponse.AUDIO_MODE_ON,
                0x00, 0x00, 0x00, 0x00, 0x00,
                AbstractVolumeGroupCommand.VOLUME_GROUP_ENTERTAINMENT,
                AudioModeManagerControlResponse.AUDIO_MODE_OFF,
                AudioSourceIdConstants.AUDIO_SOURCE_ALERT,
                AudioModeManagerControlResponse.SIGNAL_SOURCE_STATUS_ACTIVE};
        ResponseSynchronousQueue<AudioModeManagerControlResponse>
                mAudioModeManagerControlResponseQueue
                = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                mAudioModeManagerControlResponseQueue);
        stub.onReceiveCmd(cpuCommand);
        verify(mAudioModeManagerControlResponseQueue, timeout(1000))
                .offer(isA(AudioModeManagerControlResponse.class), anyInt(), any(TimeUnit.class));

        // SUBCMD_AUDIO_LASTAUDIO_INFORMATION_NOTIFICATION
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_LASTAUDIO_INFORMATION_NOTIFICATION;
        cpuCommand.data = new byte[]{AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_TI};
        ResponseSynchronousQueue<LastAudioInformationNotification>
                mLastAudioInformationNotificationQueue = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mLastAudioInformationNotificationQueue",
                mLastAudioInformationNotificationQueue);
        stub.onReceiveCmd(cpuCommand);
        verify(mLastAudioInformationNotificationQueue, timeout(1000))
                .offer(isA(LastAudioInformationNotification.class), anyInt(), any(TimeUnit.class));

        // SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_RESPONSE
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_RESPONSE;
        cpuCommand.data = new byte[]{
                VolumeChangeIgnoringResponse.VOLUME_GROUP_ENTERTAINMENT,
                VolumeChangeIgnoringResponse.IGNORE_STATE_ON
        };
        ResponseSynchronousQueue<VolumeChangeIgnoringResponse> mVolumeChangeIgnoringResponseQueue
                = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mVolumeChangeIgnoringResponseQueue",
                mVolumeChangeIgnoringResponseQueue);
        stub.onReceiveCmd(cpuCommand);
        verify(mVolumeChangeIgnoringResponseQueue, timeout(1000))
                .offer(isA(VolumeChangeIgnoringResponse.class), anyInt(), any(TimeUnit.class));

        // SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE;
        cpuCommand.data = new byte[]{
                1, 2, 3, 4, 5, VolumeGettingResponse.VOLUME_GROUP_VR
        };
        ResponseSynchronousQueue<VolumeGettingResponse> mVolumeGettingResponseQueue
                = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mVolumeGettingResponseQueue",
                mVolumeGettingResponseQueue);
        stub.onReceiveCmd(cpuCommand);
        verify(mVolumeGettingResponseQueue, timeout(1000))
                .offer(isA(VolumeGettingResponse.class), anyInt(), any(TimeUnit.class));

        // SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION;
        cpuCommand.data = new byte[]{
                VolumeChangeNotification.VOLUME_GROUP_NAVIGATION,
                VolumeChangeNotification.VOLUME_LEVEL_TOP_RANGE,
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_HW_KEY,
                VolumeChangeNotification.KEYSENSE_VOLUME_NO_LIMIT
        };
        stub.onReceiveCmd(cpuCommand);
        verify(mLogMock, timeout(1000))
                .d(DLog.LOG_ID_AUDIOMODESERVICE_2118,
                        VolumeChangeNotification.VOLUME_GROUP_NAVIGATION,
                        VolumeChangeNotification.VOLUME_LEVEL_TOP_RANGE,
                        VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_HW_KEY,
                        VolumeChangeNotification.KEYSENSE_VOLUME_NO_LIMIT
                );

        // SUBCMD_AUDIO_SIGNAL_SOURCE_STATE_GETTING_RESPONSE
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_STATE_GETTING_RESPONSE;
        cpuCommand.data = new byte[]{
                SignalSourceStateGettingResponse.SIGNAL_SOURCE_STATUS_ACTIVE
        };
        ResponseSynchronousQueue<SignalSourceStateGettingResponse>
                mSignalSourceStateGettingResponseQueue = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mSignalSourceStateGettingResponseQueue",
                mSignalSourceStateGettingResponseQueue);
        stub.onReceiveCmd(cpuCommand);
        verify(mSignalSourceStateGettingResponseQueue, timeout(1000))
                .offer(isA(SignalSourceStateGettingResponse.class), anyInt(), any(TimeUnit.class));

        // SUBCMD_AUDIO_SIGNAL_SOURCE_CHANGE_NOTIFICATION
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_CHANGE_NOTIFICATION;
        cpuCommand.data = new byte[]{
                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_ACTIVE
        };
        stub.onReceiveCmd(cpuCommand);
        verify(mLogMock, timeout(1000))
                .d(DLog.LOG_ID_AUDIOMODESERVICE_2136,
                        SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_ACTIVE
                );

        // SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_RESPONSE
        cpuCommand.subCmd =
                VCpuCommands.SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_RESPONSE;
        ResponseSynchronousQueue<EntertainmentAndInformationAlertsPlayResponse>
                mAlarmGettingResponseQueue = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mAlarmGettingResponseQueue",
                mAlarmGettingResponseQueue);
        cpuCommand.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_3,
                EntertainmentAndInformationAlertsPlayResponse.ALERT_TYPE_ALERT3,
                EntertainmentAndInformationAlertsPlayResponse.RESULT_NG
        };
        stub.onReceiveCmd(cpuCommand);
        verify(mAlarmGettingResponseQueue, timeout(1000))
                .offer(isA(EntertainmentAndInformationAlertsPlayResponse.class), anyInt(),
                        any(TimeUnit.class));

        // SUBCMD_AUDIO_SETTING_NOTIFICATION
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION;
        cpuCommand.data = new byte[]{
                AudioSettingNotification.FADE_LEVEL_NONE,
                AudioSettingNotification.BALANCE_LEVEL_NONE,
                AudioSettingNotification.BASS_LEVEL_NONE,
                AudioSettingNotification.MID_LEVEL_NONE,
                AudioSettingNotification.TREBLE_LEVEL_NONE,
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL1,
                AudioSettingNotification.SURROUND_SOUND_NONE,
                AudioSettingNotification.LOUDNESS_NONE,
                1
        };
        ResponseSynchronousQueue<AudioSettingNotification> mAudioSettingNotificationQueue
                = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mAudioSettingNotificationQueue",
                mAudioSettingNotificationQueue);
        stub.onReceiveCmd(cpuCommand);
        verify(mAudioSettingNotificationQueue, timeout(1000))
                .offer(isA(AudioSettingNotification.class),
                        anyInt(), any(TimeUnit.class));

        // SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION;
        cpuCommand.data = new byte[]{
                RingtoneMuteStateChangeNotification.MUTE_STATE_ON,
        };
        stub.onReceiveCmd(cpuCommand);
        verify(mLogMock, timeout(1000)).d(DLog.LOG_ID_AUDIOMODESERVICE_2165);

        // SUBCMD_AUDIO_EQ_PARAMETER_RESPONSE
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_EQ_PARAMETER_RESPONSE;
        cpuCommand.data = new byte[EQToolConnector.EQ_TOOL_DATA_SIZE];
        ResponseSynchronousQueue<EqParameterResponse> mEqParameterResponseQueue
                = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, TestConstants.EQ_PARAMETER_RESPONSE_QUEUE,
                mEqParameterResponseQueue);
        stub.onReceiveCmd(cpuCommand);
        verify(mEqParameterResponseQueue, timeout(1000))
                .offer(isA(EqParameterResponse.class), anyInt(), any(TimeUnit.class));

        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_AMP_SURROUND_AVAILABLE_NOTIFICATION;
        cpuCommand.data = new byte[]{AmpSurroundAvailableNotification.SURROUND_AVAILABLE_TRUE};
        SynchronousQueue<AmpSurroundAvailableNotification> ampSurroundAvailableNotificationQueue
                = mock(SynchronousQueue.class);
        Whitebox.setInternalState(service, TestConstants.AMP_SURROUND_NOTIFICATION_QUEUE,
                ampSurroundAvailableNotificationQueue);
        stub.onReceiveCmd(cpuCommand);
        verify(ampSurroundAvailableNotificationQueue, timeout(1000)).offer(anyObject(), anyInt(),
                any(TimeUnit.class));

        // SUBCMD_AUDIO_VR_BLOWER_SETTING_RESPONSE
        cpuCommand.cmd = VCpuCommands.CMD_VFUNC;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_RESPONSE;
        cpuCommand.data = new byte[]{VrBlowerSettingResponse.STATUS_NOT_ACTIVE};
        ResponseSynchronousQueue<VrBlowerSettingResponse> mVrBlowerSettingResponseQueue
                = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, TestConstants.VR_BLOWER_SETTING_RESPONSE_QUEUE,
                mVrBlowerSettingResponseQueue);
        stub.onReceiveCmd(cpuCommand);
        verify(mVrBlowerSettingResponseQueue, timeout(1000))
                .offer(isA(VrBlowerSettingResponse.class), anyInt(), any(TimeUnit.class));

        // default case
        cpuCommand.subCmd = 0xFF;
        stub.onReceiveCmd(cpuCommand);
        verify(mLogMock, timeout(1000)).w(DLog.LOG_ID_AUDIOMODESERVICE_2167,
                VCpuCommands.toHexString(cpuCommand)
        );

    }

    @Test
    public void MRL_3153_UT_002_test_registerAudioCallbackforEntertainment() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO;
        // callbackList not present case
        IAudioModeServiceEntertainmentCallback callback = mock(
                IAudioModeServiceEntertainmentCallback.class);
        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>> audioCallbackList =
                new SparseArray<>();
        Whitebox.setInternalState(service, TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST,
                audioCallbackList);
        service.registerAudioCallback(audioSourceId, callback);
        assertNotNull(audioCallbackList.get(audioSourceId));
        assertEquals(1, audioCallbackList.get(audioSourceId).getRegisteredCallbackCount());

        // callbackList present case
        IAudioModeServiceEntertainmentCallback callback2 = mock(
                IAudioModeServiceEntertainmentCallback.class);
        service.registerAudioCallback(audioSourceId, callback2);
        assertNotNull(audioCallbackList.get(audioSourceId));
        assertEquals(2, audioCallbackList.get(audioSourceId).getRegisteredCallbackCount());
    }

    @Test
    public void MRL_3153_UT_003_test_registerAudioCallbackForInformation() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT;
        // callbackList not present case
        IAudioModeServiceInformationCallback callback = mock(
                IAudioModeServiceInformationCallback.class);
        SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>> audioCallbackList =
                new SparseArray<>();
        Whitebox.setInternalState(service, TestConstants.AUDIO_INFORMATION_CALLBACK_LIST,
                audioCallbackList);
        service.registerAudioCallback(audioSourceId, callback);
        assertNotNull(audioCallbackList.get(audioSourceId));
        assertEquals(1, audioCallbackList.get(audioSourceId).getRegisteredCallbackCount());

        // callbackList present case
        IAudioModeServiceInformationCallback callback2 = mock(
                IAudioModeServiceInformationCallback.class);
        service.registerAudioCallback(audioSourceId, callback2);
        assertNotNull(audioCallbackList.get(audioSourceId));
        assertEquals(2, audioCallbackList.get(audioSourceId).getRegisteredCallbackCount());
    }

    @Test
    public void MRL_16211_unregisterAudioCallback() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT;
        // callbackList not present case
        IAudioModeServiceInformationCallback callback = mock(
                IAudioModeServiceInformationCallback.class);
        SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>> audioCallbackList =
                new SparseArray<>();
        Whitebox.setInternalState(service, TestConstants.AUDIO_INFORMATION_CALLBACK_LIST,
                audioCallbackList);
        assertFalse(service.unregisterAudioCallback(audioSourceId, callback));


        // callbackList present case getRegisteredCallbackCount > 0 case
        IAudioModeServiceInformationCallback callback2 = mock(
                IAudioModeServiceInformationCallback.class);
        RemoteCallbackList<IAudioModeServiceInformationCallback> callbackList =
                new RemoteCallbackList<>();
        callbackList.register(callback);
        callbackList.register(callback2);
        audioCallbackList.put(audioSourceId, callbackList);
        assertTrue(service.unregisterAudioCallback(audioSourceId, callback));
        assertEquals(1, callbackList.getRegisteredCallbackCount());

        // callbackList present case getRegisteredCallbackCount == 0 case
        assertTrue(service.unregisterAudioCallback(audioSourceId, callback2));
        assertEquals(0, callbackList.getRegisteredCallbackCount());

        assertNull(audioCallbackList.get(audioSourceId));
    }

    @Test
    public void MRL_3153_UT_004_test_registerAudioCallbackForEntertainmentTA() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ALARM;
        // callbackList not present case
        IAudioModeServiceTACallback callback = mock(
                IAudioModeServiceTACallback.class);
        SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>> audioCallbackList =
                new SparseArray<>();
        Whitebox.setInternalState(service, TestConstants.AUDIO_TA_CALLBACK_LIST,
                audioCallbackList);
        service.registerAudioCallback(audioSourceId, callback);
        assertNotNull(audioCallbackList.get(audioSourceId));
        assertEquals(1, audioCallbackList.get(audioSourceId).getRegisteredCallbackCount());

        // callbackList present case
        IAudioModeServiceTACallback callback2 = mock(IAudioModeServiceTACallback.class);
        service.registerAudioCallback(audioSourceId, callback2);
        assertNotNull(audioCallbackList.get(audioSourceId));
        assertEquals(2, audioCallbackList.get(audioSourceId).getRegisteredCallbackCount());
    }

    @Test
    public void MRL_16211_unregisterAudioCallbackTA() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ALARM;
        // callbackList not present case
        IAudioModeServiceTACallback callback = mock(
                IAudioModeServiceTACallback.class);
        SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>> audioCallbackList =
                new SparseArray<>();
        Whitebox.setInternalState(service, TestConstants.AUDIO_TA_CALLBACK_LIST,
                audioCallbackList);
        assertFalse(service.unregisterAudioCallback(audioSourceId, callback));

        // callbackList present case getRegisteredCallbackCount > 0 case
        IAudioModeServiceTACallback callback2 = mock(IAudioModeServiceTACallback.class);
        RemoteCallbackList<IAudioModeServiceTACallback> callbackList =
                new RemoteCallbackList<>();
        callbackList.register(callback);
        callbackList.register(callback2);
        audioCallbackList.put(audioSourceId, callbackList);
        assertTrue(service.unregisterAudioCallback(audioSourceId, callback));
        assertEquals(1, callbackList.getRegisteredCallbackCount());

        // callbackList present case getRegisteredCallbackCount == 0 case
        assertTrue(service.unregisterAudioCallback(audioSourceId, callback2));
        assertEquals(0, callbackList.getRegisteredCallbackCount());

        assertNull(audioCallbackList.get(audioSourceId));
    }

    @Test
    public void MRL_2508_UT_021_test_onBind() {
        Intent intent = null;
        Assert.assertNull(service.onBind(intent));
    }

    @Test
    public void MRL_2508_UT_022_test_restartNullBranch() throws RemoteException {
        ResponseSynchronousQueue<AudioModeManagerControlResponse> testAMMControlResponseQueue =
                spy(new ResponseSynchronousQueue<>(true));
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                testAMMControlResponseQueue);
        mockStatic(SystemProperties.class);
        when(SystemProperties.get(TestConstants.EQTOOL_ENABLED_PROPERTY)).thenReturn("1");
        when(SystemProperties.get(TestConstants.BUILD_TYPE_PROPERTY)).thenReturn("userdebug");
        try {
            doReturn(null).when(testAMMControlResponseQueue).poll(anyInt(),
                    any(TimeUnit.class));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        PowerMockito.doAnswer((InvocationOnMock invocation) -> {
            fail("Testing without offering into queue");
            return null;
        }).when(testAMMControlResponseQueue).offer(any());
        try {
            Whitebox.invokeMethod(service, "restart");
        } catch (Exception e) {
            throw new RemoteException();
        }

        try {
            verify(testAMMControlResponseQueue, times(5)).poll(
                    anyInt(), any(TimeUnit.class));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void MRL_2508_UT_097_test_restart() throws RemoteException, InterruptedException {
        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(1);
        PowerMockito.doAnswer((InvocationOnMock invocation) -> {
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE;
            cpuCommand.data = new byte[]{AudioModeManagerControlResponse.AUDIO_MODE_ON,
                    0x00, 0x00, 0x00, 0x00, 0x00,
                    AbstractVolumeGroupCommand.VOLUME_GROUP_ENTERTAINMENT,
                    AudioModeManagerControlResponse.AUDIO_MODE_OFF,
                    AudioSourceIdConstants.AUDIO_SOURCE_ALERT,
                    AudioModeManagerControlResponse.SIGNAL_SOURCE_STATUS_ACTIVE};
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(mCpuComManager).sendCmd(isA(AudioModeManagerControlNotification.class));
        mockStatic(SystemProperties.class);
        when(SystemProperties.get(TestConstants.EQTOOL_ENABLED_PROPERTY)).thenReturn("1");
        when(SystemProperties.get(TestConstants.BUILD_TYPE_PROPERTY)).thenReturn("userdebug");
        Whitebox.setInternalState(service, TestConstants.EQ_TOOL_CONNECTOR,
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class))));
        try {
            Whitebox.invokeMethod(service, "restart");
        } catch (Exception e) {
            throw new RemoteException();
        }
        vcpuResponse.waitingEnd();
        Thread.sleep(100);
    }

    @Test
    public void MRL_2508_UT_024_test_broadcast() {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);

        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(service,
                TestConstants.ESM_BROADCAST_RECEIVER);
        broadcastReceiver.onReceive(mockedContext, mockedIntent);

        verify(mockedESM).addService(eq(Const.AUDIO_MODE_SERVICE),
                any(IAudioModeService.Stub.class));
    }

    @Test
    public void MRL_2508_UT_100_test_broadcast_intent_null() throws IllegalAccessException {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Context mockedContext = mock(Context.class);
        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);
        BroadcastReceiver broadcastReceiver =
                (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                        "mExtSrvMgnBroadcastReceiver").get(service);
        broadcastReceiver.onReceive(mockedContext, null);

        verify(mLogMock).w(DLog.LOG_ID_AUDIOMODESERVICE_219F);
    }

    @Test
    public void MRL_2508_UT_101_test_broadcast_bundle_null() throws IllegalAccessException {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        when(mockedIntent.getExtras()).thenReturn(null);
        BroadcastReceiver broadcastReceiver =
                (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                        "mExtSrvMgnBroadcastReceiver").get(service);
        broadcastReceiver.onReceive(mockedContext, mockedIntent);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOMODESERVICE_219F);
    }

    @Test
    public void MRL_2508_UT_102_test_broadcast_binder_null() throws IllegalAccessException {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(null);

        BroadcastReceiver broadcastReceiver =
                (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                        "mExtSrvMgnBroadcastReceiver").get(service);
        broadcastReceiver.onReceive(mockedContext, mockedIntent);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOMODESERVICE_219F);
    }


    @Test
    public void MRL_2508_UT_103_test_fw_broadcast() throws Exception {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);
        AudioModeConnector audioModeConnector = Mockito.mock(AudioModeConnector.class);
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_CONNECTOR, audioModeConnector);
        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);
        BroadcastReceiver broadcastReceiver =
                (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                        TestConstants.FW_SERVICE_BROADCAST_RECEIVER).get(service);
        broadcastReceiver.onReceive(mockedContext, mockedIntent);
        Mockito.verify(audioModeConnector, Mockito.times(1)).updateConnectorAfterCpuComRestart();
    }

    @Test
    public void MRL_2508_UT_104_test_fw_broadcast_intent_null() throws IllegalAccessException {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);
        Context mockedContext = mock(Context.class);
        BroadcastReceiver broadcastReceiver =
                (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                        TestConstants.FW_SERVICE_BROADCAST_RECEIVER).get(service);
        broadcastReceiver.onReceive(mockedContext, null);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOMODESERVICE_21A6);
    }

    @Test
    public void MRL_2508_UT_105_test_fw_broadcast_bundle_null() throws IllegalAccessException {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        when(mockedIntent.getExtras()).thenReturn(null);
        BroadcastReceiver broadcastReceiver =
                (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                        TestConstants.FW_SERVICE_BROADCAST_RECEIVER).get(service);
        broadcastReceiver.onReceive(mockedContext, mockedIntent);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOMODESERVICE_21A6);
    }

    @Test
    public void MRL_2508_UT_106_test_fw_broadcast_binder_null() throws IllegalAccessException {
        PowerMockito.mockStatic(ExtSrvManager.class);
        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(null);
        AudioModeConnector audioModeConnector = Mockito.mock(AudioModeConnector.class);
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_CONNECTOR, audioModeConnector);

        BroadcastReceiver broadcastReceiver =
                (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                        TestConstants.FW_SERVICE_BROADCAST_RECEIVER).get(service);
        broadcastReceiver.onReceive(mockedContext, mockedIntent);
        Mockito.verify(audioModeConnector, Mockito.never()).updateConnectorAfterCpuComRestart();
    }


    @Test
    public void MRL_2508_UT_025_test_unregisterOnVolumeChangeListenerCallback()
            throws RemoteException {
        RemoteCallbackList<IAudioModeServiceVolumeNotificationCallback> mOnVolumeChangeListeners =
                Whitebox.getInternalState(service, "mOnVolumeChangeListeners");

        // registerOnVolumeChangeListenerCallback
        IAudioModeServiceVolumeNotificationCallback callback = mock(
                IAudioModeServiceVolumeNotificationCallback.class);
        mAudioModeService.registerOnVolumeChangeListenerCallback(callback);
        assertEquals(1, mOnVolumeChangeListeners.getRegisteredCallbackCount());

        // unregisterOnVolumeChangeListenerCallback
        mAudioModeService.unregisterOnVolumeChangeListenerCallback(callback);
        assertEquals(0, mOnVolumeChangeListeners.getRegisteredCallbackCount());
    }

    @Test
    public void MRL_2508_UT_026_test_unregisterOnEntertainmentMuteStateChangeCallback()
            throws RemoteException {
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mOnMuteStateChangeListeners =
                Whitebox.getInternalState(service, "mOnMuteStateChangeListeners");

        // registerOnEntertainmentMuteStateChangeCallback
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        mAudioModeService.registerOnEntertainmentMuteStateChangeCallback(callback);
        assertEquals(1, mOnMuteStateChangeListeners.getRegisteredCallbackCount());

        // unregisterOnEntertainmentMuteStateChangeCallback
        mAudioModeService.unregisterOnEntertainmentMuteStateChangeCallback(callback);
        assertEquals(0, mOnMuteStateChangeListeners.getRegisteredCallbackCount());
    }

    @Test
    public void MRL_2508_UT_027_test_registerOnAudioSourceStateListenerCallback()
            throws RemoteException {
        mAudioModeService.registerOnAudioSourceStateListenerCallback(
                new IAudioModeServiceAudioSourceStateInfoCallback() {
                    @Override
                    public void onSuccess(
                            List<AudioModeManager.AudioSourceStateInfo> stateInfo) {

                        assertEquals(false, stateInfo.isEmpty());
                    }

                    @Override
                    public void onFailure(String msg) {
                        fail(msg);
                    }
                });
    }

    @Test
    public void MRL_2508_UT_028_test_unregisterOnAudioSourceStateListenerCallback()
            throws RemoteException {
        mAudioModeService.unregisterOnAudioSourceStateListenerCallback(
                new IAudioModeServiceAudioSourceStateInfoCallback() {
                    @Override
                    public void onSuccess(
                            List<AudioModeManager.AudioSourceStateInfo> stateInfo) {
                        assertEquals(false, stateInfo.isEmpty());
                    }

                    @Override
                    public void onFailure(String msg) {
                        fail(msg);
                    }
                });
    }

    @Test
    public void MRL_2508_UT_029_test_unregisterOnRingtoneMuteStateListenerCallback()
            throws RemoteException {
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mOnRingtoneMuteStateListeners =
                Whitebox.getInternalState(service, "mOnRingtoneMuteStateListeners");

        // registerOnRingtoneMuteStateListenerCallback
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        mAudioModeService.registerOnRingtoneMuteStateListenerCallback(callback);
        assertEquals(1, mOnRingtoneMuteStateListeners.getRegisteredCallbackCount());

        // unregisterOnRingtoneMuteStateListenerCallback
        mAudioModeService.unregisterOnRingtoneMuteStateListenerCallback(callback);
        assertEquals(0, mOnRingtoneMuteStateListeners.getRegisteredCallbackCount());
    }

    @Test
    public void MRL_2508_UT_030_test_getAudioSourceStateInfo() throws RemoteException {
        PowerMockito.mockStatic(AudioStateMachine.class);
        AudioStateMachine machine = Mockito.mock(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);

        assertTrue(mAudioModeService.getAudioSourceStateInfo().isEmpty());
    }

    @Test
    public void MRL_2508_UT_032_test_IVehiclePowerServiceListener_onAppStart() throws Exception {
        IVehiclePowerServiceListener.Stub listener = Whitebox.getInternalState(service,
                TestConstants.VEHICLE_POWER_SERVICE_LISTENER);
        VehiclePowerServiceManager vpsm = mock(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vpsm);

        ResponseSynchronousQueue<AudioModeManagerControlResponse> responses = mock(
                ResponseSynchronousQueue.class);
        doReturn(new AudioModeManagerControlResponse())
                .when(responses).poll(anyInt(), any(TimeUnit.class));
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                responses);
        mockQueueWithResponse(TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE, null);

        listener.onAppStart();

        // wait for commandThread in sendCmd() to execute
        Thread.sleep(300);

        verify(responses, timeout(1000)).poll(anyInt(), any(TimeUnit.class));
        verify(vpsm, timeout(1000)).startComplete(AudioModeService.class.getCanonicalName());
        ArgumentCaptor<CpuCommand> request = ArgumentCaptor.forClass(CpuCommand.class);
        verify(mCpuComManager, times(3)).sendCmd(request.capture());
        assertEquals(VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_REQUEST,
                request.getValue().subCmd);
        assertTrue(service.isAudioModeManagerStarted());
        assertFalse(service.isAudioModeManagerStopped());
    }

    @Test
    public void MRL_2508_UT_032_test_IVehiclePowerServiceListener_onAppRestart() throws Exception {
        IVehiclePowerServiceListener.Stub listener = Whitebox.getInternalState(service,
                TestConstants.VEHICLE_POWER_SERVICE_LISTENER);

        ResponseSynchronousQueue<AudioModeManagerControlResponse> responses
                = mock(ResponseSynchronousQueue.class);
        doReturn(new AudioModeManagerControlResponse())
                .when(responses).poll(anyInt(), any(TimeUnit.class));
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                responses);
        mockQueueWithResponse(TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE, null);

        listener.onAppRestart();

        // wait for commandThread in sendCmd() to execute
        Thread.sleep(300);

        verify(responses, times(1)).poll(anyInt(), any(TimeUnit.class));
        ArgumentCaptor<CpuCommand> request = ArgumentCaptor.forClass(CpuCommand.class);
        verify(mCpuComManager, times(2)).sendCmd(request.capture());
        assertEquals(VCpuCommands.SUBCMD_AUDIO_SETTING_GETTING_REQUEST,
                request.getValue().subCmd);
        assertTrue(service.isAudioModeManagerStarted());
        assertFalse(service.isAudioModeManagerStopped());
    }

    @Test
    public void MRL_2508_UT_032_test_IVehiclePowerServiceListener_onAppStop() throws Exception {
        PausableThreadPoolExecutor singleThreadPoolExecutor =
                PausableThreadPoolExecutor.newThreadPoolExecutor(1);
        Whitebox.setInternalState(service, TestConstants.SINGETHREADPOOLEXECUTOR,
                singleThreadPoolExecutor);

        IVehiclePowerServiceListener.Stub listener = Whitebox.getInternalState(service,
                TestConstants.VEHICLE_POWER_SERVICE_LISTENER);
        VehiclePowerServiceManager vpsm = mock(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vpsm);

        ResponseSynchronousQueue<AudioModeManagerControlResponse> responses
                = mock(ResponseSynchronousQueue.class);
        doReturn(new AudioModeManagerControlResponse())
                .when(responses).poll(VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                responses);

        listener.onAppStop();

        // wait for commandThread in sendCmd() to execute
        Thread.sleep(300);

        verify(vpsm, times(1)).stopCompleteEfw(anyString());
        ArgumentCaptor<CpuCommand> request = ArgumentCaptor.forClass(CpuCommand.class);
        verify(mCpuComManager, times(1)).sendCmd(request.capture());
        assertEquals(VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_NOTIFICATION,
                request.getValue().subCmd);
        assertFalse(service.isAudioModeManagerStarted());
        assertTrue(service.isAudioModeManagerStopped());
    }

    @Test
    public void MRL_2508_UT_032_test_IVehiclePowerServiceListener_onAppResume() throws Exception {
        IVehiclePowerServiceListener.Stub listener = Whitebox.getInternalState(service,
                TestConstants.VEHICLE_POWER_SERVICE_LISTENER);

        ResponseSynchronousQueue<AudioModeManagerControlResponse> responses =
                mock(ResponseSynchronousQueue.class);
        ResponseSynchronousQueue<VrBlowerSettingResponse> vrBlowerSettingResponses
                = mock(ResponseSynchronousQueue.class);
        CpuCommand command = new CpuCommand();
        command.data = new byte[]{VrBlowerSettingResponse.STATUS_NOT_ACTIVE};
        doReturn(new AudioModeManagerControlResponse())
                .when(responses).poll(anyInt(), any(TimeUnit.class));
        doReturn(new VrBlowerSettingResponse(command))
                .when(vrBlowerSettingResponses).poll(1, TimeUnit.SECONDS);
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                responses);
        Whitebox.setInternalState(service, TestConstants.VR_BLOWER_SETTING_RESPONSE_QUEUE,
                vrBlowerSettingResponses);
        Whitebox.setInternalState(service, TestConstants.IS_VR_BLOWER_SETTINGS_ENABLED, true);
        mockQueueWithResponse(TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE, null);

        listener.onAppResume();

        // wait for commandThread in sendCmd() to execute
        Thread.sleep(300);

        verify(responses, times(1)).poll(anyInt(), any(TimeUnit.class));
        verify(vrBlowerSettingResponses, times(1)).poll(1, TimeUnit.SECONDS);
        ArgumentCaptor<CpuCommand> request = ArgumentCaptor.forClass(CpuCommand.class);
        verify(mCpuComManager, times(3)).sendCmd(request.capture());
        assertEquals(VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_REQUEST,
                request.getValue().subCmd);
        assertTrue(service.isAudioModeManagerStarted());
        assertFalse(service.isAudioModeManagerStopped());
    }

    @Test
    public void MRL_2508_UT_034_test_requestIgnoringVolumeChange() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        IAudioModeServiceIgnoringVolumeChangeCallback callback = mock(
                IAudioModeServiceIgnoringVolumeChangeCallback.class);
        mAudioModeService.requestIgnoringVolumeChange(VolumeChangeIgnoringRequest.IGNORE_STATE_ON,
                VolumeChangeIgnoringRequest.VOLUME_GROUP_ENTERTAINMENT, callback);
        verify(callback, times(1)).onFailure(Matchers.anyString());

        // RemoteException case
        doThrow(new RemoteException()).when(callback).onFailure("AMM not started");
        mAudioModeService.requestIgnoringVolumeChange(VolumeChangeIgnoringRequest.IGNORE_STATE_ON,
                VolumeChangeIgnoringRequest.VOLUME_GROUP_ENTERTAINMENT, callback);
        verify(callback, times(2)).onFailure(Matchers.anyString());
        verify(mLogMock, times(1)).w(Matchers.anyInt(), anyObject());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.requestIgnoringVolumeChange(VolumeChangeIgnoringRequest.IGNORE_STATE_ON,
                VolumeChangeIgnoringRequest.VOLUME_GROUP_ENTERTAINMENT, callback);
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_2508_UT_036_test_requestAudioModeOnNotStartEntertainment()
            throws RemoteException {
        try {
            Whitebox.invokeMethod(service, "requestAudioModeOnExceptEntertainment");
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_096_test_getPattern() throws RemoteException {
        try {
            int pattern_two = Whitebox.invokeMethod(service, TestConstants.GET_PATTERN);
            assertEquals(pattern_two, TestConstants.PATTERN_TWO);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

/*    @Test
    public void MRL_2508_UT_038_test_getAddress() throws IllegalArgumentException {
        AudioDeviceInfo audioDeviceInfo = mock(AudioDeviceInfo.class);
        try {
            int rez = Whitebox.<Integer>invokeMethod(service, "getAddress", audioDeviceInfo);
            assertEquals(-1, rez);
        } catch (Exception e) {
            throw new IllegalArgumentException();
        }
    }*/

    @Test
    public void MRL_2508_UT_039_test_settingPatternOne() throws RemoteException {
        final String ADDRESS_FOR_DEFAULT_CASE = "132";
        AudioPolicy.Builder builder = mock(AudioPolicy.Builder.class);
        AudioDeviceInfo audioDeviceInfo = mock(AudioDeviceInfo.class);
        AudioDeviceInfo[] audioDeviceInfos = new AudioDeviceInfo[]{audioDeviceInfo};
        when(audioDeviceInfo.getAddress()).thenReturn(ADDRESS_FOR_DEFAULT_CASE);
        when(audioDeviceInfo.getChannelMasks()).thenCallRealMethod();
        when(audioDeviceInfo.getEncodings()).thenCallRealMethod();
        when(audioDeviceInfo.getSampleRates()).thenCallRealMethod();
        when(audioDeviceInfo.getType()).thenCallRealMethod();
        try {
            Whitebox.<AudioPolicy>invokeMethod(service, "settingPatternOne", builder,
                    audioDeviceInfos);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        when(audioDeviceInfo.getAddress()).thenReturn(String.valueOf(AudioModeManager.TEL_8));
        try {
            Whitebox.<AudioPolicy>invokeMethod(service, "settingPatternOne", builder,
                    audioDeviceInfos);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_096_test_settingPatternTwo() throws RemoteException {
        final String EAVB_SOCKET_NAME = "skt_name=";
        int deviceCount = 8;
        final String ADDRESS_FOR_DEFAULT_CASE = "132";
        final String ADDRESS_FOR_ALERT = AudioModeManager.NOTIFICATION_AND_ALERT;
        int[] type =
                new int[]{AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_HEADSET, 0};
        String[] address = new String[]{EAVB_SOCKET_NAME, ADDRESS_FOR_DEFAULT_CASE};
        AudioPolicy.Builder builder = mock(AudioPolicy.Builder.class);
        AudioDeviceInfo[] audioDeviceInfos = new AudioDeviceInfo[deviceCount];
        for (int i = 0; i < deviceCount; i++) {
            audioDeviceInfos[i] = mock(AudioDeviceInfo.class);
            if (2 == i) {
                when(audioDeviceInfos[i].getAddress()).thenReturn(ADDRESS_FOR_ALERT);
            } else {
                when(audioDeviceInfos[i].getAddress()).thenReturn(address[i % 2]);
            }
            when(audioDeviceInfos[i].getChannelMasks()).thenCallRealMethod();
            when(audioDeviceInfos[i].getEncodings()).thenCallRealMethod();
            when(audioDeviceInfos[i].getSampleRates()).thenCallRealMethod();
            when(audioDeviceInfos[i].getType()).thenReturn(type[i % 3]);
        }
        try {
            Whitebox.<AudioPolicy>invokeMethod(service, TestConstants.SETTING_PATTERN_TWO, builder,
                    audioDeviceInfos);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        verify(builder, times(deviceCount-1)).addMix(any());

        for (int i = 0; i < deviceCount - 3; i++) {
            if (2 == i || 5 == i){
                verify(audioDeviceInfos[i], times(2)).getAddress();
            } else {
                verify(audioDeviceInfos[i], times(1)).getAddress();
            }
        }
    }

    @Test
    public void MRL_43605_UT_001_test_settingPatternTwo_EmptyInfo() throws Exception {
        AudioPolicy.Builder builder = mock(AudioPolicy.Builder.class);
        AudioDeviceInfo[] audioDeviceInfos = new AudioDeviceInfo[1];
        audioDeviceInfos[0] = mock(AudioDeviceInfo.class);
        when(audioDeviceInfos[0].getChannelMasks()).thenReturn(new int[0]);
        when(audioDeviceInfos[0].getEncodings()).thenReturn(new int[0]);
        when(audioDeviceInfos[0].getSampleRates()).thenReturn(new int[0]);
        when(audioDeviceInfos[0].getType()).thenReturn(AudioDeviceInfo.TYPE_USB_DEVICE);
        when(audioDeviceInfos[0].getAddress()).thenReturn("132");
        when(audioDeviceInfos[0].isSink()).thenReturn(false);
        Whitebox.<AudioPolicy>invokeMethod(service, TestConstants.SETTING_PATTERN_TWO, builder,
                audioDeviceInfos);
        verify(audioDeviceInfos[0]).getAddress();
        verify(audioDeviceInfos[0]).getChannelMasks();
        verify(audioDeviceInfos[0]).getEncodings();
        verify(audioDeviceInfos[0]).getSampleRates();
        verify(audioDeviceInfos[0], times(2)).getType();
        when(audioDeviceInfos[0].isSink()).thenReturn(true);
        Whitebox.<AudioPolicy>invokeMethod(service, TestConstants.SETTING_PATTERN_TWO, builder,
                audioDeviceInfos);
        verify(audioDeviceInfos[0], times(2)).getAddress();
        verify(audioDeviceInfos[0], times(2)).getChannelMasks();
        verify(audioDeviceInfos[0], times(2)).getEncodings();
        verify(audioDeviceInfos[0], times(2)).getSampleRates();
        verify(audioDeviceInfos[0], times(4)).getType();
    }

    @Test
    public void REF_23662_UT_001_test_settingPatternTwo() throws Exception {
        AudioPolicy.Builder builder = mock(AudioPolicy.Builder.class);
        AudioDeviceInfo[] audioDeviceInfos = new AudioDeviceInfo[3];
        int type = 0;

        AudioDeviceInfo audioDeviceInfo = mock(AudioDeviceInfo.class);
        when(audioDeviceInfo.getType()).thenReturn(type);
        when(audioDeviceInfo.getAddress()).thenReturn(AudioModeManager.TEL_32);
        audioDeviceInfos[0] = audioDeviceInfo;

        audioDeviceInfo = mock(AudioDeviceInfo.class);
        when(audioDeviceInfo.getType()).thenReturn(type);
        when(audioDeviceInfo.getAddress()).thenReturn(AudioModeManager.TEL_48);
        audioDeviceInfos[1] = audioDeviceInfo;

        audioDeviceInfo = mock(AudioDeviceInfo.class);
        when(audioDeviceInfo.getType()).thenReturn(type);
        when(audioDeviceInfo.getAddress()).thenReturn(AudioModeManager.TEL_VR);
        audioDeviceInfos[2] = audioDeviceInfo;

        when(audioDeviceInfos[0].getChannelMasks()).thenCallRealMethod();
        when(audioDeviceInfos[0].getEncodings()).thenCallRealMethod();
        when(audioDeviceInfos[0].getSampleRates()).thenCallRealMethod();

        when(audioDeviceInfos[1].getChannelMasks()).thenCallRealMethod();
        when(audioDeviceInfos[1].getEncodings()).thenCallRealMethod();
        when(audioDeviceInfos[1].getSampleRates()).thenCallRealMethod();

        when(audioDeviceInfos[2].getChannelMasks()).thenCallRealMethod();
        when(audioDeviceInfos[2].getEncodings()).thenCallRealMethod();
        when(audioDeviceInfos[2].getSampleRates()).thenCallRealMethod();

        Whitebox.invokeMethod(service, TestConstants.SETTING_PATTERN_TWO,
                builder, audioDeviceInfos);
        verify(audioDeviceInfos[0], times(2)).getAddress();
        verify(audioDeviceInfos[1], times(2)).getAddress();
        verify(audioDeviceInfos[2], times(2)).getAddress();
    }

    @Test
    public void MRL_2508_UT_040_test_setupRoutingSettings() throws RemoteException {
        try {
            PowerMockito.whenNew(AudioManager.class).withAnyArguments().thenReturn(null);
            Whitebox.<AudioPolicy>invokeMethod(service, TestConstants.SETUP_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_043_test_playConfirmationTone() throws RemoteException {
        ResponseSynchronousQueue<ConfirmationTonesPlayResponse>
                mConfirmationToneStateGettingResponseQueue =
                spy(new ResponseSynchronousQueue<>(true));
        try {
            doReturn(null).when(mConfirmationToneStateGettingResponseQueue).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            Whitebox.setInternalState(service, "mConfirmationToneStateGettingResponseQueue",
                    mConfirmationToneStateGettingResponseQueue);

            Whitebox.invokeMethod(service, "playConfirmationTone", 1);

        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_044_test_playAlert() throws RemoteException {
        ResponseSynchronousQueue<EntertainmentAndInformationAlertsPlayResponse>
                mAlarmGettingResponseQueue = spy(new ResponseSynchronousQueue<>(true));
        try {
            doReturn(null).when(mAlarmGettingResponseQueue).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            Whitebox.setInternalState(service, "mAlarmGettingResponseQueue",
                    mAlarmGettingResponseQueue);
            Whitebox.invokeMethod(service, TestConstants.PLAY_ALERT, 1, TestConstants.CLIENT_ID_1);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_044_test_onAlertComplition() {
        MediaPlayer.OnCompletionListener onCompletionListener = Whitebox.getInternalState(service,
                "mAlertOnCompletionListener");
        try {
            onCompletionListener.onCompletion(mock(MediaPlayer.class));
        } catch (NullPointerException e){
            fail("MediaPlayer is null");
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2508_UT_047_test_routeForUsageException() throws RemoteException {
        AudioModeService mode = spy(new AudioModeService());
        mode.onCreate();
        try {
            when(Whitebox.invokeMethod(mode, TestConstants.GET_PATTERN)).thenReturn(
                    Whitebox.getInternalState(AudioModeService.class, "PATTERN_TWO"));
            Whitebox.invokeMethod(mode,
                    TestConstants.ROUTE_FOR_USAGE, TestConstants.ILLEGAL_VALUE_1);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException();
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2508_UT_048_test_audioSourceIdForFocusInfoException() throws Exception {
        final String ILLEGAL_STRING = "";
        AudioModeService mode = spy(new AudioModeService());
        mode.onCreate();
        try {
            when(Whitebox.invokeMethod(mode, TestConstants.ROUTE_FOR_USAGE,
                    AudioAttributes.USAGE_MEDIA)).thenReturn(ILLEGAL_STRING);
            Whitebox.invokeMethod(mode, TestConstants.AUDIO_SOURCE_ID_FOR_FOCUS_INFO,
                    AudioAttributes.USAGE_MEDIA, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException();
        } catch (Exception e) {
            throw e;
        }
    }

    @Test
    public void MRL_2508_UT_049_test_lastAudioProcessingException()
            throws InterruptedException, RemoteException {
        ResponseSynchronousQueue mockedQueue = mockQueueWithResponse(
                TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE, null);
        doThrow(new InterruptedException()).when(mockedQueue).poll(
                AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        try {
            Whitebox.invokeMethod(service, TestConstants.LAST_AUDIO_PROCESSING);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_050_test_lastAudioProcessing()
            throws InterruptedException, RemoteException {
        final int ENTERTAINMENT_VOLUME_LEVEL = 7;
        final int TEL_VOLUME_LEVEL = 0;
        final int VR_VOLUME_LEVEL = 4;
        final int RINGTONE_VOLUME_LEVEL = 5;

        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION;
        cpuCommand.data = new byte[]{
                AudioModeManagerControlResponse.AUDIO_MODE_ON,
                ENTERTAINMENT_VOLUME_LEVEL,
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST,
                TEL_VOLUME_LEVEL,
                VR_VOLUME_LEVEL,
                RINGTONE_VOLUME_LEVEL,
                AudioModeManagerControlResponse.VOLUME_GROUP_ENTERTAINMENT,
                AudioModeManagerControlResponse.MUTE_STATE_OFF,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IP_RADIO,
                AudioModeManagerControlResponse.SIGNAL_SOURCE_STATUS_NOT_ACTIVE
        };
        AudioModeManagerControlResponse response = spy(
                new AudioModeManagerControlResponse(cpuCommand));
        mockQueueWithResponse(TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE, response);
        mockQueueWithResponse(TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE, new AudioSettingNotification());

        when(response.getAudioMode()).thenReturn(TestConstants.ILLEGAL_VALUE_1);
        try {
            Whitebox.invokeMethod(service, TestConstants.LAST_AUDIO_PROCESSING);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_3153_UT_005_test_AudioModeConnectorCallbackEmptyCallbacks() {
        final int ARRAY_SIZE = 5;
        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);

        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>>
                audioCallbackListEnt =
                spy(new SparseArray<>());
        SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>>
                audioCallbackListInfo =
                spy(new SparseArray<>());
        SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>> audioCallbackListTA =
                spy(new SparseArray<>());

        Whitebox.setInternalState(service,
                TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST, audioCallbackListEnt);
        Whitebox.setInternalState(service,
                TestConstants.AUDIO_INFORMATION_CALLBACK_LIST, audioCallbackListInfo);
        Whitebox.setInternalState(service,
                TestConstants.AUDIO_TA_CALLBACK_LIST, audioCallbackListTA);

        mListener.doAction(AudioModeManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                TestConstants.CLIENT_ID_1, info, null);
    }

    @Test
    public void MRL_3153_UT_006_test_AudioModeConnectorCallbackEntertainment() {
        final int ARRAY_SIZE = 5;
        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        RemoteCallbackList<IAudioModeServiceEntertainmentCallback> tmpEntCallback =
                new RemoteCallbackList<>();
        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>>
                audioCallbackListEnt =
                spy(new SparseArray<>());
        SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>>
                audioCallbackListInfo =
                spy(new SparseArray<>());
        SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>> audioCallbackListTA =
                spy(new SparseArray<>());
        Whitebox.setInternalState(service,
                TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST, audioCallbackListEnt);
        Whitebox.setInternalState(service,
                TestConstants.AUDIO_INFORMATION_CALLBACK_LIST, audioCallbackListInfo);
        Whitebox.setInternalState(service,
                TestConstants.AUDIO_TA_CALLBACK_LIST, audioCallbackListTA);
        when(audioCallbackListEnt.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2)).thenReturn(tmpEntCallback);
        mListener.doAction(AudioModeManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                TestConstants.CLIENT_ID_1, info, null);

    }

    @Test
    public void MRL_3153_UT_007_test_AudioModeConnectorCallbackInformation() {
        final int ARRAY_SIZE = 5;
        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        RemoteCallbackList<IAudioModeServiceInformationCallback> tmpInfoCallback =
                new RemoteCallbackList<>();
        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>>
                audioCallbackListEnt =
                spy(new SparseArray<>());
        SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>>
                audioCallbackListInfo =
                spy(new SparseArray<>());
        SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>> audioCallbackListTA =
                spy(new SparseArray<>());
        Whitebox.setInternalState(service, TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST,
                audioCallbackListEnt);
        Whitebox.setInternalState(service, TestConstants.AUDIO_INFORMATION_CALLBACK_LIST,
                audioCallbackListInfo);
        Whitebox.setInternalState(service, TestConstants.AUDIO_TA_CALLBACK_LIST,
                audioCallbackListTA);

        when(audioCallbackListInfo.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT
        )).thenReturn(tmpInfoCallback);

        mListener.doAction(AudioModeManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                TestConstants.CLIENT_ID_1, info, null);
    }

    @Test
    public void MRL_3153_UT_008_test_AudioModeConnectorCallbackTA() {
        final int ARRAY_SIZE = 5;
        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        RemoteCallbackList<IAudioModeServiceTACallback> tmpTACallback = new RemoteCallbackList<>();
        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>>
                audioCallbackListEnt =
                spy(new SparseArray<>());
        SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>>
                audioCallbackListInfo =
                spy(new SparseArray<>());
        SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>> audioCallbackListTA =
                spy(new SparseArray<>());
        Whitebox.setInternalState(service, TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST,
                audioCallbackListEnt);
        Whitebox.setInternalState(service, TestConstants.AUDIO_INFORMATION_CALLBACK_LIST,
                audioCallbackListInfo);
        Whitebox.setInternalState(service, TestConstants.AUDIO_TA_CALLBACK_LIST,
                audioCallbackListTA);
        when(audioCallbackListTA.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM)).thenReturn(
                tmpTACallback);
        mListener.doAction(AudioModeManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM,
                TestConstants.CLIENT_ID_1, info, null);
    }

    @Test
    public void MRL_3153_UT_009_test_AudioModeConnectorCallbackSignalSource() {
        AudioModeConnector.IAudioStatus listener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        listener.doAction(AudioModeManager.ACTION_STOP, AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                TestConstants.CLIENT_ID_1, info, null);
    }

    @Test
    public void MRL_3153_UT_009_test_AudioModeConnectorCallback3rdParty() {
        AudioModeConnector.IAudioStatus listener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                TestConstants.TEST_PACKAGE,
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);
        listener.doAction(AudioModeManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN,
                TestConstants.CLIENT_ID_1, info, audioFocusEnt);
    }

    @Test
    public void MRL_2508_UT_053_test_IAudioModeService()
            throws RemoteException {
        IAudioModeService.Stub binder = Whitebox.getInternalState(service, TestConstants.BINDER);

        ResponseSynchronousQueue<SourceChangeStartNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));
        ResponseSynchronousQueue<VolumeGettingResponse> mockedQueueVolume
                = spy(new ResponseSynchronousQueue<>(true));
        ResponseSynchronousQueue<AudioSettingNotification> mockedQueueSettings
                = spy(new ResponseSynchronousQueue<>(true));
        ResponseSynchronousQueue<AudioModeStateNotification> mockedQueueService
                = spy(new ResponseSynchronousQueue<>(true));
        ResponseSynchronousQueue<AudioModeStateNotification> mockedQueueState
                = spy(new ResponseSynchronousQueue<>(true));

        Whitebox.setInternalState(service,
                "mLastAudioInformationNotificationQueue", mockedQueue);
        Whitebox.setInternalState(service,
                "mVolumeGettingResponseQueue", mockedQueueVolume);
        Whitebox.setInternalState(service,
                TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE, mockedQueueSettings);
        Whitebox.setInternalState(service,
                TestConstants.AUDIO_MODE_STATE_NOTIFICATION_QUEUE, mockedQueueService);
        Whitebox.setInternalState(service,
                TestConstants.AUDIO_MODE_STATE_NOTIFICATION_QUEUE, mockedQueueState);
        try {
            doThrow(new InterruptedException()).when(mockedQueue).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            doThrow(new InterruptedException()).when(mockedQueueVolume).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            doReturn(new AudioSettingNotification()).when(mockedQueueSettings).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            doThrow(new InterruptedException()).when(mockedQueueService).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            doThrow(new InterruptedException()).when(mockedQueueState).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }

        IAudioModeServiceIntegerCallback callbackInteger = mock(
                IAudioModeServiceIntegerCallback.class);
        binder.requestLastAudio(callbackInteger);

        IAudioModeServiceVolumeInfoCallback infoCallback = mock(
                IAudioModeServiceVolumeInfoCallback.class);
        binder.requestVolume(infoCallback);

        IAudioModeServiceAudioSettingsCallback settingsCallback = mock(
                IAudioModeServiceAudioSettingsCallback.class);
        binder.requestAudioSetting(settingsCallback);

        IAudioModeServiceIntegerCallback stateCallback = mock(
                IAudioModeServiceIntegerCallback.class);
        binder.requestAudioModeState(stateCallback);
    }

    @Test
    public void MRL_2508_UT_054_test_IAudioModeService() {
        ResponseSynchronousQueue<AudioModeStateNotification> mockedQueueService
                = spy(new ResponseSynchronousQueue<>(true));

        Whitebox.setInternalState(service,
                TestConstants.AUDIO_MODE_STATE_NOTIFICATION_QUEUE, mockedQueueService);

        AudioModeStateNotification audioModeStateNotification = new AudioModeStateNotification();
        audioModeStateNotification.setSequenceNumber(0x05);
        try {
            doReturn(audioModeStateNotification).when(mockedQueueService).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
    }

    @Test
    public void MRL_2508_UT_059_test_requestMuteState() throws RemoteException {
        IAudioModeService.Stub binder = Whitebox.getInternalState(service, TestConstants.BINDER);

        ResponseSynchronousQueue<MuteStateGettingResponse> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));

        Whitebox.setInternalState(service,
                "mMuteStateGettingResponseQueue", mockedQueue);
        try {
            doThrow(new InterruptedException()).when(mockedQueue).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }

        IAudioModeServiceIntegerCallback callbackInteger = mock(
                IAudioModeServiceIntegerCallback.class);
        binder.requestMuteState(callbackInteger);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_2508_UT_060_test_connectToVehiclePowerService_Exception()
            throws RemoteException {
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);
        when(mockedESM.getService(
                Const.VEHICLE_POWER_SERVICE))
                .thenReturn(new Binder());

        mockStatic(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenThrow(RemoteException.class);
        try {
            Whitebox.invokeMethod(service, TestConstants.CONNECT_TO_VEHICLE_POWER_SERVICE);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test(expected = NullPointerException.class)
    @SuppressWarnings("unchecked")
    public void MRL_2508_UT_061_test_connectToVehiclePowerService_Exception() {
        final int ARRAY_SIZE = 5;
        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);

        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceEntertainmentCallback> callbacks = mock(
                RemoteCallbackList.class);
        IAudioModeServiceEntertainmentCallback callback = mock(
                IAudioModeServiceEntertainmentCallback.class);
        callbacks.register(callback);
        audioCallbackList.put(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2, callbacks);

        Whitebox.setInternalState(service, TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST,
                audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2)).thenReturn(callbacks);
        when(callbacks.beginBroadcast()).thenReturn(1);
        doThrow(NullPointerException.class).when(callbacks).finishBroadcast();
        when(callbacks.getBroadcastItem(0)).thenThrow(RemoteException.class);
        when(callbacks.getRegisteredCallbackCount()).thenReturn(1);
        mListener.doAction(AudioModeManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                TestConstants.CLIENT_ID_1, info, null);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_2508_UT_062_test_notifyAudioSourceStateListeners_Exception() {
        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);

        RemoteCallbackList<IAudioModeServiceAudioSourceStateInfoCallback> callbacks = mock(
                RemoteCallbackList.class);
        IAudioModeServiceAudioSourceStateInfoCallback callback = mock(
                IAudioModeServiceAudioSourceStateInfoCallback.class);
        callbacks.register(callback);

        Whitebox.setInternalState(service, TestConstants.ON_AUDIO_SOURCE_STATE_LISTENERS,
                callbacks);
        when(callbacks.beginBroadcast()).thenReturn(1);
        when(callbacks.getBroadcastItem(0)).thenThrow(RemoteException.class);

        List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo = new ArrayList<>();
        mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
    }

    @Test
    public void MRL_2508_UT_063_test_iAudioModeService_Exception()
            throws RemoteException {
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);

        ResponseSynchronousQueue<LastAudioInformationNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));
        LastAudioInformationNotification notification = new LastAudioInformationNotification();
        notification.setLastAudioInfo(1);

        Whitebox.setInternalState(service,
                "mLastAudioInformationNotificationQueue", mockedQueue);

        try {
            doReturn(notification).when(mockedQueue).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }

        doThrow(RemoteException.class).when(callback).onSuccess(1);
        mAudioModeService.requestLastAudio(callback);
    }

    @Test
    public void MRL_2508_UT_064_test_requestVolume_Exception()
            throws RemoteException {
        IAudioModeServiceVolumeInfoCallback callback = mock(
                IAudioModeServiceVolumeInfoCallback.class);
        ResponseSynchronousQueue<VolumeGettingResponse> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));
        Whitebox.setInternalState(service,
                "mVolumeGettingResponseQueue", mockedQueue);
        try {
            doReturn(null).when(mockedQueue).poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
        doThrow(RemoteException.class).when(callback).onFailure(
                "Timeout waiting for VolumeGettingResponse");
        mAudioModeService.requestVolume(callback);
    }

    @Test
    public void MRL_2508_UT_073_test_startInterrupt() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        IAudioModeServiceInformationCallback callback = mock(
                IAudioModeServiceInformationCallback.class);
        mAudioModeService.startInterrupt(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT,
                callback, TestConstants.CLIENT_ID_1);
        verify(mLogMock, times(1)).i(Matchers.anyInt());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.startInterrupt(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT,
                callback, TestConstants.CLIENT_ID_1);
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_2508_UT_074_test_stopInterrupt() throws RemoteException {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        IAudioModeServiceInformationCallback callback = mock(
                IAudioModeServiceInformationCallback.class);
        mAudioModeService.stopInterrupt(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT,
                callback, TestConstants.CLIENT_ID_1);
        verify(mLogMock, times(1)).i(Matchers.anyInt());

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        mAudioModeService.stopInterrupt(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT,
                callback, TestConstants.CLIENT_ID_1);
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_2508_UT_076_test_requestMuteState_Exception()
            throws RemoteException {
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);

        ResponseSynchronousQueue<MuteStateGettingResponse> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));
        Whitebox.setInternalState(service,
                "mMuteStateGettingResponseQueue", mockedQueue);
        try {
            doReturn(null).when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS,
                    TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }

        doThrow(RemoteException.class).when(callback).onFailure(anyString());
        mAudioModeService.requestMuteState(callback);
    }

    @Test
    public void MRL_2508_UT_078_test_IVehiclePowerServiceListener_Exception()
            throws RemoteException {
        ResponseSynchronousQueue<AudioModeManagerControlResponse> testAMMControlResponseQueue =
                spy(new ResponseSynchronousQueue<>(true));
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                testAMMControlResponseQueue);
        mockQueueWithResponse(TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE, null);
        try {
            doReturn(null).when(testAMMControlResponseQueue).poll(
                    anyInt(), any(TimeUnit.class));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        IVehiclePowerServiceListener.Stub listener = Whitebox.getInternalState(service,
                TestConstants.VEHICLE_POWER_SERVICE_LISTENER);
        VehiclePowerServiceManager vpsm = mock(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vpsm);
        doThrow(RemoteException.class).when(vpsm).startComplete(anyString());
        doThrow(RemoteException.class).when(vpsm).stopCompleteEfw(anyString());
        listener.onAppStart();
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21EE), any());
        listener.onAppStop();
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2099), any());
    }

    @Test
    public void MRL_2508_UT_079_test_runRequest() {
        // audioSourceId > 0 case
        AudioStateMachine machine = mock(AudioStateMachine.class);
        mockStatic(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);

        int audioSourceId = AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL;
        int requestType = RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE;
        Object parameter = new Object();
        String clientId = "";
        RequestObject requestObject = new RequestObject(1, audioSourceId, clientId);
        Mockito.doReturn(requestObject)
                .when(machine).findBySourceId(audioSourceId, clientId);

        service.runRequest(audioSourceId, requestType, parameter, clientId);

        verify(machine, times(1)).findBySourceId(audioSourceId, clientId);
        verify(machine, times(0)).findByClientId(clientId);
    }

    @Test
    public void MRL_2508_UT_079_test_runRequest2() {
        // !TextUtils.isEmpty(clientId) case
        AudioStateMachine machine = mock(AudioStateMachine.class);
        mockStatic(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);

        int audioSourceId = 0;
        int requestType = RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE;
        Object parameter = new Object();
        String clientId = "clientId";
        Mockito.doReturn(new RequestObject(1, audioSourceId, clientId))
                .when(machine).findByClientId(clientId);

        service.runRequest(audioSourceId, requestType, parameter, clientId);

        verify(machine, times(0)).findBySourceId(audioSourceId, clientId);
        verify(machine, times(1)).findByClientId(clientId);
    }

    @Test
    public void MRL_2508_UT_079_test_runRequest3() {
        // audioSourceId = 0 and clientId is empty
        AudioStateMachine machine = mock(AudioStateMachine.class);
        mockStatic(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);

        int audioSourceId = 0;
        int requestType = RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE;
        Object parameter = new Object();
        String clientId = "";
        Mockito.doReturn(new RequestObject(1, audioSourceId, clientId))
                .when(machine).findByClientId(clientId);

        service.runRequest(audioSourceId, requestType, parameter, clientId);

        verify(machine, times(0)).findBySourceId(audioSourceId, clientId);
        verify(machine, times(0)).findByClientId(clientId);
    }

    @Test
    public void MRL_2508_UT_080_test_notifyVolumeChangeListeners() throws Exception {
        // mOnVolumeChangeListeners.getBroadcastItem case changedByUser = false
        VolumeChangeNotification notification = new VolumeChangeNotification();
        notification.setReason(VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION);
        RemoteCallbackList<IAudioModeServiceVolumeNotificationCallback>
                listeners = spy(new RemoteCallbackList<>());
        IAudioModeServiceVolumeNotificationCallback callback = mock(
                IAudioModeServiceVolumeNotificationCallback.class);
        listeners.register(callback);
        Whitebox.setInternalState(service, "mOnVolumeChangeListeners", listeners);

        Whitebox.invokeMethod(service, "notifyVolumeChangeListeners", notification);

        verify(callback, times(1)).onSuccess(notification.getVolumeGroup(),
                notification.getVolumeLevel(),
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION,
                notification.getKeySenseVolumeLimitStatus());
    }

    @Test
    public void MRL_2508_UT_080_test_notifyVolumeChangeListeners2() throws Exception {
        // mOnVolumeChangeListeners.getBroadcastItem case changedByUser = false
        VolumeChangeNotification notification = new VolumeChangeNotification();
        notification.setReason(VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_HW_KEY);
        RemoteCallbackList<IAudioModeServiceVolumeNotificationCallback>
                listeners = spy(new RemoteCallbackList<>());
        IAudioModeServiceVolumeNotificationCallback callback = mock(
                IAudioModeServiceVolumeNotificationCallback.class);
        listeners.register(callback);
        Whitebox.setInternalState(service, "mOnVolumeChangeListeners", listeners);

        Whitebox.invokeMethod(service, "notifyVolumeChangeListeners", notification);

        verify(callback, times(1)).onSuccess(notification.getVolumeGroup(),
                notification.getVolumeLevel(),
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_HW_KEY,
                notification.getKeySenseVolumeLimitStatus());
    }

    @Test
    public void MRL_2508_UT_080_test_notifyVolumeChangeListeners3() throws Exception {
        // RemoteException in mOnVolumeChangeListeners.getBroadcastItem case
        VolumeChangeNotification notification = new VolumeChangeNotification();
        notification.setReason(VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_HW_KEY);
        RemoteCallbackList<IAudioModeServiceVolumeNotificationCallback>
                listeners = spy(new RemoteCallbackList<>());
        IAudioModeServiceVolumeNotificationCallback callback = mock(
                IAudioModeServiceVolumeNotificationCallback.class);
        listeners.register(callback);
        PowerMockito.doAnswer(invocation -> {
            throw new RemoteException();
        }).when(listeners).getBroadcastItem(0);
        Whitebox.setInternalState(service, "mOnVolumeChangeListeners", listeners);
        Whitebox.invokeMethod(service, "notifyVolumeChangeListeners", notification);

        verify(mLogMock, times(1)).w(anyInt(), anyObject());
        verify(callback, times(0)).onSuccess(notification.getVolumeGroup(),
                notification.getVolumeLevel(),
                VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_HW_KEY,
                notification.getKeySenseVolumeLimitStatus());
    }

    @Test
    public void MRL_2508_UT_081_test_notifyMuteStateListeners() throws Exception {
        MuteStateChangeNotification notification = new MuteStateChangeNotification();
        RemoteCallbackList<IAudioModeServiceIntegerCallback> listeners = spy(
                new RemoteCallbackList<>());
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        listeners.register(callback);
        Whitebox.setInternalState(service, "mOnMuteStateChangeListeners", listeners);

        Whitebox.invokeMethod(service, "notifyMuteStateListeners", notification);

        verify(callback, times(1)).onSuccess(notification.getMuteState());
    }

    @Test
    public void MRL_2508_UT_081_test_notifyMuteStateListeners_Exception() throws Exception {
        MuteStateChangeNotification notification = new MuteStateChangeNotification();
        RemoteCallbackList<IAudioModeServiceIntegerCallback> listeners = spy(
                new RemoteCallbackList<>());
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        listeners.register(callback);
        doThrow(RemoteException.class).when(listeners).getBroadcastItem(0);
        Whitebox.setInternalState(service, "mOnMuteStateChangeListeners", listeners);

        Whitebox.invokeMethod(service, "notifyMuteStateListeners", notification);

        verify(mLogMock, times(1)).w(anyInt(), anyObject());
    }

    @Test
    public void MRL_2508_UT_082_test_audioModeServiceBroadcastReceiver()
            throws IllegalArgumentException {
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        when(mockedIntent.getAction()).thenReturn(EXTRA_BEEP_TYPE);
        when(mockedIntent.getIntExtra(anyString(), anyInt())).thenReturn(1);
        try {
            BroadcastReceiver broadcastReceiver =
                    (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                            TestConstants.AUDIO_MODE_SERVICE_BROADCAST_RECEIVER).get(service);
            broadcastReceiver.onReceive(mockedContext, mockedIntent);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_2508_UT_083_test_audioModeServiceBroadcastReceiver()
            throws RemoteException {
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        when(mockedIntent.getAction()).thenReturn(
                TestConstants.PLAY_BEEP_PACKAGE);
        when(mockedIntent.getIntExtra(anyString(), anyInt())).thenReturn(1);

        IAudioModeService.Stub binder = mock(IAudioModeService.Stub.class);
        Whitebox.setInternalState(service, TestConstants.BINDER, binder);
        doThrow(RemoteException.class).when(binder).requestConfirmationPlayTone(anyInt());
        try {
            BroadcastReceiver broadcastReceiver =
                    (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                            TestConstants.AUDIO_MODE_SERVICE_BROADCAST_RECEIVER).get(service);
            broadcastReceiver.onReceive(mockedContext, mockedIntent);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_084_test_onAudioFocusRequest()
            throws RemoteException {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                TestConstants.TEST_PACKAGE,
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener;
        try {
            policyFocusListener = (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(
                    AudioModeService.class,
                    TestConstants.SYSTEM_FOCUS_LISTENER).get(service);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        policyFocusListener.onAudioFocusRequest(
                audioFocusEnt, AudioManager.AUDIOFOCUS_REQUEST_DELAYED);
    }

    @Test
    public void MRL_2508_UT_085_test_do3rdPartyAppAction() throws RemoteException {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                AudioModeServiceTest.class.getPackage().getName(),
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);
        try {
            Whitebox.invokeMethod(service,
                    TestConstants.DO_3RD_RARTY_ACTION, 1,
                    AudioModeManager.ACTION_WAIT, audioFocusEnt);
        } catch (Exception e) {
            throw new RemoteException();
        }

        try {
            Whitebox.invokeMethod(service,
                    TestConstants.DO_3RD_RARTY_ACTION, 1,
                    AudioModeManager.ACTION_DENY, audioFocusEnt);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_086_test_notifyRingtoneMuteStateChangeListeners() throws Exception {
        // mOnRingtoneMuteStateListeners.getBroadcastItem case changedByUser = false
        RingtoneMuteStateChangeNotification notification =
                new RingtoneMuteStateChangeNotification();
        notification.setRingtoneMuteState(RingtoneMuteStateChangeNotification.MUTE_STATE_ON);
        RemoteCallbackList<IAudioModeServiceIntegerCallback> listeners = spy(
                new RemoteCallbackList<>());
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        listeners.register(callback);
        Whitebox.setInternalState(service, "mOnRingtoneMuteStateListeners", listeners);

        Whitebox.invokeMethod(service, "notifyRingtoneMuteStateChangeListeners", notification);

        verify(callback, times(1)).onSuccess(notification.getRingtoneMuteState());
    }

    @Test
    public void MRL_2508_UT_086_test_notifyRingtoneMuteStateChangeListeners_Exception()
            throws Exception {
        // RemoteException in mOnRingtoneMuteStateListeners.getBroadcastItem case
        RingtoneMuteStateChangeNotification notification =
                new RingtoneMuteStateChangeNotification();
        notification.setRingtoneMuteState(RingtoneMuteStateChangeNotification.MUTE_STATE_ON);
        RemoteCallbackList<IAudioModeServiceIntegerCallback> listeners = spy(
                new RemoteCallbackList<>());
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        listeners.register(callback);
        PowerMockito.doAnswer(invocation -> {
            throw new RemoteException();
        }).when(listeners).getBroadcastItem(0);
        Whitebox.setInternalState(service, "mOnRingtoneMuteStateListeners", listeners);
        Whitebox.invokeMethod(service, "notifyRingtoneMuteStateChangeListeners", notification);

        verify(mLogMock, times(1)).w(anyInt(), anyObject());
        verify(callback, times(0)).onSuccess(notification.getRingtoneMuteState());
    }


    @Test
    public void MRL_2508_UT_087_test_requestRingtoneMuteStateChangeOff_Exception()
            throws RemoteException {
        IAudioModeService.Stub binder = mock(IAudioModeService.Stub.class);
        doThrow(RemoteException.class).when(binder).requestChangeRingtoneMute(0);
        Whitebox.setInternalState(service, TestConstants.BINDER, binder);

        try {
            Whitebox.invokeMethod(service, "requestRingtoneMuteStateChangeOff");
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_089_test_lastAudioProcessing()
            throws RemoteException, InterruptedException {
        AudioModeManagerControlResponse response = spy(new AudioModeManagerControlResponse());
        when(response.getAudioMode()).thenReturn(TestConstants.ILLEGAL_VALUE_1);
        mockQueueWithResponse(TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE, response);
        try {
            Whitebox.invokeMethod(service, TestConstants.LAST_AUDIO_PROCESSING);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_090_test_audioModeServiceBroadcastReceiver()
            throws RemoteException {
        Intent mockedIntent = mock(Intent.class);
        Context mockedContext = mock(Context.class);
        when(mockedIntent.getIntExtra(anyString(), anyInt())).thenReturn(1);
        try {
            BroadcastReceiver broadcastReceiver =
                    (BroadcastReceiver) Whitebox.getField(AudioModeService.class,
                            TestConstants.AUDIO_MODE_SERVICE_BROADCAST_RECEIVER).get(service);
            broadcastReceiver.onReceive(mockedContext, mockedIntent);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2508_UT_091_test_setupRoutingSettings() throws RemoteException {
        AudioManager audioManager = mock(AudioManager.class);
        try {
            PowerMockito.whenNew(AudioManager.class).withAnyArguments().thenReturn(audioManager);
            when(audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)).thenReturn(null);
            Whitebox.invokeMethod(service, TestConstants.SETUP_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_2547_004_test_IAudioModeService() {
        IAudioModeService.Stub instance = mock(IAudioModeService.Stub.class,
                Mockito.CALLS_REAL_METHODS);

        assertEquals(instance, instance.asBinder());
        assertNull(IAudioModeService.Stub.asInterface(new Binder()));
    }

    @Test
    public void MRL_3153_011_test_IAudioModeServiceEntertainmentCallback() {
        IAudioModeServiceEntertainmentCallback.Stub instance = mock(
                IAudioModeServiceEntertainmentCallback.Stub.class,
                Mockito.CALLS_REAL_METHODS);
        assertEquals(instance, instance.asBinder());
    }

    @Test
    public void MRL_3153_012_test_IAudioModeServiceInformationCallback() {
        IAudioModeServiceInformationCallback.Stub instance = mock(
                IAudioModeServiceInformationCallback.Stub.class,
                Mockito.CALLS_REAL_METHODS);
        assertEquals(instance, instance.asBinder());
    }

    @Test
    public void MRL_3153_013_test_IAudioModeServiceTACallback() {
        IAudioModeServiceTACallback.Stub instance = mock(IAudioModeServiceTACallback.Stub.class,
                Mockito.CALLS_REAL_METHODS);
        assertEquals(instance, instance.asBinder());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_014_test_sendCallbackForEntertainmentSource() throws Exception {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        IAudioModeServiceEntertainmentCallback callback = mock(
                IAudioModeServiceEntertainmentCallback.class);
        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceEntertainmentCallback> callbacks =
                new RemoteCallbackList<>();
        callbacks.register(callback);
        audioCallbackList.put(audioSourceId, callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST,
                audioCallbackList);
        when(audioCallbackList.get(audioSourceId)).thenReturn(callbacks);

        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_ENTERTAINMENT_SOURCE,
                AudioModeManager.ACTION_START, audioSourceId, "test", info);

        verify(callback, times(1))
                .dispatchAction(audioSourceId, "test", AudioModeManager.ACTION_START, info);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_015_test_sendCallbackForEntertainmentSource_ActionStop()
            throws Exception {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        IAudioModeServiceEntertainmentCallback callback = mock(
                IAudioModeServiceEntertainmentCallback.class);
        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>>
                audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceEntertainmentCallback> callbacks = new
                RemoteCallbackList<>();
        callbacks.register(callback);
        audioCallbackList.put(audioSourceId, callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST,
                audioCallbackList);

        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_ENTERTAINMENT_SOURCE,
                AudioModeManager.ACTION_STOP, audioSourceId, "test", info);

        verify(callback, times(1))
                .dispatchAction(audioSourceId, "test", AudioModeManager.ACTION_STOP, info);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_015_test_sendCallbackForEntertainmentSource_ActionResume()
            throws Exception {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        IAudioModeServiceEntertainmentCallback callback = mock(
                IAudioModeServiceEntertainmentCallback.class);
        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>>
                audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceEntertainmentCallback> callbacks = new
                RemoteCallbackList<>();
        callbacks.register(callback);
        audioCallbackList.put(audioSourceId, callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST,
                audioCallbackList);

        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_ENTERTAINMENT_SOURCE,
                AudioModeManager.ACTION_RESUME, audioSourceId, "test", info);

        verify(callback, times(1))
                .dispatchAction(audioSourceId, "test", AudioModeManager.ACTION_RESUME, info);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_016_test_sendCallbackForEntertainmentSource_Exception()
            throws RemoteException {
        final int ARRAY_SIZE = 5;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);

        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceEntertainmentCallback> callbacks = mock(
                RemoteCallbackList.class);
        IAudioModeServiceEntertainmentCallback callback = mock(
                IAudioModeServiceEntertainmentCallback.class);
        callbacks.register(callback);
        audioCallbackList.put(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2, callbacks);

        Whitebox.setInternalState(service, TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST,
                audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2)).thenReturn(callbacks);
        when(callbacks.beginBroadcast()).thenReturn(1);
        when(callbacks.getBroadcastItem(0)).thenThrow(RemoteException.class);
        when(callbacks.getRegisteredCallbackCount()).thenReturn(1);
        try {
            Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_ENTERTAINMENT_SOURCE,
                    AudioModeManager.ACTION_START,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2, "test", info);
        } catch (Exception e) {
            throw new RemoteException();
        }
        Mockito.verify(callbacks, Mockito.times(1)).finishBroadcast();
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_017_test_sendCallbackForEntertainmentSource_NullCallbacks()
            throws RemoteException {
        final int ARRAY_SIZE = 5;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceEntertainmentCallback> callbacks = mock(
                RemoteCallbackList.class);
        IAudioModeServiceEntertainmentCallback callback = mock(
                IAudioModeServiceEntertainmentCallback.class);
        callbacks.register(callback);
        audioCallbackList.put(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2, callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST,
                audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2)).thenReturn(null);
        try {
            Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_ENTERTAINMENT_SOURCE,
                    AudioModeManager.ACTION_START,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2, "test", info);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_018_test_sendCallbackForEntertainmentSource_NoCallbacks()
            throws Exception {
        final int ARRAY_SIZE = 5;
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceEntertainmentCallback> callbacks =
                new RemoteCallbackList<>();
        IAudioModeServiceEntertainmentCallback callback = mock(
                IAudioModeServiceEntertainmentCallback.class);
        audioCallbackList.put(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2, callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST,
                audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2)).thenReturn(callbacks);

        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_ENTERTAINMENT_SOURCE,
                AudioModeManager.ACTION_START, audioSourceId, "test", info);

        verify(mLogMock).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21B0));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_019_test_sendCallbackForInformationSource() throws Exception {
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        IAudioModeServiceInformationCallback callback =
                new IAudioModeServiceInformationCallback.Stub() {
                    @Override
                    public void dispatchAction(int audioSourceId, String clientId, int action,
                            AudioModeManager.ReasonInfo reasonInfo) {
                        assertEquals(audioSourceId,
                                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT);
                        assertEquals(clientId, "test");
                    }
                };
        SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceInformationCallback> callbacks =
                new RemoteCallbackList<>();
        callbacks.register(callback);
        audioCallbackList.put(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_INFORMATION_CALLBACK_LIST,
                audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT
        )).thenReturn(callbacks);
        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_INFORMATION_SOURCE,
                AudioModeManager.ACTION_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                "test", info);
        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_INFORMATION_SOURCE,
                AudioModeManager.ACTION_PAUSE,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                "test", info);
        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_INFORMATION_SOURCE,
                AudioModeManager.ACTION_RESUME,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                "test", info);
        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_INFORMATION_SOURCE,
                AudioModeManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                "test", info);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_020_test_sendCallbackForInformationSource_Exception()
            throws RemoteException {
        final int ARRAY_SIZE = 5;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceInformationCallback> callbacks = mock(
                RemoteCallbackList.class);
        IAudioModeServiceInformationCallback callback = mock(
                IAudioModeServiceInformationCallback.class);
        callbacks.register(callback);
        audioCallbackList.put(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_INFORMATION_CALLBACK_LIST,
                audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT
        )).thenReturn(callbacks);
        when(callbacks.beginBroadcast()).thenReturn(1);
        when(callbacks.getBroadcastItem(0)).thenThrow(RemoteException.class);
        when(callbacks.getRegisteredCallbackCount()).thenReturn(1);
        try {
            Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_INFORMATION_SOURCE,
                    AudioModeManager.ACTION_START,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                    "test", info);
        } catch (Exception e) {
            throw new RemoteException();
        }
        Mockito.verify(callbacks, Mockito.times(1)).finishBroadcast();
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_021_test_sendCallbackForInformationSource_EmptyCallbacks()
            throws RemoteException {
        final int ARRAY_SIZE = 5;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceInformationCallback> callbacks = mock(
                RemoteCallbackList.class);
        IAudioModeServiceInformationCallback callback = mock(
                IAudioModeServiceInformationCallback.class);
        callbacks.register(callback);
        audioCallbackList.put(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_INFORMATION_CALLBACK_LIST,
                audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT
        )).thenReturn(null);
        try {
            Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_INFORMATION_SOURCE,
                    AudioModeManager.ACTION_START,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                    "test", info);
        } catch (Exception e) {
            throw new RemoteException();
        }
        verify(mLogMock).i(eq(DLog.LOG_ID_AUDIOMODESERVICE_2188));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_022_test_sendCallbackForInformationSource_NoCallbacks()
            throws Exception {
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        IAudioModeServiceInformationCallback callback =
                new IAudioModeServiceInformationCallback.Stub() {
                    @Override
                    public void dispatchAction(int audioSourceId, String clientId, int action,
                            AudioModeManager.ReasonInfo reasonInfo) {
                        assertEquals(audioSourceId,
                                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT);
                        assertEquals(clientId, "test");
                    }
                };
        SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceInformationCallback> callbacks =
                new RemoteCallbackList<>();

        audioCallbackList.put(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_INFORMATION_CALLBACK_LIST,
                audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT
        )).thenReturn(callbacks);

        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_INFORMATION_SOURCE,
                AudioModeManager.ACTION_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                "test", info);
        verify(mLogMock).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21B1));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_023_test_sendCallbackForTASource() throws Exception {
        final int ARRAY_SIZE = 5;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        IAudioModeServiceTACallback callback = new IAudioModeServiceTACallback.Stub() {
            @Override
            public void dispatchAction(int audioSourceId, String clientId, int action,
                    AudioModeManager.ReasonInfo reasonInfo) {
                assertEquals(audioSourceId,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM);
                assertEquals(clientId, "test");
            }
        };
        SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceTACallback> callbacks = new RemoteCallbackList<>();
        callbacks.register(callback);
        audioCallbackList.put(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_TA_CALLBACK_LIST, audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM)).thenReturn(
                callbacks);

        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_TA_SOURCE,
                AudioModeManager.ACTION_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, "test", info);
        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_TA_SOURCE,
                AudioModeManager.ACTION_PAUSE,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, "test", info);
        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_TA_SOURCE,
                AudioModeManager.ACTION_RESUME,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, "test", info);
        Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_TA_SOURCE,
                AudioModeManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, "test", info);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_024_test_sendCallbackForTASource_Exception() throws RemoteException {
        final int ARRAY_SIZE = 5;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceTACallback> callbacks = mock(RemoteCallbackList.class);
        IAudioModeServiceTACallback callback = mock(IAudioModeServiceTACallback.class);
        callbacks.register(callback);
        audioCallbackList.put(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_TA_CALLBACK_LIST, audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM
        )).thenReturn(callbacks);
        when(callbacks.beginBroadcast()).thenReturn(1);
        when(callbacks.getBroadcastItem(0)).thenThrow(RemoteException.class);
        when(callbacks.getRegisteredCallbackCount()).thenReturn(1);
        try {
            Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_TA_SOURCE,
                    AudioModeManager.ACTION_START,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, "test", info);
        } catch (Exception e) {
            throw new RemoteException();
        }
        Mockito.verify(callbacks, Mockito.times(1)).finishBroadcast();
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_025_test_sendCallbackForTASource_NullCallbacks()
            throws RemoteException {
        final int ARRAY_SIZE = 5;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceTACallback> callbacks = mock(RemoteCallbackList.class);
        IAudioModeServiceTACallback callback = mock(IAudioModeServiceTACallback.class);
        callbacks.register(callback);
        audioCallbackList.put(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_TA_CALLBACK_LIST, audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM
        )).thenReturn(null);
        try {
            Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_TA_SOURCE,
                    AudioModeManager.ACTION_START,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, "test", info);
        } catch (Exception e) {
            throw new RemoteException();
        }
        verify(mLogMock).i(eq(DLog.LOG_ID_AUDIOMODESERVICE_2190));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_3153_UT_026_test_sendCallbackForTASource_NoCallbacks()
            throws RemoteException {
        final int ARRAY_SIZE = 5;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>> audioCallbackList =
                spy(new SparseArray<>());
        RemoteCallbackList<IAudioModeServiceTACallback> callbacks = new RemoteCallbackList<>();
        IAudioModeServiceTACallback callback = mock(IAudioModeServiceTACallback.class);

        audioCallbackList.put(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, callbacks);
        Whitebox.setInternalState(service, TestConstants.AUDIO_TA_CALLBACK_LIST, audioCallbackList);
        when(audioCallbackList.get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM
        )).thenReturn(callbacks);
        try {
            Whitebox.invokeMethod(service, TestConstants.SEND_CALLBACK_FOR_TA_SOURCE,
                    AudioModeManager.ACTION_START,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, "test", info);
        } catch (Exception e) {
            throw new RemoteException();
        }
        verify(mLogMock).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21B2));
    }

    @Test
    public void MRL_3397_01_notifyAudioModeState() throws RemoteException {
        AudioModeStateNotification commandAudioModeOn = new AudioModeStateNotification();
        commandAudioModeOn.setAudioMode(AudioModeStateNotification.AUDIO_MODE_ON);
        commandAudioModeOn.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        AudioModeStateNotification commandAudioModeOff = new AudioModeStateNotification();
        commandAudioModeOff.setAudioMode(AudioModeStateNotification.AUDIO_MODE_OFF);
        commandAudioModeOff.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        AudioModeStateNotification commandAudioModeOnExceptEntertainment =
                new AudioModeStateNotification();
        commandAudioModeOnExceptEntertainment.setAudioMode(
                AudioModeStateNotification.AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT);
        commandAudioModeOnExceptEntertainment.setSequenceNumber(1);
        try {
            Whitebox.invokeMethod(service, TestConstants.NOTIFY_AUDIO_MODE_STATE,
                    commandAudioModeOn);
            Whitebox.invokeMethod(service, TestConstants.NOTIFY_AUDIO_MODE_STATE,
                    commandAudioModeOff);
            Whitebox.invokeMethod(service, TestConstants.NOTIFY_AUDIO_MODE_STATE,
                    commandAudioModeOnExceptEntertainment);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_4395_01_requestAudioSettingFromVCPU() throws Exception {
        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        ResponseSynchronousQueue<AudioSettingNotification> mockedQueue =
                spy(new ResponseSynchronousQueue<>(true));
        Whitebox.setInternalState(service, TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE,
                mockedQueue);

        doThrow(new InterruptedException()).when(mockedQueue).poll(
                AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        assertFalse(Whitebox.invokeMethod(service, "requestAudioSettingFromVCPU"));
    }

    /**
     * Tests requestAudioSettingFromVCPU() with stopped service while method is running
     */
    @Test
    public void MRL_9608_UT_02_notStartedServiceRequestAudioSettingFromVCPU() throws Exception {
        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        ResponseSynchronousQueue<AudioSettingNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));
        doAnswer((InvocationOnMock invocation) -> {
            throw new InterruptedException();
        }).when(mockedQueue).poll(anyInt(), any(TimeUnit.class));

        Whitebox.setInternalState(service, "mAudioSettingNotificationQueue", mockedQueue);

        assertFalse(Whitebox.invokeMethod(service, "requestAudioSettingFromVCPU"));

        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        doAnswer((InvocationOnMock invocation) -> new AudioSettingNotification())
                .when(mockedQueue).poll(anyInt(), any(TimeUnit.class));

        Whitebox.setInternalState(service, "mAudioSettingNotificationQueue", mockedQueue);

        assertTrue(Whitebox.invokeMethod(service, "requestAudioSettingFromVCPU"));
    }

    @Test
    public void MRL_4395_01_readAudioSettingsFromNotification() throws Exception {
        AudioSettingNotification notification = new AudioSettingNotification();
        notification.setFaderLevel(AudioSettingNotification.FADE_LEVEL_NONE);
        notification.setBalanceLevel(AudioSettingNotification.BALANCE_LEVEL_NONE);
        notification.setBassLevel(AudioSettingNotification.BASS_LEVEL_NONE);
        notification.setMidLevel(AudioSettingNotification.MID_LEVEL_NONE);
        notification.setTrebleLevel(AudioSettingNotification.TREBLE_LEVEL_NONE);
        notification.setSpeedControlVolume(AudioSettingNotification.SPEED_CONTROL_VOLUME_NONE);
        notification.setLoudness(AudioSettingNotification.LOUDNESS_NONE);
        notification.setSurroundSound(AudioSettingNotification.SURROUND_SOUND_NONE);
        notification.setAuxVolumeOffset(AudioSettingNotification.AUX_ABSENT);

        Whitebox.invokeMethod(service, "readAudioSettingsFromNotification", notification);
        AudioModeManager.AudioSettings settings
                = Whitebox.getInternalState(service, TestConstants.AUDIO_SETTINGS);
        assertTrue(settings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_FADE));
        assertTrue(settings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_BALANCE));
        assertTrue(settings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_BASS));
        assertTrue(settings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_MID));
        assertTrue(settings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_TREBLE));
        assertTrue(settings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME));
        assertTrue(settings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED));
        assertTrue(settings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED));
        assertTrue(settings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET));
    }

    @Test
    public void MRL_5645_UT_test_requestAlertPlayStop() throws Exception {
        Whitebox.invokeMethod(service, TestConstants.REQUEST_ALERT_PLAY_STOP);
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_5645_UT_test_notifyAudioModeState() {
        final int INVOCATIONS = 1;
        AudioModeStateNotification command =
                PowerMockito.mock(AudioModeStateNotification.class);
        Mockito.doReturn(TestConstants.ILLEGAL_VALUE_1).when(command).getAudioMode();

        try {
            Whitebox.invokeMethod(service, TestConstants.NOTIFY_AUDIO_MODE_STATE, command);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Mockito.verify(command, times(INVOCATIONS)).getAudioMode();
    }

    @Test
    public void MRL_5645_UT_test_01_onPlayAlertResponse() {
        final int INVOCATIONS = 1;
        EntertainmentAndInformationAlertsPlayResponse response =
                PowerMockito.mock(EntertainmentAndInformationAlertsPlayResponse.class);
        Mockito.doReturn(EntertainmentAndInformationAlertsPlayResponse.RESULT_ACCEPT).when(
                response).getResult();
        try {
            Whitebox.invokeMethod(service, TestConstants.ON_PLAY_ALERT_RESPONSE, response,
                    TestConstants.CLIENT_ID_1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Mockito.verify(response, times(INVOCATIONS)).getResult();
    }

    @Test
    public void MRL_5645_UT_test_02_onPlayAlertResponse() {
        EntertainmentAndInformationAlertsPlayResponse response =
                PowerMockito.mock(EntertainmentAndInformationAlertsPlayResponse.class);
        Mockito.doReturn(TestConstants.ILLEGAL_VALUE_1).when(response).getResult();
        try {
            Whitebox.invokeMethod(service, TestConstants.ON_PLAY_ALERT_RESPONSE, response,
                    TestConstants.CLIENT_ID_1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        verify(mLogMock, times(1)).w(DLog.LOG_ID_AUDIOMODESERVICE_21E9,
                response.getResult());
    }

    /**
     * Tests case when getPattern returns illegal value
     */
    @Test(expected = IllegalArgumentException.class)
    public void MRL_5645_UT_test_routeForUsage() throws RemoteException {
        // we need a mock of a service to substitute our value
        service = PowerMockito.spy(service);
        try {
            PowerMockito.doReturn(TestConstants.ILLEGAL_VALUE_1).when(service, "getPattern");
            Whitebox.invokeMethod(service, "routeForUsage", TestConstants.ILLEGAL_VALUE_1);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
    }

    /**
     * Tests case when there is an active 3rd party source
     */
    @Test
    public void MRL_5645_UT_01_test_getAudioFocusLoss() throws RemoteException {
        final int INVOCATIONS = 1;

        RequestObject reqObj = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION,
                TestConstants.CLIENT_ID_1);

        int result;
        AudioStateMachine machine = mock(AudioStateMachine.class);
        Mockito.doReturn(reqObj).when(machine).findActive3rdPartySource();
        mockStatic(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);
        try {
            result = Whitebox.invokeMethod(service, TestConstants.GET_AUDIO_FOCUS_LOSS);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        verify(machine, times(INVOCATIONS)).findActive3rdPartySource();
        Assert.assertEquals(AudioSourceIdConstants.AUDIO_SOURCE_OFF, result);
    }

    /**
     * Tests case when there is no active 3rd party sources
     */
    @Test
    public void MRL_5645_UT_02_test_getAudioFocusLoss() throws RemoteException {
        final int INVOCATIONS = 1;

        int result;
        AudioStateMachine machine = mock(AudioStateMachine.class);
        Mockito.doReturn(null).when(machine).findActive3rdPartySource();
        mockStatic(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);
        try {
            result = Whitebox.invokeMethod(service, TestConstants.GET_AUDIO_FOCUS_LOSS);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        verify(machine, times(INVOCATIONS)).findActive3rdPartySource();
        Assert.assertEquals(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT, result);
    }

    @Test
    public void MRL_5645_UT_test_01_lastAudioProcessing() throws RemoteException {
        final int INVOCATIONS = 1;
        ResponseSynchronousQueue<AudioModeManagerControlResponse> queue =
                spy(new ResponseSynchronousQueue<>(true));
        AudioModeManagerControlResponse response = new AudioModeManagerControlResponse();
        response.setAudioMode(AudioModeManagerControlResponse.AUDIO_MODE_OFF);
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                queue);

        AudioStateMachine machine = mock(AudioStateMachine.class);
        mockStatic(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);
        try {
            Mockito.doReturn(response).when(
                    queue).poll(anyInt(), any(TimeUnit.class));
            Whitebox.invokeMethod(service, TestConstants.LAST_AUDIO_PROCESSING);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        verify(machine, times(INVOCATIONS)).requestAudioModeOff();
    }

    @Test
    public void MRL_5645_UT_test_02_lastAudioProcessing() throws RemoteException {
        final int INVOCATIONS = 1;
        ResponseSynchronousQueue<AudioModeManagerControlResponse> queue =
                spy(new ResponseSynchronousQueue<>(true));
        AudioModeManagerControlResponse response = new AudioModeManagerControlResponse();
        response.setAudioMode(AudioModeManagerControlResponse.AUDIO_MODE_ON);
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                queue);

        AudioStateMachine machine = mock(AudioStateMachine.class);
        mockStatic(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);
        try {
            Mockito.doReturn(response).when(
                    queue).poll(anyInt(), any(TimeUnit.class));
            Whitebox.invokeMethod(service, TestConstants.LAST_AUDIO_PROCESSING);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        verify(machine, times(INVOCATIONS)).requestAudioModeOn();
    }

    @Test
    public void MRL_5645_UT_test_03_lastAudioProcessing() throws RemoteException {
        final int INVOCATIONS = 1;
        ResponseSynchronousQueue<AudioModeManagerControlResponse> queue =
                spy(new ResponseSynchronousQueue<>(true));
        AudioModeManagerControlResponse response = new AudioModeManagerControlResponse();
        response.setAudioMode(AudioModeManagerControlResponse.AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT);
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                queue);

        AudioStateMachine machine = mock(AudioStateMachine.class);
        mockStatic(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);
        try {
            Mockito.doReturn(response).when(
                    queue).poll(anyInt(), any(TimeUnit.class));
            Whitebox.invokeMethod(service, TestConstants.LAST_AUDIO_PROCESSING);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        verify(machine, times(INVOCATIONS)).requestAudioModeOnNotStartEntertainment();
    }

    @Test
    public void MRL_5645_UT_test_04_lastAudioProcessing() throws RemoteException {
        // Unknown AudioMode
        final int INCORRECT_AUDIO_MODE = 3;
        ResponseSynchronousQueue<AudioModeManagerControlResponse> queue =
                spy(new ResponseSynchronousQueue<>(true));
        AudioModeManagerControlResponse response = mock(AudioModeManagerControlResponse.class);
        when(response.getAudioMode()).thenReturn(INCORRECT_AUDIO_MODE);

        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                queue);

        try {
            Mockito.doReturn(response).when(
                    queue).poll(anyInt(), any(TimeUnit.class));
            Whitebox.invokeMethod(service, TestConstants.LAST_AUDIO_PROCESSING);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        verify(mLogMock, times(1)).w(DLog.LOG_ID_AUDIOMODESERVICE_2024,
                INCORRECT_AUDIO_MODE);
    }

    @Test
    public void MRL_5645_UT_test_05_lastAudioProcessing() throws Exception {
        // AMM stopped route
        Whitebox.setInternalState(service, "isAudioModeManagerStopping", new AtomicBoolean(true));
        ResponseSynchronousQueue<AudioModeManagerControlResponse> queue =
                spy(new ResponseSynchronousQueue<>(true));
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                queue);

        Whitebox.invokeMethod(service, TestConstants.LAST_AUDIO_PROCESSING);

        verify(queue, never()).poll(anyInt(), any(TimeUnit.class));
    }

    @Test
    public void MRL_5645_UT_test_01_requestAudioSetting() throws RemoteException {
        final int INVOCATIONS = 1;

        // AMM started state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);

        AudioModeManager.AudioSettings settings = new AudioModeManager.AudioSettings();
        Whitebox.setInternalState(service, TestConstants.AUDIO_SETTINGS, settings);

        IAudioModeServiceAudioSettingsCallback callback = PowerMockito.spy(
                new IAudioModeServiceAudioSettingsCallback() {
                    @Override
                    public void onSuccess(AudioModeManager.AudioSettings audioSettings)
                            throws RemoteException {
                        Assert.assertEquals(settings, audioSettings);
                        throw new RemoteException();
                    }

                    @Override
                    public void onFailure(String msg) {
                        fail(msg);
                    }
                });
        try {
            Whitebox.invokeMethod(mAudioModeService, "requestAudioSetting",
                    callback);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        Mockito.verify(callback, Mockito.times(INVOCATIONS)).onSuccess(Matchers.any());
    }

    @Test
    public void MRL_5645_UT_test_02_requestAudioSetting()
            throws RemoteException {
        final int INVOCATIONS = 1;

        ResponseSynchronousQueue<AudioSettingNotification> queue =
                spy(new ResponseSynchronousQueue<>(true));
        try {
            doReturn(null).when(
                    queue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
        AudioModeManager.AudioSettings settings = null;
        Whitebox.setInternalState(service, TestConstants.AUDIO_SETTINGS, settings);
        Whitebox.setInternalState(service, TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE, queue);

        IAudioModeServiceAudioSettingsCallback callback = PowerMockito.spy(
                new IAudioModeServiceAudioSettingsCallback() {
                    @Override
                    public void onSuccess(AudioModeManager.AudioSettings audioSettings) {
                        fail();
                    }

                    @Override
                    public void onFailure(String msg) {
                        // ok case
                    }
                });
        try {
            Whitebox.invokeMethod(mAudioModeService, "requestAudioSetting",
                    callback);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        Mockito.verify(callback, Mockito.times(INVOCATIONS)).onFailure(Matchers.anyString());
    }

    @Test
    public void MRL_5645_UT_test_01_onAudioFocusAbandon() {
        AudioFocusInfo info = new AudioFocusInfo(new AudioAttributes.Builder().build(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1, TestConstants.CLIENT_ID_1,
                TestConstants.TEST_PACKAGE_ILLEGAL, TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                TestConstants.STANDARD_SEQUENCE_NUMBER_1, TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);

        try {
            AudioPolicy.AudioPolicyFocusListener policyFocusListener =
                    (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(AudioModeService.class,
                            TestConstants.SYSTEM_FOCUS_LISTENER).get(service);
            policyFocusListener.onAudioFocusAbandon(info);
        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_5645_UT_test_02_onAudioFocusAbandon() {
        try {
            AudioPolicy.AudioPolicyFocusListener policyFocusListener =
                    (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(AudioModeService.class,
                            TestConstants.SYSTEM_FOCUS_LISTENER).get(service);
            policyFocusListener.onAudioFocusAbandon(null);
        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_5645_UT_test_abandonAudioFocus() throws RemoteException {
        AudioFocusInfo info = new AudioFocusInfo(new AudioAttributes.Builder().build(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1, TestConstants.CLIENT_ID_1,
                TestConstants.TEST_PACKAGE_ILLEGAL, TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                TestConstants.STANDARD_SEQUENCE_NUMBER_1, TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);

        PowerMockito.mockStatic(AudioStateMachine.class);
        AudioStateMachine machine = mock(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);
        Mockito.doReturn(null).when(machine).findByClientId(Matchers.anyString());

        try {
            Whitebox.invokeMethod(service, TestConstants.ABANDON_AUDIO_FOCUS, info);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_5645_UT_01_test_doAction() {
        ResponseSynchronousQueue<EntertainmentAndInformationAlertsPlayResponse> mAlarmGettingResponseQueue
                = mock(ResponseSynchronousQueue.class);
        try {
            doReturn(null).when(mAlarmGettingResponseQueue).poll(VCPU_TIMEOUT_SECONDS,
                    TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        Whitebox.setInternalState(service, "mAlarmGettingResponseQueue",
                mAlarmGettingResponseQueue);

        AudioModeConnector.IAudioStatus callback = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);
        callback.doAction(AudioModeManager.ACTION_START, AudioSourceIdConstants.AUDIO_SOURCE_ALERT,
                TestConstants.CLIENT_ID_1, new AudioModeManager.ReasonInfo(),
                EntertainmentAndInformationAlertsPlayResponse.ALERT_TYPE_ALERT1);
        try {
            verifyPrivate(service, timeout(1000)).invoke(TestConstants.PLAY_ALERT_METHOD,
                    EntertainmentAndInformationAlertsPlayResponse.ALERT_TYPE_ALERT1,
                    TestConstants.CLIENT_ID_1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void MRL_5645_UT_01_test_doAction_stop() {
        AudioModeConnector.IAudioStatus callback = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);
        callback.doAction(AudioModeManager.ACTION_STOP, AudioSourceIdConstants.AUDIO_SOURCE_ALERT,
                TestConstants.CLIENT_ID_1, new AudioModeManager.ReasonInfo(),
                EntertainmentAndInformationAlertsPlayResponse.ALERT_TYPE_ALERT1);
        verify(mLogMock,times(0)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21E3));
    }

    /**
     * Tests case when doAction should play confirmation tone
     */
    @Test
    public void MRL_5645_UT_02_test_doAction() {
        ResponseSynchronousQueue<ConfirmationTonesPlayResponse> mConfirmationToneStateGettingResponseQueue
                = mock(ResponseSynchronousQueue.class);
        try {
            doReturn(null).when(mConfirmationToneStateGettingResponseQueue).poll(
                    VCPU_TIMEOUT_SECONDS,
                    TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        Whitebox.setInternalState(service, "mConfirmationToneStateGettingResponseQueue",
                mConfirmationToneStateGettingResponseQueue);
        AudioModeConnector.IAudioStatus callback =
                Whitebox.getInternalState(service, TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);

        callback.doAction(AudioModeManager.ACTION_START,
                AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION,
                TestConstants.CLIENT_ID_1, new AudioModeManager.ReasonInfo(),
                AudioModeService.CONFIRMATION_PLAY_TONES_TYPE_CONF1);
    }

    /**
     * Tests case when action doesn't equal ACTION_START
     * for ALERT branch
     */
    @Test
    public void MRL_5645_UT_03_test_doAction() {
        AudioModeConnector.IAudioStatus callback =
                Whitebox.getInternalState(service, TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);

        callback.doAction(TestConstants.ILLEGAL_VALUE_1,
                AudioSourceIdConstants.AUDIO_SOURCE_ALERT,
                TestConstants.CLIENT_ID_1, new AudioModeManager.ReasonInfo(),
                AudioModeService.CONFIRMATION_PLAY_TONES_TYPE_CONF1);
    }

    /**
     * Tests case when action doesn't equal ACTION_START
     * for CONFIRAMTION_TONE branch
     */
    @Test
    public void MRL_5645_UT_04_test_doAction() {
        AudioModeConnector.IAudioStatus callback =
                Whitebox.getInternalState(service, TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);

        callback.doAction(TestConstants.ILLEGAL_VALUE_1,
                AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION,
                TestConstants.CLIENT_ID_1, new AudioModeManager.ReasonInfo(),
                AudioModeService.CONFIRMATION_PLAY_TONES_TYPE_CONF1);
    }

    @Test
    public void MRL_5645_UT_02_test_onReceiveCmd() throws RemoteException {
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE;
        command.data = new byte[]{
                AudioModeManagerControlResponse.AUDIO_MODE_ON,
                0x00,
                0x00,
                0x00,
                0x00,
                0x00,
                AbstractVolumeGroupCommand.VOLUME_GROUP_ENTERTAINMENT,
                AudioModeManagerControlResponse.AUDIO_MODE_OFF,
                AudioSourceIdConstants.AUDIO_SOURCE_ALERT,
                AudioModeManagerControlResponse.SIGNAL_SOURCE_STATUS_ACTIVE
        };

        ResponseSynchronousQueue<AudioModeManagerControlResponse> queue =
                PowerMockito.spy(new ResponseSynchronousQueue<>(true));
        doReturn(true).when(queue).offer(Matchers.any());
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                queue);

        ICpuComServiceListener listener = Whitebox.getInternalState(service,
                TestConstants.CPU_COM_SERVICE_LISTENER);
        listener.onReceiveCmd(command);
    }

    /**
     * Tests case when there are some active sources
     */
    @Test
    public void MRL_5645_UT_01_test_notifyAudioSourceStateListeners() throws RemoteException {
        RequestObject obj = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                TestConstants.CLIENT_ID_1);
        obj.setSourceChanged(true);

        LinkedList<RequestObject> list = new LinkedList<>();
        list.add(obj);

        AudioStateMachine machine = Mockito.mock(AudioStateMachine.class);
        PowerMockito.mockStatic(AudioStateMachine.class);
        Mockito.when(AudioStateMachine.getInstance()).thenReturn(machine);
        Mockito.doReturn(list).when(machine).gettingRequest();

        IAudioModeServiceAudioSourceStateInfoCallback callback = mock(
                IAudioModeServiceAudioSourceStateInfoCallback.class);
        RemoteCallbackList<IAudioModeServiceAudioSourceStateInfoCallback> tmpCallback =
                PowerMockito.spy(new RemoteCallbackList<>());
        tmpCallback.register(callback);
        Whitebox.setInternalState(service, TestConstants.ON_AUDIO_SOURCE_STATE_LISTENERS,
                tmpCallback);

        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);

        List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo sourceStateInfo = new AudioModeManager
                .AudioSourceStateInfo();
        sourceStateInfo.audioSourceId = obj.getAudioSourceId();
        sourceStateInfo.priorityType = AudioSourceIdUtil.getPriorityTypeForId(
                sourceStateInfo.audioSourceId);
        sourceStateInfo.audioSourceType = AudioSourceIdUtil.audioSourceTypeById(
                sourceStateInfo.audioSourceId);
        sourceStateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        sourceStateInfo.reason = obj.getReason();
        audioSourceStateInfo.add(sourceStateInfo);
        mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);

        Mockito.verify(tmpCallback, Mockito.times(1)).beginBroadcast();
        Mockito.verify(callback, Mockito.times(1)).onSuccess(
                Matchers.anyListOf(AudioModeManager.AudioSourceStateInfo.class));
        Mockito.verify(tmpCallback, Mockito.times(1)).finishBroadcast();
    }

    /**
     * Tests case when there are some active sources and onSuccess throws an exception
     */
    @Test
    public void MRL_5645_UT_02_test_notifyAudioSourceStateListeners() throws RemoteException {
        RequestObject obj = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                TestConstants.CLIENT_ID_1);
        obj.setSourceChanged(true);

        LinkedList<RequestObject> list = new LinkedList<>();
        list.add(obj);

        AudioStateMachine machine = Mockito.mock(AudioStateMachine.class);
        PowerMockito.mockStatic(AudioStateMachine.class);
        Mockito.when(AudioStateMachine.getInstance()).thenReturn(machine);
        Mockito.doReturn(list).when(machine).gettingRequest();

        IAudioModeServiceAudioSourceStateInfoCallback callback = PowerMockito.spy(
                new IAudioModeServiceAudioSourceStateInfoCallback.Stub() {
                    @Override
                    public void onSuccess(List<AudioModeManager.AudioSourceStateInfo> stateInfo)
                            throws RemoteException {
                        throw new RemoteException();
                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        fail();
                    }
                });
        RemoteCallbackList<IAudioModeServiceAudioSourceStateInfoCallback> tmpCallback =
                PowerMockito.spy(new RemoteCallbackList<>());
        tmpCallback.register(callback);
        Whitebox.setInternalState(service, TestConstants.ON_AUDIO_SOURCE_STATE_LISTENERS,
                tmpCallback);

        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);

        List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo sourceStateInfo = new AudioModeManager
                .AudioSourceStateInfo();
        sourceStateInfo.audioSourceId = obj.getAudioSourceId();
        sourceStateInfo.priorityType = AudioSourceIdUtil.getPriorityTypeForId(
                sourceStateInfo.audioSourceId);
        sourceStateInfo.audioSourceType = AudioSourceIdUtil.audioSourceTypeById(
                sourceStateInfo.audioSourceId);
        sourceStateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        sourceStateInfo.reason = obj.getReason();
        audioSourceStateInfo.add(sourceStateInfo);
        mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);

        Mockito.verify(tmpCallback, Mockito.times(1)).beginBroadcast();
        Mockito.verify(callback, Mockito.times(1)).onSuccess(
                Matchers.anyListOf(AudioModeManager.AudioSourceStateInfo.class));
        Mockito.verify(tmpCallback, Mockito.times(1)).finishBroadcast();
    }

    /**
     * Tests case when VCPU hasn't granted AudioSettings
     * Expected no exceptions
     */
    @Test
    public void MRL_5645_UT_01_test_onStartCommand() {
        int result;

        PowerMockito.mockStatic(ExtSrvManager.class);
        Intent mockedIntent = mock(Intent.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);

        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);
        when(mockedESM.getService(
                Const.VEHICLE_POWER_SERVICE))
                .thenReturn(new Binder());
        when(mockedESM.getService(
                Const.CPU_COM_SERVICE))
                .thenReturn(new Binder());
        when(CpuComManager.getInstance()).thenReturn(new CpuComManager());
        ResponseSynchronousQueue<AudioSettingNotification> mockedQueue = spy(
                new ResponseSynchronousQueue<>(true));
        Whitebox.setInternalState(service, TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE,
                mockedQueue);
        try {
            Mockito.doReturn(null).when(mockedQueue).poll(VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }

        service.onCreate();
        result = service.onStartCommand(mockedIntent, 0, 0);
        service.onDestroy();

        Assert.assertEquals(Service.START_STICKY, result);
    }

    @Test
    public void MRL_5645_UT_01_subscribeToVCpuResponses() throws RemoteException {
        Mockito.doAnswer((InvocationOnMock invocation) -> {
            ICpuComServiceErrorListener.Stub stub =
                    (ICpuComServiceErrorListener.Stub) invocation.getArguments()[0];
            CpuCommand command = new CpuCommand();
            command.cmd = VCpuCommands.CMD_AUDIO;
            command.subCmd = VCpuCommands.SUBCMD_AUDIO_MUTE_CONTROL_REQUEST;
            command.data = new byte[0];
            stub.onError(TestConstants.ILLEGAL_VALUE_1, command);
            return null;
        }).when(mCpuComManager).subscribeErrorCB(Matchers.any());

        try {
            Whitebox.invokeMethod(service, TestConstants.SUBSCRIBE_TO_VCPU_RESPONSES);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_5645_UT_03_test_onStartCommand_NullIntent() {
        int result;

        PowerMockito.mockStatic(ExtSrvManager.class);
        Intent mockedIntent = mock(Intent.class);
        Bundle mockedBundle = mock(Bundle.class);
        ExtSrvManager mockedESM = mock(ExtSrvManager.class);

        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        when(ExtSrvManager.getInstance()).thenReturn(mockedESM);
        when(mockedESM.getService(
                Const.VEHICLE_POWER_SERVICE))
                .thenReturn(new Binder());
        when(mockedESM.getService(
                Const.CPU_COM_SERVICE))
                .thenReturn(new Binder());
        when(CpuComManager.getInstance()).thenReturn(new CpuComManager());
        ResponseSynchronousQueue<AudioSettingNotification> mockedQueue =
                spy(new ResponseSynchronousQueue<>(true));
        Whitebox.setInternalState(service, TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE,
                mockedQueue);
        try {
            Mockito.doReturn(null).when(mockedQueue).poll(VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }

        service.onCreate();
        result = service.onStartCommand(null, 0, 0);
        service.onDestroy();

        Assert.assertEquals(Service.START_STICKY, result);
    }

    /**
     * Tests requestVolume() with not started service
     */
    @Test
    public void MRL_9608_UT_01_notStartedServiceRequestVolume() throws RemoteException {
        IAudioModeServiceVolumeInfoCallback callback
                = mock(IAudioModeServiceVolumeInfoCallback.class);
        mAudioModeService.requestVolume(callback);
        verify(callback, times(1)).onFailure(anyString());
    }

    /**
     * Covers requestVolume() with not started service and exception on callback.onFailure()
     */
    @Test
    public void MRL_9608_UT_02_notStartedServiceRequestVolume() throws RemoteException {

        IAudioModeServiceVolumeInfoCallback callback
                = mock(IAudioModeServiceVolumeInfoCallback.class);
        doThrow(new RemoteException()).when(callback).onFailure(anyString());

        mAudioModeService.requestVolume(callback);
    }

    /**
     * Tests requestVolume() with stopped service while method is running
     */
    @Test
    public void MRL_9608_UT_03_notStartedServiceRequestVolume()
            throws RemoteException, InterruptedException {

        ResponseSynchronousQueue<AudioSettingNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));
        doAnswer((InvocationOnMock invocation) -> {
            throw new InterruptedException();
        }).when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(service, "mVolumeGettingResponseQueue", mockedQueue);

        IAudioModeServiceVolumeInfoCallback callback
                = mock(IAudioModeServiceVolumeInfoCallback.class);

        mAudioModeService.requestVolume(callback);
        verify(callback, times(1)).onFailure(anyString());
    }

    /**
     * Tests requestLastAudio() with not started service
     */
    @Test
    public void MRL_9608_UT_01_notStartedServiceRequestLastAudio() throws RemoteException {
        IAudioModeServiceIntegerCallback callback
                = mock(IAudioModeServiceIntegerCallback.class);
        mAudioModeService.requestLastAudio(callback);
        verify(callback, times(1)).onFailure(anyString());
    }

    /**
     * Covers requestLastAudio() with not started service and exception on callback.onFailure()
     */
    @Test
    public void MRL_9608_UT_02_notStartedServiceRequestLastAudio() throws RemoteException {

        IAudioModeServiceIntegerCallback callback
                = mock(IAudioModeServiceIntegerCallback.class);
        doThrow(new RemoteException()).when(callback).onFailure(anyString());

        mAudioModeService.requestLastAudio(callback);
    }

    /**
     * Tests requestLastAudio() with stopped service while method is running
     */
    @Test
    public void MRL_9608_UT_03_notStartedServiceRequestLastAudio()
            throws RemoteException, InterruptedException {

        ResponseSynchronousQueue<AudioSettingNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));
        doAnswer((InvocationOnMock invocation) -> {
            throw new InterruptedException();
        }).when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(service, "mLastAudioInformationNotificationQueue", mockedQueue);

        IAudioModeServiceIntegerCallback callback
                = mock(IAudioModeServiceIntegerCallback.class);

        mAudioModeService.requestLastAudio(callback);
        verify(callback, times(1)).onFailure(anyString());
    }

    /**
     * Tests requestMuteState() with not started service
     */
    @Test
    public void MRL_9608_UT_01_notStartedServiceRequestMuteState() throws RemoteException {
        IAudioModeServiceIntegerCallback callback
                = mock(IAudioModeServiceIntegerCallback.class);
        mAudioModeService.requestMuteState(callback);
        verify(callback, times(1)).onFailure(anyString());
    }

    /**
     * Covers requestMuteState() with not started service and exception on callback.onFailure()
     */
    @Test
    public void MRL_9608_UT_02_notStartedServiceRequestMuteState() throws RemoteException {

        IAudioModeServiceIntegerCallback callback
                = mock(IAudioModeServiceIntegerCallback.class);
        doThrow(new RemoteException()).when(callback).onFailure(anyString());

        mAudioModeService.requestMuteState(callback);
    }

    /**
     * Tests requestMuteState() with stopped service while method is running
     */
    @Test
    public void MRL_9608_UT_03_notStartedServiceRequestMuteState()
            throws RemoteException, InterruptedException {

        ResponseSynchronousQueue<AudioSettingNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));
        doAnswer((InvocationOnMock invocation) -> {
            throw new InterruptedException();
        }).when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(service, "mMuteStateGettingResponseQueue", mockedQueue);

        IAudioModeServiceIntegerCallback callback
                = mock(IAudioModeServiceIntegerCallback.class);

        mAudioModeService.requestMuteState(callback);
        verify(callback, times(1)).onFailure(anyString());
    }

    /**
     * Tests requestChangeAudioSettings() with not started service
     */
    @Test
    public void MRL_9608_UT_01_notStartedServiceRequestChangeAudioSettings()
            throws RemoteException {
        // AMM stopped state
        IAudioModeServiceCallback callback
                = mock(IAudioModeServiceCallback.class);
        mAudioModeService.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_BALANCE,
                5, callback);
        verify(callback, times(1)).onFailure(anyString());

        // RemoteException case
        doThrow(new RemoteException()).when(callback).onFailure("AMM not started");
        mAudioModeService.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_BALANCE,
                5, callback);
        verify(callback, times(2)).onFailure(Matchers.anyString());
        verify(mLogMock, times(1)).w(Matchers.anyInt(), anyObject());
    }

    /**
     * Tests requestChangeAudioSettings() with stopped service while method is running
     */
    @Test
    public void MRL_9608_UT_02_notStartedServiceRequestChangeAudioSettings()
            throws RemoteException, InterruptedException {
        AudioModeManager.AudioSettings settings = new AudioModeManager.AudioSettings();
        settings.balancePresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;

        Whitebox.setInternalState(service, "mAudioSettings", settings);

        ResponseSynchronousQueue<AudioSettingNotification> mockedQueue
                = spy(new ResponseSynchronousQueue<>(true));
        doAnswer((InvocationOnMock invocation) -> {
            throw new InterruptedException();
        }).when(mockedQueue).poll(AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        Whitebox.setInternalState(service,
                TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE, mockedQueue);

        IAudioModeServiceCallback callback
                = mock(IAudioModeServiceCallback.class);

        mAudioModeService.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_BALANCE,
                5, callback);
        verify(callback, times(1)).onFailure(anyString());
    }

    /**
     * Tests requestAudioSetting() with not started service
     */
    @Test
    public void MRL_9608_UT_01_notStartedServiceRequestAudioSetting() throws RemoteException {
        IAudioModeServiceAudioSettingsCallback callback
                = mock(IAudioModeServiceAudioSettingsCallback.class);
        mAudioModeService.requestAudioSetting(callback);
        verify(callback, times(1)).onFailure(anyString());
    }

    /**
     * Covers requestEntertainmentSourceChangeStart() with not started service
     */
    @Test
    public void MRL_9608_UT_01_notStartedServiceRequestEntertainmentSourceChangeStart()
            throws RemoteException {
        mAudioModeService.requestEntertainmentSourceChangeStart(4,
                mock(IAudioModeServiceEntertainmentCallback.class), TestConstants.CLIENT_ID_1);
    }

    /**
     * Covers requestTASourceChangeEnd() with not started service
     */
    @Test
    public void MRL_9608_UT_01_notStartedServiceRequestTASourceChangeEnd() throws RemoteException {
        mAudioModeService.requestTASourceChangeEnd(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_NEWS,
                mock(IAudioModeServiceTACallback.class), TestConstants.CLIENT_ID_1);
    }

    /**
     * Covers requestTASourceChangeStart() with not started service
     */
    @Test
    public void MRL_9608_UT_01_notStartedServiceRequestTASourceChangeStart()
            throws RemoteException {
        mAudioModeService.requestTASourceChangeStart(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_NEWS,
                mock(IAudioModeServiceTACallback.class), TestConstants.CLIENT_ID_1);
    }

    @Test
    public void MRL_9608_UT_001_test_AudioModeConnectorCallbackNotStarted() {
        final int ARRAY_SIZE = 5;
        AudioModeConnector.IAudioStatus listener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);

        SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>>
                audioCallbackListEnt =
                spy(new SparseArray<>());
        SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>>
                audioCallbackListInfo =
                spy(new SparseArray<>());
        SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>> audioCallbackListTA =
                spy(new SparseArray<>());

        Whitebox.setInternalState(service,
                TestConstants.AUDIO_ENTERTAINMENT_CALLBACK_LIST, audioCallbackListEnt);
        Whitebox.setInternalState(service,
                TestConstants.AUDIO_INFORMATION_CALLBACK_LIST, audioCallbackListInfo);
        Whitebox.setInternalState(service,
                TestConstants.AUDIO_TA_CALLBACK_LIST, audioCallbackListTA);


        listener.doAction(AudioModeManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                TestConstants.CLIENT_ID_1, info, null);

        Mockito.verify(audioCallbackListEnt, times(1)).get(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2);
    }

    @Test
    public void MRL_12310_UT_01_test_setUnknownCommand() throws Exception {
        final int INVALID_COMMAND = -1;
        AudioManager audioManager = mock(AudioManager.class);
        IAudioModeServiceEntertainmentCallback callback = mock(
                IAudioModeServiceEntertainmentCallback.Stub.class);
        PowerMockito.whenNew(AudioManager.class).withAnyArguments().thenReturn(audioManager);

        Handler mSetParametersHandler;
        Mockito.verify(audioManager, Mockito.times(0)).setParameters(anyString());
    }

    @Test
    public void MRL_15354_UT_01_test_registerOnSignalSourceNotification() throws RemoteException {
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mOnSignalSourceListeners =
                mock(RemoteCallbackList.class);

        Whitebox.setInternalState(service, TestConstants.ON_SIGNAL_SOURCE_LISTENERS,
                mOnSignalSourceListeners);
        mAudioModeService.registerOnSignalSourceNotification(any());

        Mockito.verify(mOnSignalSourceListeners,
                Mockito.times(1)).register(any());
    }

    @Test
    public void MRL_15354_UT_02_test_unregisterOnSignalSourceNotification() throws RemoteException {
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mOnSignalSourceListeners =
                mock(RemoteCallbackList.class);

        Whitebox.setInternalState(service, TestConstants.ON_SIGNAL_SOURCE_LISTENERS,
                mOnSignalSourceListeners);
        mAudioModeService.unregisterOnSignalSourceNotification(any());

        Mockito.verify(mOnSignalSourceListeners,
                Mockito.times(1)).unregister(any());
    }

    @Test
    public void MRL_15354_UT_03_test_registerOnConfirmationToneNotification()
            throws RemoteException {
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mOnConfirmationToneListeners =
                mock(RemoteCallbackList.class);

        Whitebox.setInternalState(service, TestConstants.ON_CONFORMATION_TONE_LISTENERS,
                mOnConfirmationToneListeners);
        mAudioModeService.registerOnConfirmationToneNotification(any());

        Mockito.verify(mOnConfirmationToneListeners,
                Mockito.times(1)).register(any());
    }

    @Test
    public void MRL_15354_UT_04_test_unregisterOnConfirmationToneNotification()
            throws RemoteException {
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mOnConfirmationToneListeners =
                mock(RemoteCallbackList.class);

        Whitebox.setInternalState(service, TestConstants.ON_CONFORMATION_TONE_LISTENERS,
                mOnConfirmationToneListeners);
        mAudioModeService.unregisterOnConfirmationToneNotification(any());

        Mockito.verify(mOnConfirmationToneListeners,
                Mockito.times(1)).unregister(any());
    }

    @Test
    public void MRL_15354_UT_05_test_registerOnAlertNotification() throws RemoteException {
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mOnAlertListeners =
                mock(RemoteCallbackList.class);

        Whitebox.setInternalState(service, TestConstants.ON_ALERT_LISTENERS,
                mOnAlertListeners);
        mAudioModeService.registerOnAlertNotification(any());

        Mockito.verify(mOnAlertListeners,
                Mockito.times(1)).register(any());
    }

    @Test
    public void MRL_15354_UT_06_test_unregisterOnAlertNotification() throws RemoteException {
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mOnAlertListeners =
                mock(RemoteCallbackList.class);

        Whitebox.setInternalState(service, TestConstants.ON_ALERT_LISTENERS,
                mOnAlertListeners);
        mAudioModeService.unregisterOnAlertNotification(any());

        Mockito.verify(mOnAlertListeners,
                Mockito.times(1)).unregister(any());
    }

    @Test
    public void MRL_15354_UT_07_test_notifySignalSourceStatusListeners() throws RemoteException {
        ICpuComServiceListener.Stub stub =
                Whitebox.getInternalState(service, TestConstants.CPU_COM_SERVICE_LISTENER);
        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);
        IAudioModeServiceIntegerCallback mOnSignalSourceCallback =
                new IAudioModeServiceIntegerCallback() {
                    @Override
                    public void onSuccess(int result) throws RemoteException {
                        throw new RemoteException();
                    }

                    @Override
                    public void onFailure(String msg) {
                    }
                };
        mAudioModeService.registerOnSignalSourceNotification(mOnSignalSourceCallback);

        IAudioModeServiceIntegerCallback mConfirmationToneCallback =
                new IAudioModeServiceIntegerCallback() {
                    @Override
                    public void onSuccess(int result) throws RemoteException {
                        throw new RemoteException();
                    }

                    @Override
                    public void onFailure(String msg) {
                    }
                };
        mAudioModeService.registerOnConfirmationToneNotification(mConfirmationToneCallback);

        IAudioModeServiceIntegerCallback mOnAlertStatusCallback =
                new IAudioModeServiceIntegerCallback() {
                    @Override
                    public void onSuccess(int result) throws RemoteException {
                        throw new RemoteException();
                    }

                    @Override
                    public void onFailure(String msg) {
                    }
                };
        mAudioModeService.registerOnAlertNotification(mOnAlertStatusCallback);

        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;

        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_CHANGE_NOTIFICATION;
        cpuCommand.data = new byte[]{
                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_ACTIVE
        };
        stub.onReceiveCmd(cpuCommand);
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21A3), anyObject());

        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE;
        cpuCommand.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                ConfirmationTonesPlayResponse.CONFIRMATION_PLAY_TONES_TYPE_CONF2,
                ConfirmationTonesPlayResponse.RESULT_ACCEPT
        };
        ResponseSynchronousQueue<ConfirmationTonesPlayResponse>
                mConfirmationToneStateGettingResponseQueue = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mConfirmationToneStateGettingResponseQueue",
                mConfirmationToneStateGettingResponseQueue);

        try {
            doReturn(new ConfirmationTonesPlayResponse(cpuCommand))
                    .when(mConfirmationToneStateGettingResponseQueue).poll(VCPU_TIMEOUT_SECONDS,
                    TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        AudioModeConnector.IAudioStatus mAudioModeConnectorCallback =
                Whitebox.getInternalState(service, "mAudioModeConnectorCallback");
        mAudioModeConnectorCallback.doAction(AudioModeManager.ACTION_START,
                AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION, TestConstants.CLIENT_ID_1,
                new AudioModeManager.ReasonInfo(), 1);

        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21A4), anyObject());

        ResponseSynchronousQueue<EntertainmentAndInformationAlertsPlayResponse>
                mAlarmGettingResponseQueue = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mAlarmGettingResponseQueue",
                mAlarmGettingResponseQueue);

        cpuCommand.subCmd =
                VCpuCommands.SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_RESPONSE;
        cpuCommand.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                EntertainmentAndInformationAlertsPlayResponse.ALERT_TYPE_ALERT1,
                EntertainmentAndInformationAlertsPlayResponse.RESULT_ACCEPT
        };

        mAudioModeConnectorCallback = Whitebox.getInternalState(service,
                "mAudioModeConnectorCallback");
        try {
            doReturn(new EntertainmentAndInformationAlertsPlayResponse(cpuCommand))
                    .when(mAlarmGettingResponseQueue).poll(VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        mAudioModeConnectorCallback.doAction(AudioModeManager.ACTION_START,
                AudioSourceIdConstants.AUDIO_SOURCE_ALERT, TestConstants.CLIENT_ID_1,
                new AudioModeManager.ReasonInfo(), 1);

        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21A5), anyObject());
    }

    @Test
    public void MRL_16211_requestConfTonePlayStopNGCase() throws RemoteException {
        ICpuComServiceListener.Stub stub =
                Whitebox.getInternalState(service, TestConstants.CPU_COM_SERVICE_LISTENER);
        mAudioModeService.registerOnSignalSourceNotification(
                mock(IAudioModeServiceIntegerCallback.class));
        mAudioModeService.registerOnConfirmationToneNotification(
                mock(IAudioModeServiceIntegerCallback.class));
        mAudioModeService.registerOnAlertNotification(
                mock(IAudioModeServiceIntegerCallback.class));
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;

        // SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE;
        cpuCommand.data = new byte[]{
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                ConfirmationTonesPlayResponse.CONFIRMATION_PLAY_TONES_TYPE_CONF1,
                ConfirmationTonesPlayResponse.RESULT_NG

        };
        ResponseSynchronousQueue<ConfirmationTonesPlayResponse>
                mConfirmationToneStateGettingResponseQueue = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mConfirmationToneStateGettingResponseQueue",
                mConfirmationToneStateGettingResponseQueue);

        try {
            doReturn(new ConfirmationTonesPlayResponse(cpuCommand))
                    .when(mConfirmationToneStateGettingResponseQueue).poll(VCPU_TIMEOUT_SECONDS,
                    TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        AudioModeConnector.IAudioStatus mAudioModeConnectorCallback =
                Whitebox.getInternalState(service, "mAudioModeConnectorCallback");
        mAudioModeConnectorCallback.doAction(AudioModeManager.ACTION_START,
                AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION, TestConstants.CLIENT_ID_1,
                new AudioModeManager.ReasonInfo(), 1);

        verify(mLogMock, timeout(1000)).d(DLog.LOG_ID_AUDIOMODESERVICE_21DB);
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_34216_UT_001_test_onPlayConfirmationToneResponse_State_Accept()
            throws Exception {
        final int ONCE = 1;
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);

        mAudioModeService.registerOnConfirmationToneNotification(callback);

        ConfirmationTonesPlayResponse mockResponce = mock(ConfirmationTonesPlayResponse.class);
        when(mockResponce.getConfirmationTonesType()).thenReturn(
                ConfirmationTonesPlayResponse.CONFIRMATION_PLAY_TONES_TYPE_CONF1);
        when(mockResponce.getResult()).thenReturn(ConfirmationTonesPlayResponse.RESULT_ACCEPT);

        Whitebox.invokeMethod(service, TestConstants.ON_PLAY_CONFIRMATION_TONE_RESPONSE,
                mockResponce);

        verify(callback, times(ONCE)).onSuccess(AudioModeManager.SYSSOUND_ACTIVE);

        verifyPrivate(service, times(ONCE)).invoke(
                TestConstants.START_CONFIRMATION_TONE_MEDIA_PLAYER,
                ConfirmationTonesPlayResponse.CONFIRMATION_PLAY_TONES_TYPE_CONF1);
    }

    @Test
    public void MRL_48809_UT_001_test_startConfirmationToneMediaPlayer_onCompletion()
            throws Exception {
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        mAudioModeService.registerOnConfirmationToneNotification(callback);
        PowerMockito.doAnswer((InvocationOnMock invocation) -> {
            GenericRequest request = (GenericRequest)invocation.getArguments()[0];
            request.run();
            return null;
        }).when(mSingleThreadPoolExecutor).execute(any());

        Whitebox.invokeMethod(service, TestConstants.START_CONFIRMATION_TONE_MEDIA_PLAYER,
                AudioModeManager.CONFIRMATION_TONE_2);
        verify(callback,timeout(1000)).onSuccess(eq(AudioModeManager.SYSSOUND_DEACTIVE));

        //mConfirmationTonePlayer = null route
        MediaPlayer.OnCompletionListener listener = Whitebox.getInternalState(service,
                "mConfToneOnCompletionListener");
        MediaPlayer mp = new MediaPlayer();
        mp.setOnCompletionListener(listener);
        mp.start();
    }

    @Test
    public void MRL_48809_UT_002_test_startAlertMediaPlayer_onCompletion()
            throws Exception {
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        mAudioModeService.registerOnAlertNotification(callback);
        PowerMockito.doAnswer((InvocationOnMock invocation) -> {
            GenericRequest request = (GenericRequest)invocation.getArguments()[0];
            request.run();
            return null;
        }).when(mSingleThreadPoolExecutor).execute(any());

        Whitebox.invokeMethod(service, TestConstants.START_ALERT_MEDIA_PLAYER,
                AudioModeManager.ALERT_TYPE_1);
        verify(callback,timeout(1000)).onSuccess(eq(AudioModeManager.SYSSOUND_DEACTIVE));
    }

    @Test
    public void MRL_48809_UT_003_test_startConfirmationToneMediaPlayer_IOException()
            throws Exception {
        MediaPlayer.doThrowIOExceptionOnSetDataSource(true);
        Whitebox.invokeMethod(service, TestConstants.START_CONFIRMATION_TONE_MEDIA_PLAYER,
                AudioModeManager.CONFIRMATION_TONE_2);
        verify(mLogMock,timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21D5), any());
    }

    @Test
    public void MRL_48809_UT_004_test_startAlertMediaPlayer_IOException() throws Exception {
        MediaPlayer.doThrowIOExceptionOnSetDataSource(true);
        Whitebox.invokeMethod(service, TestConstants.START_ALERT_MEDIA_PLAYER,
                AudioModeManager.ALERT_TYPE_1);
        verify(mLogMock,timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21D9), any());
    }

    @Test
    public void MRL_48809_UT_005_test_startConfirmationToneMediaPlayer_RuntimeException()
            throws Exception {
        MediaPlayer.doThrowRuntimeExceptionOnStart(true);
        Whitebox.invokeMethod(service, TestConstants.START_CONFIRMATION_TONE_MEDIA_PLAYER,
                AudioModeManager.CONFIRMATION_TONE_2);
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21FF), any(), any(),
                any(), any());
    }

    @Test
    public void MRL_48809_UT_006_test_startAlertMediaPlayer_RuntimeException() throws Exception {
        MediaPlayer.doThrowRuntimeExceptionOnStart(true);
        Whitebox.invokeMethod(service, TestConstants.START_ALERT_MEDIA_PLAYER,
                AudioModeManager.ALERT_TYPE_1);
        verify(mLogMock,timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2200), any(), any(),
                any(), any());
    }

    @Test
    public void MRL_48809_UT_007_test_playConfirmationTone_InterruptedException() throws Exception {
        ResponseSynchronousQueue<ConfirmationTonesPlayRequest>
                mConfirmationToneStateGettingResponseQueue = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mConfirmationToneStateGettingResponseQueue",
                mConfirmationToneStateGettingResponseQueue);
        doThrow(InterruptedException.class).when(mConfirmationToneStateGettingResponseQueue).poll(
                VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        Whitebox.invokeMethod(service, TestConstants.PLAY_CONFIRMATION_TONE_METHOD,
                AudioModeManager.CONFIRMATION_TONE_1);
        Thread.interrupted();
        verify(mLogMock,timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21DE), any());
    }

    @Test
    public void MRL_48809_UT_008_test_playAlert_InterruptedException() throws Exception {
        ResponseSynchronousQueue<EntertainmentAndInformationAlertsPlayResponse>
                mAlarmGettingResponseQueue = mock(ResponseSynchronousQueue.class);
        Whitebox.setInternalState(service, "mAlarmGettingResponseQueue",
                mAlarmGettingResponseQueue);
        doThrow(InterruptedException.class).when(mAlarmGettingResponseQueue).poll(
                VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        Whitebox.invokeMethod(service, TestConstants.PLAY_ALERT_METHOD,
                AudioModeManager.ALERT_TYPE_1,TestConstants.CLIENT_ID_1);
        Thread.interrupted();
        verify(mLogMock,timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21DF), any());

    }

    @Test
    public void MRL_48809_UT_009_test_onPlayAlertResponse_RESULT_NG() throws Exception {
        EntertainmentAndInformationAlertsPlayResponse response =
                new EntertainmentAndInformationAlertsPlayResponse();
        response.setResult(EntertainmentAndInformationAlertsPlayResponse.RESULT_NG);
        response.setAlertType(EntertainmentAndInformationAlertsPlayResponse.ALERT_TYPE_ALERT1);
        Whitebox.invokeMethod(service, TestConstants.ON_PLAY_ALERT_RESPONSE, response,
                TestConstants.CLIENT_ID_1);
        verifyPrivate(service, timeout(1000)).invoke("requestAlertPlayStart",
                EntertainmentAndInformationAlertsPlayResponse.ALERT_TYPE_ALERT1);
    }

    @Test
    public void MRL_53952_UT_001_test_stopAlertMediaPlayer() throws Exception {
        Whitebox.invokeMethod(service, "stopAlertMediaPlayer", TestConstants.CLIENT_ID_1);
        verify(mLogMock, times(0)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21E3));

        Whitebox.invokeMethod(service, "setActiveAlertClientId", TestConstants.CLIENT_ID_1);
        Whitebox.invokeMethod(service, "stopAlertMediaPlayer", TestConstants.CLIENT_ID_1);
        verify(mLogMock, times(0)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21E3));

        Whitebox.setInternalState(service, "mAlertPlayer", new MediaPlayer());
        Whitebox.invokeMethod(service, "setActiveAlertClientId", TestConstants.CLIENT_ID_1);
        Whitebox.invokeMethod(service, "stopAlertMediaPlayer", TestConstants.CLIENT_ID_1);
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21E3));

    }

    @Test
    public void MRL_53952_UT_002_test_stopConfirmationToneMediaPlayerr() throws Exception {
        Whitebox.invokeMethod(service, "stopConfirmationToneMediaPlayer");
        verify(mLogMock, times(0)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21E2));

        Whitebox.setInternalState(service, "mConfirmationTonePlayer", new MediaPlayer());
        Whitebox.invokeMethod(service, "stopConfirmationToneMediaPlayer");
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21E2));

    }


    @Test
    public void MRL_34216_UT_001_test_onPlayConfirmationToneResponse_State_Accept_Exception() throws
            IOException, Exception {
        final int ONCE = 1;
        AudioModeService service = new AudioModeService();
        AudioModeService testService = spy(service);
        AudioModeConnector mockConn = mock(AudioModeConnector.class);
        CpuComManager mockCpuCom = mock(CpuComManager.class);
        PausableThreadPoolExecutor executorMock = mock(PausableThreadPoolExecutor.class);

        Whitebox.setInternalState(testService, "mConfirmationToneIdentifiers", new String[]
                {"KeypressInvalid", "KeypressInvalid", "KeypressInvalid", "KeypressInvalid",
                        "KeypressInvalid"});
        Whitebox.setInternalState(service, "mConfirmationToneIdentifiers", new String[]
                {"KeypressInvalid", "KeypressInvalid", "KeypressInvalid", "KeypressInvalid",
                        "KeypressInvalid"});
        doNothing().when(executorMock).execute(anyObject());
        Whitebox.setInternalState(testService, TestConstants.SINGETHREADPOOLEXECUTOR, executorMock);
        Whitebox.setInternalState(service, TestConstants.SINGETHREADPOOLEXECUTOR, executorMock);
        Whitebox.setInternalState(testService, TestConstants.AUDIO_MODE_CONNECTOR, mockConn);
        Whitebox.setInternalState(testService, TestConstants.CPU_COM_MANAGER, mockCpuCom);
        Whitebox.setInternalState(testService, TestConstants.M_DLOG, mLogMock);
        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);

        ConfirmationTonesPlayResponse mockResponce = mock(ConfirmationTonesPlayResponse.class);
        when(mockResponce.getConfirmationTonesType()).thenReturn(
                ConfirmationTonesPlayResponse.CONFIRMATION_PLAY_TONES_TYPE_CONF2);
        when(mockResponce.getResult()).thenReturn(ConfirmationTonesPlayResponse.RESULT_ACCEPT);

        Whitebox.invokeMethod(testService, TestConstants.ON_PLAY_CONFIRMATION_TONE_RESPONSE,
                mockResponce);

        // wait runnable callback execution to be finished
//        Thread.sleep(300);

        verify(mLogMock, times(1)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21D5),
                Matchers.anyObject());
    }

    @Test
    public void MRL_14487_UT_001_test_requestChangeEntertainmentMuteNotification()
            throws RemoteException {

        final int INVOCATIONS = 1;

        IAudioModeServiceIntegerCallback callback = PowerMockito.spy(
                new IAudioModeServiceIntegerCallback() {
                    @Override
                    public void onSuccess(int result) {
                        assertEquals(AudioModeManager.MUTE_OFF, result);
                    }

                    @Override
                    public void onFailure(String msg) {
                        fail(msg);
                    }
                });

        mAudioModeService.registerOnEntertainmentMuteStateChangeCallback(callback);
        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(1);
        PowerMockito.doAnswer((InvocationOnMock invocation) -> {
            MuteControlRequest request = new MuteControlRequest(
                    (Integer) invocation.getArguments()[0]);
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION;
            cpuCommand.data = new byte[]{(byte) request.getMuteState()};
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(mAudioModeService).requestChangeEntertainmentMute(AudioModeManager.MUTE_OFF);

        mAudioModeService.requestChangeEntertainmentMute(AudioModeManager.MUTE_OFF);
        vcpuResponse.waitingEnd();
        Mockito.verify(callback, timeout(1000)).onSuccess(AudioModeManager.MUTE_OFF);
    }

    @Test
    public void MRL_20045_UT_001_test_registerAudioDeviceCallback() throws RemoteException {
        final int NUMBER_OF_INVOCATIONS = 1;
        AudioModeService testService = spy(new AudioModeService());
        AudioManager testAM = spy(new AudioManager());
        testService.onCreate();

        // Mock getting AudioManager method
        when(testService.getSystemService(Context.AUDIO_SERVICE)).thenReturn(testAM);

        try {
            Whitebox.invokeMethod(testService, TestConstants.REGISTER_AUDIO_DEVICE_CALLBACK);
        } catch (Exception e) {
            throw new RemoteException();
        }

        verify(testAM, times(NUMBER_OF_INVOCATIONS)).registerAudioDeviceCallback(any(), eq(null));
    }

    @Test
    public void MRL_20045_UT_002_test_registerAudioDeviceCallback_badAM() throws RemoteException {
        final int NUMBER_OF_INVOCATIONS = 1;
        AudioModeService testService = spy(new AudioModeService());
        testService.onCreate();

        Whitebox.setInternalState(testService, TestConstants.M_DLOG, mLogMock);

        when(testService.getSystemService(Context.AUDIO_SERVICE)).thenReturn(null);

        try {
            Whitebox.invokeMethod(testService, TestConstants.REGISTER_AUDIO_DEVICE_CALLBACK);
        } catch (Exception e) {
            throw new RemoteException();
        }

        verify(mLogMock, times(NUMBER_OF_INVOCATIONS)).e(DLog.LOG_ID_AUDIOMODESERVICE_21A8);
    }

    @Test
    public void MRL_20045_UT_003_test_updateRoutingSettings() throws RemoteException {
        final int NUMBER_OF_INVOCATIONS = 1;
        AudioModeService testService = spy(new AudioModeService());
        AudioManager testAM = spy(new AudioManager());
        AudioPolicy policy = new AudioPolicy();
        testService.onCreate();

        Whitebox.setInternalState(testService, TestConstants.AUDIO_ROUTING_POLICY, policy);

        when(testService.getSystemService(Context.AUDIO_SERVICE)).thenReturn(testAM);

        try {
            Whitebox.invokeMethod(testService, TestConstants.UPDATE_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }

        verify(testAM, times(NUMBER_OF_INVOCATIONS)).unregisterAudioPolicy(policy);

        try {
            verifyPrivate(testService, times(NUMBER_OF_INVOCATIONS)).invoke(
                    TestConstants.SETUP_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_20045_UT_004_test_updateRoutingSettings_BadPolicy() throws RemoteException {
        final int NUMBER_OF_INVOCATIONS = 1;
        AudioModeService testService = spy(new AudioModeService());
        AudioPolicy policy = null;
        testService.onCreate();

        Whitebox.setInternalState(testService, TestConstants.AUDIO_ROUTING_POLICY, policy);
        Whitebox.setInternalState(testService, TestConstants.M_DLOG, mLogMock);

        try {
            Whitebox.invokeMethod(testService, TestConstants.UPDATE_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }

        verify(mLogMock, times(NUMBER_OF_INVOCATIONS)).i(DLog.LOG_ID_AUDIOMODESERVICE_21A9);
    }

    @Test
    public void MRL_20045_UT_005_test_updateRoutingSettings_badAM() throws RemoteException {
        final int NUMBER_OF_INVOCATIONS = 1;
        AudioModeService testService = spy(new AudioModeService());
        AudioManager testAM = spy(new AudioManager());
        AudioPolicy policy = new AudioPolicy();
        testService.onCreate();

        Whitebox.setInternalState(testService, TestConstants.AUDIO_ROUTING_POLICY, policy);
        Whitebox.setInternalState(testService, TestConstants.M_DLOG, mLogMock);

        when(testService.getSystemService(Context.AUDIO_SERVICE)).thenReturn(null);

        try {
            Whitebox.invokeMethod(testService, TestConstants.UPDATE_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }

        verify(mLogMock, times(NUMBER_OF_INVOCATIONS)).e(DLog.LOG_ID_AUDIOMODESERVICE_21AA);
    }

    @Test
    public void MRL_20045_UT_006_test_AudioDeviceClbk_onAudioDevicesAdded_updateRouting()
            throws RemoteException {
        final int NUMBER_OF_INVOCATIONS = 1;
        AudioModeService testService = spy(new AudioModeService());
        AudioManager testAM = spy(new AudioManager());
        ;
        ArgumentCaptor<AudioDeviceCallback> argument = ArgumentCaptor.forClass(
                AudioDeviceCallback.class);
        AudioDeviceInfo audioDeviceInfo[] = {mock(AudioDeviceInfo.class)};
        testService.onCreate();

        when(testService.getSystemService(Context.AUDIO_SERVICE)).thenReturn(testAM);

        try {
            Whitebox.invokeMethod(testService, TestConstants.REGISTER_AUDIO_DEVICE_CALLBACK);
        } catch (Exception e) {
            throw new RemoteException();
        }

        verify(testAM, times(NUMBER_OF_INVOCATIONS)).registerAudioDeviceCallback(argument.capture(),
                eq(null));

        argument.getValue().onAudioDevicesAdded(audioDeviceInfo);

        try {
            verifyPrivate(testService, times(NUMBER_OF_INVOCATIONS)).invoke(
                    TestConstants.UPDATE_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_20045_UT_007_test_AudioDeviceClbk_onAudioDevicesAdded_noDevices()
            throws RemoteException {
        final int NUMBER_OF_INVOCATIONS = 1;
        final int NUMBER_OF_INVOCATIONS_UPDATE_ROUTING = 0;
        AudioModeService testService = spy(new AudioModeService());
        AudioManager testAM = spy(new AudioManager());
        ;
        ArgumentCaptor<AudioDeviceCallback> argument = ArgumentCaptor.forClass(
                AudioDeviceCallback.class);
        AudioDeviceInfo audioDeviceInfo[] = new AudioDeviceInfo[0];
        testService.onCreate();

        when(testService.getSystemService(Context.AUDIO_SERVICE)).thenReturn(testAM);

        try {
            Whitebox.invokeMethod(testService, TestConstants.REGISTER_AUDIO_DEVICE_CALLBACK);
        } catch (Exception e) {
            throw new RemoteException();
        }

        verify(testAM, times(NUMBER_OF_INVOCATIONS)).registerAudioDeviceCallback(argument.capture(),
                eq(null));

        argument.getValue().onAudioDevicesAdded(audioDeviceInfo);

        try {
            verifyPrivate(testService, never()).invoke(
                    TestConstants.UPDATE_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_20045_UT_008_test_AudioDeviceClbk_onAudioDevicesRemoved_updateRouting()
            throws RemoteException {
        final int NUMBER_OF_INVOCATIONS = 1;
        AudioModeService testService = spy(new AudioModeService());
        AudioManager testAM = spy(new AudioManager());
        ;
        ArgumentCaptor<AudioDeviceCallback> argument = ArgumentCaptor.forClass(
                AudioDeviceCallback.class);
        AudioDeviceInfo audioDeviceInfo[] = {mock(AudioDeviceInfo.class)};
        testService.onCreate();

        when(testService.getSystemService(Context.AUDIO_SERVICE)).thenReturn(testAM);

        try {
            Whitebox.invokeMethod(testService, TestConstants.REGISTER_AUDIO_DEVICE_CALLBACK);
        } catch (Exception e) {
            throw new RemoteException();
        }

        verify(testAM, times(NUMBER_OF_INVOCATIONS)).registerAudioDeviceCallback(argument.capture(),
                eq(null));

        argument.getValue().onAudioDevicesRemoved(audioDeviceInfo);

        try {
            verifyPrivate(testService, times(NUMBER_OF_INVOCATIONS)).invoke(
                    TestConstants.UPDATE_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_20045_UT_009_test_AudioDeviceClbk_onAudioDevicesRemoved_noDevices()
            throws RemoteException {
        final int NUMBER_OF_INVOCATIONS = 1;
        final int NUMBER_OF_INVOCATIONS_UPDATE_ROUTING = 0;
        AudioModeService testService = spy(new AudioModeService());
        AudioManager testAM = spy(new AudioManager());
        ;
        ArgumentCaptor<AudioDeviceCallback> argument = ArgumentCaptor.forClass(
                AudioDeviceCallback.class);
        AudioDeviceInfo audioDeviceInfo[] = new AudioDeviceInfo[0];
        testService.onCreate();

        when(testService.getSystemService(Context.AUDIO_SERVICE)).thenReturn(testAM);

        try {
            Whitebox.invokeMethod(testService, TestConstants.REGISTER_AUDIO_DEVICE_CALLBACK);
        } catch (Exception e) {
            throw new RemoteException();
        }

        verify(testAM, times(NUMBER_OF_INVOCATIONS)).registerAudioDeviceCallback(argument.capture(),
                eq(null));

        argument.getValue().onAudioDevicesRemoved(audioDeviceInfo);

        try {
            verifyPrivate(testService, times(NUMBER_OF_INVOCATIONS_UPDATE_ROUTING)).invoke(
                    TestConstants.UPDATE_ROUTING_SETTINGS);
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_21510_UT_006_test_mAudioModeConnectorCallback_getCurrentActiveSources()
            throws Exception {
        int ONCE = 1;
        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);

        mListener.getCurrentActiveSources();

        verifyPrivate(service, times(ONCE)).invoke(TestConstants.GET_ACTIVE_SOURCE);
    }

    @Test
    public void MRL_21510_UT_007_test_notifyConfirmationToneStatusListeners()
            throws Exception {
        int ONCE = 1;
        int TWICE = 2;
        int DUMMY_ARG = 0;
        IAudioModeServiceIntegerCallback mockCallback = mock(
                IAudioModeServiceIntegerCallback.class);
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mockCallbackList = spy(
                new RemoteCallbackList<>());
        AudioModeService testService = spy(new AudioModeService());

        mockCallbackList.register(mockCallback);
        mockCallbackList.register(mockCallback);

        when(mockCallbackList.beginBroadcast()).thenReturn(TWICE);
        Whitebox.setInternalState(testService, TestConstants.ON_CONFORMATION_TONE_LISTENERS,
                mockCallbackList);

        Whitebox.invokeMethod(testService, TestConstants.NOTIFY_CONFIRMATION_TONE_STATUS_LISTENERS,
                DUMMY_ARG);

        verify(mockCallbackList, times(ONCE)).beginBroadcast();
        verify(mockCallback, times(TWICE)).onSuccess(DUMMY_ARG);
        verify(mockCallbackList, times(ONCE)).finishBroadcast();
    }

    @Test
    public void MRL_21510_UT_008_test_notifyConfirmationToneStatusListeners_EmptyList()
            throws Exception {
        int ONCE = 1;
        int DUMMY_ARG = 0;
        int TRY_COUNT = 0;
        IAudioModeServiceIntegerCallback mockCallback = mock(
                IAudioModeServiceIntegerCallback.class);
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mockCallbackList = spy(
                new RemoteCallbackList<>());
        AudioModeService testService = spy(new AudioModeService());

        mockCallbackList.register(mockCallback);

        when(mockCallbackList.beginBroadcast()).thenReturn(TRY_COUNT);

        Whitebox.setInternalState(testService, TestConstants.ON_CONFORMATION_TONE_LISTENERS,
                mockCallbackList);

        Whitebox.invokeMethod(testService, TestConstants.NOTIFY_CONFIRMATION_TONE_STATUS_LISTENERS,
                DUMMY_ARG);

        verify(mockCallbackList, times(ONCE)).beginBroadcast();
        verify(mockCallbackList, times(ONCE)).finishBroadcast();
    }

    @Test
    public void MRL_21510_UT_009_test_notifyConfirmationToneStatusListeners_Exception()
            throws Exception {
        int ONCE = 1;
        int DUMMY_ARG = 0;
        int TRY_COUNT = 1;
        IAudioModeServiceIntegerCallback mockCallback = mock(
                IAudioModeServiceIntegerCallback.class);
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mockCallbackList = spy(
                new RemoteCallbackList<>());
        AudioModeService testService = spy(new AudioModeService());

        mockCallbackList.register(mockCallback);

        when(mockCallbackList.beginBroadcast()).thenReturn(TRY_COUNT);

        doThrow(new RemoteException()).when(mockCallback).onSuccess(DUMMY_ARG);

        Whitebox.setInternalState(testService, TestConstants.ON_CONFORMATION_TONE_LISTENERS,
                mockCallbackList);
        Whitebox.setInternalState(testService, TestConstants.M_DLOG, mLogMock);

        Whitebox.invokeMethod(testService, TestConstants.NOTIFY_CONFIRMATION_TONE_STATUS_LISTENERS,
                DUMMY_ARG);

        verify(mockCallbackList, times(ONCE)).beginBroadcast();
        verify(mLogMock, times(ONCE)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21A4), any());
        verify(mockCallbackList, times(ONCE)).finishBroadcast();
    }

    @Test
    public void MRL_21510_UT_010_test_notifyAlertStatusListeners()
            throws Exception {
        int ONCE = 1;
        int TWICE = 2;
        int DUMMY_ARG = 0;
        IAudioModeServiceIntegerCallback mockCallback = mock(
                IAudioModeServiceIntegerCallback.class);
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mockCallbackList = spy(
                new RemoteCallbackList<>());
        AudioModeService testService = spy(new AudioModeService());

        mockCallbackList.register(mockCallback);
        mockCallbackList.register(mockCallback);

        when(mockCallbackList.beginBroadcast()).thenReturn(TWICE);
        Whitebox.setInternalState(testService, TestConstants.ON_ALERT_LISTENERS, mockCallbackList);

        Whitebox.invokeMethod(testService, TestConstants.NOTIFY_ALERT_STATUS_LISTENERS, DUMMY_ARG);

        verify(mockCallbackList, times(ONCE)).beginBroadcast();
        verify(mockCallback, times(TWICE)).onSuccess(DUMMY_ARG);
        verify(mockCallbackList, times(ONCE)).finishBroadcast();
    }

    @Test
    public void MRL_21510_UT_011_test_notifyAlertStatusListeners_EmptyList()
            throws Exception {
        int ONCE = 1;
        int DUMMY_ARG = 0;
        int TRY_COUNT = 0;
        IAudioModeServiceIntegerCallback mockCallback = mock(
                IAudioModeServiceIntegerCallback.class);
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mockCallbackList = spy(
                new RemoteCallbackList<>());
        AudioModeService testService = spy(new AudioModeService());

        mockCallbackList.register(mockCallback);

        when(mockCallbackList.beginBroadcast()).thenReturn(TRY_COUNT);

        Whitebox.setInternalState(testService, TestConstants.ON_ALERT_LISTENERS, mockCallbackList);

        Whitebox.invokeMethod(testService, TestConstants.NOTIFY_ALERT_STATUS_LISTENERS, DUMMY_ARG);

        verify(mockCallbackList, times(ONCE)).beginBroadcast();
        verify(mockCallbackList, times(ONCE)).finishBroadcast();
    }

    @Test
    public void MRL_21510_UT_012_test_notifyAlertStatusListeners_Exception()
            throws Exception {
        int ONCE = 1;
        int DUMMY_ARG = 0;
        int TRY_COUNT = 1;
        IAudioModeServiceIntegerCallback mockCallback = mock(
                IAudioModeServiceIntegerCallback.class);
        RemoteCallbackList<IAudioModeServiceIntegerCallback> mockCallbackList = spy(
                new RemoteCallbackList<>());
        AudioModeService testService = spy(new AudioModeService());

        mockCallbackList.register(mockCallback);

        when(mockCallbackList.beginBroadcast()).thenReturn(TRY_COUNT);

        doThrow(new RemoteException()).when(mockCallback).onSuccess(DUMMY_ARG);

        Whitebox.setInternalState(testService, TestConstants.ON_ALERT_LISTENERS, mockCallbackList);
        Whitebox.setInternalState(testService, TestConstants.M_DLOG, mLogMock);

        Whitebox.invokeMethod(testService, TestConstants.NOTIFY_ALERT_STATUS_LISTENERS, DUMMY_ARG);

        verify(mockCallbackList, times(ONCE)).beginBroadcast();
        verify(mLogMock, times(ONCE)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21A5), any());
        verify(mockCallbackList, times(ONCE)).finishBroadcast();
    }

    @Test
    public void MRL_21510_UT_013_test_shutdown() throws Exception {
        AudioModeService testService = spy(new AudioModeService());
        AudioManager mockAM = mock(AudioManager.class);
        VehiclePowerServiceManager mockVPM = mock(VehiclePowerServiceManager.class);
        AudioModeConnector mockConn = mock(AudioModeConnector.class);
        CpuComManager mockCpuCom = mock(CpuComManager.class);
        EQToolConnector mockEqTool = spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));

        // Mock getting AudioManager method
        when(testService.getSystemService(Context.AUDIO_SERVICE))
                .thenReturn(mockAM);

        Whitebox.setInternalState(testService, TestConstants.AUDIO_MODE_CONNECTOR, mockConn);
        Whitebox.setInternalState(testService, TestConstants.CPU_COM_MANAGER, mockCpuCom);
        Whitebox.setInternalState(testService, TestConstants.M_DLOG, mLogMock);
        Whitebox.setInternalState(testService, TestConstants.EQ_TOOL_CONNECTOR, mockEqTool);

        mockStatic(VehiclePowerServiceManager.class);
        BDDMockito.given(VehiclePowerServiceManager.getInstance()).willReturn(mockVPM);

        Whitebox.invokeMethod(testService, TestConstants.SHUTDOWN);

        // wait runnable callback execution to be finished
        Thread.sleep(300);

        verify(mLogMock, times(1)).i(DLog.LOG_ID_AUDIOMODESERVICE_2018);
        verifyPrivate(testService, times(1)).invoke(TestConstants.UNBLOCK_RESPONCE_QUEUE);
        verify(mockAM, times(1)).setAudioFocusProcessingLocked(true);
        verify(mockVPM, times(1)).stopCompleteEfw(anyString());
    }

    @Test
    public void MRL_21510_UT_014_test_shutdown_Exception() throws Exception {
        AudioModeService testService = spy(new AudioModeService());
        AudioManager mockAM = mock(AudioManager.class);
        VehiclePowerServiceManager mockVPM = mock(VehiclePowerServiceManager.class);
        AudioModeConnector mockConn = mock(AudioModeConnector.class);
        CpuComManager mockCpuCom = mock(CpuComManager.class);

        // Mock getting AudioManager method
        when(testService.getSystemService(Context.AUDIO_SERVICE))
                .thenReturn(mockAM);

        Whitebox.setInternalState(testService, TestConstants.AUDIO_MODE_CONNECTOR, mockConn);
        Whitebox.setInternalState(testService, TestConstants.CPU_COM_MANAGER, mockCpuCom);
        Whitebox.setInternalState(testService, TestConstants.M_DLOG, mLogMock);

        doThrow(new RemoteException()).when(mockVPM).stopCompleteEfw(anyString());

        mockStatic(VehiclePowerServiceManager.class);
        BDDMockito.given(VehiclePowerServiceManager.getInstance()).willReturn(mockVPM);

        Whitebox.invokeMethod(testService, TestConstants.SHUTDOWN);

        // wait runnable callback execution to be finished
        Thread.sleep(300);

        verify(mLogMock, times(1)).i(DLog.LOG_ID_AUDIOMODESERVICE_2018);
        verifyPrivate(testService, times(1)).invoke(TestConstants.UNBLOCK_RESPONCE_QUEUE);
        verify(mockAM, times(1)).setAudioFocusProcessingLocked(true);
        verify(mockVPM, times(1)).stopCompleteEfw(anyString());
        verify(mLogMock, times(1)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2099), any());
    }

    /**
     * Request forced source change start while AMM stopped and started
     *
     * @throws RemoteException on issues with requests to AudioModeService
     */
    @Test
    public void MRL_22415_UT_001_requestForceSourceChangeStart() throws RemoteException {
        final int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO;

        // AMM stopped state
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        IAudioModeServiceEntertainmentCallback callback = mock(
                IAudioModeServiceEntertainmentCallback.class);
        mAudioModeService.requestForceSourceChangeStart(audioSourceId, callback,
                TestConstants.CLIENT_ID_1);
        verify(mLogMock, times(1)).i(Matchers.anyInt());

        // AMM starting state
        service.setAudioModeManagerState(AudioModeService.AMM_STARTING);
        mAudioModeService.requestForceSourceChangeStart(audioSourceId, callback,
                TestConstants.CLIENT_ID_1);
        verify(mSingleThreadPoolExecutor, times(1)).execute(Matchers.any());
    }

    @Test
    public void MRL_29244_UT_001_requestOutputSourcesWithSameSeqNo()
            throws RemoteException, InterruptedException {
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        PausableThreadPoolExecutor singleThreadPoolExecutor =
                PausableThreadPoolExecutor.newThreadPoolExecutor(1);
        Whitebox.setInternalState(service, TestConstants.SINGETHREADPOOLEXECUTOR,
                singleThreadPoolExecutor);

        // Setting BTA to RESUME status
        mAudioModeService.requestEntertainmentSourceChangeStart(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA,
                mock(IAudioModeServiceEntertainmentCallback.class),
                TestConstants.CLIENT_ID_1);
        Thread.sleep(50);
        mAudioModeService.startInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU,
                mock(IAudioModeServiceInformationCallback.class),
                TestConstants.CLIENT_ID_2);
        Thread.sleep(50);
        mAudioModeService.stopInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU,
                mock(IAudioModeServiceInformationCallback.class),
                TestConstants.CLIENT_ID_2);
        Thread.sleep(50);
        // BTA is in resume status

        Whitebox.setInternalState(mAudioModeConnector, "mSequenceNumber", 1);
        mAudioModeService.requestConfirmationPlayTone(1);
        Thread.sleep(50);

        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(1);
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE;
        cpuCommand.data = new byte[] {2, 1, 0};
        vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
        Thread.sleep(50);

        RequestObject obj = AudioStateMachine.getInstance().gettingRequest().getFirst();
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA, obj.getAudioSourceId());
        assertEquals(AudioModeManager.ACTION_RESUME, obj.getCurrentStatus());
        assertFalse(obj.getChangeSource());

        // Return mocked executor
        Whitebox.setInternalState(service, TestConstants.SINGETHREADPOOLEXECUTOR,
                mSingleThreadPoolExecutor);
    }

    @Test
    public void MRL_29244_UT_002_requestOutputSourcesWithSameSeqNo()
            throws RemoteException, InterruptedException {
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        PausableThreadPoolExecutor singleThreadPoolExecutor =
                PausableThreadPoolExecutor.newThreadPoolExecutor(1);
        Whitebox.setInternalState(service, TestConstants.SINGETHREADPOOLEXECUTOR,
                singleThreadPoolExecutor);

        // Setting BTA to RESUME status
        mAudioModeService.requestEntertainmentSourceChangeStart(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA,
                mock(IAudioModeServiceEntertainmentCallback.class),
                TestConstants.CLIENT_ID_1);
        Thread.sleep(50);
        mAudioModeService.startInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU,
                mock(IAudioModeServiceInformationCallback.class),
                TestConstants.CLIENT_ID_2);
        Thread.sleep(50);
        mAudioModeService.stopInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU,
                mock(IAudioModeServiceInformationCallback.class),
                TestConstants.CLIENT_ID_2);
        Thread.sleep(50);
        // BTA is in resume status

        Whitebox.setInternalState(mAudioModeConnector, "mSequenceNumber", 1);
        mAudioModeService.startInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                mock(IAudioModeServiceInformationCallback.class),
                TestConstants.CLIENT_ID_3);
        Thread.sleep(50);

        mAudioModeService.stopInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                mock(IAudioModeServiceInformationCallback.class),
                TestConstants.CLIENT_ID_3);
        Thread.sleep(50);

        RequestObject obj = AudioStateMachine.getInstance().gettingRequest().getFirst();
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA, obj.getAudioSourceId());
        assertEquals(AudioModeManager.ACTION_RESUME, obj.getCurrentStatus());
        assertFalse(obj.getChangeSource());

        // Return mocked executor
        Whitebox.setInternalState(service, TestConstants.SINGETHREADPOOLEXECUTOR,
                mSingleThreadPoolExecutor);
    }

    @Test
    public void MRL_28568_UT_032_test_unregisteredReceiverException() throws Exception {
        IVehiclePowerServiceListener.Stub listener = Whitebox.getInternalState(service,
                TestConstants.VEHICLE_POWER_SERVICE_LISTENER);
        PausableThreadPoolExecutor singleThreadPoolExecutor =
                PausableThreadPoolExecutor.newThreadPoolExecutor(2);
        Whitebox.setInternalState(service, TestConstants.SINGETHREADPOOLEXECUTOR,
                singleThreadPoolExecutor);

        VehiclePowerServiceManager vpsm = mock(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vpsm);
        Whitebox.setInternalState(service, TestConstants.M_DLOG, mLogMock);
        ResponseSynchronousQueue<AudioModeManagerControlResponse> responses =
                mock(ResponseSynchronousQueue.class);
        doReturn(new AudioModeManagerControlResponse())
                .when(responses).poll(VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE,
                responses);

        Context.isThrowExceptionNeed(true);
        listener.onAppStop();
        Thread.sleep(300);
        verify(vpsm, times(1)).stopCompleteEfw(anyString());
        Context.isThrowExceptionNeed(true);
        service.onDestroy();
        verify(mLogMock, times(1)).terminate();
    }

    @Test
    public void MRL_33439_UT_028_test_onReceiveCmdWhenAmmStopped()
            throws InterruptedException {
        PausableThreadPoolExecutor singleThreadPoolExecutor =
                PausableThreadPoolExecutor.newThreadPoolExecutor(1);
        Whitebox.setInternalState(service, TestConstants.SINGETHREADPOOLEXECUTOR,
                singleThreadPoolExecutor);
        CpuCommand command = new CpuCommand();
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION;
        command.data = new byte[]{
                AudioModeStateNotification.SEQUENCE_NUMBER_NOTIFICATION,
                AudioModeStateNotification.AUDIO_MODE_OFF
        };
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        try {
            mICpuComServiceListener.onReceiveCmd(command);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        Thread.sleep(100);
        service.setAudioModeManagerState(AudioModeService.AMM_STARTING);
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        singleThreadPoolExecutor.shutdown();
        singleThreadPoolExecutor.awaitTermination(100, TimeUnit.MILLISECONDS);
        verify(mAudioModeConnector, times(0)).runCmd(any());
    }

    @Test
    public void MRL_56127_UT_001_onReceiveCmd_CanMute() throws RemoteException {
        AudioStateMachine machine = Mockito.mock(AudioStateMachine.class);
        PowerMockito.mockStatic(AudioStateMachine.class);
        Mockito.when(AudioStateMachine.getInstance()).thenReturn(machine);
        ICpuComServiceListener.Stub stub =
                Whitebox.getInternalState(service, TestConstants.CPU_COM_SERVICE_LISTENER);
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_CANMUTE_CHANGE_NOTIFICATION;
        cpuCommand.data = new byte[]{
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_REVERSE_MUTE,
                CanMuteChangeNotification.MUTE_STATE_ON,
        };
        stub.onReceiveCmd(cpuCommand);
        verify(machine, timeout(1000)).setReverseMuteState(CanMuteChangeNotification.MUTE_STATE_ON);
        cpuCommand.data = new byte[]{
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_REVERSE_MUTE,
                CanMuteChangeNotification.MUTE_STATE_OFF,
        };
        stub.onReceiveCmd(cpuCommand);
        verify(machine, timeout(1000)).setReverseMuteState(
                CanMuteChangeNotification.MUTE_STATE_OFF);
        cpuCommand.data = new byte[]{
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE,
                CanMuteChangeNotification.MUTE_STATE_OFF,
        };
        machine = Mockito.mock(AudioStateMachine.class);
        PowerMockito.mockStatic(AudioStateMachine.class);
        Mockito.when(AudioStateMachine.getInstance()).thenReturn(machine);
        stub.onReceiveCmd(cpuCommand);
        verify(machine, times(0)).setReverseMuteState(CanMuteChangeNotification.MUTE_STATE_OFF);
    }

    @Test
    public void MRL_56047_UT_1247_test_onAudioFocusRequest_3() {
        RequestObject requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN,
                TestConstants.CLIENT_ID_1);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_START);
        AudioStateMachine machine = mock(AudioStateMachine.class);
        mockStatic(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);
        when(machine.findBySourceId(eq(requestObject.getAudioSourceId()),
                eq(requestObject.getSessionId()))).thenReturn(requestObject);

        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                AudioModeServiceTest.class.getPackage().getName(),
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener;
        try {
            policyFocusListener = (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(
                    AudioModeService.class,
                    TestConstants.SYSTEM_FOCUS_LISTENER).get(service);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            throw new IllegalArgumentException();
        }
        policyFocusListener.onAudioFocusRequest(audioFocusEnt, 1);
    }

    @Test
    public void MRL_56047_UT_1247_test_onAudioFocusRequest_4() {
        RequestObject requestObject = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN,
                TestConstants.CLIENT_ID_1);
        requestObject.setCurrentStatus(AudioModeManager.ACTION_WAIT);
        AudioStateMachine machine = mock(AudioStateMachine.class);
        mockStatic(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);
        when(machine.findBySourceId(eq(requestObject.getAudioSourceId()),
                eq(requestObject.getSessionId()))).thenReturn(requestObject);

        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                AudioModeServiceTest.class.getPackage().getName(),
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener;
        try {
            policyFocusListener = (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(
                    AudioModeService.class,
                    TestConstants.SYSTEM_FOCUS_LISTENER).get(service);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            throw new IllegalArgumentException();
        }
        policyFocusListener.onAudioFocusRequest(audioFocusEnt, 1);
    }

    @Test
    public void MRL_56047_UT_1247_test_onAudioFocusRequest_5() {

        AudioStateMachine machine = mock(AudioStateMachine.class);
        mockStatic(AudioStateMachine.class);
        BDDMockito.given(AudioStateMachine.getInstance()).willReturn(machine);

        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                AudioModeServiceTest.class.getPackage().getName(),
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener;
        try {
            policyFocusListener = (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(
                    AudioModeService.class,
                    TestConstants.SYSTEM_FOCUS_LISTENER).get(service);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            throw new IllegalArgumentException();
        }
        policyFocusListener.onAudioFocusRequest(audioFocusEnt, 1);
    }


    @Test
    public void MRL_58330_UT_001_test_notifyEndPointService_ok() throws Exception {
        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);

        IAudioModeServiceEndPointNotificationCallback callback = mock(
                IAudioModeServiceEndPointNotificationCallback.class);
        mAudioModeService.registerOnAudioModeServiceEndPointNotificationCallback(callback);
        mListener.notifyEndPointService(AudioModeManager.END_POINT_START);

        verify(callback, times(1)).dispatchNotification(AudioModeManager.END_POINT_START);
    }

    @Test
    public void MRL_58330_UT_001_test_notifyEndPointService_remoteException() throws Exception {
        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);

        IAudioModeServiceEndPointNotificationCallback callback = mock(
                IAudioModeServiceEndPointNotificationCallback.class);
        doThrow(new RemoteException()).when(callback).dispatchNotification(AudioModeManager.END_POINT_START);

        mAudioModeService.registerOnAudioModeServiceEndPointNotificationCallback(callback);
        mListener.notifyEndPointService(AudioModeManager.END_POINT_START);

        verify(mLogMock, times(1)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21E6), anyObject());
    }

    @Test
    public void MRL_58330_UT_001_test_notifyEndPointService_callbackIsNull() throws Exception {
        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);

        mListener.notifyEndPointService(AudioModeManager.END_POINT_START);

        verify(mLogMock, times(1)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21E7));
    }

    @Test
    public void MRL_58330_UT_001_test_notifyEndPointService_unregisterCheck() throws Exception {
        AudioModeConnector.IAudioStatus mListener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);

        IAudioModeServiceEndPointNotificationCallback callback = mock(
                IAudioModeServiceEndPointNotificationCallback.class);
        when(callback.asBinder()).thenReturn(new Binder());

        mAudioModeService.registerOnAudioModeServiceEndPointNotificationCallback(callback);
        mListener.notifyEndPointService(AudioModeManager.END_POINT_START);
        verify(callback, times(1)).dispatchNotification(AudioModeManager.END_POINT_START);

        mAudioModeService.unregisterOnAudioModeServiceEndPointNotificationCallback(callback);
        mListener.notifyEndPointService(AudioModeManager.END_POINT_START);
        verify(mLogMock, times(1)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21E7));
    }

    @Test
    public void MRL_58330_UT_001_test_notifyEndPointService_unregisterNotRegistered() throws Exception {
        IAudioModeServiceEndPointNotificationCallback callback = mock(
                IAudioModeServiceEndPointNotificationCallback.class);

        mAudioModeService.unregisterOnAudioModeServiceEndPointNotificationCallback(callback);

        verify(mLogMock, times(1)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21E8));
    }

    @Test
    public void MRL_58330_UT_002_test_notifyEndPointService_unregisterNotRegistered() throws Exception {
        IAudioModeServiceEndPointNotificationCallback callback = mock(
                IAudioModeServiceEndPointNotificationCallback.class);
        when(callback.asBinder()).thenReturn(new Binder()).thenReturn(new Binder());

        mAudioModeService.registerOnAudioModeServiceEndPointNotificationCallback(callback);
        mAudioModeService.unregisterOnAudioModeServiceEndPointNotificationCallback(callback);

        verify(mLogMock, times(1)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21E8));
    }

    @Test
    public void MRL_59983_UT_001_test_onReceiveInvalidCmd() throws RemoteException {
        ICpuComServiceListener.Stub stub =
                Whitebox.getInternalState(service, TestConstants.CPU_COM_SERVICE_LISTENER);
        CpuCommand command = new CpuCommand();

        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION;
        command.data = new byte[]{0, TestConstants.ILLEGAL_VALUE_1};
        stub.onReceiveCmd(command);
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21F2),
                eq(VCpuCommands.toHexString(command)), Matchers.anyBoolean(), anyString());

        command.subCmd = VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION;
        command.data = new byte[]{TestConstants.ILLEGAL_VALUE_1};
        stub.onReceiveCmd(command);
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21F2),
                eq(VCpuCommands.toHexString(command)), Matchers.anyBoolean(), anyString());

        command.subCmd = VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION;
        stub.onReceiveCmd(command);
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21F2),
                eq(VCpuCommands.toHexString(command)), Matchers.anyBoolean(), anyString());

        command.subCmd = VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_CHANGE_NOTIFICATION;
        stub.onReceiveCmd(command);
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21F2),
                eq(VCpuCommands.toHexString(command)), Matchers.anyBoolean(), anyString());

        command.subCmd = VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION;
        stub.onReceiveCmd(command);
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21F2),
                eq(VCpuCommands.toHexString(command)), Matchers.anyBoolean(), anyString());

        command.subCmd = VCpuCommands.SUBCMD_AUDIO_CANMUTE_CHANGE_NOTIFICATION;
        stub.onReceiveCmd(command);
        verify(mLogMock, timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21F2),
                eq(VCpuCommands.toHexString(command)), Matchers.anyBoolean(), anyString());
    }

    @Test
    public void MRL_59983_UT_002_test_onAppStart() throws RemoteException {
        IVehiclePowerServiceListener.Stub listener = Whitebox.getInternalState(service,
                TestConstants.VEHICLE_POWER_SERVICE_LISTENER);
        VehiclePowerServiceManager vpsm = mock(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vpsm);
        listener.onAppStart();
        verify(mLogMock,timeout(1000)).d(eq(DLog.LOG_ID_AUDIOMODESERVICE_2021));
        listener.onAppStop();
        verify(mLogMock,timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21EC));
        verify(mLogMock,timeout(1000)).i(eq(DLog.LOG_ID_AUDIOMODESERVICE_2018));
        assertTrue(service.isAudioModeManagerStopped());
    }
    @Test
    public void MRL_59983_UT_003_test_onAppRestart() throws RemoteException {
        IVehiclePowerServiceListener.Stub listener = Whitebox.getInternalState(service,
                TestConstants.VEHICLE_POWER_SERVICE_LISTENER);
        VehiclePowerServiceManager vpsm = mock(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vpsm);
        listener.onAppRestart();
        verify(mLogMock,timeout(1000)).d(eq(DLog.LOG_ID_AUDIOMODESERVICE_2021));
        listener.onAppStop();
        verify(mLogMock,timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21EC));
        verify(mLogMock,timeout(1000)).i(eq(DLog.LOG_ID_AUDIOMODESERVICE_2018));
        assertTrue(service.isAudioModeManagerStopped());
    }
    @Test
    public void MRL_59983_UT_004_test_onAppResume() throws RemoteException {
        IVehiclePowerServiceListener.Stub listener = Whitebox.getInternalState(service,
                TestConstants.VEHICLE_POWER_SERVICE_LISTENER);
        VehiclePowerServiceManager vpsm = mock(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vpsm);
        listener.onAppResume();
        verify(mLogMock,timeout(1000)).d(eq(DLog.LOG_ID_AUDIOMODESERVICE_2021));
        listener.onAppStop();
        verify(mLogMock,timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21EC));
        verify(mLogMock,timeout(1000)).i(eq(DLog.LOG_ID_AUDIOMODESERVICE_2018));
        assertTrue(service.isAudioModeManagerStopped());
    }

    @Test
    public void MRL_59983_UT_005_test_startupDuringOnAppStop() throws RemoteException {
        EQToolConnector eqToolConnector = mock(EQToolConnector.class);
        doAnswer(invocationOnMock -> {
            Thread.sleep(500);
            return null;
        }).when(eqToolConnector).stopEqToolThread();
        Whitebox.setInternalState(service,"mEqToolConnector", eqToolConnector);

        IVehiclePowerServiceListener.Stub listener = Whitebox.getInternalState(service,
                TestConstants.VEHICLE_POWER_SERVICE_LISTENER);
        VehiclePowerServiceManager vpsm = mock(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vpsm);
        listener.onAppStop();
        listener.onAppStart();
        verify(mLogMock,timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21F3));
        listener.onAppRestart();
        verify(mLogMock,timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21EA));
        listener.onAppResume();
        verify(mLogMock,timeout(1000)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21EB));
    }

    @Test
    public void MRL_3153_UT_010_test_AudioModeConnectorCallback() {
        AudioModeConnector.IAudioStatus listener = Whitebox.getInternalState(service,
                TestConstants.AUDIO_MODE_CONNECTOR_CALLBACK);
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        MediaPlayer mediaPlayerMock = mock(MediaPlayer.class);
        Whitebox.setInternalState(service, "mConfirmationTonePlayer", mediaPlayerMock);
        listener.doAction(AudioModeManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION,
                TestConstants.CLIENT_ID_1, info, null);
        verify(mediaPlayerMock, times(1)).release();
    }

    @Test
    public void MRL_61265_UT_001_test_notifyBTAudioFocusWithBTAAction_ACTION_START()
            throws Exception {
        AudioFocusInfo afiMock = mock(AudioFocusInfo.class);
        Whitebox.setInternalState(service, TestConstants.SAVED_AFI, afiMock);
        Whitebox.invokeMethod(service, TestConstants.NOTIFY_BT_AUDIO_FOCUS_WITH_BTA_ACTION,
                AudioModeManager.ACTION_START);
        verify(mLogMock, times(1)).d(DLog.LOG_ID_AUDIOMODESERVICE_2161,
                AudioManager.AUDIOFOCUS_GAIN);
    }

    @Test
    public void MRL_61265_UT_002_test_notifyBTAudioFocusWithBTAAction_ACTION_PAUSE()
            throws Exception {
        AudioFocusInfo afiMock = mock(AudioFocusInfo.class);
        Whitebox.setInternalState(service, TestConstants.SAVED_AFI, afiMock);
        Whitebox.invokeMethod(service, TestConstants.NOTIFY_BT_AUDIO_FOCUS_WITH_BTA_ACTION,
                AudioModeManager.ACTION_PAUSE);
        verify(mLogMock, times(1)).d(DLog.LOG_ID_AUDIOMODESERVICE_2161,
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT);
    }

    @Test
    public void MRL_61265_UT_003_test_notifyBTAudioFocusWithBTAAction_ACTION_STOP()
            throws Exception {
        AudioFocusInfo afiMock = mock(AudioFocusInfo.class);
        Whitebox.setInternalState(service, TestConstants.SAVED_AFI, afiMock);
        Whitebox.invokeMethod(service, TestConstants.NOTIFY_BT_AUDIO_FOCUS_WITH_BTA_ACTION,
                AudioModeManager.ACTION_STOP);
        verify(mLogMock, times(1)).d(DLog.LOG_ID_AUDIOMODESERVICE_2161,
                AudioManager.AUDIOFOCUS_LOSS);
        Assert.assertNull(Whitebox.getInternalState(service, TestConstants.SAVED_AFI));
    }

    @Test
    public void MRL_61265_UT_004_test_notifyBTAudioFocusWithBTAAction_DEFAULT()
            throws Exception {
        AudioFocusInfo afiMock = mock(AudioFocusInfo.class);
        Whitebox.setInternalState(service, TestConstants.SAVED_AFI, afiMock);
        Whitebox.invokeMethod(service, TestConstants.NOTIFY_BT_AUDIO_FOCUS_WITH_BTA_ACTION,
                TestConstants.ILLEGAL_VALUE_1);
        verify(mLogMock, times(1)).d(DLog.LOG_ID_AUDIOMODESERVICE_21F6,
                TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_61265_UT_005_test_clearBTASavedAfi_1() throws Exception {
        final int clientUid = 5;
        AudioFocusInfo afiMock = mock(AudioFocusInfo.class);
        when(afiMock.getClientUid()).thenReturn(clientUid);
        Whitebox.setInternalState(service, TestConstants.SAVED_AFI, afiMock);
        Whitebox.invokeMethod(service, TestConstants.CLEAR_BTA_SAVED_AFI,
                afiMock);
        Assert.assertNull(Whitebox.getInternalState(service, TestConstants.SAVED_AFI));
    }

    @Test
    public void MRL_61265_UT_006_test_clearBTASavedAfi_2() throws Exception {
        final int clientUid = 5;
        //afi is null route
        AudioFocusInfo afiMock = mock(AudioFocusInfo.class);
        when(afiMock.getClientUid()).thenReturn(clientUid);
        Whitebox.invokeMethod(service, TestConstants.CLEAR_BTA_SAVED_AFI,
                afiMock);
        verify(mLogMock, times(1)).i(DLog.LOG_ID_AUDIOMODESERVICE_21F5);
    }

    @Test
    public void MRL_61265_UT_007_test_clearBTASavedAfi_3() throws Exception {
        final int clientUid1 = 5;
        final int clientUid2 = 3;
        AudioFocusInfo afiMock = mock(AudioFocusInfo.class);
        when(afiMock.getClientUid()).thenReturn(clientUid1);
        Whitebox.setInternalState(service, TestConstants.SAVED_AFI, afiMock);

        AudioFocusInfo afiSecondMock = mock(AudioFocusInfo.class);
        when(afiSecondMock.getClientUid()).thenReturn(clientUid2);

        Whitebox.invokeMethod(service, TestConstants.CLEAR_BTA_SAVED_AFI,
                afiSecondMock);
        verify(mLogMock, times(1)).i(DLog.LOG_ID_AUDIOMODESERVICE_21F4);
    }

    @Test
    public void MRL_61265_UT_008_test_setSavedAfiForBTA() throws Exception {
        AudioFocusInfo afiMock = mock(AudioFocusInfo.class);
        Whitebox.invokeMethod(service, TestConstants.SET_SAVED_AFI_FOR_BTA,
                afiMock);
        AudioFocusInfo actualSavedAfi = Whitebox.getInternalState(service,
                TestConstants.SAVED_AFI);
        Assert.assertSame(afiMock, actualSavedAfi);
    }

    @Test
    public void MRL_61265_UT_009_test_notifyResultForBTAAudioFocus_REQUEST_GRANTED()
            throws Exception {
        AudioStateMachine asmMock = mock(AudioStateMachine.class);
        mockStatic(AudioStateMachine.class);
        when(AudioStateMachine.getInstance()).thenReturn(asmMock);
        when(asmMock.isAudioSourceIdActive(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA)).thenReturn(true);
        Whitebox.invokeMethod(service, TestConstants.NOTIFY_RESULT_FOR_BTA_AUDIO_FOCUS,
                mock(AudioFocusInfo.class));
        verify(mLogMock, times(1)).d(DLog.LOG_ID_AUDIOMODESERVICE_2160,
                AudioManager.AUDIOFOCUS_REQUEST_GRANTED);
    }

    @Test
    public void MRL_61265_UT_010_test_notifyResultForBTAAudioFocus_REQUEST_FAILED()
            throws Exception {
        AudioStateMachine asmMock = mock(AudioStateMachine.class);
        mockStatic(AudioStateMachine.class);
        when(AudioStateMachine.getInstance()).thenReturn(asmMock);
        when(asmMock.isAudioSourceIdActive(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA)).thenReturn(false);
        Whitebox.invokeMethod(service, TestConstants.NOTIFY_RESULT_FOR_BTA_AUDIO_FOCUS,
                mock(AudioFocusInfo.class));
        verify(mLogMock, times(1)).d(DLog.LOG_ID_AUDIOMODESERVICE_2160,
                AudioManager.AUDIOFOCUS_REQUEST_FAILED);
    }

    @Test
    public void MRL_61265_UT_011_test_onAudioFocusAbandon_clearBTASavedAfi()
            throws Exception {

        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();

        AudioFocusInfo audioFocusInfo = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                "com.android.bluetooth",
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);

        Whitebox.setInternalState(service, TestConstants.SAVED_AFI, audioFocusInfo);
        AudioPolicy.AudioPolicyFocusListener systemFocusListener =
                (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(
                        AudioModeService.class,
                        TestConstants.SYSTEM_FOCUS_LISTENER).get(service);

        systemFocusListener.onAudioFocusAbandon(audioFocusInfo);
        Assert.assertNull(Whitebox.getInternalState(service, TestConstants.SAVED_AFI));
    }

    @Test
    public void MRL_61265_UT_012_test_onAudioFocusAbandon_clearBTASavedAfi()
            throws Exception {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_ALARM).build();

        AudioFocusInfo audioFocusInfo = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                "com.android.bluetooth",
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);

        Whitebox.setInternalState(service, TestConstants.SAVED_AFI, audioFocusInfo);
        AudioPolicy.AudioPolicyFocusListener systemFocusListener =
                (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(
                        AudioModeService.class,
                        TestConstants.SYSTEM_FOCUS_LISTENER).get(service);

        systemFocusListener.onAudioFocusAbandon(audioFocusInfo);
        Assert.assertNotNull(Whitebox.getInternalState(service, TestConstants.SAVED_AFI));
    }

    @Test
    public void MRL_61265_UT_013_test_onAudioFocusAbandon_clearBTASavedAfi()
            throws Exception {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();

        AudioFocusInfo audioFocusInfo = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                "com.android.test",
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);

        Whitebox.setInternalState(service, TestConstants.SAVED_AFI, audioFocusInfo);
        AudioPolicy.AudioPolicyFocusListener systemFocusListener =
                (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(
                        AudioModeService.class,
                        TestConstants.SYSTEM_FOCUS_LISTENER).get(service);

        systemFocusListener.onAudioFocusAbandon(audioFocusInfo);
        Assert.assertNotNull(Whitebox.getInternalState(service, TestConstants.SAVED_AFI));
    }

    @Test
    public void MRL_61265_UT_012_test_onAudioFocusRequest_setSavedAfiForBTA()
            throws InterruptedException {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();

        PausableThreadPoolExecutor mExecutor = Whitebox.getInternalState(service,
                "mAudioFocusRequestExecutor");
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                "com.android.bluetooth",
                AudioManager.AUDIOFOCUS_NONE, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener = Whitebox.getInternalState(
                service, TestConstants.SYSTEM_FOCUS_LISTENER);
        policyFocusListener.onAudioFocusRequest(audioFocusEnt,
                AudioManager.AUDIOFOCUS_REQUEST_DELAYED);

       mExecutor.shutdown();
       mExecutor.awaitTermination(50, TimeUnit.MILLISECONDS);

        Assert.assertSame(audioFocusEnt,
                Whitebox.getInternalState(service, TestConstants.SAVED_AFI));
    }

    @Test
    public void MRL_61265_UT_013_test_onAudioFocusRequest() {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_ALARM).build();

        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                "com.android.bluetooth",
                AudioManager.AUDIOFOCUS_NONE, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener = Whitebox.getInternalState(
                service, TestConstants.SYSTEM_FOCUS_LISTENER);
        policyFocusListener.onAudioFocusRequest(audioFocusEnt,
                AudioManager.AUDIOFOCUS_REQUEST_DELAYED);

        Assert.assertNull(Whitebox.getInternalState(service, TestConstants.SAVED_AFI));
    }

    @Test
    public void MRL_61265_UT_014_test_onAudioFocusRequest() {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();

        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                "com.test.bluetooth",
                AudioManager.AUDIOFOCUS_NONE, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener = Whitebox.getInternalState(
                service, TestConstants.SYSTEM_FOCUS_LISTENER);
        policyFocusListener.onAudioFocusRequest(audioFocusEnt,
                AudioManager.AUDIOFOCUS_REQUEST_DELAYED);

        Assert.assertNull(Whitebox.getInternalState(service, TestConstants.SAVED_AFI));
    }

    @Test
    public void MRL_61265_UT_015_test_onAudioFocusRequest() {
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_ALARM).build();

        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                "com.test.bluetooth",
                AudioManager.AUDIOFOCUS_NONE, 1, 0, 0);
        AudioPolicy.AudioPolicyFocusListener policyFocusListener = Whitebox.getInternalState(
                service, TestConstants.SYSTEM_FOCUS_LISTENER);
        policyFocusListener.onAudioFocusRequest(audioFocusEnt,
                AudioManager.AUDIOFOCUS_REQUEST_DELAYED);

        Assert.assertNull(Whitebox.getInternalState(service, TestConstants.SAVED_AFI));
    }

    @Test
    public void MRL_61265_UT_016_test_onAudioFocusRequest() {
        //Already allocated source Id route
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_MEDIA).build();

        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                "test.package",
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);

        RequestObject rq = new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA, "sessId");
        rq.setCurrentStatus(AudioModeManager.ACTION_START);

        AudioStateMachine audioStateMachineMock = mock(AudioStateMachine.class);
        when(audioStateMachineMock.findBySourceId(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN,
                TestConstants.CLIENT_ID_1)).thenReturn(rq);

        mockStatic(AudioStateMachine.class);
        when(AudioStateMachine.getInstance()).thenReturn(audioStateMachineMock);

        AudioPolicy.AudioPolicyFocusListener policyFocusListener = Whitebox.getInternalState(
                service, TestConstants.SYSTEM_FOCUS_LISTENER);
        policyFocusListener.onAudioFocusRequest(audioFocusEnt,
                AudioManager.AUDIOFOCUS_REQUEST_DELAYED);

        verify(mLogMock, timeout(1000)).w(DLog.LOG_ID_AUDIOMODESERVICE_2069,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN);

        //else route
        rq.setCurrentStatus(AudioModeManager.ACTION_STOP);
        policyFocusListener.onAudioFocusRequest(audioFocusEnt,
                AudioManager.AUDIOFOCUS_REQUEST_DELAYED);
        verify(mLogMock, timeout(1000)).i(DLog.LOG_ID_AUDIOMODESERVICE_2114,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN,
                audioFocusEnt.getClientId());
    }

    @Test
    public void MRL_63864_UT_001_test_unblockResponseQueues() throws Exception {
        ResponseSynchronousQueue<AbstractCommand> responseQueueMock = mock(
                ResponseSynchronousQueue.class);
        when(responseQueueMock.offer(notNull(AbstractCommand.class))).thenReturn(true);

        Whitebox.setInternalState(service, TestConstants.AUDIO_SETTING_NOTIFICATION_QUEUE,
                responseQueueMock);
        Whitebox.setInternalState(service, TestConstants.VOLUME_GETTING_RESPONSE_QUEUE,
                responseQueueMock);
        Whitebox.setInternalState(service, TestConstants.AUDIO_MODE_STATE_NOTIFICATION_QUEUE,
                responseQueueMock);
        Whitebox.setInternalState(service, TestConstants.LAST_AUDIO_INFORMATION_NOTIFICATION_QUEUE,
                responseQueueMock);
        Whitebox.setInternalState(service, TestConstants.MUTE_STATE_GETTING_RESPONSE_QUEUE,
                responseQueueMock);
        Whitebox.setInternalState(service, TestConstants.VOLUME_CHANGE_IGNORING_RESPONSE_QUEUE,
                responseQueueMock);
        Whitebox.setInternalState(service, TestConstants.SIGNAL_SOURCE_STATE_RESPONSE_QUEUE,
                responseQueueMock);
        Whitebox.setInternalState(service, TestConstants.EQ_PARAMETER_RESPONSE_QUEUE,
                responseQueueMock);
        Whitebox.setInternalState(service, TestConstants.CONF_TONE_STATE_RESPONSE_QUEUE,
                responseQueueMock);
        Whitebox.setInternalState(service, TestConstants.ALARM_GETTING_RESPONSE_QUEUE,
                responseQueueMock);

        Whitebox.invokeMethod(service, "unblockResponseQueues");
        verify(mLogMock, times(0)).d(DLog.LOG_ID_AUDIOMODESERVICE_21E5);
    }

    @Test
    public void MRL_44745_UT_001_test_notifyAmpSurroundAvailableStateListeners() throws Exception {
        SynchronousQueue<AmpSurroundAvailableNotification> queue = mock(SynchronousQueue.class);
        RemoteCallbackList<IAudioModeServiceIntegerCallback> callbackList
                = mock(RemoteCallbackList.class);
        IAudioModeServiceIntegerCallback callback = mock(IAudioModeServiceIntegerCallback.class);
        AmpSurroundAvailableNotification notification
                = mock(AmpSurroundAvailableNotification.class);
        Whitebox.setInternalState(service, TestConstants.AMP_SURROUND_NOTIFICATION_QUEUE, queue);
        Whitebox.setInternalState(
                service, TestConstants.AMP_SURROUND_NOTIFICATION_LISTENERS, callbackList);
        doReturn(true).when(queue).offer(anyObject(), anyInt(), any(TimeUnit.class));
        Whitebox.invokeMethod(service, TestConstants.NOTIFY_AMP_SURROUND_LISTENERS, notification);
        verify(queue).offer(anyObject(), anyInt(), any(TimeUnit.class));
        verifyNoMoreInteractions(callbackList);

        doReturn(callback).when(callbackList).getBroadcastItem(anyInt());
        doReturn(false).when(queue).offer(anyObject(), anyInt(), any(TimeUnit.class));
        doReturn(1).when(callbackList).beginBroadcast();
        Whitebox.invokeMethod(service, TestConstants.NOTIFY_AMP_SURROUND_LISTENERS, notification);
        verify(queue, times(2)).offer(anyObject(), anyInt(), any(TimeUnit.class));
        verify(callbackList).beginBroadcast();
        verify(callbackList).getBroadcastItem(anyInt());
        verify(callbackList).finishBroadcast();
        verify(callback).onSuccess(anyInt());

        doThrow(new RemoteException()).when(callback).onSuccess(anyInt());
        Whitebox.invokeMethod(service, TestConstants.NOTIFY_AMP_SURROUND_LISTENERS, notification);
    }

    @Test
    public void MRL_44745_UT_002_test_requestSurroundSoundAvailable() throws Exception {
        AudioModeService serviceSpy = spy(service);
        service.setAudioModeManagerState(AudioModeService.AMM_STOPPED);
        mAudioModeService.requestSurroundSoundAvailable(anyObject());
        verify(mLogMock).i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        PausableThreadPoolExecutor executor = mock(PausableThreadPoolExecutor.class);
        Whitebox.setInternalState(serviceSpy, TestConstants.THREADPOOLEXECUTOR, executor);
        Whitebox.setInternalState(service, TestConstants.THREADPOOLEXECUTOR, executor);
        mAudioModeService.requestSurroundSoundAvailable(anyObject());
        verify(executor).execute(anyObject());
    }

    @Test
    public void MRL_44745_UT_003_test_registerOnSurroundSoundAvailableListener() throws Exception {
        RemoteCallbackList<AmpSurroundAvailableNotification> list = mock(RemoteCallbackList.class);
        Whitebox.setInternalState(service, TestConstants.AMP_SURROUND_NOTIFICATION_LISTENERS, list);
        mAudioModeService.registerOnSurroundSoundAvailableListener(anyObject());
        verify(list).register(anyObject());
    }

    @Test
    public void MRL_44745_UT_004_test_unregisterOnSurroundSoundAvailableListener()
            throws Exception {
        RemoteCallbackList<AmpSurroundAvailableNotification> list = mock(RemoteCallbackList.class);
        Whitebox.setInternalState(service, TestConstants.AMP_SURROUND_NOTIFICATION_LISTENERS, list);
        mAudioModeService.unregisterOnSurroundSoundAvailableListener(anyObject());
        verify(list).unregister(anyObject());
    }

    @Test
    public void MRL_69803_UT_001_test_registerOnAudioSettingsChangedListener() throws Exception {
        RemoteCallbackList<IAudioModeServiceAudioSettingsCallback> list
                = mock(RemoteCallbackList.class);
        Whitebox.setInternalState(service, "mOnAudioSettingsChangedListeners", list);
        mAudioModeService.registerOnAudioSettingsChangedListener(anyObject());
        verify(list).register(anyObject());
    }

    @Test
    public void MRL_69803_UT_002_test_unregisterOnAudioSettingsChangedListener()
            throws Exception {
        RemoteCallbackList<IAudioModeServiceAudioSettingsCallback> list
                = mock(RemoteCallbackList.class);
        Whitebox.setInternalState(service, "mOnAudioSettingsChangedListeners", list);
        mAudioModeService.unregisterOnAudioSettingsChangedListener(anyObject());
        verify(list).unregister(anyObject());
    }

    @Test
    public void MRL_63238_UT_001_test_themedSoundsEnabled_1() throws Exception {
        //VehicleConfigManager is null route
        mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        boolean actual = Whitebox.invokeMethod(service,
                TestConstants.THEMED_SOUNDS_ENABLED);
        Assert.assertFalse(actual);
        verify(mLogMock, times(1)).w(DLog.LOG_ID_AUDIOMODESERVICE_2207);
    }

    @Test
    public void MRL_67618_UT_002_test_themedSoundsEnabled_2() throws Exception {
        //Can't get PROXI_THEMED_SOUNDS
        VehicleConfigManager vehicleConfigManagerMock = mock(VehicleConfigManager.class);
        doAnswer((InvocationOnMock invocation) -> {
            return Error.ERR_FAILED;
        }).when(vehicleConfigManagerMock).getByte(eq("PROXI_THEMED_SOUNDS"),
                any(VCByte.class));

        mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManagerMock);

        boolean actual = Whitebox.invokeMethod(service,
                TestConstants.THEMED_SOUNDS_ENABLED);
        Assert.assertFalse(actual);
        verify(mLogMock, times(1)).w(DLog.LOG_ID_AUDIOMODESERVICE_2206);
    }

    @Test
    public void MRL_67618_UT_003_test_themedSoundsEnabled_3() throws Exception {
        //PROXI_THEMED_SOUNDS = [Fiat Latam]
        VehicleConfigManager vehicleConfigManagerMock = mock(VehicleConfigManager.class);
        doAnswer((InvocationOnMock invocation) -> {
            VCByte vcByte = (VCByte) invocation.getArguments()[1];
            vcByte.value = TestConstants.THEMED_SOUND_FIAT_LATAM;
            return Error.ERR_SUCCESS;
        }).when(vehicleConfigManagerMock).getByte(eq("PROXI_THEMED_SOUNDS"),
                any(VCByte.class));

        mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManagerMock);

        boolean actual = Whitebox.invokeMethod(service,
                TestConstants.THEMED_SOUNDS_ENABLED);
        Assert.assertTrue(actual);
    }

    @Test
    public void MRL_67618_UT_004_test_themedSoundsEnabled_4() throws Exception {
        //PROXI_THEMED_SOUNDS != [Fiat Latam]
        VehicleConfigManager vehicleConfigManagerMock = mock(VehicleConfigManager.class);
        doAnswer((InvocationOnMock invocation) -> {
            VCByte vcByte = (VCByte) invocation.getArguments()[1];
            vcByte.value = TestConstants.THEMED_SOUND_FIAT_LATAM - 1;
            return Error.ERR_SUCCESS;
        }).when(vehicleConfigManagerMock).getByte(eq("PROXI_THEMED_SOUNDS"),
                any(VCByte.class));

        mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManagerMock);

        boolean actual = Whitebox.invokeMethod(service,
                TestConstants.THEMED_SOUNDS_ENABLED);
        Assert.assertFalse(actual);
    }

    @Test
    public void MRL_67618_UT_005_test_coldboot() throws Exception {
        VehicleConfigManager vehicleConfigManagerMock = mock(VehicleConfigManager.class);
        doAnswer((InvocationOnMock invocation) -> {
            VCByte vcByte = (VCByte) invocation.getArguments()[1];
            vcByte.value = TestConstants.THEMED_SOUND_FIAT_LATAM;
            return Error.ERR_SUCCESS;
        }).when(vehicleConfigManagerMock).getByte(eq("PROXI_THEMED_SOUNDS"),
                any(VCByte.class));
        when(vehicleConfigManagerMock.getString(anyString(),
                any(VCString.class))).thenCallRealMethod();

        mockQueueWithResponse(TestConstants.AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE, null);
        mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManagerMock);

        Whitebox.invokeMethod(service, "coldboot");
        verify(vehicleConfigManagerMock, times(1))
                .getByte(eq("PROXI_THEMED_SOUNDS"), any(VCByte.class));
    }

    @Test
    public void MRL_67618_UT_006_test_connectToVehicleConfigService() throws Exception {
        mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mMockedESM);
        when(mMockedESM.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(
                mock(Binder.class));
        Whitebox.invokeMethod(service, "connectToVehicleConfigService");
        verify(mLogMock, times(0)).e(DLog.LOG_ID_AUDIOMODESERVICE_2209);
    }

    @Test
    public void MRL_72956_UT_001_test_vrBlowerSettingEnabled() throws Exception {
        VehicleConfigManager manager = mock(VehicleConfigManager.class);
        mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        assertFalse(Whitebox.invokeMethod(service, TestConstants.VR_BLOWER_SETTING_ENABLED));
        when(VehicleConfigManager.getInstance()).thenReturn(manager);
        doReturn(Error.ERR_FAILED).when(manager)
                .getString(eq("VEHICLE_MODEL"), isA(VCString.class));
        assertFalse(Whitebox.invokeMethod(service, TestConstants.VR_BLOWER_SETTING_ENABLED));
        doReturn(Error.ERR_SUCCESS).when(manager)
                .getString(eq("VEHICLE_MODEL"), isA(VCString.class));
        doAnswer((InvocationOnMock invocation) -> {
            VCString string = (VCString)invocation.getArguments()[1];
            string.value = "null";
            return Error.ERR_SUCCESS;
        }).when(manager).getString(eq("VEHICLE_MODEL"), isA(VCString.class));
        assertFalse(Whitebox.invokeMethod(service, TestConstants.VR_BLOWER_SETTING_ENABLED));
        doAnswer((InvocationOnMock invocation) -> {
            VCString string = (VCString)invocation.getArguments()[1];
            string.value = "DT";
            return Error.ERR_SUCCESS;
        }).when(manager).getString(eq("VEHICLE_MODEL"), isA(VCString.class));
        assertTrue(Whitebox.invokeMethod(service, TestConstants.VR_BLOWER_SETTING_ENABLED));
        doAnswer((InvocationOnMock invocation) -> {
            VCString string = (VCString)invocation.getArguments()[1];
            string.value = "RU";
            return Error.ERR_SUCCESS;
        }).when(manager).getString(eq("VEHICLE_MODEL"), isA(VCString.class));
        assertTrue(Whitebox.invokeMethod(service, TestConstants.VR_BLOWER_SETTING_ENABLED));
        doAnswer((InvocationOnMock invocation) -> {
            VCString string = (VCString)invocation.getArguments()[1];
            string.value = "DJ/D2";
            return Error.ERR_SUCCESS;
        }).when(manager).getString(eq("VEHICLE_MODEL"), isA(VCString.class));
        assertTrue(Whitebox.invokeMethod(service, TestConstants.VR_BLOWER_SETTING_ENABLED));
        doAnswer((InvocationOnMock invocation) -> {
            VCString string = (VCString)invocation.getArguments()[1];
            string.value = "";
            return Error.ERR_SUCCESS;
        }).when(manager).getString(eq("VEHICLE_MODEL"), isA(VCString.class));
        assertFalse(Whitebox.invokeMethod(service, TestConstants.VR_BLOWER_SETTING_ENABLED));
    }

    @Test
    public void MRL_72956_UT_002_test_sendVrBlowerSettingRequest() throws Exception {
        ResponseSynchronousQueue<VrBlowerSettingResponse> queue =
                new ResponseSynchronousQueue<>(true);
        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(6);
        Whitebox.setInternalState(service, TestConstants.VR_BLOWER_SETTING_RESPONSE_QUEUE, queue);
        doAnswer((InvocationOnMock invocation) -> {
            VrBlowerSettingRequest request = (VrBlowerSettingRequest)invocation.getArguments()[0];
            assertEquals(VrBlowerSettingRequest.STATUS_NOT_ACTIVE, request.getStatus());
            assertEquals(VCpuCommands.CMD_VFUNC, request.cmd);
            Thread.sleep(1000);
            return null;
        }).doAnswer((InvocationOnMock invocation) -> {
            VrBlowerSettingRequest request = (VrBlowerSettingRequest)invocation.getArguments()[0];
            assertEquals(VrBlowerSettingRequest.STATUS_NOT_ACTIVE, request.getStatus());
            assertEquals(VCpuCommands.CMD_VFUNC, request.cmd);
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_VFUNC;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_RESPONSE;
            cpuCommand.data = new byte[]{VrBlowerSettingResponse.STATUS_ACTIVE};
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).doAnswer((InvocationOnMock invocation) -> {
            VrBlowerSettingRequest request = (VrBlowerSettingRequest)invocation.getArguments()[0];
            assertEquals(VrBlowerSettingRequest.STATUS_NOT_ACTIVE, request.getStatus());
            assertEquals(VCpuCommands.CMD_VFUNC, request.cmd);
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_VFUNC;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_RESPONSE;
            cpuCommand.data = new byte[]{VrBlowerSettingResponse.STATUS_NOT_ACTIVE};
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(mCpuComManager).sendCmd(isA(VrBlowerSettingRequest.class));
        Whitebox.invokeMethod(service, TestConstants.SEND_VR_BLOWER_REQUEST,
                VrBlowerSettingRequest.STATUS_NOT_ACTIVE);
        doAnswer((InvocationOnMock invocation) -> {
            VrBlowerSettingRequest request = (VrBlowerSettingRequest)invocation.getArguments()[0];
            assertEquals(VrBlowerSettingRequest.STATUS_ACTIVE, request.getStatus());
            assertEquals(VCpuCommands.CMD_VFUNC, request.cmd);
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_VFUNC;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_RESPONSE;
            cpuCommand.data = new byte[]{VrBlowerSettingResponse.STATUS_NOT_ACTIVE};
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(mCpuComManager).sendCmd(isA(VrBlowerSettingRequest.class));
        Whitebox.invokeMethod(service, TestConstants.SEND_VR_BLOWER_REQUEST,
                VrBlowerSettingRequest.STATUS_ACTIVE);
    }

    @Test
    public void MRL_72956_UT_004_test_startInterruptVrBlowerSettingRequest() throws Exception {
        ResponseSynchronousQueue<VrBlowerSettingResponse> queue =
                new ResponseSynchronousQueue<>(true);
        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(6);
        Whitebox.setInternalState(service, TestConstants.VR_BLOWER_SETTING_RESPONSE_QUEUE, queue);
        Whitebox.setInternalState(service, TestConstants.IS_VR_BLOWER_SETTINGS_ENABLED, true);
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        doAnswer((InvocationOnMock invocation) -> {
            VrBlowerSettingRequest request = (VrBlowerSettingRequest)invocation.getArguments()[0];
            assertEquals(VrBlowerSettingRequest.STATUS_ACTIVE, request.getStatus());
            assertEquals(VCpuCommands.CMD_VFUNC, request.cmd);
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_VFUNC;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_RESPONSE;
            cpuCommand.data = new byte[]{VrBlowerSettingResponse.STATUS_ACTIVE};
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(mCpuComManager).sendCmd(isA(VrBlowerSettingRequest.class));
        mAudioModeService.startInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION,
                mock(IAudioModeServiceInformationCallback.class), TestConstants.CLIENT_ID_1);
    }

    @Test
    public void MRL_72956_UT_004_test_stopInterruptVrBlowerSettingRequest() throws Exception {
        ResponseSynchronousQueue<VrBlowerSettingResponse> queue =
                new ResponseSynchronousQueue<>(true);
        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(6);
        Whitebox.setInternalState(service, TestConstants.VR_BLOWER_SETTING_RESPONSE_QUEUE, queue);
        Whitebox.setInternalState(service, TestConstants.IS_VR_BLOWER_SETTINGS_ENABLED, true);
        service.setAudioModeManagerState(AudioModeService.AMM_STARTED);
        doAnswer((InvocationOnMock invocation) -> {
            VrBlowerSettingRequest request = (VrBlowerSettingRequest)invocation.getArguments()[0];
            assertEquals(VrBlowerSettingRequest.STATUS_NOT_ACTIVE, request.getStatus());
            assertEquals(VCpuCommands.CMD_VFUNC, request.cmd);
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_VFUNC;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_RESPONSE;
            cpuCommand.data = new byte[]{VrBlowerSettingResponse.STATUS_NOT_ACTIVE};
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(mCpuComManager).sendCmd(isA(VrBlowerSettingRequest.class));
        mAudioModeService.stopInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION,
                mock(IAudioModeServiceInformationCallback.class), TestConstants.CLIENT_ID_1);
    }

    @Test
    public void MRL_72956_UT_005_test_shouldSendVrBlowerSettingRequest() throws Exception {
        Whitebox.setInternalState(service, TestConstants.IS_VR_BLOWER_SETTINGS_ENABLED, false);
        assertFalse(Whitebox.invokeMethod(service, TestConstants.SHOULD_SEND_VR_BLOWER_REQUEST,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION));
        Whitebox.setInternalState(service, TestConstants.IS_VR_BLOWER_SETTINGS_ENABLED, true);
        assertFalse(Whitebox.invokeMethod(service, TestConstants.SHOULD_SEND_VR_BLOWER_REQUEST,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME));
        assertTrue(Whitebox.invokeMethod(service, TestConstants.SHOULD_SEND_VR_BLOWER_REQUEST,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION));
    }

    @Test
    public void REF_23662_UT_002_test_notifyAudioSettingsChangedListeners() throws Exception {
        AudioModeManager.AudioSettings settings = new AudioModeManager.AudioSettings();
        Whitebox.setInternalState(service, TestConstants.AUDIO_SETTINGS, settings);

        RemoteCallbackList<IAudioModeServiceAudioSettingsCallback> list
                = mock(RemoteCallbackList.class);
        when(list.beginBroadcast()).thenReturn(1);

        IAudioModeServiceAudioSettingsCallback callback
                = mock(IAudioModeServiceAudioSettingsCallback.class);
        when(list.getBroadcastItem(0)).thenReturn(callback);

        Whitebox.setInternalState(service, "mOnAudioSettingsChangedListeners", list);

        Whitebox.invokeMethod(service, TestConstants.NOTIFY_AUDIO_SETTINGS_LISTENERS);
        verify(list.getBroadcastItem(0),
                times(1)).onSuccess(settings);
    }

    @Test
    public void CACSS_16124_UT_001_test_isGen5FeaturesActive_VehicleConfigManager_null()
            throws Exception {
        mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        assertFalse(Whitebox.invokeMethod(service, TestConstants.GEN5_FEATURES_ACTIVE));
        verify(mLogMock).w(DLog.LOG_ID_AUDIOMODESERVICE_2212);
    }

    @Test
    public void CACSS_16124_UT_002_test_isGen5FeaturesActive_unable_to_get_VEHICLE_MODEL()
            throws Exception {
        mockStatic(VehicleConfigManager.class);
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        doAnswer((InvocationOnMock invocation) -> {
            VCString vcString =
                    (VCString) invocation.getArguments()[1];
            vcString.value = "DT";
            return Error.ERR_FAILED;
        }).when(vehicleConfigManager).getString(anyString(), any(VCString.class));
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);

        assertFalse(Whitebox.invokeMethod(service, TestConstants.GEN5_FEATURES_ACTIVE));
        verify(mLogMock).w(DLog.LOG_ID_AUDIOMODESERVICE_2210);
    }

    @Test
    public void CACSS_16124_UT_003_test_isGen5FeaturesActive_unable_to_get_CAN_ARCHI()
            throws Exception {
        mockStatic(VehicleConfigManager.class);
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        doAnswer((InvocationOnMock invocation) -> {
            VCString vcString =
                    (VCString) invocation.getArguments()[1];
            vcString.value = "DT";
            return Error.ERR_SUCCESS;
        }).when(vehicleConfigManager).getString(anyString(), any(VCString.class));
        doAnswer((InvocationOnMock invocation) -> {
            VCByte vcByte =
                    (VCByte) invocation.getArguments()[1];
            vcByte.value = TestConstants.CAN_ARCHI_ATLHI;
            return Error.ERR_FAILED;
        }).when(vehicleConfigManager).getByte(anyString(), any(VCByte.class));
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);

        assertFalse(Whitebox.invokeMethod(service, TestConstants.GEN5_FEATURES_ACTIVE));
        verify(mLogMock).w(DLog.LOG_ID_AUDIOMODESERVICE_2211);
    }

    @Test
    public void CACSS_16124_UT_004_test_isGen5FeaturesActive_not_GEN5()
            throws Exception {
        mockStatic(VehicleConfigManager.class);
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        doAnswer((InvocationOnMock invocation) -> {
            VCString vcString =
                    (VCString) invocation.getArguments()[1];
            vcString.value = "RU";
            return Error.ERR_SUCCESS;
        }).when(vehicleConfigManager).getString(anyString(), any(VCString.class));
        doAnswer((InvocationOnMock invocation) -> {
            VCByte vcByte =
                    (VCByte) invocation.getArguments()[1];
            vcByte.value = TestConstants.CAN_ARCHI_ATLHI;
            return Error.ERR_SUCCESS;
        }).when(vehicleConfigManager).getByte(anyString(), any(VCByte.class));
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);

        assertFalse(Whitebox.invokeMethod(service, TestConstants.GEN5_FEATURES_ACTIVE));
    }

    @Test
    public void CACSS_16124_UT_005_test_isGen5FeaturesActive_not_GEN5()
            throws Exception {
        mockStatic(VehicleConfigManager.class);
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        doAnswer((InvocationOnMock invocation) -> {
            VCString vcString =
                    (VCString) invocation.getArguments()[1];
            vcString.value = "DT";
            return Error.ERR_SUCCESS;
        }).when(vehicleConfigManager).getString(anyString(), any(VCString.class));
        doAnswer((InvocationOnMock invocation) -> {
            VCByte vcByte =
                    (VCByte) invocation.getArguments()[1];
            vcByte.value = TestConstants.CAN_ARCHI_PNET;
            return Error.ERR_SUCCESS;
        }).when(vehicleConfigManager).getByte(anyString(), any(VCByte.class));
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);

        assertFalse(Whitebox.invokeMethod(service, TestConstants.GEN5_FEATURES_ACTIVE));
    }

    @Test
    public void CACSS_16124_UT_006_test_isGen5FeaturesActive_GEN5()
            throws Exception {
        mockStatic(VehicleConfigManager.class);
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        doAnswer((InvocationOnMock invocation) -> {
            VCString vcString =
                    (VCString) invocation.getArguments()[1];
            vcString.value = "DT";
            return Error.ERR_SUCCESS;
        }).when(vehicleConfigManager).getString(anyString(), any(VCString.class));
        doAnswer((InvocationOnMock invocation) -> {
            VCByte vcByte =
                    (VCByte) invocation.getArguments()[1];
            vcByte.value = TestConstants.CAN_ARCHI_ATLHI;
            return Error.ERR_SUCCESS;
        }).when(vehicleConfigManager).getByte(anyString(), any(VCByte.class));
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);

        assertTrue(Whitebox.invokeMethod(service, TestConstants.GEN5_FEATURES_ACTIVE));
    }

    @Test
    public void CACSS_16124_UT_007_test_registerOnAudioModeServiceEndPointNotificationCallback()
            throws Exception {
        switchGen5Features(service, true);
        IAudioModeServiceEndPointNotificationCallback callback = mock(
                IAudioModeServiceEndPointNotificationCallback.class);
        when(mAudioModeConnector.isAudioSourceActive(anyInt(), anyInt())).thenReturn(true);
        mAudioModeService.registerOnAudioModeServiceEndPointNotificationCallback(callback);

        verify(callback).dispatchNotification(AudioModeManager.END_POINT_START);
    }

    @Test
    public void CACSS_16124_UT_008_test_registerOnAudioModeServiceEndPointNotificationCallback()
            throws Exception {
        switchGen5Features(service, true);
        IAudioModeServiceEndPointNotificationCallback callback = mock(
                IAudioModeServiceEndPointNotificationCallback.class);
        mAudioModeService.registerOnAudioModeServiceEndPointNotificationCallback(callback);

        verify(callback, never()).dispatchNotification(AudioModeManager.END_POINT_START);
    }

    @Test
    public void CACSS_17164_UT_01_test_vrBlowerSettingEnabled_gen5() throws Exception {
        final byte CAN_ARCHI_ATLHI = (byte) 0x02;
        VehicleConfigManager manager = mock(VehicleConfigManager.class);
        mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(manager);
        doAnswer((InvocationOnMock invocation) -> {
            VCByte arch = (VCByte)invocation.getArguments()[1];
            arch.value = CAN_ARCHI_ATLHI;
            return Error.ERR_SUCCESS;
        }).when(manager).getByte(eq("CAN_ARCHI"), isA(VCByte.class));
        doAnswer((InvocationOnMock invocation) -> {
            VCString string = (VCString)invocation.getArguments()[1];
            string.value = "DT";
            return Error.ERR_SUCCESS;
        }).when(manager).getString(eq("VEHICLE_MODEL"), isA(VCString.class));
        switchGen5Features(service, true);
        assertFalse(Whitebox.invokeMethod(service, TestConstants.VR_BLOWER_SETTING_ENABLED));
    }
}
