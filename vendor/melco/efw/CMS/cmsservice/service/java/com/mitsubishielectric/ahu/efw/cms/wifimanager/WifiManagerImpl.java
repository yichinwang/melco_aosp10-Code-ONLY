/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_SKIPPED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.WIFI_MANAGER_IMPL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.FORGET;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_AP_INTERFACE_NAME;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_CONFIGURED_NETWORKS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_CONNECTION_INFO;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_COUNTRY_CODE_RECORD;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_COUNTRY_CODE_RECORD_FROM_ORIGINAL_TABLE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_PRIVILEGED_CONFIGURED_NETWORKS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_SAVED_WIFI_AP_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_SAVED_WIFI_AP_STRING_FOR_BACKUP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_SAVED_WIFI_STA_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_SCAN_RESULTS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_SUPPORTED_WIRELESS_MODES_LIST;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_SUPPORTED_WI_FI_CHANNELS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_WIFI_AP_CONFIG;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.GET_WIRELESS_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.IS_FORBIDDEN_CONFIG;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.ON_APP_START;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.ON_APP_STOP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.ON_REGISTER_EVENT_LISTENER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.READ_COUNTRY_CODE_RECORD;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.READ_TABLE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.REGISTER_ALEXA_CALLBACK;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.REQUEST_SWITCH_WIFI_ADAPTERS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.RESTORE_WIRELESS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.SAVE_WIFI_AP_CONFIGURATION;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.SAVE_WIFI_STA_CONFIGURATION;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.SETUP_WIFI_AP_INTERNAL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.SETUP_WIFI_AP_WITH_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.SET_COUNTRY_CODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.SET_VENDOR_ELEMENTS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.START_SCAN;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.START_WIRELESS_LOCAL_HOTSPOT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.STOP_WIRELESS_LOCAL_HOTSPOT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.SUSPEND_WIRELESS2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.SWITCH_AP_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.SWITCH_STA_WIRELESS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.SWITCH_WIFI_MODE1;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.TURN_OFF_WIRELESS2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.TURN_ON_WIRELESS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.UNREGISTER_ALEXA_CALLBACK;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.UPDATE_AP_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.UPDATE_STA_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.UPDATE_WIFI_AP_STA;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.WAIT_SWITCH_WIFI_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.CountryCodeTableSpecialValues.MODE_NOT_SUPPORTED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_AP_ON_DURING_WIRED_PROJECTION;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ACTION_SKIPPED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_NONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_STA;
import static java.util.Optional.ofNullable;

