/**
 * @file       IAudioSettingsBaseView.java
 * @brief      This Class provides Interface details of Audio Settings Related Fragments.
 *             The below interface methods will be available for other classes to update the
 *             Audio Settings related Fragments.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.ArrayList;

/**
 * @brief This Class provides Interface details of Audio Settings.
 *        The below interface methods will be available for other classes to update the
 *        Audio Settings related Fragments.
 */
public interface IAudioSettingsView extends IAudioSettingsBaseView {

    /**
     * @brief Interface updates the value in view.
     * @param id : Property Id.
     * @param value : updated value.
     */
    default void updateAudioSettingValue(int id, int value){}

    /**
     * @brief Interface updates the value in view.
     * @param lstAudioSettings : Audio settings list.
     */
    default void loadAudioSettingsView(ArrayList<SettingsListItem> lstAudioSettings){}

    /**
     * @brief Interface updates the setSurroundSound.
     * @param loadAudioSettings : boolean.
     */
    default void setSurroundSound(boolean loadAudioSettings) {}

    /**
     * @brief : Update Audio Settings View
     * @param viewId : ViewID
     */
    default void updateAudioSettingsView(int viewId) {}

    /**
     * @brief Method to handle back button.
     */
    void onBackKeyPress();

    /**
     * @brief Interface to update Bank Scroller
     */
    default void updateBankScroller(ArrayList<SettingsListItem> lstAudioSettings) {}

    /**
     * @brief Interface to enable/disable based on availability
     */
    default void enableDisableBasedOnAvailability(ArrayList<SettingsListItem> mSettingslist) {}

}
