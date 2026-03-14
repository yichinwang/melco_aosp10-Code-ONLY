/**
 * @file         IConnectionServiceManagerCallbacks.java
 * @brief        Interface to handle callbacks from ConnectionManager to
 *               ConnectionPolicyManager.
 * @copyright    COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *               ALL RIGHTS RESERVED
 * @author       Joshua Gomez
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothDevice;
import android.content.Intent;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * Interface to handle callbacks from ConnectionManager to ConnectionPolicyManager.
 */
public interface IConnectionServiceManagerCallbacks {

    /**
     * @brief Method to notify about Projection Mode Active Capabilities change.
     * @param connectionManagerDevId : Device connectionManager id
     * @param activeCapabilities : Projection Mode Active Capabilities
     * @param status : Connection status
     * @param type : Projection type
     */
    void onProjectionModeActiveCapabilitiesChanged(int connectionManagerDevId, Set<String>
            activeCapabilities, int status, String lastActiveCapability, String type);

    /**
     * @brief Update Blutooth Address of {@link DeviceData}
     * @param connectionManagerId : Connection manager id
     * @param bdAddress : Bluetooth Address
     */
    void updateBluetoothAddress(int connectionManagerId, String bdAddress);

    /**
     * @brief Method used to check connected device is added in Device DB or not.
     * @param deviceInformation : Instance of deviceInformation
     * @param deviceAddress : Device MAC address.
     * @param connectionType : Device connection type.
     * @param cpProjectionRequestCalled : true if CP projection request called during max device case
     */
    void checkAndAddProjectionDeviceToDb(DeviceInformation deviceInformation,
                                         String deviceAddress, int connectionType, boolean cpProjectionRequestCalled);

    /**
     * @brief Function to disconnect device from a profile
     * @param deviceId : Device Address
     * @param profile : Profile type
     */
    void disconnectDevice(String deviceId, int profile);

    /**
     * @brief Method to notify HMI about USB device detachment
     * @param deviceId : Device Id
     */
    void onUsbDeviceDetached(int deviceId);

    /**
     * @brief Returns current active call list from Phone Service
     * @return List of {@link CallData}
     */
    List<CallData> getCurrentCallList();

    /**
     * Returns device data corresponding to given connection manager id
     * @param deviceId : Connection manager id
     * @return DeviceData
     */
    DeviceData getDeviceDataFromDevId(int deviceId);

    /**
     * @brief Method checks whether deviceId is present in DB
     * @param connectionManagerDevId : Connection manager Device Id
     * @return boolean : true if deviceId if present in DB
     */
    boolean isDeviceInDb(int connectionManagerDevId);

    /**
     * @brief Invoked Connection manager id is updated for a device
     * @param macAddress : BT Mac address of device
     * @param cmsDevId : Connection manager id of device
     */
    void onCmsDeviceIdUpdated(String macAddress, int cmsDevId);

    /**
     * @brief Method for update capabilities of bluetooth device
     * @param deviceInfo : DeviceInformation
     */
    void onBluetoothDeviceCapabilitiesChanged(DeviceInformation deviceInfo);

    /**
     * @brief Method for notify pairing success status to HMI.
     * @param btAddress : Device bluetooth address
     * @param connectionManagerDevId : Device connectionManager Id.
     */
    void notifyPairingSuccessStatus(String btAddress, int connectionManagerDevId);

    /**
     * @brief Function used to get the DeviceData from the Device list Map.
     * @param deviceAddress : DeviceId of a connected device
     * @return deviceData : Instance of DeviceData.
     */
    DeviceData getDeviceData(String deviceAddress);

    /**
     * @brief Method used to update projection capabilities.
     * @param deviceData : Instance of DeviceData.
     * @param capabilities : List of device capabilities.
     * @param connectionType : Connection type of device.
     *                        Values include DeviceConstants.ConnectionType.USB,
     *                        DeviceConstants.ConnectionType.BLUETOOTH.
     */
    void updateProjectionCapabilities(DeviceData deviceData, Set<String> capabilities,
                                             int connectionType);

    /**
     * @brief Method to update device name
     * @param deviceInfo : DeviceInformation object instance
     */
    void updateDeviceName(DeviceInformation deviceInfo);

    /**
     * @brief Remove device from DB
     * @param connectionManagerId : Device ID of device
     */
    void removeDeviceFromDb(int connectionManagerId);

