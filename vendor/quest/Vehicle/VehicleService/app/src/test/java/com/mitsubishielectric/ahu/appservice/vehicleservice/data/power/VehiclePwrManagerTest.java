package com.mitsubishielectric.ahu.appservice.vehicleservice.data.power;



import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import java.util.ArrayList;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IVehiclePowerServiceListener.Stub.class, VehiclePowerServiceManager.class})
public class VehiclePwrManagerTest {

    /**
     * Instance of the class.
     */
    @Mock
    VehiclePwrManager sVehiclePwrManager;

    /**
     * Instance of the class.
     */
    @Mock
    ArrayList<IVehiclePwrServiceListener> mVehiclePwrServiceListener;

    /**
     * Instance of the class.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of the class.
     */
    @Mock
    IBinder mBinder;

    /**
     * Instance of the class.
     */
    @Mock
    IVehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Instance of the class.
     */
    @Mock
    IVehiclePwrServiceListener vehiclePwrServiceListener;

    /**
     * Instance of the class.
     */
    VehiclePwrManager vehiclePwrManager;

    /**
     * Instance of the class.
     */
    @Mock
    VehiclePowerServiceManager mVehiclePowerServiceManager;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        suppress(constructor(IVehiclePowerServiceListener.Stub.class));
        PowerMockito.mockStatic(IVehiclePowerServiceListener.Stub.class);
        vehiclePwrManager = VehiclePwrManager.getInstance();
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
    }

    @Test
    public void testGetInstance() throws Exception {

        VehiclePwrManager result = VehiclePwrManager.getInstance();
        Assert.assertNotNull(result);
    }

    @Test
    public void testSetVehiclePowerServiceBinder() throws Exception {
        vehiclePwrManager.setVehiclePowerServiceBinder(mBinder);
    }

    @Test
    public void testStopProcessingComplete() throws Exception {
        vehiclePwrManager.stopProcessingComplete();
    }

    @Test
    public void testSubscribeVehiclePwrManager() throws Exception {
        vehiclePwrManager.subscribeVehiclePwrManager(vehiclePwrServiceListener);
    }

    @Test
    public void testNotifyStartComplete() throws Exception {
        vehiclePwrManager.notifyStartComplete();
    }
}
