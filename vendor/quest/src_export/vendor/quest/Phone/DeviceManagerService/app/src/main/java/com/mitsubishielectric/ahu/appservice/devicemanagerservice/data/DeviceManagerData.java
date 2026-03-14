/**
 * @file        DeviceManagerData.java
 * @brief       This file is used get and set the callbacks related information.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief This class is used get and set the callbacks related information.
 */
public class DeviceManagerData {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Represents the notification type.
     */
    private int mNotificationType;

    /**
     * Represents the bundle object.
     */
    private Bundle mBundle;

    /**
     * Represents the device Id.
     */
    private String mDeviceId;

    /**
     * Represents the device Id.
     */
    private String mDeviceIdToConnect;

    /**
     * Represents the device Id.
     */
    private String mDeviceIdToDisconnect;

    /**
     * Represents the supported profile lists.
     */
    private List<Integer> mSupportedProfiles = new ArrayList<>();

    /**
     * Represents the DND auto reply status.
     */
    private boolean mDndAutoReplyStatus;

    /**
     * Represents the DND auto reply message option.
     */
    private int mDndAutoReplyMsgOption;

    /**
     * Represents the DND auto reply option.
     */
    private int mDndAutoReplyOption;

    /**
     * Represents the DND auto reply option.
     */
    private int mFavoriteIndex;

    /**
     * Represents the DND custom auto reply message.
     */
    private String mCustomAutoReplyMessage;

    /**
     * Represents the profile enable status.
     */
    private HashMap<Integer, Boolean> mProfileEnableStatus;

    /**
     * Represents the connection manager device Id.
     */
    private int mConnectionManagerDevId;

    /**
     * Represents the connection manager projection operation.
     */
    private int mProjectionOperation;

    /**
     * Represents the connection manager projection callback.
     */
    private IConnectionManagementServiceCallback mProjectionWraperCallback;

    /**
     * Represents the device Id.
     */
    private int mDeviceIdInt;

    /**
     * Represents the DeviceInformation
     */
    private DeviceInformation mInfo;

    /**
     * Represents the UsbDevice.
     */
    private UsbDevice mUsbDevice;

    /**
     * Represents the role type.
     */
    private boolean mIsRoleSwitchOrReset;

    /**
     * Represents the usb port number.
     */
    private int mPortNumber;

    /**
     * Represents the Intent.
     */
    private Intent mIntent;

    /**
     * Represents the StartId.
     */
    private int mStartId;

    /**
     * Represents the Start Command Flag.
     */
    private int mStartCommandFlag;

    /**
     * Represents the status.
     */
    private int mStatus;

    /**
     * Represents the reason.
     */
    private int mReason;

    /**
     * Represents profile type
     */
    private int mProfileType;

    /**
     * Represents profile type
     */
    private int mFunctionState;

    /**
     * Represent source of request
     */
    private boolean mIsManualChange;

    /**
     * Represent source of request
     */
    private boolean mConnectionStatus;

    /**
     * Represent source of request
     */
    private boolean mComStatus;

    /**
     * Represent Multiphone status
     */
    private boolean mIsMultiPhoneStatus;

    /**
     * Represent Enable of device
     */
    private boolean mEnableStatus;

    /**
     * Represent source of request
     */
    private boolean mIsFromSettings;

    /**
     * Instance of DeviceData
     */
    private DeviceData mDeviceData;

    /**
     * Represent the changed entry of COM.
     */
    private boolean mComEntry;

    /**
     * @brief Constructor of PhoneData class
     *
     */
    public DeviceManagerData() {
        //Constructor.
    }

    /**
     * @brief Method used for setting download state.
     * @param notificationType : Represents the notification type.
     * @param bundle : Represents the bundle object.
     */
    public void setCallbackDatas(int notificationType, Bundle bundle) {
        mNotificationType = notificationType;
        mBundle = bundle;
    }

    /**
     * @brief Method used for setting download state.
     * @param deviceId : Represents the device Id.
     * @param supportedProfiles : Represents the supported profiles as a list.
     */
    public void setSupportedProfiles(String deviceId, List<Integer> supportedProfiles) {
        mDeviceId = deviceId;
        if (supportedProfiles == null) {
            sLogUtility.error(DeviceManagerServiceLogIds.ILLEGAL_ARGUMENT_EXCEPTION,
                    "Parameter supportedProfiles is null");
        } else {
            this.mSupportedProfiles.clear();
            this.mSupportedProfiles.addAll(supportedProfiles);
        }
    }

    /**
     * @brief This method will set the DND AutoReplyStatus
     * @param deviceId : Device Id of the device
     * @param dndAutoReplyStatus : boolean - DND AutoReplyStatus
     */
    public void setDndAutoReplyStatus(String deviceId, boolean dndAutoReplyStatus) {
        mDeviceId = deviceId;
        mDndAutoReplyStatus = dndAutoReplyStatus;
    }

