/**
 * @file      IDeviceDetailsModel.java
 * @brief     Interface class used to get device details from presenter to
 *            model and vice versa.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief This is an model interface class used to get device details from presenter to
 *        model and vice versa.
 */
public interface IDeviceDetailsModel {
    /**
     * @brief Method used to set device connection status change listener object.
     * @param listener : Model interface reference to update device details from model to
     *                  presenter.
     */
    void setConnectionChangeListener(IConnectionChange listener);

    /**
     * @brief Method used to set active phone change listener object.
     * @param listener : Model interface reference to update device details from model to
     *                  presenter.
     */
    void setActivePhoneChangeListener(IActivePhoneChange listener);

    /**
     * @brief Method used to set device favorite status change listener object.
     * @param listener : Model interface reference to update device favorite details from model to
     *                  presenter.
     */
    void addFavoriteDeviceChangedListener(IFavoriteStatusChange listener);

    /**
     * @brief Method used to set profile status change listener object.
     * @param listener : Model interface reference to update device profile details from model to
     *                  presenter.
     */
    void addProfileStatusChangedListener(IDeviceProfileDetailsModel listener);

    /**
     * @brief Function used to add listener from connected device.
     */
    void addListener();

    /**
     * @brief Method used to check the device connection status.
     * @return status : False if any device is in connecting or disconnecting state else returns
     *         true.
     */
    boolean isNotIntermediateConnectionStatusForAnyDevice();

    /**
     * @brief Function used to remove listener from connected device.
     */
    void removeListener();

    /**
     * @brief Method used to update the siri status change to model.
     * @param status :contains siri eyes free mode available information.
     */
    void setSiriStatus(boolean status);

    /**
     * @brief Method used to resetBindRequest status.
     */
    void resetBindRequestStatus();

    /**
     * @brief Method used to notify bond state changed as Bond bonded
     * @param deviceId : Device Id of bond bonded device
     */
    void notifyBondBonded(String deviceId);

    /**
     * @brief Method used to set phone screen showing status.
     * @param status : showing status.
     */
    void setPhoneScreenShowing(boolean status);

    /**
     * @brief Method used to check whether the phone module is showing or not.
     * @return boolean : Status for showing the screen.
     */
    boolean isPhoneScreenShowing();

    /**
     * @brief Overridden function used to get paired device list.
     * @return List&lt;DeviceData&gt; : Returns the paired device list
     */
    List<DeviceData> getPairedDeviceList();

    /**
     * @brief Overridden function used to get paired device list.
     * @return Map&lt;String, DeviceData&gt; : Returns the paired device list
     */
    Map<String, DeviceData> getPairedDevicesListMap();

    /**
     * @brief Overridden function used to update paired device list.
     */
    void updatePairedDeviceList();

    /**
     * @brief Overridden function used to update paired device list on device data status change.
     * @param deviceData : Instance of DeviceData.
     */
    void updatePairedDeviceListOnDeviceDataChange(DeviceData deviceData);

    /**
     * @brief Function used to switch to device discovery mode screen.
     */
    void startDiscoveryMode();

    /**
     * @brief Function used to start device search
     */
    void startDeviceSearch();

    /**
     * @brief Function used to cancel device search
     * @param closeButtonStatus : true if called on close button click
     */
    void cancelDiscovery(boolean closeButtonStatus);

    /**
     * @brief Function used to create bond
     */
    void createBond(String deviceId);

    /**
     * @brief Function used to switch to device manager home screen after pairing success or failure
     * @param requestAutoConnection : boolean to request autoconnection
     */
    void stopDiscoveryMode(boolean requestAutoConnection);

    /**
     * @brief Function used to enable the discovery mode of device.
     */
    void enableDiscoveryMode();

    /**
     * @brief Function used to disable the discovery mode of device.
     * @param requestAutoConnection : boolean to request autoconnection
     */
    void disableDiscoveryMode(boolean requestAutoConnection);

    /**
     * @brief Function used to get head unit device name.
     * @return String : head unit device name
     */
    String getHeadUnitDeviceName();

