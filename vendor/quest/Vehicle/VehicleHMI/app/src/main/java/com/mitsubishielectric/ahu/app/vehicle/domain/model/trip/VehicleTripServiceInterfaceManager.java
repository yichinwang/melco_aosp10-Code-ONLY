/**
 * @file       VehicleTripServiceInterfaceManager.java
 * @brief      VehicleTripServiceInterfaceManager class binds with Trip Service and interacts with its interfaces.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceInterface;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TripId;

import java.lang.ref.WeakReference;


/**
 * @brief ehicleTripServiceInterfaceManager class binds with Trip Service and interacts with its interfaces.
 */
public class VehicleTripServiceInterfaceManager extends ITripServiceListener.Stub implements
        ServiceConnection {

    /**
     * Instance variable for VehicleTripServiceInterfaceManager.
     */
    private static VehicleTripServiceInterfaceManager sInstance;

    /**
     * Instance of ITripServiceInterface.
     */
    private ITripServiceInterface mTripServiceInterface = null;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleTripProperty holding the changed Trip Id property.
     */
    private VehicleTripProperty mChangedTripId;

    /**
     * Instance of VehicleTripProperty denoting Trip ID.
     */
    private VehicleTripProperty mTripId;

    /**
     * Instance of Vehicle property pool.
     */
    private VehicleTripPropertyPool mVehicleTripPropertyPool;

    /**
     * Instance of VehicleMainModel.
     */
    private WeakReference<VehicleMainModel> mVehicleMainModel = null;

    /**
     * Member variable to hold the instance of Util class.
     */
    private Util mUtil = new Util();

    /**
     * Screen size
     */
    private final VehicleTripProperty mScreenSize;

    /**
     * Member variable to hold brand configuration value.
     */
    private int mTripAvailabitiyValue = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store service bind reference counter.
     */
    private boolean mTripServiceBindStatus = false;

    /**
     * @brief Constructor of VehicleTripServiceInterfaceManager class.
     */
    private VehicleTripServiceInterfaceManager() {
        TraceLog.entryLog();

        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        mVehicleTripPropertyPool = VehicleTripPropertyPool.getInstance();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        if (mVehicleTripPropertyPool != null) {
            mChangedTripId = mVehicleTripPropertyPool.getObservable(VehicleHmiConstants
                    .TripPropertyId.VEHICLE_CHANGED_TRIP_ID);
            mTripId = mVehicleTripPropertyPool.getObservable(VehicleHmiConstants.TripPropertyId
                    .VEHICLE_TRIP_ID);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERTY_POOL_NOT_INITIALIZED);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of VehicleTripServiceInterfaceManager.
     * @return Instance of VehicleTripServiceInterfaceManager.
     */
    public static VehicleTripServiceInterfaceManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        if (sInstance == null) {
            sInstance = new VehicleTripServiceInterfaceManager();
        }
        return sInstance;
    }

    /**
     * @brief Get Instance of VehicleMainModel
     * @param vehicleMainModel : Instance of VehicleMainModel.
     */
    public void addMainModelNotifyListener(VehicleMainModel vehicleMainModel) {
        TraceLog.entryLog();
        mVehicleMainModel = new WeakReference<>(vehicleMainModel);
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        entryLog();
        mTripServiceInterface = ITripServiceInterface.Stub.asInterface(service);
        try {
            if (mTripServiceInterface != null) {
                mTripServiceInterface.subscribe(this);
            }
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Trip onServiceConnected");
            mVehicleMainModel.get().onServiceConnectedStatus(true);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("onServiceConnected", remoteException);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_MNGR_CONNECTED_INERFACE_EXCEPTION,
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
        try {
            mTripServiceInterface.unsubscribe(this);
            mVehicleMainModel.get().onServiceConnectedStatus(true);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("onServiceDisconnected", remoteException);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_MNGR_DISCONNECTED_INERFACE_EXCEPTION,
                    remoteException.getMessage());
        }
        mTripServiceInterface = null;
        exitLog();
    }

    /**
     * Method to Bind with vehicle service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        if (mTripServiceInterface == null) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Trip bindService 1");
            mContext = context.getApplicationContext();
            Intent tripServiceIntent = new Intent();
            tripServiceIntent.setClassName(TripServiceInterfaceConstants.TRIP_SERVICE_PACKAGE_NAME,
                    TripServiceInterfaceConstants.TRIP_SERVICE_PACKAGE_NAME
                            + TripServiceInterfaceConstants.TRIP_SERVICE_CLASS_NAME);
            TraceLog.log(Log.INFO, "class name", TripServiceInterfaceConstants.TRIP_SERVICE_PACKAGE_NAME
                    + TripServiceInterfaceConstants.TRIP_SERVICE_CLASS_NAME);

            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_PACKAGE_DETAILS,
                    TripServiceInterfaceConstants.TRIP_SERVICE_PACKAGE_NAME
                            + TripServiceInterfaceConstants.TRIP_SERVICE_CLASS_NAME);

            tripServiceIntent.putExtra(VehicleHmiConstants.BINDER_TYPE,
                    VehicleHmiConstants.DEFAULT_INT_VALUE);
            if (context.bindService(tripServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mTripServiceBindStatus = true;
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_BIND_SUCCESS);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_BIND_FAILED);
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Trip bindService 2");
            mVehicleMainModel.get().onServiceConnectedStatus(true);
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
        if (mTripServiceInterface != null) {
            status = format(getStatusBasedOnKind(kind));
            if (status.equals(VehicleHmiConstants.INVALID_VALUE)) {
                status = VehicleHmiConstants.DASH;
            }
            TraceLog.log(Log.INFO, "VehicleTripServiceInterfaceManager", "Status_Based_on_Kind " + status);
        }  else {
            TraceLog.log(Log.INFO, "VehicleTripServiceInterfaceManager", "VEHICLE_HMI_TRIP_SRV_INTERFACE_NULL");
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_INTERFACE_NULL);
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to set the setting list.
     * @param propertyName : int - setting id.
     * @return value corresponding to requested property..
     */
    public int getIntStatus(int propertyName) {
        int propertyValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        try {
            if (mTripServiceInterface != null) {
                propertyValue = mTripServiceInterface.getStatus(propertyName);

                TraceLog.log(Log.INFO, "VehicleTripServiceInterfaceManager", "Property_Name " + propertyName);
                TraceLog.log(Log.INFO, "VehicleTripServiceInterfaceManager", "Property_Value " + propertyValue);

                if (propertyName == TripServiceInterfaceConstants.Kind.TRIP_AVAILABILITY) {
                    mTripAvailabitiyValue = propertyValue;
                }
                TraceLog.log(Log.INFO, "VehicleTripServiceInterfaceManager",
                        "Trip_Availability " + mTripAvailabitiyValue);
            }
        } catch (RemoteException e) {
            TraceLog.log(Log.INFO, "VehicleTripServiceInterfaceManager",
                    "Trip_Availability_Exception " + e.getMessage());
            TraceLog.exceptionLog(VehicleHmiConstants.TAG, e);
        }
        return propertyValue;
    }

    /**
     * @brief Method to get the Status of trip.
     * @param kind : int Name of kind
     * @return float : value for kind
     */
    private float getStatusBasedOnKind(int kind) {
        float value = VehicleHmiConstants.DEFAULT_INT_VALUE;
        try {
            switch (kind) {
                case TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE:
                    value = mTripServiceInterface.getTripAAverageFuelConsumption();
                    break;
                case TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE:
                    value = mTripServiceInterface.getTripAAverageSpeed();
                    break;
                case TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE:
                    value = mTripServiceInterface.getTripADistance();
                    break;
                case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE:
                    value = mTripServiceInterface.getTripATravelTimeHour();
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
        return value;
    }

    /**
     * @brief Method to reset trip short click.
     */
    void resetTripShortClick() {
        entryLog();
        if (mTripServiceInterface != null) {
            try {
                TraceLog.log(Log.WARN, "TripId",
                        "VehicleTripServiceInterfaceManager  : " + "resetTripShortClick");
                mTripServiceInterface.resetTrip();
            } catch (RemoteException e) {
                TraceLog.exceptionLog(VehicleHmiConstants.TAG, e);
            }
        }
        exitLog();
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
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_A_SRV_INTERFACE_NULL);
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
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_B_SRV_INTERFACE_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to get notification of Setting property changes
     * @param kind : int Name of kind
     * @param value : int value of value
     * @throws RemoteException : Remote Connection exception
     */
    public void notifyStatus(int kind, float value) throws RemoteException {
        entryLog();
        String notifiedValue = format(value);
        TraceLog.log(Log.WARN, "[Trip] VehicleTripServiceInterfaceManger notifyStatus",
                "TripId: " + mTripId.getData() + " getTripId(kind): " + getTripId(kind));

        if (mTripId.getData() == getTripId(kind)) {

            if (kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE
                    || kind ==  TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE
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
            mVehicleTripPropertyPool.setTripDetailList(kind, notifiedValue);
            mChangedTripId.setData(getTripId(kind));
        }

        if (kind == TripServiceInterfaceConstants.Kind.DISTANCE_UNIT || kind
                == TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT || kind
                == TripServiceInterfaceConstants.Kind.SPEED_UNIT) {
            if (notifiedValue.equals(VehicleHmiConstants.INVALID_VALUE)) {
                notifiedValue = VehicleHmiConstants.DASH;
            }
            mVehicleTripPropertyPool.setTripDetailUnit(kind, notifiedValue);
            mChangedTripId.setData(mTripId.getData());
        }
        exitLog();
    }

    /**
     * @brief  Method to notifies the change in Trip A Average Fuel consumption.
     * @param  value : Value for Trip A Average Fuel consumption.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripAAverageFuelConsumption(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE, value);
    }

    /**
     * @brief  Method to notifies the change in Trip B Average Fuel consumption.
     * @param  value : Value for Trip B Average Fuel consumption.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBAverageFuelConsumption(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE, value);
    }

    /**
     * @brief  Method to notifies the change in Trip A Average Speed.
     * @param  value : Value for Trip A Average Speed.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripAAverageSpeed(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE, value);
    }

    /**
     * @brief  Method to notifies the change in Trip B Average Speed.
     * @param  value : Value for Trip B Average Speed.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBAverageSpeed(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE, value);
    }

    /**
     * @brief  Method to notifies the change in Trip A Distance.
     * @param  value : Value for Trip A Distance.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripADistance(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE, value);
    }

    /**
     * @brief  Method to notifies the change in Trip B Distance.
     * @param  value : Value for Trip B Distance.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBDistance(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE, value);
    }

    /**
     * @brief  Method to notifies Range.
     * @param  value : Value for Range.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyRange(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE, value);
    }

    /**
     * @brief  Method to notifies Current Fuel Consumption.
     * @param  value : Value for Current Fuel Consumption.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyCurrentFuelConsumption(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B, value);
    }

    /**
     * @brief  Method to notifies Total Distance.
     * @param  value : Value for Total Distance.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTotalDistance(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_A_B, value);
    }

    /**
     * @brief  Method to notifies Fuel Consumption Unit.
     * @param  value : Value for Fuel Consumption Unit.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyFuelConsumptionUnit(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT, value);
    }

    /**
     * @brief  Method to notifies Speed Unit.
     * @param  value : Value for Speed Unit.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifySpeedUnit(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.SPEED_UNIT, value);
    }

    /**
     * @brief  Method to notifies Distance Unit.
     * @param  value : Value for Distance Unit.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyDistanceUnit(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_UNIT, value);
    }

    /**
     * @brief  Method to notifies the change in Trip A Travel Second.
     * @param  value : Value for Trip A Travel Second.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripATravelTimeSecond(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE, value);
    }

    /**
     * @brief  Method to notifies the change in Trip A Travel Minute.
     * @param  value : Value for Trip A Travel Minute.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripATravelTimeMinute(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE, value);
    }

    /**
     * @brief  Method to notifies the change in Trip A Travel Hour.
     * @param  value : Value for Trip A Travel Hour.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripATravelTimeHour(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE, value);
    }

    /**
     * @brief  Method to notifies the change in Trip B Travel Second.
     * @param  value : Value for Trip B Travel Second.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBTravelTimeSecond(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE, value);
    }

    /**
     * @brief  Method to notifies the change in Trip B Travel Minute.
     * @param  value : Value for Trip B Travel Minute.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBTravelTimeMinute(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE, value);
    }

    /**
     * @brief  Method to notifies the change in Trip B Travel Hour.
     * @param  value : Value for Trip B Travel Hour.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyTripBTravelTimeHour(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE, value);
    }

    /**
     * @brief  Method to notifies Range Fuel.
     * @param  value : Value for Range.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyFuelRange(int value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE, value);
    }

    /**
     * @brief  Method to notifies Current Fuel Economy.
     * @param  value : Value for Current Fuel Consumption.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyFuelCurrentEconomy(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE, value);
    }

    /**
     * @brief  Method to notifies Average Fuel Economy.
     * @param  value : Value for Average Fuel Consumption.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyFuelAverageEconomy(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE, value);
    }

    /**
     * @brief  Method to notifies Total Distance Fuel.
     * @param  value : Value for Total Distanc Fuele.
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void  notifyFuelTotalDistance(float value) throws RemoteException {
        notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_FUEL, value);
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
     * @brief Method to get Trip B travel time
     * @return String : trip B time
     */
    private String handelTripBTravelTime() {
        entryLog();
        final String travelTimeHourValueB = getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_B_HOUR_VALUE);
        final String travelTimeMinuteValueB = getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_B_MINUTE_VALUE);

        final String travelTimeSecondValueB = getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_B_SECOND_VALUE);

        String travelTimeValueB = TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE;

        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (travelTimeHourValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeSecondValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueB = travelTimeHourValueB + "h" + travelTimeMinuteValueB + "m"
                        + travelTimeSecondValueB + "s";
            }
        } else {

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
        travelTimeValueB = mUtil.correctTravelTimeValue(travelTimeValueB,
                getStatus(TripServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION));
        exitLog();
        return travelTimeValueB;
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
        final String travelTimeSecondValueA = getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_A_SECOND_VALUE);

        String travelTimeValueA = TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE;

        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (travelTimeHourValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeSecondValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueA = travelTimeHourValueA + "h" + travelTimeMinuteValueA + "m"
                        + travelTimeSecondValueA + "s";
            }
        } else {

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
        travelTimeValueA = mUtil.correctTravelTimeValue(travelTimeValueA,
                getStatus(TripServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION));
        exitLog();
        return travelTimeValueA;
    }

    /**
     * @brief Method to get trip id
     * @param kind : Kind property constant
     * @return int : Trip Id
     */
    private int getTripId(int kind) {
        entryLog();
        String clusterDisplayType = getStatus(TripServiceInterfaceConstants.Kind.PROXI_CLUSTER_DISPLAY_TYPE);
        int tripId = TripId.INVALID;

        if (clusterDisplayType.equals(TripServiceInterfaceConstants.ClusterDisplayType.BASE_DISPLAY)) {

            if (kind == TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B
                || kind == TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE
                || kind == TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE
                || kind == TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE
                || kind == TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_VALUE) {
                tripId = TripId.TRIP_A_ID;
            }
        } else {
            if (kind == TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE
                || kind == TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE
                || kind == TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_VALUE) {
                tripId = TripId.TRIP_A_ID;
            } else if (kind == TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE
                || kind == TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE
                || kind == TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE
                || kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_VALUE) {
                tripId = TripId.TRIP_B_ID;
            } else if (kind == TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE
                    || kind == TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE
                    || kind == TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE) {
                tripId = TripId.FUEL_ID;
            } else if (kind == TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B
                || kind == TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE) {
                tripId = TripId.CURRENT_TRIP_ID;
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getTripId: Unknown Kind");
            }
        }
        TraceLog.log(Log.WARN, "[Trip] VehicleTripServiceInterfaceManger getTripId",
                "TripId: " + tripId);
        exitLog();
        return  tripId;
    }

    /**
     * Method to unbind with vehicle service.
     * @param context : Context type.
     */
    public void unbindService(Context context) {
        if (mContext != null && mTripServiceBindStatus) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_BIND_UNBIND);
            mTripServiceInterface = null;
            mContext.unbindService(this);
            mTripServiceBindStatus = false;
        }
    }

    /**
     * @brief Method to get brand configuration
     * @return int : Trip Id
     */
    public int getTripAvailabity() {
        return mTripAvailabitiyValue;
    }
}