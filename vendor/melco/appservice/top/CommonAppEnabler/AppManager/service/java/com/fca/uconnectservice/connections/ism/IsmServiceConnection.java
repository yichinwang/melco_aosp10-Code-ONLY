/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.ism;

import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

/**
 * The implementation of ServiceConnection to ISM
 */
public final class IsmServiceConnection implements ServiceConnection {

    private static IsmServiceConnection sConnection;

    private IsmServiceConnection(){}

    public static IsmServiceConnection getInstance(){
        if (sConnection == null) {
            synchronized (IsmServiceConnection.class) {
                sConnection = new IsmServiceConnection();
            }
        }
        return sConnection;
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        if (iBinder == null) {
            MLog.e(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_ISM_ON_CONNECTED_BINDER_NULL);
            return;
        }
        IInfotainmentStateManagerService service =
                IInfotainmentStateManagerService.Stub.asInterface(iBinder);
        InfortaimentStateManager ism = new InfortaimentStateManager();
        ism.setService(service);
        ism.subscribeECallStatus();
        ism.subscribeSystemStatusChange();
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_ISM_CONNECTED);

    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_ISM_DISCONNECTED);
        InfortaimentStateManager ism = new InfortaimentStateManager();
        ism.unsubscribeECallStatus();
        ism.unsubscribeSystemStatusChange();
        ism.setService(null);
    }
}
