/**
 * @file        IClimateRearFragment.java
 * @brief       IClimateRearFragment structure class for the  fragment for Climate Rear tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.rear;

import android.graphics.drawable.Drawable;

/**
 * @brief Interface class for the rear temp view.
 */
public interface IClimateRearFragment {

    /**
     * @brief Method to update view for Temperature on Left Side
     * @param temperature Temperature
     */
    void updateLeftTemperatureView(String temperature, int isValid);

    /**
     * @brief Method to update view for Temperature on Left Side
     * @param temperature Temperature
     */
    void updateLeftTemperatureView(int temperature);

    /**
     * @brief Method to update view for Temperature on Left Side.
     */
    void hideLeftTemperatureView();

    /**
     * @brief Method to update view for Temperature on Left Side.
     */
    void showLeftTemperatureView();

    /**
     * @brief Method to update view for Temperature on Right Side
     * @param temperature Temperature
     */
    void updateRightTemperatureView(String temperature, int isValid);

    /**
     * @brief Method to update view for Temperature on Right Side
     * @param temperature Temperature
     */
    void updateRightTemperatureView(int temperature);

    /**
     * @brief Method to update view for Temperature on Right Side.
     */
    void hideRightTemperatureView();

    /**
     * @brief Method to update view for Temperature on Right Side.
     */
    void showRightTemperatureView();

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
     * @brief Interface to update the Off View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     * @param colorId status of Auto  color id.
     * @param statusUpdateOff status of update OFF
     */
    void updateOffView(int colorId, boolean statusUpdateOff);

    /**
     * @brief Interface to update the Off View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    void hideOffFeatureView();

    /**
     * @brief Interface to update the Off View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    void showOffFeatureView();

    /**
     * @brief Interface to update the Auto View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     * @param colorId status of Auto  color id.
     * @param statusAutoView status of auto view
     */
    void updateAutoView(int colorId, boolean statusAutoView);

    /**
     * @brief Interface to update the Auto View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    void hideAutoFeatureView();

    /**
     * @brief Interface to update the Auto View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    void showAutoFeatureView();

    /**
     * @brief Interface to update the Fan Speed View.
     *        Interface provided by Climate Front Fragment Class to update the Fan Speed View.
     * @param speed status of Fan Speed View.
     */
    void updateBlowerSpeedView(int speed);

    /**
     * @brief Interface to update the blower progress View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    void hideBlowerSpeedFeatureView();

    /**
     * @brief Interface to update the blower progress View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    void showBlowerSpeedFeatureView();

    /**
     * @brief Interface to update the blower progress View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    void hideAirFlowModeView();

    /**
     * @brief Interface to update the blower progress View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    void showAirFlowModeView();

    /**
     * @brief Interface to update the Wind shield View.
     * @param bgColorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     */
    void updateModeWindshieldView(int bgColorId, Drawable drawable);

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
     * @brief Interface to update the Mode Panel Floor view
     * @param bgColorId status of panel/floor Air Flow View.
     * @param drawable icon drawable to be updated
     * @param status status of update mode panel
     */
    void updateModePanelFloorView(int bgColorId, Drawable drawable, boolean status);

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

}

