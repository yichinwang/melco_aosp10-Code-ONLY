/**
 * @file        IWifiListItemClickListener.java
 * @brief       This is an interface class used to communicate WiFi list item clicks to fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;

/**
 * @brief This is an interface class used to communicate WiFi list item clicks to fragment.
 */
public interface IWifiListItemClickListener {

    /**
     * @brief Method to handle WiFi list option clicks. On clicking the option
     *     icon, it will be informed to the WiFiListFragment to open the WiFiOptionDialog.
     * @param wiFiData : details of wifi network
     */
    void onClickWiFiOption(WiFiData wiFiData);

    /**
     * @brief Method to handle WiFi list click. On clicking a list item,
     *     it will be informed to the WiFiListFragment.
     * @param wiFiData : details of wifi network
     */
    void onClickWiFiList(WiFiData wiFiData);
}
