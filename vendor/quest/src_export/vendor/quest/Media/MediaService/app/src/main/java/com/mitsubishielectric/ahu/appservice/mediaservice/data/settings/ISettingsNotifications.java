/**
 * @file        ISettingsNotifications.java
 * @brief       Interface for passing notification to Media Settings Manager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.settings;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;

/**
 * @brief Interface for passing notification to Media Settings Manager class.
 */
public interface ISettingsNotifications {

    /**
     * @brief Notification of balance fade settings change to HMI.
     * @param balanceFadeVal : Balance and fade values.
     */
    void notifyBalanceFadeStatus(BalanceFadeValues balanceFadeVal);

    /**
     * @brief Notification of Equalizer settings change to HMI.
     * @param equalizerVal : Equalizer values.
     */
    void notifyEqualizerStatus(EqualizerValues equalizerVal);

    /**
     * @brief Notification of Speed Adjusted Volume setting change to HMI.
     * @param speedAdjustedVol : Speed adjust volume.
     */
    void notifySpeedAdjustedVolStatus(int speedAdjustedVol);

    /**
     * @brief Notification of Aux Volume Offset setting change to HMI.
     * @param auxVolOffset : Aux offset volume.
     */
    void notifyAuxVolOffsetStatus(int auxVolOffset);

    /**
     * @brief Notification of Surround Sound setting change to HMI.
     * @param surroundStatus : Surround sound status.
     */
    void notifySurroundSoundStatus(int surroundStatus);

    /**
     * @brief Notification of Auto Play setting change to HMI.
     * @param autoPlayStatus : Auto play status.
     */
    void notifyAutoPlayStatus(int autoPlayStatus);

    /**
     * @brief Notification of Radio Off With Door setting change to HMI.
     * @param radioDoorStatus : Radio off with door status value.
     */
    void notifyRadioOffWithDoorStatus(int radioDoorStatus);

    /**
     * @brief Notification of auto radio status change to HMI.
     * @param radioStatus : Radio off with door status value.
     */
    void notifyAutoOnRadioStatus(int radioStatus);

    /**
     * @brief Notification of loudness status change to HMI.
     * @param loudnessStatus : loudness setting value.
     */
    void notifyLoudnessStatus(int loudnessStatus);

    /**
     * @brief Notification of Volume Adjustment status change to HMI.
     * @param volumeGroup : volume group.
     * @param volumeLevel : volume level setting value.
     */
    void notifyVolumeAdjustment(int volumeGroup, int volumeLevel);

    /**
     * @brief Method to notify all volume level
     * @param volumeData : Contains volume information
     */
    void notifyAllVolumeData(VolumeData volumeData);

    /**
     * @brief Method to update the audio settings item updated callback.
     * @param isEnabled : boolean status to update enabled status.
     */
    void onSurroundSoundAvailabilityChange(boolean isEnabled);

    /**
     * @brief Method to notify source change.
     * @param sourceType : new source.
     */
    void notifySourceChange(int sourceType);

}
