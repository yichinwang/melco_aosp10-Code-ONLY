/**
 * @file       IDdServiceListener.java
 * @brief      IDdServiceListener notifies the values received from DDControl.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols;

/**
 * @brief IDdServiceListener notifies the values received from DDControl.
 */
public interface IDdServiceListener {

    /**
     * @brief Interface to notify the received config value.
     * @param judgementType : judgement type.
     * @param value : judgement value.
     */
    void onJudgementValueReceived(int judgementType, int value);

}
