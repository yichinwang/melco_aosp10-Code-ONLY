/**
 * @file       IVehicleControlsDataChangeNotify.java
 * @brief      Interface to notify vehicle controls status change
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;

public interface IVehicleControlsDataChangeNotify {

    void setTirePressureValue(TirePressureValue values, boolean saveToDb);

    /**
     * @brief  This interface notifies the change in Ec Mirror status.
     * @param  value : EC Mirror status.
     */
    void notifyEcMirrorStatus(int value);

    /**
     * @brief  This interface notifies the change in Bed Lowering Mode status.
     * @param  value : Bed Lowering Mode status.
     */
    void notifyBedLoweringModeStatus(int value);

    /**
     * @brief  This interface notifies the change in Ec Mirror working condition.
     * @param  status : EC Mirror working condition.
     */
    void notifyEcMirrorWorkingCondition(boolean status);

    /**
     * @brief  This interface notifies the change in PlacardTirePressure values.
     * @param index Preset index
     * @param  value : PlacardTirePressure value.
     */
    void notifyPlacardTirePressure(int index, PlacardTirePressure value);

    /**
     * @brief  This interface notifies the change in working condition.
     * @param  kind : Feature kind
     * @param  status : status of working condition.
     */
    void notifyWorkingCondition(int kind, int status);

    /**
     * @brief  This interface notifies the change in tire pressure working condition.
     * @param  status : Tire Pressure working condition.
     */
    void notifyTirePressureWorkingCondition(int status);

    /**
     * @brief  This interface notifies the change in PlacardTirePressure values.
     * @param  kind : Kind value.
     * @param  value : Setting value.
     */
    void notifyStatus(int kind, int value);

    /**
     * @brief  This interface notifies the change in Headrest 3rd row working condition.
     * @param  value : Headrest 3rd row working condition.
     */
    void notifyThirdrowHeadRestStatus(int kind, int value);

    /**
     * @brief  This interface notifies the change in dd popup in shortcut.
     * @param  kind : Kind value.
     * @param  value : Setting value.
     */
    void closeDdPopup(int kind, int value);


}
