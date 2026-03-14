/**
 * @file       PersonalAccountManager.java
 * @brief      This file contains the personal account method implementation
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Radhika B S
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount;

import static com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager.getMediaSettingsManager;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.CONST_FALSE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INDEX_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PERSONAL_ACCOUNT_UPDATE_FAILED;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_KEY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.JSON_EXCEPTION;

import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountListener.IPersonalAccountListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @brief Implementation for PersonalAccountManager class.
 *          PersonalAccountManager contains the methods required for the communication
 *          with Personal Account module.
 */
public class PersonalAccountManager {

    /**
     * Singleton instance of PersonalAccountManager
     */
    private static PersonalAccountManager sInstance;
    /**
     * Member constant for source key in JSON object
     */
    private static final String SOURCE_KEY = "source";
    /**
     * Member constant for favorite key in JSON object
     */
    private static final String FAVORITE_KEY = "favorite";
    /**
     * Member constant for shortcut key in JSON object
     */
    private static final String SHORTCUT_KEY = "shortcut";
    /**
     * Member constant for source type in JSON object
     */
    private static final String SOURCE_TYPE_KEY = "SOURCE_TYPE";
    /**
     * Member constant for shortcut id in JSON object
     */
    private static final String SHORTCUT_ID_KEY = "SHORTCUT_ID";
    /**
     * Member constant for shortcut widget size in JSON object
     */
    private static final String WIDGET_SIZE_KEY = "WIDGET_SIZE";
    /**
     * Member constant for CL source id in JSON object
     */
    private static final String CL_SOURCE = "CL_SOURCE";

    /**
     * Constant for keeping the PA retry count.
     */
    private static final int PA_RETRY_COUNT = 5;

    /**
     * Constant to define retry delay for PA register.
     */
    private static final int RETRY_DELAY = 500;

    /**
     * variable to tstore bla
     */
    private PersonalAccountListener mPersonalAccountListener;
    /**
     *  Member variable for synchronizing the PA Ready checking
     */
    private final Object mCheckPaReady = new Object();
    /**
     * Member variable for storing context.
     */
    private Context mContext;
    /**
     * Member variable for storing PersonalAccountListener object.
     */
    private IPersonalAccListener mPersonalAccListener;
    /**
     * Member variable for storing IPersonalAccountListenerService object.
     */
    private IPersonalAccountListenerService mIPersonalAccountListenerService = null;
    /**
     * Member variable to store currently active user settings data
     */
    private UserSettings mUserSettings = new UserSettings();
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Member variable to store user account change status
     */
    private int mAccountChangeStatus;
    /**
     * Member variable to store whether data loaded callback received from PersonalAccount
     */
    private boolean mIsDataLoaded = false;
    /**
     * Member variable for keeping the instance of Handler Thread for personalaccount.
     */
    private HandlerThread mPaServiceHandlerThread = new HandlerThread("PaServiceHandlerThread");

    /**
     * Handler to control personalAccount service connection.
     */
    private Handler mPaServiceHandler;

    /**
     * Variable for storing the instance of retry handler.
     */
    private Handler mRetryHandler = new Handler();

    /**
     * Variable for storing the instance of retry Runnable action.
     */
    private Runnable mRetryAction;

    /**
     * Variable for storing the retry count.
     */
    private int mRetryCount;

    /**
     * Variable to check if PA is already registered.
     */
    private boolean mIsPaReady;

    /**
     * Member variable for keeping the singleton instance of MediaConfigManager
     */
    private MediaConfigManager mMediaConfigManager = MediaConfigManager.getInstance();

    /**
     * Member variable to store profile cache hash-map data
     */
    private HashMap<String, String> mProfileCache = new HashMap<>();

    /**
     * Member variable for keeping the singleton instance of PersonalAccountCloudDataManager
     */
    private PersonalAccountCloudDataManager mPersonalAccountCloudDataManager;

    /**
     * Variable to store list of shortcuts received from framework
     */

    private List<ShortcutData> mWidgetshortcuts = new ArrayList<>();

