/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.testkeyinstalldiagservicemanager;

import static android.content.Context.BIND_AUTO_CREATE;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.test.InstrumentationRegistry;
import android.support.test.filters.SmallTest;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.keyinstalldiagservicemanager.KeyInstallDiagServiceManager;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class KeyInstallDiagServiceManagerTests {
    private static final String TAG = "KeyInstallDiagServiceManagerTests";

    private KeyInstallDiagServiceManager mKeyInstallDiagServiceManager;

    private static final Context mContext = InstrumentationRegistry.getTargetContext();

    private static final Lock mLock = new ReentrantLock();
    private static final Condition mConnected = mLock.newCondition();

    @BeforeClass
    public static void beforeClass() throws Exception {
        Log.d(TAG, "beforeClass()");
        connectToEsm();
    }

    @Before
    public void before() {
        Log.d(TAG, "before()");
        mKeyInstallDiagServiceManager = KeyInstallDiagServiceManager.getInstance();
    }

    @Test
    @SmallTest
    public void getInstalledKeysStatus() throws RemoteException {
        long keyStatus = mKeyInstallDiagServiceManager.getInstalledKeysStatus();
        Log.i(TAG, "INSTALLED_KEY_STATUS:");
        printCanStatus(longToBytes(keyStatus));
    }

    private static void connectToEsm() throws Exception {
        mLock.lock();
        try {
            ServiceConnection serviceConnection;
            Intent intent = new Intent();
            intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);

            serviceConnection =
                    new ServiceConnection() {
                        public void onServiceConnected(ComponentName name, IBinder binder) {
                            mLock.lock();
                            try {
                                if (binder == null) {
                                    return;
                                }
                                ExtSrvManager.setBinder(binder);
                                Log.i(TAG, "Connected to ECM");
                                connectToKeyInstall();
                                mConnected.signal();
                            } finally {
                                mLock.unlock();
                            }
                        }

                        public void onServiceDisconnected(ComponentName name) {}
                    };
            mContext.bindService(intent, serviceConnection, BIND_AUTO_CREATE);
            mConnected.await(1, TimeUnit.MINUTES);
        } finally {
            mLock.unlock();
        }
    }

    private static void connectToKeyInstall() {
        IBinder binder = ExtSrvManager.getInstance().getService(Const.KEYMASTERWRAPPER_SERVICE);
        if (binder != null) {
            KeyInstallDiagServiceManager.setBinder(binder);
            Log.i(TAG, "Connected to KeyInstall");
        }
    }

    private void printCanStatus(byte[] canStatus) {
        Log.i(TAG, "byte[0]" + String.format("0x%x", canStatus[0]));
        Log.i(TAG, "");
        Log.i(TAG, "byte[1]" + String.format("0x%x", canStatus[1]));
        Log.i(TAG, "");
        Log.i(TAG, "byte[2]" + String.format("0x%x", canStatus[2]));
        Log.i(TAG, "");
        Log.i(TAG, "byte[3]" + String.format("0x%x", canStatus[3]));
        Log.i(TAG, "");
        Log.i(TAG, "byte[4]" + String.format("0x%x", canStatus[4]));
        Log.i(TAG, "");
        Log.i(TAG, "byte[5]" + String.format("0x%x", canStatus[5]));
        Log.i(TAG, "");
        Log.i(TAG, "byte[6]" + String.format("0x%x", canStatus[6]));
        Log.i(TAG, "");
        Log.i(TAG, "byte[7]" + String.format("0x%x", canStatus[7]));
    }

    private byte[] longToBytes(long lng) {
        byte[] b =
                new byte[] {
                    (byte) lng, (byte) (lng >> 8), (byte) (lng >> 16), (byte) (lng >> 24),
                    (byte) (lng >> 32), (byte) (lng >> 40), (byte) (lng >> 48), (byte) (lng >> 56)
                };
        return b;
    }
}
