/**
 * @file      IWiFiDetailsPresenter.java
 * @brief     Interface class for WiFiDetailsPresenter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.IExternalInputKeyView;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.IWiFiDetailsView;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

import java.util.List;

/**
 * @brief Interface for WiFiDetailsPresenter.
 */
public interface IWiFiDetailsPresenter {

    /**
     * @brief Overridden function used to initialize the Wifi Client HMI.
     * @param wifiClientContext : Object of context.
     */
    void initialize(Context wifiClientContext);

    /**
     * @brief Function used to initialize DD service.
     * @param mContext : Object of context.
     */
    void initializeDdService(Context mContext);

    /**
     * @brief Overridden function used to unbind the Extended service connection.
     * @param wifiClientContext : Object of context.
     */
    void unbindService(Context wifiClientContext);

    /**
     * @brief Function used to check wifi enabled or not.
     * @return boolean: Returns status of wifi.
     */
    boolean isWiFiEnabled();

    /**
     * @brief Method used to start wifi scan.
     */
    void startWiFiScan();

    /**
     * @brief Function used to stop wifi scan.
     */
    void stopWiFiScan();

    /**
     * @brief Function used to remove connection delay popup handler
     */
    void removeDelayPopupHandler();

    /**
     * @brief Function used to start timer for no user interaction
     */
    void startTimerToUserInteraction();

    /**
     * @brief Function used to unbind the Ism Connection
     * @param wifiClientContext : Object of context.
     */
    void unbindIsmConnection(Context wifiClientContext);

    /**
     * @brief Function used to reschedule timer for no user interaction
     */
    void rescheduleTimerToUserInteraction();

    /**
     * @brief Function used to stop timer for no user interaction
     */
    void cancelTimerToUserInteraction();

    /**
     * @brief Function used to notify ism state changed to Timed.
     */
    void onIsmSystemStateChangedtoTimed();

    /**
     * @brief Function used to enable wifi.
     */
    void enableWiFi();

    /**
     * @brief The method for retrieving saved wifi network password.
     * @param networkName : wifi network name.
     */
    String getNetworkCredentials(String networkName);

    /**
     * @brief Function used to disable wifi.
     */
    void disableWifi();

    /**
     * @brief This method is used to check whether wifi authenticating ongoing or not
     * @param status : Status of wifi authenticating
     */
    void isAuthenticatingOngoing(boolean status);

    /**
     * @brief Function used to notify wifi start scanning.
     */
    void wiFiScanStarted();

    /**
     * @brief This method for getting available wifi networks.
     * @return List&lt;WiFiData&gt;  Return current available wifi network details.
     */
    List<WiFiData> getAvailableWiFiList();

    /**
     * @brief This method for connecting wifi network.
     * @param networkName : Name of of corresponding wifi network.
     * @param networkPassword : Password of the network.
     * @param mNetworkSecurity : Security of the network.
     */
    void connectWiFiNetwork(String networkName, String networkPassword, int mNetworkSecurity);

    /**
     * @brief This method is used for notifying connection failure on incorrect
     *     password entry.
     */
    void onConnectionFailure();

    /**
     * @brief This method for forgetting the selected wifi network.
     * @param networkName : Name of corresponding wifi network.
     */
    void forgetWiFiNetwork(String networkName);

    /**
     * @brief Function used to fetch changed wifi list.
     * @param wiFiList : list of available wifi networks.
     */
    void availableWiFiListChanged(List<WiFiData> wiFiList);

    /**
     * @brief The function is to add the view.
     * @param wifiClientSettingsView : View class reference
     */
    void addView(IWiFiDetailsView wifiClientSettingsView);

    /**
     * @brief The function is to remove the view.
     * @param wifiClientSettingsView : View class object to be removed
     */
    void removeView(IWiFiDetailsView wifiClientSettingsView);

    /**
     * @brief The method to check software downloads over wifi is enabled or not.
     * @return boolean: Return software downloads over wifi enabled or not.
     */
    boolean isSoftwareDownloadsOverWifiEnabled();

    /**
     * @brief The method to enable software update via WiFi.
     * @param status : Status of software downloads over wifi enabled or not.
     */
    void setSoftwareDownloadsOverWifiStatus(boolean status);

    /**
     * @brief The method to getting changed wifi status.
     * @param wifiEnableStatus : wifi enable status.
     */
    void  onWiFiEnableStatusChanged(boolean wifiEnableStatus);

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    void onVehicleMotionStateChanged(ERestrictionState state);

    /**
     * @brief Function used to remove unauthorized network on outside touch
     */
    void removeUnauthorizednetwork();

    /**
     * @brief Function used to notify wifi start scanning.
     */
    boolean isWifiScanning();

    /**
     * @brief Function used to notify the exit action.
     */
    void onExitApplication();

    /**
     * @brief Method used to switch wifi modes.
     * @param wifiModeInfo : Wifi Mode info
     * @param iWifiModeCallback : Wifi Mode callback
     */
    void requestSwitchWifiAdapters(WifiModeInfo wifiModeInfo, IWifiModeCallback iWifiModeCallback);

    /**
     * @brief This method is used to show the connection delay popup
     */
    void showConnectionDelayPopUp();

    /**
     * @brief This method is used to dismiss the connection delay popup
     */
    void dismissConnectionDelayPopup();

    /**
     *  @brief The function is to add the EIK view.
     *  @param iExternalInputKeyView : View class reference
     */
    void addEikView(IExternalInputKeyView iExternalInputKeyView);

    /**
     * @brief The function is to get the EIK view.
     */
    IExternalInputKeyView getEikView();

    /**
     * @brief The function is to remove the EIK view.
     * @param iExternalInputKeyView : View class reference
     */
    void removeEikView(IExternalInputKeyView iExternalInputKeyView);

    /**
     * @brief Function to get the listener of HK back button.
     */
    void onHkBackBtnPressed();

    /**
     * @brief Function to subscribe Hard Key back button.
     */
    void subscribeHkBackBtn();

    /**
     * @brief Function to unsubscribe Hard Key back button.
     */
    void unSubscribeHkBackBtn();


    /**
     * @brief Callback for view change notification
     */
    void onNotifyViewChange(int status);

    /**
     * @brief Function used to prevent multi touch.
     */
    boolean isUserTouchedOnViewIsValid(long time);

    /**
     * @brief Function used to reset connection failure status.
     */
    void resetConnectionFailureStatus();
}
