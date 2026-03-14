/**
 * @file      IDriverDistractionPresenter.java
 * @brief     Interface class to update DriverDistraction details from presenter to views.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;

/**
 * @brief This class is a presenter class used to pass DriverDistraction details to views.
 */
public interface IDriverDistractionPresenter {

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief Method to get the Driver Distraction state
     * @return judgementState : state of Driver Distraction
     */
    int getDdState();

    /**
     * @brief The function is to add the view.
     * @param driverDistractionView : View class reference
     */
    void addDdStateChangeListener(IDriverDistractionView driverDistractionView);

    /**
     * @brief The function is to remove the view
     * @param driverDistractionView : View class object to be removed.
     */
    void removeDdStateChangeListener(IDriverDistractionView driverDistractionView);

    /**
     * @brief Method is called for playing rejection tone for driver distraction.
     */
    void playRejectionTone();

    /**
     * @brief This method is used to set driver distraction popup display status.
     * @param ddPopupDisplayStatus : represents DD Popup display status
     */
    void setDdPopupDisplayStatus(boolean ddPopupDisplayStatus);

    /**
     * @brief Overridden function to get driver distraction popup display status.
     * @return boolean : true if driver distraction popup displayed else false
     */
    boolean getDdPopupDisplayStatus();
}
