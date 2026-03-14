/**
 * @file        PopupHandlerListener.java
 * @brief       Interface to notify about popup show completion
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Joshua Gomez
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata;

/**
 * Interface to notify about popup show completion
 */
public interface PopupHandlerListener {

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    void onPopupShowComplete(int receipt);

}
