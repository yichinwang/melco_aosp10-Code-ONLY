/**
 * @file       ComfortWidgetBaseModel.java
 * @brief      ComfortWidgetBaseModel class to provide the model class for the widget data update in comfort.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class to manage the communication between the hmi and service class.
 */
public class ComfortWidgetBaseModel implements IComfortWidgetModel, IClimatePropertyObserver {

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Instance for the IComfortWidgetModelNotifier class.
     */
    private IComfortWidgetModelNotifier mBaseModelNotifier;

    /**
     * @brief Default constructor.
     */
    public ComfortWidgetBaseModel() {
        mFeatureListData = createFeatureList();
    }

    /**
     * @breif Method to update the service connection.
     */
    @Override
    public void bindService(Context context) {
        TraceLog.log(Log.DEBUG, Constants.TAG,
                "Try to bind the seat service.");
        ClimateSeatServiceInterfaceManager.getInstance().bindService(context, true);
    }

    /**
     * @breif Method to unbind service
     */
    @Override
    public void unBindService(Context context) {
        TraceLog.log(Log.INFO, Constants.TAG, "Comfort Widget model unbind "
                + "Service called mContext : " + context);
        ClimateSeatServiceInterfaceManager.getInstance().unBindService(context);
    }

    /**
     * @breif Method to unbind service
     */
    @Override
    public void updateWidgetVisibilityChanged(boolean isVisible) {
        ClimateSeatServiceInterfaceManager.getInstance().setComfortWidgetVisibility(isVisible);
    }

    /**
     * @brief Method to add the listener.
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
     * @brief Method to removing the listener.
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
        List<ClimateProperty> featureListData = mFeatureListData;
        return featureListData;
    }

    /**
     * @breif Method get comfort features availability.
     */
    @Override
    public void addPresenterListener(IComfortWidgetModelNotifier presenterListener) {
        mBaseModelNotifier = presenterListener;
    }

    /**
     * @breif Method to create feature list.
     */
    private ArrayList<ClimateProperty> createFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                Constants.CLIMATE_SEAT_SERVICE_INITIALIZED));
        return mFeatureList;
    }

    /**
     * @brief Method called when service notify a property change
     * @param propertyType ClimateProperty Type
     * @param status value
     */
    @Override
    public void notifyPropertyChange(int propertyType, int status) {
        if (propertyType == Constants.CLIMATE_SEAT_SERVICE_INITIALIZED
                && mBaseModelNotifier != null) {
            if (status == Constants.SERVICE_CONNECTED) {
                mBaseModelNotifier.onServiceConnected();
            } else {
                mBaseModelNotifier.onServiceConnectionError();
            }
        } else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Unable to handle property.");
        }
    }
}
