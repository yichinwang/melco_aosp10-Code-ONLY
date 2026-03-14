/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService.SAMPLING_16000;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService.USECASE_MIC_ONLY;

import static org.mockito.Matchers.anyList;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Matchers.isA;
import static org.mockito.Matchers.notNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;

import android.content.Intent;
import android.media.AudioManager;
import android.media.AudioSystem;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AudioSignalProcessingServiceImpl;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Locale;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IAudioSignalProcessingService.class, AudioSignalProcessingService.class,
        ExtSrvManager.class, VehiclePowerServiceManager.class, AudioSystem.class,
        CpuComManager.class, AudioManager.class, DLog.class})
public class AudioSignalProcessingServiceIntegrationTests {
    @Mock
    IBinder mIBinderMock;
    @Mock
    IBinder mIBinderMockESM;
    @Mock
    IBinder mIBinderMockVPS;
    @Mock
    IBinder mIBinderMockCCM;

    private AudioSignalProcessingServiceImpl mAudioSignalProcessingServiceImpl = null;
    private AudioSignalProcessingService mAudioSignalProcessingService = null;
    private IAudioSignalProcessingService.Stub mIAudioSignalProcessingServiceBinder = null;
    private IVehiclePowerServiceListener mVehiclePowerServiceListener = null;
    private ICpuComServiceListener.Stub mCpuComServiceListener = null;

    //Startup services
    @Mock
    private VehiclePowerServiceManager mVehiclePowerServiceManager;
    @Mock
    private ExtSrvManager mExtSrvManager;
    @Mock
    private CpuComManager mCpuComManager;
    @Mock
    private DLog mLogMock;

