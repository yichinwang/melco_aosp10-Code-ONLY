/**
 * @file ClimateFrontBasePresenter.java
 * @brief ClimateFrontBasePresenter class act as a interface between climate front base view
 * and climate front base model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Ramzi
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimateFrontBaseModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateFrontBaseModelNotify;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IClimateFrontBaseView;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief ClimateFrontBasePresenter class act as a interface between climate front base view and
 *        front base model.
 */
public class ClimateFrontBasePresenter implements IClimateFrontBasePresenter {

    /**
     * Instance of Climate front base fragment interface.
     */
    private IClimateFrontBaseView mClimateFrontBaseFragment;

    /**
     * Instance of Climate front base model interface.
     */
    private ClimateFrontBaseModel mClimateFrontBaseModel;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the CurrentClimateStatus.
     */
    private int mCurrentClimateStatus = -1;

    /**
     * Instance of the climate front base model notify.
     */
    private IClimateFrontBaseModelNotify mClimateFrontBaseModelNotify
            = climateStatus -> climateStatusChanged(climateStatus);

    /**
     * @brief Constructor of ClimateMainPresenter.
     * @param climateFrontBaseFragment object of IClimateFrontBaseView.
     */
    public ClimateFrontBasePresenter(IClimateFrontBaseView climateFrontBaseFragment) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mClimateFrontBaseFragment = climateFrontBaseFragment;
        mClimateFrontBaseModel = new ClimateFrontBaseModel();
        mClimateFrontBaseModel.addPresenterListener(mClimateFrontBaseModelNotify);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update climate status change to front base view.
     *        Method invokes when climate status is changed in service.
     * @param climateStatus climate status.
     */
    public void climateStatusChanged(int climateStatus) {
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
                mClimateFrontBaseFragment.loadClimatePage();
            } else {
                if (tempStatus == Constants.STATUS_OFF) {
                    TraceLog.log(Constants.TAG, "Power status climateStatus "
                            + climateStatus + "  tempStatus " + tempStatus + "Power OFF");
                    mClimateFrontBaseFragment.loadClimateOffPage();
                } else {
                    TraceLog.log(Constants.TAG, "Power status climateStatus "
                            + climateStatus + " not valid power value");
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to check power status,
     *        if it mismatch then update the power status.
     */
    @Override
    public boolean isPowerStatusChanged() {
        TraceLog.entryLog();
        int climateStatus = mClimateFrontBaseModel.getFrontHvacPowerStatus();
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
        TraceLog.exitLog();
        return mCurrentClimateStatus != tempStatus;
    }

    /**
     * @breif Method to check power status, if it mismatch then update the power status.
     */
    @Override
    public void updateNewPowerChange() {
        TraceLog.entryLog();
        climateStatusChanged(mClimateFrontBaseModel.getFrontHvacPowerStatus());
        TraceLog.entryLog();
    }

    /**
     * @breif Method to get the current climate on/off status.
     * @return status.
     */
    @Override
    public int getPowerStatus() {
        return mCurrentClimateStatus;
    }

    /**
     * @brief Method to stop observers related to Climate Front Base View.
     */
    @Override
    public void stopClimateStatusObserving() {
        TraceLog.entryLog();
        mClimateFrontBaseModel.stopObserving();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to start the observer for observing.
     */
    @Override
    public void start() {
        TraceLog.entryLog();
        mClimateFrontBaseModel.startObserving();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to load the view details after service connection.
     */
    @Override
    public void loadView() {
        TraceLog.entryLog();
        mClimateFrontBaseModel.updateInitialClimateStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    @Override
    public void setClimateVisibility(boolean visibilityStatus) {
        mClimateFrontBaseModel.setClimateVisibility(visibilityStatus);
    }
}