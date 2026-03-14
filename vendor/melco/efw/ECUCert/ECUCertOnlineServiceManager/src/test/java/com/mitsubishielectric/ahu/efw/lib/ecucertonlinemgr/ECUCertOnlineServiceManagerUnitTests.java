/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertonlinemgr;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.IECUCertService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IECUCertService.Stub.class})
public class ECUCertOnlineServiceManagerUnitTests {
    ECUCertOnlineServiceManager mECUCertOnlineServiceManager;
    @Mock IBinder mIBinder;
    @Mock IECUCertService mIECUCertService;

    @Before
    public void init() {
        mockStatic(IECUCertService.Stub.class);
        Whitebox.setInternalState(ECUCertOnlineServiceManager.class, "sInstance", (Object[]) null);
    }

    @Test(expected = IllegalStateException.class)
    public void ECUCertOnlineServiceManagerExceptionServiceNull() {
        ECUCertOnlineServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(null);
        mECUCertOnlineServiceManager = ECUCertOnlineServiceManager.getInstance();
    }

    @Test
    public void ECUCertOnlineServiceManagerExceptionServiceNotNull() {
        ECUCertOnlineServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        mECUCertOnlineServiceManager = ECUCertOnlineServiceManager.getInstance();
        mECUCertOnlineServiceManager = ECUCertOnlineServiceManager.getInstance();
    }

    @Test(expected = IllegalStateException.class)
    public void ECUCertOnlineServiceManagerExceptionIBinderNull() {
        Whitebox.setInternalState(ECUCertOnlineServiceManager.class, "sIBinder", (Object[]) null);
        mECUCertOnlineServiceManager = ECUCertOnlineServiceManager.getInstance();
    }

    @Test
    public void importCertChain() throws RemoteException {
        CertificateChain certChain = mock(CertificateChain.class);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        ECUCertOnlineServiceManager.setBinder(mIBinder);
        mECUCertOnlineServiceManager = ECUCertOnlineServiceManager.getInstance();
        when(mIECUCertService.importCertChain(certChain))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        assertEquals(
                DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS,
                mECUCertOnlineServiceManager.importCertChain(certChain));
    }

    @Test
    public void getECUIdentityNumber() throws RemoteException {
        String result = "test";
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        ECUCertOnlineServiceManager.setBinder(mIBinder);
        mECUCertOnlineServiceManager = ECUCertOnlineServiceManager.getInstance();
        when(mIECUCertService.getECUIdentityNumber()).thenReturn(result);
        assertEquals(result, mECUCertOnlineServiceManager.getECUIdentityNumber());
    }

    @Test
    public void getInstallationStatus() throws RemoteException {
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        ECUCertOnlineServiceManager.setBinder(mIBinder);
        mECUCertOnlineServiceManager = ECUCertOnlineServiceManager.getInstance();
        when(mIECUCertService.getInstallationStatus())
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        assertEquals(
                CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED,
                mECUCertOnlineServiceManager.getInstallationStatus());
    }

    @Test
    public void raiseDTC() throws RemoteException {
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        ECUCertOnlineServiceManager.setBinder(mIBinder);
        mECUCertOnlineServiceManager = ECUCertOnlineServiceManager.getInstance();
        when(mIECUCertService.raiseDTC()).thenReturn(true);
        assertEquals(true, mECUCertOnlineServiceManager.raiseDTC());
    }
}
