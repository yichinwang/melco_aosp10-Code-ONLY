/**
 * @file        BtProfileQueueHandler.java
 * @brief       This file handles Bluetooth connection and disconnection by Queue mechanism.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rajan Peter
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IDeviceConnectionStatus;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This file handles Bluetooth connection and disconnection by Queue mechanism.
 */
public class BtProfileQueueHandler {

    /**
     * Constant for repeating literal 'deviceIdProfileName is null'.
     */
    private static final String BTQH_DEV_ID_PRO_NAME_NULL = "deviceIdProfileName is null";

    /**
     * Constant for repeating literal 'BtProfileQueueHandler getProfileName deviceIdProfileNameNull'.
     */
    private static final String BT_PROFILE_NAME_NULL = "BtProfileQueueHandler getProfileName deviceIdProfileNameNull";

    /**
     * Constant for repeating literal 'BtProfileQueueHandler getProfileName deviceIdProfileName is null'.
     */
    private static final String PROF_NAME_IS_NULL = "BtProfileQueueHandler getProfileName deviceIdProfileName is null";

    /**
     * Constant for repeating literal 'profileNameArray is null or empty'.
     */
    private static final String BT_NAME_ARRAY_IS_EMPTY = "profileNameArray is null or empty";

    /**
     * Constant for repeating literal 'BtProfileQueueHandler getProfileName profileNameArrayNull'.
     */
    private static final String BT_NAME_ARRAY_NULL = "BtProfileQueueHandler getProfileName profileNameArrayNull";

    /**
     * Constant for repeating literal 'BtProfileQueueHandler getProfileName ProfileNameArray is null'.
     */
    private static final String BT_ARRAY_IS_NULL = "BtProfileQueueHandler getProfileName ProfileNameArray is null";

    /**
     * Constant for repeating literal 'isProjectionAuto - '.
     */
    private static final String BT_HANDLER_IS_PROJECTION_AUTO = "isProjectionAuto - ";

    /**
     * Constant for repeating literal 'confirmAddToQueue() called '.
     */
    private static final String BT_CONFIRM_ADD_TO_QUEUE_CALLED = "confirmAddToQueue() called ";

    /**
     * Constant for repeating literal 'confirmAddToQueue() exit  '.
     */
    private static final String BT_CONFIRM_ADD_TO_QUEUE_EXIT = "confirmAddToQueue() exit  ";


    /**
     * String constants for repeating log variables
     */
    private static final String LOG_DEVICE_ID = " deviceId=";
    private static final String LOG_PROFILE = " profile=";
    private static final String LOG_CONN_PROGRESS = " mConnectionProgress=";
    private static final String LOG_PENDING_ACTIONS = " mPendingActionsList=";
    private static final String LOG_PENDING_ITEMS = " mPendingItemsMap=";

    /**
     * String variable is used for storing the device id of the connection progress.
     */
    private String mConnectionProgress;

    /**
     * String varibale is used for storing the device id of the connection progress for lost popup.
     */
    private String mLostPopupConnectionProgress;

    /**
     * String variable is used for storing the device id of the connection progress of timer.
     */
    private String mConnectionProgressTimer;

    /**
     * String variable that stores the device id of user re-authentication device
     */
    private String mUserReauthenticateDevice = null;

    /**
     * Boolean variable to check if auto connection or not
     */
    private boolean mAutoConnection = true;

    /**
     * Checks if A2dp connection received from platform after user requested A2dp connect/disconnect
     */
    private boolean mIsA2dpStatusReceived = false;

    /**
     * Checks if Avrcp connection received from platform after user requested A2dp connect/disconnect
     */
    private boolean mIsAvrcpStatusReceived = false;

    /**
     * Instance for Timer
     */
    private Timer mTimer;

    /**
     * Hash map instance of connected/disconnected profile request list
     */
    private ConcurrentHashMap<String, Integer> mPendingItemsMap = new ConcurrentHashMap<>();

    /**
     * Hash map instance of connected/disconnected profile request list
     */
    private ConcurrentHashMap<String, Integer> mLastProcessingItemsMap = new ConcurrentHashMap<>();

    /**
     * Instance of Array list to store pending profile id and type
     */
    private ArrayList<String> mPendingActionsList = new ArrayList<>();

    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    private final IDeviceConnectionStatus mDeviceConnectionListener;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor
     * @param deviceConnectionListener : Listener object for transferring profile connection status
     */
    public BtProfileQueueHandler(IDeviceConnectionStatus deviceConnectionListener) {
        mDeviceConnectionListener = deviceConnectionListener;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method will return device Id.
     * @param  deviceIdProfileName : Concat string contains device id and profile name.
     * @return String : Address of the device
     */
    public String getDeviceId(String deviceIdProfileName) {
        TraceLog.entryLog();
        String deviceId = DeviceServiceConstants.STRING_EMPTY;
        String[] deviceIdArray = null;
        if (deviceIdProfileName != null) {
            deviceIdArray = deviceIdProfileName
                    .split(DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME);
        } else {
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GDI_DEVICE_ID_PROFILE_NAME_NULL);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getDeviceId()_" + BTQH_DEV_ID_PRO_NAME_NULL);
        }

        if (deviceIdArray != null && deviceIdArray.length
                > DeviceServiceConstants.CONCAT_PROFILE_NAME_POSITION) {
            deviceId = deviceIdArray[DeviceServiceConstants.CONCAT_DEVICE_ID_POSITION];
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceIdArray is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GDI_DEVICE_ID_ARRAY_NULL);
        }
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief  This method will return Profile Name.
     * @param  deviceIdProfileName : Concat string contains device id and profile name.
     * @return String : Profile Name
     */
    public String getProfileName(String deviceIdProfileName) {
        TraceLog.entryLog();
        String[] profileNameArray = null;
        String profileName = DeviceServiceConstants.STRING_EMPTY;
        if (deviceIdProfileName != null) {
            profileNameArray = deviceIdProfileName
                    .split(DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,

                    "getProfileName()_deviceIdProfileName is null");

            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GPN_DEVICE_ID_PROFILE_NAME_NULL);
        }

