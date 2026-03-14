/**
 * @file        A2dpConnectionManagerTest.java
 * @brief       Test class for A2dp connection manager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/*
 *@brief   This class is for JUNIT testcases of  A2dpConnectionManager.
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, A2dpConnectionManager.class})
public class A2dpConnectionManagerTest {
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;
    /**
     * Instance of BluetoothAdapter
     */
    @Mock
    BluetoothAdapter mBluetoothAdapter;
    /**
     * Application context instance
     */
    @Mock
    private Context mContext;

    /**
     * Instance of Message
     */

    private Message mMessage;

    /**
     * Instance of intent
     */
    @Mock
    private Intent mIntent;

    /**
     * Instance of BluetoothDevice
     */
    @Mock
    BluetoothDevice mBluetoothDevice;

    /**
     * Instance of BluetoothProfile
     */
    @Mock
    BluetoothProfile mBluetoothProfile;

    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    @Mock
    private IDeviceConnectionStatus mDeviceConnectionListener;

    /**
     * HashMap to store A2DP profile connected devices
     */
    private  HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();

    /**
     * Bluetooth device instance
     */
    @Mock
    private BluetoothDevice mDevice;

    /**
     * Instance of  A2dpConnectionManager class
     */

    private  A2dpConnectionManager mA2dpConnectionManager;

    /**
     * Instance to store A2DP profile proxy object
     */
    @Mock
    private Object mA2dpProfileProxy;


    /**
     * Mock instance of RemoteCallbackList<IDeviceManagerCallbacks>
     */
    @Mock
    private RemoteCallbackList<IDeviceManagerCallbacks> mCallbacks;

    /**
     * Mock instance of RemoteCallbackList<IDeviceManagerCallbacks>
     */
    @Mock
    private IProfileConnectionStatus mProfile;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in PhoneServiceManager class
     */

    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mA2dpConnectionManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mA2dpConnectionManager, value);


    }




    /**
     * @brief This method will run to
     *         initialise the member variables before running test
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        mContext = mock(Context.class);
        mBluetoothDevice=mock(BluetoothDevice.class);
        mLogUtility=mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        mBluetoothProfile=mock(BluetoothProfile.class);
        mDevice=mock(BluetoothDevice.class);
        mDeviceConnectionListener=mock(IDeviceConnectionStatus.class);
        suppress(constructor(A2dpConnectionManager.class));
        mA2dpConnectionManager =new A2dpConnectionManager(mContext,mDeviceConnectionListener,mProfile);
        setPrivateField("mBluetoothProfile",mBluetoothProfile);
        mConnectedDeviceMap.put("device 1", mDevice);
        mConnectedDeviceMap.put("device 2", mDevice);
        setPrivateField("mConnectedDeviceMap", mConnectedDeviceMap);
    }

    /**
     * @brief   Test case to  get connected A2dp device list
     */
    @Test
    public void test_getConnectedDeviceList() throws Exception {
        mConnectedDeviceMap.put("device 1", mDevice);
        mConnectedDeviceMap.put("device 2", mDevice);
        List<BluetoothDevice> list = new ArrayList<BluetoothDevice>(mConnectedDeviceMap.values());
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        mA2dpConnectionManager.getConnectedDeviceList();
    }

    /**
     * @brief   Test case to  get connected A2dp device list with device list contains only
     * one device.
     */
    @Test
    public void test_getConnectedDeviceList_oneDevice() throws Exception {
        mConnectedDeviceMap.put("device 1", mDevice);
        List<BluetoothDevice> list = new ArrayList<BluetoothDevice>(mConnectedDeviceMap.values());
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        mA2dpConnectionManager.getConnectedDeviceList();
        //mConnectedDeviceMap  = mA2dpConnectionManager.getA2dpConnectionMap();
        Assert.assertNotNull(mConnectedDeviceMap);
    }

    /**
     * @brief   Test case to updateA2dpProfilesCurrentStatus().
     */
    @Test
    public void test_updateA2dpProfilesCurrentStatus()  throws Exception {

        when(mDevice.getAddress()).thenReturn("DeviceAddress");
        mConnectedDeviceMap.put("device 1", mDevice);

        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        setPrivateField("mConnectedDeviceMap",mConnectedDeviceMap);
        List<BluetoothDevice> list = new ArrayList<BluetoothDevice>();
        setPrivateField("sLogUtility",mLogUtility);
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(null);
        mA2dpConnectionManager.updateA2dpProfilesCurrentStatus();
        List<BluetoothDevice> list1 = new ArrayList<BluetoothDevice>(mConnectedDeviceMap.values());
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(list1);
        mA2dpConnectionManager.updateA2dpProfilesCurrentStatus();
    }

    /**
     * @brief   Test case to updateA2dpProfilesCurrentStatus().
     */
    @Test
    public void test_updateA2dpProfilesCurrentStatus_withoutConnectedDevices()  throws Exception {

        when(mDevice.getAddress()).thenReturn("DeviceAddress");
        mConnectedDeviceMap.put("device 1", mDevice);

        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        setPrivateField("mConnectedDeviceMap",mConnectedDeviceMap);
        List<BluetoothDevice> list = new ArrayList<BluetoothDevice>();
        setPrivateField("sLogUtility",mLogUtility);
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(null);
        mA2dpConnectionManager.updateA2dpProfilesCurrentStatus();
        List<BluetoothDevice> list1 = new ArrayList<BluetoothDevice>();
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(list1);
        List<BluetoothDevice> deviceList = new ArrayList<>(mConnectedDeviceMap.values());
        when(mDeviceConnectionListener.getSortedConnectedDeviceList(deviceList)).thenReturn(deviceList);
        mProfile = Mockito.mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",mProfile);
        mA2dpConnectionManager.updateA2dpProfilesCurrentStatus();
    }

    /**
     * @brief   Test case to connect A2DP profile.
     */
    @Test
    public void test_connect() throws Exception {
        mA2dpProfileProxy = mock(Object.class);
        setPrivateField("mA2dpProfileProxy",mA2dpProfileProxy);
        setPrivateField("sLogUtility",mLogUtility);
        mA2dpConnectionManager.connect(mDevice);
    }


    /**
     * @brief   Test case to connect A2DP profile.
     */
    @Test
    public void test_connect_deviceNull() throws Exception {
        setPrivateField("sLogUtility",mLogUtility);
        mA2dpConnectionManager.connect(null);
    }
    /**
     * @brief   Test case to disconnect A2DP profile.
     */
    @Test
    public void test_disconnect() throws Exception {
        mA2dpProfileProxy = mock(Object.class);
        setPrivateField("mA2dpProfileProxy",mA2dpProfileProxy);
        setPrivateField("sLogUtility",mLogUtility);
        mA2dpConnectionManager.disconnect(mDevice);
    }

    /**
     * @brief   Test case to handle A2dp state connection changes
     */
    @Test
    public void test_handleA2dpConnectionStateChange() throws Exception{
        Method mMethod =  mA2dpConnectionManager.getClass()
                .getDeclaredMethod("handleA2dpConnectionStateChange", Intent.class);
        mMethod.setAccessible(true);
        mIntent=mock(Intent.class);
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        when(mIntent.getIntExtra(BluetoothProfile.EXTRA_STATE, DeviceConstants.ConnectionState
                .DISCONNECTED)).thenReturn(DeviceConstants.ConnectionState.INVALID);
        setPrivateField("sLogUtility",mLogUtility);
        mMethod.invoke(mA2dpConnectionManager, mIntent);
    }

    /**
     * @brief   Test case to handle A2dp state connection changes with device null
     */
    @Test
    public void test_handleA2dpConnectionStateChange_deviceisNull() throws Exception{
        Method mMethod =  mA2dpConnectionManager.getClass()
                .getDeclaredMethod("handleA2dpConnectionStateChange", Intent.class);
        mMethod.setAccessible(true);
        mIntent=mock(Intent.class);
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(null);
        setPrivateField("sLogUtility",mLogUtility);
        mMethod.invoke(mA2dpConnectionManager, mIntent);


    }

    /**
     * @brief   Test case to updateConnectedDeviceMap()
     */
    @Test
    public void test_updateConnectedDeviceMap() throws Exception {
        Method mMethod =  mA2dpConnectionManager.getClass()
                .getDeclaredMethod("updateConnectedDeviceMap", int.class,
                        BluetoothDevice.class);
        mMethod.setAccessible(true);
        setPrivateField("sLogUtility",mLogUtility);
        mMethod.invoke(mA2dpConnectionManager, 12,mBluetoothDevice);

    }

    /**
     * @brief   Test case to updateConnectedDeviceMap with BluetoothDevice null
     */
    @Test
    public void test_updateConnectedDeviceMap_bluetoothDeviceNull() throws Exception {
        Method mMethod =  mA2dpConnectionManager.getClass()
                .getDeclaredMethod("updateConnectedDeviceMap", int.class,
                        BluetoothDevice.class);
        mMethod.setAccessible(true);
        setPrivateField("sLogUtility",mLogUtility);
        mMethod.invoke(mA2dpConnectionManager, 12,null);
    }
    /**
     * @brief   Test case to register A2dp events.
     */
    @Test
    public void test_registerReceiver() throws Exception {
        Method mMethod =  mA2dpConnectionManager.getClass().getDeclaredMethod("registerReceiver");
        mMethod.setAccessible(true);
        setPrivateField("sLogUtility",mLogUtility);
        setPrivateField("mContext",mContext);
        mMethod.invoke(mA2dpConnectionManager);
    }

    /**
     * @brief   Test case to removeDeviceFromMap()
     */
    @Test
    public void test_removeDeviceFromMap() throws Exception {
        setPrivateField("sLogUtility",mLogUtility);
        mA2dpConnectionManager.removeDeviceFromMap(mBluetoothDevice);
    }


    /**
     * @brief   Test case to initializeConnectedDeviceList()
     */
    @Test
    public void test_initializeConnectedDeviceList() throws Exception  {
        when(mDevice.getAddress()).thenReturn("DeviceAddress");
        mConnectedDeviceMap.put("device 1", mDevice);
        setPrivateField("sLogUtility",mLogUtility);
        mProfile = Mockito.mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",mProfile);
        List<BluetoothDevice> list1 = new ArrayList<BluetoothDevice>(mConnectedDeviceMap.values());
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(list1);
        mA2dpConnectionManager.initializeConnectedDeviceList();
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        when(mDeviceConnectionListener.isDeviceProfileEnabled(anyString(),anyInt())).thenReturn(true);
        mA2dpConnectionManager.initializeConnectedDeviceList();

    }

    /**
     * @brief   Test case to initializeConnectedDeviceList()
     */
    @Test
    public void test_initializeConnectedDeviceList_disConnect() throws Exception  {
        when(mDevice.getAddress()).thenReturn("DeviceAddress");
        mConnectedDeviceMap.put("device 1", mDevice);
        setPrivateField("sLogUtility",mLogUtility);
        mProfile = Mockito.mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",mProfile);
        List<BluetoothDevice> list1 = new ArrayList<BluetoothDevice>(mConnectedDeviceMap.values());
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(list1);
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        when(mDeviceConnectionListener.isDeviceProfileEnabled(anyString(),anyInt())).thenReturn(true);
        when(mDeviceConnectionListener.isChargeOnlyModeEnabled(anyString())).thenReturn(true);
        mA2dpConnectionManager.initializeConnectedDeviceList();

    }

    /**
     * @brief Test case to initializeConnectedDeviceList()
     */
    @Test
    public void test_initializeConnectedDeviceList_nullBluetoothProfile() throws Exception {
        setPrivateField("mBluetoothProfile",null);
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(null);
        mA2dpConnectionManager.initializeConnectedDeviceList();
        setPrivateField("mBluetoothProfile",mBluetoothProfile);
    }

    /**
     * @brief Test case to initializeConnectedDeviceList()
     */
    @Test
    public void test_initializeConnectedDeviceList_nullConnectedDevice() throws Exception {
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(null);
        mA2dpConnectionManager.initializeConnectedDeviceList();
    }

    /**
     * @brief   Test case to invoked when handler send message.
     */
    @Test
    public void test_handleMessage_a2DPConnectionChanged() throws Exception {

        Object fieldValue = innerClassCreation_a2dpEventHandler();
        Method mMethod = fieldValue.getClass().getDeclaredMethod("handleMessage", Message.class);
        mIntent = mock(Intent.class);
        mMessage = new Message();
        mMessage.obj = mIntent;
        mMessage.what = DeviceServiceConstants.A2DP_CONNECTION_CHANGED;
        setPrivateField("sLogUtility",mLogUtility);
        mMethod.invoke(fieldValue, mMessage);
    }

    /**
     * @brief   Test case to invoked when handler send message with default message.     
     */
    @Test
    public void test_handleMessage_default() throws Exception {

        Object fieldValue = innerClassCreation_a2dpEventHandler();
        Method mMethod = fieldValue.getClass().getDeclaredMethod("handleMessage", Message.class);
        mMessage = new Message();
        mMessage.obj = mIntent;
        mMessage.what = -1;
        setPrivateField("sLogUtility", mLogUtility);
        mMethod.invoke(fieldValue, mMessage);
    }

    /**
     * @brief   Test case to receives A2dp events with
     *          action = android.bluetooth.a2dp-sink.profile.action.CONNECTION_STATE_CHANGED.
     */
    @Test
    public void test_onReceive_actionA2DPConnectionStateChangedIntentNull() throws Exception {

        Object fieldValue = A2dpServiceConnection_A2dpEventReceiver();

        Method mMethod = fieldValue.getClass().getDeclaredMethod("onReceive", Context.class,
                Intent.class);
        mIntent=mock(Intent.class);
        mContext=mock(Context.class);
        Mockito.when(mIntent.getAction())
                .thenReturn("android.bluetooth.a2dp-sink.profile.action.CONNECTION_STATE_CHANGED");
        setPrivateField("sLogUtility",mLogUtility);
        mMethod.invoke(fieldValue, mContext, null);
    }

    private Object A2dpServiceConnection_A2dpEventReceiver() throws ClassNotFoundException, NoSuchMethodException, IllegalAccessException, InstantiationException, InvocationTargetException {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.A2dpConnectionManager$A2dpEventReceiver");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(A2dpConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mA2dpConnectionManager);
    }

    /**
     * @brief   Test case to receives A2dp events with action = null;
     */
    @Test
    public void test_onReceive_actionNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException, InstantiationException, ClassNotFoundException {
        Object fieldValue = A2dpServiceConnection_A2dpEventReceiver();
        Method mMethod = fieldValue.getClass().getDeclaredMethod("onReceive", Context.class,
                Intent.class);
        mIntent=mock(Intent.class);
        mContext=mock(Context.class);
        Mockito.when(mIntent.getAction()).thenReturn(null);
        mMethod.invoke(fieldValue, mContext, mIntent);
    }

    /**
     * @brief Private method to create innerclass object for A2dpServiceConnection
     */

    private Object A2dpServiceConnection_A2dpServiceConnection() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.A2dpConnectionManager$A2dpServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(A2dpConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mA2dpConnectionManager);

    }

    /**
     * @brief   Test case to invoked the onServiceconnected method for notify the client when the proxy object has been
     *          connected to the service.
     */
    @Test
    public void test_onServiceConnected() throws Exception {

        Object fieldValue = A2dpServiceConnection_A2dpServiceConnection();
        Method mMethod = fieldValue.getClass().getDeclaredMethod("onServiceConnected", int.class,BluetoothProfile.class);
        setPrivateField("sLogUtility",mLogUtility);
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        mMethod.invoke(fieldValue, 1,mBluetoothProfile);
    }

    /**
     * @brief   Test case to invoked the onServiceDisconnected method .
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {

        Object fieldValue = A2dpServiceConnection_A2dpServiceConnection();
        Method mMethod = fieldValue.getClass().getDeclaredMethod("onServiceDisconnected", int.class);
        setPrivateField("sLogUtility",mLogUtility);
        mMethod.invoke(fieldValue, 1);
    }

    /**
     * @brief   Test case to handleA2dpConnectionStateChange with disconnectStatus
     */
    @Test
    public void test_handleA2dpConnectionStateChange_stateDisconnecting() throws Exception{
        IProfileConnectionStatus profileConnectionListener = Mockito.mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",profileConnectionListener);
        Method mMethod =  mA2dpConnectionManager.getClass()
                .getDeclaredMethod("handleA2dpConnectionStateChange", Intent.class);
        mMethod.setAccessible(true);
        mIntent=mock(Intent.class);
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        when(mIntent.getIntExtra(BluetoothProfile.EXTRA_STATE, DeviceConstants.ConnectionState
                .DISCONNECTED)).thenReturn(DeviceConstants.ConnectionState.CONNECTED);
        setPrivateField("sLogUtility",mLogUtility);
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        Set<String> mForceDisconnectA2dpDeviceSet = new HashSet<>();
        setPrivateField("mForceDisconnectA2dpDeviceSet",mForceDisconnectA2dpDeviceSet);
        mMethod.invoke(mA2dpConnectionManager, mIntent);
    }

    /**
     * @brief   Test case to handleA2dpConnectionStateChange with state not disconnectStatus
     */
    @Test
    public void test_handleA2dpConnectionStateChange_notDisconnecting() throws Exception{
        IProfileConnectionStatus profileConnectionListener = Mockito.mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",profileConnectionListener);
        Method mMethod =  mA2dpConnectionManager.getClass()
                .getDeclaredMethod("handleA2dpConnectionStateChange", Intent.class);
        mMethod.setAccessible(true);
        mIntent=mock(Intent.class);
        when(mDevice.getAddress()).thenReturn("1234");
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        when(mIntent.getIntExtra(BluetoothProfile.EXTRA_STATE, DeviceConstants.ConnectionState
                .DISCONNECTED)).thenReturn(DeviceConstants.ConnectionState.CONNECTED);
        setPrivateField("sLogUtility",mLogUtility);
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        Set<String> mForceDisconnectA2dpDeviceSet = new HashSet<>();
        setPrivateField("mForceDisconnectA2dpDeviceSet",mForceDisconnectA2dpDeviceSet);
        when(mDeviceConnectionListener.getContainsConnectionRequestKey(
                DeviceConstants.PROFILE_A2DP, mDevice.getAddress())).thenReturn("");
        setPrivateField("mHandler",new Handler());
        mMethod.invoke(mA2dpConnectionManager, mIntent);
    }

   /**
     * @brief   Test case to handleA2dpConnectionStateChange with state DISCONNECTED
     */
    @Test
    public void test_handleA2dpConnectionStateChange_disconnected() throws Exception{
        IProfileConnectionStatus profileConnectionListener = Mockito.mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",profileConnectionListener);
        Method mMethod =  mA2dpConnectionManager.getClass()
                .getDeclaredMethod("handleA2dpConnectionStateChange", Intent.class);
        mMethod.setAccessible(true);
        mIntent=mock(Intent.class);
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        when(mIntent.getIntExtra(BluetoothProfile.EXTRA_STATE, DeviceConstants.ConnectionState
                .DISCONNECTED)).thenReturn(DeviceConstants.ConnectionState.DISCONNECTED);
        setPrivateField("sLogUtility",mLogUtility);
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        Set<String> mForceDisconnectA2dpDeviceSet = new HashSet<>();
        setPrivateField("mForceDisconnectA2dpDeviceSet",mForceDisconnectA2dpDeviceSet);
        when(mDeviceConnectionListener.getContainsConnectionRequestKey(
                DeviceConstants.PROFILE_A2DP, mDevice.getAddress())).thenReturn("");
        mMethod.invoke(mA2dpConnectionManager, mIntent);
    }
   /**
     * @brief   Test case to handleA2dpConnectionStateChange with state DISCONNECTING
     */
    @Test
    public void test_handleA2dpConnectionStateChange_disConnecting() throws Exception{
        IProfileConnectionStatus profileConnectionListener = Mockito.mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",profileConnectionListener);
        Method mMethod =  mA2dpConnectionManager.getClass()
                .getDeclaredMethod("handleA2dpConnectionStateChange", Intent.class);
        mMethod.setAccessible(true);
        mIntent=mock(Intent.class);
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        when(mIntent.getIntExtra(BluetoothProfile.EXTRA_STATE, DeviceConstants.ConnectionState
                .DISCONNECTED)).thenReturn(DeviceConstants.ConnectionState.DISCONNECTING);
        setPrivateField("sLogUtility",mLogUtility);
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        Set<String> mForceDisconnectA2dpDeviceSet = new HashSet<>();
        setPrivateField("mForceDisconnectA2dpDeviceSet",mForceDisconnectA2dpDeviceSet);
        when(mDeviceConnectionListener.getContainsConnectionRequestKey(
                DeviceConstants.PROFILE_A2DP, mDevice.getAddress())).thenReturn("");
        mMethod.invoke(mA2dpConnectionManager, mIntent);
    }
   /**
     * @brief   Test case to handleA2dpConnectionStateChange with state not Disconnected
     */
    @Test
    public void test_handleA2dpConnectionStateChange_default() throws Exception{
        IProfileConnectionStatus profileConnectionListener = Mockito.mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",profileConnectionListener);
        Method mMethod =  mA2dpConnectionManager.getClass()
                .getDeclaredMethod("handleA2dpConnectionStateChange", Intent.class);
        mMethod.setAccessible(true);
        mIntent=mock(Intent.class);
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        when(mIntent.getIntExtra(BluetoothProfile.EXTRA_STATE, DeviceConstants.ConnectionState
                .DISCONNECTED)).thenReturn(DeviceConstants.ConnectionState.INVALID);
        setPrivateField("sLogUtility",mLogUtility);
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        Set<String> mForceDisconnectA2dpDeviceSet = new HashSet<>();
        setPrivateField("mForceDisconnectA2dpDeviceSet",mForceDisconnectA2dpDeviceSet);
        when(mDeviceConnectionListener.getContainsConnectionRequestKey(
                DeviceConstants.PROFILE_A2DP, mDevice.getAddress())).thenReturn("");
        mMethod.invoke(mA2dpConnectionManager, mIntent);
    }

    /**
     * @brief Test case to invoke the reGetProfileProxy method .
     */
    @Test
    public void test_getProfileProxyWhenBtOn_NullProfileProxy() throws Exception {
        setPrivateField("sLogUtility",mLogUtility);
        setPrivateField("mA2dpProfileProxy",null);
        mA2dpConnectionManager.getProfileProxyWhenBtOn();
    }

    /**
     * @brief Test case to invoke the reGetProfileProxy method .
     */
    @Test
    public void test_getProfileProxyWhenBtOn() throws Exception {
        setPrivateField("sLogUtility",mLogUtility);
        mA2dpProfileProxy = mock(Object.class);
        setPrivateField("mA2dpProfileProxy",mA2dpProfileProxy);
        mA2dpConnectionManager.getProfileProxyWhenBtOn();
    }

    /**
     * @brief Test case to invoke the getProfileProxy method .
     */
    @Test
    public void test_getProfileProxy() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method mMethod = mA2dpConnectionManager.getClass().getDeclaredMethod("getProfileProxy");
        mMethod.setAccessible(true);
        mMethod.invoke(mA2dpConnectionManager);
    }


    /**
     * @brief Test case to invoke the closeProfileProxy method .
     */
    @Test
    public void test_closeProfileProxy_nullA2dpProfileProxy() throws Exception {
        setPrivateField("mA2dpProfileProxy",null);
        mA2dpConnectionManager.closeProfileProxy();
    }
   /**
     * @brief Test case to invoke the closeProfileProxy method .
     */
    @Test
    public void test_closeProfileProxy() throws Exception {
        mA2dpProfileProxy = mock(BluetoothProfile.class);
        setPrivateField("mA2dpProfileProxy",mA2dpProfileProxy);
        mA2dpConnectionManager.closeProfileProxy();
    }

    /**
     * @brief   Test case to check onReceive() method in A2dpEventReceiver inner class
     */
    @Test
    public void test_a2dpEventHandlerHandleMessage() throws Exception{
        Object a2dpEventHandler = innerClassCreation_a2dpEventHandler();
        Method mMethod = a2dpEventHandler.getClass().getDeclaredMethod("handleMessage", Message.class);
        setPrivateField("sLogUtility",mLogUtility);
        mIntent = mock(Intent.class);
        mMessage = new Message();
        mMessage.obj = mIntent;
        mMessage.what = DeviceServiceConstants.A2DP_CONNECTION_CHANGED;
        mMethod.invoke(a2dpEventHandler,mMessage);
    }

    /**
     * @brief Test case to check onReceive() method in A2dpEventReceiver inner class
     */
    @Test
    public void test_a2dpEventHandlerHandleMessage_else() throws Exception {
        Object a2dpEventHandler = innerClassCreation_a2dpEventHandler();
        Method mMethod = a2dpEventHandler.getClass().getDeclaredMethod("handleMessage", Message.class);
        setPrivateField("sLogUtility", mLogUtility);
        mIntent = mock(Intent.class);
        mMessage = new Message();
        mMessage.obj = mIntent;
        mMessage.what = DeviceServiceConstants.AVRCP_CONNECTION_CHANGED;
        mMethod.invoke(a2dpEventHandler, mMessage);
    }

    /**
     * @brief   inner class creation for A2dpEventReceiver
     */
    private Object innerClassCreation_a2dpEventHandler() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.A2dpConnectionManager$A2dpEventHandler");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(A2dpConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mA2dpConnectionManager);
    }

    /**
     * @brief   Test case to check onReceive() method in A2dpEventReceiver inner class
     */
    @Test
    public void test_a2dpEventReceiverOnReceive_withAllParameterNull() throws Exception{
        Object a2dpEventReceiver = innerClassCreation_a2dpEventReceiver();
        Method mMethod = a2dpEventReceiver.getClass().getDeclaredMethod("onReceive", Context.class,Intent.class);
        setPrivateField("sLogUtility",mLogUtility);
        mMethod.invoke(a2dpEventReceiver,null, null);
    }

    /**
     * @brief Test case to check onReceive() method in A2dpEventReceiver inner class with null action
     */
    @Test
    public void test_a2dpEventReceiverOnReceive_withActionNull() throws Exception {
        Object a2dpEventReceiver = innerClassCreation_a2dpEventReceiver();
        Method mMethod = a2dpEventReceiver.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        setPrivateField("sLogUtility", mLogUtility);
        mIntent=mock(Intent.class);
        Mockito.when(mIntent.getAction()).thenReturn(null);
        mMethod.invoke(a2dpEventReceiver, mContext, mIntent);
    }

    /**
     * @brief Test case to check onReceive() method in A2dpEventReceiver inner class with null action
     */
    @Test
    public void test_a2dpEventReceiverOnReceive_elseCase() throws Exception {
        Object a2dpEventReceiver = innerClassCreation_a2dpEventReceiver();
        Method mMethod = a2dpEventReceiver.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        setPrivateField("sLogUtility", mLogUtility);
        mIntent = mock(Intent.class);
        mIntent=mock(Intent.class);
        Mockito.when(mIntent.getAction()).thenReturn(
                DeviceServiceConstants.AVRCP_CONNECTION_STATE_CHANGED);
        mMethod.invoke(a2dpEventReceiver, mContext, mIntent);
    }

    /**
     * @brief Test case to check onReceive() method in A2dpEventReceiver inner class with null action
     */
    @Test
    public void test_a2dpEventReceiverOnReceive() throws Exception {
        Object a2dpEventHandler = innerClassCreation_a2dpEventHandler();
        setPrivateField("mA2dpEventHandler",a2dpEventHandler);
        Object a2dpEventReceiver = innerClassCreation_a2dpEventReceiver();
        Method mMethod = a2dpEventReceiver.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        setPrivateField("sLogUtility", mLogUtility);
        mIntent = mock(Intent.class);
        mIntent = mock(Intent.class);
        Mockito.when(mIntent.getAction()).thenReturn(
                DeviceServiceConstants.A2DP_CONNECTION_STATE_CHANGED);
        mMethod.invoke(a2dpEventReceiver, mContext, mIntent);
    }

    /**
     * @brief   inner class creation for A2dpEventReceiver
     */
    private Object innerClassCreation_a2dpEventReceiver() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.A2dpConnectionManager$A2dpEventReceiver");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(A2dpConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mA2dpConnectionManager);
    }


}
