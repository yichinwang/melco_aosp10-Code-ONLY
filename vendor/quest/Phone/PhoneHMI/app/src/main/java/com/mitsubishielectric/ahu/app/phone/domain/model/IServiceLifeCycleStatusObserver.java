/**
 * @file        IServiceLifeCycleStatusObserver.java
 * @brief       Observer class for handling Service life cycle status changes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Athira Sabu
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief This Interface class is used to handle Service life cycle status changes.
 */
public interface IServiceLifeCycleStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Function to notify application stop status to HMI
     * @param stopStatus : Represents the application stop status.
     */
    void onAppStopStatus(boolean stopStatus);
}