    private void mockExtServMng() {
        when(mExtSrvManager.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(mIBinderMockVPS);

        when(mExtSrvManager.getService(Const.CPU_COM_SERVICE)).thenReturn(mIBinderMockCCM);

        Mockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        //For "implement" mocked methods we use doAnswer. We define when this code has been invoked.
        //(InvocationOnMock invocation) is array of arguments, which were passed to the calling
        // method. Using spy() we can check object state and all methods which were called

        doAnswer((InvocationOnMock invocation) -> {
            mIAudioSignalProcessingServiceBinder = spy((IAudioSignalProcessingService.Stub)
                    invocation.getArguments()[1]);
            return null;
        }).when(mExtSrvManager).addService(eq(Const.AUDIO_SIGNAL_PROCESSING_SERVICE),
                isA(IAudioSignalProcessingService.Stub.class));
    }

    /**
     * Vehicle Power Service Manager is used for notification AMM about changes of power mode. This
     * manager Starts, Stops, Restarts, Resumes AMicService. We get implementation of listener for
     * this service and store here.
     *
     * @throws RemoteException
     */
    private void mockVhcPwrServMng() throws RemoteException {
        Mockito.when(
                VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        doAnswer((InvocationOnMock invocation) -> {
            mVehiclePowerServiceListener =
                    (IVehiclePowerServiceListener.Stub) invocation.getArguments()[0];
            mVehiclePowerServiceListener.onAppStart();
            return null;
        }).when(mVehiclePowerServiceManager).subscribeFWService(
                notNull(IVehiclePowerServiceListener.class),
                anyString());
    }

    private void mockCpuComMng() throws RemoteException {
        when(CpuComManager.getInstance()).thenReturn(mCpuComManager);

        doAnswer((InvocationOnMock invocation) -> {
            mCpuComServiceListener =
                    (ICpuComServiceListener.Stub) invocation.getArguments()[1];
            return null;
        }).when(mCpuComManager).subscribeListCB(
                anyList(),
                notNull(ICpuComServiceListener.class));
    }

    private AudioSignalProcessingService getAspsInstance() {
        AudioSignalProcessingService.setBinder(mIBinderMock);
        AudioSignalProcessingService audioSignalProcessingService =
                AudioSignalProcessingService.getInstance();
        Assert.assertNotNull(audioSignalProcessingService);
        return audioSignalProcessingService;
    }

    private void reInitAspsImplWithMockedAm(AudioManager audioManager) {
        Intent mockedIntent = mock(Intent.class);
        Bundle mockedBundle = mock(Bundle.class);
        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());

        mAudioSignalProcessingServiceImpl.onDestroy();
        mAudioSignalProcessingServiceImpl.setMockedAudioManager(audioManager);
        mAudioSignalProcessingServiceImpl.onCreate();
        mAudioSignalProcessingServiceImpl.onStartCommand(mockedIntent, 0, 0);
    }

    /**
     * Here we mocked all services and added implementation for methods of these services
     *
     * @throws RemoteException
     */
    private void mockStartupServices() throws RemoteException {
        mockStatic(ExtSrvManager.class);
        mockStatic(CpuComManager.class);
        mockStatic(VehiclePowerServiceManager.class);

        mockExtServMng();
        mockVhcPwrServMng();
        mockCpuComMng();
    }

    private void startAudioSignalProcessingService() {
        try {
            mockStartupServices();
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        Intent mockedIntent = mock(Intent.class);
        Bundle mockedBundle = mock(Bundle.class);
        when(mockedIntent.getExtras()).thenReturn(mockedBundle);
        when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);

        mAudioSignalProcessingServiceImpl = new AudioSignalProcessingServiceImpl();
        mAudioSignalProcessingServiceImpl.onCreate();
        mAudioSignalProcessingServiceImpl.onStartCommand(mockedIntent, 0, 0);
    }

    @Before
    public void preconditions() {
        mockStatic(DLog.class);
        when(DLog.getInstanceForSigProcSrv()).thenReturn(mLogMock);
        when(DLog.getInstanceForSigProcMgr()).thenReturn(mLogMock);

        startAudioSignalProcessingService();

        mockStatic(IAudioSignalProcessingService.Stub.class);
        Mockito.when(IAudioSignalProcessingService.Stub.asInterface(mIBinderMock)).thenReturn(
                mIAudioSignalProcessingServiceBinder);
    }

    @After
    public void stopAll() {
        try {
            mVehiclePowerServiceListener.onAppStop();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        mAudioSignalProcessingServiceImpl.onDestroy();
    }

    @Test
    public void AudioSignalProcessing_Startup() {
        AudioSignalProcessingService audioSignalProcessingService = getAspsInstance();

        audioSignalProcessingService.setMode(USECASE_MIC_ONLY, SAMPLING_16000);
        int mode = Whitebox.getInternalState(audioSignalProcessingService, "mUseCase");
        int samplingRate = Whitebox.getInternalState(audioSignalProcessingService, "mSampling");
        Assert.assertEquals(USECASE_MIC_ONLY, mode);
        Assert.assertEquals(SAMPLING_16000, samplingRate);

        audioSignalProcessingService.setConfigData("0000");
        String id = Whitebox.getInternalState(audioSignalProcessingService, "mId");
        Assert.assertEquals("0000", id);
        
        audioSignalProcessingService.start();
        String startParameters = AudioManager.sParameters;
        String expectedStartParameters = String.format(Locale.US, "%s=%d;%s=%d;%s=%s;%s=%s",
                "AUDIO_SIGNAL_PROCESSING_RATE", samplingRate,
                "AUDIO_SIGNAL_PROCESSING_USE_CASE", mode,
                "AUDIO_SIGNAL_PROCESSING_CONF", id,
                "AUDIO_SIGNAL_PROCESSING_START", "true");
        Assert.assertEquals(startParameters, expectedStartParameters);

        audioSignalProcessingService.stop();
        String stopParameters = AudioManager.sParameters;
        String expectedStopParameters = String.format(Locale.US, "%s=%d;%s=%s",
                "AUDIO_SIGNAL_PROCESSING_USE_CASE", mode,
                "AUDIO_SIGNAL_PROCESSING_START", "false");
        Assert.assertEquals(stopParameters, expectedStopParameters);
    }

    @Test
    public void REF_876_IT_Hardware_Key_Mute_Control() throws RemoteException {
        AudioSignalProcessingService firstPartyApp = getAspsInstance();

        String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE =
                "AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE";
        String KEY_MUTE_STATE_TOGGLE = "TOGGLE";

        CpuCommand cmd = new CpuCommand();
        cmd.cmd = VCpuCommands.CMD_AUDIO;
        cmd.subCmd = VCpuCommands.SUBCMD_AUDIO_IN_CALL_MUTE_HW_KEY_PRESS_NOTIFICATION;

        AudioManager mAudioManager = mock(AudioManager.class);
        when(mAudioManager.getParameters(AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE))
                .thenReturn(AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE + "="
                        + KEY_MUTE_STATE_TOGGLE);

        reInitAspsImplWithMockedAm(mAudioManager);

        firstPartyApp.registerOnMicMuteStateListener(
                new AudioSignalProcessingService.OnMicMuteStateChangedListener() {
                @Override
                public void onMicMuteStateChanged(int micMuteState) {
              	    Assert.assertEquals(AudioSignalProcessingService.MIC_MUTE_STATE_TOGGLE,
                      	    micMuteState);
                }
        });

        mCpuComServiceListener.onReceiveCmd(cmd);
    }

    @Test
    public void REF_870_IT_001_SoundDebug() {
        AudioSignalProcessingService audioSignalProcessingService = getAspsInstance();

        audioSignalProcessingService.setMode(USECASE_MIC_ONLY, SAMPLING_16000);

        int mode = Whitebox.getInternalState(audioSignalProcessingService, "mUseCase");
        int samplingRate = Whitebox.getInternalState(
                audioSignalProcessingService, "mSampling");
        Assert.assertEquals(USECASE_MIC_ONLY, mode);
        Assert.assertEquals(SAMPLING_16000, samplingRate);

        audioSignalProcessingService.setConfigData("0000");
        String id = Whitebox.getInternalState(audioSignalProcessingService, "mId");
        Assert.assertEquals("0000", id);

        audioSignalProcessingService.startAudioSignalProcessingDebugService();
        verify(mLogMock, times(1)).d(
                DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3027);
        
        audioSignalProcessingService.stopAudioSignalProcessingDebugService();
        verify(mLogMock, times(1)).d(
                DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3028);
    }
}
