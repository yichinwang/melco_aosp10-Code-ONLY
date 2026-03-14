/**
 * @file        ClimateRearBaseModel.java
 * @brief       ClimateRearBaseModel class for the  fragment for Climate Rear base tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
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
 * @breif Method to update the climate model for the climate rear page.
 */
public class ClimateRearBaseModel implements IClimateRearBaseModel, IClimatePropertyObserver {

    /**
     * Instance of HvacServiceInterfaceManager.
     */
    private HvacServiceInterfaceManager mHvacServiceInterfaceManager =
            HvacServiceInterfaceManager.getInstance();

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Instance of the Handler.
     */
    private Handler mHandler;

    /**
     * @breif Default constructor.
     */
    public ClimateRearBaseModel() {
        mFeatureListData = createFeatureList();
    }

    /**
     * @brief Method to update the initial state.
     */
    @Override
    public void loadInitialDetails() {
        mHvacServiceInterfaceManager.updatePropertyDetails(mFeatureListData);
    }

    /**
     * @breif Method to do start observing.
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
     * @breif Method to do stop observing.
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
     * @breif Method to check supported property details.*/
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
     * @breif Method to get the supported property details.
     * @return Property list.
     */
    @Override
    public List<ClimateProperty> getSupportedProperties() {
        List<ClimateProperty> featureListData = mFeatureListData;
        return featureListData;
    }

    @Override
    public void addPresenterListener(IClimateRearBaseModelNotifier presenterListener) {
        mHandler = new ClimateRearBaseHandler(presenterListener);
    }

    /**
     * @brief Interface to get the Climate Power status.
     */
    @Override
    public int getRearHvacPowerStatus() {
        return mHvacServiceInterfaceManager.getRearClimatePowerStatus();
    }

    /**
     * @brief Method to update the Rear tab availability.
     * @return Return status.
     */
    public boolean isRearTabAvailable() {
        ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER);
        return climateProperty.getAvailability();
    }

    /**
     * @breif Method to create the feature list.
     * @return Feature id list.*/
    private ArrayList<ClimateProperty> createFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.ALTERNATE_REAR_BLOWER_STATUS));
        return mFeatureList;
    }

    /**
     * @brief Method will notified when the rear hvac property changed.
     * @param propertyType : Climate property type.
     * @param status : Climate property status.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int status) {
        Bundle bundle = new Bundle();
        bundle.putInt(KEY_PROPERTY_TYPE, propertyType);
        bundle.putInt(KEY_STATUS, status);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.WARN, TAG, "notifyPropertyChange: Handler NULL");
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

    @Override
    public void setRearScreenVisibility(boolean visibilityStatus) {
        mHvacServiceInterfaceManager.setRearScreenVisibility(visibilityStatus);
    }
}
