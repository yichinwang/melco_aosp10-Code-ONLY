/**
 * @file       TripServiceManager.java
 * @brief      TripServiceManager class provides all functionality related to TripService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice.constant.TripServiceConstants;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief TripServiceManager class provides all functionality related to TripService.
 */
public class TripServiceManager implements ITripServiceManager, ITripFormatDataChangeNotify {

    /**
     * Member variable to store static instance of TripServiceManager.
     */
    private static final TripServiceManager TRIP_SERVICE_MANAGER = new TripServiceManager();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of TripFormatter.
     */
    private TripFormatter mTripFormatter = null;

    /**
     * Memeber variable to hold the list of ITripServiceListener.
     */
    private RemoteCallbackList<ITripServiceListener> mCallbacks = new RemoteCallbackList<>();

    /**
     * Instance of VsmNotificationHandler.
     */
    private TripServiceManager.TripNotificationHandler mHandler = new TripServiceManager.TripNotificationHandler();

    /**
     * Member variable to hold the proxi value of Cluster Display Type
     */
    private int mClusterDisplayType;

    /**
     * Member variable to hold the proxi value of Fuel Type
     */
    private int mFuelType;

    /**
     * Member variable to hold the proxi value of Vehicle Line Configuration
     */
    private int mVehicleLineConfiguration;

    /**
     * Member variable to hold the proxi value of Build Configuration Type
     */
    private int mBuildConfiguration2Type = VehicleServiceConstants.INVALID_BRAND_CONFIG_NUMBER;

    /**
     * Member variable to hold the instance of current trip details.
     */
    private String[] mCurrentTripData = new String[] {
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE, };

    /**
     * Member variable to hold the instance of Trip A details.
     */
    private String[] mTripAData = new String[]{
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE, };

    /**
     * Member variable to hold the instance of Trip B details.
     */
    private String[] mTripBData = new String[]{
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE, };

    /**
     * Member variable to hold the instance of current trip details.
     */
    private String[] mFuelData = new String[] {
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE, };


    /**
     * Member variable to hold the value of distance unit.
     */
    private int mDistanceUnit = TripServiceConstants.INVALID_INT_VALUE;

    /**
     * Member variable to hold the value of speed unit.
     */
    private int mSpeedUnit = TripServiceConstants.INVALID_INT_VALUE;

    /**
     * Member variable to hold the value of fuel consumption unit.
     */
    private int mFuelConsumptionUnit = TripServiceConstants.INVALID_INT_VALUE;

