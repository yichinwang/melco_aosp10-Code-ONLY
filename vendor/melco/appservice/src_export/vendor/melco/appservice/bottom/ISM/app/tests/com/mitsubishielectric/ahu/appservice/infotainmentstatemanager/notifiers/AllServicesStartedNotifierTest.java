package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.notifiers;

import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.AsyncTask;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    VehiclePowerServiceManager.class,
    AsyncTask.class,
    AllServicesStartedNotifier.class
})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class AllServicesStartedNotifierTest {
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;
    @Mock private INotificationHandler mFwServicesStartedHandlerMock;
    @Mock private INotificationHandler mAppServicesStartedHandlerMock;

    private AllServicesStartedNotifier uut;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(MLog.class);
        PowerMockito.mockStatic(AsyncTask.class);

        uut =
                new AllServicesStartedNotifier(
                        mVehiclePowerServiceManagerMock,
                        mFwServicesStartedHandlerMock,
                        mAppServicesStartedHandlerMock);

        when(mVehiclePowerServiceManagerMock.isNormalEfwServicesStartComplete())
                .thenReturn(false, false, false, false, true);
        when(mVehiclePowerServiceManagerMock.normalAppServicesStarted())
                .thenReturn(false, false, false, false, true);
    }

    /** For reach C1 coverage */
    @Test
    public void startAllServicesStartedWaiting() throws Exception {
        AsyncTask asyncTaskMock = mock(AsyncTask.class);
        PowerMockito.whenNew(AsyncTask.class).withAnyArguments().thenReturn(asyncTaskMock);

        uut =
                new AllServicesStartedNotifier(
                        mVehiclePowerServiceManagerMock,
                        mFwServicesStartedHandlerMock,
                        mAppServicesStartedHandlerMock);

        uut.startAllServicesStartedWaiting();
    }

    @Test
    public void startAllServices() throws Exception {
        // when
        Whitebox.invokeMethod(uut, "startAllServicesStarted");

        // then
        verify(mFwServicesStartedHandlerMock).handle();
        verify(mAppServicesStartedHandlerMock).handle();
    }

    @Test
    public void startAllServices_fwServicesStartedHandler_remoteException() throws Exception {
        willAnswer(
                        invocation -> {
                            throw new RemoteException("Message");
                        })
                .given(mFwServicesStartedHandlerMock)
                .handle();

        // when
        Whitebox.invokeMethod(uut, "startAllServicesStarted");
    }

    @Test
    public void startAllServices_appServicesStartedHandler_remoteException() throws Exception {
        willAnswer(
                        invocation -> {
                            throw new RemoteException("Message");
                        })
                .given(mAppServicesStartedHandlerMock)
                .handle();

        // when
        Whitebox.invokeMethod(uut, "startAllServicesStarted");
    }
}
