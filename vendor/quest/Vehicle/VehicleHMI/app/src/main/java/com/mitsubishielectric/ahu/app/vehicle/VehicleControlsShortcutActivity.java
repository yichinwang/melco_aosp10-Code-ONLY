/**
 * @file        VehicleControlsShortcutActivity.java
 * @brief       This file contains controls shortcut selection and it's action
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.TaskStackListener;
import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.VehicleControlsShortcutFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief   Implementation for VehicleControlsShortcutActivity class
 *          VehicleControlsShortcutActivity is the entry point to the controls shortcut selection and its actions
 */
public class VehicleControlsShortcutActivity extends BaseActivity {

    /**
     * Root view of controls shortcut activity.
     */
    private LinearLayout mContolsShortcutActivityRoot;

    /**
     * Instance of R1FrameLayout
     */
    private FrameLayout mRoot;

    /**
     * Variable for IActivityManager object.
     */
    private IActivityManager mIActivityManager;

    /**
     * Instance of VehicleControlsShortcutFragment
     */
    private VehicleControlsShortcutFragment mVehicleControlsShortcutFragment;

    /**
     * Variable for getting Top Activity Name.
     */
    private String mTopActivity = null;
    /**
     * Variable for getting Last Activity Name.
     */
    private String mLstActivity = null;

    /**
     * Variable to store the shortCutId
     */
    private int mShortcutId;

    /**
     * Variable to store the current ui mode
     */
    private int mCurrentUiMode;

    private ArrayList<ShortcutControlListItem> mShortCutControlListItems;

