/**
 * @file       IAlexaMediaCallback.java
 * @brief      Interfaces for Media callbacks.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;

import android.os.Bundle;

public interface IAlexaMediaSessionCallback {
    /**
     * Method to notify media play.
     */
    void onPlay();

    /**
     * Method to notify media pause.
     */
    void onPause();

    /**
     * Method to notify media play stop.
     */
    void onStop();

    /**
     * Method to notify media skip next.
     */
    void onSkipToNext();

    /**
     * Method to notify media skip previous.
     */
    void onSkipToPrevious();

    /**
     * @brief Method to notify custom action.
     * @param action : action
     * @param extras : bundle with custom params.
     */
    void onCustomAction(String action, Bundle extras);
}
