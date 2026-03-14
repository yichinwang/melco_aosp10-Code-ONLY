/**
 * @file        IFavoriteStatusObserver.java
 * @brief       Observer Interface class for handling favorite device list change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import java.util.List;

/**
 * @brief  Interface for handling favorite device list change.
 */
public interface IFavoriteStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Function used to notify the favorite device list changes.
     * @param favoriteDeviceList : Hold the favorite device list.
     */
    void onFavoriteDeviceListChange(List<String> favoriteDeviceList);
}
