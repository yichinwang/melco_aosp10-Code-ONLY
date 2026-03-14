/**
 * @file       IVehicleTirePressureModel.java
 * @brief      IVehicleTirePressureModel to provide interfaces for VehicleTirePressureAlertModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;

import java.util.List;


/**
 * @brief IVehicleTirePressureModel class provides notify interface definitions of
 *        VehicleTirePressureAlertModel class.
 */
public interface IVehicleTirePressureModel {

    /**
     * Method to initialize the Vehicle service
     * @param context : Reference to the Context.
     */
    void initializeService(Context context);

    /**
     * @brief Interface to get the Placard Tire Pressure.
     * @return PlacardTirePressure : Front and Rear Placard Pressures.
     */
    List<PlacardTirePressure> getSavedPlacardTirePressure();

    /**
     * @brief Interface to update Tire Pressure values.
     */
    boolean setTirePressureValues();

    /**
     * @brief Interface to update both Front axle Tire Pressure values.
     */
    void updateTirePressureValues();

    /**
     * @brief Interface to update both Front axle Tire Pressure values.
     */
    void updateTirePressureImage();

    /**
     * @brief Interface to load both tire pressure value ranges.
     */
    void loadTirePressureValues();

    /**
     * @brief Interface to load rear tire image.
     */
    void loadRearTireImageForWl();

    /**
     * @breif Interface to be invoked when Vsm Service is Connected.
     */
    void onControlServiceConnected();

    /**
     * @brief Interface to increment rear axle Pressure value.
     * @return  Updated pressure value
     */
    String incrementRearPressure();

    /**
     * @brief Interface to decrement rear axle Pressure value.
     * @return  Updated pressure value
     */
    String decrementRearPressure();

    /**
     * @brief Interface to increment front axle Pressure value.
     * @return  Updated pressure value
     */
    String incrementFrontPressure();

    /**
     * @brief Interface to decrement front axle Pressure value.
     * @return  Updated pressure value
     */
    String decrementFrontPressure();

    /**
     * @brief Interface to decrement front axle Pressure value.
     * @return  Current pressure value
     */
    int getFrontAxlePressureValue();

    /**
     * @brief Interface to decrement front axle Pressure value.
     * @return  Current pressure value
     */
    int getRearAxlePressureValue();

    /**
     * @brief Interface to DRW Status.
     * @return  Current Drw value
     */
    int getDrwStatus();

    /**
     * @brief Interface to decrement front axle Pressure value.
     * @return  Current pressure value
     */
    String getFrontAxlePressureValueInUnit();

    /**
     * @brief Interface to decrement front axle Pressure value.
     * @return  Current pressure value
     */
    String getRearAxlePressureValueInUnit();


    /**
     * @brief Interface to get Placard Tire Pressure
     * @return  Current pressure value
     */
    PlacardTirePressure getPlacardTirePressure();

    /**
     * @breif Method to  get the screen size.
     * @return Scree n size.
     */
    int getScreenSize();

    /**
     * @brief : This method is used to trigger dd popup.
     * @param kind : Dd popup kind.
     * @param value : Dd popup value.
     */
    void showDdPopupForStfa(int kind, int value);

    /**
     * @brief : This method is used to close dd popup.
     * @param kind : Dd popup kind.
     * @param value : Dd popup value.
     */
    void dismissDdPopupForStfa(int kind, int value);

    /**
     * @brief Method to get status of kind
     * @param propertyId : Control option id.
     */
    int getStatus(int propertyId);
}
