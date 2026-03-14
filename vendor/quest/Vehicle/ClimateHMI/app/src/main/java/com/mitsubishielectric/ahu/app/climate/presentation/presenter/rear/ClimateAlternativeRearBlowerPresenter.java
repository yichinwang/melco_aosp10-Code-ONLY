/**
 * @file      ClimateAlternativeRearBlowerPresenter.java
 * @brief     ClimateAlternativeRearBlowerPresenter loads the Fragments presenter class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.ClimateRearModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.IClimateRearModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.IClimateRearModelNotifier;
import com.mitsubishielectric.ahu.app.climate.presentation.view.rear.IClimateAlternativeRearBlowerFragment;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the presenter interface for th rear model class and view.
 */
public class ClimateAlternativeRearBlowerPresenter implements IClimateRearBlowerPresenter {

    /**
     * Instance of the Context.
     */
    private Context mContext;

    /**
     * Instance of the IClimateRearFragment;
     */
    private IClimateAlternativeRearBlowerFragment mViewNotifier;

    /**
     * Instance of the IClimateRearModel.
     */
    private IClimateRearModel mClimateRearModel;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the handler
     */
    private Handler mHandler;

    /**
     * Instance of the log utility.
     */
    private ScreenConfig mScrConfig;

    /**
     * Instance of the log climate rear model notifier.
     */
    private IClimateRearModelNotifier mClimateRearModelNotifier = new IClimateRearModelNotifier() {
        /**
         * @param updateStatus Changed sync status.
         * @brief Interface to notify change in Sync status.
         */
        @Override
        public void onFeatureUpdatedCompleted(int updateStatus) {

        }

        /**
         * @brief Method to update the View when model notify Rear HVAC status change.
         * @param status Rear HVAC Control Status.
         */
        @Override
        public void onRearHvacControlAutoStatusChanged(int status) {
        }

        /**
         * @param tempString Temp status.
         * @brief method to update the view of the Temperature view.
         */
        @Override
        public void onUpdateLeftTemperatureStatus(String tempString, int valid) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief method to update the view of the right Temperature view.
         * @param temperature Temp status.
         */
        @Override
        public void onUpdateLeftTemperatureStatus(int temperature) {

        }

        /**
         * @param tempString Temp status.
         * @brief method to update the view of the right Temperature view.
         */
        @Override
        public void onUpdateRightTemperatureStatus(String tempString, int valid) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief method to update the view of the Temperature view.
         * @param temperature Temp status.
         */
        @Override
        public void onUpdateRightTemperatureStatus(int temperature) {
        }

        /**
         * @param state status value.
         * @brief Method to update the sync status.
         */
        @Override
        public void onSyncStateUpdate(int state) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @param state status value.
         * @brief Method to update the sync status.
         */
        @Override
        public void onLockStateUpdate(int state) {
            TraceLog.entryLog();
            if (state == Constants.FEATURE_NOT_AVAILABLE) {
                mViewNotifier.hideLockFeatureView();
            } else {
                mViewNotifier.showLockFeatureView();
                mLogUtility.info(Constants.LOG_CLIMATE_REAR_LOCK_STATUS,
                        "Lock State is:" + state);
                if (state == HvacServiceInterfaceConstants.LockedStatus.ON) {
                    mViewNotifier.updateLockView(Util.getColorResource(mContext,
                            ResourceConstants.HIGHLIGHTE_TERTIARY), true);
                    mViewNotifier.updateLockImage(Util.getDrawableResource(mContext,
                            ResourceConstants.IC_LOCK_40));

                } else if (state == HvacServiceInterfaceConstants.LockedStatus.OFF) {
                    mViewNotifier.updateLockView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                    mViewNotifier.updateLockImage(Util.getDrawableResource(mContext,
                            ResourceConstants.IC_UNLOCK_40));
                } else {
                    TraceLog.log(TAG, "Rear Lock status is SNA" + state);
                    mLogUtility.debug(Constants.LOG_CLIMATE_REAR_LOCK_STATUS_SNA);
                    mViewNotifier.updateLockView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                    mViewNotifier.updateLockImage(Util.getDrawableResource(mContext,
                            ResourceConstants.IC_UNLOCK_40));
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @param state status value.
         * @brief Method to update the Auto status.
         */
        @Override
        public void onAutoStateUpdate(int state) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @param status status value.
         * @brief Method to update the BlowerSpeed status.
         */
        @Override
        public void onUpdateBlowerSpeed(int status) {
            TraceLog.entryLog();
            TraceLog.log(Log.DEBUG, Constants.TAG, "Rear blower speed :" + status);
            mLogUtility.debug(Constants.LOG_CLIMATE_REAR_BLOWER_SPEED, status);
            mViewNotifier.updateBlowerSpeedView(status);
            TraceLog.exitLog();
        }

        /**
         * @param status status value.
         * @brief Method to update the RearModeView status.
         */
        @Override
        public void onUpdateRearModeViewStatus(int status) {
        }

        /**
         * @brief Interface to notify change in Airflow status to Face.
         * @param airFlowStatus Changed Airflow status.
         */
        @Override
        public void onAirFlowBilevelChanged(int airFlowStatus) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @param airFlowStatus Changed Airflow status.
         * @brief Interface to notify change in Airflow status to Face.
         */
        @Override
        public void onAirFlowPanelChanged(int airFlowStatus) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief hide left temp view.
         */
        @Override
        public void hideLeftTemperatureView() {

        }

        /**
         * @brief hide right temp view.
         */
        @Override
        public void hideRightTemperatureView() {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @breif Method to get left & right temp availability.
         */
        @Override
        public void onAvailabilityReceived(boolean leftTemp, boolean rightTemp, boolean rearZoneTemp) {
            mViewNotifier.onInitViewAnimation(leftTemp, rightTemp, rearZoneTemp);
        }

        /**
         * @brief Interface to notify rear blower increment button status.
         * @param status : status value.
         */
        @Override
        public void onRearBlowerIncrementReceived(int status) {

        }

        /**
         * @brief Interface to notify rear blower decrement button status.
         * @param status : status value.
         */
        @Override
        public void onRearBlowerDecrementReceived(int status) {

        }

        /**
         * @brief Interface to notify rear blower status
         * @param status : status value
         */
        @Override
        public void onRearBlowerStatus(int status) {
            mViewNotifier.updateRearBlowerOnOffView(status);
        }

        /**
         * @breif Method to notify air flow status.
         * @param status : status value
         */
        @Override
        public void onAirflowStatus(int status) {
            mViewNotifier.updateRearBlowerAvailability(status);
        }

        /**
         * @param airFlowStatus Changed Airflow status.
         * @brief Interface to notify change in Airflow status to Face.
         */
        @Override
        public void onAirFlowFloorChanged(int airFlowStatus) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }
    };

    /**
     * @param iClimateRearFragment View notifier.
     * @param context              Current context.
     * @brief Default constructor for the class.
     */
    public ClimateAlternativeRearBlowerPresenter(IClimateAlternativeRearBlowerFragment iClimateRearFragment,
                                                 Context context, ITouchUpdater updater) {
        mScrConfig = ScreenConfig.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        this.mContext = context;
        this.mViewNotifier = iClimateRearFragment;
        this.mClimateRearModel = new ClimateRearModel();
        this.mClimateRearModel.addModelNotifier(mClimateRearModelNotifier);
        this.mHandler = new HvacPageTouchHandler(updater);
    }

    /**
     * @brief Method to init the observer.
     */
    @Override
    public void start() {
        TraceLog.entryLog();
        mClimateRearModel.startObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get all the properties.
     */
    @Override
    public void updateInitialState() {
        mClimateRearModel.getAllInitialProperty();
    }

    /**
     * @brief Method to update the touch event.
     */
    @Override
    public void onTouchEvent(int viewId, boolean action) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(Constants.TouchHandler.VIEW_ID, viewId);
        bundle.putBoolean(Constants.TouchHandler.KEY_STATUS, action);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.WARN, TAG, "notifyPropertyChange: Handler NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the sync state.
     */
    @Override
    public void setSyncState(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.setNewSyncState(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Lock state.
     */
    @Override
    public void setLockState(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.setNewLockStatus(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the off state.
     * @param pressStatus : Current press status.
     */
    @Override
    public void setOffState(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.setRearOffState(HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS,
                pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the sync state.
     */
    @Override
    public void setAutoState(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.setNewAutoState(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @param speed       Blower speed.
     * @param pressStatus Button Press status.
     * @breif Method to update the blower speed.
     */
    @Override
    public void onBlowerSpeedSelected(int speed, int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.setBlowerSpeed(HvacServiceInterfaceConstants
                .FeatureKind.REAR_TEMPERATURE_SELECT, speed, pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to un subscribe the observer.
     */
    @Override
    public void stop() {
        TraceLog.entryLog();
        mClimateRearModel.stopObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update panel/floor mixed status
     * @param pressStatus : Pressed status.
     */
    @Override
    public void setPanelFloorState(int pressStatus) {
        mClimateRearModel.setPanelFloorState(pressStatus);
    }

    /**
     * @param pressStatus Button Press status.
     * @brief Method to update panel status.
     */
    @Override
    public void setPanelState(int pressStatus) {
        mClimateRearModel.setPanelState(pressStatus);
    }

    /**
     * @param pressStatus Button Press status.
     * @brief Method to update floor status.
     */
    @Override
    public void setFloorState(int pressStatus) {
        mClimateRearModel.setFloorState(pressStatus);
    }

    /**
     * @brief Method to update Right/Left Temperature status change to service.
     */
    @Override
    public void onStatusTemperatureSelect(int viewId, int progress) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get availability state.
     */
    private void initAnimation() {
        mClimateRearModel.getAvailabilityForAnim();
    }

    /**
     * @brief Method to update the View when model notify Blower speed status change.
     */
    private void updateBlowerSpeed() {
        int fanSpeed = mClimateRearModel.getRearBlowerSpeed();
        mViewNotifier.updateBlowerSpeedView(fanSpeed);
    }
}
