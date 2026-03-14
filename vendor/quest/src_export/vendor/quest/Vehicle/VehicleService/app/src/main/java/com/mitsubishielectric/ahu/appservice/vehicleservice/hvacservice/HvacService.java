/**
 * @file HvacService.java
 * @brief HvacService Base class. HMI apps can bind to
 *     this class with AIDL interfaces and make communication.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimateCallProperty;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceLogId;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacSubfunction;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceInterface;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

public class HvacService extends Service {

    /**
     * Constant for Message Status
     */
    private static final String STATUS = ",status : ";

    /**
     * Member variable to hold the instance on HvacServiceManager.
     */
    private HvacServiceManager mHvacServiceManager = null;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of Hvac Service binder.
     */
    IHvacServiceInterface.Stub mHvacServiceInterface = new IHvacServiceInterface.Stub() {

        /**
         * @brief This interface subscribes the listener of IHvacServiceListener.
         * @param  listener : Instance of IHvacServiceListener.
         */
        @Override
        public void subscribe(IHvacServiceListener listener) throws RemoteException {
            log(Log.INFO, HvacServiceConstants.TAG, "subscribe hvac service listener for all the features");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_LISTENER_SUBSCRIBE_FOR_ALL);
            mHvacServiceManager.subscribe(listener);
        }

        /**
         * @brief This interface unsubscribes the listener of IHvacServiceListener.
         * @param  listener : Instance of IHvacServiceListener.
         */
        @Override
        public void unsubscribe(IHvacServiceListener listener) throws RemoteException {
            log(Log.INFO, HvacServiceConstants.TAG, "unsubscribe hvac service listener for all the features");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_LISTENER_UNSUBSCRIBE_FOR_ALL);
            mHvacServiceManager.unsubscribe(listener);
        }

        /**
         * @brief This interface subscribes the listener of IHvacServiceListener for specific property.
         * @param propertyKind : specific property id.
         * @param listener : Instance of IHvacServiceListener.
         */
        @Override
        public void subscribeHvacServiceListener(int propertyKind, IHvacServiceListener listener)
            throws RemoteException {
            log(Log.INFO, HvacServiceConstants.TAG, "subscribe hvac service listener for individual feature.");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_LISTENER_SUBSCRIBE_FOR_INDIVIDUAL);
            mHvacServiceManager.subscribeHvacServiceListener(propertyKind, listener);
        }

        /**
         * @brief This interface unsubscribes the listener of IHvacServiceListener  for specific property.
         * @param propertyKind : specific property id.
         * @param listener : Instance of IHvacServiceListener.
         */
        @Override
        public void unsubscribeHvacServiceListener(int propertyKind, IHvacServiceListener listener)
            throws RemoteException {
            log(Log.INFO, HvacServiceConstants.TAG, "unsubscribe hvac service listener for individual feature");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_LISTENER_UNSUBSCRIBE_FOR_INDIVIDUAL);
            mHvacServiceManager.unsubscribeHvacServiceListener(propertyKind, listener);
        }

        /**
         * @brief This interface provides value of the Air Condition.
         * @param  airCondType : Air Condition type.
         * @return int : Value of the status.
         */
        @Override
        public int getAirCondStatus(int airCondType) throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get air condition status type : " + airCondType);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_AC_STATUS, airCondType);
            return mHvacServiceManager.getAirCondStatus(airCondType);
        }

        /**
         * @brief This interface is used to set status to Air Condition.
         * @param  airCondType : Air Condition type.
         * @param pressStatus : Value of the pressed status.
         */
        @Override
        public void setAirCondPressStatus(int airCondType, int pressStatus) throws RemoteException {
            entryLog();
            log(Log.INFO, HvacServiceConstants.TAG,
                "set air condition status type : " + airCondType + ", status : " + pressStatus);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_AC_STATUS, new Integer[]{airCondType, pressStatus});
            TraceLog.log(HvacServiceConstants.TAG,
                "HvacService setAirCondPressStatus" + airCondType
                    + "pressstatus" + pressStatus);
            mHvacServiceManager.setAirCondPressStatus(airCondType, pressStatus);
            exitLog();
        }

        /**
         * @brief This interface provides status of the AUTO Temperature zone.
         * @param  autoTempContZone : AUTO Temperature zone.
         * @return int : Value of the status.
         */
        @Override
        public int getAutoTempContStatus(int autoTempContZone) throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get auto temperature zone :" + autoTempContZone);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_AUTO_TEMPERATURE_STATUS, autoTempContZone);
            return mHvacServiceManager.getAutoTempContStatus(autoTempContZone);
        }

        /**
         * @brief This interface is used to set status to AUTO Temperature zone.
         * @param  autoTempContZone : AUTO Temperature zone.
         * @param pressStatus : Value of the pressed status.
         */
        @Override
        public void setAutoTempContPressStatus(int autoTempContZone, int pressStatus) throws RemoteException {
            entryLog();
            log(Log.INFO, HvacServiceConstants.TAG,
                "set auto temperature zone :" + autoTempContZone + ", status : " + pressStatus);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_AUTO_TEMPERATURE_STATUS,
                new Integer[]{autoTempContZone, pressStatus});
            mHvacServiceManager.setAutoTempContPressStatus(autoTempContZone, pressStatus);
            exitLog();
        }

        /**
         * @brief This interface provides status of the Defrost type.
         * @param  defrostType : Defrost Type.
         * @return int : Value of the status.
         */
        @Override
        public int getDefrostStatus(int defrostType) throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get defrost status type :" + defrostType);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_DEFROST_STATUS, defrostType);
            return mHvacServiceManager.getDefrostStatus(defrostType);
        }

        /**
         * @brief This interface is used to set status to Defrost Type.
         * @param  defrostType : Defrost Type.
         * @param pressStatus : Value of the pressed status.
         */
        @Override
        public void setDefrostPressStatus(int defrostType, int pressStatus) throws RemoteException {
            entryLog();
            log(Log.INFO, HvacServiceConstants.TAG, "set defrost status type :"
                + defrostType + ",status" + pressStatus);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_DEFROST_STATUS,
                new Integer[]{defrostType, pressStatus});
            mHvacServiceManager.setDefrostPressStatus(defrostType, pressStatus);
            exitLog();
        }

        /**
         * @brief This interface provides status of the Recirculation.
         * @return int : Value of the Recirculation.
         */
        @Override
        public int getRecirculationStatus() throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get recirculation status");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_RECIRCULATION_STATUS);
            return mHvacServiceManager.getRecirculationStatus(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION);
        }

        /**
         * @brief This interface is used to set status to Recirculation.
         * @param pressStatus : Value of the pressed status.
         */
        @Override
        public void setRecirculationPressStatus(int pressStatus) throws RemoteException {
            entryLog();
            log(Log.INFO, HvacServiceConstants.TAG, "set recirculation status : " + pressStatus);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_RECIRCULATION_STATUS, pressStatus);
            mHvacServiceManager.setRecirculationPressStatus(HvacServiceInterfaceConstants
                .FeatureKind.RECIRCULATION, pressStatus);
            exitLog();
        }

        /**
         * @brief This interface provides status of the Tri-Mode.
         * @return int : Value of the Tri-Mode.
         */
        @Override
        public int getTriModeStatus() throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get tri-mode status");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_TRI_MODE_STATUS);
            return mHvacServiceManager.getTriModeStatus(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE);
        }

        /**
         * @brief This interface is used to set status to Tri-Mode.
         * @param triModeButtonType : tri mode button type.
         * @param pressStatus : Value of the pressed status.
         */
        @Override
        public void setTriModePressStatus(int triModeButtonType, int pressStatus) throws RemoteException {
            entryLog();
            log(Log.INFO, HvacServiceConstants.TAG,
                "set tri-mode status type : " + triModeButtonType + STATUS + pressStatus);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_TRI_MODE_STATUS,
                new Integer[]{triModeButtonType, pressStatus});
            mHvacServiceManager.setTriModePressStatus(triModeButtonType, pressStatus);
            exitLog();
        }

        /**
         * @brief This interface provides status of the AirFlowMode.
         * @return int : Value of the air flow mode.
         */
        @Override
        public int getAirflowModeStatus() throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get air flow mode status");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_AIR_FLOW_MODE_STATUS);
            return mHvacServiceManager.getAirflowModeStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE);
        }

        /**
         * @brief This interface is used to set status to AirFlowMode.
         * @param airflowModeButtonType : air flow mode button type.
         * @param pressStatus : Value of the pressed status.
         */
        @Override
        public void setAirflowModePressStatus(int airflowModeButtonType, int pressStatus) throws RemoteException {
            entryLog();
            log(Log.INFO, HvacServiceConstants.TAG,
                "set air flow mode status type : " + airflowModeButtonType + STATUS + pressStatus);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_AIR_FLOW_MODE_STATUS,
                new Integer[]{airflowModeButtonType, pressStatus});
            mHvacServiceManager.setAirflowModePressStatus(airflowModeButtonType, pressStatus);
            exitLog();
        }

        /**
         * @brief This interface provides status of the Blower Control.
         * @param blowerZone : blower zone.
         * @return int : blower speed value.
         */
        @Override
        public int getBlowerFanSpeed(int blowerZone) throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get blower fan speed zone : " + blowerZone);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_BLOWER_SPEED, blowerZone);
            return mHvacServiceManager.getBlowerFanSpeed(blowerZone);
        }

        /**
         * @brief This interface is used to set status to Blower control.
         * @param blowerZone : blower zone.
         * @param blowerButtonType : blower button type.
         * @param pressStatus : press status.
         * @param blowerFanSpeed : blower speed value.
         */
        @Override
        public void setBlowerPressStatus(int blowerZone, int blowerButtonType, int pressStatus,
                                         int blowerFanSpeed) throws RemoteException {
            entryLog();
            log(Log.INFO, HvacServiceConstants.TAG,
                "set blower status zone : " + blowerZone + ",type : "
                    + blowerButtonType + STATUS + pressStatus + ",fan speed : " + blowerFanSpeed);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_BLOWER_SPEED,
                new Integer[]{blowerZone, blowerButtonType, pressStatus, blowerFanSpeed});
            mHvacServiceManager.setBlowerPressStatus(blowerZone, blowerButtonType, pressStatus, blowerFanSpeed);
            exitLog();
        }

        /**
         * @brief This interface is used to get Rear mode status.
         * @return int : status of rear mode.
         * @throws RemoteException : remote exception
         */
        @Override
        public int getRearModeStatus() throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get rear mode status");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_REAR_MODE_STATUS);
            return mHvacServiceManager.getRearModeStatus(HvacServiceInterfaceConstants
                .FeatureKind.REAR_MODE);
        }

        /**
         * @brief This interface is used to set Rear mode status.
         * @param rearModeButtonType : Rear mode button type.
         * @param pressStatus : value of press status.
         * @throws RemoteException : remote exception.
         */
        @Override
        public void setRearModePressStatus(int rearModeButtonType, int pressStatus) throws RemoteException {
            entryLog();
            log(Log.INFO, HvacServiceConstants.TAG,
                "set rear mode status type : " + rearModeButtonType + STATUS + pressStatus);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_REAR_MODE_STATUS,
                new Integer[]{rearModeButtonType, pressStatus});
            mHvacServiceManager.setRearModePressStatus(rearModeButtonType, pressStatus);
            exitLog();
        }

        /**
         * @brief This interface is used to get the temperature value.
         * @param tempZone : temperature zone.
         * @return TemperatureValue : temp value object
         * @throws RemoteException : remote exception.
         */
        @Override
        public TemperatureValue getTemperature(int tempZone) throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get temperature zone : " + tempZone);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_TEMPERATURE, tempZone);
            return mHvacServiceManager.getTemperature(tempZone);
        }

        /**
         * @brief This interface is used to set the temperature.
         * @param tempZone : temperature zone
         * @param tempButtonType : temperature button type
         * @param pressStatus : press status
         * @param tempValue : temperature value object
         * @throws RemoteException : remote exception.
         */
        @Override
        public void setTemperature(int tempZone, int tempButtonType, int pressStatus, TemperatureValue tempValue)
            throws RemoteException {
            entryLog();
            log(Log.INFO, HvacServiceConstants.TAG,
                "set temperature zone : " + tempZone + ",type : "
                    + tempButtonType + STATUS + pressStatus + ",temp value : " + tempValue);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_TEMPERATURE,
                new Integer[]{tempZone, tempButtonType, pressStatus,
                    tempValue.getRotationAngle(), tempValue.getFahrenheit()});
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_TEMPERATURE_CELSIUS_VALUE,
                String.valueOf(tempValue.getCelsius()));
            mHvacServiceManager.setTemperature(tempZone, tempButtonType, pressStatus, tempValue);
            exitLog();
        }

        /**
         * @brief This interface is used to get the Temperature unit.
         * @return int : temperature unit value.
         * @throws RemoteException : remote exception
         */
        @Override
        public int getTempUnit() throws RemoteException {
            entryLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get temperature unit");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_TEMPERATURE_UNIT);
            exitLog();
            return mHvacServiceManager.getTempUnit();
        }

        /**
         * @brief This interface is used to get the temperature working condition.
         * @param tempZone : temeprature zone
         * @return int : working condition status.
         * @throws RemoteException : remote exectpion.
         */
        @Override
        public int getTempWorkingCondition(int tempZone) throws RemoteException {
            entryLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get temperature working condition zone : " + tempZone);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_TEMPERATURE_WORKING, tempZone);
            exitLog();
            return mHvacServiceManager.getTempWorkingCondition(tempZone);
        }

        /**
         * @brief This interface is used to get the availability status for all hvac sub functions.
         * @return HvacSubfunction : hvac sub function object.
         */
        @Override
        public List<HvacSubfunction> getAvailabilityHVACSubfunction() throws RemoteException {
            return mHvacServiceManager.getHvacSubfunction();
        }

        /**
         * @brief This interface returns the rear lock status
         * @return int : rear lock status
         * @throws RemoteException : Remote Exception
         */
        @Override
        public int getRearLockStatus() throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get rear lock status");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_REAR_LOCK_STATUS);
            return mHvacServiceManager.getRearLockStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK);
        }

        /**
         * @brief This interface is used to set values of rear lock press status.
         * @param pressStatus : Value of the pressed status.
         * @throws RemoteException : Remote Exception
         */
        @Override
        public void setRearLockPressStatus(int pressStatus) throws RemoteException {
            entryLog();
            log(Log.WARN, HvacServiceConstants.TAG, "set rear lock status : " + pressStatus);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_REAR_LOCK_STATUS, pressStatus);
            mHvacServiceManager.setRearLockStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK, pressStatus);
            exitLog();
        }

        /**
         * @brief This interface returns the sync status.
         * @return int : Sync status
         * @throws RemoteException : Remote Exception
         */
        @Override
        public int getSyncStatus() throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get sync status");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_SYNC_STATUS);
            return mHvacServiceManager.getSyncStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC);
        }

        /**
         * @brief This interface is used to set values of sync press status.
         * @param syncZone : sync zone.
         * @param pressStatus : Value of the pressed status.
         * @throws RemoteException : Remote Exception
         */
        @Override
        public void setSyncPressStatus(int syncZone, int pressStatus) throws RemoteException {
            entryLog();
            log(Log.WARN, HvacServiceConstants.TAG, "set sync status status : " + pressStatus);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_SYNC_STATUS,
                new Integer[]{syncZone, pressStatus});
            mHvacServiceManager.setSyncPressStatus(syncZone, pressStatus);
            exitLog();
        }

        /**
         * @brief This interface returns the HVAC power status
         * @param hvacPowerZone :
         * @return int Hvac Power status
         * @throws RemoteException : Remote Exception
         */
        @Override
        public int getHvacPowerStatus(int hvacPowerZone) throws RemoteException {
            entryLog();
            exitLog();
            log(Log.INFO, HvacServiceConstants.TAG, "get power status zone : " + hvacPowerZone);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_POWER_STATUS, hvacPowerZone);
            return mHvacServiceManager.getHvacPowerStatus(hvacPowerZone);
        }

        /**
         * @brief This interface is used to set values of HVAC power status.
         * @param  hvacPowerZone : HVAC Power Zone.
         * @param pressStatus : Value of the pressed status.
         * @throws RemoteException : Remote Exception
         */
        @Override
        public void setHvacPowerPressStatus(int hvacPowerZone, int pressStatus) throws RemoteException {
            entryLog();
            log(Log.WARN, HvacServiceConstants.TAG,
                "set power status zone : " + hvacPowerZone + STATUS + pressStatus);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SET_POWER_STATUS,
                new Integer[]{hvacPowerZone, pressStatus});
            mHvacServiceManager.setHvacPowerPressStatus(hvacPowerZone, pressStatus);
            exitLog();
        }

        /**
         * @brief This interface is used to set values of Comfort screen availability.
         * @param  visibleStatus : Comfort screen availability.
         * @throws RemoteException : Remote Exception
         */
        @Override
        public void setComfortScreenAvailability(boolean visibleStatus) throws RemoteException {
            entryLog();
            mHvacServiceManager.setComfortScreenAvailability(visibleStatus);
            exitLog();
        }

        /**
         * @brief This interface is used to set values of Comfort screen availability.
         * @param  visibleStatus : Comfort screen availability.
         * @throws RemoteException : Remote Exception
         */
        @Override
        public void setRearScreenVisibility(boolean visibleStatus) throws RemoteException {
            entryLog();
            mHvacServiceManager.setRearScreenVisibility(visibleStatus);
            exitLog();
        }


        /**
         * @brief This interface is used to set values of Comfort screen availability.
         * @param  visibleStatus : Comfort screen availability.
         * @throws RemoteException : Remote Exception
         */
        @Override
        public void setClimateWidgetAvailability(boolean visibleStatus) throws RemoteException {
            entryLog();
            mHvacServiceManager.updateClimateWidgetVisibility(visibleStatus);
            exitLog();
        }

        /**
         * @brief This interface is used to set that the user is on which than
         * @param index : Value of the current index.
         * @param isRearAvailable : Is rear tab available.
         * @param isRearAvailable : Is seat tab available
         */
        @Override
        public void setUserCurrentPageIndex(int index, boolean isRearAvailable,
                                            boolean isSeatTabAvailable) throws RemoteException {
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_POPUP_CONDITIONS, "setUserCurrentPageIndex index "
                    + index + " isRearAvailable " + isRearAvailable + " isSeatTabAvailable"
                    + isSeatTabAvailable);
            ClimateCallProperty.getInstance().setUserCurrentIndex(index);
            ClimateCallProperty.getInstance().setRearTabAvailable(isRearAvailable);
            ClimateCallProperty.getInstance().setSeatTabAvailable(isSeatTabAvailable);
        }

        /**
         * @brief This get the driver side of the user.
         * @throws RemoteException : Remote Exception
         */
        @Override
        public int getDriverSide() throws RemoteException {
            entryLog();
            exitLog();
            return mHvacServiceManager.getDriverSide();
        }

        /**
         * @brief This get the driver side of the user.
         * @return int : driver side proxy value
         * @throws RemoteException : Remote Exception
         */
        @Override
        public int getTempDriverSide() throws RemoteException {
            entryLog();
            exitLog();
            return mHvacServiceManager.getTempDriverSide();
        }

        /**
         * @brief This interface is used to get the working condition.
         */
        @Override
        public void getWorkingCondition() throws RemoteException {
            mHvacServiceManager.getWorkingCondition();
        }

        /**
         * @brief This interface is used to get the working condition.
         */
        @Override
        public int getHvacAvailabilityComplete() throws RemoteException {
            return mHvacServiceManager.getHvacAvailabilityComplete();
        }

        /**
         * @brief Method to check the rear tab availability details.
         * @return List : list with all comfort functions availability status.
         */
        @Override
        public boolean getSeatAvailibilityStatus() throws RemoteException {
            return mHvacServiceManager.getSeatFeatureAvailable();
        }

        /**
         * @brief This interface is used to get the working condition.
         */
        @Override
        public int getVehicleModel() throws RemoteException {
            return ScreenConfig.getInstance().getVehicleModel();
        }

        /**
         * @brief This interface returns the rear blower status
         * @return int : rear blower status
         * @throws RemoteException : Remote Exception
         */
        @Override
        public int getAlternateRearBlowerStatus() throws RemoteException {
            log(Log.INFO, HvacServiceConstants.TAG, "get rear blower status");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_REAR_BLOWER_STATUS);
            return mHvacServiceManager.getAlternateRearBlowerStatus(HvacServiceInterfaceConstants
                .FeatureKind.ALTERNATE_REAR_BLOWER_STATUS);
        }

        /**
         * @brief This interface provides status of the CAN Architecture.
         * @return int : Value of the CAN Architecture.
         */
        @Override
        public int getCanArchitecture() throws RemoteException {
            entryLog();
            exitLog();
            return mHvacServiceManager.getCanArchitecture();
        }
    };

    /**
     * @brief Called by the system when the service is first created.
     *     Do not call this method directly.
     */
    @Override
    public void onCreate() {
        entryLog();
        super.onCreate();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mHvacServiceManager = HvacServiceManager.getInstance();
        int scrSize = ScreenResolution.getInstance(getApplicationContext()).getScreenSize();
        ScreenConfig.getInstance().setScreenSize(scrSize);
        exitLog();
    }

    /**
     * @param intent  : The Intent supplied to startService(Intent)
     * @param flags   : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *     service's
     * @brief This function is called when service starts.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        entryLog();
        exitLog();
        return Service.START_STICKY;
    }

    /**
     * @param intent : The Intent supplied to onBind
     * @return : IBinder object with AIDL object.
     * @brief onBind will bind the server with client and returns the binder object
     */
    @Override
    public IBinder onBind(Intent intent) {
        entryLog();
        exitLog();
        return mHvacServiceInterface;
    }
}
