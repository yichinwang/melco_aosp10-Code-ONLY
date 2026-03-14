/**
 * @file        IClimateFrontView.java
 * @brief       This Class provides Interface details of Climate Front Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Ramzi
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view;

import android.graphics.drawable.Drawable;

/**
 * @brief This Class provides Interface details of Climate Front Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Climate Front Fragment Class.
 */
public interface IClimateFrontView {

    /**
     * @brief add page change listener.
     * @param listener Current listener.
     */
    void addPageStateListener(IPageLoaderListener listener);

    /**
     * @brief Method to register the observer.
     */
    void registerObserver();

    /**
     * @brief Method to un register the observer.
     */
    void unregisterObserver();

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     * @param colorId status of Sync View color id.
     * @param syncStatus status of sync
     */
    void updateSyncView(int colorId, boolean syncStatus);

    /**
     * @brief Interface to update the AC View.
     *        Interface provided by Climate Front Fragment Class to update the AC View.
     * @param colorId view color id.
     * @param statusAc status of AC
     */
    void updateAcStatus(int colorId, boolean statusAc);

    /**
     * @brief Interface to update the Auto View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     * @param colorId status of Auto  color id.
     * @param statusAutoView status Auto view
     */
    void updateAutoView(int colorId, boolean statusAutoView);

    /**
     * @brief Interface to update the Climate Status View.
     *        Interface provided by Climate Front Fragment Class to update the Climate Status View.
     * @param colorId status of Climate Status color id..
     * @param climateStatus status of climate
     */
    void updateClimateStatusView(int colorId, boolean climateStatus);

    /**
     * Method to hide the blower off view.
     */
    void hideOffFeatureView();

    /**
     * @brief Interface to update the Rear Defrost View.
     *        Interface provided by Climate Front Fragment Class to update the Rear Defrost View.
     * @param colorId status of Rear Defrost View color id.
     * @param rearDefrostIcon Icons of Rear Defrost View.
     * @param rearDefrostStatus status of rear defrost
     */
    void updateRearDefrostView(int colorId, Drawable rearDefrostIcon, boolean rearDefrostStatus);

    /**
     * @brief Interface to update the Max AC View.
     *        Interface provided by Climate Front Fragment Class to update the Max AC View.
     * @param colorId status of Max AC View color id.
     * @param maxAcStatus status of max AC
     */
    void updateMaxAcView(int colorId, boolean maxAcStatus);

    /**
     * @brief Interface to update the Max DEFOGGER View.
     *        Interface provided by Climate Front Fragment Class to update the Max DEFOGGER View.
     * @param colorId status of Max DEFOGGER View color id.
     * @param maxDefrostStatus status of max defrost
     */
    void updateMaxDefrostView(int colorId, boolean maxDefrostStatus);

    /**
     * @brief Interface to update the Front Defrost View.
     *        Interface provided by Climate Front Fragment Class to update the Front Defrost View.
     * @param colorId status of Front Defrost View color id.
     * @param status status of front defrost
     */
    void updateFrontDefrostView(int colorId, boolean status);

    /**
     * @brief Interface to update the Recirculation View.
     *        Interface provided by Climate Front Fragment Class to update the Recirculation View.
     * @param drawableId status of Recirculation View id.
     * @param status status of recirculation
     */
    void updateRecirculationView(Drawable drawableId, boolean status);

    /**
     * @brief Interface to update the Left Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Left Side
     *        Temperature View.
     * @param temperature status of Left Side Temperature View.
     * @param isValid temperature is valid or not
     */
    void updateLeftTemperatureView(String temperature, int isValid);

    /**
     * @brief Interface to update the Left Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Left Side
     *        Temperature View.
     * @param temperature status of Left Side Temperature View.
     */
    void updateLeftTemperatureView(int temperature);

    /**
     * @brief Interface to update the Right Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Right Side
     *        Temperature View.
     * @param temperature status of Right Side Temperature View.
     * @param isValid temperature is valid or not
     */
    void updateRightTemperatureView(String temperature, int isValid);

    /**
     * @brief Interface to update the Right Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Right Side
     *        Temperature View.
     * @param temperature status of Right Side Temperature View.
     */
    void updateRightTemperatureView(int temperature);

    /**
     * @brief Interface to update the Fan Speed View.
     *        Interface provided by Climate Front Fragment Class to update the Fan Speed View.
     * @param speed status of Fan Speed View.
     */
    void updateBlowerSpeedView(int speed);

