/**
 * @file IAudioSettingsBaseView.java
 * @brief This Class provides Interface details of VehicleSettingsDetailsFragment Class.
 * The below interface methods will be available for other classes to update the
 * VehicleSettingsDetailsFragment Class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suhail KK
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio;

public interface IAudioSettingsBaseView {
    /**
     * @brief Interface to update the Balance fade view.
     */
    default void updateBalanceFadeView(){}

    /**
     * @brief Interface to update the Equalizer view.
     */
    default void updateEqualizerView(){}

    /**
     * @brief Interface to update the Speed Adjusted Volume view.
     */
    default void updateSpeedAdjustedVolumeView(){}

    /**
     * @brief Interface to update the Surround sound view.
     */
    default void updateSurroundSoundView(){}

    /**
     * @brief Interface to update the Loudness view.
     */
    default void updateLoudnessView(){}

    /**
     * @brief Interface to update the Aux Volume Offset view.
     */
    default void updateAuxVolumeOffsetView(){}

    /**
     * @brief Interface to update the AutoPlay view.
     */
    default void updateAutoPlayView(){}

    /**
     * @brief Interface to update the Auto on Radio view.
     */
    default void updateAutoOnRadioView(){}

    /**
     * @brief Interface to update the Radio Off With Door view.
     */
    default void updateRadioOffWithDoorView(){}

    /**
     * @brief Interface to update the Volume Adjustment view.
     */
    default void updateVolumeAdjustmentView(){}
}
