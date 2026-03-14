/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.fcacarservice;

import com.fca.uconnectservice.connections.AppManagerLoader;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.ILidDataProvider;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

/**
 * The implementation of ServiceConnection to ISM
 */
public final class FcaCarServiceConnection implements ServiceConnection {

    private static FcaCarServiceConnection sConnection;

    private FcaCarServiceConnection(){}

    public static FcaCarServiceConnection getInstance(){
        if (sConnection == null) {
            synchronized (FcaCarServiceConnection.class) {
                sConnection = new FcaCarServiceConnection();
            }
        }
        return sConnection;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        new FcaCarServiceManager().setFcaCarService(
                ILidDataProvider.Stub.asInterface(service));
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_FCS_ON_CONNECTED);
        AppManagerLoader.getInstance().launch();
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_FCS_ON_DISCONNECTED);
    }
}
