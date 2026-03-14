/**
 * @file CarlifeActivity.java
 * @brief Activity class used to show carlife supported device list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Christin philip chacko
 */

package com.mitsubishielectric.ahu.app.phone;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.common.HistoricalData;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.model.IProjectionScreenShowingObserver;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.CarLifeDeviceListFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.CarlifeNoPhoneConnectedFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IConnectionStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProjectionDetailsView;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class CarlifeActivity extends FragmentActivity implements IConnectionStatusListener,
        IProjectionDetailsView, IProjectionScreenShowingObserver {

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Constant for linear layout visibility delay
     */
    private static final int ROOT_VIEW_VISIBILITY_DELAY = 5;

    /**
     * Presenter of DeviceDetails.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of CarLifeDeviceListFragment.
     */
    private CarLifeDeviceListFragment mCarlifeDeviceListFragment;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Instance of IProjectionDetailsPresenter
     */
    private IProjectionDetailsPresenter mProjectionDetailsPresenter;

    /**
     * Variable used to represent CL activity show status.
     */
    private boolean mIsCarlifeActivityShowing;

    /**
     * Variable for PhoneCallbackManagerModel
     */
    private PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * Instance of CarlifeNoPhoneConnectedFragment.
     */
    private CarlifeNoPhoneConnectedFragment mCarlifeNoPhoneConnectedFragment;

    /**
     * FrameLayout
     */
    private FrameLayout mFrameLayout;

    /**
     * Instance of DeviceServiceInterface
     */
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * Variable used to identify whether broadcast for Service start
     * request is sent or not.
     */
    private boolean mIsServiceStartBroadcastInvoked = false;

    /**
     * Instance of Timer.
     */
    private Timer mTimer;

    /**
     * Handler for visibility of linear layout
     */
    private Handler mLinearLayoutVisibilityHandler = new Handler();
    /**
     * For making the visibility of linear layout as GONE and then making it VISIBLE after a small delay
     */
    private Runnable mLinearLayoutVisibilityRunnable = new Runnable() {
        @Override
        public void run() {
            setVisibilityOfLinearLayout(View.VISIBLE);
        }
    };

    /**
     * @brief : Constructor
     */
    public CarlifeActivity() {
        TraceLog.entryLog();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mProjectionDetailsPresenter = ProjectionDetailsPresenter.getInstance();
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mCarlifeDeviceListFragment = new CarLifeDeviceListFragment();
        mCarlifeNoPhoneConnectedFragment = new CarlifeNoPhoneConnectedFragment();
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        initialize();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to add Listener and view.
     */
    private void initialize() {
        TraceLog.entryLog();
        mDeviceDetailsPresenter.addConnectionListener(this);
        mProjectionDetailsPresenter.addView(this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants
                .TYPE_CL_CONNECTING_SHOWING, this);
        mCarlifeNoPhoneConnectedFragment.setListener(this);
        mDeviceServiceInterface.setListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief : onCreate
     * @param savedInstanceState : savedInstanceState
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_carlife);
        sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_ACTIVITY_ONCREATE);
        mFrameLayout = findViewById(R.id.frame_layout_car_life_parent);
        if (mDeviceServiceInterface.getDeviceServiceInstance() != null) {
            loadScreen();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CarLife Activity onCreate Service instance is null");
            sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_ACTIVITY_SERVICE_INSTANCE_IS_NULL);
            mIsServiceStartBroadcastInvoked = true;
            // CACDF-85388 : If service not connected send broadcast to start service
            Intent intent = new Intent(this, PhoneBroadcastReceiver.class);
            intent.setAction(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
            intent.putExtra(PhoneHmiConstants.INTENT_START_SERVICE, "SERVICE_BINDING_START_REQUEST");
            sendBroadcast(intent);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the visibility of view
     * @param visibility : View.GONE or VISIBLE or INVISIBLE
     */
    private void setVisibilityOfLinearLayout(int visibility) {
        TraceLog.entryLog();
        if (mFrameLayout != null) {
            mFrameLayout.setVisibility(visibility);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "PMA setVisibilityOfPhoneScreen mPhoneParentLayout null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Life cycle method onResume.
     */
    @Override
    protected void onResume() {
        super.onResume();
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_ACTIVITY_ONRESUME,
                mIsServiceStartBroadcastInvoked);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "CarLife Activity onResume "
                + mIsServiceStartBroadcastInvoked);
        if (!mIsServiceStartBroadcastInvoked) {
            handleOnResume();
        } else {
            mTimer = new Timer();
            TimerTask mTimerTask = new TimerTask() {
                @Override
                public void run() {
                    sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_ACTIVITY_ONRESUME_TIMER_COMPLETED);
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "CarLife_activity_Timer_Completed");
                    handleOnResume();
                }
            };
            // CACDF-85388 : handle onResume after 500 400 milli seconds if start service broadcast sent
            mTimer.schedule(mTimerTask, PhoneHmiConstants.ON_RESUME_DELAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Life cycle method onPause.
     */
    @Override
    protected void onPause() {
        super.onPause();
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_ACTIVITY_ONPAUSE);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CarLife Activity onPause");
        //CACDF-72016 : set fake highlight during CL.
        setShowing(false);
        // CACDF-59177 Hide layout for short time
        setVisibilityOfLinearLayout(View.GONE);
        mLinearLayoutVisibilityHandler.postDelayed(mLinearLayoutVisibilityRunnable, ROOT_VIEW_VISIBILITY_DELAY);
        mProjectionDetailsPresenter.setClScreenShowStatus(false);
        PhoneMenuBarSupport.getInstance(getApplicationContext())
                .setOrRemoveMenuBarHighlight(PhoneHmiConstants.APPS_PACKAGE, false);
        //Tune knob is unsubscribed.
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.registerForTuneKnobEvents(false);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_CARLIFE_ON_PAUSE_DEVICE_DETAILS_PRESENTER_NULL);
        }
        stopTimer();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether CL activity is showing or not.
     * @return boolean : status
     */
    public boolean isShowing() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "CL activity isShowing :: " + mIsCarlifeActivityShowing);
        sLogUtility.info(PhoneHmiLogIds.CLA_IS_CL_ACTIVITY_SHOWING, mIsCarlifeActivityShowing);
        return mIsCarlifeActivityShowing;
    }

    /**
     * @brief Method used to set CL activity show status.
     * @param showing : boolean status
     */
    public void setShowing(boolean showing) {
        mIsCarlifeActivityShowing = showing;
        sLogUtility.info(PhoneHmiLogIds.CLA_SET_CL_ACTIVITY_SHOWING, mIsCarlifeActivityShowing);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "CL activity setShowing :: " + mIsCarlifeActivityShowing);
    }

    /**
     * @brief Method invoked when device data status is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mCarlifeDeviceListFragment.isAdded()) {
            mCarlifeDeviceListFragment.updateCarLifeListOnDeviceDataChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the USB device inserted information.
     * @param deviceData : Hold the inserted USB device's information.
     */
    @Override
    public void onUsbDeviceAttached(DeviceData deviceData) {
        //Do nothing
    }

    /**
     * @brief Function used to notify the USB device removed information.
     * @param deviceData : Hold the inserted USB device's information.
     */
    @Override
    public void onUsbDeviceDetached(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mCarlifeDeviceListFragment != null) {
            mCarlifeDeviceListFragment.updateCarLifeList();
            if (mCarlifeDeviceListFragment.isVisible()) {
                updateCarLifeActivity();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "onUsbDeviceDetached mCarlifeDeviceListFragment not Visible");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "onUsbDeviceDetached mCarlifeDeviceListFragment null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to finish the activity.
     */
    @Override
    public void closeCarLifeActivity() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "CL activity closing...");
        if (!this.isFinishing() && !this.isDestroyed()) {
            this.finish();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CL activity finished..");
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CL activity already finished..");
            sLogUtility.info(PhoneHmiLogIds.CLA_SET_CL_ACTIVITY_FINISHED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update CarLifeActivity.
     */
    private void updateCarLifeActivity() {
        TraceLog.entryLog();
        List<DeviceData> deviceList;
        deviceList = mDeviceDetailsPresenter.getCarLifeSupportedDevices();
        if (deviceList != null && isShowing()) {
            if (deviceList.isEmpty() && (mCarlifeNoPhoneConnectedFragment != null
                    && !mCarlifeNoPhoneConnectedFragment.isAdded())) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "updateCarLifeActivity with CarlifeNoPhoneConnectedFragment");
                sLogUtility.info(PhoneHmiLogIds.CLA_UPDATED_WITH_CL_NO_PHONE_CONNECTED_FRAGMENT);
                if (getSupportFragmentManager() != null) {
                    FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
                    fragmentTransaction.replace(R.id.frame_layout_car_life_parent, mCarlifeNoPhoneConnectedFragment)
                            .commitAllowingStateLoss();
                }

            } else if (!deviceList.isEmpty() && (mCarlifeDeviceListFragment != null
                    && !mCarlifeDeviceListFragment.isAdded())) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "updateCarLifeActivity with CarlifeDeviceListFragment");
                sLogUtility.info(PhoneHmiLogIds.CLA_UPDATED_WITH_CL_DEVICE_LIST_FRAGMENT);
                if (getSupportFragmentManager() != null) {
                    FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
                    fragmentTransaction.replace(R.id.frame_layout_car_life_parent, mCarlifeDeviceListFragment)
                            .commitAllowingStateLoss();
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "updateCarLifeActivity_not_updated");
                sLogUtility.warn(PhoneHmiLogIds.CLA_NOT_UPDATED);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to reconnect CarLife.
     */
    @Override
    public void reconnectCarLife() {
        TraceLog.entryLog();
        List<DeviceData> deviceList;
        deviceList = mDeviceDetailsPresenter.getCarLifeSupportedDevices();
        if (deviceList != null && !deviceList.isEmpty()) {
            sLogUtility.info(PhoneHmiLogIds.CLA_RECONNECT_DEVICE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "reconnectCarLife");
            if (mCarlifeDeviceListFragment != null) {
                if (getSupportFragmentManager() != null) {
                    FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
                    fragmentTransaction.replace(R.id.frame_layout_car_life_parent, mCarlifeDeviceListFragment)
                            .commitAllowingStateLoss();
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CLA_RECONNECT_DEVICE_LIST_FRAGMENT_NULL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "reconnectCarLife mCarlifeDeviceListFragment null");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "reconnectCarLife list null");
            sLogUtility.info(PhoneHmiLogIds.CLA_RECONNECT_DEVICE_LIST_EMPTY, "List null");
        }
        TraceLog.exitLog();
    }

    /**
     * @Brief Method used to trigger when ever projection screen showing.
     * @param isShowing : true if projection screen is in foreground
     */
    @Override
    public void onProjectionScreenShowing(boolean isShowing) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "onProjectionScreenShowing.." + isShowing);
        if (isShowing) {
            closeCarLifeActivity();
        }
        sLogUtility.info(PhoneHmiLogIds.CLA_PROJECTION_SCREEN_SHOWING,
                "isShowing - " + isShowing);
        TraceLog.exitLog();
    }

    /**
     * @Brief Method used to trigger when ever carlife connecting screen showing.
     * @param isShowing : true if projection screen is in foreground
     */
    @Override
    public void onCarLifeConnectingScreenShowing(boolean isShowing) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "onCarLifeConnectingScreenShowing.." + isShowing);
        if (isShowing) {
            HistoricalData.setHistoricalDataMap(PhoneHmiConstants.KEY_CL_ACTIVITY_CLOSED_STATUS,
                    true);
            closeCarLifeActivity();
        }
        sLogUtility.info(PhoneHmiLogIds.CLA_CL_CONNECTING_SHOWING,
                "isShowing - " + isShowing);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to notify package name while top activity changed.
     * @param packageName : package name.
     */
    @Override
    public void packageNameOnTopActivityChanged(String packageName) {
        //Do nothing
    }

    /**
     * @brief life cycle method hits when activity destroys.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        if (mProjectionDetailsPresenter != null) {
            mProjectionDetailsPresenter.removeView(this);
        }
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.removeConnectionListener(this);
        }
        if (mPhoneCallbackManagerModel != null) {
            mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants
                    .TYPE_CL_CONNECTING_SHOWING, this);
        }
        stopTimer();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify carlife projection status.
     */
    @Override
    public void carLifeOnFinishStatus() {
        boolean isCarLifeActivityAlreadyClosed = PhoneUtilities.getCarLifeActivityClosedStatus();
        //CACDF-74786 : If the CL activity is finished when CL connecting
        //screen is displayed, do not finish the CL activity again.
        if (!isCarLifeActivityAlreadyClosed) {
            closeCarLifeActivity();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "closeCarLifeActivity called from carLifeOnFinishStatus");
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CL activity already finished..");
        }
        HistoricalData.setHistoricalDataMap(PhoneHmiConstants.KEY_CL_ACTIVITY_CLOSED_STATUS,
                false);

    }

    /**
     * @brief Function used to load CarLife activity.
     */
    private void loadScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Load CarLife screen");
        mIsServiceStartBroadcastInvoked = false;
        List<DeviceData> deviceList;
        deviceList = mDeviceDetailsPresenter.getCarLifeSupportedDevices();
        if (deviceList != null && !deviceList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "size: " + deviceList.size());
            sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_DEVICELIST_SIZE,
                    deviceList.size());
            if (getSupportFragmentManager() != null) {
                FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
                fragmentTransaction.add(R.id.frame_layout_car_life_parent, mCarlifeDeviceListFragment)
                        .commitAllowingStateLoss();
            }

        } else {
            sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_ACTIVITY_DEVICE_LIST_IS_EMPTY);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CarLife Activity onCreate No Phone connected");
            if (getSupportFragmentManager() != null) {
                FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
                fragmentTransaction.add(R.id.frame_layout_car_life_parent, mCarlifeNoPhoneConnectedFragment)
                        .commitAllowingStateLoss();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify service connected status.
     */
    @Override
    public void notifyServiceConnected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "CarLife Activity notifyServiceConnected "
                        + mIsServiceStartBroadcastInvoked);
        sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_ACTIVITY_NOTIFY_SERVICE_CONNECTED,
                mIsServiceStartBroadcastInvoked);
        if (mIsServiceStartBroadcastInvoked) {
            loadScreen();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CarLife Activity notifyServiceConnected "
                            + "mIsServiceStartBroadcastInvoked false");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle onResume.
     */
    private void handleOnResume() {
        TraceLog.entryLog();
        setShowing(true);
        //CACDF-72016 : set fake highlight during CL.
        mProjectionDetailsPresenter.setClScreenShowStatus(true);
        PhoneMenuBarSupport.getInstance(getApplicationContext())
                .setOrRemoveMenuBarHighlight(PhoneHmiConstants.APPS_PACKAGE, true);

        //Tune knob is subscribed.
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.registerForTuneKnobEvents(true);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_CARLIFE_ON_RESUME_DEVICE_DETAILS_PRESENTER_NULL);
        }
        //CACDF-63645 : [Compass M4][CarLife]Device select screen is still
        //shown when no device is connected.
        //Updating CarLife Activity when onResume triggered.
        if (mCarlifeDeviceListFragment != null) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_DEVICE_LIST_UPDATING);
            mCarlifeDeviceListFragment.updateCarLifeList();
            updateCarLifeActivity();
        } else {
            // Do nothing
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mCarlifeDeviceListFragment is null");
            sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_DEVICE_LIST_FRAGMENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to stop timer
     */
    private void stopTimer() {
        TraceLog.entryLog();
        if (mTimer != null) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_ACTIVITY_CANCEL_TIMER);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CarLife_activity_Cancel_Timer");
            mTimer.cancel();
        } else {
            sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_ACTIVITY_CANCEL_TIMER_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CarLife_activity_Cancel_Timer_is_Null");
        }
        TraceLog.exitLog();
    }
}
