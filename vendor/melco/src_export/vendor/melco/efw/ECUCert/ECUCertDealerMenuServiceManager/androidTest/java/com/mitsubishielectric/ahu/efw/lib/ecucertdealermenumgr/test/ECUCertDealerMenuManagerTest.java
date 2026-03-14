/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.ecucertdealermenumgr.test;

import static android.content.Context.BIND_AUTO_CREATE;
import static android.support.test.InstrumentationRegistry.getInstrumentation;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ECUCERT_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_WRITER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS;
import static com.mitsubishielectric.ahu.efw.lib.ecucertmgr.ExportDetailErrorCode.CERTIFICATE_EXPORT_SUCCESS;
import static com.mitsubishielectric.ahu.efw.lib.ecucertmgr.ExportDetailErrorCode.CERT_NOT_INSTALLED;
import static org.junit.Assert.assertEquals;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.support.test.runner.AndroidJUnit4;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.ecucertdealermenumgr.ECUCertDealerMenuServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ecucerttestmgr.ECUCertTestServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class ECUCertDealerMenuManagerTest {
    private static final String TAG = "ECUCertDealerMenuServiceManagerTest";
    private ServiceConnection mESMServiceConnection;
    private ECUCertTestServiceManager mEcuCertTestManager;
    private ECUCertDealerMenuServiceManager mEcuCertDealerMenuManager;
    private VehicleConfigManager mVehicleConfigManager;

    @Before
    public void setUp() throws Exception {
        connectToEsmService();
        mEcuCertTestManager = ECUCertTestServiceManager.getInstance();
        mEcuCertDealerMenuManager = ECUCertDealerMenuServiceManager.getInstance();
        mEcuCertTestManager.resetInstallState();
        mVehicleConfigManager = VehicleConfigManager.getInstance();
        mVehicleConfigManager.setString(
                "ECUSERIALNUMBER",
                getInstrumentation().getContext().getResources().getString(R.string.SN));
    }

    @After
    public void tearDown() {
        getInstrumentation().getContext().unbindService(mESMServiceConnection);
    }

    // Establish internet connection before run test
    @Test
    public void downloadCertificate() throws Exception {
        mEcuCertDealerMenuManager.startDownloading();
        assertEquals(1, mEcuCertDealerMenuManager.getECUCertStatus());
    }

    @Test
    public void importCertificate() throws Exception {
        assertEquals(CERTIFICATE_VALIDATION_SUCCESS, mEcuCertDealerMenuManager.importCertificate());
        assertEquals(1, mEcuCertDealerMenuManager.getECUCertStatus());
    }

    @Test
    public void exportWithoutImport() throws Exception {
        assertEquals(0, mEcuCertDealerMenuManager.getECUCertStatus());
        assertEquals(CERT_NOT_INSTALLED, mEcuCertDealerMenuManager.exportCertificate());
    }

    @Test
    public void importExportCertificate() throws Exception {
        assertEquals(0, mEcuCertDealerMenuManager.getECUCertStatus());
        assertEquals(CERTIFICATE_VALIDATION_SUCCESS, mEcuCertDealerMenuManager.importCertificate());
        assertEquals(1, mEcuCertDealerMenuManager.getECUCertStatus());
        assertEquals(CERTIFICATE_EXPORT_SUCCESS, mEcuCertDealerMenuManager.exportCertificate());
    }

    private void connectToECUCertService() {
        IBinder binder = ExtSrvManager.getInstance().getService(ECUCERT_SERVICE);
        if (binder != null) {
            ECUCertDealerMenuServiceManager.setBinder(binder);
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
                                    connectToECUCertService();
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
}
