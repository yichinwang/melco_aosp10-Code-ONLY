package com.mitsubishielectric.ahu.appservice.tbmfotaservice;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter.TbmFotaArbiterManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.ism.IsmManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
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
@PrepareForTest({VehiclePowerManager.class, IsmManager.class, TbmFotaArbiterManager.class, VehiclePowerServiceManager.class, LogUtility.class, ExtSrvManager.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class VehiclePowerManagerTest {

    @Mock
    ExtSrvManager extSrvManager;
    @Mock
    VehiclePowerServiceManager vehiclePowerServiceManager;
    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;
    /**
     * Variable to store object of IVehiclePowerServiceListener
     */
    @Mock
    IVehiclePowerServiceListener mIVehiclePowerServiceListener;
    /**
     * instance of VehiclePowerManager
     */
    private VehiclePowerManager mVehiclePowerManager;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehiclePowerManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.mockStatic(IsmManager.class);
        PowerMockito.mockStatic(TbmFotaArbiterManager.class);

        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vehiclePowerServiceManager);


        mVehiclePowerManager = new VehiclePowerManager();
    }

    @Test
    public void testInit_ifIf() throws Exception {
        when(extSrvManager.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(mock(IBinder.class));
        mVehiclePowerManager.init();
    }

    @Test
    public void testInit_ifElse() throws Exception {
        when(extSrvManager.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(null);
        mVehiclePowerManager.init();
    }


    @Test
    public void testSubscribe() throws Exception {
        mVehiclePowerManager.subscribe(mIVehiclePowerServiceListener);
    }

    @Test
    public void testSubscribe_exception() throws Exception {
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).subscribeApp(mIVehiclePowerServiceListener, TbmFotaServiceConstants.SERVICE_CLASS_NAME);
        mVehiclePowerManager.subscribe(mIVehiclePowerServiceListener);
    }

    @Test
    public void testNotifyStartComplete() throws Exception {
        mVehiclePowerManager.notifyStartComplete();
    }

    @Test
    public void testNotifyStartComplete_exception() throws Exception {
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).startComplete(TbmFotaServiceConstants.SERVICE_CLASS_NAME);

        mVehiclePowerManager.notifyStartComplete();
    }

    @Test
    public void testStopProcessingComplete() throws Exception {
        mVehiclePowerManager.stopProcessingComplete();
    }

    @Test
    public void testStopProcessingComplete_exception() throws Exception {
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).stopCompleteApp(TbmFotaServiceConstants.SERVICE_CLASS_NAME);
        mVehiclePowerManager.stopProcessingComplete();
    }


    @Test
    public void testNotifyRestartComplete() throws Exception {
        mVehiclePowerManager.notifyRestartComplete();
    }

    @Test
    public void testNotifyRestartComplete_exception() throws Exception {
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).restartCompleteApp(TbmFotaServiceConstants.SERVICE_CLASS_NAME);

        mVehiclePowerManager.notifyRestartComplete();
    }

    @Test
    public void testNotifyResumeComplete() throws Exception {
        mVehiclePowerManager.notifyResumeComplete();
    }

    @Test
    public void testNotifyResumeComplete_exception() throws Exception {
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).resumeCompleteApp(TbmFotaServiceConstants.SERVICE_CLASS_NAME);

        mVehiclePowerManager.notifyResumeComplete();
    }

    @Test
    public void testInit_else() throws Exception {
        when(ExtSrvManager.getInstance()).thenReturn(null);
        mVehiclePowerManager.init();
    }
}
