/**
 * @file        IDeviceDetailsPresenter.java
 * @brief       Interface class to update Phone Device Details from presenter to views.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.IConfigurationChangedListener;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DeviceListFragment.IDeviceListViewListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DeviceSettingsFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DndSettingsListFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IBtStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IConnectionStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IFavoriteDeviceDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProfileDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ITopActivityChangeListener;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief This is an Interface presenter class used to get device details from presenter to
 *        views.
 */
public interface IDeviceDetailsPresenter {
    /**
     * @brief Overridden function used to get paired device list.
     * @return List&lt;DeviceData&gt; : Returns the paired device list
     */
    List<DeviceData> getPairedDeviceList();

    /**
     * @brief Function used to switch to device manager home screen.
     */
    void startDiscoveryMode();

    /**
     * @brief Function used to start device search
     */
    void startDeviceSearch(Context context);

    /**
     * @brief : Method to create bond to a perticular device
     * @param deviceId : Device id of the device
     */
    void createBond(String deviceId);

    /**
     * @brief Function used to cancel device search
     */
    void cancelDiscovery();

    /**
     * @brief Function used to close current popup
     */
    void closeCurrentPopup();

    /**
     * @brief Function used to switch to device manager home screen after pairing success or failure
     * @param requestAutoConnection : Boolean
     */
    void stopDiscoveryMode(boolean requestAutoConnection);

    /**
     * @brief Function used to enable the discovery mode of device.
     */
    void enableDiscoveryMode();

    /**
     * @brief Method to get is popup is active
     * @return true if popup is showing else false
     */
    boolean getIsPopupActive();

    /**
     * @brief Function used to disable the discovery mode of device.
     * @param requestAutoConnection : boolean to request autoconnection
     */
    void disableDiscoveryMode(boolean requestAutoConnection);

    /**
     * @brief Function used to add listener from connected device.
     */
    void addListener();

    /**
     * @brief Function used to remove listener from connected device.
     */
    void removeListener();

    /**
     * @brief Function used to notifyStatus screen change to success screen.
     */
    void paringSuccess();

    /**
     * @brief Function used to get the head unit device name.
     * @return String : head unit device name.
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
     * @return DeviceData : paired device data.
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
     * @brief Function used to notify screen change to favorite screen.
     */
    void makePhoneAsFavoriteScreen();

    /**
     * @brief Function used to get the SSP pair code.
     * @return int : SSP pair code.
     */
    int getSspPairCode();

    /**
     * @brief Function used to send SSP pairing request accept status.
     */
    void pairingSspAccept();

    /**
     * @brief Function used to resetBindRequest status.
     */
    void resetBindRequestStatus();

    /**
     * @brief Function used to send SSP pairing request reject status.
     */
    void pairingSspReject();

    /**
     * @brief Function used to notify current state value.
     * @param currentState : to identify the current state is ssp pairing cancel or not
     */
    void setCurrentState(boolean currentState);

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
     * @brief Function used to get the connected devices list
     * @param  profile : to identify the connected device.
     * @return List&lt;DeviceData&gt; : Connected device list.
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
     * @brief Overridden function used to get paired device list.
     * @return Map&lt;String, DeviceData&gt; : Returns the paired device list
     */
    Map<String, DeviceData> getPairedDevicesListMap();

    /**
     * @brief Overridden function used to get profile connection status.
     * @return boolean : Returns profileconnected or not
     */
    boolean checkProfileIsConnected(String deviceId, int profile);

    /**
     * @brief Function used to get the favorite device list Ids.
     * @return List&lt;String&gt; : Returns the device id of favorite devices.
     */
    List<String> getFavoriteDeviceListIds();

    /**
     * @brief Method used to set paired device data.
     * @param pairedDeviceData : Paired device details.
     */
    void setPairedDeviceData(DeviceData pairedDeviceData);

    /**
     * @brief Function used to set the favorite device.
     * @param favoriteIndex : Contains the favorite index.
     * @param deviceId : Contains the deviceId.
     */
    void setFavoriteDevice(int favoriteIndex, String deviceId);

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
     * @brief Function used to check whether the replace device connection needed or directly
     *        connect
     * @param deviceData : Contains the device details
     * @param isPairing : Used to identify the pairing scenario
     * @param screenId : The screenId from where the request for connection is received.
     * @param isUserInteracted : Contains the user interaction details.
     */
    void decideConnectionProcess(DeviceData deviceData, boolean isPairing, int screenId,
                                 boolean isUserInteracted);

