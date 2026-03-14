package com.mitsubishielectric.ahu.appservice.rovfotaservice;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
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
@PrepareForTest({VehicleCfgManagerTest.class, LogUtility.class,VehicleConfigManager.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class VehicleCfgManagerTest {

    /**
     * instance of VehiclePowerManager
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    VehicleConfigManager vehicleConfigManager;


    /**
     * Variable to store object of IBinder
     */
    @Mock
    IBinder mIBinder;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        mVehicleCfgManager = VehicleCfgManager.getInstance();

    }

    @Test
    public void testSetVehicleConfigReaderBinder() throws Exception {
        mVehicleCfgManager.setVehicleConfigReaderBinder(mIBinder);
    }

    @Test
    public void testSetVehicleConfigReaderBinderNull() throws Exception {
        mVehicleCfgManager.setVehicleConfigReaderBinder(null);
    }

    @Test
    public void testSetVehicleConfigWriterBinder() throws Exception {
        mVehicleCfgManager.setVehicleConfigWriterBinder(mIBinder);
    }

    @Test
    public void testSetVehicleConfigWriterBinderNull() throws Exception {
        mVehicleCfgManager.setVehicleConfigWriterBinder(null);
    }

    @Test
    public void testGetByte() throws Exception {
        mVehicleCfgManager.getByte("mykey",null);
    }


}
