/**
 * @file        IAlexaInterface.java
 * @brief       This is an interface that contains general functionality of Projection Manager.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath C G
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.alexa;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.ISourceBase;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;

/**
 * @brief IProjectionInterface is an interface for general functionality of Projection Manager
 */
public interface IAlexaInterface extends ISourceBase {

    /**
     * @brief Method to check authentication state of Alexa.
     */
    boolean isAlexaLinked();

    /**
     * @brief Method to change source to Alexa.
     */
    void changeAudioSource();

    /**
     * @brief Method to change Msp Logo on system theme change.
     * @param mThemeMode : theme mode
     */
    void changeMspLogoOnTheme(int mThemeMode);

    /**
     * @brief Method to open Alexa session.
     */
    void getStartedButtonActivated();

    /**
     * @brief Method to open Alexa session.
     */
    void alexaButtonActivated();

    /**
     * @brief Method to get msp logo path.
     */
    String getCurrentMspLogo();

    /**
     * @brief Method to get thumb down state.
     */
    boolean getThumbDownState();

    /**
     * @brief Method to get thumb up state.
     */
    boolean getThumbUpState();

    /**
     * @brief Method to get controller list.
     */
    ControllerList getControllerList();

    /**
     * @brief Method to set thumb down state.
     */
    void setThumbDownState(boolean thumbDownState);

    /**
     * @brief Method to set thumb down state.
     */
    void setThumbUpState(boolean thumbUpState);

    /**
     * @brief Method to force change audio source after Ign & Profile switch.
     */
    void forceChangeAudioSource();

}