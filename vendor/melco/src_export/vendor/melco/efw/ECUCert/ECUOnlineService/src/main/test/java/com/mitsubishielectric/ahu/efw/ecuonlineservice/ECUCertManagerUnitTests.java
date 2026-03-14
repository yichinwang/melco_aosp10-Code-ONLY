/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertonlinemgr.ECUCertOnlineServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ECUCertOnlineServiceManager.class, CertChainInstallStatus.class})
public class ECUCertManagerUnitTests {
    private ECUCertManager ecuCertManager;
    @Mock private ECUCertOnlineServiceManager mOnlineManager;
    @Mock private CertChainInstallStatus mCertChainInstallStatus;

    @Before
    public void init() {
        mockStatic(ECUCertOnlineServiceManager.class);
        IBinder binder = mock(IBinder.class);
        when(ECUCertOnlineServiceManager.getInstance()).thenReturn(mOnlineManager);
        ecuCertManager = new ECUCertManager();
        ecuCertManager.setECUCertOnlineServiceManagerBinder(binder);
    }

    @Test
    public void importEcuCert() throws RemoteException {
        CertificateChain certChain = mock(CertificateChain.class);
        when(mOnlineManager.importCertChain(certChain))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        assertEquals(
                DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS,
                ecuCertManager.importEcuCert(certChain));
    }

    @Test
    public void importEcuCertImportEcuCertException() throws RemoteException {
        CertificateChain certChain = mock(CertificateChain.class);
        when(mOnlineManager.importCertChain(certChain)).thenThrow(RemoteException.class);
        assertEquals(null, ecuCertManager.importEcuCert(certChain));
    }

    @Test
    public void getSerialNumber() throws RemoteException {
        String retVal = "test";
        when(mOnlineManager.getECUIdentityNumber()).thenReturn(retVal);
        assertEquals(retVal, ecuCertManager.getSerialNumber());
    }

    @Test
    public void getSerialNumberGetSerialNumberException() throws RemoteException {
        when(mOnlineManager.getECUIdentityNumber()).thenThrow(RemoteException.class);
        assertEquals(null, ecuCertManager.getSerialNumber());
    }

    @Test
    public void getEcuCertStatus() throws RemoteException {
        when(mOnlineManager.getInstallationStatus()).thenReturn(mCertChainInstallStatus);
        assertEquals(mCertChainInstallStatus, ecuCertManager.getEcuCertStatus());
    }

    @Test
    public void getEcuCertStatusException() throws RemoteException {
        when(mOnlineManager.getInstallationStatus()).thenThrow(RemoteException.class);
        assertEquals(null, ecuCertManager.getEcuCertStatus());
    }

    @Test
    public void raiseDTC() throws RemoteException {
        when(mOnlineManager.raiseDTC()).thenReturn(true);
        assertEquals(true, ecuCertManager.raiseDTC());
    }

    @Test
    public void raiseDTCException() throws RemoteException {
        when(mOnlineManager.raiseDTC()).thenThrow(RemoteException.class);
        assertEquals(false, ecuCertManager.raiseDTC());
    }
}
