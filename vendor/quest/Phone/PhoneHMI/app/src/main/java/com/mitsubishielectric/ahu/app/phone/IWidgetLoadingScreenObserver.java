/**
 * @file        IWidgetLoadingScreenObserver.java
 * @brief       Interface between WidgetCallShowManager and widget fragments.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Saji S A
 */

package com.mitsubishielectric.ahu.app.phone;

/**
 * @brief Interface used for the communication from WidgetCallShowManager to widget fragments.
 */
public interface IWidgetLoadingScreenObserver {
    /**
     * @brief The method is used to update the widget fragments about the call showing decisions.
     */
    void onDismissLoadScreen();
}
