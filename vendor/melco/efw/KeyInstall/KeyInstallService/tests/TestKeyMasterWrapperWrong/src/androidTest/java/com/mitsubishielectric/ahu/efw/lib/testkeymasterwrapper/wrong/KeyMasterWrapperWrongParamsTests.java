/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.testkeymasterwrapper.wrong;

import static android.content.Context.BIND_AUTO_CREATE;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperAlgorithm.RSA;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.ENCRYPT;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.SIGN;
import static org.junit.Assert.assertNotEquals;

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
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperReturnCode;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperServiceManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperState;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class KeyMasterWrapperWrongParamsTests {
    private static final String TAG = "KeyMasterWrapperWrongParamsTests_1";
    private KeyMasterWrapperState mState;
    private KeyMasterWrapperServiceManager mKMWrapperServiceManager;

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
        mKMWrapperServiceManager = KeyMasterWrapperServiceManager.getInstance();
    }

    @After
    public void after() throws RemoteException {
        Log.d(TAG, "after()");
        if (mState != null) mKMWrapperServiceManager.abort(mState.getHandle());
    }

    @Test
    @SmallTest
    public void invalidKeyBlobEncryptRSAErrorFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;

        mState = mKMWrapperServiceManager.begin(RSA, ENCRYPT, null);
        returnCode = mState.getReturnCode();
        assertNotEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void invalidKeyBlobSignRSAErrorFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;

        mState = mKMWrapperServiceManager.begin(RSA, SIGN, null);
        returnCode = mState.getReturnCode();
        assertNotEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void invalidHandleUpdateErrorFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        byte[] data = new byte[20];
        mState = mKMWrapperServiceManager.update(0, data);
        returnCode = mState.getReturnCode();
        assertNotEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void invalidHandleFinishErrorFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        byte[] data = new byte[20];
        mState = mKMWrapperServiceManager.finish(0, data);
        returnCode = mState.getReturnCode();
        assertNotEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void invalidHandleAbortErrorFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        mState = mKMWrapperServiceManager.abort(0);
        returnCode = mState.getReturnCode();
        assertNotEquals(KeyMasterWrapperReturnCode.OK, returnCode);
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
                                connectToKeymasterWrapperService();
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

    private static void connectToKeymasterWrapperService() {
        IBinder binder = ExtSrvManager.getInstance().getService(Const.KEYMASTERWRAPPER_SERVICE);
        if (binder != null) {
            KeyMasterWrapperServiceManager.setBinder(binder);
            Log.i(TAG, "Connected to KEYMASTERWRAPPER_SERVICE");
        }
    }
}