    /**
     * @brief Function used to stop pairing of device.
     * @param requestAutoConnection : boolean to request autoconnection
     */
    void stopPairing(boolean requestAutoConnection);

    /**
     * @brief Function used to get the paired device name.
     * @return String : paired device name.
     */
    String getPairedDeviceName();

    /**
     * @brief Function used to get the paired device details.
     * @return DeviceData : paired device details.
     */
    DeviceData getCurrentPairedDeviceData();

    /**
     * @brief Function used to get the replace requested device Id.
     * @return String: Replace requested device Id
     */
    String getIdRequestedForDisconnect();

    /**
     * @brief Overridden function used to reset the disconnection requested device Id.
     */
    void resetDisconnectRequestedId();


    /**
     * @brief Overridden function used to register tune knob according to the screen displayed.
     * @param registerTuneKnob : tune knob subscription status
     */
    void registerForTuneKnobEvents(boolean registerTuneKnob);


    /**
     * @brief Function used to send SSP pairing request accept status.
     */
    void pairingSspAccept();

    /**
     * @brief Function used to send SSP pairing request reject status.
     */
    void pairingSspReject();

    /**
     * @brief Function used to notify ssp current state value.
     * @param currentState : to identify the current state is ssp cancel or not
     */
    void setCurrentState(boolean currentState);

    /**
     * @brief Function used to get current state value.
     * @return boolean : current state.
     */
    boolean getCurrentState();

    /**
     * @brief Method used to keep the lastviewed screen id.
     * @param lastViewedScreenId : Lastviewed screen id.
     */
    void setLastViewedScreen(int lastViewedScreenId);

    /**
     * @brief Method used to get the lastviewed screen id.
     * @return int : return lastviewed screen id.
     */
    int getLastViewedScreen();

    /**
     * @brief Function returns the number of favorite devices.
     * @return int : Return the number of favorite devices.
     */
    int getFavoriteDeviceCount();

    /**
     * @brief Function used to replace the connected device.
     * @param deviceIdToDisconnect : Contains the deviceId which is to be disconnected.
     * @param deviceIdToConnect : Contains the deviceId which is to be connected.
     * @param profile : The profile for which connected devices to be obtained.
     */
    void replaceConnectedDevice(String deviceIdToDisconnect, String deviceIdToConnect, int profile);

    /**
     * @brief This method is used to forcefully display the icon status as disconnect.
     * @param deviceId : Contains the device Id need to force display as disconnect.
     */
    void displayForceDisconnect(String deviceId);

    /**
     * @brief Function used to get connected devices.
     * @param profile : Contains the Bluetooth profile
     * @return List&lt;DeviceData&gt; : Return the device data list
     */
    List<DeviceData> getConnectedDevices(int profile);

    /**
     * @brief Function used to get connected devices from service.
     * @param profile : Contains the Bluetooth profile
     * @return List&lt;DeviceData&gt; : Return the device data list
     */
    List<DeviceData> getConnectedDevicesFromService(int profile);

    /**
     * @brief Method used to get the carlife supported devices
     * @return List : carlife devices
     */
    List<DeviceData> getCarLifeSupportedDevices();

    /**
     * @brief Function used to get the connected enabled devices list
     * @param  profile : to identify the connected device.
     * @return List&lt;DeviceData&gt; : Connected device list.
     */
    List<DeviceData> getConnectedEnabledDevices(int profile);

    /**
     * @brief Method for add or remove user connected devices
     * @param deviceId : represents device id
     * @param status : represents status
     */
    void userConnectedDevices(String deviceId, boolean status);

    /**
     * @brief Function used to get the favorite devices list Ids.
     * @return List&lt;String&gt; : Returns the device id of favorite devices.
     */
    List<String> getFavoriteDeviceListIds();

    /**
     * @brief Function used to set the favorite device.
     * @param favoriteIndex : Contains the favorite index.
     * @param deviceId : Contains the deviceId.
     */
    void setFavoriteDevice(int favoriteIndex, String deviceId);

    /**
     * @brief Method used to set paired device data.
     * @param pairedDeviceData : Paired device details.
     */
    void setPairedDeviceData(DeviceData pairedDeviceData);

