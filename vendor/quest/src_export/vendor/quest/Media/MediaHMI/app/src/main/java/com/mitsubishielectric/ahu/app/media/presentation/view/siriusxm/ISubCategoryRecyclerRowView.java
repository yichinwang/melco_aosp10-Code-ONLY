/**
 * @file        ISubCategoryRecyclerRowView.java
 * @brief       This file contains the sub category presenter interface methods for recycler adapter class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmSubCategoryPresenterImpl;

/**
 * @brief This interface is for
 *        {@link SiriusxmSubCategoryPresenterImpl}.
 */
public interface ISubCategoryRecyclerRowView {

    /**
     * @brief Method for setting the title name in channel list.
     * @param shortDesc : Short desc of the cchannel item.
     */
    void setShortDesc(String shortDesc);

    /**
     * @brief Method for setting the icon in channel list.
     * @param name : Name of the channel icon.
     * @param shortName : Name of the short name.
     */
    void setChannelName(String name, String shortName);

    /**
     * @brief Method for updating the signal status of channel.
     * @param status : Visibility status - ie:Visible or not.
     * @param text : Banner text.
     * @param alpha : View alpha value.
     * @param color : Background color.
     */
    void updateSignalStatus(int status, String text, float alpha, int color);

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
     * @brief Display the current playing logo.
     */
    void displayCurrentLogoTrue();

    /**
     * @brief Hide the current playing logo.
     */
    void displayCurrentLogoFalse();

    /**
     * @brief To display the channel logo.
     * @param channelLogoUri : Channel logo uri.
     * @param channelName : Channel Name
     */
    void displayChannelLogoTrue(String channelLogoUri, String channelName, String shortname);

    /**
     * @brief To Display already playing channel.
     */
    void showAlreadyPlayingChannel();

    /**
     * @brief To play click tone.
     */
    void playTone();

    /**
     * @brief To play error click tone.
     */
    void playErrorTone();
}
