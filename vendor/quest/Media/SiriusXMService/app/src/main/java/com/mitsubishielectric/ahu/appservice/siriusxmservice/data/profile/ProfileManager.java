/**
 * @file       ProfileManager.java
 * @brief      This class is for Personal Account Manager interaction.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abdul Haleem A
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DEFAULT_PROFILE_NAME;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.IS_DEFAULT_PRESET;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.CONNECTED_PROFILE_PRESET_KEY;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.database.Cursor;
import android.net.Uri;
import android.os.IBinder;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Preset;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.DisplayUtils;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.platform.clientinfo.ClientInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @brief This is Siriusxm Personal Account Manager class which
 *        interact with Personal Account.
 */
public class ProfileManager {

    /**
     * Constant to keep content provider tag.
     */
    private static final String CONTENT_PROVIDER_TAG = "content://";

    /**
     * Constant to indicate key for stationidinfo object to store in personal account.
     */
    private static final String RADIO_KEY_STATION_ID_INFO_OBJ = "stationidinfo";

    /**
     * Constant to indicate key for preset list to store in personal account.
     */
    private static final String KEY_PRESET_LIST = "preset_list";

    /**
     * Constant to indicate key for StationIdInfo band to store in personal account.
     */
    private static final String RADIO_KEY_STATION_ID_BAND = "station_id_band";

    /**
     * Member variable to store default preset false value.
     */
    private static final String DEFAULT_PRESET_FALSE = "false";

    /**
     * Member variable to store default preset true value.
     */
    private static final String DEFAULT_PRESET_TRUE = "true";

    /**
     * Constant to indicate personal account update no change.
     */
    private static final int ACCOUNT_NO_CHANGE = 1;

    /**
     * Constant to indicate personal account update success.
     */
    private static final int ACCOUNT_UPDATE_SUCCESS = 2;

    /**
     * Constant to store string variable used to log when parse JSON string.
     */
    private static final String PROFILE_MANAGER_LOG_STRING_PARSE_JSON_STRING = "json string : ";

    /**
     * Constant for logging json exception
     */
    private static final String JSON_EXCEPTION = "JSONException:";

    /**
     * Member variable to store profile name.
     */
    private int mProfilePreferenceStatus;

    /**
     * Member variable to store cloud update.
     */
    private boolean mIsCloudDataUpdated = false;

    /**
     * Variable to represent application ccontext.
     */
    private Context mContext;

    /**
     * Instance of RadioServiceManager.
     */
    private SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    private SiriusxmNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of array list for the preset list.
     */
    private ArrayList<PresetList> mPresetArrayList;

    /**
     * Member variable to store default list from emma.
     */
    private ArrayList<SiriusxmPresetInfo> mDefaultPresetList;

    /**
     * Member variable for keeping the instance of IPersonalAccountListenerService class.
     */
    private IPersonalAccountListenerService mPersonalAccountListenerService;

    /**
     * Member variable for keeping the instance of IPersonalAccountUtilInterface class.
     */
    private IPersonalAccountUtilInterface mPersonalAccountUtilInterface;

    /**
     * Member variable for keeping the instance of IPersonalAccountVehicleInterface class.
     */
    private IPersonalAccountVehicleInterface mPersonalAccountVehicleInterface;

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
     * Member variable which set true when profile delete operation is performing.
     * Usage for clear personal data only.
     */
    private AtomicBoolean mIsDeleting = new AtomicBoolean();

    /**
     * Member variable which is used to run task of profile switch.
     * Usage if deleting is going on the profile switch runnable will be assigned.
     * So that after deleting is complete check this variable is not null to execute the task.
     */
    private Runnable mProfileSwitchRunnable;

    /**
     * Member variable which is set when delete profile or userdata reset is triggered.
     * Usage, if this variable is set then for profile switch the factory reset api will be used.
     * Otherwise normal account switch using client info will be used.
     */
    private int mAccountIdToDelete = SiriusxmConstants.INVALID_VALUE;

    /**
     * @brief Constructor for ProfileManager class.
     * @param context : Application context.
     */
    public ProfileManager(Context context) {
        TraceLog.entryLog();
        mSiriusxmServiceManager = SiriusxmServiceManager.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mContext = context;
        mSourceNotifications = SiriusxmServiceManager.getInstance()
                .getSiriusxmNotifications();
        mSourceNotifications.onPresetChanged(SiriusxmConstants.INDEX, null);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store default values of presets to personal account.
     */
    public void storeDefaultValuestoPersonalAccount() {
        TraceLog.entryLog();
        // Store data to personal account.
        String defaultJson = null;
        try {
            if (mPresetArrayList != null) {
                defaultJson = createDefaultPresetJsonData(mPresetArrayList);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "preset list Json: "
                        + defaultJson);
            } else {
                mPresetArrayList = new ArrayList<>();
                // List update with default value.
                for (int presetIndex = SiriusxmConstants.PRESET_START_INDEX;
                     presetIndex < DisplayUtils.getTotalPresetCount(mContext); presetIndex++) {
                    // List to update.
                    PresetList presetList = new PresetList();
                    presetList.setPresetIndex(presetIndex + SiriusxmConstants.PRESET_INDEX_ADDITION_FACTOR);
                    presetList.setSourceType(SiriusxmConstants.INVALID_VALUE);
                    // Radio
                    presetList.setBand(SiriusxmConstants.INVALID_VALUE);
                    presetList.setFrequency(SiriusxmConstants.INVALID_VALUE);
                    StationIdInfo stationIdInfo = new StationIdInfo();
                    stationIdInfo.setBand(SiriusxmConstants.INVALID_VALUE);
                    stationIdInfo.setPhysicalidtype(SiriusxmConstants.INVALID_VALUE);
                    stationIdInfo.setPhysicalid(SiriusxmConstants.INVALID_VALUE);
                    stationIdInfo.setLogicalidtype(SiriusxmConstants.INVALID_VALUE);
                    stationIdInfo.setLogicalid(SiriusxmConstants.INVALID_VALUE);
                    presetList.setId(stationIdInfo);
                    presetList.setPresetKey(SiriusxmConstants.INVALID_VALUE);
                    SiriusxmChannelContent channelContent = new SiriusxmChannelContent();
                    channelContent.setChannelName("");
                    channelContent.setChannelLogo("");
                    channelContent.setWSID(SiriusxmConstants.INVALID_VALUE);
                    channelContent.setHomeTeamId(SiriusxmConstants.INVALID_VALUE);
                    channelContent.setHomeTeamLeague(SiriusxmConstants.INVALID_VALUE);
                    channelContent.setHomeTeamKey("");
                    channelContent.setContentType(SiriusxmConstants.INVALID_VALUE);
                    channelContent.setChannelNum(SiriusxmConstants.INVALID_VALUE);
                    channelContent.setChannelAvailability(false);
                    presetList.setBroadcastId(SiriusxmConstants.INVALID_VALUE);
                    mPresetArrayList.add(presetList);
                }
                defaultJson = createDefaultPresetJsonData(mPresetArrayList);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "default Json: "
                        + defaultJson);
            }
        } catch (JSONException e) {
            TraceLog.exceptionLog("Nullcase:JSONException: ", e);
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
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "bRet " + bRet);

        if (bRet) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Personal account bind success");
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Personal account bind fail");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set default preset list to personal account service.
     * @param defaultPresetList : List of type SiriusxmPresetInfo.
     * @param acntId : Account id received while fetching preset from EMMA.
     */
    public void setDefaultPresetList(List<SiriusxmPresetInfo> defaultPresetList, int acntId) {
        mDefaultPresetList = new ArrayList<>(defaultPresetList);
        loadPresetData(acntId);
    }

    /**
     * @brief This method is used to load the preset data.
     * @param acntId : Account id received while fetching preset from EMMA.
     */
    private void loadPresetData(int acntId) {
        String presetDataList = getPresetData();
        if (mDefaultPresetList != null && presetDataList != null) {
            List<PresetList> parsePresetList = new ArrayList<>();
            try {
                parsePresetList = parseMixedPresetJsonData(presetDataList);
            } catch (JSONException e) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "loadPresetData_JSONException is : " + e);
            }
            if (mDefaultPresetList != null) {
                setPresetData(parsePresetList);
            }
            try {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "profile manager preset size"
                        + parsePresetList.size());
                String jsonString = createMixedPresetJsonData(parsePresetList);

