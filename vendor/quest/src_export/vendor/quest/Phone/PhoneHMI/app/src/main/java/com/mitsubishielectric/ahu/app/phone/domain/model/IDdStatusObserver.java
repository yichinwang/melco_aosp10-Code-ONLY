/**
 * @file        IDdStatusObserver.java
 * @brief       Observer Interface class for handling driver distraction state change status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief   This Interface class is used for notifying driver distraction state change status to
 *          DriverDistractionModel class.
 */
public interface IDdStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : State of Driver Distraction zero/one
     */
    void onDdStateChanged(int judgementType, int state);
}

