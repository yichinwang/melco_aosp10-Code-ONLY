/**
 * @file        RecentCallsManager.java
 * @brief       This class is used for recents fetching operations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.recents;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.provider.CallLog;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used for recents list related operations such as recents list fetching, count etc.
 */
public class RecentCallsManager implements RecentsListObserver.IChangeListener {


    /**
     * String for printing log message.
     */
    private static final String LOG_MSG_EXCEPTION = "Exception occurred!!";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_DEVICE_AVAILABLE = " is already available";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_RECENTLIST = "recentsList ";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_RECENTS_COUNT = "recentsCount_";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_RECENTS_HASMAP = "mRecentsHashMap doesn't ";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_CONTAINS = "contains ";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_DEVICE_SERVICE_STATUS = "DeviceServiceStatus is null!";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * PhoneServiceUtilities instance.
     */
    private PhoneServiceUtilities mPhoneServiceUtilities;

    /**
     * Variable used for storing device id.
     */
    private String mDeviceId;

    /**
     * Instance of RecentsListProviderManager class.
     */
    private final RecentsListProviderManager mRecentsListProviderManager;

    /**
     * Instance of RecentsListObserver class.
     */
    private final RecentsListObserver mRecentsListObserver;

    /**
     * Instance of IDeviceManagerServiceStatus.
     */
    private IDeviceManagerServiceStatus mDeviceServiceStatus;

    /**
     * HashMap used for storing device id and recents list.
     */
    private ConcurrentHashMap<String, List<RecentData>> mRecentsHashMap = new ConcurrentHashMap<>();

    /**
     * HashMap used for storing device id and recents  missed list.
     */
    private ConcurrentHashMap<String, List<RecentData>> mRecentsMissedHashMap = new ConcurrentHashMap<>();

    /**
     * HashMap used for storing device id and recents  incoming list.
     */
    private ConcurrentHashMap<String, List<RecentData>> mRecentsIncomingHashMap = new ConcurrentHashMap<>();

    /**
     * HashMap used for storing device id and recents outgoing list.
     */
    private ConcurrentHashMap<String, List<RecentData>> mRecentsOutgoingHashMap = new ConcurrentHashMap<>();

    /**
     * Map used for outgoing call end received status.
     */
    private HashMap<String, Boolean> mOutgoingCallEndReceivedMap = new HashMap<>();

    /**
     * Map used for incoming call end received status.
     */
    private HashMap<String, Boolean> mIncomingCallEndReceivedMap = new HashMap<>();

    /**
     * Map used for contact download completion status.
     */
    private HashMap<String, Boolean> mContactsDownloadCompleteStatus = new HashMap<>();

    /**
     * Map used to perform save call log task
     */
    private ConcurrentHashMap<String, SaveCallLogDataTask> mSaveCallLogDataTaskMap = new ConcurrentHashMap<>();

    /**
     * Map used to save download states
     */
    private HashMap<String, Integer> mDownloadStateMap = new HashMap<>();

