/**
 * @file       ComfortWidgetDetailsPresenter.java
 * @brief      ComfortWidgetDetailsPresenter class manage the communication between the view and model class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

/**
 * @brief Class to provide the api for the model class .
 */
public interface IComfortWidgetDetailsModelNotifier {

    /**
     * @brief Method to set the new level of heated seat.
     * @param status new heated level.
     */
    void onUpdateDriverHeatedSeat(int status);

    /**
     * @brief Method to set the new level of vented seat.
     * @param status new vented level.
     */
    void onUpdateDriverVentedSeat(int status);

    /**
     * @brief Method to set the new level of passenger heated seat.
     * @param status new heated level.
     */
    void onUpdatePassengerHeatedSeat(int status);

    /**
     * @brief Method to set the new level of passenger vented seat.
     * @param status new vented level.
     */
    void onUpdatePassengerVentedSeat(int status);

    /**
     * @brief Method to set the new level of HeatedWheal.
     * @param status new HeatedWheal level.
     */
    void onUpdateHeatedWheal(int status);

    /**
     * @brief Method to hide the heated seat feature.
     */
    void onHeatedSeatWorkingStatus(int status);

    /**
     * @brief Method to hide the vented seat feature.
     */
    void onVentedSeatWorkingStatus(int status);

    /**
     * @brief Method to hide the Heated Wheal feature.
     */
    void onSteeringWorkingStatus(int status);

    /**
     * @brief Method will change the driver seat change.
     */
    void onDriverSeatZoneChange();

    /**
     * @brief Method to update the fail heated seat working status.
     * @param status Fail status.
     */
    void heatedDrvSeatFailStatus(int status);

    /**
     * @brief Method to update the fail heated seat working status.
     * @param status Fail status.
     */
    void heatedPsgSeatFailStatus(int status);

    /**
     * @brief Method to update the fail vented seat working status.
     * @param status Fail status.
     */
    void ventedDrvSeatFailStatus(int status);

    /**
     * @brief Method to update the fail vented seat working status.
     * @param status Fail status.
     */
    void ventedPsgSeatFailStatus(int status);

    /**
     * @brief Method to update the fail heated wheel working status.
     * @param status Fail status.
     */
    void heatedSteeringWheelFailStatus(int status);


    /**
     * @brief Method to hide the heated seat feature.
     */
    void showDriverHeatedSeat();


    /**
     * @brief Method to hide the vented seat feature.
     */
    void showDriverVentedSeat();

    /**
     * @brief Method to hide the heated wheal feature.
     */
    void showHeatedWheal();

    /**
     * @brief Method to hide the heated seat feature.
     */
    void showPassengerHeatedSeat();

    /**
     * @brief Method to hide the vented seat feature.
     */
    void showPassengerVentedSeat();
}
