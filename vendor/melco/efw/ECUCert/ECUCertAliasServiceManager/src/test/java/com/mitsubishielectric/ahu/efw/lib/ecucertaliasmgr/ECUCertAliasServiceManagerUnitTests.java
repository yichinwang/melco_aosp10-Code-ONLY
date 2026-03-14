/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertaliasmgr;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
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
public class ECUCertAliasServiceManagerUnitTests {
    ECUCertAliasServiceManager mECUCertAliasServiceManager;
    @Mock IBinder mIBinder;
    @Mock IECUCertService mIECUCertService;

    @Before
    public void init() {
        mockStatic(IECUCertService.Stub.class);
        Whitebox.setInternalState(ECUCertAliasServiceManager.class, "sInstance", (Object[]) null);
    }

    @Test
    public void getKeyAlias() throws RemoteException {
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        ECUCertAliasServiceManager.setBinder(mIBinder);
        mECUCertAliasServiceManager = ECUCertAliasServiceManager.getInstance();
        String result = "test";
        when(mIECUCertService.getKeyAlias("test")).thenReturn(result);
        assertEquals(result, mECUCertAliasServiceManager.getKeyAlias("test"));
    }

    @Test(expected = IllegalStateException.class)
    public void ECUCertAliasServiceManagerExceptionServiceNull() {
        ECUCertAliasServiceManager.setBinder(mIBinder);
        mECUCertAliasServiceManager = ECUCertAliasServiceManager.getInstance();
    }

    @Test
    public void ECUCertAliasServiceManagerExceptionServiceNotNull() {
        when(IECUCertService.Stub.asInterface(mIBinder)).thenReturn(mIECUCertService);
        ECUCertAliasServiceManager.setBinder(mIBinder);
        mECUCertAliasServiceManager = ECUCertAliasServiceManager.getInstance();
        mECUCertAliasServiceManager = ECUCertAliasServiceManager.getInstance();
    }

    @Test(expected = IllegalStateException.class)
    public void ECUCertDiagServiceManagerExceptionIBinderNull() {
        Whitebox.setInternalState(ECUCertAliasServiceManager.class, "sIBinder", (Object[]) null);
        mECUCertAliasServiceManager = ECUCertAliasServiceManager.getInstance();
    }
}