    /**
     * @brief Method used to update "add device" button state.
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    void updateAddDeviceButtonState(boolean enableStatus);

    /**
     * @brief Method used to get remove bond status.
     * @param deviceId : Device id.
     * @param status : Status for remove bond.
     */
    default void removeBondStatus(String deviceId, boolean status){
    }

    /**
     * @brief Method for checking full state timer completed or not
     * @return timerFlag : full state timer completed or not
     */
    boolean checkFullStateTimerExpired();

    /**
     * @brief Method to get Device Information Lisr
     * @return String : Device Address
     */
    List<DeviceInformation> getDeviceInformationList();

    /**
     * @brief : Method to add a connection request to Bt queue handler
     * @param profileName : Profile name to be connected
     * @param finalStatus : Final status
     * @param deviceId : Device id as string
     * @param isProjectionAutoConnection : true is request is projection autoconnection else false.
     * @param connectionRequestType : connection request type as string
     * @param isUserRequested : true if request is user requested, else false
     */
    void addConnectionRequestToQueue(String deviceId, String profileName,
                                            int finalStatus, boolean isProjectionAutoConnection,
                                            String connectionRequestType, boolean isUserRequested,
                                            boolean isLastModeRequest, String lastActiveCapability);

    /**
     * @brief This method will set the supported profiles for a device
     * @param deviceId : Device Id of the device
     * @param supportedProfiles : List&lt;Integer&gt; - Supported profiles as a list
     */
    void setSupportedProfilesToDlm(String deviceId, List<Integer> supportedProfiles);

    /**
     * @brief This method will check the projection is enabled or not
     * @param deviceData : Instance of {@link DeviceData}
     * @return true if projection is enabled
     */
    boolean isProjectionEnabled(DeviceData deviceData);

    /**
     * @brief Update Projection capabilities of device
     * @param deviceData : Instance of {@link DeviceData}
     */
    void updateProjectionCapabilitiesToDlm(DeviceData deviceData);

    /**
     * @brief This method will enable /disable the phone
     * @param deviceId : Device Id of the device
     * @param profileEnableStatus : Map of profile enable status
     */
    void setProfileEnableStatusToDlm(String deviceId,
                                          HashMap<Integer, Boolean> profileEnableStatus);


    /**
     * @brief Method for check MultiPhoneSupport Enable/Disable
     * @return boolean : True if MultiPhone support enable otherwise false
     */
    boolean isMultiPhoneSupportEnabled();

    /**
     * @brief This method will fetch the all deviceSettings stored in the DB
     * @return ArrayList&lt;DeviceData&gt; : ArrayList for DeviceData
     */
    ArrayList<DeviceData> getAllDeviceSettings();

    /**
     * @brief Checks current state of system
     * @return true if current system state is SLEEP/STANDBY
     */
    boolean isSystemSleepOrStandby();

    /**
     * @brief Method used to set current bonding device.
     * @param address : MAC address of bonding device
     */
    void setCurrentBondingDevice(String address);

    /**
     * @brief Method used to notify pairing failure status
     * @param status : Status
     * @param deviceData : Instance of DeviceData
     */
    void notifyPairingFailureStatus(int status, DeviceData deviceData);

    /**
     * @brief Method used to update PBAP profile status
     * @param connectionStatus : connection status
     * @param deviceId : Device Id
     */
    void updatePbapProfileStatus(int connectionStatus, String deviceId);

    /**
     * @brief This method will set the last active state
     * @param deviceId : Device Id of the device
     * @param profile : profile of connected/disconnected device
     * @param state : int - Active state
     */
    void setLastActiveState(String deviceId, int profile, int state);

    /**
     * @brief Method used to get global dndn status
     * @return boolean : Status
     */
    boolean getGlobalDndStatusForDevice();

    /**
     * @brief Method used to start projection with deviceId
     * @param deviceId : device id
     * @param profile : profile type
     */
    void startProjectionWithId(int deviceId, int profile);

    /**
     * @brief Method used to check whether the E call is in progress
     * @param status : true when E call is on going
     */
    void setECallIsInProgress(boolean status);

    /**
     *  @brief Method to perform change the profile enable/disable status on the basis of deviceId
     *  @param deviceId : Device address from DeviceData
     *  @param profileType : Profile type of Device
     *  @param enableStatus : profile enabled or not
     *  @param isFromSettings : true is it is called from settings screen
     */
    void changeProfileEnableStatus(String deviceId, int profileType, boolean enableStatus,
                                   boolean isFromSettings);

    /**
     * @brief Method used to get market area
     * @return  int : return the current market area
     */
    int getMarketType();

