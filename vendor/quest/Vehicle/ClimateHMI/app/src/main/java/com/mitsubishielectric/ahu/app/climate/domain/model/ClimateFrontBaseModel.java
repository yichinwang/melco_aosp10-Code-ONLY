/**
 * @file ClimateFrontBaseModel.java
 * @brief ClimateFrontBaseModel provides data for front base fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Rohith
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static android.content.ContentValues.TAG;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This Class provides implementation details of Climate Front base Model Class.
 *        This Class implements the functions of Climate Front base Model Class.
 */
public class ClimateFrontBaseModel implements IClimatePropertyObserver,
        IClimateFrontBaseModelInterface {

    /**
     * Instance of ClimateServiceInterfaceManager.
     */
    private HvacServiceInterfaceManager mHvacServiceInterfaceManager =
            HvacServiceInterfaceManager.getInstance();

    /**
     * Climate base model notifier.
     */
    private IClimateFrontBaseModelNotify mClimateFrontBaseModelNotify;

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Instance of the feature list.
     */
    private Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            mClimateFrontBaseModelNotify.onClimateStatusChanged(msg.what);
        }
    };

    /**
     * @brief Constructor of ClimateMainModel Class.
     *
     */
    public ClimateFrontBaseModel() {
        TraceLog.entryLog();
        mFeatureListData = createFeatureList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register observer.
     */
    @Override
    public void startObserving() {
        TraceLog.log(Log.INFO, TAG, "RegisterObserver HVAC_POWER property.");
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
        TraceLog.log(Log.INFO, TAG, "UnregisterObserver HVAC_POWER property.");
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.unRegisterObserver(this);
            }
        }
    }

    /**
     * @brief Method to get check whether ClimateProperty is supported.
     * @return isSupported return ClimateProperty is supported or not.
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
     * @return propertyList List of properties.
     */
    @Override
    public List<ClimateProperty> getSupportedProperties() {
        List<ClimateProperty> featureList = mFeatureListData;
        return featureList;
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener object of IClimateModelNotifyInterface.
     */
    @Override
    public void addPresenterListener(IClimateFrontBaseModelNotify presenterListener) {
        mClimateFrontBaseModelNotify = presenterListener;
    }

    /**
     * @brief Interface to get the Climate Power status.
     */
    @Override
    public void updateInitialClimateStatus() {
        mHvacServiceInterfaceManager.updatePropertyDetails(mFeatureListData);
    }

    /**
     * @brief Interface to get the Climate Power status.
     */
    @Override
    public int getFrontHvacPowerStatus() {
        return mHvacServiceInterfaceManager.getFrontClimatePowerStatus();
    }

    /**
     * @breif Method to create the feature list.
     * @return Feature id list.*/
    private ArrayList<ClimateProperty> createFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER));
        return mFeatureList;
    }

    /**
     * @brief Method for notifying property change.
     * @param observableType Observable climate property type.
     * @param data Current data.
     */
    @Override
    public void notifyPropertyChange(int observableType, int data) {
        if (observableType == HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER
                && mClimateFrontBaseModelNotify != null) {
            mHandler.sendEmptyMessage(data);
        } else {
            TraceLog.log(Log.INFO, TAG, "Unhandled climate property"
                    + observableType + " by ClimateFrontBaseModel ");
        }
    }

    /**
     * @brief Method to set the climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    @Override
    public void setClimateVisibility(boolean visibilityStatus) {
        mHvacServiceInterfaceManager.setClimateVisibility(visibilityStatus);
    }
}
