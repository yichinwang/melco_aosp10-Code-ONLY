/**
 * @file WiFiDetailsModel.java
 * @brief Model Class used to handle WiFi.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.model;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.DdServiceInterface;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.DriverDistractionInformation;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.ExternalInputKeyInterfaceServiceManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.IIsmServiceListener;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.IsmManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WifiClientManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.Map;

/**
 * @brief Model Class used to handle WiFi related functionality and screen changes.
 */
public class WiFiDetailsModel implements IWiFiDetailsModel, IDriverDistractionModel {

    /**
     * Instance of SharedPreferences Editor
     */
    private static SharedPreferences.Editor sWifiscanstatusEditor;
    /**
     * Instance of SharedPreferences Editor
     */
    private static SharedPreferences.Editor sSwitchWifiModestatusEditor;
    /**
     * Instance of SharedPreferences
     */
    private static SharedPreferences sWifiscanstatusPreference;
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;
    /**
     * Static instance of WiFiDetailsModel.
     */
    private static IWiFiDetailsModel sWiFiDetailsModel = null;
    /**
     * Variable to hold last pressed time
     */
    private static long sLastPressedTime = WifiClientSettingsHmiConstants.DEFAULT_TIME_LAST_PRESSED;
    /**
     * WiFiDetailsPresenter instance
     */
    private final IWiFiDetailsPresenter mWiFiDetailsPresenter;
    /**
     * Instance of DdServiceInterface
     */
    private DdServiceInterface mVehicleServiceInterface;
    /**
     * Instance of WifiClientManager.
     */
    private WifiClientManager mWifiClientManager = null;
    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyInterfaceServiceManager mExternalInputKeyInterfaceServiceManager
            = ExternalInputKeyInterfaceServiceManager.getInstance();

    /**
     * Instance of IIsmServiceListener.
     */
    private IIsmServiceListener mIIsmServiceListener;

    /**
     * Instance of IsmManager
     */
    private IsmManager mIsmManager;

