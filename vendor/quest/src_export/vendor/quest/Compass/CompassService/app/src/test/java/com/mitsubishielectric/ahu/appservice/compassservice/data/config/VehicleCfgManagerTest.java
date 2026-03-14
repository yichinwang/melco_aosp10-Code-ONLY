package com.mitsubishielectric.ahu.appservice.compassservice.data.config;

import android.os.Binder;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.compassservice.data.compass.CompassManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.compass.LocationTracker;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleCfgManager.class,
        VCString.class, CompassManager.class,
        VehicleConfigManager.class, VCString.class,
        LogUtility.class, VCByte.class, Looper.class})
public class VehicleCfgManagerTest {
    /**
     * variable which hold VehicleCfgManager mock reference
     */
    @InjectMocks
    VehicleCfgManager mVehicleCfgManager;

    @Mock
    VehicleConfigManager mVehicleConfigManager;


    @Mock
    Looper mLooper;

    /**
     * variable hold Binder mock reference
     */
    @Mock
    Binder mBinder;

    @Mock
    VCString mVCString = new VCString();

    @Mock
    VCByte mVCByte = new VCByte();

    @Mock
    private LogUtility logUtility;


    @Before
    public void setUp()  {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.when(VehicleConfigManager.getInstance()).thenAnswer((Answer<VehicleConfigManager>) invocation -> mVehicleConfigManager);


        mVehicleCfgManager = VehicleCfgManager.getInstance();
    }

    /**
     * method to verify constructor
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(mVehicleCfgManager);
    }

    /**
     * Test to verify setVehicleConfigBinder method
     */
    @Test
    public void test_setVehicleConfigBinder() {
        PowerMockito.mockStatic(Looper.class);
        PowerMockito.when(Looper.myLooper()).thenAnswer((Answer<Looper>) invocation -> mLooper);
        PowerMockito.mockStatic(CompassManager.class);
        CompassManager compassManager =  mock(CompassManager.class);
        PowerMockito.when(CompassManager.getInstance()).thenAnswer((Answer<CompassManager>) invocation -> compassManager);
        mVehicleCfgManager.setVehicleConfigBinder(mBinder);
    }

    /**
     * Test to verify setVehicleConfigBinder method
     */
    @Test
    public void test_setVehicleConfigBinder_null() {
        PowerMockito.suppress(PowerMockito.constructor(CompassManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "error", int.class, String.class));
        mVehicleCfgManager.setVehicleConfigBinder(null);
    }

    /**
     *Test method to  verify getString method
     */
    @Test
    public void test_getString() {
        int status = mVehicleCfgManager.getString("abc",mVCString);
        Assert.assertEquals(0, status);
    }

    /**
     *Test method to  verify getString method
     */
    @Test
    public void test_getByte() {
        int status = mVehicleCfgManager.getByte("abc",mVCByte);
        Assert.assertEquals(0, status);
    }

    /**
     * Test method to verify notifyBinderReceived method
     */
    @Test
    public void test_notifyBinderReceived() throws Exception {
        PowerMockito.mockStatic(Looper.class);
        PowerMockito.when(Looper.myLooper()).thenAnswer((Answer<Looper>) invocation -> mLooper);
        PowerMockito.mockStatic(CompassManager.class);

        CompassManager compassManager =  mock(CompassManager.class);
        PowerMockito.when(CompassManager.getInstance()).thenAnswer((Answer<CompassManager>) invocation -> compassManager);
        Whitebox.invokeMethod(mVehicleCfgManager, "notifyBinderReceived");
    }

    /**
     * Test method to verify notifyBinderReceived method
     */
    @Test
    public void test_constructor() throws Exception {
        Whitebox.invokeConstructor(VehicleCfgManager.class);
    }

}
