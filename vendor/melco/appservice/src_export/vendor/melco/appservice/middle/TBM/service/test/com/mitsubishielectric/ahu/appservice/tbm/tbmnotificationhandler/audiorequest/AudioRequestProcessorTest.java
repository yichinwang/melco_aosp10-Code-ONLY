/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public final class AudioRequestProcessorTest {
    @Mock
    private IAudioRequestProcessorListener mListenerMock;

    private AudioRequestProcessor mAudioRequestProcessor;

    @Before
    public void setUp() {
        mAudioRequestProcessor = new AudioRequestProcessor();
        mAudioRequestProcessor.subscribe(mListenerMock);
    }

    @Test
    public void testRequestOn() {
        mAudioRequestProcessor.onAudioRequest(true);
        verify(mListenerMock, times(1)).onAudioRequest(true);
    }

    @Test
    public void testRequestOnWithTwoSameSubscribers() {
        mAudioRequestProcessor.subscribe(mListenerMock);
        mAudioRequestProcessor.onAudioRequest(true);
        verify(mListenerMock, times(1)).onAudioRequest(true);
    }

    @Test
    public void testRequestOff() {
        mAudioRequestProcessor.onAudioRequest(false);
        verify(mListenerMock, times(1)).onAudioRequest(false);
    }

    @Test
    public void testRequestOffTwoSameSubscribers() {
        mAudioRequestProcessor.subscribe(mListenerMock);
        mAudioRequestProcessor.onAudioRequest(false);
        verify(mListenerMock, times(1)).onAudioRequest(false);
    }
}