    /**
     * @brief Method used to start auto connection
     * @param profile : int - profile type
     * @param connectionStatus : Boolean - status received
     */
    void startAutoConnection(int profile, int connectionStatus);

    /**
     * @brief Method used to clear Excluded list
     */
    void clearExcludedList();

    /**
     * @brief Method returns connected list
     * @param profile : Connection profile
     * @return : List&lt;DeviceData&gt;
     */
    List<DeviceData> getConnectedDeviceList(int profile);

    /**
     * @brief Method for stop Projection.
     * @param deviceData : Device information.
     * @param profile : Profile type DeviceConstants.PROFILE_ANDROID_AUTO,
     *                  DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.PROFILE_CAR_LIFE
     */
    void stopProjection(DeviceData deviceData, int profile);

    /**
     * @brief Function used to change the perform connection state change
     * @param deviceId : Device id whose function icon state needs to be changed
     * @param functionType : Function type which needs to connect or disconnect
     * @param functionState : Function icon state, can have values
     *        DeviceConstants.FUNCTION_STATE_CONNECT: User wants to connect to the specific function
     *        DeviceConstants.FUNCTION_STATE_DISCONNECT: User wants to disconnect from the
     *                                             specific function
     * @param isManualChange : Used to identify the connection status whether manual or not
     */
    void performChangeProfileConnectionState(String deviceId, int functionType,
                                             int functionState, boolean isManualChange);

    /**
     * @brief Clear Last Projection Active device
     */
    void clearLastActiveProjectionDevice();

    /**
     * @brief Method to notify HMI about USB device attachment
     * @param deviceData : Instance of DeviceData
     */
    void notifyUsbDeviceAttached(DeviceData deviceData);

    /**
     * @brief Checks whether a deviceId is present in excluded list for auto-connection
     * @param deviceId : BT address of a device
     * @return true if device is present in excluded list
     */
    boolean isAddedToExcludedList(String deviceId);

    /**
     * @brief method used to notify connection lost popup based on profiles
     * @param value : based on connected profiles hfp and a2dp
     * @param isClr : used to clear hfpdata
     * @param deviceName : device name
     * @param disName : device name
     */
    void notifyConnLostPopup(String value, boolean isClr, String deviceName, String disName);

    /**
     * @brief Method used to set HMI screen transition.
     * @param status : status for the same.
     */
    void setScreenTransitionStatus(boolean status);

    /**
     * @brief Method used to add device id to exclusion list
     * @param deviceId : String - Id of the excluded device
     * @param state : Connection state
     */
    void addToExcludedList(String deviceId, int state);

    /**
     * @brief Method used to check whether the E call is in progress
     * @return boolean : returns true if E call is active.
     */
    boolean getIsECallInProgress();

    /**
     * @brief Method used to set Wired info data during eCall.
     * @param deviceInfo : Instance of DeviceInformation.
     */
    void setWiredDeviceInfoEcall(DeviceInformation deviceInfo);

    /**
     * @brief Method to request projection for a device
     * @param deviceInformation : DeviceData for requesting projection
     */
    void requestProjectionDirectly(DeviceInformation deviceInformation);

    /**
     * @brief Method used to turn on location mode.
     */
    void turnOnLocationMode();

    /**
     * @brief Method to set the HU Name to DB
     * @param huName : HU Device name
     */
    void setHuName(String huName);

    /**
     * @brief Method to get the HU Name from DB
     * @return String : HU device name
     */
    String getHuName();

    /**
     * @brief Method used to identify auto connection of HFP or A2DP
     * @param isHfpOrA2dpAutoConnection : True if the request is HFP or A2DP auto connection otherwise false
     */
    void setIsHfpOrA2dpAutoConnection(boolean isHfpOrA2dpAutoConnection);

    /**
     * @brief Method used to execute the operations when BOND_NONE received from AOSP
     * @param device : device whose NOND_NONE received
     * @param deviceData : DeviceData of the device whose NOND_NONE received
     * @param deviceId : Device Address of the device whose NOND_NONE received
     * @param intent : intent
     */
    void executeForStateBondNone(BluetoothDevice device, DeviceData deviceData, String deviceId, Intent intent);

    /**
     * @brief Method used to notify pairing success status to HMI after 20 sec timeout.
     * @param btAddress : Bluetooth device id.
     */
    void notifyPairingSuccessAfterTimeout(String btAddress);

    /**
     * @brief Method to update supporting profiles if any capability changed
     * @param deviceInfo : Instance of DeviceInformation.
     */
    void updateSupportingProfiles(DeviceInformation deviceInfo);
}
