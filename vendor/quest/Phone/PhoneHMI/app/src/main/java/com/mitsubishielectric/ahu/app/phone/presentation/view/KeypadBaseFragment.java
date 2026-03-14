/**
 * @file KeypadBaseFragment.java
 * @brief Fragment base class used to show keypad and driver distraction warning
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.PagerAdapter;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.TabItemView;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * Fragment base class used to show keypad and driver distraction warning
 */
public class KeypadBaseFragment extends Fragment implements IBasePager, IDriverDistractionView, ICallDetailsView {

    /**
     * String contants
     */
    private static final String PARAM_KEYPAD_FRAGMENT_NULL = "mKeypadFragment Null ";
    private static final String PARAM_KEYPAD_FRAGMENT_PORTRAIT_NULL = "mKeypadFragmentPortrait Null ";

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Fragment page position in the view pager
     */
    private int mFragmentPagePosition = PagerAdapter.POSITION_NONE;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Presenter instance of active call
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * integer Instance to store judgementState
     */
    private int mJudgementState;

    /**
     * Instance of KeypadFragment
     */
    private KeypadFragment mKeypadFragment;

    /**
     * Instance of 10.1 Portrait KeypadFragment
     */
    private KeypadFragmentPortrait mKeypadFragmentPortrait;

    /**
     * Instance of StatusBarManager.
     */
    private StatusBarManager mStatusBarManager;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Presenter instance of IPhoneBookPresenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Screen show status
     */
    private boolean mIsShowing = false;

