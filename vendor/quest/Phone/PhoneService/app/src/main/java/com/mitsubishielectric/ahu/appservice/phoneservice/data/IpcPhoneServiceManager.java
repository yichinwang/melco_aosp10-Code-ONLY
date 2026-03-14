/**
 * @file      IpcPhoneServiceManager.java
 * @brief     Class for communicating with the IPC service manager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandhya V K
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.DisplayInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IIpcDisplayListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This will connect to IPC service for passing Phone Service Information.
 */
public class IpcPhoneServiceManager {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * constant instance used for default string
     */
    private static final String DEFAULT_EMPTY_STRING = "";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_IPC_PS_MANAGER = "IpcPhoneServiceManager";

    /**
     * Constant value for TraceLog.
     */
    private static final String IPCMANAGER_SERVICE_BINDING_FAILED = "IpcManagerService service binding failed";

    /**
     * Constant value for TraceLog.
     */
    private static final String INFO_CODE = " infocode : ";

    /**
     * Constant value for TraceLog.
     */

    private static final String NOTIFY_IPC_BROWING_HANDLER =
            "PS ipcphoneservicemanager notifyIpcBrowsingHandler hashMap value is null";

    /**
     * Constant value for TraceLog.
     */
    private static final String PHONECALLLIST_NULL_EMPTY = "phoneCallList is null or empty";

    /**
     * Constant value for TraceLog.
     */
    private static final String CALL_LIST_NULL = "mRemainingCallList is null";

    /**
     * Constant value for Tracelog.
     */
    private static final String HASHMAP_NULL = "hashMap value is null";

    /**
     * Constant value for TraceLog.
     */
    private static final String PHONE_REPETITION = "mIsPhoneRepetition ;";

    /**
     * Constant value for TraceLog.
     */
    private static final String BATTERY_LEVEL = " Battery level ";

    /**
     * Constant value for TraceLog.
     */
    private static final String POWER_SIGNAL = " Power signal ";

    /**
     * Constant value for TraceLog.
     */
    private static final String DEVICE_NAME = " Device name ";

    /**
     * Constant value for TraceLog.
     */
    private static final String CONNECTED_PHONE_ID = " Connected phoneId ";

    /**
     * Constant value for TraceLog.
     */
    private static final String FAVOURITE = " Favorite ";

    /**
     * Constant value for TraceLog.
     */
    private static final String INVALID_CALL_STATUS = " Invalid call Status ";

    /**
     * Constant value for TraceLog.
     */
    private static final String CALL_STATUS = " callStatus ";

    /**
     * Constant value for TraceLog.
     */
    private static final String CALL_STATUS_FOR_CALL_BACK = " callStatusForCallBack ";

    /**
     * Constant value for Tracelog.
     */
    private static final String IPCPHONESERVICE_NOTIFY =
            "PS ipcphoneservicemanager notifyIpcCallHandler hashMap value is null";

    /**
     * Constant value for TraceLog.
     */
    private static final String BROWSING_STATUS_INFO = " notifyPhoneBrowsingStatusInformation mIpcManager. infocode : ";

    /**
     * Constant value for TraceLog.
     */
    private static final String CALL_LIST = " callList ";

    /**
     * Constant value for TraceLog.
     */
    private static final String BROWSE_INFO_CODE = "Infocode ";

    /**
     * Constant value for TraceLog.
     */
    private static final String SIZE = " Size ";

    /**
     * Constant value for TraceLog.
     */
    private static final String FAV_CONTACT_LIST = " favContactList ";

    /**
     * Constant value for Tracelog.
     */
    private static final String HASHMAP = ",hashmap:";

    /**
     * Constant value for Log.
     */
    private static final String TYPE = "type ";

    /**
     * Constant value for Log.
     */
    private static final String  HASH_MAP = "  hashmap = ";

    /**
     * Constant value for Tracelog.
     */
    private static final String INVALID_TYPE = "Invalid Type";

    /**
     * Constant value for Tracelog.
     */
    private static final String LOG_NULL_OR_EMPTY = " null or empty";

    /**
     * Constant value for Tracelog.
     */
    private static final String LOG_PHONE_CALL_LIST = "phoneCallList ";

    /**
     * Constant value for Tracelog.
     */
    private static final String LOG_PHONE_POPUP_IN_CLUSTER = "Notification for Phone Popup display in Cluster ";

    /**
     * Max frame size that can be sent through IPC
     */
    private static final int MAX_FRAME_SIZE = 4;

    /**
     * Status of acknowledgement of previous transmission (Received last one)
     */
    private static final int IPC_ACKNOWLEDMENT_STATUS_SUCCESS = 0;

    /**
     * Status of acknowledgement of previous transmission
     */
    private static final int CONSTANT_VALUE_ZERO = 0;

    /**
     * Constant value one
     */
    private static final int CONSTANT_VALUE_ONE = 1;

    /**
     * Invalid case multi frame to handle default case
     */
    private static final int INVALID_CASE_MULTIFRAME = 100;

    /**
     * Invalid case multi frame to handle default case
     */
    private static final String MULTICALL_SEPARATOR = "↔";

    /**
     * Type of IPC request from PhoneService PhoneInformation
     */
    private static final int IPC_REQUEST_TYPE_PHONE_INFORMATION = 200;

    /**
     * Type of IPC request from PhoneService PhoneStatusInformation
     */
    private static final int IPC_REQUEST_TYPE_PHONE_STATUS_INFORMATION = 201;

    /**
     * Type of IPC request from PhoneService PhoneBrowsingInformation
     */
    private static final int IPC_REQUEST_TYPE_PHONE_BROWSING_INFORMATION = 202;

    /**
     * Type of IPC request from PhoneService PhoneBrowsingUpdate
     */
    private static final int IPC_REQUEST_TYPE_PHONE_BROWSING_UPDATE = 203;

    /**
     * Type of IPC request from PhoneService PhoneBrowsingEmpty
     */
    private static final int IPC_REQUEST_TYPE_PHONE_BROWSING_EMPTY = 204;

    /**
     * Type of IPC request from PhoneService PhoneShowBrowsing
     */
    private static final int IPC_REQUEST_TYPE_PHONE_SHOW_BROWSING = 205;

    /**
     * Type of IPC request from PhoneService PhoneClearBrowsing
     */
    private static final int IPC_REQUEST_TYPE_PHONE_CLEAR_BROWSING = 206;

    /**
     * Type of IPC request from PhoneService PhoneExitBrowsing
     */
    private static final int IPC_REQUEST_TYPE_PHONE_EXIT_BROWSING = 207;

    /**
     * Type of IPC request from PhoneService PhonePopupSetting
     */
    private static final int IPC_REQUEST_TYPE_PHONE_POPUP_SETTING = 208;

    /**
     * Stores list of telecomId.
     */
    private static HashMap<String, String> sTelecomIdMap = new HashMap<>();

    /**
     * IpcPhoneServiceManager instance
     */
    private static IpcPhoneServiceManager sInstance;

    /**
     * Saves the Context.
     */
    private static Context sContext = null;

    /**
     * Last call state send to IPC
     */
    private int mAudioStateWhileSendingLastSignal = 0;

    /**
     * Stores last notified call status details.
     */
    private HashMap<String, Integer> mLastNotifiedCallStatus = new HashMap<>();

    /**
     * Stores call notified device's id
     */
    private String mCallNotifiedDeviceId = null;

    /**
     * Variable to store object of IpcManager.
     */
    private IpcManager mIpcManager;

    /**
     * Variable to store object of Iipcmanagerserviceinterface.
     */
    private Iipcmanagerserviceinterface mIpcInterface;

    /**
     * Variable to store object of IipcManagerTelematicRequestInterface.
     */
    private IipcManagerTelematicRequestInterface mIpcTelematicInterface;

    /**
     * Variable to store object of IpcServiceConnection
     */
    private IpcServiceConnection mIpcServiceConnection;

    /**
     * Instance of IIpcPhoneServiceNotifications
     */
    private IIpcPhoneServiceNotifications mIIpcPhoneServiceNotifications;

    /**
     * Instance that returns the Phone Repetition proxy status.
     */
    private boolean mIsPhoneRepetition = PhoneServiceConstants.PHONE_REPETITION_STATUS_FALSE;

    /**
     * Instance to represent IpcManagerEventHandler
     */
    private IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler;

    /**
     * Instance that returns the Phone Browsing proxy status.
     */
    private boolean mIsPhoneBrowsingEnabled = PhoneServiceConstants.PHONE_BROWSING_STATUS_FALSE;

    /**
     * Instance that returns the Phone Repetition proxy status.
     */
    private boolean mIsPhoneRepetitionEnabled = PhoneServiceConstants.PHONE_REPETITION_STATUS_FALSE;

    /**
     * Variable to store previously received VehicleSetup.PhoneRepetition
     */
    private boolean mIsPhoneRepetitionPrevious = PhoneServiceConstants.PHONE_REPETITION_STATUS_FALSE;

    /**
     * Variable to store the device id .
     */
    private String mDeviceId = null;

    /**
     * Instance of ESystemState
     */
    private ESystemState mSystemState;

    /**
     * Pending PhoneInformation / Last sent browsing list to Ipc
     */
    private List<CallListItem> mIpcPendingBrowsingList;

    /**
     * Global list to keep full browsing list (Recent call list / Favorite list)
     */
    private List<CallListItem> mRemainingCallList = null;

    /**
     * Presently sending browsing list type (Call list / Favorite)
     */
    private int mBrowsingListType;

    /**
     * Type of last IPC request from PhoneService
     */
    private  int mLastIpcRequestType = -1;

    /**
     * Pending PhoneInformation / Lat sent PhoneInformation to Ipc
     */
    private List<CallData> mIpcPendingPhoneInformation;

    /**
     * Pending PhoneStatusInformation / Lat sent PhoneStatusInformation to Ipc
     */
    private String mIpcPendingPhoneStatusInformation;

    /**
     * Last sent PhoneStatusInformation to Ipc
     */
    private PhoneStatus mIpcLastPhoneStatusInformation;

    /**
     * Last sent Phone device id to Ipc
     */
    private String mIpcLastPhoneDeviceId;

    /**
     * Stores request queue of call list / favorite list of connected devices.
     */
    private ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> mPendingRequestQueue = null;

    /**
     * Instance to store the last Phone connection status.
     */
    private int mLastNotifiedConnectionStatus = PhoneServiceConstants
            .IpcManagerHandlerCallback.IPC_ON_PHONE_DISCONNECTED;

    /**
     * Variable to store device id of last disconnection notified to Ipc
     */
    private String mLastDisconnectionNotifiedDeviceId;

    /**
     * Stores the infoCode ('Phone ready' or 'phone status') of notified devices.
     */
    private Map<String, Integer> mIpcNotifiedDevicesMap = new ConcurrentHashMap<>();

