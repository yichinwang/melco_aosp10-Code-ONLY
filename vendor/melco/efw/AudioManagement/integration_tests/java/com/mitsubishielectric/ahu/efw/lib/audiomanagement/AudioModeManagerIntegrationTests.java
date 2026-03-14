/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyList;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Matchers.isA;
import static org.mockito.Matchers.notNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;

import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusInfo;
import android.media.AudioManager;
import android.media.audiopolicy.AudioPolicy;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeService;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.PausableThreadPoolExecutor;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.ResponseSynchronousQueue;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractVolumeGroupCommand;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeManagerControlNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeManagerControlResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeStateNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingControlRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.ConfirmationTonesPlayRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.ConfirmationTonesPlayResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EntertainmentAndInformationAlertsPlayRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EntertainmentAndInformationAlertsPlayResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EqParameterRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InfoControl;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InformationInterruptRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InformationInterruptResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.LastAudioInformationGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteControlRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateGettingResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.RingtoneMuteControlRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SignalSourceChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SourceChangeRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SourceChangeStartNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeIgnoringRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeIgnoringResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeControlRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeGettingResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VrBlowerSettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VrBlowerSettingResponse;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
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
import org.mockito.invocation.InvocationOnMock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IAudioModeService.Stub.class, CpuComManager.class, ExtSrvManager.class,
        VehiclePowerServiceManager.class, DLog.class, RequestObject.class})
public class AudioModeManagerIntegrationTests {
    IBinder mIBinderMock;
    IBinder mIBinderCpuCom;
    IBinder mIBinderMockESM;
    IBinder mIBinderMockVPS;
    IBinder mIBinderMockEIKS;
    private AudioModeService mAudioModeService;
    private IAudioModeService.Stub mIAudioModeServiceStub;
    private ICpuComServiceListener.Stub mICpuComServiceListener;
    private ICpuComServiceListener.Stub mICpuComServiceListenerEnt;
    private ICpuComServiceListener.Stub mICpuComServiceListenerInf;
    private IVehiclePowerServiceListener mVehiclePowerServiceListener;

    private DLog mLogMock = null;

    //Startup services
    private CpuComManager mCpuComManager;
    private VehiclePowerServiceManager mVehiclePowerServiceManager;
    private ExtSrvManager mExtSrvManager;
    private VCPUEmulator mVcpuEmulator;
    private ExecutorService mExecutorVPS;

    private PausableThreadPoolExecutor mThreadPoolExecutor;
    private PausableThreadPoolExecutor mSingleThreadPoolExecutor;


    private void clearAll() {
        mIBinderMock = null;
        mIBinderCpuCom = null;
        mIBinderMockESM = null;
        mIBinderMockVPS = null;
        mIBinderMockEIKS = null;
        mAudioModeService = null;
        mIAudioModeServiceStub = null;
        mICpuComServiceListener = null;
        mICpuComServiceListenerEnt = null;
        mICpuComServiceListenerInf = null;
        mVehiclePowerServiceListener = null;
        mCpuComManager = null;
        mVehiclePowerServiceManager = null;
        mExtSrvManager = null;
        mVcpuEmulator = null;
        mExecutorVPS = null;
        mThreadPoolExecutor.shutdown();
        mSingleThreadPoolExecutor.shutdown();
        try {
            mThreadPoolExecutor.awaitTermination(2, TimeUnit.SECONDS);
            mSingleThreadPoolExecutor.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        mThreadPoolExecutor = null;
        mSingleThreadPoolExecutor = null;
    }

    /**
     * For useful testing, we simulate working of AudioModeService For this we mocked all services
     * and add vcpu emulator to send notification from vcpu
     */
    private void startAudioModeService() throws Exception {
        try {
            mockStartupServices();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        mVcpuEmulator = new VCPUEmulator();
        Intent mockedIntent = mock(Intent.class);
        Bundle mockedBundle = mock(Bundle.class);
        PowerMockito.when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        PowerMockito.when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        mVcpuEmulator.processAmmServiceStart();
        mAudioModeService = new AudioModeService();
        Whitebox.setInternalState(mAudioModeService, "mThreadPoolExecutor", mThreadPoolExecutor);
        Whitebox.setInternalState(mAudioModeService, "mSingleThreadPoolExecutor",
                mSingleThreadPoolExecutor);
        mAudioModeService.onCreate();
        Whitebox.invokeMethod(mAudioModeService, TestConstants.SET_AMM_STATE,
                TestConstants.AMM_STARTED);

        int result = mAudioModeService.onStartCommand(mockedIntent, 0, 0);
        assertEquals(Service.START_STICKY, result);
    }

    public void switchGen5Features(AudioModeService obj, boolean isActive) {
        Whitebox.setInternalState(obj, "mIsGen5FeaturesActive", isActive);
        Whitebox.setInternalState(
                Whitebox.getInternalState(mAudioModeService, TestConstants.AUDIO_MODE_CONNECTOR),
                "mIsGen5FeaturesActive", isActive);
    }

    /**
     * Here we mocked all services and added implementation for methods of these services
     *
     * @throws RemoteException
     */
    private void mockStartupServices() throws RemoteException {
        //mock Services and Binders
        mockStatic(ExtSrvManager.class);
        mockStatic(CpuComManager.class);
        mockStatic(VehiclePowerServiceManager.class);
        mIBinderCpuCom = mock(IBinder.class);
        mIBinderMockESM = mock(IBinder.class);
        mIBinderMockVPS = mock(IBinder.class);
        mIBinderMockEIKS = mock(IBinder.class);
        mExtSrvManager = mock(ExtSrvManager.class);
        mCpuComManager = mock(CpuComManager.class);
        mVehiclePowerServiceManager = mock(VehiclePowerServiceManager.class);

        mockExtServMng();
        mockCpuComMng();
        mockVhcPwrServMng();
    }

    /**
     * Extended Service Manager stores binder of AMService. We receive AMService binder with
     * implementation and store here into mIAudioModeServiceStub. This binder is used into
     * AudioModeManager.
     */
    private void mockExtServMng() {
        when(mExtSrvManager.getService(Const.CPU_COM_SERVICE)).thenReturn(mIBinderCpuCom);
        when(mExtSrvManager.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(mIBinderMockVPS);

        Mockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        //For "implement" mocked methods we use doAnswer. We define when this code has been invoked.
        //(InvocationOnMock invocation) is array of arguments, which were passed to the calling
        // method. Using spy() we can check object state and all methods which were called
        doAnswer((InvocationOnMock invocation) -> {
            mIAudioModeServiceStub = spy((IAudioModeService.Stub) invocation.getArguments()[1]);
            return null;
        }).when(mExtSrvManager).addService(eq(Const.AUDIO_MODE_SERVICE),
                isA(IAudioModeService.Stub.class));
    }

    /**
     * CpuComManager is used for communication with V-CPU. We implement listeners for CpuComMng into
     * AudioModeService,InformationSequenceProcessor, EntertainmentSequenceProcessor. For emulating
     * of vcpu working we get these listeners with implementation.
     */
    private void mockCpuComMng() {
        Mockito.when(CpuComManager.getInstance()).thenReturn(mCpuComManager);
        doAnswer((InvocationOnMock invocation) -> {
            mICpuComServiceListener =
                    (ICpuComServiceListener.Stub) invocation.getArguments()[1];
            return null;
        }).when(mCpuComManager).subscribeListCB(anyList(), notNull(ICpuComServiceListener.class));

        doAnswer((InvocationOnMock invocation) -> {
            mICpuComServiceListenerInf =
                    (ICpuComServiceListener.Stub) invocation.getArguments()[1];
            return null;
        }).when(mCpuComManager).subscribeCB(isA(InformationInterruptResponse.class),
                notNull(ICpuComServiceListener.class));

        doAnswer((InvocationOnMock invocation) -> {
            mICpuComServiceListenerEnt =
                    (ICpuComServiceListener.Stub) invocation.getArguments()[1];
            return null;
        }).when(mCpuComManager).subscribeCB(isA(SourceChangeStartNotification.class),
                notNull(ICpuComServiceListener.class));
    }

    /**
     * Vehicle Power Service Manager is used for notification AMM about changes of power mode. This
     * manager Starts, Stops, Restarts, Resumes AmService. We get implementation of listener for
     * this service and store here.
     *
     * @throws RemoteException
     */
    private void mockVhcPwrServMng() throws RemoteException {
        Mockito.when(VehiclePowerServiceManager.getInstance()).thenReturn(
                mVehiclePowerServiceManager);
        doAnswer((InvocationOnMock invocation) -> {
            mVehiclePowerServiceListener =
                    (IVehiclePowerServiceListener.Stub) invocation.getArguments()[0];
            mExecutorVPS.submit(() -> {
                try {
                    mVehiclePowerServiceListener.onAppStart();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            });
            return null;
        }).when(mVehiclePowerServiceManager).subscribeFWService(
                notNull(IVehiclePowerServiceListener.class), anyString());
    }

    private AudioModeManager getAmmInstance() {
        AudioModeManager.setBinder(mIBinderMock);
        AudioModeManager audioModeManager = AudioModeManager.getInstance();
        Assert.assertNotNull(audioModeManager);
        return audioModeManager;
    }

    /**
     * This method is called every time before every test. For each test we start AM service
     */
    @Before
    public void preconditions() throws Exception {
        mLogMock = mock(DLog.class);
        Thread.sleep(50);
        mExecutorVPS = Executors.newSingleThreadExecutor();
        mThreadPoolExecutor =
                PausableThreadPoolExecutor.newThreadPoolExecutor(5);
        mSingleThreadPoolExecutor =
                PausableThreadPoolExecutor.newThreadPoolExecutor(1);
        mockStatic(DLog.class);
        when(DLog.getInstanceForAudModeSrv()).thenReturn(mLogMock);
        when(DLog.getInstanceForAudModeMgr()).thenReturn(mLogMock);
        Thread.sleep(50);
        startAudioModeService();
        Thread.sleep(50);
        mIBinderMock = mock(IBinder.class);
        mockStatic(IAudioModeService.Stub.class);
        Mockito.when(IAudioModeService.Stub.asInterface(mIBinderMock)).thenReturn(
                mIAudioModeServiceStub);
        mExecutorVPS.shutdown();
        try {
            mExecutorVPS.awaitTermination(1, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        verify(mCpuComManager, timeout(1)).sendCmd(isA(AudioModeManagerControlNotification.class));
        Thread.sleep(100);
    }

    @After
    public void stopAll() throws InterruptedException {
        Thread.sleep(500);
        mLogMock = null;
        try {
            mVehiclePowerServiceListener.onAppStop();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        mAudioModeService.onDestroy();
        clearAll();
    }

    /**
     * This is listener for information sources
     */
    private class InformationActionListener implements
            AudioModeManager.OnInformationActionListener {
        int mAudioSourceId;
        int mAction;

        public void assertLastCallback(int audioSourceId, int action) {
            assertEquals(audioSourceId, mAudioSourceId);
            assertEquals(action, mAction);
        }

        @Override
        public void onRequestInformationAction(int audioSourceId, int action,
                @NonNull AudioModeManager.ReasonInfo reasonInfo) {
            mAudioSourceId = audioSourceId;
            mAction = action;
        }
    }

    /**
     * This is listener for entertainment sources
     */
    private class EntertainmentActionListener implements
            AudioModeManager.OnEntertainmentActionListener {
        int mAudioSourceId;
        int mAction;

        public void assertLastCallback(int audioSourceId, int action) {
            assertEquals(audioSourceId, mAudioSourceId);
            assertEquals(action, mAction);
        }

        @Override
        public void onRequestEntertainmentAction(int audioSourceId, int action,
                @NonNull AudioModeManager.ReasonInfo reasonInfo) {
            mAudioSourceId = audioSourceId;
            mAction = action;
        }
    }

    private class TAActionListener implements
            AudioModeManager.OnTAActionListener {
        int mAudioSourceId;
        int mAction;

        public void assertLastCallback(int audioSourceId, int action) {
            assertEquals(audioSourceId, mAudioSourceId);
            assertEquals(action, mAction);
        }

        @Override
        public void onRequestTAAction(int audioSourceId, int action,
                @NonNull AudioModeManager.ReasonInfo reasonInfo) {
            mAudioSourceId = audioSourceId;
            mAction = action;
        }

    }

    /**
     * Very often after sendCmd command we call pool with timeout, this emulator send response or
     * notification from V-CPU.
     */
    private class VCPUEmulator {

        /**
         * Standard response delay from V-CPU
         */
        static final int VCPU_TIMEOUT = 10;
        HashMap<Integer, CpuCommand> emCommandsMap;
        ExecutorService emExecutor;

        VCPUEmulator() {
            emExecutor = Executors.newFixedThreadPool(5);
            initCommandMap();
        }

        /**
         * Init map with all responses from V-CPU
         */
        private void initCommandMap() {
            emCommandsMap = new HashMap<>();
            addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION,
                    new byte[]{AudioModeStateNotification.AUDIO_MODE_ON});

            addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION,
                    new byte[]{MuteStateChangeNotification.MUTE_STATE_OFF});

            addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_GETTING_RESPONSE,
                    new byte[]{MuteStateGettingResponse.MUTE_STATE_OFF});

            addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE,
                    new byte[]{AudioModeManagerControlResponse.AUDIO_MODE_ON,
                            0x00, 0x00, 0x00, 0x00, 0x00,
                            AbstractVolumeGroupCommand.VOLUME_GROUP_ENTERTAINMENT,
                            AudioModeManagerControlResponse.MUTE_STATE_OFF,
                            AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                            AudioModeManagerControlResponse.SIGNAL_SOURCE_STATUS_NOT_ACTIVE
                    });

            addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_LASTAUDIO_INFORMATION_NOTIFICATION,
                    new byte[]{AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3});

            addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_RESPONSE,
                    new byte[]{VolumeChangeIgnoringResponse.VOLUME_GROUP_ENTERTAINMENT,
                            VolumeChangeIgnoringResponse.IGNORE_STATE_OFF});

            addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE,
                    new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
                            VolumeGettingResponse.VOLUME_GROUP_ENTERTAINMENT});

            addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION,
                    new byte[]{VolumeChangeNotification.VOLUME_GROUP_ENTERTAINMENT,
                            VolumeChangeNotification.VOLUME_LEVEL_TOP_RANGE,
                            VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_HW_KEY});

            addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION,
                    new byte[]{
                            AudioSettingNotification.FADE_LEVEL_NONE,
                            AudioSettingNotification.BALANCE_LEVEL_NONE,
                            AudioSettingNotification.BASS_LEVEL_NONE,
                            AudioSettingNotification.MID_LEVEL_NONE,
                            AudioSettingNotification.TREBLE_LEVEL_NONE,
                            AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL1,
                            AudioSettingNotification.SURROUND_SOUND_ON,
                            AudioSettingNotification.LOUDNESS_ON,
                            0x03,
                    });

            addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION,
                    new byte[]{TestConstants.SEQUENCE_NUMBER,
                            SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE});

            addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_RESPONSE,
                    new byte[]{
                            0b01010101,
                            0b01010101,

                            0b01010101,
                            0b00000001,
                            AudioModeManager.PRIORITY_TYPE_NAV,
                            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                            InfoControl.VOLUME_GROUP_NAVIGATION,

                            0b01010101,
                            0b00000001,
                            AudioModeManager.PRIORITY_TYPE_HFP,
                            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                            InfoControl.VOLUME_GROUP_TEL,

                            0b01010101,
                            0b00000001,
                            AudioModeManager.PRIORITY_TYPE_VR,
                            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR,
                            InfoControl.VOLUME_GROUP_NAVIGATION,
                    });
        }

        private void addNewCpuCommandToMap(int subCmd, byte[] data) {
            emCommandsMap.put(subCmd, createCpuCommand(subCmd, data));
        }

        public CpuCommand createCpuCommand(int subCmd, byte[] data) {
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
            cpuCommand.subCmd = subCmd;
            cpuCommand.data = data;
            return cpuCommand;
        }

        public CpuCommand createCpuCommand(int cmd, int subCmd, byte[] data) {
            CpuCommand cpuCommand = createCpuCommand(subCmd, data);
            cpuCommand.cmd = cmd;
            return cpuCommand;
        }

        /**
         * All preparing methods implement sendCmd for mCpuComManager. Using other thread we send
         * response to needed listeners.
         */
        public void processAmmServiceStart() {
            prepareAudioSettingGettingRequestOnStart();
            prepareAudioModeManagerControlNotification();
        }

        public void prepareSourceChangeRequest() {
            ResponseSynchronousQueue<SourceChangeStartNotification>
                    mSourceChangeStartNotifications = mock(ResponseSynchronousQueue.class);
            CpuCommand cmdSrcChg = emCommandsMap.get(
                    VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION);

            SourceChangeStartNotification notification = new SourceChangeStartNotification(
                    cmdSrcChg);
            SourceChangeStartNotification notificationEndPath = new SourceChangeStartNotification(
                    cmdSrcChg);
            notificationEndPath.setNotifyType(SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE);
            try {
                when(mSourceChangeStartNotifications.poll(anyInt(),
                        any(TimeUnit.class))).thenReturn(notification, notificationEndPath);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            Whitebox.setInternalState(Whitebox.getInternalState(
                    Whitebox.getInternalState(mAudioModeService,
                            TestConstants.AUDIO_MODE_CONNECTOR),
                    TestConstants.SOURCE_CHANGE_PROCESSOR),
                    TestConstants.SOURCE_CHANGE_NOTIFICATIONS, mSourceChangeStartNotifications);
        }

        public void prepareSourceChangeRequestDetailed() {
            int vcpuFadeTime = 50;
            doAnswer((InvocationOnMock invocation) -> {
                emExecutor.submit(() -> {
                    try {
                        //Thread.sleep(VCPU_TIMEOUT);
                        mICpuComServiceListenerEnt.onReceiveCmd(
                                emCommandsMap.get(
                                        VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION));
                        Thread.sleep(vcpuFadeTime);
                        CpuCommand cpuCommand = emCommandsMap.get(
                                VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION);
                        cpuCommand.data =
                                new byte[]{TestConstants.SEQUENCE_NUMBER,
                                        SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE};
                        mICpuComServiceListenerEnt.onReceiveCmd(cpuCommand);
                    } catch (RemoteException | InterruptedException e) {
                        e.printStackTrace();
                    }
                });
                return null;
            }).when(mCpuComManager).sendCmd(isA(SourceChangeRequest.class));
        }

        public void prepareAudioSettingGettingRequestOnStart() {
            doAnswer((InvocationOnMock invocation) -> {
                emExecutor.submit(() -> {
                    try {
                        Thread.sleep(VCPU_TIMEOUT);
                        mICpuComServiceListener.onReceiveCmd(
                                emCommandsMap.get(VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION));
                    } catch (RemoteException | InterruptedException e) {
                        e.printStackTrace();
                    }
                });
                return null;
            }).when(mCpuComManager).sendCmd(isA(AudioSettingGettingRequest.class));
        }

        public void prepareAudioModeManagerControlNotification() {
            doAnswer((InvocationOnMock invocation) -> {
                emExecutor.submit(() -> {
                    try {
                        Thread.sleep(VCPU_TIMEOUT);
                        mICpuComServiceListener.onReceiveCmd(
                                emCommandsMap.get(
                                        VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE));
                    } catch (RemoteException | InterruptedException e) {
                        e.printStackTrace();
                    }
                });
                return null;
            }).when(mCpuComManager).sendCmd(isA(AudioModeManagerControlNotification.class));
        }

        public void prepareInformationInterruptRequest() {
            doAnswer((InvocationOnMock invocation) -> {
                InformationInterruptRequest requestCmd =
                        (InformationInterruptRequest) invocation.getArguments()[0];
                addNewCpuCommandToMap(VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_RESPONSE,
                        requestCmd.data);

                emExecutor.submit(() -> {
                    try {
                        Thread.sleep(VCPU_TIMEOUT);
                        mICpuComServiceListenerInf.onReceiveCmd(
                                emCommandsMap.get(
                                        VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_RESPONSE));
                    } catch (RemoteException | InterruptedException e) {
                        e.printStackTrace();
                    }
                });
                return null;
            }).when(mCpuComManager).sendCmd(isA(InformationInterruptRequest.class));
        }

        public <T extends CpuCommand> void prepareCmdForRequest(CpuCommand cmd, Class<T> c) {
            doAnswer((InvocationOnMock invocation) -> {
                emExecutor.submit(() -> {
                    try {
                        mICpuComServiceListener.onReceiveCmd(cmd);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                });
                return null;
            }).when(mCpuComManager).sendCmd(isA(c));
        }

        public byte[] getCpuCommandData(int subCmd) {
            if (emCommandsMap.get(subCmd) != null) {
                return emCommandsMap.get(subCmd).data;
            }
            return null;
        }

        public void finishVcpuEmulating() {
            emExecutor.shutdown();
            try {
                emExecutor.awaitTermination(2, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    @Test
    public void REF_899_IT_001_interruptStartStop() {
        int audioSourceIdEntApp1 = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
        int audioSourceIdInfApp2 = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL;

        AudioModeManager melcoApp1 = getAmmInstance();
        EntertainmentActionListener listenerApp1 = spy(new EntertainmentActionListener());
        mVcpuEmulator.prepareSourceChangeRequest();
        melcoApp1.requestSourceChangeStart(audioSourceIdEntApp1, listenerApp1);

        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_START), anyObject());

        AudioModeManager melcoApp2 = getAmmInstance();
        InformationActionListener listenerApp2 = spy(new InformationActionListener());
        mVcpuEmulator.prepareInformationInterruptRequest();
        melcoApp2.startInterrupt(audioSourceIdInfApp2, listenerApp2);

        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_PAUSE), anyObject());

        verify(listenerApp2, timeout(150)).onRequestInformationAction(
                eq(audioSourceIdInfApp2), eq(AudioModeManager.ACTION_START), anyObject());

        melcoApp2.stopInterrupt(audioSourceIdInfApp2, listenerApp2);

        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_RESUME), anyObject());
    }

    @Test
    public void REF_898_IT_001_1stPartyApp_AppService_get_Audio_settings() {
        AudioModeManager settingsApp = getAmmInstance();
        AudioModeManager.Callback<AudioModeManager.AudioSettings> audioSettingsChanged =
                new AudioModeManager.Callback<AudioModeManager.AudioSettings>() {
                    @Override
                    public void onResponse(Throwable e, AudioModeManager.AudioSettings value) {
                        Assert.assertEquals(AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL1,
                                value.speedAdjustedVolumeLevel);
                        Assert.assertEquals(AudioModeManager.AUDIO_SETTING_VALUE_DISABLED,
                                value.fadePresent);
                        Assert.assertEquals(0, value.fade);
                    }
                };
        settingsApp.requestAudioSetting(audioSettingsChanged);
    }

    @Test
    public void REF_897_IT_001_1stPartyApp_AppService_set_Audio_settings()
            throws InterruptedException {
        //requestChangeAudioSetting with supported parameter
        AudioModeManager HMI = getAmmInstance();
        AudioModeManager settingsApp = getAmmInstance();

        AudioModeManager.OnAudioSettingsChangedListener listener = spy(
                new AudioModeManager.OnAudioSettingsChangedListener() {
                    @Override
                    public void onAudioSettingsChanged(
                            AudioModeManager.AudioSettings audioSettings) {
                        Assert.assertEquals(AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL2,
                                audioSettings.speedAdjustedVolumeLevel);
                    }
                });
        HMI.registerOnAudioSettingsChangedListener(listener);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION, new byte[]{
                        AudioSettingNotification.FADE_LEVEL_NONE,
                        AudioSettingNotification.BALANCE_LEVEL_NONE,
                        AudioSettingNotification.BASS_LEVEL_NONE,
                        AudioSettingNotification.MID_LEVEL_NONE,
                        AudioSettingNotification.TREBLE_LEVEL_NONE,
                        AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL2,
                        AudioSettingNotification.SURROUND_SOUND_ON,
                        AudioSettingNotification.LOUDNESS_ON,
                        0x03,
                });

        ResponseSynchronousQueue<AudioSettingNotification> queue = mock(
                ResponseSynchronousQueue.class);
        when(queue.poll(anyInt(), eq(TimeUnit.SECONDS))).thenReturn(
                new AudioSettingNotification(cmd));
        Whitebox.setInternalState(mAudioModeService,
                TestConstants.AUDIO_SETTINGS_NOTIFICATION_QUEUE, queue);

        settingsApp.requestChangeAudioSetting(AudioSettingControlRequest.REQUEST_SPEED_CONTROL,
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL2,
                new AudioModeManager.Callback<Void>() {
                    @Override
                    public void onResponse(Throwable e, Void value) {
                        Assert.assertNull(e);
                    }
                });

        settingsApp.requestChangeAudioSetting(AudioSettingControlRequest.REQUEST_SPEED_CONTROL,
                AudioSettingNotification.SPEED_CONTROL_VOLUME_LEVEL2,
                new AudioModeManager.Callback<Void>() {
                    @Override
                    public void onResponse(Throwable e, Void value) {
                        Assert.assertNull(e);
                    }
                });
        Thread.sleep(150);
        verify(listener, never()).onAudioSettingsChanged(any());
        verify(listener, timeout(1900)).onAudioSettingsChanged(any());
    }

    @Test
    public void REF_897_IT_002_1stPartyApp_AppService_set_Audio_settings() {
        //requestChangeAudioSetting with unsupported parameter
        AudioModeManager HMI = getAmmInstance();
        AudioModeManager settingsApp = getAmmInstance();

        AudioModeManager.OnAudioSettingsChangedListener listener = spy(
                new AudioModeManager.OnAudioSettingsChangedListener() {
                    @Override
                    public void onAudioSettingsChanged(
                            AudioModeManager.AudioSettings audioSettings) {
                    }
                });

        HMI.registerOnAudioSettingsChangedListener(listener);
        AudioModeManager.Callback callback = spy(new AudioModeManager.Callback<Void>() {
            @Override
            public void onResponse(Throwable e, Void value) {
                //Assert.assertNotNull(e);
            }
        });

        settingsApp.requestChangeAudioSetting(AudioSettingControlRequest.REQUEST_FADER_LEVEL, 1,
                callback);
        HMI.unregisterOnAudioSettingsChangedListener(listener);

        verify(listener, never()).onAudioSettingsChanged(any());
        verify(callback, timeout(150)).onResponse(notNull(Throwable.class), any());
    }

    @Test
    public void REF_890_IT_001_1stPartyApp_AppService_set_Volume_settings() {
        //requestChangeVolume, onVolumeStateChanged
        AudioModeManager firstPartyApp = getAmmInstance();
        final int testVolumeGroup = 1;
        final int testVolumeLevel = 1;

        firstPartyApp.registerOnVolumeChangeListener(new AudioModeManager.OnVolumeStateListener() {
            @Override
            public void onVolumeStateChanged(int volumeGroup, int volumeLevel,
                    boolean changedByUser) {
                Assert.assertEquals(testVolumeGroup, volumeGroup);
                Assert.assertEquals(testVolumeLevel, volumeLevel);
                Assert.assertTrue(changedByUser);
            }
        });
        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION, new byte[]{
                        testVolumeGroup,
                        testVolumeLevel,
                        VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST,
                        VolumeChangeNotification.KEYSENSE_VOLUME_NO_LIMIT
                });
        mVcpuEmulator.prepareCmdForRequest(cmd, VolumeControlRequest.class);
        firstPartyApp.requestChangeVolume(1, 1);
        verify(mLogMock, timeout(100)).d(eq(DLog.LOG_ID_AUDIOMODESERVICE_2118), anyInt(), anyInt(),
                anyInt(), anyInt());
    }

    @Test
    public void REF_892_IT_001_1stPartyApp_AppService_get_Volume_settings() {
        AudioModeManager firstPartyApp = getAmmInstance();
        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE, new byte[]{
                        VolumeGettingResponse.VOLUME_LEVEL_BOTTOM_RANGE,
                        VolumeGettingResponse.VOLUME_LEVEL_BOTTOM_RANGE,
                        VolumeGettingResponse.VOLUME_LEVEL_BOTTOM_RANGE,
                        VolumeGettingResponse.VOLUME_LEVEL_BOTTOM_RANGE,
                        VolumeGettingResponse.VOLUME_LEVEL_BOTTOM_RANGE,
                        VolumeGettingResponse.VOLUME_GROUP_NAVIGATION
                });
        mVcpuEmulator.prepareCmdForRequest(cmd, VolumeGettingRequest.class);
        firstPartyApp.requestVolume(new AudioModeManager.Callback<AudioModeManager.VolumeInfo>() {
            @Override
            public void onResponse(Throwable e, AudioModeManager.VolumeInfo value) {
                Assert.assertEquals(VolumeGettingResponse.VOLUME_GROUP_NAVIGATION,
                        value.currentVolumeGroup);
            }
        });
        verify(mLogMock, timeout(100)).i(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18053), anyInt());
    }

    @Test
    public void REF_896_IT_001_Any_App_play_a_sound() {
        //source change for TA sources
        int audioSourceIdTAApp1 =
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPORT_REPORT;
        int audioSourceIdTAApp2 =
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_FINANCIAL_REPORT;

        AudioModeManager melcoApp1 = getAmmInstance();
        TAActionListener listenerApp1 = spy(new TAActionListener());
        mVcpuEmulator.prepareSourceChangeRequest();
        melcoApp1.requestTAStart(audioSourceIdTAApp1, listenerApp1);

        verify(listenerApp1, timeout(150)).onRequestTAAction(
                eq(audioSourceIdTAApp1), eq(AudioModeManager.ACTION_START), anyObject());

        AudioModeManager melcoApp2 = getAmmInstance();
        TAActionListener listenerApp2 = spy(new TAActionListener());
        mVcpuEmulator.prepareSourceChangeRequest();
        melcoApp2.requestTAStart(audioSourceIdTAApp2, listenerApp2);

        verify(listenerApp1, timeout(150)).onRequestTAAction(
                eq(audioSourceIdTAApp1), eq(AudioModeManager.ACTION_STOP), anyObject());

        verify(listenerApp2, timeout(150)).onRequestTAAction(
                eq(audioSourceIdTAApp2), eq(AudioModeManager.ACTION_START), anyObject());


        melcoApp2.requestTAEnd(audioSourceIdTAApp2, listenerApp2);

        verify(listenerApp1, timeout(150)).onRequestTAAction(
                eq(audioSourceIdTAApp1), eq(AudioModeManager.ACTION_START), anyObject());
    }

    @Test
    public void REF_909_IT_001_cancelInterrupt() {
        //interrupt cancel
        int audioSourceIdEntApp1 = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
        int audioSourceIdInfApp2 = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL;

        AudioModeManager melcoApp1 = getAmmInstance();
        EntertainmentActionListener listenerApp1 = spy(new EntertainmentActionListener());
        mVcpuEmulator.prepareSourceChangeRequest();
        melcoApp1.requestSourceChangeStart(audioSourceIdEntApp1, listenerApp1);

        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_START), anyObject());

        AudioModeManager melcoApp2 = getAmmInstance();
        InformationActionListener listenerApp2 = spy(new InformationActionListener());
        mVcpuEmulator.prepareInformationInterruptRequest();
        melcoApp2.startInterrupt(audioSourceIdInfApp2, listenerApp2);

        verify(listenerApp2, timeout(150)).onRequestInformationAction(
                eq(audioSourceIdInfApp2), eq(AudioModeManager.ACTION_START), anyObject());
        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_PAUSE), anyObject());
        AudioModeManager melcoApp3 = getAmmInstance();

        mVcpuEmulator.prepareInformationInterruptRequest();
        melcoApp3.cancelInterrupt(AudioModeManager.PRIORITY_TYPE_HFP);

        verify(listenerApp2, timeout(150)).onRequestInformationAction(
                eq(audioSourceIdInfApp2), eq(AudioModeManager.ACTION_STOP), anyObject());

        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_RESUME), anyObject());
    }

    @Test
    public void REF_911_REF_907_IT_001_TA_start_end_during_ent() {
        //TA starting to play during Ent and then TA end
        int audioSourceIdEntApp1 = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
        int audioSourceIdTAApp2 =
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_FINANCIAL_REPORT;

        AudioModeManager entApp1 = getAmmInstance();
        AudioModeManager TAApp2 = getAmmInstance();

        EntertainmentActionListener listenerApp1 = spy(new EntertainmentActionListener());
        TAActionListener listenerApp2 = spy(new TAActionListener());

        mVcpuEmulator.prepareSourceChangeRequest();
        entApp1.requestSourceChangeStart(audioSourceIdEntApp1, listenerApp1);
        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_START), anyObject());

        mVcpuEmulator.prepareSourceChangeRequest();
        TAApp2.requestTAStart(audioSourceIdTAApp2, listenerApp2);
        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_PAUSE), anyObject());
        verify(listenerApp2, timeout(150)).onRequestTAAction(
                eq(audioSourceIdTAApp2), eq(AudioModeManager.ACTION_START), anyObject());

        mVcpuEmulator.prepareSourceChangeRequest();
        TAApp2.requestTAEnd(audioSourceIdTAApp2, listenerApp2);

        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_RESUME), anyObject());
    }

    @Test
    public void REF_879_IT_001_TAcancel_during_Ent() {
        //TA cancel by 1stPartyApp
        int audioSourceIdEntApp1 = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
        int audioSourceIdTAApp2 =
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_FINANCIAL_REPORT;

        AudioModeManager entApp1 = getAmmInstance();
        AudioModeManager TAApp2 = getAmmInstance();

        EntertainmentActionListener listenerApp1 = spy(new EntertainmentActionListener());
        TAActionListener listenerApp2 = spy(new TAActionListener());

        mVcpuEmulator.prepareSourceChangeRequest();
        entApp1.requestSourceChangeStart(audioSourceIdEntApp1, listenerApp1);
        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_START), anyObject());

        mVcpuEmulator.prepareSourceChangeRequest();
        TAApp2.requestTAStart(audioSourceIdTAApp2, listenerApp2);
        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_PAUSE), anyObject());
        verify(listenerApp2, timeout(150)).onRequestTAAction(
                eq(audioSourceIdTAApp2), eq(AudioModeManager.ACTION_START), anyObject());

        AudioModeManager firstPartyApp = getAmmInstance();
        mVcpuEmulator.prepareSourceChangeRequest();
        firstPartyApp.requestTACancel();
        verify(listenerApp1, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp1), eq(AudioModeManager.ACTION_RESUME), anyObject());

        verify(listenerApp2, timeout(150)).onRequestTAAction(
                eq(audioSourceIdTAApp2), eq(AudioModeManager.ACTION_STOP), anyObject());
    }

    @Test
    public void REF_888_IT_001_FAN_mute() throws InterruptedException {
        final int audioSourceIdVR = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR;
        AudioModeManager melcoAppVR = getAmmInstance();
        InformationActionListener listenerAppVR = new InformationActionListener();

        Whitebox.setInternalState(mAudioModeService, TestConstants.IS_VR_BLOWER_ENABLED, true);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(VCpuCommands.CMD_VFUNC,
                VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_RESPONSE, new byte[]{
                        VrBlowerSettingResponse.STATUS_ACTIVE});
        mVcpuEmulator.prepareCmdForRequest(cmd, VrBlowerSettingRequest.class);

        melcoAppVR.startInterrupt(audioSourceIdVR, listenerAppVR);
        Thread.sleep(150);
        verify(mLogMock, never()).w(DLog.LOG_ID_AUDIOMODESERVICE_220D);
    }

    @Test
    public void REF_910_IT_001_Play_pre_recorded_conf_tone() throws InterruptedException {
        AudioModeManager melcoApp = getAmmInstance();
        AudioModeManager.OnConfirmationToneStateListener listener = spy(
                new AudioModeManager.OnConfirmationToneStateListener() {

                    private int invocationNumber = 0;

                    @Override
                    public void onConfirmationToneChanged(int confirmationToneStatus) {
                        if (invocationNumber == 0) {
                            Assert.assertEquals(AudioModeManager.SYSSOUND_ACTIVE,
                                    confirmationToneStatus);
                        } else if (invocationNumber == 1) {
                            Assert.assertEquals(AudioModeManager.SYSSOUND_DEACTIVE,
                                    confirmationToneStatus);
                        } else {
                            fail();
                        }
                        invocationNumber++;
                    }
                });

        melcoApp.registerConfirmationToneEventCallback(listener);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE, new byte[]{
                        TestConstants.SEQUENCE_NUMBER,
                        ConfirmationTonesPlayResponse.CONFIRMATION_PLAY_TONES_TYPE_CONF1,
                        ConfirmationTonesPlayResponse.RESULT_ACCEPT
                });

        mVcpuEmulator.prepareCmdForRequest(cmd, ConfirmationTonesPlayRequest.class);
        melcoApp.playConfirmationTone(
                AudioModeManager.CONFIRMATION_TONE_1);

        verify(mLogMock, timeout(100)).d(DLog.LOG_ID_AUDIOMODESERVICE_21D4);
        Thread.sleep(50);
        verify(listener, times(2)).onConfirmationToneChanged(anyInt());
    }

    @Test
    public void REF_885_IT_001_Play_pre_recorded_alert() throws InterruptedException {
        AudioModeManager melcoApp = getAmmInstance();
        AudioModeManager.OnAlertStateListener listener =
                spy(new AudioModeManager.OnAlertStateListener() {

                    private int invocationNumber = 0;

                    @Override
                    public void onAlertChanged(int alertStatus) {
                        if (invocationNumber == 0) {
                            Assert.assertEquals(AudioModeManager.SYSSOUND_ACTIVE, alertStatus);
                        } else if (invocationNumber == 1) {
                            Assert.assertEquals(AudioModeManager.SYSSOUND_DEACTIVE, alertStatus);
                        } else {
                            fail();
                        }
                        invocationNumber++;
                    }
                });

        melcoApp.registerAlertEventCallback(listener);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_RESPONSE,
                new byte[]{
                        TestConstants.SEQUENCE_NUMBER,
                        EntertainmentAndInformationAlertsPlayResponse.ALERT_TYPE_ALERT1,
                        EntertainmentAndInformationAlertsPlayResponse.RESULT_ACCEPT
                });
        mVcpuEmulator.prepareCmdForRequest(cmd, EntertainmentAndInformationAlertsPlayRequest.class);

        melcoApp.playAlert(AudioModeManager.ALERT_TYPE_1);
        Thread.sleep(50);
        verify(listener, times(2)).onAlertChanged(anyInt());
    }

    @Test
    public void REF_16749_IT_001_Early_Audio_Sequence() {
        AudioModeManager melcoAppService = getAmmInstance();

        AudioModeManager.Callback<Integer> callback = spy(new AudioModeManager.Callback() {
            @Override
            public void onResponse(Throwable e, Object value) {
                Assert.assertNull(e);
                Assert.assertEquals((Integer) AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM,
                        value);
            }
        });

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_LASTAUDIO_INFORMATION_NOTIFICATION, new byte[]
                        {
                                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM
                        });
        mVcpuEmulator.prepareCmdForRequest(cmd, LastAudioInformationGettingRequest.class);

        melcoAppService.requestLastAudio(callback);
        verify(callback, timeout(100)).onResponse(any(), anyInt());
    }

    @Test
    public void REF_812_IT_001_Force_Entertainment_source_change() {
        int audioSourceIdEntApp1 = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
        int audioSourceIdEntApp2 = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM;

        AudioModeManager melcoApp1 = getAmmInstance();
        EntertainmentActionListener listenerApp1 = spy(new EntertainmentActionListener());
        mVcpuEmulator.prepareSourceChangeRequest();
        melcoApp1.requestSourceChangeStart(audioSourceIdEntApp1, listenerApp1);
        verify(listenerApp1, timeout(50)).onRequestEntertainmentAction(eq(audioSourceIdEntApp1),
                eq(AudioModeManager.ACTION_START), any(AudioModeManager.ReasonInfo.class));

        AudioModeManager melcoApp2 = getAmmInstance();
        EntertainmentActionListener listenerApp2 = spy(new EntertainmentActionListener());
        mVcpuEmulator.prepareSourceChangeRequest();
        melcoApp2.requestForceSourceChangeStart(audioSourceIdEntApp2, listenerApp2);
        verify(listenerApp2, timeout(50)).onRequestEntertainmentAction(eq(audioSourceIdEntApp2),
                eq(AudioModeManager.ACTION_START), any(AudioModeManager.ReasonInfo.class));
        verify(listenerApp1, timeout(50)).onRequestEntertainmentAction(eq(audioSourceIdEntApp1),
                eq(AudioModeManager.ACTION_STOP), any(AudioModeManager.ReasonInfo.class));
    }

    @Test
    public void REF_812_IT_002_Force_Entertainment_source_change() {
        int audioSourceIdEntApp1 = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
        int audioSourceIdEntApp2 = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM;
        int audioSourceIdInfHfpApp3 = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL;

        AudioModeManager melcoApp1 = getAmmInstance();
        EntertainmentActionListener listenerApp1 = spy(new EntertainmentActionListener());
        mVcpuEmulator.prepareSourceChangeRequest();
        melcoApp1.requestSourceChangeStart(audioSourceIdEntApp1, listenerApp1);
        verify(listenerApp1, timeout(50)).onRequestEntertainmentAction(eq(audioSourceIdEntApp1),
                eq(AudioModeManager.ACTION_START), any(AudioModeManager.ReasonInfo.class));

        AudioModeManager melcoApp3 = getAmmInstance();
        InformationActionListener listenerApp3 = spy(new InformationActionListener());
        mVcpuEmulator.prepareInformationInterruptRequest();
        melcoApp3.startInterrupt(audioSourceIdInfHfpApp3, listenerApp3);
        verify(listenerApp1, timeout(50)).onRequestEntertainmentAction(eq(audioSourceIdEntApp1),
                eq(AudioModeManager.ACTION_PAUSE), any(AudioModeManager.ReasonInfo.class));
        verify(listenerApp3, timeout(50)).onRequestInformationAction(eq(audioSourceIdInfHfpApp3),
                eq(AudioModeManager.ACTION_START), any(AudioModeManager.ReasonInfo.class));

        AudioModeManager melcoApp2 = getAmmInstance();
        EntertainmentActionListener listenerApp2 = spy(new EntertainmentActionListener());
        mVcpuEmulator.prepareSourceChangeRequest();
        melcoApp2.requestForceSourceChangeStart(audioSourceIdEntApp2, listenerApp2);
        verify(listenerApp2, timeout(50)).onRequestEntertainmentAction(eq(audioSourceIdEntApp2),
                eq(AudioModeManager.ACTION_WAIT), any(AudioModeManager.ReasonInfo.class));

        melcoApp3.stopInterrupt(audioSourceIdInfHfpApp3, listenerApp3);
        verify(listenerApp2, timeout(50)).onRequestEntertainmentAction(eq(audioSourceIdEntApp2),
                eq(AudioModeManager.ACTION_START), any(AudioModeManager.ReasonInfo.class));
    }

    @Test
    public void REF_16791_IT_001_Notify_END_Point_Service_about_Ecall_interrupt()
            throws InterruptedException {
        switchGen5Features(mAudioModeService, true);
        AudioModeManager melcoApp1 = getAmmInstance();

        AudioModeManager.OnEndPointStreamChangeListener listenerEndPoint = spy(
                new AudioModeManager.OnEndPointStreamChangeListener() {

                    int invocationNumber = 0;

                    @Override
                    public void onEndPointStreamChangeAction(int action) {
                        if (invocationNumber == 0) {
                            assertEquals(AudioModeManager.END_POINT_START, action);
                            melcoApp1.setEndPointStreamChangeResult(
                                    AudioModeManager.END_POINT_NO_ERROR);
                        } else if (invocationNumber == 1) {
                            melcoApp1.setEndPointStreamChangeResult(
                                    AudioModeManager.END_POINT_NO_ERROR);
                            assertEquals(AudioModeManager.END_POINT_STOP, action);
                        } else {
                            fail();
                        }
                        invocationNumber++;
                    }
                });
        melcoApp1.registerOnEndPointStreamChangeListener(listenerEndPoint);

        int audioSourceIdEcallApp2 = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;
        AudioModeManager melcoEcallApp2 = getAmmInstance();
        InformationActionListener listenerApp2 = spy(new InformationActionListener());

        mVcpuEmulator.prepareInformationInterruptRequest();
        melcoEcallApp2.startInterrupt(audioSourceIdEcallApp2, listenerApp2);

        melcoEcallApp2.stopInterrupt(audioSourceIdEcallApp2, listenerApp2);

        Thread.sleep(100);
        verify(listenerEndPoint, times(2)).onEndPointStreamChangeAction(anyInt());
    }

    @Test
    public void REF_880_IT_001_Audio_state_change_information() {
        AudioModeManager firstPartyApp = getAmmInstance();
        int audioSourceIdEnt = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM;

        AudioModeManager.OnAudioSourceStateListener listener = spy(
                new AudioModeManager.OnAudioSourceStateListener() {
                    @Override
                    public void onAudioSourceStateChanged(
                            @NonNull List<AudioModeManager.AudioSourceStateInfo> stateInfo) {
                        Assert.assertEquals(audioSourceIdEnt, stateInfo.get(0).audioSourceId);
                    }
                });
        firstPartyApp.registerOnAudioSourceStateListener(listener);

        AudioModeManager melcoApp = getAmmInstance();
        EntertainmentActionListener listenerApp1 = spy(new EntertainmentActionListener());

        mVcpuEmulator.prepareSourceChangeRequest();
        melcoApp.requestSourceChangeStart(audioSourceIdEnt, listenerApp1);

        verify(listener, timeout(200)).onAudioSourceStateChanged(anyList());

        Assert.assertEquals(audioSourceIdEnt,
                firstPartyApp.getAudioSourceStateInfo().get(0).audioSourceId);
    }

    @Test
    public void REF_900_IT_001_Use_of_extended_change_volume_notification()
            throws InterruptedException {
        //requestChangeVolume, onVolumeStateChanged
        AudioModeManager firstPartyApp = getAmmInstance();
        final int testVolumeGroup = 1;
        final int testVolumeLevel = 1;
        final int testReason = VolumeChangeNotification.VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST;
        final int testvolumeLimitStatus = VolumeChangeNotification.KEYSENSE_VOLUME_NO_LIMIT;

        AudioModeManager.OnVolumeExtendedStateListener listener = spy(
                new AudioModeManager.OnVolumeExtendedStateListener() {
                    @Override
                    public void onVolumeStateChanged(int volumeGroup, int volumeLevel, int reason,
                            int volumeLimitStatus) {
                        Assert.assertEquals(testVolumeGroup, volumeGroup);
                        Assert.assertEquals(testVolumeLevel, volumeLevel);
                        Assert.assertEquals(testReason, reason);
                        Assert.assertEquals(testvolumeLimitStatus, volumeLimitStatus);
                    }
                });

        firstPartyApp.registerOnVolumeChangeListener(listener);
        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION, new byte[]{
                        testVolumeGroup,
                        testVolumeLevel,
                        testReason,
                        testvolumeLimitStatus
                });
        mVcpuEmulator.prepareCmdForRequest(cmd, VolumeControlRequest.class);
        firstPartyApp.requestChangeVolume(testVolumeGroup, testVolumeLevel);
        Thread.sleep(50);

        verify(listener, times(1)).onVolumeStateChanged(anyInt(), anyInt(),
                anyInt(), anyInt());

        byte volumelevelTel = 2;

        AudioModeManager.Callback<AudioModeManager.VolumeInfo> callback = spy(
                new AudioModeManager.Callback<AudioModeManager.VolumeInfo>() {
                    @Override
                    public void onResponse(Throwable e, AudioModeManager.VolumeInfo value) {
                        Assert.assertEquals(AbstractVolumeGroupCommand.VOLUME_GROUP_TEL,
                                value.currentVolumeGroup);
                        Assert.assertEquals(volumelevelTel,
                                value.volume[AbstractVolumeGroupCommand.VOLUME_GROUP_TEL]);
                    }
                });

        cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE, new byte[]{
                        0,
                        0,
                        volumelevelTel,
                        0,
                        0,
                        AbstractVolumeGroupCommand.VOLUME_GROUP_TEL,
                });
        mVcpuEmulator.prepareCmdForRequest(cmd, VolumeGettingRequest.class);

        firstPartyApp.requestVolume(callback);
        Thread.sleep(50);
        verify(callback, times(1)).onResponse(any(), any());
    }

    @Test
    public void REF_912_IT_001_Use_of_audioSourceId() {
        final int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
        AudioModeManager melcoApp = getAmmInstance();
        AudioAttributes attr = melcoApp.getAudioAttributes(audioSourceId);
        Assert.assertEquals("CONTENT_TYPE_MUSIC", attr.contentTypeToString());
        Assert.assertEquals(AudioAttributes.USAGE_MEDIA, attr.getUsage());
    }

    @Test
    public void REF_914_IT_001_Notification_of_SystemSound()
            throws InterruptedException, RemoteException {
        AudioModeManager melcoApp = getAmmInstance();

        AudioModeManager.OnSignalSourceStateListener listener = spy(
                new AudioModeManager.OnSignalSourceStateListener() {

                    int invocationNumber = 0;

                    @Override
                    public void onSignalSourceChanged(int signalSourceStatus) {
                        if (invocationNumber == 0) {
                            Assert.assertEquals(AudioModeManager.SYSSOUND_ACTIVE,
                                    signalSourceStatus);
                        } else if (invocationNumber == 1) {
                            Assert.assertEquals(AudioModeManager.SYSSOUND_DEACTIVE,
                                    signalSourceStatus);
                        } else {
                            fail();
                        }
                        invocationNumber++;
                    }
                });

        melcoApp.registerSignalSourceEventCallback(listener);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_CHANGE_NOTIFICATION,
                new byte[]
                        {
                                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_ACTIVE
                        }
        );

        mICpuComServiceListener.onReceiveCmd(cmd);

        cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_CHANGE_NOTIFICATION,
                new byte[]
                        {
                                SignalSourceChangeNotification.SIGNAL_SOURCE_STATUS_DEACTIVE
                        }
        );
        mICpuComServiceListener.onReceiveCmd(cmd);

        Thread.sleep(50);
        verify(listener, times(2)).onSignalSourceChanged(anyInt());
    }

    @Test
    public void REF_816_IT_001_Support_of_EQ_tool() throws Exception {
        SystemProperties.setEQToolCanRun(true);
        Whitebox.invokeMethod(mAudioModeService, "resume");
        SystemProperties.setEQToolCanRun(false);
        Socket clientSocket = new Socket();

        InetAddress localAddr = InetAddress.getLocalHost();
        SocketAddress socketAddress = new InetSocketAddress(localAddr, 2020);
        clientSocket.connect(socketAddress);
        DataOutputStream streamOut = new DataOutputStream(clientSocket.getOutputStream());
        DataInputStream streamIn = new DataInputStream(clientSocket.getInputStream());
        byte[] data = new byte[10];
        data[0] = 1;
        data[1] = 2;
        data[2] = 3;

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_EQ_PARAMETER_RESPONSE,
                new byte[]{
                        1,
                        2,
                        3,
                        4
                });
        mVcpuEmulator.prepareCmdForRequest(cmd, EqParameterRequest.class);

        streamOut.write(data);
        int size = streamIn.read(data);
        Assert.assertEquals(4, size);
    }

    @Test
    public void REF_882_REF_901_IT_001_Ignoring_volume_change_on_off() throws InterruptedException {
        AudioModeManager melcoApp = getAmmInstance();

        AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange> callback =
                spy(new AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange>() {

                    int invocationNumber = 0;

                    @Override
                    public void onResponse(Throwable e,
                            AudioModeManager.ResultIgnoringVolumeChange value) {
                        if (invocationNumber == 0) {
                            Assert.assertEquals(VolumeChangeIgnoringResponse.IGNORE_STATE_ON,
                                    value.statusVolumeGroup);
                        } else if (invocationNumber == 1) {
                            Assert.assertEquals(VolumeChangeIgnoringResponse.IGNORE_STATE_OFF,
                                    value.statusVolumeGroup);
                        }
                        invocationNumber++;
                    }
                });

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_RESPONSE,
                new byte[]{
                        VolumeChangeIgnoringResponse.VOLUME_GROUP_ENTERTAINMENT,
                        VolumeChangeIgnoringResponse.IGNORE_STATE_ON,
                });
        mVcpuEmulator.prepareCmdForRequest(cmd, VolumeChangeIgnoringRequest.class);

        melcoApp.requestIgnoringVolumeChange(VolumeChangeIgnoringResponse.IGNORE_STATE_ON,
                VolumeChangeIgnoringResponse.VOLUME_GROUP_ENTERTAINMENT, callback);

        Thread.sleep(50);

        cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_RESPONSE,
                new byte[]{
                        VolumeChangeIgnoringResponse.VOLUME_GROUP_ENTERTAINMENT,
                        VolumeChangeIgnoringResponse.IGNORE_STATE_OFF,
                });
        mVcpuEmulator.prepareCmdForRequest(cmd, VolumeChangeIgnoringRequest.class);

        melcoApp.requestIgnoringVolumeChange(VolumeChangeIgnoringResponse.IGNORE_STATE_OFF,
                VolumeChangeIgnoringResponse.VOLUME_GROUP_ENTERTAINMENT, callback);

        Thread.sleep(50);

        verify(callback, times(2)).onResponse(any(), any());
    }

    @Test
    public void REF_889_IT_001_Ringtone_mute_on() {
        AudioModeManager melcoApp = getAmmInstance();

        AudioModeManager.OnRingtoneMuteStateListener listener = mock(
                AudioModeManager.OnRingtoneMuteStateListener.class);

        melcoApp.registerOnRingtoneMuteStateListener(listener);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION,
                new byte[]{
                        RingtoneMuteControlRequest.MUTE_STATE_ON
                });
        mVcpuEmulator.prepareCmdForRequest(cmd, RingtoneMuteControlRequest.class);

        melcoApp.requestChangeRingtoneMute(RingtoneMuteControlRequest.MUTE_STATE_ON);
        verify(listener, timeout(100)).onMuteStateRingtoneChanged(
                RingtoneMuteControlRequest.MUTE_STATE_ON);
    }

    @Test
    public void REF_886_IT_001_Ringtone_mute_off() {
        AudioModeManager melcoApp = getAmmInstance();

        AudioModeManager.OnRingtoneMuteStateListener listener = mock(
                AudioModeManager.OnRingtoneMuteStateListener.class);

        melcoApp.registerOnRingtoneMuteStateListener(listener);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION,
                new byte[]{
                        RingtoneMuteControlRequest.MUTE_STATE_OFF
                });
        mVcpuEmulator.prepareCmdForRequest(cmd, RingtoneMuteControlRequest.class);

        melcoApp.requestChangeRingtoneMute(RingtoneMuteControlRequest.MUTE_STATE_OFF);
        verify(listener, timeout(150)).onMuteStateRingtoneChanged(
                RingtoneMuteControlRequest.MUTE_STATE_OFF);
    }

    @Test
    public void REF_887_IT_001_AudioService_is_restarted() throws Exception {
        mVehiclePowerServiceListener.onAppRestart();
        verify(mLogMock, timeout(100)).d(DLog.LOG_ID_AUDIOMODESERVICE_2096);
        verify(mLogMock, timeout(100)).d(DLog.LOG_ID_AUDIOMODESERVICE_2097);
    }

    @Test
    public void REF_908_IT_001_App_trying_to_play_sound_in_AudioModeOff() {
        int audioSourceIdEntApp = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
        AudioModeManager melcoApp = getAmmInstance();
        EntertainmentActionListener listener = spy(new EntertainmentActionListener());

        Whitebox.setInternalState(Whitebox.getInternalState(
                Whitebox.getInternalState(mAudioModeService,
                        TestConstants.AUDIO_MODE_CONNECTOR),
                TestConstants.AUDIO_STATE_MACHINE),
                TestConstants.CURRENT_AUDIO_MODE_STATUS,
                AudioModeManagerControlResponse.AUDIO_MODE_OFF);

        melcoApp.requestSourceChangeStart(audioSourceIdEntApp, listener);
        verify(listener, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp), eq(AudioModeManager.ACTION_WAIT), anyObject());
    }

    @Test
    public void REF_891_IT_001_App_trying_to_play_sound_in_AudioModeOnWithoutEntertainment() {
        int audioSourceIdEntApp = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
        AudioModeManager melcoApp = getAmmInstance();
        EntertainmentActionListener listener = spy(new EntertainmentActionListener());

        Whitebox.setInternalState(Whitebox.getInternalState(
                Whitebox.getInternalState(mAudioModeService,
                        TestConstants.AUDIO_MODE_CONNECTOR),
                TestConstants.AUDIO_STATE_MACHINE),
                TestConstants.CURRENT_AUDIO_MODE_STATUS,
                AudioModeManagerControlResponse.AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT);

        melcoApp.requestSourceChangeStart(audioSourceIdEntApp, listener);
        verify(listener, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp), eq(AudioModeManager.ACTION_WAIT), anyObject());
    }

    @Test
    public void REF_893_IT_001_Source_change_when_AudioModeOFF() throws Exception {

        AudioPolicy.AudioPolicyFocusListener policyFocusListener =
                (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(AudioModeService.class,
                        TestConstants.SYSTEM_FOCUS_LISTENER).get(mAudioModeService);

        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_ALARM).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                "com.melco.test",
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION, new byte[]{
                        AudioModeStateNotification.SEQUENCE_NUMBER_NOTIFICATION,
                        AudioModeStateNotification.AUDIO_MODE_OFF
                });

        mICpuComServiceListener.onReceiveCmd(cmd);
        Thread.sleep(50);

        policyFocusListener.onAudioFocusRequest(audioFocusEnt, 1);

        verify(mLogMock, timeout(200)).d(DLog.LOG_ID_AUDIOMODESERVICE_2160,
                AudioManager.AUDIOFOCUS_REQUEST_FAILED);
    }

    @Test
    public void REF_893_IT_002_Source_change_when_AudioModeOFF() throws Exception {

        AudioPolicy.AudioPolicyFocusListener policyFocusListener =
                (AudioPolicy.AudioPolicyFocusListener) Whitebox.getField(AudioModeService.class,
                        TestConstants.SYSTEM_FOCUS_LISTENER).get(mAudioModeService);

        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(
                AudioAttributes.USAGE_ALARM).build();
        AudioFocusInfo audioFocusEnt = new AudioFocusInfo(audioAttributes, 0,
                TestConstants.CLIENT_ID_1,
                "com.melco.test",
                AudioManager.AUDIOFOCUS_GAIN, 1, 0, 0);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION, new byte[]{
                        AudioModeStateNotification.SEQUENCE_NUMBER_NOTIFICATION,
                        AudioModeStateNotification.AUDIO_MODE_OFF
                });

        mVcpuEmulator.prepareInformationInterruptRequest();
        policyFocusListener.onAudioFocusRequest(audioFocusEnt, 1);

        verify(mLogMock, timeout(100)).d(DLog.LOG_ID_AUDIOMODESERVICE_2160,
                AudioManager.AUDIOFOCUS_REQUEST_GRANTED);

        mICpuComServiceListener.onReceiveCmd(cmd);

        verify(mLogMock, timeout(100)).d(DLog.LOG_ID_AUDIOMODESERVICE_2161,
                AudioManager.AUDIOFOCUS_LOSS);
    }

    @Test
    public void REF_893_IT_003_Source_change_when_AudioModeOFF() throws Exception {
        int audioSourceInf =
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT;

        AudioModeManager melcoApp = getAmmInstance();
        InformationActionListener listenerApp = spy(new InformationActionListener());

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION, new byte[]{
                        AudioModeStateNotification.SEQUENCE_NUMBER_NOTIFICATION,
                        AudioModeStateNotification.AUDIO_MODE_OFF
                });

        mICpuComServiceListener.onReceiveCmd(cmd);
        Thread.sleep(150);

        mVcpuEmulator.prepareInformationInterruptRequest();
        melcoApp.startInterrupt(audioSourceInf, listenerApp);

        verify(listenerApp, timeout(150)).onRequestInformationAction(
                eq(audioSourceInf), eq(AudioModeManager.ACTION_DENY), anyObject());
    }

    @Test
    public void REF_893_IT_004_Source_change_when_AudioModeOFF() throws RemoteException {
        int audioSourceInf =
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT;

        AudioModeManager melcoApp = getAmmInstance();
        InformationActionListener listenerApp = spy(new InformationActionListener());

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION, new byte[]{
                        AudioModeStateNotification.SEQUENCE_NUMBER_NOTIFICATION,
                        AudioModeStateNotification.AUDIO_MODE_OFF
                });

        mVcpuEmulator.prepareInformationInterruptRequest();
        melcoApp.startInterrupt(audioSourceInf, listenerApp);

        verify(listenerApp, timeout(150)).onRequestInformationAction(
                eq(audioSourceInf), eq(AudioModeManager.ACTION_START), anyObject());

        mICpuComServiceListener.onReceiveCmd(cmd);

        verify(listenerApp, timeout(150)).onRequestInformationAction(
                eq(audioSourceInf), eq(AudioModeManager.ACTION_STOP), anyObject());
    }

    @Test
    public void REF_878_IT_001_New_request_is_mixed_with_the_current() throws InterruptedException {
        int audioSourceIdEntApp = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM;

        AudioModeManager melcoApp = getAmmInstance();
        EntertainmentActionListener listenerEnt = spy(new EntertainmentActionListener());

        AudioModeManager confToneApp = getAmmInstance();
        AudioModeManager.OnConfirmationToneStateListener listenerConfTone = spy(
                new AudioModeManager.OnConfirmationToneStateListener() {

                    private int invocationNumber = 0;

                    @Override
                    public void onConfirmationToneChanged(int confirmationToneStatus) {
                        if (invocationNumber == 0) {
                            Assert.assertEquals(AudioModeManager.SYSSOUND_ACTIVE,
                                    confirmationToneStatus);
                        } else if (invocationNumber == 1) {
                            Assert.assertEquals(AudioModeManager.SYSSOUND_DEACTIVE,
                                    confirmationToneStatus);
                        } else {
                            fail();
                        }
                        invocationNumber++;
                    }
                });

        mVcpuEmulator.prepareSourceChangeRequest();
        melcoApp.requestSourceChangeStart(audioSourceIdEntApp, listenerEnt);
        verify(listenerEnt, timeout(150)).onRequestEntertainmentAction(
                eq(audioSourceIdEntApp), eq(AudioModeManager.ACTION_START), anyObject());


        confToneApp.registerConfirmationToneEventCallback(listenerConfTone);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE, new byte[]{
                        TestConstants.SEQUENCE_NUMBER,
                        ConfirmationTonesPlayResponse.CONFIRMATION_PLAY_TONES_TYPE_CONF1,
                        ConfirmationTonesPlayResponse.RESULT_ACCEPT
                });

        mVcpuEmulator.prepareCmdForRequest(cmd, ConfirmationTonesPlayRequest.class);
        confToneApp.playConfirmationTone(
                AudioModeManager.CONFIRMATION_TONE_1);

        Thread.sleep(500);
        verify(listenerConfTone, times(2)).onConfirmationToneChanged(anyInt());
    }

    @Test
    public void REF_905_IT_001_1stPartyApp_AppService_set_Mute_to_On() throws InterruptedException {
        AudioModeManager settingsApp = getAmmInstance();
        AudioModeManager.OnEntertainmentMuteStateListener listener =
                mock(AudioModeManager.OnEntertainmentMuteStateListener.class);

        settingsApp.registerOnEntertainmentMuteStateChangeListener(listener);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION,
                new byte[]{
                        MuteStateChangeNotification.MUTE_STATE_ON
                });
        Thread.sleep(50);
        mVcpuEmulator.prepareCmdForRequest(cmd, MuteControlRequest.class);
        Thread.sleep(150);
        settingsApp.requestChangeEntertainmentMute(AudioModeManager.MUTE_ON);

        Thread.sleep(200);
        verify(listener, timeout(300)).onEntertainmentMuteStateChanged(
                AudioModeManager.MUTE_ON);
    }

    @Test
    public void REF_903_IT_001_1stPartyApp_AppService_set_Mute_to_Off()
            throws InterruptedException {
        AudioModeManager settingsApp = getAmmInstance();
        AudioModeManager.OnEntertainmentMuteStateListener listener =
                mock(AudioModeManager.OnEntertainmentMuteStateListener.class);

        settingsApp.registerOnEntertainmentMuteStateChangeListener(listener);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION,
                new byte[]{
                        MuteStateChangeNotification.MUTE_STATE_OFF
                });
        Thread.sleep(50);
        mVcpuEmulator.prepareCmdForRequest(cmd, MuteControlRequest.class);
        Thread.sleep(150);
        settingsApp.requestChangeEntertainmentMute(AudioModeManager.MUTE_OFF);

        Thread.sleep(200);
        verify(listener, timeout(300)).onEntertainmentMuteStateChanged(AudioModeManager.MUTE_OFF);
    }

    @Test
    public void REF_913_IT_001_1stPartyApp_AppService_toogle_Mute() throws InterruptedException {
        AudioModeManager settingsApp = getAmmInstance();
        AudioModeManager.OnEntertainmentMuteStateListener listener =
                mock(AudioModeManager.OnEntertainmentMuteStateListener.class);

        settingsApp.registerOnEntertainmentMuteStateChangeListener(listener);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION,
                new byte[]{
                        MuteControlRequest.MUTE_STATE_OFF
                });
        Thread.sleep(50);
        mVcpuEmulator.prepareCmdForRequest(cmd, MuteControlRequest.class);
        Thread.sleep(200);
        settingsApp.requestChangeEntertainmentMute(AudioModeManager.MUTE_TOGGLE);

        Thread.sleep(200);
        verify(listener, timeout(300)).onEntertainmentMuteStateChanged(AudioModeManager.MUTE_OFF);
    }

    @Test
    public void REF_881_IT_001_1stPartyApp_AppService_get_Mute_status() {
        AudioModeManager settingsApp = getAmmInstance();
        AudioModeManager.Callback<Integer> callback = mock(AudioModeManager.Callback.class);

        CpuCommand cmd = mVcpuEmulator.createCpuCommand(
                VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_GETTING_RESPONSE,
                new byte[]{
                        MuteStateGettingResponse.MUTE_STATE_OFF
                });
        mVcpuEmulator.prepareCmdForRequest(cmd, MuteStateGettingRequest.class);

        settingsApp.requestEntertainmentMuteState(callback);

        verify(callback, timeout(50)).onResponse(null, AudioModeManager.MUTE_OFF);
    }

    @Test
    public void REF_28372_IT_001_start_stop_ECALL_with_END_POINT() {
        // No errors case
        switchGen5Features(mAudioModeService, true);
        AudioModeManager TBMService = getAmmInstance();
        AudioModeManager endPointService = getAmmInstance();

        endPointService.registerOnEndPointStreamChangeListener(
                new AudioModeManager.OnEndPointStreamChangeListener() {
                    int invocationNum = 0;

                    @Override
                    public void onEndPointStreamChangeAction(int action) {
                        endPointService.setEndPointStreamChangeResult(
                                AudioModeManager.END_POINT_NO_ERROR);
                        if (invocationNum == 0) {
                            assertEquals(AudioModeManager.END_POINT_START, action);
                        } else if (invocationNum == 1) {
                            assertEquals(AudioModeManager.END_POINT_STOP, action);
                        } else {
                            fail("To many invocations");
                        }
                        invocationNum++;
                    }
                });

        mVcpuEmulator.prepareInformationInterruptRequest();
        InformationActionListener listener = spy(new InformationActionListener());
        TBMService.startInterrupt(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL, listener);
        verify(listener, timeout(100)).onRequestInformationAction(
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL),
                eq(AudioModeManager.ACTION_START), any());

        mVcpuEmulator.prepareInformationInterruptRequest();
        TBMService.stopInterrupt(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL, listener);
    }

    @Test
    public void REF_28372_IT_002_start_stop_ECALL_with_END_POINT() {
        // End point error case / rollback case
        switchGen5Features(mAudioModeService, true);

        final int audioSourceIdForTBM = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;
        AudioModeManager TBMService = getAmmInstance();

        AudioModeManager endPointService = getAmmInstance();
        AtomicInteger invocations = new AtomicInteger(0);

        endPointService.registerOnEndPointStreamChangeListener(
                new AudioModeManager.OnEndPointStreamChangeListener() {
                    @Override
                    public void onEndPointStreamChangeAction(int action) {
                        endPointService.setEndPointStreamChangeResult(
                                AudioModeManager.END_POINT_OTHER_ERROR);
                        if (invocations.get() == 0) {
                            assertEquals(AudioModeManager.END_POINT_START, action);
                        } else if (invocations.get() == 1) {
                            assertEquals(AudioModeManager.END_POINT_START, action);
                        } else if (invocations.get() == 2) {
                            assertEquals(AudioModeManager.END_POINT_STOP, action);
                        } else if (invocations.get() == 3) {
                            assertEquals(AudioModeManager.END_POINT_STOP, action);
                        }
                        else {
                            fail("To many invocations");
                        }
                        invocations.incrementAndGet();
                    }
                });

        mVcpuEmulator.prepareInformationInterruptRequest();
        InformationActionListener listenerInf = spy(new InformationActionListener());
        TBMService.startInterrupt(audioSourceIdForTBM, listenerInf);
        verify(listenerInf, timeout(100)).onRequestInformationAction(
                eq(audioSourceIdForTBM),
                eq(AudioModeManager.ACTION_DENY), any());
        assertEquals(2, invocations.get());
    }

    @Test
    public void REF_28372_IT_003_start_stop_ECALL_with_END_POINT() throws InterruptedException {
        // Starting E-CALL during A-CALL case
        switchGen5Features(mAudioModeService, true);
        AudioModeManager TBMService = getAmmInstance();
        AudioModeManager endPointService = getAmmInstance();

        final int audioSourceIdAcall = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL;
        final int audioSourceIdEcall = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;

        AudioModeManager.OnEndPointStreamChangeListener endPointStreamChangeListener =
                spy(new AudioModeManager.OnEndPointStreamChangeListener() {
                    int invocationNum = 0;
                    @Override
                    public void onEndPointStreamChangeAction(int action) {
                        endPointService.setEndPointStreamChangeResult(
                                AudioModeManager.END_POINT_NO_ERROR);
                        if (invocationNum == 0) {
                            assertEquals(AudioModeManager.END_POINT_START, action);
                        } else if (invocationNum == 1) {
                            assertEquals(AudioModeManager.END_POINT_STOP, action);
                        } else if (invocationNum == 2) {
                            assertEquals(AudioModeManager.END_POINT_START, action);
                        } else if (invocationNum == 3) {
                            assertEquals(AudioModeManager.END_POINT_STOP, action);
                        } else {
                            fail("To many invocations");
                        }
                        invocationNum++;
                    }
                });
        endPointService.registerOnEndPointStreamChangeListener(endPointStreamChangeListener);

        mVcpuEmulator.prepareInformationInterruptRequest();
        InformationActionListener listener = spy(new InformationActionListener());
        TBMService.startInterrupt(audioSourceIdAcall, listener);
        verify(listener, timeout(100)).onRequestInformationAction(
                eq(audioSourceIdAcall),
                eq(AudioModeManager.ACTION_START), any());

        mVcpuEmulator.prepareInformationInterruptRequest();
        TBMService.startInterrupt(audioSourceIdEcall, listener);
        verify(listener, timeout(100)).onRequestInformationAction(
                eq(audioSourceIdEcall),
                eq(AudioModeManager.ACTION_START), any());
        verify(listener, timeout(100)).onRequestInformationAction(
                eq(audioSourceIdAcall),
                eq(AudioModeManager.ACTION_STOP), any());

        TBMService.stopInterrupt(audioSourceIdEcall, listener);
        Thread.sleep(100);
        verify(endPointStreamChangeListener,
                times(4)).onEndPointStreamChangeAction(anyInt());
    }

    @Test
    public void REF_28373_IT_001_reconnect_USB_during_ECALL() throws InterruptedException {
        switchGen5Features(mAudioModeService, true);
        AtomicInteger invocationNum = new AtomicInteger(0);

        final int audioSourceIdForTBM = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;
        AudioModeManager TBMService = getAmmInstance();

        AudioModeManager endPointService = getAmmInstance();

        AudioModeManager.OnEndPointStreamChangeListener listener =
                spy(new AudioModeManager.OnEndPointStreamChangeListener() {
                    @Override
                    public void onEndPointStreamChangeAction(int action) {
                        invocationNum.incrementAndGet();
                        endPointService.setEndPointStreamChangeResult(
                                AudioModeManager.END_POINT_NO_ERROR);
                    }
                });
        endPointService.registerOnEndPointStreamChangeListener(listener);

        mVcpuEmulator.prepareInformationInterruptRequest();
        InformationActionListener listenerInf = spy(new InformationActionListener());
        TBMService.startInterrupt(audioSourceIdForTBM, listenerInf);

        verify(listenerInf, timeout(100)).onRequestInformationAction(
                eq(audioSourceIdForTBM),
                eq(AudioModeManager.ACTION_START), any());
        assertEquals(1, invocationNum.get());

        endPointService.unregisterOnEndPointStreamChangeListener(listener);
        endPointService.registerOnEndPointStreamChangeListener(listener);

        Thread.sleep(500);
        verify(listener, times(2)).onEndPointStreamChangeAction(anyInt());
        assertEquals(2, invocationNum.get());
    }
}