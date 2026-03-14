/**
 * @file WifiClientManager.java
 * @brief Class used to call Wifi Manager functions and services.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Roney Joseph
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.SignalStrength.SIGNAL_STRENGTH_INVALID;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WIFI_NETWORK_SECURITY_SAE;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WIFI_NETWORK_SECURITY_WPA2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.wifi.ScanResult;
import android.net.wifi.SupplicantState;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IWiFiDetailsModel;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * @brief Class used to call Wifi Manager functions and services.
 */
public class WifiClientManager {

    /**
     * Signal levels number.
     */
    public static final int SIGNAL_NUM_LEVELS = 5;

    /**
     * Default value for WIFI State
     */
    private static final int DEFAULT_VALUE = 0;

    /**
     * Default value for connection delay time
     */
    private static final int CONNECTION_DELAY_HANDLER_TIME = 2000;

    /**
     * Default value for network connection start delay time
     */
    private static final int CONNECTION_START_DELAY_HANDLER_TIME = 1000;

    /**
     * Variable to store Interval
     */
    private static int sInterval = 60000;
    /**
     * Variable to store object of WifiClientManager.
     */
    private final WifiManager mWifiManager;
    /**
     * Instance of Context class.
     */
    private final Context mContext;
    /**
     * List to store available secured network details.
     */
    private final HashMap<String, WiFiData> mWifiDataList = new HashMap<>();
    /**
     * Instance of IWiFiDetailsModel.
     */
    private final IWiFiDetailsModel mWiFiDetailsModel;
    /**
     * Variable to store handler object
     */
    private Handler mDelayPopupShowHandler = new Handler();
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * List to store available secured network details.
     */
    private HashMap<String, WiFiData> mPreviousWifiDataList = new HashMap<>();
    /**
     * variable to store wifi status
     */
    private boolean mWifiStatus = false;
    /**
     * variable to store wifi scan broadcast
     */
    private boolean mWifiScanBroadcastStatus = false;
    /**
     * variable to store wifi manager broadcast
     */
    private boolean mWifiManagerBroadcastStatus = false;
    /**
     * variable to store wifi authentication status
     */
    private boolean mWifiAuthenticating = false;
    /**
     * variable to store wifi connectivity status
     */
    private boolean mWifiConnectionStarted = false;
    /**
     * variable to store wifi is connected status
     */
    private boolean mIsConnected = false;
    /**
     * variable to current network name
     */
    private String mCurrentNetwork;
    /**
     * variable to store manual wifi authentication status
     */
    private boolean mManualAuthentication = false;
    /**
     * Instance of WiFiBroadcastReceiver.
     */
    private WiFiBroadcastReceiver mWiFiBroadcastReceiver;

    /**
     * Instance of WiFiScanBroadcastReceiver.
     */
    private WiFiScanBroadcastReceiver mWifiScanBroadcastReceiver;

    /**
     * List to store available wifi networks.
     */
    private ArrayList<WiFiData> mWifiList = new ArrayList<>();

    /**
     * Variable to store wifi scan status
     */
    private boolean mIsWifiScanning;

    /**
     * Variable to store scan result ignore status
     */
    private boolean mIgnoreScanResult = false;

    /**
     * Variable to store the connecting network
     */
    private String mConnectingNetwork;

    /**
     * Variable to store the connected network
     */
    private String mConnectedNetwork;

    /**
     * Variable to store the ConnectionManagementServiceManager
     */
    private ConnectionManagementServiceManager mCmsManager;

    /**
     * Variable to store Supplicant State status
     */
    private SupplicantState mCurrentSupplicantState = SupplicantState.INVALID;

    /**
     * Variable to store handler object
     */
    private Handler mResultWaitingHandler = new Handler();

