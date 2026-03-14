/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.personalaccount;

import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import java.util.Objects;

/**
 * The implementation of ServiceConnection to PersonalAccount Service
 */
public final class PersonalAccountConnection implements ServiceConnection {

    private static PersonalAccountConnection sConnection;

    private PersonalAccountConnection(){}

    public static PersonalAccountConnection getInstance(){
        if (sConnection == null) {
            synchronized (PersonalAccountConnection.class) {
                sConnection = new PersonalAccountConnection();
            }
        }
        return sConnection;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        try {
            PersonalAccountManager manager = new PersonalAccountManager();
            manager.setService(IPersonalAccountServiceCallback.Stub.asInterface(
                    service));
            manager.registerCallBack();
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_PAS_ON_CONNECTED);
        } catch (final RemoteException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_PAS_ON_CONNECTED_REMOTE_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
    }

    @Override
    public void onServiceDisconnected(final ComponentName name) {
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_PAS_ON_DISCONNECTED);
        try {
            PersonalAccountManager manager = new PersonalAccountManager();
            manager.unregisterCallback();
            manager.setService(null);
        } catch (final RemoteException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_PAS_ON_DISCONNECTED_REMOTE_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
    }
}
