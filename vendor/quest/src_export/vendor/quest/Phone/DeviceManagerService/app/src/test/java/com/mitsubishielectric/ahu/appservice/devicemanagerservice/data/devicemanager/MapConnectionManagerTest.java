/**
 * @file        MapConnectionManagerTest.java
 * @brief       Test class for MapConnectionManager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Athira Sabu
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionPolicyManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

/**
 * @brief Class used to test MapConnectionManager
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class})
public class MapConnectionManagerTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * String constant for device id
     */
    private String CONST_DEVICE_ID = "AC:86:A3:11:E8:C3";
    /**
     * Instance of Intent
     */

    private Intent mIntent;


    /**
     * Instance of LogUtility
     */

    private LogUtility mLogUtility;

    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */

    private IDeviceConnectionStatus mDeviceConnectionListener;

    /**
     * Bluetooth device instance
     */
    private BluetoothDevice mDevice;
    /**
     * IProfileConnectionStatus instance
     */
    IProfileConnectionStatus profileConnectionStatus;

    /**
     * Bluetooth profile instance
     */
    private BluetoothProfile mBluetoothProfile;

    /**
     * BluetoothAdapter  instance
     */
    @Mock
    private BluetoothAdapter mBluetoothAdapter;

    /**
     * Instance to store HFP profile proxy object
     */

    private Object mMapProfileProxy;

    /**
     * Instance of MapConnectionManager class
     */

    private MapConnectionManager mMapConnectionManager;

    /**
     * Instance of ConnectionPolicyManager
     */

    ConnectionPolicyManager mConnectionPolicyManager;
    /**
     * Instance of BluetoothDevice
     */
    BluetoothDevice mBluetoothDevice;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in MapConnectionManager class
     */

    private void setPrivateField( String fieldName, Object value ) throws Exception {
        Field privateField = mMapConnectionManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mMapConnectionManager, value);


    }

    /**
     * @brief Setup method for initialising test class members
     * @throws Exception: throws Exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        mContext = mock(Context.class);
        mDevice = mock(BluetoothDevice.class);
        mBluetoothProfile=mock(BluetoothProfile.class);
        mDeviceConnectionListener=mock(IDeviceConnectionStatus.class);
        mMapProfileProxy=mock(Object.class);
        mBluetoothDevice = mock(BluetoothDevice.class);
        mIntent = mock(Intent.class);
        //mDevice=mock(BluetoothDevice.class);
        mBluetoothAdapter=mock(BluetoothAdapter.class);
        mLogUtility=mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        mMapConnectionManager = new MapConnectionManager(mContext, mDeviceConnectionListener,
                profileConnectionStatus);
        setPrivateField("mBluetoothProfile",mBluetoothProfile);
        List<BluetoothDevice> connectedDevices=new ArrayList<>();
        connectedDevices.add(mDevice);
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(connectedDevices);
        when(mDeviceConnectionListener.isDeviceProfileEnabled(anyString(),anyInt())).thenReturn(true);
        when(mDeviceConnectionListener.isChargeOnlyModeEnabled(anyString())).thenReturn(false);
    }

    /**
     * @brief Method to run registerReceiver
     * @throws Exception
     */
    @Test
    public void test_registerReceiver() throws Exception{
        IntentFilter filter = new IntentFilter();
        filter.addAction(DeviceServiceConstants.MAP_CONNECTION_STATE_CHANGED);
        filter.addAction(DeviceServiceConstants.ACTION_AUTO_REPLY_SEND_MESSAGE);

        Method privateMethod = mMapConnectionManager.getClass()
                .getDeclaredMethod("registerReceiver");
        privateMethod.setAccessible(true);

        Field privateFiled = mMapConnectionManager.getClass().getDeclaredField("mMapEventReceiver");
        privateFiled.setAccessible(true);

        privateMethod.invoke(mMapConnectionManager);
    }

    /**
     * @brief Method to run getProfileProxy
     * @throws Exception
     */
    @Test
    public void test_getProfileProxy() throws Exception{
        Method privateMethod = mMapConnectionManager.getClass()
                .getDeclaredMethod("getProfileProxy");
        privateMethod.setAccessible(true);

        privateMethod.invoke(mMapConnectionManager);
    }

    /**
     * @brief Method to run sendMessage
     * @throws Exception
     */
    @Test
    public void test_sendMessage() throws Exception {
        Method privateMethod = mMapConnectionManager.getClass()
                .getDeclaredMethod("sendMessage", Intent.class);
        privateMethod.setAccessible(true);
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.EXTRA_DEVICE_ADDRESS, "AC:86:A3:11:E8:C3");
        bundle.putString(DeviceServiceConstants.EXTRA_TEL_NUMBER, "tel number");
        bundle.putString(DeviceServiceConstants.EXTRA_MESSAGE, "message");

        Intent intent = new Intent();
        intent.putExtras(bundle);

       // when(intent.getExtras()).thenReturn(bundle);

        setPrivateField("mMapProfileProxy",mMapProfileProxy);

        privateMethod.invoke(mMapConnectionManager, intent);
    }


    /**
     * @brief Method to run handleMapConnectionStateChange
     * @throws Exception
     */
    @Test
    public void test_handleMapConnectionStateChange() throws Exception {

        ArrayList<Integer> connectionState = new ArrayList<>();
        connectionState.add(DeviceConstants.ConnectionState.CONNECTED);
        connectionState.add(DeviceConstants.ConnectionState.DISCONNECTING);
        connectionState.add(DeviceConstants.ConnectionState.DISCONNECTED);
        connectionState.add(DeviceConstants.ConnectionState.INVALID);

        for(int i=0;i<connectionState.size();i++) {
            when(mIntent.getIntExtra(BluetoothProfile.EXTRA_STATE,
                    DeviceConstants.ConnectionState.DISCONNECTED))
                    .thenReturn(connectionState.get(i));
            Method privateMethod = mMapConnectionManager.getClass()
                    .getDeclaredMethod("handleMapConnectionStateChange", Intent.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mMapConnectionManager, mIntent);
        }
    }

    /**
     * @brief Method to run notifyProfileStatusChanged
     * @throws Exception
     */
    @Test
    public void test_notifyProfileStatusChanged() throws Exception{
        IProfileConnectionStatus mProfileConnectionListener =
                Mockito.mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",mProfileConnectionListener);
        Method privateMethod = mMapConnectionManager.getClass()
                .getDeclaredMethod("notifyProfileStatusChanged"
                        , BluetoothDevice.class
                        , int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mMapConnectionManager, mDevice, 1, 1);
    }

    /**
     * @brief Test case to check connect() method with BluetoothDevice
     * @throws Exception
     */
    @Test
    public void test_connect_withDevice() throws Exception {


        Field privateFiled = mMapConnectionManager.getClass().getDeclaredField("mMapProfileProxy");
        privateFiled.setAccessible(true);
        privateFiled.set(mMapConnectionManager, mMapProfileProxy);

        mMapConnectionManager.connect(mDevice);
    }

    /**
     * @brief Test case to check connect() method with null parameter
     * @throws Exception
     */
    @Test
    public void test_connect_withDeviceNull() throws Exception {

        Field privateFiled = mMapConnectionManager.getClass().getDeclaredField("mMapProfileProxy");
        privateFiled.setAccessible(true);
        privateFiled.set(mMapConnectionManager, mMapProfileProxy);

        mMapConnectionManager.connect(null);
    }

    /**
     * @brief Test case to check disconnect() method method with BluetoothDevice
     * @throws Exception
     */
    @Test
    public void test_disconnect_withDevice() throws Exception {


        Field privateFiled = mMapConnectionManager.getClass().getDeclaredField("mMapProfileProxy");
        privateFiled.setAccessible(true);
        privateFiled.set(mMapConnectionManager, mMapProfileProxy);

        mMapConnectionManager.disconnect(mDevice);
    }

    /**
     * @brief Test case to check disconnect() method with null parameter
     * @throws Exception
     */
    @Test
    public void test_disconnect_withDeviceNull() throws Exception {


        Field privateFiled = mMapConnectionManager.getClass().getDeclaredField("mMapProfileProxy");
        privateFiled.setAccessible(true);
        privateFiled.set(mMapConnectionManager, mMapProfileProxy);

        mMapConnectionManager.disconnect(null);
    }

    /**
     * @brief Test case to check onReceive() method in MapEventReceiver inner class
     *        with intent action = MAP_CONNECTION_STATE_CHANGED
     * @throws Exception
     */
    @Test
    public void test_mapEventReceiveOnReceive_withActionMAPConnectionStateChanged()
            throws Exception {



        Field privateFiled = mMapConnectionManager.getClass().getDeclaredField("mMapEventReceiver");
        privateFiled.setAccessible(true);

        Object fieldValue = privateFiled.get(mMapConnectionManager);

        Method mMethod = fieldValue.getClass().getDeclaredMethod("onReceive",
                Context.class, Intent.class);

        Mockito.when(mIntent.getAction()).thenReturn(DeviceServiceConstants.MAP_CONNECTION_STATE_CHANGED);
        mMethod.invoke(fieldValue, mContext, mIntent);
    }

    /**
     * @brief Test case to check onReceive() method in MapEventReceiver inner class
     *          with all input parameter null
     * @throws Exception
     */
    @Test
    public void test_mapEventReceiveOnReceive_withAllParameterNull()
            throws Exception {

        Field privateFiled = mMapConnectionManager.getClass().getDeclaredField("mMapEventReceiver");
        privateFiled.setAccessible(true);

        Object fieldValue = privateFiled.get(mMapConnectionManager);

        Method mMethod = fieldValue.getClass().getDeclaredMethod("onReceive",
                Context.class, Intent.class);

        Mockito.when(mIntent.getAction()).thenReturn(DeviceServiceConstants.MAP_CONNECTION_STATE_CHANGED);
        mMethod.invoke(fieldValue, null, null);
    }

    /**
     * @brief Test case to check onReceive() method in MapEventReceiver inner class
     *          with intent action = null
     * @throws Exception
     */
    @Test
    public void test_mapEventReceiveOnReceive_withActionNull()
            throws Exception {




        Field privateFiled = mMapConnectionManager.getClass().getDeclaredField("mMapEventReceiver");
        privateFiled.setAccessible(true);

        Object fieldValue = privateFiled.get(mMapConnectionManager);

        Method mMethod = fieldValue.getClass().getDeclaredMethod("onReceive",
                Context.class, Intent.class);

        when(mIntent.getAction()).thenReturn(DeviceServiceConstants.ACTION_AUTO_REPLY_SEND_MESSAGE);
        mMethod.invoke(fieldValue, mContext, mIntent);
    }

    /**
     * @brief Test case initializeConnectedDeviceList
     */
    @Test
    public void test_initializeConnectedDeviceList_nullBluetoothProfile()
            throws Exception {
        List<BluetoothDevice> connectedDevices;
        setPrivateField("mBluetoothProfile",null);
        connectedDevices = mMapConnectionManager.initializeConnectedDeviceList();
       Assert.assertNull(connectedDevices);
    }

    /**
     * @brief Test case initializeConnectedDeviceList
     */
    @Test
    public void test_initializeConnectedDeviceList()
            throws Exception {
        List<BluetoothDevice> connectedDevices;
        setPrivateField("mBluetoothProfile", mBluetoothProfile);
        when(mDeviceConnectionListener.isDeviceProfileEnabled(mDevice.getAddress(),
                DeviceConstants.PROFILE_HFP)).thenReturn(true);
        when(mDeviceConnectionListener.isChargeOnlyModeEnabled(mDevice.getAddress())).thenReturn(false);
        IProfileConnectionStatus mProfileConnectionListener =
                Mockito.mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",mProfileConnectionListener);
        connectedDevices = mMapConnectionManager.initializeConnectedDeviceList();
        Assert.assertEquals(connectedDevices,mBluetoothProfile.getConnectedDevices());

    }

    /**
     * @brief Private method to create innerclass object for MapConnectionManager
     */

    public Object MapEventHandler_Constructor() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.MapConnectionManager$MapEventHandler");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(MapConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mMapConnectionManager);

    }


    /**
     * @brief   Test case to invoked the onServiceconnected method for notify the client when the proxy object has been
     *          connected to the service.
     */
    @Test
    public void test_handleMessage() throws Exception {

        Object mMapEventHandler = MapEventHandler_Constructor();
        Method mMethod = mMapEventHandler.getClass().getDeclaredMethod("handleMessage", Message.class);
        Message msg=new Message();
        msg.what=2;
        mMethod.invoke(mMapEventHandler,msg );
        msg.what=3;
        mMethod.invoke(mMapEventHandler,msg );
    }

    /**
     * @brief Private method to create innerclass object for MapConnectionManager
     */

    private Object MapServiceConnection_MapServiceConnection() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.MapConnectionManager$MapServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(MapConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mMapConnectionManager);

    }

    /**
     * @brief   Test case to invoked the onServiceconnected method for notify the client when the proxy object has been
     *          connected to the service.
     */
    @Test
    public void test_ServiceConnected() throws Exception {

        Object fieldValue = MapServiceConnection_MapServiceConnection();
        IProfileConnectionStatus mProfileConnectionListener =
                Mockito.mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",mProfileConnectionListener);
        Method mMethod = fieldValue.getClass().getDeclaredMethod("onServiceConnected", int.class,BluetoothProfile.class);

        mMethod.invoke(fieldValue, 1,mBluetoothProfile);
    }

    /**
     * @brief   Test case to invoked the onServiceDisconnected method .
     */
    @Test
    public void test_ServiceDisconnected() throws Exception {

        Object fieldValue = MapServiceConnection_MapServiceConnection();
        Method mMethod = fieldValue.getClass().getDeclaredMethod("onServiceDisconnected", int.class);

        mMethod.invoke(fieldValue, 1);
    }

    /**
     * @brief Test case to invoked the sendMessagesFromMap method .
     */
    @Test
    public void test_sendMessagesFromMap() throws Exception {

        HashMap<String, ArrayList<Intent>> mPendingMessageMap = new HashMap<>();
        ArrayList<Intent> intentArrayList = new ArrayList<>();
        when(mDevice.getAddress()).thenReturn(CONST_DEVICE_ID);
        intentArrayList.add(mIntent);
        mPendingMessageMap.put(CONST_DEVICE_ID, intentArrayList);

        setPrivateField("mPendingMessageMap", mPendingMessageMap);
        Method mMethod = mMapConnectionManager.getClass().getDeclaredMethod("sendMessagesFromMap", BluetoothDevice.class);
        mMethod.setAccessible(true);

       // mMethod.invoke(mMapConnectionManager, mDevice);
    }

    /**
     * @brief   Test case to invoked the removePendingMessagesFromMap method .
     */
    @Test
    public void test_removePendingMessagesFromMap() throws Exception {
        mMapConnectionManager.removePendingMessagesFromMap(mDevice);

        HashMap<String, ArrayList<Intent>> mPendingMessageMap = new HashMap<>();
        ArrayList<Intent> intentArrayList=new ArrayList<>();
        when(mDevice.getAddress()).thenReturn(CONST_DEVICE_ID);
        intentArrayList.add(mIntent);
        mPendingMessageMap.put(CONST_DEVICE_ID,intentArrayList);

        setPrivateField("mPendingMessageMap",mPendingMessageMap);

        mMapConnectionManager.removePendingMessagesFromMap(mDevice);

    }

    /**
     * @brief   Test case to invoked the addToPendingMessageMap method .
     */
    @Test
    public void test_addToPendingMessageMap() throws Exception {

        HashMap<String, ArrayList<Intent>> mPendingMessageMap = new HashMap<>();
        ArrayList<Intent> intentArrayList=new ArrayList<>();
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.EXTRA_DEVICE_ADDRESS,CONST_DEVICE_ID);

        when(mIntent.getExtras()).thenReturn(bundle);
        when(mDevice.getAddress()).thenReturn(CONST_DEVICE_ID);
        intentArrayList.add(mIntent);
        mPendingMessageMap.put(CONST_DEVICE_ID,intentArrayList);


        setPrivateField("mPendingMessageMap",mPendingMessageMap);
        Method mMethod = mMapConnectionManager.getClass().getDeclaredMethod("addToPendingMessageMap", Intent.class);
        mMethod.setAccessible(true);

        when(mDeviceConnectionListener.getConnectionStatus(mDevice.getAddress(),
                        DeviceConstants.PROFILE_MAP)).thenReturn(BluetoothProfile.STATE_CONNECTED);
        when(mBluetoothAdapter.getRemoteDevice(CONST_DEVICE_ID)).thenReturn(mDevice);
        mMethod.invoke(mMapConnectionManager, mIntent);
    }

    /**
     * @brief   Test case to invoked the handleConnectedMapConnectionStateChange method .
     */
    @Test(expected = Exception.class)
    public void test_handleConnectedMapConnectionStateChange() throws Exception {
        HashMap<String, ArrayList<Intent>> mPendingMessageMap = new HashMap<>();
        ArrayList<Intent> intentArrayList = new ArrayList<>();
        when(mDevice.getAddress()).thenReturn(CONST_DEVICE_ID);
        intentArrayList.add(mIntent);
        mPendingMessageMap.put(CONST_DEVICE_ID, intentArrayList);
        setPrivateField("mPendingMessageMap", mPendingMessageMap);
        Method mMethod = mMapConnectionManager.getClass().getDeclaredMethod("handleConnectedMapConnectionStateChange", int.class, BluetoothDevice.class);
        mMethod.setAccessible(true);
        mMethod.invoke(mMapConnectionManager, 1, mDevice);

    }

    /**
     * @brief   Test case to invoked the removeDeviceFromMap method .
     */
    @Test
    public void test_removeDeviceFromMap()throws Exception{

        mMapConnectionManager.removeDeviceFromMap(mBluetoothDevice);
    }

    /**
     * @brief Test case to invoke the reGetProfileProxy method .
     */
    @Test
    public void test_getProfileProxyWhenBtOn(){
        mMapConnectionManager.getProfileProxyWhenBtOn();
    }

    /**
     * @brief Test case to invoke the closeProfileProxy method .
     */
    @Test
    public void test_closeProfileProxy(){
        mMapConnectionManager.closeProfileProxy();
    }


}
