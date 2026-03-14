/**
 * @file       IComfortWidgetDetailsModel.java
 * @brief      IComfortWidgetDetailsModel class to provide the structure for the model class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateModelInterface;

/**
 * @brief Class to provide the structure for the model class.
 */
public interface IComfortWidgetDetailsModel extends IClimateModelInterface<IComfortWidgetDetailsModelNotifier> {
    /**
     * @brief Method to get the driver zone.
     * @return int value for thr driver zone, Left or Right.
     */
    int getDriverSeatZone();

    /**
     * @breif Method to get the current status all driver properties.
     */
    void getAllCurrentStatus();

    /**
     * @breif Method for heated seat update for the driver seat.
     * @param mode Heat level.
     * @param pressStatus Button press status.
     */
    void setNewDriverHeatedSeatStatus(int mode, int pressStatus);

    /**
     * @breif Method for vented seat update for the Passenger seat.
     * @param mode Vent level.
     * @param pressStatus Button press status.
     */
    void setNewPassengerVentedSeatStatus(int mode, int pressStatus);

    /**
     * @breif Method for heated seat update for the Passenger seat.
     * @param mode Heat level.
     * @param pressStatus Button press status.
     */
    void setNewPassengerHeatedSeatStatus(int mode, int pressStatus);

    /**
     * @breif Method for vented seat update for the driver seat.
     * @param mode Vent level.
     * @param pressStatus Button press status.
     */
    void setNewDriverVentedSeatStatus(int mode, int pressStatus);

    /**
     * @breif Method for heated steering update for the driver seat.
     * @param mode Heat level for steering.
     * @param pressStatus Button press status.
     */
    void setNewHeatedStaringStatus(int mode, int pressStatus);

    /**
     * @breif Method to request current heated seat status.
     */
    void requestCurrentDriverHeatedSeatStatus();

    /**
     * @breif Method to request current heated seat status.
     */
    void requestCurrentDriverVentedSeatStatus();

    /**
     * @breif Method to request current heated seat status.
     */
    void requestCurrentPassengerHeatedSeatStatus();

    /**
     * @breif Method to request current heated seat status.
     */
    void requestCurrentPassengerVentedSeatStatus();

    /**
     * @breif Method to request current heated seat status.
     */
    void requestCurrentHeatedSteeringSeatStatus();

    /**
     * @breif Method to get availability of Heated tab.
     */
    boolean isHeatedTabAvailable();

    /**
     * @breif Method to get availability of Vented tab.
     */
    boolean isVentedTabAvailable();
}
