/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ammsampleappservice;

import android.app.Service;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;

import static com.google.common.truth.Truth.assertThat;
import static com.mitsubishielectric.ahu.appservice.ammsampleappservice.AmmSampleAppServiceLog.SAMPLE_FUNCTION_ID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        AudioMicManager.class,
        AudioModeManager.class,
        AmmSampleServiceConnecter.class,
        AudioSignalProcessingService.class,
        MediaPlayer.class,
        LogdogCyclic.class,
        ServiceLog.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic",
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class AmmSampleAppServiceTest {

    @Mock
    private AmmSampleServiceConnecter mockSampleServiceConnecter;

    @Mock
    private AssetFileDescriptor mockAssetFileDescriptor;

    @Mock
    private AssetManager mockAssetManager;

    @Mock
    private AudioAttributes mockAudioAttributes;

    @Mock
    private AudioManager mockAudioManager;

    @Mock
    private AudioMicManager mockAudioMicManager;

    @Mock
    private AudioModeManager mockAudioModeManager;

    @Mock
    private AudioRecord mockAudioRecord;

    @Mock
    private AudioSignalProcessingService mockAudioSignalProcessingService;

    @Mock
    private AudioTrack mockAudioTrack;

    @Mock
    private Bundle mockBundle;

    @Mock
    private IBinder mockIBinder;

    @Mock
    private Intent mockIntent;

    @Mock
    private IAudioResponseListener mockIAudioResponseListener;

    @Mock
    private LogdogCyclic mockLogdogCyclic;

    @Mock
    private MediaPlayer mockMediaPlayer;

    @Mock
    private ServiceLog mockServiceLog;

    @Mock
    private Thread mockThread;

    private AmmSampleAppService testClass;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(AudioMicManager.class);
        PowerMockito.mockStatic(AudioModeManager.class);
        PowerMockito.mockStatic(AudioSignalProcessingService.class);
        PowerMockito.mockStatic(LogdogCyclic.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        PowerMockito.mockStatic(MLog.class);

        when(AudioMicManager.getInstance()).thenReturn(mockAudioMicManager);
        when(AudioModeManager.getInstance()).thenReturn(mockAudioModeManager);
        when(AudioSignalProcessingService.getInstance()).thenReturn(mockAudioSignalProcessingService);
        when(LogdogCyclic.getInstance(anyInt())).thenReturn(mockLogdogCyclic);

        whenNew(AmmSampleServiceConnecter.class).withAnyArguments().thenReturn(mockSampleServiceConnecter);
        whenNew(ServiceLog.class).withAnyArguments().thenReturn(mockServiceLog);

        testClass = new AmmSampleAppService();
    }

    @Test
    public void onCreate() {
        // call tested API
        testClass.onCreate();
        // verify test result
        verifyStatic(MLog.class);
        MLog.initialize(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.logMessageFormats);
    }

    @Test
    public void onDestroy1() {
        ReflectionTestUtils.setField(testClass, "mServiceLog", mockServiceLog);
        ReflectionTestUtils.setField(testClass, "mServiceConnecter", mockSampleServiceConnecter);
        // call tested API
        testClass.onDestroy();
        // verify test result
        verify(mockServiceLog).logOnDestroy();
        verify(mockSampleServiceConnecter).disconnect();
    }

    @Test
    public void onDestroy2() {
        ReflectionTestUtils.setField(testClass, "mServiceLog", mockServiceLog);
        ReflectionTestUtils.setField(testClass, "mServiceConnecter", mockSampleServiceConnecter);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerInfo", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mCarPlay", true);
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        ReflectionTestUtils.setField(testClass, "mAudioManager", mockAudioManager);
        // call tested API
        testClass.onDestroy();
        // verify test result
        verify(mockServiceLog).logOnDestroy();
        verify(mockSampleServiceConnecter).disconnect();
    }

    @Test
    public void onStartCommand() {
        ReflectionTestUtils.setField(testClass, "mServiceLog", mockServiceLog);
        ReflectionTestUtils.setField(testClass, "mServiceConnecter", mockSampleServiceConnecter);
        // call tested API
        int actual = testClass.onStartCommand(mockIntent, 0, 1);
        // verify test result
        verify(mockServiceLog).logOnStartCommand();
        verify(mockSampleServiceConnecter).connectToEsm(mockIntent);
        assertThat(actual).isEqualTo(Service.START_STICKY);
    }

    @Test
    public void onBind() {
        ReflectionTestUtils.setField(testClass, "mServiceLog", mockServiceLog);
        ReflectionTestUtils.setField(testClass, "mServiceConnecter", mockSampleServiceConnecter);
        // call tested API
        IAmmSampleAppService.Stub actual = (IAmmSampleAppService.Stub) testClass.onBind(mockIntent);
        // verify test result
        verify(mockServiceLog).logOnBind();
        verify(mockSampleServiceConnecter).connectToEsm(null);
        assertThat(actual).isNotNull();
    }

    @Test
    public void changeVolume() throws RemoteException {
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService)ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.changeVolume(10, 10);
        // verify test result
        verify(mockAudioModeManager).requestChangeVolume(10, 10);
    }

    @Test
    public void getAudioAttributes1() throws RemoteException {
        doReturn(mockAudioAttributes).when(mockAudioModeManager).getAudioAttributes(anyInt());
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService)ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.getAudioAttributes(mockBundle);
        // verify test result
        verify(mockBundle).putParcelable(anyString(), any(AudioAttributes.class));
    }

    @Test
    public void getAudioAttributes2() throws RemoteException {
        doReturn(mockAudioAttributes).when(mockAudioModeManager).getAudioAttributes(anyInt());
        doThrow(new IllegalArgumentException()).when(mockBundle).putParcelable(anyString(), any(AudioAttributes.class));
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService)ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.getAudioAttributes(mockBundle);
        // verify test result
        verify(mockBundle).putParcelable(anyString(), any(AudioAttributes.class));
    }

    @Test
    public void startInterrupt() throws RemoteException {
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService)ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.startInterrupt();
        // verify test result
        // do nothing
    }

    @Test
    public void stopInterrupt() throws RemoteException {
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService)ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.stopInterrupt();
        // verify test result
        // do nothing
    }

    @Test
    public void playAudio1() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", false);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mIsStopped", false);
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.playAudio();
        // verify test result
        verify(mockAudioModeManager).requestSourceChangeStart(anyInt(), any(AudioModeManager.OnEntertainmentActionListener.class));
    }


    @Test
    public void playAudio2() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mIsStopped", true);
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.playAudio();
        // verify test result
        // do nothing
    }

    @Test
    public void playAudio3() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        ReflectionTestUtils.setField(testClass, "mIsStopped", false);
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.playAudio();
        // verify test result
        // do nothing
    }

    @Test
    public void playAudio4() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", false);
        ReflectionTestUtils.setField(testClass, "mIsStopped", true);
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.playAudio();
        // verify test result
        // do nothing
    }

    @Test
    public void pauseAudio() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(false).when(mockMediaPlayer).isPlaying();
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.pauseAudio();
        // verify test result
        // do nothing
    }

    @Test
    public void stopAudio() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(false).when(mockMediaPlayer).isPlaying();
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.stopAudio();
        // verify test result
        // do nothing
    }

    @Test
    public void setSource1() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(false).when(mockMediaPlayer).isPlaying();
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        // verify test result
        assertThat( mIAmmSampleAppService.setSource(0)).isEqualTo(8000);
    }

    @Test
    public void setSource2() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(false).when(mockMediaPlayer).isPlaying();
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        // verify test result
        assertThat( mIAmmSampleAppService.setSource(1)).isEqualTo(16000);
    }

    @Test
    public void setSource3() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(false).when(mockMediaPlayer).isPlaying();
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        // verify test result
        assertThat( mIAmmSampleAppService.setSource(2)).isEqualTo(24000);
    }

    @Test
    public void setSource4() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(false).when(mockMediaPlayer).isPlaying();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        // verify test result
        assertThat( mIAmmSampleAppService.setSource(3)).isEqualTo(24000);
    }

    @Test
    public void setSource5() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(false).when(mockMediaPlayer).isPlaying();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        // verify test result
        assertThat( mIAmmSampleAppService.setSource(4)).isEqualTo(16000);
    }

    @Test
    public void setSource6() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(false).when(mockMediaPlayer).isPlaying();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.setSource(5);
        // verify test result
        // do nothing
    }

    @Test
    public void setMicGain1() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        // verify test result
        assertThat( mIAmmSampleAppService.setMicGain(21)).isEqualTo(-1);
    }

    @Test
    public void setMicGain2() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.setMicGain(1);
        // verify test result
        verify(mockAudioSignalProcessingService).setMicGain(anyInt());
    }

    @Test
    public void setMicGain3() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        // verify test result
        assertThat( mIAmmSampleAppService.setMicGain(-21)).isEqualTo(-1);
    }

    @Test
    public void setMicMute1() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        doReturn(false).when(mockAudioSignalProcessingService).getMicMute();
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.setMicMute(mockIAudioResponseListener);
        // verify test result
        verify(mockIAudioResponseListener).onResponse(any(Bundle.class));
    }

    @Test
    public void setMicMute2() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        doReturn(true).when(mockAudioSignalProcessingService).getMicMute();
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.setMicMute(mockIAudioResponseListener);
        // verify test result
        verify(mockIAudioResponseListener).onResponse(any(Bundle.class));
    }

    @Test
    public void setConfigData() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        ReflectionTestUtils.setField(testClass, "mConfigData", "test");
        IAmmSampleAppService mIAmmSampleAppService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.setConfigData();
        // verify test result
        verify(mockAudioSignalProcessingService).setConfigData(anyString());
    }

    @Test
    public void setMode() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        IAmmSampleAppService.Stub mIAmmSampleAppService = (IAmmSampleAppService.Stub) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.setMode();
        // verify test result
        verify(mockAudioSignalProcessingService).setMode(anyInt(), anyInt());
    }

    @Test
    public void enable() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        IAmmSampleAppService.Stub mIAmmSampleAppService = (IAmmSampleAppService.Stub) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.enable();
        // verify test result
        verify(mockAudioSignalProcessingService).enable();
    }

    @Test
    public void disable() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        IAmmSampleAppService.Stub mIAmmSampleAppService = (IAmmSampleAppService.Stub) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.disable();
        // verify test result
        verify(mockAudioSignalProcessingService).disable();
    }

    @Test
    public void startAsp1() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSampleRateFw", 8000);
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        IAmmSampleAppService.Stub mIAmmSampleAppService = (IAmmSampleAppService.Stub) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.startAsp(mockIAudioResponseListener);
        // verify test result
        verify(mockIAudioResponseListener).onResponse(any(Bundle.class));
    }

    @Test
    public void startAsp2() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSampleRateFw", 9000);
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        IAmmSampleAppService.Stub mIAmmSampleAppService = (IAmmSampleAppService.Stub) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.startAsp(mockIAudioResponseListener);
        // verify test result
        verify(mockIAudioResponseListener).onResponse(any(Bundle.class));
    }

    @Test
    public void startAsp3() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSampleRateFw", 9000);
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        IAmmSampleAppService.Stub mIAmmSampleAppService = (IAmmSampleAppService.Stub) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        doThrow(new RemoteException()).when(mockIAudioResponseListener).onResponse(any(Bundle.class));
        // call tested API
        mIAmmSampleAppService.startAsp(mockIAudioResponseListener);
        // verify test result
        verifyStatic(MLog.class);
        MLog.i(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.START_ASP_ERROR);
    }

    @Test
    public void stopAsp() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mSampleRateFw", 9000);
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        IAmmSampleAppService.Stub mIAmmSampleAppService = (IAmmSampleAppService.Stub) ReflectionTestUtils.getField(testClass, "mIAmmSampleAppService");
        // call tested API
        mIAmmSampleAppService.stopAsp();
        // verify test result
        // do nothing
    }

    @Test
    public void onRequestInformationAction1() throws RemoteException {
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnInformationActionListener mOnInformationActionListener = (AudioModeManager.OnInformationActionListener)ReflectionTestUtils.getField(testClass, "mOnInformationActionListener");
        // call tested API
        mOnInformationActionListener.onRequestInformationAction(1, AudioModeManager.ACTION_START, reasonInfo);
        // verify test result
        verifyStatic(MLog.class);
        MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_START");
    }

    @Test
    public void onRequestInformationAction2() throws RemoteException {
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnInformationActionListener mOnInformationActionListener = (AudioModeManager.OnInformationActionListener)ReflectionTestUtils.getField(testClass, "mOnInformationActionListener");
        // call tested API
        mOnInformationActionListener.onRequestInformationAction(1, AudioModeManager.ACTION_PAUSE, reasonInfo);
        // verify test result
        verifyStatic(MLog.class);
        MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_PAUSE");
    }

    @Test
    public void onRequestInformationAction3() throws RemoteException {
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnInformationActionListener mOnInformationActionListener = (AudioModeManager.OnInformationActionListener)ReflectionTestUtils.getField(testClass, "mOnInformationActionListener");
        // call tested API
        mOnInformationActionListener.onRequestInformationAction(1, AudioModeManager.ACTION_STOP, reasonInfo);
        // verify test result
        verifyStatic(MLog.class);
        MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_STOP");
    }

    @Test
    public void onRequestInformationAction4() throws RemoteException {
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnInformationActionListener mOnInformationActionListener = (AudioModeManager.OnInformationActionListener)ReflectionTestUtils.getField(testClass, "mOnInformationActionListener");
        // call tested API
        mOnInformationActionListener.onRequestInformationAction(1, AudioModeManager.ACTION_WAIT, reasonInfo);
        // verify test result
        verifyStatic(MLog.class);
        MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_WAIT");
    }

    @Test
    public void onRequestInformationAction5() throws RemoteException {
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnInformationActionListener mOnInformationActionListener = (AudioModeManager.OnInformationActionListener)ReflectionTestUtils.getField(testClass, "mOnInformationActionListener");
        // call tested API
        mOnInformationActionListener.onRequestInformationAction(1, AudioModeManager.ACTION_RESUME, reasonInfo);
        // verify test result
        verifyStatic(MLog.class);
        MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_RESUME");
    }

    @Test
    public void onRequestInformationAction6() throws RemoteException {
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnInformationActionListener mOnInformationActionListener = (AudioModeManager.OnInformationActionListener)ReflectionTestUtils.getField(testClass, "mOnInformationActionListener");
        // call tested API
        mOnInformationActionListener.onRequestInformationAction(1, AudioModeManager.ACTION_DENY, reasonInfo);
        // verify test result
        verifyStatic(MLog.class);
        MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_DENY");
    }

    @Test
    public void onRequestInformationAction7() throws RemoteException {
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnInformationActionListener mOnInformationActionListener = (AudioModeManager.OnInformationActionListener)ReflectionTestUtils.getField(testClass, "mOnInformationActionListener");
        // call tested API
        mOnInformationActionListener.onRequestInformationAction(1, 15, reasonInfo);
        // verify test result
        verifyStatic(MLog.class);
        MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG,
                "Unable to recognize entertainment command");
    }

    @Test
    public void onEntertainmentMuteStateChanged1() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        AudioModeManager.OnEntertainmentMuteStateListener mOnEntertainmentMuteStateListener = (AudioModeManager.OnEntertainmentMuteStateListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentMuteStateListener");
        // call tested API
        mOnEntertainmentMuteStateListener.onEntertainmentMuteStateChanged(1);
        // verify test result
        verify(mockMediaPlayer).pause();
    }

    @Test
    public void onEntertainmentMuteStateChanged2() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        AudioModeManager.OnEntertainmentMuteStateListener mOnEntertainmentMuteStateListener = (AudioModeManager.OnEntertainmentMuteStateListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentMuteStateListener");
        // call tested API
        mOnEntertainmentMuteStateListener.onEntertainmentMuteStateChanged(2);
        // verify test result
        verify(mockMediaPlayer).start();
    }

    @Test
    public void onEntertainmentMuteStateChanged3() throws RemoteException {
        AudioModeManager.OnEntertainmentMuteStateListener mOnEntertainmentMuteStateListener = (AudioModeManager.OnEntertainmentMuteStateListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentMuteStateListener");
        // call tested API
        mOnEntertainmentMuteStateListener.onEntertainmentMuteStateChanged(10);
        // verify test result
        // do nothing
    }

    @Test
    public void onVolumeStateChanged1() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        AudioModeManager.OnVolumeStateListener mOnVolumeStateListener =  (AudioModeManager.OnVolumeStateListener)ReflectionTestUtils.getField(testClass, "mOnVolumeStateListener");
        // call tested API
        mOnVolumeStateListener.onVolumeStateChanged(1, 10, true);
        // verify test result
        verify(mockIAudioResponseListener).onResponse(any(Bundle.class));
    }

    @Test
    public void onVolumeStateChanged2() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        doThrow(new RemoteException()).when(mockIAudioResponseListener).onResponse(any(Bundle.class));
        AudioModeManager.OnVolumeStateListener mOnVolumeStateListener = (AudioModeManager.OnVolumeStateListener)ReflectionTestUtils.getField(testClass, "mOnVolumeStateListener");
        // call tested API
        mOnVolumeStateListener.onVolumeStateChanged(1, 10, true);
        // verify test result
        verify(mockIAudioResponseListener).onResponse(any(Bundle.class));
    }

    @Test
    public void onAudioSourceStateChanged() throws RemoteException {
        ArrayList<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.OnAudioSourceStateListener mOnAudioSourceStateListener = (AudioModeManager.OnAudioSourceStateListener)ReflectionTestUtils.getField(testClass, "mOnAudioSourceStateListener");
        // call tested API
        mOnAudioSourceStateListener.onAudioSourceStateChanged(list);
        // verify test result
        // do nothing
    }

    @Test
    public void onRequestEntertainmentAction1() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_START, reasonInfo);
        // verify test result
        verify(mockMediaPlayer).start();
    }

    @Test
    public void onRequestEntertainmentAction2() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(true).when(mockMediaPlayer).isPlaying();
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_START, reasonInfo);
        // verify test result
        // do nothing
    }

    @Test
    public void onRequestEntertainmentAction3() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(true).when(mockMediaPlayer).isPlaying();
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_PAUSE, reasonInfo);
        // verify test result
        verify(mockMediaPlayer).pause();
    }

    @Test
    public void onRequestEntertainmentAction4() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(true).when(mockMediaPlayer).isPlaying();
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        reasonInfo.reason = 10001;
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_PAUSE, reasonInfo);
        // verify test result
        verify(mockMediaPlayer).pause();
    }

    @Test
    public void onRequestEntertainmentAction5() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        doReturn(false).when(mockMediaPlayer).isPlaying();
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_PAUSE, reasonInfo);
        // verify test result
        // do nothing
    }

    @Test
    public void onRequestEntertainmentAction6() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        doReturn(true).when(mockMediaPlayer).isPlaying();
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_STOP, reasonInfo);
        // verify test result
        verify(mockMediaPlayer).stop();
    }

    @Test
    public void onRequestEntertainmentAction7() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mIsPaused", true);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_STOP, reasonInfo);
        // verify test result
        verify(mockMediaPlayer).stop();
    }

    @Test
    public void onRequestEntertainmentAction8() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mIsPaused", false);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_RESUME, reasonInfo);
        // verify test result
        verify(mockMediaPlayer).start();
    }

    @Test
    public void onRequestEntertainmentAction9() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mIsPaused", true);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", true);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_RESUME, reasonInfo);
        // verify test result
        // do nothing
    }

    @Test
    public void onRequestEntertainmentAction10() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_WAIT, reasonInfo);
        // verify test result
        verify(mockMediaPlayer).pause();
    }

    @Test
    public void onRequestEntertainmentAction11() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener =(AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_DENY, reasonInfo);
        // verify test result
        verify(mockMediaPlayer).stop();
    }

    @Test
    public void onRequestEntertainmentAction12() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, 1005, reasonInfo);
        // verify test result
        // do nothing
    }

    @Test
    public void onRequestEntertainmentAction13() throws RemoteException {
        ReflectionTestUtils.setField(testClass, "mVolumeListener", mockIAudioResponseListener);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mIsPaused", false);
        ReflectionTestUtils.setField(testClass, "mMediaPlayerPreparedEntertainment", false);
        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener = (AudioModeManager.OnEntertainmentActionListener)ReflectionTestUtils.getField(testClass, "mOnEntertainmentActionListener");
        // call tested API
        mOnEntertainmentActionListener.onRequestEntertainmentAction(1, AudioModeManager.ACTION_START, reasonInfo);
        // verify test result
        verify(mockMediaPlayer).start();
    }


    @Test
    public void setRate80001() {
        AmmSampleAppService testClass=PowerMockito.spy(new AmmSampleAppService());
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        // call tested API
        testClass.setRate8000();
        // verify test result
        verify(testClass).startLoopTread();
    }

    @Test
    public void setRate80002() {
        AmmSampleAppService testClass=PowerMockito.spy(new AmmSampleAppService());
        AudioModeManager.setBinder(mockIBinder);
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        // call tested API
        testClass.setRate8000();
        // verify test result
        verify(testClass).startLoopTread();
    }

    @Test
    public void setRate16000() {
        AmmSampleAppService testClass=PowerMockito.spy(new AmmSampleAppService());
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        // call tested API
        testClass.setRate16000();
        // verify test result
        verify(testClass).startLoopTread();
    }

    @Test
    public void setRateStop() {
        ReflectionTestUtils.setField(testClass, "mSignalProcManager", mockAudioSignalProcessingService);
        // call tested API
        testClass.setRateStop();
        // verify test result
        verify(mockAudioSignalProcessingService).stop();
    }

    @Test
    public void stopLoopTread1() throws InterruptedException {
        ReflectionTestUtils.setField(testClass, "mLoop", mockThread);
        // call tested API
        testClass.stopLoopTread();
        // verify test result
        boolean mStopLoop = Whitebox.getInternalState(testClass,"mStopLoop");
        assertThat(mStopLoop).isTrue();
    }

    @Test
    public void stopLoopTread2() {
        ReflectionTestUtils.setField(testClass, "mLoop", mockThread);
        // call tested API
        testClass.stopLoopTread();
        // verify test result
        boolean mStopLoop = Whitebox.getInternalState(testClass,"mStopLoop");
        assertThat(mStopLoop).isTrue();
    }

    @Test
    public void onPrepared() {
        // call tested API
        testClass.onPrepared(mockMediaPlayer);
        // verify test result
        verify(mockMediaPlayer).start();
    }

    @Test
    public void onError() {
        // call tested API
        // verify test result
        assertThat(testClass.onError(mockMediaPlayer, 1, 1)).isFalse();
    }

    @Test
    public void onCompletion() {
        MediaPlayer.OnCompletionListener mMediaCompleteListener = (MediaPlayer.OnCompletionListener)ReflectionTestUtils.getField(testClass, "mMediaCompleteListener");
        // call tested API
        mMediaCompleteListener.onCompletion(mockMediaPlayer);
        // verify test result
        // do nothing
    }

    @Test
    public void startMediaPlayer1() throws Exception {
        AmmSampleAppService testClass=PowerMockito.spy(new AmmSampleAppService());
        doReturn(mockAssetManager).when(testClass).getAssets();
        doReturn(null).when(mockAssetManager).openFd(anyString());
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        // call tested API
        Whitebox.invokeMethod(testClass, "startMediaPlayer");
        // verify test result
        verify(mockAssetManager).openFd(anyString());
    }

    @Test
    public void startMediaPlayer2() throws Exception {
        AmmSampleAppService testClass=PowerMockito.spy(new AmmSampleAppService());
        doReturn(mockAssetManager).when(testClass).getAssets();
        doReturn(mockAssetFileDescriptor).when(mockAssetManager).openFd(anyString());
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        // call tested API
        Whitebox.invokeMethod(testClass, "startMediaPlayer");
        // verify test result
        verify(mockMediaPlayer).prepareAsync();
    }

    @Test
    public void stopAR1() throws Exception {
        ReflectionTestUtils.setField(testClass, "mAudioRecord", mockAudioRecord);
        // call tested API
        Whitebox.invokeMethod(testClass, "stopAR");
        // verify test result
        verify(mockAudioRecord).release();
    }

    @Test
    public void stopAR2() throws Exception {
        // call tested API
        Whitebox.invokeMethod(testClass, "stopAR");
        // verify test result
        // do nothing
    }

    @Test
    public void bufferSizeFrames1() throws Exception {
        // call tested API
        // verify test result
        assertThat(Whitebox.invokeMethod(testClass, "bufferSizeFrames", 8000)).isEqualTo(128);
    }

    @Test
    public void bufferSizeFrames2() throws Exception {
        // call tested API
        // verify test result
        assertThat(Whitebox.invokeMethod(testClass, "bufferSizeFrames", 16000)).isEqualTo(256);
    }

    @Test
    public void bufferSizeFrames3() throws Exception {
        // call tested API
        // verify test result
        assertThat(Whitebox.invokeMethod(testClass, "bufferSizeFrames", 24000)).isEqualTo(256);
    }

    @Test
    public void onAudioModeManagerConnected() throws Exception {
        // call tested API
        Whitebox.invokeMethod(testClass, "onAudioModeManagerConnected");
        // verify test result
        verify(mockAudioModeManager).registerOnAudioSourceStateListener(any(AudioModeManager.OnAudioSourceStateListener.class));
    }

    @Test
    public void registerEntertainmentPlayer1() throws Exception {
        AmmSampleAppService testClass=PowerMockito.spy(new AmmSampleAppService());
        doReturn(mockAssetManager).when(testClass).getAssets();
        doReturn(mockAssetFileDescriptor).when(mockAssetManager).openFd(anyString());
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        // call tested API
        Whitebox.invokeMethod(testClass, "registerEntertainmentPlayer", 1);
        // verify test result
        boolean mIsStopped = Whitebox.getInternalState(testClass,"mIsStopped");
        assertThat(mIsStopped).isFalse();
    }

    @Test
    public void registerEntertainmentPlayer2() throws Exception {
        AmmSampleAppService testClass=PowerMockito.spy(new AmmSampleAppService());
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mIsStopped", true);
        doReturn(mockAssetManager).when(testClass).getAssets();
        doReturn(mockAssetFileDescriptor).when(mockAssetManager).openFd(anyString());
        doReturn(true).when(mockMediaPlayer).isPlaying();
        // call tested API
        Whitebox.invokeMethod(testClass, "registerEntertainmentPlayer", 1);
        // verify test result
        boolean mIsStopped = Whitebox.getInternalState(testClass,"mIsStopped");
        assertThat(mIsStopped).isFalse();
    }

    @Test
    public void registerEntertainmentPlayer3() throws Exception {
        AmmSampleAppService testClass=PowerMockito.spy(new AmmSampleAppService());
        ReflectionTestUtils.setField(testClass, "mMediaPlayerEntertainment", mockMediaPlayer);
        ReflectionTestUtils.setField(testClass, "mIsStopped", true);
        doThrow(new IllegalArgumentException()).when(mockMediaPlayer).setAudioAttributes(any(AudioAttributes.class));
        doReturn(mockAssetManager).when(testClass).getAssets();
        doReturn(mockAssetFileDescriptor).when(mockAssetManager).openFd(anyString());
        // call tested API
        Whitebox.invokeMethod(testClass, "registerEntertainmentPlayer", 1);
        // verify test result
        boolean mIsStopped = Whitebox.getInternalState(testClass,"mIsStopped");
        assertThat(mIsStopped).isFalse();
    }

    @Test
    public void stopAT1() throws Exception {
        ReflectionTestUtils.setField(testClass, "mAudioTrack", mockAudioTrack);
        doReturn(mockAssetFileDescriptor).when(mockAssetManager).openFd(anyString());
        // call tested API
        Whitebox.invokeMethod(testClass, "stopAT");
        // verify test result
        verify(mockAudioTrack).release();
    }

    @Test
    public void stopAT2() throws Exception {
        doReturn(mockAssetFileDescriptor).when(mockAssetManager).openFd(anyString());
        // call tested API
        Whitebox.invokeMethod(testClass, "stopAT");
        // verify test result
        // do nothing
    }
}
