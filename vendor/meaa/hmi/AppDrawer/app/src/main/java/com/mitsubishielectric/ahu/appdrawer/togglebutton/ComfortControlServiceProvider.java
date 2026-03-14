/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.togglebutton;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlInterfaceConstant;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;

import java.util.Locale;

/**
 * Created by artur.menchenko@globallogic.com on 25/03/21.
 */
public class ComfortControlServiceProvider {
    private static final String TAG = ComfortControlServiceProvider.class.getSimpleName();

    private final ServiceConnection mComfortSeatServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(final ComponentName name, final IBinder binder) {
            String logString = String.format(Locale.US,
                    "onServiceConnected(%s, %s)", name, binder);
            GLog.d(TAG, logString);
            IComfortSeatServiceInterface mInterface =
                    IComfortSeatServiceInterface.Stub.asInterface(binder);
            mCallback.onReady(mInterface);
        }

        @Override
        public void onServiceDisconnected(final ComponentName name) {
            String logString = String.format(Locale.US, "onServiceDisconnected(%s,)", name);
            GLog.d(TAG, logString);
        }
    };

    private Callback mCallback;
    private Context mContext;

    public ComfortControlServiceProvider(Context c, Callback callback) {
        GLog.d(TAG, "ComfortControlServiceProvider()");
        mCallback = callback;
        mContext = c;

        Intent comfortSeatServiceIntent = new Intent();
        comfortSeatServiceIntent.setPackage(ControlInterfaceConstant.SeatServiceInfo.PACKAGE_NAME);
        comfortSeatServiceIntent.setClassName(
                ControlInterfaceConstant.SeatServiceInfo.PACKAGE_NAME,
                ControlInterfaceConstant.SeatServiceInfo.CLASS_NAME);
        comfortSeatServiceIntent.putExtra(ControlInterfaceConstant.Binder.TYPE,
                ControlInterfaceConstant.Type.CONTROL_API);

        if (c.bindService(comfortSeatServiceIntent, mComfortSeatServiceConnection,
                Context.BIND_AUTO_CREATE)) {
            GLog.d(TAG, "Climate seat Service Binding SUCCESS");
        } else {
            GLog.d(TAG, "Climate seat Service Binding FAILED");
        }
    }

    public void destroy() {
        GLog.d(TAG, "destroy()");
        try {
            if (mContext != null) {
                mContext.unbindService(mComfortSeatServiceConnection);
            }
        } catch (RuntimeException ignored) {
            GLog.d(TAG, "unbindService() failed");
        }
        mContext = null;
        mCallback = null;
    }

    interface Callback {
        void onReady(IComfortSeatServiceInterface comfortSeatServiceInterface);
    }
}
