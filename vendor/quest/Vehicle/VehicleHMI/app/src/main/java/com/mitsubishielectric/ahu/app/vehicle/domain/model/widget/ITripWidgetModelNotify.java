package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

/**
 * @brief ITripDetailModelNotify class provides notify interface definitions of
 *        TripDetailModel class.
 */
public interface ITripWidgetModelNotify {

    /**
     * @brief  Method to check status of service connected
     * @param isConnected : boolean which refer the trip service connected or not
     */
    void onTripServiceConnectedStatus(boolean isConnected);

    /**
     * @brief  Method to check status of service connected
     * @param isConnected : boolean which refer the vehicle service connected or not
     */
    void onVehicleServiceConnectedStatus(boolean isConnected);
}