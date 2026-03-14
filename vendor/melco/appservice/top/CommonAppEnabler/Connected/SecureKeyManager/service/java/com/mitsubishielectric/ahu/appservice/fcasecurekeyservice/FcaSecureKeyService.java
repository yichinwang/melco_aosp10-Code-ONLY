/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasecurekeyservice;

import android.annotation.NonNull;
import android.app.ActivityManager;
import android.app.ActivityManager.RunningAppProcessInfo;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import android.content.ServiceConnection;
import android.os.Build;
import android.os.IBinder;
import android.os.RemoteException;

import com.fca.uconnectservice.AppManagerConstants;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.ecucertaliasmgr.ECUCertAliasServiceManager;
import com.mitsubishielectric.ahu.appservice.fcasecurekeyserviceinterface.IFcaSecureKeyService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnectionHandler;

import java.util.List;

/**
 * Created by Dmytro Levytskyi on 25-NOV-2019
 */
public final class FcaSecureKeyService extends Service implements IServiceConnectionHandler {

    private Context mContext;
    private boolean mSamStatus;
    private boolean mSamStatusReceived;

    private final ESMServiceConnector mEsmConnectorEcuCertService = new ESMServiceConnector(this,
            FcaSecureKeyService.class.getSimpleName(), this,
            new ComponentName("", Const.ECUCERT_SERVICE));

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus = intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false);
                    mSamStatusReceived = true;
                    MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
                        mSamStatus ? FcaSecureKeyServiceLog.LOG_ID_SAM_ENABLED
                        : FcaSecureKeyServiceLog.LOG_ID_SAM_DISABLED);
                }
            }
        }
    };

    private void registerIntentReceiver() {
        this.registerReceiver(mSamStatusReceiver, new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    private void requestSamStatus() {
        if (!mSamStatusReceived) {
            if(mContext != null) {
                Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
                intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
                intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, mContext.getPackageName());
                this.sendBroadcast(intent);
            }
        }
    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatus) {
            enforceCallingPermission(permission, message);
        }
    }

    private final IFcaSecureKeyService.Stub mBinder = new IFcaSecureKeyService.Stub() {

        private String getCallingPackageName() {
            int callingUid = getCallingUid();
            String res = null;

            if(callingUid >= 10000) {
                res = mContext.getPackageManager().getNameForUid(callingUid);
            } else {
                int callingPid = getCallingPid();
                ActivityManager am = (ActivityManager)mContext.getSystemService(ACTIVITY_SERVICE);
                List<RunningAppProcessInfo> procInfos = am.getRunningAppProcesses();

                for (int i = 0; i < procInfos.size(); i++) {
                    if (procInfos.get(i).pid == callingPid) {
                        String procName = procInfos.get(i).processName;
                        if (procName != null) {
                            res = procName;
                        }
                        break;
                    }
                }
            }

            MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
                   FcaSecureKeyServiceLog.LOG_ID_GET_PROC_NAME,
                   res != null ? res : "null");

            return res;
        }

        @Override
        public String getUPDCKeyAlias() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_SECUREKEY_READ_HIGH",
                "getUPDCKeyAlias()");

            String procName, res = "";

            procName = getCallingPackageName();
            if (procName != null) {
                try {
                    if (mEsmConnectorEcuCertService.isConnectionValid()) {
                        res = ECUCertAliasServiceManager.getInstance().getKeyAlias(procName);
                    } else {
                        MLog.w(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.LOG_ID_CONNECTED_NULL);
                    }
                } catch (RemoteException e) {
                    MLog.e(FcaSecureKeyServiceLog.FUNC_ID,
                           FcaSecureKeyServiceLog.LOG_ID_GET_GET_KEY_REM_EX);
                }
            }

            MLog.i(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.LOG_ID_GET_UPDC_KEY_ALIAS, res);
            return res;
        }
    };

    private boolean updateBinder(@NonNull String className, IBinder binder) {
        boolean result = false;
        if (Const.ECUCERT_SERVICE.equals(className)) {
            if (binder == null) {
                MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
                       FcaSecureKeyServiceLog.LOG_ID_CONNECTED_NULL);
            } else {
                ECUCertAliasServiceManager.setBinder(binder);
            }
            result = true;
        }
        return result;
    }

    @Override
    public boolean initManager(@NonNull ComponentName service, @NonNull IBinder binder) {
        final String className = service.getClassName();
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
                FcaSecureKeyServiceLog.LOG_ID_INIT_MANAGER, className);
        return updateBinder(className, binder);
    }

    @Override
    public boolean uninitManager(@NonNull ComponentName service) {
        final String className = service.getClassName();
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
                FcaSecureKeyServiceLog.LOG_ID_UNINIT_MANAGER, className);
        return updateBinder(className, null);
    }

    /**
     * onBind request handler.
     *
     * @param  intent intent that was used to bind to this service, as given to bindService()
     * @return        IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
               FcaSecureKeyServiceLog.LOG_ID_ON_BIND);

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
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
               FcaSecureKeyServiceLog.LOG_ID_ON_START_COMMAND,
               flags);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.logMessageFormats);
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
               FcaSecureKeyServiceLog.LOG_ID_ON_CREATE);

        mContext = this;
        registerIntentReceiver();
        super.onCreate();
        mEsmConnectorEcuCertService.connectToService();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
               FcaSecureKeyServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaSecureKeyServiceLog.FUNC_ID);

        this.unregisterReceiver(mSamStatusReceiver);
        mEsmConnectorEcuCertService.disconnectFromService();
        super.onDestroy();
    }

}
