/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CERTPROVIDER_SERVICE;
import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertProviderServiceManager;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertificateVerificationStatus;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.ConfigType;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtSrvManager.class, MelcoCertProvider.class, CertProviderServiceManager.class})
public class MelcoCertProviderUnitTest {
    private MelcoCertProvider melcoCertProvider;
    @Mock private ExtSrvManager mExtSrvManagerMock;
    @Mock private CertificateChain certChain;
    @Mock private CertProviderServiceManager mCertProviderServiceManager;
    @Mock private IBinder mIBinder;
    String subjectName;

    @Before
    public void init() throws Exception {
        mockStatic(ExtSrvManager.class);
        mockStatic(CertProviderServiceManager.class);
        whenNew(CertProviderServiceManager.class)
                .withNoArguments()
                .thenReturn(mCertProviderServiceManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);
        when(mExtSrvManagerMock.getService(CERTPROVIDER_SERVICE)).thenReturn(mIBinder);
        melcoCertProvider = new MelcoCertProvider();
    }

    @Test
    public void verifyCertChain() throws RemoteException {
        List<byte[]> certChainList = new ArrayList<>();
        certChainList.add("test".getBytes());
        certChainList.add("test".getBytes());
        when(certChain.getData()).thenReturn(certChainList);
        when(mCertProviderServiceManager.setSubjectName(subjectName)).thenReturn(Boolean.TRUE);
        suppress(method(CertProviderServiceManager.class, "init", ConfigType.class));
        when(mCertProviderServiceManager.verifyCertificate(certChainList.get(0)))
                .thenReturn(CertificateVerificationStatus.OK);
        assertEquals(
                DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS,
                melcoCertProvider.verifyCertChain(subjectName, certChain));
    }

    @Test
    public void verifyCertChainIllegalStateException() throws RemoteException {
        List<byte[]> certChainList = new ArrayList<>();
        certChainList.add("test".getBytes());
        certChainList.add("test".getBytes());
        suppress(method(CertProviderServiceManager.class, "init", ConfigType.class));
        doThrow(new IllegalStateException()).when(mCertProviderServiceManager).init(ConfigType.ECU);
        assertEquals(
                DetailErrorCode.INTERNAL_ERROR,
                melcoCertProvider.verifyCertChain(subjectName, certChain));
    }

    @Test
    public void verifyCertChainExtSrvManagerNull() throws RemoteException {
        when(ExtSrvManager.getInstance()).thenReturn(null);
        List<byte[]> certChainList = new ArrayList<>();
        certChainList.add("test".getBytes());
        certChainList.add("test".getBytes());
        suppress(method(CertProviderServiceManager.class, "init", ConfigType.class));
        doThrow(new IllegalStateException()).when(mCertProviderServiceManager).init(ConfigType.ECU);
        assertEquals(
                DetailErrorCode.INTERNAL_ERROR,
                melcoCertProvider.verifyCertChain(subjectName, certChain));
    }
}
