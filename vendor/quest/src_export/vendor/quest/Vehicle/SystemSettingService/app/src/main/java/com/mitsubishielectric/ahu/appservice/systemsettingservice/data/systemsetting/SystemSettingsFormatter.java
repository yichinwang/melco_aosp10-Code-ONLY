/**
 * @file SystemSettingsFormatter.java
 * @brief Contains stub for vehicle properties.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.appmanager.AppManager;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.config.IVehicleCfgServiceListener;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ism.IIsmManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.media.MediaSettingManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.normalrvc.NormalRvcServiceManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.theme.ThemeManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.JudgmentState;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.MyProfileListIndex;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.SettingMainListIndex;

import com.mitsubishielectric.ahu.thememanager.MeaaTheme;

import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


/**
 * @brief SystemSettingsFormatter.java : contains stub for vehicle properties.
 */
public class SystemSettingsFormatter implements ISystemSettingsFormatter {

    /**
     * Specifies whether the web action API is enabled.
     */
    private static final String INSTANT_APPS_ENABLED = "instant_apps_enabled";

    /**
     * Instance variable for VsmServiceInterfaceManager.
     */
    private static SystemSettingsFormatter sInstance = new SystemSettingsFormatter();

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private final VehicleCfgManager mVehicleCfgManager = VehicleCfgManager.getInstance();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of application context
     */
    private Context mContext;

    /**
     * Variable of type ArrayList<SettingsListItem> for SettingDetailsList </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mSettingDetailsList = new ArrayList<>();

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
            .getProprtyValue();

    /**
     * Instance of SystemSettingsInterfaceManager.
     */
    private SystemSettingManager mSystemSettingsManager = SystemSettingManager
            .getInstance();

    /**
     * Variable of type ArrayList<SettingsListItem> for System Credential ListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mSystemCredentialListItems = new ArrayList<>();

    /**
     * Member Variable to hold the Setting Main List
     */
    private ArrayList<SettingsListItem> mMainListItems = new ArrayList<>();

    /**
     * Variable of to hold Vehicle model.
     */
    private String mVehicleModel = SystemSettingServiceConstant.BLANK_STRING;

    /**
     * Variable of to hold Vehicle model.
     */
    private String mAccessoryId = SystemSettingServiceConstant.BLANK_STRING;


    /**
     * Member variable to store the features with available vehicle models.
     */
    private HashMap<Integer, ArrayList<Integer>> mFeaturesWithVehicleModelsMap;

    /**
     * instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Member variable to store instance of IIsmManager.
     */
    private IIsmManager mIsmManager;

    /**
     * Member variable to store status of tbm GPS fail Status.
     */
    private boolean mTbmGpsStatusReceived = false;

