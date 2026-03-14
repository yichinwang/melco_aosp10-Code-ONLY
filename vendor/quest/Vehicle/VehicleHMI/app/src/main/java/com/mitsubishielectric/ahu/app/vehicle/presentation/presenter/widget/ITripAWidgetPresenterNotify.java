package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;
/**
 * @file      ITripAWidgetPresenterNotify.java
 * @brief     ITripAWidgetPresenterNotify interface contains the API for fuel consumption etc.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Chinchu
 */

public interface ITripAWidgetPresenterNotify {
    /**
     * @brief Interface to update average fuel consumption of trip.
     * @param value : Value for average consumption
     */
    void onAverageFuelConsumptionChange(String value);

    /**
     * @brief Interface to update average speed of trip.
     * @param value : Value for average speed
     */
    void onAverageSpeedChange(String value);

    /**
     * @brief Interface to Update Time travel of trip.
     * @param value Value for Time travel for particular trip
     */
    void onAverageTimeTravelChange(String value);

    /**
     * @brief Interface to Update average Distance of trip.
     * @param value : Value for distance travelled for particular trip
     */
    void onAverageDistanceChange(String value);

    /**
     * @brief Interface to update current consumption value.
     * @param value : Current consumption value.
     */
    void onCurrentConsumptionValueChange(String value);

    /**
     * @brief Interface to update range value.
     * @param value : Range value.
     */
    void onRangeValueChange(String value);
}
