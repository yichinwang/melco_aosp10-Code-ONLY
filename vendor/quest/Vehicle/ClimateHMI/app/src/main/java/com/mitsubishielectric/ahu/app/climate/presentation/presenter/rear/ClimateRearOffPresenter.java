/**
 * @file ClimateRearOffPresenter.java
 * @brief ClimateRearOffPresenter class act as a interface between climate rear off view
 *        and climate front off model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.IRearOffModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.IRearOffModelNotifier;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.RearOffModel;
import com.mitsubishielectric.ahu.app.climate.presentation.view.rear.IClimateRearOffPage;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief ClimateRearOffPresenter class act as a interface between climate
 *        front off view and climate rear off model.
 */
public class ClimateRearOffPresenter implements IClimateRearOffPresenter, IRearOffModelNotifier {

    /**
     * @breif Instance of the interface.
     */
    private IClimateRearOffPage mViewNotifier;

    /**
     * @breif Instance of the context.
     */
    private Context mContext;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the rear model.
     */
    private IRearOffModel mIRearOffModel;

    /**
     * Instance of the handler
     */
    private Handler mHandler;

    /**
     * @breif Default constructor.
     * @param context Current context.
     * @param climateRearOffPage Climate rear off page.
     */
    public ClimateRearOffPresenter(Context context, IClimateRearOffPage climateRearOffPage,
                                   ITouchUpdater updater) {
        TraceLog.entryLog();
        mContext = context;
        mViewNotifier = climateRearOffPage;
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        this.mHandler = new HvacPageTouchHandler(updater);
        initRearModel();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to init the  model.
     */
    @Override
    public void initRearModel() {
        mIRearOffModel = new RearOffModel();
        mIRearOffModel.addPresenterListener(this);
    }

    /**
     * @brief get all the initial property.
     */
    @Override
    public void updateInitialStatus() {
        mIRearOffModel.updateInitialState();
    }

    /**
     * @brief Method to load component values in Climate Front Off Fragment.
     */
    @Override
    public void start() {
        TraceLog.entryLog();
        mIRearOffModel.startObserving();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Max Defrost status to the Service.
     * @param status : max defrost press status.
     */
    @Override
    public void setMaxDefrostViewChanged(int status) {
        TraceLog.entryLog();
        mIRearOffModel.toggleMaxDefrost(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Rear Defrost status to the Service.
     * @param status : max defrost press status.
     */
    @Override
    public void setRearDefrostViewChanged(int status) {
        TraceLog.entryLog();
        mIRearOffModel.toggleRearDefrost(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Climate power status to the Service.
     * @param status : power status.
     */
    @Override
    public void setClimateStatusViewChanged(int status) {
        TraceLog.entryLog();
        mIRearOffModel.toggleClimatePowerStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Lock state.
     */
    @Override
    public void setLockState(int pressStatus) {
        TraceLog.entryLog();
        mIRearOffModel.setNewLockStatus(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the action of the touch event.
     * @param viewId Current view id.
     * @param action Current user action the view.
     */
    @Override
    public void onViewTouchEvent(int viewId, boolean action) {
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
     * @brief Method to update the fragment stop observer.
     */
    @Override
    public void stop() {
        TraceLog.entryLog();
        mIRearOffModel.stopObserving();
        TraceLog.exitLog();
    }

    /**
     * @breif collecting the remaining the wl details.
     */
    @Override
    public void collectWlDetails() {
        ArrayList<ClimateProperty> features = mIRearOffModel.getWlPropertyDetails();
        for (ClimateProperty property : features) {
            switch (property.getPropertyType()) {
                case HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC:
                    mViewNotifier.updateWlSyncFeature(property.getAvailability(),
                            property.getData());
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL:
                    mViewNotifier.updateWlBlowerFeature(property.getAvailability(),
                            property.getData());
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE:
                    mViewNotifier.updateWlAutoFeature(property.getAvailability(),
                            property.getData());
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
                    mViewNotifier.updateWlRecirculationFeature(property.getAvailability(),
                            property.getData());
                    break;

                default:
                    TraceLog.log(Log.DEBUG, Constants.TAG, "Feature not available");
                    break;
            }
        }
    }

    /**
     * @brief Interface to notify change in max defrost status.
     * @param maxDefrostStatus : Changed max defrost status.
     */
    @Override
    public void onMaxDefrostChanged(int maxDefrostStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, Constants.TAG, "Max Defrost :" + maxDefrostStatus);
        mLogUtility.debug(Constants.LOG_CLIMATE_MAX_DEFROST_STATUS, maxDefrostStatus);

        if (maxDefrostStatus == Constants.FEATURE_NOT_AVAILABLE) {
            mViewNotifier.hideMaxDefrostView();

        } else {
            mViewNotifier.showMaxDefrostView();

            if (maxDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.ON) {
                TraceLog.log(TAG, "Max defrost status is ON");
                mLogUtility.info(Constants.LOG_CLIMATE_MAX_DEFROST_STATUS_ON);
                mViewNotifier.updateMaxDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);

            } else if (maxDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.OFF) {
                TraceLog.log(TAG, "Max defrost status is Off");
                mLogUtility.info(Constants.LOG_CLIMATE_MAX_DEFROST_STATUS_OFF);
                mViewNotifier.updateMaxDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);

            } else if (maxDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.BLINK) {
                TraceLog.log(TAG, "Max defrost status is BLINK");
                mLogUtility.info(Constants.LOG_CLIMATE_MAX_DEFROST_STATUS_BLINK);

            } else {
                TraceLog.log(TAG, "Max defrost status is SNA");
                mLogUtility.info(Constants.LOG_CLIMATE_MAX_DEFROST_STATUS_SNA);
                mViewNotifier.updateMaxDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to notify change in rear defrost status.
     * @param rearDefrostStatus : Changed rear defrost status.
     */
    @Override
    public void onRearDefrostChanged(int rearDefrostStatus) {
        TraceLog.entryLog();
        mLogUtility.debug(Constants.LOG_CLIMATE_REAR_LOCK,
                "Rear defrost status:" + rearDefrostStatus);
        if (rearDefrostStatus == Constants.FEATURE_NOT_AVAILABLE) {
            mViewNotifier.hideRearDefrostView();

        } else {
            mViewNotifier.showRearDefrostView();

            if (rearDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.ON) {
                mViewNotifier.updateRearDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);
                TraceLog.log(TAG, "Rear defrost status is ON");
                mLogUtility.info(Constants.LOG_CLIMATE_REAR_DEFROST_STATUS_ON);

            } else if (rearDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.OFF) {
                mViewNotifier.updateRearDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
                TraceLog.log(TAG, "Rear defrost status is OFF");
                mLogUtility.info(Constants.LOG_CLIMATE_REAR_DEFROST_STATUS_OFF);

            } else if (rearDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.BLINK) {
                mViewNotifier.updateRearDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
                TraceLog.log(TAG, "Rear defrost status is BLINK");
                mLogUtility.info(Constants.LOG_CLIMATE_REAR_DEFROST_STATUS_BLINK);

            } else {
                TraceLog.log(TAG, "Rear defrost status is SNA");
                mLogUtility.info(Constants.LOG_CLIMATE_REAR_DEFROST_STATUS_SNA);
                mViewNotifier.updateRearDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
            }
        }
        TraceLog.exitLog();
    }

    @Override
    public void onRearLockStateChanged(int lockStatus) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "Rear off Lock status is " + lockStatus);
        mLogUtility.debug(Constants.LOG_CLIMATE_REAR_LOCK, "Rearlockstatus:" + lockStatus);
        if (lockStatus == Constants.FEATURE_NOT_AVAILABLE) {
            mViewNotifier.hideRearLockView();
        } else {
            mViewNotifier.showRearLockView();
            if (lockStatus == HvacServiceInterfaceConstants.LockedStatus.ON) {
                mViewNotifier.updateRearLockView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);
                TraceLog.log(TAG, "Rear Lock status is ON");
                mLogUtility.debug(Constants.LOG_CLIMATE_REAR_LOCK_STATUS_OFF);
            } else if (lockStatus == HvacServiceInterfaceConstants.LockedStatus.OFF) {
                mViewNotifier.updateRearLockView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
                TraceLog.log(TAG, "Rear Lock status is OFF");
                mLogUtility.debug(Constants.LOG_CLIMATE_REAR_LOCK_STATUS_OFF);
            } else if (lockStatus == HvacServiceInterfaceConstants.LockedStatus.BLINK) {
                TraceLog.log(TAG, "Rear Lock status is BLINK");
                mLogUtility.debug(Constants.LOG_CLIMATE_REAR_LOCK_STATUS_BLINK);
            } else {
                TraceLog.log(TAG, "Rear Lock status is SNA");
                mLogUtility.debug(Constants.LOG_CLIMATE_REAR_LOCK_STATUS_SNA);
                mViewNotifier.updateRearLockView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to notify change in rear defrost status.
     */
    @Override
    public boolean getRightTempState() {
        return mIRearOffModel.getRightTempState();
    }

    /**
     * @brief Interface to notify change in rear defrost status.
     */
    @Override
    public boolean getLeftTempState() {
        return mIRearOffModel.getLeftTempState();
    }
}
