/**
 * @file      ITopActivityChangeListener.java
 * @brief     Interface used to notify topActivity changed event.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun V Menon
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;
/**
 * @brief Interface used to notify topActivity changed event
 */

public interface ITopActivityChangeListener {
    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    void notifyTopActivityChanged(String packageName);
}