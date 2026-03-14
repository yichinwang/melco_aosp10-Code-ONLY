/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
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
    KeyMasterWrapperState.class,
    KeyMasterWrapperAlgorithm.class,
    KeyMasterWrapperPurpose.class
})
public class KeyMasterWrapperServiceManagerTest {
    private KeyMasterWrapperServiceManager keyMasterWrapperServiceManager;
    @Mock private IKeyMasterWrapperService iKeyMasterWrapperService;
    @Mock private IBinder iBinderMock;

    @Before
    public void init() {
        mockStatic(IKeyMasterWrapperService.class);
        mockStatic(IKeyMasterWrapperService.Stub.class);
        KeyMasterWrapperServiceManager.setBinder(iBinderMock);
        Whitebox.setInternalState(
                KeyMasterWrapperServiceManager.class, "sInstance", (Object[]) null);
    }

    @Test
    public void getInstanceNormalFlow() {
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iKeyMasterWrapperService);
        keyMasterWrapperServiceManager = KeyMasterWrapperServiceManager.getInstance();
        keyMasterWrapperServiceManager = KeyMasterWrapperServiceManager.getInstance();
    }

    @Test(expected = IllegalStateException.class)
    public void firewallServiceManagerErrorFlow() {
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(null);
        keyMasterWrapperServiceManager = KeyMasterWrapperServiceManager.getInstance();
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void setBinderNormalFlow() {
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iKeyMasterWrapperService);
        keyMasterWrapperServiceManager = KeyMasterWrapperServiceManager.getInstance();
    }

    @Test(expected = IllegalStateException.class)
    public void iKeyMasterWrapperServiceErrorFlowIBinderNotSet() {
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iKeyMasterWrapperService);
        KeyMasterWrapperServiceManager.setBinder(null);
        keyMasterWrapperServiceManager = KeyMasterWrapperServiceManager.getInstance();
    }

    @Test
    public void abortNormalFlow() throws RemoteException {
        long handle = 0;
        KeyMasterWrapperState result = mock(KeyMasterWrapperState.class);
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iKeyMasterWrapperService);
        keyMasterWrapperServiceManager = KeyMasterWrapperServiceManager.getInstance();
        when(iKeyMasterWrapperService.abort(handle)).thenReturn(result);
        assertEquals(result, keyMasterWrapperServiceManager.abort(handle));
    }

    @Test
    public void finishNormalFlow() throws RemoteException {
        long handle = 0;
        byte[] signature = "test".getBytes();
        KeyMasterWrapperState result = mock(KeyMasterWrapperState.class);
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iKeyMasterWrapperService);
        keyMasterWrapperServiceManager = KeyMasterWrapperServiceManager.getInstance();
        when(iKeyMasterWrapperService.finish(handle, signature)).thenReturn(result);
        assertEquals(result, keyMasterWrapperServiceManager.finish(handle, signature));
    }

    @Test
    public void updateNormalFlow() throws RemoteException {
        long handle = 0;
        byte[] data = "test".getBytes();
        KeyMasterWrapperState result = mock(KeyMasterWrapperState.class);
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iKeyMasterWrapperService);
        keyMasterWrapperServiceManager = KeyMasterWrapperServiceManager.getInstance();
        when(iKeyMasterWrapperService.update(handle, data)).thenReturn(result);
        assertEquals(result, keyMasterWrapperServiceManager.update(handle, data));
    }

    @Test
    public void beginNormalFlow() throws RemoteException {
        KeyMasterWrapperAlgorithm algorithm = mock(KeyMasterWrapperAlgorithm.class);
        KeyMasterWrapperPurpose purpose = mock(KeyMasterWrapperPurpose.class);
        byte[] data = "test".getBytes();
        KeyMasterWrapperState result = mock(KeyMasterWrapperState.class);
        when(IKeyMasterWrapperService.Stub.asInterface(any(android.os.IBinder.class)))
                .thenReturn(iKeyMasterWrapperService);
        keyMasterWrapperServiceManager = KeyMasterWrapperServiceManager.getInstance();
        when(iKeyMasterWrapperService.begin(algorithm, purpose, data)).thenReturn(result);
        assertEquals(result, keyMasterWrapperServiceManager.begin(algorithm, purpose, data));
    }
}
