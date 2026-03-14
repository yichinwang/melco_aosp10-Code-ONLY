/**
 * @file        AvrcpConnectionManagerTest.java
 * @brief       Test class for  Avrcp connection manager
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
import android.os.Message;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;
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
import java.util.List;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/*
 *@brief   This class is for JUNIT testcases of  AvrcpConnectionManager.
 */

@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, AvrcpConnectionManagerTest.class})
public class AvrcpConnectionManagerTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of LogUtility
     */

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
    @Mock
    private Message mMessage;

    /**
     * Mock instance of RemoteCallbackList<IDeviceManagerCallbacks>
     */
    @Mock
    private RemoteCallbackList<IDeviceManagerCallbacks> mCallbacks;

    /**
     * Instance of intent
     */

    private Intent mIntent;

    /**
     * Instance of BluetoothProfile
     */
    BluetoothProfile mBluetoothProfile;
    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    @Mock
    private IDeviceConnectionStatus mDeviceConnectionListener;

    /**
     * HashMap to store Avcrp profile connected devices
     */
    private HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();

    /**
     * Bluetooth device instance
     */
    @Mock
    private BluetoothDevice mDevice;
    /**
     * Bluetooth device instance
     */
    @Mock
    private  IProfileConnectionStatus profileConnectionStatus;

    /**
     * Instance of  A2dpConnectionManager class
     */
   // @InjectMocks
    private  AvrcpConnectionManager mAvrcpConnectionManager;

    /**
     * Instance to store A2DP profile proxy object
     */
    @Mock
    private Object  mAvcrpProfileProxy;

    /**
     * Instance of IProfileConnectionStatus
     */
    private IProfileConnectionStatus  mProfileConnectionListener;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in MapConnectionManager class
     */

    private void setPrivateField( String fieldName, Object value ) throws Exception {
        Field privateField = mAvrcpConnectionManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mAvrcpConnectionManager, value);


    }

    /**
     * @brief   Constructor of Test class to inject the mock objects
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */


    @Before
    public void setUp() throws Exception{
        PowerMockito.mockStatic(LogUtility.class);
        mContext = Mockito.mock(Context.class);
        mDevice= Mockito.mock(BluetoothDevice.class);
        mBluetoothProfile= Mockito.mock(BluetoothProfile.class);
        mDeviceConnectionListener= Mockito.mock(IDeviceConnectionStatus.class);
        mAvcrpProfileProxy= mock(Object.class);
        mProfileConnectionListener =mock(IProfileConnectionStatus.class);

        mIntent=mock(Intent.class);
        mLogUtility= Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        suppress(constructor(AvrcpConnectionManager.class));
        mAvrcpConnectionManager = new AvrcpConnectionManager(mContext,mDeviceConnectionListener,profileConnectionStatus);

        setPrivateField("mBluetoothProfile",mBluetoothProfile);
        setPrivateField("mProfileConnectionListener",mProfileConnectionListener);
        setPrivateField("mAvrcpProfileProxy",mAvcrpProfileProxy);
        setPrivateField("sLogUtility",mLogUtility);
        List<BluetoothDevice> connectedDevices=new ArrayList<>();
        connectedDevices.add(mDevice);
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(connectedDevices);
        when(mDeviceConnectionListener.isDeviceProfileEnabled(anyString(),anyInt())).thenReturn(true);
        when(mDeviceConnectionListener.isChargeOnlyModeEnabled(anyString())).thenReturn(false);

    }

    /**
     * @brief   Test case to  get connected A2dp device list
     */
    @Test
    public void test_getConnectedDeviceList() throws Exception {
        mConnectedDeviceMap.put("device 1", mDevice);
        mConnectedDeviceMap.put("device 2", mDevice);

        setPrivateField("mConnectedDeviceMap", mConnectedDeviceMap);
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);

        mAvrcpConnectionManager.getConnectedDeviceList();
        Assert.assertNotNull(mConnectedDeviceMap);
    }

    /**
     * @brief   Test case to  get connected A2dp device list
     */
    @Test
    public void test_getConnectedDeviceListSingle() throws Exception {
        mConnectedDeviceMap.clear();
        mConnectedDeviceMap.put("device 1", mDevice);

        setPrivateField("mConnectedDeviceMap", mConnectedDeviceMap);
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);

        mAvrcpConnectionManager.getConnectedDeviceList();
        Assert.assertNotNull(mConnectedDeviceMap);
    }


    /**
     * @brief   Test case to connect Avrcp profile.
     */
    @Test
    public void test_connect(){
        mAvrcpConnectionManager.connect(mDevice);
    }

    /**
     * @brief   Test case to disconnect Avrcp profile with device null.
     */
    @Test
    public void test_disconnect_deviceNull(){
        mAvrcpConnectionManager.disconnect(null);
    }

    /**
     * @brief   Test case to disconnect Avrcp profile.
     */
    @Test
    public void test_disconnect(){
        mDevice = mock(BluetoothDevice.class);
        mAvrcpConnectionManager.disconnect(mDevice);
    }

    /**
     * @brief   Test case to handle Avrcp state connection changes
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_handleA2dpConnectionStateChange() throws Exception {
        Method mMethod = mAvrcpConnectionManager.getClass()
                .getDeclaredMethod("handleAvrcpConnectionStateChange", Intent.class);
        mMethod.setAccessible(true);

        setPrivateField("mConnectedDeviceMap", mConnectedDeviceMap);

        Intent intent = new Intent();
        intent.putExtra(BluetoothProfile.EXTRA_STATE,
                DeviceConstants.ConnectionState.DISCONNECTED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, mDevice);
        mMethod.invoke(mAvrcpConnectionManager, intent);

        intent.putExtra(BluetoothProfile.EXTRA_STATE,
                DeviceConstants.ConnectionState.DISCONNECTED);

        mMethod.invoke(mAvrcpConnectionManager, intent);
    }

    /**
     * @brief   Test case to register Avrcp events.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_registerReceiver() throws Exception {
        Method mMethod =  mAvrcpConnectionManager.getClass().getDeclaredMethod("registerReceiver");
        mMethod.setAccessible(true);
        setPrivateField("mContext",mContext);
        mMethod.invoke(mAvrcpConnectionManager);
    }

    /**
     * @brief   Test case to removeDeviceFromMap()
     */
    @Test
    public void test_removeDeviceFromMap() throws Exception {
        setPrivateField("mConnectedDeviceMap", mConnectedDeviceMap);
        mAvrcpConnectionManager.removeDeviceFromMap(mDevice);
    }

    /**
     * @brief   Test case to updated Avcrp profile connected device list
     */
    @Test
    public void test_initializeConnectedDeviceList() throws Exception {
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        mConnectedDeviceMap.put("device 1", mDevice);
        setPrivateField("mConnectedDeviceMap", mConnectedDeviceMap);
        List<BluetoothDevice> list1 = new ArrayList<BluetoothDevice>();
        list1.add(mDevice);
        PowerMockito.when(mBluetoothProfile.getConnectedDevices()).thenReturn(list1);
        PowerMockito.when(mDeviceConnectionListener.isDeviceProfileEnabled
                ( mBluetoothProfile.getConnectedDevices().get(0).getAddress(),DeviceConstants.PROFILE_A2DP))
                .thenReturn(true);
        mAvrcpConnectionManager.initializeConnectedDeviceList();
        PowerMockito.when(mDeviceConnectionListener.isDeviceProfileEnabled
                ( mBluetoothProfile.getConnectedDevices().get(0).getAddress(),DeviceConstants.PROFILE_A2DP))
                .thenReturn(false);
        mAvrcpConnectionManager.initializeConnectedDeviceList();
        PowerMockito.when(mBluetoothProfile.getConnectedDevices())
                .thenReturn(null);
        mAvrcpConnectionManager.initializeConnectedDeviceList();
    }

    /**
     * @brief   Test case to updated Avcrp profile with Bt Profile null
     */
    @Test
    public void test_initializeConnectedDeviceListBtProfileNull() throws Exception {
        setPrivateField("mBluetoothProfile",null);
        mAvrcpConnectionManager.initializeConnectedDeviceList();

        List<BluetoothDevice> list1 = new ArrayList<BluetoothDevice>();
        mDevice = mock(BluetoothDevice.class);
        list1.add(mDevice);
        PowerMockito.when(mBluetoothProfile.getConnectedDevices()).thenReturn(list1);
    }

    /**
     * @brief   Test case to updateAvrcpProfilesCurrentStatus method
     */
    @Test
    public void test_updateAvrcpProfilesCurrentStatus() throws Exception {
        PowerMockito.when(mDevice.getAddress()).thenReturn("DeviceAddress");
        mConnectedDeviceMap.put("device 1", mDevice);
        setPrivateField("mDeviceConnectionListener", mDeviceConnectionListener);
        setPrivateField("mConnectedDeviceMap", mConnectedDeviceMap);
        setPrivateField("mBluetoothProfile",null);
        mAvrcpConnectionManager.updateAvrcpProfilesCurrentStatus();
        setPrivateField("mBluetoothProfile",mBluetoothProfile);
        List<BluetoothDevice> list = new ArrayList<BluetoothDevice>();
        PowerMockito.when(mBluetoothProfile.getConnectedDevices()).thenReturn(null);
        mAvrcpConnectionManager.updateAvrcpProfilesCurrentStatus();
        List<BluetoothDevice> list1 = new ArrayList<BluetoothDevice>();
        PowerMockito.when(mBluetoothProfile.getConnectedDevices()).thenReturn(list1);
        mAvrcpConnectionManager.updateAvrcpProfilesCurrentStatus();
    }

    /**
     * @brief Private method to create innerclass object for A2dpServiceConnection
     */

    public Object AvrcpConnectionManager_Constructor() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.AvrcpConnectionManager$AvrcpServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(AvrcpConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mAvrcpConnectionManager);

    }

    /**
     * @brief   Test case to invoked the onServiceconnected method for notify the client when the proxy object has been
     *          connected to the service.
     */
    @Test
    public void test_onServiceConnected() throws Exception {

        Object fieldValue = AvrcpConnectionManager_Constructor();
        Method mMethod = fieldValue.getClass().getDeclaredMethod("onServiceConnected", int.class,BluetoothProfile.class);
        setPrivateField("mDeviceConnectionListener",mDeviceConnectionListener);
        HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
        setPrivateField("mConnectedDeviceMap",mConnectedDeviceMap);
        mMethod.invoke(fieldValue, 1,mBluetoothProfile);
    }

    /**
     * @brief   Test case to invoked the onServiceDisconnected method .
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {

        Object fieldValue = AvrcpConnectionManager_Constructor();
        Method mMethod = fieldValue.getClass().getDeclaredMethod("onServiceDisconnected", int.class);

        mMethod.invoke(fieldValue, 1);
    }

    /**
     * @brief Test case to invoke the reGetProfileProxy method .
     */
    @Test
    public void test_getProfileProxyWhenBtOn() throws Exception {
        setPrivateField("mContext", mContext);
        mAvrcpConnectionManager.getProfileProxyWhenBtOn();
    }

    /**
     * @brief Test case to invoke the closeProfileProxy method .
     */
    @Test
    public void test_closeProfileProxy() throws Exception {
        mAvcrpProfileProxy = mock(BluetoothProfile.class);
        setPrivateField("mAvrcpProfileProxy",mAvcrpProfileProxy);
        mAvrcpConnectionManager.closeProfileProxy();
        mAvcrpProfileProxy= mock(Object.class);
    }

    /**
     * @brief Test case to invoke the handleAvrcpConnectionStateChange method .
     */
    @Test
    public void test_handleAvrcpConnectionStateChange() throws Exception {
        Method mMethod =  mAvrcpConnectionManager.getClass()
                .getDeclaredMethod("handleAvrcpConnectionStateChange", Intent.class);
        mMethod.setAccessible(true);
        mIntent= Mockito.mock(Intent.class);
        mConnectedDeviceMap.put("device 1", mDevice);
        setPrivateField("mConnectedDeviceMap", mConnectedDeviceMap);
        PowerMockito.when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(null);
        mMethod.invoke(mAvrcpConnectionManager, mIntent);
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        when(mIntent.getIntExtra(BluetoothProfile.EXTRA_STATE,
                DeviceConstants.ConnectionState.CONNECTED)).thenReturn(0);
        mMethod.invoke(mAvrcpConnectionManager, mIntent);
    }

    /**
     * @brief Test case to invoke the handleAvrcpConnectionStateChange method .
     */
    @Test
    public void test_handleAvrcpConnectionStateChangeDefault() throws Exception {
        Method mMethod =  mAvrcpConnectionManager.getClass()
                .getDeclaredMethod("handleAvrcpConnectionStateChange", Intent.class);
        mMethod.setAccessible(true);
        mIntent= Mockito.mock(Intent.class);
        PowerMockito.when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(null);
        when(mIntent.getIntExtra(BluetoothProfile.EXTRA_STATE,
                DeviceConstants.ConnectionState.DISCONNECTED)).thenReturn(5);
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        mMethod.invoke(mAvrcpConnectionManager, mIntent);

    }

    /**
     * @brief Test case to invoke the handleAvrcpConnectionStateChange method .
     */
    @Test
    public void test_updateConnectedDeviceMap() throws Exception {
        Method mMethod =  mAvrcpConnectionManager.getClass()
                .getDeclaredMethod("updateConnectedDeviceMap",int.class,BluetoothDevice.class);
        mMethod.setAccessible(true);
        mDevice= Mockito.mock(BluetoothDevice.class);
        mConnectedDeviceMap.put("device 1", mDevice);
        setPrivateField("mConnectedDeviceMap", mConnectedDeviceMap);
        mMethod.invoke(mAvrcpConnectionManager,DeviceConstants.ConnectionState.CONNECTED, mDevice);

    }

    /**
     * @brief Test case to invoke the handleAvrcpConnectionStateChange method .
     */
    @Test
    public void test_updateConnectedDeviceMapDeviceNull() throws Exception {
        Method mMethod =  mAvrcpConnectionManager.getClass()
                .getDeclaredMethod("updateConnectedDeviceMap",int.class,BluetoothDevice.class);
        mMethod.setAccessible(true);
        mDevice = null;
        mMethod.invoke(mAvrcpConnectionManager,DeviceConstants.ConnectionState.CONNECTED, mDevice);

    }


    /**
     * @brief   Test case to check onReceive() method in avrcpEventReceiver inner class
     */
    @Test
    public void test_avrcpEventHandlerHandleMessage() throws Exception{
        Object avrcpEventHandler = innerClassCreation_avrcpEventHandler();
        Method mMethod = avrcpEventHandler.getClass().getDeclaredMethod("handleMessage", Message.class);
        setPrivateField("sLogUtility",mLogUtility);
        mIntent = Mockito.mock(Intent.class);
        mMessage = new Message();
        mMessage.obj = mIntent;
        mMessage.what = DeviceServiceConstants.AVRCP_CONNECTION_CHANGED;
        mMethod.invoke(avrcpEventHandler,mMessage);
    }

    /**
     * @brief Test case to check onReceive() method in avrcpEventReceiver inner class
     */
    @Test
    public void test_avrcpEventHandlerHandleMessage_else() throws Exception {
        Object avrcpEventHandler = innerClassCreation_avrcpEventHandler();
        Method mMethod = avrcpEventHandler.getClass().getDeclaredMethod("handleMessage", Message.class);
        setPrivateField("sLogUtility", mLogUtility);
        mIntent = Mockito.mock(Intent.class);
        mMessage = new Message();
        mMessage.obj = mIntent;
        mMessage.what = DeviceServiceConstants.AVRCP_CONNECTION_CHANGED;
        mMethod.invoke(avrcpEventHandler, mMessage);
    }

    /**
     * @brief   inner class creation for avrcpEventReceiver
     */
    private Object innerClassCreation_avrcpEventHandler() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.AvrcpConnectionManager$AvrcpEventHandler");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(AvrcpConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mAvrcpConnectionManager);
    }

    /**
     * @brief   Test case to check onReceive() method in avrcpEventReceiver inner class
     */
    @Test
    public void test_avrcpEventReceiverOnReceive_withAllParameterNull() throws Exception{
        Object avrcpEventReceiver = innerClassCreation_avrcpEventReceiver();
        Method mMethod = avrcpEventReceiver.getClass().getDeclaredMethod("onReceive", Context.class,Intent.class);
        setPrivateField("sLogUtility",mLogUtility);
        mMethod.invoke(avrcpEventReceiver,null, null);
    }

    /**
     * @brief Test case to check onReceive() method in avrcpEventReceiver inner class with null action
     */
    @Test
    public void test_avrcpEventReceiverOnReceive_withActionNull() throws Exception {
        Object avrcpEventReceiver = innerClassCreation_avrcpEventReceiver();
        Method mMethod = avrcpEventReceiver.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        setPrivateField("sLogUtility", mLogUtility);
        mIntent= Mockito.mock(Intent.class);
        Mockito.when(mIntent.getAction()).thenReturn(null);
        mMethod.invoke(avrcpEventReceiver, mContext, mIntent);
    }

    /**
     * @brief Test case to check onReceive() method in avrcpEventReceiver inner class with null action
     */
    @Test
    public void test_avrcpEventReceiverOnReceive_elseCase() throws Exception {
        Object avrcpEventReceiver = innerClassCreation_avrcpEventReceiver();
        Method mMethod = avrcpEventReceiver.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        setPrivateField("sLogUtility", mLogUtility);
        mIntent = Mockito.mock(Intent.class);
        mIntent= Mockito.mock(Intent.class);
        Mockito.when(mIntent.getAction()).thenReturn(
                DeviceServiceConstants.A2DP_CONNECTION_STATE_CHANGED);
        mMethod.invoke(avrcpEventReceiver, mContext, mIntent);
    }

    /**
     * @brief Test case to check onReceive() method in avrcpEventReceiver inner class with null action
     */
    @Test
    public void test_avrcpEventReceiverOnReceive() throws Exception {
        Object avrcpEventHandler = innerClassCreation_avrcpEventHandler();
        Object avrcpEventReceiver = innerClassCreation_avrcpEventReceiver();
        setPrivateField("mAvrcpEventHandler", avrcpEventHandler);
        Method mMethod = avrcpEventReceiver.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        setPrivateField("sLogUtility", mLogUtility);
        mIntent = Mockito.mock(Intent.class);
        mIntent = Mockito.mock(Intent.class);
        Mockito.when(mIntent.getAction()).thenReturn(
                DeviceServiceConstants.AVRCP_CONNECTION_STATE_CHANGED);
        mMethod.invoke(avrcpEventReceiver, mContext, mIntent);
    }

    /**
     * @brief   inner class creation for avrcpEventReceiver
     */
    private Object innerClassCreation_avrcpEventReceiver() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.AvrcpConnectionManager$AvrcpEventReceiver");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(AvrcpConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mAvrcpConnectionManager);
    }

}