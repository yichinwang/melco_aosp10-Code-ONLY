/**
 * @file        ISiriusxmRelatedHolderView.java
 * @brief       This file contains the siriusxm related view holder view interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

/**
 * @brief This interface contains the methods required to set the content of adapter View holder.
 */
public interface ISiriusxmRelatedHolderView {

    /**
     * @brief Method to set the channel logo.
     * @param imageUri : Uri of the image.
     * @param channelName : Channel name to be shown.
     * @param shortName : Channel short name to be shown.
     */
    void setChannelLogo(String imageUri, String channelName, String shortName);

    /**
     * @brief Method to dismiss the dialog.
     */
    void dismissDialog();

    /**
     * @brief To play click tone.
     */
    void playTone();

    /**
     * @brief To play error click tone.
     */
    void playErrorTone();

    /**
     * @brief : Method to update the contextual banner of the channel list.
     * @param banner : Contextual banner text.
     * @param isSubscribed : Boolean value for is subscribe.
     * @param isFreeToAir : Boolean value for is Free to air.
     * @param isUpSell : Boolean value for is Upgrade to Listen..
     */
    void updateBannerView(String banner,
                          Boolean isSubscribed, Boolean isFreeToAir, Boolean isUpSell);

    /**
     * @brief To display signal loss state.
     */
    void displaySignalLoseState();

    /**
     * @brief To dismiss the dialog fragment and tune to channel.
     */
    void tuneChannel(int position);

    /**
     * @brief Method to set the channel category.
     * @param category : Category of the corresponding channel.
     */
    void setChannelCategory(String category);

    /**
     * @brief Method to set the channel description.
     * @param description : Description of the channel.
     */
    void setChannelDescription(String description);

    /**
     * @brie  Method to set the channel number.
     * @param number :channel number.
     */
    void setChannelNumber(long number);

    /**
     * @brief Method to set the background image.
     * @param imageUri : Image uri path.
     */
    void setBackgroundImage(String imageUri);
}
