/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.BLACK_SCREEN;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.CANCEL_SHUTDOWN_ANIMATION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.DISCLAIMER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.FULL_HMI;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SCREEN_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SHUTDOWN_ANIMATION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SPLASH;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.STARTUP_ANIMATION;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class HmiDisplayModeControllerTest {
    @Mock private IHmiMode mMockListener;

    @Mock private IHmiModeCommandSender mMockCommandSender;

    private HmiDisplayModeController mController;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mController = new HmiDisplayModeController(mMockListener, mMockCommandSender);
    }

    @Test(expected = NullPointerException.class)
    public void listenerIsNull() {
        mController = new HmiDisplayModeController(null, mMockCommandSender);
    }

    @Test(expected = NullPointerException.class)
    public void commandSenderIsNull() {
        mController = new HmiDisplayModeController(mMockListener, null);
    }

    @Test
    public void showFullHmi() {
        mController.showFullHmi(true, true, true);
        verify(mMockListener, times(1))
                .changeHmiMode(FULL_HMI + STARTUP_ANIMATION + SPLASH + DISCLAIMER);
        mController.showFullHmi(false, false, false);
        verify(mMockListener, times(1)).changeHmiMode(FULL_HMI);
        mController.showFullHmi(false, false, true);
        verify(mMockListener, times(1)).changeHmiMode(FULL_HMI + DISCLAIMER);
        mController.showFullHmi(true, true, false);
        verify(mMockListener, times(1)).changeHmiMode(FULL_HMI + STARTUP_ANIMATION + SPLASH);
    }

    @Test
    public void showAnimation() {
        mController.showAnimation(true, true);
        verify(mMockListener, times(1)).changeHmiMode(STARTUP_ANIMATION + SPLASH);
        mController.showAnimation(true, false);
        verify(mMockListener, times(1)).changeHmiMode(STARTUP_ANIMATION);
        mController.showAnimation(false, true);
        verify(mMockListener, times(1)).changeHmiMode(SPLASH);
    }

    @Test
    public void hideFullHmi() {
        mController.hideFullHmi();
        verify(mMockListener, times(1)).changeHmiMode(0);
    }

    @Test
    public void showHideBlackScreen() {
        mController.showFullHmi(false, false, false);
        verify(mMockListener, times(1)).changeHmiMode(FULL_HMI);
        mController.showBlackScreen(false);
        verify(mMockListener, times(1)).changeHmiMode(FULL_HMI + BLACK_SCREEN);
        mController.hideBlackScreen(false);
        verify(mMockListener, times(2)).changeHmiMode(FULL_HMI);
    }

    @Test
    public void showBlackScreenScreenOffState() {
        mController.showFullHmi(false, false, false);
        verify(mMockListener, times(1)).changeHmiMode(FULL_HMI);
        mController.showBlackScreen(true);
        verify(mMockListener, times(1)).changeHmiMode(FULL_HMI + BLACK_SCREEN + SCREEN_OFF);
        mController.hideBlackScreen(false);
        verify(mMockListener, times(2)).changeHmiMode(FULL_HMI);
    }

    @Test
    public void addRemoveScreenOffState() {
        mController.showBlackScreen(true);
        verify(mMockListener, times(1)).changeHmiMode(BLACK_SCREEN + SCREEN_OFF);
        mController.showBlackScreen(false);
        verify(mMockListener, times(1)).changeHmiMode(BLACK_SCREEN);
    }

    @Test
    public void showCancelShutdownAnimation() {
        mController.showFullHmi(false, false, false);
        mController.showShutdownAnimation();
        verify(mMockCommandSender, times(1)).sendShutdownAnimationCommand(true);
        verify(mMockListener, times(1)).changeHmiMode(FULL_HMI + SHUTDOWN_ANIMATION);
        mController.cancelShutdownAnimation();
        verify(mMockListener, times(1)).changeHmiMode(FULL_HMI + CANCEL_SHUTDOWN_ANIMATION);
        mController.shutdownScreenDisplayEnd();
        verify(mMockCommandSender, times(1)).sendShutdownAnimationCommand(false);
        verify(mMockListener, times(2)).changeHmiMode(FULL_HMI);
    }

    @Test
    public void shutdownScreenDisplayEnd() {
        mController.showFullHmi(false, false, false);
        mController.showShutdownAnimation();
        verify(mMockCommandSender, times(1)).sendShutdownAnimationCommand(true);
        verify(mMockListener, times(1)).changeHmiMode(FULL_HMI + SHUTDOWN_ANIMATION);
        mController.shutdownScreenDisplayEnd();
        verify(mMockCommandSender, times(1)).sendShutdownAnimationCommand(false);
    }

    @Test
    public void shutdownScreenDisplayEndShutdownAnimationNotSet() {
        mController.shutdownScreenDisplayEnd();
        verifyZeroInteractions(mMockCommandSender);
        verifyZeroInteractions(mMockListener);
    }

    @Test
    public void blackScreenIsDisplayedBlackScreenNotSet() {
        mController.blackScreenIsDisplayed();
        verifyZeroInteractions(mMockCommandSender);
        verifyZeroInteractions(mMockListener);
    }

    @Test
    public void blackScreenIsDisplayedBlackScreenSet() {
        mController.showBlackScreen(false);
        mController.blackScreenIsDisplayed();
        verify(mMockCommandSender, times(1)).sendBlackScreenCommand(true);
    }

    @Test
    public void blackScreenDateAndTimeDisplayedBlackScreenNotSet() {
        mController.blackScreenDateAndTimeDisplayed();
        verifyZeroInteractions(mMockCommandSender);
        verifyZeroInteractions(mMockListener);
    }

    @Test
    public void blackScreenDateAndTimeDisplayedBlackScreenSet() {
        mController.showBlackScreen(false);
        mController.blackScreenDateAndTimeDisplayed();
        verify(mMockCommandSender, times(1)).sendBlackScreenCommand(false);
    }

    @Test
    public void screenOffDisplayedBlackScreenNotSet() {
        mController.screenOffDisplayed();
        verifyZeroInteractions(mMockCommandSender);
        verifyZeroInteractions(mMockListener);
    }

    @Test
    public void screenOffDisplayedBlackScreenSet() {
        mController.showBlackScreen(false);
        mController.screenOffDisplayed();
        verify(mMockCommandSender, times(1)).sendBlackScreenCommand(false);
    }

    @Test
    public void readyToDisplayFullHmi() {
        mController.readyToDisplayFullHmi();
        verifyZeroInteractions(mMockListener);
    }

    @Test
    public void resetHmiMode() {
        mController.showFullHmi(true, true, false);
        verify(mMockListener, times(1)).changeHmiMode(FULL_HMI + STARTUP_ANIMATION + SPLASH);
        mController.showShutdownAnimation();
        verify(mMockListener, times(1))
                .changeHmiMode(FULL_HMI + STARTUP_ANIMATION + SPLASH + SHUTDOWN_ANIMATION);
        mController.resetHmiMode();
        verify(mMockListener, times(1)).changeHmiMode(0);
    }

    @Test
    public void hideBlackScreenAndRestoreSplash() {
        mController.showBlackScreen(false);
        verify(mMockListener, times(1)).changeHmiMode(BLACK_SCREEN);
        mController.hideBlackScreenAndRestoreSplash(false, true, false);
        verify(mMockListener, times(1)).changeHmiMode(SPLASH);
    }
}
