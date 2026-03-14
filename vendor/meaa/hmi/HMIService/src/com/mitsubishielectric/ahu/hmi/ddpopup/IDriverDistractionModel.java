/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import java.util.HashMap;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */

public interface IDriverDistractionModel {

    /**
     * @return int : Driver distraction state
     * @brief Method to get the Judgement State of Driver Distraction
     */
    int getDdState();

    /**
     * @param ddStateChangeListener : Instance of IDriverDistractionStatusChange
     * @brief This method is used to set Driver Distraction presenter listener
     */
    void setStateChangedListener(IDriverDistractionStatusChange ddStateChangeListener);

    /**
     * @param type : Type of service connection status
     * @param map  : To store the service data
     * @brief This method is used to notify the change status of Driver Distraction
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
         * @param judgementType : judgementType Type of Driver Distraction is 3
         * @param state         : State of Driver Distraction zero/one
         * @brief Method to change the driver distraction status .
         */
        void onDdStateChanged(int judgementType, int state);
    }
}

