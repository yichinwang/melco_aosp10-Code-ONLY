/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheftControl;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
public class AntitheftControlProcessorTest {
    @Mock private IAntitheftControlListener mListenerMock;

    @InjectMocks private AntitheftControlProcessor mAntitheftControlProcessor;

    @Before
    public void setUp() throws Exception {}

    @Test
    public void splashScreenDisplayEndIntentIsSent() {
        Whitebox.setInternalState(mAntitheftControlProcessor, "mIsHmiIntentSent", true);

        mAntitheftControlProcessor.onFullHmiRequest();
        mAntitheftControlProcessor.splashScreenDisplayEnd();
        verify(mListenerMock, times(2)).onAntitheftStateChanged(false);
    }

    @Test
    public void splashScreenDisplayEndIntentIsNotSent() {
        Whitebox.setInternalState(mAntitheftControlProcessor, "mIsHmiIntentSent", false);

        mAntitheftControlProcessor.splashScreenDisplayEnd();
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void onFullHmiRequest() {
        mAntitheftControlProcessor.onFullHmiRequest();
        verify(mListenerMock).onAntitheftStateChanged(false);
    }

    @Test
    public void onAppStart() {
        mAntitheftControlProcessor.onAppStart();
    }

    @Test
    public void onAppRestart() {
        mAntitheftControlProcessor.onAppRestart();
        verify(mListenerMock).onAntitheftStateChanged(false);
    }

    @Test
    public void onAppStop() {
        mAntitheftControlProcessor.onAppStop();
        verify(mListenerMock).onAntitheftStateChanged(false);
    }

    @Test
    public void onAppResume() {
        mAntitheftControlProcessor.onAppResume();
    }

    @Test
    public void onAntitheftStateChangedSuccess() {
        mAntitheftControlProcessor.onFullHmiRequest();
        mAntitheftControlProcessor.onAntitheftStateChanged(true);
        verify(mListenerMock).onAntitheftStateChanged(true);
    }

    @Test
    public void onAntitheftStateChangedFailed() {
        mAntitheftControlProcessor.onAntitheftStateChanged(false);
        mAntitheftControlProcessor.onAntitheftStateChanged(true);
        verifyZeroInteractions(mListenerMock);
    }
}
