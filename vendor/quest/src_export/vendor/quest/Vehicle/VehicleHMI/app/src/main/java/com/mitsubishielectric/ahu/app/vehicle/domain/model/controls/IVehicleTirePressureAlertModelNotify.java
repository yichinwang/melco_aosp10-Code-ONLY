/**
 * @file      IVehicleTirePressureAlertModelNotify.java
 * @brief     IVehicleTirePressureAlertModelNotify class provides notify interface definitions of
 *            VehicleTirePressureAlertModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

/**
 * @brief IVehicleTirePressureAlertModelNotify class provides notify interface definitions of
 *        VehicleTirePressureAlertModel class.
 */
public interface IVehicleTirePressureAlertModelNotify {

    /**
     * @brief Method to update front axle Tire Pressures.
     * @param frontAxlePress front axle tire pressure
     */
    void updateFrontTirePressureValues(int frontAxlePress);

    /**
     * @brief Method to update rear axle Tire Pressures.
     * @param rearAxlePress front axle tire pressure
     */
    void updateRearTirePressureValues(int rearAxlePress);

    /**
     * @brief Method to update Tire Pressure values with respect to unit.
     * @param tirePressureUnit current tire pressure unit
     */
    void updateValuesWithUnit(int tirePressureUnit);

    /**
     * @brief Method to update Vehicle graphic according to DualRearWheel status.
     * @param dualRearWheelStatus DualRearWheel status
     */
    void updateDualRearWheelStatus(int dualRearWheelStatus);

    void onBackKeyPress();

    /**
     * @brief : This method is used to notify driver distraction.
     */
    void updateDdChangeForStfa();

    /**
     * @brief : This method is used to close dd popup.
     */
    void closeDdPopupForStfa();
}
