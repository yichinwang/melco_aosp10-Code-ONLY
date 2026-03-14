/**
 * @file        ISortedDeviceStatusObserver.java
 * @brief       Observer Interface class for handling sorted device list change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import java.util.List;

/**
 * @brief  Interface for handling sorted device list change.
 */
public interface ISortedDeviceStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the favorite device list.
     */
    void onSortedDeviceListChange(List<String> sortedDeviceList);
}