    private TaskStackListener mTaskStackListener = new TaskStackListener() {
        @Override
        public void onTaskStackChanged() throws RemoteException {
            TraceLog.entryLog();
            String packageName = getTopActivityName();
            if (!TextUtils.isEmpty(packageName)) {
                notifyTopActivityChange(packageName);
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "onTaskStackChanged Textutils is empty");
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Variable to store the Broadcast receiver Instance
     */
    private BroadcastReceiver mActivityFinishReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "  ActivityFinishReceiverIntent Action :" + intent.getAction());
                if (intent.getAction().equalsIgnoreCase(VehicleHmiConstants.ACTION_ACTIVITY_FINISH)) {
                    VehicleControlsShortcutActivity.this.setResult(Activity.RESULT_OK);
                    VehicleControlsShortcutActivity.this.finish();
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Finished VehicleControlsShortcutActivity ");
                }
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Activity finish intent is null");
            }
        }
    };


    /**
     * @brief Activity lifecycle action
     * @param savedInstanceState : object of bundle
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        entryLog();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_control_shortcut);
        mCurrentUiMode = getResources().getConfiguration().uiMode;
        mContolsShortcutActivityRoot = findViewById(R.id.linear_layout_control_shortcut_activity);
        mRoot = findViewById(R.id.frame_layout_control_shortcut_fragment);
        registerReceiver(mActivityFinishReceiver, new IntentFilter(VehicleHmiConstants.ACTION_ACTIVITY_FINISH));
        mIActivityManager = ActivityManager.getService();
        getTopActivityName();
        // Register mTaskStackListener to IActivityManager.
        try {
            mIActivityManager.registerTaskStackListener(mTaskStackListener);
        } catch (RemoteException exception) {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Failed to call registerTaskStackListener"
                    + exception);
        }
        getWidgetIdOrFinish();
        addShortcutFragment();
        exitLog();
    }

    /**
     * @brief Method to add ControlShortcutFragment to the view
     */
    private void addShortcutFragment() {
        entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(AppWidgetManager.EXTRA_APPWIDGET_ID, mShortcutId);
        mVehicleControlsShortcutFragment = new VehicleControlsShortcutFragment();
        mVehicleControlsShortcutFragment.setArguments(bundle);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.add(R.id.frame_layout_control_shortcut_fragment, mVehicleControlsShortcutFragment,
                VehicleControlsShortcutFragment.class.getSimpleName()).commit();
        exitLog();
    }

    /**
     * @brief Method to to get the widget Id
     */
    private void getWidgetIdOrFinish() {
        Intent intent = getIntent();
        Bundle extras = intent.getExtras();
        if (extras != null) {
            mShortcutId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
        }

        if (mShortcutId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
        }
    }


    /**
     * @brief Method to get the top activityName.
     */
    public String getTopActivityName() {
        TraceLog.entryLog();
        String activityName = "";
        if (mIActivityManager != null) {
            try {
                List<ActivityManager.StackInfo> allStackInfo = mIActivityManager.getAllStackInfos();
                if (allStackInfo != null && allStackInfo.size() > 0 && allStackInfo.get(0).topActivity != null) {
                    String packageName = allStackInfo.get(0).topActivity.getPackageName();
                    Data.getInstance().setTopActivityName(packageName);
                    activityName = allStackInfo.get(0).topActivity.getClassName();
                }
            } catch (RemoteException ex) {
                TraceLog.exceptionLog("getTopActivityName RemoteException", ex);
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "IActivityManager instance is null!");
        }
        TraceLog.exitLog();
        return activityName;
    }

    /**
     * @brief Method to update top application change event.
     * @param topActivity : top Activity
     */
    public void notifyTopActivityChange(String topActivity) {
        TraceLog.entryLog();
        if (topActivity != null) {
            if (mLstActivity == null) {
                mLstActivity = topActivity;
            } else if (mLstActivity.equals(VehicleHmiConstants.NOTIFICATION_PACKAGE_NAME_ACTIVITY)) {
                finish();
            } else if (!(topActivity.equalsIgnoreCase(mTopActivity))) {
                mLstActivity = topActivity;
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "notifyTopActivityChange");
            }
            mTopActivity = topActivity;
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set root adapter.
     * @param rootUpdater : instance of IRootUpdater.
     */
    @Override
    public void setRootUpdater(IRootUpdater rootUpdater) {

    }

    @Override
    public void removeRootUpdater(IRootUpdater rootUpdater) {

    }

    /**
     * @brief Method to used to destroy the activity.
     */
    @Override
    protected void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        if (mActivityFinishReceiver != null) {
            unregisterReceiver(mActivityFinishReceiver);
            mActivityFinishReceiver = null;
        }
        if (mIActivityManager != null) {
            try {
                mIActivityManager.unregisterTaskStackListener(mTaskStackListener);
                mIActivityManager = null;
                mTaskStackListener = null;
            } catch (RemoteException exception) {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Failed to call unregisterTaskStackListener"
                        + exception);
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "mIActivityManager is null");
        }
        mTopActivity = null;
        mLstActivity = null;
        TraceLog.exitLog();
    }

    /**
     * @param newConfig : Configuration instance
     * @brief Method used to notify when configuration is changed.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "onConfigurationChanged(); newConfig = " + newConfig);
        super.onConfigurationChanged(newConfig);
        int newUiMode = newConfig.uiMode;
        if (newUiMode != mCurrentUiMode) {
            mCurrentUiMode = newUiMode;
            setResult(RESULT_CANCELED);
            finish();
        }
    }


    /**
     * @brief Method to used to resume the activity.
     */
    @Override
    protected void onResume() {
        TraceLog.entryLog();
        super.onResume();
        ExternalInputKeyServiceInterfaceManager.getInstance().bindService(getApplicationContext());
        ExternalInputKeyServiceInterfaceManager.getInstance().setHardKeyBackPress(
                VehicleHmiConstants.SettingsViewId.VEHICLE_CONTROL_SHORTCUT_VIEW);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to used to pause the activity.
     */
    @Override
    protected void onPause() {
        TraceLog.entryLog();
        ExternalInputKeyServiceInterfaceManager.getInstance().unBindService(getApplicationContext());
        ExternalInputKeyServiceInterfaceManager.getInstance().setHardKeyBackPress(
                VehicleHmiConstants.SettingsViewId.VEHICLE_CONTROL_SHORTCUT_VIEW);
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to used to stop the activity.
     */
    @Override
    protected void onStop() {
        TraceLog.entryLog();
        super.onStop();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to used to start the activity.
     */
    @Override
    protected void onStart() {
        TraceLog.entryLog();
        super.onStart();
        TraceLog.exitLog();
    }
}