    /**
     * @brief Interface to update the Windshield/Defrost Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Windshield Air Flow
     *        View.
     * @param colorId status of Windshield Air Flow View.
     * @param drawable icon drawable to be updated
     * @param airFlowStatus status of air flow view
     */
    void updateAirFlowWindShieldView(int colorId, Drawable drawable, boolean airFlowStatus);

    /**
     * @brief Interface to update the Windshield/Defrost Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Windshield Air Flow
     *        View.
     * @param colorId status of Windshield Air Flow View.
     * @param drawable icon drawable to be updated
     * @param backgroundDrawable icon drawable for background
     */
    void updateAirFlowWindShieldView(int colorId, Drawable drawable, Drawable backgroundDrawable);

    /**
     * @brief Interface to update the Face/Panel Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Face Air Flow
     *        View.
     * @param colorId status of Face Air Flow View.
     * @param drawable icon drawable to be updated
     * @param airFlowStatus status of air flow view
     */
    void updateAirFlowPanelView(int colorId, Drawable drawable, boolean airFlowStatus);

    /**
     * @brief Interface to update the Face/Panel Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Face Air Flow
     *        View.
     * @param colorId status of Face Air Flow View.
     * @param drawable icon drawable to be updated
     * @param backgroundDrawable icon drawable for background
     */
    void updateAirFlowPanelView(int colorId, Drawable drawable, Drawable backgroundDrawable);

    /**
     * @brief Interface to update the Feet/Floor Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Feet Air Flow
     *        View.
     * @param colorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     * @param airFlowStatus status of air flow floor view
     */
    void updateAirFlowFloorView(int colorId, Drawable drawable, boolean airFlowStatus);

    /**
     * @brief Interface to update the Feet/Floor Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Feet Air Flow
     *        View.
     * @param colorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     * @param backgroundDrawable icon drawable for background
     */
    void updateAirFlowFloorView(int colorId, Drawable drawable, Drawable backgroundDrawable);

    /**
     * @brief Interface to update the Feet/Floor Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Feet Air Flow
     *        View.
     * @param colorId status of windshield/Feet Air Flow View.
     * @param drawable icon drawable to be updated
     * @param airFlowStatus status of air flow floor view
     */
    void updateAirFlowWindshieldFloorView(int colorId, Drawable drawable, boolean airFlowStatus);

    /**
     * @brief Interface to update the Feet/Floor Air Flow View.
     *        Interface provided by Climate Front Fragment Class to update the Feet Air Flow
     *        View.
     * @param colorId status of Feet/floor Air Flow View.
     * @param drawable icon drawable to be updated
     * @param airFlowStatus status of air flow panel floor
     */
    void updateAirFlowPanelFloorView(int colorId, Drawable drawable, boolean airFlowStatus);

    /**
     * @brief Interface to disable Recirculation View.
     *        Interface provided by Climate Front Fragment Class to disable the Recirculation View.
     */
    void disableRecirculationView();

    /**
     * @brief Interface to disable Recirculation View.
     *        Interface provided by Climate Front Fragment Class to disable the Rear Defrost View.
     */
    void disableRearDefrostView();

    /**
     * @brief Interface to enable Recirculation View.
     *        Interface provided by Climate Front Fragment Class to disable the Recirculation View.
     */
    void enableRecirculationView();

    /**
     * @brief Interface to enable AC View.
     *        Interface provided by Climate Front Fragment Class to enable the AC View.
     */
    void enableAcView();

    /**
     * @brief Interface to disable AC View.
     *        Interface provided by Climate Front Fragment Class to enable the AC View.
     */
    void disableAcView();

    /**
     * @brief Interface to enable MAX AC View.
     *        Interface provided by Climate Front Fragment Class to enable the MAX AC View.
     */
    void enableMaxAcView();

    /**
     * @brief Interface to disable MAX AC View.
     *        Interface provided by Climate Front Fragment Class to disable the MAX AC View.
     */
    void disableMaxAcView();

    /**
     * @brief Interface to enable Defrost View.
     *        Interface provided by Climate Front Fragment Class to enable the Defrost View.
     */
    void enableRearDefrostView();

    /**
     * @brief Interface to enable AUTO View.
     *        Interface provided by Climate Front Fragment Class to enable the AUTO View.
     */
    void enableAutoView();

    /**
     * @brief Interface to disable  AUTO View.
     *        Interface provided by Climate Front Fragment Class to disable the AUTO View.
     */
    void disableAutoView();

    /**
     * @breif Method to update the animation for init UI.
     * @param leftTemp left temperature availability
     * @param rightTemp right temperature availability
     */
    void onInitViewAnimation(boolean leftTemp, boolean rightTemp);

    /**
     * @brief Method to hide sync feature
     */
    void hideSyncFeatureView();

