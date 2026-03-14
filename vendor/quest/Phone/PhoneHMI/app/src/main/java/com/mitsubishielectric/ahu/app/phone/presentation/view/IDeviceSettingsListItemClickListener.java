/**
 * @file        IDeviceSettingsListItemClickListener.java
 * @brief       Interface class used to communicate Device settings list item clicks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;

/**
 * @brief This is an interface class used to communicate Device settings list item clicks to
 *        fragment.
 */
public interface IDeviceSettingsListItemClickListener {

    /**
     * @brief This method is used for loading fragments based on device settings list item clicks.
     * @param listData : Instance of ListData.
     */
    void onDeviceSettingsItemClick(ListData listData);

    /**
     * @brief This method is used for updating the device settings status.
     * @param index : Represents index of the device settings list.
     * @param status : Represents the device setting status.
     */
    void onDeviceSettingsItemStatusChange(int index, boolean status);

    /**
     * @brief This method is used for updating the enable status of profiles.
     * @param index : Represents index of the device settings list.
     * @param profileType : Represents the profile type.
     * @param status : Represents the device setting status.
     */
    void onProfileItemStatusChange(int index, int profileType, boolean status);

    /**
     * @brief onTouch listener
     * @param position : current position.
     */
    void onTouch(int position);
}