    /**
     * @brief This method will set the DND AutoReplyMsgOption
     * @param deviceId : Device Id of the device
     * @param autoReplyMsgOption : int - DND AutoReplyMsgOption
     */
    public void setDndAutoReplyMsgOption(String deviceId, int autoReplyMsgOption) {
        mDeviceId = deviceId;
        mDndAutoReplyMsgOption = autoReplyMsgOption;
    }

    /**
     * @brief This method will set the DND CustomAutoReplyMessage
     * @param deviceId : Device Id of the device
     * @param customAutoReplyMessage : String - DND CustomAutoReplyMessage
     */
    public void setDndCustomAutoReplyMessage(String deviceId, String customAutoReplyMessage) {
        mDeviceId = deviceId;
        mCustomAutoReplyMessage = customAutoReplyMessage;
    }

    /**
     * @brief This method will set the DND CustomAutoReplyMessage
     * @param deviceData : Instance of DeviceData
     */
    public void setCustomAutoReplyMessage(DeviceData deviceData) {
        mDeviceData = deviceData;
    }

    /**
     * @brief This method will set the DND CustomAutoReplyMessage
     * @param deviceId : Device Id of the device
     * @param favoriteIndex : Favorite Index
     */
    public void setDeviceFavorite(String deviceId, int favoriteIndex) {
        mDeviceId = deviceId;
        mFavoriteIndex = favoriteIndex;
    }

    /**
     * @brief This method will set the DND autoReplyOption
     * @param deviceId : Device Id of the device
     * @param autoReplyOption : int - DND autoReplyOption
     */
    public void setDndAutoReplyOption(String deviceId, int autoReplyOption) {
        mDeviceId = deviceId;
        mDndAutoReplyOption = autoReplyOption;
    }

    /**
     * @brief This method will enable /disable the phone
     * @param deviceId : Device Id of the device
     * @param profileEnableStatus : Map of profile enable status
     */
    public void setProfileEnableStatus(String deviceId,
                                       HashMap<Integer, Boolean> profileEnableStatus) {
        mDeviceId = deviceId;
        mProfileEnableStatus = profileEnableStatus;
    }

    /**
     * @brief Method to set connection manager device id.
     * @param deviceId : Device address.
     * @param connectionManagerDevId : connection manager device id.
     */
    public void setConnectionManagerDevId(String deviceId, int connectionManagerDevId) {
        mDeviceId = deviceId;
        mConnectionManagerDevId = connectionManagerDevId;
    }

    /**
     * @brief Wrapper method for calling request projection to CM
     * @param connectionManagerId : Connection manager id of device
     * @param operation : Operation of Projection
     * @param callback : Callback to notify about request status
     */
    public void setRequestProjectionWraper(int connectionManagerId, int operation,
                                           IConnectionManagementServiceCallback callback) {
        mConnectionManagerDevId = connectionManagerId;
        mProjectionOperation = operation;
        mProjectionWraperCallback = callback;
    }

    /**
     * @brief Method used to store the usb device details
     * @param deviceId : Contains the device id of device in the deviceList
     * @param device : Contains the device which is attached
     * @param isRoleSwitchOrReset : This flag will be true if USB Role Switch or
     *                              USB reset processes are active
     * @param portNum : media hub port number
     */
    public void setUsbDeviceAttachAndDisattach(int deviceId, UsbDevice device,
                                               boolean isRoleSwitchOrReset, int portNum) {
        mDeviceIdInt = deviceId;
        mUsbDevice = device;
        mIsRoleSwitchOrReset = isRoleSwitchOrReset;
        mPortNumber = portNum;
    }

    /**
     * @brief Method to set the Device Status Change.
     * @param deviceId : Device Address.
     * @param reason : Reason from Device Status Change.
     */
    public void setChangedDeviceStatus(int deviceId, int reason, DeviceInformation info) {
        mDeviceIdInt = deviceId;
        mReason = reason;
        mInfo = info;
    }

    /**
     * @brief Method used to set the requestCapabilitiesUpdate
     * @param deviceId is the id of DeviceInformation for capabilities update
     * @param callback should be called then capabilities update will be done.
     */
    public void setRequestCapabilitiesUpdate(int deviceId, IConnectionManagementServiceCallback
            callback) {
        mDeviceIdInt = deviceId;
        mProjectionWraperCallback = callback;
    }

    /**
     * @brief Method used to set the RequestCapabilitiesUpdateDone
     * @param deviceId : is the id of DeviceInformation which should be updated.
     * @param status : is a status of the operation.
     */
    public void setRequestCapabilitiesUpdateDone(int deviceId, int status)
            throws RemoteException {
        mDeviceIdInt = deviceId;
        mStatus = status;
    }

