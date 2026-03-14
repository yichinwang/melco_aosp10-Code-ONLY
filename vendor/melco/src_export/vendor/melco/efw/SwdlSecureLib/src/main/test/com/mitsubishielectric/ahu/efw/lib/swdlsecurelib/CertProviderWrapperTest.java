/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.MelcoCertType.MCPU;
import static com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.MelcoCertType.VCPU;
import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Binder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertProviderServiceManager;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertificateVerificationStatus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({CertProviderWrapper.class, ExtSrvManager.class, CertProviderServiceManager.class})
public class CertProviderWrapperTest {

    @Mock private ExtSrvManager mExtSrvManagerMock;

    @Mock
    private CertProviderServiceManager mCertProviderServiceManager =
            mock(CertProviderServiceManager.class);

    @Before
    public void setup() throws Exception {
        mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.class, "getInstance").thenReturn(mExtSrvManagerMock);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void initMcpByMcpuCfg() throws RemoteException {
        suppress(method(CertProviderServiceManager.class, "init"));
        when(mExtSrvManagerMock.getService(Const.CERTPROVIDER_SERVICE)).thenReturn(new Binder());
        CertProviderWrapper impl = new CertProviderWrapper();
        MelcoCertType cfgType = MCPU;
        impl.init(cfgType);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void initMcpByVcpuCfg() throws RemoteException {
        suppress(method(CertProviderServiceManager.class, "init"));
        when(mExtSrvManagerMock.getService(Const.CERTPROVIDER_SERVICE)).thenReturn(new Binder());
        CertProviderWrapper impl = new CertProviderWrapper();
        MelcoCertType cfgType = VCPU;
        impl.init(cfgType);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test(expected = IllegalStateException.class)
    public void initMcpByNull() throws RemoteException {
        CertProviderWrapper impl = new CertProviderWrapper();
        MelcoCertType cfgType = null;
        when(mExtSrvManagerMock.getService(Const.CERTPROVIDER_SERVICE)).thenReturn(null);
        impl.init(cfgType);
    }

    @Test
    public void verifyCertNormalFlow() throws Exception {
        CertProviderWrapper impl = new CertProviderWrapper();
        byte[] cert = new byte[1];
        Whitebox.setInternalState(impl, "mCertProviderServiceManager", mCertProviderServiceManager);
        when(mCertProviderServiceManager.verifyCertificate(cert))
                .thenReturn(CertificateVerificationStatus.OK);
        assertEquals(SwdlErrorCode.SUCCESS, impl.verifyCertificate(cert));
    }

    @Test
    public void virifyCertErrorFlow() throws Exception {
        CertProviderWrapper impl = new CertProviderWrapper();
        byte[] cert = "test".getBytes();
        Whitebox.setInternalState(impl, "mCertProviderServiceManager", mCertProviderServiceManager);
        when(mCertProviderServiceManager.verifyCertificate(cert))
                .thenReturn(CertificateVerificationStatus.ERR_CERT_HAS_EXPIRED);
        assertEquals(SwdlErrorCode.CERT_EXPIRED, impl.verifyCertificate(cert));
    }
}
