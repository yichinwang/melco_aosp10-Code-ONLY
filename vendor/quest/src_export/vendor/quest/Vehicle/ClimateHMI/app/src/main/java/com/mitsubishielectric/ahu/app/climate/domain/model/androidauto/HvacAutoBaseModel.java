/**
 * @file       HvacAutoBaseModel.java
 * @brief      HvacAutoBaseModel model class to provide HVAC android auto page.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.androidauto;

import android.content.Context;
import android.os.Bundle;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the model for Auto page.
 */
public class HvacAutoBaseModel implements IhvacAutoBaseModel, IClimatePropertyObserver {

    /**
     * Instance of HvacServiceInterfaceManager.
     */
    private HvacServiceInterfaceManager mHvacServiceManager =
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
     * Driver temp.
     */
    private ClimateProperty mHvacPower;

    /**
     * Instance of the handler.
     */
    private AutoModelHandler mHandler;

    /**
     * @brief Constructor of ClimateMainModel Class.
     */
    public HvacAutoBaseModel() {
        TraceLog.entryLog();
        mHandler = new AutoModelHandler();
        mHvacAvailbilityComplete = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.HVAC_AVAILABILITY_COMPLETE);
        mFeatureCollectionStatus = ClimatePropertyPool.getInstance()
                .getObservable(Constants.FEATURE_AVAILABILITY_UPDATE_COMPLETED);
        mHvacPower = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to listener.
     * @param listener Listener reference.
     */
    @Override
    public void addListener(IhvacAutoModelNotifier listener) {
        TraceLog.entryLog();
        mHandler.enableListener(listener);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to load the feature availability status.
     */
    @Override
    public void loadFeatureAvailabilityStatus() {
        TraceLog.entryLog();
        mHvacServiceManager.collectFeatureAvailability();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to disable listener.
     */
    @Override
    public void disabledListener() {
        TraceLog.entryLog();
        mHandler.disableListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register observer.
     */
    @Override
    public void onRegisterObserver() {
        TraceLog.entryLog();
        mHvacAvailbilityComplete.registerObserver(this);
        mFeatureCollectionStatus.registerObserver(this);
        mHvacPower.registerObserver(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register un_observer.
     */
    @Override
    public void unRegisterObserver() {
        TraceLog.entryLog();
        mHvacAvailbilityComplete.unRegisterObserver(this);
        mFeatureCollectionStatus.unRegisterObserver(this);
        mHvacPower.unRegisterObserver(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind service.
     */
    @Override
    public void bindService(Context context) {
        TraceLog.entryLog();
        mHvacServiceManager.bindService(context, false);
        mHvacServiceManager.setClimateVisibility(true);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to un-bind service.
     */
    @Override
    public void unBindService(Context context) {
        TraceLog.entryLog();
        mHvacServiceManager.unBindServiceFromHmi(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current HVAC power status.
     * @return Power status.
     */
    @Override
    public int getHvacPowerStatus() {
        return mHvacServiceManager.getFrontClimatePowerStatus();
    }

    /**
     * @brief Method for notifying property change.
     * @param propertyType observable climate property type.
     * @param status data.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int status) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(Constants.KEY_PROPERTY_TYPE, propertyType);
        bundle.putInt(Constants.KEY_STATUS, status);
        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "notifyPropertyChange: Handler NULL");
        }
        TraceLog.exitLog();
    }
}
