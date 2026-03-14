package com.mitsubishielectric.ahu.appservice.rovfotaservice;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief test case for VehiclePowerManager.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehiclePowerManager.class, LogUtility.class, ExtSrvManager.class, VehiclePowerServiceManager.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class VehiclePowerManagerTest {

    /**
     * instance of VehiclePowerManager
     */
    private VehiclePowerManager mVehiclePowerManager;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    ExtSrvManager extSrvManager;

    @Mock
    VehiclePowerServiceManager vehiclePowerServiceManager;

    /**
     * Variable to store object of IVehiclePowerServiceListener
     */
    @Mock
    IVehiclePowerServiceListener mIVehiclePowerServiceListener;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        PowerMockito.when(VehiclePowerServiceManager.getInstance()).thenReturn(vehiclePowerServiceManager);
        mVehiclePowerManager = new VehiclePowerManager();
    }

    @Test
    public void testInit1() throws Exception {
        mVehiclePowerManager.init();
    }
    @Test
    public void testInit2() throws Exception {
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(null);
        mVehiclePowerManager.init();
    }


    @Test
    public void testSubscribe() throws Exception {
        mVehiclePowerManager.subscribe(mIVehiclePowerServiceListener);
    }

    @Test
    public void testSubscribe_exception() throws Exception {
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).subscribeApp(Mockito.any(), Mockito.anyString());
        mVehiclePowerManager.subscribe(mIVehiclePowerServiceListener);
    }

    @Test
    public void testSubscribeNull() throws Exception {
        mVehiclePowerManager.subscribe(null);
    }

    @Test
    public void testNotifyStartComplete() throws Exception {
        mVehiclePowerManager.notifyStartComplete();
    }

    @Test
    public void testNotifyStartComplete_exception() throws Exception {
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).startComplete(Mockito.anyString());
        mVehiclePowerManager.notifyStartComplete();
    }

    @Test
    public void testNotifyResumeComplete() throws Exception{
        mVehiclePowerManager.notifyResumeComplete();
    }


    @Test
    public void testNotifyResumeComplete_exception() throws Exception{
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).resumeCompleteApp(Mockito.anyString());
        mVehiclePowerManager.notifyResumeComplete();
    }

    @Test
    public void testNotifyRestartComplete() throws Exception{
        mVehiclePowerManager.notifyRestartComplete();
    }

    @Test
    public void testNotifyRestartComplete_exception() throws Exception{
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).restartCompleteApp(Mockito.anyString());
        mVehiclePowerManager.notifyRestartComplete();
    }

    @Test
    public void testStopProcessingComplete() throws Exception {
        mVehiclePowerManager.stopProcessingComplete();
    }

    @Test
    public void testStopProcessingComplete_exception() throws Exception {
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).stopCompleteApp(Mockito.anyString());
        mVehiclePowerManager.stopProcessingComplete();
    }
}
