/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmfota;

import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.ITbmFotaActualUpdateStsManager;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

/**
 * The implementation of ServiceConnection to TbmFotaService
 */
public final class TbmFotaServiceConnection implements ServiceConnection {

    private static TbmFotaServiceConnection sConnection;

    private TbmFotaServiceConnection(){}

    public static TbmFotaServiceConnection getInstance(){
        if (sConnection == null) {
            synchronized (TbmFotaServiceConnection.class) {
                sConnection = new TbmFotaServiceConnection();
            }
        }
        return sConnection;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        new TbmFotaManager().setService(ITbmFotaActualUpdateStsManager.Stub.asInterface(service));
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_FOTA_ON_CONNECTED);
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_FOTA_ON_DISCONNECTED);
    }

}