    /**
     * @brief Constructor used to set KeypadFragment values.
     */
    public KeypadBaseFragment() {
        TraceLog.entryLog();
        if (PhoneUtilities.isTenPointOnePortraitVariant(super.getContext())) {
            // For 10.1 P KeypadFragmentPortrait will use.
            mKeypadFragmentPortrait = new KeypadFragmentPortrait();
        } else {
            // For all other variant KeypadFragment will use.
            mKeypadFragment = new KeypadFragment();
        }
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                KeypadBaseFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the
     *                           fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View Return the View for the fragment's UI, or null.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        setActiveStatus(true);
        mStatusBarManager = StatusBarManager.getInstance(getActivity());
        mCallDetailsPresenter.addView(this);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        setIsShowing(true);
        View view = inflater.inflate(R.layout.fragment_keypad_base, container, false);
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
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "KBF_onView_loadFragment");
                mJudgementState = mDriverDistractionPresenter.getDdState();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mJudgementState OnCreate" + mJudgementState);
                mLogUtility.info(PhoneHmiLogIds.KEYPAD_BASE_FRAGMENT_STATE, mJudgementState,
                        "mJudgementState OnCreate" + mJudgementState);
                loadFragment(mJudgementState);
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
        mFragmentLog.logOnDestroyView();
        setActiveStatus(false);
        setIsShowing(false);
        super.onDestroyView();
        mCallDetailsPresenter.removeView(this);
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        setIsShowing(true);
        loadFragment(mJudgementState);
        mLogUtility.info(PhoneHmiLogIds.KEYPAD_BASE_FRAGMENT_ON_PAGE_SELECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page Unselected
     */
    @Override
    public void onPageUnSelected() {
        setIsShowing(false);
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
     * @brief method to get current value of the user-visible hint on this fragment.
     * @param isVisibleToUser : visibility to user
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && isResumed()) {
            if (mPhoneBookPresenter != null && mStatusBarManager != null && mIsActive) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_DEFAULT_KEYPAD_TAB);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.KBF_SUVH_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL, mIsActive);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        " mPhoneBookPresenter/mStatusBarManager is null" + mIsActive);
            }
        }
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        mJudgementState = state;
        loadFragment(state);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + mJudgementState);
        mLogUtility.info(PhoneHmiLogIds.KEYPAD_BASE_FRAGMENT_JUDGEMENT_STATE, mJudgementState,
                "JudgementState: " + mJudgementState);
        TraceLog.exitLog();
    }

    /**
     * @brief method to load screen on the basis of driver distraction status .
     * @param judgementState : State of Driver Distraction
     */
    private void loadFragment(int judgementState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "judgementState : " + judgementState);
        if (!isAdded()) {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "KeypadBaseFragment is not added yet");
            return;
        }
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        if (PhoneUtilities.isTenPointOnePortraitVariant(getContext())) {
            // Method used to check whether screen variant is 10.1 P or not
            loadTenPointOnePortraitFragment(fragmentTransaction);
        } else {
            if (mKeypadFragment != null && mKeypadFragment.getActiveStatus()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "KeypadFragment.getActiveStatus(): " + mKeypadFragment.getActiveStatus());
                mLogUtility.info(PhoneHmiLogIds.KEYPAD_BASE_FRAGMENT_ACTIVE_STATUS,
                        mKeypadFragment.getActiveStatus(),
                        "KeypadFragment.getActiveStatus(): " + mKeypadFragment.getActiveStatus());
                mKeypadFragment.setKeypadUiComponent();
            } else {
                fragmentTransaction.replace(R.id.keypad_base_frame, mKeypadFragment)
                        .commitAllowingStateLoss();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Load TenPointOnePortrait Fragment Keypad and get active status
     * @param fragmentTransaction : fragmentTransaction to load different fragment
     */
    private void loadTenPointOnePortraitFragment(FragmentTransaction fragmentTransaction) {
        TraceLog.entryLog();
        if (mKeypadFragmentPortrait != null && mKeypadFragmentPortrait.getActiveStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "KeypadFragmentPortrait.getActiveStatus(): " + mKeypadFragmentPortrait.getActiveStatus());
            mLogUtility.info(PhoneHmiLogIds.KEYPAD_BASE_FRAGMENT_ACTIVE_STATUS,
                    mKeypadFragmentPortrait.getActiveStatus(),
                    "KeypadFragmentPortrait.getActiveStatus(): " + mKeypadFragmentPortrait.getActiveStatus());
            mKeypadFragmentPortrait.setKeypadCallOption();
        } else {
            fragmentTransaction.replace(R.id.keypad_base_frame, mKeypadFragmentPortrait)
                    .commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean : Return the screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "KeypadBaseFragment ActiveStatus: " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.KEYPAD_BASE_FRAGMENT_GET_ACTIVE_STATUS, mIsActive,
                "KeypadBaseFragment ActiveStatus: " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.entryLog();
        this.mIsActive = isActive;
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean isShowing() {
        return mIsShowing;
    }

    /**
     * @brief Set function to current screen is showing.
     * @param isShowing : Contains whether the current screen is showing.
     */
    public void setIsShowing(boolean isShowing) {
        this.mIsShowing = isShowing;
    }

    /**
     * @brief Method used to update screen based on the call status changes.
     * @param callDataList : List value represents various call status.
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callStatusChanged");
        if (PhoneUtilities.isTenPointOnePortraitVariant(getContext())) {
            getCallStatusChangedForTenPointOnePortrait(callDataList);
        } else {
            if (mKeypadFragment != null && mKeypadFragment.getActiveStatus()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadFragment ActiveStatus: " + mIsActive);
                mKeypadFragment.callStatusChangedForBase(callDataList);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PARAM_KEYPAD_FRAGMENT_NULL);
                mLogUtility.warn(PhoneHmiLogIds.KBF_CSC_MKEYPAD_FRGMNT_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update screen based on the call status changes.
     * @param callDataList : List value represents various call status.
     */
    private void getCallStatusChangedForTenPointOnePortrait(List<CallData> callDataList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getCallStatusChangedForTenPointOnePortrait");
        if (mKeypadFragmentPortrait != null && mKeypadFragmentPortrait.getActiveStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadFragmentPortrait ActiveStatus: " + mIsActive);
            mKeypadFragmentPortrait.callStatusChangedForBase(callDataList);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PARAM_KEYPAD_FRAGMENT_PORTRAIT_NULL);
            mLogUtility.warn(PhoneHmiLogIds.KBF_GCSCFTPOP_MKEYPAD_FRGMNT_PORTRAIT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief overrided method to update call duration
     * @param callId  : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state    :    Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        //Do Nothing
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
     * @brief Overridden function used to notify remove multicall screen.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        //Do Nothing
    }

    /**
     * @brief Overridden function used to notify close PU0047 popup.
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
        //Do Nothing
    }

    /**
     * @brief Method used to set visibility of call buttons corresponding to connected
     *        devices and active calls.
     */
    public void setKeypadCallOption() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setKeypadCallOption");
        if (PhoneUtilities.isTenPointOnePortraitVariant(getContext())) {
            setKeypadCallOptionForTenPointOnePortrait();
        } else {
            if (mKeypadFragment != null && mKeypadFragment.getActiveStatus()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadFragment ActiveStatus: " + mIsActive);
                mKeypadFragment.setKeypadUiComponent();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PARAM_KEYPAD_FRAGMENT_NULL);
                mLogUtility.warn(PhoneHmiLogIds.KBF_SKCO_MKEYPAD_FRGMNT_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set visibility of call buttons in 10.1 P corresponding to connected
     *        devices and active calls.
     */
    private void setKeypadCallOptionForTenPointOnePortrait() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setKeypadCallOptionForTenPointOnePortrait");
        if (mKeypadFragmentPortrait != null && mKeypadFragmentPortrait.getActiveStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadFragmentPortrait ActiveStatus: " + mIsActive);
            mKeypadFragmentPortrait.setKeypadCallOption();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PARAM_KEYPAD_FRAGMENT_PORTRAIT_NULL);
            mLogUtility.warn(PhoneHmiLogIds.KBF_SKCOFTPOP_MKEYPAD_FRGMNT_PORTRAIT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        setIsShowing(false);
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        setIsShowing(true);
    }

    /**
     * @brief : Called when a tab is touched.Click may happen to enabled or disabled tab.
     * @param tab : The tab that was clicked.
     * @param status : The status of the clicked tab.True-Enabled Tab,False-Disabled Tab.
     */
    @Override
    public void onTabTouched(TabItemView tab, boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onTabTouched" + status);
        mLogUtility.info(PhoneHmiLogIds.PH_KBF_ON_TAB_TOUCH, status);
        if (status) {
            tab.setSoundEffectsEnabled(true);
        } else {
            tab.setSoundEffectsEnabled(false);
            mDriverDistractionPresenter.playRejectionTone();
        }
        TraceLog.exitLog();
    }
}