    /**
     * @brief Constructor for RecentCallsManager.
     * @param context : Context of using class.
     * @param deviceServiceStatus : Instance of IDeviceManagerServiceStatus.
     */
    public RecentCallsManager(Context context,
                              IDeviceManagerServiceStatus deviceServiceStatus) {
        TraceLog.entryLog();
        mContext = context;
        mPhoneServiceUtilities = new PhoneServiceUtilities(mContext);
        mRecentsListObserver = new RecentsListObserver(mContext, this);
        mRecentsListProviderManager = new RecentsListProviderManager(mContext);
        mDeviceServiceStatus = deviceServiceStatus;
        mRecentsListObserver.startRecentObserver();
        init();
        sLogerInstance.info(PhoneServiceLogIds.PS_RCM_CONSTRUCTOR);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for nofifying recents model class when a change is happened
     *        in recents list.
     */
    @Override
    public void onRecentsListChanged() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_RCM_ON_RECENT_LIST_CHANGED);
        updateRecentsList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for deleting the recent data.
     * @param deviceId : Represents deviceid.
     */
    public void deleteRecentsData(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId =" + deviceId);
        mRecentsListProviderManager.deleteRecentData(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check whether the connection status and download recents data.
     */
    public void updateRecentsList() {
        TraceLog.entryLog();
        if (mDeviceServiceStatus != null) {
            List<DeviceData> list = mDeviceServiceStatus.getConnectedDeviceList(
                    PhoneServiceConstants.PBAP_PROFILE);

            if (list != null && !list.isEmpty()) {
                sLogerInstance.info(PhoneServiceLogIds.PS_RCM_UPDATE_RECENT_LIST_CALL_LIST_SIZE, list.size(),
                        "list" + list.size());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "list" + list.size());
                for (DeviceData data : list) {
                    String deviceId = data.getDeviceId();
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_DATA, deviceId);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "data "
                            + deviceId);

                    if (null == mRecentsHashMap.get(deviceId)) {
                        mRecentsHashMap.put(deviceId, new ArrayList<>());
                    } else {
                        sLogerInstance.info(PhoneServiceLogIds
                                        .PS_RCM_UPDATE_RECENT_LIST_DEVICE_ID, deviceId);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, deviceId
                                + LOG_DEVICE_AVAILABLE);
                    }

                    // Recent list is displayed as Missed, Incoming and Outgoing in Wl devices.
                    if (PhoneServiceUtilities.isWlVariant(mContext)) {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, deviceId
                                + " Current device is WLVariant");
                        sLogerInstance.info(PhoneServiceLogIds
                                                    .DEVICE_VARIANT_TYPE_WL, deviceId);
                        if (null != mRecentsIncomingHashMap && null == mRecentsIncomingHashMap
                                .get(deviceId)) {
                            mRecentsIncomingHashMap.put(deviceId, new
                                    ArrayList<>());
                        } else if (null != mRecentsOutgoingHashMap && null == mRecentsOutgoingHashMap
                                .get(deviceId)) {
                            mRecentsOutgoingHashMap.put(deviceId, new
                                    ArrayList<>());
                        } else if (null != mRecentsMissedHashMap && null == mRecentsMissedHashMap
                                .get(deviceId)) {
                            mRecentsMissedHashMap.put(deviceId, new
                                    ArrayList<>());
                        } else {
                            sLogerInstance.info(PhoneServiceLogIds
                                            .PS_RCM_UPDATE_RECENT_LIST_DEVICE_ID, deviceId);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, deviceId
                                    + LOG_DEVICE_AVAILABLE);
                        }
                    } else {
                        sLogerInstance.warn(
                                PhoneServiceLogIds.DEVICE_VARIANT_TYPE_NON_WL);
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, " Device Variant is Non-WL ");
                    }
                    /*
                     * CACDF-81317 : Recents data will starts downloading to app db
                     * once all the contacts and recents are downloaded in HU
                     */
                    if (mDownloadStateMap.containsKey(deviceId)
                            && mContactsDownloadCompleteStatus.containsKey(deviceId)) {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "URL status: "
                                + mContactsDownloadCompleteStatus.get(deviceId));
                        if (mDownloadStateMap.get(deviceId)
                                == DeviceConstants.PbapDownloadState.OUTGOING_CALL_DOWNLOAD_END
                                && mContactsDownloadCompleteStatus.get(deviceId)) {
                            getRecentData(deviceId);
                        }
                    }
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_RCM_UPDATE_RECENT_LIST_CALL_LIST_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, " List is null or empty");
            }

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DEVICE_SERVICE_STATUS_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, " mDeviceServiceStatus is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set contacts download completion status.
     * @param deviceId : Represents the Id of device.
     * @param completionStatus : Represents the download completion status.
     */
    public void setContactCompletionStatus(String deviceId, boolean completionStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId :" + deviceId
                + "completion status: " + completionStatus);
        if (mContactsDownloadCompleteStatus != null
                && !mContactsDownloadCompleteStatus.containsKey(deviceId)) {
            mContactsDownloadCompleteStatus.put(deviceId, completionStatus);
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_RCM_DEVICE_ID_NOT_IN_STATUS_MAP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for fetching the recent contact name from number.
     * @param deviceId : Represents the Id of device
     * @param number : Represents the recent call number.
     * @return RecentData: Returns the contact details.
     */
    public RecentData getContactDetailsFromNumber(String deviceId, String number) {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("RCM getContactDetailsFromNumber");
        sLogerInstance.info(PhoneServiceLogIds.PS_RCL_GET_CONTACT_DETAILS_FROM_NUMBER, number,
                "number :" + number + ", deviceId : " + deviceId);
        RecentData recentData = mRecentsListProviderManager.getContactDetailsFromNumber(deviceId, number);
        if (recentData != null && recentData.getRecentContactName() != null) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DETAILS_NAME,
                    recentData.getRecentContactName());
        }
        TraceLog.exitLog();
        return recentData;
    }

    /**
     * @brief Method used for getting recents list count.
     * @param deviceId : Represents the Id of device
     * @return int: Returns the recents list count
     */
    public int getRecentsListCount(String deviceId) {
        TraceLog.entryLog();
        TraceLog.entryLog();
        int recentCount = getRecentsHashMapCount(deviceId);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RECENTS_COUNT, recentCount,
                "Recents count: " + recentCount);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Recents count: " + recentCount);

        TraceLog.exitLog();
        return recentCount;
    }

    /**
     * @brief Method used for getting recents list count.
     * @param deviceId : Represents the Id of device
     * @param callType : Represents the callType
     * @return int: Returns the recents list count
     */
    public int getRecentTypeListCount(String deviceId, int callType) {
        TraceLog.entryLog();
        int recentCount = getRecentsTypeListCount(deviceId, callType);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RECENTS_COUNT, recentCount,
                            "Recents count by type : " + recentCount);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Recents count by type : " + recentCount);
        TraceLog.exitLog();
        return recentCount;
    }

    /**
     * @brief To get the recents list based on device id.
     * @param deviceId : Represents the device id.
     * @param startIndex : Represents the start index.
     * @param count : Represents the end index.
     * @return List&lt;RecentData&gt; : List of RecentData.
     */
    @NonNull
    public List<RecentData> getRecentsList(String deviceId, int startIndex, int count) {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getRecentsList");
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId :" + deviceId
                + " startIndex " + startIndex
                + " count " + count);
        List<RecentData> returnRecentsList = new ArrayList<>();
        if (deviceId != null) {
            List<RecentData> recentsList = mRecentsHashMap.get(deviceId);
            if (recentsList != null) {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RECENT_LIST,
                        "Recents : returnRecentsList size" + returnRecentsList.size());
                for (int index = startIndex; index < count; index++) {
                    returnRecentsList.add(recentsList.get(index));
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RECENTS_LIST_IS_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "recentsList is null");
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Recents : returnRecentsList"
                    + returnRecentsList);
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_RCM_GET_RECENTS_LIST_DEVICE_ID_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DeviceId is null");

        }
        TraceLog.exitLog();
        return returnRecentsList;
    }

    /**
     * @brief To get the recent list based on device id and Call type. This method is used only for WL Variant devices.
     * @param deviceId   : Represents the device id.
     * @param startIndex : Represents the start index.
     * @param count      : Represents the end index.
     * @param callType   : Call type (Incoming, Outgoing or Missed.)
     * @return List&lt;RecentData&gt; : List of RecentData.
     */
    @NonNull
    public List<RecentData> getRecentListByType(String deviceId, int startIndex, int count, int callType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId :" + deviceId
                + " startIndex " + startIndex  + " count " + count + " callType " + callType);
        List<RecentData> varientRecentList = new ArrayList<>();
        if (deviceId != null) {
            List<RecentData> recentsList = getRecentDataByCallType(deviceId, callType);

            if (recentsList != null) {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RECENT_LIST_BY_TYPE,
                        "Recents : returnRecentsList size based on type :" + varientRecentList.size());
                for (int index = startIndex; index < count; index++) {
                    varientRecentList.add(recentsList.get(index));
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RECENTS_LIST_IS_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "recentsList based on type is null");
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Recents By Type: returnRecentsList"
                    + varientRecentList);
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_RCM_GET_RECENTS_LIST_DEVICE_ID_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DeviceId is null");

        }
        TraceLog.exitLog();
        return varientRecentList;
    }


    /**
     * @brief To get the recent list based on device id and Call type.
     * @param deviceId : Represents the device id.
     * @param callType : Call type (Incoming, Outgoing or Missed.)
     * @return List&lt;RecentData&gt; : List of RecentData.
     */
    private List<RecentData> getRecentDataByCallType(String deviceId, int callType) {
        TraceLog.entryLog();
        List<RecentData> recentsList = new ArrayList<>();
        if (CallLog.Calls.INCOMING_TYPE == callType && null != mRecentsIncomingHashMap) {
            recentsList = mRecentsIncomingHashMap.get(deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_RECENTLIST + callType);
        } else if (CallLog.Calls.OUTGOING_TYPE == callType && null != mRecentsOutgoingHashMap) {
            recentsList = mRecentsOutgoingHashMap.get(deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_RECENTLIST + callType);
        } else if (CallLog.Calls.MISSED_TYPE == callType && null != mRecentsMissedHashMap) {
            recentsList = mRecentsMissedHashMap.get(deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_RECENTLIST + callType);
        } else {
            //Do nothing.
        }
        TraceLog.exitLog();
        return recentsList;
    }

    /**
     * @brief Method invoked when PBAP profile status is changed.
     * @param deviceId : Represents the device id.
     * @param profileStatus : Represents the profile status.
     */
    public void notifyPbapProfileStatusChanged(String deviceId, int profileStatus) {
        TraceLog.entryLog();

        if (deviceId != null) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RCM_IS_CALL_AVILABLE_IN_TWO_PHONE_CALL_DATA,
                    deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId:" + deviceId);
            mDeviceId = deviceId;
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTION_STATUS, profileStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "ConnectionStatus:"
                    + profileStatus);
            switch (profileStatus) {
                case BluetoothProfile.STATE_CONNECTED:
                    mDownloadStateMap.remove(deviceId);
                    updateRecentsList();
                    break;

                case BluetoothProfile.STATE_DISCONNECTED:
                    mDownloadStateMap.remove(deviceId);
                    removeRecentDataFromMap(deviceId);
                    // cancel and remove the save call log task of disconnected device from mSaveCallLogDataTaskMap
                    if (mSaveCallLogDataTaskMap != null && mSaveCallLogDataTaskMap.get(deviceId) != null) {
                        if (mSaveCallLogDataTaskMap.get(deviceId).getStatus() != AsyncTask.Status.FINISHED) {
                            mSaveCallLogDataTaskMap.get(deviceId).cancel(true);
                        }
                        mSaveCallLogDataTaskMap.remove(deviceId);
                    }
                    if (mDeviceId != null && !mContactsDownloadCompleteStatus.isEmpty()
                            && mContactsDownloadCompleteStatus.containsKey(mDeviceId)) {
                        mContactsDownloadCompleteStatus.remove(mDeviceId);
                    }
                    break;

                default:
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DEFAULT_CASE_HANDLED, profileStatus,
                            "Default case handled" + profileStatus);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Default case handled"
                            + profileStatus);
                    break;
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_RCM_ON_DEVICE_DATA_STATUS_CHANGED_DEVICE_ID_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "DeviceData is null!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get last entry of recents list .
     * @param deviceId : represents the device id.
     * @return List&lt;CallListItem&gt : returns call item list.
     */
    public List<CallListItem> getLastRecentCallEntry(String deviceId) {
        TraceLog.entryLog();
        List<CallListItem> callListItems = new ArrayList<>();
        if (PhoneServiceUtilities.isWlVariant(mContext)) {
            //Logic to handle 8.4 and 10.1 implemented during RHMI development
            callListItems.addAll(getReccentDataOfLastEntry(deviceId));

        } else {

            if (deviceId != null && !deviceId.isEmpty() && mRecentsHashMap.containsKey(deviceId)) {
                sLogerInstance.info(PhoneServiceLogIds
                                            .PHONE_SERVICE_RECENTS_CALLS_MNGR_GET_LATEST_CALLS_DEVICE_ID, deviceId);

                List<RecentData> recentsList = mRecentsHashMap.get(deviceId);
                if (recentsList != null && !recentsList.isEmpty()) {
                    RecentData recentData = recentsList.get(PhoneServiceConstants.ARRAY_INDEX_ZERO);
                    if (recentData != null) {
                        callListItems.add(convertRecentDataToCallListItem(recentData));
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds.RCM_GLRCE_RECENT_DATA_NULL);
                    }
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.RCM_GLRCE_DEVICE_ID_NULL);
            }
        }
        sLogerInstance.info(PhoneServiceLogIds
                .PHONE_SERVICE_RECENTS_CALLS_MNGR_GET_LAST_CALL_LIST_SIZE, callListItems.size());
        TraceLog.exitLog();
        return callListItems;
    }

    /**
     * @brief Method to get last entry of recents list .
     * @param deviceId : represents the device id.
     * @return List&lt;CallListItem&gt : returns list with last entry
     */
    public List<CallListItem> getReccentDataOfLastEntry(String deviceId) {
        TraceLog.entryLog();
        List<CallListItem> callListItems = new ArrayList<>();
        if (deviceId != null && !deviceId.isEmpty() && mRecentsHashMap.containsKey(deviceId)) {
            sLogerInstance.info(PhoneServiceLogIds
                                        .PHONE_SERVICE_RECENTS_CALLS_MNGR_GET_LATEST_CALLS_DEVICE_ID, deviceId);
            List<RecentData> recentsList = mRecentsHashMap.get(deviceId);
            if (recentsList != null && !recentsList.isEmpty()) {
                RecentData recentData = recentsList.get(PhoneServiceConstants.ARRAY_INDEX_ZERO);
                if (recentData != null) {
                    callListItems.add(convertRecentDataToCallListItem(recentData));
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.RCM_GRDOLE_RECENT_DATA_NULL);
                }
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.RCM_GRDOLE_DEVICE_ID_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds
                                    .PHONE_SERVICE_RECENTS_CALLS_MNGR_GET_LAST_CALL_LIST_SIZE, callListItems.size());
        TraceLog.exitLog();
        return callListItems;
    }


    /**
     * @brief Method to get maximum of 10 latest call information.
     * @param deviceId : represents the device id.
     * @return List&lt;CallListItem&gt : returns call item list.
     */
    public List<CallListItem> getLatestCallDetails(String deviceId) {
        TraceLog.entryLog();
        List<CallListItem> callListItems = new ArrayList<>();
        if (deviceId != null && !deviceId.isEmpty()) {
            sLogerInstance.info(PhoneServiceLogIds
                    .PHONE_SERVICE_RECENTS_CALLS_MNGR_GET_LATEST_CALLS_DEVICE_ID, deviceId);
            callListItems = getLatestCallDetailsFullLastList(deviceId);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.RCM_GLCD_DEVICE_ID_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds
                .PHONE_SERVICE_RECENTS_CALLS_MNGR_GET_LATEST_CALLS_LIST_SIZE, callListItems.size());
        TraceLog.exitLog();
        return callListItems;
    }

    /**
     * @brief Method used to initialize values.
     */
    private void init() {
        TraceLog.entryLog();
        updateRecentsList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get latest call details.
     * @param deviceId : represents the device id.
     * @return List&lt;CallListItem&gt : returns call item list.
     */
    private List<CallListItem> getLatestCallDetailsFullLastList(String deviceId) {
        List<CallListItem> callListItems = new ArrayList<>();
        if (deviceId != null  && mRecentsHashMap != null && mRecentsHashMap
                .containsKey(deviceId)) {
            List<RecentData> recentsList = mRecentsHashMap.get(deviceId);
            if (recentsList != null && !recentsList.isEmpty()) {
                callListItems = fetchLatestTenCallDetails(recentsList);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.RCM_GLCDFLL_RCNT_DATA_OR_MRCNTS_HASHMAP_NULL);
        }
        return callListItems;
    }

    /**
     * @brief Method to fetch the details of 10 latest calls.
     * @param recentsList : represents the recents list.
     * @return List&lt;CallListItem&gt : returns call item list.
     */
    private List<CallListItem> fetchLatestTenCallDetails(List<RecentData> recentsList) {
        List<CallListItem> callListItems = new ArrayList<>();
        if (recentsList.size() <= PhoneServiceConstants.IPC_LATEST_CALL_LIST_LIMIT) {
            for (RecentData recentData : recentsList) {
                callListItems.add(convertRecentDataToCallListItem(recentData));
            }
        } else {
            for (int index = PhoneServiceConstants.ARRAY_INDEX_ZERO; index < PhoneServiceConstants
                    .IPC_LATEST_CALL_LIST_LIMIT; index++) {
                RecentData recentData = recentsList.get(index);
                callListItems.add(convertRecentDataToCallListItem(recentData));
            }
        }
        return callListItems;
    }

    /**
     * @brief Method to convert RecentData type to CallListItem.
     * @param recentData : instance of RecentData.
     * @return CallListItem : returns instance of CallListItem .
     */
    private CallListItem convertRecentDataToCallListItem(RecentData recentData) {
        CallListItem callListItem = new CallListItem();
        if (recentData != null) {
            String callListItemName = recentData.getRecentContactName();
            if (callListItemName == null || callListItemName.isEmpty()) {
                callListItemName = recentData.getRecentContactNumber();
            }
            int callType = PhoneServiceUtilities.convertIntoIpcCallType(Integer.parseInt(
                    recentData.getRecentCallType()));

            callListItem.setCallerId(callListItemName);
            callListItem.setCallType(callType);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.RCM_CLI_CRDTCLI_RCNT_DATA_NULL);
        }
        return callListItem;
    }

    /**
     * @brief Method used for notifying download status change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download status.
     */
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_RCM_NOTIFY_DOWNLOAD_STATE_CHANGE_DEVICE_ID, deviceId,
                "deviceId_" + deviceId);
        sLogerInstance.info(PhoneServiceLogIds.PS_RCM_NOTIFY_DOWNLOAD_STATE_CHANGED_INVALID_DOWNLOAD_STATE,
                downloadState,
                "_downloadState_" + downloadState);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "deviceId_" + deviceId + "_downloadState_" + downloadState);
        mDownloadStateMap.put(deviceId, downloadState);

        if (downloadState == DeviceConstants.PbapDownloadState.INCOMING_CALL_DOWNLOAD_END) {
            mIncomingCallEndReceivedMap.put(deviceId, true);
        } else if (downloadState == DeviceConstants.PbapDownloadState.OUTGOING_CALL_DOWNLOAD_END) {
            mOutgoingCallEndReceivedMap.put(deviceId, true);
            if (mContactsDownloadCompleteStatus.containsKey(deviceId)
                    && mContactsDownloadCompleteStatus.get(deviceId)) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "completion status true");
                getRecentData(deviceId);
            }
        } else {
            //do nothing.
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to remove the recent list data from HashMap when phone is disconnected.
     * @param deviceId : Represents the device id.
     */
    private void removeRecentDataFromMap(String deviceId) {
        TraceLog.entryLog();
        new Handler(mContext.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                mRecentsListProviderManager.resetRecentDataCache(deviceId);
            }
        });
        if (deviceId != null && mRecentsHashMap != null) {
            List<RecentData> list = mRecentsHashMap.remove(deviceId);
            if (list != null) {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REMOVED_DEVICE_FROM_RECENT_HASHMAP,
                        deviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, deviceId
                        + " removed from mRecentsHashMap");
            }

            /** This code will be executed only for WL variant devices **/
            if (PhoneServiceUtilities.isWlVariant(mContext)) {
                List<RecentData> mIncomingList = mRecentsIncomingHashMap.remove(mDeviceId);
                List<RecentData> mOutGoingList = mRecentsOutgoingHashMap.remove(mDeviceId);
                List<RecentData> mMissedList = mRecentsMissedHashMap.remove(mDeviceId);

                if (mIncomingList != null) {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REMOVED_DEVICE_FROM_INCOMING_MAP,
                            deviceId);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, deviceId
                            + " removed from Incoming Map");
                } else if (mOutGoingList != null) {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REMOVED_DEVICE_FROM_OUTGOING_MAP,
                            deviceId);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, deviceId
                            + " removed from OutGoing Map");
                } else if (mMissedList != null) {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REMOVED_DEVICE_FROM_MISSED_MAP,
                            deviceId);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, deviceId
                            + " removed from Missed Map");
                } else {
                    sLogerInstance.info(
                            PhoneServiceLogIds.PS_RCM_ON_POST_EXECUTE_DEVICE_ID,
                            mDeviceId,
                            "Recent types Maps doesn't contains  " + mDeviceId);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_RECENTS_HASMAP
                            + LOG_CONTAINS + mDeviceId);
                }
            }

            if (mDeviceServiceStatus != null) {
                Bundle bundle = new Bundle();
                bundle.putString(PhoneServiceConstants.KeyType.KEY_DEVICE_ID, deviceId);
                bundle.putInt(PhoneServiceConstants.KeyType.KEY_RECENTS_COUNT,
                        PhoneServiceConstants.CONTACTS_EMPTY);
                mDeviceServiceStatus.broadCastCallbacks(
                        PhoneServiceConstants.NotificationType.NOTIFY_ZERO_RECENT_LIST_COUNT, bundle);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_RCM_REMOVE_RECENT_DATA_FROM_MAP_STATUS_NULL,
                        "RecentCallsMananger removeRecentDataFromMap DeviceServiceStatus is null!");
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        LOG_DEVICE_SERVICE_STATUS);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_RCM_REMOVE_RECENT_DATA_FROM_MAP_DEVICE_DATA_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "DeviceData is null!");
        }
        if (mIncomingCallEndReceivedMap != null && !mIncomingCallEndReceivedMap.isEmpty()
                && mIncomingCallEndReceivedMap.containsKey(mDeviceId)) {
            mIncomingCallEndReceivedMap.remove(mDeviceId);
        } else {
            //do nothing

        }
        if (mOutgoingCallEndReceivedMap != null && !mOutgoingCallEndReceivedMap.isEmpty()
                && mOutgoingCallEndReceivedMap.containsKey(mDeviceId)) {
            mOutgoingCallEndReceivedMap.remove(mDeviceId);
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get recents data from RecentsListProviderManager class.
     * @param deviceId : device Id
     */
    private void getRecentData(String deviceId) {
        TraceLog.entryLog();
        if (mRecentsListProviderManager != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_RCM_GET_RECENT_DATA_DEVICE_ID, deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId =" + deviceId);
            int recentCount = mRecentsListProviderManager.getRecentsListCount(deviceId);
            sLogerInstance.info(PhoneServiceLogIds.PS_RCM_GET_RECENT_DATA_RECENTS_COUNT, recentCount);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "recentsCount:" + recentCount);
            if (recentCount > PhoneServiceConstants.CONTACTS_EMPTY) {
                if ((recentCount != getRecentsHashMapCount(deviceId))) {
                    try {
                        // cancel save call log task if it is already running and execute as
                        // new one
                        if (mSaveCallLogDataTaskMap != null) {
                            if (mSaveCallLogDataTaskMap.containsKey(deviceId)
                                    && mSaveCallLogDataTaskMap.get(deviceId)
                                    .getStatus() != AsyncTask
                                    .Status.FINISHED) {
                                mSaveCallLogDataTaskMap.get(deviceId).cancel(true);
                            }
                            mSaveCallLogDataTaskMap.put(deviceId, new SaveCallLogDataTask());
                            mSaveCallLogDataTaskMap.get(deviceId).execute(deviceId);
                        }
                    } catch (IllegalStateException exception) {
                        TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                        sLogerInstance.error(PhoneServiceLogIds
                                        .PS_RCM_GET_RECENT_DATA_ILLEGAL_STATE_EXCEPTION,
                                exception.getMessage(), "getRecentData"
                                        + exception);
                    }
                }
            } else {
                /*
                 * CACDF-81317 : Directly notifying the HMI from here itself with ZERO_LIST_COUNT
                 */
                if (mDeviceServiceStatus != null) {
                    Bundle bundle = new Bundle();
                    bundle.putString(PhoneServiceConstants.KeyType.KEY_DEVICE_ID, deviceId);
                    bundle.putInt(
                            PhoneServiceConstants.KeyType.KEY_RECENTS_COUNT,
                            PhoneServiceConstants.CONTACTS_EMPTY);
                    mDeviceServiceStatus.broadCastCallbacks(PhoneServiceConstants
                            .NotificationType
                            .NOTIFY_ZERO_RECENT_LIST_COUNT, bundle);
                } else {
                    sLogerInstance.warn(
                            PhoneServiceLogIds.PS_RCM_GET_RECENT_DATA_STATUS_NULL);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            "mDeviceServiceStatus: is null");
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for fetching recents hashmap count.
     * @param deviceId : Represents the device id.
     * @return int: Returns the recents hashmap count.
     */
    private int getRecentsHashMapCount(String deviceId) {
        TraceLog.entryLog();
        int size = PhoneServiceConstants.CONTACTS_EMPTY;
        if (deviceId != null) {
            List<RecentData> list = mRecentsHashMap.get(deviceId);
            if (list != null && !list.isEmpty()) {
                size = list.size();
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_RCM_GET_RECENT_HASH_MAP_COUNT_RECENTS_COUNT, size);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Recents count:" + size);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_RCM_GET_RECENT_HASH_MAP_COUNT_DEVICE_ID_NULL,
                    "RecentCallsMananger getRecentsHashMapCount deviceId null");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "deviceId null");

        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief Method used for fetching recents hashmap count.
     * @param deviceId : Represents the device id.
     * @param callType : Represents the callType.
     * @return int: Returns the recents hashmap count.
     */
    private int getRecentsTypeListCount(String deviceId, int callType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId:" + deviceId  + " call type : " + callType);
        int size = PhoneServiceConstants.CONTACTS_EMPTY;
        if (deviceId != null) {
            List<RecentData> list = null;

            if (callType == CallLog.Calls.INCOMING_TYPE) {
                list = mRecentsIncomingHashMap.get(deviceId);

            } else if (callType == CallLog.Calls.OUTGOING_TYPE) {
                list = mRecentsOutgoingHashMap.get(deviceId);

            } else if (callType == CallLog.Calls.MISSED_TYPE) {
                list = mRecentsMissedHashMap.get(deviceId);

            } else {
                list = mRecentsHashMap.get(deviceId);
            }

            if (list != null && !list.isEmpty()) {
                size = list.size();
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mRecent HashMap size : " + size);
            }
            sLogerInstance.info(PhoneServiceLogIds
                                        .PS_RCM_GET_RECENT_HASH_MAP_COUNT_RECENTS_COUNT, size);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Recents types count:" + size);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_RCM_GET_RECENT_HASH_MAP_COUNT_DEVICE_ID_NULL,
                                "RecentCallsMananger getRecentsIncoming HashMapCount deviceId null");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "deviceId null");

        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief To get the  position list for contact id.
     * @return int []  : array of contact positions.
     */
    public int[] getRecentPositionList(int contactId) {
        return mRecentsListProviderManager.getRecentPositionList(contactId);
    }

    /**
     * @brief Method to get recents download status
     * @param deviceId : Represents the device id.
     * @return Integer : Download status
     */
    public int getRecentsDownloadStatus(String deviceId) {
        TraceLog.entryLog();
        int downloadStatus = DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_INVALID;
        if (mDownloadStateMap.containsKey(deviceId)) {
            downloadStatus = mDownloadStateMap.get(deviceId);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getRecentsDownloadStatus:" + downloadStatus);
        sLogerInstance.info(PhoneServiceLogIds.PS_RCM_GET_RECENT_DWNLD_STATUS, downloadStatus);
        TraceLog.exitLog();
        return downloadStatus;
    }

    /**
     * @brief Async task for fetching recents list status changes.
     */
    private class SaveCallLogDataTask extends AsyncTask<String, Void, Void> {

        /**
         * Array list for storing recent list as temporary.
         */
        private final ArrayList<RecentData> mTempRecentList = new ArrayList<>();

        /**
         * Array list for storing recent missed list as temporary.
         */
        private final ArrayList<RecentData> mTempRecentMissedList = new ArrayList<>();

        /**
         * Array list for storing recent  outgoing  list as temporary.
         */
        private final ArrayList<RecentData> mTempRecentOutgoingList = new ArrayList<>();

        /**
         * Array list for storing recent  incoming list as temporary.
         */
        private final ArrayList<RecentData> mTempRecentIncomingList = new ArrayList<>();

        /**
         * Represents the device id.
         */
        private String mDeviceId;

        /**
         * @brief Constructor for the asynctask which invokes when recent list change happens.
         */
        public SaveCallLogDataTask() {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Overridden method invoked when the task is cancelled
         * @param aVoid : instance of Void
         */
        @Override
        protected void onCancelled(Void aVoid) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Overridden method for handling the recents status changes.
         * @param params : Represents the device id.
         */
        @Override
        protected Void doInBackground(String[] params) {
            TraceLog.entryLog();
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UPDATION_ONGOING,
                    "Updation ongoing!!!");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Updation ongoing!!!");
            mTempRecentList.clear();
            mDeviceId =  params[PhoneServiceConstants.DEFAULT_INDEX_ZERO];
            sLogerInstance.info(PhoneServiceLogIds.PS_RCM_DO_IN_BACKGROUND_DEVICE_ID, mDeviceId,
                    "DeviceId " + mDeviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DeviceId " + mDeviceId);
            mTempRecentList.addAll(mRecentsListProviderManager.getRecentsCallLogList(mDeviceId));

            if (PhoneServiceUtilities.isWlVariant(mContext)) {
                clearRecentListByType();
                addRecentListByType();
            }

            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RECENT_LIST_SIZE,
                                mTempRecentList.size(),
                                "Recent list size: "
                                        + mTempRecentList.size() + " Missed Call list size: "
                                        + mTempRecentMissedList.size() + " Incoming Call list " + "size: "
                                        + mTempRecentIncomingList.size() + " OutGoing Call list " + "size: "
                                        + mTempRecentOutgoingList.size());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Recent list size: "
                    + mTempRecentList.size());

            TraceLog.exitLog();
            return null;
        }

        /**
         * @brief Overridden method invoked when recents fetch is completed.
         * @param avoid : Instance of Void.
         */
        @Override
        protected void onPostExecute(Void avoid) {
            super.onPostExecute(avoid);
            TraceLog.entryLog();
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UPDATION_COMPLETED,
                    "Updation completed!!!");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Updation completed!!!");

            if (mRecentsHashMap.containsKey(mDeviceId)) {
                mRecentsHashMap.put(mDeviceId, mTempRecentList);
            } else {
                sLogerInstance.info(
                        PhoneServiceLogIds.PS_RCM_ON_POST_EXECUTE_DEVICE_ID,
                        mDeviceId,
                        LOG_RECENTS_HASMAP + LOG_CONTAINS + mDeviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_RECENTS_HASMAP
                        + LOG_CONTAINS + mDeviceId);
            }

            /** This code will be executed only for WL variant devices **/
            if (PhoneServiceUtilities.isWlVariant(mContext)) {
                if (mRecentsIncomingHashMap.containsKey(mDeviceId)) {
                    mRecentsIncomingHashMap.put(mDeviceId, mTempRecentIncomingList);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mTempRecentIncomingList"
                            + mTempRecentIncomingList.size());
                }
                if (mRecentsOutgoingHashMap.containsKey(mDeviceId)) {
                    mRecentsOutgoingHashMap.put(mDeviceId, mTempRecentOutgoingList);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mTempRecentMissedList"
                            + mTempRecentMissedList.size());
                }
                if (mRecentsMissedHashMap.containsKey(mDeviceId)) {
                    mRecentsMissedHashMap.put(mDeviceId, mTempRecentMissedList);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mTempRecentMissedList"
                            + mTempRecentMissedList.size());
                }
            }

            if (mDeviceServiceStatus != null) {
                Bundle bundle = new Bundle();
                bundle.putString(PhoneServiceConstants.KeyType.KEY_DEVICE_ID, mDeviceId);
                bundle.putInt(PhoneServiceConstants.KeyType.KEY_RECENTS_COUNT, mTempRecentList.size());
                mDeviceServiceStatus.broadCastCallbacks(
                        PhoneServiceConstants.NotificationType.NOTIFY_RECENTS_LIST_CHANGED, bundle);
                notifyIpcManagerServiceRecentsListDownLoadCompleted();
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_RCM_ON_POST_EXECUTE_STATUS_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        LOG_DEVICE_SERVICE_STATUS);
            }
            // remove save call log task from mSaveCallLogDataTaskMap when the task is finished
            if (mSaveCallLogDataTaskMap != null && mSaveCallLogDataTaskMap.get(mDeviceId) != null) {
                mSaveCallLogDataTaskMap.remove(mDeviceId);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to Clear call type list temporary
         */
        private void clearRecentListByType() {
            TraceLog.entryLog();
            mTempRecentOutgoingList.clear();
            mTempRecentIncomingList.clear();
            mTempRecentMissedList.clear();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to add call type list temporary
         */
        private void addRecentListByType() {
            TraceLog.entryLog();
            if (null == mRecentsListProviderManager) {
                return;
            }
            mTempRecentIncomingList.addAll(mRecentsListProviderManager
                    .getRecentTypeFromDb(mDeviceId, CallLog.Calls.INCOMING_TYPE));

            mTempRecentOutgoingList.addAll(mRecentsListProviderManager
                    . getRecentTypeFromDb(mDeviceId, CallLog.Calls.OUTGOING_TYPE));

            mTempRecentMissedList.addAll(mRecentsListProviderManager
                    .getRecentTypeFromDb(mDeviceId, CallLog.Calls.MISSED_TYPE));
            TraceLog.exitLog();
        }

        /**
         * @brief Method to notify IpcManagerService when recents download completes.
         */
        private void notifyIpcManagerServiceRecentsListDownLoadCompleted() {
            sLogerInstance.info(PhoneServiceLogIds.PS_RCM_NOTIFY_RECENT_DOWNLOAD_COMPLETE, mDeviceId);
            sLogerInstance.info(PhoneServiceLogIds.PS_RCM_NOTIFY_DOWNLOAD_COMPLETE_INCOMING_MAP,
                    "mIncomingCallEndReceivedMap " + mIncomingCallEndReceivedMap);
            sLogerInstance.info(PhoneServiceLogIds.PS_RCM_NOTIFY_DOWNLOAD_COMPLETE_OUTGOING_MAP,
                    "mOutgoingCallEndReceivedMap " + mOutgoingCallEndReceivedMap);
            TraceLog.log(PhoneServiceConstants.TAG, "download complete mDeviceId " + mDeviceId
                    + " mIncomingCallEndReceivedMap " + mIncomingCallEndReceivedMap
                    + " mOutgoingCallEndReceivedMap " + mOutgoingCallEndReceivedMap);
            if (mIncomingCallEndReceivedMap != null && !mIncomingCallEndReceivedMap.isEmpty()
                    && mOutgoingCallEndReceivedMap != null && !mOutgoingCallEndReceivedMap.isEmpty()
                    && mIncomingCallEndReceivedMap.get(mDeviceId) != null
                    && mOutgoingCallEndReceivedMap.get(mDeviceId) != null) {
                int recentsCount = mRecentsListProviderManager.getRecentsListCount(mDeviceId);
                sLogerInstance.info(PhoneServiceLogIds.PS_RCM_NOTIFY_DOWNLOAD_COMPLETE_RECENTS_COUNT,
                            recentsCount,
                            LOG_RECENTS_COUNT + recentsCount);

                if (recentsCount > PhoneServiceConstants.COUNT_ZERO) {
                    Bundle bundle = new Bundle();
                    bundle.putString(PhoneServiceConstants.KeyType.KEY_DEVICE_ID, mDeviceId);
                    // CACDF-132544 : Send full recent call list to IPC after call end
                    // or even if any change in recent call list.
                    mDeviceServiceStatus.broadCastCallbacks(PhoneServiceConstants.NotificationType
                                    .NOTIFY_RECENT_LIST_DOWNLOAD_COMPLETE, bundle);
                }
            }
        }
    }
}