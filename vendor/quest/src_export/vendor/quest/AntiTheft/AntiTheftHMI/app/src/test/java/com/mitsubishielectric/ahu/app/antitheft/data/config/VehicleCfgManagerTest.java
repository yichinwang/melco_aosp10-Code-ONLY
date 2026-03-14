package com.mitsubishielectric.ahu.app.antitheft.data.config;

import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.times;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.when;


@RunWith(PowerMockRunner.class)
@PrepareForTest({TraceLog.class,
        VehicleConfigManager.class,
        LogUtility.class,
        VehicleCfgManager.class, Log.class})
public class VehicleCfgManagerTest {

    /**
     * Instance of mock object of VehicleCfgManager
     */
    VehicleCfgManager mVehicleCfgManager;

    /**
     * Instance of mock of Binder
     */
    @Mock
    Binder mBinder;

    /**
     * Instance VehicleConfigManager
     */
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Instance of LogUtility
     */
    LogUtility mLogUtility;

    /**
     * Instace of mock object of VCByte
     */
    @Mock
    VCByte mVCByte;

    /**
     * string variable for key to set binder
     */
    private String key = "abc";

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to verify getInstance
     */
    @Test
    public void test_getInstance() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        Assert.assertNotNull(mVehicleCfgManager);
    }

    /**
     * Method to verify setVehicleConfigReaderBinder method
     */
    @Test
    public void test_setVehicleConfigReaderBinder() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(VehicleConfigManager.class, "setReaderBinder", IBinder.class));
        mVehicleCfgManager.setVehicleConfigReaderBinder(mBinder);
    }

    /**
     * Method to verify setVehicleConfigReaderBinder method
     */
    @Test
    public void test_setVehicleConfigReaderBinder_null() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mVehicleCfgManager.setVehicleConfigReaderBinder(null);
    }

    /**
     * Method to verify setVehicleConfigWriterBinder method
     */
    @Test
    public void test_setVehicleConfigWriterBinder() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(VehicleConfigManager.class, "setWriterBinder", IBinder.class));
        mVehicleCfgManager.setVehicleConfigWriterBinder(mBinder);

    }

    /**
     * Method to verify setVehicleConfigWriterBinder method
     */
    @Test
    public void test_setVehicleConfigWriterBinder_null() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mVehicleCfgManager.setVehicleConfigWriterBinder(null);

    }

    /**
     * Method to verify getByte method
     */
    @Test
    public void test_getByte() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mVehicleConfigManager = mock(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        int result = mVehicleCfgManager.getByte(key, mVCByte);
        Assert.assertEquals(0, result);
    }

}
