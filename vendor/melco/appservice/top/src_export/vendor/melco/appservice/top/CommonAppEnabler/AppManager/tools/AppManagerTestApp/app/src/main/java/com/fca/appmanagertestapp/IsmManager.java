/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.appmanagertestapp;

import static android.content.Context.BIND_AUTO_CREATE;

import static com.fca.appmanagertestapp.MainActivity.TAG;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IShutDownTimerRequestListener;
import com.mitsubishielectric.ahu.efw.lib.common.Const;

import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

public class IsmManager {

    private static final String LOG_PREFIX = "IsmManager#";

    private IInfotainmentStateManagerService mService;

    private ServiceConnection mIsmConnection;

    private IShutDownTimerRequestListener mSdtrListener;

    public void subscribe(Context context) {
        try {
            if (mService != null) {
                Log.i(TAG, LOG_PREFIX + "subscribe: Already subscribed");
                return;
            }

            mSdtrListener = createListener();
            mIsmConnection = createConnection();

            Intent intent = new Intent();
            intent.setClassName(Const.ISM_PACKAGE, Const.ISM_SERVICE);
            try {
                boolean bound = context.bindService(intent, mIsmConnection, BIND_AUTO_CREATE);
                if (!bound) {
                    Log.w(TAG, LOG_PREFIX + "subscribe: Binding failed");
                }
            } catch (SecurityException ex) {
                Log.w(TAG, LOG_PREFIX + "subscribe: SecurityException: " + ex.getMessage());
            }
        } catch (NoClassDefFoundError ex) {
            Log.w(TAG, LOG_PREFIX + "subscribe: NoClassDefFoundError: " + ex.getMessage());
        }
    }

    public void unsubscribe(Context context) {
        if (mService == null) {
            Log.i(TAG, LOG_PREFIX + "unsubscribe: Not subscribed");
            return;
        }

        try {
            mService.unsubscribeShutDownTimerRequestStatus(mSdtrListener);
            mService = null;
        } catch (RemoteException ex) {
            Log.w(TAG, LOG_PREFIX + "unsubscribe: RemoteException: " + ex.getMessage());
            return;
        }

        context.unbindService(mIsmConnection);

        Log.i(TAG, LOG_PREFIX + "unsubscribe: Unsubscribed");
    }

    private IShutDownTimerRequestListener createListener() {
        return new IShutDownTimerRequestListener.Stub() {

            @Override
            public void onShutDownTimerRequestChanged(EShutDownTimerRequest update) {
                Log.i(TAG, LOG_PREFIX + "onShutDownTimerRequestChanged: " + update);
            }

        };
    }

    private ServiceConnection createConnection() {
        return new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                Log.i(TAG, LOG_PREFIX + "onServiceConnected");
                mService = IInfotainmentStateManagerService.Stub.
                        asInterface(service);
                try {
                    mService.subscribeShutDownTimerRequestStatus(mSdtrListener);
                } catch (RemoteException ex) {
                    Log.w(TAG, LOG_PREFIX + "onServiceConnected: RemoteException: " +
                            ex.getMessage());
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                Log.i(TAG, LOG_PREFIX + "onServiceDisonnected");
                mService = null;
            }

        };
    }

}
