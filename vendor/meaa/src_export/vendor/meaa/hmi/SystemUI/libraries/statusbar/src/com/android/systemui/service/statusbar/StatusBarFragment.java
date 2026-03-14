/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar;

import android.annotation.SuppressLint;
import android.app.Fragment;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import androidx.annotation.Nullable;
import android.text.TextUtils;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.RemoteViews;

import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.SystemUIApplication;
import com.android.systemui.service.navigationbar.utils.TaskNotificationProvider;
import com.android.systemui.service.statusbar.controller.ISMServiceConnection;
import com.android.systemui.service.statusbar.controller.PersonalAccountManager;
import com.android.systemui.service.statusbar.controller.PersonalAccountManager.PAStatusChangeListener;
import com.android.systemui.service.statusbar.meaastatusbarservice.IMeaaStatusBarService;
import com.android.systemui.service.statusbar.meaastatusbarservice.IShortcutsCallbacks;
import com.android.systemui.service.statusbar.meaastatusbarservice.MeaaStatusBarService;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.android.systemui.service.statusbar.notification.NotificationsStateIconController;
import com.android.systemui.service.statusbar.privacy.PrivacyIconController;
import com.android.systemui.service.statusbar.utils.CarInMotionManager;
import com.android.systemui.service.statusbar.utils.DeviceManagerIntentHelper;
import com.android.systemui.service.statusbar.utils.OnSwipeTouchListener;
import com.android.systemui.service.statusbar.view.StatusBarBackgroundController;
import com.android.systemui.service.statusbar.view.notificationlist.NotificationActivityToggle;
import com.android.systemui.service.statusbar.view.utils.AudioManager;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.DisabledAppsPopupManager;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.DisabledAppsPopupManager.AppCode;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.android.systemui.service.statusbar.StatusBar.Constants.ANTI_THEFT_CLASS_NAME;
import static com.android.systemui.service.statusbar.StatusBar.Constants.ANTI_THEFT_MODE_CALLED_KEY;
import static com.android.systemui.service.statusbar.StatusBar.Constants.ANTI_THEFT_PACKAGE_NAME;
import static com.android.systemui.service.statusbar.StatusBar.Constants.CUSTOM_CLOCK_VIEW;
import static com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.VehicleModel.TIPO;
import static com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.VehicleModel.UNKNOWN;
import static com.android.systemui.service.statusbar.StatusBar.Constants.EXPANDED_ITEM_MIME_TYPE;
import static com.android.systemui.service.statusbar.privacy.PrivacyIconController.ErrorCallbacks;

