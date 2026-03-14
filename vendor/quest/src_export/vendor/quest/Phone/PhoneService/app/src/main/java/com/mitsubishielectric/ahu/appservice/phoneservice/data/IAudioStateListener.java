/**
 * @file        IAudioStateListener.java
 * @brief       Interface implementation for PhoneServiceManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Neenu
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;

/**
 * @brief Interface implementation for IAudioStateListener.
 */
public interface IAudioStateListener {

    /**
     * @brief Method to get audio state
     */
    void audioStateChangeListener(EAudioMode mode);

    /**
     * @brief Method to notify power standby states
     * @param systemState : system state
     */
    void systemPowerStateChanged(ESystemState systemState);

}