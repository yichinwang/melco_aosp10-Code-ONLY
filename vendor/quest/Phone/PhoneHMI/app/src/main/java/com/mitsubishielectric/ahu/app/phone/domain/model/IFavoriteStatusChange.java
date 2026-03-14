/**
 * @file        IFavoriteStatusChange.java
 * @brief       Interface class used to notify the favorite devices change to presenter.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import java.util.List;

/**
 * @brief This is an model interface class used to notify the favorite devices change to presenter.
 */
public interface IFavoriteStatusChange {
    /**
     * @brief Function used to notify the favorite list changes to presenter.
     * @param favoriteDeviceList : Contains the the favorite device list.
     */
    void onFavoriteListChanged(List<String> favoriteDeviceList);
}
