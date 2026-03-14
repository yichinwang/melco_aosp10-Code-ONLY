/**
 * @file ITripWidgetDetailView
 * @brief ITripWidgetDetailView interface provides data to TripWidgetDetailFragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Chinchu
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget;

/**
 * @brief ITripWidgetDetailView Interface to  update the TripWidgetDetailFragment class
 */
public interface ITripWidgetDetailView {
    /**
     * @brief Interface for updating trip header name.
     */
    void updateTripDetailsHeader(int activeTripId);

    /**
     * @brief interface to show reset button according to the parameters values present
     */
    void updateResetButtonVisibility(boolean status);

    /**
     * @param value : Trip Average Consumption.
     * @brief Interface for update Average Consumption value.
     */

    void updateAverageConsumption(String value);

    /**
     * @param value : Trip Average Speed.
     * @brief Interface for update Average Speed value.
     */
    void updateAverageSpeed(String value);

    /**
     * @param value : Trip Travel Time.
     * @brief Interface for update Travel Time.
     */
    void updateTravelTime(String value);

    /**
     * @param value : Trip  Distance.
     * @brief Interface for update Distance.
     */
    void updateDistance(String value);

    /**
     * @brief Interface for update Reset button Text
     * @param activeTripId Trip id for active trip
     */
    void updateResetButtonText(int activeTripId);

    /**
     * @brief Method to update current display to base display.
     */
    void updateBaseDisplay();

    /**
     * @brief Method to update current consumption.
     * @param value : Current consumption value.
     */
    void updateCurrentConsumption(String value);

    /**
     * @brief Method to update range.
     * @param value : Range value.
     */
    void updateRange(String value);

    /**
     * @brief Interface to make widget view visible.
     */
    void showWidgetView();

}
