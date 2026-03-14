/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasecuretimeservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.fcasecuretimeserviceinterface.IFcaSecureTimeService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import com.fca.uconnectservice.AppManagerConstants;

import java.util.Date;

/**
 * Created by Andriy Khulap on 04-JUL-2019
 */
public final class FcaSecureTimeService extends Service {

    private boolean mSamStatus;
    private boolean mSamStatusReceived;
    private Context mContext;

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
                    FcaSecureTimeServiceLog.LOG_ID_SAM_ONRECEIVE);

            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus = intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false);
                    mSamStatusReceived = true;

                    MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
                        mSamStatus ? FcaSecureTimeServiceLog.LOG_ID_SAM_ENABLED
                        : FcaSecureTimeServiceLog.LOG_ID_SAM_DISABLED);
                }
            }
        }
    };

    private void registerIntentReceiver() {
        this.registerReceiver(mSamStatusReceiver,
                            new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                            AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    private void requestSamStatus() {
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
                FcaSecureTimeServiceLog.LOG_ID_IN_REQUEST_SAM_STATUS);

        if (!mSamStatusReceived) {
            Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
            intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
            intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, mContext.getPackageName());
            this.sendBroadcast(intent);

            MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
                    FcaSecureTimeServiceLog.LOG_ID_SAM_REQUEST_SENT);
        }

    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatus) {
            MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
                    FcaSecureTimeServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);

            enforceCallingPermission(permission, message);
        }
    }

    private final IFcaSecureTimeService.Stub mBinder = new IFcaSecureTimeService.Stub() {

        /**
         * Get the current time in milliseconds.
         *
         * Provides a date and time that is not modifiable through customer facing interfaces. This class
         * provides constant time. The time is based on a time service and is sync'ed with the system time clock. If the
         * time service is not available the system time is used.
         *
         * @return the difference, measured in milliseconds, between the current time and midnight, January 1, 1970 UTC.
         *
         */
        @Override
        public long getTimeMilli() {

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_SECURETIME_READ_LOW",
                "getTimeMilli()");

            Date dt = new Date();
            long milli = dt.getTime();
            MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
                   FcaSecureTimeServiceLog.LOG_ID_GET_TIME_MILLI,
                   (int)(milli / 1000), (int)(milli % 1000));

            return milli;
        }
    };

    /**
     * onBind request handler.
     *
     * @param  intent intent that was used to bind to this service, as given to bindService()
     * @return        IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
               FcaSecureTimeServiceLog.LOG_ID_ON_BIND);

        requestSamStatus();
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
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
               FcaSecureTimeServiceLog.LOG_ID_ON_START_COMMAND,
               flags);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        super.onCreate();

        MLog.initialize(FcaSecureTimeServiceLog.FUNC_ID, FcaSecureTimeServiceLog.logMessageFormats);
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
               FcaSecureTimeServiceLog.LOG_ID_ON_CREATE);

        registerIntentReceiver();
        mContext = this;
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
               FcaSecureTimeServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaSecureTimeServiceLog.FUNC_ID);

        this.unregisterReceiver(mSamStatusReceiver);
        super.onDestroy();
    }
}
