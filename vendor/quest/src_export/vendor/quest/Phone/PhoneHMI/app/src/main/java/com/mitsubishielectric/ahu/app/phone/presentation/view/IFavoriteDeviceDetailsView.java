/**
 * @file      IFavoriteDeviceDetailsView.java
 * @brief     Interface between DeviceDetailsFragment and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import java.util.List;

/**
 * @brief Interface used for the favorite device related communication from DeviceDetailsPresenter
 *        and corresponding fragments.
 */
public interface IFavoriteDeviceDetailsView {

    /**
     * @brief Function used to notify the favorite device list changes.
     * @param favoriteDeviceList : Hold the favorite device list.
     */
    void onFavoriteDeviceListChanged(List<String> favoriteDeviceList);
}
