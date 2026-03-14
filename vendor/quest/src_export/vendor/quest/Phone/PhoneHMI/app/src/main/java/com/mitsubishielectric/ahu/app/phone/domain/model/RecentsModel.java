/**
 * @file        RecentsModel.java
 * @brief       Model class for Recents.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import android.provider.CallLog;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @brief This class is used for handling device connection and recents status changes.
 */
public class RecentsModel implements IRecentsModel, IDeviceDataStatusObserver,
        IRecentsDataObserver, IPhoneModel.IInitializeFinished, IPersonalAccountObserver, IMissedCallAlertObserver,
        IMarketTypeChangeObserver {

    /**
     * Static instance of RecentsModel class.
     */
    private static IRecentsModel sInstance = null;

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility
            = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Represents market Area.
     */
    private int mMarketArea = PhoneHmiConstants.INVALID_TYPE;

    /**
     * Singleton instance of CallDetailsModel.
     */
    private ICallDetailsModel mCallDetailsModel = null;

    /**
     * Instance of IStatusChange interface.
     */
    private IStatusChange mIStatusChangeListener;

    /**
     * Instance of IPersonalActStatusChange interface.
     */
    private IPersonalActStatusChange mPersonalActStatusChangeListener;

    /**
     * Instance of IMissedCallAndDndAlertChange.
     */
    private IMissedCallAndDndAlertChange mMissedCallAndDndAlertListener;

    /**
     * Instance of PhoneCallbackManagerModel class.
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * HashMap to store the Connection Map
     */
    private ConcurrentHashMap<String, Map<Integer, Integer>> mConnectionMap = new ConcurrentHashMap<>();

    /**
     * variable to store object of DeviceServiceInterface
     */
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * Last viewed screenID.
     */
    private int mLastViewedScreenId = PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT;

    /**
     * Hashmap for storing recents list.
     */
    private ConcurrentHashMap<String, List<RecentData>> mRecentsMap = new ConcurrentHashMap<>();

    /**
     * Hashmap for storing missed recents list.
     */
    private ConcurrentHashMap<String, List<RecentData>> mRecentsMissedMap = new ConcurrentHashMap<>();

    /**
     * Hashmap for storing  incoming recents list.
     */
    private ConcurrentHashMap<String, List<RecentData>> mRecentsIncomingMap = new ConcurrentHashMap<>();

    /**
     * Hashmap for storing  outgoing recents list.
     */
    private ConcurrentHashMap<String, List<RecentData>> mRecentsOutgoingMap = new ConcurrentHashMap<>();

    /**
     * Instance of IDeviceDetailsModel class.
     */
    private IDeviceDetailsModel mDeviceDetailsModel;


    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Instance of Changed Device Id.
     */
    private String mChangedDeviceId;

    /*
     * List for showing emergency numbers
     */
    private List<String> mEmergencyNumbers;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Map used to perform fetching recent call log task
     */
    private ConcurrentHashMap<String, FetchRecentsTask> mFetchRecentsTaskMap = new ConcurrentHashMap<>();

    /**
     * Variable to store call type
     */
    private int mRecentCallType = 0;

    /**
     * Used for background processing for notifyActivePhoneChangedOnCall.
     */
    private Runnable mNotifyRunnable = new Runnable() {
        /**
         * @brief Method invoked on execution of thread.
         */
        @Override
        public void run() {
            mHandler.post(new Runnable() {
                /**
                 * @brief Method invoked on execution of thread.
                 */
                @Override
                public void run() {
                    if (mIStatusChangeListener != null) {
                        mIStatusChangeListener.notifyActivePhoneChangedOnCall(mChangedDeviceId);
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds
                                .RM_RUN_MNOTIFY_RNNBL_MIS_STATUS_CHNG_LSTNR_NULL);
                    }
                }
            });
        }
    };

    /**
     * @brief Constructor used to create the objects of the recents list fetch classes and phone service.
     * @param context :reference to context
     */
    private RecentsModel(Context context) {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        mDeviceDetailsModel = DeviceDetailsModel.getInstance();
        mCallDetailsModel = CallDetailsModel.getInstance();
        mContext = context;
        setListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to add listeners.
     */
    private void setListener() {
        TraceLog.entryLog();
        addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for singleton class creation.
     * @param context :reference to context
     */
    public static synchronized IRecentsModel getInstance(Context context) {
        TraceLog.entryLog();

        if (sInstance == null) {
            sInstance = new RecentsModel(context);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Instance already exist");
        }

        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method used to set call status change listener object.
     * @param listener : Interface reference to update connection status changes from model to
     *        presenter.
     */
    public void setStatusChangeListener(IStatusChange listener) {
        TraceLog.entryLog();
        mIStatusChangeListener = listener;
        updateRecentsList(mDeviceServiceInterface.getActivePhoneId());
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set active phone .
     * @param deviceId : Active phone device id
     */
    @Override
    public void onActivePhoneChangeInDisconnection(String deviceId) {
        TraceLog.entryLog();
        onActivePhoneChanged(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set personal account status change listener object.
     * @param listener : Model interface reference to update status changes from model to
     *        presenter.
     */
    public void setPersonalActStatusChangeListener(IPersonalActStatusChange listener) {
        TraceLog.entryLog();
        mPersonalActStatusChangeListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set missed call alert and dnd status change listener object.
     * @param listener : Model interface reference to update status changes from model to
     *        presenter.
     */
    @Override
    public void setMissedCallAlertAndDndListener(IMissedCallAndDndAlertChange listener) {
        mMissedCallAndDndAlertListener = listener;
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_ACTIVE_PHONE_CHANGED,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_ZERO_RECENT_LIST, this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants
                .TYPE_MISSED_CALL_COUNT_CHANGED, this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_MARKET_TYPE_CHANGED,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_ACTIVE_PHONE_CHANGED,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_ZERO_RECENT_LIST, this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants
                .TYPE_MISSED_CALL_COUNT_CHANGED, this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_MARKET_TYPE_CHANGED,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get active phone connection status
     * @param deviceId : Active phone device Id
     * @return int: Connection status
     */
    @Override
    public int getActivePhoneConnectionStatus(String deviceId) {
        TraceLog.entryLog();
        int connectionStatus = BluetoothProfile.STATE_DISCONNECTED;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhoneDeviceId " + deviceId);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_DEVICE_ID, deviceId);
        if (mDeviceDetailsModel != null && deviceId != null) {
            DeviceData deviceData = mDeviceDetailsModel.getDeviceDataFromDeviceId(deviceId);
            if (deviceData != null && deviceData.getProfileMap() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activePhoneDeviceData "
                        + deviceData.toString());
                sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_ACTIVE_PHONE_DEVICE_DATA, deviceData.toString());
                connectionStatus = deviceData.getProfileMap()
                        .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectionStatus "
                        + connectionStatus);
                sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_ACTIVE_PHONE_DEVICE_CONN_STATUS, connectionStatus);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData null ");
                sLogUtility.warn(PhoneHmiLogIds.DEVICEDATA_OR_PROFILEMAP_OBJECT_REFERENCE_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceDetailsmodel null ");
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_MODEL_OBJECT_REFERENCE_IS_NULL);
        }
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Method used for checking whether the recents are already downloaded
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if recents are already downloaded
     */
    @Override
    public boolean getRecentsDataDownloadStatus(String deviceId) {
        boolean downloadStatus = false;
        if (mPhoneServiceInterface != null) {
            downloadStatus =  mPhoneServiceInterface.getRecentsDataDownloadStatus(deviceId);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "PhoneBookModel_getPhoneDataDownloadStatus    ()_PhoneServiceInterface is null");
        }
        return downloadStatus;
    }

    /**
     * @brief Method used for getting connection status of the active device.
     * @return int : Returns the connection status of the device.
     */
    @Override
    public int getActiveDeviceConnectionStatus() {
        TraceLog.entryLog();
        int connectionStatus = BluetoothProfile.STATE_DISCONNECTED;
        String deviceId = mDeviceServiceInterface.getActivePhoneId();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhone " + deviceId);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_DEVICE_ID, deviceId, "ActivePhone " + deviceId);
        Map<String, DeviceData> mPairedDeviceListMap = mDeviceServiceInterface.getPairedDeviceList();
        if (mPairedDeviceListMap != null) {
            DeviceData activeDeviceData = mPairedDeviceListMap.get(deviceId);

            if (activeDeviceData != null && activeDeviceData.getProfileMap() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData "
                        + activeDeviceData.toString());
                sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_DEVICE_DATA, activeDeviceData.toString(),
                        "activeDeviceData " + activeDeviceData.toString());
                connectionStatus = activeDeviceData.getProfileMap()
                        .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectionStatus "
                        + connectionStatus);
                sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_DEVICE_CONN_STATUS, connectionStatus,
                        "connectionStatus " + connectionStatus);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "ActiveDevicedata null ");
                sLogUtility.warn(PhoneHmiLogIds.RM_GADCS_ACTIVE_DVC_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPairedDeviceListMap null ");
            sLogUtility.warn(PhoneHmiLogIds.RM_GADCS_MPAIRED_DVC_LIST_MAP_NULL);
        }
        return connectionStatus;
    }

    /**
     * @brief Method used for getting recents list count.
     * @param deviceId : Represents the device id.
     * @return int : Returns the recents list count
     */
    @Override
    public int getRecentsListCount(String deviceId) {
        TraceLog.entryLog();
        int count = PhoneHmiConstants.NO_CONTACTS_COUNT;
        int countFromService = mPhoneServiceInterface.getRecentsListCount(deviceId);
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "EightPointFour:");
            countFromService = mPhoneServiceInterface.getRecentsListCountByType(deviceId, mRecentCallType);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "countFromService:"
                + countFromService);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_COUNT_FROM_SERVICE, countFromService);
        int countFromHashMap = getRecentsHashMapCount(deviceId);
        if (countFromService != PhoneHmiConstants.NO_CONTACTS_COUNT) {
            if (countFromHashMap == PhoneHmiConstants.NO_CONTACTS_COUNT) {
                count = PhoneHmiConstants.NO_CONTACTS_COUNT;
                fetchRecentsList(deviceId);
            } else {
                count = countFromService;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "count " + count);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_COUNT, count);
        TraceLog.exitLog();
        return count;
    }

    /**
     * @brief Method used for getting recents list count.
     * @param deviceId : Represents the device id.
     * @return int : Returns the recents list count
     */
    @Override
    public int getRecentsListCountAfterPhoneChanged(String deviceId) {
        TraceLog.entryLog();
        int count = PhoneHmiConstants.NO_CONTACTS_COUNT;
        int countFromService = mPhoneServiceInterface.getRecentsListCount(deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "countFromService getRecentsListCountAfterPhoneChanged :"
                + countFromService);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_COUNT_FROM_SERVICE_AFTER_PHONE_CHANGED,
                countFromService);
        int countFromHashMap = getRecentsHashMapCount(deviceId);
        if (countFromService != PhoneHmiConstants.NO_CONTACTS_COUNT) {
            if (countFromHashMap == PhoneHmiConstants.NO_CONTACTS_COUNT) {
                count = PhoneHmiConstants.NO_CONTACTS_COUNT;
                fetchRecentsList(deviceId);
            } else {
                count = countFromService;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "count getRecentsListCountAfterPhoneChanged" + count);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_COUNT_AFTER_PHONE_CHANGED, count);
        TraceLog.exitLog();
        return count;
    }

    /**
     * @brief Method used for fetching the single  missed recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    @Override
    public RecentData getRecentMissedCallData(int index, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_DATA_DEVICEID, deviceId);
        RecentData recentData;
        if (mRecentsIncomingMap != null  && mRecentsMissedMap.get(deviceId) != null && index
                != PhoneHmiConstants.INVALID_POSITION && getRecentsHashMapMissedCallCount(deviceId) > index) {
            recentData = mRecentsMissedMap.get(deviceId).get(index);
        } else {
            recentData = new RecentData();
        }
        TraceLog.exitLog();
        return recentData;
    }

    /**
     * @brief Method used for fetching the single incoming  recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    @Override
    public RecentData getRecentIncomingCallData(int index, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_DATA_DEVICEID, deviceId);
        RecentData recentData;
        if (mRecentsIncomingMap != null && mRecentsIncomingMap.get(deviceId) != null && index
                != PhoneHmiConstants.INVALID_POSITION && getRecentsHashMapIncomingCallCount(deviceId) > index) {
            recentData = mRecentsIncomingMap.get(deviceId).get(index);
        } else {
            recentData = new RecentData();
        }
        TraceLog.exitLog();
        return recentData;
    }

    /**
     * @brief Method used for fetching the single  outgoing recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    @Override
    public RecentData getRecentOutgoingCallData(int index, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_DATA_DEVICEID, deviceId);
        RecentData recentData;
        if (mRecentsOutgoingMap != null && mRecentsOutgoingMap.get(deviceId) != null && index
                != PhoneHmiConstants.INVALID_POSITION && getRecentsHashMapOutgoingCallCount(deviceId) > index) {
            recentData = mRecentsOutgoingMap.get(deviceId).get(index);
        } else {
            recentData = new RecentData();
        }
        TraceLog.exitLog();
        return recentData;
    }

    /**
     * @brief Method invoked when status of the device is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the call status changes to phone fragment presenter
     */
    @Override
    public void rebindSuccessDeviceManager() {
        //Do nothing
    }

    /**
     * @brief This method is used for handling the supported profile list change event
     *        from service.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onSupportedProfileListChanged(@NonNull DeviceData deviceData) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        if (mIStatusChangeListener != null) {
            mIStatusChangeListener.onActivePhoneChanged(deviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RM_OAPC_MIS_STATUS_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(@NonNull String deviceId, @NonNull int hfpStatus) {
        TraceLog.entryLog();
        if (hfpStatus != BluetoothProfile.STATE_CONNECTED) {
            onPbapConnectionStatusChanged(deviceId, BluetoothProfile.STATE_DISCONNECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when PBAP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param pbapStatus : PBAP status.
     */
    @Override
    public void onPbapConnectionStatusChanged(@NonNull String deviceId, @NonNull int pbapStatus) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_PBAP_CHANGE_DEVICE_ID, deviceId);

        if (pbapStatus == BluetoothProfile.STATE_CONNECTED || pbapStatus == BluetoothProfile.STATE_DISCONNECTED) {
            Map<Integer, Integer> connectionMap = mConnectionMap.get(deviceId);

            if (connectionMap != null && connectionMap.get(PhoneHmiConstants.KEY_PBAP_PROFILE) != null
                    && connectionMap.get(PhoneHmiConstants.KEY_PBAP_PROFILE) == pbapStatus) {
                //Do Nothing
            } else {
                connectionMap = new HashMap<>();
                connectionMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, pbapStatus);
                mConnectionMap.put(deviceId, connectionMap);


                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pbapStatus:" + pbapStatus);
                sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_PBAP_CONN_STATUS, pbapStatus,
                        "pbapStatus:" + pbapStatus);

                switch (pbapStatus) {
                    case BluetoothProfile.STATE_CONNECTED:
                        updateRecentsList(deviceId);
                        break;

                    case BluetoothProfile.STATE_DISCONNECTED:
                        List<RecentData> list = mRecentsMap.remove(deviceId);
                        // cancel and remove fetch recents task of disconnected device from map
                        if (mFetchRecentsTaskMap != null && mFetchRecentsTaskMap.containsKey(deviceId)) {
                            if (mFetchRecentsTaskMap.get(deviceId).getStatus() != AsyncTask.Status.FINISHED) {
                                mFetchRecentsTaskMap.get(deviceId).cancel(true);
                            }
                            mFetchRecentsTaskMap.remove(deviceId);
                        } else {
                            // do nothing
                        }
                        if (list != null) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceId
                                    + " removed from mContactsMap");
                            sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_PBAP_CONN_STATUS_CHANGE,
                                    deviceId, deviceId
                                    + " removed from mContactsMap");
                        }
                        break;

                    default:
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                "onPbapConnectionStatusChanged:Default case handled");
                        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_PBAP_CONN_STATUS_DEFAULT,
                                "Default case handled");
                        break;
                }
            }

            DeviceData deviceData = mDeviceDetailsModel.getDeviceConnectionStatus(deviceId);

            if (deviceData != null && deviceData.getProfileMap() != null) {
                HashMap<Integer, Integer> profileStatusHashMap = deviceData.getProfileMap();
                profileStatusHashMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, pbapStatus);
                deviceData.setProfileMap(profileStatusHashMap);

                if (mIStatusChangeListener != null) {
                    mIStatusChangeListener.onPbapStateChanged(deviceData);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.RECENTS_MODEL_PBAP_CHANGE_STATUS_LISTENER_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceData is null!");
                sLogUtility.warn(PhoneHmiLogIds.RECENTS_MODEL_PBAP_CHANGE_DEVICE_PROFILE_DATA_NULL);
            }
        } else {
            //do nothing
            //Only connected and disconnected status needed. All other intermediate states are by-passed

        }
        TraceLog.exitLog();

    }

    /**
     * @brief This method will be invoked when A2dp connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param a2dpStatus : A2dp status.
     */
    @Override
    public void onA2dpConnectionStatusChanged(String deviceId, int a2dpStatus) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param avrcpStatus : AVRCP status.
     */
    @Override
    public void onAvrcpConnectionStatusChanged(String deviceId, int avrcpStatus) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param projectionStatus : Projection status.
     * @param profileType : Type of Projection used.
     */
    @Override
    public void onProjectionConnectionStatusChanged(String deviceId, int projectionStatus, int
            profileType) {
        // Do nothing.
    }

    /**
     * @brief Method to notify Bluetooth device capabilities changed.
     * @param deviceId : Device MAC address.
     */
    @Override
    public void onBtDeviceCapabilitiesChanged(String deviceId) {
        //Do nothing
    }

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) {
        //Do nothing.
    }

    /**
     * @brief Method used for notifying market type change.
     * @param marketType : market type.
     */
    @Override
    public void notifyMarketTypeChanged(int marketType) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_NEW_MARKET_TYPE, marketType);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RecentModel marketType :"
                + marketType);
        mMarketArea = marketType;
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device .
     */
    @Override
    public void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        //Do nothing.
    }

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    @Override
    public RecentData getRecentData(int index, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_DATA_DEVICEID, deviceId);
        RecentData recentData;
        if (mRecentsMap.get(deviceId) != null && index != PhoneHmiConstants.INVALID_POSITION
                && getRecentsHashMapCount(deviceId) > index) {
            recentData = mRecentsMap.get(deviceId).get(index);
        } else {
            recentData = new RecentData();
        }
        TraceLog.exitLog();
        return recentData;

    }

    /**
     * @brief Method to add favorite contact to the device.
     * @param favoriteContactData : Details of the contact.
     * @return boolean : TRUE if add favorite possible, FALSE if max count reached
     */
    @Override
    public boolean addFavoriteContact(FavoriteContactData favoriteContactData) {
        return mPhoneServiceInterface.addFavoriteContact(favoriteContactData);
    }

    /**
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    @Override
    public void removeFavoriteContact(FavoriteContactData favoriteContactData) {
        mPhoneServiceInterface.removeFavoriteContact(favoriteContactData);

    }

    /**
     * @brief Method used for setting the single recent data updated details to index.
     * @param index : Index of the list item.
     * @param recentData : Instance of RecentData.
     * @param deviceId : Device address.
     */
    @Override
    public void setRecentData(int index, RecentData recentData, String deviceId) {
        List<RecentData> list = mRecentsMap.get(deviceId);
        if (list != null  && !list.isEmpty() && getRecentsHashMapCount(deviceId) > index
                && recentData != null) {
            list.set(index, recentData);
            mRecentsMap.put(deviceId, list);
        }
    }

    /**
     * @brief Method used for update Recent contact data.
     * @param favoriteContactData : favorite contact data object.
     * @param deviceId : Device address.
     * @param isFavorite : True if is favorite else false.
     */
    @Override
    public void updateRecentData(FavoriteContactData favoriteContactData, String deviceId, boolean isFavorite) {
        if (deviceId != null && favoriteContactData != null) {
            List<RecentData> list = mRecentsMap.get(deviceId);
            int[] positionArray = mPhoneServiceInterface.getRecentPositionList(favoriteContactData.getContactId());
            List<Integer> positionList = IntStream.of(positionArray).boxed().collect(Collectors.toList());
            sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_UPDATE_RECENT_DATA_POSITION_LIST_SIZE, positionList.size());
            if (!positionList.isEmpty() && list != null && !list.isEmpty()) {
                for (int position : positionList) {
                    if (list.size() > position) {
                        RecentData data = list.get(position);
                        if (data != null) {
                            if (data.getContactNumbers() != null && data.getContactNumbers().isEmpty()) {
                                if (data.getRecentContactNumber().equals(favoriteContactData.getContactNumber())) {
                                    data.setIsFavorite(isFavorite);
                                    list.set(position, data);
                                    mRecentsMap.put(deviceId, list);
                                    break;
                                }
                            } else {
                                if (data.getContactNumbers() != null) {
                                    for (ContactNumber number : data.getContactNumbers()) {
                                        if (number != null && number.getNumber() != null
                                                && number.getNumber().equals(favoriteContactData.getContactNumber())
                                                && number.getType() == favoriteContactData.getContactType()
                                                && data.getContactId() == favoriteContactData.getContactId()) {
                                            int numPosition = data.getContactNumbers().indexOf(number);
                                            number.setFavorite(isFavorite);
                                            data.getContactNumbers().set(numPosition, number);
                                            list.set(position, data);
                                            mRecentsMap.put(deviceId, list);
                                            break;
                                        }
                                    }
                                }
                            }
                        } else {
                            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_MODEL_UPDATE_RECENT_DATA_NULL);
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Recent Data null");
                        }
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_MODEL_UPDATE_RECENT_DATA_INDEX_OUT, position);
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Index out of bounds");

                    }
                }

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Recent list is empty");
                sLogUtility.warn(PhoneHmiLogIds.RM_URD_RCNT_LIST_EMPTY);

            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceId or favoriteContactData is null");
            sLogUtility.warn(PhoneHmiLogIds.RM_URD_DVC_ID_OR_FVRT_CNTCT_DATA_NULL);
        }

    }

    /**
     * @brief Method used for checking whether the recent data is already marked favorite.
     * @param groupPosition : Position of contact.
     * @param childPosition : Position of the contact Number.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contact already marked Favorite else False
     */
    @Override
    public boolean checkIsFavoriteContact(int groupPosition, int childPosition, String deviceId) {
        boolean isFavorite = false;
        RecentData recentData = getRecentData(groupPosition, deviceId);
        if (recentData != null) {
            if (recentData.getContactNumbers().size() > childPosition
                    && recentData.getContactNumbers().get(childPosition) != null) {
                isFavorite = recentData.getContactNumbers().get(childPosition).isFavorite();
            } else {
                isFavorite = recentData.isFavorite();
            }
        }
        return isFavorite;
    }

    /**
     * @brief Method used for notifying recents status changes.
     * @param deviceId : Represents the device id.
     * @param recentsListSize : Represents the recents list size.
     */
    @Override
    public void notifyRecentsListChanged(String deviceId, int recentsListSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId"
                + deviceId + "_recentsListSize_" + recentsListSize);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_DEVICEID, deviceId,
                "deviceId" + deviceId);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_SIZE, recentsListSize,
                "_recentsListSize_" + recentsListSize);
        fetchRecentsList(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when recent list count is zero.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void notifyZeroRecentList(String deviceId) {
        TraceLog.entryLog();
        if (mIStatusChangeListener != null) {
            mIStatusChangeListener.notifyZeroRecentList(deviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RM_NZRL_MIS_STATUS_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a connection to the Service has been established.
     */
    @Override
    public void onBindSuccess() {
        TraceLog.entryLog();
        updateRecentsList(mDeviceServiceInterface.getActivePhoneId());
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set service reference.
     */
    @Override
    public void onRebindSuccess() {
        TraceLog.entryLog();
        // Do Nothing
        TraceLog.exitLog();
    }

    /**
     * @brief to handle the connected device details events.
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        // Need to implement
    }

    /**
     * @brief Method used to get the lastviewed screen id.
     * @return int : return lastviewed screen id.
     */
    @Override
    public int getLastViewedScreen() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "RecentsModel_getLastViewedScreen()_mLastViewedScreenId is= "
                + mLastViewedScreenId);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_GET_LAST_VIEWED_SCREEN, mLastViewedScreenId,
                "RecentsModel_getLastViewedScreen()_mLastViewedScreenId is: " + mLastViewedScreenId);
        return mLastViewedScreenId;
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void setActivePhoneOnCall(String deviceId) {
        TraceLog.entryLog();
        mChangedDeviceId = deviceId;
        if (mCallDetailsModel != null) {
            List<CallData> callDataList = mCallDetailsModel.getCurrentCalls();
            if (callDataList != null && !callDataList.isEmpty()) {
                new Thread(mNotifyRunnable).start();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set active phone when missed call notification is clicked
     * @param deviceId :  represents the device id.
     */
    @Override
    public void setActivePhoneOnMissedCall(String deviceId) {
        if (deviceId != null) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_RECENTS_MODEL_ACTIVE_DEVICE_ON_MISSED_CALL,
                    deviceId);
            mChangedDeviceId = deviceId;
            new Thread(mNotifyRunnable).start();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RM_SAPOMC_DVCID_NULL);
        }
    }

    /**
     * @brief Method to get emergency numbers.
     * @return  List&lt;String&gt; : emergency number list.
     */
    @Override
    public List<String> getEmergencyNumbers() {
        TraceLog.entryLog();
        if (mEmergencyNumbers == null || mEmergencyNumbers.isEmpty()) {
            if (mPhoneServiceInterface != null) {
                List<String> emergencyNumbers = mPhoneServiceInterface.getEmergencyNumbers();
                mEmergencyNumbers = emergencyNumbers;
            }
        }
        TraceLog.exitLog();
        return new ArrayList<>(mEmergencyNumbers);
    }

    /**
     * @brief Method to set current hmi screen for status display.
     * @param screenId : Current screen id.
     */
    @Override
    public void setCurrentHmiScreen(int screenId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Received screen id " + screenId);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_SET_CURRENT_HMI_SCREEN, screenId,
                "Received Screen Id " + screenId);
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.setCurrentHmiScreen(screenId);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "RecentsModel_setCurrentHmiScreen()_mPhoneServiceInterface is null");
            sLogUtility.warn(PhoneHmiLogIds.RECENTS_MODEL_PHONE_SERVICE_INTERFACE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current hmi screen for status display.
     * @return int : Current screen id.
     */
    @Override
    public int getCurrentHmiScreen() {
        TraceLog.entryLog();
        int screenId = mPhoneServiceInterface.getCurrentHmiScreen();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Screen Id " + screenId);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_CURRENT_HMI_SCREEN, screenId,
                "Screen Id " + screenId);
        TraceLog.exitLog();
        return screenId;

    }

    /**
     * @brief Method used to keep the lastviewed screen id.
     * @param lastViewedScreenId : Lastviewed screen id.
     */
    @Override
    public void setLastViewedScreen(int lastViewedScreenId) {
        mLastViewedScreenId = lastViewedScreenId;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "RecentsModel_setLastViewedScreen()_mLastViewedScreenId : "
                + mLastViewedScreenId);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_SET_LAST_VIEWED_SCREEN, mLastViewedScreenId,
                "RecentsModel_setLatViewedScreen()_mLastViewedScreenId = " + mLastViewedScreenId);
    }

    /**
     * @brief Function to check whether the connection status and download data.
     * @param deviceId : device address
     */
    private void updateRecentsList(String deviceId) {
        TraceLog.entryLog();
        int connectionStatus = getActivePhoneConnectionStatus(deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectionStatus:" + connectionStatus);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_CONN_STATUS, connectionStatus,
                "ConnectionStatus:" + connectionStatus);
        if (connectionStatus == BluetoothProfile.STATE_CONNECTED) {
            List<DeviceData> list = mDeviceDetailsModel.getConnectedDevices(
                    PhoneHmiConstants.KEY_PBAP_PROFILE);

            if (list != null && !list.isEmpty()) {

                for (DeviceData deviceData : list) {

                    if (null == mRecentsMap.get(deviceData.getDeviceId())) {
                        mRecentsMap.put(deviceData.getDeviceId(), new ArrayList<RecentData>());
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceData.getDeviceId()
                                + " RecentsModel_updateRecentsList()_is already available");
                        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_DEVICE_ID,
                                         deviceData.getDeviceId(),
                                         deviceData.getDeviceId()
                                                 + " RecentsModel_updateRecentsList()_is already available.");
                    }
                    if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceData.getDeviceId()
                                + "updateRecentsList  8.4 varient ");
                        if (null == mRecentsOutgoingMap.get(deviceData.getDeviceId())) {
                            mRecentsOutgoingMap.put(deviceData.getDeviceId(), new ArrayList<RecentData>());
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceData.getDeviceId()
                                    + " RecentsModel_updateRecentsList()_is already available..");
                            sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_DEVICE_ID,
                                             deviceData.getDeviceId(),
                                             deviceData.getDeviceId()
                                                     + " RecentsModel_updateRecentsList()_is already available...");
                        }
                        if (null == mRecentsIncomingMap.get(deviceData.getDeviceId())) {
                            mRecentsIncomingMap.put(deviceData.getDeviceId(), new ArrayList<RecentData>());
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceData.getDeviceId()
                                    + " RecentsModel_updateRecentsList()_is already available!");
                            sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_DEVICE_ID,
                                             deviceData.getDeviceId(),
                                             deviceData.getDeviceId()
                                                     + " RecentsModel_updateRecentsList()_is already available!!");
                        }
                        if (null == mRecentsMissedMap.get(deviceData.getDeviceId())) {
                            mRecentsMissedMap.put(deviceData.getDeviceId(), new ArrayList<RecentData>());
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceData.getDeviceId()
                                    + " RecentsModel_updateRecentsList()_is already available!!!");
                            sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_DEVICE_ID,
                                             deviceData.getDeviceId(),
                                             deviceData.getDeviceId()
                                                     + " RecentsModel_updateRecentsList()_is already availablee");
                        }
                    }

                    fetchRecentsList(deviceData.getDeviceId());

                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " list is" + list);
                sLogUtility.warn(PhoneHmiLogIds.RM_URL_LIST_EMPTY_OR_NULL);
            }


        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid state " + connectionStatus);
            sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_CONN_STATUS_INVALID, connectionStatus,
                    "Invalid state " + connectionStatus);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the recents list from service.
     * @param deviceId : Represents the device id.
     */
    private void fetchRecentsList(String deviceId) {
        TraceLog.entryLog();
        //recents are fetched only if pabp state is connected.
        int connectionStatus = BluetoothProfile.STATE_DISCONNECTED;
        if (mDeviceDetailsModel != null && deviceId != null) {
            DeviceData deviceData = mDeviceDetailsModel.getDeviceDataFromDeviceId(deviceId);
            if (deviceData != null && deviceData.getProfileMap() != null) {
                connectionStatus = deviceData.getProfileMap()
                        .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
            }
        }
        if (connectionStatus == BluetoothProfile.STATE_CONNECTED) {
            int recentsCount = mPhoneServiceInterface.getRecentsListCount(deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "RecentsModel_fetchRecentsList()_recentsCount:" + recentsCount);
            sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_RECENT_LIST_RECENT_COUNT, recentsCount);
            if ((recentsCount > PhoneHmiConstants.NO_CONTACTS_COUNT)) {
                // cancel fetch recents task if already running and start as new one
                if (mFetchRecentsTaskMap != null) {
                    if (mFetchRecentsTaskMap.containsKey(deviceId)
                            && mFetchRecentsTaskMap.get(deviceId).getStatus() != AsyncTask.Status.FINISHED) {
                        mFetchRecentsTaskMap.get(deviceId).cancel(true);
                    } else {
                        // Do nothing
                    }
                    mFetchRecentsTaskMap.put(deviceId, new FetchRecentsTask());
                    mFetchRecentsTaskMap.get(deviceId).execute(deviceId,
                            String.valueOf(PhoneHmiConstants.NO_CONTACTS_COUNT),
                            String.valueOf(recentsCount));
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.RECENTS_MODEL_FETCH_TASK_NULL);
                }
            } else {
                //do nothing.
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "State disconnected" + connectionStatus);
            sLogUtility.warn(PhoneHmiLogIds.RM_FRL_PBAP_STATE_DISCONNECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting the market Type.
     * @return int : Returns the type of market.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        if (mMarketArea == PhoneHmiConstants.INVALID_TYPE) {
            if (mPhoneServiceInterface != null) {
                mMarketArea = mPhoneServiceInterface.getMarketArea();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "marketType: "
                        + mMarketArea);
                sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_MARKET_TYPE, mMarketArea);

            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPhoneServiceInterface is null");
                sLogUtility.warn(PhoneHmiLogIds.RM_GMA_MPHN_SRVC_INTERFACE_NULL);
            }
        } else  {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "marketType" + mMarketArea);
        }
        TraceLog.exitLog();
        return mMarketArea;
    }

    /**
     * @brief Method used for fetching recents hashmap count.
     * @param deviceId : Represents the device id.
     * @return int : Returns the contacts hashmap count.
     */
    private int getRecentsHashMapCount(String deviceId) {
        TraceLog.entryLog();
        int size = PhoneConstants.DEFAULT_INDEX_ZERO;
        if (mRecentsMap != null && deviceId != null) {
            List<RecentData> list = mRecentsMap.get(deviceId);
            if (list != null && !list.isEmpty()) {
                size = list.size();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "RecentsModel_getRecentsHashMapCount()_mRecentsMap null or deviceId null");
            sLogUtility.warn(PhoneHmiLogIds.RM_GRHMC_MRCNTS_MAP_OR_DVCID_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "RecentsModel_getRecentsHashMapCount()_Recents count: " + size);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_HASH_MAP_COUNT, size,
                "RecentsModel_getRecentsHashMapCount()_Recents count= " + size);
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief Method used for fetching recents hashmap count.
     * @param deviceId : Represents the device id.
     * @return int : Returns the contacts hashmap count.
     */
    private int getRecentsHashMapMissedCallCount(String deviceId) {
        TraceLog.entryLog();
        int size = PhoneConstants.DEFAULT_INDEX_ZERO;
        if (mRecentsMissedMap != null && deviceId != null) {
            List<RecentData> list = mRecentsMissedMap.get(deviceId);
            if (list != null && !list.isEmpty()) {
                size = list.size();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "RecentsModel_getRecentsHashMapMissedCallCount()_mRecentsMap null or deviceId null");
            sLogUtility.warn(PhoneHmiLogIds.RM_GRHMMCC_MRCNTS_MAP_OR_DVCID_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "RecentsModel_getRecentsHashMapMissedCallCount()_Recents count: " + size);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_HASH_MAP_COUNT, size,
                "RecentsModel_getRecentsHashMapMissedCallCount()_Recents count= " + size);
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief Method used for fetching recents hashmap count.
     * @param deviceId : Represents the device id.
     * @return int : Returns the contacts hashmap count.
     */
    private int getRecentsHashMapIncomingCallCount(String deviceId) {
        TraceLog.entryLog();
        int size = PhoneConstants.DEFAULT_INDEX_ZERO;
        if (mRecentsIncomingMap != null && deviceId != null) {
            List<RecentData> list = mRecentsIncomingMap.get(deviceId);
            if (list != null && !list.isEmpty()) {
                size = list.size();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "RecentsModel_getRecentsHashMapIncomingCallCount()_mRecentsMap null or deviceId null");
            sLogUtility.warn(PhoneHmiLogIds.RM_GRHMICC_MRCNTS_MAP_OR_DVCID_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "RecentsModel_getRecentsHashMapIncomingCallCount()_Recents count: " + size);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_HASH_MAP_COUNT, size,
                "RecentsModel_getRecentsHashMapIncomingCallCount()_Recents count: " + size);
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief Method used for fetching recents hashmap count.
     * @param deviceId : Represents the device id.
     * @return int : Returns the contacts hashmap count.
     */
    private int getRecentsHashMapOutgoingCallCount(String deviceId) {
        TraceLog.entryLog();
        int size = PhoneConstants.DEFAULT_INDEX_ZERO;
        if (mRecentsOutgoingMap != null && deviceId != null) {
            List<RecentData> list = mRecentsOutgoingMap.get(deviceId);
            if (list != null && !list.isEmpty()) {
                size = list.size();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mRecentsMap null or deviceId null");
            sLogUtility.warn(PhoneHmiLogIds.RM_GRHMOCC_MRCNTS_MAP_OR_DVCID_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "RecentsModel_getRecentsHashMapOutgoingCallCount()_Recents count: " + size);
        sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_HASH_MAP_COUNT, size,
                "RecentsModel_getRecentsHashMapOutgoingCallCount()_Recents count: " + size);
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        TraceLog.entryLog();
        if (mPersonalActStatusChangeListener != null) {
            mPersonalActStatusChangeListener.onPersonalAccountStatusChanged(updateStatus);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "mPersonalActStatusChangeListener instance is null");
            sLogUtility.warn(PhoneHmiLogIds.RM_OPASC_MPRSNL_ACT_STATUS_CHNG_LSTNR_INSTANCE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the device dnd status.
     * @param status : represents the dnd status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        if (mMissedCallAndDndAlertListener != null) {
            mMissedCallAndDndAlertListener.notifyDndStatusChanged(status, deviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RM_NDSC_MISSED_CALL_AND_DND_ALERT_LSTNR_NULL);
        }

    }

    /**
     * @brief Method to notify missed call count on dnd mode.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        if (mMissedCallAndDndAlertListener != null) {
            mMissedCallAndDndAlertListener.notifyMissedCallCounterChanged(count, deviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RM_NMCCC_MMISSED_CALL_AND_DND_ALERT_LSTNR_NULL);
        }

    }

    /**
     * @brief AsyncTask class for fetch contacts.
     */
    private class FetchRecentsTask extends AsyncTask<String, Void, Void> {

        /**
         * Represents the list of recent data.
         */
        List<RecentData> mRecentsList;

        /**
         * Represents the list of missed callrecent data.
         */
        List<RecentData> mRecentsMissedCallList;

        /**
         * Represents the list of incoming recent data.
         */
        List<RecentData> mRecentsIncomingList;

        /**
         * Represents the list of outgoing recent data.
         */
        List<RecentData> mRecentsOutgoingList;

        /**
         * Represents the device id.
         */
        String mDeviceId;

        /**
         * @brief Method used to get contacts List.
         * @param strings : Array of strings which contains deviceId,
         *               startIndex,endCount respectively.
         */
        @Override
        protected Void doInBackground(String[] strings) {
            TraceLog.entryLog();
            mDeviceId = strings[PhoneHmiConstants.DEFAULT_INDEX_ZERO];
            int startIndex = Integer.parseInt(strings[PhoneHmiConstants.DEFAULT_INDEX_ONE]);
            int endCount = Integer.parseInt(strings[PhoneHmiConstants.DEFAULT_INDEX_TWO]);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId: " + mDeviceId
                    + " startIndex " + startIndex + " endCount " + endCount);
            sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_FETCH_RECENT_PARAMS, new Integer[]{startIndex, endCount},
                    " startIndex " + startIndex + " endCount " + endCount);
            sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_FETCH_RECENT_ID, mDeviceId,
                    "deviceId: " + mDeviceId);
            mRecentsList = mPhoneServiceInterface.getRecentsList(mDeviceId, startIndex, endCount);
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                //Recent list item count of each call type should vary.So need to fetch corresponding
                //number of items only for each calltype.
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " fetch task 8.4 varient ");

                int outGoingCount = mPhoneServiceInterface.getRecentsListCountByType(mDeviceId, CallLog.Calls
                        .OUTGOING_TYPE);
                int incomingCount = mPhoneServiceInterface.getRecentsListCountByType(mDeviceId, CallLog.Calls
                        .INCOMING_TYPE);
                int missedCount = mPhoneServiceInterface.getRecentsListCountByType(mDeviceId, CallLog.Calls
                        .MISSED_TYPE);
                mRecentsOutgoingList = mPhoneServiceInterface.getRecentsListByType(mDeviceId,
                        startIndex, outGoingCount, CallLog.Calls
                                .OUTGOING_TYPE);
                mRecentsMissedCallList = mPhoneServiceInterface.getRecentsListByType(mDeviceId,
                        startIndex, missedCount, CallLog.Calls.MISSED_TYPE);
                mRecentsIncomingList = mPhoneServiceInterface.getRecentsListByType(mDeviceId,
                        startIndex, incomingCount, CallLog.Calls.INCOMING_TYPE);
                sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_FETCH_RECENT_INDIVIDUAL_COUNT,
                        new Integer[]{outGoingCount, missedCount, incomingCount});
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " outGoingCount: " + outGoingCount
                        + "incomingCount: " + incomingCount + "missedCount: " + missedCount);
            }
            TraceLog.exitLog();
            return null;
        }

        /**
         * @brief This method is called after doInBackground method completes processing.
         * @param param : Result from doInBackground method.
         */
        @Override
        protected void onPostExecute(Void param) {
            super.onPostExecute(param);
            TraceLog.entryLog();
            mRecentsMap.put(mDeviceId, mRecentsList);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "RecentsModel_onPostExecute()_Recents count: " + mRecentsList.size());
            sLogUtility.info(PhoneHmiLogIds.RECENTS_MODEL_FETCH_RECENT_LIST, mRecentsList.size(),
                    "RecentsModel_onPostExecute()_Recents count: " + mRecentsList.size());

            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " fetch task 8.4 varient in Postexecute");
                //Modification based on CACDF-35683
                //Concurrent hasmap cannot have null key or value
                if (mDeviceId != null) {
                    if (mRecentsIncomingList != null) {
                        mRecentsIncomingMap.put(mDeviceId, mRecentsIncomingList);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "IncomingListSize: "
                                + mRecentsIncomingList.size());
                    }
                    if (mRecentsOutgoingList != null) {
                        mRecentsOutgoingMap.put(mDeviceId, mRecentsOutgoingList);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " OutgoingListSize : "
                                + mRecentsOutgoingList.size());
                    }
                    if (mRecentsMissedCallList != null) {
                        mRecentsMissedMap.put(mDeviceId, mRecentsMissedCallList);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " MissedListSize : "
                                + mRecentsMissedCallList.size());
                    }
                }
            }

            if (mIStatusChangeListener != null) {
                mIStatusChangeListener.notifyRecentsListChanged(mDeviceId, mRecentsList.size());
            } else {
                sLogUtility.warn(PhoneHmiLogIds.RM_OPE_MIS_STATUS_CHNG_LSTNR_NULL);
            }
            // remove fetch recents task from mFetchRecentsTaskMap when the task is finished
            if (mFetchRecentsTaskMap != null && mFetchRecentsTaskMap.get(mDeviceId) != null) {
                mFetchRecentsTaskMap.remove(mDeviceId);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This method is used for set recent call type.
     * @param type : Type of recent call.
     */
    @Override
    public void setRecentListType(int type) {
        TraceLog.entryLog();
        this.mRecentCallType = type;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mRecentCallType: " + mRecentCallType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get recent list call type
     * @return int : Recent list call type.
     */
    @Override
    public int getRecentListType() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getRecentCallType: " + mRecentCallType);
        TraceLog.exitLog();
        return mRecentCallType;
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (emergencyNumbers != null) {
            mEmergencyNumbers = new ArrayList<>(emergencyNumbers);
        }
        TraceLog.exitLog();
    }
}