    /**
     * @brief Method for add or remove user connected devices
     * @param deviceId : represents device id
     * @param status : represents status
     */
    void userConnectedDevices(String deviceId, boolean status);

    /**
     * @brief Method used to set Start Projection need to show status.
     * @param isStartProjectionNeedToShow : Contains the Start Projection need to show status.
     */
    void setStartProjectionNeedToShowStatus(boolean isStartProjectionNeedToShow);

    /**
     * @brief Function used to get Start Projection need to show status.
     * @return boolean : Contains the Start Projection need to show status.
     */
    boolean getStartProjectionNeedToShowStatus();

    /**
     * @brief Function used to handle on click event of profile connection option.
     * @param listData : Contains the selected list item details.
     * @param deviceData : Contains the device details.
     * @param screenId : The screenId from where the request for connection is received.
     */
    void handleProfileConnectionOnClick(@NonNull ListData listData, @NonNull DeviceData deviceData,
                                        int screenId);

    /**
     * @brief Function used to notify the decide profile connection type screen change.
     */
    void decideConnectionType();

    /**
     * @brief Function used to decide the favorite screen.
     * @param deviceData : Contains the device details
     */
    void decideFavorite(DeviceData deviceData);

    /**
     * @brief Function used to set the pairing status.
     * @param isPairing : Used to identify the pairing scenario or not
     */
    void setPairingStatus(boolean isPairing);

    /**
     * @brief Function used to get the pairing status.
     * @return boolean : Return the pairing status.
     */
    boolean getPairingStatus();

    /**
     * @brief Function used to get the popup Display status of Device Discovery Popup.
     * @return boolean : Return the popup Display status.
     */
    boolean getDisplayStatus();


    /**
     * @brief Overridden function used to register tune knob according to the screen displayed.
     * @param registerTuneKnob : tune knob subscription status
     */
    void registerForTuneKnobEvents(boolean registerTuneKnob);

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
     * @brief The function is to add the view.
     * @param deviceDetailsView : Devices details view class reference with device details interface.
     */
    void addView(IDeviceDetailsView deviceDetailsView);

    /**
     * @brief The function is to add the favorite interface view.
     * @param favoriteDeviceDetailsView : Devices details view class reference
     *                                    with favorite device interface
     */
    void addFavoriteDeviceView(IFavoriteDeviceDetailsView favoriteDeviceDetailsView);

    /**
     * @brief The function is to add the profile details view.
     * @param profileDetailsView : Profile details view class reference
     *                                    with profile details interface
     */
    void addProfileDeviceView(IProfileDetailsView profileDetailsView);

    /**
     * @brief The function is to remove the profile details view.
     * @param profileDetailsView : Profile details view class reference
     *                                    with profile details interface
     */
    void removeProfileDeviceView(IProfileDetailsView profileDetailsView);

    /**
     * @brief The function is to remove the view.
     * @param deviceDetailsView : Device details view class interface object to be removed
     */
    void removeView(IDeviceDetailsView deviceDetailsView);

    /**
     * @brief The function is to remove the favorite interface view.
     * @param favoriteDeviceDetailsView : Favorite device view class interface object to be removed
     */
    void removeFavoriteDeviceView(IFavoriteDeviceDetailsView favoriteDeviceDetailsView);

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
     * @brief This method is used to forcefully display the icon status as disconnect.
     * @param deviceId : Contains the device Id need to force display as disconnect.
     */
    void displayForceDisconnect(String deviceId);

    /**
     * @brief This method is used for handling the device data status change event from service.
     * @param deviceData : Instance of DeviceData.
     */
    void onDeviceDataStatusChanged(DeviceData deviceData);

    /**
     * @brief This method is used for show popup For Disable COM
     * @param context : Instance of DeviceData.
     * @param deviceData : Instance of DeviceData.
     * @param functionType : Represents function type.
     */
    void showPopupForDisableCom(Context context, DeviceData deviceData, int functionType);

    /**
     * @brief This method is used to handle the connected device details events
     * @param deviceData : Instance of device data contains connected device details
     */
    void onAudioGatewayStateChanged(DeviceData deviceData);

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
     * @brief This function returns the number of connected devices.
     * @param profile : The profile for which connected devices to be obtained.
     * @return int : Return the number of connected devices.
     */
    int getConnectedDeviceCount(int profile);

