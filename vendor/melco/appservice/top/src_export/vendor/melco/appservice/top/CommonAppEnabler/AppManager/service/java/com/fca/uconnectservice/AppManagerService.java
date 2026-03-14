/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.content.Context;

import com.fca.uconnectservice.appmanagerinstaller.installer.InstallerApi;
import com.fca.uconnectservice.connections.AppManagerConnector;
import com.fca.uconnectservice.connections.AppManagerLoader;
import com.fca.uconnectservice.log.AppManagerDrmLog;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.receiver.AppManagerReceiverManager;
import com.fca.uconnectservice.rtn.RtnExecutor;
import com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverApi;
import com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public final class AppManagerService extends Service {

    static private Context sContext;

    public static Context getContext(){
        return sContext;
    }

    /**
     * onBind request handler.
     *
     * @param intent intent that was used to bind to this service, as given to bindService()
     * @return IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(AppManagerServiceLog.FUNC_ID,
            AppManagerServiceLog.LOG_ID_AMS_ON_BIND);
        String intentAction = intent.getAction();
        if (intentAction != null) {
            if (intentAction.equals(AppManagerConstants.ACTION_MANIFEST_RECEIVER_DECLARATION)) {
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_AMS_BOUND_TO_MRD);
                return new ManifestReceiverManagerImpl().getBinder();
            } else if (intentAction.equals(AppManagerConstants.RESTORE_STATUS_ACTION)) {
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_AMS_BOUND_TO_RESTORE_STATUS);
                return new RestoreStatusImpl().getBinder();
            }
        }
        return new SecondAppStsManagerImpl().getBinder();
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return value indicates what semantics the system should use for the service's
     * current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(AppManagerServiceLog.FUNC_ID,
            AppManagerServiceLog.LOG_ID_AMS_ON_START_COMMAND,
            flags);
        super.onStartCommand(intent, flags, startId);
        if (AppManagerSAM.getInstance().getSamState()){
            setDebugMode();
        } else {
            setSecureMode();
        }
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.logMessageFormats);
        MLog.initialize(AppManagerInstallerLog.FUNC_ID, AppManagerInstallerLog.logMessageFormats);
        MLog.initialize(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.logMessageFormats);
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AMS_ON_CREATE);
        sContext = this;
        AppManagerLoader.getInstance().init();
        AppManagerSAM.getInstance().init(this);
        super.onCreate();
    }

    public synchronized void setDebugMode() {
        new AppManagerReceiverManager().setDebugMode(sContext);
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AMS_SET_DEBUG_MODE);
    }

    public synchronized void setSecureMode() {
        new AppManagerReceiverManager().setSecureMode(sContext);
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AMS_SET_SECURE_MODE);
    }

    public synchronized void resetMode() {
        new AppManagerReceiverManager().resetMode(sContext);
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AMS_RESET_MODE);
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(AppManagerServiceLog.FUNC_ID,
            AppManagerServiceLog.LOG_ID_AMS_ON_DESTROY);

        resetMode();
        AppManagerLoader.getInstance().terminate();
        AppManagerConnector connector = AppManagerConnector.getInstance();
        connector.unregisterTbmCallbacks();
        connector.unregisterTbmFotaCallback();
        RtnExecutor.getInstance().terminate();

        MLog.terminate(AppManagerServiceLog.FUNC_ID);
        MLog.terminate(AppManagerInstallerLog.FUNC_ID);
        MLog.terminate(AppManagerDrmLog.FUNC_ID);
        super.onDestroy();
    }
}