    /**
     * @brief Method used to set pairing progressing device Id.
     * @param pairingDeviceId : Pairing device Id.
     */
    void setPairingDeviceId(String pairingDeviceId);

    /**
     * @brief Method used to get pairing progressing device Id.
     * @return String : Return pairing progressing device Id.
     */
    String getPairingDeviceId();

    /**
     * @brief Function used to set the pairing status.
     * @param isPairing : Used to identify the pairing scenario or not
     */
    void setPairingStatus(boolean isPairing);

    /**
     * @brief Function used to get the device data which is to be connected.
     * @return boolean : Return the device data which is to be connected.
     */
    DeviceData getDeviceDataToConnect();

    /**
     * @brief Function used to set the device data which is to be connected.
     * @param deviceData : Contains the device data which is to be connected.
     */
    void setDeviceDataToConnect(DeviceData deviceData);

    /**
     * @brief Function used to get the pairing status.
     * @return boolean : Return the pairing status.
     */
    boolean getPairingStatus();

    /**
     * @brief Function used to get the popup display Status of Device Discovery Popup.
     * @return boolean : Return the popup display status.
     */
    boolean getDisplayStatus();

    /**
     * @brief Function used to set the popup display Status of Device Discovery Popup.
     * @param  status : contains the status of popup displayed.
     */
    void setDisplayStatus(boolean status);

    /**
     * @brief Function used to set the screen Id of connection requested screen.
     * @param screenId : Contains the screen Id of connection requested screen.
     */
    void setConnectionRequestedScreenId(int screenId);

    /**
     * @brief Function used to get the screen Id of connection requested screen.
     * @return int : Return the screen Id of connection requested screen.
     */
    int getConnectionRequestedScreenId();

    /**
     * @brief Function used to get the sorted devices list.
     * @return List&lt;String&gt; : Sorted device list.
     */
    List<String> getSortedDeviceList();

    /**
     * @brief Function used to get the device list.
     * @return List&lt;ListData&gt; : Device list.
     */
    List<ListData> getDevicesList();

    /**
     * @brief Method to update connected devices.
     * @param phoneData : Instance of PhoneData.
     */
    void updateConnectedProfiles(PhoneData phoneData);

    /**
     * @brief Function used to change the profile state
     * @param deviceId : ID of the device
     * @param functionType : The type of the function Phone/Media/Projection
     * @param state : Status of the profile
     */
    void changeFunctionIconState(String deviceId, int functionType, int state);

    /**
     * @brief Function used to change the profile state
     * @param deviceId : ID of the device
     * @param functionType : The type of the function Phone/Media/Projection
     * @param state : Status of the profile
     * @param isManualChange : Used to identify the connection status whether manual or not
     */
    void deviceConnectionStatusChange(String deviceId, int functionType, int state,
                                      boolean isManualChange);

    /**
     * @brief This method is used get the connected device details.
     * @param deviceId : Device id of connected device.
     * @return DeviceData : Device details
     */
    DeviceData getConnectedDeviceDetails(String deviceId);

    /**
     * @brief This method is used get the enable status of device.
     * @param deviceId : Contains the device Id
     * @return boolean : Return the HFP profile's enable status.
     */
    boolean getDeviceHfpEnableStatus(String deviceId);

    /**
     * @brief This method is used get the connection state from deviceId
     * @param deviceId : Contains the device Id
     * @param functionType : Profile type
     * @return int : Return the connection status.
     */
    int getConnectionStatusFromDeviceId(String deviceId, int functionType);

    /**
     * @brief Function used to set Active phone.
     * @param deviceId : Device Address.
     */
    void setActivePhone(String deviceId);

    /**
     * @brief Function used to get Active phone.
     * @return String : Device Address.
     */
    String getActivePhone();

    /**
     * @brief Function used to set Inquiry dialog shown status.
     * @param status : Inquiry dialog shown status.
     */
    void setInquiryDialogStatus(boolean status);

    /**
     * @brief Function used to get Inquiry dialog shown status.
     * @return Boolean : Inquiry dialog shown status.
     */
    boolean isInquiryDialogShowing();

