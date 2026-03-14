/**
 * @file        HfpConnectionManagerTest.java
 * @brief       Test class for HFP connection manager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionPolicyManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowBluetoothDevice;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

/**
 * @brief   Class used to test HFP connection functionality
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class})
public class HfpConnectionManagerTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Integer constant for call id
     */
    private static final int CALL_ID = 1;

    /**
     * String constants for device id
     */
    private static final String DEVICE_ID = "9C:5H:CR:5T";

    /**
     * Application context instance
     */
    @Mock
    private Context mContext;

    /**
     * Instance of intent
     */
    @Mock
    private Intent mIntent;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Instance of intent
     */
    @Mock
    private BluetoothProfile mBluetoothProfile;

    /**
     * Instance of BluetoothAdapter
     */
    @Mock
    BluetoothAdapter mBluetoothAdapter;
    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */

    private IDeviceConnectionStatus mDeviceConnectionListener;
    /**
     * Instance of ConnectionPolicyManager
     */
    @Mock
    ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * Instance of ConnectionPolicyManager
     */
    @Mock
    IProfileConnectionStatus profileConnectionStatus;

    /**
     * Instance of BluetoothDevice collection
     */
    List<BluetoothDevice> bluetoothDevices=new ArrayList<>();
    /**
     * Bluetooth device instance
     */
    @Mock
    private BluetoothDevice mDevice;

    /**
     * Instance to store HFP profile proxy object
     */
    @Mock
    private Object mHfpProfileProxy;


    /**
     * Instance to BluetoothDevice
     */
    @Mock
    private BluetoothDevice mBluetoothDevice;

    /**
     * Instance of PhoneHmiListener
     */
    @Mock
    private RemoteCallbackList<IDeviceManagerCallbacks> mRemoteCallbackList;
    /**
     * Instance of HfpConnectionManager class
     */
    @InjectMocks
    private HfpConnectionManager mHfpConnectionManager;

    /**
     * Instance of {@link DeviceData}
     */
    private DeviceData mDeviceData;

    /**
     * Device name for testing
     */
    private final String mDeviceName = "Melco Device";

    /**
     * Device address for testing
     */
    private final String mDeviceAddress = "00:11:22";
    /**
     * @brief Private Method used to initialize the data members in HfpConnectionManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */

    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mHfpConnectionManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mHfpConnectionManager, value);

    }

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public  void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        //PowerMockito.mockStatic(BluetoothAdapter.class);
        mContext = mock(Context.class);
        mDevice=mock(BluetoothDevice.class);
        mBluetoothProfile=mock(BluetoothProfile.class);
        mBluetoothAdapter=mock(BluetoothAdapter.class);
        mDeviceConnectionListener=mock(IDeviceConnectionStatus.class);
        //mDevice=mock(BluetoothDevice.class);
        mLogUtility=mock(LogUtility.class);
        // PowerMockito.when(mBluetoothAdapter.getDefaultAdapter()).thenReturn(mBluetoothAdapter);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        mDevice=mock(BluetoothDevice.class);
        mHfpConnectionManager= new HfpConnectionManager(mContext, mDeviceConnectionListener, profileConnectionStatus);
        setPrivateField("mHfpProfileProxy", mHfpProfileProxy);
        mBluetoothProfile=mock(BluetoothProfile.class);

        bluetoothDevices.add(mDevice);
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(bluetoothDevices);

        when(mDevice.getAddress()).thenReturn(mDeviceAddress);
        setPrivateField("mBluetoothProfile",mBluetoothProfile);
    }

    /**
     * @brief   Test case to check connect() method with BluetoothDevice
     */
    @Test
    public void test_connect() throws Exception{

        mHfpConnectionManager.connect(mDevice);
    }

    /**
     * @brief   Test case to check connect() method with null parameter
     * @throws  NoSuchFieldException, IllegalAccessException
     */
    @Test
    public void test_connect_withDeviceNull() throws NoSuchFieldException, IllegalAccessException {

        mHfpConnectionManager.connect(null);
    }

    /**
     * @brief   Test case to check disconnect() method method with BluetoothDevice
     * @throws  NoSuchFieldException, IllegalAccessException
     */
    @Test
    public void test_disconnect() throws NoSuchFieldException, IllegalAccessException {

        mHfpConnectionManager.disconnect(mDevice);
    }

    /**
     * @brief   Test case to check disconnect() method with null parameter
     * @throws  NoSuchFieldException, IllegalAccessException
     */
    @Test
    public void test_disconnect_withParameterNull() throws NoSuchFieldException, IllegalAccessException {

        mHfpConnectionManager.disconnect(null);
    }



    /**
     * @brief   Test case to check and verify getConnectedDeviceList() method
     */
    @Test
    public void test_getConnectedDevice() {
        assertNotNull(mHfpConnectionManager.getConnectedDeviceList());
    }


    /**
     * @brief   inner class creation for HfpServiceConnection
     */

    private Object innerClassCreation_HfpEventReceiver() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.HfpConnectionManager$HfpEventReceiver");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(mHfpConnectionManager.getClass());
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mHfpConnectionManager);
        return obj;
    }


    /**
     * @brief   Test case to check onReceive() method in HfpEventReceiver inner class
     */
    @Test
    public void test_hfpEventReceiveOnReceive_withAllParameterNull() throws Exception{
        Object hfpEventReceiver=innerClassCreation_HfpEventReceiver();
        Method mMethod = hfpEventReceiver.getClass().getDeclaredMethod("onReceive", Context.class,Intent.class);
        mMethod.invoke(hfpEventReceiver,null, null);
    }

    /**
     * @brief   Test case to check onReceive() method in HfpEventReceiver inner class
     *          with intent action = null
     */
    @Test
    public void test_hfpEventReceiveOnReceive_withActionNull()
            throws Exception{


        Object hfpEventReceiver = innerClassCreation_HfpEventReceiver();

        Method mMethod = hfpEventReceiver.getClass().getDeclaredMethod("onReceive", Context.class,Intent.class);
        mIntent=mock(Intent.class);
        Mockito.when(mIntent.getAction()).thenReturn(null);
        mMethod.invoke(hfpEventReceiver,mContext, mIntent);
    }

    /**
     * @brief   Test case to check onReceive() method in HfpEventReceiver inner class
     *          with intent action = HFP_CONNECTION_STATE_CHANGED
     */
    @Test
    public void test_hfpEventReceiveOnReceive_withActionHFPConnectionStateChanged()
            throws Exception {


        Object hfpEventReceiver = innerClassCreation_HfpEventReceiver();

        Method mMethod = hfpEventReceiver.getClass().getDeclaredMethod("onReceive",
                Context.class,Intent.class);
        mIntent=mock(Intent.class);
        Mockito.when(mIntent.getAction()).thenReturn(
                DeviceServiceConstants.ACTION_AG_EVENT,DeviceServiceConstants
                        .ACTION_AUDIO_STATE_CHANGED,
                DeviceServiceConstants.ACTION_VENDOR_SPECIFIC_HEADSETCLIENT_EVENT,
                DeviceServiceConstants.HFP_CONNECTION_STATE_CHANGED,
                DeviceServiceConstants.ACTION_VENDOR_SPECIFIC_HEADSETCLIENT_EVENT);
        Mockito.when(mIntent.getStringExtra(DeviceServiceConstants
                .EXTRA_VENDOR_EVENT_FULL_ARGS)).thenReturn(DeviceConstants.SIRI_AVAILABLE_STATUS ,
                DeviceConstants.SIRI_ENABLED,
                DeviceConstants.SIRI_DISABLED,
                DeviceConstants.SIRI_NOT_SUPPORTED);
        Mockito.when(mIntent
                .getStringExtra(DeviceServiceConstants.EXTRA_VENDOR_EVENT_CODE))
                .thenReturn( DeviceConstants.SIRI_APLSIRI);

        DeviceStatusManager mDeviceStatusManager=mock(DeviceStatusManager.class);
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        setPrivateField("mDeviceStatusManager",mDeviceStatusManager);
        mMethod.invoke(hfpEventReceiver,mContext, mIntent);
        mMethod.invoke(hfpEventReceiver,mContext, mIntent);
        mMethod.invoke(hfpEventReceiver,mContext, mIntent);
        mMethod.invoke(hfpEventReceiver,mContext, mIntent);
        mMethod.invoke(hfpEventReceiver,mContext, mIntent);
    }

    /**
     * @brief Test case to check onReceive() method in HfpEventReceiver inner class
     * with intent action = HFP_CONNECTION_STATE_CHANGED
     */
    @Test
    public void test_hfpEventReceiveOnReceive_withActionHFPConnectionStateChanged_siri()
            throws Exception {


        Object hfpEventReceiver = innerClassCreation_HfpEventReceiver();

        Method mMethod = hfpEventReceiver.getClass().getDeclaredMethod("onReceive",
                Context.class, Intent.class);
        mIntent = mock(Intent.class);
        Mockito.when(mIntent.getAction()).thenReturn(DeviceServiceConstants
                .ACTION_VENDOR_SPECIFIC_HEADSETCLIENT_EVENT);
        Mockito.when(mIntent.getStringExtra(DeviceServiceConstants
                .EXTRA_VENDOR_EVENT_FULL_ARGS)).thenReturn(DeviceConstants.SIRI_AVAILABLE_STATUS,
                DeviceConstants.SIRI_AVAILABLE_STATUS);
        Mockito.when(mIntent
                .getStringExtra(DeviceServiceConstants.EXTRA_VENDOR_EVENT_CODE))
                .thenReturn(DeviceConstants.SIRI_XAMPL);

        DeviceStatusManager mDeviceStatusManager = mock(DeviceStatusManager.class);
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        setPrivateField("mDeviceStatusManager", mDeviceStatusManager);
        mMethod.invoke(hfpEventReceiver, mContext, mIntent);
    }

    /**
     * @brief Test case to check onReceive() method in HfpEventReceiver inner class
     */
    @Test
    public void test_handleHfpConnectionStateChange() throws Exception {
        Method privateMethod = mHfpConnectionManager.getClass().getDeclaredMethod("handleHfpConnectionStateChange", Intent.class);
        privateMethod.setAccessible(true);

        mIntent = mock(Intent.class);
        Mockito.when(mIntent
                .getParcelableExtra(BluetoothDevice.EXTRA_DEVICE))
                .thenReturn(ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB"));
        Mockito.when(mIntent
                .getIntExtra(BluetoothProfile.EXTRA_STATE,DeviceConstants.ConnectionState.DISCONNECTED))
                .thenReturn(DeviceConstants.ConnectionState.CONNECTED,
                        DeviceConstants.ConnectionState.DISCONNECTING,
                        DeviceConstants.ConnectionState.DISCONNECTED);

        IProfileConnectionStatus mProfileConnectionListener = mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",mProfileConnectionListener);
        privateMethod.invoke(mHfpConnectionManager, mIntent);
    }

    /**
     * @brief Test case to check onReceive() method in HfpEventReceiver inner class with device disconnected
     */
    @Test
    public void test_handleHfpConnectionStateChange_disconnected() throws Exception {
        Method privateMethod = mHfpConnectionManager.getClass().getDeclaredMethod("handleHfpConnectionStateChange", Intent.class);
        privateMethod.setAccessible(true);

        mIntent = mock(Intent.class);
        Mockito.when(mIntent
                .getParcelableExtra(BluetoothDevice.EXTRA_DEVICE))
                .thenReturn(ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB"));
        Mockito.when(mIntent
                .getIntExtra(BluetoothProfile.EXTRA_STATE, DeviceConstants.ConnectionState.DISCONNECTED))
                .thenReturn(DeviceConstants.ConnectionState.DISCONNECTED);
        IProfileConnectionStatus mProfileConnectionListener = mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",mProfileConnectionListener);
        privateMethod.invoke(mHfpConnectionManager, mIntent);
    }

    /**
     * @brief Test case to check onReceive() method in HfpEventReceiver inner class with device disconnected
     */
    @Test
    public void test_handleHfpConnectionStateChange_default() throws Exception {
        Method privateMethod = mHfpConnectionManager.getClass().getDeclaredMethod("handleHfpConnectionStateChange", Intent.class);
        privateMethod.setAccessible(true);

        mIntent = mock(Intent.class);
        Mockito.when(mIntent
                .getParcelableExtra(BluetoothDevice.EXTRA_DEVICE))
                .thenReturn(ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB"));
        Mockito.when(mIntent
                .getIntExtra(BluetoothProfile.EXTRA_STATE, DeviceConstants.ConnectionState.DISCONNECTED))
                .thenReturn(DeviceConstants.ConnectionState.INVALID);
        privateMethod.invoke(mHfpConnectionManager, mIntent);
    }

    /**
     * @brief Test case to check onReceive() method in HfpEventReceiver inner class
     */
    @Test
    public void test_handleHfpConnectionStateChange_nullDevice() throws Exception {
        Method privateMethod = mHfpConnectionManager.getClass().getDeclaredMethod("handleHfpConnectionStateChange", Intent.class);
        privateMethod.setAccessible(true);

        mIntent = mock(Intent.class);
        Mockito.when(mIntent
                .getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(null);
        privateMethod.invoke(mHfpConnectionManager, mIntent);
    }

    /**
     * @brief   Test case to check and verify getConnectedDeviceDetails method
     */
    @Test
    public void test_getConnectedDeviceDetails() throws Exception {
        DeviceData deviceDetail = new DeviceData();
        DeviceStatusManager mDeviceStatusManager =mock(DeviceStatusManager.class);
        setPrivateField("mDeviceStatusManager",mDeviceStatusManager);
        when(mDeviceStatusManager.getConnectedDeviceDetails(mDeviceAddress)).thenReturn(deviceDetail);
        mHfpConnectionManager.getConnectedDeviceDetails(mDeviceAddress);
    }

    /**
     * @brief Test case to check and verify getConnectedDeviceDetails method null deviceDetails
     */
    @Test
    public void test_getConnectedDeviceDetails_nullDeviceDetails() throws Exception {
        DeviceStatusManager mDeviceStatusManager = mock(DeviceStatusManager.class);
        setPrivateField("mDeviceStatusManager", mDeviceStatusManager);
        when(mDeviceStatusManager.getConnectedDeviceDetails(mDeviceAddress)).thenReturn(null);
        mHfpConnectionManager.getConnectedDeviceDetails(mDeviceAddress);
    }


    /**
     * @brief Test case to check and verify getConnectedDeviceDetails method with null device details
     */
    @Test
    public void test_getConnectedDeviceDetails_nullDeviceStatusManager() throws Exception {
        setPrivateField("mDeviceStatusManager",null);
        mHfpConnectionManager.getConnectedDeviceDetails(mDeviceAddress);
    }


    /**
     * @brief   Test case to check and verify updateHfpProfilesCurrentStatus method
     */
    @Test
    public void test_updateHfpProfilesCurrentStatus() {
        mHfpConnectionManager.updateHfpProfilesCurrentStatus();
    }

    /**
     * @brief Test case to check and verify updateHfpProfilesCurrentStatus method
     */
    @Test
    public void test_updateHfpProfilesCurrentStatus_nullBtProfile() {
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(null);
        mHfpConnectionManager.updateHfpProfilesCurrentStatus();
    }

    /**
     * @brief Test case to check and verify updateHfpProfilesCurrentStatus method with
     * empty connected devices
     */
    @Test
    public void test_updateHfpProfilesCurrentStatus_emptyConnectedDevice() throws Exception {
        List<BluetoothDevice> bluetoothDevices = new ArrayList<>();
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(bluetoothDevices);
        HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
        mConnectedDeviceMap.put("1", ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB"));
        mConnectedDeviceMap.put("2",ShadowBluetoothDevice.newInstance("00:11:22:33:AA:CC"));
        setPrivateField("mConnectedDeviceMap",mConnectedDeviceMap);
        List<BluetoothDevice> deviceList = new ArrayList<>(mConnectedDeviceMap.values());
        when(mDeviceConnectionListener.getSortedConnectedDeviceList(deviceList)).thenReturn(deviceList);
        IProfileConnectionStatus mProfileConnectionListener = mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",mProfileConnectionListener);
        mHfpConnectionManager.updateHfpProfilesCurrentStatus();
    }

    /**
     * @brief   Test case to check and verify getAudioState method
     */
    @Test
    public void test_getAudioState() {
        mHfpConnectionManager.getAudioState(mDevice);
    }

    /**
     * @brief   Test case to check and verify connectAudio method
     */
    @Test
    public void test_connectAudio() {
        mHfpConnectionManager.connectAudio(mDevice);
    }

    /**
     * @brief   Test case to check and verify disconnectAudio method
     */
    @Test
    public void test_disconnectAudio() {
        mHfpConnectionManager.disconnectAudio(mDevice);
    }

    /**
     * @brief   Test case to check and verify initializeConnectedDeviceList method
     */
    @Test
    public void test_initializeConnectedDeviceList() throws Exception {

        when(mDeviceConnectionListener.isDeviceProfileEnabled(anyString(),anyInt())).thenReturn(true);
        when(mDeviceConnectionListener.isChargeOnlyModeEnabled(mDeviceAddress)).thenReturn(false);
        IProfileConnectionStatus mProfileConnectionListener = mock(IProfileConnectionStatus.class);
        setPrivateField("mProfileConnectionListener",mProfileConnectionListener);
        assertEquals(mHfpConnectionManager.initializeConnectedDeviceList(),bluetoothDevices);
    }

    /**
     * @brief   inner class creation for HfpServiceConnection
     */

    private Object innerClassCreation() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.HfpConnectionManager$HfpServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(mHfpConnectionManager.getClass());
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mHfpConnectionManager);
        return obj;
    }

    /**
     * @brief Test case  for onServiceConnected method  in a inner class  HfpServiceConnection .
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Object obj = innerClassCreation();
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("onServiceConnected", int.class, BluetoothProfile.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, 1, mBluetoothProfile);

    }

    /**
     * @brief Test case  for onServiceDisonnected method  in a inner class  HfpServiceConnection .
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        Object obj = innerClassCreation();
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("onServiceDisconnected", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, 1);

    }

    /**
     * @brief Test case to sendSiriEyesFreeAtCommand
     */
    @Test
    public void test_sendSiriEyesFreeAtCommands()throws Exception{
        mHfpConnectionManager.sendSiriEyesFreeAtCommands(mBluetoothDevice,"command");
    }

    /**
     * @brief Test case to handle notifyAgEventsChange
     */
    @Test
    public void test_notifyAgEventsChange() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Bundle bundle = mock(Bundle.class);
        Method method = mHfpConnectionManager.getClass().getDeclaredMethod
                ("notifyAgEventsChange", Bundle.class, BluetoothDevice.class);
        method.setAccessible(true);
        method.invoke(mHfpConnectionManager, bundle, mBluetoothDevice);

    }

    /**
     * @brief Test case to handle notifyAgEventsChange with mDeviceStatusManager null
     */
    @Test
    public void test_notifyAgEventsChange_deviceStatusManagerNull() throws Exception {

        Bundle bundle = mock(Bundle.class);
        setPrivateField("mDeviceStatusManager",null);
        Method method = mHfpConnectionManager.getClass().getDeclaredMethod
                ("notifyAgEventsChange", Bundle.class, BluetoothDevice.class);
        method.setAccessible(true);
        method.invoke(mHfpConnectionManager, bundle, mBluetoothDevice);

    }

    /**
     * @brief Test case to handle notifyHfpconnectionChanged
     */
    @Test
    public void test_notifyHfpconnectionChanged() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        Method method = mHfpConnectionManager.getClass().getDeclaredMethod
                ("notifyHfpconnectionChanged", Intent.class);
        method.setAccessible(true);
        method.invoke(mHfpConnectionManager,intent);

    }

    /**
     * @brief Test case to handle notifyDeviceDetailsChange
     */
    @Test
    public void test_notifyDeviceDetailsChange() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        mIntent = mock(Intent.class);
        Method method = mHfpConnectionManager.getClass().getDeclaredMethod
                ("notifyDeviceDetailsChange", Intent.class);
        method.setAccessible(true);
        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        method.invoke(mHfpConnectionManager, mIntent);

    }

    /**
     * @brief Test case to handle checkEnabledOrMaxLimitReached
     * @throws Exception : throws remote IllegalAccessException, NoSuchMethodException,
     * InvocationTargetException
     */
    @Test
    public void test_checkEnabledOrMaxLimitReached() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mHfpConnectionManager.getClass().getDeclaredMethod
                ("checkEnabledOrMaxLimitReached", String.class);
        method.setAccessible(true);
        method.invoke(mHfpConnectionManager,mDeviceAddress);
    }

    /**
     * @brief Test case to handle notifyAudioStateChanged
     */
    @Test
    public void test_notifyAudioStateChanged() throws Exception {

        mBluetoothDevice = ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB");
        Method mMethod = mHfpConnectionManager.getClass().getDeclaredMethod(
                "notifyAudioStateChanged",BluetoothDevice.class, int.class);
        mMethod.setAccessible(true);
        mMethod.invoke(mHfpConnectionManager,mBluetoothDevice,1);

    }

    /**
     * @brief Test case to handle removeDeviceFromMap
     */
    @Test
    public void test_removeDeviceFromMap()  {
        mBluetoothDevice = PowerMockito.mock(BluetoothDevice.class);
        mHfpConnectionManager.removeDeviceFromMap(mBluetoothDevice);
    }

    /**
     * @brief Test case to check connectAudio method with mHfpProfileProxy not null
     */
    @Test
    public void test_connectAudio_mHfpProfileProxyNotNull() throws Exception {
        mHfpProfileProxy = new Object();
        setPrivateField("mHfpProfileProxy",mHfpProfileProxy);
        Boolean result = mHfpConnectionManager.connectAudio(mDevice);
        Assert.assertEquals(false,result);
    }

    /**
     * @brief Test case to check getCurrentAgEvents method
     */
    @Test
    public void test_getCurrentAgEvents() throws Exception {
        mHfpProfileProxy = new Object();
        setPrivateField("mHfpProfileProxy",mHfpProfileProxy);
        Bundle result = mHfpConnectionManager.getCurrentAgEvents(mDevice);
        Assert.assertNull(result);
    }

    /**
     * @brief Test case to check sendSiriEyesFreeAtCommands method with mHfpProfileProxy not null
     */
    @Test
    public void test_sendSiriEyesFreeAtCommands_mHfpProfileProxyNotNull() throws Exception {
        mHfpProfileProxy = new Object();
        setPrivateField("mHfpProfileProxy",mHfpProfileProxy);
        Boolean result = mHfpConnectionManager.sendSiriEyesFreeAtCommands(mDevice,
                "Siri command");
        Assert.assertEquals(false,result);
    }

    /**
     * @brief Test case to check getAudioState method with mHfpProfileProxy not null
     */
    @Test
    public void test_getAudioState_mHfpProfileProxyNotNull() throws Exception {
        mHfpProfileProxy = new Object();
        setPrivateField("mHfpProfileProxy",mHfpProfileProxy);
        int result = mHfpConnectionManager.getAudioState(mDevice);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case to check disconnectAudio method with mHfpProfileProxy not null
     */
    @Test
    public void test_disconnectAudio_mHfpProfileProxyNotNull() throws Exception {
        mHfpProfileProxy = new Object();
        setPrivateField("mHfpProfileProxy",mHfpProfileProxy);
        Boolean result = mHfpConnectionManager.disconnectAudio(mDevice);
        Assert.assertEquals(false,result);

    }

    /**
     * @brief Test case to check connect method with mHfpProfileProxy not null
     */
    @Test
    public void test_connect_mHfpProfileProxyNotNull() throws Exception {
        mHfpProfileProxy = new Object();
        setPrivateField("mHfpProfileProxy",mHfpProfileProxy);
        mHfpConnectionManager.connect(mDevice);
    }

    /**
     * @brief Test case to check method removeDeviceStatusMapEntry
     */
    @Test
    public void test_removeDeviceStatusMapEntry() throws Exception {
        setPrivateField("mDeviceStatusManager",null);
        mHfpConnectionManager.removeDeviceStatusMapEntry("Device Id");
    }

    /**
     * @brief Test case to handle notifyDeviceDetailsChange with mDeviceStatusManager_Null
     */
    @Test
    public void test_notifyDeviceDetailsChange_mDeviceStatusManagerNull() throws Exception {
        setPrivateField("mDeviceStatusManager",null);
        Intent intent = mock(Intent.class);
        Method method = mHfpConnectionManager.getClass().getDeclaredMethod
                ("notifyDeviceDetailsChange", Intent.class);
        method.setAccessible(true);
        method.invoke(mHfpConnectionManager, intent);

    }

    /**
     * @brief Test case to handle updateConnectedDeviceMap
     */
    @Test
    public void test_updateConnectedDeviceMap() throws Exception {
        Method method = mHfpConnectionManager.getClass().getDeclaredMethod
                ("updateConnectedDeviceMap", int.class,BluetoothDevice.class);
        method.setAccessible(true);
        method.invoke(mHfpConnectionManager,  DeviceConstants.ConnectionState.CONNECTED, mBluetoothDevice);
    }

    /**
     * @brief Test case to invoke the reGetProfileProxy method .
     */
    @Test
    public void test_getProfileProxyWhenBtOn(){
        mHfpConnectionManager.getProfileProxyWhenBtOn();
    }

    /**
     * @brief Test case to invoke the closeProfileProxy method .
     */
    @Test
    public void test_closeProfileProxy(){
        mHfpConnectionManager.closeProfileProxy();
    }

}