/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HDMC_BLACK_SCREEN_NOT_SET;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HDMC_SHUTDOWN_ANIMATION_NOT_SET;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HDMC_TURN_BACKLIGHT_ON;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.BLACK_SCREEN;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.CANCEL_SHUTDOWN_ANIMATION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.DISCLAIMER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.FULL_HMI;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SCREEN_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SHUTDOWN_ANIMATION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SPLASH;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.STARTUP_ANIMATION;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.HmiEventListenerStub;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class is responsible for updating HMI display mode and sending corresponding commands to
 * V-CPU upon display mode changing
 */
public final class HmiDisplayModeController extends HmiEventListenerStub
        implements ISystemUiWindowsControlInterface {
    private final IHmiMode mHmiModeListener;
    private final IHmiModeCommandSender mCommandSender;
    private long mDisplayMode;

    public HmiDisplayModeController(IHmiMode hmiModeListener, IHmiModeCommandSender commandSender) {
        mHmiModeListener =
                Objects.requireNonNull(
                        hmiModeListener,
                        "ISM. " + "HmiDisplayModeController. hmiModeListener is null");
        mCommandSender =
                Objects.requireNonNull(
                        commandSender, "ISM. " + "HmiDisplayModeController. commandSender is null");
    }

    @Override
    public synchronized void shutdownScreenDisplayEnd() {
        if (isFlagSet(CANCEL_SHUTDOWN_ANIMATION)) {
            setFlag(CANCEL_SHUTDOWN_ANIMATION, false);
        } else if (isFlagSet(SHUTDOWN_ANIMATION)) {
            setFlag(SHUTDOWN_ANIMATION, false);
        } else {
            MLog.w(ISM_FUNCTION_ID, HDMC_SHUTDOWN_ANIMATION_NOT_SET);
            return;
        }
        mCommandSender.sendShutdownAnimationCommand(false);
        processDisplayMode();
    }

    @Override
    public synchronized void blackScreenIsDisplayed() {
        if (isFlagSet(BLACK_SCREEN)) {
            mCommandSender.sendBlackScreenCommand(true);
        } else {
            MLog.w(ISM_FUNCTION_ID, HDMC_BLACK_SCREEN_NOT_SET);
        }
    }

    @Override
    public void blackScreenDateAndTimeDisplayed() {
        if (isFlagSet(BLACK_SCREEN)) {
            mCommandSender.sendBlackScreenCommand(false);
        } else {
            MLog.w(ISM_FUNCTION_ID, HDMC_BLACK_SCREEN_NOT_SET);
        }
    }

    @Override
    public synchronized void screenOffDisplayed() {
        if (isFlagSet(BLACK_SCREEN)) {
            MLog.i(ISM_FUNCTION_ID, HDMC_TURN_BACKLIGHT_ON);
            mCommandSender.sendBlackScreenCommand(false);
        }
    }

    @Override
    public synchronized void showBlackScreen(boolean screenOff) {
        setFlag(BLACK_SCREEN, true);
        setFlag(SCREEN_OFF, screenOff);
        processDisplayMode();
    }

    @Override
    public synchronized void showFullHmi(
            boolean startupAnimation, boolean splash, boolean disclaimer) {
        setFlag(FULL_HMI, true);
        setFlag(STARTUP_ANIMATION, startupAnimation);
        setFlag(SPLASH, splash);
        setFlag(DISCLAIMER, disclaimer);
        processDisplayMode();
    }

    @Override
    public void showAnimation(boolean startupAnimation, boolean splash) {
        setFlag(STARTUP_ANIMATION, startupAnimation);
        setFlag(SPLASH, splash);
        processDisplayMode();
    }

    @Override
    public void hideBlackScreenAndRestoreSplash(
            boolean screenOff, boolean splash, boolean disclaimer) {
        setFlag(SPLASH, splash);
        setFlag(DISCLAIMER, disclaimer);
        setFlag(BLACK_SCREEN, false);
        setFlag(SCREEN_OFF, screenOff);
        processDisplayMode();
    }

    @Override
    public void hideFullHmi() {
        setFlag(FULL_HMI, false);
        setFlag(STARTUP_ANIMATION, false);
        setFlag(SPLASH, false);
        setFlag(DISCLAIMER, false);
        processDisplayMode();
    }

    @Override
    public void resetHmiMode() {
        setFlag(SHUTDOWN_ANIMATION, false);
        setFlag(STARTUP_ANIMATION, false);
        setFlag(SPLASH, false);
        setFlag(DISCLAIMER, false);
        setFlag(FULL_HMI, false);
        processDisplayMode();
    }

    @Override
    public synchronized void showShutdownAnimation() {
        mCommandSender.sendShutdownAnimationCommand(true);
        setFlag(SHUTDOWN_ANIMATION, true);
        processDisplayMode();
    }

    @Override
    public synchronized void hideBlackScreen(boolean screenOff) {
        setFlag(BLACK_SCREEN, false);
        setFlag(SCREEN_OFF, screenOff);
        processDisplayMode();
    }

    @Override
    public synchronized void cancelShutdownAnimation() {
        setFlag(CANCEL_SHUTDOWN_ANIMATION, true);
        setFlag(SHUTDOWN_ANIMATION, false);
        processDisplayMode();
    }

    private void processDisplayMode() {
        mHmiModeListener.changeHmiMode(mDisplayMode);
    }

    private void setFlag(int value, boolean status) {
        if (status) {
            mDisplayMode = mDisplayMode | value;
        } else {
            mDisplayMode = mDisplayMode & (~value);
        }
    }

    private boolean isFlagSet(int value) {
        return (mDisplayMode & value) != 0;
    }
}
