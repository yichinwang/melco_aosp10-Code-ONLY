/**
 * @file        IWidgetCallShowObserver.java
 * @brief       Interface between WidgetCallShowManager and widget fragments.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Saji S A
 */

package com.mitsubishielectric.ahu.app.phone;

import java.util.Map;

/**
 * @brief Interface used for the communication from WidgetCallShowManager to widget fragments.
 */
public interface IWidgetCallShowObserver {

    /**
     * @brief The method is used to update the widget fragments about the call showing decisions.
     * @param decisions : Map contains the information about (string) widget id
     *                  and a Boolean represents the  call need to show in that widget or not.
     */
    void onUpdateCallShowDecisions(Map<String, Boolean> decisions);
}
