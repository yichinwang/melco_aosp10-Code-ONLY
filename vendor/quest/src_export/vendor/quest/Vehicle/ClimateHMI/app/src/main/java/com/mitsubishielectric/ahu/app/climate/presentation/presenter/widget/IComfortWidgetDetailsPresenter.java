/**
 * @file       ComfortWidgetDetailsPresenter.java
 * @brief      ComfortWidgetDetailsPresenter class to  provide the structure for the presenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

/**
 * @brief Class to provide the structure for the presenter class.
 */
public interface IComfortWidgetDetailsPresenter {

    /**
     * @breif Method to get the driver seat zone.
     * @return Driver right handed or not.
     */
    boolean isRightHandedDriverSeatZone();

    /**
     * @brief Method to load the property image details.
     */
    void updateDriverDetails();

    /**
     * @brief Method to get all the passenger initial property.
     */
    void getAllInitialProperty();

    /**
     * @brief Method to set the new level of heated seat.
     * @param status new heated level.
     * @param pressStatus Button press status.
     */
    void setDriverHeatedSeat(int status, int pressStatus);

    /**
     * @brief Method to set the new level of vented seat.
     * @param status new vented level.
     * @param pressStatus Button press status.
     */
    void setDriverVentedSeat(int status, int pressStatus);

    /**
     * @brief Method to set the new level of passenger heated seat.
     * @param status new heated level.
     * @param pressStatus Button press status.
     */
    void setPassengerHeatedSeat(int status, int pressStatus);

    /**
     * @brief Method to set the new level of passenger vented seat.
     * @param status new vented level.
     * @param pressStatus Button press status.
     */
    void setPassengerVentedSeat(int status, int pressStatus);

    /**
     * @brief Method to set the new level of HeatedWheal.
     * @param status new HeatedWheal level.
     * @param pressStatus Button press status.
     */
    void setHeatedWheal(int status, int pressStatus);

    /**
     * @brief Method to register the observer.
     */
    void registerObserver();

    /**
     * @breif Method to unregister observer.
     */
    void unRegisterObserver();

    /**
     * @breif Method to get availability of Heated tab.
     */
    boolean isHeatedTabAvailable();

    /**
     * @breif Method to get availability of Vented tab.
     */
    boolean isVentedTabAvailable();
}