    /**
     * @brief To send broadcast intent to phone hmi.
     * @param intent : Contains the start command Intent
     * @param flags : Contains the start command flag
     * @param startId : Contains the start Id
     */
    public void setStartCommandValues(Intent intent, int flags, int startId) {
        mIntent = intent;
        mStartCommandFlag = flags;
        mStartId = startId;
    }

    /**
     * @brief Return profile type of device
     * @return profile type of device
     */
    public int getProfileType() {
        return mProfileType;
    }

    /**
     * @brief Return profile type of device
     * @return profile type of device
     */
    public int getFunctionState() {
        return mFunctionState;
    }

    /**
     * @brief Return profile type of device
     * @return profile type of device
     */
    public int getFavoriteIndex() {
        return mFavoriteIndex;
    }

    /**
     * @brief Method used for getting the notification type.
     * @return int : Returns the notification type.
     */
    public int getCallbackNotificationType() {
        return mNotificationType;
    }

    /**
     * @brief Method used for getting the bundle object.
     * @return int : Returns the bundle object.
     */
    public Bundle getCallbackBundle() {
        return mBundle;
    }

    /**
     * @brief Method used for getting the device Id.
     * @return String : Returns the device Id.
     */
    public String getDeviceId() {
        return mDeviceId;
    }

    /**
     * @brief Method used for getting the device Id.
     * @return String : Returns the device Id.
     */
    public boolean getComStatus() {
        return mComStatus;
    }

    /**
     * @brief Method used for getting the device Id.
     * @return List&lt;Integer&gt; : Returns the device Id.
     */
    public List<Integer> getSupportedProfiles() {
        return new ArrayList<>(mSupportedProfiles);
    }

    /**
     * @brief Method used for getting the Dnd Auto Reply Status.
     * @return boolean : Returns the DndAutoReplyStatus.
     */
    public boolean getDndAutoReplyStatus() {
        return mDndAutoReplyStatus;
    }

    /**
     * @brief Method used for getting the Dnd Auto Reply Message Option.
     * @return int : Returns the DndAutoReplyMsgOption.
     */
    public int getDndAutoReplyMessageOption() {
        return mDndAutoReplyMsgOption;
    }

    /**
     * @brief Method used for getting the Dnd Custom Auto Reply Message.
     * @return String : Returns the Dnd custom auto reply message.
     */
    public String getDndCustomAutoReplyMessage() {
        return mCustomAutoReplyMessage;
    }

    /**
     * @brief Method used for getting the Dnd Auto Reply Option.
     * @return int : Returns the Dnd auto reply option.
     */
    public int getDndAutoReplyOption() {
        return mDndAutoReplyOption;
    }

    /**
     * @brief Method used for getting the profile enable status.
     * @return HashMap&lt;Integer, Boolean&gt; : Returns the profile enable status.
     */
    public HashMap<Integer, Boolean> getProfileEnableStatus() {
        return mProfileEnableStatus;
    }

    /**
     * @brief Method used for getting the ConnectionManager device Id
     * @return int : Returns the ConnectionManager device Id
     */
    public int getConnectionManagerDevId() {
        return mConnectionManagerDevId;
    }

    /**
     * @brief Method used for getting the operation of wrapper projection.
     * @return int : Returns the operation of projection.
     */
    public int getProjectionOperation() {
        return mProjectionOperation;
    }

    /**
     * @brief Method used for getting the callback of wrapper projection.
     * @return IConnectionManagementServiceCallback : Returns the callback of wrapper projection.
     */
    public IConnectionManagementServiceCallback getProjectionCallback() {
        return mProjectionWraperCallback;
    }

    /**
     * @brief Method used for getting the device id.
     * @return int : Returns the device Id.
     */
    public int getDeviceIdInt() {
        return mDeviceIdInt;
    }

    /**
     * @brief Method used for getting the status.
     * @return int : Returns the status.
     */
    public int getStatus() {
        return mStatus;
    }

    /**
     * @brief Method used for getting the reason.
     * @return int : Returns the reason.
     */
    public int getReason() {
        return mReason;
    }

    /**
     * @brief Method used for getting the info.
     * @return DeviceInformation : Returns the info.
     */
    public DeviceInformation getDeviceInfo() {
        return mInfo;
    }

    /**
     * @brief Method used for getting the device id.
     * @return UsbDevice : Returns the Usb device.
     */
    public UsbDevice getUsbDevice() {
        return mUsbDevice;
    }

    /**
     * @brief Method used for getting the device id.
     * @return boolean : Returns the role type.
     */
    public boolean getRoleType() {
        return mIsRoleSwitchOrReset;
    }

