/**
 * @file TripServiceInterfaceManager.java
 * @brief TripServiceInterfaceManager class provides notify interface for Trip service
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Chinchu
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceInterface;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief Java class which communicate to Trip service and provided connection
 */

public class TripServiceInterfaceManager extends ITripServiceListener.Stub implements
        ServiceConnection {

    /**
     * Instance variable for TripServiceInterfaceManager.
     */
    private static TripServiceInterfaceManager sInstance = new TripServiceInterfaceManager();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of ITripServiceInterface.
     */
    private ITripServiceInterface mTripServiceInterface = null;

    /**
     * Instance of ITripDetailModelNotify.
     */
    private ArrayList<ITripDetailModelNotify> mTripDetailModel = new ArrayList<>();

    /**
     * Instance of ITripWidgetModelNotify.
     */
    private ArrayList<ITripWidgetModelNotify> mTripWidgetModelList = new ArrayList<>();

    /**
     * Member variable to hold the status of service connection
     */
    private boolean mServiceConnectionStatus = false;

    /**
     * Member variable to hold the instance of Util class.
     */
    private Util mUtil = new Util();

    /**
     * @brief Constructor of TripServiceInterfaceManager class.
     */
    private TripServiceInterfaceManager() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of TripServiceInterfaceManager
     * @return Instance of VehicleServiceInterfaceManager
     */
    public static TripServiceInterfaceManager getInstance() {
        return sInstance;
    }

    /**
     * @brief Method invokes when service is connected.
     * @param name    : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        entryLog();
        mServiceConnectionStatus = true;
        mTripServiceInterface = ITripServiceInterface.Stub.asInterface(service);
        try {
            mTripServiceInterface.subscribe(this);
            for (int i = VehicleHmiConstants.DEFAULT_INT_VALUE; i < mTripWidgetModelList.size(); i++) {
                mTripWidgetModelList.get(i).onTripServiceConnectedStatus(true);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Service interface not found", remoteException);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_CONNECTION_FAILED,
                    remoteException.getMessage());
        }
        exitLog();
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        entryLog();
        mServiceConnectionStatus = false;
        try {
            mTripServiceInterface.unsubscribe(this);
            for (int i = VehicleHmiConstants.DEFAULT_INT_VALUE; i < mTripWidgetModelList.size(); i++) {
                mTripWidgetModelList.get(i).onTripServiceConnectedStatus(false);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Service interface not found", remoteException);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_DISCONNECTION_FAILED,
                    remoteException.getMessage());
        }
        mTripServiceInterface = null;
        exitLog();
    }

    /**
     * @brief Method to Bind with vehicle service through intent.
     * @param context : Reference to given context.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        if (context != null) {
            if (mTripServiceInterface == null) {
                Intent tripServiceIntent = new Intent();
                tripServiceIntent.setClassName(TripServiceInterfaceConstants.TRIP_SERVICE_PACKAGE_NAME,
                        TripServiceInterfaceConstants.TRIP_SERVICE_PACKAGE_NAME
                                + TripServiceInterfaceConstants.TRIP_SERVICE_CLASS_NAME);

                log(Log.INFO, TripServiceInterfaceConstants.TRIP_SERVICE_CLASS_NAME,
                        TripServiceInterfaceConstants.TRIP_SERVICE_PACKAGE_NAME
                                + TripServiceInterfaceConstants.TRIP_SERVICE_CLASS_NAME);

                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_PACKEGE_NAME,
                        TripServiceInterfaceConstants.TRIP_SERVICE_CLASS_NAME,
                        TripServiceInterfaceConstants.TRIP_SERVICE_PACKAGE_NAME
                                + TripServiceInterfaceConstants.TRIP_SERVICE_CLASS_NAME);

                tripServiceIntent.putExtra(VehicleHmiConstants.BINDER_TYPE,
                        VehicleHmiConstants.DEFAULT_INT_VALUE);
                if (context.bindService(tripServiceIntent, this, Context
                        .BIND_AUTO_CREATE)) {
                    log(Log.INFO, VehicleHmiConstants.TAG, "Service binding successful");
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_BINDING_SUCCESS);
                } else {
                    log(Log.WARN, VehicleHmiConstants.TAG, "Service binding failed");
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_SERVICE_BINDING_FAILED);
                }
            } else {
                if (mServiceConnectionStatus == true) {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_LIST_SIZE,
                            "list size : " + mTripWidgetModelList.size());
                    for (int i = VehicleHmiConstants.DEFAULT_INT_VALUE; i < mTripWidgetModelList.size(); i++) {
                        mTripWidgetModelList.get(i).onTripServiceConnectedStatus(true);
                    }
                }
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_WIDGET_TRIP_BIND_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Status of trip.
     * @return String : System status
     */
    public String getStatus(int kind) {
        entryLog();
        String status = "";
        status = format(getStatusBasedOnKind(kind));
        TraceLog.log(Log.INFO, "TSIM_Widget", "Kind " + kind + " Status : " + status);
        if (status.equals(VehicleHmiConstants.INVALID_VALUE)) {
            status = VehicleHmiConstants.DASH;
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to reset trip A.
     */
    void resetTripA() {
        entryLog();
        if (mTripServiceInterface != null) {
            try {
                mTripServiceInterface.resetTripA();
            } catch (RemoteException e) {
                TraceLog.exceptionLog(VehicleHmiConstants.TAG, e);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_A_SRV_MNGR_INTERFACE_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to reset trip B.
     */
    void resetTripB() {
        entryLog();
        if (mTripServiceInterface != null) {
            try {
                mTripServiceInterface.resetTripB();
            } catch (RemoteException e) {
                TraceLog.exceptionLog(VehicleHmiConstants.TAG, e);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_B_SRV_MNGR_INTERFACE_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to get the Status of trip.
     * @param kind : int Name of kind
     * @return float : value for kind
     */
    private float getStatusBasedOnKind(int kind) {
        float value = VehicleHmiConstants.DEFAULT_INT_VALUE;
        if (mTripServiceInterface != null) {
            try {
                switch (kind) {
                    case TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE:
                        value = mTripServiceInterface.getTripAAverageFuelConsumption();
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AVG_FUEL_CONSUMPTION_A_VALUE, (int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE:
                        value = mTripServiceInterface.getTripAAverageSpeed();
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AVG_SPEED_A_VALUE, (int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE:
                        value = mTripServiceInterface.getTripADistance();
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE:
                        value = mTripServiceInterface.getTripATravelTimeHour();
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRAVEL_TIME_A_HOUR_VALUE, (int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE:
                        value = mTripServiceInterface.getTripATravelTimeMinute();
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE:
                        value = mTripServiceInterface.getTripATravelTimeSecond();
                        break;
                    case TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE:
                        value = mTripServiceInterface.getTripBAverageFuelConsumption();
                        break;
                    case TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE:
                        value = mTripServiceInterface.getTripBAverageSpeed();
                        break;
                    case TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE:
                        value = mTripServiceInterface.getTripBDistance();
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE:
                        value = mTripServiceInterface.getTripBTravelTimeHour();
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE:
                        value = mTripServiceInterface.getTripBTravelTimeMinute();
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE:
                        value = mTripServiceInterface.getTripBTravelTimeSecond();
                        break;
                    case TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B:
                        value = mTripServiceInterface.getCurrentFuelConsumption();
                        break;
                    case TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE:
                        value = mTripServiceInterface.getRange();
                        break;
                    case TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_A_B:
                        value = mTripServiceInterface.getTotalDistance();
                        break;
                    case TripServiceInterfaceConstants.Kind.DISTANCE_UNIT:
                        value = mTripServiceInterface.getDistanceUnit();
                        break;
                    case TripServiceInterfaceConstants.Kind.SPEED_UNIT:
                        value = mTripServiceInterface.getSpeedUnit();
                        break;
                    case TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT:
                        value = mTripServiceInterface.getFuelConsumptionUnit();
                        break;
                    case TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE:
                        value = mTripServiceInterface.getFuelRangeValue();
                        break;
                    case TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE:
                        value = mTripServiceInterface.getFuelCurrentEconomy();
                        break;
                    case TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE:
                        value = mTripServiceInterface.getFuelAverageEconomy();
                        break;
                    case TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_FUEL:
                        value = mTripServiceInterface.getFuelTotalDistance();
                        break;
                    case TripServiceInterfaceConstants.Kind.PROXI_FUEL_TYPE:
                        value = mTripServiceInterface.getProxyFuelType();
                        break;
                    case TripServiceInterfaceConstants.Kind.PROXI_CLUSTER_DISPLAY_TYPE:
                        value = mTripServiceInterface.getProxyClusterDisplayType();
                        break;
                    case TripServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2:
                        value = mTripServiceInterface.getProxyBrandConfiguration2();
                        break;
                    case TripServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION:
                        value = mTripServiceInterface.getProxyVehicleLineConfiguration();
                        break;
                    default:
                        value = VehicleHmiConstants.DEFAULT_INT_VALUE;
                        break;
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog(VehicleHmiConstants.TAG, e);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TSIM_NULL);
        }
        return value;
    }

    /**
     * @brief Method to get notify about trip status
     * @param tripDetailModelNotify instance of ITripDetailModelNotify
     */
    public void addDetailsModelNotifier(ITripDetailModelNotify tripDetailModelNotify) {
        entryLog();
        if (mTripDetailModel != null) {
            mTripDetailModel.add(tripDetailModelNotify);
        }
        exitLog();
    }

    /**
     * @brief Method to Remove notify Listeners.
     * @param tripDetailModelNotify instance of ITripDetailModelNotify
     */
    public void removeDetailsModelNotifier(ITripDetailModelNotify tripDetailModelNotify) {
        entryLog();

        int itemIndex = VehicleHmiConstants.VALUE_INVALID;

        if (mTripDetailModel != null && mTripDetailModel.size() > VehicleHmiConstants
                .DEFAULT_INT_VALUE) {
            for (int index = VehicleHmiConstants.ZERO_INDEX; index < mTripDetailModel.size();
                 index++) {
                if (mTripDetailModel.get(index) == tripDetailModelNotify) {
                    itemIndex = index;
                }
            }

            if (itemIndex != VehicleHmiConstants.VALUE_INVALID && mTripDetailModel.size()
                    >= itemIndex) {
                mTripDetailModel.remove(itemIndex);
            }
        }

        exitLog();
    }

    /**
     * @brief Method to get notify about trip status
     * @param tripModelNotify instance of ITripDetailModelNotify
     */
    public void addModelNotifier(ITripWidgetModelNotify tripModelNotify) {
        entryLog();
        mTripWidgetModelList.add(tripModelNotify);
        exitLog();
    }

    /**
     * @brief Method to remove  notify about trip status from list
     * @param tripModelNotify instance of ITripDetailModelNotify
     */
    public void removeModelNotifier(ITripWidgetModelNotify tripModelNotify) {
        TraceLog.entryLog();
        mTripWidgetModelList.remove(tripModelNotify);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get notification of Setting property changes
     * @param kind  : int Name of kind
     * @param value : int value of value
     * @throws RemoteException : Remote Connection exception
     */
    public void notifyStatus(int kind, float value) throws RemoteException {
        entryLog();
        String notifiedValue = format(value);

        if (kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE) {
            notifiedValue = handelTripATravelTime();
            kind = TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_VALUE;
        } else if (kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE) {
            notifiedValue = handelTripBTravelTime();
            kind = TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_VALUE;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "notifyStatus: Unknown Kind");
        }

        if (notifiedValue.equals(VehicleHmiConstants.INVALID_VALUE)) {
            notifiedValue = VehicleHmiConstants.DASH;
        }

        if (mTripDetailModel != null && mTripDetailModel.size() > VehicleHmiConstants
                .DEFAULT_INT_VALUE) {
            for (int index = VehicleHmiConstants.ZERO_INDEX; index < mTripDetailModel.size();
                 index++) {
                mTripDetailModel.get(index).notifyStatus(kind, notifiedValue);
            }
        }

        exitLog();
    }

    /**
     * @brief Method to notifies the change in Trip A Average Fuel consumption.
     * @param  value : Value for Trip A Average Fuel consumption.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripAAverageFuelConsumption(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE, value);
    }

    /**
     * @brief Method to notifies the change in Trip B Average Fuel consumption.
     * @param  value : Value for Trip B Average Fuel consumption.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBAverageFuelConsumption(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE, value);
    }

    /**
     * @brief Method to notifies the change in Trip A Average Speed.
     * @param  value : Value for Trip A Average Speed.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripAAverageSpeed(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE, value);
    }

    /**
     * @brief Method to notifies the change in Trip B Average Speed.
     * @param  value : Value for Trip B Average Speed.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBAverageSpeed(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE, value);
    }

    /**
     * @brief Method to notifies the change in Trip A Distance.
     * @param  value : Value for Trip A Distance.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripADistance(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE, value);
    }

    /**
     * @brief Method to notifies the change in Trip B Distance.
     * @param  value : Value for Trip B Distance.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBDistance(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE, value);
    }

    /**
     * @brief Method to notifies Range.
     * @param  value : Value for Range.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyRange(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE, value);
    }

    /**
     * @brief Method to notifies Current Fuel Consumption.
     * @param  value : Value for Current Fuel Consumption.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyCurrentFuelConsumption(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B, value);
    }

    /**
     * @brief Method to notifies Total Distance.
     * @param  value : Value for Total Distance.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTotalDistance(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_A_B, value);
    }

    /**
     * @brief Method to notifies Fuel Consumption Unit.
     * @param  value : Value for Fuel Consumption Unit.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyFuelConsumptionUnit(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT, value);
    }

    /**
     * @brief Method to notifies Speed Unit.
     * @param  value : Value for Speed Unit.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifySpeedUnit(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.SPEED_UNIT, value);
    }

    /**
     * @brief Method to notifies Distance Unit.
     * @param  value : Value for Distance Unit.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyDistanceUnit(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_UNIT, value);
    }

    /**
     * @brief Method to notifies the change in Trip A Travel Second.
     * @param  value : Value for Trip A Travel Second.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripATravelTimeSecond(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE, value);
    }

    /**
     * @brief Method to notifies the change in Trip A Travel Minute.
     * @param  value : Value for Trip A Travel Minute.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripATravelTimeMinute(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE, value);
    }

    /**
     * @brief Method to notifies the change in Trip A Travel Hour.
     * @param  value : Value for Trip A Travel Hour.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripATravelTimeHour(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE, value);
    }

    /**
     * @brief Method to notifies the change in Trip B Travel Second.
     * @param  value : Value for Trip B Travel Second.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBTravelTimeSecond(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE, value);
    }

    /**
     * @brief Method to notifies the change in Trip B Travel Minute.
     * @param  value : Value for Trip B Travel Minute.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBTravelTimeMinute(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE, value);
    }

    /**
     * @brief Method to notifies the change in Trip B Travel Hour.
     * @param  value : Value for Trip B Travel Hour.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBTravelTimeHour(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE, value);
    }

    /**
     * @brief Method to notifies Range Fuel.
     * @param  value : Value for Range.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyFuelRange(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE, value);
    }

    /**
     * @brief Method to notifies Current Fuel Economy.
     * @param  value : Value for Current Fuel Consumption.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyFuelCurrentEconomy(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE, value);
    }

    /**
     * @brief Method to notifies Average Fuel Economy.
     * @param  value : Value for Average Fuel Consumption.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyFuelAverageEconomy(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE, value);
    }

    /**
     * @brief Method to notifies Total Distance Fuel.
     * @param  value : Value for Total Distanc Fuele.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyFuelTotalDistance(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_FUEL, value);
    }

    /**
     * @brief Method to get Trip B travel time
     * @return String : trip B time
     */
    private String handelTripBTravelTime() {
        entryLog();
        final String travelTimeHourValueB = getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_B_HOUR_VALUE);
        final String travelTimeMinuteValueB = getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_B_MINUTE_VALUE);
        final String vechicleLineConfiguration = getStatus(TripServiceInterfaceConstants.Kind
                .PROXI_VEHICLE_LINE_CONFIGURATION);

        String travelTimeValueB = TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE;

        if (vechicleLineConfiguration.equals(String.valueOf(TripServiceInterfaceConstants
                .VehicleLineConfiguration.STRADA))) {
            if (travelTimeHourValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueB = travelTimeHourValueB + ":" + travelTimeMinuteValueB;
            }
        } else {
            final String travelTimeSecondValueB = getStatus(TripServiceInterfaceConstants
                    .Kind.TRAVEL_TIME_B_SECOND_VALUE);
            if (travelTimeHourValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeSecondValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueB = travelTimeHourValueB + ":" + travelTimeMinuteValueB + ":" + travelTimeSecondValueB;
            }
        }

        if (travelTimeValueB.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_RESET_VALUE)) {
            travelTimeValueB = VehicleHmiConstants.TRAVEL_TIME_RESET_VALUE;
        } else if (travelTimeValueB.equals(VehicleHmiConstants.EXPECTED_STRADA_TRAVEL_TIME_RESET_VALUE)) {
            travelTimeValueB = VehicleHmiConstants.TRAVEL_TIME_RESET_2_VALUE;
        } else if (travelTimeValueB.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_EMPTY_VALUE)) {
            travelTimeValueB = VehicleHmiConstants.DASH;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "handleTrpBTravelTime: Unknown Travel Time Value");
        }
        exitLog();
        return travelTimeValueB;
    }

    /**
     * @brief Method to format float value
     * @return String : formatted value
     */
    private String format(float d) {
        String formattedData;
        if (d == (long) d) {
            formattedData = String.format("%d", (long) d);
        } else {
            formattedData = String.format("%s", d);
        }
        return mUtil.convertToString(formattedData);
    }

    /**
     * @brief Method to get Trip A travel time
     * @return String : trip A time
     */
    private String handelTripATravelTime() {
        entryLog();
        final String travelTimeHourValueA = getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_A_HOUR_VALUE);
        final String travelTimeMinuteValueA = getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_A_MINUTE_VALUE);
        final String vechicleLineConfiguration = getStatus(TripServiceInterfaceConstants.Kind
                .PROXI_VEHICLE_LINE_CONFIGURATION);

        String travelTimeValueA = TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE;

        if (vechicleLineConfiguration.equals(String.valueOf(TripServiceInterfaceConstants
                .VehicleLineConfiguration.STRADA))) {
            if (travelTimeHourValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueA = travelTimeHourValueA + ":" + travelTimeMinuteValueA;
            }
        } else {
            final String travelTimeSecondValueA = getStatus(TripServiceInterfaceConstants
                    .Kind.TRAVEL_TIME_A_SECOND_VALUE);
            if (travelTimeHourValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeSecondValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueA = travelTimeHourValueA + ":" + travelTimeMinuteValueA + ":" + travelTimeSecondValueA;
            }
        }

        if (travelTimeValueA.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_RESET_VALUE)) {
            travelTimeValueA = VehicleHmiConstants.TRAVEL_TIME_RESET_VALUE;
        } else if (travelTimeValueA.equals(VehicleHmiConstants.EXPECTED_STRADA_TRAVEL_TIME_RESET_VALUE)) {
            travelTimeValueA = VehicleHmiConstants.TRAVEL_TIME_RESET_2_VALUE;
        } else if (travelTimeValueA.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_EMPTY_VALUE)) {
            travelTimeValueA = VehicleHmiConstants.DASH;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "handleTrpATravelTime: Unknown Travel Time Value");
        }
        exitLog();
        return travelTimeValueA;
    }
}