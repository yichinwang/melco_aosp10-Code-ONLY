/**
 * @file        IAudioControlManager.java
 * @brief       Interface implementation for AudioManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.audio;

import android.os.IBinder;

/**
 * @brief Interface implementation for IAudioControlManager class.
 */
public interface IAudioControlManager {

    /**
     * @brief Method is called for playing confirmation tone.
     * @param type : Type of tone to be played.
     */
    void playConfirmationTone(int type);

    /**
     * @brief Method to set binder of AudioService.
     * @param service : Binder instance of AudioService.
     */
    void setAudioBinder(IBinder service);

}
