/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertonlinemgr.test;

import static android.content.Context.BIND_AUTO_CREATE;
import static android.support.test.InstrumentationRegistry.getInstrumentation;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ECUCERT_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_WRITER_SERVICE;
import static org.junit.Assert.assertEquals;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.test.runner.AndroidJUnit4;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertonlinemgr.ECUCertOnlineServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ecucerttestmgr.ECUCertTestServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ECUCertOnlineServiceManagerTest {
    private static final String TAG = "ECUCertOnlineServiceManagerTest";
    private static final String ECUIdentityNumber =
            getInstrumentation().getContext().getResources().getString(R.string.SN);

    private ECUCertOnlineServiceManager mECUCertOnlineServiceManager;
    private VehicleConfigManager mVehicleConfigManager;
    private ServiceConnection mESMServiceConnection;
    private ECUCertTestServiceManager mEcuCertTestManager;

    @Before
    public void setUp() throws Exception {
        connectToEsmService();
        mVehicleConfigManager = VehicleConfigManager.getInstance();
        mVehicleConfigManager.setString("ECUSERIALNUMBER", ECUIdentityNumber);
        mEcuCertTestManager = ECUCertTestServiceManager.getInstance();
        mEcuCertTestManager.resetInstallState();
        mECUCertOnlineServiceManager = ECUCertOnlineServiceManager.getInstance();
    }

    @After
    public void tearDown() {
        getInstrumentation().getContext().unbindService(mESMServiceConnection);
    }

    @Test
    public void importCertChain() throws Exception {
        List<byte[]> cert = new ArrayList<>();
        cert.add(readCert("ecuLeafCert.pem").getBytes());
        CertificateChain certChain = new CertificateChain(cert);
        assertEquals(
                DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS.ordinal(),
                mECUCertOnlineServiceManager.importCertChain(certChain).ordinal());
    }

    @Test
    public void importCertChainCorrupted() throws Exception {
        List<byte[]> cert = new ArrayList<>();
        byte[] certCorrupted = readCert("ecuLeafCert.pem").getBytes();
        certCorrupted[0] = 0x0;
        certCorrupted[50] = 0x0;
        cert.add(certCorrupted);
        CertificateChain certChain = new CertificateChain(cert);
        assertEquals(
                DetailErrorCode.NOT_VALID_CERTIFICATE.ordinal(),
                mECUCertOnlineServiceManager.importCertChain(certChain).ordinal());
    }

    @Test
    public void getECUIdentityNumber() throws RemoteException {
        assertEquals(ECUIdentityNumber, mECUCertOnlineServiceManager.getECUIdentityNumber());
    }

    private void connectToECUCertOnlineService() {
        IBinder binder = ExtSrvManager.getInstance().getService(ECUCERT_SERVICE);
        if (binder != null) {
            ECUCertOnlineServiceManager.setBinder(binder);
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
                                    connectToECUCertOnlineService();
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
}
