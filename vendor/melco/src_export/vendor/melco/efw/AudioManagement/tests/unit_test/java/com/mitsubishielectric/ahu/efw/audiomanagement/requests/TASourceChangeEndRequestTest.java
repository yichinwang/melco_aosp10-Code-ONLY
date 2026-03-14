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
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceTACallback;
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
public class TASourceChangeEndRequestTest {

    private IAudioModeServiceTACallback mAudioModeServiceTACallback;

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

        mAudioModeServiceTACallback = PowerMockito.spy(
                new IAudioModeServiceTACallback.Stub() {
                    @Override
                    public void dispatchAction(int audioSourceId, String clientId, int action,
                            AudioModeManager.ReasonInfo reasonInfo) {

                    }
                });
    }

    @Test
    public void MRL_16211_UT_001_runOk() throws Exception {
        RequestObject mRequestObject = spy(
                new RequestObject(1, AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, clientId));
        doReturn(mRequestObject).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());

        when(mAmmService.unregisterAudioCallback(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                mAudioModeServiceTACallback)).thenReturn(true);

        TASourceChangeEndRequest mTASourceChangeEndRequest =
                new TASourceChangeEndRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceTACallback, clientId, mDLog,
                        mAmmService, mAudioStateMachine);

        mTASourceChangeEndRequest.run();
        verify(mAmmService).runRequest(anyInt(), anyInt(), any(), anyString());
    }

    @Test
    public void MRL_16211_UT_002_runUnregisterFalse() throws Exception {
        RequestObject mRequestObject = spy(
                new RequestObject(1, AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, clientId));
        doReturn(mRequestObject).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());
        when(mAmmService.unregisterAudioCallback(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                mAudioModeServiceTACallback)).thenReturn(false);

        TASourceChangeEndRequest mTASourceChangeEndRequest =
                new TASourceChangeEndRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceTACallback, clientId, mDLog,
                        mAmmService, mAudioStateMachine);

        mTASourceChangeEndRequest.run();
        verify(mAmmService, never()).runRequest(anyInt(), anyInt(), any(), anyString());
    }

    @Test
    public void MRL_16211_UT_003_runRequestObjectNull() throws Exception {
        doReturn(null).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());

        TASourceChangeEndRequest mTASourceChangeEndRequest =
                new TASourceChangeEndRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceTACallback, clientId, mDLog,
                        mAmmService, mAudioStateMachine);

        mTASourceChangeEndRequest.run();
        verify(mDLog).w(DLog.LOG_ID_AUDIOMODESERVICE_2071,
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL);
    }

    @Test
    public void MRL_33439_UT_024_ignoredTASourceChangeEndRequest() {
        TASourceChangeEndRequest mTASourceChangeEndRequest =
                new TASourceChangeEndRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceTACallback, clientId, mDLog,
                        mAmmService, mAudioStateMachine);
        Thread.currentThread().interrupt();
        mTASourceChangeEndRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C7);
        assertFalse(Thread.interrupted());
    }
}
