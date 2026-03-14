/**
 * @file        DeviceData.java
 * @brief       This file used to convert device data into parcelable.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */

package com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface;

import android.bluetooth.BluetoothProfile;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.BidiFormatter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This class used to convert device data into parcelable.
 */
public final class DeviceData implements Parcelable {
    /**
     * it is a creator anonymous class
     */
    public static final Creator<DeviceData> CREATOR = new Creator<DeviceData>() {
        @Override
        public DeviceData createFromParcel(Parcel in) {
            return new DeviceData(in);
        }

        @Override
        public DeviceData[] newArray(int size) {
            return new DeviceData[size];
        }
    };

    /**
     * Integer constant to indicate auto reply options
     */
    public static final int AUTO_REPLY_OPTION_CALL = 1;
    public static final int AUTO_REPLY_OPTION_BOTH = 2;
    public static final int AUTO_REPLY_OPTION_TEXT = 3;
    /**
     * Integer constant to indicate auto reply message options
     */
    public static final int AUTO_REPLY_CUSTOM_MESSAGE = 1;
    public static final int AUTO_REPLY_DEFAULT_MESSAGE = 0;
    /**
     * String paired Bluetooth DeviceName.
     */
    private String mDeviceName;

    /**
     * String paired Bluetooth DeviceID.
     */
    private String mDeviceId;

    /**
     * String paired Bluetooth mac address.
     */
    private String mBluetoothAddress;

    /**
     * Connected device operator name
     */
    private String mOperatorName;
    /**
     * Device battery level
     */
    private int mBatteryLevel;
    /**
     * Device roaming status
     */
    private int mRoamingStatus;
    /**
     * Signal status of device
     */
    private int mSignalStatus;
    /**
     * Signal strength of device
     */
    private int mSignalStrength;

    /**
     * AG event type.
     */
    private int mEventType;

    /**
     *  To keep enable/ disable profile status
     */
    private HashMap<Integer, Boolean> mProfileEnableStatus = new HashMap<>();
    /**
     *  To keep charge only mode
     */
    private boolean mChargeOnlyMode = false;

    /**
     * Hashmap instance to store different profile connection status
     */
    private HashMap<Integer, Integer> mProfileMap = new HashMap<>();

    /**
     * List of Bluetooth profiles supported by the device.
     */
    private List<Integer> mSupportingProfiles = new ArrayList<>();

    /**
     * List of connected profiles by the device.
     */
    private List<Integer> mConnectedProfiles = new ArrayList<>();

    /**
     * DND status of device
     */
    private boolean mDndStatus;
    /**
     * Auto reply status of device
     */
    private boolean mAutoReplyStatus;
    /**
     * Status of auto reply message option
     */
    private int mAutoReplyMsgOption;
    /**
     * Custom auto reply message
     */
    private String mCustomAutoReplyMessage = "customAutoDndMsg";

    /**
     * Default auto reply message
     */
    private String mDefaultAutoReplyMessage = "defaultAutoDndMsg";
    /**
     * Device auto reply option
     */
    private int mAutoReplyOption = AUTO_REPLY_OPTION_CALL;

    /**
     * Device ID provided by Connection Manager.
     */
    private int mConnectionManagerDevId;

    /**
     * Integer holding connection type of device (USB / Bluetooth).
     */
    private int mConnectionType;

    /**
     * Projection capabilities of device
     */
    private String mProjectionCapabilities;

    /**
     * Usb serial number of connected device.
     */
    private String mUsbSerialNumber = DeviceConstants.STRING_EMPTY;

    /**
     * Latest connection type of projection active for the device
     */
    private int mLastConnectionType = DeviceConstants.INVALID_CONNECTION_TYPE;

    /**
     * String to hold the device phone number
     */
    private String mOwnPhoneNumber = DeviceConstants.STRING_EMPTY;

    /**
     * boolean for apple or not device
     */
    private boolean mIsAppleorNot = false;
    /**
     * boolean for siri available or not
     */
    private  int mIsSiriAvailableOrNot = -1;

