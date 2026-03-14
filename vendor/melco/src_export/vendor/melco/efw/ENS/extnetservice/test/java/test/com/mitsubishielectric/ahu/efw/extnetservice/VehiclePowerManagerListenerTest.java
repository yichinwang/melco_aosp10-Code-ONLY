package com.mitsubishielectric.ahu.efw.extnetservice;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import junit.framework.TestCase;

public class VehiclePowerManagerListenerTest extends TestCase {

    private ExtNetworkService mService;
    private VehiclePowerServiceManager mManager;
    private VehiclePowerManagerListener mListener;

    public void testOnAppStart() throws RemoteException {
        mListener.onAppStart();

        verify(mService, times(1)).start();
        verify(mManager, times(1)).startComplete(anyString());
    }

    public void testOnAppStartManagerIsThrowing() throws RemoteException {
        doThrow(RemoteException.class).when(mManager).startComplete(anyString());
        mListener.onAppStart();

        verify(mService, times(1)).start();
        verify(mManager, times(1)).startComplete(anyString());
    }

    public void testOnAppRestart() throws RemoteException {
        mListener.onAppRestart();

        verify(mService, times(1)).restart();
        verify(mManager, times(1)).restartCompleteEfw(anyString());
    }

    public void testOnAppResume() throws RemoteException {
        mListener.onAppResume();

        verify(mService, times(1)).resume();
        verify(mManager, times(1)).resumeCompleteEfw(anyString());
    }

    public void testOnAppStopManagerIsNotNull() throws RemoteException {
        mListener.onAppStop();

        verify(mService, times(1)).stop();
        verify(mManager, times(1)).stopCompleteEfw(anyString());
    }

    public void testOnAppStopManagerIsThrowing() throws RemoteException {
        doThrow(RemoteException.class).when(mManager).stopCompleteEfw(anyString());
        mListener.onAppStop();

        verify(mService, times(1)).stop();
        verify(mManager, times(1)).stopCompleteEfw(anyString());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mService = mock(ExtNetworkService.class);
        mManager = mock(VehiclePowerServiceManager.class);
        mListener = new VehiclePowerManagerListener(mService, mManager);
    }
}
