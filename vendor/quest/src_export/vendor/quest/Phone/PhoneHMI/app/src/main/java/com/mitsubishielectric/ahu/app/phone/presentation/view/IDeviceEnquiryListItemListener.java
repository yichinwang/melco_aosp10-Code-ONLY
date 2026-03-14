/**
 * @file        IDeviceEnquiryListItemListener.java
 * @brief       Interface class used to device inquiry item click to fragment.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief This is an interface class used to communicate Interface class
 *        used to device inquiry item click to fragment.
 */
public interface IDeviceEnquiryListItemListener {

    /**
     * @brief Method used to create bond corresponding device.
     * @param deviceId : Device id of the found device
     */
    void onFoundDeviceItemClick(String deviceId);

    /**
     * @brief onTouch listener
     * @param position : current position.
     */
    void onTouch(int position);

}
