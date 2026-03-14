/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static org.junit.Assert.assertFalse;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.media.AudioFocusInfo;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioStateMachine;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, AmmService.class,
        AudioStateMachine.class, RequestObject.class, AudioStateMachine.class})
public class AudioFocusAbandonRequestTest {

    @Mock
    AudioFocusInfo mAudioFocusInfo;
    @Mock
    DLog mDLog;
    @Mock
    AudioStateMachine mAudioStateMachine;
    @Mock
    AmmService mAmmService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void MRL_16211_UT_001_runOk() {
        RequestObject mRequestObject = mock(RequestObject.class);
        when(mAudioStateMachine.findByClientId(anyString())).thenReturn(mRequestObject);

        AudioFocusAbandonRequest mAudioFocusAbandonRequest = new AudioFocusAbandonRequest(
                mAudioFocusInfo, mDLog, mAudioStateMachine, mAmmService);

        mAudioFocusAbandonRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_2116, 0);
    }

    @Test
    public void MRL_16211_UT_002_requestObjectNull() {
        String clientId = "ClientID";
        when(mAudioFocusInfo.getClientId()).thenReturn(clientId);
        when(mAudioStateMachine.findByClientId(anyString())).thenReturn(null);

        AudioFocusAbandonRequest mAudioFocusAbandonRequest = new AudioFocusAbandonRequest(
                mAudioFocusInfo, mDLog, mAudioStateMachine, mAmmService);

        mAudioFocusAbandonRequest.run();

        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_2117, clientId);
    }

    @Test
    public void MRL_33439_UT_003_ignoredAudioFocusAbandonRequest() {
        AudioFocusAbandonRequest mAudioFocusAbandonRequest = new AudioFocusAbandonRequest(
                mAudioFocusInfo, mDLog, mAudioStateMachine, mAmmService);
        Thread.currentThread().interrupt();
        mAudioFocusAbandonRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21BC);
        assertFalse(Thread.interrupted());
    }
}
