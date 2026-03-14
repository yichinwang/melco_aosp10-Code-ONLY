/**
 * @file        IClimateAlternativeRearBlowerFragment.java
 * @brief       IClimateAlternativeRearBlowerFragment structure class for the  fragment for Climate Rear tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Vivek Mampilly
**/

package com.mitsubishielectric.ahu.app.climate.presentation.view.rear;

import android.graphics.drawable.Drawable;

/**
 * @brief Interface class for the rear temp view.
 */

public interface IClimateAlternativeRearBlowerFragment {

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     * @param colorId status of Sync View color id.
     * @param statusSyncView statis pf sync view
     */
    void updateSyncView(int colorId, boolean statusSyncView);

    /**
     * @brief Method to hide sync feature
     */
    void hideSyncFeatureView();

    /**
     * @brief Method to show sync feature
     */
    void showSyncFeatureView();

    /**
     * @brief Interface to update the Lock View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     * @param colorId status of Sync View color id.
     * @param statusLockView status of lock view
     */
    void updateLockView(int colorId, boolean statusLockView);

    /**
     * @brief Interface to update the Lock Image.
     * @param status rear lock status.
     */
    void updateLockImage(Drawable status);

    /**
     * @brief Method to hide lock feature
     */
    void hideLockFeatureView();

    /**
     * @brief Method to show lock feature
     */
    void showLockFeatureView();

    /**
     * @brief Interface to update the Fan Speed View.
     *        Interface provided by Climate Front Fragment Class to update the Fan Speed View.
     * @param speed status of Fan Speed View.
     */
    void updateBlowerSpeedView(int speed);

    /**
     * @brief Interface to update the Mode floor View.
     * @param bgColorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     * @param statusModeFloor status of mode floor view
     */
    void updateModeFloorView(int bgColorId, Drawable drawable, boolean statusModeFloor);

    /**
     * @brief Interface to update the Feet/Floor Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Feet Air Flow
     *        View.
     * @param colorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     * @param backgroundDrawable icon drawable for background
     */
    void updateModeFloorView(int colorId, Drawable drawable, Drawable backgroundDrawable);

    /**
     * @brief Interface to update the Mode Panel View.
     * @param bgColorId status of Face Air Flow View.
     * @param drawable icon drawable to be updated
     * @param status status of update mode panel
     */
    void updateModePanelView(int bgColorId, Drawable drawable, boolean status);

    /**
     * @brief Interface to update the Face/Panel Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Face Air Flow
     *        View.
     * @param colorId status of Face Air Flow View.
     * @param drawable icon drawable to be updated
     * @param backgroundDrawable icon drawable for background
     */
    void updateModePanelView(int colorId, Drawable drawable, Drawable backgroundDrawable);

    /**
     * @brief Interface to update the Mode Panel View.
     */
    void updateBlowerAutoMode();

    /**
     * @brief Interface to update the Mode Panel View.
     */
    void disableBlowerAutoMode();

    /**
     * @breif Method to update the animation for init UI.
     * @param leftTemp left temperature availability
     * @param rightTemp right temperature availability
     */
    void onInitViewAnimation(boolean leftTemp, boolean rightTemp, boolean rearZoneTemp);

    /**
     * @breif Method to show the airflow windshield/floor.
     */
    void enableDisableClimateOnView(boolean isEnabled);

    /**
     * @breif Method to show the rear blower on / off.
     * @param status : On/Off.
     */
    void updateRearBlowerOnOffView(int status);

    /**
     * @brief Method to update unavailable view.
     */
    void updateRearBlowerAvailability(int status);

}

