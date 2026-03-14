/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_MANAGER;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;

import android.os.Binder;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EMarketArea;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public final class AudioModeManagerAdapterTest {

    private final AudioModeManager mAudioModeManagerMock = mock(AudioModeManager.class);
    private final AudioMicManager mAudioMicManagerMock = mock(AudioMicManager.class);
    private final AudioSignalProcessingService mAudioSignalProcessingServiceMock =
            mock(AudioSignalProcessingService.class);

    private final AudioModeManagerAdapter mAudioModeManagerAdapter;

    public AudioModeManagerAdapterTest() {
        Mockito.doAnswer(invocation -> {
            AudioModeManager.Callback<AudioModeManager.VolumeInfo> cb = invocation.getArgument(0);
            cb.onResponse(null, null);
            return null;
        }).when(mAudioModeManagerMock).requestVolume(any());

        mAudioModeManagerAdapter = new AudioModeManagerAdapter(
                mAudioModeManagerMock,
                mAudioMicManagerMock,
                mAudioSignalProcessingServiceMock,
                EArchitectureType.ATL_MI,
                EMarketArea.EMEA);
    }

    @Test(expected = NullPointerException.class)
    public void testNullPtrParams0() {
        new AudioModeManagerAdapter(null, mAudioMicManagerMock,
                mAudioSignalProcessingServiceMock, EArchitectureType.ATL_MI, EMarketArea.EMEA);
    }

    @Test(expected = NullPointerException.class)
    public void testNullPtrParams1() {
        new AudioModeManagerAdapter(mAudioModeManagerMock, null,
                mAudioSignalProcessingServiceMock, EArchitectureType.ATL_MI, EMarketArea.EMEA);
    }

    @Test(expected = NullPointerException.class)
    public void testNullPtrParams2() {
        new AudioModeManagerAdapter(mAudioModeManagerMock, mAudioMicManagerMock,
                null, EArchitectureType.ATL_MI, EMarketArea.EMEA);
    }

    @Test
    public void checkRegisterVolumeStateListenerAfterCreateInstanceAudioModeManagerAdapter() {
        verify(mAudioModeManagerMock, times(1)).registerOnVolumeChangeListener(
                any(VolumeStateListener.class));
    }

    @Test
    public void testRequestRouting() {
        mAudioModeManagerAdapter.routeAudioForCall(ECallType.TYPE_CALL_ECALL);
        verify(mAudioModeManagerMock, times(1))
                .startInterrupt(eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL),
                                any(AudioModeManager.OnInformationActionListener.class));

        mAudioModeManagerAdapter.routeAudioForCall(ECallType.TYPE_CALL_ASSIST_1);
        verify(mAudioModeManagerMock, times(1))
                .startInterrupt(eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL),
                        any(AudioModeManager.OnInformationActionListener.class));
    }

    @Test
    public void testReleaseRouting() {
        mAudioModeManagerAdapter.unrouteAudioForCall(ECallType.TYPE_CALL_ECALL);
        verify(mAudioModeManagerMock, times(1))
                .stopInterrupt(eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL),
                               any(AudioModeManager.OnInformationActionListener.class));
    }

    @Test
    public void testReleaseRoutingFailed() {
        doThrow(IllegalStateException.class).when(mAudioModeManagerMock)
                .stopInterrupt(eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL),
                        any(AudioModeManager.OnInformationActionListener.class));
        mAudioModeManagerAdapter.unrouteAudioForCall(ECallType.TYPE_CALL_ECALL);
        verify(mAudioModeManagerMock, times(1))
                .stopInterrupt(eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL),
                        any(AudioModeManager.OnInformationActionListener.class));
    }

    @Test
    public void testReleaseRoutingInvalidCallType() {
        mAudioModeManagerAdapter.unrouteAudioForCall(ECallType.TYPE_CALL_SNA);
        verify(mAudioModeManagerMock, times(0)).stopInterrupt(anyInt(), any());
    }

    @Test
    public void testRequestMic() {
        mAudioModeManagerAdapter.requestMic(ECallType.TYPE_CALL_ECALL);
        verify(mAudioMicManagerMock, times(1))
                .requestMic(eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL),
                            any(MicEventListener.class));
    }

    @Test
    public void testReleaseMic() {
        mAudioModeManagerAdapter.releaseMic(ECallType.TYPE_CALL_ECALL);
        verify(mAudioMicManagerMock, times(1))
                .releaseMic(eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL),
                               any(MicEventListener.class));
    }

    @Test
    public void testSetVolumeNonLatamVolumeChangeRequired() {
        Mockito.doAnswer(invocation -> {
            AudioModeManager.Callback<AudioModeManager.VolumeInfo> cb = invocation.getArgument(0);
            AudioModeManager.VolumeInfo volumeInfo = new AudioModeManager.VolumeInfo();
            volumeInfo.currentVolumeGroup = AudioModeManager.VOLUME_GROUP_PHONE;
            volumeInfo.volume = new int[] { 15, 15, 10, 10, 10 };
            cb.onResponse(null, volumeInfo);
            return null;
        }).when(mAudioModeManagerMock).requestVolume(any());

        AudioModeManagerAdapter adapter = new AudioModeManagerAdapter(
                mAudioModeManagerMock,
                mAudioMicManagerMock,
                mAudioSignalProcessingServiceMock,
                EArchitectureType.ATL_MI,
                EMarketArea.EMEA);

        adapter.setDefaultVolume();
        verify(mAudioModeManagerMock).requestChangeVolume(AudioModeManager.VOLUME_GROUP_PHONE, 15);
    }

    @Test
    public void testSetVolumeLatamVolumeChangeRequired() {
        Mockito.doAnswer(invocation -> {
            AudioModeManager.Callback<AudioModeManager.VolumeInfo> cb = invocation.getArgument(0);
            AudioModeManager.VolumeInfo volumeInfo = new AudioModeManager.VolumeInfo();
            volumeInfo.currentVolumeGroup = AudioModeManager.VOLUME_GROUP_PHONE;
            volumeInfo.volume = new int[] { 15, 15, 10, 10, 10 };
            cb.onResponse(null, volumeInfo);
            return null;
        }).when(mAudioModeManagerMock).requestVolume(any());

        AudioModeManagerAdapter adapter = new AudioModeManagerAdapter(
                mAudioModeManagerMock,
                mAudioMicManagerMock,
                mAudioSignalProcessingServiceMock,
                EArchitectureType.ATL_MI,
                EMarketArea.LATAM);

        adapter.setDefaultVolume();
        verify(mAudioModeManagerMock).requestChangeVolume(AudioModeManager.VOLUME_GROUP_PHONE, 19);
    }

    @Test
    public void testSetVolumeChangeNotNeeded() {
        Mockito.doAnswer(invocation -> {
            AudioModeManager.Callback<AudioModeManager.VolumeInfo> cb = invocation.getArgument(0);
            AudioModeManager.VolumeInfo volumeInfo = new AudioModeManager.VolumeInfo();
            volumeInfo.currentVolumeGroup = AudioModeManager.VOLUME_GROUP_PHONE;
            volumeInfo.volume = new int[] { 15, 15, 25, 10, 10 };
            cb.onResponse(null, volumeInfo);
            return null;
        }).when(mAudioModeManagerMock).requestVolume(any());

        AudioModeManagerAdapter adapter = new AudioModeManagerAdapter(
                mAudioModeManagerMock,
                mAudioMicManagerMock,
                mAudioSignalProcessingServiceMock,
                EArchitectureType.ATL_MI,
                EMarketArea.EMEA);

        adapter.setDefaultVolume();
        verify(mAudioModeManagerMock, times(0)).requestChangeVolume(anyInt(), anyInt());
    }

    @Test
    public void testRestoreVolume() {
        mAudioModeManagerAdapter.restoreVolume();
        verify(mAudioModeManagerMock, times(0)).requestChangeVolume(anyInt(), anyInt());
    }

    @Test
    public void onFwServiceRestarted() {
        reset(mAudioModeManagerMock);

        mAudioModeManagerAdapter.onFwServiceRestarted(AUDIO_MODE_MANAGER, new Binder());

        verify(mAudioModeManagerMock, times(1)).registerOnVolumeChangeListener(
                any(VolumeStateListener.class));
    }

    @Test
    public void onFwServiceRestartedForAnotherService() {
        reset(mAudioModeManagerMock);

        mAudioModeManagerAdapter.onFwServiceRestarted("", new Binder());

        verifyZeroInteractions(mAudioModeManagerMock);
    }

    @Test
    public void testStartSignalProcessing() {
        final String CONFIG_DATA_CP_TEL_16K_FILE = "SSE_ECALL_16K.scd";
        mAudioModeManagerAdapter.startVoiceCallProcessing();
        verify(mAudioSignalProcessingServiceMock, times(1))
                .setMode(AudioSignalProcessingService.USECASE_ECALL_USB,
                         AudioSignalProcessingService.SAMPLING_16000);
        verify(mAudioSignalProcessingServiceMock, times(1))
                .setConfigData(CONFIG_DATA_CP_TEL_16K_FILE);
        verify(mAudioSignalProcessingServiceMock, times(1)).start();
        verifyNoMoreInteractions(mAudioSignalProcessingServiceMock);
    }

    @Test
    public void testStopSignalProcessing() {
        mAudioModeManagerAdapter.stopSignalProcessing();
        verify(mAudioSignalProcessingServiceMock, times(1)).stop();
        verifyNoMoreInteractions(mAudioSignalProcessingServiceMock);
    }

    @Test
    public void testStartVoiceCallProcessingAtlHi() {
        String configData = "SSE_ECALL_16K.scd";
        AudioModeManagerAdapter adapter = new AudioModeManagerAdapter(
                mAudioModeManagerMock,
                mAudioMicManagerMock,
                mAudioSignalProcessingServiceMock,
                EArchitectureType.ATL_HI,
                EMarketArea.NAFTA);
        adapter.startVoiceCallProcessing();
        verify(mAudioSignalProcessingServiceMock, times(1))
                .setMode(AudioSignalProcessingService.USECASE_ECALL_EAVB,
                        AudioSignalProcessingService.SAMPLING_16000);
        verify(mAudioSignalProcessingServiceMock, times(1)).setConfigData(configData);
        verify(mAudioSignalProcessingServiceMock, times(1)).start();
    }
}
