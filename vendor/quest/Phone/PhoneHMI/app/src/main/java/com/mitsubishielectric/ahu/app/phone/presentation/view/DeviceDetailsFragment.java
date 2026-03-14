/**
 * @file        DeviceDetailsFragment.java
 * @brief       Class used to hold bluetooth device details
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.PagerAdapter;

import com.mitsubishielectric.ahu.app.phone.PhoneMainActivity;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ConnectedSecondHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DecideConnectionTypeHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DeviceDiscoveryHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.MakePhoneFavoriteHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.NoPhoneConnectedPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.PairingCompleteHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.PairingFailureHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.PairingProgressHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ReplaceConnectedDeviceHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.SspPairingHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * @brief Class mainly used to show device connection sequence and paired device details
 */
public class DeviceDetailsFragment extends Fragment implements IBasePager, IDeviceDetailsView,
        IProjectionDetailsView, ICallDetailsView {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * Fragment instance of device details
     */
    private static DeviceDetailsFragment sDeviceDetailsFragment;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Fragment page position in the view pager
     */
    private int mFragmentPagePosition = PagerAdapter.POSITION_NONE;

    /**
     * Presenter instance of active device
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Instance of IProjectionDetailsPresenter
     */
    private IProjectionDetailsPresenter mProjectionDetailsPresenter;

    /**
     * Presenter instance of call details
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Instance of StatusBarManager.
     */
    private StatusBarManager mStatusBarManager;
    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;
    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Fragment instance of DeviceSettings
     */
    private DeviceSettingsFragment mDeviceSettingsFragment;

    /**
     * Instance of AddDeviceFragment
     */
    private AddDeviceFragment mAddDeviceFragment = null;

    /**
     * Instance of Discovery Handler
     */
    private DeviceDiscoveryHandler mDeviceDiscoveryHandler = null;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of DeviceInquiryFragment
     */
    private DeviceInquiryFragment mDeviceInquiryFragment;

    /**
     * Instance to store device discovery title type
     */
    private boolean mTitleTypeNoDeviceFound = false;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Fragment layout for DeviceManager header with back button
     * New Requirement as part of CACAQ-11345
     */
    private ConstraintLayout mDeviceManagerHeader;

    /**
     * Array list to store Device Manager active status list
     */
    private String mDeviceListInstance;

    /**
     * variable to check DM active screen status.
     */
    private boolean mDeviceManagerIsActive = true;

    /**
     * variable to check Device settings active screen status.
     */
    private boolean mLoadDeviceSetting = false;

    /**
     * @brief Constructor used to set instance of DeviceDetailsFragment.
     */
    public DeviceDetailsFragment() {
        TraceLog.entryLog();
        sDeviceDetailsFragment = this;
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDeviceDetailsPresenter.setContext(PhoneMainActivity.getAppContext());
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mProjectionDetailsPresenter = ProjectionDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                DeviceDetailsFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the
     *                   fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains th data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mStatusBarManager = StatusBarManager.getInstance(getActivity());
        mFragmentLog.logOnCreateView();
        mDeviceDetailsPresenter.addView(this);
        mCallDetailsPresenter.addView(this);
        mProjectionDetailsPresenter.addView(this);
        int ddState = mDriverDistractionPresenter.getDdState();
        boolean showStatus = PhoneUtilities.getShowStatusOfNoPhoneConnectedScreen();
        loadDeviceListScreen();
        mPhoneFragmentPresenter.storeDmActiveStatusList(true, mDeviceListInstance);
        //CACDF-46610 : no phone connected is displayed in cold boot sequences.
        //This popup will be displayed only when BT On status is received  from platform side
        if (!showStatus && ddState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED
                && mDeviceDetailsPresenter.isDeviceManagerStarted()
                && mDeviceDetailsPresenter.getBtStatusForHmi()
                && mDeviceDetailsPresenter.getPairedDeviceList() != null
                && mDeviceDetailsPresenter.getPairedDeviceList().isEmpty()) {
            addFragment(PhoneHmiConstants.SCREEN_ID_NO_PHONE_CONNECTED_PAGE);

        }
        //CACDF-38286 - [(Phone) (8.4) Screen Alignment is wrong for popup PU0065
        //mDeviceDetailsPresenter.addListener();
        setActiveStatus(true);
        View view = inflater.inflate(R.layout.fragment_device, container, false);
        mDeviceManagerHeader = view.findViewById(R.id.frame_device_manager_header);
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(getContext())) {
            // CR-9706 : Need to show a popup with back button for 7 /10.25 / 10.1P
            // variants while loading DM from other modules
            LinearLayout backButton = view.findViewById(R.id.layout_back_button_container);
            backButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    sLogUtility.info(PhoneHmiLogIds.DDF_BACKBUTTON_CLICKED);
                    backButtonClicked();
                }
            });
            TextView textViewDeviceManager = view.findViewById(R.id.device_manager_title);
            textViewDeviceManager.setText(PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.DEVICE_MANAGER_SETTING_TEXT));
        } else {
            // CR-9706 : Need to show a popup with back button for 7 /10.25 / 10.1P
            // variants while loading DM from other modules
            mDeviceManagerHeader.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Overridden function called when the fragment is resumed from pause.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        /*Fix for CACDF-6634 Start*/
        /*mOnResumeHandler.sendMessage(mOnResumeHandler.obtainMessage(ON_RESUME));*/
        /*Fix for CACDF-6634 End*/
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(getContext())
                && mDeviceManagerHeader != null) {
            if ((mPhoneFragmentPresenter != null
                    && mPhoneFragmentPresenter.getIsModuleSwitch())) {
                // CR-9706 : Need to show a popup with back button for 7 /10.25 / 10.1P
                // variants while loading DM from other modules
                mDeviceManagerHeader.setVisibility(View.VISIBLE);
            } else {
                mDeviceManagerHeader.setVisibility(View.INVISIBLE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        mFragmentLog.logOnDestroyView();
        //CACDF-92722 : Cancel all pairing popups.
        mDeviceDetailsPresenter.cancelAllPairingPopups();
        mPhoneFragmentPresenter.storeDmActiveStatusList(false, mDeviceListInstance);
        //mDeviceDetailsPresenter.removeListener();
        mDeviceDetailsPresenter.removeView(this);
        mCallDetailsPresenter.removeView(this);
        mProjectionDetailsPresenter.removeView(this);
        mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        mLoadDeviceSetting = false;
        if (mDeviceSettingsFragment != null) {
            mDeviceSettingsFragment.unLoadDndScreen();
        }
        setActiveStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @breif This is an overridden method called when the fragment start.
     */
    @Override
    public void onStart() {
        super.onStart();
        TraceLog.entryLog();
        if (mLoadDeviceSetting) {
            mLoadDeviceSetting = false;
            mDeviceDetailsPresenter.setSettingsPopupStatus(true);
            mDeviceSettingsFragment.setStyle(DialogFragment.STYLE_NO_TITLE, R.style
                    .settingsDialogFragment);
            if (getFragmentManager() != null) {
                mDeviceSettingsFragment.setTargetFragment(this,
                        PhoneHmiConstants.LOAD_SETTINGS_SCREEN);
                mDeviceSettingsFragment.show(this.getFragmentManager(), PhoneHmiConstants
                        .DEVICE_SETTING_FRAGMENT);
            } else {
                sLogUtility.info(PhoneHmiLogIds
                        .PH_DEVICE_DETAILS_FRAGEMENT_GET_FRAGMENT_MANAGER_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used when new screen to displayed.
     * @param screenId : Screen id of new screen
     */
    @Override
    public void onChangeScreen(int screenId) {
        TraceLog.entryLog();
        int ddState = mDriverDistractionPresenter.getDdState();
        boolean showStatus = PhoneUtilities.getShowStatusOfNoPhoneConnectedScreen();
        //CACDF-46610 : no phone connected is displayed in cold boot sequences.
        //This popup will be displayed only when BT On status is received  from platform side
        if (screenId == PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE && !showStatus && ddState
                == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED
                && mDeviceDetailsPresenter.getBtStatusForHmi()
                && mDeviceDetailsPresenter.getPairedDeviceList() != null
                && mDeviceDetailsPresenter.getPairedDeviceList().isEmpty()) {
            screenId = PhoneHmiConstants.SCREEN_ID_NO_PHONE_CONNECTED_PAGE;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Show status of NoPhoneConnected "
                    + "screen: " + showStatus + "and paired device list is empty");
            sLogUtility.info(PhoneHmiLogIds
                    .DEVICE_DETAILS_FRAGMENT_ON_CHANGE_SCREEN_NO_PAIRED_DEVICE, "showStatus "
                    + showStatus, "No paired device");
        } else if (screenId == PhoneHmiConstants.SCREEN_ID_DEVICE_INQUIRY) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "switching to device inquiry fragment");
            screenId = PhoneHmiConstants.SCREEN_ID_DEVICE_INQUIRY;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Showing device enquiry screen ");
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenid:" + screenId);
        }

        addFragment(screenId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        //Bluetooth Pairing (PU0050) - Search End – No Devices Found
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDF_Discovery_Finished"
                + deviceDataList.size());
        if (deviceDataList.size() > PhoneHmiConstants.DEFAULT_ZERO) {
            mTitleTypeNoDeviceFound = false;
            sLogUtility.info(PhoneHmiLogIds.DDF_DISCOVERY_FINISHED_DEVICE_FOUND);
        } else {
            mTitleTypeNoDeviceFound = true;
            sLogUtility.info(PhoneHmiLogIds.DDF_DISCOVERY_FINISHED_DEVICE_NOT_FOUND);
        }
        TraceLog.exitLog();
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
     * @brief method to get current value of the user-visible hint on this fragment.
     * @param isVisibleToUser : visibility to user
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && isResumed()) {
            if (mPhoneBookPresenter != null && mStatusBarManager != null && mIsActive) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_DEVICE_SETTINGS_LIST);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DDF_SUVH_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " mPhoneBookPresenter/mStatusBarManager is null" + mIsActive);
            }
        }
    }

    /**
     * @brief Overridden function called when the current tab is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        boolean activeStatus = getActiveStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected : " + activeStatus);
        sLogUtility.info(PhoneHmiLogIds.PH_DEVICE_DETAILS_FRAGEMENT_ON_PAGE_SELECTED, activeStatus);
        if (activeStatus) {
            int lastViewedScreenId = mDeviceDetailsPresenter.getLastViewedScreen();

            if (mPhoneBookPresenter != null && mStatusBarManager != null && mIsActive) {
                //CACDF-46924 - Display current call timer on status bar for device manager screen
                // via loading vehice module.
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_DEVICE_SETTINGS_LIST);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DDF_OPS_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " mPhoneBookPresenter/mStatusBarManager is null" + mIsActive);
            }

            addFragment(lastViewedScreenId);
            if (mAddDeviceFragment != null && mAddDeviceFragment.getActiveStatus()) {
                mAddDeviceFragment.onPageSelected();
            } else {
                if (mAddDeviceFragment != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "mAddDeviceFragment.getActiveStatus() : "
                                    + mAddDeviceFragment.getActiveStatus());
                    sLogUtility.info(PhoneHmiLogIds.PH_DDF_ON_PAGE_SELECTED_ACTIVE_STATUS,
                            mAddDeviceFragment.getActiveStatus(),
                            "mAddDeviceFragment.getActiveStatus(): "
                                    + mAddDeviceFragment.getActiveStatus());
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mAddDeviceFragment is null");
                    sLogUtility.warn(PhoneHmiLogIds.DDF_OPS_MADD_DVC_FRGMNT_NULL);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the current tab is not selected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageUnSelected");
        sLogUtility.info(PhoneHmiLogIds.PH_DEVICE_DETAILS_FRAGEMENT_ON_PAGE_UNSELECTED);
        if (mAddDeviceFragment != null && mAddDeviceFragment.getActiveStatus()) {
            mAddDeviceFragment.onPageUnSelected();
        }
    }

    /**
     * @brief Method used to get the current page/tab position.
     * @return int : Return the page position
     */
    @Override
    public int getPagePosition() {
        return mFragmentPagePosition;
    }

    /**
     * @brief method to set current page/tab position.
     * @param pagePosition : Contains the page/tab position.
     */
    @Override
    public void setPagePosition(int pagePosition) {
        mFragmentPagePosition = pagePosition;
    }

    /**
     * @brief Method invoked when device data status is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do nothing
    }

    /**
     *@brief Method invoked when device data status is changed.
     *@param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        TraceLog.entryLog();
        // Fix for CACDF-58479 >> handled this case in DeviceDetailsPresenter.
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        // do nothing
    }

    /**
     * @brief Override method to notify the connected device AudioGateWay State change
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        // do nothing
    }

    /**
     * @brief Override method to notify multiphone support change
     * @param status : status of multi phone support
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        // do nothing
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        // do nothing
    }

    /**
     * @brief Method triggered when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        TraceLog.entryLog();
        int ddState = mDriverDistractionPresenter.getDdState();
        boolean showStatus = PhoneUtilities.getShowStatusOfNoPhoneConnectedScreen();
        if (!showStatus && ddState == PhoneHmiConstants
                .DRIVER_DISTRACTION_STATE_NOT_RESTRICTED
                && mDeviceDetailsPresenter.getBtStatusForHmi()
                && mDeviceDetailsPresenter.getPairedDeviceList() != null
                && mDeviceDetailsPresenter.getPairedDeviceList().isEmpty()) {
            addFragment(PhoneHmiConstants.SCREEN_ID_NO_PHONE_CONNECTED_PAGE);
        } else {
            addFragment(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        //do nothing.
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //do nothing
    }

    /**
     * @brief Get function used to pass the instance of DeviceDetailsFragment
     * @return DeviceDetailsFragment : Return the instance of DeviceDetailsFragment
     */
    public static DeviceDetailsFragment getInstance() {
        return sDeviceDetailsFragment;
    }

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    public void setActiveStatus(boolean isActive) {
        this.mIsActive = isActive;
    }

    /**
     * @brief Get function for screen active status
     * @return boolean : Return the screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_FRAGMENT_GET_ACTIVE_STATUS_IS_ACTIVE,
                mIsActive, "mIsActive" + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface view
     * @param view : The View for the fragment's UI.
     * @param savedInstanceState : Contains the data that most recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (mDeviceSettingsFragment == null) {
            mDeviceSettingsFragment = new DeviceSettingsFragment();
        }

    }

    /**
     * @brief Function used to display screen based on the screen id.
     * @param screenId : Integer value represents various screen id.
     */
    private void addFragment(int screenId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenId " + screenId);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_FRAGMENT_ADD_FRAGMENT_SCREEN_ID,
                screenId, "screenId" + screenId);
        //fix for  CACDF-54955, No phone screen should be displayed only when phonehmi is
        // active.
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DeviceManager ActiveStatus :" + mDeviceManagerIsActive);
        if (!this.mDeviceManagerIsActive) {
            // fix for CACDF-80768 :  DM blank screen issue.
            // DM screen should be loaded with default fragment.
            if (screenId == PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE) {
                loadDeviceListScreen();
            }
            return;
        }
        PhoneMainActivity activity = PhoneMainActivity.getInstance();
        if (activity != null && (screenId == PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE
                || screenId == PhoneHmiConstants.SCREEN_ID_DEVICE_SETTINGS_LIST
                || activity.isPhoneScreenShowing())) {
            if (isAdded()) {
                mDeviceDetailsPresenter.setLastViewedScreen(screenId);
                Bundle bundle = new Bundle();
                switch (screenId) {
                    case PhoneHmiConstants.SCREEN_ID_DISCOVERY_PAGE:
                        bundle.clear();
                        if (mDeviceDiscoveryHandler == null) {
                            mDeviceDiscoveryHandler = new DeviceDiscoveryHandler(getContext());
                        }
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                                .PairingPopupType.TYPE_DEVICE_DISCOVERY);
                        bundle.putBoolean(PhoneHmiConstants.KEY_TITLE_TYPE_NO_DEVICES,
                                mTitleTypeNoDeviceFound);
                        mDeviceDiscoveryHandler.showPopup(bundle);
                        mTitleTypeNoDeviceFound = false;
                        break;

                    case PhoneHmiConstants.SCREEN_ID_DEVICE_INQUIRY:
                        //fix for Memory leak optimization
                        if (mDeviceInquiryFragment == null) {
                            mDeviceInquiryFragment = new DeviceInquiryFragment();
                        }
                        //Issue fix for CACDF-48471
                        if (!mDeviceInquiryFragment.isVisible()) {
                            mDeviceInquiryFragment.setStyle(DialogFragment.STYLE_NO_TITLE, R.style.dialogFragment);
                            mDeviceInquiryFragment.show(getChildFragmentManager(),
                                    PhoneHmiConstants.DEVICE_INQUIRY_FRAGMENT);
                            TraceLog.log(PhoneHmiConstants.TAG, "Showing device enquiry fragment");
                        }
                        break;

                    case PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE:
                        loadDeviceListScreen();
                        break;

                    case PhoneHmiConstants.SCREEN_ID_PAIRING_PROGRESS_PAGE:
                        bundle.clear();
                        PairingProgressHandler progressHandler
                                = new PairingProgressHandler(getContext());
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                                .PairingPopupType.TYPE_PAIRING_PROGRESS);
                        progressHandler.showPopup(bundle);

                        break;

                    case PhoneHmiConstants.SCREEN_ID_PAIRING_COMPLETED_PAGE:
                        bundle.clear();
                        PairingCompleteHandler completeHandler
                                = new PairingCompleteHandler(getContext());
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                                .PairingPopupType.TYPE_PAIRING_COMPLETE);
                        completeHandler.showPopup(bundle);
                        break;

                    case PhoneHmiConstants.SCREEN_ID_MAKE_PHONE_AS_FAVORITE_PAGE:
                        bundle.clear();
                        MakePhoneFavoriteHandler favoriteHandler
                                = new MakePhoneFavoriteHandler(getContext());
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                                .PairingPopupType.TYPE_MAKE_PHONE_FAVORITE);
                        favoriteHandler.showPopup(bundle);
                        break;

                    case PhoneHmiConstants.SCREEN_ID_PAIRING_FAILURE_PAGE:
                        bundle.clear();
                        PairingFailureHandler pairingFailureHandler
                                = new PairingFailureHandler(getContext());
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                                .PairingPopupType.TYPE_PAIRING_FAILURE);
                        pairingFailureHandler.showPopup(bundle);
                        break;

                    case PhoneHmiConstants.SCREEN_ID_NO_PHONE_CONNECTED_PAGE:
                        //CACDF-38286 - [(Phone) (8.4) Screen Alignment is wrong for popup PU0065
                        bundle.clear();
                        bundle.putString(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                                .KEY_SHOW_STATUS_OF_NO_PHONE_CONNECTED_SCREEN);
                        if (!mDeviceDetailsPresenter.getNoPhoneConnectedStatus()) {
                            NoPhoneConnectedPopupHandler noPhoneConnectedPopupHandler
                                    = new NoPhoneConnectedPopupHandler(getContext());
                            noPhoneConnectedPopupHandler.showPopup(bundle);
                        }
                        break;

                    case PhoneHmiConstants.SCREEN_ID_SSP_PAIRING:
                        bundle.clear();
                        SspPairingHandler sspPairingHandler = new SspPairingHandler(getContext());
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                                .PairingPopupType.TYPE_SSP_PAIRING);
                        sspPairingHandler.showPopup(bundle);
                        break;

                    case PhoneHmiConstants.SCREEN_ID_DEVICE_SETTINGS_LIST:
                        if (mDeviceSettingsFragment != null) {
                            if (!mDeviceDetailsPresenter.getSettingsPopupStatus()) {
                                mDeviceDetailsPresenter.setSettingsPopupStatus(true);
                                mDeviceSettingsFragment.setStyle(DialogFragment.STYLE_NO_TITLE,
                                        R.style.settingsDialogFragment);
                                if (getFragmentManager() != null) {
                                    mDeviceSettingsFragment.setTargetFragment(this,
                                            PhoneHmiConstants.LOAD_SETTINGS_SCREEN);
                                    mDeviceSettingsFragment.show(this.getFragmentManager(),
                                            PhoneHmiConstants.DEVICE_SETTING_FRAGMENT);
                                } else {
                                    sLogUtility.info(PhoneHmiLogIds
                                            .PH_DEVICE_DETAILS_FRAGEMENT_GET_FRAGMENT_MANAGER_NULL);
                                }
                            } else {
                                sLogUtility.info(PhoneHmiLogIds
                                        .PH_DEVICE_DETAILS_FRAGEMENT_DS_POP_UP_STATUS);
                            }

                        } else {

                            sLogUtility.info(PhoneHmiLogIds.PH_DEVICE_DETAILS_FRAGEMENT_DDP);
                        }
                        break;

                    case PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES:
                    case PhoneHmiConstants.SCREEN_ID_REPLACE_ONE_DEVICE_WHILE_PAIRING:
                        ReplaceConnectedDeviceHandler replaceConnectedDeviceHandler = new
                                ReplaceConnectedDeviceHandler(getContext());
                        replaceConnectedDeviceHandler.setScreenId(screenId);
                        replaceConnectedDeviceHandler.setIsPopupDuringCall(false);
                        bundle.clear();
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                                .PairingPopupType.TYPE_REPLACE_CONNECTED_DEVICE);
                        replaceConnectedDeviceHandler.showPopup(bundle);
                        break;

                    case PhoneHmiConstants.SCREEN_ID_DECIDE_CONNECTION_TYPE:
                        bundle.clear();
                        IDeviceSettingsPresenter deviceSettingsPresenter = DeviceSettingsPresenter.getInstance(
                                getContext());
                        DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE,
                                PhoneHmiConstants.PairingPopupType.TYPE_DECIDE_CONNECTION);
                        if (deviceData != null && !deviceSettingsPresenter.getProjectionStartPopupShowStatus(
                                deviceData.getDeviceId())) {
                            DecideConnectionTypeHandler decideConnectionTypeHandler = new DecideConnectionTypeHandler(
                                    getContext());
                            decideConnectionTypeHandler.showPopup(bundle);
                        } else {
                            sLogUtility.warn(PhoneHmiLogIds.DEVICE_DETAILS_DECIDE_CONNECTION_POPUP_ALREADY_TRIGGERED);
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "popup already triggered");
                        }
                        break;

                    case PhoneHmiConstants.SCREEN_ID_CONNECTED_AS_SECOND_PHONE:
                        bundle.clear();
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                                .PairingPopupType.TYPE_CONNECTED_AS_SECOND_PHONE);
                        ConnectedSecondHandler connectedSecondHandler
                                = new ConnectedSecondHandler(getContext());
                        connectedSecondHandler.showPopup(bundle);
                        break;

                    case PhoneHmiConstants.SCREEN_ID_DND_PER_DEVICE_SETTINGS_LIST:
                        //Added as part of CACDF-108283.
                        //If screen is DND settings, no need to trigger loadDeviceListScreen().
                        //do nothing.
                        break;

                    default:
                        loadDeviceListScreen();
                        break;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isAdded is false ");
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_DETAILS_FRAGMENT_ADD_FRAGMENT_ISADDED_FALSE);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Phone module is not active ");
            if (screenId == PhoneHmiConstants.SCREEN_ID_MAKE_PHONE_AS_FAVORITE_PAGE
                    || screenId == PhoneHmiConstants.SCREEN_ID_DECIDE_CONNECTION_TYPE
                    || screenId == PhoneHmiConstants.SCREEN_ID_PAIRING_COMPLETED_PAGE) {
                //CACAQ-16796 : since phone screen is not showing and pairing is complete,
                // user swtiched module when pairing progress was shown.
                // Therefore, stop AA after pairing complete, on user interaction.
                DeviceDetailsPresenter.getInstance().stopProjectionOnPairingComplete();
                decideConnectionProgress(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load default fragment in DeviceDetailsScreen.
     */
    private void loadDeviceListScreen() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants
                    .SCREEN_ID_ADD_DEVICE_PAGE);
            mDeviceDetailsPresenter.setSettingsPopupStatus(false);
        }
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        if (fragmentTransaction != null) {
            if (mAddDeviceFragment == null) {
                mAddDeviceFragment = new AddDeviceFragment();
            } else {
                mAddDeviceFragment.setActiveStatus(true);
            }
            fragmentTransaction.replace(R.id.frame_layout_device_details,
                    mAddDeviceFragment).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Dispatch incoming result to the correct fragment.
     * @param requestCode : Holds the requested code
     * @param resultCode : Holds the result for the request
     * @param data : Holds the data value
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (resultCode) {
            case PhoneHmiConstants.LOAD_SETTINGS_SCREEN:
                mLoadDeviceSetting = true;
                break;
            default:
                mLoadDeviceSetting = false;
                break;
        }
    }

    /**
     * @brief Method used to decide connection progress.
     * @param isUserInteracted : Contains the user interacted details.
     */
    private void decideConnectionProgress(boolean isUserInteracted) {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
            if (deviceData != null) {
                mDeviceDetailsPresenter.decideConnectionProcess(deviceData, true,
                        PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE, isUserInteracted);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData is null");
                sLogUtility.warn(PhoneHmiLogIds.DDF_DCP_DVC_DATA_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.DDF_DCP_MDVC_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the USB device inserted information.
     * @param deviceData : Hold the inserted USB device's information.
     */
    @Override
    public void onUsbDeviceAttached(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        // Need to handle and display the projection request popup
        // Start projection commented as per the onsite request.
        //startProjection(deviceData);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the USB device removed information.
     * @param deviceData : Hold the inserted USB device's information.
     */
    @Override
    public void onUsbDeviceDetached(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to update screen based on the call status changes.
     * @param callDataList : List value represents various call status.
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to update call duration.
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        // Do nothing
    }

    /**
     * @brief Overridden function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        // Do nothing
    }

    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        // do nothing.
    }

    /**
     * @brief Overridden function used to remove the multi call screen.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        // Do nothing
    }

    /**
     * @brief Overridden function used to close PU0047Popup
     */
    @Override
    public void closePU0047Popup() {
        //Do nothing
    }

    /**
     * @brief Overridden function used to end call and dial Popup
     */
    @Override
    public void closeEndCallAndDialPopup() {
        //Do nothing
    }

    /**
     * @brief Function used to notify to close end call and dial popup.
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        //DO Nothing
    }

    /**
     * @brief Function used to check and provide the availability of active call.
     * @return boolean : Return the call availability status.
     *                  If any calls available, then return true
     *                  Otherwise false.
     */
    private boolean isActiveCallAvailable() {
        TraceLog.entryLog();
        boolean status = false;
        List<CallData> callList = mCallDetailsPresenter.getCurrentCalls();
        if (callList != null) {
            if (callList.size() > PhoneHmiConstants.CALL_COUNT_EMPTY) {
                status = true;
            } else {
                //Do nothing
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData value is null");
            sLogUtility.warn(PhoneHmiLogIds.DDF_IACA_CALL_LIST_NULL);

        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status : " + status);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_FRAGMENT_IS_ACTIVE_CALL_AVAILABLE_STATUS,
                status, "status" + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function used to get the projection type need to connect via USB.
     * @return int : Return the available projection type
     *              If Android Auto projection available, then return 4
     *              If Apple CarPlay projection available, then return 5
     *              If Baidu CarLife projection available, then return 6
     */
    private int getProjectionNeedToConnect(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        List<Integer> supportingProjectionList =
                mProjectionDetailsPresenter.getSupportingProjection(deviceData);
        int projectionType;
        if (supportingProjectionList.contains(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE)) {
            projectionType = PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE;
        } else if (supportingProjectionList.contains(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE)) {
            projectionType = PhoneHmiConstants.KEY_CAR_PLAY_PROFILE;
        } else if (supportingProjectionList.contains(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE)) {
            projectionType = PhoneHmiConstants.KEY_CAR_LIFE_PROFILE;
        } else {
            projectionType = PhoneHmiConstants.KEY_PROJECTION_INVALID;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "The carPlay and android auto "
                    + "and carLife projection not available");
            sLogUtility.info(PhoneHmiLogIds
                            .DEVICE_DETAILS_FRAGMENT_GET_PROJECTION_NEED_TO_CONNECT_FUNCTION_NOT_AVAILABLE,
                    "The carPlay and android auto and carLife projection not available",
                    "The carPlay and android auto and carLife projection not available");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projectionType : " + projectionType);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_FRAGMENT_GET_PROJECTION_NEED_TO_CONNECT_PROJECTION_TYPE,
                projectionType, "projectionType" + projectionType);
        TraceLog.exitLog();
        return projectionType;
    }

    /**
     * @brief Method to display new screen based on screen id.
     * @param screenId : represents the screen id .
     */
    public void changeScreen(int screenId) {
        TraceLog.entryLog();
        if (screenId != PhoneHmiConstants.TAB_ID_INVALID) {
            addFragment(screenId);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Function used to handle onResume
     */
    private void handleOnResume() {
        TraceLog.entryLog();
        /*Fix for CACDF-6634 Start*/
        /*if (getArguments() != null) {
            Bundle bundle = getArguments();
            if (bundle.containsKey(PhoneHmiConstants.KEY_SCREEN_ID)) {
                addFragment(bundle.getInt(PhoneHmiConstants.KEY_SCREEN_ID));
                getArguments().clear();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bundle is null");
            }
        }*/
        /*Fix for CACDF-6634 End*/
        TraceLog.exitLog();
    }

    /**
     * brief : Action to perform during back button is clicked
     */
    private void backButtonClicked() {
        TraceLog.entryLog();
        if (getActivity() != null && getActivity().getPackageName() != null
                && getActivity().getPackageManager() != null) {
            /*CACAQ-9706 : Need to get last loaded module package name.
            Need to close the dialog popup opened for 7 variants*/
            if (mPhoneFragmentPresenter != null && mPhoneFragmentPresenter.getBackButtonLaunchPackage() != null
                    && mPhoneFragmentPresenter.getIsModuleSwitch()) {
                /* CACAQ-9706 : Need to load last loaded module for 7 variants */
                Intent launchIntent = getActivity().getPackageManager().getLaunchIntentForPackage(
                        mPhoneFragmentPresenter.getBackButtonLaunchPackage());
                if (launchIntent != null) {
                    launchIntent.putExtra(PhoneHmiConstants
                            .INTENT_DM_BACKBUTTON_PRESSED, "DM_BACKBUTTON_PRESSED");
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDF_backButtonClicked_Intent: "
                            + launchIntent.getExtras().toString());
                    sLogUtility.info(PhoneHmiLogIds.DDF_BACKBUTTON_INTENT,
                            launchIntent.getExtras().toString());
                    startActivity(launchIntent);
                }
                mPhoneFragmentPresenter.setBackButtonLaunchPackage(null);
                setDeviceManagerActiveStatus(false);
                // CACDF-147665 : Setting dm screen status false on back button click
                // to reset caller image in background
                mPhoneFragmentPresenter.setDmScreenActiveStatus(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set device manager active status.
     * @param activeStatus : represent the active status.
     */
    public void setDeviceManagerActiveStatus(boolean activeStatus) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "setDeviceManagerActiveStatus :: " + activeStatus);
        this.mDeviceManagerIsActive = activeStatus;
    }

    /**
     * @brief Method to set device list instance details
     * @param details : represent the details regarding the device details fragment creation
     */
    public void setDeviceListInstanceDetails(String details) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setDeviceListInstanceDetails: " + details);
        mDeviceListInstance = details;
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for DeviceDetailsFragment instance
         */
        private final WeakReference<DeviceDetailsFragment> mDeviceDetailsFragment;

        /**
         * @brief Constructor
         * @param deviceDetailsFragment : DeviceDetailsFragment instance
         */
        public OnResumeHandler(DeviceDetailsFragment deviceDetailsFragment) {
            mDeviceDetailsFragment = new WeakReference<>(deviceDetailsFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            DeviceDetailsFragment deviceDetailsFragmentInstance = mDeviceDetailsFragment.get();
            if (deviceDetailsFragmentInstance == null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "deviceDetailsFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.DDF_HM_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            if (type == ON_RESUME) {
                deviceDetailsFragmentInstance.handleOnResume();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Unhandled type");
            }
            TraceLog.exitLog();
        }
    }
}