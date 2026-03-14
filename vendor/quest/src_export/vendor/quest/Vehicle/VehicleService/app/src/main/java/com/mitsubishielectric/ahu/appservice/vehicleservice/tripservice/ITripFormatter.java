/**
 * @file       ITripFormatter.java
 * @brief      ITripFormatter is the interface implementation for TripFormatter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

import android.content.Context;

/**
 * @brief ITripFormatter is the interface implementation for TripFormatter.
 */
public interface ITripFormatter {

    /**
     * @brief Method to set application context.
     */
    void setContext(Context context);

    /**
     * @brief  This interface subscribes the listener of ITripFormatDataChangeNotify.
     * @param  listener : Instance of ITripFormatDataChangeNotify.
     */
    void subscribe(ITripFormatDataChangeNotify listener);

    /**
     * @brief  This interface subscribes the listener of ITripFormatDataChangeNotify.
     * @param  listener : Instance of ITripFormatDataChangeNotify.
     */
    void unsubscribe(ITripFormatDataChangeNotify listener);

    /**
     * @brief  This interface notifies the change in kind value.
     * @param  kind : Kind constant of TripService.
     * @param  value : Change kind value.
     */
    void notifyStatus(int kind, String value);

    /**
     * @brief This interface notifies vehicle config value
     * @param kind : Proxi kind
     * @param value : Proxi value.
     */
    void notifyConfigValue(String kind, int value);

    /**
     * @brief Interface to subscribe for the notification related to VehiclePwrManager.
     */
    void subscribeVehiclePwrListener();

    /**
     * @brief Interface to subscribe for the notification related to VehicleCpuComManager.
     */
    void subscribeVehicleCpuComListener();

    /**
     * @brief Interface to subscribe for the notification related to Telematic.
     */
    void subscribeIpcInterfaceListener();

    /**
     * @brief Interface to subscribe for the notification related to VehicleCfgManager.
     */
    void subscribeVehicleCfgListener();

    /**
     * @brief Interface to subscribe for the notification related to PopupControlManager.
     */
    void subscribePopupControlListener();

    /**
     * @brief  This interface is to reset Trip A/B short click.
     */
    void resetTrip();

    /**
     * @brief  This interface is to reset Trip A.
     */
    void resetTripA();

    /**
     * @brief  This interface is to reset Trip B.
     */
    void resetTripB();

    /**
     * @brief  This interface is to get status.
     */
    int getStatus(int featureId);

    /**
     * @brief Interface to check Trip Reset is in progress
     * @return boolean : Trip reset process status
     */
    boolean isTripResetOngoing();
}