/**
 * @file      DeviceDetailsModel.java
 * @brief     Model class for Device details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.bluetooth.BluetoothProfile;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.common.HistoricalData;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.NoPhoneConnectedPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.TransferAndStartProjectionPopupHandler;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


/**
 * @brief This class is a model class used to handle device connection process.
 */
public class DeviceDetailsModel implements IDeviceDetailsModel, IPairingStatusObserver,
        IDeviceDataStatusObserver, IConnectionStatusObserver, IFavoriteStatusObserver,
        ISortedDeviceStatusObserver, IMultiPhoneStatusObserver, IPersonalAccountObserver,
        IAddDeviceButtonStatusObserver, IServiceLifeCycleStatusObserver, IMarketTypeChangeObserver,
        IGlobalDndOnPerDeviceObserver {


    /**
     * String constants for denoting log params
     */
    private static final String LOG_CON_MGR_ID = "connectionManagerId=";
    private static final String LOG_PROJ_ACTIVE_FOR_DEVICE = " isProjectionActiveForDevice=";

    /**
     * Singleton instance for IncomingCallModel
     */
    private static IDeviceDetailsModel sDeviceDetailsModel = null;

    /**
     * Singleton instance of CallDetailsModel.
     */
    private static ICallDetailsModel sCallDetailsModel = null;

    /**
     * Last viewed screenID.
     */
    private static int sLastViewedScreenId = PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE;

    /**
     * Constant value for Tracelog message.
     */
    private static final String PHONESERVICEINTERFACE_NULL = "mPhoneServiceInterface is null";

    /**
     * Instance of IConnectionChange interface
     */
    private IConnectionChange mConnectionChangeListener;

    /**
     * Instance of IActivePhoneChange interface
     */
    private IActivePhoneChange mActivePhoneChangeListener;

    /**
     * Instance of IFavoriteStatusChange interface
     */
    private IFavoriteStatusChange mFavoriteStatusChange;

    /**
     * Instance of IPersonalActStatusChange interface.
     */
    private IPersonalActStatusChange mPersonalActStatusChangeListener;

    /**
     * Instance of PhoneCallbackManagerModel
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * Singleton instance of IProjectionDetailsModel.
     */
    private IProjectionDetailsModel mProjectionDetailsModel;

    /**
     * IProfileDetailsModel instance
     */
    private IDeviceProfileDetailsModel mIProfileDetailsModel;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Stores the paired device name.
     */
    private String mPairedDeviceName;

    /**
     * Stores the device which is requested for Disconnect-replace device.
     */
    private String mIdRequestedForDisconnect = null;

    /**
     * Stores the connected requested device Id.
     */
    private HashMap<Integer, String> mConnectionRequestedDevice = new HashMap<>();

    /**
     * Stores the paired device details.
     */
    private DeviceData mPairedDeviceData;

    /**
     * Stores the pairing processing device Id.
     */
    private String mPairedDeviceId;

    /**
     * Stores the ssp pairing current state value.
     */
    private int mCurrentState;

    /**
     * Stores the ssp pairing previous state value.
     */
    private int mPreviousState;

    /**
     * String stores the active phone.
     */
    private String mActivePhone = null;

    /**
     * Boolean stores Inquiry dialog shown status.
     */
    private boolean mInquiryDialogStatus = false;

    /**
     * Device previous connection status.
     */
    private boolean mIsConnected = false;

    /**
     * Stores TBM Call status.
     */
    private int mTbmCallStatus = -1;

    /**
     * Stores TBM Call Type.
     */
    private int mTbmCallType = DeviceConstants.EPhoneCallType.NO_CALL;

    private boolean mIsUserRequestedSspCancel = false;

    /**
     * Popup Display status.
     */
    private boolean mDisplayStatus = false;

    /**
     * Data pool variables.
     */

    /**
     * Stores list of paired devices.
     */
    private Map<String, DeviceData> mPairedDeviceListMap = null;

    /**
     * Stores list of favorite devices Id's.
     */
    private List<String> mFavoriteDeviceList = null;

    /**
     * Stores the deviceId connected to Btsa.
     */
    private String mDeviceListDataForBtsa;

    /**
     * Stores the HeadUnit Name
     */
    private String mHeadUnitName = null;

    /**
     * Stores multi phone support status.
     */
    private Boolean mIsMultiPhoneSupportEnabled = null;

    /**
     * Stores Dnd status of the device.
     */
    private Boolean mDndStatus = null;

    /**
     * Stores list of sorted devices Id's.
     */
    private List<String> mSortedDeviceList = null;

    /**
     * Stores pairing status.
     */
    private boolean mPairingStatus = false;

    /**
     * Stores Device ID when user selects.
     */
    private String mUserSelectedId = null;

    /**
     * Stores screen Id of connection requested screen.
     */
    private int mConnectionRequestedScreenId;

    /**
     * Stores device details which need to connect.
     */
    private DeviceData mDeviceDataToConnect = null;

    /**
     * Add device button state. Default it is enabled.
     */
    private boolean mAddDeviceButtonState = true;

    /**
     * Variable use to store the settings popup status.
     */
    private boolean mSettingPopupStatus = false;

    /**
     * Variable use to store the No Phone Connected popup status.
     */
    private boolean mNoPhoneConnectedPopupStatus = false;

    /**
     * Variable use to store the Siri Not Available popup status.
     */
    private boolean mSiriNotAvailableStatus = false;

    /**
     * Variable use to store the contact info popup status.
     */
    private boolean mContactInfoPopupStatus = false;

    /**
     * Variable use to store the Avrcp connection status.
     */
    private boolean mIsAvrcpConnected = false;

    /**
     * Variable use to store the A2dp connection status.
     */
    private boolean mIsA2dpConnected = false;

    /**
     * Stores list of connected devices for each profile.
     */
    private Map<Integer, HashMap<String, DeviceData>> mConnectedProfileMap = new ConcurrentHashMap<>();

    /**
     * Stores list of connected devices Details (Battery, Signal etc) for each device.
     */
    private Map<String, DeviceData> mConnectedDeviceDetailsList = new HashMap<>();
    /**
     * Stores siri eyes status.
     */
    private boolean mSiriStatus;

    /**
     * Stores tune knob subscription status.
     */
    private boolean mIsAlreadySubscribed;

    /**
     * Stores id of device with active call.
     */
    private String mActicecalldevice = null;

    /**
     * Variable to denote Pairing progress status.
     */
    private boolean mPairingProgressShowStatus;

    /**
     * Variable to store phone screens showing status.
     */
    private boolean mIsPhoneScreenShowing;

    /**
     * Represents market Area.
     */
    private int mMarketArea = PhoneHmiConstants.INVALID_TYPE;

    /**
     * Stores global DND status.
     */
    private Boolean mGlobalDndStatus = null;

    /**
     * @brief Constructor used to set deviceDetails model object.
     */
    private DeviceDetailsModel() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mProjectionDetailsModel = ProjectionDetailsModel.getInstance();
        sCallDetailsModel = CallDetailsModel.getInstance();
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
     * @brief This method is used to get the singleton instance of DeviceDetailsModel.
     * @return DeviceDetailsModel : Instance of device details model
     */
    public static synchronized IDeviceDetailsModel getInstance() {
        TraceLog.entryLog();
        if (sDeviceDetailsModel == null) {
            sDeviceDetailsModel = new DeviceDetailsModel();
        }
        TraceLog.exitLog();
        return sDeviceDetailsModel;
    }

    /**
     * @brief Method used to set call status change listener object.
     * @param listener : Model interface reference to update device details from model to
     *                  presenter.
     */
    public void setConnectionChangeListener(IConnectionChange listener) {
        TraceLog.entryLog();
        mConnectionChangeListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set active phone change listener object.
     * @param listener : Model interface reference to update device details from model to
     *                  presenter.
     */
    public void setActivePhoneChangeListener(IActivePhoneChange listener) {
        TraceLog.entryLog();
        mActivePhoneChangeListener = listener;
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to set personal account status change listener object.
     * @param listener : Model interface reference to update status changes from model to
     *                   presenter.
     */
    public void setPersonalActStatusChangeListener(IPersonalActStatusChange listener) {
        TraceLog.entryLog();
        mPersonalActStatusChangeListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @return boolean : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public boolean getAddDeviceButtonState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mAddDeviceButtonState;
    }

    /**
     * @brief Method used to set device favorite status change listener object.
     * @param listener : Model interface reference to update favorite details from model to
     *                  presenter.
     */
    public void addFavoriteDeviceChangedListener(IFavoriteStatusChange listener) {
        TraceLog.entryLog();
        mFavoriteStatusChange = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set profile status change listener object.
     * @param listener : Model interface reference to update profile details from model to
     *                  presenter.
     */
    public void addProfileStatusChangedListener(IDeviceProfileDetailsModel listener) {
        TraceLog.entryLog();
        mIProfileDetailsModel = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to add listener from connected device.
     */
    @Override
    public void addListener() {
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_PAIRING_STATUS_OBSERVER,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_PAIRED_DEVICE_LIST_CHANGED,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_FAVORITE_DEVICE_LIST_CHANGED,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_SORTED_DEVICE_LIST_CHANGED,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_MULTI_PHONE_SUPPORT_STATUS,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_ACTIVE_PHONE_CHANGED,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_ADD_DEVICE_BUTTON_STATE_CHANGED,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_ON_APP_STOP_STATUS,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_MARKET_TYPE_CHANGED,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_GLOBAL_DND_UPON_PER_DEVICE,
                this);
    }

    /**
     * @brief Overridden function used to remove listener from connected device.
     */
    @Override
    public void removeListener() {
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_PAIRING_STATUS_OBSERVER,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_PAIRED_DEVICE_LIST_CHANGED,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_FAVORITE_DEVICE_LIST_CHANGED,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_SORTED_DEVICE_LIST_CHANGED,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_MULTI_PHONE_SUPPORT_STATUS,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_ACTIVE_PHONE_CHANGED,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_ADD_DEVICE_BUTTON_STATE_CHANGED,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_ON_APP_STOP_STATUS,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_MARKET_TYPE_CHANGED,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_GLOBAL_DND_UPON_PER_DEVICE,
                this);
    }

    /**
     * @brief Method to update siri eyes status
     * @param status : contains siri eyes status info
     */
    @Override
    public void setSiriStatus(boolean status) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "siri eyes free status_model"
                + status);
        mSiriStatus = status;
    }

    /**
     * @brief Method used to resetBindRequest status
     */
    @Override
    public void resetBindRequestStatus() {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.resetBindRequestStatus();
        }
        if (mDeviceServiceInterface != null) {
            mDeviceServiceInterface.resetBindRequestStatus();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify bond state changed as Bond bonded
     * @param deviceId : Device Id of bond bonded device
     */
    @Override
    public void notifyBondBonded(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Bonded_Dev_Id : " + deviceId);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_BONDED_DEVICE_ID, deviceId);
        setIsAvrcpConnected(false);
        setIsA2dpConnected(false);
        //Fix for CACDF-57274, Only during pairing sequences, BTSA value should be set.
        mLogUtility.info(PhoneHmiLogIds.PHONE_SSP_BONDED_PAIRING_PROGRESS,
                mPairingProgressShowStatus);
        if (mPairingProgressShowStatus) {
            mDeviceListDataForBtsa = deviceId;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Bonded_mDeviceListDataForBtsa" + mDeviceListDataForBtsa);
            if (mDeviceListDataForBtsa != null) {
                mLogUtility.info(PhoneHmiLogIds.BOND_BONDED_DEVICELISTFORBTSA, mDeviceListDataForBtsa);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Bonded_mDeviceListDataForBtsa is null");
                mLogUtility.warn(PhoneHmiLogIds.DDM_BB_DEVICELISTFORBTSA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify HeadUnit Name
     * @param huName : represents the HeadUnit Name
     */
    @Override
    public void notifyHeadUnitName(String huName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDM_HU_Name" + huName);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_HU_NAME, huName);
        mHeadUnitName = huName;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set phone screen showing status.
     * @param status : showing status.
     */
    @Override
    public void setPhoneScreenShowing(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setPhoneScreenShowing : " + status);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_SET_PHONE_SCREEN_SHOWING_STATUS, status);
        mIsPhoneScreenShowing = status;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether the phone module is showing or not.
     * @return boolean : Status for showing the screen.
     */
    @Override
    public boolean isPhoneScreenShowing() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isPhoneScreenShowing : "
                + mIsPhoneScreenShowing);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_IS_PHONE_SCREEN_SHOWING_STATUS, mIsPhoneScreenShowing);
        TraceLog.exitLog();
        return mIsPhoneScreenShowing;
    }

    /**
     * @brief Method for add or remove user connected devices
     * @param deviceId : represents device id
     * @param status : represents status
     */
    @Override
    public void userConnectedDevices(String deviceId, boolean status) {
        TraceLog.entryLog();
        mPhoneServiceInterface.userConnectedDevices(deviceId, status);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get paired device list.
     * @return List&lt;DeviceData&gt; : Returns the paired device list.
     */
    @NonNull
    @Override
    public List<DeviceData> getPairedDeviceList() {
        TraceLog.entryLog();
        Map<String, DeviceData> pairedDeviceListMap = getPairedDevicesListMap();
        List<DeviceData> deviceDataList = new ArrayList<>();
        if (pairedDeviceListMap != null) {
            deviceDataList = new ArrayList<>(pairedDeviceListMap.values());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pairedDeviceListMap "
                    + pairedDeviceListMap);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pairedDeviceListMap is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_GPDL_PAIRED_DVC_LIST_MAP_NULL);
        }
        mLogUtility.info(PhoneHmiLogIds.PH_DDP_GET_PAIRED_DEVICE_LIST, deviceDataList.size());
        TraceLog.exitLog();
        return deviceDataList;
    }

    /**
     * @brief Method used to check the device connection status.
     * @return status : False if any device is in connecting or disconnecting state else returns
     *         true.
     */
    @Override
    public boolean isNotIntermediateConnectionStatusForAnyDevice() {
        TraceLog.entryLog();
        boolean status = true;
        List<DeviceData> deviceDataList = getPairedDeviceList();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceDataList.size() : "
                + deviceDataList.size());
        for (DeviceData deviceData : deviceDataList) {
            //getProfileMap() will not be empty.
            if (deviceData != null) {
                if (checkConnectionStatus(deviceData, PhoneHmiConstants.KEY_HFP_PROFILE)
                        || checkConnectionStatus(deviceData, PhoneHmiConstants.KEY_A2DP_PROFILE)
                        || checkConnectionStatus(deviceData, PhoneHmiConstants.KEY_CAR_PLAY_PROFILE)
                        || checkConnectionStatus(deviceData, PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE)
                        || checkConnectionStatus(deviceData, PhoneHmiConstants
                        .KEY_CAR_LIFE_PROFILE)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Setting false");
                    status = false;
                    break;
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceDataList is null");
                    mLogUtility.warn(PhoneHmiLogIds.DDM_INICSFAD_DVC_DATA_LIST_NULL);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .DEVICE_DETAILS_IS_NOT_INTERMEDIATE_DEVICE_DATA_NULL,
                        "DeviceDetailsModel_isNotIntermediateConnectionStatusForAnyDevice()_deviceData is null");
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connection progress : " + status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_CONNECTION_STATUS, status);
        // Fix for CACDF-108067 - sometimes connected/disconnected status is not properly
        // received in notifyProfileStatusChanged
        if (status) {
            mConnectionRequestedDevice = new HashMap<>();
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to check if the device is in connecting or disconnecting state.
     * @param deviceData : Instance of DeviceData.
     * @param profileType : Type of profile.
     * @return boolean : true if any device is in connecting or disconnecting state
     *         else returns false
     */
    private boolean checkConnectionStatus(@NonNull DeviceData deviceData, int profileType) {
        TraceLog.entryLog();
        boolean isConnectionProgress = false;
        int connecting;
        int disconnecting;

        if (profileType == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE
                || profileType == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE
                || profileType == PhoneHmiConstants.KEY_CAR_LIFE_PROFILE) {
            connecting = PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING;
            disconnecting = PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECTING;
        } else {
            connecting = PhoneHmiConstants.FUNCTION_STATE_CONNECTING;
            disconnecting = PhoneHmiConstants.FUNCTION_STATE_DISCONNECTING;
        }

        if (deviceData.getProfileMap().get(profileType) == connecting
                || deviceData.getProfileMap().get(profileType) == disconnecting) {
            isConnectionProgress = true;
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "in connected or disconnected state");
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_PROFILE_TYPE,
                new Integer[]{profileType, isConnectionProgress
                        ? PhoneHmiConstants.CONSTANT_ONE : PhoneHmiConstants.CONSTANT_ZERO});

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profileType : " + profileType
                + " connection progress : " + isConnectionProgress);
        TraceLog.exitLog();
        return isConnectionProgress;
    }

    /**
     * @brief This function returns the number of connected enabled devices.
     * @return int : Return the number of connected devices.
     */
    private int hfpConnctedEnabledCount() {
        TraceLog.entryLog();
        int connectedDeviceCount = PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO;
        List<DeviceData> devices = getConnectedEnabledDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
        if (devices != null) {
            connectedDeviceCount = devices.size();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DDM_GCEDC_DEVICES_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "nami_connectedEnabledDeviceCount "
                + connectedDeviceCount);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_MODEL_GET_CONNECTED_ENABLED_DEVICE_COUNT,
                connectedDeviceCount);
        TraceLog.exitLog();
        return connectedDeviceCount;
    }

    /**
     * @brief Overridden function used to update paired device list.
     */
    @Override
    public void updatePairedDeviceList() {
        TraceLog.entryLog();
        mPairedDeviceListMap = mDeviceServiceInterface.getPairedDeviceList();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DeviceDetailsMOdel_updatePairedDeviceList()_mPairedDeviceListMap  "
                + mPairedDeviceListMap);
        mLogUtility.info(PhoneHmiLogIds.DDM_MAP_UPDATED);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to update paired device list on device data status change.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void updatePairedDeviceListOnDeviceDataChange(DeviceData deviceData) {
        TraceLog.entryLog();
        //if paired list null, then need to fetch device list from service.
        getPairedDevicesListMap();
        if (deviceData != null && mPairedDeviceListMap != null) {
            String deviceId = deviceData.getDeviceId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id=> "
                    + deviceId);
            mLogUtility.info(PhoneHmiLogIds.PH_DDM_UPDATE_PAIRED_LIST_ON_DEVICE_DATA_CHNGD,
                    deviceData.toString());
            mPairedDeviceListMap.put(deviceId, deviceData);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_updatePairedDeviceListOnDeviceDataChange()_deviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_UPDLODDC_DVC_DATA_LIST_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DeviceDetailsModel_updatePairedDeviceListOnDeviceDataChange()_mPairedDeviceListMap "
                + mPairedDeviceListMap);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function to switch to device manager home screen after pairing
     *        success or failure
     */
    @Override
    public void startDiscoveryMode() {
        TraceLog.entryLog();
        mDisplayStatus = true;
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.onDiscoveryModeChanged(true);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_startDiscoveryMode mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_SDM_MCNNCTN_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to start device search
     */
    @Override
    public void startDeviceSearch() {
        if (mDeviceServiceInterface != null) {
            boolean startDeviceSearchStatus = mDeviceServiceInterface.startDeviceSearch();
            TraceLog.log(PhoneHmiConstants.TAG, "startDeviceSearchStatus - "
                    + startDeviceSearchStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_startDEviceSearch()_mDeviceServiceInterface is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_SDS_MDVC_SRVC_INTERFACE_NULL);
        }
    }

    /**
     * @brief Overridden function used to cancel discovery
     * @param closeButtonStatus : true if called on close button click
     */
    @Override
    public void cancelDiscovery(boolean closeButtonStatus) {
        if (mDeviceServiceInterface != null) {
            mDeviceServiceInterface.cancelDiscovery(closeButtonStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_cancelDiscovery()_mDeviceServiceInterface_is_null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_CD_MDVC_SRVC_INTERFACE_NULL);
        }
    }

    /**
     * @brief Overridden function used to create bond
     * @param deviceId : id of the device that needs to be bonded.
     */
    @Override
    public void createBond(String deviceId) {
        TraceLog.entryLog();
        if (mDeviceServiceInterface != null) {
            mDeviceServiceInterface.createBond(deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_createBond()_mDeviceServiceInterface null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_CB_MDVC_SRVC_INTERFACE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the popup display Status of Device Discovery Popup.
     * @return boolean : Return the popup display status.
     */
    @Override
    public boolean getDisplayStatus() {
        return mDisplayStatus;
    }


    /**
     * @brief Function used to set the popup display Status of Device Discovery Popup.
     * @param  status : contains the status of popup displayed.
     */
    @Override
    public void setDisplayStatus(boolean status) {
        mDisplayStatus = status;
    }

    /**
     * @brief Overridden function used to switch to device manager home screen.
     * @param requestAutoConnection : boolean to request autoconnection
     */
    @Override
    public void stopDiscoveryMode(boolean requestAutoConnection) {
        TraceLog.entryLog();
        mDisplayStatus = false;
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.onDiscoveryModeChanged(false);
            disableDiscoveryMode(requestAutoConnection);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_stopDiscoveryMode mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_STOP_DM_MCNNCTN_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to enable the bluetooth discovery mode of device.
     */
    @Override
    public void enableDiscoveryMode() {
        TraceLog.entryLog();
        mDeviceServiceInterface.startDiscoveryMode();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to disable the bluetooth discovery mode of device.
     * @param requestAutoConnection : boolean to request autoconnection
     */
    @Override
    public void disableDiscoveryMode(boolean requestAutoConnection) {
        TraceLog.entryLog();
        mDeviceServiceInterface.stopDiscoveryMode(requestAutoConnection);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get head unit device name.
     * @return String : head unit device name
     */
    @Override
    public String getHeadUnitDeviceName() {
        TraceLog.entryLog();
        String huName;
        //Need to fetch HU name from DM service only if mHeadUnitName is null.
        if (mHeadUnitName == null) {
            huName = mDeviceServiceInterface.getHeadUnitDeviceName();
        } else {
            huName = mHeadUnitName;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "HU Name:: " + huName);
        mLogUtility.info(PhoneHmiLogIds.DDM_HEADUNIT_NAME, "HU Name: " + huName);
        TraceLog.exitLog();
        return huName;
    }

    /**
     * @brief Overridden function used to notify ssp current state value.
     * @param currentState : To identify the current state is ssp cancel or not
     */
    @Override
    public void setCurrentState(boolean currentState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCurrentState : " + currentState);
        mIsUserRequestedSspCancel = currentState;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get current state is ssp cancel or not .
     * @return boolean : current state.
     */
    @Override
    public boolean getCurrentState() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCurrentState" + mIsUserRequestedSspCancel);
        return mIsUserRequestedSspCancel;
    }

    /**
     * @brief Method used to keep the lastviewed screen id.
     * @param lastViewedScreenId : Lastviewed screen id.
     */
    @Override
    public void setLastViewedScreen(int lastViewedScreenId) {
        sLastViewedScreenId = lastViewedScreenId;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sLastViewedScreenId : "
                + sLastViewedScreenId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_SET_LAST_VIEWED_SCREEN_ID, sLastViewedScreenId);
    }

    /**
     * @brief Method used to get the lastviewed screen id.
     * @return int : return lastviewed screen id.
     */
    @Override
    public int getLastViewedScreen() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sLastViewedScreenId : "
                + sLastViewedScreenId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_GET_LAST_VIEWED_SCREEN_ID, sLastViewedScreenId);
        return sLastViewedScreenId;
    }

    /**
     * @brief Overridden function used to stop pairing of device.
     * @param requestAutoConnection : boolean to request autoconnection
     */
    @Override
    public void stopPairing(boolean requestAutoConnection) {
        mDeviceServiceInterface.stopPairing();
        stopDiscoveryMode(requestAutoConnection);
    }

    /**
     * @brief Overridden function used to send SSP pairing request accept status.
     */
    @Override
    public void pairingSspAccept() {
        TraceLog.entryLog();
        mDeviceServiceInterface.pairingSspAccept();
        onPairingStatusChanged(PhoneConstants.IN_PROGRESS, mPairedDeviceData, true);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to send SSP pairing request reject status.
     */
    @Override
    public void pairingSspReject() {
        TraceLog.entryLog();
        mDeviceServiceInterface.pairingSspReject();
        stopDiscoveryMode(true);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get the paired device name.
     * @return String : paired device name.
     */
    @Override
    public String getPairedDeviceName() {
        return mPairedDeviceName;
    }

    /**
     * @brief Overridden function used to get the current paired device data.
     * @return DeviceData: paired device data.
     */
    @Override
    public DeviceData getCurrentPairedDeviceData() {
        return mPairedDeviceData;
    }

    /**
     * @brief Overridden function used to get the replace requested device Id.
     * @return String: Replace requested device Id
     */
    @Override
    public String getIdRequestedForDisconnect() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mIdRequestedForDisconnect : " + mIdRequestedForDisconnect);
        if (mIdRequestedForDisconnect != null) {
            mLogUtility.info(PhoneHmiLogIds.PH_DDM_GET_REPLACE_REQUESTED_ID,
                    mIdRequestedForDisconnect);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " mIdRequestedForDisconnect is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_GIRFD_MID_RQSTD_FOR_DSCNCT_NULL);
        }
        return mIdRequestedForDisconnect;
    }

    /**
     * @brief Overridden function used to reset the disconnection requested device Id.
     */
    @Override
    public void resetDisconnectRequestedId() {
        mIdRequestedForDisconnect = null;
    }


    /**
     * @brief Overridden function used to register tune knob according to the screen displayed.
     * @param registerTuneKnob : tune knob subscription status
     */
    @Override
    public void registerForTuneKnobEvents(boolean registerTuneKnob) {
        TraceLog.entryLog();
        // Method to subsribe tune knob according to the displayed screen.
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "registerForTuneKnobEvents registerTuneKnob :  " + registerTuneKnob
                        + "mIsAlreadySubscribed : " + mIsAlreadySubscribed);
        mLogUtility.info(PhoneHmiLogIds.DEVIC_DETAILS_MODEL_TUNE_KNOB_SUBSCRIPTION_STATUS,
                registerTuneKnob);
        if (registerTuneKnob) {
            // if already subscribed no need to subsribe again.
            if (!mIsAlreadySubscribed && mPhoneServiceInterface != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DDM registerTuneKnobScrollKey");
                mPhoneServiceInterface.registerTuneKnobScrollKey();
                mIsAlreadySubscribed = true;
            }
        } else {
            //unsubscribe only if already subscribed.
            if (mIsAlreadySubscribed && mPhoneServiceInterface != null) {
                mPhoneServiceInterface.unregisterTuneKnobScrollKey();
                mIsAlreadySubscribed = false;
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to check the pairing of device.
     * @param status : Device pairing status.
     * @param pairedDeviceData : Paired device details.
     * @param isSspComplete : SSP pairing completion status.
     */
    @Override
    public void onPairingStatusChanged(int status, DeviceData pairedDeviceData,
                                       boolean isSspComplete) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status" + status
                + " isSspComplete : " + isSspComplete);
        mLogUtility.info(PhoneHmiLogIds.PHONE_SSP_COMPLETE_STATUS, isSspComplete);
        mLogUtility.info(PhoneHmiLogIds.PHONE_SSP_COMPLETE_STATUS_VALUE, status);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pairedDeviceData : " + pairedDeviceData);
        if (pairedDeviceData != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_PAIRED_DEVICE_DATA, pairedDeviceData.toString());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " pairedDeviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_OPSC_PAIRED_DVC_DATA_NULL);
        }
        switch (status) {
            case PhoneConstants.IN_PROGRESS:
                mPairingProgressShowStatus = true;
                storePairingDevice(pairedDeviceData);
                setCurrentState(false);
                setIsAvrcpConnected(false);
                setIsA2dpConnected(false);
                // Reset the value of 'mDeviceListDataForBtsa' variable to NULL
                // so that previous value is always cleared
                if (mDeviceListDataForBtsa != null) {
                    setDeviceListDataForBtsa(null);
                }
                if (mConnectionChangeListener != null && isSspComplete) {
                    mConnectionChangeListener.onPairingStatusChanged(PhoneConstants.IN_PROGRESS);
                }  else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "DeviceDetailsModel_onPairingStatusChanged_status_INPROGRESS"
                                    + " DEviceDetailsModel_onPairingStatusChanged()_ConnectionChangeListener is null");
                    mLogUtility.warn(PhoneHmiLogIds.DDM_OPSC_INPRGRSS_MCNNCTN_CHNG_LSTNR_NULL);
                }
                break;

            case PhoneConstants.SUCCESS:
                performActionIfCallActive(pairedDeviceData);
                setPairingDeviceId(null);
                setPairedDeviceData(pairedDeviceData);
                if (mConnectionChangeListener != null) {
                    mConnectionChangeListener.onPairingStatusChanged(PhoneConstants.SUCCESS);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "DeviceDetailsModel_onPairingStatusChanged_status_SUCCESS"
                                    + " DEviceDetailsModel_onPairingStatusChanged()_ConnectionChangeListener is null");
                    mLogUtility.warn(PhoneHmiLogIds.DDM_OPSC_SUCCESS_MCNNCTN_CHNG_LSTNR_NULL);
                }
                //Fix for CACDF-57274, Only during pairing sequences, BTSA value should be set.
                mLogUtility.info(PhoneHmiLogIds.PHONE_SSP_COMPLETED_PAIRING_PROGRESS,
                        mPairingProgressShowStatus);
                if (mPairingProgressShowStatus && pairedDeviceData != null) {
                    mDeviceListDataForBtsa = pairedDeviceData.getDeviceId();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "On_Pairing_mDeviceListDataForBtsa" + mDeviceListDataForBtsa);
                    if (mDeviceListDataForBtsa != null) {
                        mLogUtility.info(PhoneHmiLogIds.PHONE_SSP_COMPLETE_DEVICELISTFORBTSA, mDeviceListDataForBtsa);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "onPairingStatusChanged_SUCCESS_mDeviceListDataForBtsa is null");
                        mLogUtility.warn(PhoneHmiLogIds.DDM_OPSC_DEVICELISTFORBTSA_NULL);
                    }
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DDM_onPairingStatusChanged_status_SUCCESS");
                mPairingProgressShowStatus = false;
                break;

            case PhoneConstants.FAILURE:
                setPairingDeviceId(null);
                checkFailureState();
                setIsAvrcpConnected(false);
                setIsA2dpConnected(false);
                // Reset the value of 'mDeviceListDataForBtsa' variable to NULL
                // so that previous value is always cleared
                if (mDeviceListDataForBtsa != null) {
                    setDeviceListDataForBtsa(null);
                }
                mPairingProgressShowStatus = false;
                break;

            default:
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "onPairingStatusChanged:Invalid value" + status);
                break;
        }
    }

    /**
     * @brief Function used to store the pairing of device details.
     * @param pairedDeviceData : Paired device details.
     */
    private void storePairingDevice(DeviceData pairedDeviceData) {
        TraceLog.entryLog();
        if (pairedDeviceData != null) {
            setPairingDeviceId(pairedDeviceData.getDeviceId());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pairedDeviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_SPD_PAIRED_DVC_DATA_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function that perform actions if call is active when pairing success received
     * @param pairedDeviceData : Newly paired device details.
     */
    private void performActionIfCallActive(DeviceData pairedDeviceData) {
        TraceLog.entryLog();
        boolean isAnyCallInActive = isAnyCallActive();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isAnyCallActive:"
                + isAnyCallInActive);
        mLogUtility.info(PhoneHmiLogIds.DDP_PAIR_SUCCESS_IS_CALL_ACTIVE, isAnyCallInActive);
        if (isAnyCallInActive) {
            boolean isMultiPhoneSupport = getMultiPhoneSupport();
            List<DeviceData> connectedDeviceList;
            if (pairedDeviceData != null) {
                String deviceIdNew = pairedDeviceData.getDeviceId();
                connectedDeviceList = getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isMultiPhoneSupport:"
                        + isMultiPhoneSupport);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceIdNew:"
                        + deviceIdNew);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceList.size():"
                        + connectedDeviceList.size());
                mLogUtility.info(PhoneHmiLogIds.DDP_PAIR_SUCCESS_IS_MULTIPHONE_SUPPORT,
                        isMultiPhoneSupport);
                mLogUtility.info(PhoneHmiLogIds.DDP_PAIR_SUCCESS_NEW_DEVICE_ID,
                        deviceIdNew);
                mLogUtility.info(PhoneHmiLogIds.DDP_PAIR_SUCCESS_CONNECTED_DEVICE_COUNT,
                        connectedDeviceList.size());
                // Disconnects the new device if connected device count > 2 if multiphone enabled
                // or connected device count > 1 if multiphone disabled
                if ((isMultiPhoneSupport && connectedDeviceList.size()
                        > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_TWO)
                        || (!isMultiPhoneSupport && connectedDeviceList.size()
                        > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE)) {
                    deviceConnectionStatusChange(deviceIdNew,
                            PhoneHmiConstants.FUNCTION_PHONE,
                            PhoneHmiConstants.FUNCTION_STATE_DISCONNECT, false);
                    displayForceDisconnect(deviceIdNew);
                    mIdRequestedForDisconnect = null;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pairedDeviceData null:");
                mLogUtility.warn(PhoneHmiLogIds.DDP_PAIR_SUCCESS_PAIRED_DEVICE_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set paired device data.
     * @param pairedDeviceData : Paired device details.
     */
    @Override
    public void setPairedDeviceData(DeviceData pairedDeviceData) {
        TraceLog.entryLog();
        if (pairedDeviceData != null) {
            mPairedDeviceName = pairedDeviceData.getDeviceName();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pairedDeviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_SPDD_PAIRED_DVC_DATA_NULL);
        }
        mPairedDeviceData = pairedDeviceData;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set pairing progressing device Id.
     * @param pairingDeviceId : Pairing device Id.
     */
    @Override
    public void setPairingDeviceId(String pairingDeviceId) {
        TraceLog.entryLog();
        mPairedDeviceId = pairingDeviceId;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get pairing progressing device Id.
     * @return String : Return pairing progressing device Id.
     */
    @Override
    public String getPairingDeviceId() {
        return mPairedDeviceId;
    }

    /**
     * @brief Overridden function used to update the SSP pairing request screen.
     * @param pairCode : SSP pair-code from service.
     * @param deviceData : Pairing request device's details.
     */
    @Override
    public void onSspPairRequest(int pairCode, DeviceData deviceData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pairCode" + pairCode);
        mLogUtility.info(PhoneHmiLogIds.PHONE_SSP_PAIR_CODE, pairCode);
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.onSspPairRequest(pairCode);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onSspPairRequest mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_OSPR_MCNNCTN_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used to update the paired device list.
     */
    @Override
    public void onPairedDeviceListChanged() {
        TraceLog.entryLog();
        if (mPairedDeviceListMap != null && mConnectionChangeListener != null) {
            mLogUtility.info(PhoneHmiLogIds.DDM_PAIRED_LIST_CHANGE_TRIGGERED);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onPairedDeviceListChanged ::"
                            + getPairedDeviceList());
            mConnectionChangeListener.onPairedDeviceListChanged(getPairedDeviceList());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onPairedDeviceListChanged deviceDataList is null or"
                                + " DEviceDetailsMOdel_onPairedDeviceListChanged()_mConnectionChangeListener is null!");
            mLogUtility.warn(PhoneHmiLogIds.DDM_OPDLC_MCNNCTN_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get notifiled on bluetooth discovery finished.
     * @param deviceDataList :  found device list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        if (deviceDataList != null && mConnectionChangeListener != null) {
            mConnectionChangeListener.onBluetoothDiscoveryFinished(deviceDataList);
            mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_DATA_LIST_SIZE, deviceDataList.size());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onBluetoothDiscoveryFinished()_deviceDataList is null or"
                            + " DEviceDetailsMOdel_onBluetoothDiscoveryFinished()_mConnectionChangeListener is null!");
            mLogUtility.warn(PhoneHmiLogIds.DDM_OBDF_MCNNCTN_CHNG_LSTNR_NULL);
        }
    }

    /**
     * @brief Method to notify found device list to view
     * @param foundDeviceList : List of device found
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> foundDeviceList) {
        if (foundDeviceList != null && mConnectionChangeListener != null) {
            mConnectionChangeListener.onBluetoothDeviceFound(foundDeviceList);
            mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_DATA_LIST_SIZE, foundDeviceList.size());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onBluetoothDeviceFound()_deviceDataList is null or"
                            + " DEviceDetailsMOdel_onBluetoothDeviceFound()_mConnectionChangeListener is null!");
            mLogUtility.warn(PhoneHmiLogIds.DDM_OBDVCF_MCNNCTN_CHNG_LSTNR_NULL);
        }
    }

    /**
     * @brief function used to display or restrict failure screen display
     *        based on ssp pairing cancel state.
     */
    private void checkFailureState() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_SSP_CURRENT_STATE, mCurrentState);
        if (mIsUserRequestedSspCancel) {
            setCurrentState(false);
        } else {
            if (mConnectionChangeListener != null) {
                mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_PAIRING_FAILURE,
                        "pairing failure", "pairing failure");
                mConnectionChangeListener.onPairingStatusChanged(PhoneConstants.FAILURE);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DeviceDetailsModel_checkFailureState mConnectionChangeListener is null");
                mLogUtility.warn(PhoneHmiLogIds.DDM_CFS_MCNNCTN_CHNG_LSTNR_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get connected devices in sorted order.
     * @param profile : The profile for which connected devices to be obtained.
     * @return List&lt;String&gt; : Return connected device list.
     */
    @Override
    public List<String> getSortedConnectedDevices(int profile) {
        TraceLog.entryLog();
        int keyProfile = PhoneHmiConstants.KEY_HFP_PROFILE;

        if (profile == PhoneHmiConstants.KEY_HFP_PROFILE) {
            keyProfile = PhoneHmiConstants.KEY_HFP_PROFILE;
        } else if (profile == PhoneHmiConstants.KEY_PBAP_PROFILE) {
            keyProfile = PhoneHmiConstants.KEY_PBAP_PROFILE;
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled profile"
                    + profile);
            mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_UNHANDLED_PROFILE, profile);
        }
        List<String> sortedConnectedDeviceList = new ArrayList<>();
        List<String> sortedDeviceIdList = getSortedDeviceList();

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sortedDeviceIdList : "
                + sortedDeviceIdList);
        if (sortedDeviceIdList != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_SORTED_CONNECTED_DEVICES_SORTED_DEVICEID_LIST,
                    sortedDeviceIdList.toString());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " sortedDeviceIdList is null!");
            mLogUtility.warn(PhoneHmiLogIds.DDM_GSCD_SRTD_DVC_ID_LIST_NULL);
        }

        List<DeviceData> connectedDeviceList = getConnectedDevices(keyProfile);

        if (connectedDeviceList != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_SORTED_CONNECTED_DEVICE_LIST_SIZE,
                    connectedDeviceList.size());
            for (String deviceId : sortedDeviceIdList) {
                for (DeviceData deviceData : connectedDeviceList) {
                    if (deviceData != null && deviceData.getDeviceId() != null
                            && deviceData.getDeviceId().equals(deviceId)) {
                        sortedConnectedDeviceList.add(deviceId);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "added " + deviceId);
                    } else {
                        if (deviceData != null) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData : "
                                    + deviceData);
                            mLogUtility.info(PhoneHmiLogIds
                                            .PHONE_SORTED_CONNECTED_DEVICES_NOT_ADDED_DEVICE,
                                    deviceData.toString());
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    " deviceData is null!");
                            mLogUtility.warn(PhoneHmiLogIds.DDM_GSCD_DVC_DATA_NULL);
                        }
                    }
                }
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sortedConnectedDeviceList"
                + sortedConnectedDeviceList);
        if (sortedConnectedDeviceList != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_DDM_SCD_SORTED_CONNECTED_DEVICE_LIST,
                    sortedConnectedDeviceList.toString());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " sortedConnectedDeviceList is null!");
            mLogUtility.warn(PhoneHmiLogIds.DDM_GSCD_SRTD_CNCTD_DVC_LIST_NULL);
        }

        TraceLog.exitLog();
        return sortedConnectedDeviceList;
    }

    /**
     * @brief Method to get connected devices.
     * @param profile : The profile for which connected devices to be obtained.
     * @return List&lt;DeviceData&gt; : Return connected device list.
     */
    @Override
    public List<DeviceData> getConnectedDevices(int profile) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_GET_CONNECTED_DEVICES_PROFILE, profile);
        int keyProfile = PhoneHmiConstants.KEY_HFP_PROFILE;
        if (profile == PhoneHmiConstants.KEY_HFP_PROFILE || profile == PhoneHmiConstants.KEY_PBAP_PROFILE
                || profile == PhoneHmiConstants.KEY_A2DP_PROFILE
                || profile == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE
                || profile == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE
                || profile == PhoneHmiConstants.KEY_CAR_LIFE_PROFILE) {
            keyProfile = profile;
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled profile"
                    + profile);
        }

        HashMap<String, DeviceData> connectedDeviceListMap = mConnectedProfileMap.get(keyProfile);
        List<DeviceData> connectedDeviceList;
        if (connectedDeviceListMap == null) {
            connectedDeviceListMap = new HashMap<>();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceListMap is null!");
            mLogUtility.warn(PhoneHmiLogIds.DDM_GCD_CNCTD_DVC_LIST_MAP_NULL);
            connectedDeviceList = mDeviceServiceInterface.getConnectedDeviceList(keyProfile);
            if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
                for (DeviceData deviceData : connectedDeviceList) {
                    connectedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
                }
                mConnectedProfileMap.put(keyProfile, connectedDeviceListMap);
            }
        } else {
            connectedDeviceList = new ArrayList<>(connectedDeviceListMap.values());
        }

        boolean isInvalidDeviceData = false;
        if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
            for (DeviceData deviceData : connectedDeviceList) {
                if (deviceData == null || deviceData.getDeviceId() == null) {
                    isInvalidDeviceData = true;
                    break;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " connectedDeviceList is null or empty");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_DETAILS_MODEL_CNCTED_DEVICE_LST_IS_NULL_OR_EMPTY);
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isInvalidDeviceData : "
                + isInvalidDeviceData);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DDM_GET_CONNECTED_DEVICES_INVALID_DEVICE_DATA,
                isInvalidDeviceData);
        if (isInvalidDeviceData) {
            connectedDeviceListMap = new HashMap<>();
            connectedDeviceList = mDeviceServiceInterface.getConnectedDeviceList(keyProfile);
            if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
                for (DeviceData deviceData : connectedDeviceList) {
                    connectedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
                }
                mConnectedProfileMap.put(keyProfile, connectedDeviceListMap);
            }
        } else {
            // Do Nothing
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DEviceDetailsModel_getConnectedDevices()_connectedDeviceList : "
                + connectedDeviceList);
        if (connectedDeviceList != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_DDM_GET_CONNECTED_DEVICES,
                    connectedDeviceList.toString());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " connectedDeviceList is null!");
            mLogUtility.warn(PhoneHmiLogIds.DDM_GCD_CNCTD_DVC_LIST_NULL);
        }

        List<DeviceData> updatedConnectedDeviceList = new ArrayList<>();
        if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
            mLogUtility.info(PhoneHmiLogIds.PH_DDM_GET_CONNECTED_DEVICES_SIZE,
                    connectedDeviceList.size());
            //Fix for CACDF-69137
            //if paired list null, then need to fetch device list from service.
            Map<String, DeviceData> pairedDeviceListMap = getPairedDevicesListMap();
            for (DeviceData deviceData : connectedDeviceList) {
                if (deviceData != null && pairedDeviceListMap != null
                        && pairedDeviceListMap.containsKey(deviceData.getDeviceId())) {
                    DeviceData pairedDeviceData = pairedDeviceListMap.get(deviceData.getDeviceId());
                    updatedConnectedDeviceList.add(pairedDeviceData);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            " mPairedDeviceListMap is not contains!");
                    mLogUtility.warn(PhoneHmiLogIds.DDM_GCD_MPAIRED_DVC_LIST_MAP_NULL);
                }
            }
        } else {
            // Do nothing
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                " updatedConnectedDeviceList : " + updatedConnectedDeviceList);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DDM_GET_CONNECTED_DEVICES_UPDATED_LIST_FINAL,
                updatedConnectedDeviceList.size());
        for (DeviceData deviceData : updatedConnectedDeviceList) {
            if (deviceData != null) {
                mLogUtility.info(PhoneHmiLogIds.PH_DDM_GET_CONNECTED_DEVICES_DATA_FINAL,
                        deviceData.toString());
            }
        }
        //After IGN OFF-ON, close NoPhoneConnected popup if HFP profile of device is connected
        if (profile == PhoneHmiConstants.KEY_HFP_PROFILE
                && updatedConnectedDeviceList.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            if (getNoPhoneConnectedStatus()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Dismiss No Phone connected popup");
                NoPhoneConnectedPopupHandler.cancelPopup();
            } else {
                mLogUtility.info(PhoneHmiLogIds.PHMI_DDP_HANDLE_NO_PHONE_POP_HFP_EMPTY);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updated list is zero");
        }
        TraceLog.exitLog();
        return updatedConnectedDeviceList;
    }

    /**
     * @brief Method to get connected devices from service.
     * @param profile : The profile for which connected devices to be obtained.
     * @return List&lt;DeviceData&gt; : Return connected device list.
     */
    @Override
    public List<DeviceData> getConnectedDevicesFromService(int profile) {
        return mDeviceServiceInterface.getConnectedDeviceList(profile);
    }


    /**
     * @brief Method used to get the carlife supported devices
     * @return List : carlife devices
     */
    @Override
    public List<DeviceData> getCarLifeSupportedDevices() {
        return mDeviceServiceInterface.getCarLifeSupportedDevices();
    }

    /**
     * @brief Method to get Projection status.
     * @return boolean : returns Projection status.
     */
    @Override
    public boolean isAnyProjectionActive() {
        TraceLog.entryLog();
        // CACDF-69458: Optimize by getting projection status from local list instead of service
        boolean isAnyProjectionActive = false;
        if (mPairedDeviceListMap != null) {
            Set<String>  deviceIdSet = mPairedDeviceListMap.keySet();
            for (String deviceId : deviceIdSet) {
                DeviceData deviceData = mPairedDeviceListMap.get(deviceId);
                if (deviceData != null) {
                    HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
                    int aaStatus = profileMap.get(DeviceConstants.PROFILE_ANDROID_AUTO);
                    int cpStatus = profileMap.get(DeviceConstants.PROFILE_CAR_PLAY);
                    int clStatus = profileMap.get(DeviceConstants.PROFILE_CAR_LIFE);
                    if (aaStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                            || cpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                            || clStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                        isAnyProjectionActive = true;
                        break;
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.DDM_IS_ANY_PROJECTION_ACTIVE_NULL_DEVICE);
                }
            }
        }
        mLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_MODEL_IS_ANY_PROJECTION_ACTIVE, isAnyProjectionActive);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDM isAnyProjectionActive = [" + isAnyProjectionActive + "]");
        TraceLog.exitLog();
        return isAnyProjectionActive;
    }

    /**
     * @brief Method to check if any AA/CP is in connected or connecting state.
     * @return boolean : returns projection status.
     */
    @Override
    public boolean isAnyAaCpActiveOrConnecting() {
        TraceLog.entryLog();
        boolean isAnyAaCpActiveOrConnecting = false;
        if (mPairedDeviceListMap != null) {
            Set<String> deviceIdSet = mPairedDeviceListMap.keySet();
            for (String deviceId : deviceIdSet) {
                DeviceData deviceData = mPairedDeviceListMap.get(deviceId);
                if (deviceData != null) {
                    HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
                    int aaStatus = profileMap.get(DeviceConstants.PROFILE_ANDROID_AUTO);
                    int cpStatus = profileMap.get(DeviceConstants.PROFILE_CAR_PLAY);
                    if (aaStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                            || aaStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECTING
                            || cpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                            || cpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECTING) {
                        isAnyAaCpActiveOrConnecting = true;
                        break;
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.DDM_IS_ANY_AA_CP_ACTIVE_OR_CONNECTING_NULL_DEVICE);
                }
            }
        }
        mLogUtility.info(PhoneHmiLogIds.DDM_IS_ANY_AA_CP_ACTIVE_OR_CONNECTING, isAnyAaCpActiveOrConnecting);
        TraceLog.exitLog();
        return isAnyAaCpActiveOrConnecting;
    }

    /**
     * @brief Method to get carlife Projection status.
     * @return boolean : returns Projection status.
     */
    @Override
    public boolean isCarlifeProjectionActive() {
        TraceLog.entryLog();
        boolean isCarlifeProjectionActive = false;
        if (mPairedDeviceListMap != null) {
            Set<String> deviceIdSet = mPairedDeviceListMap.keySet();
            for (String deviceId : deviceIdSet) {
                DeviceData deviceData = mPairedDeviceListMap.get(deviceId);
                if (deviceData != null) {
                    HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
                    int clStatus = profileMap.get(DeviceConstants.PROFILE_CAR_LIFE);
                    if (clStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                        isCarlifeProjectionActive = true;
                        break;
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.DDM_IS_CARLIFE_PROJECTION_ACTIVE_NULL_DEVICE);
                }
            }
        }
        mLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_MODEL_IS_CARLIFE_PROJECTION_ACTIVE,
                isCarlifeProjectionActive);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DDM isCarlifeProjectionActive = [" + isCarlifeProjectionActive + "]");
        TraceLog.exitLog();
        return isCarlifeProjectionActive;
    }

    /**
     * @brief Method to check if profile is active in any device
     * @param profile : Profile to check active status
     * @return boolean : true if profile is active in any device.
     */
    @Override
    public boolean isAnyDeviceActiveForProfile(int profile) {
        TraceLog.entryLog();
        boolean isAnyDeviceActiveForProfile = false;
        if (mPairedDeviceListMap != null) {
            Set<String> deviceIdSet = mPairedDeviceListMap.keySet();
            for (String deviceId : deviceIdSet) {
                DeviceData deviceData = mPairedDeviceListMap.get(deviceId);
                if (deviceData != null) {
                    HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
                    if (profileMap.containsKey(profile)
                            && profileMap.get(profile) == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                        isAnyDeviceActiveForProfile = true;
                        break;
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.DDM_IS_ANY_DEVICE_ACTIVE_FOR_PROFILE_NULL_DEVICE);
                }
            }
        }
        String params = String.valueOf(profile) + isAnyDeviceActiveForProfile;
        mLogUtility.info(PhoneHmiLogIds.DDM_IS_ANY_DEVICE_ACTIVE_FOR_PROFILE, params);
        TraceLog.exitLog();
        return isAnyDeviceActiveForProfile;
    }

    /**
     * @brief Method used to set global DND status forcefully.
     * @param status : Represents the global DND status.
     */
    @Override
    public void setGlobalDndForceStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setGlobalDndForceStatus status : " + status);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_SET_DND_FORCE_STATUS, status);
        mGlobalDndStatus = status;
        mDeviceServiceInterface.setGlobalDndForceStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update global DND status.
     * @param status : Represents the global DND status.
     */
    @Override
    public void updateGlobaDndStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateGlobaDndStatus status : " + status);
        mGlobalDndStatus = status;
        TraceLog.exitLog();

    }

    /**
     * @brief Method used to set projection status
     * @param deviceId : DeviceId for the same.
     * @param profile : Profile .
     * @param state : State of the profile.
     */
    @Override
    public void setProjectionStatus(String deviceId, int profile, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId "
                + deviceId + "profile" + profile + "state" + state);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_MODEL_SET_PROJECTION_DEV_ID, deviceId);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_MODEL_SET_PROJECTION_PROFILE,
                new Integer[]{profile, state}, "profile,state");
        onProjectionConnectionStatusChanged(deviceId, state, profile);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set AutoReplyMessageForLanguageChange
     * @param deviceData : Device data
     */
    @Override
    public void setAutoReplyMessageForLanguageChange(DeviceData deviceData) {
        mDeviceServiceInterface.setCustomAutoReplyMessage(deviceData);
    }

    /**
     * @brief Method used to set AutoReplyMessageForLanguageChange
     * @return boolean : siri eyes status
     */
    @Override
    public boolean getSiriStatus() {
        return mSiriStatus;
    }

    /**
     * @brief Method used to get call status
     * @param callDataList : list of call data
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callstatuschanged"
                            + "for device" + callData.getDeviceId());
                    mLogUtility.info(PhoneHmiLogIds.PHONE_DDM_CALL_STATUS_CHANGED_ACTIVE_CALL_DEVICE_ID,
                            callData.getDeviceId());
                    mActicecalldevice = callData.getDeviceId();
                } else {
                    //do nothing
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the TBM E call status
     * @return int : returns the current Tbm call status.
     */
    @Override
    public int getECallStatus() {
        int ecallStatus = DeviceConstants.EPhoneCallStatus.TERMINATED;
        if (mDeviceServiceInterface != null) {
            ecallStatus = mDeviceServiceInterface.getECallStatus();
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_ECALL_STATUS_RETURN_TYPE, ecallStatus);
        return ecallStatus;
    }

    /**
     * @brief Method to get the TBM E call type
     * @return int : returns the current Tbm call type.
     */
    @Override
    public int getEcallType() {
        TraceLog.entryLog();
        int ecallType = DeviceConstants.EPhoneCallType.NO_CALL;
        if (mDeviceServiceInterface != null) {
            ecallType = mDeviceServiceInterface.getECallType();
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_ECALL_TYPE_RETURN_TYPE, ecallType);
        TraceLog.exitLog();
        return ecallType;
    }

    /**
     * @brief Method to get show the "Function not Available" popup
     * @param module : represents the module in which this api is called.
     */
    @Override
    public void showFunctionNotAvailablePopup(int module) {
        if (mDeviceServiceInterface != null) {
            mDeviceServiceInterface.showFunctionNotAvailablePopup(module);
        }
    }

    /**
     * @brief Method used to update the deviceDataStatus change manually.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void updateDeviceDataStatusChange(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateDeviceDataStatusChange : "
                    + "DeviceData :: " + deviceData.toString());
            onDeviceDataStatusChanged(deviceData);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to reset pairing progress status so that auto-connection happen properly.
     */
    @Override
    public void resetPairingProgressStatus() {
        TraceLog.entryLog();
        mDeviceServiceInterface.resetPairingProgressStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Checks if any projection is active in this device
     * @param connectionManagerId : Id of device
     * @return boolean : true if projection is active
     */
    @Override
    public boolean isProjectionActiveForDevice(int connectionManagerId) {
        boolean isProjectionActiveForDevice = false;
        if (mPairedDeviceListMap != null) {
            List<DeviceData> deviceDataList = new ArrayList<>(mPairedDeviceListMap.values());
            for (DeviceData deviceData : deviceDataList) {
                if (deviceData != null && deviceData.getConnectionManagerDevId() == connectionManagerId) {
                    HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
                    int aaStatus = profileMap.get(DeviceConstants.PROFILE_ANDROID_AUTO);
                    int cpStatus = profileMap.get(DeviceConstants.PROFILE_CAR_PLAY);
                    int clStatus = profileMap.get(DeviceConstants.PROFILE_CAR_LIFE);
                    if (aaStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                            || cpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                            || clStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                        isProjectionActiveForDevice = true;
                        break;
                    }
                } else {
                    // Ignore for other devices
                }
            }
        }
        String params = LOG_CON_MGR_ID + connectionManagerId + LOG_PROJ_ACTIVE_FOR_DEVICE + isProjectionActiveForDevice;
        mLogUtility.info(PhoneHmiLogIds.DDM_IS_PROJECTION_ACTIVE_FOR_DEVICE, params);
        return isProjectionActiveForDevice;
    }

    /**
     * @brief Function used to set Menubar icon highlight and launch DM
     * @param packageName : indicates the package name
     */
    @Override
    public void launchDeviceManager(String packageName) {
        TraceLog.entryLog();
        if (mDeviceServiceInterface != null) {
            mDeviceServiceInterface.launchDeviceManager(packageName);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "DDM_SFH_mDeviceServiceInterface is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set DM Phone bind status
     * @param bindStatus : bind status
     */
    @Override
    public void setDmPhoneBindStatus(boolean bindStatus) {
        TraceLog.entryLog();
        if (mDeviceServiceInterface != null) {
            mDeviceServiceInterface.setDmPhoneBindStatus(bindStatus);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "DDM_SDPBS_mDeviceServiceInterface is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Add device button enable/disable status.
     * @param enableStatus : enable status of Add device button
     */
    @Override
    public void setAddDeviceButtonState(boolean enableStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDM_setAddDeviceButtonState: "
                + enableStatus);
        mLogUtility.info(PhoneHmiLogIds.DDM_SET_ADD_DEVICE_BUTTON_STATE, enableStatus);
        mAddDeviceButtonState = enableStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get device manager started status.
     * @return Boolean : returns true, if binding is successful
     */
    @Override
    public boolean isDeviceManagerStarted() {
        return mDeviceServiceInterface.isDeviceManagerStarted();
    }

    /**
     * @brief Method used to BT on status for HMI
     * @return Boolean : returns true, if BT is ON
     */
    public boolean getBtStatusForHmi() {
        return mDeviceServiceInterface.getBtStatusForHmi();
    }


    /**
     * @brief Method to get connected devices.
     * @param profile : The profile for which connected devices to be obtained.
     * @return List&lt;DeviceData&gt; : Return connected device list.
     */
    @Override
    @Nullable
    public List<DeviceData> getConnectedEnabledDevices(int profile) {
        TraceLog.entryLog();
        List<DeviceData> connectedDeviceList = getConnectedDevices(profile);
        List<DeviceData> connectedEnableDeviceList = new ArrayList<>();
        if (connectedDeviceList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DEviceDetailsModel_getConnectedEnabledDevices()_connectedDeviceList : "
                    + connectedDeviceList);
            mLogUtility.info(PhoneHmiLogIds.PH_DDM_GET_CONNECTED_ENABLED_DEVICES_SIZE,
                    connectedDeviceList.size());
            mLogUtility.info(PhoneHmiLogIds.PH_DDM_GET_CONNECTED_ENABLED_DEVICES_LIST,
                    connectedDeviceList.toString());
            for (DeviceData deviceData : connectedDeviceList) {
                if (deviceData != null) {
                    boolean profileEnabledStatus = deviceData.getProfileEnableStatus().get(profile);
                    mLogUtility.info(PhoneHmiLogIds.PH_DDM_GET_CONNECTED_ENABLED_DEVICE_ENABLE_STATUS,
                            profileEnabledStatus);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "profileEnabledStatus : " + profileEnabledStatus);
                    //CACAQ-6431
                    HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
                    if (profileMap != null) {
                        Integer androidProjectionStatus = profileMap.get(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
                        Integer carPlayProjectionStatus = profileMap.get(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
                        if (androidProjectionStatus != PhoneHmiConstants.FUNCTION_STATE_CONNECT
                                && carPlayProjectionStatus != PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                            connectedEnableDeviceList.add(deviceData);
                        } else {
                            // Do nothing
                        }
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "profileMap is null");
                        mLogUtility.warn(PhoneHmiLogIds.DEVICE_DETAILS_MODEL_PROFILE_MAP_NULL);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "DeviceDetailsModel_getConnectedEnabledDevices()_device_Data is null");
                    mLogUtility.info(PhoneHmiLogIds
                            .PH_DDM_GET_CONNECTED_ENABLED_DEVICE_DATA_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " connectedDeviceList is null!");
            mLogUtility.warn(PhoneHmiLogIds.PH_DDM_GET_CONNECTED_ENABLED_DEVICES_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedEnableDeviceList : "
                + connectedEnableDeviceList);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_GET_CONNECTED_ENABLED_DEVICES_FINAL_SIZE,
                connectedEnableDeviceList.size());
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_GET_CONNECTED_ENABLED_DEVICES_FINAL_LIST,
                connectedEnableDeviceList.toString());

        TraceLog.exitLog();
        return connectedEnableDeviceList;
    }

    /**
     * @brief Function used to get the favorite devices list Ids.
     * @return List&lt;String&gt; : Returns the device id of favorite devices.
     */
    @Override
    public List<String> getFavoriteDeviceListIds() {
        TraceLog.entryLog();
        if (mFavoriteDeviceList == null) {
            mFavoriteDeviceList = mDeviceServiceInterface.getFavoriteDeviceListIds();
        }
        List<String> favoriteDeviceListIds;
        if (mFavoriteDeviceList == null) {
            favoriteDeviceListIds = new ArrayList<>();
        } else {
            favoriteDeviceListIds = new ArrayList<>(mFavoriteDeviceList);
        }
        TraceLog.exitLog();
        return favoriteDeviceListIds;
    }

    /**
     * @brief Function used to get the sorted devices list.
     * @return List&gt;String&gt; : Sorted device list.
     */
    @Override
    public List<String> getSortedDeviceList() {
        TraceLog.entryLog();
        if (mSortedDeviceList == null) {
            mSortedDeviceList = mDeviceServiceInterface.getSortedDeviceList();
        }
        List<String> sortedDeviceList;
        if (mSortedDeviceList == null) {
            sortedDeviceList = new ArrayList<>();
        } else {
            sortedDeviceList = new ArrayList<>(mSortedDeviceList);
        }
        TraceLog.exitLog();
        return sortedDeviceList;
    }

    /**
     * @brief Function used to set the favorite device.
     * @param favoriteIndex : Contains the favorite index.
     * @param deviceId : Contains the deviceId.
     */
    @Override
    public void setFavoriteDevice(int favoriteIndex, String deviceId) {
        TraceLog.entryLog();
        mDeviceServiceInterface.setFavoriteDevice(favoriteIndex, deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief This function returns the number of favorite devices.
     * @return int : Return the number of favorite devices.
     */
    @Override
    public int getFavoriteDeviceCount() {
        int favCount = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        List<String> favoriteDeviceListIds = mDeviceServiceInterface.getFavoriteDeviceListIds();
        if (favoriteDeviceListIds != null) {
            favCount = favoriteDeviceListIds.size();
        }
        return favCount;
    }

    /**
     * @brief This method is used to forcefully display the icon status as disconnect.
     * @param deviceId : Contains the device Id need to force display as disconnect.
     */
    @Override
    public void displayForceDisconnect(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DiviceDetailsMOdel_displayForceDisconnect()_deviceId : " + deviceId);
        if (deviceId != null) {
            mLogUtility.info(PhoneHmiLogIds.PH_DDM_DISPLAY_FORCE_DISCONNECT_DEVICE_ID, deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_DFD_DVC_ID_NULL);
        }
        if ((getMultiPhoneSupport() && hfpConnctedEnabledCount() > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_TWO)
                || (!getMultiPhoneSupport()
                && hfpConnctedEnabledCount() > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE)) {
            mIdRequestedForDisconnect = deviceId;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIdRequestedForDisconnect:"
                    + mIdRequestedForDisconnect);
            mLogUtility.info(PhoneHmiLogIds.DDM_DISPLAY_FORCE_DISCONNECT_DEVICE_ID_CONFIRMED,
                    mIdRequestedForDisconnect);

        } else {
            mIdRequestedForDisconnect = null;
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "displayForceDisconnect:mIdRequestedForDisconnect is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_DISPLAY_DEVICE_FORCE_DISCONNECT_NOT_CONFIRMED);

        }
        if (mConnectionChangeListener != null && mIdRequestedForDisconnect != null) {
            mConnectionChangeListener.updateDeviceList();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "mConnectionChangeListener or mIdRequestedForDisconnect is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_DFD_MCNCTN_CHNG_LSTNR_MID_RQSTD_FOR_DSCNCT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to replace the connected device.
     * @param deviceIdToDisconnect : Contains the deviceId which is to be disconnected.
     * @param deviceIdToConnect : Contains the deviceId which is to be connected.
     * @param profile : The profile for which connected devices to be obtained.
     */
    @Override
    public void replaceConnectedDevice(String deviceIdToDisconnect,
                              String deviceIdToConnect, int profile) {
        TraceLog.entryLog();
        mDeviceServiceInterface.replaceDevice(deviceIdToDisconnect, deviceIdToConnect, profile);
        if ((getMultiPhoneSupport() && hfpConnctedEnabledCount() > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_TWO)
                || (!getMultiPhoneSupport()
                && hfpConnctedEnabledCount() > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE)) {
            mIdRequestedForDisconnect = deviceIdToDisconnect;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "replace_mIdRequestedForDisconnect:" + mIdRequestedForDisconnect);
            mLogUtility.info(PhoneHmiLogIds.DDM_REPLACE_CNTD_DEVICE_ID_CONFIRMED, mIdRequestedForDisconnect);

        } else {
            mIdRequestedForDisconnect = null;
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "replaceConnectedDevice:mIdRequestedForDisconnect");
            mLogUtility.warn(PhoneHmiLogIds.DDM_REPLACE_CNTD_DEVICE_NOT_CONFIRMED);

        }
        if (mConnectionChangeListener != null && mIdRequestedForDisconnect != null) {
            mConnectionChangeListener.updateDeviceList();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DeviceDetailsModel_replaceConnectedDevice()_mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_RCD_MCNCTN_CHNG_LSTNR_MID_RQSTD_FOR_DSCNCT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set the pairing status.
     * @param isPairing : Contains the pairing status.
     */
    @Override
    public void setPairingStatus(boolean isPairing) {
        mPairingStatus = isPairing;
    }

    /**
     * @brief Function used to get the pairing status.
     * @return boolean : Return the pairing status.
     */
    @Override
    public boolean getPairingStatus() {
        return mPairingStatus;
    }

    /**
     * @brief Function used to set the screen Id of connection requested screen.
     * @param screenId : Contains the screen Id of connection requested screen.
     */
    @Override
    public void setConnectionRequestedScreenId(int screenId) {
        mConnectionRequestedScreenId = screenId;
    }

    /**
     * @brief Function used to get the screen Id of connection requested screen.
     * @return int : Return the screen Id of connection requested screen.
     */
    @Override
    public int getConnectionRequestedScreenId() {
        return mConnectionRequestedScreenId;
    }

    /**
     * @brief Function used to set the device data which is to be connected.
     * @param deviceData : Contains the device data which is to be connected.
     */
    @Override
    public void setDeviceDataToConnect(DeviceData deviceData) {
        mDeviceDataToConnect = deviceData;
    }

    /**
     * @brief Function used to get the device data which is to be connected.
     * @return boolean : Return the device data which is to be connected.
     */
    @Override
    public DeviceData getDeviceDataToConnect() {
        return mDeviceDataToConnect;
    }

    /**
     * @brief Function used to get the device list.
     * @return List&lt;String&gt; : Device list.
     */
    @NonNull
    @Override
    public List<ListData> getDevicesList() {
        TraceLog.entryLog();
        List<ListData> deviceListData;
        Map<String, DeviceData> pairedDeviceListMap = getPairedDevicesListMap();
        if (pairedDeviceListMap != null) {
            List<String> sortedDeviceList = getSortedDeviceList();
            if (sortedDeviceList != null && !sortedDeviceList.isEmpty()) {
                deviceListData = addSortedDeviceList(pairedDeviceListMap, sortedDeviceList);
            } else {
                deviceListData = addUnsortedDeviceList(pairedDeviceListMap);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sortedDeviceList is null or empty");
            }
            TraceLog.exitLog();
        } else {
            deviceListData = addUnsortedDeviceList(pairedDeviceListMap);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PairedDeviceListMap is empty");
        }
        mLogUtility.info(PhoneHmiLogIds.DDM_GET_DEVICE_LIST, deviceListData.size());
        return deviceListData;
    }

    /**
     * @brief Method used to add the unsorted device details to the list.
     * @param deviceDataMap : Contains the paired devices list in Map format.
     * @return List&lt;ListData&gt; : Return the unsorted devices list.
     */
    private List<ListData> addUnsortedDeviceList(@Nullable Map<String, DeviceData> deviceDataMap) {
        TraceLog.entryLog();
        List<ListData> unsortedDevicesList = new ArrayList<>();
        if (deviceDataMap != null) {
            List<DeviceData> pairedDevicesList = new ArrayList<>(deviceDataMap.values());
            if (!pairedDevicesList.isEmpty()) {
                //List data for paired devices.

                for (DeviceData deviceData : pairedDevicesList) {
                    //Valid deviceData is provided from service side(i.e, deviceData is NonNull)

                    ListData listData = createPairedDeviceListItem(deviceData);
                    String bluetoothAddress = deviceData.getBluetoothAddress();
                    if (bluetoothAddress != null && !bluetoothAddress.isEmpty()) {
                        unsortedDevicesList.add(listData);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bluetoothAddress is null or empty");
                    }
                    //If a device is capable of more than one mode of Projection (Apple CarPlay and
                    // Baidu CarLife supported on same device) then the Device List will display
                    // two lines for that device with the CarPlay icon on top line and CarLife icon
                    // directly below it in the Projection column for that device.
                    checkAndAddProjectionProfileType(deviceData, listData);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceDataList is empty");
                mLogUtility.info(PhoneHmiLogIds.PHONE_UNSORTED_DEVICE_DATA_LIST_EMPTY);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceDataMap is null");
            mLogUtility.info(PhoneHmiLogIds.PHONE_UNSORTED_DEVICE_DATA_LIST_EMPTY);
        }
        TraceLog.exitLog();
        return unsortedDevicesList;
    }

    /**
     * @brief Method used to add the sorted device details to the list.
     * @param deviceDataMap : Contains the paired devices list in Map format.
     * @param sortedDeviceList : Contains the devices list in sorted format(based on usage).
     * @return List&lt;ListData&gt; : Return the unsorted devices list.
     */
    @NonNull
    private List<ListData> addSortedDeviceList(@NonNull Map<String, DeviceData> deviceDataMap,
                                               @NonNull List<String> sortedDeviceList) {
        TraceLog.entryLog();
        List<ListData> deviceListData = new ArrayList<>();

        if (!deviceDataMap.isEmpty()) {
            //List data for paired devices.
            for (String deviceId : sortedDeviceList) {
                //Valid device Id is provided from service side(i.e, device Id is NonNull)
                DeviceData deviceData = deviceDataMap.get(deviceId);
                if (deviceData != null) {
                    ListData listData = createPairedDeviceListItem(deviceData);
                    deviceListData.add(listData);

                    checkAndAddProjectionProfileType(deviceData, listData);

                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is "
                            + "null in DevicesMap : " + deviceId);
                    mLogUtility.warn(PhoneHmiLogIds.DDM_ASDL_DVC_DATA_NULL);
                }
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceDataList is empty");
            mLogUtility.info(PhoneHmiLogIds.PHONE_SORTED_DEVICE_DATA_LIST_EMPTY);
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Sorted deviceListData : "
                + deviceListData.size());
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_ADD_SORTED_DEVICE_LIST, deviceListData.size());
        if (deviceListData.isEmpty() && deviceDataMap.size() > PhoneHmiConstants.LIST_SIZE_ZERO) {
            deviceListData = addUnsortedDeviceList(deviceDataMap);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unSorted deviceListData : "
                    + deviceListData.size());
            mLogUtility.info(PhoneHmiLogIds.PH_DDM_ADD_SORTED_UNSORTED_DEVICE_LIST,
                    deviceListData.size());
        } else {
            // Do nothing
        }

        TraceLog.exitLog();
        return deviceListData;
    }

    /**
     * @brief Method used to check the availability of carLife projection type and
     *        set the projection type to list item.
     * @param deviceData : Contains the paired device details.
     * @param listData : Contains the list item of paired device.
     * @return ListData : Return the list item of carLife projection.
     *                   If carLife profile available, then return list data of carLife,
     *                   otherwise return null.
     */
    @Nullable
    private void checkAndAddProjectionProfileType(@NonNull DeviceData deviceData,
                                                      @NonNull ListData listData) {
        TraceLog.entryLog();
        List<Integer> supportingProjectionList =
                mProjectionDetailsModel.getSupportingProjection(deviceData);
        if (supportingProjectionList.size() == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            // The device supports the only one projection profile(i.e, AA or CP or CL)
            listData.setProjectionProfileType(
                    supportingProjectionList.get(PhoneHmiConstants.DEFAULT_INDEX_ZERO));
        } else if (supportingProjectionList.size() > PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            // The device supports the multiple projection profiles(i.e, (AA and CL) or (CP and CL))
            // So create the new list item for CarLife profile.
            // According to the discussions with the senior developers regarding the modification
            // made in the requirement, we need to comment the following code snippet.
            // That is why showing the same device twice considered as a bug (Jira Ticket CACDF-26275).
            // In future, if we need this feature, we can uncomment the same.
            // Requirement Modification - carLife supported devices needs to be shown in the
            // device list only in wired connection, not in wireless connection
            /*carLifeListData = createPairedDeviceListItem(deviceData);
            if (supportingProjectionList.contains(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE)) {
                carLifeListData.setProjectionProfileType(
                        PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "The carLife projection "
                        + "is not available");
                mLogUtility.info(PhoneHmiLogIds.PHONE_CAR_LIFE_PROJECTION_NOT_AVAILABLE);
            }*/

            if (supportingProjectionList.contains(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE)) {
                listData.setProjectionProfileType(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
            } else if (supportingProjectionList.contains(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE)) {
                listData.setProjectionProfileType(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "The carPlay and android auto "
                        + "projection not available");
                mLogUtility.info(PhoneHmiLogIds.PHONE_CAR_LIFE_AND_ANDROID_AUTO_PROJECTION_NOT_AVAILABLE);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "supportingProjectionList.size() : "
                    + supportingProjectionList.size());
            mLogUtility.info(PhoneHmiLogIds.PHONE_SUPPORTING_PROJECTION_LIST_SIZE, supportingProjectionList.size());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to create the Global DND list item.
     * @return ListData : Return the ListData of Global DND.
     */
    @NonNull
    private ListData createGlobalDndListItem() {
        return new ListData(
                PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_DO_NOT_DISTURB,
                PhoneStringConstants.DeviceList.DO_NOT_DISTURB,
                PhoneHmiConstants.DEVICE_LIST_TYPE_ONE_SWITCH, false);
    }

    /**
     * @brief Method used to create the MultiPhone support list item.
     * @return ListData : Return the ListData of MultiPhone support.
     */
    @NonNull
    private ListData createMultiPhoneSupportItem() {
        return new ListData(
                PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_MULTI_PHONE_SUPPORT,
                PhoneStringConstants.DeviceList.ENABLE_TWO_ACTIVE_PHONES,
                PhoneHmiConstants.DEVICE_LIST_TYPE_ONE_SWITCH, false);
    }

    /**
     * @brief Method used to create the Paired device item.
     * @param deviceData : Contains the paired device details.
     * @return ListData : Return the ListData of paired device.
     */
    private ListData createPairedDeviceListItem(@NonNull DeviceData deviceData) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "device name : "
                + deviceData.getDeviceName() + " Id : " + deviceData.getDeviceId());
        mLogUtility.info(PhoneHmiLogIds.PHONE_PAIRED_DEVICE_LIST_ITEM_NAME, deviceData.getDeviceName());
        mLogUtility.info(PhoneHmiLogIds.PHONE_PAIRED_DEVICE_LIST_ITEM_ID, deviceData.getDeviceId());
        ListData listData = new ListData(
                PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_PAIRED_DEVICE,
                deviceData.getDeviceName(),
                PhoneHmiConstants.DEVICE_LIST_TYPE_PAIRED_DEVICE, false);
        listData.setDeviceData(deviceData);
        int favoriteIndex = getDeviceFavoriteIndex(deviceData.getDeviceId());
        listData.setDeviceFavorite(favoriteIndex);
        listData.setFavoriteTwoEnableStatus(isFavoriteTwoEnable(deviceData.getDeviceId()));
        listData.setProjectionProfileType(PhoneHmiConstants.KEY_PROJECTION_INVALID);
        if (favoriteIndex != PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_INVALID) {
            listData.setListItemType(PhoneHmiConstants.DEVICE_LIST_TYPE_FAVORITE_DEVICE);
        }
        return listData;
    }

    /**
     * @brief Method used to return the enable status of favorite two item.
     *        The favorite two item displayed inside the device setting screen.
     *        We need to disable the favorite two options in following scenarios.
     *        Scenario 1 : If no favorite devices are available
     *        Scenario 2 : If selected device is favorite one.
     * @param deviceId : Contains the device Id
     * @return int : Return the enable status of favorite two.
     *              True- Enable the Favorite two in device setting screen
     *              False- Disable the Favorite two in device setting screen
     */
    private boolean isFavoriteTwoEnable(@NonNull String deviceId) {
        TraceLog.entryLog();
        boolean enable = true;
        List<String> favoriteDeviceList = getFavoriteDeviceListIds();
        if (favoriteDeviceList != null && !favoriteDeviceList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favoriteDeviceList.size() : "
                    + favoriteDeviceList.size());
            mLogUtility.info(PhoneHmiLogIds.PHONE_FAVORITE_DEVICE_LIST_SIZE, favoriteDeviceList.size());
            if (favoriteDeviceList.size()
                    >= PhoneHmiConstants.FavoriteDeviceCountIndices.FAVORITE_COUNT_ONE) {
                String favoriteDeviceId = favoriteDeviceList.get(
                        PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_ZERO);
                //Valid favorite deviceId is provided from service side
                // (i.e, favorite deviceId is NonNull)
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favoriteDeviceId : "
                        + favoriteDeviceId + " deviceId : " + deviceId);
                mLogUtility.info(PhoneHmiLogIds.PHONE_FAVORITE_DEVICE_ID, favoriteDeviceId);
                if (favoriteDeviceId.equals(deviceId)) {
                    enable = false;
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favoriteDeviceId is not "
                            + "equal to deviceId");
                    mLogUtility.info(PhoneHmiLogIds.PHONE_FAVORITE_DEVICE_ID_NOT_EQUAL_TO_DEVICE_ID);
                }
            } else {
                //Do nothing
            }
        } else {
            enable = false;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favoriteDeviceList is null or empty");
            mLogUtility.warn(PhoneHmiLogIds.DDM_IFTE_FVRT_DVC_LIST_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "enable : " + enable);
        TraceLog.exitLog();
        return enable;
    }

    /**
     * @brief Function used to get the favorite device index.
     * @param deviceId : Contains the device Id
     * @return int : Return the favorite index. Favorite One - 0, Favorite Two - 1, Unavailable - -1
     */
    private int getDeviceFavoriteIndex(@NonNull String deviceId) {
        TraceLog.entryLog();
        int favoriteIndex = PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_INVALID;
        List<String> favoriteDeviceList = getFavoriteDeviceListIds();

        if (favoriteDeviceList != null && !favoriteDeviceList.isEmpty()) {
            favoriteIndex = favoriteDeviceList.indexOf(deviceId);
            if (favoriteIndex != PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_INVALID) {
                favoriteIndex++;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favoriteDeviceList is null or empty");
            mLogUtility.warn(PhoneHmiLogIds.DDM_GDFI_FVRT_DVC_LIST_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DiviceDetailsMOdel_getDeviceFavoriteIndex()_deviceId : " + deviceId
                + " favoriteIndex : " + favoriteIndex);
        mLogUtility.info(PhoneHmiLogIds.PHONE_FAVORITE_DEVICE_INDEX, favoriteIndex);
        TraceLog.exitLog();
        return favoriteIndex;
    }

    /**
     * @brief This method is used get the paired devices list.
     * @return Map&lt;String, DeviceData&gt; : Contains the paired devices map.
     */
    @Nullable
    @Override
    public Map<String, DeviceData> getPairedDevicesListMap() {
        TraceLog.entryLog();
        if (mPairedDeviceListMap == null) {
            if (mDeviceServiceInterface != null) {
                mPairedDeviceListMap = mDeviceServiceInterface.getPairedDeviceList();
            }
            if (mPairedDeviceListMap != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceDetailsMOdel_getPairedDEvicesListMAp"
                        + mPairedDeviceListMap.size());
                mLogUtility.info(PhoneHmiLogIds.DDM_GET_PAIRED_DEVICES_MAP_SIZE,
                        mPairedDeviceListMap.size());
            }
        }

        TraceLog.exitLog();
        return mPairedDeviceListMap;
    }

    /**
     * @brief Method to update connected devices.
     * @param profileType : Contains the profile type of a device
     * @param deviceId : Contains the Device Id.
     * @param connectionState : Contains the profile connection status.
     */
    private synchronized void updateConnectedDevices(int profileType, @NonNull String deviceId,
                                        int connectionState) {
        TraceLog.entryLog();
        HashMap<String, DeviceData> connectedDeviceListMap = mConnectedProfileMap.get(profileType);
        if (connectedDeviceListMap == null) {
            connectedDeviceListMap = new HashMap<>();
            if (mDeviceServiceInterface != null) {
                List<DeviceData> connectedDeviceList = mDeviceServiceInterface.getConnectedDeviceList(
                        profileType);
                if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
                    for (DeviceData deviceData : connectedDeviceList) {
                        if (deviceData != null) {
                            connectedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
                        }
                    }
                }
            }
        }
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_UPDATE_CONNECTED_DEVICES_DEVICEID, deviceId);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_UPDATE_CONNECTED_DEVICES_PROFILE_TYPE_STATUS,
                new Integer[]{profileType, connectionState});
        Map<String, DeviceData> pairedDeviceListMap = getPairedDevicesListMap();
        DeviceData deviceData = null;
        if (pairedDeviceListMap != null) {
            deviceData = pairedDeviceListMap.get(deviceId);
        }
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceData: "
                    + deviceData.toString());
            mLogUtility.info(PhoneHmiLogIds.PH_DDM_UPDATE_CONNECTED_DEVICES_DATA,
                    deviceData.toString());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData: null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DeviceDetailsModel_updateConnectedDevices()_deviceData");
        }
        if (profileType == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE
                || profileType == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE
                || profileType == PhoneHmiConstants.KEY_CAR_LIFE_PROFILE) {
            if (connectionState == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
                if (deviceData != null) {
                    connectedDeviceListMap.put(deviceId, deviceData);
                }
            } else if (connectionState == PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT) {
                connectedDeviceListMap.remove(deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "updateConnectedDevices:unhandled Connection Status"
                        + connectionState);
                mLogUtility.warn(PhoneHmiLogIds.DDM_UPDATE_CONNECTED_DEVICES_CNCTN_STATUS);

            }
        } else {
            if (connectionState == BluetoothProfile.STATE_CONNECTED) {
                if (deviceData != null) {
                    connectedDeviceListMap.put(deviceId, deviceData);
                }
            } else if (connectionState == BluetoothProfile.STATE_DISCONNECTED) {
                connectedDeviceListMap.remove(deviceId);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled Connection Status"
                        + connectionState);
                mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_UNHANDLED_CONNECTION_STATE, connectionState);
            }
        }
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_UPDATE_CONNECTED_DEVICES_SIZE,
                connectedDeviceListMap.size());
        mConnectedProfileMap.put(profileType, connectedDeviceListMap);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update connected devices.
     * @param phoneData : Instance of PhoneData.
     */
    @Override
    public void updateConnectedProfiles(@NonNull final PhoneData phoneData) {
        TraceLog.entryLog();
        int profileType = phoneData.getProfileType();
        String deviceId = phoneData.getDeviceId();
        int profileStatus = phoneData.getProfileStatus();

        updateConnectedDevices(profileType, deviceId, profileStatus);

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to change the profile state
     * @param deviceId : ID of the device
     * @param functionType : The type of the function Phone/Media/Projection
     * @param state : Status of the profile
     */
    @Override
    public void changeFunctionIconState(String deviceId, int functionType, int state) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DiviceDetailsMOdel_changeFunctionIconState()_deviceId : " + deviceId
                + ", functionType : " + functionType + ", state : " + state);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_FUNCTION_ICON_STATE,
                new Integer[]{functionType, state});
        mDeviceServiceInterface.changeFunctionIconState(deviceId, functionType, state);
        if (functionType == PhoneHmiConstants.FUNCTION_MEDIA
                && state == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
            setIsAvrcpConnected(false);
            setIsA2dpConnected(false);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "BTSA_Connect_Called");
            mDeviceListDataForBtsa = deviceId;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Function_icon_mDeviceListDataForBtsa" + mDeviceListDataForBtsa);
            if (mDeviceListDataForBtsa != null) {
                mLogUtility.info(PhoneHmiLogIds.PHONE_FUNCTION_ICON_DEVICELISTFORBTSA,
                        mDeviceListDataForBtsa);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "ChangeFunctionIconState_SUCCESS_mDeviceListDataForBtsa is null");
                mLogUtility.warn(PhoneHmiLogIds.DDM_CFIS_DEVICELISTFORBTSA_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "BTSA_connect_not_called");
            mLogUtility.info(PhoneHmiLogIds.PHONE_FUNCTION_ICON_BTSA_NOT_CALLED);
        }
    }

    /**
     * @brief Function used to change the profile state
     * @param deviceId : ID of the device
     * @param functionType : The type of the function Phone/Media/Projection
     * @param state : Status of the profile
     * @param isManualChange : Used to identify the connection status whether manual or not
     */
    @Override
    public void deviceConnectionStatusChange(String deviceId, int functionType, int state,
                                             boolean isManualChange) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DiviceDetailsMOdel_deviceConnectionStatusChange()_deviceId : " + deviceId
                + ", functionType : " + functionType + ", state : " + state
                + ", isManualChange : " + isManualChange);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_FUNCTION_ICON_STATE,
                new Integer[]{functionType, state});
        mDeviceServiceInterface.deviceConnectionStatusChange(deviceId, functionType, state,
                isManualChange);
    }

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device .
     */
    @Override
    public void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_ON_DEVICE_DELETION);
        if (sCallDetailsModel != null) {
            sCallDetailsModel.onDeviceDeletion(deviceId, isLeastUsedDevice, deviceData);
        }
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.onDeviceDeletion(deviceId, isLeastUsedDevice, deviceData);
        }
        checkAndNotifyGlobalDndByForce();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the call status changes to phone fragment presenter
     */
    @Override
    public void rebindSuccessDeviceManager() {
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "rebindSuccessDeviceManager: ");
        reInitValues();
    }

    /**
     * @brief Method used to notify the call status changes to phone fragment presenter
     */
    private synchronized void reInitValues() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "reInitValues: ");
        mLogUtility.info(PhoneHmiLogIds.DDM_REINITVALUES_ENTRY);
        mActivePhone = null;
        mPairedDeviceListMap = null;
        mFavoriteDeviceList = null;
        mIsMultiPhoneSupportEnabled = null;
        mSortedDeviceList = null;
        mActicecalldevice = null;
        mConnectedProfileMap = new HashMap<>();
        //CACDF-68349 : BT sorce switch notified.
        //on IGN, BTSA data should be cleared.
        setDeviceListDataForBtsa(null);
    }

    /**
     *@brief Method invoked when device status is changed.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        if (deviceData != null) {
            mLogUtility.info(PhoneHmiLogIds
                    .PH_DEVICE_DETAILS_MODEL_DEVICE_DATA, deviceData.toString());
        }
        if (mConnectionChangeListener != null) {
            if (deviceData != null) {
                updateConnectedDeviceList(deviceData);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DeviceDetailsModel_onDeviceDataStatusChanged deviceData is null");
                mLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_STATUS_DEVICE_ID_NULL);
            }
            mConnectionChangeListener.onDeviceDataStatusChanged(deviceData);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onDeviceDataStatusChanged mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DEVIEC_DATA_STATUS_LISTENER_NULL);
        }
    }

    /**
     *@brief Method used to update the connected device list.
     *@param deviceData : Instance of DeviceData.
     */
    private void updateConnectedDeviceList(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        if (mConnectedProfileMap != null && !mConnectedProfileMap.isEmpty()) {
            updateConnectedDeviceData(PhoneHmiConstants.KEY_HFP_PROFILE, deviceData);
            updateConnectedDeviceData(PhoneHmiConstants.KEY_PBAP_PROFILE, deviceData);
            updateConnectedDeviceData(PhoneHmiConstants.KEY_MAP_PROFILE, deviceData);
            updateConnectedDeviceData(PhoneHmiConstants.KEY_A2DP_PROFILE, deviceData);
            updateConnectedDeviceData(PhoneHmiConstants.KEY_AVRCP_PROFILE, deviceData);
            updateConnectedDeviceData(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE, deviceData);
            updateConnectedDeviceData(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE, deviceData);
            updateConnectedDeviceData(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE, deviceData);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_updateConnectedDeviceList "
                            + "mConnectedProfileMap is null or empty");
            mLogUtility.warn(PhoneHmiLogIds.DDM_UCDL_MCNCTD_PRFL_MAP_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the connected deviceData details.
     * @param profileType : Contains the profile type details
     *@param deviceData : Instance of DeviceData.
     */
    private void updateConnectedDeviceData(int profileType, @NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        HashMap<String, DeviceData> connectedDeviceListMap;
        connectedDeviceListMap = mConnectedProfileMap.get(profileType);
        if (connectedDeviceListMap != null && !connectedDeviceListMap.isEmpty()) {
            if (connectedDeviceListMap.containsKey(deviceData.getDeviceId())) {
                DeviceData connectedDeviceData = connectedDeviceListMap.get(deviceData.getDeviceId());
                if (getProfileStatusFromDeviceData(connectedDeviceData, profileType)
                        == getProfileStatusFromDeviceData(deviceData, profileType)) {
                    connectedDeviceListMap.put(connectedDeviceData.getDeviceId(), deviceData);
                } else {
                    // Do nothing
                }
            } else {
                // Do nothing
            }
            mLogUtility.info(PhoneHmiLogIds.PH_DEVICE_DETAILS_MODEL_UPDATE_CONNECTED_DEVICE_LIST,
                    connectedDeviceListMap.size());
            mConnectedProfileMap.put(profileType, connectedDeviceListMap);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_updateConnectedDeviceData "
                            + "connectedDeviceListMap is null or empty");
            mLogUtility.warn(PhoneHmiLogIds.DDM_UCDD_CNCTD_DVC_LIST_MAP_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the profile status from the deviceData details.
     * @param deviceData : Contains the device data details
     * @param profileType : Contains the profile type details
     * @return int : Return HFP profile connection details
     *               0 - The profile is in disconnected state
     *               1 - The profile is in connecting state
     *               2 - The profile is in connected state
     *               3 - The profile is in disconnecting state
     */
    private int getProfileStatusFromDeviceData(DeviceData deviceData, int profileType) {
        TraceLog.entryLog();
        Integer status = PhoneHmiConstants.INVALID_TYPE;
        if (deviceData != null) {
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            status = profileMap.get(profileType);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_getProfileStatusFromDeviceData()_device_Data is null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status : " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method will be invoked when a supported profile list change is received
     *        from Phone service.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onSupportedProfileListChanged(@NonNull DeviceData deviceData) {
        //if paired list null, then need to fetch device list from service.
        getPairedDevicesListMap();
        if (mConnectionChangeListener != null) {
            if (deviceData != null && mPairedDeviceListMap != null) {
                String deviceId = deviceData.getDeviceId();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id=> "
                        + deviceId);
                mLogUtility.info(PhoneHmiLogIds.PHONE_CONNECTED_DEVICE_ID, deviceId);
                mPairedDeviceListMap.put(deviceId, deviceData);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DeviceDetailsModel_onSupportedProfileListChanged()_device_Data is null");
                mLogUtility.warn(PhoneHmiLogIds.DDM_OSPLC_DVC_DATA_NULL);
            }
            mConnectionChangeListener.onSupportedProfileListChanged(deviceData);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onSupportedProfileListChanged mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_OSPLC_MCNNCTN_CHNG_LSTNR_NULL);
        }
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        mActivePhone = deviceId;
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(@NonNull String deviceId, int hfpStatus) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_ACTIVE_DEVICE_ID, deviceId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_ACTIVE_HFP_STATUS, hfpStatus);
        if (mIdRequestedForDisconnect != null && mIdRequestedForDisconnect.equals(deviceId)) {
            mIdRequestedForDisconnect = null;
        }
        if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT) {
            //CACDF-44050 : fix for closing the transfer call popup
            checkAndCancelTransferCallpopup(deviceId);

            mConnectedDeviceDetailsList.remove(deviceId);
            if (deviceId.equals(mUserSelectedId)) {
                mUserSelectedId = null;
                if (mActivePhoneChangeListener != null) {
                    mActivePhoneChangeListener.onActivePhoneChangeInDisconnection(getActivePhone());
                }
            }
        } else if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
            getConnectedDeviceDetails(deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hfpStatus  : " + hfpStatus);
        }
        if (mIProfileDetailsModel != null) {
            mIProfileDetailsModel.onHfpStatusChanged(deviceId, hfpStatus);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DDM_OHCSC_MIPRFL_DTLS_MODEL_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onHfpConnectionStatusChanged"
                            + "DeviceDetailsModel_onHfpConnectionStatusChanged()_mIProfileDetailsModel is null");
        }
        checkAndNotifyGlobalDndByForce();
    }

    /**
     * @brief This method will be invoked when PBAP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param pbapStatus : PBAP status.
     */
    @Override
    public void onPbapConnectionStatusChanged(@NonNull String deviceId, int pbapStatus) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when A2dp connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param a2dpStatus : A2dp status.
     */
    @Override
    public void onA2dpConnectionStatusChanged(@NonNull String deviceId, int a2dpStatus) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "a2dpStatus  : " + a2dpStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_A2DP_CONNECTION_STATUS, a2dpStatus);
        if (mIProfileDetailsModel != null) {
            mIProfileDetailsModel.onA2dpStatusChanged(deviceId, a2dpStatus);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DDM_OA2CSC_MIPRFL_DTLS_MODEL_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onA2dpConnectionStatusChanged"
                            + "DeviceDetailsModel_onA2dpConnectionStatusChanged()_mIProfileDetailsModel is null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "A2dp_mDeviceListDataForBtsa" + mDeviceListDataForBtsa);
        if (mDeviceListDataForBtsa != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_A2DP_DEVICE_LIST_DATA_BTSA,
                    mDeviceListDataForBtsa);
            // For CACAQ-9325 : Source switch to BTSA by calling Media API
            if (a2dpStatus == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT
                    && mDeviceListDataForBtsa.equals(deviceId)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "A2dpConnected_for_Source_Switch");
                mLogUtility.info(PhoneHmiLogIds.PHONE_A2DP_CONNECTED_FOR_SOURCE_SWITCH);
                mIsA2dpConnected = true;
                mConnectionChangeListener.notifySourceSwitchToMedia();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DDM_onA2dpConnectionStatusChanged_mDeviceListDataForBtsa is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_A2DP_CONN_STATUS_DEVICELISTFORBTSA_NULL);
        }
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param avrcpStatus : Avrcp status.
     */
    @Override
    public void onAvrcpConnectionStatusChanged(@NonNull String deviceId, int avrcpStatus) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "avrcpStatus  : " + avrcpStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_AVRCP_CONNECTION_STATUS, avrcpStatus);
        if (mIProfileDetailsModel != null) {
            mIProfileDetailsModel.onAvrcpStatusChanged(deviceId, avrcpStatus);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_DETAILS_MODEL_PROFILE_DETAILS_OBJECT_NULL,
                    "DeviceDetailsModel_onAvrcpConnectionStatusChanged"
                            + "DeviceDetailsModel_onAvrcpConnectionStatusChanged()_mIProfileDetailsModel is null");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onAvrcpConnectionStatusChanged"
                            + " DeviceDetailsModel_onAvrcpConnectionStatusChanged()_mIProfileDetailsModel is null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Avrcp_mDeviceListDataForBtsa" + mDeviceListDataForBtsa);
        if (mDeviceListDataForBtsa != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_AVRCP_DEVICE_LIST_DATA_BTSA,
                    mDeviceListDataForBtsa);
            // For CACAQ-9325 : Source switch to BTSA by calling Media API
            if (avrcpStatus == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT
                    && mDeviceListDataForBtsa.equals(deviceId)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "AvrcpConnected_for_Source_Switch");
                mLogUtility.info(PhoneHmiLogIds.PHONE_AVRCP_CONNECTED_FOR_SOURCE_SWITCH);
                mIsAvrcpConnected = true;
                mConnectionChangeListener.notifySourceSwitchToMedia();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DDM__onAvrcpConnectionStatusChanged_mDeviceListDataForBtsa is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_AVRCP_CONN_STATUS_DEVICELISTFORBTSA_NULL);
        }
    }

    /**
     * @brief This method is used to get Avrcp connection status.
     * @return boolean : Return TRUE if Avrcp connected else FALSE
     */
    public boolean getIsAvrcpConnected() {
        return mIsAvrcpConnected;
    }

    /**
     * @brief This method is used to get A2dp connection status.
     * @return boolean : Return TRUE if A2dp connected else FALSE
     */
    public boolean getIsA2dpConnected() {
        return mIsA2dpConnected;
    }

    /**
     * @brief This method is used to set Avrcp connection status.
     * @param status : Represents the Avrcp status.
     */
    public void setIsAvrcpConnected(boolean status) {
        mIsAvrcpConnected = status;
    }

    /**
     * @brief This method is used to set A2dp connection status.
     * @param status : Represents the A2dp status.
     */
    public void setIsA2dpConnected(boolean status) {
        mIsA2dpConnected = status;
    }

    /**
     * @brief This method is used to set DeviceListDataForBtsa
     * @param deviceListDataForBtsa : Represents the device Id.
     */
    public void setDeviceListDataForBtsa(String deviceListDataForBtsa) {
        TraceLog.entryLog();
        mDeviceListDataForBtsa = deviceListDataForBtsa;
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param projectionStatus : Projection status.
     * @param profileType : Projection profile type.
     */
    @Override
    public void onProjectionConnectionStatusChanged(@NonNull String deviceId, int projectionStatus, int profileType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDM OPCSC deviceId = [" + deviceId
                + "], projectionStatus = [" + projectionStatus + "], profileType = [" + profileType + "]");
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_PROJECTION_CONNECTION_STATUS_DEVICE_ID,
                deviceId);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_PROJECTION_CONNECTION_STATUS,
                new Integer[]{projectionStatus, profileType});
        if (mIdRequestedForDisconnect != null && mIdRequestedForDisconnect.equals(deviceId)) {
            if (profileType == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE && (projectionStatus
                    == PhoneHmiConstants.ProjectionStatus.STATE_ACTIVE)) {
                //While receiving the AA profile status is connected, need to reset the connection
                //requtest device value
                mIdRequestedForDisconnect = null;
            }
        }
        if (mIProfileDetailsModel != null) {
            mIProfileDetailsModel.onProjectionStatusChanged(deviceId, projectionStatus, profileType);
            if (profileType == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE && (projectionStatus
                    == PhoneHmiConstants.ProjectionStatus.STATE_AVAILABLE || projectionStatus
                    == PhoneHmiConstants.ProjectionStatus.STATE_ACTIVE)) {
                DeviceData deviceData = getDeviceDataFromDeviceId(deviceId);
                if (deviceData != null) {
                    boolean isHfpEnabled = deviceData.getProfileEnableStatus().get(
                            PhoneHmiConstants.KEY_HFP_PROFILE);
                    int hfPConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants
                            .KEY_HFP_PROFILE);
                    boolean isHfpConnected = false;
                    if (hfPConnectionStatus == BluetoothProfile.STATE_CONNECTED) {
                        isHfpConnected = true;
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "isHfpEnabled  : " + isHfpEnabled
                                    + "isHfpConnected  : " + isHfpConnected);
                    mLogUtility.info(
                            PhoneHmiLogIds.PH_DDM_PROJECTION_CONNECTION_STATUS_IS_HFP_ENABLE,
                            isHfpEnabled);
                    mLogUtility.info(
                            PhoneHmiLogIds.PH_DDM_PROJECTION_CONNECTION_STATUS_IS_HFP_CONNECTED,
                            isHfpConnected);
                    if (isHfpConnected) {
                        if (sCallDetailsModel != null) {
                            List<CallData> callDataList = sCallDetailsModel.getAllCurrentCalls();
                            if (callDataList != null && !callDataList.isEmpty()) {
                                mPhoneCallbackManagerModel.notifyCallStatusForce(callDataList);
                                // CACAQ-8255: Show/Hide incoming call based on projection foreground/background
                            } else {
                                mLogUtility.warn(PhoneHmiLogIds.DDM_OPCSC_CALL_DATA_LIST_NULL);
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "callDataList value is null or empty");
                            }
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "DeviceDetailsModel_onProjectionConnectionStatusChanged()_device_Data is null");
                    mLogUtility.warn(PhoneHmiLogIds.DDM_OPCSC_DVC_DATA_NULL);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DDM_OPCSC_MIPRFL_DTLS_MODEL_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onProjectionConnectionStatusChanged"
                            + " mIProfileDetailsModel is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief to cancel transfer call popup when HFP disconnected
     * @param deviceId : contains id of the hfp disconnected device
     */
    private void checkAndCancelTransferCallpopup(String deviceId) {
        TraceLog.entryLog();
        if (sCallDetailsModel != null) {
            List<CallData> callDataList = sCallDetailsModel.getCurrentCalls();
            if (callDataList != null && !callDataList.isEmpty()) {
                for (CallData callData : callDataList) {
                    if (callData != null && callData.getDeviceId() != null
                            && callData.getDeviceId().equals(deviceId)) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "checkandcancel"
                                + "transfercallpopup_callendedfordevice" + callData.getDeviceId());
                        cancelCallTransferPopup();
                        mLogUtility.info(PhoneHmiLogIds.PH_DDM_CACT_POPUP_DISCONNECT_HFP, deviceId);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "calldata is null"
                                + " or disconnected device is not having active call ");
                        mLogUtility.info(PhoneHmiLogIds.PH_DDM_CACT_POPUP_CALL_DISC_DEV_IS_NOT_INCAL);
                    }
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "calldatalist is not null or empty ");
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "calldatalist is null or "
                        + "empty check using activedeviceid");
                mLogUtility.info(PhoneHmiLogIds.PH_DDM_CACT_POPUP_CALL_DATA_LIST_IS_NULL_OR_EMPTY);
                if (mActicecalldevice != null && mActicecalldevice.equals(deviceId)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "checkandcanceltransfercallpopup_activecalldevice" + mActicecalldevice);
                    cancelCallTransferPopup();
                    mLogUtility.info(PhoneHmiLogIds.PH_DDM_CACT_POPUP_DISCONNECT_HFP, deviceId);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "active call device id is null");
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "calldetailsmodel is null");
            mLogUtility.info(PhoneHmiLogIds.PH_DDM_CACT_POPUP_CALL_DETAILSMODEL_ISNULL);
        }
        mActicecalldevice = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to cancel call transfer popup.
     */
    private void cancelCallTransferPopup() {
        TraceLog.entryLog();
        if (TransferAndStartProjectionPopupHandler.getReceiptInstanceMap().size()
                > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            HashMap<Integer, TransferAndStartProjectionPopupHandler> receiptInstanceMap
                    = TransferAndStartProjectionPopupHandler.getReceiptInstanceMap();
            Set<Integer> receiptList = receiptInstanceMap.keySet();
            for (Integer receipt : receiptList) {
                TransferAndStartProjectionPopupHandler transferAndStartProjectionPopupHandler
                        = receiptInstanceMap.get(receipt);
                transferAndStartProjectionPopupHandler.cancelPopupAndStartProjection(receipt);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "transfercall popup not available");
            mLogUtility.info(PhoneHmiLogIds.PH_DDM_CANCEL_CALL_TRANSFER_POPUP_SIZE_IS_ZERO);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Bluetooth device capabilities changed.
     * @param deviceId : Device MAC address.
     */
    @Override
    public void onBtDeviceCapabilitiesChanged(String deviceId) {
        TraceLog.entryLog();
        if (deviceId != null && mConnectionChangeListener != null) {
            mConnectionChangeListener.onBtDeviceCapabilitiesChanged(deviceId);
            // If current displayed screen is pairing progress screen, then continue pairing by moving to
            // pairing success screen. Projection support will be notified after success screen.
            mLogUtility.info(PhoneHmiLogIds.DDM_BT_CAPABILITIES_PAIRING_PROGRESS_STATUS, mPairingProgressShowStatus);
            if (mPairingProgressShowStatus && !isAnyCallActive()) {
                // After getting device capabilities change pairing progress screen to pairing
                // success screen.
                mConnectionChangeListener.onPairingStatusChanged(PhoneConstants.SUCCESS);
            } else if (mConnectionChangeListener.isProjectionSwitchPopupShowing()) {
                // Do not show projection enable popup if projection disconnection popup is showing currently.
                // After disconnection popup, based on projection support, projection enable popup will be shown.
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "disconnection popup shown. projection enable"
                        + " popup not shown");
                mLogUtility.info(PhoneHmiLogIds.DDM_ON_BT_DEVICE_CAPABILITIES_CHANGED_POPUP_NOT_SHOWN);
            } else {
                // If current screen is not pairing progress page, show the projection enable
                // screen as a separate popup.
                sLastViewedScreenId = PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE;
                Map<String, DeviceData> pairedDevicesListMap = getPairedDevicesListMap();
                if (pairedDevicesListMap != null) {
                    DeviceData deviceData = pairedDevicesListMap.get(deviceId);
                    if (deviceData != null) {
                        String capabilities = deviceData.getProjectionCapabilities();
                        int profile = DeviceConstants.DEFAULT_PROFILE_TYPE;
                        if (capabilities != null) {
                            if (capabilities.contains(DeviceConstants.Capability.WIFI_CARPLAY)) {
                                profile = DeviceConstants.PROFILE_CAR_PLAY;
                            } else if (capabilities.contains(DeviceConstants.Capability.WIFI_ANDROIDAUTO)) {
                                profile = DeviceConstants.PROFILE_ANDROID_AUTO;
                            } else {
                                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid device capability");
                                mLogUtility.warn(PhoneHmiLogIds.DDM_BT_DEVICE_CAP_CHANGE_INVALID_DEVICE_CAPABILITY);
                            }
                        } else {
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Capabilities is null");
                        }
                        if (profile != DeviceConstants.DEFAULT_PROFILE_TYPE) {
                            mConnectionChangeListener.showProjectionEnablePopup(deviceId, profile);
                        } else {
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "invalid profile");
                        }
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "pairedDevicesListMap is null");
                    mLogUtility.warn(PhoneHmiLogIds.DEVICE_DETAILS_MODEL_PAIRED_DEVICES_LIST_MAP_NULL);
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceId is null or mConnectionChangeListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) {
        setTbmCallStatus(eCallStatus);
        int callType = DeviceConstants.EPhoneCallType.NO_CALL;
        if (eCallStatus == DeviceConstants.EPhoneCallStatus.STARTED) {
            callType = getEcallType();     //get tbm call type from service
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Calltype : " + callType);
        mLogUtility.info(PhoneHmiLogIds.NTCSC_TBM_CALL_TYPE, callType);
        setTbmCallType(callType);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CallStatus : " + eCallStatus);
        mLogUtility.info(PhoneHmiLogIds.NTCSC_TBM_CALL_STATUS, eCallStatus);
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.notifyTbmCallStateChanged(eCallStatus);
        }
    }

    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    @Override
    public void packageNameOnTopActivityChanged(String packageName) {
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.packageNameOnTopActivityChanged(packageName);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_packageNameOnTopActivityChanged"
                            + "mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_PNOTAC_MCNNCTN_CHNG_LSTNR_NULL);
        }
    }

    /**
     * @brief Method to notify screen off status changed.
     * @param screenOffStatus : screen off status.
     */
    @Override
    public void notifyScreenOffStatusChanged(int screenOffStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyScreenOffStatusChanged"
                + screenOffStatus);
        mLogUtility.info(PhoneHmiLogIds.DDM_NOTIFY_SCREEN_OFF_STATUS_CHANGED, screenOffStatus);
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.notifyScreenOffStatusChanged(screenOffStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify any change in vehicle power state
     * @param powerState : represents the newly changed power state
     */
    @Override
    public void onPowerStatusChanged(int powerState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDM_PowerStatus: " + powerState);
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.onPowerStatusChanged(powerState);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DDP mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_PSC_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating DND status forcefully.
     */
    @Override
    public void checkAndNotifyGlobalDndByForce() {
        TraceLog.entryLog();
        boolean expectedGlobalDndStatus = false;
        Map<String, DeviceData> pairedDeviceListMap = getPairedDevicesListMap();
        if (pairedDeviceListMap != null && !pairedDeviceListMap.isEmpty()) {
            List<DeviceData> connectedDeviceList = getConnectedEnabledDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
            if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
                for (DeviceData deviceData : connectedDeviceList) {
                    if (deviceData != null) {
                        if (!deviceData.getDndStatus()) {
                            //If any of the connected device's DND status is false, then global DND should be false.
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "expectedGlobalDndStatus: " + expectedGlobalDndStatus);
                            expectedGlobalDndStatus = false;
                            break;
                        }
                        expectedGlobalDndStatus = true;
                    }
                }
            } else {
                expectedGlobalDndStatus = false;
            }
        } else {
            //if paired device list is empty, need to make Global DND as OFF.
            expectedGlobalDndStatus = false;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDM_checkAndNotifyDNDByForce_expectedGlobalDndStatus: "
                + expectedGlobalDndStatus);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_CHK_NTFY_DND_EXPCTD_DND_STATUS, expectedGlobalDndStatus);
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.notifyForceDndStatusChanged(expectedGlobalDndStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DDM_heckAndNotifyDNDByForce_mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_PSC_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying market type change.
     * @param marketType : market type.
     */
    @Override
    public void notifyMarketTypeChanged(int marketType) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEV_DETAILS_MODEL_NEW_MARKET_TYPE, marketType);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceDetailModel marketType :"
                + marketType);
        mMarketArea = marketType;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check active calls
     * @return boolean isAnyCallActive
     */
    private boolean isAnyCallActive() {
        TraceLog.entryLog();
        boolean isAnyCallActive = false;
        if (mPhoneServiceInterface != null) {
            List<CallData> currentCalls = mPhoneServiceInterface.getCurrentCalls();
            if (currentCalls != null) {
                if (!currentCalls.isEmpty()) {
                    isAnyCallActive = true;
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "currentCalls is null");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "DeviceDetailsMOdel_isAnyCallActive()_mPhoneServiceInterface is null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isAnyCallActive = [" + isAnyCallActive + "]");
        TraceLog.exitLog();
        return isAnyCallActive;
    }

    /**
     * @brief This method is used get the connection status of device.
     * @param deviceId : Device id of connected device.
     * @return DeviceData : Device details
     */
    @Override
    public DeviceData getDeviceConnectionStatus(String deviceId) {
        TraceLog.entryLog();
        Map<String, DeviceData> pairedDeviceListMap = getPairedDevicesListMap();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pairedDeviceListMap: "
                + pairedDeviceListMap);
        DeviceData deviceData = null;
        if (pairedDeviceListMap != null) {
            deviceData = pairedDeviceListMap.get(deviceId);
            if (deviceData != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData: "
                        + deviceData.toString());
                mLogUtility.info(PhoneHmiLogIds.PHONE_ACTIVE_DEVICE_DATA, deviceData.toString());
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData: null");
                mLogUtility.warn(PhoneHmiLogIds.DDM_GDCS_DVC_DATA_NULL);
            }
        }
        TraceLog.exitLog();
        return deviceData;
    }

    /**
     * @brief This method is used set the connection requested device information.
     * @param deviceId : Device Id of connected requested device.
     * @param profileType : Profile type of connected requested device.
     */
    @Override
    public void setConnectionRequestedDevice(@Nullable String deviceId, int profileType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Previous mConnectionRequestedDevice: " + mConnectionRequestedDevice);
        mLogUtility.info(PhoneHmiLogIds.PHONE_PREVIOUS_CONNECTION_REQUESTED_DEVICE,
                "Previous: " + mConnectionRequestedDevice);
        if (deviceId == null) {
            mConnectionRequestedDevice.remove(profileType);
        } else {
            mConnectionRequestedDevice.put(profileType, deviceId);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "After mConnectionRequestedDevice: " + mConnectionRequestedDevice);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CURRENT_CONNECTION_REQUESTED_DEVICE,
                "After : " + mConnectionRequestedDevice);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used get the connection requested device information.
     * @return HashMap&lt;Integer, String&gt; : Returns the HashMap of connection requested device.
     */
    @Nullable
    @Override
    public HashMap<Integer, String> getConnectionRequestedDevice() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mConnectionRequestedDevice: "
                + mConnectionRequestedDevice);
        mLogUtility.info(PhoneHmiLogIds.PHONE_GET_CURRENT_CONNECTION_REQUESTED_DEVICE,
                mConnectionRequestedDevice.size(), "mConnectionRequestedDevice: "
                + mConnectionRequestedDevice);
        return mConnectionRequestedDevice;
    }

    /**
     * @brief Function used to get Active phone.
     * @return String : Device Address.
     */
    public String getActivePhone() {
        TraceLog.entryLog();
        String activePhoneForHmi;

        if (mUserSelectedId != null && !mUserSelectedId.equals(PhoneHmiConstants.STRING_EMPTY)) {
            activePhoneForHmi = mUserSelectedId;
        } else if (mActivePhone == null) {
            activePhoneForHmi = getActivePhoneFromService();
        } else {
            activePhoneForHmi = mActivePhone;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "active phone for HMI  : "
                + activePhoneForHmi);
        mLogUtility.info(PhoneHmiLogIds.PHONE_ACTIVE_DEVICE_FOR_HMI, activePhoneForHmi);

        TraceLog.exitLog();
        return activePhoneForHmi;
    }

    /**
     * @brief Method used to set Inquiry dialog shown status.
     * @param status : Inquiry dialog shown status.
     */
    @Override
    public void setInquiryDialogStatus(boolean status) {
        TraceLog.entryLog();
        mInquiryDialogStatus = status;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setInquiryDialogStatus: " + mInquiryDialogStatus);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_SET_INQUIRY_DIALOG_SHOWN_STATUS, mInquiryDialogStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get Inquiry dialog shown status.
     * @return boolean : Inquiry dialog shown status.
     */
    @Override
    public boolean isInquiryDialogShowing() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Inquiry dialog status  : "
                + mInquiryDialogStatus);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_GET_INQUIRY_DIALOG_SHOWN_STATUS, mInquiryDialogStatus);
        TraceLog.exitLog();
        return mInquiryDialogStatus;
    }

    /**
     * @brief Function used to get TBM Ecall status.
     * @return int : TBM call status
     */
    public int getTbmCallStatus() {
        return mTbmCallStatus;
    }

    /**
     * @brief Function used to set TBM Ecall status.
     * @param callStatus : TBM Call status
     */
    public void setTbmCallStatus(int callStatus) {
        mTbmCallStatus = callStatus;
    }

    /**
     * @brief Function used to get TBM Ecall type.
     * @return int : TBM call type
     */
    public int getTbmCallType() {
        return mTbmCallType;
    }

    /**
     * @brief Function used to set TBM Ecall type.
     * @param callType : TBM Call type
     */
    public void setTbmCallType(int callType) {
        mTbmCallType = callType;
    }

    /**
     * @brief Function used to notify the favorite device list changes.
     * @param favoriteDeviceList : Hold the favorite device list.
     */
    @Override
    public void onFavoriteDeviceListChange(List<String> favoriteDeviceList) {
        TraceLog.entryLog();
        mFavoriteDeviceList = new ArrayList<>(favoriteDeviceList);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_ON_FAVORITE_LIST_CHANGED,
                mFavoriteDeviceList.toString());
        if (mFavoriteStatusChange != null) {
            mFavoriteStatusChange.onFavoriteListChanged(favoriteDeviceList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChange(List<String> sortedDeviceList) {
        TraceLog.entryLog();
        mSortedDeviceList = new ArrayList<>(sortedDeviceList);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_ON_SORTED_LIST_CHANGED,
                mSortedDeviceList.toString());
        if (mConnectionChangeListener != null && !sortedDeviceList.isEmpty()) {
            mConnectionChangeListener.onSortedDeviceListChanged(sortedDeviceList);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onSortedDeviceListChange mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_OSDLC_MCNNCTN_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get dnd status for a given device.
     * @param deviceId : represents the device id
     * @return boolean : returns dnd status.
     */
    @Override
    public boolean getDndStatus(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getDndStatus DevId " + deviceId);
        mLogUtility.info(PhoneHmiLogIds.DDM_GET_DND_STATUS_DEV_ID, deviceId);
        DeviceData deviceData = getDeviceDataFromDeviceId(deviceId);
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getDndStatus DevData " + deviceData);
            mLogUtility.info(PhoneHmiLogIds.DDM_GET_DND_STATUS_DEV_DATA, deviceData.toString());
            mDndStatus = deviceData.getDndStatus();
        }
        if (mDndStatus == null) {
            if (mDeviceServiceInterface != null) {
                mDndStatus = mDeviceServiceInterface.getDndStatus(deviceId);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.DDM_GDS_MDVC_SRVC_INTRFCE_NULL);
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDndStatus " + mDndStatus);
        mLogUtility.info(PhoneHmiLogIds.DDM_GET_DND_STATUS, mDndStatus);
        TraceLog.entryLog();
        return mDndStatus;
    }

    /**
     * @brief To get the connected device details.
     * @param deviceId : Device id of connected device.
     * @return DeviceData : instance of DeviceData
     */
    @Override
    public DeviceData getConnectedDeviceDetails(String deviceId) {
        TraceLog.entryLog();
        DeviceData deviceData;
        if (mConnectedDeviceDetailsList.isEmpty()
                || !mConnectedDeviceDetailsList.containsKey(deviceId)) {
            if (mDeviceServiceInterface != null) {
                deviceData = mDeviceServiceInterface.getConnectedDeviceDetails(deviceId);
            } else {
                deviceData = new DeviceData();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneService is "
                        + mDeviceServiceInterface);
                mLogUtility.warn(PhoneHmiLogIds.DDM_GCDD_MDVC_SRVC_INTRFCE_NULL);

            }
            //CACDF-112995:No need to put null device data,it may cause empty device details after cold boot.
            if (deviceData != null) {
                mConnectedDeviceDetailsList.put(deviceId, deviceData);
            }
        } else {
            deviceData = mConnectedDeviceDetailsList.get(deviceId);
        }

        TraceLog.entryLog();
        return deviceData;

    }

    /**
     * @brief This method is used get the enable status of device.
     * @param deviceId : Contains the device Id
     * @return boolean : Return the HFP profile's enable status.
     */
    @Override
    public boolean getDeviceHfpEnableStatus(@NonNull String deviceId) {
        TraceLog.entryLog();
        boolean isHfpEnabled = false;
        Map<String, DeviceData> pairedDeviceListMap = getPairedDevicesListMap();
        if (pairedDeviceListMap != null && !pairedDeviceListMap.isEmpty()) {
            DeviceData deviceData = pairedDeviceListMap.get(deviceId);
            if (deviceData != null) {
                isHfpEnabled = deviceData.getProfileEnableStatus().get(
                        PhoneHmiConstants.KEY_HFP_PROFILE);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DeviceDetailsModel_getDeviceHFPEnableStatus()_device_Data is null");
                mLogUtility.warn(PhoneHmiLogIds.DDM_GDHES_DVC_DATA_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pairedDeviceListMap is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_GDHES_PAIRED_DVC_LIST_MAP_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isHfpEnabled: " + isHfpEnabled);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_GET_HFP_ENABLE_STATUS, isHfpEnabled);
        TraceLog.exitLog();
        return isHfpEnabled;
    }

    /**
     * @brief This method is used get the connection state from deviceId
     * @param deviceId : Contains the device Id
     * @param functionType : Profile type
     * @return int : Return the connection status of the device.
     */
    @Override
    public int getConnectionStatusFromDeviceId(String deviceId, int functionType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId: " + deviceId + " functionType: "
                + functionType);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_MODEL_GET_CONNECTION_STATUS_DEVICE_ID, deviceId);
        int connectionStatus = PhoneHmiConstants.INVALID_TYPE;
        DeviceData deviceData = getDeviceDataFromDeviceId(deviceId);
        if (deviceData != null) {
            connectionStatus = deviceData.getProfileMap().get(functionType);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "getConnectionStatusFromDeviceId_device_Data is null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectionStatus: " + connectionStatus);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_MODEL_GET_CONNECTION_STATUS,
                new Integer[]{functionType, connectionStatus});
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief to handle the connected device details events.
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            mConnectedDeviceDetailsList.put(deviceData.getDeviceId(), deviceData);
            if (mConnectionChangeListener != null) {
                mConnectionChangeListener.onAudioGatewayStateChanged(deviceData);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mConnectionChangeListener null_Value");
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "onConnectedDeviceDetails: " + deviceData.deviceDetailsToString());
            mLogUtility.info(PhoneHmiLogIds.PHONE_CONNECTED_DEVICE_DETAILS, deviceData.deviceDetailsToString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_CONNECTED_DEVICE_DETAILS,
                    "OwnPhoneNumber: " + deviceData.deviceDataValues(), Log.INFO);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Data null ");
            mLogUtility.warn(PhoneHmiLogIds.DDM_OAGSC_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to set multi phone support status.
     * @param multiPhoneStatus : multiPhone support Status
     */
    @Override
    public void setMultiPhoneSupport(boolean multiPhoneStatus) {
        TraceLog.entryLog();
        mIsMultiPhoneSupportEnabled = multiPhoneStatus;
        mDeviceServiceInterface.setMultiPhoneSupport(multiPhoneStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get multi phone support status.
     * @param status : multiPhone support Status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        TraceLog.entryLog();
        mIsMultiPhoneSupportEnabled = status;
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.onMultiPhoneStatusChanged(status);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onMultiPhoneStatusChanged mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_OMPSC_MCNNCTN_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get multi phone support status.
     * @return mIsMultiPhoneSupportEnabled : returns multiPhone support Status
     */
    @Override
    public boolean getMultiPhoneSupport() {
        TraceLog.entryLog();
        if (mIsMultiPhoneSupportEnabled == null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsMultiPhoneSupportEnabled is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_GMPS_MIS_MLTI_PHN_SPRT_ENBLD_NULL);
            mIsMultiPhoneSupportEnabled = mDeviceServiceInterface.isMultiPhoneSupportEnabled();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsMultiPhoneSupportEnabled "
                    + mIsMultiPhoneSupportEnabled);
        }
        TraceLog.exitLog();
        //CACDF-163883 : Bacause of timing issue, mIsMultiPhoneSupportEnabled may become null
        Boolean isMultiPhoneSupportEnabled = mIsMultiPhoneSupportEnabled;
        return isMultiPhoneSupportEnabled == null ? false : isMultiPhoneSupportEnabled;
    }

    /**
     * @brief Method used to set Active Phone.
     * @param deviceId : Device Address.
     */
    @Override
    public void setActivePhone(String deviceId) {
        TraceLog.entryLog();
        if (deviceId != null) {
            setUserSelectedId(deviceId);
            if (mDeviceServiceInterface != null) {
                mDeviceServiceInterface.setActivePhone(deviceId);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DeviceDetailsModel_setActivePhone()_mDeviceServiceInterface");
                mLogUtility.warn(PhoneHmiLogIds.DDM_SAP_MDVC_SRVC_INTRFCE_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setActivePhone: " + deviceId);
            mLogUtility.info(PhoneHmiLogIds.PHONE_SET_ACTIVE_DEVICE_ID, deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Id is null ");
            mLogUtility.warn(PhoneHmiLogIds.DDM_SAP_DVC_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get Active Phone from service.
     */
    private String getActivePhoneFromService() {
        TraceLog.entryLog();
        if (mActivePhone == null) {
            mActivePhone = mDeviceServiceInterface.getActivePhoneId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getActivePhoneFromService: " + mActivePhone);
            mLogUtility.info(PhoneHmiLogIds.PHONE_GET_ACTIVE_DEVICE_ID_FROM_SERVICE, mActivePhone);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mActivePhone : " + mActivePhone);
            mLogUtility.warn(PhoneHmiLogIds.DDM_GAPFS_MACTV_PHN_NULL);
        }
        TraceLog.exitLog();
        return mActivePhone;
    }

    /**
     * @brief Method to get device discovery popup display status.
     * @param displayStatus : display status.
     */
    @Override
    public void setDiscoveryPopupDisplayStatus(int displayStatus) {
        mDeviceServiceInterface.setDiscoveryPopupDisplayStatus(displayStatus);
    }

    /**
     * @brief Method used to get the deviceData from deviceId.
     * @param deviceId : device id for the same.
     * @return DeviceData : Device data object
     */
    @Override
    public DeviceData getDeviceDataFromDeviceId(String deviceId) {
        TraceLog.entryLog();
        Map<String, DeviceData> pairedDeviceListMap = getPairedDevicesListMap();
        DeviceData deviceData = null;
        if (pairedDeviceListMap != null) {
            deviceData = pairedDeviceListMap.get(deviceId);
        }
        TraceLog.exitLog();
        return deviceData;
    }


    /**
     * @brief Function used to get the supporting profile status of corresponding profile type.
     * @param deviceData : Contains the selected device details.
     * @param profileType : Contains the profile type.
     * @return boolean : Returns the supporting status of corresponding profile type.
     *                  If that profile type supports, then return true.
     *                  Otherwise false.
     */
    @Override
    public boolean getProfileSupportingStatus(@Nullable DeviceData deviceData,
                                              int profileType) {
        TraceLog.entryLog();
        boolean status = false;

        if (deviceData != null) {
            List<Integer> supportingProfilesList = deviceData.getSupportingProfiles();
            if (supportingProfilesList != null) {
                status = supportingProfilesList.contains(profileType);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "supportingProfilesList is null or empty");
                mLogUtility.warn(PhoneHmiLogIds.DDM_GPSS_SUPPORTING_PRFL_LIST_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_getProfileSupportingStatus()_device_Data is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_GPSS_DVC_DATA_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profileType : " + profileType
                + " status : " + status);

        mLogUtility.info(PhoneHmiLogIds.PHONE_GET_PROFILE_SUPPORTING_TYPE,
                new Integer[]{status ? PhoneHmiConstants.CONSTANT_ONE :
                        PhoneHmiConstants.CONSTANT_ZERO, profileType});
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function used to notify ssp previous state value.
     * @param previousState : to identify the previous state is ssp cancel or not
     */
    @Override
    public void setPreviousState(int previousState) {
        mPreviousState = previousState;
    }

    /**
     * @brief Function used to get previous state value.
     * @return int : previous state.
     */
    @Override
    public int getPreviousState() {
        return mPreviousState;
    }

    /**
     * @brief This method is used for setting selected device id.
     * @param deviceId : Represents the device id.
     */
    public void setUserSelectedId(String deviceId) {
        this.mUserSelectedId = deviceId;
    }

    /**
     * @brief Method used for getting the market Type.
     * @return int : Returns the type of market.
     */
    @Override
    public int getMarketArea() {
        TraceLog.entryLog();
        if (mMarketArea == PhoneHmiConstants.INVALID_TYPE) {
            if (mPhoneServiceInterface != null) {
                mMarketArea = mPhoneServiceInterface.getMarketArea();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "marketType: "
                        + mMarketArea);

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneServiceInterface is null");
                mLogUtility.warn(PhoneHmiLogIds.DDM_GMA_MPHN_SRVC_INTRFCE_NULL);
            }
        } else  {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "marketType" + mMarketArea);
        }
        TraceLog.exitLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_GET_MARKET_TYPE, mMarketArea);
        return mMarketArea;
    }

    /**
     * @brief Method to get vehicle model
     * @return int : Vehicle model will be returned.
     */
    @Override
    public int getVehicleModel() {
        TraceLog.entryLog();
        int vehicleModel = PhoneHmiConstants.INVALID_TYPE;
        if (mPhoneServiceInterface != null) {
            vehicleModel = mPhoneServiceInterface.getVehicleModel();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "vehicleModel: " + vehicleModel);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, PHONESERVICEINTERFACE_NULL);
        }
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief Method to get vehicle variant
     * @return int : Returns value Nafta/Non-Nafta
     */
    @Override
    public int getVehicleVariant() {
        TraceLog.entryLog();
        int vehicleModel = PhoneHmiConstants.INVALID_TYPE;
        if (mPhoneServiceInterface != null) {
            vehicleModel = mPhoneServiceInterface.getVehicleVariant();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "vehicleModel: "
                    + vehicleModel);
            mLogUtility.info(PhoneHmiLogIds.DDM_GVV_VEHICLE_MODEL, vehicleModel);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PHONESERVICEINTERFACE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.DDM_GVV_PHONESERVICEINTERFACE_NULL);
        }
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief Method to cancel bonding
     */
    @Override
    public void cancelBonding() {
        mDeviceServiceInterface.cancelBonding();
    }

    /**
     * @brief Method used to set device previous connection status.
     * @param connectionStatus : device previous connection status
     */
    @Override
    public void setDevicePreviousConnectionStatus(boolean connectionStatus) {
        mIsConnected = connectionStatus;
    }

    /**
     * @brief Method used to get device previous connection status
     * @return boolean : device connection status.
     */
    @Override
    public boolean getDevicePreviousConnectionStatus() {
        return mIsConnected;
    }

    /**
     * @brief This method request to play alert tone based on the tone type.
     */
    @Override
    public void playBonkTone() {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.playBonkTone();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneServiceInterface is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_PBT_MPHN_SRVC_INTRFCE_NULL_OR_DVC_DTLS_MDL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for playing rejection tone for disabled button click.
     */
    @Override
    public void playRejectionTone() {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.playRejectionTone();

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneServiceInterface is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_PRT_MPHN_SRVC_INTRFCE_OR_DVC_DTLS_MDL_NULL);
        }
        TraceLog.exitLog();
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
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mPersonalActStatusChangeListener instance is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_OPASC_MPRSNL_ACT_STATUS_CHNG_LSTNR_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        TraceLog.entryLog();
        mAddDeviceButtonState = enableStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Add device button state:"
                + mAddDeviceButtonState);
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.onAddDeviceButtonStateChanged(mAddDeviceButtonState);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_onAddDeviceButtonStateChanged mConnectionChangeListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set the pairing status.
     * @param isPairing : Contains the pairing status.
     */
    @Override
    public void setDevicePairStatus(boolean isPairing) {
        TraceLog.entryLog();
        if (mDeviceServiceInterface != null) {
            mDeviceServiceInterface.setDevicePairStatus(isPairing);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_setDevicePairStatus()_mDeviceServiceInterface is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_SDPS_MDVC_SRVC_INTERFACE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function to o phone connected popup display status.
     * @return boolean : phone connected popup display status
     */
    @Override
    public boolean getNoPhoneConnectedStatus() {
        mLogUtility.info(PhoneHmiLogIds.DDM_NO_PHONE_POPUP_GET_STATUS, mNoPhoneConnectedPopupStatus);
        return mNoPhoneConnectedPopupStatus;
    }

    /**
     * @brief This method is used to set no phone connected popup display status.
     * @param displayStatus : represents display status
     */
    @Override
    public void setNoPhoneConnectedStatus(boolean displayStatus) {
        mLogUtility.info(PhoneHmiLogIds.DDM_NO_PHONE_POPUP_SET_STATUS, displayStatus);
        mNoPhoneConnectedPopupStatus = displayStatus;
    }

    /**
     * @brief Overridden function to get settings popup status.
     * @return boolean : settings popup status
     */
    @Override
    public boolean getSettingsPopupStatus() {
        return mSettingPopupStatus;
    }

    /**
     * @brief Overridden function used to set settings popup status.
     * @param status : settings popup status
     */
    @Override
    public void setSettingsPopupStatus(boolean status) {
        mSettingPopupStatus = status;
    }

    /**
     * @brief Overridden function to get contact info popup status.
     * @return boolean : contact info popup status
     */
    @Override
    public boolean getContactInfoPopupStatus() {
        return mContactInfoPopupStatus;
    }

    /**
     * @brief Overridden function used to set contact info popup status.
     * @param status : contact info popup status
     */
    @Override
    public void setContactInfoPopupStatus(boolean status) {
        mContactInfoPopupStatus = status;

    }

    /**
     * @brief Function to notify application stop status to HMI
     * @param stopStatus : Represents the application stop status.
     */
    @Override
    public void notifyOnAppStopStatus(boolean stopStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyOnAppStopStatus:"
                + stopStatus);
        mLogUtility.info(PhoneHmiLogIds.DDM_APP_STOP_STATUS,
                stopStatus);
        //CACDF-68349 : BT sorce switch notified.
        //on IGN, BTSA data should be cleared.
        setDeviceListDataForBtsa(null);

        //Fix for CACDF-70050
        //set the last screen id as device list on receiving app stop status.
        if (getLastViewedScreen() == PhoneHmiConstants.SCREEN_ID_NO_PHONE_CONNECTED_PAGE) {
            setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        }

        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.notifyOnAppStopStatus(stopStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceDetailsModel_notifyOnAppStopStatus mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_CONNECTION_LISTENER_NULL,
                    "DeviceDetailsModel_notifyOnAppStopStatus mConnectionChangeListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify application stop status to HMI
     * @param stopStatus : Represents the application stop status.
     */
    @Override
    public void onAppStopStatus(boolean stopStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onAppStopStatus" + stopStatus);
        if (stopStatus) {
            HistoricalData.clearHistoricalDataMap();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked to remove least used device
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    @Override
    public void performClickYesMaxPaired(String deviceId, boolean isWired) {
        TraceLog.entryLog();
        if (deviceId != null) {
            if (mDeviceServiceInterface != null) {
                mDeviceServiceInterface.performClickYesMaxPaired(deviceId, isWired);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DDM_performClickYesMaxPaired_mDeviceServiceInterface is null");
                mLogUtility.warn(PhoneHmiLogIds.DDM_PCYMP_MDVC_SRVC_INTERFACE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ClickYes_Device Id is null ");
            mLogUtility.warn(PhoneHmiLogIds.DDM_PCYMP_DVC_ID_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked so that newly paired device is not added
     *        and least used device is not removed
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    @Override
    public void performClickNoMaxPaired(String deviceId, boolean isWired) {
        TraceLog.entryLog();
        if (deviceId != null) {
            if (mDeviceServiceInterface != null) {
                mDeviceServiceInterface.performClickNoMaxPaired(deviceId, isWired);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DDM_performClickYesMaxPaired_mDeviceServiceInterface is null");
                mLogUtility.warn(PhoneHmiLogIds.DDM_PCNMP_MDVC_SRVC_INTERFACE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ClickNo_Device Id is null ");
            mLogUtility.warn(PhoneHmiLogIds.DDM_PCNMP_DVC_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set the display status of Siri Not Available popup
     * @param siriStatus : represents the siri popup display status
     */
    @Override
    public void setSiriNotAvailableStatus(boolean siriStatus) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Set siri not available popup status");
        mLogUtility.info(PhoneHmiLogIds.DDM_SET_SIRI_NOT_AVALAIBLE_STATUS, siriStatus);
        mSiriNotAvailableStatus = siriStatus;
    }

    /**
     * @brief Overridden function to get the display status of Siri Not Available popup
     * @return boolean : true if Siri not available popup displayed else false
     */
    @Override
    public boolean getSiriNotAvailableStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Get siri not available popup status");
        mLogUtility.info(PhoneHmiLogIds.DDM_GET_SIRI_NOT_AVALAIBLE_STATUS, mSiriNotAvailableStatus);
        return mSiriNotAvailableStatus;
    }

    /**
     * @brief Returns the global DND status.
     * @return boolean : Returns the global DND status.
     */
    public boolean getGlobalDndStatus() {
        TraceLog.entryLog();
        if (mGlobalDndStatus == null) {
            if (mDeviceServiceInterface != null) {
                mGlobalDndStatus = mDeviceServiceInterface.getGlobalDndStatus();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.DDM_GDS_MDVC_SRVC_INTRFCE_NULL);
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mGlobalDndStatus : " + mGlobalDndStatus);
        mLogUtility.info(PhoneHmiLogIds.DDM_GET_DND_STATUS, "mGlobalDndStatus : " + mGlobalDndStatus);
        TraceLog.exitLog();
        return mGlobalDndStatus;
    }

    /**
     * @brief Notification to set highlight to Menubar icon and launch DM
     * @param packageName : package name
     */
    @Override
    public void notifyMenuBarHighlight(String packageName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDM_package name: " + packageName);
        mLogUtility.info(PhoneHmiLogIds.DDM_NOTIFY_MENUBAR_PCKG_NAME,
                "DDM_package name" + packageName);
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.notifyMenuBarHighlight(packageName);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DDM_NMBH mConnectionChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.DDM_NMBH_CONNECTION_LISTENER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if any AA/CP is in connected state.
     * @return boolean : returns projection status.
     */
    @Override
    public boolean isAnyAaCpActive() {
        TraceLog.entryLog();
        boolean isAnyAaCpActive = false;
        if (isAnyDeviceActiveForProfile(DeviceConstants.PROFILE_CAR_PLAY)
                || isAnyDeviceActiveForProfile(DeviceConstants.PROFILE_ANDROID_AUTO)) {
            isAnyAaCpActive = true;
        }
        mLogUtility.info(PhoneHmiLogIds.DDM_IS_ANY_AA_CP_ACTIVE, isAnyAaCpActive);
        TraceLog.exitLog();
        return isAnyAaCpActive;
    }

    /**
     * @brief Function used to set Global DND status upon per device dnd changes
     */
    @Override
    public void notifyGlobalDndUponPerDeviceChange() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDM_notifyGlobalDndUponPerDeviceChange");
        mLogUtility.info(PhoneHmiLogIds.DDM_NOTIFY_MENUBAR_PCKG_NAME);
        checkAndNotifyGlobalDndByForce();
        TraceLog.exitLog();
    }
}
