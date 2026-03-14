/**
 * @file        AlexaPhoneManagerTest.java
 * Class used to test AlexaPhoneManager class.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.phone;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import static junit.framework.TestCase.assertFalse;
import static junit.framework.TestCase.assertNull;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaPhoneListener;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterServiceManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Class used to test AlexaPhoneManager class.
 */


@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, AlexaAdapterServiceManager.class,
        DeviceData.class})
public class AlexaPhoneManagerTest {

    /**
     * Variable to store the mock object of {@link AlexaPhoneNotification}
     */
    @Mock
    private AlexaPhoneNotification mAlexaPhoneNotification;

    /**
     * Variable to store the mock object of hashmap.
     */
    @Mock
    private HashMap<String, CarPlayConnectionState> mConnectionStateHashMap;

    /**
     * Variable to store the object of LogUtility.
     */
    private AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the object of AlexaPhoneManager
     */
    private AlexaPhoneManager mAlexaPhoneManager;

    /**
     * Variable to store the object of ServiceConnection.
     */
    private ServiceConnection mDeviceManagerConnection;

    /**
     * Variable to store the object of IDeviceManagerMediaCallbacks.
     */
    private IDeviceManagerMediaCallbacks mDeviceManagerMediaCallbacks;

    /**
     * Variable to store the object of BluetoothAdapter.
     */
    private BluetoothAdapter mBluetoothAdapter;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(DeviceData.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.suppress(methodsDeclaredIn(AlexaAdapterLog.class));
        mLogUtility = mock(AlexaAdapterLog.class);
        mAlexaPhoneManager = new AlexaPhoneManager();
        MockitoAnnotations.openMocks(this);
        Whitebox.setInternalState(mAlexaPhoneManager,
                "mAlexaPhoneNotification",
                mAlexaPhoneNotification);
        Whitebox.setInternalState(mAlexaPhoneManager, "mLogUtility",
                mLogUtility);
        mDeviceManagerConnection = Whitebox.getInternalState(mAlexaPhoneManager,
                "mDeviceManagerConnection");
        mDeviceManagerMediaCallbacks = Whitebox.getInternalState(mAlexaPhoneManager,
                "mDeviceManagerMediaCallbacks");
        mBluetoothAdapter = mock(BluetoothAdapter.class);
        Whitebox.setInternalState(mAlexaPhoneManager, "mBluetoothAdapter", mBluetoothAdapter);
    }

    /**
     * Method to test test register alexa phone listener.
     */
    @Test
    public void test_registerAlexaPhoneListener() {
        IAlexaPhoneListener listener = mock(IAlexaPhoneListener.class);
        mAlexaPhoneManager.registerAlexaPhoneListener(listener);
        verify(mAlexaPhoneNotification).registerAlexaPhoneListener(listener);
    }

    /**
     * Method to test test unregister alexa phone listener.
     */
    @Test
    public void test_unRegisterAlexaPhoneListener() {
        IAlexaPhoneListener listener = mock(IAlexaPhoneListener.class);
        mAlexaPhoneManager.unRegisterAlexaPhoneListener(listener);
        verify(mAlexaPhoneNotification).unRegisterAlexaPhoneListener(listener);
    }

