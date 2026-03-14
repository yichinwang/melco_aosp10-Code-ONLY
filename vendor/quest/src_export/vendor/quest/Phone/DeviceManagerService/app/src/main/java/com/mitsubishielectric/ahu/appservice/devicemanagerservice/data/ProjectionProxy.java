/**
 * @file        ProjectionProxy.java
 * @brief       This file handles the projection sequence.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.GlobalConstants.SEMI_COLON;

import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DmConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.HeadUnitTopActivityListener;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IConnectionServiceManagerCallbacks;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IStartOobPairingCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;


/**
 * @brief This file handles the projection sequence.
 */
public class ProjectionProxy implements HeadUnitTopActivityListener.ITopActivityStatusListener {

    /**
     * Constant for repeating literal 'connectionManagerId = ['.
     */
    private static final String PP_CONN_MGR_ID =  "connectionManagerId = [";

    /**
     * Constant for repeating literal 'deviceData is null'.
     */
    private static final String PP_DEVICE_DATA_IS_NULL =  "deviceData is null";

    /**
     * Constant for repeating literal 'capabilities = ['.
     */
    private static final String PP_CAPABILITIES =  "capabilities = [";

    /**
     * Constant for repeating literal 'deviceInfo is null'.
     */
    private static final String PP_DEV_INFO_IS_NULL =  "deviceInfo is null";

    /**
     * Constant for repeating literal 'mConnectionManager is null'.
     */
    private static final String PP_CONN_MGR_IS_NULL = "mConnectionManager is null";

    /**
     * Constant for repeating literal 'No active projections'.
     */
    private static final String PP_NO_ACT_PROJECTIONS = "No active projections";

    /**
     * Constant for repeating literal 'deviceId = ['.
     */
    private static final String PP_DEVICE_ID = "deviceId = [";

    /**
     * Constant for repeating literal 'profile = ['.
     */
    private static final String PP_PROFILE = "profile = [";

    /**
     * Constant for repeating literal 'DeviceData null'.
     */
    private static final String PP_DEVICE_DATA_NULL = "DeviceData null";

    /**
     * Constant for repeating literal 'Device have only IPod '.
     */
    private static final String PP_DEVICE_ONLY_IPOD = "Device have only IPod ";

    /**
     * Constant for repeating literal 'No Receivers found'.
     */
    private static final String PP_NO_RECEIVER_FOUND = "No Receivers found";

    /**
     * Constant for repeating literal 'Stopping projectin for device - '.
     */
    private static final String PP_STOP_PROJ_DEVICE = "Stopping projectin for device - ";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Saves the Context.
     */
    private Context mContext = null;


    /**
     * Event Producer object
     */
    private EventProducer mEventProducer;

    /**
     * Instance of ConnectionManager.
     */
    private ConnectionManager mConnectionManager;

    /**
     * Instance of DmConnectionManager.
     */
    private DmConnectionManager mDmConnectionManager;

    /**
     * Instance of HeadUnitTopActivityListener.
     */
    private HeadUnitTopActivityListener mHeadUnitTopActivityListener;

    /**
     * Instance of IConnectionServiceManagerCallbacks
     */
    private IConnectionServiceManagerCallbacks mConnectionServiceManagerCallbacks;


    /**
     *  DeviceDataMap(Extended HashMap) instance of paired device list
     */
    private DeviceDataMap mPairedDeviceListMap;

    /**
     * Variable used to denote the show mirror HMI status.
     */
    private boolean mIsDmmHmiNeedToShow = false;

    /**
     * Stores user clicked projection details
     */
    private UserClickProjection mUserRequestedProjection = null;

    /**
     * Stores the Connection manager id of last projection active device
     */
    private int mLastActiveProjectionDevice = DeviceServiceConstants.INDEX_MINUS_TWO;

    /**
     * Variable used to hide CARLIFE screen when call status changes
     */
    private boolean mCarLifeScreenHideStatus = false;

    /**
     * Stores the last active projection device and its capability
     */
    private ConcurrentHashMap<Integer, String> mLastActiveProjectionMap = new ConcurrentHashMap<>();

    /**
     * Used for checking if any device is waiting #forceCapUpdate to continue LastMode sequence
     */
    private int mLastModeWaitingDevice = -1;

    /**
     * Instance to keep IStartOobPairingCallback
     */
    private IStartOobPairingCallback mStartOobPairingCallback;

    /**
     * @brief Constructor performs initialisation and registers intent filter.
     * @param context : Service context.
     */
    public ProjectionProxy(Context context, EventProducer eventProducer,
                           DeviceDataMap pairedDeviceDataMap,
                           IConnectionServiceManagerCallbacks connectionServiceManagerCallbacks) {
        mPairedDeviceListMap = pairedDeviceDataMap;
        mContext = context;
        mEventProducer = eventProducer;
        mHeadUnitTopActivityListener = HeadUnitTopActivityListener.getsInstance();
        mHeadUnitTopActivityListener.init(mContext, this);
        mConnectionServiceManagerCallbacks = connectionServiceManagerCallbacks;
    }

    /**
     * @brief Method used to initilize connection manager.
     * @param connectionManager : Instance of Connection manager.
     */
    public void initialize(ConnectionManager connectionManager) {
        mDmConnectionManager = new DmConnectionManager(mContext);
        mConnectionManager = connectionManager;
    }

    /**
     * @brief Set mLastModeWaitingDevice
     * @param deviceId : Device ID
     */
    public void setLastModeWaitingDevice(int deviceId) {
        sLogUtility.info(DeviceManagerServiceLogIds.PP_SET_LAST_MODE_WAITING_DEVICE, deviceId);
        mLastModeWaitingDevice = deviceId;
    }

    /**
     * @brief Get mLastModeWaitingDevice
     * @return int : mLastModeWaitingDevice
     */
    public int getLastModeWaitingDevice() {
        sLogUtility.info(DeviceManagerServiceLogIds.PP_GET_LAST_MODE_WAITING_DEVICE, mLastModeWaitingDevice);
        return mLastModeWaitingDevice;
    }

