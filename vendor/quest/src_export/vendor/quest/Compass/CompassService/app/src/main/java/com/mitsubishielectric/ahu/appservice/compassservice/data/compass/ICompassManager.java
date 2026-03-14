/**
 * @file      ICompassManager.java
 * @brief     Interface for CompassManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.compass;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.compassserviceinterface.CompassDetailsItem;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceListener;

public interface ICompassManager {

    /**
     * @brief Subscribe listener
     * @param compassServiceListener : Instance of ICompassServiceListener
     */
    void subscribe(ICompassServiceListener compassServiceListener);

    /**
     * @brief Unsubscribe listener
     * @param compassServiceListener : Instance of ICompassServiceListener
     */
    void unsubscribe(ICompassServiceListener compassServiceListener);


    /**
     * @brief get direction details
     * @return CompassDetailsItem : compass details
     */
    CompassDetailsItem getCompassDetails();

    /**
     * @brief Notify direction status change
     * @param direction : direction
     * @param degree : degree
     * @param latitude : latitude
     * @param longitude : longitude
     * @param lofcStatus : LOFC status
     */
    void notifyStatus(String direction, int degree, double latitude, double longitude, boolean lofcStatus);

    /**
     * @brief This method is used to Notify the current date
     * @param day current day
     * @param date current date
     */
    void notifyDate(String day, String date);

    /**
     * @brief Method to get the service context.
     * @param context Service context.
     */
    void setContext(Context context);

    /**
     * @brief Interface to notify VehicleCfgServiceManager Binder is received.
     */
    void onVehicleConfigServiceBinderReceived();
}
