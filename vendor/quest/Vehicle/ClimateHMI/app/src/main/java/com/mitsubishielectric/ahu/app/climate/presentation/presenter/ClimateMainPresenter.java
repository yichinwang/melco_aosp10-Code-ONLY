/**
 * @file ClimateMainPresenter.java
 * @brief ClimateMainPresenter class act as a interface between climate main view and main
 * model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Ramzi
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimateMainModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateMainModelNotify;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IClimateBaseView;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief ClimateMainPresenter class act as a interface between
 *        climate main view and main model.
 */
public class ClimateMainPresenter implements IClimateMainPresenter, IClimateMainModelNotify {

    /**
     * Instance of Climate Base view interface.
     */
    private IClimateBaseView mClimateBaseFragment;

    /**
     * Instance of Climate main model instance.
     */
    private ClimateMainModel mClimateMainModel;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the CurrentClimateStatus.
     */
    private int mCurrentClimateStatus = Constants.INVALID_DATA_VALUE;

    /**
     * @brief Constructor of ClimateMainPresenter
     * @param climateBaseFragment View instance of the base fragment.
     */
    public ClimateMainPresenter(IClimateBaseView climateBaseFragment) {
        TraceLog.entryLog();
        mClimateBaseFragment = climateBaseFragment;
        mClimateMainModel = new ClimateMainModel();
        mClimateMainModel.addPresenterListener(this);
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Provides interface to start observer.
     */
    @Override
    public void start() {
        TraceLog.entryLog();
        mClimateMainModel.startObserving();
        TraceLog.exitLog();
    }

    /**
     * @brief Provides interface to stop observer.
     */
    @Override
    public void stop() {
        TraceLog.entryLog();
        mClimateMainModel.stopObserving();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind service.
     */
    @Override
    public void unBindService(Context context) {
        TraceLog.entryLog();
        mClimateMainModel.unBindClimateService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check rear tab availability.
     */
    @Override
    public boolean isRearTabAvailable() {
        return mClimateMainModel.isRearTabAvailable();
    }

    /**
     * @brief Method to check rear tab availability.
     */
    @Override
    public boolean isRearBlowerTabAvailable() {
        return mClimateMainModel.isRearBlowerTabAvailable();
    }

    /**
     * @breif Method to update the page index.
     */
    @Override
    public void updatePageIndex(int index) {
        mClimateMainModel.updatePageIndex(index);
    }

    /**
     * @brief Provides interface to Initialize Climate service.
     * @param context application context for binding with service.
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mClimateMainModel.initialize(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Climate is in for ground or background
     * @param status Climate is in for ground or not
     */
    @Override
    public void setClimateVisibility(boolean status) {
        mClimateMainModel.setClimateVisibility(status);
    }

    /**
     * @breif Method to check the hvac availability complete status.
     */
    @Override
    public void updateHvacAvailabilityComplete() {
        mClimateMainModel.updateHvacAvailabilityComplete();
    }

    /**
     * @brief Invoked by Climate Main model, when service is connected.
     * @param status List size.
     */
    @Override
    public void onHvacAvailabilityComplete(int status) {
        synchronized (this) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "Climate list model" + status);
            if (status == Constants.FEATURE_UPDATE_COMPLETED) {
                if (mClimateBaseFragment.isPageLoaded()) {
                    mClimateBaseFragment.updateServiceConnection();
                } else {
                    ArrayList<Integer> tabList = new ArrayList<>();
                    tabList.add(Constants.TabIndex.FRONT_TAB_INDEX);

                    if (mClimateMainModel.isRearTabAvailable()) {
                        tabList.add(Constants.TabIndex.REAR_TAB_INDEX);
                    } else if (mClimateMainModel.isRearBlowerTabAvailable()) {
                        tabList.add(Constants.TabIndex.REAR_TAB_INDEX);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Climate rear tab not available");
                    }

                    if (mClimateMainModel.isSeatTabAvailable()) {
                        tabList.add(Constants.TabIndex.SEATS_TAB_INDEX);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Climate rear seat not available");
                    }
                    mClimateBaseFragment.updateTabs(tabList);
                }
            }
            TraceLog.exitLog();

        }
    }

    /**
     * @brief Interface to get the Climate Power status.
     * @param climateStatus Front climate status.
     */
    @Override
    public void onClimateStatusChanged(int climateStatus) {
        mCurrentClimateStatus = climateStatus;
        if (mClimateMainModel.isRearTabAvailable()) {
            TraceLog.log(Log.INFO, TAG, "Climate rear tab available, Climate status : " + mCurrentClimateStatus);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_REAR_TAB_AVAILABLE);
            mClimateBaseFragment.updateRearTab(climateStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "Climate rear tab grey out, Climate status : " + mCurrentClimateStatus);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_REAR_TAB_GRAYED_OUT);
        }
    }

    /**
     * @brief  Method to get the front power status.
     * @return int : Status value.
     */
    @Override
    public int getFrontHvacPowerStatus() {
        return mClimateMainModel.getFrontHvacPowerStatus();
    }

    /**
     * @breif Method to check power status,
     *        if it mismatch then update the power status.
     */
    @Override
    public boolean isPowerStatusChanged() {
        TraceLog.entryLog();
        int climateStatus = mClimateMainModel.getFrontHvacPowerStatus();
        mLogUtility.info(Constants.LOG_CLIMATE_POWERCHANGED_STATUS, "Current climate status mCurrentClimateStatus  "
                + mCurrentClimateStatus + " climateStatus  " + climateStatus);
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
        TraceLog.exitLog();
        return mCurrentClimateStatus != tempStatus;
    }

    /**
     * @breif Method to check power status, if it mismatch then update the power status.
     */
    @Override
    public void updateNewPowerChange() {
        TraceLog.log(Log.WARN, TAG, " Front power status : " + mClimateMainModel.getFrontHvacPowerStatus());
        onClimateStatusChanged(mClimateMainModel.getFrontHvacPowerStatus());
    }

    /**
     * @brief Method to check whether service is connected or not
     * @return Return status
     */
    @Override
    public boolean isServiceConnected() {
        return mClimateMainModel.isServiceConnected();
    }
}
