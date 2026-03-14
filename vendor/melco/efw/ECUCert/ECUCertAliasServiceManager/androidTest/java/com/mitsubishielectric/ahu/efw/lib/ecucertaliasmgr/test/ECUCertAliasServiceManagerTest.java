/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertaliasmgr.test;

import static android.content.Context.BIND_AUTO_CREATE;
import static android.support.test.InstrumentationRegistry.getInstrumentation;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ECUCERT_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_WRITER_SERVICE;
import static java.nio.charset.StandardCharsets.UTF_8;
import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertTrue;
import static junit.framework.Assert.fail;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.test.runner.AndroidJUnit4;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.ecucertaliasmgr.ECUCertAliasServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ecucertdiagmgr.ECUCertDiagServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ecucerttestmgr.ECUCertTestServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.util.Base64;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.crypto.Cipher;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class ECUCertAliasServiceManagerTest {
    private static final String TAG = "ECUCertAliasServiceManagerTest";

    private ECUCertAliasServiceManager mEcuCertAliasManager;
    private ECUCertTestServiceManager mEcuCertTestManager;
    private ECUCertDiagServiceManager mECUCertDiagServiceManager;
    private VehicleConfigManager mVehicleConfigManager;
    private ServiceConnection mESMServiceConnection;

    private static String readCert(String certName) throws Exception {
        StringBuilder cert = new StringBuilder();
        try (BufferedReader br =
                new BufferedReader(
                        new InputStreamReader(
                                getInstrumentation().getContext().getAssets().open(certName)))) {
            String line;
            while ((line = br.readLine()) != null) {
                cert.append(line);
                cert.append("\n");
            }
        }
        return cert.toString();
    }

    @Before
    public void setUp() throws Exception {
        connectToEsmService();
        mEcuCertAliasManager = ECUCertAliasServiceManager.getInstance();
        mEcuCertTestManager = ECUCertTestServiceManager.getInstance();
        mEcuCertTestManager.removeAppKeyStore(getInstrumentation().getContext().getPackageName());
        mVehicleConfigManager = VehicleConfigManager.getInstance();
        mVehicleConfigManager.setString(
                "ECUSERIALNUMBER",
                getInstrumentation().getContext().getResources().getString(R.string.SN));
        mECUCertDiagServiceManager = ECUCertDiagServiceManager.getInstance();
        mEcuCertTestManager.resetInstallState();
        mECUCertDiagServiceManager.importCertificate(readCert("ecuLeafCert.pem").getBytes());
    }

    @Test
    public void getKeyAliasNormalFlow() throws Exception {
        String alias =
                mEcuCertAliasManager.getKeyAlias(
                        getInstrumentation().getContext().getPackageName());
        assertEquals("ecu", alias);
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        assertTrue(keyStore.isKeyEntry(alias));
        Certificate cert = keyStore.getCertificate(alias);
        assertNotNull(cert);
        PrivateKey key = (PrivateKey) keyStore.getKey(alias, null);
        assertNotNull(key);
    }

    @Test
    public void getKeyAliasEncryptDecryptNormalFlow() throws Exception {
        String alias =
                mEcuCertAliasManager.getKeyAlias(
                        getInstrumentation().getContext().getPackageName());
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        Certificate cert = keyStore.getCertificate(alias);
        PrivateKey key = (PrivateKey) keyStore.getKey(alias, null);
        String cipherString = "This is text to cipher";
        String encryptedString = encrypt(cipherString, cert);
        String decryptedString = decrypt(encryptedString, key);
        assertEquals(cipherString, decryptedString);
    }

    @Test
    public void getKeyAliasNormalFlowLoad() throws Exception {
        final int numThreads = 100;
        CountDownLatch latch = new CountDownLatch(numThreads);
        for (int i = 0; i < numThreads; i++) {
            new Thread(
                            () -> {
                                try {
                                    String alias =
                                            mEcuCertAliasManager.getKeyAlias(
                                                    getInstrumentation()
                                                            .getContext()
                                                            .getPackageName());
                                    assertEquals("ecu", alias);
                                } catch (Exception e) {
                                    fail();
                                } finally {
                                    latch.countDown();
                                    Log.i(TAG, "getKeyAlias finished");
                                }
                            })
                    .start();
        }
        latch.await(60, TimeUnit.SECONDS);

        String theAlias = "ecu";
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        Certificate cert = keyStore.getCertificate(theAlias);
        PrivateKey key = (PrivateKey) keyStore.getKey(theAlias, null);
        String cipherString = "This is text to cipher";
        String encryptedString = encrypt(cipherString, cert);
        String decryptedString = decrypt(encryptedString, key);
        assertEquals(cipherString, decryptedString);
    }

    @Test
    public void removeAppKeyStoreNormalFlow() throws RemoteException {
        assertEquals(
                true,
                mEcuCertTestManager.removeAppKeyStore(
                        getInstrumentation().getContext().getPackageName()));
    }

    private void connectToECUCertDiagManager() {
        IBinder binder = ExtSrvManager.getInstance().getService(ECUCERT_SERVICE);
        if (binder != null) {
            ECUCertDiagServiceManager.setBinder(binder);
            Log.i(TAG, "Connected to ECUCertService");
        }
    }

    private void connectToECUCertAliasManager() {
        IBinder binder = ExtSrvManager.getInstance().getService(ECUCERT_SERVICE);
        if (binder != null) {
            ECUCertAliasServiceManager.setBinder(binder);
            ECUCertTestServiceManager.setBinder(binder);
            Log.i(TAG, "Connected to ECUCertService");
        }
    }

    private void connectToEsmService() throws InterruptedException {
        Lock lock = new ReentrantLock();
        Condition condition = lock.newCondition();
        Intent intent = new Intent();
        intent.setClassName(ESM_PACKAGE, ESM_SERVICE);

        lock.lock();
        try {
            mESMServiceConnection =
                    new ServiceConnection() {
                        public void onServiceConnected(ComponentName name, IBinder binder) {
                            lock.lock();
                            try {
                                if (binder != null) {
                                    Log.i(TAG, "Connected to ESM");
                                    ExtSrvManager.setBinder(binder);
                                    IBinder writer =
                                            ExtSrvManager.getInstance()
                                                    .getService(VEHICLE_CONFIG_WRITER_SERVICE);
                                    if (writer != null) {
                                        VehicleConfigManager.setWriterBinder(writer);
                                    } else {
                                        Log.i(TAG, "Writer is null");
                                    }
                                    connectToECUCertDiagManager();
                                    connectToECUCertAliasManager();
                                    condition.signal();
                                }
                            } finally {
                                lock.unlock();
                            }
                        }

                        public void onServiceDisconnected(ComponentName name) {
                            Log.i(TAG, "Disconnected from ESM");
                        }
                    };
            getInstrumentation()
                    .getContext()
                    .bindService(intent, mESMServiceConnection, BIND_AUTO_CREATE);
            condition.await(1, TimeUnit.MINUTES);
        } finally {
            lock.unlock();
        }
    }

    private String encrypt(String plainText, Certificate cert) throws Exception {
        Cipher encryptCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        encryptCipher.init(Cipher.ENCRYPT_MODE, cert.getPublicKey());
        byte[] cipherText = encryptCipher.doFinal(plainText.getBytes(UTF_8));
        return Base64.getEncoder().encodeToString(cipherText);
    }

    private String decrypt(String cipherText, PrivateKey key) throws Exception {
        byte[] bytes = Base64.getDecoder().decode(cipherText);
        Cipher decryptCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        decryptCipher.init(Cipher.DECRYPT_MODE, key);
        return new String(decryptCipher.doFinal(bytes), UTF_8);
    }
}
