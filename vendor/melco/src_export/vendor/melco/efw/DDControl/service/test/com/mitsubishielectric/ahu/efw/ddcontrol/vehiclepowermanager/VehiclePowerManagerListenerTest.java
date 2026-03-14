/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.vehiclepowermanager;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService;
import com.mitsubishielectric.ahu.efw.ddcontrol.JudgmentDisableInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.Log;
import com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor.CurrentThreadExecutor;
import com.mitsubishielectric.ahu.efw.ddcontrol.taskcreator.vpstask.VpsTaskCreator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.concurrent.ExecutorService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    VehiclePowerManagerListener.class,
    VehiclePowerServiceManager.class,
    VpsTaskCreator.class
})
public class VehiclePowerManagerListenerTest {
    @Mock private VehiclePowerServiceManager mVpsManagerMock;
    @Mock private JudgmentDisableInterface mJudDisInterfaceMock;
    private VpsTaskCreator mVpsTaskCreator;
    private ExecutorService mCurrentThreadExecutor;

    private VehiclePowerManagerListener uut;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mVpsTaskCreator = new VpsTaskCreator(mVpsManagerMock, mJudDisInterfaceMock);
        mCurrentThreadExecutor = new CurrentThreadExecutor();
        uut =
                new VehiclePowerManagerListener(
                        mVpsManagerMock, mCurrentThreadExecutor, mVpsTaskCreator);
    }

    @Test(expected = NullPointerException.class)
    public void VehiclePowerManagerListener_nullArg1() {
        new VehiclePowerManagerListener(null, mCurrentThreadExecutor, mVpsTaskCreator);
    }

    @Test(expected = NullPointerException.class)
    public void VehiclePowerManagerListener_nullArg2() {
        new VehiclePowerManagerListener(mVpsManagerMock, null, mVpsTaskCreator);
    }

    @Test(expected = NullPointerException.class)
    public void VehiclePowerManagerListener_nullArg3() {
        new VehiclePowerManagerListener(mVpsManagerMock, mCurrentThreadExecutor, null);
    }

    @Test
    public void VehiclePowerManagerListener_remoteException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mVpsManagerMock)
                .subscribeFWService(any(), eq(DdControlService.class.getCanonicalName()));
        new VehiclePowerManagerListener(mVpsManagerMock, mCurrentThreadExecutor, mVpsTaskCreator);
    }

    @Test
    public void VehiclePowerManagerListener() throws RemoteException {
        verify(mVpsManagerMock)
                .subscribeFWService(eq(uut), eq(DdControlService.class.getCanonicalName()));
    }

    @Test
    public void onAppStart_remoteException() throws RemoteException {
        doThrow(RemoteException.class).when(mVpsManagerMock).startComplete(any());

        uut.onAppStart();

        verify(mJudDisInterfaceMock, times(1)).toggleDisable(false);
        verify(mVpsManagerMock).startComplete(DdControlService.class.getCanonicalName());
    }

    @Test
    public void onAppStart() throws RemoteException {
        uut.onAppStart();

        verify(mJudDisInterfaceMock, times(1)).toggleDisable(false);
        verify(mVpsManagerMock).startComplete(DdControlService.class.getCanonicalName());
    }

    @Test
    public void onAppRestart() throws RemoteException {
        uut.onAppRestart();
    }

    @Test
    public void onAppStop_remoteException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mVpsManagerMock)
                .stopCompleteApp(DdControlService.class.getCanonicalName());

        uut.onAppStop();
    }

    @Test
    public void onAppStop() throws RemoteException {
        uut.onAppStop();

        verify(mVpsManagerMock).stopCompleteEfw(DdControlService.class.getCanonicalName());
    }

    @Test
    public void onAppResume() throws RemoteException {
        uut.onAppResume();

        verify(mJudDisInterfaceMock).toggleDisable(false);
    }

    @Test
    public void onAppRestartExceptionTest() throws RemoteException {
        mockStatic(MLog.class);
        doThrow(new RemoteException())
                .when(mVpsManagerMock)
                .restartCompleteEfw(DdControlService.class.getCanonicalName());
        uut.onAppRestart();

        verifyStatic(MLog.class);
        MLog.w(Log.DDC_SRV_FUNCTION_ID, Log.ERROR_CALLING_VPM_RESTART_COMPLETE);
    }

    @Test
    public void onAppStopExceptionTest() throws RemoteException {
        mockStatic(MLog.class);
        doThrow(new RemoteException())
                .when(mVpsManagerMock)
                .stopCompleteEfw(DdControlService.class.getCanonicalName());
        uut.onAppStop();

        verifyStatic(MLog.class);
        MLog.w(Log.DDC_SRV_FUNCTION_ID, Log.ERROR_CALLING_VPM_STOP_COMPLETE);
    }

    @Test
    public void onAppResumeExceptionTest() throws RemoteException {
        mockStatic(MLog.class);
        doThrow(new RemoteException())
                .when(mVpsManagerMock)
                .resumeCompleteEfw(DdControlService.class.getCanonicalName());
        uut.onAppResume();

        verifyStatic(MLog.class);
        MLog.w(Log.DDC_SRV_FUNCTION_ID, Log.ERROR_CALLING_VPM_RESUME_COMPLETE);
    }
}
