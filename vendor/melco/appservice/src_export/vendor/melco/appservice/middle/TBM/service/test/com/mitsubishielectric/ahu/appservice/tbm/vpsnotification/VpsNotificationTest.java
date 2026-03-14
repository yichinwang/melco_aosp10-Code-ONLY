/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.vpsnotification;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSubscription;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EVpsState;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class VpsNotificationTest {

    private VpsNotification mVpsNotification;

    @Mock
    private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;

    @Mock
    private IAppStartListener mIAppStartListenerMock;

    @Mock
    private IStartupListener mStartupListener;

    @Mock
    private IAppResumeListener mAppResumeListener;

    @Mock
    private IAppRestartListener mAppRestartListener;

    @Mock
    private IAppStopListener mAppStopListener;

    @Before
    public void InitVpsNotificationTest() {
        mVpsNotification = new VpsNotification(mVehiclePowerServiceManagerMock, mStartupListener);
    }

    /**
     * Verifies that the function subscribeAppStart() calls the function
     * getNotifiedEvent() of the interface VehiclePowerServiceManager.
     */
    @Test
    public void subscribeAppStart_Calls_getNotifiedEvent_from_VpsManager() {
        // Action
        mVpsNotification.subscribeAppStart(mIAppStartListenerMock);

        // Verification
        try {
            verify(mVehiclePowerServiceManagerMock, times(1)).getNotifiedEvent();
        }
        catch (RemoteException e) {
            Assert.assertNull(e.getMessage());
        }
    }

    /**
     * Verifies that the function subscribeAppStart() calls the function onAppStart()
     * of the listener when the listener subscribes.
     */
    @Test
    public void subscribeAppStart_Calls_onAppStart_of_listener() throws RemoteException {
        // Arrangements
        when(mVehiclePowerServiceManagerMock.getNotifiedEvent())
                .thenReturn(EVpsState.APP_START_COLDBOOT);

        // Action
        mVpsNotification.subscribeAppStart(mIAppStartListenerMock);

        // Verification
        verify(mIAppStartListenerMock, times(1)).onAppStart();
        verifyNoMoreInteractions(mIAppStartListenerMock);
    }

    /**
     * Verifies that the module will not be created if
     * VehiclePowerServiceManager is null.
     */
    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullVehiclePowerServiceManager() {
        new VpsNotification(null, mStartupListener);
    }

    /**
     * Verifies that no call happens when EVpsState differs from APP_START_COLDBOOT.
     */
    @Test
    public void subscribeAppStartWithoutAppStartColdBoot() throws RemoteException {
        // Arrangements
        when(mVehiclePowerServiceManagerMock.getNotifiedEvent()).thenReturn(
                EVpsState.APP_START_NA);

        // Action
        mVpsNotification.subscribeAppStart(mIAppStartListenerMock);

        // Verification
        verifyZeroInteractions(mIAppStartListenerMock);
    }

    /**
     * Verifies that no call happens when VehiclePowerServiceManager
     * throws exception.
     */
    @Test
    public void subscribeAppStartWithRemoteException() throws RemoteException {
        // Arrangements
        when(mVehiclePowerServiceManagerMock.getNotifiedEvent()).thenThrow(RemoteException.class);

        // Action
        mVpsNotification.subscribeAppStart(mIAppStartListenerMock);

        // Verification
        verifyZeroInteractions(mIAppStartListenerMock);
    }

    @Test
    public void testSubscribeAppResumeOnResumeEvent() throws RemoteException {
        Mockito.when(mVehiclePowerServiceManagerMock.getNotifiedEvent())
                .thenReturn(EVpsState.APP_RESUME);
        mVpsNotification.subscribeAppResume(mAppResumeListener);
        Mockito.verify(mVehiclePowerServiceManagerMock, Mockito.times(1)).getNotifiedEvent();
        Mockito.verify(mAppResumeListener, Mockito.times(1)).onAppResume();
    }

    @Test
    public void testSubscribeAppResumeOnStartEvent() throws RemoteException {
        Mockito.when(mVehiclePowerServiceManagerMock.getNotifiedEvent())
                .thenReturn(EVpsState.APP_START_COLDBOOT);
        mVpsNotification.subscribeAppResume(mAppResumeListener);
        Mockito.verify(mVehiclePowerServiceManagerMock, Mockito.times(1)).getNotifiedEvent();
        Mockito.verifyZeroInteractions(mAppResumeListener);
    }

    @Test
    public void testSubscribeAppRestartOnRestartEvent() throws RemoteException {
        Mockito.when(mVehiclePowerServiceManagerMock.getNotifiedEvent())
                .thenReturn(EVpsState.APP_RESTART);
        mVpsNotification.subscribeAppRestart(mAppRestartListener);
        Mockito.verify(mVehiclePowerServiceManagerMock, Mockito.times(1)).getNotifiedEvent();
        Mockito.verify(mAppRestartListener, Mockito.times(1)).onAppRestart();
    }

    @Test
    public void testSubscribeAppRestartOnStartEvent() throws RemoteException {
        Mockito.when(mVehiclePowerServiceManagerMock.getNotifiedEvent())
                .thenReturn(EVpsState.APP_START_COLDBOOT);
        mVpsNotification.subscribeAppRestart(mAppRestartListener);
        Mockito.verify(mVehiclePowerServiceManagerMock, Mockito.times(1)).getNotifiedEvent();
        Mockito.verifyZeroInteractions(mAppRestartListener);
    }

    @Test
    public void testSubscribeAppStopOnStopEvent() throws RemoteException {
        Mockito.when(mVehiclePowerServiceManagerMock.getNotifiedEvent())
                .thenReturn(EVpsState.APP_STOP);
        mVpsNotification.subscribeAppStop(mAppStopListener);
        Mockito.verify(mVehiclePowerServiceManagerMock, Mockito.times(1)).getNotifiedEvent();
        Mockito.verify(mAppStopListener, Mockito.times(1)).onAppStop();
    }

    @Test
    public void testSubscribeAppStopOnStartEvent() throws RemoteException {
        Mockito.when(mVehiclePowerServiceManagerMock.getNotifiedEvent())
                .thenReturn(EVpsState.APP_START_COLDBOOT);
        mVpsNotification.subscribeAppStop(mAppStopListener);
        Mockito.verify(mVehiclePowerServiceManagerMock, Mockito.times(1)).getNotifiedEvent();
        Mockito.verifyZeroInteractions(mAppStopListener);
    }
}
