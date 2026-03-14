/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.Binder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.restart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Spy;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    VehiclePowerServiceManager.class,
    IVehiclePowerServiceStateListener.class,
    Binder.class,
    VehiclePowerServiceProcessor.class,
    IVehiclePowerServiceListener.class,
    IFwServiceRestartEventReceiver.class
})
public class VehiclePowerServiceProcessorTest {

    private VehiclePowerServiceProcessor mVehiclePowerServiceProcessor;

    private IVehiclePowerServiceStateListener mIVehiclePowerServiceStateListener1Mock =
            mock(IVehiclePowerServiceStateListener.class);
    private IVehiclePowerServiceStateListener mIVehiclePowerServiceStateListener2Mock =
            mock(IVehiclePowerServiceStateListener.class);
    private VehiclePowerServiceManager mVehiclePowerServiceManagerMock =
            mock(VehiclePowerServiceManager.class);

    @Spy
    private List<IVehiclePowerServiceStateListener> mVehiclePowerServiceStateListenersSpy =
            new ArrayList<>();

    public VehiclePowerServiceProcessorTest() {
        mockStatic(MLog.class);
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mVehiclePowerServiceStateListenersSpy.add(mIVehiclePowerServiceStateListener1Mock);
        mVehiclePowerServiceStateListenersSpy.add(mIVehiclePowerServiceStateListener2Mock);

        mVehiclePowerServiceProcessor =
                new VehiclePowerServiceProcessor(
                        mVehiclePowerServiceStateListenersSpy, mVehiclePowerServiceManagerMock);
    }

    /**
     * Verifies that the constructor can throw the NullPointerException during the creating new
     * object
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorListenersContainNullTest() {
        when(mVehiclePowerServiceStateListenersSpy.contains(null)).thenReturn(true);

        mVehiclePowerServiceProcessor =
                new VehiclePowerServiceProcessor(
                        mVehiclePowerServiceStateListenersSpy, mVehiclePowerServiceManagerMock);
    }

    /**
     * Verifies that the VehiclePowerServiceManager's function subscribeApp() is called in the
     * function subscribeToVehiclePowerService()
     */
    @Test
    public void subscribeToVehiclePowerService() throws RemoteException {
        mVehiclePowerServiceProcessor =
                new VehiclePowerServiceProcessor(
                        mVehiclePowerServiceStateListenersSpy, mVehiclePowerServiceManagerMock);
        mVehiclePowerServiceProcessor.subscribeToVehiclePowerService();
        verify(mVehiclePowerServiceManagerMock)
                .subscribeApp(mVehiclePowerServiceProcessor, Const.ISM_SERVICE);
    }

