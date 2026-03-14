/**
 * @file       ComfortWidgetDetailsModel.java
 * @brief      ComfortWidgetDetailsModel class manage the communication between the model and service class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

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
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @breif Class to provide the communication between the service and model class.
 */
public class ComfortWidgetDetailsModel implements IComfortWidgetDetailsModel, IClimatePropertyObserver {

    /**
     * Instance for the model message handler.
     */
    private Handler mComfortWidgetMessageHandler;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Instance of the seat service.
     */
    private ClimateSeatServiceInterfaceManager mSeatServiceManager;

    /**
     * @brief Default constructor.
     */
    public ComfortWidgetDetailsModel() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mSeatServiceManager
                = ClimateSeatServiceInterfaceManager.getInstance();
        mFeatureListData = createFeatureList();
    }

    /**
     * @brief Method to get the driver zone.
     * @return int value for thr driver zone, Left or Right.
     */
    @Override
    public int getDriverSeatZone() {
        return ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE).getData();
    }

    /**
     * @breif Method to get the current status all driver properties.
     */
    @Override
    public void getAllCurrentStatus() {
        mSeatServiceManager.updateCurrentStatus(mFeatureListData);
    }

    /**
     * @breif Method for heated seat update for the driver seat.
     * @param mode Heat level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewDriverHeatedSeatStatus(int mode, int pressStatus) {
        mSeatServiceManager.setHeatedSeatStatus(mode,
                getDriverHeatedSeatPropertyConstant(), pressStatus);
    }

    /**
     * @breif Method for vented seat update for the Passenger seat.
     * @param mode Vent level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewPassengerVentedSeatStatus(int mode, int pressStatus) {
        mSeatServiceManager.setVentedSeatStatus(mode,
                getPassengerVentedSeatPropertyConstant(), pressStatus);
    }

    /**
     * @breif Method for heated seat update for the Passenger seat.
     * @param mode Heat level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewPassengerHeatedSeatStatus(int mode, int pressStatus) {
        mSeatServiceManager.setHeatedSeatStatus(mode,
                getPassengerHeatedSeatPropertyConstant(), pressStatus);
    }

    /**
     * @breif Method for vented seat update for the driver seat.
     * @param mode Vent level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewDriverVentedSeatStatus(int mode, int pressStatus) {
        mSeatServiceManager.setVentedSeatStatus(mode,
                getDriverVentedSeatPropertyConstant(), pressStatus);
    }

    /**
     * @breif Method for heated steering update for the driver seat.
     * @param mode Heat level for steering.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewHeatedStaringStatus(int mode, int pressStatus) {
        mSeatServiceManager.setHeatedStaringStatus(mode, pressStatus);
    }

    /**
     * @breif Method to request current heated seat status.
     */
    @Override
    public void requestCurrentDriverHeatedSeatStatus() {
        mSeatServiceManager.updateCurrentHeatedSeatStatus(getDriverHeatedSeatPropertyConstant());
    }

    /**
     * @breif Method to request current vented seat status.
     */
    @Override
    public void requestCurrentDriverVentedSeatStatus() {
        mSeatServiceManager.updateCurrentVentedSeatStatus(getDriverVentedSeatPropertyConstant());
    }

    /**
     * @breif Method to request current heated seat status.
     */
    @Override
    public void requestCurrentPassengerHeatedSeatStatus() {
        mSeatServiceManager.updateCurrentHeatedSeatStatus(getPassengerHeatedSeatPropertyConstant());
    }

    /**
     * @breif Method to request current vented seat status.
     */
    @Override
    public void requestCurrentPassengerVentedSeatStatus() {
        mSeatServiceManager.updateCurrentVentedSeatStatus(getPassengerVentedSeatPropertyConstant());
    }

    /**
     * @breif Method to request current heated steering status.
     */
    @Override
    public void requestCurrentHeatedSteeringSeatStatus() {
        mSeatServiceManager.updateCurrentHeatedSteeringStatus();
    }


    /**
     * @brief Method to update the driver heated seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    private int getDriverHeatedSeatPropertyConstant() {
        int driverZone;
        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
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
        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
        } else {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the passenger heated seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    private int getPassengerHeatedSeatPropertyConstant() {
        int passengerZone;
        if (getPassengerSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT;
        } else {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT;
        }
        return passengerZone;
    }

    /**
     * @brief Method to update the passenger vented seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    private int getPassengerVentedSeatPropertyConstant() {
        int passengerZone;
        if (getPassengerSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
        } else {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
        }
        return passengerZone;
    }

    /**
     * @breif method to get the passenger seat position.
     * @return passenger seat position.
     */
    private int getPassengerSeatPosition() {
        int driverZone = ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE).getData();
        int passengerZone;
        if (driverZone == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            passengerZone = ComfortSeatInterfaceConstants.SeatZone.RIGHT;
        } else {
            passengerZone = ComfortSeatInterfaceConstants.SeatZone.LEFT;
        }
        return passengerZone;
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
     * @brief Method to un register observer.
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
    public void addPresenterListener(IComfortWidgetDetailsModelNotifier presenterListener) {
        mComfortWidgetMessageHandler = new ComfortWidgetMessageHandler(presenterListener);
    }

    /**
     * @breif Method to create feature list.
     */
    private ArrayList<ClimateProperty> createFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                Constants.CLIMATE_DRIVER_SEAT_ZONE));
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
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS));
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
        return mFeatureList;
    }

    /**
     * @breif Interface for notify climate property chnage.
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
        if (mComfortWidgetMessageHandler != null) {
            mComfortWidgetMessageHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.INFO, TAG, "notifyPropertyChange: Handler NULL");
            mLogUtility.info(Constants.LOG_CLIMATE_NOTIFY_STATUS, "notifyPropertyChange: Handler NULL");
        }
    }

    /**
     * @breif Method to get availability of Heated tab.
     */
    @Override
    public boolean isHeatedTabAvailable() {
        boolean isAvailable = ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT)
                .getAvailability()
                || ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT)
                .getAvailability()
                || ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL)
                .getAvailability();
        return isAvailable;
    }

    /**
     * @breif Method to get availability of Vented tab.
     */
    @Override
    public boolean isVentedTabAvailable() {
        boolean isAvailable = ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT)
                .getAvailability()
                || ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT)
                .getAvailability();
        return isAvailable;
    }
}
