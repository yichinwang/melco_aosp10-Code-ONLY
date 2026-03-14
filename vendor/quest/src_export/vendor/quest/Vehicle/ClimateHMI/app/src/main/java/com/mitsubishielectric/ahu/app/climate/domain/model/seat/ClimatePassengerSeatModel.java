/**
 * @file        ClimatePassengerSeatModel.java
 * @brief       ClimatePassengerSeatModel model class for the passenger view and handel
 *              view and data update.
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
 * @breif Class for the provide the  data and view update for the passenger model.
 */
public class ClimatePassengerSeatModel  implements  IClimatePassengerSeatModelInterface,
        IClimatePropertyObserver {

    /**
     * Instance of Climate seat Service InterfaceManager.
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
     * @brief Default constructor.
     */
    public ClimatePassengerSeatModel() {
        mFeatureListData = createFeatureList();
    }

    /**
     * @breif Method to get the passenger seat zone.
     * @return Passenger seat zone.
     */
    @Override
    public int getPassengerSeatZone() {
        return getPassengerSeatPosition();
    }

    /**
     * @breif Method get comfort features availability.
     */
    @Override
    public void updateInitialState() {
        mClimateSeatServiceInterfaceManager.updateCurrentStatus(mFeatureListData);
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
        List<ClimateProperty> featureListData = mFeatureListData;
        return featureListData;
    }

    /**
     * @breif Method to add the passenger model notifier listener.
     * @param presenterListener Listener instance.
     */
    @Override
    public void addPresenterListener(IClimatePassengerModelNotify presenterListener) {
        mHandler = new ClimatePassengerSeatHandler(presenterListener);
    }

    /**
     * @brief Method to update the new heated level.
     * @param mode New heat level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewHeatedSeatStatus(int mode, int pressStatus) {
        mClimateSeatServiceInterfaceManager.setHeatedSeatStatus(mode,
                getPassengerHeatedSeatPropertyConstant(), pressStatus);
    }

    /**
     * @breif Method to update the new vented level.
     * @param mode new vented level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setNewVentedSeatStatus(int mode, int pressStatus) {
        mClimateSeatServiceInterfaceManager.setVentedSeatStatus(mode,
                getPassengerVentedSeatPropertyConstant(), pressStatus);
    }

    /**
     * @breif Method to update the current heated status.
     */
    @Override
    public void requestCurrentHeatedStatus() {
        mClimateSeatServiceInterfaceManager.updateCurrentHeatedSeatStatus(
                getPassengerHeatedSeatPropertyConstant());
    }

    /**
     * @breif Method to update the current vented status.
     */
    @Override
    public void requestCurrentVentedStatus() {
        mClimateSeatServiceInterfaceManager.updateCurrentVentedSeatStatus(
                getPassengerVentedSeatPropertyConstant());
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
     * @brief Method to update the driver heated seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    private int getPassengerHeatedSeatErrorPropertyConstant() {
        int driverZone;
        if (getPassengerSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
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
    private int getPassengerVentedSeatErrorPropertyConstant() {
        int driverZone;
        if (getPassengerSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS;
        } else {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                    .FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS;
        }
        return driverZone;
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
     * @breif Method to create the feature list.
     * @return Feature id list.*/
    private ArrayList<ClimateProperty> createFeatureList() {
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(getPassengerHeatedSeatPropertyConstant()));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(getPassengerVentedSeatPropertyConstant()));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(getPassengerHeatedSeatErrorPropertyConstant()));
        mFeatureList.add(ClimatePropertyPool.getInstance()
                .getSeatObservable(getPassengerVentedSeatErrorPropertyConstant()));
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
