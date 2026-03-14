/**
 * @file        VehiclePowerManagerTest.java
 * Class used to test vehiclePowerManager.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import static junit.framework.TestCase.assertNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 *  Class used to test vehiclePowerManager.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class,
        LogdogCyclicData.class, VehiclePowerServiceManager.class,
        ExtSrvManager.class, IVehiclePowerServiceListener.class, IVehiclePowerServiceListener.Stub.class})
public class VehiclePowerManagerTest {

    /**
     * Variable to store the instance of VehiclePowerServiceListener.
     */
    @Mock
    private VehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Variable to store the instance of VehiclePowerServiceManager.
     */
    private VehiclePowerServiceManager mVehiclePowerServiceManager;

    /**
     * Variable to store the instance of VehiclePowerManager.
     */
    private VehiclePowerManager mVehiclePowerManager;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.Stub.class);
        PowerMockito.suppress(methodsDeclaredIn(IVehiclePowerServiceListener.class));
        PowerMockito.suppress(methodsDeclaredIn(IVehiclePowerServiceListener.Stub.class));
        AlexaAdapterLog logUtility = mock(AlexaAdapterLog.class);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils",
                logUtility);
        mVehiclePowerServiceManager = PowerMockito.mock(VehiclePowerServiceManager.class);
        MockitoAnnotations.openMocks(this);
        mVehiclePowerManager = VehiclePowerManager.getInstance();
        Whitebox.setInternalState(mVehiclePowerManager, "mVehiclePowerServiceListener",
                mVehiclePowerServiceListener);
        Whitebox.setInternalState(VehiclePowerManager.class, "sVehiclePowerManager",
                mVehiclePowerManager);
        Whitebox.setInternalState(mVehiclePowerManager, "mLogUtility",
                logUtility);
        Whitebox.setInternalState(mVehiclePowerManager, "mVehiclePowerServiceManager",
                mVehiclePowerServiceManager);
    }

    /**
     * Method to test get_instance.
     */
    @Test
    public void test_getInstance() {
        VehiclePowerManager result = VehiclePowerManager.getInstance();
        assertEquals(mVehiclePowerManager, result);
    }

    /**
     * Method to test subscribe.
     */
    @Test
    public void test_subscribe() throws Exception {
        mVehiclePowerManager.subscribe();
        verify(mVehiclePowerServiceManager)
                .subscribeApp(mVehiclePowerServiceListener, Constants.CLASS_NAME);
    }

    /**
     * Method to test subscribe vpsManagerNull.
     */
    @Test
    public void test_subscribe_vpsManagerNull() throws Exception {
        Whitebox.setInternalState(mVehiclePowerManager, "mVehiclePowerServiceManager", (Object) null);
        mVehiclePowerManager.subscribe();
        verify(mVehiclePowerServiceManager, never())
                .subscribeApp(mVehiclePowerServiceListener, Constants.CLASS_NAME);
    }

    /**
     * Method to test subscribe vpsManagerThrowsException.
     */
    @Test
    public void test_subscribe_vpsManagerThrowsException() throws Exception {
        doThrow(RemoteException.class).when(mVehiclePowerServiceManager)
                .subscribeApp(any(), anyString());
        mVehiclePowerManager.subscribe();
        verify(mVehiclePowerServiceManager)
                .subscribeApp(mVehiclePowerServiceListener, Constants.CLASS_NAME);
    }

    /**
     * Method to test notifyStartComplete_start.
     */
    @Test
    public void test_notifyStartComplete_start() throws Exception {
        Whitebox.setInternalState(mVehiclePowerManager, "mVpsEventStatus",
                Constants.VehiclePowerStatus.START);
        mVehiclePowerManager.notifyStartComplete();
        verify(mVehiclePowerServiceManager).startComplete(Constants.CLASS_NAME);
    }

    /**
     * Method to test notifyStartComplete_resume.
     */
    @Test
    public void test_notifyStartComplete_resume() throws Exception {
        Whitebox.setInternalState(mVehiclePowerManager, "mVpsEventStatus",
                Constants.VehiclePowerStatus.RESUME);
        mVehiclePowerManager.notifyStartComplete();
        verify(mVehiclePowerServiceManager).resumeCompleteApp(Constants.CLASS_NAME);
    }

    /**
     * Method to test notifyStartComplete_restart.
     */
    @Test
    public void test_notifyStartComplete_restart() throws Exception {
        Whitebox.setInternalState(mVehiclePowerManager, "mVpsEventStatus",
                Constants.VehiclePowerStatus.RESTART);
        mVehiclePowerManager.notifyStartComplete();
        verify(mVehiclePowerServiceManager).restartCompleteApp(Constants.CLASS_NAME);
    }

    /**
     * Method to test notify notifyStartComplete eventInvalid.
     */
    @Test
    public void test_notifyStartComplete_eventInvalid() throws Exception {
        Whitebox.setInternalState(mVehiclePowerManager, "mVpsEventStatus",
                -1);
        mVehiclePowerManager.notifyStartComplete();
        verify(mVehiclePowerServiceManager, never()).restartCompleteApp(Constants.CLASS_NAME);
    }

    /**
     * Method to test notify notifyStartComplete_vpsMgrThrowException.
     */
    @Test
    public void test_notifyStartComplete_vpsMgrThrowException() throws Exception {
        doThrow(RemoteException.class).when(mVehiclePowerServiceManager)
                .restartCompleteApp(Constants.CLASS_NAME);
        Whitebox.setInternalState(mVehiclePowerManager, "mVpsEventStatus",
                Constants.VehiclePowerStatus.RESTART);
        mVehiclePowerManager.notifyStartComplete();
        verify(mVehiclePowerServiceManager).restartCompleteApp(Constants.CLASS_NAME);
    }

    /**
     * Method to test notify notifyStartComplete_vpsMgrNull.
     */
    @Test
    public void test_notifyStartComplete_vpsMgrNull() throws Exception {
        Whitebox.setInternalState(mVehiclePowerManager, "mVehiclePowerServiceManager",
                (Object) null);
        Whitebox.setInternalState(mVehiclePowerManager, "mVpsEventStatus",
                Constants.VehiclePowerStatus.RESTART);
        mVehiclePowerManager.notifyStartComplete();
        verify(mVehiclePowerServiceManager, never()).restartCompleteApp(Constants.CLASS_NAME);
    }

    /**
     * Method to test stopProcessingComplete.
     */
    @Test
    public void test_stopProcessingComplete() throws Exception {
        mVehiclePowerManager.stopProcessingComplete();
        verify(mVehiclePowerServiceManager).stopCompleteApp(Constants.CLASS_NAME);
    }

    /**
     * Method to test stopProcessingComplete vpsMgrException.
     */
    @Test
    public void test_stopProcessingComplete_vpsMgrException() throws Exception {
        doThrow(RemoteException.class).when(mVehiclePowerServiceManager)
                .stopCompleteApp(Constants.CLASS_NAME);
        mVehiclePowerManager.stopProcessingComplete();
        verify(mVehiclePowerServiceManager).stopCompleteApp(Constants.CLASS_NAME);
    }

    /**
     * Method to test stopProcessingComplete vpsMgrNull.
     */
    @Test
    public void test_stopProcessingComplete_vpsMgrNull() throws Exception {
        Whitebox.setInternalState(mVehiclePowerManager, "mVehiclePowerServiceManager",
                (Object) null);
        mVehiclePowerManager.stopProcessingComplete();
        verify(mVehiclePowerServiceManager, never()).stopCompleteApp(Constants.CLASS_NAME);
    }

    /**
     * Method to test init.
     */
    @Test
    public void test_init() {
        ExtSrvManager extSrvMgr = mock(ExtSrvManager.class);
        Whitebox.setInternalState(ExtSrvManager.class, "sInstance", extSrvMgr);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvMgr);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvMgr.getService(Const.VEHICLE_POWER_SERVICE))
                .thenReturn(iBinder);
        VehiclePowerManager.IVehiclePowerServiceListener listener
                = mock(VehiclePowerManager.IVehiclePowerServiceListener.class);
        Whitebox.setInternalState(mVehiclePowerManager, "mVehiclePowerServiceListener",
                (Object) null);
        mVehiclePowerManager.init(listener);
        mVehiclePowerServiceListener = Whitebox.getInternalState(mVehiclePowerManager,
                "mVehiclePowerServiceListener");
        assertNotNull(mVehiclePowerServiceListener);
    }

    /**
     * Method to test init vpsServiceNull.
     */
    @Test
    public void test_init_vpsServiceNull() {
        ExtSrvManager extSrvMgr = mock(ExtSrvManager.class);
        Whitebox.setInternalState(ExtSrvManager.class, "sInstance", extSrvMgr);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvMgr);
        when(extSrvMgr.getService(Const.VEHICLE_POWER_SERVICE))
                .thenReturn(null);
        VehiclePowerManager.IVehiclePowerServiceListener listener
                = mock(VehiclePowerManager.IVehiclePowerServiceListener.class);
        Whitebox.setInternalState(mVehiclePowerManager, "mVehiclePowerServiceListener",
                (Object) null);
        mVehiclePowerManager.init(listener);
        mVehiclePowerServiceListener = Whitebox.getInternalState(mVehiclePowerManager,
                "mVehiclePowerServiceListener");
        assertNull(mVehiclePowerServiceListener);
    }

    /**
     * Method to test init vpsServiceListenerNonNull.
     */
    @Test
    public void test_init_vpsServiceListenerNonNull() {
        ExtSrvManager extSrvMgr = mock(ExtSrvManager.class);
        Whitebox.setInternalState(ExtSrvManager.class, "sInstance", extSrvMgr);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvMgr);
        when(extSrvMgr.getService(Const.VEHICLE_POWER_SERVICE))
                .thenReturn(mock(IBinder.class));
        VehiclePowerManager.IVehiclePowerServiceListener listener
                = mock(VehiclePowerManager.IVehiclePowerServiceListener.class);
        Whitebox.setInternalState(mVehiclePowerManager, "mVehiclePowerServiceListener",
                mVehiclePowerServiceListener);
        mVehiclePowerManager.init(listener);
        mVehiclePowerServiceListener = Whitebox.getInternalState(mVehiclePowerManager,
                "mVehiclePowerServiceListener");
        assertNotNull(mVehiclePowerServiceListener);
    }

    /**
     * Method to test init extSrvManagerNull.
     */
    @Test
    public void test_init_extSrvManagerNull() {
        ExtSrvManager extSrvMgr = mock(ExtSrvManager.class);
        Whitebox.setInternalState(ExtSrvManager.class, "sInstance", extSrvMgr);
        when(ExtSrvManager.getInstance()).thenReturn(null);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvMgr.getService(Const.VEHICLE_POWER_SERVICE))
                .thenReturn(iBinder);
        VehiclePowerManager.IVehiclePowerServiceListener listener
                = mock(VehiclePowerManager.IVehiclePowerServiceListener.class);
        Whitebox.setInternalState(mVehiclePowerManager, "mVehiclePowerServiceListener",
                (Object) null);
        mVehiclePowerManager.init(listener);
        mVehiclePowerServiceListener = Whitebox.getInternalState(mVehiclePowerManager,
                "mVehiclePowerServiceListener");
        assertNull(mVehiclePowerServiceListener);
    }

    /**
     * Method to test setVpsEventStatus.
     */
    @Test
    public void test_setVpsEventStatus() {
        int vpsEventStatus = Constants.VehiclePowerStatus.RESTART;
        mVehiclePowerManager.setVpsEventStatus(vpsEventStatus);
        int status = Whitebox.getInternalState(mVehiclePowerManager, "mVpsEventStatus");
        assertEquals(vpsEventStatus, status);
    }

    /**
     * Method to test un subscribe.
     */
    @Test
    public void test_unSubscribe() throws Exception {
        mVehiclePowerManager.unsubscribeApp();
        verify(mVehiclePowerServiceManager)
                .unsubscribe(mVehiclePowerServiceListener, Constants.CLASS_NAME);
    }

    /**
     * Method to test un subscribe vpsManagerNull.
     */
    @Test
    public void test_unSubscribe_vpsManagerNull() throws Exception {
        Whitebox.setInternalState(mVehiclePowerManager, "mVehiclePowerServiceManager", (Object) null);
        mVehiclePowerManager.unsubscribeApp();
        verify(mVehiclePowerServiceManager, never())
                .unsubscribe(mVehiclePowerServiceListener, Constants.CLASS_NAME);
    }

    /**
     * Method to test un subscribe vpsManagerThrowsException.
     */
    @Test
    public void test_unSubscribe_vpsManagerThrowsException() throws Exception {
        doThrow(RemoteException.class).when(mVehiclePowerServiceManager)
                .unsubscribe(any(), anyString());
        mVehiclePowerManager.unsubscribeApp();
        verify(mVehiclePowerServiceManager)
                .unsubscribe(mVehiclePowerServiceListener, Constants.CLASS_NAME);
    }
}