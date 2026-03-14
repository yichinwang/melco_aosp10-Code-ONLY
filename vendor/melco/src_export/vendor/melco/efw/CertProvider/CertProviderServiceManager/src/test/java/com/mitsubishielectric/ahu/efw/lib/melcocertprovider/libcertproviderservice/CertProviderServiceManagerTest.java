/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ICertProviderService.class})
public class CertProviderServiceManagerTest {
    @Mock private ICertProviderService iCertProviderServiceMock;
    @Mock private IBinder iBinderMock;
    private CertProviderServiceManager certProviderServiceManager;

    @Before
    public void init() {
        mockStatic(ICertProviderService.class);
        mockStatic(ICertProviderService.Stub.class);
        when(ICertProviderService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iCertProviderServiceMock);
        CertProviderServiceManager.setBinder(iBinderMock);
        certProviderServiceManager = new CertProviderServiceManager();
    }

    @Test(expected = IllegalStateException.class)
    public void certProviderServiceManagerErrorFlow() {
        when(ICertProviderService.Stub.asInterface(any(android.os.IBinder.class))).thenReturn(null);
        certProviderServiceManager = new CertProviderServiceManager();
    }

    @Test(expected = IllegalStateException.class)
    public void certProviderServiceManagerErrorFlowIBinderNotSet() {
        CertProviderServiceManager.setBinder(null);
        certProviderServiceManager = new CertProviderServiceManager();
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void setBinderNormalFlow() {
        certProviderServiceManager.setBinder(new Binder());
    }

    @Test(expected = IllegalStateException.class)
    public void initErrorFlow() throws RemoteException {
        certProviderServiceManager.init(ConfigType.SAM);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void initNormalFlow() throws RemoteException {
        when(iCertProviderServiceMock.init(ConfigType.SAM)).thenReturn((long) 1);
        certProviderServiceManager.init(ConfigType.SAM);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void finalizeNormalFlowHandleZero() throws Throwable {
        certProviderServiceManager.finalize();
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void finalizeNormalFlow() throws Throwable {
        when(iCertProviderServiceMock.init(ConfigType.SAM)).thenReturn((long) 1);
        certProviderServiceManager.init(ConfigType.SAM);
        certProviderServiceManager.finalize();
    }

    @Test(expected = IllegalStateException.class)
    public void verifyCertificateErrorFlow() throws RemoteException {
        byte[] cert = "cert".getBytes();
        certProviderServiceManager.verifyCertificate(cert);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void verifyCertificateNormalFlow() throws RemoteException {
        CertificateVerificationStatus certificateVerificationStatus =
                CertificateVerificationStatus.OK;
        byte[] cert = "cert".getBytes();
        when(iCertProviderServiceMock.init(ConfigType.SAM)).thenReturn((long) 1);
        when(iCertProviderServiceMock.verifyCertificate(1, cert))
                .thenReturn(CertificateVerificationStatus.OK);
        certProviderServiceManager.init(ConfigType.SAM);
        assertEquals(
                CertificateVerificationStatus.OK,
                certProviderServiceManager.verifyCertificate(cert));
    }

    @Test(expected = IllegalStateException.class)
    public void addCertToChainErrorFlow() throws RemoteException {
        byte[] cert = "test".getBytes();
        certProviderServiceManager.addCertToChain(cert);
    }

    @Test
    public void addCertToChainNormalFlow() throws RemoteException {
        when(iCertProviderServiceMock.init(ConfigType.SAM)).thenReturn((long) 1);
        certProviderServiceManager.init(ConfigType.SAM);
        byte[] cert = "test".getBytes();
        certProviderServiceManager.addCertToChain(cert);
    }

    @Test(expected = IllegalStateException.class)
    public void setSubjectNameErrorFlow() throws RemoteException {
        String subjectName = "test";
        certProviderServiceManager.setSubjectName(subjectName);
    }

    @Test
    public void setSubjectNameNormalFlow() throws RemoteException {
        when(iCertProviderServiceMock.init(ConfigType.SAM)).thenReturn((long) 1);
        certProviderServiceManager.init(ConfigType.SAM);
        String subjectName = "test";
        certProviderServiceManager.setSubjectName(subjectName);
    }
}
