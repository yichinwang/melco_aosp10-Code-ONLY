/**
 * @file        IWiFiDetailsView.java
 * @brief       Interface for WiFiDetailsFragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

import java.util.List;

/**
 * @brief Interface for WiFiDetailsFragment.
 */
public interface IWiFiDetailsView {

    /**
     * @brief Function used to notify wifi start scanning.
     */
    void wiFiScanStarted();

    /**
     * @brief This method is used for notifying connection failure on incorrect
     *     password entry.
     */
    void onConnectionFailure();

    /**
     * @brief This method is used to check whether wifi authenticating ongoing or not
     * @param status : Status of authenticating
     */
    void isAuthenticatingOngoing(boolean status);

    /**
     * @brief Function used to notify ism state changed to Timed.
     */
    void onIsmSystemStateChangedtoTimed();

    /**
     * @brief The method to notify available WiFi list changes.
     * @param wiFiList : list of available wifi networks.
     */
    void availableWiFiListChanged(List<WiFiData> wiFiList);

    /**
     * @brief This method is used to show the connection delay popup
     */
    void showConnectionDelayPopUp();

    /**
     * @brief The method to getting changed wifi status.
     */
    void  onWiFiEnableStatusChanged(boolean wifiEnableStatus);

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    void onVehicleMotionStateChanged(ERestrictionState state);

    /**
     * @brief The method used to check whether its from details view.
     */
    boolean isFromDetailsView();

    /**
     * @brief This method is used to dismiss the connection delay popup
     */
    void dismissConnectionDelayPopup();
}
