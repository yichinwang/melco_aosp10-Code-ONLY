/**
 * @file        IDriverDistractionModel.java
 * @brief       Interface class used to get Driver Distraction details from presenter to
 *              model and vice versa.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import java.util.HashMap;

public interface IDriverDistractionModel {

    /**
     * @brief Method to get the Judgement State of Driver Distraction
     * @return int : Driver distraction state
     */
    int getDdState();

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief This method is used to set Driver Distraction presenter listener
     * @param ddStateChangeListener : Instance of IDriverDistractionStatusChange
     */
    void setStateChangedListener(IDriverDistractionStatusChange ddStateChangeListener);

    /**
     * @brief This method is used to notify the change status of Driver Distraction
     * @param type : Type of service connection status
     * @param map : To store the service data
     */
    void notifyStatus(int type, HashMap map);

    /**
     * @brief Method is called for playing rejection tone for driver distraction.
     */
    void playRejectionTone();

    /**
     * @brief This interface is used for handling the Driver Distraction change events.
     */
    interface IDriverDistractionStatusChange {
        /**
         * @brief Method to change the driver distraction status .
         * @param judgementType : judgementType Type of Driver Distraction is 3
         * @param state : State of Driver Distraction zero/one
         */
        void onDdStateChanged(int judgementType, int state);
    }


}