                boolean valetMode = SiriusxmCommonInfo.getInstance().getValetMode();
                mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, "Saved Account id : "
                        + acntId + "valet mode" + valetMode);
                if (valetMode || (acntId == getAccountId())) {
                    savePresetData(jsonString, acntId);
                } else {
                    mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, "Account id is different");
                }
            } catch (JSONException e) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "createMixedPresetJsonData exception" + e);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "loadPresetData : Preset list is empty");
        }
    }

    /**
     * @brief This method is used to set the preset data.
     * @param parsePresetList : List of presets.
     */
    private void setPresetData(List<PresetList> parsePresetList) {
        for (int index = SiriusxmConstants.ZERO_VALUE; index < mDefaultPresetList.size(); index++) {
            int presetIndex = mDefaultPresetList.get(index).getPresetIndex();
            if (presetIndex <= parsePresetList.size()
                    && parsePresetList.get(presetIndex - SiriusxmConstants.ONE_VALUE) != null) {
                parsePresetList.set(presetIndex - SiriusxmConstants.ONE_VALUE,
                        convertToPreset(mDefaultPresetList.get(index)));
            }
        }
    }

    /**
     * @brief  This method is used to convert Sirius-xm preset info object to radio preset info.
     * @param  info : Sirius-xm preset info object.
     * @return PresetInfo : Radio preset info.
     */
    private PresetList convertToPreset(SiriusxmPresetInfo info) {
        TraceLog.entryLog();
        SiriusxmChannelContent channelContent = new SiriusxmChannelContent();
        PresetList presetInfo = new PresetList();
        if (info != null) {
            presetInfo.setPresetIndex(info.getPresetIndex());
            presetInfo.setBand(info.getBand());
            presetInfo.setFrequency(info.getFrequency());
            presetInfo.setBroadcastId(info.getBroadcastId());
            presetInfo.setGenreName(info.getGenreName());
            presetInfo.setIcon(info.getIcon());
            presetInfo.setStationName(info.getStationName());
            presetInfo.setPresetKey(info.getPresetKey());
            StationIdInfo stationIdInfo = new StationIdInfo();
            stationIdInfo.setBand(info.getBand());
            if (info.getId() != null) {
                stationIdInfo.setPhysicalidtype(info.getId().getPhysicalidtype());
                stationIdInfo.setLogicalid(info.getId().getLogicalid());
                stationIdInfo.setBand(info.getId().getBand());
                stationIdInfo.setLogicalidtype(info.getId().getLogicalidtype());
                stationIdInfo.setPhysicalidtype(info.getId().getLogicalidtype());
            }
            presetInfo.setId(stationIdInfo);
            SiriusxmChannelContent siriusxmChannelContent = info.getChannelContent();
            if (siriusxmChannelContent != null) {
                if (siriusxmChannelContent.getContentType() == SiriusxmConstants.ChannelType.SPORTS) {
                    channelContent.setChannelName(siriusxmChannelContent.getHomeTeamAbvn());
                    channelContent.setChannelLogo(siriusxmChannelContent.getHomeTeamLogo());
                    channelContent.setHomeTeamId(siriusxmChannelContent.getHomeTeamId());
                    channelContent.setHomeTeamLeague(siriusxmChannelContent.getHomeTeamLeague());
                    channelContent.setHomeTeamKey(siriusxmChannelContent.getHomeTeamKey());
                } else {
                    channelContent.setChannelLogo(siriusxmChannelContent.getChannelLogo());
                    channelContent.setChannelName(siriusxmChannelContent.getChannelName());
                }
                channelContent.setWSID(siriusxmChannelContent.getWSID());
                channelContent.setChannelAvailability(siriusxmChannelContent.getChannelAvailability());
                channelContent.setContentType(siriusxmChannelContent.getContentType());
                channelContent.setChannelNum(siriusxmChannelContent.getChannelNum());
                channelContent.setIsMature(siriusxmChannelContent.isMature());
                presetInfo.setChannelContent(channelContent);
            }
            presetInfo.setSourceType(info.getSourceType());
        }
        TraceLog.exitLog();
        return presetInfo;
    }

    /**
     * @brief  Method to parse sirius-xm channel content.
     * @param  channelContent : Object of sirius-xm channel content.
     * @return JSONObject : Parsed json object.
     */
    private JSONObject parseSiriusxmContent(SiriusxmChannelContent channelContent) throws JSONException {
        JSONObject jsonChannelContent = new JSONObject();
        if (channelContent != null) {
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_NAME, channelContent.getChannelName());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_LOGO, channelContent.getChannelNum());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_NUMBER, channelContent.getChannelNum());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_WSID, channelContent.getWSID());
            jsonChannelContent.put(SiriusxmConstants.SXM_TEAM_ID, channelContent.getHomeTeamId());
            jsonChannelContent.put(SiriusxmConstants.SXM_LEAGUE_ID, channelContent.getHomeTeamLeague());
            jsonChannelContent.put(SiriusxmConstants.SXM_TEAM_KEY, channelContent.getHomeTeamKey());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_CONTENT_TYPE, channelContent.getContentType());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_IS_MATURE, channelContent.isMature());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_AVAILABILITY, channelContent
                        .getChannelAvailability());
        }
        return jsonChannelContent;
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
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onServiceConnected");

            mPersonalAccountListenerService = IPersonalAccountListenerService.Stub.asInterface(service);
            try {
                mPersonalAccountVehicleInterface = mPersonalAccountListenerService.registerVehicleInterface();
                mPersonalAccountUtilInterface = mPersonalAccountListenerService.registerUtilInterfaces();
                mPersonalAccountListenerService
                        .registerCallBackForCloudData(mPersonalAccountConnectedProfileListener);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "account util instance "
                        + mPersonalAccountUtilInterface.toString());
                updateProfileNameAndPreference();
                mPersonalAccountListenerService.registerCallBack(mIPersonalAccountListenerClass);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Service Connected_JSONException: ", e);
            }
        }

        /**
         * @brief Method to indicate personal account service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            try {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onServiceDisconnected");
                mPersonalAccountListenerService.unregisterCallback(mIPersonalAccountListenerClass);
                mPersonalAccountListenerService
                        .unregisterCallbackForCloudData(mPersonalAccountConnectedProfileListener);
                mPersonalAccountListenerService = null;
                mPersonalAccountVehicleInterface = null;
                mPersonalAccountUtilInterface = null;
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Service disconnected_JSONException: ", e);
            }
        }
    }

    /**
     * @brief Method to update profile name.
     */
    private void updateProfileNameAndPreference() {
        try {
            TraceLog.log(Log.INFO, SiriusxmConstants.PROFILE_TAG,
                    "update profile mPersonalAccountListenerService instance : "
                            + mPersonalAccountListenerService.toString());
            if (mPersonalAccountVehicleInterface != null) {
                String accountId = DEFAULT_PROFILE_NAME;
                if (mPersonalAccountUtilInterface != null) {
                    accountId += mPersonalAccountUtilInterface.getActiveAccountId();
                    mProfilePreferenceStatus = mPersonalAccountUtilInterface.getProfilePreferenceStatus();
                    String message = "accountId: " + accountId + ",preference: " + mProfilePreferenceStatus;
                    TraceLog.log(Log.INFO, SiriusxmConstants.PROFILE_TAG, message);
                    mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_NAME_PREFERENCE, message);
                }
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Profile name_JSONException: ", e);
        }
    }

    /**
     * @brief Method to get account id.
     * @return accountId : Account ID.
     */
    public int getAccountId() {
        int accountId = SiriusxmConstants.INVALID_VALUE;
        try {
            if (mPersonalAccountUtilInterface != null) {
                accountId = mPersonalAccountUtilInterface.getActiveAccountId();
                mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_NAME_PREFERENCE, "Account id : " + accountId);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Profile name_JSONException: ", e);
        }
        return accountId;
    }

    /**
     * @brief  Method to get personal account initialised status.
     * @return boolean : Initialisation status of personal account.
     */
    private boolean isPersonalAccountInitialised() {
        boolean initialised = false;
        try {
            if (mPersonalAccountListenerService != null) {
                initialised = mPersonalAccountListenerService.isPersonalAccountInitialised();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Profile name_JSONException: ", e);
        }
        return initialised;
    }

    /**
     * @brief This method is called when a listener profile is loaded.
     */
    public void onAccountLoaded() {
        String isPresetDefault = getIsPresetDefault();
        String onAccountLoaded = "onAccountLoaded|isPresetDefault:" + isPresetDefault;
        mLogUtility.info(SiriusServiceLogIds.ON_PERSONAL_ACCOUNT_CHANGED, onAccountLoaded);
        if (isPresetDefault != null) {
            setDefaultPreset(isPresetDefault);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "onAccountLoaded() : getIsPresetDefault value is null");
        }
    }

    /**
     * @brief Method to handle notification from personal account to indicate change in personal account.
     */
    class IPersonalAccountListenerClass extends IPersonalAccountListener.Stub {

        /**
         * @brief  Call back to notify Personal account change.
         * @param  updateStatus : Variable to indicate the status of update.
         * @throws RemoteException : remote exception.
         */
        @Override
        public void notifyPersonalAccountChange(int updateStatus) throws RemoteException {
            TraceLog.entryLog();
            activateOrDeactivateValet(updateStatus);
            int accountId = getAccountId();
            int savedAccountId = SiriusxmCommonInfo.getInstance().getAccountId();
            if (!SiriusxmCommonInfo.getInstance().getValetMode()) {
                SiriusxmCommonInfo.getInstance().setPreviousAccountId(savedAccountId);
            }
            updateProfileNameAndPreference();
            String logMessage = String.format(Locale.ENGLISH,
                    "PAChange:%d,Emma:%s,accId:%d,savedAccId:%d,ToDelete:%d", updateStatus,
                    (SiriusxmConstants.ServiceState.READY == SiriusxmCommonInfo.getInstance().getCurrentState()
                            ? "ready" : "not ready"), accountId, savedAccountId, mAccountIdToDelete);
            mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, logMessage);
            if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_SWITCHING) {
                // Save new account id here.
                SiriusxmCommonInfo.getInstance().setAccountId(accountId);
            }
            if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED
                    || updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED) {
                // Save new account id here.
                SiriusxmCommonInfo.getInstance().setAccountId(accountId);
                boolean profileDataState = false;
                if (SiriusxmCommonInfo.getInstance().isOnAppStop() == false) {
                    mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT,
                            "SiriusxmCommonInfo.getInstance().isOnAppStop()");
                    profileDataState = checkProfileData();
                    mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT,
                            "SiriusxmCommonInfo.getInstance().isOnAppStop()" + profileDataState);
                }
                if (profileDataState || SiriusxmCommonInfo.getInstance().getAppStartStatus()) {
                    mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT,
                            "notifyPersonalAccountChange : profile loaded true");
                    onPersonalAccountLoaded(accountId);
                    SiriusxmCommonInfo.getInstance().setAppStartStatus(false);
                } else {
                    // Fix for CACDF-167024
                    mSiriusxmServiceManager.getSiriusPresetList();
                    mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT,
                            "Preset fetched when loaded");
                }
            }
            if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED) {
                mSourceNotifications.onPresetChanged(SiriusxmConstants.INDEX, null);
            }
            // Restore settings to default
            if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET) {
                saveOemId(null);
                SiriusxmServiceManager.getInstance().tuneChannel(SiriusxmConstants.INDEX_ONE, false);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called to check the switch profile status.
         * @return status : Status to switch profile.
         */
        private boolean checkProfileData() {
            TraceLog.entryLog();
            String oemId = getOemId();
            String oemIdEmma = ClientInfo.INSTANCE.oemid();
            boolean status = false;
            if (TextUtils.isEmpty(oemId) || oemId == null) {
                mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT,
                        "checkProfileData() : profile creation");
                SiriusxmCommonInfo.getInstance().setProfileCreated(true);
                status = true;
            } else if ((!oemId.equals(oemIdEmma))) {
                status = true;
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "checkProfileData : invalid oem id case");
            }
            String logMessage = String.format(Locale.ENGLISH,
                    "oemId:%s,oemIdEmma:%s,status:%b", oemId, oemIdEmma, status);
            mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, "checkProfileData:" + logMessage);
            TraceLog.exitLog();
            return status;
        }

        /**
         * @brief This method is called when profile switch or create is called.
         * @param accountId : Account id of the profile to switch or create.
         */
        private void onPersonalAccountLoaded(int accountId) {
            SiriusxmCommonInfo.getInstance().setPreviousPresetInfo(new ArrayList<>());
            Preset.clearPreset(); // To clear vehicle info preset in emma pal.
            if (SiriusxmCommonInfo.getInstance().getValetMode()) {
                setIsPresetDefault(true);
                SiriusxmCommonInfo.getInstance().setPresetIsDefault(SxmConstants.DefaultPreset.TRUE);
                SiriusxmServiceManager.getInstance().getSiriusxmPreset();
            } else {
                loadCurrentProfile();
                mLogUtility.info(SiriusServiceLogIds.ON_PERSONAL_ACCOUNT_CHANGED, "Profile changed and preset fetched");
            }
            mLogUtility.info(SiriusServiceLogIds.ON_PERSONAL_ACCOUNT_CHANGED, "onPersonalAccountLoaded " + accountId);
        }

        /**
         * @brief Method to set the valet mode status
         * @param updateStatus : Status of the valet mode.
         */
        private void activateOrDeactivateValet(int updateStatus) {
            if (updateStatus == PersonalAccountListenerConstants.OperationStatus.VALET_MODE_ACTIVATED) {
                SiriusxmCommonInfo.getInstance().setValetMode(true);
            } else if (updateStatus == PersonalAccountListenerConstants.OperationStatus.VALET_MODE_DEACTIVATED) {
                SiriusxmCommonInfo.getInstance().setValetMode(false);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Else case");
            }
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
        public void notifyProfilePropertyChangeFromCloud(String profilePropertyData) throws RemoteException {
            if (profilePropertyData != null) {
                validateProfilePropertyChangeFromCloud(profilePropertyData);
            } else {
                mPersonalAccountUtilInterface.notifyKeyValueChange(SiriusxmConstants
                        .PA_MODULE_ID_SIRIUSXM, false);
                List<PresetList> presetList = getOriginalPresetData();
                storeCurrentPresetData(presetList);
                mLogUtility.info(SiriusServiceLogIds.PROFILE_PROPERTY_CHANGE, "Data is null");
            }
        }

        /**
         * @brief This method is used to Notify other modules for fetch latest data from database
         * @param type : type = CLOUD_ACCOUNT_DATA_LOADED(21)
         */
        @Override
        public void notifyProfilePropertyChanges(int type) {
            mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_TYPE, type);
            if (type == SiriusxmConstants.CLOUD_ACCOUNT_DATA_LOADED) {
                // Fetch the presets from personal account and update to EMMA.
                mSiriusxmServiceManager.updateCloudPreset();
            } else {
                mLogUtility.info(SiriusServiceLogIds.PROFILE_PROPERTY_CHANGE, "Unhandled property");
            }
        }
    }

    /**
     * @brief Method to validate data received from cloud.
     * @param profilePropertyData : data from cloud.
     */
    private void validateProfilePropertyChangeFromCloud(String profilePropertyData) throws RemoteException {
        ArrayList<PresetList> presetListArrayList = new ArrayList<>();
        List<PresetList> presetList = getOriginalPresetData();
        if (profilePropertyData != null) {
            boolean hasCloudKey = false;
            try {
                JSONObject jsonObject = new JSONObject(profilePropertyData);
                if (jsonObject.has(CONNECTED_PROFILE_PRESET_KEY)) {
                    hasCloudKey = true;
                    mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_PRESET_KEY_PRESENCE_TRUE);
                    mPersonalAccountUtilInterface.notifyKeyValueChange(SiriusxmConstants
                            .PA_MODULE_ID_SIRIUSXM, true);
                    String strPresetData = jsonObject.getString(SiriusxmConstants.CONNECTED_PROFILE_PRESET_KEY);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "strPresetData After: " + strPresetData);
                    JSONObject keyObject = new JSONObject(strPresetData);
                    if (keyObject.has(SiriusxmConstants.R1L_PRESET_KEY)) {
                        // Get the object with id "preset_data".
                        // Store the object as an array.
                        JSONObject presetListJson = keyObject.getJSONObject(SiriusxmConstants.R1L_PRESET_KEY);
                        if (presetListJson.has(KEY_PRESET_LIST)) {
                            JSONArray jArray = presetListJson.getJSONArray(KEY_PRESET_LIST);
                            if (presetList != null && !presetList.isEmpty()) {
                                for (int presetIndex = SiriusxmConstants.PRESET_START_INDEX; presetIndex
                                        < presetList.size(); presetIndex++) {
                                    // Handles list size if length of preset list is
                                    // small or larger than current market preset size.
                                    if (presetIndex < jArray.length()) {
                                        JSONObject baseObj = jArray.getJSONObject(presetIndex);
                                        presetListArrayList.add(parseJsonToPresetList(baseObj, presetList));
                                    } else {
                                        presetListArrayList.add(presetList.get(presetIndex));
                                        mIsCloudDataUpdated = true;
                                    }
                                }
                                //Store data to personal account.
                                String presetData = createMixedPresetJsonData(presetListArrayList);
                                savePresetData(presetData, SiriusxmCommonInfo.getInstance().getAccountId());
                                mLogUtility.info(SiriusServiceLogIds.IS_UPDATED_FROM_CLOUD, mIsCloudDataUpdated);
                                if (mIsCloudDataUpdated) {
                                    mPersonalAccountUtilInterface
                                            .notifyProfilePropertyChangeStatus(SiriusxmConstants
                                                    .PA_MODULE_ID_SIRIUSXM, ACCOUNT_UPDATE_SUCCESS);
                                    mIsCloudDataUpdated = false;
                                } else {
                                    mPersonalAccountUtilInterface
                                            .notifyProfilePropertyChangeStatus(SiriusxmConstants
                                                    .PA_MODULE_ID_SIRIUSXM, ACCOUNT_NO_CHANGE);
                                }
                            } else {
                                mPersonalAccountUtilInterface
                                        .notifyProfilePropertyChangeStatus(SiriusxmConstants
                                                .PA_MODULE_ID_SIRIUSXM, ACCOUNT_NO_CHANGE);
                                mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_CLOUD_DATA,
                                        "mParsePresetList null or empty");
                            }
                        } else {
                            mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_CLOUD_DATA, KEY_PRESET_LIST);
                            // Save previous data to PA service.
                            storeCurrentPresetData(presetList);
                            mPersonalAccountUtilInterface
                                    .notifyProfilePropertyChangeStatus(SiriusxmConstants
                                            .PA_MODULE_ID_SIRIUSXM, ACCOUNT_NO_CHANGE);
                        }
                    } else {
                        mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_CLOUD_DATA, SiriusxmConstants
                                .R1L_PRESET_KEY);
                        // Save previous data to PA service.
                        storeCurrentPresetData(presetList);
                        mPersonalAccountUtilInterface
                                .notifyProfilePropertyChangeStatus(SiriusxmConstants
                                        .PA_MODULE_ID_SIRIUSXM, ACCOUNT_NO_CHANGE);
                    }
                } else {
                    mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_CLOUD_DATA, SiriusxmConstants
                            .CONNECTED_PROFILE_PRESET_KEY);
                    mPersonalAccountUtilInterface.notifyKeyValueChange(SiriusxmConstants.PA_MODULE_ID_SIRIUSXM, false);
                    storeCurrentPresetData(presetList);
                }
            } catch (JSONException e) {
                mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_PRESET_JSON_EX,
                        "validateProfile from cloud : JSONException");
                if (hasCloudKey) {
                    mPersonalAccountUtilInterface.notifyProfilePropertyChangeStatus(SiriusxmConstants
                            .PA_MODULE_ID_SIRIUSXM, ACCOUNT_NO_CHANGE);
                }
            }
        }
    }

    /**
     * @brief Method to store the current preset data.
     * @param presetList : Object of preset list.
     */
    private void storeCurrentPresetData(List<PresetList> presetList) {
        try {
            mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_PRESET_KEY_PRESENCE_FALSE);
            if (presetList != null && !presetList.isEmpty()) {
                //Store current preset list to personal account since there is no data from cloud.
                String presetData = createMixedPresetJsonData(presetList);
                savePresetData(presetData, SiriusxmCommonInfo.getInstance().getAccountId());
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "storeCurrentPresetData : presetlist");
            }
        } catch (JSONException e) {
            mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_PRESET_JSON_EX,
                    "storeCurrentPresetData : JSONException");
        }
    }

    /**
     * @brief This method is used to set the default preset.
     * @param isPresetDefault : Personal account default preset flag.
     */
    private void setDefaultPreset(String isPresetDefault) {
        if (DEFAULT_PRESET_TRUE.equalsIgnoreCase(isPresetDefault)) {
            SiriusxmCommonInfo.getInstance().setPresetIsDefault(SxmConstants.DefaultPreset.TRUE);
            mDefaultPresetList = null;
            mSiriusxmServiceManager.getSiriusxmPreset();
        } else if (DEFAULT_PRESET_FALSE.equalsIgnoreCase(isPresetDefault)) {
            SiriusxmCommonInfo.getInstance().setPresetIsDefault(SxmConstants
                    .DefaultPreset.FALSE);
            setIsPresetDefault(false);
            // Fix for CACDF-26985.
            mSiriusxmServiceManager.getSiriusPresetList();
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "unexpected value for ");
        }
    }

    /**
     * @brief This method is used to load current profile.
     */
    public void loadCurrentProfile() {
        TraceLog.entryLog();
        int emmaState = SiriusxmCommonInfo.getInstance().getCurrentState();
        if (SiriusxmConstants.ServiceState.READY == emmaState) {
            mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_EMMA_READY, SiriusxmConstants.ServiceState.READY);
            SiriusxmServiceManager.getInstance().loadProfileAfterEmmaReady(false);
            updateProfileNameAndPreference();
            SiriusxmServiceManager.getInstance().onProfileChanged();
        } else {
            SiriusxmServiceManager.getInstance().loadProfileAfterEmmaReady(true);
            mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_EMMA_NOT_READY);
            TraceLog.log(Log.INFO, SiriusxmConstants.PROFILE_TAG,
                    "Emma is not ready skipping load profile. Current State: " + emmaState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to generate oemId.
     */
    public String generateOemId() {
        TraceLog.entryLog();
        String uniqueId = UUID.randomUUID().toString();
        String logMessage = String.format(Locale.ENGLISH,
                "generate unique oemId:%s", uniqueId);
        mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, logMessage);
        saveOemId(uniqueId);
        TraceLog.exitLog();
        return uniqueId;
    }


    /**
     * @brief  Method to get GupId from user personal account.
     * @return String : Returns GupId.
     */
    public String getOemId() {
        TraceLog.entryLog();
        String oemId = null;
        mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_GET_GUPID);
        if (isPersonalAccountInitialised()) {
            final String profileUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                    + SiriusxmConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;

            final Uri contentUri = Uri.parse(profileUrl);
            if (contentUri != null) {
                Cursor cursor = mContext.getContentResolver().query(contentUri, null,
                        null, new String[]{SiriusxmConstants.GUPID_KEY_FOR_PROFILE}, null);
                if (cursor == null) {
                    String gupIdNull = "OemId:cursor is null ";
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, gupIdNull);
                } else {
                    try {
                        if (cursor.moveToFirst()) {
                            do {
                                oemId = cursor.getString(
                                        cursor.getColumnIndex(PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                                TraceLog.log(Log.INFO, SiriusxmConstants.PROFILE_TAG, "getOemId: " + oemId);
                                mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_GET_GUPID, "getOemId: " + oemId);
                            } while (cursor.moveToNext());
                        } else {
                            mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_GET_GUPID, "Unknown cursor position");
                        }
                    } finally {
                        cursor.close();
                        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Cursor is closed");
                    }
                }
            } else {
                String uriNull = "OemId : contentUri is null";
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, uriNull);
            }
        } else {
            oemId = SiriusxmCommonInfo.getInstance().getOemId();
            mLogUtility.info(SiriusServiceLogIds.OEM_ID_LOGS, oemId);
        }
        TraceLog.exitLog();
        return oemId;
    }

    /**
     * @brief Method to save GupId to personal account.
     * @param oemId : String Profile GupId.
     */
    public void saveOemId(String oemId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.PROFILE_TAG, "saveProfileOemId: " + oemId);
        mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_SAVE_GUPID, oemId);
        SiriusxmCommonInfo.getInstance().setOemId(oemId);
        final String profileUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + SiriusxmConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(profileUrl);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                SiriusxmConstants.GUPID_KEY_FOR_PROFILE);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, oemId);
        int retValue = mContext.getContentResolver().update(contentUri, contentValues,
                null, null);
        TraceLog.log(Log.INFO, SiriusxmConstants.PROFILE_TAG, "saveProfileOemId " + retValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store preset data to personal account.
     * @param presetData : Data to store in personal account.
     * @param acntId : Account id received while fetching preset from EMMA.
     */
    public void savePresetData(String presetData, int acntId) {
        TraceLog.entryLog();
        final String presetUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + SiriusxmConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(presetUrl);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                SiriusxmConstants.PERSONAL_ACNT_KEY_FOR_PRESET);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, presetData);
        int retValue;
        if (acntId == getAccountId()) {
            retValue = mContext.getContentResolver().update(contentUri, contentValues, null, null);
            TraceLog.log(Log.INFO, SiriusxmConstants.PROFILE_TAG, "savePresetData " + retValue);
            mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, "Saved status:  "
                    + retValue + "account id : " + acntId);
            mSourceNotifications.onPresetChanged(SiriusxmConstants.INDEX, null);
        } else {
            mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, "Profile changed acnt id : "
                    + acntId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get preset data from personal account.
     */
    public String getPresetData() {
        TraceLog.entryLog();
        String presetData = null;
        final String presetUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + SiriusxmConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(presetUrl);
        if (contentUri != null) {
            Cursor cursor = mContext.getContentResolver().query(contentUri, null, null,
                    new String[]{SiriusxmConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null);
            if (cursor == null) {
                String presetDataNull = "Preset data : cursor is null ";
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, presetDataNull);
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        do {
                            presetData = cursor.getString(cursor.getColumnIndex(
                                    PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        } while (cursor.moveToNext());
                    } else {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "cursor position unknown");
                    }
                } finally {
                    cursor.close();
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Cursor is closed");

                }
            }
        } else {
            String prestDataUriNull = "PRESET_DATA : contentUri is null";
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, prestDataUriNull);
        }
        TraceLog.exitLog();
        return presetData;
    }

    /**
     * @brief  Method to get status of preset is default or not from personal account.
     * @return String : Status of preset.
     */
    public String getIsPresetDefault() {
        TraceLog.entryLog();
        String status = null;
        final String presetUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + SiriusxmConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(presetUrl);
        if (contentUri != null) {
            Cursor cursor = mContext.getContentResolver().query(contentUri, null, null,
                    new String[]{IS_DEFAULT_PRESET}, null);
            if (cursor == null) {
                String defaultPresetStatus = "Default Preset Status : cursor is null ";
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        defaultPresetStatus);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, defaultPresetStatus);
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        do {
                            status = cursor.getString(cursor.getColumnIndex(
                                    PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        } while (cursor.moveToNext());
                    } else {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "cursor position unknown");
                    }
                } finally {
                    cursor.close();
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Cursor closed");
                }
            }
        } else {
            String defaultPresetUri = "default Preset Status : contentUri is null";
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, defaultPresetUri);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to set whether the preset is default or not.
     * @param  isDefault : Status of preset, default or not.
     */
    public void setIsPresetDefault(boolean isDefault) {
        TraceLog.entryLog();
        final String presetUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + SiriusxmConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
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
     * @brief  Method to create JSON string for storing preset details to personal account.
     * @param  presetList : List of preset list.
     * @return String : String value of jsonObj.
     * @throws JSONException : JSON exception.
     */
    public String createMixedPresetJsonData(List<PresetList> presetList) throws JSONException {
        TraceLog.entryLog();
        JSONArray jsonArr = new JSONArray();
        JSONObject jsonObj = new JSONObject();
        for (int presetIndex = SiriusxmConstants.PRESET_START_INDEX; presetIndex
                < presetList.size(); presetIndex++) {
            JSONObject presetObj = new JSONObject();
            int sourceType = presetList.get(presetIndex).getSourceType();
            switch (sourceType) {
                case SiriusxmConstants.PRESET_SOURCE_RADIO :
                    setPresetSourceRadio(presetIndex, presetList, presetObj);
                    break;

                case SiriusxmConstants.PRESET_SOURCE_SIRIUS :
                    setPresetSourceSirius(presetIndex, presetList, presetObj);
                    break;

                default :
                    setDefaultValues(presetIndex, presetList, presetObj);
                    break;

            }
            jsonArr.put(presetObj);
        }
        jsonObj.put(KEY_PRESET_LIST, jsonArr);
        TraceLog.exitLog();
        return jsonObj.toString();
    }

    /**
     * @brief  Method to set default radio station
     * @param  presetIndex  : Current preset index
     * @param  presetList   : Preset list Object
     * @param  presetObj    : JSON object
     * @throws JSONException : JSON exception
     */
    private void setDefaultValues(int presetIndex,
                                        List<PresetList> presetList,
                                        JSONObject presetObj) throws JSONException {
        presetObj.put(SiriusxmConstants.PRESET_SOURCE_TYPE, SiriusxmConstants.INVALID_VALUE);
        // set Radio station default values
        presetObj.put(SiriusxmConstants.RADIO_KEY_BAND, presetList.get(presetIndex).getBand());
        presetObj.put(SiriusxmConstants.RADIO_KEY_FREQUENCY, presetList.get(presetIndex)
                .getFrequency());
        presetObj.put(SiriusxmConstants.RADIO_KEY_BROADCAST_ID, presetList.get(presetIndex)
                .getBroadcastId());
        presetObj.put(SiriusxmConstants.COLUMN_PRESET_INDEX, presetList.get(presetIndex)
                .getPresetIndex());
        presetObj.put(SiriusxmConstants.RADIO_KEY_STATION_NAME, presetList.get(presetIndex)
                .getStationName());
        presetObj.put(SiriusxmConstants.RADIO_KEY_GENRE_NAME, presetList.get(presetIndex)
                .getGenreName());
        try {
            setStationId(presetObj, presetList, presetIndex);
        } catch (JSONException e) {
            TraceLog.exceptionLog("Default Preset", e);
        }
        //set sirius channel default values
        presetObj.put(SiriusxmConstants.COLUMN_PRESET_INDEX, presetList.get(presetIndex)
                .getPresetIndex());
        presetObj.put(SiriusxmConstants.PRESET_KEY, presetList.get(presetIndex).getPresetKey());
        if (presetList.get(presetIndex).getChannelContent() != null) {
            presetObj.put(SiriusxmConstants.SXM_KEY_CHANNEL_CONTENT, parseSiriusxmContent(presetList
                    .get(presetIndex).getChannelContent()));
        }
    }

    /**
     *@brief  Method to set preset sources sirius.
     * @param presetIndex   : Current preset index
     * @param presetList    : Preset list object
     * @param presetObj     :JSON object
     * @throws JSONException : JSON exception
     */
    private void setPresetSourceSirius(int presetIndex,
                                       List<PresetList> presetList,
                                       JSONObject presetObj) throws JSONException {
        presetObj.put(SiriusxmConstants.COLUMN_PRESET_INDEX, presetList.get(presetIndex).getPresetIndex());
        presetObj.put(SiriusxmConstants.PRESET_SOURCE_TYPE, SiriusxmConstants.PRESET_SOURCE_SIRIUS);
        presetObj.put(SiriusxmConstants.PRESET_KEY, presetList.get(presetIndex).getPresetKey());
        JSONObject jsonChannelContent = setChannelContent(presetList, presetIndex);
        presetObj.put(SiriusxmConstants.SXM_KEY_CHANNEL_CONTENT, jsonChannelContent);
    }

    /**
     * @brief Method to set preset source as radio.
     * @param presetIndex   : Current preset index
     * @param presetList    :  Preset list object
     * @param presetObj     : JSON object
     * @throws JSONException : JSON exception
     */
    private void setPresetSourceRadio(int presetIndex,
                                      List<PresetList> presetList,
                                      JSONObject presetObj) throws JSONException {
        presetObj.put(SiriusxmConstants.RADIO_KEY_BAND, presetList.get(presetIndex).getBand());
        presetObj.put(SiriusxmConstants.RADIO_KEY_FREQUENCY, presetList.get(presetIndex)
                .getFrequency());
        presetObj.put(SiriusxmConstants.RADIO_KEY_BROADCAST_ID, presetList.get(presetIndex)
                .getBroadcastId());
        presetObj.put(SiriusxmConstants.COLUMN_PRESET_INDEX, presetList.get(presetIndex)
                .getPresetIndex());
        presetObj.put(SiriusxmConstants.RADIO_KEY_STATION_NAME, presetList.get(presetIndex)
                .getStationName());
        presetObj.put(SiriusxmConstants.RADIO_KEY_GENRE_NAME, presetList.get(presetIndex)
                .getGenreName());
        presetObj.put(SiriusxmConstants.PRESET_SOURCE_TYPE, SiriusxmConstants.PRESET_SOURCE_RADIO);
        try {
            setStationId(presetObj, presetList, presetIndex);
        } catch (JSONException e) {
            TraceLog.exceptionLog("Radio Preset", e);
        }
        if (presetList.get(presetIndex).getChannelContent() != null) {
            presetObj.put(SiriusxmConstants.SXM_KEY_CHANNEL_CONTENT, parseSiriusxmContent(presetList
                    .get(presetIndex).getChannelContent()));
        }
    }


    /**
     * @brief  Method used to set Channel Content
     * @param  presetList    : Preset list
     * @param  presetIndex   : Current preset index
     * @return JSONObject    : JSONObject instance.
     * @throws JSONException : JSON exception
     */
    private JSONObject setChannelContent(List<PresetList> presetList,
                                         int presetIndex) throws JSONException {
        JSONObject jsonChannelContent = new JSONObject();
        if (presetList.get(presetIndex).getChannelContent() != null) {
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_NAME, presetList
                    .get(presetIndex).getChannelContent().getChannelName());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_LOGO, presetList
                    .get(presetIndex).getChannelContent().getChannelLogo());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_NUMBER, presetList
                    .get(presetIndex).getChannelContent().getChannelNum());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_WSID, presetList
                    .get(presetIndex).getChannelContent().getWSID());
            jsonChannelContent.put(SiriusxmConstants.SXM_TEAM_ID, presetList
                    .get(presetIndex).getChannelContent().getHomeTeamId());
            jsonChannelContent.put(SiriusxmConstants.SXM_LEAGUE_ID, presetList
                    .get(presetIndex).getChannelContent().getHomeTeamLeague());
            jsonChannelContent.put(SiriusxmConstants.SXM_TEAM_KEY, presetList
                    .get(presetIndex).getChannelContent().getHomeTeamKey());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_CONTENT_TYPE, presetList
                    .get(presetIndex).getChannelContent().getContentType());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_IS_MATURE, presetList
                    .get(presetIndex).getChannelContent().isMature());
            jsonChannelContent.put(SiriusxmConstants.SXM_CHANNEL_AVAILABILITY, presetList
                    .get(presetIndex).getChannelContent().getChannelAvailability());
        }
        return jsonChannelContent;
    }

    /**
     * @brief Method to used to set the station id.
     * @param presetObj : Object for JSONObject.
     * @param presetList : List of preset list.
     * @param presetIndex : Current preset index.
     * @throws JSONException : JSON exception.
     */
    private void setStationId(JSONObject presetObj, List<PresetList> presetList,
                              int presetIndex) throws JSONException {
        JSONObject jsonStationId = new JSONObject();
        if (presetList.get(presetIndex).getId() != null) {
            jsonStationId.put(RADIO_KEY_STATION_ID_BAND, presetList
                    .get(presetIndex).getId().getBand());
            jsonStationId.put(SiriusxmConstants.RADIO_KEY_PHYSICAL_ID, presetList
                    .get(presetIndex).getId().getPhysicalid());
            jsonStationId.put(SiriusxmConstants.RADIO_KEY_PHYSICAL_ID_TYPE, presetList
                    .get(presetIndex).getId().getPhysicalidtype());
            jsonStationId.put(SiriusxmConstants.RADIO_KEY_LOGICAL_ID, presetList
                    .get(presetIndex).getId().getLogicalid());
            jsonStationId.put(SiriusxmConstants.RADIO_KEY_LOGICAL_ID_TYPE, presetList
                    .get(presetIndex).getId().getLogicalidtype());
            presetObj.put(RADIO_KEY_STATION_ID_INFO_OBJ, jsonStationId);
        }
    }

    /**
     * @brief  Method used to get the Json stationId info.
     * @param  presetIndex : Preset index.
     * @param  presetList : List of presets.
     * @return JSONObject : JSONObject instance.
     * @throws JSONException : Json Exception
     * */
    private JSONObject getJsonStationIdObject(int presetIndex, List<PresetList> presetList) throws JSONException {
        JSONObject jsonStationId = new JSONObject();
        jsonStationId.put(RADIO_KEY_STATION_ID_BAND, presetList
                .get(presetIndex).getId().getBand());
        jsonStationId.put(SiriusxmConstants.RADIO_KEY_PHYSICAL_ID, presetList
                .get(presetIndex).getId().getPhysicalid());
        jsonStationId.put(SiriusxmConstants.RADIO_KEY_PHYSICAL_ID_TYPE, presetList
                .get(presetIndex).getId().getPhysicalidtype());
        jsonStationId.put(SiriusxmConstants.RADIO_KEY_LOGICAL_ID, presetList
                .get(presetIndex).getId().getLogicalid());
        jsonStationId.put(SiriusxmConstants.RADIO_KEY_LOGICAL_ID_TYPE, presetList
                .get(presetIndex).getId().getLogicalidtype());
        return jsonStationId;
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
        for (int presetIndex = SiriusxmConstants.PRESET_START_INDEX; presetIndex
                < presetList.size(); presetIndex++) {
            JSONObject presetObj = new JSONObject();
            // set default value
            presetObj.put(SiriusxmConstants.PRESET_SOURCE_TYPE, SiriusxmConstants.INVALID_VALUE);
            presetObj.put(SiriusxmConstants.COLUMN_PRESET_INDEX, presetList.get(presetIndex).getPresetIndex());
            // set Radio station default values
            presetObj.put(SiriusxmConstants.RADIO_KEY_BAND, presetList.get(presetIndex).getBand());
            presetObj.put(SiriusxmConstants.RADIO_KEY_FREQUENCY, presetList.get(presetIndex).getFrequency());
            presetObj.put(SiriusxmConstants.RADIO_KEY_BROADCAST_ID, presetList.get(presetIndex).getBroadcastId());
            presetObj.put(SiriusxmConstants.RADIO_KEY_STATION_NAME, presetList.get(presetIndex).getStationName());
            presetObj.put(SiriusxmConstants.RADIO_KEY_GENRE_NAME, presetList.get(presetIndex).getGenreName());
            if (presetList.get(presetIndex).getId() != null) {
                JSONObject jsonStationId = getJsonStationIdObject(presetIndex, presetList);
                presetObj.put(RADIO_KEY_STATION_ID_INFO_OBJ, jsonStationId);
            }
            //set sirius channel default values
            presetObj.put(SiriusxmConstants.PRESET_KEY, presetList.get(presetIndex).getPresetKey());
            JSONObject jsonChannelContent = setChannelContent(presetList, presetIndex);
            presetObj.put(SiriusxmConstants.SXM_KEY_CHANNEL_CONTENT, jsonChannelContent);
            jsonArr.put(presetObj);
        }
        jsonObj.put(KEY_PRESET_LIST, jsonArr);
        TraceLog.exitLog();
        return jsonObj.toString();
    }

    /**
     * @brief  Method to parse Json data from personal account service.
     * @param  presetData : preset data to parse.
     * @throws JSONException : Json exception.
     */
    public synchronized ArrayList<PresetList> parseMixedPresetJsonData(String presetData) throws JSONException {
        TraceLog.entryLog();
        ArrayList<PresetList> presetListArrayList = new ArrayList<>();
        if (presetData != null) {
            JSONObject jsonObject = new JSONObject(presetData);
            if (jsonObject.has(KEY_PRESET_LIST)) {
                JSONArray jsonArray = jsonObject.getJSONArray(KEY_PRESET_LIST);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "parseJsonData: " + jsonArray);
                for (int presetIndex = SiriusxmConstants.PRESET_START_INDEX; presetIndex
                        < jsonArray.length(); presetIndex++) {
                    JSONObject obj = jsonArray.getJSONObject(presetIndex);
                    PresetList presetList = new PresetList();
                    int sourceType = obj.getInt(SiriusxmConstants.PRESET_SOURCE_TYPE);
                    switch (sourceType) {
                        case SiriusxmConstants.PRESET_SOURCE_RADIO :
                            presetList = setRadioOrDefaultPresetList(obj, SiriusxmConstants.PRESET_SOURCE_RADIO,
                                    false);
                            break;

                        case SiriusxmConstants.PRESET_SOURCE_SIRIUS :
                            // CACDF-26986 & CACDF-27792 : Removal of Inactive Preset.
                            presetList = setSiriusDefaultPresetList(obj);
                            break;

                        case SiriusxmConstants.INVALID_VALUE :
                            presetList = setRadioOrDefaultPresetList(obj, SiriusxmConstants.INVALID_VALUE,
                                    true);
                            break;

                        default :
                            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Source unknown");
                            break;

                    }
                    presetListArrayList.add(presetList);
                }
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "json string : " + jsonArray);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "parseMixedPreset presetData");
            storeDefaultValuestoPersonalAccount();
        }
        TraceLog.exitLog();
        return presetListArrayList;
    }

    /**
     * @brief  Method to parse Json data from personal account service.
     * @param  jsonObject : Json object to parse.
     * @return PresetList : Object of Preset list.
     * @throws JSONException : Json exception.
     */
    private PresetList parseJsonToPresetList(JSONObject jsonObject,
                                             List<PresetList> fullPresetList) throws JSONException {
        PresetList presetList = new PresetList();
        int sourceType = jsonObject.getInt(SiriusxmConstants.PRESET_SOURCE_TYPE);
        switch (sourceType) {
            case SiriusxmConstants.PRESET_SOURCE_RADIO :
                // For radio presets, confirming the band is not DAB.
                presetList = checkPresetValidity(jsonObject, fullPresetList);
                break;

            case SiriusxmConstants.PRESET_SOURCE_SIRIUS :
                presetList = setSiriusPresetListInfo(jsonObject);
                break;

            case SiriusxmConstants.INVALID_VALUE :
                presetList = setRadioOrDefaultPresetList(jsonObject, SiriusxmConstants.INVALID_VALUE,
                        true);
                break;

            default :
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Source unknown");
                break;

        }
        return presetList;
    }

    /**
     * @brief Method to check the validity of preset data.
     * @param jsonObject : JsonObject used for parsing information.
     * @param fullPresetList : Previous preset list.
     * @return PresetList : Object of preset list.
     * @throws JSONException : JSONException for the throwing.
     */
    private PresetList checkPresetValidity(JSONObject jsonObject,
                                           List<PresetList> fullPresetList) throws JSONException {
        int band = jsonObject.getInt(SiriusxmConstants.RADIO_KEY_BAND);
        int index = jsonObject.getInt(SiriusxmConstants.COLUMN_PRESET_INDEX);
        PresetList presetList = new PresetList();
        String msg = "";
        // Checking the band to confirm the source is AM/FM.
        // Invalid band such as DAB will be replaced with previous preset info.
        if (band == SiriusxmConstants.Band.BAND_AM || band == SiriusxmConstants.Band.BAND_FM) {
            presetList = setRadioOrDefaultPresetList(jsonObject, SiriusxmConstants.ZERO_VALUE, false);
            msg = "Radio source in index : " + index;
        } else {
            if (fullPresetList != null && fullPresetList.size() >= index) {
                // Copying previous data.
                presetList = fullPresetList.get(index - SiriusxmConstants.ONE_VALUE);
                mIsCloudDataUpdated = true;
                msg = "Invalid source in index : " + index;
            } else {
                TraceLog.log(Log.INFO, TAG, "Index greater than list size");
            }
        }
        mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_CLOUD_DATA, msg);
        return presetList;
    }

    /**
     * @brief  Method to set preset list info for Invalid Value Type.
     * @param  obj : JSONObject data.
     * @throws JSONException : Json exception.
     */
    private PresetList setSiriusDefaultPresetList(JSONObject obj) throws JSONException {
        PresetList presetList = new PresetList();
        presetList.setBand(SiriusxmConstants.INVALID_VALUE);
        presetList.setFrequency(SiriusxmConstants.INVALID_VALUE);
        presetList.setBroadcastId(SiriusxmConstants.INVALID_VALUE);
        presetList.setPresetIndex(obj.getInt(SiriusxmConstants.COLUMN_PRESET_INDEX));
        presetList.setSourceType(SiriusxmConstants.INVALID_VALUE);
        presetList.setStationName("");
        presetList.setGenreName("");
        StationIdInfo idInfo = new StationIdInfo();
        idInfo.setBand(SiriusxmConstants.INVALID_VALUE);
        idInfo.setPhysicalid(SiriusxmConstants.INVALID_VALUE);
        idInfo.setPhysicalidtype(SiriusxmConstants.INVALID_VALUE);
        idInfo.setLogicalid(SiriusxmConstants.INVALID_VALUE);
        idInfo.setLogicalidtype(SiriusxmConstants.INVALID_VALUE);
        presetList.setId(idInfo);
        SiriusxmChannelContent channelContent = new SiriusxmChannelContent();
        presetList.setChannelContent(channelContent);
        return presetList;
    }

    /**
     * @brief  Method to parse Json data from personal account service.
     * @param  presetData : preset data to parse.
     * @throws JSONException : Json exception.
     */
    public synchronized List<PresetList> parseMixedPresetForPresetAdvance(String presetData) throws JSONException {
        TraceLog.entryLog();
        ArrayList<PresetList> presetListArrayList = new ArrayList<>();
        if (presetData != null) {
            JSONObject jsonObject = new JSONObject(presetData);
            if (jsonObject.has(KEY_PRESET_LIST)) {
                JSONArray jArray = jsonObject.getJSONArray(KEY_PRESET_LIST);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "parseJsonData: " + jArray);
                for (int presetIndex = SiriusxmConstants.PRESET_START_INDEX; presetIndex
                        < jArray.length(); presetIndex++) {
                    JSONObject obj = jArray.getJSONObject(presetIndex);
                    PresetList presetList = handlePresetSourceType(obj);
                    presetListArrayList.add(presetList);
                }
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "json string : "
                        + jArray);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "parseJsonData.presetData");
            storeDefaultValuestoPersonalAccount();
        }
        TraceLog.exitLog();
        return presetListArrayList;
    }

    /**
     * @brief  Method to preset list based on the source type.
     * @param  obj : JSONObject data.
     * @throws JSONException : Json exception.
     */
    private PresetList handlePresetSourceType(JSONObject obj) throws JSONException {
        PresetList presetList = new PresetList();
        int sourceType = obj.getInt(SiriusxmConstants.PRESET_SOURCE_TYPE);
        switch (sourceType) {
            case SiriusxmConstants.PRESET_SOURCE_RADIO :
                presetList = setRadioOrDefaultPresetList(obj, SiriusxmConstants.PRESET_SOURCE_RADIO,
                        false);
                break;
            case SiriusxmConstants.PRESET_SOURCE_SIRIUS :
                presetList = setSiriusPresetListInfo(obj);
                break;
            case SiriusxmConstants.INVALID_VALUE :
                presetList = setRadioOrDefaultPresetList(obj, SiriusxmConstants.INVALID_VALUE,
                        false);
                break;
            default:
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Unknown source");
                break;
        }

        return presetList;
    }

    /**
     * @brief  Method to set preset list info for Sirius.
     * @param  obj : JSONObject data.
     * @throws JSONException : Json exception.
     */
    private PresetList setSiriusPresetListInfo(JSONObject obj) throws JSONException {
        PresetList presetList = new PresetList();
        presetList.setPresetIndex(obj.getInt(SiriusxmConstants.COLUMN_PRESET_INDEX));
        presetList.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
        presetList.setPresetKey(obj.getInt(SiriusxmConstants.PRESET_KEY));
        JSONObject sxmChannelContentInfo = new JSONObject();
        if (obj.has(SiriusxmConstants.SXM_KEY_CHANNEL_CONTENT)) {
            sxmChannelContentInfo = obj.getJSONObject(SiriusxmConstants.SXM_KEY_CHANNEL_CONTENT);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "setSiriusPresetListInfo : Channel content sxm source is null");
        }
        SiriusxmChannelContent channelContent = new SiriusxmChannelContent();
        if (sxmChannelContentInfo.has(SiriusxmConstants.SXM_CHANNEL_WSID)) {
            channelContent.setWSID(sxmChannelContentInfo.getInt(SiriusxmConstants.SXM_CHANNEL_WSID));
        }
        if (sxmChannelContentInfo.has(SiriusxmConstants.SXM_TEAM_ID)) {
            channelContent.setHomeTeamId(sxmChannelContentInfo.getInt(SiriusxmConstants.SXM_TEAM_ID));
        }
        if (sxmChannelContentInfo.has(SiriusxmConstants.SXM_LEAGUE_ID)) {
            channelContent.setHomeTeamLeague(sxmChannelContentInfo.getInt(SiriusxmConstants.SXM_LEAGUE_ID));
        }
        if (sxmChannelContentInfo.has(SiriusxmConstants.SXM_TEAM_KEY)) {
            channelContent.setHomeTeamKey(sxmChannelContentInfo.getString(SiriusxmConstants.SXM_TEAM_KEY));
        }
        if (sxmChannelContentInfo.has(SiriusxmConstants.SXM_CHANNEL_NUMBER)) {
            channelContent.setChannelNum(sxmChannelContentInfo
                    .getLong(SiriusxmConstants.SXM_CHANNEL_NUMBER));
        }
        if (sxmChannelContentInfo.has(SiriusxmConstants.SXM_CHANNEL_LOGO)) {
            channelContent.setChannelLogo(sxmChannelContentInfo
                    .getString(SiriusxmConstants.SXM_CHANNEL_LOGO));
        }
        if (sxmChannelContentInfo.has(SiriusxmConstants.SXM_CHANNEL_NAME)) {
            channelContent.setChannelName(sxmChannelContentInfo
                    .getString(SiriusxmConstants.SXM_CHANNEL_NAME));
        }
        if (sxmChannelContentInfo.has(SiriusxmConstants.SXM_CHANNEL_CONTENT_TYPE)) {
            channelContent.setContentType(sxmChannelContentInfo
                    .getInt(SiriusxmConstants.SXM_CHANNEL_CONTENT_TYPE));
        }
        if (sxmChannelContentInfo.has(SiriusxmConstants.SXM_CHANNEL_AVAILABILITY)) {
            channelContent.setChannelAvailability(sxmChannelContentInfo.getBoolean(SiriusxmConstants
                    .SXM_CHANNEL_AVAILABILITY));
        }
        if (sxmChannelContentInfo.has(SiriusxmConstants.SXM_CHANNEL_IS_MATURE)) {
            channelContent.setIsMature(sxmChannelContentInfo.getBoolean(SiriusxmConstants
                    .SXM_CHANNEL_IS_MATURE));
        }
        presetList.setChannelContent(channelContent);
        return presetList;
    }

    /**
     * @brief  Method to set preset list info for Radio and Invalid Value Type.
     * @param  obj : JSONObject data.
     * @param  presetSourceType : Source type Radio or Invalid Value.
     * @throws JSONException : Json exception.
     */
    private PresetList setRadioOrDefaultPresetList(JSONObject obj, int presetSourceType,
                                                   boolean isInvalidParseJsonData) throws JSONException {
        PresetList presetList = new PresetList();
        presetList.setBand(obj.getInt(SiriusxmConstants.RADIO_KEY_BAND));
        presetList.setFrequency(obj.getInt(SiriusxmConstants.RADIO_KEY_FREQUENCY));
        presetList.setBroadcastId(obj.getInt(SiriusxmConstants.RADIO_KEY_BROADCAST_ID));
        presetList.setPresetIndex(obj.getInt(SiriusxmConstants.COLUMN_PRESET_INDEX));
        presetList.setSourceType(presetSourceType);
        if (obj.has(SiriusxmConstants.RADIO_KEY_STATION_NAME)) {
            presetList.setStationName(obj.getString(SiriusxmConstants.RADIO_KEY_STATION_NAME));
        }
        if (obj.has(SiriusxmConstants.RADIO_KEY_GENRE_NAME)) {
            presetList.setGenreName(obj.getString(SiriusxmConstants.RADIO_KEY_GENRE_NAME));
        }
        StationIdInfo idInfo;
        if (!isInvalidParseJsonData) {
            JSONObject stationIdInfo = obj.getJSONObject(RADIO_KEY_STATION_ID_INFO_OBJ);
            idInfo = parseStationIdInfo(stationIdInfo);
        } else {
            idInfo = invalidJsonDataParse(obj);
        }
        presetList.setId(idInfo);
        return presetList;
    }

    /**
     * @brief  Method to parse the invalid data from the Json.
     * @param  obj : JSONObject data.
     * @throws JSONException : Json exception.
     */
    private StationIdInfo invalidJsonDataParse(JSONObject obj) throws JSONException {
        StationIdInfo idInfo = new StationIdInfo();
        if (obj.has(RADIO_KEY_STATION_ID_INFO_OBJ)) {
            JSONObject stationIdInfo = obj.getJSONObject(RADIO_KEY_STATION_ID_INFO_OBJ);
            idInfo = parseStationIdInfo(stationIdInfo);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "invalidJsonDataParsel.presetData");
            storeDefaultValuestoPersonalAccount();
        }
        return idInfo;
    }

    /**
     * @brief  Method to parse the stationId info.
     * @param  stationIdInfo : JSONObject of StationIdInfo.
     * @return StationIdInfo : object of StationIdInfo.
     */
    private StationIdInfo parseStationIdInfo(JSONObject stationIdInfo) throws JSONException {
        StationIdInfo idInfo = new StationIdInfo();
        if (stationIdInfo.has(RADIO_KEY_STATION_ID_BAND)) {
            idInfo.setBand(stationIdInfo.getInt(RADIO_KEY_STATION_ID_BAND));
        }
        if (stationIdInfo.has(SiriusxmConstants.RADIO_KEY_PHYSICAL_ID)) {
            idInfo.setPhysicalid(stationIdInfo.getInt(SiriusxmConstants
                    .RADIO_KEY_PHYSICAL_ID));
        }
        if (stationIdInfo.has(SiriusxmConstants.RADIO_KEY_PHYSICAL_ID_TYPE)) {
            idInfo.setPhysicalidtype(stationIdInfo.getInt(SiriusxmConstants
                    .RADIO_KEY_PHYSICAL_ID_TYPE));
        }
        if (stationIdInfo.has(SiriusxmConstants.RADIO_KEY_LOGICAL_ID)) {
            idInfo.setLogicalid(stationIdInfo.getInt(SiriusxmConstants.RADIO_KEY_LOGICAL_ID));
        }
        if (stationIdInfo.has(SiriusxmConstants.RADIO_KEY_LOGICAL_ID_TYPE)) {
            idInfo.setLogicalidtype(stationIdInfo.getInt(SiriusxmConstants
                    .RADIO_KEY_LOGICAL_ID_TYPE));
        }
        return idInfo;
    }

    /**
     * @brief  Method to get the preset list with id
     * @param  number : preset number
     * @return PresetList : list of items
     */
    public PresetList getPresetWithId(int number) {
        List<PresetList> presetArrayList = getCurrentPresetitems();
        PresetList presetList = new PresetList();
        if (presetArrayList != null) {
            presetList = presetArrayList.get(number);
        }
        return presetList;
    }

    /**
     * @brief  Method to get the preset list
     * @return PresetList : list of items
     */
    public List<PresetList> getPresetList() {
        TraceLog.entryLog();
        List<PresetList> parsePresetList = new ArrayList<>();
        String presetData = getPresetData();
        String listException = "getPresetList.JSONException: ";
        if (presetData != null) {
            try {
                parsePresetList = parseMixedPresetJsonData(presetData);
            } catch (JSONException e) {
                TraceLog.exceptionLog(listException, e);
                TraceLog.exceptionLog("Preset list_JSONException: ", e);
            }
        } else {
            storeDefaultValuestoPersonalAccount();
            presetData = getPresetData();
            if (presetData != null) {
                try {
                    parsePresetList = parseMixedPresetJsonData(presetData);
                } catch (JSONException e) {
                    TraceLog.exceptionLog(listException, e);
                }
            }
        }
        TraceLog.exitLog();
        return parsePresetList;
    }

    /**
     * @brief  Method to get the preset list from profile.
     * @return PresetList : List of items
     */
    public List<PresetList> getCurrentPresetitems() {
        TraceLog.entryLog();
        List<PresetList> parsePresetList = new ArrayList<>();
        String presetData = getPresetData();
        String profileListException = "ProfilepresetList : JSONException: ";
        if (presetData != null) {
            try {
                parsePresetList = parseMixedPresetForPresetAdvance(presetData);
            } catch (JSONException e) {
                TraceLog.exceptionLog(profileListException, e);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, profileListException);
        }
        TraceLog.exitLog();
        return parsePresetList;
    }

    /**
     * @brief Method to get the original preset data from personal account.
     */
    public List<PresetList> getOriginalPresetData() {
        TraceLog.entryLog();
        List<PresetList> parsePresetList = new ArrayList<>();
        String presetData = getPresetData();
        String listException = "getPresetList.JSONException: ";
        if (presetData != null) {
            try {
                parsePresetList = parseMixedPresetForPresetAdvance(presetData);
            } catch (JSONException e) {
                TraceLog.exceptionLog(listException, e);
                TraceLog.exceptionLog("Preset list_JSONException: ", e);
            }
        }
        TraceLog.exitLog();
        return parsePresetList;
    }

    /**
     * @brief This method is called to to get the newly created profile preference is keep current or not.
     * @return boolean : Is keep current option or not.
     */
    public boolean isKeepCurrent() {
        TraceLog.log(Log.INFO, SiriusxmConstants.PROFILE_TAG, ",preference: "
                + mProfilePreferenceStatus);
        return mProfilePreferenceStatus
                == PersonalAccountListenerConstants.ProfileChangePreference.ACCOUNT_KEEP_CURRENT;
    }

    /**
     * @brief  Method to check whether PA is initialised.
     * @return boolean : PA initiialisation status.
     */
    public boolean isPaInitialised() {
        boolean intiialisationStatus;
        String logMessage;
        if (mPersonalAccountListenerService != null
                && !isPersonalAccountInitialised()) {
            intiialisationStatus = false;
            logMessage = " isPaInitialised not initialised";
        } else if (mPersonalAccountListenerService != null
                && isPersonalAccountInitialised()) {
            intiialisationStatus = true;
            int accountId = getAccountId();
            SiriusxmCommonInfo.getInstance().setAccountId(accountId);
            logMessage = " isPaInitialised  initialised with id : " + accountId;
        } else {
            intiialisationStatus = true;
            if (mPersonalAccountListenerService == null) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "mPersonalAccountListenerService null");
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "PA Service was failed to initialise");
            }
            logMessage = " isPaInitialised  initialised else";
        }
        mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, logMessage);
        return intiialisationStatus;
    }
}