    /**
     * Member variable for storing PersonalAccountListener object.
     */
    private IPersonalAccountListener mIpersonalAccountListener = new IPersonalAccountListener() {
        /**
         * @brief Function which will be invoked when there is a account switched
         * @param updateStatus : Variable to indicate the status of update.
         */
        @Override
        public void notifyPersonalAccountChange(int updateStatus) {
            TraceLog.entryLog();
            mAccountChangeStatus = updateStatus;
            if ((mWidgetshortcuts != null)
                    && (!mWidgetshortcuts.isEmpty())
                    && (mAccountChangeStatus != PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING)) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_ACCOUNT_CHANGE, "updateStatus: "
                        + updateStatus + " Restored ");
                for (int i = 0; i < mWidgetshortcuts.size(); i++) {
                    setShortCut(mWidgetshortcuts);
                }
                mWidgetshortcuts.clear();
            }
            if (mPersonalAccListener != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_ACCOUNT_CHANGE, "updateStatus: "
                        + updateStatus + " mIsDataLoaded: " + mIsDataLoaded);
                if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED
                        && !mIsDataLoaded && MediaServiceManager.getMediaServiceManager()
                        .getVehiclePowerReadyStatus()) {
                    personalAccountDataLoaded();
                } else if (updateStatus
                        == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_ACCOUNT_HMI
                        || updateStatus
                        == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_MEMORY_SEAT
                        || updateStatus
                        == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED
                        || updateStatus
                        == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETION
                        || updateStatus
                        == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL
                        || updateStatus
                        == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET) {
                    //Switch to last source of new profile
                    mPersonalAccListener.notifyPersonalAccountChange(updateStatus);
                }  else {
                    TraceLog.log(Log.INFO, TAG, "Invalid update status");
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Service connected callback
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {
        /**
         * Method used for service connection.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "PA service connected ");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_CONNECTED);
            mIPersonalAccountListenerService = IPersonalAccountListenerService.Stub.asInterface(service);
            checkIsPersonalAccountReady();
            if (mPersonalAccListener != null) {
                mPersonalAccListener.notifyServiceConnected();
            }
            TraceLog.exitLog();
        }

        /**
         * Method used for service disconnection.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            unRegisterPaCallbacks();
            mIPersonalAccountListenerService = null;
            TraceLog.exitLog();
        }
    };

    /**
     * @brief PersonalAccountManager constructor
     */
    private PersonalAccountManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mAccountChangeStatus = PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED;
    }

    /**
     * @brief To get the instance of PersonalAccountManager with parameter
     * @return PersonalAccountManager : PersonalAccountManager instance
     */
    public static synchronized PersonalAccountManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new PersonalAccountManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Class initialisation logic will be handled here.
     * @param context application context
     */
    public void init(Context context, IPersonalAccListener personalAccListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "PA service init ");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_INIT);
        mContext = context;
        mPersonalAccListener = personalAccListener;
        mPersonalAccountCloudDataManager = PersonalAccountCloudDataManager.getInstance();

        //Create and register PA Service callback listener once
        if (mPersonalAccountListener == null) {
            mPersonalAccountListener = new PersonalAccountListener();
            mPersonalAccountListener.register(mIpersonalAccountListener);
        }
        mRetryCount = DEFAULT_INT_VALUE_ZERO;
        if (mIPersonalAccountListenerService == null) {
            bindService();
        } else {
            checkIsPersonalAccountReady();
            if (mPersonalAccListener != null) {
                mPersonalAccListener.notifyServiceConnected();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to register PA listener.
     */
    public void registerPaCallbacks() {
        TraceLog.entryLog();
        try {
            if (mIPersonalAccountListenerService != null && mPersonalAccountListener != null) {
                mIPersonalAccountListenerService.registerCallBack(mPersonalAccountListener);
                mIsPaReady = true;
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_CONNECTED_RGSTR_PA_LSNR);
            } else if (mIPersonalAccountListenerService == null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_CONN_EXCEPTN,
                        "mIPersonalAccountListenerService is null ");
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_CONN_EXCEPTN,
                        "mPersonalAccountListener is null ");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("onServiceConnected", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_CONN_EXCEPTN, e.getMessage());

        }
        mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_REGISTER_PA_STATUS,
                "mIsPaReady : " + mIsPaReady);
        TraceLog.exitLog();
    }

    /**
     * @brief method to register PA listener.
     */
    public void unRegisterPaCallbacks() {
        TraceLog.entryLog();
        try {
            synchronized (mCheckPaReady) {
                mIsDataLoaded = false;
                if (mPersonalAccountCloudDataManager != null) {
                    mPersonalAccountCloudDataManager.unregisterCallbackForCloudData();
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "PersonalAccountManager unRegisterPaCallbacks mPersonalAccountCloudDataManager");
                }
                if (mIPersonalAccountListenerService != null && mPersonalAccountListener != null) {
                    mIPersonalAccountListenerService.unregisterCallback(mPersonalAccountListener);
                    mIsPaReady = false;
                    mRetryHandler.removeCallbacksAndMessages(null);
                } else if (mIPersonalAccountListenerService == null) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_DISCONN_EXCEPTN,
                            "mIPersonalAccountListenerService is null ");
                } else {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_DISCONN_EXCEPTN,
                            "mPersonalAccountListener is null ");
                }
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("onServiceConnected", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_DISCONN_EXCEPTN, e.getMessage());
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SRV_UNREGISTER_PA_STATUS,
                "mIsPaReady : " + mIsPaReady);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set favorites to Personal Account
     * @param favorites :  Array of source IDs of favorite sources
     * @return int : update status
     */
    public int setFavorites(int[] favorites) {
        TraceLog.entryLog();
        int status = 0;
        try {
            JSONObject jsonObject = new JSONObject();
            String userFavorites;

            for (int i = 0; i < favorites.length; i++) {
                TraceLog.log(Log.INFO, TAG, "favorites " + i + " " + favorites[i]);
                jsonObject.put(FAVORITE_KEY + i, favorites[i]);
            }
            userFavorites = jsonObject.toString();
            status = updatePersonalAccountInfo(Constants.FAVORITE_ORDER_KEY, userFavorites);
        } catch (JSONException e) {
            TraceLog.exceptionLog("setFavorites JSON Exception", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_FAV_FROM_HMI_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to get favorites from Personal Account
     * @param fromCache :  Boolean to get source list from cache or db
     * @return int[] : Array of source IDs of favorite sources
     */
    public int[] getFavorites(boolean fromCache) {
        TraceLog.entryLog();
        JSONObject jsonObject;
        String userFavorite = null;
        if (!fromCache || !mProfileCache.containsKey(Constants.FAVORITE_ORDER_KEY)) {
            userFavorite = getPersonalAccountInfo(Constants.FAVORITE_ORDER_KEY);
        } else {
            userFavorite = mProfileCache.get(Constants.FAVORITE_ORDER_KEY);
        }
        TraceLog.log(Log.INFO, TAG, "userFavorite " + userFavorite);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_FAV_TO_HMI, userFavorite);
        int[] returnVal = null;
        if (userFavorite != null && !userFavorite.equals("")) {
            try {
                jsonObject = new JSONObject(userFavorite);
                int favoriteLength = jsonObject.length();
                int[] favorites = new int[favoriteLength];

                for (int i = 0; i < favoriteLength; i++) {
                    favorites[i] = jsonObject.getInt(FAVORITE_KEY + i);
                }
                returnVal = favorites;
            } catch (JSONException e) {
                TraceLog.exceptionLog("getFavorites JSON Exception", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_FAV_TO_HMI_EXCEPTN, e.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "userFavorite object is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PersonalAccountManager getFavorites userFavorite");
        }
        TraceLog.exitLog();
        return returnVal;
    }

    /**
     * @brief Function to set home screen sources to Personal Account
     * @param sources :  Array of source IDs of home screen sources
     * @return int : update status
     */
    public int setSourceItems(int[] sources) {
        TraceLog.entryLog();
        int status = 0;
        try {
            JSONObject jsonObject = new JSONObject();
            String sourceItems;
            for (int i = 0; i < sources.length; i++) {
                jsonObject.put(SOURCE_KEY + i, sources[i]);
            }
            sourceItems = jsonObject.toString();
            status = updatePersonalAccountInfo(Constants.SOURCE_ORDER_KEY, sourceItems);
        } catch (JSONException e) {
            TraceLog.exceptionLog("setSourceItems JSON Exception", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SET_SRC_ITEMS_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to get sources from Personal Account
     * @param fromCache :  Boolean to get source list from cache or db
     * @return int[] : Array of source IDs of home screen sources
     */
    public int[] getSourceItems(boolean fromCache) {
        TraceLog.entryLog();
        String sources = null;
        if (!fromCache || !mProfileCache.containsKey(Constants.SOURCE_ORDER_KEY)) {
            sources = getPersonalAccountInfo(Constants.SOURCE_ORDER_KEY);
        } else {
            sources = mProfileCache.get(Constants.SOURCE_ORDER_KEY);
        }
        TraceLog.log(Log.INFO, TAG, "sources " + sources);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_GET_SRC_ITEMS, sources);
        int[] returnVal = null;
        if (sources != null && !sources.equals("")) {
            try {
                JSONObject jsonObject = new JSONObject(sources);
                int arrayLength = jsonObject.length();
                int[] sourceArray = new int[arrayLength];

                for (int i = 0; i < arrayLength; i++) {
                    sourceArray[i] = jsonObject.getInt(SOURCE_KEY + i);
                }
                returnVal = sourceArray;

            } catch (JSONException e) {
                TraceLog.exceptionLog("getSourceItems JSON Exception", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_GET_SRC_ITEMS_EXCEPTN, e.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "sources object is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PersonalAccountManager getSourceItems sources");
        }
        TraceLog.exitLog();
        return returnVal;
    }

    /**
     * @brief Function to set last source to Personal Account.
     * @param lastSource : Last source to be set.
     * @return int : update status.
     */
    public int setLastSource(int lastSource) {
        TraceLog.entryLog();
        int status = DEFAULT_INT_VALUE_ZERO;
        TraceLog.log(Log.INFO, TAG, "lastSource:" + lastSource);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_LAST_SOURCE_FROM_HMI, lastSource);
        List<Integer> lastSourceList = getLastSourceList(CONST_FALSE);
        for (int i = Constants.INDEX_ZERO; i < lastSourceList.size(); i++) {
            if (lastSourceList.get(i) == lastSource) {
                lastSourceList.remove(i);
                break;
            }
        }
        lastSourceList.add(INDEX_ZERO, lastSource);
        try {
            JSONObject jsonObject = new JSONObject();
            String lastSourceItems;
            for (int i = INDEX_ZERO; i < lastSourceList.size(); i++) {
                jsonObject.put(SOURCE_KEY + i, lastSourceList.get(i));
            }
            lastSourceItems = jsonObject.toString();
            status = updatePersonalAccountInfo(Constants.LAST_SOURCE_KEY, lastSourceItems);
            TraceLog.log(Log.INFO, TAG, "last source order : " + lastSourceItems);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SET_LAST_SOURCE_ITEMS, lastSourceItems);
        } catch (JSONException e) {
            TraceLog.exceptionLog("setLastSource JSON Exception", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to get last source list from Personal Account.
     * @param fromCache :  Boolean to get source list from cache or db
     * @return List : list of sources in playing order.
     */
    public List<Integer> getLastSourceList(boolean fromCache) {
        TraceLog.entryLog();
        List<Integer> lastSourceList = new ArrayList<>();
        lastSourceList.add(Constants.SourceType.RADIO_FM);
        try {
            String sources = null;
            if (!fromCache || !mProfileCache.containsKey(Constants.LAST_SOURCE_KEY)) {
                sources = getPersonalAccountInfo(Constants.LAST_SOURCE_KEY);
            } else {
                sources = mProfileCache.get(Constants.LAST_SOURCE_KEY);
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_GET_LAST_SOURCE_ITEMS, sources);
            if (sources != null && !sources.isEmpty()) {
                JSONObject jsonObject = new JSONObject(sources);
                lastSourceList.clear();
                for (int i = INDEX_ZERO; i < jsonObject.length(); i++) {
                    lastSourceList.add(i, jsonObject.getInt(SOURCE_KEY + i));
                }
            }
        } catch (JSONException e) {
            TraceLog.exceptionLog("getLastSourceList JSON Exception", e);
        }
        TraceLog.exitLog();
        return lastSourceList;
    }

    /**
     * @brief Method to set CL last active source type information.
     * @param sourceType : source type.
     */
    public void setLastActiveCarLifeSource(int sourceType) {
        TraceLog.entryLog();
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(CL_SOURCE, sourceType);
            String data = jsonObject.toString();
            int status = updatePersonalAccountInfo(Constants.LAST_CL_SOURCE, data);
            TraceLog.log(Log.INFO, TAG, "sourceType data : "
                    + sourceType + "status : " + status);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SET_CL_SOURCE_INFO,
                    "sourceType : " + sourceType);
        } catch (JSONException e) {
            TraceLog.exceptionLog("setLastActiveCarLifeSource JSON Exception", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get last active CL source type.
     * @return source type.
     */
    public int getLastActiveCarLifeSource() {
        TraceLog.entryLog();
        int sourceType = Constants.SourceType.NONE;
        String sources = getPersonalAccountInfo(Constants.LAST_CL_SOURCE);
        if (sources != null && !sources.isEmpty()) {
            try {
                JSONObject jsonObject = new JSONObject(sources);
                sourceType = jsonObject.getInt(CL_SOURCE);
            } catch (JSONException e) {
                TraceLog.exceptionLog("getLastActiveCarLifeSource JSON Exception", e);
            }
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_GET_CL_SOURCE, sourceType);
        TraceLog.exitLog();
        return sourceType;
    }

    /**
     * @brief Method to set last source list to default list
     * @param isAlexaStatusChanged : alexa presence
     */
    private void setSourcesAndFavoritesToDefault(boolean isAlexaStatusChanged) {
        TraceLog.entryLog();
        updatePersonalAccountInfo(Constants.SOURCE_ORDER_KEY, EMPTY_STRING);
        updatePersonalAccountInfo(Constants.FAVORITE_ORDER_KEY, EMPTY_STRING);
        updatePersonalAccountInfo(Constants.LAST_SOURCE_KEY, EMPTY_STRING);
        if (!isAlexaStatusChanged) {
            setMixedPresetListToDefault();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set mixed preset list to default list
     */
    private void setMixedPresetListToDefault() {
        TraceLog.entryLog();
        int status = PERSONAL_ACCOUNT_UPDATE_FAILED;
        if (mAccountChangeStatus != PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING) {
            final Uri contentUri = Uri.parse(Constants.URL_PATH_RADIO);
            ContentValues contentValues = new ContentValues();
            contentValues.put(Constants.COLUMN_DATA_KEY, Constants.PERSONAL_ACNT_KEY_FOR_PRESET);
            contentValues.put(Constants.COLUMN_DATA_VALUE, EMPTY_STRING);
            if (mContext != null) {
                status = mContext.getContentResolver().update(contentUri, contentValues,
                        null, null);
            }  else {
                TraceLog.log(Log.WARN, TAG, "setMixedPresetListToDefault mContext is null");
            }
        }
        TraceLog.log(Log.INFO, TAG, "mixed preset update status : " + status);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set shortcut details in Personal Account.
     * @param shortcutList : List of shortcut to set.
     * @return int : status.
     */
    public int setShortCut(List<ShortcutData> shortcutList) {
        TraceLog.entryLog();
        int status = DEFAULT_INT_VALUE_ZERO;
        try {
            JSONObject jsonObject = new JSONObject();
            String shortCutData;
            for (int i = INDEX_ZERO; i < shortcutList.size(); i++) {
                JSONObject jObj = new JSONObject();
                jObj.put(SHORTCUT_ID_KEY, shortcutList.get(i).getShortcutId());
                jObj.put(SOURCE_TYPE_KEY, shortcutList.get(i).getSourceType());
                jObj.put(WIDGET_SIZE_KEY, shortcutList.get(i).getWidgetSize());
                jsonObject.put(SHORTCUT_KEY + i, jObj);
            }
            shortCutData = jsonObject.toString();
            status = updatePersonalAccountInfo(Constants.SHORTCUTS_KEY, shortCutData);
            TraceLog.log(Log.INFO, TAG, "shortcuts data : "
                    + shortCutData + "status : " + status);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SET_SHORTCUT_DATA, shortCutData);
        } catch (JSONException e) {
            TraceLog.exceptionLog("setShortCut JSON Exception", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to add shortcut to Personal Account.
     * @param shortcutId : shortcut id to be added.
     * @param sourceType : source type to be added.
     * @param widgetSize : widget size to be added.
     */
    public void addShortCut(String shortcutId, int sourceType, String widgetSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "sourceType :" + sourceType
                + " shortcutId : " + shortcutId + " widgetSize: " + widgetSize);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_ADD_SHORTCUT_DATA, sourceType);
        List<ShortcutData> shortcutList = getShortcutList(CONST_FALSE);
        for (int i = Constants.INDEX_ZERO; i < shortcutList.size(); i++) {
            ShortcutData shortcutData = shortcutList.get(i);
            if (shortcutData != null && shortcutData.getSourceType() != INVALID_VALUE
                    && shortcutData.getSourceType() == sourceType) {
                shortcutList.remove(i);
                break;
            }
        }
        shortcutList.add(new ShortcutData(sourceType, shortcutId, widgetSize));
        if (mAccountChangeStatus != PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING) {
            setShortCut(shortcutList);
        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_ADD_SHORTCUT_DATA, "storeShortcutPAnotReady : "
                    + "shortcutId :" + shortcutId + "sourceType:" + sourceType
                    + " widgetSize: " + widgetSize);
            mWidgetshortcuts.add(new ShortcutData(sourceType, shortcutId, widgetSize));
        }
    }


    /**
     * @brief Function to remove shortcut from Personal Account.
     * @param shortcutId : shortcut id to be removed
     */
    public void removeShortCut(String shortcutId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "shortcutId :" + shortcutId);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_REMOVE_SHORTCUT_DATA, shortcutId);
        List<ShortcutData> shortcutList = getShortcutList(CONST_FALSE);
        for (int i = Constants.INDEX_ZERO; i < shortcutList.size(); i++) {
            ShortcutData shortcutData = shortcutList.get(i);
            if (shortcutData != null && shortcutData.getShortcutId() != null
                    && shortcutData.getShortcutId().equals(shortcutId)) {
                shortcutList.remove(i);
                break;
            }
        }
        setShortCut(shortcutList);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get shortcut list from Personal Account.
     * @param fromCache :  Boolean to get source list from cache or db
     * @return List : list of shortcuts
     */
    public List<ShortcutData> getShortcutList(boolean fromCache) {
        TraceLog.entryLog();
        List<ShortcutData> shortcutList = new ArrayList<>();
        try {
            String sources = null;
            if (!fromCache || !mProfileCache.containsKey(Constants.SHORTCUTS_KEY)) {
                sources = getPersonalAccountInfo(Constants.SHORTCUTS_KEY);
            } else {
                sources = mProfileCache.get(Constants.SHORTCUTS_KEY);
            }
            TraceLog.log(Log.INFO, TAG, "shortcut list : " + sources);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_GET_SHORTCUT_DATA, sources);
            if (sources != null && !TextUtils.isEmpty(sources)) {
                JSONObject jsonObject = new JSONObject(sources);
                for (int i = INDEX_ZERO; i < jsonObject.length(); i++) {
                    ShortcutData shortcutData;
                    JSONObject jObj = jsonObject.getJSONObject(SHORTCUT_KEY + i);
                    if (jObj != null) {
                        shortcutData = new ShortcutData(jObj.getInt(SOURCE_TYPE_KEY),
                                jObj.getString(SHORTCUT_ID_KEY), jObj.getString(WIDGET_SIZE_KEY));
                        shortcutList.add(shortcutData);
                    }
                }
            }
        } catch (JSONException e) {
            TraceLog.exceptionLog("getShortcutList JSON Exception", e);
        }
        TraceLog.exitLog();
        return shortcutList;
    }

    /**
     * @brief Function to get last source from Personal Account.
     * @return int : Last source from DB.
     */
    public int getLastSource() {
        TraceLog.entryLog();
        int lastSource = Constants.SourceType.RADIO_FM;
        String lastSourceList = getPersonalAccountInfo(Constants.LAST_SOURCE_KEY);
        if (lastSourceList != null && !lastSourceList.isEmpty()) {
            try {
                JSONObject jsonObject = new JSONObject(lastSourceList);
                lastSource = jsonObject.getInt(SOURCE_KEY + INDEX_ZERO);
            } catch (JSONException e) {
                TraceLog.exceptionLog("getLastSource JSON Exception", e);
            }

        }
        TraceLog.exitLog();
        return lastSource;
    }

    /**
     * @brief Method to initialize Personal account manager settings when reset to default
     */
    public void resetToDefault() {
        TraceLog.entryLog();
        if (mUserSettings != null) {
            mUserSettings = new UserSettings();
            updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        } else {
            TraceLog.log(Log.WARN, TAG, "mUserSettings object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize Personal account manager settings
     */
    public void initSettings() {
        TraceLog.entryLog();
        String value = getPersonalAccountInfo(Constants.SETTINGS_KEY);
        if (TextUtils.isEmpty(value)) {
            UserSettings personalAccountSettings = new UserSettings();
            updatePersonalAccountInfo(SETTINGS_KEY, personalAccountSettings.toString());
            mUserSettings = personalAccountSettings;
        } else {
            mUserSettings = new UserSettings(value);
        }
        equateUserSettingsAndMediaSettings();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize Personal account manager cache data
     */
    public void initProfileCache() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_INIT_PROFILE, "start");
        mProfileCache.clear();
        mProfileCache.put(Constants.SOURCE_ORDER_KEY, getPersonalAccountInfo(Constants.SOURCE_ORDER_KEY));
        mProfileCache.put(Constants.FAVORITE_ORDER_KEY, getPersonalAccountInfo(Constants.FAVORITE_ORDER_KEY));
        mProfileCache.put(Constants.LAST_SOURCE_KEY, getPersonalAccountInfo(Constants.LAST_SOURCE_KEY));
        mProfileCache.put(Constants.SHORTCUTS_KEY, getPersonalAccountInfo(Constants.SHORTCUTS_KEY));
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_INIT_PROFILE, "end");
        TraceLog.exitLog();
    }

    /**
     * @brief Sets balance and fade values to Personal Account
     * @param balance : balance value of balance and fade
     * @param fade : fade value of balance and fade
     * @return int : update status
     */
    public int setBalanceFadeValues(int balance, int fade, float balancePixelPosition,
                                    float fadePixelPosition) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Set Balance Fade Values balance "
                + balance + " fade" + fade);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_BAL_FADE_FROM_HMI,
                new Integer[]{balance, fade});
        mUserSettings.mBalance = balance;
        mUserSettings.mFade = fade;
        mUserSettings.mBalancePixelPosition = balancePixelPosition;
        mUserSettings.mFadePixelPosition = fadePixelPosition;
        getMediaSettingsManager().getMediaSettingsValues().setBalance(balance);
        getMediaSettingsManager().getMediaSettingsValues().setFade(fade);
        getMediaSettingsManager().getMediaSettingsValues().setBalancePixelPosition(balancePixelPosition);
        getMediaSettingsManager().getMediaSettingsValues().setFadePixelPosition(fadePixelPosition);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Sets balance value to Personal Account
     * @param balance : balance value of balance and fade
     * @return int : update status
     */
    public int setBalanceValue(int balance) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "balance :" + balance);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_BAL_FROM_HMI, balance);
        mUserSettings.mBalance = balance;
        getMediaSettingsManager().getMediaSettingsValues().setBalance(balance);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Sets fade value to Personal Account
     * @param fade : fade value of balance and fade
     * @return int : update status
     */
    public int setFadeValue(int fade) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "fade :" + fade);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_FADE_FROM_HMI, fade);
        mUserSettings.mFade = fade;
        getMediaSettingsManager().getMediaSettingsValues().setFade(fade);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Sets balance pixel position
     * @param balancePixelPosition : balancePixelPosition
     * @return int : update status
     */
    public int setBalancePixelPosition(float balancePixelPosition) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "balancePixelPosition :" + balancePixelPosition);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_BAL_PIXEL_FROM_HMI, new Float[]{balancePixelPosition});
        mUserSettings.mBalancePixelPosition = balancePixelPosition;
        getMediaSettingsManager().getMediaSettingsValues().setBalancePixelPosition(balancePixelPosition);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Sets fade pixel position
     * @param fadePixelPosition : fadePixelPosition
     * @return int : update status
     */
    public int setFadePixelPosition(float fadePixelPosition) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "fadePixelPosition :" + fadePixelPosition);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_FADE_PIXEL_FROM_HMI, new Float[]{fadePixelPosition});
        mUserSettings.mFadePixelPosition = fadePixelPosition;
        getMediaSettingsManager().getMediaSettingsValues().setFadePixelPosition(fadePixelPosition);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Sets Volume Adjustment Features
     * @param volumeGroup : volume group
     * @param volumeAdjustmentValue : volumeAdjustment value
     * @return int : update status
     */
    public int setVolumeAdjustmentFeatures(int volumeGroup, int volumeAdjustmentValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "volumeAdjustment value :" + volumeAdjustmentValue);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_SET_VOL_ADJ_FEATURES,
                new Integer[]{volumeGroup, volumeAdjustmentValue});
        switch (volumeGroup) {
            case AudioModeManager.VOLUME_GROUP_ENTERTAINMENT :
                mUserSettings.mVolumeAdjustmentMedia = volumeAdjustmentValue;
                getMediaSettingsManager().getMediaSettingsValues()
                        .setVolumeAdjustmentEntertainment(volumeAdjustmentValue);
                break;
            case AudioModeManager.VOLUME_GROUP_PHONE :
                mUserSettings.mVolumeAdjustmentPhone = volumeAdjustmentValue;
                getMediaSettingsManager().getMediaSettingsValues()
                        .setVolumeAdjustmentPhone(volumeAdjustmentValue);
                break;
            case AudioModeManager.VOLUME_GROUP_NAVIGATION :
                mUserSettings.mVolumeAdjustmentNavigation = volumeAdjustmentValue;
                getMediaSettingsManager().getMediaSettingsValues()
                        .setVolumeAdjustmentNavigation(volumeAdjustmentValue);
                break;
            case AudioModeManager.VOLUME_GROUP_VR :
                mUserSettings.mVolumeAdjustmentVoiceRecognition = volumeAdjustmentValue;
                getMediaSettingsManager().getMediaSettingsValues()
                        .setVolumeAdjustmentVoiceRecognition(volumeAdjustmentValue);
                break;
            case AudioModeManager.VOLUME_GROUP_RINGTONE :
                mUserSettings.mVolumeAdjustmentRingTone = volumeAdjustmentValue;
                getMediaSettingsManager().getMediaSettingsValues()
                        .setVolumeAdjustmentRingtone(volumeAdjustmentValue);
                break;
            default :
                TraceLog.log(Log.ERROR, TAG, "Invalid Volume Group");
                break;
        }
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }


    /**
     * @brief Method to set auto play status.
     * @param autoPlay : auto play status
     * @return int : update status
     */
    public int setAutoPlay(int autoPlay) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "autoPlay: " + autoPlay);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_AUTO_PLAY, autoPlay);
        mUserSettings.mAutoPlay = autoPlay;
        getMediaSettingsManager().getMediaSettingsValues().setAutoPlay(autoPlay);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to set surround sound to Personal Account
     * @param surroundSound : Surround sound status
     * @return int : update status
     */
    public int setSurroundSound(int surroundSound) {
        TraceLog.entryLog();
        mUserSettings.mSurroundSoundStatus = surroundSound;
        TraceLog.log(Log.INFO, TAG, "surroundSound: " + surroundSound);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SUR_SOUND, surroundSound);
        getMediaSettingsManager().getMediaSettingsValues().setSurroundSound(surroundSound);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to set speed adjusted volume to Personal Account
     * @param volume : Speed adjusted volume
     * @return int : update status
     */
    public int setSpeedAdjustedVolume(int volume) {
        TraceLog.entryLog();
        mUserSettings.mSpeedAdjVolume = volume;
        TraceLog.log(Log.INFO, TAG, "speedAdjustedVolume: " + volume);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_SPEED_ADJ_VOL, volume);
        getMediaSettingsManager().getMediaSettingsValues().setSpeedAdjVol(volume);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to set last bass value to Personal Account
     * @param bassValue : Last bass value to be set
     * @return int : update status
     */
    public int setLastBassValue(int bassValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "bassValue:" + bassValue);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_BASS, bassValue);
        mUserSettings.mBass = bassValue;
        getMediaSettingsManager().getMediaSettingsValues().setBass(bassValue);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to set last middle value to Personal Account
     * @param midValue : Last middle value to be set
     * @return int : update status
     */
    public int setLastMiddleValue(int midValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "midValue:" + midValue);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_MID, midValue);
        mUserSettings.mMiddle = midValue;
        getMediaSettingsManager().getMediaSettingsValues().setMiddle(midValue);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to set last treble value to Personal Account
     * @param trebleValue : Last treble value to be set
     * @return int : update status
     */
    public int setLastTrebleValue(int trebleValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "trebleValue:" + trebleValue);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_TREB, trebleValue);
        mUserSettings.mTreble = trebleValue;
        getMediaSettingsManager().getMediaSettingsValues().setTreble(trebleValue);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to set last Aux volume offset value to Personal Account
     * @param auxOffsetVolume : Last aux offset value to be set
     * @return int : update status
     */
    public int setLastAuxVolumeOffset(int auxOffsetVolume) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "auxOffsetVolume:" + auxOffsetVolume);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_AUX_VOL, auxOffsetVolume);
        mUserSettings.mAuxVolume = auxOffsetVolume;
        getMediaSettingsManager().getMediaSettingsValues().setAuxVolume(auxOffsetVolume);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to set last loudness value to Personal Account
     * @param loudnessValue : Last loudness value to be set
     * @return int : update status
     */
    public int setLastLoudnessValue(int loudnessValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "loudnessValue:" + loudnessValue);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_LOUD, loudnessValue);
        mUserSettings.mLoudness = loudnessValue;
        getMediaSettingsManager().getMediaSettingsValues().setLoudness(loudnessValue);
        int status = updatePersonalAccountInfo(SETTINGS_KEY, mUserSettings.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     *  @brief Method to update source list and favorite list based on Alexa presence
     */
    public void updateSourcesAndFavoritesBasedOnAlexaPresence() {
        TraceLog.entryLog();
        int alexaPresence = Constants.AlexaPresence.ABSENT;
        VehicleConfig vehicleConfig = mMediaConfigManager.getVehicleConfig();
        if (vehicleConfig != null) {
            alexaPresence = vehicleConfig.getAlexaPresence();
        } else {
            TraceLog.log(Log.INFO, TAG,
                    "updateSourcesAndFavoritesBasedOnAlexaPresence vehicleConfig is null");
        }
        TraceLog.log(Log.INFO, TAG,
                "updateSourcesAndFavoritesBasedOnAlexaPresence alexaPresence: " + alexaPresence);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_UPDATE_SRC_BASED_ALEXA_PRESENCE, alexaPresence);
        int[] sourceItemsArray = getSourceItems(CONST_FALSE);
        List<Integer> sourceItemsList = getSourceList(sourceItemsArray);
        if (sourceItemsList != null) {
            TraceLog.log(Log.INFO, TAG, "updateSourcesAndFavoritesBasedOnAlexaPresence"
                    + " sourceItemsList: " + sourceItemsList.toString());
            if ((alexaPresence == Constants.AlexaPresence.PRESENT
                    && !sourceItemsList.contains(Constants.SourceType.ALEXA))
                    || (alexaPresence == Constants.AlexaPresence.ABSENT
                    && sourceItemsList.contains(Constants.SourceType.ALEXA))) {
                TraceLog.log(Log.INFO, TAG, "Alexa presence mismatch");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_UPDATE_SRC_BASED_ALEXA_PRESENCE_MISMATCH);
                setSourcesAndFavoritesToDefault(true);
                MediaServiceManager.getMediaServiceManager().notifyAlexaPresenceChange(alexaPresence);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "updateSourcesAndFavoritesBasedOnAlexaPresence sourceItemsList is null");
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief Method to update source list and favorite list based on DAB presence
     */
    public void updateSourcesAndFavoritesBasedOnDabPresence() {
        TraceLog.entryLog();
        boolean dabPresence = false;
        VehicleConfig vehicleConfig = mMediaConfigManager.getVehicleConfig();
        if (vehicleConfig != null) {
            dabPresence = vehicleConfig.getDabPresence();
        } else {
            TraceLog.log(Log.INFO, TAG, "updateSourcesAndFavoritesBasedOnDabPresence vehicleConfig is null");
        }
        TraceLog.log(Log.INFO, TAG, "Dab feature presence : " + dabPresence);

        int[] sourceItemsArray = getSourceItems(CONST_FALSE);
        List<Integer> sourceItemsList = getSourceList(sourceItemsArray);
        if (sourceItemsList != null) {
            TraceLog.log(Log.INFO, TAG, "updateSourcesAndFavoritesBasedOnDabPresence "
                    + "Feature presence in profile: " + sourceItemsList.toString());
            if ((dabPresence && !sourceItemsList.contains(Constants.SourceType.DAB))
                    || (!dabPresence && sourceItemsList.contains(Constants.SourceType.DAB))) {
                TraceLog.log(Log.INFO, TAG, "Dab feature presence mismatch");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_DAB_FEATURE_PRESENCE_MISMATCH);
                setSourcesAndFavoritesToDefault(false);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_DAB_PRESENCE_NOTIFIED);
                MediaServiceManager.getMediaServiceManager().notifyDabPresenceChanged(dabPresence);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "updateSourcesAndFavoritesBasedOnDabPresence sourceItemsList is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update source list and favorite list based on PROXI settings
     */
    public void updateSourcesAndFavoritesBasedOnProxy() {
        TraceLog.entryLog();
        VehicleConfig vehicleConfig = mMediaConfigManager.getVehicleConfig();
        boolean auxPresence = false;
        boolean sxmPresence = false;
        int usbPresence = DEFAULT_INT_VALUE_ZERO;
        if (vehicleConfig != null) {
            auxPresence = vehicleConfig.getAuxPresence() == Constants.AuxPresence.PRESENT;
            sxmPresence = vehicleConfig.getSiriusxmPresence();
            usbPresence = vehicleConfig.getUsbPresence();
        } else {
            TraceLog.log(Log.INFO, TAG, "updateSourcesAndFavoritesBasedOnProxy vehicleConfig is null");
        }
        TraceLog.log(Log.INFO, TAG, "Feature presence : " + auxPresence + ":" + sxmPresence);

        int[] sourceItemsArray = getSourceItems(CONST_FALSE);
        List<Integer> sourceItemsList = getSourceList(sourceItemsArray);
        if (sourceItemsList != null) {
            TraceLog.log(Log.INFO, TAG, "updateSourcesAndFavoritesBasedOnProxy Feature"
                    + " presence in profile: " + sourceItemsList.toString());

            boolean usbFeaturePresenceMismatch = false;
            if ((usbPresence == Constants.UsbPresence.ABSENT
                    && (sourceItemsList.contains(Constants.SourceType.USB1)
                    || sourceItemsList.contains(Constants.SourceType.USB2)))
                    || (usbPresence == Constants.UsbPresence.USB_1
                    && (!sourceItemsList.contains(Constants.SourceType.USB1)
                    || sourceItemsList.contains(Constants.SourceType.USB2)))
                    || (usbPresence == Constants.UsbPresence.USB_2
                    && (!sourceItemsList.contains(Constants.SourceType.USB1)
                    || !sourceItemsList.contains(Constants.SourceType.USB2)))) {
                TraceLog.log(Log.INFO, TAG, "Usb feature presence mismatch");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_USB_FEATURE_PRESENCE_MISMATCH);
                usbFeaturePresenceMismatch = true;
            }

            if (((auxPresence && !sourceItemsList.contains(Constants.SourceType.AUX))
                    || (!auxPresence && sourceItemsList.contains(Constants.SourceType.AUX)))
                    || ((sxmPresence && !sourceItemsList.contains(Constants.SourceType.SIRIUS_XM))
                    || (!sxmPresence && sourceItemsList.contains(Constants.SourceType.SIRIUS_XM)))
                    || usbFeaturePresenceMismatch) {
                TraceLog.log(Log.INFO, TAG, "Feature presence mismatch");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_FEATURE_PRESENCE_MISMATCH);
                setSourcesAndFavoritesToDefault(false);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "updateSourcesAndFavoritesBasedOnProxy sourceItemsList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method that equates the mUserSettings and mMediaSettingsValue
     */
    public void equateUserSettingsAndMediaSettings() {
        TraceLog.entryLog();
        getMediaSettingsManager().getMediaSettingsValues().setBalance(mUserSettings.mBalance);
        getMediaSettingsManager().getMediaSettingsValues().setFade(mUserSettings.mFade);
        getMediaSettingsManager().getMediaSettingsValues().setBass(mUserSettings.mBass);
        getMediaSettingsManager().getMediaSettingsValues().setMiddle(mUserSettings.mMiddle);
        getMediaSettingsManager().getMediaSettingsValues().setTreble(mUserSettings.mTreble);
        getMediaSettingsManager().getMediaSettingsValues().setSurroundSound(mUserSettings.mSurroundSoundStatus);
        getMediaSettingsManager().getMediaSettingsValues().setSpeedAdjVol(mUserSettings.mSpeedAdjVolume);
        getMediaSettingsManager().getMediaSettingsValues().setLoudness(mUserSettings.mLoudness);
        getMediaSettingsManager().getMediaSettingsValues().setAuxVolume(mUserSettings.mAuxVolume);
        getMediaSettingsManager().getMediaSettingsValues().setAutoPlay(mUserSettings.mAutoPlay);
        getMediaSettingsManager().getMediaSettingsValues().setBalancePixelPosition(mUserSettings.mBalancePixelPosition);
        getMediaSettingsManager().getMediaSettingsValues().setFadePixelPosition(mUserSettings.mFadePixelPosition);
        getMediaSettingsManager().getMediaSettingsValues().setVolumeAdjustmentEntertainment(mUserSettings
                .mVolumeAdjustmentMedia);
        getMediaSettingsManager().getMediaSettingsValues().setVolumeAdjustmentPhone(mUserSettings
                .mVolumeAdjustmentPhone);
        getMediaSettingsManager().getMediaSettingsValues().setVolumeAdjustmentNavigation(mUserSettings
                .mVolumeAdjustmentNavigation);
        getMediaSettingsManager().getMediaSettingsValues().setVolumeAdjustmentVoiceRecognition(mUserSettings
                .mVolumeAdjustmentVoiceRecognition);
        getMediaSettingsManager().getMediaSettingsValues().setVolumeAdjustmentRingtone(mUserSettings
                .mVolumeAdjustmentRingTone);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to update Current Personal Account Info.
     * @param key  : key to be passed to Personal Account Url
     * @param value  : value to be passed to Personal Account Url
     * @return int : update status
     */
    public int updatePersonalAccountInfo(String key, String value) {
        TraceLog.entryLog();
        int status = PERSONAL_ACCOUNT_UPDATE_FAILED;
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_PA_INFO_UPDATE, key);
        if ((mAccountChangeStatus != PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING)
                && (mAccountChangeStatus != PersonalAccountListenerConstants.OperationStatus.ACCOUNT_SWITCHING)) {
            final Uri contentUri = Uri.parse(Constants.URL_PATH_MEDIA);
            ContentValues contentValues = new ContentValues();
            contentValues.put(Constants.COLUMN_DATA_KEY, key);
            contentValues.put(Constants.COLUMN_DATA_VALUE, value);
            if (mContext != null) {
                status = mContext.getContentResolver().update(contentUri, contentValues,
                        null, null);
            } else {
                TraceLog.log(Log.WARN, TAG, "updatePersonalAccountInfo mContext is null");
            }
            if (status != PERSONAL_ACCOUNT_UPDATE_FAILED) {
                mProfileCache.put(key, value);
            }
            TraceLog.log(Log.INFO, TAG, "status :" + status);
        }
        TraceLog.log(Log.INFO, TAG, "updatePersonalAccountInfo : " + value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_PA_INFO_UPDATE, value);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used to get Current Personal Account Info.
     * @param key  : key to be passed to Personal Account Url
     * @return String : personal account details for key
     */
    public String getPersonalAccountInfo(String key) {
        TraceLog.entryLog();
        String accountValue = "";
        if (mAccountChangeStatus != PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING) {
            final Uri contentUri = Uri.parse(Constants.URL_PATH_MEDIA);
            Cursor cursor = null;
            try {
                if (mContext != null) {
                    cursor = mContext.getContentResolver().query(contentUri, null,
                            null, new String[]{key}, null);
                } else {
                    TraceLog.log(Log.WARN, TAG, "getPersonalAccountInfo mContext is null");
                }
                if (cursor != null && cursor.moveToFirst()) {
                    String value = cursor.getString(cursor.getColumnIndex(Constants
                            .COLUMN_DATA_VALUE));
                    accountValue = accountValue + value;
                } else {
                    if (!MediaServiceManager.getMediaServiceManager().isMediaServiceReady()
                            && mProfileCache.containsKey(key)) {
                        accountValue = mProfileCache.get(key);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Service is ready or cache empty");
                    }
                    TraceLog.log(Log.INFO, TAG, "accountValue: " + accountValue);
                    mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_PA_INFO_CUR_INVALD);
                }
            } catch (IllegalStateException exception) {
                TraceLog.exceptionLog(" getPersonalAccountInfo db exception: ", exception);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_PA_INFO_EXCEPTION, exception.getMessage());
            } finally {
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "account not changed");
        }
        mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PA_MGR_ACCOUNT_VAL, accountValue);
        TraceLog.log(Log.INFO, TAG, "value :" + accountValue);
        TraceLog.exitLog();
        return accountValue;
    }

    /**
     * @brief Method for binding Personal Account service.
     */
    private void bindService() {
        TraceLog.entryLog();
        Intent profileServiceIntent = new Intent();
        profileServiceIntent.setAction(PersonalAccountListenerConstants.SERVICE_BIND_ACTION);
        profileServiceIntent.setClassName(PersonalAccountListenerConstants
                .PROFILE_SERVICE_PACKAGE_NAME, PersonalAccountListenerConstants
                .PROFILE_SERVICE_PACKAGE_NAME + PersonalAccountListenerConstants
                .PROFILE_SERVICE_CLASS_NAME);
        profileServiceIntent.putExtra(PersonalAccountListenerConstants.BINDER_TYPE,
                PersonalAccountListenerConstants.BINDER_DEFAULT_TYPE);
        boolean bRet = Constants.CONST_FALSE;
        if (mContext != null) {
            bRet = mContext.bindService(profileServiceIntent,
                    mServiceConnection, Context.BIND_AUTO_CREATE);
        }  else {
            TraceLog.log(Log.WARN, TAG, "bindService mContext is null");
        }
        if (bRet) {
            TraceLog.log(Log.INFO, TAG, "bind success");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_BIND_SUCCESS);
        } else {
            TraceLog.log(Log.INFO, TAG, "bind fail");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_BIND_FAIL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get source item list
     * @param sourceArray : source items array
     * @return ListInteger : source item list
     */
    private List<Integer> getSourceList(int[] sourceArray) {
        TraceLog.entryLog();
        List<Integer> sourceList = null;
        if (sourceArray != null) {
            sourceList = Arrays.stream(sourceArray).boxed().collect(Collectors.toList());
        } else {
            TraceLog.log(Log.INFO, TAG, "sourceItemsArray is null");
        }
        TraceLog.exitLog();
        return sourceList;
    }

    /**
     * Listener interface to be implemented for onState change notifications
     */
    public interface IPersonalAccListener {
        /**
         * @brief Function which will be invoked when there is a account switched
         * @param updateStatus : Variable to indicate the status of update.
         */
        void notifyPersonalAccountChange(int updateStatus);

        /**
         * @brief Function which will be invoked when service is connected
         */
        void notifyServiceConnected();

        /**
         * @brief Function which will be invoked when account loaded callback is received
         */
        void notifyAccountLoaded();

    }

    /**
     * @brief Method to update when personalAccount data is loaded.
     */
    private void personalAccountDataLoaded() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_LOADED);
        if (mPaServiceHandlerThread == null) {
            mPaServiceHandlerThread = new HandlerThread("PowerServiceHandlerThread");
            mPaServiceHandlerThread.start();
            mPaServiceHandler = new Handler(mPaServiceHandlerThread.getLooper());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_LOADED, "Creating Thread");
            TraceLog.log(Log.INFO, TAG, "Creating Thread!");
        } else if (mPaServiceHandlerThread.getState() == Thread.State.NEW) {
            mPaServiceHandlerThread.start();
            mPaServiceHandler = new Handler(mPaServiceHandlerThread.getLooper());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_LOADED, "Thread.State.NEW");
            TraceLog.log(Log.INFO, TAG, "Thread State = NEW");
        } else if (mPaServiceHandlerThread.getState() == Thread.State.WAITING) {
            mPaServiceHandler = new Handler(mPaServiceHandlerThread.getLooper());
            TraceLog.log(Log.INFO, TAG, "Thread State = WAITING");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_LOADED, "Thread.State.WAITING");
        } else if (mPaServiceHandlerThread.getState() == Thread.State.TERMINATED) {
            mPaServiceHandlerThread = null;
            mPaServiceHandlerThread = new HandlerThread("PowerServiceHandlerThread");
            mPaServiceHandlerThread.start();
            mPaServiceHandler = new Handler(mPaServiceHandlerThread.getLooper());
            TraceLog.log(Log.INFO, TAG, "Thread State = TERMINATED");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_LOADED, "Thread.State.TERMINATED");
        }  else {
            TraceLog.log(Log.INFO, TAG, "Invalid thread state");
        }

        if (mPaServiceHandler != null) {
            mPaServiceHandler.post(this::updatePersonalAccountConnected);
        } else {
            TraceLog.log(Log.ERROR, TAG, "mPowerServiceHandler is null!");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to notifyAccountLoaded to MediaServiceManager.
     */
    private void updatePersonalAccountConnected() {
        if (mPersonalAccListener != null) {
            mIsDataLoaded = true;
            initSettings();
            updateSourcesAndFavoritesBasedOnProxy();
            initProfileCache();
            mPersonalAccListener.notifyAccountLoaded();
        }
    }

    /**
     * @brief Method to check whether PA is ready.
     */
    public void checkIsPersonalAccountReady() {
        TraceLog.entryLog();
        if (mRetryAction == null) {
            mRetryAction = () -> {
                try {
                    synchronized (mCheckPaReady) {
                        if (mIPersonalAccountListenerService != null) {
                            boolean isPaInitialised = mIPersonalAccountListenerService.isPersonalAccountInitialised();
                            if (!isPaInitialised && mRetryCount < PA_RETRY_COUNT) {
                                mLogUtility.info(MediaServiceLogIds.MEDIA_IS_PA_READY, "mRetryCount : " + mRetryCount);
                                mRetryHandler.postDelayed(mRetryAction, RETRY_DELAY);
                                mRetryCount++;
                            } else if (isPaInitialised) {
                                if (mRetryHandler != null) {
                                    mRetryHandler.removeCallbacksAndMessages(null);
                                }
                                mLogUtility.info(MediaServiceLogIds.MEDIA_IS_PA_READY, "PA success : " + mIsPaReady);
                                TraceLog.log(Log.INFO, TAG, "PA is success");
                                if (!mIsPaReady) {
                                    mLogUtility.info(MediaServiceLogIds.MEDIA_IS_PA_READY, "registering PA Callbacks");
                                    registerPaCallbacks();
                                    mPersonalAccountCloudDataManager.init(mIPersonalAccountListenerService);
                                }
                            } else {
                                if (mRetryHandler != null) {
                                    mRetryHandler.removeCallbacksAndMessages(null);
                                }
                                TraceLog.log(Log.INFO, TAG, "PA failed");
                                mLogUtility.info(MediaServiceLogIds.MEDIA_IS_PA_READY, "PA failed");
                            }
                        } else {
                            if (mRetryHandler != null) {
                                mRetryHandler.removeCallbacksAndMessages(null);
                            }
                            mLogUtility.info(MediaServiceLogIds.MEDIA_IS_PA_READY,
                                    "mIPersonalAccountListenerService is null");
                        }
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog(JSON_EXCEPTION, e);
                }
            };
        }
        mRetryHandler.post(mRetryAction);
        TraceLog.exitLog();
    }
}