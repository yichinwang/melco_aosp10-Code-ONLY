/**
 * @file ClimateMainModel.java
 * @brief ClimateMainModel class provides interface to connect with Climate service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Navaneeth K. R.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief ClimateMainModel class provides interface to connect with
 *        Climate service extending ClimateModel.
 */
public class ClimateMainModel implements IClimatePropertyObserver {

    /**
     * Instance of Climate Service Interface Manager.
     */
    private HvacServiceInterfaceManager mHvacServiceInterfaceManager =
            HvacServiceInterfaceManager.getInstance();

    /**
     * Denote property climate feature availability complete.
     */
    private ClimateProperty mHvacAvailbilityComplete;

    /**
     * Denote property climate rear hvac.
     */
    private ClimateProperty mFeatureCollectionStatus;

    /**
     * Denote property climate power status.
     */
    private ClimateProperty mPowerStatus;

    /**
     * Instance of Climate Main Model notify interface.
     */
    private IClimateMainModelNotify mClimateMainPresenter = null;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor of ClimateMainModel Class.
     */
    public ClimateMainModel() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mHvacAvailbilityComplete = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.HVAC_AVAILABILITY_COMPLETE);
        mFeatureCollectionStatus = ClimatePropertyPool.getInstance()
                .getObservable(Constants.FEATURE_AVAILABILITY_UPDATE_COMPLETED);
        mPowerStatus = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener object of IClimateModelNotifyInterface.
     */
    public void addPresenterListener(IClimateMainModelNotify presenterListener) {
        mClimateMainPresenter = presenterListener;
    }

    /**
     * @brief Method for notifying property change.
     * @param observableType observable climate property type.
     * @param data data.
     */
    @Override
    public void notifyPropertyChange(int observableType, int data) {
        TraceLog.log(Log.INFO, TAG, "Climate main model : " + observableType
                + "data : " + data);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_MAIN_MODEL_PROPERTY_CHANGE,
                "Climate main model : " + observableType
                        + "data : " + data);
        if (observableType == HvacServiceInterfaceConstants.FeatureKind
                .HVAC_AVAILABILITY_COMPLETE) {
            if (data == HvacServiceInterfaceConstants.HVAC_AVAILABILITY_COMPLETE) {
                mHvacServiceInterfaceManager.collectFeatureAvailability();
            } else {
                TraceLog.log(Log.INFO, TAG, "Feature loading error for the vehicle");
            }
        } else if (observableType == Constants.FEATURE_AVAILABILITY_UPDATE_COMPLETED) {
            mClimateMainPresenter.onHvacAvailabilityComplete(data);
        } else if (observableType == HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER) {
            mClimateMainPresenter.onClimateStatusChanged(data);
        } else {
            TraceLog.log(Log.INFO, TAG, "Climate main model" + observableType);
        }
    }

    /**
     * @brief Method to update the Rear tab availability.
     * @return Return status.
     */
    public boolean isRearTabAvailable() {
        TraceLog.entryLog();
        ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER);
        TraceLog.exitLog();
        return climateProperty.getAvailability();
    }

    /**
     * @brief  Method to get the front power status.
     * @return int : Status value.
     */
    public int getFrontHvacPowerStatus() {
        return mHvacServiceInterfaceManager.getFrontClimatePowerStatus();
    }

    /**
     * @breif Method to check is the seat tab is available or not.
     * @return Available or not.
     */
    public boolean isSeatTabAvailable() {
        boolean isSupportSeatTab = ScreenConfig.getInstance().isSeatTabAvailable();
        boolean isSeatFeatureAvailable = mHvacServiceInterfaceManager.getIsSeatFeatureAvailable();
        return isSupportSeatTab && isSeatFeatureAvailable;
    }

    /**
     * @brief Method used to initialize Climate Service.
     * @param context : object of Context.
     */
    public void initialize(Context context) {
        mHvacServiceInterfaceManager.bindService(context, false);
    }

    /**
     * @brief Method to update Climate screen visibility.
     * @param status climate is for ground or not.
     */
    public void setClimateVisibility(boolean status) {
        mHvacServiceInterfaceManager.setClimateVisibility(status);
    }

    /**
     * @breif Method to check the hvac availability complete status.
     */
    public void updateHvacAvailabilityComplete() {
        mHvacServiceInterfaceManager.updateHvacAvailabilityComplete();
    }

    /**
     * @brief Method used to update page index.
     * @param index parent index.
     */
    public void updatePageIndex(int index) {
        TraceLog.entryLog();
        mHvacServiceInterfaceManager.updatePageIndexChange(index,
                isRearTabAvailable(), isSeatTabAvailable());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind the climate service.
     * @param context Current context.
     */
    public void unBindClimateService(Context context) {
        mHvacServiceInterfaceManager.unBindServiceFromHmi(context);
    }

    /**
     * @brief Method used to start observer.
     */
    public void startObserving() {
        TraceLog.log(Log.INFO, TAG, ">>> RegisterObserver");
        mHvacAvailbilityComplete.registerObserver(this);
        mFeatureCollectionStatus.registerObserver(this);
        mPowerStatus.registerObserver(this);
    }

    /**
     * @brief Method used to stop observer.
     */
    public void stopObserving() {
        TraceLog.log(Log.INFO, TAG, ">>> unregisterObserver");
        mHvacAvailbilityComplete.unRegisterObserver(this);
        mFeatureCollectionStatus.unRegisterObserver(this);
        mPowerStatus.unRegisterObserver(this);
    }

    /**
     * @brief Method to update the Rear blower tab availability.
     * @return Return status.
     */
    public boolean isRearBlowerTabAvailable() {
        ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.ALTERNATE_REAR_BLOWER_STATUS);
        return climateProperty.getAvailability();
    }

    /**
     * @brief Method to check whether service is connected or not
     * @return Return status
     */
    public boolean isServiceConnected() {
        return mHvacServiceInterfaceManager.isServiceConnected();
    }
}