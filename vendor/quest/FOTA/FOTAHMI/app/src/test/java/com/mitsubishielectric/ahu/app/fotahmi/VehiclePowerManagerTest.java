package com.mitsubishielectric.ahu.app.fotahmi;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ExtSrvManager.class,VehiclePowerServiceManager.class, VehicleConfigManager.class})
public class VehiclePowerManagerTest {

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    VehiclePowerManager vehiclePowerManager;

    @Mock
    ExtSrvManager extSrvManager;

    @Mock
    VehiclePowerServiceManager vehiclePowerServiceManager;

    @Mock
    VehicleConfigManager vehicleConfigManager;




    @Before
    public void setup() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);

        vehiclePowerManager = new VehiclePowerManager();
        Field vehiclePowerServiceManager = VehiclePowerManager.class.getDeclaredField("mVehiclePowerServiceManager");
        vehiclePowerServiceManager.setAccessible(true);
        vehiclePowerServiceManager.set(vehiclePowerManager,mock(VehiclePowerServiceManager.class));
    }

    @Test
    public void testInit_if() throws Exception{
        vehiclePowerManager.init();
    }

    @Test
    public void testInit_else() throws Exception{
        when(ExtSrvManager.getInstance()).thenReturn(null);

        vehiclePowerManager.init();
    }

    @Test
    public void testSubscribe() throws Exception{
        vehiclePowerManager.subscribe(mock(IVehiclePowerServiceListener.class));
    }

    @Test
    public void testStopProcessingComplete() throws Exception{

        vehiclePowerManager.stopProcessingComplete();
    }

    @Test
    public void testNotifyStartComplete() throws Exception{
        vehiclePowerManager.notifyStartComplete();
    }

    @Test
    public void testResumeComplete() throws Exception{
        vehiclePowerManager.resumeComplete();
    }

    @Test
    public void testRestartComplete() throws Exception{
        vehiclePowerManager.restartComplete();
    }

    @Test
    public void testGetCountryCode() throws Exception{
        int result = vehiclePowerManager.getCountryCode();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetECallButtonValue() throws Exception{
        int result = vehiclePowerManager.getECallButtonValue();
        Assert.assertEquals(0,result);

    }

}
