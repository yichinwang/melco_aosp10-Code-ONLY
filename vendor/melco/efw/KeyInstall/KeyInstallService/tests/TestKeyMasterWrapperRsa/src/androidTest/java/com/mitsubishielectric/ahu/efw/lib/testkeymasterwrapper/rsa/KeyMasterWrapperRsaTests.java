/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.testkeymasterwrapper.rsa;

import static android.content.Context.BIND_AUTO_CREATE;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperAlgorithm.RSA;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.DECRYPT;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.ENCRYPT;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.SIGN;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.VERIFY;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.test.InstrumentationRegistry;
import android.support.test.filters.MediumTest;
import android.support.test.filters.SmallTest;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperReturnCode;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperServiceManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperState;
import java.security.SecureRandom;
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
public class KeyMasterWrapperRsaTests {

    private static final String TAG = "KeyMasterWrapperRsaTests";
    private static final int BUFF_SIZE = 100;
    private static final int DATA_SIZE = 10000;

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
    @MediumTest
    public void partSignVerifyNormalFlow() throws RemoteException {
        long handle;
        byte[] sign;
        KeyMasterWrapperReturnCode returnCode;

        SecureRandom random = new SecureRandom();
        byte[] data = new byte[DATA_SIZE];
        random.nextBytes(data);

        mState = mKMWrapperServiceManager.begin(RSA, SIGN, null);
        handle = mState.getHandle();
        returnCode = mState.getReturnCode();
        assertEquals("Sign begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        for (int i = 0; i < DATA_SIZE; i += BUFF_SIZE) {
            byte[] buff = new byte[BUFF_SIZE];
            System.arraycopy(data, i, buff, 0, BUFF_SIZE);
            mState = mKMWrapperServiceManager.update(handle, buff);
            returnCode = mState.getReturnCode();
            assertEquals("Sign update assertion", KeyMasterWrapperReturnCode.OK, returnCode);
        }

        mState = mKMWrapperServiceManager.finish(handle, null);
        returnCode = mState.getReturnCode();
        sign = mState.getData();
        assertEquals("Sign finish assertion", KeyMasterWrapperReturnCode.OK, returnCode);
        Log.i(TAG, "RSA sign success");

        mState = mKMWrapperServiceManager.begin(RSA, VERIFY, null);
        handle = mState.getHandle();
        returnCode = mState.getReturnCode();
        assertEquals("Verify begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        for (int i = 0; i < DATA_SIZE; i += BUFF_SIZE) {
            byte[] buff = new byte[BUFF_SIZE];
            System.arraycopy(data, i, buff, 0, BUFF_SIZE);
            mState = mKMWrapperServiceManager.update(handle, buff);
            returnCode = mState.getReturnCode();
            assertEquals("Verify update assertion", KeyMasterWrapperReturnCode.OK, returnCode);
        }

        mState = mKMWrapperServiceManager.finish(handle, sign);
        returnCode = mState.getReturnCode();
        assertEquals("Verify finish assertion", KeyMasterWrapperReturnCode.OK, returnCode);
        Log.i(TAG, "RSA verify success");
    }

