/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcalockoutservice;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.app.Service;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.RemoteCallbackList;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;

import com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface.IFcaLockoutService;
import com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface.IFcaLockoutCallback;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnectionHandler;
import com.fca.uconnectservice.AppManagerConstants;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.IExtSrvMngService;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IDdControlService;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Created by Maryna Chernysh on 27-NOV-2019
 */
public final class FcaLockoutService extends Service implements IServiceConnectionHandler {

    private boolean mSamStatus;
    private boolean mSamStatusReceived;
    private Context mContext;
    private final ESMServiceConnector mEsmConnectorDbControl = new ESMServiceConnector(this,
            FcaLockoutService.class.getSimpleName(), this,
            new ComponentName("", Const.DRIVER_DISTRACTION_CONTROL_SERVICE));

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_SAM_ONRECEIVE);
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus = intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false);
                    mSamStatusReceived = true;

                    MLog.i(FcaLockoutServiceLog.FUNC_ID,
                        mSamStatus ? FcaLockoutServiceLog.LOG_ID_SAM_ENABLED
                        : FcaLockoutServiceLog.LOG_ID_SAM_DISABLED);
                }
            }
        }
    };

    private void registerIntentReceiver() {
        this.registerReceiver(mSamStatusReceiver, new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    private void requestSamStatus() {
        MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_IN_REQUEST_SAM_STATUS);
        if (!mSamStatusReceived) {
            if (mContext != null) {
                Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
                intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
                intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, mContext.getPackageName());
                this.sendBroadcast(intent);
                MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_SAM_REQUEST_SENT);
            }
        }
    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatus) {
            MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);
            enforceCallingPermission(permission, message);
        }
    }

    private RemoteCallbackList<IFcaLockoutCallback> mIFcaLockoutCallbackList = new RemoteCallbackList<>();

    private IJudgmentListener mIJudgmentListener = new IJudgmentListener.Stub() {

        /**
         * Received notification about changing restriction state
         */
        @Override
        public void onStateChanged(EJudgmentType judgmentType, ERestrictionState state) {
            synchronized (FcaLockoutService.class) {
                MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_LOCKOUT_STATE_CHANGED);

                for (int i = mIFcaLockoutCallbackList.beginBroadcast() - 1; i >= 0; --i) {
                    try {
                        if (judgmentType == EJudgmentType.Type4) {
                            if (state == ERestrictionState.NOT_RESTRICTED) {
                                mIFcaLockoutCallbackList.getBroadcastItem(i).onLockoutStateChange(false);
                            } else {
                                mIFcaLockoutCallbackList.getBroadcastItem(i).onLockoutStateChange(true);
                            }
                        }
                    } catch (RemoteException e) {
                        MLog.w(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_REMOTE_EXCEPTION);
                    }
                }
                mIFcaLockoutCallbackList.finishBroadcast();
            }
        }
    };

    private final IFcaLockoutService.Stub mBinder = new IFcaLockoutService.Stub() {

        /**
         * Receive request to get the latest lockout state
         */
        @Override
        public boolean getLockoutState() {
            MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_GET_LOCKOUT_STATE);

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_LOCKOUT_READ_HIGH",
                "getLockoutState()");

            if (!mEsmConnectorDbControl.isConnectionValid()) {
                MLog.w(FcaLockoutServiceLog.FUNC_ID,
                        FcaLockoutServiceLog.LOG_ID_DB_CONTROL_IS_NOT_INITIALIZED);
                return false;
            }

            try {
                return (DdControlServiceManager.getInstance()
                        .getJudgmentState(EJudgmentType.Type4) == ERestrictionState.NOT_RESTRICTED) ? false : true;
            } catch (RemoteException e) {
                MLog.w(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_REMOTE_EXCEPTION);
                return false;
            }
        }

        /**
         * Receive request to register on lockout state changes notifications
         */
        @Override
        public void registerLockoutListener(IFcaLockoutCallback callBack) {
            MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_REGISTER_LOCKOUT_LISTENER);

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_LOCKOUT_READ_HIGH",
                "registerLockoutListener()");

            if (mEsmConnectorDbControl.isConnectionValid()) {
                mIFcaLockoutCallbackList.register(callBack);
            }
        }

        /**
         * Receive request to unregister from lockout state changes notifications
         */
        @Override
        public void unregisterLockoutListener(IFcaLockoutCallback callBack) {
            MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_UNREGISTER_LOCKOUT_LISTENER);

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_LOCKOUT_READ_HIGH",
                "unregisterLockoutListener()");

            mIFcaLockoutCallbackList.unregister(callBack);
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
        MLog.i(FcaLockoutServiceLog.FUNC_ID,
               FcaLockoutServiceLog.LOG_ID_ON_BIND);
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
        MLog.i(FcaLockoutServiceLog.FUNC_ID,
               FcaLockoutServiceLog.LOG_ID_ON_START_COMMAND,
               flags);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    private boolean updateBinder(@NonNull String className, IBinder binder) {
        if (Const.DRIVER_DISTRACTION_CONTROL_SERVICE.equals(className)) {
            boolean result = true;
            if (binder == null) {
                return result;
            }
            try {
                DdControlServiceManager.setBinder(binder);
                DdControlServiceManager.getInstance().subscribe(EJudgmentType.Type4,
                        mIJudgmentListener);
            } catch (IllegalStateException e) {
                MLog.e(FcaLockoutServiceLog.FUNC_ID,
                        FcaLockoutServiceLog.LOG_ID_ESM_GET_SERVICE_FAIL);
                result = false;
            } catch (RemoteException e) {
                MLog.e(FcaLockoutServiceLog.FUNC_ID,
                        FcaLockoutServiceLog.LOG_ID_ON_REMOTE_EXCEPTION);
                result = false;
            }
            return result;
        } else {
            MLog.w(FcaLockoutServiceLog.FUNC_ID,
                    FcaLockoutServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME,
                    className);
        }
        return false;
    }

    @Override
    public boolean initManager(@NonNull ComponentName service, @NonNull IBinder binder) {
        final String className = service.getClassName();
        MLog.i(FcaLockoutServiceLog.FUNC_ID,
               FcaLockoutServiceLog.LOG_ID_INIT_MANAGER, className);
        return updateBinder(className, binder);
    }

    @Override
    public boolean uninitManager(@NonNull ComponentName service) {
        final String className = service.getClassName();
        MLog.i(FcaLockoutServiceLog.FUNC_ID,
               FcaLockoutServiceLog.LOG_ID_UNINIT_MANAGER, className);
        return updateBinder(className, null);
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.logMessageFormats);
        MLog.i(FcaLockoutServiceLog.FUNC_ID,
               FcaLockoutServiceLog.LOG_ID_ON_CREATE);

        mEsmConnectorDbControl.connectToService();
        mContext = this;
        super.onCreate();
        registerIntentReceiver();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaLockoutServiceLog.FUNC_ID,
               FcaLockoutServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaLockoutServiceLog.FUNC_ID);

        if (mEsmConnectorDbControl.isConnectionValid()) {
            try {
                DdControlServiceManager.getInstance().unsubscribe(EJudgmentType.Type4, mIJudgmentListener);
            } catch (RemoteException e) {
                MLog.w(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_REMOTE_EXCEPTION);
            }
        } else {
            MLog.w(FcaLockoutServiceLog.FUNC_ID,
                    FcaLockoutServiceLog.LOG_ID_DB_CONTROL_IS_NOT_INITIALIZED);
        }

        mEsmConnectorDbControl.disconnectFromService();
        this.unregisterReceiver(mSamStatusReceiver);
        super.onDestroy();
    }
}
