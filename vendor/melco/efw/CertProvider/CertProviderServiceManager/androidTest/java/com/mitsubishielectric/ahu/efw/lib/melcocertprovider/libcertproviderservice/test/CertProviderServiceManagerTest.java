/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.test;

import static android.content.Context.BIND_AUTO_CREATE;
import static android.support.test.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.AssetManager;
import android.os.IBinder;
import android.support.test.runner.AndroidJUnit4;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertProviderServiceManager;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertificateVerificationStatus;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.ConfigType;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/*
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public final class CertProviderServiceManagerTest {
    private static final String TAG = "MelcoCertProviderTest";

    private static final String fotaMcpuCertFileName = "fotaMcpuCert.pem";
    private static final String fotaMcpuCertBrokenFileName = "fotaMcpuCertBroken.pem";
    private static final String fotaVcpuCertFileName = "fotaVcpuCert.pem";
    private static final String samCertFileName = "samCert.pem";
    private static final String ecuLeafCertFileName = "ecuLeafCert.pem";
    private static final String ecuCa1CertFileName = "ecuCaOneCert.pem";
    private static final String ecuCa1CertBrokenFileName = "ecuCaOneCertBroken.pem";
    private static final String ecuCa2CertFileName = "ecuCaTwoCert.pem";
    private static final String k2CertFileName = "kTwoCert.pem";
    private static final String k3aCertFileName = "kThreeACert.pem";
    private static final String k3bCertFileName = "kThreeBCert.pem";
    private static final String k3cCertFileName = "kThreeCCert.pem";

    private static final String ecuSelfSignedChainLeafFileName = "ecuSelfSignedChainLeaf.pem";
    private static final String ecuSelfSignedChainCaOneFileName = "ecuSelfSignedChainCaOne.pem";
    private static final String ecuSelfSignedChainCaTwoFileName = "ecuSelfSignedChainCaTwo.pem";
    private static final String ecuSelfSignedChainCaRootFileName = "ecuSelfSignedChainCaRoot.pem";

    private ServiceConnection mServiceConnection;
    private final Lock mLock = new ReentrantLock();
    private final Condition mConnected = mLock.newCondition();

    private static byte[] readCert(String certName) throws Exception {
        AssetManager am = getInstrumentation().getContext().getAssets();
        InputStream is = am.open(certName);
        byte[] data = new byte[is.available()];
        is.read(data);
        return data;
    }

    @Before
    public void setUp() throws Exception {
        connectToEsm();
    }

    @After
    public void tearDown() {
        getInstrumentation().getContext().unbindService(mServiceConnection);
    }

    @Test
    public void fotaMcpuCertTestNormalFlow() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.FOTA_MCPU);
        CertificateVerificationStatus res =
                mCertProvider.verifyCertificate(readCert(fotaMcpuCertFileName));
        Log.i(TAG, "Fota MCPU certificate verification  = " + res);
        assertEquals(CertificateVerificationStatus.OK, res);
    }

    @Test
    public void fotaMcpuCertTestBrokenCert() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.FOTA_MCPU);
        CertificateVerificationStatus res =
                mCertProvider.verifyCertificate(readCert(fotaMcpuCertBrokenFileName));
        Log.i(TAG, "Fota MCPU certificate verification broken = " + res);
        assertEquals(CertificateVerificationStatus.INTERNAL_ERROR, res);
    }

    @Test
    public void fotaVcpuCertTestNormalFlow() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.FOTA_VCPU);
        CertificateVerificationStatus res =
                mCertProvider.verifyCertificate(readCert(fotaVcpuCertFileName));
        Log.i(TAG, "Fota VCPU certificate verification  = " + res);
        assertEquals(CertificateVerificationStatus.OK, res);
    }

    @Test
    public void samCertTestNormalFlow() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.SAM);
        CertificateVerificationStatus res =
                mCertProvider.verifyCertificate(readCert(samCertFileName));
        Log.i(TAG, "SAM certificate verification  = " + res);
        assertEquals(CertificateVerificationStatus.OK, res);
    }

    @Test
    public void ecuCertTestNormalFlow() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.ECU);
        mCertProvider.setSubjectName(
                getInstrumentation()
                        .getContext()
                        .getResources()
                        .getString(
                                com.mitsubishielectric
                                        .ahu
                                        .efw
                                        .lib
                                        .melcocertprovider
                                        .libcertproviderservice
                                        .test
                                        .R
                                        .string
                                        .ecuSubjectName));

        mCertProvider.addCertToChain(readCert(ecuCa1CertFileName));
        mCertProvider.addCertToChain(readCert(ecuCa2CertFileName));

        CertificateVerificationStatus res =
                mCertProvider.verifyCertificate(readCert(ecuLeafCertFileName));
        Log.i(TAG, "ECU certificate verification  = " + res);
        assertEquals(CertificateVerificationStatus.OK, res);
    }

    @Test
    public void ecuCertTestBrokenChainCert() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.ECU);
        mCertProvider.setSubjectName(
                getInstrumentation()
                        .getContext()
                        .getResources()
                        .getString(
                                com.mitsubishielectric
                                        .ahu
                                        .efw
                                        .lib
                                        .melcocertprovider
                                        .libcertproviderservice
                                        .test
                                        .R
                                        .string
                                        .ecuSubjectName));

        mCertProvider.addCertToChain(readCert(ecuCa1CertBrokenFileName));
        mCertProvider.addCertToChain(readCert(ecuCa2CertFileName));

        CertificateVerificationStatus res =
                mCertProvider.verifyCertificate(readCert(ecuLeafCertFileName));
        Log.i(TAG, "ECU certificate verification broken chain = " + res);
        assertNotEquals(CertificateVerificationStatus.OK, res);
    }

    @Test
    public void ecuCertTestSelfSignedChain() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.ECU);
        mCertProvider.setSubjectName(
                getInstrumentation()
                        .getContext()
                        .getResources()
                        .getString(
                                com.mitsubishielectric
                                        .ahu
                                        .efw
                                        .lib
                                        .melcocertprovider
                                        .libcertproviderservice
                                        .test
                                        .R
                                        .string
                                        .ecuSelfSignedSubjectName));

        mCertProvider.addCertToChain(readCert(ecuSelfSignedChainCaOneFileName));
        mCertProvider.addCertToChain(readCert(ecuSelfSignedChainCaTwoFileName));
        mCertProvider.addCertToChain(readCert(ecuSelfSignedChainCaRootFileName));

        CertificateVerificationStatus res =
                mCertProvider.verifyCertificate(readCert(ecuSelfSignedChainLeafFileName));
        Log.i(TAG, "ECU certificate chain self signed verification  = " + res);
        assertNotEquals(CertificateVerificationStatus.OK, res);
    }

    @Test
    public void secondPartyLevelTwoCertTestNormalFlow() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.SECOND_PARTY);
        CertificateVerificationStatus res =
                mCertProvider.verifyCertificate(readCert(k2CertFileName));
        Log.i(TAG, "K2 certificate verification  = " + res);
        assertEquals(CertificateVerificationStatus.OK, res);
    }

    @Test
    public void secondPartyLevelThreeCertATestNormalFlow() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.SECOND_PARTY);
        CertificateVerificationStatus res =
                mCertProvider.verifyCertificate(readCert(k3aCertFileName));
        Log.i(TAG, "K3A certificate verification  = " + res);
        assertEquals(CertificateVerificationStatus.OK, res);
    }

    @Test
    public void secondPartyLevelThreeCertBTestNormalFlow() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.SECOND_PARTY);
        CertificateVerificationStatus res =
                mCertProvider.verifyCertificate(readCert(k3bCertFileName));
        Log.i(TAG, "K3B certificate verification  = " + res);
        assertEquals(CertificateVerificationStatus.OK, res);
    }

    @Test
    public void secondPartyLevelThreeCertCTestNormalFlow() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.SECOND_PARTY);
        CertificateVerificationStatus res =
                mCertProvider.verifyCertificate(readCert(k3cCertFileName));
        Log.i(TAG, "K3C certificate verification  = " + res);
        assertEquals(CertificateVerificationStatus.OK, res);
    }

    @Test
    public void fotaMcpuCertVerifyStressTest() throws Exception {
        CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
        mCertProvider.init(ConfigType.FOTA_MCPU);
        for (int i = 0; i < 1000; i++) {
            CertificateVerificationStatus res =
                    mCertProvider.verifyCertificate(readCert(fotaMcpuCertFileName));
            Log.i(TAG, "Fota MCPU certificate verification  = " + res);
            assertEquals(CertificateVerificationStatus.OK, res);
        }
    }

    @Test
    public void fotaMcpuCertStressTest() throws Exception {
        for (int i = 0; i < 1000; i++) {
            CertProviderServiceManager mCertProvider = new CertProviderServiceManager();
            mCertProvider.init(ConfigType.FOTA_MCPU);
            CertificateVerificationStatus res =
                    mCertProvider.verifyCertificate(readCert(fotaMcpuCertFileName));
            Log.i(TAG, "Fota MCPU certificate verification  = " + res);
            assertEquals(CertificateVerificationStatus.OK, res);
        }
    }

    @Test
    public void fotaMcpuVcpuVerifyCertStressTest() throws Exception {
        CertProviderServiceManager mCertMcpuProvider = new CertProviderServiceManager();
        CertProviderServiceManager mCertVcpuProvider = new CertProviderServiceManager();
        mCertMcpuProvider.init(ConfigType.FOTA_MCPU);
        mCertVcpuProvider.init(ConfigType.FOTA_VCPU);
        for (int i = 0; i < 1000; i++) {
            CertificateVerificationStatus res =
                    mCertMcpuProvider.verifyCertificate(readCert(fotaMcpuCertFileName));
            Log.i(TAG, "Fota MCPU certificate verification  = " + res);
            assertEquals(CertificateVerificationStatus.OK, res);

            res = mCertVcpuProvider.verifyCertificate(readCert(fotaVcpuCertFileName));
            Log.i(TAG, "Fota VCPU certificate verification  = " + res);
            assertEquals(CertificateVerificationStatus.OK, res);
        }
    }

    @Test
    public void fotaMcpuVcpuCertStressTest() throws Exception {
        for (int i = 0; i < 1000; i++) {
            CertProviderServiceManager mCertMcpuProvider = new CertProviderServiceManager();
            CertProviderServiceManager mCertVcpuProvider = new CertProviderServiceManager();
            mCertMcpuProvider.init(ConfigType.FOTA_MCPU);
            mCertVcpuProvider.init(ConfigType.FOTA_VCPU);
            CertificateVerificationStatus res =
                    mCertMcpuProvider.verifyCertificate(readCert(fotaMcpuCertFileName));
            Log.i(TAG, "Fota MCPU certificate verification  = " + res);
            assertEquals(CertificateVerificationStatus.OK, res);

            res = mCertVcpuProvider.verifyCertificate(readCert(fotaVcpuCertFileName));
            Log.i(TAG, "Fota VCPU certificate verification  = " + res);
            assertEquals(CertificateVerificationStatus.OK, res);
        }
    }

    private void connectToEsm() throws Exception {
        mLock.lock();
        try {
            Intent intent = new Intent();
            intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);

            mServiceConnection =
                    new ServiceConnection() {
                        public void onServiceConnected(ComponentName name, IBinder binder) {
                            mLock.lock();
                            try {
                                if (binder != null) {
                                    ExtSrvManager.setBinder(binder);
                                    Log.i(TAG, "Connected to ECM");
                                    connectToCertProviderService();
                                    mConnected.signal();
                                }
                            } finally {
                                mLock.unlock();
                            }
                        }

                        public void onServiceDisconnected(ComponentName name) {}
                    };
            getInstrumentation()
                    .getContext()
                    .bindService(intent, mServiceConnection, BIND_AUTO_CREATE);
            mConnected.await(1, TimeUnit.MINUTES);
        } finally {
            mLock.unlock();
        }
    }

    private void connectToCertProviderService() {
        IBinder binder = ExtSrvManager.getInstance().getService(Const.CERTPROVIDER_SERVICE);
        if (binder != null) {
            CertProviderServiceManager.setBinder(binder);
            Log.i(TAG, "Connected to CERT PROVIDER SERVICE");
        } else {
            Log.e(TAG, "Could not connect to CERT PROVIDER SERVICE");
        }
    }
}
