/**
 * @file      ICloseListener.java
 * @brief     Interface class for ICloseListener.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

/**
 * @brief Interface for application close event.
 */
public interface ICloseListener {

    /**
     * @brief Function used to close the application.
     */
    void onClose();
}