    /**
     * @brief Method to connect projection profiles.
     * @param deviceData : Instance of DeviceData.
     * @param profileType : Profile type.
     * @param connectionStatus : Status of connection
     * @param projectionRequestType : Request type selected
     */
    public void addProjectionToQueue(DeviceData deviceData, int profileType, int connectionStatus,
                                      String projectionRequestType, boolean isLastModeRequest,
                                      String lastActiveCapability) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    PP_CONN_MGR_ID + deviceData.getConnectionManagerDevId()
                            + "], profileType = [" + profileType + "], connectionStatus = [" + connectionStatus
                            + "], projectionRequestType = [" + projectionRequestType
                            + "], isLastModeRequest = [" + isLastModeRequest
                            + "], lastActiveCapability = [" + lastActiveCapability + "]");
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_ADD_PROJECTION_TO_QUEUE,
                    new Integer[]{
                        deviceData.getConnectionManagerDevId(),
                        profileType,
                        connectionStatus,
                        isLastModeRequest ? 1 : 0});
        }

        if (mConnectionServiceManagerCallbacks.isSystemSleepOrStandby()) {
            // Projection requests blocked while system in SLEEP/STANDBY state.
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection request blocked while system in "
                    + "SLEEP/STANDBY state");
            if (deviceData != null) {
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CPM_ADD_PROJECTION_TO_QUEUE_PROJECTION_BLOCKED_WHILE_SYSTEM_SLEEP_STANDBY,
                        deviceData.getConnectionManagerDevId());
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_CONN_MGR_ID
                        + deviceData.getConnectionManagerDevId() + "]");
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_DEVICE_DATA_IS_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds.PP_APTQ_DEVICE_DATA_NULL);
            }
        } else {
            // Projection requests handled while system not in SLEEP/STANDBY state.
            if (deviceData != null) {
                String profileName = DeviceUtility.getProfileTypeId(profileType);
                List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
                if (supportingProfiles.contains(profileType)) {
                    mConnectionServiceManagerCallbacks.addConnectionRequestToQueue(
                            deviceData.getDeviceId(),
                            profileName, connectionStatus,
                            false,
                            projectionRequestType,
                            false,
                            isLastModeRequest,
                            lastActiveCapability);
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_DEVICE_DATA_IS_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds.PP_APTQ_CPM_DEVICE_DATA_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to check any user requested projection is pending
     *         during projection auto connection.
     */
    public void checkPendingUserProjectionRequests() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  "checking pending user projections");
        if (mUserRequestedProjection != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "user requested projection list pending"
                    + mUserRequestedProjection.getDeviceData());
            if (mUserRequestedProjection.getDeviceData() != null) {
                sLogUtility.info(
                        DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_CHECK_PENDING_USER_PROJECTION_REQUEST,
                        mUserRequestedProjection.getDeviceData().getConnectionManagerDevId());
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mUserRequestedProjection.getDeviceData() is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.PP_CPURR_MUSER_RQSTD_PRJCTN_GET_DEVICE_DATA_NULL);
            }
            requestProjectionByUser();
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mUserRequestedProjection is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.PP_CPURR_MUSER_RQSTD_PRJCTN_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method used to check and request projection for Mtp/Ipod devices.
     * @param connectionManagerId : device id.
     * @param capabilities : device capabilities.
     */
    private void checkForIpodAndMtpCapabilities(int connectionManagerId, Set<String> capabilities) {
        TraceLog.entryLog();
        if (mConnectionManager != null && capabilities != null && !capabilities.isEmpty()) {
            if (capabilities.size() == 1 && capabilities.contains(DeviceServiceConstants
                    .Capability.IPOD)) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ipod cap found. "
                        + "requesting projection for ipod");
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_FOUND_IPOD_CAPABILITY, "Ipod"
                        + " cap found requesting projection for Ipod");
                mConnectionManager.requestProjectionForIpod(connectionManagerId);
            } else if (capabilities.contains(DeviceServiceConstants.Capability.MTP)
                    && !capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)
                    && !capabilities.contains(DeviceServiceConstants.Capability.CARLIFE)) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mtp cap found. "
                        + "requesting projection for mtp");
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_FOUND_MTP_CAPABILITY, "MTP "
                        + "cap found requesting projection for MTP");
                mConnectionManager.requestProjectionForMtp(connectionManagerId);
            } else {
                //do nothing.
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Checks for new device in CMS list and simulate changedDeviceStatus to add it.
     */
    public void checkForNewDevicesFromCms(List<DeviceInformation> deviceInformationList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceInformationList = ["
                + deviceInformationList + "]");
        if (mConnectionManager != null && deviceInformationList != null
                && !deviceInformationList.isEmpty()) {
            DeviceInformation deviceInfo = deviceInformationList.get(
                    DeviceServiceConstants.ARRAY_FIRST_INDEX);
            if (deviceInfo != null) {
                int connectionManagerId = deviceInfo.getId();
                DeviceData deviceData = mPairedDeviceListMap.getDeviceDataFromConnMgrDevId(connectionManagerId);
                if (deviceData == null) {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "changedDeviceStatus called from "
                            + "DeviceManagerService");
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_CALL_CHANGED_STATUS,
                            "changedDeviceStatus called from DeviceManagerService");
                    mConnectionManager.changedDeviceStatus(connectionManagerId, 1,
                            deviceInfo);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectionManagerId = "
                            + connectionManagerId + " already found in DB");
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_CONNECTION_MANAGER_ID,
                            connectionManagerId);

                    Set<String> capabilities = deviceInfo.getCapabilities();
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_CAPABILITIES + capabilities + "]");
                    checkForIpodAndMtpCapabilities(connectionManagerId, capabilities);
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_DEV_INFO_IS_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_DEVICE_INFO,
                        "Device Information is null");
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_CONN_MGR_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_CONNECTION_MANAGER_IS_NULL,
                    PP_CONN_MGR_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Checks if capabilities contains wired projection capability
     * @param capabilities : Set of active capabilities
     */
    public boolean containsWiredCapability(Set<String> capabilities) {
        TraceLog.entryLog();
        boolean containsWiredCapability = false;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_CAPABILITIES + capabilities
                + "]");
        if (capabilities != null) {
            containsWiredCapability =
                    capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)
                            || capabilities.contains(DeviceServiceConstants.Capability.CARPLAY)
                            || capabilities.contains(DeviceServiceConstants.Capability.CARLIFE);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "capabilities is null");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "containsWirelessCapability = ["
                + containsWiredCapability + "]");
        TraceLog.exitLog();
        return containsWiredCapability;
    }

    /**
     * @brief Checks if capabilities contains wireless projection capability
     * @param capabilities : Set of active capabilities
     */
    public boolean containsWirelessCapability(Set<String> capabilities) {
        TraceLog.entryLog();
        boolean containsWirelessCapability = false;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_CAPABILITIES + capabilities
                + "]");
        if (capabilities != null) {
            containsWirelessCapability =
                    capabilities.contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)
                            || capabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)
                            || capabilities.contains(DeviceServiceConstants.Capability.WIFI_CARLIFE);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "capabilities is null");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "containsWirelessCapability = ["
                + containsWirelessCapability + "]");
        TraceLog.exitLog();
        return containsWirelessCapability;
    }

    /**
     * @brief Method to show or hide projection screen
     * @return int : Active projection profile.
     */
    public int getActiveProjectionProfile() {
        TraceLog.entryLog();
        int projectionProfile = DeviceConstants.FUNCTION_INVALID;
        if (mConnectionManager != null) {
            List<DeviceInformation> activeProjectionList = mConnectionManager.getActiveProjectionList();
            if (activeProjectionList != null && activeProjectionList
                    .size() >= DeviceServiceConstants.CONST_MIN_ACTIVE_PROJECTION_COUNT) {
                for (DeviceInformation deviceInformation : activeProjectionList) {
                    if (deviceInformation != null) {
                        Set<String> activeCapabilities = deviceInformation.getActiveCapabilities();
                        if (activeCapabilities != null
                                && (activeCapabilities
                                .contains(DeviceConstants.Capability.ANDROID_AUTO) || (activeCapabilities
                                .contains(DeviceConstants.Capability.WIFI_ANDROIDAUTO)))) {
                            projectionProfile = DeviceConstants.PROFILE_ANDROID_AUTO;
                        } else if (activeCapabilities != null
                                && (activeCapabilities
                                .contains(DeviceConstants.Capability.WIFI_CARPLAY) || (activeCapabilities
                                .contains(DeviceConstants.Capability.CARPLAY)))) {
                            projectionProfile = DeviceConstants.PROFILE_CAR_PLAY;
                        } else if (activeCapabilities != null
                                && (activeCapabilities
                                .contains(DeviceConstants.Capability.CARLIFE))) {
                            projectionProfile = DeviceConstants.PROFILE_CAR_LIFE;
                        } else {
                            //do nothing.
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_NO_ACT_PROJECTIONS);
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getActiveProjectionProfile :"
                + projectionProfile);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_GET_ACTIVE_PROJ_PROFILE, projectionProfile);
        TraceLog.exitLog();
        return projectionProfile;
    }

    /**
     * @brief Method returns enabled projection profile from device
     * @param deviceId : DeviceID of device
     * @return Enabled Projection Profile
     */
    public int getEnabledProjectionProfileFromDevice(String deviceId) {
        TraceLog.entryLog();
        int profile = DeviceServiceConstants.INVALID_OPERATION;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_DEVICE_ID + deviceId + "]");
        if (deviceId != null && mPairedDeviceListMap.getDeviceData(deviceId) != null) {
            DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
            sLogUtility.info(DeviceManagerServiceLogIds.PP_EP_DEVICE_DATA, deviceData.toString());
            HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
            if (profileEnableStatus != null) {
                if (profileEnableStatus.get(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                    profile = DeviceConstants.PROFILE_ANDROID_AUTO;
                } else if (profileEnableStatus.get(DeviceConstants.PROFILE_CAR_PLAY)) {
                    profile = DeviceConstants.PROFILE_CAR_PLAY;
                } else if (profileEnableStatus.get(DeviceConstants.PROFILE_CAR_LIFE)) {
                    profile = DeviceConstants.PROFILE_CAR_LIFE;
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "no enabled projection profile");
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "profileEnableStatus is null");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceId or deviceData is null");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_PROFILE + profile + "]");
        TraceLog.exitLog();
        return profile;
    }

    /**
     * @brief Method used to get projection active device list
     * @param profile : Profile type
     * @return : List&lt;DeviceData&gt; : List of active devices.
     */
    public List<DeviceData> getProjectionConnectedDeviceList(int profile) {
        List<DeviceData> list = new ArrayList<>();
        List<DeviceInformation> deviceList = null;
        if (mConnectionManager != null) {
            switch (profile) {
                case DeviceConstants.PROFILE_ANDROID_AUTO:
                    deviceList = mConnectionManager.getAaConnectedDeviceList();
                    break;
                case DeviceConstants.PROFILE_CAR_LIFE:
                    deviceList = mConnectionManager.getClConnectedDeviceList();
                    break;
                case DeviceConstants.PROFILE_CAR_PLAY:
                    deviceList = mConnectionManager.getCpConnectedDeviceList();
                    break;
                default:
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profile invalid");
                    break;
            }
            if (deviceList != null) {
                for (DeviceInformation deviceInformation : deviceList) {
                    for (DeviceData deviceData : mPairedDeviceListMap.values()) {
                        if (deviceData.getConnectionManagerDevId() == deviceInformation.getId()) {
                            list.add(deviceData);
                        }
                    }
                }
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, PP_CONN_MGR_IS_NULL);
        }
        return list;
    }

    /**
     * @brief Returns operation for stopping projection if projection is active
     * @param deviceData : Instance of {@link DeviceData}
     * @return Operation for projection
     */
    public int getProjectionStopOperation(DeviceData deviceData) {
        TraceLog.entryLog();
        int operation = DeviceServiceConstants.INVALID_OPERATION;
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData.id = ["
                    + deviceData.getDeviceId() + "]");
            int projectionProfile = DeviceServiceConstants.INVALID_OPERATION;

            int activeProjection = getActiveProjectionProfile();
            sLogUtility.info(DeviceManagerServiceLogIds.PP_GET_ACTIVE_PRJN, activeProjection);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getProjectionStopOperation "
                    + "activeProjection = [" + activeProjection + "]");

            if (activeProjection == DeviceConstants.PROFILE_CAR_PLAY) {
                projectionProfile = DeviceConstants.PROFILE_CAR_PLAY;
            } else if (activeProjection == DeviceConstants.PROFILE_ANDROID_AUTO) {
                projectionProfile = DeviceConstants.PROFILE_ANDROID_AUTO;
            } else if (activeProjection == DeviceConstants.PROFILE_CAR_LIFE) {
                //CACDF-73850 : Stop CL projection if CL supported device deleted.
                projectionProfile = DeviceConstants.PROFILE_CAR_LIFE;
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "device do not support projection");
            }

            if (projectionProfile != DeviceServiceConstants.INVALID_OPERATION) {
                operation = getProjectionOperation(deviceData.getConnectionManagerDevId(),
                        projectionProfile);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "invalid profile = "
                        + projectionProfile);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData or "
                    + "deviceData.getSupportingProfiles is null");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "operation = ["
                + operation + "]");
        TraceLog.exitLog();
        return operation;
    }

    /**
     * @brief Returns operation for based on given projection
     * @param connectionManagerId : Connection manager Id
     * @param projectionProfile : Profile for projection
     * @return
     */
    public int getProjectionOperation(int connectionManagerId, int projectionProfile) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_CONN_MGR_ID
                + connectionManagerId + "], projectionProfile = [" + projectionProfile + "]");
        int operation = DeviceServiceConstants.INVALID_OPERATION;
        if (mConnectionManager != null) {
            DeviceInformation deviceInformation = mConnectionManager.getDeviceInfo(
                    connectionManagerId);
            if (deviceInformation != null) {
                switch (projectionProfile) {
                    case DeviceConstants.PROFILE_ANDROID_AUTO:
                        int wiredAaCapabilityState = deviceInformation.getCapabilityState(
                                DeviceServiceConstants.Capability.ANDROID_AUTO);
                        int wirelessAaCapabilityState = deviceInformation.getCapabilityState(
                                DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO);
                        if (mConnectionManager.getProfileConnectionStatus(wiredAaCapabilityState)
                                == DeviceConstants.ConnectionState.CONNECTED) {
                            operation = DeviceServiceConstants.RequestAction.EV_STOP_ANDROID_AUTO_FORCE;
                        } else if (mConnectionManager.getProfileConnectionStatus(wirelessAaCapabilityState)
                                == DeviceConstants.ConnectionState.CONNECTED) {
                            operation = DeviceServiceConstants.RequestAction.EV_STOP_WIFI_ANDROID_AUTO_FORCE;
                        } else {
                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                    "device not connected");
                        }
                        break;

                    case DeviceConstants.PROFILE_CAR_PLAY:
                        int wiredCpCapabilityState = deviceInformation.getCapabilityState(
                                DeviceServiceConstants.Capability.CARPLAY);
                        int wirelessCpCapabilityState = deviceInformation.getCapabilityState(
                                DeviceServiceConstants.Capability.WIFI_CARPLAY);
                        if (mConnectionManager.getProfileConnectionStatus(wiredCpCapabilityState)
                                == DeviceConstants.ConnectionState.CONNECTED) {
                            operation = DeviceServiceConstants.RequestAction.EV_STOP_CARPLAY_FORCE;
                        } else if (mConnectionManager.getProfileConnectionStatus(wirelessCpCapabilityState)
                                == DeviceConstants.ConnectionState.CONNECTED) {
                            operation = DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARPLAY_FORCE;
                        } else {
                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                    "device not connected");
                        }
                        break;

                    case DeviceConstants.PROFILE_CAR_LIFE:
                        //CACDF-73850 : Stop CL projection if CL supported device deleted.
                        int clCapabilityState = deviceInformation.getCapabilityState(
                                DeviceServiceConstants.Capability.CARLIFE);
                        if (mConnectionManager.getProfileConnectionStatus(clCapabilityState)
                                == DeviceConstants.ConnectionState.CONNECTED) {
                            operation = DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE;
                        } else {
                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                    "device not connected");
                        }
                        break;

                    default:
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Invalid profile = "
                                + projectionProfile);
                        break;
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_DEV_INFO_IS_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_CONN_MGR_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_GET_PROJECTION_OPERATION_CONN_MGR_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "operation = [" + operation + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.PP_GET_PRJN_OPRTN, operation);
        TraceLog.exitLog();
        return operation;
    }

    /**
     * @brief Method used to get projection profile type.
     * @param profile : Supporting profile.
     * @return int : Profile type.
     */
    public int getProjectionProfileType(int profile) {
        TraceLog.entryLog();
        int profileType = DeviceConstants.DEFAULT_PROFILE_TYPE;
        switch (profile) {
            case DeviceConstants.PROFILE_CAR_PLAY:
                profileType = DeviceConstants.PROFILE_CAR_PLAY;
                break;
            case DeviceConstants.PROFILE_ANDROID_AUTO:
                profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
                break;
            case DeviceConstants.PROFILE_CAR_LIFE:
                profileType = DeviceConstants.PROFILE_CAR_LIFE;
                break;
            default:
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Unhandled profile type");
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_ON_PROJECTION_PROFILE_TYPE_INVALID_PROFILE,
                        "unhandledProfile", "Unhandled profile type");
                break;
        }
        TraceLog.exitLog();
        return profileType;
    }

    /**
     * @brief Method used to get the show mirror HMI status.
     * @return boolean : Status for the same.
     */
    public boolean getDmmShowStatus() {
        TraceLog.entryLog();
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "getDmmShowStatus "
                + mIsDmmHmiNeedToShow);
        sLogUtility.info(DeviceManagerServiceLogIds.CM_GET_DMM_SHOW_STATUS, mIsDmmHmiNeedToShow);
        TraceLog.exitLog();
        return mIsDmmHmiNeedToShow;
    }

    /**
     * @brief : Method to check if any projection is active or not
     * @return : true if projection active
     */
    public boolean isAnyProjectionActive() {
        boolean isProjectionActive = false;
        if (mConnectionManager != null) {
            isProjectionActive = !mConnectionManager.getActiveProjectionList().isEmpty();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isAnyProjectionActive - " + isProjectionActive);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_IS_ANY_PROJECTION_ACTIVE, isProjectionActive);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_CONN_MGR_IS_NULL);
        }
        return isProjectionActive;
    }

    /**
     * @brief : Method to check is any projection active
     * @param mapLastActiveDevice : lastactive as map
     * @return true if projection was active else false
     */
    public boolean isAnyProjectionActive(Map<String, Object> mapLastActiveDevice) {
        return (((int) mapLastActiveDevice
                .get(DeviceServiceConstants.COLUMN_PROFILE)
                == DeviceConstants.PROFILE_ANDROID_AUTO
                || (int) mapLastActiveDevice.get(DeviceServiceConstants.COLUMN_PROFILE)
                == DeviceConstants.PROFILE_CAR_PLAY
                || (int) mapLastActiveDevice.get(DeviceServiceConstants.COLUMN_PROFILE)
                == DeviceConstants.PROFILE_CAR_LIFE)
                && (int) mapLastActiveDevice.get(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE)
                == DeviceConstants.ConnectionState.CONNECTED);
    }

    /**
     * @brief Method for check Projection is Active or not.
     * @param deviceId : Device Mac address.
     * @return boolean : If Projection connection status is Active it will return true
     *                   otherwise false.
     * @throws RemoteException : throws RemoteException
     */
    public boolean isProjectionActive(String deviceId) {
        TraceLog.entryLog();
        boolean isProjectionActive = false;
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_IS_PROJECTION_ACTIVE_DEVICE, deviceId);
        if (mConnectionManager != null) {
            isProjectionActive = mConnectionManager.isProjectionActive(deviceId);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_CONN_MGR_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_IS_PROJECTION_ACTIVE_CONN_MGR_IS_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isProjectionActive = [" + isProjectionActive + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_IS_PROJECTION_ACTIVE, isProjectionActive);
        TraceLog.exitLog();
        return isProjectionActive;
    }

    /**
     * @brief Checks if any projection profile is enabled
     * @param deviceData : Instance of {@link DeviceData}
     * @return true if projection is enabled
     */
    public boolean isProjectionEnabled(DeviceData deviceData) {
        boolean isProjectionEnabled = false;
        if (deviceData != null) {
            HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profileEnableStatus = ["
                    + profileEnableStatus + "]");
            if (profileEnableStatus.get(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                isProjectionEnabled = true;
            } else if (profileEnableStatus.get(DeviceConstants.PROFILE_CAR_PLAY)) {
                isProjectionEnabled = true;
            } else if (profileEnableStatus.get(DeviceConstants.PROFILE_CAR_LIFE)) {
                isProjectionEnabled = true;
            } else {
                //do nothing.
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, PP_DEVICE_DATA_IS_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isProjectionEnabled = ["
                + isProjectionEnabled + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_PROJECTION_ENABLED, isProjectionEnabled + "");
        return isProjectionEnabled;
    }

    /**
     * @brief : Method to find is projection profile or not
     * @param profile : profile id
     * @return true if projection profile else false
     */
    public boolean isProjectionProfile(int profile) {
        return profile
                == DeviceConstants.PROFILE_ANDROID_AUTO
                || profile
                == DeviceConstants.PROFILE_CAR_PLAY;
    }

    /**
     * @brief Checks if projection request is ongoing for device
     * @param connectionManagerId : Connection manager of device
     * @return true if projection request is ongoing for device
     */
    public boolean isProjectionRequestOngoing(int connectionManagerId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectionManagerDevId = ["
                + connectionManagerId + "]");
        boolean isProjectionRequestOngoing = false;
        if (mConnectionManager != null) {
            isProjectionRequestOngoing = mConnectionManager.isProjectionRequestOngoing(
                    connectionManagerId);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, PP_CONN_MGR_IS_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_CHECK_IS_PROJECTION_REQUEST_ONGOING,
                "connectionManagerId : " + connectionManagerId + "status :" + isProjectionRequestOngoing);
        TraceLog.exitLog();
        return isProjectionRequestOngoing;
    }

    /**
     * @brief Method used to get if projection request ongoing or not.
     * @param deviceId : Device id
     * @return boolean : Returns true if projection request ongoing else false
     */
    public boolean isProjectionRequestOngoingForDevice(String deviceId) {
        TraceLog.entryLog();
        boolean projectionStatus = false;
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_PROJECTION_REQUEST_ONGOING_DEVICEID, deviceId);
        DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
        if (deviceData != null) {
            int connMngrId = deviceData.getConnectionManagerDevId();
            projectionStatus = isProjectionRequestOngoing(connMngrId);
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_PROJECTION_REQUEST_ONGOING_STATUS, projectionStatus);
        TraceLog.exitLog();
        return projectionStatus;
    }

    /**
     * @brief Method used to get if projection ongoing or active on any device..
     * @return boolean : Returns true if projection request ongoing or active else false
     */
    public boolean isProjectionActiveOrRequestOngoingForAnyDevice() {
        TraceLog.entryLog();
        boolean projectionStatus = false;
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_PROJECTION_REQUEST_ONGOING_FOR_ANY_DEVICE);
        if (mPairedDeviceListMap != null) {
            if (mConnectionManager != null
                    && mConnectionManager.isAnyProjectionRequestOngoing()
                    && !isOngoingProjectionRequestCarlife()) {
                projectionStatus = true;
            } else if (isAnyProjectionActive() && !isActiveProjectionCarlife()) {
                projectionStatus = true;
            } else {
                //Do nothing
            }
        } else {
            //Do nothing
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_PROJECTION_REQUEST_ONGOING_FOR_ANY_DEVICE_STATUS, projectionStatus);
        TraceLog.exitLog();
        return projectionStatus;
    }

    /**
     * @brief Method used to get is conMgrId present in carlife connected device list.
     * @return boolean : Returns whether conMgr present
     */
    public boolean isActiveProjectionCarlife() {
        TraceLog.entryLog();
        boolean isActiveProfileCarlife = false;
        if (mConnectionManager != null) {
            int activeProfile = mConnectionManager.getActiveProjectionProfile();
            if (activeProfile == DeviceConstants.PROFILE_CAR_LIFE) {
                isActiveProfileCarlife = true;
            } else {
                //Do nothing
            }
        } else {
            //Do nothing
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROJECTION_ACTIVE_CAR_LIFE, isActiveProfileCarlife);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "isActiveProfileCarlife " + isActiveProfileCarlife);
        TraceLog.exitLog();
        return isActiveProfileCarlife;
    }

    /**
     * @brief Method used to get is ongoing projection request carlife.
     * @return boolean : Returns whether carlife or not
     */
    public boolean isOngoingProjectionRequestCarlife() {
        TraceLog.entryLog();
        boolean isCarlife = false;
        if (mConnectionManager != null) {
            String value = mConnectionManager.getConnectionProgress();
            String profileName = mConnectionManager.getConnectionProfileName(value);
            if (profileName != null
                    && profileName.equalsIgnoreCase(DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE)) {
                isCarlife = true;
            } else {
                //Do nothing
            }
        } else {
            //Do nothing
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isCarlife " + isCarlife);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROJECTION_REQUEST_ONGOING_CAR_LIFE, isCarlife);
        TraceLog.exitLog();
        return isCarlife;
    }

    /**
     * @brief Method to check whether projection is top screen or not
     * @return : true if projection is currently shown
     */
    public boolean isProjectionScreenOnTop() {
        TraceLog.entryLog();
        boolean isProjectionScreenOnTop = false;
        if (mHeadUnitTopActivityListener != null) {
            isProjectionScreenOnTop = mHeadUnitTopActivityListener.isProjectionScreenShowing();
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mHeadUnitTopActivityListener is null");
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_PROJ_ON_TOP_STATUS, isProjectionScreenOnTop);
        TraceLog.exitLog();
        return isProjectionScreenOnTop;
    }

    /**
     * @brief Method used to get if projection screen showing or not.
     * @return boolean : Status for showing the projection screen.
     */
    public boolean isProjectionScreenShowing() {
        TraceLog.entryLog();
        boolean status = false;
        if (mHeadUnitTopActivityListener != null) {
            status = mHeadUnitTopActivityListener.isProjectionScreenShowing();
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function used to check there any currently active projection to stop
     * @return boolean true if stop Projection is Processing else false
     */
    public boolean isStopProjectionRequired() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isStopProjectionRequired");
        boolean stopProjectionRequired = false;
        if (mConnectionManager != null) {
            List<DeviceInformation> activeProjectionList = mConnectionManager.getActiveProjectionList();
            if (activeProjectionList != null && activeProjectionList.size()
                    >= DeviceServiceConstants.CONST_MIN_ACTIVE_PROJECTION_COUNT) {
                int profileType = DeviceConstants.DEFAULT_PROFILE_TYPE;
                for (DeviceInformation deviceInformation : activeProjectionList) {
                    DeviceData deviceData = mPairedDeviceListMap.getDeviceDataFromConnMgrDevId(
                            deviceInformation.getId());
                    if (deviceData != null) {
                        List<Integer> supportedProfiles = deviceData.getSupportingProfiles();
                        if (supportedProfiles != null && !supportedProfiles.isEmpty()) {
                            if (supportedProfiles.contains(DeviceConstants.PROFILE_CAR_PLAY)) {
                                profileType = DeviceConstants.PROFILE_CAR_PLAY;
                            } else if (supportedProfiles.contains(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                                profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
                            } else if (supportedProfiles.contains(DeviceConstants.PROFILE_IPOD)) {
                                profileType = DeviceConstants.PROFILE_IPOD;
                            } else if (supportedProfiles.contains(DeviceConstants.PROFILE_MTP)) {
                                profileType = DeviceConstants.PROFILE_MTP;
                            } else if (supportedProfiles.contains(DeviceConstants
                                    .PROFILE_CAR_LIFE)) {
                                profileType = DeviceConstants.PROFILE_CAR_LIFE;
                            } else {
                                //do nothing.
                            }
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    "Check Stop projectin for device - " + deviceData.getDeviceId()
                                            + " - " + deviceData.getDeviceName() + ", profile type - " + profileType);
                            if (profileType != DeviceConstants.DEFAULT_PROFILE_TYPE) {
                                stopProjectionRequired = true;
                            }
                        } else {
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    "supporting profile is null or empty");
                        }
                    } else {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device data is null.");
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_STOP_ACTIVE_PROJECTION_DEVICE_DATA_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_NO_ACT_PROJECTIONS);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_CHANGE_STOP_ACTIVE_PROJECTION_NO_ACTIVE_PROJECTION,
                        "NoActiveProjection", PP_NO_ACT_PROJECTIONS);
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "stopProjectionRequired " + stopProjectionRequired);
        TraceLog.exitLog();
        return stopProjectionRequired;
    }

    /**
     * @brief Checks if wired projection is supported for a device
     * @param deviceId : Device ID of device
     * @return boolean : Status
     */
    public boolean isUsbProjectionSupported(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_DEVICE_ID + deviceId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_IS_USB_PROJECTION_SUPPORTED_DEVICE,
                deviceId);
        boolean isUsbProjectionSupported = false;
        DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
        if (deviceData != null && mConnectionManager != null) {
            DeviceInformation deviceInfo = mConnectionManager.getDeviceInfo(deviceData
                    .getConnectionManagerDevId());
            if (deviceInfo != null) {
                Set<String> capabilities = deviceInfo.getCapabilities();
                if (capabilities != null && (capabilities.contains(DeviceServiceConstants.Capability.CARPLAY)
                        || capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)
                        || capabilities.contains(DeviceServiceConstants.Capability.CARLIFE))) {
                    isUsbProjectionSupported = true;
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_DEV_INFO_IS_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData or mConnectionManager"
                    + " is null");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isUsbProjectionSupported = ["
                + isUsbProjectionSupported + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_IS_USB_PROJECTION_SUPPORTED,
                isUsbProjectionSupported);
        TraceLog.exitLog();
        return isUsbProjectionSupported;
    }

    /**
     * @brief : Method used to check whether user clicked projection enabled or not.
     * @return : Status for the user clicked projection.
     */
    public boolean isUserClickedProjectionEnabled() {
        TraceLog.entryLog();
        boolean status = false;
        if (mUserRequestedProjection != null) {
            status = true;
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_USER_CLICKED_PROJECTION_STATUS, status);
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,  "user clicked projection status"
                + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Checks if device contain Wifi AA capability
     * @param deviceData : Instance of {@link DeviceData}
     * @return true if device has wifi AA capability
     */
    public boolean isWifiAndroidAutoSupported(DeviceData deviceData) {
        boolean isWifiAndroidAutoSupported = false;
        if (deviceData != null && deviceData.getProjectionCapabilities() != null
                && deviceData.getProjectionCapabilities()
                .contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)) {
            isWifiAndroidAutoSupported = true;
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_WIFI_AA_SUPPORTED, isWifiAndroidAutoSupported + "");
        return isWifiAndroidAutoSupported;
    }

    /**
     * @brief Method used to remove and update device wireless projection capability.
     * @param deviceId : device address
     */
    public void removeAndUpdateWirelessCapability(String deviceId) {
        TraceLog.entryLog();
        DeviceData projectionDeviceData = mPairedDeviceListMap.getDeviceData(deviceId);
        if (projectionDeviceData != null) {
            String projectionCapabilities = projectionDeviceData.getProjectionCapabilities();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Projection capabilities before updation: "
                    + projectionCapabilities);
            // Remove and update wifi projection capabilities
            String deviceCapability = DeviceServiceConstants.STRING_EMPTY;
            if (projectionCapabilities != null) {
                if (projectionCapabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)) {
                    deviceCapability = projectionCapabilities.replace(DeviceServiceConstants
                            .Capability.WIFI_CARPLAY, "");
                } else if (projectionCapabilities.contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)) {
                    deviceCapability = projectionCapabilities.replace(DeviceServiceConstants
                            .Capability.WIFI_ANDROIDAUTO, "");
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device have no wireless capability");
                }
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Projection capabilities after updation:"
                        + deviceCapability);
                if (!deviceCapability.isEmpty()) {

                    projectionDeviceData.setProjectionCapabilities(deviceCapability);
                    mPairedDeviceListMap.put(deviceId, projectionDeviceData);
                }
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projectionDeviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request projection by user, When the user manually requests any projection,
     *        that request will be keep in mUserRequestedProjection variable. mUserRequestedProjection
     *        request will processed on next onfinish() of bluetooth auto connection call back
     */
    private void requestProjectionByUser() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Requesting user requested "
                + "projection pending");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_BY_USER);
        if (mUserRequestedProjection != null) {
            DeviceData deviceData = mUserRequestedProjection.getDeviceData();
            if (deviceData != null) {
                //Related to CACDF-16476
                addProjectionToQueue(deviceData, mUserRequestedProjection.getProfileType(),
                        DeviceConstants.ConnectionState.CONNECTED, mUserRequestedProjection.getRequestType(),
                        false, DeviceServiceConstants.CONST_EMPTY);
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, PP_DEVICE_DATA_IS_NULL);
            }
            mUserRequestedProjection = null;
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mUserRequestedProjection is null");
        }

    }

    /**
     * @brief Method to setConnectionStateAndNotify
     * @param profileType : profile type as integer
     * @param deviceData :  DeviceData instance
     * @param connectionStatus : Connection state as integer
     * @param deviceId : Device id
     */
    public void setConnectionStateAndNotify(int profileType, DeviceData deviceData,
                                             int connectionStatus, String deviceId) {
        if (deviceData != null) {
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            profileMap.put(profileType, connectionStatus);
            deviceData.setProfileMap(profileMap);
            mPairedDeviceListMap.put(deviceId, deviceData);
            mEventProducer.notifyDeviceDataStatus(deviceData);
        }
        mEventProducer.notifyProfileStatusChanged(deviceId, profileType,
                connectionStatus);
    }

    /**
     * @brief Method to show or hide projection screen
     * @param show : status to show or hide projection screen
     */
    public void showOrHideProjectionScreen(boolean show) {
        TraceLog.entryLog();
        if (mDmConnectionManager != null) {
            if (show) {
                // show projection screen
                mDmConnectionManager.showMirrorHmi(DeviceConstants.ProjectionLastMode.MIRROR_DEFAULT);
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_SHOW_OR_HIDE_PROJ_SWITCHED_TO_PROJ);
            } else {
                // hide projection screen and switch to native ui
                Intent dMmIntent =  createExplicitIntentForDmm();
                mContext.sendBroadcast(dMmIntent, DeviceServiceConstants
                        .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_SHOW_OR_HIDE_PROJ_SWITCHED_TO_NATIVE);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mDmConnectionManager is null");
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_SHOW_OR_HIDE_PROJ_DM_CON_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to show projection
     * @param projectionLastMode : projection last mode.
     * @throws RemoteException : throws RemoteException
     */
    public void showProjection(int projectionLastMode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  "projectionLastMode = [" + projectionLastMode + "]");
        if (mDmConnectionManager != null) {
            mDmConnectionManager.showMirrorHmi(projectionLastMode);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is created for extracting.
     */
    public void showMirrorHmi() {
        if (getDmmShowStatus()) {
            if (mDmConnectionManager != null) {
                mDmConnectionManager.showMirrorHmi(DeviceConstants.ProjectionLastMode.MIRROR_DEFAULT);
            }
        } else {
            //Do nothing
        }

    }

    /**
     * @brief Method used to update active projection capabilities.
     * @param deviceData : Instance of DeviceData.
     * @param activeCapabilities : Device Active capabilities.
     */
    public void updateActiveProjectionCapabilities(DeviceData deviceData,
                                                    Set<String> activeCapabilities, int status) {
        TraceLog.entryLog();
        if (deviceData != null) {
            if (activeCapabilities != null && activeCapabilities.size() > DeviceServiceConstants
                    .ARRAY_INDEX_ZERO) {

                HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
                int profileType = DeviceConstants.DEFAULT_PROFILE_TYPE;
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ProfileMap before updation "
                        + profileMap);

                if (activeCapabilities.contains(DeviceServiceConstants.Capability.CARPLAY)
                        || activeCapabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)) {
                    profileType = DeviceConstants.PROFILE_CAR_PLAY;
                }

                if (activeCapabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)
                        || activeCapabilities.contains(DeviceServiceConstants.Capability
                        .WIFI_ANDROIDAUTO)) {
                    profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
                }

                if (activeCapabilities.contains(DeviceServiceConstants.Capability.CARLIFE)
                        || activeCapabilities.contains(DeviceServiceConstants.Capability.WIFI_CARLIFE)) {
                    profileType = DeviceConstants.PROFILE_CAR_LIFE;
                }


                if (profileMap != null) {
                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_UPDATEACTPROJCAPB_PROF_MAP,
                            profileMap.toString(),
                            "DevConnMgrService ConnPolicyMgr updateActvProjCapabilities profileMap before updation : "
                                    + profileMap.toString());

                    profileMap.put(profileType, status);
                    deviceData.setProfileMap(profileMap);

                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ProfileMap after updation "
                            + profileMap);

                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_CONN_POLICY_MGR_UPDATEACTPROJCAPB_PROF_MAP_UPDATED,
                            profileMap.toString(),
                            "DevConnMgrService ConnPolicyMgr updateActvProjCapabilities profileMap after updation : "
                                    + profileMap.toString());

                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_UPDATEACTPROJCAPB_PROFILE_MAP_IS_NULL);
                }

                mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
                mEventProducer.notifyDeviceDataStatus(deviceData);
                mEventProducer.notifyProfileStatusChanged(deviceData.getDeviceId(), profileType, status);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "activeCapabilities null or empty");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_UPDATEACTPROJCAPB_ACTIVE_CAPABILITIES_NULL_OR_EMPTY);
            }

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_DEVICE_DATA_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_UPDATEACTPROJCAPB_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Set Last Projection Active device
     * @param connMgrId : Connection Manager ID
     */
    public void setLastActiveProjectionDevice(int connMgrId) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connMgrId = [" + connMgrId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.PP_SET_LAST_ACTIVE_PROJECTION_DEVICE, connMgrId);
        mLastActiveProjectionDevice = connMgrId;
    }

    /**
     * @brief Set UserRequestedProjection
     * @param userClickProjection : UserClickProjection object
     */
    public void setUserRequestedProjection(UserClickProjection userClickProjection) {
        mUserRequestedProjection = userClickProjection;
    }

    /**
     * @brief Set Last Projection Active device
     * @return Connection Manager ID
     */
    public int getLastActiveProjectionDevice() {
        return mLastActiveProjectionDevice;
    }

    /**
     * @brief Returns a String of concatenated capabilities
     * @param capabilities : Set of capabilities
     * @return String of capability
     */
    public String getCapabilitiesString(Set<String> capabilities) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_CAPABILITIES + capabilities + "]");
        String projectionCapabilities = DeviceServiceConstants.STRING_EMPTY;
        if (capabilities != null && !capabilities.isEmpty()) {
            if (capabilities.contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)) {
                projectionCapabilities = projectionCapabilities.concat(
                        DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO + SEMI_COLON);
            }
            if (capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)) {
                projectionCapabilities = projectionCapabilities.concat(
                        DeviceServiceConstants.Capability.ANDROID_AUTO + SEMI_COLON);
            }
            if (capabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)) {
                projectionCapabilities = projectionCapabilities.concat(
                        DeviceServiceConstants.Capability.WIFI_CARPLAY + SEMI_COLON);
            }
            if (capabilities.contains(DeviceServiceConstants.Capability.CARPLAY)) {
                projectionCapabilities = projectionCapabilities.concat(
                        DeviceServiceConstants.Capability.CARPLAY + SEMI_COLON);
            }
            if (capabilities.contains(DeviceServiceConstants.Capability.IPOD)) {
                projectionCapabilities = projectionCapabilities.concat(
                        DeviceServiceConstants.Capability.IPOD + SEMI_COLON);
            }
            if (capabilities.contains(DeviceServiceConstants.Capability.MTP)) {
                projectionCapabilities = projectionCapabilities.concat(
                        DeviceServiceConstants.Capability.MTP + SEMI_COLON);
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projectionCapabilities = " + projectionCapabilities);
        TraceLog.exitLog();
        return projectionCapabilities;
    }

    /**
     * @brief Method used to update projection capabilities.
     * @param deviceData : Instance of DeviceData.
     * @param capabilities : List of device capabilities.
     * @param connectionType : Connection type of device.
     *                        Values include DeviceConstants.ConnectionType.USB,
     *                        DeviceConstants.ConnectionType.BLUETOOTH.
     */
    public void updateProjectionCapabilities(DeviceData deviceData, Set<String> capabilities, int connectionType) {
        TraceLog.entryLog();
        if (deviceData != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_UPDATE_PROJECTION_CAPABILITIES_DEVICE,
                    new Integer[]{deviceData.getConnectionManagerDevId(), connectionType});
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_UPDATE_PROJECTION_CAPABILITIES_DEVICE_ID,
                    deviceData.getDeviceId());
            if (capabilities != null && capabilities.size() > DeviceServiceConstants.ARRAY_INDEX_ZERO) {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_UPDATE_PROJECTION_CAPABILITIES,
                        capabilities.toString());
                List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
                HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
                int profileType = DeviceConstants.DEFAULT_PROFILE_TYPE;
                String deviceId = deviceData.getDeviceId();
                boolean isCarLifeCapabilityFound = false;
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "SupportingProfiles before updation " + supportingProfiles);

                if (capabilities.size() == 1 && capabilities.contains(DeviceServiceConstants
                        .Capability.IPOD)) {
                    HashMap<Integer, Boolean> profileEnableStatus = deviceData
                            .getProfileEnableStatus();
                    profileEnableStatus.put(DeviceConstants.PROFILE_CAR_PLAY, true);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_DEVICE_ONLY_IPOD
                            + "capability. CarPlay profile status is enabled.");
                } else if (capabilities.contains(DeviceServiceConstants.Capability.MTP)
                        && !capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)) {
                    HashMap<Integer, Boolean> profileEnableStatus = deviceData
                            .getProfileEnableStatus();
                    profileEnableStatus.put(DeviceConstants.PROFILE_ANDROID_AUTO, true);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_DEVICE_ONLY_IPOD
                            + "capability. AndroidAuto profile status is enabled.");
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device capabilities "
                            + capabilities);
                }

                int connectionStatus = DeviceConstants.ConnectionState.DISCONNECTED;

                if ((capabilities.contains(DeviceServiceConstants.Capability.CARPLAY)
                        || capabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY))
                        && !supportingProfiles.contains(DeviceConstants.PROFILE_CAR_PLAY)) {
                    supportingProfiles.add(DeviceConstants.PROFILE_CAR_PLAY);
                    profileMap.put(DeviceConstants.PROFILE_CAR_PLAY, connectionStatus);
                    profileType = DeviceConstants.PROFILE_CAR_PLAY;
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Profile car play added");
                }

                if (capabilities.contains(DeviceServiceConstants.Capability.IPOD)
                        && !supportingProfiles.contains(DeviceConstants.PROFILE_IPOD)) {
                    supportingProfiles.add(DeviceConstants.PROFILE_IPOD);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Profile Ipod added");
                }

                if (capabilities.contains(DeviceServiceConstants.Capability.MTP)
                        && !supportingProfiles.contains(DeviceConstants.PROFILE_MTP)) {
                    supportingProfiles.add(DeviceConstants.PROFILE_MTP);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Profile Mtp added");
                }

                if ((capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)
                        || capabilities.contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO))
                        && !supportingProfiles.contains(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                    supportingProfiles.add(DeviceConstants.PROFILE_ANDROID_AUTO);
                    profileMap.put(DeviceConstants.PROFILE_ANDROID_AUTO, connectionStatus);
                    profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Profile AA added");
                }

                if ((capabilities.contains(DeviceServiceConstants.Capability.CARLIFE)
                        || capabilities.contains(DeviceServiceConstants.Capability.WIFI_CARLIFE))
                        && !supportingProfiles.contains(DeviceConstants.PROFILE_CAR_LIFE)) {
                    supportingProfiles.add(DeviceConstants.PROFILE_CAR_LIFE);
                    profileMap.put(DeviceConstants.PROFILE_CAR_LIFE, connectionStatus);
                    //If profileType already set a profile(Carplay) and CarLife
                    //capability is found, then set isCarLifeCapabilityFound to true for
                    //setting the CarLife profile enable status to true
                    if (profileType != DeviceConstants.DEFAULT_PROFILE_TYPE) {
                        isCarLifeCapabilityFound = true;
                    } else {
                        profileType = DeviceConstants.PROFILE_CAR_LIFE;
                    }
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Profile Carlife added");
                }
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "SupportingProfiles after updation" + supportingProfiles);

                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "ProfileType " + profileType);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "isCarLifeCapabilityFound : " + isCarLifeCapabilityFound);
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_UPDATE_PROJECTION_CAPABILITIES_PROFILE_TYPE,
                        "Type[ " + profileType + "] Capability:" + isCarLifeCapabilityFound);
                if (!supportingProfiles.isEmpty()) {
                    if (connectionType == DeviceServiceConstants.ConnectionType.USB
                            && profileType != DeviceConstants.DEFAULT_PROFILE_TYPE) {
                        deviceData.setProfileEnableStatus(profileType, true);

                        //CACDF-65196 : [CarPlay Certification][Compass][6D04A]CarPlay does not
                        // connect when the device name is touched in the device list
                        //If isCarLifeCapabilityFound is true, set EnableStatus of both
                        // CarLife and Carplay profile to true
                        if (isCarLifeCapabilityFound) {
                            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_CAR_LIFE, true);
                        }
                        mConnectionServiceManagerCallbacks.setProfileEnableStatusToDlm(deviceData.getDeviceId(),
                                deviceData.getProfileEnableStatus());
                    }
                    mConnectionServiceManagerCallbacks.setSupportedProfilesToDlm(deviceId, supportingProfiles);
                    deviceData.setSupportingProfiles(supportingProfiles);
                    deviceData.setProfileMap(profileMap);
                    String projectionCapabilities = getCapabilitiesString(capabilities);
                    deviceData.setProjectionCapabilities(projectionCapabilities);
                    //set cp request flag if CarPlay capability is received
                    // for device already added in DB
                    boolean cpRequestFlag = deviceData.getCpProjectionRequestCalledMaxDevice();
                    boolean cmCpRequestFlag = false;
                    if (mConnectionManager != null) {
                        cmCpRequestFlag = mConnectionManager.getCpProjectionRequestCalledMaxDevice();
                        sLogUtility.info(DeviceManagerServiceLogIds.PP_CP_REQUEST_FLAG,
                                cpRequestFlag);
                        sLogUtility.info(DeviceManagerServiceLogIds.PP_CM_CP_REQUEST_FLAG,
                                cmCpRequestFlag);
                        if (!cpRequestFlag && cmCpRequestFlag) {
                            deviceData.setCpProjectionRequestCalledMaxDevice(true);
                        } else {
                            sLogUtility.info(DeviceManagerServiceLogIds.PP_CP_REQUEST_FLAG_TRUE);
                        }
                    } else {
                        sLogUtility.info(DeviceManagerServiceLogIds.PP_UPC_CM_NULL);
                    }
                    mPairedDeviceListMap.put(deviceId, deviceData);
                    mConnectionServiceManagerCallbacks.updateProjectionCapabilitiesToDlm(deviceData);
                    mEventProducer.notifyDeviceDataStatus(deviceData);
                    mEventProducer.notifySupportedProfilesChanged(deviceData);
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_UPDATE_PROJECTION_CAPABILITIES_UPDATED);
                    if (connectionType == DeviceServiceConstants.ConnectionType.USB) {
                        if (profileType != DeviceConstants.DEFAULT_PROFILE_TYPE) {
                            mEventProducer.notifyUsbDeviceAttached(deviceData);
                        } else {
                            // Do nothing
                        }
                    }
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                            "Supporting profiles is empty");
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "capabilities null or empty");
            }

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_DEVICE_DATA_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_UPDATE_PROJECTION_CAPABILITIES, PP_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to create explicit intent for DMM.
     * @return Intent : Object of Intent.
     */
    public Intent createExplicitIntentForDmm() {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent intent = new Intent();
        intent.setAction(DeviceServiceConstants.FINISH_SHOW_ACTIVITY_ACTION);
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                DeviceServiceConstants.DEFAULT_INDEX_ZERO);
        if (resolveInfoList == null || resolveInfoList.size() != DeviceServiceConstants.INDEX_ONE) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_NO_RECEIVER_FOUND);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_NO_RCEIVERS_FOUND, PP_NO_RECEIVER_FOUND,
                    PP_NO_RECEIVER_FOUND);
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                intent = new Intent();
                ComponentName componentName = new ComponentName(resolveInfo.activityInfo
                        .applicationInfo.packageName, resolveInfo.activityInfo.name);
                intent.setComponent(componentName);
                intent.setAction(DeviceServiceConstants.FINISH_SHOW_ACTIVITY_ACTION);
            }
        }
        TraceLog.exitLog();
        return intent;
    }

    /**
     * @brief Invoked when switch projection popup is clicked
     * @param deviceId    : DeviceId of device
     * @param profileType : Profile type of device
     * @param clickType   : Yes, No, Close(X), Other(Outside touch)
     */
    public void onSwitchProjectionPopupClick(int deviceId, int profileType, int clickType) {
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_SWITCH_POPUP_CLICK,
                new Integer[]{deviceId, profileType, clickType});
        if (clickType == DeviceConstants.SwitchPopupClickType.YES) {
            // Start projection
            onProjectionSwitchPopupYesPressed(deviceId, profileType);
        } else {
            // Invalid click type
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_SWITCH_POPUP_CLICK_INVALID_TYPE);
        }

    }

    /**
     * @brief Invoked when Projection switch popup yes is pressed
     * @param connectionManagerId : Device id
     * @param profile : Profile for projection
     * @throws RemoteException : throws {@link RemoteException}
     */
    public void onProjectionSwitchPopupYesPressed(int connectionManagerId, int profile) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_CONN_MGR_ID
                + connectionManagerId + "], profile = [" + profile + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROJ_SWITCH_POPUP_YES_PROFILE,
                new Integer[]{profile, connectionManagerId},
                PP_PROFILE + profile + "]" + PP_CONN_MGR_ID + connectionManagerId + "]");
        if (mConnectionManager != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Switch Popup Yes Pressed, "
                    + "checking active call status");
            boolean isStopProjectionRequired = isStopProjectionRequired();
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROJ_SWITCH_POPUP_YES_IS_STOP_PROJ_REQUIRED,
                    isStopProjectionRequired);
            if (isStopProjectionRequired) {
                stopActiveProjection();
                DeviceData deviceData = mConnectionServiceManagerCallbacks.getDeviceDataFromDevId(connectionManagerId);
                setUserRequestedProjection(new UserClickProjection(deviceData, profile,
                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRED));
            } else {
                mConnectionManager
                        .projectionRequestAfterCheckActiveCallStatus(connectionManagerId, profile, true);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_CONN_MGR_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_ON_PROJECTION_SWITCH_POPUP_YES_PRESSED_CONN_MGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to stop currently active projection
     */
    public void stopActiveProjection() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "stopActiveProjection");
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_STOP_ACTIVE_PROJECTION);
        if (mConnectionManager != null) {
            List<DeviceInformation> activeProjectionList = mConnectionManager.getActiveProjectionList();
            if (activeProjectionList != null && !activeProjectionList.isEmpty()) {
                for (DeviceInformation deviceInformation : activeProjectionList) {
                    DeviceData deviceData = mConnectionServiceManagerCallbacks.getDeviceDataFromDevId(
                            deviceInformation.getId());
                    if (deviceData != null) {
                        int profileType = getActiveProjectionProfile();
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                PP_STOP_PROJ_DEVICE + deviceData.getDeviceId()
                                        + " - " + deviceData.getDeviceName() + ", profile type - " + profileType);
                        sLogUtility.info(DeviceManagerServiceLogIds.CPM_STOP_ACTIVE_PROJECTION_PARAMS, new Integer[]{
                                deviceData.getConnectionManagerDevId(), profileType});
                        if (profileType != DeviceConstants.DEFAULT_PROFILE_TYPE) {
                            stopProjection(deviceData, profileType);
                        } else {
                            // Do not proceed if profile is invalid
                        }
                    } else {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device data is null.");
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_CHANGE_STOP_ACTIVE_PROJECTION_NULL_DEVICE_DATA);
                    }
                }
            } else {
                //CACDF-48780 : reset last active projection.
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "stopActiveProjection: setLastActiveProjectionDevice reset");
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_LAST_PROJECTION_VALUE_RESET);
                setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_TWO);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_NO_ACT_PROJECTIONS);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_CHANGE_STOP_ACTIVE_PROJECTION_NO_ACTIVE_PROJECTION,
                        "NoActiveProjection", PP_NO_ACT_PROJECTIONS);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for stop Projection.
     * @param deviceData : Device information.
     * @param profileType : Profile type DeviceConstants.PROFILE_ANDROID_AUTO,
     *                  DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.PROFILE_CAR_LIFE
     * @throws RemoteException : To catch RemoteException.
     */
    public void stopProjection(DeviceData deviceData, int profileType) {
        TraceLog.entryLog();
        //Added for CACAQ-7059. Auto-connection for projection device.
        setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_ONE);
        // CACDF-73731: Do not add projection disabled devices to excluded list when stopping projection
        if (deviceData != null && deviceData.getDeviceId() != null
                && profileType != DeviceConstants.DEFAULT_PROFILE_TYPE
                && deviceData.getProfileEnableStatus().containsKey(profileType)
                && deviceData.getProfileEnableStatus().get(profileType)) {
            mConnectionServiceManagerCallbacks.addToExcludedList(deviceData.getDeviceId(),
                    DeviceConstants.ConnectionState.DISCONNECTED);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceId is null");
        }
        performStopProjection(deviceData, profileType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for performing stop Projection.
     * @param deviceData : Device information.
     * @param profileType : Profile type DeviceConstants.PROFILE_ANDROID_AUTO,
     *                  DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.PROFILE_CAR_LIFE
     * @throws RemoteException : To catch RemoteException.
     */
    private void performStopProjection(DeviceData deviceData, int profileType) {
        if (deviceData != null && profileType != DeviceConstants.DEFAULT_PROFILE_TYPE) {
            int connectionManagerId = deviceData.getConnectionManagerDevId();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_CONN_MGR_ID
                    + connectionManagerId + "], profileType = [" + profileType + "]");
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PERFORM_STOP_PROJECTION,
                    new Integer[]{connectionManagerId, profileType});
            addProjectionToQueue(deviceData, profileType,
                    DeviceConstants.ConnectionState.DISCONNECTED,
                    DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                    false, DeviceServiceConstants.CONST_EMPTY);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null and ProfileType : " + profileType);
            sLogUtility.warn(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PERFORM_STOP_PROJECTION_PROFILE_TYPE,
                    profileType, "deviceData :" + deviceData + "ProfileType : " + profileType);
        }
    }

    /**
     * @brief Method to connect Android auto profile of a device
     * @param deviceId : address of a device
     */
    public void addStartAndroidAutoToQueue(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  PP_DEVICE_ID + deviceId + "]");
        mConnectionServiceManagerCallbacks.addConnectionRequestToQueue(deviceId,
                DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO,
                DeviceConstants.ConnectionState.CONNECTED, true,
                DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false,
                false, DeviceServiceConstants.CONST_EMPTY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to connect carplay profile of a device
     * @param deviceId : address of a device
     */
    public void addStartCarPlayToQueue(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_DEVICE_ID + deviceId + "]");
        if (mConnectionServiceManagerCallbacks.isSystemSleepOrStandby()) {
            // Projection requests blocked while system in SLEEP/STANDBY state.
            DeviceData deviceData = mConnectionServiceManagerCallbacks.getDeviceData(deviceId);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection request blocked while system in "
                    + "SLEEP/STANDBY state");
            if (deviceData != null) {
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CPM_ADD_CP_TO_QUEUE_PROJECTION_BLOCKED_WHILE_SYSTEM_SLEEP_STANDBY,
                        deviceData.getConnectionManagerDevId());
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_CONN_MGR_ID
                        + deviceData.getConnectionManagerDevId() + "]");
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_DEVICE_DATA_IS_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds.PP_ASCPTQ_DEVICE_DATA_NULL);
            }
        } else {
            // Projection requests handled while system not in SLEEP/STANDBY state.
            mConnectionServiceManagerCallbacks.addConnectionRequestToQueue(deviceId,
                    DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY,
                    DeviceConstants.ConnectionState.CONNECTED, true,
                    DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false,
                    false, DeviceServiceConstants.CONST_EMPTY);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify when the projection screen showing.
     * @param isShowing : true if projection screen is in foreground
     */
    @Override
    public void notifyProjectionScreenShowing(boolean isShowing) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.PP_PROJECTION_SCREEN_SHOWING, isShowing);
        mEventProducer.notifyProjectionScreenShowing(isShowing);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify when the carlife connecting screen showing.
     * @param isShowing : true if carlife connecting screen is in foreground
     */
    @Override
    public void notifyCarLifeConnectingScreenShowing(boolean isShowing) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.PP_PROJECTION_SCREEN_SHOWING, isShowing);
        mEventProducer.notifyCarLifeConnectingScreenShowing(isShowing);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to send package name on top activity changed.
     * @param packageName : package name
     */
    public void notifyPackageNameOnTopActivityChange(String packageName) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.HUL_TOP_ACTIVITY_PACKAGE_NAME, packageName);
        mEventProducer.notifyPackageNameOnTopActivityChange(packageName);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify currently loaded package name
     * @param topActivity : package name
     */
    @Override
    public void broadCastPackageNameOnTopActivityChange(String topActivity) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.HUL_TOP_ACTIVITY_PACKAGE_NAME, topActivity);
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "TopPackage: " + topActivity);
        mEventProducer.broadcastPackageNameToHmi(topActivity);
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to find is projection profile or not
     * @param deviceData : device Data
     * @param profile : profile id
     * @return true if projection profile else false
     */
    public boolean isAndroidAutoDevice(DeviceData deviceData, int profile) {
        boolean status = false;
        boolean isAndroidAutoActive = false;
        boolean isAndroidAutoEnabled = false;
        if (deviceData != null) {
            HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
            if (profileEnableStatus != null) {
                isAndroidAutoEnabled = profileEnableStatus.get(DeviceConstants.PROFILE_ANDROID_AUTO);
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "profileEnableStatus is null");
            }
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            if (profileMap != null) {
                isAndroidAutoActive = profileMap.get(DeviceConstants.PROFILE_ANDROID_AUTO)
                        != DeviceConstants.ConnectionState.DISCONNECTED;
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "profileMap is null");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, PP_DEVICE_DATA_IS_NULL);
        }
        if (profile == DeviceConstants.PROFILE_HFP && (isAndroidAutoActive || isAndroidAutoEnabled)) {
            status = true;
        }
        return status;
    }

    /**
     * @brief Method used to update projection connection status based on the device information
     * @param deviceData : DeviceData for merged to device.
     * @param deviceInformation : DeviceInformation for the same.
     */
    public void updateProjectionConnectionStatusFromDeviceInfo(DeviceData deviceData,
                                                                DeviceInformation deviceInformation) {
        TraceLog.entryLog();
        if (deviceInformation != null) {
            Set<String> capabilities = deviceInformation.getActiveCapabilities();
            if (capabilities != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Active capabiltites: "
                        + capabilities.toString());

                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_ACTIVE_CAP, "CAP: "
                        + capabilities.toString());
                HashMap<Integer, Integer> projectionProfileMap = deviceData.getProfileMap();
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_UPDATE_BT_ADDRESS_PROJECTION_MAP_BEFORE, "MAP: " + projectionProfileMap);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projectionProfileMap before "
                        + "update: " + projectionProfileMap);

                if (capabilities.isEmpty()) {
                    projectionProfileMap.put(DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants
                            .ConnectionState.DISCONNECTED);
                    projectionProfileMap.put(DeviceConstants.PROFILE_ANDROID_AUTO,
                            DeviceConstants.ConnectionState.DISCONNECTED);
                    deviceData.setProfileMap(projectionProfileMap);
                } else {
                    if (capabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)
                            || capabilities.contains(DeviceServiceConstants.Capability.CARPLAY)) {
                        projectionProfileMap.put(DeviceConstants.PROFILE_CAR_PLAY,
                                DeviceConstants.ConnectionState.CONNECTED);
                    } else if (capabilities.contains(DeviceServiceConstants.Capability
                            .WIFI_ANDROIDAUTO) || capabilities.contains(DeviceServiceConstants
                            .Capability.ANDROID_AUTO)) {
                        projectionProfileMap.put(DeviceConstants.PROFILE_ANDROID_AUTO,
                                DeviceConstants.ConnectionState.CONNECTED);
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "invalid profile");
                        sLogUtility.info(DeviceManagerServiceLogIds
                                .CPM_UPDATE_BT_ADDRESS_INVALID_PROFILE);
                    }
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CPM_UPDATE_BT_ADDRESS_PROJECTION_MAP_AFTER, "MAP: "
                            + projectionProfileMap);
                    deviceData.setProfileMap(projectionProfileMap);
                }
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projectionProfileMap after "
                        + "update: " + projectionProfileMap);
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_CAP_NULL);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "capabilities null");
            }
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_INFO_NULL);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceInfo null");
        }
    }

    /**
     * @brief This method used to update the active time of projection device after
     *        updating the BT address
     * @param deviceData : DeviceData instance.
     */
    public void setProjectionActiveState(@NonNull DeviceData deviceData) {
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "deviceData = " + deviceData.toString());
        sLogUtility.info(DeviceManagerServiceLogIds
                .DMS_CPM_SET_ACTIVE_PROJECTION_STATE_DEVICE_DATA, deviceData.toString());
        HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
        int profileType = DeviceConstants.INVALID_CONNECTION_TYPE;
        if (profileMap != null) {
            if (profileMap.get(DeviceConstants.PROFILE_ANDROID_AUTO)
                    == DeviceConstants.ConnectionState.CONNECTED) {
                profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
            } else if (profileMap.get(DeviceConstants.PROFILE_CAR_PLAY)
                    == DeviceConstants.ConnectionState.CONNECTED) {
                profileType = DeviceConstants.PROFILE_CAR_PLAY;
            } else {
                // Do nothing
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "profileMap is null");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "profileType = " + profileType);
        sLogUtility.info(DeviceManagerServiceLogIds
                .DMS_CPM_UPDATE_BT_ADDRESS_ACTIVE_PROFILE_TYPE, profileType);

        if (profileType != DeviceConstants.INVALID_CONNECTION_TYPE) {
            mConnectionServiceManagerCallbacks.setLastActiveState(deviceData.getDeviceId(), profileType,
                    DeviceConstants.ConnectionState.CONNECTED);
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Device Data if device is merged
     * @param deviceData : Device Data which need to update.
     * @return newDeviceData : Updated Device Data
     */
    public DeviceData checkForDeviceMerge(DeviceData deviceData) {
        TraceLog.entryLog();
        String usbSerialNumber = deviceData.getUsbSerialNumber();
        String btAddress = deviceData.getBluetoothAddress();
        DeviceData newDeviceData = null;
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_DEVICE_ID_BEFORE_MERGE, deviceData.getDeviceId());
        for (DeviceData currentDeviceData : mPairedDeviceListMap.values()) {
            if (currentDeviceData != null) {
                if (btAddress != null && currentDeviceData.getBluetoothAddress() != null
                        && currentDeviceData.getBluetoothAddress().equals(btAddress)) {
                    newDeviceData = currentDeviceData;
                    break;
                } else if (usbSerialNumber != null && currentDeviceData.getUsbSerialNumber() != null
                        && currentDeviceData.getUsbSerialNumber().equals(usbSerialNumber)) {
                    newDeviceData = currentDeviceData;
                    break;
                } else {
                    //do nothing.
                }
            }
        }
        if (newDeviceData != null) {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_MERGED_DEVICE_ID, newDeviceData.getDeviceId());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_MERGED_PROFILE_MAP,
                    newDeviceData.getProfileMap().toString());
        }
        TraceLog.exitLog();
        return newDeviceData;
    }

    /**
     * @brief Method used to check if active projection need to stop or not.
     * @param device : Instance of BluetoothDevice
     */
    public void checkAndStopActiveProjection(BluetoothDevice device) {
        TraceLog.entryLog();
        if (device != null) {
            //CACPG-9119 : If connect Btsa is called for device which has an active projection,
            // projetion should be disconnected.
            if (mConnectionManager != null
                    && mConnectionManager.getActiveProjectionDeviceId() != null) {
                if ((mConnectionManager.getActiveProjectionDeviceId().equals(device.getAddress()))
                        || isWirelessCpWifeModeSupportedDeviceActive()) {
                    stopActiveProjection();
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connect Btsa called for same "
                            + "device, disconnecting projection");
                    sLogUtility.info(DeviceManagerServiceLogIds.BTSA_CONNECT_CALLED_FOR_SAME_DEVICE);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connect Btsa called for "
                            + "different device");
                    sLogUtility.info(DeviceManagerServiceLogIds.BTSA_CONNECT_CALLED_FOR_DIFFERENT_DEVICE);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to check and hide carlife screen when call status changes
     */
    public void checkAndCloseCarlifeScreen() {
        TraceLog.entryLog();
        boolean isCarlifeScreenShowing = mHeadUnitTopActivityListener.isProjectionScreenShowing();
        mCarLifeScreenHideStatus = false;
        if (isCarlifeActive() && isCarlifeScreenShowing) {
            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    mEventProducer.sendBroadcastToHmi();
                }
            }, DeviceServiceConstants.SWITCH_DELAY_HMI);

            mCarLifeScreenHideStatus = true;
            mConnectionServiceManagerCallbacks.setScreenTransitionStatus(false);
            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    // hide projection screen and switch to native ui
                    Intent dMmIntent =  createExplicitIntentForDmm();
                    mContext.sendBroadcast(dMmIntent);
                    sLogUtility.info(DeviceManagerServiceLogIds.TIMER_EXPIRED_AND_SWITCHED_TO_NATIVE);
                }
            }, DeviceServiceConstants.SWITCH_DELAY);

            sLogUtility.info(DeviceManagerServiceLogIds.CPM_SHOW_OR_HIDE_PROJ_SWITCHED_TO_NATIVE);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "Carlife is not active or not showing ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if carlife is active or not
     * @return boolean : Status of carlife
     */
    public boolean isCarlifeActive() {
        TraceLog.entryLog();
        boolean status = false;
        if (mConnectionManager != null) {
            List<DeviceInformation> activeProjectionList = mConnectionManager.getActiveProjectionList();
            if (activeProjectionList != null && activeProjectionList.size()
                    >= DeviceServiceConstants.CONST_MIN_ACTIVE_PROJECTION_COUNT) {
                for (DeviceInformation deviceInformation : activeProjectionList) {
                    if (deviceInformation != null) {
                        Set<String> activeCapabilities = deviceInformation.getActiveCapabilities();
                        if (activeCapabilities != null && (activeCapabilities.contains(
                                DeviceConstants.Capability.CARLIFE))) {
                            status = true;
                        }
                    }
                }
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "Carlife status = " + status);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_IS_CARLIFE_ACTIVE, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to check if wireless CP active and it's wifi CP supported is 2.4 GHz
     * @return boolean : Status for the same.
     */
    public boolean isWirelessCpWifeModeSupportedDeviceActive() {
        TraceLog.entryLog();
        boolean status = false;
        boolean isWirelessCpActive = isWirelessCpActive();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isWirelessCpActive"
                + isWirelessCpActive);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_IS_WIRELESS_CP_ACTIVE, isWirelessCpActive);
        if (mConnectionManager != null) {
            int wirelessCpWifiMode = mConnectionManager.getSupportedWifiMode();
            if (isWirelessCpActive
                    && (wirelessCpWifiMode == DeviceServiceConstants.WIRELESS_CP_SUPPORTED_WIFI_MODES_1
                    //CACDF-115496 : Dealer mode developer setting for WiFi 2.4GHz value
                    || wirelessCpWifiMode == DeviceServiceConstants.WIRELESS_CP_SUPPORTED_WIFI_MODES_2)) {
                status = true;
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_CONN_MGR_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.PROJECTION_PROXY_CONN_MGR_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "isWirelessCpWifeModeSupportedDeviceActive status"
                        + status);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_IS_WIRELESS_CP_ACTIVE_WIFI_MODE_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to check if wireless CP active or not.
     * @return boolean : Status for the same.
     */
    private boolean isWirelessCpActive() {
        TraceLog.entryLog();
        boolean isWirelessCpActive = false;
        if (mConnectionManager != null) {
            List<DeviceInformation> activeProjectionList = mConnectionManager
                    .getActiveProjectionList();
            if (activeProjectionList != null && activeProjectionList.size()
                    >= DeviceServiceConstants.CONST_MIN_ACTIVE_PROJECTION_COUNT) {
                for (DeviceInformation deviceInformation : activeProjectionList) {
                    if (deviceInformation != null) {
                        Set<String> activeCapabilities = deviceInformation.getActiveCapabilities();
                        if (activeCapabilities != null && (activeCapabilities.contains(
                                DeviceConstants.Capability.WIFI_CARPLAY))) {
                            isWirelessCpActive = true;
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_NO_ACT_PROJECTIONS);
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isWirelessCpActive"
                + isWirelessCpActive);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_IS_WIRELESS_CP_ACTIVE, isWirelessCpActive);
        TraceLog.exitLog();
        return isWirelessCpActive;

    }

    /**
     * @brief Method used to get carlife active deviceId
     * @return String : DeviceId
     */
    public String getCarlifeActiveDevice() {
        TraceLog.entryLog();
        String deviceId = null;
        List<DeviceData> carLifeList = getProjectionConnectedDeviceList(DeviceConstants
                .PROFILE_CAR_LIFE);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "carLifeList " + carLifeList);
        for (DeviceData deviceData : carLifeList) {
            if (deviceData != null) {
                deviceId = deviceData.getDeviceId();

            }
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_IS_CARLIFE_ACTIVE_DEVICE_ID,
                deviceId);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "carlife Active DeviceId = [" + deviceId + "]");
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief Method used to show Call screen
     * @param deviceId :  Device id
     * @param callScreenTransitionStatus : Call screen show status.
     */
    public void checkAndBringClScreenToFront(String deviceId, boolean callScreenTransitionStatus) {
        TraceLog.entryLog();
        boolean isPhoneScreenCurrentlyShowing = mHeadUnitTopActivityListener
                .isPhoneScreenCurrentlyShowing();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "mCarLifeScreenHideStatus " + mCarLifeScreenHideStatus
                            + "tab switch status "  + callScreenTransitionStatus
                            + "isPhoneScreenCurrentlyShowing"
                            + isPhoneScreenCurrentlyShowing
                            + "deviceId" + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_CARLIFE_SCREEN_HIDE_STATUS,
                mCarLifeScreenHideStatus);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_TAB_SWITCH_STATUS,
                callScreenTransitionStatus);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "callTerminated mCarLifeScreenHideStatus ="
                + mCarLifeScreenHideStatus);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "callTerminated tabSwitchStatus"
                + callScreenTransitionStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.PP_IS_PHONE_SCRN_SHOWING,
                isPhoneScreenCurrentlyShowing);
        //CACAQ-10631 : Carlife - Show CL HMI on native call screen termination
        if (mCarLifeScreenHideStatus && isPhoneScreenCurrentlyShowing && !callScreenTransitionStatus) {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_SHOW_CL_SCREEN);
            mDmConnectionManager.showMirrorHmi(DeviceConstants.ProjectionLastMode
                        .MIRROR_DEFAULT);
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.PP_TAB_SWITCHED);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "tab switched  ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify favorite device changes when CP is active.
     */
    public void checkAndNotifyFavoriteChangeStatusToDmm() {
        TraceLog.entryLog();
        if (getActiveProjectionProfile() == DeviceConstants.PROFILE_CAR_PLAY) {
            mDmConnectionManager.notifyChangeFavorite();
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "carplay not active");
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_CARPLAY_NOT_ACTIVE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Return last active projection capability
     * @param deviceId : Device Id of a device
     * @return last active projection capability for the device
     */
    public String getLastActiveProjectionCapability(int deviceId) {
        sLogUtility.info(DeviceManagerServiceLogIds.PP_GET_LAST_ACTIVE_PROJECTION, mLastActiveProjectionMap.toString());
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mLastActiveProjectionMap = ["
                + mLastActiveProjectionMap.toString() + "]");
        return mLastActiveProjectionMap.get(deviceId);
    }

    /**
     * @brief Set last active projection capability
     * @param deviceId : Device id
     * @param activeCapability : Active projection capability
     */
    public void updateLastActiveProjectionCapability(int deviceId, String activeCapability) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PP_DEVICE_ID + deviceId + "]");
        if (activeCapability != null && !activeCapability.isEmpty()) {
            // Set last active projection capability for the device in map
            mLastActiveProjectionMap.put(deviceId, activeCapability);
        } else if (mLastActiveProjectionMap.get(deviceId) != null) {
            // Projection became inactive. Remove device from map
            mLastActiveProjectionMap.remove(deviceId);
        } else {
            // Projection not started for device yet. Do not update map.
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mLastActiveProjectionMap = ["
                + mLastActiveProjectionMap.toString() + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.PP_UPDATE_LAST_ACTIVE_PROJECTION, mLastActiveProjectionMap.toString());
    }

    /**
     * @brief Method used to check and add projection device to excluded list.
     * @param deviceData : Instance of {@link DeviceData}
     * @param lastActiveCap : Last active capability
     */
    public void handleProjectionDisconnection(DeviceData deviceData, String lastActiveCap) {
        TraceLog.entryLog();
        if (mConnectionManager != null && deviceData != null) {
            int connectionManagerId = deviceData.getConnectionManagerDevId();
            sLogUtility.info(DeviceManagerServiceLogIds.PP_HANDLE_PROJECTION_DISCONNECTION, connectionManagerId);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "handleProjectionDisconnection "
                    + PP_CONN_MGR_ID + connectionManagerId + "]");
            DeviceInformation deviceInformation = mConnectionManager.getDeviceInfo(connectionManagerId);
            if (deviceInformation != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.PP_HANDLE_PROJECTION_DISCONNECTION_LAST_CAP, lastActiveCap);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "lastActiveCap = [" + lastActiveCap + "]");
                String errorCode = deviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.OSC_ERROR_CODE);
                sLogUtility.info(DeviceManagerServiceLogIds.PP_HANDLE_PROJECTION_DISCONNECTION_ERROR_CODE, errorCode);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "errorCode = [" + errorCode + "]");
                String linkStatus = deviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.OSC_LINK_STATUS);
                sLogUtility.info(DeviceManagerServiceLogIds.PP_HANDLE_PROJECTION_DISCONNECTION_LINK_STATUS, linkStatus);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "linkStatus = [" + linkStatus + "]");
                // Checks if device contains Wifi_AA capability
                boolean isWifiAaSupported = deviceInformation.getCapabilities()
                        .contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO);
                sLogUtility.info(DeviceManagerServiceLogIds.PP_HANDLE_PROJECTION_DISCONNECTION_WIFI_AA_SUPPORT,
                        isWifiAaSupported);

                // CACDF-19945 : Added CP to exclude device projection auto-connection
                // by checking errorCode value and linkStatus value
                if ((DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO.equals(lastActiveCap)
                        || DeviceServiceConstants.Capability.ANDROID_AUTO.equals(lastActiveCap)
                        || DeviceServiceConstants.Capability.WIFI_CARPLAY.equals(lastActiveCap)
                        || DeviceServiceConstants.Capability.CARPLAY.equals(lastActiveCap))
                        && String.valueOf(DeviceServiceConstants.DeviceInfo.ERROR_USER_SELECT_DISCONNECT)
                        .equals(errorCode) && (String.valueOf(DeviceServiceConstants.DeviceInfo
                        .LINK_STATUS_DEACTIVATING).equals(linkStatus) || String.valueOf(DeviceServiceConstants
                        .DeviceInfo.LINK_STATUS_CONNECT_FAILED).equals(linkStatus))) {
                    // Projection disconnected by user from MD side. Do not attempt auto-connection.
                    sLogUtility.info(DeviceManagerServiceLogIds.PP_HANDLE_PROJECTION_DISCONNECTION_AUTO_CON_DISABLED,
                            connectionManagerId);
                    setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_ONE);
                } else if (DeviceServiceConstants.Capability.ANDROID_AUTO.equals(lastActiveCap)
                    && String.valueOf(DeviceServiceConstants.DeviceInfo.LINK_STATUS_DEACTIVATING).equals(linkStatus)
                    && String.valueOf(DeviceServiceConstants.DeviceInfo.NO_ERROR_CODE).equals(errorCode)
                    && !isProjectionStoppedByDm(deviceData.getDeviceId())
                    && deviceData.getProfileEnableStatus().get(DeviceConstants.PROFILE_ANDROID_AUTO)
                    && isWifiAaSupported) {
                    // Projection disconnected by unplugging. Allow Wifi AA auto-connection.
                    sLogUtility.info(DeviceManagerServiceLogIds.PP_HANDLE_PROJECTION_DISCONNECTION_AUTO_CONN_ENABLED,
                            connectionManagerId);
                    setLastActiveProjectionDevice(connectionManagerId);
                    //CACDF-68495 Need to remove from excluded list. Allow Wifi AA auto-connection.
                    mConnectionServiceManagerCallbacks.addToExcludedList(deviceData.getDeviceId(),
                            DeviceConstants.ConnectionState.CONNECTED);
                } else if ((DeviceServiceConstants.Capability.ANDROID_AUTO.equals(lastActiveCap)
                        || DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO.equals(lastActiveCap))
                        && String.valueOf(DeviceServiceConstants.DeviceInfo.ERROR_PING_TIMEOUT).equals(errorCode)) {
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .PP_HANDLE_PROJECTION_DISCONNECTION_ERROR_PING_TIMEOUT, connectionManagerId);
                    mConnectionManager.setPingTimeOutErrorReceived(true);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection not disconnected by user");
                    sLogUtility.info(DeviceManagerServiceLogIds.PP_HANDLE_PROJECTION_DISCONNECTION_NOT_HANDLED);
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceInformation is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.PP_HANDLE_PROJECTION_DISCONNECTION_NULL_DEVICE_INFO);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PP_DEVICE_DATA_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.PP_HANDLE_PROJECTION_DISCONNECTION_NULL_DEVICE_DATA);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Checks whether a device's projection was stopped from DM
     * @param deviceId : BT address of a device
     * @return true if device's projection is stopped by DM
     */
    private boolean isProjectionStoppedByDm(String deviceId) {
        boolean isProjectionStoppedByDm = mConnectionServiceManagerCallbacks.isAddedToExcludedList(deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.PP_IS_PROJECTION_STOPPED_BY_DM,
                isProjectionStoppedByDm + " - " + deviceId);
        return isProjectionStoppedByDm;
    }

    /**
     * @brief Method used to reset last active projection device value.
     * @param deviceId : device id for the same.
     */
    public void checkAndSetLastActiveProjectionDevice(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Another device deleted:"
                + "deviceId: " + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CHCK_LST_PRJN_DEV_ID,
                deviceId);
        DeviceData deviceData = mConnectionServiceManagerCallbacks.getDeviceData(deviceId);
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checkAndSetLastActiveProjectionDevice"
                    + "deviceData: " + deviceData.toString());
            int connManagerId = deviceData.getConnectionManagerDevId();
            int lastActiveProjectionDevice = getLastActiveProjectionDevice();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "checkAndSetLastActiveProjectionDevice: connManagerId: " + connManagerId
                            + "lastActiveProjectionDevice: " + lastActiveProjectionDevice);
            sLogUtility.info(DeviceManagerServiceLogIds.CHCK_LST_PRJN_CONN_MNGR_ID,
                    connManagerId);
            sLogUtility.info(DeviceManagerServiceLogIds.CHCK_LST_PRJN_CONN_LAST_PRJN_DEV,
                    lastActiveProjectionDevice);
            if (lastActiveProjectionDevice == connManagerId) {
                setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_TWO);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Another device deleted:"
                        + connManagerId);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CHCK_LST_PRJN_CONN_MNGR_DEVICE_DATA_NULL);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    PP_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get User Requested Projection profile.
     * @return int : Return User Requested Projection profile type.
     */
    public int getUserRequestedProjectionProfile() {
        TraceLog.entryLog();
        int userRequestedProjectionProfile = DeviceServiceConstants.INDEX_MINUS_ONE;
        if (mUserRequestedProjection != null) {
            userRequestedProjectionProfile = mUserRequestedProjection.getProfileType();
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getUserRequestedProjectionProfile"
                    + " mUserRequestedProjection is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.PP_USER_REQUESTED_PROJECTION_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getUserRequestedProjectionProfile "
                + userRequestedProjectionProfile);
        sLogUtility.info(DeviceManagerServiceLogIds.PP_USER_REQUESTED_PROJECTION_PROFILE,
                userRequestedProjectionProfile);
        TraceLog.exitLog();
        return userRequestedProjectionProfile;
    }

    /**
     * @brief Method to send projection switch intent to DMM
     * @param intentAction : intent action
     */
    public void sendSwitchIntentToDmm(String intentAction) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.PP_CL_SWITCH_BROADCAST_SEND_ACTION,
                intentAction);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "sendSwitchIntentToDMM "
                + intentAction);
        if (mContext != null) {
            mContext.sendBroadcast(new Intent(intentAction), DeviceServiceConstants
                    .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "sendSwitchIntentToDMM "
                    + "mContext is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.PP_SEND_SWITCH_INTENT_TO_DMM_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify BT support to DMM
     * @param deviceId : Id of device
     */
    public void notifyBtSupportToDmm(String deviceId) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "notifyBtSupportToDmm " + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.PP_NOTIFY_BT_SUPPORT_TO_DMM, deviceId);
        if (deviceId != null && mPairedDeviceListMap.getDeviceData(deviceId) != null && mDmConnectionManager != null) {
            DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
            int connectionManagerId = deviceData.getConnectionManagerDevId();
            List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
            mDmConnectionManager.notifyBtSupport(connectionManagerId, supportingProfiles);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.PP_NOTIFY_BT_SUPPORT_TO_DMM_INVALID);
        }
    }

    /**
     * @brief Checks if a device is currently available for wired AndroidAuto or CarPlay.
     * @param deviceId : DeviceId of device
     * @return boolean : true if wired capability is available
     */
    public boolean isCurrentlyWiredCapable(int deviceId) {
        boolean isCurrentlyWiredCapable = false;
        if (mConnectionManager != null) {
            DeviceInformation deviceInfo = mConnectionManager.getDeviceInfo(deviceId);
            if (deviceInfo != null && deviceInfo.getCapabilities() != null) {
                Set<String> capabilities = deviceInfo.getCapabilities();
                isCurrentlyWiredCapable = (capabilities.contains(DeviceServiceConstants.Capability.CARPLAY)
                        || capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)
                        //CACDF-108852 : IPOD and MTP capable device should not be removed
                        || capabilities.contains(DeviceServiceConstants.Capability.IPOD)
                        || capabilities.contains(DeviceServiceConstants.Capability.MTP));
            } else {
                // deviceInfo is null
                sLogUtility.warn(DeviceManagerServiceLogIds.PP_IS_CURRENTLY_WIRED_CAPABLE, PP_DEV_INFO_IS_NULL);
            }
        } else {
            // mConnectionManager is null
            sLogUtility.warn(DeviceManagerServiceLogIds.PP_IS_CURRENTLY_WIRED_CAPABLE, PP_CONN_MGR_IS_NULL);
        }
        String params = PP_CONN_MGR_ID + deviceId + isCurrentlyWiredCapable;
        sLogUtility.info(DeviceManagerServiceLogIds.PP_IS_CURRENTLY_WIRED_CAPABLE, params);
        return isCurrentlyWiredCapable;
    }

    /**
     * @brief Notify call State to DMM
     * @param isCallActive : represent CallActive state
     */
    public void notifyCallStateToDmm(boolean isCallActive) {
        TraceLog.entryLog();
        if (mDmConnectionManager != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "PP notifyCallStateToDMM " + isCallActive);
            sLogUtility.info(DeviceManagerServiceLogIds.PP_NOTIFY_CALL_STATE_TO_DMM, isCallActive);
            mDmConnectionManager.notifyCallStateToDmm(isCallActive);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.PP_DMCONNECTION_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used by DMM to notify OOB pairing
     * @param startOobPairingCallback : instance of IStartOobPairingCallback
     * @param deviceId : DeviceId of the device which OOB pairing started
     * @param leastUsedDevice : device Id of least used device
     */
    public void startOoBPairing(IStartOobPairingCallback startOobPairingCallback,
                                int deviceId, String leastUsedDevice) {
        sLogUtility.info(DeviceManagerServiceLogIds.PP_START_OOB_PAIRING, deviceId);
        if (mConnectionManager != null) {
            mStartOobPairingCallback = startOobPairingCallback;
            DeviceData deviceData = mPairedDeviceListMap.getDeviceDataFromConnMgrDevId(deviceId);
            DeviceInformation deviceInfo = mConnectionManager.getDeviceInfo(deviceId);
            if (DeviceUtility.isType2TempDevice(deviceData) && leastUsedDevice != null) {
                if (deviceInfo != null) {
                    //FRCR 1424:If startOobPairing API triggered and Max device reached show max device popup
                    sLogUtility.info(DeviceManagerServiceLogIds.PP_MAX_DEVICE_PAIRED);
                    boolean isPopupShown = mConnectionManager.showMaxDevicePairedPopup(String.valueOf(deviceId));
                    sLogUtility.info(DeviceManagerServiceLogIds.PP_MAX_DEVICE_PAIRED_POPUP_SHOWN, isPopupShown);
                    if (!isPopupShown) {
                        startOobPairingCallback(true, deviceId);
                    }
                } else {
                    //FRCR 1424:If type 2 device info is null, we should call startOobPairingCallback as false.
                    startOobPairingCallback(false, deviceId);
                    sLogUtility.warn(DeviceManagerServiceLogIds.PP_TYPE2_DEVICE_INFO_NULL);
                }
            } else {
                //check max device paired when OOB pairing callback received
                // for not type 2 devices
                //CACDF-149885:CP request flag is checked with max paired condition
                // to send false response to DVM if DVM notified the confirmation request
                // to DM to continue OOB pairing before CP projection gets connected
                // during max device case
                if (deviceData != null
                        && deviceData.getCpProjectionRequestCalledMaxDevice()
                        && leastUsedDevice != null) {
                    sLogUtility.info(DeviceManagerServiceLogIds.PP_IS_MAX_PAIRED_TRUE);
                    startOobPairingCallback(false, deviceId);
                } else {
                    //FRCR 1424:If device is not type 2 device and max device
                    // condition not reached, we should call
                    // startOobPairingCallback as true.
                    startOobPairingCallback(true, deviceId);
                }
            }
        } else {
            // mConnectionManager is null
            sLogUtility.warn(DeviceManagerServiceLogIds.PP_CONN_MGR_IS_NULL);
        }
    }

    /**
     * @brief Function used by DM to notify OOB pairing callback to DMM
     * @param status : true to continue oob pairing
     * @param deviceId : DeviceId of the device which OOB pairing started
     */
    public void startOobPairingCallback(boolean status, int deviceId) {
        sLogUtility.info(DeviceManagerServiceLogIds.PP_START_OOB_PAIRING_CALLBACK, status);
        if (mStartOobPairingCallback != null) {
            try {
                mStartOobPairingCallback.callback(status, deviceId);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("startOobPairingCallbackException", e);
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .PP_START_OOB_PAIRING_CALLBACK_EXCEPTION, "" + e.getMessage());
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.PP_START_OOB_PAIRING_CALLBACK_NULL);
        }
    }

    /**
     * @brief Function used to identify device is Ipod Device
     * @param deviceId : Represents the device id
     * @return boolean : true if device is Ipod
     */
    public boolean isIpodDevice(int deviceId) {
        TraceLog.entryLog();
        boolean isIpod = false;
        if (mPairedDeviceListMap != null) {
            DeviceData deviceData = mPairedDeviceListMap.getDeviceDataFromConnMgrDevId(deviceId);
            if (deviceData != null && (deviceData.getBluetoothAddress() == null
                    || deviceData.getBluetoothAddress().isEmpty())
                    && deviceData.getSupportingProfiles().size() == DeviceServiceConstants.DEVICE_LIST_SIZE_ONE
                    && deviceData.getSupportingProfiles().contains(DeviceConstants.PROFILE_IPOD)) {
                sLogUtility.info(DeviceManagerServiceLogIds.PP_IS_IPOD_DEVICE_ID, deviceId);
                isIpod = true;
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.PP_PAIRED_LIST_MAP_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.PP_IS_IPOD_DEVICE, isIpod);
        TraceLog.exitLog();
        return isIpod;
    }

    /**
     * @brief Function used to identify device is Ipod Device from Device Information
     * @param deviceInfo : Instance of DeviceInformation
     * @return boolean : true if device is Ipod
     */
    public boolean isIpodDeviceInfo(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        boolean isIpod = false;
        if (mConnectionManager != null && deviceInfo != null) {
            Set<String> capabilities = deviceInfo.getCapabilities();
            String bluetoothAddress = mConnectionManager.getBluetoothAddress(deviceInfo);
            sLogUtility.info(DeviceManagerServiceLogIds.PP_IS_IPOD_DEVICE_CAPABILITIES, "" + capabilities);
            if ((bluetoothAddress == null
                    || bluetoothAddress.isEmpty())
                    && capabilities != null
                    && capabilities.size() == DeviceServiceConstants.DEVICE_LIST_SIZE_ONE
                    && capabilities.contains(DeviceServiceConstants.Capability.IPOD)) {
                isIpod = true;
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds.PP_NOT_IS_IPOD_DEVICE_INFO);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.PP_IS_IPOD_DEVICE_INFO_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.PP_IS_IPOD_DEVICE_INFO, isIpod);
        TraceLog.exitLog();
        return isIpod;
    }

    /**
     * @brief Method to get the projection connection status of merged device
     * @param deviceData : DeviceData instance.
     * @return int : connection status of device
     */
    public int getProjectionProfileConnectionStatus(DeviceData deviceData) {
        TraceLog.entryLog();
        int connectionStatus = DeviceConstants.ConnectionState.INVALID;
        if (deviceData != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROJECTION_CONNECTION_STATUS_DEVICE_DATA,
                    deviceData.toString());
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            if (profileMap != null) {
                if ((profileMap.get(DeviceConstants.PROFILE_ANDROID_AUTO)
                        == DeviceConstants.ConnectionState.CONNECTED)
                        || (profileMap.get(DeviceConstants.PROFILE_CAR_PLAY)
                        == DeviceConstants.ConnectionState.CONNECTED)) {
                    connectionStatus = Constants.SUCCESS_STATUS;
                }
            }
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROJECTION_CONNECTION_STATUS,
                connectionStatus);
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Method to update supporting profiles if any capability changed
     * @param deviceInfo : Instance of DeviceInformation.
     */
    public void updateSupportingProfiles(DeviceInformation deviceInfo) {
        if (deviceInfo != null) {
            DeviceData deviceData = mConnectionServiceManagerCallbacks.getDeviceDataFromDevId(deviceInfo.getId());
            boolean isSupportingProfileRemoved = false;
            Set<String> capabilities = deviceInfo.getCapabilities();
            if (deviceData != null
                    && capabilities != null && !capabilities.isEmpty()) {
                sLogUtility.info(DeviceManagerServiceLogIds.PP_UPDATE_SUPPORTING_PROFILES_CAPABILITIES,
                        capabilities.toString());
                String deviceId = deviceData.getDeviceId();
                List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
                sLogUtility.info(DeviceManagerServiceLogIds.PP_UPDATE_SUPPORTING_PROFILES,
                        supportingProfiles.toString());
                // CACDF-164436 : Remove supporting profile if AA profile is
                // available for CP device and vice versa for AA device.
                if ((capabilities.contains(DeviceServiceConstants.Capability.CARPLAY)
                        || capabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)
                        || capabilities.contains(DeviceServiceConstants.Capability.IPOD))
                        && supportingProfiles.contains(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                    supportingProfiles.remove(Integer.valueOf(DeviceConstants.PROFILE_ANDROID_AUTO));
                    isSupportingProfileRemoved = true;
                } else if ((capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)
                        || capabilities.contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)
                        || capabilities.contains(DeviceServiceConstants.Capability.MTP))
                        && supportingProfiles.contains(DeviceConstants.PROFILE_CAR_PLAY)) {
                    supportingProfiles.remove(Integer.valueOf(DeviceConstants.PROFILE_CAR_PLAY));
                    isSupportingProfileRemoved = true;
                } else {
                    // Do nothing.
                }
                sLogUtility.info(DeviceManagerServiceLogIds.PP_UPDATE_SUPPORTING_PROFILES_AFRER_UPDATE,
                        "supportingProfiles " + supportingProfiles.toString()
                                + " isSupportingProfileRemoved " + isSupportingProfileRemoved);
                if (isSupportingProfileRemoved) {
                    mConnectionServiceManagerCallbacks.setSupportedProfilesToDlm(deviceId, supportingProfiles);
                    deviceData.setSupportingProfiles(supportingProfiles);
                    mPairedDeviceListMap.put(deviceId, deviceData);
                    mEventProducer.notifyDeviceDataStatus(deviceData);
                    mEventProducer.notifySupportedProfilesChanged(deviceData);
                }
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds
                        .PP_UPDATE_SUPPORTING_PROFILES_CAPABILITIES_NULL_OR_EMPTY);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    "updateSupportingProfiles deviceInfo null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .PP_UPDATE_SUPPORTING_PROFILES_DEVICE_INFO_NULL);
        }
    }
}
