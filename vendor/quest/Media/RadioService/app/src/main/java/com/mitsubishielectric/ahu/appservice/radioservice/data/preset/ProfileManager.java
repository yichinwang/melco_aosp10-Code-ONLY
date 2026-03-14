/**
 * @file       ProfileManager.java
 * @brief      This class is for Personal Account Manager interaction.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lasitha M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.preset;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.IS_DEFAULT_PRESET;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.JSON_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ONE_VALUE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.SXM_KEY_CHANNEL_CONTENT;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.TAG;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ZERO_VALUE;

import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.Resources;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.R;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.DabAnnouncementCategoryData;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioUtils;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SettingsValueConstants;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief This is Radio Personal Account Manager class which
 *        interact with Personal Account for preset storage.
 */
public class ProfileManager {

    /**
     * Constant to indicate key for StationIdInfo band to store in personal account.
     */
    private static final String RADIO_KEY_STATION_ID_BAND = "station_id_band";

    /**
     * Constant to keep content provider tag.
     */
    private static final String CONTENT_PROVIDER_TAG = "content://";

    /**
     * Constant to indicate key for stationidinfo object to store in personal account.
     */
    private static final String RADIO_KEY_STATION_ID_INFO_OBJ = "stationidinfo";

    /**
     * Constant to indicate key for ensembleinfo object to store in personal account.
     */
    private static final String RADIO_KEY_ENSEMBLE_INFO_OBJ = "ensembleinfo";

    /**
     * Constant to indicate key for dabcomponentinfo object to store in personal account.
     */
    private static final String RADIO_KEY_DAB_COMPONENT_INFO_OBJ = "dabcomponentinfo";

    /**
     * Constant to indicate key for dabserviceinfo object to store in personal account.
     */
    private static final String RADIO_KEY_DAB_SERVICE_INFO_OBJ = "dabserviceinfo";

    /**
     * Constant to indicate key for stationinfo object to store in personal account.
     */
    private static final String RADIO_KEY_STATION_INFO_OBJ = "stationinfo";

    /**
     * Constant to indicate key for preset list to store in personal account.
     */
    private static final String RADIO_KEY_PRESET_LIST = "preset_list";

    /**
     * Constant to indicate key for radio setiings to store in personal account.
     */
    private static final String RADIO_KEY_RADIO_SETTING_LIST = "radio_settings_list";

    /**
     * Constant to indicate key for radio station info to store in personal account.
     */
    private static final String RADIO_KEY_RADIO_STATION_INFO = "radio_station_info";

    /**
     * Constant to indicate key for Ensemble id band to store in personal account.
     */
    private static final String RADIO_KEY_ENSEMBLE_ID_BAND = "ensemble_id_band";

    /**
     * Constant to indicate key for Ensemble name band to store in personal account.
     */
    private static final String RADIO_KEY_ENSEMBLE_NAME_BAND = "ensemble_name_band";

    /**
     * Constant to indicate key for Ensemble short name band to store in personal account.
     */
    private static final String RADIO_KEY_ENSEMBLE_SHORT_NAME_BAND = "ensemble_short_name_band";

    /**
     * Constant to indicate key for dab component label band to store in personal account.
     */
    private static final String RADIO_KEY_DAB_COMPONENT_LABEL_BAND = "dab_component_label_band";

    /**
     * Constant to indicate key for dab component SCIdSType band to store in personal account.
     */
    private static final String RADIO_KEY_DAB_COMPONENT_SCID_BAND = "dab_component_scid_band";

    /**
     * Constant to indicate key for dab component Short Label band to store in personal account.
     */
    private static final String RADIO_KEY_DAB_COMPONENT_SHORT_LABEL_BAND = "dab_component_short_label_band";

    /**
     * Constant to indicate key for dab component primary id band to store in personal account.
     */
    private static final String RADIO_KEY_DAB_COMPONENT_PRIMARY_ID_BAND = "dab_component_primary_id_band";

    /**
     * Constant to indicate key for Dab service id band to store in personal account.
     */
    private static final String RADIO_KEY_DAB_SERVICE_ID_BAND = "dab_service_id_band";

    /**
     * Constant to indicate key for dab service label band to store in personal account.
     */
    private static final String RADIO_KEY_DAB_SERVICE_LABEL_BAND = "dab_service_label_band";

    /**
     * Constant to indicate key for dab service Short Label band to store in personal account.
     */
    private static final String RADIO_KEY_DAB_SERVICE_SHORT_LABEL_BAND = "dab_service_short_label_band";

    /**
     * Constant to store string variable used to log when cursor is null.
     */
    private static final String PROFILE_MANAGER_LOG_STRING_CURSOR_NULL = "cursor is null";

    /**
     * Constant to store string variable used to log when contentUri is null.
     */
    private static final String PROFILE_MANAGER_LOG_STRING_CONTENT_URI_NULL = "contentUri is null";

    /**
     * Constant to store string variable used to log when unhandled case.
     */
    private static final String PROFILE_MANAGER_LOG_STRING_UNHANDLED_CASE = "unhandled case";

    /**
     * Constant to store string variable used to log when parse JSON data.
     */
    private static final String PROFILE_MANAGER_LOG_STRING_PARSE_JSON_DATA = "parseJsonData: ";

    /**
     * Constant to store string variable used to log when parse JSON string.
     */
    private static final String PROFILE_MANAGER_LOG_STRING_PARSE_JSON_STRING = "json string : ";

    /**
     * Constant for keeping the EIK sub retry count.
     */
    private static final int PA_RETRY_COUNT = 5;

    /**
     * Member variable for keeping the instance of ProfileManager.
     */
    private static ProfileManager sProfileManager;

    /**
     * Constant to indicate personal account update no change.
     */
    private static final int ACCOUNT_NO_CHANGE = 1;

    /**
     * Constant to indicate personal account update success.
     */
    private static final int ACCOUNT_UPDATE_SUCCESS = 2;

    /**
     * Variable to store preset maximum count.
     */
    private int mPresetCount = RadioConstants.PresetCount.MARKET_TYPE_LATAM;

    /**
     * Variable to represent application context.
     */
    private Context mContext;

    /**
     * Instance of RadioServiceManager.
     */
    private RadioServiceManager mRadioServiceManager;
    /**
     * Member variable for keeping the instance of IPersonalAccountUtilInterface class.
     */
    private IPersonalAccountUtilInterface mPersonalAccountUtilInterface;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of IPersonalAccountListenerService class.
     */
    private IPersonalAccountListenerService mPersonalAccountListenerService;

    /**
     * Member variable for keeping the instance of PersonalAccountServiceConnection.
     */
    private PersonalAccountServiceConnection mPersonalAccountServiceConnection = new
            PersonalAccountServiceConnection();

    /**
     * Member variable for keeping the instance of IPersonalAccountListenerClass.
     */
    private IPersonalAccountListenerClass mIPersonalAccountListenerClass = new
            IPersonalAccountListenerClass();

    /**
     * Member variable for keeping the instance of PersonalAccountConnectedProfileListener.
     */
    private PersonalAccountConnectedProfileListener mPersonalAccountConnectedProfileListener = new
            PersonalAccountConnectedProfileListener();

    /**
     * Member variable to keep last saved station info to current profile.
     */
    private StationInfo mLastSavedStationInfo;

    /**
     * Member variable to keep preset item from profile manager
     */
    private List<PresetList> mParsePresetList = new ArrayList<>();

    /**
     * Member variable to store profile cache hash-map data
     */
    private HashMap<String, String> mProfileCache = new HashMap<>();

    /**
     * Member variable for keeping the instance of Handler
     */
    private Handler mKeyHandler;

    /**
     * Member variable for synchronizing mParsePresetList
     */
    private final Object mLock = new Object();

