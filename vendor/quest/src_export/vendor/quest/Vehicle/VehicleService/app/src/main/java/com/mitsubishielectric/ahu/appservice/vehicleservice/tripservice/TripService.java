/**
 * @file       TripService.java
 * @brief      TripService Base class. HMI apps can bind to
 *             this class with AIDL interfaces and make communication.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceInterface;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;

/**
 * @brief   TripService Base class. HMI apps can bind to this class with
 *          AIDL interfaces and make communication.
 */
public class TripService extends Service {

    private TripServiceManager mTripServiceManager = null;

    /**
     * Member variable to hold the instance of EtService binder.
     */
    private final ITripServiceInterface.Stub mCallback = new ITripServiceInterface.Stub() {

        @Override
        public void subscribe(ITripServiceListener listener) throws RemoteException {
            entryLog();
            mTripServiceManager.subscribe(listener);
            exitLog();
        }

        @Override
        public void unsubscribe(ITripServiceListener listener) throws RemoteException {
            entryLog();
            mTripServiceManager.unsubscribe(listener);
            exitLog();
        }

        /**
         * @brief  This interface provides value for Trip A Average Fuel consumption.
         * @return float : Value for Trip A Average Fuel consumption.
         */
        @Override
        public float getTripAAverageFuelConsumption() throws RemoteException {
            return mTripServiceManager.getTripAAverageFuelConsumption();
        }

        /**
         * @brief  This interface provides value for Trip B Average Fuel consumption.
         * @return float : Value for Trip b Average Fuel consumption.
         */
        @Override
        public float getTripBAverageFuelConsumption() throws RemoteException {
            return mTripServiceManager.getTripBAverageFuelConsumption();
        }

        /**
         * @brief  This interface provides value
         * @return int : Value for Trip A Average Speed.
         */
        @Override
        public int getTripAAverageSpeed() throws RemoteException {
            return mTripServiceManager.getTripAAverageSpeed();
        }

        /**
         * @brief  This interface provides value for Trip B Average Speed.
         * @return int : Value for Trip B Average Speed.
         */
        @Override
        public int getTripBAverageSpeed() throws RemoteException {
            return mTripServiceManager.getTripBAverageSpeed();
        }

        /**
         * @brief  This interface provides value for Trip A Average Distance.
         * @return float : Value for Trip A Average Distance.
         */
        @Override
        public float getTripADistance() throws RemoteException {
            return mTripServiceManager.getTripADistance();
        }

        /**
         * @brief  This interface provides value for Trip B Average Distance.
         * @return float : Value for Trip B Average Distance.
         */
        @Override
        public float getTripBDistance() throws RemoteException {
            return mTripServiceManager.getTripBDistance();
        }

        /**
         * @brief  This interface provides value for Range.
         * @return int : Value for Range.
         */
        @Override
        public int getRange() throws RemoteException {
            return mTripServiceManager.getRange();
        }

        /**
         * @brief  This interface provides value for Current Fuel Consumption.
         * @return int : Value for Current Fuel Consumption.
         */
        @Override
        public float getCurrentFuelConsumption() throws RemoteException {
            return mTripServiceManager.getCurrentFuelConsumption();
        }

        /**
         * @brief  This interface provides value for Total Distance.
         * @return float : Value for Trip Total Distance.
         */
        @Override
        public float getTotalDistance() throws RemoteException {
            return mTripServiceManager.getTotalDistance();
        }

        /**
         * @brief  This interface provides value for Trip B Travel Time Second.
         * @return int : Value for Trip B Travel Time Second.
         */
        @Override
        public int getTripATravelTimeSecond() throws RemoteException {
            return mTripServiceManager.getTripATravelTimeSecond();
        }

        /**
         * @brief  This interface provides value for Trip B Travel Time Second.
         * @return int : Value for Trip B Travel Time Second.
         */
        @Override
        public int getTripBTravelTimeSecond() throws RemoteException {
            return mTripServiceManager.getTripBTravelTimeSecond();
        }

        /**
         * @brief  This interface provides value for Trip A Travel Time Minute.
         * @return int : Value for Trip A Travel Time Minute.
         */
        @Override
        public int getTripATravelTimeMinute() throws RemoteException {
            return mTripServiceManager.getTripATravelTimeMinute();
        }

        /**
         * @brief  This interface provides value for Trip B Travel Time Minute.
         * @return int : Value for Trip B Travel Time Minute.
         */
        @Override
        public int getTripBTravelTimeMinute() throws RemoteException {
            return mTripServiceManager.getTripBTravelTimeMinute();
        }

        /**
         * @brief  This interface provides value for Trip A Travel Time Hour.
         * @return int : Value for Trip A Travel Time Hour.
         */
        @Override
        public int getTripATravelTimeHour() throws RemoteException {
            return mTripServiceManager.getTripATravelTimeHour();
        }

        /**
         * @brief  This interface provides value for Trip B Travel Time Hour.
         * @return int : Value for Trip B Travel Time Hour.
         */
        @Override
        public int getTripBTravelTimeHour() throws RemoteException {
            return mTripServiceManager.getTripBTravelTimeHour();
        }

        /**
         * @brief  This interface provides value for Fuel Consumption Unit.
         * @return int : Value for Fuel Consumption Unit.
         */
        @Override
        public int getFuelConsumptionUnit() throws RemoteException {
            return mTripServiceManager.getFuelConsumptionUnit();
        }

        /**
         * @brief  This interface provides value for Speed Unit.
         * @return int : Value for Speed Unit.
         */
        @Override
        public int getSpeedUnit() throws RemoteException {
            return mTripServiceManager.getSpeedUnit();
        }

        /**
         * @brief  This interface provides value for Distance Unit.
         * @return int : Value for Distance Unit.
         */
        @Override
        public int getDistanceUnit() throws RemoteException {
            return mTripServiceManager.getDistanceUnit();
        }

        /**
         * @brief  This interface provides value for Fuel Range value.
         * @return int : Value for Fuel Range.
         */
        @Override
        public int getFuelRangeValue() {
            return mTripServiceManager.getFuelRangeValue();
        }

        /**
         * @brief  This interface provides value for Fuel Current economy value.
         * @return float : Value for Fuel Current Economy.
         */
        @Override
        public float getFuelCurrentEconomy() {
            return mTripServiceManager.getFuelCurrentEconomy();
        }

        /**
         * @brief  This interface provides value for Fuel Average economy value.
         * @return float : Value for Fuel Average Economy.
         */
        @Override
        public float getFuelAverageEconomy() {
            return mTripServiceManager.getFuelAverageEconomy();
        }

        /**
         * @brief  This interface provides value for Fuel Total Distance.
         * @return float : Value for Trip Total Distance.
         */
        @Override
        public float getFuelTotalDistance() {

            return mTripServiceManager.getFuelTotalDistance();
        }

        /**
         * @brief  This interface provides value for Fuel Type.
         * @return int : Value for Fuel Type.
         */
        @Override
        public int getProxyFuelType() throws RemoteException {
            return mTripServiceManager.getProxyFuelType();
        }

        /**
         * @brief  This interface provides value for Cluster Display Type.
         * @return int : Value for Cluster Display Type.
         */
        @Override
        public int getProxyClusterDisplayType() throws RemoteException {
            return mTripServiceManager.getProxyClusterDisplayType();
        }

        /**
         * @brief  This interface provides value for Brand Configuration.
         * @return int : Value for Brand Configuration.
         */
        @Override
        public int getProxyBrandConfiguration2() throws RemoteException {
            return mTripServiceManager.getProxyBrandConfiguration2();
        }

        /**
         * @brief  This interface provides value for Vehicle Line Configuration.
         * @return int : Value for Vehicle Line Configuration.
         */
        @Override
        public int getProxyVehicleLineConfiguration() throws RemoteException {
            return mTripServiceManager.getProxyVehicleLineConfiguration();
        }

        /**
         * @brief  This interface is to reset trip A/B short click
         */
        @Override
        public void resetTrip() throws RemoteException {
            mTripServiceManager.resetTrip();
        }

        /**
         * @brief  This interface is to reset Trip A.
         */
        @Override
        public void resetTripA() throws RemoteException {
            mTripServiceManager.resetTripA();
        }

        /**
         * @brief  This interface is to reset Trip B.
         */
        @Override
        public void resetTripB() throws RemoteException {
            mTripServiceManager.resetTripB();
        }

        /**
         * @brief  This interface provides value for Feature kind.
         * @return int : value.
         */
        @Override
        public int getStatus(int featurId) throws RemoteException {
            return mTripServiceManager.getStatus(featurId);
        }
    };

    /**
     * @brief Called by the system when the service is first created.
     *          Do not call this method directly.
     */
    @Override
    public void onCreate() {
        entryLog();
        mTripServiceManager = TripServiceManager.getInstance();
        super.onCreate();
        exitLog();
    }

    /**
     * @brief This function is called when service starts.
     * @param intent : The Intent supplied to startService(Intent)
     * @param flags : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *          service's
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        entryLog();
        exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief onBind will bind the server with client and returns the binder object
     * @param intent : The Intent supplied to obBind
     * @return : IBinder object with AIDL object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        entryLog();
        exitLog();
        return mCallback;
    }
}