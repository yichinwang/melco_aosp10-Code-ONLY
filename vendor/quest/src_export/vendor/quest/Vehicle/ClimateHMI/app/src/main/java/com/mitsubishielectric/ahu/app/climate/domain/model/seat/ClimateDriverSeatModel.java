/**
 * @file        ClimateDriverSeatModel.java
 * @brief       ClimateDriverSeatModel class for the manage the driver view update and data change
 *              to related to driver zone.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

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
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @breif Class to provide the driver view changes and data update to the view class of the
 *        driver.
 */
public class ClimateDriverSeatModel implements IClimateDriverSeatModelInterface,
        IClimatePropertyObserver {

    /**
     * Instance of HvacServiceInterfaceManager.
     */
    private ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager =
            ClimateSeatServiceInterfaceManager.getInstance();

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Instance of the handler.
     */
    private Handler mHandler;

    /**
     * Instance of the handler.
     */
    private IClimateDriverSeatModelNotify mClimateSeatModelNotify;

    /**
     * Default constrictor.
     */
    public ClimateDriverSeatModel() {
        mFeatureListData = createFeatureList();
    }

    /**
     * @brief Method to get the driver zone.
     * @return int value for thr driver zone, Left or Right.
     */
    @Override
    public int getDriverSeatZone() {
        return getDriverSeatPosition();
    }

    /**
     * @breif Method to get the current status all driver properties.
     */
    @Override
    public void updateCurrentStatus() {
        mClimateSeatServiceInterfaceManager.updateCurrentStatus(mFeatureListData);
    }

    /**
     * @breif Method for heated seat update for the driver seat.
     * @param mode Heat level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewHeatedSeatStatus(int mode, int pressStatus) {
        mClimateSeatServiceInterfaceManager.setHeatedSeatStatus(mode,
                getDriverHeatedSeatPropertyConstant(), pressStatus);
    }

    /**
     * @breif Method for vented seat update for the driver seat.
     * @param mode Vent level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewVentedSeatStatus(int mode, int pressStatus) {
        mClimateSeatServiceInterfaceManager.setVentedSeatStatus(mode,
                getDriverVentedSeatPropertyConstant(), pressStatus);
    }

    /**
     * @breif Method for heated steering update for the driver seat.
     * @param mode Heat level for steering.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewHeatedStaringStatus(int mode, int pressStatus) {
        mClimateSeatServiceInterfaceManager.setHeatedStaringStatus(mode, pressStatus);
    }

    /**
     * @breif Method to update the current heated status.
     */
    @Override
    public void requestCurrentHeatedStatus() {
        mClimateSeatServiceInterfaceManager.updateCurrentHeatedSeatStatus(
                getDriverHeatedSeatPropertyConstant());
    }

    /**
     * @breif Method to update the current vented status.
     */
    @Override
    public void requestCurrentVentedStatus() {
        mClimateSeatServiceInterfaceManager.updateCurrentVentedSeatStatus(
                getDriverVentedSeatPropertyConstant());
    }

    /**
     * @breif Method to update the current heated steering status.
     */
    @Override
    public void requestCurrentHeatedSteeringStatus() {
        mClimateSeatServiceInterfaceManager.updateCurrentHeatedSteeringStatus();
    }

    /**
     * @brief Method to get value of Climate property.
     * @param presenterListener : Presenter class listener.
     */
    @Override
    public void addPresenterListener(IClimateDriverSeatModelNotify presenterListener) {
        mClimateSeatModelNotify = presenterListener;
        mHandler = new ClimateDriverSeatHandler(presenterListener);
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
     * @brief Method to update the driver heated seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    private int getDriverHeatedSeatPropertyConstant() {
        int driverZone;
        if (getDriverSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT;
        } else {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the driver vented seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    private int getDriverVentedSeatPropertyConstant() {
        int driverZone;
        if (getDriverSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
        } else {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the driver heated seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    private int getDriverHeatedSeatErrorPropertyConstant() {
        int driverZone;
        if (getDriverSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS;
        } else {
            driverZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the driver vented seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    private int getDriverVentedSeatErrorPropertyConstant() {
        int driverZone;
        if (getDriverSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS;
        } else {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                    .FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the driver seat position.
     * @return Driver seat position.
     */
    private int getDriverSeatPosition() {
        return ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE).getData();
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
     * @breif Method to create the feature list.
     * @return Feature id list.*/
    private ArrayList<ClimateProperty> createFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(getDriverHeatedSeatPropertyConstant()));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(getDriverVentedSeatPropertyConstant()));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .HEATED_STEERING_WHEEL));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS));

        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(getDriverHeatedSeatErrorPropertyConstant()));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(getDriverVentedSeatErrorPropertyConstant()));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS));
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
}
