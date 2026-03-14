/**
 * @file PersonalAccountConnectedProfileManager.java
 * @brief Helps to handle the profile data from connected profile and update it to the CAN
 * and update the same to PersonalAccount Db.
 * @copyright COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Shelly K Sunny
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.media.MediaSettingManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount.constant.PersonalAccountSettingConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingsFormatter;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.DisplayModeSetRequestCommand;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;


/**
 * @brief Helps to handle the profile data from connected profile and update it to the CAN and Db.
 */
public class PersonalAccountConnectedProfileManager extends IPersonalAccountConnectedProfileListener.Stub
        implements IPersonalAccountConnectedProfileManager {

    /**
     * Member variable to hold the static instance of PersonalAccountConnectedProfileManager.
     */
    private static final PersonalAccountConnectedProfileManager PERSONAL_ACCOUNT_CONNECTED_PROFILE_MANAGER = new
            PersonalAccountConnectedProfileManager();

    /**
     * Member variable to hold instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold instance of Context
     */
    private Context mContext = null;

    /**
     * Member variable to hold Module Id.
     */
    private String mModuleId = "";

    /**
     * Memeber variable to hold count of settings that has change in cloud profile.
     */
    private int mValidCloudProfileSettingsCount = 0;

    /**
     * Member variable to hold status of settings value change between existing
     * settings and cloud profile settings.
     */
    private boolean mHasChangeInSettingValues = false;

    /**
     * Member variable to hold the status of profile settings data handling.
     */
    private boolean mIsProfileSettingsFromCloudProfile = false;

    /**
     * Member variable to hold the instance on mIPersonalAccountUtilInterface.
     */
    private IPersonalAccountUtilInterface mIPersonalAccountUtilInterface = null;

    /**
     * Instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Member variable to store instance of PersonalAccountManager.
     */
    private PersonalAccountManager mPersonalAccountManager;

    /**
     * Member variable to hold the cloud profile settings value map.
     */
    private HashMap<Integer, Integer> mCloudSettigsMap = new HashMap<>();

    /**
     * Member variable to hold thr profile settings after database updation.
     */
    private HashMap<Integer, Integer> mCloudSettigsAfterDbUpdateMap = new HashMap<>();

    /**
     * Member variable to hold the instance of Timer for connected profile integration waiting time.
     */
    private Timer mCloudProfileTimeoutTimer = new Timer(PersonalAccountSettingConstants.CPA_WAITING_TIME) {
        @Override
        public void onTimerStopped() {
            entryLog();
            notifyOnTimeout();
            exitLog();
        }
    };

    /**
     * @brief Default constructor
     */

    private PersonalAccountConnectedProfileManager() {
        mPersonalAccountManager = PersonalAccountManager.getInstance();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @return PersonalAccountConnectedProfileManager : Instance of PersonalAccountConnectedProfileManager.
     * @brief Method to get static instance of PersonalAccountConnectedProfileManager.
     */

    public static PersonalAccountConnectedProfileManager getInstance() {
        entryLog();
        exitLog();
        return PERSONAL_ACCOUNT_CONNECTED_PROFILE_MANAGER;
    }


    /**
     * @param profilePropertyData : Changed property infomation
     * @throws RemoteException RemoteException
     * @brief Get profile property change from cloud
     */
    @Override
    public void notifyProfilePropertyChangeFromCloud(String profilePropertyData) throws RemoteException {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "notifyProfilePropertyChangeFromCloud recieved " + profilePropertyData);
        parseProfilePropertyData(profilePropertyData);
        exitLog();
    }

    /**
     * @param type profile change status
     * @throws RemoteException RemoteException
     * @brief Get profile change status information from PA
     */
    @Override
    public void notifyProfilePropertyChanges(int type) throws RemoteException {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "notifyProfilePropertyChanges recieved " + type);
        mIsProfileSettingsFromCloudProfile = false;
        if (type == PersonalAccountSettingConstants.CLOUD_ACCOUNT_DATA_LOADED) {
            updateProfileSettings();
        } else {
            clearSettingDataMap();
        }
        exitLog();
    }

    /**
     * @param context context
     * @brief Register connected profile callback.
     */
    @Override
    public void registerCloudProfileDataCallback(Context context) {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "registerCallBackForCloudData recieved ");
        try {
            if (mPersonalAccountManager == null) {
                mPersonalAccountManager = PersonalAccountManager.getInstance();
            }
            if (mPersonalAccountManager.getIPersonalAccountListenerService() != null) {
                mContext = context;
                mPersonalAccountManager.getIPersonalAccountListenerService().registerCallBackForCloudData(this);
                mIPersonalAccountUtilInterface = mPersonalAccountManager
                        .getIPersonalAccountListenerService().registerUtilInterfaces();
            }
        } catch (RemoteException exception) {
            TraceLog.log(Log.INFO, "Connected_Profile",
                    "registerCallBackForCloudData exception" + exception);
        }
        exitLog();
    }

    /**
     * @brief Unregister connected profile callback.
     */
    @Override
    public void unregisterCloudProfileDataCallback() {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "unregisterCloudProfileDataCallback recieved ");
        try {
            if (mPersonalAccountManager == null) {
                mPersonalAccountManager = PersonalAccountManager.getInstance();
            }
            if (mPersonalAccountManager.getIPersonalAccountListenerService() != null) {
                mPersonalAccountManager.getIPersonalAccountListenerService().unregisterCallbackForCloudData(this);
            }
        } catch (RemoteException e) {
            TraceLog.log(Log.INFO, "Connected_Profile",
                    "unregisterCallbackForCloudData exception" + e);
        }
        exitLog();
    }

    /**
     * @param profilePropertyData profilePropertyData
     * @brief Parse the profile info got from connected profile.
     */
    @Override
    public void parseProfilePropertyData(String profilePropertyData) {
        entryLog();
        try {
            JSONObject jsonObject = new JSONObject(profilePropertyData);
            ArrayList<Integer> settingsList = getCloudProfileSettingsList();
            for (int i = 0; i < settingsList.size(); i++) {
                int settingsKey = settingsList.get(i);
                String value = getValueFromJsonObject(jsonObject, String.valueOf(settingsKey));
                if (value != null) {
                    try {
                        boolean isValid = isValidCloudSettingData(settingsKey, Integer.parseInt(value));
                        if (isValid) {
                            mCloudSettigsMap.put(settingsKey, Integer.parseInt(value));
                        }
                    } catch (NumberFormatException e) {
                        TraceLog.log(Log.INFO, "Connected_Profile",
                                "parseProfilePropertyData NumberFormatexception" + e);
                    }
                }
            }
        } catch (JSONException e) {
            TraceLog.log(Log.INFO, "Connected_Profile",
                    "parseProfilePropertyData exception" + e);
        }

        if (mCloudSettigsMap != null && mCloudSettigsMap.size() > 0) {
            if (mIPersonalAccountUtilInterface != null) {
                try {
                    mIPersonalAccountUtilInterface.notifyKeyValueChange(
                            PersonalAccountSettingConstants.MODULE_SYSTEM_SETTINGS_SERVICE, true);
                    updateCanOnCloudProfileLoaded();
                } catch (RemoteException e) {
                    TraceLog.log(Log.INFO, "Connected_Profile",
                            "notifyKeyValueChange exception" + e);
                }
            }
        } else {
            if (mIPersonalAccountUtilInterface != null) {
                try {
                    mIPersonalAccountUtilInterface.notifyKeyValueChange(
                            PersonalAccountSettingConstants.MODULE_SYSTEM_SETTINGS_SERVICE, false);
                } catch (RemoteException e) {
                    TraceLog.log(Log.INFO, "Connected_Profile",
                            "notifyKeyValueChange exception" + e);
                }
            }
        }
        exitLog();
    }

    /**
     * Update the CAN based on validation.
     */
    @Override
    public void updateCanOnCloudProfileLoaded() {
        entryLog();
        int kind;
        for (HashMap.Entry<Integer, Integer> settingEntry : mCloudSettigsMap.entrySet()) {
            kind = settingEntry.getKey();
            int value = settingEntry.getValue();

            if (compareCloudSettingsWithExisting(kind, value)) {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "set status called for kind " + kind + " with value " + value);
                mIsProfileSettingsFromCloudProfile = true;
                mHasChangeInSettingValues = true;
                mValidCloudProfileSettingsCount++;

                switch (kind) {
                    case VsmServiceInterfaceConstants.Kind.LANGUAGE:
                        if (mUtil.isPNetArchitecture()) {
                            SystemSettingManager.getInstance().setStatus(
                                    VsmServiceInterfaceConstants.Kind.LANGUAGE, value);
                        } else {
                            TraceLog.log(Log.WARN, SystemSettingServiceConstant.TAG,
                                    "language " + kind + " request handled by VF");
                        }
                        break;
                    case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON:
                    case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF:
                        SystemSettingManager.getInstance().sendManualDisplayModeData(kind, value);
                        break;
                    case VsmServiceInterfaceConstants.Kind.DISPLAY_MODE:
                        VehicleCpuComManager.getInstance().sendCommand(new
                                DisplayModeSetRequestCommand(value));
                        break;
                    case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:
                    case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:
                        SystemSettingManager.getInstance().sendInteractionStatusRequest(kind, value);
                        break;
                    case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
                    case VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER:
                        if (mUtil.isPNetArchitecture()) {
                            SystemSettingManager.getInstance().setStatus(kind, value);
                        } else {
                            TraceLog.log(Log.WARN, SystemSettingServiceConstant.TAG,
                                    "kind (" + kind + ") request handled by VF");
                        }
                        break;
                    case VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP:
                    case VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS:
                    case VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS:
                    case VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE:
                    case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                        SystemSettingManager.getInstance().setStatus(kind, value);
                        break;
                    default:
                        break;
                }
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "set status not called for kind " + kind + " with value " + value);
            }
        }
        if (!mHasChangeInSettingValues) {
            if (mCloudSettigsAfterDbUpdateMap.size() == 0) {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "No settings to be updated");
                checkCloudProfileDatabaseUpdateStatus();
            }
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "Cloud Profile Timer started");
            mCloudProfileTimeoutTimer.start();
        }
        exitLog();
    }

    /**
     * @param settingId    Kind info
     * @param settingValue changed value
     * @brief Notify the database change happen for changed settings.
     */
    @Override
    public void notifySettingValueDatabaseUpdate(int settingId, int settingValue) {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "notifySettingValueDatabaseUpdate recieved for kind" + settingId);
        mCloudSettigsAfterDbUpdateMap.put(settingId, settingValue);
        checkCloudProfileDatabaseUpdateStatus();
        exitLog();
    }

    /**
     * @brief Update HMI after PA callback
     */
    @Override
    public void updateProfileSettings() {
        entryLog();
        final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
        int kind;
        if (mCloudSettigsAfterDbUpdateMap.size() != 0) {
            for (HashMap.Entry<Integer, Integer> settingEntry : mCloudSettigsAfterDbUpdateMap.entrySet()) {
                kind = settingEntry.getKey();
                Cursor cursor = mContext.getContentResolver().query(contentUri, null, null,
                        new String[]{settingEntry.getKey().toString()}, null);
                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        do {
                            int value;
                            try {
                                value = Integer.parseInt(cursor.getString(cursor.getColumnIndex(
                                        PersonalAccountListenerConstants.COLUMN_DATA_VALUE)));
                                if (kind == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
                                    if (SystemSettingManager.getInstance().changeLocaleDtHdcc(value)) {
                                        SystemSettingManager.getInstance().getPropertyValueMap().put(kind, value);
                                        SystemSettingManager.getInstance().notifyStatus(kind, value);
                                    }
                                } else if (kind == VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER) {
                                    SystemSettingManager.getInstance()
                                            .notifyStatus(VsmServiceInterfaceConstants
                                                    .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER, value);
                                    SystemSettingManager.getInstance()
                                            .notifyStatus(VsmServiceInterfaceConstants
                                                    .Kind.DISPLAY_PHONE_REPETITION, value);
                                    SystemSettingManager.getInstance().getPropertyValueMap()
                                            .put(VsmServiceInterfaceConstants
                                                    .Kind.DISPLAY_PHONE_REPETITION, value);
                                    SystemSettingManager.getInstance().getPropertyValueMap()
                                            .put(kind, value);
                                    mPersonalAccountManager
                                            .insertDataIntoDb(VsmServiceInterfaceConstants
                                                            .Kind.DISPLAY_PHONE_REPETITION, value);
                                } else if (kind == VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24) {
                                    SystemSettingManager.getInstance().notifyStatus(kind, value);
                                    SystemSettingManager.getInstance().getPropertyValueMap().put(kind, value);

                                } else {
                                    SystemSettingManager.getInstance().getPropertyValueMap().put(kind, value);
                                    SystemSettingManager.getInstance().notifyStatus(kind, value);
                                }
                            } catch (NullPointerException e) {
                                mLoggerInstance.info(SystemSettingServiceLogId.SYS_PA_TIME_FORMAT_EXCEPTION);
                            }
                        } while (cursor.moveToNext());
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .SYS_PROFILE_NOT_EXPECTED_VALUE, kind);
                    }
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_PROFILE_CURSOR_NULL, kind);
                }
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
        clearSettingDataMap();
        exitLog();
    }

    /**
     * @return : Is ProfileSettings From CloudProfile
     * @brief Check if profile change happen by personal account.
     */
    @Override
    public boolean isFromPersonalAccountCloudProfile() {
        entryLog();
        exitLog();
        return mIsProfileSettingsFromCloudProfile;
    }

    /**
     * @brief Method is used to check cloud profile database update status.
     */
    private void checkCloudProfileDatabaseUpdateStatus() {
        entryLog();
        if (mHasChangeInSettingValues) {
            if (mCloudSettigsAfterDbUpdateMap.size() == mValidCloudProfileSettingsCount) {
                if (mIPersonalAccountUtilInterface != null) {
                    try {
                        mIsProfileSettingsFromCloudProfile = false;
                        mHasChangeInSettingValues = false;
                        if (mCloudProfileTimeoutTimer != null && mCloudProfileTimeoutTimer.isRunning()) {
                            mCloudProfileTimeoutTimer.stop();
                        }
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "notifyProfilePropertyChangeStatus called with success");
                        mIPersonalAccountUtilInterface.notifyProfilePropertyChangeStatus(
                                PersonalAccountSettingConstants.MODULE_SYSTEM_SETTINGS_SERVICE,
                                PersonalAccountSettingConstants.CLOUD_PROFILE_UPDATE_SUCCESS);
                    } catch (RemoteException e) {
                        TraceLog.log(Log.INFO, "Connected_Profile",
                                "notifyProfilePropertyChangeStatus exception" + e);
                    }
                }
            }
        } else {
            if (mIPersonalAccountUtilInterface != null) {
                try {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "notifyProfilePropertyChangeStatus called with no change");
                    mIPersonalAccountUtilInterface.notifyProfilePropertyChangeStatus(
                            PersonalAccountSettingConstants.MODULE_SYSTEM_SETTINGS_SERVICE,
                            PersonalAccountSettingConstants.CLOUD_PROFILE_NO_CHANGE);
                } catch (RemoteException e) {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "notifyProfilePropertyChangeStatus exception" + e);
                }
            }
        }
        exitLog();
    }

    /**
     * @brief : Notify the PA when timeout occurred while connected profile integration.
     */
    private void notifyOnTimeout() {
        entryLog();
        if (mHasChangeInSettingValues) {
            if (mCloudSettigsAfterDbUpdateMap.size() != 0) {
                if (mIPersonalAccountUtilInterface != null) {
                    try {
                        mIsProfileSettingsFromCloudProfile = false;
                        mHasChangeInSettingValues = false;
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "notifyProfilePropertyChangeStatus called with success from timer");
                        mIPersonalAccountUtilInterface.notifyProfilePropertyChangeStatus(
                                PersonalAccountSettingConstants.MODULE_SYSTEM_SETTINGS_SERVICE,
                                PersonalAccountSettingConstants.CLOUD_PROFILE_UPDATE_SUCCESS);
                    } catch (RemoteException e) {
                        TraceLog.log(Log.INFO, "Connected_Profile",
                                "notifyProfilePropertyChangeStatus exception" + e);
                    }
                }
            } else {
                try {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "notifyProfilePropertyChangeStatus called with no change from timer");
                    mIPersonalAccountUtilInterface.notifyProfilePropertyChangeStatus(
                            PersonalAccountSettingConstants.MODULE_SYSTEM_SETTINGS_SERVICE,
                            PersonalAccountSettingConstants.CLOUD_PROFILE_NO_CHANGE);
                } catch (RemoteException e) {
                    TraceLog.log(Log.INFO, "Connected_Profile",
                            "notifyProfilePropertyChangeStatus exception" + e);
                }
            }
        }
        exitLog();
    }

    /**
     * @param settingId    : Settings Kind.
     * @param settingValue : Settings value.
     * @return Setting value similar or not.
     * @brief Method is used to compare values with existing settings value.
     */
    private boolean compareCloudSettingsWithExisting(int settingId, int settingValue) {
        entryLog();
        boolean hasChange = false;
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "existing value check for kind" + settingId
                        + " value " + settingValue
                        + "existing value "
                        + SystemSettingManager.getInstance().getPropertyValueMap().get(settingId));
        if (SystemSettingManager.getInstance().getPropertyValueMap().get(settingId) != settingValue) {
            hasChange = true;
        }
        exitLog();
        return hasChange;
    }

    /**
     * @param JSONObject : Json object
     * @param String     : key
     * @return String : value of kind
     * @brief Mthod is used to get the  value of key from json.
     */
    private String getValueFromJsonObject(JSONObject jsonObject, String key) {
        String value;
        if (jsonObject.isNull(key)) {
            value = null;
        } else {
            value = jsonObject.optString(key, null);
        }
        return value;
    }

    /**
     * @return ArrayList: ArrayList of the settings that
     * @brief Method is used to get Cloud settings list
     */
    private ArrayList<Integer> getCloudProfileSettingsList() {
        entryLog();
        ArrayList<Integer> cloudProfileSettingsList = new ArrayList<>();
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.LANGUAGE);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.DISPLAY_MODE);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER);
        exitLog();
        return cloudProfileSettingsList;
    }

    /**
     * @param kind  : Settings item.
     * @param value : Settings value.
     * @return : return settings value valid or not.
     * @brief Method is used to get validate data recieved from Cloud settings list.
     */
    private boolean isValidCloudSettingData(int kind, int value) {
        boolean isValid = false;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF:
                if (value != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF) {
                    isValid = true;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.DISPLAY_MODE:
            case VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP:
            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
            case VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER:
                if (value != VsmServiceInterfaceConstants.INVALID_VALUE) {
                    isValid = true;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:
            case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:
                if (!MediaSettingManager.getInstance()
                        .isOptionAvailable(kind)
                        && value != VsmServiceInterfaceConstants.INVALID_VALUE) {
                    isValid = true;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE:
                if ((SystemSettingsFormatter.getInstance().isFeatureAvailable(kind)
                        || (mUtil.isPNetArchitecture())
                        || (mUtil.isDT25()))
                        && value != VsmServiceInterfaceConstants.INVALID_VALUE) {
                    isValid = true;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(kind)
                        && value != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF) {
                    isValid = true;
                }
                break;
            default:
                break;
        }
        return isValid;
    }

    /**
     * @brief : Clear hashmap after receiving status notification from PA.
     */
    private void clearSettingDataMap() {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "clearSettingsDataMap" + mValidCloudProfileSettingsCount);
        mCloudSettigsAfterDbUpdateMap.clear();
        mCloudSettigsMap.clear();
        mValidCloudProfileSettingsCount = 0;
        exitLog();
    }
}