    /**
     * @brief This function returns the number of connected enabled devices.
     * @param profile : The profile for which connected devices to be obtained.
     * @return int : Return the number of connected devices.
     */
    int getConnectedEnabledDeviceCount(int profile);

    /**
     * @brief Function used to change the screen.
     * @param screenId : changed screen id
     */
    void changeScreen(int screenId);

    /**
     * @brief Function used to set multi phone support status.
     * @param multiPhoneStatus : multi phone support status
     */
    void setMultiPhoneSupport(boolean multiPhoneStatus);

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
     * @brief Function used to get TBM Ecall status.
     * @return int : TBM call status
     */
    int getTbmCallStatus();

    /**
     * @brief Function used to get TBM Ecall type.
     * @return int : TBM call type
     */
    int getTbmCallType();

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
     * @brief Method used to check the device connection status.
     * @return status : False if any device is in connecting or disconnecting state else returns
     *         true.
     */
    boolean isNotIntermediateConnectionStatusForAnyDevice();

    /**
     * @brief Method used to keep the previousViewed screen id.
     * @param previousViewedScreenId : previousViewed screen id.
     */
    void setPreviousViewedScreen(int previousViewedScreenId);

    /**
     * @brief Method used to get the previousViewed screen id.
     * @return int : return previousViewed screen id.
     */
    int getPreviousViewedScreen();

    /**
     * @brief This function returns the number of connected devices excludes from currently
     *        selected or paired device.
     * @param profile : The profile for which connected devices to be obtained.
     * @param deviceData : Contains the deviceData of selected or paired device.
     * @return int : Return the count of connected devices excluding the currently selected or
     *              paired device.
     */
    int getDevicesCountExcludeDeviceData(int profile, @NonNull DeviceData deviceData);

    /**
     * @brief This function returns the number of connected devices excludes from currently
     *        selected or paired device.
     * @param profile : The profile for which connected devices to be obtained.
     * @param deviceData : Contains the deviceData of selected or paired device.
     * @return List&lt;String&gt; : Return the count of connected devices excluding the currently selected or
     *              paired device.
     */
    List<String> getDevicesListExcludeDeviceData(int profile, @NonNull DeviceData deviceData);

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
     * @brief Method used for cancel bonding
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
     * @brief Makes the given device favorite
     * @param favouriteIndex : Index of favorite
     * @param isFromProjectionEnablePopup : true is if it is called from Projection
     *                                    enable popup OK button click
     */
    void makeFavourite(int favouriteIndex, boolean isFromProjectionEnablePopup);

    /**
     * @brief Function used to switch to pairing success screen.
     */
    void handleSuccessScreen();

    /**
     * @brief Method used to show confirmation popup screen.
     * @param context : Context of using class.
     * @param popupId : Represents the popup id.
     * @param deviceData : Contains the deviceData of selected or paired device.
     */
    void showConfirmationPopup(Context context, int popupId, DeviceData deviceData);

    /**
     * @brief Method is used get device name.
     * @param deviceId : device id of the phone.
     * @return String : returns device name.
     */
    String getPhoneName(String deviceId);

    /**
     * @brief Method used to get "Add device" button state.
     * @return boolean : if button state is true then enable "Add device" button otherwise disable.
     */
    boolean getAddDeviceButtonState();

    /**
     * @brief This method request to play bonk tone.
     */
    void playBonkTone();

    /**
     * @brief This method request to play rejection tone.
     */
    void playRejectionTone();

    /**
     * @brief Method to get dnd status for a given device.
     * @param deviceId : represents the device id
     * @return boolean : returns dnd status.
     */
    boolean getDndStatus(String deviceId);

    /**
     * @brief This function is used to set settings popup status.
     * @param status : settings popup status.
     */
    void setSettingsPopupStatus(boolean status);

    /**
     * @brief Overridden function used to set the display status of device list.
     * @param status : display status of device list.
     */
    void setDeviceListFragmentDisplayStatus(boolean status);

    /**
     * @brief This method is used to get settings popup status.
     * @return boolean : Represents settings popup status.
     */
    boolean getSettingsPopupStatus();

    /**
     * @brief Overridden function used to add device list listener.
     * @param listener : listener of IDeviceListViewListener
     */
    void addDeviceListViewListener(IDeviceListViewListener listener);

    /**
     * @brief This function is used to set contact info popup status.
     * @param status : contact info popup status.
     */
    void setContactInfoPopupStatus(boolean status);

    /**
     * @brief This method is used to get contact info popup status.
     * @return boolean : Represents contact info popup status.
     */
    boolean getContactInfoPopupStatus();