import android.content.SharedPreferences;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiManager.ActionListener;
import android.os.Handler;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.Base64;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeRecord;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeTableProvider;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.LocalCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.IInternalCallbackManager;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.ISwitchCallback;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfigBuilder;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TableValidationException;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.alexasecurity.AlexaController;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.alexasecurity.AlexaListener;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IActionListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class WifiManagerImpl implements IWifiManager {

    public static final int WAIT_ENABLING_ADAPTER_IN_MS = 3000;
    public static final String LAST_AP_CAP = "last_ap_cap";
    public static final String FW_TESTMODE = "persist.vendor.firewall_testmode";

    public static final String PERSIST_VENDOR_AP_ALLOWED = "persist.vendor.ap_allowed";
    public static final String PERSIST_VENDOR_STA_ALLOWED = "persist.vendor.sta_allowed";

    private static final LogdogCMS mLog = new LogdogCMSImpl(WIFI_MANAGER_IMPL);

    private static final String VENDOR_ELEMENTS_PROPERTY_SIZE = "vendor.cms.vendor_elements.size";
    private static final String VENDOR_ELEMENTS_PROPERTY_HEAD = "vendor.cms.vendor_elements.";
    private static final String VENDOR_ELEMENTS_RSN = "vendor.cms.vendor_elements.rsn";
    private static final String VENDOR_ELEMENTS_RSN_VALUE =
            "30180100000fac040100000fac040200000fac02000fac088c00";
    private static final String WIFI_COUNTRY_CODE = "vendor.cms.countrycode";
    public static final String CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY =
            "cms.wireless.turnoff_mode.wifi_sta";
    public static final String CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY =
            "cms.wireless.turnon_mode.wifi_sta";
    public static final String CMS_WIRELESS_START_MODE_WIFI_STA_KEY =
            "cms.wireless.start_mode.wifi_sta";
    public static final String CMS_WIRELESS_STOP_MODE_WIFI_STA_KEY =
            "cms.wireless.stop_mode.wifi_sta";

    public static final String CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY =
            "cms.wireless.turnoff_mode.wifi_ap";
    public static final String CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY =
            "cms.wireless.turnon_mode.wifi_ap";
    public static final String CMS_WIRELESS_START_MODE_WIFI_AP_KEY =
            "cms.wireless.start_mode.wifi_ap";
    public static final String CMS_WIRELESS_STOP_MODE_WIFI_AP_KEY =
            "cms.wireless.stop_mode.wifi_ap";

    private final ICmsContext mContext;
    private final WifiSwitcher mWifiSwitcher;
    private CountryCodeRecord mCountryCodeRecord = null;
    private final WirelessLocalHotspotSwitcher mHotspotSwitcher;
    private final SwitcherQueue mStaSwitcherQueue;
    private final WifiEventListener mWifiEventListener;
    private final Handler mClientWifiConnectionHandler = new Handler();
    private ClientWifiConnectionCallback mClientWifiConnectionCallback;
    private final Handler mRequestHandler;
    private final AlexaController mAlexaController;
    private AlexaListener mAlexaListener;

    public static final String SUSPEND_STA_STATE_KEY = "suspend.sta.state.";
    public static final String SUSPEND_AP_STATE_KEY = "suspend.ap.state.";
    public static final String SUSPEND_AP_CONFIG_KEY = "suspend.ap.config.";
    private static final String WIFI_SWITCH_TIMEOUT = "wifi_switch_timeout";
    public static final String USE_CUSTOM_AP_CONFIG_KEY = "use_custom_ap_config";

    private static final int WAIT_PERMITS = 2;

    private final Semaphore mWaitSwitchWifiModeLock = new Semaphore(WAIT_PERMITS);

    public WifiManagerImpl(@NonNull ICmsContext context) {
        mContext = context;
        mWifiSwitcher = new WifiSwitcher(context);
        mHotspotSwitcher = new WirelessLocalHotspotSwitcher(context);
        mRequestHandler = new Handler();

        WifiManager manager = Objects.requireNonNull(mContext.getAndroidService(WifiManager.class));
        WifiStaAdapterWrapper wifiStaAdapterPerformer = new WifiStaAdapterWrapper(manager);
        mStaSwitcherQueue = new SwitcherQueue(wifiStaAdapterPerformer, new Handler());
        mWifiEventListener = new WifiEventListener(manager, mStaSwitcherQueue);

        IDeviceInfoManager devInfoManger = mContext.getLocalService(IDeviceInfoManager.class);
        mAlexaController = new AlexaController(devInfoManger);
    }

    @Override
    public void onAppStart() {
        mLog.m(ON_APP_START);

        mWifiEventListener.onAppStart();
        mStaSwitcherQueue.onAppStart();

        waitWlanDrvStateStarted();
        if (mClientWifiConnectionCallback == null) {
            mClientWifiConnectionCallback =
                    new ClientWifiConnectionCallback(
                            mContext.getLocalService(ClientWifiConnectionManager.class));

            WifiManager wifiManager = mContext.getAndroidService(WifiManager.class);
            if (wifiManager != null) {
                wifiManager.registerSoftApVendorCallback(
                        mClientWifiConnectionCallback, mClientWifiConnectionHandler);
            }
        }

        registerAlexaCallback();

        List<String> staConfig = mContext.getWirelessConfig(CMS_WIRELESS_START_MODE_WIFI_STA_KEY);
        List<String> apConfig = mContext.getWirelessConfig(CMS_WIRELESS_START_MODE_WIFI_AP_KEY);
        LocalCmsCallback cb =
                result -> mLog.i(TURN_ON_WIRELESS, "Wifi adapter switched, status: " + result);

        updateWifiApSta(staConfig, apConfig, cb);
    }

    @Override
    public void onAppStop() {
        mLog.m(ON_APP_STOP);
        if (mClientWifiConnectionCallback != null) {
            WifiManager wifiManager = mContext.getAndroidService(WifiManager.class);
            if (wifiManager != null) {
                wifiManager.registerSoftApVendorCallback(
                        mClientWifiConnectionCallback, mClientWifiConnectionHandler);
                mClientWifiConnectionCallback = null;
            }
        }

        unregisterAlexaCallback();

        List<String> staConfig = mContext.getWirelessConfig(CMS_WIRELESS_STOP_MODE_WIFI_STA_KEY);
        List<String> apConfig = mContext.getWirelessConfig(CMS_WIRELESS_STOP_MODE_WIFI_AP_KEY);
        LocalCmsCallback cb =
                result -> mLog.i(TURN_ON_WIRELESS, "Wifi adapter switched, status: " + result);

        updateWifiApSta(staConfig, apConfig, cb);
    }

    private void registerAlexaCallback() {
        mLog.m(REGISTER_ALEXA_CALLBACK);
        if (mAlexaListener == null) {
            mAlexaListener = new AlexaListener(mAlexaController, this, mRequestHandler);
            mContext.getLocalService(IInternalCallbackManager.class)
                    .registerInternalListener(mAlexaListener);
        }
    }

    private void unregisterAlexaCallback() {
        mLog.m(UNREGISTER_ALEXA_CALLBACK);
        if (mAlexaListener != null) {
            mContext.getLocalService(IInternalCallbackManager.class)
                    .unregisterInternalListener(mAlexaListener);
            mAlexaListener = null;
        }
    }

    private void saveWifiApConfiguration(int suspendNum) {
        mLog.m(SAVE_WIFI_AP_CONFIGURATION, suspendNum);
        WifiManager wifiManager = mContext.getAndroidService(WifiManager.class);
        if (wifiManager != null) {
            boolean wifiApEnabled =
                    wifiManager.getWifiApState() == WifiManager.WIFI_AP_STATE_ENABLED;

            SharedPreferences.Editor prefs = mContext.getSharedPreferences().edit();
            prefs.putBoolean(SUSPEND_AP_STATE_KEY + suspendNum, wifiApEnabled);

            if (wifiApEnabled) {
                String wifiApConfig = null;
                try {
                    byte[] bytesForBackup =
                            wifiManager.getWifiApConfiguration().getBytesForBackup();
                    wifiApConfig = Base64.encodeToString(bytesForBackup, Base64.DEFAULT);
                } catch (IOException e) {
                    mLog.w(
                            SAVE_WIFI_AP_CONFIGURATION,
                            "Exception during AP configuration saving: " + e);
                }

                if (wifiApConfig != null) {
                    prefs.putString(SUSPEND_AP_CONFIG_KEY + suspendNum, wifiApConfig);
                }
            }
            prefs.apply();
        } else {
            mLog.w(SAVE_WIFI_AP_CONFIGURATION, "WifiManager is null");
        }
    }

    private void saveWifiStaConfiguration(int suspendNum) {
        mLog.m(SAVE_WIFI_STA_CONFIGURATION, suspendNum);
        WifiManager wifiManager = mContext.getAndroidService(WifiManager.class);
        if (wifiManager != null) {
            int wifiState = wifiManager.getWifiState();
            SharedPreferences.Editor prefs = mContext.getSharedPreferences().edit();
            prefs.putBoolean(
                            SUSPEND_STA_STATE_KEY + suspendNum,
                            wifiState == WifiManager.WIFI_STATE_ENABLED)
                    .apply();
        } else {
            mLog.w(SAVE_WIFI_STA_CONFIGURATION, "WifiManager is null");
        }
    }

    @Nullable
    private String getSavedWifiApStringForBackup(int suspendNum) {
        mLog.m(GET_SAVED_WIFI_AP_STRING_FOR_BACKUP, suspendNum);
        SharedPreferences prefs = mContext.getSharedPreferences();
        String apString = prefs.getString(SUSPEND_AP_CONFIG_KEY + suspendNum, null);
        prefs.edit().remove(SUSPEND_AP_CONFIG_KEY + suspendNum).apply();
        return apString;
    }

    private boolean getSavedWifiApState(int suspendNum) {
        mLog.m(GET_SAVED_WIFI_AP_STATE, suspendNum);
        SharedPreferences prefs = mContext.getSharedPreferences();
        boolean apState = prefs.getBoolean(SUSPEND_AP_STATE_KEY + suspendNum, false);
        prefs.edit().remove(SUSPEND_AP_STATE_KEY + suspendNum).apply();
        return apState;
    }

    private boolean getSavedWifiStaState(int suspendNum) {
        mLog.m(GET_SAVED_WIFI_STA_STATE, suspendNum);
        SharedPreferences prefs = mContext.getSharedPreferences();
        boolean staState = prefs.getBoolean(SUSPEND_STA_STATE_KEY + suspendNum, false);
        prefs.edit().remove(SUSPEND_STA_STATE_KEY + suspendNum).apply();
        return staState;
    }

    private static boolean isForbiddenConfig(
            @NonNull WirelessModeConfig staConfig, @NonNull WirelessModeConfig apConfig) {
        boolean result =
                WirelessModeConfig.ENABLED_VALUE.equals(staConfig.getAdapterState())
                        && WirelessModeConfig.ENABLED_VALUE.equals(apConfig.getAdapterState());
        mLog.i(IS_FORBIDDEN_CONFIG, result);
        return result;
    }

    @Override
    public void turnOnWireless(@Nullable IConnectionManagementServiceCallback callback) {
        mLog.m(TURN_ON_WIRELESS, callback);

        List<String> staConfig = mContext.getWirelessConfig(CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY);
        List<String> apConfig = mContext.getWirelessConfig(CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY);

        LocalCmsCallback cb =
                result ->
                        mLog.i(
                                TURN_ON_WIRELESS,
                                "CB was notified "
                                        + result
                                        + ", status: "
                                        + CmsUtils.safeOnFinish(callback, result));
        updateWifiApSta(staConfig, apConfig, cb);
    }

    private void updateStaState(@NonNull WirelessModeConfig config, @Nullable LocalCmsCallback cb) {
        mLog.m(UPDATE_STA_STATE, config, cb);
        String sysPropState = config.getPropState();
        String adapterState = config.getAdapterState();
        CmsUtils.updateSystemProperty(mContext, PERSIST_VENDOR_STA_ALLOWED, sysPropState);

        if (WirelessModeConfig.ENABLED_VALUE.equals(adapterState)) {
            switchStaWireless(true, cb);
        } else if (WirelessModeConfig.DISABLED_VALUE.equals(adapterState)) {
            switchStaWireless(false, cb);
        } else if (WirelessModeConfig.IGNORE_VALUE.equals(adapterState)) {
            WifiManager manager = mContext.getAndroidService(WifiManager.class);
            if (manager != null) {
                boolean staEnabled = manager.getWifiState() == WifiManager.WIFI_STATE_ENABLED;
                CmsUtils.safeOnFinish(
                        cb, staEnabled ? WIFI_ADAPTER_ENABLED : WIFI_ADAPTER_DISABLED);
            } else {
                mLog.w(UPDATE_STA_STATE, "WifiManager is null");
            }
            mLog.i(UPDATE_STA_STATE, "no STA adapter state update required");
        } else {
            CmsUtils.safeOnFinish(cb, WIFI_ACTION_ERROR);
            mLog.e(UPDATE_STA_STATE, "Invalid wireless mode config, STA: " + config);
        }
    }

    public void updateApState(@NonNull WirelessModeConfig config, @Nullable LocalCmsCallback cb) {
        mLog.m(UPDATE_AP_STATE, config, cb);
        Objects.requireNonNull(config);
        String sysPropState = config.getPropState();
        String adapterState = config.getAdapterState();
        CmsUtils.updateSystemProperty(mContext, PERSIST_VENDOR_AP_ALLOWED, sysPropState);

        if (WirelessModeConfig.ENABLED_VALUE.equals(adapterState)) {
            switchApMode(cb, true);
        } else if (WirelessModeConfig.DISABLED_VALUE.equals(adapterState)) {
            switchApMode(cb, false);
        } else if (WirelessModeConfig.IGNORE_VALUE.equals(adapterState)) {
            notifyCurrentApState(cb);
            mLog.i(UPDATE_AP_STATE, "no AP adapter state update required");
        } else {
            CmsUtils.safeOnFinish(cb, WIFI_AP_ACTION_ERROR);
            mLog.e(UPDATE_AP_STATE, "Invalid wireless mode config, AP: " + config);
        }
    }

    private void notifyCurrentApState(@Nullable LocalCmsCallback cb) {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        if (manager != null) {
            boolean apEnabled = manager.getWifiApState() == WifiManager.WIFI_AP_STATE_ENABLED;
            CmsUtils.safeOnFinish(cb, apEnabled ? WIFI_AP_ENABLED : WIFI_AP_DISABLED);
        } else {
            mLog.w(UPDATE_AP_STATE, "WifiManager is null");
        }
    }

    @Override
    public void updateWifiApSta(
            @NonNull List<String> staPropList,
            @NonNull List<String> apPropList,
            @Nullable LocalCmsCallback cb) {
        mLog.m(UPDATE_WIFI_AP_STA, staPropList, apPropList, cb);
        Objects.requireNonNull(staPropList);
        Objects.requireNonNull(apPropList);

        WirelessModeConfig staConfig = WirelessModeConfigBuilder.getWirelessModeConfig(staPropList);
        WirelessModeConfig apConfig = WirelessModeConfigBuilder.getWirelessModeConfig(apPropList);

        if (isForbiddenConfig(staConfig, apConfig)) {
            LocalCmsCallback apErrCb =
                    result ->
                            mLog.e(
                                    UPDATE_WIFI_AP_STA,
                                    "Wifi AP was disabled due to config error"
                                            + ", AP status: "
                                            + CmsUtils.safeOnFinish(cb, WIFI_AP_ACTION_ERROR));
            mWifiSwitcher.switchApMode(false, apErrCb);

            ISwitchCallback staErrCb =
                    status ->
                            mLog.e(
                                    UPDATE_WIFI_AP_STA,
                                    "Wifi STA was disabled due to config error"
                                            + ", STA status: "
                                            + CmsUtils.safeOnFinish(cb, WIFI_ACTION_ERROR));
            mStaSwitcherQueue.switchAdapter(staErrCb, false);
        } else {
            updateStaState(staConfig, cb);
            updateApState(apConfig, cb);
        }
    }

    private void switchStaWireless(
            boolean enable, @Nullable IConnectionManagementServiceCallback cb) {
        mLog.m(SWITCH_STA_WIRELESS, enable, cb);
        ISwitchCallback switchCallback =
                status -> {
                    switch (status) {
                        case SWITCH_STATE_ENABLED:
                            CmsUtils.safeOnFinish(cb, WIFI_ADAPTER_ENABLED);
                            break;
                        case SWITCH_STATE_DISABLED:
                            CmsUtils.safeOnFinish(cb, WIFI_ADAPTER_DISABLED);
                            break;
                        case SWITCH_STATE_SKIPPED:
                            CmsUtils.safeOnFinish(cb, WIFI_ACTION_SKIPPED);
                            break;
                        default:
                            CmsUtils.safeOnFinish(cb, WIFI_ACTION_ERROR);
                    }
                };
        mStaSwitcherQueue.switchAdapter(switchCallback, enable);
    }

    @Override
    public void turnOffWireless(@Nullable IConnectionManagementServiceCallback callback) {
        mLog.m(TURN_OFF_WIRELESS2, callback);

        LocalCmsCallback cb =
                result ->
                        mLog.i(
                                TURN_OFF_WIRELESS2,
                                "CB was notified "
                                        + result
                                        + ", status: "
                                        + CmsUtils.safeOnFinish(callback, result));

        List<String> staConf = mContext.getWirelessConfig(CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY);
        List<String> apConf = mContext.getWirelessConfig(CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY);
        updateWifiApSta(staConf, apConf, cb);
    }

    @Override
    public void suspendWireless(
            int suspendNum, @Nullable IConnectionManagementServiceCallback callback) {
        mLog.m(SUSPEND_WIRELESS2, suspendNum, callback);
        saveWifiApConfiguration(suspendNum);
        saveWifiStaConfiguration(suspendNum);

        WirelessModeInfo info = new WirelessModeInfo();
        info.setEnabled(MODE_NONE.getMask());
        info.setPermissions(MODE_NONE.getMask());

        turnOffWireless(callback);
    }

    @Override
    public void restoreWireless(
            int suspendNum, @Nullable IConnectionManagementServiceCallback stateResolver) {
        int enabled = 0;
        mLog.m(RESTORE_WIRELESS, suspendNum, stateResolver);
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        if (manager != null) {
            boolean savedWifiApState = getSavedWifiApState(suspendNum);
            boolean savedWifiStaState = getSavedWifiStaState(suspendNum);
            if (savedWifiApState
                    && (manager.getWifiApState() == WifiManager.WIFI_AP_STATE_DISABLED)) {
                String wifiApStringForBackup = getSavedWifiApStringForBackup(suspendNum);
                mContext.getProperties()
                        .setProperty(USE_CUSTOM_AP_CONFIG_KEY, wifiApStringForBackup);
                enabled |= MODE_WIFI_AP.getMask();
            }
            if (savedWifiStaState && (manager.getWifiState() == WifiManager.WIFI_STATE_DISABLED)) {
                enabled |= WirelessMode.MODE_WIFI_STA.getMask();
            }
            turnWirelessByWirelessMode(enabled, enabled, stateResolver);
        } else {
            mLog.w(RESTORE_WIRELESS, "WifiManager is null");
        }
    }

    @Override
    public void setCountryCode() {
        mLog.i(SET_COUNTRY_CODE, "setCountryCode starts");
        CountryCodeRecord currentCountryCode = getCountryCodeRecord();

        String countryCode = null;
        if (currentCountryCode != null) {
            countryCode = currentCountryCode.getISO();
            if (!TextUtils.isEmpty(countryCode)) {
                mContext.setSystemProperty(WIFI_COUNTRY_CODE, countryCode);
            }

            WifiManager wifiManager = mContext.getAndroidService(WifiManager.class);
            if (wifiManager != null) {
                wifiManager.setCountryCode(countryCode);
            }
        }
        mLog.i(SET_COUNTRY_CODE, "Country code: " + countryCode);
    }

    @Nullable
    private CountryCodeRecord getCountryCodeRecordFromOriginalTable(byte code) {
        mLog.m(GET_COUNTRY_CODE_RECORD_FROM_ORIGINAL_TABLE);
        CountryCodeRecord result = null;
        try {
            result = mContext.getOriginalCountryCodeTable().readRecord(code);
        } catch (IOException | TableValidationException e) {
            mLog.w(GET_COUNTRY_CODE_RECORD_FROM_ORIGINAL_TABLE, e);
        }
        mLog.i(GET_COUNTRY_CODE_RECORD_FROM_ORIGINAL_TABLE, result);
        return result;
    }

    @Override
    @Nullable
    public CountryCodeRecord getCountryCodeRecord() {
        mLog.m(GET_COUNTRY_CODE_RECORD);
        if (mCountryCodeRecord == null) {
            byte code = mContext.getMelcoService(IVehicleInfoProvider.class).getCountryCode();
            if (Boolean.parseBoolean(mContext.getSystemProperty(FW_TESTMODE))) {
                mLog.i(GET_COUNTRY_CODE_RECORD, "read CountryCodeRecord from dealer table");
                mCountryCodeRecord = readCountryCodeRecord(code);
            } else {
                mLog.i(GET_COUNTRY_CODE_RECORD, "dealer mode is restricted for device ie");
                mCountryCodeRecord = getCountryCodeRecordFromOriginalTable(code);
            }
        }
        mLog.i(GET_COUNTRY_CODE_RECORD, "Country record: " + mCountryCodeRecord);
        return mCountryCodeRecord;
    }

    @Override
    public void resetCountryCodeRecord() {
        mCountryCodeRecord = null;
    }

    @Override
    public void setVendorElements() {
        CountryCodeRecord record = getCountryCodeRecord();
        if (record != null) {
            DeviceIeBuilder device = new DeviceIeBuilder(record);
            addVenSysProp(device.getHexString());
        } else {
            mLog.w(SET_VENDOR_ELEMENTS, "CCrecord is null!");
        }
    }

    @Override
    public boolean switchWifiMode(@NonNull WirelessModeInfo info) {
        mLog.m(SWITCH_WIFI_MODE1, info);
        boolean result = false;
        try {
            result = waitSwitchWifiMode(Objects.requireNonNull(info));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return result;
    }

    private boolean waitSwitchWifiMode(@NonNull WirelessModeInfo info) throws InterruptedException {
        final AtomicBoolean result = new AtomicBoolean(true);
        mLog.m(WAIT_SWITCH_WIFI_MODE, info);

        mWaitSwitchWifiModeLock.acquire(WAIT_PERMITS);
        mLog.i(WAIT_SWITCH_WIFI_MODE, "wait perm: " + WAIT_PERMITS);

        LocalCmsCallback cb =
                status -> {
                    int permit = 1;
                    boolean error = status == WIFI_AP_ACTION_ERROR || status == WIFI_ACTION_ERROR;
                    if (error) {
                        result.set(false);
                        permit = WAIT_PERMITS;
                    }
                    mLog.i(WAIT_SWITCH_WIFI_MODE, "st: " + status + ", perm: " + permit);
                    mWaitSwitchWifiModeLock.release(permit);
                };
        asyncSwitchWifiMode(info, cb);

        int waitTimeout =
                mContext.getSharedPreferences()
                        .getInt(WIFI_SWITCH_TIMEOUT, WAIT_ENABLING_ADAPTER_IN_MS);
        if (!mWaitSwitchWifiModeLock.tryAcquire(WAIT_PERMITS, waitTimeout, TimeUnit.MILLISECONDS)) {
            mLog.w(WAIT_SWITCH_WIFI_MODE, "acquire timeout");
            result.set(false);
        }
        mWaitSwitchWifiModeLock.release(WAIT_PERMITS);
        return result.get();
    }

    @Override
    @NonNull
    public WirelessModeInfo getWirelessMode() {
        WirelessModeInfo result = new WirelessModeInfo();
        WifiManager wifiManager = mContext.getAndroidService(WifiManager.class);
        if (wifiManager != null) {
            int enabled = MODE_NONE.getMask();
            int persist = MODE_NONE.getMask();

            if (wifiManager.getWifiApState() == WifiManager.WIFI_AP_STATE_ENABLED) {
                enabled |= MODE_WIFI_AP.getMask();
            }
            if (wifiManager.getWifiState() == WifiManager.WIFI_STATE_ENABLED) {
                enabled |= WirelessMode.MODE_WIFI_STA.getMask();
            }
            if (Boolean.parseBoolean(mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED))) {
                persist |= MODE_WIFI_AP.getMask();
            }
            if (Boolean.parseBoolean(mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED))) {
                persist |= WirelessMode.MODE_WIFI_STA.getMask();
            }

            result.setEnabled(enabled);
            result.setPermissions(persist);
        }

        mLog.i(GET_WIRELESS_MODE, result);
        return result;
    }

    @Override
    @NonNull
    public WifiConfiguration getWifiApConfig() {
        mLog.m(GET_WIFI_AP_CONFIG);
        int channel = 0;
        ICmsdClient cmsdClient = mContext.getLocalService(ICmsdClient.class);
        String interfaceName = getApInterfaceName();
        if (!interfaceName.isEmpty()) {
            channel = cmsdClient.getApCurrentChannel(interfaceName);
        }
        WifiManager wifiManager = mContext.getAndroidService(WifiManager.class);
        if (wifiManager == null) {
            mLog.e(GET_WIFI_AP_CONFIG, "WifiManage is null!");
            throw new IllegalArgumentException("WifiManager is null!");
        }

        WifiConfiguration config = wifiManager.getWifiApConfiguration();

        if (channel != 0) {
            config.apChannel = channel;
        }
        mLog.i(
                GET_WIFI_AP_CONFIG,
                "ID:" + config.SSID + ", band:" + config.apBand + "ch:" + config.apChannel);
        return config;
    }

    @Override
    public void clearVendorElements() {
        int size =
                CmsUtils.getIntegerFromString(
                        mContext.getSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE), -1);
        delVenSysProp(size);
    }

    public void addVenSysProp(@NonNull String hexData) {
        int size = ((int) Math.ceil((double) hexData.length() / SystemProperties.PROP_VALUE_MAX));
        mContext.setSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE, String.valueOf(size));
        for (int i = 0; i < size; i++) {
            String value = hexData;
            if (hexData.length() > SystemProperties.PROP_VALUE_MAX) {
                value = hexData.substring(0, SystemProperties.PROP_VALUE_MAX);
                hexData = hexData.substring(SystemProperties.PROP_VALUE_MAX);
            }
            mContext.setSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD + i, value);
        }
        mContext.setSystemProperty(VENDOR_ELEMENTS_RSN, VENDOR_ELEMENTS_RSN_VALUE);
    }

    public void delVenSysProp(int size) {
        while (size >= 0) {
            size--;
            mContext.setSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD + size, null);
        }
        mContext.setSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE, null);
        mContext.setSystemProperty(VENDOR_ELEMENTS_RSN, null);
    }

    @Override
    public void onRegisterEventListener(@NonNull IEventReceiver r) {
        mLog.m(ON_REGISTER_EVENT_LISTENER);
        r.registerListener(mWifiSwitcher);
        r.registerListener(mHotspotSwitcher);
        r.registerListener(mWifiEventListener);
    }

    private void turnWirelessByWirelessMode(
            int enabled, int permissions, @Nullable IConnectionManagementServiceCallback cb) {
        WirelessModeInfo info = new WirelessModeInfo();
        info.setEnabled(enabled);
        info.setPermissions(permissions);

        asyncSwitchWifiMode(info, cb);
    }

    @Override
    @NonNull
    public int[] getSupportedWiFiChannels(int wifiMode, boolean fcaChannelNotSystem) {
        mLog.m(GET_SUPPORTED_WI_FI_CHANNELS, wifiMode, fcaChannelNotSystem);
        int[] result;
        if (fcaChannelNotSystem) {
            result =
                    ofNullable(this.getCountryCodeRecord())
                            .map(record -> record.getModeBand(wifiMode))
                            .filter(mode -> mode != MODE_NOT_SUPPORTED)
                            .map(mode -> new int[] {mode})
                            .orElse(new int[0]);
        } else {
            String interfaceName = getApInterfaceName();
            if (interfaceName.equals("")) {
                result = new int[0];
            } else {
                result =
                        mContext.getLocalService(ICmsdClient.class).getApChannelList(interfaceName);
            }
        }
        mLog.i(GET_SUPPORTED_WI_FI_CHANNELS, Arrays.toString(result));
        return result;
    }

    @Override
    public void waitWlanDrvStateStarted() {
        mWifiSwitcher.waitWlanDrvStateStarted();
    }

    @Override
    public boolean startWirelessLocalHotspot(@NonNull WifiConfiguration configuration) {
        mLog.m(START_WIRELESS_LOCAL_HOTSPOT, configuration);
        return mHotspotSwitcher.start(configuration);
    }

    @Override
    public boolean stopWirelessLocalHotspot() {
        mLog.m(STOP_WIRELESS_LOCAL_HOTSPOT);
        boolean result = mHotspotSwitcher.stop();
        mLog.i(STOP_WIRELESS_LOCAL_HOTSPOT, Boolean.toString(result));
        return result;
    }

    @Override
    public int getSupportedWirelessModesList() {
        CountryCodeRecord countryRecord =
                mContext.getLocalService(IWifiManager.class).getCountryCodeRecord();

        int modes =
                countryRecord != null
                        ? countryRecord.getAvailableModes()
                        : Constants.WifiModes.WIFI_MODE_NONE;

        mLog.i(GET_SUPPORTED_WIRELESS_MODES_LIST, modes);
        return modes;
    }

    @Override
    public int setupWifiApWithMode(int band, @NonNull String cap) {
        mLog.m(SETUP_WIFI_AP_WITH_MODE, band, cap);
        int result;
        Objects.requireNonNull(cap);
        if (mAlexaController.isDeviceWithWirelessCpAaCapExist()) {
            if (mAlexaController.isWiredProjectionModeInactive()) {
                mRequestHandler.post(() -> setupWifiApInternal(band, cap));
                result = Constants.SUCCESS_STATUS;
            } else {
                result = REJECT_AP_ON_DURING_WIRED_PROJECTION;
            }
        } else {
            result = REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY;
        }
        mLog.i(SETUP_WIFI_AP_WITH_MODE, result);
        return result;
    }

    private void setupWifiApInternal(int band, @NonNull String cap) {
        mLog.m(SETUP_WIFI_AP_INTERNAL, band, cap);
        mHotspotSwitcher.setupWifiApInternal(band, cap);
    }

    @Override
    public void resetWifiPasswordForProjectionInternal(
            @Nullable IConnectionManagementServiceCallback cb) {
        mHotspotSwitcher.resetWifiPasswordForProjectionInternal(cb);
    }

    @Override
    public void requestSwitchWifiAdapters(
            @NonNull WifiModeInfo wifiModeInfo, @Nullable IWifiModeCallback iWifiModeCallback) {
        mLog.i(REQUEST_SWITCH_WIFI_ADAPTERS, "info: " + wifiModeInfo + "cb: " + iWifiModeCallback);
        setupPermissionProps(wifiModeInfo);
        WifiModeCbWrapper wifiCb = new WifiModeCbWrapper(iWifiModeCallback);

        ISwitchCallback staCb = wifiCb::onStaStateChanged;
        LocalCmsCallback apCb = wifiCb::onApStateChanged;

        boolean staAction = (wifiModeInfo.getAdaptersMask() & WifiModeInfo.FLAG_WIFI_STA) != 0;
        if (staAction) {
            boolean state = (wifiModeInfo.getAdaptersStates() & WifiModeInfo.FLAG_WIFI_STA) != 0;
            mStaSwitcherQueue.switchAdapter(staCb, state);
        }

        boolean apAction = (wifiModeInfo.getAdaptersMask() & WifiModeInfo.FLAG_WIFI_AP) != 0;
        if (apAction) {
            boolean state = (wifiModeInfo.getAdaptersStates() & WifiModeInfo.FLAG_WIFI_AP) != 0;
            switchApMode(apCb, state);
        }
    }

    private void switchApMode(@Nullable LocalCmsCallback cb, boolean state) {
        mLog.i(SWITCH_AP_MODE, "cb: " + cb + "state: " + state);
        if (state) {
            if (mAlexaController.isDeviceWithWirelessCpAaCapExist()) {
                if (mAlexaController.isWiredProjectionModeInactive()) {
                    mWifiSwitcher.switchApMode(true, cb);
                } else {
                    CmsUtils.safeOnFinish(cb, REJECT_AP_ON_DURING_WIRED_PROJECTION);
                }
            } else {
                CmsUtils.safeOnFinish(cb, REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY);
            }
        } else {
            mWifiSwitcher.switchApMode(false, cb);
        }
    }

    private void asyncSwitchWifiMode(
            @NonNull WirelessModeInfo info, @Nullable IConnectionManagementServiceCallback cb) {
        setupPermissionProps(info.getPermissions());
        switchWifiMode(info, cb);
    }

    private void switchWifiMode(
            @NonNull WirelessModeInfo info, @Nullable IConnectionManagementServiceCallback cb) {
        int perm = info.getPermissions();
        int enable = info.getEnabled();
        int wifiEnable = enable & WirelessMode.MODE_WIFI_ALL.getMask() & perm;
        List<WirelessMode> modes = WirelessMode.getModes(wifiEnable);

        switchApMode(status -> CmsUtils.safeOnFinish(cb, status), modes.contains(MODE_WIFI_AP));
        mWifiSwitcher.switchStaMode(modes.contains(MODE_WIFI_STA), cb);
    }

    @Nullable
    private CountryCodeRecord readCountryCodeRecord(byte id) {
        mLog.m(READ_COUNTRY_CODE_RECORD, id);
        CountryCodeRecord result = null;
        try {
            result = mContext.getLocalService(CountryCodeTableProvider.class).readRecord(id);
        } catch (IOException | TableValidationException e) {
            mLog.w(READ_TABLE, "CC load error: " + e);
        }
        mLog.i(READ_COUNTRY_CODE_RECORD, result);
        return result;
    }

    private void setupPermissionProps(int wifiPermissions) {
        List<WirelessMode> permissions = WirelessMode.getModes(wifiPermissions);

        boolean staAllowed = permissions.contains(WirelessMode.MODE_WIFI_STA);
        mContext.setSystemProperty(PERSIST_VENDOR_STA_ALLOWED, Boolean.toString(staAllowed));

        boolean apAllowed = permissions.contains(MODE_WIFI_AP);
        mContext.setSystemProperty(PERSIST_VENDOR_AP_ALLOWED, Boolean.toString(apAllowed));
    }

    private void setupPermissionProps(@NonNull WifiModeInfo info) {
        boolean staPermMask = (info.getPermissionsMask() & WifiModeInfo.FLAG_WIFI_STA) != 0;
        boolean staPermState = (info.getPermissionsStates() & WifiModeInfo.FLAG_WIFI_STA) != 0;
        boolean apPermMask = (info.getPermissionsMask() & WifiModeInfo.FLAG_WIFI_AP) != 0;
        boolean apPermState = (info.getPermissionsStates() & WifiModeInfo.FLAG_WIFI_AP) != 0;

        if (staPermMask) {
            mContext.setSystemProperty(PERSIST_VENDOR_STA_ALLOWED, Boolean.toString(staPermState));
        }
        if (apPermMask) {
            mContext.setSystemProperty(PERSIST_VENDOR_AP_ALLOWED, Boolean.toString(apPermState));
        }
    }

    private void setupStaPermissionProps(@NonNull WifiModeInfo info) {
        boolean staPermMask = (info.getPermissionsMask() & WifiModeInfo.FLAG_WIFI_STA) != 0;
        boolean staPermState = (info.getPermissionsStates() & WifiModeInfo.FLAG_WIFI_STA) != 0;

        if (staPermMask) {
            mContext.setSystemProperty(PERSIST_VENDOR_STA_ALLOWED, Boolean.toString(staPermState));
        }
    }

    @Override
    @NonNull
    public LocalHotspotSwitcherState getState() {
        return mHotspotSwitcher.getState();
    }

    @Override
    @NonNull
    public String getApInterfaceName() {
        mLog.m(GET_AP_INTERFACE_NAME);
        String result = "wlan1";
        mLog.i(GET_AP_INTERFACE_NAME, result);
        return result;
    }

    /** Request a scan for access points. */
    @Override
    public boolean startScan() {
        mLog.m(START_SCAN);
        boolean result =
                Optional.ofNullable(mContext.getAndroidService(WifiManager.class))
                        .map(WifiManager::startScan)
                        .orElse(false);
        mLog.i(START_SCAN, result);
        return result;
    }

    /** Return a list of all the networks configured for the current foreground user. */
    @Override
    public List<WifiConfiguration> getConfiguredNetworks() {
        mLog.m(GET_CONFIGURED_NETWORKS);
        List<WifiConfiguration> result =
                Optional.ofNullable(mContext.getAndroidService(WifiManager.class))
                        .map(WifiManager::getConfiguredNetworks)
                        .orElse(new ArrayList<>());
        mLog.i(GET_CONFIGURED_NETWORKS, result);
        return result;
    }

    /** Return the list of configured networks with real preSharedKey */
    public List<WifiConfiguration> getPrivilegedConfiguredNetworks() {
        mLog.m(GET_PRIVILEGED_CONFIGURED_NETWORKS);
        List<WifiConfiguration> result =
                Optional.ofNullable(mContext.getAndroidService(WifiManager.class))
                        .map(WifiManager::getPrivilegedConfiguredNetworks)
                        .orElse(new ArrayList<>());
        mLog.i(GET_PRIVILEGED_CONFIGURED_NETWORKS, result);
        return result;
    }

    /** Return dynamic information about the current Wi-Fi connection, if any is active. */
    @Override
    public WifiInfo getConnectionInfo() {
        mLog.m(GET_CONNECTION_INFO);
        WifiInfo result =
                Optional.ofNullable(mContext.getAndroidService(WifiManager.class))
                        .map(WifiManager::getConnectionInfo)
                        .orElse(new WifiInfo());
        mLog.i(GET_CONNECTION_INFO, result);
        return result;
    }

    /** Return the results of the latest access point scan. */
    @Override
    public List<ScanResult> getScanResults() {
        mLog.m(GET_SCAN_RESULTS);
        List<ScanResult> result =
                Optional.ofNullable(mContext.getAndroidService(WifiManager.class))
                        .map(WifiManager::getScanResults)
                        .orElse(new ArrayList<>());
        mLog.i(GET_SCAN_RESULTS, result);
        return result;
    }

    /**
     * Delete the network from the list of configured networks for the foreground user.
     *
     * @param netId is the network Id.
     * @param listener for callbacks on success or failure. Can be null.
     */
    @Override
    public void forget(int netId, @Nullable IActionListener listener) {
        mLog.m(FORGET, netId, listener == null ? "null" : listener.hashCode());

        ActionListener actionListener =
                new ActionListener() {
                    @Override
                    public void onSuccess() {
                        try {
                            if (listener != null) {
                                listener.onSuccess();
                            }
                        } catch (RemoteException e) {
                            mLog.m(FORGET, "OnSuccess. RemoteException: " + e.getMessage());
                        }
                    }

                    @Override
                    public void onFailure(int i) {
                        try {
                            if (listener != null) {
                                listener.onFailure(i);
                            }
                        } catch (RemoteException e) {
                            mLog.m(FORGET, "OnFailure. RemoteException: " + e.getMessage());
                        }
                    }
                };

        Optional.ofNullable(mContext.getAndroidService(WifiManager.class))
                .ifPresent(manager -> manager.forget(netId, actionListener));
    }
}
