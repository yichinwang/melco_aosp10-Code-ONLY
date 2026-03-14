/**
 * @file        IEventListener.java
 * @brief       This interface is for
 *              {@link com.mitsubishielectric.ahu.appservice.mediaservice.data.mediaplayer.
 *              UsbMusicPlayer} notification
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.mediaplayer;

/**
 * @brief This interface is for {@link UsbMusicPlayer} notification.
 */
public interface IEventListener {

    /**
     * @brief This function get invoked when an error occurred at {@link UsbMusicPlayer}
     * @param errorCode : Error code
     */
    void onError(int errorCode);

    /**
     * @brief This function get triggered when {@link UsbMusicPlayer} is ready for play
     */
    void onPrepared();

    /**
     * @brief This function get triggered when {@link UsbMusicPlayer} finish playing current song
     */
    void onCompleted();

    /**
     * @brief This function get triggered when {@link UsbMusicPlayer} in interval of
     *        one second to update current progress
     * @param timeInMilliSec : Current progress in millisecond
     */
    void notifySeekChange(int timeInMilliSec);
}