    /**
     * @brief Method to get vehicle model
     * @return int : Vehicle model will be returned.
     */
    int getVehicleModel();

    /**
     * @brief Method to get vehicle variant
     * @return int : Returns value Nafta/Non-Nafta
     */
    int getVehicleVariant();

    /**
     * @brief Function used to set multi phone support status.
     * @param multiPhoneStatus : Status of multi phone support
     */
    void setMultiPhoneSupport(boolean multiPhoneStatus);

    /**
     * @brief Function used to set multi phone support status.
     * @return multiPhoneStatus : returns multi phone support status
     */
    boolean getMultiPhoneSupport();

    /**
     * @brief This method is used get the connection status of device.
     * @param deviceId : Device id of connected device.
     * @return DeviceData : Device details
     */
    DeviceData getDeviceConnectionStatus(String deviceId);

    /**
     * @brief This method is used set the connection requested device information.
     * @param deviceId : Device Id of connected requested device.
     * @param profileType : Profile type of connected requested device.
     */
    void setConnectionRequestedDevice(String deviceId, int profileType);

    /**
     * @brief This method is used get the connection requested device information.
     * @return HashMap&lt;Integer, String&gt; : Returns the HashMap of connection requested device.
     */
    HashMap<Integer, String> getConnectionRequestedDevice();

    /**
     * @brief This method is used get the connected device in sorted order.
     * @param profileType : Type of connected profile
     * @return List&lt;String&gt; : Sorted device list
     */
    List<String> getSortedConnectedDevices(int profileType);

    /**
     * @brief Function used to get the supporting profile status of corresponding profile type.
     * @param deviceData : Contains the selected device details.
     * @param profileType : Contains the profile type.
     * @return boolean : Returns the supporting status of corresponding profile type.
     *                  If that profile type supports, then return true.
     *                  Otherwise false.
     */
    boolean getProfileSupportingStatus(@Nullable DeviceData deviceData, int profileType);

    /**
     * @brief Function used to notify ssp previous state value.
     * @param previousState : to identify the previous state is ssp cancel or not
     */
    void setPreviousState(int previousState);

    /**
     * @brief Function used to get previous state value.
     * @return int : previous state.
     */
    int getPreviousState();

    /**
     * @brief This method is used for setting selected device id.
     * @param deviceId : Represents the device id.
     */
    void setUserSelectedId(String deviceId);

    /**
     * @brief Method used for getting the market Type.
     * @return int : Returns the type of market.
     */
    int getMarketArea();

    /**
     * Method to cancel bonding
     */
    void cancelBonding();

    /**
     * @brief Method used to set device previous connection state
     * @param connectionStatus : device previous connnection status
     */
    void setDevicePreviousConnectionStatus(boolean connectionStatus);

    /**
     * @brief Method used to get device previous connection state.
     * @return boolean : connection status.
     */
    boolean getDevicePreviousConnectionStatus();

    /**
     * @brief Method used to set personal account status change listener object.
     * @param listener : Model interface reference to update status changes from model to
     *                   presenter.
     */
    void setPersonalActStatusChangeListener(IPersonalActStatusChange listener);

    /**
     * @brief Method used to change "Add Device" button state
     * @return boolean : If button state is true then enable "Add device" button otherwise disable.
     */
    boolean getAddDeviceButtonState();

    /**
     * @brief This method request to play bonk tone.
     */
    void playBonkTone();

    /**
     * @brief This method request to play rejection tone on disabled button click.
     */
    void playRejectionTone();

    /**
     * @brief Function used to set the pairing status.
     * @param isPairing : Used to identify the pairing scenario or not
     */
    void setDevicePairStatus(boolean isPairing);

    /**
     * @brief Method to get dnd status for a given device.
     * @param deviceId : represents the device id
     * @return boolean : returns dnd status.
     */
    boolean getDndStatus(String deviceId);

    /**
     * @brief Method to get device discovery popup display status.
     * @param displayStatus : display status.
     */
    void setDiscoveryPopupDisplayStatus(int displayStatus);

