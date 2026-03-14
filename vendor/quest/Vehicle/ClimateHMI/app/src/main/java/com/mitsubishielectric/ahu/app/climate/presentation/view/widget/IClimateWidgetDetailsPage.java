/**
 * @file       IClimateWidgetDetailsPage.java
 * @brief      IClimateWidgetDetailsPage class manage to show the climate widget details.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.widget;

import android.graphics.drawable.Drawable;
import android.view.View;

/**
 * @brief Structure class for the ClimateWidgetDetailsPage Fragment.
 */
public interface IClimateWidgetDetailsPage {

    /**
     * @brief Method to init the the fragment page view.
     * @param view Current fragment view instance.
     */
    void init(View view);

    /**
     * @brief Method to update teh user touch event.*/
    void onViewTouchEvent(int id, int pressStatus);

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     * @param colorId status of Sync View color id.
     */
    void updateSyncView(int colorId, boolean status);

    /**
     * @brief Interface to update the Max AC View.
     *        Interface provided by Climate Front Fragment Class to update the Max AC View.
     * @param colorId status of Max AC View color id.
     */
    void updateMaxAcView(int colorId, boolean status);

    /**
     * @brief Interface to update the Auto View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     * @param colorId status of Auto  color id.
     */
    void updateAutoView(int colorId, boolean status);

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    void hideSyncFeatureView();

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    void showSyncFeatureView();

    /**
     * @brief Interface to update the MaxAc View.
     *        Interface provided by Climate Front Fragment Class to update the MaxAc View.
     */
    void hideMaxAcFeatureView();

    /**
     * @brief Interface to update the MaxAc View.
     *        Interface provided by Climate Front Fragment Class to update the MaxAc View.
     */
    void showMaxAcFeatureView();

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
     * @brief Interface to update the Windshield/Defrost Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Windshield Air Flow
     *        View.
     * @param colorId status of Windshield Air Flow View.
     * @param drawable icon drawable to be updated
     */
    void updateAirFlowWindShieldView(int colorId, Drawable drawable, boolean status);

    /**
     * @brief Interface to update the Face/Panel Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Face Air Flow
     *        View.
     * @param colorId status of Face Air Flow View.
     * @param drawable icon drawable to be updated
     */
    void updateAirFlowPanelView(int colorId, Drawable drawable, boolean status);

    /**
     * @brief Interface to update the Feet/Floor Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Feet Air Flow
     *        View.
     * @param colorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     */
    void updateAirFlowFloorView(int colorId, Drawable drawable, boolean status);

    /**
     * @brief Interface to update the Feet/Floor Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Feet Air Flow
     *        View.
     * @param colorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     */
    void updateAirFlowPanelFloorView(int colorId, Drawable drawable, boolean status);

    /**
     * @brief Interface to update the Feet/Floor Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Feet Air Flow
     *        View.
     * @param colorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     */
    void updateAirFlowWindshieldFloorView(int colorId, Drawable drawable, boolean status);

    /**
     * @brief Interface to update the Left Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Left Side
     *        Temperature View.
     */
    void hideLeftTemperatureFeatureView();

    /**
     * @brief Interface to update the Left Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Left Side
     *        Temperature View.
     */
    void showLeftTemperatureFeatureView();

    /**
     * @brief Interface to update the Right Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Right Side
     *        Temperature View.
     */
    void hideRightTemperatureFeatureView();

    /**
     * @brief Interface to update the Right Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Right Side
     *        Temperature View.
     */
    void showRightTemperatureFeatureView();

    /**
     * @brief Interface to update the Left Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Left Side
     *        Temperature View.
     * @param temperature status of Left Side Temperature View.
     */
    void updateLeftTemperatureView(int temperature);

    /**
     * @brief Interface to update the Left Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Left Side
     *        Temperature View.
     * @param temperature status of Left Side Temperature View.
     */
    void updateLeftTemperatureView(String temperature);

    /**
     * @brief Interface to update the Right Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Right Side
     *        Temperature View.
     * @param temperature status of Right Side Temperature View.
     */
    void updateRightTemperatureView(int temperature);

    /**
     * @brief Interface to update the Right Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Right Side
     *        Temperature View.
     * @param temperature status of Right Side Temperature View.
     */
    void updateRightTemperatureView(String temperature);
}
