package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_DESTROY_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_SERVICE_DISCONNECTED;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_START_COMMAND;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_SUBSCRIBE_TO_VPS_EXCEPTION;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EServiceState;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import junit.framework.TestCase;

public class PppConnectionServiceTest extends TestCase {

    private PppConnectionService mService;
    private Context mContext;
    private VehiclePowerServiceManager mVpsManager;

    public void testOnBind() {
        Intent intent = new Intent();
        assertNull(mService.onBind(intent));
    }

    public void testOnStartCommand() throws RemoteException {
        mService.onCreate();

        Intent intent = spy(new Intent());
        Bundle bundle = spy(new Bundle());
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(new Binder());

        assertEquals(1, mService.onStartCommand(intent, 1, 1));
        verify(intent, times(1)).getExtras();
        verify(mVpsManager, times(1)).subscribeFWService(any(), anyString());
        assertNotNull(mContext.getBroadcastReceiver());
    }

    public void testBroadcastReceiver() throws RemoteException {
        mService.onCreate();

        Intent intent = spy(new Intent());
        Bundle bundle = spy(new Bundle());
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(new Binder());

        BroadcastReceiver broadcastReceiver = mContext.getBroadcastReceiver();
        assertNotNull(broadcastReceiver);

        broadcastReceiver.onReceive(mContext, intent);
        verify(intent, times(1)).getExtras();
    }

    public void testServiceConnection() throws RemoteException {
        mService.onCreate();

        mService.onStartCommand(null, 1, 1);

        ServiceConnection serviceConnection = mContext.getServiceConnection();

        assertNotNull(serviceConnection);

        serviceConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
        verify(mVpsManager, times(1)).subscribeFWService(any(), anyString());

        serviceConnection.onServiceDisconnected(mock(ComponentName.class));
        assertTrue(MLog.checkLogIdCalled(PPP_ON_SERVICE_DISCONNECTED));
    }

    public void testOnStartCommandIntentNull() {
        mService.onCreate();

        assertEquals(1, mService.onStartCommand(null, 1, 1));
        assertTrue(MLog.checkLogIdCalled(PPP_ON_START_COMMAND));

        verify(mContext, times(1))
                .bindService(any(Intent.class), any(ServiceConnection.class), anyInt());
    }

    public void testSubscribeToVehiclePowerServiceRemoteException() throws RemoteException {
        mService.onCreate();

        Intent intent = spy(new Intent());
        Bundle bundle = spy(new Bundle());
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(new Binder());

        doThrow(new RemoteException()).when(mVpsManager).subscribeFWService(any(), anyString());

        assertEquals(1, mService.onStartCommand(intent, 1, 1));
        assertTrue(MLog.checkLogIdCalled(PPP_SUBSCRIBE_TO_VPS_EXCEPTION));
        verify(mVpsManager, times(1)).subscribeFWService(any(), anyString());
    }

    public void testOnDestroy() throws RemoteException {
        assertFalse(MLog.getTerminateFlag());
        mService.onDestroy();
        assertTrue(MLog.getTerminateFlag());
        verify(mVpsManager, times(1)).unsubscribe(any(), anyString());
    }

    public void testOnDestroyRemoteException() throws RemoteException {
        doThrow(new RemoteException()).when(mVpsManager).unsubscribe(any(), anyString());
        mService.onDestroy();
        verify(mVpsManager, times(1)).unsubscribe(any(), anyString());
        assertTrue(MLog.checkLogIdCalled(PPP_ON_DESTROY_EXCEPTION));
    }

    public void testWaitForDependenciesNotStartedStartedServices() throws RemoteException {
        mService.onCreate();

        Intent intent = spy(new Intent());
        Bundle bundle = spy(new Bundle());
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(new Binder());
        when(mVpsManager.getServiceState(Const.EXTNETWORK_SERVICE))
                .thenReturn(EServiceState.NOT_STARTED)
                .thenReturn(EServiceState.STARTED)
                .thenReturn(EServiceState.NOT_STARTED)
                .thenReturn(EServiceState.STARTED);
        when(mVpsManager.getServiceState(Const.CMS_SERVICE))
                .thenReturn(EServiceState.NOT_STARTED)
                .thenReturn(EServiceState.NOT_STARTED)
                .thenReturn(EServiceState.STARTED)
                .thenReturn(EServiceState.STARTED);

        assertEquals(1, mService.onStartCommand(intent, 1, 1));
        verify(intent, times(1)).getExtras();
        verify(mVpsManager, times(1)).subscribeFWService(any(), anyString());
        assertNotNull(mContext.getBroadcastReceiver());
    }

    public void testWaitForDependenciesRemoteException() throws RemoteException {
        mService.onCreate();

        Intent intent = spy(new Intent());
        Bundle bundle = spy(new Bundle());
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(new Binder());
        doThrow(new RemoteException()).when(mVpsManager).getServiceState(anyString());

        assertEquals(1, mService.onStartCommand(intent, 1, 1));
        verify(intent, times(1)).getExtras();
        verify(mVpsManager, times(1)).subscribeFWService(any(), anyString());
        assertNotNull(mContext.getBroadcastReceiver());
    }

    public void testSetupEnsConnectionBinderNull() throws RemoteException {
        mService.onCreate();

        Intent intent = spy(new Intent());
        Bundle bundle = spy(new Bundle());
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(new Binder());

        ExtSrvManager esmMock = spy(new ExtSrvManager());
        ExtSrvManager.setInstance(esmMock);
        when(esmMock.getService(Const.EXTNETWORK_SERVICE))
                .thenReturn(null)
                .thenReturn(new Binder());

        assertEquals(1, mService.onStartCommand(intent, 1, 1));
        verify(intent, times(1)).getExtras();
        verify(mVpsManager, times(1)).subscribeFWService(any(), anyString());
        assertNotNull(mContext.getBroadcastReceiver());
    }

    public void testSetupCmsConnectionBinderNull() throws RemoteException {
        mService.onCreate();

        Intent intent = spy(new Intent());
        Bundle bundle = spy(new Bundle());
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(new Binder());

        ExtSrvManager esmMock = spy(new ExtSrvManager());
        ExtSrvManager.setInstance(esmMock);
        when(esmMock.getService(Const.CMS_SERVICE)).thenReturn(null).thenReturn(new Binder());

        assertEquals(1, mService.onStartCommand(intent, 1, 1));
        verify(intent, times(1)).getExtras();
        verify(mVpsManager, times(1)).subscribeFWService(any(), anyString());
        assertNotNull(mContext.getBroadcastReceiver());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        MLog.resetTerminateFlag();
        MLog.resetLogIdCallList();
        mContext = spy(new Context());
        mService = spy(new PppConnectionService());
        mService.attach(mContext, null, null, null, null, null);
        mVpsManager = spy(new VehiclePowerServiceManager());
        VehiclePowerServiceManager.setInstance(mVpsManager);
    }
}
