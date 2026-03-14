/**
 * @file        PersonalAccountSecondPartyAppUtility.java
 * @brief       This PersonalAccountSecondPartyAppUtility class for managing cloud related data.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DB_FAILURE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_MODULE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.KEY_EVENT_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_APP_DRAWER;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_MEDIA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_RADIO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_VEHICLE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_FALSE;

import android.text.TextUtils;
import androidx.annotation.StringDef;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountModuleInfo;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountProviderManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * @brief This class is used for managing cloud related data.
 */
public class PersonalAccountSecondPartyAppUtility {


    /**
     *  Constant to indicate radio_settings_list
     */
    public static final String RADIO_SETTINGS_LIST = "radio_settings_list";

    /**
     *  Constant to indicate radio_settings_list
     */
    public static final String RADIO_SETTINGS_DATA = "radio_settings_data";

    /**
     * Constant to indicate settings_values
     */
    public static final String SETTINGS_VALUES = "settings_values";

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @brief Default constructor.
     */
    public PersonalAccountSecondPartyAppUtility() {
    }

    /**
     * @brief this method to create the instance PersonalAccountModuleInfo using media module values
     * @param secondPartyAppKey dataKeyValue
     * @param moduleInfo instance of PersonalAccountModuleInfo
     * @return personalAccountModuleInfo
     */
    private PersonalAccountModuleInfo getMediaModuleCloudDataFromJson(String secondPartyAppKey,
                                                                      PersonalAccountModuleInfo moduleInfo) {
        PersonalAccountModuleInfo personalAccountModuleInfo = null;
        if (!TextUtils.isEmpty(moduleInfo.getSettingValue())) {
            try {
                JSONObject json = (JSONObject) new JSONTokener(moduleInfo.getSettingValue()).nextValue();
                String secondPartyAppValue = String.valueOf(json.get(secondPartyAppKey));
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_GET_MEDIA_MODULE_CLOUD_DATA_FROM_JSON, secondPartyAppValue);
                personalAccountModuleInfo = generatePersonalAccountModuleInfo(moduleInfo
                        .getAccountId(), moduleInfo.getModuleId(), secondPartyAppKey, secondPartyAppValue);
            } catch (JSONException e) {
                e.printStackTrace();
                mLogUtility.error(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_GET_MEDIA_MODULE_CLOUD_DATA_FROM_JSON_ERROR, e.getMessage());
            }
        }
        return personalAccountModuleInfo;
    }

    /**
     * @brief cloud related media data change list creation
     * @param moduleInfo instance of PersonalAccountModuleInfo
     * @return personalAccountModuleInfoList
     */
    public List<PersonalAccountModuleInfo> getMediaModuleSecondPartyAppDataKeyValueList(PersonalAccountModuleInfo
                                                                                                moduleInfo) {
        List<PersonalAccountModuleInfo> personalAccountModuleInfoList = new ArrayList<>();
        for (String key : getSecondPartyAppMediaAllLocalKeys()) {
            String dataValue = moduleInfo.getSettingValue();
            String info = "key:" + key + "dataValue:" + dataValue;

            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTI_GET_MEDIA_MODULE_SEC_APP_KEY_VALUE, info);
            if (dataValue.contains(key)) {
                personalAccountModuleInfoList.add(getMediaModuleCloudDataFromJson(key, moduleInfo));
            }
        }
        return personalAccountModuleInfoList;
    }

    /**
     * @brief get all media module related key set
     * @return list of String
     */
    public List<String> getAllMediaKeySet() {
        return getSecondPartyAppMediaBalanceFadeCloudKeys();
    }

    /**
     * @brief checking key is related to media or radio
     * @param key dataKey
     * @param moduleId id of module
     * @return boolean
     */
    public boolean isKeySet(String key, int moduleId) {
        boolean isExist = false;
        List<String> moduleInfoList = new ArrayList<>();
        if (moduleId == MODULE_MEDIA) {
            moduleInfoList = getAllMediaKeySet();
        } else if (moduleId == MODULE_RADIO) {
            moduleInfoList = getAllRadioKeySet();
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SEC_APP_UTILITY_ISKEY_SET_OTHER_MODULES);
        }
        for (String moduleSettingsKey : moduleInfoList) {
            if (moduleSettingsKey.equalsIgnoreCase(key)) {
                isExist = true;
                break;
            }
        }
        return isExist;
    }

    /**
     * @brief Method used to get media module cloud key
     * @param personalAccountModuleInfo instance of PersonalAccountModuleInfo
     * @return personalAccountModuleInfo
     */
    public PersonalAccountModuleInfo getSecondPartyAppCloudDataKey(PersonalAccountModuleInfo
                                                                           personalAccountModuleInfo) {
        String dataKey;
        switch (personalAccountModuleInfo.getSettingKey()) {
            case SecondPartyAppMedia.SETTINGS_TREBLE:
                dataKey = SecondPartyAppMediaCloudKeys.EQUALIZER_TREBLE;
                personalAccountModuleInfo.setSettingKey(dataKey);
                break;
            case SecondPartyAppMedia.SETTINGS_MIDDLE:
                dataKey = SecondPartyAppMediaCloudKeys.EQUALIZER_MID;
                personalAccountModuleInfo.setSettingKey(dataKey);
                break;
            case SecondPartyAppMedia.SETTINGS_BASS:
                dataKey = SecondPartyAppMediaCloudKeys.EQUALIZER_BASS;
                personalAccountModuleInfo.setSettingKey(dataKey);
                break;
            case SecondPartyAppMedia.SETTINGS_SPEED_ADJ_VOL:
                dataKey = SecondPartyAppMediaCloudKeys.SPEED_ADJUSTED_VOLUME;
                personalAccountModuleInfo.setSettingKey(dataKey);
                break;
            case SecondPartyAppMedia.SETTINGS_SURR_SOUND:
                dataKey = SecondPartyAppMediaCloudKeys.SURROUND_SOUND;
                personalAccountModuleInfo.setSettingKey(dataKey);
                break;

            case SecondPartyAppMedia.SETTINGS_AUTO_PLAY:
                dataKey = SecondPartyAppMediaCloudKeys.AUTO_PLAY;
                personalAccountModuleInfo.setSettingKey(dataKey);
                break;
            default:
                personalAccountModuleInfo = null;
        }
        return personalAccountModuleInfo;
    }

    /**
     * @brief converting jsonString to JsonObject
     * @param jsonString value in json string format
     * @return jsonObject
     */
    public JSONObject convertJsonStringToJsonObject(String jsonString) {
        JSONObject jsonObject = null;
        try {
            jsonObject = new JSONObject(jsonString);
        } catch (JSONException exception) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTILITY_CNVRT_JSN_STRING_TO_OBJ_JSON_EXCEPTION, exception.getMessage());
        }
        return jsonObject;
    }

    /**
     * @brief process media module related all key set
     * @param moduleInfoList list of PersonalAccountModuleInfo
     * @return personalAccountModuleInfo
     */
    public PersonalAccountModuleInfo processMediaModuleCloudDataKeySet(List<PersonalAccountModuleInfo> moduleInfoList) {
        //if multiple key set came in media module create a list add below objects to that list
        return getMediaModuleBalanceFadeKeySetInfo(moduleInfoList);
    }

    /**
     * @brief get Media Module related balance fade key set info
     * @param moduleInfoList list of PersonalAccountModuleInfo
     * @return personalAccountModuleInfo
     */
    private PersonalAccountModuleInfo getMediaModuleBalanceFadeKeySetInfo(List<PersonalAccountModuleInfo>
                                                                                  moduleInfoList) {
        PersonalAccountModuleInfo personalAccountModuleInfo = null;
        boolean isMediaModuleBalanceFadeKeySetExist = false;
        int accountId = INVALID_ACCOUNT_ID;
        int moduleId = INVALID_MODULE;
        JSONObject jsonObject = new JSONObject();
        for (String key : getSecondPartyAppMediaBalanceFadeCloudKeys()) {
            for (PersonalAccountModuleInfo info : moduleInfoList) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_GET_MEDIA_MODULE_BALANCE_FADE_KEY_SET_VALUE,
                        "key:" + key + ";SettingKey():" + info.getSettingKey());
                if (key.equalsIgnoreCase(info.getSettingKey())) {
                    isMediaModuleBalanceFadeKeySetExist = true;
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_SEC_APP_UTI_GET_MEDIA_MODULE_BALANCE_FADE_KEY_SET_EXIST,
                            isMediaModuleBalanceFadeKeySetExist);
                    try {
                        accountId = info.getAccountId();
                        moduleId = info.getModuleId();
                        jsonObject.put(key, info.getSettingValue());
                        break;
                    } catch (JSONException exception) {
                        mLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_GET_MEDIA_MODULE_BLNS_FADEKEY_JSON_EXCPTN, exception.getMessage());

                    }
                }
            }
        }
        if (isMediaModuleBalanceFadeKeySetExist) {
            personalAccountModuleInfo = generatePersonalAccountModuleInfo(accountId,
                    moduleId, SETTINGS_VALUES, jsonObject.toString());
            mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_UTI_GET_MEDIA_MODULE_BALANCE_FADE_KEY_SET_INFO_JSON,
                    jsonObject.toString());
        }
        return personalAccountModuleInfo;
    }


    /**
     * @brief generate object of PersonalAccountModuleInfo
     * @param accountId id of account
     * @param moduleId id of a module
     * @param key data key
     * @param value data value
     * @return personalAccountModuleInfo
     */
    private PersonalAccountModuleInfo generatePersonalAccountModuleInfo(int accountId,
                                                                        int moduleId,
                                                                        String key,
                                                                        String value) {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setAccountId(accountId);
        personalAccountModuleInfo.setModuleId(moduleId);
        personalAccountModuleInfo.setSettingKey(key);
        personalAccountModuleInfo.setSettingValue(value);
        return personalAccountModuleInfo;
    }

    /**
     * @brief Method used to get vehicle module cloud data key
     * @param personalAccountModuleInfo instance of PersonalAccountModuleInfo
     * @return personalAccountModuleInfo
     */
    public PersonalAccountModuleInfo getVehicleCloudDataKey(PersonalAccountModuleInfo personalAccountModuleInfo) {
        String dataKey;
        if (personalAccountModuleInfo != null) {
            switch (personalAccountModuleInfo.getSettingKey()) {
                case SecondPartyAppVehicle.LANGUAGE:
                    dataKey = SecondPartyAppVehicleCloudKeys.LANGUAGE;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.DISPLAY_MODE:
                    dataKey = SecondPartyAppVehicleCloudKeys.DISPLAY_MODE;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON:
                    dataKey = SecondPartyAppVehicleCloudKeys.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF:
                    dataKey = SecondPartyAppVehicleCloudKeys.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.UNIT_SPEED:
                    dataKey = SecondPartyAppVehicleCloudKeys.UNIT_SPEED;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.UNIT_DISTANCE:
                    dataKey = SecondPartyAppVehicleCloudKeys.UNIT_DISTANCE;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.UNIT_FUEL_CONSUMPTION:
                    dataKey = SecondPartyAppVehicleCloudKeys.UNIT_FUEL_CONSUMPTION;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.UNIT_PRESSURE:
                    dataKey = SecondPartyAppVehicleCloudKeys.UNIT_PRESSURE;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.UNIT_TEMPERATURE:
                    dataKey = SecondPartyAppVehicleCloudKeys.UNIT_TEMPERATURE;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.HP_UNITS:
                    dataKey = SecondPartyAppVehicleCloudKeys.UNIT_POWER;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.TORQUE_UNIT:
                    dataKey = SecondPartyAppVehicleCloudKeys.UNIT_TORQUE;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.TOUCH_SCREEN_BEEP:
                    dataKey = SecondPartyAppVehicleCloudKeys.TOUCHSCREEN_BEEP;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                    dataKey = SecondPartyAppVehicleCloudKeys.FUEL_SAVER_DISPLAY_CLUSTER;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.PHONE_POPUP_DISPLAYED_CLUSTER:
                    dataKey = SecondPartyAppVehicleCloudKeys.PHONE_POPUP_DISPLAYED_CLUSTER;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.TIME_FORMAT_12_24:
                    dataKey = SecondPartyAppVehicleCloudKeys.TIME_FORMAT;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.AUTO_ON_DRIVER_COMFORT:
                    dataKey = SecondPartyAppVehicleCloudKeys.AUTO_ON_COMFORT_REMOTE;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.RADIO_OFF_WITH_DOOR:
                    dataKey = SecondPartyAppVehicleCloudKeys.RADIO_OFF_WITH_DOOR;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.AUTO_ON_RADIO:
                    dataKey = SecondPartyAppVehicleCloudKeys.AUTO_ON_RADIO;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS:
                    dataKey = SecondPartyAppVehicleCloudKeys.APP_DRAWER_FAVORITE_POPUP;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS:
                    dataKey = SecondPartyAppVehicleCloudKeys.APP_DRAWER_UNFAVORITE_POPUP;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                case SecondPartyAppVehicle.NOTIFICATION_MISSED_CALLS_MESSAGE:
                    dataKey = SecondPartyAppVehicleCloudKeys.MISSED_CALL_MESSAGE;
                    personalAccountModuleInfo.setSettingKey(dataKey);
                    break;
                default:
                    personalAccountModuleInfo = null;
            }
        }
        return personalAccountModuleInfo;
    }

    /**
     * @brief checking vehicle module cloud data key exist
     * @param moduleInfo instance of PersonalAccountModuleInfo
     * @return isVehicleDataKeyExist
     */
    public boolean isVehicleCloudDataKey(PersonalAccountModuleInfo moduleInfo) {
        boolean isVehicleDataKeyExist = false;
        String dataKey = moduleInfo.getSettingKey();
        dataKey = dataKey.toLowerCase(Locale.ENGLISH);
        for (String key : getSecondPartyAppVehicleLocalKeys()) {
            key = key.toLowerCase(Locale.ENGLISH);
            if (dataKey.equalsIgnoreCase(key)) {
                isVehicleDataKeyExist = true;
                break;
            }
        }
        return isVehicleDataKeyExist;
    }

    /**
     * @brief getRadioModuleSecondPartyAppDataKeyValueList
     * @param moduleInfo instance of PersonalAccountModuleInfo
     * @return personalAccountModuleInfoList
     */
    public List<PersonalAccountModuleInfo> getRadioModuleSecondPartyAppDataKeyValueList(PersonalAccountModuleInfo
                                                                                                moduleInfo) {
        List<PersonalAccountModuleInfo> personalAccountModuleInfoList = new ArrayList<>();
        for (String radioLocalKey : getSecondPartyAppRadioLocalKeys()) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTILITY_GET_RADIO_MODULE_RADIO_LOCAL_KEY, radioLocalKey);
            PersonalAccountModuleInfo personalAccountModuleInfo
                    = getRadioModuleCloudDataFromJson(radioLocalKey, moduleInfo);
            if (personalAccountModuleInfo == null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTILITY_GET_RADIO_SCND_PARTY_APPDATA_PA_MODULE_INFO_NULL);
            } else {
                personalAccountModuleInfoList.add(personalAccountModuleInfo);
            }
        }
        return personalAccountModuleInfoList;
    }

    /**
     * @brief getRadioModuleCloudDataFromJson
     * @param secondPartyAppKey data key
     * @param moduleInfo instance of PersonalAccountModuleInfo
     * @return personalAccountModuleInfo
     */
    private PersonalAccountModuleInfo getRadioModuleCloudDataFromJson(String secondPartyAppKey,
                                                                      PersonalAccountModuleInfo moduleInfo) {
        PersonalAccountModuleInfo personalAccountModuleInfo = null;
        if (!TextUtils.isEmpty(moduleInfo.getSettingValue())) {
            try {
                JSONObject jsonObject = new JSONObject(moduleInfo.getSettingValue());
                JSONArray jsonArray = jsonObject.optJSONArray(RADIO_SETTINGS_LIST);
                if (jsonArray == null) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_UTILITY_GET_RADIO_CLOUD_DATA_FRM_JSN_ARRAY_NULL);
                } else {
                    if (jsonArray.length() > DATA_VALUE_ZERO) {
                        JSONObject jsonObjectDetails = jsonArray.optJSONObject(DATA_VALUE_ZERO);
                        if (jsonObjectDetails == null) {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_SEC_APP_UTILITY_GET_RADIO_CLOUD_DATA_FRM_JSN_OBJ_NULL);
                        } else {
                            String secondPartyAppValue = getValueFromJsonObject(jsonObjectDetails, secondPartyAppKey);
                            if (secondPartyAppValue == null) {
                                mLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_SEC_APP_UTILITY_GET_RADIO_CLOUD_DATA_FRM_JSN_SNDPARTY_APP_VALUE_NULL);
                            } else {
                                personalAccountModuleInfo = generatePersonalAccountModuleInfo(moduleInfo
                                        .getAccountId(), moduleInfo.getModuleId(),
                                        secondPartyAppKey, secondPartyAppValue);
                            }
                        }
                    }
                }
            } catch (JSONException e) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTILITY_GET_RADIO_CLOUD_DATA_FRM_JSN_OBJ_JSN_EXCP, e.getMessage());
            }
        }
        return personalAccountModuleInfo;
    }

    /**
     * @brief getAllRadioKeySet
     * @return list of String
     */
    public List<String> getAllRadioKeySet() {
        return getSecondPartyAppRadioDabCloudKeys();
    }

    /**
     * @brief getRadioCloudDataKey
     * @param personalAccountModuleInfo instance of PersonalAccountModuleInfo
     * @return personalAccountModuleInfo
     */
    public PersonalAccountModuleInfo getRadioCloudDataKey(PersonalAccountModuleInfo personalAccountModuleInfo) {
        String dataKey;
        switch (personalAccountModuleInfo.getSettingKey()) {
            case SecondPartyAppRadio.TRAFFIC_ANNOUNCEMENT:
                dataKey = SecondPartyAppRadioCloudKeys.TRAFFIC_ANNOUNCEMENT;
                personalAccountModuleInfo.setSettingKey(dataKey);
                break;
            case SecondPartyAppRadio.DAB_ANNOUNCEMENT:
                dataKey = SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS;
                personalAccountModuleInfo.setSettingKey(dataKey);
                break;
            case SecondPartyAppRadio.ALTERNATIVE_FREQUENCY:
                dataKey = SecondPartyAppRadioCloudKeys.RADIO_ALTERNATIVE_FREQUENCY;
                personalAccountModuleInfo.setSettingKey(dataKey);
                break;
            case SecondPartyAppRadio.REGIONAL:
                dataKey = SecondPartyAppRadioCloudKeys.RADIO_REGIONAL;
                personalAccountModuleInfo.setSettingKey(dataKey);
                break;
            default:
                personalAccountModuleInfo = null;
        }
        return personalAccountModuleInfo;
    }

    /**
     * @brief isPresetKeys
     * @param key dataKey
     * @return isPreset
     */
    public boolean isPresetKeys(String key) {
        boolean isPreset;
        switch (key) {
            case SecondPartyAppRadioKey.PRESET_DATA:
                isPreset = true;
                break;
            default:
                isPreset = false;
        }
        return isPreset;
    }

    /**
     * @brief getRadioModuleDabKeySetInfo
     * @param moduleInfoList list of PersonalAccountModuleInfo
     * @return personalAccountModuleInfo
     */
    public PersonalAccountModuleInfo getRadioModuleDabKeySetInfo(List<PersonalAccountModuleInfo> moduleInfoList) {
        PersonalAccountModuleInfo personalAccountModuleInfo = null;
        boolean isRadioModuleDabKeySetExist = false;
        int accountId = INVALID_ACCOUNT_ID;
        int moduleId = INVALID_MODULE;
        JSONObject jsonObject = new JSONObject();
        for (String key : getRadioModuleDabAnnouncementCategoriesKeySet()) {
            for (PersonalAccountModuleInfo info : moduleInfoList) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTILITY_GET_RADIO_MODULE_DABKEY_SET_INFO,
                        "KEY" + key, "info.getSettingsKey" + info.getSettingKey());
                if (key.equalsIgnoreCase(info.getSettingKey())) {
                    isRadioModuleDabKeySetExist = true;
                    try {
                        accountId = info.getAccountId();
                        moduleId = info.getModuleId();
                        jsonObject.put(key, info.getSettingValue());
                        break;
                    } catch (JSONException exception) {
                        exception.printStackTrace();
                    }
                }
            }
        }
        if (isRadioModuleDabKeySetExist) {
            personalAccountModuleInfo = generatePersonalAccountModuleInfo(accountId,
                    moduleId, SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS_CATEGORIES, jsonObject.toString());
        }
        return personalAccountModuleInfo;
    }

    /**
     * @brief method to fetch the dab cloud keys
     * @return list of String
     */
    private List<String> getRadioModuleDabAnnouncementCategoriesKeySet() {
        return getSecondPartyAppRadioDabCloudKeys();
    }

    /**
     * @brief generate CloudAccountDataInfo
     * @param personalAccountModuleInfo instance of PersonalAccountModuleInfo
     * @return moduleInfo
     */
    public PersonalAccountModuleInfo generateCloudAccountDataInfo(PersonalAccountModuleInfo personalAccountModuleInfo) {
        PersonalAccountModuleInfo moduleInfo = null;
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(personalAccountModuleInfo.getSettingKey(),
                    new JSONObject(personalAccountModuleInfo.getSettingValue()));
            moduleInfo = generatePersonalAccountModuleInfo(personalAccountModuleInfo.getAccountId(),
                    personalAccountModuleInfo.getModuleId(),
                    SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50, jsonObject.toString());
        } catch (JSONException exception) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_GENERATE_CLOUD_DATA_JSON_EXCEP, exception.getMessage());
        }
        return moduleInfo;
    }

    /**
     * @brief update RadioPresetKeySet
     * @param personalAccountModuleInfo instance of PersonalAccountModuleInfo
     * @param cloudInfo instance of PersonalAccountModuleInfo
     * @return personalAccountModuleInfo
     */
    public PersonalAccountModuleInfo updateRadioPresetKeySet(PersonalAccountModuleInfo personalAccountModuleInfo,
                                                             PersonalAccountModuleInfo cloudInfo) {
        PersonalAccountModuleInfo cloudInfoUpdate = generatePersonalAccountModuleInfo(cloudInfo
                        .getAccountId(), cloudInfo.getModuleId(), cloudInfo.getSettingKey(),
                cloudInfo.getSettingValue());
        String existingValue = cloudInfoUpdate.getSettingValue();
        String moduleInfoDataKey = personalAccountModuleInfo.getSettingKey();
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SEC_APP_UPDT_PRESET_KEYSET_EXISTING_VALUE, existingValue);
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SEC_APP_UPDT_PRESET_KEYSET_MODULE_INFO_DATAKEY, moduleInfoDataKey);
        JSONObject jsonObjectCloud;
        try {
            jsonObjectCloud = new JSONObject(existingValue);
            String cloudSettingsValue = getValueFromJsonObject(jsonObjectCloud, moduleInfoDataKey);
            String moduleInfoDataValue = personalAccountModuleInfo.getSettingValue();
            if (cloudSettingsValue == null) {
                jsonObjectCloud.put(moduleInfoDataKey, new JSONObject(moduleInfoDataValue));
                cloudInfoUpdate.setSettingValue(jsonObjectCloud.toString());
            } else {
                if (cloudSettingsValue.equalsIgnoreCase(moduleInfoDataValue)) {
                    cloudInfoUpdate = null;
                } else {
                    jsonObjectCloud.put(moduleInfoDataKey, new JSONObject(moduleInfoDataValue));
                    cloudInfoUpdate.setSettingValue(jsonObjectCloud.toString());
                }
            }
        } catch (JSONException exception) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UPDT_PRESET_KEYSET_JSON_EXCEP, exception.getMessage());
        }
        return cloudInfoUpdate;
    }

    /////////////////  set all profile data   ///////////////////
    /**
     * @brief processing profile data from cloud
     * @param profileData profileData details
     * @param accountId id of an account
     * @return processCompletedStatus
     */
    public boolean processSetProfileDataFromCloud(String profileData, int accountId) {
        PersonalAccountProviderManager manager = PersonalAccountProviderManager.getInstance();
        return processProfileModuleDataValuesFromCloud(profileData, manager, accountId);
    }

    /**
     * @brief method to send profile data error status to cloud
     */
    private void sendProfileDataErrorStatusToCloud() {
        PersonalAccountManager.getAccountManagerInstance()
                .processNotifyErrorStatusToCloud(PersonalAccountServiceConstants
                        .CloudDataErrorTypes.SET_PROFILE_DATA_ERROR);
    }

    /**
     * @brief process ProfileModule DataValuesFromCloud
     * @param allSettingsData details of allCloudData
     * @param manager instance of PersonalAccountProviderManager
     * @param accountId id of an account
     * @return  processCompletedStatus
     */
    public boolean processProfileModuleDataValuesFromCloud(String allSettingsData,
                                                           PersonalAccountProviderManager manager,
                                                           int accountId) {
        JSONObject jsonObject;
        boolean status = true;
        PersonalAccountManager personalAccountManager = PersonalAccountManager.getAccountManagerInstance();
        try {
            jsonObject = new JSONObject(allSettingsData);
            PersonalAccountData personalAccountData = personalAccountManager.getActiveAccount();
            if (personalAccountData != null) {
                int id = personalAccountData.getId();
                int popUpSize = personalAccountData.getPopUpSize();
                String name = personalAccountData.getName();
                String info = " profileId:" + id + ";popupSize:" + popUpSize;
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_PROCESS_PA_MODULE_DETAILS, info);

                for (String profileKey : getSecondPartyAppProfileCloudKeys()) {
                    String dataValue = getValueFromJsonObject(jsonObject, profileKey);
                    if (dataValue == null) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_PA_MODULE_DATA_VALUES_FROM_CLOUD_NULL, profileKey);
                    } else {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_PA_MODULE_DATA_VALUES_FROM_CLOUD_NOT_NULL, profileKey);
                        if (profileKey.equalsIgnoreCase(SecondPartyAppPersonalAccountCloudKeys.PROFILE_USERNAME)) {
                            updateProfileName(id, dataValue, personalAccountManager, name);
                        } else if (profileKey
                                .equalsIgnoreCase(SecondPartyAppPersonalAccountCloudKeys.WELCOME_POPUP_SIZE)) {
                            updateProfilePopUp(dataValue, String.valueOf(popUpSize), id, personalAccountManager);
                        } else {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_SEC_APP_UTI_PA_MODULE_DATA_VALUES_FROM_CLOUD_OTHR_PROFIE_DATA);
                        }
                    }
                }
            }
        } catch (JSONException exception) {
            sendProfileDataErrorStatusToCloud();
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_PROCESS_PROFILE_MODULE_DATA_FRM_OTHR_JSN_EXCP, exception.getMessage());
            status = false;
        }
        return status && processVehicleModuleDataValuesFromCloud(allSettingsData, manager, accountId);
    }

    /**
     * @brief Method to update profile name
     * @param id id of an account
     * @param dataValue data value
     * @param personalAccountManager instance of PersonalAccountManager
     * @param name profile name
     */
    private boolean updateProfileName(int id, String dataValue,
                                   PersonalAccountManager personalAccountManager, String name) {
        boolean nameChanged = false;
        dataValue = personalAccountManager.getConvertedDefaultAccountName(dataValue);
        if (!dataValue.equalsIgnoreCase(name)) {
            int status = personalAccountManager
                    .updateAccountName(id, dataValue);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTI_UPDATE_PROFILE_NAME, status);
            if (status != DB_FAILURE) {
                nameChanged = true;
            }
        }
        return nameChanged;
    }

    /**
     * @brief Method to update profile popup
     * @param dataValue data value
     * @param popUpSize size of a popUp
     * @param id id of an account
     * @param personalAccountManager instance of PersonalAccountManager
     */
    private boolean updateProfilePopUp(String dataValue, String popUpSize, int id,
                                    PersonalAccountManager personalAccountManager) {
        boolean popupSizeChanged = false;
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SEC_APP_UTI_UPDTE_PROFILE_POPUP, "DATA VALUE : " + dataValue
                + "POPUP SIZE" + popUpSize);
        if (!dataValue.equalsIgnoreCase(popUpSize)) {
            int status = personalAccountManager.setAccountPopupSize(id,
                    Integer.parseInt(dataValue), OPERATION_FALSE);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTI_UPDTE_PROFILE_POPUP_STATUS, status);
            if (status == DATA_VALUE_ZERO) {
                popupSizeChanged = true;
            }
        }
        return popupSizeChanged;
    }

    /**
     * @brief process Vehicle Module DataValues From Cloud
     * @param allSettingsData profile details
     * @param manager instance of PersonalAccountProviderManager
     * @return processCompletedStatus
     */
    public boolean processVehicleModuleDataValuesFromCloud(String allSettingsData,
                                                           PersonalAccountProviderManager manager, int accountId) {
        boolean status = true;
        for (String cloudDataKey : getSecondPartyAppVehicleCloudKeys()) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTI_PROCESS_VF_MODULE_DATA_VALUE_FRM_CLOUD_KEY, cloudDataKey);
            try {
                JSONObject jsonObject = new JSONObject(allSettingsData);
                String dataValue = getValueFromJsonObject(jsonObject, cloudDataKey);
                if (dataValue == null) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_UTI_PROCESS_VF_MODULE_DATA_VALUE_NULL);
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_UTI_PROCESS_VF_MODULE_DATA_VALUE_NOT_NULL);
                    PersonalAccountModuleInfo currentInfoMap = manager
                            .getCloudAccountDataInfoMap().get(cloudDataKey);
                    processVehicleCloudDataToLocal(currentInfoMap, dataValue, manager, cloudDataKey, accountId);
                }
            } catch (JSONException exception) {
                sendProfileDataErrorStatusToCloud();
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_PROCESS_VF_MODULE_JSN_EXCP, exception.getMessage());
                status = false;
                break;
            }
        }
        return status && processCommonModuleDataValuesFromCloud(allSettingsData, manager, accountId);
    }

    /**
     * @brief method to process vehicle module cloud values to local map
     * @param currentInfoMap instance of PersonalAccountModuleInfo
     * @param dataValue vehicle module settings value
     * @param manager instance of PersonalAccountProviderManager
     * @param cloudDataKey vehicle module settings key
     * @param accountId id of an account
     */
    private void processVehicleCloudDataToLocal(PersonalAccountModuleInfo currentInfoMap,
                                                String dataValue,
                                                PersonalAccountProviderManager manager,
                                                String cloudDataKey,
                                                int accountId) {
        if (currentInfoMap != null) {
            if (currentInfoMap.getAccountId() != INVALID_ACCOUNT_ID) {
                if (!dataValue.equalsIgnoreCase(currentInfoMap.getSettingValue())) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_UTI_PROCESS_VF_CLOUD_DATA_TOLOCAL_DATA_VALUE, dataValue);
                    generateModuleInfoAndAddToCloudMap(currentInfoMap
                                    .getAccountId(), currentInfoMap.getModuleId(),
                            cloudDataKey, dataValue, manager);
                    //update infoMap and db here
                    processCloudVehicleValuesAndAddToInfoMap(cloudDataKey, dataValue, manager, accountId);
                }
            } else {
                generateModuleInfoAndAddToCloudMap(accountId, MODULE_VEHICLE, cloudDataKey, dataValue, manager);
                processCloudVehicleValuesAndAddToInfoMap(cloudDataKey, dataValue, manager, accountId);
            }
        } else {
            generateModuleInfoAndAddToCloudMap(accountId, MODULE_VEHICLE, cloudDataKey, dataValue, manager);
            processCloudVehicleValuesAndAddToInfoMap(cloudDataKey, dataValue, manager, accountId);
        }
    }

    /**
     * @brief method to process media module cloud values to local infoMap
     * @param cloudDataKey  media module settings key
     * @param dataValue media module settings value
     * @param manager instance of PersonalAccountProviderManager
     * @param accountId id of an account
     */
    private void processCloudVehicleValuesAndAddToInfoMap(String cloudDataKey,
                                                          String dataValue,
                                                          PersonalAccountProviderManager manager,
                                                          int accountId) {
        //update infoMap and db here
        String localDataKey = getVehicleLocalDataKey(cloudDataKey);
        if (localDataKey != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTI_PROCESS_CLOUD_VF_VALUE_ADDTO_INFOMAP, localDataKey);
            PersonalAccountModuleInfo moduleInfo = manager.getInfoMap().get(localDataKey);
            if (moduleInfo != null) {
                if (moduleInfo.getAccountId() != INVALID_ACCOUNT_ID) {
                    moduleInfo.setSettingValue(dataValue);
                    addToInfoMap(moduleInfo, manager);
                } else {
                    generateModuleInfoAndAddToInfoMap(accountId, MODULE_VEHICLE,
                            localDataKey, dataValue, manager);
                }
            } else {
                generateModuleInfoAndAddToInfoMap(accountId, MODULE_VEHICLE,
                        localDataKey, dataValue, manager);
            }
        }
    }

    /**
     * @brief generate the PersonalAccountModuleInfo add to infoMap
     * @param accountId id of an account
     * @param moduleId id of module
     * @param key dataKey
     * @param value dataValue
     * @param manager instance of PersonalAccountProviderManager
     */
    private void generateModuleInfoAndAddToInfoMap(int accountId,
                                                   int moduleId,
                                                   String key,
                                                   String value,
                                                   PersonalAccountProviderManager manager) {
        PersonalAccountModuleInfo personalAccountModuleInfo = generatePersonalAccountModuleInfo(accountId,
                moduleId, key, value);
        addToInfoMap(personalAccountModuleInfo, manager);
    }

    /**
     * @brief method to generate PersonalAccountModuleInfo and add to cloud info map
     * @param accountId id of an account
     * @param moduleId id of module
     * @param key dataKey
     * @param value dataValue
     * @param manager instance of PersonalAccountProviderManager
     */
    private void generateModuleInfoAndAddToCloudMap(int accountId,
                                                    int moduleId,
                                                    String key,
                                                    String value,
                                                    PersonalAccountProviderManager manager) {
        PersonalAccountModuleInfo personalAccountModuleInfo = generatePersonalAccountModuleInfo(accountId,
                moduleId, key, value);
        manager.setCloudAccountDataInfo(personalAccountModuleInfo,
                PersonalAccountConstants.SaveModuleValues.SET_ALL_PROFILE_DATA_FROM_SECOND_PARTY_APP);
    }

    /**
     * @brief method to fetch vehicle local data key
     * @param vehicleCloudKey vehicle key
     * @return vehicleDataKey
     */
    public String getVehicleLocalDataKey(String vehicleCloudKey) {
        String dataKey;
        switch (vehicleCloudKey) {
            case SecondPartyAppVehicleCloudKeys.LANGUAGE:
                dataKey = SecondPartyAppVehicle.LANGUAGE;
                break;
            case  SecondPartyAppVehicleCloudKeys.DISPLAY_MODE:
                dataKey = SecondPartyAppVehicle.DISPLAY_MODE;
                break;
            case SecondPartyAppVehicleCloudKeys.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON:
                dataKey = SecondPartyAppVehicle.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON;
                break;
            case SecondPartyAppVehicleCloudKeys.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF:
                dataKey = SecondPartyAppVehicle.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF;
                break;
            case SecondPartyAppVehicleCloudKeys.UNIT_SPEED:
                dataKey = SecondPartyAppVehicle.UNIT_SPEED;
                break;
            case SecondPartyAppVehicleCloudKeys.UNIT_DISTANCE:
                dataKey = SecondPartyAppVehicle.UNIT_DISTANCE;
                break;
            case SecondPartyAppVehicleCloudKeys.UNIT_FUEL_CONSUMPTION:
                dataKey = SecondPartyAppVehicle.UNIT_FUEL_CONSUMPTION;
                break;
            case SecondPartyAppVehicleCloudKeys.UNIT_PRESSURE:
                dataKey = SecondPartyAppVehicle.UNIT_PRESSURE;
                break;
            case SecondPartyAppVehicleCloudKeys.UNIT_TEMPERATURE:
                dataKey = SecondPartyAppVehicle.UNIT_TEMPERATURE;
                break;
            case SecondPartyAppVehicleCloudKeys.UNIT_POWER:
                dataKey = SecondPartyAppVehicle.HP_UNITS;
                break;
            case SecondPartyAppVehicleCloudKeys.UNIT_TORQUE:
                dataKey = SecondPartyAppVehicle.TORQUE_UNIT;
                break;
            case SecondPartyAppVehicleCloudKeys.TOUCHSCREEN_BEEP:
                dataKey = SecondPartyAppVehicle.TOUCH_SCREEN_BEEP;
                break;
            case SecondPartyAppVehicleCloudKeys.FUEL_SAVER_DISPLAY_CLUSTER:
                dataKey = SecondPartyAppVehicle.FUEL_SAVER_DISPLAY_IN_CLUSTER;
                break;
            case SecondPartyAppVehicleCloudKeys.PHONE_POPUP_DISPLAYED_CLUSTER:
                dataKey = SecondPartyAppVehicle.PHONE_POPUP_DISPLAYED_CLUSTER;
                break;
            case SecondPartyAppVehicleCloudKeys.TIME_FORMAT:
                dataKey = SecondPartyAppVehicle.TIME_FORMAT_12_24;
                break;
            case SecondPartyAppVehicleCloudKeys.AUTO_ON_COMFORT_REMOTE:
                dataKey = SecondPartyAppVehicle.AUTO_ON_DRIVER_COMFORT;
                break;
            case SecondPartyAppVehicleCloudKeys.RADIO_OFF_WITH_DOOR:
                dataKey = SecondPartyAppVehicle.RADIO_OFF_WITH_DOOR;
                break;
            case SecondPartyAppVehicleCloudKeys.AUTO_ON_RADIO:
                dataKey = SecondPartyAppVehicle.AUTO_ON_RADIO;
                break;
            case SecondPartyAppVehicleCloudKeys.APP_DRAWER_FAVORITE_POPUP:
                dataKey = SecondPartyAppVehicle.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS;
                break;
            case SecondPartyAppVehicleCloudKeys.APP_DRAWER_UNFAVORITE_POPUP:
                dataKey = SecondPartyAppVehicle.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS;
                break;
            case SecondPartyAppVehicleCloudKeys.MISSED_CALL_MESSAGE:
                dataKey = SecondPartyAppVehicle.NOTIFICATION_MISSED_CALLS_MESSAGE;
                break;
            default:
                dataKey = null;
        }
        return dataKey;
    }

    /**
     * @brief method to process media module data values from cloud
     * @param allSettingsData json string of clod data
     * @param manager instance PersonalAccountProviderManager
     * @return boolean value of process complete status
     */
    public boolean processMediaModuleDataValuesFromCloud(String allSettingsData,
                                                         PersonalAccountProviderManager manager,
                                                         int accountId) {
        boolean status = true;
        JSONObject jsonObjectMedia = null;
        PersonalAccountModuleInfo infoMapModuleInfo = manager.getInfoMap().get(SETTINGS_VALUES);
        if (infoMapModuleInfo != null) {
            if (infoMapModuleInfo.getAccountId() != INVALID_ACCOUNT_ID) {
                jsonObjectMedia = convertJsonStringToJsonObject(infoMapModuleInfo.getSettingValue());
                mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_PROCESS_MEDIA_MODULE_DATA_VALUES_FRM_CLOUD_SETNGS_VALUE,
                        infoMapModuleInfo.getSettingValue());
            }
        }
        boolean isValueChanged = false;
        for (String mediaCloudKey : getSecondPartyAppMediaCloudKeys()) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTI_PROCESS_MEDIA_MODULE_DATA_VALUES_FRM_CLOUD_MEDIAKEY, mediaCloudKey);
            try {
                JSONObject jsonObject = new JSONObject(allSettingsData);
                String dataValue = getValueFromJsonObject(jsonObject, mediaCloudKey);
                if (dataValue == null) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_UTI_PROCESS_MEDIA_MODULE_DATA_VALUES_FROM_CLOUD_NULL, jsonObject.toString());
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_UTI_PROCESS_MEDIA_MODULE_DATA_VALUES_FRM_CLD_DATAVALUE, dataValue);
                    PersonalAccountModuleInfo currentInfoMap = manager
                            .getCloudAccountDataInfoMap().get(mediaCloudKey);
                    if (currentInfoMap != null) {
                        if (currentInfoMap.getAccountId() != INVALID_ACCOUNT_ID) {
                            if (!dataValue.equalsIgnoreCase(currentInfoMap.getSettingValue())) {
                                isValueChanged = true;
                                generateModuleInfoAndAddToCloudMap(accountId,
                                        MODULE_MEDIA, mediaCloudKey, dataValue, manager);
                            }
                        } else {
                            isValueChanged = true;
                            generateModuleInfoAndAddToCloudMap(accountId,
                                    MODULE_MEDIA, mediaCloudKey, dataValue, manager);
                            //update infoMap and db here
                            jsonObjectMedia = processMediaCloudValuesToLocal(mediaCloudKey,
                                    jsonObjectMedia, jsonObject, dataValue);
                        }
                    } else {
                        isValueChanged = true;
                        generateModuleInfoAndAddToCloudMap(accountId,
                                MODULE_MEDIA, mediaCloudKey, dataValue, manager);
                    }
                    //update infoMap and db here
                    jsonObjectMedia = processMediaCloudValuesToLocal(mediaCloudKey,
                            jsonObjectMedia, jsonObject, dataValue);
                }
            } catch (JSONException exception) {
                sendProfileDataErrorStatusToCloud();
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_PROCESS_MEDIA_MODULE_DATA_VALUES_FROM_CLOUD_JSN_EXP, exception.getMessage());
                status = false;
                break;
            }
        }
        if (isValueChanged) {
            try {
                JSONObject jsonObjectMediaParent = new JSONObject();
                jsonObjectMediaParent.put(SETTINGS_VALUES, jsonObjectMedia);
                processInfoMapSettingsValueChangeOperation(jsonObjectMedia,
                        manager, infoMapModuleInfo, accountId, MODULE_MEDIA, SETTINGS_VALUES);
            } catch (JSONException e) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_PROCESS_MEDIA_MODULE_DATA_VALUES_FROM_CLOUD_JSN_EXP, e.getMessage());
            }
        }
        return status && processRadioModuleDataValuesFromCloud(allSettingsData, manager, accountId);
    }

    /**
     * @brief method to process media module cloud values to local
     * @param cloudDataKey media module settings key
     * @param jsonObjectMedia instance of JSONObject
     * @param jsonObject instance of JSONObject
     * @param dataValue media module settings value
     * @return jsonObjectMedia
     */
    private JSONObject processMediaCloudValuesToLocal(String cloudDataKey,
                                                      JSONObject jsonObjectMedia,
                                                      JSONObject jsonObject,
                                                      String dataValue) {
        if (cloudDataKey.equalsIgnoreCase(SecondPartyAppMediaCloudKeys.BALANCE_FADE)) {
            jsonObjectMedia = processBalanceFadeCloudValuesToLocal(jsonObject, jsonObjectMedia);
        } else {
            String localDataKey = getMediaLocalDataKey(cloudDataKey);
            if (localDataKey != null) {
                jsonObjectMedia = processMediaModuleCloudValuesExceptBalanceFadeToLocal(localDataKey,
                        jsonObjectMedia, dataValue);
            }
        }
        return jsonObjectMedia;
    }

    /**
     * @brief method to process media module cloud values to local exclude balanceFade keySet
     * @param localDataKey media module settings key
     * @param jsonObjectMedia instance of JSONObject
     * @param dataValue media module settings value
     * @return jsonObjectMedia
     */
    private JSONObject processMediaModuleCloudValuesExceptBalanceFadeToLocal(String localDataKey,
                                                                             JSONObject jsonObjectMedia,
                                                                             String dataValue) {
        jsonObjectMedia = convertDataValueToJsonObject(jsonObjectMedia, localDataKey, dataValue);
        return jsonObjectMedia;
    }

    /**
     * @brief method to process media module cloud balance fade key set to local
     * @param jsonObject instance of JSONObject
     * @param jsonObjectMedia instance of JSONObject
     * @return jsonObjectMedia
     */
    private JSONObject processBalanceFadeCloudValuesToLocal(JSONObject jsonObject,
                                                            JSONObject jsonObjectMedia) {
        String balanceFadeObjectString = (String) jsonObject.opt(SecondPartyAppMediaCloudKeys.BALANCE_FADE);
        if (balanceFadeObjectString != null) {
            try {
                JSONObject balanceFadeObject = new JSONObject(balanceFadeObjectString);

                for (String balanceFadeKeySetCloudKey : getSecondPartyAppMediaBalanceFadeCloudKeys()) {
                    String balanceFadeValue = getValueFromJsonObject(balanceFadeObject, balanceFadeKeySetCloudKey);
                    if (balanceFadeValue == null) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_PROCESS_BALANCE_FADE_CLOUD_VALUES_TO_LOCAL_JSON_FADE_VALUE_NULL);
                    } else {
                        jsonObjectMedia = convertDataValueToJsonObject(jsonObjectMedia,
                                balanceFadeKeySetCloudKey, balanceFadeValue);
                    }
                }
            } catch (JSONException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_PROCESS_BALANCE_FADE_CLOUD_VALUES_TO_LOCAL_JSON_EXCEPTION);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTI_PROCESS_BALANCE_FADE_CLOUD_VALUES_TO_LOCAL_OBJ_STRING_NULL);
        }
        return jsonObjectMedia;
    }

    /**
     * @brief method to fetch media module local data key from cloud data key
     * @param mediaCloudKey media data key
     * @return mediaDataKey
     */
    public String getMediaLocalDataKey(String mediaCloudKey) {
        String dataKey;
        switch (mediaCloudKey) {
            case SecondPartyAppMediaCloudKeys.EQUALIZER_TREBLE:
                dataKey = SecondPartyAppMedia.SETTINGS_TREBLE;
                break;
            case SecondPartyAppMediaCloudKeys.EQUALIZER_MID:
                dataKey = SecondPartyAppMedia.SETTINGS_MIDDLE;
                break;
            case SecondPartyAppMediaCloudKeys.EQUALIZER_BASS:
                dataKey = SecondPartyAppMedia.SETTINGS_BASS;
                break;
            case SecondPartyAppMediaCloudKeys.SPEED_ADJUSTED_VOLUME:
                dataKey = SecondPartyAppMedia.SETTINGS_SPEED_ADJ_VOL;
                break;
            case SecondPartyAppMediaCloudKeys.SURROUND_SOUND:
                dataKey = SecondPartyAppMedia.SETTINGS_SURR_SOUND;
                break;
            case SecondPartyAppMediaCloudKeys.AUTO_PLAY:
                dataKey = SecondPartyAppMedia.SETTINGS_AUTO_PLAY;
                break;
            default:
                dataKey = null;
        }
        return dataKey;
    }

    /**
     * @brief method to convert data value to json object
     * @param jsonObject instance of JSONObject
     * @param key dataKey
     * @param value dataValue
     * @return jsonObject
     */
    private JSONObject convertDataValueToJsonObject(JSONObject jsonObject, String key, String value) {
        if (jsonObject == null) {
            jsonObject = new JSONObject();
        }
        try {
            jsonObject.put(key, value);
        } catch (JSONException exception) {
            exception.printStackTrace();
        }
        return jsonObject;
    }

    /**
     * @brief method to process radio module data values from cloud
     * @param profileData jsonString of cloudData
     * @param manager instance PersonalAccountProviderManager
     * @return boolean completedStatus
     */
    public boolean processRadioModuleDataValuesFromCloud(String profileData,
                                                         PersonalAccountProviderManager manager,
                                                         int accountId) {
        JSONObject jsonObjectRadio = null;
        PersonalAccountModuleInfo infoMapModuleInfo = manager.getInfoMap().get(RADIO_SETTINGS_DATA);
        if (infoMapModuleInfo == null) {
            infoMapModuleInfo = createDefaultRadioSettingsDataJson();
            jsonObjectRadio = convertJsonStringToJsonObject(infoMapModuleInfo.getSettingValue());
        } else {
            if (infoMapModuleInfo.getAccountId() != INVALID_ACCOUNT_ID) {
                jsonObjectRadio = convertJsonStringToJsonObject(infoMapModuleInfo.getSettingValue());
            }
        }

        boolean isValueChanged = false;
        boolean processCompleted = true;

        if (jsonObjectRadio != null) {
            for (String radioCloudKey : getSecondPartyAppRadioCloudKeys()) {
                try {
                    JSONObject jsonObject = new JSONObject(profileData);
                    String dataValue = getValueFromJsonObject(jsonObject, radioCloudKey);
                    if (dataValue == null) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_SEC_APP_UTI_PROCESS_RADIO_MODULE_DATA_VALUES_FROM_CLOUD_DATA_VALUE_NULL,
                                jsonObject.toString());
                    } else {
                        PersonalAccountModuleInfo currentInfoMap = manager
                                .getCloudAccountDataInfoMap().get(radioCloudKey);
                        if (currentInfoMap != null) {
                            if (currentInfoMap.getAccountId() != INVALID_ACCOUNT_ID) {
                                if (!dataValue.equalsIgnoreCase(currentInfoMap.getSettingValue())) {
                                    isValueChanged = true;
                                    //update infoMap and db here
                                    jsonObjectRadio = processRadioCloudKeys(currentInfoMap.getAccountId(),
                                            currentInfoMap.getModuleId(), radioCloudKey,
                                            dataValue, manager, jsonObjectRadio, jsonObject);
                                } else {
                                    mLogUtility.info(PersonalAccountLogUtilityConstants
                                            .PA_SEC_UTI_PROCESS_RADIO_MODULE_DATVALUE_FRM_CLD_DATVALUE_EQUAL);
                                }
                            } else {
                                jsonObjectRadio = processRadioCloudKeys(accountId, MODULE_RADIO, radioCloudKey,
                                        dataValue, manager, jsonObjectRadio, jsonObject);
                            }
                        } else {
                            jsonObjectRadio = processRadioCloudKeys(accountId, MODULE_RADIO, radioCloudKey,
                                    dataValue, manager, jsonObjectRadio, jsonObject);
                        }
                    }
                } catch (JSONException exception) {
                    sendProfileDataErrorStatusToCloud();
                    mLogUtility.warn(PersonalAccountLogUtilityConstants
                                    .PA_SEC_APP_UTI_PROCESS_RADIO_MODULE_DATA_VALUES_FROM_CLOUD_JSN_EXP,
                            exception.getMessage());
                    processCompleted = false;
                    break;
                }
            }
        }
        if (processCompleted && isValueChanged) {
            processInfoMapSettingsValueChangeOperation(jsonObjectRadio,
                    manager, infoMapModuleInfo, accountId, MODULE_RADIO, RADIO_SETTINGS_LIST);
        }
        return processCompleted;
    }

    /**
     * @brief method to create default radioSettingsData jsonObject
     * @return personalAccountModuleInfo  return the generated personalAccountModuleInfo
     */
    private PersonalAccountModuleInfo createDefaultRadioSettingsDataJson() {
        JSONObject radioSettingsListObject = new JSONObject();
        for (String key : getSecondPartyAppRadioLocalKeys()) {
            try {
                radioSettingsListObject.put(key, DATA_VALUE_ZERO);
            } catch (JSONException exception) {
                exception.printStackTrace();
            }
        }
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(radioSettingsListObject);
        JSONObject radioSettingsDataObject = new JSONObject();
        try {
            radioSettingsDataObject.put(RADIO_SETTINGS_LIST, jsonArray);
        } catch (JSONException exception) {
            exception.printStackTrace();
        }
        int accountId = PersonalAccountManager.getAccountManagerInstance().getActiveAccountId();
        PersonalAccountModuleInfo personalAccountModuleInfo = generatePersonalAccountModuleInfo(accountId,
                MODULE_RADIO, RADIO_SETTINGS_DATA, radioSettingsDataObject.toString());
        return personalAccountModuleInfo;
    }

    /**
     * @brief method to fetch value from JsonObject
     * @param json instance of JSONObject
     * @param key data key
     * @return value of  String
     */
    public String getValueFromJsonObject(JSONObject json, String key) {
        String value;
        if (json.isNull(key)) {
            value = null;
        } else {
            value = json.optString(key, null);
        }
        return value;
    }

    /**
     * @brief method to process radio cloud keys
     * @param accountId id of an account
     * @param moduleId id of a module
     * @param cloudDataKey data key
     * @param dataValue data value
     * @param manager instance of PersonalAccountProviderManager
     * @param jsonObjectRadio instance of JSONObject
     * @param jsonObject instance of JSONObject
     * @return jsonObjectRadio
     */
    private JSONObject processRadioCloudKeys(int accountId, int moduleId, String cloudDataKey,
                                             String dataValue,
                                             PersonalAccountProviderManager manager,
                                             JSONObject jsonObjectRadio,
                                             JSONObject jsonObject) {
        generateModuleInfoAndAddToCloudMap(accountId,
                moduleId, cloudDataKey, dataValue, manager);
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SEC_APP_UTI_PROCESS_RADIO_CLOUD_KEYS_CLOUD_DATA_KEY, cloudDataKey);
        //update infoMap and db here
        if (cloudDataKey.equalsIgnoreCase(SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS_CATEGORIES)) {
            jsonObjectRadio = processRadioDabAnnouncementCategoryCloudKey(jsonObject, jsonObjectRadio);
        } else if (cloudDataKey.equalsIgnoreCase(SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50)) {
            processRadioPresetCloudKey(jsonObject, manager, accountId);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTI_PROCESS_RADIO_CLOUD_KEYS_ELSE_ENTRY);
            jsonObjectRadio = processRadioModuleOtherCloudKeysToLocal(cloudDataKey, jsonObjectRadio, dataValue);
        }
        return jsonObjectRadio;
    }


    /**
     * @brief processing infoMap and add settings values to infoMap
     * @param jsonObject instance of JSONObject
     * @param manager instance of PersonalAccountProviderManager
     * @param infoMapModuleInfo instance of PersonalAccountModuleInfo
     * @param accountId id of an accountId
     * @param moduleId id of a module
     * @param key data key
     */
    private void processInfoMapSettingsValueChangeOperation(JSONObject jsonObject,
                                                            PersonalAccountProviderManager manager,
                                                            PersonalAccountModuleInfo infoMapModuleInfo,
                                                            int accountId, int moduleId, String key) {
        if (jsonObject != null) {
            if (infoMapModuleInfo != null) {
                if (infoMapModuleInfo.getAccountId() != INVALID_ACCOUNT_ID) {
                    infoMapModuleInfo.setSettingValue(jsonObject.toString());
                    addToInfoMap(infoMapModuleInfo, manager);
                } else {
                    generateModuleInfoAndAddToInfoMap(accountId,
                            moduleId, key,
                            jsonObject.toString(), manager);
                }
            } else {
                generateModuleInfoAndAddToInfoMap(accountId,
                        moduleId, key,
                        jsonObject.toString(), manager);
            }
        }
    }


    /**
     * @brief processing DabAnnouncementCategory cloud key related radio data
     * @param jsonObject instance of JSONObject which includes all profile data from cloud
     * @param jsonObjectRadio instance of JSONObject which includes all radio data from cloud
     * @return jsonObjectRadio
     */
    private JSONObject processRadioDabAnnouncementCategoryCloudKey(JSONObject jsonObject, JSONObject jsonObjectRadio) {
        String dabObjectString = (String) jsonObject.opt(SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS_CATEGORIES);
        if (dabObjectString != null) {
            try {
                JSONObject dabObject = new JSONObject(dabObjectString);
                for (String radioDabLocalKey : getSecondPartyAppRadioDabCloudKeys()) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_UTI_PROCESS_RADIO_DAB_CAT_CLOUD_KEY_LOCAL_KEY, radioDabLocalKey);
                    String dabValue = getValueFromJsonObject(dabObject, radioDabLocalKey);
                    if (dabValue == null) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_PROCESS_RADIO_DAB_ANNOUNCEMNT_CATEGORY_CLOUD_KEY_DATA_VALUE_NULL);
                    } else {
                        JSONArray jsonArray = jsonObjectRadio.optJSONArray(RADIO_SETTINGS_LIST);
                        if (jsonArray != null) {
                            if (jsonArray.length() > DATA_VALUE_ZERO) {
                                JSONObject jsonRadioSettingsObjectDetails = jsonArray.optJSONObject(DATA_VALUE_ZERO);
                                if (jsonRadioSettingsObjectDetails == null) {
                                    mLogUtility.info(PersonalAccountLogUtilityConstants
                                            .PA_SEC_APP_UTI_RADDAB_ANNCT_CATE_CLOUD_KEY_SETNGS_OBJ_DETAIL_NULL);
                                } else {
                                    convertDataValueToJsonObject(jsonRadioSettingsObjectDetails,
                                            radioDabLocalKey, dabValue);
                                }
                            }
                        }
                    }
                }
            } catch (JSONException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_PROCESS_RADIO_DAB_ANNOUNCEMNT_CATEGORY_CLOUD_KEY_JSON_EXCEPTION);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTI_PROCESS_RADIO_DAB_ANNOUNCEMNT_CATEGORY_CLOUD_KEY_DAB_OBJ_STRING_NULL);
        }
        return jsonObjectRadio;
    }

    /**
     * @brief processing PRESET_01_TO_PRESET_50 cloud key related radio data
     * @param jsonObject instance of jsonObject
     * @param manager instance of PersonalAccountProviderManager
     * @param accountId id of an account
     */
    private void processRadioPresetCloudKey(JSONObject jsonObject,
                                            PersonalAccountProviderManager manager,
                                            int accountId) {
        String allProfileValue = jsonObject.toString();
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SEC_APP_UTI_PROCESS_RADIO_PRESET_CLOUD_KEY_ALL_VALUES, allProfileValue);
        String presetObjectString = (String) jsonObject.opt(SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50);
        if (presetObjectString != null) {
            try {
                JSONObject presetObject = new JSONObject(presetObjectString);
                for (String radioPresetCloudKey : getSecondPartyAppRadioPresetCloudKeys()) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_SEC_APP_UTI_PROCESS_RADIO_PRESET_CLOUD_KEY_RADIO_PRESET_CLOUD_KEY,
                            radioPresetCloudKey);
                    String presetValue = getValueFromJsonObject(presetObject, radioPresetCloudKey);
                    if (presetValue == null) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_PROCESS_RADIO_PRESET_CLOUD_KEY_PRESET_VALUE_NULL);
                    } else {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_PROCESS_RADIO_PRESET_CLOUD_KEY_PRESET_VALUE, presetValue);
                        PersonalAccountModuleInfo info
                                = generatePersonalAccountModuleInfo(accountId, MODULE_RADIO,
                                radioPresetCloudKey, presetValue);
                        addToInfoMap(info, manager);
                    }
                }

            } catch (JSONException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_PROCESS_RADIO_PRESET_CLOUD_KEY_EXCE, exception.getMessage());
                exception.printStackTrace();
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTI_PROCESS_RADIO_PRESET_CLOUD_KEY_PRESET_STRING_NULL);
        }
    }

    /**
     * @brief method to process radio module other(except preset and dab_category) cloud keys to local
     * @param cloudDataKey radio module settings key
     * @param jsonObjectRadio instance of JSONObject
     * @param dataValue radio module settings value
     * @return jsonObjectRadio
     */
    private JSONObject processRadioModuleOtherCloudKeysToLocal(String cloudDataKey,
                                                               JSONObject jsonObjectRadio,
                                                               String dataValue) {
        String localDataKey = getRadioLocalDataKey(cloudDataKey);
        if (localDataKey != null) {
            JSONArray jsonArray = jsonObjectRadio.optJSONArray(RADIO_SETTINGS_LIST);
            if (jsonArray == null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_PROCESS_RADIO_DAB_ANNOUNCEMNT_OTHER_CLOUD_KEY_TO_LOCAL_JSON_ARRAY_NULL);
            } else {
                if (jsonArray.length() > DATA_VALUE_ZERO) {
                    JSONObject jsonRadioSettingsObjectDetails = jsonArray.optJSONObject(DATA_VALUE_ZERO);
                    if (jsonRadioSettingsObjectDetails == null) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_RADIO_DAB_OTHER_CLOUDKEY_TO_LOCL_JSONOBJ_DETLS_NULL);
                    } else {
                        convertDataValueToJsonObject(jsonRadioSettingsObjectDetails, localDataKey, dataValue);
                    }
                }
            }
        }

        return jsonObjectRadio;
    }

    /**
     * @brief method to add values to infoMap
     * @param personalAccountModuleInfo instance of personalAccountModuleInfo
     * @param manager instance of PersonalAccountProviderManager
     */
    private void addToInfoMap(PersonalAccountModuleInfo personalAccountModuleInfo,
                              PersonalAccountProviderManager manager) {
        manager.setModuleInfo(personalAccountModuleInfo,
                PersonalAccountConstants.SaveModuleValues.SET_ALL_PROFILE_DATA_FROM_SECOND_PARTY_APP, false);
    }

    /**
     * @brief method to get radio local data key
     * @param radioCloudKey dataKey of radio module
     * @return dataKey
     */
    public String getRadioLocalDataKey(String radioCloudKey) {
        String dataKey;
        switch (radioCloudKey) {
            case SecondPartyAppRadioCloudKeys.TRAFFIC_ANNOUNCEMENT:
                dataKey = SecondPartyAppRadio.TRAFFIC_ANNOUNCEMENT;
                break;
            case SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS:
                dataKey = SecondPartyAppRadio.DAB_ANNOUNCEMENT;
                break;
            case SecondPartyAppRadioCloudKeys.RADIO_ALTERNATIVE_FREQUENCY:
                dataKey = SecondPartyAppRadio.ALTERNATIVE_FREQUENCY;
                break;
            case  SecondPartyAppRadioCloudKeys.RADIO_REGIONAL:
                dataKey = SecondPartyAppRadio.REGIONAL;
                break;
            default:
                dataKey = null;
        }
        return dataKey;
    }

    /**
     * @brief checking Common module cloud data key exist
     * @param moduleInfo instance of PersonalAccountModuleInfo
     * @return isCommonDataKeyExist
     */
    public boolean isCommonCloudDataKey(PersonalAccountModuleInfo moduleInfo) {
        boolean isCommonDataKeyExist = false;
        String dataKey = moduleInfo.getSettingKey();
        for (String key : getSecondPartyAppCommonLocalKeys()) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_UTI_IS_COMMON_CLOUD_DATA_KEY,
                    "key:" + key + "dataKey:" + dataKey);
            if (dataKey.equalsIgnoreCase(key)) {
                isCommonDataKeyExist = true;
                break;
            }
        }
        return isCommonDataKeyExist;
    }

    /**
     * @brief Method used to get common module cloud data key
     * @param personalAccountModuleInfo instance of PersonalAccountModuleInfo
     * @return personalAccountModuleInfo
     */
    public PersonalAccountModuleInfo getCommonCloudDataKey(PersonalAccountModuleInfo personalAccountModuleInfo) {
        String dataKey;
        if (SecondPartyAppCommonLocalKeys.FAVOURITE_APPLICATIONS.equals(personalAccountModuleInfo.getSettingKey())) {
            dataKey = SecondPartyAppCommonCloudKeys.FAVOURITE_APPLICATIONS;
            personalAccountModuleInfo.setSettingKey(dataKey);
        } else {
            personalAccountModuleInfo = null;
        }
        return personalAccountModuleInfo;
    }

    /**
     * @brief method to fetch common local data key
     * @param commonCloudKey common key
     * @return dataKey
     */
    public String getCommonLocalDataKey(String commonCloudKey) {
        String dataKey;
        if (SecondPartyAppCommonCloudKeys.FAVOURITE_APPLICATIONS.equals(commonCloudKey)) {
            dataKey = SecondPartyAppCommonLocalKeys.FAVOURITE_APPLICATIONS;
        } else {
            dataKey = null;
        }
        return dataKey;
    }

    /**
     * @brief process common Module DataValues From Cloud
     * @param allSettingsData profile details
     * @param manager instance of PersonalAccountProviderManager
     * @return processCompletedStatus
     */
    public boolean processCommonModuleDataValuesFromCloud(String allSettingsData,
                                                          PersonalAccountProviderManager manager,
                                                          int accountId) {
        boolean status = true;
        for (String commonCloudKey : getSecondPartyAppCommonCloudKeys()) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_UTI_PROCESS_COMMON_MODULE_CLOUD_KEY, commonCloudKey);
            try {
                JSONObject jsonObject = new JSONObject(allSettingsData);
                String dataValue = getValueFromJsonObject(jsonObject, commonCloudKey);
                if (dataValue == null) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_UTI_PROCESS_COMMON_MODULE_DATA_VALUE_NULL);
                } else {
                    PersonalAccountModuleInfo currentInfoMap = manager
                            .getCloudAccountDataInfoMap().get(commonCloudKey);
                    processCommonCloudDataToLocal(currentInfoMap, dataValue, manager, commonCloudKey, accountId);
                }
            } catch (JSONException exception) {
                sendProfileDataErrorStatusToCloud();
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_PROCESS_COMMON_MODULE_EXCEPTION, exception.getMessage());
                status = false;
                break;
            }
        }

        return status && processMediaModuleDataValuesFromCloud(allSettingsData, manager, accountId);
    }

    /**
     * @brief method to process common module cloud values to local map
     * @param currentInfoMap instance of PersonalAccountModuleInfo
     * @param dataValue common module settings value
     * @param manager instance of PersonalAccountProviderManager
     * @param cloudDataKey common module settings key
     * @param accountId id of an account
     */
    private void processCommonCloudDataToLocal(PersonalAccountModuleInfo currentInfoMap,
                                               String dataValue,
                                               PersonalAccountProviderManager manager,
                                               String cloudDataKey,
                                               int accountId) {
        if (currentInfoMap != null) {
            if (currentInfoMap.getAccountId() != INVALID_ACCOUNT_ID) {
                if (!dataValue.equalsIgnoreCase(currentInfoMap.getSettingValue())) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_SEC_APP_UTI_PROCESS_COMMON_CLOUD_DATA_TO_LOCAL_DATA_VALUE,
                            dataValue);
                    generateModuleInfoAndAddToCloudMap(currentInfoMap
                                    .getAccountId(), currentInfoMap.getModuleId(),
                            cloudDataKey, dataValue, manager);
                    //update infoMap and db here
                    processCloudCommonValuesAndAddToInfoMap(cloudDataKey, dataValue, manager, accountId);
                }
            } else {
                generateModuleInfoAndAddToCloudMap(accountId, MODULE_VEHICLE, cloudDataKey, dataValue, manager);
                processCloudCommonValuesAndAddToInfoMap(cloudDataKey, dataValue, manager, accountId);
            }
        } else {
            generateModuleInfoAndAddToCloudMap(accountId, MODULE_VEHICLE, cloudDataKey, dataValue, manager);
            processCloudCommonValuesAndAddToInfoMap(cloudDataKey, dataValue, manager, accountId);
        }
    }


    /**
     * @brief method to process common module cloud values to local infoMap
     * @param cloudDataKey  common module settings key
     * @param dataValue common module settings value
     * @param manager instance of PersonalAccountProviderManager
     * @param accountId id of an account
     */
    private void processCloudCommonValuesAndAddToInfoMap(String cloudDataKey,
                                                         String dataValue,
                                                         PersonalAccountProviderManager manager,
                                                         int accountId) {
        //update infoMap and db here
        String localDataKey = getCommonLocalDataKey(cloudDataKey);
        if (localDataKey != null) {
            PersonalAccountModuleInfo moduleInfo = manager.getInfoMap().get(localDataKey);
            if (moduleInfo != null) {
                if (moduleInfo.getAccountId() != INVALID_ACCOUNT_ID) {
                    moduleInfo.setSettingValue(dataValue);
                    addToInfoMap(moduleInfo, manager);
                } else {
                    generateModuleInfoAndAddToInfoMap(accountId, MODULE_APP_DRAWER,
                            localDataKey, dataValue, manager);
                }
            } else {
                generateModuleInfoAndAddToInfoMap(accountId, MODULE_APP_DRAWER,
                        localDataKey, dataValue, manager);
            }
        }
    }

    /**
     * @brief Method to create JsonObject for secondPartyApp set events
     * @param eventJsonKey key used for setEvent
     * @param eventJsonValue value used for setEvent
     * @return jsonObject created by setEvents will return
     */
    public JSONObject createEventDataJsonObject(String eventJsonKey, String eventJsonValue) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(eventJsonKey, eventJsonValue);
        } catch (JSONException exception) {
            exception.printStackTrace();
        }
        return jsonObject;
    }

    /**
     * @brief Method to remove the events from database
     * @param removeEventVal value for removing from db
     * @return isExist status return after removal of event value
     */
    public boolean checkEventValueExistingOrNot(int removeEventVal, String existingEventValues,
                                                PersonalAccountProviderManager proManager,
                                                int accountId) {
        boolean isExist = false;
        if (!TextUtils.isEmpty(existingEventValues)) {
            try {
                JSONObject jsonObject = new JSONObject(existingEventValues);
                String removeEventValue = String.valueOf(removeEventVal);
                String existingJsonValue = getValueFromJsonObject(jsonObject, removeEventValue);

                String info = "removeEventValue:" + removeEventValue + ";existingJsonValue:" + existingJsonValue;
                mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_CHECK_EVENT_VALUE_EXISTING_OR_NOT_INFO, info);

                if (existingJsonValue != null) {
                    jsonObject.remove(existingJsonValue);
                    String jsonValue = jsonObject.toString();
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_CHECK_EVENT_VALUE_EXISTING_OR_NOT_VALUE_AFTER_REMOVE, jsonValue);
                    isExist = true;
                    proManager
                            .saveEventSettingsModuleInfoLocally(PersonalAccountServiceConstants
                                            .MODULE_EVENT_NOTIFICATION_MANAGER,
                                    KEY_EVENT_NOTIFICATION, jsonValue,
                                    accountId, "from_provider");
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_CHECK_EVENT_VALUE_NOT_EXIST);
                    isExist = false;
                }

            } catch (JSONException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_CHECK_EVENT_VALUE_NOT_EXIST_VALUE_JSON_EXCEPTION);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_CHECK_EVENT_VALUE_NOT_EXIST_VALUE_EMPTY);
        }
        return isExist;
    }

    /**
     * @brief Method to fetch the radio module second party app keys
     * @return mSecondPartyAppRadioCloudKeys list of radio module cloud keys
     */
    private List<String> getSecondPartyAppRadioCloudKeys() {
        String[] mSecondPartyAppRadioCloudKeys;
        mSecondPartyAppRadioCloudKeys = new String[]{
            SecondPartyAppRadioCloudKeys.TRAFFIC_ANNOUNCEMENT,
            SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS,
            SecondPartyAppRadioCloudKeys.RADIO_ALTERNATIVE_FREQUENCY,
            SecondPartyAppRadioCloudKeys.RADIO_REGIONAL,
            SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS_CATEGORIES,
            SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50,
        };
        return Arrays.asList(mSecondPartyAppRadioCloudKeys);
    }

    /**
     * @brief Method to fetch the radio dab second party app keys
     * @return mSecondPartyAppRadioDabCloudKeys list of radio dab second party app keys
     */
    private List<String> getSecondPartyAppRadioDabCloudKeys() {
        String[] mSecondPartyAppRadioDabCloudKeys = new String[] {
            SecondPartyAppRadioDabKeySet.DAB_SPECIAL_EVENT,
            SecondPartyAppRadioDabKeySet.DAB_FINANCIAL_REPORT,
            SecondPartyAppRadioDabKeySet.DAB_NEWS_FLASH,
            SecondPartyAppRadioDabKeySet.DAB_PROGRAM_INFORMATION,
            SecondPartyAppRadioDabKeySet.DAB_SPORT_EVENT,
            SecondPartyAppRadioDabKeySet.DAB_TRANSPORT_FLASH,
            SecondPartyAppRadioDabKeySet.DAB_WARNING_ANNOUNCEMENT,
            SecondPartyAppRadioDabKeySet.DAB_WEATHER_ANNOUNCEMENT,
            SecondPartyAppRadioDabKeySet.DAB_ROAD_TRAFFIC_ANNOUNCEMENT,
        };
        return Arrays.asList(mSecondPartyAppRadioDabCloudKeys);
    }

    /**
     * @brief Method to fetch the radio preset second party app keys
     * @return mSecondPartyAppRadioPresetCloudKeys list of radio preset second party app keys
     */
    private List<String> getSecondPartyAppRadioPresetCloudKeys() {
        String[] mSecondPartyAppRadioPresetCloudKeys = new String[]{
            SecondPartyAppRadioKey.PRESET_DATA,
            SecondPartyAppRadioKey.ISPRESETDEFAULT,
            SecondPartyAppRadioKey.RADIO_STATION_PRESET_COUNT,
        };
        return Arrays.asList(mSecondPartyAppRadioPresetCloudKeys);
    }

    /**
     * @brief Method to fetch the radio keys
     * @return mSecondPartyAppRadioLocalKeys list of radio keys
     */
    private List<String> getSecondPartyAppRadioLocalKeys() {
        String[] mSecondPartyAppRadioLocalKeys = new String[]{
            SecondPartyAppRadio.TRAFFIC_ANNOUNCEMENT, SecondPartyAppRadio.DAB_ANNOUNCEMENT,
            SecondPartyAppRadio.DAB_SPECIAL_EVENT, SecondPartyAppRadio.DAB_FINANCIAL_REPORT,
            SecondPartyAppRadio.DAB_NEWS_FLASH, SecondPartyAppRadio.DAB_PROGRAM_INFORMATION,
            SecondPartyAppRadio.DAB_SPORT_EVENT, SecondPartyAppRadio.DAB_TRANSPORT_FLASH,
            SecondPartyAppRadio.DAB_WARNING_ANNOUNCEMENT, SecondPartyAppRadio.DAB_WEATHER_ANNOUNCEMENT,
            SecondPartyAppRadio.DAB_ROAD_TRAFFIC_ANNOUNCEMENT, SecondPartyAppRadio.ALTERNATIVE_FREQUENCY,
            SecondPartyAppRadio.REGIONAL,
        };
        return Arrays.asList(mSecondPartyAppRadioLocalKeys);
    }

    /**
     * @brief Method to fetch the media second party app keys
     * @return mSecondPartyAppMediaCloudKeys list of media second party app keys
     */
    private List<String> getSecondPartyAppMediaCloudKeys() {
        String[] mSecondPartyAppMediaCloudKeys = new String[]{
            SecondPartyAppMediaCloudKeys.BALANCE_FADE, SecondPartyAppMediaCloudKeys.EQUALIZER_TREBLE,
            SecondPartyAppMediaCloudKeys.EQUALIZER_MID, SecondPartyAppMediaCloudKeys.EQUALIZER_BASS,
            SecondPartyAppMediaCloudKeys.SPEED_ADJUSTED_VOLUME, SecondPartyAppMediaCloudKeys.SURROUND_SOUND,
            SecondPartyAppMediaCloudKeys.AUTO_PLAY,
        };
        return Arrays.asList(mSecondPartyAppMediaCloudKeys);
    }

    /**
     * @brief Method to fetch the media balance fade second party app keys
     * @return mSecondPartyAppMediaBalanceFadeCloudKeys list of media balance fade second party app keys
     */
    private List<String> getSecondPartyAppMediaBalanceFadeCloudKeys() {
        String[] mSecondPartyAppMediaBalanceFadeCloudKeys = new String[]{
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BALANCE,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_FADE,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_TREBLE,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_MIDDLE,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BASS,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_SPEED_ADJ_VOL,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_SURR_SOUND,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_AUTO_PLAY,
        };
        return Arrays.asList(mSecondPartyAppMediaBalanceFadeCloudKeys);
    }

    /**
     * @brief Method to fetch the all media keys
     * @return mSecondPartyAppMediaAllLocalKeys list of all media keys
     */
    private List<String> getSecondPartyAppMediaAllLocalKeys() {
        String[] mSecondPartyAppMediaAllLocalKeys = new String[]{
            SecondPartyAppMedia.SETTINGS_BALANCE, SecondPartyAppMedia.SETTINGS_FADE,
            SecondPartyAppMedia.SETTINGS_TREBLE, SecondPartyAppMedia.SETTINGS_MIDDLE,
            SecondPartyAppMedia.SETTINGS_BASS, SecondPartyAppMedia.SETTINGS_SPEED_ADJ_VOL,
            SecondPartyAppMedia.SETTINGS_SURR_SOUND, SecondPartyAppMedia.SETTINGS_AUTO_PLAY,
        };
        return Arrays.asList(mSecondPartyAppMediaAllLocalKeys);
    }

    /**
     * @brief Method to fetch the all vf keys
     * @return mSecondPartyAppVehicleLocalKeys list of all vf keys
     */
    private List<String> getSecondPartyAppVehicleLocalKeys() {
        String[] mSecondPartyAppVehicleLocalKeys = new String[]{
            SecondPartyAppVehicle.LANGUAGE,
            SecondPartyAppVehicle.DISPLAY_MODE, SecondPartyAppVehicle.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
            SecondPartyAppVehicle.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
            SecondPartyAppVehicle.UNIT_SPEED, SecondPartyAppVehicle.UNIT_DISTANCE,
            SecondPartyAppVehicle.UNIT_FUEL_CONSUMPTION, SecondPartyAppVehicle.UNIT_PRESSURE,
            SecondPartyAppVehicle.UNIT_TEMPERATURE, SecondPartyAppVehicle.HP_UNITS,
            SecondPartyAppVehicle.TORQUE_UNIT, SecondPartyAppVehicle.TOUCH_SCREEN_BEEP,
            SecondPartyAppVehicle.FUEL_SAVER_DISPLAY_IN_CLUSTER,
            SecondPartyAppVehicle.PHONE_POPUP_DISPLAYED_CLUSTER,
            SecondPartyAppVehicle.TIME_FORMAT_12_24, SecondPartyAppVehicle.AUTO_ON_DRIVER_COMFORT,
            SecondPartyAppVehicle.RADIO_OFF_WITH_DOOR, SecondPartyAppVehicle.AUTO_ON_RADIO,
            SecondPartyAppVehicle.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS,
            SecondPartyAppVehicle.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS,
            SecondPartyAppVehicle.NOTIFICATION_MISSED_CALLS_MESSAGE,
        };
        return Arrays.asList(mSecondPartyAppVehicleLocalKeys);
    }

    /**
     * @brief Method to fetch the all vf second party app keys
     * @return mSecondPartyAppVehicleCloudKeys list of all vf second party app keys
     */
    private List<String> getSecondPartyAppVehicleCloudKeys() {
        String[] mSecondPartyAppVehicleCloudKeys = new String[]{
            SecondPartyAppVehicleCloudKeys.LANGUAGE, SecondPartyAppVehicleCloudKeys.DISPLAY_MODE,
            SecondPartyAppVehicleCloudKeys.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
            SecondPartyAppVehicleCloudKeys.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
            SecondPartyAppVehicleCloudKeys.UNIT_SPEED, SecondPartyAppVehicleCloudKeys.UNIT_DISTANCE,
            SecondPartyAppVehicleCloudKeys.UNIT_FUEL_CONSUMPTION, SecondPartyAppVehicleCloudKeys.UNIT_PRESSURE,
            SecondPartyAppVehicleCloudKeys.UNIT_TEMPERATURE, SecondPartyAppVehicleCloudKeys.UNIT_POWER,
            SecondPartyAppVehicleCloudKeys.UNIT_TORQUE, SecondPartyAppVehicleCloudKeys.TOUCHSCREEN_BEEP,
            SecondPartyAppVehicleCloudKeys.FUEL_SAVER_DISPLAY_CLUSTER,
            SecondPartyAppVehicleCloudKeys.PHONE_POPUP_DISPLAYED_CLUSTER, SecondPartyAppVehicleCloudKeys.TIME_FORMAT,
            SecondPartyAppVehicleCloudKeys.AUTO_ON_COMFORT_REMOTE, SecondPartyAppVehicleCloudKeys.RADIO_OFF_WITH_DOOR,
            SecondPartyAppVehicleCloudKeys.AUTO_ON_RADIO, SecondPartyAppVehicleCloudKeys.APP_DRAWER_FAVORITE_POPUP,
            SecondPartyAppVehicleCloudKeys.APP_DRAWER_UNFAVORITE_POPUP,
            SecondPartyAppVehicleCloudKeys.MISSED_CALL_MESSAGE,
        };
        return Arrays.asList(mSecondPartyAppVehicleCloudKeys);
    }

    /**
     * @brief Method to fetch the all profile second party app keys
     * @return mSecondPartyAppProfileCloudKeys list of profile second party app keys
     */
    private List<String> getSecondPartyAppProfileCloudKeys() {
        String[] mSecondPartyAppProfileCloudKeys = new String[]{
            SecondPartyAppPersonalAccountCloudKeys.PROFILE_USERNAME,
            SecondPartyAppPersonalAccountCloudKeys.WELCOME_POPUP_SIZE,
        };
        return Arrays.asList(mSecondPartyAppProfileCloudKeys);
    }

    /**
     * @brief Method to fetch the all Common keys
     * @return mSecondPartyAppCommonLocalKeys list of common keys
     */
    private List<String> getSecondPartyAppCommonLocalKeys() {
        String[] mSecondPartyAppCommonLocalKeys = new String[]{
            SecondPartyAppCommonCloudKeys.FAVOURITE_APPLICATIONS,
        };
        return Arrays.asList(mSecondPartyAppCommonLocalKeys);
    }

    /**
     * @brief Method to fetch the all Common second party app keys
     * @return mSecondPartyAppCommonLocalKeys list of common second party app keys
     */
    private List<String> getSecondPartyAppCommonCloudKeys() {
        String[] mSecondPartyAppCommonCloudKeys = new String[]{
            SecondPartyAppCommonLocalKeys.FAVOURITE_APPLICATIONS,
        };
        return Arrays.asList(mSecondPartyAppCommonCloudKeys);
    }


    /**
     * key for second party app profile cloud keys.
     */
    @StringDef({
            SecondPartyAppPersonalAccountCloudKeys.PROFILE_USERNAME,
            SecondPartyAppPersonalAccountCloudKeys.WELCOME_POPUP_SIZE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppPersonalAccountCloudKeys {
        String PROFILE_USERNAME = "Profile_Username";
        String WELCOME_POPUP_SIZE = "Welcome_Popup_Size";
    }

    /**
     * key for second party app media balance fade key set.
     */
    @StringDef({
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BALANCE,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_FADE,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_TREBLE,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_MIDDLE,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BASS,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_SPEED_ADJ_VOL,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_SURR_SOUND,
            SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_AUTO_PLAY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppMediaBalanceFadeKeySet {
        String SETTINGS_BALANCE = "settings_balance";
        String SETTINGS_FADE = "settings_fade";
        String SETTINGS_TREBLE = "settings_treble";
        String SETTINGS_MIDDLE = "settings_middle";
        String SETTINGS_BASS = "settings_bass";
        String SETTINGS_SPEED_ADJ_VOL = "settings_speed_adj_vol";
        String SETTINGS_SURR_SOUND = "settings_surr_sound";
        String SETTINGS_AUTO_PLAY = "settings_auto_play";
    }

    /**
     * key for second party app media.
     */
    @StringDef({
            SecondPartyAppMedia.SETTINGS_BALANCE,
            SecondPartyAppMedia.SETTINGS_FADE,
            SecondPartyAppMedia.SETTINGS_TREBLE,
            SecondPartyAppMedia.SETTINGS_MIDDLE,
            SecondPartyAppMedia.SETTINGS_BASS,
            SecondPartyAppMedia.SETTINGS_SPEED_ADJ_VOL,
            SecondPartyAppMedia.SETTINGS_SURR_SOUND,
            SecondPartyAppMedia.SETTINGS_AUTO_PLAY

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppMedia {
        String SETTINGS_BALANCE = "settings_balance";
        String SETTINGS_FADE = "settings_fade";
        String SETTINGS_TREBLE = "settings_treble";
        String SETTINGS_MIDDLE = "settings_middle";
        String SETTINGS_BASS = "settings_bass";
        String SETTINGS_SPEED_ADJ_VOL = "settings_speed_adj_vol";
        String SETTINGS_SURR_SOUND = "settings_surr_sound";
        String SETTINGS_AUTO_PLAY = "settings_auto_play";
    }

    /**
     * key for second party app media cloud keys.
     */
    @StringDef({
            SecondPartyAppMediaCloudKeys.BALANCE_FADE,
            SecondPartyAppMediaCloudKeys.EQUALIZER_TREBLE,
            SecondPartyAppMediaCloudKeys.EQUALIZER_MID,
            SecondPartyAppMediaCloudKeys.EQUALIZER_BASS,
            SecondPartyAppMediaCloudKeys.SPEED_ADJUSTED_VOLUME,
            SecondPartyAppMediaCloudKeys.SURROUND_SOUND,
            SecondPartyAppMediaCloudKeys.AUTO_PLAY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppMediaCloudKeys {
        String BALANCE_FADE = "Balance_Fade";
        String EQUALIZER_TREBLE = "Equalizer_Treble";
        String EQUALIZER_MID = "Equalizer_Mid";
        String EQUALIZER_BASS = "Equalizer_Bass";
        String SPEED_ADJUSTED_VOLUME = "Speed_Adjusted_Volume";
        String SURROUND_SOUND = "Surround_Sound";
        String AUTO_PLAY = "Auto_Play";
    }

    /**
     * key for second party app Vehicle.
     */
    @StringDef({
            SecondPartyAppVehicle.LANGUAGE,
            SecondPartyAppVehicle.DISPLAY_MODE,
            SecondPartyAppVehicle.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
            SecondPartyAppVehicle.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
            SecondPartyAppVehicle.UNIT_SPEED,
            SecondPartyAppVehicle.UNIT_DISTANCE,
            SecondPartyAppVehicle.UNIT_FUEL_CONSUMPTION,
            SecondPartyAppVehicle.UNIT_PRESSURE,
            SecondPartyAppVehicle.UNIT_TEMPERATURE,
            SecondPartyAppVehicle.HP_UNITS,
            SecondPartyAppVehicle.TORQUE_UNIT,
            SecondPartyAppVehicle.TOUCH_SCREEN_BEEP,
            SecondPartyAppVehicle.FUEL_SAVER_DISPLAY_IN_CLUSTER,
            SecondPartyAppVehicle.PHONE_POPUP_DISPLAYED_CLUSTER,
            SecondPartyAppVehicle.TIME_FORMAT_12_24,
            SecondPartyAppVehicle.AUTO_ON_DRIVER_COMFORT,
            SecondPartyAppVehicle.RADIO_OFF_WITH_DOOR,
            SecondPartyAppVehicle.AUTO_ON_RADIO,
            SecondPartyAppVehicle.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS,
            SecondPartyAppVehicle.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS,
            SecondPartyAppVehicle.NOTIFICATION_MISSED_CALLS_MESSAGE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppVehicle {
        String LANGUAGE  = "100";
        String DISPLAY_MODE = "102";
        String DISPLAY_BRIGHTNESS_HEADLIGHTS_ON = "103";
        String DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF  = "104";
        String UNIT_SPEED  = "4";
        String UNIT_DISTANCE = "2";
        String UNIT_FUEL_CONSUMPTION = "7";
        String UNIT_PRESSURE = "5";
        String UNIT_TEMPERATURE  = "3";
        String HP_UNITS = "1333";
        String TORQUE_UNIT = "1355";
        String TOUCH_SCREEN_BEEP  = "107";
        String FUEL_SAVER_DISPLAY_IN_CLUSTER  = "110";
        String PHONE_INFORMATION_IN_CLUSTER_ENABLED = "3093";
        String PHONE_POPUP_DISPLAYED_CLUSTER = "111";
        String TIME_FORMAT_12_24 = "160";
        String AUTO_ON_DRIVER_COMFORT = "290";
        String RADIO_OFF_WITH_DOOR = "194";
        String AUTO_ON_RADIO = "193";
        String NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS = "164";
        String NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS = "165";
        String NOTIFICATION_MISSED_CALLS_MESSAGE = "167";
    }

    /**
     * key for second party app Vehicle cloud keys.
     */
    @StringDef({
            SecondPartyAppVehicleCloudKeys.LANGUAGE,
            SecondPartyAppVehicleCloudKeys.DISPLAY_MODE,
            SecondPartyAppVehicleCloudKeys.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
            SecondPartyAppVehicleCloudKeys.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
            SecondPartyAppVehicleCloudKeys.UNIT_SPEED,
            SecondPartyAppVehicleCloudKeys.UNIT_DISTANCE,
            SecondPartyAppVehicleCloudKeys.UNIT_FUEL_CONSUMPTION,
            SecondPartyAppVehicleCloudKeys.UNIT_PRESSURE,
            SecondPartyAppVehicleCloudKeys.UNIT_TEMPERATURE,
            SecondPartyAppVehicleCloudKeys.UNIT_POWER,
            SecondPartyAppVehicleCloudKeys.UNIT_TORQUE,
            SecondPartyAppVehicleCloudKeys.TOUCHSCREEN_BEEP,
            SecondPartyAppVehicleCloudKeys.FUEL_SAVER_DISPLAY_CLUSTER,
            SecondPartyAppVehicleCloudKeys.PHONE_POPUP_DISPLAYED_CLUSTER,
            SecondPartyAppVehicleCloudKeys.TIME_FORMAT,
            SecondPartyAppVehicleCloudKeys.AUTO_ON_COMFORT_REMOTE,
            SecondPartyAppVehicleCloudKeys.RADIO_OFF_WITH_DOOR,
            SecondPartyAppVehicleCloudKeys.AUTO_ON_RADIO,
            SecondPartyAppVehicleCloudKeys.APP_DRAWER_FAVORITE_POPUP,
            SecondPartyAppVehicleCloudKeys.APP_DRAWER_UNFAVORITE_POPUP,
            SecondPartyAppVehicleCloudKeys.MISSED_CALL_MESSAGE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppVehicleCloudKeys {
        String LANGUAGE = "100";
        String DISPLAY_MODE = "102";
        String DISPLAY_BRIGHTNESS_HEADLIGHTS_ON = "103";
        String DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF = "104";
        String UNIT_SPEED = "4";
        String UNIT_DISTANCE = "2";
        String UNIT_FUEL_CONSUMPTION = "7";
        String UNIT_PRESSURE = "5";
        String UNIT_TEMPERATURE = "3";
        String UNIT_POWER = "1333";
        String UNIT_TORQUE = "1355";
        String TOUCHSCREEN_BEEP = "107";
        String FUEL_SAVER_DISPLAY_CLUSTER = "110";
        String PHONE_POPUP_DISPLAYED_CLUSTER = "111";
        String TIME_FORMAT = "160";
        String AUTO_ON_COMFORT_REMOTE = "290";
        String RADIO_OFF_WITH_DOOR = "194";
        String AUTO_ON_RADIO = "193";
        String APP_DRAWER_FAVORITE_POPUP = "164";
        String APP_DRAWER_UNFAVORITE_POPUP = "165";
        String MISSED_CALL_MESSAGE = "167";
    }

    /**
     * key for second party app radio.
     */
    @StringDef({
            SecondPartyAppRadio.TRAFFIC_ANNOUNCEMENT,
            SecondPartyAppRadio.DAB_ANNOUNCEMENT,
            SecondPartyAppRadio.DAB_SPECIAL_EVENT,
            SecondPartyAppRadio.DAB_FINANCIAL_REPORT,
            SecondPartyAppRadio.DAB_NEWS_FLASH,
            SecondPartyAppRadio.DAB_PROGRAM_INFORMATION,
            SecondPartyAppRadio.DAB_SPORT_EVENT,
            SecondPartyAppRadio.DAB_TRANSPORT_FLASH,
            SecondPartyAppRadio.DAB_WARNING_ANNOUNCEMENT,
            SecondPartyAppRadio.DAB_WEATHER_ANNOUNCEMENT,
            SecondPartyAppRadio.DAB_ROAD_TRAFFIC_ANNOUNCEMENT,
            SecondPartyAppRadio.ALTERNATIVE_FREQUENCY,
            SecondPartyAppRadio.REGIONAL,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppRadio {
        String TRAFFIC_ANNOUNCEMENT = "traffic_Announcement";
        String DAB_ANNOUNCEMENT = "dab_announcement";
        String DAB_SPECIAL_EVENT = "dab_special_event";
        String DAB_FINANCIAL_REPORT = "dab_financial_report";
        String DAB_NEWS_FLASH = "dab_news_flash";
        String DAB_PROGRAM_INFORMATION = "dab_program_information";
        String DAB_SPORT_EVENT = "dab_sport_event";
        String DAB_TRANSPORT_FLASH = "dab_transport_flash";
        String DAB_WARNING_ANNOUNCEMENT = "dab_warning_announcement";
        String DAB_WEATHER_ANNOUNCEMENT = "dab_weather_announcement";
        String DAB_ROAD_TRAFFIC_ANNOUNCEMENT = "dab_road_traffic_announcement";
        String ALTERNATIVE_FREQUENCY = "alternative frequency";
        String REGIONAL = "regional";
    }

    /**
     * key for second party app radio dab key set.
     */
    @StringDef({
            SecondPartyAppRadioDabKeySet.DAB_SPECIAL_EVENT,
            SecondPartyAppRadioDabKeySet.DAB_FINANCIAL_REPORT,
            SecondPartyAppRadioDabKeySet.DAB_NEWS_FLASH,
            SecondPartyAppRadioDabKeySet.DAB_PROGRAM_INFORMATION,
            SecondPartyAppRadioDabKeySet.DAB_SPORT_EVENT,
            SecondPartyAppRadioDabKeySet.DAB_TRANSPORT_FLASH,
            SecondPartyAppRadioDabKeySet.DAB_WARNING_ANNOUNCEMENT,
            SecondPartyAppRadioDabKeySet.DAB_WEATHER_ANNOUNCEMENT,
            SecondPartyAppRadioDabKeySet.DAB_ROAD_TRAFFIC_ANNOUNCEMENT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppRadioDabKeySet {
        String DAB_SPECIAL_EVENT = "dab_special_event";
        String DAB_FINANCIAL_REPORT = "dab_financial_report";
        String DAB_NEWS_FLASH = "dab_news_flash";
        String DAB_PROGRAM_INFORMATION = "dab_program_information";
        String DAB_SPORT_EVENT = "dab_sport_event";
        String DAB_TRANSPORT_FLASH = "dab_transport_flash";
        String DAB_WARNING_ANNOUNCEMENT = "dab_warning_announcement";
        String DAB_WEATHER_ANNOUNCEMENT = "dab_weather_announcement";
        String DAB_ROAD_TRAFFIC_ANNOUNCEMENT = "dab_road_traffic_announcement";
    }

    /**
     * key for second party app media cloud keys.
     */
    @StringDef({
            SecondPartyAppRadioCloudKeys.TRAFFIC_ANNOUNCEMENT,
            SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS,
            SecondPartyAppRadioCloudKeys.RADIO_ALTERNATIVE_FREQUENCY,
            SecondPartyAppRadioCloudKeys.RADIO_REGIONAL,
            SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS_CATEGORIES,
            SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppRadioCloudKeys {
        String TRAFFIC_ANNOUNCEMENT = "Traffic_Announcement";
        String DAB_ANNOUNCEMENTS = "DAB_Announcements";
        String RADIO_ALTERNATIVE_FREQUENCY = "Radio_Alternative_Frequency";
        String RADIO_REGIONAL = "Radio_Regional";
        String DAB_ANNOUNCEMENTS_CATEGORIES = "DAB_Announcements_Categories";
        String PRESET_01_TO_PRESET_50 = "Preset_01_to_Preset_50";
    }

    /**
     * key for second party app radio key.
     */
    @StringDef({
            SecondPartyAppRadioKey.PRESET_DATA,
            SecondPartyAppRadioKey.ISPRESETDEFAULT,
            SecondPartyAppRadioKey.RADIO_STATION_PRESET_COUNT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppRadioKey {
        String PRESET_DATA = "preset_data";
        String ISPRESETDEFAULT = "isPresetDefault";
        String RADIO_STATION_PRESET_COUNT = "radio_station_preset_count";
    }


    /**
     * key for second party app Common local keys.
     */
    @StringDef({
            SecondPartyAppCommonLocalKeys.FAVOURITE_APPLICATIONS,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppCommonLocalKeys {
        String FAVOURITE_APPLICATIONS = "favourite_applications";
    }

    /**
     * key for second party app Common cloud keys.
     */
    @StringDef({
            SecondPartyAppCommonCloudKeys.FAVOURITE_APPLICATIONS,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPartyAppCommonCloudKeys {
        String FAVOURITE_APPLICATIONS = "favourite_applications";
    }

    /**
     * @brief processing profile data from cloud
     * @param profileData profileData details
     * @return processCompletedStatus
     */
    public int processSetAllProfileDataFromCloud(String profileData) {
        int status = DATA_VALUE_ZERO;
        if (profileData != null) {
            status = processProfileDataValuesFromCloud(profileData);
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SEC_APP_UTI_PROCESS_PA_MODULE_DETAILS, "status: " + status);
        return status;
    }

    /**
     * @brief process ProfileModule DataValuesFromCloud
     * @param allSettingsData details of allCloudData
     * @return  processCompletedStatus
     */
    public int processProfileDataValuesFromCloud(String allSettingsData) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SEC_APP_UTI_PROCESS_PA_MODULE_DETAILS, "ENTRY");
        JSONObject jsonObject;
        int  status = DATA_VALUE_ZERO;
        boolean isNameChanged = false;
        boolean isPopupSizeChanged = false;
        PersonalAccountManager personalAccountManager = PersonalAccountManager.getAccountManagerInstance();
        try {
            jsonObject = new JSONObject(allSettingsData);
            PersonalAccountData personalAccountData = personalAccountManager.getActiveAccount();
            if (personalAccountData != null) {
                int id = personalAccountData.getId();
                int popUpSize = personalAccountData.getPopUpSize();
                String name = personalAccountData.getName();
                String info = " profileId:" + id + ";popupSize:" + popUpSize;
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_SEC_APP_UTI_PROCESS_PA_MODULE_DETAILS, info);

                for (String profileKey : getSecondPartyAppProfileCloudKeys()) {
                    String dataValue = getValueFromJsonObject(jsonObject, profileKey);
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SEC_APP_UTI_PA_MODULE_DATA_VALUES_FROM_CLOUD_NULL, dataValue);
                    if (dataValue == null) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_PA_MODULE_DATA_VALUES_FROM_CLOUD_NULL, profileKey);
                    } else {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SEC_APP_UTI_PA_MODULE_DATA_VALUES_FROM_CLOUD_NOT_NULL, profileKey);
                        if (profileKey.equalsIgnoreCase(SecondPartyAppPersonalAccountCloudKeys.PROFILE_USERNAME)) {
                            status = DATA_VALUE_ONE;
                            isNameChanged = updateProfileName(id, dataValue, personalAccountManager, name);
                        } else if (profileKey
                                .equalsIgnoreCase(SecondPartyAppPersonalAccountCloudKeys.WELCOME_POPUP_SIZE)) {
                            status = DATA_VALUE_ONE;
                            isPopupSizeChanged = updateProfilePopUp(dataValue, String.valueOf(popUpSize),
                                    id, personalAccountManager);
                        } else {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_SEC_APP_UTI_PA_MODULE_DATA_VALUES_FROM_CLOUD_OTHR_PROFIE_DATA);
                        }
                    }
                }
            }
        } catch (JSONException exception) {
            sendProfileDataErrorStatusToCloud();
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_SEC_APP_PROCESS_PROFILE_MODULE_DATA_FRM_OTHR_JSN_EXCP, exception.getMessage());
            status = DATA_VALUE_ZERO;
        }
        if (isNameChanged || isPopupSizeChanged) {
            status = DATA_VALUE_TWO;
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SEC_APP_UTI_PROCESS_PA_MODULE_DETAILS, "EXIT, STATUS: " + status);
        return status;
    }
}
