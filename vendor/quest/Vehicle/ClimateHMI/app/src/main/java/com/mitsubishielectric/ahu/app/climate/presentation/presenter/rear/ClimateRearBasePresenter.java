/**
 * @file        ClimateRearBasePresenter.java
 * @brief       ClimateRearBasePresenter class for the  fragment for Climate Rear base tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.ClimateRearBaseModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.IClimateRearBaseModelNotifier;
import com.mitsubishielectric.ahu.app.climate.presentation.view.rear.IClimateRearBasePage;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to provide the base
 */
public class ClimateRearBasePresenter implements IClimateRearBasePresenter {

    /**
     * Instance of the ViewInterface
     */
    private IClimateRearBasePage mViewInterface;

    /**
     * Instance of the base model.
     */
    private ClimateRearBaseModel mClimateRearBaseModel;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the CurrentClimateStatus.
     */
    private int mCurrentClimateStatus = -1;

    /**
     * Instance of the Current Alternate Rear blower Status.
     */
    private int mCurrentRearBlowerStatus = -1;

    IClimateRearBaseModelNotifier mClimateRearBaseModelNotifier = new IClimateRearBaseModelNotifier() {

        /**
         * @breif Method to update the rear power status change.
         * @param climateStatus current status.
         */
        @Override
        public void onRearPowerStatusChanged(int climateStatus) {
            rearPowerStatusChanged(climateStatus);
        }

        @Override
        public void onClimateRearBlowerStatusChange(int status) {
            TraceLog.log(Log.INFO, Constants.TAG, "onClimateRearBlowerStatusChange " + status);
            mLogUtility.info(Constants.LOG_CLIMATE_REAR_BASE_PRERSENTER,
                    "onClimateRearBlowerStatusChange " + status);
            if (mCurrentRearBlowerStatus != status) {
                mCurrentRearBlowerStatus = status;
                mViewInterface.loadClimateRearBlowerPage();
            }
        }
    };

    /**
     * @breif Default constructor.
     * @param context Current context.
     * @param viewInterface Current view interface.
     */
    public ClimateRearBasePresenter(Context context, IClimateRearBasePage viewInterface) {
        mViewInterface = viewInterface;
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mClimateRearBaseModel = new ClimateRearBaseModel();
        mClimateRearBaseModel.addPresenterListener(mClimateRearBaseModelNotifier);
    }

    /**
     * @breif Method to register the observer.
     */
    @Override
    public void start() {
        mClimateRearBaseModel.startObserving();
    }

    /**
     * @breif Method to unRegister the observer.
     */
    @Override
    public void stop() {
        mClimateRearBaseModel.stopObserving();
    }

    /**
     * @breif Method to get the initial data details.
     */
    @Override
    public void loadInitialDetails() {
        mClimateRearBaseModel.loadInitialDetails();
    }

    /**
     * @breif Method to check power status,
     *        if it mismatch then update the power status.
     */
    @Override
    public boolean isPowerStatusChanged() {
        int climateStatus = mClimateRearBaseModel.getRearHvacPowerStatus();
        int tempStatus;
        if (climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
            tempStatus = Constants.STATUS_ON;
            mLogUtility.info(Constants.LOG_CLIMATE_POWER_STATUS_ON,
                    "Power status is off:" + climateStatus);
        } else if (climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA) {
            tempStatus = Constants.STATUS_OFF;
            mLogUtility.info(Constants.LOG_CLIMATE_POWER_STATUS_OFF,
                    "Power status is off:" + climateStatus);
        } else {
            TraceLog.log(Constants.TAG, "Power status is SNA");
            mLogUtility.info(Constants.LOG_CLIMATE_POWER_STATUS_SNA);
            tempStatus = Constants.STATUS_OFF;
        }
        return mCurrentClimateStatus != tempStatus;
    }

    /**
     * @breif Method to check power status, if it mismatch then update the power status.
     */
    @Override
    public void updateNewPowerChange() {
        if (mClimateRearBaseModel.isRearTabAvailable()) {
            rearPowerStatusChanged(mClimateRearBaseModel.getRearHvacPowerStatus());
        }
    }

    /**
     * @breif Method to update the rear power status change.
     * @param climateStatus current status.
     */
    public void rearPowerStatusChanged(int climateStatus) {
        TraceLog.entryLog();
        TraceLog.log(Constants.TAG, "Current climate rear status is same " + climateStatus);
        int tempStatus;
        if (climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
            tempStatus = Constants.STATUS_ON;
            mLogUtility.info(Constants.LOG_CLIMATE_REAR_POWER_STATUS_ON,
                    "Power status is off:" + climateStatus);
        } else if (climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA) {
            tempStatus = Constants.STATUS_OFF;
            mLogUtility.debug(Constants.LOG_CLIMATE_REAR_POWER_STATUS_OFF,
                    "Power status is off:" + climateStatus);
        } else {
            TraceLog.log(Constants.TAG, "Power Rear status is SNA");
            mLogUtility.debug(Constants.LOG_CLIMATE_REAR_POWER_STATUS_SNA);
            tempStatus = Constants.STATUS_OFF;
        }

        if (mCurrentClimateStatus != tempStatus) {
            mCurrentClimateStatus = tempStatus;
            if (tempStatus == Constants.STATUS_ON) {
                mViewInterface.loadClimateRearOnPage();
            } else {
                mViewInterface.loadClimateRearOffPage();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    @Override
    public void setClimateVisibility(boolean visibilityStatus) {
        mClimateRearBaseModel.setClimateVisibility(visibilityStatus);
    }

    /**
     * @brief Method to set the rear climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    @Override
    public void setRearScreenVisibility(boolean visibilityStatus) {
        mClimateRearBaseModel.setRearScreenVisibility(visibilityStatus);
    }
}
