/**
 * @file       ClimateWidgetDetailsPresenter.java
 * @brief      ClimateWidgetDetailsPresenter Presenter class manage to provide the communication between
 *             the ClimateWidgetDetails  view and model.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.ClimateWidgetDetailsModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IClimateWidgetDetailsModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IClimateWidgetDetailsModelNotifier;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IClimateWidgetDetailsPage;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Presenter class to provide the communication structure between view and model class
 */
public class ClimateWidgetDetailsPresenter implements IClimateWidgetDetailsPresenter,
        IClimateWidgetDetailsModelNotifier, ITouchUpdater {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * @brief Instance of the ClimateWidgetDetailsPage.
     */
    private IClimateWidgetDetailsPage mClimateWidgetDetailsPage;

    /**
     * Instance of the current context.
     */
    private Context mContext;

    /**
     * Instance for the current IClimateWidgetDetailsModel;
     */
    private IClimateWidgetDetailsModel mClimateWidgetDetailsModel;

    /**
     * Instance of touch handler.
     */
    private Handler mTouchHandler;

    /**
     * Instnace of the util.
     */
    private IUtil mUtil;

    /**
     * @breif Default constructor
     */
    public ClimateWidgetDetailsPresenter(IClimateWidgetDetailsPage iClimateWidgetDetailsPage,
                                         Context context) {
        mContext = context;
        mTouchHandler = new HvacPageTouchHandler(this);
        mUtil = Util.getInstance();
        mClimateWidgetDetailsPage = iClimateWidgetDetailsPage;
        mClimateWidgetDetailsModel = new ClimateWidgetDetailsModel();
        mClimateWidgetDetailsModel.addNotifierListener(this);
        mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @brief Method to init the required observer.
     */
    @Override
    public void initObserver() {
        mClimateWidgetDetailsModel.registerObserver();
    }

    /**
     * @brief Method to collect all the availability
     */
    @Override
    public void collectPropertyAvailability() {
        mClimateWidgetDetailsModel.checkAvailability();
    }

    /**
     * @brief Method to collect all the availability
     */
    @Override
    public void reUpdatePropertyDetails() {
        mClimateWidgetDetailsModel.reUpdateDetails();
    }

    /**
     * @brief Method for detecting the touch event.
     */
    @Override
    public void onViewTouchEvent(int viewId, boolean isPressed) {
        Bundle bundle = new Bundle();
        bundle.putInt(Constants.TouchHandler.VIEW_ID, viewId);
        bundle.putBoolean(Constants.TouchHandler.KEY_STATUS, isPressed);

        Message msg = new Message();
        msg.setData(bundle);

        if (mTouchHandler != null) {
            mTouchHandler.sendMessage(msg);
        } else {
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_NULL);
            TraceLog.log(Log.WARN, TAG, "notifyPropertyChange: Handler NULL");
        }
    }

    /**
     * @brief Method to update Sync status change to service.
     */
    @Override
    public void setSyncViewChanged() {
        mClimateWidgetDetailsModel.toggleSync();
    }

    /**
     * @brief Method to update Max Ac status change to service.
     */
    @Override
    public void setMaxAcViewChanged() {
        mClimateWidgetDetailsModel.toggleMaxAc();
    }

    /**
     * @brief Method to update Auto status change to service.
     */
    @Override
    public void setAutoViewChanged() {
        mClimateWidgetDetailsModel.toggleAutoButton();
    }

    /**
     * @brief Method to update Sync status change to service.
     * @param status New status change.
     */
    @Override
    public void onSyncViewChanged(int status) {
        int powerStatus = mClimateWidgetDetailsModel.getFrontHvacPowerStatus();
        TraceLog.log(Log.INFO, TAG, "onSyncViewChanged status: " + status + " powerStatus: " + powerStatus);
        mLoggerInstance.info(Constants.LOG_CLIMATE_WIDGET_DETAIL_PRESENTER,
                "onSyncViewChanged status: " + status + " powerStatus: " + powerStatus);
        if (status == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateWidgetDetailsPage.hideSyncFeatureView();

        } else {
            mClimateWidgetDetailsPage.showSyncFeatureView();
            if (status == Constants.STATUS_ON) {
                mClimateWidgetDetailsPage.updateSyncView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);
            } else {
                if (ScreenConfig.getInstance().isEightPointFour()) {
                    mClimateWidgetDetailsPage.updateSyncView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_TRANSPARENT), false);
                } else {
                    mClimateWidgetDetailsPage.updateSyncView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                }
            }
        }
    }

    /**
     * @brief Method to update Max Ac status change to service.
     * @param status New status change.
     */
    @Override
    public void onMaxAcViewChanged(int status) {
        int powerStatus = mClimateWidgetDetailsModel.getFrontHvacPowerStatus();
        TraceLog.log(Log.INFO, TAG, "onMaxAcViewChanged status: " + status + " powerStatus: " + powerStatus);
        mLoggerInstance.info(Constants.LOG_CLIMATE_WIDGET_DETAIL_PRESENTER,
                "onMaxAcViewChanged status: " + status + " powerStatus: " + powerStatus);
        if (status == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateWidgetDetailsPage.hideMaxAcFeatureView();

        } else {
            mClimateWidgetDetailsPage.showMaxAcFeatureView();
            if (status == Constants.STATUS_ON) {
                mClimateWidgetDetailsPage.updateMaxAcView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);
            } else {
                if (ScreenConfig.getInstance().isEightPointFour()) {
                    mClimateWidgetDetailsPage.updateMaxAcView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_TRANSPARENT), false);
                } else {
                    mClimateWidgetDetailsPage.updateMaxAcView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                }
            }
        }
    }

    /**
     * @brief Method to update Auto status change to service.
     * @param status New status change.
     */
    @Override
    public void onAutoViewChanged(int status) {
        if (status == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateWidgetDetailsPage.hideAutoFeatureView();
        } else {
            mClimateWidgetDetailsPage.showAutoFeatureView();
            if (status == Constants.STATUS_ON) {
                mClimateWidgetDetailsPage.updateAutoView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);
                mClimateWidgetDetailsModel.updateAirFlowAutoMode();
            } else {
                if (ScreenConfig.getInstance().isEightPointFour()) {
                    mClimateWidgetDetailsPage.updateAutoView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_TRANSPARENT), false);
                } else {
                    mClimateWidgetDetailsPage.updateAutoView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                }
                mClimateWidgetDetailsModel.updateAirFlowManualMode();
            }
        }
    }

    /**
     * @brief Method to update the View when model notify AIR FLOW TO WINDSHIELD status change.
     * @param airFlowStatus Status of the Airflow to Windshield.
     */
    @Override
    public void onAirFlowWindShieldChanged(int airFlowStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onAirFlowWindShieldChanged_Pnet" + airFlowStatus);
        mLoggerInstance.info(Constants.LOG_CLIMATE_WIDGET_DETAIL_PRESENTER,
                "onAirFlowWindShieldChanged_Pnet" + airFlowStatus);
        mClimateWidgetDetailsPage.updateAirFlowWindShieldView(Util.getColorResource(mContext,
                ResourceConstants.HIGHLIGHTE_TERTIARY), Util.getAirflowWindshieldDrawable(mContext),
                airFlowStatus == Constants.STATUS_ON);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify AIR FLOW TO FACE status change.
     * @param airFlowStatus Status of the Airflow to face.
     */
    @Override
    public void onAirFlowPanelChanged(int airFlowStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onAirFlowPanelChanged_Pnet" + airFlowStatus);
        mLoggerInstance.info(Constants.LOG_CLIMATE_WIDGET_DETAIL_PRESENTER,
                "onAirFlowPanelChanged_Pnet" + airFlowStatus);
        mClimateWidgetDetailsPage.updateAirFlowPanelView(Util.getColorResource(mContext,
                ResourceConstants.HIGHLIGHTE_TERTIARY), Util.getAirflowDashboardDrawable(mContext),
                airFlowStatus == Constants.STATUS_ON);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify AIR FLOW TO FEET status change.
     * @param airFlowStatus Status of the Airflow to Feet.
     */
    @Override
    public void onAirFlowFloorChanged(int airFlowStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onAirFlowFloorChanged_Pnet" + airFlowStatus);
        mLoggerInstance.info(Constants.LOG_CLIMATE_WIDGET_DETAIL_PRESENTER,
                "onAirFlowFloorChanged_Pnet" + airFlowStatus);
        mClimateWidgetDetailsPage.updateAirFlowFloorView(Util.getColorResource(mContext,
                ResourceConstants.HIGHLIGHTE_TERTIARY), Util.getAirflowFloorDrawable(mContext),
                airFlowStatus == Constants.STATUS_ON);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify AIR FLOW TO FEET/PANEL status change.
     * @param airFlowStatus Status of the Airflow to Feet.
     */
    @Override
    public void onAirFlowPanelFloorChanged(int airFlowStatus) {
        TraceLog.entryLog();
        if (ScreenConfig.getInstance().isWidgetAirflowView()) {
            mClimateWidgetDetailsPage.updateAirFlowPanelFloorView(Util.getColorResource(mContext,
                    ResourceConstants.HIGHLIGHTE_TERTIARY), Util.getAirflowPanelFloorDrawable(mContext),
                    airFlowStatus == Constants.STATUS_ON);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify AIR FLOW TO WINDSHIELD/FEET status change.
     * @param airFlowStatus Status of the Airflow to Feet.
     */
    @Override
    public void onAirFlowWindshieldFloorChanged(int airFlowStatus) {
        TraceLog.entryLog();
        if (ScreenConfig.getInstance().isWidgetAirflowView()) {
            mClimateWidgetDetailsPage.updateAirFlowWindshieldFloorView(Util.getColorResource(mContext,
                    ResourceConstants.HIGHLIGHTE_TERTIARY), Util.getAirflowWindshieldFloorDrawable(mContext),
                    airFlowStatus == Constants.STATUS_ON);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Driver temp
     */
    @Override
    public void onLeftTemperatureChanged(int temperature) {
        mClimateWidgetDetailsPage.showLeftTemperatureFeatureView();
        mClimateWidgetDetailsPage.updateLeftTemperatureView(temperature);
    }

    /**
     * @brief Method to update the View when model notify RIGHT TEMPERATURE change.
     * @param temperature Left Temperature value.
     */
    @Override
    public void onLeftTemperatureChanged(String temperature) {
        TraceLog.entryLog();

        if (temperature.equalsIgnoreCase(ResourceConstants.TEMP_HI)
                || temperature.equalsIgnoreCase(ResourceConstants.TEMP_LOW)) {
            temperature = Util.getStringResource(mContext, temperature);
        }
        mClimateWidgetDetailsPage.showLeftTemperatureFeatureView();
        mClimateWidgetDetailsPage.updateLeftTemperatureView(temperature);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify LEFT TEMPERATURE change.
     * @param temperature Right Temperature value.
     */
    @Override
    public void onRightTemperatureChanged(String temperature) {
        TraceLog.entryLog();

        if (temperature.equalsIgnoreCase(ResourceConstants.TEMP_HI)
                || temperature.equalsIgnoreCase(ResourceConstants.TEMP_LOW)) {
            temperature = Util.getStringResource(mContext, temperature);
        }
        mClimateWidgetDetailsPage.showRightTemperatureFeatureView();
        mClimateWidgetDetailsPage.updateRightTemperatureView(temperature);

        TraceLog.exitLog();
    }

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Passenger temp.
     */
    @Override
    public void onRightTemperatureChanged(int temperature) {
        mClimateWidgetDetailsPage.showRightTemperatureFeatureView();
        mClimateWidgetDetailsPage.updateRightTemperatureView(temperature);
    }

    /**
     * @brief Method to hide the Left temp view. */
    @Override
    public void hideLeftTemperatureView() {
        TraceLog.entryLog();
        mClimateWidgetDetailsPage.hideLeftTemperatureFeatureView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show the Left temp view. */
    @Override
    public void showLeftTemperatureView() {
        TraceLog.entryLog();
        mClimateWidgetDetailsPage.showLeftTemperatureFeatureView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide the Right temp view. */
    @Override
    public void hideRightTemperatureView() {
        TraceLog.entryLog();
        mClimateWidgetDetailsPage.hideRightTemperatureFeatureView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show the right temp view. */
    @Override
    public void showRightTemperatureView() {
        TraceLog.entryLog();
        mClimateWidgetDetailsPage.showRightTemperatureFeatureView();
        TraceLog.exitLog();
    }

    /**
     * Method to update the power change. Hiding the button which can overlap off fragment
     * button.
     * @param status Current status.
     */
    @Override
    public void onPowerStatusChanged(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "HVAC_POWER status" + status);
        mLoggerInstance.info(Constants.LOG_CLIMATE_WIDGET_DETAIL_PRESENTER,
                "HVAC_POWER status" + status);
        if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
                || status == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA) {
            onMaxAcViewChanged(Constants.FEATURE_NOT_AVAILABLE);
            onSyncViewChanged(Constants.FEATURE_NOT_AVAILABLE);
            onAutoViewChanged(Constants.FEATURE_NOT_AVAILABLE);
        } else {
            mClimateWidgetDetailsPage.showMaxAcFeatureView();
            mClimateWidgetDetailsPage.showSyncFeatureView();
        }
    }

    /**
     * @brief Method to update the View when model notify SYNC status change.
     * @param completed SYNC Status.
     */
    @Override
    public void onFeatureUpdatedCompleted(int completed) {
        TraceLog.entryLog();
        int status = mClimateWidgetDetailsModel.getFrontHvacPowerStatus();
        if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
                || status == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA) {
            TraceLog.log(Log.INFO, Constants.TAG, "HVAC_POWER status is off :" + status);
            mLoggerInstance.info(Constants.LOG_CLIMATE_WIDGET_DETAIL_PRESENTER,
                    "HVAC_POWER status is off :" + status);
        } else {
            if (status != HvacServiceInterfaceConstants.PowerIndicationStatus.INVALID) {
                boolean isAuto = mClimateWidgetDetailsModel.isPowerModeAutoActive();
                if (isAuto) {
                    mClimateWidgetDetailsModel.updateAirFlowAutoMode();
                } else {
                    mClimateWidgetDetailsModel.updateAirFlowManualMode();
                }
            } else {
                TraceLog.log(Log.INFO, Constants.TAG, "HVAC_POWER status is invalid" + status);
            }

        }
        TraceLog.log(Constants.TAG, "onFeatureUpdatedCompleted" + status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister observer.
     */
    @Override
    public void unRegisterObserver() {
        mClimateWidgetDetailsModel.unRegisterObserver();
    }

    /**
     * @brief Method to update Air Flow Defrost status change to service.
     */
    @Override
    public void setAirflowWindshieldChanged() {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.toggleAirFlowWindshield();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Air Flow Face status change to service.
     */
    @Override
    public void setAirFlowPanelViewChanged() {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.toggleAirFlowPanel();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Air Flow Feet status change to service.
     */
    @Override
    public void setAirFlowFloorViewChanged() {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.toggleAirFlowFloor();
        TraceLog.exitLog();
    }

    @Override
    public void onAirFlowPanelFloorViewChanged() {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.toggleAirFlowPanelFloor();
        TraceLog.exitLog();
    }

    @Override
    public void onAirFlowWindshieldFloorViewChanged() {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.toggleAirFlowWindshieldFloor();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Left Temperature Down status change to service.
     */
    @Override
    public void onLeftTemperatureDown(int pressStatus) {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.decrementLeftTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Left Temperature Up status change to service.
     */
    @Override
    public void onLeftTemperatureUp(int pressStatus) {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.incrementLeftTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Right Temperature Down status change to service.
     */
    @Override
    public void onRightTemperatureDown(int pressStatus) {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.decrementRightTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * Method to update Left Temperature select status change to service.
     */
    @Override
    public void onLeftTemperatureSelect(int progress) {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.selectLeftTemperature(progress);
        TraceLog.exitLog();
    }

    /**
     * Method to update Right Temperature select status change to service.
     */
    @Override
    public void onRightTemperatureSelect(int progress) {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.selectRightTemperature(progress);
        TraceLog.exitLog();
    }

    /**
     * @breif Instnace of the left temp zone.
     * @return status.
     */
    @Override
    public int getLeftTemperatureZone() {
        return mClimateWidgetDetailsModel.getLeftTemperatureZone();
    }

    /**
     * @breif Instnace of the left temp zone.
     * @return status.
     */
    @Override
    public int getRightTemperatureZone() {
        return mClimateWidgetDetailsModel.getRightTemperatureZone();
    }

    /**
     * @brief Method to update Left Temperature status change to service.
     * @param progress : Current progress
     */
    @Override
    public void onStatusLeftTemperatureSelect(int progress) {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.selectLeftStatusTemperature(progress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Right Temperature status change to service.
     * @param progress : Current progress
     */
    @Override
    public void onStatusRightTemperatureSelect(int progress) {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.selectRightStatusTemperature(progress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Right Temperature Up status change to service.
     */
    @Override
    public void onRightTemperatureUp(int pressStatus) {
        TraceLog.entryLog();
        mClimateWidgetDetailsModel.incrementRightTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the touch queued message.
     * @param viewId Current view id.
     * @param status Button current status.
     */
    @Override
    public void updateTouchQueue(int viewId, int status) {
        mClimateWidgetDetailsPage.onViewTouchEvent(viewId, status);
    }

    /**
     * @brief Method to update Climate screen visibility.
     * @param isVisible true if this fragment's UI is currently visible to the user,
     *                  false if it is not.
     */
    @Override
    public void updateWidgetVisibilityChanged(boolean isVisible) {
        TraceLog.log(Log.WARN, Constants.TAG, "Comfort widget Comfort Widget Detail Fragment"
                + "updateWidgetVisibilityChanged called :" + isVisible);
        mClimateWidgetDetailsModel.updateWidgetVisibilityChanged(isVisible);
    }
}
