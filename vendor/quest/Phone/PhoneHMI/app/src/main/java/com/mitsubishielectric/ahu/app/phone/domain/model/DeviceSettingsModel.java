/**
 * @file        DeviceSettingsModel.java
 * @brief       Model class for updating Device setting details
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.DeviceSettingsIndices;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DeleteDevicePopUpHandler;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief This is the model class used to handle the Device setting details.
 */
public class DeviceSettingsModel implements IDeviceSettingsModel,
        IDeviceDataStatusObserver, IDndStatusObserver {

    /**
     * Singleton instance for DeviceSettingsModel
     */
    private static IDeviceSettingsModel sDeviceSettingsModel = null;

    /**
     * Hashmap holding show status for projection popup and device id.
     */
    private static HashMap<String, Boolean> sShowMap = new HashMap<>();

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Screen active status.
     */
    private boolean mDndPopupStatus = false;

    /**
     * Instance of ListData.
     */
    private ListData mListData = new ListData(
            PhoneHmiConstants.INVALID_POSITION, PhoneHmiConstants.EMPTY_LIST_ITEM_NAME,
            PhoneHmiConstants.INVALID_TYPE, PhoneHmiConstants.INVALID_ENABLED_STATUS);

    /**
     * Variable use to store the Global status.
     */
    private boolean mGlobalDndStatus = false;

    /**
     * Instance of IDeviceDataStatusChange interface.
     */
    private IDeviceDataStatusChange mIDeviceDataStatusChangeListener;

    /**
     * Instance of PhoneCallbackManagerModel class.
     */
    private PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * Variable to store object of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * DND Custom message screen active status.
     */
    private boolean mIsCustomMessageActive = false;

    /**
     * String to store the last deleted device.
     */
    private String mLastDeletedDevice = null;

    /**
     * Singleton instance of IProjectionDetailsModel.
     */
    private IDeviceDetailsModel mDeviceDetailsModel;

    /**
     * @brief Constructor used to initialize service instance.
     * @param context : Context of the using class.
     */
    private DeviceSettingsModel(Context context) {
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mContext = context;
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        mDeviceDetailsModel = DeviceDetailsModel.getInstance();
        setListener();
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
     * @brief This method is used to get the singleton instance of DeviceSettingsModel.
     * @param context : Context of the using class.
     * @return IDeviceSettingsModel : Instance of Device Settings Model
     */
    public static synchronized IDeviceSettingsModel getInstance(Context context) {
        if (sDeviceSettingsModel == null) {
            sDeviceSettingsModel = new DeviceSettingsModel(context);
        }
        return sDeviceSettingsModel;
    }

    /**
     * @brief Method used to set device data status change listener object.
     * @param listener : Interface reference to update device data status changes from model to
     *        presenter.
     */
    public void setStatusChangeListener(IDeviceDataStatusChange listener) {
        TraceLog.entryLog();
        mIDeviceDataStatusChangeListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS,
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
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief get function for phone status
     * @return boolean : screen phone status
     */
    @Override
    public boolean getPhoneStatus() {
        return mIsActive;
    }

    /**
     * @brief Overridden function for storing device setting details.
     * @param deviceData : Contains the selected device item details
     * @return List&lt;ListData&gt; : Function returns device settings list
     */
    @Override
    public List<ListData> getDeviceSettingsList(@Nullable DeviceData deviceData) {
        TraceLog.entryLog();
        List deviceSettingsList = new ArrayList<ListData>();
        deviceSettingsList.add(new ListData(DeviceSettingsIndices.DEVICE_INDEX_MAKE_FAVORITE,
                PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DeviceSettingsScreen.DEVICE_MAKE_FAVORITE),
                PhoneHmiConstants.DEVICE_TYPE_TWO_TOGGLE, false));

        ListData phoneListData = new ListData(DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PHONE,
                PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DeviceSettingsScreen
                        .DEVICE_ENABLE_PHONE),
                PhoneHmiConstants.DEVICE_TYPE_ONE_TOGGLE, false);
        deviceSettingsList.add(phoneListData);

        boolean isMarketTypeEmea =
                PhoneBookModel.getInstance().getMarketArea() == PhoneHmiConstants.MARKET_TYPE_EMEA;

        if (isMarketTypeEmea) {
            deviceSettingsList.add(new ListData(DeviceSettingsIndices.DEVICE_INDEX_DOWNLOAD_DATA,
                    PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DeviceSettingsScreen
                            .DEVICE_DOWNLOAD_DATA),
                    PhoneHmiConstants.DEVICE_TYPE_EMPTY, false));
        } else {
            // No need to show item for other market types
        }

        ListData bluetoothListData = new ListData(DeviceSettingsIndices
                .DEVICE_INDEX_ENABLE_BLUETOOTH_AUDIO,
                PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DeviceSettingsScreen
                        .DEVICE_ENABLE_BLUETOOTH),
                PhoneHmiConstants.DEVICE_TYPE_ONE_TOGGLE, false);
        deviceSettingsList.add(bluetoothListData);

        if (deviceData != null && deviceData.getSupportingProfiles() != null) {
            String projectionText = null;
            List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
            if (supportingProfiles.contains(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                projectionText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .DeviceSettingsScreen.DEVICE_ENABLE_ANDROID_AUTO);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "supporting profiles does not contain projection");
            }
            if (projectionText != null) {
                ListData projectionListData = new ListData(DeviceSettingsIndices
                        .DEVICE_INDEX_ENABLE_PROJECTION,
                        projectionText,
                        PhoneHmiConstants.DEVICE_TYPE_ONE_TOGGLE, false);
                deviceSettingsList.add(projectionListData);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "projectionText is null");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData or deviceData.getSupportingProfiles is null");
        }

        deviceSettingsList.add(new ListData(DeviceSettingsIndices.DEVICE_INDEX_CHARGE_ONLY_MODE,
                PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .DeviceSettingsScreen.DEVICE_CHARGE_ONLY),
                PhoneHmiConstants.DEVICE_TYPE_ONE_TOGGLE, false));

        deviceSettingsList.add(new ListData(DeviceSettingsIndices.DEVICE_INDEX_DO_NOT_DISTURB,
                PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DeviceSettingsScreen
                        .DEVICE_DO_NOT_DISTURB),
                PhoneHmiConstants.DEVICE_TYPE_ARROW, false));

        ListData connectListData = new ListData(DeviceSettingsIndices.DEVICE_INDEX_CONNECT_DEVICE,
                PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DeviceSettingsScreen
                        .DEVICE_CONNECT_DEVICE),
                PhoneHmiConstants.DEVICE_TYPE_EMPTY, false);
        deviceSettingsList.add(connectListData);

        deviceSettingsList.add(new ListData(DeviceSettingsIndices.DEVICE_INDEX_DELETE_DEVICE,
                PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DeviceSettingsScreen
                        .DEVICE_DELETE_DEVICE),
                PhoneHmiConstants.DEVICE_TYPE_EMPTY, false));

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Settings Model list size == "
                + deviceSettingsList.size());
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_LIST_SIZE, deviceSettingsList.size());
        TraceLog.exitLog();
        return deviceSettingsList;
    }

    /**
     * @brief Overridden function used to get per device DND setting list.
     * @return List&lt;ListData&gt; : Returns the DND Items list.
     */
    @Override
    public List<ListData> getDeviceDndSettingsList() {
        TraceLog.entryLog();
        List results = new ArrayList<ListData>();
        results.add(new ListData(PhoneHmiConstants.DndSettingsIndices.DND_INDEX_DND_MODE,
                PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DndSettingsScreen
                        .DND_SETTINGS_DO_NOT_DISTURB_MODE), PhoneHmiConstants
                .ITEM_WITH_ONE_CHECKBOX, false));

        results.add(new ListData(PhoneHmiConstants.DndSettingsIndices.DND_INDEX_AUTO_TEXT_REPLY,
                PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DndSettingsScreen
                        .DND_SETTINGS_AUTO_TEXT_REPLY),
                PhoneHmiConstants
                        .ITEM_WITH_ONE_CHECKBOX, false));

        results.add(new ListData(PhoneHmiConstants
                .DndSettingsIndices.DND_INDEX_AUTO_REPLY_MESSAGE,
                PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DndSettingsScreen
                        .DND_SETTINGS_AUTO_REPLY_MESSAGE_TYPE), PhoneHmiConstants
                .ITEM_WITH_TWO_CHECKBOX, false));

        boolean isCustomAutoReplyMsgEnabled = false;
        boolean profileConnectionStatus = false;
        boolean profileSupportingStatus = false;
        boolean dndStatus = false;
        DeviceData deviceData = getSelectedDevice().getDeviceData();
        if (deviceData != null) {
            dndStatus = deviceData.getDndStatus();
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            Integer profileStatus = profileMap.get(PhoneHmiConstants.KEY_HFP_PROFILE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profileStatus : " + profileStatus);
            if (profileStatus.equals(PhoneHmiConstants.FUNCTION_ACTIVE)) {
                profileConnectionStatus = true;
            } else {
                // Do Nothing
            }
            List<Integer> supportingProfilesList = deviceData.getSupportingProfiles();

            if (supportingProfilesList != null && !supportingProfilesList.isEmpty()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "List of supporting profile :"
                        + supportingProfilesList.toString());
                for (Integer state : supportingProfilesList) {
                    if (state.equals(PhoneHmiConstants.KEY_MAP_PROFILE)) {
                        profileSupportingStatus = true;
                        break;
                    }
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "supportingProfilesList is null "
                        + " or empty");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null!");
        }

        if (profileConnectionStatus && dndStatus && profileSupportingStatus) {
            isCustomAutoReplyMsgEnabled = true;
        } else {
            // Do nothing
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCustomAutoReplyMsgEnabled"
                + isCustomAutoReplyMsgEnabled);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_MODEL_CUSTOM_AUTO_REPLY_MSG_ENABLED_STATUS,
                isCustomAutoReplyMsgEnabled);
        results.add(new ListData(PhoneHmiConstants
                .DndSettingsIndices.DND_INDEX_CUSTOM_AUTO_REPLY_MESSAGE,
                PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DndCustomMessage
                        .DND_SETTINGS_CUSTOM_MESSAGE), PhoneHmiConstants
                .ITEM_WITH_ARROW, isCustomAutoReplyMsgEnabled));
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_DND_SETTINGS_LIST_SIZE, results.size());
        TraceLog.exitLog();
        return results;
    }

    /**
     * @brief Overridden function used to set selected device item details.
     * @param listData : selected device item details
     */
    @Override
    public void setSelectedDevice(@NonNull ListData listData) {
        mListData = listData;
    }

    /**
     * @brief Overridden function to get Global DND status.
     * @return boolean : Global DND status
     */
    @Override
    public boolean getDndGlobalStatus() {
        return mGlobalDndStatus;
    }

    /**
     * @brief Overridden function used to set Global DND status.
     * @param status : Global DND status
     */
    @Override
    public void setDndGlobalStatus(boolean status) {
        mGlobalDndStatus = status;
    }

    /**
     * @brief Overridden function to get selected device item details.
     * @return ListData : selected device item details
     */
    @NonNull
    @Override
    public ListData getSelectedDevice() {
        return mListData;
    }

    /**
     * @brief Method used for notifying device connection status change to phone service.
     * @param deviceId : Represents the device id.
     * @param connectionStatus : Represents the connection status.
     */
    @Override
    public void changeDeviceConnectionStatus(@NonNull String deviceId, boolean connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id->"
                + deviceId + "__connectionStatus-> " + connectionStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_CONNECTION_STATUS, connectionStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_DEVICE_ID, deviceId);
        mDeviceServiceInterface.changeDeviceConnectionStatus(deviceId, connectionStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set global DND status to phone service.
     * @param status : Represents the global DND status.
     */
    @Override
    public void setGlobalDndStatus(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_SET_GLOBAL_DND_STATUS, status);
        mDeviceServiceInterface.setGlobalDndStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for deleting the paired device.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void unPairDevice(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceSettingsModel_unPairDevice()_deviceId : " + deviceId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_UNPAIR_DEVICE_ID, deviceId);

        if (deviceId != null) {
            mLastDeletedDevice = deviceId;
            mDeviceServiceInterface.unPairDevice(deviceId);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DSM_UPD_DVC_ID_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceId is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying device enable status service.
     * @param deviceId : Represents the device id.
     * @param profileType : profile type of a device
     * @param status : Represents enable status.
     * @param isFromSettings : true is it is called from settings screen
     */
    @Override
    public void changeProfileEnableStatus(@NonNull String deviceId, int profileType,
                                          boolean status, boolean isFromSettings) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DeviceSettingsModel_changeProfileEnableStatus()_deviceID: " + deviceId + " profileType "
                + profileType + " status : " + status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_PROFILE_STATUS, status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_PROFILE_TYPE, profileType);
        mDeviceServiceInterface.changeProfileEnableStatus(deviceId, profileType, status, isFromSettings);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when DND status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : DND status for a particular device.
     */
    @Override
    public void setDndStatus(@NonNull String deviceId, boolean status) {
        TraceLog.entryLog();
        mDeviceServiceInterface.setDndStatus(deviceId, status);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when auto reply status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : Auto reply status for a particular device.
     */
    @Override
    public void setAutoReplyStatus(@NonNull String deviceId, boolean status) {
        TraceLog.entryLog();
        mDeviceServiceInterface.setAutoReplyStatus(deviceId, status);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when auto reply option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyOption : Auto reply option for a particular device.(Call/Text/Both)
     */
    @Override
    public void setAutoReplyOptionStatus(@NonNull String deviceId, int autoReplyOption) {
        TraceLog.entryLog();
        mDeviceServiceInterface.setAutoReplyType(deviceId, autoReplyOption);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when auto reply message option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyMsgOption : Auto reply option for a particular device.(Default / Custom)
     */
    @Override
    public void setAutoReplyMsgOptionStatus(@NonNull String deviceId, int autoReplyMsgOption) {
        TraceLog.entryLog();
        mDeviceServiceInterface.setAutoReplyMsgOptionStatus(deviceId, autoReplyMsgOption);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get global DND status.
     * @return boolean : Represents global DND status.
     */
    @Override
    public boolean getGlobalDndStatus() {
        TraceLog.entryLog();
        boolean status = mDeviceServiceInterface.getGlobalDndStatus();
        mLogUtility.info(PhoneHmiLogIds.DEV_SETT_MODEL_GET_GLOBAL_DND_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is used to update dnd message for a particular device.
     * @param deviceData : device data
     */
    @Override
    public void setAutoReplyMessage(DeviceData deviceData) {
        mDeviceServiceInterface.setCustomAutoReplyMessage(deviceData);
    }

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device
     */
    @Override
    public void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceId != null) {
            showDeviceDeletionPopUp(deviceId, isLeastUsedDevice, deviceData);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "device Id is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to show device deletion popup
     * @param deviceId : represents device id of deleted device.
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device
     */
    private void showDeviceDeletionPopUp(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceId != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceId :" + deviceId
                    + "isLeastUsedDevice :" + isLeastUsedDevice);
            mLogUtility.info(PhoneHmiLogIds.PH_DSM_SHOW_DEVICE_DELETION_POPUP_IS_LEAST_DEVICE,
                    isLeastUsedDevice);
            mLogUtility.info(PhoneHmiLogIds.PH_DSM_SHOW_DEVICE_DELETION_POPUP_DEVICEID, deviceId);
            if (mLastDeletedDevice != null || isLeastUsedDevice) {
                DeleteDevicePopUpHandler deleteDevicePopUpHandler =
                        new DeleteDevicePopUpHandler(mContext);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData :" + deviceData);
                if (deviceData != null) {
                    mLogUtility.info(PhoneHmiLogIds.PH_DSM_SHOW_DEVICE_DELETION_POPUP_DEVICE_DATA,
                            deviceData.toString());
                    deleteDevicePopUpHandler.setLeastUsedDevice(isLeastUsedDevice,
                            deviceData.getDeviceName());
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "DeviceSettingsModel_showDeviceDeletionPopup()_deviceData is null");
                    mLogUtility.warn(PhoneHmiLogIds.DSM_SDDP_DVC_DATA_NULL);
                }

                deleteDevicePopUpHandler.showPopup(null);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "mLastDeletedDevice is null or isLeastUsedDevice is false");
            }

            //CACDF - 25103 : fix for more than two phones is connected to HU.
            if (sShowMap != null && sShowMap.containsKey(deviceId)) {
                sShowMap.remove(deviceId);
            }
            if (mLastDeletedDevice != null && mLastDeletedDevice.equals(deviceId)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeletedfromService " + deviceId
                        + "ToBeDeleted " + mLastDeletedDevice);
                mLastDeletedDevice = null;
                mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_DEVICE_ID_ON_DELETION,
                        deviceId);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Deleted devices are different");

            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "device Id is null");
            mLogUtility.warn(PhoneHmiLogIds.DSM_SDDP_SHOW_DVC_DLTN_POPUP_DVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the call status changes to phone fragment presenter
     */
    @Override
    public void rebindSuccessDeviceManager() {
        // Do Nothing
    }

    /**
     * @brief Method invoked when device data status is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null && deviceData.getDeviceId() != null
                && mListData != null && mListData.getDeviceData() != null
                && mListData.getDeviceData().getDeviceId() != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData: " + deviceData.toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceSettingsModel_onDeviceDataStatusChanged()_deviceID: " + deviceData.getDeviceId());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData."
                    + "getAutoReplyMsgOption(): " + deviceData.getAutoReplyMsgOption());
            mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_DETAILS, deviceData.toString());
            mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_AUTO_REPLY_MSG_OPTION,
                    deviceData.getAutoReplyMsgOption());
            if (deviceData.getDeviceId().equals(mListData.getDeviceData().getDeviceId())) {
                mListData.setDeviceData(deviceData);
                mListData.setProjectionProfileType(getProjectionProfile(deviceData));
                setSelectedDevice(mListData);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "onDeviceDataStatusChanged:deviceData is different");
                mLogUtility.warn(PhoneHmiLogIds.DSM_DEVICE_DATA_IS_DIFRNT);

            }
            mIDeviceDataStatusChangeListener.onDeviceDataStatusChanged(deviceData);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Data is null ");
            mLogUtility.warn(PhoneHmiLogIds.DSM_ODDSC_MLIST_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Return projection profile of device
     * @param deviceData : Instance of DeviceData
     * @return int Profile type
     */
    private int getProjectionProfile(DeviceData deviceData) {
        int profile = PhoneHmiConstants.KEY_PROJECTION_INVALID;
        if (deviceData != null) {
            List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
            if (supportingProfiles != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "supportingProfiles = ["
                        + supportingProfiles + "]");
                if (supportingProfiles.contains(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                    profile = DeviceConstants.PROFILE_ANDROID_AUTO;
                }
                if (supportingProfiles.contains(DeviceConstants.PROFILE_CAR_PLAY)) {
                    profile = DeviceConstants.PROFILE_CAR_PLAY;
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "supportingProfiles is null");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "DeviceSettingsModel_getProjectionProfile()_deviceData is null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profile = [" + profile + "]");
        return profile;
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
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(@NonNull String deviceId, @NonNull int hfpStatus) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when PBAP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param pbapStatus : PBAP status.
     */
    @Override
    public void onPbapConnectionStatusChanged(@NonNull String deviceId, @NonNull int pbapStatus) {
        // Do nothing.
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
     * @param avrcpStatus : Avrcp status.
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
        // Do nothing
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
     * @brief Method used for notifying device charge only mode status service.
     * @param deviceId : Represents the device id.
     * @param status : Represents charge only mode status.
     * @param isComFrmSettings : Represents whether the changed entry of COM is from setting or not.
     */
    @Override
    public void changeChargeOnlyMode(@NonNull String deviceId, boolean status, boolean isComFrmSettings) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceSettingsModel_changeChargeOnlyMode()_deviceID: " + deviceId
                + "status : " + status + "_isComFrmSettings : " + isComFrmSettings);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_CHARGE_ONLY_MODE_STATUS, status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_CHARGE_ONLY_MODE_ENTRY, isComFrmSettings);
        mDeviceServiceInterface.changeChargeOnlyMode(deviceId, status, isComFrmSettings);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    @Override
    public void onGlobalDndStatusChange(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status : " + status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_GLOBAL_DND_STATUS, status);
        setDndGlobalStatus(status);
        mDeviceDetailsModel.updateGlobaDndStatus(status);
        if (mIDeviceDataStatusChangeListener != null) {
            mIDeviceDataStatusChangeListener.onGlobalDndStatusChange(status);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDataChangeListener is null");
        }
    }

    /**
     * @brief This method is used to notify the missed call notification status.
     * @param value : represents the status of missed call notification
     */
    @Override
    public void notifyMissedCallsMessageStatus(boolean value) {
        //do nothing.
    }

    /**
     * @brief Method used for deleting the phone data.
     * @param deviceId : Represents device id.
     */
    @Override
    public void deletePhoneData(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceSettingsModel_deletePhoneData()_deviceID: " + deviceId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_DELETE_DEVICE_DATA_ID, deviceId);
        mPhoneServiceInterface.deleteContactsData(deviceId);
        mPhoneServiceInterface.deleteRecentsData(deviceId);
        TraceLog.exitLog();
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
     * @brief Method used for requesting PBAP connection status change.
     * @param deviceId : Represents device id.
     * @param connectionStatus : Represents the connection status.
     */
    @Override
    public void requestPbapConnectionChange(String deviceId, boolean connectionStatus) {
        TraceLog.entryLog();
        mDeviceServiceInterface.requestPbapConnectionChange(deviceId, connectionStatus);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DeviceSettingsModel_requestPbapConnectionChange()_deviceID: " + deviceId
                + "_connectionStatus" + connectionStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_PBAP_CONNECTION_STATUS);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set custom message screen active status.
     * @param status : True when custom message screen is active or else false.
     */
    @Override
    public void setIsCustomMessageScreenActive(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status: " + status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_CUSTOM_MSG_ACTIVE_STATUS, status);
        mIsCustomMessageActive = status;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get custom message screen is active or not.
     * @return boolean : Returns true when custom message screen is active or else false.
     */
    @Override
    public boolean getIsCustomMessageScreenActive() {
        return mIsCustomMessageActive;
    }

    /**
     * @brief This method is used to check any profile is connected or not
     * @param deviceData : Instance of device data
     * @return boolean : Connection status of device profile;
     *                  true, if any one profile of the device is connected.
     *                  false, no profile is connected.
     */
    @Override
    public boolean checkDeviceProfileConnectionStatus(@NonNull DeviceData deviceData) {
        boolean deviceConnectionStatus = false;

        if (deviceData != null && deviceData.getProfileMap() != null) {
            // CACAQ-15570: If HFP/A2DP is connected, then 'Disconnect' setting should be displayed regardless of
            // enable status
            int hfpConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants.KEY_HFP_PROFILE);
            int btsaConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants.KEY_A2DP_PROFILE);
            int aaConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
            int cpConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectionStatus: HFP: "
                    + hfpConnectionStatus + "|BTSA: " + btsaConnectionStatus + "|AA: "
                    + aaConnectionStatus + "|CP: " + cpConnectionStatus + "|CL: "
            );
            mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_PROFILE_CONNECTION_STATUS,
                    new Integer[]{hfpConnectionStatus, aaConnectionStatus,
                                  cpConnectionStatus, btsaConnectionStatus});
            if (hfpConnectionStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                    || btsaConnectionStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                    || aaConnectionStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                    || cpConnectionStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                deviceConnectionStatus = true;
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "No device profile is connected.");
                mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_NO_PROFILE_CONNECTED);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Devicedata or Devicedata  getprofilemap null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_CHECKDEVICE_PROFILE_CONNECTIONSTATUS_NULL);
        }
        return deviceConnectionStatus;
    }

    /**
     * @brief This method is used to check any profile is enabled or not.
     * @param deviceData : Instance of device data
     * @return boolean : Enabled status of device profile;
     *                  true, if any one profile of the device is enabled.
     *                  false, no profile is enabled.
     */
    @Override
    public boolean checkDeviceProfileEnableStatus(@NonNull DeviceData deviceData) {
        boolean deviceProfileEnabledStatus = false;
        boolean hfpEnabledStatus = deviceData.getProfileEnableStatus().get(PhoneHmiConstants
                .KEY_HFP_PROFILE);
        boolean btsaEnabledStatus = deviceData.getProfileEnableStatus().get(PhoneHmiConstants
                .KEY_A2DP_PROFILE);
        boolean aaEnabledStatus = deviceData.getProfileEnableStatus().get(PhoneHmiConstants
                .KEY_ANDROID_AUTO_PROFILE);
        boolean cpEnabledStatus = deviceData.getProfileEnableStatus().get(PhoneHmiConstants
                .KEY_CAR_PLAY_PROFILE);

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "EnabledStatus: HFP: "
                + hfpEnabledStatus + "|BTSA: " + btsaEnabledStatus + "|AA: "
                + aaEnabledStatus + "|CP: " + cpEnabledStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_HFP_ENABLE_STATUS, hfpEnabledStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_A2DP_ENABLE_STATUS, btsaEnabledStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_ANDROID_AUTO_ENABLE_STATUS, aaEnabledStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_CAR_PLAY_ENABLE_STATUS, cpEnabledStatus);
        if (hfpEnabledStatus || btsaEnabledStatus || aaEnabledStatus
                || cpEnabledStatus) {
            deviceProfileEnabledStatus = true;
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "No device profile is enabled.");
            mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_NO_DEVICE_PROFILE_ENABLED);
        }
        return deviceProfileEnabledStatus;
    }

    /**
     * @brief Method used set when projection start popup is shown.
     * @param showStatus : Status for the popup shown.
     * @param deviceId : deviceId for which the popup is shown.
     */
    @Override
    public void setProjectionStartPopupShowStatus(String deviceId, boolean showStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "DeviceSettingsModel_setProjectionStartPopupShowStatus()_deviceId : "
                + deviceId, "showStatus : " + showStatus);
        mLogUtility.info(PhoneHmiLogIds.SET_PROJECTION_POPUP_SHOW_STATUS_DEVICE_ID,
                "DeviceSettingsModel_setProjectionStartPopupShowStatus()_deviceId :" + deviceId);
        mLogUtility.info(PhoneHmiLogIds.SET_PROJECTION_POPUP_SHOW_STATUS,
                "showStatus : " + showStatus);
        if (sShowMap != null) {
            sShowMap.put(deviceId, showStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get projection popup show status.
     * @return boolean : Status for the boolean.
     */
    @Override
    public boolean getProjectionStartPopupShowStatus(String deviceId) {
        TraceLog.entryLog();
        boolean showStatus = false;
        TraceLog.log(Log.INFO, "DeviceSettingsModel_getProjectionStartPopupShowStatus()_deviceId :", deviceId);
        mLogUtility.info(PhoneHmiLogIds.GET_PROJECTION_POPUP_SHOW_STATUS_DEVICE_ID,
                "DeviceSettingsModel_getProjectionStartPopupShowStatus()_deviceId : " + deviceId);
        if (sShowMap != null && sShowMap.containsKey(deviceId)) {
            showStatus = sShowMap.get(deviceId);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getStatus " + showStatus);
        mLogUtility.info(PhoneHmiLogIds.GET_PROJECTION_POPUP_SHOW_STATUS,
                "getStatus : " + showStatus);
        TraceLog.exitLog();
        return showStatus;
    }

    /**
     * @brief Method to get Projection status.
     * @return boolean : returns Projection status.
     */
    @Override
    public boolean isAnyProjectionActiveForMenuBarIconStatus() {
        TraceLog.entryLog();
        boolean status = false;
        if (mDeviceServiceInterface != null) {
            status = mDeviceServiceInterface.isAnyProjectionActiveForMenuBarIconStatus();
            mLogUtility.warn(PhoneHmiLogIds.DSM_IS_ANY_PROJECTION_ACTIVE_FOR_MENU_BAR_STATUS,
                    status);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "DeviceSettingsModel_isAnyProjectionActiveForMenubarIconStatus()_mDeviceServiceInterface is null");
            mLogUtility.warn(PhoneHmiLogIds.DSM_IS_ANY_PROJECTION_ACTIVE_FOR_MENU_BAR,
                    "isAnyProjectionActive mDeviceServiceInterface null");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Overridden function to get DND popup status.
     * @return boolean : DND popup status
     */
    @Override
    public boolean getDndPopupStatus() {
        return mDndPopupStatus;
    }

    /**
     * @brief Overridden function used to set DND popup status.
     * @param status : DND popup status
     */
    @Override
    public void setDndPopupStatus(boolean status) {
        mDndPopupStatus = status;
    }

    /**
     * @brief Method to get Projection status.
     * @return boolean : returns Projection status.
     */
    @Override
    public boolean isAnyProjectionActive() {
        TraceLog.entryLog();
        boolean status = false;
        if (mDeviceServiceInterface != null) {
            status = mDeviceServiceInterface.isAnyProjectionActive();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "DeviceSettingsModel_isAnyProjectionActive()_mDeviceServiceInterface is null");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_SETTINGS_MODEL_IS_ANY_PROJECTION_ACTIVE_DEV_INTERFACE_NULL);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to check if projection screen is currently shown or not
     * @return boolean : returns Projection screen status.
     */
    @Override
    public boolean isProjectionScreenShown() {
        TraceLog.entryLog();
        boolean status = false;
        if (mDeviceServiceInterface != null) {
            status = mDeviceServiceInterface.isProjectionScreenShown();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "DeviceSettingsModel_isProjectionScreenShown()_mDeviceServiceInterface is null");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_SETTINGS_MODEL_IS_PROJECTION_SCREEN_SHOWN,
                    "isProjectionScreenShown mDeviceServiceInterface null");
        }
        mLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_MODEL_IS_PROJECTION_SCREEN_SHOWN, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to show or hide projection screen
     * @param show : show or hide status.
     */
    @Override
    public void showOrHideProjectionScreen(boolean show) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_MODEL_SHOW_OR_HIDE_PROJ_SCREEN, show);
        if (mDeviceServiceInterface != null) {
            mDeviceServiceInterface.showOrHideProjectionScreen(show);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "DeviceSettingsModel_showOrHideProjectionScreen()_mDeviceServiceInterface is null");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_SETTINGS_MODEL_SHOW_HIDE_PROJECTION_SCREEN,
                    "showOrHideProjectionScreen mDeviceServiceInterface null");
        }
        TraceLog.exitLog();
    }
}