    /**
     * @brief This function is used to set settings popup status.
     * @param deviceSettingInstance : Instance of DeviceSettingsFragment
     */
    void setSettingDialogPopupStatus(DeviceSettingsFragment deviceSettingInstance);

    /**
     * @brief This method is used to get settings popup status.
     * @return DeviceSettingsFragment : Return device settings fragment instance
     */
    DeviceSettingsFragment getSettingDialogPopupStatus();

    /**
     * @brief This function is used to set dnd dialogue popup status.
     * @param deviceSettingInstance : instance of DndSettingsListFragment
     */
    void setDndDialogPopupStatus(DndSettingsListFragment deviceSettingInstance);

    /**
     * @brief This method is used to get dnd dialogue popup status.
     * @return DndSettingsListFragment : instance of DndSettingsListFragment
     */
    DndSettingsListFragment getDndDialogPopupStatus();

    /**
     * @brief This method is used to close dnd setting dialogue
     */
    void closeDndSettingsDialog();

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
     * @brief This method is used to close device manager screen
     */
    void switchToMultiPagerFragment();

    /**
     * @brief Method to check for showing No Phone connected popup.
     * @param ignoreA2dp : true if A2DP connection status should be ignored.
     * @return boolean : return true if BTSA is only connected.
     */
    boolean noPhoneConnectedPopupCheck(boolean ignoreA2dp);

    /**
     * @brief Method to launch activity
     * @param context : context of the broadcast receiver.
     * @param type : type of the broadcast receiver.
     * @param bundle : bundle details.
     */
    void launchActivity(Context context, String type, Bundle bundle);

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
     * @brief Add listener to the bt device capability change.
     * @param listener : listener.
     */
    void addBtDeviceCapabilitiesListener(IBtStatusListener listener);

    /**
     * @brief This method is to add the connection listener.
     * @param connectionListener : View class reference
     */
    void addConnectionListener(IConnectionStatusListener connectionListener);

    /**
     * @brief Method used to set the DeviceData
     * @param deviceData : Instance of DeviceData.
     *
     */
    void setDeviceDataForSwitchProjection(DeviceData deviceData);

    /**
     * @brief Method used to set Context.
     * @param context : Instance of Context.
     */
    void setContext(Context context);

    /**
     * @brief Method to set dnd default message according to language
     */
    void setDefaultDndLanguage();

    /**
     * @brief Method to show NoPhoneConnected popup.
     * @param isNoPhonePaired : true if this popup is displayed in case of no devices
     */
    void showNoPhoneConnectedPopup(boolean isNoPhonePaired);

    /**
     * @brief Method to check if projection switch connection popup is already showing for the same device
     * @return boolean : returns true if same popup is already showing
     */
    boolean isProjectionSwitchPopupShowing();

    /**
     * @brief Method used to get the current profile
     * @param context : Instance of context
     * @return String : Active profile of the projection device.
     */
    String checkActiveProjectionProfile(Context context);

    /**
     * @brief Method used to get the siri eyes status
     * @return : Siri eyes free status
     */
    boolean getSiriStatus();

    /**
     * @brief Method used to get call status
     * @param callDataList : list of call data
     */
    void callStatusChanged(List<CallData> callDataList);

    /**
     * @brief Method to get the TBM E call status
     * @return int : returns the current Tbm call status.
     */
    int getECallStatus();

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
     * @brief Method to set receipt number of pop up.
     */
    void setReceiptNumber(int receipt);


    /**
     * @brief Method to get receipt number of pop up.
     */
    int getReceiptNumber();

    /**
     * @brief Method used to get the active device details.
     * @return String : deviceId
     */
    String getActivePhoneData();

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
     * @brief This method invoked to set the Max paired popup status
     * @param isMaxPairStatus : represents whether the max. pair device popup shown or not
     */
    void setMaxPairStatus(boolean isMaxPairStatus);

    /**
     * @brief This method is to remove the connection listener.
     * @param connectionListener : View class reference
     */
    void removeConnectionListener(IConnectionStatusListener connectionListener);

    /**
     * @brief This method invoked to set the Max paired popup newly added device details
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    void setNewDeviceDetails(String deviceId, boolean isWired);

    /**
     * @brief This method is used to set no phone connected popup display status.
     * @param displayStatus : represents display status
     */
    void setNoPhoneConnectedStatus(boolean displayStatus);

