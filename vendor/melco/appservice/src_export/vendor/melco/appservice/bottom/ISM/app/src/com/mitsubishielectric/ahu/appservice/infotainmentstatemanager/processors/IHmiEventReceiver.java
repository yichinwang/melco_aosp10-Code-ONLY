/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

/** Interface for processing events received from SystemUI */
public interface IHmiEventReceiver {
    /** method to be called when SystemUI notifies 'ready to display Full HMI' */
    void readyToDisplayFullHmi();

    /** Start processing 'shutdown screen display end' event */
    void shutdownScreenDisplayEnd();

    /** Start processing 'splash screen display end' event */
    void splashScreenDisplayEnd();

    /** Start processing 'startup animation display end' event */
    void startupAnimationDisplayEnd();

    /** Start processing 'full HMI displayed' event */
    void fullHmiIsDisplayed();

    /** Start processing 'black screen displayed' event */
    void blackScreenIsDisplayed();

    /** Start processing 'black screen with date and time displayed' event */
    void blackScreenDateAndTimeDisplayed();

    /** Start processing 'Disclaimer displayed' event */
    void disclaimerDisplayed();

    /** Start processing 'screen off displayed' event */
    void screenOffDisplayed();
}
