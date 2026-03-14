/**
 * @file        CallBackgroundActiveListener.java
 * @brief       Interface to be implemented by MainActivity to display background image
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Neenu Shaji
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

public interface IncomingCallGrayOut {

    /**
     * @brief Function to be invoked to grayout screen in incoming call
     */
    void displayBackgroundGrayOut();

    /**
     * @brief Function to be invoked to remove grayout screen in incoming call
     */
    void removeBackgroundGrayOut();

}
