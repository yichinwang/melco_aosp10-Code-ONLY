/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.car.developeroptions.development;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.sam.ISecurityNotificationCallback;
import com.mitsubishielectric.ahu.efw.lib.sam.SecurityNotificationReceiver;

import static android.content.Context.BIND_AUTO_CREATE;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.SAM_SERVICE;


public final class VendorUtils {
    private static final String TAG = "VendorUtils";

    private final boolean mIsUserBuild;

    private Context mContext;
    private SecurityNotificationListener mSecurityNotificationListener;

    private SecurityNotificationReceiver mSam = null;
    private static boolean mSamStarted = false;

    final class SecurityNotificationListener extends ISecurityNotificationCallback.Stub {

        private boolean mEnabled = false;

        @Override
        public void onNotify(boolean enabled, long seqId) {
            Log.i(TAG, "SecurityNotificationListener::onNotify. " +
                    "Enabled: " + enabled + "; seqId: " + seqId);
            mEnabled = enabled;
        }

        public boolean getEnabled() {
            return mEnabled;
        }
    }

    private final ServiceConnection mServiceConnection =
    new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            Log.i(TAG, "ESM onServiceConnected");

            if (iBinder == null) {
                Log.e(TAG, "ESM binder is null");
                return;
            }

            ExtSrvManager.setBinder(iBinder);
            Log.i(TAG, "ExtSrvManager binder set");

            IBinder binder = ExtSrvManager.getInstance().getService(SAM_SERVICE);
            if (binder != null) {
                SecurityNotificationReceiver.setBinder(binder);
                mSam = SecurityNotificationReceiver.getInstance();
                try {
                    if (mSamStarted) {
                        mSam.stop();
                    }
                    mSam.start(mSecurityNotificationListener);
                    mSamStarted = true;
                } catch (RemoteException e) {
                    Log.w(TAG, "Sam::start remote exception: " + e);
                }
                Log.i(TAG, "Connected to SamService");
            } else {
                Log.e(TAG, "Could not connect to SamService");
            }

        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            Log.i(TAG, "Disconnected from ESM");
            try {
                if ((mSam != null) && mSamStarted) {
                    mSam.stop();
                }
                mSamStarted = false;
            } catch (RemoteException e) {
                Log.w(TAG, "Sam.stop remote exception: " + e);
            }
        }
    };

    public VendorUtils(Context context) {
        mContext = context;
        mIsUserBuild = android.os.Build.TYPE.equals("user");

        Log.i(TAG, "Is user build? - " + mIsUserBuild);

        mSecurityNotificationListener = new SecurityNotificationListener();
        connectToEsm();
    }

    private void connectToEsm() {
        Log.i(TAG, "connectToEsm");
        Intent intent = new Intent();
        ComponentName componentName = new ComponentName(ESM_PACKAGE, ESM_SERVICE);
        intent.setComponent(componentName);
        mContext.bindService(intent, mServiceConnection, BIND_AUTO_CREATE);
    }

    public boolean forbidAdbDebugging() {
        final boolean enabled = mSecurityNotificationListener.getEnabled();
        Log.i(TAG, "forbidAdbDebugging(): Is user build? - " + mIsUserBuild);
        Log.i(TAG, "forbidAdbDebugging(): Is SAM enabled? - " + enabled);

        return (mIsUserBuild && !enabled);
    }
}
