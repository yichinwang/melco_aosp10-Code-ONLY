/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor;

/** Interface for communication with SystemUI */
public interface ISystemUiWindowsControlInterface {
    /**
     * request SystemUI to show BlackScreen
     *
     * @param screenOff - true if current infotainment state is ScreenOff, false otherwise
     */
    void showBlackScreen(boolean screenOff);

    /**
     * request SystemUI to show Full HMI
     *
     * @param startupAnimation - true if startup animation should be shown, false otherwise
     * @param splash - true if splash should be shown, false otherwise
     * @param disclaimer - true if disclaimer should be shown, false otherwise
     */
    void showFullHmi(boolean startupAnimation, boolean splash, boolean disclaimer);

    /**
     * request SystemUI to show StartupAnimation and/or Splash
     *
     * @param startupAnimation - true if startup animation should be shown, false otherwise
     * @param splash - true if splash should be shown, false otherwise
     */
    void showAnimation(boolean startupAnimation, boolean splash);

    /**
     * request SystemUI to show Splash which has been previously interrupted
     *
     * @param screenOff - true if current infotainment state is ScreenOff, false otherwise
     * @param splash - true if splash should be shown, false otherwise
     * @param disclaimer - true if disclaimer should be shown, false otherwise
     */
    void hideBlackScreenAndRestoreSplash(boolean screenOff, boolean splash, boolean disclaimer);

    /** request SystemUI to hide Full HMI */
    void hideFullHmi();

    /** reset Hmi mode flags */
    void resetHmiMode();

    /** request SystemUI to show shutdown animation */
    void showShutdownAnimation();

    /**
     * request SystemUI to hide BlackScreen
     *
     * @param screenOff - true if current infotainment state is ScreenOff, false otherwise
     */
    void hideBlackScreen(boolean screenOff);

    /** request SystemUI to cancel shutdown animation */
    void cancelShutdownAnimation();
}
