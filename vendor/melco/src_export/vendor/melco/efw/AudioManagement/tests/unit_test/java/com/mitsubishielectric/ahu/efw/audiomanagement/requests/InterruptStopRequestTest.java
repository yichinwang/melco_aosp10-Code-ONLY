/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static org.junit.Assert.assertFalse;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioStateMachine;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceInformationCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, AudioStateMachine.class, AmmService.class,
        RequestObject.class})
public class InterruptStopRequestTest {

    private IAudioModeServiceInformationCallback mAudioModeServiceInformationCallback;

    @Mock
    private DLog mDLog;

    @Mock
    private AmmService mAmmService;

    @Mock
    private AudioStateMachine mAudioStateMachine;

    private String clientId = "clientId";


    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        mAudioModeServiceInformationCallback = PowerMockito.spy(
                new IAudioModeServiceInformationCallback.Stub() {

                    @Override
                    public void dispatchAction(int audioSourceId, String clientId, int action,
                            AudioModeManager.ReasonInfo reasonInfo) {

                    }
                });
    }

    @Test
    public void MRL_16211_UT_001_runOk() {
        RequestObject mRequestObject = spy(
                new RequestObject(1, AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, clientId));
        doReturn(mRequestObject).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());
        when(mAmmService.unregisterAudioCallback(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                mAudioModeServiceInformationCallback)).thenReturn(true);
        InterruptStopRequest mInterruptStopRequest =
                new InterruptStopRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceInformationCallback,
                        clientId, mDLog, mAmmService, mAudioStateMachine);

        mInterruptStopRequest.run();
        verify(mAmmService).runRequest(anyInt(), anyInt(), any(), anyString());
    }

    @Test
    public void MRL_16211_UT_002_runUnregisterFalse() {
        RequestObject mRequestObject = spy(
                new RequestObject(1, AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, clientId));
        doReturn(mRequestObject).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());
        when(mAmmService.unregisterAudioCallback(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                mAudioModeServiceInformationCallback)).thenReturn(false);
        InterruptStopRequest mInterruptStopRequest =
                new InterruptStopRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceInformationCallback,
                        clientId, mDLog, mAmmService, mAudioStateMachine);

        mInterruptStopRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_2078,
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL);
        verify(mAmmService, never()).runRequest(anyInt(), anyInt(), any(), anyString());
    }

    @Test
    public void MRL_16211_UT_003_runRequestObjectNull() {
        doReturn(null).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());

        InterruptStopRequest mInterruptStopRequest =
                new InterruptStopRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceInformationCallback,
                        clientId, mDLog, mAmmService, mAudioStateMachine);

        mInterruptStopRequest.run();
        verify(mDLog).w(DLog.LOG_ID_AUDIOMODESERVICE_2079,
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL);
    }

    @Test
    public void MRL_33439_UT_018_ignoredInterruptStopRequest() {
        InterruptStopRequest mInterruptStopRequest =
                new InterruptStopRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceInformationCallback,
                        clientId, mDLog, mAmmService, mAudioStateMachine);
        Thread.currentThread().interrupt();
        mInterruptStopRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C3);
        assertFalse(Thread.interrupted());
    }
}
