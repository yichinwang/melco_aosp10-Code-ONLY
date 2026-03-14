/**
 * @file        ISiriusxmDirectTunePresenter.java
 * @brief       This file contains the Direct Tune presenter interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abhijith
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

/**
 * @brief This interface is for
 *          {@link SiriusxmDirectTunePresenterImpl}
 */
public interface ISiriusxmDirectTunePresenter extends IMediaBasePresenter {

    /**
     * @brief  Method to handle forward/backward seek click.
     * @param  channelIndex : Index of channel.
     * @param  mode : Different types of mode(next, previous, current).
     */
    void onChannelSeekClick(int channelIndex, int mode);

    /**
     * @brief  Method to find nearest available channel index, in case of invalid channel number.
     * @param  channelNumber : Channel number.
     * @param  seekDirection : Seek direction (next/previous).
     * @return int : Channel index.
     */
    int nearChannelFinder(String channelNumber, int seekDirection);

    /**
     * @brief  Method to get selected channel display name.
     * @return String : Returns selected channel display name.
     */
    String getSelectedDisplayChannelName();

    /**
     * @brief Method to set current channel number.
     * @param channelNumber : Channel number.
     */
    void setCurrentChannelNumber(String channelNumber);

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @brief Method to get current channel index.
     * @return int : Current channel index.
     */
    int getCurrentChannelIndex();

    /**
     * @brief Method to set whether button is clicked first time or not.
     * @param isClicked : Clicked status.
     */
    void setIsFirstTimeClicked(boolean isClicked);

    /**
     * @brief Method to erase digit in keypad edittext field on backspace button press.
     * @param text : Edittext field text.
     */
    void onClickErase(String text);

    /**
     * @brief Method for handle go button click.
     */
    void onClickGo();

    /**
     * @brief Method to fetch data and update view for the initial time.
     */
    void onInitialise();

    /**
     * @brief Method for keypad numbers button press.
     * @param buttonText : Text in the button.
     */
    void onClickKeypad(String buttonText);

    /**
     * @brief This method will notify the signal state - ie: available or not.
     * @param availability : Boolean availability true or false.
     */
    void onNotifySignalStateChangeEvent(boolean availability);

    /**
     * @brief Method to fetch now playing channel information.
     * @return ChannelInfo : Returns now play information.
     */
    ChannelInfo getNowPlayChannelInfo();

    /**
     * @brief  Method to fetch selected channel number.
     * @return long : Returns selected channel number.
     */
    long getSelectedChannelNumber();

    /**
     * @brief  Method to fetch selected channel details.
     * @return ChannelInfo : Returns selected channel details.
     */
    ChannelInfo getSelectedChannelDetails();

    /**
     * @brief This method to stop listening metadata change in direct tune.
     */
    void stopDirectTuneLiveUpdate();

    /**
     * @brief Method to erase full digits in keypad edittext field on backspace button long press.
     * @param text : Edittext field text.
     */
    void onClickFullErase(String text);

    /**
     * @brief Method to get block explicit value.
     * @return  boolean : block explicit value.
     */
    boolean getBlockExplicit();

    /**
     * @brief This method is called to notify channel list info change event.
     */
    void onNotifyChannelListChange();

    /**
     * @brief Initialize the Handler.
     */
    void initHandler();

    /**
     * @brief Start the runnable for tracking IDLE time.
     */
    void startTrackingIdleState();

    /**
     * @brief Remove Runnable from Handler.
     */
    void stopTrackingIdleState();

    /**
     * @brief Initialize the Runnable.
     *        Involvement in tracking IDLE STATE and once time elapsed,
     *        navigate back to Now Playing Screen.
     */
    void setUpRunnable();
}
