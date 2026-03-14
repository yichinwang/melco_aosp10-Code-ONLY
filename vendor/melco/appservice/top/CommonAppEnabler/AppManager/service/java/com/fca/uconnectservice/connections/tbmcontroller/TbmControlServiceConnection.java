/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmcontroller;

import com.fca.ahu.lib.tbmcontrollerlib.TBMController;
import com.fca.uconnectservice.connections.AppManagerLoader;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

/**
 * The implementation of ServiceConnection to TbmControlService
 */
public final class TbmControlServiceConnection implements ServiceConnection {

    private static TbmControlServiceConnection sConnection;

    private TbmControlServiceConnection(){}

    public static TbmControlServiceConnection getInstance(){
        if (sConnection == null) {
            synchronized (TbmControlServiceConnection.class) {
                sConnection = new TbmControlServiceConnection();
            }
        }
        return sConnection;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        if (service != null) {
            IFcaTbmControlService tbmControlService = IFcaTbmControlService.Stub.asInterface(service);
            TbmControllerManager manager = new TbmControllerManager();
            manager.setService(tbmControlService);
            manager.setController(new TBMController((IFcaTbmControlService) tbmControlService));
            AppManagerLoader.getInstance().launch();
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_TBM_ON_CONNECTED);
        } else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_TBM_ON_CONNECTED_NULLED_BINDER);
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        TbmControllerManager manager = new TbmControllerManager();
        manager.setService(null);
        manager.setController(null);
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_TBM_ON_DISCONNECTED);
    }
}