    /**
     * @brief Instance of IVehicleCfgServiceListener.
     */
    private IVehicleCfgServiceListener mVehicleCfgServiceListener = new IVehicleCfgServiceListener() {

        /**
         * @brief Interface to notify the received config value.
         * @param configConstant : Config constant.
         * @param value : Config value.
         */
        @Override
        public void onConfigValueReceived(String configConstant, int value) {
            entryLog();
            exitLog();
        }

        /**
         * @brief Interface to notify the received config value.
         * @param kind : Config constant.
         * @param value : Config value.
         */
        @Override
        public void onConfigValueReceived(int kind, int value) {
            entryLog();
            mPropertyValueMap.put(kind, value);
            exitLog();
        }

        /**
         * @brief Interface to notify the received config value.
         * @param configConstant : Config constant.
         * @param value : Config value.
         */
        @Override
        public void onConfigValueReceived(String configConstant, String value) {
            entryLog();
            if (configConstant.equalsIgnoreCase(SystemSettingServiceConstant.VehicleProxy.VEHICLE_MODEL)) {
                mVehicleModel = value;
            } else if (configConstant.equalsIgnoreCase(SystemSettingServiceConstant.VehicleProxy
                    .ACCESSORY_MODEL_NUMBER)) {
                mAccessoryId = value;
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "CONFIG VALUE :" + configConstant);
            }

            exitLog();
        }
    };

    /**
     * Costructor of SystemSettingsFormatter.
     */
    private SystemSettingsFormatter() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mFeaturesWithVehicleModelsMap = mUtil.featuresMapWithVehicleModels();
        mIsmManager = IsmManager.getInstance();
    }

    /**
     * @brief Method to set application context.
     */
    @Override
    public void setContext(Context context) {
        entryLog();
        mContext = context;
        subscribeVehicleCfgListener();
        exitLog();
    }

    /**
     * @return Instance of VsmServiceInterfaceManager.
     * @brief To get the Instance of VsmServiceInterfaceManager.
     */
    public static SystemSettingsFormatter getInstance() {
        return sInstance;
    }

    /**
     * @brief This method subscribe to the listeners of VehicleCfgManager.
     */
    @Override
    public void subscribeVehicleCfgListener() {
        entryLog();
        mVehicleCfgManager.subscribeCfgListener(mVehicleCfgServiceListener);
        exitLog();
    }

    /**
     * @return mVehicleModel : Vehicle model.
     * @brief Method to get the Vehicle Model.
     */
    public String getVehicleModel() {
        entryLog();
        exitLog();
        return mVehicleModel;
    }

    /**
     * @return mAccessoryId : AccessoryId
     * @brief Method to get the Vehicle Model.
     */
    public String getAccessoryId() {
        entryLog();
        exitLog();
        return mAccessoryId;
    }

    /**
     * @param settingId : intSettingDataStub
     * @return List<SettingsListItem> : List of Setting items </SettingsListItem>
     * @brief Get info of available setting based on vehicle config
     */
    @Override
    public ArrayList<SettingsListItem> getAvailableSettings(int settingId) {

        TraceLog.entryLog();

        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.MAIN_SETTINGS:
                mSettingDetailsList = getMainSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.DISPLAY:
                mSettingDetailsList = getDisplaySettings();
                break;

            case VsmServiceInterfaceConstants.Kind.NAVIGATION:
                mSettingDetailsList = getNavigationSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE:
            case VsmServiceInterfaceConstants.Kind.CLOCK_SETTINGS:
                mSettingDetailsList = getClockAndDateSettings(settingId);
                break;

            case VsmServiceInterfaceConstants.Kind.RESET:
                mSettingDetailsList = getResetSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES:
                mSettingDetailsList = getSoftwareUpdateSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SET_DATE:
                mSettingDetailsList = getSetDateddmmyySettings();
                break;

            case VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME:
                mSettingDetailsList = getSetThemeSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.PHONE_BLUETOOTH:
                mSettingDetailsList = getPhoneBluetoothItems();
                break;

            case VsmServiceInterfaceConstants.Kind.AUDIO:
                mSettingDetailsList = getAudioItems();
                break;

            case VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT:
                mSettingDetailsList = getVolumeAdjustmentItems();
                break;

            case VsmServiceInterfaceConstants.Kind.MY_PROFILE:
                mSettingDetailsList = getMyProfileItems();
                break;

            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
                mSettingDetailsList = getLanguageSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.GEOLOCATION:
                mSettingDetailsList = getGeolocationSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.CAMERA:
                mSettingDetailsList = getCameraItems();
                break;

            case VsmServiceInterfaceConstants.Kind.TRAILER_REVERSE_GUIDANCE:
                mSettingDetailsList = getTrailerReverseSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE:
                mSettingDetailsList = getSafetyAndDrivingAssistanceSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_SENSE:
                mSettingDetailsList = getKeySenseSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS:
                mSettingDetailsList = getKeyOffOptionsSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.NOTIFICATION:
                mSettingDetailsList = getNotificationSettings();
                break;

            case SysInterfaceConstant.Kind.RADIO_SET_UP:
                mSettingDetailsList = getRadioSetupItems();
                break;

            case SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES:
                mSettingDetailsList = getDabCategoriesItems();
                break;

            case VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION:
                mSettingDetailsList = getSystemInfoSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS:
                mSettingDetailsList = getEncryptionAndCredentialsSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO:
                mSettingDetailsList = getVersionInfoSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SYSTEM_LICENSE_INFO:
                mSettingDetailsList = getLicenseSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS:
                mSettingDetailsList = getTrustedCredentials();
                break;

            case VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM:
                mSettingDetailsList = getTrustedCredentialsforSystem();
                break;

            case VsmServiceInterfaceConstants.Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS:
                mSettingDetailsList = getTrustedCredentialsforUser();
                break;

            case VsmServiceInterfaceConstants.Kind.SYSTEM_OPENING_LINKS:
                mSettingDetailsList = getOpeningLinksSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SIRIUS_XM_SETTINGS:
                mSettingDetailsList = getSiriusXmSettingsItems();
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
                mSettingDetailsList = getParkSenseFrontVolumeSettingsList();
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
                mSettingDetailsList = getParkSenseRearVolumeSettingsList();
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:
                mSettingDetailsList = getKeySenseFrontVolumeSettingsList();
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:
                mSettingDetailsList = getKeySenseRearVolumeSettingsList();
                break;
            case VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND:
                mSettingDetailsList = getWelcomeOnboardSoundSettingsList();
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHTS:
                mSettingDetailsList = getLightSettings();
                break;
            case VsmServiceInterfaceConstants.Kind.SECOND_APP_PACKAGES_LIST:
                mSettingDetailsList = getSoftwarePackageList();
                break;

            default:
                log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "getAvailablesettings setting Id not handled : " + settingId);
                break;
        }

        TraceLog.exitLog();

        return (ArrayList<SettingsListItem>) mSettingDetailsList.clone();

    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Software Package List item list.
     */
    private ArrayList<SettingsListItem> getSoftwarePackageList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> softwarePackagesListItems = new ArrayList<>();
        int[] optionsList = {};
        HashMap<String, Boolean> softwarePackageMap = AppManager.getInstance().getSecondAppHashMap();
        for (Map.Entry<String, Boolean> packageinfo : softwarePackageMap.entrySet()) {
            SettingsListItem softwarePackageItem = new SettingsListItem(
                    SystemSettingServiceConstant.DEFAULT_SETTING_VALUE,
                    VsmServiceInterfaceConstants.Kind.SECOND_APP_PACKAGES_LIST,
                    SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList,
                    getWorkingCondition());
            softwarePackageItem.setSettingName(packageinfo.getKey());
            softwarePackageItem.setSettingId(getPackageNo(packageinfo.getKey()));
            softwarePackageItem.setSettingValue((packageinfo.getValue()) ? 1 : 0);
            softwarePackagesListItems.add(softwarePackageItem);
        }
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "second App Packages : " + softwarePackagesListItems.toString());
        return softwarePackagesListItems;
    }

    /**
     * @return int : Package No
     * @brief Method to get Package No
     */
    private int getPackageNo(String packageName) {
        TraceLog.entryLog();
        int packageNo;
        switch (packageName) {
            case SysInterfaceConstant.SecondAppPackage.AOTA_UPDATER:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.AOTA_UPDATER;
                break;
            case SysInterfaceConstant.SecondAppPackage.AOTA:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.AOTA;
                break;
            case SysInterfaceConstant.SecondAppPackage.ASSIST:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.ASSIST;
                break;
            case SysInterfaceConstant.SecondAppPackage.BATTERY_VEHICLE:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.BATTERY_VEHICLE;
                break;
            case SysInterfaceConstant.SecondAppPackage.ECO_ALGORITHM_SERVICE:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.ECO_ALGORITHM_SERVICE;
                break;
            case SysInterfaceConstant.SecondAppPackage.ECO_CACHING:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.ECO_CACHING;
                break;
            case SysInterfaceConstant.SecondAppPackage.IVA:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.IVA;
                break;
            case SysInterfaceConstant.SecondAppPackage.IVM:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.IVM;
                break;
            case SysInterfaceConstant.SecondAppPackage.MARKET:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.MARKET;
                break;
            case SysInterfaceConstant.SecondAppPackage.PHEV:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.PHEV;
                break;
            case SysInterfaceConstant.SecondAppPackage.SOS:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.SOS;
                break;
            case SysInterfaceConstant.SecondAppPackage.TC:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.TC;
                break;
            case SysInterfaceConstant.SecondAppPackage.WIFI_HOTSTOP:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.WIFI_HOTSTOP;
                break;
            case SysInterfaceConstant.SecondAppPackage.MHEV:
                packageNo = SysInterfaceConstant.SecondAppRequestCode.MHEV;
                break;
            default:
                packageNo = SystemSettingServiceConstant.INVALID_INT_VALUE;
        }
        TraceLog.exitLog();
        return packageNo;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Light Settings list item list.
     */
    public ArrayList<SettingsListItem> getLightSettings() {

        TraceLog.entryLog();
        ArrayList<SettingsListItem> lightDetailListItems = new ArrayList<>();

        if (mUtil.isPNetArchitecture()) {
            if (getStatus(VsmServiceInterfaceConstants.Kind.PROXI_PROXIMITY_WAKEUP)
                    == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                int proximityWakeUpStatus =
                        getStatus(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU);
                SettingsListItem settingsListItem = new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.PROXIMITY_WU,
                        VsmServiceInterfaceConstants.Kind.LIGHTS, proximityWakeUpStatus,
                        null, getWorkingCondition());
                settingsListItem.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                        .PROXI_PROXIMITY_WAKEUP);
                lightDetailListItems.add(settingsListItem);
            }
        } else {
            if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU)) {
                if (getStatus(VsmServiceInterfaceConstants.Kind.PROXI_PROXIMITY_WAKEUP)
                        == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                    int proximityWakeUpStatus =
                            getStatus(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU);
                    SettingsListItem settingsListItem = new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.PROXIMITY_WU,
                            VsmServiceInterfaceConstants.Kind.LIGHTS, proximityWakeUpStatus,
                            null, getWorkingCondition());
                    settingsListItem.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                            .PROXI_PROXIMITY_WAKEUP);
                    lightDetailListItems.add(settingsListItem);
                }
            }

        }

        TraceLog.exitLog();

        return lightDetailListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Language Settings list item list.
     */
    private ArrayList<SettingsListItem> getLanguageSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> languageListItems = new ArrayList<>();

        int[] languageIds = PersonalAccountManager.getInstance().getLanguageIds();
        int[] additionalLanguageIds = PersonalAccountManager.getInstance().getmAdditionalLanguageIds();

        for (int languageId : languageIds) {
            switch (languageId) {

                case CpuComServiceConstants.Language.ITALIAN:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.ITALIAN,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;

                case CpuComServiceConstants.Language.DEUTSCH:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.DEUTSCH,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;

                case CpuComServiceConstants.Language.ENGLISH:
                    if (!mUtil.isPNetArchitecture()) {
                        languageListItems.add(new SettingsListItem(
                                VsmServiceInterfaceConstants.LanguageId.ENGLISH,
                                VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_GET_LANGUAGE_SET, languageId);
                    }
                    break;
                case CpuComServiceConstants.Language.ESPANOL:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.ESPANOL,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.FRANCAIS:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.FRANCAIS,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.PORTUGUES:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.PORTUGUES,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.POLISH:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.POLISH,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.DUTCH:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.DUTCH,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.BRAZILIAN:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.BRAZILIAN,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.TURKISH:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.TURKISH,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.MEXICAN:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.MEXICAN,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.ENGLISH_US:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.ENGLISH_US,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.CANADIAN:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.CANADIAN,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.RUSSIAN:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.RUSSIAN,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.CHINESE:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.CHINESE,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.JAPANESE:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.JAPANESE,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.KOREAN:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.KOREAN,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                default:
                    break;

            }
        }

        for (int languageId : additionalLanguageIds) {
            switch (languageId) {
                case CpuComServiceConstants.Language.ARABIC:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.ARABIC,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.CZECH:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.CZECH,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.SLOVAK:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.SLOVAK,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                case CpuComServiceConstants.Language.HUNGARIAN:
                    languageListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.LanguageId.HUNGARIAN,
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                    break;
                default:
                    break;

            }
        }
        String deviceLocale = Locale.getDefault().toString();
        int languageSelected = getLanguageId(deviceLocale);

        final ArrayList<SettingsListItem> languageListItem
                = enableSelectedLanguage(languageListItems, languageSelected);
        TraceLog.exitLog();
        return languageListItem;
    }

    /**
     * @return ArrayList<SettingsListItem> : additionalLanguageListItems - additional Language item
     * list </SettingsListItem>
     * @brief Method to get addition Language Settings list item list.
     */
    private ArrayList<SettingsListItem> additionalLanguage(int additionalLanguage) {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> additionalLanguageListItems = new ArrayList<>();

        switch (additionalLanguage) {

            case VsmServiceInterfaceConstants.AdditionalLanguage.AD_RUSSIAN:
                additionalLanguageListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.LanguageId.RUSSIAN,
                        VsmServiceInterfaceConstants.Kind.LANGUAGE,
                        VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                break;
            case VsmServiceInterfaceConstants.AdditionalLanguage.AD_BRAZILIAN:
                additionalLanguageListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.LanguageId.BRAZILIAN,
                        VsmServiceInterfaceConstants.Kind.LANGUAGE,
                        VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                break;
            case VsmServiceInterfaceConstants.AdditionalLanguage.AD_BOTH_RUSSIAN_BRAZILIAN:
                additionalLanguageListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.LanguageId.RUSSIAN,
                        VsmServiceInterfaceConstants.Kind.LANGUAGE,
                        VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                additionalLanguageListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.LanguageId.BRAZILIAN,
                        VsmServiceInterfaceConstants.Kind.LANGUAGE,
                        VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                break;
            case VsmServiceInterfaceConstants.AdditionalLanguage.AD_ARABIC:
                additionalLanguageListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.LanguageId.ARABIC,
                        VsmServiceInterfaceConstants.Kind.LANGUAGE,
                        VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                break;
            case VsmServiceInterfaceConstants.AdditionalLanguage.AD_CZECH:
                additionalLanguageListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.LanguageId.CZECH,
                        VsmServiceInterfaceConstants.Kind.LANGUAGE,
                        VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                break;
            case VsmServiceInterfaceConstants.AdditionalLanguage.AD_SLOVAK:
                additionalLanguageListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.LanguageId.SLOVAK,
                        VsmServiceInterfaceConstants.Kind.LANGUAGE,
                        VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                break;
            case VsmServiceInterfaceConstants.AdditionalLanguage.AD_HUNGARIAN:
                additionalLanguageListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.LanguageId.HUNGARIAN,
                        VsmServiceInterfaceConstants.Kind.LANGUAGE,
                        VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                break;
            default:
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_NO_ADDITIONAL_LANGUAGE);
                break;
        }

        return additionalLanguageListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : languageListItems - Language item list </SettingsListItem>
     * @brief Method to enable the selected Language from the language list.
     */
    private ArrayList<SettingsListItem> enableSelectedLanguage(
            ArrayList<SettingsListItem> languageListItems, int languageSelected) {
        for (int listIndex = 0; listIndex < languageListItems.size(); listIndex++) {
            if (languageListItems.get(listIndex).getSettingId() == languageSelected) {
                languageListItems.get(listIndex).setSettingValue(SystemSettingServiceConstant
                        .ToggleSelection.CHECKED);
            }
        }
        return languageListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Display Settings list item list.
     */
    public ArrayList<SettingsListItem> getDisplaySettings() {

        TraceLog.entryLog();
        int[] optionsList = {};
        int screenSize = SystemSettingManager.getInstance().getScreenSize();
        ArrayList<SettingsListItem> displayDetailListItems = new ArrayList<>();

        if (mSystemSettingsManager.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mSystemSettingsManager.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            String deviceLocale = Locale.getDefault().toString();
            int selectedLanguage = getLanguageId(deviceLocale);
            SettingsListItem languageItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                    SystemSettingServiceConstant.DEFAULT_SETTING_TYPE, selectedLanguage, optionsList,
                    getWorkingCondition(), VsmServiceInterfaceConstants.DisplaySettingIndex.LANGUAGE);
            displayDetailListItems.add(languageItem);
        }

        optionsList = new int[]{
            VsmServiceInterfaceConstants.Display.DISPLAY_DISPLAY_MODE_AUTO,
            VsmServiceInterfaceConstants.Display.DISPLAY_DISPLAY_MODE_MANUAL};
        displayDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.DISPLAY_MODE,
                VsmServiceInterfaceConstants.Kind.DISPLAY,
                getStatus(VsmServiceInterfaceConstants
                        .Kind.DISPLAY_MODE), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants.DisplaySettingIndex.DISPLAY_MODE));

        if (mUtil.isPNetArchitecture()) {
            optionsList = new int[]{1, 2, 3, 4, 5, 6, 7, 8};
        } else {
            optionsList = new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        }

        SettingsListItem headlightsOn = new SettingsListItem(VsmServiceInterfaceConstants.Kind
                .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON, VsmServiceInterfaceConstants.Kind.DISPLAY,
                getStatus(VsmServiceInterfaceConstants.Kind
                        .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants.DisplaySettingIndex.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON);

        SettingsListItem headlightsOff = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                VsmServiceInterfaceConstants.Kind.DISPLAY,
                getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF),
                optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.DisplaySettingIndex
                .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF);
        if (SystemSettingServiceConstant.FIRST_INDEX == getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_MODE)) {
            // Display mode Manual option selected.
            if (SysInterfaceConstant.DayNightModeStatus.NIGHT
                    == getStatus(SysInterfaceConstant.Kind.DAY_NIGHT_STATUS)) {
                // night mode active
                headlightsOn.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
                headlightsOff.setRestrictionStatus(JudgmentState.RESTRICTED);
            } else {
                // night mode not active
                headlightsOn.setRestrictionStatus(JudgmentState.RESTRICTED);
                headlightsOff.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
            }
        } else {
            //Display Mode Auto option selected.
            headlightsOn.setRestrictionStatus(JudgmentState.RESTRICTED);
            headlightsOff.setRestrictionStatus(JudgmentState.RESTRICTED);
        }

        displayDetailListItems.add(headlightsOn);
        displayDetailListItems.add(headlightsOff);


        if (ThemeManager.getInstance().getAllThemesForVehicleModel(mVehicleModel, mPropertyValueMap
                .get(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2))
                .size() > SystemSettingServiceConstant.MIN_NO_THEMES_COUNT) {
            SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME,
                    VsmServiceInterfaceConstants.Kind.DISPLAY,
                    getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME),
                    null, getWorkingCondition(),
                    VsmServiceInterfaceConstants.DisplaySettingIndex.DISPLAY_SET_THEME);
            settingsListItem.setRestrictionStatus(getStatus(
                    VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3));
            displayDetailListItems.add(settingsListItem);
        }

        //ThemeMode
        optionsList = new int[]{
            SysInterfaceConstant.ThemeMode.AUTO,
            SysInterfaceConstant.ThemeMode.DARK,
            SysInterfaceConstant.ThemeMode.LIGHT};
        SettingsListItem themeModeItem = new SettingsListItem(
                SysInterfaceConstant.Kind.THEME_MODE,
                SysInterfaceConstant.Kind.DISPLAY,
                getStatus(SysInterfaceConstant
                        .Kind.THEME_MODE), optionsList, getWorkingCondition());
        themeModeItem.setSettingIndex(MyProfileListIndex.THEME_MODE);
        displayDetailListItems.add(themeModeItem);

        if (isFeatureAvailable(SysInterfaceConstant.Kind.DISPLAY_UNITS)) {
            int clusterDisplayTypeValue = getStatus(VsmServiceInterfaceConstants
                    .Kind.PROXI_CLUSTER_DISPLAY_TYPE);
            if (clusterDisplayTypeValue != VsmServiceInterfaceConstants.ClusterDisplayType.BASE_DISPLAY) {

                optionsList = getDisplayUnitsOptionsList();
                int defaultDisplayUnitValue = mSystemSettingsManager.getStatus(
                        SysInterfaceConstant.Kind.DISPLAY_UNITS);
                if (defaultDisplayUnitValue != SysInterfaceConstant.INITIAL_VALUE) {
                    defaultDisplayUnitValue = contains(optionsList, defaultDisplayUnitValue);
                }
                displayDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS,
                        VsmServiceInterfaceConstants.Kind.DISPLAY,
                        defaultDisplayUnitValue, optionsList, getWorkingCondition(),
                        VsmServiceInterfaceConstants.DisplaySettingIndex.DISPLAY_UNITS));
            }

        }
        if (mUtil.isPNetArchitecture() || mUtil.isDT25()) {
            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants
                    .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER)) {
                displayDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                        VsmServiceInterfaceConstants.Kind.DISPLAY,
                        getStatus(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER),
                        null, getWorkingCondition(),
                        VsmServiceInterfaceConstants.DisplaySettingIndex.FUEL_SAVER_DISPLAY_IN_CLUSTER));
            }
        } else {
            if (isFeatureAvailable(VsmServiceInterfaceConstants
                    .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER)) {
                displayDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                        VsmServiceInterfaceConstants.Kind.DISPLAY,
                        getStatus(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER),
                        null, getWorkingCondition(),
                        VsmServiceInterfaceConstants.DisplaySettingIndex.FUEL_SAVER_DISPLAY_IN_CLUSTER));
            }
        }


        displayDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.TOUCH_SCREEN_BEEP,
                VsmServiceInterfaceConstants.Kind.DISPLAY,
                getStatus(VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.DisplaySettingIndex.TOUCH_SCREEN_BEEP));

        if (VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_THEMED_SOUNDS)) {
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                optionsList = null;
            } else {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_NEVER,
                    VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ONCE_A_DAY,
                    VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ALWAYS};
            }

            displayDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.WELCOME_ONBOARD_SOUND,
                    VsmServiceInterfaceConstants.Kind.DISPLAY,
                    getStatus(VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND),
                    optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants.DisplaySettingIndex.WELCOME_ONBOARD_SOUND));
        }

        displayDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.SHOW_MAIN_CATEGORY_BAR_LABELS,
                VsmServiceInterfaceConstants.Kind.DISPLAY,
                getStatus(VsmServiceInterfaceConstants.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.DisplaySettingIndex.SHOW_MAIN_CATEGORY_BAR_LABELS));

        int navRepetitionMenu = mPropertyValueMap.get(SysInterfaceConstant.Kind
                .PROXI_NAV_REPETITION_MENU);
        if ((isFeatureAvailable(VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN))
                && (navRepetitionMenu == SystemSettingServiceConstant.INITIAL_VALUE_ONE)) {
            displayDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.DISPLAY_NAV_TURN_BY_TURN,
                    VsmServiceInterfaceConstants.Kind.DISPLAY,
                    getStatus(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants
                    .DisplaySettingIndex.DISPLAY_NAV_TURN_BY_TURN));
        }

        int proxyphoneRepetition = mPropertyValueMap.get(SysInterfaceConstant.Kind
                .PROXI_PHONE_REPETITION);
        int proxyPhoneRepetionMenu = mPropertyValueMap.get(SysInterfaceConstant.Kind
                .PROXI_PHONE_REPETITION_MENU);
        if (mUtil.isPNetArchitecture()) {
            int phoneRepetitionMenu = FeatureSetServiceManager.getInstance()
                    .getVsmIntFeature(VsmServiceInterfaceConstants.Kind.PHONE_INFORMATION_IN_CLUSTER_ENABLED);
            if (phoneRepetitionMenu == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                displayDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                        VsmServiceInterfaceConstants.Kind.DISPLAY,
                        getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION),
                        null, getWorkingCondition(), VsmServiceInterfaceConstants
                        .DisplaySettingIndex.PHONE_POP_UPS_DISPLAY_IN_CLUSTER));
            }
        } else if (proxyphoneRepetition == SystemSettingServiceConstant.INITIAL_VALUE_ONE
                && isFeatureAvailable(VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)) {
            displayDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                    VsmServiceInterfaceConstants.Kind.DISPLAY,
                    getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants
                    .DisplaySettingIndex.PHONE_POP_UPS_DISPLAY_IN_CLUSTER));
        } else if (proxyPhoneRepetionMenu == SystemSettingServiceConstant.INITIAL_VALUE_ONE
                && (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)
                || mUtil.isDT25())) {
            displayDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                    VsmServiceInterfaceConstants.Kind.DISPLAY,
                    getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants
                    .DisplaySettingIndex.PHONE_POP_UPS_DISPLAY_IN_CLUSTER));
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "BT NOT EXPECTED VALUE");
        }

        if (false) {

            displayDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS,
                    VsmServiceInterfaceConstants.Kind.DISPLAY,
                    getStatus(VsmServiceInterfaceConstants.Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.DisplaySettingIndex
                    .MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS));

        }


        TraceLog.exitLog();
        return displayDetailListItems;
    }


    /**
     * @return ArrayList<NavigationSettingsListItem> : Available item list </NavigationSettingsListItem>
     * @brief Method to get Navigation list item list.
     */

    public ArrayList<SettingsListItem> getNavigationSettings() {
        TraceLog.entryLog();

        ArrayList<SettingsListItem> navigationDetailListItems = new ArrayList<>();

        navigationDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.SHOW,
                VsmServiceInterfaceConstants.Kind.NAVIGATION,
                getStatus(VsmServiceInterfaceConstants.Kind.SHOW),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.NavigationSettingIndex.SHOW));

        navigationDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.MAPVIEW,
                VsmServiceInterfaceConstants.Kind.NAVIGATION,
                getStatus(VsmServiceInterfaceConstants.Kind.MAPVIEW),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.NavigationSettingIndex.MAP_VIEW));

        navigationDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.ROUTING,
                VsmServiceInterfaceConstants.Kind.NAVIGATION,
                getStatus(VsmServiceInterfaceConstants.Kind.ROUTING),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.NavigationSettingIndex.ROUTING));


        navigationDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.SOUND,
                VsmServiceInterfaceConstants.Kind.NAVIGATION,
                getStatus(VsmServiceInterfaceConstants.Kind.SOUND),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.NavigationSettingIndex.SOUND));


        navigationDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.GENERAL,
                VsmServiceInterfaceConstants.Kind.NAVIGATION,
                getStatus(VsmServiceInterfaceConstants.Kind.GENERAL),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.NavigationSettingIndex.GENERAL));

        TraceLog.exitLog();
        return navigationDetailListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Park Sense Front Volume Settings list item list.
     */
    private ArrayList<SettingsListItem> getParkSenseFrontVolumeSettingsList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> parkSenseFrontVolume = new ArrayList<>();
        parkSenseFrontVolume.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_LOW,
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        parkSenseFrontVolume.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_MED,
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        parkSenseFrontVolume.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_HIGH,
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PARKSENSE_FRONT_VOLUME_VALUE, value);
        if (value != SysInterfaceConstant.INVALID_VALUE && value < parkSenseFrontVolume.size()) {
            parkSenseFrontVolume.get(value)
                    .setSettingValue(SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        }
        TraceLog.exitLog();
        return parkSenseFrontVolume;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Park Sense Rear Volume Settings list item list.
     */
    private ArrayList<SettingsListItem> getParkSenseRearVolumeSettingsList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> parkSenseRearVolumeListItems = new ArrayList<>();
        parkSenseRearVolumeListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_LOW,
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        parkSenseRearVolumeListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_MED,
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        parkSenseRearVolumeListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_HIGH,
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PARKSENSE_REAR_VOLUME_VALUE, value);
        if (value != SysInterfaceConstant.INVALID_VALUE
                && value < parkSenseRearVolumeListItems.size()) {
            parkSenseRearVolumeListItems.get(value)
                    .setSettingValue(SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        }
        TraceLog.exitLog();
        return parkSenseRearVolumeListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Park Sense Front Volume Settings list item list in KEY SENSE
     */
    private ArrayList<SettingsListItem> getKeySenseFrontVolumeSettingsList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> keyParkSenseFrontVolume = new ArrayList<>();

        keyParkSenseFrontVolume.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_LOW,
                VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        keyParkSenseFrontVolume.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_MED,
                VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        keyParkSenseFrontVolume.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_HIGH,
                VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_KEY_SENSE_PAM_ALERT_FRONT_VOLUME, value);
        if (value < keyParkSenseFrontVolume.size()) {
            keyParkSenseFrontVolume.get(value)
                    .setSettingValue(SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        }
        TraceLog.exitLog();
        return keyParkSenseFrontVolume;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Park Sense Rear Volume Settings list item list  in KEY SENSE
     */
    private ArrayList<SettingsListItem> getKeySenseRearVolumeSettingsList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> keyParkSenseRearVolumeListItems = new ArrayList<>();
        keyParkSenseRearVolumeListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_LOW,
                VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        keyParkSenseRearVolumeListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_MED,
                VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        keyParkSenseRearVolumeListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_HIGH,
                VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_KEY_SENSE_PAM_ALERT_REAR_VOLUME, value);
        if (value < keyParkSenseRearVolumeListItems.size()) {
            keyParkSenseRearVolumeListItems.get(value)
                    .setSettingValue(SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        }
        TraceLog.exitLog();
        return keyParkSenseRearVolumeListItems;
    }




    /**
     * @brief Method to get Welcome Onboard Sound Settings list item list.
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     */
    private ArrayList<SettingsListItem> getWelcomeOnboardSoundSettingsList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> welcomeOnboardSoundListItems = new ArrayList<>();
        welcomeOnboardSoundListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ALWAYS,
                VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        welcomeOnboardSoundListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ONCE_A_DAY,
                VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        welcomeOnboardSoundListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_NEVER,
                VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));

        int value = getStatus(VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND);
        if (value != SysInterfaceConstant.INVALID_VALUE && value < welcomeOnboardSoundListItems.size()) {
            welcomeOnboardSoundListItems.get(value)
                    .setSettingValue(SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        }
        TraceLog.exitLog();
        return welcomeOnboardSoundListItems;
    }

    /**
     * @return ArrayList : main Settings
     * @brief Method to get Main Settings list.
     */
    public ArrayList<SettingsListItem> getMainSettings() {

        TraceLog.entryLog();
        int[] optionsList = {};
        mMainListItems.clear();

        SettingsListItem displayItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.DISPLAY,
                SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        displayItem.setSettingIndex(SettingMainListIndex.DISPLAY);
        addToMainList(displayItem);

        int clusterDisplayTypeValue = getStatus(VsmServiceInterfaceConstants
                .Kind.PROXI_CLUSTER_DISPLAY_TYPE);
        int clockParentId = VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE;
        /*if (clusterDisplayTypeValue == VsmServiceInterfaceConstants.ClusterDisplayType.BASE_DISPLAY) {
            clockParentId = VsmServiceInterfaceConstants.Kind.CLOCK_SETTINGS;
        } else {
            clockParentId = VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE;
        }*/
        SettingsListItem clockAndDateItem = new SettingsListItem(clockParentId,
                SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        clockAndDateItem.setSettingIndex(SettingMainListIndex.CLOCK_DATE);
        addToMainList(clockAndDateItem);

        if (!(mSystemSettingsManager.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mSystemSettingsManager.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
            String deviceLocale = Locale.getDefault().toString();
            int selectedLanguage = getLanguageId(deviceLocale);
            SettingsListItem languageItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                    SystemSettingServiceConstant.DEFAULT_SETTING_TYPE, selectedLanguage, optionsList,
                    getWorkingCondition());
            languageItem.setSettingIndex(SettingMainListIndex.LANGUAGE);
            addToMainList(languageItem);
        }

        int valetModeStatusValue = PersonalAccountManager.getInstance().getValetModeStatus();
        TraceLog.log("VALET", "valetModeStatusValue " + valetModeStatusValue);
        SettingsListItem resetItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.RESET,
                SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        resetItem.setSettingIndex(SettingMainListIndex.RESET);
        if (valetModeStatusValue == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            resetItem.setRestrictionStatus(JudgmentState.RESTRICTED);
        } else {
            resetItem.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
        }
        addToMainList(resetItem);


        SettingsListItem phoneBluetoothItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.PHONE_BLUETOOTH,
                SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        phoneBluetoothItem.setSettingIndex(SettingMainListIndex.PHONE_BLUETOOTH);
        addToMainList(phoneBluetoothItem);

        SettingsListItem audioItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.AUDIO,
                SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        audioItem.setSettingIndex(SettingMainListIndex.AUDIO);
        addToMainList(audioItem);

        int navPresence = mPropertyValueMap.get(SysInterfaceConstant.Kind
                .PROXI_NAV_PRESENCE);
        if (navPresence == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
            SettingsListItem navigationItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.NAVIGATION,
                    SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                    SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
            navigationItem.setSettingIndex(SettingMainListIndex.NAVIGATION);
            addToMainList(navigationItem);
        }

        boolean sTbmStatus = FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TBM_STATUS);
        TraceLog.log(Log.INFO, "TBM_STATUS", "Geolocation sTbmStatus " + sTbmStatus);

        if (!mUtil.isPNetArchitecture()) {
            if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {
                if (sTbmStatus == SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE
                        && VsmServiceInterfaceConstants.CommonProxy.PRESENT
                        == getStatus(VsmServiceInterfaceConstants.Kind.PROXI_GEOLOCATION)) {
                    SettingsListItem geolocationItem;
                    geolocationItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                            SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                            SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
                    geolocationItem.setSettingIndex(SettingMainListIndex.GEOLOCATION);

                    addToMainList(geolocationItem);
                }
            } else {
                if (VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                        .Kind.PROXI_CAN_NODE_35)
                        && VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                        .Kind.PROXI_GEOLOCATION)) {
                    SettingsListItem geolocationItem =
                            new SettingsListItem(VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                                    SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                                    SystemSettingServiceConstant.DEFAULT_SETTING_VALUE,
                                    optionsList, getWorkingCondition());
                    geolocationItem.setSettingIndex(SettingMainListIndex.GEOLOCATION);
                    addToMainList(geolocationItem);
                }
            }
        }

        if (isD2DjDsVehicleLine() && VsmServiceInterfaceConstants
                .CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                .Kind.PNET_PROXI_TBM_SECOND_GENERATION)) {
            TraceLog.log(Log.INFO, "PNET_PROXI_TBM_SECOND_GENERATION", "found ");
            SettingsListItem softwareUpdateItem =
                    new SettingsListItem(VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES,
                            SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                            SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
            softwareUpdateItem.setSettingIndex(SettingMainListIndex.SOFTWARE_UPDATE);
            addToMainList(softwareUpdateItem);
        } else if (isRuVehicleLine() && SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE == sTbmStatus) {
            TraceLog.log(Log.INFO, "PNET_PROXI_NETCFG_TBM", "found ");
            SettingsListItem softwareUpdateItem =
                    new SettingsListItem(VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES,
                            SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                            SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
            softwareUpdateItem.setSettingIndex(SettingMainListIndex.SOFTWARE_UPDATE);
            addToMainList(softwareUpdateItem);

        } else if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TBM_STATUS)
                == SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE) {
            SettingsListItem softwareUpdateItem =
                    new SettingsListItem(VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES,
                            SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                            SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
            softwareUpdateItem.setSettingIndex(SettingMainListIndex.SOFTWARE_UPDATE);
            addToMainList(softwareUpdateItem);
        } else {
            if (VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                    .Kind.PROXI_CAN_NODE_35)) {
                SettingsListItem softwareUpdateItem =
                        new SettingsListItem(VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES,
                                SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                                SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
                softwareUpdateItem.setSettingIndex(SettingMainListIndex.SOFTWARE_UPDATE);
                addToMainList(softwareUpdateItem);
            }
        }
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_GETSXM_AVAILSTATUS,
                "ssf_getMainSetting_Value:" + mSystemSettingsManager.getSiriusXmAvailabilityStatus());
        if (mSystemSettingsManager.getSiriusXmAvailabilityStatus()
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            SettingsListItem siriusXmItem =
                    new SettingsListItem(VsmServiceInterfaceConstants.Kind.SIRIUS_XM_SETTINGS,
                            SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                            SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
            siriusXmItem.setSettingIndex(SettingMainListIndex.SIRIUS_XM_SETTINGS);
            addToMainList(siriusXmItem);
        }

        if (mSystemSettingsManager.getRadioSetupAvailabilityStatus()
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            SettingsListItem radioSetupItem =
                    new SettingsListItem(SysInterfaceConstant.Kind.RADIO_SET_UP,
                            SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                            SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
            radioSetupItem.setSettingIndex(SettingMainListIndex.RADIO_SETUP);
            addToMainList(radioSetupItem);
        }

        SettingsListItem cameraItem =
                new SettingsListItem(VsmServiceInterfaceConstants.Kind.CAMERA,
                        SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                        SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        cameraItem.setSettingIndex(SettingMainListIndex.CAMERA);
        addToMainList(cameraItem);

        SettingsListItem notificationItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.NOTIFICATION,
                SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        notificationItem.setSettingIndex(SettingMainListIndex.NOTIFICATION);
        addToMainList(notificationItem);

        SettingsListItem sysInfoItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION,
                SystemSettingServiceConstant.DEFAULT_SETTING_TYPE, SystemSettingServiceConstant.DEFAULT_SETTING_VALUE,
                optionsList, getWorkingCondition());
        sysInfoItem.setSettingIndex(SettingMainListIndex.SYSTEM_INFORMATION);
        addToMainList(sysInfoItem);

        SettingsListItem myProfile =
                new SettingsListItem(VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                        SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                        SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        myProfile.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.MY_PROFILE);
        addToMainList(myProfile);

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_SENSE)) {
            SettingsListItem keysense =
                    new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                            SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                            SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
            keysense.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.KEY_SENSE);
            keysense.setRestrictionStatus(getStatus(
                    VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3));
            addToMainList(keysense);
        }


        SettingsListItem keyOffOption =
                new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                        SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                        SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        keyOffOption.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.KEY_OFF_OPTIONS);
        addToMainList(keyOffOption);

        SettingsListItem safety = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                SystemSettingServiceConstant.DEFAULT_SETTING_TYPE,
                SystemSettingServiceConstant.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        safety.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.SAFETY_AND_ASSISTANCE);
        addToMainList(safety);

        int vehicleLineConfiguration = getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);

        if (!(mSystemSettingsManager.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mSystemSettingsManager.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
            //keep unit list always at the last
            if (vehicleLineConfiguration != VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA
                    || (vehicleLineConfiguration == VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA
                    && clusterDisplayTypeValue != VsmServiceInterfaceConstants.ClusterDisplayType.BASE_DISPLAY)) {
                SettingsListItem unitList = new SettingsListItem(VsmServiceInterfaceConstants.Kind.UNITS,
                        SystemSettingServiceConstant.DEFAULT_SETTING_TYPE, SystemSettingServiceConstant
                        .DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
                unitList.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);

                mMainListItems.add(unitList);
            }
        }

        //To get tbm gps fail status, since received value is override by default value(0),
        // sending request once gain to get the TBM status
        if (!mTbmGpsStatusReceived) {
            SystemSettingManager.getInstance().getTbmGpsFailStatus();
            mTbmGpsStatusReceived = true;
        }


        TraceLog.exitLog();
        return (ArrayList<SettingsListItem>) mMainListItems.clone();
    }

    /**
     * Method to check the vehicle line configuration is RU or not
     *
     * @return
     */
    private boolean isRuVehicleLine() {
        TraceLog.entryLog();
        boolean isRu;
        int vehicleLineConfiguration = getStatus(
                VsmServiceInterfaceConstants.Kind.PNET_PROXI_VEHICLE_LINE);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "isRuVehicleLine() " + vehicleLineConfiguration);
        if (vehicleLineConfiguration == VsmServiceInterfaceConstants.PNetProxyVehicleLine.RU) {
            isRu = true;
        } else {
            isRu = false;
        }
        TraceLog.exitLog();
        return isRu;
    }

    /**
     * Method to check the vehicle line configuration is D2/DJ/DT/DS or not
     *
     * @return
     */
    private boolean isD2DjDsVehicleLine() {
        TraceLog.entryLog();
        boolean isDjD2DsDt;
        int vehicleLineConfiguration = getStatus(
                VsmServiceInterfaceConstants.Kind.PNET_PROXI_VEHICLE_LINE);
        if (vehicleLineConfiguration == VsmServiceInterfaceConstants.PNetProxyVehicleLine.DT
                || vehicleLineConfiguration == VsmServiceInterfaceConstants.PNetProxyVehicleLine.DS
                || vehicleLineConfiguration == VsmServiceInterfaceConstants.PNetProxyVehicleLine.D2
                || vehicleLineConfiguration == VsmServiceInterfaceConstants.PNetProxyVehicleLine.DJ) {
            isDjD2DsDt = true;
        } else {
            isDjD2DsDt = false;
        }

        TraceLog.exitLog();
        return isDjD2DsDt;
    }

    /**
     * Method to add setting to main list
     */
    private void addToMainList(SettingsListItem settingsListItem) {
        TraceLog.entryLog();
        if (getAvailableSettings(settingsListItem.getSettingId()).size()
                > SystemSettingServiceConstant.DEFAULT_INT_VALUE) {
            mMainListItems.add(settingsListItem);
        }
        TraceLog.exitLog();
    }

    /**
     * @param array : options array.
     * @param key   : value to find the index position.
     * @return int : index
     * @brief Method to search item.
     */
    public int contains(int[] array, int key) {
        int selectionItem = SystemSettingServiceConstant.ZERO_INDEX;
        boolean valueExist = false;
        for (int value : array) {
            if (value == key) {
                valueExist = true;
                break;
            } else {
                selectionItem++;
            }
        }
        if (!valueExist) {
            selectionItem = SystemSettingServiceConstant.ZERO_INDEX;
        }
        return selectionItem;
    }

    /**
     * @param parentId : Clock and Date
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Clock and Date Settings list item list.
     */
    public ArrayList<SettingsListItem> getClockAndDateSettings(int parentId) {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> clockAndDisplayDetailListItems = new ArrayList<>();

        int proxiNavPresence = getStatus(SysInterfaceConstant
                .Kind.PROXI_NAV_PRESENCE);

        Boolean workingCondition = getWorkingCondition();

        //NB : As per FRQA-4335, currently always display the clock setting.

        int disableDisplayRadioClock = getStatus(SysInterfaceConstant.Kind.PROXI_DISABLE_DISPLAY_RADIO_CLOCK);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_DISPLAY_RADIO_CLOCK, disableDisplayRadioClock);

        if (mUtil.isPNetArchitecture()) {
            if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS)) {
                clockAndDisplayDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS,
                        parentId,
                        getStatus(VsmServiceInterfaceConstants
                                .Kind.SYNC_TIME_WITH_GPS),
                        null, workingCondition));
            }
        } else {
            if (proxiNavPresence == SysInterfaceConstant.CommonProxy.PRESENT) {
                clockAndDisplayDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS,
                        parentId,
                        getStatus(VsmServiceInterfaceConstants
                                .Kind.SYNC_TIME_WITH_GPS),
                        null, workingCondition));
            }
        }


        optionsList = new int[]{1, 2, 3, 12};

        clockAndDisplayDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS,
                parentId,
                getStatus(VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS), optionsList, workingCondition));
        optionsList = new int[]{0, 1, 2, 3, 59};

        clockAndDisplayDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind
                        .SET_TIME_MINUTES,
                parentId,
                getStatus(VsmServiceInterfaceConstants.Kind.SET_TIME_MINUTES), optionsList, workingCondition));

        clockAndDisplayDetailListItems = checkTimeFormatAndSetHours(clockAndDisplayDetailListItems);


        optionsList = new int[]{
            VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_12_HRS,
            VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_24_HRS};
        clockAndDisplayDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                parentId,
                getStatus(VsmServiceInterfaceConstants.Kind
                        .TIME_FORMAT_12_24), optionsList, workingCondition));

        optionsList = new int[]{
            VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_PM,
            VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_AM};
        boolean timeConversionStatus = true;
        if (getStatus(VsmServiceInterfaceConstants.Kind
                .TIME_FORMAT_12_24) != SystemSettingServiceConstant.DEFAULT_SETTING_VALUE
                || (getStatus(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS)
                != SystemSettingServiceConstant.DEFAULT_SETTING_VALUE
                && proxiNavPresence == SysInterfaceConstant.CommonProxy.PRESENT)) {
            timeConversionStatus = false;
        }
        TraceLog.log(Log.INFO, "AM/PM", "SSF TC status " + getStatus(VsmServiceInterfaceConstants.Kind
                .TIME_CONVERSION));
        clockAndDisplayDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TIME_CONVERSION,
                parentId,
                getStatus(VsmServiceInterfaceConstants.Kind
                        .TIME_CONVERSION), optionsList, timeConversionStatus));

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.SHOW_TIME_IN_STATUS_BAR)
                || mUtil.isPNetArchitecture() || mUtil.isDT25()) {
            clockAndDisplayDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SHOW_TIME_IN_STATUS_BAR,
                    parentId,
                    getStatus(VsmServiceInterfaceConstants.Kind.SHOW_TIME_IN_STATUS_BAR),
                    null, workingCondition));
        }

        int dateFormat = mSystemSettingsManager.getStatus(VsmServiceInterfaceConstants.Kind.DATE_FORMAT);
        int dateFormatType;
        if (dateFormat == SysInterfaceConstant.DateFormat.MM_DD_YY) {
            dateFormatType = VsmServiceInterfaceConstants.Kind.DATE_MM_DD_YY;
            optionsList = new int[]{getMonth(), getDay(), getYearLastTwoDigit()};
        } else if (dateFormat == SysInterfaceConstant.DateFormat.DD_MM_YY) {
            dateFormatType = VsmServiceInterfaceConstants.Kind.DATE_DD_MM_YY;
            optionsList = new int[]{getDay(), getMonth(), getYearLastTwoDigit()};
        } else if (dateFormat == SysInterfaceConstant.DateFormat.YY_MM_DD) {
            dateFormatType = VsmServiceInterfaceConstants.Kind.DATE_YY_MM_DD;
            optionsList = new int[]{getYearLastTwoDigit(), getMonth(), getDay()};
        } else {
            dateFormatType = VsmServiceInterfaceConstants.Kind.DATE_DD_MM_YY;
            optionsList = new int[]{getDay(), getMonth(), getYearLastTwoDigit()};
        }

        clockAndDisplayDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SET_DATE,
                parentId, dateFormatType, optionsList, workingCondition));


        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.SHOW_TIME_DURING_SCREEN_OFF)) {
            clockAndDisplayDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SHOW_TIME_DURING_SCREEN_OFF,
                    VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SHOW_TIME_DURING_SCREEN_OFF),
                    null, workingCondition));
        }

        clockAndDisplayDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF,
                VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE,
                getStatus(VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF),
                null, workingCondition));

        //clockAndDisplayDetailListItems = setTimeConversionBasedOnHours(clockAndDisplayDetailListItems);

        TraceLog.exitLog();
        return clockAndDisplayDetailListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Software Update Settings list item list.
     */
    private ArrayList<SettingsListItem> getSoftwareUpdateSettings() {
        TraceLog.entryLog();

        ArrayList<SettingsListItem> softwareUpdateListItems = new ArrayList<>();

        SettingsListItem settingsListItem = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI,
                VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES,
                getStatus(VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI),
                null, getWorkingCondition());
        settingsListItem.setRestrictionStatus(getStatus(
                VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3));
        softwareUpdateListItems.add(settingsListItem);

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.CHECK_FOR_SOFTWARE_UPDATES)) {
            SettingsListItem checkForUpdatesItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.CHECK_FOR_SOFTWARE_UPDATES,
                    VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES,
                    getStatus(VsmServiceInterfaceConstants.Kind.CHECK_FOR_SOFTWARE_UPDATES),
                    null, getWorkingCondition());
            checkForUpdatesItem.setRestrictionStatus(getStatus(
                    VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3));
            softwareUpdateListItems.add(checkForUpdatesItem);
        }

        TraceLog.exitLog();
        return softwareUpdateListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Reset Settings list item list.
     */
    private ArrayList<SettingsListItem> getResetSettings() {
        TraceLog.entryLog();

        ArrayList<SettingsListItem> resetListItems = new ArrayList<>();
        int valetModeStatusValue = PersonalAccountManager.getInstance().getValetModeStatus();
        Boolean isEnableStatus;
        if (valetModeStatusValue == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            isEnableStatus = SystemSettingServiceConstant.DEFAULT_BOOLEAN_FALSE_VALUE;
        } else {
            isEnableStatus = SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE;
        }


        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind
                .RESET_APP_DRAWER_TO_DEFAULT_ORDER) || new Util().isPNetArchitecture()
                || mUtil.isDT25()) {
            resetListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER,
                    VsmServiceInterfaceConstants.Kind.RESET,
                    getStatus(VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER),
                    null, isEnableStatus));
        }

        SettingsListItem settingsListItem = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION,
                VsmServiceInterfaceConstants.Kind.RESET,
                getStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION),
                null, isEnableStatus);
        int countryCode = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        if (countryCode == VsmServiceInterfaceConstants.CountryCode.HONG_KONG) {
            settingsListItem.setRestrictionStatus(getStatus(
                    VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1));
        } else {
            settingsListItem.setRestrictionStatus(getStatus(
                    VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4));
        }
        resetListItems.add(settingsListItem);

        resetListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION,
                VsmServiceInterfaceConstants.Kind.RESET,
                getStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION),
                null, isEnableStatus));

        resetListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION,
                VsmServiceInterfaceConstants.Kind.RESET,
                getStatus(VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION),
                null, isEnableStatus));

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind
                .RESET_WIFI_PASSWORD_PROJECTION) || new Util().isPNetArchitecture()
                || mUtil.isDT25()) {
            resetListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.RESET_WIFI_PASSWORD_PROJECTION,
                    VsmServiceInterfaceConstants.Kind.RESET,
                    getStatus(VsmServiceInterfaceConstants.Kind.RESET_WIFI_PASSWORD_PROJECTION),
                    null, isEnableStatus));
        }
        resetListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.RESET_FACTORY_RESET,
                VsmServiceInterfaceConstants.Kind.RESET,
                getStatus(VsmServiceInterfaceConstants.Kind.RESET_FACTORY_RESET),
                null, isEnableStatus));
        TraceLog.exitLog();
        return resetListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to set 12 or 24 hours based on time format selection.
     */
    public ArrayList<SettingsListItem> checkTimeFormatAndSetHours(ArrayList<SettingsListItem>
                                                                          setHoursSettingList) {
        int[] optionsList;
        SettingsListItem hourSettingList = setHoursSettingList.get(getPositionOfItemFromList(
                VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS, setHoursSettingList));

        if (getStatus(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_INDEX_SECOND) {
            optionsList = new int[]{0, 1, 2, 23};
            hourSettingList.setSettingPossibleValues(optionsList);
        } else {
            optionsList = new int[]{1, 2, 3, 12};
            hourSettingList.setSettingPossibleValues(optionsList);
        }
        return setHoursSettingList;
    }

    /**
     * @param settingValue      : int
     * @param settingsListItems : Setting item list.
     * @return int : index of item in settingsListItems
     * @brief Method to get position of item form settingsListItems
     */
    private int getPositionOfItemFromList(int settingValue,
                                          List<SettingsListItem> settingsListItems) {
        int itemCount;
        boolean found = false;
        for (itemCount = 0; itemCount < settingsListItems.size(); itemCount++) {
            SettingsListItem settingsListItem = settingsListItems.get(itemCount);
            if (settingValue == settingsListItem.getSettingId()) {
                found = true;
                break;
            }
        }
        if (found == false) {
            itemCount = -1;
        }

        return itemCount;
    }


    /**
     * @return int : current System Date-Year
     * @brief Method to get the System Current Date Year.
     */
    public int getYear() {
        return Calendar.getInstance().get(Calendar.YEAR);
    }

    /**
     * @return int : current System Date-Year
     * @brief Method to get the System Current Date Year.
     */
    public int getYearLastTwoDigit() {
        return Calendar.getInstance().get(Calendar.YEAR) % 100;
    }

    /**
     * @return int : System Current Date-Month
     * @brief Method to get the System Current Date Month.
     */
    public int getMonth() {
        int calendarMonth = Calendar.getInstance().get(Calendar.MONTH);
        return ++calendarMonth;
    }

    /**
     * @return int : System Current Day Of Month
     * @brief Method to get the System Current Date Day Of Month.
     */
    public int getDay() {
        return Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
    }

    /**
     * @return int : System Current Time-Hours
     * @brief Method to get the System Current Time of Hours.
     */
    public int getHours() {
        return Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
    }

    /**
     * @return int : System Current Time-Minutes
     * @brief Method to get the System Current Time of Minutes.
     */
    public int getMinutes() {
        int value = Calendar.getInstance().get(Calendar.MINUTE);
        return value;
    }

    /**
     * @return list of SettingsListItem : availableListItems- Available item list
     * @brief Get sub list of Set Date DD/MM/YY
     */
    private ArrayList<SettingsListItem> getSetDateddmmyySettings() {
        TraceLog.entryLog();
        int[] optionsList;

        ArrayList<SettingsListItem> availableListItems = new ArrayList<>();

        optionsList = new int[]{1, 2, 3, Calendar.getInstance()
                .getActualMaximum(Calendar.DAY_OF_MONTH)};
        SettingsListItem date = new SettingsListItem(VsmServiceInterfaceConstants.Kind.SET_DATE_DAY,
                VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE, getDay(), optionsList, getWorkingCondition());
        optionsList = new int[]{1, 2, 3, 12};
        SettingsListItem month = new SettingsListItem(VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH,
                VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE, getMonth(), optionsList, getWorkingCondition());
        optionsList = new int[]{10, 11, 12, 13, 99};
        SettingsListItem year = new SettingsListItem(VsmServiceInterfaceConstants.Kind.SET_DATE_YEAR,
                VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE, getYearLastTwoDigit(),
                optionsList, getWorkingCondition());

        int dateFormat = mSystemSettingsManager.getStatus(VsmServiceInterfaceConstants.Kind.DATE_FORMAT);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_DATE_FORMAT, dateFormat);
        if (dateFormat == SysInterfaceConstant.DateFormat.MM_DD_YY) {
            availableListItems.add(month);
            availableListItems.add(date);
            availableListItems.add(year);
        } else if (dateFormat == SysInterfaceConstant.DateFormat.DD_MM_YY) {
            availableListItems.add(date);
            availableListItems.add(month);
            availableListItems.add(year);
        } else if (dateFormat == SysInterfaceConstant.DateFormat.YY_MM_DD) {
            availableListItems.add(year);
            availableListItems.add(month);
            availableListItems.add(date);
        } else {
            availableListItems.add(date);
            availableListItems.add(month);
            availableListItems.add(year);
        }

        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Set Theme Settings list item list.
     */
    public ArrayList<SettingsListItem> getSetThemeSettings() {
        TraceLog.entryLog();
        int vehicleBrand = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2);
        List<MeaaTheme> themeList = ThemeManager.getInstance().getAllThemesForVehicleModel(mVehicleModel, vehicleBrand);

        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "SetTheme _getAllThemesForVehicleModel : "
                + Arrays.toString(themeList.toArray()));

        ArrayList<SettingsListItem> displaySetThemeListItems = new ArrayList<>();
        int selectedTheme = -1;

        MeaaTheme activeTheme = ThemeManager.getInstance().getActiveTheme();
        if (activeTheme != null) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SET_THEME_SETTINGS, activeTheme.getName());
        }

        for (int i = 0; i < themeList.size(); i++) {
            SettingsListItem settingsListItem = new SettingsListItem((i + SystemSettingServiceConstant.THEME_ID),
                    VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME,
                    SystemSettingServiceConstant.ToggleSelection.NOT_CHECKED,
                    null, getWorkingCondition());
            //settingsListItem.setSettingName(themeList.get(i).getName());
            String sDisplayTheme = Utils.getStringResource(mContext,
                    SystemSettingServiceConstant.VEHICLE_DISPLAY_THEME);
            String sThemeName = String.format(sDisplayTheme, i + 1);
            settingsListItem.setSettingName(sThemeName);
            if (themeList.get(i).equals(activeTheme)) {
                selectedTheme = i;
            }
            displaySetThemeListItems.add(settingsListItem);
        }

        enableSelectedTheme(displaySetThemeListItems, selectedTheme);
        TraceLog.exitLog();
        return displaySetThemeListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : themeListItems - Theme item list </SettingsListItem>
     * @brief Method to enable the selected Theme from the themes list.
     */
    private ArrayList<SettingsListItem> enableSelectedTheme(
            ArrayList<SettingsListItem> themeListItems, int themeSelected) {
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_FORMATTER_SELECTED_THEME, themeSelected);

        for (int listIndex = 0; listIndex < themeListItems.size(); listIndex++) {
            if (listIndex == themeSelected) {
                themeListItems.get(listIndex).setSettingValue(SystemSettingServiceConstant
                        .ToggleSelection.CHECKED);
                break;
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "EnableSelectedTheme Unchecked");
            }
        }
        return themeListItems;
    }

    /**
     * @param localeId : Locale Id.
     * @brief Method to get language ID corresponding to Locale.
     */
    public int getLanguageId(String localeId) {

        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Formatter_getLanguageId_locale"
                + localeId);
        int language;
        int mLanguageSet = PersonalAccountManager.getInstance().getCurrentLanguageSet();

        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_GET_LANGUAGE_SET, mLanguageSet);
        if (mUtil.isPNetArchitecture()) {
            language = VsmServiceInterfaceConstants.LanguageId.ENGLISH_US;
        } else {
            language = VsmServiceInterfaceConstants.LanguageId.ENGLISH;
        }
        switch (localeId) {
            case VsmServiceInterfaceConstants.LocaleId.ITALIAN:
                language = VsmServiceInterfaceConstants.LanguageId.ITALIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.ENGLISH:
                if (!mUtil.isPNetArchitecture()) {
                    language = VsmServiceInterfaceConstants.LanguageId.ENGLISH;
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_GET_LOCAL_LANGUAGE_ID, localeId);
                }
                break;
            case VsmServiceInterfaceConstants.LocaleId.ESPANOL:
                language = VsmServiceInterfaceConstants.LanguageId.ESPANOL;
                break;
            case VsmServiceInterfaceConstants.LocaleId.FRANCAIS:
                language = VsmServiceInterfaceConstants.LanguageId.FRANCAIS;
                break;
            case VsmServiceInterfaceConstants.LocaleId.PORTUGUES:
                language = VsmServiceInterfaceConstants.LanguageId.PORTUGUES;
                break;
            case VsmServiceInterfaceConstants.LocaleId.POLISH:
                language = VsmServiceInterfaceConstants.LanguageId.POLISH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.DUTCH:
                language = VsmServiceInterfaceConstants.LanguageId.DUTCH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.DEUTSCH:
                language = VsmServiceInterfaceConstants.LanguageId.DEUTSCH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.BRAZILIAN:
                language = VsmServiceInterfaceConstants.LanguageId.BRAZILIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.TURKISH:
                language = VsmServiceInterfaceConstants.LanguageId.TURKISH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.MEXICAN:
                if (mLanguageSet == VsmServiceInterfaceConstants.FIRST_INDEX) {
                    language = VsmServiceInterfaceConstants.LanguageId.ESPANOL;
                } else {
                    language = VsmServiceInterfaceConstants.LanguageId.MEXICAN;
                }
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "getLang_localeId_ESPANOL" + language);
                break;
            case VsmServiceInterfaceConstants.LocaleId.ENGLISH_US:
                language = VsmServiceInterfaceConstants.LanguageId.ENGLISH_US;
                break;
            case VsmServiceInterfaceConstants.LocaleId.CANADIAN:
                language = VsmServiceInterfaceConstants.LanguageId.CANADIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.RUSSIAN:
                language = VsmServiceInterfaceConstants.LanguageId.RUSSIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.CHINESE:
                language = VsmServiceInterfaceConstants.LanguageId.CHINESE;
                break;
            case VsmServiceInterfaceConstants.LocaleId.JAPANESE:
                language = VsmServiceInterfaceConstants.LanguageId.JAPANESE;
                break;
            case VsmServiceInterfaceConstants.LocaleId.KOREAN:
                language = VsmServiceInterfaceConstants.LanguageId.KOREAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.ARABIC:
                language = VsmServiceInterfaceConstants.LanguageId.ARABIC;
                break;
            case VsmServiceInterfaceConstants.LocaleId.CZECH:
                language = VsmServiceInterfaceConstants.LanguageId.CZECH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.SLOVAK:
                language = VsmServiceInterfaceConstants.LanguageId.SLOVAK;
                break;
            case VsmServiceInterfaceConstants.LocaleId.HUNGARIAN:
                language = VsmServiceInterfaceConstants.LanguageId.HUNGARIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.FRENCH:
                language = VsmServiceInterfaceConstants.LanguageId.FRANCAIS;
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "getLang_localeId" + language);
                break;

            default:
                break;
        }
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "getLang_return" + language);

        return language;
    }


    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Geolocation Settings list item list.
     */
    private ArrayList<SettingsListItem> getGeolocationSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> geoLocationListItems = new ArrayList<>();
        SettingsListItem settingsListItem;
        int status = getStatus(VsmServiceInterfaceConstants.Kind.GEOLOCATION);
        if (getVehicleModel().equalsIgnoreCase(VsmServiceInterfaceConstants
                .VehicleModelString.G_CHEROKEE) || mUtil.isDT25()) {
            status = mUtil.getActualValue(VsmServiceInterfaceConstants.Kind.GEOLOCATION, status);
        }

        if (VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                .Kind.TBM_GPS_FAIL_STATUS)) {

            settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                    VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                    status, null, false);
            settingsListItem.setRestrictionStatus(JudgmentState.RESTRICTED);
            settingsListItem.setIsEnable(false);
        } else {
            settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                    VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                    status, null, getWorkingCondition());
            settingsListItem.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
            settingsListItem.setIsEnable(true);
        }

        geoLocationListItems.add(settingsListItem);
        TraceLog.exitLog();
        return geoLocationListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Phone/Bluetooth Settings list item list.
     */
    private ArrayList<SettingsListItem> getPhoneBluetoothItems() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> phoneBluetoothListItems = new ArrayList<>();

        SettingsListItem settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.DEVICE_MAMAGER,
                VsmServiceInterfaceConstants.Kind.PHONE_BLUETOOTH,
                VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE, null, getWorkingCondition());
        int eCallStatus = getStatus(VsmServiceInterfaceConstants.Kind.SETTING_ECALL_STATUS);
        if (eCallStatus == SystemSettingServiceConstant.INITIAL_VALUE) {
            settingsListItem.setIsEnable(false);
        } else {
            settingsListItem.setIsEnable(true);
        }
        phoneBluetoothListItems.add(settingsListItem);

        phoneBluetoothListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.DO_NOT_DISTURB_ALL,
                VsmServiceInterfaceConstants.Kind.PHONE_BLUETOOTH,
                getStatus(VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL),
                null, getWorkingCondition()));

        SettingsListItem enableTwoActivePhones = new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.ENABLE_TWO_ACTIVE_PHONES,
                VsmServiceInterfaceConstants.Kind.PHONE_BLUETOOTH,
                getStatus(VsmServiceInterfaceConstants.Kind.ENABLE_TWO_ACTIVE_PHONES), null, getWorkingCondition());
        int enableTwoActivePhoneEnableStatus = getStatus(VsmServiceInterfaceConstants.Kind.THREE_WAY_CALL_STATUS);
        if (enableTwoActivePhoneEnableStatus == SystemSettingServiceConstant.DEFAULT_PHONE_VALUE_TRUE) {
            enableTwoActivePhones.setIsEnable(false);
        } else if (enableTwoActivePhoneEnableStatus == SystemSettingServiceConstant.DEFAULT_PHONE_VALUE_FALSE) {
            enableTwoActivePhones.setIsEnable(true);
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "BT NOT EXPECTED VALUE : " + enableTwoActivePhoneEnableStatus);
        }
        phoneBluetoothListItems.add(enableTwoActivePhones);

        if (mUtil.isPNetArchitecture()) {
            int phoneRepetitionMenu = FeatureSetServiceManager.getInstance()
                    .getVsmIntFeature(VsmServiceInterfaceConstants.Kind.PHONE_INFORMATION_IN_CLUSTER_ENABLED);
            if (phoneRepetitionMenu == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                phoneBluetoothListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                        VsmServiceInterfaceConstants.Kind.PHONE_BLUETOOTH,
                        getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION),
                        null, getWorkingCondition()));
            }
        } else {
            int proxyphoneRepetition = mPropertyValueMap.get(SysInterfaceConstant.Kind
                    .PROXI_PHONE_REPETITION);
            int proxyPhoneRepetionMenu = mPropertyValueMap.get(SysInterfaceConstant.Kind
                    .PROXI_PHONE_REPETITION_MENU);
            if (proxyphoneRepetition == SystemSettingServiceConstant.INITIAL_VALUE_ONE
                    && isFeatureAvailable(VsmServiceInterfaceConstants
                    .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)) {
                phoneBluetoothListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                        VsmServiceInterfaceConstants.Kind.PHONE_BLUETOOTH,
                        getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION),
                        null, getWorkingCondition()));
            } else if (proxyPhoneRepetionMenu == SystemSettingServiceConstant.INITIAL_VALUE_ONE
                    && (getVehicleModel().equalsIgnoreCase(VsmServiceInterfaceConstants
                    .VehicleModelString.G_CHEROKEE) || mUtil.isDT25())) {
                phoneBluetoothListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                        VsmServiceInterfaceConstants.Kind.PHONE_BLUETOOTH,
                        getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION),
                        null, getWorkingCondition()));
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "BT NOT EXPECTED VALUE");
            }
        }
        TraceLog.exitLog();
        return phoneBluetoothListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Audio Settings list item list.
     */
    private ArrayList<SettingsListItem> getAudioItems() {
        TraceLog.entryLog();

        ArrayList<SettingsListItem> audioListItems = new ArrayList<>();

        if (!MediaSettingManager.getInstance().isOptionAvailable(
                VsmServiceInterfaceConstants.Kind.BALANCE)) {
            audioListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.BALANCE_FADE,
                    VsmServiceInterfaceConstants.Kind.AUDIO,
                    getStatus(VsmServiceInterfaceConstants.Kind.BALANCE_FADE),
                    null, getWorkingCondition()));
        }

        if (!MediaSettingManager.getInstance().isOptionAvailable(
                VsmServiceInterfaceConstants.Kind.EQUALIZER)) {
            audioListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.EQUALIZER,
                    VsmServiceInterfaceConstants.Kind.AUDIO,
                    getStatus(VsmServiceInterfaceConstants.Kind.EQUALIZER),
                    null, getWorkingCondition()));
        }

        if (!MediaSettingManager.getInstance().isOptionAvailable(
                VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME)) {
            audioListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.SPEED_ADJUSTED_VOLUME,
                    VsmServiceInterfaceConstants.Kind.AUDIO,
                    getStatus(VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME),
                    null, getWorkingCondition()));
        }

        if (!MediaSettingManager.getInstance().isOptionAvailable(
                VsmServiceInterfaceConstants.Kind.SURROUND_SOUND)) {
            SettingsListItem settingListItem = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.SURROUND_SOUND,
                    VsmServiceInterfaceConstants.Kind.AUDIO,
                    getStatus(VsmServiceInterfaceConstants.Kind.SURROUND_SOUND),
                    null, getWorkingCondition());
            int surroundSoundAvailability = getStatus(VsmServiceInterfaceConstants
                    .Kind.SURROUND_SOUND_AVAILABILITY);
            if (surroundSoundAvailability == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                settingListItem.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
                settingListItem.setIsEnable(true);
            } else {
                settingListItem.setRestrictionStatus(JudgmentState.RESTRICTED);
                settingListItem.setIsEnable(false);
            }
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "surroundSoundAvailability : "
                    + surroundSoundAvailability);
            audioListItems.add(settingListItem);
        }

        if (!MediaSettingManager.getInstance().isOptionAvailable(
                VsmServiceInterfaceConstants.Kind.LOUDNESS)) {
            audioListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.LOUDNESS,
                    VsmServiceInterfaceConstants.Kind.AUDIO,
                    getStatus(VsmServiceInterfaceConstants.Kind.LOUDNESS),
                    null, getWorkingCondition()));
        }

        if (!MediaSettingManager.getInstance().isOptionAvailable(
                VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET)) {
            SettingsListItem settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.AUX_VOLUME_OFFSET,
                    VsmServiceInterfaceConstants.Kind.AUDIO, getStatus(VsmServiceInterfaceConstants
                    .Kind.AUX_VOLUME_OFFSET),
                    null, getWorkingCondition());
            int auxAvailability = getStatus(VsmServiceInterfaceConstants
                    .Kind.PROXI_AUX_AVAILABILITY);

            if (auxAvailability == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                settingsListItem.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
                settingsListItem.setIsEnable(true);
            } else {
                settingsListItem.setRestrictionStatus(JudgmentState.RESTRICTED);
                settingsListItem.setIsEnable(false);
            }
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "auxAvailability: "
                    + auxAvailability + " settingListItem: " + settingsListItem);
            audioListItems.add(settingsListItem);
        }

        audioListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.AUTO_PLAY,
                VsmServiceInterfaceConstants.Kind.AUDIO,
                getStatus(VsmServiceInterfaceConstants.Kind.AUTO_PLAY),
                null, getWorkingCondition()));
        if (!MediaSettingManager.getInstance().isOptionAvailable(
                VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO)) {
            audioListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.AUTO_ON_RADIO,
                    VsmServiceInterfaceConstants.Kind.AUDIO,
                    getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO),
                    null, getWorkingCondition()));
        }
        if (!MediaSettingManager.getInstance().isOptionAvailable(
                VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR)) {
            audioListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.RADIO_OFF_WITH_DOOR,
                    VsmServiceInterfaceConstants.Kind.AUDIO,
                    getStatus(VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR),
                    null, getWorkingCondition()));
        }

        audioListItems.add(new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.VOLUME_ADJUSTMENT,
                VsmServiceInterfaceConstants.Kind.AUDIO,
                getStatus(VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT),
                null, getWorkingCondition()));


        TraceLog.exitLog();
        return audioListItems;
    }

    /**
     * @param kind : Kind value.
     * @brief Method to get status of kind
     */
    private int getStatus(int kind) {
        TraceLog.entryLog();
        int value = mSystemSettingsManager.getStatus(kind);
        TraceLog.exitLog();
        return value;
    }

    private boolean getWorkingCondition() {
        TraceLog.entryLog();
        boolean workingCondition = false;
        if (getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
                == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {
            workingCondition = true;
        } else {
            TraceLog.log(Log.WARN, SystemSettingServiceConstant.TAG,
                    "WORKING CONDITION :" + workingCondition);
        }
        TraceLog.exitLog();
        return workingCondition;
    }

    /**
     * @return workingCondition
     * @brief Method to get TrailerConnectionStatus.
     */
    private boolean getTrailerconnectionStatus() {
        TraceLog.entryLog();
        boolean workingCondition;
        int trailervalue = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
        workingCondition = (trailervalue != NormalRvcServiceManager.getInstance()
                .getTrailerSvcConnectionStatus()) ? SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE
                : SystemSettingServiceConstant.DEFAULT_BOOLEAN_FALSE_VALUE;
        TraceLog.exitLog();
        return workingCondition;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get VolumeAdjustment items list.
     */

    public ArrayList<SettingsListItem> getVolumeAdjustmentItems() {

        TraceLog.entryLog();
        int[] optionsList = new int[39];

        ArrayList<SettingsListItem> volumeAdjDetailListItems = new ArrayList<>();

        for (int i = SystemSettingServiceConstant.VOLUME_MINVAL; i <= SystemSettingServiceConstant.VOLUME_MAXVAL; i++) {
            optionsList[i] = i;
        }

        volumeAdjDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind
                .VOLUME_MEDIA, VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT,
                getStatus(VsmServiceInterfaceConstants.Kind
                        .VOLUME_MEDIA), optionsList, getWorkingCondition()));

        volumeAdjDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind
                .VOLUME_PHONE, VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT,
                getStatus(VsmServiceInterfaceConstants.Kind
                        .VOLUME_PHONE), optionsList, getWorkingCondition()));

        SettingsListItem volumeNavigation = new SettingsListItem(VsmServiceInterfaceConstants.Kind
                .VOLUME_NAVIGATION, VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT,
                getStatus(VsmServiceInterfaceConstants.Kind
                        .VOLUME_NAVIGATION), optionsList, false);
        volumeNavigation.setRestrictionStatus(JudgmentState.RESTRICTED);
        volumeAdjDetailListItems.add(volumeNavigation);

        SettingsListItem volumeVoice = new SettingsListItem(VsmServiceInterfaceConstants.Kind
                .VOLUME_VOICE, VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT,
                getStatus(VsmServiceInterfaceConstants.Kind
                        .VOLUME_VOICE), optionsList, false);
        volumeVoice.setRestrictionStatus(JudgmentState.RESTRICTED);
        volumeAdjDetailListItems.add(volumeVoice);

        volumeAdjDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind
                .VOLUME_RINGTONE, VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT,
                getStatus(VsmServiceInterfaceConstants.Kind
                        .VOLUME_RINGTONE), optionsList, getWorkingCondition()));

        return volumeAdjDetailListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Camera Settings list item list.
     */
    private ArrayList<SettingsListItem> getCameraItems() {
        TraceLog.entryLog();

        TraceLog.entryLog();
        ArrayList<SettingsListItem> cameraListItems = new ArrayList<>();

        boolean svcDelayStatus = FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SVC_DELAY);

        if (svcDelayStatus) {
            SettingsListItem svcDelay = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.SVC_DELAY,
                    VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                    .Kind.SVC_DELAY), null, getWorkingCondition());

            svcDelay.setSettingIndex(VsmServiceInterfaceConstants.CameraSettingIndex.SVC_DELAY);
            cameraListItems.add(svcDelay);
        }

        boolean svcGuideLineStatus = FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES);
        if (svcGuideLineStatus) {
            SettingsListItem svcGuideLine = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.SVC_GUIDELINES,
                    VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                    .Kind.SVC_GUIDELINES), null, getWorkingCondition());
            svcGuideLine.setSettingIndex(VsmServiceInterfaceConstants.CameraSettingIndex.SVC_GUIDELINES);
            cameraListItems.add(svcGuideLine);
        }
        boolean pvcDelayStatus = FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_DELAY);
        if (pvcDelayStatus) {
            SettingsListItem parkViewDelay = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.PARK_VIEW_CAMERA_DELAY,
                    VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                    .Kind.PARK_VIEW_CAMERA_DELAY), null, getWorkingCondition());

            parkViewDelay.setSettingIndex(VsmServiceInterfaceConstants.CameraSettingIndex
                    .PV_BACKUP_CAMERA_DELAY);
            cameraListItems.add(parkViewDelay);

        }

        boolean staticGuidelineStatus = FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants
                        .Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES);
        if (staticGuidelineStatus) {
            SettingsListItem parkViewActive = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES,
                    VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                    .Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES), null, getWorkingCondition());

            parkViewActive.setSettingIndex(VsmServiceInterfaceConstants
                    .CameraSettingIndex.PV_BACKUP_CAMERA_FIXED_GUIDELINES);
            cameraListItems.add(parkViewActive);
        }


        boolean pvcGuidelineStatus = FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES);

        if (mUtil.isPNetArchitecture()) {

            boolean dynamicGuidelineStatus = FeatureSetServiceManager.getInstance()
                    .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind
                            .PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES);
            if (dynamicGuidelineStatus) {
                SettingsListItem parkViewActive = new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES,
                        VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                        .Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES), null, getWorkingCondition());

                parkViewActive.setSettingIndex(VsmServiceInterfaceConstants
                        .CameraSettingIndex.PV_BACKUP_CAMERA_ACTIVE_GUIDELINES);
                cameraListItems.add(parkViewActive);
            }

            boolean chmslDynamicCenterline = FeatureSetServiceManager.getInstance()
                    .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE);

            if (chmslDynamicCenterline) {
                SettingsListItem parkViewActive = new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE,
                        VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                        .Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE), null, getWorkingCondition());

                parkViewActive.setSettingIndex(VsmServiceInterfaceConstants
                        .CameraSettingIndex.PV_BACKUP_CAMERA_FIXED_GUIDELINES);
                cameraListItems.add(parkViewActive);
            }
            boolean chmslGuidelines = FeatureSetServiceManager.getInstance()
                    .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE);

            if (chmslGuidelines) {
                SettingsListItem parkViewActive = new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.CAMERA_CHMSL_GUIDEANCELINE,
                        VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                        .Kind.CAMERA_CHMSL_GUIDEANCELINE), null, getWorkingCondition());

                parkViewActive.setSettingIndex(VsmServiceInterfaceConstants
                        .CameraSettingIndex.PV_BACKUP_CAMERA_FIXED_GUIDELINES);
                cameraListItems.add(parkViewActive);
            }

            if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    == VsmServiceInterfaceConstants.VehicleModel.RU) {
                if (pvcGuidelineStatus && !dynamicGuidelineStatus) {
                    SettingsListItem parkViewActive = new SettingsListItem(VsmServiceInterfaceConstants
                            .Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES,
                            VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                            .Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES), null, getWorkingCondition());

                    parkViewActive.setSettingIndex(VsmServiceInterfaceConstants
                            .CameraSettingIndex.PV_BACKUP_CAMERA_ACTIVE_GUIDELINES);
                    cameraListItems.add(parkViewActive);
                } else {
                    TraceLog.log(Log.INFO, "Pvc_Guideline_proci values", "pvcGuidelineStatus:" + pvcGuidelineStatus
                            + "dynamicGuidelineStatus:" + dynamicGuidelineStatus);
                }
            } else {
                TraceLog.log(Log.INFO, "Pvc_Guideline_Vehilce model is not:", "RU");
            }

        } else {
            if (pvcGuidelineStatus) {
                SettingsListItem parkViewActive = new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES,
                        VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                        .Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES), null, getWorkingCondition());

                parkViewActive.setSettingIndex(VsmServiceInterfaceConstants
                        .CameraSettingIndex.PV_BACKUP_CAMERA_ACTIVE_GUIDELINES);
                cameraListItems.add(parkViewActive);
            }
        }

        boolean pvcrRearDoorStatus = FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_REAR_DOOR);

        if (pvcrRearDoorStatus) {
            SettingsListItem pvcRearDoor = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.PARK_VIEW_CAMERA_REAR_DOOR,
                    VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                    .Kind.PARK_VIEW_CAMERA_REAR_DOOR), null, getWorkingCondition());

            pvcRearDoor.setSettingIndex(VsmServiceInterfaceConstants.CameraSettingIndex
                    .PARK_VIEW_CAMERA_REAR_DOOR);
            cameraListItems.add(pvcRearDoor);
        }

        boolean virtualWallStatus = FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL);
        if (virtualWallStatus) {
            SettingsListItem virtualWall = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.VIRTUAL_WALL,
                    VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                    .Kind.VIRTUAL_WALL), null, getWorkingCondition());

            virtualWall.setSettingIndex(VsmServiceInterfaceConstants.CameraSettingIndex.VIRTUAL_WALL);
            cameraListItems.add(virtualWall);
        }

        boolean ffcGuideLineStatus = FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES);
        if (ffcGuideLineStatus) {
            SettingsListItem ffcGuideLine = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.FORWARD_CAMERA_GUIDELINES,
                    VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                    .Kind.FORWARD_CAMERA_GUIDELINES), null, getWorkingCondition());

            ffcGuideLine.setSettingIndex(VsmServiceInterfaceConstants.CameraSettingIndex.FFC_GUIDELINES);
            cameraListItems.add(ffcGuideLine);
        }

        String[] camerStatus = {"vehicleModel"
                + getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL),
            " svcDealy " + svcDelayStatus,
            " svcGuiideline " + svcGuideLineStatus,
            " pvcDelay " + pvcDelayStatus,
            " pvsGuideline " + pvcGuidelineStatus,
            " virtualWall " + virtualWallStatus,
            " ffcDelay " + ffcGuideLineStatus,
            " pvcrRearDoorStatus " + pvcrRearDoorStatus};

        mLoggerInstance.debug(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CAMERA_OPTIONS_STATUS,
                new Integer[]{svcDelayStatus ? 1 : 0,
                    svcGuideLineStatus ? 1 : 0,
                    pvcDelayStatus ? 1 : 0,
                    pvcGuidelineStatus ? 1 : 0,
                    virtualWallStatus ? 1 : 0,
                    ffcGuideLineStatus ? 1 : 0,
                    pvcrRearDoorStatus ? 1 : 0});

        int[] optionsList = new int[]{VsmServiceInterfaceConstants.TrailerReverseGuidance.DISPLAY_PLUS_SOUND,
            VsmServiceInterfaceConstants.TrailerReverseGuidance.DISPLAY_ONLY,
            VsmServiceInterfaceConstants.TrailerReverseGuidance.OFF};
        if (isFeatureAvailable(SysInterfaceConstant.Kind.TRAILER_REVERSE_GUIDANCE)) {
            SettingsListItem trailerReverseGuidance = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.TRAILER_REVERSE_GUIDANCE,
                    VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_REVERSE_GUIDANCE), optionsList, getWorkingCondition());
            trailerReverseGuidance.setSettingIndex(VsmServiceInterfaceConstants.CameraSettingIndex
                    .TRAILER_REVERSE_GUIDANCE);
            cameraListItems.add(trailerReverseGuidance);
        }

        if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA)) {
            SettingsListItem trailerSurroundCamera = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SURROUND_CAMERA,
                    VsmServiceInterfaceConstants.Kind.CAMERA, getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SURROUND_CAMERA), null, getTrailerconnectionStatus());
            trailerSurroundCamera.setSettingIndex(VsmServiceInterfaceConstants
                    .CameraSettingIndex.TRAILER_SURROUND_CAMERA);
            cameraListItems.add(trailerSurroundCamera);
        }

        TraceLog.exitLog();
        return cameraListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Trailer Reverse Settings list item list.
     */
    private ArrayList<SettingsListItem> getTrailerReverseSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> mTrailerReverseGuidenceSettings = new ArrayList<>();
        mTrailerReverseGuidenceSettings.add(new SettingsListItem(
                VsmServiceInterfaceConstants.TrailerReverseGuidance.DISPLAY_ONLY,
                VsmServiceInterfaceConstants.Kind.TRAILER_REVERSE_GUIDANCE,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        mTrailerReverseGuidenceSettings.add(new SettingsListItem(
                VsmServiceInterfaceConstants.TrailerReverseGuidance.DISPLAY_PLUS_SOUND,
                VsmServiceInterfaceConstants.Kind.TRAILER_REVERSE_GUIDANCE,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        mTrailerReverseGuidenceSettings.add(new SettingsListItem(
                VsmServiceInterfaceConstants.TrailerReverseGuidance.OFF,
                VsmServiceInterfaceConstants.Kind.TRAILER_REVERSE_GUIDANCE,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_REVERSE_GUIDANCE);
        if (value >= VsmServiceInterfaceConstants.DEFAULT_INT_VALUE && value < mTrailerReverseGuidenceSettings.size()) {
            mTrailerReverseGuidenceSettings.get(value).setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return mTrailerReverseGuidenceSettings;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Sirius XM Settings list item list.
     */
    private ArrayList<SettingsListItem> getSiriusXmSettingsItems() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> siriusXmListItems = new ArrayList<>();

        siriusXmListItems.add(new SettingsListItem(SysInterfaceConstant
                .Kind.SIRIUS_XM_ACCOUNT_PROFILE_SETTINGS,
                SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS,
                SystemSettingServiceConstant.DEFAULT_SETTING_VALUE_ONE, null, getWorkingCondition()));

        TraceLog.exitLog();
        return siriusXmListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get My Profile items list.
     */

    public ArrayList<SettingsListItem> getMyProfileItems() {

        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> myProfileListItems = new ArrayList<>();
        int screenSize = SystemSettingManager.getInstance().getScreenSize();
        String deviceLocale = Locale.getDefault().toString();
        int selectedLanguage = getLanguageId(deviceLocale);
        SettingsListItem languageItem = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LANGUAGE,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                selectedLanguage, null, getWorkingCondition());
        languageItem.setSettingIndex(MyProfileListIndex.LANGUAGE);
        myProfileListItems.add(languageItem);

        optionsList = new int[]{
            VsmServiceInterfaceConstants.Display.DISPLAY_DISPLAY_MODE_AUTO,
            VsmServiceInterfaceConstants.Display.DISPLAY_DISPLAY_MODE_MANUAL};
        SettingsListItem displayModeItem = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.DISPLAY_MODE,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants
                        .Kind.DISPLAY_MODE), optionsList, getWorkingCondition());
        displayModeItem.setSettingIndex(MyProfileListIndex.DISPLAY_MODE);
        myProfileListItems.add(displayModeItem);

        if (mUtil.isPNetArchitecture()) {
            optionsList = new int[]{1, 2, 3, 4, 5, 6, 7, 8};
        } else {
            optionsList = new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        }

        SettingsListItem headlightsOn = new SettingsListItem(VsmServiceInterfaceConstants.Kind
                .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON, VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind
                        .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON), optionsList, getWorkingCondition());
        headlightsOn.setSettingIndex(MyProfileListIndex.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON);

        SettingsListItem headlightsOff = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF),
                optionsList, getWorkingCondition());
        headlightsOff.setSettingIndex(MyProfileListIndex.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF);
        if (SystemSettingServiceConstant.FIRST_INDEX == getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_MODE)) {
            // Display mode Manual option selected.
            if (SysInterfaceConstant.DayNightModeStatus.NIGHT
                    == getStatus(SysInterfaceConstant.Kind.DAY_NIGHT_STATUS)) {
                // night mode active
                headlightsOn.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
                headlightsOff.setRestrictionStatus(JudgmentState.RESTRICTED);
            } else {
                // night mode not active
                headlightsOn.setRestrictionStatus(JudgmentState.RESTRICTED);
                headlightsOff.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
            }
        } else {
            //Display Mode Auto option selected.
            headlightsOn.setRestrictionStatus(JudgmentState.RESTRICTED);
            headlightsOff.setRestrictionStatus(JudgmentState.RESTRICTED);
        }

        myProfileListItems.add(headlightsOn);
        myProfileListItems.add(headlightsOff);

        if (ThemeManager.getInstance().getAllThemesForVehicleModel(mVehicleModel, mPropertyValueMap
                .get(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2))
                .size() > SystemSettingServiceConstant.MIN_NO_THEMES_COUNT) {
            SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME),
                    null, getWorkingCondition());
            settingsListItem.setSettingIndex(MyProfileListIndex.DISPLAY_SET_THEME);
            settingsListItem.setRestrictionStatus(getStatus(
                    VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3));
            myProfileListItems.add(settingsListItem);
        }

        //Theme Mode
        optionsList = new int[]{
            SysInterfaceConstant.ThemeMode.AUTO,
            SysInterfaceConstant.ThemeMode.DARK,
            SysInterfaceConstant.ThemeMode.LIGHT};
        SettingsListItem themeModeItem = new SettingsListItem(
                SysInterfaceConstant.Kind.THEME_MODE,
                SysInterfaceConstant.Kind.MY_PROFILE,
                getStatus(SysInterfaceConstant
                        .Kind.THEME_MODE), optionsList, getWorkingCondition());
        themeModeItem.setSettingIndex(MyProfileListIndex.THEME_MODE);
        myProfileListItems.add(themeModeItem);


        if (isFeatureAvailable(SysInterfaceConstant.Kind.DISPLAY_UNITS)) {
            optionsList = getDisplayUnitsOptionsList();
            int defaultDisplayUnitValue = getStatus(SysInterfaceConstant.Kind.DISPLAY_UNITS);
            if (defaultDisplayUnitValue != SysInterfaceConstant.INITIAL_VALUE) {
                defaultDisplayUnitValue = contains(optionsList, defaultDisplayUnitValue);
            }
            SettingsListItem unitsItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE, defaultDisplayUnitValue, optionsList,
                    getWorkingCondition());
            unitsItem.setSettingIndex(MyProfileListIndex.DISPLAY_UNITS);
            myProfileListItems.add(unitsItem);
        }

        SettingsListItem touchScreenBeep = new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.TOUCH_SCREEN_BEEP,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP),
                null, getWorkingCondition());
        touchScreenBeep.setSettingIndex(MyProfileListIndex.TOUCH_SCREEN_BEEP);
        myProfileListItems.add(touchScreenBeep);

        if (VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_THEMED_SOUNDS)) {
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                optionsList = null;
            } else {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_NEVER,
                    VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ONCE_A_DAY,
                    VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ALWAYS};
            }
            SettingsListItem welcomeOnboardSound = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.WELCOME_ONBOARD_SOUND,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND),
                    optionsList, getWorkingCondition());
            welcomeOnboardSound.setSettingIndex(MyProfileListIndex.WELCOME_ONBOARD_SOUND);
            myProfileListItems.add(welcomeOnboardSound);
        }

        SettingsListItem mainCategoryBarLabel = new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.SHOW_MAIN_CATEGORY_BAR_LABELS,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS),
                null, getWorkingCondition());
        mainCategoryBarLabel.setSettingIndex(MyProfileListIndex.SHOW_MAIN_CATEGORY_BAR_LABELS);
        myProfileListItems.add(mainCategoryBarLabel);

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants
                .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER)) {
            if (mUtil.isPNetArchitecture() || mUtil.isDT25()) {
                SettingsListItem fuelSaverDusplay = new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                        VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                        getStatus(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER),
                        null, getWorkingCondition());
                fuelSaverDusplay.setSettingIndex(MyProfileListIndex.FUEL_SAVER_DISPLAY_IN_CLUSTER);
                myProfileListItems.add(fuelSaverDusplay);
            }
        }

        optionsList = new int[]{
            VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_12_HRS,
            VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_24_HRS};
        SettingsListItem timeFormatItem = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind
                        .TIME_FORMAT_12_24), optionsList, getWorkingCondition());
        timeFormatItem.setSettingIndex(MyProfileListIndex.TIME_FORMAT_12_24);
        myProfileListItems.add(timeFormatItem);

        int proxiNavPresence = mPropertyValueMap.get(SysInterfaceConstant.Kind
                .PROXI_NAV_PRESENCE);

        optionsList = new int[]{
            VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_PM,
            VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_AM};
        boolean timeConversionStatus;
        if (getStatus(VsmServiceInterfaceConstants.Kind
                .TIME_FORMAT_12_24) != SystemSettingServiceConstant.DEFAULT_SETTING_VALUE
                || ((getStatus(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS)
                != SystemSettingServiceConstant.DEFAULT_SETTING_VALUE)
                && proxiNavPresence == SysInterfaceConstant.CommonProxy.PRESENT)) {
            timeConversionStatus = false;
        } else {
            timeConversionStatus = true;
        }
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_TIME_CONVERSION_STATUS, timeConversionStatus);
        TraceLog.log(Log.INFO, "DATETIME", "timeConversionStatus " + timeConversionStatus);

        boolean timeFormatEnableStatus;
        if (getWorkingCondition() && timeConversionStatus) {
            timeFormatEnableStatus = true;
        } else {
            timeFormatEnableStatus = false;
        }
        TraceLog.log(Log.INFO, "DATETIME", "timeFormatEnableStatus: " + timeFormatEnableStatus);

        SettingsListItem timeConversionItem = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TIME_CONVERSION,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind
                        .TIME_CONVERSION), optionsList, timeFormatEnableStatus);
        timeConversionItem.setSettingIndex(MyProfileListIndex.TIME_CONVERSION_AM_PM);
        myProfileListItems.add(timeConversionItem);

        if (proxiNavPresence == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
            SettingsListItem navigationItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.NAVIGATION,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.NAVIGATION),
                    null, getWorkingCondition());
            navigationItem.setSettingIndex(MyProfileListIndex.NAVIGATION_SETTINGS);
            myProfileListItems.add(navigationItem);
        }

        if (mUtil.isPNetArchitecture()) {
            if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY)) {
                int switchOffTimeValue = getRadioOffDelay();
                optionsList = new int[]{switchOffTimeValue, 0};
                myProfileListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                        VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                        getStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY),
                        optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.MyProfileListIndex
                        .KEY_OFF_OPTIONS_RADIO_OFF_DELAY));
            }
        } else {

            if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY)) {
                int switchOffTimeValue = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_SWITCH_OFF_TIME);
                int propertyId = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                switch (switchOffTimeValue) {
                    case VsmServiceInterfaceConstants.SwitchOffTimeProxi.TWENTY_MIN:
                        propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_TWENTY_MIN;
                        break;
                    case VsmServiceInterfaceConstants.SwitchOffTimeProxi.SIXTY_MIN:
                        propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_SIXTY_MIN;
                        break;
                    case VsmServiceInterfaceConstants.SwitchOffTimeProxi.ONE_EIGHTY_MIN:
                        propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_ONE_EIGHTY_MIN;
                        break;
                    default:
                        break;
                }
                optionsList = new int[]{propertyId, VsmServiceInterfaceConstants
                        .KeyOfOptions.RADIO_OFF_DELAY_ZERO_MIN};

                SettingsListItem radioOffDelay = new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                        VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                        getStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY),
                        optionsList, getWorkingCondition());
                radioOffDelay.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex
                        .KEY_OFF_OPTIONS_RADIO_OFF_DELAY);
                myProfileListItems.add(radioOffDelay);
            }
        }

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR)) {
            SettingsListItem radioOffDoor = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR),
                    null, getWorkingCondition());
            radioOffDoor.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex
                    .KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR);
            myProfileListItems.add(radioOffDoor);
        }

        SettingsListItem audioItem = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUDIO,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind.AUDIO),
                null, getWorkingCondition());
        audioItem.setSettingIndex(MyProfileListIndex.AUDIO);
        myProfileListItems.add(audioItem);

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS)
                || (mUtil.isPNetArchitecture())) {
            SettingsListItem favoritingPopups = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS),
                    null, getWorkingCondition());
            favoritingPopups.setSettingIndex(MyProfileListIndex.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS);
            myProfileListItems.add(favoritingPopups);
        }

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS)
                || (mUtil.isPNetArchitecture())) {
            SettingsListItem unFavoritingPopups = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS),
                    null, getWorkingCondition());
            unFavoritingPopups.setSettingIndex(MyProfileListIndex.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS);
            myProfileListItems.add(unFavoritingPopups);
        }

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP)) {
            SettingsListItem newText = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP),
                    null, getWorkingCondition());
            newText.setSettingIndex(MyProfileListIndex.NOTIFICATION_NEW_TEXT_MSG_POPUP);

            if (isFeatureAvailable() == SysInterfaceConstant.DEFAULT_BOOLEAN_TRUE) {
                myProfileListItems.add(newText);
            }
        }

        int navRepetitionMenu = mPropertyValueMap.get(SysInterfaceConstant.Kind
                .PROXI_NAV_REPETITION_MENU);
        if ((isFeatureAvailable(VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN))
                && (navRepetitionMenu == SystemSettingServiceConstant.INITIAL_VALUE_ONE)) {
            SettingsListItem navTurnByTurn = new SettingsListItem(VsmServiceInterfaceConstants
                    .Kind.DISPLAY_NAV_TURN_BY_TURN,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION),
                    null, getWorkingCondition());
            navTurnByTurn.setSettingIndex(MyProfileListIndex.DISPLAY_NAV_TURN_BY_TURN);
            myProfileListItems.add(navTurnByTurn);
        }


        if (mUtil.isPNetArchitecture()) {
            int phoneRepetitionMenu = FeatureSetServiceManager.getInstance()
                    .getVsmIntFeature(VsmServiceInterfaceConstants.Kind.PHONE_INFORMATION_IN_CLUSTER_ENABLED);
            if (phoneRepetitionMenu == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                SettingsListItem phoneDisplayCluster = new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                        VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                        getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION),
                        null, getWorkingCondition());
                phoneDisplayCluster.setSettingIndex(MyProfileListIndex.PHONE_POP_UPS_DISPLAY_IN_CLUSTER);
                myProfileListItems.add(phoneDisplayCluster);
            }
        } else {
            int proxyphoneRepetition = mPropertyValueMap.get(SysInterfaceConstant.Kind
                    .PROXI_PHONE_REPETITION);
            int proxyPhoneRepetionMenu = mPropertyValueMap.get(SysInterfaceConstant.Kind
                    .PROXI_PHONE_REPETITION_MENU);
            if (proxyphoneRepetition == SystemSettingServiceConstant.INITIAL_VALUE_ONE
                    && isFeatureAvailable(VsmServiceInterfaceConstants
                    .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)) {
                SettingsListItem phoneDisplayCluster = new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                        VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                        getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION),
                        null, getWorkingCondition());
                phoneDisplayCluster.setSettingIndex(MyProfileListIndex.PHONE_POP_UPS_DISPLAY_IN_CLUSTER);
                myProfileListItems.add(phoneDisplayCluster);
            } else if (proxyPhoneRepetionMenu == SystemSettingServiceConstant.INITIAL_VALUE_ONE
                    && (getVehicleModel().equalsIgnoreCase(VsmServiceInterfaceConstants
                    .VehicleModelString.G_CHEROKEE) || mUtil.isDT25())) {
                SettingsListItem phoneDisplayCluster = new SettingsListItem(VsmServiceInterfaceConstants
                        .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                        VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                        getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION),
                        null, getWorkingCondition());
                phoneDisplayCluster.setSettingIndex(MyProfileListIndex.PHONE_POP_UPS_DISPLAY_IN_CLUSTER);
                myProfileListItems.add(phoneDisplayCluster);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "BT NOT EXPECTED VALUE");
            }
        }

        if (false) {
            SettingsListItem massagePopUp = new SettingsListItem(VsmServiceInterfaceConstants.Kind
                    .MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS),
                    null, getWorkingCondition());
            massagePopUp.setSettingIndex(MyProfileListIndex.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS);
            myProfileListItems.add(massagePopUp);

        }

        SettingsListItem missedCallMessage = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE),
                null, getWorkingCondition());
        missedCallMessage.setSettingIndex(MyProfileListIndex.NOTIFICATION_MISSED_CALLS_MESSAGE);
        myProfileListItems.add(missedCallMessage);

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NAVIGATION_POPUP)) {
            SettingsListItem navigationPopup = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION_NAVIGATION_POPUP,
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION,
                    getStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NAVIGATION_POPUP),
                    null, getWorkingCondition());

            navigationPopup.setSettingIndex(MyProfileListIndex.NOTIFICATION_NAVIGATION_POPUP);
            myProfileListItems.add(navigationPopup);
        }

        if (mSystemSettingsManager.getRadioSetupAvailabilityStatus()
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {

            if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY)
                    == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                SettingsListItem radioTrafficAnnoucement = new SettingsListItem(SysInterfaceConstant
                        .Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ,
                        SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                        .Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ), null, getWorkingCondition());
                radioTrafficAnnoucement.setSettingIndex(MyProfileListIndex.TRAFFIC_ANNOUNCEMENT);
                myProfileListItems.add(radioTrafficAnnoucement);
            }

            if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY)
                    == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                SettingsListItem radioEmergencyAlarm = new SettingsListItem(SysInterfaceConstant
                        .Kind.RADIO_EMERGENCY_ALARM_REQ,
                        SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                        .Kind.RADIO_EMERGENCY_ALARM_REQ), null, getWorkingCondition());
                radioEmergencyAlarm.setSettingIndex(MyProfileListIndex.RADIO_EMERGENCY_ALARM);
                myProfileListItems.add(radioEmergencyAlarm);
            }
            if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY)
                    == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                SettingsListItem dabAnnouncment = new SettingsListItem(SysInterfaceConstant
                        .Kind.RADIO_DAB_ANNOUNCEMENT_REQ,
                        SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                        .Kind.RADIO_DAB_ANNOUNCEMENT_REQ), null, getWorkingCondition());
                dabAnnouncment.setSettingIndex(MyProfileListIndex.DAB_ANNOUNCEMENTS);
                myProfileListItems.add(dabAnnouncment);
            }

            if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY)
                    == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                SettingsListItem dabAnnouncmentCategories = new SettingsListItem(SysInterfaceConstant
                        .Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES,
                        SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                        .Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES), null, getWorkingCondition());
                if (getStatus(SysInterfaceConstant
                        .Kind.RADIO_DAB_ANNOUNCEMENT_REQ) == VsmServiceInterfaceConstants.INITIAL_VALUE) {
                    dabAnnouncmentCategories.setRestrictionStatus(JudgmentState.RESTRICTED);
                } else {
                    dabAnnouncmentCategories.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
                }

                dabAnnouncmentCategories.setSettingIndex(MyProfileListIndex.DAB_ANNOUNCEMENT_CATEGORY);
                myProfileListItems.add(dabAnnouncmentCategories);
            }

            if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY)
                    == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                SettingsListItem alternativeFrequency = new SettingsListItem(SysInterfaceConstant
                        .Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ,
                        SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                        .Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ), null, getWorkingCondition());

                alternativeFrequency.setSettingIndex(MyProfileListIndex.RADIO_ALTERNATIVE_FREQUENCY);
                myProfileListItems.add(alternativeFrequency);
            }

            if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY)
                    == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                SettingsListItem radioRegional = new SettingsListItem(SysInterfaceConstant
                        .Kind.RADIO_REGIONAL_REQ,
                        SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                        .Kind.RADIO_REGIONAL_REQ), null, getWorkingCondition());
                radioRegional.setSettingIndex(MyProfileListIndex.RADIO_REGIONAL);
                myProfileListItems.add(radioRegional);
            }
        }

        int valetModeStatusValue = PersonalAccountManager.getInstance().getValetModeStatus();

        TraceLog.log(Log.INFO, "VALET", "ValetModeStatusValue : " + valetModeStatusValue);

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER)) {
            SettingsListItem resetAppDrawer = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER),
                    null, getWorkingCondition());
            resetAppDrawer.setSettingIndex(MyProfileListIndex.RESET_APP_DRAWER_TO_DEFAULT_ORDER);
            if (valetModeStatusValue == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                resetAppDrawer.setRestrictionStatus(JudgmentState.RESTRICTED);
            } else {
                resetAppDrawer.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
            }
            myProfileListItems.add(resetAppDrawer);
        }

        SettingsListItem restoreSetting = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION),
                    null, getWorkingCondition());
        restoreSetting.setSettingIndex(MyProfileListIndex.RESET_RESTORE_SETTINGS_TO_DEFAULT);
        if (valetModeStatusValue == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            restoreSetting.setRestrictionStatus(JudgmentState.RESTRICTED);
        } else {
            restoreSetting.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
        }
        myProfileListItems.add(restoreSetting);

        SettingsListItem unitList = new SettingsListItem(VsmServiceInterfaceConstants.Kind.UNITS,
                SystemSettingServiceConstant.DEFAULT_SETTING_TYPE, SystemSettingServiceConstant
                .DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        unitList.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
        myProfileListItems.add(unitList);

        TraceLog.exitLog();
        return myProfileListItems;
    }


    /**
     * @return array : options array with values.
     * @brief Method to get Units Options based on Proxy.
     */
    public int[] getDisplayUnitsOptionsList() {
        int[] optionsList;
        int marketValue = getStatus(VsmServiceInterfaceConstants
                .Kind.PROXI_MARKET_AREA);

        int vehicleLineConfiguration = getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);

        if (marketValue == SysInterfaceConstant.MarketAreaProxy.NAFTA) {
            if (vehicleLineConfiguration == VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA) {
                optionsList = new int[]{
                    SysInterfaceConstant.DisplayUntisUnit.CUSTOM,
                    SysInterfaceConstant.DisplayUntisUnit.METRIC_A,
                    SysInterfaceConstant.DisplayUntisUnit.US};
            } else {
                optionsList = new int[]{
                    SysInterfaceConstant.DisplayUntisUnit.CUSTOM,
                    SysInterfaceConstant.DisplayUntisUnit.METRIC,
                    SysInterfaceConstant.DisplayUntisUnit.US};
            }
        } else if (marketValue == SysInterfaceConstant.MarketAreaProxy.LATAM) {
            if (vehicleLineConfiguration == VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA) {
                optionsList = new int[]{
                    SysInterfaceConstant.DisplayUntisUnit.CUSTOM,
                    SysInterfaceConstant.DisplayUntisUnit.METRIC_B};
            } else {
                optionsList = new int[]{
                    SysInterfaceConstant.DisplayUntisUnit.CUSTOM,
                    SysInterfaceConstant.DisplayUntisUnit.STANDARD};
            }
        } else {
            if (vehicleLineConfiguration == VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA) {
                optionsList = new int[]{
                    SysInterfaceConstant.DisplayUntisUnit.CUSTOM,
                    SysInterfaceConstant.DisplayUntisUnit.IMPERIAL,
                    SysInterfaceConstant.DisplayUntisUnit.METRIC_A};
            } else {
                optionsList = new int[]{
                    SysInterfaceConstant.DisplayUntisUnit.CUSTOM,
                    SysInterfaceConstant.DisplayUntisUnit.IMPERIAL,
                    SysInterfaceConstant.DisplayUntisUnit.METRIC};
            }
        }
        return optionsList;
    }


    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Safety and Driving Assistance Settings list item list.
     */
    private ArrayList<SettingsListItem> getSafetyAndDrivingAssistanceSettings() {

        TraceLog.entryLog();

        ArrayList<SettingsListItem> sdSettingsDetailListItems = new ArrayList<>();

        int[] optionsList;

        if (mUtil.isPNetArchitecture()) {


            int parkSenseSoundDisplayValue = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_PNET_PARK_SENSE_SOUND_DISPLAY_SETTING);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PARK_SENSE_DISPLAY_VALUE,
                    parkSenseSoundDisplayValue);
            int pamFront = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_PNET_FRONT_PARK_SENSE_VOLUME);

            int parkSenseValue = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_PNET_PARK_SENSE_SETTING);
            if (parkSenseValue == VsmServiceInterfaceConstants.CommonProxy.PRESENT
                    && (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    == VsmServiceInterfaceConstants.VehicleModel.DT
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    == VsmServiceInterfaceConstants.VehicleModel.RU)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.ParkSense.WARNING_BRAKING_ASSIST,
                    VsmServiceInterfaceConstants.ParkSense.WARNING};

                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE),
                        optionsList, getKeySenseReduntedSettingsWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex.PAM_ALERT_MODE));

            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "NOT EXPECTED CONFIG VALUE :" + parkSenseValue);
            }


            if (parkSenseSoundDisplayValue == VsmServiceInterfaceConstants.CommonProxy.PRESENT
                    && (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    == VsmServiceInterfaceConstants.VehicleModel.RU)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_SOUND_AND_DISPLAY,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_SOUND};

                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE),
                        optionsList, getKeySenseReduntedSettingsWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex.PAM_ALERT_SOUND_DISPLAY_MODE));

            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "NOT EXPECTED CONFIG VALUE :" + parkSenseValue);
            }


            if (pamFront == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME),
                        null, getKeySenseReduntedSettingsWorkingCondition(),
                        VsmServiceInterfaceConstants.SafetyListIndex.PAM_ALERT_FRONT_VOLUME));
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "NOT EXPECTED CONFIG VALUE :" + pamFront);
            }
            int pamRear = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_PNET_REAR_PARK_SENSE_VOLUME);
            if (pamRear == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {

                sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME),
                        null, getKeySenseReduntedSettingsWorkingCondition(),
                        VsmServiceInterfaceConstants.SafetyListIndex.PAM_ALERT_REAR_VOLUME));
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "NOT EXPECTED CONFIG VALUE :" + pamRear);
            }

        } else {
            int parkSenseValue = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_24);
            int configurationPamValue = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_PAM_CONFIGURATION);
            int screenSize = SystemSettingManager.getInstance().getScreenSize();
            int bodyType = getStatus(SystemSettingServiceConstant.PROXI_BODY_TYPE);
            int activeParkMode = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_FULL_AUTOMATIC_PARKING_SYSTEM);
            boolean activeParkModeStatus = false;
            if (parkSenseValue == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                if (bodyType == SystemSettingServiceConstant.BodyType.TYPE_7) {
                    if (getVehicleModel().equalsIgnoreCase(VsmServiceInterfaceConstants
                            .VehicleModelString.G_CHEROKEE) || mUtil.isDT25()) {
                        optionsList = new int[]{
                                VsmServiceInterfaceConstants.ParkSense.WARNING_BRAKING_ASSIST,
                                VsmServiceInterfaceConstants.ParkSense.WARNING};
                    } else {
                        optionsList = new int[]{
                                VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_SOUND_AND_DISPLAY,
                                VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_SOUND};
                    }

                    sdSettingsDetailListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE), optionsList,
                            getWorkingCondition(),
                            VsmServiceInterfaceConstants.SafetyListIndex.PAM_ALERT_MODE));
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Body type not 7");
                }

                if (configurationPamValue == VsmServiceInterfaceConstants.PamConfiguration.FRONT_AND_REAR) {
                    if (screenSize != CommonControlConstants.ScreenSize.TEN_INCH) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_HIGH,
                            VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_MED,
                            VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_LOW};
                    }
                    sdSettingsDetailListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME),
                            optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                            .PAM_ALERT_REAR_VOLUME));

                    if (screenSize != CommonControlConstants.ScreenSize.TEN_INCH) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_HIGH,
                            VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_MED,
                            VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_LOW};
                    }
                    sdSettingsDetailListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME),
                            optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                            .PAM_ALERT_FRONT_VOLUME));
                } else if (configurationPamValue == VsmServiceInterfaceConstants.PamConfiguration.REAR) {
                    if (screenSize != CommonControlConstants.ScreenSize.TEN_INCH) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_HIGH,
                            VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_MED,
                            VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_LOW};
                    }
                    sdSettingsDetailListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME),
                            optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                            .PAM_ALERT_REAR_VOLUME));
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "NOT EXPECTED CONFIG VALUE :" + configurationPamValue);
                }
            }

            if (activeParkMode == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {

                optionsList = new int[]{
                    VsmServiceInterfaceConstants.ActiveParkSenseMode.FULL_AUTO,
                    VsmServiceInterfaceConstants.ActiveParkSenseMode.STEERING_ONLY};

                sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE),
                        optionsList, getWorkingCondition(),
                        VsmServiceInterfaceConstants.SafetyListIndex.ACTIVE_PARK_MODE));

                if (getStatus(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_PARK_MODE) == SystemSettingServiceConstant.DEFAULT_SETTING_VALUE
                        && activeParkMode == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                    activeParkModeStatus = true;
                }
                sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME),
                        null, activeParkModeStatus, VsmServiceInterfaceConstants.SafetyListIndex
                        .ACTIVE_PARK_PROX_CHIME));
            }

        }

        TraceLog.exitLog();

        return sdSettingsDetailListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get KeySense Settings list item list.
     */
    private ArrayList<SettingsListItem> getKeySenseSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> keySenseListItems = new ArrayList<>();
        int screenSize = SystemSettingManager.getInstance().getScreenSize();

        if (mUtil.isPNetArchitecture()) {
            int parkSenseKeySenseValue = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_PNET_PARK_SENSE_KEYSENSE_SETTING);
            int parkSenseKeySenseWarningValue = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_PNET_PARK_SENSE_KEYSENSE_WARNING_SETTING);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PARK_SENSE_KEYSENSE_VALUE,
                    parkSenseKeySenseValue);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PARK_SENSE_KEYSENSE_WARNING_VALUE,
                    parkSenseKeySenseWarningValue);
            int parkKeySenseFrontVolume = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_PNET_KEYSENSE_FRONT_PARK_SENSE_VOLUME);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PARK_SENSE_KEYSENSE_FRONT_PARK_SENSE_VOLUME,
                    parkKeySenseFrontVolume);
            int parkKeySenseRearVolume = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_PNET_KEYSENSE_REAR_PARK_SENSE_VOLUME);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PARK_SENSE_KEYSENSE_REAR_PARK_SENSE_VOLUME,
                    parkKeySenseRearVolume);

            if (parkSenseKeySenseWarningValue == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.ParkSense.WARNING_BRAKING_ASSIST,
                    VsmServiceInterfaceConstants.ParkSense.WARNING};
                keySenseListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind
                        .KEY_SENSE_PAM_ALERT_MODE, VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(
                        VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE),
                        optionsList, getKeySenseSpeedIncreaseWorkingCondition(),
                        VsmServiceInterfaceConstants.KeySenseListIndex.KEY_SENSE_PAM_ALERT_MODE));

            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "NOT EXPECTED parkSenseKeySenseWarningValue :" + parkSenseKeySenseWarningValue);
            }
            if (parkSenseKeySenseValue == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_SOUND_AND_DISPLAY,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_SOUND};
                keySenseListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind
                        .KEY_SENSE_PAM_ALERT_MODE_SOUND, VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(
                        VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND),
                        optionsList, getKeySenseSpeedIncreaseWorkingCondition(),
                        VsmServiceInterfaceConstants.KeySenseListIndex.KEY_SENSE_PAM_ALERT_MODE_SOUND));

            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "NOT EXPECTED parkSenseKeySenseValue VALUE :" + parkSenseKeySenseValue);
            }
            if (parkKeySenseRearVolume == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {

                keySenseListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                        VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                        .Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME), null,
                        getKeySenseSpeedIncreaseWorkingCondition(), VsmServiceInterfaceConstants
                        .KeySenseListIndex.KEY_SENSE_PAM_ALERT_REAR_VOLUME));
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "NOT EXPECTED CONFIG VALUE :" + parkKeySenseRearVolume);
            }
            if (parkKeySenseFrontVolume == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                keySenseListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                        VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                        .Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME), null,
                        getKeySenseSpeedIncreaseWorkingCondition(), VsmServiceInterfaceConstants.KeySenseListIndex
                        .KEY_SENSE_PAM_ALERT_FRONT_VOLUME));

            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "NOT EXPECTED CONFIG VALUE :" + parkKeySenseFrontVolume);
            }

        } else {

            int parkSenseValue = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_24);
            int configurationPamValue = getStatus(
                    VsmServiceInterfaceConstants.Kind.PROXI_PAM_CONFIGURATION);
            if (parkSenseValue == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                if (getVehicleModel().equalsIgnoreCase(VsmServiceInterfaceConstants
                        .VehicleModelString.G_CHEROKEE) || mUtil.isDT25()) {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_WARNING_PLUS_ACTIVE_BRAKING,
                        VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_ONLY_WARNING};
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_SOUND_AND_DISPLAY,
                        VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_SOUND};
                }
                keySenseListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind
                        .PAM_ALERT_MODE, VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(
                        VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE), optionsList, getWorkingCondition(),
                        VsmServiceInterfaceConstants.KeySenseListIndex.KEY_SENSE_PAM_ALERT_MODE));

                if (configurationPamValue == VsmServiceInterfaceConstants.PamConfiguration.FRONT_AND_REAR) {
                    if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_LOW,
                            VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED,
                            VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_HIGH};
                    }
                    keySenseListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                            VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                            .Kind.PAM_ALERT_FRONT_VOLUME),
                            optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.KeySenseListIndex
                            .KEY_SENSE_PAM_ALERT_FRONT_VOLUME));

                    if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_LOW,
                            VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED,
                            VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_HIGH};
                    }
                    keySenseListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                            VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                            .Kind.PAM_ALERT_REAR_VOLUME), optionsList, getWorkingCondition(),
                            VsmServiceInterfaceConstants
                            .KeySenseListIndex.KEY_SENSE_PAM_ALERT_REAR_VOLUME));
                } else if (configurationPamValue == VsmServiceInterfaceConstants.PamConfiguration.REAR) {
                    if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_LOW,
                            VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED,
                            VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_HIGH};
                    }

                    keySenseListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                            VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                            .Kind.PAM_ALERT_REAR_VOLUME), optionsList, getWorkingCondition(),
                            VsmServiceInterfaceConstants
                            .KeySenseListIndex.KEY_SENSE_PAM_ALERT_REAR_VOLUME));
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "KEY SENSE SETTINGS, VALUE : " + configurationPamValue);
                }
            }
        }

        TraceLog.exitLog();
        return keySenseListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Radio Setup Settings list.
     */
    private ArrayList<SettingsListItem> getRadioSetupItems() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> radioSetupListItems = new ArrayList<>();


        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            radioSetupListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ), null, getWorkingCondition()));
        }

        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            radioSetupListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_EMERGENCY_ALARM_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_EMERGENCY_ALARM_REQ), null, getWorkingCondition()));
        }

        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            radioSetupListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_ANNOUNCEMENT_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_ANNOUNCEMENT_REQ), null, getWorkingCondition()));
        }

        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            SettingsListItem settingsListItem = new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES), null, getWorkingCondition());
            if (getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_ANNOUNCEMENT_REQ) == VsmServiceInterfaceConstants.INITIAL_VALUE) {
                settingsListItem.setRestrictionStatus(JudgmentState.RESTRICTED);
            } else {
                settingsListItem.setRestrictionStatus(JudgmentState.NOT_RESTRICTED);
            }
            radioSetupListItems.add(settingsListItem);
        }

        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            radioSetupListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ), null, getWorkingCondition()));
        }

        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            radioSetupListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_REQ), null, getWorkingCondition()));
        }

        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            radioSetupListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_SLIDESHOW_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_SLIDESHOW_REQ), null, getWorkingCondition()));
        }

        TraceLog.exitLog();
        return radioSetupListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get DAB categories Settings list.
     */
    private ArrayList<SettingsListItem> getDabCategoriesItems() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> dabCategoriesListItems = new ArrayList<>();
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_ALARM_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_ALARM_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_ALARM_REQ));
        }
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ));
        }
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_FINANCIAL_REPORT_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_FINANCIAL_REPORT_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_FINANCIAL_REPORT_REQ));
        }
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_NEWS_FLASH_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_NEWS_FLASH_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_NEWS_FLASH_REQ));
        }
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_PROGRAM_INFORMATION_REQ));
        }
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_ROAD_TRAFFIC_REQ));
        }
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_SPECIAL_EVENT_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_SPECIAL_EVENT_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_SPECIAL_EVENT_REQ));
        }
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_SPORT_REPORT_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_SPORT_REPORT_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_SPORT_REPORT_REQ));
        }
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_TRANSPORT_FLASH_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_TRANSPORT_FLASH_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_TRANSPORT_FLASH_REQ));
        }
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ));
        }
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY)
                == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_WEATHER_FLASH_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_WEATHER_FLASH_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_WEATHER_FLASH_REQ));
        }
        if (dabCategoriesListItems.size() > SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
            dabCategoriesListItems.add(new SettingsListItem(SysInterfaceConstant
                    .Kind.RADIO_DAB_SELECT_ALL_REQ,
                    SysInterfaceConstant.Kind.RADIO_SET_UP, getStatus(SysInterfaceConstant
                    .Kind.RADIO_DAB_SELECT_ALL_REQ), null, getWorkingCondition(),
                    SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_SELECT_ALL));
        }
        TraceLog.exitLog();
        return dabCategoriesListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Key Off Options Settings list item list.
     */
    public ArrayList<SettingsListItem> getKeyOffOptionsSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> keyOffOptionsListItems = new ArrayList<>();

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR)) {
            keyOffOptionsListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR,
                    VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                    getStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.KeyOffOptionsListIndex
                    .KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR));
        }

        int[] optionsList;
        if (mUtil.isPNetArchitecture()) {
            if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY)) {
                int switchOffTimeValue = getRadioOffDelay();
                optionsList = new int[]{switchOffTimeValue, 0};
                keyOffOptionsListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                        VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                        getStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY),
                        optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.KeyOffOptionsListIndex
                        .KEY_OFF_OPTIONS_RADIO_OFF_DELAY));
            }
        } else {

            if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY)) {
                int switchOffTimeValue = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_SWITCH_OFF_TIME);
                int propertyId = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                switch (switchOffTimeValue) {
                    case VsmServiceInterfaceConstants.SwitchOffTimeProxi.TWENTY_MIN:
                        propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_TWENTY_MIN;
                        break;
                    case VsmServiceInterfaceConstants.SwitchOffTimeProxi.SIXTY_MIN:
                        propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_SIXTY_MIN;
                        break;
                    case VsmServiceInterfaceConstants.SwitchOffTimeProxi.ONE_EIGHTY_MIN:
                        propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_ONE_EIGHTY_MIN;
                        break;
                    default:
                        break;
                }
                optionsList = new int[]{propertyId, VsmServiceInterfaceConstants
                        .KeyOfOptions.RADIO_OFF_DELAY_ZERO_MIN};

                keyOffOptionsListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                        VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                        getStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY),
                        optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.KeyOffOptionsListIndex
                        .KEY_OFF_OPTIONS_RADIO_OFF_DELAY));
            }
        }
        TraceLog.exitLog();
        return keyOffOptionsListItems;

    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Notification Settings list item list.
     */
    public ArrayList<SettingsListItem> getNotificationSettings() {
        TraceLog.entryLog();

        ArrayList<SettingsListItem> notificationListItems = new ArrayList<>();
        notificationListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.NOTIFICATION_SOUND,
                VsmServiceInterfaceConstants.Kind.NOTIFICATION,
                getStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_SOUND),
                null, getWorkingCondition()));

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind
                .NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS) || (mUtil.isPNetArchitecture())
                || (mUtil.isDT25())) {
            notificationListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS,
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION,
                    getStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS),
                    null, getWorkingCondition()));
        }
        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind
                .NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS) || (mUtil.isPNetArchitecture())
                || (mUtil.isDT25())) {
            notificationListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS,
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION,
                    getStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS),
                    null, getWorkingCondition()));

        }
        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP)) {
            notificationListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP,
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION,
                    getStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP),
                    null, getWorkingCondition()));
        }
        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind
                .NOTIFICATION_MISSED_CALLS_MESSAGE) || (mUtil.isPNetArchitecture())
                || (mUtil.isDT25())) {
            notificationListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE,
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION,
                    getStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE),
                    null, getWorkingCondition()));
        }
        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NAVIGATION_POPUP)) {
            notificationListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION_NAVIGATION_POPUP,
                    VsmServiceInterfaceConstants.Kind.NOTIFICATION,
                    getStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NAVIGATION_POPUP),
                    null, getWorkingCondition()));
        }

        TraceLog.exitLog();
        return notificationListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get System Information Settings item list.
     */
    public ArrayList<SettingsListItem> getSystemInfoSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> systemInfoListItems = new ArrayList<>();

        systemInfoListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS,
                VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION,
                getStatus(VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.SystemInfoListIndex.SYSTEM_ENCRYPTION_AND_CREDENTIALS));

        systemInfoListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SYSTEM_OPENING_LINKS,
                VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION,
                getStatus(VsmServiceInterfaceConstants.Kind.SYSTEM_OPENING_LINKS),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.SystemInfoListIndex.SYSTEM_OPENING_LINKS));

        systemInfoListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO,
                VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION,
                getStatus(VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.SystemInfoListIndex.SYSTEM_VERSION_INFO));

        systemInfoListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SYSTEM_LICENSE_INFO,
                VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION,
                getStatus(VsmServiceInterfaceConstants.Kind.SYSTEM_LICENSE_INFO),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.SystemInfoListIndex.SYSTEM_LICENSE_INFO));

        systemInfoListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SYSTEM_FCC_ID,
                VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION,
                getStatus(VsmServiceInterfaceConstants.Kind.SYSTEM_FCC_ID),
                null, getWorkingCondition(),
                VsmServiceInterfaceConstants.SystemInfoListIndex.SYSTEM_FCC_ID));

        int devOptionStatus = getStatus(SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_DEV_OPTION_STATUS,
                devOptionStatus);

        if (devOptionStatus == 0 && mContext != null) {
            SharedPreferences pref = mContext.getSharedPreferences("system_setting", 0);
            devOptionStatus = pref.getInt("DEV_OPTN_STATUS", 0);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_DEV_OPTION_STATUS_SHARED,
                    devOptionStatus);
        }

        if (devOptionStatus == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
            systemInfoListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DEVELOPER_OPTIONS,
                    VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION,
                    getStatus(VsmServiceInterfaceConstants.Kind.DEVELOPER_OPTIONS),
                    null, getWorkingCondition(),
                    VsmServiceInterfaceConstants.SystemInfoListIndex.DEVELOPER_OPTIONS));
            mPropertyValueMap.put(SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY, devOptionStatus);
        }
        TraceLog.exitLog();
        return systemInfoListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get System Encryption And Credentials Settings item list.
     */
    public ArrayList<SettingsListItem> getEncryptionAndCredentialsSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> encryptionCredentialsListItems = new ArrayList<>();

        encryptionCredentialsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.ENCRYPT_IMPORT_CREDENTIALS,
                VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS,
                getStatus(VsmServiceInterfaceConstants.Kind.ENCRYPT_IMPORT_CREDENTIALS),
                null, getWorkingCondition()));

        encryptionCredentialsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS,
                VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS,
                getStatus(VsmServiceInterfaceConstants.Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS),
                null, getWorkingCondition()));

        encryptionCredentialsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.ENCRYPT_STORAGE_TYPE,
                VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS,
                getStatus(VsmServiceInterfaceConstants.Kind.ENCRYPT_STORAGE_TYPE),
                null, getWorkingCondition()));

        encryptionCredentialsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS,
                VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS,
                getStatus(VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS),
                null, getWorkingCondition()));

        encryptionCredentialsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.ENCRYPT_ENCRYPT_DEVICE,
                VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS,
                getStatus(VsmServiceInterfaceConstants.Kind.ENCRYPT_ENCRYPT_DEVICE),
                null, getWorkingCondition()));

        TraceLog.exitLog();
        return encryptionCredentialsListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get System Version Information Settings item list.
     */
    public ArrayList<SettingsListItem> getVersionInfoSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> versionInfoListItems = new ArrayList<>();

        versionInfoListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.VERSION_DEVICE_MODEL,
                VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO,
                getStatus(VsmServiceInterfaceConstants.Kind.VERSION_DEVICE_MODEL),
                null, getWorkingCondition()));

        versionInfoListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.VERSION_ANDROID_VERSION,
                VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO,
                getStatus(VsmServiceInterfaceConstants.Kind.VERSION_ANDROID_VERSION),
                null, getWorkingCondition()));

        versionInfoListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.VERSION_SECURITY_PATCH_LEVEL,
                VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO,
                getStatus(VsmServiceInterfaceConstants.Kind.VERSION_SECURITY_PATCH_LEVEL),
                null, getWorkingCondition()));

        versionInfoListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.VERSION_KERNEL_VERSION,
                VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO,
                getStatus(VsmServiceInterfaceConstants.Kind.VERSION_KERNEL_VERSION),
                null, getWorkingCondition()));

        versionInfoListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.VERSION_BUILD_NUMBER,
                VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO,
                getStatus(VsmServiceInterfaceConstants.Kind.VERSION_BUILD_NUMBER),
                null, getWorkingCondition()));

        TraceLog.exitLog();
        return versionInfoListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : licenseListItems - Available item list </SettingsListItem>
     * @brief Method to get License Settings item list.
     */
    public ArrayList<SettingsListItem> getLicenseSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> licenseListItems = new ArrayList<>();

        licenseListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LICENSE_INFO_THIRD_PARTY_LICENSES,
                VsmServiceInterfaceConstants.Kind.SYSTEM_LICENSE_INFO,
                getStatus(VsmServiceInterfaceConstants.Kind.LICENSE_INFO_THIRD_PARTY_LICENSES),
                null, getWorkingCondition()));

        licenseListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES,
                VsmServiceInterfaceConstants.Kind.SYSTEM_LICENSE_INFO,
                getStatus(VsmServiceInterfaceConstants.Kind.LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES),
                null, getWorkingCondition()));

        TraceLog.exitLog();
        return licenseListItems;
    }

    /**
     * @return boolean Parksense  working condition
     * @brief Method to get working condition of redundant settings.
     */
    private boolean getKeySenseReduntedSettingsWorkingCondition() {
        TraceLog.entryLog();
        boolean workingCondition = false;

        int teenKeyPresent = getStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE);
        Log.d("SSSFormater", "getKeySenseReduntedSettingsWorkingCondition" + teenKeyPresent);

        if (getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
                == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID
                && teenKeyPresent == VsmServiceInterfaceConstants.DEFAULT_INT_VALUE) {
            workingCondition = true;
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "SSS_Redunted, VALUE :" + workingCondition + " Teen Key:" + teenKeyPresent);
        }
        TraceLog.exitLog();
        return workingCondition;
    }

    /**
     * @return boolean Keysense  working condition
     * @brief Method to get working condition of keysense greyed settings.
     */
    private boolean getKeySenseSpeedIncreaseWorkingCondition() {
        TraceLog.entryLog();
        boolean workingCondition = false;
        if (getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
                == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID
                && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                .DRIVER_DISTRACTION_JUDGEMENT_TYPE_3) == JudgmentState.NOT_RESTRICTED) {
            workingCondition = true;
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "getKeySenseSpeedIncreaseWorkingCondition" + workingCondition
                            + " speed" + getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));
        }
        TraceLog.exitLog();
        return workingCondition;
    }


    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get System Trusted Credentials.
     */
    public ArrayList<SettingsListItem> getTrustedCredentials() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> licenseListItems = new ArrayList<>();

        licenseListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM,
                VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS,
                getStatus(VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM),
                null, getWorkingCondition()));

        licenseListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_USER,
                VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS,
                getStatus(VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_USER),
                null, false));

        TraceLog.exitLog();
        return licenseListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get System Opening Links Settings item list.
     */
    public ArrayList<SettingsListItem> getOpeningLinksSettings() {
        TraceLog.entryLog();

        Settings.Secure.putInt(mContext.getContentResolver(),
                INSTANT_APPS_ENABLED, getStatus(VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTANT_APPS));

        ArrayList<SettingsListItem> openingLinksListItems = new ArrayList<>();

        openingLinksListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTANT_APPS,
                VsmServiceInterfaceConstants.Kind.SYSTEM_OPENING_LINKS,
                getStatus(VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTANT_APPS),
                null, false));

        openingLinksListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTALLED_APPS,
                VsmServiceInterfaceConstants.Kind.SYSTEM_OPENING_LINKS,
                getStatus(VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTALLED_APPS),
                null, getWorkingCondition()));

        TraceLog.exitLog();
        return openingLinksListItems;
    }

    /**
     * @return boolean : feature available
     * @brief Method to check the feature is available.
     */
    private boolean isFeatureAvailable() {
        boolean isFeatureAvailable = false;
        int vehicleLineConfiguration = getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);
        if (vehicleLineConfiguration != VsmServiceInterfaceConstants.INITIAL_VALUE
                && vehicleLineConfiguration != VsmServiceInterfaceConstants.VehicleLineConfiguration.TORO
                && vehicleLineConfiguration != VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA) {
            isFeatureAvailable = true;
        }
        return isFeatureAvailable;
    }


    /**
     * @param featureId : feature id.
     * @return boolean : available status.
     * @brief Method to check feature available or not based on vehicle model.
     */
    public boolean isFeatureAvailable(int featureId) {
        boolean isAvailable = false;
        if (mFeaturesWithVehicleModelsMap.containsKey(featureId)) {
            int vehicleModel = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
            isAvailable = mFeaturesWithVehicleModelsMap.get(featureId).contains(vehicleModel);
        }
        return isAvailable;
    }

    /**
     * @return ArrayList<SettingsListItem> : systemCredentialListItems- Available item list </SettingsListItem>
     * @brief Method to get Trusted Credentials for System.
     */
    public ArrayList<SettingsListItem> getTrustedCredentialsforSystem() {

        TraceLog.entryLog();

        ArrayList<SettingsListItem> systemCredentialListItems = new ArrayList<>();

        if (mSystemCredentialListItems.size() > 0) {
            systemCredentialListItems = mSystemCredentialListItems;
        } else {

            try {
                KeyStore ks = KeyStore.getInstance("AndroidCAStore");
                if (ks != null) {
                    ks.load(null, null);
                    Enumeration<String> aliases = ks.aliases();
                    int counter = SysInterfaceConstant.TRUSTED_CREDENTIAL_START_INDEX;
                    while (aliases.hasMoreElements()) {
                        String alias = (String) aliases.nextElement();
                        java.security.cert.X509Certificate cert = (java.security.cert.X509Certificate) ks
                                .getCertificate(alias);

                        SettingsListItem settingsListItem = new SettingsListItem(counter,
                                VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM,
                                SystemSettingServiceConstant.ToggleSelection.CHECKED,
                                null, getWorkingCondition());
                        String credentials = cert.getIssuerDN().getName();
                        settingsListItem.setSettingName(parseString(credentials, 0));
                        settingsListItem.setSettingSubText(parseString(credentials, 1));
                        systemCredentialListItems.add(settingsListItem);
                        counter++;
                    }
                }
            } catch (IOException e) {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYS_TRUSTED_CREDENTIALS_IOEXCEPTION);
            } catch (KeyStoreException e) {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYS_TRUSTED_CREDENTIALS_KEYSTORE_EXCEPTION);
            } catch (NoSuchAlgorithmException e) {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYS_TRUSTED_CREDENTIALS_KEYSTORE_ALGORITHM_EXCEPTION);
            } catch (java.security.cert.CertificateException e) {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYS_TRUSTED_CREDENTIALS_CERTIFICATE_EXCEPTION);
            }
            mSystemCredentialListItems = systemCredentialListItems;
        }
        TraceLog.exitLog();
        return systemCredentialListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : userCredentialListItems - Available item list </SettingsListItem>
     * @brief Method to get Trusted Credentials for User.
     */
    public ArrayList<SettingsListItem> getTrustedCredentialsforUser() {

        TraceLog.entryLog();

        ArrayList<SettingsListItem> userCredentialListItems = new ArrayList<>();
        TraceLog.exitLog();
        return userCredentialListItems;
    }

    /**
     * @param text : un parsed string.
     * @param type : type.
     * @return string: Name of the constant.
     * @brief Method to get substring based on the type.
     */
    public String parseString(String text, int type) {
        String result = "";
        if (text != null) {
            try {

                if (type == 0 && text.contains("O=") && text.contains(",")) {
                    int startIndex = text.lastIndexOf("O=") + 2;
                    int lastIndex;
                    try {
                        lastIndex = text.indexOf(",", startIndex);
                    } catch (IndexOutOfBoundsException exception) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .SYS_PARSE_STRING_EXCEPTION);
                        lastIndex = text.length() - 1;
                    }
                    if (startIndex >= SystemSettingServiceConstant.DEFAULT_INT_VALUE && lastIndex
                            >= SystemSettingServiceConstant.DEFAULT_INT_VALUE && startIndex < lastIndex) {
                        result = text.substring(startIndex, lastIndex);
                    } else if (startIndex >= SystemSettingServiceConstant.DEFAULT_INT_VALUE) {
                        result = text.substring(startIndex, text.length() - 1);
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "INDEX :" + startIndex);
                    }
                } else if (type == 1 && text.contains("CN=") && text.contains(",")) {
                    int startIndex = text.lastIndexOf("CN=") + 3;
                    int lastIndex;
                    try {
                        lastIndex = text.indexOf(",", startIndex);
                    } catch (IndexOutOfBoundsException e) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .SYS_PARSE_STRING_EXCEPTION);
                        lastIndex = text.length() - 1;
                    }
                    if (startIndex >= SystemSettingServiceConstant.DEFAULT_INT_VALUE && lastIndex
                            >= SystemSettingServiceConstant.DEFAULT_INT_VALUE && startIndex < lastIndex) {
                        result = text.substring(startIndex, lastIndex);
                    } else if (startIndex >= SystemSettingServiceConstant.DEFAULT_INT_VALUE) {
                        result = text.substring(startIndex, text.length() - 1);
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "start index VALUE :" + startIndex);
                    }
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "PARSE STRING, TYPE :" + type);
                }
            } catch (IndexOutOfBoundsException exception) {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYS_PARSE_STRING_EXCEPTION);
            }
            result = result.replace("\\", "");
        }
        return result;
    }

    /**
     * @param kind          : Setting Id.
     * @param propertyValue : Setting value.
     * @return int : change value
     * @brief Method to set Trusted Credentials Value.
     */
    public int setTrustedCredentialsValue(int kind, int propertyValue) {
        int index = kind - SysInterfaceConstant.TRUSTED_CREDENTIAL_START_INDEX;
        if (mSystemCredentialListItems != null && index < mSystemCredentialListItems.size()) {
            mSystemCredentialListItems.get(index).setSettingValue(propertyValue);

        }
        return propertyValue;
    }

    /**
     * @return boolean : Screen/User On/Off status.
     * @brief Method to get radio off delay status.
     */
    public int getRadioOffDelay() {
        TraceLog.entryLog();
        int radioOffDelay = SystemSettingServiceConstant.INITIAL_VALUE;
        if (null != mIsmManager) {
            radioOffDelay = mIsmManager.getRadioOffDelay();
        }
        TraceLog.exitLog();
        return radioOffDelay;
    }
}
