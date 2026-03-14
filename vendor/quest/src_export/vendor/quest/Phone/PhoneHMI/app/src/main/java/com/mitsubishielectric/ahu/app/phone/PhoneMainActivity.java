/**
 * @file      PhoneMainActivity.java
 * @brief     Launcher activity of Phone application
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.common.HistoricalData;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.notifications.INotificationCenterManager;
import com.mitsubishielectric.ahu.app.phone.notifications.NotificationCenterManager;
import com.mitsubishielectric.ahu.app.phone.presentation.PhoneHMIManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPersonalAccountPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PersonalAccountPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.CallBackgroundActiveListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IncomingCallGrayOut;
import com.mitsubishielectric.ahu.app.phone.presentation.view.LoadingFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.PhoneFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.imageloader.ImageThreadLoader;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief The activity view phone application.
 */
public class PhoneMainActivity extends BaseActivity implements CallBackgroundActiveListener,
        IncomingCallGrayOut, IWidgetLoadingScreenObserver {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * instance of Intent variable.
     */
    private static Intent sIntent = null;

    /**
     * instance of PhoneMainActivity
     */
    private static PhoneMainActivity sInstance;

    /**
     * Constant value for Tracelog message.
     */
    private static final String CHECK_TRIGGER_PROJECTION_POPUP = "checkAndTriggerProjectionSecondaryPopup ";

    /**
     * instance of KeyboardListener
     */
    private static IKeyboardListener sKeyboardListener;

    /**
     * instance of KeyboardListener
     */
    private static IKeyboardListener sAbcKeyboardListener;

    /**
     * context of PhoneMainActivity
     */
    private static Context sAppContext;
    /**
     * Flag used in displayApkVersion method.
     * used as a parameter for getPackageInfo() method.
     */
    private static final int PACKAGE_INFO_DEFAULT_FLAG = 0;

    /**
     * @brief Instance of PhoneFragment
     */
    private PhoneFragment mPhoneFragment;
    /**
     * Instance of StatusBarManager.
     */
    private StatusBarManager mStatusBarManager;
    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of timer.
     */
    private Timer mTimer;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Variable used to denote the initialization pending status
     */
    private boolean mIsViewInitializationPending = false;

    /**
     * Background call image
     */
    private ImageView mSingleCallBackground;
    private ImageView mMultiActiveCallBackground;
    private ImageView mMultiHoldCallBackground;
    private LinearLayout mMultiCallBackground;
    private FrameLayout mIncomingCallBackgroundGrayout;

    /**
     * Instance of BroadcastReceiver.
     */
    private BroadcastReceiver mThemeChangeReceiver;

    /**
     * Instance of IRootUpdater.
     */
    private ArrayList<IRootUpdater> mCallbackList = new ArrayList<>();

    /**
     * Presenter class of PersonalAccountPresenter
     */
    private IPersonalAccountPresenter mPersonalAccountPresenter;

    /**
     * NotificationCenterManager Instance
     */
    private INotificationCenterManager mNotificationCenterManager;

    /**
     * Variable used to denote the show status.
     */
    private boolean mPhoneModuleActiveStatus;

    /**
     * Presenter of DeviceDetails.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IPopupServicePresenter
     */
    private IPopupServicePresenter mPopupServicePresenter;

    /**
     * Instance of RelativeLayout
     */
    private RelativeLayout mPhoneActivityLayout;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Instance of StatusBarSupport
     */
    private StatusBarSupport mStatusBarSupport;

    /**
     * Instance of PhoneMenuBarSupport.
     */
    private PhoneMenuBarSupport mPhoneMenuBarSupport;

    /**
     * Instance of PhoneHMIManager.
     */
    private PhoneHMIManager mPhoneHmiManager;

    /**
     * Variable to store status of earlyAppStarted.
     */
    private boolean mIsAppEarlyStarted = false;

    /**
     * Variable that checks whether the caller image is already displayed or not
     */
    private boolean mCallerImageDisplayed = false;

    /**
     * Instance of LoadingFragment.
     */
    private LoadingFragment mLoadingFragment = new LoadingFragment();

    /**
     * @brief Method used to receive Secondary popup event from GL.
     */
    private BroadcastReceiver mSecondaryPopupEventReceiver = new BroadcastReceiver() {
        /**
         * @brief OnReceive of receiver
         * @param context : Context
         * @param intent : Intent
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            /*CACDF-117819: Moved the resetting of module switch variable from onResume to onReceive
            so that it will be reset only when Phone icon in menubar is pressed*/
            if (mPhoneFragmentPresenter != null) {
                //CACAQ-9706 : Set last module Package name as Phone package by default.
                mPhoneFragmentPresenter.setHighlightedModulePackageName(PhoneHmiConstants.PHONE_PACKAGE);
                mPhoneFragmentPresenter.setIsModuleSwitch(false);
                // CACDF-137355 : Fix for closing PU0351 (Emergency edit number popup) on clicking
                // phone menu icon if PU0351 active and same for contact info,
                // device inquire screen
                mPhoneFragmentPresenter.dismissDialogFragment();
            }
            //CACDF-72016 : set fake highlight during CL.
            if (isCarLifeActivityShowing()) {
                ProjectionDetailsPresenter
                        .getInstance().closeCarLifeActivity();
                //Starting phone activity.
                Intent activityIntent = new Intent();
                activityIntent.setClass(getApplicationContext(), PhoneMainActivity.class);
                activityIntent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(activityIntent);
            }

            if (intent != null && intent.hasExtra(PhoneHmiConstants.SECONDARY_POPUP_EXTRA)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "SecondaryPopupEventReceiver intent :: " + intent.toString());
                sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_ON_RECEIVE_VALUE,
                        intent.toString());
                //CACAQ-9007 - Show Projection secondary popup when user clicked phone icon
                // when module is in foreground.
                if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(context
                        .getApplicationContext()) && !mLoadingFragment.getIsActive()) {
                    checkAndTriggerProjectionSecondaryPopup();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Not 8.4/10.1 variant");
                    sLogUtility.info(PhoneHmiLogIds.PMA_NOT_EXPECTED_VARIANT);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "SecondaryPopupEventReceiver intent null");
                sLogUtility.warn(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_ON_RECEIVE_NULL);
            }
        }
    };

    /**
     * @brief Receiver class used to handle broadcasts from external service.
     */
    private BroadcastReceiver mEsmBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            fwServiceCrashReceiver(intent);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Constructor to initialize the instance
     */
    public PhoneMainActivity() {
        sInstance = this;
        PhoneFragmentPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief method to receives FW app crash intent
     * @param intent : intent
     */
    private void fwServiceCrashReceiver(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                if (intent.hasExtra(Const.POPUP_SERVICE)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent has POPUP_SERVICE");
                    sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_FRAG_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.POPUP_SERVICE);
                    IBinder binder = bundle.getBinder(Const.POPUP_SERVICE);
                    if (mPopupServicePresenter != null) {
                        mPopupServicePresenter.setPopupServiceBinder(sAppContext, binder);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "FW_Crash PopupServicePresenter Null");
                        sLogUtility.warn(PhoneHmiLogIds.PMA_FW_CRASH_POPUP_SERVICE_PRESENTER_NULL);
                    }
                }

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bundle received : null");
                sLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_FRAG_FW_SRV_CRASH_RCVD_BUNDLE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Intent received: null");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_FRAG_FW_SRV_CRASH_RCVD_INTENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether CL activity is showing or not.
     * @return status : CL screen show status.
     */
    private boolean isCarLifeActivityShowing() {
        TraceLog.entryLog();
        boolean status = false;
        if (ProjectionDetailsPresenter.getInstance().getClScreenShowStatus()) {
            status = true;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "isCarLifeActivityShowing status:: " + status);
        sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_CL_SHW_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method invoked when loading screen is dismissed.
     */
    @Override
    public void onDismissLoadScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Loading scren dismissed");
        sLogUtility.info(PhoneHmiLogIds.DISMISS_LOADING_IN_ACTIVITY);
        mIsAppEarlyStarted = true;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                sLogUtility.info(PhoneHmiLogIds.PH_PHONE_MAIN_ACTIVITY_ON_DISMISS_LOADING,
                        mIsViewInitializationPending);
                //view gets initialized only if earlyAppServiceStarted() is true.
                if (mIsViewInitializationPending) {
                    initializeView();
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Used for background processing for notifyItemChanged.
     */
    public class NotifyRunnable implements Runnable {

        /**
         * @brief Used for refreshing the data set.
         */
        @Override
        public void run() {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_RUNNABLE_ENTRY);
            PhoneMainActivity.this.startRootUpdate();
        }
    }

    /**
     * @brief To get the context of the Main Activity
     */
    public static Context getAppContext() {
        return sAppContext;
    }

    /**
     * @brief To get the listener of the Main Activity
     * @param listener : Instance of listener.
     */
    public static void setKeyboardListener(IKeyboardListener listener) {
        sKeyboardListener = listener;
    }

    /**
     * @brief To get the listener of the Main Activity
     * @param listener : Instance of listener.
     */
    public static void setAbcKeyboardListener(IKeyboardListener listener) {
        sAbcKeyboardListener = listener;
    }

    /**
     * @brief To get the listener of the Main Activity
     * @return IKeyboardListener : Return instance of IKeyboardListener
     */
    public static IKeyboardListener getKeyboardListener() {
        return sKeyboardListener;
    }

    /**
     * @brief To get the listener of the Main Activity
     * @return IKeyboardListener : Return instance of IKeyboardListener
     */
    public static IKeyboardListener getAbcKeyboardListener() {
        return sAbcKeyboardListener;
    }

    /**
     * @brief This Overridden function is called to have the activity instantiate its user interface
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        sLogUtility.info(PhoneHmiLogIds.PH_MAIN_ACTIVITY_ON_CREATE);
        sAppContext = getApplicationContext();
        setContentView(R.layout.activity_phone);
        if (getWindow() != null) {
            //CACDF-69172 : fix for dnd shrink issue while keyboard displaying in custom auto reply message
            getWindow().setSoftInputMode(WindowManager.LayoutParams
                    .SOFT_INPUT_ADJUST_NOTHING);
            if (getWindow().getDecorView() != null) {
                getWindow().getDecorView().setOnApplyWindowInsetsListener((v, insets) ->
                        insets.replaceSystemWindowInsets(PhoneHmiConstants.CONSTANT_ZERO,
                                PhoneHmiConstants.CONSTANT_ZERO, PhoneHmiConstants.CONSTANT_ZERO,
                                PhoneHmiConstants.CONSTANT_ZERO));
            }
        }
        registerEsmFwReceiver();
        initStatusBarSupport(sAppContext);
        mPhoneHmiManager = PhoneHMIManager.getInstance(sAppContext);
        registerSecondaryPopupReceiver();
        if (mPhoneHmiManager != null) {
            mIsAppEarlyStarted = mPhoneHmiManager.isAppEarlyStarted();
            sLogUtility.info(PhoneHmiLogIds.EARLY_APP_STARTED_IN_MAIN_ACTIVITY_ONCREATE,
                    "mIsAppEarlyStarted:" + mIsAppEarlyStarted);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsAppEarlyStarted in onCreate"
                    + mIsAppEarlyStarted);
        }
        /*if mIsAppEarlyStarted is true,view is initialized else loading is displayed*/
        if (mIsAppEarlyStarted) {
            initializeViewOnCreate();
            mIsViewInitializationPending = false;
        } else {
            //To ensure that loading fragment is not active when display loading is called.
            if (!mLoadingFragment.getIsActive()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Loading screen not active !!!!");
                displayLoading();
                sLogUtility.info(PhoneHmiLogIds.LOADING_SCREEN_IS_ACTIVE);
            }
            mIsViewInitializationPending = true;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Loading screen showing !!!!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to register ESM FwService Receiver.
     */
    private void registerEsmFwReceiver() {
        TraceLog.entryLog();
        IntentFilter intent = new IntentFilter();
        intent.addAction(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        intent.addAction(Const.ESM_REBOOT_ACTION_INTENT);
        sAppContext.registerReceiver(mEsmBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES,
                null);
        sLogUtility.info(PhoneHmiLogIds.PH_MAIN_ACTIVITY_REGISTER_FW_CRASH_RECEIVER);
        TraceLog.exitLog();
    }

    /**
     * @brief This method to unregister ESM FwService Receiver.
     */
    private void unRegisterEsmFwReceiver() {
        TraceLog.entryLog();
        if (sAppContext != null && mEsmBroadcastReceiver != null) {
            sLogUtility.info(PhoneHmiLogIds.PH_MAIN_ACTIVITY_UNREGISTER_FW_CRASH_RECEIVER);
            sAppContext.unregisterReceiver(mEsmBroadcastReceiver);
        } else {
            TraceLog.log(PhoneHmiConstants.TAG, "mEsmBroadcastReceiver object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Android lfe cycle function.
     * @param outState : object of Bundle
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        sLogUtility.info(PhoneHmiLogIds.PH_MAIN_ACTIVITY_ON_SAVE_INSTANCE_STATE);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "onSaveInstanceState bundle size" + outState.size());
        outState.clear();
    }

    /**
     * @brief This is an overridden method called when the Activity start.
     */
    @Override
    protected void onStart() {
        super.onStart();
        sLogUtility.info(PhoneHmiLogIds.PH_MAIN_ACTIVITY_ON_START);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ph main activity onstart");
        if (mPhoneHmiManager != null) {
            mPhoneHmiManager.register(this);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mPhoneHmiManager registered in main activity");

        } else {
            sLogUtility.warn(PhoneHmiLogIds.MAIN_ACTIVITY_HMI_MANAGER_NULL_INSTANCE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneHmiManager is null");
        }
    }

    /**
     * @brief Method used to initialize home support
     * @param context : Instance of Context
     */
    private void initStatusBarSupport(Context context) {
        TraceLog.entryLog();
        if (context != null && mStatusBarSupport == null) {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_STATUS_BAR_INIT);
            StatusBarSupport.init(getApplicationContext());
            StatusBarSupport.getInstance(statusBarSupport -> mStatusBarSupport = statusBarSupport);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "context is null or mStatusBarSupport not null");
        }
        TraceLog.exitLog();
    }

    /**
     *@brief This  function is called when a theme change occurs.
     */
    private void onThemeChanged() {
        TraceLog.entryLog();
        NotifyRunnable themeChangedRunnable = new NotifyRunnable();
        mHandler.post(themeChangedRunnable);
        TraceLog.exitLog();
    }


    /**
     *@brief This  function is called to update the root view when a theme change occurs.
     */
    private void startRootUpdate() {
        TraceLog.entryLog();
        sLogUtility.warn(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_START_ROOT_UPDATE_ENTRY);
        if (!mCallbackList.isEmpty()) {
            for (int i = PhoneHmiConstants.FOR_LOOP_INITIAL_VALUE; i < mCallbackList.size(); i++) {
                if (mCallbackList.get(i) != null) {
                    mCallbackList.get(i).onRootViewUpdate();
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PMS_SRU_INTERFACE_LIST_EMPTY);
        }
    }

    /**
     * @brief : Method to cancel existing notification on click
     * @param intent : Instance of intent.
     */
    private void checkAndCancelNotification(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            Bundle bundle = intent.getBundleExtra(PhoneHmiConstants.CONST_NOTIFICATION_EXTRA);
            if (bundle != null) {
                int notificationId = bundle.getInt(PhoneHmiConstants.BUNDLE_NOTIFICATION_ID,
                        PhoneHmiConstants.DEVICE_INDEX_ZERO);
                String deviceId = bundle.getString(PhoneConstants.MissedCallNotification
                        .KEY_DEVICE_ID);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "NOTIFICATION ID - "
                        + notificationId + "device id : " + deviceId);
                sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_CANCEL_NOTIFICATION_ID,
                        notificationId);
                sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_CANCEL_NOTIFICATION_DEVICE_ID,
                        deviceId);
                if (mNotificationCenterManager != null) {
                    mNotificationCenterManager.cancelNotification(notificationId, deviceId);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.PMS_CACN_NTFCTN_MNGR_NULL);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PMS_CACN_BUNDLE_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle new intents to an activity
     * @param intent : represents new intent.
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        TraceLog.entryLog();
        if (intent != null && intent.hasExtra(PhoneHmiConstants.CONST_NOTIFICATION_EXTRA)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "NOTIFICATION - "
                    + intent.getBundleExtra(PhoneHmiConstants.CONST_NOTIFICATION_EXTRA));
            checkAndCancelNotification(intent);
            setCustomIntent(intent);
        } else if (intent != null && (intent.hasExtra(PhoneHmiConstants.EXTRA_STATUS)
                || intent.hasExtra(PhoneHmiConstants.EXTRA_NO_PROJECTION_DEVICE))) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_NEW_INTENT_STATUS,
                    intent.getExtras().toString());
            setCustomIntent(intent);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "OnNewIntent CustomIntent NULL");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_NEW_INTENT_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show projection secondary popup when phone is in foreground.
     */
    private void checkAndTriggerProjectionSecondaryPopup() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                CHECK_TRIGGER_PROJECTION_POPUP
                + "Menubar click received");
        if (isPhoneScreenShowing()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    CHECK_TRIGGER_PROJECTION_POPUP
                    + "PhoneScreen showing..");
            sLogUtility.info(PhoneHmiLogIds.PMA_PHONE_SCREEN_SHOWING);
            if (mPhoneFragment != null) {
                mPhoneFragment.checkAndShowProjectionSecondaryPopup();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        CHECK_TRIGGER_PROJECTION_POPUP
                        + "mPhoneFragment null");
                sLogUtility.info(PhoneHmiLogIds.PMA_PHONE_FRAGMENT_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    CHECK_TRIGGER_PROJECTION_POPUP
                    + "PhoneScreen not showing..");
            sLogUtility.warn(PhoneHmiLogIds.PMA_PHONE_SCREEN_NOT_SHOWING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the instance of PhoneMainActivity
     * @return sInstance : Return the sInstance value
     */
    public static PhoneMainActivity getInstance() {
        return sInstance;
    }

    /**
     * @brief Method used to receive the get sIntent.
     * @return Intent : Current intent received on broadcast receiver.
     */
    public static Intent getCustomIntent() {
        if (sIntent != null && sIntent.getExtras() != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Intent:getCustomIntent" + sIntent.getExtras().toString());
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "Intent:getCustomIntent is NULL");
        }
        return sIntent;
    }

    /**
     * @brief Method used to receive the set sIntent.
     * @param intent : Current intent received on broadcast receiver.
     */
    public static void setCustomIntent(Intent intent) {
        sIntent = intent;
        if (sIntent != null && sIntent.getExtras() != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Intent:setCustomIntent" + sIntent.getExtras().toString());
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "Intent:setCustomIntent is NULL");
        }
    }

    /**
     * @brief Activity life cycle method onStop.
     */
    @Override
    protected void onStop() {
        super.onStop();
        sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_ON_STOP);
        if (mPhoneHmiManager != null) {
            mPhoneHmiManager.unRegister(this);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mPhoneHmiManager unregistered in main activity");
        }
        //CACDF-91075 : removed black screen behavior introduced as part of CACDF-59177.
        Intent customIntent = getCustomIntent();
        if (customIntent != null && customIntent.hasExtra(PhoneHmiConstants.EXTRA_WIDGET)) {
            customIntent.removeExtra(PhoneHmiConstants.EXTRA_WIDGET);
        }
        ImageThreadLoader.getInstance().clearTasks(false);
        // CACDF-32893: Moved popup close from onPause to onStop since onPause is triggered unexpectedly from PF
        handleOnPauseEventForPopups();
        // CACDF-147665 : removing call background on module switch.
        removeBackgroundImage();
    }

    /**
     * @brief Life cycle method onResume.
     */
    @Override
    protected void onResume() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PHONE_MAIN_ACTIVITY_ON_RESUME_START);
        super.onResume();
        //CACDF-122935:Phone module showing status set as true in onResume
        // to avoid the variable reset issue.
        mDeviceDetailsPresenter.setPhoneScreenShowing(true);
        setPhoneScreenShowing(true);
        if (mPhoneHmiManager == null) {
            mPhoneHmiManager = PhoneHMIManager.getInstance(sAppContext);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneHmiManager is not null in OnResume");
        }
        mIsAppEarlyStarted = mPhoneHmiManager.getEarlyAppStatusFromVehicle();
        if (mIsAppEarlyStarted) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mIsAppEarlyStarted in onResume " + mIsAppEarlyStarted);
            sLogUtility.info(PhoneHmiLogIds.PH_PHONE_MAIN_ACTIVITY_ON_RESUME_INIT_PENDING,
                    mIsViewInitializationPending);
            //view gets initialized only if earlyAppServiceStarted() is true.
            if (mIsViewInitializationPending) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mIsViewInitializationPending in onResume " + mIsViewInitializationPending);
                initializeView();
            } else {
                initializeViewOnResume();
            }
        } else {
            if (!mLoadingFragment.getIsActive()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Loading screen not active !!!!");
                displayLoading();
            }
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Loading screen showing onresume !!!!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle unwanted onResume trigger.
     */
    private void handleOnPauseTimerForSecondaryPopup() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PMA handleOnPauseTimerForSecondaryPopup entry:");
        sLogUtility.info(PhoneHmiLogIds.PMA_TIMER_CANCEL);
        if (mTimer != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PMA timer cancelled from onPause:");
            sLogUtility.info(PhoneHmiLogIds.PMA_TIMER_CANCEL);
            mTimer.cancel();
            mTimer.purge();
        }
        //Timer will start when onPause event triggers. If it's a quick switch
        //between modules, then onActivePhone trigger will be ignored.
        mTimer = new Timer();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                //CACAQ-9007 : update caret icon based on phone module active status.
                PhoneMenuBarSupport.getInstance(getApplicationContext())
                        .onActivePhoneChangedForCaretIcon();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PMA timer executed:");
                sLogUtility.info(PhoneHmiLogIds.PMA_TIMER_EXECUTED);
            }
        };
        mTimer.schedule(task, PhoneHmiConstants.ON_RESUME_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Life cycle method onPause.
     */
    @Override
    protected void onPause() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PHONE_MAIN_ACTIVITY_ON_PAUSE_START);
        super.onPause();
        mDeviceDetailsPresenter.setPhoneScreenShowing(false);
        setPhoneScreenShowing(false);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPause:mIsAppEarlyStarted :"
                + mIsAppEarlyStarted);
        if (mIsAppEarlyStarted) {
            if (mPhoneFragment != null) {
                mPhoneFragment.setPhoneModuleActive(false);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onPause:mPhoneFragment is null");
            }
            handleOnPauseTimerForSecondaryPopup();
            mDeviceDetailsPresenter.registerForTuneKnobEvents(false);
            sLogUtility.info(PhoneHmiLogIds.PH_PHONE_MAIN_ACTIVITY_ON_PAUSE_END);
            if (sKeyboardListener != null) {
                sKeyboardListener.onKeyboardPause();
            }
            if (sAbcKeyboardListener != null) {
                sAbcKeyboardListener.onKeyboardPause();
            } else {
                sLogUtility.info(PhoneHmiLogIds.PH_PHONE_MAIN_ACTIVITY_ON_PAUSE_ABC_LISTENER_NULL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sAbcKeyboardListener is null");
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_ON_PAUSE_IS_EARLY_APP_STARTED,
                    mIsAppEarlyStarted);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set phone screen showing status.
     * @param status : showing status.
     */
    private void setPhoneScreenShowing(boolean status) {
        TraceLog.entryLog();
        mPhoneModuleActiveStatus = status;
        sLogUtility.info(PhoneHmiLogIds.PH_MAIN_ACTIVITY_SET_PHONE_MODULE_ACTIVE_STATUS, status);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setPhoneScreenShowing :"
                + mPhoneModuleActiveStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether the phone module is showing or not.
     * @return boolean : Status for showing the screen.
     */
    public boolean isPhoneScreenShowing() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen show status : " + mPhoneModuleActiveStatus);
        sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_SCREEN_SHOW_STATUS, mPhoneModuleActiveStatus);
        return mPhoneModuleActiveStatus;
    }

    /**
     * @brief Method used to check and handle popup when onPause event happens.
     */
    private void handleOnPauseEventForPopups() {
        TraceLog.entryLog();
        PopupServicePresenter.getInstance(getApplicationContext()).cancelAllPopups();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Phone Fragment to the view.
     */
    private void addBaseFragment() {
        TraceLog.entryLog();
        mPhoneFragment = new PhoneFragment();
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(PhoneHmiConstants.EXTRA_WIDGET)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "" + intent
                    .getBundleExtra(PhoneHmiConstants.EXTRA_WIDGET)
                    .get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE));
            mPhoneFragment.setArguments(intent.getBundleExtra(PhoneHmiConstants.EXTRA_WIDGET));
        }
        sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_BASE_FRAGMENT_ADDED);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mLoadingFragment.getIsActive()"
                + mLoadingFragment.getIsActive());
        fragmentTransaction.replace(R.id.frame_layout_base_container, mPhoneFragment)
                .commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to display loading to the view.
     */
    private void displayLoading() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.ENABLE_LOADING_IN_ACTIVITY);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.add(R.id.frame_layout_base_container,
                mLoadingFragment).commitNowAllowingStateLoss();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to initialize and get stored personal account data.
     */
    private void initializePersonalAccountData() {
        TraceLog.entryLog();
        if (mPersonalAccountPresenter != null) {
            mPersonalAccountPresenter.getPersonalAccountPhoneData();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PMS_IPAD_PRSNL_ACCNT_PRSNTR_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mPersonalAccountPresenter is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method reads the apk version name and writes it to Logcat.
     */
    private void displayApkVersion() {
        TraceLog.entryLog();
        try {
            PackageInfo packageInfo = this.getPackageManager().getPackageInfo(getPackageName(),
                    PACKAGE_INFO_DEFAULT_FLAG);
            if (packageInfo != null) {
                String versionName = packageInfo.versionName;
                String packageName = packageInfo.packageName;
                sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_VERSION, "Version - " + packageName + " : "
                        + versionName);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Version - " + packageName + " : "
                        + versionName);
            } else {
                sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_VERSION_READ_FAILED);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Failed to read Package name and Version");
            }
        } catch (PackageManager.NameNotFoundException e) {
            sLogUtility.error(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_VERSION_DISPLAY_EXCEPTION,
                    "Package Name Not Found Exception");
            TraceLog.exceptionLog("Exception in displayApkVersion ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when the window focus is changed
     * @param hasFocus : Whether the window now has focus.
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        TraceLog.entryLog();
        super.onWindowFocusChanged(hasFocus);
        sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_FOCUS_STATUS, hasFocus);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Has focus =" + hasFocus);
        if (!hasFocus) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_NO_FOCUS);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No focus on activity");
            if (mPhoneBookPresenter != null && mStatusBarManager != null) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PMS_OWFC_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PhoneMainActivity mPhoneBookPresenter/mStatusBarManager is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set image background for single call
     * @param backgroundImage : Background image to be set for single call
     */
    @Override
    public void displayBackgroundImageSingleCall(@Nullable Bitmap backgroundImage) {
        TraceLog.entryLog();
        if (!mPhoneFragmentPresenter.getDmInForegroundStatus()) {
            // CACDF-147665 - added condition for not to set status bar transparent if caller image are null
            if (mStatusBarSupport != null && backgroundImage != null
                    && mPhoneFragmentPresenter.getPhoneModuleActiveStatus()) {
                mStatusBarSupport.setStatusBarStyle(PhoneHmiConstants.THEME_TRANSPARENT);
            }
            if (!mIsViewInitializationPending) {
                sLogUtility.info(PhoneHmiLogIds.PH_PMA_SINGLE_IMAGE);
                mSingleCallBackground.setVisibility(View.VISIBLE);
                mSingleCallBackground.setImageBitmap(backgroundImage);
                mMultiCallBackground.setVisibility(View.GONE);
                mCallerImageDisplayed = true;
            } else {
                sLogUtility.info(PhoneHmiLogIds.PH_DBISC_VIEWS_NOT_INITIALIZED);
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.PH_PMA_DM_IS_ACTIVE,
                    "SingleCall " + "mCallerImageDisplayed: " + mCallerImageDisplayed);
            if (mCallerImageDisplayed) {
                removeBackgroundImage();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set image background
     * @param bgImageActive : Background image to be set for active area in multi call
     * @param bgImageHold   : Background image to be set for hold area in multi call
     */
    @Override
    public void displayBackgroundImageMultiCall(@Nullable Bitmap bgImageActive, @Nullable Bitmap bgImageHold) {
        TraceLog.entryLog();
        if (!mPhoneFragmentPresenter.getDmInForegroundStatus()) {
            // CACDF-147665 - added condition for not to set status bar transparent if caller images are null
            if ((mStatusBarSupport != null) && (bgImageActive != null || bgImageHold != null)
                    && mPhoneFragmentPresenter.getPhoneModuleActiveStatus()) {
                mStatusBarSupport.setStatusBarStyle(PhoneHmiConstants.THEME_TRANSPARENT);
            }
            if (!mIsViewInitializationPending) {
                mSingleCallBackground.setVisibility(View.GONE);
                if ((bgImageActive != null || bgImageHold != null)) {
                    sLogUtility.info(PhoneHmiLogIds.PH_PMA_MULTI_IMAGE);
                    mMultiCallBackground.setVisibility(View.VISIBLE);
                    mMultiActiveCallBackground.setImageBitmap(bgImageActive);
                    mMultiHoldCallBackground.setImageBitmap(bgImageHold);
                    mCallerImageDisplayed = true;
                }
            } else {
                sLogUtility.info(PhoneHmiLogIds.PH_DBIMC_VIEWS_NOT_INITIALIZED);
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.PH_PMA_DM_IS_ACTIVE,
                    "MultiCall " + "mCallerImageDisplayed: " + mCallerImageDisplayed);
            if (mCallerImageDisplayed) {
                removeBackgroundImage();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to remove image background
     */
    @Override
    public void removeBackgroundImage() {
        TraceLog.entryLog();
        if (mCallerImageDisplayed) {
            if (mStatusBarSupport != null) {
                mStatusBarSupport.setStatusBarStyle(PhoneHmiConstants.THEME_DEFAULT);
            }
            //CACDF-152434: : View elements will be null if is is not initialized so checked whether the
            //  view is initialized or not before accessing it.
            if (!mIsViewInitializationPending) {
                mSingleCallBackground.setVisibility(View.GONE);
                mMultiCallBackground.setVisibility(View.GONE);
                mMultiCallBackground.setBackground(null);
                mSingleCallBackground.setImageDrawable(null);
                mMultiActiveCallBackground.setImageDrawable(null);
                mMultiHoldCallBackground.setImageDrawable(null);
                mMultiActiveCallBackground.setBackground(null);
                mMultiHoldCallBackground.setBackground(null);
                mCallerImageDisplayed = false;
                sLogUtility.info(PhoneHmiLogIds.PH_PMA_REMOVE_BG_IMAGE);
            } else {
                sLogUtility.info(PhoneHmiLogIds.PH_VIEWS_NOT_INITIALIZED);
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.PH_REMOVE_BG_IMAGE_CALLER_IMG_NOT_DISPLAYED);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function to be invoked to gray out screen in incoming call
     */
    @Override
    public void displayBackgroundGrayOut() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DISPLAY BACKGROUND");
        Float disableAlpha = PhoneUtilities.getFloatFromId(getApplicationContext(),
                R.dimen.fragment_single_call_alpha_value);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!mIsViewInitializationPending) {
                    mIncomingCallBackgroundGrayout.setVisibility(View.VISIBLE);
                    mIncomingCallBackgroundGrayout.setClickable(true);
                    mIncomingCallBackgroundGrayout.setBackgroundColor(Color.BLACK);
                    mIncomingCallBackgroundGrayout.setAlpha(disableAlpha);
                    mIncomingCallBackgroundGrayout.setFocusable(true);
                    sLogUtility.info(PhoneHmiLogIds.PH_PMA_DISPLAY_BG_GREYOUT);
                } else {
                    sLogUtility.info(PhoneHmiLogIds.PH_DBGO_VIEWS_NOT_INITIALIZED);
                }
            }
        });
    }

    /**
     * @brief Function to be invoked to remove gray out screen in incoming call
     */
    @Override
    public void removeBackgroundGrayOut() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "REMOVE BACKGROUND");
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!mIsViewInitializationPending) {
                    mIncomingCallBackgroundGrayout.setVisibility(View.GONE);
                    sLogUtility.info(PhoneHmiLogIds.PH_PMA_REMOVE_BG_GREYOUT);
                } else {
                    sLogUtility.info(PhoneHmiLogIds.PH_RBGO_VIEWS_NOT_INITIALIZED);
                }
            }
        });
    }

    /**
     * @brief Activity lifecycle for configuration change in our case language change.
     * @param newConfig : configuration for new locale change.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        sLogUtility.warn(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_CONFIGURATION_CHANGED_ENTRY);
        NotifyRunnable configurationRunnable = new NotifyRunnable();
        mHandler.post(configurationRunnable);
        TraceLog.exitLog();
    }

    /**
     * OnDestroy life cycle method
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        sLogUtility.info(PhoneHmiLogIds.PH_MAIN_ACTIVITY_ON_DESTROY);
        unRegisterEsmFwReceiver();
        sLogUtility.terminate();
        if (mStatusBarManager != null) {
            mStatusBarManager.hideCallStatus();
        }
        //CACDF-128338 : Unregister secondary popup event receiver.
        if (getApplicationContext() != null) {
            //Fix added to solve receiving multiple broadcast events notified during
            // tap on Phone icon in menubar.
            getApplicationContext().unregisterReceiver(mSecondaryPopupEventReceiver);
        }
        ImageThreadLoader.getInstance().clearImageCache();
        ImageThreadLoader.getInstance().resetImageLoader();
        //CACDF-165027 : Fix for loading issue after STR
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.resetBindRequestStatus();
        }
    }

    /**
     * @brief Overridden method invoked from Base Activity.
     * @param rootUpdater : Object of IRootUpdater
     */
    @Override
    public void setRootUpdater(IRootUpdater rootUpdater) {
        mCallbackList.add(rootUpdater);
    }

    /**
     * @brief Overridden method invoked from Base Activity.
     * @param rootUpdater : Object of IRootUpdater
     */
    @Override
    public void removeRootUpdater(IRootUpdater rootUpdater) {
        if (rootUpdater != null) {
            mCallbackList.remove(rootUpdater);
        }
    }

    /**
     * @brief Function used to handle onResume
     */
    private void handleOnResume() {
        TraceLog.entryLog();
        mPhoneFragment.setPhoneModuleActive(true);
        // Tune knob is subscribed only if any device is paired or if the current tab is not keypad
        // and top activity is phone.
        String topActivity = PhoneHmiConstants.STRING_EMPTY;
        if (mDeviceDetailsPresenter != null
                && mDeviceDetailsPresenter.getPairedDeviceList().size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            topActivity = mDeviceDetailsPresenter.getTopActivity();
            //CACDF-163791 checking top activity for decide tuneknob subscription
            if (topActivity.equals(PhoneHmiConstants.PHONE_PACKAGE)) {
                boolean registerTuneKnob = PhoneFragmentPresenter.getInstance().getLastViewedTab()
                        != PhoneUtilities.getVariantSpecificKeypadTabId(getAppContext());
                mDeviceDetailsPresenter.registerForTuneKnobEvents(registerTuneKnob);
            } else {
                sLogUtility.info(PhoneHmiLogIds.PMA_TOP_ACTIVITY_IS_NOT_PHONE, topActivity);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for mPhoneBookFragment instance
         */
        private final WeakReference<PhoneMainActivity> mPhoneMainActivity;

        /**
         * @brief Constructor
         * @param phoneMainActivity : PhoneMainActivity instance
         */
        public OnResumeHandler(PhoneMainActivity phoneMainActivity) {
            mPhoneMainActivity = new WeakReference<>(phoneMainActivity);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            PhoneMainActivity phoneMainActivityInstance = mPhoneMainActivity.get();
            if (phoneMainActivityInstance == null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "phoneMainActivityInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.PMS_HM_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            if (type == ON_RESUME) {
                phoneMainActivityInstance.handleOnResume();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Unhandled type");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Interface for keyboard listener.
     */
    public interface IKeyboardListener {
        /**
         * @brief This method will be invoked when Phone main activity entered onPause
         */
        void onKeyboardPause();

        /**
         * Method to dismiss contact search Dialog Fragment
         */
        void dismissDialogFragment();
    }

    /**
     * @method used to register Projection secondary popup
     */
    private void registerSecondaryPopupReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(PhoneHmiConstants.SECONDARY_POPUP_ACTION);
        getApplicationContext().registerReceiver(mSecondaryPopupEventReceiver, intentFilter);
        TraceLog.exitLog();
    }

    /**
     * @method used to dismiss the loading screen and show the normal screen
     */
    public void dismissLoadingScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Loading scren dismissed");
        mIsAppEarlyStarted = true;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                initializeView();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to initialize view.
     */
    private void initializeView() {
        TraceLog.entryLog();
        initializeViewOnCreate();
        mIsViewInitializationPending = false;
        //CACDF-114929:Fix for avoiding phone module active status as true, if package is other than phone.
        String topActivity = PhoneHmiConstants.STRING_EMPTY;
        if (mDeviceDetailsPresenter != null) {
            topActivity = mDeviceDetailsPresenter.getTopActivity();
        }
        if (topActivity.equals(PhoneHmiConstants.PHONE_PACKAGE)) {
            initializeViewOnResume();
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current state:"
                + getLifecycle().getCurrentState());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mISviewInitializationPending in initializeView "
                        + mIsViewInitializationPending);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize view on resume
     */
    private void initializeViewOnResume() {
        TraceLog.entryLog();
        if (mTimer != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PMA timer cancelled from onResume:");
            sLogUtility.info(PhoneHmiLogIds.PMA_TIMER_CANCEL_RESUME);
            mTimer.cancel();
            mTimer.purge();
        }

        //CACAQ-9007 : update caret icon based on phone module active status.
        PhoneMenuBarSupport.getInstance(getApplicationContext()).onActivePhoneChangedForCaretIcon();

        Intent customIntent = getCustomIntent();
        boolean ignoreA2dp = false;
        if (customIntent != null && customIntent.getExtras() != null) {
            sLogUtility.info(PhoneHmiLogIds.PMA_ON_RESUME_CUSTOM_INTENT, customIntent.getExtras().toString());
            if (customIntent.hasExtra(PhoneHmiConstants.NO_PHONE_CONNECTED_POPUP)) {
                Bundle bundle = customIntent.getBundleExtra(PhoneHmiConstants.NO_PHONE_CONNECTED_POPUP);
                if (bundle != null && bundle.containsKey(DeviceConstants.BUNDLE_POPUP_IGNORE_A2DP)) {
                    ignoreA2dp = bundle.getBoolean(DeviceConstants.BUNDLE_POPUP_IGNORE_A2DP, false);
                    sLogUtility.info(PhoneHmiLogIds.PMA_ON_RESUME_IGNORE_A2DP, ignoreA2dp);

                    // unset ignoreA2dp value from intent
                    bundle.remove(DeviceConstants.BUNDLE_POPUP_IGNORE_A2DP);
                    customIntent.putExtra(PhoneHmiConstants.NO_PHONE_CONNECTED_POPUP, bundle);
                    setCustomIntent(customIntent);
                } else {
                    // null bundle or does not contain key
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "null intent or doesn't contain bundle");
                sLogUtility.warn(PhoneHmiLogIds.PMA_ON_RESUME_NO_KEY_IN_INTENT);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "customIntent is null");
            sLogUtility.warn(PhoneHmiLogIds.PMA_ON_RESUME_NULL_CUSTOM_INTENT);
        }

        // CACDF-48936 - Misbehavior in display of No phone connected popup
        // if phone app is lauched from media/vechile/phone service for pairing or devicemanager
        // screen , then no phone connected popup is not expected.
        if (!mPhoneFragment.checkIntentForPairingOrDeviceManager(sIntent)) {
            if (!mPhoneFragment.noPhoneConnectedPopupCheck()) {
                mDeviceDetailsPresenter.noPhoneConnectedPopupCheck(ignoreA2dp);
            }
        } else {
            HistoricalData.setHistoricalDataMap(PhoneHmiConstants
                    .KEY_SHOW_STATUS_OF_NO_PHONE_CONNECTED_SCREEN, true);
        }

        //CACDF-9848 - Registration call is made in main thread
        handleOnResume();
        sLogUtility.info(PhoneHmiLogIds.PH_PHONE_MAIN_ACTIVITY_ON_RESUME_END);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize view on create
     */
    private void initializeViewOnCreate() {
        TraceLog.entryLog();
        mPhoneMenuBarSupport = PhoneMenuBarSupport.getInstance(sAppContext.getApplicationContext());
        if (mPhoneMenuBarSupport != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneMenubarSupport is not null");
            mPhoneMenuBarSupport.initMenubarSupport(false);
        }
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mPhoneActivityLayout = findViewById(R.id.relative_layout_activity_phone);
        mSingleCallBackground = findViewById(R.id.image_view_background_call_single);
        mMultiActiveCallBackground = findViewById(R.id.image_view_background_call_active);
        mMultiHoldCallBackground = findViewById(R.id.image_view_background_call_hold);
        mIncomingCallBackgroundGrayout = findViewById(R.id.frame_layout_incoming_call_grayout);
        mMultiCallBackground = findViewById(R.id.linear_layout_bg_multi_call);
        mPersonalAccountPresenter = PersonalAccountPresenter.getInstance(getApplicationContext());
        mNotificationCenterManager = NotificationCenterManager.getInstance(this);
        initializePersonalAccountData();
        displayApkVersion();
        mStatusBarManager = StatusBarManager.getInstance(this);
        mPopupServicePresenter = PopupServicePresenter.getInstance(this);
        Intent intent = getIntent();
        if (intent != null && (intent.hasExtra(PhoneHmiConstants.EXTRA_STATUS)
                || intent.hasExtra(PhoneHmiConstants.EXTRA_NO_PROJECTION_DEVICE))) {
            sLogUtility.info(PhoneHmiLogIds.PH_PHONE_MAIN_ACTIVITY_ON_CREATE,
                    intent.getExtras().toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " STATUS"
                    + getIntent().getBundleExtra(PhoneHmiConstants.EXTRA_STATUS));
            setCustomIntent(getIntent());
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "intent is null");
        }
        addBaseFragment();
        TraceLog.exitLog();
    }
}
