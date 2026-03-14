/**
 * @file       EtService.java
 * @brief      EtService Base class. HMI apps can bind to
 *             this class with AIDL interfaces and make communication.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.lib.etserviceinterface.IEtServiceInterface;
import com.mitsubishielectric.ahu.lib.etserviceinterface.IEtServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief EtService Base class. HMI apps can bind to
 *        this class with AIDL interfaces and make communication.
 */
public class EtService extends Service {

    /**
     * Member variable to hold the instance on EtServiceManager.
     */
    private IEtServiceManager mEtServiceManager = null;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of EtService binder.
     */
    private final IEtServiceInterface.Stub mCallback = new IEtServiceInterface.Stub() {
        @Override
        public int getStatus(int kind) throws RemoteException {
            entryLog();
            int value = mEtServiceManager.getStatus(kind);
            exitLog();
            return value;
        }

        @Override
        public void subscribe(IEtServiceListener listener) throws RemoteException {
            entryLog();
            mEtServiceManager.subscribeEtServiceListener(listener);
            exitLog();
        }

        @Override
        public void unsubscribe(IEtServiceListener listener) throws RemoteException {
            entryLog();
            mEtServiceManager.unsubscribeEtServiceListener(listener);
            exitLog();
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
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ETSERVICE_ONCREATE,
                "EtService  onCreate");
        mEtServiceManager = EtServiceManager.getInstance();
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
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ETSERVICE_ONSTARTCOMMAND,
                "EtService  onStartCommand");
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
