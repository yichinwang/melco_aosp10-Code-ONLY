/**
 * @file       ComfortSeatService.java
 * @brief      ComfortSeatService Base class. HMI apps can bind to
 *             this class with AIDL interfaces and make communication.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Service;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vehicleservice.ComfortShortCutUpdateReceiver;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimatePopUpController;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler.ControlInterfaceProvider;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortFeature;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortControlInterface;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;

import java.util.List;

public class ComfortSeatService extends Service {

    /**
     * Member variable to hold the instance of Comfort Seat Service binder.
     */
    IComfortSeatServiceInterface.Stub mComfortSeatServiceInterface = new IComfortSeatServiceInterface.Stub() {

        /**
         * @brief  This interface subscribe the listener of IComfortSeatServiceListener.
         * @param  listener : Instance of IComfortSeatServiceListener.
         */
        @Override
        public void subscribe(IComfortSeatServiceListener listener) throws RemoteException {
            entryLog();
            mComfortSeatServiceManager.subscribeComfortSeatListener(listener);
            exitLog();
        }

        /**
         * @brief  This interface unsubscribe the listener of IComfortSeatServiceListener.
         * @param  listener : Instance of IComfortSeatServiceListener.
         */
        @Override
        public void unsubscribe(IComfortSeatServiceListener listener) throws RemoteException {
            entryLog();
            mComfortSeatServiceManager.unsubscribeComfortSeatListener(listener);
            exitLog();
        }

        /**
         * @brief This interface subscribe the listener of IComfortSeatServiceListener for specific property.
         * @param propertyKind : specific property id.
         * @param listener : Instance of IComfortSeatServiceListener.
         */
        @Override
        public void subscribeComfortSeatServiceListener(int propertyKind,
                                                 IComfortSeatServiceListener listener) throws RemoteException {
            entryLog();
            mComfortSeatServiceManager.subscribeComfortSeatPropertyListener(propertyKind, listener);
            exitLog();
        }

        /**
         * @brief This interface unsubscribe the listener of IComfortSeatServiceListener  for specific property.
         * @param propertyKind : specific property id.
         * @param listener : Instance of IComfortSeatServiceListener.
         */
        @Override
        public void unsubscribeComfortSeatServiceListener(int propertyKind,
                                                   IComfortSeatServiceListener listener) throws RemoteException {
            entryLog();
            mComfortSeatServiceManager.unsubscribeComfortSeatPropertyListener(propertyKind, listener);
            exitLog();
        }

        /**
         * @brief This interface is used to get Heated seat Status.
         * @param seatZone : seat zone.
         * @return int : heated seat status.
         */
        @Override
        public int getHeatedSeatStatus(int seatZone) throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getHeatedSeatStatus(seatZone);
        }

        /**
         * @brief This interface is used to set the heated seat status.
         * @param seatZone : seat zone.
         * @param heatedSeatStatus : heated seat status.
         */
        @Override
        public void setHeatedSeatStatus(int seatZone, int heatedSeatStatus) throws RemoteException {
            entryLog();
            mComfortSeatServiceManager.setHeatedSeatStatus(seatZone, heatedSeatStatus, true);
            exitLog();
        }

        /**
         * @brief This interface is used to get the Heated seat error status.
         * @param seatZone : seat zone.
         * @return int : error status.
         */
        @Override
        public int getHeatedSeatErrorStatus(int seatZone) throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getHeatedSeatErrorStatus(seatZone);
        }

        /**
         * @brief This interface is used to get the heated seat working status.
         * @return boolean : heated seat working status.
         */
        @Override
        public boolean getHeatedSeatWorkingCondition() throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getHeatedSeatWorkingCondition();
        }

        /**
         * @brief This interface is used to get Vented seat Status.
         * @param seatZone : seat zone.
         * @return int : vented seat status.
         */
        @Override
        public int getVentedSeatStatus(int seatZone) throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getVentedSeatStatus(seatZone);
        }

        /**
         * @brief This interface is used to set the vented seat status.
         * @param seatZone : seat zone.
         * @param ventedSeatStatus : vented seat status.
         */
        @Override
        public void setVentedSeatStatus(int seatZone, int ventedSeatStatus) throws RemoteException {
            entryLog();
            mComfortSeatServiceManager.setVentedSeatStatus(seatZone, ventedSeatStatus, true);
            exitLog();
        }

        /**
         * @brief This interface is used to get the Vented seat error status.
         * @param seatZone : seat zone.
         * @return int : error status.
         */
        @Override
        public int getVentedSeatErrorStatus(int seatZone) throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getVentedSeatErrorStatus(seatZone);
        }

        /**
         * @brief This interface is used to get the vented seat working status.
         * @return boolean : vented seat working status.
         */
        @Override
        public boolean getVentedSeatWorkingCondition() throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getVentedSeatWorkingCondition();
        }

        /**
         * @brief This interface is used to get Heated Steering wheel Status.
         * @return int : heated steering wheel status.
         */
        @Override
        public int getHeatedSteeringStatus() throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getHeatedSteeringStatus();
        }

        /**
         * @brief This interface is used to set the heated steering wheel status.
         * @param heatedSteeringStatus : heated steering status.
         */
        @Override
        public void setHeatedSteeringStatus(int heatedSteeringStatus) throws RemoteException {
            entryLog();
            mComfortSeatServiceManager.setHeatedSteeringStatus(heatedSteeringStatus, true);
            exitLog();
        }

        /**
         * @brief This interface is used to get the Heated steering wheel error status.
         * @return int : error status.
         */
        @Override
        public int getHeatedSteeringErrorStatus() throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getHeatedSteeringErrorStatus();
        }

        /**
         * @brief This interface is used to get the Heated steering wheel working status.
         * @return boolean : heated steering wheel working status.
         */
        @Override
        public boolean getHeatedSteeringWorkingCondition() throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getHeatedSteeringWorkingCondition();
        }

        /**
         * @brief This interface is used to get the driver side proxi.
         * @return int : driver side proxi status.
         */
        @Override
        public int getDriverSide() throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getSeatDriverSide();
        }

        /**
         * @brief This interface is used to get the driver side proxi.
         * @return int : driver side proxi status.
         */
        @Override
        public int getTempDriverSide() throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getTempDriverSide();
        }


        /**
         * @brief This interface is used to get the heated seat level.
         * @return int : heated seat level.
         */
        @Override
        public int getHeatedSeatLevels(int seatPosition) throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getHeatedSeatLevel(seatPosition);
        }

        /**
         * @brief This interface is used to get the vented seat level.
         * @return int : vented seat level.
         */
        @Override
        public int getVentedSeatLevels(int seatPosition) throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getVentedSeatLevel(seatPosition);
        }

        /**
         * @brief This interface is used to get the heated steering wheel level.
         * @return int : heated steering wheel level.
         */
        @Override
        public int getHeatedSteeringWheelLevels() throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getHeatedSteeringWheelLevel();
        }

        /**
         * @brief This interface is used to get the vehicle model.
         * @return int : vehicle model.
         */
        @Override
        public int getVehicleModel() throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getVehicleModel();
        }

        /**
         * @brief  This interface provides status of the CAN Architecture.
         * @return int : Value of the CAN Architecture.
         */
        @Override
        public int getCanArchitecture() throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getCanArchitecture();
        }

        /**
         * @brief  This interface to save the shortcut.
         * @param  comfortId : comfort Id of item.
         * @param  widgetId : widget Id of shortCut
         */
        @Override
        public void saveComfortShortCut(int comfortId, int widgetId) throws RemoteException {
            entryLog();
            mComfortSeatServiceManager.saveComfortShortCut(comfortId, widgetId);
            exitLog();
        }

        /**
         * @brief This interface to get the shortcut list.
         */
        @Override
        public List<ComfortShortcutOption> getComfortShortcutList() throws RemoteException {
            entryLog();
            exitLog();
            return mComfortSeatServiceManager.getComfortShortcutList();
        }

        /**
         * @brief Method to get driver distraction status
         */
        @Override
        public boolean getDriverDistractionStatus() {
            return mComfortSeatServiceManager.getDriverDistractionStatus();
        }



        /**
         * @brief This interface to get the control interface.
         */
        @Override
        public IComfortControlInterface getComfortControlInterfcae() throws RemoteException {
            return ControlInterfaceProvider.getInstance().getInterface();
        }

        /**
         * @brief This interface is used to get the availability status for all comfort features.
         * @return ComfortFeature : ComfortFeature object.
         */
        @Override
        public List<ComfortFeature> getComfortFeaturesAvailability() throws RemoteException {
            return mComfortSeatServiceManager.getComfortFeatureAvailability();
        }

        /**
         * @brief This interface is used to get the comfort seat feature values.
         * @return int : comfort seat feature values.
         */
        @Override
        public int[] getComfortSeatFeatureValues() throws RemoteException {
            return mComfortSeatServiceManager.getComfortSeatFeatureValues();
        }

        /**
         * @brief This interface is used to get the comfort seat feature values.
         * @return int : comfort seat feature values.
         */
        @Override
        public void setWidgetVisibility(boolean comfortVisibility) throws RemoteException {
            mComfortSeatServiceManager.updateWidgetVisibility(comfortVisibility);
        }

        /**
         * @brief This interface is used to set the current screen
         */
        @Override
        public void setShortcutScreenVisible(boolean screenVisible) throws RemoteException {
            mComfortSeatServiceManager.setShortcutScreenVisible(screenVisible);
        }
    };

    /**
     * Member variable to hold the instance on ComfortSeatServiceMansger.
     */
    private ComfortSeatServiceManager mComfortSeatServiceManager = null;

    /**
     * Member variable to hold the instance on ControlShortCutProvider.
     */
    private ComfortShortCutUpdateReceiver mComfortShortCutUpdateReceiver;

    /**
     * @brief Called by the system when the service is first created.
     *          Do not call this method directly.
     */
    @Override
    public void onCreate() {
        entryLog();
        super.onCreate();
        mComfortSeatServiceManager = ComfortSeatServiceManager.getInstance();
        registerComfortShortcutReceiver();
        int scrSize = ScreenResolution.getInstance(getApplicationContext()).getScreenSize();
        ScreenConfig.getInstance().setScreenSize(scrSize);
        exitLog();
    }

    /**
     * @brief Method to register the Shortcut update handling receiver
     */
    private void registerComfortShortcutReceiver() {
        mComfortShortCutUpdateReceiver = new ComfortShortCutUpdateReceiver();
        IntentFilter intentFilter = new IntentFilter(ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE);
        registerReceiver(mComfortShortCutUpdateReceiver, intentFilter);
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
        ClimatePopUpController.getInstance().notifyComfortAvailabilityComplete();
        exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief onBind will bind the server with client and returns the binder object
     * @param intent : The Intent supplied to onBind
     * @return : IBinder object with AIDL object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        entryLog();
        exitLog();
        return mComfortSeatServiceInterface;
    }

    /**
     * @brief Method called on onDestroy of Service.
     */
    @Override
    public void onDestroy() {
        entryLog();
        super.onDestroy();
        unregisterReceiver(mComfortShortCutUpdateReceiver);
        exitLog();

    }
}
