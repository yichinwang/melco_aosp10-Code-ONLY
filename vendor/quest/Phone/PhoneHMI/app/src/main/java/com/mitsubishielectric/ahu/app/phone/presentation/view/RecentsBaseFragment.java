/**
 * @file        PhoneBookBaseFragment.java
 * @brief       Class used to display base fragment of Recents
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A.V
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.PagerAdapter;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.TabItemView;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Class used to display base fragment of Recents.
 */
public class RecentsBaseFragment extends Fragment implements IBasePager, IRecentsView,
        IDeviceDetailsView {

    /**
     * Fragment page position in the view pager
     */
    private int mFragmentPagePosition = PagerAdapter.POSITION_NONE;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store the Screen id.
     */
    private  int mScreenId;

    /**
     * Instance of IRecentsPresenter.
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of RecentsFragment
     */
    private RecentsFragment mRecentsFragment = new RecentsFragment();

    /**
     * To store active status of device.
     */
    private boolean mIsActive = false;

    /**
     * Instance of StatusBarManager.
     */
    private StatusBarManager mStatusBarManager;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Variable to store active device id.
     */
    private String mActiveDeviceId;

    /**
     * ContactInfoFragment instance
     */
    private ContactInfoFragment mContactInfoFragment;

    /**
     * @brief Constructor used to set RecentsBaseFragment values.
     */
    public RecentsBaseFragment() {
        TraceLog.entryLog();
        mRecentsPresenter = RecentsPresenter.getInstance(mContext);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                RecentsBaseFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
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
        mFragmentLog.logOnCreateView();
        mStatusBarManager = StatusBarManager.getInstance(getActivity());
        mRecentsPresenter.addView(this);
        mDeviceDetailsPresenter.addView(this);
        mIsActive = true;
        View view = inflater.inflate(R.layout.fragment_recent_base, container, false);
        mContext = view.getContext();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface view
     * @param view : The View for the fragment's UI.
     * @param savedInstanceState : Contains the data that most recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        //CACDF-94669 : Fix for long delay in opening Phone application
        Handler fragmentDelayHandler = new Handler();
        fragmentDelayHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RBF_onViewCreated_displayFragment");
                mScreenId = mRecentsPresenter.getLastViewedScreen();
                mLogUtility.info(PhoneHmiLogIds.RECENT_BASE_FRAGMENT_ON_CREATE_LAST_VIEWED_SCREEN, mScreenId);
                displayFragment(mScreenId, getArguments());
            }
        }, PhoneHmiConstants.FRAGMENT_DELAY_HANDLER_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden method called when page is destroyed.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        TraceLog.entryLog();
        mIsActive = false;
        mDeviceDetailsPresenter.removeView(this);
        mRecentsPresenter.removeView(this);
        TraceLog.exitLog();
    }

    /**
     * @brief method to get current value of the user-visible hint on this fragment.
     * @param isVisibleToUser : visibility to user
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && isResumed()) {
            if (mRecentsPresenter != null && mStatusBarManager != null && mIsActive) {
                mRecentsPresenter.setCurrentHmiScreen(mScreenId);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.RBF_SUVH_MRCNTS_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE, mIsActive);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " mRecentsPresenter/mStatusBarManager is null" + mIsActive);
            }
        }
    }

    /**
     * @brief Method to dismiss contact info if open.
     */
    public void dismissContactInfo() {
        TraceLog.entryLog();
        //CACDF-83129 : Crash fix
        //Need to close the fragment only if it is attached to activity
        if (isAdded()) {
            Fragment dialogFragment = getChildFragmentManager()
                    .findFragmentByTag(PhoneHmiConstants.CONTACT_INFO_FRAGMENT);
            ContactInfoFragment contactInfoFragment = null;
            if (dialogFragment instanceof ContactInfoFragment) {
                contactInfoFragment = (ContactInfoFragment) dialogFragment;
            }
            if (contactInfoFragment != null && contactInfoFragment.getIsActive()) {
                contactInfoFragment.exitRecentInfoForce();
                mDeviceDetailsPresenter.setContactInfoPopupStatus(false);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactinfo null or inactive");
                mLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_BASE_DISMISS_INFO_NULL);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Overridden method invoked on resume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mFragmentLog.logOnResume();
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function when page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " onPageSelected");
        mLogUtility.info(PhoneHmiLogIds.PH_RECENT_BASE_FRAGEMENT_ON_PAGE_SELECTED);
        if (mRecentsPresenter != null && mStatusBarManager != null) {
            mRecentsPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT);
            mStatusBarManager.setStatusBarVisibility();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.RECENTS_BASE_PRESENTER_STATUS_MANAGER_NULL_PAGE_SELECTED,
                    "Presenter " + mRecentsPresenter + "Status " + mStatusBarManager);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " mRecentsPresenter/mStatusBarManager is null" + mIsActive);
        }
        if (mRecentsFragment != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " mRecentsFragment.getIsActive() : " + mRecentsFragment.getIsActive());
            mLogUtility.info(PhoneHmiLogIds.PH_RBF_ON_PAGE_SELECTED_RF_ACTIVE_STATUS,
                    mRecentsFragment.getIsActive(),
                    "mRecentsFragment.getIsActive(): "
                            + mRecentsFragment.getIsActive());
        } else {
            mLogUtility.warn(PhoneHmiLogIds.RBF_OPS_MRCNTS_FRGMNT_NULL);
        }
        String deviceId = mDeviceDetailsPresenter.getActivePhone();
        if (mRecentsFragment != null && mRecentsFragment.getIsActive()) {
            if (deviceId != null && !deviceId.equals(mActiveDeviceId)) {
                mActiveDeviceId = deviceId;
                mRecentsFragment.loadRecentFragment();
            } else {
                mRecentsFragment.refreshConnectedDeviceDetails(null);
            }
            mRecentsFragment.onPageSelected();
        } else {
            //Fix for crash IllegalStateException CACDF-85825
            if (isAdded()) {
                Fragment dialogFragment = getChildFragmentManager()
                        .findFragmentByTag(PhoneHmiConstants.CONTACT_INFO_FRAGMENT);
                ContactInfoFragment contactInfoFragment = null;
                if (dialogFragment instanceof ContactInfoFragment) {
                    contactInfoFragment = (ContactInfoFragment) dialogFragment;
                    if (contactInfoFragment != null && contactInfoFragment.getIsActive()) {
                        contactInfoFragment.loadContactInfoScreen();
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page Unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_RECENT_BASE_FRAGEMENT_ON_PAGE_UNSELECTED);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageUnSelected");
        if (mDeviceDetailsPresenter != null) {
            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(getContext())) {
                mDeviceDetailsPresenter.setUserSelectedId(null);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
        }
        if (mRecentsFragment != null) {
            mRecentsFragment.onPageUnSelected();
            mRecentsFragment.setLastPosition(PhoneHmiConstants.START_POSITION);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mRecentsFragment is null");
            mLogUtility.warn(PhoneHmiLogIds.RBF_OPUS_MRCNTS_FRGMNT_NULL);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onTabClicked(boolean status) {

    }

    /**
     * @brief Overridden function called when the fragment is paused.
     */
    @Override
    public void onPause() {
        super.onPause();
        mDeviceDetailsPresenter.setUserSelectedId(null);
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
     * @brief Overridden method used for updating phonebook based on connection status.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        //Do Nothing.
    }

    /**
     * @brief This method is used for handling the recents status change events.
     * @param deviceId : Represents the device id.
     * @param recentListSize : Size of the RecentsList.
     */
    @Override
    public void notifyRecentsListChanged(String deviceId, int recentListSize){
        //Do Nothing.
    }

    /**
     * @brief This method is used for loading fragment based on download data item click.
     */
    @Override
   public  void onDownloadDataItemClick(){
        //Do Nothing.
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        mActiveDeviceId = deviceId;
        //Do Nothing.
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        TraceLog.entryLog();
        mScreenId = screenId;
        displayFragment(screenId, bundle);
        TraceLog.exitLog();
    }


    /**
     *@brief Method used for exit to Recents Screen.
     * @param position : index position.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void replaceContactInfoScreen(int position, String deviceId) {
        TraceLog.entryLog();
        mScreenId = PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT;
        if (getUserVisibleHint() && isResumed()) {
            if (mStatusBarManager != null && mIsActive) {
                mRecentsPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.RBF_RCIS_MRCNTS_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE, mIsActive);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " mRecentsPresenter/mStatusBarManager is null" + mIsActive);
            }
        }
        if (deviceId.equals(mDeviceDetailsPresenter.getActivePhone())) {
            mRecentsFragment.setLastPosition(position);
        }
        displayFragment(mScreenId, null);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        TraceLog.entryLog();
        displayFragment(PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT, null);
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
     * @brief This callback is notified when recent list count is zero.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void notifyZeroRecentList(String deviceId) {
        TraceLog.entryLog();
        if (mRecentsFragment != null) {
            mRecentsFragment.notifyZeroRecentList(deviceId);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PH_RBF_ZERO_RECENT_LIST_RECENT_FRAGMENT_NULL);
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mRecentsFragment is null");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Called when a tab is touched.Touch may happen to enabled or disabled tab.
     * @param tab : The tab that was touched.
     * @param status : The status of the touched tab.True-Enabled Tab,False-Disabled Tab.
     */
    @Override
    public void onTabTouched(TabItemView tab, boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onTabTouched" + status);
        mLogUtility.info(PhoneHmiLogIds.PH_RBF_ON_TAB_TOUCH, status);
        if (status) {
            tab.setSoundEffectsEnabled(true);
        } else {
            tab.setSoundEffectsEnabled(false);
            mDeviceDetailsPresenter.playRejectionTone();

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the screen change status.
     * @param screenId : id of the screen.
     */
    @Override
    public void onChangeScreen(int screenId) {
        //Do Nothing.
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
     * @brief Method invoked when device data status is changed.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do Nothing.
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //Do Nothing.
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the favorite device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //Do Nothing.
    }

    /**
     * @brief This method is used to handle the connected device details events
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        //Do Nothing.
    }

    /**
     * @brief This method is used to handle the multi phone support status
     * @param status : Multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //Do Nothing.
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
     * @brief Method to notify dnd status change.
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //Do nothing.
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //Do Nothing.
    }

    /**
     * @brief Get function for screen active status
     * @return boolean : Return the screen active status
     */
    public boolean getIsActive() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.RECENT_BASE_FRAGMENT_IS_ACTIVE, mIsActive,
                "mIsActive " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    /**
     * @brief Method used to set screen visibility status.
     * @param screenStatus : screen visibility status.
     */
    public void setScreenShowingStatus(boolean screenStatus) {
        TraceLog.entryLog();
        if (mRecentsFragment != null && mRecentsFragment.getIsActive()) {
            mRecentsFragment.setScreenShowingStatus(screenStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to display screen based on the screen id.
     * @param screenId : Integer value represents various screen id.
     * @param bundle : bundle values
     */
    private void displayFragment(int screenId, Bundle bundle) {
        TraceLog.entryLog();
        if (isAdded()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ScreenId:" + screenId);
            mLogUtility.info(PhoneHmiLogIds.RECENT_BASE_FRAGMENT_SCREEN_ID, screenId,
                    "ScreenId:" + screenId);
            mRecentsPresenter.setLastViewedScreen(screenId);
            switch (screenId) {
                case PhoneHmiConstants.SCREEN_ID_CONTACT_INFO:
                    if (mContactInfoFragment == null) {
                        mLogUtility.info(PhoneHmiLogIds.RECENT_BASE_FRAGMENT_CONTACT_INFO_FRAGMENT_NULL);
                        mContactInfoFragment = new ContactInfoFragment();
                    }
                    if (bundle != null) {
                        mContactInfoFragment.setArguments(bundle);
                    }
                    if (mContactInfoFragment.getIsActive()) {
                        mContactInfoFragment.loadContactInfoScreen();
                    } else {
                        if (getChildFragmentManager() != null && !getChildFragmentManager().isStateSaved()
                                && !mDeviceDetailsPresenter.getContactInfoPopupStatus()) {
                            mDeviceDetailsPresenter.setContactInfoPopupStatus(true);
                            mContactInfoFragment.setStyle(DialogFragment.STYLE_NO_TITLE, R.style.dialogFragment);
                            mContactInfoFragment.show(getChildFragmentManager(),
                                    PhoneHmiConstants.CONTACT_INFO_FRAGMENT);
                        }
                    }
                    break;
                case PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT:
                    if (mRecentsFragment.getIsActive()) {
                        mRecentsFragment.loadRecentFragment();
                    } else {
                        fragmentTransaction.replace(R.id.frame_layout_fragment_recent_base_container,
                                mRecentsFragment);
                        fragmentTransaction.commitAllowingStateLoss();
                    }
                    break;
                default:
                    break;
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PH_RBF_DISPLAY_FRAGMENT_NOT_ADDED);
        }
        TraceLog.exitLog();
    }
}
