package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.splashscreencontrol;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESplashscreenState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SplashscreenControlProcessorTest {

    @Mock ISplashscreenControlListener mockListener;

    private SplashscreenControlProcessor mSplashscreenControlProcessor;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        mSplashscreenControlProcessor = new SplashscreenControlProcessor(mockListener);
    }

    @Test(expected = NullPointerException.class)
    public void nullPointerListener() {
        mSplashscreenControlProcessor = new SplashscreenControlProcessor(null);
    }

    @Test
    public void fullHmiDisplayed() {
        mSplashscreenControlProcessor.fullHmiIsDisplayed();
        verify(mockListener, times(1))
                .onSplashscreenStateChanged(ESplashscreenState.SPLASH_SCREEN_NOT_DISPLAYED);
    }

    @Test
    public void onAppStart() {
        mSplashscreenControlProcessor.onAppStart();
        verify(mockListener, times(1))
                .onSplashscreenStateChanged(ESplashscreenState.SPLASH_SCREEN_DISPLAYED);
    }

    @Test
    public void onAppResume() {
        mSplashscreenControlProcessor.onAppResume();
        verify(mockListener, times(1))
                .onSplashscreenStateChanged(ESplashscreenState.SPLASH_SCREEN_DISPLAYED);
    }

    @Test
    public void onAppRestart() {
        mSplashscreenControlProcessor.onAppRestart();
        verify(mockListener, times(1))
                .onSplashscreenStateChanged(ESplashscreenState.SPLASH_SCREEN_DISPLAYED);
    }

    @Test
    public void onAppStop() {
        mSplashscreenControlProcessor.onAppStop();
        verifyZeroInteractions(mockListener);
    }
}
