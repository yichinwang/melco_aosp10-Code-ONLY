/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaappeventservice;

import android.annotation.NonNull;
import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.appservice.fcaappeventservice.adapters.InfotainmentStateServiceAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.utillib.connections.ServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnectionHandler;

public final class FcaAppEventService extends Service implements IServiceConnectionHandler {

    private final ServiceConnector mIsmSrvConnector = new ServiceConnector(this,
            FcaAppEventService.class.getSimpleName(), this, new ComponentName(
                    Const.ISM_PACKAGE,
                    Const.ISM_SERVICE));

    private final EventsActivationBroadcastReceiver mEventsActivationReceiver =
            new EventsActivationBroadcastReceiver();

    private boolean updateBinder(@NonNull String className, IBinder binder) {
        boolean result = false;
        if (Const.ISM_SERVICE.equals(className)) {
            if (binder == null){
                result = InfotainmentStateServiceAdapter.getInstance().terminateConnection();
            } else {
                IInfotainmentStateManagerService ismBinder =
                        IInfotainmentStateManagerService.Stub.asInterface(binder);
                result = InfotainmentStateServiceAdapter.getInstance()
                        .initializeConnection(ismBinder);
            }
        } else {
            // no actions should be taken is the provided className is unknown
        }

        return result;
    }

    @Override
    public boolean initManager(@NonNull ComponentName service, @NonNull IBinder binder) {
        final String className = service.getClassName();
        MLog.i(FcaAppEventServiceLog.FUNC_ID,
                FcaAppEventServiceLog.LOG_ID_INIT_MANAGER,
                className);
        return updateBinder(className, binder);
    }

    @Override
    public boolean uninitManager(@NonNull ComponentName service) {
        final String className = service.getClassName();
        MLog.i(FcaAppEventServiceLog.FUNC_ID,
                FcaAppEventServiceLog.LOG_ID_UNINIT_MANAGER,
                className);
        return updateBinder(className, null);
    }

    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaAppEventServiceLog.FUNC_ID,
                FcaAppEventServiceLog.LOG_ID_ON_BIND);
        // there is no available API to request over binder
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(FcaAppEventServiceLog.FUNC_ID,
                FcaAppEventServiceLog.LOG_ID_ON_START_COMMAND,
                flags);
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        MLog.initialize(FcaAppEventServiceLog.FUNC_ID,
                FcaAppEventServiceLog.logMessageFormats);
        MLog.i(FcaAppEventServiceLog.FUNC_ID,
                FcaAppEventServiceLog.LOG_ID_ON_CREATE);

        mIsmSrvConnector.connectToService();

        mEventsActivationReceiver.registerReceiver(this);

        super.onCreate();
    }

    @Override
    public void onDestroy() {
        MLog.i(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_ON_DESTROY);

        mEventsActivationReceiver.unregisterReceiver(this);

        mIsmSrvConnector.disconnectFromService();

        MLog.terminate(FcaAppEventServiceLog.FUNC_ID);
        super.onDestroy();
    }
}
