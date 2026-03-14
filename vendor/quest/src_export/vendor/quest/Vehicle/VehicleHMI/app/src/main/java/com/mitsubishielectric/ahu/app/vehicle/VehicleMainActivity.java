/**
 * @file VehicleMainActivity.java
 * @brief Main activity class of Vehicle HMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Main activity class of Vehicle HMI.
 */
public class VehicleMainActivity extends BaseActivity {

    /**
     * Instance of VehicleMainFragment
     */
    private VehicleMainFragment mVehicleFragment;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance to check Activity loading first time.
     */
    private boolean mActivityLoadFirstTime;

    /**
     * Instance of IRootUpdater array list.
     */
    private ArrayList<IRootUpdater> mCallbackList = new ArrayList<>();

    private Data mData = Data.getInstance();

    /**
     * Instance of Linear Layout
     */
    private LinearLayout mVehicleActivityRoot;

    /**
     * Handler for visibility of layout to avoid blank screen
     */

    private VehicleMainActivityLayoutHandler mLayoutVisibilityHandler = new VehicleMainActivityLayoutHandler();

    /**
     * Runnable for visibility of layout to avoid blank screen
     */
    private Runnable mVisibilityRunnable = null;

    /**
     * Constant for displaying first settings list item after module switch
     */
    private int mSettingsIndex = -1;

    /**
     * Instance of the handler
     */

    private VehicleMainActivityHandler mIntentHandler = new VehicleMainActivityHandler();


    /**
     * Runnable for visibility of layout to avoid blank screen
     */
    private Runnable mIntentRunnable = null;

    /**
     * @param savedInstanceState :Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @brief Invokes when activity is created.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        initializeVariables();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        setContentView(R.layout.activity_vehicle_main);
        getWindow().getDecorView().setOnApplyWindowInsetsListener((v, insets) ->

                insets.replaceSystemWindowInsets(0, 0, 0, 0));
        mVehicleActivityRoot = findViewById(R.id.linear_layout_main_activity);
        if (savedInstanceState != null) {
            if (mData.getIsThemeModeChanged()) {
                mData.setBankScrollerPosition(savedInstanceState.getInt(VehicleHmiConstants.BANK_SCROLLER_INDEX));
            } else {
                mData.setBankScrollerPosition(VehicleHmiConstants.ZERO_VALUE);
            }
            mData.setSelectedTabPosition(savedInstanceState.getInt(VehicleHmiConstants.TAB_INDEX));
        }
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMA- onCreate");
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, "VMA-onCreate");
        resetToMain();
        getScreenSize();
        SystemSettingsInterfaceManager.getInstance().addActivity(this);
        addBaseFragment();
        mActivityLoadFirstTime = true;
        mData.setmIsClockSettingsSelected(getIntent().getBooleanExtra(VehicleHmiConstants
                .EXTRA_SELECT_CLOCK_SETTINGS, VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE));
        getIntent().putExtra(VehicleHmiConstants.EXTRA_SELECT_CLOCK_SETTINGS, VehicleHmiConstants
                .CONSTANT_BOOLEAN_FALSE);

        mData.setmIsMovedOtherApps(false);

        mData.setmLoadTripSettingExtraValu(getIntent().getIntExtra(VehicleHmiConstants
                .EXTRA_SELECT_TRIP_OR_SETTINGS, VehicleHmiConstants.CONSTANT_EXTRA_TRIP_SETTING_DEFAULT));
        if (getIntent().getExtras().containsKey(VehicleHmiConstants.VEHICLE_360CAMERAS_EXTRA)) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_MAIN_ACTIVITY_CONTAIN_360_CAMERA_EXTRA_VALUE);
            mData.setLoadSvcSettingsPage(getIntent().getExtras()
                    .getBoolean(VehicleHmiConstants.VEHICLE_360CAMERAS_EXTRA));
            mData.setmBackButtonPress(getIntent().getExtras()
                    .getBoolean(VehicleHmiConstants.VEHICLE_360CAMERAS_EXTRA));
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_MAIN_ACTIVITY_NOT_CONTAIN_360_CAMERA_EXTRA_VALUE);
            mData.setLoadSvcSettingsPage(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
            mData.setmBackButtonPress(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        }
        if (getIntent().getAction() != null) {
            mData.setmLoadTripListExtraValue(getIntent().getAction().contains(VehicleHmiConstants.ACTION_TRIP_LAUNCH));
            mData.setmLoadEvTab(getIntent().getAction().contains(VehicleHmiConstants.ACTION_EV_LAUNCH));
            Bundle extras = getIntent().getExtras();
            boolean camera = extras.getBoolean(VehicleHmiConstants.VEHICLE_CAMERAS_EXTRA);
            Util.setCameraAvailableStatus(camera);
        } else {
            mData.setmLoadTripListExtraValue(false);
            mData.setmLoadEvTab(false);
        }

    }

    private void initializeVariables() {
        mData.setmIsClockSettingsSelected(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        mData.setmLoadTripSettingExtraValu(VehicleHmiConstants.CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
        mData.setmLoadTripListExtraValue(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        mData.setmIsOpenFromVehicle(false);
        mData.setmIsVehicleOpened(false);
        mData.setmIsOpenedFromTripWidget(false);
        mData.setmLastUpdatedtabABoolean(VehicleHmiConstants.EMPTY_CHECK_ID);
        mData.setmLoadEvTab(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
    }

    /**
     * @param manager Object of fragment manager
     * @brief Dismiss all DialogFragments added to given FragmentManager and child fragments
     */
    public void dismissAllDialogs(FragmentManager manager) {
        List<Fragment> fragments = manager.getFragments();
        if (fragments == null) {
            return;
        }
        for (Fragment fragment : fragments) {
            if (fragment instanceof DialogFragment) {
                DialogFragment dialogFragment = (DialogFragment) fragment;
                dialogFragment.dismissAllowingStateLoss();
            }
            FragmentManager childFragmentManager = fragment.getChildFragmentManager();
            if (childFragmentManager != null) {
                dismissAllDialogs(childFragmentManager);
            }
        }
    }


