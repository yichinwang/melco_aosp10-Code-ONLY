/**
 * @file       IPopupControlListener.java
 * @brief      IPopupControlListener notifies the service notification from
 *             PopupControlManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup;

/**
 * @brief IPopupControlListener notifies the service notification from PopupControlManager.
 */
public interface IPopupControlListener {

    /**
     * @brief Interface to notify on popup state change.
     * @param displayStatus : Display status
     * @param extInfo : Exit Information
     * @param receiptNumber : Receipt Number.
     */
    void onPopupStateChanged(int displayStatus, int extInfo, int receiptNumber);

}
