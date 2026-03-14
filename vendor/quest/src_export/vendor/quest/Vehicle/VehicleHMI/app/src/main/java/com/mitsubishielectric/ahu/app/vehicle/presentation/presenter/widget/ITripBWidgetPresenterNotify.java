package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

public interface ITripBWidgetPresenterNotify {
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

}