    /**
     * @brief Constructor used to set wifi details model and wifi details view objects.
     */
    private WiFiDetailsModel(IWiFiDetailsPresenter listener) {
        TraceLog.entryLog();
        mWiFiDetailsPresenter = listener;
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @return IWiFiDetailsModel: Instance of wifi details model.
     * @brief This method is used to get the singleton instance of WiFiDetailsModel.
     */
    public static synchronized IWiFiDetailsModel getInstance(IWiFiDetailsPresenter listener) {
        TraceLog.entryLog();
        if (sWiFiDetailsModel == null) {
            sWiFiDetailsModel = new WiFiDetailsModel(listener);
        }
        TraceLog.exitLog();
        return sWiFiDetailsModel;
    }

    /**
     * @param wifiClientContext : Object of context.
     * @brief Overridden function used to initialize the Wifi Client HMI.
     */
    @Override
    public void initialize(Context wifiClientContext) {
        TraceLog.entryLog();
        mWifiClientManager = new WifiClientManager(wifiClientContext, this);
        sWifiscanstatusEditor = wifiClientContext.getSharedPreferences("WifiScanStatusValue", MODE_PRIVATE).edit();
        sSwitchWifiModestatusEditor = wifiClientContext
                .getSharedPreferences("WifiSwitchModeStatus", MODE_PRIVATE).edit();
        sWifiscanstatusPreference = wifiClientContext.getSharedPreferences("WifiScanStatusValue", MODE_PRIVATE);

        //mExternalInputKeyInterfaceServiceManager.bindService(wifiClientContext);
        mExternalInputKeyInterfaceServiceManager.addMainModelNotifyListener(this);
        mIIsmServiceListener = new IIsmServiceListener() {

            @Override
            public void onIsmSystemStateFull(int wificlientsettingsStatus) {
                sLogUtility.info(WifiClientSettingsLogIds.ISM_SYSTEM_STATE_FULL,
                        WifiClientSettingsHmiConstants.TAG,
                        "WiFiDetailsModel mIIsmServiceListener onIsmSystemStateFull " + wificlientsettingsStatus);
            }

            @Override
            public void onIsmServiceConnected() {
                sLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_ISM_SERVICE_CONNECTED,
                        WifiClientSettingsHmiConstants.TAG,
                        "WiFiDetailsModel mIIsmServiceListener onIsmServiceConnected ");
            }

            @Override
            public void onIsmSystemStateChangedtoTimed(boolean status) {
                if (status) {
                    mWiFiDetailsPresenter.onIsmSystemStateChangedtoTimed();
                    sLogUtility.info(WifiClientSettingsLogIds.WDM_ISM_SYSTEM_STATE_TIMED,
                            WifiClientSettingsHmiConstants.TAG,
                            "WiFiDetailsModel mIIsmServiceListener onIsmSystemStateChangedtoTimed " + status);
                }
            }
        };
        mIsmManager = IsmManager.getInstance(mIIsmServiceListener, wifiClientContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to initialize DD service.
     * @param mContext : Object of context.
     */
    @Override
    public void initializeDdService(Context mContext) {
        mVehicleServiceInterface = new DdServiceInterface(this);
        mVehicleServiceInterface.bindExtendedService(mContext);
    }

    /**
     * @param wifiClientContext : Object of context.
     * @brief Overridden function used to unbind the Extended service
     */
    @Override
    public void unbindService(Context wifiClientContext) {
        TraceLog.entryLog();
        mVehicleServiceInterface.unbindExtendedService(wifiClientContext);
        TraceLog.exitLog();
    }

    /**
     * @param wifiClientContext : Object of context.
     * @brief Overridden function used to unbind the ISM service
     */
    @Override
    public void unbindIsmConnection(Context wifiClientContext) {
        TraceLog.entryLog();
        mIsmManager.unbindIsmConnection(wifiClientContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to enable wifi.
     */
    @Override
    public void enableWiFi() {
        TraceLog.entryLog();
        mWifiClientManager.enableWiFi();
        TraceLog.exitLog();
    }

    /**
     * @param networkName : wifi network name.
     * @brief The method for retrieving saved wifi network password.
     */
    @Override
    public String getNetworkCredentials(String networkName) {
        return mWifiClientManager.getNetworkCredentials(networkName);
    }

    /**
     * @brief Function used to disable wifi.
     */
    @Override
    public void disableWifi() {
        TraceLog.entryLog();
        mWifiClientManager.disableWiFi();
        TraceLog.exitLog();
    }

    /**
     * @return boolean: Returns status of wifi.
     * @brief Function used to check wifi enabled or not.
     */
    @Override
    public boolean isWiFiEnabled() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mWifiClientManager.isWiFiEnabled();
    }

    /**
     * @brief Function used to notify wifi start scanning.
     */
    @Override
    public void startWiFiScan() {
        TraceLog.entryLog();
        mWifiClientManager.startWiFiScan();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to remove unauthorized network on outside touch
     */
    @Override
    public void removeUnauthorizednetwork() {
        mWifiClientManager.removeUnauthorizednetwork();
    }

    /**
     * @brief Function used to stop wifi scan.
     */
    @Override
    public void stopWiFiScan() {
        TraceLog.entryLog();
        mWifiClientManager.stopWiFiScan();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to remove connection delay popup handler
     */
    @Override
    public void removeDelayPopupHandler() {
        mWifiClientManager.removeDelayPopupHandler();
    }

    /**
     * @brief Function used to start timer for no user interaction
     */
    @Override
    public void startTimerToUserInteraction() {
        mIsmManager.startTimerToUserInteraction();
    }

    /**
     * @brief Function used to reschedule timer handler
     */
    @Override
    public void rescheduleTimerToUserInteraction() {
        mIsmManager.rescheduleTimerToUserInteraction();
    }

    /**
     * @brief Function used to stop timer handler.
     */
    @Override
    public void cancelTimerToUserInteraction() {
        mIsmManager.cancelTimerToUserInteraction();
    }

    /**
     * @param networkName      : Name of corresponding wifi network.
     * @param networkPassword  : Network password
     * @param mNetworkSecurity :  Network Security
     * @brief This method for connecting wifi network.
     */
    @Override
    public void connectWiFiNetwork(String networkName, String networkPassword, int mNetworkSecurity) {
        TraceLog.entryLog();
        mWifiClientManager.connectWiFiNetwork(networkName, networkPassword, mNetworkSecurity);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for notifying connection failure on incorrect password entry.
     */
    @Override
    public void onConnectionFailure() {
        TraceLog.entryLog();
        mWiFiDetailsPresenter.onConnectionFailure();
        TraceLog.exitLog();
    }

    /**
     * @param networkName : Name of corresponding wifi network.
     * @brief This method for forgetting the selected wifi network.
     */
    @Override
    public void forgetWiFiNetwork(String networkName) {
        TraceLog.entryLog();
        mWifiClientManager.forgetWiFiNetwork(networkName);
        TraceLog.exitLog();
    }

    /**
     * @return List &lt;WiFiData&gt; Return current available wifi network details.
     * @brief This method for getting available wifi networks.
     */
    @Override
    public List<WiFiData> getAvailableWiFiList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mWifiClientManager.getAvailableWiFiList();
    }

    /**
     * @param wiFiList : List of available wifi networks.
     * @brief Function used to fetch changed wifi list.
     */
    @Override
    public void availableWiFiListChanged(List<WiFiData> wiFiList) {
        TraceLog.entryLog();
        mWiFiDetailsPresenter.availableWiFiListChanged(wiFiList);
        TraceLog.exitLog();
    }

    /**
     * @return boolean: Return software downloads over wifi enabled or not.
     * @brief The method to check software downloads over wifi is enabled or not.
     */
    @Override
    public boolean isSoftwareDownloadsOverWifiEnabled() {
        TraceLog.entryLog();
        boolean wifiStatus;
        wifiStatus = getWifiScanEnabledStatus();
        TraceLog.exitLog();
        return wifiStatus;
    }

    /**
     * @param status : Status of software downloads over wifi enabled or not.
     * @brief The method to enable software update via WiFi.
     */
    @Override
    public void setSoftwareDownloadsOverWifiStatus(boolean status) {
        TraceLog.entryLog();
        sLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILMODEL_SETDOWNLOADOVERWIFISTATUS,
                "status: " + status,
                WifiClientSettingsHmiConstants.TAG + "status: " + status);
        setWifiScanEnabledStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @param wifiEnableStatus : wifi enable status.
     * @brief The method to getting changed wifi status.
     */
    @Override
    public void onWiFiEnableStatusChanged(boolean wifiEnableStatus) {
        TraceLog.entryLog();
        mWiFiDetailsPresenter.onWiFiEnableStatusChanged(wifiEnableStatus);
        TraceLog.exitLog();
    }

    /**
     * @param status : Status of wifi authenticating
     * @brief This method is used to check whether wifi authenticating ongoing or not
     */
    @Override
    public void isAuthenticatingOngoing(boolean status) {
        mWiFiDetailsPresenter.isAuthenticatingOngoing(status);
    }

    /**
     * @brief This method is used to show the connection delay popup
     */
    @Override
    public void showConnectionDelayPopUp() {
        TraceLog.entryLog();
        sLogUtility.info(WifiClientSettingsLogIds.WC_SHOWING_CONNECTION_DELAY_POPUP,
                WifiClientSettingsHmiConstants.TAG,
                "ConnectionDelayPopUp shown in model");
        mWiFiDetailsPresenter.showConnectionDelayPopUp();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to dismiss the connection delay popup
     */
    @Override
    public void dismissConnectionDelayPopup() {
        TraceLog.entryLog();
        sLogUtility.info(WifiClientSettingsLogIds.WC_DISMISSING_CONNECTION_DELAY_POPUP,
                WifiClientSettingsHmiConstants.TAG,
                "ConnectionDelayPopUp dismiss in model");
        mWiFiDetailsPresenter.dismissConnectionDelayPopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start wifi scan.
     */
    @Override
    public void wiFiScanStarted() {
        TraceLog.entryLog();
        mWiFiDetailsPresenter.wiFiScanStarted();
        TraceLog.exitLog();
    }

    /**
     * @param map : The service data
     * @brief Method to notify HMI when vehicle starts moving.
     */
    @Override
    public void onVehicleMotionStateChanged(Map map) {
        TraceLog.entryLog();
        if (map != null && !map.isEmpty()) {
            DriverDistractionInformation ddInfo = (DriverDistractionInformation) map
                    .get(WifiClientSettingsHmiConstants.KEY_DDSERVICE_DATA);
            if (ddInfo != null) {
                if (WifiClientData.getCountryCode() == WifiClientSettingsHmiConstants.HONG_KONG_COUNTRY_CODE
                        && ddInfo.getJudgementType() == EJudgmentType.Type1) {
                    mWiFiDetailsPresenter.onVehicleMotionStateChanged(ddInfo.getState());
                } else if (ddInfo.getJudgementType() == EJudgmentType.Type4) {
                    mWiFiDetailsPresenter.onVehicleMotionStateChanged(ddInfo.getState());
                } else {
                    sLogUtility
                            .info(WifiClientSettingsLogIds.WCMANAGER_ONVEHICLEMOTIONSTATECHANGED_JUDGEMENTSTATE_INVALID,
                                    "Invalid Judgement Type",
                                    WifiClientSettingsHmiConstants.TAG + " Invalid Judgement Type");
                }
            }
        } else {
            sLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_ONVEHICLEMOTIONSTATECHANGED_INVALIDMAP,
                    "Invalid map",
                    WifiClientSettingsHmiConstants.TAG + " Invalid map");
        }
        TraceLog.exitLog();
    }

    @Override
    public int getDriverDistractionStatus() {
        return 0;
    }

    @Override
    public boolean isWifiScanning() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mWifiClientManager.isWifiScanning();
    }

    @Override
    public void onExitApplication() {
        TraceLog.entryLog();
        mWifiClientManager.unRegisterAllReceivers();
        TraceLog.exitLog();
    }

    /**
     * @param wifiModeInfo      : Wifi Mode info
     * @param iWifiModeCallback : Wifi Mode callback
     * @brief Method used to switch wifi modes.
     */
    @Override
    public void requestSwitchWifiAdapters(WifiModeInfo wifiModeInfo, IWifiModeCallback iWifiModeCallback) {
        TraceLog.entryLog();
        if (mWifiClientManager != null) {
            mWifiClientManager.requestSwitchWifiAdapters(wifiModeInfo, iWifiModeCallback);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief This method is notify HardKeyBackBtnPressed
     */
    @Override
    public void onHkBackBtnPressed() {
        mWiFiDetailsPresenter.onHkBackBtnPressed();
    }

    /**
     * @brief This method is used for SubscribeHKBackBtn
     */
    @Override
    public void subscribeHkBackBtn() {
        ExternalInputKeyInterfaceServiceManager.getInstance().registerHkBackBtn();
        sLogUtility.info(WifiClientSettingsLogIds.WDM_SUBS_HK_BCK_BTN,
                WifiClientSettingsHmiConstants.TAG,
                "model SubscribeHKBackBtn");
    }

    /**
     * @brief This method is used for unSubscribeHkBackBtn
     */
    @Override
    public void unSubscribeHkBackBtn() {
        ExternalInputKeyInterfaceServiceManager.getInstance().unRegisterHkBackBtn();
        sLogUtility.info(WifiClientSettingsLogIds.WDM_UNSUBS_HK_BCK_BTN,
                WifiClientSettingsHmiConstants.TAG,
                "model unSubscribeHkBackBtn");
    }

    /**
     * @param time : System Clock Elapsed time
     * @return boolean: return user touch is valid or not.
     * @brief Method used to check whether it is multi touch or not
     */
    @Override
    public boolean isUserTouchedOnViewIsValid(long time) {
        TraceLog.entryLog();
        boolean isValidTouch;
        if (time - sLastPressedTime < WifiClientSettingsHmiConstants.DEFAULT_TIME_INTERVAL) {
            isValidTouch = false;
        } else {
            isValidTouch = true;
        }
        sLogUtility.warn(WifiClientSettingsLogIds.WC_IS_TOUCH_VALID_IN_MODEL,
                " last pressed: " + sLastPressedTime
                        + " time: " + time + " isValidTouch:  " + isValidTouch);
        sLastPressedTime = time;
        TraceLog.exitLog();
        return isValidTouch;
    }

    /**
     * @brief Function used to reset connection failure status.
     */
    @Override
    public void resetConnectionFailureStatus() {
        TraceLog.entryLog();
        mWifiClientManager.resetConnectionFailureStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the wifi scan enable status
     */
    private boolean getWifiScanEnabledStatus() {
        TraceLog.entryLog();
        boolean wifiEnabledStatus = sWifiscanstatusPreference.getBoolean("WifiScanEnabledStatus", false);
        sLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_GETPROPERTYVALUE_WIFISCANENABLEDSTATE,
                "WifiScanEnabledStatus" + wifiEnabledStatus,
                WifiClientSettingsHmiConstants.TAG + "WifiScanEnabledStatus" + wifiEnabledStatus);
        TraceLog.exitLog();
        return wifiEnabledStatus;
    }

    /**
     * @brief Function to set the wifi scan enable status
     */
    private void setWifiScanEnabledStatus(boolean wifiScanEnabledStatus) {
        TraceLog.entryLog();
        sLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_SETPROPERTYVALUE_WIFISCANENABLEDSTATE,
                "WifiScanEnabledStatus" + wifiScanEnabledStatus,
                WifiClientSettingsHmiConstants.TAG + "WifiScanEnabledStatus" + wifiScanEnabledStatus);
        sWifiscanstatusEditor.putBoolean("WifiScanEnabledStatus", wifiScanEnabledStatus);
        sWifiscanstatusEditor.apply();
        TraceLog.exitLog();
    }
}
