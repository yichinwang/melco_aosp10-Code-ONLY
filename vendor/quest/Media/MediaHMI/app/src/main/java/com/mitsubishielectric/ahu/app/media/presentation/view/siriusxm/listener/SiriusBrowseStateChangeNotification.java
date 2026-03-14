/**
 * @file       SiriusBrowseStateChangeNotification.java.
 * @brief      This file contains SiriusBrowseStateChangeNotification
 *             interface methods.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Richu.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener;

/**
 * @brief Interface for notifying browse fragment changes.
 */
public interface SiriusBrowseStateChangeNotification {

    /**
     * @brief Method to switch tab.
     * @param position : Tab position to switch
     */
    void switchTab(int position);
}