    /**
     * @brief IIpcDisplayListener listener for IPCMS communication
     */
    IIpcDisplayListener.Stub mIpcDisplayListener = new IIpcDisplayListener.Stub() {

        /**
         * Method to handle the acknowledge of last transmission
         * @param status Current status of VCPU response.
         */
        @Override
        public void notifyStatus(int status) {
            TraceLog.entryLog();
            TraceLog.log(Log.DEBUG, PhoneServiceConstants.TAG, "IPC acknowledgement block executing");
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_TRANSMISSION_ACKNOWLEDGEMENT,
                    "IPC acknowledgement block executing Status " + status);
            if (mLastIpcRequestType == IPC_REQUEST_TYPE_PHONE_BROWSING_INFORMATION) {
                //Last Ipc request was browsing list
                onPhoneBrowsingListAcknowledgement(status);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method notifies display information.
         * @param displayInformation Current display information.
         */
        @Override
        public void notifyDisplayInfo(DisplayInformation displayInformation) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyDisplayInfo block executing");
            sLogerInstance.info(PhoneServiceLogIds.PS_IPCPSM_NOTIFY_DISPLAY_INFO_FROM_IPC,
                    "notifyDisplayInfo received from IPC",
                    "notifyDisplayInfo received from IPC");
            if (mIIpcPhoneServiceNotifications != null) {
                mIIpcPhoneServiceNotifications.notifyDisplayInfo(displayInformation);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_NOTIFY_DISPLAY_INFO);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief IipcManagerServiceListener implementation to receive VEHICLE_SETUP.PhoneRepetition
     */
    IipcMangerServiceListener.Stub mIpcManagerServiceListener = new IipcMangerServiceListener.Stub() {

        /**
         * @brief Telematic VehicleSetup change notify
         * @param kind : Kind of settings
         * @param value : Updated value of settings after change
         * @throws RemoteException : throws RemoteException
         */
        @Override
        public void notifyStatus(int kind, int value) throws RemoteException {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "IipcMangerServiceListener notifyStatus "
                    + "kind " + kind + " value " + value);
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_IPC_LISTENER_NOTIFY_STATUS,
                    new Integer[]{kind, value});
            onTelematicSettingChangeNotified(kind, value);
        }

        /**
         * @brief Telematic VehicleSetup all settings change notify
         * @param  telematicSettingRequest : Telematic settings request data
         * @throws RemoteException : throws RemoteException
         */
        @Override
        public void notifyAllStatus(TelematicSettingRequest telematicSettingRequest) throws RemoteException {
            //No change
        }

        /**
         * @brief Telematic VehicleSetup change notify with result
         * @param kind : Kind of Settings
         * @param value : Updated value of settings after change
         * @param requestResult : Request result
         */
        @Override
        public void notifyStatusWithRequestRes(int kind, int value, int requestResult) throws RemoteException {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "IipcMangerServiceListener "
                    + "notifyStatusWithResult " + "kind " + kind + " value " + value + " result " + requestResult);
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_IPC_LISTENER_NOTIFY_STATUS_WITH_RESULT,
                    new Integer[]{kind, value, requestResult});
            if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                    PhoneServiceConstants.IpcDataType.IPC_NOTIFY_TELEMATIC_SETTING_CHANGE_WITH_RESULT)) {
                //Check vehicle support for Telematic Setting change with result (Only  for Promaster)
                if (requestResult == IpcManagerConstants.IpcRequestResult.SUCCESS) {
                    onTelematicSettingChangeNotified(kind, value);
                } else {
                    //Do nothing. Request result is already logged before
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "IipcMangerServiceListener "
                        + "notifyStatusWithResult Unsupported vehicle");
                sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_NOTIFY_STATUS_WITH_RESULT_UNSUPPORTED_VEHICLE);
            }
        }
    };

    /***
     * @brief constructor of IpcPhoneServiceManager to bind IpcManagerService.
     * @param context : passing the phone service context.
     */
    private IpcPhoneServiceManager(Context context, IIpcPhoneServiceNotifications iIpcPhoneServiceNotifications) {
        TraceLog.entryLog();
        mIpcServiceConnection = new IpcServiceConnection();
        mIIpcPhoneServiceNotifications = iIpcPhoneServiceNotifications;
        mIpcPhoneServiceManagerEventHandler = new IpcPhoneServiceManagerEventHandler(this);
        Intent intentIpcService = new Intent(PhoneServiceConstants.IPC_SERVICE_PACKAGE_NAME);
        intentIpcService.setClassName(PhoneServiceConstants.IPC_SERVICE_PACKAGE_NAME,
                PhoneServiceConstants.IPC_SERVICE_CLASS_NAME);
        mPendingRequestQueue = new ConcurrentHashMap<>();
        if (context.bindService(intentIpcService, mIpcServiceConnection, Context.BIND_AUTO_CREATE)) {
            sLogerInstance.info(PhoneServiceLogIds
                    .PHONE_SERVICE_IPC_MANAGER_SERVICE_BINDING_SUCCESS,
                    "IpcManagerService service binding success");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "IpcManagerService service binding success");
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, IPCMANAGER_SERVICE_BINDING_FAILED);
            sLogerInstance.error(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_SERVICE_BINDING_FAILED);
            TraceLog.qLog(Log.ERROR, PhoneServiceConstants.TAG, IPCMANAGER_SERVICE_BINDING_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get the instance of IpcPhoneServiceManager.
     * @return IpcPhoneServiceManager: IpcPhoneServiceManager instance.
     */
    public static synchronized IpcPhoneServiceManager getInstance(Context context,
                                       IIpcPhoneServiceNotifications iIpcPhoneServiceNotifications) {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new IpcPhoneServiceManager(context, iIpcPhoneServiceNotifications);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_SINSTANCE_IS_NOT_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "sInstance is not null");
        }
        sContext = context;
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief ServiceConnection class of IPC service connection.
     */
    private class IpcServiceConnection implements ServiceConnection {

        /**
         * @brief This method is called when the the IPC service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            sLogerInstance.debug(PhoneServiceLogIds.PHONE_SERVICE_IPC_SERVICE_CONNECTED);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "IPC service connected");
            IpcManager.setBinder(service);
            mIpcInterface = Iipcmanagerserviceinterface.Stub.asInterface(service);
            mIpcManager = IpcManager.getInstance();
            mIpcManager.subscribePhoneDisplay(mIpcDisplayListener);
            try {
                if (mIpcInterface != null) {
                    mIpcTelematicInterface = mIpcInterface.getBinderForTelematicRequest();
                    if (mIpcTelematicInterface != null) {
                        int phoneRepetitionStatus = mIpcTelematicInterface.getStatus(
                                PhoneServiceConstants.Kind.DISPLAY_PHONE_REPETITION);
                        mIsPhoneRepetitionEnabled = (phoneRepetitionStatus == CONSTANT_VALUE_ONE);
                        mIsPhoneRepetitionPrevious = mIsPhoneRepetitionEnabled;
                        mIpcTelematicInterface.subscribeIpcServiceListener(
                                PhoneServiceConstants.Kind.DISPLAY_PHONE_REPETITION,
                                mIpcManagerServiceListener);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "IipcMangerServiceListener bind");
                        sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_IPC_LISTENER_BIND);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "IipcManagerTelematicRequestInterface is null");
                        sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_IPCMS_TELEMATIC_INTERFACE_NULL);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "Iipcmanagerserviceinterface is null");
                    sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_IPCMS_INTERFACE_NULL);
                }
            } catch (RemoteException exception) {
                sLogerInstance.warn(
                        PhoneServiceLogIds.PHONE_SERVICE_IPC_PSM_TELEMATIC_REQUEST_BINDER_REMOTE_EXCEPTION,
                        exception.toString());
                TraceLog.exceptionLog(PhoneServiceConstants.TAG, exception);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the IPC service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            sLogerInstance.debug(PhoneServiceLogIds.PHONE_SERVICE_IPC_SERVICE_DISCONNECTED);
            if (mIpcManager != null) {
                mIpcManager.unSubscribePhoneDisplay(mIpcDisplayListener);
            } else {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "mIpcManager intance Null");
            }
            if (mIpcTelematicInterface != null) {
                try {
                    mIpcTelematicInterface.unsubscribeIpcServiceListener(
                            PhoneServiceConstants.Kind.DISPLAY_PHONE_REPETITION, mIpcManagerServiceListener);
                } catch (RemoteException exception) {
                    sLogerInstance.warn(
                            PhoneServiceLogIds.PHONE_SERVICE_IPC_PSM_TELEMATIC_REQUEST_UNBIND_REMOTE_EXCEPTION,
                            exception.toString());
                    TraceLog.exceptionLog(PhoneServiceConstants.TAG, exception);
                }
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "IPC service disconnected");
        }
    }

    /**
     * @brief On Phone Browsing list Acknowledgement received from IpcManagerService
     * @param acknowledgment : Acknowledgment status
     */
    private void onPhoneBrowsingListAcknowledgement(int acknowledgment) {
        TraceLog.entryLog();
        if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_ACK_PHONE_BROWSING_SUPPORT)) {
            if (acknowledgment == IPC_ACKNOWLEDMENT_STATUS_SUCCESS && mRemainingCallList != null
                    && !mRemainingCallList.isEmpty()) {
                //Acknowledgement success and remainingCallList is not empty
                //Send the next set from remainingCallList
                sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MNGR_TRANSMISSION_ACKNOWLEDGEMENT_SUCCESS,
                        "IPC_ACKNOWLEDMENT_STATUS Success and mRemainingCallList Size "
                                + mRemainingCallList.size());
                int type;
                if (mRemainingCallList.size() > MAX_FRAME_SIZE) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Full list available to send");
                    type = mBrowsingListType;
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Last frame to send");
                    switch (mBrowsingListType) {
                        case PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL:
                            type = PhoneServiceConstants.PhoneBrowsingInfoCode.LAST_MULTI_FRAME_LAST_CALL;
                            break;

                        case PhoneServiceConstants.FavoriteContactsInfoCode.FULL_FAVORITE_LIST:
                            type = PhoneServiceConstants.FavoriteContactsInfoCode.LAST_MULTIFRAME_FAVORITE;
                            break;

                        default:
                            type = INVALID_CASE_MULTIFRAME;
                            break;
                    }
                }
                mIpcPendingBrowsingList = null;
                notifyPhoneBrowsingStatus(type, mRemainingCallList, mDeviceId);

            } else if (acknowledgment == IPC_ACKNOWLEDMENT_STATUS_SUCCESS && mIpcPendingBrowsingList != null) {
                //Acknowledgement is Success and the pendingBrowsingList is not null
                //That means last transmission was browsing list
                //Send the next list as remainingCallList is empty
                sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MANAGER_ACKNOWLEDGEMENT_SUCCESS_PENDING_LIST);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PHONE_SERVICE_IPC_MANAGER_ACKNOWLEDGEMENT_SUCCESS_PENDING_LIST"
                                + " Not received or completed sending a list");
                removeFromPendingQueueIfPresent(mDeviceId, mBrowsingListType);
                Map<String, Map<Integer, List<CallListItem>>> nextEntry = nextEntryFromPendingQueue(mDeviceId);
                if (nextEntry != null && !nextEntry.isEmpty() && nextEntry.entrySet().iterator().hasNext()) {
                    mDeviceId = nextEntry.entrySet().iterator().next().getKey();
                    Map<Integer, List<CallListItem>> entryItem = nextEntry.entrySet().iterator().next().getValue();
                    if (entryItem != null && !entryItem.isEmpty()) {
                        mBrowsingListType = entryItem.entrySet().iterator().next().getKey();
                        mIpcPendingBrowsingList = null;
                        notifyPhoneBrowsingStatus(mBrowsingListType,
                                entryItem.entrySet().iterator().next().getValue(), mDeviceId);
                    } else {
                        sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MANAGER_ACKNOWLEDGEMENT_ENTRY_ITEM_EMPTY,
                                "entryItem is empty");
                    }
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MANAGER_ACKNOWLEDGEMENT_NEXT_ENTRY_EMPTY);
                }
            } else if (acknowledgment != IPC_ACKNOWLEDMENT_STATUS_SUCCESS && mIpcPendingBrowsingList != null
                    && !mIpcPendingBrowsingList.isEmpty()) {
                //Acknowledgement is failure and pendingBrowsinglist is not empty
                //Resend the last send list again to Ipc
                sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MANAGER_ACKNOWLEDGEMENT_FALSE_BROWSING_LIST,
                        " Size of pending list " + mIpcPendingBrowsingList.size());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PHONE_SERVICE_IPC_MANAGER_ACKNOWLEDGEMENT_FALSE_BROWSING_LIST"
                                + " Size of pending list " + mIpcPendingBrowsingList.size());
                notifyPhoneBrowsingStatus(mBrowsingListType, mIpcPendingBrowsingList, mDeviceId);
            } else {
                //Do nothing
            }
        } else {
            //No vehicle support. Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Telematic VehicleSetup change notified
     * @param kind : Kind of Settings
     * @param value : Updated value of settings after change
     */
    private void onTelematicSettingChangeNotified(int kind, int value) {
        TraceLog.entryLog();
        if (kind == PhoneServiceConstants.Kind.DISPLAY_PHONE_REPETITION) {
            mIsPhoneRepetitionEnabled = (value == CONSTANT_VALUE_ONE);
            if (!mIsPhoneRepetitionEnabled && mIsPhoneRepetitionPrevious
                    && !mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                    PhoneServiceConstants.IpcDataType.NO_CLEAR_PHONE_SUPPORT)) {
                //Send clear phone when Phonerepetition changes to Absent(0) from Present(1)
                mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                        .obtainMessage(PhoneServiceConstants
                                .IpcManagerHandlerCallback.IPC_ON_CONN_STS_CLEAR_NOTIFICATION));
            } else {
                //DO nothing
            }
            mIsPhoneRepetitionPrevious = mIsPhoneRepetitionEnabled;
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "VEHICLE_SETUP.PhoneRepetition "
                    + mIsPhoneRepetitionEnabled);
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_IPC_LISTENER_PHONE_REPETITION_ENABLED_STATUS,
                    mIsPhoneRepetitionEnabled);
        } else {
            //Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface received value from call status changed.
     * @param callList : List of CallData instance
     */
    public synchronized void notifyIpcCallStatus(List<CallData> callList) {
        TraceLog.entryLog();
        List<CallData> phoneCallList = new ArrayList<>(callList);
        if (mIpcPhoneServiceManagerEventHandler != null) {
            // removed isPhoneBrowsingEnabled() check since it is not necessary as in CACDF-21665
            if (!phoneCallList.isEmpty() && isPhoneSupportForCluster()) {
                sLogerInstance.info(PhoneServiceLogIds.PS_IPC_NOTIFY_IPC_CALL_STATUS_CALL_LIST_SIZE,
                        phoneCallList.size(),
                        "PhoneCallList.size(): " + phoneCallList.size());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneCallList.size(): "
                        + phoneCallList.size());
                //Add CallData list to Pending CallData list without affecting actual values
                addCallDataListToPendingPhoneInformation(phoneCallList);
                //CACDF -23089
                phoneCallList = getSortedCallList(phoneCallList);
                if (phoneCallList.size() == PhoneServiceConstants.CALL_LIST_COUNT_ONE) {
                    notifySingleCallList(phoneCallList);
                } else {
                    ConcurrentHashMap<String, List<CallData>> hashMap = sortByDeviceId(phoneCallList);
                    String firstDeviceId = hashMap.entrySet().iterator().next().getKey();
                    String secondDeviceId = firstDeviceId;
                    for (Map.Entry<String, List<CallData>> map : hashMap.entrySet()) {
                        if (map.getKey() != null && !map.getKey().equals(firstDeviceId)) {
                            secondDeviceId = map.getKey();
                            break;
                        }
                    }
                    if (!firstDeviceId.equals(secondDeviceId)) {
                        //Multi phone
                        List<CallData> newCallList = new ArrayList<>();
                        for (CallData callData : phoneCallList) {
                            if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                                //Incoming call on second phone for WL/MX - Multiphone
                                CallData secondIncomingCallData = getNewCallDataFromParameter(callData);
                                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                                        PhoneServiceConstants.IpcDataType.MULTI_PHONE_WL_OR_MX)) {
                                    secondIncomingCallData.setCallStatus(PhoneServiceConstants.IpcManagerHandlerCallback
                                            .IPC_WL_OR_MX_SECOND_PHONE_INCOMING_CALL);
                                    newCallList.add(secondIncomingCallData);
                                } else if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                                        PhoneServiceConstants.IpcDataType.MULTI_PHONE_BEV)) {
                                    //Incoming call on second phone for BEV - Multiphone
                                    newCallList.add(secondIncomingCallData);
                                } else {
                                    //Do nothing
                                }
                                break;
                            } else if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                                //Second incoming call ignored
                                CallData activeCallData = getNewCallDataFromParameter(
                                        phoneCallList.get(CONSTANT_VALUE_ZERO));
                                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                                        PhoneServiceConstants.IpcDataType.MULTI_PHONE_WL_OR_MX)) {
                                    activeCallData.setCallStatus(PhoneServiceConstants.IpcManagerHandlerCallback
                                            .IPC_WL_OR_MX_MULTIPHONE_IGNORE);
                                    newCallList.add(activeCallData);
                                }
                            } else {
                                //Do Nothing.
                            }
                        }
                        //Incoming call on second device
                        if (newCallList.size() > CONSTANT_VALUE_ZERO) {
                            notifySingleCallList(newCallList);
                        }
                    } else {
                        //Multi call
                        List<CallData> newCallList = new ArrayList<>();
                        CallData callDataOne = getNewCallDataFromParameter(phoneCallList.get(CONSTANT_VALUE_ZERO));
                        CallData callDataTwo = getNewCallDataFromParameter(phoneCallList.get(CONSTANT_VALUE_ONE));
                        //Crete new call data list to avoid change in value CallData list in CallStateManager
                        newCallList.add(callDataOne);
                        newCallList.add(callDataTwo);
                        //Notify multi call list - More than one call on same phone
                        notifyMultiCallList(newCallList);
                    }
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.IPSM_NOTIFY_IPC_CALL_STATUS_NOT_PHONE_REPETITION);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "No phone repetition or call list empty");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_SERVICE_INTERFACE_IS_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mIpcPhoneServiceManagerEventHandler is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check phone support in cluster
     * @return isPhoneSupport : Return whether support or not support
     */
    private boolean isPhoneSupportForCluster() {
        TraceLog.entryLog();
        boolean isPhoneSupport;
        if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)) {
            //Check whether the proxy value "Show Phone Information in Cluster Enabled" set for HDCC/DS21
            //Check whether the proxy value "Phone Information in Cluster Enabled" set for DT/RU21
            int proxyValue = mIIpcPhoneServiceNotifications.getProxyPhoneInformationOnCluster();
            isPhoneSupport = proxyValue == PhoneServiceConstants.PHONE_INFORMATION_PROXY_SET;
        } else {
            //Check whether the proxy value "Phone Repetition" set for car models other than HDCC/DT/DS21/RU21
            isPhoneSupport = isPhoneRepetition();
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_IS_PHONE_SUPPORT_IN_CLUSTER, isPhoneSupport);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isPhoneSupportForCluster " + isPhoneSupport);
        TraceLog.exitLog();
        return isPhoneSupport;
    }

    /**
     * @brief Method to create new instance of CallData from present instance
     * @param callData : CallData object input
     * @return CallData : Newly created instance of CallData
     */
    private CallData getNewCallDataFromParameter(CallData callData) {
        TraceLog.entryLog();
        CallData secondIncomingCallData = new CallData();
        if (callData != null) {
            secondIncomingCallData.setDeviceId(callData.getDeviceId());
            secondIncomingCallData.setCallNumber(callData.getCallNumber());
            secondIncomingCallData.setCallName(callData.getCallName());
            secondIncomingCallData.setCallDuration(callData.getCallDuration(),
                    callData.getCallStatus());
            secondIncomingCallData.setCallId(callData.getCallId());
            secondIncomingCallData.setCallStatus(callData.getCallStatus());
            secondIncomingCallData.setCanConference(callData.getCanConference());
            secondIncomingCallData.setCarPlayStatus(callData.getIsCarPlayCall());
            secondIncomingCallData.setHasChildren(callData.getHasChildren());
            secondIncomingCallData.setHasParent(callData.getHasParent());
            secondIncomingCallData.setIsConference(callData.getIsConference());
            secondIncomingCallData.setTelecomCallId(callData.getTelecomCallId());
        }
        TraceLog.exitLog();
        return secondIncomingCallData;
    }

    /**
     * @brief Method to add CallData list to pending list without affecting the actual list
     * @param parameterList : List of CallData parameter list
     */
    private void addCallDataListToPendingPhoneInformation(List<CallData> parameterList) {
        TraceLog.entryLog();
        if (mIpcPendingPhoneInformation == null) {
            mIpcPendingPhoneInformation = new ArrayList<>();
        } else {
            mIpcPendingPhoneInformation.clear();
        }
        for (CallData callData : parameterList) {
            mIpcPendingPhoneInformation.add(getNewCallDataFromParameter(callData));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get caller details for multi call
     * @param callDataList : CallData list input
     * @return String : Contact name or phone number to display
     */
    private String getCallDetailsForMultiCall(List<CallData> callDataList) {
        TraceLog.entryLog();
        String firstCaller = getDeviceName(callDataList.get(CONSTANT_VALUE_ZERO));
        String secondCaller = getDeviceName(callDataList.get(CONSTANT_VALUE_ONE));
        String callDetails = DEFAULT_EMPTY_STRING;
        if (firstCaller != null && !firstCaller.isEmpty() && secondCaller != null && !secondCaller.isEmpty()) {
            callDetails = firstCaller + MULTICALL_SEPARATOR + secondCaller;
        } else if (firstCaller != null && !firstCaller.isEmpty()) {
            callDetails = firstCaller;
        } else if (secondCaller != null && !secondCaller.isEmpty()) {
            callDetails = secondCaller;
        } else {
            //Do nothing
        }
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_IPC_PSM_MULTICALL_CALL_DETAILS,
                callDetails, Log.INFO);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Multicall call details " + callDetails);
        TraceLog.exitLog();
        return callDetails;
    }


    /**
     * @brief Method to sort call list by device id.
     * @param phoneCallList : unsorted list.
     * @return HashMap&lt;String,List&lt;CallData&gt;&gt;: sorted call list by device id.
     */
    private ConcurrentHashMap<String, List<CallData>> sortByDeviceId(List<CallData> phoneCallList) {
        ConcurrentHashMap<String, List<CallData>> hashMap = new ConcurrentHashMap<>();
        if (phoneCallList != null) {
            for (CallData callData : phoneCallList) {
                String deviceId = callData.getDeviceId();
                if (deviceId != null) {
                    if (hashMap.containsKey(deviceId)) {
                        hashMap.get(deviceId).add(callData);
                    } else {
                        List<CallData> callDataList = new ArrayList<>();
                        callDataList.add(callData);
                        hashMap.put(deviceId, callDataList);
                    }
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.IPSM_SBDI_DEVICE_ID_NULL);
                }
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_SBDI_PHONE_CALL_LIST_NULL);
        }
        return hashMap;
    }

    /**
     * @brief This interface received value when device details change.
     * @param deviceId : device id
     */
    public synchronized void notifyIpcDeviceDetailsStatusChange(String deviceId) {
        TraceLog.entryLog();
        int infoCode = PhoneServiceConstants.INVALID_VALUE;
        // CACDF-163598 : Notify phone status information (infoCode = 20) only if
        // phone connected (PHONE_READY = 1) status is already notified to IPC
        if (mIpcNotifiedDevicesMap != null
                && mIpcNotifiedDevicesMap.containsKey(deviceId)) {
            infoCode = mIpcNotifiedDevicesMap.get(deviceId);
            sLogerInstance.info(PhoneServiceLogIds.IPC_PSM_DEVICES_MAP_INFO_CODE, infoCode);
        } else {
            sLogerInstance.info(PhoneServiceLogIds.IPC_PSM_DEVICES_MAP_NULL);
        }
        if ((mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA)
                && infoCode == IpcManagerConstants.PhoneInfoCode.PHONE_READY)
                || (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA_TIPO)
                && mIIpcPhoneServiceNotifications.getActivePhoneId() != null
                && mIIpcPhoneServiceNotifications.getActivePhoneId().equals(deviceId)
                && mIpcLastPhoneDeviceId != null
                && mIpcLastPhoneDeviceId.equalsIgnoreCase(deviceId))) {
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_NOTIFY_DEVICE_DETAILS_CHANGE);
            //Need to send device details if vehicle model is 500BEV/DUCATO/TIPO
            // If the vehicle model is TIPO send device details only if the device is currently active in IPC.
            ConcurrentHashMap<String, String> hashMapDeviceId = new ConcurrentHashMap<>();
            hashMapDeviceId.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                    .IPC_PHONE_STATUS_OR_CONNECTION_STATUS_CHANGE, deviceId);
            mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                    .obtainMessage(PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_ON_DEVICE_DETAILS_CHANGED, hashMapDeviceId));
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PHONE_STATUS_VEHICLE_MODEL_ERROR_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get sorted call List
     * @param phoneCallList : unsorted list.
     * @return List&lt;CallData&gt;: sorted call list.
     */
    private List<CallData> getSortedCallList(List<CallData> phoneCallList) {
        TraceLog.entryLog();
        List<CallData> callDataList = new ArrayList<>();
        CallData activeCallData = null;
        CallData holdCallData = null;
        CallData dialingCallData = null;
        CallData incomingCallData = null;
        CallData terminatedCallData = null;
        CallData conferenceCallData = null;
        if (!phoneCallList.isEmpty()) {
            for (CallData callData : phoneCallList) {
                if (callData != null) {
                    if (callData.getIsConference()) {
                        conferenceCallData = callData;
                    } else {
                        switch (callData.getCallStatus()) {
                            case CallData.CALL_STATE_DIALING:
                                dialingCallData = callData;
                                break;
                            case CallData.CALL_STATE_ACTIVE:
                                activeCallData = callData;
                                break;
                            case CallData.CALL_STATE_HOLD:
                                holdCallData = callData;
                                break;
                            case CallData.CALL_STATE_INCOMING:
                                incomingCallData = callData;
                                break;
                            case CallData.CALL_STATE_TERMINATED:
                                terminatedCallData = callData;
                                break;
                            default:
                                sLogerInstance.info(PhoneServiceLogIds
                                        .PHONE_SERVICE_IPC_MANAGER_SORTED_DEFAULT_CALL_TYPE);
                                break;
                        }
                    }
                }
            }
            if (phoneCallList != null) {
                if (phoneCallList.size() == PhoneServiceConstants.CALL_LIST_COUNT_ONE) {
                    if (conferenceCallData != null) {
                        callDataList.add(conferenceCallData);
                    }
                    if (dialingCallData != null) {
                        callDataList.add(dialingCallData);
                    }
                    if (activeCallData != null) {
                        callDataList.add(activeCallData);
                    }
                    if (holdCallData != null) {
                        callDataList.add(holdCallData);
                    }
                    if (incomingCallData != null) {
                        callDataList.add(incomingCallData);
                    }
                    if (terminatedCallData != null) {
                        callDataList.add(terminatedCallData);
                    }
                } else {
                    if (conferenceCallData != null) {
                        callDataList.add(conferenceCallData);
                    }
                    if (activeCallData != null) {
                        callDataList.add(activeCallData);
                    }
                    if (incomingCallData != null) {
                        callDataList.add(incomingCallData);
                    }
                    if (dialingCallData != null) {
                        callDataList.add(dialingCallData);
                    }
                    if (holdCallData != null) {
                        callDataList.add(holdCallData);
                    }
                    if (terminatedCallData != null) {
                        callDataList.add(terminatedCallData);
                    }
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.IPSM_GSCL_PHONE_CALL_LIST_NULL);
            }
        }
        if (callDataList != null && callDataList.size() > CONSTANT_VALUE_ZERO) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_SORTED_LIST_SIZE,
                    callDataList.size());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "getSortedCallList callDataList.size() : " + callDataList.size());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "getSortedCallList callStatus : " + callDataList.get(CONSTANT_VALUE_ZERO).getCallStatus());
        }
        TraceLog.exitLog();
        return callDataList;
    }


    /**
     * @brief This interface received value from call status changed.
     * @param status : bluetooth connection status
     * @param deviceId : device id of conected / disconected device
     */
    public synchronized void notifyIpcPhoneConnectionStatus(int status, String deviceId) {
        TraceLog.entryLog();
        if (mIpcPhoneServiceManagerEventHandler != null) {
            // removed isPhoneBrowsingEnabled() check since it is not necessary as in CACDF-21665
            if (isPhoneSupportForCluster()) {
                ConcurrentHashMap<String, String> hashMapDeviceId = new ConcurrentHashMap<>();
                hashMapDeviceId.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                                .IPC_PHONE_STATUS_OR_CONNECTION_STATUS_CHANGE, deviceId);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PHONE_CONNECTION_STATUS, status,
                        "Phone Connection status: " + status);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Phone Connection status: " + status);
                if (status == BluetoothProfile.STATE_CONNECTED) {
                    mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                            .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_PHONE_CONNECTED,
                                    hashMapDeviceId));
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFICATION_FOR_PHONE_CONNECTED,
                            "Notification for PHONE_CONNECTED");
                } else if (status == BluetoothProfile.STATE_DISCONNECTED) {
                    mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                            .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                                    .IPC_ON_PHONE_DISCONNECTED, hashMapDeviceId));
                    clearLastNotifiedCallStatus();
                    if (mIIpcPhoneServiceNotifications != null) {
                        if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                                PhoneServiceConstants.IpcDataType.BROWSING_LIST)) {
                            //Check for browsing supported vehicle
                            notifyPhoneBrowsingStatus(PhoneServiceConstants.PhoneBrowsingInfoCode.CLEAR_BROWSING,
                                    null, mDeviceId);
                        } else {
                            //Do nothing
                        }
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds.PS_IPCMS_IIPC_PHONE_SERVICE_NOTIFICATION_IS_NULL,
                                "mIIpcPhoneServiceNotifications null");
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mIIpcPhoneServiceNotifications null");
                    }
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFICATION_FOR_PHONE_DISCONNECTED,
                            "Notification for PHONE_DISCONNECTED");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for PHONE_DISCONNECTED");
                } else {
                    sLogerInstance.info(PhoneServiceLogIds
                                    .PHONE_SERVICE_NOTIFICATION_FOR_PHONE_CONNCETION_INVALID_STATUS,
                            "Invalid status", "Invalid connection status");
                }
            } else {
                mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                        .obtainMessage(PhoneServiceConstants
                                .IpcManagerHandlerCallback.IPC_ON_CONN_STS_CLEAR_NOTIFICATION));
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "notifyIpcPhoneConnectionStatus notifyPhoneStatusInformation mIpcManager. "
                                + INFO_CODE + IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE);
                mIpcManager.notifyPhoneStatusInformation(null, IpcManagerConstants
                        .PhoneInfoCode.CLEAR_PHONE, DEFAULT_EMPTY_STRING);
                sLogerInstance.info(PhoneServiceLogIds.PS_IPC_NOTIFY_PHONE_CONNECTION_STATUS_FOR_CLEAR_PHONE,
                        "Notification for PS_IPC_NOTIFY_PHONE_CONNECTION_STATUS_FOR_CLEAR_PHONE");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for CLEAR_PHONE");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds
                            .PS_IPC_MANAGER_SERVICE_IPCPHONE_CONNECTION_STATUS_INTERFACE_IS_NULL,
                    "mIpcPhoneServiceManagerEventHandler is null");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "IpcManagerServiceInterface is null");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief To clear mLastNotifiedCallStatus
     */
    private void clearLastNotifiedCallStatus() {
        TraceLog.entryLog();
        if (mLastNotifiedCallStatus == null) {
            mLastNotifiedCallStatus = new HashMap<>();
        } else {
            mLastNotifiedCallStatus.clear();
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_CLEAR_CALL_STATUS_MAP);
        TraceLog.exitLog();
    }

    /**
     * @brief Notify information not available infocode to IPCMS
     * @param deviceId : Device id
     */
    public void notifyInformationNotAvailable(String deviceId) {
        TraceLog.entryLog();
        //Need to satisfy PhoneRepetition,PhoneBrowsing and system state
        if (mIpcPhoneServiceManagerEventHandler != null
                && isPhoneSupportForCluster() && isPhoneBrowsingEnabled() && isPhoneRepetitionEnabled()
                && (mSystemState == ESystemState.FULL || mSystemState == ESystemState.TIMED)) {
            ConcurrentHashMap<String, String> hashMapDeviceId = new ConcurrentHashMap<>();
            hashMapDeviceId.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                    .IPC_BROWSING_INFORMATION_NOT_AVAILABLE, deviceId);
            mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                    .obtainMessage(PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_BROWSING_INFORMATION_NOT_AVAILABLE, hashMapDeviceId));
            sLogerInstance.info(PhoneServiceLogIds.PS_NOTIFICATION_FOR_INFORMATION_NOT_AVAILABLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify the phone popup display in cluster status.
     * @param status : represents the status of phone popup display in cluster
     */
    public void notifyPhonePopupDisplayInCluster(boolean status) {
        TraceLog.entryLog();
        if (mIpcPhoneServiceManagerEventHandler != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_PHONE_POPUP_DISPLAY_IN_CLUSTER, status);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyPhonePopupDisplayInCluster : " + status);
            ConcurrentHashMap<String, Boolean> hashMapStatus = new ConcurrentHashMap<>();
            hashMapStatus.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                    .IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER, status);
            mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                    .obtainMessage(PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER, hashMapStatus));
        } else {
            //Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface received value from single call status changed.
     * @param phoneCallList : List of CallData instance
     */
    private void notifySingleCallList(List<CallData> phoneCallList) {
        TraceLog.entryLog();
        if (phoneCallList != null && phoneCallList.size() > PhoneServiceConstants.COUNT_ZERO) {
            int callStatus = phoneCallList.get(PhoneServiceConstants.CALL_LIST_INDEX_ZERO).getCallStatus();
            mCallNotifiedDeviceId = phoneCallList.get(CONSTANT_VALUE_ZERO).getDeviceId();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifySingleCallList callStatus " + callStatus);
            ConcurrentHashMap<String, List<CallData>> hashMap = new ConcurrentHashMap<>();
            hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.IPC_ACTIVE_CALL,
                    phoneCallList);
            int audioState = mIIpcPhoneServiceNotifications.getAudioStateOfPhone(
                    phoneCallList.get(CONSTANT_VALUE_ZERO).getDeviceId());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifySingleCallList audioState : "
                    + audioState + " previousAudioState : " + mAudioStateWhileSendingLastSignal
                    + " Call state : " + callStatus);
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_NOTIFY_SINGLE_CALL_LIST_CALL_STATUS,
                    "Call Status" + callStatus + " PS_IPC_PSM_NOTIFY_SINGLE_CALL_LIST_CALL_STATUS");
            checkActiveCallAndNotifyExitBrowsing(phoneCallList);
            switch (callStatus) {
                case CallData.CALL_STATE_INCOMING:
                case CallData.CALL_STATE_DIALING:
                    // Notify exit browsing if call state is incoming/dialing
                    notifyExitBrowsing();
                    mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                            .obtainMessage(getSingleCallStatusForIpcManagerHandlerCallBack(callStatus),
                                    hashMap));
                    break;
                case CallData.CALL_STATE_TERMINATED:
                    //The mAudioStateWhileSendingLastSignal state should be checked here before sending to IPC
                    //It can't be checked now as there is a Call active triggers right before call ended
                    //Seems like platform side issue
                    mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                            .obtainMessage(getSingleCallStatusForIpcManagerHandlerCallBack(callStatus),
                                    hashMap));
                    break;
                case CallData.CALL_STATE_ACTIVE:
                case CallData.CALL_STATE_HOLD:
                    //CACDF-70843 - Need to send call status even in private mode/audio disconnect state
                    mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                            .obtainMessage(getSingleCallStatusForIpcManagerHandlerCallBack(callStatus),
                                    hashMap));
                    break;

                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_SECOND_PHONE_INCOMING_CALL:
                    mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                            .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                                            .IPC_WL_OR_MX_SECOND_PHONE_INCOMING_CALL,
                                    hashMap));
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTIPHONE_IGNORE:
                    mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                            .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                                            .IPC_WL_OR_MX_MULTIPHONE_IGNORE,
                                    hashMap));
                    break;

                default:
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INVALID_CALL_STATUS,
                            LOG_IPC_PS_MANAGER + INVALID_CALL_STATUS + callStatus);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, INVALID_CALL_STATUS + callStatus);
                    break;
            }
            mAudioStateWhileSendingLastSignal = audioState;
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifySingleCallList phoneCallList : "
                    + LOG_NULL_OR_EMPTY);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_CALL_LIST_IS_NOT_VALID,
                    LOG_PHONE_CALL_LIST + LOG_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check active call is triggered without incoming/dialing state and notify
     *        exit browsing
     * @param phoneCallList : Phone call list
     */
    private void checkActiveCallAndNotifyExitBrowsing(List<CallData> phoneCallList) {
        TraceLog.entryLog();
        if (!phoneCallList.isEmpty()) {
            for (CallData callData : phoneCallList) {
                if (callData != null) {
                    int callStatus = callData.getCallStatus();
                    String telecomId = callData.getTelecomCallId();
                    if ((callStatus == CallData.CALL_STATE_DIALING
                            || callStatus == CallData.CALL_STATE_INCOMING)
                            && !sTelecomIdMap.containsKey(telecomId)) {
                        sTelecomIdMap.put(telecomId, callData.getDeviceId());
                        sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_ADDED_TO_TELCOM_MAP);
                    } else if ((callStatus == CallData.CALL_STATE_ACTIVE
                            || callStatus == CallData.CALL_STATE_HOLD)
                            && !sTelecomIdMap.containsKey(telecomId)) {
                        // Need to notify "Exit Browsing" even if it becomes "Active"
                        // directly without going through "Incoming" or "Dialing"
                        sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_NO_DATA_IN_MAP);
                        notifyExitBrowsing();
                    } else if (sTelecomIdMap.containsKey(telecomId)
                            && callStatus == CallData.CALL_STATE_TERMINATED) {
                        sTelecomIdMap.remove(telecomId);
                        sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_REMOVED_FROM_TELCOM_MAP);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "CallStatus -: " + callStatus);
                    }
                    sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATUS,
                            "callStatus -: " + callStatus);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_CALL_DATA_NULL);
                }
            }
        } else {
            sTelecomIdMap.clear();
            sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_CALL_LIST_EMPTY);
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_TELECOM_MAP_SIZE,
                "sTelecomIdMapSize -: " + sTelecomIdMap.size());
        TraceLog.exitLog();
    }

    /**
     * @brief Get call status for IpcManagerHandlerCallBack depending on vehicle model
     * @param callStatus : Present call status
     * @return callStatusForCallBack : Call status to be used based on vehicle model
     */
    private int getSingleCallStatusForIpcManagerHandlerCallBack(int callStatus) {
        TraceLog.entryLog();
        int callStatusForCallBack;
        sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_GET_SINGLE_CALL_STATUS_FOR_CAR_INPUT,
                CALL_STATUS + callStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                CALL_STATUS + callStatus);
        switch (callStatus) {
            case CallData.CALL_STATE_INCOMING:
                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                        PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX)) {
                    callStatusForCallBack = PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_WL_OR_MX_INCOMING_CALL;
                } else {
                    callStatusForCallBack
                            = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_INCOMING_CALL;
                }
                break;
            case CallData.CALL_STATE_DIALING:
                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                        PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX)) {
                    callStatusForCallBack = PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_OUTGOING;
                } else {
                    callStatusForCallBack
                            = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_OUTGOING_CALL;
                }
                break;
            case CallData.CALL_STATE_ACTIVE:
                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                        PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX)) {
                    callStatusForCallBack = PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_ACTIVE;
                } else {
                    callStatusForCallBack
                            = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_ACTIVE_CALL;
                }
                break;
            case CallData.CALL_STATE_HOLD:
                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                        PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX)) {
                    callStatusForCallBack = PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_ACTIVE;
                } else {
                    callStatusForCallBack
                            = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_HOLD_CALL;
                }
                break;
            case CallData.CALL_STATE_TERMINATED:
                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                        PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX)) {
                    callStatusForCallBack
                            = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_NO_TEXT;
                } else {
                    callStatusForCallBack = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_END_CALL;
                }

                break;
            default:
                callStatusForCallBack = callStatus;
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INVALID_CALL_STATUS,
                        LOG_IPC_PS_MANAGER + INVALID_CALL_STATUS + callStatus);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        INVALID_CALL_STATUS + callStatus);
                break;
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_GET_SINGLE_CALL_STATUS_FOR_CAR_RESULT,
                CALL_STATUS_FOR_CALL_BACK + callStatusForCallBack);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                CALL_STATUS_FOR_CALL_BACK + callStatusForCallBack);
        TraceLog.exitLog();
        return callStatusForCallBack;
    }

    /**
     * @brief Notifies clear phone status to IPC.
     */
    public void notifyClearPhone() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_IPCPSM_NOTIFY_IPC_CLEAR_PHONE_STATUS,
                "Clear Phone " + PhoneServiceConstants.PhoneServiceHandlerKeyData.IPC_CLEAR_PHONE);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "notifyClearPhone " + PhoneServiceConstants.PhoneServiceHandlerKeyData.IPC_CLEAR_PHONE);
        ConcurrentHashMap<String, List<CallData>> clearPhoneHashMap = new ConcurrentHashMap<>();
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callDataList.add(callData);
        clearPhoneHashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.IPC_CLEAR_PHONE, callDataList);
        mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_CLEAR_PHONE,
                        clearPhoneHashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Notifies exit phone status to IPC.
     */
    public void notifyExitBrowsing() {
        TraceLog.entryLog();
        if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_EXIT_BROWSING)
                && isPhoneSupportForCluster() && isPhoneBrowsingEnabled() && isPhoneRepetitionEnabled()
                && (mSystemState == ESystemState.FULL || mSystemState == ESystemState.TIMED)) {
            sLogerInstance.info(PhoneServiceLogIds.PS_EXIT_BROWSING);
            mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                    .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                            .IPC_EXIT_BROWSING));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface received value from multi call status changed.
     * @param phoneCallList : List of CallData instance
     */
    private void notifyMultiCallList(List<CallData> phoneCallList) {
        TraceLog.entryLog();
        if (phoneCallList != null && phoneCallList.size() > PhoneServiceConstants.COUNT_ZERO) {
            int firstCallStatus = phoneCallList.get(PhoneServiceConstants.CALL_LIST_INDEX_ZERO).getCallStatus();
            int secondCallStatus = phoneCallList.get(PhoneServiceConstants.CALL_LIST_INDEX_ONE).getCallStatus();
            mCallNotifiedDeviceId = phoneCallList.get(PhoneServiceConstants.CALL_LIST_INDEX_ZERO).getDeviceId();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyMultiCallList firstCallStatus " + firstCallStatus
                            + "secondCallStatus" + secondCallStatus);
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_NOTIFY_MULTI_CALL_LIST_CALL_STATUS,
                    new Integer[]{firstCallStatus, secondCallStatus});
            ConcurrentHashMap<String, List<CallData>> hashMap = new ConcurrentHashMap<>();
            hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.IPC_ACTIVE_CALL,
                    phoneCallList);
            //Need to notify exit browsing to ipc
            //If firstCall or secondCall state is incoming/dialing
            if (firstCallStatus == CallData.CALL_STATE_DIALING
                    || firstCallStatus == CallData.CALL_STATE_INCOMING
                    || secondCallStatus == CallData.CALL_STATE_DIALING
                    || secondCallStatus == CallData.CALL_STATE_INCOMING) {
                notifyExitBrowsing();
            }
            checkActiveCallAndNotifyExitBrowsing(phoneCallList);
            switch (firstCallStatus) {
                case CallData.CALL_STATE_INCOMING:
                    if (secondCallStatus == CallData.CALL_STATE_HOLD) {
                        mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                .obtainMessage(
                                        getMultiCallStatusForIpcManagerHandlerCallBack(CallData.CALL_STATE_HOLD),
                                        hashMap));
                    } else if (secondCallStatus == CallData.CALL_STATE_DIALING) {
                        mIpcPhoneServiceManagerEventHandler.sendMessage(
                                mIpcPhoneServiceManagerEventHandler.obtainMessage(
                                        PhoneServiceConstants.IpcManagerHandlerCallback
                                                .IPC_FIRST_INCOMING_SECOND_OUTGOING_CALL, hashMap));
                    } else {
                        //Do nothing.
                    }
                    break;
                case CallData.CALL_STATE_DIALING:
                    if (secondCallStatus == CallData.CALL_STATE_HOLD) {
                        mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                .obtainMessage(getMultiCallStatusForIpcManagerHandlerCallBack(
                                        PhoneServiceConstants.IpcManagerHandlerCallback
                                        .IPC_FIRST_OUTGOING_SECOND_HELD_CALL), hashMap));
                    }
                    break;
                case CallData.CALL_STATE_ACTIVE:
                    if (secondCallStatus == CallData.CALL_STATE_INCOMING) {
                        mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                .obtainMessage(getMultiCallStatusForIpcManagerHandlerCallBack(
                                        CallData.CALL_STATE_ACTIVE),
                                        hashMap));
                    } else if (secondCallStatus == CallData.CALL_STATE_HOLD) {
                        mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                .obtainMessage(getMultiCallStatusForIpcManagerHandlerCallBack(
                                        PhoneServiceConstants.IpcManagerHandlerCallback
                                                .IPC_FIRST_ACTIVE_SECOND_HELD_CALL), hashMap));
                    } else if (secondCallStatus == CallData.CALL_STATE_TERMINATED) {
                        mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                .obtainMessage(getMultiCallStatusForIpcManagerHandlerCallBack(
                                        PhoneServiceConstants.IpcManagerHandlerCallback
                                                .IPC_FIRST_ACTIVE_SECOND_ENDED_CALL), hashMap));
                    } else {
                        //Do nothing.
                    }

                    break;
                default:
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INVALID_CALL_STATUS,
                            LOG_IPC_PS_MANAGER + INVALID_CALL_STATUS);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, INVALID_CALL_STATUS);
                    break;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyMultiCallList phoneCallList : "
                    + LOG_NULL_OR_EMPTY);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_MULTI_CALL_LIST_IS_NOT_VALID,
                    LOG_PHONE_CALL_LIST + LOG_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get call status for IpcManagerHandlerCallBack depending on vehicle model
     * @param callStatus : Present call status
     * @return callStatusForCallBack : Call status to be used based on vehicle model
     */
    private int getMultiCallStatusForIpcManagerHandlerCallBack(int callStatus) {
        TraceLog.entryLog();
        int callStatusForCallBack;
        sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_GET_SINGLE_CALL_STATUS_FOR_CAR_RESULT,
                CALL_STATUS_FOR_CALL_BACK + callStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                CALL_STATUS_FOR_CALL_BACK + callStatus);
        switch (callStatus) {
            case CallData.CALL_STATE_ACTIVE:
                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                        PhoneServiceConstants.IpcDataType.DOUBLE_CALL_WL_OR_MX)) {
                    callStatusForCallBack = PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_WL_OR_MX_INCOMING_CALL;
                } else {
                    callStatusForCallBack = PhoneServiceConstants.IpcManagerHandlerCallback
                            .IPC_FIRST_ACTIVE_SECOND_INCOMING_CALL;
                }
                break;
            case CallData.CALL_STATE_HOLD:
                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                        PhoneServiceConstants.IpcDataType.DOUBLE_CALL_WL_OR_MX)) {
                    callStatusForCallBack = PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_WL_OR_MX_INCOMING_CALL;
                } else {
                    callStatusForCallBack = PhoneServiceConstants.IpcManagerHandlerCallback
                            .IPC_FIRST_INCOMING_SECOND_HELD_CALL;
                }
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_ACTIVE_SECOND_HELD_CALL:
                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                        PhoneServiceConstants.IpcDataType.DOUBLE_CALL_WL_OR_MX)) {
                    callStatusForCallBack = PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_ACTIVE;
                } else {
                    callStatusForCallBack = callStatus;
                }
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_ACTIVE_SECOND_ENDED_CALL:
                //CACDF-71606- First active second ended call logic for MX and WL model
                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                        PhoneServiceConstants.IpcDataType.DOUBLE_CALL_WL_OR_MX)) {
                    callStatusForCallBack = PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_IGNORE;
                } else {
                    callStatusForCallBack = callStatus;
                }
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_OUTGOING_SECOND_HELD_CALL:
                //CACDF-70863 Separate case for multicall outgoing
                if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                        PhoneServiceConstants.IpcDataType.DOUBLE_CALL_WL_OR_MX)) {
                    callStatusForCallBack = PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_OUTGOING;
                } else {
                    callStatusForCallBack = callStatus;
                }
                break;
            default:
                callStatusForCallBack = callStatus;
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INVALID_CALL_STATUS,
                        LOG_IPC_PS_MANAGER + INVALID_CALL_STATUS + callStatus);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, INVALID_CALL_STATUS + callStatus);
                break;
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_GET_MULTI_CALL_STATUS_FOR_CAR_RESULT,
                CALL_STATUS_FOR_CALL_BACK + callStatusForCallBack);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                CALL_STATUS_FOR_CALL_BACK + callStatusForCallBack);
        TraceLog.exitLog();
        return callStatusForCallBack;
    }

    /**
     * @brief Method to notify the phone browsing list status.
     * @param type : represents the  type of Browsing status.
     * @param paramList : represents the List of CallListItem.
     */
    public void notifyPhoneBrowsingStatus(int type, List<CallListItem> paramList, String deviceId) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPCMS_PHONE_CALL_LIST,
                "method to notify phone browsing list status");
        if (mIpcPhoneServiceManagerEventHandler != null) {
            mDeviceId = deviceId;
            ArrayList<CallListItem> phoneCallList = getNewPhoneCallListFromParam(paramList);
            sLogerInstance.info(PhoneServiceLogIds
                    .PHONE_SERVICE_IPC_MANAGER_SERVICE_BROWSING_TYPE, type);
            ConcurrentHashMap<String, List<CallListItem>> callListHashMap = new ConcurrentHashMap<>();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyPhoneBrowsingStatus type = "
                    + type + " deviceId " + deviceId + " mPendingRequestQueue " + mPendingRequestQueue
                    + " phoneCallList " + phoneCallList);
            if (isPhoneSupportForCluster() && isPhoneBrowsingEnabled() && isPhoneRepetitionEnabled()
                    && (mSystemState == ESystemState.FULL || mSystemState == ESystemState.TIMED)) {
                mIpcPendingBrowsingList = phoneCallList;
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPCMS_PHONE_CALL_LIST_DATA,
                        " phoneCallList " + phoneCallList.toString());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PHONE_SERVICE_IPCMS_PHONE_CALL_LIST_DATA_SIZE,
                        String.valueOf(phoneCallList.size()), Log.INFO);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPCMS_PENDING_LIST,
                        " mPendingRequestQueue " + mPendingRequestQueue);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPCMS_DEVICE_ID, deviceId);
                switch (type) {
                    case PhoneServiceConstants.PhoneBrowsingInfoCode.EMPTY_CALL_LIST:
                        mBrowsingListType = PhoneServiceConstants.PhoneBrowsingInfoCode.EMPTY_CALL_LIST;
                        mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                                        .IPC_BROWSING_EMPTY_CALL_LIST));
                        break;

                    case PhoneServiceConstants.PhoneBrowsingInfoCode.UPDATE_ROW_LAST_CALL:
                        if (!phoneCallList.isEmpty()) {
                            mBrowsingListType = PhoneServiceConstants.PhoneBrowsingInfoCode.UPDATE_ROW_LAST_CALL;
                            callListHashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                                    .IPC_BROWSING_UPDATE_ROW_LAST_CALL, phoneCallList);
                            mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                    .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                                            .IPC_BROWSING_UPDATE_ROW_LAST_CALL, callListHashMap));
                        } else {
                            sLogerInstance.info(
                                    PhoneServiceLogIds.PS_IPC_MANAGER_UPDATE_ROW_LAST_CALL_NULL_OR_EMPTY,
                                    PHONECALLLIST_NULL_EMPTY,
                                    PHONECALLLIST_NULL_EMPTY);
                        }
                        break;

                    case PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL:
                        if (!phoneCallList.isEmpty()) {
                            if (!isPresentInPendingQueue(deviceId, type)
                                    && mPendingRequestQueue.size() > CONSTANT_VALUE_ZERO) {
                                addToPendingQueueIfNew(deviceId, type, phoneCallList);
                            } else {
                                addToPendingQueueIfNew(deviceId, type, phoneCallList);
                                if (mRemainingCallList != null) {
                                    mRemainingCallList.clear();
                                } else {
                                    mRemainingCallList = new ArrayList<>();
                                    sLogerInstance.info(
                                            PhoneServiceLogIds.PS_IPC_MANAGER_REMAINING_CALL_LIST_NULL,
                                            CALL_LIST_NULL,
                                            CALL_LIST_NULL);
                                }
                                String typeOfMapKey;
                                if (phoneCallList.size() > MAX_FRAME_SIZE) {
                                    mRemainingCallList.addAll(phoneCallList.subList(MAX_FRAME_SIZE,
                                            phoneCallList.size()));
                                    typeOfMapKey = PhoneServiceConstants.PhoneServiceHandlerKeyData
                                            .IPC_BROWSING_FULL_LIST_LAST_CALL;
                                } else {
                                    typeOfMapKey = PhoneServiceConstants.PhoneServiceHandlerKeyData
                                            .IPC_BROWSING_LAST_MULTIFRAME_CALL;
                                }
                                mBrowsingListType = PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL;
                                callListHashMap.put(typeOfMapKey,
                                        phoneCallList.size() > MAX_FRAME_SIZE
                                                ? phoneCallList.subList(CONSTANT_VALUE_ZERO, MAX_FRAME_SIZE)
                                                : phoneCallList);
                                mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                        .obtainMessage(phoneCallList.size() > MAX_FRAME_SIZE
                                                ? PhoneServiceConstants.IpcManagerHandlerCallback
                                                .IPC_BROWSING_FULL_LIST_LAST_CALL
                                                : PhoneServiceConstants.IpcManagerHandlerCallback
                                                .IPC_BROWSING_LAST_MULTIFRAME_CALL, callListHashMap));
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "notifyPhoneBrowsingStatus type = "
                                        + type + " deviceId " + deviceId + " Sent last call to Handler "
                                        + " callListHashMap " + callListHashMap);
                            }
                        } else {
                            sLogerInstance.info(
                                    PhoneServiceLogIds.PS_IPC_MANAGER_PHONE_CALL_LIST_NULL_OR_EMPTY);
                        }
                        break;

                    case PhoneServiceConstants.PhoneBrowsingInfoCode.SHOW_BROWSING:
                        mBrowsingListType = PhoneServiceConstants.PhoneBrowsingInfoCode.SHOW_BROWSING;
                        mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                                        .IPC_SHOW_BROWSING));
                        break;

                    case PhoneServiceConstants.PhoneBrowsingInfoCode.LAST_MULTI_FRAME_LAST_CALL:
                        if (!phoneCallList.isEmpty()) {
                            if (mRemainingCallList != null) {
                                mRemainingCallList.clear();
                            }
                            callListHashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                                    .IPC_BROWSING_LAST_MULTIFRAME_CALL, phoneCallList);
                            mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                    .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                                            .IPC_BROWSING_LAST_MULTIFRAME_CALL, callListHashMap));
                        } else {
                            sLogerInstance.info(PhoneServiceLogIds
                                            .PS_IPC_MANAGER_LAST_MULTIFRAME_CALL_LIST_NULL_OR_EMPTY,
                                    PHONECALLLIST_NULL_EMPTY,
                                    PHONECALLLIST_NULL_EMPTY);
                        }
                        break;

                    case PhoneServiceConstants.PhoneBrowsingInfoCode.CLEAR_BROWSING:
                        if (mIIpcPhoneServiceNotifications != null) {
                            boolean carPlayConnectingOrConnected = mIIpcPhoneServiceNotifications
                                    .checkAnyProjectionActiveOrConnectingStatus();
                            if (!carPlayConnectingOrConnected && mIIpcPhoneServiceNotifications
                                    .connectedDeviceListSize() == CONSTANT_VALUE_ZERO) {
                                //Send CLEAR_BROWSING notification if CarPlay is not in CONNECTING state
                                //This is because HFP disconnection happens prior to activation of CarPlay
                                //Clear browsing should be sent only if there are no connected phones
                                mBrowsingListType = PhoneServiceConstants.PhoneBrowsingInfoCode.CLEAR_BROWSING;
                                mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                        .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                                                .IPC_CLEAR_BROWSING));
                            } else {
                                //Do nothing
                            }
                        } else {
                            sLogerInstance.warn(PhoneServiceLogIds.PS_IPCMS_IIPC_PHONE_SERVICE_NOTIFICATION_IS_NULL,
                                    "mIIpcPhoneServiceNotifications null");
                            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mIIpcPhoneServiceNotifications null");
                        }
                        break;

                    case PhoneServiceConstants.FavoriteContactsInfoCode.UPDATED_FAVORITE_LIST:
                        if (!phoneCallList.isEmpty()) {
                            mBrowsingListType = PhoneServiceConstants.FavoriteContactsInfoCode.UPDATED_FAVORITE_LIST;
                            callListHashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                                    .IPC_BROWSING_UPDATE_ROW_FAVORITE, phoneCallList);
                            mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                    .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                                            .IPC_BROWSING_UPDATE_ROW_FAVORITE, callListHashMap));
                        } else {
                            sLogerInstance.info(PhoneServiceLogIds
                                            .PS_IPC_MANAGER_UPDATED_FAVORITE_LIST_NULL_OR_EMPTY,
                                    PHONECALLLIST_NULL_EMPTY,
                                    PHONECALLLIST_NULL_EMPTY);
                        }
                        break;

                    case PhoneServiceConstants.FavoriteContactsInfoCode.FULL_FAVORITE_LIST:
                        if (!phoneCallList.isEmpty()) {
                            if (!isPresentInPendingQueue(deviceId, type)
                                    && mPendingRequestQueue.size() > CONSTANT_VALUE_ZERO) {
                                addToPendingQueueIfNew(deviceId, type, phoneCallList);
                            } else {
                                addToPendingQueueIfNew(deviceId, type, phoneCallList);
                                if (mRemainingCallList != null) {
                                    mRemainingCallList.clear();
                                } else {
                                    mRemainingCallList = new ArrayList<>();
                                    sLogerInstance.info(PhoneServiceLogIds
                                                    .PS_IPC_MANAGER_FULL_FAVORITE_LIST_REMAINING_LIST_NULL,
                                            CALL_LIST_NULL,
                                            CALL_LIST_NULL);
                                }
                                String typeOfMapKey;
                                if (phoneCallList.size() > MAX_FRAME_SIZE) {
                                    mRemainingCallList.addAll(phoneCallList.subList(MAX_FRAME_SIZE,
                                            phoneCallList.size()));
                                    typeOfMapKey = PhoneServiceConstants.PhoneServiceHandlerKeyData
                                            .IPC_BROWSING_FULL_LIST_FAVORITE;
                                } else {
                                    typeOfMapKey = PhoneServiceConstants.PhoneServiceHandlerKeyData
                                            .IPC_BROWSING_LAST_MULTIFRAME_FAVORITE;
                                }
                                mBrowsingListType = PhoneServiceConstants.FavoriteContactsInfoCode.FULL_FAVORITE_LIST;
                                callListHashMap.put(typeOfMapKey,
                                        phoneCallList.size() > MAX_FRAME_SIZE
                                                ? phoneCallList.subList(CONSTANT_VALUE_ZERO, MAX_FRAME_SIZE)
                                                : phoneCallList);
                                mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                        .obtainMessage(phoneCallList.size() > MAX_FRAME_SIZE
                                                        ? PhoneServiceConstants.IpcManagerHandlerCallback
                                                        .IPC_BROWSING_FULL_LIST_FAVORITE
                                                        : PhoneServiceConstants.IpcManagerHandlerCallback
                                                        .IPC_BROWSING_LAST_MULTIFRAME_FAVORITE,
                                                callListHashMap));
                            }
                        } else {
                            sLogerInstance.info(
                                    PhoneServiceLogIds.PS_IPC_MANAGER_FULL_FAVORITE_LIST_NULL_OR_EMPTY,
                                    PHONECALLLIST_NULL_EMPTY,
                                    PHONECALLLIST_NULL_EMPTY);
                        }
                        break;

                    case PhoneServiceConstants.FavoriteContactsInfoCode.LAST_MULTIFRAME_FAVORITE:
                        if (!phoneCallList.isEmpty()) {
                            if (mRemainingCallList != null) {
                                mRemainingCallList.clear();
                            }
                            callListHashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                                    .IPC_BROWSING_LAST_MULTIFRAME_FAVORITE, phoneCallList);
                            mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                    .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                                                    .IPC_BROWSING_LAST_MULTIFRAME_FAVORITE,
                                            callListHashMap));
                        } else {
                            sLogerInstance.info(PhoneServiceLogIds
                                            .PS_IPC_MANAGER_LAST_MULTIFRAME_FAVOURITE_NULL_OR_EMPTY,
                                    PHONECALLLIST_NULL_EMPTY,
                                    PHONECALLLIST_NULL_EMPTY);
                        }
                        break;

                    case PhoneServiceConstants.FavoriteContactsInfoCode.EMPTY_FAVORITE_LIST:
                        mBrowsingListType = PhoneServiceConstants.FavoriteContactsInfoCode.EMPTY_FAVORITE_LIST;
                        mIpcPhoneServiceManagerEventHandler.sendMessage(mIpcPhoneServiceManagerEventHandler
                                .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                                        .IPC_BROWSING_EMPTY_FAVORITE_LIST));
                        break;

                    default:
                        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PHONE_BROWSING_UNHANDLED_TYPE);
                        break;
                }
            } else {
                //Condition of notification failed
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPCMS_NOTIFY_CONDITION_FAIL);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds
                            .PS_IPC_MANAGER_SERVICE_IPCPHONE_CONNECTION_STATUS_INTERFACE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get new CallListItem list from parameter
     * @param phoneCallList : CallListItem list parameter
     * @return ArrayList of CallListItem Resultant list
     */
    private ArrayList<CallListItem> getNewPhoneCallListFromParam(List<CallListItem> phoneCallList) {
        ArrayList<CallListItem> resultantList = new ArrayList<>();
        if (phoneCallList != null) {
            resultantList.addAll(phoneCallList);
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MANAGER_GET_CALL_LIST_FROM_PARAM_SIZE, resultantList.size(),
                "resultantList Size");
        return resultantList;
    }

    /**
     * @brief Method to get the Phone Repetition status
     */
    public void getPhoneProxyRepetitionStatus() {
        TraceLog.entryLog();
        VCByte phoneRepetitionValue = new VCByte();
        int phoneRepetition;
        if (VehicleConfigManager.getInstance() != null) {
            int phoneRepetitionReadStatus = VehicleConfigManager.getInstance().getByte(
                    PhoneServiceConstants.PROXY_PHONE_REPETITION, phoneRepetitionValue);

            if (phoneRepetitionReadStatus != Error.ERR_SUCCESS) {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_FAILURE_OCCURED);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Failure occured");
            } else {
                phoneRepetition = (int) phoneRepetitionValue.value;
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PHONEREPETITION_VALUE, phoneRepetition,
                        "phoneRepetition value ;" + phoneRepetition);
                if (phoneRepetition == PhoneServiceConstants.PHONE_REPETITION_ABSENT) {
                    mIsPhoneRepetition = PhoneServiceConstants.PHONE_REPETITION_STATUS_FALSE;
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, PHONE_REPETITION + mIsPhoneRepetition);

                } else if (phoneRepetition == PhoneServiceConstants.PHONE_REPETITION_PRESENT) {
                    mIsPhoneRepetition = PhoneServiceConstants.PHONE_REPETITION_STATUS_TRUE;
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, PHONE_REPETITION + mIsPhoneRepetition);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DEFAULT_PHONE_REPETITION_VALUE);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, " default phoneRepetition Value");
                }
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MISPHONEREPETITION, mIsPhoneRepetition,
                        PHONE_REPETITION + mIsPhoneRepetition);
                TraceLog.exitLog();
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_GPPRS_VEHICLE_CONFIG_MANAGER_NULL);
        }
    }


    /**
     * @brief Method to get the Phone browsing enabled status
     */
    public void getPhoneBrowsingEnableStatus() {
        TraceLog.entryLog();
        VCByte phoneBrowsingValue = new VCByte();
        int phoneBrowsing;
        if (VehicleConfigManager.getInstance() != null) {
            int phoneBrowsingStatus = VehicleConfigManager.getInstance().getByte(
                    PhoneServiceConstants.PROXY_PHONE_BROWSING_ENABLE, phoneBrowsingValue);
            if (phoneBrowsingStatus != Error.ERR_SUCCESS) {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_FAILURE_OCCURED);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Failure occured");
                mIsPhoneBrowsingEnabled = PhoneServiceConstants.PHONE_BROWSING_STATUS_FALSE;
            } else {
                phoneBrowsing = (int) phoneBrowsingValue.value;
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PHONEREPETITION_VALUE, phoneBrowsing,
                        "phoneBrowsing value ;" + phoneBrowsing);
                if (phoneBrowsing == PhoneServiceConstants.PHONE_BROWSING_ABSENT) {
                    mIsPhoneBrowsingEnabled = PhoneServiceConstants.PHONE_BROWSING_STATUS_FALSE;

                } else if (phoneBrowsing == PhoneServiceConstants.PHONE_BROWSING_PRESENT) {
                    mIsPhoneBrowsingEnabled = PhoneServiceConstants.PHONE_BROWSING_STATUS_TRUE;

                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DEFAULT_PHONE_BROWSING_VALUE);

                }
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PHONE_BROWSING_ENABLED_STATUS,
                        mIsPhoneBrowsingEnabled, "mIsPhoneBrowsingEnabled ;" + mIsPhoneBrowsingEnabled);
                TraceLog.exitLog();
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_GPBES_VEHICLE_CONFIG_MANAGER_NULL);
        }
    }

    /**
     * @brief Method to check the Phone Repetition is absent or present
     * @return boolean PROXY_PHONE_REPETITION is true/ false
     */
    private boolean isPhoneRepetition() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isPhoneRepetition"
                + mIsPhoneRepetition);
        sLogerInstance.info(PhoneServiceLogIds
                .PS_IPC_PSM_PHONE_REPETITION_STATUS, mIsPhoneRepetition);
        TraceLog.exitLog();
        return mIsPhoneRepetition;
    }

    /**
     * @brief Method to check the Phone Repetition is absent or present From CANTOOL.
     * @return boolean PROXY_PHONE_REPETITION is true/ false
     */
    private boolean isPhoneRepetitionEnabled() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds
                .PS_IPC_PSM_PHONE_REPETITION_ENABLE_STATUS, mIsPhoneRepetitionEnabled);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isPhoneRepetitionEnabled"
                + mIsPhoneRepetitionEnabled);
        TraceLog.exitLog();
        return mIsPhoneRepetitionEnabled;
    }

    /**
     * @brief Function used to notify the Ipc on call state change.
     * @param phoneContactName : active call contact name.
     * @param phoneInfoCode : info code.
     */
    private void notifyIpcOnCallStateChange(String phoneContactName, int phoneInfoCode) {
        TraceLog.entryLog();
        if (isPhoneSupportForCluster()) {
            if (mIIpcPhoneServiceNotifications != null) {
                String contactName = phoneContactName;
                if (!isPhoneRepetitionEnabled()
                        || !mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                                PhoneServiceConstants.IpcDataType.PHONE_REPETITION_MANDATORY)) {
                    //If vehicle model not in Toro, Strada, Renegade, 500BEV, ToroMCA
                    //otherwise VehicleSetup.PhoneRepetition is Absent
                    //Do not send phone information to IPC
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "IpcVehicleSetup.PhoneRepetition absent");
                    sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_PHONE_REPETITION_ABSENT,
                            "PS_IPC_PSM_PHONE_REPETITION_ABSENT IpcVehicleSetup.PhoneRepetition absent");
                } else {
                    String label = PhoneServiceUtilities.getIpcLogLabelFromInfoCode(phoneInfoCode);
                    if (mIpcManager != null) {
                        mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_INFORMATION;
                        mIpcManager.notifyPhoneStatus(phoneInfoCode, contactName, null, null);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "Sending call status Contact name : " + contactName
                                        + " notifyPhoneStatus mIpcManager. Infocode : "
                                        + phoneInfoCode + " " + label);
                        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_IPC_PSM_NOTIFY_ON_CALL_STATE_CHANGE,
                                "PS_IPC_PSM_NOTIFY_ON_CALL_STATE_CHANGE Infocode "
                                        + phoneInfoCode + " " + label + " " + contactName, Log.INFO);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mIpcManager is null");
                        sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIOCSC_MIPC_MANAGER_NULL);
                    }
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIOCSC_MIIPC_PHN_SRVC_NOTIFICATIONS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the Ipc on clear phone.
     */
    private void notifyIpcOnClearPhone() {
        TraceLog.entryLog();
        if (isPhoneSupportForCluster()) {
            String label = PhoneServiceUtilities.getIpcLogLabelFromInfoCode(
                    IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE);
            if (mIpcManager != null) {
                mIpcManager.notifyPhoneStatus(IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE,
                        DEFAULT_EMPTY_STRING, null, null);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "Sending clear phone Infocode : "
                                + IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE + " " + label);
                sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_IPC_ON_CLEAR_PHONE,
                        "PS_IPC_PSM_IPC_ON_CLEAR_PHONE Infocode "
                                + IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE + " " + label);
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mIpcManager is null");
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_PSM_IPC_CLEAR_PHONE_IPC_MANAGER_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the Ipc on call state change.
     * @param callDataList : List of present calls.
     * @param phoneInfoCode : info code.
     */
    private void notifyIpcOnCallStateChangeWlOrMx(List<CallData> callDataList, int phoneInfoCode) {
        TraceLog.entryLog();
        String contactName = DEFAULT_EMPTY_STRING;
        int infocode;
        if (isPhoneSupportForCluster()) {
            //Check for PhoneRepetition proxy before sending signal to IPC
            //VehicleSetup.PhoneRepetition no need to check in case of WL and MX
            String label = PhoneServiceUtilities.getIpcLogLabelFromInfoCode(phoneInfoCode);
            if (mIpcManager != null) {
                PhoneData phoneDataOne = null;
                PhoneData phoneDataTwo = null;
                PhoneData phoneDataThree = null;
                if (callDataList.size() > CONSTANT_VALUE_ONE) {
                    CallData multiCallData = getCallDataForMultiCallWlOrMx(callDataList);
                    callDataList.clear();
                    callDataList.add(multiCallData);
                }
                String callingText = PhoneServiceConstants.EMPTY_STRING;
                String callActiveText = PhoneServiceConstants.EMPTY_STRING;
                String incomingCallText = PhoneServiceConstants.EMPTY_STRING;
                if (sContext != null) {
                    callingText = PhoneServiceUtilities.getResourceString(sContext,
                            PhoneServiceConstants.TEXT_CALLING);
                    callActiveText = PhoneServiceUtilities.getResourceString(sContext,
                            PhoneServiceConstants.TEXT_CALL_ACTIVE);
                    incomingCallText = PhoneServiceUtilities.getResourceString(sContext,
                            PhoneServiceConstants.TEXT_INCOMING_CALL);
                }
                sLogerInstance.info(PhoneServiceLogIds.IPCPSM_CALL_ACTIVE_TEXT, "callingText -: " + callingText
                        + " callActiveText -: " + callActiveText + " incomingCallText -: " + incomingCallText);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callingText -: " + callingText
                        + " callActiveText -: " + callActiveText + " incomingCallText -: " + incomingCallText);
                switch (phoneInfoCode) {
                    case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_INCOMING_CALL:
                        phoneDataOne = new PhoneData();
                        phoneDataOne.setInfoCode(PhoneServiceConstants.PhoneInfoCodeForCherokee.INCOMING_CALL);
                        phoneDataOne.setTextData(incomingCallText);
                        //CACDF-93262 - Character string for incoming call not notified to IPC
                        phoneDataTwo = new PhoneData();
                        infocode = PhoneServiceConstants.PhoneInfoCodeForCherokee.CONTACT_NAME_OR_PHONE_NUMBER;
                        phoneDataTwo.setInfoCode(infocode);
                        contactName = getDeviceName(callDataList.get(CONSTANT_VALUE_ZERO));
                        phoneDataTwo.setTextData(contactName);
                        phoneDataThree = getPhoneDataForDeviceId(
                                callDataList.get(CONSTANT_VALUE_ZERO).getDeviceId());
                        break;
                    case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_ACTIVE:
                        phoneDataOne = new PhoneData();
                        infocode = PhoneServiceConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING;
                        phoneDataOne.setInfoCode(infocode);
                        phoneDataOne.setTextData(callActiveText);
                        phoneDataTwo = new PhoneData();
                        phoneDataTwo.setInfoCode(PhoneServiceConstants
                                .PhoneInfoCodeForCherokee.CONTACT_NAME_OR_PHONE_NUMBER);
                        contactName = getDeviceName(callDataList.get(CONSTANT_VALUE_ZERO));
                        phoneDataTwo.setTextData(contactName);
                        break;
                    case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_NO_TEXT:
                        phoneDataOne = new PhoneData();
                        infocode = PhoneServiceConstants.PhoneInfoCodeForCherokee.NO_TEXT;
                        phoneDataOne.setInfoCode(infocode);
                        mCallNotifiedDeviceId = null;
                        break;
                    case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_OUTGOING:
                        phoneDataOne = new PhoneData();
                        infocode = PhoneServiceConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING;
                        phoneDataOne.setInfoCode(infocode);
                        phoneDataOne.setTextData(callingText);
                        phoneDataTwo = new PhoneData();
                        phoneDataTwo.setInfoCode(PhoneServiceConstants
                                .PhoneInfoCodeForCherokee.CONTACT_NAME_OR_PHONE_NUMBER);
                        contactName = getDeviceName(callDataList.get(CONSTANT_VALUE_ZERO));
                        phoneDataTwo.setTextData(contactName);
                        break;
                    case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_SECOND_PHONE_INCOMING_CALL:
                        phoneDataOne = new PhoneData();
                        phoneDataOne.setInfoCode(PhoneServiceConstants.PhoneInfoCodeForCherokee
                                .SECOND_PHONE_INCOMING_CALL);
                        phoneDataOne.setTextData(incomingCallText);
                        phoneDataTwo = new PhoneData();
                        infocode = PhoneServiceConstants.PhoneInfoCodeForCherokee.CONTACT_NAME_OR_PHONE_NUMBER;
                        phoneDataTwo.setInfoCode(infocode);
                        contactName = getDeviceName(callDataList.get(CONSTANT_VALUE_ZERO));
                        phoneDataTwo.setTextData(contactName);
                        phoneDataThree = getPhoneDataForDeviceId(
                                callDataList.get(CONSTANT_VALUE_ZERO).getDeviceId());
                        break;
                    case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_IGNORE:
                    case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTIPHONE_IGNORE:
                        //CACDF-71606- As per sys 3 doc we have to send phone data separately
                        //CACDF-72164- As per sys 3 doc we have to send NO_TEXT and active call details
                        phoneDataOne = new PhoneData();
                        phoneDataOne.setInfoCode(PhoneServiceConstants.PhoneInfoCodeForCherokee.NO_TEXT);
                        phoneDataTwo = new PhoneData();
                        infocode = PhoneServiceConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING;
                        phoneDataTwo.setInfoCode(infocode);
                        phoneDataTwo.setTextData(callActiveText);
                        phoneDataThree = new PhoneData();
                        infocode = PhoneServiceConstants.PhoneInfoCodeForCherokee.CONTACT_NAME_OR_PHONE_NUMBER;
                        contactName = getDeviceName(callDataList.get(CONSTANT_VALUE_ZERO));
                        phoneDataThree.setInfoCode(infocode);
                        phoneDataThree.setTextData(contactName);
                        break;
                    case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_OUTGOING:
                        //CACDF-70863 - Handle multicall outgoing separate
                        phoneDataOne = new PhoneData();
                        infocode = PhoneServiceConstants.PhoneInfoCodeForCherokee.NO_TEXT;
                        phoneDataOne.setInfoCode(infocode);
                        phoneDataTwo = new PhoneData();
                        infocode = PhoneServiceConstants.PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING;
                        phoneDataTwo.setInfoCode(infocode);
                        phoneDataTwo.setTextData(callingText);
                        phoneDataThree = new PhoneData();
                        phoneDataThree.setInfoCode(PhoneServiceConstants
                                .PhoneInfoCodeForCherokee.CONTACT_NAME_OR_PHONE_NUMBER);
                        contactName = getDeviceName(callDataList.get(CONSTANT_VALUE_ZERO));
                        phoneDataThree.setTextData(contactName);
                        break;
                    default:
                        //Do nothing
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "Invalid call state for WL/MX");
                        break;
                }
                if (phoneDataOne != null) {
                    mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_INFORMATION;
                    mIpcManager.notifyPhoneInformation(phoneDataOne, phoneDataTwo, phoneDataThree);
                    sLogerInstance.info(PhoneServiceLogIds.NOTIFY_PHONE_INFORMATION_INVOKED);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "Sending call status WL/MX Contact name : " + contactName
                                    + " notifyPhoneStatus mIpcManager. Infocode : " + label);
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                    .PS_IPC_PSM_NOTIFY_ON_CALL_STATE_CHANGE_WL_OR_MX,
                            "PS_IPC_PSM_NOTIFY_ON_CALL_STATE_CHANGE_WL_OR_MX Infocode "
                                    + label + " " + contactName, Log.INFO);
                    logParametersForIpc(phoneDataOne, phoneDataTwo, phoneDataThree);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mIpcManager is null");
                sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIOCSCWOM_MIPC_MANAGER_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to log parameters send to IpcManagerService
     * @param phoneDataOne : PhoneData1 parameter
     * @param phoneDataTwo : PhoneData2 parameter
     * @param phoneDataThree : PhoneData3 parameter
     */
    private void logParametersForIpc(PhoneData phoneDataOne, PhoneData phoneDataTwo, PhoneData phoneDataThree) {
        TraceLog.entryLog();
        if (phoneDataOne != null) {
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PS_IPC_PSM_NOTIFY_IPC_CALL_STATE_WL_MX_CARLINE_PHONEDATA1,
                    phoneDataOne.toString(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneData1 : " + phoneDataOne.toString());
        }
        if (phoneDataTwo != null) {
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PS_IPC_PSM_NOTIFY_IPC_CALL_STATE_WL_MX_CARLINE_PHONEDATA2,
                    phoneDataTwo.toString(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneData2 : " + phoneDataTwo.toString());
        }
        if (phoneDataThree != null) {
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PS_IPC_PSM_NOTIFY_IPC_CALL_STATE_WL_MX_CARLINE_PHONEDATA3,
                    phoneDataThree.toString(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneData3 : " + phoneDataThree.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * Method to get device name for a device id
     * @param mDeviceId : Input device id
     * @return phoneData : PhoneData for deviceId
     */
    private PhoneData getPhoneDataForDeviceId(String mDeviceId) {
        TraceLog.entryLog();
        String deviceName = null;
        DeviceData deviceData = mIIpcPhoneServiceNotifications.getDeviceDataForIpc(mDeviceId);
        if (deviceData != null) {
            deviceName = deviceData.getDeviceName();
        }
        PhoneData phoneData = null;
        if (!mIIpcPhoneServiceNotifications.getMultiPhoneSupport() && mIIpcPhoneServiceNotifications
                .checkVehicleSupportToNotifyIpc(PhoneServiceConstants.IpcDataType.IPC_MULTI_PHONE_ENABLE_SPECIFIC)) {
            //Do not send PhoneData3 if two phone disabled and car model is 598/WL/MX/DT(MY25)
        } else {
            if (deviceName != null) {
                phoneData = new PhoneData();
                phoneData.setInfoCode(PhoneServiceConstants.PhoneInfoCodeForCherokee.PHONE_NAME);
                phoneData.setTextData(deviceName);
            }
        }
        TraceLog.exitLog();
        return phoneData;
    }

    /**
     * Method to get PhoneData from multicall list
     * @param phoneCallList : Input phoneCallList
     * @return CallData : CallData for multicall
     */
    private CallData getCallDataForMultiCallWlOrMx(List<CallData> phoneCallList) {
        TraceLog.entryLog();
        CallData callData;
        if (phoneCallList.get(CONSTANT_VALUE_ZERO).getCallStatus() == CallData.CALL_STATE_INCOMING) {
            callData = phoneCallList.get(CONSTANT_VALUE_ZERO);
        } else if (phoneCallList.get(CONSTANT_VALUE_ONE).getCallStatus() == CallData.CALL_STATE_INCOMING) {
            callData = phoneCallList.get(CONSTANT_VALUE_ONE);
        } else if (phoneCallList.get(CONSTANT_VALUE_ZERO).getCallStatus() == CallData.CALL_STATE_HOLD
                && phoneCallList.get(CONSTANT_VALUE_ONE).getCallStatus() == CallData.CALL_STATE_ACTIVE) {
            callData = phoneCallList.get(CONSTANT_VALUE_ONE);
        } else if (phoneCallList.get(CONSTANT_VALUE_ZERO).getCallStatus() == CallData.CALL_STATE_DIALING
                && phoneCallList.get(CONSTANT_VALUE_ONE).getCallStatus() == CallData.CALL_STATE_HOLD) {
            callData = phoneCallList.get(CONSTANT_VALUE_ZERO);
            //Changed as per CACDF-70863. Notify outgoing call information in this case
        } else {
            callData = phoneCallList.get(CONSTANT_VALUE_ZERO);
        }
        TraceLog.exitLog();
        return callData;
    }

    /**
     * @brief Function used to notify the Ipc on connection status change.
     * @param phoneInfoCode : info code.
     * @param deviceId : device id
     */
    private void notifyIpcOnConnectionStatusChange(int phoneInfoCode, String deviceId) {
        TraceLog.entryLog();
        if (isPhoneSupportForCluster() && mIIpcPhoneServiceNotifications != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MANAGER_CONNECTION_STATE_INFO_CODE,
                    "phoneInfoCode" + phoneInfoCode);
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MANAGER_CONNECTION_STATE_ACTIVE_PHONE,
                    "getActivePhoneId" + mIIpcPhoneServiceNotifications.getActivePhoneId());
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MANAGER_CONNECTION_STATE_PHONE_ID,
                    "deviceId" + deviceId);
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MANAGER_CONNECTION_STATE_LAST_NOTIFIED_DEVICE_ID,
                    "mIpcLastPhoneDeviceId " + mIpcLastPhoneDeviceId);
            if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                    PhoneServiceConstants.IpcDataType.PHONE_CONNECTED_DISCONNECTED)
                    && isPhoneRepetitionEnabled()) {
                //Send connection, disconnection information to Car models other than 500BEV
                //PHONE_READY for connection and Phone_Disconnected for disconnection
                if (mIpcManager != null) {
                    String label = PhoneServiceUtilities.getIpcLogLabelFromInfoCode(phoneInfoCode);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "notifyIpcOnConnectionStatusChange mIpcManager. "
                                    + " Infocode : " + phoneInfoCode
                                    + " Signal " + label);
                    sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_NOTIFY_ON_CONNECTION_STATUS_CHANGE_DEVICE_NAME,
                            "PS_IPC_PSM_NOTIFY_ON_CONNECTION_STATUS_CHANGE_DEVICE_NAME Infocode "
                                    + phoneInfoCode + " Signal " + label);
                    mIpcManager.notifyPhoneStatus(phoneInfoCode, DEFAULT_EMPTY_STRING, null, null);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIOCNSC_MIPC_MANAGER_NULL);
                }

            } else if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                    PhoneServiceConstants.IpcDataType.DEVICE_DATA)) {
                //Send connection / disconnection information 500BEV through PhoneStatusInformation
                if (phoneInfoCode == IpcManagerConstants.PhoneInfoCode.PHONE_READY) {
                    //PHONE_READY for phone connected case
                    notifyIpcOnDeviceDetailsChange(phoneInfoCode, deviceId);
                } else if (phoneInfoCode == IpcManagerConstants.PhoneInfoCode.PHONE_DISCONNECTED) {
                    //Handle disconnection with PhoneStatusInformation
                    notifyIpPhoneStatusInformationOnDisconnected(phoneInfoCode, deviceId);
                } else {
                    //Do nothing
                }
            } else if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                    PhoneServiceConstants.IpcDataType.DEVICE_DATA_TIPO)) {
                if (phoneInfoCode == IpcManagerConstants.PhoneInfoCode.PHONE_READY
                        && mIIpcPhoneServiceNotifications.getActivePhoneId() != null
                        && mIIpcPhoneServiceNotifications.getActivePhoneId().equals(deviceId)) {
                    //PHONE_READY for phone connected case
                    notifyIpcOnDeviceDetailsChange(phoneInfoCode, deviceId);
                } else if (phoneInfoCode == IpcManagerConstants.PhoneInfoCode.PHONE_DISCONNECTED
                        && mIpcNotifiedDevicesMap != null && mIpcNotifiedDevicesMap.containsKey(deviceId)) {
                    // CACDF-128616 : Notify disconnection if the phone status is already notified to IPC.
                    notifyIpPhoneStatusInformationOnDisconnected(phoneInfoCode, deviceId);
                    String connectedDeviceId = mIIpcPhoneServiceNotifications.getConnectedDeviceId();
                    if (connectedDeviceId != null) {
                        // CACDF-133174 : Notify PHONE_READY of connected phone after disconnection of first device
                        //This logic is to overcome the timing issue in PhoneStatus information notification
                        //When one device disconnected from a multi phone connected HU. Phone status information -
                        //of connected device must notify after disconnection notification of disconnected phone
                        //This is specific for Tipo as it supports only one phone at a time in cluster
                        mIpcLastPhoneStatusInformation = null;
                        notifyIpcOnDeviceDetailsChange(IpcManagerConstants.PhoneInfoCode.PHONE_READY,
                                connectedDeviceId);
                        // CACDF-133174 : Notify recent list and favorite list when connected phone changed
                        mIIpcPhoneServiceNotifications.notifyIpcFullListLastCallDetails(connectedDeviceId);
                        mIIpcPhoneServiceNotifications.notifyIpcDownloadedFavoriteDetails(connectedDeviceId);
                    }

                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_PSM_PHONE_STATUS_FOR_TIPO_CONDITION_FAILED);
                }
            } else if (mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                    PhoneServiceConstants.IpcDataType.PHONE_CONNECTED_DISCONNECTED_WL_OR_MX)
                    && phoneInfoCode == IpcManagerConstants.PhoneInfoCode.PHONE_DISCONNECTED) {
                //mCallNotifiedDeviceId is used to confirm whether call ongoing on disconnected device
                //NO_TEXT will be notified only if mCallNotifiedDeviceId same as disconnected device id
                if (mCallNotifiedDeviceId != null && mCallNotifiedDeviceId.equals(deviceId)) {
                    List<CallData> callDataList = new ArrayList<>();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "mCallNotifiedDeviceId " + mCallNotifiedDeviceId);
                    sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_CALL_NOTIFIED_DEVICE_ID,
                            mCallNotifiedDeviceId);
                    //While call is active on BT disconnection,Send NO_TEXT infocode
                    notifyIpcOnCallStateChangeWlOrMx(callDataList,
                            PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_NO_TEXT);
                } else {
                    //Do nothing
                }
            } else {
                //Do nothing
            }
            if (phoneInfoCode == IpcManagerConstants.PhoneInfoCode.PHONE_DISCONNECTED
                    && mCallNotifiedDeviceId != null && mCallNotifiedDeviceId.equals(deviceId)) {
                //mCallNotifiedDeviceId will be reset if disconnected device id is same as mCallNotifiedDeviceId
                mCallNotifiedDeviceId = null;
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIOCNSC_MIIPC_PHN_SRVC_NOTIFICATIONS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the Ipc on device details change.
     * @param infoCode : InfoCode of action
     * @param deviceId : device id
     */
    private void notifyIpcOnDeviceDetailsChange(int infoCode, String deviceId) {
        TraceLog.entryLog();
        if (isPhoneSupportForCluster() && mIIpcPhoneServiceNotifications != null) {
            PhoneStatus phoneStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(deviceId);
            DeviceData deviceData = mIIpcPhoneServiceNotifications.getDeviceDataForIpc(deviceId);
            boolean isValidCaseToSend = false;
            if (phoneStatus != null && infoCode == IpcManagerConstants.PhoneInfoCode.PHONE_READY
                    && !isPhoneStatusInformationRepeated(phoneStatus, deviceId)) {
                //If PhoneReady no need to check the device details. It is possible device details like
                // power signal signal strength to be not available when phone pairing complete
                //In this case the available information will be send to IPCMS along with device name, id
                isValidCaseToSend = true;
                phoneStatus = resetToDefaultIfInvalidPowerSignal(phoneStatus);
            } else if (phoneStatus != null && infoCode == PhoneServiceConstants.PhoneStatusInfocode.DEVICE_DETAILS
                    && phoneStatus.getPowerSignal() != PhoneServiceConstants.RETURN_VALUE_NEGATIVE_ONE
                    && !isPhoneStatusInformationRepeated(phoneStatus, deviceId)) {
                isValidCaseToSend = true;
            } else {
                //Do nothing
            }
            if (deviceData != null && isValidCaseToSend) {
                //PhoneStatus.powerSignal compared to confirm whether PhoneStatus information is valid
                //Same PhoneStatus information won't be sent again to IPC
                String deviceName = deviceData.getDeviceName();
                if (mIpcManager != null) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "notifyIpcOnDeviceDetailsChange log mIpcManager."
                                    + INFO_CODE + infoCode + DEVICE_NAME
                                    + deviceName + CONNECTED_PHONE_ID + phoneStatus.getConnectedPhoneId()
                                    + BATTERY_LEVEL + phoneStatus.getBatteryLevel()
                                    + POWER_SIGNAL + phoneStatus.getPowerSignal() + FAVOURITE
                                    + phoneStatus.getFavourite());
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_DEVICE_DETAILS_CHANGE,
                            INFO_CODE + infoCode
                                    + " PHONE_SERVICE_IPC_MANAGER_DEVICE_DETAILS_CHANGE"
                                    + DEVICE_NAME + deviceName
                                    + CONNECTED_PHONE_ID + phoneStatus.getConnectedPhoneId() + BATTERY_LEVEL
                                    + phoneStatus.getBatteryLevel() + POWER_SIGNAL
                                    + phoneStatus.getPowerSignal() + FAVOURITE + phoneStatus.getFavourite());
                    mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_STATUS_INFORMATION;
                    mIpcPendingPhoneStatusInformation = deviceId;
                    mIpcLastPhoneStatusInformation = phoneStatus;
                    mIpcLastPhoneDeviceId = deviceId;
                    if (mIpcNotifiedDevicesMap != null && !mIpcNotifiedDevicesMap.containsKey(deviceId)) {
                        mIpcNotifiedDevicesMap.put(deviceId, infoCode);
                        sLogerInstance.info(PhoneServiceLogIds.PS_DEVICE_DETAILS_CHANGE_NOTIFIED_DEVICES,
                                " mIpcNotifiedDevicesMap : " + mIpcNotifiedDevicesMap);
                    }
                    mIpcManager.notifyPhoneStatusInformation(phoneStatus, infoCode, deviceName);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_PSM_IPC_MANAGER_INTANCE_NULL,
                            "PS IpcPhoneServiceManager notifyIpcOnDeviceDetailsChange mIpcManager is null:");
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            "notifyIpcOnDeviceDetailsChange log mIpcManager is null");
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_PSM_IPC_MANAGER_DEVICE_DATA_NULL,
                        "PS IpcPhoneServiceManager notifyIpcOnDeviceDetailsChange deviceData is null:");
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "notifyIpcOnDeviceDetailsChange log deviceData is null");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_PSM_IPC_MANAGER_PHONE_STATUSORMATION_CONDITION_FAILED,
                    "PS IpcPhoneServiceManager notifyIpcOnDeviceDetailsChange "
                            + "mIIpcPhoneServiceNotifications is null:");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "notifyIpcOnDeviceDetailsChange log deviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the Ipc on device disconnection through PhoneStatus information.
     * @param infoCode : InfoCode of action
     * @param deviceId : device id
     */
    private void notifyIpPhoneStatusInformationOnDisconnected(int infoCode, String deviceId) {
        TraceLog.entryLog();
        if (isPhoneSupportForCluster() && mIIpcPhoneServiceNotifications != null) {
            PhoneStatus phoneStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(deviceId);
            DeviceData deviceData = mIIpcPhoneServiceNotifications.getDeviceDataForIpc(deviceId);
            if (phoneStatus != null) {
                //Set power signal to 0 before sending PhoneStatus information to IpcManagerService
                phoneStatus.setPowerSignal(CONSTANT_VALUE_ZERO);
                int mLastDisconnectedId = mIIpcPhoneServiceNotifications.getLastDisconnectedDeviceId();
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_LAST_DISCONNECTED_DEVICE_IN_IPCMS,
                        mLastDisconnectedId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "notifyIpPhoneStatusInformationOnDisconnected " + mLastDisconnectedId);
                // CACDF-128616 : When active phone is changed and HFP of second device is connected,
                // phone service need to notify already connected device disconnection to IPC before
                // notifying active device PHONE_READY since Tipo supports only one phone at a time in cluster.
                if (mLastDisconnectedId != CONSTANT_VALUE_ZERO) {
                    if (!mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                            PhoneServiceConstants.IpcDataType.DEVICE_DATA_TIPO)) {
                        //Don't set connectedPhoneId for Tipo as car model does not support the feature
                        phoneStatus.setConnectedPhoneId(mLastDisconnectedId);
                    }
                    String deviceName = DEFAULT_EMPTY_STRING;
                    if (deviceData != null) {
                        //Check whether device data available. Else the device name will be empty string
                        deviceName = deviceData.getDeviceName();
                    }
                    if (mIpcManager != null) {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "notifyIpcDeviceDetailsOnDisconnection log mIpcManager."
                                        + INFO_CODE + infoCode + DEVICE_NAME
                                        + deviceName + CONNECTED_PHONE_ID + phoneStatus.getConnectedPhoneId());
                        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPCMS_DEVICE_DETAILS_ON_DISCONNECTION,
                                INFO_CODE + infoCode
                                        + " PHONE_SERVICE_IPCMS_DEVICE_DETAILS_ON_DISCONNECTION"
                                        + DEVICE_NAME + deviceName
                                        + CONNECTED_PHONE_ID + phoneStatus.getConnectedPhoneId());
                        if (mIpcLastPhoneDeviceId != null && mIpcLastPhoneDeviceId.equalsIgnoreCase(deviceId)) {
                            mIpcLastPhoneStatusInformation = null;
                            mIpcLastPhoneDeviceId = null;
                        }
                        if (mIpcNotifiedDevicesMap != null && mIpcNotifiedDevicesMap.containsKey(deviceId)) {
                            mIpcNotifiedDevicesMap.remove(deviceId);
                            sLogerInstance.info(PhoneServiceLogIds.PS_DETAILS_ON_DISCONNECTION_NOTIFIED_DEVICES,
                                        " mIpcNotifiedDevicesMap : " + mIpcNotifiedDevicesMap);
                        }
                        mLastDisconnectionNotifiedDeviceId = deviceId;
                        mIpcManager.notifyPhoneStatusInformation(phoneStatus, infoCode, deviceName);
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_PSM_IPC_MANAGER_INTANCE_NULL,
                                "PS IpcPhoneServiceManager notifyIpcDeviceDetailsOnDisconnection"
                                        + " mIpcManager is null:");
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                    "notifyIpcDeviceDetailsOnDisconnection log mIpcManager is null");
                    }
                } else {
                    //Do nothing
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_IPCMS_PHONE_STATUS_IS_NULL,
                        "PS IpcPhoneServiceManager notifyIpcDeviceDetailsOnDisconnection"
                                + " phoneStatus is null:");
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            "notifyIpcDeviceDetailsOnDisconnection log phoneStatus is null");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_PSM_IPC_MANAGER_PHONE_STATUSORMATION_CONDITION_FAILED,
                    "PS IpcPhoneServiceManager notifyIpcDeviceDetailsOnDisconnection "
                            + "mIIpcPhoneServiceNotifications is null:");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "notifyIpcDeviceDetailsOnDisconnection log deviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the Ipc phone service manager handler.
     * @param type : Type of status
     * @param hashMap : Collection of object contains status
     */
    public void notifyIpcCallHandler(int type, ConcurrentHashMap<String, List<CallData>> hashMap) {
        if (hashMap != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcCallHandler call status Handler type:" + type
                    + HASHMAP + hashMap.toString());
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_NOTIFY_IPC_CALL_HANDLER_NOTIFY_TYPE,
                    type, TYPE + type + HASH_MAP + hashMap.toString());
            if  (!mIIpcPhoneServiceNotifications.getCarPlayActiveStatus()) {
                if (type == PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_CLEAR_PHONE) {
                    //Handle private call scenario
                    //Send clear phone Infocode to IPC
                    //COMMENTED TO AVOID CLEAR PHONE FOR R25 AS PER COMMENT IN CACDF-61250
                    //TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    //        "notifyIpcCallHandler call status clearPhone:" + type
                    //                + HASHMAP + hashMap.toString());
                    //notifyIpcOnCallStateChange("",
                    //        IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE);
                } else {
                    List<CallData> callDataList =
                            hashMap.get(PhoneServiceConstants.PhoneServiceHandlerKeyData.IPC_ACTIVE_CALL);
                    if (callDataList != null && callDataList.size() > PhoneServiceConstants.COUNT_ZERO) {
                        CallData callData = callDataList.get(PhoneServiceConstants.CALL_LIST_INDEX_ZERO);
                        String callDetails;
                        if (callDataList.size() == PhoneServiceConstants.COUNT_ONE) {
                            //If list size is one, it is single call. Get name to display as normal case
                            callDetails = getDeviceName(callData);
                        } else {
                            //if list size is not one, it is multi call. Fetch multi call format display text
                            callDetails = getCallDetailsForMultiCall(callDataList);
                        }
                        validateAndNotifyIpcCallStatus(callDetails, type, callDataList);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyIpcCallHandler phoneCallList : "
                                + LOG_NULL_OR_EMPTY);
                        sLogerInstance.info(PhoneServiceLogIds.IPC_PHONE_SERVICE_NOTIFY_CALL_LIST_NOT_VALID,
                                LOG_PHONE_CALL_LIST + LOG_NULL_OR_EMPTY);
                    }
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_NOTIFY_IPC_CALL_HANDLER_NOTIFY_CARPLAY_ACTIVE);
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, HASHMAP_NULL);
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NICH_IPC_PHN_SRVC_NOTIFY);
        }
    }

    /**
     * @brief Function used to validate and notify Call status to IpcManagerService.
     * @param callDetails : Call details string to notify
     * @param type : Type of status
     * @param callDataList : List of CallData
     */
    private void validateAndNotifyIpcCallStatus(String callDetails, int type, List<CallData> callDataList) {
        TraceLog.entryLog();
        if (!isRepeatedCallStatusNotification(type, callDetails)) {
            switch (type) {
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_INCOMING_CALL:
                    notifyIpcOnCallStateChange(
                            callDetails, IpcManagerConstants.PhoneInfoCode.INCOMING_CALL);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_OUTGOING_CALL:
                    notifyIpcOnCallStateChange(
                            callDetails, IpcManagerConstants.PhoneInfoCode.OUTGOING_CALL);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_ACTIVE_CALL:
                    notifyIpcOnCallStateChange(
                            callDetails, IpcManagerConstants.PhoneInfoCode.ACTIVE_CALL);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_END_CALL:
                    notifyIpcOnCallStateChange(
                            callDetails, IpcManagerConstants.PhoneInfoCode.CALL_ENDED);
                    mCallNotifiedDeviceId = null;
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_HOLD_CALL:
                    notifyIpcOnCallStateChange(
                            callDetails, IpcManagerConstants.PhoneInfoCode.CALL_HELD);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_ACTIVE_SECOND_INCOMING_CALL:
                    notifyIpcOnCallStateChange(callDetails,
                            IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_ACTIVE_SECOND_HELD_CALL:
                    notifyIpcOnCallStateChange(callDetails,
                            IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_ACTIVE_SECOND_ENDED_CALL:
                    notifyIpcOnCallStateChange(callDetails,
                            IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback
                        .IPC_FIRST_INCOMING_SECOND_OUTGOING_CALL:
                    notifyIpcOnCallStateChange(callDetails,
                            IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_INCOMING_SECOND_HELD_CALL:
                    notifyIpcOnCallStateChange(callDetails,
                            IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_OUTGOING_SECOND_HELD_CALL:
                    notifyIpcOnCallStateChange(callDetails,
                            IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_INCOMING_CALL:
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_ACTIVE:
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_OUTGOING:
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_NO_TEXT:
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_IGNORE:
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTIPHONE_IGNORE:
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_OUTGOING:
                case PhoneServiceConstants.IpcManagerHandlerCallback
                        .IPC_WL_OR_MX_SECOND_PHONE_INCOMING_CALL:
                    notifyIpcOnCallStateChangeWlOrMx(callDataList, type);
                    break;

                default:
                    sLogerInstance.warn(PhoneServiceLogIds
                            .PS_IPC_PSM_NOTIFY_IPC_CALL_HANDLER_TYPE, type);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, INVALID_TYPE + type);
                    break;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Repeated call status notification : " + mLastNotifiedCallStatus.toString());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_IPCPSM_REPEATED_CALL_STATUS_NOTIFICATION,
                    mLastNotifiedCallStatus.toString(), Log.INFO);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to validate call status change for duplicate notification
     * @param type : Type of status
     * @param callDetails : Phone number / contact name to notify
     * @return boolean : True if call status has to be notified
     */
    private boolean isRepeatedCallStatusNotification(int type, String callDetails) {
        TraceLog.entryLog();
        boolean isRepeatedNotification = false;
        if (mLastNotifiedCallStatus != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_IPCPSM_IS_REPEATED_CALL_STATUS_MAP_ENTRY,
                    mLastNotifiedCallStatus.toString());
        }
        if (mLastNotifiedCallStatus != null && !mLastNotifiedCallStatus.isEmpty()) {
            for (Map.Entry<String, Integer> entry : mLastNotifiedCallStatus.entrySet()) {
                if (entry.getKey().equals(callDetails) && entry.getValue() == type) {
                    isRepeatedNotification = true;
                    break;
                }
            }
        }
        if (!isRepeatedNotification) {
            clearLastNotifiedCallStatus();
            mLastNotifiedCallStatus.put(callDetails, type);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isRepeatedNotification is true");
        }

        if (mLastNotifiedCallStatus != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_IPCPSM_IS_REPEATED_CALL_STATUS_MAP_EXIT,
                    mLastNotifiedCallStatus.toString());
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "isRepeatedNotification : " + isRepeatedNotification);
        sLogerInstance.info(PhoneServiceLogIds.PS_IPCPSM_IS_REPEATED_CALL_STATUS, isRepeatedNotification);
        TraceLog.exitLog();
        return isRepeatedNotification;
    }

    /**
     * @brief Function used to notify the Ipc phone service connection status handler.
     * @param type : Type of status
     */
    public void notifyIpcConnectionStatusHandler(int type, ConcurrentHashMap<String, String> hashMapDeviceId) {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "connection status Handler type:" + type);
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_NOTIFY_IPC_CON_STATUS_HANDLER_NOTIFY_TYPE, type);
        String deviceId = mDeviceId;
        if (hashMapDeviceId != null) {
            if (hashMapDeviceId.get(PhoneServiceConstants
                    .PhoneServiceHandlerKeyData.IPC_PHONE_STATUS_OR_CONNECTION_STATUS_CHANGE) != null) {
                deviceId = hashMapDeviceId.get(PhoneServiceConstants
                        .PhoneServiceHandlerKeyData.IPC_PHONE_STATUS_OR_CONNECTION_STATUS_CHANGE);
            }
            if (hashMapDeviceId.get(PhoneServiceConstants
                    .PhoneServiceHandlerKeyData.IPC_BROWSING_INFORMATION_NOT_AVAILABLE) != null) {
                deviceId = hashMapDeviceId.get(PhoneServiceConstants
                        .PhoneServiceHandlerKeyData.IPC_BROWSING_INFORMATION_NOT_AVAILABLE);
            }
        }
        if (!mIIpcPhoneServiceNotifications.getCarPlayActiveStatus()) {
            switch (type) {
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_PHONE_CONNECTED:
                    mLastNotifiedConnectionStatus = PhoneServiceConstants
                            .IpcManagerHandlerCallback.IPC_ON_PHONE_CONNECTED;
                    notifyIpcOnConnectionStatusChange(IpcManagerConstants.PhoneInfoCode.PHONE_READY, deviceId);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_PHONE_DISCONNECTED:
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_NOTIFY_IPC_CON_STATUS_HANDLER_DISCONNECTED,
                            "mLastDisconnectionNotifiedDeviceId " + mLastDisconnectionNotifiedDeviceId
                                    + " mLastNotifiedConnectionStatus " + mLastNotifiedConnectionStatus
                                    + " deviceId " + deviceId);
                    if (mLastNotifiedConnectionStatus
                            == PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_PHONE_DISCONNECTED
                            && mLastDisconnectionNotifiedDeviceId != null
                            && mLastDisconnectionNotifiedDeviceId.equalsIgnoreCase(deviceId)) {
                        // CACDF-128616 : Do not process device disconnection if the device id and last disconnection
                        // notified device ids are same and mLastNotifiedConnectionStatus is device disconnection.
                        // Do nothing
                    } else {
                        // CACDF-128616 : Process device disconnection if the device id and last disconnection
                        // notified device ids are different.
                        mLastNotifiedConnectionStatus = PhoneServiceConstants
                                .IpcManagerHandlerCallback.IPC_ON_PHONE_DISCONNECTED;
                        notifyIpcOnConnectionStatusChange(IpcManagerConstants
                                .PhoneInfoCode.PHONE_DISCONNECTED, deviceId);
                    }
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_CONN_STS_CLEAR_NOTIFICATION:
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_CALL_STS_CLEAR_NOTIFICATION:
                    notifyIpcOnClearPhone();
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_CLEAR_BROWSING:
                    notifyIpcClearBrowsing();
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_EMPTY_CALL_LIST:
                    notifyIpcEmptyCallList();
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_EMPTY_FAVORITE_LIST:
                    notifyIpcEmptyFavoriteList();
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_DEVICE_DETAILS_CHANGED:
                    //Use different infocode than PhoneReady CACDF-69727
                    notifyIpcOnDeviceDetailsChange(PhoneServiceConstants.PhoneStatusInfocode.DEVICE_DETAILS,
                            deviceId);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_SHOW_BROWSING:
                    notifyIpcShowBrowsing();
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_INFORMATION_NOT_AVAILABLE:
                    notifyIpcInformationNotAvailable(deviceId);
                    break;

                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_EXIT_BROWSING:
                    notifyIpcExitBrowsing();
                    break;

                default:
                    sLogerInstance.warn(PhoneServiceLogIds
                            .PS_IPC_PSM_NOTIFY_IPC_CONNECTION_STATUS_HANDLER_TYPE, type);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, INVALID_TYPE + type);
                    break;
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.IPSM_NOTIFY_IPC_CONNECTION_STATUS_SAME_TYPE_BLOCKED);

        }
    }

    /**
     * @brief Function used to notify the Ipc phone service manager handler.
     * @param type : Type of status
     * @param hashMap : Collection of object contains status
     */
    public void notifyIpcBrowsingHandler(int type, ConcurrentHashMap<String, List<CallListItem>> hashMap) {
        if (hashMap != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "browsing status Handler type:" + type);
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_NOTIFY_IPC_CALL_LIST_HANDLER_NOTIFY_TYPE,
                    type, TYPE + type);
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CSM_NOTIFY_IPC_CALL_LIST_HANDLER_NOTIFY_TYPE,
                    HASH_MAP + hashMap.toString(), Log.INFO);
            List<CallListItem> callList;
            switch (type) {
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_FULL_LIST_LAST_CALL:
                    callList = hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.IPC_BROWSING_FULL_LIST_LAST_CALL);
                    notifyIpcFullListLastCall(callList);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_UPDATE_ROW_LAST_CALL:
                    callList = hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.IPC_BROWSING_UPDATE_ROW_LAST_CALL);
                    notifyIpcBrowsingUpdateLastEntry(callList);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_LAST_MULTIFRAME_CALL:
                    callList = hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.IPC_BROWSING_LAST_MULTIFRAME_CALL);
                    notifyIpcBrowsingUpdateLastMultiFrameCall(callList);
                    break;
                default:
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, INVALID_TYPE);
                    sLogerInstance.warn(
                            PhoneServiceLogIds.PS_CSM_NOTIFY_IPC_CALL_LIST_HANDLER_NOTIFY_TYPE_INVALID_CASE,
                            type, "Invalid type ");
                    break;
            }

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIBH_NOTIFY_IPC_BROWSING_HANDLER);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, NOTIFY_IPC_BROWING_HANDLER);
        }
    }

    /**
     * @brief Function used to notify favorite contact list to Ipc phone service manager handler.
     * @param type : Type of status
     * @param hashMap : Collection of object contains status
     */
    public void notifyIpcFavoriteContactsHandler(int type, ConcurrentHashMap<String, List<CallListItem>> hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "favorite contacts Handler type:" + type);
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_NOTIFY_IPC_FAVORITE_LIST_HANDLER_NOTIFY_TYPE,
                    type, TYPE);
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CSM_NOTIFY_IPC_FAVORITE_LIST_HANDLER_NOTIFY_TYPE,
                    HASH_MAP + hashMap.toString(), Log.INFO);
            List<CallListItem> favContactList;
            switch (type) {
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_UPDATE_ROW_FAVORITE:
                    favContactList = hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.IPC_BROWSING_UPDATE_ROW_FAVORITE);
                    notifyIpcFavoriteContactsUpdated(favContactList);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_FULL_LIST_FAVORITE:
                    favContactList = hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.IPC_BROWSING_FULL_LIST_FAVORITE);
                    notifyIpcFullFavoriteList(favContactList);
                    break;
                case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_LAST_MULTIFRAME_FAVORITE:
                    favContactList = hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.IPC_BROWSING_LAST_MULTIFRAME_FAVORITE);
                    notifyIpcLastMultiframeFavorite(favContactList);
                    break;
                default:
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, INVALID_TYPE);
                    sLogerInstance.warn(
                            PhoneServiceLogIds.PS_CSM_NOTIFY_IPC_FAVORITE_LIST_HANDLER_NOTIFY_TYPE_INVALID_CASE,
                            type, "Invalid type ");
                    break;
            }

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIFCH_NOTIFY_IPC_BROWSING_HANDLER);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, HASHMAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the last entry of recent's list to IPC manager.
     * @param  callList : returns call item list.
     */
    private void notifyIpcBrowsingUpdateLastEntry(List<CallListItem> callList) {
        TraceLog.entryLog();
        if (mIpcManager != null && callList != null) {
            PhoneStatus phoneStatus = null;
            if (mIIpcPhoneServiceNotifications != null) {
                phoneStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(mDeviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_PHONE_SERVICE_MANAGER_CALLBACK_NULL);
            }
            phoneStatus = resetToDefaultIfInvalidPowerSignal(phoneStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcBrowsingUpdateLastEntry"
                            + BROWSING_STATUS_INFO
                            + IpcManagerConstants.PhoneBrowsingInfoCode.UPDATE_ROW_LAST_CALL
                            + CALL_LIST + callList);
            mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_BROWSING_UPDATE;
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.UPDATE_ROW_LAST_CALL, callList);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_UPDATE_ROW_LAST_CALL,
                    BROWSE_INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.UPDATE_ROW_LAST_CALL
                            + " PHONE_SERVICE_IPC_MANAGER_UPDATE_ROW_LAST_CALL " + SIZE + callList.size(),
                    "Notification for UPDATE_ROW_LAST_CALL");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for UPDATE_ROW_LAST_CALL");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIBULE_MIPC_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the last multi frame to IPC manager.
     * @param  callList : parameter call item list.
     */
    private void notifyIpcBrowsingUpdateLastMultiFrameCall(List<CallListItem> callList) {
        TraceLog.entryLog();
        if (mIpcManager != null && callList != null) {
            PhoneStatus phoneStatus = null;
            if (mIIpcPhoneServiceNotifications != null) {
                phoneStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(mDeviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_PHONE_SERVICE_MANAGER_CALLBACK_NULL);
            }
            phoneStatus = resetToDefaultIfInvalidPowerSignal(phoneStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcBrowsingUpdateLastMultiFrameCall"
                            + BROWSING_STATUS_INFO
                            + IpcManagerConstants.PhoneBrowsingInfoCode.LAST_MULTI_FRAME_LAST_CALL
                            + CALL_LIST + callList);
            mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_BROWSING_INFORMATION;
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.LAST_MULTI_FRAME_LAST_CALL, callList);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_LAST_MULTIFRAME_CALL,
                    BROWSE_INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.LAST_MULTI_FRAME_LAST_CALL
                            + " PHONE_SERVICE_IPC_MANAGER_LAST_MULTIFRAME_CALL "
                            + SIZE + callList.size(),
                    "Notification for PHONE_SERVICE_IPC_MANAGER_LAST_MULTIFRAME_CALL");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIBULMFC_MIPC_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the latest call details to IPC manager.
     * @param  callList : returns call item list.
     */
    private void notifyIpcFullListLastCall(List<CallListItem> callList) {
        TraceLog.entryLog();
        if (mIpcManager != null && callList != null) {
            PhoneStatus phoneStatus = null;
            if (mIIpcPhoneServiceNotifications != null) {
                phoneStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(mDeviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_PHONE_SERVICE_MANAGER_CALLBACK_NULL);
            }
            phoneStatus = resetToDefaultIfInvalidPowerSignal(phoneStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcFullListLastCall"
                            + BROWSING_STATUS_INFO
                            + IpcManagerConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL
                            + CALL_LIST + callList);
            mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_BROWSING_INFORMATION;
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, callList);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_FULL_LIST_LAST_CALL,
                    BROWSE_INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL
                            + " PHONE_SERVICE_IPC_MANAGER_FULL_LIST_LAST_CALL "
                            + SIZE + callList.size(),
                    "Notification for FULL_LIST_LAST_CALL");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for FULL_LIST_LAST_CALL");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIFLLC_MIPC_MANAGER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mIpcManager or cllList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify empty recent's list to IPC manager.
     */
    private void notifyIpcEmptyCallList() {
        TraceLog.entryLog();
        if (mIpcManager != null) {
            PhoneStatus phoneStatus = null;
            if (mIIpcPhoneServiceNotifications != null) {
                phoneStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(mDeviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_PHONE_SERVICE_MANAGER_CALLBACK_NULL);
            }
            phoneStatus = resetToDefaultIfInvalidPowerSignal(phoneStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcEmptyCallList"
                            + BROWSING_STATUS_INFO
                            + IpcManagerConstants.PhoneBrowsingInfoCode.EMPTY_CALL_LIST);
            mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_BROWSING_EMPTY;
            List<CallListItem> callDataList = new ArrayList<>();
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.EMPTY_CALL_LIST, callDataList);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_EMPTY_CALL_LIST,
                    "Notification for PHONE_SERVICE_IPC_MANAGER_EMPTY_CALL_LIST Infocode "
                            + IpcManagerConstants.PhoneBrowsingInfoCode.EMPTY_CALL_LIST,
                    "Notification for EMPTY_CALL_LIST");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for EMPTY_CALL_LIST");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIECL_MIPC_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify empty favorite list to IPC manager.
     */
    private void notifyIpcEmptyFavoriteList() {
        TraceLog.entryLog();
        if (mIpcManager != null) {
            PhoneStatus phoneStatus = null;
            if (mIIpcPhoneServiceNotifications != null) {
                phoneStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(mDeviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_PHONE_SERVICE_MANAGER_CALLBACK_NULL);
            }
            phoneStatus = resetToDefaultIfInvalidPowerSignal(phoneStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcEmptyFavoriteList notifyPhoneBrowsingStatusInformation mIpcManager."
                            + INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.EMPTY_FAVOURITE_LIST);
            mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_BROWSING_EMPTY;
            List<CallListItem> favList = new ArrayList<>();
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.EMPTY_FAVOURITE_LIST, favList);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_EMPTY_FAVORITE_LIST,
                    BROWSE_INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.EMPTY_FAVOURITE_LIST
                            + "PHONE_SERVICE_IPC_MANAGER_EMPTY_FAVORITE_LIST ",
                    "Notification for EMPTY_FAVOURITE_LIST");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for EMPTY_FAVOURITE_LIST");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIEFL_MIPC_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the favorite list item changes to IPC manager.
     * @param  favContactList : List of CallListItem
     */
    private void notifyIpcFavoriteContactsUpdated(List<CallListItem> favContactList) {
        TraceLog.entryLog();
        if (mIpcManager != null && favContactList != null) {
            PhoneStatus phoneStatus = null;
            if (mIIpcPhoneServiceNotifications != null) {
                phoneStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(mDeviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_PHONE_SERVICE_MANAGER_CALLBACK_NULL);
            }
            phoneStatus = resetToDefaultIfInvalidPowerSignal(phoneStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcFavoriteContactsUpdated"
                            + BROWSING_STATUS_INFO
                            + IpcManagerConstants.PhoneBrowsingInfoCode.UPDATE_ROW_FAVOURITE
                            + FAV_CONTACT_LIST + favContactList);
            mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_BROWSING_UPDATE;
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.UPDATE_ROW_FAVOURITE, favContactList);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_UPDATED_FAVORITE_LIST,
                    BROWSE_INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.UPDATE_ROW_FAVOURITE
                            + " PHONE_SERVICE_IPC_MANAGER_UPDATED_FAVORITE_LIST Size " + favContactList.size(),
                    "Notification for UPDATE_ROW_FAVOURITE");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for UPDATE_ROW_FAVOURITE");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIFCU_MIPC_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the downloaded favorite list to IPC manager.
     * @param  favContactList : List of CallListItem
     */
    private void notifyIpcFullFavoriteList(List<CallListItem> favContactList) {
        TraceLog.entryLog();
        if (mIpcManager != null && favContactList != null) {
            PhoneStatus phoneStatus = null;
            if (mIIpcPhoneServiceNotifications != null) {
                phoneStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(mDeviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_PHONE_SERVICE_MANAGER_CALLBACK_NULL);
            }
            phoneStatus = resetToDefaultIfInvalidPowerSignal(phoneStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcFullFavoriteList"
                            + BROWSING_STATUS_INFO
                            + IpcManagerConstants.PhoneBrowsingInfoCode.FULL_LIST_FAVOURITE
                            + FAV_CONTACT_LIST + favContactList);
            mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_BROWSING_INFORMATION;
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.FULL_LIST_FAVOURITE, favContactList);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_FULL_FAVORITE_LIST,
                    BROWSE_INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.FULL_LIST_FAVOURITE
                            + " PHONE_SERVICE_IPC_MANAGER_FULL_FAVORITE_LIST Size " + favContactList.size(),
                    "Notification for FULL_LIST_FAVOURITE");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for FULL_LIST_FAVOURITE");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NIFFL_MIPC_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the last multi frame favorite to IPC manager.
     * @param  favContactList : List of CallListItem
     */
    private void notifyIpcLastMultiframeFavorite(List<CallListItem> favContactList) {
        TraceLog.entryLog();
        if (mIpcManager != null && favContactList != null) {
            PhoneStatus phoneStatus = null;
            if (mIIpcPhoneServiceNotifications != null) {
                phoneStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(mDeviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_PHONE_SERVICE_MANAGER_CALLBACK_NULL);
            }
            phoneStatus = resetToDefaultIfInvalidPowerSignal(phoneStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcLastMultiframeFavorite"
                            + BROWSING_STATUS_INFO
                            + IpcManagerConstants.PhoneBrowsingInfoCode.LAST_MULTIFRAME_FAVOURITE
                            + FAV_CONTACT_LIST + favContactList);
            mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_BROWSING_INFORMATION;
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.LAST_MULTIFRAME_FAVOURITE, favContactList);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_LAST_MULTIFRAME_FAVOURITE,
                    BROWSE_INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.LAST_MULTIFRAME_FAVOURITE
                            + " PHONE_SERVICE_IPC_MANAGER_LAST_MULTIFRAME_FAVOURITE Size " + favContactList.size(),
                    "Notification for LAST_MULTIFRAME_FAVOURITE");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for LAST_MULTIFRAME_FAVOURITE");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NILMFF_MIPC_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify IPC to clear browsing.
     */
    private void notifyIpcClearBrowsing() {
        TraceLog.entryLog();
        if (mIpcManager != null) {
            PhoneStatus phoneBrowsingStatus = null;
            if (mIIpcPhoneServiceNotifications != null) {
                phoneBrowsingStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(mDeviceId);
                //Clear mActivePhone if no devices are connected
                mIIpcPhoneServiceNotifications.clearActivePhoneId();
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_PHONE_SERVICE_MANAGER_CALLBACK_NULL);
            }
            phoneBrowsingStatus = resetToDefaultIfInvalidPowerSignal(phoneBrowsingStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcClearBrowsing"
                            + BROWSING_STATUS_INFO
                            + IpcManagerConstants.PhoneBrowsingInfoCode.CLEAR_BROWSING);
            mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_CLEAR_BROWSING;
            List<CallListItem> callDataList = new ArrayList<>();
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneBrowsingStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.CLEAR_BROWSING, callDataList);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_CLEAR_BROWSING,
                    BROWSE_INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.CLEAR_BROWSING,
                    "Notification for PHONE_SERVICE_IPC_MANAGER_CLEAR_BROWSING");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for CLEAR_BROWSING");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NICB_MIPC_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify information not available to IPC.
     * @param deviceId : Device Id
     */
    private void notifyIpcInformationNotAvailable(String deviceId) {
        TraceLog.entryLog();
        if (mIpcManager != null) {
            sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_NO_INFO_DEVICE_ID, "deviceId " + deviceId);
            PhoneStatus phoneBrowsingStatus = null;
            if (mIIpcPhoneServiceNotifications != null && deviceId != null) {
                phoneBrowsingStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(deviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_PHONE_SERVICE_MANAGER_CALLBACK_NULL);
            }
            phoneBrowsingStatus = resetToDefaultIfInvalidPowerSignal(phoneBrowsingStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcInformationNotAvailable infocode : "
                            + IpcManagerConstants.PhoneBrowsingInfoCode.INFORMATION_NOT_AVAILABLE);
            List<CallListItem> callDataList = new ArrayList<>();
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneBrowsingStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.INFORMATION_NOT_AVAILABLE, callDataList);
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MANAGER_INFORMATION_NOT_AVAILABLE,
                    BROWSE_INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.INFORMATION_NOT_AVAILABLE);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPSM_NICB_MIPC_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to reset the power signal to default value if invalid value present
     * @param phoneStatus : PhoneStatus information parameter
     * @return PhoneStatus : PhoneStatus information after reset logic
     */
    private PhoneStatus resetToDefaultIfInvalidPowerSignal(PhoneStatus phoneStatus) {
        TraceLog.entryLog();
        if (phoneStatus != null
                && phoneStatus.getPowerSignal() == PhoneServiceConstants.RETURN_VALUE_NEGATIVE_ONE) {
            //Default value of PowerSignal is set -1 for validation since the getter method always not null
            //But this invalid value might affect the functionality in IpcManagerService or VCPU
            //Therefore resetting it to 0 before sending PhoneStatus to IpcManagerService
            phoneStatus.setPowerSignal(CONSTANT_VALUE_ZERO);
        } else if (phoneStatus == null) {
            phoneStatus = new PhoneStatus();
            phoneStatus.setPowerSignal(CONSTANT_VALUE_ZERO);
        } else {
            //Do nothing
        }
        TraceLog.exitLog();
        return phoneStatus;
    }

    /**
     * @brief Method to notify IPC to show browsing.
     */
    private void notifyIpcShowBrowsing() {
        TraceLog.entryLog();
        if (mIpcManager != null) {
            PhoneStatus phoneStatus = null;
            sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_SHOW_BROWSING_DEVICE_ID,
                    "deviceId " + mDeviceId);
            if (mIIpcPhoneServiceNotifications != null) {
                phoneStatus = mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(mDeviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_SHOW_BROWSING);
            }
            phoneStatus = resetToDefaultIfInvalidPowerSignal(phoneStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcShowBrowsing"
                            + BROWSING_STATUS_INFO
                            + IpcManagerConstants.PhoneBrowsingInfoCode.SHOW_BROWSING);
            mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_SHOW_BROWSING;
            List<CallListItem> callDataList = new ArrayList<>();
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.SHOW_BROWSING, callDataList);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_SHOW_BROWSING,
                    BROWSE_INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.SHOW_BROWSING,
                    "Notification for PHONE_SERVICE_IPC_MANAGER_SHOW_BROWSING");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for SHOW_BROWSING");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.IPC_PSM_NOTIFY_IPC_SHW_BROWSING_IPC_MNGR_OBJECT_REFERENCE_IS_NULL,
                    "PS IpcPhoneServiceManager notifyIpcShowBrowsing mIpcManager is null:",
                    "PS IpcPhoneServiceManager notifyIpcShowBrowsing mIpcManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify IPC to exit browsing.
     */
    private void notifyIpcExitBrowsing() {
        TraceLog.entryLog();
        sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_EXIT_BROWSING_DEVICE_ID,
                "deviceId " + mDeviceId);
        if (mIpcManager != null) {
            PhoneStatus phoneStatus = null;
            if (mIIpcPhoneServiceNotifications != null) {
                phoneStatus = mIIpcPhoneServiceNotifications
                        .getPhoneBrowsingStatus(mDeviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_MANAGER_EXIT_BROWSING_NULL);
            }
            phoneStatus = resetToDefaultIfInvalidPowerSignal(phoneStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyIpcExitBrowsing"
                            + BROWSING_STATUS_INFO
                            + IpcManagerConstants.PhoneBrowsingInfoCode.EXIT_BROWSING);
            mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_EXIT_BROWSING;
            List<CallListItem> callDataList = new ArrayList<>();
            mIpcManager.notifyPhoneBrowsingStatusInformation(phoneStatus, IpcManagerConstants
                    .PhoneBrowsingInfoCode.EXIT_BROWSING, callDataList);
            sLogerInstance.info(PhoneServiceLogIds.PS_IPC_MANAGER_EXIT_BROWSING,
                    BROWSE_INFO_CODE + IpcManagerConstants.PhoneBrowsingInfoCode.EXIT_BROWSING);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Notification for EXIT_BROWSING");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds
                    .IPC_PSM_NOTIFY_IPC_EXIT_BROWSING_IPC_MNGR_OBJECT_REFERENCE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify phone popup in cluster status to Ipc phone service manager handler.
     * @param type : Type of notification
     * @param hashMap : Collection of object contains status
     */
    public void notifyIpcPhonePopupHandler(int type, ConcurrentHashMap<String, Boolean> hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "phone popup in cluster Handler type:"
                    + type + HASHMAP + hashMap.toString());
            sLogerInstance.info(PhoneServiceLogIds.PS_NOTIFY_IPC_PHONE_POPUP_IN_CLUSTER_HANDLER_NOTIFY_TYPE,
                    type, TYPE + type + HASH_MAP + hashMap.toString());
            boolean status;
            if (type == PhoneServiceConstants.IpcManagerHandlerCallback.IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER) {
                status = hashMap.get(PhoneServiceConstants
                        .PhoneServiceHandlerKeyData.IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER);
                if (mIpcManager != null) {
                    //Store request type for keeping track of last notification type to IPCMS
                    mLastIpcRequestType = IPC_REQUEST_TYPE_PHONE_POPUP_SETTING;
                    int result = status ? PhoneServiceConstants.DEFAULT_VALUE_ONE
                            : PhoneServiceConstants.DEFAULT_VALUE_ZERO;
                    mIpcManager.notifyPhonePopupSetting(result);
                    sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_NOTIFY_IPC_PHONE_POPUP_DISPLAY_IN_CLUSTER,
                            status);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            LOG_PHONE_POPUP_IN_CLUSTER  + status);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds
                            .PS_IPC_PSM_NOTIFY_PHONE_POPUP_DISPLAY_IN_CLUSTER_IPC_MANAGER_NULL);
                }
            }

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_IPC_PHONE_POPUP_IN_CLUSTER_HANDLER_NOTIFY_TYPE_HASHMAP_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, HASHMAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the Phone Browsing status is absent or present
     * @return boolean PROXY_PHONE_BROWSING_ENABLE is true/ false
     */
    public boolean isPhoneBrowsingEnabled() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_IS_PHONE_BROWSING_ENABLED,
                "Phone Browsing Enable Proxi status " + mIsPhoneBrowsingEnabled);
        TraceLog.exitLog();
        return mIsPhoneBrowsingEnabled;
    }

    /**
     * @brief Method to get the contact name
     * @param callData : represents the call Data
     * @return String : returns the contact name.
     */
    private String getDeviceName(CallData callData) {
        TraceLog.entryLog();
        String contactName = mIIpcPhoneServiceNotifications.getContactNameForNumber(callData);
        sLogerInstance.info(PhoneServiceLogIds.IPC_MANAGER_SERVICE_GET_CONTACT_NAME,
                "contactName : " + contactName);
        if (contactName != null && contactName.isEmpty()) {
            contactName = callData.getCallNumber();
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contactName" + contactName);
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_IPC_PSM_GET_DEVICE_NAME, contactName, Log.INFO);
        TraceLog.exitLog();
        return contactName;
    }

    /**
     * @brief Method to set the system state.
     * @param eSystemState : system state
     */
    public  void setSystemState(ESystemState eSystemState) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds
                .PS_IPC_PSM_SET_SYSTEM_STATE, eSystemState.toString());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setSystemState"
                + eSystemState);
        mSystemState = eSystemState;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether the transmission already present in queue
     * @param deviceId : Represents the deviceId
     * @param type Type of transmission data
     * @return boolean : Whether the transmission already in queue
     */
    private boolean isPresentInPendingQueue(String deviceId, int type) {
        TraceLog.entryLog();
        boolean isPresent = false;
        for (Map.Entry<String, Map<Integer, List<CallListItem>>> entry :
                mPendingRequestQueue.entrySet()) {
            if (deviceId.equals(entry.getKey()) && entry.getValue().containsKey(type)) {
                isPresent = true;
                break;
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Present in pending queue status "
                + isPresent);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_IPCMS_IS_PRESENT_IN_PENDING_QUEUE, isPresent);
        TraceLog.exitLog();
        return isPresent;
    }

    /**
     * @brief Method to add transmission to queue
     * @param deviceId : Represents the deviceId
     * @param type Type of transmission data
     * @param entry List of CallListItem
     */
    private void addToPendingQueueIfNew(String deviceId, int type, List<CallListItem> entry) {
        TraceLog.entryLog();
        boolean isPresent = isPresentInPendingQueue(deviceId, type);
        if (entry != null && !entry.isEmpty()) {
            if (!isPresent) {
                if (mPendingRequestQueue.containsKey(deviceId)) {
                    mPendingRequestQueue.get(deviceId).put(type, entry);
                } else {
                    Map<Integer, List<CallListItem>> itemMap = new ConcurrentHashMap<>();
                    itemMap.put(type, entry);
                    mPendingRequestQueue.put(deviceId, itemMap);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "addToPendingQueueIfNew" + " Already present in pending queue - Not Added");
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_IPCMS_ADDED_TO_PENDING_QUEUE, isPresent);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "addToPendingQueueIfNew" + " Call list empty - Not Added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add remove entry from queue
     * @param deviceId : Represents the deviceId
     * @param type Type of transmission data
     */
    private void removeFromPendingQueueIfPresent(String deviceId, int type) {
        TraceLog.entryLog();
        boolean isPresent = isPresentInPendingQueue(deviceId, type);
        if (isPresent) {
            if (mPendingRequestQueue.get(deviceId).size() > CONSTANT_VALUE_ONE) {
                mPendingRequestQueue.get(deviceId).remove(type);
            } else {
                mPendingRequestQueue.remove(deviceId);
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_IPCMS_REMOVED_FROM_PENDING_QUEUE, isPresent);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "removeFromPendingQueueIfPresent" + " Item not present in queue");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add remove entry from queue
     * @param deviceId : Represents the deviceId
     * @return Map : Next entry to send
     */
    private Map<String, Map<Integer, List<CallListItem>>> nextEntryFromPendingQueue(String deviceId) {
        TraceLog.entryLog();
        Map<String, Map<Integer, List<CallListItem>>> entryMap = null;
        if (mPendingRequestQueue.containsKey(deviceId)) {
            entryMap = new ConcurrentHashMap<>();
            Map<Integer, List<CallListItem>> list = new ConcurrentHashMap<>();
            Map.Entry<Integer, List<CallListItem>> listEntry
                    = mPendingRequestQueue.get(deviceId).entrySet().iterator().next();
            list.put(listEntry.getKey(), listEntry.getValue());
            entryMap.put(deviceId, list);
        } else if (!mPendingRequestQueue.isEmpty()) {
            entryMap = new ConcurrentHashMap<>();
            Map.Entry<String, Map<Integer, List<CallListItem>>> entry
                    = mPendingRequestQueue.entrySet().iterator().next();
            Map<Integer, List<CallListItem>> list = new ConcurrentHashMap<>();
            Map.Entry<Integer, List<CallListItem>> listEntry
                    = entry.getValue().entrySet().iterator().next();
            list.put(listEntry.getKey(), listEntry.getValue());
            entryMap.put(entry.getKey(), list);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "nextEntryFromPendingQueue" + " Queue is empty");
        }
        TraceLog.exitLog();
        return entryMap;
    }

    /**
     * @brief Method to check whether the PhoneStatus information is same
     * @param phoneStatus : PhoneStatus information
     * @param deviceId : deviceId of the connected / details changed device
     * @return boolean : whether PhoneStatus information repeated or not
     */
    private boolean isPhoneStatusInformationRepeated(PhoneStatus phoneStatus, String deviceId) {
        TraceLog.entryLog();
        boolean isPhoneStatusInformationRepeated = false;
        if (mIpcLastPhoneStatusInformation != null && mIpcLastPhoneDeviceId != null) {
            if (phoneStatus.getBatteryLevel() != mIpcLastPhoneStatusInformation.getBatteryLevel()
                    || phoneStatus.getPowerSignal() != mIpcLastPhoneStatusInformation.getPowerSignal()
                    || phoneStatus.getConnectedPhoneId() != mIpcLastPhoneStatusInformation.getConnectedPhoneId()
                    || phoneStatus.getFavourite() != mIpcLastPhoneStatusInformation.getFavourite()
                    || !mIpcLastPhoneDeviceId.equalsIgnoreCase(deviceId)) {
                isPhoneStatusInformationRepeated = false;
            } else {
                isPhoneStatusInformationRepeated = true;
            }
        } else {
            //Do nothing
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ISREPEAT_PHONE_STATUS_INFORMATION_RETURN,
                isPhoneStatusInformationRepeated);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PHONE_SERVICE_ISREPEAT_PHONE_STATUS_INFORMATION_RETURN "
                        + isPhoneStatusInformationRepeated);
        TraceLog.exitLog();
        return isPhoneStatusInformationRepeated;
    }

    /**
     * @brief Method to update dialing state if Phone Repetition is present.
     * @param callList : list of dialing calls
     */
    public void notifyIpcDialState(List<CallData> callList) {
        TraceLog.entryLog();
        if (callList != null && !callList.isEmpty()
                && isPhoneRepetition()) {
            sLogerInstance.info(PhoneServiceLogIds.IPC_PSM_CHECK_AND_UPDATE_DIAL_STATE);
            checkActiveCallAndNotifyExitBrowsing(callList);
        }
        TraceLog.exitLog();
    }
}