    /**
     * Latest value of PBAP profile's permission status for the device.
     */
    private boolean mIsPbapPermissionRequested = false;

    /**
     * Variable used to notify DMM to launch projection
     */
    private boolean mShouldLaunchProjection = false;

    /**
     * Variable used to set CP projection request called during max device case
     */
    private boolean mCpProjectionRequestCalledMaxDevice = false;

    /**
     * Integer holding type of device
     */
    private int mDeviceType = DeviceConstants.DEVICE_PERM;

    /**
     * Hashmap instance to store connecting text show status for the profiles HFP, A2DP, AA and CP
     */
    private ConcurrentHashMap<Integer, Boolean> mProfileConnectingTextStatusMap = new ConcurrentHashMap<>();

    public boolean isAppleorNot() {
        return mIsAppleorNot;
    }

    public void setAppleorNot(boolean appleorNot) {
        mIsAppleorNot = appleorNot;
    }

    public int isSiriAvailableOrNot() {
        return mIsSiriAvailableOrNot;
    }
    /**
     * @brief Method for set siri eyes free status
     * @param siriAvailableOrNot : siri eyes free status
     */
    public void setSiriAvailableOrNot(int siriAvailableOrNot) {
        mIsSiriAvailableOrNot = siriAvailableOrNot;
    }

