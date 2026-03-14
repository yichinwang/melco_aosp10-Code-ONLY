/**
 * @file        ITripAWidgetDetail
 * @brief       ITripAWidgetDetail interface provides data to TripAWidgetDetailFragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget;

/**
 * @brief ITripAWidgetDetail Interface to  update the TripAWidgetDetailFragment class
 */
public interface ITripAWidgetDetail {

    /**
     * @brief interface to show reset button according to the parameters values present
     */
    void updateResetButtonVisibility(boolean status);

    /**
     * @brief Interface for update Average Consumption value.
     * @param value : Trip Average Consumption.
     */

    void updateAverageConsumption(String value);

    /**
     * @brief Interface for update Average Speed value.
     * @param value : Trip Average Speed.
     */
    void updateAverageSpeed(String value);

    /**
     * @brief Interface for update Travel Time.
     * @param value : Trip Travel Time.
     */
    void updateTravelTime(String value);

    /**
     * @brief Interface for update Distance.
     * @param value : Trip  Distance.
     */
    void updateDistance(String value);

    /**
     * @brief Interface to make widget view visible.
     */
    void showWidgetView();


}
