/**
 * @file        CallDetailsFragment.java
 * @brief       Class used to hold current call details
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.PagerAdapter;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class mainly used to show current call details sequence and status details
 */
public class CallDetailsFragment extends Fragment implements IBasePager, ICallDetailsView, IPhoneBookView {

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Fragment page position in the view pager
     */
    private int mFragmentPagePosition = PagerAdapter.POSITION_NONE;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * SingleCallFragment instance to show single call details
     */
    private SingleCallFragment mSingleCallFragment;

    /**
     * MultiCallFragment instance to show multi call details
     */
    private MultiCallFragment mMultiCallFragment;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Screen created status.
     */
    private boolean mIsCreated = false;

    /**
     * Instance of StatusBarManager.
     */
    private StatusBarManager mStatusBarManager;

    /**
     * List to store the Call details
     */
    private List<CallData> mCallDataList;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    private FragmentLog mFragmentLog;

    /**
     * FrameLayout for hiding call screen
     */
    private FrameLayout mCallGrayout;

    /**
     * @brief Constructor used to set CallDetailsFragment values.
     */
    public CallDetailsFragment() {
        TraceLog.entryLog();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, CallDetailsFragment.class.getSimpleName());
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the
     *                  fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mStatusBarManager = StatusBarManager.getInstance(getActivity());
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mCallDetailsPresenter.addView(this);
        mSingleCallFragment = new SingleCallFragment();
        mMultiCallFragment = new MultiCallFragment();
        setActiveStatus(true);
        setCreatedStatus(true);
        mPhoneBookPresenter.addView(this);
        View view = inflater.inflate(R.layout.fragment_call_details, container, false);
        if (view != null) {
            mCallGrayout = view.findViewById(R.id.frame_layout_call_grayout);
        }
        //CACDF-167978 : Fix for 3 HFP connection at the same time.
        mCallDetailsPresenter.checkForReplacePopupDuringPairing();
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
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CDF_onViewCreated_loadScreen");
                loadScreen(mCallDetailsPresenter.getCurrentCalls());
            }
        }, PhoneHmiConstants.FRAGMENT_DELAY_HANDLER_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        mCallDetailsPresenter.removeView(this);
        mPhoneBookPresenter.removeView(this);
        setActiveStatus(false);
        setCreatedStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the current tab is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (getUserVisibleHint() && isResumed()) {
            if (mPhoneBookPresenter != null && mStatusBarManager != null && mIsActive) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_CALL_IN_PROGRESS);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                mLogerInstance.warn(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_STATUS_MANAGER_NULL_PAGE_SELECTED,
                        "presenter-: " + mPhoneBookPresenter + "Status-: " + mStatusBarManager);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        " mPhoneBookPresenter/mStatusBarManager is Null" + mIsActive);
            }
        }
        mCallDetailsPresenter.setCallScreenVisibleStatus(true);
        //For CL.
        updateScreenTransitionStatusToService(false);
        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            mSingleCallFragment.onPageSelected();
        } else if (mMultiCallFragment != null && mMultiCallFragment.getActiveStatus()) {
            mMultiCallFragment.onPageSelected();
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify service when call screen status changes.
     * @param screenTransitionStatus : status.
     */
    private void updateScreenTransitionStatusToService(boolean screenTransitionStatus) {
        TraceLog.entryLog();
        boolean isCarlifeProjectionActive = ProjectionDetailsPresenter.getInstance()
                .isCarlifeProjectionActive();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                " isCarlifeProjectionActive :: " + isCarlifeProjectionActive
                        + "screenTransitionStatus :: " + screenTransitionStatus);
        mLogerInstance.info(PhoneHmiLogIds.CDF_CAR_LIFE_STATUS,
                isCarlifeProjectionActive);
        mLogerInstance.info(PhoneHmiLogIds.CDF_SCRN_TRNSTN_STATUS,
                screenTransitionStatus);
        if (isCarlifeProjectionActive && mCallDataList != null
                && mCallDataList.size() > PhoneHmiConstants.CONSTANT_ZERO) {
            mCallDetailsPresenter
                    .checkAndNotifyCallScreenShowStatusToService(screenTransitionStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " No need to send the status :: ");
        }
        TraceLog.exitLog();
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
     * @brief Overridden function called when the fragment is resumed.
     */
    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();
        if (getUserVisibleHint() && isResumed()) {
            if (mPhoneBookPresenter != null && mStatusBarManager != null && mIsActive) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_CALL_IN_PROGRESS);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                mLogerInstance.warn(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_STATUS_MANAGER_NULL_ON_RESUME,
                        "presenter " + mPhoneBookPresenter + "status " + mStatusBarManager);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        " mPhoneBookPresenter/mStatusBarManager Is null" + mIsActive);
            }
        }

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
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_CALL_IN_PROGRESS);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                mLogerInstance.warn(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_STATUS_MANAGER_NULL_SET_VISIBLE_HINT,
                        "Presenter-: " + mPhoneBookPresenter + "status-: " + mStatusBarManager);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        " mPhoneBookPresenter/mStatusBarManager is null" + mIsActive);
            }
        }

    }

    /**
     * @brief Overridden function called when the current tab is not selected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        mCallDetailsPresenter.setCallScreenVisibleStatus(false);
        //CACDF-61195 - screen transition during CL call.
        updateScreenTransitionStatusToService(true);
        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            mSingleCallFragment.onPageUnSelected();
        } else if (mMultiCallFragment != null && mMultiCallFragment.getActiveStatus()) {
            mMultiCallFragment.onPageUnSelected();
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to update screen based on the call status changes.
     * @param callDataList : List value represents various call status.
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        loadScreen(callDataList);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to update call duration.
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            mSingleCallFragment.updateCallDuration(callId, duration);
        } else if (mMultiCallFragment != null && mMultiCallFragment.getActiveStatus()) {
            mMultiCallFragment.updateCallDuration(callId, duration);
        } else {
            mLogerInstance.warn(PhoneHmiLogIds.BOTH_SINGLE_AND_MULTI_CALL_SCREENS_ARE_NOT_ACTIVE,
                    "Both Single and multi call screens are not active");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "Both single and multi call screens are not Active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            mSingleCallFragment.callAudioTransferStatusChanged(deviceId, state);
        } else if (mMultiCallFragment != null && mMultiCallFragment.getActiveStatus()) {
            mMultiCallFragment.callAudioTransferStatusChanged(deviceId, state);
        } else {
            mLogerInstance.warn(PhoneHmiLogIds.BOTH_SINGLE_AND_MULTI_CALL_SCREENS_ARE_NOT_ACTIVE,
                    "Both Single And multi call screens are not active");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "Both Single And Multi call screens are not active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset call view.
     */
    public void resetCallView() {
        TraceLog.entryLog();
        if (mSingleCallFragment != null) {
            mSingleCallFragment.resetCallView();
        } else {
            mLogerInstance.warn(PhoneHmiLogIds.CDF_RCV_SINGLE_CALL_FRAGMENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to hide call layout
     * @param isVisible : Contains the value if call tab is currently visble or not
     */
    public void hideCallLayout(boolean isVisible) {
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "hideCallLayout isVisible" + isVisible);
        mLogerInstance.info(PhoneHmiLogIds.CDM_LAYOUT_VISIBLE, isVisible);
        if (isVisible) {
            if (mCallGrayout != null) {
                mCallGrayout.setVisibility(View.GONE);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "mCallGrayout is null" + isVisible);
            }
        } else {
            if (mCallGrayout != null) {
                mCallGrayout.setVisibility(View.VISIBLE);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "mCallGrayout is null" + isVisible);
            }
        }
    }

    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        TraceLog.entryLog();
        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            mSingleCallFragment.callMuteStatusChanged(micMuteStatus);
        } else if (mMultiCallFragment != null && mMultiCallFragment.getActiveStatus()) {
            mMultiCallFragment.callMuteStatusChanged(micMuteStatus);
        } else {
            mLogerInstance.warn(PhoneHmiLogIds.BOTH_SINGLE_AND_MULTI_CALL_SCREENS_ARE_NOT_ACTIVE,
                    "Both Single And Multi Call screens are not active");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "Both Single And Multi Call Screens are not active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove the multi call screen.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        TraceLog.entryLog();
        loadScreen(callDataList);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to close PU0047 Popup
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
     * @brief Close End and Dial popup
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        //Do Nothing
    }

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.IS_ACTIVE, isActive,
                "Both single and multi call screens are not active-:");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive: " + isActive);
        this.mIsActive = isActive;
        mCallDetailsPresenter.setActiveStatus(mIsActive);
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean : Return the screen active status
     */
    public boolean getActiveStatus() {
        mLogerInstance.info(PhoneHmiLogIds.IS_ACTIVE, mIsActive,
                "Both single and multi call screens are not active-");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive-: " + mIsActive);
        return mIsActive;
    }

    /**
     * @brief Set function for screen created status
     * @param isActive : Contains the screen created status
     */
    public void setCreatedStatus(boolean isActive) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive:- " + isActive);
        this.mIsCreated = isActive;
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean : Return the screen active status
     */
    public boolean getCreatedStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive-- " + mIsCreated);
        return mIsCreated;
    }

    /**
     * @brief Function used to display the screen based on the call data list.
     * @param callDataList : Contains the call detail list
     */
    private void loadScreen(List<CallData> callDataList) {
        TraceLog.entryLog();
        // Fix for crash in CACDF-101198
        if (!isAdded()) {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CallDetailsFragment is not added yet");
            mLogerInstance.warn(PhoneHmiLogIds.CDF_LOAD_SCRN_CALL_DETALS_FRAGMENT_NOT_ADDED);

            return;
        }
        this.mCallDataList = new ArrayList<>(callDataList);
        if (callDataList != null && !callDataList.isEmpty()) {
            FragmentManager fragmentManager = getChildFragmentManager();
            if (fragmentManager != null) {
                FragmentTransaction fragmentTransaction = fragmentManager
                        .beginTransaction();
                int callCount = PhoneUtilities.getCallCount(callDataList);
                mLogerInstance.info(PhoneHmiLogIds.IS_ACTIVE, callCount,
                        "callCount");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount " + callCount);
                if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE) {
                    loadSingleCallScreen(callDataList, fragmentTransaction);
                } else if (callCount > PhoneHmiConstants.CALL_COUNT_SINGLE) {
                    loadMultiCallScreen(callDataList, fragmentTransaction);
                } else {
                    // Do Nothing
                }
            }
        } else {
            mLogerInstance.warn(PhoneHmiLogIds.CALL_DATA_LIST_NULL,
                    "callDataList value is null or empty");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList value is null or empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to display the multi call call screen based on the call data list.
     * @param callDataList : callDataList
     * @param fragmentTransaction : fragmentTransaction
     */
    private void loadMultiCallScreen(List<CallData> callDataList,
                                     FragmentTransaction fragmentTransaction) {
        if (!mMultiCallFragment.getActiveStatus()) {
            mSingleCallFragment.setActiveStatus(false);
            fragmentTransaction.replace(R.id.frame_layout_call_details,
                    mMultiCallFragment).commitAllowingStateLoss();
            fragmentTransaction.addToBackStack(null);
            mMultiCallFragment.setCallData(callDataList);
        } else {
            mMultiCallFragment.setCallData(callDataList);
            mMultiCallFragment.refreshScreen();
            mLogerInstance.info(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_IS_ALREADY_ADDED_IN_STAGE,
                    "MultiCallFragment is already added in stage");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "MultiCallFragment is already added in stage");
        }
    }

    /**
     * @brief Function used to display the single call screen based on the call data list.
     * @param callDataList : callDataList
     * @param fragmentTransaction : fragmentTransaction
     */
    private void loadSingleCallScreen(List<CallData> callDataList,
                                      FragmentTransaction fragmentTransaction) {
        if (!mSingleCallFragment.getActiveStatus()) {
            mMultiCallFragment.setActiveStatus(false);
            fragmentTransaction.replace(R.id.frame_layout_call_details,
                    mSingleCallFragment).commitAllowingStateLoss();
            fragmentTransaction.addToBackStack(null);
            mSingleCallFragment.setCallData(callDataList);
        } else {
            mSingleCallFragment.setCallData(callDataList);
            mSingleCallFragment.refreshScreen();
            mLogerInstance.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_IS_ALREADY_ADDED_IN_STAGE,
                    "SingleCallFragment is already added in stage");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "SingleCallFragment is already added in stage");
        }
    }


    /**
     * @brief Function used to get the current call details.
     * @return List&lt;CallData&gt; : Return current call details.
     */
    public List<CallData> getCurrentCallDetails() {
        TraceLog.entryLog();
        if (mCallDetailsPresenter == null) {
            mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        }
        List<CallData> callDataList = mCallDetailsPresenter.getCurrentCalls();
        TraceLog.exitLog();
        return callDataList;
    }

    /**
     * @brief Method used for notifying device data status change from PhoneBookPresenter to
     *        PhoneBookView.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        //Do nothing
    }

    /**
     * @brief This method is used for handling the contacts list change event.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        if (deviceId != null && mCallDataList != null) {
            updateActiveCall();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceId is null or mCallDataList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the contacts download complete events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId, int contactListSize) {
        //Do nothing
    }

    @Override
    public void onActivePhoneChanged(String deviceId) {
        //Do nothing
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData> favoriteContactDataList) {
        //Do nothing
    }

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName : Represents the search result display name.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     */
    @Override
    public void notifyKeypadSearchResult(String searchDisplayName, String searchResultNumber,
                                         String searchText, int searchResultCount) {
        //Do nothing
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //Do nothing
    }

    /**
     * @brief Method used for returning to Phone book Screen.
     * @param position : index position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String deviceId) {
        //Do nothing
    }

    /**
     * @brief Method used for loading search in progress screen.
     */
    @Override
    public void loadSearchInProgress() {
        //Do nothing
    }

    /**
     * @brief Method used for notifying the keyboard search result.
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        //Do nothing
    }

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        //Do nothing
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        //Do nothing
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //Do nothing
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (emergencyNumbers != null && !emergencyNumbers.isEmpty() && mSingleCallFragment != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SCF notifyEmergencyNumberChanged() invoked ");
            mSingleCallFragment.notifyEmergencyNumberChanged(emergencyNumbers);
            if (mCallDataList != null) {
                updateActiveCall();
            } else {
                mLogerInstance.warn(PhoneHmiLogIds.CDF_NENC_MCALL_DATA_LIST_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "emergencyNumbers or mSingleCallFragment null");
            mLogerInstance.warn(PhoneHmiLogIds.CDF_EMERGENCY_NMBR_OR_MSCF_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the contacts list change event.
     */
    private void updateActiveCall() {
        TraceLog.entryLog();
        int callCount = PhoneUtilities.getCallCount(mCallDataList);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CDF_UAC_CALLCOUNT" + callCount);
        mLogerInstance.info(PhoneHmiLogIds.CDF_UAC_CALL_COUNT, callCount);
        if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE) {
            mSingleCallFragment.switchToUpdateActiveCallInformation();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Single call in CDF : ");
        } else if (callCount > PhoneHmiConstants.CALL_COUNT_SINGLE) {
            mMultiCallFragment.switchToUpdateMultiCallInformation();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Multi call in CDF : ");
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Not single or multi call");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify dnd status change.
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //Do nothing
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //Do nothing
    }
}
