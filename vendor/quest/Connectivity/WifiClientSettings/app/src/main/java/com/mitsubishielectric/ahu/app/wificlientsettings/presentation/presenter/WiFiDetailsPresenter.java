/**
 * @file      WiFiDetailsPresenter.java
 * @brief     Presenter Class used to handle WiFi.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IWiFiDetailsModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WiFiDetailsModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.IExternalInputKeyView;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.IWiFiDetailsView;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Presenter class used for the communication between WiFiDetailsPresenter and
 *     WiFiDetailsFragment,WiFiDetailsModel.
 */
public class WiFiDetailsPresenter implements IWiFiDetailsPresenter {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;

    /**
     * Constant for Trace log message.
     */
    private static final String STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL = "wifiDetailsView is null";

    /**
     * WiFiDetailsPresenter instance.
     */
    private static IWiFiDetailsPresenter sInstance;

    /**
     * Model instance of Wifi.
     */
    private final IWiFiDetailsModel mWiFiDetailsModel;

    /**
     * List of IWiFiDetailsView.
     */
    private final List<IWiFiDetailsView> mWiFiDetailsView = new ArrayList<>();

    /**
     * Instance of IExternalInputKeyView.
     */
    private IExternalInputKeyView mIExternalInputKeyView = null;

    /**
     * List of IExternalInputKeyView.
     */
    private List<IExternalInputKeyView> mIExternalInputKeyViewList = new ArrayList<>();

    /**
     * @brief Constructor for wifi details presenter class.
     */
    private WiFiDetailsPresenter() {
        TraceLog.entryLog();
        mWiFiDetailsModel = WiFiDetailsModel.getInstance(this);
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
    }