    /**
     * Default Constructor
     */
    private TripServiceManager() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mTripFormatter = new TripFormatter();
        exitLog();

    }

    /**
     * @brief Method to set application context.
     */
    @Override
    public void setContext(Context context) {
        entryLog();
        mTripFormatter.setContext(context);
        mTripFormatter.subscribe(this);
        exitLog();
    }

    /**
     * @brief Method to get instance of TripServiceManager class.
     * @return TripServiceManager: Instance of TripServiceManager class.
     */
    public static TripServiceManager getInstance() {
        return TRIP_SERVICE_MANAGER;
    }

    /**
     * @brief  This interface subscribes the listener of ITripServiceListener.
     * @param  listener : Instance of ITripServiceListener.
     */
    @Override
    public void subscribe(ITripServiceListener listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.register(listener);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_SUBSCRIBE_ITRIP_SERVICE_LISTENER_NULL);
        }
        exitLog();
    }

    /**
     * @brief  This interface subscribes the listener of ITripServiceListener.
     * @param  listener : Instance of ITripServiceListener.
     */
    @Override
    public void unsubscribe(ITripServiceListener listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.unregister(listener);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_UNSUBSCRIBE_ITRIP_SERVICE_LISTENER_NULL);

        }
        exitLog();
    }

    /**
     * @brief  This interface provides value for Trip A Average Fuel consumption.
     * @return float : Value for Trip A Average Fuel consumption.
     */
    @Override
    public float getTripAAverageFuelConsumption() {
        return Float.parseFloat(mTripAData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Trip B Average Fuel consumption.
     * @return float : Value for Trip b Average Fuel consumption.
     */
    @Override
    public float getTripBAverageFuelConsumption() {
        return Float.parseFloat(mTripBData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value
     * @return int : Value for Trip A Average Speed.
     */
    @Override
    public int getTripAAverageSpeed() {
        return (int) Float.parseFloat(mTripAData[TripServiceConstants.AVG_SPEED_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Trip B Average Speed.
     * @return int : Value for Trip B Average Speed.
     */
    @Override
    public int getTripBAverageSpeed() {
        return (int) Float.parseFloat(mTripBData[TripServiceConstants.AVG_SPEED_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Trip A Average Distance.
     * @return float : Value for Trip A Average Distance.
     */
    @Override
    public float getTripADistance() {
        return Float.parseFloat(mTripAData[TripServiceConstants.DISTANCE_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Trip B Average Distance.
     * @return float : Value for Trip B Average Distance.
     */
    @Override
    public float getTripBDistance() {
        return Float.parseFloat(mTripBData[TripServiceConstants.DISTANCE_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Range.
     * @return int : Value for Range.
     */
    @Override
    public int getRange() {
        return (int) Float.parseFloat(mCurrentTripData[TripServiceConstants.CURRENT_RANGE_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Current Fuel Consumption.
     * @return float : Value for Current Fuel Consumption.
     */
    @Override
    public float getCurrentFuelConsumption() {
        return Float.parseFloat(mCurrentTripData[TripServiceConstants
                .CURRENT_FUEL_CONSUMPTION_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Total Distance.
     * @return float : Value for Trip Total Distance.
     */
    @Override
    public float getTotalDistance() {
        return Float.parseFloat(mCurrentTripData[TripServiceConstants.CURRENT_TOTAL_ODOMETER_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Trip A Travel Time Second.
     * @return int : Value for Trip A Travel Time Second.
     */
    @Override
    public int getTripATravelTimeSecond() {
        return (int) Float.parseFloat(mTripAData[TripServiceConstants.TT_SECOND_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Trip B Travel Time Second.
     * @return int : Value for Trip B Travel Time Second.
     */
    @Override
    public int getTripBTravelTimeSecond() {
        return (int) Float.parseFloat(mTripBData[TripServiceConstants.TT_SECOND_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Trip A Travel Time Minute.
     * @return int : Value for Trip A Travel Time Minute.
     */
    @Override
    public int getTripATravelTimeMinute() {
        return (int) Float.parseFloat(mTripAData[TripServiceConstants.TT_MINUTE_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Trip B Travel Time Minute.
     * @return int : Value for Trip B Travel Time Minute.
     */
    @Override
    public int getTripBTravelTimeMinute() {
        return (int) Float.parseFloat(mTripBData[TripServiceConstants.TT_MINUTE_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Trip A Travel Time Hour.
     * @return int : Value for Trip A Travel Time Hour.
     */
    @Override
    public int getTripATravelTimeHour() {
        return (int) Float.parseFloat(mTripAData[TripServiceConstants.TT_HOUR_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Trip B Travel Time Hour.
     * @return int : Value for Trip B Travel Time Hour.
     */
    @Override
    public int getTripBTravelTimeHour() {
        return (int) Float.parseFloat(mTripBData[TripServiceConstants.TT_HOUR_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Fuel Range value.
     * @return int : Value for Fuel Range.
     */
    @Override
    public int getFuelRangeValue() {
        return (int) Float.parseFloat(mFuelData[TripServiceConstants.FUEL_RANGE_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Fuel Current economy value.
     * @return float : Value for Fuel Current Economy.
     */
    @Override
    public float getFuelCurrentEconomy() {
        return Float.parseFloat(mFuelData[TripServiceConstants
                .FUEL_CURRENT_ECONOMY_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Fuel Average economy value.
     * @return float : Value for Fuel Average Economy.
     */
    @Override
    public float getFuelAverageEconomy() {
        return Float.parseFloat(mFuelData[TripServiceConstants
                .FUEL_AVERAGE_ECONOMY_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Fuel Total Distance.
     * @return float : Value for Trip Total Distance.
     */
    @Override
    public float getFuelTotalDistance() {
        return Float.parseFloat(mFuelData[TripServiceConstants.FUEL_TOTAL_ODOMETER_STRING_POSITION]);
    }

    /**
     * @brief  This interface provides value for Fuel Consumption Unit.
     * @return int : Value for Fuel Consumption Unit.
     */
    @Override
    public int getFuelConsumptionUnit() {
        return mFuelConsumptionUnit;
    }

    /**
     * @brief  This interface provides value for Speed Unit.
     * @return int : Value for Speed Unit.
     */
    @Override
    public int getSpeedUnit() {
        return mSpeedUnit;
    }

    /**
     * @brief  This interface provides value for Distance Unit.
     * @return int : Value for Distance Unit.
     */
    @Override
    public int getDistanceUnit() {
        return mDistanceUnit;
    }

    /**
     * @brief  This interface provides value for Fuel Type.
     * @return int : Value for Fuel Type.
     */
    @Override
    public int getProxyFuelType() {
        return mFuelType;
    }

    /**
     * @brief  This interface provides value for Cluster Display Type.
     * @return int : Value for Cluster Display Type.
     */
    @Override
    public int getProxyClusterDisplayType() {
        return mClusterDisplayType;
    }

    /**
     * @brief  This interface provides value for Brand Configuration.
     * @return int : Value for Brand Configuration.
     */
    @Override
    public int getProxyBrandConfiguration2() {
        return mBuildConfiguration2Type;
    }

    /**
     * @brief  This interface provides value for Vehicle Line Configuration.
     * @return int : Value for Vehicle Line Configuration.
     */
    @Override
    public int getProxyVehicleLineConfiguration() {
        return mVehicleLineConfiguration;
    }

    /**
     * @brief  This interface is to reset trip A/B short click.
     */
    @Override
    public void resetTrip() {
        TraceLog.log(Log.WARN, "TripId", " TripServiceManager resetTrip : " + "resetTrip");
        mTripFormatter.resetTrip();
    }

    /**
     * @brief  This interface is to reset Trip A.
     */
    @Override
    public void resetTripA() {
        mTripFormatter.resetTripA();
    }

    /**
     * @brief  This interface is to reset Trip B.
     */
    @Override
    public void resetTripB() {
        mTripFormatter.resetTripB();
    }

    /**
     * @brief  This interface provides value for Feature kind.
     * @return int : value.
     */
    @Override
    public int getStatus(int featureId) {
        return mTripFormatter.getStatus(featureId);
    }

    /**
     * @brief Method to receive telematick ack
     * @param status : Ack status
     */
    @Override
    public void notifyTelematicAck(int status) {
        mTripFormatter.onTelematicAckReceived(status);
    }

    /**
     * @brief Method to check Trip Reset is in progress
     * @return boolean : Trip reset process status
     */
    @Override
    public boolean isTripResetOngoing() {
        entryLog();
        boolean status = mTripFormatter.isTripResetOngoing();
        exitLog();
        return status;
    }

    /**
     * @brief  This interface notifies the change in kind value.
     * @param  kind : Kind constant of TripService.
     * @param  value : Change kind value.
     */
    @Override
    public void notifyStatus(int kind, float value) {
        entryLog();

        int kindType = getKindType(kind);
        TraceLog.log(Log.INFO, "TripServiceManager", "kindType " + kindType);

        if (kindType != TripServiceConstants.TripKindType.INVALID) {
            switch (kindType) {
                case TripServiceConstants.TripKindType.TRIP_A:
                    setTripAData(kind, value);
                    break;
                case TripServiceConstants.TripKindType.TRIP_B:
                    setTripBData(kind, value);
                    break;
                case TripServiceConstants.TripKindType.TRIP_A_B:
                    setCurrentTripData(kind, value);
                    break;
                case TripServiceConstants.TripKindType.FUEL:
                    setFuelTripData(kind, value);
                    break;
                default:
                    break;
            }
        } else {
            setUnitValue(kind, (int) value);
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", kind);
        bundle.putFloat("value", value);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_NULL_HANDLER_NOTIFY_STATUS);
        }
        exitLog();
    }

    /**
     * @brief This interface notifies vehicle config value
     * @param kind : Proxi kind
     * @param value : Proxi value.
     */
    @Override
    public void notifyConfigValue(String kind, int value) {
        entryLog();
        if (kind.equals(VehicleServiceConstants.VehicleProxy.BUILD_CONFIGURATION_2)) {
            mBuildConfiguration2Type = value;
        } else if (kind.equals(VehicleServiceConstants.VehicleProxy.CLUSTER_DISPLAY_TYPE)) {
            mClusterDisplayType = value;
            TraceLog.log(Log.INFO, "TripServiceManager", "ClusterDisplayType " + mClusterDisplayType);
        } else if (kind.equals(VehicleServiceConstants.VehicleProxy.FUEL_TYPE)) {
            mFuelType = value;
            TraceLog.log(Log.INFO, "TripServiceManager", "FuelType " + mFuelType);

        } else if (kind.equals(VehicleServiceConstants.VehicleProxy.VEHICLE_LINE_CONFIGURATION)) {
            mVehicleLineConfiguration = value;
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "NOTIFY, VALUE :" + kind);
        }
        exitLog();
    }

    /**
     * @brief This method will set Trip A data
     * @param kind : Trip A kind
     * @param value : Trip A value
     */
    private void setTripAData(int kind, float value) {
        entryLog();
        switch (kind) {
            case TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE:
                mTripAData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE:
                mTripAData[TripServiceConstants.AVG_SPEED_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE:
                mTripAData[TripServiceConstants.DISTANCE_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE:
                mTripAData[TripServiceConstants.TT_HOUR_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE:
                mTripAData[TripServiceConstants.TT_MINUTE_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE:
                mTripAData[TripServiceConstants.TT_SECOND_STRING_POSITION]
                        = String.valueOf(value);
                break;
            default:
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_MANAGER_INVALID_KIND);
                break;
        }
        exitLog();
    }

    /**
     * @brief This method will set Trip B data
     * @param kind : Trip A kind
     * @param value : Trip A value
     */
    private void setTripBData(int kind, float value) {
        entryLog();
        switch (kind) {
            case TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE:
                mTripBData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE:
                mTripBData[TripServiceConstants.AVG_SPEED_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE:
                mTripBData[TripServiceConstants.DISTANCE_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE:
                mTripBData[TripServiceConstants.TT_HOUR_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE:
                mTripBData[TripServiceConstants.TT_MINUTE_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE:
                mTripBData[TripServiceConstants.TT_SECOND_STRING_POSITION]
                        = String.valueOf(value);
                break;
            default:
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIPB_MANAGER_INVALID_KIND);
                break;
        }
        exitLog();
    }

    /**
     * @brief This method will set Trip A_B data
     * @param kind : Trip A kind
     * @param value : Trip A value
     */
    private void setCurrentTripData(int kind, float value) {
        entryLog();
        switch (kind) {
            case TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B:
                mCurrentTripData[TripServiceConstants.CURRENT_FUEL_CONSUMPTION_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE:
                mCurrentTripData[TripServiceConstants.CURRENT_RANGE_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_A_B:
                mCurrentTripData[TripServiceConstants.CURRENT_TOTAL_ODOMETER_STRING_POSITION]
                        = String.valueOf(value);
                break;
            default:
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CURRENT_TRIP_MANAGER_INVALID_KIND);
                break;
        }
        exitLog();
    }

    /**
     * @brief This method will set Fuel data
     * @param kind : Fuel  kind
     * @param value : Fuel value
     */
    private void setFuelTripData(int kind, float value) {
        entryLog();
        switch (kind) {
            case TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE:
                mFuelData[TripServiceConstants.FUEL_RANGE_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE:
                mFuelData[TripServiceConstants.FUEL_CURRENT_ECONOMY_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE:
                mFuelData[TripServiceConstants.FUEL_AVERAGE_ECONOMY_STRING_POSITION]
                        = String.valueOf(value);
                break;
            case TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_FUEL:
                mFuelData[TripServiceConstants.FUEL_TOTAL_ODOMETER_STRING_POSITION]
                        = String.valueOf(value);
                break;
            default:
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_FUEL_TRIP_MANAGER_INVALID_KIND);
                break;
        }
        exitLog();
    }

    /**
     * @brief This method will set unit data
     * @param kind : Unit kind
     * @param value : Unit value
     */
    private void setUnitValue(int kind, int value) {
        entryLog();
        switch (kind) {
            case TripServiceInterfaceConstants.Kind.DISTANCE_UNIT:
                mDistanceUnit = value;
                break;
            case TripServiceInterfaceConstants.Kind.SPEED_UNIT:
                mSpeedUnit = value;
                break;
            case TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT:
                mFuelConsumptionUnit = value;
                break;
            default:
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_UNIT_TRIP_MANAGER_INVALID_KIND);
                break;
        }
        exitLog();
    }

    /**
     * @brief This method return the kind belongs to which trip category
     * @param kind : Trip Kind
     * @return int : Kind type.
     */
    private int getKindType(int kind) {
        entryLog();
        int kindType;
        switch (kind) {
            case TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE:
            case TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE:
            case TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE:
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE:
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE:
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE:
                kindType = TripServiceConstants.TripKindType.TRIP_A;
                break;
            case TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE:
            case TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE:
            case TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE:
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE:
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE:
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE:
                kindType = TripServiceConstants.TripKindType.TRIP_B;
                break;
            case TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B:
            case TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE:
            case TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_A_B:
                kindType = TripServiceConstants.TripKindType.TRIP_A_B;
                break;
            case TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE:
            case TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE:
            case TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE:
            case TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_FUEL:
                kindType = TripServiceConstants.TripKindType.FUEL;
                break;
            default:
                kindType = TripServiceConstants.TripKindType.INVALID;
                break;
        }
        exitLog();
        return kindType;
    }

    /**
     * @brief Handler class for VSM Notification
     */
    private class TripNotificationHandler extends Handler {

        /**
         * Weak reference object
         */
        private WeakReference<RemoteCallbackList<ITripServiceListener>> mCallback;

        /**
         * Variable contains reference of LogUtility.
         */
        private LogUtility mLoggerInstance;

        /**
         * @brief Method to set callback reference of list of IVsmServiceListener.
         * @param callback : IVsmServiceListener callback list.
         */
        public void setCallbackListener(RemoteCallbackList<ITripServiceListener> callback) {
            mCallback = new WeakReference<>(callback);
        }

        /**
         * @breif This method executes handler specified task
         * @param msg : Inastance of message bundle.
         */
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            int kind = bundle.getInt("kind");
            float value = bundle.getFloat("value");

            RemoteCallbackList<ITripServiceListener> callback = mCallback.get();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

            if (callback != null) {
                int broadcastCount = callback.beginBroadcast();
                for (int index = 0; index < broadcastCount; index++) {
                    notifyKindValue(callback.getBroadcastItem(index), kind, value);
                }
                callback.finishBroadcast();
            }
        }

        void notifyKindValue(ITripServiceListener iTripServiceListener, int kind, float value) {
            try {
                switch (kind) {
                    case TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE:
                        iTripServiceListener.notifyTripAAverageFuelConsumption(value);
                        break;
                    case TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE:
                        iTripServiceListener.notifyTripAAverageSpeed((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE:
                        iTripServiceListener.notifyTripADistance(value);
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE:
                        iTripServiceListener.notifyTripATravelTimeHour((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE:
                        iTripServiceListener.notifyTripATravelTimeMinute((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE:
                        iTripServiceListener.notifyTripATravelTimeSecond((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE:
                        iTripServiceListener.notifyTripBAverageFuelConsumption(value);
                        break;
                    case TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE:
                        iTripServiceListener.notifyTripBAverageSpeed((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE:
                        iTripServiceListener.notifyTripBDistance(value);
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE:
                        iTripServiceListener.notifyTripBTravelTimeHour((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE:
                        iTripServiceListener.notifyTripBTravelTimeMinute((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE:
                        iTripServiceListener.notifyTripBTravelTimeSecond((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B:
                        iTripServiceListener.notifyCurrentFuelConsumption(Float.parseFloat(
                                mCurrentTripData[TripServiceConstants.CURRENT_FUEL_CONSUMPTION_STRING_POSITION]));
                        break;
                    case TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE:
                        iTripServiceListener.notifyRange((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_A_B:
                        iTripServiceListener.notifyTotalDistance(value);
                        break;
                    case TripServiceInterfaceConstants.Kind.DISTANCE_UNIT:
                        iTripServiceListener.notifyDistanceUnit((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.SPEED_UNIT:
                        iTripServiceListener.notifySpeedUnit((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT:
                        iTripServiceListener.notifyFuelConsumptionUnit((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE:
                        iTripServiceListener.notifyFuelRange((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE:
                        iTripServiceListener.notifyFuelCurrentEconomy((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE:
                        iTripServiceListener.notifyFuelAverageEconomy((int) value);
                        break;
                    case TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_FUEL:
                        iTripServiceListener.notifyFuelTotalDistance((int) value);
                        break;
                    default:
                        mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_CPU_COM_INT_KIND);
                        break;
                }
            } catch (RemoteException remoteException) {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_NOTIFY_KIND_VALUE_NULL,
                        remoteException.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, remoteException);
            }
        }
    }



}