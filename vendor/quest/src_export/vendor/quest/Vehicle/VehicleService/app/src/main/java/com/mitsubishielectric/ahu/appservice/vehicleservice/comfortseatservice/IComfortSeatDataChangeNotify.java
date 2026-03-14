/**
 * @file       IComfortSeatDataChangeNotify.java
 * @brief      IComfortSeatDataChangeNotify is the interface to notify change in data of Comfort seat.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

/**
 * @brief IComfortSeatDataChangeNotify is the interface to notify change in data.
 */
public interface IComfortSeatDataChangeNotify {

    /**
     * @brief This interface notify the change in heated seat status.
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : Value of the status.
     * @param isHeatandventChanged : Value of the isHeatandventChanged.
     * @param isPopupRequired : Value to show popup.
     */
    void notifyHeatedSeatStatus(int seatZone, int heatedSeatStatus,
                                boolean isHeatandventChanged, boolean isPopupRequired);

    /**
     * @brief This interface notify the change in heated seat error status.
     * @param seatZone : seat zone.
     * @param errorStatus : error status.
     */
    void notifyHeatedSeatErrorStatus(int seatZone, int errorStatus);

    /**
     * @brief This interface notify the heated seat working status.
     * @param workingStatus : working status.
     */
    void notifyHeatedSeatWorkingCondition(boolean workingStatus);

    /**
     * @brief This interface notify the change in vented seat .
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : value of the status.
     * @param isHeatandventChanged : Value of the isHeatandventChanged.
     * @param isPopupRequired : Value to show popup.
     */
    void notifyVentedSeatStatus(int seatZone, int heatedSeatStatus,
                                boolean isHeatandventChanged, boolean isPopupRequired);

    /**
     * @brief This interface notify the change in vented seat error status.
     * @param seatZone : seat zone.
     * @param errorStatus : error status.
     */
    void notifyVentedSeatErrorStatus(int seatZone, int errorStatus);

    /**
     * @brief This interface notify the change in vented seat working condition.
     * @param workingStatus : working status.
     */
    void notifyVentedSeatWorkingCondition(boolean workingStatus);

    /**
     * @brief This interface notify the change in heated steering status.
     * @param heatedSteeringStatus : status value.
     * @param isPopupRequired : Value to show popup.
     */
    void notifyHeatedSteeringStatus(int heatedSteeringStatus, boolean isPopupRequired);

    /**
     * @brief This interface notify the change heated steering error status.
     * @param errorStatus : error status.
     */
    void notifyHeatedSteeringErrorStatus(int errorStatus);

    /**
     * @brief This interface notify the change in working status of heated steering wheel.
     * @param workingCondition : working status.
     */
    void notifyHeatedSteeringWorkingCondition(boolean workingCondition);

    /**
     * @brief This interface notify the change in heated seat status.
     * @param comfortId : seat zone.
     * @param heatedSeatStatus : Value of the status.
     * @param isDriverDistractionStatus : boolean whether status is DD
     */
    void notifyShortcutHeatedSeatStatus(int comfortId, int heatedSeatStatus, boolean isDriverDistractionStatus);

    /**
     * @brief This interface notify the change in vented seat status.
     * @param comfortId : seat zone.
     * @param errorStatus : error status.
     * @param isDriverDistractionStatus : boolean whether status is DD
     */
    void notifyShortcutVentedSeatStatus(int comfortId, int errorStatus, boolean isDriverDistractionStatus);

    /**
     * @brief This interface notify the change in vented seat status.
     * @param comfortId : seat zone.
     * @param status : status.
     * @param isDriverDistractionStatus : boolean whether status is DD
     */
    void notifyShortcutSteeringWheelStatus(int comfortId, int status, boolean isDriverDistractionStatus);

    /**
     * @brief This interface notify the change in status bar vented seat .
     * @param seatZone : seat zone.
     * @param ventedSeatStatus : value of the status.
     */
    void notifyStatusBarVentedSeatStatus(int seatZone, int ventedSeatStatus);

    /**
     * @brief This interface notify the change in status bar heated seat .
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : value of the status.
     */
    void notifyStatusBarHeatedSeatStatus(int seatZone, int heatedSeatStatus);

    /**
     * @brief This interface notify the change in driver distraction .
     * @param judgementType : Judgement type.
     * @param value : value of the status.
     */
    void notifyDriverDistractionStatus(int judgementType, int value);

    /**
     * @brief This interface notify the change in vented seat status.
     * @param status : status.
     */
    void notifyScreenOff(int status);

}