    /**
     * @brief Used to parse device data
     * @param in Parcel
     */
    private DeviceData(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief constructor
     * @param deviceName : Connected device name
     * @param deviceId : Device Id
     * @param supportingProfiles : List of supporting profiles
     */
    public DeviceData(String deviceName, String deviceId, List<String> supportingProfiles) {
        mDeviceName = deviceName;
        mDeviceId = deviceId;
        // mSupportingProfiles = supportingProfiles;
    }

    /**
     * @brief Default Constructor
     */
    public DeviceData() {
        // Default constructor
        mProfileMap.put(DeviceConstants.PROFILE_HFP, BluetoothProfile.STATE_DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_PBAP, BluetoothProfile.STATE_DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_MAP, BluetoothProfile.STATE_DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_A2DP, BluetoothProfile.STATE_DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_AVRCP, BluetoothProfile.STATE_DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_ANDROID_AUTO, DeviceConstants.ConnectionState.DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.ConnectionState.DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_CAR_LIFE, DeviceConstants.ConnectionState.DISCONNECTED);


        mProfileEnableStatus.put(DeviceConstants.PROFILE_HFP, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_PBAP, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_MAP, false);

        mProfileEnableStatus.put(DeviceConstants.PROFILE_A2DP, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_AVRCP, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_ANDROID_AUTO, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_CAR_PLAY, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_CAR_LIFE, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_IPOD, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_MTP, false);

        mProfileConnectingTextStatusMap.put(DeviceConstants.PROFILE_HFP, false);
        mProfileConnectingTextStatusMap.put(DeviceConstants.PROFILE_A2DP, false);
        mProfileConnectingTextStatusMap.put(DeviceConstants.PROFILE_ANDROID_AUTO, false);
        mProfileConnectingTextStatusMap.put(DeviceConstants.PROFILE_CAR_PLAY, false);
    }

    /**
     * @brief Setter method for mShouldLaunchProjection
     * @param shouldLaunchProjection : value to set
     */
    public void setShouldLaunchProjection(boolean shouldLaunchProjection){
        this.mShouldLaunchProjection = shouldLaunchProjection;
    }

    /**
     * @brief Getter method for mShouldLaunchProjection
     * @return boolean : mShouldLaunchProjection
     */
    public boolean getShouldLaunchProjection(){
        return mShouldLaunchProjection;
    }

    /**
     * @brief Method to set device type
     * @param type : type of device
     */
    public void setDeviceType(int type){
        this.mDeviceType = type;
    }

    /**
     * @brief Method to get type of device
     * @return int : get type of device
     */
    public int getDeviceType(){
        return mDeviceType;
    }

    /**
     * @brief Method for set connected device name
     * @param deviceName : Device name
     */
    public void setDeviceName(String deviceName) {
        this.mDeviceName = unicodeWrap(deviceName);
    }

    /**
     * @brief Method to get device name
     * @return string deviceName
     */
    public String getDeviceName() {
        return mDeviceName;
    }

    /**
     * @brief Method for set device address
     * @param deviceId : Device Address
     */
    public void setDeviceId(String deviceId) {
        this.mDeviceId = deviceId;
    }

    /**
     * @brief Method to get device address
     * @return string Device address
     */
    public String getDeviceId() {
        return mDeviceId;
    }

    /**
     * @brief Method for set bluetooth address
     * @param bluetoothAddress : Bluetooth Address
     */
    public void setBluetoothAddress(String bluetoothAddress) {
        this.mBluetoothAddress = bluetoothAddress;
    }

    /**
     * @brief Method to get bluetooth address
     * @return string Bluetooth Address
     */
    public String getBluetoothAddress() {
        return mBluetoothAddress;
    }

    /**
     * @breif Method for set operator name
     * @param operatorName : Operator name
     */
    public void setOperatorName(String operatorName) {
        this.mOperatorName = operatorName;
    }

    /**
     * @brief Method to get operator name of connected device
     * @return String: Operator name
     */
    public String getOperatorName() {
        return mOperatorName;
    }

    /**
     * @breif Method for set device signal strength
     * @param signalStrength : Signal strength
     */
    public void setSignalStrength(int signalStrength) {
        this.mSignalStrength = signalStrength;
    }

    /**
     * @brief Method to get signal strength
     * @return int: Signal strength
     */
    public int getSignalStrength() {
        return mSignalStrength;
    }

    /**
     * @breif Method to set AG event type.
     * @param eventType : Event Type
     */
    public void setAgEventType(int eventType) {
        this.mEventType = eventType;
    }

    /**
     * @brief Method to get the AG event type
     * @return int: Event Type
     */
    public int getAgEventType() {
        return mEventType;
    }

    /**
     * @breif Method for set device battery level
     * @param batteryLevel : Battery level
     */
    public void setBatteryLevel(int batteryLevel) {
        this.mBatteryLevel = batteryLevel;
    }

    /**
     * @brief Method to get battery level of connected device
     * @return int: Battery level
     */
    public int getBatteryLevel() {
        return mBatteryLevel;
    }

    /**
     * @breif Method for set device roaming status
     * @param roamingStatus : Roaming status
     */
    public void setRoamingStatus(int roamingStatus) {
        this.mRoamingStatus = roamingStatus;
    }

    /**
     * @brief Method to get roaming status of device
     * @return int: Roaming status
     */
    public int getRoamingStatus() {
        return mRoamingStatus;
    }

    /**
     * @brief Method for set Signal status
     * @param signalStatus : Signal status
     */
    public void setSignalStatus(int signalStatus) {
        this.mSignalStatus = signalStatus;
    }

    /**
     * @brief Method for set enable/disable status
     * @param profileType : Integer profile type
     * @param enableStatus : enable/ disable status
     */
    public void setProfileEnableStatus(int profileType, boolean enableStatus) {
        this.mProfileEnableStatus.put(profileType, enableStatus);
    }

    /**
     * @brief Method for set charge only mode true/ false
     * @param chargeOnlyMode : charge only mode true/ false
     */
    public void setChargeOnlyMode(boolean chargeOnlyMode) {
        this.mChargeOnlyMode = chargeOnlyMode;
    }

    /**
     * @brief Method for get enable/disable status
     * @return  mProfileEnableStatus: enable/ disable status of devices
     */
    public HashMap<Integer, Boolean> getProfileEnableStatus() {
        return mProfileEnableStatus;
    }

    /**
     * @brief Method for get charge only mode
     * @return  chargeOnlyMode: charge only mode
     */
    public boolean getChargeOnlyMode() {

        return mChargeOnlyMode;
    }

    /**
     * @brief Method to get signal status
     * @return int: Signal status
     */
    public int getSignalStatus() {
        return mSignalStatus;
    }

    /**
     * @brief Method for set DND status
     * @param dndStatus : DND status
     */
    public void setDndStatus(boolean dndStatus) {
        this.mDndStatus = dndStatus;
    }

    /**
     * @brief Method to get DND status
     * @return boolean: DND status
     */
    public boolean getDndStatus() {
        return mDndStatus;
    }

    /**
     * @brief Method for set auto reply status
     * @param autoReplyStatus : Auto reply status
     */
    public void setAutoReplyStatus(boolean autoReplyStatus) {
        this.mAutoReplyStatus = autoReplyStatus;
    }

    /**
     * @brief Method to get auto reply status
     * @return boolean: Auto reply status
     */
    public boolean getAutoReplyStatus() {
        return mAutoReplyStatus;
    }

    /**
     * @brief Method used to set auto reply message option
     * @param autoReplyMsgOption : Auto reply message option - Custom,Default
     */
    public void setAutoReplyMsgOption(int autoReplyMsgOption) {
        this.mAutoReplyMsgOption = autoReplyMsgOption;
    }

    /**
     * @brief Method to get auto reply message option
     * @return int: Auto reply message option - Custom,Default
     */
    public int getAutoReplyMsgOption() {
        return mAutoReplyMsgOption;
    }

    /**
     * @brief Method for set custom auto reply message
     * @param customAutoReplyMessage : auto reply message
     */
    public void setCustomAutoReplyMessage(String customAutoReplyMessage) {
        this.mCustomAutoReplyMessage = customAutoReplyMessage;
    }

    /**
     * @brief Method to get custom reply message
     * @return String: Custom reply message
     */
    public String getCustomAutoReplyMessage() {
        return mCustomAutoReplyMessage;
    }


    /**
     * @brief Method to get default reply message
     * @return String: default reply message
     */
    public String getDefaultAutoReplyMessage() {
        return mDefaultAutoReplyMessage;
    }

    /**
     * @brief Method for set default auto reply message
     * @param defaultAutoReplyMessage : auto reply message
     */
    public void setDefaultAutoReplyMessage(String defaultAutoReplyMessage) {
        this.mDefaultAutoReplyMessage = defaultAutoReplyMessage;
    }

    /**
     * @brief Method to describe contents
     * @return int: bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {

        return DeviceConstants.DEFAULT_DESCRIPTOR_VALUE;
    }

    /**
     * @brief Method for set auto reply option
     * @param autoReplyOption : Auto reply option - Both,Call,Text
     */
    public void setAutoReplyOption(int autoReplyOption) {
        this.mAutoReplyOption = autoReplyOption;
    }

    /**
     * @brief Method to get auto reply option of device
     * @return DeviceDataint: Auto reply option either Both,Call,Text
     */
    public int getAutoReplyOption() {
        return mAutoReplyOption;
    }

    /**
     * @brief Method used to set supported profiles of the device
     * @param supportingProfiles : Supporting profiles list
     */
    public void setSupportingProfiles(List<Integer> supportingProfiles) {
        this.mSupportingProfiles = new ArrayList<>(supportingProfiles);
    }

    /**
     * @brief Method to get the supported profiles
     * @return List&lt;Integer&gt; : List of supported profiles
     */
    public List<Integer> getSupportingProfiles() {
        return new ArrayList<>(mSupportingProfiles);
    }

    /**
     * @brief Method used to set connected profiles of the device
     * @param connectedProfiles : connected profiles list
     */
    public void setConnectedProfiles(List<Integer> connectedProfiles) {
        this.mConnectedProfiles = new ArrayList<>(connectedProfiles);
    }

    /**
     * @brief Method to get the connected profiles
     * @return List&lt;String&gt; : List of connected profiles
     */
    public List<Integer> getConnectedProfiles() {
        return new ArrayList<>(mConnectedProfiles);
    }

    /**
     * @brief This method returns the devId provided by Connection Manager.
     * @return int: DeviceId specific to Connection Manager.
     */
    public int getConnectionManagerDevId() {
        return mConnectionManagerDevId;
    }

    /**
     * @brief This method assigns the devId provided by Connection Manger
     * @param connectionManagerDevId DeviceId specific to Connection Manager
     */
    public void setConnectionManagerDevId(int connectionManagerDevId) {
        mConnectionManagerDevId = connectionManagerDevId;
    }

    /**
     * @brief Method for set connection type of projection device.
     * @param connectionType : Connection type of device (USB / Bluetooth)
     */
    public void setConnectionType(int connectionType) {
        this.mConnectionType = connectionType;
    }

    /**
     * @brief Method for get connection type of projection device.
     * @return  connectionType: Connection type of device (USB / Bluetooth)
     */
    public int getConnectionType() {
        return mConnectionType;
    }

    /**
     * @brief Sets projection capabilities value
     * @param projectionCapabilities : Projection capabilities
     */
    public void setProjectionCapabilities(String projectionCapabilities) {
        mProjectionCapabilities = projectionCapabilities;
    }

    /**
     * @brief Returns projection capabilities value
     * @return  projectionCapabilities : Projection capabilities
     */
    public String getProjectionCapabilities() {
        return mProjectionCapabilities;
    }

    /**
     * @brief Method for set USB serial number
     * @param usbSerialNumber : USB serial number
     */
    public void setUsbSerialNumber(String usbSerialNumber) {
        this.mUsbSerialNumber = usbSerialNumber;
    }

    /**
     * @brief Method to get USB serial number
     * @return String : USB serial number.
     */
    public String getUsbSerialNumber() {
        return mUsbSerialNumber;
    }

    /**
     * @brief Set last known connection type of device
     * @param lastConnectionType : Latest connection type of device
     */
    public void setLastConnectionType(int lastConnectionType) {
        mLastConnectionType = lastConnectionType;
    }

    /**
     * @brief Return last known connection type of device
     * @return latest connection type of device in which projection was active
     */
    public int getLastConnectionType() {
        return mLastConnectionType;
    }

    /**
     * @brief Method to get own number of the device
     * @return String : Phone number of the device
     */
    public String getOwnPhoneNumber() {
        return mOwnPhoneNumber;
    }

    /**
     * @brief Method to set own phone number
     * @param phoneNumber : Phone number of the device
     */
    public void setOwnPhoneNumber(String phoneNumber) {
        this.mOwnPhoneNumber = phoneNumber;
    }

    /**
     * @brief method for using write to parcel
     * @param dest  Parcel object
     * @param flags type int
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        // dest.writeList(mSupportingProfiles);
        dest.writeString(mDeviceName);
        dest.writeString(mDeviceId);
        dest.writeString(mBluetoothAddress);
        dest.writeMap(mProfileMap);
        dest.writeString(mOperatorName);
        dest.writeInt(mSignalStatus);
        dest.writeInt(mBatteryLevel);
        dest.writeInt(mRoamingStatus);
        dest.writeInt(mSignalStrength);
        dest.writeMap(mProfileEnableStatus);
        dest.writeInt(mChargeOnlyMode ? 1 : 0);
        dest.writeInt(mDndStatus ? DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION);
        dest.writeInt(mAutoReplyStatus ? DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION);
        dest.writeInt(mAutoReplyMsgOption);
        dest.writeString(mCustomAutoReplyMessage);
        dest.writeString(mDefaultAutoReplyMessage);
        dest.writeInt(mAutoReplyOption);
        dest.writeList(mSupportingProfiles);
        dest.writeList(mConnectedProfiles);
        dest.writeInt(mConnectionManagerDevId);
        dest.writeInt(mConnectionType);
        dest.writeString(mUsbSerialNumber);
        dest.writeString(mProjectionCapabilities);
        dest.writeInt(mLastConnectionType);
        dest.writeString(mOwnPhoneNumber);
        dest.writeInt(mIsAppleorNot ? 1 : 0);
        dest.writeInt(mIsSiriAvailableOrNot);
        dest.writeInt(mShouldLaunchProjection ? DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION);
        dest.writeMap(mProfileConnectingTextStatusMap);
        dest.writeInt(mCpProjectionRequestCalledMaxDevice ? DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION);
        dest.writeInt(mDeviceType);
    }

    /**
     * @brief reading from the parcel
     * @param in Parcel object
     */
    void readFromParcel(Parcel in) {
        // in.readStringList(mSupportingProfiles);
        mDeviceName = in.readString();
        mDeviceId = in.readString();
        mBluetoothAddress = in.readString();
        in.readMap(mProfileMap, HashMap.class.getClassLoader());
        mOperatorName = in.readString();
        mSignalStatus = in.readInt();
        mBatteryLevel = in.readInt();
        mRoamingStatus = in.readInt();
        mSignalStrength = in.readInt();
        in.readMap(mProfileEnableStatus, HashMap.class.getClassLoader());
        mChargeOnlyMode = in.readInt() != 0;
        mDndStatus = in.readInt() != DeviceConstants.FALSE_EXPRESSION;
        mAutoReplyStatus = in.readInt() != DeviceConstants.FALSE_EXPRESSION;
        mAutoReplyMsgOption = in.readInt();
        mCustomAutoReplyMessage = in.readString();
        mDefaultAutoReplyMessage = in.readString();
        mAutoReplyOption = in.readInt();
        mSupportingProfiles = in.readArrayList(Integer.class.getClassLoader());
        mConnectedProfiles = in.readArrayList(Integer.class.getClassLoader());
        mConnectionManagerDevId = in.readInt();
        mConnectionType = in.readInt();
        mUsbSerialNumber = in.readString();
        mProjectionCapabilities = in.readString();
        mLastConnectionType = in.readInt();
        mOwnPhoneNumber = in.readString();
        mIsAppleorNot = in.readInt() != 0;
        mIsSiriAvailableOrNot = in.readInt();
        mShouldLaunchProjection = (in.readInt() == DeviceConstants.TRUE_EXPRESSION);
        in.readMap(mProfileConnectingTextStatusMap, ConcurrentHashMap.class.getClassLoader());
        mCpProjectionRequestCalledMaxDevice = (in.readInt() == DeviceConstants.TRUE_EXPRESSION);
        mDeviceType = in.readInt();
    }

    /**
     * @brief To set profile status map
     * @param profileMap : Hashmap instance to set the bluetooth profile status
     */
    public void setProfileMap(HashMap<Integer, Integer> profileMap) {
        mProfileMap = profileMap;
    }

    /**
     * @brief To get profile status map
     * @return HashMap: BT profile status map
     */
    public HashMap<Integer, Integer> getProfileMap() {
        return (mProfileMap);
    }

    /**
     * @brief Set profile enable status hash map
     * @param profileEnableStatus : Hash map containing values to copy
     */
    public void setProfileEnableStatusMap(HashMap<Integer, Boolean> profileEnableStatus) {
        this.mProfileEnableStatus = new HashMap<>(profileEnableStatus);
    }

    /**
     * @brief Return last known PBAP permission status of device
     * @return boolean : Returns the latest PBAP permission status of device
     */
    public boolean isPbapPermissionRequested() {
        return mIsPbapPermissionRequested;
    }
    /**
     * @brief Method to set PBAP permission status of the device
     * @return String : PBAP permission status of the device
     */
    public void setPbapPermissionStatus(boolean isPbapPermissionRequested) {
        mIsPbapPermissionRequested = isPbapPermissionRequested;
    }

    /**
     * @brief Method to check whether connecting text need to show or not
     * @return HashMap : Profile connecting text status map
     */
    public ConcurrentHashMap<Integer, Boolean> getProfileConnectingTextShowStaus() {
        return mProfileConnectingTextStatusMap;
    }

    /**
     * @brief Method to set whether connecting text need to show or not
     * @param profileType : Integer profile type
     * @param connectingTextShowStatus : True if connecting text need to show
     */
    public void setProfileConnectingTextShowStaus(int profileType, boolean connectingTextShowStatus) {
        this.mProfileConnectingTextStatusMap.put(profileType, connectingTextShowStatus);
    }

    /**
     * @brief Method to return DeviceData values in String format
     * @return String value of DeviceData,{ DeviceId,
     * Bluetooth Address,EnableStatus [HFP,A2DP,AVRCP,CAR_PLAY,ANDROID_AUTO,CAR_lIFE]
     * ChargeonlyMode,Connection Status [HFP,PBAP,A2DP,AVRCP,CAR_PLAY,ANDROID_AUTO,CAR_lIFE],
     * projection items [connectionmanagerdevId,usbserialnumber,projectioncapabilities,lastconnectiontype],
     * supportingprofiles,iPhoneStatus,siriStatus,devicename,Defaultmsg,custommsg},
     */
    public String toString() {
        return " ID:" + mDeviceId
                + "," + mBluetoothAddress
                + " Dnd:" + (mDndStatus ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION)
                + " E:[" + (mProfileEnableStatus.get(DeviceConstants.PROFILE_HFP) ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION)
                + "," + (mProfileEnableStatus.get(DeviceConstants.PROFILE_A2DP) ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION)
                + "," + (mProfileEnableStatus.get(DeviceConstants.PROFILE_AVRCP) ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION)
                + "," + (mProfileEnableStatus.get(DeviceConstants.PROFILE_CAR_PLAY) ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION)
                + "," + (mProfileEnableStatus.get(DeviceConstants.PROFILE_ANDROID_AUTO) ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION)
                + "," + (mProfileEnableStatus.get(DeviceConstants.PROFILE_CAR_LIFE) ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION) + "]"
                + " COM:" + (mChargeOnlyMode ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION)
                + " C:[" + mProfileMap.get(DeviceConstants.PROFILE_HFP)
                + "," + mProfileMap.get(DeviceConstants.PROFILE_PBAP)
                + "," + mProfileMap.get(DeviceConstants.PROFILE_A2DP)
                + "," + mProfileMap.get(DeviceConstants.PROFILE_AVRCP)
                + "," + mProfileMap.get(DeviceConstants.PROFILE_CAR_PLAY)
                + "," + mProfileMap.get(DeviceConstants.PROFILE_ANDROID_AUTO)
                + "," + mProfileMap.get(DeviceConstants.PROFILE_CAR_LIFE) + "]"
                + " P:[" + mConnectionManagerDevId
                + "," + mConnectionType
                + "," + mUsbSerialNumber
                + "," + mProjectionCapabilities
                + "," + mLastConnectionType + "]"
                + " S.P:" + mSupportingProfiles
                + " I.S:" +mIsAppleorNot
                + " S.S:" +mIsSiriAvailableOrNot
                + " PBAP Per:" + mIsPbapPermissionRequested
                + " N:" + mDeviceName
                + " Dmsg:" + mDefaultAutoReplyMessage
                + " Cmsg:" + mCustomAutoReplyMessage
                + " S.L.P:" + mShouldLaunchProjection
                + " ConnectingText : [" + "HFP:" + (mProfileConnectingTextStatusMap.get(DeviceConstants.PROFILE_HFP) ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION)
                + ", A2DP:" + (mProfileConnectingTextStatusMap.get(DeviceConstants.PROFILE_A2DP) ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION)
                + ", AA:" + (mProfileConnectingTextStatusMap.get(DeviceConstants.PROFILE_ANDROID_AUTO) ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION)
                + ", CP:" + (mProfileConnectingTextStatusMap.get(DeviceConstants.PROFILE_CAR_PLAY) ?
                DeviceConstants.TRUE_EXPRESSION : DeviceConstants.FALSE_EXPRESSION) + "]"
                + " Max:" + mCpProjectionRequestCalledMaxDevice
                + " type:" + mDeviceType;
    }

    /**
     * @brief Method to print device details from the DeviceData
     * @return String : device details {DeviceId,BluetoothAddress,
     * Network Items [SignalStatus,SignalStrength,RoamingStatus,OperatorName],
     * BatteryLevel,Projection Items [ConnectionType,UsbSerialNumber,
     * ProjectionCapabilities],OwnPhoneNumber,DeviceName,DeviceType}
     */
    public String deviceDetailsToString() {
        return " ID:" + mDeviceId
                + "," + mBluetoothAddress
                + " N:[" + mSignalStatus
                + "," + mSignalStrength
                + "," + mRoamingStatus
                + "," + mOperatorName + "]"
                + " B.L:" + mBatteryLevel
                + " P:[" + mConnectionType
                + "," + mUsbSerialNumber
                + "," + mProjectionCapabilities + "]"
                + " Na:" + mDeviceName
                + " type:" + mDeviceType;
    }

    /**
     * @breif Function to get the value of own number in a String
     * @return String: String which contains the values
     */
    public String deviceDataValues() {
        return "\n" + "DeviceData{" + '\''
                + ", ownName: " + mOwnPhoneNumber +
                '}';
    }

    /**
     * @brief Indicates whether some other object is "equal to" this one.
     * @param obj: the reference object with which to compare.
     * @return boolean: true if this object is the same as the obj argument, false otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        DeviceData deviceData = (DeviceData) obj;
        if (!(getDeviceId() != null && getDeviceId().equals(deviceData.getDeviceId()))
                || !(getBluetoothAddress() != null && getBluetoothAddress().equals(deviceData.getBluetoothAddress()))
                || !(getCustomAutoReplyMessage() != null && getCustomAutoReplyMessage().equals(deviceData.getCustomAutoReplyMessage()))
                || !(getDefaultAutoReplyMessage() != null && getDefaultAutoReplyMessage().equals(deviceData.getDefaultAutoReplyMessage()))
                || !(getDeviceName() != null && getDeviceName().equals(deviceData.getDeviceName()))
                || !(getProjectionCapabilities() != null && getProjectionCapabilities().equals(deviceData.getProjectionCapabilities()))
                || !(getUsbSerialNumber() != null && getUsbSerialNumber().equals(deviceData.getUsbSerialNumber()))
                || !getProfileEnableStatus().equals(deviceData.getProfileEnableStatus())
                || !getProfileMap().equals(deviceData.getProfileMap())
                || !getSupportingProfiles().equals(deviceData.getProfileEnableStatus())
                || getLastConnectionType() != deviceData.getLastConnectionType()
                || isAppleorNot() != deviceData.isAppleorNot()
                || isSiriAvailableOrNot() != deviceData.isSiriAvailableOrNot()
                || getConnectionManagerDevId() != deviceData.getConnectionManagerDevId()
                || getConnectionType() != deviceData.getConnectionType()
                || getAutoReplyStatus() != deviceData.getAutoReplyStatus()
                || getChargeOnlyMode() != deviceData.getChargeOnlyMode()
                || getDndStatus() != deviceData.getDndStatus()
                || getAutoReplyMsgOption() != deviceData.getAutoReplyMsgOption()
                || getAutoReplyOption() != deviceData.getAutoReplyOption()
                || !getProfileConnectingTextShowStaus().equals(deviceData.getProfileConnectingTextShowStaus())
        ) {
            return false;
        }
        return true;
    }

    /**
     * @brief Mandatory override for sonarqube correction
     * @return hashCode
     */
    @Override
    public int hashCode() {
        return super.hashCode();
    }

    /**
     * @brief Method to get unicode wrapped string.
     * @param normalString : string to format.
     * @return String: unicode wrapped string.
     */
    private String unicodeWrap(String normalString) {
        String unicodeString = BidiFormatter.getInstance().unicodeWrap(normalString);
        return unicodeString;
    }

    /**
     * @brief Setter method for mCpProjectionRequestCalledMaxDevice
     * @param isCpProjectionRequestCalledMaxDevice : value to set
     */
    public void setCpProjectionRequestCalledMaxDevice(boolean isCpProjectionRequestCalledMaxDevice) {
        this.mCpProjectionRequestCalledMaxDevice = isCpProjectionRequestCalledMaxDevice;
    }

    /**
     * @brief Getter method for mCpProjectionRequestCalledMaxDevice
     * @return boolean : true,if CP projection request called during max device case
     */
    public boolean getCpProjectionRequestCalledMaxDevice() {
        return mCpProjectionRequestCalledMaxDevice;
    }
}