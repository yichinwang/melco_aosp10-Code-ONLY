/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice.test;

import static android.content.Context.BIND_AUTO_CREATE;
import static android.support.test.InstrumentationRegistry.getInstrumentation;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ECUCERT_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_WRITER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS;
import static com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode.OPERATION_REJECTED;
import static org.junit.Assert.fail;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.support.test.runner.AndroidJUnit4;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.ecucertdealermenumgr.ECUCertDealerMenuServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ecucertdiagmgr.ECUCertDiagServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class ECUCertImportPriorityTest {
    private static final String TAG = "ECUCertImportPriorityTest";
    private ServiceConnection mESMServiceConnection;
    private ECUCertDealerMenuServiceManager mEcuCertDealerMenuManager;
    private ECUCertDiagServiceManager mEcuCertDiagManager;
    private VehicleConfigManager mVehicleConfigManager;

    @Before
    public void setUp() throws Exception {
        connectToEsmService();
        connectToECUCertService();
        mEcuCertDealerMenuManager = ECUCertDealerMenuServiceManager.getInstance();
        mEcuCertDiagManager = ECUCertDiagServiceManager.getInstance();
        mVehicleConfigManager = VehicleConfigManager.getInstance();
    }

    @After
    public void tearDown() {
        getInstrumentation().getContext().unbindService(mESMServiceConnection);
    }

    @Test
    public void parallelImport() throws Exception {
        mVehicleConfigManager.setString(
                "ECUSERIALNUMBER",
                getInstrumentation().getContext().getResources().getString(R.string.SN));
        final int numThreads = 750;
        CountDownLatch latch = new CountDownLatch(numThreads);
        for (int i = 0; i < numThreads / 3; i++) {
            Thread diagThread =
                    new Thread(
                            () -> {
                                Log.d(TAG, "Diag test start.");
                                try {
                                    DetailErrorCode res =
                                            mEcuCertDiagManager.importCertificate(
                                                    readCert("ecuLeafCert.pem").getBytes());
                                    if (res == CERTIFICATE_VALIDATION_SUCCESS) {
                                        Log.d(TAG, "THREAD DIAG: CERTIFICATE_VALIDATION_SUCCESS");
                                    } else if (res == OPERATION_REJECTED) {
                                        Log.d(TAG, "THREAD DIAG: REJECTED");
                                    } else {
                                        Log.d(TAG, "THREAD DIAG: FAILED");
                                    }
                                } catch (Exception e) {
                                    Log.w(TAG, "EXCEPTION (Diag): " + e.toString(), e);
                                    fail();
                                }
                                latch.countDown();
                                Log.d(TAG, "Diag test finish.");
                            });
            Thread dealerMenuUsbThread =
                    new Thread(
                            () -> {
                                Log.d(TAG, "Dealer menu USB test start.");
                                try {
                                    DetailErrorCode res =
                                            mEcuCertDealerMenuManager.importCertificate();
                                    if (res == CERTIFICATE_VALIDATION_SUCCESS) {
                                        Log.d(
                                                TAG,
                                                "THREAD DEALER MENU: CERTIFICATE_VALIDATION_SUCCESS");
                                    } else if (res == OPERATION_REJECTED) {
                                        Log.d(TAG, "THREAD DEALER MENU: REJECTED");
                                    } else {
                                        Log.d(TAG, "THREAD DEALER MENU: FAILED");
                                    }
                                } catch (Exception e) {
                                    Log.w(TAG, "EXCEPTION (Dealer menu USB): " + e.toString(), e);
                                    fail();
                                }
                                latch.countDown();
                                Log.d(TAG, "Dealer menu USB test finish.");
                            });
            Thread dealerMenuDownloadThread =
                    new Thread(
                            () -> {
                                Log.d(TAG, "Dealer menu download test start.");
                                try {
                                    DetailErrorCode res =
                                            mEcuCertDealerMenuManager.importCertificate();
                                    if (res == CERTIFICATE_VALIDATION_SUCCESS) {
                                        Log.d(
                                                TAG,
                                                "THREAD DEALER MENU: CERTIFICATE_VALIDATION_SUCCESS");
                                    } else if (res == OPERATION_REJECTED) {
                                        Log.d(TAG, "THREAD DEALER MENU: REJECTED");
                                    } else {
                                        Log.d(TAG, "THREAD DEALER MENU: FAILED");
                                    }
                                } catch (Exception e) {
                                    Log.w(
                                            TAG,
                                            "EXCEPTION (Dealer menu download): " + e.toString(),
                                            e);
                                    fail();
                                }
                                latch.countDown();
                                Log.d(TAG, "Dealer menu download test finish.");
                            });
            diagThread.start();
            dealerMenuUsbThread.start();
            dealerMenuDownloadThread.start();
        }
        latch.await(60, TimeUnit.SECONDS);
    }

    private void connectToECUCertService() {
        IBinder binder = ExtSrvManager.getInstance().getService(ECUCERT_SERVICE);
        if (binder != null) {
            ECUCertDealerMenuServiceManager.setBinder(binder);
            ECUCertDiagServiceManager.setBinder(binder);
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
                                        connectToECUCertService();
                                    } else {
                                        Log.i(TAG, "Writer is null");
                                    }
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

    static String readCert(String certName) throws Exception {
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
}
