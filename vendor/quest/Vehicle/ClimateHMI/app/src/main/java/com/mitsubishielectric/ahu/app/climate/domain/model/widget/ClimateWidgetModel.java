/**
 * @file       ClimateWidgetModel.java
 * @brief      ClimateWidgetModel class model class for the Climate widget.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class to handel the climate base widget model instance.
 */
public class ClimateWidgetModel implements IClimateWidgetModel, IClimatePropertyObserver {

    /**
     * Instance of the IClimateWidgetModelNotifier.
     */
    private IClimateWidgetModelNotifier mModelNotifier;

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Denote property climate feature availability complete.
     */
    private ClimateProperty mHvacAvailbilityComplete;

    /**
     * Denote property climate rear hvac.
     */
    private ClimateProperty mFeatureCollectionStatus;

    /**
     * Instance of the current power status.
     */
    private int mCurrentPowerStatus = Constants.INVALID_DATA_VALUE;

    /**
     * @brief Constructor of ClimateMainModel Class.
     */
    public ClimateWidgetModel() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mFeatureListData = createFeatureList();
        mHvacAvailbilityComplete = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.HVAC_AVAILABILITY_COMPLETE);
        mFeatureCollectionStatus = ClimatePropertyPool.getInstance()
                .getObservable(Constants.FEATURE_AVAILABILITY_UPDATE_COMPLETED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register the HVAC listener.
     */
    @Override
    public void startObserving() {
        mHvacAvailbilityComplete.registerObserver(this);
        mFeatureCollectionStatus.registerObserver(this);
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.registerObserver(this);
                TraceLog.log(Constants.TAG, "Comfort widget registered"
                        + " id :" + property.getPropertyType());
            }
        }
    }

    /**
     * @brief Method to un-register the HVAC listener.
     */
    @Override
    public void stopObserving() {
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.unRegisterObserver(this);
            }
        }
        mFeatureCollectionStatus.unRegisterObserver(this);
        mHvacAvailbilityComplete.unRegisterObserver(this);
        TraceLog.log(Constants.TAG, "Comfort widget stopObserving called");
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
        return (mFeatureListData != null) ? (List<ClimateProperty>) mFeatureListData.clone()
                : null;
    }

    /**
     * @brief Method to add the climate listener for the model notifier.
     * @param presenterListener Instance of the IClimateWidgetModelNotifier.class
     */
    @Override
    public void addPresenterListener(IClimateWidgetModelNotifier presenterListener) {
        mModelNotifier = presenterListener;
    }

    /**
     * @brief Method to request the climate hvac status update.
     */
    @Override
    public void bindClimateService(Context context) {
        TraceLog.log(Log.INFO, Constants.TAG, "Climate widget bindService called");
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_COMFORT_WIDEGET_MODEL_BIND_SERVICE);
        HvacServiceInterfaceManager.getInstance().bindService(context, true);
    }

    /**
     * @brief Method to update Climate screen visibility.
     * @param isVisible true if this fragment's UI is currently visible to the user,
     *                  false if it is not.
     */
    @Override
    public void updateWidgetVisibilityChanged(boolean isVisible) {
        HvacServiceInterfaceManager.getInstance().setClimateWidgetVisibility(isVisible);
    }

    /**
     * @breif Method to get the HVAC power status.
     * @return Current Power status.
     */
    @Override
    public int getHvacPowerStatus() {
        mCurrentPowerStatus = HvacServiceInterfaceManager
                .getInstance().getFrontClimatePowerStatus();
        return mCurrentPowerStatus;
    }

    /**
     * @brief Method to request the climate hvac status update.
     */
    @Override
    public void unBindService(Context context) {
        TraceLog.log(Constants.TAG, "Comfort widget unbindService called");
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_COMFORT_WIDEGET_MODEL_UNBIND_SERVICE);
        HvacServiceInterfaceManager.getInstance().unBindServiceFromWidget(context);
    }


    /**
     * @brief Method will get called on Hvac power status changed.
     * @param propertyType : Climate property type.
     * @param status : Climate property status.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int status) {
        String details = "Property type :" + propertyType + " Value:" + status + "mCurrentPowerStatus"
                + mCurrentPowerStatus;
        mLogUtility.debug(Constants.LOG_CLIMATE_WIDGET_UPDATE_STATUS, details);

        if (propertyType == HvacServiceInterfaceConstants.FeatureKind.HVAC_AVAILABILITY_COMPLETE) {
            if (status == HvacServiceInterfaceConstants.HVAC_AVAILABILITY_COMPLETE) {
                HvacServiceInterfaceManager.getInstance().collectFeatureAvailability();
            } else {
                TraceLog.log(Constants.TAG, "Wait fro the feature set service to "
                        + "notify the  loading completed ");
            }
        } else if (propertyType == Constants.FEATURE_AVAILABILITY_UPDATE_COMPLETED) {
            if (mModelNotifier != null) {
                mModelNotifier.updateFeatureAvailabilityCompleted();
            }
        }  else if (propertyType == HvacServiceInterfaceConstants
                .FeatureKind.HVAC_POWER && mCurrentPowerStatus != status) {
            mCurrentPowerStatus = status;
            updateHvacStatus(status);
        } else {
            TraceLog.log(Constants.TAG, "Unhandled climate property"
                    + propertyType + " by ClimateWidgetModel ");
        }
    }

    /**
     * @brief Method to update the HVAC power status.
     * @param status HVAC power status.
     */
    private void updateHvacStatus(int status) {
        if (mModelNotifier != null) {
            mModelNotifier.onClimatePowerStatusUpdate(status);
            mLogUtility.debug(Constants.LOG_CLIMATE_WIDGET_UPDATE_STATUS, status);
        } else {
            TraceLog.log(Constants.TAG, "Model notifier is null"
                    + " by ClimateWidgetModel");
        }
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

}
