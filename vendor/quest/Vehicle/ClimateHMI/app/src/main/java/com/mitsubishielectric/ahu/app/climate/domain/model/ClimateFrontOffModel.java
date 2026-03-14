/**
 * @file ClimateFrontOffModel.java
 * @brief ClimateFrontOffModel provides data for front off fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_PROPERTY_TYPE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_STATUS;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief This Class provides implementation details of Climate Front Off Model Class.
 *        This Class implements the functions of Climate Front Off Model Class.
 */
public class ClimateFrontOffModel implements IClimatePropertyObserver,
        IClimateFrontOffModelInterface {

    /**
     * Instance of ClimateServiceInterfaceManager.
     */
    private HvacServiceInterfaceManager mHvacServiceInterfaceManager =
            HvacServiceInterfaceManager.getInstance();

    /**
     * Message handler for front off model.
     */
    private ClimateFrontOffModelHandler mHandler;

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Driver temp.
     */
    private ClimateProperty mDriverTemperature;

    /**
     *  Passenger temp.
     */
    private ClimateProperty mPassengerTemperature;

    /**
     * @brief Constructor of ClimateFrontOffModel.
     */
    public ClimateFrontOffModel() {
        mFeatureListData = createFeatureList();
        mDriverTemperature = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
        mPassengerTemperature = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
    }

    /**
     * @brief Method to register observer.
     */
    @Override
    public void startObserving() {
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.registerObserver(this);
            }
        }
    }

    /**
     * @brief Method to unregister observer.
     */
    @Override
    public void stopObserving() {
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.unRegisterObserver(this);
            }
        }
    }

    /**updateInitialState
     * @brief Method to get value of Climate property.
     * @param presenterListener : Listener for presenter.
     */
    @Override
    public void addPresenterListener(IClimateFrontOffModelNotify presenterListener) {
        mHandler = new ClimateFrontOffModelHandler(presenterListener);
    }

    /**
     * @brief Method to get check whether ClimateProperty is supported.
     * @return isSupported: return ClimateProperty is supported or not.
     */
    @Override
    public int isPropertySupported(int propertyName) {
        int isSupported =  Constants.DEFAULT_INDEX_VALUE;
        for (int index = Constants.DEFAULT_INDEX_VALUE; index < mFeatureListData.size(); index++) {
            ClimateProperty property = mFeatureListData.get(index);
            if (property.getPropertyType() == propertyName) {
                isSupported = 1;
            }
        }
        return isSupported;
    }

    /**
     * @brief Method to get supported properties.
     * @return propertyList: List of properties.
     */
    @Override
    public List<ClimateProperty> getSupportedProperties() {
        List<ClimateProperty> featureListData = mFeatureListData;
        return featureListData;
    }

    /**
     * @brief Method will send a command to service to toggle MAX defrost.
     * @param pressStatus : max defrost status.
     */
    @Override
    public void toggleMaxDefrost(int pressStatus) {
        mHvacServiceInterfaceManager.updateDeforest(HvacServiceInterfaceConstants
                .FeatureKind.MAX_DEFROST, pressStatus);
    }

    /**
     * @brief Method will send a command to service to toggle front defrost.
     * @param pressStatus : front defrost status.
     */
    @Override
    public void toggleFrontDefrost(int pressStatus) {
        mHvacServiceInterfaceManager.updateDeforest(HvacServiceInterfaceConstants
                .FeatureKind.FRONT_DEFROST, pressStatus);
    }

    /**
     * @brief Method will send a command to service to toggle REAR Defrost.
     * @param pressStatus : rear defrost status.
     */
    @Override
    public void toggleRearDefrost(int pressStatus) {
        mHvacServiceInterfaceManager.updateDeforest(HvacServiceInterfaceConstants
                .FeatureKind.REAR_DEFROST, pressStatus);
    }

    /**
     * @brief Method will send a command to service to toggle Climate Power status.
     * @param pressStatus : power press status.
     */
    @Override
    public void toggleClimatePowerStatus(int pressStatus) {
        TraceLog.entryLog();
        mHvacServiceInterfaceManager.toggleClimatePower(HvacServiceInterfaceConstants
                .FeatureKind.HVAC_POWER, pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update initial state.
     */
    @Override
    public void updateInitialState() {
        mHvacServiceInterfaceManager.updatePropertyDetails(mFeatureListData);
    }

    /**
     * @breif Method to collect the wl details.
     * @return Property details.
     */
    @Override
    public ArrayList<ClimateProperty> getWlPropertyDetails() {
        return collectWlFeatureList();
    }

    /**
     * @breif Method to create the feature list.
     * @return Feature id list.*/
    private ArrayList<ClimateProperty> createFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST));
        return mFeatureList;
    }

    /**
     * @breif Method to create the feature list.
     * @return Feature id list.*/
    private ArrayList<ClimateProperty> collectWlFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.SYNC));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION));
        return mFeatureList;
    }

    /**
     * @brief Method to check the availability of temp state.
     */
    @Override
    public boolean getLeftTempAvailability() {
        boolean leftTempAvailability;
        if (Util.getInstance().getDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
            leftTempAvailability = mDriverTemperature.getAvailability();
        } else {
            leftTempAvailability = mPassengerTemperature.getAvailability();
        }
        return leftTempAvailability;
    }

    /**
     * @brief Method to check the availability of temp state.
     */
    @Override
    public boolean getRightTempAvailability() {
        boolean rightTempAvailability;
        if (Util.getInstance().getDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
            rightTempAvailability = mPassengerTemperature.getAvailability();
        } else {
            rightTempAvailability = mDriverTemperature.getAvailability();
        }
        return rightTempAvailability;
    }

    /**
     * @brief This Class provides implementation details of ClimateFrontModelHandler class.
     *        This Class extends Handler class to get the functions of message handling.
     */
    private class ClimateFrontOffModelHandler extends Handler {

        /**
         * Weak reference object for presenter
         */
        private WeakReference<IClimateFrontOffModelNotify> mPresenterInstance;

        /**
         * @brief Parameterized constructor for Front Model handler.
         * @param presenter : Object of IClimateFrontModelNotify interface.
         */
        public ClimateFrontOffModelHandler(IClimateFrontOffModelNotify presenter) {
            mPresenterInstance = new WeakReference<>(presenter);
        }

        /**
         * @brief Message handler method
         * @param msg : Message from handler
         */
        @Override
        public void handleMessage(Message msg) {

            Bundle bundle = msg.getData();
            int propertyType = bundle.getInt(KEY_PROPERTY_TYPE);
            int value = bundle.getInt(KEY_STATUS);

            TraceLog.log(TAG, "propertyType = " + propertyType + " value = " + value);

            IClimateFrontOffModelNotify presenterInstance = mPresenterInstance.get();
            if (presenterInstance != null) {

                switch (propertyType) {
                    case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:
                        presenterInstance.onMaxDefrostChanged(value);
                        break;

                    case HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST:
                        presenterInstance.onFrontDefrostChanged(value);
                        break;

                    case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:
                        presenterInstance.onRearDefrostChanged(value);
                        break;

                    default:
                        //do nothing
                        break;
                }
            }
        }
    }

    /**
     * @brief Method called when service notify a property change
     * @param propertyType : ClimateProperty Type
     * @param value :        value
     */
    @Override
    public void notifyPropertyChange(int propertyType, int value) {
        TraceLog.log(Log.INFO, TAG, ">>> notifyPropertyChange");
        Bundle bundle = new Bundle();
        bundle.putInt(KEY_PROPERTY_TYPE, propertyType);
        bundle.putInt(KEY_STATUS, value);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.WARN, TAG, ">>> notifyPropertyChange: Handler NULL");
        }
    }
}