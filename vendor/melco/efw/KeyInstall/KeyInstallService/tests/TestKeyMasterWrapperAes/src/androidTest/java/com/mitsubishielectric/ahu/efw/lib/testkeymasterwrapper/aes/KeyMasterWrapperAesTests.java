/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.testkeymasterwrapper.aes;

import static android.content.Context.BIND_AUTO_CREATE;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperAlgorithm.AES;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.DECRYPT;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.ENCRYPT;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.SIGN;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.VERIFY;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
public class KeyMasterWrapperAesTests {
    private static final String TAG = "KeyMasterWrapperAesTests";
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
    public void encryptDecryptNormalFlow() throws RemoteException {
        String data = "Hello world";

        long handle;
        byte[] nonce;
        byte[] encrypt_data = new byte[0];
        byte[] decrypt_data = new byte[0];
        KeyMasterWrapperReturnCode returnCode;

        mState = mKMWrapperServiceManager.begin(AES, ENCRYPT, null);
        handle = mState.getHandle();
        nonce = mState.getData();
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
        Log.i(TAG, "AES Encrypt success, data: " + encrypt_data);

        mState = mKMWrapperServiceManager.begin(AES, DECRYPT, nonce);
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
    @MediumTest
    public void beginEncOperationMultithreaded() throws Exception {
        final int numThreads = 10;
        List<Thread> threads = new ArrayList<>();
        List<KeyMasterWrapperReturnCode> results = new ArrayList<>();
        for (int i = 0; i < numThreads; i++) {
            threads.add(
                    new Thread(
                            () -> {
                                Log.d(TAG, "Thread started.");
                                try {
                                    mState = mKMWrapperServiceManager.begin(AES, ENCRYPT, null);
                                    results.add(mState.getReturnCode());
                                    mKMWrapperServiceManager.abort(mState.getHandle());
                                } catch (RemoteException e) {
                                    Log.w(TAG, "Exception: " + e, e);
                                    fail();
                                }
                                Log.d(TAG, "Thread finished.");
                            }));
        }
        threads.forEach(Thread::start);
        for (Thread thread : threads) {
            thread.join();
        }
        for (KeyMasterWrapperReturnCode returnCode : results) {
            assertEquals("Begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);
        }
    }

    @Test
    @MediumTest
    public void partsEncryptDecryptNormalFlow() throws RemoteException {
        long handle;
        byte[] nonce;
        byte[] encrypt_data = new byte[0];
        byte[] decrypt_data = new byte[0];
        KeyMasterWrapperReturnCode returnCode;

        SecureRandom random = new SecureRandom();
        byte[] data = new byte[DATA_SIZE];
        random.nextBytes(data);

        mState = mKMWrapperServiceManager.begin(AES, ENCRYPT, null);
        handle = mState.getHandle();
        nonce = mState.getData();
        returnCode = mState.getReturnCode();
        assertEquals("Encrypt begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        for (int i = 0; i < DATA_SIZE; i += BUFF_SIZE) {
            byte[] buff = new byte[BUFF_SIZE];
            System.arraycopy(data, i, buff, 0, BUFF_SIZE);
            mState = mKMWrapperServiceManager.update(handle, buff);
            if (mState.getData() != null) {
                encrypt_data = concatenateByteArrays(encrypt_data, mState.getData());
            }
            returnCode = mState.getReturnCode();
            assertEquals("Encrypt update assertion", KeyMasterWrapperReturnCode.OK, returnCode);
        }

        mState = mKMWrapperServiceManager.finish(handle, null);
        returnCode = mState.getReturnCode();
        if (mState.getData() != null) {
            encrypt_data = concatenateByteArrays(encrypt_data, mState.getData());
        }
        assertEquals("Encrypt finish assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        mState = mKMWrapperServiceManager.begin(AES, DECRYPT, nonce);
        handle = mState.getHandle();
        returnCode = mState.getReturnCode();
        assertEquals("Decrypt begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        for (int i = 0; i < encrypt_data.length; i += BUFF_SIZE) {
            int len;
            if (i + BUFF_SIZE > encrypt_data.length) {
                len = encrypt_data.length - i;
            } else {
                len = BUFF_SIZE;
            }
            byte[] buff = new byte[len];

            System.arraycopy(encrypt_data, i, buff, 0, len);
            mState = mKMWrapperServiceManager.update(handle, buff);
            if (mState.getData() != null) {
                decrypt_data = concatenateByteArrays(decrypt_data, mState.getData());
            }
            returnCode = mState.getReturnCode();
            assertEquals("Decrypt update assertion", KeyMasterWrapperReturnCode.OK, returnCode);
        }

        mState = mKMWrapperServiceManager.finish(handle, null);
        returnCode = mState.getReturnCode();
        if (mState.getData() != null) {
            decrypt_data = concatenateByteArrays(decrypt_data, mState.getData());
        }
        assertEquals("Decrypt finish assertion", KeyMasterWrapperReturnCode.OK, returnCode);
        Log.i(TAG, "AES Decrypt success, decrypt data: " + new String(decrypt_data));

        assertTrue("Compare data and decrypt_data byte arrays", Arrays.equals(data, decrypt_data));
    }

    @Test
    @SmallTest
    public void beginEncryptNullNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        mState = mKMWrapperServiceManager.begin(AES, ENCRYPT, null);
        returnCode = mState.getReturnCode();
        assertEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginDecryptNullErrorFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        mState = mKMWrapperServiceManager.begin(AES, DECRYPT, null);
        returnCode = mState.getReturnCode();
        assertNotEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginSignNullErrorFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        mState = mKMWrapperServiceManager.begin(AES, SIGN, null);
        returnCode = mState.getReturnCode();
        assertNotEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginVerifyNullErrorFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        mState = mKMWrapperServiceManager.begin(AES, VERIFY, null);
        returnCode = mState.getReturnCode();
        assertNotEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginDecryptNonceNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        byte[] nonce = new byte[16];
        mState = mKMWrapperServiceManager.begin(AES, DECRYPT, nonce);
        returnCode = mState.getReturnCode();
        assertEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginSignNonceErrorFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        byte[] nonce = new byte[16];
        mState = mKMWrapperServiceManager.begin(AES, SIGN, nonce);
        returnCode = mState.getReturnCode();
        assertNotEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void beginVerifyNonceErrorFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        byte[] nonce = new byte[16];
        mState = mKMWrapperServiceManager.begin(AES, VERIFY, nonce);
        returnCode = mState.getReturnCode();
        assertNotEquals(KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void updateEncryptNullNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        long handle;
        mState = mKMWrapperServiceManager.begin(AES, ENCRYPT, null);
        handle = mState.getHandle();
        returnCode = mState.getReturnCode();
        assertEquals("Begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        mState = mKMWrapperServiceManager.update(handle, null);
        returnCode = mState.getReturnCode();
        assertEquals("Update assertion", KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void finishEncryptNullNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        long handle;
        mState = mKMWrapperServiceManager.begin(AES, ENCRYPT, null);
        handle = mState.getHandle();
        returnCode = mState.getReturnCode();
        assertEquals("Begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        mState = mKMWrapperServiceManager.finish(handle, null);
        returnCode = mState.getReturnCode();
        assertEquals("Finish assertion", KeyMasterWrapperReturnCode.OK, returnCode);
    }

    @Test
    @SmallTest
    public void abortEncryptNullNormalFlow() throws RemoteException {
        KeyMasterWrapperReturnCode returnCode;
        long handle;
        mState = mKMWrapperServiceManager.begin(AES, ENCRYPT, null);
        handle = mState.getHandle();
        returnCode = mState.getReturnCode();
        assertEquals("Begin assertion", KeyMasterWrapperReturnCode.OK, returnCode);

        mState = mKMWrapperServiceManager.abort(handle);
        returnCode = mState.getReturnCode();
        assertEquals("Abort assertion", KeyMasterWrapperReturnCode.OK, returnCode);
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
