/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

/**
 * @brief This class is a presenter class used to pass DriverDistraction details to views.
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */
public interface IDriverDistractionPresenter {
    /**
     * @return judgementState : state of Driver Distraction
     * @brief Method to get the Driver Distraction state
     */
    int getDdState();

    /**
     * @param driverDistractionView : View class reference
     * @brief The function is to add the view.
     */
    void addDdStateChangeListener(IDriverDistractionView driverDistractionView);

    /**
     * @param driverDistractionView : View class object to be removed.
     * @brief The function is to remove the view
     */
    void removeDdStateChangeListener(IDriverDistractionView driverDistractionView);

    /**
     * @brief Method is called for playing rejection tone for driver distraction.
     */
    void playRejectionTone();

    /**
     * @param ddPopupDisplayStatus : represents DD Popup display status
     * @brief This method is used to set driver distraction popup display status.
     */
    void setDdPopupDisplayStatus(boolean ddPopupDisplayStatus);

    /**
     * @return boolean : true if driver distraction popup displayed else false
     * @brief Overridden function to get driver distraction popup display status.
     */
    boolean getDdPopupDisplayStatus();
}

