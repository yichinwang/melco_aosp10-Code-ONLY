/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

/**
 * @brief This Interface class is used for notifying driver distraction state change status to
 * DriverDistractionModel class.
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */
public interface IDdStatusObserver {

    /**
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state         : State of Driver Distraction zero/one
     * @brief Method to change the driver distraction status .
     */
    void onDdStateChanged(int judgementType, int state);
}