/**
 * @file        TirePressureMonitorActivity.java
 * @brief       TirePressureMonitorActivity contains Tire Pressure Monitor alert and implementations
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Merlin Thomas
 */

package com.mitsubishielectric.ahu.app.vehicle;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;

import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure.TirePressureFillAlertFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure.TirePressureFillAlertWlFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure.TirePressurePresetsFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief   Implementation for TirePressureMonitorActivity class
 *          TirePressureMonitorActivity handles the logic for Tire Pressure Monitor alert and its functions
 */
public class TirePressureMonitorActivity extends BaseActivity {

    /**
     *Instance of IRootUpdater array list.
     */
    private ArrayList<IRootUpdater> mCallbackList = new ArrayList<>();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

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
                    TirePressureMonitorActivity.this.setResult(Activity.RESULT_OK);
                    TirePressureMonitorActivity.this.finish();
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Finished TirePressureMonitorActivity ");
                }
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Activity finish intent is null");
            }
        }
    };

    /**
     * @brief Invokes when activity is created.
     * @param savedInstanceState :Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        entryLog();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tire_monitor_alert);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "TirePressureMonitorActivity onCreate : ");
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        registerReceiver(mActivityFinishReceiver, new IntentFilter(VehicleHmiConstants.ACTION_ACTIVITY_FINISH));
        getScreenSize();
        addBaseFragment();
        exitLog();
    }

    /**
     * @brief Method to get the screen resolution
     * @param applicationContext : variable of ApplicationContext
     */
    public int getScreenSize(Context applicationContext) {
        ScreenResolution screenResolution = ScreenResolution.getInstance(applicationContext);
        int screenSize = screenResolution.getScreenSize();
        VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).setData(screenSize);
        TraceLog.log("Screen Size", String.valueOf(VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData()));
        return screenSize;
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
     * @brief Function used to add TirePressureFillAlertFragment to the view.
     */
    private void addBaseFragment() {
        entryLog();
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        if (getScreenSize(this) == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || getScreenSize(this) == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            fragmentTransaction.replace(R.id.frame_layout_fragment, new TirePressureFillAlertWlFragment(),
                    VehicleMainFragment.class.getSimpleName()).addToBackStack(TirePressureFillAlertWlFragment
                    .class.getSimpleName()).commitAllowingStateLoss();
        }  else {
            fragmentTransaction.replace(R.id.frame_layout_fragment, new TirePressureFillAlertFragment(),
                    VehicleMainFragment.class.getSimpleName()).addToBackStack(TirePressureFillAlertFragment
                    .class.getSimpleName()).commitAllowingStateLoss();
        }
        exitLog();
    }


    /**
     * @brief Function used to load TirePressurePresetsFragment to the view.
     */
    public void loadPresetsFragment() {
        entryLog();

        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_fragment, new TirePressurePresetsFragment(),
                VehicleMainFragment.class.getSimpleName()).addToBackStack(TirePressurePresetsFragment
                .class.getSimpleName()).commit();

        exitLog();
    }

    /**
     * @brief Method to invoke onResume fragment
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mExternalInputKeyServiceInterfaceManager.bindService(getApplicationContext());
        TraceLog.exitLog();
    }

    @Override
    public void onPause() {
        super.onPause();
        mExternalInputKeyServiceInterfaceManager.unBindService(getApplicationContext());
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    /**
     * @brief Method to unregister Callback.
     */
    private void unRegisterCallback() {
        mCallbackList.clear();
    }

    /**
     * @brief Method to used to destroy the activity.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mActivityFinishReceiver != null) {
            unregisterReceiver(mActivityFinishReceiver);
            mActivityFinishReceiver = null;
        }
        unRegisterCallback();
    }

    /**
     * @brief Method to set root adapter.
     * @param rootUpdater : instance of IRootUpdater.
     */
    @Override
    public void setRootUpdater(IRootUpdater rootUpdater) {
        mCallbackList.add(rootUpdater);
        if (!mCallbackList.isEmpty()) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_THEME_CALLBACK_SIZE,
                    "Callback Size" + mCallbackList.size());
        }
    }

    /**
     * @brief Method to unset root adapter.
     * @param rootUpdater : instance of IRootUpdater.
     */
    @Override
    public void removeRootUpdater(IRootUpdater rootUpdater) {
        TraceLog.entryLog();
        if (!mCallbackList.isEmpty() && rootUpdater != null) {
            mCallbackList.remove(rootUpdater);
        }
        TraceLog.exitLog();
    }
}
