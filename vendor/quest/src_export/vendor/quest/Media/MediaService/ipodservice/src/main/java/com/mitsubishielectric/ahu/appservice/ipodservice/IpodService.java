/**
 * @file        IpodService.java
 * @brief       Ipod Service Base class. Media Service apps can bind to
 *              this class with AIDL interfaces and make communication.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Ipod Service Base class. MediaService apps can bind to
 *        this class with AIDL interfaces and make communication.
 */
public class IpodService extends Service {

    /**
     * Member variable for keeping the instance of IpodServiceInterface.
     */
    private IpodServiceInterface mIpodServiceInterface;

    /**
     * @brief Called by the system when the service is first created.
     *        Do not call this method directly.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.entryLog();
        mIpodServiceInterface = new IpodServiceInterface();
        mIpodServiceInterface.registerIpodIapService(getApplicationContext());
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when service starts.
     * @param intent : The Intent supplied to startService(Intent)
     * @param flags : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *               service's
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief onBind will bind the server with client and returns the binder object
     * @param intent : The Intent supplied to obBind
     * @return IBinder : IBinder object with AIDL object.
     */
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new IpodServiceCallBack();
    }

    /**
     * @brief This method will invoked when the service is being stopped or killed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        TraceLog.exitLog();
        mIpodServiceInterface.unregisterIpodIapService();
    }
}