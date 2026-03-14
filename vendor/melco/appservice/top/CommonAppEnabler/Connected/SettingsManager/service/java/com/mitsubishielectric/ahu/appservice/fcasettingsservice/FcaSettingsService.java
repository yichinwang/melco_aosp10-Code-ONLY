/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasettingsservice;

import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface.IFcaSettingsService;
import com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface.IFcaISettingsManagerCallback;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Created by Maryna Chernysh on 27-APR-2021
 */
public final class FcaSettingsService extends Service {

    private final IFcaSettingsService.Stub mBinder =
            new IFcaSettingsService.Stub() {

        @Override
        public boolean getDriveModeTransitionPopups() {
            MLog.i(FcaSettingsServiceLog.FUNC_ID,
                    FcaSettingsServiceLog.LOG_ID_GET_DRIVE_MODE);
            return false;
        }

        @Override
        public void registerSettingsManagerCallback(IFcaISettingsManagerCallback callBack) {
            MLog.i(FcaSettingsServiceLog.FUNC_ID,
                    FcaSettingsServiceLog.LOG_ID_REG_CALLBACK);
        }

        @Override
        public void unregisterSettingsManagerCallback(IFcaISettingsManagerCallback callBack) {
            MLog.i(FcaSettingsServiceLog.FUNC_ID,
                    FcaSettingsServiceLog.LOG_ID_UNREG_CALLBACK);
        }
    };

    /**
     * onBind request handler.
     *
     * @param  intent intent that was used to bind to this service, as given to bindService()
     * @return        IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent mIntent) {
        MLog.i(FcaSettingsServiceLog.FUNC_ID,
               FcaSettingsServiceLog.LOG_ID_ON_BIND);
        return mBinder;
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return        value indicates what semantics the system should use for the service's
     *                current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent mIntent, int flags, int startId) {
        MLog.i(FcaSettingsServiceLog.FUNC_ID,
               FcaSettingsServiceLog.LOG_ID_ON_START_COMMAND,
               flags);

        super.onStartCommand(mIntent, flags, startId);
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaSettingsServiceLog.FUNC_ID,
                FcaSettingsServiceLog.logMessageFormats);
        MLog.i(FcaSettingsServiceLog.FUNC_ID,
               FcaSettingsServiceLog.LOG_ID_ON_CREATE);

        super.onCreate();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaSettingsServiceLog.FUNC_ID,
               FcaSettingsServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaSettingsServiceLog.FUNC_ID);

        super.onDestroy();
    }
}
