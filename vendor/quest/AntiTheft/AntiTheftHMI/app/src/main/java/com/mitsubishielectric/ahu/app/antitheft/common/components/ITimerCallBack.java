/**
 * @file      ITimerCallBack.java
 * @brief     ITimerCallBack interface method for timer.
 * @see MessageProcessor
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.antitheft.common.components;

/**
 * @brief Interface for the timer MessageTimer class.
 */
public interface ITimerCallBack {

    /**
     * @brief Method to provide current tick time.
     * @param millisLeft contains the current tick time of the MessageTimer.
     */
    void onTick(long millisLeft);

    /**
     * @brief Method get call on MessageTimer finish.
     */
    void onFinish();
}
