/**
 * @file        PbapConnectionManagerTest.java
 * @brief       Test class for PBAP connection manager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothPbapClient;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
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
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief   Class used to test PBAP connection functionality
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, PbapConnectionManager.class})
public class PbapConnectionManagerTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Application context instance
     */

    private Context mContext;

    /**
     * Instance of intent
     */
    @Mock
    private Intent mIntent;

    /**
     * String constant for device id
     */
    private String CONST_DEVICE_ID = "AA:00:11:22";


    /**
     * Instance of Message
     */

    private Message mMessage;

    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */

    private IDeviceConnectionStatus mDeviceConnectionListener;

    /**
     * BluetoothProfile instance
     */
    BluetoothProfile mBluetoothProfile;

    /**
     * Bluetooth device instance
     */

    private BluetoothDevice mDevice;


    /**
     * IProfileConnectionStatus instance
     */

    private IProfileConnectionStatus profileConnectionStatus;

    /**
     * Instance to store PBAP profile proxy object
     */
    private Object mPbapProfileProxy;

    /**
     * Instance of PbapConnectionManager class
     */
    private PbapConnectionManager mPbapConnectionManager;

    /**
     * Instance of ConnectionPolicyManager
     */

    ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * BluetoothAdapter  instance
     */
    @Mock
    BluetoothAdapter mBluetoothAdapter;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Instance of IProfileConnectionStatus
     */
    IProfileConnectionStatus mProfileConnectionListener;

    /**
     * Device address for testing
     */
    private final String mDeviceAddress = "00:11:22";


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in PbapConnectionManager class
     */

    private void setPrivateField( String fieldName, Object value ) throws Exception {
        Field privateField = mPbapConnectionManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mPbapConnectionManager, value);


    }

    /**
     * @brief   Constructor of Test class to inject the mock objects
     */
    @Before
    public  void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
