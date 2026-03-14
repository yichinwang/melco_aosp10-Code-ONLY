/**
 * @file      ITimerCallBack.java
 * @brief     ITimerCallBack interface method for timer.
 * @see com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.hvaccommon.MessageTimer
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.hvaccommon;

/**
 * @brief Interface for the timer MessageTimer class.
 */
public interface ITimerHandler {

    /**
     * @brief Method to provide current tick time.
     * @param millisLeft contains the current tick time of the MessageTimer.
     */
    void onTick(long millisLeft, int tag);

    /**
     * @brief Method get call on MessageTimer finish.
     * @param tag contains starting given tag.
     */
    void onFinish(int tag);
}
