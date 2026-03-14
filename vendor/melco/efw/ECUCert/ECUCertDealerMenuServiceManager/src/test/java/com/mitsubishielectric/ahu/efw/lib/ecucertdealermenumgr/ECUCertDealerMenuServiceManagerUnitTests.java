/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertdealermenumgr;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.ExportDetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.IECUCertService;
import java.io.IOException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IECUCertService.Stub.class})
public class ECUCertDealerMenuServiceManagerUnitTests {
    ECUCertDealerMenuServiceManager mECUCertDealerMenuServiceManager;
    @Mock IBinder mIBinder;
    @Mock IECUCertService mIECUCertService;

    @Before
    public void init() {
        mockStatic(IECUCertService.Stub.class);
        Whitebox.setInternalState(
                ECUCertDealerMenuServiceManager.class, "sInstance", (Object[]) null);
        Whitebox.setInternalState(
                ECUCertDealerMenuServiceManager.class, "sIBinder", (Object[]) null);
    }

    @Test(expected = IllegalStateException.class)
    public void ECUCertDealerMenuServiceManagerExceptionServiceNull() {
        ECUCertDealerMenuServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(null);
        mECUCertDealerMenuServiceManager = ECUCertDealerMenuServiceManager.getInstance();
    }

    @Test
    public void ECUCertDealerMenuServiceManagerExceptionServiceNotNull() {
        ECUCertDealerMenuServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        mECUCertDealerMenuServiceManager = ECUCertDealerMenuServiceManager.getInstance();
        mECUCertDealerMenuServiceManager = ECUCertDealerMenuServiceManager.getInstance();
    }

    @Test(expected = IllegalStateException.class)
    public void ECUCertDealerMenuServiceManagerExceptionIBinderNull() {
        mECUCertDealerMenuServiceManager = ECUCertDealerMenuServiceManager.getInstance();
    }

    @Test
    public void setBinder() {
        ECUCertDealerMenuServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        mECUCertDealerMenuServiceManager = ECUCertDealerMenuServiceManager.getInstance();
        ECUCertDealerMenuServiceManager.setBinder(mIBinder);
    }

    @Test
    public void setBinderServiceNull() {
        ECUCertDealerMenuServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        mECUCertDealerMenuServiceManager = ECUCertDealerMenuServiceManager.getInstance();
        Whitebox.setInternalState(
                ECUCertDealerMenuServiceManager.class, "mService", (Object[]) null);
        ECUCertDealerMenuServiceManager.setBinder(mIBinder);
    }

    @Test
    public void getECUCertStatusNF() throws IOException, RemoteException {
        int status = 1;
        ECUCertDealerMenuServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        mECUCertDealerMenuServiceManager = ECUCertDealerMenuServiceManager.getInstance();
        when(mIECUCertService.getECUCertStatus()).thenReturn(status);
        assertEquals(status, mECUCertDealerMenuServiceManager.getECUCertStatus());
    }

    @Test(expected = IOException.class)
    public void getECUCertStatusIOException() throws IOException, RemoteException {
        ECUCertDealerMenuServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        mECUCertDealerMenuServiceManager = ECUCertDealerMenuServiceManager.getInstance();
        when(mIECUCertService.getECUCertStatus()).thenReturn(5);
        mECUCertDealerMenuServiceManager.getECUCertStatus();
    }

    @Test
    public void importCertificate() throws RemoteException {
        ECUCertDealerMenuServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        when(mIECUCertService.importCertificateFromUSB())
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        mECUCertDealerMenuServiceManager = ECUCertDealerMenuServiceManager.getInstance();
        assertEquals(
                DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS,
                mECUCertDealerMenuServiceManager.importCertificate());
    }

    @Test
    public void exportCertificate() throws RemoteException {
        ECUCertDealerMenuServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        when(mIECUCertService.exportCertificateToUSB())
                .thenReturn(ExportDetailErrorCode.CERTIFICATE_EXPORT_SUCCESS);
        mECUCertDealerMenuServiceManager = ECUCertDealerMenuServiceManager.getInstance();
        assertEquals(
                ExportDetailErrorCode.CERTIFICATE_EXPORT_SUCCESS,
                mECUCertDealerMenuServiceManager.exportCertificate());
    }

    @Test
    public void startDownloading() throws RemoteException {
        ECUCertDealerMenuServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        when(mIECUCertService.downloadCertificate())
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        mECUCertDealerMenuServiceManager = ECUCertDealerMenuServiceManager.getInstance();
        assertEquals(
                DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS,
                mECUCertDealerMenuServiceManager.startDownloading());
    }
}
