/**
 * @file       ITripServiceManager.java
 * @brief      ITripServiceManager is the interface implementation of TripServiceManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;

/**
 * @brief ITripServiceManager is the interface implementation of TripServiceManager.
 */
public interface ITripServiceManager {

    /**
     * @brief Method to set application context.
     */
    void setContext(Context context);

    /**
     * @brief  This interface subscribes the listener of ITripServiceListener.
     * @param  listener : Instance of ITripServiceListener.
     */
    void subscribe(ITripServiceListener listener);

    /**
     * @brief  This interface subscribes the listener of ITripServiceListener.
     * @param  listener : Instance of ITripServiceListener.
     */
    void unsubscribe(ITripServiceListener listener);

    /**
     * @brief  This interface provides value for Trip A Average Fuel consumption.
     * @return float : Value for Trip A Average Fuel consumption.
     */
    float getTripAAverageFuelConsumption();

    /**
     * @brief  This interface provides value for Trip B Average Fuel consumption.
     * @return float : Value for Trip b Average Fuel consumption.
     */
    float getTripBAverageFuelConsumption();

    /**
     * @brief  This interface provides value
     * @return int : Value for Trip A Average Speed.
     */
    int getTripAAverageSpeed();

    /**
     * @brief  This interface provides value for Trip B Average Speed.
     * @return int : Value for Trip B Average Speed.
     */
    int getTripBAverageSpeed();

    /**
     * @brief  This interface provides value for Trip A Average Distance.
     * @return float : Value for Trip A Average Distance.
     */
    float getTripADistance();

    /**
     * @brief  This interface provides value for Trip B Average Distance.
     * @return float : Value for Trip B Average Distance.
     */
    float getTripBDistance();

    /**
     * @brief  This interface provides value for Range.
     * @return int : Value for Range.
     */
    int getRange();

    /**
     * @brief  This interface provides value for Current Fuel Consumption.
     * @return int : Value for Current Fuel Consumption.
     */
    float getCurrentFuelConsumption();

    /**
     * @brief  This interface provides value for Total Distance.
     * @return float : Value for Trip Total Distance.
     */
    float getTotalDistance();

    /**
     * @brief  This interface provides value for Trip A Travel Time Second.
     * @return int : Value for Trip A Travel Time Second.
     */
    int getTripATravelTimeSecond();

    /**
     * @brief  This interface provides value for Trip B Travel Time Second.
     * @return int : Value for Trip B Travel Time Second.
     */
    int getTripBTravelTimeSecond();

    /**
     * @brief  This interface provides value for Trip A Travel Time Minute.
     * @return int : Value for Trip A Travel Time Minute.
     */
    int getTripATravelTimeMinute();

    /**
     * @brief  This interface provides value for Trip B Travel Time Minute.
     * @return int : Value for Trip B Travel Time Minute.
     */
    int getTripBTravelTimeMinute();

    /**
     * @brief  This interface provides value for Trip A Travel Time Hour.
     * @return int : Value for Trip A Travel Time Hour.
     */
    int getTripATravelTimeHour();

    /**
     * @brief  This interface provides value for Trip B Travel Time Hour.
     * @return int : Value for Trip B Travel Time Hour.
     */
    int getTripBTravelTimeHour();


    /**
     * @brief  This interface provides value for Fuel range value.
     * @return int : Value for Fuel Range value.
     */
    int  getFuelRangeValue();

    /**
     * @brief  This interface provides value for Fuel Current Economy value.
     * @return float : Value for Fuel Current Economy.
     */
    float getFuelCurrentEconomy();

    /**
     * @brief  This interface provides value for Fuel Average Economy value.
     * @return float : Value for Fuel Average Economy.
     */
    float getFuelAverageEconomy();

    /**
     * @brief  This interface provides value for Fuel Total Distance value.
     * @return float : Value for Fuel Total Distance.
     */
    float getFuelTotalDistance();

    /**
     * @brief  This interface provides value for Fuel Consumption Unit.
     * @return float : Value for Fuel Consumption Unit.
     */
    int getFuelConsumptionUnit();

    /**
     * @brief  This interface provides value for Fuel Consumption Unit.
     * @return float : Value for Fuel Consumption Unit.
     */
    int getSpeedUnit();

    /**
     * @brief  This interface provides value for Distance Unit.
     * @return float : Value for Distance Unit.
     */
    int getDistanceUnit();

    /**
     * @brief  This interface provides value for Fuel Type.
     * @return float : Value for Fuel Type.
     */
    int getProxyFuelType();

    /**
     * @brief  This interface provides value for Cluster Display Type.
     * @return float : Value for Cluster Display Type.
     */
    int getProxyClusterDisplayType();

    /**
     * @brief  This interface provides value for Brand Configuration.
     * @return float : Value for Brand Configuration.
     */
    int getProxyBrandConfiguration2();

    /**
     * @brief  This interface provides value for Vehicle Line Configuration.
     * @return float : Value for Vehicle Line Configuration.
     */
    int getProxyVehicleLineConfiguration();

    /**
     * @brief  This interface is to reset Trip A/B.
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
     * @brief Interface to receive telematick ack
     * @param status : Ack status
     */
    void notifyTelematicAck(int status);

    /**
     * @brief Interface to check Trip Reset is in progress
     * @return boolean : Trip reset process status
     */
    boolean isTripResetOngoing();
}