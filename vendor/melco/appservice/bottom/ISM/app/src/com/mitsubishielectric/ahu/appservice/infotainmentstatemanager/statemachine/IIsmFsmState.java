/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

/** IIsmFsmState - is an interface of InfotainmentStateManager FSM's state */
public interface IIsmFsmState {
    /** onEnter - to be called when entering to the state */
    void onEnter();

    /** onExit - to be called when exiting from the state */
    void onExit();

    /**
     * stateName - returns name of the state
     *
     * @return - state name
     */
    String stateName();

    /** onPblMode - to be called when PblMode is received from V-CPU */
    void onPblMode();

    /** onAntitheftOrUserOn - to be called when either antitheft or user status changes to ON */
    void onAntitheftOrUserOn();

    /** onSystemStateIdle - to be called when system state changes to Idle */
    void onSystemStateIdle();

    /**
     * onReadyToDisplayFullHmi - to be called when 'readyToDisplayFullHmi' received from SystemUI
     */
    void onReadyToDisplayFullHmi();

    /**
     * onFullHmiDisplayed - to be called when 'fullHmiDisplayed' notification received from SystemUI
     */
    void onFullHmiDisplayed();

    /** onFullHmiDisplayed - to be called when 'splashScreenDisplayEnd' received from SystemUI */
    void onSplashScreenDisplayEnd();

    /** onFullHmiDisplayed - to be called when 'startupAnimationDisplayed' received from SystemUI */
    void onStartupAnimationDisplayed();

    /**
     * onBlackScreenIsDisplayed - to be called when 'blackScreenIsDisplayed' received from SystemUI
     */
    void onBlackScreenIsDisplayed();

    /**
     * onBlackScreenDateAndTimeDisplayed - to be called when 'blackScreenDateAndTimeDisplayed'
     * received from SystemUI
     */
    void onBlackScreenDateAndTimeDisplayed();

    /**
     * onShutdownScreenDisplayEnd - to be called when 'shutdownScreenDisplayEnd' received from
     * SystemUI
     */
    void onShutdownScreenDisplayEnd();

    /** onAppStart - to be called when APP_START is received from VPS */
    void onAppStart();

    /** onAppStop - to be called when APP_STOP is received from VPS */
    void onAppStop();

    /** onAppRestart - to be called when APP_RESTART is received from VPS */
    void onAppRestart();

    /** onAppResume - to be called when APP_RESUME is received from VPS */
    void onAppResume();

    /**
     * onShowBlackScreen - to be called when Black Screen is requested to be shown
     *
     * @param screenOffStatus - true if current infotainment state is ScreenOff, false otherwise
     */
    void onShowBlackScreen(boolean screenOffStatus);

    /**
     * onHideBlackScreen - to be called when Black Screen is requested to be hidden
     *
     * @param screenOffStatus - true if current infotainment state is ScreenOff, false otherwise
     */
    void onHideBlackScreen(boolean screenOffStatus);

    /**
     * onRemoveBlackScreen - to be called when Black Screen is requested to be removed
     *
     * @param screenOffStatus - true if current infotainment state is ScreenOff, false otherwise
     */
    void onRemoveBlackScreen(boolean screenOffStatus);

    /** onDriverDoorClosed - to be called when Driver Door status changed to Closed */
    void onDriverDoorClosed();

    /** onLkFinish - to be called when handOffResponsibility notification received from ISMD */
    void onLkFinish();
}
