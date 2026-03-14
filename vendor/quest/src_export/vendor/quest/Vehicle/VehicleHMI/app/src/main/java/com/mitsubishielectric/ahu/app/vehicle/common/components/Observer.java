/**
 * @file        ShortcutLiveModelImpl.java
 * @brief       ShortcutLiveModelImpl class is used to update data when hmi is not loaded..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

/**
 * @brief  Implementation for Observer class.
 */
public abstract class Observer {
    /**
     * Abstract method to notify event to observers
     */
    public abstract void notifyEvent(int event, Object data);
}