    /**
     * Verifies that the RemoteException can be thrown in the function
     * subscribeToVehiclePowerService()
     *
     * @throws RemoteException
     */
    @Test
    public void subscribeToVehiclePowerServiceRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManagerMock)
                .subscribeApp(any(), eq(InfotainmentStateService.class.getCanonicalName()));
        mVehiclePowerServiceProcessor =
                new VehiclePowerServiceProcessor(
                        mVehiclePowerServiceStateListenersSpy, mVehiclePowerServiceManagerMock);
        mVehiclePowerServiceProcessor.subscribeToVehiclePowerService();
    }

    /**
     * Verifies that the function onAppStart() can be called from interface
     * IVehiclePowerServiceStateListener.
     */
    @Test
    public void onAppStartTest() {
        // Action
        try {
            mVehiclePowerServiceProcessor.onAppStart();
        } catch (RemoteException e) {
            verify(mIVehiclePowerServiceStateListener1Mock, times(0)).onAppStart();
            verify(mIVehiclePowerServiceStateListener2Mock, times(0)).onAppStart();
        }

        // Verification
        verify(mIVehiclePowerServiceStateListener1Mock, times(1)).onAppStart();
        verify(mIVehiclePowerServiceStateListener2Mock, times(1)).onAppStart();
    }

    /**
     * Verifies that the IndexOutOfBoundsException can be thrown in function onAppStart()
     *
     * @throws RemoteException
     */
    @Test
    public void onAppStartIndexOutOfBoundsExceptionTest() throws RemoteException {
        doThrow(new IndexOutOfBoundsException())
                .when(mIVehiclePowerServiceStateListener1Mock)
                .onAppStart();
        mVehiclePowerServiceProcessor.onAppStart();
        verify(mIVehiclePowerServiceStateListener1Mock).onAppStart();
        verify(mIVehiclePowerServiceStateListener2Mock).onAppStart();
    }

    /**
     * Verifies that the function onAppRestart() can be called from interface
     * IVehiclePowerServiceStateListener.
     */
    @Test
    public void onAppRestartTest() {
        // Action
        try {
            mVehiclePowerServiceProcessor.onAppRestart();
        } catch (RemoteException e) {
            verify(mIVehiclePowerServiceStateListener1Mock, times(0)).onAppRestart();
            verify(mIVehiclePowerServiceStateListener2Mock, times(0)).onAppRestart();
        }

        // Verification
        verify(mIVehiclePowerServiceStateListener1Mock, times(1)).onAppRestart();
        verify(mIVehiclePowerServiceStateListener2Mock, times(1)).onAppRestart();
    }

    /**
     * Verifies that the IndexOutOfBoundsException can be thrown in function onAppRestart()
     *
     * @throws RemoteException
     */
    @Test
    public void onAppRestartIndexOutOfBoundsExceptionTest() throws RemoteException {
        doThrow(new IndexOutOfBoundsException())
                .when(mIVehiclePowerServiceStateListener1Mock)
                .onAppRestart();
        mVehiclePowerServiceProcessor.onAppRestart();
        verify(mIVehiclePowerServiceStateListener1Mock).onAppRestart();
        verify(mIVehiclePowerServiceStateListener2Mock).onAppRestart();
    }

    /**
     * Verifies that the function onAppStop() can be called from interface
     * IVehiclePowerServiceStateListener.
     */
    @Test
    public void onAppStopTest() {
        // Action
        try {
            mVehiclePowerServiceProcessor.onAppStop();
        } catch (RemoteException e) {
            verify(mIVehiclePowerServiceStateListener1Mock, times(0)).onAppStop();
            verify(mIVehiclePowerServiceStateListener2Mock, times(0)).onAppStop();
        }

        // Verification
        verify(mIVehiclePowerServiceStateListener1Mock, times(1)).onAppStop();
        verify(mIVehiclePowerServiceStateListener2Mock, times(1)).onAppStop();
    }

    /**
     * Verifies that the IndexOutOfBoundsException can be thrown in function onAppStop()
     *
     * @throws RemoteException
     */
    @Test
    public void onAppStopIndexOutOfBoundsExceptionTest() throws RemoteException {
        doThrow(new IndexOutOfBoundsException())
                .when(mIVehiclePowerServiceStateListener1Mock)
                .onAppStop();
        mVehiclePowerServiceProcessor.onAppStop();
        verify(mIVehiclePowerServiceStateListener1Mock).onAppStop();
        verify(mIVehiclePowerServiceStateListener2Mock).onAppStop();
    }

    /**
     * Verifies that the function onAppResume() can be called from interface
     * IVehiclePowerServiceStateListener.
     */
    @Test
    public void onAppResumeTest() {
        // Action
        try {
            mVehiclePowerServiceProcessor.onAppResume();
        } catch (RemoteException e) {
            verify(mIVehiclePowerServiceStateListener1Mock, times(0)).onAppResume();
            verify(mIVehiclePowerServiceStateListener2Mock, times(0)).onAppResume();
        }

        // Verification
        verify(mIVehiclePowerServiceStateListener1Mock, times(1)).onAppResume();
        verify(mIVehiclePowerServiceStateListener2Mock, times(1)).onAppResume();
    }

    /**
     * Verifies that the IndexOutOfBoundsException can be thrown in function onAppResume()
     *
     * @throws RemoteException
     */
    @Test
    public void onAppResumeIndexOutOfBoundsExceptionTest() throws RemoteException {
        doThrow(new IndexOutOfBoundsException())
                .when(mIVehiclePowerServiceStateListener1Mock)
                .onAppResume();
        mVehiclePowerServiceProcessor.onAppResume();
        verify(mIVehiclePowerServiceStateListener1Mock).onAppResume();
        verify(mIVehiclePowerServiceStateListener2Mock).onAppResume();
    }

    @Test
    public void onFwServiceRestartedForVps() throws RemoteException {
        reset(mVehiclePowerServiceManagerMock);

        mVehiclePowerServiceProcessor.onFwServiceRestarted(VEHICLE_POWER_SERVICE, null);

        verify(mVehiclePowerServiceManagerMock, times(1))
                .subscribeApp(
                        mVehiclePowerServiceProcessor,
                        InfotainmentStateService.class.getCanonicalName());

        verifyNoMoreInteractions(mVehiclePowerServiceManagerMock);
        verifyZeroInteractions(mIVehiclePowerServiceStateListener1Mock);
        verifyZeroInteractions(mIVehiclePowerServiceStateListener2Mock);
    }

    @Test
    public void onFwServiceRestartedNotForVps() throws RemoteException {
        reset(mVehiclePowerServiceManagerMock);

        mVehiclePowerServiceProcessor.onFwServiceRestarted("AnotherService", null);

        verifyZeroInteractions(mVehiclePowerServiceManagerMock);
        verifyZeroInteractions(mIVehiclePowerServiceStateListener1Mock);
        verifyZeroInteractions(mIVehiclePowerServiceStateListener2Mock);
    }
}
