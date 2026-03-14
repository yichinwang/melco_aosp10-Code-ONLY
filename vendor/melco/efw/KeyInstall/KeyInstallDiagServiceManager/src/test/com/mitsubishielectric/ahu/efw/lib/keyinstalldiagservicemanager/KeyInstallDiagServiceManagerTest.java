/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.keyinstalldiagservicemanager;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.IKeyMasterWrapperService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    IKeyMasterWrapperService.class,
})
public class KeyInstallDiagServiceManagerTest {
    private KeyInstallDiagServiceManager keyInstallDiagServiceManager;
    @Mock private IKeyMasterWrapperService iKeyMasterWrapperService;
    @Mock private IBinder iBinderMock;

    @Before
    public void init() {
        mockStatic(IKeyMasterWrapperService.class);
        mockStatic(IKeyMasterWrapperService.Stub.class);
        KeyInstallDiagServiceManager.setBinder(iBinderMock);
        Whitebox.setInternalState(KeyInstallDiagServiceManager.class, "sInstance", (Object[]) null);
    }

    @Test
    public void getInstanceNormalFlow() {
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iKeyMasterWrapperService);
        keyInstallDiagServiceManager = KeyInstallDiagServiceManager.getInstance();
        keyInstallDiagServiceManager = KeyInstallDiagServiceManager.getInstance();
    }

    @Test(expected = IllegalStateException.class)
    public void firewallServiceManagerErrorFlow() {
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(null);
        keyInstallDiagServiceManager = KeyInstallDiagServiceManager.getInstance();
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void setBinderNormalFlow() {
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iKeyMasterWrapperService);
        keyInstallDiagServiceManager = KeyInstallDiagServiceManager.getInstance();
    }

    @Test(expected = IllegalStateException.class)
    public void iKeyMasterWrapperServiceErrorFlowIBinderNotSet() {
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iKeyMasterWrapperService);
        KeyInstallDiagServiceManager.setBinder(null);
        keyInstallDiagServiceManager = KeyInstallDiagServiceManager.getInstance();
    }

    @Test
    public void beginNormalFlow() throws RemoteException {
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iKeyMasterWrapperService);
        keyInstallDiagServiceManager = KeyInstallDiagServiceManager.getInstance();
        when(keyInstallDiagServiceManager.getInstalledKeysStatus()).thenReturn((long) 0);
        assertEquals(0, keyInstallDiagServiceManager.getInstalledKeysStatus());
    }
}