    /**
     * @brief Method used to get the deviceData from deviceId.
     * @param deviceId : device id for the same.
     * @return DeviceData : Device data object
     */
    DeviceData getDeviceDataFromDeviceId(String deviceId);

    /**
     * @brief Method to get Projection status.
     * @return boolean : returns Projection status.
     */
    boolean isAnyProjectionActive();

    /**
     * @brief Method to check if any AA/CP is in connected or connecting state.
     * @return boolean : returns projection status.
     */
    boolean isAnyAaCpActiveOrConnecting();

    /**
     * @brief Method to get carlife Projection status.
     * @return boolean : returns Projection status.
     */
    boolean isCarlifeProjectionActive();

    /**
     * @brief Method used to set projection status
     * @param deviceId : DeviceId for the same.
     * @param profile : Profile .
     * @param state : State of the profile.
     */
    void setProjectionStatus(String deviceId, int profile, int state);

    /**
     * @brief Method used to set default dnd message when the language is changed
     * @param deviceData : Device data
     */
    void setAutoReplyMessageForLanguageChange(DeviceData deviceData);

    /**
     * @brief Method used to get siri eyes status
     * @return  : siri eyes free status
     */
    boolean getSiriStatus();

    /**
     * @brief Method used to get call status
     * @param callDataList : list of call data
     */
    void callStatusChanged(List<CallData> callDataList);



    /**
     * @brief Method to get the E call status
     * @return int : returns the current E-call status.
     */
    int getECallStatus();


    /**
     * @brief Method to get the TBM E call status
     * @return int : returns the current Tbm call status.
     */
    int getTbmCallStatus();

    /**
     * @brief Method to get the TBM E call type
     * @return int : returns the current Tbm call type.
     */
    int getTbmCallType();

    /**
     * @brief Method to get the E call type
     * @return int : returns the current E-call type.
     */
    int getEcallType();

    /**
     * @brief Method to get show the "Function not Available" popup
     * @param module : represents the module in which this api is called.
     */
    void showFunctionNotAvailablePopup(int module);

    /**
     * @brief Method to get device manager started status.
     * @return Boolean : returns true, if binding is successful
     */
    boolean isDeviceManagerStarted();

    /**
     * @brief Method used to BT on status for HMI
     * @return Boolean : returns true, if BT is ON
     */
    boolean getBtStatusForHmi();

    /**
     * @brief Method used to update the deviceDataStatus change manually.
     * @param deviceData : Instance of DeviceData.
     */
    default void updateDeviceDataStatusChange(DeviceData deviceData) {
        //Do nothing
    }

    /**
     * @brief Method used to reset pairing progress status so that auto-connection happen properly.
     */
    void resetPairingProgressStatus();

    /**
     * @brief Checks if any projection is active in this device
     * @param deviceId : Id of device
     * @return boolean : true if projection is active
     */
    boolean isProjectionActiveForDevice(int deviceId);

    /**
     * @brief Method used for updating DND status forcefully.
     */
    void checkAndNotifyGlobalDndByForce();

    /**
     * @brief Function used to set Menubar icon highlight and launch DM
     * @param packageName : indicates the package name
     */
    void launchDeviceManager(String packageName);

    /**
     * @brief Function used to set DM Phone bind status
     * @param bindStatus : bind status
     */
    void setDmPhoneBindStatus(boolean bindStatus);

    /**
     * @brief Method to set Add device button enable/disable status.
     * @param enableStatus : enable status of Add device button
     */
    void setAddDeviceButtonState(boolean enableStatus);

    /**
     * @brief This is an model interface class used to update device details from model to
     *        presenter and vice versa.
     */
    interface IConnectionChange {
        /**
         * @brief Function used to check the discovery of device.
         * @param discoveryStatus : Device discovery status.
         */
        void onDiscoveryModeChanged(boolean discoveryStatus);

        /**
         * @brief Function used to get the pairing status of connecting device.
         * @param status : Device pairing status.
         */
        void onPairingStatusChanged(int status);

        /**
         * @brief Function used to update the SSP pairing request screen.
         * @param pairCode : SSP pair-code from service.
         */
        void onSspPairRequest(int pairCode);

