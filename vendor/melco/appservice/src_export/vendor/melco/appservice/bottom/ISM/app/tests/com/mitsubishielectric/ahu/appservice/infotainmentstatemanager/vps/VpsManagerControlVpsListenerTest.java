/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.IEarlySequenceVpsNotificationSender;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({VehiclePowerServiceManager.class, MLog.class})
public class VpsManagerControlVpsListenerTest {
    @Mock private VehiclePowerServiceManager mVpsManagerMock;

    @Mock private IEarlySequenceVpsNotificationSender mHandOffRequestSenderMock;

    @InjectMocks private VpsManagerControlVpsListener mVpsManagerControlVpsListener;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test
    public void onAppStart() throws RemoteException {
        mVpsManagerControlVpsListener.onAppStart();
        verify(mVpsManagerMock).startComplete(InfotainmentStateService.class.getCanonicalName());
    }

    @Test
    public void onAppStartRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVpsManagerMock)
                .startComplete(InfotainmentStateService.class.getCanonicalName());
        mVpsManagerControlVpsListener.onAppStart();
        verify(mVpsManagerMock).startComplete(InfotainmentStateService.class.getCanonicalName());
    }

    @Test
    public void onAppRestart() throws RemoteException {
        mVpsManagerControlVpsListener.onAppRestart();
        verify(mVpsManagerMock)
                .restartCompleteApp(InfotainmentStateService.class.getCanonicalName());
    }

    @Test
    public void onAppRestartRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVpsManagerMock)
                .restartCompleteApp(InfotainmentStateService.class.getCanonicalName());
        mVpsManagerControlVpsListener.onAppRestart();
        verify(mVpsManagerMock)
                .restartCompleteApp(InfotainmentStateService.class.getCanonicalName());
    }

    @Test
    public void onAppStopBootDaemonFinished() throws RemoteException {
        mVpsManagerControlVpsListener.bootDaemonFinished(EScreenProgress.BLACK_SCREEN);
        mVpsManagerControlVpsListener.onAppStop();
        verify(mVpsManagerMock).stopCompleteApp(InfotainmentStateService.class.getCanonicalName());
    }

    @Test
    public void onAppStopBootDaemonNotFinished() throws RemoteException {
        mVpsManagerControlVpsListener.onAppStop();
        verify(mVpsManagerMock, never())
                .stopCompleteApp(InfotainmentStateService.class.getCanonicalName());
        verify(mHandOffRequestSenderMock).sendEarlyServicesForcedCompletionRequest();
    }

    @Test
    public void onBootDaemonFinishedAfterAppStop() throws RemoteException {
        mVpsManagerControlVpsListener.onAppStop();
        mVpsManagerControlVpsListener.bootDaemonFinished(EScreenProgress.BLACK_SCREEN);
        verify(mVpsManagerMock).stopCompleteApp(InfotainmentStateService.class.getCanonicalName());
    }

    @Test
    public void onBootDaemonFinishedAfterAppResume() throws RemoteException {
        mVpsManagerControlVpsListener.onAppStop();
        mVpsManagerControlVpsListener.onAppResume();
        mVpsManagerControlVpsListener.bootDaemonFinished(EScreenProgress.BLACK_SCREEN);
        verify(mVpsManagerMock, never())
                .stopCompleteApp(InfotainmentStateService.class.getCanonicalName());
    }

    @Test
    public void onBootDaemonFinishedAfterAppRestart() throws RemoteException {
        mVpsManagerControlVpsListener.onAppStop();
        mVpsManagerControlVpsListener.onAppRestart();
        mVpsManagerControlVpsListener.bootDaemonFinished(EScreenProgress.BLACK_SCREEN);
        verify(mVpsManagerMock, never())
                .stopCompleteApp(InfotainmentStateService.class.getCanonicalName());
    }

    @Test
    public void onAppStopRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVpsManagerMock)
                .stopCompleteApp(InfotainmentStateService.class.getCanonicalName());
        mVpsManagerControlVpsListener.bootDaemonFinished(EScreenProgress.BLACK_SCREEN);
        mVpsManagerControlVpsListener.onAppStop();
        verify(mVpsManagerMock).stopCompleteApp(InfotainmentStateService.class.getCanonicalName());
    }

    @Test
    public void onAppResume() throws RemoteException {
        mVpsManagerControlVpsListener.onAppResume();
        verify(mVpsManagerMock)
                .resumeCompleteApp(InfotainmentStateService.class.getCanonicalName());
    }

    @Test
    public void onAppResumeRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVpsManagerMock)
                .resumeCompleteApp(InfotainmentStateService.class.getCanonicalName());
        mVpsManagerControlVpsListener.onAppResume();
        verify(mVpsManagerMock)
                .resumeCompleteApp(InfotainmentStateService.class.getCanonicalName());
    }
}
