/**
 * @file       INotificationHandler.java
 * @brief      INotificationHandler interface class to provide the data notifier structure to
 *             the class ControlCurrentStatus.java.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

/**
 * @breif Class to provide the notifier structure.
 */
public interface INotificationHandler {

    /**
     * @brief This interface notify the change in heated seat status.
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : Value of the status.
     */
    void notifyHeatedSeatStatus(int seatZone, int heatedSeatStatus);

    /**
     * @brief This interface notify the change in vented seat .
     * @param seatZone : seat zone.
     * @param ventedSeatStatus : value of the status.
     */
    void notifyVentedSeatStatus(int seatZone, int ventedSeatStatus);

    /**
     * @brief This interface notify the change in vented seat .
     * @param seatErrorZone : seat zone.
     * @param errorStatus : value of the status.
     */
    void notifyVentedSeatErrorStatus(int seatErrorZone, int errorStatus);

    /**
     * @brief This interface notify the change in heated seat status.
     * @param seatErrorZone : seat zone.
     * @param errorStatus : Value of the status.
     */
    void notifyHeatedSeatErrorStatus(int seatErrorZone, int errorStatus);

    /**
     * @brief This interface notify the change in heated steering status.
     * @param isWorking : status value.
     */
    void notifyHeatedSeatWorkingCondition(boolean isWorking);

    /**
     * @brief This interface notify the change in heated steering status.
     * @param isWorking : status value.
     */
    void notifyVentedSeatWorkingCondition(boolean isWorking);

    /**
     * @brief This interface notify the change in heated steering wheel.
     * @param heatedSteeringStatus : value of the status.
     */
    void notifyHeatedSteeringStatus(int heatedSteeringStatus);

    /**
     * @brief This interface notify the change in heated steering wheel.
     * @param errorStatus : Value of the status.
     */
    void notifyHeatedSteeringErrorStatus(int errorStatus);

    /**
     * @brief This interface notify the change in heated steering status.
     * @param isWorking : status value.
     */
    void notifyHeatedSteeringWorkingCondition(boolean isWorking);

    /**
     * @brief This interface provides sets the value for EC Mirror status.
     * @param status : Value for EC Mirror status
     */
    void notifyEcMirrorStatus(int status);

    /**
     * @brief This interface provides sets the value for EC Mirror status.
     * @param status : Value for EC Mirror status
     */
    void notifyEcMirrorWorkingStatus(boolean status);

    /**
     * @brief This interface provides the value for Bed Lowering Mode status.
     * @param status : Value for Bed Lowering Mode status
     */
    void notifyBedLoweringModeStatus(int status);
}