        /**
         * @brief This method is used for handling the device data status change event from service.
         *@param deviceData : Instance of DeviceData.
         */
        void onDeviceDataStatusChanged(DeviceData deviceData);

        /**
         * @brief This method is used for handling the supported profile list change event
         *        from service.
         *@param deviceData : Instance of DeviceData.
         */
        void onSupportedProfileListChanged(@NonNull DeviceData deviceData);

        /**
         * @brief This method is used for handling the paired device list change event from service.
         *@param deviceDataList : Paired device list.
         */
        void onPairedDeviceListChanged(List<DeviceData> deviceDataList);

        /**
         * @brief Function used to notify the sorted device list changes.
         * @param sortedDeviceList : Hold the favorite device list.
         */
        void onSortedDeviceListChanged(List<String> sortedDeviceList);

        /**
         * @brief Method used to update device list.
         */
        void updateDeviceList();

        /**
         * @brief This method is used for handling the connection status change event from service.
         *@param deviceData : Represents the DeviceData.
         */
        void onAudioGatewayStateChanged(DeviceData deviceData);

        /**
         * @brief This method is used for handling multi phone status change event from service.
         * @param status : Represents the multi phone status.
         */
        void onMultiPhoneStatusChanged(boolean status);

        /**
         * @brief This method is used on Bluetooth Discovery Finished call back
         * @param deviceDataList : List of found device list.
         */
        void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList);

        /**
         * @brief This method is used on Bluetooth Device Found
         * @param foundDeviceList : List of found device list.
         */
        void onBluetoothDeviceFound(List<DeviceData> foundDeviceList);

        /**
         * @brief Method used notify bluetooth device capabilities updated
         * @param deviceId : Device MAC address.
         * @param profile : Projection profile
         */
        void showProjectionEnablePopup(String deviceId, int profile);

        /**
         * @brief Method used to change "Add Device" button state
         * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
         */
        void onAddDeviceButtonStateChanged(boolean enableStatus);

        /**
         * @brief Function to notify application stop status to HMI
         * @param stopStatus : Represents the application stop status.
         */
        void notifyOnAppStopStatus(boolean stopStatus);

        /**
         * @brief Function to notify btDevice capabilities change
         * @param deviceId : deviceId
         */
        void onBtDeviceCapabilitiesChanged(String deviceId);

        /**
         * @brief Show popup to disconnect current projection
         * @param popupOkEventStatus : Next action after OK click in popup
         * @param bundle : bundle with popup data
         */
        void showProjectionDisconnectionPopup(int popupOkEventStatus, Bundle bundle);

        /**
         * @brief  Overridden function used to check if Projection switch connection popup is already showing for the
         *         same device.
         * @return boolean : Represents if same popup is already showing or not
         */
        boolean isProjectionSwitchPopupShowing();

        /**
         * @brief Method used for notifying tbm call state change.
         * @param eCallStatus : Represents the E call status.
         */
        void notifyTbmCallStateChanged(int eCallStatus);

        /**
         * @brief Method used to notify BTSA source switch to media.
         */
        void notifySourceSwitchToMedia();

