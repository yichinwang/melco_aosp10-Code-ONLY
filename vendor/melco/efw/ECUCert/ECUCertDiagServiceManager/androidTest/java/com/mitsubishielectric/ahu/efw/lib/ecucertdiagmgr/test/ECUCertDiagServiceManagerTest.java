/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertdiagmgr.test;

import static android.content.Context.BIND_AUTO_CREATE;
import static android.support.test.InstrumentationRegistry.getInstrumentation;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ECUCERT_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_WRITER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.test.runner.AndroidJUnit4;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.ecucertdiagmgr.ECUCertDiagServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CSRType;
import com.mitsubishielectric.ahu.efw.lib.ecucerttestmgr.ECUCertTestServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.bouncycastle.asn1.x500.RDN;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.pkcs.PKCS10CertificationRequest;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class ECUCertDiagServiceManagerTest {
    private static final String TAG = "ECUCertDiagServiceManagerTest";

    private static final String SERIAL_NUMBER_MX_X = "TF246177RX01350";
    private static final String SERIAL_NUMBER_MX_Y = "TF246177RY01350";
    private static final String SERIAL_NUMBER_JP_6 = "TF246177R601350";
    private static final String SERIAL_NUMBER_JP_0 = "TF246177R001350";
    private static final String SERIAL_NUMBER_JP_1 = "TF246177R101350";
    private static final String SERIAL_NUMBER_TH_7 = "TF246177R701350";
    private static final String SERIAL_NUMBER_TH_P = "TF246177RP01350";
    private static final String SERIAL_NUMBER_TH_R = "TF246177RR01350";
    private static final String SERIAL_NUMBER_TH_U = "TF246177RU01350";
    private static final String SERIAL_NUMBER_VALID =
            getInstrumentation().getContext().getResources().getString(R.string.SN);
    private static final String WRONG_SERIAL_NUMBER = "34r534fg";
    private static final String EMPTY_SERIAL_NUMBER = "";
    private static final String ORGANIZATION_NAME = "FCA NV";
    private static final String JAPAN = "JP";
    private static final String MEXICO = "MX";
    private static final String THAILAND = "TH";
    private static final String PATH_TO_PEM_CSR =
            "/data/local/tmp/TestECUCertDiagManager/ecucsr.csr.pem";

    private ServiceConnection mESMServiceConnection;
    private ECUCertDiagServiceManager mEcuCertDiagManager;
    private ECUCertTestServiceManager mEcuCertTestManager;
    private VehicleConfigManager mVehicleConfigManager;

    @Before
    public void setUp() throws Exception {
        connectToEsmService();
        mEcuCertDiagManager = ECUCertDiagServiceManager.getInstance();
        mEcuCertTestManager = ECUCertTestServiceManager.getInstance();
        mVehicleConfigManager = VehicleConfigManager.getInstance();
    }

    @After
    public void tearDown() {
        getInstrumentation().getContext().unbindService(mESMServiceConnection);
    }

    @Test
    public void exportCSRInPemFormatNormalFlow() throws RemoteException, IOException {
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "exportCSR (pem). start.");
        long start = System.currentTimeMillis();
        byte[] csr = mEcuCertDiagManager.exportCSR(CSRType.PEM);
        long end = System.currentTimeMillis();
        Log.d(TAG, "exportCSR (pem). finish. result: " + (end - start) + " ms");
        Log.d(TAG, "CSR PEM: " + new String(csr, "UTF8"));
        assertNotEquals("", new String(csr, "UTF8"));

        try {
            writeDataToFile(PATH_TO_PEM_CSR, csr);
        } catch (Exception e) {
            Log.w(TAG, "Write failed: " + e.toString(), e);
        }
    }

    @Test
    public void exportCSRInDerFormatNormalFlow() throws RemoteException, IOException {
        int res = mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "exportCSR (der). start.");
        long start = System.currentTimeMillis();
        byte[] csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        long end = System.currentTimeMillis();
        Log.d(TAG, "exportCSR (der). finish. result: " + (end - start) + " ms");
        assertNotEquals("", new String(csr, "UTF8"));
    }

    @Test
    public void exportCSRInBase64FormatNormalFlow() throws RemoteException, IOException {
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "exportCSR (base64). start.");
        long start = System.currentTimeMillis();
        byte[] csr = mEcuCertDiagManager.exportCSR(CSRType.DER_BASE64);
        long end = System.currentTimeMillis();
        Log.d(TAG, "exportCSR (Base64). finish. result: " + (end - start) + " ms");
        Log.d(TAG, "CSR Base64: " + new String(csr, "UTF8"));
        assertNotEquals("", new String(csr, "UTF8"));
    }

    @Test
    public void exportCSREmptySN() throws RemoteException, IOException {
        mVehicleConfigManager.setString("ECUSERIALNUMBER", EMPTY_SERIAL_NUMBER);
        byte[] csr = mEcuCertDiagManager.exportCSR(CSRType.PEM);
        assertEquals(null, csr);
    }

    @Test
    public void exportCSRWrongSN() throws RemoteException, IOException {
        mVehicleConfigManager.setString("ECUSERIALNUMBER", WRONG_SERIAL_NUMBER);
        byte[] csr = mEcuCertDiagManager.exportCSR(CSRType.PEM);
        assertEquals(null, csr);
    }

    @Test
    public void exportCSRCommonNameAttrEquals() throws RemoteException, IOException {
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_MX_X);
        byte[] csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        PKCS10CertificationRequest certReq = new PKCS10CertificationRequest(csr);
        X500Name subjectName = certReq.getSubject();
        RDN cn = subjectName.getRDNs(BCStyle.CN)[0];
        assertEquals(SERIAL_NUMBER_MX_X, cn.getFirst().getValue().toString());
    }

    @Test
    public void exportCSROrganizationNameEquals() throws RemoteException, IOException {
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_MX_X);
        byte[] csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        PKCS10CertificationRequest certReq = new PKCS10CertificationRequest(csr);
        X500Name subjectName = certReq.getSubject();
        RDN O = subjectName.getRDNs(BCStyle.O)[0];
        assertEquals(ORGANIZATION_NAME, O.getFirst().getValue().toString());
    }

    @Test
    public void exportCSRCountryNameEquals() throws RemoteException, IOException {
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_MX_X);
        byte[] csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        PKCS10CertificationRequest certReq = new PKCS10CertificationRequest(csr);
        X500Name subjectName = certReq.getSubject();
        RDN C = subjectName.getRDNs(BCStyle.C)[0];
        assertEquals(MEXICO, C.getFirst().getValue().toString());

        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_MX_Y);
        csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        certReq = new PKCS10CertificationRequest(csr);
        subjectName = certReq.getSubject();
        C = subjectName.getRDNs(BCStyle.C)[0];
        assertEquals(MEXICO, C.getFirst().getValue().toString());

        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_JP_1);
        csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        certReq = new PKCS10CertificationRequest(csr);
        subjectName = certReq.getSubject();
        C = subjectName.getRDNs(BCStyle.C)[0];
        assertEquals(JAPAN, C.getFirst().getValue().toString());

        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_JP_0);
        csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        certReq = new PKCS10CertificationRequest(csr);
        subjectName = certReq.getSubject();
        C = subjectName.getRDNs(BCStyle.C)[0];
        assertEquals(JAPAN, C.getFirst().getValue().toString());

        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_JP_6);
        csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        certReq = new PKCS10CertificationRequest(csr);
        subjectName = certReq.getSubject();
        C = subjectName.getRDNs(BCStyle.C)[0];
        assertEquals(JAPAN, C.getFirst().getValue().toString());

        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_TH_7);
        csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        certReq = new PKCS10CertificationRequest(csr);
        subjectName = certReq.getSubject();
        C = subjectName.getRDNs(BCStyle.C)[0];
        assertEquals(THAILAND, C.getFirst().getValue().toString());

        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_TH_P);
        csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        certReq = new PKCS10CertificationRequest(csr);
        subjectName = certReq.getSubject();
        C = subjectName.getRDNs(BCStyle.C)[0];
        assertEquals(THAILAND, C.getFirst().getValue().toString());

        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_TH_R);
        csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        certReq = new PKCS10CertificationRequest(csr);
        subjectName = certReq.getSubject();
        C = subjectName.getRDNs(BCStyle.C)[0];
        assertEquals(THAILAND, C.getFirst().getValue().toString());

        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_TH_U);
        csr = mEcuCertDiagManager.exportCSR(CSRType.DER);
        certReq = new PKCS10CertificationRequest(csr);
        subjectName = certReq.getSubject();
        C = subjectName.getRDNs(BCStyle.C)[0];
        assertEquals(THAILAND, C.getFirst().getValue().toString());
    }

    @Test
    public void getECUCertStatusNeverDownloaded() throws IOException, RemoteException {
        mEcuCertTestManager.resetInstallState();
        Log.d(TAG, "getECUCertStatusNeverDownloaded. start.");
        long start = System.currentTimeMillis();
        assertEquals(0, mEcuCertTestManager.getECUCertStatus());
        long end = System.currentTimeMillis();
        Log.d(TAG, "getECUCertStatusNeverDownloaded. finish. result: " + (end - start) + " ms");
    }

    @Test
    public void getECUCertStatusDownloadedAndInstalled() throws Exception {
        mEcuCertTestManager.resetInstallState();
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "getECUCertStatusDownloadedInstalled. start.");
        long start = System.currentTimeMillis();
        assertEquals(
                CERTIFICATE_VALIDATION_SUCCESS,
                mEcuCertDiagManager.importCertificate(readCert("ecuLeafCert.pem").getBytes()));
        assertEquals(1, mEcuCertTestManager.getECUCertStatus());
        long end = System.currentTimeMillis();
        Log.d(TAG, "getECUCertStatusDownloadedInstalled. finish. result: " + (end - start) + " ms");
    }

    @Test
    public void getECUCertStatusCertificateCorrupted() throws Exception {
        mEcuCertTestManager.resetInstallState();
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "getECUCertStatusCertificateCorrupted. start.");
        long start = System.currentTimeMillis();
        byte[] cert = readCert("ecuLeafCert.pem").getBytes();
        cert[0] = 0x0;
        cert[55] = 0x0;
        assertNotEquals(
                CERTIFICATE_VALIDATION_SUCCESS, mEcuCertDiagManager.importCertificate(cert));
        assertEquals(0, mEcuCertTestManager.getECUCertStatus());
        long end = System.currentTimeMillis();
        Log.d(
                TAG,
                "getECUCertStatusCertificateCorrupted. finish. result: " + (end - start) + " ms");
    }

    @Test
    public void getECUCertStatusKeyInvalid() throws Exception {
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "getECUCertStatusKeyInvalid. start.");
        long start = System.currentTimeMillis();
        assertEquals(3, mEcuCertTestManager.getECUCertStatus());
        long end = System.currentTimeMillis();
        Log.d(TAG, "getECUCertStatusKeyInvalid. finish. result: " + (end - start) + " ms");
    }

    @Test
    public void getECUCertStatusCertInvalid() throws Exception {
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "getECUCertStatusCertInvalid. start.");
        long start = System.currentTimeMillis();
        assertEquals(4, mEcuCertTestManager.getECUCertStatus());
        long end = System.currentTimeMillis();
        Log.d(TAG, "getECUCertStatusCertInvalid. finish. result: " + (end - start) + " ms");
    }

    @Test
    public void resetInstallState() throws Exception {
        mEcuCertTestManager.resetInstallState();
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "resetInstallState. start.");
        long start = System.currentTimeMillis();
        assertEquals(
                CERTIFICATE_VALIDATION_SUCCESS,
                mEcuCertDiagManager.importCertificate(readCert("ecuLeafCert.pem").getBytes()));
        assertEquals(true, mEcuCertTestManager.resetInstallState());
        assertEquals(0, mEcuCertTestManager.getECUCertStatus());
        long end = System.currentTimeMillis();
        Log.d(TAG, "resetInstallState. finish. result: " + (end - start) + " ms");
    }

    @Test
    public void importValidCertificateThenCorrupted() throws Exception {
        mEcuCertTestManager.resetInstallState();
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "importCertificate. start.");
        long start = System.currentTimeMillis();
        assertEquals(
                CERTIFICATE_VALIDATION_SUCCESS,
                mEcuCertDiagManager.importCertificate(readCert("ecuLeafCert.pem").getBytes()));
        assertEquals(1, mEcuCertTestManager.getECUCertStatus());
        byte[] cert = readCert("ecuLeafCert.pem").getBytes();
        cert[0] = 0x0;
        cert[55] = 0x0;
        assertNotEquals(
                CERTIFICATE_VALIDATION_SUCCESS, mEcuCertDiagManager.importCertificate(cert));
        assertEquals(1, mEcuCertTestManager.getECUCertStatus());
        long end = System.currentTimeMillis();
        Log.d(TAG, "importCertificate. finish. result: " + (end - start) + " ms");
    }

    @Test
    public void importCorruptedCertificate() throws Exception {
        mEcuCertTestManager.resetInstallState();
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "importCertificateCertificateCorrupted. start.");
        byte[] cert = readCert("ecuLeafCert.pem").getBytes();
        cert[0] = 0x0;
        cert[55] = 0x0;
        long start = System.currentTimeMillis();
        assertNotEquals(
                CERTIFICATE_VALIDATION_SUCCESS, mEcuCertDiagManager.importCertificate(cert));
        assertEquals(0, mEcuCertTestManager.getECUCertStatus());
        long end = System.currentTimeMillis();
        Log.d(
                TAG,
                "importCertificateCertificateCorrupted. finish. result: " + (end - start) + " ms");
    }

    @Test
    public void exportCertificate() throws Exception {
        mEcuCertTestManager.resetInstallState();
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "exportCertificate. start.");
        long start = System.currentTimeMillis();
        assertEquals(
                CERTIFICATE_VALIDATION_SUCCESS,
                mEcuCertDiagManager.importCertificate(readCert("ecuLeafCert.pem").getBytes()));
        assertEquals(1, mEcuCertTestManager.getECUCertStatus());
        assertNotEquals(0, mEcuCertDiagManager.exportCertificate().length);
        long end = System.currentTimeMillis();
        Log.d(TAG, "exportCertificate. finish. result: " + (end - start) + " ms");
    }

    @Test
    public void exportCertificateErrorFlow() throws Exception {
        mEcuCertTestManager.resetInstallState();
        mVehicleConfigManager.setString("ECUSERIALNUMBER", SERIAL_NUMBER_VALID);
        Log.d(TAG, "exportCertificateErrorFlow. start.");
        long start = System.currentTimeMillis();
        assertNotEquals(
                CERTIFICATE_VALIDATION_SUCCESS,
                mEcuCertDiagManager.importCertificate("test".getBytes()));
        assertEquals(0, mEcuCertTestManager.getECUCertStatus());
        assertEquals(0, mEcuCertDiagManager.exportCertificate().length);
        long end = System.currentTimeMillis();
        Log.d(TAG, "exportCertificateErrorFlow. finish. result: " + (end - start) + " ms");
    }

    private void connectToECUCertService() {
        IBinder binder = ExtSrvManager.getInstance().getService(ECUCERT_SERVICE);
        if (binder != null) {
            ECUCertDiagServiceManager.setBinder(binder);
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

    private void writeDataToFile(String fileName, byte[] data) throws IOException {
        FileOutputStream outputStream = new FileOutputStream(fileName);
        outputStream.write(data);
        outputStream.close();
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
