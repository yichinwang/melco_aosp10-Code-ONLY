/**
 * @file       PersonalAccountCloudDataManager.java
 * @brief      This file contains the personal account cloud method implementation
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount;

import static com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager.getMediaSettingsManager;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.BALANCE_FADE_MAXVAL;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.BALANCE_FADE_MINVAL;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.EQUALIZER_MAXVAL;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.EQUALIZER_MINVAL;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PERSONAL_ACCOUNT_CLOUD_ACC_DATA_LOADED;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PERSONAL_ACCOUNT_NO_CHNAGE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PERSONAL_ACCOUNT_UPDATE_FAILED;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PERSONAL_ACCOUNT_UPDATE_SUCCEED;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_AUTO_PLAY_KEY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_AUX_VOL_KEY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_BALANCE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_BAL_PIXEL_POS;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_BASS;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_FADE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_FADE_PIXEL_POS;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_KEY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_LOUDNESS;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_MIDDLE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_SPEED_ADJ_VOL_KEY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_SURR_SOUND_KEY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_TREBLE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_VALUES;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_VOL_ADJUST_MEDIA;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_VOL_ADJUST_NAVI;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_VOL_ADJUST_PHONE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_VOL_ADJUST_RING;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_VOL_ADJUST_VR;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountConnectedProfileListener.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class PersonalAccountCloudDataManager {

    /**
     * Singleton instance of PersonalAccountCloudDataManager
     */
    private static PersonalAccountCloudDataManager sInstance;

    /**
     * Member variable for storing IPersonalAccountListenerService object.
     */
    private IPersonalAccountListenerService mPersonalAccountListenerService = null;

    /**
     * Member variable for storing IPersonalAccountListenerService object.
     */
    private IPersonalAccountUtilInterface mPersonalAccountUtilInterface = null;

    /**
     * Member variable for storing PersonalAccountConnectedProfileListener.
     */
    private PersonalAccountConnectedProfileListener mPersonalAccountConnectedProfileListener = null;

    /**
     * Member variable for keeping the singleton instance of MediaSettingsManager
     */
    private MediaSettingsManager mMediaSettingsManager = MediaSettingsManager.getMediaSettingsManager();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Member variable holds clould profile settings list.
     */
    private ArrayList<String> mCloudAudioSettingsList;

    /**
     * Member variable holds clould data valid or not
     */
    private boolean mIsValidCloudData = false;

    /**
     * Member variable to check whether keyvalue change notified tp PA or not
     */
    private boolean mIsNotified = false;

    /**
     * Member variable to keep PA update status
     */
    private int mPaUpdateStatus = PERSONAL_ACCOUNT_NO_CHNAGE;

    /**
     * Member variable holds cloud data
     */
    private JSONObject mJsonCouldData = new JSONObject();

    /**
     * Member variable for keeping the the instance of SourceNotifications
     */
    @Nullable
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for storing IPersonalAccountConnectedProfileListener object.
     */
    private IPersonalAccountConnectedProfileListener mPersonaAccConnectedProfileListener =
            new IPersonalAccountConnectedProfileListener() {

        /**
         * @brief This method is used to Notify cloud profile data from PA
         * @param profilePropertyData : cloud profile data
         */
        @Override
        public void notifyProfilePropertyChangeFromCloud(String profilePropertyData) {
            TraceLog.entryLog();
            boolean isValid = false;
            mIsNotified = false;
            mIsValidCloudData = false;
            initJsonData();
            if (profilePropertyData != null) {
                try {
                    JSONObject jsonObject = new JSONObject(profilePropertyData);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_PROFILE_CHANGE_CLOUD, jsonObject.toString());
                    String jsonString = jsonObject.toString();
                    jsonString = jsonString.replace("\\", "");
                    jsonString = jsonString.replace("\"{", "{");
                    jsonString = jsonString.replace("}\"", "}");
                    JSONObject jsonConverted = new JSONObject(jsonString);
                    JSONObject jsonSettingValue = jsonConverted.getJSONObject(SETTINGS_VALUES);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_PROFILE_CHANGE_CLOUD_SETTINGS,
                            jsonSettingValue.toString());
                    if (mCloudAudioSettingsList != null) {
                        mLogUtility.info(MediaServiceLogIds
                                .MEDIA_SRV_PA_CLOUD_DATA_MGR_PROFILE_CHANGE_CLOUD_IS_NOTIFIED, mIsNotified);
                        for (int i = 0; i < mCloudAudioSettingsList.size(); i++) {
                            isValid = isCloudSettingDataValid(getValueFromJsonObject(
                                    jsonSettingValue, mCloudAudioSettingsList.get(i)),
                                    mCloudAudioSettingsList.get(i));
                            if (isValid && !mIsNotified) {
                                notifyKeyValueChange(isValid);
                                mIsValidCloudData = isValid;
                            }
                        }
                    } else {
                        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "PersonalAccountCloudDataManager notifyProfilePropertyChangeFromCloud "
                                        + "profilePropertyData");
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PersonalAccountCloudDataManager notifyProfilePropertyChangeFromCloud profilePropertyData");
                if (!mIsNotified) {
                    notifyKeyValueChange(isValid);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "PersonalAccountCloudDataManager notifyProfilePropertyChangeFromCloud mIsNotified else");
                }
            }

            if (!mIsNotified) {
                notifyKeyValueChange(isValid);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PersonalAccountCloudDataManager notifyProfilePropertyChangeFromCloud mIsNotified outside");
            }

            if (mIsValidCloudData) {
                if (mJsonCouldData != null) {
                    int status = PERSONAL_ACCOUNT_UPDATE_FAILED;
                    boolean isChanged = isCloudDataChanged();
                    if (isChanged) {
                        status = PersonalAccountManager.getInstance()
                                .updatePersonalAccountInfo(SETTINGS_KEY, mJsonCouldData.toString());
                    }
                    if (status != PERSONAL_ACCOUNT_UPDATE_FAILED) {
                        mPaUpdateStatus = Constants.PERSONAL_ACCOUNT_UPDATE_SUCCEED;
                        notifyProfilePropertyChangeStatus(mPaUpdateStatus);
                    } else {
                        mPaUpdateStatus = PERSONAL_ACCOUNT_NO_CHNAGE;
                        notifyProfilePropertyChangeStatus(mPaUpdateStatus);
                    }
                }
            }
        }

        /**
         * @brief This method is used to Notify other modules for fetch latest data from database
         * @param type : type = CLOUD_ACCOUNT_DATA_LOADED(21)
         */
        @Override
        public void notifyProfilePropertyChanges(int type) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_PROFILE_PROPERTY_CHANGES, type);
            if ((mPaUpdateStatus == PERSONAL_ACCOUNT_UPDATE_SUCCEED)
                    && type == PERSONAL_ACCOUNT_CLOUD_ACC_DATA_LOADED) {
                PersonalAccountManager.getInstance().initSettings();
                notifyCloudDataToAmm();
                if (mSourceNotifications != null) {
                    mSourceNotifications.notifyPersonalAccountChange(PERSONAL_ACCOUNT_CLOUD_ACC_DATA_LOADED);
                }
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_INVALID_NOTIFY_PROPERTY_CHANGES);
            }
        }
    };

    /**
     * @brief PersonalAccountManager constructor
     */
    private PersonalAccountCloudDataManager() {
        mSourceNotifications = new SourceNotifications();
        mCloudAudioSettingsList = createCloudAudioSettingsList();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of PersonalAccountCloudDataManager with parameter
     * @return PersonalAccountCloudDataManager : PersonalAccountCloudDataManager instance
     */
    public static synchronized PersonalAccountCloudDataManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new PersonalAccountCloudDataManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize PA listeners
     * @param personalAccountlistenerservice : IPersonalAccountListenerService
     */
    public void init(IPersonalAccountListenerService personalAccountlistenerservice) {
        TraceLog.entryLog();
        mPersonalAccountListenerService = personalAccountlistenerservice;
        mPersonalAccountConnectedProfileListener = new PersonalAccountConnectedProfileListener();
        mPersonalAccountConnectedProfileListener.register(mPersonaAccConnectedProfileListener);
        registerCallbackforCloudData();
        registerUtilInterfaces();
        TraceLog.exitLog();
    }

    /**
     * @brief method to register PA connected profile listener.
     */
    private void registerCallbackforCloudData() {
        TraceLog.entryLog();
        try {
            if (mPersonalAccountListenerService != null && mPersonalAccountConnectedProfileListener != null) {
                mPersonalAccountListenerService.registerCallBackForCloudData(mPersonalAccountConnectedProfileListener);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_CLOUD_SRV_CONNECTED_RGSTR_PA_LSNR);
            }
        } catch (RemoteException e) {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_CONN_EXCEPTN, e.getMessage());

        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to register UtilInterfaces
     */
    private void registerUtilInterfaces() {
        TraceLog.entryLog();
        try {
            if (mPersonalAccountListenerService != null) {
                mPersonalAccountUtilInterface = mPersonalAccountListenerService.registerUtilInterfaces();
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_CLOUD_SRV_CONNECTED_RGSTR_UTIL_LSNR);
        } catch (RemoteException e) {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_CONN_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to unregister PA connected profile listener.
     */
    public void unregisterCallbackForCloudData() {
        TraceLog.entryLog();
        try {
            if (mPersonalAccountListenerService != null
                    && mPersonaAccConnectedProfileListener != null) {
                mPersonalAccountListenerService.unregisterCallbackForCloudData(
                        mPersonalAccountConnectedProfileListener);
                mPersonalAccountListenerService = null;
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_CLOUD_UNRGSTR_LSNR);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("onServiceConnected", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_DISCONN_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to parse data from JsonString
     * @param jsonObject : Media audio settings json object
     * @param key : key for the media settings
     * @return String : Media audio settings value corresponding to the key
     */
    private String getValueFromJsonObject(JSONObject jsonObject, String key) {
        String value;
        if (jsonObject.isNull(key)) {
            value = null;
        } else {
            try {
                value = jsonObject.getString(key);
            } catch (JSONException e) {
                value = null;
                e.printStackTrace();
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "getValueFromJsonObject : JSONException : " + e.getMessage());
            }
        }
        return value;
    }

    /**
     * @brief Method is used to get the cloud settings list.
     * @return ArrayList :  ArrayList of the settings.
     */
    private ArrayList<String> createCloudAudioSettingsList() {
        TraceLog.entryLog();
        ArrayList<String> cloudAudioSettingList = new ArrayList<>();
        cloudAudioSettingList.add(SETTINGS_BALANCE);
        cloudAudioSettingList.add(SETTINGS_FADE);
        cloudAudioSettingList.add(SETTINGS_BASS);
        cloudAudioSettingList.add(SETTINGS_TREBLE);
        cloudAudioSettingList.add(SETTINGS_MIDDLE);
        cloudAudioSettingList.add(SETTINGS_AUTO_PLAY_KEY);
        cloudAudioSettingList.add(SETTINGS_SURR_SOUND_KEY);
        cloudAudioSettingList.add(SETTINGS_SPEED_ADJ_VOL_KEY);
        TraceLog.exitLog();
        return cloudAudioSettingList;
    }

    /**
     * @brief Method to validate cloud profile data.
     * @param settingValue : Profile property data
     * @param key : key for settings
     * @return boolean : Valid or not
     */
    private boolean isCloudSettingDataValid(String settingValue, String key) throws JSONException {
        TraceLog.entryLog();
        boolean isValid = false;
        int value;
        if (settingValue != null && !TextUtils.isEmpty(settingValue)) {
            value = Integer.parseInt(settingValue);
            switch (key) {
                case Constants.SETTINGS_BALANCE:
                    if (isValidBalanceFade(value)) {
                        mJsonCouldData.put(SETTINGS_BALANCE, value);
                        isValid = true;
                    }
                    break;
                case Constants.SETTINGS_FADE:
                    if (isValidBalanceFade(value)) {
                        mJsonCouldData.put(SETTINGS_FADE, value);
                        isValid = true;
                    }
                    break;
                case Constants.SETTINGS_BASS:
                    if (isValidEquilizersettings(value)) {
                        mJsonCouldData.put(SETTINGS_BASS, value);
                        isValid = true;
                    }
                    break;
                case Constants.SETTINGS_TREBLE:
                    if (isValidEquilizersettings(value)) {
                        mJsonCouldData.put(SETTINGS_TREBLE, value);
                        isValid = true;
                    }
                    break;
                case Constants.SETTINGS_MIDDLE:
                    if (isValidEquilizersettings(value)) {
                        mJsonCouldData.put(SETTINGS_MIDDLE, value);
                        isValid = true;
                    }
                    break;
                case Constants.SETTINGS_AUTO_PLAY_KEY:
                    if (value == Constants.AutoPlayStatus.AUTO_PLAY_OFF
                            || value == Constants.AutoPlayStatus.AUTO_PLAY_ON) {
                        isValid = true;
                        mJsonCouldData.put(SETTINGS_AUTO_PLAY_KEY, value);
                    }
                    break;
                case Constants.SETTINGS_SURR_SOUND_KEY:
                    if (value == Constants.SurroundStatus.AVAILABLE
                            || value == Constants.SurroundStatus.NOT_AVAILABLE) {
                        isValid = true;
                        mJsonCouldData.put(SETTINGS_SURR_SOUND_KEY, value);
                    }
                    break;
                case Constants.SETTINGS_SPEED_ADJ_VOL_KEY:
                    if (value == Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF
                            || value == Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE
                            || value == Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO
                            || value == Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE) {
                        isValid = true;
                        mJsonCouldData.put(SETTINGS_SPEED_ADJ_VOL_KEY, value);
                    }
                    break;
                default:
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_INVALID_KEY, "invalid key");
                    break;

            }
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_CLOUD_DATA_MGR_IS_SETTING_DATA_VALID, isValid);
        TraceLog.log(Log.WARN, TAG, " isCloudSettingDataValid : " + isValid);
        TraceLog.exitLog();
        return isValid;
    }

    /**
     * @brief Method to validate equalizer value range
     * @param value : Equilizer value
     * @return boolean : Valid or not
     */
    private boolean isValidEquilizersettings(int value) {
        boolean status;
        if (value >= EQUALIZER_MINVAL && value <= EQUALIZER_MAXVAL) {
            status = true;
        } else {
            status = false;
        }
        return status;
    }

    /**
     * @brief Method to validate balance & fade value
     * @param value : balance  & fade value
     * @return boolean : valid status
     */
    private boolean isValidBalanceFade(int value) {
        boolean status;
        if (value >= BALANCE_FADE_MINVAL && value <= BALANCE_FADE_MAXVAL) {
            status = true;
        } else {
            status = false;
        }
        return status;
    }

    /**
     * @brief Method to initialize Json data for PA DB
     */
    private void initJsonData() {
        try {
            mJsonCouldData.put(SETTINGS_BALANCE, getMediaSettingsManager()
                    .getMediaSettingsValues().getBalance());
            mJsonCouldData.put(SETTINGS_FADE, getMediaSettingsManager()
                    .getMediaSettingsValues().getFade());
            mJsonCouldData.put(SETTINGS_BAL_PIXEL_POS, getMediaSettingsManager()
                    .getMediaSettingsValues().getBalancePixelPosition());
            mJsonCouldData.put(SETTINGS_FADE_PIXEL_POS, getMediaSettingsManager()
                    .getMediaSettingsValues().getFadePixelPosition());
            mJsonCouldData.put(SETTINGS_BASS, getMediaSettingsManager()
                    .getMediaSettingsValues().getBass());
            mJsonCouldData.put(SETTINGS_MIDDLE, getMediaSettingsManager()
                    .getMediaSettingsValues().getMiddle());
            mJsonCouldData.put(SETTINGS_TREBLE, getMediaSettingsManager()
                    .getMediaSettingsValues().getTreble());
            mJsonCouldData.put(SETTINGS_SPEED_ADJ_VOL_KEY, getMediaSettingsManager()
                    .getMediaSettingsValues().getSpeedAdjVol());
            mJsonCouldData.put(SETTINGS_SURR_SOUND_KEY, getMediaSettingsManager()
                    .getMediaSettingsValues().getSurroundSound());
            mJsonCouldData.put(SETTINGS_AUX_VOL_KEY, getMediaSettingsManager()
                    .getMediaSettingsValues().getAuxVolume());
            mJsonCouldData.put(SETTINGS_AUTO_PLAY_KEY, getMediaSettingsManager()
                    .getMediaSettingsValues().getAutoPlay());
            mJsonCouldData.put(SETTINGS_LOUDNESS, getMediaSettingsManager()
                    .getMediaSettingsValues().getLoudness());
            mJsonCouldData.put(SETTINGS_VOL_ADJUST_MEDIA, getMediaSettingsManager()
                    .getMediaSettingsValues().getVolumeAdjustmentEntertainment());
            mJsonCouldData.put(SETTINGS_VOL_ADJUST_PHONE, getMediaSettingsManager()
                    .getMediaSettingsValues().getVolumeAdjustmentPhone());
            mJsonCouldData.put(SETTINGS_VOL_ADJUST_NAVI, getMediaSettingsManager()
                    .getMediaSettingsValues().getVolumeAdjustmentNavigation());
            mJsonCouldData.put(SETTINGS_VOL_ADJUST_VR, getMediaSettingsManager()
                    .getMediaSettingsValues().getVolumeAdjustmentVoiceRecognition());
            mJsonCouldData.put(SETTINGS_VOL_ADJUST_RING, getMediaSettingsManager()
                    .getMediaSettingsValues().getVolumeAdjustmentRingtone());
        } catch (JSONException e) {
            TraceLog.exceptionLog(TAG, e);
        }
    }

    /**
     * @brief method used to notify profile property change status to personal account after processing cloud data.
     * @param status : key value pair is valid or not
     */
    private void notifyKeyValueChange(boolean status) {
        try {
            if (mPersonalAccountUtilInterface != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_NOTIFY_KEY_VALUE_CHANGE, status);
                TraceLog.log(Log.WARN, TAG, " notifyKeyValueChange : " + status);
                mPersonalAccountUtilInterface.notifyKeyValueChange(Constants.PA_MODULE_ID, status);
                mIsNotified = true;
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PersonalAccountCloudDataManager notifyKeyValueChange mPersonalAccountUtilInterface");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
    }

    /**
     * @brief method used to notify profile property change status to personal account after processing cloud data.
     * @param status : Update status
     */
    private void notifyProfilePropertyChangeStatus(int status) {
        try {
            if (mPersonalAccountUtilInterface != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_NOTIFY_PROPERTY_CHANGES, status);
                mPersonalAccountUtilInterface.notifyProfilePropertyChangeStatus(Constants.PA_MODULE_ID, status);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PersonalAccountCloudDataManager notifyProfilePropertyChangeStatus"
                                + "mPersonalAccountUtilInterface");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
    }

    /**
     * @brief method to notify cloud data to AMM.
     */
    private void notifyCloudDataToAmm() {
        TraceLog.entryLog();
        if (mCloudAudioSettingsList != null) {
            mLogUtility.info(MediaServiceLogIds
                    .MEDIA_SRV_PA_CLOUD_DATA_MGR_NOTIFY_AMM, mJsonCouldData.toString());
            if (mMediaSettingsManager != null) {
                for (int i = 0; i < mCloudAudioSettingsList.size(); i++) {
                    String key = mCloudAudioSettingsList.get(i);
                    String settingValue = getValueFromJsonObject(mJsonCouldData, key);
                    if (settingValue != null && !TextUtils.isEmpty(settingValue)) {
                        int value = Integer.parseInt(settingValue);
                        switch (key) {
                            case Constants.SETTINGS_BALANCE:
                                mMediaSettingsManager.requestBalanceValue(value);
                                break;
                            case Constants.SETTINGS_FADE:
                                mMediaSettingsManager.requestFadeValue(value);
                                break;
                            case Constants.SETTINGS_BASS:
                                mMediaSettingsManager.requestBassValue(value);
                                break;
                            case Constants.SETTINGS_TREBLE:
                                mMediaSettingsManager.requestTrebleValue(value);
                                break;
                            case Constants.SETTINGS_MIDDLE:
                                mMediaSettingsManager.requestMidValue(value);
                                break;
                            case Constants.SETTINGS_AUTO_PLAY_KEY:
                                mMediaSettingsManager.setAutoPlaySettings(value);
                                break;
                            case Constants.SETTINGS_SURR_SOUND_KEY:
                                mMediaSettingsManager.setSurroundSoundSettings(value);
                                break;
                            case Constants.SETTINGS_SPEED_ADJ_VOL_KEY:
                                mMediaSettingsManager.setSpeedAdjustedVolumeSettings(value);
                                break;
                            default:
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_CLOUD_DATA_MGR_NOTIFY_AMM_DEFAULT_KEY,
                                        key);
                                break;
                        }
                    } else {
                        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "PersonalAccountCloudDataManager notifyCloudDataToAmm "
                                        + "settingValue");
                    }
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PersonalAccountCloudDataManager notifyCloudDataToAmm "
                                + "mMediaSettingsManager");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check cloud profile data contains changes or not.
     * @return boolean : change status
     */
    private boolean isCloudDataChanged() {
        boolean isChanged = false;
        try {
            if (!mJsonCouldData.get(SETTINGS_BALANCE).equals(getMediaSettingsManager().getMediaSettingsValues()
                    .getBalance()) || !mJsonCouldData.get(SETTINGS_FADE).equals(getMediaSettingsManager()
                    .getMediaSettingsValues().getFade()) || !mJsonCouldData.get(SETTINGS_BASS)
                    .equals(getMediaSettingsManager().getMediaSettingsValues().getBass()) || !mJsonCouldData
                    .get(SETTINGS_MIDDLE).equals(getMediaSettingsManager().getMediaSettingsValues().getMiddle())
                    || !mJsonCouldData.get(SETTINGS_TREBLE).equals(getMediaSettingsManager()
                    .getMediaSettingsValues().getTreble()) || !mJsonCouldData.get(SETTINGS_SURR_SOUND_KEY)
                    .equals(getMediaSettingsManager().getMediaSettingsValues().getSurroundSound())
                    || !mJsonCouldData.get(SETTINGS_SPEED_ADJ_VOL_KEY).equals(getMediaSettingsManager()
                    .getMediaSettingsValues().getSpeedAdjVol()) || !mJsonCouldData.get(SETTINGS_AUTO_PLAY_KEY)
                    .equals(getMediaSettingsManager().getMediaSettingsValues().getAutoPlay())) {
                isChanged = true;
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_CLOUD_DATA_MGR_IS_CLOUD_DATA_CHANGED, isChanged);
        TraceLog.log(Log.WARN, TAG, " isCloudDataChanged : " + isChanged);
        return isChanged;
    }
}