        /**
         * @brief This method invoked when any device is deleted from HU
         * @param deviceId : represents the device id of deleted device .
         * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
         * @param deviceData : represents the device data of deleted device .
         */
        void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData);

        /**
         * @brief Notification to set highlight to Menubar icon and launch DM
         * @param packageName : package name
         */
        void notifyMenuBarHighlight(String packageName);

        /**
         * @brief Method used to get package name on top activity changed.
         * @param packageName : package name
         */
        default void packageNameOnTopActivityChanged(String packageName) {

        }

        /**
         * @brief Method to notify screen off status changed.
         * @param screenOffStatus : screen off status.
         */
        default void notifyScreenOffStatusChanged(int screenOffStatus) {
            //Default
        }

        /**
         * @brief Method to notify any change in vehicle power state
         * @param powerState : represents the newly changed power state
         */
        default void onPowerStatusChanged(int powerState) {
            //Default
        }

        /**
         * @brief Method used for updating DND status forcefully.
         * @param dndStatus : Hold the global DND status value.
         */
        default void notifyForceDndStatusChanged(boolean dndStatus) {
            //Default
        }

    }

    /**
     * @brief This interface is used for handling the profile status change events.
     */
    interface IPersonalActStatusChange {
        /**
         * @brief This method is used to trigger when user profile changes.
         * @param updateStatus : User profile changes status value.
         */
        void onPersonalAccountStatusChanged(int updateStatus);

    }

    /**
     * @brief This interface is used for handling the active phone change events.
     */
    interface IActivePhoneChange {
        /**
         * @brief This method is used to trigger when active phone is disconnected
         * @param deviceId : Value of deviceId
         */
        void onActivePhoneChangeInDisconnection(String deviceId);

    }

    /**
     * @brief This method is used to get settings popup status.
     * @return boolean : Represents settings popup status.
     */
    boolean getSettingsPopupStatus();

    /**
     * @brief This function is triggered when settings popup changes.
     * @param status : settings popup status.
     */
    void setSettingsPopupStatus(boolean status);

    /**
     * @brief This method is used to set no phone connected popup display status.
     * @param displayStatus : represents display status
     */
    void setNoPhoneConnectedStatus(boolean displayStatus);

    /**
     * @brief This method is used to no phone connected popup status.
     * @return boolean : Represents no phone connected popup status.
     */
    boolean getNoPhoneConnectedStatus();

    /**
     * @brief This method is used to get contact info popup status.
     * @return boolean : Represents contact info popup status.
     */
    boolean getContactInfoPopupStatus();

    /**
     * @brief This function is triggered when contact info popup changes.
     * @param status : contact info popup status.
     */
    void setContactInfoPopupStatus(boolean status);

    /**
     * @brief Function to notify application stop status to HMI
     * @param stopStatus : Represents the application stop status.
     */
    void notifyOnAppStopStatus(boolean stopStatus);

    /**
     * @brief This method is used to get Avrcp connection status.
     */
    boolean getIsAvrcpConnected();

    /**
     * @brief This method is used to get A2dp connection status.
     */
    boolean getIsA2dpConnected();

    /**
     * @brief This method is used to set Avrcp connection status.
     * @param status : Represents the Avrcp status.
     */
    void setIsAvrcpConnected(boolean status);

    /**
     * @brief This method is used to get contact info popup status.
     * @param status : Represents the A2dp status.
     */
    void setIsA2dpConnected(boolean status);

    /**
     * @brief This method is used to set DeviceListDataForBtsa
     * @param deviceListDataForBtsa : Represents the device Id.
     */
    void setDeviceListDataForBtsa(String deviceListDataForBtsa);

    /**
     * @brief This method invoked to remove least used device
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    void performClickYesMaxPaired(String deviceId, boolean isWired);

    /**
     * @brief This method invoked so that newly paired device is not added
     *        and least used device is not removed
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    void performClickNoMaxPaired(String deviceId, boolean isWired);

    /**
     * @brief This method is used to set siri not available popup display status.
     * @param siriStatus : represents siri status
     */
    void setSiriNotAvailableStatus(boolean siriStatus);

    /**
     * @brief Overridden function to siri not available popup display status.
     * @return boolean : true if siri not available popup displayed else false
     */
    boolean getSiriNotAvailableStatus();

    /**
     * @brief Method to check if profile is active in any device
     * @param profile : Profile to check active status
     * @return boolean : true if profile is active in any device.
     */
    boolean isAnyDeviceActiveForProfile(int profile);

    /**
     * @brief Method used to set global DND status forcefully.
     * @param status : Represents the global DND status.
     */
    void setGlobalDndForceStatus(boolean status);

    /**
     * @brief Method used to update global DND status.
     * @param status : Represents the global DND status.
     */
    void updateGlobaDndStatus(boolean status);

    /**
     * @brief Returns the global DND status.
     * @return boolean : Returns the global DND status.
     */
    boolean getGlobalDndStatus();

    /**
     * @brief Method to check if any AA/CP is in connected state.
     * @return boolean : returns projection status.
     */
    boolean isAnyAaCpActive();

}