    /**
     * @brief Overridden function used to initialize the Wifi Client HMI.
     * @param wifiClientContext : Object of context.
     */
    @Override
    public void initialize(Context wifiClientContext) {
        TraceLog.entryLog();
        mWiFiDetailsModel.initialize(wifiClientContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to initialize DD service.
     * @param mContext : Object of context.
     */
    @Override
    public void initializeDdService(Context mContext) {
        TraceLog.entryLog();
        mWiFiDetailsModel.initializeDdService(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to unbind the service
     * @param wifiClientContext : Object of context.
     */
    @Override
    public void unbindService(Context wifiClientContext) {
        TraceLog.entryLog();
        mWiFiDetailsModel.unbindService(wifiClientContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to unbind the ISM service
     * @param wifiClientContext : Object of context.
     */
    @Override
    public void unbindIsmConnection(Context wifiClientContext) {
        TraceLog.entryLog();
        mWiFiDetailsModel.unbindIsmConnection(wifiClientContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to enable wifi.
     */
    @Override
    public void enableWiFi() {
        TraceLog.entryLog();
        mWiFiDetailsModel.enableWiFi();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to disable wifi.
     */
    @Override
    public void disableWifi() {
        TraceLog.entryLog();
        mWiFiDetailsModel.disableWifi();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to check whether wifi authenticating ongoing or not
     * @param status : Status of wifi authenticating
     */
    @Override
    public void isAuthenticatingOngoing(boolean status) {
        TraceLog.entryLog();
        for (IWiFiDetailsView wifiDetailsView : mWiFiDetailsView) {
            if (wifiDetailsView != null) {
                wifiDetailsView.isAuthenticatingOngoing(status);
            } else {
                sLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_NULL,
                        "WifiClientSettings " + STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL,
                        "WifiClientSettings " + STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The method for retrieving saved wifi network password.
     * @param networkName : wifi network name.
     */
    @Override
    public String getNetworkCredentials(String networkName) {
        return mWiFiDetailsModel.getNetworkCredentials(networkName);
    }


    /**
     * @brief Function used to check wifi enabled or not.
     * @return boolean: Returns status of wifi.
     */
    @Override
    public boolean isWiFiEnabled() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mWiFiDetailsModel.isWiFiEnabled();
    }

    /**
     * @brief Method used to start wifi scan.
     */
    @Override
    public void startWiFiScan() {
        TraceLog.entryLog();
        sLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILPRESENTER_STARTWIFISCAN,
                "startWiFiScan",
                WifiClientSettingsHmiConstants.TAG + "  startWiFiScan");
        mWiFiDetailsModel.startWiFiScan();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to stop wifi scan.
     */
    @Override
    public void stopWiFiScan() {
        TraceLog.entryLog();
        mWiFiDetailsModel.stopWiFiScan();
        TraceLog.exitLog();
    }

    /**
     * @brief  Function used to start timer for no user interaction
     */
    @Override
    public void startTimerToUserInteraction() {
        mWiFiDetailsModel.startTimerToUserInteraction();

    }

    /**
     * @brief  Function used to reschedule timer for no user interaction
     */
    @Override
    public void rescheduleTimerToUserInteraction() {
        mWiFiDetailsModel.rescheduleTimerToUserInteraction();
    }

    /**
     * @brief  Function used to stop timer for no user interaction
     */
    @Override
    public void cancelTimerToUserInteraction() {
        mWiFiDetailsModel.cancelTimerToUserInteraction();
    }

    @Override
    public void onIsmSystemStateChangedtoTimed() {
        TraceLog.entryLog();
        for (IWiFiDetailsView wifiDetailsView : mWiFiDetailsView) {
            if (wifiDetailsView != null) {
                wifiDetailsView.onIsmSystemStateChangedtoTimed();
            } else {
                sLogUtility.warn(WifiClientSettingsLogIds
                                .WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_ONWIFIENABLESTATUSCHANGE_NULL,
                        STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL,
                        WifiClientSettingsHmiConstants.TAG
                                + STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method for connecting wifi network.
     * @param networkName : Name of corresponding wifi network.
     * @param mNetworkSecurity : Security of corresponding wifi network
     */
    @Override
    public void connectWiFiNetwork(String networkName, String networkPassword, int mNetworkSecurity) {
        TraceLog.entryLog();
        mWiFiDetailsModel.connectWiFiNetwork(networkName, networkPassword, mNetworkSecurity);
        TraceLog.exitLog();
    }

    /**
     * @brief This method for forgetting the selected wifi network.
     * @param networkName : Name of corresponding wifi network.
     */
    @Override
    public void forgetWiFiNetwork(String networkName) {
        TraceLog.entryLog();
        mWiFiDetailsModel.forgetWiFiNetwork(networkName);
        TraceLog.exitLog();
    }

    /**
     * @brief This method for getting available wifi networks.
     * @return List&lt;WiFiData&gt; Return current available wifi network details.
     */
    @Override
    public List<WiFiData> getAvailableWiFiList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mWiFiDetailsModel.getAvailableWiFiList();
    }

    /**
     * @brief Function used to fetch changed wifi list.
     * @param wiFiList : List of available wifi networks.
     */
    @Override
    public void availableWiFiListChanged(List<WiFiData> wiFiList) {
        TraceLog.entryLog();
        for (IWiFiDetailsView wifiDetailsView : mWiFiDetailsView) {
            if (wifiDetailsView != null) {
                wifiDetailsView.availableWiFiListChanged(wiFiList);
            } else {
                sLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILPRESENTER_STARTWIFISCAN,
                        "startWiFiScan",
                        WifiClientSettingsHmiConstants.TAG + " startWiFiScan");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to add the view.
     * @param wiFiDetailsView : View class reference.
     */
    @Override
    public void addView(IWiFiDetailsView wiFiDetailsView) {
        TraceLog.entryLog();
        if (wiFiDetailsView != null) {
            mWiFiDetailsView.add(wiFiDetailsView);
            sLogUtility.warn(WifiClientSettingsLogIds.WC_DETAILS_VIEW_ADDED, mWiFiDetailsView.size());
        } else {
            sLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_ADDVIEW_NULL,
                    STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL,
                    WifiClientSettingsHmiConstants.TAG + " startWiFiScan");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the view.
     * @param wiFiDetailsView : View class reference.
     */
    @Override
    public void removeView(IWiFiDetailsView wiFiDetailsView) {
        TraceLog.entryLog();
        if (wiFiDetailsView != null) {
            mWiFiDetailsView.remove(wiFiDetailsView);
            sLogUtility.warn(WifiClientSettingsLogIds.WC_DETAILS_VIEW_REMOVED, mWiFiDetailsView.size());
        } else {
            sLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_REMOVEVIEW_NULL,
                    STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL,
                    WifiClientSettingsHmiConstants.TAG + STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The method to check software downloads over wifi is enabled or not.
     * @return boolean: Return software downloads over wifi enabled or not.
     */
    @Override
    public boolean isSoftwareDownloadsOverWifiEnabled() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mWiFiDetailsModel.isSoftwareDownloadsOverWifiEnabled();
    }

    /**
     * @brief The method to enable software update via WiFi.
     * @param status : Status of software downloads over wifi enabled or not.
     */
    @Override
    public void setSoftwareDownloadsOverWifiStatus(boolean status) {
        TraceLog.entryLog();
        mWiFiDetailsModel.setSoftwareDownloadsOverWifiStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for notifying connection failure on incorrect
     *     password entry.
     */
    @Override
    public void onConnectionFailure() {
        TraceLog.entryLog();
        for (IWiFiDetailsView wifiDetailsView : mWiFiDetailsView) {
            if (wifiDetailsView != null) {
                wifiDetailsView.onConnectionFailure();
            } else {
                sLogUtility.warn(WifiClientSettingsLogIds
                                .WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_ONCONNECTIONFAILURE_NULL,
                        STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL,
                        WifiClientSettingsHmiConstants.TAG + STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The method to getting changed wifi status.
     * @param wifiEnableStatus : wifi enable status.
     */
    @Override
    public void onWiFiEnableStatusChanged(boolean wifiEnableStatus) {
        TraceLog.entryLog();
        for (IWiFiDetailsView wifiDetailsView : mWiFiDetailsView) {
            if (wifiDetailsView != null) {
                wifiDetailsView.onWiFiEnableStatusChanged(wifiEnableStatus);
            } else {
                sLogUtility.warn(WifiClientSettingsLogIds
                                .WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_ONWIFIENABLESTATUSCHANGE_NULL,
                        STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL,
                        WifiClientSettingsHmiConstants.TAG
                                + STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify wifi start scanning.
     */
    @Override
    public void wiFiScanStarted() {
        TraceLog.entryLog();
        for (IWiFiDetailsView wifiDetailsView : mWiFiDetailsView) {
            if (wifiDetailsView != null) {
                wifiDetailsView.wiFiScanStarted();
            } else {
                sLogUtility.warn(WifiClientSettingsLogIds
                                .WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_WIFISCANSTARTED_NULL,
                        STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL,
                        STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        sLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_SIZE,
                "mWiFiDetailsView size: " + mWiFiDetailsView.size());
        for (IWiFiDetailsView wifiDetailsView : mWiFiDetailsView) {
            if (wifiDetailsView != null) {
                if (wifiDetailsView.isFromDetailsView()) {
                    sLogUtility.info(WifiClientSettingsLogIds.WC_WIFIDETAILPRESENTER_ON_MOTION_CHANGED,
                            "motionState: " + state);
                    sLogUtility.info(WifiClientSettingsLogIds.WC_WIFIDETAILPRESENTER_VIEW_IS_DETAILS_FRAG);
                    wifiDetailsView.onVehicleMotionStateChanged(state);
                } else {
                    sLogUtility.info(WifiClientSettingsLogIds.WC_WIFIDETAILPRESENTER_VIEW_IS_NOT_DETAILS_FRAG);
                }
            } else {
                sLogUtility.warn(WifiClientSettingsLogIds
                                .WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_ONVEHICLEMOTION_NULL,
                        STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL,
                        WifiClientSettingsHmiConstants.TAG
                                + STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    @Override
    public boolean isWifiScanning() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mWiFiDetailsModel.isWifiScanning();
    }

    @Override
    public void onExitApplication() {
        TraceLog.entryLog();
        mWiFiDetailsModel.onExitApplication();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to switch wifi modes.
     * @param wifiModeInfo : Wifi Mode info
     * @param iWifiModeCallback : Wifi Mode callback
     */
    @Override
    public void requestSwitchWifiAdapters(WifiModeInfo wifiModeInfo, IWifiModeCallback iWifiModeCallback) {
        TraceLog.entryLog();
        mWiFiDetailsModel.requestSwitchWifiAdapters(wifiModeInfo, iWifiModeCallback);
        TraceLog.exitLog();

    }

    /**
     * @brief Function used to remove unauthorized network on outside touch
     */
    @Override
    public void removeUnauthorizednetwork() {
        mWiFiDetailsModel.removeUnauthorizednetwork();
    }

    /**
     * @brief This method is used to show the connection delay popup
     */
    @Override
    public void showConnectionDelayPopUp() {
        TraceLog.entryLog();
        sLogUtility.warn(WifiClientSettingsLogIds
                        .WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_SHOW_CONNECTION_DELAY_POP_UP,
                STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL,
                WifiClientSettingsHmiConstants.TAG
                        + "ConnectionDelayPopUp shown in presenter");
        for (IWiFiDetailsView wifiDetailsView : mWiFiDetailsView) {
            if (wifiDetailsView != null) {
                wifiDetailsView.showConnectionDelayPopUp();
            } else {
                sLogUtility.warn(WifiClientSettingsLogIds
                                .WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_SHOW_CONNECTION_DELAY_POP_UP,
                        STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL,
                        WifiClientSettingsHmiConstants.TAG
                                + STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to dismiss the connection delay popup
     */
    @Override
    public void dismissConnectionDelayPopup() {
        TraceLog.entryLog();
        sLogUtility.warn(WifiClientSettingsLogIds
                        .WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_DISMISS_CONNECTION_DELAY_POP_UP,
                 "dismissConnectionDelayPopup in presenter");
        for (IWiFiDetailsView wifiDetailsView : mWiFiDetailsView) {
            if (wifiDetailsView != null) {
                wifiDetailsView.dismissConnectionDelayPopup();
            } else {
                sLogUtility.warn(WifiClientSettingsLogIds
                                .WCMANAGER_WIFIDETAILPRESENTER_WIFIDETAILVIEW_DISMISS_CONNECTION_DELAY_POP_UP,
                        STRING_MESSAGE_WIFI_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to add ExternalInputKey View
     */
    @Override
    public void addEikView(IExternalInputKeyView iExternalInputKeyView) {
        TraceLog.entryLog();
        if (iExternalInputKeyView != null) {
            mIExternalInputKeyViewList.add(iExternalInputKeyView);
            sLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                    " WC Detailspresenter addEikView : " + iExternalInputKeyView,
                    WifiClientSettingsHmiConstants.TAG + " WC Detailspresenter addEikView: "
                            + iExternalInputKeyView);
        } else {
            sLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                    " WC Detailspresenter addEikView : " + iExternalInputKeyView,
                    WifiClientSettingsHmiConstants.TAG + "addEikView null obj");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get ExternalInputKey View
     */
    @Override
    public IExternalInputKeyView getEikView() {
        mIExternalInputKeyView = mIExternalInputKeyViewList.get(mIExternalInputKeyViewList.size() - 1);
        sLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC Detailspresenter getEikView: " + mIExternalInputKeyView,
                WifiClientSettingsHmiConstants.TAG + " WC Detailspresenter getEikView: "
                        + mIExternalInputKeyView);
        return mIExternalInputKeyView;
    }

    /**
     * @brief This method is used to remove ExternalInputKey View
     */
    @Override
    public void removeEikView(IExternalInputKeyView mIExternalInputKeyView) {
        TraceLog.entryLog();
        sLogUtility.info(WifiClientSettingsLogIds.WDP_RMV_EIK_VIEW,
                WifiClientSettingsHmiConstants.TAG,
                "iExternalInputKeyView removed");
        if (mIExternalInputKeyViewList.isEmpty()) {
            sLogUtility.warn(WifiClientSettingsLogIds.WDP_RMV_EIK_VIEW_LIST_EMPTY,
                    WifiClientSettingsHmiConstants.TAG,
                    "LIST IS EMPTY");
            return;
        }
        if (mIExternalInputKeyViewList.contains(mIExternalInputKeyView)) {
            boolean status = mIExternalInputKeyViewList.remove(mIExternalInputKeyView);
            onNotifyViewChange(WifiClientSettingsHmiConstants.HkSubscribeStatus.SUBSCRIBE);
            sLogUtility.warn(WifiClientSettingsLogIds.WDP_RMV_EIK_KEY_VIEW,
                    WifiClientSettingsHmiConstants.TAG,
                    String.format("%s has removed ", mIExternalInputKeyView.getClass().getName())
                            + "status" + status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notify HardKeyBackBtnPressed
     */
    @Override
    public void onHkBackBtnPressed() {
        TraceLog.entryLog();
        if (mIExternalInputKeyViewList.isEmpty()) {
            sLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                    WifiClientSettingsHmiConstants.TAG,
                    "WIFIDetailsPr onHkBackBtnPressed List.isEmpty()");
        } else {
            mIExternalInputKeyView = mIExternalInputKeyViewList.get(mIExternalInputKeyViewList.size() - 1);
            mIExternalInputKeyView.onHkBackBtnPressed();
            sLogUtility.warn(WifiClientSettingsLogIds.WDP_HK_STATUS_BCKBTN_PRESSED,
                    WifiClientSettingsHmiConstants.TAG,
                    "WIFIDetailsPr onHkBackBtnPressed wifiDetailsView null obj"
                            + "WIFIDetailsPr onHkBackBtnPressed wifiDetailsView null obj");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for subscribeHkBackBtn
     */
    @Override
    public void subscribeHkBackBtn() {
        TraceLog.entryLog();
        mWiFiDetailsModel.subscribeHkBackBtn();
        sLogUtility.warn(WifiClientSettingsLogIds.WDP_HK_STATUS_SUBS_BACKBTN,
                WifiClientSettingsHmiConstants.TAG,
                "presenter SubscribeHKBackBtn");
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to remove connection delay popup handler
     */
    @Override
    public void removeDelayPopupHandler() {
        TraceLog.entryLog();
        mWiFiDetailsModel.removeDelayPopupHandler();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for unSubscribeHKBackBtn
     */
    @Override
    public void unSubscribeHkBackBtn() {
        TraceLog.entryLog();
        mWiFiDetailsModel.unSubscribeHkBackBtn();
        sLogUtility.warn(WifiClientSettingsLogIds.WC_HK_STATUS,
                WifiClientSettingsHmiConstants.TAG,
                "presenter unSubscribeHkBackBtn");
        TraceLog.exitLog();
    }

    @Override
    public void onNotifyViewChange(int status) {
        if (mIExternalInputKeyViewList.isEmpty()) {
            sLogUtility.warn(WifiClientSettingsLogIds.WC_HK_STATUS,
                    WifiClientSettingsHmiConstants.TAG,
                    "onNotifyViewChange mIExternalInputKeyViewList.isEmpty");
            return;
        }
        mIExternalInputKeyView = mIExternalInputKeyViewList.get(mIExternalInputKeyViewList.size() - 1);
        mIExternalInputKeyView.onNotifyViewChange(status);
    }

    /**
     * @brief Method used to check the multi touch
     * @param time : System Clock Elapsed time
     * @return boolean: return user touch is valid or not.
     */
    @Override
    public boolean isUserTouchedOnViewIsValid(long time) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mWiFiDetailsModel.isUserTouchedOnViewIsValid(time);
    }

    /**
     * @brief Function used to reset connection failure status.
     */
    @Override
    public void resetConnectionFailureStatus() {
        TraceLog.entryLog();
        mWiFiDetailsModel.resetConnectionFailureStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the singleton instance of WiFiDetailsPresenter.
     * @return IWiFiDetailsPresenter: Instance of wifi details presenter.
     */
    public static synchronized IWiFiDetailsPresenter getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            synchronized (WiFiDetailsPresenter.class) {
                if (sInstance == null) {
                    sInstance = new WiFiDetailsPresenter();
                }
            }
        } else {
            sLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILPRESENTER_ALREADY_CREATED,
                    "WiFiDetailsPresenter is already created",
                    WifiClientSettingsHmiConstants.TAG
                            + " WiFiDetailsPresenter is already created");
        }
        TraceLog.exitLog();
        return sInstance;
    }
}
