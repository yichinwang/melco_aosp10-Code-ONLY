package com.mitsubishielectric.ahu.appservice.tbmfotaservice;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.os.IBinder;


import com.mitsubishielectric.ahu.appservice.tbmfotaservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleCfgManager.class, VehicleConfigManager.class, Context.class, LogUtility.class})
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

    /**
     * instance of IBinder
     */
    @Mock
    private IBinder mIBinder;

    @Mock
    VehicleConfigManager vehicleConfigManager;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
    }

    /**
     * @brief Method to test GetInstance.
     * @throws Exception : exception
     */
    @Test
    public void testGetInstance() throws Exception {
        mVehicleCfgManager = VehicleCfgManager.getInstance();
    }

    /**
     * @brief Method to test vehicle config read binder.
     * @throws Exception : exception
     */
    @Test
    public void setVehicleConfigReaderBinderTest_null() throws Exception {
        mVehicleCfgManager.setVehicleConfigReaderBinder(null);
    }

    @Test
    public void setVehicleConfigReaderBinderTest_notNull() throws Exception {
        IBinder binder = mock(IBinder.class);
        mVehicleCfgManager.setVehicleConfigReaderBinder(binder);
    }

    /**
     * @brief Method to test vehicle config write binder.
     * @throws Exception : exception
     */
    @Test
    public void setVehicleConfigWriterBinderTest_null() throws Exception {
        mVehicleCfgManager.setVehicleConfigWriterBinder(null);
    }

    @Test
    public void setVehicleConfigWriterBinderTest_notNull() throws Exception {
        IBinder binder = mock(IBinder.class);
        mVehicleCfgManager.setVehicleConfigWriterBinder(binder);
    }

    @Test
    public void testGetByte() throws Exception{
        VCByte value = new VCByte();
        int result = mVehicleCfgManager.getByte("test",value);
        Assert.assertEquals(0,result);
    }
}