    /**
     * Method to test deviceManagerConnection.
     */
    @Test
    public void test_deviceManagerConnection() throws RemoteException {
        ComponentName componentName = mock(ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        IDeviceManagerService service = mock(IDeviceManagerService.class);
        when(IDeviceManagerService.Stub.asInterface(iBinder))
                .thenReturn(service);
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        when(serviceManager.isServiceReady()).thenReturn(true);
        mDeviceManagerConnection.onServiceConnected(componentName, iBinder);
        verify(service).registerMediaCallbacks(any());
    }

    /**
     * Method to test deviceManagerConnection_serviceNull.
     */
    @Test
    public void test_deviceManagerConnection_serviceNull() {
        ComponentName componentName = mock(ComponentName.class);
        mDeviceManagerConnection.onServiceConnected(componentName, null);
        Object service = Whitebox.getInternalState(mAlexaPhoneManager,
                "mDeviceManagerService");
        assertNull(service);
    }

    /**
     * Method to test deviceManagerConnection_exception.
     */
    @Test
    public void test_deviceManagerConnection_exception() throws RemoteException {
        ComponentName componentName = mock(ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        IDeviceManagerService service = mock(IDeviceManagerService.class);
        when(IDeviceManagerService.Stub.asInterface(iBinder))
                .thenReturn(service);
        doThrow(RemoteException.class).when(service).registerMediaCallbacks(any());
        mDeviceManagerConnection.onServiceConnected(componentName, iBinder);
        verify(service).registerMediaCallbacks(any());
    }

    /**
     * Method to test onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() throws RemoteException {
        IDeviceManagerService service = mock(IDeviceManagerService.class);
        Whitebox.setInternalState(mAlexaPhoneManager, "mDeviceManagerService", service);
        ComponentName componentName = mock(ComponentName.class);
        mDeviceManagerConnection.onServiceDisconnected(componentName);
        verify(service).unregisterMediaCallbacks(any());
    }

    /**
     * Method to test onServiceDisconnected_throwsException.
     */
    @Test
    public void test_onServiceDisconnected_throwsException() throws RemoteException {
        IDeviceManagerService service = mock(IDeviceManagerService.class);
        Whitebox.setInternalState(mAlexaPhoneManager, "mDeviceManagerService", service);
        ComponentName componentName = mock(ComponentName.class);
        doThrow(RemoteException.class).when(service).unregisterMediaCallbacks(any());
        mDeviceManagerConnection.onServiceDisconnected(componentName);
        verify(service).unregisterMediaCallbacks(any());
    }

    /**
     * Method to test deviceManagerMediaCallbacks_throwsException.
     */
    @Test
    public void test_deviceManagerMediaCallbacks_throwsException() throws RemoteException {
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        when(serviceManager.isServiceReady())
                .thenReturn(true);
        String deviceId = "deviceId";
        int profileCarPlay = DeviceConstants.PROFILE_CAR_PLAY;
        int connected = DeviceConstants.ConnectionState.CONNECTED;
        mDeviceManagerMediaCallbacks.notifyProfileStatusChanged(deviceId,
                profileCarPlay, connected);
        verify(serviceManager).onCarPlayConnectionStateChanged(deviceId, CarPlayConnectionState.CONNECTED);
    }

    /**
     * Method to test de_init.
     */
    @Test
    public void test_de_init() {
        mAlexaPhoneManager.deInit();
        HashMap<String, CarPlayConnectionState> state = Whitebox.getInternalState(mAlexaPhoneManager,
                "mConnectionStateHashMap");
        assertTrue(state.isEmpty());
    }

    /**
     * Method to test deviceManagerMediaCallbacks_throwsException.
     */
    @Test
    public void test_init() {
        Context context = mock(Context.class);
        mAlexaPhoneManager.init(context);
        verify(context).bindService(any(), any(), anyInt());
    }

    /**
     * Method to test init_contextNull.
     */
    @Test
    public void test_init_contextNull() {
        mAlexaPhoneManager.init(null);
        assertNull(Whitebox.getInternalState(mAlexaPhoneManager, "mContext"));
    }

    /**
     * Method to test notifyCarPlayConnectionStatus.
     */
    @Test
    public void test_notifyCarPlayConnectionStatus() throws Exception {
        IDeviceManagerService service = mock(IDeviceManagerService.class);
        List<DeviceData> list = new ArrayList<>();
        DeviceData deviceData = mock(DeviceData.class);
        String deviceId = "deviceId";
        when(deviceData.getDeviceId()).thenReturn(deviceId);
        list.add(deviceData);
        when(service.getConnectedDeviceList(
                DeviceConstants.PROFILE_CAR_PLAY))
                .thenReturn(list);
        Whitebox.setInternalState(mAlexaPhoneManager, "mDeviceManagerService", service);
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        when(serviceManager.isServiceReady()).thenReturn(true);
        Whitebox.invokeMethod(mAlexaPhoneManager, "notifyCarPlayConnectionStatus",false);
        verify(serviceManager).onCarPlayConnectionStateChanged(deviceId,
                CarPlayConnectionState.CONNECTED);
    }

    /**
     * Method to test notifyCarPlayConnectionStatus stateDisconnected.
     */
    @Test
    public void test_notifyCarPlayConnectionStatus_stateDisconnected() throws Exception {
        IDeviceManagerService service = mock(IDeviceManagerService.class);
        List<DeviceData> list = new ArrayList<>();
        DeviceData deviceData = mock(DeviceData.class);
        String deviceId = "deviceId";
        when(deviceData.getDeviceId()).thenReturn(deviceId);
        list.add(deviceData);
        when(service.getConnectedDeviceList(
                DeviceConstants.PROFILE_CAR_PLAY))
                .thenReturn(list);
        Whitebox.setInternalState(mAlexaPhoneManager, "mDeviceManagerService", service);
        Whitebox.setInternalState(mAlexaPhoneManager, "mConnectionStateHashMap",
                mConnectionStateHashMap);
        when(mConnectionStateHashMap.get(deviceId)).thenReturn(CarPlayConnectionState.DISCONNECTED);
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        when(serviceManager.isServiceReady()).thenReturn(true);
        Whitebox.invokeMethod(mAlexaPhoneManager, "notifyCarPlayConnectionStatus",false);
        verify(serviceManager).onCarPlayConnectionStateChanged(deviceId,
                CarPlayConnectionState.CONNECTED);
    }

    /**
     * Method to test notifyCarPlayConnectionStatus stateConnected.
     */
    @Test
    public void test_notifyCarPlayConnectionStatus_stateConnected() throws Exception {
        IDeviceManagerService service = mock(IDeviceManagerService.class);
        List<DeviceData> list = new ArrayList<>();
        DeviceData deviceData = mock(DeviceData.class);
        String deviceId = "deviceId";
        when(deviceData.getDeviceId()).thenReturn(deviceId);
        list.add(deviceData);
        when(service.getConnectedDeviceList(
                DeviceConstants.PROFILE_CAR_PLAY))
                .thenReturn(list);
        Whitebox.setInternalState(mAlexaPhoneManager, "mDeviceManagerService", service);
        Whitebox.setInternalState(mAlexaPhoneManager, "mConnectionStateHashMap",
                mConnectionStateHashMap);
        when(mConnectionStateHashMap.get(deviceId)).thenReturn(CarPlayConnectionState.CONNECTED);
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        when(serviceManager.isServiceReady()).thenReturn(true);
        Whitebox.invokeMethod(mAlexaPhoneManager, "notifyCarPlayConnectionStatus",false);
        verify(serviceManager, never()).onCarPlayConnectionStateChanged(deviceId,
                CarPlayConnectionState.CONNECTED);
    }

    /**
     * Method to test notifyCarPlayConnectionStatus deviceListNull.
     */
    @Test
    public void test_notifyCarPlayConnectionStatus_deviceListNull() throws Exception {
        IDeviceManagerService service = mock(IDeviceManagerService.class);
        when(service.getConnectedDeviceList(
                DeviceConstants.PROFILE_CAR_PLAY))
                .thenReturn(null);
        Whitebox.setInternalState(mAlexaPhoneManager, "mDeviceManagerService", service);
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        when(serviceManager.isServiceReady()).thenReturn(true);
        Whitebox.invokeMethod(mAlexaPhoneManager, "notifyCarPlayConnectionStatus", false);
        verify(serviceManager, never()).onCarPlayConnectionStateChanged(any(),
                any());
    }

    /**
     * Method to test notifyCarPlayConnectionStatus_listEmpty.
     */
    @Test
    public void test_notifyCarPlayConnectionStatus_listEmpty() throws Exception {
        IDeviceManagerService service = mock(IDeviceManagerService.class);
        List<DeviceData> list = new ArrayList<>();
        DeviceData deviceData = mock(DeviceData.class);
        String deviceId = "deviceId";
        when(deviceData.getDeviceId()).thenReturn(deviceId);
        when(service.getConnectedDeviceList(
                DeviceConstants.PROFILE_CAR_PLAY))
                .thenReturn(list);
        Whitebox.setInternalState(mAlexaPhoneManager, "mDeviceManagerService", service);
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        Whitebox.invokeMethod(mAlexaPhoneManager, "notifyCarPlayConnectionStatus",false);
        verify(serviceManager, never()).onCarPlayConnectionStateChanged(deviceId,
                CarPlayConnectionState.CONNECTED);
    }

    /**
     * Method to test notifyCarPlayConnectionStatus_listEmpty.
     */
    @Test
    public void test_notifyCarPlayConnectionStatus_listEmptyThrowsException() throws Exception {
        IDeviceManagerService service = mock(IDeviceManagerService.class);
        List<DeviceData> list = new ArrayList<>();
        DeviceData deviceData = mock(DeviceData.class);
        String deviceId = "deviceId";
        when(deviceData.getDeviceId()).thenReturn(deviceId);
        doThrow(RemoteException.class).when(service).getConnectedDeviceList(
                DeviceConstants.PROFILE_CAR_PLAY);
        Whitebox.setInternalState(mAlexaPhoneManager, "mDeviceManagerService", service);
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        when(serviceManager.isServiceReady()).thenReturn(true);
        Whitebox.invokeMethod(mAlexaPhoneManager, "notifyCarPlayConnectionStatus",false);
        verify(serviceManager, never()).onCarPlayConnectionStateChanged(deviceId,
                CarPlayConnectionState.CONNECTED);
    }

    /**
     * Method to test notifyCarPlayConnectionStatus_serviceNull.
     */
    @Test
    public void test_notifyCarPlayConnectionStatus_serviceNull() throws Exception {
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        Whitebox.setInternalState(mAlexaPhoneManager, "mDeviceManagerService", (Object) null);
        Whitebox.invokeMethod(mAlexaPhoneManager, "notifyCarPlayConnectionStatus",false);
        verify(serviceManager, never()).onCarPlayConnectionStateChanged(anyString(), any());
    }

    /**
     * Method to test device manager connection with empty profile.
     */
    @Test
    public void test_deviceManagerMediaCallback_invalidProfileType() throws RemoteException {
        IDeviceManagerMediaCallbacks deviceManagerCallback = Whitebox.getInternalState(mAlexaPhoneManager,
                "mDeviceManagerMediaCallbacks");
        String deviceId = "deviceId";
        deviceManagerCallback.notifyProfileStatusChanged(deviceId, DeviceConstants.PROFILE_A2DP,
                DeviceConstants.ConnectionState.CONNECTED);
        HashMap<String, CarPlayConnectionState> connectionStateHashMap
                = Whitebox.getInternalState(mAlexaPhoneManager, "mConnectionStateHashMap");
        assertTrue(connectionStateHashMap.isEmpty());
    }

    /**
     * Method to test device manager connection with invalid profile status.
     */
    @Test
    public void test_deviceManagerMediaCallback_invalidConnectionStatus() throws RemoteException {
        IDeviceManagerMediaCallbacks deviceManagerCallback = Whitebox.getInternalState(mAlexaPhoneManager,
                "mDeviceManagerMediaCallbacks");
        String deviceId = "deviceId";
        deviceManagerCallback.notifyProfileStatusChanged(deviceId, DeviceConstants.PROFILE_CAR_PLAY,
                DeviceConstants.ConnectionState.INVALID);
        HashMap<String, CarPlayConnectionState> connectionStateHashMap
                = Whitebox.getInternalState(mAlexaPhoneManager, "mConnectionStateHashMap");
        assertTrue(connectionStateHashMap.isEmpty());
    }

    /**
     * Method to test device manager connection with status disconnected.
     */
    @Test
    public void test_deviceManagerMediaCallback_connectionStatusDisconnected() throws RemoteException {
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        when(serviceManager.isServiceReady())
                .thenReturn(true);
        IDeviceManagerMediaCallbacks deviceManagerCallback = Whitebox.getInternalState(mAlexaPhoneManager,
                "mDeviceManagerMediaCallbacks");
        String deviceId = "deviceId";
        deviceManagerCallback.notifyProfileStatusChanged(deviceId, DeviceConstants.PROFILE_CAR_PLAY,
                DeviceConstants.ConnectionState.DISCONNECTED);
        HashMap<String, CarPlayConnectionState> connectionStateHashMap
                = Whitebox.getInternalState(mAlexaPhoneManager, "mConnectionStateHashMap");
        assertFalse(connectionStateHashMap.isEmpty());
        verify(serviceManager).onCarPlayConnectionStateChanged(deviceId,
                CarPlayConnectionState.DISCONNECTED);
    }

    /**
     * Method to test device manager connection with service ready false.
     */
    @Test
    public void test_deviceManagerMediaCallback_connectionStatusServiceReadyFalse() throws RemoteException {
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        when(serviceManager.isServiceReady())
                .thenReturn(false);
        IDeviceManagerMediaCallbacks deviceManagerCallback = Whitebox.getInternalState(mAlexaPhoneManager,
                "mDeviceManagerMediaCallbacks");
        String deviceId = "deviceId";
        deviceManagerCallback.notifyProfileStatusChanged(deviceId, DeviceConstants.PROFILE_CAR_PLAY,
                DeviceConstants.ConnectionState.DISCONNECTED);
        HashMap<String, CarPlayConnectionState> connectionStateHashMap
                = Whitebox.getInternalState(mAlexaPhoneManager, "mConnectionStateHashMap");
        assertTrue(connectionStateHashMap.isEmpty());
        verify(serviceManager, never()).onCarPlayConnectionStateChanged(anyString(),
                any());
    }

    /**
     * Method to test device manager connection with same connection status.
     */
    @Test
    public void test_deviceManagerMediaCallback_sameConnectionStatus() throws RemoteException {
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        when(serviceManager.isServiceReady())
                .thenReturn(false);
        IDeviceManagerMediaCallbacks deviceManagerCallback = Whitebox.getInternalState(mAlexaPhoneManager,
                "mDeviceManagerMediaCallbacks");
        String deviceId = "deviceId";
        HashMap<String, CarPlayConnectionState> connectionStateHashMap
                = Whitebox.getInternalState(mAlexaPhoneManager, "mConnectionStateHashMap");
        connectionStateHashMap.put(deviceId, CarPlayConnectionState.DISCONNECTED);
        deviceManagerCallback.notifyProfileStatusChanged(deviceId, DeviceConstants.PROFILE_CAR_PLAY,
                DeviceConstants.ConnectionState.DISCONNECTED);
        verify(serviceManager, never()).onCarPlayConnectionStateChanged(anyString(),
                any());
    }

    /**
     * Method to test init device manager null.
     */
    @Test
    public void test_init_deviceManagerNull() throws RemoteException {
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class,
                "sInstance", serviceManager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(serviceManager);
        when(serviceManager.isServiceReady())
                .thenReturn(true);
        IDeviceManagerService managerService = mock(IDeviceManagerService.class);
        Whitebox.setInternalState(mAlexaPhoneManager, "mDeviceManagerService",
                managerService);
        mAlexaPhoneManager.init(mock(Context.class));
        verify(managerService).getConnectedDeviceList(DeviceConstants.PROFILE_CAR_PLAY);
    }

    /**
     * Method to test bluetooth adapter.
     */
    @Test
    public void test_isBtDeviceConnected() {
        when(mBluetoothAdapter.getBondedDevices()).thenReturn(null);
        assertFalse(mAlexaPhoneManager.isBtDeviceConnected());
    }

    /**
     * Method to test bluetooth adapter notNull.
     */
    @Test
    public void test_isBtDeviceConnected_notNull() {
        Set<BluetoothDevice> list = new HashSet<>();
        list.add(mock(BluetoothDevice.class));
        when(mBluetoothAdapter.getBondedDevices()).thenReturn(list);
        assertTrue(mAlexaPhoneManager.isBtDeviceConnected());
    }

    /**
     * Method to test bluetooth adapter isEmpty.
     */
    @Test
    public void test_isBtDeviceConnected_isEmpty() {
        Set<BluetoothDevice> list = new HashSet<>();
        when(mBluetoothAdapter.getBondedDevices()).thenReturn(list);
        assertFalse(mAlexaPhoneManager.isBtDeviceConnected());
    }

    /**
     * Method after the test case.
     */
    @After
    public void after() {
        mConnectionStateHashMap = null;
        mAlexaPhoneManager = null;
    }
}