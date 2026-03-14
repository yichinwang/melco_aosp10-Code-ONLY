/**
 * @file VsmService.java
 * @brief VsmService Base class. HMI apps can bind to
 *     this class with AIDL interfaces and make communication.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Susmita Nayak
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.List;

public class VsmService extends Service {

    /**
     * Member variable to hold the instance on VsmServiceManager.
     */
    private VsmServiceManager mVsmServiceManager = null;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of VsmService binder.
     */
    private final IVsmServiceInterface.Stub mCallback = new IVsmServiceInterface.Stub() {

        @Override
        public int getStatus(int kind) throws RemoteException {
            entryLog();
            int value = mVsmServiceManager.getStatus(kind);
            exitLog();
            return value;
        }

        @Override
        public void setStatus(int kind, int value) throws RemoteException {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_STATUS_KIND_VSMSERVICE, kind);
            mVsmServiceManager.setStatus(kind, value);
            exitLog();
        }

        @Override
        public void subscribe(IVsmServiceListener listener) throws RemoteException {
            entryLog();
            mVsmServiceManager.subscribeServiceListner(listener);
            exitLog();
        }

        @Override
        public void unsubscribe(IVsmServiceListener listener) throws RemoteException {
            entryLog();
            mVsmServiceManager.unsubscribeServiceListner(listener);
            exitLog();
        }

        @Override
        public void subscribeVsmServiceListener(int propertyKind, IVsmServiceListener vsmServiceListener) {
            entryLog();
            mVsmServiceManager.subscribeVsmServiceListener(propertyKind, vsmServiceListener);
            exitLog();
        }

        @Override
        public void unsubscribeVsmServiceListener(int propertyKind, IVsmServiceListener vsmServiceListener) {
            entryLog();
            mVsmServiceManager.unsubscribeVsmServiceListener(propertyKind, vsmServiceListener);
            exitLog();
        }

        @Override
        public List<SettingsListItem> getAvailableSettings(int propertyKind) throws RemoteException {
            return mVsmServiceManager.getSettingList(propertyKind);
        }

        @Override
        public boolean getEpbAvailability() throws RemoteException {
            return mVsmServiceManager.getEpbAvailability();
        }

        @Override
        public void setMaintenanceMode(int status) throws RemoteException {
            mVsmServiceManager.setMaintenanceMode(status);
        }

        @Override
        public boolean getCameraTabAvailability() throws RemoteException {
            entryLog();
            exitLog();
            return mVsmServiceManager.getCameraTabAvailabilityStatus();
        }

        @Override
        public int getKeySensePinNumber() throws RemoteException {
            return mVsmServiceManager.getKeySensePinNumber();
        }

        @Override
        public int getKeySenseStatus() throws RemoteException {
            return mVsmServiceManager.getKeySenseStatus();
        }

        @Override
        public void startTimer() throws RemoteException {
            mVsmServiceManager.startTimer();
        }

        @Override
        public int getTimerRunningStatus() throws RemoteException {
            return mVsmServiceManager.getTimerRunningStatus();
        }

        @Override
        public int comparePIN(int inputPiN) throws RemoteException {
            return mVsmServiceManager.comparePiN(inputPiN);
        }

    };

    /**
     * @brief Called by the system when the service is first created.
     *          Do not call this method directly.
     */
    @Override
    public void onCreate() {
        entryLog();
        super.onCreate();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VSMSERVICE_ONCREATE);
        mVsmServiceManager = VsmServiceManager.getInstance();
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
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ONSTARTCOMMAND_VSM);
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
