/**
 * @file        PhoneFragment.java
 * @brief       Base fragment of Phone application
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.PhoneMainActivity;
import com.mitsubishielectric.ahu.app.phone.PhoneMenuBarSupport;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.FragmentVisibilityChecker;
import com.mitsubishielectric.ahu.app.phone.common.HistoricalData;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DeviceDiscoveryHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DriverDistractionLockPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ProjectionSecondaryPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.PhoneHMIManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IIncomingCallPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPersonalAccountPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IncomingCallPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PersonalAccountPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.MultiPagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.PagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.view.HorizontalDotedProgressBar;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * @brief This class initiate service binding and load required screens.
 */
public class PhoneFragment extends Fragment implements IPhoneView, MultiPagerFragment
        .IPageChangeListener, IDeviceDetailsView, IWidgetEntryActionListener,
        IRootUpdater, MultiPagerFragment.IMultiPagerAddListener, IDriverDistractionView,
        IRecentsView, IProjectionStatusChange, IConnectionStatusListener {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * List to store the packages to be excluded for removing fakehighlight
     */
    private static final List<String> PACKAGES_TO_NOT_REMOVE_FAKE_HGHLT = Arrays.asList(
            PhoneHmiConstants.PHONE_PACKAGE, PhoneHmiConstants.CAMERA_PACKAGE);


    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnResumeHandler mOnResumeHandler;

    /**
     * instance of Context
     */
    private Context mContext;

    /**
     * instance of Intent
     */
    private Intent mIntent;

    /**
     * Instance of Intent after MultiPagerFragment creation
     */
    private Intent mIntentAfterMultiPager;

    /**
     * Flag used to know the launch mode.
     */
    private boolean mLaunchMode = true;

    /**
     * Instance to identify the bind success
     */
    private boolean mBindSuccessValue;

    /**
     * Instance to identify the phone module is active or not.
     */
    private boolean mPhoneModuleActive;

    /**
     * Array list instance of PagerFragment used to set fragments to view pager
     */
    private ArrayList<PagerFragment> mPagerFragments = new ArrayList<>();

    /**
     * PageGroupViewFragment instance to show tab view
     */
    private MultiPagerFragment mMultiPagerFragment;

    /**
     * PageGroupViewFragment instance to show Phone Book Pager Fragment
     */
    private PagerFragment mPhoneBookPagerFragment;

    /**
     * PageGroupViewFragment instance to show Recent Pager Fragment
     */
    private PagerFragment mRecentPagerFragment;

    /**
     * PageGroupViewFragment instance to show KeyPad Pager Fragment
     */
    private PagerFragment mKeypadPagerFragment;

    /**
     * PageGroupViewFragment instance to show Device Pager Fragment
     */
    private PagerFragment mDevicePagerFragment;

    /**
     * PageGroupViewFragment instance to show Favorite Pager Fragment
     */
    private PagerFragment mFavoritePagerFragment;

    /**
     * PageGroupViewFragment instance to show Call Pager Fragment
     */
    private PagerFragment mCallPagerFragment;

    /**
     * Fragment instance to bottom bar view
     */
    private BottomBarFragment mBottomBarFragment;

    /**
     * Instance of Discovery Handler
     */
    private DeviceDiscoveryHandler mDeviceDiscoveryHandler = null;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Runnable instance to implement resume handler
     */
    private Runnable mRunnable;

    /**
     * Time handler for resume
     */
    private Handler mResumeHandler;

    /**
     * Handler to perform loading of fragments
     */
    private Handler mFragmentDelayHandler = null;

    /**
     * Presenter class of DeviceDetails
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Presenter class of DeviceSettings
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Presenter class of PhoneFragment
     */
    private IPersonalAccountPresenter mPersonalAccountPresenter;

    /**
     * Boolean used to set the module switch status
     */
    private boolean mIsCallTabSwitchRequired = false;

    /**
     * Boolean used to check if device manager service is connected or not
     */
    private boolean mDmServiceConnected = false;

    /**
     * Variable used to set the current tab in tab switch.
     */
    private int mCurrentTab = PhoneHmiConstants.RESET_TAB_INDEX;

    /**
     * Variable used to set the previous tab in tab switch.
     */
    private int mPreviousTab = PhoneHmiConstants.RESET_TAB_INDEX;

    /**
     * Instance of IWidgetEntryActionListener.
     */
    private IWidgetEntryActionListener mWidgetEntryActionListener;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Fragment objects added to tab view
     */
    private KeypadBaseFragment mKeypadBaseFragment;
    private PhoneBookBaseFragment mPhoneBookBaseFragment;
    private PhoneBookBaseFragmentForVariant mPhoneBookBaseFragmentVariant;

    private RecentsBaseFragment mRecentsBaseFragment;
    private FavoriteContactsFragment mFavoriteContactsFragment;
    private CallDeviceCommonBaseFragment mCallDeviceCommonBaseFragment;

    /**
     * Instance of class which handles view actions.
     */
    private CallBackgroundActiveListener mCallback;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of IRecentsPresenter.
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Integer Instance to store judgementState
     */
    private int mDdJudgementState;

    /**
     * Boolean Instance to store DdState.
     */
    private boolean mDdStateChanged;

    /**
     * Instance of CallDetailsFragment.
     */
    private CallDetailsFragment mCallDetailsFragment;

    /**
     * Instance of DeviceDetailsFragment.
     */
    private DeviceDetailsFragment mDeviceDetailsFragment;

    /**
     * Instance of Go to device manager fragment
     */
    private GoToDeviceManagerFragment mGToDeviceManagerFragment;

    /**
     * Instance of BottomBar layout
     */
    private FrameLayout mBottomBarLayout;

    /**
     * Instance of relative Layout container.
     */
    private RelativeLayout mPhoneFragmentContainer;

    /**
     * Instance of progress bar linear layout container
     */
    private ConstraintLayout mProgressBarLinearLayoutContainer;

    /**
     * Variable to store ProgressBarView instance.
     */
    private View mProgressBarView;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Projection connection status.
     */
    private int mCarplayConnectionStatus;

    /**
     * Boolean value to identify call screen visibilty
     */
    private boolean mIsCallTabActiveEpf;

    /**
     * Boolean instance to mDeviceManagerSwitchRequired
     */
    private boolean mDeviceManagerSwitchRequired = false;

    /**
     * Instance of MenuBarSupport
     */
    private MenuBarSupport mMenuBarSupport;

    /**
     * Instance of PhoneMenuBarSupport.
     */
    private PhoneMenuBarSupport mPhoneMenuBarSupport;

    /**
     * Instance of DeviceDetailsFragment Layout Popup
     */
    private FrameLayout mDeviceDetailsFragmentLayoutPopup;

    /**
     * Instance of DeviceDetailsFragment Layout
     */
    private FrameLayout mDeviceDetailsFragmentLayout;

    /**
     * Instance of to store go to device manager screen visible status
     */
    private boolean mIsGToDeviceManagerFragmentIsShowing = false;

    /**
     * @brief Constructor used to set PhoneFragment values.
     */
    public PhoneFragment() {
        TraceLog.entryLog();
        mMenuBarSupport = MenuBarSupport.getInstance(mContext);
        mPhoneMenuBarSupport = PhoneMenuBarSupport.getInstance(mContext);
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mRecentsPresenter = RecentsPresenter.getInstance(mContext);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(mContext);
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mPersonalAccountPresenter = PersonalAccountPresenter.getInstance(getContext());
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                PhoneFragment.class.getSimpleName());
        mBindSuccessValue = false;
        mOnResumeHandler = new OnResumeHandler(this);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mBindSuccessValue : "
                + mBindSuccessValue);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_CONSTRUCTOR_BIND_SUCCESS_VALUE, mBindSuccessValue,
                "mBindSuccessValue : " + mBindSuccessValue);
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View :Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater,
                             @Nullable ViewGroup container, Bundle savedInstanceState) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_CREATE_VIEW);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "oncreateview PF");
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_phone, container, false);
        mContext = view.getContext();
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            mRecentsPresenter.addView(this);
        }
        mPhoneFragmentPresenter.addView(this);
        mDeviceDetailsPresenter.addView(this);
        mDeviceDetailsPresenter.addConnectionListener(this);
        //Initializes the presenter classed inorder to listen the notifications
        PhoneBookPresenter.getInstance();
        RecentsPresenter.getInstance(mContext);
        mCallback = (CallBackgroundActiveListener) getContext();
        mPhoneBookPagerFragment = new PagerFragment();
        mRecentPagerFragment = new PagerFragment();
        mKeypadPagerFragment = new PagerFragment();
        mDevicePagerFragment = new PagerFragment();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            mFavoritePagerFragment = new PagerFragment();
            mBottomBarFragment = new BottomBarFragment();
            mBottomBarLayout = view.findViewById(R.id.frame_layout_bottom_bar);
            //CACDF-94916 : Show loading screen before Phone application is displayed
            mPhoneFragmentContainer = view.findViewById(R.id.constraint_layout_phone);
            mProgressBarLinearLayoutContainer = view.findViewById(R.id.linear_layout_main_activity_progress_container);
            mProgressBarView = view.findViewById(R.id.progress_bar_loading);
            showProgressBar(true);
            mGToDeviceManagerFragment = new GoToDeviceManagerFragment();
            mCallPagerFragment = new PagerFragment();
        } else {
            mDeviceDetailsFragmentLayout = view.findViewById(R.id.frame_layout_page_view_holder);
            mDeviceDetailsFragmentLayoutPopup = view.findViewById(R.id.frame_layout_page_view_holder_popup);
        }
        mMultiPagerFragment = new MultiPagerFragment();
        mKeypadBaseFragment = new KeypadBaseFragment();
        mPhoneBookBaseFragment = new PhoneBookBaseFragment();
        mPhoneBookBaseFragmentVariant = new PhoneBookBaseFragmentForVariant();
        mCallDeviceCommonBaseFragment = new CallDeviceCommonBaseFragment();
        mRecentsBaseFragment = new RecentsBaseFragment();
        mFavoriteContactsFragment = new FavoriteContactsFragment();
        mCallDetailsFragment = new CallDetailsFragment();
        mDeviceDetailsFragment = new DeviceDetailsFragment();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone Fragment initialize");
        mPhoneFragmentPresenter.initialize(getContext());
        mPhoneBookBaseFragment.setWidgetEntryActionListener(this);
        mPhoneBookBaseFragmentVariant.setWidgetEntryActionListener(this);
        mMultiPagerFragment.addOnPageChangeListener(this);
        mPhoneFragmentPresenter.addProjectionStatusChangedListener(this);
        // To get the callback of multipager created.
        mMultiPagerFragment.setMultiPagerAddListener(this);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        mDdJudgementState = mDriverDistractionPresenter.getDdState();
        stopPairingStatus(mDdJudgementState);
        if (mPhoneFragmentPresenter != null) {
            // when the phone screen is in pause state, notify the status to phone service
            mPhoneFragmentPresenter.setPhoneModuleActiveStatus(true);
        }
        if (mCallDetailsPresenter != null) {
            boolean isIncomingCallAvailable = mCallDetailsPresenter.isIncomingCallAvailable();
            sLogUtility.info(PhoneHmiLogIds.PF_IS_INCOMING_CALL_AVAILABLE, isIncomingCallAvailable);
            if (isIncomingCallAvailable && mCallDetailsPresenter.getIncomingCallDisplayStatus()
                    != PopupConstants.DISPLAY_STATUS_DISPOSE) {
                PhoneMainActivity activity = PhoneMainActivity.getInstance();
                if (activity != null) {
                    activity.displayBackgroundGrayOut();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activity is null");
                    sLogUtility.warn(PhoneHmiLogIds.PF_OCV_ACTIVITY_NULL);
                }
            }
        }
        checkDmServiceConnected();
        loadScreen();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method to set the visibility of mMediaActivityRoot view
     * @param visibility : View.GONE or VISIBLE or INVISIBLE
     */
    public void setVisibilityOfLinearLayout(int visibility) {
        TraceLog.entryLog();
        if (mDeviceDetailsFragmentLayout != null) {
            mDeviceDetailsFragmentLayout.setVisibility(visibility);

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PMA setVisibilityOfPhoneScreen mPhoneParentLayout null");
        }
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
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.setDmPhoneBindStatus(false);
            //CACDF-157321 : Enable Add device button when Phone app destroyed
            mDeviceDetailsPresenter.setAddDeviceButtonState(true);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onDestroyView!!");
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_DESTROY_VIEW);
        mPhoneFragmentPresenter.deInitialize(getContext());
        //mPhoneFragmentPresenter.removeListener();
        mPhoneFragmentPresenter.removeView(this);
        mDeviceDetailsPresenter.removeView(this);
        mDriverDistractionPresenter.removeDdStateChangeListener(this);
        mDeviceDetailsPresenter.removeConnectionListener(this);
        if (mPhoneBookBaseFragmentVariant != null) {
            mPhoneBookBaseFragmentVariant.removeWidgetEntryActionListener(this);
        }
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            mRecentsPresenter.removeView(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called on destroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_DESTROY);
        mFragmentLog.logOnDestroy();
        mCallDeviceCommonBaseFragment = null;
        if (mPhoneFragmentPresenter != null) {
            // when the phone screen is not shown, notify the status to phone service
            sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_DESTROY_ON_PHONE_SCREEN_HIDDEN);
            //FRCR-1073:Reset APP menu highlight flag
            mPhoneFragmentPresenter.resetAppMenuHighlightFlags();
            mPhoneFragmentPresenter.onPhoneScreenHidden();
            // Fix for CACDF-132409 Blank screen issue in 7" - Start
            // After theme mode change, application recreated but variables not properly cleared
            String highlightedPackageName = mPhoneFragmentPresenter.getHighlightedModulePackageName();
            if (highlightedPackageName != null && mPhoneMenuBarSupport != null) {
                mPhoneMenuBarSupport.setOrRemoveMenuBarHighlight(highlightedPackageName, false);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "lastModulePackageName or mPhoneMenuBarSupport is null");
                sLogUtility.warn(PhoneHmiLogIds.PF_ON_DESTROY_LAST_MODULE_PAC_OR_MENU_SUP_NULL);
            }
            mPhoneFragmentPresenter.setHighlightedModulePackageName(null);
            mPhoneFragmentPresenter.setIsModuleSwitch(false);
            // Fix for CACDF-132409 Blank screen issue in 7" - End
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PF_OD_MPHN_FRGMNT_PRSNTR_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneFragmentPresenter is null");
        }
        mBindSuccessValue = false;
        TraceLog.exitLog();
    }

    /**
     * @brief  Getter method to get Phone module active status.
     * @return boolean : Returns true if phone module is active or else false
     */
    public boolean isPhoneModuleActive() {
        return mPhoneModuleActive;
    }

    /**
     * @brief Method to set Phone module active status.
     * @param mPhoneModuleActive : Set true if phone module is active or else false
     */
    public void setPhoneModuleActive(boolean mPhoneModuleActive) {
        this.mPhoneModuleActive = mPhoneModuleActive;
    }


    /**
     * @brief Assigns corresponding screen to different tabs.
     */
    @Override
    public void loadScreen() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_LOAD_SECREEN);

        //CACDF-37226 : Crash fix
        if (!isAdded()) {
            return;
        }
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            initializePagerFragmentsForSeven();
        } else {
            initializePagerFragmentsEpf();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Assigns corresponding screen to different tabs.
     */
    @Override
    public void loadScreenOnRebind() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_LOAD_SECREEN);

        //CACDF-37226 : Crash fix
        if (!isAdded()) {
            return;
        }
        changeMultipagerTabState();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show or hide progress bar.
     * @param isVisible : flag to show or hide.
     */
    private void showProgressBar(boolean isVisible) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PF_SHOW_PROGRESS_IS_VISIBLE, isVisible);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "showProgressBar:" + isVisible);
        if (isVisible) {
            mPhoneFragmentContainer.setVisibility(View.GONE);
            mProgressBarLinearLayoutContainer.setVisibility(View.VISIBLE);
            if (mProgressBarView instanceof HorizontalDotedProgressBar) {
                ((HorizontalDotedProgressBar) mProgressBarView).startAnimation();
            }
        } else {
            mPhoneFragmentContainer.setVisibility(View.VISIBLE);
            mProgressBarLinearLayoutContainer.setVisibility(View.GONE);
            if (mProgressBarView instanceof HorizontalDotedProgressBar) {
                ((HorizontalDotedProgressBar) mProgressBarView).stopAnimation();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Assigns corresponding screen to different tabs based on bind status
     */
    private synchronized void initializePagerFragmentsForSeven() {
        TraceLog.entryLog();
        boolean phoneServiceStatus = PhoneServiceInterface.getPhoneServiceConnected();
        boolean deviceManagerServiceStatus = DeviceServiceInterface.getDeviceServiceConnected();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                " phoneServiceStatus :" + phoneServiceStatus
                        + " deviceManagerServiceStatus : " + deviceManagerServiceStatus);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_CREATE_VIEW_PHONE_SERVICE_STATUS, phoneServiceStatus,
                "phoneServiceStatus :" + phoneServiceStatus);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_CREATE_VIEW_DEVM_SERVICE_STATUS, deviceManagerServiceStatus,
                "deviceManagerServiceStatus :" + deviceManagerServiceStatus);
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_INIT_PAGER_FRAG_BIND_STATUS, mBindSuccessValue);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mBindSuccessValue" + mBindSuccessValue);
        if (phoneServiceStatus && deviceManagerServiceStatus && !mBindSuccessValue) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "IPF_mDmServiceConnected:" + mDmServiceConnected);
            sLogUtility.info(PhoneHmiLogIds.PH_IPF_DMS_CONNECTED, mDmServiceConnected);
            if (!mDmServiceConnected) {
                mDeviceDetailsPresenter.setDmPhoneBindStatus(true);
            }
            mBindSuccessValue = true;
            initializePagerFragments();
            /*CACDF-163812 : checkIntent should be called after multipager initialized. So if bind success
            is notified at a delay, checkIntent was never called previously. Fixed this by calling checkIntent
            after bind success and multipager initialized.*/
            if (mIntentAfterMultiPager != null) {
                checkIntent(mIntentAfterMultiPager);
                mIntentAfterMultiPager = null;
                PhoneMainActivity.setCustomIntent(null);
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.PH_PFP_ALREADY_LOADED);
            TraceLog.log(Log.INFO, PhoneConstants.TAG, "Pager fragments already loaded");
            //Do Nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to assign corresponding screens to different tabs.
     */
    private void initializePagerFragments() {
        TraceLog.entryLog();
        if (mPhoneBookPagerFragment == null) {
            mPhoneBookPagerFragment = new PagerFragment();
        }
        if (mRecentPagerFragment == null) {
            mRecentPagerFragment = new PagerFragment();
        }
        if (mKeypadPagerFragment == null) {
            mKeypadPagerFragment = new PagerFragment();
        }
        if (mDevicePagerFragment == null) {
            mDevicePagerFragment = new PagerFragment();
        }
        mPagerFragments.clear();

        //1st Tab set as PhoneBook
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            mPhoneBookPagerFragment.setFragmentTabName(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.TabHeading.PHONEBOOK));
        } else {
            //Implemented as part of FRQA 2735
            mPhoneBookPagerFragment.setFragmentTabName(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS));
        }
        if (getArguments() != null) {
            mPhoneBookBaseFragment.setArguments(getArguments());
        }
        mPhoneBookPagerFragment.setFragment(mPhoneBookBaseFragment);
        mPagerFragments.add(PhoneHmiConstants.TAB_ID_PHONE_BOOK, mPhoneBookPagerFragment);

        //2nd Tab set as Recents.

        mRecentPagerFragment.setFragmentTabName(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.TabHeading.RECENTS));
        mRecentPagerFragment.setFragment(mRecentsBaseFragment);
        mPagerFragments.add(PhoneHmiConstants.TAB_ID_RECENTS, mRecentPagerFragment);

        //3rd Tab set as Keypad.

        mKeypadPagerFragment.setFragmentTabName(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.TabHeading.KEYPAD));
        mKeypadPagerFragment.setFragment(mKeypadBaseFragment);
        mPagerFragments.add(PhoneHmiConstants.TAB_ID_KEYPAD, mKeypadPagerFragment);


        //4th tab set as Devices.

        mDevicePagerFragment.setFragmentTabName(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.TabHeading.DEVICE));
        mDevicePagerFragment.setFragment(mCallDeviceCommonBaseFragment);
        mPagerFragments.add(PhoneHmiConstants.TAB_ID_DEVICE, mDevicePagerFragment);

        //Load all tabs.
        mMultiPagerFragment.setPagerFragments(mPagerFragments);
        if (isAdded()) {
            FragmentManager fragmentManager = getChildFragmentManager();
            fragmentManager.beginTransaction().add(R.id.frame_layout_page_view_holder,
                    mMultiPagerFragment).commitAllowingStateLoss();
            fragmentManager.executePendingTransactions();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Fragment is not added or fragmentManager is null");
            sLogUtility.info(PhoneHmiLogIds.PH_PF_IPF_FRAGMENT_NOT_ADDED);
        }
        changeMultipagerTabState();
        TraceLog.exitLog();
    }

    /**
     * @brief Assigns corresponding screen to different tabs.
     */
    private synchronized void initializePagerFragmentsEpf() {
        TraceLog.entryLog();
        boolean phoneServiceStatus = PhoneServiceInterface.getPhoneServiceConnected();
        boolean deviceManagerServiceStatus = DeviceServiceInterface.getDeviceServiceConnected();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                " phoneServiceStatus :" + phoneServiceStatus
                        + " deviceManagerServiceStatus : " + deviceManagerServiceStatus);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_CREATE_VIEW_PHONE_SERVICE_STATUS, phoneServiceStatus,
                "phoneServiceStatus :" + phoneServiceStatus);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_CREATE_VIEW_DEVM_SERVICE_STATUS, deviceManagerServiceStatus,
                "deviceManagerServiceStatus :" + deviceManagerServiceStatus);
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_INIT_PAGER_FRAG_BIND_STATUS, mBindSuccessValue);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mBindSuccessValue" + mBindSuccessValue);


        if (phoneServiceStatus && deviceManagerServiceStatus && !mBindSuccessValue) {
            mBindSuccessValue = true;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "IPEpf_mDmServiceConnected:" + mDmServiceConnected);
            sLogUtility.info(PhoneHmiLogIds.PH_IPEPF_DMS_CONNECTED, mDmServiceConnected);
            if (!mDmServiceConnected) {
                mDeviceDetailsPresenter.setDmPhoneBindStatus(true);
            }
            //CACDF-94916 : Fix for long delay in opening Phone application
            mFragmentDelayHandler = new Handler();
            mFragmentDelayHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    mFragmentDelayHandler = null;
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF_IPF_Epf_loadFragment");
                    initializePagerFragmentsEpfHandler();
                    if (mIntentAfterMultiPager != null) {
                        checkIntent(mIntentAfterMultiPager);
                        mIntentAfterMultiPager = null;
                        PhoneMainActivity.setCustomIntent(null);
                    }
                }
            }, PhoneHmiConstants.LOAD_TAB_DELAY_HANDLER_TIMEOUT);
        } else {
            sLogUtility.info(PhoneHmiLogIds.PH_PFP_ALREADY_LOADED);
            TraceLog.log(Log.INFO, PhoneConstants.TAG, "Pager fragments already loaded");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Assigns corresponding screen to different tabs.
     */
    private synchronized void initializePagerFragmentsEpfHandler() {
        TraceLog.entryLog();
        //CACDF-94916 : Remove loading screen once Phone application is loaded
        showProgressBar(false);

        if (mPhoneBookPagerFragment == null) {
            mPhoneBookPagerFragment = new PagerFragment();
        }
        if (mRecentPagerFragment == null) {
            mRecentPagerFragment = new PagerFragment();
        }
        if (mKeypadPagerFragment == null) {
            mKeypadPagerFragment = new PagerFragment();
        }
        if (mDevicePagerFragment == null) {
            mDevicePagerFragment = new PagerFragment();
        }
        if (mFavoritePagerFragment == null) {
            mFavoritePagerFragment = new PagerFragment();
        }
        if (mCallPagerFragment == null) {
            mCallPagerFragment = new PagerFragment();
        }

        //1st Tab set as Call.
        mCallPagerFragment.setFragmentTabName(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.TabHeading.CALL_EPF));
        mCallPagerFragment.setFragment(mCallDetailsFragment);
        mPagerFragments.add(PhoneHmiConstants.TAB_ID_CALL_EPF, mCallPagerFragment);

        //2nd Tab set as Keypad.
        mKeypadPagerFragment.setFragmentTabName(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.TabHeading.KEYPAD_EPF));
        mKeypadPagerFragment.setFragment(mKeypadBaseFragment);
        mPagerFragments.add(PhoneHmiConstants.TAB_ID_KEYPAD_EPF, mKeypadPagerFragment);

        //3rd Tab set as Recents.
        mRecentPagerFragment.setFragmentTabName(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.TabHeading.RECENTS_EPF));
        mRecentPagerFragment.setFragment(mRecentsBaseFragment);
        mPagerFragments.add(PhoneHmiConstants.TAB_ID_RECENTS_EPF, mRecentPagerFragment);

        //4th Fragment as Favorites.
        mFavoritePagerFragment.setFragmentTabName(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.TabHeading.FAVORITES_EPF));
        mFavoritePagerFragment.setFragment(mFavoriteContactsFragment);
        mPagerFragments.add(PhoneHmiConstants.TAB_ID_FAVORITES_EPF, mFavoritePagerFragment);


        //5th tab set as Contacts.
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mPhoneBookPagerFragment.setFragmentTabName(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.TabHeading.CONTACTS_EPF));
            if (getArguments() != null) {
                mPhoneBookBaseFragmentVariant.setArguments(getArguments());
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Variant arguments is null");
                sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_BASE_FRAG_VARIENT_ARGUMENT_IS_NULL);
            }
            mPhoneBookPagerFragment.setFragment(mPhoneBookBaseFragmentVariant);

        } else {
            mPhoneBookPagerFragment.setFragmentTabName(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.TabHeading.PHONEBOOK));
            if (getArguments() != null) {
                mPhoneBookBaseFragment.setArguments(getArguments());
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "arguments is null");
                sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_BASE_FRAG_ARGUMENT_IS_NULL);
            }
            mPhoneBookPagerFragment.setFragment(mPhoneBookBaseFragment);
        }
        mPagerFragments.add(PhoneHmiConstants.TAB_ID_CONTACTS_EPF, mPhoneBookPagerFragment);

        //Load all tabs.
        mMultiPagerFragment.setPagerFragments(mPagerFragments);

        // Fix for crash in CACDF-101198
        if (!isAdded()) {
            sLogUtility.info(PhoneHmiLogIds.PH_PF_IPF_EPF_FRAGMENT_NOT_ADDED);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Fragment is not added or fragmentManager is null");
            return;
        }

        FragmentManager fragmentManager = getChildFragmentManager();
        //CACDF-99284 : Fix for Device manager SK not available in Bottom bar
        Fragment deviceDetailsFragment = getChildFragmentManager()
                .findFragmentByTag(PhoneHmiConstants.CONST_DEVICE_MANAGER_FRAGMENT_TAG);
        if (deviceDetailsFragment == null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF_DDF_Not_Loaded");
            sLogUtility.info(PhoneHmiLogIds.PF_DDF_NOT_LOADED);
            fragmentManager.beginTransaction().replace(R.id.frame_layout_page_view_holder,
                    mMultiPagerFragment).commitAllowingStateLoss();
            fragmentManager.executePendingTransactions();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF_DDF_Already_Loaded");
            sLogUtility.info(PhoneHmiLogIds.PF_DDF_ALREADY_LOADED);
            fragmentManager.beginTransaction().replace(R.id.frame_layout_page_view_holder,
                    mMultiPagerFragment).commitAllowingStateLoss();
            fragmentManager.executePendingTransactions();
            showDeviceDetailsFragment();
        }

        changeMultipagerTabState();

        //This will show the bottom bar if screen is 8.4
        TraceLog.log(Log.INFO, "Log", "isEightPointFourOrTenPointOneVariant - "
                + PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext));
        if (isAdded() && mBottomBarFragment != null && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_bottom_bar,
                    mBottomBarFragment).commitAllowingStateLoss();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Fragment is not added or FragmentManager is null");
            sLogUtility.warn(PhoneHmiLogIds.PH_PF_IPF_EPF_FRAG_NOT_ADDED);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief : Method to show device details fragment
     *          Call this method only on device manager button click on phone category main screen
     */
    private void showDeviceDetailsFragment() {
        TraceLog.entryLog();
        //CACDF-114918,CACDF-123110: Close Dialog Fragments when tap on DM from projection secondary popup.
        mPhoneFragmentPresenter.dismissDialogFragment();
        if (mDeviceDetailsFragment != null && !mDeviceDetailsFragment.getActiveStatus()) {
            mDeviceDetailsFragment.setActiveStatus(true);

            //Back button sub
            handleBackHkSubscription(true);
            // when device manager is in foreground, screen visible status fr other tabs is set to false.
            int lastViewedTab = PhoneFragmentPresenter.getInstance().getLastViewedTab();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, lastViewedTab + "");
            sLogUtility.info(PhoneHmiLogIds.PF_SHOWDEVICEDETALS_FRAGMENT_LAST_VIEWED_TAB, lastViewedTab);
            if (lastViewedTab == PhoneHmiConstants.TAB_ID_CONTACTS_EPF) {
                if (mPhoneBookBaseFragmentVariant != null) {
                    mPhoneBookBaseFragmentVariant.setScreenShowingStatus(false);
                }
            } else if (lastViewedTab == PhoneHmiConstants.TAB_ID_RECENTS_EPF) {
                if (mRecentsBaseFragment != null) {
                    mRecentsBaseFragment.setScreenShowingStatus(false);
                }
            } else if (lastViewedTab == PhoneHmiConstants.TAB_ID_FAVORITES_EPF) {
                if (mFavoriteContactsFragment != null) {
                    mFavoriteContactsFragment.setIsShowing(false);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "lastviewedtab" + lastViewedTab);
            }
            // fix for crash
            if (isAdded()) {
                // CACDF-111322 : Close ContactSearch Dialog Fragment
                // when tap on DM from projection secondary popup.
                if (PhoneMainActivity.getKeyboardListener() != null) {
                    PhoneMainActivity.getKeyboardListener().dismissDialogFragment();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "KeyboardListener null");
                    sLogUtility.warn(PhoneHmiLogIds.PF_SHOWDEVICEDETALS_KEYBOARD_LISTENER_IS_NULL);
                }
                // CACDF-111322 : Close ContactAbcSearch Dialog Fragment
                // when tap on DM from projection secondary popup.
                if (PhoneMainActivity.getAbcKeyboardListener() != null) {
                    PhoneMainActivity.getAbcKeyboardListener().dismissDialogFragment();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "KeyboardListener null");
                    sLogUtility.warn(PhoneHmiLogIds.PF_SHOWDEVICEDETALS_ABC_KEYBOARD_LISTENER_IS_NULL);
                }
                try {
                    mDeviceDetailsFragment.setDeviceListInstanceDetails(PhoneHmiConstants.DDF_IN_EPF);
                    getChildFragmentManager().beginTransaction().add(R.id.frame_layout_page_view_holder,
                            mDeviceDetailsFragment, PhoneHmiConstants.CONST_DEVICE_MANAGER_FRAGMENT_TAG)
                            .addToBackStack(PhoneHmiConstants.ID_BACK_STACK_MULTI_PAGER)
                            .commitAllowingStateLoss();
                    getChildFragmentManager().executePendingTransactions();
                    sLogUtility.info(PhoneHmiLogIds.PF_SHOWDEVICEDETALS_FRAGMENT);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "showDeviceDetailsFragment");
                } catch (IllegalStateException exception) {
                    TraceLog.exceptionLog("showDeviceDetailsFragment:exception", exception);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Fragment is not added or FragmentManager is null");
                sLogUtility.warn(PhoneHmiLogIds.PH_PF_SDDF_FRAG_NOT_ADDED);
            }
            //Main Bottom bar should be hidden  in this case.
            if (mBottomBarLayout != null) {
                mBottomBarLayout.setVisibility(View.GONE);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PF_SDDF_MBOTTOM_BAR_LAYOUT_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PF_SDDF_MDVC_DTLS_FRGMNT_NULL_OR_NOT_ACTIVE);
            // CACDF-114918:Close DND or Settings dialog when tap on DM from projection secondary popup
            // and Device List screen is in background.
            closeDeviceSettingsScreen();
        }
        //When Device details screen is shown set DM screen removed as true.
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setDmScreenActiveStatus(true);
            sLogUtility.info(PhoneHmiLogIds.PH_PF_DM_SCREEN_IS_ACTIVE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DM screen is active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Mehod to handle back HK sub and unSub
     * @param doSubscribe : true - subscribe
     *                    false - unSubscribe
     */
    private void handleBackHkSubscription(boolean doSubscribe) {
        TraceLog.entryLog();
        if (doSubscribe) {
            mPhoneBookPresenter.subscribeBackButtonHk();
        } else {
            mPhoneBookPresenter.unSubscribeBackButtonHk();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to hide device details fragment and show mutipager fragment.
     *          This method is called when user click back button on device manager screen
     * @param isFromCall : true if called during incoming call arrival, else false
     */
    private void removeDeviceDetailsFragment(boolean isFromCall) {
        TraceLog.entryLog();
        if (mDeviceDetailsFragment.getActiveStatus()) {
            //Close device settings before device list
            closeDeviceSettingsScreen();
            mDeviceDetailsFragment.setActiveStatus(false);

            //back Button unsub
            handleBackHkSubscription(false);

            //related to CACDF-38488
            if (getActivity() != null) {
                try {
                    if (mDeviceDetailsFragment != null) {
                        getChildFragmentManager().beginTransaction()
                                .remove(mDeviceDetailsFragment).commitNowAllowingStateLoss();

                    }
                    getChildFragmentManager().executePendingTransactions();
                } catch (IllegalStateException exception) {
                    TraceLog.exceptionLog("removeDeviceDetailsFragment:exception", exception);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "getActivity() is null ");
            }
            if (mBottomBarLayout != null) {
                mBottomBarLayout.setVisibility(View.VISIBLE);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PF_RDDF_MBOTTOM_BAR_LAYOUT_NULL);
            }
            mDeviceManagerSwitchRequired = isFromCall;
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "getActiveStatus is false");
        }
        //When Device details screen is removed set DM screen removed as false.
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setDmScreenActiveStatus(false);
            sLogUtility.info(PhoneHmiLogIds.PH_PF_RDDF_DM_SCREEN_IS_NOT_ACTIVE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DM screen is not active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to know the status of tab change.
     */
    private void changeMultipagerTabState() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            //CACDF-59108 : connectedDeviceCount should not be fetched directly from service
            //as HFP status will be received as connected when android auto is active from service.
            //But at this time, tabs must be disabled to avoid other actions such as call
            //when projection is active.
            int connectedDeviceCount = mDeviceDetailsPresenter
                    .getConnectedEnabledDeviceCount(PhoneHmiConstants.KEY_HFP_PROFILE);

            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_LOAD_SCREEN_CONNECTED_DEVICE_COUNT,
                    connectedDeviceCount);
            if (connectedDeviceCount == PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO) {
                //Disable all other tabs and switch to Device tab when no device is connected.

                if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 20, "
                            + PhoneHmiConstants.TAB_ID_DEVICE);
                    mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_DEVICE);
                    enableDisableTab(PhoneHmiConstants.TAB_ID_PHONE_BOOK, false);
                    enableDisableTab(PhoneHmiConstants.TAB_ID_RECENTS, false);
                    enableDisableTab(PhoneHmiConstants.TAB_ID_KEYPAD, false);

                } else {
                    //Handle screen for no device connected cases.
                    setMultiPagerTabVisibility(false,
                            false, mGToDeviceManagerFragment);
                }
                mMultiPagerFragment.enableDisableMultiPagerSwipe(false);
            } else {
                if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    enableDisableTab(PhoneHmiConstants.TAB_ID_PHONE_BOOK, true);
                    enableDisableTab(PhoneHmiConstants.TAB_ID_RECENTS, true);
                    enableDisableTab(PhoneHmiConstants.TAB_ID_KEYPAD, true);

                } else {
                    setMultiPagerTabVisibility(true,
                            true, null);
                }
                mMultiPagerFragment.enableDisableMultiPagerSwipe(true);
                if (mPersonalAccountPresenter != null) {
                    int userLastViewedTab = mPersonalAccountPresenter.getLastViewedTab();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "userLastViewedTab :"
                            + userLastViewedTab);
                    sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_LOAD_SCREEN_LAST_VIEWED_SCREEN,
                            userLastViewedTab, "userLastViewedTab :" + userLastViewedTab);
                    //CACDF-77868 : Fix for keypad is displayed instead of Active Call Screen
                    // when device is auto connected.
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:mMultiPagerFragment.getCurrentPageIndex():"
                            + mMultiPagerFragment.getCurrentPageIndex());
                    if (mMultiPagerFragment.getCurrentPageIndex() != PhoneHmiConstants.TAB_ID_CALL_EPF) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 21, " + userLastViewedTab);
                        mMultiPagerFragment.switchTab(userLastViewedTab);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Already call Screen Showing");
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "mPersonalAccountPresenter is null");
                    sLogUtility.warn(PhoneHmiLogIds.PF_CMTS_MPERSONAL_ACCOUNT_PRSNTR_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.PF_CMTS_LOAD_SCREEN_MDVC_DTLS_PRSNTR_NULL);
        }
        switchToCallTab(mCallDeviceCommonBaseFragment.getCurrentCallDetails());
        mLaunchMode = false;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mBindSuccessValue : "
                + mBindSuccessValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mFragmentLog.logOnResume();
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_RESUME);
        if (mPhoneFragmentPresenter != null) {
            // when the phone screen is visible, notify the status to phone service
            sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_RESUME_ON_PHONE_SCREEN_VISIBLE);
            mPhoneFragmentPresenter.onPhoneScreenVisible();
            mPhoneFragmentPresenter.setPhoneModuleActiveStatus(true);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PF_OR_MPHN_FRGMNT_PRSNTR_NULL);
        }
        /*Fix for CACDF-6634 Start*/
        mIntent = PhoneMainActivity.getCustomIntent();
        if (mFragmentDelayHandler == null
                && mMultiPagerFragment != null && mMultiPagerFragment.isInitialised()) {
            sLogUtility.info(PhoneHmiLogIds.PH_PFP_DELAY_HANDLER_CHECK_INTENT);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mFragmentDelayHandler is Null");
            checkIntent(mIntent);
            PhoneMainActivity.setCustomIntent(null);
        } else {
            sLogUtility.info(PhoneHmiLogIds.PH_ONRESUME_HANDLER_OR_MULTIPGR_NULL);
            mIntentAfterMultiPager = mIntent;
        }
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            checkModuleSwitchForDeviceListPopup();
        }
        mOnResumeHandler.sendMessage(mOnResumeHandler.obtainMessage(ON_RESUME));
        /*Fix for CACDF-6634 End*/

        TraceLog.exitLog();
    }

    @Override
    public void onPause() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_PAUSE);
        super.onPause();
        mFragmentLog.logOnPause();
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setPhoneModuleActiveStatus(false);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PF_OP_MPHN_FRGMNT_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called when the Fragment is visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_START);
        mFragmentLog.logOnStart();
        if (mPhoneFragmentPresenter != null) {
            // when the phone screen is visible, notify the status to phone service
            sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_START_ON_PHONE_SCREEN_VISIBLE);
            mPhoneFragmentPresenter.onPhoneScreenVisible();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_ON_START_PRESENTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called when the Fragment is no longer started.
     */
    @Override
    public void onStop() {
        TraceLog.entryLog();
        super.onStop();
        mFragmentLog.logOnStop();
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_STOP);
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.setResetAutoConnection(true);
        }
        if (mPhoneFragmentPresenter != null) {
            // when the phone screen is hidden, notify the status to phone service
            sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_STOP_ON_PHONE_SCREEN_HIDDEN);
            //FRCR-1073,CACDF-142352:Reset DM screen active status to load DM when projection is active
            mPhoneFragmentPresenter.setDmScreenActiveStatus(false);
            mPhoneFragmentPresenter.onPhoneScreenHidden();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_ON_STOP_PRESENTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Need to switch tab based on user profile change
     */
    private void switchTabOnProfileChange() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_SWITCH_TAB_PROFILE_CHANGE);
        if (mPersonalAccountPresenter != null && mDeviceDetailsPresenter != null) {
            int userLastViewedTab = mPersonalAccountPresenter.getLastViewedTab();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "userLastViewedTab :"
                    + userLastViewedTab + "mPreviousTab : " + mPreviousTab);
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_SWITCH_TAB_ON_PROFILE_CHANGE_PREVIOUS_TAB,
                    mPreviousTab, "mPreviousTab : " + mPreviousTab);

            int hfpSupportedDevicesCount = mDeviceDetailsPresenter.getConnectedEnabledDeviceCount(
                    PhoneHmiConstants.KEY_HFP_PROFILE);

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hfpSupportedDevicesCount :"
                    + hfpSupportedDevicesCount);

            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                if (hfpSupportedDevicesCount == PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO) {
                    //Reset To Devices Tab if no devices connected. This is to update user DB.
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 22, "
                            + PhoneHmiConstants.TAB_ID_DEVICE);
                    mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_DEVICE);
                    mPersonalAccountPresenter.setLastViewedTab(PhoneHmiConstants.TAB_ID_DEVICE);
                } else {

                    //This is to keep last mode device manager screen if call is available
                    if (mCallDeviceCommonBaseFragment != null
                            && mCallDeviceCommonBaseFragment.getCallTabActiveStatus()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Set call multipager Calltab");
                        sLogUtility.info(PhoneHmiLogIds.PF_SWITCH_TAB_ON_PROFILE_CHANGE_SET_CALLTAB);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 1, "
                                + PhoneHmiConstants.TAB_ID_CALL);
                        mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_CALL);
                        if (userLastViewedTab == PhoneHmiConstants.TAB_ID_DEVICE) {
                            mPreviousTab = PhoneHmiConstants.TAB_ID_DEVICE;
                            mCurrentTab = PhoneHmiConstants.TAB_ID_DEVICE;
                        }
                    } else {
                        sLogUtility.info(PhoneHmiLogIds.PF_SWITCH_TAB_ON_PROFILE_CHANGE_SET_LASTVIEWTAB);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Set call multipager Lastviewtab");
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 2, " + userLastViewedTab);
                        mMultiPagerFragment.switchTab(userLastViewedTab);
                    }
                }
            } else {
                //will be changed for 8.4 implementation
                if (hfpSupportedDevicesCount == PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO) {
                    //Reset To Devices Tab if no devices connected. This is to update user DB.
                    //Handle screen for no device connected cases.
                    //This will add no phone connected mask over multi-pager layout
                    setMultiPagerTabVisibility(false,
                            false, mGToDeviceManagerFragment);


                } else {
                    TraceLog.log(Log.ASSERT, PhoneHmiConstants.TAG, "switchTabOnProfileChange mIsCallTabActiveEpf="
                            + mIsCallTabActiveEpf);
                    //To keep last mode DM screen if call available only & DM loads within phone module
                    //as part of CACAQ-11345 : no need to show callscreen if DM loads from other module
                    if (mCallDeviceCommonBaseFragment != null
                            && mIsCallTabActiveEpf
                            && !mPhoneFragmentPresenter.getIsModuleSwitch()) {
                        //To be implemented
                        TraceLog.log(Log.ASSERT, PhoneHmiConstants.TAG, "switchTabOnProfileChange switchTab="
                                + "TAB_ID_CALL_EPF");
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 3, "
                                + PhoneHmiConstants.TAB_ID_CALL_EPF);
                        // CACDF-69552: Remove device details fragment when switching to call tab
                        removeDeviceDetailsFragment(true);
                        mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_CALL_EPF);
                    } else {
                        TraceLog.log(Log.ASSERT, PhoneHmiConstants.TAG, "switchTabOnProfileChange switchTab="
                                + "userLastViewedTab");
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 4, " + userLastViewedTab);
                        mMultiPagerFragment.switchTab(userLastViewedTab);
                    }
                }
            }


        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mPersonalAccountPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds
                    .PF_STOPC_MPERSONAL_ACCOUNT_PRSNTR_OR_MDVC_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register tune scroll knob key.
     */
    public void registerTuneScrollKnobKey() {
        TraceLog.entryLog();
        mPhoneFragmentPresenter.registerTuneScrollKnobKey();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister tune scroll knob key.
     */
    public void unregisterTuneScrollKnobKey() {
        TraceLog.entryLog();
        mPhoneFragmentPresenter.unregisterTuneScrollKnobKey();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to switch to call tab.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void switchToCallTab(List<CallData> callDataList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Current call details : " + callDataList.size());
        //Need to revamp the function to avoid Cognitive Complexity
        //4th tab replace to call.
        boolean isAnyProjectionActive = mDeviceDetailsPresenter.isAnyProjectionActive();
        boolean isAnyHfpEnable = isDeviceHfpEnabled(callDataList);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isAnyProjectionActive : " + isAnyProjectionActive
                + " isAnyHfpEnable : " + isAnyHfpEnable);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_IS_ANY_PROJECTION_ENABLED,
                isAnyProjectionActive);
        boolean isCarlifeprojectionActive = ProjectionDetailsPresenter.getInstance()
                .isCarlifeProjectionActive();
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_IS_ANY_HFP_DEVICE_ENABLED,
                isAnyHfpEnable);
        StatusBarManager.getInstance(getContext()).setStatusBarVisibility();
        if (callDataList != null && !callDataList.isEmpty() && (!isAnyProjectionActive
                || isCarlifeprojectionActive)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mMultiPagerFragment.getCurrentPageIndex() : "
                    + mMultiPagerFragment.getCurrentPageIndex());
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_GET_CURRENT_PAGE_INDEX,
                    mMultiPagerFragment.getCurrentPageIndex(),
                    "mMultiPagerFragment.getCurrentPageIndex() : " + mMultiPagerFragment.getCurrentPageIndex());

            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                if (mKeypadBaseFragment.getActiveStatus()
                        && mMultiPagerFragment.getCurrentPageIndex() == PhoneHmiConstants.DEFAULT_INDEX_TWO) {
                    mKeypadBaseFragment.callStatusChanged(callDataList);
                }
            } else {
                if (mKeypadBaseFragment.getActiveStatus()
                        && mMultiPagerFragment.getCurrentPageIndex() == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                    mKeypadBaseFragment.callStatusChanged(callDataList);
                }

            }

            int incomingCount = incomingCallCount(callDataList);
            if (callDataList.size() == PhoneHmiConstants.DEFAULT_INDEX_ONE
                    && incomingCount > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Exit from incomingCallCount");
                TraceLog.exitLog();
                return;
            }

            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                if (!mCallDeviceCommonBaseFragment.getCallTabActiveStatus()) {
                    String tabTitle = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.TabHeading.CALL);
                    mCallDeviceCommonBaseFragment.addCallDetailsFragment();
                    if (mMultiPagerFragment != null) {
                        mMultiPagerFragment.setTabTitleAt(PhoneHmiConstants.TAB_ID_DEVICE, tabTitle);
                        if (mMultiPagerFragment.getCurrentPageIndex() != PhoneHmiConstants.TAB_ID_DEVICE) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 5, "
                                    + PhoneHmiConstants.TAB_ID_CALL);
                            //fix for CACDF-136930 removing ContactListFragmentWithConstantSearch during call
                            if (mPhoneFragmentPresenter != null) {
                                mPhoneFragmentPresenter.dismissContactListFragmentWithConstantSearch();
                            }
                            mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_CALL);
                        } else {
                            mCallDetailsPresenter.setCallScreenVisibleStatus(true);
                            updatePreviousTab(PhoneHmiConstants.TAB_ID_DEVICE);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " CallDetailsFragment is null");
                        sLogUtility.warn(PhoneHmiLogIds.PF_STCT_CALL_DTLS_FRGMNT_NULL);
                    }
                } else {
                    if (mMultiPagerFragment != null) {
                        //This is to update the Call screen whenever service provide call status.
                        mCallDeviceCommonBaseFragment.callStatusChanged(callDataList);
                        if (!mIsCallTabSwitchRequired) {
                            mIsCallTabSwitchRequired = isDialingState(callDataList);
                        }
                        if (mIsCallTabSwitchRequired) {
                            //This is to handle the tab switch when coming from another module.
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 6, "
                                    + PhoneHmiConstants.TAB_ID_CALL);
                            mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_CALL);
                        } else {
                            //This is to handle the tab switch inside the module.
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "  No module switch case");
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " CallDetailsFragment is null");
                        sLogUtility.warn(PhoneHmiLogIds.PF_STCT_MMULTI_PAGER_FRGMNT_NULL);
                    }
                }
            } else {
                int count = mDeviceDetailsPresenter
                        .getConnectedDeviceCount(PhoneHmiConstants.KEY_HFP_PROFILE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "switchToCallFragment mIsCallTabActiveEpf : " + mIsCallTabActiveEpf
                                + " HFP connected count " + count
                                + " mCarplayConnectionStatus " + mCarplayConnectionStatus
                                + " callDataList.size() " + callDataList.size());
                sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_IS_CALL_ACTIVE,
                        mIsCallTabActiveEpf);
                sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_CAR_PLAY_CONNECTION_STATUS,
                        mCarplayConnectionStatus);
                sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_CALL_DATA_LIST_SIZE,
                        callDataList.size());
                //This is to close device manager when an incoming call is active.
                //CACAQ-9706 : Close device manager when an incoming call is active only within HMI module.
                if (!mIsCallTabActiveEpf && !mPhoneFragmentPresenter.getIsModuleSwitch()
                        && mCarplayConnectionStatus != PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "removeDeviceDetailsFragment");
                    //Added condition to fix closing device list when switching to CarPlay during call
                    removeDeviceDetailsFragment(true);
                    mDeviceSettingsPresenter.closeInfoPopup();
                    //if Device Info popup is displayed during a call,
                    // then popup will be closed and call screen displayed
                }

                //CACAQ-9706 : Add call fragment when an incoming call is accepted only within HMI module.
                if (!mIsCallTabActiveEpf && !mPhoneFragmentPresenter.getIsModuleSwitch()) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding call fragment");

                    if (mMultiPagerFragment != null) {
                        mIsCallTabActiveEpf = true;
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "switch to call tab hidetab");
                        sLogUtility.info(PhoneHmiLogIds.PF_SWITCH_TO_CALLTAB_HIDETAB);

                        //Change added for removing ContactListFragmentWithConstantSearch when incoming call connected
                        mPhoneFragmentPresenter.dismissContactListFragmentWithConstantSearch();

                        mMultiPagerFragment.hideTab(PhoneHmiConstants.TAB_ID_CALL_EPF, false);
                        mCallDetailsFragment.hideCallLayout(mIsCallTabActiveEpf);
                        mDeviceDetailsPresenter.setUserSelectedId(null);
                        if (mBottomBarFragment != null) {
                            mBottomBarFragment.onActivePhoneChanged(null);
                        }
                    }
                    mCallDetailsFragment.setActiveStatus(true);

                    if (mMultiPagerFragment != null) {
                        if (mMultiPagerFragment.getCurrentPageIndex() != PhoneHmiConstants.TAB_ID_CALL_EPF) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "switch to call tab switch tab");
                            sLogUtility.info(PhoneHmiLogIds.PF_SWITCH_TO_CALLTAB_SWITCHTAB);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 7, "
                                    + PhoneHmiConstants.TAB_ID_CALL_EPF);
                            mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_CALL_EPF);
                        } else {
                            mCallDetailsPresenter.setCallScreenVisibleStatus(true);
                            //updatePreviousTabEpf(PhoneHmiConstants.TAB_ID_CALL_EPF);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " CallDetailsFragment is null");
                        sLogUtility.warn(PhoneHmiLogIds.PF_STCT_CALL_DETAILS_FRGMNT_NULL);
                    }


                } else {
                    if (mMultiPagerFragment != null) {
                        //This is to update the Call screen whenever service provide call status.
                        mCallDeviceCommonBaseFragment.callStatusChanged(callDataList);
                        if (!mIsCallTabSwitchRequired) {
                            mIsCallTabSwitchRequired = isDialingState(callDataList);
                        }
                        if (mIsCallTabSwitchRequired) {
                            //This is to handle the tab switch when coming from another module.
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 8, "
                                    + PhoneHmiConstants.TAB_ID_CALL_EPF);
                            mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_CALL_EPF);

                        } else {
                            //This is to handle the tab switch inside the module.
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "  No module switch case");
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " CallDetailsFragment is null");
                        sLogUtility.warn(PhoneHmiLogIds.PF_STCT_MMULTI_PAGER_FRAGMENT_NULL);
                    }
                }
            }


        } else {
            //Handle for end call screen transition.
            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                if (mCallDeviceCommonBaseFragment.getCallTabActiveStatus()) {
                    if (mIsCallTabSwitchRequired) {
                        if (mCallDetailsPresenter.getTimerRunningStatus()) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 9, "
                                    + PhoneHmiConstants.TAB_ID_CALL);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Ending call-> PF:switchTab 9, "
                                    + PhoneHmiConstants.TAB_ID_CALL);
                            mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_CALL);
                        } else {
                            resetPhoneTab();
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " No module switch case");
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Call tab is not available");
                    sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_CALL_TAB_NOT_AVAILABLE,
                            "PhoneFragment switchToCallTab Call tab is not available",
                            "PhoneFragment switchToCallTab Call tab is not available");
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " isAnyProjectionActive : "
                        + isAnyProjectionActive);
                if (isAnyProjectionActive) {
                    resetPhoneTab();
                }
            } else {
                if (mIsCallTabActiveEpf) {
                    if (mIsCallTabSwitchRequired) {
                        if (mCallDetailsPresenter.getTimerRunningStatus()) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 10, ");
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Ending call -> PF:switchTab 10, "
                                    + PhoneHmiConstants.TAB_ID_CALL_EPF);
                            mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_CALL_EPF);
                        } else {
                            resetPhoneTab();
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " No module switch case");
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Call tab is not available");
                    sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_CALL_TAB_NOT_AVAILABLE,
                            "PhoneFragment switchToCallTab Call tab is not available",
                            "PhoneFragment switchToCallTab Call tab is not available");
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " callDataList is null or empty");
            sLogUtility.warn(PhoneHmiLogIds.PF_STCT_CALL_DATA_LIST_NULL);
        }
        mIsCallTabSwitchRequired = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to enable shortcut calls.
     * @param deviceId : Contains device id
     */
    @Override
    public void isShortcutEnable(String deviceId) {
        TraceLog.entryLog();
        //do nothing
        //previous code removed with effect of shortcut mechanism
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check is call tab is active or not
     * @return true if active, else false
     */
    private boolean isCallTabActiveEpf() {
        TraceLog.entryLog();
        boolean isCallTabActive = mMultiPagerFragment.getTabTitleAt(PhoneHmiConstants.TAB_ID_CALL_EPF)
                .equals(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.TabHeading.CURRENT_CALL));
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CallTabActive-" + isCallTabActive);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CallTabActive-"
                + mMultiPagerFragment.getTabTitleAt(PhoneHmiConstants.TAB_ID_CALL_EPF));
        TraceLog.exitLog();
        return isCallTabActive;
    }

    /**
     * @brief Overridden function used to reset the phone tab.
     */
    @Override
    public void resetPhoneTab() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ResetPhoneTab: mPreviousTab  :  "
                + mPreviousTab + ", Calltab active status - " + mCallDeviceCommonBaseFragment.getCallTabActiveStatus());
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_RESET_PHONE_TAB_PREVIOUS_TAB,
                mPreviousTab, "ResetPhoneTab: mPreviousTab  :  " + mPreviousTab);

        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            if (mCallDeviceCommonBaseFragment.getCallTabActiveStatus()) {
                //4th tab replace to device tab.
                if (mCallback != null) {
                    mCallback.removeBackgroundImage();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallback is null");
                    sLogUtility.warn(PhoneHmiLogIds.PF_RPT_MCALL_BACK_NULL);
                }
                String tabTitle = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.TabHeading.DEVICE);
                mMultiPagerFragment.setTabTitleAt(PhoneHmiConstants.TAB_ID_DEVICE, tabTitle);
                mCallDeviceCommonBaseFragment.addDeviceDetailsFragment();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 11, " + mPreviousTab);
                mMultiPagerFragment.switchTab(mPreviousTab);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "resetphonetab mIsCallTabActiveEpf" + mIsCallTabActiveEpf);
            sLogUtility.info(PhoneHmiLogIds.RESETPHONETAB_ISCALLTABACTIVEEPF, mIsCallTabActiveEpf);
            if (mCallDetailsFragment != null && mIsCallTabActiveEpf) {
                if (mCallback != null) {
                    mCallback.removeBackgroundImage();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallback is null");
                    sLogUtility.warn(PhoneHmiLogIds.PF_RPT_MCALLBACK_NULL);
                }
                // Need to reset previous call view before hiding call tab
                mCallDetailsFragment.resetCallView();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Removing call fragment - previous index-"
                        + mPreviousTab);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 12, " + mPreviousTab);
                mIsCallTabActiveEpf = false;
                sLogUtility.info(PhoneHmiLogIds.RESETPHONETAB_HIDETAB);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "resetphonetabhidetab");
                mMultiPagerFragment.hideTab(PhoneHmiConstants.TAB_ID_CALL_EPF, true);
                mCallDetailsFragment.hideCallLayout(mIsCallTabActiveEpf);
                reInstateDeviceManagerScreen();
                mMultiPagerFragment.switchTab(mPreviousTab);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to show device manager screen after call is ended.
     */
    private void reInstateDeviceManagerScreen() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_REINSTATEEDEVICEMANAGERSCREEN_MDEVICEMANAGERSWITCHREQUIRED,
                mDeviceManagerSwitchRequired);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "reInstateDeviceManagerScreen"
                + mDeviceManagerSwitchRequired);
        if (mDeviceManagerSwitchRequired) {
            showDeviceDetailsFragment();
            mDeviceManagerSwitchRequired = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to load the device tab.
     */
    public void loadDeviceTab() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PF_LOAD_DEVICE_TAB);
        //Reset DM screen active status to false
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setDmScreenActiveStatus(false);
        }
        if (mCallback != null) {
            mCallback.removeBackgroundImage();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallback is null");
            sLogUtility.warn(PhoneHmiLogIds.PF_LDT_MCALL_BACK_NULL);
        }

        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            checkModuleSwitchForDeviceListPopup();
            String tabTitle = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.TabHeading.DEVICE);
            mMultiPagerFragment.setTabTitleAt(PhoneHmiConstants.TAB_ID_DEVICE, tabTitle);
            mCallDeviceCommonBaseFragment.addDeviceDetailsFragment();
            updatePreviousTab(PhoneHmiConstants.TAB_ID_DEVICE);
            if (mPhoneFragmentPresenter != null && mPhoneFragmentPresenter.getIsModuleSwitch()) {
                FragmentManager fragmentManager =
                        ((FragmentActivity) mContext).getSupportFragmentManager();
                mDeviceDetailsFragment = new DeviceDetailsFragment();
                if (mDeviceDetailsFragmentLayoutPopup != null) {
                    mDeviceDetailsFragmentLayoutPopup.setVisibility(View.VISIBLE);
                    // when the phone screen is hidden, notify the status to phone service
                    sLogUtility.info(PhoneHmiLogIds.PH_PF_LDT_ON_PHONE_SCREEN_HIDDEN);
                    mPhoneFragmentPresenter.onPhoneScreenHidden();
                    mPhoneFragmentPresenter.setPhoneModuleActiveStatus(false);
                    mDeviceDetailsFragment.setDeviceListInstanceDetails(PhoneHmiConstants.DDF_IN_7_POPUP);
                    fragmentManager.beginTransaction().replace(R.id.frame_layout_page_view_holder_popup,
                            mDeviceDetailsFragment).commitAllowingStateLoss();
                    mPhoneFragmentPresenter.setDmScreenActiveStatus(true);
                    //Back button sub
                    handleBackHkSubscription(true);
                    //CACDF-156144: To dismiss contact info screen on device manager invoked in 7 inch
                    mPhoneBookBaseFragment.dismissContactInfo();
                    mRecentsBaseFragment.dismissContactInfo();
                    sLogUtility.info(PhoneHmiLogIds.PH_PF_LDT_DM_SCREEN_IS_ACTIVE);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "LDT DM is active");
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Fragment not added or fragmentManager null");
                    sLogUtility.info(PhoneHmiLogIds.PH_PF_IPF_FRAGMENT_NOT_ADDED);
                }
            }
        } else {
            showDeviceDetailsFragment();
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to reset the call tab.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        TraceLog.entryLog();
        mCallDeviceCommonBaseFragment.callStatusChanged(callDataList);
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to update the view of incoming call
     * @param callData : Contains the call details
     * @param incomingStatus : Contains the call status used to check whether it is an Incoming call
     */
    @Override
    public void incomingCallStatusChanged(CallData callData, boolean incomingStatus) {
        TraceLog.entryLog();
        if (mContext != null && incomingStatus) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_INCOMING_CALL_STATUS, incomingStatus);
            StatusBarManager statusBarManager = StatusBarManager.getInstance(mContext.getApplicationContext());
            if (statusBarManager != null) {
                statusBarManager.setDeviceId(null);
                statusBarManager.setSiriStatusBarVisibility(false);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "statusBarManager is null");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_CALL_STATUS_CONTEXT_NULL,
                    "PhoneFragment incomingCallStatusChanged mContext null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle device disconnection. All the Phone tabs except Devices tab
     *        will be disabled(greyed out) if no device is connected and switch to Devices tab.
     * @param deviceId : Id of a particular device.
     */
    @Override
    public void onDisconnected(@NonNull String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PF_DISCONNECTED, deviceId);
        disconnectInActiveDevice(deviceId);
        IIncomingCallPresenter incomingCallPresenter = IncomingCallPresenter.getInstance();
        CallData incomingCallData = incomingCallPresenter.getIncomingCallData();
        if (incomingCallData != null && incomingCallData.getDeviceId() != null
                && incomingCallData.getDeviceId().equals(deviceId)
                && incomingCallPresenter.getActiveStatus()) {
            incomingCallPresenter.closeIncomingCall(incomingCallData);
        }
        loadLastTab(deviceId);
        int hfpSupportedDevicesCount = mDeviceDetailsPresenter.getConnectedEnabledDeviceCount(
                PhoneHmiConstants.KEY_HFP_PROFILE);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hfpSupportedDevicesCount : "
                + hfpSupportedDevicesCount);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_DISCONNECTED_HFP_SUPPORTED_DEVICES_COUNT,
                hfpSupportedDevicesCount, "hfpSupportedDevicesCount : " + hfpSupportedDevicesCount);
        if (hfpSupportedDevicesCount == PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO) {

            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 13, "
                        + PhoneHmiConstants.TAB_ID_DEVICE);
                mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_DEVICE);
                enableDisableTab(PhoneHmiConstants.TAB_ID_PHONE_BOOK, false);
                enableDisableTab(PhoneHmiConstants.TAB_ID_RECENTS, false);
                enableDisableTab(PhoneHmiConstants.TAB_ID_KEYPAD, false);
                mMultiPagerFragment.enableDisableMultiPagerSwipe(false);
            } else {
                //Handle screen for no device connected cases.
                //This will add no phone connected mask over multi-pager layout
                setMultiPagerTabVisibility(false,
                        false, mGToDeviceManagerFragment);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle device disconnection in the active call device
     * @param deviceId : Id of a particular device.
     */
    private void disconnectInActiveDevice(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "disconnected deviceId : "
                + deviceId);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_DISCONNECTED_DEVICE_ID, deviceId);
        List<CallData> callDataList = mCallDetailsPresenter.getCurrentCalls();
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                if (callData != null) {
                    if ((callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            && callData.getDeviceId().equals(deviceId))
                            || (callData.getCallStatus() == CallData.CALL_STATE_HOLD
                            && !callData.getDeviceId().equals(deviceId))) {
                        updateKeypadBaseFragment();
                        break;
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "call data disconnect in other device ");
                        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_DISCONNECTED_NOT_IN_CALL_DEVICE);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "call data is empty ");
                    sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_DISCONNECTED_CALL_DATA_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "call list is empty ");
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_DISCONNECTED_CALL_LIST_EMPTY);
            updateKeypadBaseFragment();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update keypad call screen
     */
    private void updateKeypadBaseFragment() {
        TraceLog.entryLog();
        if (mKeypadBaseFragment.getActiveStatus()) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_DISCONNECTED_KEYPAD_UPDATE);
            mKeypadBaseFragment.setKeypadCallOption();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle device disconnection. All the Phone tabs will be enabled
     *        if they are disabled(greyed out) when a device is connected.
     */
    @Override
    public void onConnected() {
        TraceLog.entryLog();
        if (mKeypadBaseFragment.getActiveStatus()) {
            mKeypadBaseFragment.setKeypadCallOption();
        }
        int hfpSupportedDevicesCount = mDeviceDetailsPresenter.getConnectedEnabledDeviceCount(
                PhoneHmiConstants.KEY_HFP_PROFILE);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hfpSupportedDevicesCount : "
                + hfpSupportedDevicesCount);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_CONNECTED_HFP_SUPPORTED_DEVICES_COUNT,
                hfpSupportedDevicesCount, "hfpSupportedDevicesCount : "
                        + hfpSupportedDevicesCount);
        if (hfpSupportedDevicesCount >= PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE) {
            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                enableDisableTab(PhoneHmiConstants.TAB_ID_PHONE_BOOK, true);
                enableDisableTab(PhoneHmiConstants.TAB_ID_RECENTS, true);
                enableDisableTab(PhoneHmiConstants.TAB_ID_KEYPAD, true);
            } else {
                //This will remove no phone connected mask from multi-pager layout
                setMultiPagerTabVisibility(true,
                        true, null);
                mMultiPagerFragment.setPagerFragments(mPagerFragments);
            }

            mMultiPagerFragment.enableDisableMultiPagerSwipe(true);
        }

        // fix for CACDF-76831
        // Check for No phone connected popup when service connection is established.
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            noPhoneConnectedPopupCheck();
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle tab enable and disable states
     */
    @Override
    public void changeTabEnableStatus() {
        TraceLog.entryLog();
        int hfpSupportedDevicesCount = mDeviceDetailsPresenter.getConnectedEnabledDeviceCount(
                PhoneHmiConstants.KEY_HFP_PROFILE);

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hfpSupportedDevicesCount : "
                + hfpSupportedDevicesCount);

        sLogUtility.info(PhoneHmiLogIds.PH_PF_CHANGE_TAB_ENABLE_HFP_SUPPORTED_DEVICES_COUNT,
                hfpSupportedDevicesCount);
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            if (hfpSupportedDevicesCount >= PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE) {
                enableDisableTab(PhoneHmiConstants.TAB_ID_PHONE_BOOK, true);
                enableDisableTab(PhoneHmiConstants.TAB_ID_RECENTS, true);
                enableDisableTab(PhoneHmiConstants.TAB_ID_KEYPAD, true);
                mMultiPagerFragment.enableDisableMultiPagerSwipe(true);
            } else {
                enableDisableTab(PhoneHmiConstants.TAB_ID_PHONE_BOOK, false);
                enableDisableTab(PhoneHmiConstants.TAB_ID_RECENTS, false);
                enableDisableTab(PhoneHmiConstants.TAB_ID_KEYPAD, false);
                mMultiPagerFragment.enableDisableMultiPagerSwipe(false);
            }
        } else {
            // CACDF-39488 - Phonebook screen crashes.
            if (mMultiPagerFragment.isAdded()) {
                if (hfpSupportedDevicesCount >= PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE) {
                    setMultiPagerTabVisibility(true,
                            true, null);
                } else {
                    setMultiPagerTabVisibility(false,
                            false, mGToDeviceManagerFragment);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " mMultiPagerFragment is not added ");
                sLogUtility.warn(PhoneHmiLogIds.PH_PF_CHANGE_TAB_ENABLE_MULTIPAGER_NOT_ADDED);
            }

        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to load keypad fragment to the tab view.
     */
    public void loadKeypadTab() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 14, " + PhoneHmiConstants.TAB_ID_KEYPAD);
        mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_KEYPAD);
    }

    /**
     * @brief Method used to check whether the call is dialing or not.
     * @param callDataList : Contains the call detail list
     * @return boolean  : Return the dialing status.
     */
    private boolean isDialingState(List<CallData> callDataList) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PF_DIALING_STATE);
        boolean isCallStatusDialing = false;
        CallData callData;
        if (callDataList != null && !callDataList.isEmpty()) {
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < callDataList.size(); i++) {
                callData = callDataList.get(i);
                if ((callData != null)
                        && (callData.getCallStatus() == CallData.CALL_STATE_DIALING)) {
                    isCallStatusDialing = true;
                    break;
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList is null or empty");
            sLogUtility.warn(PhoneHmiLogIds.PF_IDS_CALL_DATA_LIST_NULL_OR_EMPTY);
        }

        TraceLog.exitLog();
        return isCallStatusDialing;
    }

    /**
     * @brief Function used to check the device enable status.
     * @param callDataList : List value represents various call status.     *
     * @return boolean  : Return the dialing status.
     */
    private boolean isDeviceHfpEnabled(List<CallData> callDataList) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PF_DEVICE_HFP_ENABLED);
        boolean isDeviceEnabled = false;
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                if (callData != null && callData.getDeviceId() != null) {
                    isDeviceEnabled = mDeviceDetailsPresenter.getDeviceHfpEnableStatus(
                            callData.getDeviceId());
                    if (isDeviceEnabled) {
                        break;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData or deviceId is null");
                    sLogUtility.warn(PhoneHmiLogIds.PF_IDHE_CALL_DATA_OR_DVC_ID_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList is null or empty");
            sLogUtility.warn(PhoneHmiLogIds.PF_IDHE_CALL_DATA_LIST_NULL_OR_EMPTY);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isDeviceEnabled: " + isDeviceEnabled);
        sLogUtility.info(PhoneHmiLogIds.PH_PF_IS_DEVICE_ENABLED, isDeviceEnabled);
        TraceLog.exitLog();
        return isDeviceEnabled;
    }

    /**
     * @brief Function used to handle intents from other modules.
     * @param intent : instance of intents from other modules.
     */
    private void checkIntent(Intent intent) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF checkIntent");
        sLogUtility.info(PhoneHmiLogIds.PH_PF_CHECK_INTENT);
        int tabPosition;
        Bundle bundle = null;
        //variable to check whether intent received is to show device manager screen.
        boolean needToShowDeviceManager = false;
        boolean needToCloseSettings = false;

        //Set default state for 7"
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            mCallDeviceCommonBaseFragment.setDeviceManagerActive(true);
            mDeviceDetailsFragment.setDeviceManagerActiveStatus(false);
        }
        //FRCR-1073:Reset APP menu highlight flags
        mPhoneFragmentPresenter.setAppMenuHighlightStatus(false);
        mPhoneFragmentPresenter.setFakeHighlightFlag(false);
        if (intent != null) {
            // CR-9706 : If intent is related to other modules then fake menubar highlight
            // will be there according to package name of screen loaded
            if (intent.getExtras() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "checkIntent Extra: " + intent.getExtras().toString());
                sLogUtility.info(PhoneHmiLogIds.PF_INTENT_RCVD, intent.getExtras().toString());
                //FRCR-1073:Reset last active projection screen flag if intent is from other modules
                ProjectionDetailsPresenter.getInstance().setLastActiveProjectionScreen(false);
            }

            // Fix for CACDF-99147
            // Launch Device list
            if (intent.hasExtra(PhoneHmiConstants.EXTRA_SECONDARY_POPUP)) {
                //FRCR-1073:set last active is projection screen on clicking projection secondary popup
                ProjectionDetailsPresenter.getInstance().setLastActiveProjectionScreen(true);
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_SECONDARY_POPUP);
                if (bundle != null && bundle.containsKey(PhoneHmiConstants.KEY_SCREEN_ID)
                        && bundle.getInt(PhoneHmiConstants.KEY_SCREEN_ID) == PhoneHmiConstants
                        .SCREEN_ID_ADD_DEVICE_PAGE) {
                    needToShowDeviceManager = true;
                    needToCloseSettings = true;
                }
            } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_NO_PROJECTION_DEVICE)) {
                //FRCR-855 : display DM screen on OK press event of PU1274
                needToShowDeviceManager = true;
                needToCloseSettings = true;
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_NO_PROJECTION_DEVICE);
                String launchAction = bundle.getString(PhoneHmiConstants.KEY_LAUNCH_ACTION);
                sLogUtility.info(PhoneHmiLogIds.PH_PF_LAUNCH_ACTION, launchAction);
                if (DeviceDetailsPresenter.getInstance().isAnyAaCpActive()
                        && !mPhoneFragmentPresenter.isAppMenuHighlighted()
                        && PhoneHmiConstants.ProjectionLaunchAction.AA_APPDRAWER.equals(launchAction)) {
                    //FRCR-1073:store last module as APPS if projection active on OK press event of PU1274
                    mPhoneFragmentPresenter.storeLastModuleDetails(PhoneHmiConstants.APPS_PACKAGE);
                } else if (PhoneHmiConstants.ProjectionLaunchAction.AA_SHORTCUT.equals(launchAction)
                        || PhoneHmiConstants.ProjectionLaunchAction.CP_SHORTCUT.equals(launchAction)) {
                    storeMenuBarHighlightDetails(PhoneHmiConstants.LAUNCHER_PACKAGE);
                } else if (PhoneHmiConstants.ProjectionLaunchAction.AA_APPDRAWER.equals(launchAction)) {
                    storeMenuBarHighlightDetails(PhoneHmiConstants.APPS_PACKAGE);
                } else {
                    //Do Nothing
                }
                // FRCR-1424/CACSS-13190 : If the device doesn't support projection
                // then initiate the pairing process on OK press event of PU1274.
                int profileType = bundle.getInt(PhoneHmiConstants.KEY_PROFILE_TYPE);
                if (!PhoneUtilities.isProjectionSupportedDevice(profileType)) {
                    startDiscoveryMode(bundle);
                }
            } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_MEDIA)) {
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_MEDIA);
                boolean isFromShortcut = bundle.getBoolean(PhoneHmiConstants.FROM_SHORTCUT);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isFromShortcut: " + isFromShortcut);
                sLogUtility.info(PhoneHmiLogIds.PH_PF_MEDIA_IS_FROM_SHORTCUT, isFromShortcut);
                if (isFromShortcut) {
                    storeMenuBarHighlightDetails(PhoneHmiConstants.LAUNCHER_PACKAGE);
                } else {
                    storeMenuBarHighlightDetails(PhoneHmiConstants.MEDIA_PACKAGE);
                }
                int popupupType = bundle.getInt(PhoneHmiConstants.CONNECTION_POPUP_TYPE);
                sLogUtility.info(PhoneHmiLogIds.PH_PF_POPUP_TYPE, popupupType);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "POPUP_TYPE" + popupupType);
                //If popup Type is BTSA
                if (popupupType == PhoneHmiConstants.PopupType.BTA_CONNECTION_REQUEST) {
                    //CACDF-77763 - Impl. to show pairing or device list when launched from Media.
                    List<DeviceData> pairedDeviceList = mDeviceDetailsPresenter.getPairedDeviceList();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Paired_device_Size"
                            + pairedDeviceList.size());
                    sLogUtility.info(PhoneHmiLogIds.PH_PF_PAIRED_DEVICE_SIZE, pairedDeviceList.size());
                    boolean btsaSupported = false;
                    for (DeviceData deviceData : pairedDeviceList) {
                        if (deviceData != null && deviceData.getSupportingProfiles()
                                .contains(DeviceConstants.PROFILE_A2DP)) {
                            btsaSupported = true;
                            break;
                        }
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Is_Btsa_Supported" + btsaSupported);
                    sLogUtility.info(PhoneHmiLogIds.PH_PF_IS_BTSA_SUPPORTED, btsaSupported);
                    if (pairedDeviceList.size() == PhoneHmiConstants.CONSTANT_ZERO
                            || (pairedDeviceList.size() >= PhoneHmiConstants.CONSTANT_ONE && !btsaSupported)) {
                        startDiscoveryMode(bundle);
                    } else {
                        //Do Nothing
                    }
                } else if (popupupType == PhoneHmiConstants.PopupType.CAR_PLAY_CONNECTION_REQUEST) {
                    // Show discovery screen if paired device doesn't support CP projection.
                    if (!PhoneUtilities.isProjectionSupportedDevice(DeviceConstants.PROFILE_CAR_PLAY)) {
                        startDiscoveryMode(bundle);
                    }
                } else if (popupupType == PhoneHmiConstants.PopupType.ANDROID_AUTO_CONNECTION_REQUEST) {
                    // Show discovery screen if paired device doesn't support AA projection.
                    if (!PhoneUtilities.isProjectionSupportedDevice(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                        startDiscoveryMode(bundle);
                    }
                } else {
                    //Do nothing
                }
                needToShowDeviceManager = true;
            } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_WIDGET)) {
                needToCloseSettings = true;
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_WIDGET);
                if (bundle != null && bundle.containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "" + bundle
                            .get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE));
                    mPhoneBookBaseFragment.setArguments(bundle);
                } else if (bundle != null && bundle.containsKey(PhoneHmiConstants.KEY_SCREEN_ID)) {
                    int screenId = bundle.getInt(PhoneHmiConstants.KEY_SCREEN_ID, PhoneHmiConstants.INVALID_POSITION);
                    sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_CHECK_INTENT_SCREEN_ID,
                            screenId);
                    bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_WIDGET);
                    mCallDeviceCommonBaseFragment.setArguments(bundle);
                    if (screenId == PhoneHmiConstants.SCREEN_ID_DISCOVERY_PAGE) {
                        startDiscoveryMode(bundle);
                    }
                    //if screen id is discovery or device list, switch to DM screen.
                    //Fix for CACDF-98172 : show DM screen, if no phone is connected
                    if (screenId == PhoneHmiConstants.SCREEN_ID_DISCOVERY_PAGE
                            || screenId == PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE) {
                        storeMenuBarHighlightDetails(PhoneHmiConstants.LAUNCHER_PACKAGE);
                        needToShowDeviceManager = true;
                    }
                } else if (bundle != null && bundle.containsKey(PhoneHmiConstants.BUNDLE_TAB_POSITION)) {
                    int connectedDevices = mDeviceDetailsPresenter
                            .getConnectedEnabledDeviceCount(PhoneHmiConstants.KEY_HFP_PROFILE);
                    if (connectedDevices == PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO) {
                        needToShowDeviceManager = true;
                        storeMenuBarHighlightDetails(PhoneHmiConstants.LAUNCHER_PACKAGE);
                    } else {
                        //else close device manager screen in other cases. Applicable for 8.4' variant
                        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            removeDeviceDetailsFragment(false);
                        }
                    }
                } else {
                    //nothing.
                }
            } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_VEHICLE)) {
                storeMenuBarHighlightDetails(PhoneHmiConstants.VEHICLE_PACKAGE);
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_VEHICLE);
                needToShowDeviceManager = true;
            } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_APPS_DEVICEMANAGER)) {
                mPhoneMenuBarSupport.setOrRemoveMenuBarHighlight(PhoneHmiConstants.APPS_PACKAGE, true);
                storeMenuBarHighlightDetails(PhoneHmiConstants.APPS_PACKAGE);
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_APPS_DEVICEMANAGER);
                needToShowDeviceManager = true;
            } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_STATUS_BAR_DEVICEMANAGER)) {
                storeMenuBarHighlightDetails(PhoneHmiConstants.APPS_PACKAGE);
                String backButtonApplication = intent.getStringExtra(PhoneHmiConstants.EXTRA_HIGHLIGHTED_APP_PACKAGE);
                mPhoneFragmentPresenter.setBackButtonLaunchPackage(backButtonApplication);
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_STATUS_BAR_DEVICEMANAGER);
                needToShowDeviceManager = true;
            } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_HOME_SHORTCUT_DEVICEMANAGER)) {
                storeMenuBarHighlightDetails(PhoneHmiConstants.LAUNCHER_PACKAGE);
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_HOME_SHORTCUT_DEVICEMANAGER);
                needToShowDeviceManager = true;
            } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_PHONE_SERVICE)) {
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_PHONE_SERVICE);
                int screenId = bundle.getInt(PhoneHmiConstants.KEY_SCREEN_ID, PhoneHmiConstants.INVALID_POSITION);
                mCallDeviceCommonBaseFragment.setArguments(bundle);
                if (screenId == PhoneHmiConstants.SCREEN_ID_DISCOVERY_PAGE) {
                    startDiscoveryMode(bundle);
                }
                //if screen id is discovery or device list, switch to DM screen.
                if (screenId == PhoneHmiConstants.SCREEN_ID_DISCOVERY_PAGE
                        || screenId == PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE) {
                    needToCloseSettings = true;
                    needToShowDeviceManager = true;
                } else if (screenId == PhoneHmiConstants.SCREEN_ID_CALL_SCREEN) {
                    boolean showCallTabStatus = bundle.getBoolean(PhoneHmiConstants.KEY_SHOW_CALL_TAB_STATUS);
                    sLogUtility.info(PhoneHmiLogIds.PH_HMI_PF_ENTERED_SWITCH_TO_CALL_TAB, showCallTabStatus);
                    if (showCallTabStatus) {
                        if (mMultiPagerFragment != null && mMultiPagerFragment.isInitialised()
                                && mCallDeviceCommonBaseFragment != null && mIsCallTabActiveEpf) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Switch to call tab");
                            sLogUtility.info(PhoneHmiLogIds.PH_HMI_PF_SWITCH_TO_CALL_TAB);
                            mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_CALL_EPF);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Else Switch to call tab");
                        sLogUtility.info(PhoneHmiLogIds.PH_HMI_PF_ELSE_SWITCH_TO_CALL_TAB);
                    }
                } else {
                    // Do nothing
                }
            } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_STATUS)) {
                //Reset fake highlight on Status bar click.
                String menuBarHighlighted = mPhoneFragmentPresenter.getMenuBarHighlightPackage();
                if (menuBarHighlighted != null && mPhoneMenuBarSupport != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RemoveHighlight :: " + menuBarHighlighted);
                    sLogUtility.info(PhoneHmiLogIds.PF_RM_HIGHLT_PACKAGE, menuBarHighlighted);
                    //CACDF-126595 : Reset the module switch variables when call info. in status bar clicked
                    if (mContext != null) {
                        mPhoneFragmentPresenter.setHighlightedModulePackageName(mContext.getPackageName());
                    }
                    mPhoneFragmentPresenter.setIsModuleSwitch(false);
                    mPhoneMenuBarSupport.setOrRemoveMenuBarHighlight(menuBarHighlighted, false);
                    mPhoneFragmentPresenter.setMenuBarHighlightPackage(null);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "menuBarHighlighted package or mPhoneMenuBarSupport is null");
                    sLogUtility.info(PhoneHmiLogIds.PF_CHECKINTENT_LAST_MODULE_PAC_OR_PMBS_NULL);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " STATUS"
                        + intent.getBundleExtra(PhoneHmiConstants.EXTRA_STATUS));
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_STATUS);
                //To dismiss contact info in case the status is clicked when on contact info
                if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    //CACDF-156144: To dismiss contact info screen in 8.4 variants on call
                    mPhoneBookBaseFragmentVariant.dismissContactInfo();
                } else {
                    mPhoneBookBaseFragment.dismissContactInfo();
                }
                mRecentsBaseFragment.dismissContactInfo();
                if (mPhoneFragmentPresenter != null) {
                    mPhoneFragmentPresenter.dismissContactListFragmentWithConstantSearch();
                }

            } else if (intent.hasExtra(PhoneHmiConstants.CONST_NOTIFICATION_EXTRA)) {
                bundle = intent.getBundleExtra(PhoneHmiConstants.CONST_NOTIFICATION_EXTRA);
                //Fix for CACDF-72515
                // For 8.4/10.1 , If device details page is shown in phone module,
                // then it is closed before tab switch
                if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    removeDeviceDetailsFragment(false);
                }
                setActivePhoneOnMissedCallNotification(bundle);
            } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_SHORTCUT)) {
                setAndHighlightMenuBar(PhoneHmiConstants.LAUNCHER_PACKAGE);
                storeMenuBarHighlightDetails(PhoneHmiConstants.LAUNCHER_PACKAGE);
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_SHORTCUT);
            } else if (intent.hasExtra(PhoneConstants.EXTRA_CALL_AT_IDLE_STATE)) {
                bundle = intent.getBundleExtra(PhoneConstants.EXTRA_CALL_AT_IDLE_STATE);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " intent from unknown module ");
                sLogUtility.warn(PhoneHmiLogIds.PF_CI_INTENT_FROM_UNKNOWN_MODULE);
            }
            if (!mLaunchMode) {
                mIntent = null;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " intent is null ");
            sLogUtility.warn(PhoneHmiLogIds.PF_CI_INTENT_NULL);
        }

        //CACAQ-9706 : Need to close DND / Device settings fragment while
        // loading DM from other modules
        if (mPhoneFragmentPresenter.getIsModuleSwitch() || needToCloseSettings) {
            closeDeviceSettingsScreen();
        }

        if (bundle != null) {
            tabPosition = bundle.getInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                    PhoneHmiConstants.TAB_ID_INVALID);
            if (mMultiPagerFragment != null && mMultiPagerFragment.isInitialised()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 15, " + tabPosition);
                mMultiPagerFragment.switchTab(tabPosition);
            } else {
                loadScreen();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " bundle is null");
            sLogUtility.warn(PhoneHmiLogIds.PF_CI_BUNDLE_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "needToShowDeviceManager"
                + needToShowDeviceManager);
        //FRCR-1073:check fake highlight already set by modules.If not,highlight APP menu when projection active
        if (!mPhoneFragmentPresenter.isFakeHighlightSet()) {
            sLogUtility.info(PhoneHmiLogIds.PF_MODULE_SWITCH_NOT_TRUE);
            mPhoneFragmentPresenter.highlightAppMenuBarIcon(mContext);
            mPhoneFragmentPresenter.storeLastModuleDetails(PhoneHmiConstants.APPS_PACKAGE);
            //set needToShowDeviceManager to true if APP menu highlighted
            if (mPhoneFragmentPresenter.isAppMenuHighlighted()) {
                needToShowDeviceManager = true;
            }
        }
        //CACDF-46812 - The user isn't taken to Device Manager when is no device connected.
        //if Phone App is launched from Vehicle(also call is in progress)
        // or Media (by clicking BT button),
        // or PhoneService (to show device list or pairing)
        // or Widget (by clicking "add device") => Device manager screen should be loaded.
        if (needToShowDeviceManager) {
            loadDeviceTab();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store and switch menubar icon highlight to given module
     * @param packageName : Represents the package Name
     */
    public void setAndHighlightMenuBar(String packageName) {
        TraceLog.entryLog();
        if (packageName != null && mMenuBarSupport != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setAndHighlightMenuBar :: " + packageName);
            sLogUtility.info(PhoneHmiLogIds.PF_HIGHLT_PACKAGE, "Package_Name" + packageName);
            mMenuBarSupport.highlightMenuBarItem(packageName);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to store MenuBar Highlight Details
     * @param packageName : package name to be stored for setting highlight and back button launch
     */
    private void storeMenuBarHighlightDetails(String packageName) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PF_STORE_MENUBAR_DETAILS, "Package_Name: " + packageName);
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setMenuBarHighlightPackage(packageName);
            mPhoneFragmentPresenter.setHighlightedModulePackageName(packageName);
            mPhoneFragmentPresenter.setBackButtonLaunchPackage(packageName);
            mPhoneFragmentPresenter.setIsModuleSwitch(true);
            mPhoneFragmentPresenter.setFakeHighlightFlag(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check if DeviceManagerService is connected
     */
    private void checkDmServiceConnected() {
        TraceLog.entryLog();
        mDmServiceConnected = DeviceServiceInterface.getDeviceServiceConnected();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF_mDmServiceConnected: " + mDmServiceConnected);
        sLogUtility.info(PhoneHmiLogIds.PF_CHECK_DMS_CONNECTED, mDmServiceConnected);
        if (mDmServiceConnected) {
            mDeviceDetailsPresenter.setDmPhoneBindStatus(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to close the device settings
     */
    private void closeDeviceSettingsScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CloseSettingsScreen");
        IDeviceDetailsPresenter deviceDetailsPresenterInstance = DeviceDetailsPresenter.getInstance();
        if (deviceDetailsPresenterInstance != null) {
            if (deviceDetailsPresenterInstance.getDndDialogPopupStatus() != null) {
                deviceDetailsPresenterInstance.getDndDialogPopupStatus().closeDndSettingsDialog();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Dnd null");
                sLogUtility.info(PhoneHmiLogIds.PF_SHOWDEVICEDETALS_DND_DIALOG_INSTANCE_NULL);
            }
            if (deviceDetailsPresenterInstance.getSettingDialogPopupStatus() != null) {
                deviceDetailsPresenterInstance.getSettingDialogPopupStatus().closeSettingsDialog();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Settings null");
                sLogUtility.info(PhoneHmiLogIds.PF_SHOWDEVICEDETALS_SETTINGS_DIALOG_INSTANCE_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to load last fragment prior to the call tab.
     * @param deviceId : Id of a particular device.
     */
    private void loadLastTab(@NonNull String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PF_LOAD_LAST_TAB, deviceId);
        if (mCallDeviceCommonBaseFragment != null) {
            boolean callTabActiveStatus;
            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                callTabActiveStatus = mCallDeviceCommonBaseFragment.getCallTabActiveStatus();
            } else {
                callTabActiveStatus = mIsCallTabActiveEpf;
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Call tab Active Status: " + callTabActiveStatus);
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_LOAD_LAST_TAB_CALL_ACTIVE_STATUS,
                    callTabActiveStatus, "Call Active Status: " + callTabActiveStatus);
            Boolean activeCallInOtherDevice = false;
            List<DeviceData> deviceDataList = mDeviceDetailsPresenter
                    .getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
            if (callTabActiveStatus) {
                List<CallData> callList = mCallDeviceCommonBaseFragment.getCurrentCallDetails();
                for (CallData callData : callList) {
                    if (callData.getDeviceId() != null && !callData.getDeviceId().equals(deviceId)) {
                        activeCallInOtherDevice = true;
                        break;
                    }
                }
                //The tab should not be replaced when timer is running
                if (mCallDetailsPresenter.getAllCurrentCalls().isEmpty()
                        && mCallDetailsPresenter.getTimerRunningStatus()
                        && deviceDataList != null && !deviceDataList.isEmpty()) {
                    // CACDF-72321 call screen displayed issue fix
                    activeCallInOtherDevice = true;
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeCallInOtherDevice : "
                            + activeCallInOtherDevice);
                    sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ACTIVE_CALL_IN_OTHER_DEVICE_VALUE,
                            activeCallInOtherDevice);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_ACTIVE_CALL_IN_OTHER_DEVICE_EMPTY);
                }
                if (!activeCallInOtherDevice) {
                    resetPhoneTab();
                }
            } else if (deviceDataList.size() == PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO) {
                if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 16, "
                            + PhoneHmiConstants.TAB_ID_DEVICE);
                    mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_DEVICE);
                } else {
                    //Handle screen for no device connected cases.
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "devicelist size"
                        + deviceDataList.size());
            }
            TraceLog.exitLog();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PF_LLT_MCALL_DVC_COMMON_BASE_FRGMNT_NULL);
        }
    }

    /**
     * @brief Function used to enable/disable a tab. Based on the status provided,
     *        the tab will be enabled/disabled.
     * @param tabId : Id of the tab
     * @param status : enable/disable status
     */
    private void enableDisableTab(int tabId, boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "tabId : " + tabId + "  status: " + status);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ENABLE_DISABLE_TAB_TAB_ID,
                tabId, "tabId : " + tabId);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ENABLE_DISABLE_TAB_TAB_STATUS,
                status, "  status: " + status);
        boolean currentTabStatus = mMultiPagerFragment.getTabStatus(tabId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "currentTabStatus : " + currentTabStatus);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ENABLE_DISABLE_TAB_CURRENT_TAB_STATUS,
                currentTabStatus, "  currentTabStatus: " + currentTabStatus);
        if (currentTabStatus != status) {
            mMultiPagerFragment.setTabState(tabId, status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check incoming call count.
     * @param callDataList : Contains call list
     * @return callData : return call details
     */
    private int incomingCallCount(List<CallData> callDataList) {
        TraceLog.entryLog();
        int count = 0;
        CallData callData;
        if (callDataList != null) {
            for (int i = 0; i < callDataList.size(); i++) {
                callData = callDataList.get(i);
                if ((callData != null) && (callData.getCallStatus() == CallData
                        .CALL_STATE_INCOMING)) {
                    count++;
                }
            }
        }
        TraceLog.exitLog();
        return count;
    }

    /**
     * @brief Method used to keep the current and previous tab index.
     * @param currentTabIndex : Indicates the current tab index
     */
    @Override
    public void onPageSelected(int currentTabIndex) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "currentTabIndex " + currentTabIndex);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_PAGE_SELECTED_CURRENT_TAB_INDEX,
                currentTabIndex, "currentTabIndex " + currentTabIndex);
        mPersonalAccountPresenter.setLastViewedTab(currentTabIndex);
        mPhoneFragmentPresenter.setLastViewedTab(currentTabIndex);
        StatusBarManager statusBarManager = StatusBarManager.getInstance(mContext.getApplicationContext());
        if (statusBarManager != null) {
            statusBarManager.setStatusBarVisibility();
        }
        // when tabs except kepypad is selected, tune knob is subscribed.
        boolean registerTuneKnob = currentTabIndex
                != PhoneUtilities.getVariantSpecificKeypadTabId(getContext())
                && isPhoneModuleActive();
        mDeviceDetailsPresenter.registerForTuneKnobEvents(registerTuneKnob);
        /*if (mCallDeviceCommonBaseFragment.getDeviceTabActiveStatus()) {
            switchToCallTab(mCallDetailsPresenter.getCurrentCalls());
            mMultiPagerFragment.switchTab(currentTabIndex);
        }*/
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            updatePreviousTab(currentTabIndex);
        } else {
            updatePreviousTabEpf(currentTabIndex);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to notify voice recognition status
     * @param vrStatus : Voice recognition status.1 if voice recognition starts else 0.
     */
    @Override
    public void voiceRecognitionStatusChanged(@PhoneHmiConstants.VoiceRecognition int vrStatus) {
        TraceLog.entryLog();
        if (mContext != null && vrStatus == PhoneHmiConstants.VoiceRecognition.VOICE_RECOGNITION_DISCONNECTED) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_VR_STATUS, vrStatus);
            StatusBarManager statusBarManager = StatusBarManager.getInstance(mContext.getApplicationContext());
            if (statusBarManager != null) {
                statusBarManager.setDeviceId(null);
                statusBarManager.setSiriStatusBarVisibility(false);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "statusBarManager null...");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_VR_STATUS_CONTEXT_NULL,
                    "PhoneFragment voiceRecognitionStatusChanged mContext null");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "invalid vr status");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle device manager popup
     * @param showStatus : represent the screen device manager popup status.
     */
    @Override
    public void handleDeviceManagerPopup(boolean showStatus) {
        // in Case of 7 " screen,DM screen has 2 instances.to handle this,set the instance.
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            if (showStatus) {
                mCallDeviceCommonBaseFragment.setDeviceManagerActive(false);
                mDeviceDetailsFragment.setDeviceManagerActiveStatus(true);
            } else {
                mDeviceDetailsFragment.setDeviceManagerActiveStatus(false);
                mCallDeviceCommonBaseFragment.setDeviceManagerActive(true);
            }
        }
    }

    /**
     * @brief Function used to get intent received from other modules.
     * @param intent : Instance of intent.
     */
    @Override
    public void onBroadcastReceived(Intent intent) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF_onBroadcastReceived");
        /* checkIntent will be called two times if broadcast received after PhoneFragment onresume
        invoked but will not cause any issue as intent will be NULL during first time.*/
        if (checkIntentForPairingOrDeviceManager(intent)) {
            HistoricalData.setHistoricalDataMap(PhoneHmiConstants
                    .KEY_SHOW_STATUS_OF_NO_PHONE_CONNECTED_SCREEN, true);
        }
        if (mFragmentDelayHandler == null
                && mMultiPagerFragment != null && mMultiPagerFragment.isInitialised()) {
            sLogUtility.info(PhoneHmiLogIds.PH_OBR_DELAY_HANDLER_CHECK_INTENT);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mFragmentDelayHandler is Null");
            checkIntent(intent);
            PhoneMainActivity.setCustomIntent(null);
        } else {
            sLogUtility.info(PhoneHmiLogIds.PH_OBR_HANDLER_OR_MULTIPGR_NULL);
            mIntentAfterMultiPager = intent;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show device manager Screen
     */
    @Override
    public void showDeviceManager() {
        TraceLog.entryLog();
        //if 8.4 or 10.1, load the device manager screen, else switch the device tab.
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            showDeviceDetailsFragment();
        } else  {
            if (mMultiPagerFragment != null) {
                mMultiPagerFragment.switchTab(PhoneHmiConstants.TAB_ID_DEVICE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the current and previous tab index.
     * @param currentTabIndex : Indicates the current tab index
     */
    private void updatePreviousTab(int currentTabIndex) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PF_UPDATE_PREV_TAB, currentTabIndex);
        boolean callTabActiveStatus;
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            callTabActiveStatus = mCallDeviceCommonBaseFragment.getCallTabActiveStatus();
        } else {
            callTabActiveStatus = mIsCallTabActiveEpf;
        }
        if (callTabActiveStatus) {
            mPreviousTab = mCurrentTab;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPreviousTab " + mPreviousTab);
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_UPDATE_PREVIOUS_TAB_PREVIOUS_TAB,
                    mPreviousTab, "mPreviousTab " + mPreviousTab);
        }
        mCurrentTab = currentTabIndex;

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected: mCurrentTab "
                + mCurrentTab);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_UPDATE_PREVIOUS_TAB_CURRENT_TAB,
                mCurrentTab, "onPageSelected: mCurrentTab " + mCurrentTab);

        if (callTabActiveStatus && currentTabIndex != PhoneHmiConstants
                .TAB_ID_DEVICE) {
            mPreviousTab = currentTabIndex;
            if (mCallback != null) {
                mCallback.removeBackgroundImage();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallback is null");
                sLogUtility.warn(PhoneHmiLogIds.PF_UPT_MCALL_BACK_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getActiveStatus true :mPreviousTab "
                    + mPreviousTab);
        }
        if (callTabActiveStatus) {
            mPersonalAccountPresenter.setLastViewedTab(mPreviousTab);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getActiveStatus true :mPreviousTab "
                + mPreviousTab + "  mCurrentTab :  " + mCurrentTab);
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to update the current and previous tab index for 8.4 inch
     * @param currentTabIndex : Indicates the current tab index
     */
    private void updatePreviousTabEpf(int currentTabIndex) {
        TraceLog.entryLog();
        boolean callTabActiveStatus = false;
        if (mIsCallTabActiveEpf) {
            callTabActiveStatus = true;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callTabActive " + callTabActiveStatus);
        if (callTabActiveStatus) {
            mPreviousTab = mCurrentTab;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPreviousTab " + mPreviousTab);
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_UPDATE_PREVIOUS_TAB_PREVIOUS_TAB,
                    mPreviousTab, "mPreviousTab " + mPreviousTab);
        }
        mCurrentTab = currentTabIndex;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected: mCurrentTab "
                + mCurrentTab);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_UPDATE_PREVIOUS_TAB_CURRENT_TAB,
                mCurrentTab, "onPageSelected: mCurrentTab " + mCurrentTab);

        if (callTabActiveStatus && currentTabIndex != PhoneHmiConstants
                .TAB_ID_CALL_EPF) {
            //CACDF-54856 - Fix for showing Device Manager instead of staying on the same page
            //while ending call.

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DM switch required status is "
                    + mDeviceManagerSwitchRequired);
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_UPTEPF_DM_SWITCH_STATUS,
                    mDeviceManagerSwitchRequired);
            if (mDeviceManagerSwitchRequired) {
                mDeviceManagerSwitchRequired = false;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DM switch not required");
                sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_UPTEPF_DM_SWITCH_NOT_REQUIRED,
                        "DMSwitch not required",
                        "PhoneFragment updatePreviousTabepf DM Switch not required");
            }

            mPreviousTab = currentTabIndex;
            if (mCallback != null) {
                mCallback.removeBackgroundImage();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallback is null");
                sLogUtility.warn(PhoneHmiLogIds.PF_UPTE_MCALL_BACK_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getActiveStatus true :mPreviousTab "
                    + mPreviousTab);
        }
        if (callTabActiveStatus) {
            mPersonalAccountPresenter.setLastViewedTab(mPreviousTab);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getActiveStatus true :mPreviousTab "
                + mPreviousTab + "  mCurrentTab :  " + mCurrentTab);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notifyStatus screen change.
     * @param screenId : Screen id of new screen
     */
    @Override
    public void onChangeScreen(int screenId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PF_CHANGE_SCREEN, screenId);
        if (mMultiPagerFragment != null && !PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 17, " + PhoneHmiConstants.TAB_ID_DEVICE);
            mMultiPagerFragment.switchTab(PhoneHmiConstants
                    .TAB_ID_DEVICE);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mMultiPagerFragment null ");
            sLogUtility.warn(PhoneHmiLogIds.PF_OCS_MMULTI_PAGER_FRGMNT_NULL);
        }
        TraceLog.exitLog();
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
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        // do nothing
    }

    /**
     * @brief Method to notify screen off status changed.
     * @param screenOffStatus : screen off status.
     */
    @Override
    public void notifyScreenOffStatusChanged(int screenOffStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyScreenOffStatusChanged"
                + screenOffStatus);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_NOTIFY_SCREEN_OFF_STATUS_CHANGED, screenOffStatus);
        // if HU is in screen off state, then tune knob is unsubscribed
        // for other modules to perform background actions.
        if (screenOffStatus == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            mDeviceDetailsPresenter.registerForTuneKnobEvents(false);
        } else if (screenOffStatus == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            if (mDeviceDetailsPresenter != null && mDeviceDetailsPresenter.getPairedDeviceList() != null
                    && mDeviceDetailsPresenter.getPairedDeviceList().size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                    && mDeviceDetailsPresenter.isPhoneScreenShowing()) {
                //Tune knob is subscribed only if phone module is active.
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device list size greater than zero");
                sLogUtility.info(PhoneHmiLogIds.PF_NOTIFY_SCREEN_OFF_STATUS_CHANGED_DLS_GREATER_THAN_ZERO);
                boolean registerTuneKnob = PhoneFragmentPresenter.getInstance().getLastViewedTab()
                        != PhoneUtilities.getVariantSpecificKeypadTabId(mContext);
                //tune knob is subscribed again when screen is on only
                // if the paired device list is not empty or the current screen is not keypad.
                mDeviceDetailsPresenter.registerForTuneKnobEvents(registerTuneKnob);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No Paired devices");
                sLogUtility.warn(PhoneHmiLogIds.PF_NOTIFY_SCREEN_OFF_STATUS_CHANGE_NO_DEVICE_PAIRED);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenoffstatus" + screenOffStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used to update the paired device list.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        changeTabEnableStatus();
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
     * @brief Method initiated when favorite is added.
     */
    @Override
    public void onFavoriteAdded() {
        TraceLog.entryLog();
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                && getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY)) {
            getArguments().clear();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method initiated when header is clicked.
     */
    @Override
    public void onHeaderClicked() {
        TraceLog.entryLog();
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                && getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY)) {
            getArguments().clear();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used for updating recents based on connection status.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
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
        //Remove call screen if active phone is different
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onActivePhoneChanged - " + deviceId);
        if (mCallDeviceCommonBaseFragment != null) {
            List<CallData> currentCallDetails = mCallDeviceCommonBaseFragment.getCurrentCallDetails();
            if (currentCallDetails != null && deviceId != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "active call size - "
                       + currentCallDetails.size());
                if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    if (!(currentCallDetails.isEmpty()) && !(deviceId.equals(currentCallDetails
                            .get(PhoneHmiConstants.DEFAULT_DEVICE_INDEX).getDeviceId()))) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "active call device id - "
                                + currentCallDetails.get(PhoneHmiConstants.DEFAULT_DEVICE_INDEX).getDeviceId());
                        //CACDF-133283 :Block call tab removal on active phone while call terminated
                        if (mIsCallTabActiveEpf && mCallDetailsPresenter != null
                                && !(mCallDetailsPresenter.getEndTimerRunningStatus())) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call active, Removing call screen");
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 18, " + mPreviousTab);
                            sLogUtility.warn(PhoneHmiLogIds.PF_OAPC_GETL_END_TIMER_STATUS,
                                    mCallDetailsPresenter.getEndTimerRunningStatus());
                            mMultiPagerFragment.switchTab(mPreviousTab);
                            mIsCallTabActiveEpf = false;
                            mMultiPagerFragment.hideTab(PhoneHmiConstants.TAB_ID_CALL_EPF, true);
                            mCallDetailsFragment.hideCallLayout(mIsCallTabActiveEpf);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call screen active. showing call screen");
                        switchToCallTab(currentCallDetails);
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallDeviceCommonBaseFragment is null");
            sLogUtility.warn(PhoneHmiLogIds.PF_OAPC_MCALL_DVC_COMMON_BASE_FRGMNT_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overidden method on change screen
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //do nothing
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
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mPhoneModuleActive : " + mPhoneModuleActive);
        sLogUtility.info(PhoneHmiLogIds
                        .PHONE_FRAGMENT_ON_PERSONAL_ACCOUNT_STATUS_CHANGED_PHONE_MODULE_ACIVE_STATUS,
                mPhoneModuleActive, "mPhoneModuleActive : " + mPhoneModuleActive);

        if (mPhoneModuleActive) {
            switchTabOnProfileChange();
        }

        TraceLog.exitLog();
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
        //do nothing
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //do nothing
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        //do nothing.
    }

    @Override
    public void switchToMultiPagerFragment() {
        TraceLog.entryLog();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            int lastViewedTab = PhoneFragmentPresenter.getInstance().getLastViewedTab();
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_SWITCH_TO_MULTIPAGER_FRAGMENT_TAB_ID,
                    lastViewedTab);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "lastViewedTab : "
                    + lastViewedTab);
            removeDeviceDetailsFragment(false);
            // when switched to other tabs from device manager,
            // current tab except keypad should be subrcibed.
            boolean registerTuneKnob = lastViewedTab
                    != PhoneUtilities.getVariantSpecificKeypadTabId(getContext());

            //CACDF-160240 : subscribe tune knob when switching to multipager.
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_GO_TO_DEVICE_MANAGER_SCREEN_VISIBLE_STATUS,
                    mIsGToDeviceManagerFragmentIsShowing);
            if (mIsGToDeviceManagerFragmentIsShowing) {
                mDeviceDetailsPresenter.registerForTuneKnobEvents(false);
            } else {
                mDeviceDetailsPresenter.registerForTuneKnobEvents(registerTuneKnob);
            }
            //fix for CACDF-63663
            //onBackPress from deviceList, trigger onPageSelected for current tab
            if (lastViewedTab == PhoneHmiConstants.TAB_ID_CONTACTS_EPF) {
                if (mPhoneBookBaseFragmentVariant != null
                        && mPhoneBookBaseFragmentVariant.getIsActive()) {
                    mPhoneBookBaseFragmentVariant.setScreenShowingStatus(true);
                    mPhoneBookBaseFragmentVariant.onPageSelected();
                }
            } else if (lastViewedTab == PhoneHmiConstants.TAB_ID_RECENTS_EPF) {
                if (mRecentsBaseFragment != null && mRecentsBaseFragment.getIsActive()) {
                    mRecentsBaseFragment.setScreenShowingStatus(true);
                    mRecentsBaseFragment.onPageSelected();
                }
            } else if (lastViewedTab == PhoneHmiConstants.TAB_ID_FAVORITES_EPF) {
                if (mFavoriteContactsFragment != null
                        && mFavoriteContactsFragment.getActiveStatus()) {
                    mFavoriteContactsFragment.setIsShowing(true);
                    mFavoriteContactsFragment.onPageSelected();
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "lastViewedTab "
                    + lastViewedTab);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable discovery screen when VR hard key is pressed.
     * @param bundle : represents the bundle that contains tab position and screen id .
     */
    public void startDiscoveryMode(Bundle bundle) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PF_START_DISCOVERY_MODE);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device_Discovery_Called");
        if (bundle != null) {
            int tabPosition = bundle.getInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                    PhoneHmiConstants.TAB_ID_INVALID);
            int screenId = bundle.getInt(PhoneHmiConstants.KEY_SCREEN_ID);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Tab position : " + tabPosition
                    + " Screen Id : " + screenId);
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_START_DISCOVERY_MODE_SCREEN_ID_AND_TAB_POSITION,
                    new Integer[]{tabPosition, screenId});
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_START_DISCOVERY_MODE_DRIVER_DISTRACTION_CHANGED_STATE,
                    mDdStateChanged);
            if (mDdStateChanged) {
                DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
                handler.showPopup(null);
            } else {
                sLogUtility.info(PhoneHmiLogIds.PH_PF_START_DISCOVERY_MODE_SHOW_DEVICE_DISCOVERY_POPUP);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF:switchTab 19, " + tabPosition);
                mMultiPagerFragment.switchTab(tabPosition);
                if (mDeviceDiscoveryHandler == null) {
                    mDeviceDiscoveryHandler = new DeviceDiscoveryHandler(getContext());
                }
                bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants.PairingPopupType
                        .TYPE_DEVICE_DISCOVERY);
                //CACDF-149788 : Avoid BT authentication POPUP displayed twice issue.
                if (!DeviceDiscoveryHandler.isPopupShowing()) {
                    mDeviceDiscoveryHandler.showPopup(bundle);
                }
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Function used to handle onResume
     */
    private synchronized void handleOnResume() {
        TraceLog.entryLog();

        //Fix for CACDF-62588
        //Paging should be reset only in case of module switch.
        if (mDeviceDetailsPresenter != null) {
            if (mDeviceDetailsPresenter.getResetAutoConnection()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mResetAutoConnection Called");
                sLogUtility.info(PhoneHmiLogIds.PF_RESET_AUTOCONNECTION_CALLED);
                mPhoneFragmentPresenter.resetAutoConnection();
            }
            mDeviceDetailsPresenter.setResetAutoConnection(false);
        }

        if (mResumeHandler != null && mRunnable != null) {
            mResumeHandler.removeCallbacks(mRunnable);
            mResumeHandler = null;
            mRunnable = null;
        }
        mRunnable = new TimerHandleOnResume();
        mResumeHandler = new Handler();
        mResumeHandler.postDelayed(mRunnable, PhoneHmiConstants.PF_RESUME_HANDLER_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check device list popup shows on module switch or within HMI
     */
    private void checkModuleSwitchForDeviceListPopup() {
        TraceLog.entryLog();
        if (mPhoneFragmentPresenter != null && mDeviceDetailsFragmentLayoutPopup != null
                && mDeviceDetailsFragmentLayout != null
                && mContext != null && mPhoneFragmentPresenter.getHighlightedModulePackageName() != null) {
            if (!mPhoneFragmentPresenter.getIsModuleSwitch()) {
                //CACAQ-9706 : Shows tab view (along with phone book, recent & keypad) while
                // Device Manager triggered within HMI and hides new device manager popup screen
                mDeviceDetailsFragmentLayoutPopup.setVisibility(View.GONE);
                mDeviceDetailsFragmentLayout.setVisibility(View.VISIBLE);
                sLogUtility.info(PhoneHmiLogIds.PF_CHECK_MODULE_SWITCH_PFP_ON_PHONE_SCREEN_VISIBLE);
                mPhoneFragmentPresenter.onPhoneScreenVisible();
                mPhoneFragmentPresenter.setPhoneModuleActiveStatus(true);
                /*Remove DeviceDetailsFragment which was created in popup if it is present, when Device Manager is
                opened in Tab again after opened from other modules.*/
                Fragment fragment = ((FragmentActivity) mContext).getSupportFragmentManager()
                        .findFragmentById(R.id.frame_layout_page_view_holder_popup);
                if (fragment != null) {
                    ((FragmentActivity) mContext).getSupportFragmentManager().beginTransaction()
                            .remove(fragment).commit();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DDF_In_Popup_Null");
                    sLogUtility.warn(PhoneHmiLogIds.PF_DDF_IN_POPUP_NULL);
                }
            } else {
                //CACAQ-9706 : Shows new device manager popup screen while Device Manager triggered
                // from other module and hides tab view (along with phonebook, recent & keypad)
                mDeviceDetailsFragmentLayout.setVisibility(View.GONE);
                mDeviceDetailsFragmentLayoutPopup.setVisibility(View.VISIBLE);
                sLogUtility.info(PhoneHmiLogIds.PF_CHECK_MODULE_SWITCH_PFP_ON_PHONE_SCREEN_HIDDEN);
                mPhoneFragmentPresenter.onPhoneScreenHidden();
                mPhoneFragmentPresenter.setPhoneModuleActiveStatus(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method initiated when Multipager is added.
     */
    @Override
    public void onMultiPagerAdded() {
        TraceLog.entryLog();
        changeMultipagerTabState();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            if (mPersonalAccountPresenter != null) {
                // Fix for CACDF-91534 : Automatically switch to Keypad tab from Recent tab
                mMultiPagerFragment.hideTab(PhoneHmiConstants.TAB_ID_CALL_EPF, true,
                        mPersonalAccountPresenter.getLastViewedTab());
            }
            mIsCallTabActiveEpf = false;
            mCallDetailsFragment.hideCallLayout(mIsCallTabActiveEpf);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Not isEightPointFourOrTenPointOneVariant");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when driver distraction state changed.
     * @param judgementType : judgement type
     * @param state : judgement state
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "judgementType: " + judgementType);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_DD_STATE_CHANGED_JUDGEMENT_TYPE, judgementType);
        mDdJudgementState = state;
        stopPairingStatus(mDdJudgementState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + mDdJudgementState);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_ON_DD_STATE_CHANGED_JUDGEMENT_STATE, mDdJudgementState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop pairing process on the basis of driver distraction status .
     * @param state : state of Driver Distraction is zero/one
     */
    private void stopPairingStatus(int state) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_STOP_PAIRING_STATUS_DRIVER_DISTRACTION_STATE,
                state);
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            mDdStateChanged = true;
        } else {
            mDdStateChanged = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param projectionStatus : Projection status.
     * @param profileType : Type of Projection used.
     */
    @Override
    public void onProjectionConnectionStatusChanged(String deviceId, int projectionStatus, int profileType) {
        TraceLog.entryLog();
        TraceLog.log(PhoneHmiConstants.TAG, "projectionStatus : " + profileType
                + "projectionStatus : " + profileType);
        sLogUtility.info(PhoneHmiLogIds.PF_PROJECTION_CONNECTION_STATUS,
                new Integer[]{profileType, projectionStatus});
        DeviceData deviceData = mDeviceDetailsPresenter.getDeviceDataFromDeviceId(deviceId);
        //FRCR-1073:Load DM when projection device is launching
        //CACDF-148777:Avoid loading of DM screen for CP/AA auto connection
        if (projectionStatus == PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING
                && ((profileType == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE
                && !ProjectionDetailsPresenter.getInstance().isCpAutoConnection(deviceData))
                || (profileType == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE
                && !ProjectionDetailsPresenter.getInstance().isAaAutoConnection(deviceData)))) {
            //load DM when top activity is Phone and DM is not in foreground
            if (PhoneHmiConstants.PHONE_PACKAGE.equals(mDeviceDetailsPresenter.getTopActivity())
                    && mDeviceDetailsPresenter.isPhoneScreenShowing()
                    && !mPhoneFragmentPresenter.getDmScreenActiveStatus()) {
                //Remove Go To Device Manager Fragment
                if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    if (mMultiPagerFragment != null && mMultiPagerFragment.isInitialised()) {
                        setMultiPagerTabVisibility(true,
                                true, null);
                    }
                } else {
                    //For 7 inch flags should set to show DM with back button
                    mPhoneFragmentPresenter.setHighlightedModulePackageName(PhoneHmiConstants.APPS_PACKAGE);
                    mPhoneFragmentPresenter.setIsModuleSwitch(true);
                }
                loadDeviceTab();
            }
        }
        if (profileType == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE
                || profileType == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE) {
            //FRCR-1073:check fake highlight already set by modules.If not,highlight APP menu when projection active
            if (projectionStatus == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
                if (PhoneHmiConstants.PHONE_PACKAGE.equals(mDeviceDetailsPresenter.getTopActivity())
                        && mDeviceDetailsPresenter.isPhoneScreenShowing()
                        && !mPhoneFragmentPresenter.isFakeHighlightSet()) {
                    mPhoneFragmentPresenter.highlightAppMenuBarIcon(mContext);
                    mPhoneFragmentPresenter.storeLastModuleDetails(PhoneHmiConstants.APPS_PACKAGE);
                    //load Device Tab if top activity is phone and projection is active
                    if (!mPhoneFragmentPresenter.getDmScreenActiveStatus()) {
                        loadDeviceTab();
                    } else {
                        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_DM_SCREEN_ACTIVE);
                    }
                }
            } else if (projectionStatus == PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT) {
                //FRCR-1424:PU0064 popup need to dismiss if projection stopped for type 2 temp device
                if (deviceData != null && deviceData.getDeviceType() == PhoneHmiConstants.DEVICE_TEMP) {
                    sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_TYPE_2_DEVICE, deviceId);
                    if (mDeviceDetailsPresenter.getMaxPairStatus()) {
                        PopupServicePresenter.getInstance(mContext).cancelPopup(
                                mDeviceDetailsPresenter.getReceiptNumber());
                    } else {
                        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_MAX_PAIR_STATUS_FALSE);
                    }
                } else {
                    sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_NOT_TYPE_2_DEVICE);
                }
                /*FRCR-1073, CACDF-159753, FRQA-5907 (Based on answer for Q3): As per modification, when projection
                is disconnected, Menubar highlight will remain in Apps and pressing the back button will go to Apps
                screen. Also, reverted fix for CACDF-143562*/
            } else {
                sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_FAKE_HIGHLIGHT_SET);
            }
        }
        if (profileType == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE) {
            mCarplayConnectionStatus = projectionStatus;
        }
        if (profileType == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE
                && projectionStatus == PhoneHmiConstants.PROFILE_CONNECTED) {
            //CACDF-27019 - Update the device tab based on Carplay connection.
            //FRCR-1073:Updated the condition by checking DM screen active status before switching to call tab
            if (mCallDeviceCommonBaseFragment != null && !mPhoneFragmentPresenter.getDmScreenActiveStatus()) {
                switchToCallTab(mCallDeviceCommonBaseFragment.getCurrentCallDetails());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(String deviceId, int hfpStatus) {
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                && hfpStatus == PhoneHmiConstants.PROFILE_CONNECTED) {
            boolean showStatus = PhoneUtilities.getShowStatusOfGoToDeviceManagerFragment();
            TraceLog.log(PhoneHmiConstants.TAG, "onHfpConnectionStatusChanged showStatus "
                    + showStatus);
            sLogUtility.info(PhoneHmiLogIds.PH_PF_SHOW_STATUS, showStatus);
            if (showStatus) {
                //CACDF-59908 : Removing Go To Device Manager Fragment from Multi pager layout
                if (mMultiPagerFragment != null && mMultiPagerFragment.isInitialised()) {
                    setMultiPagerTabVisibility(true,
                            true, null);
                }
            }
        } else {
            TraceLog.log(PhoneHmiConstants.TAG,
                    "Not 8.4 and 10.1L variant in onHfpConnectionStatusChanged");
            sLogUtility.info(PhoneHmiLogIds.PH_PF_NOT_EIGHT_POINT_FOUR,
                    "variants not 8.4 and 10.1L");
        }
    }

    /**
     * @brief Wrapper method for invoking setMultiPagerTabVisibility API
     * @param tabVisibility : Describes visibility of HFP tabs
     * @param enableSwipe : Swipe feature availability
     * @param defFragment : Default fragment to show if HFP tabs are disabled
     */
    private void setMultiPagerTabVisibility(boolean tabVisibility, boolean enableSwipe, Fragment defFragment) {
        sLogUtility.info(PhoneHmiLogIds.PF_SET_MULTI_PAGER_TAB_VISIBILITY, tabVisibility);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PF setMultiPagerTabVisibility tabVisibility=" + tabVisibility);
        if (mMultiPagerFragment != null) {
            mMultiPagerFragment.setMultiPagerTabVisibility(tabVisibility, enableSwipe, defFragment);
            //CACDF-160240 : Unsubscribe tune knob when GoToDeviceManagerFragment shows
            if (!tabVisibility && defFragment instanceof GoToDeviceManagerFragment) {
                if (!mPhoneFragmentPresenter.getDmInForegroundStatus()) {
                    mDeviceDetailsPresenter.registerForTuneKnobEvents(false);
                }
                mIsGToDeviceManagerFragmentIsShowing = true;
            } else {
                mIsGToDeviceManagerFragmentIsShowing = false;
                // when tabs except kepypad is selected, tune knob is subscribed.
                int lastViewedTab = PhoneFragmentPresenter.getInstance().getLastViewedTab();
                boolean registerTuneKnob = lastViewedTab
                        != PhoneUtilities.getVariantSpecificKeypadTabId(getContext())
                        && isPhoneModuleActive();
                mDeviceDetailsPresenter.registerForTuneKnobEvents(registerTuneKnob);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mMultiPagerFragment is null");
            sLogUtility.warn(PhoneHmiLogIds.PF_SET_MULTI_PAGER_TAB_VISIBILITY_NULL_OBJECT);
        }
    }

    /**
     * @brief Method to check for showing No Phone connected popup.
     * @return boolean : returns true if no phone popup is displayed.
     */
    public boolean noPhoneConnectedPopupCheck() {
        TraceLog.entryLog();
        // CACDF-38681 - "Would you like to pair a Phone?" popup is not displayed.
        // No phone connected should be shown in case of
        // (A) no devices are paired (B) BTSA is only connected.
        boolean popupShow = false;
        boolean showStatus = PhoneUtilities.getShowStatusOfNoPhoneConnectedScreen();
        if (!showStatus
                && mDeviceDetailsPresenter.isDeviceManagerStarted()
                && mDeviceDetailsPresenter.getBtStatusForHmi()
                && (mDeviceDetailsPresenter.getPairedDeviceList() != null
                && mDeviceDetailsPresenter.getPairedDeviceList().isEmpty())) {
            popupShow = true;
            mDeviceDetailsPresenter.showNoPhoneConnectedPopup(true);
        }
        sLogUtility.info(PhoneHmiLogIds.PHMI_PF_NO_PHONE_CHECK_SHOW_STATUS, popupShow);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "noPhoneConnectedPopupCheck " + popupShow);
        TraceLog.exitLog();
        return popupShow;
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for PhoneFragment instance
         */
        private final WeakReference<PhoneFragment> mPhoneFragment;

        /**
         * @brief Constructor
         * @param phoneFragment : PhoneFragment instance
         */
        public OnResumeHandler(PhoneFragment phoneFragment) {
            mPhoneFragment = new WeakReference<>(phoneFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            PhoneFragment phoneFragmentInstance = mPhoneFragment.get();
            if (phoneFragmentInstance == null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "phoneFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.PF_HM_PF_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            switch (type) {
                case ON_RESUME: {
                    phoneFragmentInstance.handleOnResume();
                }
                break;
                default:
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unhandled type");
                    break;
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Class implements the Runnable interface for resume handler.
     */
    private class TimerHandleOnResume implements Runnable {

        /**
         * @brief Over ride method to execute resume handler task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after resume handler timeout");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " onResume!!");
            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                checkModuleSwitchForDeviceListPopup();
            }
            if (mBindSuccessValue) {
                switchTabOnProfileChange();
            } else {
                loadScreen();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mBindSuccessValue :"
                        + mBindSuccessValue);
            }

            if (mKeypadBaseFragment.getActiveStatus()) {
                mKeypadBaseFragment.onPageSelected();
            }
            mIsCallTabSwitchRequired = true;
            if (mCallDeviceCommonBaseFragment != null) {
                if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    boolean callTabActiveStatus = mCallDeviceCommonBaseFragment.getCallTabActiveStatus();
                    switchToCallTab(mCallDeviceCommonBaseFragment.getCurrentCallDetails());
                    if (callTabActiveStatus && mCurrentTab != PhoneHmiConstants.TAB_ID_CALL) {
                        if (mCallback != null) {
                            mCallback.removeBackgroundImage();
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " mCallback is null");
                            sLogUtility.warn(PhoneHmiLogIds.PF_MCALL_BACK_NULL);
                        }
                    }
                } else {
                    boolean callTabActiveStatus = mIsCallTabActiveEpf;
                    switchToCallTab(mCallDeviceCommonBaseFragment.getCurrentCallDetails());
                    if (callTabActiveStatus && mCurrentTab != PhoneHmiConstants.TAB_ID_CALL_EPF) {
                        if (mCallback != null) {
                            mCallback.removeBackgroundImage();
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " mCallback is null");
                            sLogUtility.warn(PhoneHmiLogIds.PF_MCALLBACK_NULL);
                        }
                    }
                }


            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " getCustomIntent");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Fragment life cycle method
     * @param context : Instance of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_ATTACH);
        mFragmentLog.logOnAttach();
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PF_OA_CONTEXT_NULL);
        }
    }


    /**
     *@brief Override method to update multipager when a theme change occurs
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        mDeviceDetailsPresenter.setDefaultDndLanguage();
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            updateLanguageChanges();
        } else {
            updateLanguageChangesEpf();
        }
        if (mContext != null) {
            StatusBarManager.getInstance(mContext.getApplicationContext()).onRootViewUpdated();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set active phone on missed call notification launch
     * @param bundle : represents the missed call data
     */
    private void setActivePhoneOnMissedCallNotification(Bundle bundle) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PF_SET_ACTIVE_PHONE_MISSED_CALL_NOTIF);
        if (bundle != null
                && bundle.containsKey(PhoneConstants.MissedCallNotification.KEY_DEVICE_ID)) {
            String deviceId = bundle.getString(PhoneConstants.MissedCallNotification.KEY_DEVICE_ID);
            if (mPhoneBookPresenter != null && mDeviceDetailsPresenter != null
                    && mRecentsPresenter != null && deviceId != null) {
                sLogUtility.info(PhoneHmiLogIds
                        .PHONE_FRAGMENT_SET_ACTIVE_DEVICE_ID_ON_MISSED_CALL_NOTIFICATION, deviceId);
                mDeviceDetailsPresenter.setActivePhone(deviceId);
                mPhoneBookPresenter.setActivePhoneOnMissedCall(deviceId);
                mRecentsPresenter.setActivePhoneOnMissedCall(deviceId);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PF_SAPOMCN_DVC_ID_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show projection secondary popup.
     */
    public void checkAndShowProjectionSecondaryPopup() {
        TraceLog.entryLog();
        int profile = PhoneHmiConstants.INVALID_TYPE;
        if (isVisible() && mDeviceDetailsPresenter != null) {
            HashMap<Integer, ProjectionSecondaryPopupHandler> hashMap
                    = ProjectionSecondaryPopupHandler.getReceiptInstanceMap();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "checkAndShowProjectionSecondaryPopup popup is already showing size::"
                            + hashMap.size());
            sLogUtility.info(PhoneHmiLogIds.PF_SCDRY_POPUP_IS_ALREADY_SHOWING_SIZE,
                    hashMap.size());
            if (hashMap.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                    || ProjectionSecondaryPopupHandler.getPopupExitReason()
                    == PopupConstants.DISPOSE_TOUCH_OUTSIDE) {
                //Need to close popup if already showing.
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "checkAndShowProjectionSecondaryPopup popup already showing");
                sLogUtility.info(PhoneHmiLogIds.PF_SCDRY_POPUP_ALREADY_SHOWING);
                ProjectionSecondaryPopupHandler.cancelPopupIfAlreadyShowing();
            } else {
                String deviceId = mDeviceDetailsPresenter.getActivePhoneData();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "checkAndShowProjectionSecondaryPopup deviceId ::" + deviceId);
                sLogUtility.info(PhoneHmiLogIds.PF_CHK_SCDRY_POPUP_DEVICE_ID, deviceId);
                DeviceData deviceData = mDeviceDetailsPresenter.getDeviceDataFromDeviceId(deviceId);
                if (deviceData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "::deviceData :: "
                            + deviceData.toString());
                    sLogUtility.warn(PhoneHmiLogIds.PF_DEVICE_DATA, deviceData.toString());
                    if (deviceData.getSupportingProfiles().contains(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                        profile = DeviceConstants.PROFILE_ANDROID_AUTO;
                    } else if (deviceData.getSupportingProfiles().contains(DeviceConstants.PROFILE_CAR_PLAY)) {
                        profile = DeviceConstants.PROFILE_CAR_PLAY;
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                "checkAndShowProjectionSecondaryPopup:invalid profile");
                    }
                    //showing the popup if projection capabilities are present.
                    if (profile != PhoneHmiConstants.INVALID_TYPE) {
                        Bundle bundle = new Bundle();
                        bundle.putInt(DeviceConstants.BUNDLE_PROFILE_TYPE, profile);
                        bundle.putParcelable(DeviceConstants.BUNDLE_DEVICE_DATA, deviceData);
                        ProjectionSecondaryPopupHandler handler = new ProjectionSecondaryPopupHandler(mContext);
                        handler.showPopup(bundle);
                    } else {
                        sLogUtility.info(PhoneHmiLogIds.PF_INVALID_PROFILE);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, ":invalid profile");
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, ":deviceData null");
                    sLogUtility.info(PhoneHmiLogIds.PF_DEVICE_DATA_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "checkAndShowProjectionSecondaryPopup not visible");
            sLogUtility.info(PhoneHmiLogIds.PF_PHONE_FRAGMENT_NOT_SHOWING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update when language changes.
     */
    private void updateLanguageChanges() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PF_UPDATE_LANG_CHANGES);
        if (isAdded() && mMultiPagerFragment != null) {
            for (int index = PhoneHmiConstants.DEFAULT_INDEX_ZERO; index < mPagerFragments.size()
                    ; index++) {
                String tabTitle = null;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "index value :" + index);
                sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_INDEX_VALUE_FOR_TAB_ID,
                        "index value" + index);
                switch (index) {
                    case PhoneHmiConstants.TAB_ID_PHONE_BOOK:
                        tabTitle = PhoneUtilities.getResourceString(getContext(),
                                PhoneStringConstants.TabHeading.PHONEBOOK);
                        break;

                    case PhoneHmiConstants.TAB_ID_RECENTS:
                        tabTitle = PhoneUtilities.getResourceString(getContext(),
                                PhoneStringConstants.TabHeading.RECENTS);
                        break;

                    case PhoneHmiConstants.TAB_ID_KEYPAD:
                        tabTitle = PhoneUtilities.getResourceString(getContext(),
                                PhoneStringConstants.TabHeading.KEYPAD);
                        break;

                    case PhoneHmiConstants.TAB_ID_DEVICE:
                        tabTitle = PhoneUtilities.getResourceString(getContext(),
                                PhoneStringConstants.TabHeading.DEVICE);
                        if (mCallDeviceCommonBaseFragment.getCallTabActiveStatus()) {
                            tabTitle = PhoneUtilities.getResourceString(getContext(),
                                    PhoneStringConstants.TabHeading.CALL);
                        }
                        break;

                    default:
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "index is not valid");
                        sLogUtility.warn(PhoneHmiLogIds.INVALID_SWITCH_CASE,
                                "PhoneFragment updateLanguageChanges",
                                "index is not valid");
                        break;
                }

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "tab title:" + tabTitle);
                sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_TAB_TITLE_VALUE,
                        "tab title" + tabTitle);
                if (!TextUtils.isEmpty(tabTitle)) {
                    mMultiPagerFragment.setTabTitleAt(index, tabTitle);
                }
            }
            mMultiPagerFragment.updateViewPager();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mMultiPagerFragment is null or view not added");
            sLogUtility.warn(PhoneHmiLogIds.PF_ULC_MMULTI_PAGER_FRGMNT_NULL_OR_VIEW_NOT_ADDED);
        }
    }

    /**
     * @brief Method used to update when language changes for 8.4 inch
     */
    private void updateLanguageChangesEpf() {
        TraceLog.entryLog();
        if (isAdded() && mMultiPagerFragment != null) {
            for (int index = PhoneHmiConstants.DEFAULT_INDEX_ZERO; index < mPagerFragments.size()
                    ; index++) {
                String tabTitle = null;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "index value :" + index);
                sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_INDEX_VALUE_FOR_TAB_ID,
                        "index value" + index);
                switch (index) {
                    case PhoneHmiConstants.TAB_ID_CONTACTS_EPF:
                        tabTitle = PhoneUtilities.getResourceString(getContext(),
                                PhoneStringConstants.TabHeading.CONTACTS_EPF);
                        break;

                    case PhoneHmiConstants.TAB_ID_RECENTS_EPF:
                        tabTitle = PhoneUtilities.getResourceString(getContext(),
                                PhoneStringConstants.TabHeading.RECENTS_EPF);
                        break;

                    case PhoneHmiConstants.TAB_ID_KEYPAD_EPF:
                        tabTitle = PhoneUtilities.getResourceString(getContext(),
                                PhoneStringConstants.TabHeading.KEYPAD_EPF);
                        break;

                    case PhoneHmiConstants.TAB_ID_FAVORITES_EPF:
                        tabTitle = PhoneUtilities.getResourceString(getContext(),
                                PhoneStringConstants.TabHeading.FAVORITES_EPF);
                        break;

                    case PhoneHmiConstants.TAB_ID_CALL_EPF:
                        tabTitle = PhoneUtilities.getResourceString(getContext(),
                                PhoneStringConstants.TabHeading.CALL_EPF);
                        break;

                    default:
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "index is not valid");
                        sLogUtility.warn(PhoneHmiLogIds.INVALID_SWITCH_CASE,
                                "PhoneFragment updateLanguageChanges",
                                "index is not valid");
                        break;
                }

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "tab title:" + tabTitle);
                sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMENT_TAB_TITLE_VALUE,
                        "tab title" + tabTitle);
                if (!TextUtils.isEmpty(tabTitle)) {
                    mMultiPagerFragment.setTabTitleAt(index, tabTitle);
                }
            }
            mMultiPagerFragment.updateViewPager();

            // Fix for displaying call screen while changing language
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "LCEPF_mIsCallTabActiveEpf"
                        + mIsCallTabActiveEpf);
                sLogUtility.info(PhoneHmiLogIds.IS_CALL_TAB_ACTIVE_EPF, mIsCallTabActiveEpf);
                if (!mIsCallTabActiveEpf) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Hide call tab during language change"
                            + mIsCallTabActiveEpf);
                    sLogUtility.info(PhoneHmiLogIds.HIDE_CALL_TAB_LANG_CHANGE);
                    mMultiPagerFragment.hideTab(PhoneHmiConstants.TAB_ID_CALL_EPF, true);
                    mCallDetailsFragment.hideCallLayout(mIsCallTabActiveEpf);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call screen is showing");
                    sLogUtility.warn(PhoneHmiLogIds.CALL_SCREEN_SHOWING);
                }
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mMultiPagerFragment is null or view not added");
            sLogUtility.warn(PhoneHmiLogIds.PF_ULCE_MMULTI_PAGER_FRGMNT_NULL_OR_VIEW_NOT_ADDED);
        }
    }

    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    @Override
    public void notifyPackageNameOnTopActivityChanged(String packageName) {
        TraceLog.entryLog();
        if (packageName != null) {
            sLogUtility.info(PhoneHmiLogIds.PH_PF_ON_NFY_TP_ACT_CH_PKG_NAME, packageName);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "notifyPackageNameOnTopActivityChanged: " + packageName);
            //If phone module is not active, tune knob is unsubscribed.
            if (!packageName.equals(PhoneHmiConstants.PHONE_PACKAGE)) {
                //CACDF-76096,Method to notify when phone screen is hidden.
                sLogUtility.info(PhoneHmiLogIds.PH_PF_ON_NFY_TP_ACT_CH_ON_PHONE_SCREEN_HIDDEN);
                mPhoneFragmentPresenter.onPhoneScreenHidden();
                mDeviceDetailsPresenter.registerForTuneKnobEvents(false);
            }
            if (!packageName.equals(PhoneHmiConstants.LAUNCHER_PACKAGE)) {
                //CACDF-76096,Method to notify when phone screen is hidden.
                FragmentVisibilityChecker.getInstance(mContext).clearAllMaps();
            }
            // Need to update statusbar regarding current top activity
            if (mContext != null) {
                StatusBarManager statusBarMngr = StatusBarManager.getInstance(mContext.getApplicationContext());
                statusBarMngr.setTopActivityPackage(packageName);
                //CACDF-146034 : Fix for statusbar display on topactivity change
                statusBarMngr.setStatusBarVisibility();
                if (mPhoneFragmentPresenter != null && mPhoneFragmentPresenter.getIsModuleSwitch()) {
                    sLogUtility.info(PhoneHmiLogIds.PH_PF_ON_NFY_TP_ACT_CH_FAKEHIGHLIGHT_ALREADY_SETS);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Fakehighlight_Sets_Already");
                    if (mPhoneMenuBarSupport != null
                            && mPhoneFragmentPresenter.getHighlightedModulePackageName() != null) {
                        //Remove fakehighlight if package is other than Phone and Camera
                        if (!PACKAGES_TO_NOT_REMOVE_FAKE_HGHLT.contains(packageName)) {
                            String highlightedPackage = mPhoneFragmentPresenter.getHighlightedModulePackageName();
                            mPhoneMenuBarSupport.setOrRemoveMenuBarHighlight(highlightedPackage, false);
                            //FRCR-1073:  Reset APP menubar highlight variables
                            boolean isAppMenuHighlighted = mPhoneFragmentPresenter.isAppMenuHighlighted();
                            if (isAppMenuHighlighted) {
                                mPhoneFragmentPresenter.resetAppMenuHighlightFlags();
                            }
                            /*Fix for CACDF-84687 & CACDF-83690 Start*/
                            mPhoneFragmentPresenter.setIsModuleSwitch(false);
                            mPhoneFragmentPresenter.setMenuBarHighlightPackage(null);
                            if (getActivity() != null && getActivity().getPackageName() != null) {
                                mPhoneFragmentPresenter.setHighlightedModulePackageName(getActivity().getPackageName());
                            }
                            /*Fix for CACDF-84687 & CACDF-83690 End*/
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "notifyPackageNameOnTopActivityChanged "
                                            + "PackageName_NonPhoneModule_AfterFakeHighlight: " + packageName);
                        } else {
                            if (getActivity() != null && getActivity().getPackageName() != null) {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "notifyPackageNameOnTopActivityChanged : " + packageName
                                                + "PhonePackage_AfterFakeHighlight: " + getActivity().getPackageName());
                            }
                        }
                    } else {
                        sLogUtility.info(PhoneHmiLogIds.PH_PF_ON_NFY_TP_ACT_CH_PKG_NAME_OR_LAST_PACKAGE_NAME_NULL);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "PhoneFragment PackageName or context is Null");
                    }
                } else {
                    sLogUtility.info(PhoneHmiLogIds.PH_PF_ON_NFY_TP_ACT_CH_FAKEHIGHLIGHT_NOT_SETS_YET);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Fakehighlight_NotSets_Yet");
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PhoneFragment context is Null");
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.PH_PF_TAC_PACKAGE_NAME_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PhoneFragment PackageName is Null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether intent received is for pairing or device manager.
     * @param intent : instance of Intent.
     * @return boolean : returns true if intent received is for pairing or device manager screen.
     */
    public boolean checkIntentForPairingOrDeviceManager(Intent intent) {
        TraceLog.entryLog();
        boolean startPairing = false;
        Bundle bundle = null;
        if (intent != null) {
            if (intent.hasExtra(PhoneHmiConstants.EXTRA_WIDGET)) {
                bundle = intent.getBundleExtra(PhoneHmiConstants.EXTRA_WIDGET);
                if (bundle != null && bundle.containsKey(PhoneHmiConstants.KEY_SCREEN_ID)) {
                    int screenId  = bundle.getInt(PhoneHmiConstants.KEY_SCREEN_ID);
                    sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMENT_CHECK_INTENT_SCREEN_ID, screenId);
                    if (screenId == PhoneHmiConstants.SCREEN_ID_DISCOVERY_PAGE) {
                        startPairing = true;
                    }
                }
            } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_MEDIA)
                    || intent.hasExtra(PhoneHmiConstants.EXTRA_VEHICLE)
                    || intent.hasExtra(PhoneHmiConstants.EXTRA_PHONE_SERVICE)
                    || intent.hasExtra(PhoneHmiConstants.EXTRA_NO_PROJECTION_DEVICE)
                    || intent.hasExtra(PhoneHmiConstants.EXTRA_PHONE_SERVICE_PU0540_VR_POPUP)) {
                // CACSS-13190(EXTRA_NO_PROJECTION_DEVICE) : If user tap 'OK' from PU1274 popup, then DM
                // screen should show if the device has capability otherwise pairing screen will show.

                // if user press BT icon in Media or Device manager option in vehicle settings,
                // user should be taken to device manager screen.
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Show Device manager screen");
                sLogUtility.info(PhoneHmiLogIds.PHONE_ACTIVITY_SHOW_DEVICE_MANAGER_SCREEN);
                startPairing = true;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Not Device manager or pairing screen");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PH_PF_CHECK_WIDGET_INTENT_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.PH_PHONE_MAIN_ACTIVITY_CHECK_WIDGET_PAIRING, startPairing);
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "startPairing" + startPairing);
        return startPairing;
    }

    /**
     * @brief Method to notify any change in vehicle power state
     * @param powerState : represents the newly changed power state
     */
    @Override
    public void onPowerStatusChanged(int powerState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneFragment onPowerStatusChanged : " + powerState);
        sLogUtility.info(PhoneHmiLogIds.PH_PF_PWR_STATE_CHANGED, powerState);
        if (powerState == PhoneHmiConstants.VehiclePowerStatus.ON_APP_STOP) {
            PhoneHMIManager.getInstance(mContext).resetOnAppStop();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify DeviceManager foreground status
     * @param status : true if Device Manager in foreground else false
     */
    @Override
    public void notifyDmInForegroundStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PF_DM_Foreground_Status: " + status + " mIsCallTabActiveEpf: " + mIsCallTabActiveEpf);
        sLogUtility.info(PhoneHmiLogIds.PH_PF_DM_FOREGROUND_STATUS,
                "status: " + status + " IsCallTabActiveEpf: " + mIsCallTabActiveEpf);
        /*Display caller image when call is active and DeviceDetailsFragment gets destroyed for 8.4' variant.
        Remove caller image when DeviceDetailsFragment is created for 8.4' variants.
        These conditions are added for 8.4' only due to some timing issue observed.*/
        if (!status && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                && PhoneMainActivity.getInstance().isPhoneScreenShowing() && mIsCallTabActiveEpf) {
            mCallDetailsFragment.onPageSelected();
        } else if (status && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                && PhoneMainActivity.getInstance().isPhoneScreenShowing()) {
            mCallback.removeBackgroundImage();
        } else {
            //Do Nothing
        }
        TraceLog.exitLog();
    }
}