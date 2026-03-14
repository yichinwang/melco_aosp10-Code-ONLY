/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice;

import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyServiceLog.EIKS;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyServiceLog.LogID;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.androidfwkeyhandler.AndroidFwKeySender;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.androidfwkeyhandler.InputManagerKeyInjector;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.eventreceiver.AndroidKeyEventNotificationListener;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.eventreceiver.IAndroidEventNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** ExternalInputKeyService. */
public class ExternalInputKeyService extends Service {
    private static final String TAG = "ExternalInputKeyService";
    private final IExternalInputKeyServiceImpl mImpl;
    private final InputManagerKeyInjector mInputManagerKeyInjector = new InputManagerKeyInjector();
    private final AndroidFwKeySender mAndroidFwKeySender =
            new AndroidFwKeySender(mInputManagerKeyInjector);

    private static AndroidKeyEventNotificationListener mAndroidKeyEventNotificationListener;

    private static List<Integer> mAllKeyList =
            new ArrayList<>(
                    Arrays.asList(
                            EKey.BROWSE_ENTER,
                            EKey.SCREEN_OFF,
                            EKey.TUNE_SCROLL,
                            EKey.SEEK_UP,
                            EKey.SEEK_DOWN,
                            EKey.PHONE_ANSWER,
                            EKey.PHONE_HANGUP,
                            EKey.MODE_ADVANCE,
                            EKey.VOICE_RECOGNITION,
                            EKey.PRESET,
                            EKey.RIGHT,
                            EKey.LEFT,
                            EKey.OK,
                            EKey.PHONE,
                            EKey.BACK,
                            EKey.POWER,
                            EKey.MUTE,
                            EKey.VOLUME,
                            EKey.STEERING_WHEEL_VOLUME_UP,
                            EKey.STEERING_WHEEL_VOLUME_DOWN,
                            EKey.STEERING_WHEEL_MUTE,
                            EKey.UP,
                            EKey.DOWN));

    private static List<Integer> mMonitorKeyList =
            new ArrayList<>(
                    Arrays.asList(
                            EKey.POWER,
                            EKey.MUTE,
                            EKey.VOLUME,
                            EKey.STEERING_WHEEL_VOLUME_UP,
                            EKey.STEERING_WHEEL_VOLUME_DOWN,
                            EKey.STEERING_WHEEL_MUTE,
                            EKey.UP,
                            EKey.DOWN));

    class ExternalInputKeyBroadcastReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            ExtSrvManager.setBinder(intent.getExtras().getBinder(Const.ESM_SERVICE));
            ExtSrvManager.getInstance().addService(Const.EXTERNAL_INPUT_KEY_SERVICE, mImpl);
        }
    };

    static class VehiclePowerServiceListener extends IVehiclePowerServiceListener.Stub {
        @Override
        public void onAppStart() {
            MLog.d(EIKS, LogID.VehiclePowerServiceListener_OnAppStart);
            try {
                VehiclePowerServiceManager.getInstance()
                        .startComplete(ExternalInputKeyService.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(
                        EIKS,
                        LogID.VehiclePowerServiceListener_ExceptionOnStartCompleteNotification);
            }
        }

        @Override
        public void onAppRestart() {
            MLog.d(EIKS, LogID.VehiclePowerServiceListener_OnAppRestart);
            try {
                VehiclePowerServiceManager.getInstance()
                        .restartCompleteEfw(ExternalInputKeyService.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(
                        EIKS,
                        LogID.VehiclePowerServiceListener_ExceptionOnRestartCompleteNotification);
            }
        }

        @Override
        public void onAppStop() {
            MLog.d(EIKS, LogID.VehiclePowerServiceListener_OnAppStop);
            try {
                VehiclePowerServiceManager.getInstance()
                        .stopCompleteEfw(ExternalInputKeyService.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(EIKS, LogID.VehiclePowerServiceListener_ExceptionOnStopCompleteNotification);
            }
        }

        @Override
        public void onAppResume() {
            MLog.d(EIKS, LogID.VehiclePowerServiceListener_OnAppResume);
            try {
                VehiclePowerServiceManager.getInstance()
                        .resumeCompleteEfw(ExternalInputKeyService.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(
                        EIKS,
                        LogID.VehiclePowerServiceListener_ExceptionOnResumeCompleteNotification);
            }
        }
    };

    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver =
            new ExternalInputKeyBroadcastReceiver();
    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new VehiclePowerServiceListener();

    public ExternalInputKeyService() {
        mImpl = new IExternalInputKeyServiceImpl(this, mAllKeyList, mMonitorKeyList);
    }

    ExternalInputKeyService(IExternalInputKeyServiceImpl impl) {
        mImpl = impl;
    }

    /** onCreate. */
    @Override
    public void onCreate() {
        MLog.initialize(EIKS, ExternalInputKeyServiceLog.logMessageFormats);

        super.onCreate();
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(
                mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);
        mImpl.initNativeResource();

        mAndroidKeyEventNotificationListener = new AndroidKeyEventNotificationListener(mImpl);

        mImpl.setAndroidFwKeySender(mAndroidFwKeySender);
        mImpl.initServiceClient();
        mImpl.subscribeAndroidFwKeyEvents();
        mImpl.subscribeSecondPartyAppKeyEvents();

        MLog.d(EIKS, LogID.ExternalInputKeyService_onCreate_Created);
    }

    /** onDestroy. */
    @Override
    public void onDestroy() {
        MLog.d(EIKS, LogID.ExternalInputKeyService_onDestroy_Destroyed);
        mImpl.terminateNativeResource();
        super.onDestroy();
    }

    /**
     * Bind process.
     *
     * @param intent Intent
     * @return IBind Interface
     */
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void registerService(IBinder esmBinder) {
        try {
            ExtSrvManager.setBinder(esmBinder);
            ExtSrvManager.getInstance().addService(Const.EXTERNAL_INPUT_KEY_SERVICE, mImpl);

            IBinder vpsBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
            VehiclePowerServiceManager.setBinder(vpsBinder);
            VehiclePowerServiceManager.getInstance()
                    .subscribeFWService(
                            mVehiclePowerServiceListener,
                            ExternalInputKeyService.class.getCanonicalName());
        } catch (RemoteException rex) {
            MLog.w(EIKS, LogID.ExternalInputKeyService_OnRegisterService_Exception);
        }
    }

    /**
     * On start
     *
     * @param intent Intent
     * @param flags Flags
     * @param startId StartId
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.d(EIKS, LogID.ExternalInputKeyService_onStartCommand);
        if (intent != null && intent.getExtras() != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            registerService(esmBinder);
        } else {
            ServiceConnection connection =
                    new ServiceConnection() {
                        public void onServiceConnected(ComponentName name, IBinder esmBinder) {
                            registerService(esmBinder);
                        }

                        public void onServiceDisconnected(ComponentName name) {}
                    };
            Intent esmIntent = new Intent();
            esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            bindService(esmIntent, connection, BIND_AUTO_CREATE);
        }
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    public static List<IAndroidEventNotificationListener> getAndroidEventNotificationListener() {
        return Collections.singletonList(mAndroidKeyEventNotificationListener);
    }
}
