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
 * @brief IVehicleTirePressurePresetModelNotify class provides notify interface definitions of
 *        VehicleTirePressurePresetModel class.
 */
public interface IVehicleTirePressurePresetModelNotify {

    /**
     * @brief Method to update Preset list view.
     * @param index mIndex of preset Tire Pressure
     */
    void updateDeletedPresetView(int index);

    /**
     * @brief Interface to notify ExternalInputKey event to presenter.
     */
    void onExternalInputKeyObserved(int externalInputKeyValue);

    /**
     * @brief Method to update Preset list view.
     * @param tirePressureUnit current unit of tire pressure
     */
    void updateValuesWithUnit(int tirePressureUnit);

    /**
     * @brief Method to update Vehicle graphic according to DualRearWheel status.
     * @param dualRearWheelStatus DualRearWheel status
     */
    void updateDualRearWheelStatus(int dualRearWheelStatus);

    /**
     * @brief Method to handle back button.
     */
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