    /**
     * @brief Method to show sync feature
     */
    void showSyncFeatureView();

    /**
     * @brief Interface to update the AC View.
     *        Interface provided by Climate Front Fragment Class to update the AC View.
     */
    void hideAcFeatureView();

    /**
     * @brief Interface to update the AC View.
     *        Interface provided by Climate Front Fragment Class to update the AC View.
     */
    void showAcFeatureView();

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
     * @brief Interface to update the Climate Status View.
     *        Interface provided by Climate Front Fragment Class to update the Climate Status View.
     */
    void hideClimateStatusFeatureView();

    /**
     * @brief Interface to update the Climate Status View.
     *        Interface provided by Climate Front Fragment Class to update the Climate Status View.
     */
    void showClimateStatusFeatureView();

    /**
     * @brief Interface to update the Rear Defrost View.
     *        Interface provided by Climate Front Fragment Class to update the Rear Defrost View.
     */
    void hideRearDefrostView();

    /**
     * @brief Interface to update the Rear Defrost View.
     *        Interface provided by Climate Front Fragment Class to update the Rear Defrost View.
     */
    void showRearDefrostView();

    /**
     * @brief Interface to update the Max AC View.
     *        Interface provided by Climate Front Fragment Class to update the Max AC View.
     */
    void hideMaxAcFeatureView();

    /**
     * @brief Interface to update the Max AC View.
     *        Interface provided by Climate Front Fragment Class to update the Max AC View.
     */
    void showMaxAcFeatureView();

    /**
     * @brief Interface to update the Max DEFOGGER View.
     *        Interface provided by Climate Front Fragment Class to update the Max DEFOGGER View.
     */
    void hideMaxDefrostStatusView();

    /**
     * @brief Interface to update the Max DEFOGGER View.
     *        Interface provided by Climate Front Fragment Class to update the Max DEFOGGER View.
     */
    void showMaxDefrostStatusView();

    /**
     * @brief Interface to update the Front Defrost View.
     *        Interface provided by Climate Front Fragment Class to update the Front Defrost View.
     */
    void hideFrontDefrostStatusView();

    /**
     * @brief Interface to update the Front Defrost View.
     *        Interface provided by Climate Front Fragment Class to update the Front Defrost View.
     */
    void showFrontDefrostStatusView();

    /**
     * @brief Interface to update the Recirculation View.
     *        Interface provided by Climate Front Fragment Class to update the Recirculation View.
     */
    void hideRecirculationFeatureView();

    /**
     * @brief Interface to update the Recirculation View.
     *        Interface provided by Climate Front Fragment Class to update the Recirculation View.
     */
    void showRecirculationFeatureView();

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
     * @brief Interface to update the Fan Speed View.
     *        Interface provided by Climate Front Fragment Class to update the Fan Speed View.
     */
    void hideBlowerSpeedFeatureView();

    /**
     * @brief Method to update auto mode.
     */
    void updateBlowerSpeedAutoMode();

    /**
     * @breif Method to disable auto mode.
     */
    void disableBlowerSpeedAutoMode();

    /**
     * @brief Interface to update the Fan Speed View.
     *        Interface provided by Climate Front Fragment Class to update the Fan Speed View.
     */
    void showBlowerSpeedFeatureView();

    /**
     * @breif Method to show the airflow panel.
     */
    void hideAirFlowPanelView();

    /**
     * @breif Method to show the airflow panel.
     */
    void showAirFlowPanelView();

    /**
     * @brief Hide Airflow floor view on feature not available.
     */
    void hideAirFlowFloorView();

    /**
     * @breif Method to show the airflow floor.
     */
    void showAirFlowFloorView();

    /**
     * @brief Hide Airflow windshield view on feature not available.
     */
    void hideAirFlowWindshieldView();

    /**
     * @breif Method to show the airflow windshield.
     */
    void showAirFlowWindshieldView();

    /**
     * @brief Hide Airflow panel/floor view on feature not available.
     */
    void hideAirFlowPanelFloorView();

    /**
     * @breif Method to show the airflow panel/floor.
     */
    void showAirFlowPanelFloorView();

    /**
     * @brief Hide Airflow panel view on feature not available.
     */
    void hideAirFlowWindshieldFloorView();

    /**
     * @breif Method to show the airflow windshield/floor.
     */
    void showAirFlowWindshieldFloorView();

    /**
     * @breif Method to show the airflow windshield/floor.
     */
    void enableDisableClimateOnView(boolean isEnabled, int powerStatus);

    /**
     * @breif Method to check initial power status
     */
    void disableCompleteView(boolean isDisabled);

}
