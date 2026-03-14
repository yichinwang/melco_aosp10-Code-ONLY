/**
 * @file      ISiriusxmDirectTuneView.java
 * @brief     Interface between SiriusxmDirectTuneFragment and its presenter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhijith
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.net.Uri;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmDirectTuneFragment}.
 */
public interface ISiriusxmDirectTuneView extends IMediaBaseView {

    /**
     * @brief For updating meta data view components of siriusxm direct tune.
     * @param artistName : Artist name string.
     * @param trackName : Track name string.
     */
    void updateMetadataView(String artistName, String trackName);

    /**
     * @brief For updating meta data view only if same data is present in siriusxm direct tune.
     * @param artistName : Artist name string.
     * @param trackName : Track name string.
     */
    void updateNewMetadataView(String artistName, String trackName);

    /**
     * @brief Method is used to handle channel logo and update ui.
     * @param channelLogoUri : Uri for channel logo.
     */
    void handleChannelLogo(Uri channelLogoUri);

    /**
     * @brief Method for enabling channel number zero in ui.
     */
    void enableNumberZero();

    /**
     * @brief Method for disabling channel number zero in ui.
     */
    void disableNumberZero();

    /**
     * @brief Method to close the direct tune screen.
     */
    void onCloseButtonClick();

    /**
     * @brief Validate tuner buttons,left,right and tune if entry is valid.
     * @param enableNumbers : Array to store the button tag.
     */
    void enableNumbersInKeyBoard(List<Integer> enableNumbers);

    /**
     * @brief Method to update view on channel available.
     * @param currentChannelNumber : Channel number text.
     */
    void onChannelAvailable(String currentChannelNumber);

    /**
     * @brief Method to update view on channel not available.
     */
    void onChannelNotAvailable();

    /**
     * @brief Method reset all keypad to disable state.
     */
    void resetKeyboard();

    /**
     * @brief Method for updating the tile view.
     * @param channelNumber : Channel Number.
     * @param isNowplay :  Is now playing channel number or not.
     */
    void updateTileView(long channelNumber, boolean isNowplay);

    /**
     * @brief Method for enabling channel number edittext.
     * @param status : Status which is enabled or disabled.
     */
    void enableEditChannelNumber(boolean status);

    /**
     * @brief Method for setting channel number text.
     * @param text : Channel number text.
     */
    void setEditChannelNumberText(String text);

    /**
     * @brief  Method for get channel number text.
     * @return String : Channel number text.
     */
    String getCurrentEditChannelNumber();

    /**
     * @brief Method is to show channel locked full screen modal.
     */
    void showBlockExplicitPopUp();

    /**
     *  @brief Method to get resource string.
     *  @param resourceName : Resource name.
     */
    String getResourceString(int resourceName);

    /**
     * @brief Method to disable Go button in Direct Tune for Channel 0.
     */
    void disableGoButton();

    /**
     * @brief Method to enable Go button in Direct Tune for Channel 0.
     */
    void enableGoButton();

    /**
     * @brief Method for updating the signal state.
     * @param status : Visibility status - ie:Visible or not.
     * @param text : Banner text.
     */
    void updateSignalState(int status, String text);

    /**
     * @brief : Method to update the contextual banner of the channel list.
     * @param banner : Contextual banner text.
     * @param isSubscribed : Boolean value for is subscribe.
     * @param isFreeToAir : Boolean value for is Free to air.
     * @param isUpSell : Boolean value for is Upgrade to Listen.
     * @param isMature : Boolean value for is Mature.
     */
    void updateBannerView(String banner,
                          Boolean isSubscribed, Boolean isFreeToAir, Boolean isUpSell, Boolean isMature);

    /**
     * @brief Method to dismiss direct tune pop up.
     */
    void dismissDirectTunePopup();
}
