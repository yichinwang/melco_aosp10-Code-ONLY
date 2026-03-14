/**
 * @file        IAudioManagerInterface.java
 * @brief       Interface used to communicate with audio manager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abins Shaji
 */


package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

/**
 * @brief Interface used to communicate between PhoneAudioManger and PhoneServiceManager.
 */
public interface IAudioManagerInterface {
    /**
     * @brief Method to broadcast ringtone mute status.
     * @param muteStatus : True if muted.
     */
    void notifyRingtoneMuteStatusChange(boolean muteStatus);
}
