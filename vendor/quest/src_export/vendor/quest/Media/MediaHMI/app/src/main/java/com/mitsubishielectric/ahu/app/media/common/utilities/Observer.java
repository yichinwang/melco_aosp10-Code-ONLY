/**
 * @file        Observer.java
 * @brief       This file contains implementation of abstract class Observer
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

/**
 * @brief  Implementation for Observer class.
 */
public abstract class Observer {
    /**
     * Abstract method to notify event to observers
     */
    public abstract void notifyEvent(int event, Object data);
}
