package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_RESTART_COMPLETE_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_RESTART_COMPLETE_SUCCESS;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_RESUME_COMPLETE_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_RESUME_COMPLETE_SUCCESS;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_START_COMPLETE_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_START_COMPLETE_SUCCESS;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_STOP_COMPLETE_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_STOP_COMPLETE_SUCCESS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import junit.framework.TestCase;

public class VpsListenerTest extends TestCase {
    VehiclePowerServiceManager mVpsManager;
    VPSListener mVpsListener;

    public void testOnAppStart() throws RemoteException {
        mVpsListener.onAppStart();
        verify(mVpsManager, times(1)).startComplete(PppConnectionService.class.getCanonicalName());
        assertTrue(MLog.checkLogIdCalled(VPS_LISTENER_START_COMPLETE_SUCCESS));
    }

    public void testOnAppRestart() throws RemoteException {
        mVpsListener.onAppRestart();
        verify(mVpsManager, times(1))
                .restartCompleteEfw(PppConnectionService.class.getCanonicalName());
        assertTrue(MLog.checkLogIdCalled(VPS_LISTENER_RESTART_COMPLETE_SUCCESS));
    }

    public void testOnAppResume() throws RemoteException {
        mVpsListener.onAppResume();
        verify(mVpsManager, times(1))
                .resumeCompleteEfw(PppConnectionService.class.getCanonicalName());
        assertTrue(MLog.checkLogIdCalled(VPS_LISTENER_RESUME_COMPLETE_SUCCESS));
    }

    public void testOnAppStop() throws RemoteException {
        mVpsListener.onAppStop();
        verify(mVpsManager, times(1))
                .stopCompleteEfw(PppConnectionService.class.getCanonicalName());
        assertTrue(MLog.checkLogIdCalled(VPS_LISTENER_STOP_COMPLETE_SUCCESS));
    }

    public void testOnAppStartRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVpsManager)
                .startComplete(PppConnectionService.class.getCanonicalName());
        mVpsListener.onAppStart();
        verify(mVpsManager, times(1)).startComplete(PppConnectionService.class.getCanonicalName());
        assertTrue(MLog.checkLogIdCalled(VPS_LISTENER_START_COMPLETE_EXCEPTION));
    }

    public void testOnAppRestartRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVpsManager)
                .restartCompleteEfw(PppConnectionService.class.getCanonicalName());
        mVpsListener.onAppRestart();
        verify(mVpsManager, times(1))
                .restartCompleteEfw(PppConnectionService.class.getCanonicalName());
        assertTrue(MLog.checkLogIdCalled(VPS_LISTENER_RESTART_COMPLETE_EXCEPTION));
    }

    public void testOnAppResumeRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVpsManager)
                .resumeCompleteEfw(PppConnectionService.class.getCanonicalName());
        mVpsListener.onAppResume();
        verify(mVpsManager, times(1))
                .resumeCompleteEfw(PppConnectionService.class.getCanonicalName());
        assertTrue(MLog.checkLogIdCalled(VPS_LISTENER_RESUME_COMPLETE_EXCEPTION));
    }

    public void testOnAppStopRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVpsManager)
                .stopCompleteEfw(PppConnectionService.class.getCanonicalName());
        mVpsListener.onAppStop();
        verify(mVpsManager, times(1))
                .stopCompleteEfw(PppConnectionService.class.getCanonicalName());
        assertTrue(MLog.checkLogIdCalled(VPS_LISTENER_STOP_COMPLETE_EXCEPTION));
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        MLog.resetLogIdCallList();
        mVpsManager = mock(VehiclePowerServiceManager.class);
        mVpsListener = new VPSListener(mVpsManager);
    }
}