    /**
     * Variable to store wifi scan status
     */
    private boolean mIsConnectionFailureCalled = false;
    /**
     * Thread object waiting for a result after network connection
     */
    private Runnable mRunnable = new Runnable() {
        @Override
        public void run() {
            TraceLog.entryLog();
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CONNECTION_TIMER_EXECUTED);

            if (!mIsWifiScanning && mWiFiDetailsModel.isSoftwareDownloadsOverWifiEnabled()) {
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SCANNING_NOT_STARTED_OR_CHECK_BOX_IS_CHECKED);

                if (mCurrentSupplicantState == SupplicantState.SCANNING || mWifiConnectionStarted) {
                    mLogUtility.info(WifiClientSettingsLogIds
                            .WCMANAGER_CONNECTION_TIMER_EXECUTED_AFTER_INVALID_SUPPLICANT_STATE);
                    onConnectionFailure();
                    mWifiConnectionStarted = false;
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds
                            .WCMANAGER_CONNECTION_TIMER_EXECUTED_AFTER_VALID_SUPPLICANT_STATE);

                }

            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SCANNING_STARTED_OR_CHECK_BOX_IS_UNCHECKED);
            }
            TraceLog.exitLog();
        }
    };
    /**
     * Thread object waiting for a result after network connection
     */
    private Runnable mShowDelayPopupRunnable = new Runnable() {
        @Override
        public void run() {
            TraceLog.entryLog();
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CONNECTION_STATUS,
                    mIsConnected,
                    WifiClientSettingsHmiConstants.TAG + " Connection status");
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_IS_CONNECTION_FAILURE_CALLED,
                    " IsConnectionFailureCalled : " + mIsConnectionFailureCalled,
                    " IsConnectionFailureCalled : " + mIsConnectionFailureCalled);
            if (!mIsConnected && !mIsConnectionFailureCalled && mManualAuthentication) {
                mLogUtility.info(WifiClientSettingsLogIds.WIFIMANAGER_CALLING_CONNECTION_DELAY_POPUP_TO_SHOW);
                mWiFiDetailsModel.showConnectionDelayPopUp();
            }
            mIsConnectionFailureCalled = false;
            TraceLog.exitLog();
        }
    };

    /**
     * @param context  : Context of the using class.
     * @param listener : Interface reference to update call details from WifiDetailModel
     * @brief Constructor used  for get system service of Wifi Manager.
     */
    public WifiClientManager(Context context, IWiFiDetailsModel listener) {
        TraceLog.entryLog();
        mContext = context;
        mWiFiDetailsModel = listener;
        mWifiManager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        mWiFiBroadcastReceiver = new WiFiBroadcastReceiver();
        mCmsManager = ConnectionManagementServiceManager.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        registerIntentFilters();
        TraceLog.exitLog();
    }

    /**
     * @return boolean : Status true or false
     * @brief Function used to check status of device wifi.
     */
    public boolean isWiFiEnabled() {
        TraceLog.entryLog();
        mWifiStatus = mWifiManager.isWifiEnabled();
        if (mWifiStatus) {
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFI_ENABLED);
        }
        TraceLog.exitLog();
        return mWifiStatus;
    }

    /**
     * @brief Function used to enable device wifi.
     */
    public void enableWiFi() {
        TraceLog.entryLog();
        boolean wifiStatus = mWifiManager.isWifiEnabled();
        if (!wifiStatus) {
            boolean status = mWifiManager.setWifiEnabled(true);
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_ENABLEWIFI_STATUS,
                    "enableWiFi status : " + status,
                    WifiClientSettingsHmiConstants.TAG + " enableWiFi status : " + status);
        } else {
            wifiStatusChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @param networkName : wifi network name.
     * @brief The method for retrieving saved wifi network password.
     */
    public String getNetworkCredentials(String networkName) {
        TraceLog.entryLog();
        String networkPresharedkey = "";
        List<WifiConfiguration> wifiConfigurationList = getSavedNetworks();
        for (WifiConfiguration wifiConfiguration : wifiConfigurationList) {
            if (wifiConfiguration != null) {
                if (networkName != null) {
                    String savedNetwork = wifiConfiguration.SSID.replace(
                            WifiClientSettingsHmiConstants.DOUBLE_QUOTES_TEMPLATE,
                            "");
                    if (networkName.equals(savedNetwork)) {
                        networkPresharedkey = wifiConfiguration.preSharedKey;
                    } else {
                        mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_NETWORKNAME_NOMATCH,
                                "networkName : No match",
                                WifiClientSettingsHmiConstants.TAG + " networkName : No match");
                    }
                } else {
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_NETWORKNAME_NULL,
                            "networkName : null",
                            WifiClientSettingsHmiConstants.TAG + " networkName : null");
                }
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFICONFIGURATION_NULL,
                        "wifiConfiguration : null",
                        WifiClientSettingsHmiConstants.TAG + " wifiConfiguration : null");
            }
        }
        TraceLog.exitLog();
        return networkPresharedkey;
    }

    /**
     * @return wifiConfigurationList: Return available saved networks.
     * @brief Function to get the system property value
     */
    private List<WifiConfiguration> getSavedNetworks() {
        TraceLog.entryLog();
        List<WifiConfiguration> wifiConfigurationList;
        wifiConfigurationList = mCmsManager.getPrivilegedConfiguredNetworks();
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFICONFIGURATIONLIST_SIZE,
                " wifiConfigurationList Size " + wifiConfigurationList.size(),
                WifiClientSettingsHmiConstants.TAG
                        + " wifiConfigurationList Size " + wifiConfigurationList.size());
        TraceLog.exitLog();
        return wifiConfigurationList;
    }

    /**
     * @brief Function used to disable device wifi
     */
    public void disableWiFi() {
        TraceLog.entryLog();
        boolean wifiStatus = mWifiManager.isWifiEnabled();
        if (wifiStatus) {
            mWifiManager.setWifiEnabled(false);
        } else {
            wifiStatusChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set wifi scanning notification.
     */
    public void startWiFiScan() {
        TraceLog.entryLog();
        mIsConnectionFailureCalled = false;
        if (mWiFiDetailsModel.isSoftwareDownloadsOverWifiEnabled()) {
            mIgnoreScanResult = false;
            mWifiDataList.clear();
            mPreviousWifiDataList.clear();
            mWifiList.clear();
            registerScanIntentFilters();
            // Remove runnable from handler
            removeResultWaitingHandler();
            boolean wifiScanStarted = mCmsManager.startScan();
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFISCAN_STARTED,
                    "wifiScanStarted " + wifiScanStarted,
                    WifiClientSettingsHmiConstants.TAG + " wifiScanStarted " + wifiScanStarted);
            if (wifiScanStarted) {
                mWiFiDetailsModel.wiFiScanStarted();
                mIsWifiScanning = true;
            }
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_NOT_STARTING_STARTWIFISCAN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to stop wifi scanning.
     */
    public void stopWiFiScan() {
        TraceLog.entryLog();
        try {
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_STOP_WIFISCAN);
            if (mWifiScanBroadcastStatus) {
                if (mWifiScanBroadcastReceiver != null) {
                    mContext.unregisterReceiver(mWifiScanBroadcastReceiver);
                    mLogUtility.info(WifiClientSettingsLogIds.WC_UNREGISTER_SCAN_BROADCAST);
                    mWifiScanBroadcastStatus = false;
                }
            }
        } catch (IllegalArgumentException exception) {
            TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, exception);
            mLogUtility.error(WifiClientSettingsLogIds.WCMANAGER_STOPWIFISCAN_UNREGISTER,
                    "unregisterReceiver " + exception.getMessage(),
                    WifiClientSettingsHmiConstants.TAG + " unregisterReceiver " + exception.getMessage());
        }
        mIsWifiScanning = false;
        TraceLog.exitLog();
    }

    /**
     * @return List&lt;WiFiData&gt; Returns the available wifi list
     * @brief Overridden function used to get available secured wifi network list.
     */
    public List<WiFiData> getAvailableWiFiList() {
        TraceLog.entryLog();
        mWifiList = new ArrayList<>(mWifiDataList.values());
        mWifiList = sortWifiList(mWifiList);
        List<WiFiData> sortedList = new ArrayList<>(mWifiList);
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_GET_AVAILABLE_WIFILIST,
                WifiClientSettingsHmiConstants.TAG + " SortedList size: " + sortedList.size());
        TraceLog.exitLog();
        return sortedList;
    }

    /**
     * @param ssid    : Network SSID or Network Name.
     * @param passKey : Network password.
     * @brief Function used to connect wifi network using network SSID and preSharedKey.
     */
    public void connectWiFiNetwork(String ssid, String passKey, int mNetworkSecurity) {
        TraceLog.entryLog();
        boolean disconnectStatus = mWifiManager.disconnect();
        mLogUtility.info(WifiClientSettingsLogIds.WCM_CONNECT_WIFI_NETWORK_NETWORK_DISCONNECTION_STATUS,
                "Disconnect Status: " + disconnectStatus);
        WifiConfiguration wifiConfiguration = new WifiConfiguration();
        wifiConfiguration.SSID = String
                .format(WifiClientSettingsHmiConstants.WIFI_CONFIGURATION_FORMAT, ssid);
        wifiConfiguration.preSharedKey = String
                .format(WifiClientSettingsHmiConstants.WIFI_CONFIGURATION_FORMAT, passKey);
        // Adding wifi configuration protocols
        wifiConfiguration.status = WifiConfiguration.Status.ENABLED;
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CONNECTWIFINETWORK_NETWORKSCRTY,
                WifiClientSettingsHmiConstants.TAG,
                "mNetworkSecurity in WCM: " + mNetworkSecurity);
        if (mNetworkSecurity == WifiConfiguration.KeyMgmt.WPA_PSK) {
            wifiConfiguration.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
            wifiConfiguration.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
            wifiConfiguration.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
            wifiConfiguration.allowedPairwiseCiphers
                    .set(WifiConfiguration.PairwiseCipher.TKIP);
            wifiConfiguration.allowedPairwiseCiphers
                    .set(WifiConfiguration.PairwiseCipher.CCMP);
            wifiConfiguration.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
        } else if (mNetworkSecurity == WifiConfiguration.KeyMgmt.SAE) {
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CONNECTWIFINETWORK_NETWORKSCRTY,
                    "mNetworkSecurity is SAE,  " + mNetworkSecurity
                            + "the value of wifiConfiguration.requirePMF is:  "
                            + wifiConfiguration.requirePMF);
            wifiConfiguration.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.SAE);
            wifiConfiguration.requirePMF = true;
        } else {
            //error handling
        }
        mDelayPopupShowHandler.postDelayed(mShowDelayPopupRunnable, CONNECTION_DELAY_HANDLER_TIME);
        mResultWaitingHandler.postDelayed(mRunnable, sInterval);
        new Handler().postDelayed(() -> {
            mManualAuthentication = true;
            mWifiConnectionStarted = true;
            mConnectingNetwork = ssid;
            int netId = mWifiManager.addNetwork(wifiConfiguration);
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CONNECTWIFINETWORK_NETWORKID,
                    "Network ID: " + netId);
            boolean status = mWifiManager.enableNetwork(netId, true);
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CONNECTWIFINETWORK_ENABLESTATUS,
                    "Enable Network status: " + status);
            boolean wifiNetworkStatus = mWifiManager.reconnect();
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CONNECTWIFINETWORK_RECONNECTSTATUS,
                    "Reconnect status: " + wifiNetworkStatus);
        }, CONNECTION_START_DELAY_HANDLER_TIME);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to remove connection delay popup handler
     */
    public void removeDelayPopupHandler() {
        mDelayPopupShowHandler.removeCallbacks(mShowDelayPopupRunnable);
    }

    /**
     * @brief Function used to remove connection result waiting handler
     */
    private void removeResultWaitingHandler() {
        if (mResultWaitingHandler != null) {
            mResultWaitingHandler.removeCallbacks(mRunnable);
        }
    }

    /**
     * @param ssid   : Network SSID or network name.
     * @param status : Status of network whether it is connected or not.
     * @brief Function used to get Wifi Connection Status.
     */
    public void onWiFiConnectionStatusChanged(String ssid, boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CONNECTIONSTATUSCHANGED_NETWORKSTATUS,
                " Network Status " + status,
                WifiClientSettingsHmiConstants.TAG + " Network Status " + status);
        String receivedSsid = ssid.replace(
                WifiClientSettingsHmiConstants.DOUBLE_QUOTES_TEMPLATE, "");
        WiFiData wiFiData = getWifiDataFromMap(receivedSsid);
        if (wiFiData != null && status) {
            resetConnectionStatus();
            int level = SIGNAL_STRENGTH_INVALID;
            if (mWifiManager != null) {
                WifiInfo wifiInfo = mCmsManager.getConnectionInfo();
                if (wifiInfo != null) {
                    level = WifiManager.calculateSignalLevel(wifiInfo.getRssi(), SIGNAL_NUM_LEVELS);
                    mLogUtility.info(WifiClientSettingsLogIds.WC_SIGNAL_NUM_LEVELS,
                            "Signal Strength:" + level,
                            "Signal Strength:" + level);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "WifiClientSettings WifiClientMgr onWiFiConnectionStatusChanged wifiInfo is null",
                            "WifiClientSettings WifiClientMgr onWiFiConnectionStatusChanged wifiInfo is null");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "WifiClientSettings WifiClientMgr onWiFiConnectionStatusChanged mWifiManager is null",
                        "WifiClientSettings WifiClientMgr onWiFiConnectionStatusChanged mWifiManager is null");
            }
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_ONWIFI_STS_CHANGED_SIGNAL_LEVEL,
                    level,
                    "WifiClientSettings WifiClientMgr onWiFiConnectionStatusChanged signalLevel : " + level);
            wiFiData.setNetWorkLevel(level);
            wiFiData.setNetWorkConnectionStatus(status);
            wiFiData.setNetworkSavedStatus(status);
            addWifiDataToMap(wiFiData);
            availableWiFiListChanged(getAvailableWiFiList());
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_CONNECTIONSTATUSCHANGED_WIFIDATA_NULL,
                    "wiFiData : null",
                    WifiClientSettingsHmiConstants.TAG + " wiFiData : null");
            fetchWifiList();
        }
        TraceLog.exitLog();
    }

    /**
     * @param networkName : WiFi network name.
     * @brief Function used to forget and remove saved wifi network.
     */
    public void forgetWiFiNetwork(String networkName) {
        TraceLog.entryLog();
        mIgnoreScanResult = false;
        removeDelayPopupHandler();
        removeWiFiNetwork(networkName);
        mLogUtility.info(WifiClientSettingsLogIds.WC_SCANNING_START_AFTER_REMOVINGNETWORK);
        startWiFiScan();
        TraceLog.exitLog();
    }

    /**
     * @param networkName : WiFi network name.
     * @brief Function used to remove saved Wifi Network.
     */
    private void removeWiFiNetwork(String networkName) {
        TraceLog.entryLog();
        String receivedNetwork = networkName.replace(
                WifiClientSettingsHmiConstants.DOUBLE_QUOTES_TEMPLATE, "");
        if (receivedNetwork != null) {
            if (receivedNetwork != "<unknown ssid>") {
                List<WifiConfiguration> list = mCmsManager.getConfiguredNetworks();
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_RMV_NTWRK_GET_CONFIG_WIFI_LST,
                        WifiClientSettingsHmiConstants.TAG + "getConfiguredNetworks list " + list);
                if (list != null) {
                    mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_REMOVENETWORK_WIFILISTSIZE,
                            "Wifi list size : " + list.size(),
                            WifiClientSettingsHmiConstants.TAG + " Wifi list size : " + list.size());
                    for (WifiConfiguration wifiConfiguration : list) {
                        if (wifiConfiguration != null && wifiConfiguration.SSID != null) {
                            String configuredNetwork = wifiConfiguration.SSID
                                    .replace(WifiClientSettingsHmiConstants.DOUBLE_QUOTES_TEMPLATE,
                                            WifiClientSettingsHmiConstants.EMPTY_STRING);
                            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CONFIGNETWORK_MATCHES,
                                    WifiClientSettingsHmiConstants.TAG,
                                    "configuredNetwork: " + configuredNetwork
                                            + " configuredNetwork:  " + receivedNetwork);
                            if (configuredNetwork.equals(receivedNetwork)) {
                                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CONFIGNETWORK_MATCHES);
                                if (mWifiManager != null) {
                                    boolean removeStatus = mWifiManager.removeNetwork(wifiConfiguration.networkId);
                                    mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_REMOVENETWORKSTATUS,
                                            "Network Remove Status" + removeStatus,
                                            WifiClientSettingsHmiConstants.TAG + " Network Removed");
                                    if (removeStatus) {
                                        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_REMOVENETWORK,
                                                "Network Removed",
                                                WifiClientSettingsHmiConstants.TAG + " Network Removed");
                                    } else {
                                        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_REMOVENETWORKSTATUS_FAILED);
                                    }
                                }
                                WiFiData wiFiData = getWifiDataFromMap(receivedNetwork);
                                if (wiFiData != null) {
                                    wiFiData.setNetworkSavedStatus(false);
                                    wiFiData.setNetWorkConnectionStatus(false);
                                    addWifiDataToMap(wiFiData);
                                    mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CHANGEDREMOVE_NETWORKSTATUS);
                                } else {
                                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_REMOVENETWORK_WIFIDATA_NULL,
                                            "wiFiData : null",
                                            WifiClientSettingsHmiConstants.TAG + " wiFiData : null");
                                }
                            } else {
                                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_REMOVENETWORK_NETWORKNOTFOUND,
                                        "receivedNetwork : not found",
                                        WifiClientSettingsHmiConstants.TAG + " receivedNetwork : not found");
                            }
                        } else {
                            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_REMOVENETWORK_WIFICONFIGURATION_NULL,
                                    "wifiConfiguration : null",
                                    WifiClientSettingsHmiConstants.TAG + " wifiConfiguration : null");
                        }
                    }
                } else {
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_REMOVENETWORK_WIFICONFIGURATIONLISTNULL,
                            "wifiConfiguration list: null",
                            WifiClientSettingsHmiConstants.TAG + " wifiConfiguration list: null");
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_REMOVENETWORK_RECEIVED_UNKONWNSSID);
            }
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_REMOVENETWORK_RECEIVEDNETWORK_NULL,
                    "receivedNetwork : null",
                    WifiClientSettingsHmiConstants.TAG + " receivedNetwork : null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param wifiList : List of available wifi networks.
     * @brief Function used to trigger changed wifi list.
     */
    public void availableWiFiListChanged(List<WiFiData> wifiList) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_AVAILABLEWIFILISTCHANGED_CALLED);
        mWiFiDetailsModel.availableWiFiListChanged(wifiList);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to trigger wifi status change.
     */
    public void wifiStatusChanged() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFISTATUSCHANGED,
                "wifiStatusChanged " + mWifiStatus,
                WifiClientSettingsHmiConstants.TAG + " wifiStatusChanged " + mWifiStatus);
        mWiFiDetailsModel.onWiFiEnableStatusChanged(mWifiStatus);
        TraceLog.exitLog();
    }

    /**
     * @return wifi scanning status
     * @brief Function used to return status of wifi scanning
     */
    public boolean isWifiScanning() {
        return mIsWifiScanning;
    }

    /**
     * @param wifiModeInfo      : Wifi Mode info
     * @param iWifiModeCallback : Wifi Mode callback
     * @brief Method used to switch wifi modes.
     */
    public void requestSwitchWifiAdapters(WifiModeInfo wifiModeInfo, IWifiModeCallback iWifiModeCallback) {
        TraceLog.entryLog();
        if (mCmsManager != null) {
            mCmsManager.requestSwitchWifiAdapters(wifiModeInfo, iWifiModeCallback);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for notifying connection failure on incorrect password entry.
     */
    private void onConnectionFailure() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_MANAGER_SHOW_POPUP_ON_CONNECTION_FAILURE);
        mIsConnectionFailureCalled = true;
        mWiFiDetailsModel.onConnectionFailure();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to remove unauthorized network on outside touch
     */
    public void removeUnauthorizednetwork() {
        if (mManualAuthentication) {
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_REMOVING_UNAUTHORIZED_NETWORK);
            removeWiFiNetwork(mCurrentNetwork);
            mManualAuthentication = false;
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_REMOVING_UNAUTHORIZED_NETWORK,
                    WifiClientSettingsHmiConstants.TAG,
                    "WifiClientManager not removing Unauthorizednetwork" + mManualAuthentication);
        }
    }

    /**
     * @brief Function used to get the wifi list
     */
    public void fetchWifiList() {
        TraceLog.entryLog();
        mWifiDataList.clear();
        fetchConfiguredWifiNetworks();
        fetchScannedWifiNetworks();
        WiFiData wiFiData = getConnectedWifiData();
        if (wiFiData != null) {
            addWifiDataToMap(wiFiData);
        }
        if (mConnectingNetwork != null) {
            WiFiData dataFromNewList = getWifiDataFromMap(mConnectingNetwork);
            if (dataFromNewList != null) {
                WiFiData dataFromOldList = getPreviousWifiDataFromMap(mConnectingNetwork);
                if (dataFromOldList != null) {
                    dataFromNewList.setNetWorkLevel(dataFromOldList.getNetWorkLevel());
                    addWifiDataToMap(dataFromNewList);
                }
            }
        }
        mPreviousWifiDataList = new HashMap<>(mWifiDataList);
        mWifiList = sortWifiList(new ArrayList<WiFiData>(mWifiDataList.values()));
        availableWiFiListChanged(mWifiList);
        TraceLog.exitLog();
    }

    /**
     * @return connected wifidata
     * @brief Function used to get coonected wifi network details
     */
    @Nullable
    private WiFiData getConnectedWifiData() {
        TraceLog.entryLog();
        WiFiData wiFiData = null;
        WifiInfo wifiInfo = mCmsManager.getConnectionInfo();
        if (wifiInfo != null) {
            String networkConnected = wifiInfo.getSSID()
                    .replace(WifiClientSettingsHmiConstants.DOUBLE_QUOTES_TEMPLATE,
                            WifiClientSettingsHmiConstants.EMPTY_STRING);
            if (networkConnected != "<unknown ssid>"
                    && wifiInfo.getSupplicantState() == SupplicantState.COMPLETED
                    && wifiInfo.getNetworkId() != -1) {
                wiFiData = new WiFiData();
                wiFiData.setNetworkName(networkConnected);
                wiFiData.setNetworkSavedStatus(true);
                wiFiData.setNetWorkConnectionStatus(true);
                wiFiData.setNetworkId(wifiInfo.getBSSID());
                wiFiData.setNetWorkLevel(WifiManager
                        .calculateSignalLevel(wifiInfo.getRssi(), SIGNAL_NUM_LEVELS));
                mLogUtility.info(WifiClientSettingsLogIds.WC_ADDING_CONNECTSAVED_STATUS);
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_RECEIVED_UNKNOWN_SSID_ONCONECTEDWIFIDATA,
                        "getConnectedWifiData Unconnected SSID received",
                        "getConnectedWifiData Unconnected SSID received");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "WifiClientSettings WifiClientMgr getConnectedWifiData wifiInfo is null",
                    "WifiClientSettings WifiClientMgr getConnectedWifiData wifiInfo is null");
        }
        TraceLog.exitLog();
        return wiFiData;
    }

    /**
     * @brief Function used to fetch and add configured wifi networks
     */
    private void fetchConfiguredWifiNetworks() {
        TraceLog.entryLog();
        List<WifiConfiguration> wifiConfigurationList = mCmsManager.getConfiguredNetworks();
        if (!WifiClientSettingsUtilities.isProductEnabled()) {
            TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG,
                    " fetchConfiguredWifiNetworks " + wifiConfigurationList);
        }
        if (wifiConfigurationList != null) {
            for (WifiConfiguration wifiConfiguration : wifiConfigurationList) {
                if (wifiConfiguration != null) {
                    String networkName = wifiConfiguration.SSID
                            .replace(WifiClientSettingsHmiConstants.DOUBLE_QUOTES_TEMPLATE,
                                    WifiClientSettingsHmiConstants.EMPTY_STRING);
                    String networkBssid = wifiConfiguration.BSSID;
                    WiFiData wiFiData = new WiFiData();
                    wiFiData.setNetworkId(networkBssid);
                    wiFiData.setNetWorkConnectionStatus(false);
                    wiFiData.setNetworkSavedStatus(true);
                    wiFiData.setNetworkName(networkName);
                    wiFiData.setNetWorkLevel(SIGNAL_STRENGTH_INVALID);
                    addWifiDataToMap(wiFiData);
                } else {
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFI_CONFIG_NULL,
                            WifiClientSettingsHmiConstants.TAG,
                            "wifiConfiguration : null");
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "WifiClientSettings WifiClientMgr fetchConfiguredWifiNetworks wifiConfigurationList is null",
                    "WifiClientSettings WifiClientMgr fetchConfiguredWifiNetworks wifiConfigurationList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to fetch and add scanned wifi networks
     */
    private void fetchScannedWifiNetworks() {
        TraceLog.entryLog();
        final List<ScanResult> scanResultList = mCmsManager.getScanResults();
        if (!WifiClientSettingsUtilities.isProductEnabled()) {
            TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG,
                    " fetchScannedWifiNetworks " + scanResultList);
        }
        if (scanResultList != null) {
            for (ScanResult scanResult : scanResultList) {
                if (scanResult == null || scanResult.capabilities == null) {
                    continue;
                }
                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_FTCH_NTWRK_SVDSTAT_SCN_RSLT,
                        WifiClientSettingsHmiConstants.TAG,
                        " scanResult  " + scanResult);
                if (scanResult.capabilities.contains(WifiClientSettingsHmiConstants.WIFI_NETWORKTYPE_WPA2)
                        || scanResult.capabilities.contains(
                        WifiClientSettingsHmiConstants.WIFI_NETWORKTYPE_SAE)) {
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_FTCH_NTWRK_SVDSTAT_SCN_RSLT_CPBLTS,
                            WifiClientSettingsHmiConstants.TAG,
                            "scanResult capabilities contains WPA2 OR SAE");
                    if (scanResult.SSID != null && !scanResult.SSID.trim().isEmpty()) {
                        String networkName = scanResult.SSID
                                .replace(WifiClientSettingsHmiConstants.DOUBLE_QUOTES_TEMPLATE,
                                        WifiClientSettingsHmiConstants.EMPTY_STRING);

                        if (networkName != "<unknown ssid>") {
                            boolean savedStatus = false;
                            WiFiData wiFiDataFromMap = getWifiDataFromMap(networkName);
                            if (wiFiDataFromMap != null) {
                                savedStatus = wiFiDataFromMap.getNetworkSavedStatus();
                                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGE_FETCH_NETWORK_SAVEDSTATUS,
                                        "Network Saved status" + savedStatus,
                                        "Network Saved status" + savedStatus);
                            }
                            WiFiData wiFiData = new WiFiData();
                            wiFiData.setNetworkId(scanResult.BSSID);
                            wiFiData.setNetWorkConnectionStatus(false);
                            wiFiData.setNetworkSavedStatus(savedStatus);
                            wiFiData.setNetworkName(networkName);
                            if (scanResult.capabilities.contains(WifiClientSettingsHmiConstants
                                    .WIFI_NETWORKTYPE_WPA2)) {
                                wiFiData.setNetworkSecurity(WIFI_NETWORK_SECURITY_WPA2);
                                mLogUtility.warn(WifiClientSettingsLogIds
                                                .WCMANAGER_FTCH_NTWRK_SVDSTAT_SCN_RSLT_CPBLTS_WPA2,
                                        WifiClientSettingsHmiConstants.TAG,
                                        "scanResult capabilities contains WPA2");
                            } else {
                                wiFiData.setNetworkSecurity(WIFI_NETWORK_SECURITY_SAE);
                                mLogUtility.warn(WifiClientSettingsLogIds
                                                .WCMANAGER_FTCH_NTWRK_SVDSTAT_SCN_RSLT_CPBLTS_SAE,
                                        WifiClientSettingsHmiConstants.TAG,
                                        "scanResult capabilities contains SAE");
                            }
                            wiFiData.setNetWorkLevel(WifiManager
                                    .calculateSignalLevel(scanResult.level, SIGNAL_NUM_LEVELS));
                            addWifiDataToMap(wiFiData);
                        } else {
                            mLogUtility.info(WifiClientSettingsLogIds.WC_RECEIVED_UNKNOWN_SSID_ONFETCHLIST,
                                    "fetchScannedWifiNetworks Unknown SSID received",
                                    "fetchScannedWifiNetworks Unknown SSID received");
                        }
                    } else {
                        mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_FTCH_NTWRK_SCND_SSID_NOT_VLD,
                                WifiClientSettingsHmiConstants.TAG,
                                "scanResult.SSID : Not valid");
                    }
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "WifiClientSettings WifiClientMgr fetchScannedWifiNetworks wifiScan result is null",
                    "WifiClientSettings WifiClientMgr fetchScannedWifiNetworks wifiScan result is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param wifiList : List of available networks.
     * @brief function used to sort available wifi list.
     */
    private ArrayList<WiFiData> sortWifiList(final List<WiFiData> wifiList) {
        TraceLog.entryLog();
        ArrayList<WiFiData> tempList = new ArrayList<>(wifiList);
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SORTING_WIFILIST);
        Collections.sort(tempList, new Comparator<WiFiData>() {
            @Override
            public int compare(WiFiData wifiDataOne, WiFiData wifiDataTwo) {
                return ((Integer) wifiDataTwo.getNetWorkLevel()).compareTo(wifiDataOne
                        .getNetWorkLevel());
            }
        });
        TraceLog.exitLog();
        return tempList;
    }

    /**
     * @brief Function used to reset connection status of all items in the list
     */
    private synchronized void resetConnectionStatus() {
        TraceLog.entryLog();
        mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_RESETCONNECTIONSTATUS,
                "mWifiDataList size: " + mWifiDataList.size());
        HashMap<String, WiFiData> tempMap = new HashMap<>();
        for (String key : mWifiDataList.keySet()) {
            WiFiData wiFiData = mWifiDataList.get(key);
            if (wiFiData != null) {
                wiFiData.setNetWorkConnectionStatus(false);
                tempMap.put(key, wiFiData);
            }
        }

        if (!tempMap.isEmpty()) {
            mWifiDataList.clear();
            mWifiDataList.putAll(tempMap);
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_RESET_ALL_NETWORK_CONNECTION_STATUS);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "WifiClientSettings WifiClientMgr resetConnectionStatus mWifiDataList is empty");
        }
        mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_RST_CONNECTN_STAT_WIFI_DATA_LST,
                "resetConnectionStatus mWifiDataList " + mWifiDataList);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to reset connection status of all items in the list
     */
    private synchronized void resetSingleConnectionStatus(String currentNetwork) {
        TraceLog.entryLog();
        WiFiData wiFiData = getWifiDataFromMap(currentNetwork.trim());
        if (wiFiData != null) {
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_RESETSINGLECONNECTION);
            int networkLevel = WifiManager
                    .calculateSignalLevel(SIGNAL_STRENGTH_INVALID, SIGNAL_NUM_LEVELS);
            wiFiData.setNetWorkLevel(SIGNAL_STRENGTH_INVALID);
            wiFiData.setNetWorkConnectionStatus(false);
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_RST_SNGLE_CNTN_STAT_NTWRK_LVL,
                    WifiClientSettingsHmiConstants.TAG,
                    "resetSingleConnectionStatus networkLevel: " + networkLevel);
            addWifiDataToMap(wiFiData);
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_RESETSINGLECONNECTION_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Wifi data to hashmap
     */
    private synchronized void addWifiDataToMap(WiFiData wiFiData) {
        TraceLog.entryLog();
        mWifiDataList.put(wiFiData.getNetworkName().trim(), wiFiData);
        TraceLog.exitLog();
    }

    /**
     * @param networkName : WiFi network Name.
     * @brief Function used to get Wifi data to hashmap
     */
    @Nullable
    private WiFiData getWifiDataFromMap(String networkName) {
        TraceLog.entryLog();
        WiFiData wiFiData = null;
        if (networkName != null) {
            wiFiData = mWifiDataList.get(networkName);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "WifiClientSettings WifiClientManager getWifiDataFromMap networkname is null",
                    "WifiClientSettings WifiClientManager getWifiDataFromMap networkname is null");
        }
        TraceLog.exitLog();
        return wiFiData;
    }

    /**
     * @param networkName : WiFi network Name.
     * @brief Function used to get Wifi data to hashmap
     */
    @Nullable
    private WiFiData getPreviousWifiDataFromMap(String networkName) {
        TraceLog.entryLog();
        WiFiData wiFiData = null;
        if (networkName != null) {
            wiFiData = mPreviousWifiDataList.get(networkName);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "WifiClientSettings WifiClientManager getPreviousWifiDataFromMap networkname is null",
                    "WifiClientSettings WifiClientManager getPreviousWifiDataFromMap networkname is null");
        }
        TraceLog.exitLog();
        return wiFiData;
    }

    /**
     * @brief Registers WiFi Broadcast Receiver intent filters.
     */
    private void registerIntentFilters() {
        TraceLog.entryLog();
        if (!mWifiManagerBroadcastStatus) {
            IntentFilter filter = new IntentFilter();
            filter.addAction(WifiManager.NETWORK_IDS_CHANGED_ACTION);
            filter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
            filter.addAction(WifiManager.SUPPLICANT_CONNECTION_CHANGE_ACTION);
            filter.addAction(WifiManager.SUPPLICANT_STATE_CHANGED_ACTION);
            filter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
            mContext.registerReceiver(mWiFiBroadcastReceiver, filter);
            mWifiManagerBroadcastStatus = true;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Registers WiFi Scan Broadcast Receiver intent filters.
     */
    private void registerScanIntentFilters() {
        TraceLog.entryLog();
        if (!mWifiScanBroadcastStatus) {
            mWifiScanBroadcastReceiver = new WiFiScanBroadcastReceiver();
            IntentFilter filter = new IntentFilter();
            filter.addAction(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION);
            mContext.registerReceiver(mWifiScanBroadcastReceiver, filter);
            mWifiScanBroadcastStatus = true;
            mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_REGISTERSCANBROADCAST);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to unregister all receiver
     */
    public void unRegisterAllReceivers() {
        TraceLog.entryLog();
        try {
            if (mWiFiBroadcastReceiver != null) {
                if (mWifiManagerBroadcastStatus) {
                    if (mContext != null) {
                        mContext.unregisterReceiver(mWiFiBroadcastReceiver);
                        mWiFiBroadcastReceiver = null;
                        mWifiManagerBroadcastStatus = false;
                        mLogUtility.info(WifiClientSettingsLogIds.WC_UNREGISTER_WIFIMANAGER_BROADCAST);
                    }
                }
            }
        } catch (SecurityException | IllegalArgumentException e) {
            mLogUtility.error(WifiClientSettingsLogIds.WC_WCM_EXCEPTION_WHILE_UNREGITER_WIFI_BROADCAST,
                    "Exception " + e.getMessage());
        }
        try {
            if (mWifiScanBroadcastReceiver != null) {
                if (mWifiScanBroadcastStatus) {
                    if (mContext != null) {
                        mContext.unregisterReceiver(mWifiScanBroadcastReceiver);
                        mWifiScanBroadcastReceiver = null;
                        mWifiScanBroadcastStatus = false;
                    }
                }


            }
            mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_UNREGISTERSCANBROADCAST);
        } catch (SecurityException | IllegalArgumentException e) {
            mLogUtility.error(WifiClientSettingsLogIds.WC_WCM_EXCEPTION_WHILE_UNREGITER_SCAN_BROADCAST,
                    "Exception " + e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to reset connection failure status.
     */
    public void resetConnectionFailureStatus() {
        TraceLog.entryLog();
        mIsConnectionFailureCalled = false;
        mLogUtility.info(WifiClientSettingsLogIds.WC_MANAGER_RESET_CONNECTION_FAILURE_STATUS);
        TraceLog.exitLog();
    }

    /**
     * @brief Broadcast receiver to get events for wifi scan
     */
    private class WiFiScanBroadcastReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && context != null) {
                String action = intent.getAction();
                if (action != null) {
                    if (action.equals(WifiClientSettingsHmiConstants.SCAN_RESULT)) {
                        mIsWifiScanning = false;
                        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SCANRESULT_BROADCASTRECEIVED,
                                WifiClientSettingsHmiConstants.TAG
                                        + "WifiConnectivity : Scan result intent received: " + action
                                        + "WifiConnectivity : mIsWifiScanning " + mIsWifiScanning);
                        if (mIgnoreScanResult) {
                            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_IGNORING_SCAN_RESULT);
                        } else {
                            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_ACCEPTING_SCAN_RESULT);
                            fetchWifiList();
                        }
                    }
                }
            }
        }
    }

    /**
     * @brief This class starts wifi broadcast service when WiFiBroadcast event is received.
     */
    private class WiFiBroadcastReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && context != null) {
                String action = intent.getAction();
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIBROADCASTRECEIVER_ACTION,
                        "WiFiBroadcastReceiver Action " + action,
                        WifiClientSettingsHmiConstants.TAG + " WiFiBroadcastReceiver Action " + action);
                if (action != null) {
                    switch (action) {
                        case WifiClientSettingsHmiConstants.WIFI_STATE_CHANGED:
                            int wifiStatus = intent.getIntExtra(
                                    WifiManager.EXTRA_WIFI_STATE, DEFAULT_VALUE);
                            mWifiStatus = wifiStatus == WifiManager.WIFI_STATE_ENABLED;
                            if (mWifiStatus) {
                                mLogUtility.info(WifiClientSettingsLogIds.WC_WIFI_ENABLED,
                                        "Wifi Enabled in HU",
                                        WifiClientSettingsHmiConstants.TAG + " Wifi Enabled in HU ");
                                wifiStatusChanged();
                            } else {
                                mLogUtility.info(WifiClientSettingsLogIds.WC_WIFI_DISABLED);
                            }
                            break;
                        case WifiClientSettingsHmiConstants.SUPPLICANT_STATE_CHANGED:
                            SupplicantState supplicantState = intent
                                    .getParcelableExtra(WifiManager.EXTRA_NEW_STATE);
                            getSupplicantAction(supplicantState);
                            break;
                        case WifiClientSettingsHmiConstants.NETWORK_STATE_CHANGE:
                            TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG,
                                    " " + WifiClientSettingsHmiConstants.NETWORK_STATE_CHANGE + " received");
                            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_NETWORKSTATECHANGE_BROADCASTRECEIVED);
                            break;
                        default:
                            TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG,
                                    "Unhandled Event");
                            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFIBROADCASTRECEIVER_DEFAULTACTION,
                                    "Unhandled Event",
                                    WifiClientSettingsHmiConstants.TAG + " Unhandled Event");
                            break;
                    }
                } else {
                    TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG,
                            "Action : Null");
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFIBROADCASTRECEIVER_ACTION_NULL,
                            "Action : Null",
                            WifiClientSettingsHmiConstants.TAG + " Action : Null");
                }
                TraceLog.exitLog();
            }
        }

        /**
         * Implementation of non stop wifi scanning feature and bug fix for 'connected' status
         *
         * @param supplicantState : WiFi Supplicant state.
         * @brief Function used to check wifi supplicant state actions.
         */
        private void getSupplicantAction(SupplicantState supplicantState) {
            mCurrentSupplicantState = supplicantState;
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE,
                    "SupplicantState : " + supplicantState + " mCurrentSupplicantState "
                            + mCurrentSupplicantState);
            WifiInfo wifiConnectionInfo = mCmsManager.getConnectionInfo();
            mCurrentNetwork = wifiConnectionInfo.getSSID()
                    .replace(WifiClientSettingsHmiConstants.DOUBLE_QUOTES_TEMPLATE,
                            WifiClientSettingsHmiConstants.EMPTY_STRING);
            if (supplicantState != null) {
                switch (supplicantState) {
                    case SCANNING:
                        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE_SCANNING);
                        break;
                    case ASSOCIATING:
                        if (!mCurrentNetwork.equals("<unknown ssid>")) {
                            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE_ASSOCIATING);
                            mWiFiDetailsModel.isAuthenticatingOngoing(false);
                        } else {
                            mLogUtility.warn(WifiClientSettingsLogIds
                                            .WCMANAGER_SUPPLICANTSTATE_REJECTED_ASSOCIATING_UNKNOWN_SSID,
                                    "Unknown SSID was rejected for ASSOCIATING");
                        }
                        break;
                    case COMPLETED:
                        if (!mCurrentNetwork.equals("<unknown ssid>")) {
                            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE_COMPLETED);
                            mWiFiDetailsModel.dismissConnectionDelayPopup();
                            removeDelayPopupHandler();
                            mWifiAuthenticating = false;
                            mWifiConnectionStarted = false;
                            mIgnoreScanResult = true;
                            mManualAuthentication = false;
                            mConnectingNetwork = null;
                            onWiFiConnectionStatusChanged(mCurrentNetwork, true);
                            mWiFiDetailsModel.isAuthenticatingOngoing(true);
                            mIsConnected = true;
                            mConnectedNetwork = mCurrentNetwork;
                            if (mResultWaitingHandler != null) {
                                mLogUtility.warn(WifiClientSettingsLogIds
                                                .WCMANAGER_SUPPLICANTSTATE_REMVNG_RUNNBLE_SUPPLCNT_COMPLTD_RECVD,
                                        "Removing runnable from handler after supplicant COMPLETED received");
                                mResultWaitingHandler.removeCallbacks(mRunnable);
                            }
                        }
                        break;
                    case FOUR_WAY_HANDSHAKE:
                        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE_FOUR_WAY_HANDSHAKE);
                        mWifiAuthenticating = true;
                        break;
                    case DISCONNECTED:
                        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE_DISCONNECTED);
                        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE_AUTHENTICATINGSTATUS,
                                "WifiAuthenticating status : " + mWifiAuthenticating);
                        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE_WIFICONNECTIVITYSTATUS,
                                "WifiConnectivity status : " + mWifiConnectionStarted);
                        mConnectingNetwork = null;
                        if (mWifiAuthenticating && mWifiConnectionStarted) {
                            removeWiFiNetwork(mCurrentNetwork);
                            showPopupOnConnectionFailure();
                        } else {
                            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE_AUTHENTICATING_NULL,
                                    "WifiConnectivity status : " + mWifiConnectionStarted);
                            showPopupOnConnectionFailure();
                            if (!TextUtils.isEmpty(mConnectedNetwork)) {
                                resetSingleConnectionStatus(mConnectedNetwork);
                            } else {
                                resetConnectionStatus();
                            }
                            if (!mIsWifiScanning) {
                                availableWiFiListChanged(getAvailableWiFiList());
                            } else {
                                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE_WIFI_SCANNING,
                                        "mIsWifiScanning : " + mIsWifiScanning);
                            }
                        }
                        mConnectedNetwork = null;
                        mWiFiDetailsModel.isAuthenticatingOngoing(true);
                        mIsConnected = false;
                        break;
                    default:
                        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE_DEFAULT,
                                " WifiConnectivity status : " + mWifiConnectionStarted);
                        break;
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SUPPLICANTSTATE_NULL,
                        " WifiConnectivity supplicantState is null ");
            }
        }

        /**
         * @brief Method used to show failure popup when connection get failed.
         */
        private void showPopupOnConnectionFailure() {
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_CONNECTIONFAILURE);
            mWifiAuthenticating = false;
            removeDelayPopupHandler();
            removeResultWaitingHandler();
            mWiFiDetailsModel.dismissConnectionDelayPopup();
            if (mWifiConnectionStarted) {
                mWifiConnectionStarted = false;
                mManualAuthentication = false;
                onConnectionFailure();
            }
        }
    }
}