//        PowerMockito.mockStatic(BluetoothAdapter.class);
        mContext = mock(Context.class);
        mDevice=mock(BluetoothDevice.class);
        mBluetoothProfile=mock(BluetoothProfile.class);
        mBluetoothAdapter=mock(BluetoothAdapter.class);
        mDeviceConnectionListener=mock(IDeviceConnectionStatus.class);
        mProfileConnectionListener = mock(IProfileConnectionStatus.class);
        mPbapProfileProxy = mock((Object.class));
        //mDevice=mock(BluetoothDevice.class);
        mLogUtility=mock(LogUtility.class);
       // PowerMockito.when(BluetoothAdapter.getDefaultAdapter()).thenReturn(mBluetoothAdapter);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        mPbapConnectionManager = new PbapConnectionManager(mContext, mDeviceConnectionListener,profileConnectionStatus);

        setPrivateField("mPbapProfileProxy",mPbapProfileProxy);
        setPrivateField("mProfileConnectionListener",mProfileConnectionListener);

        setPrivateField("mBluetoothProfile",mBluetoothProfile);
        List<BluetoothDevice> connectedDevices=new ArrayList<>();
        connectedDevices.add(mDevice);
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(connectedDevices);
        when(mDeviceConnectionListener.isDeviceProfileEnabled(anyString(),anyInt())).thenReturn(true);
        when(mDeviceConnectionListener.isChargeOnlyModeEnabled(anyString())).thenReturn(false);
        mIntent = mock(Intent.class);
    }

    /**
     * @brief   Test case to check connect() method with BluetoothDevice
     * @throws  NoSuchFieldException, IllegalAccessException
     */
    @Test
    public void test_connect_withDevice() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        when(mDevice.getAddress()).thenReturn(mDeviceAddress);
        mPbapConnectionManager.connect(mDevice);
    }

    /**
     * @brief   Test case to check disconnect() method method with BluetoothDevice
     * @throws  NoSuchFieldException, IllegalAccessException
     */
    @Test
    public void test_disconnect_withDevice() throws NoSuchFieldException, IllegalAccessException {
        when(mDevice.getAddress()).thenReturn(mDeviceAddress);
        mPbapConnectionManager.disconnect(mDevice);
    }

    /**
     * @brief   Test case to check setPhonebookAccessPermission() method with BluetoothDevice
     * @throws  NoSuchFieldException, IllegalAccessException
     */
    @Test
    public void test_setPhonebookAccessPermission_withDevice() throws NoSuchFieldException, IllegalAccessException {

        mPbapConnectionManager.setPhonebookAccessPermission(mDevice);
    }

    /**
     * @brief   Test case to check setPhonebookAccessPermission() method with null parameter
     * @throws  NoSuchFieldException, IllegalAccessException
     */
    @Test
    public void test_setPhonebookAccessPermission_withParameterNull() throws NoSuchFieldException, IllegalAccessException {

        mPbapConnectionManager.setPhonebookAccessPermission(null);
    }


    /**
     * @brief   Test case to check and verify getConnectedDeviceList() method
     */
    @Test
    public void test_getConnectedDevice() {
        assertNotNull(mPbapConnectionManager.getConnectedDeviceList());
    }

    /**
     * @brief   Test case to check onReceive() method in PbapEventReceiver inner class
     *          with intent action = PBAP_CONNECTION_STATE_CHANGED
     * @throws  NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException
     */
    @Test
    public void test_pbapEventReceiverOnReceive_withActionPBAPConnectionStateChanged()
            throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        PbapConnectionManager mPbapConnectionManager =
                new PbapConnectionManager(mContext, mDeviceConnectionListener, profileConnectionStatus);

        Field privateFiled = mPbapConnectionManager.getClass().getDeclaredField("mPbapEventReceiver");
        privateFiled.setAccessible(true);

        Object fieldValue = privateFiled.get(mPbapConnectionManager);

        Method mMethod = fieldValue.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);

        Mockito.when(mIntent.getAction()).thenReturn(DeviceServiceConstants.PBAP_CONNECTION_STATE);
        mMethod.invoke(fieldValue, mContext, mIntent);
        Mockito.when(mIntent.getAction()).thenReturn(DeviceServiceConstants.PBAP_DOWNLOAD_STATE);
        mMethod.invoke(fieldValue, mContext, mIntent);
        Mockito.when(mIntent.getAction()).thenReturn(DeviceServiceConstants.PBAP_PB_SIZE_NOTIFICATION);
        mMethod.invoke(fieldValue, mContext, mIntent);
        Mockito.when(mIntent.getAction()).thenReturn(DeviceServiceConstants.PBAP_CONNECTION_STATE_CHANGED);
        mMethod.invoke(fieldValue, mContext, mIntent);
    }

    /**
     * @brief   Test case to check onReceive() method in PbapEventReceiver inner class
     *          with all input parameter null
     * @throws  NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException
     */
    @Test
    public void test_pbapEventReceiverOnReceive_withAllParameterNull()
            throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        PbapConnectionManager mPbapConnectionManager =
                new PbapConnectionManager(mContext, mDeviceConnectionListener,profileConnectionStatus);

        Field privateFiled = mPbapConnectionManager.getClass().getDeclaredField("mPbapEventReceiver");
        privateFiled.setAccessible(true);

        Object fieldValue = privateFiled.get(mPbapConnectionManager);

        Method mMethod = fieldValue.getClass().getDeclaredMethod("onReceive", Context.class,Intent.class);

        Mockito.when(mIntent.getAction()).thenReturn(DeviceServiceConstants.PBAP_CONNECTION_STATE_CHANGED);
        mMethod.invoke(fieldValue, null, null);
    }

    /**
     * @brief   Test case to check onReceive() method in PbapEventReceiver inner class
     *          with intent action = null
     * @throws  NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException
     */
    @Test
    public void test_pbapEventReceiverOnReceive_withActionNull()
            throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        PbapConnectionManager mPbapConnectionManager =
                new PbapConnectionManager(mContext, mDeviceConnectionListener,profileConnectionStatus);

        Field privateFiled = mPbapConnectionManager.getClass().getDeclaredField("mPbapEventReceiver");
        privateFiled.setAccessible(true);

        Object fieldValue = privateFiled.get(mPbapConnectionManager);

        Method mMethod = fieldValue.getClass().getDeclaredMethod("onReceive", Context.class,Intent.class);

        Mockito.when(mIntent.getAction()).thenReturn(null);
        mMethod.invoke(fieldValue, mContext, mIntent);
    }

    /**
     * @brief   Test case to check handleMessage() method in PbapEventHandler inner class
     *          with message.what = DeviceServiceConstants.PBAP_CONNECTION_CHANGED
     * @throws  NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException
     */
    @Test
    public void test_pbapEventHandlerhandleMessage_PBAPConnectionChanged()
            throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        PbapConnectionManager mPbapConnectionManager =
                new PbapConnectionManager(mContext, mDeviceConnectionListener,profileConnectionStatus);

        Field privateFiled = mPbapConnectionManager.getClass().getDeclaredField("mPbapEventHandler");
        privateFiled.setAccessible(true);

        Object fieldValue = privateFiled.get(mPbapConnectionManager);

        Method mMethod = fieldValue.getClass().getDeclaredMethod("handleMessage", Message.class);

        mMessage = new Message();
        mMessage.obj = mIntent;
        mMessage.what = DeviceServiceConstants.PBAP_CONNECTION_CHANGED;
        mMethod.invoke(fieldValue, mMessage);
        mMessage.what = DeviceServiceConstants.PBAP_DOWNLOAD_CHANGED;
        mMethod.invoke(fieldValue, mMessage);
        mMessage.what = DeviceServiceConstants.PBAP_PHONEBOOK_SIZE_NOTIFICATION;
        mMethod.invoke(fieldValue, mMessage);
    }

    /**
     * @brief   Test case to check handleMessage() method in PbapEventHandler inner class
     *          with default message.what
     * @throws  NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException
     */
    @Test
    public void test_pbapEventHandlerhandleMessage_default()
            throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {


        Field privateFiled = mPbapConnectionManager.getClass().getDeclaredField("mPbapEventHandler");
        privateFiled.setAccessible(true);

        Object fieldValue = privateFiled.get(mPbapConnectionManager);

        Method mMethod = fieldValue.getClass().getDeclaredMethod("handleMessage", Message.class);

        mMessage = new Message();
        mMessage.obj = mIntent;
        mMessage.what = -1;
        mMethod.invoke(fieldValue, mMessage);
    }

    /**
     * @brief Test case initializeConnectedDeviceList
     */
    @Test
    public void test_initializeConnectedDeviceList()
            throws Exception {

        List<BluetoothDevice> connectedDevices=new ArrayList<>();
        when(mDevice.getAddress()).thenReturn(mDeviceAddress);
        connectedDevices.add(mDevice);
        Assert.assertEquals(mPbapConnectionManager.initializeConnectedDeviceList(),connectedDevices);
    }
    /**
     * @brief Test case initializeConnectedDeviceList with null BT Profile
     */
    @Test
    public void test_initializeConnectedDeviceList_nullBtProfile()
            throws Exception {

        setPrivateField("mBluetoothProfile",null);
        mPbapConnectionManager.initializeConnectedDeviceList();
        setPrivateField("mBluetoothProfile",mBluetoothProfile);
    }

    /**
     * @brief Test case test_handlePbapPhonebookSizeNotification with null device
     */
    @Test
    public void test_handlePbapPhonebookSizeNotification_nullDevice() throws Exception {
        Intent intent = new Intent();
        intent.putExtra(BluetoothPbapClient.EXTRA_PHONEBOOK_PATH, "SIM/telecom/pb.vcf");
        intent.putExtra(BluetoothPbapClient.EXTRA_DOWNLOAD_RESULT, 4);
        Method mMethod = mPbapConnectionManager.getClass().getDeclaredMethod("handlePbapPhonebookSizeNotification",Intent.class);
        mMethod.setAccessible(true);
        mMethod.invoke(mPbapConnectionManager, intent);
    }

    /**
     * @brief Test case test_handlePbapPhonebookSizeNotification
     */
    @Test
    public void test_handlePbapPhonebookSizeNotification() throws Exception {
        Intent intent= new Intent();
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, mDevice);
        intent.putExtra(BluetoothPbapClient.EXTRA_PHONEBOOK_PATH, "SIM/telecom/pb.vcf");
        intent.putExtra(BluetoothPbapClient.EXTRA_DOWNLOAD_RESULT, 4);
        Method mMethod = mPbapConnectionManager.getClass().getDeclaredMethod("handlePbapPhonebookSizeNotification",Intent.class);
        mMethod.setAccessible(true);
        mMethod.invoke(mPbapConnectionManager, intent);
    }

    /**
     * @brief Test case updatePbapProfilesCurrentStatus
     */
    @Test
    public void test_updatePbapProfilesCurrentStatust()
            throws Exception {
        List<BluetoothDevice> connectedDevices = new ArrayList<>();
        //connectedDevices.add(mDevice);
        HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
        mConnectedDeviceMap.put(CONST_DEVICE_ID, mDevice);
        setPrivateField("mConnectedDeviceMap", mConnectedDeviceMap);
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(null);
        mPbapConnectionManager.updatePbapProfilesCurrentStatus();
        when(mBluetoothProfile.getConnectedDevices()).thenReturn(connectedDevices);
        mPbapConnectionManager.updatePbapProfilesCurrentStatus();
    }

    /**
     * @brief Test case handlePbapConnectionStateChange
     */
    @Test
    public void test_handlePbapConnectionStateChange()
            throws Exception {

        Intent intent=mock(Intent.class);
        when(intent.getIntExtra(BluetoothProfile.EXTRA_STATE,
                DeviceConstants.ConnectionState.DISCONNECTED)).thenReturn(2);
        when(intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);

        Method mMethod = mPbapConnectionManager.getClass().getDeclaredMethod("handlePbapConnectionStateChange",Intent.class);
        mMethod.setAccessible(true);
        mMethod.invoke(mPbapConnectionManager, intent);

        when(intent.getIntExtra(BluetoothProfile.EXTRA_STATE,
                DeviceConstants.ConnectionState.DISCONNECTED)).thenReturn(5);

        mMethod.invoke(mPbapConnectionManager, intent);
    }

    /**
     * @brief Test case handlePbapConnectionStateChange with intent null
     */
    @Test
    public void test_handlePbapConnectionStateChange_IntentNull()
            throws Exception {

        Intent intent=new Intent();
        Method mMethod = mPbapConnectionManager.getClass().getDeclaredMethod("handlePbapConnectionStateChange",Intent.class);
        mMethod.setAccessible(true);
        mMethod.invoke(mPbapConnectionManager, intent);


    }

    /**
     * @brief Test case handlePbapDownloadStateChange
     */
    @Test
    public void test_handlePbapDownloadStateChange()
            throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getIntExtra(DeviceServiceConstants.PBAP_EXTRA_STATE,
                DeviceConstants.DEFAULT_INITIALIZE_VALUE)).thenReturn(DeviceConstants.PbapDownloadState.OUTGOING_CALL_DOWNLOAD_END);
        when(intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
        Method mMethod = mPbapConnectionManager.getClass().getDeclaredMethod("handlePbapDownloadStateChange", Intent.class);
        mMethod.setAccessible(true);
        mMethod.invoke(mPbapConnectionManager, intent);
        when(intent.getIntExtra(DeviceServiceConstants.PBAP_EXTRA_STATE,
                DeviceConstants.DEFAULT_INITIALIZE_VALUE)).thenReturn(5);
        mMethod.invoke(mPbapConnectionManager, intent);
    }

    /**
     * @brief Private method to create innerclass object for PbapConnectionManager
     */

    private Object PbapConnectionManager_PbapServiceConnection() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PbapConnectionManager$PbapServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PbapConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPbapConnectionManager);

    }

    /**
     * @brief   Test case to invoked the onServiceconnected method for notify the client when the proxy object has been
     *          connected to the service.
     */
    @Test
    public void test_serviceConnected() throws Exception {

        Object pbapConnectionManager = PbapConnectionManager_PbapServiceConnection();
        Method mMethod = pbapConnectionManager.getClass().getDeclaredMethod("onServiceConnected", int.class, BluetoothProfile.class);

        List<BluetoothDevice> connectedDevices = mBluetoothProfile.getConnectedDevices();
        BluetoothDevice device = null;
        if (connectedDevices != null && !connectedDevices.isEmpty()) {
            device = connectedDevices.get(0);
            when(mDeviceConnectionListener.isDeviceProfileEnabled(device.getAddress(),
                    DeviceConstants.PROFILE_HFP)).thenReturn(true);
            when(mDeviceConnectionListener.isChargeOnlyModeEnabled(device.getAddress()))
                    .thenReturn(false);
        }
        mMethod.invoke(pbapConnectionManager, 1, mBluetoothProfile);
    }

        /**
         * @brief Test case to invoked the onServiceDisconnected method .
         */
        @Test
        public void test_serviceDisconnected () throws Exception {

            Object pbapConnectionManager = PbapConnectionManager_PbapServiceConnection();
            Method mMethod = pbapConnectionManager.getClass().getDeclaredMethod("onServiceDisconnected", int.class);

            mMethod.invoke(pbapConnectionManager, 1);
        }

        /**
         * @brief Test case to check removeDeviceFromMap
         *
         */
        @Test
        public void test_removeDeviceFromMap () throws Exception {

            mPbapConnectionManager.removeDeviceFromMap(mDevice);
        }

        /**
         * @brief Test case to check checkPbapConnectionValidity
         */
        @Test
        public void test_checkPbapConnectionValidity_nullAndEmptyCase () throws Exception {

            Map<String, Map<Integer, String>> mUserRequestedMapWithDevId = new HashMap<>();
            Map<Integer, String> userRequestedPbapMap = new HashMap<>();
            String deviceId = "1234";
            // with deviceId null
            mPbapConnectionManager.checkPbapConnectionValidity(null,
                    DeviceServiceConstants.MARKET_TYPE_EMEA, true);

            setPrivateField("mUserRequestedMapWithDevId", mUserRequestedMapWithDevId);
            userRequestedPbapMap.put(DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_START, deviceId);
            mUserRequestedMapWithDevId.put(deviceId, userRequestedPbapMap);
            mPbapConnectionManager.checkPbapConnectionValidity(deviceId,
                    DeviceServiceConstants.MARKET_TYPE_EMEA, true);

        }

        /**
         * @brief Test case to check checkPbapConnectionValidity
         */
        @Test
        public void test_checkPbapConnectionValidity () throws Exception {

            Map<String, Map<Integer, String>> mUserRequestedMapWithDevId = new HashMap<>();
            Map<Integer, String> userRequestedPbapMap = new HashMap<>();
            String deviceId = "1234";

            userRequestedPbapMap.put(DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_START, deviceId);
            mUserRequestedMapWithDevId.put(deviceId, userRequestedPbapMap);

            mPbapConnectionManager.checkPbapConnectionValidity(deviceId,
                    DeviceServiceConstants.MARKET_TYPE_EMEA, false);

            setPrivateField("mUserRequestedMapWithDevId", mUserRequestedMapWithDevId);
            mPbapConnectionManager.checkPbapConnectionValidity(deviceId,
                    DeviceServiceConstants.MARKET_TYPE_EMEA, false);
            userRequestedPbapMap.clear();
            userRequestedPbapMap.put(DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_END, deviceId);
            mPbapConnectionManager.checkPbapConnectionValidity(deviceId,
                    DeviceServiceConstants.MARKET_TYPE_EMEA, false);
            userRequestedPbapMap.clear();
            userRequestedPbapMap.put(DeviceConstants.PbapDownloadState.MISSED_CALL_DOWNLOAD_START, deviceId);
            mPbapConnectionManager.checkPbapConnectionValidity(deviceId,
                    DeviceServiceConstants.MARKET_TYPE_EMEA, false);
            userRequestedPbapMap.clear();
            userRequestedPbapMap.put(DeviceConstants.PbapDownloadState.MISSED_CALL_DOWNLOAD_END, deviceId);
            mPbapConnectionManager.checkPbapConnectionValidity(deviceId,
                    DeviceServiceConstants.MARKET_TYPE_EMEA, false);
            userRequestedPbapMap.clear();
            userRequestedPbapMap.put(DeviceConstants.PbapDownloadState.INCOMING_CALL_DOWNLOAD_START, deviceId);
            mPbapConnectionManager.checkPbapConnectionValidity(deviceId,
                    DeviceServiceConstants.MARKET_TYPE_EMEA, false);
            userRequestedPbapMap.clear();
            userRequestedPbapMap.put(DeviceConstants.PbapDownloadState.INCOMING_CALL_DOWNLOAD_END, deviceId);
            mPbapConnectionManager.checkPbapConnectionValidity(deviceId,
                    DeviceServiceConstants.MARKET_TYPE_EMEA, false);
            userRequestedPbapMap.clear();
            userRequestedPbapMap.put(DeviceConstants.PbapDownloadState.OUTGOING_CALL_DOWNLOAD_START, deviceId);
            mPbapConnectionManager.checkPbapConnectionValidity(deviceId,
                    DeviceServiceConstants.MARKET_TYPE_EMEA, false);
            userRequestedPbapMap.clear();
            userRequestedPbapMap.put(DeviceConstants.PbapDownloadState.OUTGOING_CALL_DOWNLOAD_END, deviceId);
            mPbapConnectionManager.checkPbapConnectionValidity(deviceId,
                    DeviceServiceConstants.MARKET_TYPE_EMEA, false);
        }

        /**
         * @brief Test case to invoke the reGetProfileProxy method .
         */
        @Test
        public void test_getProfileProxyWhenBtOn () {
            mPbapConnectionManager.getProfileProxyWhenBtOn();
        }

        /**
         * @brief Test case to invoke the closeProfileProxy method .
         */
        @Test
        public void test_closeProfileProxy () throws Exception {
            mPbapProfileProxy = mock(BluetoothProfile.class);
            setPrivateField("mPbapProfileProxy",mPbapProfileProxy);
            mPbapConnectionManager.closeProfileProxy();
        }

    }