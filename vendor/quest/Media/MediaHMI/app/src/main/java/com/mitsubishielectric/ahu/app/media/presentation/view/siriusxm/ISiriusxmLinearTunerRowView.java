/**
 * @file        ISiriusxmLinearTunerRowView.java
 * @brief       This file contains the LinearTunerNormalHolder view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abhijith.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.net.Uri;

/**
 * @brief This Interface is for
 * {@link com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.holders.LinearTunerNormalHolder}.
 */

public interface ISiriusxmLinearTunerRowView {

    /**
     * @brief Method to update channel name view.
     * @param channelName : Channel name string.
     */
    void setChannelName(String channelName);

    /**
     * @brief Method to update channel name text  visibility.
     * @param status :View status - ie,VISIBLE or INVISIBLE.
     */
    void setChannelNameVisibility(int status);

    /**
     * @brief Method to update channel description view.
     * @param description : Channel description string.
     */
    void setDescription(String description);

    /**
     * @brief Method to update channel number view.
     * @param channelNumber : Channel number string.
     */
    void setChannelNumber(String channelNumber);

    /**
     * @brief Method for view channel logo based on availability of channels.
     * @param imageUri : Image Uri.
     * @param channelName : Channel Display name.
     * @param shortname : Channel short name.
     */
    void setChannelLogo(Uri imageUri, String channelName, String shortname);

    /**
     * @brief Method to set channel logo visibility.
     * @param status : View status - ie,VISIBLE or INVISIBLE.
     */
    void setChannelLogoVisibility(int status);

    /**
     * @brief Method for updating the signal state.
     * @param status : Visibility status - ie:Visible or not.
     * @param text : Banner text.
     * @param isEnabled : View alpha value.
     * @param color : Background color.
     */
    void updateSignalState(int status, String text, boolean isEnabled, int color);

    /**
     * @brief : Method to update the contextual banner of the channel list.
     * @param banner : Contextual banner text.
     * @param isSubscribed : Boolean value for is subscribe.
     * @param isFreeToAir : Boolean value for is Free to air.
     * @param isUpSell : Boolean value for is Upgrade to Listen..
     */
    void updateBannerView(String banner,
                          Boolean isSubscribed, Boolean isFreeToAir, Boolean isUpSell);
}
