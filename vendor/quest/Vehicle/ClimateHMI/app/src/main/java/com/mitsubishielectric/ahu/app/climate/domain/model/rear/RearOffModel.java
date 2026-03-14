/**
 * @file RearOffModel.java
 * @brief RearOffModel provides data for rear off fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_PROPERTY_TYPE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_STATUS;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This Class provides implementation details of Climate rear Off Model Class.
 */
public class RearOffModel implements IClimatePropertyObserver, IRearOffModel {

    /**
     * Instance of ClimateServiceInterfaceManager.
     */
    private HvacServiceInterfaceManager mHvacServiceInterfaceManager =
            HvacServiceInterfaceManager.getInstance();

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Instance of the handler.
     */
    private Handler mHandler;

    /**
     * Climate property denoting RearLeftTempControl mode.
     */
    private ClimateProperty mRearLeftTempControl;

    /**
     * Climate property denoting RearRightTempControl mode.
     */
    private ClimateProperty mRearRightTempControl;

    /**
     * @brief Constructor of ClimateFrontOffModel.
     */
    public RearOffModel() {
        mFeatureListData = createFeatureList();
        mRearLeftTempControl = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL);
        mRearRightTempControl = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL);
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
        mHvacServiceInterfaceManager.toggleClimatePower(HvacServiceInterfaceConstants
                .FeatureKind.REAR_HVAC_POWER, pressStatus);
    }

    /**
     * @brief Method to update the new lock status.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewLockStatus(int pressStatus) {
        mHvacServiceInterfaceManager.setRearLock(pressStatus);
    }

    /**
     * @brief Method to update initial state.
     */
    @Override
    public void updateInitialState() {
        mHvacServiceInterfaceManager.updatePropertyDetails(mFeatureListData);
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
        List<ClimateProperty> featureListdata = mFeatureListData;
        return featureListdata;
    }

    /**updateInitialState
     * @brief Method to get value of Climate property.
     * @param presenterListener : Listener for presenter.
     */
    @Override
    public void addPresenterListener(IRearOffModelNotifier presenterListener) {
        mHandler = new RearOffModelMessageHandler(presenterListener);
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
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK));
        return mFeatureList;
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
    private ArrayList<ClimateProperty> collectWlFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION));
        return mFeatureList;
    }

    /**
     * @breif Method to collect the wl details.
     * @return Property details.
     */
    @Override
    public boolean getLeftTempState() {
        return mRearLeftTempControl.getAvailability();
    }

    /**
     * @breif Method to collect the wl details.
     * @return Property details.
     */
    @Override
    public boolean getRightTempState() {
        return mRearRightTempControl.getAvailability();
    }
}
