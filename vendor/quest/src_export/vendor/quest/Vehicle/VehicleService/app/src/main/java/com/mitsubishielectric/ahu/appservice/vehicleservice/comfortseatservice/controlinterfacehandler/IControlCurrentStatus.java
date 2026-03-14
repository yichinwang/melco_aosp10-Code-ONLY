/**
 * @file       IControlCurrentStatus.java
 * @brief      IControlCurrentStatus interface class to provide the data structure to
 *             the class ControlCurrentStatus.java.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlItem;

/**
 * @breif Interface class to provide the details related to comfort control
 *        current status update.
 */
interface IControlCurrentStatus {

    /**
     * @breif Method to collect the current details of the given item.
     * @param controlId Current item which details is required.
     * @return Details related item id.
     */
    ControlItem getControlItemDetails(int controlId);
}