    /**
     * @brief This method is used to set reset auto connection value.
     * @param resetAutoConnection : represents reset auto connection
     */
    void setResetAutoConnection(boolean resetAutoConnection);

    /**
     * @brief This method is used to set reset auto connection value.
     * @return boolean : returns true, if  reset auto connection required
     */
    boolean getResetAutoConnection();

    /**
     * @brief Overridden function to No phone connected popup display status.
     * @return boolean : true if No phone connected popup displayed else false
     */
    boolean getNoPhoneConnectedStatus();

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
     * @brief Method to cancel all pairing popups.
     */
    void cancelAllPairingPopups();

    /**
     * @brief Method to stop projection on pairing complete.
     */
    void stopProjectionOnPairingComplete();

    /**
     * @brief Method to check if profile is active in any device
     * @param profile : Profile to check active status
     * @return boolean : true if profile is active in any device.
     */
    boolean isAnyDeviceActiveForProfile(int profile);

    /**
     * @brief Checks whether favourite screen needs to be displayed based on the favorite
     *        device count and supporting projection list of current paired device.
     * @param isFromProjectionEnablePopupOk : true if it is called from Projection enable popup OK button click
     */
    void handleMakeFavouriteScreen(boolean isFromProjectionEnablePopupOk);

    /**
     * @berief Method used to get topActivity
     * @return activity name.
     */
    String getTopActivity();

    /**
     * @berief Method used to get topActivity
     * @param  topActivity : activity name.
     */
    void setTopActivity(String topActivity);

    /**
     * @berief Method used to registerForTuneKnobEvents
     * @param  topActivity : activity name.
     */
    void registerForTuneKnob(String topActivity);

    /**
     * @brief Checks if any projection is active in this device
     * @param deviceId : Id of device
     * @return boolean : true if projection is active
     */
    boolean isProjectionActiveForDevice(int deviceId);

    /**
     * @brief Method to set SWE event status for PU0065
     * @param swcEventStatus : boolean status,true if event is triggered from SWE key else false
     */
    void setSwcEventStatus(boolean swcEventStatus);

    /**
     * @brief Method to get SWE event status for PU0065
     * @return boolean : true if event is triggered from SWE key else false
     */
    boolean getSwcEventStatus();

    /**
     * @brief Method used to set global DND status forcefully to model class.
     * @param status : Represents the global DND status.
     */
    void setGlobalDndForceStatus(boolean status);

    /**
     * @brief Returns the global DND status.
     * @return boolean : Returns the global DND status.
     */
    boolean getGlobalDndStatus();

    /**
     * @brief The function is to add the view.
     * @param topActivityChangeListener : Top activity change listener with top activity change interface
     */
    void addTopActivityChangeListener(ITopActivityChangeListener topActivityChangeListener);

    /**
     * @brief The function is to remove the view.
     * @param topActivityChangeListener : Top activity change listener with top activity change interface
     */
    void removeTopActivityChangeListener(ITopActivityChangeListener topActivityChangeListener);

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
     * @brief Method to check whether any pairing dialogs are visible or not.
     * @return boolean : Status of pairing sequence dialogs.
     */
    boolean getPairingDialogShowStatus();

    /**
     * @brief Method to check if any AA/CP is in connected state.
     * @return boolean : returns projection status.
     */
    boolean isAnyAaCpActive();

    /**
     * @brief This method invoked to get the Max paired popup status
     * @return boolean : represents whether the max. pair device popup shown or not
     */
    boolean getMaxPairStatus();

    /**
     * To notify configuration change received from PhoneService via PhoneBroadcastReceiver.
     */
    void onConfigChanges();

    /**
     * @brief The function is to add the configuration change listener.
     * @param configurationChangedListener : IConfigurationChangedListener interface
     */
    void addConfigChangeListener(IConfigurationChangedListener configurationChangedListener);

    /**
     * @brief The function is to remove the configuration change listener.
     * @param configurationChangedListener : IConfigurationChangedListener interface
     */
    void removeConfigChangeListener(IConfigurationChangedListener configurationChangedListener);

    /**
     * @brief Method to show Replace popup if call is active during pairing
     */
    void checkAndShowReplacePopupDuringCall();

    /**
     * @brief This method is used to set Device List screen show status.
     * @param isShowing : show status of DeviceListFragment
     */
    void setDeviceListDisplayStatus(boolean isShowing);

    /**
     * @brief This method is used to get Device List screen show status.
     * @return boolean : show status of DeviceListFragment
     */
    boolean isDeviceListShowing();

}
