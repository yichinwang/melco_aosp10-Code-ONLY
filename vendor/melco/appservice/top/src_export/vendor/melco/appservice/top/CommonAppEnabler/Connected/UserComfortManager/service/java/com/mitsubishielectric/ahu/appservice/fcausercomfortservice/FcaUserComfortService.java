/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcausercomfortservice;

import com.fca.uconnect.managers.IUserComfortManager.LumbarInOutStatus;
import com.fca.uconnect.managers.IUserComfortManager.LumbarUpDownStatus;
import com.fca.uconnect.managers.IUserComfortManager.BolsterBackStatus;
import com.fca.uconnect.managers.IUserComfortManager.BolsterThighStatus;
import com.fca.uconnect.managers.IUserComfortManager.MassageControl;

import com.mitsubishielectric.ahu.appservice.fcausercomfortservice.FcaUserComfortServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFcaUserComfortService;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFCAIUserComfortCallback;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.ParcelCurrentMassageStatus;

import android.app.Service;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteCallbackList;

public final class FcaUserComfortService extends Service {

    private final RemoteCallbackList<IFCAIUserComfortCallback> mFcaUserComfortCallbacks
            = new RemoteCallbackList<>();

    private IFcaUserComfortService.Stub mBinder = new IFcaUserComfortService.Stub() {

        @Override
        public int getLumbarInOutRequestStatus(boolean isDriver) {
            MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                    FcaUserComfortServiceLog.LOG_ID_GET_LUMBAR_IN_OUT_REQUEST_STATUS,
                    isDriver ? 1 : 0);
            return LumbarInOutStatus.values()[0].ordinal();
        }

        @Override
        public int getLumbarUpDownRequestStatus(boolean isDriver) {
            MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                    FcaUserComfortServiceLog.LOG_ID_GET_LUMBAR_UP_DOWN_REQUEST_STATUS,
                    isDriver ? 1 : 0);
            return LumbarUpDownStatus.values()[0].ordinal();
        }

        @Override
        public int getBolsterBackRequestStatus(boolean isDriver) {
            MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                    FcaUserComfortServiceLog.LOG_ID_GET_BOLSTER_BACK_REQUEST_STATUS,
                    isDriver ? 1 : 0);
            return BolsterBackStatus.values()[0].ordinal();
        }

        @Override
        public int getBolsterThighRequestStatus(boolean isDriver) {
            MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                    FcaUserComfortServiceLog.LOG_ID_GET_BOLSTER_THIGH_REQUEST_STATUS,
                    isDriver ? 1 : 0);
            return BolsterThighStatus.values()[0].ordinal();
        }

        @Override
        public ParcelCurrentMassageStatus getMassageStatus(boolean isDriver, int massageControl) {
            MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                    FcaUserComfortServiceLog.LOG_ID_GET_MASSAGE_STATUS,
                    isDriver ? 1 : 0, massageControl);

            ParcelCurrentMassageStatus currentMassageStatus = new ParcelCurrentMassageStatus();
            MassageControl messageControl_in = null;

            try {
                // if invalid ordinal values has been passed, then utilize the default one
                messageControl_in = MassageControl.values()[massageControl];
            } catch (ArrayIndexOutOfBoundsException e) {
                MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                    FcaUserComfortServiceLog.LOG_ID_CURRENT_MASSAGE_STATUS_INVALID,
                    massageControl);
            }

            currentMassageStatus.setMassageControl(messageControl_in);

            return currentMassageStatus;
        }

        @Override
        public boolean registerUserComfortCallback(IFCAIUserComfortCallback callback) {
            MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                    FcaUserComfortServiceLog.LOG_ID_REGISTER_USER_COMFORT_CALLBACK);

            if (callback == null ) {
                return false;
            }

            return mFcaUserComfortCallbacks.register(callback);
        }

        @Override
        public boolean unregisterUserComfortCallback(IFCAIUserComfortCallback callback) {
            MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                    FcaUserComfortServiceLog.LOG_ID_UNREGISTER_USER_COMFORT_CALLBACK);

            if (callback == null ) {
                return false;
            }

            return mFcaUserComfortCallbacks.unregister(callback);
        }
    };

    @Override
    public IBinder onBind(Intent mIntent) {
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_ON_BIND);
        return mBinder;
    }

    @Override
    public int onStartCommand(Intent mIntent, int flags, int startId) {
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_ON_START_COMMAND,
                flags);
        super.onStartCommand(mIntent, flags, startId);
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        MLog.initialize(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.logMessageFormats);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_ON_CREATE);
        super.onCreate();
    }

    @Override
    public void onDestroy() {
        MLog.i(FcaUserComfortServiceLog.FUNC_ID, FcaUserComfortServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaUserComfortServiceLog.FUNC_ID);
        super.onDestroy();
    }

}
