/**
 * @file       ClimateWidgetPresenter.java
 * @brief      ClimateWidgetPresenter class presenter class for the Climate widget.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.ClimateWidgetModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IClimateWidgetModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IClimateWidgetModelNotifier;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IClimateWidgetFragment;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to represent the Climate widget presenter and mange the communication between model
 *         and view.
 */
public class ClimateWidgetPresenter implements IClimateWidgetPresenter, IClimateWidgetModelNotifier {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;
    /**
     * Instance for the IClimateWidgetFragment.
     */
    private IClimateWidgetFragment  mClimateWidgetFragment;

    /**
     * Instance for the Context.
     */
    private Context mContext;

    /**
     * Instance fo the ClimateWidgetModel.
     */
    private IClimateWidgetModel mClimateWidgetModel;

    /**
     * Instance fo the ClimateWidgetModel.
     */
    private int mLastPowerStatus = Constants.INVALID_DATA_VALUE;

    /**
     * Default constructor.
     * @param view Pager view instance.
     * @param context Current context.
     */
    public ClimateWidgetPresenter(IClimateWidgetFragment view, Context context) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mClimateWidgetFragment = view;
        mContext = context;
        mClimateWidgetModel = new ClimateWidgetModel();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to collect the details from the model class
     *        and initiate the loading of the details page.
     */
    @Override
    public void bindClimateService() {
        TraceLog.entryLog();
        TraceLog.log(Constants.TAG, "Comfort widget bindClimateService called");
        mLoggerInstance.info(Constants.LOG_CLIMATE_BIND_CLIMATE_SERVICE);
        mClimateWidgetModel.bindClimateService(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register the observer.
     */
    @Override
    public void registerObserver() {
        TraceLog.log(Constants.TAG, "Comfort widget registerObserver called");
        mLoggerInstance.info(Constants.LOG_CLIMATE_REGISTER_OBSERVER);
        mClimateWidgetModel.startObserving();
        mClimateWidgetModel.addPresenterListener(this);
    }

    /**
     * @brief Method to update Climate screen visibility.
     * @param isVisible true if this fragment's UI is currently visible to the user,
     *                  false if it is not.
     */
    @Override
    public void updateWidgetVisibilityChanged(boolean isVisible) {
        TraceLog.log(Log.INFO, Constants.TAG, "Comfort widget "
                + "updateWidgetVisibilityChanged called :" + isVisible);
        mLoggerInstance.info(Constants.LOG_CLIMATE_UPDATE_WIDGET_VISIBILTY,
                isVisible);
        mClimateWidgetModel.updateWidgetVisibilityChanged(isVisible);
    }

    /**
     * @brief Method to un-register the observer.
     */
    @Override
    public void unRegisterObserver() {
        TraceLog.log(Log.INFO, Constants.TAG, "Comfort widget unRegisterObserver called");
        mLoggerInstance.info(Constants.LOG_CLIMATE_UNREGISTER_OBSERVER);
        mClimateWidgetModel.stopObserving();
        mClimateWidgetModel.addPresenterListener(null);
    }


    /**
     * @breif Method to load the details page.
     * @param status Hvac power status.
     */
    @Override
    public void onClimatePowerStatusUpdate(int status) {
        TraceLog.entryLog();
        TraceLog.log(Constants.TAG, "Comfort widget Power status :" + status);
        mLoggerInstance.warn(Constants.LOG_CLIMATE_WIDGET_POWER_STATUS, "mLastPowerStatus:" + mLastPowerStatus
                + "status:" + status);
        int tempStatus;
        if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                || status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                || status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                || status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
            tempStatus = Constants.STATUS_ON;
        } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
                || status == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA) {
            tempStatus = Constants.STATUS_OFF;
        } else {
            TraceLog.log(Constants.TAG, "Power status is SNA");
            tempStatus = Constants.STATUS_OFF;
        }
        if (mLastPowerStatus != tempStatus) {
            mLastPowerStatus = tempStatus;
            mLoggerInstance.warn(Constants.LOG_CLIMATE_WIDGET_POWER_STATUS, "tempStatus :"
                    + tempStatus);
            if (tempStatus == Constants.STATUS_ON) {
                mLoggerInstance.warn(Constants.LOG_CLIMATE_WIDGET_POWER_STATUS,
                        "loadDetailsFragment called");
                mClimateWidgetFragment.loadDetailsFragment();
            } else {
                mLoggerInstance.warn(Constants.LOG_CLIMATE_WIDGET_POWER_STATUS,
                        "loadClimateOffPage called");
                mClimateWidgetFragment.loadClimateOffPage();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the feature availability
     *        data update is completed.
     */
    @Override
    public void updateFeatureAvailabilityCompleted() {
        TraceLog.log(Log.INFO, Constants.TAG, "Comfort widget updateFeature Availibility complited");
        mLoggerInstance.info(Constants.LOG_CLIMATE_AVAILIBILITY_DATA_UPDATE_COMPLETED);
        updateClimatePowerChanged();
    }

    /**
     * @breif Method to check weather the power status gets changed or not.
     */
    @Override
    public boolean isClimatePowerChanged() {
        int climateStatus = mClimateWidgetModel.getHvacPowerStatus();
        mLoggerInstance.info(Constants.LOG_CLIMATE_POWERCHANGED_CLIMATESTATUS, climateStatus);
        int tempStatus;
        if (climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
            tempStatus = Constants.STATUS_ON;
        } else if (climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA) {
            tempStatus = Constants.STATUS_OFF;
        } else {
            TraceLog.log(Constants.TAG, "Power status is SNA");
            tempStatus = Constants.STATUS_OFF;
        }

        boolean isPowerChanged = false;
        if (climateStatus != HvacServiceInterfaceConstants.INVALID_VALUE) {
            isPowerChanged = mLastPowerStatus != tempStatus;
        }
        mLoggerInstance.info(Constants.LOG_CLIMATE_POWERCHANGED_STATUS, "isPowerChanged:" + isPowerChanged);
        return isPowerChanged;
    }

    /**
     * @brief Method to check climate is on or not
     */
    @Override
    public boolean isClimateOn() {
        return mLastPowerStatus == Constants.STATUS_ON;
    }

    /**
     * @breif Method to check weather the power status gets changed or not.
     */
    @Override
    public void updateClimatePowerChanged() {
        TraceLog.log(Constants.TAG, "Comfort widget power update!");
        mLoggerInstance.info(Constants.LOG_CLIMATE_WIDGET_POWER_STATUS_UPDATE);
        int powerStatus = mClimateWidgetModel.getHvacPowerStatus();
        mLoggerInstance.info(Constants.LOG_CLIMATE_WIDGET_POWER_STATUS_UPDATE, powerStatus);
        onClimatePowerStatusUpdate(powerStatus);
    }

    /**
     * @breif Method to check weather the power status gets changed or not.
     */
    @Override
    public void unBindService() {
        TraceLog.entryLog();
        TraceLog.log(Constants.TAG, "Comfort widget bindClimateService called");
        mLoggerInstance.info(Constants.LOG_CLIMATE_WIDGET_BIND_CLIMATE_SERVICE);
        if (mClimateWidgetModel != null) {
            mClimateWidgetModel.unBindService(mContext);
        }
        TraceLog.exitLog();
    }
}
