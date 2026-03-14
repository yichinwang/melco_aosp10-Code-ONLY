/**
 * @file      PhoneRecentWidgetFragment.java
 * @brief     Phone Recent widget Fragment extending MeaaFragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone;

import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;

import android.os.Bundle;

import android.os.Handler;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.common.FragmentVisibilityChecker;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.presentation.PhoneHMIManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.CallBackgroundActiveListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.CarPlayRecentWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.CarPlayWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DefaultWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ICallDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneBookView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneWidgetHeaderItemClickListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProfileDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IRecentWidgetStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.MultiCallWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.RecentWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.SingleCallWidgetFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

/**
 * @brief Phone Recent widget Fragment class extending MeaaFragment
 */
public class PhoneRecentWidgetFragment extends MeaaFragment implements IDeviceDetailsView,
        IProfileDetailsView, IPhoneWidgetHeaderItemClickListener,
        ICallDetailsView, IPhoneView, IPhoneBookView, CallBackgroundActiveListener,
        View.OnClickListener, IWidgetLoadingScreenObserver, IRecentWidgetStatusListener, IWidgetCallShowObserver  {

    /**
     * Tags for child fragments.
     */
    private static final String TAG_DEFAULT_FRAGMENT = "TAG_DEFAULT_FRAGMENT";
    private static final String TAG_RECENT_FRAGMENT = "TAG_RECENT_FRAGMENT";
    private static final String TAG_SINGLE_CALL_FRAGMENT = "TAG_SINGLE_CALL_FRAGMENT";
    private static final String TAG_MULTI_CALL_FRAGMENT = "TAG_MULTI_CALL_FRAGMENT";
    private static final String TAG_CARPLAY_FRAGMENT = "TAG_CARPLAY_FRAGMENT";
    private static final String TAG_CARPLAY_RECENT_FRAGMENT = "TAG_CARPLAY_RECENT_FRAGMENT";

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * SingleCallFragment instance to show single call details
     */
    private SingleCallWidgetFragment mSingleCallFragment;

    /**
     * MultiCallWidgetFragment instance to show multi call details
     */
    private MultiCallWidgetFragment mMultiCallWidgetFragment;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Instance of FragmentVisibilityChecker.
     */
    private FragmentVisibilityChecker mFragmentVisibilityChecker;

    /**
     * Instance of DefaultWidgetFragment.
     */
    private DefaultWidgetFragment mDefaultWidgetFragment;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Header of Phone widget
     */
    private LinearLayout mHeader;

    /**
     * Imageview to set battery strength in Recent Widget header
     */
    private ImageView mImageViewBatteryStrength;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * variable used to store the status of contacts download
     */
    private boolean mDownloadComplete = false;

    /**
     * Textview instance to show loading.
     */
    private TextView mTextViewLoading;

    /**
     * variable used to store Loading start time
     */
    private long mLoadingTimerStart = PhoneHmiConstants.ZERO_MILLI_SECONDS;

    /**
     * List to store the Call details
     */
    private List<CallData> mCallDataList;

    /**
     * Caller image background for widget.
     */
    private ImageView mWidgetSingleCallerImage;
    private ImageView mWidgetMultiActiveCallBackground;
    private ImageView mWidgetMultiHoldCallBackground;
    private LinearLayout mWidgetMultiCallBackground;
    private TextView mTextViewWidgetHeader;
    private FrameLayout mFrameLayoutContent;
    private FrameLayout mFrameLayoutLoading;
    private RelativeLayout mWidgetParentBackground;

    /**
     * Presenter instance of IPhoneBookPresenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Presenter instance of IPhoneBookPresenter
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * Time handler for call termination
     */
    private Handler mCallTerminateTimeHandler;

    /**
     * Runnable instance to implement the call termination time using handler
     */
    private Runnable mRunnable;

    /**
     * variable used to store the status of call end screen timer
     */
    private boolean mIsEndCallTimerRunning = false;

    /**
     * Device address.
     */
    private String mActiveDeviceId;

    /**
     * Instance of PhoneHMIManager.
     */
    private PhoneHMIManager mPhoneHmiManager;
    /**
     * Variable used to denote the initialization pending status
     */
    private boolean mISviewInitializationPending = false;
    /**
     * Variable to store status of earlyAppStarted.
     */
    private boolean mIsAppEarlyStarted = false;

    /**
     * Variable used check whether favorite widget showing in current page or not
     */
    private boolean mIsFavWidgetShown;

    /**
     * Variable used check whether recent widget showing in current page or not
     */
    private boolean mIsRecentWidgetShown = false;

    /**
     * Variable to store width of view.
     */
    private int mParentWidth;

    /**
     * Variable to store height of view.
     */
    private int mParentHeight;

    /**
     * Variable to store old layout height of view.
     */
    private int mOldLayoutHeight = PhoneConstants.DEFAULT_INITIALIZE_VALUE;

    /**
     * Variable to store old layout width of view.
     */
    private int mOldLayoutWidth = PhoneConstants.DEFAULT_INITIALIZE_VALUE;

    /**
     * Variable used check whether call widget showing in current page or not.
     */
    private boolean mIsCallWidgetShown;

    /**
     * Variable for store TBM call status.
     */
    private int mECallIsInProgress = DeviceConstants.EPhoneCallStatus.TERMINATED;

    /**
     * Instance of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener;

    /**
     * Instance of View
     */
    private View mParentView;

    /**
     * Variable used to store the instance of WidgetCallShowManager.
     */
    private WidgetCallShowManager mWidgetCallShowManager;

    /**
     * Variable used to store the unique widgetId for identification.
     */
    private String mWidgetId;

    /**
     * Variable used to store the size of Widget.
     */
    private Float mWidgetsize = 0.F;

    /**
     * Variable used to store the call showing decision in Widget.
     */
    private boolean mCallShow = false;

    /**
     * Instance of OnGlobalLayoutListener to observe the size change of the widget.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mWidgetSizeChangeListener;

    /**
     * Instance of Handler used to update the UI.
     */
    private Handler mUiUpdatingHandler;

    /**
     * Variable used to store the widgets in current visible page has same size or not .
     */
    private boolean mIsWidgetHasUniqueSize;

    /**
     * Boolean represents the registration of Widget need to be take place or not .
     */
    private boolean mIsNeedToRegister = true;

    /**
     * Variable used to identify whether fragment is visible or not.
     */
    private boolean mIsFragmentVisibleToUser = false;

    /**
     * PBAP connection status
     */
    private int mPbapStatus = PhoneHmiConstants.INVALID_VALUE;

    /**
     * Used for display enabled text.
     */
    private Float mEnableText;

    /**
     * Used for display disabled text.
     */
    private Float mDisableText;

    /**
     * Runnable to redraw UI if call is available
     */
    private Runnable mUpdateRunnable = () -> {
        //CACDF-142428: Fix to avoid accessing old fragment objects and causing FATAL exceptions
        if (isVisible()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Recent-Widget fragment is visible " + mWidgetId);
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_UPDATE_UI_VISIBLE, mWidgetId);
            initializeDefaultDetails();
            if (getUserVisibleHint()) {
                // CACDF-46923- When screen comes back to view, if single or multi call widgets are displaying,
                // need to hide call info on status bar
                if ((mSingleCallFragment != null && mSingleCallFragment.getUserVisibleHint())
                        || (mMultiCallWidgetFragment != null && mMultiCallWidgetFragment.getUserVisibleHint())) {
                    mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_AVWCL_CALL_WIDGET_IS_VISIBLE);
                    mIsCallWidgetShown = true;
                } else {
                    //Do nothing
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PRWF_SET_USER_VISIBLE_WIDGET_IS_NOT_VISIBLE);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Recent-Widget fragment is not visible " + mWidgetId);
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_UPDATE_UI_NOT_VISIBLE,
                    mWidgetId);
        }
        mFragmentVisibilityChecker.updateStatusBarInfo();
    };

    /**
     *  Default constructor
     */
    public PhoneRecentWidgetFragment() {
        // Required empty public constructor
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                PhoneRecentWidgetFragment.class.getSimpleName());
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        //generating unique id for the identification.
        mWidgetId = UUID.randomUUID().toString().trim().toUpperCase(Locale.ENGLISH);
        mWidgetCallShowManager = WidgetCallShowManager.getInstance();
        mUiUpdatingHandler = new Handler();
        mFragmentVisibilityChecker = FragmentVisibilityChecker.getInstance(getContext());
    }

    /**
     * @brief Method to identify fragment onAttach life-cycle
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Fragment onAttach " + mWidgetId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_LIFE_CYCLE_WIDGET_ON_ATTACH,
                mWidgetId);
    }

    /**
     * @brief Overridden method to handle fragment create event
     * @param savedInstance : Bundle instance
     */
    @Override
    public void onCreate(Bundle savedInstance) {
        TraceLog.entryLog();

        mFragmentLog.logOnCreate();
        super.onCreate(savedInstance);
        mPhoneHmiManager = PhoneHMIManager.getInstance(getApplicationContext());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mIsAppEarlyStarted " + mIsAppEarlyStarted);
        if (mPhoneHmiManager != null) {
            mIsAppEarlyStarted = mPhoneHmiManager.isAppEarlyStarted();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsAppEarlyStarted in onStart "
                    + mIsAppEarlyStarted);
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_APP_EARLY_STARTED_ON_START,
                    mIsAppEarlyStarted);
        }
        if (mIsAppEarlyStarted) {
            initializeOnCreate();
            mISviewInitializationPending = false;
        } else {
            mISviewInitializationPending = true;
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden method called when the Fragment stop.
     */
    @Override
    public void onStop() {
        super.onStop();
        mFragmentLog.logOnStop();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_LIFE_CYCLE_WIDGET_ON_STOP,
                mWidgetId);
        if (mPhoneHmiManager != null) {
            mPhoneHmiManager.unRegister(this);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mPhoneHMIManager unregistered in recent widget");
        }
    }

    /**
     * @brief Method to identify fragment onDetach life-cycle
     */
    @Override
    public void onDetach() {
        super.onDetach();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Fragment onDetach " + mWidgetId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_LIFE_CYCLE_WIDGET_ON_DE_ATTACH,
                mWidgetId);
    }

    /**
     * @brief This is an overridden method called when the Fragment start.
     */
    @Override
    public void onStart() {
        super.onStart();
        mFragmentLog.logOnStart();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_LIFE_CYCLE_WIDGET_ON_START,
                mWidgetId);
        if (mPhoneHmiManager != null) {
            mPhoneHmiManager.register(this);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mPhoneHMIManager registered in recent widget");
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_HMI_MANAGER_INSTANCE_NULL);
        }
    }

    /**
     * @brief Method to initialize fragment onDetach event
     */
    private void initializeOnCreate() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZE_ON_CREATE_ENTRY);
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        //CACDF-129827 : observed null pointer exception fix for getActivity.
        if (getActivity() != null) {
            if (getApplicationContext() != null) {
                mRecentsPresenter = RecentsPresenter.getInstance(getApplicationContext());
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INIT_ONCREATE_CONTEXT_NULL);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INIT_GET_ACTIVITY_CONTEXT_NULL);
        }
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();

        mActiveDeviceId = mDeviceDetailsPresenter.getActivePhone();
        int pbapStatus = getPbapStatus(mActiveDeviceId);
        mPbapStatus = (pbapStatus != PhoneHmiConstants.INVALID_VALUE) ? pbapStatus : mPbapStatus;
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INIT_ONCREATE_PBAP_STATUS, mPbapStatus);
        if (getApplicationContext() != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone Recent widget initialize");
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZE);
            mPhoneFragmentPresenter.initialize(getApplicationContext());
            // Initialize the PopupService
            PopupServicePresenter.getInstance(getApplicationContext());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle fragment destroy event
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        mFragmentLog.logOnDestroy();
        super.onDestroy();
        //informing WidegtCallShowingManager class about RecentWidget fragment insatnce not longer exist.
        mWidgetCallShowManager.onDestroy(mWidgetId);
        if (!mCallShow && mCallDetailsPresenter != null) {
            int callCount = getCallCount(mCallDetailsPresenter.getCurrentCalls());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount:" + callCount);
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_ON_DESTROY_CALL_COUNT, callCount);
            if (callCount > PhoneHmiConstants.CALL_COUNT_EMPTY) {
                mFragmentVisibilityChecker.updateStatusBarInfo();
            } else {
                mFragmentVisibilityChecker.updateStatusBarInfo();
            }
        } else {
            mFragmentVisibilityChecker.updateStatusBarInfo();
        }
        mPhoneBookPresenter = null;
        mDeviceDetailsPresenter = null;
        mPhoneFragmentPresenter = null;
        mCallDetailsPresenter = null;
        mActiveDeviceId = null;
        mSingleCallFragment = null;
        mMultiCallWidgetFragment = null;
        mFragmentLog = null;
        TraceLog.exitLog();
    }

    /**
     * @brief : Overridden method to handle fragment destroyview event
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        mFragmentLog.logOnDestroyView();
        super.onDestroyView();
        if (mUiUpdatingHandler != null) {
            mUiUpdatingHandler.removeCallbacks(mUpdateRunnable);
            mUiUpdatingHandler = null;
        }
        if (mCallDetailsPresenter != null) {
            mCallDetailsPresenter.removeView(this);
        }
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.removeProfileDeviceView(this);
            mDeviceDetailsPresenter.removeView(this);
        }
        if (mPhoneBookPresenter != null) {
            mPhoneBookPresenter.removeView(this);
        }
        if (mRecentsPresenter != null) {
            mRecentsPresenter.removeWidgetRecentsListener(this);
        }
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.removeView(this);
        }
        if (mSingleCallFragment != null) {
            mSingleCallFragment.setmCallBackgroundActiveListener(null);
        }
        if (mMultiCallWidgetFragment != null) {
            mMultiCallWidgetFragment.setmCallBackgroundActiveListener(null);
        }
        if (getView() != null && mGlobalLayoutListener != null) {
            getView().getViewTreeObserver().removeOnGlobalLayoutListener(mGlobalLayoutListener);
            mGlobalLayoutListener = null;
        }
        if (mCallTerminateTimeHandler != null && mRunnable != null) {
            mCallTerminateTimeHandler.removeCallbacks(mRunnable);
            mCallTerminateTimeHandler = null;
            mRunnable = null;
        }

        Fragment fragment = getChildFragmentManager().findFragmentById(R.id.frame_layout_widget_content_parent);
        if (fragment != null) {
            getChildFragmentManager().beginTransaction().remove(fragment)
                    .commitAllowingStateLoss();
        }
        if (mDefaultWidgetFragment != null) {
            mDefaultWidgetFragment = null;
        }
        mParentView = null;
        mFrameLayoutContent = null;
        mFrameLayoutLoading = null;
        mHeader = null;
        mImageViewBatteryStrength = null;
        mTextViewLoading = null;
        mTextViewWidgetHeader = null;
        mWidgetMultiActiveCallBackground = null;
        mWidgetMultiCallBackground = null;
        mWidgetMultiHoldCallBackground = null;
        mWidgetSingleCallerImage = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle fragment resume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        mFragmentLog.logOnResume();
        super.onResume();
        boolean userVisibleHint = getUserVisibleHint();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "on resume triggered : " + mWidgetId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PRWF onresume hashcode : "
                + PhoneRecentWidgetFragment.this.hashCode() + "userVisibleHint : " + userVisibleHint
                + " isFragmentVisibleToUser : " + mIsFragmentVisibleToUser);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ON_RESUME_USER_VISIBILE_HINT, getUserVisibleHint());
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ON_RESUME_IS_FRAG_VISIBLE_TO_USER,
                mIsFragmentVisibleToUser);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ON_RESUME_HASHCODE,
                PhoneRecentWidgetFragment.this.hashCode());
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_LIFE_CYCLE_WIDGET_ON_RESUME,
                mWidgetId);
        mFragmentVisibilityChecker.setContext(getContext());
        mFragmentVisibilityChecker.updateRecentOnresume(PhoneRecentWidgetFragment.this.hashCode(), true);
        mFragmentVisibilityChecker.updateRecentFragmentVisibility(PhoneRecentWidgetFragment.this.hashCode(),
                userVisibleHint);
        //find  widgets in the same page has same size or not.For 7",8.4,10.25
        //widgets under same page have same size.
        mIsWidgetHasUniqueSize = PhoneUtilities.isWidgetHasUniqueSize(getContext());
        View recentWidgetView = getView();
        if (recentWidgetView != null) {
            //register the widget in WidgetCallShowManager classs
            registerWidget(recentWidgetView);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Recent widget view is null");
            mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_VIEW_NULL);
        }
        if (mPhoneHmiManager == null) {
            mPhoneHmiManager = PhoneHMIManager.getInstance(getApplicationContext());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneHMIManager is not null in OnResume");
        }
        mIsAppEarlyStarted = mPhoneHmiManager.getEarlyAppStatusFromVehicle();
        if (mIsAppEarlyStarted) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mIsAppEarlyStarted in onResume " + mIsAppEarlyStarted);
            if (mISviewInitializationPending) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mISviewInitializationPending in onResume " + mISviewInitializationPending);
                mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZATION_PENDING_ONRESUME);
                initializeView();
            } else {
                initializeOnResume();
            }
        } else {
            showLoadingEarlyBind();
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Loading screen showing onresume !!!!");
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_SHOW_LOADING_ONRESUME);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize view
     */
    private void initializeView() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZE_VIEW_ENTRY);
        mISviewInitializationPending = false;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mISviewInitializationPending in recent widget initializeView "
                        + mISviewInitializationPending);
        initializeOnCreate();
        initializeOnCreateView();
        initializeOnResume();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize OnResume
     */
    private void initializeOnResume() {
        TraceLog.entryLog();
        boolean userVisibleHint = getUserVisibleHint();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ON_RESUME_USER_VISIBILITY, userVisibleHint);
        if (mDeviceDetailsPresenter != null) {
            String activeDevice = mDeviceDetailsPresenter.getActivePhone();
            mPbapStatus = getPbapStatus(activeDevice);
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ON_RESUME_PBAP_STATUS, mPbapStatus);
        }
        initializeDefaultDetails();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize default details
     */
    private void initializeDefaultDetails() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZE_DEFAULT_DETAILS);
        if (mIsAppEarlyStarted) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mIsAppEarlyStarted in initialize recentdefaultdetails " + mIsAppEarlyStarted);
            if (mISviewInitializationPending) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mISviewInitializationPending in defaultdetails " + mISviewInitializationPending);
                initializeView();
                mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_PENDING_INITIALIZATION);
            } else {
                setDefaultDetails();
            }
        } else {
            showLoadingEarlyBind();
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_EARLY_APP_STATUS, mIsAppEarlyStarted);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle fragment Pause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mFragmentLog.logOnPause();
        unsubscribeWidgetCallShowingManager();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unsubscription through onPause : " + mWidgetId);
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_UNSUBSCRIPTION_VIA_ONPAUSE, mWidgetId
                + " isFragmentVisibleToUser : " + mIsFragmentVisibleToUser);
        if (mIsAppEarlyStarted) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PRWF onPause hashcode : "
                    + PhoneRecentWidgetFragment.this.hashCode() + "userVisibleHint : " + getUserVisibleHint());
            mFragmentVisibilityChecker.updateRecentFragmentVisibility(PhoneRecentWidgetFragment.this.hashCode(),
                    getUserVisibleHint());
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ON_PAUSE_USER_VISIBILE_HINT, getUserVisibleHint());
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ON_PAUSE_HASHCODE,
                    PhoneRecentWidgetFragment.this.hashCode());
            mFragmentVisibilityChecker.updateRecentOnresume(PhoneRecentWidgetFragment.this.hashCode(), false);
            // CACDF-56021 : Fix for display of Call timer on status bar if the widget is
            // removed during an active call
            if (mPhoneBookPresenter != null) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ONPAUSE_PBP_NULL);
            }
            mIsCallWidgetShown = false;
            mLogUtility.info(PhoneHmiLogIds.PRWF_ONPAUSE_CALL_WIDGET_SHOWN_STATUS, mIsCallWidgetShown);
            if (mDeviceDetailsPresenter != null && mDeviceDetailsPresenter.isAnyProjectionActive()) {
                sendIsCallActiveBroadcastToProjection(getContext(), false);
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_APP_STATUS_ON_PAUSE,
                    mIsAppEarlyStarted);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to get current value of the user-visible hint on this fragment.
     * @param isVisibleToUser : visibility to user
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "recent isVisibleToUser : " + isVisibleToUser + " " + mWidgetId);
        mIsFragmentVisibleToUser = isVisibleToUser;
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_USER_VISIBILITY, isVisibleToUser);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " isVisibleToUser : " + isVisibleToUser);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setUserVisibleHint hashcode : "
                + PhoneRecentWidgetFragment.this.hashCode() + "isVisibleToUser : " + isVisibleToUser);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_SET_VISIBILE_HINT, isVisibleToUser);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_SET_VISIBILE_HINT_HASHCODE,
                PhoneRecentWidgetFragment.this.hashCode());
        mFragmentVisibilityChecker.setContext(getContext());
        mFragmentVisibilityChecker.updateRecentFragmentVisibility(PhoneRecentWidgetFragment.this.hashCode(),
                isVisibleToUser);
        mIsCallWidgetShown = false;
        if (isVisibleToUser) {
            widgetVisibileToUser();
        } else {
            widgetNotVisibileToUser();
            mLogUtility.info(PhoneHmiLogIds.PRWF_SET_USER_VISIBLE_WIDGET_IS_NOT_VISIBLE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Widget not visible to user");
        }
        if (mIsAppEarlyStarted) {
            if (isVisibleToUser) {
                // CACDF-46923- When screen comes back to view, if single or multi call widgets are displaying,
                // need to hide call info on status bar
                if ((mSingleCallFragment != null && mSingleCallFragment.getUserVisibleHint())
                        || (mMultiCallWidgetFragment != null && mMultiCallWidgetFragment.getUserVisibleHint())) {
                    mIsCallWidgetShown = true;
                    mFragmentVisibilityChecker.updateStatusBarInfo();
                } else {
                    mFragmentVisibilityChecker.updateStatusBarInfo();
                }
            } else {
                mFragmentVisibilityChecker.updateStatusBarInfo();
            }
            mLogUtility.info(PhoneHmiLogIds.PRWF_SETUSERVISIBLE_CALL_WIDGET_SHOWN_STATUS, mIsCallWidgetShown);

            super.setUserVisibleHint(isVisibleToUser);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsAppEarlyStarted:" + mIsAppEarlyStarted);
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_APP_STATUS_IN_SET_USER_VISIBILITY,
                    mIsAppEarlyStarted);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when fragment view is created.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mParentView = inflater.inflate(R.layout.fragment_phone_widget, container, false);
        mWidgetParentBackground = mParentView.findViewById(R.id.relative_layout_phone_widget_parent);
        mFrameLayoutContent = mParentView.findViewById(R.id.frame_layout_widget_content_parent);
        mFrameLayoutLoading = mParentView.findViewById(R.id.frame_layout_widget_loading_parent);
        mWidgetSingleCallerImage = mParentView.findViewById(R.id.image_view_background_call_single_widget);
        mWidgetMultiActiveCallBackground = mParentView.findViewById(R.id.image_view_background_widget_call_active);
        mWidgetMultiHoldCallBackground = mParentView.findViewById(R.id.image_view_background_widget_call_hold);
        mWidgetMultiCallBackground = mParentView.findViewById(R.id.linear_layout_bg_widget_multi_call);
        mHeader = mParentView.findViewById(R.id.frame_layout_widget_header_parent);
        mTextViewLoading = mParentView.findViewById(R.id.text_widget_loading);
        mTextViewWidgetHeader = mParentView.findViewById(R.id.text_widget_header);
        mDisableText = PhoneUtilities.getFloatFromId(getContext(), R.dimen.device_setting_text_disable_alpha_value);
        mEnableText = PhoneUtilities.getFloatFromId(getContext(), R.dimen.device_setting_text_enable_alpha_value);
        //CACDF-137478 : Text color not updating fix
        updateWidgetTitleColor();
        //CACDF-156926: Fix for Widget displayed black colour
        updateWidgetBackground();

        mImageViewBatteryStrength = mParentView.findViewById(R.id.widget_header_battery_strength);

        //CACDF-140804: To avoid null pointer exception
        if (mTextViewWidgetHeader != null) {
            mTextViewWidgetHeader.setOnClickListener(this);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PRWF_TEXTVIEW_INSTANCE_NULL);
        }

        if (mIsAppEarlyStarted) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mIsAppEarlyStarted in onResume " + mIsAppEarlyStarted);
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_APP_STATUS_ON_CREATE_VIEW, mIsAppEarlyStarted);
            if (mISviewInitializationPending) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mISviewInitializationPending in onResume " + mISviewInitializationPending);
                mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZATION_PENDING_CREATE_VIEW,
                        mISviewInitializationPending);
                initializeOnCreate();
                initializeOnCreateView();
                mISviewInitializationPending = false;
            } else {
                initializeOnCreateView();
            }
        } else {
            showLoadingEarlyBind();
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_SHOW_LOADING_ON_CREATE_VIEW);
        }

        TraceLog.exitLog();
        return mParentView;
    }

    /**
     * @brief Method to initialize OnCreateView
     */
    private void initializeOnCreateView() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZE_ON_CREATE_VIEW_ENTRY);
        mCallDetailsPresenter.addView(this);
        mDeviceDetailsPresenter.addView(this);
        mPhoneBookPresenter.addView(this);
        if (mRecentsPresenter != null) {
            mRecentsPresenter.addWidgetRecentsViewListener(this);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_CREATE_VIEW_RECNT_PRSNTR_NULL);
        }
        mPhoneFragmentPresenter.addView(this);
        mDeviceDetailsPresenter.addProfileDeviceView(this);

        mECallIsInProgress = mDeviceDetailsPresenter.getECallStatus();
        handleWidgetHeader(mECallIsInProgress);
        boolean phoneServiceStatus = PhoneServiceInterface.getPhoneServiceConnected();
        boolean deviceManagerServiceStatus = DeviceServiceInterface.getDeviceServiceConnected();

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "phoneServiceStatus :" + phoneServiceStatus
                        + " deviceManagerServiceStatus : " + deviceManagerServiceStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_CREATE_VIEW_PHONE_SERVICE_STATUS,
                phoneServiceStatus,
                "phoneServiceStatus :" + phoneServiceStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_CREATE_VIEW_DEVM_SERVICE_STATUS,
                deviceManagerServiceStatus,
                "deviceManagerServiceStatus :" + deviceManagerServiceStatus);

        //For getting the width and height of parent view and to check the height difference to call reload
        mGlobalLayoutListener  = () -> {
            if (mParentView != null) {
                //CACDF-137478 : Text color not updating fix
                updateWidgetTitleColor();
                //CACDF-156926: Fix for Widget displayed black colour
                updateWidgetBackground();

                int height = mParentView.getHeight();
                int width = mParentView.getWidth();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PRWF Width="
                        + width + ",Height=" + height + ",OldWidth=" + mOldLayoutWidth
                        + ",OldHeight=" + mOldLayoutHeight);
                mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_RECENT_WIDGET_WIDTH_HEIGHT_INSIDE_LISTENER,
                        new Integer[]{width, height, mOldLayoutWidth, mOldLayoutHeight});
                // CACDF-93926 : Fix for wrong size management of widgets in 10.1P.
                // When switching back & forth between small & large widgets
                if (PhoneUtilities.isTenPointOnePortraitVariant(getContext())
                        && width == PhoneHmiConstants.WIDGET_MAX_WIDTH_PORTRAIT) {
                    if (mOldLayoutWidth != width) {
                        Fragment fragment = getChildFragmentManager()
                                .findFragmentById(R.id.frame_layout_widget_content_parent);
                        if (fragment instanceof RecentWidgetFragment) {
                            RecentWidgetFragment recentWidgetFragment = (RecentWidgetFragment) fragment;
                            if (recentWidgetFragment.isVisible()) {
                                recentWidgetFragment.refreshList();
                            }
                        } else if (fragment instanceof DefaultWidgetFragment) {
                            DefaultWidgetFragment defaultWidgetFragment = (DefaultWidgetFragment) fragment;
                            if (defaultWidgetFragment.isVisible()) {
                                defaultWidgetFragment.refreshViews();
                            }
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PRWF not recent/default fragment");
                            mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_RECENT_WIDGET_FRAGMENT_NOT_REC_PORTRAIT);
                        }
                    }
                } else {
                    //For getting the width and height of parent view and to check the height difference to call reload
                    if (Math.abs(mOldLayoutHeight - height) > PhoneHmiConstants.WIDGET_ONE_FOURTH_DIFFERENCE_VALUE) {
                        mOldLayoutHeight = height;
                        if (height > PhoneConstants.DEFAULT_INITIALIZE_VALUE
                                && width > PhoneConstants.DEFAULT_INITIALIZE_VALUE) {
                            mParentWidth = width;
                            mParentHeight = height;
                            reloadScreen();
                        }
                    } else if (PhoneUtilities.isTenPointOnePortraitVariant(getContext())) {
                        Fragment fragment = getChildFragmentManager()
                                .findFragmentById(R.id.frame_layout_widget_content_parent);
                        if (fragment instanceof DefaultWidgetFragment) {
                            DefaultWidgetFragment defaultWidgetFragment = (DefaultWidgetFragment) fragment;
                            if (defaultWidgetFragment.isVisible()) {
                                defaultWidgetFragment.refreshViews();
                            }
                        }
                    } else {
                        // Do nothing
                    }
                }
                mOldLayoutWidth = width;
            } else {
                mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_REC_WIDGET_PV_NULL);
            }
        };
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_RECENT_WIDGET_WIDTH, mParentWidth);
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_RECENT_WIDGET_HEIGHT, mParentHeight);
        if (mParentView != null) {
            mParentView.getViewTreeObserver().addOnGlobalLayoutListener(mGlobalLayoutListener);
        } else {
            mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_REC_GLL_NOT_ADDED);
        }
        if (phoneServiceStatus && deviceManagerServiceStatus) {
            initializeDefaultDetails();
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to retrieve parent height
     * @return int : parent height
     */
    public int getParentHeight() {
        return mParentHeight;
    }

    /**
     * @brief Method to retrieve parent width
     * @return int : parent width
     */
    public int getParentWidth() {
        return mParentWidth;
    }

    /**
     * @brief Function used to reload the screen if get the parent width and height
     */
    private void reloadScreen() {
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null) {
            List<CallData> callList = mCallDetailsPresenter.getCurrentCalls();
            if (callList != null && !callList.isEmpty() && mCallShow) {
                reloadCallScreen(callList);
            } else {
                if (getContext() != null && PhoneUtilities.isTenPointOneLVariant(getContext())) {
                    if (isCarPlayActive()) {
                        reloadCarPlayRecentWidgetScreen();
                    } else {
                        reloadRecentWidgetScreen();
                    }
                }
                mLogUtility.warn(PhoneHmiLogIds.PRWF_RS_CALL_LIST_EMPTY_OR_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, " mCallDetailsPresenter null");
        }
    }

    /**
     * @brief Function used to display the screen.
     */
    private void reloadRecentWidgetScreen() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ADD_RECENT_WIDGET_FRAGMENT_ENTRY);
        Fragment fragment = getChildFragmentManager()
                .findFragmentById(R.id.frame_layout_widget_content_parent);
        if (fragment instanceof RecentWidgetFragment && fragment.isVisible()) {
            RecentWidgetFragment recentWidgetFragment = (RecentWidgetFragment) fragment;
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "after setReorderingAllowed");
            fragmentTransaction.detach(recentWidgetFragment);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "before setReorderingAllowed");
            fragmentTransaction.setReorderingAllowed(false);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "after detach");
            fragmentTransaction.attach(recentWidgetFragment);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "after attach");
            fragmentTransaction.commitAllowingStateLoss();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "after commitAllowingStateLoss");
            fragmentTransaction.addToBackStack(TAG_RECENT_FRAGMENT);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "RecentWidgetFragment is not added in stage");
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_RELOAD_RECENT_WIDGET_NOT_ADDED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to display the screen based on the call data list.
     * @param callDataList : Contains the call detail list
     */
    private void reloadCallScreen(List<CallData> callDataList) {
        this.mCallDataList = new ArrayList<>(callDataList);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_LOAD_SCREEN_ENTRY);
        TraceLog.entryLog();
        if (callDataList != null && !callDataList.isEmpty()) {
            int callCount = getCallCount(callDataList);
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_HMI_PHONE_WIDGET_LOAD_SCREEN_CALL_COUNT, callCount);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount: " + callCount);
            if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE) {
                startCallTerminateTimer(callDataList);
                reloadSingleCallScreen();
                if (mSingleCallFragment != null) {
                    mSingleCallFragment.setCallData(callDataList);
                }
            } else if (callCount > PhoneHmiConstants.CALL_COUNT_SINGLE) {
                startMultiCallTerminateTimer(callDataList);
                reloadMultiCallScreen();
                if (mMultiCallWidgetFragment != null) {
                    mMultiCallWidgetFragment.setCallData(callDataList);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call count is less than zero");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_LOAD_SCREEN_CALL_DATA_LIST_IS_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList value is null or empty");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsEndCallTimerRunning:" + mIsEndCallTimerRunning);
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_IS_CALL_TERMINATE_TIMER_RUNNING,
                    mIsEndCallTimerRunning);
            if (!mIsEndCallTimerRunning) {
                initializeDefaultDetails();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to display the single call screen based on the call data list.
     */
    private void reloadSingleCallScreen() {
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Fav Begin - Detach/Attach SingleCallFragment");
            fragmentTransaction.setReorderingAllowed(false);
            fragmentTransaction.detach(mSingleCallFragment);
            fragmentTransaction.attach(mSingleCallFragment);
            fragmentTransaction.commitAllowingStateLoss();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Fav End - Detach/Attach SingleCallFragment");
            fragmentTransaction.addToBackStack(TAG_SINGLE_CALL_FRAGMENT);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "SingleCallFragment is not added in stage");
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_RELOAD_SINGLE_WIDGET_NOT_ADDED);
            if (mSingleCallFragment == null) {
                mSingleCallFragment = new SingleCallWidgetFragment();
                mSingleCallFragment.setmCallBackgroundActiveListener(this);
            }
            fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, mSingleCallFragment,
                    TAG_SINGLE_CALL_FRAGMENT)
                    .commitAllowingStateLoss();
            fragmentTransaction.addToBackStack(TAG_SINGLE_CALL_FRAGMENT);
        }
    }

    /**
     * @brief Function used to display the multi call screen based on the call data list.
     */
    private void reloadMultiCallScreen() {
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        if (mMultiCallWidgetFragment != null && mMultiCallWidgetFragment.getActiveStatus()) {
            if (mSingleCallFragment != null) {
                mSingleCallFragment.setActiveStatus(false);
            }
            fragmentTransaction.setReorderingAllowed(false);
            fragmentTransaction.detach(mMultiCallWidgetFragment);
            fragmentTransaction.attach(mMultiCallWidgetFragment);
            fragmentTransaction.commitAllowingStateLoss();
            fragmentTransaction.addToBackStack(TAG_MULTI_CALL_FRAGMENT);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "MultiCallFragment is not added in stage");
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_RELOAD_MULTI_WIDGET_NOT_ADDED);
            if (mMultiCallWidgetFragment == null) {
                mMultiCallWidgetFragment = new MultiCallWidgetFragment();
                mMultiCallWidgetFragment.setmCallBackgroundActiveListener(this);
            }
            fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, mMultiCallWidgetFragment,
                    TAG_MULTI_CALL_FRAGMENT)
                    .commitAllowingStateLoss();
            fragmentTransaction.addToBackStack(TAG_MULTI_CALL_FRAGMENT);
        }
    }

    /**
     * @brief Function to update widget title color.
     */
    private void updateWidgetTitleColor() {
        if (getActivity() != null) {
            if (mTextViewLoading != null && mTextViewWidgetHeader != null) {
                mTextViewLoading.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_widget_fg_text_color_1));

                mTextViewWidgetHeader.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_widget_title_fg_text_color_1));
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_NOT_INITIALIZED, "loading or mTextview");
            }
            if (mHeader != null) {
                mHeader.setBackground(PhoneUtilities.getDrawableResource(getActivity(),
                        PhoneDrawableConstants.WIDGET_TITLE_BG));
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_NOT_INITIALIZED, "mHeader view");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_GET_ACTIVITY_NULL);
        }
    }

    /**
     * @brief Function to update widget background color.
     */
    private void updateWidgetBackground() {
        if (getActivity() != null) {
            if (mWidgetParentBackground != null) {
                mWidgetParentBackground.setBackground(PhoneUtilities.getDrawableResource(getActivity(),
                        PhoneDrawableConstants.WIDGET_BG));
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_NOT_INITIALIZED, "mWidgetParentBackground view");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_GET_ACTIVITY_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "getActivity returned null");
        }
    }

    /**
     * @brief Method used to set the widget header.
     * @param isCallAvailable : status to check whether call is available or not
     */
    private void setWidgetHeader(boolean isCallAvailable) {
        TraceLog.entryLog();
        String headerText;
        List<DeviceData> connectedDevices = mDeviceDetailsPresenter
                .getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
        mActiveDeviceId = mDeviceDetailsPresenter.getActivePhone();
        DeviceData deviceData = mDeviceDetailsPresenter.getConnectedDeviceDetails(mActiveDeviceId);
        if (connectedDevices != null && !connectedDevices.isEmpty()) {
            //Battery status icon is shown only for 8.4 & 10.1L variant
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(getContext())) {
                if (deviceData != null && deviceData.getDeviceId() != null
                        && deviceData.getDeviceId().equals(mActiveDeviceId)) {
                    if (mImageViewBatteryStrength != null) {
                        mImageViewBatteryStrength.setVisibility(View.VISIBLE);
                    }
                    setBatteryStrength(deviceData);
                    String deviceName = deviceData.getDeviceName();
                    if (deviceName != null && !deviceName.isEmpty()) {
                        //If call is available only device name & battery icon is shown
                        if (isCallAvailable) {
                            headerText = deviceName;
                        } else {
                            headerText = String.format(PhoneUtilities.getResourceString(getContext(),
                                    PhoneStringConstants.WidgetHeader.RECENTS_HEADER), deviceName);
                        }
                    } else {
                        headerText = PhoneUtilities.getResourceString(getContext(),
                                PhoneStringConstants.WidgetHeader.RECENTS);
                    }
                } else {
                    headerText = PhoneUtilities.getResourceString(getContext(),
                            PhoneStringConstants.WidgetHeader.RECENTS);
                }
            } else {
                if (mImageViewBatteryStrength != null) {
                    mImageViewBatteryStrength.setVisibility(View.GONE);
                }
                headerText = PhoneUtilities.getResourceString(getContext(),
                        PhoneStringConstants.WidgetHeader.RECENTS);
            }
        } else {
            if (mImageViewBatteryStrength != null) {
                mImageViewBatteryStrength.setVisibility(View.GONE);
            }
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(getContext())) {
                if (isCarPlayActive() && PhoneUtilities.isCarPlayRecentAndFavoriteRequired()) {
                    headerText = PhoneUtilities.getResourceString(getContext(),
                            PhoneStringConstants.WidgetHeader.RECENTS);
                } else {
                    // String for the title is changed as part of FRRM-8343
                    headerText = PhoneUtilities.getResourceString(getContext(),
                            PhoneStringConstants.WidgetHeader.PHONE_NO_PHONE_WIDGET_HEADING);
                }
            } else {
                if (isCarPlayActive() && PhoneUtilities.isCarPlayRecentAndFavoriteRequired()) {
                    headerText = PhoneUtilities.getResourceString(getContext(),
                            PhoneStringConstants.WidgetHeader.RECENTS);
                } else {
                    // String for the title is changed as part of FRRM-8343
                    headerText = PhoneUtilities.getResourceString(getContext(),
                            PhoneStringConstants.WidgetHeader.PHONE_NO_PHONE_WIDGET_HEADING);
                }

            }
        }
        //CACDF-140804: To avoid null pointer exception
        if (mTextViewWidgetHeader != null) {
            mTextViewWidgetHeader.setText(headerText);
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_SET_WIDGET_HEADER_TEXT_ENTRY,
                headerText);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "headerText in recent widget:" + headerText);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set battery strength in widget header.
     * @param deviceData : Device data.
     */
    private void setBatteryStrength(DeviceData deviceData) {
        TraceLog.entryLog();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(getContext())) {
            if (deviceData != null && deviceData.getDeviceId() != null
                    && deviceData.getDeviceId().equals(mActiveDeviceId)
                    && mImageViewBatteryStrength != null) {
                PhoneUtilities.displayBatteryCharge(deviceData.getBatteryLevel(),
                        mImageViewBatteryStrength, getContext());
            }
        } else {
            // Do Nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the default phone widget view and details.
     */
    private void setDefaultDetails() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_SET_SEFAULT_DETAILS_ENTRY);
        boolean isCallAvailable = false;
        if (mCallDetailsPresenter != null) {
            List<CallData> callList = mCallDetailsPresenter.getCurrentCalls();
            if (callList != null && !callList.isEmpty()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mCallShow in current recent screen " + mWidgetId + " "
                                + mCallShow);
                mLogUtility.info(PhoneHmiLogIds.CALL_SHOW_IN_RECENT_WIDGET, mWidgetId + " : "
                        + mCallShow);
                isCallAvailable = mCallShow;
                loadScreen(callList);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PRWF_SDD_CALL_LIST_EMPTY_OR_NULL);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PRWF_SDD_MCALL_DETAILS_PRSNTR_NULL);
        }
        if (!isCallAvailable && mDeviceDetailsPresenter != null) {
            setWidgetHeader(false);
            List<DeviceData> pairedList = mDeviceDetailsPresenter.getPairedDeviceList();
            if (pairedList != null && !pairedList.isEmpty()) {
                //One or more paired devices available
                List<DeviceData> connectedDevices = mDeviceDetailsPresenter
                        .getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
                // CACDF-54308 - Latest connected device list is invoked from Service
                // if local data is null or empty for HFP.
                if (connectedDevices == null || connectedDevices.isEmpty()) {
                    connectedDevices = mDeviceDetailsPresenter
                            .getConnectedDevicesFromService(PhoneHmiConstants.KEY_HFP_PROFILE);
                    mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_HFP_DEVICE_LIST_SERVICE);
                }

                if (connectedDevices != null && !connectedDevices.isEmpty()) {
                    String activePhone = mDeviceDetailsPresenter.getActivePhone();
                    //One or more connected devices
                    mDownloadComplete = mRecentsPresenter.getRecentsDataDownloadStatus(activePhone);
                    displayLoading();
                } else {
                    if (isCarPlayActive()) {
                        loadCarPlayWidget();
                    } else {
                        addDefaultWidgetFragment();
                    }
                    removeBackgroundImage();
                    if (isLoadingViewShown()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setDefaultDetails Hide loading");
                        hideLoading();
                    }
                }
            } else {
                //No paired devices available, Greyout devices button
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PRWF pairedList is null");
                if (isCarPlayActive()) {
                    loadCarPlayWidget();
                } else {
                    addDefaultWidgetFragment();
                }
                removeBackgroundImage();
                if (isLoadingViewShown()) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setDefaultDetails else Hide loading");
                    hideLoading();
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCallAvailable:" + isCallAvailable
                    + ",mDeviceDetailsPresenter is null:" + (mDeviceDetailsPresenter == null));
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_SET_DEFAULTS_CALL_AVAILABLE_STATUS,
                    isCallAvailable);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add CarPlayWidgetFragment when CP projection is on background.
     */
    private void addCarPlayWidgetFragment() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ADD_CARPLAY_WIDGET_FRAGMENT_ENTRY);
        CarPlayWidgetFragment carPlayWidgetFragment = new CarPlayWidgetFragment();
        if (getChildFragmentManager() != null) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, carPlayWidgetFragment,
                    TAG_CARPLAY_FRAGMENT)
                    .commitAllowingStateLoss();
            fragmentTransaction.addToBackStack(TAG_CARPLAY_FRAGMENT);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "getChildFragmentManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add CarPlayWidget.
     */
    private void loadCarPlayWidget() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PRWF_ADD_CARPLAY_RECENT_WIDGET_FRAGMENT_ENTRY);
        if (PhoneUtilities.isCarPlayRecentAndFavoriteRequired()) {
            addCarPlayRecentWidget();
        } else {
            addCarPlayWidgetFragment();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to load CarPlay Recent Widget.
     */
    private void addCarPlayRecentWidget() {
        TraceLog.entryLog();
        if (mSingleCallFragment != null) {
            mSingleCallFragment.hideComponenets();
        }
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        //To check the variant (10.1L')
        if (PhoneUtilities.isTenPointOneLVariant(getContext())
                && (mParentHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                && mParentHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "addCarPlayRecentWidget TenPointOneLVariant add favt");
            Fragment fragment = getChildFragmentManager()
                    .findFragmentById(R.id.frame_layout_widget_content_parent);
            if (fragment instanceof CarPlayRecentWidgetFragment && fragment.isVisible()) {
                CarPlayRecentWidgetFragment carPlayRecentChildFragment = (CarPlayRecentWidgetFragment) fragment;
                fragmentTransaction.setReorderingAllowed(false);
                fragmentTransaction.detach(carPlayRecentChildFragment);
                fragmentTransaction.attach(carPlayRecentChildFragment);
                fragmentTransaction.commitAllowingStateLoss();
                fragmentTransaction.addToBackStack(TAG_CARPLAY_RECENT_FRAGMENT);
            } else {
                CarPlayRecentWidgetFragment carPlayRecentWidgetFragment = new CarPlayRecentWidgetFragment();
                fragmentTransaction.replace(R.id.frame_layout_widget_content_parent,
                        carPlayRecentWidgetFragment,
                        TAG_CARPLAY_RECENT_FRAGMENT)
                        .commitAllowingStateLoss();
                fragmentTransaction.addToBackStack(TAG_CARPLAY_RECENT_FRAGMENT);
            }
        } else {
            CarPlayRecentWidgetFragment carPlayRecentWidgetFragment = new CarPlayRecentWidgetFragment();
            fragmentTransaction.replace(R.id.frame_layout_widget_content_parent,
                    carPlayRecentWidgetFragment,
                    TAG_CARPLAY_RECENT_FRAGMENT)
                    .commitAllowingStateLoss();
            fragmentTransaction.addToBackStack(TAG_CARPLAY_RECENT_FRAGMENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to display the screen.
     */
    private void reloadCarPlayRecentWidgetScreen() {
        TraceLog.entryLog();
        if (PhoneUtilities.isCarPlayRecentAndFavoriteRequired()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            Fragment fragment = getChildFragmentManager()
                    .findFragmentById(R.id.frame_layout_widget_content_parent);
            if (fragment instanceof CarPlayRecentWidgetFragment && fragment.isVisible()) {
                CarPlayRecentWidgetFragment carPlayRecentWidgetFragment = (CarPlayRecentWidgetFragment) fragment;
                fragmentTransaction.setReorderingAllowed(false);
                fragmentTransaction.detach(carPlayRecentWidgetFragment);
                fragmentTransaction.attach(carPlayRecentWidgetFragment);
                fragmentTransaction.commitAllowingStateLoss();
                fragmentTransaction.addToBackStack(TAG_CARPLAY_RECENT_FRAGMENT);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "CarPlayRecentWidgetFragment is not added in stage");
                mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_RELOAD_CP_RECENT_WIDGET_NOT_ADDED);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set recent fragment in widget.
     */
    private void setRecentFragment() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_SET_RECENT_FRAGMENT_ENTRY);
        if (mCallDetailsPresenter != null) {
            List<CallData> currentCallsList = mCallDetailsPresenter.getCurrentCalls();
            if (currentCallsList != null && currentCallsList.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                //If favorite widget is showing in current page need to show recent list in recent widget fragment
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " mCallShow : " + mCallShow);
                mLogUtility.info(PhoneHmiLogIds.RECENT_CALL_SHOW_STATUS, mCallShow);
                //if mcallShow is true then call details will show in widget otherwise Recent contents
                //will show .
                if (!mCallShow) {
                    removeBackgroundImage();
                    if (isCarPlayActive()) {
                        loadCarPlayWidget();
                    } else {
                        addRecentWidgetFragment();
                    }
                    hideLoading();
                } else {
                    loadScreen(currentCallsList);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "loadScreen method is invoked ");
                }
            } else {
                removeBackgroundImage();
                setWidgetHeader(false);
                if (isCarPlayActive()) {
                    loadCarPlayWidget();
                } else {
                    addRecentWidgetFragment();
                }
                hideLoading();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CallDetailsPresenter is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide loading in widget.
     */
    private void hideLoading() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_HIDE_LOADING);
        if (mFrameLayoutContent != null) {
            mFrameLayoutContent.setVisibility(View.VISIBLE);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mFrameLayoutContent is null");
        }
        if (mFrameLayoutLoading != null) {
            mFrameLayoutLoading.setVisibility(View.GONE);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mFrameLayoutLoading is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to display loading in widget based on criterias.
     */
    private void displayLoading() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_LOADING_DOWNLOAD_STATE, mDownloadComplete);
        // CACDF-99605 : mDownloadComplete will only be true, once all the recents are downloaded.
        // Till then, we will show Loading screen
        boolean isPbapConnected = (mPbapStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT);
        // CACDF-116669 : mPbapStatus will be tru only when its connected & notified.
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_DISPLAY_LOADING_PBAP_STATUS, isPbapConnected);
        if (isPbapConnected) {
            if (mDownloadComplete) {
                showTimedLoading();
            } else {
                showLoading();
                if (mLoadingTimerStart == PhoneHmiConstants.DEFAULT_ZERO) {
                    mLoadingTimerStart = SystemClock.elapsedRealtime();
                }
            }
        } else {
            showTimedLoading();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Show loading for PhoneHmiConstants.TIME_DELAY_TWO_SECONDS, then showing recent list
     */
    private void showTimedLoading() {
        TraceLog.entryLog();
        // Showing loading for first time for 2 seconds eventhough recent list is available.
        // If the time expired show recent list instead.
        long durationShown = SystemClock.elapsedRealtime() - mLoadingTimerStart;
        if (durationShown > PhoneHmiConstants.TIME_DELAY_TWO_SECONDS) {
            setRecentFragment();
        } else {
            showLoading();
            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> setRecentFragment());
                    }
                }
            }, durationShown);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show loading screen
     */
    private void showLoading() {
        TraceLog.entryLog();
        Fragment fragment = getChildFragmentManager().findFragmentById(R.id.frame_layout_widget_content_parent);
        if (fragment != null) {
            getChildFragmentManager().beginTransaction().remove(fragment)
                    .commitAllowingStateLoss();
        }
        if (mFrameLayoutContent != null) {
            mFrameLayoutContent.setVisibility(View.INVISIBLE);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAME_LAYOUT_CONTENT_NULL);
        }
        if (mFrameLayoutLoading != null) {
            mFrameLayoutLoading.setVisibility(View.VISIBLE);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAME_LAYOUT_LOADING_NULL);
        }
        if (getContext() != null && mTextViewLoading != null) {
            mTextViewLoading.setText(PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.PhoneWidget.LOADING_MESSAGE));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show Loading.
     */
    private void showLoadingEarlyBind() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_SHOW_LOADING_ENTRY);
        if (!isLoadingViewShown()) {
            if (mFrameLayoutContent != null) {
                mFrameLayoutContent.setVisibility(View.INVISIBLE);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_SHOW_LOADING_FRAME_LAYOUT_CONTENT_NULL);
            }
            if (mFrameLayoutLoading != null) {
                mFrameLayoutLoading.setVisibility(View.VISIBLE);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_SHOW_LOADING_FRAME_LAYOUT_LOADING_NULL);
            }
            //Temporary implementation to avoid blank screen. This will be removed after Translation
            // file integration
            if (getContext() != null && mTextViewLoading != null) {
                mTextViewLoading.setText(PhoneUtilities.getResourceString(getContext(),
                        PhoneStringConstants.PhoneWidget.LOADING_MESSAGE));
            }
            mLoadingTimerStart = SystemClock.elapsedRealtime();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to identify whether loading view is shown
     * @return Boolean : loading view visibility status
     */
    private boolean isLoadingViewShown() {
        TraceLog.entryLog();
        Boolean status = false;
        if (mFrameLayoutLoading != null) {
            status = (mFrameLayoutLoading.getVisibility() == View.VISIBLE);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.IS_LOADING_VIEW_SHOWN_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Is LoadingViewShown " + status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_IS_LOADING_SHOWN, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to update status bar visibility to Phone from Home.
     * @param screenId : Screen id to change
     */
    private void sendStatusToPhone(int screenId) {
        TraceLog.entryLog();
        boolean isFragmentResumed = isResumed();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ScreenId RWidget:" + screenId);
        mLogUtility.info(PhoneHmiLogIds.PH_PRWF_SCREEN_ID, screenId);
        // Fix for CACDF-73173, before sending screen id as call,
        // need to check widget is currently showing.
        if ((screenId == PhoneHmiConstants.SCREEN_ID_CALL_IN_PROGRESS && isFragmentResumed)) {
            sendScreenIdToPhone(PhoneHmiConstants.SCREEN_ID_CALL_IN_PROGRESS);
        } else if (screenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
            sendScreenIdToPhone(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
        } else {
            mLogUtility.info(PhoneHmiLogIds.PH_PRWF_NOT_CALL_OR_CONTACT_SCREEN_ID);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Not expected screen ID");
        }
        if (mDeviceDetailsPresenter != null
                && mDeviceDetailsPresenter.isAnyProjectionActive()) {
            // Fix for CACDF-72812 Screen id is not updated properly initially
            // So we are checking, currently that particular widget is showing
            if (screenId == PhoneHmiConstants.SCREEN_ID_CALL_IN_PROGRESS && isFragmentResumed) {
                sendIsCallActiveBroadcastToProjection(getContext(), true);
            } else if (screenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST || !isFragmentResumed) {
                sendIsCallActiveBroadcastToProjection(getContext(), false);
            } else {
                mLogUtility.info(PhoneHmiLogIds.PH_PRWF_NOT_CALL_OR_CONTACT_FOR_PROJECTION);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Not expected screen ID");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send current screenid via broadcast message .
     * @param screenId : Screen id to send
     */
    private void sendScreenIdToPhone(int screenId) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_PRWF_SEND_SCREENID_TO_PHONE_ENTRY);
        Thread broadcastUiThread = new Thread(() -> {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenId widget" + screenId);
            Intent intent = new Intent();
            intent.setAction(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
            Bundle extras = new Bundle();
            extras.putInt(PhoneHmiConstants.KEY_SCREEN_ID, screenId);
            createExplicitFromImplicitIntent(getContext(), intent, PhoneHmiConstants.KEY_STATUS, extras);
        });
        broadcastUiThread.start();
        try {
            broadcastUiThread.join();
        } catch (InterruptedException exception) {
            mLogUtility.error(PhoneHmiLogIds.PH_PRWF_SEND_SCREENID_TO_PHONE_THREAD_EXCEPTION,
                    exception.getMessage());
            TraceLog.exceptionLog("RecentsbroadcastUiThread Exception", exception);
            Thread.currentThread().interrupt();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send calling screen active status to projection
     * @param mContext : Context instance
     * @param isCallInProgress : status to send call active or not
     */
    private void sendIsCallActiveBroadcastToProjection(Context mContext, boolean isCallInProgress) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.WIDGET_CALL_STATUS_CHECKER_CALL_ACTIVE_BROADCAST_TO_PROJECTION,
                isCallInProgress);
        Thread broadcastProjectionThread = new Thread(() -> {
            if (mContext != null) {
                //Intent to send calling screen active status to projection
                Intent intent = new Intent();
                intent.setPackage(PhoneHmiConstants.PACKAGE_NAME_PROJECTION);
                intent.setAction(PhoneHmiConstants.INTENT_ACTION_PROJECTION_WIDGET_CALL_ACTIVE);
                intent.putExtra(PhoneHmiConstants.INTENT_BUNDLE_KEY_WIDGET_CALL_ACTIVE, isCallInProgress);
                intent.setFlags(Intent.FLAG_RECEIVER_REPLACE_PENDING);
                mContext.sendBroadcast(intent);
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .WIDGET_CALL_STATUS_CHECKER_CALL_ACTIVE_BROADCAST_TO_PROJECTION_CONTEXT_NULL);
            }
        });
        broadcastProjectionThread.start();
        try {
            broadcastProjectionThread.join();
        } catch (InterruptedException exception) {
            mLogUtility.error(PhoneHmiLogIds.PH_PRWF_SEND_CALL_TO_PROJECTION_THREAD_EXCEPTION,
                    exception.getMessage());
            TraceLog.exceptionLog("RecentsbroadcastProjection ThreadException", exception);
            Thread.currentThread().interrupt();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add DefaultWidgetFragment if there is no Paired devices.
     */
    private void addDefaultWidgetFragment() {
        TraceLog.entryLog();
        if (mDefaultWidgetFragment == null) {
            mDefaultWidgetFragment = new DefaultWidgetFragment();
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ADD_DEFAULT_WIDGET_FRAGMENT_ENTRY);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, mDefaultWidgetFragment,
                TAG_DEFAULT_FRAGMENT)
                .commitAllowingStateLoss();
        fragmentTransaction.addToBackStack(TAG_DEFAULT_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add RecentWidgetFragment after successful completion of pairing.
     */
    private void addRecentWidgetFragment() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ADD_RECENT_WIDGET_FRAGMENT_ENTRY);
        if (mSingleCallFragment != null) {
            mSingleCallFragment.hideComponenets();
        }
        RecentWidgetFragment recentWidgetFragment = new RecentWidgetFragment();
        //To check the variant (10.1L')
        if (PhoneUtilities.isTenPointOneLVariant(getContext())
                && (mParentHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                && mParentHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " TenPointOneLVariant add recent");
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            Fragment fragment = getChildFragmentManager()
                    .findFragmentById(R.id.frame_layout_widget_content_parent);
            if (fragment instanceof RecentWidgetFragment && fragment.isVisible()) {
                RecentWidgetFragment childRecentWidgetFragment = (RecentWidgetFragment) fragment;
                fragmentTransaction.setReorderingAllowed(false);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " TenPointOneLVariant add recent setReorderingAllowed");
                fragmentTransaction.detach(childRecentWidgetFragment);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " TenPointOneLVariant add recent detach");
                fragmentTransaction.attach(childRecentWidgetFragment);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " TenPointOneLVariant add recent attach");
                fragmentTransaction.commitAllowingStateLoss();
                fragmentTransaction.addToBackStack(TAG_RECENT_FRAGMENT);
            } else {
                fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, recentWidgetFragment,
                        TAG_RECENT_FRAGMENT)
                        .commitAllowingStateLoss();
                fragmentTransaction.addToBackStack(TAG_RECENT_FRAGMENT);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " TenPointOneLVariant getActiveStatus null");
            }
        } else {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, recentWidgetFragment,
                    TAG_RECENT_FRAGMENT)
                    .commitAllowingStateLoss();
            fragmentTransaction.addToBackStack(TAG_RECENT_FRAGMENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle click events.
     * @param view : Instance of View
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view != null) {
            int id = view.getId();
            if (id == R.id.text_widget_header) {
                onFullScreenMode();
            } else {
                mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INVALID_VIEW, view.getId(),
                        "unhandled button");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ON_CLICK_VIEW_IS_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when screen is changed.
     * @param screenId : Screen id.
     */
    @Override
    public void onChangeScreen(int screenId) {
        //Do nothing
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
        //Do nothing

    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_PAIRED_DEVICE_LIST_CHANGED_ENTRY);
        if (deviceDataList != null) {
            initializeDefaultDetails();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ON_PAIRED_DEVICE_LIST_DEVICE_DATA_LIST_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the favorite device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //Do nothing
    }

    /**
     * @brief This method is used to handle the connected device details events
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        setBatteryStrength(deviceData);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to handle the multi phone support status
     * @param status : Multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //Do nothing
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
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //Do Nothing
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        //Do Nothing
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //do nothing
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_EMERGENCY_NUMBER_CHANGED_ENTRY);
        if (getChildFragmentManager() != null) {
            Fragment fragment = getChildFragmentManager()
                    .findFragmentById(R.id.frame_layout_widget_content_parent);
            if (fragment instanceof RecentWidgetFragment) {
                RecentWidgetFragment recentWidgetFragment = (RecentWidgetFragment) fragment;
                if (recentWidgetFragment.isVisible()) {
                    mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_EMERGENCY_NUMBER,
                            emergencyNumbers.toString());
                    recentWidgetFragment.updateEmergencyNumbers(emergencyNumbers);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_GET_CHILD_FRAGMENT_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the Hfp connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Hfp status.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_HFP_STATUS_CHANGED_ENTRY);
        StringBuilder logString = new StringBuilder();
        String activeDeviceId = mDeviceDetailsPresenter != null ? mDeviceDetailsPresenter.getActivePhone() : null;
        logString.append("PRWF HFP-DDP ActivePhone:").append(activeDeviceId)
                .append(",StsChanged Device:").append(deviceId)
                .append(",Status:").append(status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_HFP_STATUS_CHANGED_DEV_ID,
                logString.toString());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, logString.toString());
        if (deviceId != null && deviceId.equals(activeDeviceId)) {
            initializeDefaultDetails();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the A2dp connection status changed.
     * @param deviceId : Paired device details.
     * @param status : A2dp status.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief The function is used to get the AVRCP connection status changed.
     * @param deviceId : Paired device details.
     * @param status : AVRCP status.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief The function is used to get the Projection connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Projection status.
     * @param projectionType : type of projection used.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_PROJECTION_STATUS_CHANGED_ENTRY);
        initializeDefaultDetails();
        setWidgetHeader(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when the next arrow button from the header is clicked.
     */
    @Override
    public void onNextArrowClicked() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_NEXT_ARROW_CLICKED_ENTRY);
        //switch screens
        switchFragments();
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when the title from the header is clicked.
     */
    @Override
    public void onTitleClicked() {
        TraceLog.entryLog();
        String tag = getChildFragmentManager().getBackStackEntryAt(getChildFragmentManager()
                .getBackStackEntryCount() - PhoneHmiConstants.DEFAULT_INDEX_ONE).getName();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, tag + "Title clicked");
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_ON_TITLE_CLICKED, tag);
        switch (tag) {
            case TAG_DEFAULT_FRAGMENT:
                //Do nothing
                break;
            case TAG_RECENT_FRAGMENT:
                Bundle recentBundle = new Bundle();
                recentBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                        PhoneHmiConstants.TAB_ID_RECENTS);
                if (mDeviceDetailsPresenter.isAnyAaCpActive()) {
                    mDeviceDetailsPresenter.launchDeviceManager(PhoneHmiConstants.LAUNCHER_PACKAGE);
                    broadcastIntent(getApplicationContext(), PhoneHmiConstants.EXTRA_WIDGET, recentBundle);
                } else {
                    launchActivity(getApplicationContext(), PhoneHmiConstants.EXTRA_WIDGET, recentBundle);
                }
                break;

            default:
                mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_TITLE_CLICK_UNIDENTIFIED_FRAGMENT);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unidentified Fragment");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch the layout in the phone widget.
     */
    private void switchFragments() {
        TraceLog.entryLog();
        String tag = getChildFragmentManager().getBackStackEntryAt(getChildFragmentManager()
                .getBackStackEntryCount() - PhoneHmiConstants.DEFAULT_INDEX_ONE).getName();
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_SWITCH_FRAGMENT, tag);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, tag + "Fragment switched");
        switch (tag) {
            case TAG_DEFAULT_FRAGMENT:
                //Do nothing
                break;

            case TAG_RECENT_FRAGMENT:
                removeBackgroundImage();
                break;

            default:
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_HMI_PHONE_WIDGET_UNIDENTIFIED_SWITCH_FRAGMENT);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unidentified Fragment");
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Phone MainActivity.
     * @param extra : Flag to identify source of intent
     * @param bundle : bundle instance
     */
    public void launchActivity(Context context, String extra, Bundle bundle) {
        Thread broadcastUiThread = new Thread(() -> {
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_LAUNCH_ACTIVITY_ENTRY);
            //create intent to send broadcast
            broadcastIntent(context, extra, bundle);
            //Invoke activity
            if (context != null) {
                Intent activityIntent = context.getPackageManager()
                        .getLaunchIntentForPackage(
                                PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
                activityIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                context.startActivity(activityIntent);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_LAUNCH_ACCTIVITY_CONTEXT_IS_NULL);
            }
        });
        broadcastUiThread.start();
        try {
            broadcastUiThread.join();
        } catch (InterruptedException exception) {
            mLogUtility.error(PhoneHmiLogIds.PH_PRWF_LAUNCH_ACTIVITY_THREAD_EXCEPTION,
                    exception.getMessage());
            TraceLog.exceptionLog("RecentlaunchActivity Thread Exception", exception);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * @brief Method to broadcast intent to Phone application
     * @param context : Instance of context
     * @param extra : Flag to identify source of intent
     * @param bundle : bundle instance
     */
    private void broadcastIntent(Context context, String extra, Bundle bundle) {
        TraceLog.entryLog();
        Intent intent = new Intent();
        intent.setAction(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
        intent.putExtra(extra, bundle);
        createExplicitFromImplicitIntent(context, intent, PhoneHmiConstants.EXTRA_WIDGET, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initiate call to the selected number.
     * @param number : Contact number.
     */
    public void dialNumber(String number) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_DIAL_NUMBER_ENTRY);
        if (mDeviceDetailsPresenter != null) {
            String deviceId = mDeviceDetailsPresenter.getActivePhone();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceID :" + deviceId);
            List<DeviceData> mDeviceList = mDeviceDetailsPresenter
                    .getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
            if (mDeviceList != null && !mDeviceList.isEmpty()) {
                DeviceData currentDevice = mDeviceDetailsPresenter.getDeviceConnectionStatus(deviceId);
                if (currentDevice != null && currentDevice.getProfileMap() != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "currentDevice:" + currentDevice);
                    int hfPConnectionStatus = currentDevice.getProfileMap().get(PhoneHmiConstants
                            .KEY_HFP_PROFILE);
                    if (hfPConnectionStatus == BluetoothProfile.STATE_CONNECTED) {
                        mDeviceDetailsPresenter.userConnectedDevices(deviceId, true);
                        mCallDetailsPresenter.dial(number, deviceId);
                        mLogUtility.info(PhoneHmiLogIds
                                .RECENT_WIDGET_FRAGMENT_ON_RECENT_WIDGET_ITEM_CLICK_DIALNUMBER_ENTRY);
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_DIAL_NUMBER_DEVICE_OR_PROFILE_MAP_IS_NULL);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_HMI_PHONE_WIDGET_EMPTY_DEVICE_LIST);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " mDeviceList is empty");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_DIAL_NUMBER_DEVICE_DETAILS_PRESENTER_IS_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to create explicit intent for the given implicit intent.
     * @param context : Context instance
     * @param implicitIntent : implicit intent to be converted
     * @param bundle : Instance of bundle
     */
    public void createExplicitFromImplicitIntent(Context context, Intent implicitIntent, String key, Bundle bundle) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                PhoneHmiConstants.DEFAULT_INDEX_ZERO);

        if (resolveInfoList == null || resolveInfoList.size() != PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_HMI_PHONE_WIDGET_NO_RECEIVERS);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No Receivers found");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtra(key, bundle);
                explicitIntent.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                context.sendBroadcast(explicitIntent);
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Overridden function used to get the call details of current call.
     * @param callDataList : Current call data list.
     *
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_CALL_STATUS_CHANGED_ENTRY);
        loadScreen(callDataList);
        mLogUtility.info(PhoneHmiLogIds.PH_RECENT_WIDGET_FRAGMENT_FAV_WIDGET_STATE, mIsFavWidgetShown);
        if (callDataList != null && !callDataList.isEmpty()) {
            if (mIsFavWidgetShown) {
                Fragment fragment = getChildFragmentManager()
                        .findFragmentById(R.id.frame_layout_widget_content_parent);
                if (fragment instanceof RecentWidgetFragment) {
                    RecentWidgetFragment recentWidgetFragment = (RecentWidgetFragment) fragment;
                    //Recent widget fragment visibility check done and then dial update triggered
                    if (recentWidgetFragment.isVisible()) {
                        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_DIAL_UPDATE_TRIGGERED);
                        recentWidgetFragment.dialupdate();
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "not an instance of RecentWidgetFragment ");
                }
            }
        }

        TraceLog.exitLog();

    }

    /**
     * @brief Overridden function used to notify the call duration changes
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_UPDATE_CALL_DURATION_ENTRY);
        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            mSingleCallFragment.updateCallDuration(callId, duration);
        } else if (mMultiCallWidgetFragment != null && mMultiCallWidgetFragment.getActiveStatus()) {
            mMultiCallWidgetFragment.updateCallDuration(callId, duration);
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_HMI_PHONE_WIDGET_CALL_DURATION_SCREEN_NOT_ACTIVE);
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
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_CALL_AUDIO_TRANSFER_STATUS_CHANGED_ENTRY);
        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            mSingleCallFragment.callAudioTransferStatusChanged(deviceId, state);
        } else if (mMultiCallWidgetFragment != null && mMultiCallWidgetFragment.getActiveStatus()) {
            mMultiCallWidgetFragment.callAudioTransferStatusChanged(deviceId, state);
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_HMI_PHONE_WIDGET_AUDIO_TRANSFER_SCREEN_NOT_ACTIVE);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_CALL_MUTE_STATUS_CHANGED_ENTRY);
        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            mSingleCallFragment.callMuteStatusChanged(micMuteStatus);
        } else if (mMultiCallWidgetFragment != null && mMultiCallWidgetFragment.getActiveStatus()) {
            mMultiCallWidgetFragment.callMuteStatusChanged(micMuteStatus);
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_HMI_PHONE_WIDGET_CALL_MUTE_SCREEN_NOT_ACTIVE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the view.
     * @param callDataList : View class object to be removed
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_REMOVE_MULTICALL_SCREEN_ENTRY);
        loadScreen(callDataList);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used for close PU0047 popup.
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
     * @brief Method used to switch to call tab.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void switchToCallTab(List<CallData> callDataList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_SWITCH_TO_CALL_TAB_ENTRY);
        loadScreen(callDataList);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to enable shortcut calls.
     * @param deviceId : Contains device id
     */
    @Override
    public void isShortcutEnable(String deviceId) {
        //Do nothing
    }

    /**
     * @brief Overridden function used to reset the phone tab.
     */
    @Override
    public void resetPhoneTab() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_RESET_PHONE_TAB_ENTRY);
        initializeDefaultDetails();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to send incoming call status to the view.
     * @param callData : Contains the Incoming call details
     * @param incomingStatus : Contains the call status used to check whether it is an Incoming call
     */
    @Override
    public void incomingCallStatusChanged(CallData callData, boolean incomingStatus) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_INCOMING_CALL_STATUS_CHANGED_ENTRY);
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to handle device disconnection.
     * @param deviceId : Id of a particular device.
     */
    @Override
    public void onDisconnected(String deviceId) {
        //Do Nothing
    }

    /**
     * @brief Function used to handle device connection.
     */
    @Override
    public void onConnected() {
        //Do Nothing

    }

    /**
     * @brief Function used to handle tab enable and disable states
     */
    @Override
    public void changeTabEnableStatus() {
        //Do Nothing
    }

    /**
     * @brief Overridden method to notify voice recognition status
     * @param vrStatus : Voice recognition status.1 if voice recognition starts else 0.
     */
    @Override
    public void voiceRecognitionStatusChanged(int vrStatus) {
        //Do Nothing

    }

    /**
     * @brief Overridden Method to show device manager
     */
    @Override
    public void showDeviceManager() {
        //Do Nothing
    }

    /**
     * @brief Method to handle device manager popup
     * @param showStatus : represent the screen device manager popup status.
     */
    @Override
    public void handleDeviceManagerPopup(boolean showStatus) {
        //do nothing.
    }

    /**
     * @brief Assigns corresponding screen to different tabs.
     */
    @Override
    public void loadScreenOnRebind() {

    }

    /**
     * @brief Method used for loading the phone view.
     */
    @Override
    public void loadScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                " loadScreen when Service is connected >> RecentsWidgetShown");
        //CACDF-153421:Recent/ Favorites Widget Header Clickable When Ecall is Active.
        // fetching proper status after binding.
        mECallIsInProgress = mDeviceDetailsPresenter.getECallStatus();
        //CACDF-153624: WidgetHeader not grayed out when Ecall is activated
        handleWidgetHeader(mECallIsInProgress);
        setDefaultDetails();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to display the screen based on the call data list.
     * @param callDataList : Contains the call detail list
     */
    private void loadScreen(List<CallData> callDataList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_LOAD_SCREEN_ENTRY);
        this.mCallDataList = new ArrayList<>(callDataList);
        boolean userVisible = getUserVisibleHint();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "load screen userVisible : "
                + userVisible + " mIsCallWidgetShown : " + mIsCallWidgetShown);
        mLogUtility.info(PhoneHmiLogIds
                .PRWF_LOADSCREEN_CALL_WIDGET_SHOWN_STATUS, mIsCallWidgetShown);
        mLogUtility.info(PhoneHmiLogIds
                .PRWF_LOADSCREEN_WIDGET_SHOWN_STATUS, userVisible);

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                " loadScreen call show in recent widget" + mCallShow);
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_CALL_SHOW, mWidgetId + " : " + mCallShow);
        //if mCallShow is false which  means already call available in other recent widget.
        if (!mCallShow) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Already call available in other favorite widget");
            return;
        } else {
            //do nothing
        }
        //CACDF-80812 crash issue resolved
        if (isAdded()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            if (callDataList != null && !callDataList.isEmpty()) {
                int callCount = getCallCount(callDataList);
                setWidgetHeader(callCount > PhoneHmiConstants.DEFAULT_ZERO);
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_HMI_PHONE_WIDGET_LOAD_SCREEN_CALL_COUNT, callCount);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount " + callCount);
                if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE) {
                    startCallTerminateTimer(callDataList);

                    if (mSingleCallFragment == null) {
                        mSingleCallFragment = new SingleCallWidgetFragment();
                        mSingleCallFragment.setmCallBackgroundActiveListener(this);
                    }
                    if (!mSingleCallFragment.getActiveStatus()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "loadScreen SingleCallFragment replace called");
                        fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, mSingleCallFragment,
                                TAG_SINGLE_CALL_FRAGMENT)
                                .commitAllowingStateLoss();
                        fragmentTransaction.addToBackStack(TAG_SINGLE_CALL_FRAGMENT);
                        mSingleCallFragment.setCallData(callDataList);
                    } else {
                        mSingleCallFragment.setCallData(callDataList);
                        mSingleCallFragment.refreshScreen();
                        mLogUtility.info(PhoneHmiLogIds
                                .PHONE_HMI_PHONE_WIDGET_SINGLE_CALL_FRAGMENT_ADDED);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "SingleCallFragment is already added in stage");
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "mCallShow : " + mCallShow + "mShowingLoading : " + isLoadingViewShown());
                    //When loading is shown and incoming call arrive we need to hide loading screen to show call screen
                    if (mCallShow || isLoadingViewShown()) {
                        hideLoading();
                    }
                    if ((mSingleCallFragment != null && mSingleCallFragment.getUserVisibleHint())
                            || (mMultiCallWidgetFragment != null && mMultiCallWidgetFragment.getUserVisibleHint())) {
                        mLogUtility.info(PhoneHmiLogIds.PHN_RECENT_WIDGET_CALL_SCRREN_SINGLE_CALL);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Single call widget shown in Recent widget");
                        mIsCallWidgetShown = true;
                    }
                    // CACDF-56021 - Fix for showing call information on statusbar,
                    // when call widget is active
                    // CACDF-59542 - Set call screen only if call widget is showing
                    if (userVisible && mIsCallWidgetShown) {
                        mFragmentVisibilityChecker.updateStatusBarInfo();
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Widget is not visible to user");
                        mLogUtility.warn(PhoneHmiLogIds
                                .PRWF_LOADSCREEN_WIDGET_IS_NOT_VISIBLE);
                    }
                } else if (callCount > PhoneHmiConstants.CALL_COUNT_SINGLE) {
                    startMultiCallTerminateTimer(callDataList);
                    if (mMultiCallWidgetFragment == null) {
                        mMultiCallWidgetFragment = new MultiCallWidgetFragment();
                        mMultiCallWidgetFragment.setmCallBackgroundActiveListener(this);
                    }

                    if (!mMultiCallWidgetFragment.getActiveStatus()) {
                        if (mSingleCallFragment != null) {
                            mSingleCallFragment.setActiveStatus(false);
                        }
                        fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, mMultiCallWidgetFragment,
                                TAG_MULTI_CALL_FRAGMENT)
                                .commitAllowingStateLoss();
                        fragmentTransaction.addToBackStack(TAG_MULTI_CALL_FRAGMENT);
                        mMultiCallWidgetFragment.setCallData(callDataList);
                    } else {
                        mMultiCallWidgetFragment.setCallData(callDataList);
                        mMultiCallWidgetFragment.refreshScreen();
                        mLogUtility.info(PhoneHmiLogIds
                                .PHONE_HMI_PHONE_WIDGET_MULTI_CALL_FRAGMENT_ADDED);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "MultiCallFragment is already added in stage");
                    }

                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "mCallShow : " + mCallShow + "mShowingLoading : " + isLoadingViewShown());
                    if (mCallShow || isLoadingViewShown()) {
                        hideLoading();
                    }
                    if ((mSingleCallFragment != null && mSingleCallFragment.getUserVisibleHint())
                            || (mMultiCallWidgetFragment != null && mMultiCallWidgetFragment.getUserVisibleHint())) {
                        mLogUtility.info(PhoneHmiLogIds.PHN_RECENT_WIDGET_CALL_SCRREN_MULTI_CALL);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Multi call widget shown in Recent widget");
                        mIsCallWidgetShown = true;
                    }
                    // CACDF-56021 - Fix for showing call information on statusbar,
                    // when call widget is active
                    // CACDF-59542 - Set call screen only if call widget is showing
                    if (userVisible && mIsCallWidgetShown) {
                        mFragmentVisibilityChecker.updateStatusBarInfo();
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Widget is not visible to user");
                        mLogUtility.warn(PhoneHmiLogIds
                                .PRWF_LOADSCREEN_MULTI_CALL_WIDGET_IS_NOT_VISIBLE);
                    }
                } else if (callCount == PhoneHmiConstants.CALL_COUNT_EMPTY && !mIsEndCallTimerRunning) {
                    if (isCarPlayActive()) {
                        loadCarPlayWidget();
                    } else {
                        addRecentWidgetFragment();
                    }
                    hideLoading();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call count is less than zero");
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_LOAD_SCREEN_CALL_DATA_LIST_IS_NULL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList value is null or empty");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsEndCallTimerRunning:" + mIsEndCallTimerRunning);
                mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_IS_CALL_TERMINATE_TIMER_RUNNING,
                        mIsEndCallTimerRunning,
                        "PhoneRecentWidgetFragment mIsEndCallTimerRunning:" + mIsEndCallTimerRunning);
                if (!mIsEndCallTimerRunning) {
                    initializeDefaultDetails();
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_IS_NOT_ADDED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_ACTIVE_PHONE_CHANGED_ENTRY);
        TraceLog.entryLog();
        if (deviceId != null && mDeviceDetailsPresenter != null
                && deviceId.equals(mDeviceDetailsPresenter.getActivePhone())
                && !mIsEndCallTimerRunning) {
            mActiveDeviceId = deviceId;
            int pbapStatus = getPbapStatus(deviceId);
            mPbapStatus = (pbapStatus != PhoneHmiConstants.INVALID_VALUE) ? pbapStatus : mPbapStatus;
            initializeDefaultDetails();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get PBAP connection status
     * @param deviceId : deviceId
     * @return Integer : PBAP connection status
     */
    private int getPbapStatus(String deviceId) {
        TraceLog.entryLog();
        int pbapStatus = PhoneHmiConstants.INVALID_VALUE;
        if (mDeviceDetailsPresenter != null) {
            DeviceData deviceData = mDeviceDetailsPresenter.getDeviceConnectionStatus(deviceId);
            if (deviceData != null && deviceData.getProfileMap() != null) {
                HashMap<Integer, Integer> profileStatusHashMap = deviceData.getProfileMap();
                pbapStatus = profileStatusHashMap.get(PhoneHmiConstants.KEY_PBAP_PROFILE);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_GET_PBAP_STS_DEVICE_DATA_NULL);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_GET_PBAP_STS_DEVICE_DET_PRSTR_NULL);
        }
        TraceLog.exitLog();
        return pbapStatus;
    }

    /**
     * @brief Function to set image background of widget for single call
     * @param backgroundImage : Background image to be set for single call in widget
     */
    @Override
    public void displayBackgroundImageSingleCall(@Nullable Bitmap backgroundImage) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_DISPLAY_BACKGROUND_IMAGE_SINGLE_CALL_ENTRY);
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_HMI_PHONE_WIDGET_ADDING_BG_FOR_SINGLE_CALL);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "adding widget background for single call");
        mHeader.setVisibility(View.GONE);
        if (mSingleCallFragment != null && backgroundImage != null) {
            mSingleCallFragment.hideBackgroundForLayout();
        }
        mWidgetSingleCallerImage.setVisibility(View.VISIBLE);
        mWidgetSingleCallerImage.setImageBitmap(backgroundImage);
        mWidgetMultiCallBackground.setVisibility(View.GONE);
    }

    /**
     * @brief Function to set image background of widget for single call
     * @param bgImageActive : Background image to be set for active area of widget in multi call
     * @param bgImageHold : Background image to be set for hold area of widget in multi call
     */
    @Override
    public void displayBackgroundImageMultiCall(@Nullable Bitmap bgImageActive, @Nullable Bitmap bgImageHold) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_DISPLAY_BACKGROUND_IMAGE_MULTI_CALL_ENTRY);
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_HMI_PHONE_WIDGET_ADDING_BG_FOR_MULTI_CALL);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "adding widget background for multi call");
        mWidgetSingleCallerImage.setVisibility(View.GONE);
        mWidgetMultiCallBackground.setVisibility(View.VISIBLE);
        mHeader.setVisibility(View.GONE);

        mWidgetMultiActiveCallBackground.setImageBitmap(bgImageActive);
        if (bgImageHold != null) {
            mWidgetMultiHoldCallBackground.setImageBitmap(bgImageHold);
        } else {
            mWidgetMultiHoldCallBackground.setImageDrawable(null);
            mWidgetMultiHoldCallBackground.setBackground(PhoneUtilities.getDrawableResource(getContext(),
                    PhoneDrawableConstants.BACKGROUND_SECONDARY_SELECTOR));
        }
    }

    /**
     * @brief Function to remove image background
     */
    @Override
    public void removeBackgroundImage() {
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_REMOVE_BACKGROUND_IMAGE_ENTRY);
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_HMI_PHONE_WIDGET_REMOVE_BG);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "removing widget background");
        mHeader.setVisibility(View.VISIBLE);
        mHeader.setBackground(PhoneUtilities.getDrawableResource(getContext(),
                PhoneDrawableConstants.WIDGET_TITLE_BG));
        mWidgetSingleCallerImage.setVisibility(View.GONE);
        mWidgetMultiCallBackground.setVisibility(View.GONE);
        mWidgetSingleCallerImage.setImageDrawable(null);
        mWidgetMultiActiveCallBackground.setImageDrawable(null);
        mWidgetMultiHoldCallBackground.setImageDrawable(null);
    }

    /**
     * @brief Method used for notifying device data status change from PhoneBookPresenter to
     *        PhoneBookView.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            StringBuilder logString = new StringBuilder();
            String activeDeviceId = mDeviceDetailsPresenter != null ? mDeviceDetailsPresenter.getActivePhone() : null;
            logString.append("PRWF PBAP-DDP ActivePhone:").append(activeDeviceId)
                    .append(",StsChanged Device:").append(deviceData.getDeviceId())
                    .append(",Status:").append(deviceData.getProfileEnableStatus().toString());
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_PBAP_STATUS_CHANGED_DEV_ID,
                    logString.toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, logString.toString());
            if (deviceData.getDeviceId() != null && deviceData.getDeviceId().equals(activeDeviceId)) {
                HashMap<Integer, Integer> profileStatusHashMap = deviceData.getProfileMap();
                mPbapStatus = profileStatusHashMap.get(PhoneHmiConstants.KEY_PBAP_PROFILE);
                initializeDefaultDetails();
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PRWF PBAP Sts Changed devdata null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the contacts list change event.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        if (deviceId != null && mCallDataList != null && isNotifiedIdSameAsCallDeviceId(deviceId)) {
            int callCount = PhoneUtilities.getCallCount(mCallDataList);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneRecentWidget callCount: "
                    + callCount);
            mLogUtility.info(PhoneHmiLogIds.PHONE_REC_WIDGET_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_CALLCOUNT,
                    callCount);
            if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE && mSingleCallFragment != null) {
                mSingleCallFragment.switchToUpdateActiveCallInformation();
            } else if (callCount > PhoneHmiConstants.CALL_COUNT_SINGLE && mMultiCallWidgetFragment != null) {
                mMultiCallWidgetFragment.switchToUpdateMultiCallInformation();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Not single or multi call");
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_REC_WIDGET_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_NOT_SINGLE_OR_MULTICALL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceId is null or mCallDataList is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_REC_WIDGET_FRAGMENT_NOTIFY_CONTACT_LIST_DEVICEID_OR_CALLLIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to find call device id is same as notified contact list id.
     * @param deviceId :Represents the device id.
     * @return boolean :True if notified list id same as call device id.
     */
    private boolean isNotifiedIdSameAsCallDeviceId(String deviceId) {
        TraceLog.entryLog();
        boolean isCallDeviceId = false;
        if (mCallDetailsPresenter != null && mDeviceDetailsPresenter != null) {
            CallData visibleCallData = mCallDetailsPresenter.getVisibleCallData();
            if (visibleCallData != null && visibleCallData.getDeviceId() != null
                    && visibleCallData.getDeviceId().equals(deviceId)) {
                isCallDeviceId = true;
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mCallDetailsPresenter is null:" + (mCallDetailsPresenter == null));
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCallDeviceId in phone recent widget: " + isCallDeviceId);
        TraceLog.exitLog();
        return isCallDeviceId;
    }

    /**
     * @brief This method is used for handling the contacts download complete events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId, int contactListSize) {
        //Do Nothing
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData> favoriteContactDataList) {
        //Do Nothing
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
        //Do Nothing

    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //Do Nothing

    }

    /**
     * @brief Method used for returning to Phone book Screen.
     * @param position : index position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String deviceId) {
        //Do Nothing

    }

    /**
     * @brief Method used for loading search in progress screen.
     */
    @Override
    public void loadSearchInProgress() {
        //Do Nothing

    }

    /**
     * @brief Method used for notifying the keyboard search result.
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        //Do Nothing

    }

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        //Do Nothiing
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " " + downloadState);
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_RECENT_WIDGET_NOTIFY_DOWNLOAD_STATE, downloadState);
        if (isActiveDevice(deviceId)) {
            if (downloadState == DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_START) {
                mDownloadComplete = false;
                displayLoading();
            }
        }
    }

    /**
     * @brief Method to notify dnd status change.
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //DoNothing.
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
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_E_CALL_STATUS, eCallStatus);
        mECallIsInProgress = eCallStatus;
        handleWidgetHeader(mECallIsInProgress);
    }


    /**
     * @brief Method used to start the timer for call terminate
     * @param callDataList : Contains active call list
     */
    private void startCallTerminateTimer(List<CallData> callDataList) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_START_CALL_TIMER_ENTRY);
        TraceLog.entryLog();
        CallData callData;

        if (callDataList != null) {
            int callListSize = callDataList.size();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callListSize :" + callListSize);
            mLogUtility.info(PhoneHmiLogIds
                            .PHONE_RECENT_WIDGET_FRAGMENT_SINGLE_CALL_TERMINATE_TIMER_CALL_LIST_SIZE,
                    callListSize);
            for (int i = PhoneHmiConstants.DEFAULT_ZERO; i < callListSize; i++) {
                callData = callDataList.get(i);
                if (callData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallStatus() :" + callData.getCallStatus());
                    mLogUtility.info(PhoneHmiLogIds
                                    .PHONE_RECENT_WIDGET_FRAGMENT_SINGLE_CALL_TERMINATE_TIMER_GET_CALL_STATUS,
                            callData.getCallStatus());
                    if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Single call termination start");
                        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_SINGLE_CALL_TERMINATION_START);
                        //Set boolean value to true when starting the timer of call end screen
                        mIsEndCallTimerRunning = true;
                        if (mCallTerminateTimeHandler != null) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "mCallTerminateTimeHandler not null");
                            mCallTerminateTimeHandler.removeCallbacks(mRunnable);
                            mRunnable = new SingleCallTerminateDuration();
                            mCallTerminateTimeHandler.postDelayed(mRunnable,
                                    PhoneHmiConstants.CALL_TERMINATION_TIMEOUT);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "mCallTerminateTimeHandler instance");
                            mCallTerminateTimeHandler = new Handler();
                            mRunnable = new SingleCallTerminateDuration();
                            mCallTerminateTimeHandler.postDelayed(mRunnable,
                                    PhoneHmiConstants.CALL_TERMINATION_TIMEOUT);
                        }
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_START_CALL_TERMINATE_TIMER_CALL_DATA_IS_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callDataList is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGETSTART_CALL_TERMINATE_TIMER_CALL_DATA_LIST_IS_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start the timer for multi call terminate
     * @param callDataList : Contains active call list
     */
    private void startMultiCallTerminateTimer(List<CallData> callDataList) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_START_MULTI_CALL_TERMINATE_TIMER_ENTRY);
        TraceLog.entryLog();
        CallData callData;
        if (callDataList != null) {
            int callListSize = callDataList.size();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callListSize :" + callListSize);
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_MULTI_CALL_TERMINATION_TIMER_CALL_LIST_SIZE,
                    callListSize);
            for (int i = PhoneHmiConstants.DEFAULT_ZERO; i < callListSize; i++) {
                callData = callDataList.get(i);
                if (callData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallStatus() :" + callData.getCallStatus());
                    if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Multi call termination start");
                        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_MULTI_CALL_TERMINATION_START);

                        if (mCallTerminateTimeHandler != null) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "mCallTerminateTimeHandler not null");
                            mCallTerminateTimeHandler.removeCallbacks(mRunnable);
                            mRunnable = new MultiCallTerminateDuration();
                            mCallTerminateTimeHandler.postDelayed(mRunnable,
                                    PhoneHmiConstants.CALL_TERMINATION_TIMEOUT);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "mCallTerminateTimeHandler instance");
                            mCallTerminateTimeHandler = new Handler();
                            mRunnable = new MultiCallTerminateDuration();
                            mCallTerminateTimeHandler.postDelayed(mRunnable,
                                    PhoneHmiConstants.CALL_TERMINATION_TIMEOUT);
                        }
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds
                            .PHONE_RECENT_WIDGET_START_MULTI_CALL_TERMINATE_TIMER_CALLDATA_IS_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callDataList is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_START_MULTI_CALL_TERMINATE_TIMER_CALLDATA_LIST_IS_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overidden Method to dismiss loading screen
     */
    @Override
    public void onDismissLoadScreen() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_DISMISS_LOADING);
        mIsAppEarlyStarted = true;
        //CACDF-153091: Fix for getActivity() returned null
        if (getActivity() != null) {
            getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    //CACDF-142428: Fix to avoid accessing old fragment objects and causing FATAL exceptions
                    if (isVisible()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                " Recent-Widget fragment is visible " + mWidgetId);
                        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_DISMISS_LOADING_VISIBLE, mWidgetId);
                        hideLoading();
                        initializeView();
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                " Recent-Widget fragment is not visible " + mWidgetId);
                        mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_DISMISS_LOADING_NOT_VISIBLE, mWidgetId);
                    }
                }
            });
        } else {
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ACTIVITY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the recents status change events.
     * @param deviceId : Represents the device id.
     * @param recentListSize : Size of the RecentsList.
     */
    @Override
    public void notifyRecentsListChanged(String deviceId, int recentListSize) {
        TraceLog.entryLog();
        if (isActiveDevice(deviceId)) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_NOTIF_RECENT_LIST_CHNGED,
                    deviceId + "," + recentListSize);
            if (!mIsEndCallTimerRunning) {
                mDownloadComplete = true;
                displayLoading();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the recents status change events when zero recents is found.
     * @param deviceId : Represents the device id
     */
    @Override
    public void notifyZeroRecentList(String deviceId) {
        TraceLog.entryLog();
        if (isActiveDevice(deviceId)) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_NOTIF_ZERO_LIST_CHNGED, deviceId);
            if (!mIsEndCallTimerRunning) {
                mDownloadComplete = true;
                displayLoading();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class implements the Runnable interface for single call termination
     */
    private class SingleCallTerminateDuration implements Runnable {
        /**
         * @brief Over ride method to execute call termination task on time delay
         */
        @Override
        public void run() {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after single call termination timeout");
            //Set boolean value to false when ending the timer of call end screen
            mIsEndCallTimerRunning = false;
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_AFTER_SINGLE_CALL_TERMINATION_TIMEOUT);
            removeCallTab();
        }

        /**
         * @brief Function used to check the call count and reset the device tab.
         *
         */
        private void removeCallTab() {
            TraceLog.entryLog();
            if (mCallDetailsPresenter != null) {
                loadScreen(mCallDetailsPresenter.getCurrentCalls());
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_REMOVE_CALL_TAB_CALL_DETAILS_PRESENTER_IS_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Class implements the Runnable interface for Multi call termination
     */
    private class MultiCallTerminateDuration implements Runnable {
        /**
         * @brief Over ride method to execute call termination task on time delay
         */
        @Override
        public void run() {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after multi call termination timeout");
            mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_AFTER_MULTI_CALL_TERMINATION_TIMEOUT);
            removeMultiCallTab();
        }

        /**
         * @brief Function used to check the call count and switch to single call view.
         */
        private void removeMultiCallTab() {
            TraceLog.entryLog();
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_RECENT_WIDGET_FRAGMENT_MULTI_CALL_TERMINATE_DURATION_REMOVE_MULTI_CALL_TAB_ENTRY);
            if (mCallDetailsPresenter != null) {
                List<CallData> callDataList = mCallDetailsPresenter.getCurrentCalls();
                int callCount = PhoneUtilities.getCallCount(callDataList);
                if (callDataList == null || callDataList.isEmpty()) {
                    loadScreen(callDataList);
                } else if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE) {
                    removeMultiCallScreen(callDataList);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "call count: "
                            + callCount);
                    mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_REMOVE_MULTI_CALL_TAB_COUNT,
                            callCount);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_RECENT_WIDGET_REMOVE_MULTICALL_TAB_CALL_DETAILS_PRESENTER_IS_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Function used to get the call count based on the call data list.
     * @param callDataList : Contains the call detail list
     * @return int : Return the call count details
     */
    private int getCallCount(List<CallData> callDataList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_GET_CALL_COUNT_ENTRY);
        CallData callData;
        int callCount = PhoneHmiConstants.DEFAULT_ZERO;

        if (callDataList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callDataList.size() " + callDataList.size());
            for (int i = PhoneHmiConstants.DEFAULT_ZERO; i < callDataList.size(); i++) {
                callData = callDataList.get(i);
                if (callData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallStatus() " + callData.getCallStatus());
                    if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                            || callData.getCallStatus() == CallData.CALL_STATE_DIALING
                            || callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                        callCount++;
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_GET_CALL_COUNT_CALL_DATA_IS_NULL);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_GET_CALL_COUNT_CALL_DATA_LIST_IS_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount " + callCount);
        TraceLog.exitLog();
        return callCount;
    }

    /**
     * @brief This method used to supports Fullscreen.
     * @return boolean : Return true if supports FullScreen otherwise false.
     */
    @Override
    public boolean isFullScreenSupported() {
        return true;
    }

    /**
     * @brief This method used to supports Fullscreen.
     */
    @Override
    public void onFullScreenMode() {
        TraceLog.entryLog();
        super.onFullScreenMode();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_ON_FULL_SCREEN_MODE_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Ecall status :" + mECallIsInProgress);
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_E_CALL_STATUS, mECallIsInProgress);
        if (mDeviceDetailsPresenter != null && mECallIsInProgress == DeviceConstants.EPhoneCallStatus.STARTED) {
            mDeviceDetailsPresenter.showFunctionNotAvailablePopup(DeviceConstants.ModuleType.PHONE_WIDGET);
            mDeviceDetailsPresenter.playRejectionTone();
        } else {
            //create intent to send broadcast
            Bundle recentBundle = new Bundle();
            if (mCallDetailsPresenter != null) { //CACDF-126988: Fix for nullpointer issue
                int callCount = getCallCount(mCallDetailsPresenter.getCurrentCalls());
                if (callCount > PhoneHmiConstants.DEFAULT_ZERO) {
                    if (PhoneUtilities
                            .isEightPointFourOrTenPointOneVariant(getContext())) {
                        recentBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                                PhoneHmiConstants.TAB_ID_CALL_EPF);
                    } else {
                        recentBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                                PhoneHmiConstants.TAB_ID_CALL);
                    }
                } else {
                    int connectedDevicesCount = mDeviceDetailsPresenter
                            .getConnectedEnabledDeviceCount(PhoneHmiConstants.KEY_HFP_PROFILE);
                    if (connectedDevicesCount == PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO) {
                        recentBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                                PhoneHmiConstants.TAB_ID_DEVICE);
                    } else {
                        if (PhoneUtilities
                                .isEightPointFourOrTenPointOneVariant(getContext())) {
                            recentBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                                    PhoneHmiConstants.TAB_ID_RECENTS_EPF);
                        } else {
                            recentBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                                    PhoneHmiConstants.TAB_ID_RECENTS);
                        }
                    }
                }
                if (mDeviceDetailsPresenter.isAnyAaCpActive()) {
                    mDeviceDetailsPresenter.launchDeviceManager(PhoneHmiConstants.LAUNCHER_PACKAGE);
                    broadcastIntent(getApplicationContext(), PhoneHmiConstants.EXTRA_WIDGET, recentBundle);
                } else {
                    launchActivity(getApplicationContext(), PhoneHmiConstants.EXTRA_WIDGET, recentBundle);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_RECENT_WIDGET_ON_FULLSCREEN_MODE_CALL_DETAILS_PRESENTER_IS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check carplay is active
     * @return : isCarPlayActive
     */
    private boolean isCarPlayActive() {
        TraceLog.entryLog();
        boolean isCarPlayActive = false;
        int activeProjection = ProjectionDetailsPresenter.getInstance().getActiveProjectionProfile();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PRWF activeProjection" + activeProjection);
        if (activeProjection == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE) {
            isCarPlayActive = true;
        } else {
            // Do Nothing
        }
        mLogUtility.warn(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_IS_CP_ACTIVE, isCarPlayActive);
        TraceLog.exitLog();
        return isCarPlayActive;
    }

    /**
     * @brief Method to notify any change in vehicle power state
     * @param powerState : represents the newly changed power state
     */
    @Override
    public void onPowerStatusChanged(int powerState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneRecentWidgetFragment onPowerStatusChanged : " + powerState);
        mLogUtility.info(PhoneHmiLogIds.PRWF_PWR_STATE_CHANGED, powerState);
        if (powerState == PhoneHmiConstants.VehiclePowerStatus.ON_APP_STOP
                && PhoneHMIManager.isInstanceAvailable()) {
            PhoneHMIManager.getInstance(getApplicationContext()).resetOnAppStop();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to register the widget in WidgetCallShowManager Class.
     * @param view : instance of fragment's Ui view
     */
    private void registerWidget(View view) {
        TraceLog.entryLog();
        //To ensure the registration of visible widgets, checking this widget is visible
        //infront of the user or not.
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "registerWidget getUserVisibleHint() : " + getUserVisibleHint()
                + " isFragmentVisibleToUser : " + mIsFragmentVisibleToUser);
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_SUBSCRIPTION_VIA_ONRESUME,
                mWidgetId + " isFragmentVisibleToUser : " + mIsFragmentVisibleToUser);
        if (mIsFragmentVisibleToUser) {
            mIsNeedToRegister = true;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Subscription through onResume : " + mWidgetId);
            //if widgets have variant sizes then need to wait for finding  the correct widget
            // size and register the widget in WidgetCallShowManager class
            if (mIsWidgetHasUniqueSize) {
                subscribeWidgetCallShowingManager();
            } else {
                findWidgetSizeAndSubscribe(view);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Recent widget not visible , mWidgetId : " + mWidgetId);
            mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_NOT_VISIBLE, mWidgetId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to subscribe the WidgetCallShowManager Class.
     */
    private void subscribeWidgetCallShowingManager() {
        TraceLog.entryLog();
        if (mWidgetCallShowManager != null && mIsNeedToRegister) {
            mWidgetCallShowManager.register(mWidgetId, false,
                    this, mWidgetsize, mIsWidgetHasUniqueSize);
            //if widgets have variant size need to observe the size variation of widget
            if (!mIsWidgetHasUniqueSize) {
                removeWidgetSizeChangeListener();
                addWidgetSizeChangeListener();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "WCSMRWF Subscrition failed. Widget id : " + mWidgetId);
            mLogUtility.info(PhoneHmiLogIds.WCSMRWF_FAILED, mWidgetId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to observe the widget size variations.
     */
    private void addWidgetSizeChangeListener() {
        TraceLog.entryLog();
        View recentWidgetView = getView();
        mWidgetSizeChangeListener = () -> {
            if (recentWidgetView != null) {
                int height = recentWidgetView.getHeight();
                int width = recentWidgetView.getWidth();
                if (height > PhoneConstants.DEFAULT_INITIALIZE_VALUE
                        && width > PhoneConstants.DEFAULT_INITIALIZE_VALUE) {
                    calculateWidgetSize(width, height);
                }
            }
        };
        if (recentWidgetView != null) {
            recentWidgetView.getViewTreeObserver().addOnGlobalLayoutListener(mWidgetSizeChangeListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to calculate the widget size out of screen size.
     * @param width  : represents the width of the widget
     * @param height : represents the height of the widget
     */
    private void calculateWidgetSize(int width, int height) {
        TraceLog.entryLog();
        if (getActivity() != null && getActivity().getResources() != null) {
            DisplayMetrics displayMetrics = getActivity().getResources().getDisplayMetrics();
            double dpHeight = displayMetrics.heightPixels / displayMetrics.density;
            double dpWidth = displayMetrics.widthPixels / displayMetrics.density;
            double pTotal = dpHeight * dpWidth;
            float cTotal = (float) (width * height);
            float percentage;
            if (pTotal != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                percentage = (float) ((cTotal * PhoneHmiConstants.DEFAULT_VALUE_HUNDRED) / pTotal);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Recent widget size varied to : " + percentage + " widget id : " + mWidgetId);
                if (percentage > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                    mWidgetsize = percentage;
                    //inform the size variation to WidegtCallShowingManager class
                    updateWidgetSize();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to update the widget size to WidgetCallShowManager Class for making new decision.
     */
    private void updateWidgetSize() {
        TraceLog.entryLog();
        if (mWidgetCallShowManager != null) {
            mWidgetCallShowManager.updateWidgetSize(mWidgetId, mWidgetsize);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.RECENT_CALL_SHOW_MANAGER_IS_NULL_AT_SIZE_UPDATE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to un subscribe the WidgetCallShowManager Class.
     */
    private void unsubscribeWidgetCallShowingManager() {
        TraceLog.entryLog();
        mIsNeedToRegister = false;
        //if widgets have different size, then remove the widget size change listener
        //which is alraedy initiated while the registration of widget.
        if (!mIsWidgetHasUniqueSize) {
            removeWidgetSizeChangeListener();
        }
        if (mWidgetCallShowManager != null) {
            mWidgetCallShowManager.unregister(mWidgetId, mIsWidgetHasUniqueSize);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.RECENT_CALL_SHOW_MANAGER_IS_NULL_AT_UN_SUBSCRIPTION);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to remove the widget size change listener from observing size variation.
     */
    void removeWidgetSizeChangeListener() {
        TraceLog.entryLog();
        View recentWidgetView = getView();
        if (recentWidgetView != null) {
            recentWidgetView.getViewTreeObserver().removeOnGlobalLayoutListener(mWidgetSizeChangeListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update the UI based on call screen showing decision
     */
    private void updateUi() {
        TraceLog.entryLog();
        if (mUiUpdatingHandler != null) {
            mUiUpdatingHandler.removeCallbacks(mUpdateRunnable);
            mUiUpdatingHandler.post(mUpdateRunnable);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override method used to inform about the call showing decisions.
     */
    @Override
    public void onUpdateCallShowDecisions(Map<String, Boolean> decisions) {
        TraceLog.entryLog();
        if (decisions.get(mWidgetId) != null) {
            mCallShow = decisions.get(mWidgetId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Call showing decision in Recent widget :   " + mWidgetId + " is  " + mCallShow);
            mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_CALL_SHOWING_DECISION, mWidgetId + " : " + mCallShow);
            updateUi();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.UCSDRWF_WIDGET_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to find the widget size and register the widget in manager class.
     */
    private void findWidgetSizeAndSubscribe(View view) {
        TraceLog.entryLog();
        view.post(() -> {
            if (getActivity() != null && getActivity().getResources() != null) {
                DisplayMetrics displayMetrics = getActivity().getResources().getDisplayMetrics();
                float dpHeight = displayMetrics.heightPixels / displayMetrics.density;
                float dpWidth = displayMetrics.widthPixels / displayMetrics.density;
                double pTotal = dpHeight * dpWidth;
                int width = view.getWidth();
                int height = view.getHeight();
                float cTotal = (float) (width * height);
                float percentage;
                //finding the widget size in percentage out of whole screen size.
                if (pTotal != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                    percentage = (float) ((cTotal * PhoneHmiConstants.DEFAULT_VALUE_HUNDRED) / pTotal);
                    mWidgetsize = percentage;
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Widget Id :  " + mWidgetId + " Widget Size  " + mWidgetsize);
                    mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_SIZE, mWidgetId + " : " + mWidgetsize);
                    subscribeWidgetCallShowingManager();
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to initimate  that widget visibility changed true.
     */
    private void widgetVisibileToUser() {
        //need to ensure the fargment already in resumed state,Because setUserVisibleHint()
        //will trigger additionaly at the time of creation of fragment
        if (isResumed()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Subscription through setUserVisibleHint : " + mWidgetId);
            mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_SUBSCRIPTION_VIA_USER_VISIBLE_HINT, mWidgetId);
            mIsNeedToRegister = true;
            //if widgets has unique size then there is no need to find the widget size,
            // just register the widget in manager class
            if (mIsWidgetHasUniqueSize) {
                subscribeWidgetCallShowingManager();
            } else {
                //first need to find out the  widget size and then after need to register the same
                View recentWidgetView = getView();
                if (recentWidgetView != null) {
                    findWidgetSizeAndSubscribe(recentWidgetView);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.WVU_RWF_VIEW_NULL);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.WVU_RWF_IS_RESUMED_FALSE);
        }
    }

    /**
     * @brief Method used to initimate  that widget visibility changed to false.
     */
    private void widgetNotVisibileToUser() {
        //need to ensure the fargment already in resumed state,Because setUserVisibleHint()
        //will trigger additionaly at the time of creation of fragment
        if (isResumed()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Unsubscription through setUserVisibleHint : " + mWidgetId);
            mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_UNSUBSCRIPTION_VIA_USER_VISIBLE_HINT, mWidgetId);
            unsubscribeWidgetCallShowingManager();
        } else {
            //do nothing
        }
    }

    /**
     * @brief Method to check whether active provided deviceId s active or not
     * @param deviceId : Device id
     * @return Boolean : isactive device or not
     */
    private boolean isActiveDevice(String deviceId) {
        boolean isActiveDevice = false;
        if (deviceId != null && mActiveDeviceId != null && deviceId.equals(mActiveDeviceId)) {
            isActiveDevice = true;
        }
        return isActiveDevice;
    }

    /**
     * @brief Method to handle disable and enable WidgetHeader
     * @param eCallStatus : represents the E call status
     */
    private void handleWidgetHeader(int eCallStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_HEADER_TEXTVIEW, eCallStatus);
        if (mTextViewWidgetHeader != null) {
            if (eCallStatus == DeviceConstants.EPhoneCallStatus.STARTED) {
                mTextViewWidgetHeader.setAlpha(mDisableText);
                mTextViewWidgetHeader.setSoundEffectsEnabled(false);
            } else {
                mTextViewWidgetHeader.setAlpha(mEnableText);
                mTextViewWidgetHeader.setSoundEffectsEnabled(true);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mTextViewWidgetHeader is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_RECENT_WIDGET_FRAGMENT_MTEXTVIEWWIDGETHEADER_NULL);
        }
        TraceLog.exitLog();
    }

}