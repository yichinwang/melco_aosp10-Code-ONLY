package com.mitsubishielectric.ahu.efw.extnetservice;

import static android.content.Context.NETWORKMANAGEMENT_SERVICE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.net.INetworkPolicyManager;
import android.os.Bundle;
import android.os.IBinder;
import android.os.INetworkManagementService;
import android.os.Process;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import junit.framework.TestCase;
import org.junit.runner.RunWith;
import org.mockito.verification.VerificationMode;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    Process.class,
    ServiceManager.class,
    ExtNetworkManager.class,
    VehiclePowerServiceManager.class
})
public class ExtNetworkServiceTest extends TestCase {

    private ExtNetworkService mService;
    private static final VerificationMode ONCE = times(1);

    public void testOnBind() {
        Intent intent = new Intent();
        assertNull(mService.onBind(intent));
    }

    public void testOnStartCommand() {
        mService.onCreate();
        Intent intent = spy(new Intent());
        Bundle bundle = spy(new Bundle());
        when(intent.getExtras()).thenReturn(bundle);

        assertEquals(1, mService.onStartCommand(intent, 1, 1));
    }

    public void testOnStartCommandLinkMonitorFail() {
        mService.onCreate();
        Intent intent = spy(new Intent());
        Bundle bundle = spy(new Bundle());
        when(intent.getExtras()).thenReturn(bundle);

        LinkMonitor linkMonitor = mock(LinkMonitor.class);
        when(linkMonitor.onStart(any())).thenReturn(false);
        Whitebox.setInternalState(mService, "mLinkMonitor", linkMonitor);

        assertEquals(1, mService.onStartCommand(intent, 1, 1));
    }

    public void testOnStartCommandWithNullIntent() {
        mService.onCreate();
        assertEquals(1, mService.onStartCommand(null, 1, 1));
    }

    public void testOnStartCommandVpmThrowsIllegalStateException() throws RemoteException {
        mService.onCreate();

        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        VehiclePowerServiceManager vpm = mock(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenThrow(new IllegalStateException());
        verify(vpm, never()).subscribeFWService(any(), any());
        assertEquals(1, mService.onStartCommand(null, 1, 1));
    }

    public void testOnStartCommandVpmThrowsRemoteException() throws RemoteException {
        mService.onCreate();

        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        VehiclePowerServiceManager vpm = mock(VehiclePowerServiceManager.class);
        doThrow(new RemoteException()).when(vpm).subscribeFWService(any(), anyString());
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vpm);

        assertEquals(1, mService.onStartCommand(null, 1, 1));
    }

    public void testOnDestroy() {
        mService.onCreate();
        mService.onDestroy();

        verify(mService, ONCE).stop();
    }

    public void testOnDestroyVpmIsThrowing() throws RemoteException {
        mService.onCreate();
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        VehiclePowerServiceManager vpm = mock(VehiclePowerServiceManager.class);
        doThrow(new RemoteException()).when(vpm).unsubscribe(any(), anyString());
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vpm);
        mService.onDestroy();

        verify(mService, ONCE).stop();
    }

    public void testGetSystemService() {
        assertNotNull(mService.getSystemService(NETWORKMANAGEMENT_SERVICE));
        assertNull(mService.getSystemService("randomService"));
    }

    public void testRegisterPluginWithNullPlugin() {
        assertEquals(ResultCode.RC_ERROR.getCode(), mService.registerPlugin(null));
    }

    public void testRegisterPluginWithOnRegisterError() throws RemoteException {
        IExtNetworkPlugin plugin = mock(IExtNetworkPlugin.class);
        doThrow(RemoteException.class).when(plugin).onRegister(any());
        assertEquals(ResultCode.RC_ERROR.getCode(), mService.registerPlugin(plugin));

        doNothing().when(plugin).onRegister(any());
        assertEquals(ResultCode.RC_OK.getCode(), mService.registerPlugin(plugin));
    }

    public void testStart() {
        mService.onCreate();
        mService.start();
        verify(mService, ONCE).sendBroadcastAsUser(any(), any(), any());
    }

    public void testResume() {
        Intent intent = spy(new Intent());
        Bundle bundle = spy(new Bundle());
        when(intent.getExtras()).thenReturn(bundle);

        mService.onCreate();
        mService.onStartCommand(intent, 1, 1);
        LinkMonitor linkMonitor = mock(LinkMonitor.class);
        Whitebox.setInternalState(mService, "mLinkMonitor", linkMonitor);
        mService.resume();
        verify(mService, ONCE).sendBroadcastAsUser(any(), any(), any());
    }

    public void testRestart() {
        mService.onCreate();
        mService.stop();
        LinkMonitor linkMonitor = mock(LinkMonitor.class);
        Whitebox.setInternalState(mService, "mLinkMonitor", linkMonitor);
        mService.restart();
        verify(mService, times(2)).sendBroadcastAsUser(any(), any(), any());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mService = spy(new ExtNetworkService());
        mService.attach(new Context(), null, null, null, null, null);

        PowerMockito.mockStatic(Process.class);
        PowerMockito.mockStatic(ServiceManager.class);
        PowerMockito.mockStatic(ExtNetworkManager.class);

        IBinder iBinder = mock(IBinder.class);
        INetworkManagementService serviceBinder = mock(INetworkManagementService.class);
        when(Process.myUserHandle()).thenReturn(null);
        when(ServiceManager.getService(anyString())).thenReturn(iBinder);
        when(INetworkManagementService.Stub.asInterface(iBinder)).thenReturn(serviceBinder);
        doNothing().when(serviceBinder).unregisterObserver(any());

        INetworkPolicyManager networkPolicyManager = mock(INetworkPolicyManager.class);
        when(mService.getSystemService(NETWORKMANAGEMENT_SERVICE)).thenReturn(iBinder);
        when(INetworkPolicyManager.Stub.asInterface(iBinder)).thenReturn(networkPolicyManager);

        ExtNetworkManager manager = mock(ExtNetworkManager.class);
        when(manager.getNetworkInterfaces()).thenReturn(new ArrayMap<>());
        when(ExtNetworkManager.getInstance()).thenReturn(manager);
    }
}
