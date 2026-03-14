/**
 * @file IVehicleTirePressureModel.java
 * @brief IVehicleTirePressureModel to provide interfaces for VehicleTirePressureAlertModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;

import java.util.List;


/**
 * @brief IVehicleTirePressurePresetsModel class provides notify interface definitions of
 *        VehicleTirePressurePresetModel class.
 */
public interface IVehicleTirePressurePresetsModel {

    /**
     * @brief Interface to get the Placard Tire Pressure.
     * @return PlacardTirePressure : Front and Rear Placard Pressures.
     */
    List<PlacardTirePressure> getSavedPlacardTirePressure();

    /**
     * @brief Interface to update Tire Pressure values.
     * @param presetIndex preset mIndex
     */
    void applyTirePressureValues(int presetIndex);

    /**
     * @brief Interface to delete Tire Pressure values.
     * @param presetIndex preset mIndex
     */
    void deleteTirePressureValues(int presetIndex);

    /**
     * @brief Interface to update both Front axle Tire Pressure values.
     */
    void updateTirePressureValues();

    /**
     * @brief Interface to update Dual Rear Wheel Status.
     */
    void updateDualRearWheelStatus();

    /**
     * @brief Interface to load both tire pressure value ranges.
     */
    void loadTirePressureValues();

    /**
     * @brief Interface to load rear tire image.
     */
    void loadRearTireImage();

    /**
     * @brief Interface to get drw status.
     * @return Current DRW Status
     */
    int getDrwStatus();

    /**
     * @brief Interface to decrement front axle Pressure value.
     * @return Current pressure value
     */
    int getFrontAxlePressureValue();

    /**
     * @brief Interface to decrement front axle Pressure value.
     * @return Current pressure value
     */
    int getRearAxlePressureValue();

    /**
     * @brief Interface to decrement front axle Pressure value.
     * @return Current pressure value
     */
    float getFrontAxlePressureValueInUnit();

    /**
     * @brief Interface to decrement front axle Pressure value.
     * @return Current pressure value
     */
    int getRearAxlePressureValueInUnit();

    /**
     * @brief Interface to decrement front axle Pressure value.
     * @return Current pressure value
     */
    PlacardTirePressure updateSelectedPreset(int presetIndex);

    /**
     * @brief Interface to check whether preset list is empty.
     * @param index preset mIndex
     * @return boolean whether list is empty
     */
    boolean isPresetListItemEmpty(int index);

    /**
     * @brief Method to get the screen size.
     * @return Screen size int value.
     */
    int getScreenSize();

    /**
     * @brief Interface to get the current tire pressure unit
     * @return current Tire Pressure Unit
     */
    int getCurrentTirePressureUnit();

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
