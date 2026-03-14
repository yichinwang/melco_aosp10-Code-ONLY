/**
 * @file        AlexaVehicleConfigManagerTest.java
 * Class used to test AlexaVehicleConfigManager.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import static junit.framework.TestCase.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Handler;
import android.os.IBinder;
import android.os.SharedMemory;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * Class used to test AlexaVehicleConfigManager.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class,
        LogdogCyclicData.class, SharedMemory.class,
        ExtSrvManager.class, VehicleConfigManager.class,
        AlexaVehicleConfigManager.class})
public class AlexaVehicleConfigManagerTest {

    /**
     * Variable to store the object of Handler.
     */
    @Mock
    private Handler mHandler;

    /**
     * Variable to store the object of Runnable.
     */
    @Mock
    private Runnable mCheckVehicleConfigManagerBinderAction;

    /**
     * Variable to store the object of AlexaVehicleConfigManager.
     */
    private AlexaVehicleConfigManager mAlexaVehicleConfigManager;

    /**
     * Variable to store the object of VehicleConfigManager.
     */
    private VehicleConfigManager mVehicleConfigManager;

    /**
     * Variable to store the object of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mExtSrvManager = mock(ExtSrvManager.class);
        mVehicleConfigManager = mock(VehicleConfigManager.class);
        AlexaAdapterLog alexaAdapterLog = mock(AlexaAdapterLog.class);
        PowerMockito.whenNew(AlexaAdapterLog.class)
                .withAnyArguments()
                .thenReturn(alexaAdapterLog);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils",
                alexaAdapterLog);
        when(AlexaAdapterLog.getLogInstance())
                .thenReturn(alexaAdapterLog);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(mExtSrvManager);
        PowerMockito.when(VehicleConfigManager.getInstance())
                .thenReturn(mVehicleConfigManager);
        MockitoAnnotations.openMocks(this);
        mAlexaVehicleConfigManager = AlexaVehicleConfigManager.getInstance();
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfigManager",
                mVehicleConfigManager);
    }

    /**
     * Method to test get instance.
     */
    @Test
    public void test_getInstance() {
        AlexaVehicleConfigManager result = AlexaVehicleConfigManager.getInstance();
        assertEquals(mAlexaVehicleConfigManager, result);
    }

    /**
     * Method to test init.
     */
    @Test
    public void test_init() {
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mHandler",
                mHandler);
        IBinder iBinder = mock(IBinder.class);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE))
                .thenReturn(iBinder);
        mAlexaVehicleConfigManager.init();
        PowerMockito.verifyStatic(VehicleConfigManager.class, times(1));
        VehicleConfigManager.setReaderBinder(iBinder);
    }

    /**
     * Method to test init.
     */
    @Test
    public void test_init_extSrvNull() {
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(null);
        IBinder iBinder = mock(IBinder.class);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE))
                .thenReturn(iBinder);
        mAlexaVehicleConfigManager.init();
        PowerMockito.verifyStatic(VehicleConfigManager.class, never());
        VehicleConfigManager.setReaderBinder(iBinder);
    }

    /**
     * Method to test set binder.
     */
    @Test
    public void test_setBinder() {
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mHandler", mHandler);
        IBinder iBinder = mock(IBinder.class);
        mAlexaVehicleConfigManager.setBinder(iBinder);
        PowerMockito.verifyStatic(VehicleConfigManager.class, times(1));
        VehicleConfigManager.setReaderBinder(iBinder);
    }

    /**
     * Method to test set binder null.
     */
    @Test
    public void test_setBinder_iBinderNull() {
        Whitebox.setInternalState(mAlexaVehicleConfigManager,
                "mHandler", mHandler);
        mAlexaVehicleConfigManager.setBinder(null);
        verify(mHandler).postDelayed(any(), anyLong());
    }

    /**
     * Method to test set binder null.
     */
    @Test
    public void test_setBinder_handlerNull() {
        Whitebox.setInternalState(mAlexaVehicleConfigManager,
                "mHandler", (Object) null);
        mAlexaVehicleConfigManager.setBinder(null);
        verify(mHandler, never()).postDelayed(any(), anyLong());
    }

    /**
     * Method to test set binder internal state.
     */
    @Test
    public void test_checkVehicleConfigManagerBinderAction_run() {
        Runnable action = Whitebox.getInternalState(mAlexaVehicleConfigManager,
                "mCheckVehicleConfigManagerBinderAction");
        action.run();
        verify(mExtSrvManager).getService(Const.VEHICLE_CONFIG_READER_SERVICE);
    }

    /**
     * Method to test set binder internal state.
     */
    @Test
    public void test_checkVehicleConfigManagerBinderAction_runExtSrvNull() {
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(null);
        Runnable action = Whitebox.getInternalState(mAlexaVehicleConfigManager,
                "mCheckVehicleConfigManagerBinderAction");
        action.run();
        verify(mExtSrvManager, never()).getService(Const.VEHICLE_CONFIG_READER_SERVICE);
    }

    /**
     * Method to test get string.
     */
    @Test
    public void test_getString() {
        String key = Constants.VehicleProxy.VEHICLE_MODEL;
        String result = mAlexaVehicleConfigManager.getString(key);
        ArgumentCaptor<String> keyCapture = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<VCString> argumentCaptor = ArgumentCaptor.forClass(VCString.class);
        verify(mVehicleConfigManager).getString(keyCapture.capture(), argumentCaptor.capture());
        assertEquals(argumentCaptor.getValue().value, result);
    }

    /**
     * Method to test get string.
     */
    @Test
    public void test_getString_vehicleConfigManagerNull() {
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfigManager", (Object) null);
        String key = Constants.VehicleProxy.VEHICLE_MODEL;
        mAlexaVehicleConfigManager.getString(key);
        verify(mVehicleConfigManager, never()).getString(anyString(), any());
    }

    /**
     * Method to test get int.
     */
    @Test
    public void test_getInt() {
        String vehicleYear = Constants.VehicleProxy.MODEL_YEAR;
        int result = mAlexaVehicleConfigManager.getInt(vehicleYear);
        ArgumentCaptor<String> keyCapture = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<VCInt> argumentCaptor = ArgumentCaptor.forClass(VCInt.class);
        verify(mVehicleConfigManager).getInt(keyCapture.capture(), argumentCaptor.capture());
        assertEquals(result, argumentCaptor.getValue().value);
    }

    /**
     * Method to test get int.
     */
    @Test
    public void test_getInt_vehicleConfigManagerNull() {
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfigManager", (Object) null);
        String vehicleYear = Constants.VehicleProxy.MODEL_YEAR;
        mAlexaVehicleConfigManager.getInt(vehicleYear);
        verify(mVehicleConfigManager, never()).getInt(anyString(), any());
    }

    /**
     * Method to test getVehicleConfiguration_notNull.
     */
    @Test
    public void test_getVehicleConfiguration_notNull() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        assertEquals(vehicleConfig, mAlexaVehicleConfigManager.getVehicleConfiguration());
    }

    /**
     * Method to test validateVehicleModel.
     */
    @Test
    public void test_validateVehicleModel() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        when(vehicleConfig.getVehicleModel())
                .thenReturn(Constants.VehicleModelString.HDCC);
        assertTrue(mAlexaVehicleConfigManager.validateVehicleModel(Constants.getGen4BaseModels()));
    }

    /**
     * Method to test validateVehicleModel_vehicleConfigNull.
     */
    @Test
    public void test_validateVehicleModel_vehicleConfigNull() {
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                (Object) null);
        assertFalse(mAlexaVehicleConfigManager.validateVehicleModel(Constants.getGen4BaseModels()));
    }

    /**
     * Method to test validateVehicleModel_vehicleModelNull.
     */
    @Test
    public void test_validateVehicleModel_vehicleModelNull() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        when(vehicleConfig.getVehicleModel())
                .thenReturn(null);
        assertFalse(mAlexaVehicleConfigManager.validateVehicleModel(Constants.getGen4BaseModels()));
    }

    /**
     * Method to test getVehicleConfiguration_Null.
     */
    @Test
    public void test_getVehicleConfiguration_Null() throws Exception {
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfigManager", (Object) null);
        Whitebox.invokeMethod(mAlexaVehicleConfigManager, "getVehicleConfiguration");
    }
}