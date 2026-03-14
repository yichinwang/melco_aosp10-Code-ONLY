/**
 * @file        ClimateSeatBasePresenter.java
 * @brief       ClimateSeatBasePresenter provide interface for the Climate seat page ans model class
 *              for view changes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.FEATURE_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_PROPERTY_TYPE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_STATUS;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @breif ClimateSeatBaseModel class for the climate seat base model to handel the all properties of the
 *        climate seat model.
 */
public class ClimateSeatBaseModel implements IClimateSeatBaseModelInterface, IClimatePropertyObserver {

    /**
     * Instance of Climate seat Service InterfaceManager.
     */
    private ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager =
            ClimateSeatServiceInterfaceManager.getInstance();

    /**
     * Instance for the handler.
     */
    private Handler mHandler;

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * @breif default constructor.
     */
    public ClimateSeatBaseModel() {
        mFeatureListData = createFeatureList();
    }

    /**
     * @breif Method bind the service.
     * @param context Current activity reference.
     */
    @Override
    public void bindService(Context context) {
        mClimateSeatServiceInterfaceManager.bindService(context, false);
    }

    /**
     * @brief Method to unbind with climate service.
     * @param context Current context.*/
    @Override
    public void unBindService(Context context) {
        TraceLog.log(Log.INFO, Constants.TAG, "Comfort Seat Base model unbind "
                + "Service called mContext : " + context);
        mClimateSeatServiceInterfaceManager.unBindService(context);
    }

    /**
     * @breif Method add the presenter listener.
     * @param listener Model notifier listener.
     */
    @Override
    public void addPresenterListener(IClimateSeatBaseModelNotify listener) {
        mHandler = new ClimateSeatMessageHandler(listener);
    }

    /**
     * @breif Method get the driver position.
     */
    @Override
    public int getDriverPosition() {
        return ClimatePropertyPool.getInstance().getSeatObservable(Constants
                .CLIMATE_DRIVER_SEAT_ZONE).getData();
    }

    /**
     * @breif Method to register observer.
     */
    @Override
    public void startObserving() {
        ClimatePropertyPool.getInstance().getSeatObservable(
                Constants.CLIMATE_SEAT_SERVICE_INITIALIZED).registerObserver(this);
        ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.COMFORT_FEATURE_UPDATED).registerObserver(this);
    }

    /**
     * @breif Method to un register observer.
     */
    @Override
    public void stopObserving() {
        ClimatePropertyPool.getInstance().getSeatObservable(
                Constants.CLIMATE_SEAT_SERVICE_INITIALIZED).unRegisterObserver(this);
        ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.COMFORT_FEATURE_UPDATED).unRegisterObserver(this);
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
    public void updateInitialState() {
        mClimateSeatServiceInterfaceManager.updateCurrentStatus(mFeatureListData);
    }

    @Override
    public boolean isSeatAvailable() {
        return ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT).getData() != FEATURE_NOT_AVAILABLE
                || ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT).getData() != FEATURE_NOT_AVAILABLE
                || ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL).getData() != FEATURE_NOT_AVAILABLE;
    }

    /**
     * @breif Method to create feature list.
     */
    private ArrayList<ClimateProperty> createFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.COMFORT_FEATURE_UPDATED));
        return mFeatureList;
    }

    /**
     * @brief Method called when service notify a property change
     * @param propertyType ClimateProperty Type
     * @param status value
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
        HvacServiceInterfaceManager.getInstance().setClimateVisibility(true);
    }
}
