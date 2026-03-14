/**
 * @file       HvacAutoBasePresenter.java
 * @brief      HvacAutoBasePresenter presenter class to provide HVAC android auto page.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.androidauto;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.androidauto.HvacAutoBaseModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.androidauto.IhvacAutoBaseModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.androidauto.IhvacAutoModelNotifier;
import com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto.IhvacAutoFragment;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Presenter class for the Android auto page.
 */
public class HvacAutoBasePresenter implements IhvacAutoBasePresenter {

    /**
     * Instance of the base presenter.
     */
    private IhvacAutoBaseModel mHvacAutoBaseModel;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the CurrentClimateStatus.
     */
    private int mCurrentClimateStatus = -1;

    /**
     * Instance of the view notifier.
     */
    private IhvacAutoFragment mViewNotifier;

    /**
     * Instance of the auto model notifier.
     */
    private IhvacAutoModelNotifier mHvacAutoModelNotifier = new IhvacAutoModelNotifier() {
        /**
         * @brief Method to gets notified on service availibilityCompleted.
         */
        @Override
        public void onAvailibilityUpdate(int status) {
            if (status == HvacServiceInterfaceConstants.HVAC_AVAILABILITY_COMPLETE) {
                mHvacAutoBaseModel.loadFeatureAvailabilityStatus();
            } else {
                TraceLog.log(Log.INFO, Constants.TAG, "Feature loading, wait....");
            }
        }

        /**
         * @brief Method to gets notified on service connected.
         */
        @Override
        public void onAvailibilityCompleted() {
            onClimateStatusChanged(mHvacAutoBaseModel.getHvacPowerStatus());
        }

        /**
         * @brief Method to gets notified on availability check completed.
         */
        @Override
        public void onHvacPowerStatusUpdate(int status) {
            onClimateStatusChanged(status);
        }

        /**
         * @brief Method to gets notified on service dis-connected.
         */
        @Override
        public void onServiceDisConnected() {
            TraceLog.log(Log.INFO, Constants.TAG, "Service dis-connected....");
        }
    };

    /**
     * @brief Default constructor.
     */
    public HvacAutoBasePresenter(IhvacAutoFragment notifier) {
        mViewNotifier = notifier;
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mHvacAutoBaseModel = new HvacAutoBaseModel();
        mHvacAutoBaseModel.addListener(mHvacAutoModelNotifier);
    }

    /**
     * @brief Method to register observer.
     */
    @Override
    public void onRegisterObserver() {
        mHvacAutoBaseModel.onRegisterObserver();
    }

    /**
     * @brief Method to register un_observer.
     */
    @Override
    public void unRegisterObserver() {
        mHvacAutoBaseModel.unRegisterObserver();
    }

    /**
     * @brief Method to bind service.
     */
    @Override
    public void bindService(Context context) {
        mHvacAutoBaseModel.bindService(context);
    }

    /**
     * @brief Method to un-bind service.
     */
    @Override
    public void unBindService(Context context) {
        mHvacAutoBaseModel.unBindService(context);
    }

    /**
     * @brief Method to update climate status change to front base view.
     *        Method invokes when climate status is changed in service.
     * @param climateStatus climate status.
     */
    private void onClimateStatusChanged(int climateStatus) {
        TraceLog.entryLog();
        TraceLog.log(Constants.TAG, "Current climate status is same " + climateStatus);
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
            mLogUtility.debug(Constants.LOG_CLIMATE_POWER_STATUS_SNA);
            tempStatus = Constants.STATUS_OFF;
        }
        if (mCurrentClimateStatus != tempStatus) {
            mCurrentClimateStatus = tempStatus;
            if (tempStatus == Constants.STATUS_ON) {
                mViewNotifier.loadClimateOnPage();
            } else {
                mViewNotifier.loadClimateOffPage();
            }
        }
        TraceLog.exitLog();
    }
}
