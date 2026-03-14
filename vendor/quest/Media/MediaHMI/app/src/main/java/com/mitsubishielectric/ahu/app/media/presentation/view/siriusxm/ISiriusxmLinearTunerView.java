/**
 * @file        ISiriusxmLinearTunerView.java
 * @brief       This file contains the SiriusxmLinearTuner view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abhijith.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;

/**
 * @brief This Interface is for
 * {@link SiriusxmLinearTunerFragment}.
 */

public interface ISiriusxmLinearTunerView extends IMediaBaseView {

    /**
     * @brief Method to notify status after tune channel initiated successfully..
     * @param status : Channel Tuning Status.
     */
    void onSuccessTuningChannel(int status);

    /**
     * @brief Method to notify status after tune channel initiated - Failed.
     * @param status : Channel Tuning Status.
     */
    void onFailedTuningChannel(int status);

    /**
     * @brief Navigate Back to Sirius xm - Now Playing.
     *        Only removing from back stack, no Transaction involved.
     */
    void navigateBackToNowPlaying();

    /**
     * @brief Method to setup Adapter and
     *        notify latest changes to Adapter.
     */
    void setAdapter();

    /**
     * @brief To scroll the list to particular position.
     * @param position : Position of the list.
     * @param channelListSize : Channel list size.
     */
    void scrollFocusToPosition(int position, int channelListSize);

    /**
     *  @brief Method to get resource string.
     *  @param resourceName : Resource name.
     */
    String getResourceString(int resourceName);

    /**
     * @brief Method to set background image when exiting linear tuner.
     */
    void setBackgroundImageOnExit();

    /**
     * @brief Method to set meta data information in linear tuner.
     * @param artistName : Focussed channel artist name.
     * @param trackName : Focussed channel track name
     */
    void setMetaDataInfo(String artistName, String trackName);
}
