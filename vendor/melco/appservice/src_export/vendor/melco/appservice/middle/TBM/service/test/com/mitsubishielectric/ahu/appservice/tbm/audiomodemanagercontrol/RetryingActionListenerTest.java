/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RetryingActionListenerTest {

    private static final int DEFAULT_AUDIO_SOURCE_ID = AUDIOSOURCE_ID_INF_ECALL;

    @Mock
    private AudioModeManager.ReasonInfo mReasonInfo;

    @Mock
    private AudioModeManager mAudioModeManager;

    @Mock
    private AudioModeManagerAdapter mAmmAdapter;

    private RetryingActionListener mListener;

    @Before
    public void setUp() {
        mListener = new RetryingActionListener(mAudioModeManager, mAmmAdapter);
    }

    @Test
    public void testActionStartReceived() {
        mListener.onRequestInformationAction(DEFAULT_AUDIO_SOURCE_ID,
                AudioModeManager.ACTION_START, mReasonInfo);
        Mockito.verifyZeroInteractions(mAudioModeManager);
    }

    @Test
    public void testActionDenyNotForStartInterruptRequest() {
        mListener.setStartInterruptRequest(false);
        mListener.onRequestInformationAction(DEFAULT_AUDIO_SOURCE_ID,
                AudioModeManager.ACTION_DENY, mReasonInfo);
        Mockito.verifyZeroInteractions(mAudioModeManager);
    }

    @Test
    public void testActionDenyForStartInterruptRequest() {
        mListener.setAudioSource(DEFAULT_AUDIO_SOURCE_ID);
        mListener.setStartInterruptRequest(true);
        mListener.onRequestInformationAction(DEFAULT_AUDIO_SOURCE_ID,
                AudioModeManager.ACTION_DENY, mReasonInfo);
        Mockito.verify(mAudioModeManager, Mockito.times(1))
                .startInterrupt(DEFAULT_AUDIO_SOURCE_ID, mListener);
    }
}
