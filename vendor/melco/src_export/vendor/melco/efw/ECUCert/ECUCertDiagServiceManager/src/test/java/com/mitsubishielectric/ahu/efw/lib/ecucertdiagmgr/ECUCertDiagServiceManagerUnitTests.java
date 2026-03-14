/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertdiagmgr;

import static org.junit.Assert.assertArrayEquals;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CSRType;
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
public class ECUCertDiagServiceManagerUnitTests {
    ECUCertDiagServiceManager mEcuCertDiagServiceManager;
    @Mock IBinder mIBinder;
    @Mock IECUCertService mIECUCertService;

    @Before
    public void init() {
        mockStatic(IECUCertService.Stub.class);
        Whitebox.setInternalState(ECUCertDiagServiceManager.class, "sInstance", (Object[]) null);
    }

    @Test
    public void exportCSR() throws RemoteException {
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        ECUCertDiagServiceManager.setBinder(mIBinder);
        mEcuCertDiagServiceManager = ECUCertDiagServiceManager.getInstance();
        byte[] result = "test".getBytes();
        CSRType type = CSRType.DER;
        when(mIECUCertService.exportCSR(type)).thenReturn(result);
        assertArrayEquals(result, mEcuCertDiagServiceManager.exportCSR(type));
    }

    @Test(expected = IllegalStateException.class)
    public void ECUCertDiagServiceManagerExceptionServiceNull() {
        ECUCertDiagServiceManager.setBinder(mIBinder);
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(null);
        mEcuCertDiagServiceManager = ECUCertDiagServiceManager.getInstance();
    }

    @Test(expected = IllegalStateException.class)
    public void ECUCertDiagServiceManagerExceptionIBinderNull() {
        Whitebox.setInternalState(ECUCertDiagServiceManager.class, "sIBinder", (Object[]) null);
        mEcuCertDiagServiceManager = ECUCertDiagServiceManager.getInstance();
    }

    @Test
    public void ECUCertDiagServiceManagerExceptionServiceNotNull() {
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        ECUCertDiagServiceManager.setBinder(mIBinder);
        mEcuCertDiagServiceManager = ECUCertDiagServiceManager.getInstance();
        mEcuCertDiagServiceManager = ECUCertDiagServiceManager.getInstance();
    }
}
