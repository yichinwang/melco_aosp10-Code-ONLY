/**
 * @file       EngModeDataSource.java
 * @brief      EngModeDataSource contains all the data related to engineering mode.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.data;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.BT_NO_CONNECTED_DEVICE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.BT_NO_PAIRED_CONNECTED_DEVICE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.BT_NO_PAIRED_DEVICE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.DEFAULT_DISABLE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.DEFAULT_ENABLE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.ENGMODE_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.HEADER_BT_CONNECTED_DEVICE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.HEADER_BT_PAIRED_DEVICE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Activity;
import android.app.ActivityManager;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.net.wifi.p2p.WifiP2pManager;
import android.os.Build;
import android.os.Handler;
import android.util.Log;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModePropertyKindType;
import com.mitsubishielectric.ahu.app.engmode.common.components.LocationTracker;
import com.mitsubishielectric.ahu.app.engmode.common.components.UsbBroadcastManager;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
import com.mitsubishielectric.ahu.app.engmode.data.fotasettingmanager.FotaSettingManager;
import com.mitsubishielectric.ahu.app.engmode.data.navinfo.NavInfoManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.BtServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.DeviceMirrorInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeAppListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.IEngModeData;
import com.mitsubishielectric.ahu.app.engmode.domain.model.IEngModeModelNotify;
import com.mitsubishielectric.ahu.app.engmode.domain.model.RadioServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.ThemeManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.logdog.LogDogServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.siriusxm.SiriusxmServiceInterfaceManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.hmi.SystemProperties;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ModuleVersionInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.thememanager.MeaaTheme;

import com.android.internal.app.LocalePicker;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * @brief EngModeDataSource contains all the data related to engineering mode.
 */
