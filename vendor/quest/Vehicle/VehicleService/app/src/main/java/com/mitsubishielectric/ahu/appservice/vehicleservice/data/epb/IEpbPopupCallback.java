/**
 * @file        IEpbPopupCallback.java
 * @brief       Interface for defining Epb callback methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.epb;

/**
 * @brief This class receives callbacks from epb popup service.
 */
public interface IEpbPopupCallback {

    /**
     * @brief Notify popup button selected
     */
    void onButtonSelected(int popupId, int buttonId, int receiptNo, int fallbackStatus);

}
