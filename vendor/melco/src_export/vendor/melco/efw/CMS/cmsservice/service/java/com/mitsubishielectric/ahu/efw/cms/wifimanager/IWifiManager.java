/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import android.content.SharedPreferences;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementServiceImpl;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeRecord;
import com.mitsubishielectric.ahu.efw.cms.LocalCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.service.CmsComponent;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.IActionListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import java.util.List;

/** Interface of ConnectionManager's WifiManager component */
public interface IWifiManager extends CmsComponent {

    /** Set country code property for wificond. */
    void setCountryCode();

    /** Returns country code record regarding current country code proxi. */
    @Nullable
    CountryCodeRecord getCountryCodeRecord();

    /** Resets country code record. */
    void resetCountryCodeRecord();

    /** Clears vendor elements property. */
    void clearVendorElements();

    /** Setups vendor element property. */
    void setVendorElements();

    /** Switches permissions for wireless adapters and enables them. */
    boolean switchWifiMode(@NonNull WirelessModeInfo info);

    /** Returns state and permissions for Wi-Fi adapters. */
    @NonNull
    WirelessModeInfo getWirelessMode();

    /**
     * Turns off Wi-Fi adapters by mode
     *
     * @param callback - callback for checking wireless modules state. Result of callback can be one
     *     of the {@link WirelessSwitcherEvent} constants.
     */
    void turnOffWireless(@Nullable IConnectionManagementServiceCallback callback);

    /**
     * Turns on Wi-Fi AP
     *
     * @param callback - callback for checking wireless modules state. Result of callback can be one
     *     of the {@link WirelessSwitcherEvent} constants.
     */
    void turnOnWireless(@Nullable IConnectionManagementServiceCallback callback);

    /**
     * Suspends Wireless after saving configuration
     *
     * @param suspendNum - wireless stop number
     * @param callback - callback for checking bt module state. This callback will be called once.
     *     Result of callback can be one of the {@link Constants.WirelessSwitcherEvent} constants.
     */
    void suspendWireless(int suspendNum, @Nullable IConnectionManagementServiceCallback callback);

    /**
     * Restores Wireless after saving configuration
     *
     * @param suspendNum - wireless stop number
     * @param stateResolver - callback for checking bt module state. This callback will be called
     *     once. Result of callback can be one of the {@link Constants.WirelessSwitcherEvent}
     *     constants.
     */
    void restoreWireless(
            int suspendNum, @Nullable IConnectionManagementServiceCallback stateResolver);

    /**
     * @return current Wi-Fi AP configuration.
     * @see WifiConfiguration
     */
    @NonNull
    WifiConfiguration getWifiApConfig();

    /**
     * Returns available Wifi band list
     *
     * @param wifiMode - projection type regarding band
     * @param fcaChannelNotSystem - if true list of available bands trimmed in dependence of mode
     * @return available Wifi band list
     */
    @NonNull
    int[] getSupportedWiFiChannels(int wifiMode, boolean fcaChannelNotSystem);

    /**
     * Tries to retrieve driver state started with specified interval. Returns control after driver
     * state received or specified timeout received. Specified retrieve interval gets from {@link
     * SharedPreferences} by RETRIEVE_WLAN_TIME_KEY key. Specified timeout gets from {@link
     * SharedPreferences} by WLAN_DRIVER_TIMEOUT_KEY key. Path to driver gets from {@link
     * SharedPreferences} by WLAN_DRIVER_PATH_KEY key. If specified retrieve interval, timeout or
     * driver path is empty then be used internal default values.
     */
    void waitWlanDrvStateStarted();

    /**
     * Activate local hotspot with predefined {@link WifiConfiguration}
     *
     * @param configuration params to configure hotspot {@link WifiConfiguration}
     */
    boolean startWirelessLocalHotspot(@NonNull WifiConfiguration configuration);

    /** Deactivate local hotspot */
    boolean stopWirelessLocalHotspot();

    /** Returns state of local hotspot {@link LocalHotspotSwitcherState}. */
    @NonNull
    LocalHotspotSwitcherState getState();

    /**
     * Return avaliable wireless modes for current country
     *
     * @return bitmask of {@link Constants.WifiModes}. If no wireless modes are supported {@link
     *     Constants.WifiModes#WIFI_MODE_NONE} returned.
     */
    int getSupportedWirelessModesList();

    /**
     * Implementation for AP setup operation.
     *
     * <p>The start can be delayed if system should stop previous hotspot before starting.
     *
     * @param band is a description of band
     * @param cap capability which describes necessary channel
     * @return return status of operation
     */
    int setupWifiApWithMode(int band, @NonNull String cap);

    /**
     * Implementation for resetWifiPasswordForProjection(IConnectionManagementServiceCallback)
     * asynchronous operation.
     *
     * <p>The start can be delayed if system should stop previous hotspot before starting.
     *
     * @param callback will be called and result of operation will be passed. Valid operation
     *     results are {@link Constants#SUCCESS_STATUS} and {@link Constants#FAILURE_STATUS}
     * @see ConnectionManagementServiceImpl#resetWifiPasswordForProjection(
     *     IConnectionManagementServiceCallback)
     */
    void resetWifiPasswordForProjectionInternal(
            @Nullable IConnectionManagementServiceCallback callback);

    /** Return the name of the AP interface. */
    @NonNull
    String getApInterfaceName();

    /**
     * Requests switching of wireless adapters.
     *
     * @param wifiModeInfo Info with mask of required wireless permissions and states of adapters.
     * @param iWifiModeCallback notifies about operation status.
     */
    void requestSwitchWifiAdapters(
            @NonNull WifiModeInfo wifiModeInfo, @Nullable IWifiModeCallback iWifiModeCallback);

    /**
     * Updates wireless according to property list
     *
     * @param staPropList - sta properties list in format [SYS_PROP_OPTION, ADAPTER_STATE_OPTION]
     * @param apPropList - ap properties list in format [SYS_PROP_OPTION, ADAPTER_STATE_OPTION]
     * @param cb - callback for checking wireless modules state. Result of callback can be one of
     *     the {@link WirelessSwitcherEvent} constants.
     */
    void updateWifiApSta(
            @NonNull List<String> staPropList,
            @NonNull List<String> apPropList,
            @Nullable LocalCmsCallback cb);

    /** Request a scan for access points. */
    boolean startScan();

    /** Return a list of all the networks configured for the current foreground user. */
    List<WifiConfiguration> getConfiguredNetworks();

    /** Return the list of configured networks with real preSharedKey */
    List<WifiConfiguration> getPrivilegedConfiguredNetworks();

    /** Return dynamic information about the current Wi-Fi connection, if any is active. */
    WifiInfo getConnectionInfo();

    /** Return the results of the latest access point scan. */
    List<ScanResult> getScanResults();

    /**
     * Delete the network from the list of configured networks for the foreground user.
     *
     * @param netId is the network Id.
     * @param listener for callbacks on success or failure. Can be null.
     */
    void forget(int netId, @Nullable IActionListener listener);
}