    /**
     * @brief Invoke when activity Resumed.
     */
    @Override
    protected void onResume() {
        super.onResume();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMA-onResume");
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, "VMA-onResume");
        mData.setCurrentTopActivityName(VehicleHmiConstants.VEHICLE_PACKAGE_NAME);
        if (((getIntent().getExtras().containsKey(VehicleHmiConstants.INTENT_DM_BACKBUTTON_PRESSED)))
                || ((getIntent().getExtras().containsKey(VehicleHmiConstants.INTENT_WC_BACKBUTTON_PRESSED)))) {
            mVehicleFragment.moduleSwitchIgnPopup();
            mData.setmIsMovedOtherApps(true);
            getIntent().removeExtra(VehicleHmiConstants.INTENT_DM_BACKBUTTON_PRESSED);
            getIntent().removeExtra(VehicleHmiConstants.INTENT_WC_BACKBUTTON_PRESSED);
        } else {
            mData.setmIsMovedOtherApps(false);
        }
        if (mData.getIsThemeModeChanged()) {
            mData.setBankScrollerPosition(mData.getBankScrollerPosition());
        } else {
            mData.setBankScrollerPosition(VehicleHmiConstants.ZERO_VALUE);
        }
        if (mData.getIsInstalledAppsOpen() && !mData.getMovedOtherApps()) {
            mVehicleFragment.showCancelableIgnOffPopup();
            mData.setmIsMovedOtherApps(true);
        } else {
            resetToMain();
        }
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "IsMovedOtherApps value: " + mData.getMovedOtherApps()
            + "IsInstalledAppsOpen value: " + mData.getIsInstalledAppsOpen());
        mData.setmIsVehicleResumed(true);
        mVehicleFragment.initializeTuneKnob();
        setVisibilityOfVehicleActivityLayout(View.VISIBLE);
        if (mVisibilityRunnable != null) {
            mLayoutVisibilityHandler.removeCallbacks(mVisibilityRunnable);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_MAIN_ACTIVITY_ONRESUME,
                    "VMA -onResume mVisibilityRunnable is dead");
        }
        if (mIntentRunnable != null) {
            mData.setmIsOpenFromVehicle(false);
        } else {
            if (mData.ismIsVehicleOpened()) {
                mData.setmIsOpenFromVehicle(true);
            }
            mData.setmIsVehicleOpened(true);
        }
        mData.setmLoadTripSettingExtraValu(getIntent().getIntExtra(VehicleHmiConstants
                .EXTRA_SELECT_TRIP_OR_SETTINGS, VehicleHmiConstants.CONSTANT_EXTRA_TRIP_SETTING_DEFAULT));
        if (!mActivityLoadFirstTime) {
            if (mData.getmIsClockSettingsSelected()) {
                mData.setmIsInstalledAppsOpen(false);
                mData.setmIsMovedOtherApps(false);
                resetToMain();
                mVehicleFragment.loadClockAndDateSetting();
                if (mIntentRunnable == null) {
                    mIntentRunnable = new Runnable() {
                        @Override
                        public void run() {
                            mIntentRunnable = null;
                        }
                    };
                    mIntentHandler.postDelayed(mIntentRunnable, 100);
                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MAIN_ACTIVITY_ONRESUME_ACTIVE_INTENT,
                            mData.ismIsOpenFromVehicle());
                }
            } else if (mData.getmLoadTripSettingExtraValu() > VehicleHmiConstants
                    .CONSTANT_EXTRA_TRIP_SETTING_DEFAULT) {
                mData.setmIsInstalledAppsOpen(false);
                mData.setmIsMovedOtherApps(false);
                resetToMain();
                mVehicleFragment.loadShortcutPage(mData.getmLoadTripSettingExtraValu());
                mData.setmLoadTripSettingExtraValu(VehicleHmiConstants.CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
            } else if (mData.getmLoadTripListExtraValue()) {
                mVehicleFragment.loadShortcutPage(VehicleHmiConstants.ShortcutPageId.TRIP_MAIN_LIST);
                mData.setmLoadTripListExtraValue(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
            } else if (mData.ismLoadEvTab()) {
                mVehicleFragment.loadShortcutPage(VehicleHmiConstants.ShortcutPageId.EV_TAB);
                mData.setmLoadEvTab(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
            } else if (Util.cameraAvailableStatus()) {
                mVehicleFragment.loadShortcutPage(VehicleHmiConstants.ShortcutPageId.VEHICLE_CAMERA_TAB);
            } else if (mData.getLoadSvcSettingsPage()) {
                mIntentRunnable = new Runnable() {
                    @Override
                    public void run() {
                        mVehicleFragment.loadShortcutPage(VehicleHmiConstants.ShortcutPageId.VEHICLE_SVC_SETTINGS_PAGE);
                        mData.setLoadSvcSettingsPage(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                    }
                };
                mIntentHandler.postDelayed(mIntentRunnable, 100);
            } else if (mData.getIsInstalledAppsOpen() || mData.getMovedOtherApps()) {
                mData.setmIsInstalledAppsOpen(false);
                mData.setmIsMovedOtherApps(false);
            } else {
                mData.setmIsMovedOtherApps(false);
                mVehicleFragment.updateLastMode();
            }
        } else {
            mData.setmIsMovedOtherApps(false);
            if (Util.cameraAvailableStatus()) {

                mIntentRunnable = new Runnable() {
                    @Override
                    public void run() {
                        mData.setmLoadTripSettingExtraValu(VehicleHmiConstants.ShortcutPageId
                                .VEHICLE_CAMERA_TAB);
                    }
                };
                mIntentHandler.postDelayed(mIntentRunnable, 100);

            }
            if (mData.getLoadSvcSettingsPage()) {
                mVehicleFragment.loadShortcutPage(VehicleHmiConstants.ShortcutPageId.VEHICLE_SVC_SETTINGS_PAGE);
                mData.setLoadSvcSettingsPage(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
            }
        }
    }

    /**
     * @brief Invoke when activity is relaunched.
     */
    @Override
    protected void onNewIntent(Intent intent) {
        TraceLog.entryLog();
        super.onNewIntent(intent);
        this.setIntent(intent);
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMA -onNewIntent");
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, "VMA-onNewIntent");
        mData.setmIsClockSettingsSelected(getIntent().getBooleanExtra(VehicleHmiConstants
                .EXTRA_SELECT_CLOCK_SETTINGS, VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE));
        getIntent().putExtra(VehicleHmiConstants.EXTRA_SELECT_CLOCK_SETTINGS, VehicleHmiConstants
                .CONSTANT_BOOLEAN_FALSE);
        mData.setmIsInstalledAppsOpen(false);
        mData.setmIsMovedOtherApps(false);
        if (getIntent().getExtras().containsKey(VehicleHmiConstants.VEHICLE_360CAMERAS_EXTRA)) {

            mData.setLoadSvcSettingsPage(getIntent().getExtras()
                    .getBoolean(VehicleHmiConstants.VEHICLE_360CAMERAS_EXTRA));
            mData.setmBackButtonPress(getIntent().getExtras()
                    .getBoolean(VehicleHmiConstants.VEHICLE_360CAMERAS_EXTRA));
        } else {
            mData.setLoadSvcSettingsPage(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
            mData.setmBackButtonPress(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        }

        if (getIntent().getAction() != null) {
            mData.setmLoadTripListExtraValue(getIntent().getAction().contains(VehicleHmiConstants.ACTION_TRIP_LAUNCH));
            mData.setmLoadEvTab(getIntent().getAction().contains(VehicleHmiConstants.ACTION_EV_LAUNCH));
            Bundle extras = getIntent().getExtras();
            boolean camera = extras.getBoolean(VehicleHmiConstants.VEHICLE_CAMERAS_EXTRA);
            Util.setCameraAvailableStatus(camera);
        } else {
            mData.setmLoadTripListExtraValue(false);
            mData.setmLoadEvTab(false);
        }
        getIntent().setAction(VehicleHmiConstants.DEFAULT_STRING_VALUE);
        TraceLog.exitLog();
    }

    /**
     * @brief Invoke when activity Paused.
     */
    @Override
    protected void onPause() {
        TraceLog.entryLog();
        super.onPause();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMA-onPause");
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, "VMA-onPause");
        mData.setCurrentTopActivityName(VehicleHmiConstants.DEFAULT_STRING_VALUE);
        mData.setmSelectedSettingIndex(mSettingsIndex);
        mData.setmIsVehicleResumed(false);
        mActivityLoadFirstTime = false;
        Util.setCameraAvailableStatus(false);
        mData.setmIsOpenedFromTripWidget(false);
        mVehicleFragment.unsubcribeTuneKnob();
        mData.setLoadSvcSettingsPage(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        dismissAllDialogs(getSupportFragmentManager());
        if (mIntentRunnable != null) {
            mIntentRunnable = new Runnable() {
                @Override
                public void run() {
                    Log.d(VehicleHmiConstants.TAG, "SP moved to IntentRunnable");
                    Util.saveEcMirrorWidgetId(getApplicationContext(), VehicleHmiConstants.PREFS_KEY_EC_MIRROR, -1);
                }
            };
            mIntentHandler.postDelayed(mIntentRunnable, 100);
        } else {
            Log.d(VehicleHmiConstants.TAG, "mIntentRunnable in Null");
        }
        getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
        getIntent().removeExtra(VehicleHmiConstants.VEHICLE_360CAMERAS_EXTRA);
        // reset the trailer name
        //Util.saveTrailerName(getApplicationContext(), VehicleHmiConstants.PREFS_KEY_TRAILER, "");
        TraceLog.exitLog();
    }

    /**
     * @param visibility : View.GONE or VISIBLE or INVISIBLE
     * @brief Method to set the visibility of mVehicleActivityRoot view
     */
    private void setVisibilityOfVehicleActivityLayout(int visibility) {
        TraceLog.entryLog();
        if (null != mVehicleActivityRoot) {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "VMA setVisibilityOfVehicleActivityLayout" + visibility);
            mVehicleActivityRoot.setVisibility(visibility);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoke when activity hides.
     */
    @Override
    public void onStop() {
        super.onStop();
        if (mLoggerInstance == null) {
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        }
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VM-onStop");
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, "VMA-onStop");
        getIntent().putExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS, VehicleHmiConstants
                .CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
        mIntentHandler.removeCallbacks(mIntentRunnable);
        mData.setmIsVehicleResumed(false);
        mData.setmIsOpenFromVehicle(false);
        mData.setmIsVehicleOpened(false);
        mData.setmIsOpenedFromTripWidget(false);
        mData.setmTabPosition(VsmServiceInterfaceConstants.TabId.INVALID_TAB_ID);
        mVisibilityRunnable = () -> {
            if (mData != null) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VM-onPause after 5 ms : "
                        + mData.getmIsVehicleResumed());
                if (!mData.getmIsVehicleResumed()) {
                    setVisibilityOfVehicleActivityLayout(View.INVISIBLE);
                }
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, "mData is null");
            }

        };
        mLayoutVisibilityHandler.postDelayed(mVisibilityRunnable, 5);
        if (mData.getmVehicleSettingsDetailsPickedPositions() != null
                && !mData.getmVehicleSettingsDetailsPickedPositions().isEmpty()) {
            mData.getmVehicleSettingsDetailsPickedPositions().clear();
        }
    }

    /**
     * @brief Function used to add VehicleMainFragment to the view.
     */
    public void addBaseFragment() {
        entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "WMA-addBaseFragment()");
        mVehicleFragment = new VehicleMainFragment();
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_fragment, mVehicleFragment,
                VehicleMainFragment.class.getSimpleName()).commitAllowingStateLoss();


        exitLog();
    }

    /**
     * @param newConfig : Configuration instance
     * @brief Method used to notify when configuration is changed.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ONCONFIGURATIONCHANGED, "onConfigurationChanged:"
                + newConfig.toString());
    }

    /**
     * @brief Method to unregister OverlayChangesReceiver.
     */
    private void unRegisterOverlayChangesReceiver() {
        mCallbackList.clear();
    }

    /**
     * @brief Method to notify when Theme is changed.
     */
    public void onThemeChanged() {
        startRootUpdate();
        mVehicleFragment.initializeTuneKnob();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }

    /**
     * @brief Method to receive touch event.
     * @param event : MotionEvent
     * @return boolean : touchEvent
     */
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        TraceLog.entryLog();
        boolean touchEvent = super.dispatchTouchEvent(event);
        TraceLog.exitLog();
        return touchEvent;
    }

    /**
     * @brief Method to used to destroy the activity.
     */
    @Override
    protected void onDestroy() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMA - ondestroy ");
        unRegisterOverlayChangesReceiver();
        mIntentHandler.removeCallbacks(mIntentRunnable);
        mVehicleFragment = null;
        mActivityLoadFirstTime = false;
        mLoggerInstance = null;
        mVehicleActivityRoot = null;
        mLayoutVisibilityHandler.removeCallbacks(mVisibilityRunnable);
        mLayoutVisibilityHandler = null;
        mIntentHandler = null;
        mLayoutVisibilityHandler = null;
        mVisibilityRunnable = null;
        mCallbackList = null;
        mIntentRunnable = null;
        mData.setmTabPosition(VsmServiceInterfaceConstants.TabId.INVALID_TAB_ID);
        mData = null;
        if (SystemSettingsInterfaceManager.getInstance() != null) {
            SystemSettingsInterfaceManager.getInstance().clearMainActivityInstance();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "SystemSettingsInterfaceManager instance Null ");
        }
        super.onDestroy();

    }

    /**
     * @param outState : object of Bundle
     * @brief Android life cycle function.
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (outState != null) {
            super.onSaveInstanceState(outState);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "onSaveInstanceState bundle size"
                    + outState.size());
            outState.clear();
            if (mVehicleFragment != null) {
                outState.putInt(VehicleHmiConstants.BANK_SCROLLER_INDEX,
                        mData.getUserSelectedBankScrollerPosition());
                outState.putInt(VehicleHmiConstants.TAB_INDEX,
                        mData.getSelectedTabPosition());
            }
        }
    }

    /**
     * @brief Method to start updating rootView.
     */
    private void startRootUpdate() {
        if (!mCallbackList.isEmpty()) {
            for (int i = 0; i < mCallbackList.size(); i++) {
                mCallbackList.get(i).onRootViewUpdate();
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_THEME_INTERFACE_NULL, "Interface Empty");

        }

    }

    /**
     * @brief Clear Changed id history on create
     */
    public void resetToMain() {
        if (null != VehicleSettingsPropertyPool.getInstance().getViewChangeIdList()) {
            if ((null != Data.getInstance().getLastActivityName()
                    && Data.getInstance().getLastActivityName().equals(
                            VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME))
                    || (null != Data.getInstance().getTopActivityName()
                    && Data.getInstance().getTopActivityName().equals(
                                    VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME))) {
                if (mData.getIsThemeModeChanged()) {
                    VehicleSettingsPropertyPool.getInstance().getViewChangeIdList().clear();
                }
            } else {
                VehicleSettingsPropertyPool.getInstance().getViewChangeIdList().clear();
            }
        }
        VehicleSettingsModel vehicleSettingsModel = new VehicleSettingsModel();
        vehicleSettingsModel.resetToMain();
    }

    /**
     * @param rootUpdater : instance of IRootUpdater.
     * @brief Method to set root adapter.
     */
    @Override
    public void setRootUpdater(IRootUpdater rootUpdater) {
        // Check callback list null . if null reinitialize the array
        if (mCallbackList == null) {
            mCallbackList = new ArrayList<>();
        }
        if (rootUpdater != null && !mCallbackList.contains(rootUpdater)) {
            mCallbackList.add(rootUpdater);
        }
    }

    /**
     * @brief Method to get the screen resolution
     */
    public void getScreenSize() {
        ScreenResolution screenResolution = ScreenResolution.getInstance(getApplicationContext());
        int screenSize = screenResolution.getScreenSize();
        VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).setData(screenSize);
        TraceLog.log("Screen Size", String.valueOf(VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData()));
        if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        } else {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        }
    }

    /**
     * @param visibility : True/ False
     * @brief Method to show/ hide multiPager tab
     */
    public void showHideMultiPager(boolean visibility) {
        mVehicleFragment.showHideMediaTab(visibility);
    }

    /**
     * @param rootUpdater : instance of IRootUpdater.
     * @brief Method to unset root adapter.
     */
    @Override
    public void removeRootUpdater(IRootUpdater rootUpdater) {
        TraceLog.entryLog();
        if (mCallbackList != null && !mCallbackList.isEmpty() && rootUpdater != null) {
            mCallbackList.remove(rootUpdater);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This Class provides implementation details of VehicleMainActivityHandler class.
     */
    private static class VehicleMainActivityHandler extends Handler {

    }

    /**
     * @brief This Class provides implementation details of VehicleMainActivityLayoutHandler class.
     */
    private static class VehicleMainActivityLayoutHandler extends Handler {

    }

}
