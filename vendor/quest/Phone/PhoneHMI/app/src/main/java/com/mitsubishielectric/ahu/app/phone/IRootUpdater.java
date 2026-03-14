/**
 * @file        IRootUpdater.java
 * @brief       Interface class used to communicate to views when a theme change occurs
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jayesh J Nair
 */

package com.mitsubishielectric.ahu.app.phone;

/**
 * Interface class used to communicate to views when a theme change occurs.
 */
public interface IRootUpdater {
    /**
     * @brief This function is triggered when a theme change occurs
     */
    void onRootViewUpdate();
}