    @Test
    @MediumTest
    public void encryptDecryptNormalFlow() throws RemoteException {
        String data = "Hello world";

        long handle;
        byte[] encrypt_data = new byte[0];
        byte[] decrypt_data = new byte[0];
        KeyMasterWrapperReturnCode returnCode;

        mState = mKMWrapperServiceManager.begin(RSA, ENCRYPT, null);
        handle = mState.getHandle();
        returnCode = mState.getReturnCode();
        assertEquals("Encrypt begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        mState = mKMWrapperServiceManager.update(handle, data.getBytes());
        returnCode = mState.getReturnCode();
        if (mState.getData() != null) {
            encrypt_data = concatenateByteArrays(encrypt_data, mState.getData());
        }
        assertEquals("Encrypt update assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        mState = mKMWrapperServiceManager.finish(handle, null);
        returnCode = mState.getReturnCode();
        if (mState.getData() != null) {
            encrypt_data = concatenateByteArrays(encrypt_data, mState.getData());
        }
        assertEquals("Encrypt finish assertion", KeyMasterWrapperReturnCode.OK, returnCode);
        Log.i(TAG, "RSA Encrypt success, data: " + encrypt_data);

        mState = mKMWrapperServiceManager.begin(RSA, DECRYPT, null);
        handle = mState.getHandle();
        returnCode = mState.getReturnCode();
        assertEquals("Decrypt begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        mState = mKMWrapperServiceManager.update(handle, encrypt_data);
        returnCode = mState.getReturnCode();
        if (mState.getData() != null) {
            decrypt_data = concatenateByteArrays(decrypt_data, mState.getData());
        }
        assertEquals("Decrypt update assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        mState = mKMWrapperServiceManager.finish(handle, null);
        returnCode = mState.getReturnCode();
        if (mState.getData() != null) {
            decrypt_data = concatenateByteArrays(decrypt_data, mState.getData());
        }
        assertEquals("Decrypt finish assertion", KeyMasterWrapperReturnCode.OK, returnCode);
        Log.i(TAG, "AES Decrypt success, decrypt data: " + new String(decrypt_data));

        assertEquals("Compare encrypt_data and decrypt_data", data, new String(decrypt_data));
    }

    @Test
    @SmallTest
    public void beginEncryptNullNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        mState = mKMWrapperServiceManager.begin(RSA, ENCRYPT, null);
        returnCode = mState.getReturnCode();
        assertEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginDecryptNullNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        mState = mKMWrapperServiceManager.begin(RSA, DECRYPT, null);
        returnCode = mState.getReturnCode();
        assertEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginSignNullNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        mState = mKMWrapperServiceManager.begin(RSA, SIGN, null);
        returnCode = mState.getReturnCode();
        assertEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginVerifyNullNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;

        mState = mKMWrapperServiceManager.begin(RSA, VERIFY, null);
        returnCode = mState.getReturnCode();
        assertEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginEncryptNonceNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        byte[] nonce = new byte[16];
        mState = mKMWrapperServiceManager.begin(RSA, ENCRYPT, nonce);
        returnCode = mState.getReturnCode();
        assertEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginDecryptNonceNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        byte[] nonce = new byte[16];
        mState = mKMWrapperServiceManager.begin(RSA, DECRYPT, nonce);
        returnCode = mState.getReturnCode();
        assertEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginSignNonceNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        byte[] nonce = new byte[16];
        mState = mKMWrapperServiceManager.begin(RSA, SIGN, nonce);
        returnCode = mState.getReturnCode();
        assertEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginVerifyNonceNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        byte[] nonce = new byte[16];
        mState = mKMWrapperServiceManager.begin(RSA, VERIFY, nonce);
        returnCode = mState.getReturnCode();
        assertEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void finishEncryptNullNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        long handle;
        mState = mKMWrapperServiceManager.begin(RSA, ENCRYPT, null);
        handle = mState.getHandle();
        returnCode = mState.getReturnCode();
        assertEquals("Begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        mState = mKMWrapperServiceManager.finish(handle, null);
        returnCode = mState.getReturnCode();
        assertEquals("Finish assertion", KeyMasterWrapperReturnCode.OK, returnCode);
    }

    // Turned off this tests, as it seems to have an underlying platform dependency, showing
    // different behavior for different underlying TEE KeyMaster implementations
    //    @Test
    //    @SmallTest
    //    public void finishDecryptNullErrorFlow() throws RemoteException {
    //        KeyMasterWrapperReturnCode returnCode;
    //        long handle = 0;
    //        mState = mKMWrapperServiceManager.begin(RSA, DECRYPT, null);
    //        handle = mState.getHandle();
    //        returnCode = mState.getReturnCode();
    //        assertEquals("Begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);
    //
    //        mState = mKMWrapperServiceManager.finish(handle, null);
    //        returnCode = mState.getReturnCode();
    //        assertNotEquals("Finish assertion", KeyMasterWrapperReturnCode.OK, returnCode);
    //    }

    @Test
    @SmallTest
    public void finishSignNullNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        long handle = 0;
        mState = mKMWrapperServiceManager.begin(RSA, SIGN, null);
        returnCode = mState.getReturnCode();
        handle = mState.getHandle();
        assertEquals("Begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        mState = mKMWrapperServiceManager.finish(handle, null);
        returnCode = mState.getReturnCode();
        assertEquals("Finish assertion", KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void finishVerifyNullErrorFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        long handle = 0;
        mState = mKMWrapperServiceManager.begin(RSA, VERIFY, null);
        handle = mState.getHandle();
        returnCode = mState.getReturnCode();
        assertEquals("Begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        mState = mKMWrapperServiceManager.finish(handle, null);
        returnCode = mState.getReturnCode();
        assertNotEquals("Abort assertion", KeyMasterWrapperReturnCode.OK, returnCode);
    }

    private byte[] concatenateByteArrays(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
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
