/**
 * @file IHvacDataChangeNotify.java
 * @brief IHvacDataChangeNotify is the interface to notify change in data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;

/**
 * @brief IHvacDataChangeNotify is the interface to notify change in data.
 */
public interface IHvacDataChangeNotify {

    /**
     * @param airCondType   : Air Condition type.
     * @param airCondStatus : Value of the status.
     * @brief This interface notify the change in Air Condition.
     */
    void notifyAirCondStatus(int airCondType, int airCondStatus);

    /**
     * @param autoTempContZone   : Auto Temperature zone.
     * @param autoTempContStatus : value of the status.
     * @param showPopup : Show popup
     */
    void notifyAutoTempContStatus(int autoTempContZone, int autoTempContStatus, boolean showPopup);


    /**
     * @param defrostType   : Defrost Type.
     * @param defrostStatus : value of the status.
     * @param showPopup     Whether popup needed
     * @brief This interface notify the change in Defrost.
     */
    void notifyDefrostStatus(int defrostType, int defrostStatus, boolean showPopup);

    /**
     * @param recricId     : recric property id.
     * @param recircStatus : value of the status.
     * @brief This interface notify the change in Recirculation.
     */
    void notifyRecirculationStatus(int recricId, int recircStatus);

    /**
     * @param triMode       : tri mode id.
     * @param triModeStatus : value of the status.
     * @brief This interface notify the change in Tri-Mode.
     */
    void notifyTriModeStatus(int triMode, int triModeStatus);

    /**
     * @param syncMode   : Sync mode.
     * @param syncStatus : Sync status.
     * @brief This interface notify the change in Sync.
     */
    void notifySyncStatus(int syncMode, int syncStatus);

    /**
     * @param hvacPowerZone   : HVAC Power Zone.
     * @param hvacPowerStatus : value of the HVAC Power status.
     * @brief This interface notify the change in HVAC Power.
     */
    void notifyHvacPowerStatus(int hvacPowerZone, int hvacPowerStatus);

    /**
     * @param airFlowMode       : air flow id.
     * @param airflowModeStatus : value of the status.
     * @brief This interface notify the change in Air flow Mode.
     */
    void notifyAirflowModeStatus(int airFlowMode, int airflowModeStatus);

    /**
     * @param blowerZone     : blower zone.
     * @param blowerFanSpeed : blower speed.
     * @brief This interface notify the change in Blower Control.
     */
    void notifyBlowerFanSpeed(int blowerZone, int blowerFanSpeed);

    /**
     * @param airflowMode       : air flow mode.
     * @param airflowModeStatus : Air flow status.
     * @brief This interface notify the change in Rear mode air flow.
     */
    void notifyRearModeStatus(int airflowMode, int airflowModeStatus);

    /**
     * @param tempZone  :Temperature zone
     * @param tempValue :Temperature value.
     * @brief This interface notify the change in Temperature.
     */
    void notifyTemperature(int tempZone, TemperatureValue tempValue);

    /**
     * @param tempZone             : Temperature zone.
     * @param hvacWorkingCondition : Working condition status.
     * @brief This interface notify the change temperature working condition.
     */
    void notifyTempWorkingCondition(int tempZone, int hvacWorkingCondition);

    /**
     * @param tempUnit : Temperature unit.
     * @brief This interface notify the change Temperature unit.
     */
    void notifyTempUnit(int tempUnit);

    /**
     * @param rearLockStatus : rear lock.
     * @brief This interface notify the change in rear lock.
     */
    void notifyRearLockStatus(int rearLockStatus);

    /**
     * @param rearHvacAutoStat : rear hvac auto stat.
     * @brief This interface notify the change in rear hvac auto stat.
     */
    void notifyRearHvacAutoStat(int rearHvacAutoStat);

    /**
     * @param workingCondition : working condition.
     * @brief This interface to notify the working condition.
     */
    void notifyWorkingCondition(boolean workingCondition);

    /**
     * @param status : hvac availability status.
     * @brief This interface to notify the feature availability complete.
     */
    void notifyHvacAvailabilityComplete(int status);

    /**
     * @param ignitionOff : working value.
     * @brief This interface to notify the working value.
     */
    void notifyWorkingStatus(boolean ignitionOff);

    /**
     * @brief  This interface notify the change in Temperature.
     * @param tempButtonType : Temp button type.
     * @param tempZone :Temperature zone
     * @param tempValue :Temperature value.
     */
    void notifyStatusTemperature(int tempButtonType, int tempZone, TemperatureValue tempValue);

    /**
     * @param systemStateModeStatus : working value.
     * @brief This interface to notify the working value.
     */
    void notifySystemStateStatus(boolean systemStateModeStatus);

    /**
     * @param featureId : feature id.
     * @param status    : status value.
     * @brief Interface to notify rear blower increment button status.
     */
    void notifyRearBlowerIncrementDecrement(int featureId, int status, int modeStatus, int lockStatus);

    /**
     * @param status : status value
     * @brief Interface to notify alternate rear blower availability
     */
    void notifyAlternateRearBlowerAvailability(boolean status);

    /**
     * @brief Interface to notify alternate rear blower popup.
     */
    void notifyRearComfortPopup();
}