public class EngModeDataSource implements IEngModeData {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility  sLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);

    /**
     * Instance of EngModeDataSource class.
     */
    private static EngModeDataSource sInstance = null;

    /**
     * List object of EngModeListItem for main list
     */
    private List<EngModeListItem> mEngModeLists;

    /**
     * List object of EngModeListItem for detail list
     */
    private List<EngModeListItem> mEngModeDetailsList;

    /**
     * Instance of EngModePropertyKindType.
     */
    private EngModePropertyKindType mEngModePropertyKindType = new EngModePropertyKindType();

    /**
     * Member variable to hold the instance of SiriusxmServiceInterfaceManager.
     */
    private  SiriusxmServiceInterfaceManager mSiriusxmServiceInterfaceManager;

    /**
     * Member variable to hold the instance of RadioServiceInterfaceManager.
     */
    private  RadioServiceInterfaceManager mRadioServiceInterfaceManager;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Member variable to hold the instance of NavInfoManager.
     */
    private NavInfoManager mNavInfoManager;


    /**
     * Variables to hold AM/FM Tuner Data.
     */
    private String mCurrentConfiguredRegion;

    /**
     * Variables to hold ThemeManager instance.
     */
    private  ThemeManager mThemeManager;

    /**
     * Variables to hold Wifi Information.
     */
    private String mWifiConnectionStatus;
    private String mBtFriendlyName;
    private String mBtMacAddressName;
    private String mSsid;
    private String mIpAddress;
    private String mWifiMacAddress;
    private String mNetworkPass;
    private String mNumberOfConnectedDevices;
    private String mWifiSignalStrength;
    private String mWifiRssi;
    private String mWifiMode;


    /**
     * Member variable to hold the proxi value of SDAR Presence
     */
    private VCByte mSdarPresence = new VCByte();

    /**
     * Member variable to hold the proxi value of DAB PRESENCE
     */
    private VCByte mDabPresence = new VCByte();

    /**
     * Member variable to hold the proxi value of NAV PRESENCE
     */
    private VCByte mNavPresence = new VCByte();

    private String mSdarProxyValue = "SDAR_PROXY_VALUE : ";

    private String mDabProxyValue = "DAB_PROXY_VALUE : ";

    private Map<Integer, String> mSdarValues;


    /**
     * @brief Constructor for EngModeDataSource class.
     */
    public EngModeDataSource() {
        TraceLog.entryLog();
        mEngModeLists = new ArrayList<>();
        mEngModeDetailsList = new ArrayList<>();
        mSiriusxmServiceInterfaceManager = SiriusxmServiceInterfaceManager.getInstance();
        mRadioServiceInterfaceManager =  RadioServiceInterfaceManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mNavInfoManager = NavInfoManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Get instance of EngModeDataSource Stub
     * @return EngModeDataSource instance
     */
    public static EngModeDataSource getInstance() {
        TraceLog.entryLog();
        EngModeDataSource localInstance = sInstance;
        if (localInstance == null) {
            synchronized (EngModeDataSource.class) {
                localInstance = sInstance;
                if (localInstance == null) {
                    sInstance = localInstance = new EngModeDataSource();
                }
            }
        } else {
            sLogerInstance.debug(EngModeLogIds
                    .ENG_MODE_DATA_SOURCE_GET_INSTANCE_LOCAL_INSTANCE_NOTNULL);
        }
        TraceLog.exitLog();
        return localInstance;
    }

    /**
     * @brief Method to get eng_mode main list.
     * @return EngModeListItem: Array List.
     */
    @Override
    public List<EngModeListItem> getEngModeMainList() {
        TraceLog.entryLog();
        if (mEngModeLists.isEmpty()) {

            EngModeListItem systemInformation =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                            0,  "", 0);
            mEngModeLists.add(systemInformation);
            EngModeListItem systemStatus =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS,
                            0, "", 0);
            mEngModeLists.add(systemStatus);
            EngModeListItem systemSettings =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS,
                            0, "", 0);
            mEngModeLists.add(systemSettings);
            EngModeListItem radioStatus =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                            0, "", 0);
            mEngModeLists.add(radioStatus);
            EngModeListItem navigationGnssInformation =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION,
                            0, "", 0);
            mEngModeLists.add(navigationGnssInformation);
            EngModeListItem usbInformation =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.USB_INFORMATION,
                            0, "", 0);
            mEngModeLists.add(usbInformation);
            EngModeListItem btDevices =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.BT_DEVICES,
                            0, "", 0);
            mEngModeLists.add(btDevices);
            EngModeListItem wifiAntennaStatus =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.WIFI_ANTENNA_STATUS,
                            0, "", 0);
            mEngModeLists.add(wifiAntennaStatus);
            EngModeListItem wifiParameters =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                            0, "", 0);
            mEngModeLists.add(wifiParameters);
            EngModeListItem microphoneStatus =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.MICROPHONE_STATUS,
                            0, "", 0);
            mEngModeLists.add(microphoneStatus);
            EngModeListItem speakerStatus =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS,
                            0, "", 0);
            mEngModeLists.add(speakerStatus);
            EngModeListItem projectionModeStatus =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.PROJECTION_MODE_STATUS,
                            0, "", 0);
            mEngModeLists.add(projectionModeStatus);
            EngModeListItem restoreUserData =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.RESTORE_USER_DATA,
                            0, "", 0);
            mEngModeLists.add(restoreUserData);
            EngModeListItem storeUserData =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.DOWNLOAD_USER_DATA,
                            0, "", 0);
            mEngModeLists.add(storeUserData);
            EngModeListItem supplierSpecific =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                            0, "", 0);
            mEngModeLists.add(supplierSpecific);
            EngModeListItem fotaStatus =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.FOTA_STATUS,
                            0, "", 0);
            mEngModeLists.add(fotaStatus);
            EngModeListItem cameraModeInfo =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.CAMERA_MODE,
                            0, "", 0);
            mEngModeLists.add(cameraModeInfo);
            EngModeListItem settings =
                    new EngModeListItem(EngModeHmiConstants.EngModeMainList.SETTINGS,
                            0, "", 0);
            mEngModeLists.add(settings);
        } else {
            sLogerInstance.debug(EngModeLogIds
                            .ENG_MODE_DATA_SOURCE_GET_ENGMODEMAINLIST_EMGMODELISTITEM_NOTEMPTY);
        }
        TraceLog.exitLog();
        return new ArrayList<>(mEngModeLists);
    }

    /**
     * @brief Method to get eng_mode detail list.
     * @param propertyId : int - engmode propertyId
     * @param context : context of FragmentActivity
     * @return EngModeListItem: Array List.
     */
    @Override
    public List<EngModeListItem> getEngModeDetailList(int propertyId, FragmentActivity context) {
        TraceLog.entryLog();
        mThemeManager = ThemeManager.getInstance(context);
        switch (propertyId) {
            case EngModeHmiConstants.EngModeMainList.MAIN_SETTINGS:
                mEngModeDetailsList = getEngModeMainList();
                break;
            case EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION:
                mEngModeDetailsList = getSystemInformation(context);
                break;
            case EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS:
                mEngModeDetailsList = getSystemStatus();
                break;
            case EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS:
                mEngModeDetailsList = getSystemSettings();
                break;
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS:
                mEngModeDetailsList = getRadioStatus();
                break;
            case EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION:
                mEngModeDetailsList = getNavigationGnssInformation();
                break;
            case EngModeHmiConstants.EngModeMainList.USB_INFORMATION:
                mEngModeDetailsList = getUsbInformation(context);
                break;
            case EngModeHmiConstants.EngModeMainList.WIFI_ANTENNA_STATUS:
                mEngModeDetailsList = getWifiAntennaStatus(context);
                break;
            case EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS:
                mEngModeDetailsList = getWifiInformation(context);
                break;
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES:
                mEngModeDetailsList = getBtDevices();
                break;
            case EngModeHmiConstants.EngModeMainList.FOTA_STATUS:
                mEngModeDetailsList = getFotaStatus();
                break;
            case EngModeHmiConstants.EngModeMainList.MICROPHONE_STATUS:
                mEngModeDetailsList = getMicrophoneStatus();
                break;
            case EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS:
                mEngModeDetailsList = getSpeakerStatus();
                break;
            case EngModeHmiConstants.EngModeMainList.PROJECTION_MODE_STATUS:
                mEngModeDetailsList = getProjectionModeStatus();
                break;
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC:
                mEngModeDetailsList = getSupplierSpecific();
                break;
            case EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_APPINFO:
                mEngModeDetailsList = getAppsInfoList(context);
                break;
            case EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION:
                mEngModeDetailsList = getRadioPartInformation();
                break;
            case EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS_FLASH_MEMORY_STATUS:
                mEngModeDetailsList = getFlastMemoryStatus(context);
                break;
            case EngModeHmiConstants.EngModeMainList.FLASH_MEMORY_STATUS_FLASH_STATUS_OF_MEMORY:
                mEngModeDetailsList = getMajorPatitionOfMemory();
                break;
            case EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS_DISPLAY_SCREENTEST:
                mEngModeDetailsList = getDisplyscreenTest();
                break;
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS_AMTUNER:
                mEngModeDetailsList = getAmTuner();
                break;
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS_MWTUNER:
                mEngModeDetailsList = getMwTuner();
                break;
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS_FMTUNER:
                mEngModeDetailsList = getFmTuner();
                break;
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_DEBUGPORT:
                mEngModeDetailsList = getDebugPort();
                break;
            case EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_INFORMATION:
                mEngModeDetailsList = getGpsInformation(context);
                break;
            case EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_ANTENNA:
                mEngModeDetailsList = getGpsAntenna(context);
                break;
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_PHONES:
                mEngModeDetailsList = getBtPhoneList();
                break;
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_STREAMING_AUDIO_DEVICES:
                mEngModeDetailsList = getBtAudioStreamingDeviceList();
                break;
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_CONNECTED_DEVICES:
                mEngModeDetailsList = getBtNameAndAddresList();
                break;
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES_RECEIVED_SIGNAL_STRENGTH_FOR_CONNECTED_DEVICES:
                mEngModeDetailsList = getRecievedSignalStrengthForEachConnectedDevice();
                break;
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_USB_CONTROLLER:
                mEngModeDetailsList = getUsbDeviceControllers();
                break;
            case EngModeHmiConstants.EngModeMainList.SETTINGS_VEHICLE_DATA:
                mEngModeDetailsList = getVehicleData();
                break;
            case EngModeHmiConstants.EngModeMainList.SETTINGS_ENGMODE_SETTINGS:
                mEngModeDetailsList = getEngModeSettingsDatas();
                break;
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_THEMES:
                mEngModeDetailsList = getSettingsThemes();
                break;
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE:
                mEngModeDetailsList = getLanguageSettings();
                break;
            case EngModeHmiConstants.EngModeMainList.SETTINGS:
                mEngModeDetailsList = getEngModeSettings();
                break;
            case EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS_DEBUG_PORT:
                mEngModeDetailsList = getSystemSettigsdebugPort();
                break;
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_SYSTEM_RESET:
                mEngModeDetailsList = getSystemReset();
                break;
            case EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_SDAR_INFORMATION:
                mEngModeDetailsList = getSdarInfo();
                break;
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER:
                mEngModeDetailsList = getSdarTuner();
                break;
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER:
                mEngModeDetailsList = getDabTuner();
                break;
            case EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE:
                mEngModeDetailsList = getSdarBitError();
                break;
            case EngModeHmiConstants.EngModeMainList.DAB_BIT_ERROR_RATE:
                mEngModeDetailsList = getDabBitError();
                break;
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_SW_UPDATE_SETTINGS:
                mEngModeDetailsList = getSwUpdateSettings();
                break;
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_FOTA_SETTINGS:
                mEngModeDetailsList = getFotaSettings();
                break;
            case EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_PATH:
                mEngModeDetailsList = getFotaFixNwkPath();
                break;
            case EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY:
                mEngModeDetailsList = getSdarCapability();
                break;
            case EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS:
                mEngModeDetailsList = getSdarX40Parameters();
                break;
            case EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS:
                mEngModeDetailsList = getSdarX28Parameters();
                break;
            case EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS:
                mEngModeDetailsList = getHbTunerStatus();
                break;
            case EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A:
                mEngModeDetailsList = getHbLockStatusA();
                break;
            case EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_B:
                mEngModeDetailsList = getHbLockStatusB();
                break;
            case EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS:
                mEngModeDetailsList = getHbLockStatusO();
                break;
            case EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS:
                mEngModeDetailsList = getLbTunerStatus();
                break;
            case EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS:
                mEngModeDetailsList = getLbLockStatus();
                break;
            case EngModeHmiConstants.EngModeMainList.X28_LB_O_LOCK_STATUS:
                mEngModeDetailsList = getLbLockStatusO();
                break;

            default:
                mEngModeDetailsList = null;
                break;
        }
        TraceLog.exitLog();
        return new ArrayList<>(mEngModeDetailsList);
    }

    /**
     * @brief Method to get Fota Fix network path list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getFotaFixNwkPath() {
        entryLog();
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_NONE,
                EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_PATH,
                FotaSettingManager.getInstance().getNetworkPath(ENetPath.NONE), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_TBM,
                EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_PATH,
                FotaSettingManager.getInstance().getNetworkPath(ENetPath.TBM), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_WIFI,
                EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_PATH,
                FotaSettingManager.getInstance().getNetworkPath(ENetPath.WIFI), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        exitLog();
        return engModeListItemList;
    }

    /**
     * @brief Method to get SW update settings list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getSwUpdateSettings() {
        entryLog();
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SW_UPDATE_AUTO_LOG,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_SW_UPDATE_SETTINGS,
                FotaSettingManager.getInstance().getAutoLog(), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SW_UPDATE_VCPU_UPDATE,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_SW_UPDATE_SETTINGS,
                FotaSettingManager.getInstance().getVcpuUpdate(), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SW_UPDATE_PACKAGE_FORMAT_VER_CHECK,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_SW_UPDATE_SETTINGS,
                FotaSettingManager.getInstance().getPkgFormatVerCheck(), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        exitLog();
        return engModeListItemList;
    }

    /**
     * @brief Method to get Fota settings list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getFotaSettings() {
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_PATH,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_FOTA_SETTINGS,
                "", EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.FOTA_USE_DEV_SERVER,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_FOTA_SETTINGS,
                FotaSettingManager.getInstance().getUseDevServer(), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.FOTA_CONDITION_CHECK,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_FOTA_SETTINGS,
                FotaSettingManager.getInstance().getConditionCheck(), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get SDAR Info list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getSdarInfo() {
        String hardwareVersion;
        String firmwareVersion;
        String radioId;
        int proxiPresenceValue;
        mVehicleCfgManager.getSdarProxiValue(mSdarPresence);
        proxiPresenceValue = mSdarPresence.value;
        sLogerInstance.info(EngModeLogIds.ENG_MODE_SDAR_PROXY_PRESENCE_VALUES, proxiPresenceValue);
        mSdarValues = mSiriusxmServiceInterfaceManager.getSdarValueMap(proxiPresenceValue);
        if (proxiPresenceValue == EngModeHmiConstants.PROXI_PRESENCE
                || proxiPresenceValue == EngModeHmiConstants.PROXI_PRESENCE_2) {
            mSiriusxmServiceInterfaceManager.startEngMode();
            ModuleVersionInfo moduleVersionInfo = mSiriusxmServiceInterfaceManager.getModuleVersionInfo();
            if (moduleVersionInfo != null) {
                hardwareVersion = moduleVersionInfo.getModHwRev();
                firmwareVersion = moduleVersionInfo.getModSwRev();
                sLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_MODULE_SDAR_INFO_VALUES,
                        hardwareVersion + "and" + firmwareVersion);

                if (hardwareVersion == null || hardwareVersion.isEmpty()) {
                    hardwareVersion = ENGMODE_DEFAULT_VALUE;
                }
                if (firmwareVersion == null || firmwareVersion.isEmpty()) {
                    firmwareVersion = ENGMODE_DEFAULT_VALUE;
                }
            } else {
                hardwareVersion = ENGMODE_DEFAULT_VALUE;
                firmwareVersion = ENGMODE_DEFAULT_VALUE;
                sLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_MODULE_VERSION_INFO_INSTANCE_NULL);
            }
            radioId = mSiriusxmServiceInterfaceManager.getRadioId();
        } else {
            hardwareVersion = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
            firmwareVersion = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
            radioId = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
        }
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_HARDWARE_VER_X40,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                hardwareVersion,
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_FIRMWARE_VER_X40,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                firmwareVersion,
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_COP_FIRMWARE_VER_X28,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_COP_FIRMWARE_VER_X28),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_CAP_FIRMWARE_VER_X28,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_CAP_FIRMWARE_VER_X28),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_INFO_AU_TR_DATA,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                radioId, EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get SDAR Tuner list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getSdarTuner() {

        String radioId;
        String emmaVersion;
        int proxiPresenceValue;
        EngModeListItem engModeListItemStrength;
        mVehicleCfgManager.getSdarProxiValue(mSdarPresence);
        proxiPresenceValue = mSdarPresence.value;
        sLogerInstance.info(EngModeLogIds.ENG_MODE_SDAR_PROXY_PRESENCE_VALUES, proxiPresenceValue);
        mSdarValues = mSiriusxmServiceInterfaceManager.getSdarValueMap(proxiPresenceValue);
        if (proxiPresenceValue == EngModeHmiConstants.PROXI_PRESENCE
                || proxiPresenceValue == EngModeHmiConstants.PROXI_PRESENCE_2) {
            mSiriusxmServiceInterfaceManager.startEngMode();
            engModeListItemStrength = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_SIGNAL_STRENGTH,
                    EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                    mSiriusxmServiceInterfaceManager.getSignalStrength(), EngModeHmiConstants.Units.DBUV);
            radioId = mSiriusxmServiceInterfaceManager.getRadioId();
            emmaVersion = mSiriusxmServiceInterfaceManager.getEmmaVersion();
        } else {
            engModeListItemStrength = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_SIGNAL_STRENGTH,
                    EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                    EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE, EngModeHmiConstants.Units.INVALID);
            radioId = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
            emmaVersion = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
        }
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_SIRIUS_XM_RADIO_ID,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                radioId, EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_ANTENNA_CONNECTED_STATUS,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_ANTENNA_CONNECTED_STATUS),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItemList.add(engModeListItemStrength);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                "", EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_MUTE_STATUS,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_MUTE_STATUS),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                "", EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                "", EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_SUBSCRIPTION_STATUS,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_SUBSCRIPTION_STATUS),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_REASON_CODE,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_REASON_CODE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_SUSPEND_YEAR_MONTH_DAY,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_SUSPEND_YEAR_MONTH_DAY),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_EMMA_VERSION,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                emmaVersion, EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get SDAR X40Parameters list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getSdarX40Parameters() {

        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_BAR,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_BAR),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_ANTENNA,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_ANTENNA),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_AIM_1,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_AIM_1),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_AIM_2,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_AIM_2),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_AUDIO_PRESENCE,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_AUDIO_PRESENCE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_SIGNAL_STRENGTH,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_SIGNAL_STRENGTH),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TUNER_STATUS,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TUNER_STATUS),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_A_LOCK_STATUS,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_A_LOCK_STATUS),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_B_LOCK_STATUS,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_B_LOCK_STATUS),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS1,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS1),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS2,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS2),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERT,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERT),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1A,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1B,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2A,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2B,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSW,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSW),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSS,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSS),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RST,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RST),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSSI,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSSI),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TF,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TF),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_RECEIVER_STATE,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_RECEIVER_STATE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1A,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1B,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2A,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2B,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTA,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTA),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTB,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTB),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0A,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1A,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2A,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0B,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1B,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2B,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_MODULE_TYPE_ID_A_B_C,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_MODULE_TYPE_ID_A_B_C),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_MODULE_HW_REV_A_B_C,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_MODULE_HW_REV_A_B_C),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_MODE_SW_REV_MAJOR_MINOR_INC,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_MODE_SW_REV_MAJOR_MINOR_INC),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_SXI_REV_MAJOR_MINOR_INC,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_SXI_REV_MAJOR_MINOR_INC),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_BB_REV_MAJOR_MINOR_INC,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_BB_REV_MAJOR_MINOR_INC),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_H_DED_REV_MAJOR_MINOR_INC,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_H_DED_REV_MAJOR_MINOR_INC),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_RF_REV_MAJOR_MINOR_INC,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_RF_REV_MAJOR_MINOR_INC),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY,
                EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                "",
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        return engModeListItemList;
    }

    /**
     * @brief Method to get SDAR X28Parameters list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getSdarX28Parameters() {

        String radioId;
        int proxiPresenceValue;
        mVehicleCfgManager.getSdarProxiValue(mSdarPresence);
        proxiPresenceValue = mSdarPresence.value;
        sLogerInstance.info(EngModeLogIds.ENG_MODE_SDAR_PROXY_PRESENCE_VALUES, proxiPresenceValue);
        mSdarValues = mSiriusxmServiceInterfaceManager.getSdarValueMap(proxiPresenceValue);
        if (proxiPresenceValue == EngModeHmiConstants.PROXI_PRESENCE
                || proxiPresenceValue == EngModeHmiConstants.PROXI_PRESENCE_2) {
            radioId = mSiriusxmServiceInterfaceManager.getRadioId();
        } else {
            radioId = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
        }

        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_BARS,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_BARS),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_ANTENNA,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_ANTENNA),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_AIM1,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_AIM1),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_AIM2,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_AIM2),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_AUDIO_PRESENCE,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_AUDIO_PRESENCE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL_STRENTH,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL_STRENTH),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                "",
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RFAGC_BACK_OFF,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RFAGC_BACK_OFF),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_IFAGC_BACK_OFF,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_IFAGC_BACK_OFF),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                "",
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
               "",
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                "",
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_REFERENCE_FREQ_OFFSET,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_REFERENCE_FREQ_OFFSET),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_RSSI,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_RSSI),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);


        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_BARS,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_BARS),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_ANTENNA,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_ANTENNA),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_AIM1,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_AIM1),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_AIM2,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_AIM2),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_AUDIO_PRESENCE,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_AUDIO_PRESENCE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL_STRENTH,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL_STRENTH),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
               "",
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_RFAGC_BACK_OFF,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_RFAGC_BACK_OFF),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_IFAGC_BACK_OFF,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_IFAGC_BACK_OFF),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
               "",
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_O_LOCK_STATUS,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                "",
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_1A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_1A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_2A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_2A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_BER_TERR_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_BER_TERR_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_OBER_PIPE_5,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_OBER_PIPE_5),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_1A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_1A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_2A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_2A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_CN_TERR_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_CN_TERR_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_RS_WORD_ERROR_RATE,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_RS_WORD_ERROR_RATE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_RS_CORR_ERROR_RATE,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_RS_CORR_ERROR_RATE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_0,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_0),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_1,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_1),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_2,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_2),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_3,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_3),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_REFERENCE_FREQ_OFFSET,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_REFERENCE_FREQ_OFFSET),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_RSSI,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_RSSI),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_1A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_1A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_2A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_2A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_TERR_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_TERR_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_RADIO_STRING,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                radioId,
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_IVSM_ID,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_IVSM_ID),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_MODULE_ID,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_MODULE_ID),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_TUNER_ID,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_TUNER_ID),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_MODULE_VER,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_MODULE_VER),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_TUNER_VER,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_TUNER_VER),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_C,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_C),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_CAPABILITIES,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_CAPABILITIES),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_PRODUCTION_DATA,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_PRODUCTION_DATA),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_A,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_B,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_C,
                EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_C),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get HB Tuner status list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getHbTunerStatus() {
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_DETECT,
                EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_DETECT),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_OVER,
                EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_OVER),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_UNDER,
                EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_UNDER),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_IF_AGC,
                EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_IF_AGC),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PL_LOCK,
                EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PL_LOCK),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PLUSE_BLOCKER,
                EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PLUSE_BLOCKER),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RF_AGC,
                EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RF_AGC),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RAW_VALUES,
                EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RAW_VALUES),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get LB Tuner status list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getLbTunerStatus() {
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_DETECT,
                EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_DETECT),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_OVER,
                EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_OVER),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_UNDER,
                EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_UNDER),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_IF_AGC,
                EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_IF_AGC),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PL_LOCK,
                EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PL_LOCK),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PLUSE_BLOCKER,
                EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PLUSE_BLOCKER),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RF_AGC,
                EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RF_AGC),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RAW_VALUES,
                EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RAW_VALUES),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get HB Lock status A  list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getHbLockStatusA() {
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_QPSK,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_QPSK),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_QPSK,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_QPSK),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_MCM,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_MCM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_RAW_VALUE,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_RAW_VALUE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get HB Lock status B  list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getHbLockStatusB() {
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_QPSK,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_QPSK),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_QPSK,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_QPSK),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_MCM,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_MCM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_RAW_VALUE,
                EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_RAW_VALUE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get HB Lock status 0 list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getHbLockStatusO() {
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_A,
                EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_A),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_B,
                EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_B),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_A_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_A_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_B_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_B_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_A_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_A_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_B_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_B_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TA_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TA_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TB_TDM,
                EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TB_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_RAW_VALUE,
                EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_RAW_VALUE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get HB Lock status 0 list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getLbLockStatusO() {
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_PIPE,
                EngModeHmiConstants.EngModeMainList.X28_LB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_PIPE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S1_A_TDM,
                EngModeHmiConstants.EngModeMainList.X28_LB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S1_A_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S2_A_TDM,
                EngModeHmiConstants.EngModeMainList.X28_LB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S2_A_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_TA_TDM,
                EngModeHmiConstants.EngModeMainList.X28_LB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_TA_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_RAW_VALUE,
                EngModeHmiConstants.EngModeMainList.X28_LB_O_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_RAW_VALUE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get LB Lock status list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getLbLockStatus() {
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_QPSK,
                EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_QPSK),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_QPSK,
                EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_QPSK),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_TDM,
                EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_TDM,
                EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_MCM,
                EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_MCM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_TDM,
                EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_TDM),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_RAW_VALUE,
                EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_RAW_VALUE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get DAB Tuner list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getDabTuner() {
        int proxiPresenceValue;
        String sId;
        String antennaStatus;
        String decodingStatus;
        EngModeListItem engModeListItemStrength;
        mVehicleCfgManager.getByte(EngModeServiceConstants.VehicleConfigProxy
                .PROXI_DAB_PRESENCE, mDabPresence);
        proxiPresenceValue = mDabPresence.value;
        sLogerInstance.info(EngModeLogIds.ENG_MODE_DAB_PROXY_PRESENCE_VALUES, proxiPresenceValue);

        if (proxiPresenceValue == EngModeHmiConstants.PROXI_PRESENCE) {
            EngModeHmiConstants.setDabTunerReq(true);
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    mRadioServiceInterfaceManager.sendRequestGetSignalQualityDab();
                    mRadioServiceInterfaceManager.sendRequestGetAntennaStatusDab();
                }
            }, EngModeHmiConstants.DAB_TUNER_INFO_REQ_TIME);
            sId = mRadioServiceInterfaceManager.getSid();
            antennaStatus = mRadioServiceInterfaceManager.getAntennaStatus();
            decodingStatus = mRadioServiceInterfaceManager.getDecodingStatus();
            engModeListItemStrength = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.DAB_BAND_3_SIGNAL_STRENGTH,
                    EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER,
                    mRadioServiceInterfaceManager.getLeveldbm(), EngModeHmiConstants.Units.DBUV);
        } else {
            sId = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
            antennaStatus = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
            decodingStatus = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
            engModeListItemStrength = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.DAB_BAND_3_SIGNAL_STRENGTH,
                    EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER,
                    EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE, EngModeHmiConstants.Units.INVALID);
        }
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.DAB_SERVICE_NUMBER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER,
                sId, EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.DAB_BAND_3_ANTENNAS_CONNECTED,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER,
                antennaStatus, EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItemList.add(engModeListItemStrength);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.DAB_BIT_ERROR_RATE,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER,
                "", EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.DAB_MUTE_STATUS,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER,
                decodingStatus, EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        return engModeListItemList;
    }


    /**
     * @brief Method to get SDAR BIT ERROR_RATE list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getSdarBitError() {

        final List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_BERS1,
                EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_BERS1), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_BERS2,
                EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_BERS2), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_BERT,
                EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_BERT), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_OBERS1A,
                EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_OBERS1A), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_OBERS1B,
                EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_OBERS1B), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_OBERS2A,
                EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_OBERS2A), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_OBERS2B,
                EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_OBERS2B), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_OBERTA,
                EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_OBERTA), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_OBERTB,
                EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_OBERTB), EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        return engModeListItemList;
    }

    /**
     * @brief Method to get SDAR capability list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getSdarCapability() {
        final List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_ADV_IR,
                EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_ADV_IR),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXP_SMART_FAVS,
                EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXP_SMART_FAVS),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXTENDED,
                EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXTENDED),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IP_AUTH,
                EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IP_AUTH),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IR,
                EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IP_AUTH),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_RECORDING,
                EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_RECORDING),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_SLAVE,
                EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY,
                mSdarValues.get(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_SLAVE),
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        return engModeListItemList;
    }


    /**
     * @brief Method to get DAB BIT ERROR_RATE list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getDabBitError() {
        final List<EngModeListItem> engModeListItemList = new ArrayList<>();
        int proxiPresenceValue;
        String berSignificant;
        String berExponent;

        mVehicleCfgManager.getByte(EngModeServiceConstants.VehicleConfigProxy
                .PROXI_DAB_PRESENCE, mDabPresence);
        proxiPresenceValue = mDabPresence.value;
        sLogerInstance.info(EngModeLogIds.ENG_MODE_DAB_PROXY_PRESENCE_VALUES, proxiPresenceValue);
        if (proxiPresenceValue == EngModeHmiConstants.PROXI_PRESENCE) {
            berSignificant =  mRadioServiceInterfaceManager.getBerSignificant();
            berExponent =   mRadioServiceInterfaceManager.getBerExponent();
        } else {
            berSignificant = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
            berExponent = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
        }
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.DAB_BER_SIGNIFICANT,
                EngModeHmiConstants.EngModeMainList.DAB_BIT_ERROR_RATE,
                berSignificant, EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.DAB_BER_EXPONENT,
                EngModeHmiConstants.EngModeMainList.DAB_BIT_ERROR_RATE,
                berExponent, EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        return engModeListItemList;
    }


    private List<EngModeListItem> getSystemReset() {
        TraceLog.entryLog();
        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                SiriusxmServiceInterfaceManager.getInstance().getUartConnectionStatusFromService();
            }
        }, 300);
        List<EngModeListItem> engModeListItemList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants.EngModeKindId
                .HU_RESET_START_REQUEST, EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                "", EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_RESET_IVSM_RESET,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC, "",
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_RESET_BASELINE_RESET,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC, "",
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants.EngModeKindId.UART_CONNECTION,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC, "",
                EngModeHmiConstants.Units.INVALID);
        engModeListItemList.add(engModeListItem);
        return engModeListItemList;

    }

    /**
     * @brief Method to get system settings debug port list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getSystemSettigsdebugPort() {
        TraceLog.entryLog();
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_ANDROID_SETTINGS,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        return engModeDetailsList;
    }

    /**
     * @brief Method to get debug port list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getDebugPort() {
        TraceLog.entryLog();
        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                LogDogServiceInterfaceManager.getInstance().getExtLoggingEnabled();
            }
        }, 300);
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.SERIAL_LOG,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                EngModeInterfaceManager.getInstance().getStatus(EngModeServiceInterfaceConstants
                        .EngModeKindId.SERIAL_LOG),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.CYCLIC_LOG,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                EngModeInterfaceManager.getInstance().getStatus(EngModeServiceInterfaceConstants
                        .EngModeKindId.CYCLIC_LOG),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.LOG_CAT,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                EngModeInterfaceManager.getInstance().getStatus(EngModeServiceInterfaceConstants
                        .EngModeKindId.LOG_CAT),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.KMSG,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                EngModeInterfaceManager.getInstance().getStatus(EngModeServiceInterfaceConstants
                        .EngModeKindId.KMSG),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.EXTERNAL_LOGGING,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                LogDogServiceInterfaceManager.getInstance().getExternalLoggindStatus(),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**
     * @brief Method to get GPS information list.
     * @param context : FragmentActivity context
     * @return EngModeListItem : Array List.
     */
    private List<EngModeListItem> getGpsInformation(FragmentActivity context) {
        TraceLog.entryLog();
        LocationTracker.getInstance().getLocation(context);

        DecimalFormat mDecimalFormat = new DecimalFormat("#.00");
        final String longitude = mDecimalFormat.format(LocationTracker.getInstance().getLongitude());
        final String latitude = mDecimalFormat.format(LocationTracker.getInstance().getLatitude());
        final String currentPosition = longitude + " , " + latitude;
        final String currentElevation = mDecimalFormat.format(LocationTracker.getInstance().getLatitude());
        final String mCurrentSpeed = String.valueOf(LocationTracker.getInstance().getSpeed());
        final String numberOfLockedSattelites = LocationTracker.getInstance().getNumberOfLockedSatalites();

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.GPS_INFORMATION_NUMBER_OF_LOCKED_SATELLITES,
                EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION,
                numberOfLockedSattelites, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.GPS_INFORMATION_CURRENT_POSITION,
                EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION,
                currentPosition, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.GPS_INFORMATION_CURRENT_ELEVATION,
                EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION,
                currentElevation, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.GPS_INFORMATION_CURRENT_SPEED,
                EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION,
                mCurrentSpeed, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**
     * @brief Method to get projection status list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getProjectionModeStatus() {
        TraceLog.entryLog();

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.PROJECTION_MODE_STATUS_SW_VERSION,
                EngModeHmiConstants.EngModeMainList.PROJECTION_MODE_STATUS,
                DeviceMirrorInterfaceManager.getInstance().getProjectionModeSwversion(),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.PROJECTION_MODE_STATUS_STATUS,
                EngModeHmiConstants.EngModeMainList.PROJECTION_MODE_STATUS,
                DeviceMirrorInterfaceManager.getInstance().getProjectionModeStatus(),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;
    }


    /**
     * @brief Method to get speaker status list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getSpeakerStatus() {
        TraceLog.entryLog();

        String flSpeakerStatus = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.FL_SPEAKER_STATUS);

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.FL_SPEAKER_STATUS,
                EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS,
                flSpeakerStatus, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        String frSpeakerStatus = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.FR_SPEAKER_STATUS);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.FR_SPEAKER_STATUS,
                EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS,
                frSpeakerStatus, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        String rlSpeakerStatus = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.RL_SPEAKER_STATUS);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.RL_SPEAKER_STATUS,
                EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS,
                rlSpeakerStatus, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        String rrSpeakerStatus = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.RR_SPEAKER_STATUS);

        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.RR_SPEAKER_STATUS,
                EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS,
                rrSpeakerStatus, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**
     * @brief Method to get microphone status list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getMicrophoneStatus() {
        TraceLog.entryLog();

        String micOneStatus = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.MIC_1_STATUS_BYTE);
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.MIC_1_STATUS_BYTE,
                EngModeHmiConstants.EngModeMainList.MICROPHONE_STATUS,
                micOneStatus, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        String micTwoStatus = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.MIC_2_STATUS_BYTE);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.MIC_2_STATUS_BYTE,
                EngModeHmiConstants.EngModeMainList.MICROPHONE_STATUS,
                micTwoStatus, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        sLogerInstance.debug(EngModeLogIds
                .ENG_MODE_DATA_GET_MICRO_PHONE_STATUS, micOneStatus + " and " + micTwoStatus);
        TraceLog.exitLog();
        return  engModeDetailsList;
    }

    /**
     * @brief Method to get Wifi information list.
     * @param context : context of FragmentActivity
     * @return EngModeListItem : Array List.
     */
    private List<EngModeListItem> getWifiInformation(FragmentActivity context) {
        TraceLog.entryLog();
        getWifiManagerInfo(context);
        mWifiConnectionStatus  = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.WIFI_CONNECTION_STATUS);

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.WIFI_PARAMETERS_WIFI_SSID,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                mSsid, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.WIFI_PARAMETERS_IP_CONFIG,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                mIpAddress, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.WIFI_PARAMETERS_WIFI_MAC_ADDRESS,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                mWifiMacAddress, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.WIFI_PARAMETERS_NETWORK_PASSWORD,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                mNetworkPass, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.WIFI_PARAMETERS_NUMBER_OF_CONNECTED_DEVICES,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                mNumberOfConnectedDevices, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        String byteCount = String.valueOf(getByteCountValue());
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.WIFI_PARAMETERS_BYTE_COUNT,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                byteCount, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.WIFI_PARAMETERS_RSSI_OF_EACH_CONNECTED_DEVICE,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                mWifiRssi, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.WIFI_PARAMETERS_WIFI_MODE,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                mWifiMode, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return  engModeDetailsList;
    }

    /**
     * @brief Method to get Byte count.
     */
    private long getByteCountValue() {
        BufferedReader reader = null;
        int indexReceiveBytes = 1;
        int indexTransmitBytes = 9;
        long totalBytecount = 0;
        try {
            reader = new BufferedReader(new FileReader(
                    "/proc/net/dev"));
            String line = reader.readLine();
            while (line != null) {
                if (line.contains("wlan0")) {

                    String[] str = line.split("\\s+");

                    List<String> list = new ArrayList<>(Arrays.asList(str));
                    list.removeAll(Arrays.asList("", "|", null));

                    int baseIndex = list.indexOf("wlan0:");
                    totalBytecount = Long.parseLong(list.get(baseIndex + indexReceiveBytes))
                            + Long.parseLong(list.get(baseIndex + indexTransmitBytes));

                    break;
                }

                // read next line
                line = reader.readLine();
            }
        } catch (IOException ioException) {
            sLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_DATA_SOURCE_GET_BYTECOUNTVALUE_WIFI_INFO_BYTE_COUNT, ioException.getMessage());
        } catch (NumberFormatException numberFormatException) {
            sLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_DATA_SOURCE_GET_BYTECOUNTVALUE_WIFI_INFO_BYTE_COUNT, numberFormatException.getMessage());
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    sLogerInstance.debug(EngModeLogIds
                                    .ENG_MODE_ERROR_FILESTREAM,
                            e + "Error while closing file stream");
                }
            }
        }
        return totalBytecount;
    }

    /**
     * @brief Method to get Wifi information.
     * @param context : context of FragmentActivity
     */
    private void getWifiManagerInfo(FragmentActivity context) {
        mSsid = ENGMODE_DEFAULT_VALUE;
        mNetworkPass = ENGMODE_DEFAULT_VALUE;
        mNumberOfConnectedDevices = ENGMODE_DEFAULT_VALUE;
        mWifiSignalStrength = ENGMODE_DEFAULT_VALUE;
        mWifiRssi = ENGMODE_DEFAULT_VALUE;
        TraceLog.entryLog();
        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        if (wifiInfo != null) {
            final int ipAddress = wifiManager.getDhcpInfo().ipAddress;
            final String wifiMacAddress = wifiInfo.getMacAddress();
            mWifiSignalStrength = String.valueOf(wifiInfo.getRssi());
            final IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION);
            final String wifiNumberofConnectedDevices = String.valueOf(wifiManager
                    .getScanResults().size());
            final String wifimode = String.valueOf(wifiManager.isWifiEnabled());
            String vehicleLineConfiguration = EngModeInterfaceManager.getInstance()
                    .getStatus(EngModeServiceInterfaceConstants.EngModeKindId
                            .PROXI_VEHICLE_LINE_CONFIGURATION);
            if (vehicleLineConfiguration.equals(String.valueOf(EngModeServiceInterfaceConstants
                    .VehicleLineConfiguration.TORO))) {
                mSsid = ENGMODE_NOT_AVAILABLE;
                mNetworkPass = ENGMODE_NOT_AVAILABLE;
                mNumberOfConnectedDevices = ENGMODE_NOT_AVAILABLE;
                mWifiRssi = ENGMODE_NOT_AVAILABLE;
            } else {
                getInfoFromgetWifiApConfiguration(wifiManager);
                setConnectedDeviceCount(wifiNumberofConnectedDevices);
            }
            setIpAddress(ipAddress);
            setMacAddress(wifiMacAddress);
            setWifiMode(wifimode);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Wifi information.
     * @param wifiManager : wifiManager object of WifiManager.
     */
    private void getInfoFromgetWifiApConfiguration(WifiManager wifiManager) {
        TraceLog.entryLog();
        Method[] methods = wifiManager.getClass().getDeclaredMethods();
        mNetworkPass = ENGMODE_DEFAULT_VALUE;
        mSsid = ENGMODE_DEFAULT_VALUE;
        for (Method m : methods) {
            if (m.getName().equals("getWifiApConfiguration")) {
                try {
                    WifiConfiguration config = (WifiConfiguration) m.invoke(wifiManager);
                    if (config != null) {
                        mNetworkPass = config.preSharedKey;
                        mSsid = config.SSID;
                    }
                } catch (IllegalAccessException illegalAccessException) {
                    sLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_DATA_SOURCE_GETINFOFROM_GETWIFIAPCONFIGUR_ILLEGALACCESS_EXCEPTION);
                } catch (InvocationTargetException invocationTargetException) {
                    sLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_DATA_SOURCE_GETINFOFROM_GETWIFIAPCONFIGUR_INVOCATIONTARGET_EXCEPTION);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set wifi Mode.
     * @param wifimode : wifi Mode.
     */
    private void setWifiMode(String wifimode) {
        TraceLog.entryLog();
        if (wifimode != null) {
            mWifiMode = wifimode;
        } else {
            mWifiMode = ENGMODE_DEFAULT_VALUE;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set wifiNumberofConnectedDevices.
     * @param wifiNumberofConnectedDevices : wifi Number of Connected Devices
     */
    private void setConnectedDeviceCount(String wifiNumberofConnectedDevices) {
        TraceLog.entryLog();
        if (wifiNumberofConnectedDevices != null) {
            mNumberOfConnectedDevices = wifiNumberofConnectedDevices;
        } else {
            mNumberOfConnectedDevices = ENGMODE_DEFAULT_VALUE;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Wifi Mac Address .
     * @param wifiMacAddress : wifi Mac address
     */
    private void setMacAddress(String wifiMacAddress) {
        TraceLog.entryLog();
        if (wifiMacAddress != null) {
            mWifiMacAddress = wifiMacAddress;
        } else {
            mWifiMacAddress = ENGMODE_DEFAULT_VALUE;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Ip Address .
     * @param ipAddress : wifi IP address
     */
    private void setIpAddress(int ipAddress) {
        TraceLog.entryLog();
        try {
            mIpAddress = InetAddress
                    .getByAddress(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(ipAddress).array())
                    .getHostAddress();

        } catch (UnknownHostException e) {
            sLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_DATA_SOURCE_SET_IP_ADDRESS_ERROR, e.getMessage());
            mIpAddress = ENGMODE_DEFAULT_VALUE;
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to USB information list.
     * @param context : context of FragmentActivity
     * @return EngModeListItem : Array List.
     */
    private List<EngModeListItem> getUsbInformation(FragmentActivity context) {
        TraceLog.entryLog();
        UsbBroadcastManager usbBroadcastManager = new UsbBroadcastManager();
        List<EngModeAppListItem> mUsbDevicelist = usbBroadcastManager.getUsbDeviceInfo(context);
        String usbdeviceList = "USB Device List:" + mUsbDevicelist;
        sLogerInstance.debug(EngModeLogIds
                        .ENG_MODE_DATA_SOURCE_GET_USBINFORMATION_USB_DEVICELIST,
                usbdeviceList);
        EngModeListItem engModeListItem;

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        if (mUsbDevicelist.isEmpty()) {
            engModeListItem = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.USB_INFORMATION_DEVICE_STATUS, EngModeHmiConstants
                    .EngModeMainList.USB_INFORMATION,
                    "", EngModeHmiConstants.NO_CONNECTED_DEVICE);
            engModeDetailsList.add(engModeListItem);
            engModeListItem = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.USB_INFORMATION_CE_DEVICE_ID, EngModeHmiConstants
                    .EngModeMainList.USB_INFORMATION,
                    "", EngModeHmiConstants.CE_DEVICE_ID);
            engModeDetailsList.add(engModeListItem);
        } else {
            engModeListItem = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.USB_INFORMATION_DEVICE_STATUS, EngModeHmiConstants
                    .EngModeMainList.USB_INFORMATION,
                    "", EngModeHmiConstants.ENGMODE_STATUS_CONNECTED);
            engModeDetailsList.add(engModeListItem);
            final int max = mUsbDevicelist.size();
            for (int i = 0; i < max; i++) {
                engModeListItem = new EngModeListItem(EngModeHmiConstants
                        .EngModeMainList.USB_INFORMATION_CE_DEVICE_ID, EngModeHmiConstants
                        .EngModeMainList.USB_INFORMATION,
                        "", mUsbDevicelist.get(i).getPropertyValue());
                String usbdeviceName = mUsbDevicelist.get(i).getPropertyName();
                sLogerInstance.debug(EngModeLogIds
                                .ENG_MODE_DATA_SOURCE_GET_USBINFORMATION_USB_DEVICENAME,
                        usbdeviceName);
                engModeDetailsList.add(engModeListItem);
            }
        }
        TraceLog.exitLog();
        return  engModeDetailsList;
    }

    /**
     * @brief Method to get FM Tuner list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getFmTuner() {
        TraceLog.entryLog();
        EngModeHmiConstants.setFmSignalStrengthRequest(true);
        mCurrentConfiguredRegion = mRadioServiceInterfaceManager.getRegion();
        final Handler handler = new Handler();
        handler.postDelayed(() -> {
            mRadioServiceInterfaceManager.sendRequestCurrentStationInfo(EngModeHmiConstants.SequenceNum.ENGMODE);
            mRadioServiceInterfaceManager.sendRequestFmSignalStrength();
            mRadioServiceInterfaceManager.sendRequestChangeBand(EngModeHmiConstants
                    .Band.BAND_FM);
        }, 500);

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FMTUNER_CURRENT_CONFIGURED_REGION,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                mCurrentConfiguredRegion, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FMTUNER_CURRENT_FREQUENCY,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.MHZ);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FMTUNER_SIGNAL_STRENGTH_AM_FM,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.DBUV);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FMTUNER_SIGNAL_STRENGTH_FM2,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.DBUV);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FMTUNER_PS_CODE,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FMTUNER_TA_STATION,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);


        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FMTUNER_AF_STATUS,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                mRadioServiceInterfaceManager.getFmAfStation(),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FMTUNER_CURRENT_FREQ_AM_FM,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.MHZ);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FMTUNER_CURRENT_FREQ_FM2,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.MHZ);
        engModeDetailsList.add(engModeListItem);


        TraceLog.exitLog();
        return  engModeDetailsList;
    }

    /**
     * @brief Method to get AM Tuner list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getAmTuner() {
        TraceLog.entryLog();
        EngModeHmiConstants.setAmSignalStrengthRequest(true);
        mCurrentConfiguredRegion = mRadioServiceInterfaceManager.getRegion();
        final Handler handler = new Handler();
        handler.postDelayed(() -> {
            mRadioServiceInterfaceManager.sendRequestCurrentStationInfo(EngModeHmiConstants.SequenceNum.ENGMODE);
            mRadioServiceInterfaceManager.sendRequestAmSignalStrength();
            mRadioServiceInterfaceManager.sendRequestAmAntennaConnectionStatus();
            mRadioServiceInterfaceManager.sendRequestChangeBand(EngModeHmiConstants
                    .Band.BAND_AM);
        }, 500);

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.AMTUNER_CURRENT_CONFIGURED_REGION,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                mCurrentConfiguredRegion, EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.AMTUNER_CURRENT_FREQUENCY,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.KHZ);

        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.AMTUNER_SIGNAL_STRENGTH,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.DBUV);

        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.AMTUNER_ANTENNA_CONNECTION_STATUS,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return  engModeDetailsList;
    }


    /**
     * @brief Method to get MW Tuner list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getMwTuner() {
        TraceLog.entryLog();
        EngModeHmiConstants.setAmSignalStrengthRequest(true);
        final Handler handler = new Handler();
        handler.postDelayed(() -> {
            mRadioServiceInterfaceManager.sendRequestCurrentStationInfo(EngModeHmiConstants.SequenceNum.MWTUNER);
            mRadioServiceInterfaceManager.sendRequestAmSignalStrength();
            mRadioServiceInterfaceManager.sendRequestChangeBand(EngModeHmiConstants
                    .Band.BAND_AM);
        }, 500);
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.MWTUNER_CURRENT_FREQUENCY,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.KHZ);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.MWTUNER_SIGNAL_STRENGTH,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                EngModeHmiConstants.ENGMODE_DEFAULT_VALUE,
                EngModeHmiConstants.Units.DBUV);
        engModeDetailsList.add(engModeListItem);

        TraceLog.exitLog();
        return  engModeDetailsList;
    }

    /**
     * @brief Method to get display screen test list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getDisplyscreenTest() {
        TraceLog.entryLog();

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.DISPLAY_SCREENTEST_WHITE_RASTER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                "", EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.DISPLAY_SCREENTEST_BLACK_RASTER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                "", EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.DISPLAY_SCREENTEST_TEN_STEP,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                "", EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.DISPLAY_SCREENTEST_Y_RAMP,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                "", EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.DISPLAY_SCREENTEST_ONE_DOT_OBLIQUE_LINE_AND_SQUARE_LINE,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                "", EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return  engModeDetailsList;
    }

    /**
     * @brief Method to get flash memory status list.
     * @param context : context of FragmentActivity
     * @return EngModeListItem : Array List.
     */
    private List<EngModeListItem> getFlastMemoryStatus(FragmentActivity context) {
        TraceLog.entryLog();
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Activity.ACTIVITY_SERVICE);
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        if (activityManager != null) {
            activityManager.getMemoryInfo(mi);
            Runtime runtime = Runtime.getRuntime();
            final String usedMemory = String.format("%sKB",
                    (runtime.totalMemory() - runtime.freeMemory()) + " ");
            final String freeMemory = String.format("%sKB", runtime.freeMemory() + " ");

            getStatusOfMemory();
            EngModeListItem engModeListItem;
            engModeListItem = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.FLASH_MEMORY_STATUS_FLASH_USED_MEMORY,
                    EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS,
                    usedMemory, EngModeHmiConstants.Units.INVALID);
            engModeDetailsList.add(engModeListItem);

            engModeListItem = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.FLASH_MEMORY_STATUS_FLASH_REMAINING_MEMORY,
                    EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS,
                    freeMemory, EngModeHmiConstants.Units.INVALID);
            engModeDetailsList.add(engModeListItem);

            engModeListItem = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.FLASH_MEMORY_STATUS_FLASH_STATUS_OF_MEMORY,
                    EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS,
                    "", EngModeHmiConstants.Units.INVALID);
            engModeDetailsList.add(engModeListItem);

        } else {
            sLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_DATA_SOURCE_GET_FLASHMEMORYSTATUS_ACTIVITYMANAGER_NULL);
        }
        TraceLog.exitLog();
        return  engModeDetailsList;
    }

    /**
     * @brief Method to get Status of Memory Partition.
     * @return EngModeListItem: Array List.
     */
    private String getStatusOfMemory() {
        StringBuilder output = new StringBuilder();
        try {
            Process su = Runtime.getRuntime().exec("df -h");
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(su.getInputStream()));
            String line = "";
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n\n");
                su.waitFor();
            }
        } catch (IOException ioexception) {
            sLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_DATA_SOURCE_GET_STATUSOFMEMORY_ERROR, ioexception.getMessage());
        } catch (InterruptedException interruptedException) {
            sLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_DATA_SOURCE_GET_STATUSOFMEMORY_ERROR, interruptedException.getMessage());
            Thread.currentThread().interrupt();
        }
        String response = output.toString();
        return response;
    }

    /**
     * @brief Method to get hu part information list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getRadioPartInformation() {
        TraceLog.entryLog();
        String dabTunerFimwareVer;
        int proxiPresenceValue;
        mVehicleCfgManager.getByte(EngModeServiceConstants.VehicleConfigProxy
                .PROXI_DAB_PRESENCE, mDabPresence);
        proxiPresenceValue = mDabPresence.value;
        sLogerInstance.info(EngModeLogIds.ENG_MODE_DAB_PROXY_PRESENCE_VALUES, proxiPresenceValue);
        if (proxiPresenceValue == EngModeHmiConstants.PROXI_PRESENCE) {
            dabTunerFimwareVer = mRadioServiceInterfaceManager.getDabTunerFirmwareVersion();
        } else {
            dabTunerFimwareVer = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
        }

        String partNumber = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.HW_PART_NUMBER);


        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.HW_PART_NUMBER,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                partNumber, EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);

        String softwareVersion = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.EQ_VERSION);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.EQ_VERSION,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                softwareVersion, EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);

        String serialNumber = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.SERIAL_NUMBER);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.SERIAL_NUMBER,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                serialNumber, EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.RADIO_PART_INFO_DAB_TUNER_FIRMWARE_VERSION,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                dabTunerFimwareVer, EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);

        String huProductionDate = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.HW_PRODUCTION_DATE);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.HW_PRODUCTION_DATE,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                huProductionDate, EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);

        String releaseNumber = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.HW_RELEASE_NUMBER);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.HW_RELEASE_NUMBER,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                releaseNumber, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        String securitySerialNo = getSecuritySerialNo();
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.HW_SECURITY_SERIAL_NUMBER,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                securitySerialNo, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        VCString vcCodepEcuPn = new VCString();
        mVehicleCfgManager.getString(EngModeServiceConstants.VehicleConfigProxy
                .CODEP_ECU_PN, vcCodepEcuPn);
        String codepEcuPn = vcCodepEcuPn.value;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.CODEP_ECU_PN,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                codepEcuPn, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        VCString vcCodepSwPn = new VCString();
        mVehicleCfgManager.getString(EngModeServiceConstants.VehicleConfigProxy
                .CODEP_SW_PN, vcCodepSwPn);
        String codepSwPn = vcCodepSwPn.value;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.CODEP_SW_PN,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                codepSwPn, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        VCString vcEbomEcuPn = new VCString();
        mVehicleCfgManager.getString(EngModeServiceConstants.VehicleConfigProxy
                .EBOM_ECU_PN, vcEbomEcuPn);
        String ebomEcuPn = vcEbomEcuPn.value;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.EBOM_ECU_PN,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                ebomEcuPn, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        VCString vcEbomSwPn = new VCString();
        mVehicleCfgManager.getString(EngModeServiceConstants.VehicleConfigProxy
                .EBOM_SW_PN, vcEbomSwPn);
        String ebomSwn = vcEbomSwPn.value;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.EBOM_SW_PN,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                ebomSwn, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        sLogerInstance.info(EngModeLogIds.ENG_MODE_CODEP_AND_EBOM_PARTS_NUMBER_STR_VALUES, "codepEcuPn : " + codepEcuPn
                + " codepSwPn : " + codepSwPn + " ebomEcuPn : " + ebomEcuPn + " ebomSwn : " + ebomSwn);

        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**
     * @brief Method to get app info list.
     * @param context : context of FragmentActivity
     * @return EngModeListItem : Array List.
     */
    private List<EngModeListItem> getAppsInfoList(FragmentActivity context) {
        TraceLog.entryLog();

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        List<EngModeAppListItem> apps = getInstalledApps(context); /* false = no system packages */
        apps.sort(Comparator.comparing(EngModeAppListItem::getPropertyName));

        final int max = apps.size();
        for (int i = 0; i < max; i++) {

            engModeListItem = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.APPINFO_APP_XX,
                    EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                    apps.get(i).getPropertyName(), apps.get(i).getPropertyValue());

            engModeDetailsList.add(engModeListItem);
        }
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**
     * @brief Method to get installed app list.
     * @param context : context of FragmentActivity
     * @return EngModeListItem : Array List.
     */
    private List<EngModeAppListItem> getInstalledApps(FragmentActivity context) {
        TraceLog.entryLog();
        List<EngModeAppListItem> res = new ArrayList<>();
        EngModeAppListItem newInfo;
        PackageManager pm = context.getPackageManager();
        List<PackageInfo> packs = pm.getInstalledPackages(0);
        pm.getInstalledApplications(PackageManager.GET_META_DATA);
        for (int i = 0; i < packs.size(); i++) {
            PackageInfo p = packs.get(i);
            newInfo = new EngModeAppListItem();
            newInfo.setPropertyName(p.applicationInfo.loadLabel(pm).toString());
            newInfo.setPropertyValue(p.versionName);
            res.add(newInfo);
        }
        TraceLog.exitLog();
        return res;
    }

    /**
     * @brief Method to get FOTA status.
     * @return EngModeListItem : Array List.
     */
    private List<EngModeListItem> getFotaStatus() {
        TraceLog.entryLog();

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FOTA_CLIENT_SW_VERSION,
                EngModeHmiConstants.EngModeMainList.FOTA_STATUS,
                FotaSettingManager.getInstance().getFotaClient(),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        boolean value = FotaSettingManager.getInstance().getFotaServerStatus();
        String status;
        if (value == true) {
            status = EngModeHmiConstants.FOTA_STATUS_CONNECTED;
        } else {
            status = EngModeHmiConstants.FOTA_STATUS_DISCONNECT;
        }
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FOTA_SERVER_CONNECTION_STATUS,
                EngModeHmiConstants.EngModeMainList.FOTA_STATUS,
                status,
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.DOWNLOAD_HISTORY_INCLUDING_ERROR_HISTORY,
                EngModeHmiConstants.EngModeMainList.FOTA_STATUS,
                FotaSettingManager.getInstance().getHistory(),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**
     * @brief Method to get Bluetooth information.
     * @return EngModeListItem : Array List.
     */
    private List<EngModeListItem> getBtDevices() {
        TraceLog.entryLog();
        getPhoneName();

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.BT_DEVICES_BT_PHONES,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES, "",
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.BT_DEVICES_BT_STREAMING_AUDIO_DEVICES,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES, "",
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.BT_DEVICES_BT_FRIENDLY_NAME,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES, mBtFriendlyName,
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.BT_DEVICES_BT_MAC_ADDRESS,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES,
                mBtMacAddressName, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .BT_DEVICES_BT_FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_CONNECTED_DEVICES,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .BT_DEVICES_RECEIVED_SIGNAL_STRENGTH_FOR_CONNECTED_DEVICES,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**
     * @brief Method to get Bt Phone list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getBtPhoneList() {
        TraceLog.entryLog();
        List<DeviceData> mBtConnectedDeviceList;
        List<DeviceData> mBtPairedDeviceList;
        List<EngModeListItem> engModeDetailsList;

        mBtConnectedDeviceList = BtServiceInterfaceManager.getInstance()
                .getBtConnectedDeviceList();
        mBtPairedDeviceList = BtServiceInterfaceManager.getInstance()
                .getBtPairedDeviceList();
        engModeDetailsList = getBtOrAudioPhoneList(mBtConnectedDeviceList, mBtPairedDeviceList, EngModeHmiConstants
                .EngModeMainList.BT_DEVICES_BT_PHONE_DEVICES_LIST);

        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**
     * @brief Method to get Bt Audio Streaming Devicelist.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getBtAudioStreamingDeviceList() {
        TraceLog.entryLog();
        List<DeviceData> mBtConnectedAudiodeviceList;
        List<DeviceData> mBtPairedAudioDeviceList;
        mBtConnectedAudiodeviceList = BtServiceInterfaceManager.getInstance()
                .getBtAudioStreamingConnectedDeviceList();
        mBtPairedAudioDeviceList = BtServiceInterfaceManager.getInstance()
                .getBtAudioStreamingPairedDeviceList();

        List<EngModeListItem> engModeDetailsList;
        engModeDetailsList = getBtOrAudioPhoneList(mBtConnectedAudiodeviceList,
                mBtPairedAudioDeviceList, EngModeHmiConstants
                        .EngModeMainList.BT_AUDIO_STREAMING_DEVICES_LIST);
        TraceLog.exitLog();
        return  engModeDetailsList;
    }

    /**
     * @brief Method to get BT Phone/Audio Streaming Devicelist.
     * @return EngModeListItem : Array List.
     */
    private List<EngModeListItem> getBtOrAudioPhoneList(List<DeviceData> mBtConnectedDeviceList,
                                                        List<DeviceData> mBtPairedDeviceList,
                                                        int hwinfoBtinfoBtDevices) {
        EngModeListItem engModeListItem;

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();

        if (mBtConnectedDeviceList.isEmpty() && mBtPairedDeviceList.isEmpty()) {
            engModeListItem = new EngModeListItem(hwinfoBtinfoBtDevices, EngModeHmiConstants
                    .EngModeMainList.BT_DEVICES,
                    BT_NO_PAIRED_CONNECTED_DEVICE, "");
            engModeDetailsList.add(engModeListItem);
        } else {
            if (mBtConnectedDeviceList.isEmpty()) {
                engModeListItem = new EngModeListItem(hwinfoBtinfoBtDevices, EngModeHmiConstants
                        .EngModeMainList.BT_DEVICES,
                        BT_NO_CONNECTED_DEVICE, "");
                engModeDetailsList.add(engModeListItem);

            } else {
                // set the header for Connected BT devices
                engModeListItem = new EngModeListItem(hwinfoBtinfoBtDevices, EngModeHmiConstants
                        .EngModeMainList.BT_DEVICES,
                        HEADER_BT_CONNECTED_DEVICE, "");
                engModeDetailsList.add(engModeListItem);

                final int max = mBtConnectedDeviceList.size();
                for (int i = 0; i < max; i++) {
                    engModeListItem = new EngModeListItem(hwinfoBtinfoBtDevices, EngModeHmiConstants
                            .EngModeMainList.BT_DEVICES,
                            mBtConnectedDeviceList.get(i).getDeviceName(), "");
                    engModeDetailsList.add(engModeListItem);
                }
            }

            if (mBtPairedDeviceList.isEmpty()) {
                engModeListItem = new EngModeListItem(hwinfoBtinfoBtDevices, EngModeHmiConstants
                        .EngModeMainList.BT_DEVICES,
                        BT_NO_PAIRED_DEVICE, "");
                engModeDetailsList.add(engModeListItem);
            } else {
                // set the header for Connected BT devices
                engModeListItem = new EngModeListItem(hwinfoBtinfoBtDevices, EngModeHmiConstants
                        .EngModeMainList.BT_DEVICES,
                        HEADER_BT_PAIRED_DEVICE, "");
                engModeDetailsList.add(engModeListItem);

                final int max = mBtPairedDeviceList.size();
                for (int i = 0; i < max; i++) {
                    engModeListItem = new EngModeListItem(hwinfoBtinfoBtDevices, EngModeHmiConstants
                            .EngModeMainList.BT_DEVICES,
                            mBtPairedDeviceList.get(i).getDeviceName(), "");
                    String btDevicename = mBtPairedDeviceList.get(i).getDeviceName();
                    sLogerInstance.debug(EngModeLogIds.ENG_MODE_DATA_SOURCE_GET_BTPHONELIST_BTDEVICENAME,
                            btDevicename);
                    engModeDetailsList.add(engModeListItem);
                }
            }
        }
        return engModeDetailsList;
    }

    /**
     * @brief Method to get recieved signal strength for each connected device.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getRecievedSignalStrengthForEachConnectedDevice() {
        TraceLog.entryLog();
        List<DeviceData> mBtConnectedDevice = BtServiceInterfaceManager.getInstance()
                .getBtConnectedDeviceList();
        List<DeviceData> mBtAudioConnectedDevice = BtServiceInterfaceManager.getInstance()
                .getBtAudioStreamingConnectedDeviceList();
        List<String> mDeviceIds = new ArrayList<>();

        EngModeListItem engModeListItem;
        StringBuffer deviceNameAndSignalStrength = new StringBuffer();
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        sLogerInstance.info(EngModeLogIds
                .ENG_MODE_DATA_SOURCE_GET_RECEIVEDSIGNALSTRENGTH_SIZE,
                "Btconnecedsize" + mBtConnectedDevice.size() + "Audio size" + mBtAudioConnectedDevice.size());
        if (mBtConnectedDevice.isEmpty() && mBtAudioConnectedDevice.isEmpty()) {
            sLogerInstance.info(EngModeLogIds
                    .ENG_MODE_DATA_SOURCE_GET_RECEIVEDSIGNALSTRENGTH_EACHCONNDEVICE_RESAUDIOSTREAMING_EMPTY);
            engModeListItem = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.SIGNAL_STRENGTH_FOR_EACH_CONNECTED_DEVICE, EngModeHmiConstants
                    .EngModeMainList.BT_DEVICES,
                    BT_NO_PAIRED_CONNECTED_DEVICE, "");
            engModeDetailsList.add(engModeListItem);
        } else if (mBtConnectedDevice.isEmpty() && !mBtAudioConnectedDevice.isEmpty()) {
            sLogerInstance.info(EngModeLogIds
                    .ENG_MODE_DATA_SOURCE_GET_RECEIVEDSIGNALSTRENGTH_RESAUDIOSTREAMING_EMPTY);
            engModeListItem = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.SIGNAL_STRENGTH_FOR_EACH_CONNECTED_DEVICE, EngModeHmiConstants
                    .EngModeMainList.BT_DEVICES,
                    BT_NO_CONNECTED_DEVICE, "");
            engModeDetailsList.add(engModeListItem);
        } else {
            sLogerInstance.info(EngModeLogIds
                    .ENG_MODE_DATA_SOURCE_GET_RECEIVEDSIGNALSTRENGTH_EACHCONNDEVICE_RESAUDIOSTREAMING_NOTEMPTY);
            for (int i = 0; i < mBtConnectedDevice.size(); i++) {
                DeviceData mBtConnectedDeviceStrength = BtServiceInterfaceManager.getInstance()
                        .getBtConnectedDeviceStrength(String.valueOf(mBtConnectedDevice.get(i).getDeviceId()));
                engModeListItem = new EngModeListItem(EngModeHmiConstants
                        .EngModeMainList.SIGNAL_STRENGTH_FOR_EACH_CONNECTED_DEVICE,
                        EngModeHmiConstants.EngModeMainList.BT_DEVICES,
                        mBtConnectedDevice.get(i).getDeviceName(),
                        String.valueOf(mBtConnectedDeviceStrength.getSignalStrength()));
                mDeviceIds.add(mBtConnectedDevice.get(i).getDeviceId());
                engModeDetailsList.add(engModeListItem);
                deviceNameAndSignalStrength.append("ID:" + mBtConnectedDevice.get(i).getDeviceId()
                        + "Name : " + mBtConnectedDevice.get(i).getDeviceName()
                        + " SignalStrength : " + (mBtConnectedDeviceStrength.getSignalStrength()));
            }

            for (int i = 0; i < mBtAudioConnectedDevice.size(); i++) {

                if (mDeviceIds.contains(mBtAudioConnectedDevice.get(i)
                                        .getDeviceId())) {
                    sLogerInstance.info(EngModeLogIds.ENG_MODE_DATA_ALREADY_ADDED_TO_LIST);
                } else {
                    DeviceData mBtConnectedDeviceStrength = BtServiceInterfaceManager.getInstance()
                            .getBtConnectedDeviceStrength(String.valueOf(mBtAudioConnectedDevice.get(i).getDeviceId()));
                    sLogerInstance.info(EngModeLogIds
                            .ENG_MODE_BT_DEVICE_NAME_AND_SIGNAL_STRENGTH_DEVICE_VALUE,
                            mBtConnectedDeviceStrength + "value");
                    sLogerInstance.info(EngModeLogIds
                            .ENG_MODE_BT_DEVICE_NAME_AND_SIGNAL_STRENGTH_DEVICESTRENGTH_VALUE,
                            mBtConnectedDeviceStrength.getSignalStrength() + "signalvalue");
                    engModeListItem = new EngModeListItem(EngModeHmiConstants
                            .EngModeMainList.SIGNAL_STRENGTH_FOR_EACH_CONNECTED_DEVICE,
                            EngModeHmiConstants.EngModeMainList.BT_DEVICES,
                            mBtAudioConnectedDevice.get(i).getDeviceName(),
                            String.valueOf(mBtConnectedDeviceStrength.getSignalStrength()));
                    engModeDetailsList.add(engModeListItem);
                    deviceNameAndSignalStrength.append("ID:" + mBtConnectedDevice.get(i).getDeviceId()
                            + "Name : " + mBtAudioConnectedDevice.get(i).getDeviceName()
                            + " SignalStrength : " + (mBtConnectedDeviceStrength.getSignalStrength()));
                }
            }
            sLogerInstance.info(EngModeLogIds
                    .ENG_MODE_BT_DEVICE_NAME_AND_SIGNAL_STRENGTH, deviceNameAndSignalStrength.toString());
        }
        TraceLog.exitLog();
        return  engModeDetailsList;
    }

    /**
     * @brief Method to get Bluetooth Device names and address for each connected device.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getBtNameAndAddresList() {
        TraceLog.entryLog();

        List<DeviceData> mBtConnectedDevice = BtServiceInterfaceManager.getInstance()
                .getBtConnectedDeviceList();
        List<DeviceData> mBtAudioConnectedDevice = BtServiceInterfaceManager.getInstance()
                .getBtAudioStreamingConnectedDeviceList();
        List<String> mDeviceIds = new ArrayList<>();

        EngModeListItem engModeListItem;

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();

        if (mBtConnectedDevice.isEmpty() && mBtAudioConnectedDevice.isEmpty()) {
            engModeListItem = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.SIGNAL_STRENGTH_FOR_EACH_CONNECTED_DEVICE, EngModeHmiConstants
                    .EngModeMainList.BT_DEVICES,
                    BT_NO_PAIRED_CONNECTED_DEVICE, "");
            engModeDetailsList.add(engModeListItem);
        } else {
            for (int i = 0; i < mBtConnectedDevice.size(); i++) {
                engModeListItem = new EngModeListItem(EngModeHmiConstants
                        .EngModeMainList.FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_EACH_CONNECTED_DEVICE,
                        EngModeHmiConstants.EngModeMainList.BT_DEVICES,
                        mBtConnectedDevice.get(i).getDeviceName(),
                        mBtConnectedDevice.get(i).getDeviceId());
                mDeviceIds.add(mBtConnectedDevice.get(i).getDeviceId());
                engModeDetailsList.add(engModeListItem);
            }

            for (int i = 0; i < mBtAudioConnectedDevice.size(); i++) {
                if (mDeviceIds.contains(mBtAudioConnectedDevice.get(i)
                                        .getDeviceId())) {
                    sLogerInstance.info(EngModeLogIds.ENG_MODE_DATA_ALREADY_ADDED_TO_LIST);

                } else {
                    engModeListItem = new EngModeListItem(EngModeHmiConstants
                            .EngModeMainList.FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_EACH_CONNECTED_DEVICE,
                            EngModeHmiConstants.EngModeMainList.BT_DEVICES,
                            mBtAudioConnectedDevice.get(i).getDeviceName(),
                            mBtAudioConnectedDevice.get(i).getDeviceId());
                    engModeDetailsList.add(engModeListItem);
                }
            }
        }
        TraceLog.exitLog();
        return  engModeDetailsList;
    }

    /**
     * @brief Method to get settings list.
     * @return EngModeListItem: Array List.
     */
    private List<EngModeListItem> getEngModeSettings() {
        TraceLog.entryLog();
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SETTINGS_VEHICLE_DATA,
                EngModeHmiConstants.EngModeMainList.SETTINGS,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SETTINGS_ENGMODE_SETTINGS,
                EngModeHmiConstants.EngModeMainList.SETTINGS,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        TraceLog.exitLog();
        return  engModeDetailsList;
    }

    /**@brief Method to get Radio Status.
     * @return List of EngModeListItem : radio status list.
     */
    private List<EngModeListItem> getRadioStatus() {
        TraceLog.entryLog();

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_AMTUNER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS, "",
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_MWTUNER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS, "",
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_FMTUNER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS, "",
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS, "",
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS, "",
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**@brief Method to get System Status.
     * @return List of EngModeListItem : system status list.
     */
    private List<EngModeListItem> getSystemStatus() {
        TraceLog.entryLog();
        String supplyVoltage = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.ECU_VOLTAGE_BYTE);

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.ECU_VOLTAGE_BYTE,
                EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS,
                supplyVoltage, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .SYSTEM_STATUS_FLASH_MEMORY_STATUS,
                EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS, "",
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**@brief Method to get System Settings.
     * @return List of EngModeListItem : system settings list.
     */
    private List<EngModeListItem> getSystemSettings() {
        TraceLog.entryLog();
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .SYSTEM_SETTINGS_DISPLAY_SCREENTEST,
                EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .SYSTEM_SETTINGS_DEBUG_PORT,
                EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.VEHICLE_SPEED_LOCKOUT,
                EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS,
                EngModeInterfaceManager.getInstance().getStatus(EngModeServiceInterfaceConstants
                        .EngModeKindId.VEHICLE_SPEED_LOCKOUT),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**@brief Method to get System Informtion.
     * @return List of EngModeListItem : system information list.
     */
    private List<EngModeListItem> getSystemInformation(Context context) {
        TraceLog.entryLog();
        String propertyValue = Build.BOOTLOADER;
        String softwareVersion;
        if (propertyValue != null) {
            softwareVersion = propertyValue;
        } else {
            softwareVersion = ENGMODE_DEFAULT_VALUE;
        }
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .SYSTEM_INFO_RADIO_PART_INFORMATION,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .SYSTEM_INFO_SDAR_INFORMATION,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SYSTEM_INFO_FLASH_LOADER_VERSION,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                softwareVersion, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_APPINFO,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        mVehicleCfgManager.getByte(EngModeServiceConstants.VehicleConfigProxy
                .PROXI_NAV_PRESENCE, mNavPresence);
        int navProxiValue = mNavPresence.value;
        sLogerInstance.info(EngModeLogIds.ENG_MODE_NAV_PROXY_PRESENCE_VALUES, navProxiValue);
        if (navProxiValue == EngModeHmiConstants.PROXI_PRESENCE) {
            mNavInfoManager.bindNavInfoService(context);
            engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.MAP_DATA_BASE_VERSION,
                    EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                    mNavInfoManager.getMapVersion(), EngModeHmiConstants.Units.INVALID);
            engModeDetailsList.add(engModeListItem);

        }
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**@brief Method to get Supplier Specific.
     * @return List of EngModeListItem : depug port list.
     */
    private List<EngModeListItem> getSupplierSpecific() {
        TraceLog.entryLog();
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_DEBUGPORT,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_USB_CONTROLLER,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        String deviceLocale = Locale.getDefault().getLanguage();
        int selectedLanguage = getLanguageId(deviceLocale);
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                String.valueOf(selectedLanguage), EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_THEMES,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_SYSTEM_RESET,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_PROXI_DETAILS,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_SW_UPDATE_SETTINGS,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_FOTA_SETTINGS,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**@brief Method to get Gps Antenna.
     * @return List of EngModeListItem : gps antenna info list.
     */
    private List<EngModeListItem> getGpsAntenna(Context context) {
        TraceLog.entryLog();
        String gpsConnectionStatus;
        int proxiPresenceValue;
        mVehicleCfgManager.getSdarProxiValue(mSdarPresence);
        proxiPresenceValue = mSdarPresence.value;
        sLogerInstance.info(EngModeLogIds.ENG_MODE_SDAR_PROXY_PRESENCE_VALUES, proxiPresenceValue);
        if (proxiPresenceValue == EngModeHmiConstants.PROXI_PRESENCE
                || proxiPresenceValue == EngModeHmiConstants.PROXI_PRESENCE_2) {
            gpsConnectionStatus = mSiriusxmServiceInterfaceManager.getAntennaConnStatus();
        } else {
            gpsConnectionStatus = EngModeInterfaceManager.getInstance().getStatus(
                    EngModeServiceInterfaceConstants.EngModeKindId.GPS_CONNECTION_STATUS);
        }
        LocationTracker.getInstance().getLocation(context);
        String signalStrength = LocationTracker.getInstance().getSignalStrength();
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.GPS_CONNECTION_STATUS,
                EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION,
                gpsConnectionStatus, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.GPS_SIGNAL_STRENGTH,
                EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION,
                signalStrength, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;

    }

    /**@brief Method to get Navigation Gnss information.
     * @return List of EngModeListItem : navigation gnss information list.
     */
    private List<EngModeListItem> getNavigationGnssInformation() {
        TraceLog.entryLog();
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_ANTENNA,
                EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_INFORMATION,
                EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION,
                "", EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**@brief Method to get Wifi Antenna Status.
     * @return List of EngModeListItem : wifi antenna info list.
     */
    private List<EngModeListItem> getWifiAntennaStatus(FragmentActivity context) {
        TraceLog.entryLog();
        getWifiManagerInfo(context);
        mWifiConnectionStatus  = EngModeInterfaceManager.getInstance().getStatus(
                EngModeServiceInterfaceConstants.EngModeKindId.WIFI_CONNECTION_STATUS);

        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.WIFI_CONNECTION_STATUS,
                EngModeHmiConstants.EngModeMainList.WIFI_ANTENNA_STATUS,
                mWifiConnectionStatus, EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.WIFI_ANTENNA_STATUS_SIGNAL_STRENGTH,
                EngModeHmiConstants.EngModeMainList.WIFI_ANTENNA_STATUS,
                mWifiSignalStrength, EngModeHmiConstants.Units.INVALID);

        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**@brief Method to get Language list.
     * @return List of EngModeListItem : list of Languages.
     */
    private List<EngModeListItem> getLanguageSettings() {
        TraceLog.entryLog();
        ArrayList<EngModeListItem> languageListItems = new ArrayList<>();

        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.ENGLISH,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.FRANCAIS,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.ESPANOL,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.CHINESE,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
                EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.KOREAN,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.JAPANESE,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.ENGLISH_US,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.DEUTSCH,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.ITALIAN,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.DUTCH,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.PORTUGUES,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.POLISH,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.TURKISH,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.RUSSIAN,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.BRAZILIAN,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        languageListItems.add(new EngModeListItem(
               EngModeHmiConstants.LanguageId.ARABIC,
               EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
               EngModeHmiConstants.INITIAL_VALUE, EngModeHmiConstants.INITIAL_VALUE));
        String deviceLocale = Locale.getDefault().getLanguage();
        int languageSelected = getLanguageId(deviceLocale);
        mEngModeDetailsList = enableSelectedLanguage(languageListItems, languageSelected);
        return new ArrayList<>(mEngModeDetailsList);
    }

    /**
     * @brief Method to enable the selected Language from the language list.
     * @param languageListItems : language list
     * @param languageSelected : selected language Id
     * @return ArrayList of EngModeListItem : languageListItems - Language item list
     */
    private ArrayList<EngModeListItem> enableSelectedLanguage(
            ArrayList<EngModeListItem> languageListItems, int languageSelected) {
        for (int listIndex = 0; listIndex < languageListItems.size(); listIndex++) {
            if (languageListItems.get(listIndex).getPropertyId() == languageSelected) {
                languageListItems.get(listIndex).setPropertyValue(String.valueOf(EngModeHmiConstants
                        .ToggleSelection.CHECKED));
            }
        }
        return languageListItems;
    }

    /**
     * @brief Method to get language ID corresponding to Locale.
     * @param localeId : Locale Id.
     * @return int : language Id.
     */
    public int getLanguageId(String localeId) {

        int language = EngModeHmiConstants.LanguageId.ENGLISH;
        switch (localeId) {
            case EngModeHmiConstants.LocaleId.ITALIAN:
                language = EngModeHmiConstants.LanguageId.ITALIAN;
                break;
            case EngModeHmiConstants.LocaleId.ENGLISH:
                language = EngModeHmiConstants.LanguageId.ENGLISH;
                break;
            case EngModeHmiConstants.LocaleId.ESPANOL:
                language = EngModeHmiConstants.LanguageId.ESPANOL;
                break;
            case EngModeHmiConstants.LocaleId.FRANCAIS:
                language = EngModeHmiConstants.LanguageId.FRANCAIS;
                break;
            case EngModeHmiConstants.LocaleId.PORTUGUES:
                language = EngModeHmiConstants.LanguageId.PORTUGUES;
                break;
            case EngModeHmiConstants.LocaleId.POLISH:
                language = EngModeHmiConstants.LanguageId.POLISH;
                break;
            case EngModeHmiConstants.LocaleId.DUTCH:
                language = EngModeHmiConstants.LanguageId.DUTCH;
                break;
            case EngModeHmiConstants.LocaleId.DEUTSCH:
                language = EngModeHmiConstants.LanguageId.DEUTSCH;
                break;
            case EngModeHmiConstants.LocaleId.BRAZILIAN:
                language = EngModeHmiConstants.LanguageId.BRAZILIAN;
                break;
            case EngModeHmiConstants.LocaleId.TURKISH:
                language = EngModeHmiConstants.LanguageId.TURKISH;
                break;
            case EngModeHmiConstants.LocaleId.MEXICAN:
                language = EngModeHmiConstants.LanguageId.MEXICAN;
                break;
            case EngModeHmiConstants.LocaleId.ENGLISH_US:
                language = EngModeHmiConstants.LanguageId.ENGLISH_US;
                break;
            case EngModeHmiConstants.LocaleId.CANADIAN:
                language = EngModeHmiConstants.LanguageId.CANADIAN;
                break;
            case EngModeHmiConstants.LocaleId.RUSSIAN:
                language = EngModeHmiConstants.LanguageId.RUSSIAN;
                break;
            case EngModeHmiConstants.LocaleId.CHINESE:
                language = EngModeHmiConstants.LanguageId.CHINESE;
                break;
            case EngModeHmiConstants.LocaleId.JAPANESE:
                language = EngModeHmiConstants.LanguageId.JAPANESE;
                break;
            case EngModeHmiConstants.LocaleId.KOREAN:
                language = EngModeHmiConstants.LanguageId.KOREAN;
                break;
            case EngModeHmiConstants.LocaleId.ARABIC:
                language = EngModeHmiConstants.LanguageId.ARABIC;
                break;
            default:
                break;
        }
        return language;
    }

    /**
     * @brief Method to get EngMode Settings Data.
     * @return List of EngModeListItem : list of engmode settings data
     */
    private List<EngModeListItem> getEngModeSettingsDatas() {
        TraceLog.entryLog();
        String vehiclespeed = EngModeInterfaceManager.getInstance().getStatus(EngModeServiceInterfaceConstants
                .EngModeKindId.VEHICLE_SPEED_LOCKOUT);
        String serialLog =  EngModeInterfaceManager.getInstance().getStatus(EngModeServiceInterfaceConstants
                .EngModeKindId.SERIAL_LOG);
        String cyclicLog = EngModeInterfaceManager.getInstance().getStatus(EngModeServiceInterfaceConstants
                .EngModeKindId.CYCLIC_LOG);
        String logcat = EngModeInterfaceManager.getInstance().getStatus(EngModeServiceInterfaceConstants
                .EngModeKindId.LOG_CAT);
        String kmsg =  EngModeInterfaceManager.getInstance().getStatus(EngModeServiceInterfaceConstants
                .EngModeKindId.KMSG);
        String externallogging = LogDogServiceInterfaceManager.getInstance().getExternalLoggindStatus();
        int controlStatus = getEngModeRadioGroupStatus();
        String mediaHubUdc = DEFAULT_DISABLE;
        String buildInUdc = DEFAULT_DISABLE;
        sLogerInstance.debug(EngModeLogIds.ENG_MODE_CONTROL_STATUS,
                controlStatus + "controlstatus");
        if (controlStatus == 0) {
            mediaHubUdc = DEFAULT_ENABLE;
        } else {
            buildInUdc = DEFAULT_ENABLE;
        }
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(EngModeHmiConstants.VEHICLE_SPEED_LOCKOUT, vehiclespeed);
            jsonObject.put(EngModeHmiConstants.SERIAL_LOG, serialLog);
            jsonObject.put(EngModeHmiConstants.CYCLIC_LOG, cyclicLog);
            jsonObject.put(EngModeHmiConstants.LOGCAT, logcat);
            jsonObject.put(EngModeHmiConstants.KMSG, kmsg);
            jsonObject.put(EngModeHmiConstants.EXTERNAL_LOGGING, externallogging);
            jsonObject.put(EngModeHmiConstants.MEDIA_HUB_UDC_DOWNLOAD, mediaHubUdc);
            jsonObject.put(EngModeHmiConstants.BUILT_IN_UDC_DOWNLOAD, buildInUdc);
            Log.e(EngModeHmiConstants.TAG, " EngModeSettingsData JSON "  + jsonObject);
        } catch (JSONException e) {
            Log.e(EngModeHmiConstants.TAG, "Json Exception"  + e);
        }
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.DOWNLOAD_SETTINGS,
                EngModeHmiConstants.EngModeMainList.SETTINGS,
                jsonObject.toString(),
                EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.RESTORE_SETTINGS,
                EngModeHmiConstants.EngModeMainList.SETTINGS,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**
     * @brief Method to get Themes list.
     * @return List of EngModeListItem : list of themes.
     */
    private List<EngModeListItem> getSettingsThemes() {
        TraceLog.entryLog();
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();

        List<MeaaTheme> meaaThemeList = mThemeManager.getAllInstallThemes();
        MeaaTheme activeTheme = mThemeManager.getActiveTheme();
        EngModeListItem engModeListItem;
        for (int i = 0; i < meaaThemeList.size(); i++) {
            engModeListItem = new EngModeListItem(EngModeHmiConstants
                    .EngModeMainList.THEMES_OPTION_LIST,
                    EngModeHmiConstants.EngModeMainList.SETTINGS,
                    meaaThemeList.get(i).getName(), String.valueOf(EngModeHmiConstants
                    .ToggleSelection.NOT_CHECKED));
            if (activeTheme != null) {
                sLogerInstance.debug(EngModeLogIds.ENG_MODE_THEME_MANAGER_ACT_THEME_NAME, activeTheme.getName());
                if (activeTheme.equals(meaaThemeList.get(i))) {
                    engModeListItem.setPropertyValue(String.valueOf(EngModeHmiConstants
                            .ToggleSelection.CHECKED));
                } else {
                    engModeListItem.setPropertyValue(String.valueOf(EngModeHmiConstants
                            .ToggleSelection.NOT_CHECKED));
                }
            } else {
                sLogerInstance.debug(EngModeLogIds.ENG_MODE_THEME_MANAGER_ACT_THEME_NULL);
            }
            engModeDetailsList.add(engModeListItem);
        }
        TraceLog.exitLog();
        return engModeDetailsList;
    }


    /**
     * @brief Method to get Vehicle Data.
     */
    private List<EngModeListItem> getVehicleData() {
        TraceLog.entryLog();
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        String data = EngModeInterfaceManager.getInstance().getStatus(EngModeServiceInterfaceConstants
                .EngModeKindId.VEHICLE_DATA_DOWNLOAD_PROXY);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.VEHICLE_DATA_DOWNLOAD_PROXY,
                EngModeHmiConstants.EngModeMainList.SETTINGS,
                data, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .VEHICLE_DATA_RESTORE_PROXY, EngModeHmiConstants.EngModeMainList.SETTINGS,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.VEHICLE_DATA_DOWNLOAD_DEVLOG,
                EngModeHmiConstants.EngModeMainList.SETTINGS,
                "", EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        TraceLog.exitLog();
        return engModeDetailsList;
    }

    /**
     * @brief Method to get Usb Device Controllers information.
     */
    private List<EngModeListItem> getUsbDeviceControllers() {
        int[] optionsList;
        sLogerInstance.debug(EngModeLogIds.ENG_MODE_GET_USB_CONTROLLER);
        optionsList = new int[]{EngModeHmiConstants.UsbDeviceController.MEDIAHUB_UDC,
            EngModeHmiConstants.UsbDeviceController.BUILT_IN_UDC};
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.USB_CONTROLLER_OPTIONS,
                EngModeHmiConstants.EngModeMainList.SETTINGS,
                optionsList, getEngModeRadioGroupStatus());
        engModeDetailsList.add(engModeListItem);
        return engModeDetailsList;
    }

    /**
     * @brief Method to get Major Patition Of Memory.
     */
    private List<EngModeListItem> getMajorPatitionOfMemory() {
        final String statusOfMemory = getStatusOfMemory();
        List<EngModeListItem> engModeDetailsList = new ArrayList<>();
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.FLASH_STATUS_OF_MEMORY_MAJOR_PARTITION,
                EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS_FLASH_MEMORY_STATUS,
                statusOfMemory, EngModeHmiConstants.Units.INVALID);
        engModeDetailsList.add(engModeListItem);
        return engModeDetailsList;
    }

    /**
     * @brief Method to set AM Signal Strength.
     * @param kind : propertyId
     * @param value : propertyValue
     */
    public void setEngModeStatus(int kind, String value) {
        TraceLog.entryLog();
        for (int i = 0; i < mEngModeDetailsList.size(); i++) {
            if (mEngModeDetailsList.get(i).getPropertyId() == kind) {
                mEngModeDetailsList.get(i).setPropertyValue(value);
                mEngModeDetailsList.set(i, mEngModeDetailsList.get(i));
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Phone name and mac address.
     */
    private void getPhoneName() {
        TraceLog.entryLog();
        BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        if (btAdapter.getName() != null) {
            mBtFriendlyName = btAdapter.getName();
        } else {
            mBtFriendlyName = ENGMODE_DEFAULT_VALUE;
        }
        if (btAdapter.getAddress() != null) {
            mBtMacAddressName = btAdapter.getAddress();
        } else {
            mBtMacAddressName = ENGMODE_DEFAULT_VALUE;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the EngMode Toggle button status.
     * @param propertyId : int - setting id.
     * @param checkedStatus : String - setting value.
     */
    public void setEngModeToggleStatus(int propertyId, boolean checkedStatus) {
        TraceLog.entryLog();
        if (propertyId >= 0) {
            if (mEngModePropertyKindType.isEngModeToggleKind(propertyId)) {
                if (checkedStatus) {
                    EngModeInterfaceManager.getInstance().setStatus(propertyId,
                            EngModeServiceInterfaceConstants.ToggleStatus.ENABLE);
                    for (int i = 0; i < mEngModeDetailsList.size(); i++) {
                        if (mEngModeDetailsList.get(i).getPropertyId() == propertyId) {
                            mEngModeDetailsList.get(i).setPropertyValue(EngModeHmiConstants
                                    .TOGGLE_STATUS_ENABLE);
                            break;
                        }
                    }
                } else {
                    EngModeInterfaceManager.getInstance().setStatus(propertyId,
                            EngModeServiceInterfaceConstants.ToggleStatus.DISABLE);
                    for (int i = 0; i < mEngModeDetailsList.size(); i++) {
                        if (mEngModeDetailsList.get(i).getPropertyId() == propertyId) {
                            mEngModeDetailsList.get(i).setPropertyValue(EngModeHmiConstants
                                    .TOGGLE_STATUS_DISABLE);
                            break;
                        }
                    }
                }
            } else if (propertyId == EngModeServiceInterfaceConstants.EngModeKindId.EXTERNAL_LOGGING) {
                LogDogServiceInterfaceManager.getInstance().setExtLoggingEnabled(checkedStatus);
            } else if (propertyId == EngModeServiceInterfaceConstants.EngModeKindId.UART_CONNECTION) {
                SiriusxmServiceInterfaceManager.getInstance().setUartConnectionStatus(checkedStatus);
            } else if (propertyId == EngModeHmiConstants.EngModeMainList.SW_UPDATE_AUTO_LOG) {
                FotaSettingManager.getInstance().setAutoLog(checkedStatus);
            } else if (propertyId == EngModeHmiConstants.EngModeMainList.SW_UPDATE_VCPU_UPDATE) {
                FotaSettingManager.getInstance().setVcpuUpdate(checkedStatus);
            } else if (propertyId == EngModeHmiConstants.EngModeMainList.SW_UPDATE_PACKAGE_FORMAT_VER_CHECK) {
                FotaSettingManager.getInstance().setPkgFormatVerCheck(checkedStatus);
            } else if (propertyId == EngModeHmiConstants.EngModeMainList.FOTA_USE_DEV_SERVER) {
                FotaSettingManager.getInstance().setUseDevServer(checkedStatus);
            } else if (propertyId == EngModeHmiConstants.EngModeMainList.FOTA_CONDITION_CHECK) {
                FotaSettingManager.getInstance().setConditionCheck(checkedStatus);
            } else {
                sLogerInstance.info(EngModeLogIds.ENG_MODE_DATA_SET_TOGGLE_STATUS_INVALID);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : Object of IEngModeModelNotify.
     */
    public void addPresenterListener(IEngModeModelNotify presenterListener) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the EngMode Toggle button status.
     * @param propertyId : int - setting id.
     */
    public void setEngModeRadioGroupStatus(int propertyId, int isEnable) {
        TraceLog.entryLog();
        sLogerInstance.debug(EngModeLogIds.ENG_MODE_RADIOVALUE,
                isEnable + "radiovalue");
        if (propertyId == EngModeHmiConstants.EngModeMainList.USB_CONTROLLER_OPTIONS) {
            if (isEnable == EngModeHmiConstants.UsbDeviceController.BUILT_IN_UDC) {
                SystemProperties.set(EngModeHmiConstants.UDC, "SoC UDC");
            } else {
                SystemProperties.set(EngModeHmiConstants.UDC, "MediaHub UDC");
            }
        } else {
            sLogerInstance.warn(EngModeLogIds.ENG_MODE_DATA_SET_RADIO_GROUP_STATUS_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the EngMode Toggle button status.
     */
    public int getEngModeRadioGroupStatus() {
        TraceLog.entryLog();
        sLogerInstance.debug(EngModeLogIds.ENG_MODE_GET_RADIO_STATUS);
        int controllerStatus;
        if (SystemProperties.get("persist.sys.usb.udc").equals("SoC UDC")) {
            controllerStatus = EngModeHmiConstants.UsbDeviceController.BUILT_IN_UDC;
        } else {
            controllerStatus = EngModeHmiConstants.UsbDeviceController.MEDIAHUB_UDC;
        }
        sLogerInstance.debug(EngModeLogIds.ENG_MODE_GET_CONTROL_STATUS,
                controllerStatus + "getControlStatus");
        TraceLog.exitLog();
        return controllerStatus;
    }

    /**
     * @brief Method to set language changes in locale
     * @param languageId : Language Id.
     */
    public void setEngModeLanguageStatus(int languageId) {
        Locale locale;
        switch (languageId) {
            case EngModeHmiConstants.LanguageId.ITALIAN:
                locale = EngModeHmiConstants.LanguageLocale.ITALIAN.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.ENGLISH:
                locale = EngModeHmiConstants.LanguageLocale.ENGLISH.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.ESPANOL:
                locale = EngModeHmiConstants.LanguageLocale.ESPANOL.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.FRANCAIS:
                locale = EngModeHmiConstants.LanguageLocale.FRANCAIS.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.PORTUGUES:
                locale = EngModeHmiConstants.LanguageLocale.PORTUGUES.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.POLISH:
                locale = EngModeHmiConstants.LanguageLocale.POLISH.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.DUTCH:
                locale = EngModeHmiConstants.LanguageLocale.DUTCH.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.DEUTSCH:
                locale = EngModeHmiConstants.LanguageLocale.DEUTSCH.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.BRAZILIAN:
                locale = EngModeHmiConstants.LanguageLocale.BRAZILIAN.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.TURKISH:
                locale = EngModeHmiConstants.LanguageLocale.TURKISH.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.MEXICAN:
                locale = EngModeHmiConstants.LanguageLocale.MEXICAN.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.ENGLISH_US:
                locale = EngModeHmiConstants.LanguageLocale.ENGLISH_US.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.CANADIAN:
                locale = EngModeHmiConstants.LanguageLocale.CANADIAN.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.RUSSIAN:
                locale = EngModeHmiConstants.LanguageLocale.RUSSIAN.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.CHINESE:
                locale = EngModeHmiConstants.LanguageLocale.CHINESE.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.JAPANESE:
                locale = EngModeHmiConstants.LanguageLocale.JAPANESE.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.KOREAN:
                locale = EngModeHmiConstants.LanguageLocale.KOREAN.getLocale();
                break;
            case EngModeHmiConstants.LanguageId.ARABIC:
                locale = EngModeHmiConstants.LanguageLocale.ARABIC.getLocale();
                break;
            default:
                locale = EngModeHmiConstants.LanguageLocale.ENGLISH.getLocale();
                break;
        }

        try {
            LocalePicker.updateLocale(locale);
        } catch (SecurityException ex) {
            TraceLog.exceptionLog("Language Setting Failed:", ex);
            sLogerInstance.warn(EngModeLogIds.ENG_MODE_DATA_SET_LANGUAGE_SECURITY_EXCEPTION,
                    ex.getMessage());
        }

    }

    /**
     * @brief Method to set engMode Radio Button Status.
     * @param propertyValue  int : property id.
     */
    public void setEngModeThemesStatus(int propertyValue) {
        mThemeManager.installTheme(propertyValue);
    }

    /**
     * @brief Method to get Security Serial Number.
     * @return List of String : Security Serial Number.
     */
    private String getSecuritySerialNo() {
        TraceLog.entryLog();
        String seqSerialNo = ENGMODE_DEFAULT_VALUE;
        File serialFile = new File(EngModeHmiConstants.SECURITY_SERIAL_FILE_PATH);
        StringBuilder stringBuilder = new StringBuilder();
        if (serialFile.exists()) {
            try (FileReader fileReader = new FileReader(serialFile);
                 BufferedReader bufferedReader = new BufferedReader(fileReader)) {
                String line;
                while ((line = bufferedReader.readLine()) != null) {
                    stringBuilder.append(line);
                }
                if (stringBuilder.length() != 0) {
                    seqSerialNo = stringBuilder.toString();
                    sLogerInstance.debug(EngModeLogIds.ENG_MODE_SECURITY_SERIAL_FILE_DATA, seqSerialNo);
                } else {
                    sLogerInstance.debug(EngModeLogIds.ENG_MODE_SECURITY_SERIAL_FILE_EMPTY_DATA);
                }
            } catch (IOException e) {
                sLogerInstance.debug(EngModeLogIds.ENG_MODE_SECURITY_SERIAL_FILE_READ_IO_EXCEPTION,
                        e.getMessage());
            }
        } else {
            sLogerInstance.debug(EngModeLogIds.ENG_MODE_SECURITY_SERIAL_FILE_NOT_FOUND);
        }

        TraceLog.exitLog();
        return seqSerialNo;
    }
}