        if (profileNameArray != null && profileNameArray.length
                > DeviceServiceConstants.CONCAT_PROFILE_NAME_POSITION) {
            profileName = profileNameArray[DeviceServiceConstants.CONCAT_PROFILE_NAME_POSITION];

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BT_NAME_ARRAY_IS_EMPTY);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GPN_PROFILE_NAME_ARRAY_NULL,
                    BT_NAME_ARRAY_NULL,
                    BT_ARRAY_IS_NULL);
        }
        TraceLog.exitLog();
        return profileName;
    }


    /**
     * @brief  This method will return device id and profile name
     * @param  deviceIdProfileNameRequestType : Concat string contains device id and profile name and other parameter.
     * @return String : Device id and Profile Name
     */
    public String getDeviceIdProfileNameConcatinated(String deviceIdProfileNameRequestType) {
        TraceLog.entryLog();
        String[] profileNameArray = null;
        String deviceIdProfileName = DeviceServiceConstants.STRING_EMPTY;
        if (deviceIdProfileNameRequestType != null) {
            profileNameArray = deviceIdProfileNameRequestType
                    .split(DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getDeviceIdProfileName()_" + BTQH_DEV_ID_PRO_NAME_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GDIPNC_DEVICE_ID_PROFILE_NAME_NULL);
        }

        if (profileNameArray != null && profileNameArray.length
                > DeviceServiceConstants.CONCAT_PROFILE_NAME_POSITION) {
            deviceIdProfileName = profileNameArray[DeviceServiceConstants.CONCAT_DEVICE_ID_POSITION]
                    + DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME
                    + profileNameArray[DeviceServiceConstants.CONCAT_PROFILE_NAME_POSITION];

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getDeviceIdProfileNameConcatinated_" + BT_NAME_ARRAY_IS_EMPTY);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GDIPNC_PROFILE_NAME_ARRAY_NULL);
        }
        TraceLog.exitLog();
        return deviceIdProfileName;
    }

    /**
     * @brief  This method will return Profile Name.
     * @param  deviceIdProfileName : Concat string contains device id and profile name.
     * @return String : Profile Name
     */
    private String getConnectionRequestType(String deviceIdProfileName) {
        TraceLog.entryLog();
        String[] profileNameArray = null;
        String connectionRequestType = DeviceServiceConstants.STRING_EMPTY;
        if (deviceIdProfileName != null) {
            profileNameArray = deviceIdProfileName
                    .split(DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getConnectionRequestType()_" + BTQH_DEV_ID_PRO_NAME_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GCRT_DEVICE_ID_PROFILE_NAME_NULL);
        }

        if (profileNameArray != null && profileNameArray.length
                > DeviceServiceConstants.CONCAT_CONNECTION_REQUEST_TYPE_POSITION) {
            connectionRequestType = profileNameArray[DeviceServiceConstants.CONCAT_CONNECTION_REQUEST_TYPE_POSITION];

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "getConnectionRequestType " + BT_NAME_ARRAY_IS_EMPTY);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GCRT_PROFILE_NAME_ARRAY_NULL);
        }
        TraceLog.exitLog();
        return connectionRequestType;
    }

    /**
     * @brief  This method will return is projection auto connection or not.
     * @param  deviceIdProfileName : Concat string contains device id and profile name.
     * @return String : true if projection auto connection else false
     */
    public boolean getIsProjectionAutoConnection(String deviceIdProfileName) {
        TraceLog.entryLog();
        boolean isProjectionAuto = false;
        String[] profileNameArray = null;
        String projectionAuto = DeviceServiceConstants.STRING_EMPTY;
        if (deviceIdProfileName != null) {
            profileNameArray = deviceIdProfileName
                    .split(DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getIsConnectionAutoConnecction()_" + BTQH_DEV_ID_PRO_NAME_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GIPAC_DEVICE_ID_PROFILE_NAME_NULL);
        }

        if (profileNameArray != null && profileNameArray.length
                > DeviceServiceConstants.CONCAT_PROJECTION_AUTO_CONNECTION_POSITION) {
            projectionAuto = profileNameArray[DeviceServiceConstants.CONCAT_PROJECTION_AUTO_CONNECTION_POSITION];

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getIsProjectionAutoConnection_" + BT_NAME_ARRAY_IS_EMPTY);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GIPAC_PROFILE_NAME_ARRAY_NULL);
        }

        isProjectionAuto = projectionAuto.equals(DeviceServiceConstants.CONST_PROJECTION_AUTO);
        TraceLog.log(DeviceServiceConstants.TAG, BT_HANDLER_IS_PROJECTION_AUTO + isProjectionAuto);

        TraceLog.exitLog();
        return isProjectionAuto;
    }


    /**
     * @brief  This method will return if the last mode request is true or false.
     * @param  deviceIdProfileName : Concat string contains device id and profile name.
     * @return String : true if request is from last mode else false
     */
    private boolean getIsLastModeRequest(String deviceIdProfileName) {
        TraceLog.entryLog();
        boolean isLastModeRequest = false;
        String[] profileNameArray = null;
        String lastMode = DeviceServiceConstants.STRING_EMPTY;
        if (deviceIdProfileName != null) {
            profileNameArray = deviceIdProfileName
                    .split(DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getIsLatModeRequest()_" + BTQH_DEV_ID_PRO_NAME_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GILMR_DEVICE_ID_PROFILE_NAME_NULL);
        }

        if (profileNameArray != null && profileNameArray.length
                > DeviceServiceConstants.CONCAT_LAST_MODE_REQUEST_POSITION) {
            lastMode = profileNameArray[DeviceServiceConstants.CONCAT_LAST_MODE_REQUEST_POSITION];

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getIsLastModeRequest_" + BT_NAME_ARRAY_IS_EMPTY);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GILMR_PROFILE_NAME_ARRAY_NULL);
        }

        isLastModeRequest = lastMode.equals(DeviceServiceConstants.CONST_LAST_MODE_REQUEST);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_GET_IS_LAST_MODE_REQUEST,
                isLastModeRequest,
                "isLastModeRequest - " + isLastModeRequest);
        TraceLog.log(DeviceServiceConstants.TAG, "isLastModeRequest - " + isLastModeRequest);

        TraceLog.exitLog();
        return isLastModeRequest;
    }

    /**
     * @brief  This method will return Last active capability.
     * @param  deviceIdProfileName : Concat string contains device id and profile name.
     * @return String : Last active capability will be returned.
     */
    private String getLastActiveCapability(String deviceIdProfileName) {
        TraceLog.entryLog();
        String[] profileNameArray = null;
        String lastActiveCapability = DeviceServiceConstants.STRING_EMPTY;
        if (deviceIdProfileName != null) {
            profileNameArray = deviceIdProfileName
                    .split(DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getLatActiveCaapability()_" + BTQH_DEV_ID_PRO_NAME_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GLAC_DEVICE_ID_PROFILE_NAME_NULL);
        }

        if (profileNameArray != null && profileNameArray.length
                > DeviceServiceConstants.CONCAT_LAST_ACTIVE_CAPABILITY_POSITION) {
            lastActiveCapability = profileNameArray[DeviceServiceConstants.CONCAT_LAST_ACTIVE_CAPABILITY_POSITION];

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getLastActiveCapability_" + BT_NAME_ARRAY_IS_EMPTY);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GLAC_PROFILE_NAME_ARRAY_NULL);
        }

        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_GET_LAST_ACTIVE_CAPABILITY,
                lastActiveCapability,
                "lastActiveCapability - " + lastActiveCapability);
        TraceLog.log(DeviceServiceConstants.TAG, "lastActiveCapability - " + lastActiveCapability);
        TraceLog.exitLog();
        return lastActiveCapability;
    }



    /**
     * @brief  This method will concat device id, profile name and is projection auto connection
     *          and return merged string
     * @param  deviceId : Address of a device
     * @param  profileName :  Profile name
     * @param isProjectionAutoConnection : true if projection auto connection request else false
     * @param projectionRequestType : Request type selected
     * @param isUserRequested : true if the request is initiated by the user, else false
     * @param lastModeRequest : boolean denote if the request is from last mode or not
     * @param lastActiveCapability : String denotes last active capability
     * @return String : It will return concat of device id and profile name
     */
    public String concatDeviceIdProfileName(String deviceId, String profileName,
                                            boolean isProjectionAutoConnection, String projectionRequestType,
                                            boolean isUserRequested, boolean lastModeRequest,
                                            String lastActiveCapability) {

        TraceLog.entryLog();
        String deviceIdProfileName = deviceId + DeviceServiceConstants
                .CONCAT_DEVICE_ID_PROFILE_NAME + profileName
                + DeviceServiceConstants
                .CONCAT_DEVICE_ID_PROFILE_NAME;
        if (isProjectionAutoConnection) {
            deviceIdProfileName = deviceIdProfileName + DeviceServiceConstants.CONST_PROJECTION_AUTO
                    + DeviceServiceConstants
                    .CONCAT_DEVICE_ID_PROFILE_NAME + projectionRequestType + DeviceServiceConstants
                    .CONCAT_DEVICE_ID_PROFILE_NAME;
        } else {
            deviceIdProfileName = deviceIdProfileName + DeviceServiceConstants.CONST_NORMAL
                    + DeviceServiceConstants
                    .CONCAT_DEVICE_ID_PROFILE_NAME + projectionRequestType + DeviceServiceConstants
                    .CONCAT_DEVICE_ID_PROFILE_NAME;
        }

        if (isUserRequested) {
            deviceIdProfileName = deviceIdProfileName + DeviceServiceConstants.CONST_USER_REQUESTED
                    + DeviceServiceConstants
                    .CONCAT_DEVICE_ID_PROFILE_NAME;
        } else {
            deviceIdProfileName = deviceIdProfileName + DeviceServiceConstants.CONST_AUTO
                    + DeviceServiceConstants
                    .CONCAT_DEVICE_ID_PROFILE_NAME;
        }

        if (lastModeRequest) {
            deviceIdProfileName = deviceIdProfileName + DeviceServiceConstants.CONST_LAST_MODE_REQUEST
                    + DeviceServiceConstants
                    .CONCAT_DEVICE_ID_PROFILE_NAME + lastActiveCapability;
        } else {
            deviceIdProfileName = deviceIdProfileName + DeviceServiceConstants.CONST_NOT_LAST_MODE_REQUEST
                    + DeviceServiceConstants
                    .CONCAT_DEVICE_ID_PROFILE_NAME + lastActiveCapability;
        }

        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CONCATE_DEVICE_ID, deviceIdProfileName);
        TraceLog.exitLog();
        return deviceIdProfileName;
    }

    /**
     * @brief This method will remove devices from queue
     * @param deviceId : Address of a device
     */
    public synchronized void removeDevicesFromMap(String deviceId, int connectionManagerId) {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_REMOVE_DEVICE_FROM_MAP_DEVICE_ID,
                deviceId, "deviceId: " + deviceId);
        mLogUtility.info(
                DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_REMOVE_DEVICE_FROM_MAP_CONNECTION_MANAGER_ID,
                connectionManagerId);

        if (deviceId == null) {
            deviceId = DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME;
        }

        String connManagerId = String.valueOf(connectionManagerId);

        Iterator<String> it = mPendingActionsList.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if (value.startsWith(deviceId) || value.startsWith(connManagerId)) {
                it.remove();
                mPendingItemsMap.remove(value);
            }
        }

        if ((mConnectionProgress != null) && (mConnectionProgress.startsWith(deviceId)
                || mConnectionProgress.startsWith(connManagerId))) {
            clearConnectionProgress();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will clear mConnectionProgress value on projection finish callback
     * @param deviceId : Address of a device
     * @param connectionManagerId : Address of a device
     */
    public synchronized void clearConnectionProgressValue(String deviceId, int connectionManagerId) {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CLEAR_CONNECTION_PROGRESS_DEVICE_ID,
                deviceId, "deviceId: " + deviceId);
        mLogUtility.info(
                DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CLEAR_CONNECTION_PROGRESS_CONNECTION_MANAGER_ID,
                connectionManagerId);

        if (deviceId == null) {
            deviceId = DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME;
        }

        String connManagerId = String.valueOf(connectionManagerId);
        mLogUtility.info(
                DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CLEAR_CONNECTION_PROGRESS_MCONNECTIONPROGRESS,
                mConnectionProgress);
        if (mConnectionProgress != null) {
            if (mConnectionProgress.startsWith(deviceId) || mConnectionProgress.startsWith(connManagerId)) {
                clearConnectionProgress();
            } else {
                mLogUtility.info(DeviceManagerServiceLogIds.BPQH_CLEAR_CONNECTION_PROGRESS_VALUE_DIFF_DEVICE,
                        connManagerId);
            }
        } else {
            mLogUtility.info(DeviceManagerServiceLogIds.BPQH_CLEAR_CONNECTION_PROGRESS_VALUE_CONN_PROGRESS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Clear mConnectionProgress value after checking deviceId and profile name when profile state changes
     * @param deviceId : Id of device with state change
     * @param profile  : profile with state change
     */
    public synchronized void clearConnectionProgress(String deviceId, String profile) {
        TraceLog.entryLog();
        String params = LOG_DEVICE_ID + deviceId + LOG_PROFILE + profile + LOG_CONN_PROGRESS + mConnectionProgress;
        mLogUtility.info(DeviceManagerServiceLogIds.BPQH_CLEAR_CONNECTION_PROGRESS, params);
        String profileInQueue = getProfileName(mConnectionProgress);
        if (mConnectionProgress != null && mConnectionProgress.startsWith(deviceId)
                && profileInQueue != null && profileInQueue.equals(profile)) {
            clearConnectionProgress();
            // cancel timer when mConnectionProgress is cleared
            cancelTimer();
        } else {
            // do not clear queue for other profile's state changes
            mLogUtility.info(DeviceManagerServiceLogIds.BPQH_CLEAR_CONNECTION_PROGRESS, "ignored other requests");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear connection progress.
     */
    public void clearConnectionProgress() {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CLEAR_CONNECTION_PROGRESS);
        mConnectionProgress = null;
        clearBtsaStatusVariables();
        //CACDF-113407: Cancel running timer when mConnectionProgress is cleared.
        cancelTimer();
        TraceLog.entryLog();
    }

    /**
     * @brief This method will remove all devices with a profile from the map
     * @param profileType : Address of a device
     */
    private synchronized void removeAllDevicesWithProfileFromMap(String profileType) {
        TraceLog.entryLog();
        Iterator<String> it = mPendingActionsList.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if (value.contains(profileType)) {
                it.remove();
                mPendingItemsMap.remove(value);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will remove all start projection request from queue
     */
    private synchronized void removeAllProjectionRequestFromQueue() {
        TraceLog.entryLog();
        Iterator<String> it = mPendingActionsList.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if (value != null && (value.contains(DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO)
                    || value.contains(DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY))
                    && mPendingItemsMap != null
                    && mPendingItemsMap.get(value) == DeviceConstants.ConnectionState.CONNECTED) {
                it.remove();
                mPendingItemsMap.remove(value);
            }
        }
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_REMOVE_PROJECTION_FROM_QUEUE,
                "RemovedProjectionRequestFromQueue");
        TraceLog.exitLog();
    }

    /**
     * @brief This method will remove all devices in profile map with connected status
     */
    public synchronized void removeAllDevicesConnectedStatusFromProfileMap() {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.BT_Q_HANDLER_REMOVE_ALL_CONNECT_FROM_QUEUE);
        Iterator<String> it = mPendingActionsList.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if (mPendingItemsMap.get(value) == DeviceConstants.ConnectionState.CONNECTED) {
                it.remove();
                mPendingItemsMap.remove(value);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the request is user request or not
     * @param deviceIdProfileName : concatenated text
     * @return boolean : true is user requested, else false
     */
    public boolean getIsUserRequest(String deviceIdProfileName) {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds
                .BT_PROFILE_QUEUE_HANDLER_GET_USER_REQUEST, "deviceId profile name: "
                + deviceIdProfileName);
        boolean isUserRequest = false;
        String[] profileNameArray = null;
        String userRequest = DeviceServiceConstants.STRING_EMPTY;
        if (deviceIdProfileName != null) {
            profileNameArray = deviceIdProfileName
                    .split(DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getIsUserRequest()_" + BTQH_DEV_ID_PRO_NAME_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GIUR_DEVICE_ID_PROFILE_NAME_NULL);
        }

        if (profileNameArray != null && profileNameArray.length
                > DeviceServiceConstants.CONCAT_USER_REQUEST_POSITION) {
            userRequest = profileNameArray[DeviceServiceConstants.CONCAT_USER_REQUEST_POSITION];

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getIsRequestUser()_" + BT_NAME_ARRAY_IS_EMPTY);
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GIUR_PROFILE_NAME_ARRAY_NULL);
        }

        if (userRequest != null) {
            isUserRequest = userRequest.equals(DeviceServiceConstants.CONST_USER_REQUESTED);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, "userRequest is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_GIUR_USER_REQUEST_NULL);
        }

        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_IS_USER_REQUEST, isUserRequest);
        TraceLog.exitLog();
        return isUserRequest;
    }

    /**
     * @brief Method to get currently processing item from queue
     * @return String :  current processing item
     */
    public String getConnectionProgress() {
        return mConnectionProgress;
    }

    /**
     * @brief Method to get currently processing item from queue for lost popup
     * @return String :  current processing item
     */
    public String getLostPopupConnectionProgress() {
        return mLostPopupConnectionProgress;
    }


    /**
     * @brief Method to process map on onprofileStatusChanged method
     * @param deviceId : Address of a device
     * @param profileName : Profile name
     */
    public synchronized void processMapOnStatusChange(String deviceId,
                                                      String profileName,
                                                      boolean isNotInProgressConfirmed) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceId : " + deviceId
                + " profileName : " + profileName);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_PROCESS_MAP_STATUS_CHANGE_DEVICE_ID,
                deviceId, "deviceId : " + deviceId);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_PROCESS_MAP_STATUS_CHANGE_PROFILE_NAME,
                profileName, "profileName : " + profileName);
        if (checkAutoConnectionMode()) {
            boolean isMaxHfpConnected = false;
            boolean isMaxBtsaConnected = false;
            if (mDeviceConnectionListener.isMaximumHfpConnected()) {
                removeAllDevicesToConnectWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_HFP);
                isMaxHfpConnected = true;
            }

            if (mDeviceConnectionListener.isAnyHfpConnected()) {
                removeAllDevicesToConnectWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO);
                removeAllDevicesToConnectWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY);
            }

            if (mDeviceConnectionListener.isMaximumBtsaConnected()) {
                removeAllDevicesToConnectWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_A2DP);
                removeAllDevicesToConnectWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO);
                removeAllDevicesToConnectWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY);
                isMaxBtsaConnected = true;
            }

            if (isMaxHfpConnected && isMaxBtsaConnected) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "maximum devices connected ");
                mLogUtility.info(DeviceManagerServiceLogIds
                        .BT_PROFILE_QUEUE_HANDLER_PROCESS_MAP_STATUS_CHANGE_CONNECTED_MAX_PROFILE,
                        "DeviceConnected", "maximum devices connected ");
                clearConnectionProgress();
                setAutoConnection(false);
            }
        }

        if (isNotInProgressConfirmed) {
            clearConnectionProgress();
        }

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "BTPQH_Conn_Progress: " + mConnectionProgress);
        mLogUtility.info(DeviceManagerServiceLogIds.BTPQH_PROCESS_MAP_STATUS_CHANGE_CONN_PROGRESS,
                "mConnectionProgress: " + mConnectionProgress);
        String deviceIdFromConnectionProgress = getDeviceId(mConnectionProgress);
        String profileNameFromConnectionProgress = getProfileName(mConnectionProgress);
        if (mConnectionProgress != null && deviceIdFromConnectionProgress != null
                && deviceIdFromConnectionProgress.equals(deviceId)
                && profileNameFromConnectionProgress != null) {
            /*Cancel Timer and clear connection progress when response received from platform so as
            to process next connection request*/
            if (!profileNameFromConnectionProgress.equals(DeviceServiceConstants.PROFILE_TYPE_A2DP)
                    && profileNameFromConnectionProgress.equals(profileName)) {
                clearConnectionProgress();
            } else if (profileNameFromConnectionProgress.equals(DeviceServiceConstants.PROFILE_TYPE_A2DP)) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "PMSC Profile_Name: "
                        + profileName + " isA2dpStatusReceived: " + mIsA2dpStatusReceived
                        + " isAvrcpStatusReceived: " + mIsAvrcpStatusReceived);
                mLogUtility.info(DeviceManagerServiceLogIds.BPQH_PMSC_PROFILE_NAME, profileName);
                mLogUtility.info(DeviceManagerServiceLogIds.BPQH_PMSC_A2DP_AVRCP_STATUS,
                        "A2dp Status: " + mIsA2dpStatusReceived + " AVRCP status: " + mIsAvrcpStatusReceived);
                /*CACDF-138909 : Clear connection progress only if both A2DP and AVRCP status
                is received from platform*/
                if (profileName.equals(DeviceServiceConstants.PROFILE_TYPE_A2DP)) {
                    mIsA2dpStatusReceived = true;
                    if (mIsAvrcpStatusReceived) {
                        clearConnectionProgress();
                    }
                } else if (profileName.equals(DeviceServiceConstants.PROFILE_TYPE_AVRCP)) {
                    mIsAvrcpStatusReceived = true;
                    if (mIsA2dpStatusReceived) {
                        clearConnectionProgress();
                    }
                } else {
                    // Do Nothing
                }
            } else {
                // Do Nothing
            }
        }
        processPendingItemsFromQueue();
        validateAndStartAutoConnect();
        TraceLog.exitLog();
    }

    /**
     * @brief This method will clear the BTSA connection status from platform
     */
    public void clearBtsaStatusVariables() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "BTSA_Status_Variables_Cleared");
        mLogUtility.info(DeviceManagerServiceLogIds.BPQH_BTSA_VARIABLES_CLEARED);
        mIsA2dpStatusReceived = false;
        mIsAvrcpStatusReceived = false;
        TraceLog.exitLog();
    }

    /**
     * @brief This method will remove all devices with a profile from the map
     * @param profileType : Address of a device
     */
    public synchronized void removeAllDevicesToConnectWithProfileFromMap(String profileType) {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds
                        .BT_PROFILE_QUEUE_HANDLER_PROFILE_TYPE,
                profileType);
        Iterator<String> it = mPendingActionsList.iterator();
        while (it.hasNext()) {
            String value = it.next();
            //Fix for CACDF-70654
            //If profile type is projection profile and there is autoConnection for that device
            //Then only the device need to be removed from map.
            //For normal projection it not needed to clear
            if (DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO.equals(profileType)
                    || DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY.equals(profileType)) {
                if (value.contains(profileType) && getIsProjectionAutoConnection(value)
                        && mPendingItemsMap != null && mPendingItemsMap.get(value)
                        == DeviceConstants.ConnectionState.CONNECTED) {
                    it.remove();
                    mPendingItemsMap.remove(value);
                }
            } else {
                if (value.contains(profileType) && mPendingItemsMap != null
                        && mPendingItemsMap.get(value)
                        == DeviceConstants.ConnectionState.CONNECTED) {
                    it.remove();
                    mPendingItemsMap.remove(value);
                }
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "removeAllDevicesToConnectWithProfileFromMap() exit  " + mPendingItemsMap);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove all items from queue
     */
    public void removeAllItemsFromQueue() {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_REMOVE_ALL_ITEMS_FROM_QUEUE);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "removing items");
        removeAllDevicesWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_HFP);
        removeAllDevicesWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_PBAP);
        removeAllDevicesWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_MAP);
        removeAllDevicesWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_A2DP);
        removeAllDevicesWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_AVRCP);
        removeAllDevicesWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO);
        removeAllDevicesWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY);
        removeAllDevicesWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_IPOD);
        removeAllDevicesWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE);
        removeAllDevicesWithProfileFromMap(DeviceServiceConstants.PROFILE_TYPE_MTP);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check pending items available in the queue.
     * @return boolean : true - If pending items available, false if no pending items available.
     */
    public boolean isPendingQueueItems() {
        TraceLog.entryLog();
        boolean isPendingItems = true;
        if (mConnectionProgress == null
                && mPendingActionsList.isEmpty()
                && mPendingItemsMap.isEmpty()) {
            isPendingItems = false;
        } else {
            String params = LOG_CONN_PROGRESS + mConnectionProgress
                    + LOG_PENDING_ACTIONS + mPendingActionsList
                    + LOG_PENDING_ITEMS + mPendingItemsMap;
            mLogUtility.info(DeviceManagerServiceLogIds.BTPQH_IS_PENDING_QUEUE_ITEMS, params);
        }
        TraceLog.exitLog();
        return isPendingItems;
    }

    /**
     * @brief Method to validate and start autoconnect
     */
    private void validateAndStartAutoConnect() {
        TraceLog.entryLog();
        if (mDeviceConnectionListener != null) {
            if (mDeviceConnectionListener.getBtOnStatus()
                    && mConnectionProgress == null && mPendingItemsMap.isEmpty()
                    && !mDeviceConnectionListener.isIntermediateProcessInProgress()) {
                setAutoConnection(false);
                mDeviceConnectionListener.startAutoConnectionFromQueue();
            }
        } else {
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_VASAC_MDEVICE_CONNECTION_LISTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the connection mode is autoconnection or normal connection mode
     * @return boolean :  true - if autoconnection mode , else return false
     */
    private boolean checkAutoConnectionMode() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "mAutoConnection value " + mAutoConnection);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .BT_PROFILE_QUEUE_HANDLER_CHECK_IS_AUTO_CONNECTION, mAutoConnection);
        return mAutoConnection;
    }

    /**
     * @brief Fetch and process the first item from queue
     */
    private synchronized void processPendingItemsFromQueue() {
        TraceLog.entryLog();
        // CACDF-30628 - To proceed the projection process without considering MAP profile connection
        boolean proceedToProjection = checkToProceedProjection();
        boolean isProjectionAutoConnection = false;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "connection progress previous value: " + mConnectionProgress);
        // Process new profile from map if previous processing profile is completed
        if ((mConnectionProgress == null && !mDeviceConnectionListener.isIntermediateProcessInProgress())
                || proceedToProjection) {
            String connectionProgressCheck = null;
            do {
                // Process new profile from map if map has value
                if (mPendingItemsMap.size() > DeviceServiceConstants.ARRAY_DEFAULT_SIZE) {
                    mConnectionProgress =
                            mPendingActionsList.get(DeviceServiceConstants.ARRAY_FIRST_INDEX);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "connection progress new value: " + mConnectionProgress);
                    mLostPopupConnectionProgress = mConnectionProgress;
                    isProjectionAutoConnection = getIsProjectionAutoConnection(mConnectionProgress);
                    mPendingActionsList.remove(DeviceServiceConstants.ARRAY_FIRST_INDEX);
                    int profileStatus = mPendingItemsMap.get(mConnectionProgress);
                    mPendingItemsMap.remove(mConnectionProgress);
                    mLastProcessingItemsMap.clear();
                    mLastProcessingItemsMap.put(mConnectionProgress, profileStatus);
                    String deviceId = getDeviceId(mConnectionProgress);
                    String profileType = getProfileName(mConnectionProgress);
                    String connectionRequestType = getConnectionRequestType(mConnectionProgress);
                    boolean isLastModeRequest = getIsLastModeRequest(mConnectionProgress);
                    boolean isUserRequested = getIsUserRequest(mConnectionProgress);
                    String lastActiveCapability = getLastActiveCapability(mConnectionProgress);

                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceId :"
                            + deviceId + "profileType : " + profileType
                            + " profileStatus :" + profileStatus
                            + " connectionRequestType" + connectionRequestType
                            + " isProjectionAutoConnection" + isProjectionAutoConnection
                            + " isUserRequested" + isUserRequested
                            + " isLastModeRequest" + isLastModeRequest
                            + " lastActiveCapability" + lastActiveCapability);

                    mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_PROCESS_PENDING_ITEM_FRM_QUEUE,
                            deviceId + DeviceServiceConstants.COMMA + profileType + DeviceServiceConstants.COMMA
                                    + profileStatus + DeviceServiceConstants.COMMA + " [" + isProjectionAutoConnection
                                    + DeviceServiceConstants.COMMA + connectionRequestType
                                    + DeviceServiceConstants.COMMA + isUserRequested + DeviceServiceConstants.COMMA
                                    + isLastModeRequest + DeviceServiceConstants.COMMA + lastActiveCapability + "]");

                    // Validate profile type and status
                    if (mDeviceConnectionListener.validateConnectionChange(deviceId, profileStatus, profileType)) {
                        connectionProgressCheck = mConnectionProgress;
                        mDeviceConnectionListener.processProfileFromMap(deviceId,
                                profileStatus, profileType, isProjectionAutoConnection, connectionRequestType,
                                isLastModeRequest, lastActiveCapability, !isUserRequested);
                    } else {
                        clearConnectionProgress();
                    }
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mPendingItemsMap  - "
                            + mPendingItemsMap + "Pending items list - " + mPendingActionsList);
                    mLogUtility.info(DeviceManagerServiceLogIds
                                    .BT_PROFILE_QUEUE_HANDLER_PROCESS_PENDING_ITEM_FRM_QUEUE_PENDING_MAP_LIST,
                            mPendingItemsMap.size(), "mPendingItemsMap  - " + mPendingItemsMap);
                    mLogUtility.info(DeviceManagerServiceLogIds
                                    .BT_PROFILE_QUEUE_HANDLER_PROCESS_PENDING_ITEM_FRM_QUEUE_PENDING_ACTION_LIST,
                            mPendingActionsList.size(), "mPendingActionsList  - " + mPendingActionsList);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mPendingItemsMap is empty");
                    mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_PPIFQ_MPENDING_ITEMS_MAP_EMPTY);
                    clearConnectionProgress();
                    break;
                }
            } while (connectionProgressCheck == null);

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectionProgress has value "
                    + mConnectionProgress);
            mLogUtility.info(DeviceManagerServiceLogIds
                            .BT_PROFILE_QUEUE_HANDLER_PROCESS_PENDING_ITEM_FRM_QUEUE_PENDING_CONN_PROGRESS,
                    mConnectionProgress, "mConnectionProgress has value " + mConnectionProgress);
        }
        if (mConnectionProgress != null) {
            //Timer Start - 1 second -- Timer Completion - mConnectionProgress = null -
            startTimer(isProjectionProcessing());
            // processPendingItemsFromQueue
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will decide whether the next item in the queue need to proceed by checking
     *     processing profile type and new profile type
     * @return boolean : Whether projection need to proceed without considering the progressing MAP profile
     */
    private boolean checkToProceedProjection() {
        TraceLog.entryLog();
        boolean proceedToProjection = false;
        if (mPendingActionsList != null
                && !mPendingActionsList.isEmpty()) {
            //Fetch the next item in the queue to process
            String newConnectionProgress =
                    mPendingActionsList.get(DeviceServiceConstants.ARRAY_FIRST_INDEX);

            boolean isProjectionAutoConnection = getIsProjectionAutoConnection(newConnectionProgress);
            boolean isLastModeRequest = getIsLastModeRequest(newConnectionProgress);
            String newProfileType = getProfileName(newConnectionProgress);
            if (newConnectionProgress != null && !isProjectionAutoConnection && !isLastModeRequest
                    && newProfileType != null) {
                if (mConnectionProgress != null) {
                    String currentProfileType = getProfileName(mConnectionProgress);
                    mLogUtility.info(DeviceManagerServiceLogIds
                                    .BT_PROFILE_QUEUE_HANDLER_PROCED_TO_PROJECTION_NEW_CONNECTION_PROGRESS,
                            newConnectionProgress);
                    //CACDF-30628 - current processing profile is MAP and next profile is Projection,
                    //process of same device, then proceed for projection request without waiting MAP profile completion
                    if (!(currentProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO)
                            || currentProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY)
                            || currentProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE))
                            && (newProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO)
                            || newProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY)
                            || newProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE)
                            || newProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_IPOD)
                            || newProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_MTP))) {
                        proceedToProjection = true;
                        String currentDeviceId = getDeviceId(mConnectionProgress);
                        String newDeviceId = getDeviceId(newConnectionProgress);

                        if ((newDeviceId.equals(currentDeviceId) && newProfileType
                                .equals(DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO)
                                && (currentProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_HFP)
                                || currentProfileType.equals(DeviceServiceConstants
                                .PROFILE_TYPE_PBAP) || currentProfileType
                                .equals(DeviceServiceConstants.PROFILE_TYPE_MAP)))
                                || newProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE)) {
                            //Do not disconnect HFP/PBAP/MAP profile of same device having AA projection
                            mLogUtility.info(DeviceManagerServiceLogIds
                                    .BT_PROFILE_QUEUE_HANDLER_PROCED_TO_PROJECTION_NO_DSCTN_NEEDED);
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    "No disconnection needed");
                        } else {
                            //Disconnect the profile and clear pending MAP.
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    "disconnecting other profiles");
                            mLogUtility.info(DeviceManagerServiceLogIds
                                    .BT_PROFILE_QUEUE_HANDLER_PROCED_TO_PROJECTION_DSCTN_NEEDED);
                            mDeviceConnectionListener.forceDisconnectProfile(currentDeviceId, currentProfileType);
                        }

                    }
                } else if ((newProfileType
                        .equals(DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO)
                        || newProfileType
                        .equals(DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY)
                        || newProfileType
                        .equals(DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE))
                        && mDeviceConnectionListener.getStopProjectionDeletedDeviceId() == DeviceServiceConstants
                        .INVALID_CONNECTION_MANAGER_ID) {
                    // CACDF-145386 : If stop projection request ongoing for deleted
                    // device, proceedToProjection should be false.ConnectionProgress
                    // null. Setting proceed to projection as true.
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Proceeding with projection");
                    mLogUtility.info(DeviceManagerServiceLogIds
                            .BPHQ_PROCEEDING_PRJN);
                    proceedToProjection = true;
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "ProceedProjection Invalid case");
                    mLogUtility.info(DeviceManagerServiceLogIds
                            .BPHQ_INVALID_CASE);
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "NewConnection progress invalid");
                mLogUtility.warn(DeviceManagerServiceLogIds
                        .BPHQ_INVALID_CASE_NEW_PRGRSS);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    " mPendingActionsList is null");
        }
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_PROCED_TO_PROJECTION,
                proceedToProjection);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "proceedToProjection status" + proceedToProjection);
        TraceLog.exitLog();
        return proceedToProjection;
    }


    /**
     * @brief This method will start the timer and run
     *       processPendingItemsFromQueue() when timeout reach
     */
    public void startTimer(boolean isProjectionAutoConnection) {
        TraceLog.entryLog();
        TraceLog.log("Starting timer");

        //CACDF-68077 : check if timer already running
        if (mTimer == null) {
            TraceLog.log("timer need to start");
            mConnectionProgressTimer = mConnectionProgress;
            TimerTask timerTask = new TimerTask() {
                @Override
                public void run() {
                    TraceLog.entryLog();
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "processPendingItemsFromQueue from Timer");
                    mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_START_TIMER,
                            "Timer Started",
                            "processPendingItemsFromQueue from Timer");
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectionProgress:"
                            + mConnectionProgress);
                    mLogUtility.info(DeviceManagerServiceLogIds.BPQH_START_TIMER_CONN_PROGRESS,
                            mConnectionProgress);
                    if (mConnectionProgress != null
                            && mConnectionProgress.equals(mConnectionProgressTimer)) {
                        String deviceIdFromConnectionProgress = getDeviceId(mConnectionProgress);
                        clearConnectionProgress();
                        mDeviceConnectionListener.setLostDisconnectionProgress(null);
                        mDeviceConnectionListener.clearDeviceIdFromMap(deviceIdFromConnectionProgress);
                    }
                    setUserReauthenticateDevice(null);
                    processPendingItemsFromQueue();
                    validateAndStartAutoConnect();
                    mTimer = null;
                    TraceLog.exitLog();

                }

            };

            mTimer = new Timer();
            if (isProjectionAutoConnection) {
                TraceLog.log(DeviceServiceConstants.TAG,
                        "Projection Auto-connection is in progress"
                        + " Timer set to " + DeviceServiceConstants.CONST_QUEUE_TIMEOUT_PROJECTION);
                mTimer.schedule(timerTask,
                        DeviceServiceConstants.CONST_QUEUE_TIMEOUT_PROJECTION);
                mLogUtility.info(DeviceManagerServiceLogIds.BPQH_START_TIMER,
                        DeviceServiceConstants.CONST_QUEUE_TIMEOUT_PROJECTION);
            } else {
                TraceLog.log(DeviceServiceConstants.TAG, "Projection Auto-connection not in progress"
                        + " Timer set to " + DeviceServiceConstants.CONST_QUEUE_TIMEOUT);
                mTimer.schedule(timerTask,
                        DeviceServiceConstants.CONST_QUEUE_TIMEOUT);
                mLogUtility.info(DeviceManagerServiceLogIds.BPQH_START_TIMER,
                        DeviceServiceConstants.CONST_QUEUE_TIMEOUT);
            }

        } else {
            TraceLog.log(DeviceServiceConstants.TAG, "startTimer Timer already running...");
            mLogUtility.info(DeviceManagerServiceLogIds.BPQH_START_TIMER_ALREADY_RUNNING);
        }

        TraceLog.exitLog();

    }



    /**
     * @brief Adding device id,profile type and final status to queue
     * @param deviceId : Address of a device
     * @param profileType :  Profile type
     * @param finalStatus : Status of the profile for adding to queue
     * @param isProjectionAutoConnection : true if projection auto connection request, else false
     * @param projectionRequestType : Request type selected
     * @param isUserRequested : boolean to denote if user requested the connection or not.
     */
    public synchronized void addToQueue(String deviceId, String profileType,
                                        int finalStatus, boolean isProjectionAutoConnection,
                                        String projectionRequestType, boolean isUserRequested,
                                        boolean isLastModeRequest, String lastActiveCapability) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "addToQueue - mConnectionProgress - "
                + mConnectionProgress + " deviceId: " + deviceId + ", profileType: " + profileType
                + ", finalStatus " + finalStatus + ", isLastModeRequest - "
                + isLastModeRequest + ", lastActiveCapability - " + lastActiveCapability);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_ADD_QUEUE_CONNECTION_PROGRESS,
                mConnectionProgress);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_ADD_QUEUE, deviceId
                + DeviceServiceConstants.COMMA + profileType + DeviceServiceConstants.COMMA + finalStatus
                + DeviceServiceConstants.COMMA + " [" + isProjectionAutoConnection + DeviceServiceConstants.COMMA
                + projectionRequestType + DeviceServiceConstants.COMMA + isUserRequested + DeviceServiceConstants.COMMA
                + isLastModeRequest + DeviceServiceConstants.COMMA + lastActiveCapability + "]");
        String deviceIdProfileNameRequestDetails = concatDeviceIdProfileName(deviceId, profileType,
                isProjectionAutoConnection, projectionRequestType, isUserRequested, isLastModeRequest,
                lastActiveCapability);
        TraceLog.log(DeviceServiceConstants.TAG, "deviceIdProfileNameRequestDetails - "
                + deviceIdProfileNameRequestDetails);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_DEVICE_ID_PROFILE_NAME_DETAILS,
                deviceIdProfileNameRequestDetails,
                "deviceIdProfileNameRequestDetails - " + deviceIdProfileNameRequestDetails);
        if (!(mPendingActionsList.contains(deviceIdProfileNameRequestDetails)
                && mPendingItemsMap.get(deviceIdProfileNameRequestDetails) == finalStatus)) {
            if (finalStatus == DeviceConstants.ConnectionState.CONNECTED) {
                switch (profileType) {
                    case DeviceServiceConstants.PROFILE_TYPE_PBAP:
                    case DeviceServiceConstants.PROFILE_TYPE_MAP:
                        int hfpStatus = mDeviceConnectionListener
                                .getConnectionStatus(deviceId, DeviceConstants.PROFILE_HFP);
                        checkConnectedAndConfirmAddToQueue(deviceId, profileType, finalStatus,
                                hfpStatus, DeviceServiceConstants.PROFILE_TYPE_HFP, isUserRequested,
                                isLastModeRequest, lastActiveCapability);
                        break;
                    case DeviceServiceConstants.PROFILE_TYPE_AVRCP:
                        int a2dpStatus = mDeviceConnectionListener
                                .getConnectionStatus(deviceId, DeviceConstants.PROFILE_A2DP);
                        checkConnectedAndConfirmAddToQueue(deviceId, profileType,
                                finalStatus, a2dpStatus,
                                DeviceServiceConstants.PROFILE_TYPE_A2DP, isUserRequested,
                                isLastModeRequest, lastActiveCapability);
                        break;
                    case DeviceServiceConstants.PROFILE_TYPE_A2DP:
                        disconnectAllA2dpDevices();
                        confirmAddToQueue(finalStatus, deviceIdProfileNameRequestDetails);
                        break;
                    case DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO:
                        confirmAddToQueueForProjection(finalStatus, deviceIdProfileNameRequestDetails,
                                isProjectionAutoConnection, projectionRequestType, isUserRequested, isLastModeRequest);
                        break;
                    case DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY:
                        confirmAddToQueueForProjection(finalStatus, deviceIdProfileNameRequestDetails,
                                isProjectionAutoConnection, projectionRequestType, isUserRequested, isLastModeRequest);
                        break;
                    case DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE:
                        confirmAddToQueueForProjection(finalStatus, deviceIdProfileNameRequestDetails,
                                isProjectionAutoConnection, projectionRequestType, isUserRequested, isLastModeRequest);
                        break;
                    default:
                        confirmAddToQueue(finalStatus, deviceIdProfileNameRequestDetails);
                        break;
                }
            } else if (finalStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                switch (profileType) {
                    case DeviceServiceConstants.PROFILE_TYPE_HFP:
                        int pbapStatus = mDeviceConnectionListener
                                .getConnectionStatus(deviceId, DeviceConstants.PROFILE_PBAP);
                        int mapStatus = mDeviceConnectionListener
                                .getConnectionStatus(deviceId, DeviceConstants.PROFILE_MAP);
                        String pbapProfileType = DeviceServiceConstants.PROFILE_TYPE_PBAP;
                        checkDisconnectedAndConfirmAddToQueue(deviceId, profileType,
                                finalStatus, pbapStatus, pbapProfileType, isUserRequested,
                                isLastModeRequest, lastActiveCapability);
                        String mapProfileType = DeviceServiceConstants.PROFILE_TYPE_MAP;
                        checkDisconnectedAndConfirmAddToQueue(deviceId, profileType,
                                finalStatus, mapStatus, mapProfileType, isUserRequested,
                                isLastModeRequest, lastActiveCapability);
                        confirmAddToQueue(finalStatus, deviceIdProfileNameRequestDetails);

                        break;
                    case DeviceServiceConstants.PROFILE_TYPE_A2DP:
                        int avrcpStatus = mDeviceConnectionListener
                                .getConnectionStatus(deviceId, DeviceConstants.PROFILE_A2DP);
                        String a2dpProfileType = DeviceServiceConstants.PROFILE_TYPE_A2DP;
                        checkDisconnectedAndConfirmAddToQueue(deviceId, profileType,
                                finalStatus, avrcpStatus, a2dpProfileType, isUserRequested,
                                isLastModeRequest, lastActiveCapability);
                        confirmAddToQueue(finalStatus, deviceIdProfileNameRequestDetails);
                        break;
                    //CACDF-65530 : Fix for prioritizing projection disconnection request in queue.
                    case DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO:
                    case DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY:
                        confirmAddToQueueForProjection(finalStatus, deviceIdProfileNameRequestDetails,
                                isProjectionAutoConnection, projectionRequestType, isUserRequested, isLastModeRequest);
                        break;
                    default:
                        confirmAddToQueue(finalStatus, deviceIdProfileNameRequestDetails);
                        break;
                }
            } else {
                //Do nothing.
            }

            processPendingItemsFromQueue();
            validateAndStartAutoConnect();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get AutoConnection
     * @return boolean :  AutoConnection status
     */
    public boolean isAutoConnection() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "isAutoConnection: " + mAutoConnection);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_IS_AUTO_CONNECTION,
                mAutoConnection, "isAutoConnection: " + mAutoConnection);
        TraceLog.exitLog();
        return mAutoConnection;
    }

    /**
     * @brief Method to set mAutoConnection
     * @param  autoConnection : Boolean -  AutoConnection status
     */
    public void setAutoConnection(boolean autoConnection) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "set autoConnection: " + autoConnection);
        this.mAutoConnection = autoConnection;
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_SET_AUTO_CONNECTION,
                mAutoConnection, "set autoConnection: " + autoConnection);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check disconnected status and confirm add to queue
     * @param deviceId : Address of a device
     * @param profileType :  Profile type
     * @param finalStatus : Status of the profile for adding to queue
     * @param currentStatus : Status of the profile for adding to queue
     * @param masterProfileType : Master ProfileType
     * @param isUserRequested : boolean to denote if user requested the connection or not.
     * @param isLastModeRequest : boolean denote if the request is from last mode or not
     * @param lastActiveCapability : String denotes last active capability
     */
    private void checkDisconnectedAndConfirmAddToQueue(String deviceId, String profileType,
                                                       int finalStatus, int currentStatus,
                                                       String masterProfileType,
                                                       boolean isUserRequested, boolean
                                                               isLastModeRequest, String lastActiveCapability) {
        if (currentStatus != DeviceConstants.ConnectionState.DISCONNECTED) {
            String deviceIdProfileNameAvrcp = concatDeviceIdProfileName(deviceId,
                    masterProfileType, false,
                    DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                    isUserRequested, isLastModeRequest, lastActiveCapability);
            if (isDisconnectedNotInQueue(deviceId, profileType,
                    deviceIdProfileNameAvrcp,
                    DeviceConstants.ConnectionState.DISCONNECTED)) {
                confirmAddToQueue(finalStatus, deviceIdProfileNameAvrcp);
            }
        }
    }

    /**
     * @brief Method to check connected status and confirm add to queue
     * @param deviceId : Address of a device
     * @param profileType :  Profile type
     * @param finalStatus : Status of the profile for adding to queue
     * @param currentStatus : Status of the profile for adding to queue
     * @param masterProfileType : Master ProfileType
     * @param isUserRequested : boolean to denote if user requested the connection or not.
     */
    private void checkConnectedAndConfirmAddToQueue(String deviceId, String profileType,
                                                    int finalStatus,
                                                    int currentStatus, String masterProfileType,
                                                    boolean isUserRequested,
                                                    boolean isLastModeRequest, String lastActiveCapability) {
        String deviceIdProfileName = concatDeviceIdProfileName(deviceId, profileType, false,
                DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                isUserRequested, isLastModeRequest, lastActiveCapability);
        if (currentStatus != DeviceConstants.ConnectionState.CONNECTED) {
            String deviceIdProfileNameHfp = concatDeviceIdProfileName(deviceId,
                    masterProfileType, false,
                    DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, isUserRequested,
                    isLastModeRequest, lastActiveCapability);
            if (isConnectedNotInQueue(deviceId, profileType,
                    deviceIdProfileNameHfp, DeviceConstants.ConnectionState.CONNECTED)) {
                confirmAddToQueue(finalStatus, deviceIdProfileName);
            }
        } else {
            confirmAddToQueue(finalStatus, deviceIdProfileName);
        }
    }

    /**
     * @brief Method to check is the content is already in queue
     * @param deviceId : Address of a device
     * @param profileType :  Profile type
     * @param deviceIdProfileNameRequestType : Concatenated string of device id and profile name and other requests
     * @param status : Status of the profile for adding to queue
     */
    private boolean isConnectedNotInQueue(String deviceId, String profileType,
                                          String deviceIdProfileNameRequestType, int status) {

        boolean isConnectedNotInQueue = false;
        for (String value : mPendingActionsList) {
            if (value.startsWith(getDeviceIdProfileNameConcatinated(deviceIdProfileNameRequestType))) {
                isConnectedNotInQueue = mPendingItemsMap.get(value) == status;
            }
        }
        return isConnectedNotInQueue
                || (mConnectionProgress != null
                && getDeviceId(mConnectionProgress)
                .equals(deviceId) && getProfileName(mConnectionProgress)
                .equals(profileType));
    }

    /**
     * @brief Method to check whether cancel request is required
     * @param connectionManagerId : Address of a device
     */
    private boolean isCancelProjectionRequired(String connectionManagerId) {
        boolean isCancelRequired = false;
        String deviceId = null;
        try {
            DeviceData deviceData = mDeviceConnectionListener.getDeviceDataFromDevId(
                    Integer.parseInt(connectionManagerId));
            if (deviceData != null) {
                deviceId = deviceData.getDeviceId();
            }
        } catch (NumberFormatException ex) {
            TraceLog.log(DeviceServiceConstants.TAG,
                    "Number format exception in isCancelProjectionRequired");
            mLogUtility.error(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_NUMBER_FORMAT_EXCEPTION,
                    ex.getMessage());
        }
        TraceLog.log(DeviceServiceConstants.TAG, "isCancelProjectionRequired - "
                + mConnectionProgress);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_IS_CANCEL_REQUIRED_DEVICEID,
                connectionManagerId + "-" + mConnectionProgress);
        if (mConnectionProgress != null
                && !((connectionManagerId != null && connectionManagerId.equals(getDeviceId(mConnectionProgress)))
                || (deviceId != null && deviceId.equals(getDeviceId(mConnectionProgress))))
                && (mLastProcessingItemsMap != null && !mLastProcessingItemsMap.isEmpty()
                && mLastProcessingItemsMap.get(mConnectionProgress) != null
                && mLastProcessingItemsMap.get(mConnectionProgress) == DeviceConstants.ConnectionState.CONNECTED)
                && (DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO.equals(getProfileName(mConnectionProgress))
                || DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY.equals(getProfileName(mConnectionProgress))
                || DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE.equals(getProfileName(mConnectionProgress)))) {
            isCancelRequired = true;
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, "CancelProjection not Required");
        }
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_IS_CANCEL_REQUIRED,
                isCancelRequired);
        return isCancelRequired;
    }

    /**
     * @brief : Method to check is Projection Processing or not
     * @return true if Projection is Processing else false
     */
    public boolean isProjectionProcessingInQueue() {
        boolean isProjectionProcessing = getIsProjectionAutoConnection(mConnectionProgress);
        TraceLog.log(DeviceServiceConstants.TAG, "isProjectionProcessingInQueue - "
                + isProjectionProcessing);
        return isProjectionProcessing;
    }

    /**
     * @brief Method to check is the content is already in queue
     * @param deviceId : Address of a device
     * @param profileType :  Profile type
     * @param deviceIdProfileNameRequestType : Concatenated string of device id and profile name and other requests
     * @param status : Status of the profile for adding to queue
     */
    private boolean isDisconnectedNotInQueue(String deviceId, String profileType,
                                             String deviceIdProfileNameRequestType, int status) {
        boolean isDisconnectedNotInQueue = false;
        for (String value : mPendingActionsList) {
            if (value.startsWith(getDeviceIdProfileNameConcatinated(deviceIdProfileNameRequestType))) {
                isDisconnectedNotInQueue = mPendingItemsMap.get(value) != status;
            }
        }
        return isDisconnectedNotInQueue
                || (!(mConnectionProgress != null
                && getDeviceId(mConnectionProgress)
                .equals(deviceId) && getProfileName(mConnectionProgress)
                .equals(profileType)));
    }

    /**
     *
     * @brief Method used to get if any projection request is processing in queue.
     * @return boolean : Status for the same.
     */
    public boolean isAnyProjectionRequestProcessingInQueue() {
        TraceLog.entryLog();
        boolean isAnyProjectionRequestProcessingInQueue = false;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isAnyProjectionRequestProcessingInQueue "
                + "mProjectionRequestOngoingDevices size " + mPendingActionsList.size());
        mLogUtility.info(DeviceManagerServiceLogIds.BT_Q_HANDLR_IS_ANY_PROJECTION_ONGOING_SIZE,
                mPendingActionsList.size());
        Iterator<String> it = mPendingActionsList.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if (((value.contains(DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO)) || (value
                    .contains(DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY)))
                    && (mPendingItemsMap.get(value) == DeviceConstants.ConnectionState.CONNECTED)) {

                isAnyProjectionRequestProcessingInQueue = true;
                break;
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isAnyProjectionRequestProcessingInQueue "
                + "isProjectionRequestOngoing status: " + isAnyProjectionRequestProcessingInQueue);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_Q_HANDLR_IS_ANY_PROJECTION_ONGOING_STATUS,
                isAnyProjectionRequestProcessingInQueue);
        TraceLog.exitLog();
        return isAnyProjectionRequestProcessingInQueue;
    }

    /**
     * @brief This method will add the deviceIdProfile name
     *         and final status to mPendingItemsMap and mPendingActionsList
     * @param finalStatus : Final status (Connected/Disconnected)
     * @param deviceIdProfileName :  concatenated string deviceid-profilename
     */
    private synchronized void confirmAddToQueueForProjection(int finalStatus, String deviceIdProfileName,
                                                             boolean isProjectionAutoConnection,
                                                             String projectionRequestType, boolean isUserRequested,
                                                             boolean isLastModeRequest) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BT_CONFIRM_ADD_TO_QUEUE_CALLED);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CONFIRM_ADD_QUEUE, deviceIdProfileName);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, " projection req type" + projectionRequestType
                + " Is user requested" + isUserRequested);
        String profileType = getProfileName(deviceIdProfileName);
        if (profileType != null && !profileType.equals(DeviceServiceConstants.PROFILE_TYPE_AVRCP)
                && mDeviceConnectionListener.getBtOnStatus()) {
            if (mPendingActionsList.contains(deviceIdProfileName)) {
                mPendingActionsList.remove(deviceIdProfileName);
                mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CONFIRM_ADD_QUEUE, "removed");
            }
            if (deviceIdProfileName != null) {
                if (isProjectionAutoConnection || isLastModeRequest) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "lastmode or auto-connection"
                            + " projection no reordering needed");
                    mPendingActionsList.add(deviceIdProfileName);
                    mPendingItemsMap.put(deviceIdProfileName, finalStatus);
                    mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CONFIRM_ADD_QUEUE, "added");
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "not lastmode or auto-connection"
                            + " projection reordering the list");
                    ArrayList<String> tempActionsList = new ArrayList<>(mPendingActionsList);
                    mPendingActionsList.clear();
                    mPendingActionsList.add(deviceIdProfileName);
                    mPendingActionsList.addAll(tempActionsList);
                    mPendingItemsMap.put(deviceIdProfileName, finalStatus);
                    mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CONFIRM_ADD_QUEUE, "add all");
                }
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "pendingActionList" + mPendingActionsList);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BT_CONFIRM_ADD_TO_QUEUE_EXIT + mPendingItemsMap);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CONFIRM_ADD_QUEUE_PENDING_ITEM_MAP_SIZE,
                mPendingItemsMap.size());
        TraceLog.exitLog();
    }

    /**
     * @brief This method will add the deviceIdProfile name
     *         and final status to mPendingItemsMap and mPendingActionsList
     * @param finalStatus : Final status (Connected/Disconnected)
     * @param deviceIdProfileName :  concatenated string deviceid-profilename
     */
    private synchronized void confirmAddToQueue(int finalStatus, String deviceIdProfileName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BT_CONFIRM_ADD_TO_QUEUE_CALLED);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CONFIRM_ADD_QUEUE, deviceIdProfileName);
        String profileType = getProfileName(deviceIdProfileName);
        if (profileType != null && !profileType.equals(DeviceServiceConstants.PROFILE_TYPE_AVRCP)
                && mDeviceConnectionListener.getBtOnStatus()) {
            if (mPendingActionsList.contains(deviceIdProfileName)) {
                mPendingActionsList.remove(deviceIdProfileName);
                mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CONFIRM_ADD_QUEUE, "removed");
            }
            if (deviceIdProfileName != null) {
                mPendingActionsList.add(deviceIdProfileName);
                mPendingItemsMap.put(deviceIdProfileName, finalStatus);
                mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CONFIRM_ADD_QUEUE, "added");

            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BT_CONFIRM_ADD_TO_QUEUE_EXIT + mPendingItemsMap);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CONFIRM_ADD_QUEUE_PENDING_ITEM_MAP_SIZE,
                mPendingItemsMap.size());
        TraceLog.exitLog();
    }


    /**
     * @brief This method will disconnect all the connectd A2dp devices
     */
    private void disconnectAllA2dpDevices() {
        TraceLog.entryLog();
        List<DeviceData> a2dpConnectedList = mDeviceConnectionListener
                .getConnectedList(DeviceConstants.PROFILE_A2DP);
        if (a2dpConnectedList != null) {
            for (DeviceData deviceData : a2dpConnectedList) {
                if (deviceData != null) {
                    addToQueue(deviceData.getDeviceId(),
                            DeviceServiceConstants.PROFILE_TYPE_AVRCP,
                            DeviceConstants.ConnectionState.DISCONNECTED, false,
                            DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false, false,
                            DeviceServiceConstants.CONST_EMPTY);
                    addToQueue(deviceData.getDeviceId(),
                            DeviceServiceConstants.PROFILE_TYPE_A2DP,
                            DeviceConstants.ConnectionState.DISCONNECTED, false,
                            DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false, false,
                            DeviceServiceConstants.CONST_EMPTY);
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
                    mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_DAA2D_DEVICE_DATA_NULL);
                }

            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "a2dpConnectedList is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_DAA2D_A2DP_CONNECTED_LIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to check is Projection Processing or not
     * @return true if Projection is Processing else false
     */
    public boolean isProjectionProcessing() {
        boolean isProjectionProcessing = false;
        if (mConnectionProgress != null
                && (DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO.equals(getProfileName(mConnectionProgress))
                || DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY.equals(getProfileName(mConnectionProgress)))) {
            isProjectionProcessing = true;
        }
        TraceLog.log(DeviceServiceConstants.TAG, "isProjectionProcessing - "
                + isProjectionProcessing);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_IS_PROJECTION_PROCESSING,
                isProjectionProcessing);
        return isProjectionProcessing;
    }

    /**
     * @brief Method to update deviceId of mConnectionProgress
     * @param  deviceId :  old device ID
     * @param  newDeviceId :  new device ID
     */
    public void updateConnectionProgress(String deviceId, String newDeviceId) {
        if (deviceId != null && newDeviceId != null
                && mConnectionProgress != null && mConnectionProgress.startsWith(deviceId)) {
            int concatIndex = mConnectionProgress.indexOf(DeviceServiceConstants.CONCAT_DEVICE_ID_PROFILE_NAME);
            String subString = mConnectionProgress.substring(concatIndex);
            String connectionProgressBeforeUpdate  =  mConnectionProgress;
            mConnectionProgress = newDeviceId + subString;
            //CACDF-29951 - Update the timer connection progress value when device merge happen,
            // to avoid deviceId mismatch issue
            if (connectionProgressBeforeUpdate.equals(mConnectionProgressTimer)) {
                mConnectionProgressTimer = mConnectionProgress;
            }
            mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_UPDATE_CONNECTION_PROGRESS,
                    mConnectionProgress);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    "deviceId or mConnectionProgress is null");
        }
    }

    /**
     * @brief : Method to process cancel projection request
     * @param profileType : Profile Type
     * @param connectionMangerId : Connection Manger Id
     */
    public void processCancelProjectRequest(String profileType, String connectionMangerId) {
        TraceLog.entryLog();
        if (DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO.equals(profileType)
                || DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY.equals(profileType)
                || DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE.equals(profileType)) {
            mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_PROCESS_CANCEL_PROJECT_REQUEST,
                    profileType + "-" + connectionMangerId);
            if (isCancelProjectionRequired(connectionMangerId)) {
                mDeviceConnectionListener.cancelProjectionRequest(profileType, connectionMangerId);
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "connectionmangerId is null");
            }
            removeAllProjectionRequestFromQueue();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to process cancel projection request for the deleted device
     * @param profileType : Profile Type
     * @param connectionMangerId : Connection Manger Id
     */
    public void cancelProjectRequest(String profileType, String connectionMangerId) {
        TraceLog.entryLog();
        if (DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO.equals(profileType)
                || DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY.equals(profileType)) {
            mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_CANCEL_PROJECT_REQUEST);
            mDeviceConnectionListener.cancelProjectionRequest(profileType, connectionMangerId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to cancel running timer
     */
    public void cancelTimer() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cancel timer");
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_Q_HANDLER_CANCEL_TIMER);
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "timer not started");
            mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_Q_HANDLER_NO_TIMER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Queue Processing timer instance
     * @return Timer : Queue processing timer instance
     */
    public Timer getQueueProcessingTimerInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mTimer;
    }

    /**
     * @brief This method will decide whether the next item in the queue need to proceed by checking
     *     new profile type
     * @return boolean : true if newProfileType is projection profile
     */
    public boolean checkProceedProjectionStatus() {

        boolean proceedProjectionStatus = false;
        if (mPendingActionsList != null && !mPendingActionsList.isEmpty()) {
            String newConnectionProgress =
                    mPendingActionsList.get(DeviceServiceConstants.ARRAY_FIRST_INDEX);
            boolean isProjectionAutoConnection = getIsProjectionAutoConnection(newConnectionProgress);
            boolean isLastModeRequest = getIsLastModeRequest(newConnectionProgress);
            if (newConnectionProgress != null && !isProjectionAutoConnection && !isLastModeRequest) {
                mLogUtility.info(DeviceManagerServiceLogIds
                                .BT_PROFILE_QUEUE_HANDLER_PROCEED_PROJECTION_STATUS_NEW_CONNECTION_PROGRESS,
                        newConnectionProgress);
                String newProfileType = getProfileName(newConnectionProgress);
                if (newProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO)
                        || newProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY)
                        || newProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_IPOD)
                        || newProfileType.equals(DeviceServiceConstants.PROFILE_TYPE_MTP)) {
                    proceedProjectionStatus = true;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mPendingActionsList is null");
            mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_HANDLER_PENDING_ACTION_LIST_NULL);
        }
        mLogUtility.info(DeviceManagerServiceLogIds
                .BT_PROFILE_QUEUE_HANDLER_PROCEED_PROJECTION_STATUS, proceedProjectionStatus);
        return proceedProjectionStatus;
    }

    /**
     * @brief Method to check if same profile is processing in the Queue
     * @param  deviceId : device ID
     */
    public boolean isSameProfileProcessingInQueue(String deviceId) {
        TraceLog.entryLog();
        boolean status = false;

        for (String deviceIdProfileName : mPendingItemsMap.keySet()) {

            String device = getDeviceId(deviceIdProfileName);
            String profile = getProfileName(deviceIdProfileName);
            if (!mPendingItemsMap.isEmpty()
                    && mPendingItemsMap.get(deviceIdProfileName)
                    == DeviceConstants.ConnectionState.CONNECTED
                    && device != null
                    && device.equals(deviceId)
                    && profile != null
                    && (profile.equals(DeviceServiceConstants.PROFILE_TYPE_HFP)
                    || profile.equals(DeviceServiceConstants.PROFILE_TYPE_PBAP)
                    || profile.equals(DeviceServiceConstants.PROFILE_TYPE_MAP))) {
                status = true;
            }
        }
        mLogUtility.info(DeviceManagerServiceLogIds
                .BT_PROFILE_QUEUE_HANDLER_IS_SAME_PROFILE_IN_QUEUE_STATUS, status);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "Status:" + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to check whether request pending in the queue
     * @param deviceId : represents the device address
     * @param profile : represents the profile
     * @return boolean : true if pending list contains connection request for given device id
     */
    public boolean isRequestPendingForDeviceId(String deviceId, int profile) {
        TraceLog.entryLog();
        boolean isRequestPending = false;
        if (mPendingActionsList != null && !mPendingActionsList.isEmpty()) {
            for (String pendingItem : mPendingActionsList) {
                String pendingDeviceId = getDeviceId(pendingItem);
                if (pendingItem != null && deviceId != null && pendingDeviceId != null
                        && deviceId.equals(pendingDeviceId)) {
                    switch (profile) {
                        case DeviceConstants.PROFILE_HFP:
                            if (getProfileName(pendingItem).equals(DeviceServiceConstants
                                    .PROFILE_TYPE_A2DP) && getIsUserRequest(pendingItem)) {
                                isRequestPending = true;
                            }
                            break;

                        case DeviceConstants.PROFILE_A2DP:
                            if (getProfileName(pendingItem).equals(DeviceServiceConstants
                                    .PROFILE_TYPE_HFP) && getIsUserRequest(pendingItem)) {
                                isRequestPending = true;
                            }
                            break;

                        default:
                            break;
                    }
                }
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "isRequestPendingForDeviceId :: " + isRequestPending);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_CHECK_AND_NOTIFY_TECHNICAL_ERROR_CURRENT_ISREQUESTPENDING,
                isRequestPending);
        TraceLog.exitLog();
        return isRequestPending;
    }

    /**
     * @brief Method used to trigger pending items in queue.
     */
    public void processPendingItems() {
        TraceLog.entryLog();
        processPendingItemsFromQueue();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if profile requests present in the queue.
     * @param connectedDeviceId : DeviceId of connected device
     * @param profile : projection profile which was connected
     */
    public void handleProfileRequestsInQueue(String connectedDeviceId, int profile) {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.BPQH_HANDLE_PROFILE_REQUESTS_IN_QUEUE, profile
                + DeviceServiceConstants.HYPHEN_SYMBOL + connectedDeviceId);
        Iterator<String> pendingListIterator = mPendingActionsList.iterator();
        while (pendingListIterator.hasNext()) {
            String value = pendingListIterator.next();
            if (value != null && mPendingItemsMap != null) {
                String deviceId = getDeviceId(value);
                if (mPendingItemsMap.get(value) == DeviceConstants.ConnectionState.DISCONNECTED) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "handleProfileRequestsInQueue disconnect "
                            + "value=" + value + " deviceId=" + deviceId);
                    if (value.contains(DeviceServiceConstants.PROFILE_TYPE_PBAP)) {
                        mLogUtility.info(DeviceManagerServiceLogIds.BPQH_PBAP_DISCONNECTION_DEV_ID, deviceId);
                        mDeviceConnectionListener.forceDisconnectProfile(
                                deviceId, DeviceServiceConstants.PROFILE_TYPE_PBAP);
                        pendingListIterator.remove();
                        mPendingItemsMap.remove(value);
                    } else if (connectedDeviceId != null && !connectedDeviceId.equals(deviceId)
                            && value.contains(DeviceServiceConstants.PROFILE_TYPE_A2DP)) {
                        // CACDF-122193 : If A2DP profile disconnection request of other devices is already
                        // in queue, then disconnect A2DP profile of other devices after projection success
                        mLogUtility.info(DeviceManagerServiceLogIds.BPQH_HANDLE_A2DP_DISCONNECTION_DEV_ID, deviceId);
                        mDeviceConnectionListener.forceDisconnectProfile(
                                deviceId, DeviceServiceConstants.PROFILE_TYPE_A2DP);
                        pendingListIterator.remove();
                        mPendingItemsMap.remove(value);
                    } else {
                        // Do nothing
                    }
                } else if (mPendingItemsMap.get(value) == DeviceConstants.ConnectionState.CONNECTED) {
                    if (connectedDeviceId != null && connectedDeviceId.equalsIgnoreCase(deviceId)
                            && profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                        // CACDF-67753: If AA request is successfully completed and PBAP connect request is present in
                        // queue for same device, then connect PBAP immediately.
                        mDeviceConnectionListener.connectPbap(deviceId);
                        pendingListIterator.remove();
                        mPendingItemsMap.remove(value);
                    } else {
                        // Ignore request
                    }
                } else {
                    // Invalid connection type
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether request pending in the queue or can be reconnected in this
     *        cycle
     * @param deviceId : represents the device address
     * @param profile : represents the profile
     * @return boolean : true if pending list contains connection request for given device id
     */
    public boolean isAnyRequestPendingForDeviceId(String deviceId, int profile) {
        TraceLog.entryLog();
        boolean isRequestPending = false;

        // if other profile limit is reached, then return status as false.
        if ((profile == DeviceConstants.PROFILE_HFP && mDeviceConnectionListener.isMaximumBtsaConnected())
                || (profile == DeviceConstants.PROFILE_A2DP && mDeviceConnectionListener.isMaximumHfpConnected())) {
            isRequestPending = false;
        } else {
            //if other profile's connect is pending in queue, then it should return true
            if (isPendingInQueue(deviceId, profile)) {
                isRequestPending = true;
            }
        }

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "isRequestPendingForDeviceId :: " + isRequestPending);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_CHECK_AND_NOTIFY_TECHNICAL_ERROR_CURRENT_ISREQUESTPENDING,
                isRequestPending);
        TraceLog.exitLog();
        return isRequestPending;
    }

    /**
     * @brief Method to check whether request is possible to same device
     * @param deviceId : represents the device address
     * @param profile : represents the profile
     * @return boolean : true if request is possible from DM side.
     */
    private boolean checkDeviceConnectionPossible(String deviceId, int profile) {
        TraceLog.entryLog();
        boolean isConnectionPossible = false;
        int otherProfile = DeviceConstants.DEFAULT_PROFILE_TYPE;
        if (profile == DeviceConstants.PROFILE_HFP) {
            otherProfile = DeviceConstants.PROFILE_A2DP;
        } else if (profile == DeviceConstants.PROFILE_A2DP) {
            otherProfile = DeviceConstants.PROFILE_HFP;
        } else {
            //Ignore if profiles are other than HFP and A2DP
        }
        //Check whether device is in excluded list or NOT, Connection status & enable status.
        if (!mDeviceConnectionListener.isExcludedListContains(deviceId)
                && mDeviceConnectionListener.isDeviceProfileEnabled(deviceId, otherProfile)
                && (DeviceConstants.ConnectionState.CONNECTED
                != mDeviceConnectionListener.getConnectionStatus(deviceId, otherProfile))) {
            isConnectionPossible = true;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checkDeviceConnectionPossible :: " + isConnectionPossible);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_Q_IS_CNTN_PSBLE, isConnectionPossible);
        TraceLog.exitLog();
        return isConnectionPossible;
    }

    /**
     * @brief Method to check whether request pending in the queue
     * @param deviceId : represents the device address
     * @param profile : represents the profile
     * @return boolean : true if pending list contains connection request for given device id
     */
    private boolean isPendingInQueue(String deviceId, int profile) {
        TraceLog.entryLog();
        boolean isRequestPending = false;
        for (Map.Entry<String, Integer> deviceEntry : mPendingItemsMap.entrySet()) {
            String deviceIdProfileName = deviceEntry.getKey();
            int connectStatus = deviceEntry.getValue();
            if (deviceIdProfileName != null) {
                String device = getDeviceId(deviceIdProfileName);
                String profileName = getProfileName(deviceIdProfileName);
                if (connectStatus == DeviceConstants.ConnectionState.CONNECTED
                        && device != null
                        && device.equals(deviceId)
                        && (((profile == DeviceConstants.PROFILE_HFP
                        && profileName.equals(DeviceServiceConstants.PROFILE_TYPE_A2DP))
                        || (profile == DeviceConstants.PROFILE_A2DP
                        && profileName.equals(DeviceServiceConstants.PROFILE_TYPE_HFP))))) {
                    isRequestPending = true;
                }
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isPendingInQueue :: " + isRequestPending);
        mLogUtility.info(DeviceManagerServiceLogIds.BT_PROFILE_QUEUE_IS_RQST_PENDING, isRequestPending);
        TraceLog.exitLog();
        return isRequestPending;
    }

    /**
     * @brief Method to check whether request pending in the queue
     * @param deviceId : represents the device address
     * @param profile : represents the profile
     * @return boolean : true if pending list contains connection request for given device id &
     *                   profile
     */
    public boolean isSameRequestPendingForProfile(String deviceId, int profile) {
        TraceLog.entryLog();
        boolean isRequestPending = false;
        for (Map.Entry<String, Integer> deviceEntry : mPendingItemsMap.entrySet()) {
            String deviceIdProfileName = deviceEntry.getKey();
            if (deviceIdProfileName != null) {
                String device = getDeviceId(deviceIdProfileName);
                String profileName = getProfileName(deviceIdProfileName);
                if (mPendingItemsMap.get(deviceIdProfileName) == DeviceConstants.ConnectionState.CONNECTED
                        && device != null
                        && device.equals(deviceId)
                        && profileName != null
                        && DeviceUtility.getProfileIdByName(profileName) == profile) {
                    isRequestPending = true;
                }
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isRequestPendingForDeviceId :: " + isRequestPending);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .BT_PROFILE_QUEUE_IS_SAME_REQUEST_PENDING_FROM_DM, isRequestPending);
        TraceLog.exitLog();
        return isRequestPending;
    }

    /**
     * @brief Returns true if current ongoing request was requested by user
     * @return boolean : user requested or not
     */
    public boolean isUserRequestedConnection() {
        return getIsUserRequest(mConnectionProgress);
    }

    /**
     * @brief Method to fetch the last connection request details
     * @return Map : returns the Hashmap
     */
    public Map<String, Integer> getLastConnectionMap() {
        return new HashMap<>(mLastProcessingItemsMap);
    }

    /**
     * @brief Method to check if device needs to be deleted
     * @param deviceId : Device Id
     * @return boolean: true if device needs to be deleted else false
     */
    public boolean checkIfDeletionRequired(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checkIfDeletionRequired, "
                + "deviceId: " + deviceId + "mUserReauthenticateDevice: " + mUserReauthenticateDevice);
        mLogUtility.info(DeviceManagerServiceLogIds.BPQH_CHECK_IF_DELETION_REQUIRED,
                "DeviceId: " + deviceId + "mUserReauthenticateDevice: " + mUserReauthenticateDevice);
        boolean checkIfDeletionRequired = true;
        if (deviceId.equals(mUserReauthenticateDevice)) {
            checkIfDeletionRequired = false;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "checkIfDeletionRequired: " + checkIfDeletionRequired);
        mLogUtility.info(DeviceManagerServiceLogIds.BPQH_CHECK_IF_DELETION_IS_REQUIRED, checkIfDeletionRequired);
        TraceLog.exitLog();
        return checkIfDeletionRequired;
    }

    /**
     * @brief Method to set the device id of user re-authentication device
     * @param deviceId : Device Id of user re-authentication device
     */
    public void setUserReauthenticateDevice(String deviceId) {
        TraceLog.entryLog();
        mUserReauthenticateDevice = deviceId;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Set mUserReauthenticateDevice: "
                + mUserReauthenticateDevice);
        mLogUtility.info(DeviceManagerServiceLogIds.BPQH_SET_USER_REQ_REAUTHENTICATE_DEVICE,
                "mUserReauthenticateDevice: " + mUserReauthenticateDevice);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the device id of user re-authentication device
     * @return String : Device Id of user re-authentication device
     */
    public String getUserReauthenticateDevice() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Get mUserReauthenticateDevice: "
                + mUserReauthenticateDevice);
        mLogUtility.info(DeviceManagerServiceLogIds.BPQH_GET_USER_INTERACTED_HFP_A2DP_DEVICE,
                "mUserReauthenticateDevice: " + mUserReauthenticateDevice);
        TraceLog.exitLog();
        return mUserReauthenticateDevice;
    }

    /**
     * @brief Method used to remove HFP and BTSA request in queue.
     * @param connectedDeviceId  : Device Id from device data.
     */
    public void handleHfpBtsaRequestsInQueue(String connectedDeviceId) {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.BPQH_HANDLE_HFP_A2DP_REQUESTS_IN_QUEUE,
                "connectedDeviceId " + connectedDeviceId);
        if (connectedDeviceId != null && !connectedDeviceId.isEmpty()) {
            Iterator<String> pendingListIterator = mPendingActionsList.iterator();
            mLogUtility.info(DeviceManagerServiceLogIds.BPQH_HANDLE_HFP_A2DP_REQUESTS_QUEUE_SIZE,
                    mPendingActionsList.size());
            while (pendingListIterator.hasNext()) {
                String value = pendingListIterator.next();
                if (value != null && mPendingItemsMap != null) {
                    String deviceId = getDeviceId(value);
                    if (connectedDeviceId.equalsIgnoreCase(deviceId)
                            && mPendingItemsMap.get(value) == DeviceConstants.ConnectionState.CONNECTED) {
                        // CACDF-151470 : Remove HFP and A2DP connection request in queue,
                        // if projection stop request is failed.
                        mLogUtility.info(DeviceManagerServiceLogIds.BPQH_HANDLE_HFP_A2DP_REQUESTS_IN_QUEUE_CONNECTED,
                                "value " + value);
                        if (value.contains(DeviceServiceConstants.PROFILE_TYPE_HFP)
                                || value.contains(DeviceServiceConstants.PROFILE_TYPE_A2DP)) {
                            mLogUtility.info(DeviceManagerServiceLogIds.BPQH_HFP_OR_A2DP_REMOVED_FROM_QUEUE, deviceId);
                            pendingListIterator.remove();
                            mPendingItemsMap.remove(value);
                        }
                    } else {
                        //Do nothing
                    }
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "handleHfpBtsaRequestsInQueue"
                    + " connectedDeviceId is null or empty");
            mLogUtility.warn(DeviceManagerServiceLogIds.BPQH_HANDLE_HFP_A2DP_REQUESTS_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }
}
