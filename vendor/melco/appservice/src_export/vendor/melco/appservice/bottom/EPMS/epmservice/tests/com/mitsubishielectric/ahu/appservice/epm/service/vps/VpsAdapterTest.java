/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.vps;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, VehiclePowerServiceManager.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class VpsAdapterTest {
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;

    @InjectMocks private VpsAdapter mVpdAdapter;

    @Before
    public void setUp() {
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
    }

    @Test
    public void notifyStartCompleteSuccess() throws RemoteException {
        mVpdAdapter.notifyStartComplete();

        verify(mVehiclePowerServiceManagerMock).startComplete(anyString());
    }

    @Test
    public void notifyStartCompleteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManagerMock)
                .startComplete(anyString());

        mVpdAdapter.notifyStartComplete();

        verify(mVehiclePowerServiceManagerMock).startComplete(anyString());
    }

    @Test
    public void notifyStopCompleteSuccess() throws RemoteException {
        mVpdAdapter.notifyStopComplete();

        verify(mVehiclePowerServiceManagerMock).stopCompleteApp(anyString());
    }

    @Test
    public void notifyStopCompleteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManagerMock)
                .stopCompleteApp(anyString());

        mVpdAdapter.notifyStopComplete();

        verify(mVehiclePowerServiceManagerMock).stopCompleteApp(anyString());
    }

    @Test
    public void notifyResumeCompleteSuccess() throws RemoteException {
        mVpdAdapter.notifyResumeComplete();

        verify(mVehiclePowerServiceManagerMock).resumeCompleteApp(anyString());
    }

    @Test
    public void notifyResumeCompleteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManagerMock)
                .resumeCompleteApp(anyString());

        mVpdAdapter.notifyResumeComplete();

        verify(mVehiclePowerServiceManagerMock).resumeCompleteApp(anyString());
    }

    @Test
    public void notifyRestartComplete() throws RemoteException {
        mVpdAdapter.notifyRestartComplete();

        verify(mVehiclePowerServiceManagerMock).restartCompleteApp(anyString());
    }

    @Test
    public void notifyRestartCompleteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManagerMock)
                .restartCompleteApp(anyString());

        mVpdAdapter.notifyRestartComplete();

        verify(mVehiclePowerServiceManagerMock).restartCompleteApp(anyString());
    }
}