import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.EXTRA_SELECT_CLOCK_SETTINGS_TAB;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public class StatusBarFragment extends Fragment implements StatusBarStateManager.Callback,
        OnClockSettingsClickListener, NotificationsStateIconController.StateIconCallback {

    public static final String TAG = StatusBarFragment.class.getSimpleName();
    private static final String KEY_FRAGMENT_MODE = "StatusBarFragment_Mode";
    private static final String KEY_ANTI_THEFT_STATE = "AntiTheft_State";
    private static final String APP_DRAWER_PACKAGE_NAME = "com.mitsubishielectric.ahu.appdrawer";
    private static final String KEY_IS_COMFORT_AVAILABLE = "StatusBarFragment_Is_Comfort_Availible";
    private static final String KEY_IS_SHOW_CLOCK = "StatusBarFragment_Is_Show_Clock";

    private final Handler mUIHandler = new Handler(Looper.getMainLooper());
    private StatusBarBackgroundController mStatusBarBackgroundController;
    private StatusBarStateManager mStatusBarStateManager;
    private ClockSettingPopupHelper mClockSettingDialogHelper;
    private IFeatureSetService mFeatureSetService;
    private final ShortcutsCallbacks mShortcutsCallbacks = new ShortcutsCallbacks(this);
    private View mStatusBarContentRootView;
    private View mStatusBarPanelRootView;
    private View mAntiTheftView;
    private FrameLayout mTimeNotificationArea;
    private FrameLayout mDriverNotificationArea;
    private FrameLayout mPassengerNotificationArea;
    private LinearLayout mShortcutsArea;
    private FrameLayout mSystemNotificationArea;
    private FrameLayout mPrivacyIconContainer;
    private FrameLayout mPrivacyContainerView;
    private ImageView mPrivacyIcon;
    private View mAppsItem;
    private View mAppsDivider;
    private View mDraggedView;

    private Drawable mShortcutEditModeBg;
    private boolean mInEditMode;
    private boolean mIsAntiTheftOn;
    private boolean mShowClockLastReceivedValue;
    private boolean mIsGpsErrorPersists = false;
    private Mode mMode = Mode.Normal;
    private ServiceConnection mMeaaStatusBarServiceConnection;
    private IMeaaStatusBarService mMeaaStatusBarService;
    private View mInfoNotificationView;
    private StatusBarFragmentViewsHelper mStatusBarFragmentViewsHelper;
    private StatusBarFragmentShortcutHelper mStatusBarFragmentShortcutHelper;

    private boolean mIsDestroyed;

    private StatusBar.ExpandedStatusBarFragmentProxy mExpandedStatusBarFragmentProxy;

    private PlatformServicesManager mPlatformServicesManager;
    private SystemSettingServiceListener mSystemSettingServiceListener;
    private PlatformServicesManager.ServiceStateChangedCallback mFeatureSetServicePlatformCallback;
    private PlatformServicesManager.ServiceStateChangedCallback mVehicleConfigPlatformCallback;
    private PlatformServicesManager.ServiceStateChangedCallback mSystemSettingsServicePlatformCallback;

    private ISystemSettingServiceInterface mSystemSettingServiceInterface;
    private int mMarketArea = -1;
    private String mVehicleModel = UNKNOWN;
    private View mNormalModeTimeViewPostponed;
    private StatusBarFragmentViewsHelper.OnViewsUpdatedListener mOnViewUpdatedListener;
    private TaskNotificationProvider.TopPackageChangeListener mTopPackageChangeListener =
            this::onTopPackageNameChanged;
    private boolean mIsComfortAvailable;
    private CarInMotionManager mCarInMotionManager;
    private CarInMotionManager.CarInMotionListener mCarInMotionListener;
    private ErrorCallbacks mErrorCallbacks;
    private ISMServiceConnection mISMServiceConnection;
    private boolean mIsDragCanceled;

    private final PAStatusChangeListener mPersonalAccountListener = new PAStatusChangeListener() {
        @Override
        public void onStatusChanged(int status) {
        }

        @Override
        public void onReady(boolean isReady) {
            GLog.d(TAG, "onPersonalAccountReady() newStatus: " + isReady);
            if (isReady) {
                initServicesConnection();
                unsubscribePersonalAccount();
            }
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        GLog.d(TAG, "onCreate() fragment instance = [" + this + "]");
        GLog.d(TAG, "onCreate() called with: savedInstanceState = [" + savedInstanceState + "]");

        mExpandedStatusBarFragmentProxy = SysUiServiceProvider
                .getComponent(getContext(), StatusBar.ExpandedStatusBarFragmentProxy.class);
        mStatusBarPanelRootView = mExpandedStatusBarFragmentProxy.getRootView();

        mPlatformServicesManager = SysUiServiceProvider
                .getComponent(getContext(), PlatformServicesManager.class);
        extractInstanceState(savedInstanceState);
        GLog.d(TAG, "onCreate() AntiTheftOn=" + mIsAntiTheftOn + ",mode=" + mMode);
        init();
        initMeaaStatusBarServiceConnection();
    }

    private void extractInstanceState(Bundle savedInstanceState) {
        GLog.d(TAG, "extractInstanceState() savedInstanceState=" + savedInstanceState);
        if (savedInstanceState != null) {
            final Mode savedMode = (Mode) savedInstanceState.getSerializable(KEY_FRAGMENT_MODE);
            if (savedMode != null) {
                GLog.d(TAG, "extractInstanceState() restore mode: " + mMode);
                mMode = savedMode;
            }
            // TODO: 25.05.21 use ViewModel
            mIsAntiTheftOn = savedInstanceState.getBoolean(KEY_ANTI_THEFT_STATE);
            mIsComfortAvailable = savedInstanceState.getBoolean(KEY_IS_COMFORT_AVAILABLE);
            mShowClockLastReceivedValue = savedInstanceState.getBoolean(KEY_IS_SHOW_CLOCK);
        }
    }

    protected void init() {
        final Context context = getContext().getApplicationContext();
        NotificationsStateIconController.getInstance().addStateIconCallback(this);
        mShortcutEditModeBg = context.getResources().getDrawable(
                R.drawable.status_bar_shortcut_edit_mode, context.getTheme());
        mClockSettingDialogHelper = new ClockSettingPopupHelper(context, this);

        initExpandedStatusBarProxy();
        if (PersonalAccountManager.getInstance().isPersonalAccountReady()) {
            initServicesConnection();
        } else {
            subscribePersonalAccount();
        }
        subscribeTopPackageChanged(context);
    }

    private void subscribePersonalAccount() {
        GLog.d(TAG, "subscribePersonalAccount()");
        PersonalAccountManager.getInstance().subscribeOnPAStatusChanged(mPersonalAccountListener);
    }

    private void unsubscribePersonalAccount() {
        GLog.d(TAG, "unsubscribePersonalAccount()");
        PersonalAccountManager.getInstance().unsubscribeOnPAStatusChanged(mPersonalAccountListener);
    }

    private void initServicesConnection() {
        mUIHandler.post(() -> {
            if (mIsDestroyed) {
                GLog.d(TAG, "initServicesConnection() StatusBarFragment has been destroyed");
                return;
            }
            subscribeFeatureSetService(mPlatformServicesManager);
            initCarInMotion();
            subscribeVehicleConfig(mPlatformServicesManager);
            subscribeSystemSettings(mPlatformServicesManager);
        });
    }

    private void subscribeFeatureSetService(final PlatformServicesManager platformServicesManager) {
        unsubscribeFeatureSetService();
        mFeatureSetServicePlatformCallback = binder -> {
            if (mIsDestroyed) {
                GLog.d(TAG, "subscribeFSS(): StatusBarFragment has been destroyed");
                return;
            }
            GLog.d(TAG, "subscribeFSS(): binder = " + binder);
            if (binder == null) {
                return;
            }
            mFeatureSetService = IFeatureSetService.Stub.asInterface(binder);
            GLog.d(TAG, "Feature set service is ready");
            enableDriverAndPassengerNotificationArea(isComfortAvailable());
        };
        platformServicesManager.subscribeFeatureSetService(mFeatureSetServicePlatformCallback);
    }

    private void unsubscribeFeatureSetService() {
        if (mPlatformServicesManager != null && mFeatureSetServicePlatformCallback != null) {
            mPlatformServicesManager.unsubscribe(mFeatureSetServicePlatformCallback);
        }
        mFeatureSetService = null;
        mFeatureSetServicePlatformCallback = null;
    }

    private void subscribeSystemSettings(final PlatformServicesManager platformServicesManager) {
        unsubscribeSystemSettings();
        mSystemSettingsServicePlatformCallback = binder -> {
            if (mIsDestroyed) {
                GLog.d(TAG, "subscribeSystemSettings: StatusBarFragment has been destroyed");
                return;
            }
            GLog.d(TAG, "Attempt to subscribe to SystemSettingsService " + binder);
            if (binder != null) {
                mSystemSettingServiceInterface = ISystemSettingServiceInterface.Stub.asInterface(binder);
                if (mStatusBarFragmentViewsHelper != null) {
                    mStatusBarFragmentViewsHelper.updateTimeNotificationView();
                }
                readSettings();
                mSystemSettingServiceListener = new SystemSettingServiceListener(StatusBarFragment.this);
                try {
                    mSystemSettingServiceInterface.subscribe(mSystemSettingServiceListener);
                } catch (RemoteException e) {
                    GLog.w(TAG, "Failed to register System Setting Service callback");
                }
            }
        };

        platformServicesManager.subscribeSystemSettingsService(mSystemSettingsServicePlatformCallback);
    }

    private void unsubscribeSystemSettings() {
        if (mSystemSettingServiceInterface != null && mSystemSettingServiceListener != null) {
            try {
                mSystemSettingServiceInterface.unsubscribe(mSystemSettingServiceListener);
            } catch (RemoteException e) {
                GLog.w(TAG, "mSystemSettingServiceListener unregisterCallBack() failed");
            }
            mSystemSettingServiceInterface = null;
            mSystemSettingServiceListener = null;
        }

        if (mPlatformServicesManager != null && mSystemSettingsServicePlatformCallback != null) {
            mPlatformServicesManager.unsubscribe(mSystemSettingsServicePlatformCallback);
            mSystemSettingsServicePlatformCallback = null;
        }
    }

    private void readSettings() {
        GLog.i(TAG, "readSettings");
        if (mSystemSettingServiceInterface == null) {
            GLog.w(TAG, "readSettings return mSystemSettingServiceInterface = null");
            return;
        }
        try {
            int geolocationStatus = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.GEOLOCATION);
            int touchBeepStatus = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP);
            GLog.d(TAG, "GEOLOCATION, value=" + geolocationStatus + ",market=" + mMarketArea);
            activatePrivacyMode(geolocationStatus == 1);
            AudioManager.getInstance().setTouchBeepEnabled(touchBeepStatus == 1);
            GLog.d(TAG, "readSettings TOUCH_SCREEN_BEEP = " + touchBeepStatus);
            GLog.d(TAG, "readSettings GEOLOCATION = " + geolocationStatus);
        } catch (RemoteException e) {
            GLog.w(TAG, "readSettings error = " + e.getLocalizedMessage());
        }
    }

    private void subscribeVehicleConfig(PlatformServicesManager platformServicesManager) {
        unsubscribeVehicleConfig();
        mVehicleConfigPlatformCallback = binder -> {
            GLog.d(TAG, "subscribeVehicleConfigService(): binder = " + binder);
            if (binder == null) {
                return;
            }
            VehicleConfigManager.setReaderBinder(binder);
            VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
            mMarketArea = VehicleConfig.getMarketArea(vehicleConfigManager);
            mVehicleModel = VehicleConfig.getVehicleModel(vehicleConfigManager);
            if (!TIPO.equals(mVehicleModel)) {
                if (mAppsDivider != null) {
                    mAppsDivider.setVisibility(View.VISIBLE);
                }
                if (mAppsItem != null) {
                    mAppsItem.setVisibility(View.VISIBLE);
                    mAppsItem.setOnClickListener(v -> {
                        final Intent intent = getContext().getPackageManager()
                                .getLaunchIntentForPackage(APP_DRAWER_PACKAGE_NAME);
                        GLog.d(TAG, "on Apps item clicked " + intent);
                        if (intent != null) {
                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivityInternal(intent);
                        }
                        mStatusBarStateManager.closeStatusBar();
                    });
                }
            }
            readSettings();
        };
        platformServicesManager.subscribeVehicleConfigService(mVehicleConfigPlatformCallback);
    }

    private void unsubscribeVehicleConfig() {
        if (mPlatformServicesManager != null && mVehicleConfigPlatformCallback != null) {
            mPlatformServicesManager.unsubscribe(mVehicleConfigPlatformCallback);
            mVehicleConfigPlatformCallback = null;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        GLog.d(TAG, "onCreateView() called with: container = [" + container + "]");
        return inflater.inflate(R.layout.meaa_status_bar, container, false);
    }

    @Override
    public void onPause() {
        tryUnSubscribeShortcutsCallbacks();
        mStatusBarFragmentViewsHelper.onPause();
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        trySubscribeShortcutsCallbacks();
        mStatusBarFragmentViewsHelper.onResume();
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        GLog.d(TAG, "onViewCreated()");
        mStatusBarContentRootView = view.findViewById(R.id.status_bar_contents);
        mAntiTheftView = view.findViewById(R.id.antitheft_view);
        mAntiTheftView.setOnClickListener(v -> {
            final Intent antiTheftIntent = new Intent();
            antiTheftIntent.putExtra(ANTI_THEFT_MODE_CALLED_KEY, true);
            antiTheftIntent.setComponent(new ComponentName(ANTI_THEFT_PACKAGE_NAME, ANTI_THEFT_PACKAGE_NAME
                    + "." + ANTI_THEFT_CLASS_NAME));
            antiTheftIntent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startService(antiTheftIntent);
        });
        initUI(view);
        if (mMode == Mode.Projection_CP) {
            setCPCustomViewParams();
        }
        updateModeRelatedViewsIfNeeded();
        if (mIsAntiTheftOn) {
            setAntiTheftViewVisible(true);
        }
        PrivacyIconController.getInstance()
                .subscribeErrorCallbacks(mErrorCallbacks = gpsFailSts -> {
                    GLog.d(TAG, "gpsFailSts: " + gpsFailSts);
                    mIsGpsErrorPersists = gpsFailSts;
                    mPrivacyIcon.setEnabled(!mIsGpsErrorPersists);
                });
        mISMServiceConnection = new ISMServiceConnection(getContext());
        mISMServiceConnection.setScreenStateListener(isVisible -> {
            if (!isVisible) {
                cancelDragAndDrop();
            }
        });
    }

    @Override
    public void onDestroyView() {
        GLog.d(TAG, "onDestroyView()");
        clearViewHelper();
        clearShortcutHelper();
        cancelDragAndDrop();

        if (mStatusBarStateManager != null) {
            mStatusBarStateManager.onDestroy();
        }

        if (mISMServiceConnection != null) {
            mISMServiceConnection.destroy();
            mISMServiceConnection = null;
        }

        switchModeInternal();
        super.onDestroyView();
    }

    private void clearShortcutHelper() {
        if (mStatusBarFragmentShortcutHelper != null) {
            mStatusBarFragmentShortcutHelper.tearDown();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        GLog.d(TAG, "onDestroy() called with fragment instance [" + this + "]");
        mIsDestroyed = true;

        if (mClockSettingDialogHelper != null) {
            mClockSettingDialogHelper.onDestroy();
        }
        mStatusBarStateManager.setCallback(null);

        unsubscribePersonalAccount();
        unsubscribeFeatureSetService();
        unsubscribeSystemSettings();
        unsubscribeVehicleConfig();
        PrivacyIconController.getInstance()
                .unsubscribeErrorCallbacks(mErrorCallbacks);
        mPlatformServicesManager = null;

        NotificationsStateIconController.getInstance().removeStateIconCallback(this);
        tearDownStatusBarServiceConnection();

        destroyExpandedStatusBarProxy();
        mStatusBarFragmentShortcutHelper = null;
        destroyCarInMotion();
        //reset the anti-theft state for get new value with the recreation phase
        //if the fragment is recreated, the state is not set because the previous value is used
        mIsAntiTheftOn = false;
        super.onDestroy();
    }

    private void destroyCarInMotion() {
        if (mCarInMotionManager != null) {
            mCarInMotionManager.removeCarInMotionListener(mCarInMotionListener);
            mCarInMotionListener = null;
            mCarInMotionManager = null;
        }
    }

    private void clearViewHelper() {
        if (mStatusBarFragmentViewsHelper != null) {
            mStatusBarFragmentViewsHelper.tearDown();
            mStatusBarFragmentViewsHelper.registerOnViewsUpdatedListener(null);
            mStatusBarFragmentViewsHelper.setTimeNotificationArea(null);
            mStatusBarFragmentViewsHelper = null;
            mOnViewUpdatedListener = null;
        }
    }

    private void destroyExpandedStatusBarProxy() {
        if (mExpandedStatusBarFragmentProxy != null) {
            mExpandedStatusBarFragmentProxy.setOnClockSettingsClickListener(null);
            mExpandedStatusBarFragmentProxy.setShortcutsChangeRequestCallBack(null);
            mExpandedStatusBarFragmentProxy = null;
        }
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        GLog.d(TAG, "onSaveInstanceState() " + outState + " save mode: " + mMode);
        outState.putSerializable(KEY_FRAGMENT_MODE, mMode);
        outState.putBoolean(KEY_ANTI_THEFT_STATE, mIsAntiTheftOn);
        outState.putBoolean(KEY_IS_COMFORT_AVAILABLE, mIsComfortAvailable);
        outState.putBoolean(KEY_IS_SHOW_CLOCK, mShowClockLastReceivedValue);
    }

    protected void initUI(View rootView) {
        mStatusBarBackgroundController = new StatusBarBackgroundController(mStatusBarContentRootView);
        mStatusBarContentRootView.setOnDragListener((v, event) -> handleStatusBarDrag(event));
        mShortcutsArea = rootView.findViewById(R.id.shortcuts_area);
        mDriverNotificationArea = rootView.findViewById(R.id.driver_notification_area);
        mPassengerNotificationArea = rootView.findViewById(R.id.passenger_notification_area);
        mSystemNotificationArea = rootView.findViewById(R.id.info_notification_area);
        mTimeNotificationArea = rootView.findViewById(R.id.time_notification_area);
        mPrivacyContainerView = rootView.findViewById(R.id.privacy_item);
        mPrivacyIconContainer = rootView.findViewById(R.id.privacy_icon_container);
        mPrivacyContainerView.setOnClickListener(v -> {
            GLog.d(TAG, "mPrivacyIconContainer onClick()");
            if (mIsGpsErrorPersists) {
                DisabledAppsPopupManager.getInstance()
                        .showPopup(rootView.getContext(), AppCode.GPS_ERR.mAppCode, null);
            }
        });
        mPrivacyIcon = rootView.findViewById(R.id.privacy_icon);
        mAppsItem = rootView.findViewById(R.id.apps_item);
        mAppsDivider = rootView.findViewById(R.id.apps_diveder);
        mStatusBarContentRootView.setOnTouchListener(
                new OnSwipeTouchListener(rootView.getContext().getApplicationContext()) {
                    @Override
                    public void onSwipeBottom() {
                        mStatusBarStateManager.changeStatusBarDrawerState();
                    }
                });

        populateViewHelper();
        populateShortcutHelper();
        initStateManager();
        enableDriverAndPassengerNotificationArea(isComfortAvailable());
    }

    private void populateShortcutHelper() {
        mStatusBarFragmentShortcutHelper = SysUiServiceProvider.getComponent(getContext(), StatusBarFragmentShortcutHelper.class);
        mStatusBarFragmentShortcutHelper.setShortcutsArea(mShortcutsArea);
        mStatusBarFragmentShortcutHelper.setOnShortcutClickListener(shortcut ->  {
            /*close status bar whether a user clicks on favorite/enabled shortcut
            or empty placeholder*/
            if (shortcut == null) {
                mStatusBarStateManager.closeStatusBar();
            }
        });
        mStatusBarFragmentShortcutHelper.setOnShortcutLongClickListener((view, shortcut, shadow) -> {
            final ClipData.Item item = new ClipData.Item(shortcut.getUniqueId());
            final String[] mimeType = new String[]{EXPANDED_ITEM_MIME_TYPE};
            final ClipData appClipData =
                    new ClipData(shortcut.getUniqueId(), mimeType, item);
            final StatusBarDragState statusBarDragState = new StatusBarDragState();
            statusBarDragState.draggedItem = shortcut;

            mDraggedView = view;
            mIsDragCanceled = false;

            boolean isSuccessful = view.startDragAndDrop(appClipData, shadow, statusBarDragState,
                    View.DRAG_FLAG_GLOBAL);
            if (!isSuccessful) {
                mDraggedView = null;
            }
        });
        mStatusBarFragmentShortcutHelper.setDragListener((view, event) -> {
            boolean result = false;
            switch (event.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED:
                    if (mInEditMode &&
                            !mCarInMotionManager.isCarInMotion() &&
                            event.getClipDescription()
                                    .hasMimeType(EXPANDED_ITEM_MIME_TYPE)) {
                        if (view.equals(mDraggedView)) {
                            onDragStarted(view);
                        }
                        result = true;
                        break;
                    }
                case DragEvent.ACTION_DRAG_EXITED:
                case DragEvent.ACTION_DRAG_ENTERED:
                    final Object localState = event.getLocalState();
                    if (localState instanceof StatusBarDragState) {
                        ((StatusBarDragState) localState).outOfBounds = event.getAction()
                                == DragEvent.ACTION_DRAG_EXITED;
                        result = true;
                    }
                    break;
                case DragEvent.ACTION_DRAG_ENDED:
                    onDragEnded(view);
                    mDraggedView = null;
                    break;
                case DragEvent.ACTION_DROP:
                    final ClipData clipData = event.getClipData();
                    if (clipData != null) {
                        final ClipData.Item item = clipData.getItemAt(0);
                        if (item != null) {
                            final String label = item.getText().toString();
                            final StatusBarShortcut droppedItem = mStatusBarFragmentShortcutHelper.findItemById(label);
                            if (droppedItem != null) {
                                mStatusBarFragmentShortcutHelper.onUpdateFavorite((int) view.getTag(), droppedItem.getUniqueId());
                            }
                            result = true;
                        }
                    }
                    break;
            }
            return result;
        });
        mStatusBarFragmentShortcutHelper.init(getContext());
    }

    private void onDragStarted(View draggedView) {
        GLog.d(TAG, "onDragStarted");
        mStatusBarFragmentShortcutHelper.hideIconOf(draggedView);
    }

    private void onDragEnded(View draggedView) {
        GLog.d(TAG, "onDragEnded");
        mStatusBarFragmentShortcutHelper.showIconOf(draggedView);
    }

    private void cancelDragAndDrop() {
        if (mDraggedView != null) {
            mIsDragCanceled = true;
            mDraggedView.cancelDragAndDrop();
            onDragEnded(mDraggedView);
        }
    }

    private void populateViewHelper() {
        mStatusBarFragmentViewsHelper = SysUiServiceProvider.getComponent(getContext(), StatusBarFragmentViewsHelper.class);
        mStatusBarFragmentViewsHelper.init(getContext());
        mStatusBarFragmentViewsHelper.setTimeNotificationArea(mTimeNotificationArea);
        mOnViewUpdatedListener = getOnViewUpdatedListener();
        mStatusBarFragmentViewsHelper.registerOnViewsUpdatedListener(mOnViewUpdatedListener);
    }

    // TODO: 26.05.21 move to separate component
    private void initMeaaStatusBarServiceConnection() {
        GLog.d(TAG, "initMeaaStatusBarServiceConnection()");
        Intent i = new Intent(getContext(), MeaaStatusBarService.class);
        mMeaaStatusBarServiceConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                GLog.d(TAG, "IMeaaStatusBarService connected");
                setMeaaStatusBarService(IMeaaStatusBarService.Stub.asInterface(service));
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                GLog.d(TAG, "IMeaaStatusBarService disconnected");
                setMeaaStatusBarService(null);
            }
        };
        getContext().bindService(i, mMeaaStatusBarServiceConnection, 0);
    }

    private void setMeaaStatusBarService(IMeaaStatusBarService iMeaaStatusBarService) {
        GLog.d(TAG, "setMeaaStatusBarService()" + iMeaaStatusBarService);
        mMeaaStatusBarService = iMeaaStatusBarService;
        loadShortcuts();
        trySubscribeShortcutsCallbacks();
        if (mStatusBarFragmentShortcutHelper != null) {
            mStatusBarFragmentShortcutHelper.setIMeaaStatusBarService(mMeaaStatusBarService);
        }
    }

    private void loadShortcuts() {
        GLog.d(TAG, "loadShortcuts()" + mMeaaStatusBarService);
        try {
            if (mMeaaStatusBarService != null) {
                mMeaaStatusBarService.loadShortcuts();
            }
        } catch (RemoteException e) {
            GLog.w(TAG, "loadShortcuts() failed");
        }
    }

    private void trySubscribeShortcutsCallbacks() {
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.subscribeShortcutsCallbacks(mShortcutsCallbacks);
                GLog.d(TAG, "subscribeShortcutsCallbacks()");
            } catch (RemoteException e) {
                GLog.w(TAG, "subscribeShortcutsCallbacks() failed");
            }
        }
    }

    private void tryUnSubscribeShortcutsCallbacks() {
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.unsubscribeShortcutsCallbacks(mShortcutsCallbacks);
                GLog.d(TAG, "unsubscribeShortcutsCallbacks()");
            } catch (RemoteException e) {
                GLog.w(TAG, "unsubscribeShortcutsCallbacks() failed");
            }
        }
    }

    private void tearDownStatusBarServiceConnection() {
        GLog.d(TAG, "tearDownStatusBarServiceConnection()");
        if (mMeaaStatusBarServiceConnection != null) {
            try {
                getContext().unbindService(mMeaaStatusBarServiceConnection);
            } catch (Exception ignored) {
            }
        }
        mMeaaStatusBarServiceConnection = null;
    }

    private void enableDriverAndPassengerNotificationArea(boolean enable) {
        if (mDriverNotificationArea != null && mPassengerNotificationArea != null) {
            mDriverNotificationArea.setVisibility(enable ? View.VISIBLE : View.GONE);
            mPassengerNotificationArea.setVisibility(enable ? View.VISIBLE : View.GONE);
        }
    }

    private boolean isComfortAvailable() {
        if (mFeatureSetService != null) {
            GLog.d(TAG, "mFeatureSetService != null");
            mIsComfortAvailable = VehicleConfig.isComfortAvailable(mFeatureSetService);
        }
        return mIsComfortAvailable;
    }

    private static class ShortcutsCallbacks extends IShortcutsCallbacks.Stub {
        private final WeakReference<StatusBarFragment> mRef;

        private ShortcutsCallbacks(StatusBarFragment statusBarFragment) {
            mRef = new WeakReference<>(statusBarFragment);
        }

        @Override
        public void favoritesChanged(String[] favoritesIds) {
            final StatusBarFragment statusBarFragment = mRef.get();
            GLog.d(TAG, "favoritesChanged(), favoritesIds: " + Arrays.toString(favoritesIds));
            if (statusBarFragment == null) {
                GLog.d(TAG, "favoritesChanged statusBarFragment = null");
                return;
            }
            statusBarFragment.mUIHandler.post(() -> {
                if (statusBarFragment.getHost() != null) {
                    statusBarFragment.mStatusBarFragmentShortcutHelper.setFavorites(favoritesIds);
                    if (statusBarFragment.mExpandedStatusBarFragmentProxy != null) {
                        statusBarFragment.mExpandedStatusBarFragmentProxy.updateNotificationIcon();
                    }
                }
            });
        }

        @Override
        public void shortcutsCleared() {
            final StatusBarFragment statusBarFragment = mRef.get();
            if (statusBarFragment == null) {
                GLog.d(TAG, "shortcutsCleared statusBarFragment = null");
                return;
            }

            statusBarFragment.mUIHandler.post(() -> {
                if (statusBarFragment.getHost() != null) {
                    List<StatusBarShortcut> statusBarShortcuts = statusBarFragment.mStatusBarFragmentShortcutHelper.mStatusBarShortcuts;
                    synchronized (statusBarShortcuts) {
                        GLog.d(TAG, "shortcutsCleared start");
                        statusBarShortcuts.clear();
                        if (statusBarFragment.mExpandedStatusBarFragmentProxy != null) {
                            statusBarFragment.mExpandedStatusBarFragmentProxy
                                    .updateShortcutDataSet(statusBarShortcuts);
                        } else {
                            GLog.d(TAG, "shortcutsCleared mStatusBarExpandedFragment = null");
                        }
                        GLog.d(TAG, "shortcutsCleared end");
                    }
                }
            });
        }

        @Override
        public void shortcutAdded(StatusBarShortcut s) {
            final StatusBarFragment statusBarFragment = mRef.get();
            if (statusBarFragment == null) {
                GLog.d(TAG, "shortcutAdded statusBarFragment = null");
                return;
            }
            statusBarFragment.mUIHandler.post(() -> {
                if (statusBarFragment.getHost() != null) {
                    StatusBarFragmentShortcutHelper statusBarFragmentShortcutHelper = statusBarFragment.mStatusBarFragmentShortcutHelper;
                    synchronized (statusBarFragmentShortcutHelper.mStatusBarShortcuts) {
                        GLog.d(TAG, "shortcutAdded start s = " + s.toShortString());
                        statusBarFragmentShortcutHelper.mStatusBarShortcuts.add(s);
                        if (statusBarFragment.mExpandedStatusBarFragmentProxy != null) {
                            statusBarFragment.mExpandedStatusBarFragmentProxy
                                    .updateShortcutDataSet(statusBarFragmentShortcutHelper.mStatusBarShortcuts);
                            GLog.d(TAG, "shortcutAdded mStatusBarExpandedFragment = null");
                        }
                        GLog.d(TAG, "shortcutAdded end");
                    }
                }
            });
        }

        @Override
        public void shortcutUpdated(StatusBarShortcut s) {
            final StatusBarFragment statusBarFragment = mRef.get();
            if (statusBarFragment == null) {
                GLog.d(TAG, "shortcutUpdated statusBarFragment = null");
                return;
            }
            statusBarFragment.mUIHandler.post(() -> {
                if (statusBarFragment.getHost() != null) {
                    GLog.d(TAG, "shortcutUpdated start s = " + s.toShortString());
                    statusBarFragment.updateShortcut(s);
                    GLog.d(TAG, "shortcutUpdated end");
                }
            });
        }

        @Override
        public void shortcutRemoved(StatusBarShortcut s) {
            final StatusBarFragment statusBarFragment = mRef.get();
            if (statusBarFragment == null) {
                GLog.d(TAG, "shortcutRemoved statusBarFragment = null");
                return;
            }

            statusBarFragment.mUIHandler.post(() -> {
                if (statusBarFragment.getHost() != null) {
                    synchronized (statusBarFragment.mStatusBarFragmentShortcutHelper.mStatusBarShortcuts) {
                        statusBarFragment.mStatusBarFragmentShortcutHelper.mStatusBarShortcuts.remove(s);
                        if (statusBarFragment.mExpandedStatusBarFragmentProxy != null) {
                            statusBarFragment.mExpandedStatusBarFragmentProxy
                                    .updateShortcutDataSet(statusBarFragment.mStatusBarFragmentShortcutHelper.mStatusBarShortcuts);
                            GLog.d(TAG, "shortcutRemoved mStatusBarExpandedFragment = null");
                        }
                        GLog.d(TAG, "shortcutRemoved end");
                    }
                }
            });
        }

        @Override
        public void shortcutClicked(StatusBarShortcut s) {
            final StatusBarFragment statusBarFragment = mRef.get();
            if (statusBarFragment == null) {
                GLog.d(TAG, "shortcutClicked statusBarFragment = null");
                return;
            }
            if (statusBarFragment.getHost() != null) {
                if (!s.isSecondPartyApp()) {
                    if (StatusBar.Constants.NOTIFICATIONS_HMI_PACKAGE_NAME.equals(s.getPackageName())) {
                        NotificationActivityToggle starter = SysUiServiceProvider
                                .getComponent(statusBarFragment.getContext(), NotificationActivityToggle.class);
                        if (starter != null) {
                            starter.toggleNotificationActivity();
                        }
                        return;
                    }

                    Intent i = statusBarFragment.getLaunchIntent(statusBarFragment.getContext(), s);
                    // WA for DeviceManager shortcut
                    if (DeviceManagerIntentHelper.isDeviceManagerShortcut(
                            statusBarFragment.getContext(), s)) {
                        DeviceManagerIntentHelper.sendBroadcast(statusBarFragment.getContext(), i);
                    }
                    if (i != null) {
                        statusBarFragment.startActivityInternal(i);
                    }
                }
            }
        }
    }

    private void updateShortcut(StatusBarShortcut newS) {
        if (newS == null) {
            return;
        }
        StatusBarShortcut oldS = mStatusBarFragmentShortcutHelper.findItemById(newS.getUniqueId());
        //replace shortcut in current dataset
        if (mStatusBarFragmentShortcutHelper.mStatusBarShortcuts.contains(oldS)) {
            int oldIndex = mStatusBarFragmentShortcutHelper.mStatusBarShortcuts.indexOf(oldS);
            mStatusBarFragmentShortcutHelper.mStatusBarShortcuts.set(oldIndex, newS);
        }
        //replace in expanded statusbar
        if (mExpandedStatusBarFragmentProxy != null) {
            mExpandedStatusBarFragmentProxy.updateShortcut(newS);
        }
        mStatusBarFragmentShortcutHelper.updateFavoriteShortcutsViews();
    }

    private void initExpandedStatusBarProxy() {
        GLog.d(TAG, "initExpandedStatusBar: ");
        mExpandedStatusBarFragmentProxy.setOnClockSettingsClickListener(this);

        mExpandedStatusBarFragmentProxy.setShortcutsChangeRequestCallBack(new StatusBarExpandedFragment.ShortcutsChangeRequestCallBack() {
            @Override
            public void onReplaceShortcuts(StatusBarShortcut from, StatusBarShortcut to) {
                int index = mStatusBarFragmentShortcutHelper.getFavoriteIndex(from.getUniqueId());
                if (index != StatusBarFragmentShortcutHelper.UNDEFINED) {
                    mStatusBarFragmentShortcutHelper.onUpdateFavorite(index, to.getUniqueId());
                }
            }

            @Override
            public void onRemovedShortcut(StatusBarShortcut s) {
                mStatusBarFragmentShortcutHelper.onShortcutUnFavorited(s);
            }
        });
    }

    private void initStateManager() {
        mStatusBarStateManager = new StatusBarStateManager(mStatusBarContentRootView, mStatusBarPanelRootView);
        mStatusBarStateManager.setCallback(this);
    }

    private StatusBarFragmentViewsHelper.OnViewsUpdatedListener getOnViewUpdatedListener() {
        return new StatusBarFragmentViewsHelper.OnViewsUpdatedListener() {
            @Override
            public void onDriverViewUpdated(View driverNotificationView) {
                if (mDriverNotificationArea != null) {
                    if (driverNotificationView.getParent() != null) {
                        ((ViewGroup) driverNotificationView.getParent()).removeAllViews();
                    }
                    mDriverNotificationArea.addView(driverNotificationView);
                }
            }

            @Override
            public void onPassengerViewUpdated(View passengerNotificationView) {
                if (mPassengerNotificationArea != null) {
                    if (passengerNotificationView.getParent() != null) {
                        ((ViewGroup) passengerNotificationView.getParent()).removeAllViews();
                    }
                    mPassengerNotificationArea.addView(passengerNotificationView);
                }
            }

            @Override
            public void onInfoViewUpdated(View infoNotificationView) {
                mInfoNotificationView = infoNotificationView;
                if (mSystemNotificationArea != null) {
                    if (infoNotificationView.getParent() != null) {
                        ((ViewGroup) infoNotificationView.getParent()).removeAllViews();
                    }
                    if (!infoNotificationView.hasOnClickListeners()) {
                        infoNotificationView.setOnClickListener(v -> {
                            if (mMeaaStatusBarService != null) {
                                try {
                                    mMeaaStatusBarService.dynamicContentClicked();
                                } catch (RemoteException e) {
                                    GLog.w(TAG, "dynamicContentClicked() failed");
                                }
                            }
                        });
                    }

                    FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT);
                    mSystemNotificationArea.addView(infoNotificationView, layoutParams);
                }
            }

            @SuppressLint("ClickableViewAccessibility")
            @Override
            public void onTimeViewUpdated(View timeNotificationView) {
                GLog.d(TAG, "onTimeViewUpdated: mMode:" + mMode);
                if (mTimeNotificationArea != null) {
                    if (timeNotificationView.getParent() != null) {
                        ((ViewGroup) timeNotificationView.getParent()).removeAllViews();
                    }

                    FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    params.gravity = Gravity.CENTER;
                    if (isShowClockInStatusBar() || CUSTOM_CLOCK_VIEW.equals(timeNotificationView.getTag())) {
                        mTimeNotificationArea.addView(timeNotificationView, params);
                    }
                    mTimeNotificationArea.setClickable(true);
                    mTimeNotificationArea.setOnTouchListener(new OnSwipeTouchListener(getContext()) {

                        @Override
                        public void onSwipeBottom() {
                            mStatusBarStateManager.changeStatusBarDrawerState();
                        }

                        @Override
                        public void onSingleTap() {
                            mStatusBarStateManager.changeStatusBarDrawerState();
                        }

                        @Override
                        public void onLongClick() {
                            if (isShowClockInStatusBar()) {
                                GLog.d(TAG, "Call onClockSettingsClicked");
                                onClockSettingsClicked();
                            } else {
                                GLog.d(TAG, "Ignore long click on clock area. Clock are hidden");
                            }
                        }
                    });
                }
                mNormalModeTimeViewPostponed = timeNotificationView;
            }

            @Override
            public void onClearView() {
                mTimeNotificationArea.removeAllViews();
                mDriverNotificationArea.removeAllViews();
                mPassengerNotificationArea.removeAllViews();
                mSystemNotificationArea.removeAllViews();
                if (mInfoNotificationView != null) {
                    mInfoNotificationView.setOnClickListener(null);
                    mInfoNotificationView = null;
                }

                mNormalModeTimeViewPostponed = null;
            }
        };
    }

    boolean handleStatusBarDrag(DragEvent event) {
        boolean result = false;
        final Object localState = event.getLocalState();
        if (localState instanceof StatusBarDragState) {
            switch (event.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED:
                    if (event.getClipDescription().hasMimeType(EXPANDED_ITEM_MIME_TYPE)) {
                        result = true;
                        break;
                    }
                case DragEvent.ACTION_DRAG_EXITED:
                case DragEvent.ACTION_DRAG_ENTERED:
                    ((StatusBarDragState) localState).outOfBounds = event.getAction()
                            == DragEvent.ACTION_DRAG_EXITED;
                    result = true;
                    break;
                case DragEvent.ACTION_DRAG_ENDED:
                    final StatusBarDragState statusBarDragState = (StatusBarDragState) localState;
                    if (statusBarDragState.outOfBounds && !event.getResult()
                            && statusBarDragState.draggedItem != null && !mIsDragCanceled) {
                        mStatusBarFragmentShortcutHelper.onShortcutUnFavorited(statusBarDragState.draggedItem);
                    }
                    break;
            }
        }
        return result;
    }

    public void openNotificationShortcut() {
        String notificationShortcutId =
                getResources().getString(R.string.meaa_statusbar_shortcut_notification);
        StatusBarShortcut notificationShortCut = mStatusBarFragmentShortcutHelper.findItemById(notificationShortcutId);
        if (mMeaaStatusBarService != null && notificationShortCut != null) {
            try {
                mMeaaStatusBarService.onShortcutClicked(notificationShortCut);
            } catch (RemoteException e) {
                GLog.w(TAG, "onShortcutClicked() failed");
            }
        }
    }

    private void subscribeTopPackageChanged(Context context) {
        SystemUIApplication systemUIApplication = (SystemUIApplication) context;
        TaskNotificationProvider taskNotificationProvider =
                systemUIApplication.getComponent(TaskNotificationProvider.class);
        taskNotificationProvider.subscribeTopPackageChange(mTopPackageChangeListener);
    }

    private void onTopPackageNameChanged(final String packageName, final String activityName) {
        if (mStatusBarFragmentShortcutHelper != null) {
            mStatusBarFragmentShortcutHelper.updateIconSelectedState(packageName, activityName);
        }
    }

    private void startActivityInternal(Intent launchIntent) {
        if (launchIntent != null) {
            try {
                Starter.getInstance().startActivity(getContext(), launchIntent);
            } catch (ActivityNotFoundException e) {
                GLog.w(TAG, e.getLocalizedMessage());
            }
        }
    }

    @Override
    public void onStateChanged(boolean isExpanded) {
        mInEditMode = isExpanded;
        if (mStatusBarFragmentShortcutHelper != null) {
            mStatusBarFragmentShortcutHelper.setInEditMode(mInEditMode);
        }
        mExpandedStatusBarFragmentProxy.setEditMode(mInEditMode);

        changeShortcutsPresentation();
    }

    @Override
    public void onTopPackageChanged() {
        mExpandedStatusBarFragmentProxy.clearDragAndDrop();
    }

    @Override
    public void onOffsetChanged(double offset) {
        if (mStatusBarBackgroundController != null) {
            mStatusBarBackgroundController.onStatusBarPanelOffsetChanged(offset);
        }
    }

    private void changeShortcutsPresentation() {
        boolean isCarInMotion = false;
        if (mCarInMotionManager != null) {
            isCarInMotion = mCarInMotionManager.isCarInMotion();
        }
        if (mStatusBarFragmentShortcutHelper != null) {
            mStatusBarFragmentShortcutHelper.setBackground(mInEditMode && !isCarInMotion ? mShortcutEditModeBg : null);
        }
        changeCompassPresentation();
        if (isCarInMotion || !mInEditMode) {
            cancelDragAndDrop();
        }
    }

    private void changeCompassPresentation() {
        boolean isCarInMotion = false;
        if (mCarInMotionManager != null) {
            isCarInMotion = mCarInMotionManager.isCarInMotion();
        }
        if (mStatusBarFragmentShortcutHelper != null) {
            final boolean isProjection = (mMode == Mode.Projection_AA || mMode == Mode.Projection_CP);
            mStatusBarFragmentShortcutHelper.setBackground(mInEditMode && !isCarInMotion ? mShortcutEditModeBg : null);

            boolean compassVisibility = true;
            if (isProjection) {
                compassVisibility = mInEditMode && !isCarInMotion;
            }

            GLog.d(TAG, "changeShortcutsPresentation mInEditMode=" + mInEditMode +
                    ",isCarInMotion=" + isCarInMotion +
                    ",isProjection=" + isProjection +
                    ",compassVisibility=" + compassVisibility);
            mStatusBarFragmentShortcutHelper.changeCompassVisibility(compassVisibility);
        }
    }

    @Override
    public void onClockSettingsClicked() {
        mClockSettingDialogHelper.showClockSettingsPopUp();
    }

    private boolean isShowClockInStatusBar() {
        boolean showClock = mShowClockLastReceivedValue;
        GLog.d(TAG, "Check settings if clock has to be shown at the status bar, mMode=" + mMode);
        if (mMode != Mode.Normal) {
            GLog.d(TAG, "isShowClockInStatusBar ignored, because mMode=" + mMode);
            return false;
        }

        if (mSystemSettingServiceInterface == null) {
            GLog.d(TAG, "Can't check clockShow status, mSystemSettingServiceInterface == null");
            return showClock;
        }

        try {
            int valueLabels = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.SHOW_TIME_IN_STATUS_BAR);
            GLog.d(TAG, "Receiving clock value status, value status = " + valueLabels);
            mShowClockLastReceivedValue = valueLabels == 1;
            return mShowClockLastReceivedValue;
        } catch (RemoteException e) {
            GLog.w(TAG, "readSettings error = " + e.getLocalizedMessage());
        }
        return showClock;
    }

    @Override
    public void onStateChanged(Drawable drawable) {
        if (mStatusBarFragmentShortcutHelper != null) {
            mStatusBarFragmentShortcutHelper.updateNotificationIcon(drawable);
        }
        if (mExpandedStatusBarFragmentProxy != null) {
            mExpandedStatusBarFragmentProxy.updateNotificationIcon();
        }
    }

    public void forceCollapse() {
        if (mStatusBarStateManager != null) {
            mStatusBarStateManager.forceClose();
        }
    }

    private void startClockSettings() {
        mUIHandler.post(() -> mStatusBarStateManager.closeStatusBar());
        startClockSettingsActivity();
    }

    private void startClockSettingsActivity() {
        final Intent intent = getContext().getPackageManager()
                .getLaunchIntentForPackage(StatusBar.Constants.VEHICLE_SETTINGS_PACKAGE_NAME);
        if (intent != null) {
            intent.putExtra(EXTRA_SELECT_CLOCK_SETTINGS_TAB, true);
        }
        startActivityInternal(intent);
    }

    void setMode(Mode mode) {
        if (mMode != mode) {
            GLog.d(TAG, "Switching to new mode " + mode + ", previous: " + mMode);
            mMode = mode;
            switchModeInternal();
            changeCompassPresentation();
        }
    }

    void updateModeRelatedViewsIfNeeded() {
        if (mMode == Mode.Projection_AA) {
            switchModeInternal();
        }
    }

    private void switchModeInternal() {
        GLog.d(TAG, "switchModeInternal " + mInfoNotificationView);
        if (mInfoNotificationView != null && mStatusBarContentRootView != null) {
            Context context = getContext();
            if (mMode == Mode.Projection_AA) {
                if (!mIsAntiTheftOn) {
                    mTimeNotificationArea.setVisibility(View.VISIBLE);

                    String displayType = getResources().getString(R.string.display_type);
                    if (TextUtils.equals(displayType, Constants.DISPLAY_TYPE_7_INCH)) {
                        final int driverAreaHeight = context.getResources()
                                .getDimensionPixelSize(R.dimen.projection_driver_notification_height);
                        setNotificationAreaParams(mDriverNotificationArea,
                                driverAreaHeight, 0);

                        final int passengerAreaHeight = context.getResources()
                                .getDimensionPixelSize(R.dimen.projection_passenger_notification_height);
                        setNotificationAreaParams(mPassengerNotificationArea,
                                passengerAreaHeight, 0);

                        final int systemAreaHeight = context.getResources()
                                .getDimensionPixelSize(R.dimen.projection_info_notification_area_height);
                        setNotificationAreaParams(mSystemNotificationArea,
                                systemAreaHeight, 0);

                        RelativeLayout.LayoutParams shortcutsAreaLp =
                                (RelativeLayout.LayoutParams) mShortcutsArea.getLayoutParams();
                        shortcutsAreaLp.bottomMargin = 0;
                        mShortcutsArea.setLayoutParams(shortcutsAreaLp);

                        final int itemWidth = context.getResources().
                                getDimensionPixelSize(R.dimen.projection_status_bar_shortcut_width);
                        final int itemHeight = context.getResources()
                                .getDimensionPixelSize(R.dimen.projection_status_bar_shortcut_height);
                        setNotificationAreaParams(mPrivacyContainerView,
                                itemHeight, 0);

                        FrameLayout.LayoutParams privacyIconLp =
                                (FrameLayout.LayoutParams) mPrivacyIconContainer.getLayoutParams();
                        privacyIconLp.height = itemHeight;
                        mPrivacyIconContainer.setLayoutParams(privacyIconLp);
                        mPrivacyIconContainer.setPadding(0, 0, 0 ,0);

                        if (mStatusBarFragmentShortcutHelper != null) {
                            mStatusBarFragmentShortcutHelper.setShortcutViewSize(itemWidth, itemHeight);
                        }
                        mStatusBarStateManager.setFooterVisibility(View.VISIBLE);
                    }
                }
            } else if (mMode == Mode.Normal || mMode == Mode.Projection_CP) {
                if (!mIsAntiTheftOn) {
                    mTimeNotificationArea.setVisibility(View.VISIBLE);

                    String displayType = getResources().getString(R.string.display_type);
                    if (TextUtils.equals(displayType, Constants.DISPLAY_TYPE_7_INCH)) {
                        final int driverAreaHeight = context.getResources()
                                .getDimensionPixelSize(R.dimen.driver_notification_height);
                        final int driverAreaMargin = context.getResources()
                                .getDimensionPixelSize(R.dimen.driver_notification_margin_bottom);
                        setNotificationAreaParams(mDriverNotificationArea,
                                driverAreaHeight, driverAreaMargin);

                        final int passengerAreaHeight = context.getResources()
                                .getDimensionPixelSize(R.dimen.passenger_notification_height);
                        setNotificationAreaParams(mPassengerNotificationArea,
                                passengerAreaHeight, driverAreaMargin);

                        final int systemAreaHeight = context.getResources()
                                .getDimensionPixelSize(R.dimen.info_notification_area_height);
                        final int systemAreaMargin = context.getResources()
                                .getDimensionPixelSize(R.dimen.info_notification_area_margin_bottom);
                        setNotificationAreaParams(mSystemNotificationArea,
                                systemAreaHeight, systemAreaMargin);

                        final int shortcutsAreaMargin = context.getResources()
                                .getDimensionPixelSize(R.dimen.status_bar_shortcuts_margin_bottom);
                        final int itemWidth = context.getResources().
                                getDimensionPixelSize(R.dimen.status_bar_shortcut_width);
                        final int itemHeight = context.getResources()
                                .getDimensionPixelSize(R.dimen.status_bar_shortcut_height);
                        setNotificationAreaParams(mPrivacyContainerView,
                                itemHeight, shortcutsAreaMargin);

                        FrameLayout.LayoutParams privacyIconLp =
                                (FrameLayout.LayoutParams) mPrivacyIconContainer.getLayoutParams();
                        privacyIconLp.height = itemHeight;
                        mPrivacyIconContainer.setLayoutParams(privacyIconLp);
                        mPrivacyIconContainer.setPadding(0, 0, 0 ,0);

                        RelativeLayout.LayoutParams shortcutsAreaLp =
                                (RelativeLayout.LayoutParams) mShortcutsArea.getLayoutParams();
                        shortcutsAreaLp.bottomMargin = shortcutsAreaMargin;
                        mShortcutsArea.setLayoutParams(shortcutsAreaLp);
                        if (mStatusBarFragmentShortcutHelper != null) {
                            mStatusBarFragmentShortcutHelper.setShortcutViewSize(itemWidth, itemHeight);
                        }

                        int itemTimeWidth = context.getResources().getDimensionPixelSize(R.dimen.clock_width);
                        final RelativeLayout.LayoutParams timeNotificationAreaLp =
                                (RelativeLayout.LayoutParams) mTimeNotificationArea.getLayoutParams();
                        if (mMode == Mode.Projection_CP) {
                            itemTimeWidth = context.getResources().
                                    getDimensionPixelSize(R.dimen.clock_projection_width);
                            //the footer is not supported for CP session on 7" screen
                            mStatusBarStateManager.setFooterVisibility(View.GONE);
                        } else {
                            mStatusBarStateManager.setFooterVisibility(View.VISIBLE);
                        }
                        timeNotificationAreaLp.width = itemTimeWidth;
                        mTimeNotificationArea.setLayoutParams(timeNotificationAreaLp);
                    }
                }
            }
            applyNormalModeTimeViewPostponed();
        }
    }

    private void setCPCustomViewParams() {
        if (mTimeNotificationArea != null && !mIsAntiTheftOn) {
            Context context = getContext();
            mTimeNotificationArea.setVisibility(View.VISIBLE);
            String displayType = getResources().getString(R.string.display_type);
            if (TextUtils.equals(displayType, Constants.DISPLAY_TYPE_7_INCH)) {
                GLog.d(TAG, "Carplay custom view width set");
                int itemTimeWidth = context.getResources().getDimensionPixelSize(R.dimen.clock_width);
                final RelativeLayout.LayoutParams timeNotificationAreaLp =
                        (RelativeLayout.LayoutParams) mTimeNotificationArea.getLayoutParams();
                itemTimeWidth = context.getResources().
                        getDimensionPixelSize(R.dimen.clock_projection_width);
                //the footer is not supported for CP session on 7" screen
                mStatusBarStateManager.setFooterVisibility(View.GONE);
                timeNotificationAreaLp.width = itemTimeWidth;
                mTimeNotificationArea.setLayoutParams(timeNotificationAreaLp);
            }
        } else {
            GLog.w(TAG, "mTimeNotificationArea = null or AntiTheft On");
        }
    }

    private void setNotificationAreaParams(FrameLayout area, int height, int bottomMargin) {
        RelativeLayout.LayoutParams driverNotificationAreaLp =
                (RelativeLayout.LayoutParams) area.getLayoutParams();
        driverNotificationAreaLp.height = height;
        driverNotificationAreaLp.bottomMargin = bottomMargin;
        area.setLayoutParams(driverNotificationAreaLp);
    }

    private void applyNormalModeTimeViewPostponed() {
        if (mOnViewUpdatedListener != null && mNormalModeTimeViewPostponed != null) {
            mOnViewUpdatedListener.onTimeViewUpdated(mNormalModeTimeViewPostponed);
        }
    }

    private void showStatusBarInProjectionMode() {
        GLog.i(TAG, "showStatusBarInProjectionMode");
        mTimeNotificationArea.setVisibility(View.INVISIBLE);
    }

    private void showStatusBarInNormalMode() {
        GLog.i(TAG, "showStatusBarInNormalMode");
        mTimeNotificationArea.setVisibility(View.VISIBLE);
    }


    void setAntiTheftViewVisible(boolean isVisible) {
        mIsAntiTheftOn = isVisible;
        GLog.i(TAG, "setAntiTheftViewVisible=" + isVisible + ", mMode=" + mMode);

        if (isVisible) {
            mAntiTheftView.setVisibility(View.VISIBLE);
        } else {
            mAntiTheftView.setVisibility(View.GONE);

            if (mMode == Mode.Projection_AA) {
                showStatusBarInProjectionMode();
            } else if (mMode == Mode.Normal || mMode == Mode.Projection_CP) {
                showStatusBarInNormalMode();
            }
        }
    }

    Mode getMode() {
        return mMode;
    }

    public final void activatePrivacyMode(boolean b) {
        GLog.i(TAG, "activatePrivacyMode=" + b +
                ",mPrivacyImageView" + mPrivacyContainerView + ",market=" + mMarketArea);
        if (mMarketArea == VCConstants.MarketAreaProxy.EMEA) {
            mUIHandler.post(() -> {
                if (mPrivacyContainerView != null) {
                    GLog.i(TAG, "mPrivacyContainerView setup=" + b);
                    mPrivacyContainerView.setVisibility(b ? View.VISIBLE : View.GONE);
                }
            });
        } else {
            GLog.i(TAG, "activatePrivacyMode ignored, market is not supported");
        }
    }

    public void setStatusBarStyle(int statusBarStyle) {
        if (mStatusBarBackgroundController != null) {
            GLog.d(TAG, "setStatusBarStyle statusBarStyle=" + statusBarStyle);
            mStatusBarBackgroundController.setStatusBarStyle(statusBarStyle);
        } else {
            GLog.d(TAG, "setStatusBarStyle mStatusBarBackgroundController=null");
        }
    }

    enum Mode {
        Projection_AA,
        Projection_CP,
        Normal
    }

    private Intent getLaunchIntent(Context context, StatusBarShortcut statusBarShortcut) {
        Intent launchIntent;
        if (DeviceManagerIntentHelper.isDeviceManagerShortcut(context, statusBarShortcut)) {
            launchIntent = DeviceManagerIntentHelper.buildLaunchIntent(context, statusBarShortcut);
        } else if (CameraManagerHelper.isCamerasShortcut(context, statusBarShortcut)) {
            launchIntent = CameraManagerHelper.buildLaunchIntent(context, statusBarShortcut);
        } else {
            launchIntent = context.getPackageManager().getLaunchIntentForPackage(
                    statusBarShortcut.getPackageName());
        }
        GLog.d(TAG, "getLaunchIntent: " + launchIntent + "for package " +
                statusBarShortcut.getPackageName() + " extra " + statusBarShortcut.getExtra());
        return launchIntent;
    }

    private void initCarInMotion() {
        mCarInMotionManager = CarInMotionManager.getInstance();
        mCarInMotionListener = isInMotion -> {
            if (mStatusBarFragmentShortcutHelper != null) {
                mStatusBarFragmentShortcutHelper.setCarInMotion(isInMotion);
            }
            mUIHandler.post(this::changeShortcutsPresentation);
        };
        mCarInMotionManager.addCarInMotionListener(mCarInMotionListener);
    }


    private static class SystemSettingServiceListener extends ISystemSettingServiceListener.Stub {
        private final WeakReference<StatusBarFragment> mRef;

        private SystemSettingServiceListener(StatusBarFragment statusBarFragment) {
            mRef = new WeakReference<>(statusBarFragment);
        }

        @Override
        public void notifyStatus(int kind, int value) {
            final StatusBarFragment statusBarFragment = mRef.get();
            if (statusBarFragment == null) {
                GLog.d(TAG, "notifyStatus statusBarFragment = null");
                return;
            }

            switch (kind) {
                case SysInterfaceConstant.Kind.GEOLOCATION:
                    GLog.d(TAG, "GEOLOCATION, value=" + value + ",market=" + statusBarFragment.mMarketArea);
                    if (statusBarFragment.mMarketArea == VCConstants.MarketAreaProxy.EMEA) {
                        GLog.w(TAG, "marketArea is EMEA, market" + statusBarFragment.mMarketArea);
                        statusBarFragment.activatePrivacyMode(value == 1);
                    }
                    break;

                case SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP:
                    GLog.d(TAG, "TOUCH_SCREEN_BEEP, value=" + value);
                    AudioManager.getInstance().setTouchBeepEnabled(value == 1);
                    break;
            }
        }
    }

    private static class ClockSettingPopupHelper {
        private static final int REQUEST_CODE = 11;
        private static final int POPUP_PRIORITY = 3;
        private static final int INVALID_RECEIPT_NUMBER = -1;
        private static final int CLOCK_SETTING_POPUP_TIMEOUT_SEC = 5;
        private static final String ACTION_POPUP_CLOSE =
                "com.android.systemui.service.statusbar.fragment.action.CLOSE_POPUP";
        private static final String ACTION_POPUP_LAUNCH_SETTINGS =
                "com.android.systemui.service.statusbar.fragment.action.POPUP_LAUNCH_SETTINGS";
        private final Context mContext;

        private ExtPopupReqInfo mExtPopupReqInfo;
        private final List<Intent> mIntents = new ArrayList<>();
        private int mReceiptNumber;
        private BroadcastReceiver mResultReceiver;
        private boolean mLaunchClockSettingsAfterShutdown = false;
        private final WeakReference<StatusBarFragment> mRef;

        ClockSettingPopupHelper(Context context, StatusBarFragment statusBarFragment) {
            mContext = context;
            mRef = new WeakReference<>(statusBarFragment);
            mResultReceiver = new PopupResultReceiver();
            registerReceiver(mResultReceiver);
        }

        private void onDestroy() {
            if (mResultReceiver != null) {
                mContext.unregisterReceiver(mResultReceiver);
                mResultReceiver = null;
            }
        }

        private ExtPopupReqInfo createPopupReqInfo() {
            PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
            if (popupManager == null) {
                GLog.d(TAG, "popupManager == null");
                return null;
            }

            int popupIndentHeight = mContext.getResources()
                    .getDimensionPixelSize(R.dimen.notification_popup_margin_top);

            final RemoteViews remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.clock_settings_pop_up);
            final Intent onClickIntentClose = popupManager.createIntent();
            onClickIntentClose.setAction(ACTION_POPUP_CLOSE);
            final PendingIntent onClickPendingIntentClose = PendingIntent.getBroadcast(mContext, REQUEST_CODE,
                    onClickIntentClose, PendingIntent.FLAG_UPDATE_CURRENT);
            final Intent onClickIntentLaunchSettings = popupManager.createIntent();
            onClickIntentLaunchSettings.setAction(ACTION_POPUP_LAUNCH_SETTINGS);
            final PendingIntent onClickPendingIntentLaunchSettings = PendingIntent.getBroadcast(mContext, REQUEST_CODE,
                    onClickIntentLaunchSettings, PendingIntent.FLAG_UPDATE_CURRENT);

            remoteViews.setOnClickPendingIntent(R.id.notification_button_close, onClickPendingIntentClose);
            remoteViews.setOnClickPendingIntent(R.id.notification_action_button_no, onClickPendingIntentClose);
            remoteViews.setOnClickPendingIntent(R.id.notification_action_button_yes, onClickPendingIntentLaunchSettings);

            final int[] ids = {R.id.notification_action_button_yes, R.id.notification_action_button_no, R.id.notification_button_close};
            mIntents.add(onClickIntentClose);
            mIntents.add(onClickIntentLaunchSettings);

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayPosition(new Point(0, popupIndentHeight), true)
                    .setContent(remoteViews)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(false)
                    .setOperationEnabledParts(ids)
                    .setDisplayTime(CLOCK_SETTING_POPUP_TIMEOUT_SEC);

            return reqInfo;
        }

        private void registerReceiver(BroadcastReceiver receiver) {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(ACTION_POPUP_CLOSE);
            intentFilter.addAction(ACTION_POPUP_LAUNCH_SETTINGS);
            final Context context = mContext;
            if (context != null) {
                context.registerReceiver(receiver, intentFilter);
                GLog.d(TAG, "register PopupResultReceiver");
            }
        }

        private final ExtPopupNotificationListener mListener = new ExtPopupNotificationListener() {
            @Override
            public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
                GLog.d(TAG, "OnStateChanged " + displayStatus + " extInfo=" + extInfo + " receiptNumber=" + receiptNumber);

                switch (displayStatus) {
                    case PopupConstants.DISPLAY_STATUS_SHOW:
                        mReceiptNumber = receiptNumber;
                        break;
                    case PopupConstants.DISPLAY_STATUS_DISPOSE:
                        mReceiptNumber = INVALID_RECEIPT_NUMBER;
                        if (mLaunchClockSettingsAfterShutdown) {
                            mLaunchClockSettingsAfterShutdown = false;
                            final StatusBarFragment statusBarFragment = mRef.get();
                            if (statusBarFragment != null) {
                                statusBarFragment.startClockSettings();
                            }
                        }
                        break;
                }
            }
        };

        private void showClockSettingsPopUp() {
            if (mExtPopupReqInfo == null) {
                mExtPopupReqInfo = createPopupReqInfo();
            }

            if (mReceiptNumber != INVALID_RECEIPT_NUMBER) {
                closePopup(mReceiptNumber);
            }

            try {
                PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
                if (popupManager != null) {
                    mReceiptNumber = popupManager.show(mExtPopupReqInfo, mListener);
                    popupManager.registerIntent(mIntents, mReceiptNumber);
                    GLog.d(TAG, "showPopup mReceiptNumber= " + mReceiptNumber);
                } else {
                    GLog.w(TAG, "showPopup mPopupManager == null");
                }

            } catch (IllegalArgumentException e) {
                GLog.w(TAG, "IllegalArgumentException", e);
            } catch (RemoteException e) {
                GLog.w(TAG, "RemoteException");
            }
        }

        private void closePopup(Intent intent) {
            PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
            if (popupManager != null) {
                final int receiptNumber = popupManager.getReceiptNumber(intent);
                closePopup(receiptNumber);
            } else {
                GLog.w(TAG, "closePopup popupManager == null");
            }
        }

        private void closePopup(int receiptNumber) {
            try {
                PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
                if (popupManager != null) {
                    final boolean ret = popupManager.cancel(receiptNumber, true);
                    GLog.d(TAG, "cancel for receipt: " + receiptNumber + " ret = " + ret);
                } else {
                    GLog.w(TAG, "closePopup popupManager == null");
                }
            } catch (RemoteException e) {
                GLog.w(TAG, "failed to close a popup", e);
            }
        }

        public class PopupResultReceiver extends BroadcastReceiver {
            @Override
            public void onReceive(Context context, Intent intent) {
                final String action = intent.getAction();
                GLog.d(TAG, "onReceive() called with: context = [" + context + "], intent = [" + intent + "]");

                switch (action) {
                    case ACTION_POPUP_LAUNCH_SETTINGS:
                        mLaunchClockSettingsAfterShutdown = true;
                        final StatusBarFragment statusBarFragment = mRef.get();
                        if (statusBarFragment != null) {
                            statusBarFragment.startClockSettings();
                        }
                    case ACTION_POPUP_CLOSE:
                        mLaunchClockSettingsAfterShutdown = false;
                        closePopup(intent);
                        break;

                }
            }
        }
    }

    private class StatusBarDragState {
        private boolean outOfBounds;
        private StatusBarShortcut draggedItem;
    }
}