    /**
     * @brief Constructor for ProfileManager class.
     */
    public ProfileManager() {
        TraceLog.entryLog();
        mKeyHandler = new Handler(Looper.getMainLooper());
        mRadioServiceManager = RadioServiceManager.getRadioServiceManagerInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the ProfileManager instance.
     * @return ProfileManager : return the ProfileManager instance.
     */
    public static synchronized ProfileManager getProfileManagerInstance() {
        TraceLog.entryLog();
        if (sProfileManager == null) {
            synchronized (ProfileManager.class) {
                if (sProfileManager == null) {
                    sProfileManager = new ProfileManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "ProfileManager instance is not null");
        }
        TraceLog.exitLog();
        return sProfileManager;
    }

    /**
     * @brief  This method is called when initializing the profile manager.
     * @param context : Application context.
     * @param sourceNotifications : Object of SourceNotifications class.
     */
    public void init(Context context, SourceNotifications sourceNotifications) {
        TraceLog.entryLog();
        mRadioServiceManager = RadioServiceManager.getRadioServiceManagerInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mContext = context;
        mSourceNotifications = sourceNotifications;
        mSourceNotifications.onPresetChanged(RadioConstants.Band.BAND_FM, RadioConstants.INDEX, null);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store default values of presets to personal account.
     */
    private void storeDefaultValuestoPersonalAccount()  {
        TraceLog.entryLog();
        try {
            // Store data to personal account.
            if (isDefaultPresetRegion()) {
                String defaultJson = getJsonData();
                TraceLog.log(Log.INFO, RadioConstants.TAG, "preset list Json: " + defaultJson);
                savePresetData(defaultJson);
                setIsPresetDefault(true);
                mLogUtility.info(RadioServiceLogIds.PRF_MNGR_PRESET_REGION,
                        "is Default Preset Region");
            } else {
                mLogUtility.info(RadioServiceLogIds.PRF_MNGR_PRESET_REGION,
                        "not Default Preset Region");
                mPresetCount = RadioUtils
                        .getTotalPresetCount(mRadioServiceManager.getMarketType(), mContext);
                ArrayList<PresetList> mPresetArrayList = new ArrayList<>();
                // List update with default value.
                for (int presetIndex = RadioConstants.PRESET_START_INDEX;
                     presetIndex < mPresetCount; presetIndex++) {
                    // List to update.
                    PresetList presetList = new PresetList();
                    presetList.setPresetIndex(presetIndex + RadioConstants.PRESET_INDEX_ADDITION_FACTOR);
                    presetList.setSourceType(RadioConstants.INVALID_VALUE);
                    // Radio

                    presetList.setBand(RadioConstants.INVALID_VALUE);
                    presetList.setFrequency(RadioConstants.INVALID_VALUE);

                    DabServiceInfo dabServiceInfo = new DabServiceInfo();
                    dabServiceInfo.setLabel(RadioConstants.EMPTY_STRING);

                    StationInfo stationInfo = new StationInfo();
                    stationInfo.setDabServiceInfo(dabServiceInfo);
                    presetList.setStationInfo(stationInfo);

                    StationIdInfo stationIdInfo = new StationIdInfo();
                    stationIdInfo.setBand(RadioConstants.INVALID_VALUE);
                    stationIdInfo.setPhysicalidtype(RadioConstants.INVALID_VALUE);
                    stationIdInfo.setPhysicalid(RadioConstants.INVALID_VALUE);
                    stationIdInfo.setLogicalidtype(RadioConstants.INVALID_VALUE);
                    stationIdInfo.setLogicalid(RadioConstants.INVALID_VALUE);
                    presetList.setId(stationIdInfo);
                    presetList.setPresetKey(RadioConstants.INVALID_VALUE);
                    presetList.setSourceType(RadioConstants.INVALID_VALUE);
                    ChannelContent channelContent = new ChannelContent();
                    channelContent.setChannelName("");
                    channelContent.setChannelLogo("");
                    channelContent.setContentType(RadioConstants.INVALID_VALUE);
                    channelContent.setChannelNum(RadioConstants.INVALID_VALUE);
                    channelContent.setChannelAvailability(false);
                    channelContent.setWSID(RadioConstants.INVALID_VALUE);
                    channelContent.setHomeTeamKey("");
                    channelContent.setHomeTeamLeague(RadioConstants.INVALID_VALUE);
                    channelContent.setHomeTeamId(RadioConstants.INVALID_VALUE);
                    presetList.setChannelContent(channelContent);
                    presetList.setBroadcastId(RadioConstants.INVALID_VALUE);
                    mPresetArrayList.add(presetList);
                }
                String defaultJson = createDefaultPresetJsonData(mPresetArrayList);
                savePresetData(defaultJson);
                setIsPresetDefault(false);
            }
        } catch (JSONException e) {
            TraceLog.exceptionLog(JSON_EXCEPTION, e);
        } catch (IOException e) {
            TraceLog.exceptionLog("IOException", e);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Exception occurred : " + e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind with personal account service.
     */
    public void bindServices() {
        TraceLog.entryLog();
        Intent profileServiceIntent = new Intent();

        profileServiceIntent.setAction(PersonalAccountListenerConstants.SERVICE_BIND_ACTION);
        profileServiceIntent.setClassName(PersonalAccountListenerConstants
                        .PROFILE_SERVICE_PACKAGE_NAME,
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                        + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);
        profileServiceIntent.putExtra(PersonalAccountListenerConstants.BINDER_TYPE,
                PersonalAccountListenerConstants.BINDER_DEFAULT_TYPE);
        boolean bRet = mContext.bindService(profileServiceIntent,
                mPersonalAccountServiceConnection, Context.BIND_AUTO_CREATE);
        mLogUtility.info(RadioServiceLogIds.PROF_MNGR_PERSONAL_ACCT_SERVICE_BIND, bRet);

        if (bRet) {
            TraceLog.log(Log.DEBUG, RadioConstants.TAG, "Personal account bind success");
        } else {

            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Personal account bind fail");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle connection and disconnection status between Radioservice and Personal account.
     */
    private class PersonalAccountServiceConnection implements ServiceConnection {

        /**
         * @brief Method to indicate personal account service is connected.
         * @param name : component name
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.log(Log.DEBUG, RadioConstants.TAG, "onServiceConnected");
            mLogUtility.info(RadioServiceLogIds.PROF_MNGR_PERSONAL_ACCT_SERVICE_CONNECTED);
            RadioCommonInfo.getInstance().setRadioPersonalAccountStatus(false);
            mPersonalAccountListenerService
                    = IPersonalAccountListenerService.Stub.asInterface(service);

            try {
                mPersonalAccountUtilInterface = mPersonalAccountListenerService.registerUtilInterfaces();
                mPersonalAccountListenerService.registerCallBack(mIPersonalAccountListenerClass);
                mPersonalAccountListenerService
                        .registerCallBackForCloudData(mPersonalAccountConnectedProfileListener);
                mPersonalAccountUtilInterface = mPersonalAccountListenerService.registerUtilInterfaces();
            } catch (RemoteException e) {
                TraceLog.exceptionLog(JSON_EXCEPTION, e);
            }
        }

        /**
         * @brief Method to indicate personal account service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            try {
                mLogUtility.info(RadioServiceLogIds.PROF_MNGR_PERSONAL_ACCT_SERVICE_DISCONNECTED);
                TraceLog.log(Log.DEBUG, RadioConstants.TAG, "onServiceDisconnected");
                mPersonalAccountListenerService.unregisterCallback(mIPersonalAccountListenerClass);
                mPersonalAccountListenerService
                        .unregisterCallbackForCloudData(mPersonalAccountConnectedProfileListener);
                RadioCommonInfo.getInstance().setRadioPersonalAccountStatus(false);
                mPersonalAccountListenerService = null;
                mPersonalAccountUtilInterface = null;
            } catch (RemoteException e) {
                TraceLog.exceptionLog(JSON_EXCEPTION, e);
            }
        }
    }

    /**
     * @brief Contains property name corresponding with property value
     * @return HashMap : map list of property value.
     */
    public ArrayMap<Integer, Integer> settingsValueMapConstant() {
        TraceLog.entryLog();
        ArrayMap<Integer, Integer> map = new ArrayMap<>();
        int countryCode = RadioCommonInfo.getInstance().getCountryCode();
        int region = RadioCommonInfo.getInstance()
                .getRegionFromProxiCountryCode();
        mLogUtility.info(RadioServiceDabLogIds.COUNTRY_CODE, countryCode);
        mLogUtility.info(RadioServiceDabLogIds.REGION_STATUS, region);
        map.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        if (region == RadioConstants.Region.REGION_VENDOR_EUROPE
                || region == RadioConstants.Region.REGION_VENDOR_AUSTRALIA
                || (region == RadioConstants.Region.REGION_VENDOR_ROW
                && RadioCommonInfo.getInstance().getIsRadioSetupSupported())
        ) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, " AF enable");
            map.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES, RadioConstants.ONE_VALUE);
            map.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY, RadioConstants.ONE_VALUE);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, " AF disable");
            map.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES, RadioConstants.ZERO_VALUE);
            map.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY, RadioConstants.ONE_VALUE);
        }

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES, RadioConstants.ONE_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES, RadioConstants.ZERO_VALUE);

        if (countryCode == RadioConstants.ProxiCountryCodeRow.UNITED_ARAB_EMIRATES) {
            map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES, RadioConstants.ZERO_VALUE);
            map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY, RadioConstants.ONE_VALUE);
        } else if (RadioCommonInfo.getInstance().getIsFmSupportedRegion()) {
            map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES, RadioConstants.ONE_VALUE);
            map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY, RadioConstants.ZERO_VALUE);
        } else {
            map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES, RadioConstants.ZERO_VALUE);
            map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY, RadioConstants.ZERO_VALUE);
        }
        DabAnnouncementCategoryData.getInstance().setDefaultData();
        TraceLog.exitLog();
        return map;
    }

    /**
     * @brief Method to handle notification from personal account to indicate change in personal account.
     */
    class IPersonalAccountListenerClass extends IPersonalAccountListener.Stub {

        /**
         * @brief Call back to notify Personal account change.
         * @param updateStatus : Variable to indicate the status of update.
         * @throws RemoteException : remote exception.
         */
        @Override
        public void notifyPersonalAccountChange(int updateStatus) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(RadioServiceLogIds.PROF_MNGR_PERSONAL_ACCT_CHANGE, updateStatus);
            getAccountId();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "notifyPersonalAccountChange: "
                    + updateStatus);
            if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING
                    || updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_SWITCHING) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Account Changing");
                RadioCommonInfo.getInstance().setProfileSwitchedStatus(true);
            } else if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Account Loaded");
                mLogUtility.info(RadioServiceLogIds.RADIO_SRV_NOTIFY_PERSONAL_ACCOUNT_LOADED, updateStatus);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "onRadioPersonalAccountReady");

                mLastSavedStationInfo = null;
                if (!RadioCommonInfo.getInstance().getRadioPersonalAccountStatus()) {
                    RadioCommonInfo.getInstance().setRadioPersonalAccountStatus(true);
                    mSourceNotifications.onRadioPersonalAccountReady();
                }
                //Loading settings data and update cache list
                loadSettingsData();
                setRadioStationInfo();
                initProfileCache();
            } else if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Account data loaded");
                mLogUtility.info(RadioServiceLogIds.RADIO_SRV_NOTIFY_PERSONAL_ACCOUNT_DATA_LOADED, updateStatus);
                mSourceNotifications.onPresetChanged(RadioConstants.Band.BAND_FM, RadioConstants.INDEX, null);
                //Loading settings data and update cache list
                loadSettingsData();
                setRadioStationInfo();
                initProfileCache();
                if (RadioCommonInfo.getInstance() != null && RadioCommonInfo.getInstance().getSeekProgress()) {
                    RadioBandManager.getInstance().cancelSeek();
                }
                if (RadioCommonInfo.getInstance() != null && RadioCommonInfo.getInstance().getFastSeekProgress()) {
                    RadioBandManager.getInstance().cancelTuneScan();
                }
                if (RadioCommonInfo.getInstance() != null) {
                    RadioServiceManager.getRadioServiceManagerInstance().cancelRequestScanStationList();
                }
                if (RadioCommonInfo.getInstance().getAnnouncementStatus()) {
                    RadioServiceManager.getRadioServiceManagerInstance().cancelCurrentAnnouncement();
                }
                if (RadioCommonInfo.getInstance().getPresetCount() != ZERO_VALUE) {
                    savePresetCount(RadioCommonInfo.getInstance().getPresetCount());
                }
            } else if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET) {
                storeDefaultValuestoPersonalAccount();
                mSourceNotifications.onPresetChanged(RadioConstants.Band.BAND_FM, RadioConstants.INDEX, null);
                //Update settings with default values
                RadioServiceManager.getRadioServiceManagerInstance()
                        .getAnnouncementType(settingsValueMapConstant());
            } else {

                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "unhandled case " + updateStatus);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to initialize preset cache data
     */
    public void initProfileCache() {
        TraceLog.entryLog();
        mProfileCache.clear();
        mProfileCache.put(RadioConstants.PRESET_DATA, getPresetData());
        mLogUtility.info(RadioServiceLogIds.PRESET_DATA_SAVED_TO_CACHE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load settings data and update cache.
     */
    private void loadSettingsData() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.PMNG_LOAD_SETING_DATA);
        ArrayMap<Integer, Integer> announcementList = getRadioSettingsList();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "announcementList :  "
                + announcementList);
        if (announcementList != null && announcementList.size() != RadioConstants.ZERO_VALUE) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "SETTINGS LIST: "
                    + announcementList.size());
            if (RadioCommonInfo.getInstance().getDabPresenceUpdateStatusCheck()) {
                RadioServiceManager.getRadioServiceManagerInstance().getAnnouncementType(announcementList);
            } else {
                SettingsValueConstants.getInstance().setSettings(announcementList);
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "NULL LIST :  ");
            if (RadioCommonInfo.getInstance().getDabPresenceUpdateStatusCheck()) {
                RadioServiceManager.getRadioServiceManagerInstance()
                        .getAnnouncementType(settingsValueMapConstant());
            } else {
                SettingsValueConstants.getInstance().setSettings(settingsValueMapConstant());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store preset data to personal account.
     * @param presetData : data to store in personal account.
     */
    public void savePresetData(String presetData) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.PROF_MNGR_SAVE_PRESET_DATA, presetData.length());
        final String presetUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(presetUrl);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, presetData);
        int updatedStatus = mContext.getContentResolver().update(contentUri, contentValues,
                null, null);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "profilePropertyData updatedStatus: " + updatedStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get account id.
     * @return accountId : Account ID.
     */
    private int getAccountId() {
        int accountId = RadioConstants.INVALID_VALUE;
        try {
            if (mPersonalAccountUtilInterface != null) {
                accountId = mPersonalAccountUtilInterface.getActiveAccountId();
                mLogUtility.info(RadioServiceLogIds.PROF_MNGR_SAVE_PRESET_DATA, "Account id " + accountId);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Profile name_JSONException: ", e);
        }
        return accountId;
    }

    /**
     * @brief Method to get preset data freom personal account.
     */
    public String getPresetData() {
        TraceLog.entryLog();
        String presetData = null;
        final String presetUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(presetUrl);
        if (contentUri != null) {
            Cursor cursor = mContext.getContentResolver().query(contentUri, null, null,
                    new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null);
            if (cursor == null) {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, PROFILE_MANAGER_LOG_STRING_CURSOR_NULL);
                if (mProfileCache.containsKey(RadioConstants.PRESET_DATA)) {
                    presetData = mProfileCache.get(RadioConstants.PRESET_DATA);
                } else {
                    mLogUtility.warn(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "cache empty");
                }
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        do {
                            presetData = cursor.getString(cursor.getColumnIndex(
                                    PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        } while (cursor.moveToNext());
                    } else {
                        mLogUtility.warn(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL,
                                "Else:cursor is not null ");
                    }
                } finally {
                    cursor.close();
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, PROFILE_MANAGER_LOG_STRING_CONTENT_URI_NULL);
        }
        TraceLog.exitLog();
        return presetData;
    }

    /**
     * @brief Method to store radio settings data to personal account.
     * @param radioSettingsData : data to store in personal account.
     */
    public void saveRadioSettingsData(String radioSettingsData) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.PMNG_SAVE_RADIO_SETTING_DATA, radioSettingsData);
        final String radioSettingsUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(radioSettingsUrl);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                RadioConstants.PERSONAL_ACNT_KEY_FOR_RADIO_SETTINGS);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, radioSettingsData);
        mContext.getContentResolver().update(contentUri, contentValues,
                null, null);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get radio settings data to personal account.
     * @return String : Settings data in string format.
     */
    public String getRadioSettingsData() {
        TraceLog.entryLog();
        String radioSettingsData = null;
        final String presetUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(presetUrl);
        if (contentUri != null) {
            Cursor cursor = mContext.getContentResolver().query(contentUri, null, null,
                    new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_RADIO_SETTINGS}, null);
            if (cursor == null) {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, PROFILE_MANAGER_LOG_STRING_CURSOR_NULL);
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        do {
                            radioSettingsData = cursor.getString(cursor.getColumnIndex(
                                    PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        } while (cursor.moveToNext());
                    } else {
                        mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                PROFILE_MANAGER_LOG_STRING_UNHANDLED_CASE);
                    }
                } finally {
                    cursor.close();
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, PROFILE_MANAGER_LOG_STRING_CONTENT_URI_NULL);
        }
        mLogUtility.info(RadioServiceDabLogIds.PMNG_GET_RADIO_SETTING_DATA, radioSettingsData);
        TraceLog.exitLog();
        return radioSettingsData;
    }

    /**
     * @brief Method to create JSON string for storing radio setting details to personal account.
     * @param settingsValue : List of radio setting list.
     * @return String : String value of jsonObj.
     * @throws JSONException : JSON exception.
     */
    public String createRadioSettingsJsonData(ArrayMap<Integer, Integer> settingsValue) throws JSONException {
        TraceLog.entryLog();
        JSONObject radioSettingsObj = new JSONObject();
        // set default value
        radioSettingsObj.put(RadioConstants.RADIO_TRAFFIC_ANNOUNCEMENT_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_ANNOUNCEMENT_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES));
        radioSettingsObj.put(RadioConstants.RADIO_ALTERNATIVE_FREQUENCY_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES));
        radioSettingsObj.put(RadioConstants.RADIO_REGIONAL_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_ALARM,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_EVENT_ANNOUNCEMENT_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_FINANCIAL_REPORT_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_NEWS_FLASH_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_PROGRAM_INFORMATION_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_SPECIAL_EVENT_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_SPORT_REPORT_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_TRANSPORT_FLASH_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_WARNING_ANNOUNCEMENT_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_WEATHER_FLASH_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES));
        radioSettingsObj.put(RadioConstants.RADIO_DAB_SELECT_ALL_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES));
        if (settingsValue.containsKey(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES)) {
            radioSettingsObj.put(RadioConstants.RADIO_EMERGENCY_ALARM_RES,
                    settingsValue.get(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES));
        }
        radioSettingsObj.put(RadioConstants.RADIO_SLIDE_SHOW_SETTINGS_TYPE_RES,
                settingsValue.get(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES));
        JSONObject jsonObj = new JSONObject();
        JSONArray jsonArr = new JSONArray();
        jsonArr.put(radioSettingsObj);
        jsonObj.put(RADIO_KEY_RADIO_SETTING_LIST, jsonArr);
        mLogUtility.info(RadioServiceDabLogIds.PMNG_CREATE_RADIO_SETUP_DATA, jsonObj.toString());
        TraceLog.exitLog();
        return jsonObj.toString();
    }

    /**
     * @brief Method to parse Json data from personal account service.
     * @param radioSettingsData : radio setting data to parse.
     * @throws JSONException : Json exception.
     */
    public synchronized ArrayMap<Integer, Integer> parseRadioSettingsJsonData(String radioSettingsData)
            throws JSONException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.PMNG_PARSE_DATA, radioSettingsData);
        ArrayMap<Integer, Integer> radioSettingsValues = new ArrayMap<>();
        if (radioSettingsData != null) {
            JSONObject jsonObject = new JSONObject(radioSettingsData);
            if (jsonObject.has(RADIO_KEY_RADIO_SETTING_LIST)) {
                JSONArray jArray = jsonObject.getJSONArray(RADIO_KEY_RADIO_SETTING_LIST);
                TraceLog.log(Log.DEBUG, RadioConstants.TAG, PROFILE_MANAGER_LOG_STRING_PARSE_JSON_DATA
                        + jArray);
                for (int radioSettingIndex = RadioConstants.RADIO_SETTING_START_INDEX; radioSettingIndex
                        < jArray.length(); radioSettingIndex++) {
                    JSONObject obj = jArray.getJSONObject(radioSettingIndex);
                    if (!RadioCommonInfo.getInstance().getIsRadioSetupSupported()) {
                        radioSettingsValues = clearRadioSettingsCache();
                    } else if (RadioCommonInfo.getInstance().getDabPresenceUpdateStatusCheck()
                            && !RadioCommonInfo.getInstance().getDabPresence()) {
                        radioSettingsValues = clearDabSettings(obj);
                    } else {
                        radioSettingsValues = convertJsonToSettingsData(obj);
                    }
                }
                TraceLog.log(Log.DEBUG, RadioConstants.TAG,
                        PROFILE_MANAGER_LOG_STRING_PARSE_JSON_STRING + jArray);
            }
        }
        TraceLog.exitLog();
        return radioSettingsValues;
    }

    /**
     * @brief Method to convert json object to setting array
     * @param obj               : json object
     * @return ArrayMap         : Converted Setting array
     * @throws JSONException    : Json exception.
     */
    private ArrayMap<Integer, Integer> convertJsonToSettingsData(JSONObject obj) throws JSONException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.DAB_PROFILE_TYPE, "with DAB");
        ArrayMap<Integer, Integer> radioSettingsValues = new ArrayMap<>();
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES,
                obj.getInt(RadioConstants.RADIO_TRAFFIC_ANNOUNCEMENT_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES,
                obj.getInt(RadioConstants.RADIO_DAB_ANNOUNCEMENT_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES,
                obj.getInt(RadioConstants.RADIO_ALTERNATIVE_FREQUENCY_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES,
                obj.getInt(RadioConstants.RADIO_REGIONAL_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES,
                obj.getInt(RadioConstants.RADIO_DAB_ALARM));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES,
                obj.getInt(RadioConstants.RADIO_EMERGENCY_ALARM_RES));
        int countryCode = RadioCommonInfo.getInstance().getCountryCode();
        if (countryCode == RadioConstants.ProxiCountryCodeRow.UNITED_ARAB_EMIRATES) {
            radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY,
                    RadioConstants.ONE_VALUE);
        } else {
            radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY,
                    RadioConstants.ZERO_VALUE);
        }
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES,
                obj.getInt(RadioConstants.RADIO_DAB_EVENT_ANNOUNCEMENT_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES,
                obj.getInt(RadioConstants.RADIO_DAB_FINANCIAL_REPORT_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES,
                obj.getInt(RadioConstants.RADIO_DAB_NEWS_FLASH_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES,
                obj.getInt(RadioConstants.RADIO_DAB_PROGRAM_INFORMATION_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES,
                obj.getInt(RadioConstants.RADIO_DAB_SPECIAL_EVENT_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES,
                obj.getInt(RadioConstants.RADIO_DAB_SPORT_REPORT_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES,
                obj.getInt(RadioConstants.RADIO_DAB_TRANSPORT_FLASH_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES,
                obj.getInt(RadioConstants.RADIO_DAB_WARNING_ANNOUNCEMENT_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES,
                obj.getInt(RadioConstants.RADIO_DAB_WEATHER_FLASH_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES,
                obj.getInt(RadioConstants.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY,
                RadioConstants.ONE_VALUE);

        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES,
                obj.getInt(RadioConstants.RADIO_SLIDE_SHOW_SETTINGS_TYPE_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_AVAILABILITY,
                RadioConstants.ONE_VALUE);

        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES,
                obj.getInt(RadioConstants.RADIO_DAB_SELECT_ALL_RES));
        TraceLog.exitLog();
        return radioSettingsValues;
    }

    /**
     * @brief Method to convert clear all dab settings when dab is not present
     * @param obj               : json object
     * @return ArrayMap         : Converted Setting array
     * @throws JSONException    : Json exception.
     */
    private ArrayMap<Integer, Integer> clearDabSettings(JSONObject obj) throws JSONException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.DAB_PROFILE_TYPE, "without DAB");
        ArrayMap<Integer, Integer> radioSettingsValues = new ArrayMap<>();
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES,
                obj.getInt(RadioConstants.RADIO_TRAFFIC_ANNOUNCEMENT_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES,
                obj.getInt(RadioConstants.RADIO_ALTERNATIVE_FREQUENCY_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES,
                obj.getInt(RadioConstants.RADIO_REGIONAL_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY,
                ZERO_VALUE);

        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES,
                obj.getInt(RadioConstants.RADIO_SLIDE_SHOW_SETTINGS_TYPE_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_AVAILABILITY,
                ZERO_VALUE);

        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES,
                obj.getInt(RadioConstants.RADIO_EMERGENCY_ALARM_RES));
        int countryCode = RadioCommonInfo.getInstance().getCountryCode();
        if (countryCode == RadioConstants.ProxiCountryCodeRow.UNITED_ARAB_EMIRATES) {
            radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY,
                    RadioConstants.ONE_VALUE);
        } else {
            radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY,
                    RadioConstants.ZERO_VALUE);
        }
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES,
                ZERO_VALUE);
        TraceLog.exitLog();
        return radioSettingsValues;
    }

    /**
     * @brief Method to convert clear all settings when Radio Setup is not present
     * @return ArrayMap         : Converted Setting array
     * @throws JSONException    : Json exception.
     */
    public ArrayMap<Integer, Integer> clearRadioSettingsCache() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.DAB_PROFILE_TYPE, "without Radio setup");
        ArrayMap<Integer, Integer> radioSettingsValues = new ArrayMap<>();
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES,
                ZERO_VALUE);
        if (RadioCommonInfo.getInstance().getIsFmSupportedRegion()) {
            radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES,
                    ONE_VALUE);
        } else {
            radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES,
                    ZERO_VALUE);
        }
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES,
                ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY,
                ZERO_VALUE);
        TraceLog.exitLog();
        return radioSettingsValues;
    }

    /**
     * @brief Method to get the radio settings list
     * @return List : list of items
     */
    public ArrayMap<Integer, Integer> getRadioSettingsList() {
        TraceLog.entryLog();
        ArrayMap<Integer, Integer> parseRadioSettingsList = new ArrayMap<>();
        //Load settings data from profile
        String radioSettingsData = getRadioSettingsData();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "radioSettingsData :  "
                + radioSettingsData);
        mLogUtility.info(RadioServiceDabLogIds.DAB_PRESENCE_STATUS,
                RadioCommonInfo.getInstance().getDabPresence());
        if (radioSettingsData != null) {
            try {
                parseRadioSettingsList = parseRadioSettingsJsonData(radioSettingsData);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "parseRadioSettingsList :  "
                        + parseRadioSettingsList);
            } catch (JSONException e) {
                TraceLog.exceptionLog(JSON_EXCEPTION, e);
            }

        }
        mLogUtility.info(RadioServiceDabLogIds.PMNG_RADIO_SETTING_LIST, parseRadioSettingsList.toString());
        TraceLog.exitLog();
        return parseRadioSettingsList;
    }

    /**
     * @brief Method to create JSON string for storing preset details to personal account.
     * @param presetList : List of preset list.
     * @return String : String value of jsonObj.
     * @throws JSONException : JSON exception.
     */
    public String createMixedPresetJsonData(List<PresetList> presetList) throws JSONException {
        TraceLog.entryLog();
        JSONArray jsonArr = new JSONArray();
        JSONObject jsonObj = new JSONObject();
        for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                < presetList.size(); presetIndex++) {
            JSONObject presetObj = new JSONObject();
            if (RadioConstants.PRESET_SOURCE_RADIO == presetList.get(presetIndex).getSourceType()) {
                presetObj.put(RadioConstants.RADIO_KEY_BAND, presetList.get(presetIndex).getBand());
                presetObj.put(RadioConstants.RADIO_KEY_FREQUENCY, presetList.get(presetIndex)
                        .getFrequency());
                presetObj.put(RadioConstants.RADIO_KEY_BROADCAST_ID, presetList.get(presetIndex)
                        .getBroadcastId());
                presetObj.put(RadioConstants.COLUMN_PRESET_INDEX, presetList.get(presetIndex)
                        .getPresetIndex());
                presetObj.put(RadioConstants.RADIO_KEY_STATION_NAME, presetList.get(presetIndex)
                        .getStationName());
                presetObj.put(RadioConstants.RADIO_KEY_GENRE_NAME, presetList.get(presetIndex)
                        .getGenreName());
                presetObj.put(RadioConstants.RADIO_KEY_STATION_SHORT_NAME, presetList
                        .get(presetIndex).getStationShortName());
                presetObj.put(RadioConstants.PRESET_SOURCE_TYPE, RadioConstants
                        .PRESET_SOURCE_RADIO);


                JSONObject jsonStationId = new JSONObject();
                jsonStationId.put(RADIO_KEY_STATION_ID_BAND, presetList.get(presetIndex).getId()
                        .getBand());
                jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID, presetList
                        .get(presetIndex).getId().getPhysicalid());
                jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE, presetList
                        .get(presetIndex).getId().getPhysicalidtype());
                jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID, presetList
                        .get(presetIndex).getId().getLogicalid());
                jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE, presetList
                        .get(presetIndex).getId().getLogicalidtype());
                presetObj.put(RADIO_KEY_STATION_ID_INFO_OBJ, jsonStationId);

                if (RadioConstants.Band.BAND_DAB == presetObj.getInt(RadioConstants.RADIO_KEY_BAND)) {
                    JSONObject jsonDabServiceInfo = new JSONObject();
                    jsonDabServiceInfo.put(RadioConstants.RADIO_KEY_STATION_INFO_DAB_SERVICE_INFO_LABEL,
                            presetList.get(presetIndex).getStationInfo().getDabServiceInfo().getLabel());
                    JSONObject jsonStationInfo = new JSONObject();
                    jsonStationInfo.put(RadioConstants.RADIO_KEY_DAB_SERVICE_INFO, jsonDabServiceInfo);
                    presetObj.put(RADIO_KEY_STATION_INFO_OBJ, jsonStationInfo);
                }
                if (presetList.get(presetIndex).getChannelContent() != null) {
                    presetObj.put(RadioConstants.SXM_KEY_CHANNEL_CONTENT, parseSiriusxmContent(presetList
                            .get(presetIndex).getChannelContent()));
                }
            } else if (RadioConstants.PRESET_SOURCE_SIRIUS == presetList.get(presetIndex)
                    .getSourceType()) {
                presetObj.put(RadioConstants.COLUMN_PRESET_INDEX, presetList.get(presetIndex)
                        .getPresetIndex());
                presetObj.put(RadioConstants.PRESET_SOURCE_TYPE, RadioConstants
                        .PRESET_SOURCE_SIRIUS);
                presetObj.put(RadioConstants.PRESET_KEY, presetList.get(presetIndex).getPresetKey());
                JSONObject jsonChannelContent = new JSONObject();
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_NAME, presetList
                        .get(presetIndex).getChannelContent().getChannelName());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_LOGO, presetList
                        .get(presetIndex).getChannelContent().getChannelLogo());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_NUMBER, presetList
                        .get(presetIndex).getChannelContent().getChannelNum());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_WSID, presetList
                        .get(presetIndex).getChannelContent().getWSID());
                jsonChannelContent.put(RadioConstants.SXM_TEAM_ID, presetList
                        .get(presetIndex).getChannelContent().getHomeTeamId());
                jsonChannelContent.put(RadioConstants.SXM_LEAGUE_ID, presetList
                        .get(presetIndex).getChannelContent().getHomeTeamLeague());
                jsonChannelContent.put(RadioConstants.SXM_TEAM_KEY, presetList
                        .get(presetIndex).getChannelContent().getHomeTeamKey());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_CONTENT_TYPE, presetList
                        .get(presetIndex).getChannelContent().getContentType());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_AVAILABILITY, presetList
                        .get(presetIndex).getChannelContent().getChannelAvailability());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_IS_MATURE, presetList
                        .get(presetIndex).getChannelContent().isMature());
                presetObj.put(RadioConstants.SXM_KEY_CHANNEL_CONTENT, jsonChannelContent);
            } else {
                presetObj.put(RadioConstants.PRESET_SOURCE_TYPE, RadioConstants.INVALID_VALUE);
                // set Radio station default values
                presetObj.put(RadioConstants.RADIO_KEY_BAND, presetList.get(presetIndex).getBand());
                presetObj.put(RadioConstants.RADIO_KEY_FREQUENCY, presetList.get(presetIndex)
                        .getFrequency());
                presetObj.put(RadioConstants.RADIO_KEY_BROADCAST_ID, presetList.get(presetIndex)
                        .getBroadcastId());
                presetObj.put(RadioConstants.COLUMN_PRESET_INDEX, presetList.get(presetIndex)
                        .getPresetIndex());
                presetObj.put(RadioConstants.RADIO_KEY_STATION_NAME, presetList.get(presetIndex)
                        .getStationName());
                presetObj.put(RadioConstants.RADIO_KEY_GENRE_NAME, presetList.get(presetIndex)
                        .getGenreName());
                presetObj.put(RadioConstants.RADIO_KEY_STATION_SHORT_NAME, presetList.get(presetIndex)
                        .getStationShortName());
                JSONObject jsonStationId = new JSONObject();
                jsonStationId.put(RADIO_KEY_STATION_ID_BAND, presetList.get(presetIndex).getId()
                        .getBand());
                jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID, presetList
                        .get(presetIndex).getId().getPhysicalid());
                jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE, presetList
                        .get(presetIndex).getId().getPhysicalidtype());
                jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID, presetList
                        .get(presetIndex).getId().getLogicalid());
                jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE, presetList
                        .get(presetIndex).getId().getLogicalidtype());
                presetObj.put(RADIO_KEY_STATION_ID_INFO_OBJ, jsonStationId);
                //set sirius channel default values
                presetObj.put(RadioConstants.COLUMN_PRESET_INDEX, presetList.get(presetIndex)
                        .getPresetIndex());
                presetObj.put(RadioConstants.PRESET_KEY, presetList.get(presetIndex).getPresetKey());
                if (presetList.get(presetIndex).getChannelContent() != null) {
                    presetObj.put(RadioConstants.SXM_KEY_CHANNEL_CONTENT, parseSiriusxmContent(presetList
                            .get(presetIndex).getChannelContent()));
                }
            }
            jsonArr.put(presetObj);
        }
        jsonObj.put(RADIO_KEY_PRESET_LIST, jsonArr);
        TraceLog.exitLog();
        return jsonObj.toString();
    }

    /**
     * @brief  Method to parse siriusxm channel content.
     * @param  channelContent : Object of sirisuxm channel content.
     * @return JSONObject : Parsed json object.
     */
    private JSONObject parseSiriusxmContent(ChannelContent channelContent) {
        JSONObject jsonChannelContent = new JSONObject();
        if (channelContent != null) {
            try {
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_NAME, channelContent.getChannelName());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_LOGO, channelContent.getChannelNum());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_NUMBER, channelContent.getChannelNum());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_WSID, channelContent.getWSID());
                jsonChannelContent.put(RadioConstants.SXM_TEAM_ID, channelContent.getHomeTeamId());
                jsonChannelContent.put(RadioConstants.SXM_LEAGUE_ID, channelContent.getHomeTeamLeague());
                jsonChannelContent.put(RadioConstants.SXM_TEAM_KEY, channelContent.getHomeTeamKey());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_CONTENT_TYPE, channelContent.getContentType());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_IS_MATURE, channelContent.isMature());
                jsonChannelContent.put(RadioConstants.SXM_CHANNEL_AVAILABILITY, channelContent
                        .getChannelAvailability());
            } catch (JSONException e) {
                TraceLog.exceptionLog(JSON_EXCEPTION, e);
                mLogUtility.error(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Siriusxm pasrsing exception");
            }
        }
        return jsonChannelContent;
    }

    /**
     * @brief Method to create JSON string for storing preset details to personal account.
     * @param presetList : List of preset list.
     * @return String : String value of jsonObj.
     * @throws JSONException : JSON exception.
     */
    public String createDefaultPresetJsonData(List<PresetList> presetList) throws JSONException {
        TraceLog.entryLog();
        JSONArray jsonArr = new JSONArray();
        JSONObject jsonObj = new JSONObject();
        for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                < presetList.size(); presetIndex++) {
            JSONObject presetObj = new JSONObject();
            // set default value
            presetObj.put(RadioConstants.PRESET_SOURCE_TYPE, RadioConstants.INVALID_VALUE);
            presetObj.put(RadioConstants.COLUMN_PRESET_INDEX, presetList.get(presetIndex).getPresetIndex());
            // set Radio station default values
            presetObj.put(RadioConstants.RADIO_KEY_BAND, presetList.get(presetIndex).getBand());
            presetObj.put(RadioConstants.RADIO_KEY_FREQUENCY, presetList.get(presetIndex).getFrequency());
            presetObj.put(RadioConstants.RADIO_KEY_BROADCAST_ID, presetList.get(presetIndex).getBroadcastId());
            presetObj.put(RadioConstants.RADIO_KEY_STATION_NAME, presetList.get(presetIndex).getStationName());
            presetObj.put(RadioConstants.RADIO_KEY_GENRE_NAME, presetList.get(presetIndex).getGenreName());
            presetObj.put(RadioConstants.RADIO_KEY_STATION_SHORT_NAME, presetList.get(presetIndex)
                    .getStationShortName());
            JSONObject jsonStationId = new JSONObject();
            jsonStationId.put(RADIO_KEY_STATION_ID_BAND, presetList.get(presetIndex).getId().getBand());
            jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID, presetList
                    .get(presetIndex).getId().getPhysicalid());
            jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE, presetList
                    .get(presetIndex).getId().getPhysicalidtype());
            jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID, presetList
                    .get(presetIndex).getId().getLogicalid());
            jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE, presetList
                    .get(presetIndex).getId().getLogicalidtype());
            presetObj.put(RADIO_KEY_STATION_ID_INFO_OBJ, jsonStationId);

            JSONObject jsonDabServiceInfo = new JSONObject();
            jsonDabServiceInfo.put(RadioConstants.RADIO_KEY_STATION_INFO_DAB_SERVICE_INFO_LABEL,
                    presetList.get(presetIndex).getStationInfo().getDabServiceInfo().getLabel());
            JSONObject jsonStationInfo = new JSONObject();
            jsonStationInfo.put(RadioConstants.RADIO_KEY_DAB_SERVICE_INFO, jsonDabServiceInfo);
            presetObj.put(RADIO_KEY_STATION_INFO_OBJ, jsonStationInfo);

            // Set sirius channel default values
            presetObj.put(RadioConstants.PRESET_KEY, presetList.get(presetIndex).getPresetKey());
            JSONObject jsonChannelContent = new JSONObject();
            jsonChannelContent.put(RadioConstants.SXM_CHANNEL_NAME, presetList
                    .get(presetIndex).getChannelContent().getChannelName());
            jsonChannelContent.put(RadioConstants.SXM_CHANNEL_LOGO, presetList
                    .get(presetIndex).getChannelContent().getChannelLogo());
            jsonChannelContent.put(RadioConstants.SXM_CHANNEL_NUMBER, presetList
                    .get(presetIndex).getChannelContent().getChannelNum());
            jsonChannelContent.put(RadioConstants.SXM_CHANNEL_WSID, presetList
                    .get(presetIndex).getChannelContent().getWSID());
            jsonChannelContent.put(RadioConstants.SXM_TEAM_ID, presetList
                    .get(presetIndex).getChannelContent().getHomeTeamId());
            jsonChannelContent.put(RadioConstants.SXM_LEAGUE_ID, presetList
                    .get(presetIndex).getChannelContent().getHomeTeamLeague());
            jsonChannelContent.put(RadioConstants.SXM_TEAM_KEY, presetList
                    .get(presetIndex).getChannelContent().getHomeTeamKey());
            jsonChannelContent.put(RadioConstants.SXM_CHANNEL_CONTENT_TYPE, presetList
                    .get(presetIndex).getChannelContent().getContentType());
            jsonChannelContent.put(RadioConstants.SXM_CHANNEL_IS_MATURE, presetList
                    .get(presetIndex).getChannelContent().isMature());
            jsonChannelContent.put(RadioConstants.SXM_CHANNEL_AVAILABILITY, presetList
                    .get(presetIndex).getChannelContent().getChannelAvailability());
            presetObj.put(RadioConstants.SXM_KEY_CHANNEL_CONTENT, jsonChannelContent);
            jsonArr.put(presetObj);
        }
        jsonObj.put(RADIO_KEY_PRESET_LIST, jsonArr);
        TraceLog.exitLog();
        return jsonObj.toString();
    }

    /**
     * @brief Method to parse Json data from personal account service.
     * @param presetData : preset data to parse.
     * @throws JSONException : Json exception.
     */
    public synchronized ArrayList<PresetList> parseMixedPresetJsonData(String presetData) throws JSONException {
        TraceLog.entryLog();
        ArrayList<PresetList> presetListArrayList = new ArrayList<>();
        if (presetData != null) {
            mLogUtility.info(RadioServiceLogIds.PRF_MNGR_JSONDATA,
                    presetData.length());
            JSONObject jsonObject = new JSONObject(presetData);
            if (jsonObject.has(RADIO_KEY_PRESET_LIST)) {
                JSONArray jArray = jsonObject.getJSONArray(RADIO_KEY_PRESET_LIST);
                TraceLog.log(Log.INFO, RadioConstants.TAG, PROFILE_MANAGER_LOG_STRING_PARSE_JSON_DATA
                        + jArray);
                presetListArrayList = parsePresetJsonArray(jArray);
                TraceLog.log(Log.DEBUG, RadioConstants.TAG,
                        PROFILE_MANAGER_LOG_STRING_PARSE_JSON_STRING + jArray);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetData");
            storeDefaultValuestoPersonalAccount();
        }

        TraceLog.exitLog();
        return presetListArrayList;
    }

    /**
     * @brief  Method to parse JsonArray received from PA.
     * @param  jArray : jason array of preset data.
     * @return ArrayList : List of parsed json data.
     */
    public synchronized ArrayList<PresetList> parsePresetJsonArray(JSONArray jArray) throws JSONException {
        ArrayList<PresetList> presetListArrayList = new ArrayList<>();
        for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                < jArray.length(); presetIndex++) {
            JSONObject obj = jArray.getJSONObject(presetIndex);
            presetListArrayList.add(parseJsonToPresetList(obj));
        }
        return presetListArrayList;
    }

    /**
     * @brief  Method convert json object of preset to PresetList.
     * @param  obj : JSONObject of PresetList.
     * @return PresetList : Preset list item.
     */
    public PresetList parseJsonToPresetList(JSONObject obj) throws JSONException {
        PresetList presetList = new PresetList();
        int sourceType = obj.getInt(RadioConstants.PRESET_SOURCE_TYPE);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "sourceType: " + sourceType);
        if (RadioConstants.PRESET_SOURCE_RADIO == sourceType) {
            presetList.setBand(obj.getInt(RadioConstants.RADIO_KEY_BAND));
            presetList.setFrequency(obj.getInt(RadioConstants.RADIO_KEY_FREQUENCY));
            presetList.setBroadcastId(obj.getInt(RadioConstants.RADIO_KEY_BROADCAST_ID));
            presetList.setPresetIndex(obj.getInt(RadioConstants.COLUMN_PRESET_INDEX));
            presetList.setSourceType(RadioConstants.PRESET_SOURCE_RADIO);
            if (obj.has(RadioConstants.RADIO_KEY_STATION_NAME)) {
                presetList.setStationName(obj.getString(RadioConstants.RADIO_KEY_STATION_NAME));
            }
            if (obj.has(RadioConstants.RADIO_KEY_GENRE_NAME)) {
                presetList.setGenreName(obj.getString(RadioConstants.RADIO_KEY_GENRE_NAME));
            }
            if (obj.has(RadioConstants.RADIO_KEY_STATION_SHORT_NAME)) {
                String stationShortName = obj.getString(RadioConstants.RADIO_KEY_STATION_SHORT_NAME);
                if (stationShortName.length() > RadioConstants.STATUS_BAR_DAB_STATION_MAX_LENGTH) {
                    if (!obj.getString(RadioConstants.RADIO_KEY_STATION_SHORT_NAME)
                            .substring(RadioConstants.ZERO_VALUE, RadioConstants
                                    .STATUS_BAR_DAB_STATION_MAX_LENGTH).isEmpty()) {
                        stationShortName = obj.getString(RadioConstants.RADIO_KEY_STATION_SHORT_NAME)
                                .substring(RadioConstants.ZERO_VALUE, RadioConstants
                                        .STATUS_BAR_DAB_STATION_MAX_LENGTH);
                    }
                }
                presetList.setStationShortName(stationShortName);
            }
            if (RadioConstants.Band.BAND_DAB == obj.getInt(RadioConstants.RADIO_KEY_BAND)) {
                StationInfo stationInfoforDab = new StationInfo();
                DabServiceInfo presetDabserviceInfo = new DabServiceInfo();
                if (obj.has(RADIO_KEY_STATION_INFO_OBJ)) {
                    JSONObject stationInfo = obj.getJSONObject(RADIO_KEY_STATION_INFO_OBJ);
                    if (stationInfo.has(RadioConstants.RADIO_KEY_DAB_SERVICE_INFO)) {
                        JSONObject dabserviceInfo = stationInfo
                                .getJSONObject(RadioConstants.RADIO_KEY_DAB_SERVICE_INFO);
                        if (dabserviceInfo
                                .has(RadioConstants.RADIO_KEY_STATION_INFO_DAB_SERVICE_INFO_LABEL)) {
                            presetDabserviceInfo.setLabel(dabserviceInfo
                                    .getString(RadioConstants
                                            .RADIO_KEY_STATION_INFO_DAB_SERVICE_INFO_LABEL));
                        }
                    }
                    stationInfoforDab.setDabServiceInfo(presetDabserviceInfo);
                }
                presetList.setStationInfo(stationInfoforDab);
            }
            JSONObject stationIdInfo = obj.getJSONObject(RADIO_KEY_STATION_ID_INFO_OBJ);
            StationIdInfo idInfo = new StationIdInfo();
            if (stationIdInfo.has(RADIO_KEY_STATION_ID_BAND)) {
                idInfo.setBand(stationIdInfo.getInt(RADIO_KEY_STATION_ID_BAND));
            }
            if (stationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID)) {
                idInfo.setPhysicalid(stationIdInfo.getInt(RadioConstants.RADIO_KEY_PHYSICAL_ID));
            }
            if (stationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE)) {
                idInfo.setPhysicalidtype(stationIdInfo
                        .getInt(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE));
            }
            if (stationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID)) {
                idInfo.setLogicalid(stationIdInfo
                        .getInt(RadioConstants.RADIO_KEY_LOGICAL_ID));
            }
            if (stationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE)) {
                idInfo.setLogicalidtype(stationIdInfo.getInt(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE));
            }
            presetList.setId(idInfo);
        } else if (RadioConstants.PRESET_SOURCE_SIRIUS == sourceType) {
            presetList.setPresetIndex(obj.getInt(RadioConstants.COLUMN_PRESET_INDEX));
            presetList.setSourceType(RadioConstants.PRESET_SOURCE_SIRIUS);
            presetList.setPresetKey(obj.getInt(RadioConstants.PRESET_KEY));
            JSONObject sxmChannelContentInfo = new JSONObject();
            if (obj.has(RadioConstants.SXM_KEY_CHANNEL_CONTENT)) {
                sxmChannelContentInfo = obj.getJSONObject(SXM_KEY_CHANNEL_CONTENT);
            } else {
                TraceLog.log(Log.INFO, TAG, "Channel content is null in source sirius");
            }
            ChannelContent channelContent = new ChannelContent();
            if (sxmChannelContentInfo.has(RadioConstants.SXM_CHANNEL_WSID)) {
                channelContent.setWSID(sxmChannelContentInfo
                        .getInt(RadioConstants.SXM_CHANNEL_WSID));
            }
            if (sxmChannelContentInfo.has(RadioConstants.SXM_TEAM_ID)) {
                channelContent.setHomeTeamId(sxmChannelContentInfo
                        .getInt(RadioConstants.SXM_TEAM_ID));
            }
            if (sxmChannelContentInfo.has(RadioConstants.SXM_LEAGUE_ID)) {
                channelContent.setHomeTeamLeague(sxmChannelContentInfo
                        .getInt(RadioConstants.SXM_LEAGUE_ID));
            }
            if (sxmChannelContentInfo.has(RadioConstants.SXM_TEAM_KEY)) {
                channelContent.setHomeTeamKey(sxmChannelContentInfo
                        .getString(RadioConstants.SXM_TEAM_KEY));
            }
            if (sxmChannelContentInfo.has(RadioConstants.SXM_CHANNEL_NUMBER)) {
                channelContent.setChannelNum(sxmChannelContentInfo
                        .getLong(RadioConstants.SXM_CHANNEL_NUMBER));
            }
            if (sxmChannelContentInfo.has(RadioConstants.SXM_CHANNEL_LOGO)) {
                channelContent.setChannelLogo(sxmChannelContentInfo
                        .getString(RadioConstants.SXM_CHANNEL_LOGO));
            }
            if (sxmChannelContentInfo.has(RadioConstants.SXM_CHANNEL_NAME)) {
                channelContent.setChannelName(sxmChannelContentInfo
                        .getString(RadioConstants.SXM_CHANNEL_NAME));
            }
            if (sxmChannelContentInfo.has(RadioConstants.SXM_CHANNEL_CONTENT_TYPE)) {
                channelContent.setContentType(sxmChannelContentInfo
                        .getInt(RadioConstants.SXM_CHANNEL_CONTENT_TYPE));
            }
            if (sxmChannelContentInfo.has(RadioConstants.SXM_CHANNEL_AVAILABILITY)) {
                channelContent.setChannelAvailability(sxmChannelContentInfo
                        .getBoolean(RadioConstants.SXM_CHANNEL_AVAILABILITY));
            }
            if (sxmChannelContentInfo.has(RadioConstants.SXM_CHANNEL_IS_MATURE)) {
                channelContent.setIsMature(sxmChannelContentInfo
                        .getBoolean(RadioConstants.SXM_CHANNEL_IS_MATURE));
            }

            presetList.setChannelContent(channelContent);

        } else if (RadioConstants.INVALID_VALUE == sourceType) {
            presetList.setBand(obj.getInt(RadioConstants.RADIO_KEY_BAND));
            presetList.setFrequency(obj.getInt(RadioConstants.RADIO_KEY_FREQUENCY));
            if (obj.has(RadioConstants.RADIO_KEY_BROADCAST_ID)) {
                presetList.setBroadcastId(obj.getInt(RadioConstants.RADIO_KEY_BROADCAST_ID));
            } else {
                presetList.setBroadcastId(RadioConstants.INVALID_VALUE);
            }
            presetList.setPresetIndex(obj.getInt(RadioConstants.COLUMN_PRESET_INDEX));
            presetList.setSourceType(RadioConstants.INVALID_VALUE);
            if (obj.has(RadioConstants.RADIO_KEY_STATION_NAME)) {
                presetList.setStationName(obj.getString(RadioConstants.RADIO_KEY_STATION_NAME));
            }
            if (obj.has(RadioConstants.RADIO_KEY_GENRE_NAME)) {
                presetList.setGenreName(obj.getString(RadioConstants.RADIO_KEY_GENRE_NAME));
            }
            if (obj.has(RadioConstants.RADIO_KEY_STATION_SHORT_NAME)) {
                String stationShortName = obj.getString(RadioConstants.RADIO_KEY_STATION_SHORT_NAME);
                if (stationShortName.length() > RadioConstants.STATUS_BAR_DAB_STATION_MAX_LENGTH) {
                    stationShortName = obj.getString(RadioConstants.RADIO_KEY_STATION_SHORT_NAME)
                            .substring(RadioConstants.ZERO_VALUE, RadioConstants
                                    .STATUS_BAR_DAB_STATION_MAX_LENGTH);
                }
                presetList.setStationShortName(stationShortName);
            }
            StationIdInfo idInfo = new StationIdInfo();
            if (obj.has(RADIO_KEY_STATION_ID_INFO_OBJ)) {
                JSONObject stationIdInfo = obj.getJSONObject(RADIO_KEY_STATION_ID_INFO_OBJ);
                if (stationIdInfo.has(RADIO_KEY_STATION_ID_BAND)) {
                    idInfo.setBand(stationIdInfo.getInt(RADIO_KEY_STATION_ID_BAND));
                }
                if (stationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID)) {
                    idInfo.setPhysicalid(stationIdInfo.getInt(RadioConstants
                            .RADIO_KEY_PHYSICAL_ID));
                }
                if (stationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE)) {
                    idInfo.setPhysicalidtype(stationIdInfo.getInt(RadioConstants
                            .RADIO_KEY_PHYSICAL_ID_TYPE));
                }
                if (stationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID)) {
                    idInfo.setLogicalid(stationIdInfo.getInt(RadioConstants.RADIO_KEY_LOGICAL_ID));
                }
                if (stationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE)) {
                    idInfo.setLogicalidtype(stationIdInfo.getInt(RadioConstants
                            .RADIO_KEY_LOGICAL_ID_TYPE));
                }
            } else {
                idInfo.setBand(RadioConstants.INVALID_VALUE);
                idInfo.setPhysicalid(RadioConstants.INVALID_VALUE);
                idInfo.setPhysicalidtype(RadioConstants.INVALID_VALUE);
                idInfo.setLogicalid(RadioConstants.INVALID_VALUE);
                idInfo.setLogicalidtype(RadioConstants.INVALID_VALUE);
            }
            presetList.setId(idInfo);
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL,
                    "In else case,invalid type");
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, "profilePropertyData PresetList: " + presetList.toString());
        return presetList;
    }

    /**
     * @brief Method to get the number of rows in preset table
     * @return int : number of rows
     */
    public int getPresetNumberOfRows() {
        int size = 0;
        List<PresetList> presetArrayList = getPresetList();
        if (presetArrayList != null) {
            size = presetArrayList.size();
        }
        return size;
    }

    /**
     * @brief Method to get the preset list with id
     * @param number : preset number
     * @return PresetList : list of items
     */
    public PresetList getPresetWithId(int number) {
        List<PresetList> presetArrayList = getPresetList();
        PresetList presetList = new PresetList();
        if (presetArrayList != null) {
            presetList = presetArrayList.get(number);
        }
        return presetList;
    }

    /**
     * @brief Method to get the preset list
     * @return PresetList : list of items
     */
    public List<PresetList> getPresetList() {
        TraceLog.entryLog();
        synchronized (mLock) {
            boolean isRadioPersonalAccountStatus = RadioCommonInfo.getInstance().getRadioPersonalAccountStatus();
            mLogUtility.info(RadioServiceLogIds.RADIO_SRV_MNGR_PERSONAL_ACCOUNT_STATUS,
                    isRadioPersonalAccountStatus);
            if ((isRadioPersonalAccountStatus
                    || (mParsePresetList != null && mParsePresetList.isEmpty()))
                    && !RadioCommonInfo.getInstance().getIsAppStop()) {
                String presetData = getPresetData();
                if (presetData != null && presetData.isEmpty()
                        && mProfileCache.containsKey(RadioConstants.PRESET_DATA)
                        && !isArrayListNotEmpty(presetData)) {
                    presetData = mProfileCache.get(RadioConstants.PRESET_DATA);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "nullCache or presetData notEqual to []");
                }
                if (!TextUtils.isEmpty(presetData) && isArrayListNotEmpty(presetData)) {
                    mLogUtility.info(RadioServiceLogIds.PRF_MNGR_PRESET_SRNG_NULL_STATUS,
                            "NOT NULL" + presetData.length());
                    try {
                        ArrayList<PresetList> presetListArrayList = parseMixedPresetJsonData(presetData);
                        for (int i = 0; i < mParsePresetList.size(); i++) {
                            if (mParsePresetList.get(i).getSourceType() == RadioConstants.PRESET_SOURCE_RADIO) {
                                if (mParsePresetList.get(i).getBand() == RadioConstants.Band.BAND_FM
                                        || mParsePresetList.get(i).getBand() == RadioConstants.Band.BAND_AM) {
                                    mLogUtility.info(RadioServiceLogIds.PRF_MNGR_PRESET_SRNG_NULL_STATUS,
                                            "index :" + i + " preset frequency "
                                                    + mParsePresetList.get(i).getFrequency());
                                }
                            } else if (mParsePresetList.get(i).getSourceType() == RadioConstants.PRESET_SOURCE_SIRIUS) {
                                ChannelContent content = mParsePresetList.get(i).getChannelContent();
                                if (content != null) {
                                    mLogUtility.info(RadioServiceLogIds.PRF_MNGR_PRESET_SRNG_NULL_STATUS,
                                            "index :" + i + " preset channel number " + content.getChannelNum()
                                                    + " preset frequency " + content.getChannelName());
                                } else {
                                    mLogUtility.info(RadioServiceLogIds.PRF_MNGR_PRESET_SRNG_NULL_STATUS,
                                            "Content is null");
                                }
                            } else {
                                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Invalid source");
                            }
                        }
                        mParsePresetList.clear();
                        mParsePresetList.addAll(presetListArrayList);

                    } catch (JSONException e) {
                        TraceLog.exceptionLog(JSON_EXCEPTION, e);
                    }

                } else {
                    mLogUtility.info(RadioServiceLogIds.PRF_MNGR_PRESET_SRNG_NULL_STATUS,
                            "PRESET NULL");
                    storeDefaultValuestoPersonalAccount();
                    presetData = getPresetData();
                    if (presetData != null) {
                        try {
                            ArrayList<PresetList> presetListArrayList = parseMixedPresetJsonData(presetData);
                            mParsePresetList.clear();
                            mParsePresetList.addAll(presetListArrayList);
                        } catch (JSONException e) {
                            TraceLog.exceptionLog(JSON_EXCEPTION, e);
                        }

                    }
                }
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_SRV_MNGR_PERSONAL_ACCOUNT_NOT_READY,
                        "RADIO_SRV_MNGR_PERSONAL_ACCOUNT_NOT_READY");
            }
            TraceLog.exitLog();
            return mParsePresetList;
        }
    }

    /**
     * @brief  Method to check the arrayList is not empty.
     * @return boolean : Status of arrayList.
     */
    private boolean isArrayListNotEmpty(String presetData) {
        boolean status = false;
        try {
            if (presetData != null) {
                JSONObject jsonObject = new JSONObject(presetData);
                if (jsonObject.has(RADIO_KEY_PRESET_LIST)) {
                    JSONArray jArray = jsonObject.getJSONArray(RADIO_KEY_PRESET_LIST);
                    status = jArray.length() > ZERO_VALUE;
                }
            }
        } catch (JSONException e) {
            TraceLog.exceptionLog(JSON_EXCEPTION, e);
        }
        return status;
    }

    /**
     * @brief     Method to read the default json file.
     * @return    String : Default json data.
     * @exception IOException : Handled IOException when reading file.
     */
    private String getJsonData() throws IOException {
        InputStream is = null;
        String json = null;
        try {
            switch (mRadioServiceManager.getRegion()) {
                case RadioConstants.Region.REGION_VENDOR_EUROPE:
                    is = mContext.getResources().openRawResource(R.raw.ece_default_presets);
                    break;

                case RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA:
                    is = mContext.getResources().openRawResource(R.raw.na_default_presets);
                    break;

                case RadioConstants.Region.REGION_VENDOR_ROW:
                    is = mContext.getResources().openRawResource(R.raw.row_default_presets);
                    break;
                default:
                    is = mContext.getResources().openRawResource(R.raw.ece_default_presets);
                    break;
            }
            int size = is.available();
            byte[] buffer = new byte[size];
            int count = is.read(buffer);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Read value :  " + count);
            json = new String(buffer, "UTF-8");
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Json list: " + json);
        } catch (Resources.NotFoundException | IOException e) {
            TraceLog.exceptionLog(JSON_EXCEPTION, e);
        } finally {
            if (is != null) {
                is.close();
            }
        }
        return getOptimisedDefaultJson(json);
    }

    /**
     * @brief  Method to remove excess presets according to screen size from default JSON.
     * @param  defaultPresetData : unoptimised default json data.
     * @return String : optimised default json data.
     */
    public synchronized String getOptimisedDefaultJson(String defaultPresetData) {
        TraceLog.entryLog();
        String optimisedDefaultJson = defaultPresetData;
        if (defaultPresetData != null) {
            int marketType = mRadioServiceManager.getMarketType();
            int totalPresetCount = RadioUtils.getTotalPresetCount(marketType, mContext);
            try {
                JSONObject jsonObject = new JSONObject(defaultPresetData);
                if (jsonObject.has(RADIO_KEY_PRESET_LIST)) {
                    JSONArray newJsonArray = new JSONArray();
                    JSONArray jsonArray = jsonObject.getJSONArray(RADIO_KEY_PRESET_LIST);
                    for (int index = RadioConstants.ZERO_VALUE; index < totalPresetCount; index++) {
                        JSONObject presetItemJsonObj = jsonArray.getJSONObject(index);
                        newJsonArray.put(presetItemJsonObj);
                    }
                    jsonObject.put(RADIO_KEY_PRESET_LIST, newJsonArray);
                    optimisedDefaultJson = jsonObject.toString();
                }
            } catch (JSONException e) {
                TraceLog.exceptionLog("JSON exception: ", e);
            }
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG,
                "Optimised default Json list: " + optimisedDefaultJson);
        TraceLog.exitLog();
        return optimisedDefaultJson;
    }

    /**
     * @brief  Method to check the region.
     * @return boolean : Status of default region.
     */
    private boolean isDefaultPresetRegion() {
        boolean isDefaultPresetRegion = false;
        if (mRadioServiceManager.getRegion() == RadioConstants.Region.REGION_VENDOR_EUROPE
                || mRadioServiceManager.getRegion() == RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA
                || mRadioServiceManager.getRegion() == RadioConstants.Region.REGION_VENDOR_ROW) {
            isDefaultPresetRegion = true;
        }
        return isDefaultPresetRegion;
    }

    /**
     * @brief  Method to set whether the preset is default or not.
     * @param  isDefault : Status of preset, default or not.
     */
    private void setIsPresetDefault(boolean isDefault) {
        TraceLog.entryLog();
        final String presetUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(presetUrl);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                IS_DEFAULT_PRESET);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, String.valueOf(isDefault));
        mContext.getContentResolver().update(contentUri, contentValues,
                null, null);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get radio Station Info data to personal account.
     * @return String : Station Info data in string format.
     */
    public String getRadioStationInfoData() {
        TraceLog.entryLog();
        String radioStationInfoData = null;
        final String presetUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(presetUrl);
        if (contentUri != null) {
            Cursor cursor = mContext.getContentResolver().query(contentUri, null, null,
                    new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_RADIO_STATION_INFO}, null);
            if (cursor == null) {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        PROFILE_MANAGER_LOG_STRING_CURSOR_NULL);
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        do {
                            radioStationInfoData = cursor.getString(cursor.getColumnIndex(
                                    PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        } while (cursor.moveToNext());
                    } else {
                        mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                PROFILE_MANAGER_LOG_STRING_UNHANDLED_CASE);
                    }
                } finally {
                    cursor.close();
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, PROFILE_MANAGER_LOG_STRING_CONTENT_URI_NULL);
        }
        mLogUtility.info(RadioServiceDabLogIds.PMNG_GET_RADIO_SETTING_DATA, radioStationInfoData);
        TraceLog.exitLog();
        return radioStationInfoData;
    }

    /**
     * @brief Method to get radio Station Info data to personal account.
     * @return String : Station Info data in string format.
     */
    public String getRadioPresetCount() {
        TraceLog.entryLog();
        String mMixedPresetCount = null;
        final String presetUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(presetUrl);
        if (contentUri != null) {
            Cursor cursor = mContext.getContentResolver().query(contentUri, null, null,
                    new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_RADIO_PRESET_COUNT}, null);
            if (cursor == null) {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, PROFILE_MANAGER_LOG_STRING_CURSOR_NULL);
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, PROFILE_MANAGER_LOG_STRING_CURSOR_NULL);
                if (mProfileCache.containsKey(RadioConstants.PRESET_COUNT)) {
                    mMixedPresetCount = mProfileCache.get(RadioConstants.PRESET_COUNT);
                } else {
                    mLogUtility.warn(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "cache empty");
                }
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        do {
                            mMixedPresetCount = cursor.getString(cursor.getColumnIndex(
                                    PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        } while (cursor.moveToNext());
                    } else {
                        mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                PROFILE_MANAGER_LOG_STRING_UNHANDLED_CASE);
                    }
                } finally {
                    cursor.close();
                }
            }
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "PresetCount is Null");

        }
        TraceLog.exitLog();
        return mMixedPresetCount;
    }

    /**
     * @brief Method to get the radio station info
     * @return StationInfo : station info object
     */
    public StationInfo getRadioStationInfo() {
        TraceLog.entryLog();
        StationInfo stationInfo = null;
        //Load settings data from profile
        String radioStationInfoData = getRadioStationInfoData();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "radioStationInfoData :  "
                + radioStationInfoData);
        if (radioStationInfoData != null) {
            try {
                stationInfo = parseRadioStationInfoJsonData(radioStationInfoData);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "stationInfo :  "
                        + stationInfo);
            } catch (JSONException e) {
                TraceLog.exceptionLog(JSON_EXCEPTION, e);
            }
            mLogUtility.info(RadioServiceLogIds.PROF_MNGR_GET_RADIO_STATION_INFO, stationInfo.toString());
        }
        TraceLog.exitLog();
        return stationInfo;
    }

    /**
     * @brief Method to get the Preset Count
     * @return mCount : Preset Count
     */
    public int getMixedPresetCount() {
        int mCount = ZERO_VALUE;
        String mMixedPresetCount = getRadioPresetCount();
        mProfileCache.put(RadioConstants.PRESET_COUNT, mMixedPresetCount);
        if (mMixedPresetCount != null) {
            mCount = Integer.parseInt(mMixedPresetCount);
            mLogUtility.info(RadioServiceLogIds.PROF_MNGR_GET_MIXED_PRESET_COUNT, mCount);
        }
        return mCount;
    }

    /**
     * @brief Method to parse Json data from personal account service.
     * @param presetData : preset data to parse.
     * @return StationInfo : station info object
     * @throws JSONException : Json exception.
     */
    public synchronized StationInfo parseRadioStationInfoJsonData(String presetData) throws JSONException {
        TraceLog.entryLog();
        StationInfo stationInfo = null;
        if (presetData != null) {
            JSONObject jsonObject = new JSONObject(presetData);
            stationInfo = getStationInfoFromProfile(jsonObject);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetData");
            storeDefaultValuestoPersonalAccount();
        }
        TraceLog.exitLog();
        return stationInfo;
    }

    /**
     * @brief Method to create JSON string for storing radio stationInfo details to personal account.
     * @param stationInfo : Station Info object.
     * @return String : String value of jsonObj.
     * @throws JSONException : JSON exception.
     */
    public String createRadioStationInfoJsonData(StationInfo stationInfo) throws JSONException {
        TraceLog.entryLog();
        JSONObject radioStationInfoObj = new JSONObject();
        // set default value
        radioStationInfoObj.put(RadioConstants.RADIO_STATION_INFO_BAND_MODE_RES,
                stationInfo.getBandMode());
        radioStationInfoObj.put(RadioConstants.RADIO_STATION_INFO_FREQUENCY_RES,
                stationInfo.getFrequency());
        radioStationInfoObj.put(RadioConstants.RADIO_STATION_INFO_STATION_NAME_RES,
                stationInfo.getStationName());
        radioStationInfoObj.put(RadioConstants.RADIO_STATION_INFO_SERVICE_SHORT_NAME_RES,
                stationInfo.getStationShortName());
        radioStationInfoObj.put(RadioConstants.RADIO_STATION_INFO_GENRE_NAME_RES,
                stationInfo.getGenreName());
        radioStationInfoObj.put(RadioConstants.RADIO_STATION_INFO_SIGNAL_STRENGTH_RES,
                stationInfo.getSignalStrength());
        radioStationInfoObj.put(RadioConstants.RADIO_STATION_INFO_TRAFFIC_PROG_RES,
                stationInfo.getTp());
        radioStationInfoObj.put(RadioConstants.RADIO_STATION_INFO_TRAFFIC_ANNOUNCMNT_RES,
                stationInfo.getTa());
        JSONObject jsonStationId = new JSONObject();
        jsonStationId.put(RADIO_KEY_STATION_ID_BAND, stationInfo.getId().getBand());
        jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID, stationInfo.getId()
                .getPhysicalid());
        jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE, stationInfo.getId()
                .getPhysicalidtype());
        jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID, stationInfo.getId().getLogicalid());
        jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE, stationInfo.getId()
                .getLogicalidtype());
        radioStationInfoObj.put(RADIO_KEY_STATION_ID_INFO_OBJ, jsonStationId);

        JSONObject ensembleInfo = new JSONObject();
        ensembleInfo.put(RADIO_KEY_ENSEMBLE_ID_BAND, stationInfo.getEnsembleInfo().getId());
        ensembleInfo.put(RADIO_KEY_ENSEMBLE_NAME_BAND, stationInfo.getEnsembleInfo().getName());
        ensembleInfo.put(RADIO_KEY_ENSEMBLE_SHORT_NAME_BAND, stationInfo.getEnsembleInfo()
                .getShortName());
        radioStationInfoObj.put(RADIO_KEY_ENSEMBLE_INFO_OBJ, ensembleInfo);

        JSONObject dabServiceInfo = new JSONObject();
        dabServiceInfo.put(RADIO_KEY_DAB_SERVICE_ID_BAND, stationInfo.getDabServiceInfo()
                .getId());
        dabServiceInfo.put(RADIO_KEY_DAB_SERVICE_LABEL_BAND, stationInfo.getDabServiceInfo()
                .getLabel());
        dabServiceInfo.put(RADIO_KEY_DAB_SERVICE_SHORT_LABEL_BAND, stationInfo.getDabServiceInfo()
                .getShortLabel());
        radioStationInfoObj.put(RADIO_KEY_DAB_SERVICE_INFO_OBJ, dabServiceInfo);

        JSONObject dabComponentInfo = new JSONObject();
        dabComponentInfo.put(RADIO_KEY_DAB_COMPONENT_LABEL_BAND, stationInfo.getDabComponentInfo()
                .getLabel());
        dabComponentInfo.put(RADIO_KEY_DAB_COMPONENT_SCID_BAND, stationInfo.getDabComponentInfo()
                .getSCIdSType());
        dabComponentInfo.put(RADIO_KEY_DAB_COMPONENT_SHORT_LABEL_BAND, stationInfo.getDabComponentInfo()
                .getShortLabel());

        JSONObject jsonDabStationId = new JSONObject();
        jsonDabStationId.put(RADIO_KEY_STATION_ID_BAND, stationInfo.getDabComponentInfo().getPrimaryId()
                .getBand());
        jsonDabStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID, stationInfo.getDabComponentInfo()
                .getPrimaryId().getPhysicalid());
        jsonDabStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE, stationInfo.getDabComponentInfo()
                .getPrimaryId().getPhysicalidtype());
        jsonDabStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID, stationInfo.getDabComponentInfo()
                .getPrimaryId().getLogicalid());
        jsonDabStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE, stationInfo.getDabComponentInfo()
                .getPrimaryId().getLogicalidtype());
        dabComponentInfo.put(RADIO_KEY_DAB_COMPONENT_PRIMARY_ID_BAND, jsonDabStationId);
        radioStationInfoObj.put(RADIO_KEY_DAB_COMPONENT_INFO_OBJ, dabComponentInfo);

        JSONObject jsonObj = new JSONObject();
        JSONArray jsonArr = new JSONArray();
        jsonArr.put(radioStationInfoObj);
        jsonObj.put(RADIO_KEY_RADIO_STATION_INFO, jsonArr);
        mLogUtility.info(RadioServiceDabLogIds.PMNG_CREATE_RADIO_SETUP_DATA, jsonObj.toString());
        TraceLog.exitLog();
        return jsonObj.toString();
    }

    /**
     * @brief Method to store radio station info data to personal account.
     * @param radioStationInfoData : data to store in personal account.
     */
    public void saveRadioStationInfoData(String radioStationInfoData) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.PROF_MNGR_SAVE_RADIO_STATION_INFO_DATA, radioStationInfoData);
        final String radioSettingsUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(radioSettingsUrl);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                RadioConstants.PERSONAL_ACNT_KEY_FOR_RADIO_STATION_INFO);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, radioStationInfoData);
        mContext.getContentResolver().update(contentUri, contentValues,
                null, null);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store radio preset count to personal account.
     * @param mPresetCount : data to store in personal account.
     */
    public void savePresetCount(int mPresetCount) {
        TraceLog.entryLog();
        String mCount = String.valueOf(mPresetCount);
        mLogUtility.info(RadioServiceLogIds.PROF_MNGR_SAVE_RADIO_PRESET_COUNT, mPresetCount);
        final String radioSettingsUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(radioSettingsUrl);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                RadioConstants.PERSONAL_ACNT_KEY_FOR_RADIO_PRESET_COUNT);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, mCount);
        mContext.getContentResolver().update(contentUri, contentValues,
                null, null);
        RadioCommonInfo.getInstance().setPresetCount(mPresetCount);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store radio station info data to personal account.
     * @param stationInfo : Station Info object.
     */
    public void saveRadioStationInfo(StationInfo stationInfo) {
        TraceLog.entryLog();
        int vehicleModel = mRadioServiceManager.getVehicleModel();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "vehicleModel : "
                + vehicleModel);
        if (vehicleModel == RadioConstants.VehicleLineConfiguration.WL) {
            if (stationInfo != null) {
                TraceLog.log(Log.INFO, TAG, "CACHE " + stationInfo);
                try {
                    String stationInfoString = createRadioStationInfoJsonData(stationInfo);
                    if (stationInfoString != null) {
                        saveRadioStationInfoData(stationInfoString);
                        mLastSavedStationInfo = stationInfo;
                        TraceLog.log(Log.INFO, TAG, "stationInfoString " + stationInfoString);
                        mLogUtility.info(RadioServiceLogIds
                                .PROF_MNGR_PERSONAL_ACCT_CHANGE_STATION_INFO_STRING, stationInfoString);
                    } else {
                        mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "stationInfoString is null");
                    }
                } catch (JSONException e) {
                    TraceLog.exceptionLog("notifyPersonalAccountChange"
                            + " RadioStationInfo JSONException", e);
                }
            } else {
                mLogUtility.error(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "stationInfo object is null");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Vehicle model is invalid");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store radio station info data to personal account.
     */
    public void setRadioStationInfo() {
        TraceLog.entryLog();
        int vehicleModel = mRadioServiceManager.getVehicleModel();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "vehicleModel : "
                + vehicleModel);
        //getting StationInfo if Profile loaded successfully
        StationInfo profileStationInfo = getRadioStationInfo();
        RadioCommonInfo.getInstance().setCurrentProfileStationInfo(profileStationInfo);
        StationInfo currentStationInfo = RadioCommonInfo.getInstance()
                .getCurrentStationInfo();
        if (vehicleModel == RadioConstants.VehicleLineConfiguration.WL
                && RadioCommonInfo.getInstance().getFrameworkInterfaceId() != RadioConstants.INTERFACE_ID.SET_BAND) {
            if (profileStationInfo != null && currentStationInfo != null) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "profileStationInfo : "
                        + profileStationInfo.toString());
                TraceLog.log(Log.INFO, RadioConstants.TAG, "currentStationInfo : "
                        + currentStationInfo.toString());
                if (profileStationInfo.getBandMode() == currentStationInfo.getBandMode()) {
                    //tune directly if Source is same
                    RadioFrameworkInterface.getInstance().tune(profileStationInfo.getId(),
                            RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
                    RadioCommonInfo.getInstance().setProfileSwitchedStatus(false);
                    TraceLog.log(Log.INFO, TAG, "tune to particular frequency");
                }
                mLogUtility.info(RadioServiceLogIds
                        .PROF_MNGR_PERSONAL_ACCT_CHANGE_SETTING_STATION_INFO);
            } else if (profileStationInfo != null) {
                TraceLog.log(Log.INFO, TAG, "setting stationInfo in RadioCommonInfo");
                RadioCommonInfo.getInstance().setProfileSwitchedStatus(false);
            } else {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                        "setRadioStationInfo profileStationInfo is null");
                RadioCommonInfo.getInstance().setProfileSwitchedStatus(false);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Vehicle model is invalid");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get StationIdInfo object.
     * @param obj : JSON object.
     * @return StationIdInfo : StationIdInfo object.
     * @throws JSONException : JSON exception.
     */
    public StationIdInfo getStationIdInfo(JSONObject obj) throws JSONException {
        TraceLog.entryLog();
        JSONObject stationIdInfo = obj.getJSONObject(RADIO_KEY_STATION_ID_INFO_OBJ);
        StationIdInfo idInfo = new StationIdInfo();
        if (stationIdInfo.has(RADIO_KEY_STATION_ID_BAND)) {
            idInfo.setBand(stationIdInfo.getInt(RADIO_KEY_STATION_ID_BAND));
        }
        if (stationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID)) {
            idInfo.setPhysicalid(stationIdInfo
                    .getInt(RadioConstants.RADIO_KEY_PHYSICAL_ID));
        }
        if (stationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE)) {
            idInfo.setPhysicalidtype(stationIdInfo
                    .getInt(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE));
        }
        if (stationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID)) {
            idInfo.setLogicalid(stationIdInfo
                    .getInt(RadioConstants.RADIO_KEY_LOGICAL_ID));
        }
        if (stationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE)) {
            idInfo.setLogicalidtype(stationIdInfo
                    .getInt(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE));
        }
        TraceLog.exitLog();
        return idInfo;
    }

    /**
     * @brief Method to get EnsembleInfo object.
     * @param obj : JSON object.
     * @return EnsembleInfo : EnsembleInfo object.
     * @throws JSONException : JSON exception.
     */
    public EnsembleInfo getEnsembleInfo(JSONObject obj) throws JSONException {
        TraceLog.entryLog();
        JSONObject ensembleInfo = obj.getJSONObject(RADIO_KEY_ENSEMBLE_INFO_OBJ);
        EnsembleInfo ensemble = new EnsembleInfo();
        if (ensembleInfo.has(RADIO_KEY_ENSEMBLE_ID_BAND)) {
            ensemble.setId(ensembleInfo.getInt(RADIO_KEY_ENSEMBLE_ID_BAND));
        }
        if (ensembleInfo.has(RADIO_KEY_ENSEMBLE_NAME_BAND)) {
            ensemble.setName(ensembleInfo.getString(RADIO_KEY_ENSEMBLE_NAME_BAND));
        }
        if (ensembleInfo.has(RADIO_KEY_ENSEMBLE_SHORT_NAME_BAND)) {
            ensemble.setShortName(ensembleInfo.getString(RADIO_KEY_ENSEMBLE_SHORT_NAME_BAND));
        }
        TraceLog.exitLog();
        return ensemble;
    }

    /**
     * @brief Method to get DabServiceInfo object.
     * @param obj : JSON object.
     * @return DabServiceInfo : DabServiceInfo object.
     * @throws JSONException : JSON exception.
     */
    public DabServiceInfo getDabServiceInfo(JSONObject obj) throws JSONException {
        TraceLog.entryLog();
        JSONObject dabServiceInfo = obj.getJSONObject(RADIO_KEY_DAB_SERVICE_INFO_OBJ);
        DabServiceInfo serviceInfo = new DabServiceInfo();
        if (dabServiceInfo.has(RADIO_KEY_DAB_SERVICE_ID_BAND)) {
            serviceInfo.setId(dabServiceInfo.getInt(RADIO_KEY_DAB_SERVICE_ID_BAND));
        }
        if (dabServiceInfo.has(RADIO_KEY_DAB_SERVICE_LABEL_BAND)) {
            serviceInfo.setLabel(dabServiceInfo.getString(RADIO_KEY_DAB_SERVICE_LABEL_BAND));
        }
        if (dabServiceInfo.has(RADIO_KEY_DAB_SERVICE_SHORT_LABEL_BAND)) {
            serviceInfo.setShortLabel(dabServiceInfo
                    .getString(RADIO_KEY_DAB_SERVICE_SHORT_LABEL_BAND));
        }
        TraceLog.exitLog();
        return serviceInfo;
    }

    /**
     * @brief Method to get StationInfo object from Profile.
     * @param jsonObject : JSON object.
     * @return StationInfo : StationInfo object.
     * @throws JSONException : JSON exception.
     */
    public StationInfo getStationInfoFromProfile(JSONObject jsonObject) throws JSONException {
        TraceLog.entryLog();
        StationInfo stationInfo = new StationInfo();
        if (jsonObject.has(RADIO_KEY_RADIO_STATION_INFO)) {
            JSONArray jArray = jsonObject.getJSONArray(RADIO_KEY_RADIO_STATION_INFO);
            TraceLog.log(Log.DEBUG, RadioConstants.TAG, PROFILE_MANAGER_LOG_STRING_PARSE_JSON_DATA
                    + jArray);
            for (int radioSettingIndex = RadioConstants.RADIO_STATION_INFO_START_INDEX; radioSettingIndex
                    < jArray.length(); radioSettingIndex++) {
                JSONObject obj = jArray.getJSONObject(radioSettingIndex);
                stationInfo.setBandMode(obj.getInt(RadioConstants.RADIO_STATION_INFO_BAND_MODE_RES));
                stationInfo.setFrequency(obj.getInt(RadioConstants.RADIO_STATION_INFO_FREQUENCY_RES));
                if (obj.has(RadioConstants.RADIO_STATION_INFO_STATION_NAME_RES)) {
                    stationInfo.setStationName(obj
                            .getString(RadioConstants.RADIO_STATION_INFO_STATION_NAME_RES));
                }
                if (obj.has(RadioConstants.RADIO_STATION_INFO_SERVICE_SHORT_NAME_RES)) {
                    stationInfo.setStationShortName(obj
                            .getString(RadioConstants.RADIO_STATION_INFO_SERVICE_SHORT_NAME_RES));
                }
                if (obj.has(RadioConstants.RADIO_STATION_INFO_GENRE_NAME_RES)) {
                    stationInfo.setGenreName(obj
                            .getString(RadioConstants.RADIO_STATION_INFO_GENRE_NAME_RES));
                }
                stationInfo.setSignalStrength(obj
                        .getInt(RadioConstants.RADIO_STATION_INFO_SIGNAL_STRENGTH_RES));
                stationInfo.setTp(obj.getBoolean(RadioConstants.RADIO_STATION_INFO_TRAFFIC_PROG_RES));
                stationInfo.setTa(obj.getBoolean(RadioConstants.RADIO_STATION_INFO_TRAFFIC_ANNOUNCMNT_RES));
                //get StationIdInfo from JSON object
                StationIdInfo idInfo = getStationIdInfo(obj);
                stationInfo.setId(idInfo);
                //get EnsembleInfo from JSON object
                EnsembleInfo ensemble = getEnsembleInfo(obj);
                stationInfo.setEnsembleInfo(ensemble);
                //get DabComponentInfo from JSON object
                DabComponentInfo dabComponent = getDabComponentInfo(obj);
                stationInfo.setDabComponentInfo(dabComponent);
                //get DabServiceInfo from JSON object
                DabServiceInfo serviceInfo = getDabServiceInfo(obj);
                stationInfo.setDabServiceInfo(serviceInfo);
            }
            TraceLog.log(Log.DEBUG, RadioConstants.TAG,
                    PROFILE_MANAGER_LOG_STRING_PARSE_JSON_STRING + jArray);
        }
        TraceLog.exitLog();
        return stationInfo;
    }

    /**
     * @brief Method to get DabComponentInfo object.
     * @param obj : JSON object.
     * @return DabComponentInfo : DabComponentInfo object.
     * @throws JSONException : JSON exception.
     */
    public DabComponentInfo getDabComponentInfo(JSONObject obj) throws JSONException {
        TraceLog.entryLog();
        JSONObject dabComponentInfo = obj.getJSONObject(RADIO_KEY_DAB_COMPONENT_INFO_OBJ);
        DabComponentInfo dabComponent = new DabComponentInfo();
        if (dabComponentInfo.has(RADIO_KEY_DAB_COMPONENT_LABEL_BAND)) {
            dabComponent.setLabel(dabComponentInfo
                    .getString(RADIO_KEY_DAB_COMPONENT_LABEL_BAND));
        }
        if (dabComponentInfo.has(RADIO_KEY_DAB_COMPONENT_SCID_BAND)) {
            dabComponent.setSCIdSType(dabComponentInfo
                    .getInt(RADIO_KEY_DAB_COMPONENT_SCID_BAND));
        }
        if (dabComponentInfo.has(RADIO_KEY_DAB_COMPONENT_SHORT_LABEL_BAND)) {
            dabComponent.setShortLabel(dabComponentInfo
                    .getString(RADIO_KEY_DAB_COMPONENT_SHORT_LABEL_BAND));
        }

        if (dabComponentInfo.has(RADIO_KEY_DAB_COMPONENT_PRIMARY_ID_BAND)) {
            JSONObject dabStationIdInfo = dabComponentInfo.getJSONObject(RADIO_KEY_DAB_COMPONENT_PRIMARY_ID_BAND);
            StationIdInfo dabIdInfo = new StationIdInfo();
            if (dabStationIdInfo.has(RADIO_KEY_STATION_ID_BAND)) {
                dabIdInfo.setBand(dabStationIdInfo.getInt(RADIO_KEY_STATION_ID_BAND));
            }
            if (dabStationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID)) {
                dabIdInfo.setPhysicalid(dabStationIdInfo
                        .getInt(RadioConstants.RADIO_KEY_PHYSICAL_ID));
            }
            if (dabStationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE)) {
                dabIdInfo.setPhysicalidtype(dabStationIdInfo
                        .getInt(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE));
            }
            if (dabStationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID)) {
                dabIdInfo.setLogicalid(dabStationIdInfo
                        .getInt(RadioConstants.RADIO_KEY_LOGICAL_ID));
            }
            if (dabStationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE)) {
                dabIdInfo.setLogicalidtype(dabStationIdInfo
                        .getInt(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE));
            }
            dabComponent.setPrimaryId(dabIdInfo);
        }
        TraceLog.exitLog();
        return dabComponent;
    }

    /**
     * @Brief  Method to return last saved StationInfo of current profile
     * @return StationInfo : returns stationinfo.
     */
    public StationInfo getLastSavedStationInfo() {
        return mLastSavedStationInfo;
    }

    /**
     * @Brief Method to check whether PA is ready
     */
    public void checkPaIsReady() {
        mLogUtility.info(RadioServiceDabLogIds.RADIO_PA_ON_RESUME_PA_STATUS, "checkPaIsReady");
        TraceLog.log(Log.INFO, RadioConstants.TAG, "checkPsIsReady");
        mKeyHandler.post(new PaRetryAction());
    }

    /**
     * @brief Class for handling runnable method.
     */
    class PaRetryAction implements Runnable {

        /**
         * Member variable for keeping the retry count.
         */
        private int mRetryCount;

        /**
         * Member variable for keeping the delay time.
         */
        private int mDelay = 500;

        /**
         * @brief This is the default constructor for PaRetryAction.
         */
        public PaRetryAction() {
            mRetryCount = RadioConstants.ZERO_VALUE;
        }

        /**
         * @brief This method is called when the handler is started.
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            try {
                if (mPersonalAccountListenerService != null
                        && !mPersonalAccountListenerService.isPersonalAccountInitialised()
                        && mRetryCount < PA_RETRY_COUNT) {
                    mLogUtility.info(RadioServiceDabLogIds.RADIO_PA_NOT_READY_RETRY, mRetryCount);
                    mKeyHandler.postDelayed(ProfileManager.PaRetryAction.this, mDelay);
                    mRetryCount++;
                } else if (mPersonalAccountListenerService != null
                        && mPersonalAccountListenerService.isPersonalAccountInitialised()) {
                    if (mKeyHandler != null) {
                        mKeyHandler.removeCallbacksAndMessages(null);
                    }
                    mLogUtility.info(RadioServiceDabLogIds.RADIO_PA_READY, "PA is success");
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "PA is success");
                    if (!RadioCommonInfo.getInstance().getRadioPersonalAccountStatus()) {
                        mLogUtility.info(RadioServiceDabLogIds.RADIO_PA_NOTIFY_TO_HMI, "PA notify to HMI");
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "PA notify to HMI");
                        RadioCommonInfo.getInstance().setRadioPersonalAccountStatus(true);
                        mSourceNotifications.onRadioPersonalAccountReady();
                    }
                } else {
                    if (mKeyHandler != null) {
                        mKeyHandler.removeCallbacksAndMessages(null);
                    }
                    if (mPersonalAccountListenerService == null) {
                        mLogUtility.info(RadioServiceDabLogIds.RADIO_PA_INTERFACE_NULL,
                                "mPersonalAccountListenerService null");
                    } else {
                        mLogUtility.info(RadioServiceDabLogIds.RADIO_PA_FAILED, "PA was failed");
                    }
                }
            } catch (RemoteException e) {
                mLogUtility.info(RadioServiceDabLogIds.RADIO_PA_REMOTE_EXCEPTION, "PA RemoteException");
                TraceLog.exceptionLog(JSON_EXCEPTION, e);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to handle notification from personal account when connected profile is active.
     */
    class PersonalAccountConnectedProfileListener extends IPersonalAccountConnectedProfileListener.Stub {
        /**
         * @brief This method is used to Notify cloud profile data to other modules
         * @param profilePropertyData : cloud profile data
         */
        @Override
        public void notifyProfilePropertyChangeFromCloud(String profilePropertyData) {
            synchronized (mLock) {
                try {
                    if (profilePropertyData != null) {
                        validateProfilePropertyChangeFromCloud(profilePropertyData);
                    } else {
                        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "profilePropertyData notifyProfilePropertyChangeFromCloud");
                        saveCurrentPresetListToPa();
                        mPersonalAccountUtilInterface.notifyKeyValueChange(RadioConstants.PA_MODULE_ID_RADIO, false);
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("Remote Exception", e);
                } catch (JSONException e) {
                    TraceLog.exceptionLog("JSON Exception", e);
                }
            }
        }

        /**
         * @brief This method is used to Notify other modules for fetch latest data from database
         * @param type : type = CLOUD_ACCOUNT_DATA_LOADED(21)
         */
        @Override
        public void notifyProfilePropertyChanges(int type) {
            mLogUtility.info(RadioServiceLogIds.CONNECTED_NOTIFY_PROFILE_PROPERTY_CHANGES, type);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "profilePropertyData changeType: " + type);
            if (type == RadioConstants.CLOUD_ACCOUNT_DATA_LOADED) {
                RadioCommonInfo.getInstance().setRadioPersonalAccountStatus(true);
                mSourceNotifications.onRadioPersonalAccountReady();
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "profilePropertyData");
            }
        }
    }

    /**
     * @brief Method to validate data received from cloud.
     * @param profilePropertyData : data from cloud.
     */
    private void validateProfilePropertyChangeFromCloud(String profilePropertyData) throws RemoteException {
        ArrayList<PresetList> presetListArrayList = new ArrayList<>();
        if (profilePropertyData != null) {
            boolean hasCloudKey = false;
            try {
                JSONObject jsonObject = new JSONObject(profilePropertyData);
                if (jsonObject.has(RadioConstants.CONNECTED_PROFILE_PRESET_KEY)) {
                    mLogUtility.info(RadioServiceLogIds.CONNECTED_PROFILE_PRESET_KEY_PRESENCE, true);
                    hasCloudKey = true;
                    mPersonalAccountUtilInterface
                            .notifyKeyValueChange(RadioConstants.PA_MODULE_ID_RADIO, true);
                    /* The Value that can be obtained by Key "Preset_01_to_Preset_50" received in profilePropertyData
                        is a character string. Therefore, after removing the escape character from Value,
                        pass the string to the constructor. */
                    String strPresetData = jsonObject.getString(RadioConstants.CONNECTED_PROFILE_PRESET_KEY);
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "strPresetData Before: " + strPresetData);
                    JSONObject jsonObjectPresetData = new JSONObject(strPresetData);
                    if (jsonObjectPresetData.has(RadioConstants.R1L_PRESET_KEY)) {
                        JSONObject jsonPresetListObj = jsonObjectPresetData
                                .getJSONObject(RadioConstants.R1L_PRESET_KEY);
                        if (jsonPresetListObj.has(RADIO_KEY_PRESET_LIST)) {
                            JSONArray jArray = jsonPresetListObj.getJSONArray(RADIO_KEY_PRESET_LIST);
                            if (mParsePresetList != null && !mParsePresetList.isEmpty()) {
                                boolean isCloudDataUpdated = false;
                                for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                                        < mParsePresetList.size(); presetIndex++) {
                                    /*Handles list size if length of preset list is small or
                                    larger than current market preset size*/
                                    if (presetIndex < jArray.length()) {
                                        JSONObject presetObj = jArray.getJSONObject(presetIndex);
                                        TraceLog.log(Log.INFO, RadioConstants.TAG, "profilePropertyData: "
                                                + presetObj.toString());
                                        boolean isValid = validatePresetItemFromCloud(presetObj);
                                        TraceLog.log(Log.INFO, RadioConstants.TAG, "profilePropertyData isValid: "
                                                + isValid);
                                        if (isValid) {
                                            presetListArrayList.add(parseJsonToPresetList(presetObj));
                                        } else {
                                            presetListArrayList.add(mParsePresetList.get(presetIndex));
                                            isCloudDataUpdated = true;
                                        }
                                    } else {
                                        presetListArrayList.add(mParsePresetList.get(presetIndex));
                                        isCloudDataUpdated = true;
                                    }
                                }
                                //Store data to personal account.
                                String presetData = createMixedPresetJsonData(presetListArrayList);
                                savePresetData(presetData);
                                if (isCloudDataUpdated) {
                                    mPersonalAccountUtilInterface
                                            .notifyProfilePropertyChangeStatus(RadioConstants
                                                    .PA_MODULE_ID_RADIO, ACCOUNT_UPDATE_SUCCESS);
                                } else {
                                    mPersonalAccountUtilInterface
                                            .notifyProfilePropertyChangeStatus(RadioConstants
                                                    .PA_MODULE_ID_RADIO, ACCOUNT_NO_CHANGE);
                                }
                                TraceLog.log(Log.DEBUG, RadioConstants.TAG,
                                        PROFILE_MANAGER_LOG_STRING_PARSE_JSON_STRING + jArray);
                            } else {
                                mLogUtility.warn(RadioServiceLogIds.CURNT_PROFILE_PRESET_LIST_INVALID,
                                        "mParsePresetList null or empty");
                                mPersonalAccountUtilInterface
                                        .notifyProfilePropertyChangeStatus(RadioConstants
                                                .PA_MODULE_ID_RADIO, ACCOUNT_NO_CHANGE);
                            }
                        } else {
                            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, RADIO_KEY_PRESET_LIST);
                            saveCurrentPresetListToPa();
                            mPersonalAccountUtilInterface
                                    .notifyProfilePropertyChangeStatus(RadioConstants
                                            .PA_MODULE_ID_RADIO, ACCOUNT_NO_CHANGE);
                        }
                    } else {
                        mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, RadioConstants.R1L_PRESET_KEY);
                        saveCurrentPresetListToPa();
                        mPersonalAccountUtilInterface
                                .notifyProfilePropertyChangeStatus(RadioConstants
                                        .PA_MODULE_ID_RADIO, ACCOUNT_NO_CHANGE);
                    }
                } else {
                    mLogUtility.info(RadioServiceLogIds.CONNECTED_PROFILE_PRESET_KEY_PRESENCE, false);
                    mPersonalAccountUtilInterface.notifyKeyValueChange(RadioConstants.PA_MODULE_ID_RADIO, false);
                    saveCurrentPresetListToPa();
                }
            } catch (JSONException e) {
                mLogUtility.warn(RadioServiceLogIds.CONNECTED_PROFILE_PRESET_JSON_EX);
                TraceLog.exceptionLog("JSON Exception", e);
                if (hasCloudKey == true) {
                    mPersonalAccountUtilInterface.notifyProfilePropertyChangeStatus(RadioConstants
                                    .PA_MODULE_ID_RADIO, ACCOUNT_NO_CHANGE);
                }
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "profilePropertyData");
        }
    }

    /**
     * @brief Method to save current preset list to PA if preset list is not received from cloud.
     */
    private void saveCurrentPresetListToPa() throws JSONException {
        if (mParsePresetList != null && !mParsePresetList.isEmpty()) {
            //Store current preset list to personal account since there is no data from cloud.
            String presetData = createMixedPresetJsonData(mParsePresetList);
            savePresetData(presetData);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "profilePropertyData");
        }
    }

    /**
     * @brief  Method to validate Preset item received from cloud(invalid or Source not present).
     * @param  r1lPresetObj : Preset object.
     * @return returns true if valid false if invalid.
     */
    private boolean validatePresetItemFromCloud(JSONObject r1lPresetObj) throws JSONException {
        boolean isValid = true;
        if (r1lPresetObj.has(RadioConstants.PRESET_SOURCE_TYPE)) {
            int sxmPresence = RadioExtendedServiceManager.getInstance().getSxmAvailabilityFromFss();
            if (RadioConstants.PRESET_SOURCE_RADIO == r1lPresetObj.getInt(RadioConstants.PRESET_SOURCE_TYPE)) {
                if (r1lPresetObj.has(RadioConstants.RADIO_KEY_BAND)) {
                    int band = r1lPresetObj.getInt(RadioConstants.RADIO_KEY_BAND);
                    if (band == RadioConstants.Band.BAND_DAB && !RadioCommonInfo.getInstance().getDabPresence()) {
                        mLogUtility.warn(RadioServiceLogIds.CLOUD_PRESET_INVALID, "DAB presence false");
                        isValid = false;
                    }
                } else {
                    mLogUtility.warn(RadioServiceLogIds.CLOUD_PRESET_INVALID, RadioConstants.RADIO_KEY_BAND);
                    isValid = false;
                }
                if (!r1lPresetObj.has(RadioConstants.RADIO_KEY_FREQUENCY)) {
                    mLogUtility.warn(RadioServiceLogIds.CLOUD_PRESET_INVALID, RadioConstants.RADIO_KEY_FREQUENCY);
                    isValid = false;
                } else if (!r1lPresetObj.has(RADIO_KEY_STATION_ID_INFO_OBJ)) {
                    mLogUtility.warn(RadioServiceLogIds.CLOUD_PRESET_INVALID, RADIO_KEY_STATION_ID_INFO_OBJ);
                    isValid = false;
                } else if (r1lPresetObj.has(RADIO_KEY_STATION_ID_INFO_OBJ)) {
                    JSONObject stationIdInfo = r1lPresetObj.getJSONObject(RADIO_KEY_STATION_ID_INFO_OBJ);
                    if (!stationIdInfo.has(RADIO_KEY_STATION_ID_BAND)
                            || !stationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID)
                            || !stationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE)
                            || !stationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID)
                            || !stationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE)) {
                        mLogUtility.warn(RadioServiceLogIds.CLOUD_PRESET_INVALID, "Invalid stationIdInfo data");
                        isValid = false;
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "invalid station id");
                }
            } else if (RadioConstants.PRESET_SOURCE_SIRIUS == r1lPresetObj.getInt(RadioConstants.PRESET_SOURCE_TYPE)) {
                if (sxmPresence == RadioConstants.CONST_ONE) {
                    isValid = true;
                } else {
                    mLogUtility.warn(RadioServiceLogIds.NO_SXM_PRESENCE_INVALID);
                    isValid = false;
                }
            } else {
                mLogUtility.warn(RadioServiceLogIds.CLOUD_PRESET_CONTENT_TYPE_NOT_PRESENT);
                isValid = false;
            }
        } else {
            mLogUtility.warn(RadioServiceLogIds.CLOUD_PRESET_CONTENT_TYPE_NOT_PRESENT);
            isValid = false;
        }
        return isValid;
    }
}
