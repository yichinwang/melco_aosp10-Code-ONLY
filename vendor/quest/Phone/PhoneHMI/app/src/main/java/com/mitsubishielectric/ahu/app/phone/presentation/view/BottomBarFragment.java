/**
 * @file        BottomBarFragment.java
 * @brief       Class used to show Bottom Bar Fragment
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.PhoneMenuBarSupport;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief This class is used to show Bottom Bar Fragment.
 */
public class BottomBarFragment extends Fragment implements View.OnClickListener, IRecentsView,
        IDeviceDetailsView, IFavoriteDeviceDetailsView, IBasePager, IPhoneBookView, IRootUpdater {

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of Context
     */
    private Context mContext;
    /**
     * Variables used tpo keep the instance of Framelayout
     */
    private FrameLayout mFramePrimary;

    /**
     * Instance of device manager setting text
     */
    private TextView mDeviceManagerSettingTextView;

    /**
     * Instance of Phone fragment presenter
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Instance of IRecentsPresenter.
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Presenter instance of IPhoneBookPresenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of ConnectedDeviceDetailsFragment.
     */
    private ConnectedDeviceDetailsFragment mConnectedDeviceDetailsFragment;

    /**
     * @brief Constructor for BottomBarFragment.
     */
    public BottomBarFragment() {
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                BottomBarFragment.class.getSimpleName());
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mRecentsPresenter = RecentsPresenter.getInstance(getContext());
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
    }

    /**
     * @brief The system calls this when creating the fragment.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the
     *                   fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, BottomBarFragment.class.getSimpleName());
        mFragmentLog.logOnCreateView();
        mRecentsPresenter.addView(this);
        mDeviceDetailsPresenter.addView(this);
        mPhoneBookPresenter.addView(this);
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_bottom_bar, container, false);
        mContext = view.getContext();
        initializeView(view);
        setDeviceManagerSettingImageAndText();
        mFramePrimary.setOnClickListener(this);
        addConnectedDeviceDetailsFragment();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mFragmentLog.logOnResume();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize all View
     * @param view : Instance of view
     */
    private void initializeView(View view) {
        TraceLog.entryLog();
        mFramePrimary = view.findViewById(R.id.frame_layout_devices);
        mDeviceManagerSettingTextView = view.findViewById(R.id.text_view_device_manager_text);
        LinearLayout linearLayoutDeviceManagerContainer = view
                .findViewById(R.id.linear_layout_device_manager_container);
        linearLayoutDeviceManagerContainer.setOnClickListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Device manager text
     */
    private void setDeviceManagerSettingImageAndText() {
        TraceLog.entryLog();
        if (mContext != null && mDeviceManagerSettingTextView != null) {
            String deviceManagerText = PhoneUtilities
                .getResourceString(mContext, PhoneStringConstants.DEVICE_MANAGER_SETTING_TEXT);
            mDeviceManagerSettingTextView.setText(deviceManagerText);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Infalting ConnectedDeviceDetailsFragment
     */
    private void addConnectedDeviceDetailsFragment() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.BBF_ACTIVE_PHONE_CHANGE_TRIGGERED);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "BBF onActivePhoneChanged triggered");
        PhoneMenuBarSupport.getInstance(mContext).onActivePhoneChangedForCaretIcon();
        if (isAdded()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            sLogUtility.info(PhoneHmiLogIds.BOTTOM_BAR_FRAGMENT_ADD_CONNECTED_DEVICE_DETAILS_FRAGMENT);
            mConnectedDeviceDetailsFragment = new ConnectedDeviceDetailsFragment();
            fragmentTransaction.replace(R.id.frame_layout_devices,
                    mConnectedDeviceDetailsFragment);
            fragmentTransaction.commitAllowingStateLoss();
            TraceLog.exitLog();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "fragment not attached");
            sLogUtility.warn(PhoneHmiLogIds.BBF_ACDDF_FRGMNT_NOT_ATTACHED);
        }
    }

    /**
     * @brief This method used to reload the connected device details view
     */
    public void refreshConnectedDeviceDetails(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mConnectedDeviceDetailsFragment != null) {
            mConnectedDeviceDetailsFragment.setDeviceDetails(deviceData);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mConnectedDeviceDetailsFragment null: ");
            sLogUtility.warn(PhoneHmiLogIds.PBF_RCDD_MCNNCTD_DVC_DTLS_FRGMNT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        mDeviceDetailsPresenter.removeView(this);
        mPhoneBookPresenter.removeView(this);
        mRecentsPresenter.removeView(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when view in BottomBr Fragment  is clicked.
     * @param v : Instance of View object.
     */
    @Override
    public void onClick(View v) {
        TraceLog.entryLog();
        if (v.getId() == R.id.linear_layout_device_manager_container
                && mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setIsModuleSwitch(false);
            if (getActivity() != null) {
                mPhoneFragmentPresenter.setHighlightedModulePackageName(getActivity().getPackageName());
            }
            mPhoneFragmentPresenter.showDeviceManager();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used for updating recents based on connection status.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        addConnectedDeviceDetailsFragment();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the contacts status change events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        //do nothing
    }

    /**
     * @brief This method is used for handling the contacts download complete events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId, int contactListSize) {
        //do nothing
    }

    /**
     * @brief This method is used for handling the recents status change events.
     * @param deviceId : Represents the device id.
     * @param recentListSize : Size of the RecentsList.
     */
    @Override
    public void notifyRecentsListChanged(String deviceId, int recentListSize) {
        //do nothing
    }

    /**
     * @brief This method is used for loading fragment based on download data item click.
     */
    @Override
    public void onDownloadDataItemClick() {
        //do nothing
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        addConnectedDeviceDetailsFragment();
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData> favoriteContactDataList) {
        //do nothing
    }

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName : Represents the search result text.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     */
    @Override
    public void notifyKeypadSearchResult(String searchDisplayName, String searchResultNumber,
                                         String searchText, int searchResultCount) {
        //do nothing
    }

    /**
     * @brief Overridden method on change screen
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //do nothing
    }

    /**
     *@brief Method used for returning to Phone book Screen.
     * @param position : index position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String deviceId) {
        //do nothing
    }

    /**
     * @brief Method used for loading search result screen.
     */
    @Override
    public void loadSearchInProgress() {
        //do nothing
    }

    /**
     * @brief Method used for notifying the keyboard search result.
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        //do nothing
    }

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        //do nothing
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        addConnectedDeviceDetailsFragment();
    }

    /**
     * @brief Method used for returning to Recents Screen.
     * @param position : index position.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void replaceContactInfoScreen(int position, String deviceId) {
        //do nothing
    }

    /**
     * @brief Function used to notifyStatus screen change.
     * @param screenId : Fragment screen Id
     */
    @Override
    public void onChangeScreen(int screenId) {
        //do nothing
    }

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Method to notify device is found.
     * @param deviceDataList : found device data list
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Overridden method used for displaying new screen based on connection status.
     * @param deviceData : Instance of devicedata.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //do nothing
    }

    /**
     * @brief This method will be invoked when a paired device details change is received
     *        from Phone service.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //CACDF-136138 : fix for updating bottom bar after changing
        // connected device list
        TraceLog.entryLog();
        addConnectedDeviceDetailsFragment();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        TraceLog.entryLog();
        addConnectedDeviceDetailsFragment();
        TraceLog.exitLog();
    }

    /**
     * @brief to handle the connected device details events.
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null && mDeviceDetailsPresenter != null) {
            sLogUtility.info(PhoneHmiLogIds.BOTTOM_BAR_FRAGMENT_ON_AUDIO_GATEWAY_STATE_CHANGED,
                    deviceData.deviceDetailsToString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.BOTTOM_BAR_FRAGMENT_ON_AUDIO_GATEWAY_STATE_CHANGED,
                    "OwnPhoneNumber: " + deviceData.deviceDataValues(), Log.INFO);
            String deviceId = deviceData.getDeviceId();
            String activeDeviceId = mDeviceDetailsPresenter.getActivePhone();
            // if no change in active phone, then connected tabs are not created.
            // only the device details are updated.
            if (deviceId != null && !deviceId.equals(activeDeviceId)) {
                addConnectedDeviceDetailsFragment();
            } else {
                refreshConnectedDeviceDetails(deviceData);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to handle the multi phone support status
     * @param status : Multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        TraceLog.entryLog();
        addConnectedDeviceDetailsFragment();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        //do nothing
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //do nothing
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        //do nothing
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        //do nothing
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //do nothing
    }

    /**
     * @brief This callback is notified when recent list count is zero.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void notifyZeroRecentList(String deviceId) {
        //do nothing
    }

    /**
     * @brief Method to notify dnd status for
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        TraceLog.entryLog();
        addConnectedDeviceDetailsFragment();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.BBF_NMCCC_MISSED_COUNT,
                count);
        sLogUtility.info(PhoneHmiLogIds.BBF_NMCCC_DEVICE_ID,
                deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "BBF notifyMissedCallCounterChanged count " + count + "device " + deviceId);
        //if connected device fragment is not null, update the missed call values
        // for 8.4 & 10.1L variants
        if (mConnectedDeviceDetailsFragment != null) {
            mConnectedDeviceDetailsFragment.updateMissedCallCountOnDndMode(count, deviceId);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mConnectedDeviceDetailsFragment instance is null");
            sLogUtility.warn(PhoneHmiLogIds.BBF_NMCCC_CDDF_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the favorite device list changes.
     * @param favoriteDeviceList : Hold the favorite device list.
     */
    @Override
    public void onFavoriteDeviceListChanged(List<String> favoriteDeviceList) {
        TraceLog.entryLog();
        addConnectedDeviceDetailsFragment();
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    @Override
    public void onPageSelected() {
        //do nothing
    }

    /**
     * @brief This is an overridden function called when page is unselected
     */
    @Override
    public void onPageUnSelected() {
        //do nothing
    }

    /**
     * @brief  Method to handle theme change
     */
    @Override
    public void onRootViewUpdate() {
        setDeviceManagerSettingImageAndText();
    }

    /**
     * @brief Fragment life cycle method
     * @param context : Instance of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOTTOM_BAR_FRAGMENT_VALID_CONTEXT,
                    "Context is valid");
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOTTOM_BAR_FRAGMENT_INVALID_CONTEXT,
                    "Context is invalid");
        }
    }
}