    /**
     * @brief Method used for getting the usb port number.
     * @return int : Returns the reason.
     */
    public int getPortNumber() {
        return mPortNumber;
    }

    /**
     * @brief Method used for getting the Intent.
     * @return Intent : Returns the intent.
     */
    public Intent getIntent() {
        return mIntent;
    }

    /**
     * @brief Method used for getting the StartCommandFlag.
     * @return int : Returns the StartCommandFlag.
     */
    public int getStartCommandFlag() {
        return mStartCommandFlag;
    }

    /**
     * @brief Method used for getting the StartId.
     * @return int : Returns the StartId.
     */
    public int getStartId() {
        return mStartId;
    }

    /**
     * @brief Method used for getting the COM entry.
     * @return boolean : Returns the entry of COM.
     */
    public boolean getComEntry() {
        return mComEntry;
    }

    /**
     * @brief Set values needed for triggering #setChangeProfileEnableStatus
     * @param deviceId : DeviceId of device
     * @param profileType : Profile type of device
     * @param enableStatus : Enable status of device
     * @param isFromSettings : Source of request
     */
    public void setChangeProfileEnableStatus(String deviceId, int profileType, boolean enableStatus,
                                             boolean isFromSettings) {
        mDeviceId = deviceId;
        mProfileType = profileType;
        mEnableStatus = enableStatus;
        mIsFromSettings = isFromSettings;
    }

    /**
     * @brief Set values needed for triggering #setChangeProfileEnableStatus
     * @param deviceId : DeviceId of device
     * @param functionType : function type of device
     * @param functionState : function status of device
     */
    public void setConnectionState(String deviceId, int functionType, int functionState, boolean isManualChange) {
        mDeviceId = deviceId;
        mProfileType = functionType;
        mFunctionState = functionState;
        mIsManualChange = isManualChange;
    }

    /**
     * @brief Set values needed for triggering #setChangeProfileEnableStatus
     * @param deviceId : DeviceId of device
     * @param connectionStatus : function status of device
     */
    public void setDeviceConnectionState(String deviceId, boolean connectionStatus) {
        mDeviceId = deviceId;
        mConnectionStatus = connectionStatus;
    }

    /**
     * @brief Set values needed for triggering #setChangeProfileEnableStatus
     * @param deviceId : DeviceId of device
     * @param comStatus : COM status
     */
    public void setComMode(String deviceId, boolean comStatus) {
        mDeviceId = deviceId;
        mComStatus = comStatus;
    }

    /**
     * @brief Set values needed for triggering #setMultiPhoneSupport
     * @param status : Multiphone Status
     */
    public void setMultiPhoneSupport(boolean status) {
        mIsMultiPhoneStatus = status;
    }

    /**
     * @brief get values needed for triggering #setMultiPhoneSupport
     */
    public boolean getMultiPhoneSupport() {
        return mIsMultiPhoneStatus;
    }

    /**
     * @brief Store parameters for start projection
     * @param deviceData : Instance of DeviceData
     * @param profileType : Profile type of projection
     */
    public void setStartProjection(DeviceData deviceData, int profileType) {
        mDeviceData = deviceData;
        mProfileType = profileType;
    }

    /**
     * @brief Set values needed for triggering #setChangeProfileEnableStatus
     * @param deviceId : DeviceId of device
     * @param isComFrmSettings : Represents whether COM is from settings or not.
     */
    public void setComEntry(String deviceId, boolean isComFrmSettings) {
        mDeviceId = deviceId;
        mComEntry = isComFrmSettings;
    }

    /**
     * @brief Returns enable status of a profile
     * @return true if profile is enabled
     */
    public boolean isEnableStatus() {
        return mEnableStatus;
    }

    /**
     * @brief Returns info about whether request is from settings
     * @return true if request is from settings
     */
    public boolean isFromSettings() {
        return mIsFromSettings;
    }

    /**
     * @brief Returns info about whether request is from settings
     * @return true if request is from settings
     */
    public boolean isManualChange() {
        return mIsManualChange;
    }

    /**
     * @brief Returns info about whether request is from settings
     * @return true if request is from settings
     */
    public boolean getConnectionStatus() {
        return mConnectionStatus;
    }

    /**
     * @brief Return instance of DeviceData
     * @return mDeviceData
     */
    public DeviceData getDeviceData() {
        return mDeviceData;
    }

    /**
     * @brief Return instance of DeviceData
     * @return mDeviceData
     */
    public String getDeviceIdToDisconnect() {
        return mDeviceIdToDisconnect;
    }

    /**
     * @brief Return instance of DeviceData
     * @return mDeviceData
     */
    public String getDeviceIdToConnect() {
        return mDeviceIdToConnect;
    }

    public void setActivePhone(String deviceId) {
        mDeviceId = deviceId;
    }
}
