package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power;


import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.when;


@RunWith(PowerMockRunner.class)
@PrepareForTest({VehiclePwrManager.class, IBinder.class, VehiclePowerServiceManager.class
        , VehicleConfigManager.class})
public class VehiclePwrManagerTest {

    /**
     * Variable to store mock object of VehiclePwrManager
     */
    VehiclePwrManager vehiclePwrManager;

    /**
     * Variable to store mock object of Ibinder
     */
    @Mock
    IBinder iBinder;

    /**
     * Variable to store mock object of IVehiclePowerServiceListener
     */
    IVehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Variable to store mock object of VehiclePowerServiceManager
     */
    @Mock
    VehiclePowerServiceManager vehiclePowerServiceManager;

    Object mVehiclePowerServiceListenerObject;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vehiclePowerServiceManager);
        vehiclePwrManager = VehiclePwrManager.getInstance();
        mVehiclePowerServiceListenerObject = setField("mVehiclePowerServiceListener");
    }

    /**
     * Object  to store mock object of getInstance
     */
    private Object setField(String fieldName) throws Exception {
        Field privateField = vehiclePwrManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(vehiclePwrManager);
    }

    /**
     * Variable to store mock object of getInstance
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(vehiclePwrManager);
    }

    /**
     * Variable to store mock object of setVehiclePowerServiceBinder
     */
    @Test
    public void test_setVehiclePowerServiceBinder() throws RemoteException {
        vehiclePwrManager.setVehiclePowerServiceBinder(iBinder);
    }

    /**
     * Variable to store mock object of setVehiclePowerServiceBinder
     */
    @Test
    public void test_setVehiclePowerServiceBinder_else() throws RemoteException {
        vehiclePwrManager.setVehiclePowerServiceBinder(null);
    }

    /**
     * Variable to store mock object of Subscribeservice
     */
    @Test
    public void test_subscribeService_else() throws RemoteException {
        when(VehiclePowerServiceManager.getInstance()).thenReturn(null);
        vehiclePwrManager.setVehiclePowerServiceBinder(iBinder);
    }

    /**
     * Variable to store mock object of Subscribeservice
     */
    @Test
    public void test_subscribeService_catch() throws RemoteException {
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).subscribeApp(any(IVehiclePowerServiceListener.Stub.class), any(String.class));
        vehiclePwrManager.setVehiclePowerServiceBinder(iBinder);
    }

    /**
     * Variable to store mock object of onAppStart
     */
    @Test
    public void test_onAppStart() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "onAppStart");
    }

    /**
     * Variable to store mock object of onAppStart
     */
    @Test
    public void test_onAppRestart() throws Exception {
        Mockito.doThrow(RemoteException.class).when(vehiclePowerServiceManager).restartCompleteApp(any(String.class));
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "onAppRestart");
    }

    /**
     * Variable to store mock object of onAppStop
     */
    @Test
    public void test_onAppStop() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "onAppStop");
    }

    /**
     * Variable to store mock object of onAppResume
     */
    @Test
    public void test_onAppResume() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "onAppResume");
    }

    /**
     * Variable to store mock object of notifyStartComplete
     */
    @Test
    public void test_notifyStartComplete() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "notifyStartComplete");
    }

    /**
     * Variable to store mock object of stopProcessingComplete
     */
    @Test
    public void test_stopProcessingComplete() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "stopProcessingComplete");
    }

    /**
     * Variable to store mock object of notifyVehiclePwrServiceListener
     */
    @Test
    public void test_notifyVehiclePwrServiceListener() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "notifyVehiclePwrServiceListener", 1);
    }

    /**
     * Variable to store mock object of startQueueAndVcpuCommunication
     */
    @Test
    public void test_startQueueAndVcpuCommunication() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "startQueueAndVcpuCommunication");
    }

    /**
     * Variable to store mock object of clearQueueAndVcpuCommunication
     */
    @Test
    public void test_clearQueueAndVcpuCommunication() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListenerObject, "clearQueueAndVcpuCommunication");
    }
}