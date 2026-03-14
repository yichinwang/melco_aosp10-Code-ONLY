/**
 * @file BluetoothProxyTest.java
 * @brief This file is for JUNIT testcases of BluetoothProxy
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jaison Peter
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.app.ActivityManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.ParcelUuid;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.A2dpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.AvrcpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.BluetoothManagerCallback;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceListManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DmConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.HfpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IConnectionServiceManagerCallbacks;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IDeviceConnectionStatus;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IDeviceListCallbacks;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IProfileConnectionStatus;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.MapConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PbapConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PreviousConnectionData;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IAvrcpController;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief This class is for JUNIT testcases of BluetoothProxy
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, DeviceData.class, DeviceInformation.class, ExtSrvManager.class,
        UserDb.class, BluetoothProxy.class, EventProducer.class,
        IConnectionManagementServiceCallback.class, VehicleConfigManager.class,
        FixedLogdogCyclic.class})
public class BluetoothProxyTest {

    String deviceIdPixel = "00:02:04:Pixel";

    /**
     * BluetoothProxy instance
     */
    @Mock
    private BluetoothProxy mBluetoothProxy;
    @Mock
    DeviceDataMap sPairedDeviceListMap;

    @Mock
    HashMap<String, BluetoothDevice> sBluetoothDeviceListMap;
    @Mock
    HashMap<String, BluetoothDevice> mFoundBluetoothDeviceListMap;
    //Field mBluetoothAdapter of type BluetoothAdapter - was not mocked since Mockito doesn't
    // mock a Final class when 'mock-maker-inline' option is not set
    @Mock
    Handler mAuthenticationWaitHandler;

    @Mock
    Timer mBondingStartedTimer;

    @InjectMocks
    PbapConnectionManager mPbapConnectionManager;

    @InjectMocks
    HfpConnectionManager mHfpConnectionManager;

    @InjectMocks
    MapConnectionManager mMapConnectionManager;

    @InjectMocks
    A2dpConnectionManager mA2dpConnectionManager;

    @InjectMocks
    AvrcpConnectionManager mAvrcpConnectionManager;

    @Mock
    BluetoothManagerCallback mBluetoothCallbackManager;

    @Mock
    ArrayList<DeviceData> mBluetoothFoundDeviceList;

    @Mock
    ConnectionManager mConnectionManager;

    @Mock
    BtProfileQueueHandler mBtProfileQueueHandler;

    @Mock
    PreviousConnectionData mLastDisconnectedHfpData;

    @Mock
    Map<String, Integer> mConnectionRequestMap;

    @Mock
    ArrayList<String> mHfpConnectionMapTriggeredFromDm;

    @Mock
    IConnectionServiceManagerCallbacks mConnectionServiceManagerCallbacks;

    @Mock
    List<String> mAclConnectedList;
    /**
     * Instance of UserDb
     */
    UserDb mUserDb;
    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;
    /**
     * BluetoothDevice instance
     */
    @Mock
    private BluetoothDevice mBluetoothDevice;
    /**
     * Application context instance
     */
    @Mock
    private Context mContext;
    /**
     * Mock instance of {@link DmConnectionManager}
     */
    @Mock
    private DmConnectionManager mDmConnectionManager;

    @Mock
    EventProducer mEventProducer;
    /**
     * ConnectionPolicyManager instance
     */
    private ConnectionPolicyManager mConnectionPolicyManager;

    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Bluetooth adapter to handle the bluetooth of HU.
     */
    @Mock
    private BluetoothAdapter mBluetoothAdapter;
    /**
     * Mock instance of {@link DeviceInformation}
     */
    @Mock
    private DeviceInformation mDeviceInformation;
    /**
     * Mock instance of {@link IDeviceManagerCallbacks}
     */
    private IDeviceManagerCallbacks mDeviceManagerCallbacks;
    /**
     * Mock instance of RemoteCallbackList<IDeviceManagerCallbacks>
     */
    private RemoteCallbackList<IDeviceManagerCallbacks> mCallbacks;
    @Mock
    private DeviceInfotainmentStateManager mDeviceInfotainmentStateManager;
    /**
     * Connection Manager Id for testing
     */
    private int mConnectionManagerId = 9;
    /**
     * Device name for testing
     */
    private final String mDeviceName = "Melco Device";

    /**
     * Device address for testing
     */
    private final String mDeviceAddress = "00:11:22";

    /**
     * Instance of {@link SQLiteDatabase}
     */
    @InjectMocks
    private SQLiteDatabase sqLiteDatabase;
    /**
     * Instance of {@link IDeviceListCallbacks}
     */
    private IDeviceListCallbacks mDeviceListCallbacks;
    /**
     * Instance of DeviceListManager
     */
    @Mock
    private DeviceListManager mDeviceListManager;

    /**
     * Instance of BluetoothProxy
     */
    @InjectMocks
    BluetoothProxy mbluetoothProxy;

    /**
     * Instance of IDeviceConnectionStatus
     */
    @Mock
    IDeviceConnectionStatus mIDeviceConnectionStatus;

    /**
     * Instance of IProfileConnectionStatus
     */
    @Mock
    IProfileConnectionStatus mIProfileConnectionStatus;

    /**
     * Instance of VehicleConfigManager
     */
    @Mock
    VehicleConfigManager mVehicleConfigManager;


    /**
     * @param fieldName: Name of the field
     * @param value:     Value for the field
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to set value to private fields in {@link BluetoothProxy}
     */
    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mbluetoothProxy.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mbluetoothProxy, value);

    }

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        setPrivateField("sLogUtility", mLogUtility);

        Field field = mA2dpConnectionManager.getClass().getDeclaredField("sLogUtility");
        field.setAccessible(true);
        field.set(mA2dpConnectionManager, mLogUtility);
        Field avrcpField = mAvrcpConnectionManager.getClass().getDeclaredField("sLogUtility");
        avrcpField.setAccessible(true);
        avrcpField.set(mAvrcpConnectionManager, mLogUtility);
        Field pbapField = mPbapConnectionManager.getClass().getDeclaredField("sLogUtility");
        pbapField.setAccessible(true);
        pbapField.set(mPbapConnectionManager, mLogUtility);
        Field hfbField = mHfpConnectionManager.getClass().getDeclaredField("sLogUtility");
        hfbField.setAccessible(true);
        hfbField.set(mHfpConnectionManager, mLogUtility);
        Field mapField = mMapConnectionManager.getClass().getDeclaredField("sLogUtility");
        mapField.setAccessible(true);
        mapField.set(mMapConnectionManager, mLogUtility);


/*        Context context, DeviceDataMap pairedDeviceListMap,
                BtProfileQueueHandler btProfileQueueHandler, IDeviceConnectionStatus deviceConnectionStatus,
                IProfileConnectionStatus profileConnectionStatus,
                IConnectionServiceManagerCallbacks connectionServiceManagerCallbacks,
                EventProducer eventProducer)*/

/*        mbluetoothProxy = new BluetoothProxy(mock(Context.class),mock(DeviceDataMap.class),mock(BtProfileQueueHandler.class),
                mock(IDeviceConnectionStatus.class),mock(IProfileConnectionStatus.class),mock(IConnectionServiceManagerCallbacks.class),
                mock(EventProducer.class));*/
    }

    @Test
    public void test_initializeDeviceManager() throws Exception {
        mbluetoothProxy.initializeDeviceManager();
    }

    @Test
    public void test_initializeDeviceManagerElse() throws Exception {
        Field field = mbluetoothProxy.getClass().getDeclaredField("mBluetoothCallbackManager");
        field.setAccessible(true);
        field.set(mbluetoothProxy, new BluetoothManagerCallback());
        mbluetoothProxy.initializeDeviceManager();
    }

    @Test
    public void test_getContainsConnectionRequestKey() throws Exception {
        Map<String, Integer> map = new ConcurrentHashMap<>();
        map.put("44545", 6);
        map.put("deviceIdProfileName", 5);
        Field field = mbluetoothProxy.getClass().getDeclaredField("mConnectionRequestMap");
        field.setAccessible(true);
        field.set(mbluetoothProxy, map);
        mbluetoothProxy.getContainsConnectionRequestKey("deviceIdProfileName");
        //Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    /**
     * @brief Test case to check connection request key from profile and deviceId .
     */
    @Test
    public void test_getContainsConnectionRequestKeyWithProfile() throws Exception {
        mbluetoothProxy.getContainsConnectionRequestKey(DeviceConstants.PROFILE_A2DP, "deviceId");
    }

    @Test
    public void test_removeConnectionRequest() throws Exception {
        // Map<String, Integer> map = new ConcurrentHashMap<>();
        //map.put("deviceIdProfileName",5);
        //Field field = mbluetoothProxy.getClass().getDeclaredField("mConnectionRequestMap");
        // field.setAccessible(true);
        //field.set(mbluetoothProxy, map);
        mbluetoothProxy.removeConnectionRequest("deviceProfileName");
    }

    @Test
    public void test_addBluetoothDevice() throws Exception {
        mbluetoothProxy.addBluetoothDevice("deviceAddress", null);
    }

    @Test
    public void test_getDeviceFromId() throws Exception {
        BluetoothDevice result = mbluetoothProxy.getDeviceFromId("deviceId");
        Assert.assertEquals(null, result);
    }

    @Test
    public void test_removeBluetoothDevice() throws Exception {
        Map<String, BluetoothDevice> map = new HashMap<>();
        map.put("deviceAddress", mock(BluetoothDevice.class));
        Field field = mbluetoothProxy.getClass().getDeclaredField("sBluetoothDeviceListMap");
        field.setAccessible(true);
        field.set(mbluetoothProxy, map);
        boolean result = mbluetoothProxy.removeBluetoothDevice("deviceAddress");
        //Assert.assertEquals(false, result);
    }

    @Test
    public void test_removeAllDevicesConnectedStatusFromProfileMap() throws Exception {
        mbluetoothProxy.removeAllDevicesConnectedStatusFromProfileMap();
    }

    @Test
    public void test_getIsUserRequest() throws Exception {
        when(mBtProfileQueueHandler.getIsUserRequest(anyString())).thenReturn(true);

        boolean result = mbluetoothProxy.getIsUserRequest("deviceIdProfileName");
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_processMapOnStatusChange() throws Exception {
        mbluetoothProxy.processMapOnStatusChange("deviceId", "profileName", true);
    }

    @Test
    public void test_getConnectionProgress() throws Exception {
        when(mBtProfileQueueHandler.getConnectionProgress()).thenReturn(
                "getConnectionProgressResponse");

        String result = mbluetoothProxy.getConnectionProgress();
        Assert.assertEquals("getConnectionProgressResponse", result);
    }

    @Test
    public void test_getDeviceIdProfileNameConcatinated() throws Exception {
        when(mBtProfileQueueHandler.getDeviceIdProfileNameConcatinated(anyString())).thenReturn(
                "getDeviceIdProfileNameConcatinatedResponse");

        String result = mbluetoothProxy.getDeviceIdProfileNameConcatinated(
                "deviceIdProfileNameRequestType");
        Assert.assertEquals("getDeviceIdProfileNameConcatinatedResponse", result);
    }

    @Test
    public void test_concatDeviceIdProfileName() throws Exception {
        when(mBtProfileQueueHandler.concatDeviceIdProfileName(anyString(), anyString(),
                anyBoolean(), anyString(), anyBoolean(), anyBoolean(), anyString())).thenReturn(
                "concatDeviceIdProfileNameResponse");

        String result = mbluetoothProxy.concatDeviceIdProfileName("deviceId", "profileName", true,
                "projectionRequestType", true, true, "lastActiveCapability");
        Assert.assertEquals("concatDeviceIdProfileNameResponse", result);
    }

    @Test
    public void test_isPendingQueueItems() throws Exception {
        when(mBtProfileQueueHandler.isPendingQueueItems()).thenReturn(true);

        boolean result = mbluetoothProxy.isPendingQueueItems();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_isAutoConnection() throws Exception {
        when(mBtProfileQueueHandler.isAutoConnection()).thenReturn(true);

        boolean result = mbluetoothProxy.isAutoConnection();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_setAutoConnection() throws Exception {
        mbluetoothProxy.setAutoConnection(true);
    }

    @Test
    public void test_removeDevicesFromMap() throws Exception {
        mbluetoothProxy.removeDevicesFromMap("deviceId", 0);
    }

    @Test
    public void test_getDeviceId() throws Exception {
        when(mBtProfileQueueHandler.getDeviceId(anyString())).thenReturn("DeviceId");

        String result = mbluetoothProxy.getDeviceId("deviceIdProfileName");
        Assert.assertEquals("DeviceId", result);
    }

    @Test
    public void test_addConnectA2dpToQueue() throws Exception {
        boolean result = mbluetoothProxy.addConnectA2dpToQueue("deviceId", true);
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_addConnectA2dpToQueueIF() throws Exception {
        Field field = mbluetoothProxy.getClass().getDeclaredField("mBtOnStatus");
        field.setAccessible(true);
        field.set(mbluetoothProxy, true);
        boolean result = mbluetoothProxy.addConnectA2dpToQueue("deviceId", true);
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_addConnectAvrcpToQueue() throws Exception {
        boolean result = mbluetoothProxy.addConnectAvrcpToQueue("deviceId", true);
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_addConnectHfpToQueue() throws Exception {
        boolean result = mbluetoothProxy.addConnectHfpToQueue("deviceId", true);
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_addConnectionRequestToQueue() throws Exception {
        mbluetoothProxy.addConnectionRequestToQueue("deviceId", "profileName", 0, true,
                "connectionRequestType", true, true, "lastActiveCapability");
    }

    @Test
    public void test_addConnectMapToQueue() throws Exception {
        boolean result = mbluetoothProxy.addConnectMapToQueue("deviceId", true);
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_addConnectPbapToQueue() throws Exception {
        boolean result = mbluetoothProxy.addConnectPbapToQueue("deviceId", true);
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_addDisconnectA2dpToQueue() throws Exception {
        boolean result = mbluetoothProxy.addDisconnectA2dpToQueue("deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_addDisconnectAvrcpToQueue() throws Exception {
        boolean result = mbluetoothProxy.addDisconnectAvrcpToQueue("deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_addDisconnectHfpToQueue() throws Exception {
        boolean result = mbluetoothProxy.addDisconnectHfpToQueue("deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_addDisconnectPbapToQueue() throws Exception {
        boolean result = mbluetoothProxy.addDisconnectPbapToQueue("deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_checkPbapConnectionRequired() throws Exception {
        when(mConnectionServiceManagerCallbacks.isMultiPhoneSupportEnabled()).thenReturn(true);

        boolean result = mbluetoothProxy.checkPbapConnectionRequired();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_removePendingMessagesFromMap() throws Exception {
        mbluetoothProxy.removePendingMessagesFromMap(null);
    }

    @Test
    public void test_notifyA2dpConnectionCalled() throws Exception {
        HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
        mConnectedDeviceMap.put(mDeviceAddress, mock(BluetoothDevice.class));
        HashMap<String, BluetoothDevice> mConnectedDeviceMapAvrcp = new HashMap<>();
        mConnectedDeviceMap.put("1234", mock(BluetoothDevice.class));
        mA2dpConnectionManager = mock(A2dpConnectionManager.class);
        mAvrcpConnectionManager = mock(AvrcpConnectionManager.class);
        setPrivateField("mA2dpConnectionManager", mA2dpConnectionManager);
        setPrivateField("mAvrcpConnectionManager", mAvrcpConnectionManager);
        when(mA2dpConnectionManager.getA2dpConnectionMap()).thenReturn(mConnectedDeviceMap);
        when(mAvrcpConnectionManager.getAvrcpConnectionMap()).thenReturn(mConnectedDeviceMapAvrcp);

        PreviousConnectionData previousConnectionData = mock(PreviousConnectionData.class);
        setPrivateField("mLastDisconnectedHfpData", previousConnectionData);
        PowerMockito.doNothing().when(previousConnectionData).setA2dpConnected(anyBoolean());
        mbluetoothProxy.notifyA2dpConnectionCalled(mDeviceAddress);
    }

    @Test
    public void test_addDisconnectMapToQueue() throws Exception {
        boolean result = mbluetoothProxy.addDisconnectMapToQueue("deviceId");
        Assert.assertEquals(false, result);
    }
    
    @Test
    public void test_addDeviceToDeviceListMapWithLog() throws Exception {

        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:11:22:33:AA:BB");
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        deviceData.setCpProjectionRequestCalledMaxDevice(true);
        mbluetoothProxy.addDeviceToDeviceListMapWithLog(deviceData);
        deviceData.setCpProjectionRequestCalledMaxDevice(false);
        mbluetoothProxy.addDeviceToDeviceListMapWithLog(deviceData);
    }

    @Test
    public void test_updateProfilesConnectionStatus() throws Exception {
//        when(sPairedDeviceListMap.put(anyString(), any())).thenReturn(new DeviceData("deviceName"
//                , "deviceId", Arrays.<String>asList("String")));
//        when(mPbapConnectionManager.getPbapConnectionMap()).thenReturn(new HashMap<String,
//                BluetoothDevice>() {{
//            put("String", null);
//        }});
//        when(mHfpConnectionManager.getHfpConnectionMap()).thenReturn(new HashMap<String,
//                BluetoothDevice>() {{
//            put("String", null);
//        }});
//        when(mMapConnectionManager.getMapConnectionMap()).thenReturn(new HashMap<String,
//                BluetoothDevice>() {{
//            put("String", null);
//        }});
//        when(mA2dpConnectionManager.getA2dpConnectionMap()).thenReturn(new HashMap<String,
//                BluetoothDevice>() {{
//            put("String", null);
//        }});

        mbluetoothProxy.updateProfilesConnectionStatus(new DeviceData("deviceName", "deviceId",
                Arrays.<String>asList("String")));
    }

    @Test
    public void test_updateProfilesConnectionStatusNull() {
        mbluetoothProxy.updateProfilesConnectionStatus(null);
    }

    @Test
    public void test_updateProfileMapForDevice() throws Exception {
        when(sPairedDeviceListMap.put(anyString(), any())).thenReturn(new DeviceData("deviceName"
                , "deviceId", Arrays.<String>asList("String")));

        mbluetoothProxy.updateProfileMapForDevice(mock(DeviceData.class), 0, 0);
        mbluetoothProxy.updateProfileMapForDevice(null, 0, 0);
    }

    @Test
    public void test_cancelLegacyPairing() throws Exception {
        Intent intent = Mockito.mock(Intent.class);
        mbluetoothProxy.cancelLegacyPairing(intent, mBluetoothDevice);
    }

    @Test
    public void test_checkAndClearPreviousConnectionData() throws Exception {
        int status = DeviceConstants.ConnectionState.CONNECTED;
        mbluetoothProxy.checkAndClearPreviousConnectionData(status);

    }

    @Test
    public void test_checkBtConnectingStatus() throws Exception {
        when(mBtProfileQueueHandler.getDeviceId(anyString())).thenReturn("getDeviceIdResponse");
        when(mBtProfileQueueHandler.getProfileName(anyString())).thenReturn(
                "getProfileNameResponse");
        when(mBtProfileQueueHandler.getConnectionProgress()).thenReturn(
                "getConnectionProgressResponse");

        mbluetoothProxy.checkBtConnectingStatus();
    }

    @Test
    public void test_getBondedDevices() throws Exception {
        Set<BluetoothDevice> result = mbluetoothProxy.getBondedDevices();
//        Assert.assertEquals(new HashSet<BluetoothDevice>(Arrays.asList(null)), result);
    }

    @Test
    public void test_checkDeviceInAndroidFw() throws Exception {
        boolean result = mbluetoothProxy.checkDeviceInAndroidFw("deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_checkIfOobSetDevice_null() throws Exception {
        mbluetoothProxy.checkIfOobSetDevice(null);
    }

    @Test
    public void test_checkIfOobSetDevice() throws Exception {
        setPrivateField("mOobSetDeviceAddress", "00:11:22:33:AA:BB");
        mbluetoothProxy.checkIfOobSetDevice(ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB"));
    }

    @Test
    public void test_clearConnectionProgressValue() throws Exception {
        mbluetoothProxy.clearConnectionProgressValue("deviceId", 0);
    }

    @Test
    public void test_clearLastDisconnectionData() throws Exception {
        mbluetoothProxy.clearLastDisconnectionData();
    }

    @Test
    public void test_getAudioState() throws Exception {

        HashMap<String, BluetoothDevice> sBluetoothDeviceListMap = new HashMap<>();
        sBluetoothDeviceListMap.put("00:02:04", ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB"));
        setPrivateField("sBluetoothDeviceListMap", sBluetoothDeviceListMap);

        int result = mbluetoothProxy.getAudioState("00:02:04");
        Assert.assertEquals(-1, result);
    }

    @Test
    public void test_disconnectAudio() throws Exception {
        boolean result = mbluetoothProxy.disconnectAudio("deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_connectAudio() throws Exception {

        HashMap<String, BluetoothDevice> sBluetoothDeviceListMap = new HashMap<>();
        sBluetoothDeviceListMap.put("00:02:04", ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB"));
        setPrivateField("sBluetoothDeviceListMap", sBluetoothDeviceListMap);

        mbluetoothProxy.connectAudio("00:02:04");
    }

    @Test
    public void test_disablePhoneProfiles() throws Exception {

        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:11:22:33:AA:BB");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.CONNECTED);
        profileMap.put(DeviceConstants.PROFILE_A2DP, DeviceConstants.ConnectionState.CONNECTED);
        deviceData.setProfileMap(profileMap);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        mbluetoothProxy.disablePhoneProfiles("00:11:22:33:AA:BB", true, profileType);
    }


    @Test
    public void test_disablePhoneProfiles_else() throws Exception {
        mbluetoothProxy.disablePhoneProfiles("deviceId", true, DeviceConstants.PROFILE_CAR_PLAY);
    }

    @Test
    public void test_disconnectHfp() throws Exception {
//        mbluetoothProxy.disconnectHfp("deviceId", new DeviceData("deviceName", "deviceId",
//                Arrays.<String>asList("String")));
        mbluetoothProxy.disconnectHfp("deviceId", new DeviceData());
    }

    @Test
    public void test_forceUpdateCapabilitiesOnHfpConnection() throws Exception {
        when(mConnectionManager.isIap2Supported(any())).thenReturn(true);

        mbluetoothProxy.forceUpdateCapabilitiesOnHfpConnection(0, 0, new DeviceData("deviceName",
                "deviceId", Arrays.<String>asList("String")));

        DeviceData deviceData = new DeviceData("mobile", "21223", null);
        setPrivateField("mConnectionManager", mConnectionManager);
        mbluetoothProxy.forceUpdateCapabilitiesOnHfpConnection(0, 2, deviceData);
        HashMap<String, BluetoothDevice> sBluetoothDeviceListMap = new HashMap<>();
        sBluetoothDeviceListMap.put("21223", mBluetoothDevice);
        setPrivateField("sBluetoothDeviceListMap", sBluetoothDeviceListMap);
        mbluetoothProxy.forceUpdateCapabilitiesOnHfpConnection(0, 2, deviceData);

        when(mConnectionManager.isIap2Supported(any())).thenReturn(false);
        mbluetoothProxy.forceUpdateCapabilitiesOnHfpConnection(0, 2, deviceData);

        setPrivateField("mConnectionManager", null);
        mbluetoothProxy.forceUpdateCapabilitiesOnHfpConnection(0, 2, deviceData);

    }

    @Test
    public void test_getBluetoothAddress() throws Exception {
        when(mbluetoothProxy.getBluetoothAddress(mDeviceInformation)).thenReturn("btAddress");
        String result = mbluetoothProxy.getBluetoothAddress(mDeviceInformation);
        Assert.assertEquals("btAddress", result);
    }

    @Test
    public void test_getBluetoothAddressNull() throws Exception {
        mbluetoothProxy.getBluetoothAddress(null);
    }

    @Test
    public void test_getBluetoothDeviceFromId() throws Exception {
        BluetoothDevice result = mbluetoothProxy.getBluetoothDeviceFromId("deviceId");
        Assert.assertEquals(null, result);
    }

    @Test
    public void test_getBtMacAddress() throws Exception {
        mbluetoothProxy.getBtMacAddress();
    }

    @Test
    public void test_getBtOnStatus() throws Exception {
        boolean result = mbluetoothProxy.getBtOnStatus();
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_isBtOnInFw() throws Exception {

        setPrivateField("mBluetoothAdapter", mBluetoothAdapter);
        when(mBluetoothAdapter.isEnabled()).thenReturn(true);
        when(mBluetoothAdapter.getState()).thenReturn(BluetoothAdapter.STATE_ON);
        boolean result = mbluetoothProxy.isBtOnInFw();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_isBtOnInFwNull() throws Exception {

        setPrivateField("mBluetoothAdapter", null);
        when(mBluetoothAdapter.isEnabled()).thenReturn(true);
        when(mBluetoothAdapter.getState()).thenReturn(BluetoothAdapter.STATE_ON);
        boolean result = mbluetoothProxy.isBtOnInFw();
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_getConnectedDeviceDetails() throws Exception {
        DeviceData deviceData = new DeviceData();
        HfpConnectionManager hfpConnectionManager = mock(HfpConnectionManager.class);
        setPrivateField("mHfpConnectionManager", hfpConnectionManager);
        when(hfpConnectionManager.getConnectedDeviceDetails(anyString())).thenReturn(deviceData);

        DeviceData result = mbluetoothProxy.getConnectedDeviceDetails("deviceId");
//        Assert.assertEquals(deviceData, result);
    }

    @Test
    public void test_getDeviceInfoFromDb() throws Exception {
        when(sPairedDeviceListMap.put(anyString(), any())).thenReturn(new DeviceData());
        when(mConnectionServiceManagerCallbacks.getAllDeviceSettings()).thenReturn(new ArrayList<DeviceData>(Arrays.asList(new DeviceData())));
        when(mConnectionServiceManagerCallbacks.getGlobalDndStatusForDevice()).thenReturn(true);

        mbluetoothProxy.getDeviceInfoFromDb();
    }

    @Test
    public void test_getHeadUnitDeviceName() throws Exception {
        String result = mbluetoothProxy.getHeadUnitDeviceName();
        Assert.assertEquals("DefaultBluetoothDeviceName", result);
    }

    @Test
    public void test_getHeadUnitDeviceNameElse() throws Exception {
        setPrivateField("mBluetoothAdapter", null);
        setPrivateField("mHeadUnitName", "");
        when(mBluetoothAdapter.isEnabled()).thenReturn(true);
        //when(mBluetoothAdapter.getState()).thenReturn( BluetoothAdapter.STATE_ON);
        String result = mbluetoothProxy.getHeadUnitDeviceName();
        Assert.assertEquals("", result);
    }

    @Test
    public void test_getSupportingProfiles() throws Exception {
        when(sPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData());

        List<Integer> result = mbluetoothProxy.getSupportingProfiles(mock(BluetoothDevice.class));
//        Assert.assertEquals(Arrays.<Integer>asList(Integer.valueOf(0)), result);
    }

    @Test
    public void test_getHfpConnectionStatus() throws Exception {
        when(sPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData());

        int result = mbluetoothProxy.getHfpConnectionStatus("deviceId");
        Assert.assertEquals(0, result);
    }

    @Test
    public void test_getIAvrcpController() throws Exception {
        IAvrcpController result = mbluetoothProxy.getIAvrcpController();
    }

    @Test
    public void test_getOwnPhoneNumber() throws Exception {
        String result = mbluetoothProxy.getOwnPhoneNumber(null);
        Assert.assertEquals("", result);
    }

    //    @Test
//    public void test_getOwnPhoneNumberNotNull() throws Exception {
////        when(mBluetoothProxy.getConnectedDeviceDetails(anyString())).thenReturn(mock(DeviceData.class));
//        Field field = getClass().getDeclaredField("getConnectedDeviceDetails");
//        field.setAccessible(true);
//        field.set(mbluetoothProxy,"deviceId");
//        String result = mbluetoothProxy.getOwnPhoneNumber("deviceId");
//        Assert.assertEquals("deviceId", result);
//    }
    @Test
    public void test_getOwnPhoneNumberTrue() throws Exception {
        DeviceData deviceData = new DeviceData();
        HfpConnectionManager hfpConnectionManager = mock(HfpConnectionManager.class);
        setPrivateField("mHfpConnectionManager", hfpConnectionManager);
        when(hfpConnectionManager.getConnectedDeviceDetails(anyString())).thenReturn(deviceData);
        String result = mbluetoothProxy.getOwnPhoneNumber("deviceId");
//        when(mBluetoothProxy.getConnectedDeviceDetails(anyString())).thenReturn(notNull());
        Assert.assertNotEquals(null, result);
    }

    @Test
    public void test_isAnyHfpConnected() throws Exception {
        boolean result = mbluetoothProxy.isAnyHfpConnected();
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_isAnyOtherProfileConnectedForDevice() throws Exception {
        boolean result = mbluetoothProxy.isAnyOtherProfileConnectedForDevice("deviceId", 0);
        boolean result2 = mbluetoothProxy.isAnyOtherProfileConnectedForDevice("deviceId", 7);
        boolean result3 = mbluetoothProxy.isAnyOtherProfileConnectedForDevice("deviceId", 91);
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_isDeviceProfileConnected() throws Exception {
        mPbapConnectionManager = mock(PbapConnectionManager.class);
        setPrivateField("mPbapConnectionManager", mPbapConnectionManager);
        when(mPbapConnectionManager.getPbapConnectionMap()).thenReturn(new HashMap<String,
                BluetoothDevice>() {{
            put("deviceId", null);
        }});
        mHfpConnectionManager = mock(HfpConnectionManager.class);
        setPrivateField("mHfpConnectionManager", mHfpConnectionManager);
        when(mHfpConnectionManager.getHfpConnectionMap()).thenReturn(new HashMap<String,
                BluetoothDevice>() {{
            put("deviceId", null);
        }});
        mMapConnectionManager = mock(MapConnectionManager.class);
        setPrivateField("mMapConnectionManager", mMapConnectionManager);
        when(mMapConnectionManager.getMapConnectionMap()).thenReturn(new HashMap<String,
                BluetoothDevice>() {{
            put("deviceId", null);
        }});
        mA2dpConnectionManager = mock(A2dpConnectionManager.class);
        setPrivateField("mA2dpConnectionManager", mA2dpConnectionManager);
        when(mA2dpConnectionManager.getA2dpConnectionMap()).thenReturn(new HashMap<String,
                BluetoothDevice>() {{
            put("deviceId", null);
        }});
        mAvrcpConnectionManager = mock(AvrcpConnectionManager.class);
        setPrivateField("mAvrcpConnectionManager", mAvrcpConnectionManager);
        when(mAvrcpConnectionManager.getAvrcpConnectionMap()).thenReturn(new HashMap<String,
                BluetoothDevice>() {{
            put("deviceId", null);
        }});

        boolean result1 = mbluetoothProxy.isDeviceProfileConnected("deviceId", DeviceConstants.PROFILE_HFP);
        boolean result2 = mbluetoothProxy.isDeviceProfileConnected("deviceId", DeviceConstants.PROFILE_A2DP);
        boolean result3 = mbluetoothProxy.isDeviceProfileConnected("deviceId", DeviceConstants.PROFILE_AVRCP);
        boolean result4 = mbluetoothProxy.isDeviceProfileConnected("deviceId", DeviceConstants.PROFILE_PBAP);
        boolean result5 = mbluetoothProxy.isDeviceProfileConnected("deviceId", DeviceConstants.PROFILE_MAP);
        boolean result6 = mbluetoothProxy.isDeviceProfileConnected("deviceId", DeviceConstants.INVALID_CONNECTION_TYPE);
        Assert.assertEquals(true, result1);

    }

    @Test
    public void test_isDeviceHfpPreviouslyConnected() throws Exception {

        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:11:22:33:AA:BB");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.CONNECTED);
        deviceData.setProfileMap(profileMap);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        boolean result = mbluetoothProxy.isDeviceHfpPreviouslyConnected("00:11:22:33:AA:BB");
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_isMaximumBtsaConnected() throws Exception {
        boolean result = mbluetoothProxy.isMaximumBtsaConnected();
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_isMaximumDeviceConnectedExcludedDeviceId() throws Exception {
        when(mConnectionServiceManagerCallbacks.isMultiPhoneSupportEnabled()).thenReturn(true);
        boolean result = mbluetoothProxy.isMaximumDeviceConnectedExcludedDeviceId(0, "deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_isMaximumDeviceConnectedExcludedDeviceIdA2DP() throws Exception {
        when(mConnectionServiceManagerCallbacks.isMultiPhoneSupportEnabled()).thenReturn(true);
        boolean result = mbluetoothProxy.isMaximumDeviceConnectedExcludedDeviceId(8, "deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_isMaximumDeviceConnectedExcludedDeviceIdDefault() throws Exception {
        when(mConnectionServiceManagerCallbacks.isMultiPhoneSupportEnabled()).thenReturn(true);
        boolean result = mbluetoothProxy.isMaximumDeviceConnectedExcludedDeviceId(97, "deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_isMaximumHfpConnected() throws Exception {
        when(mConnectionServiceManagerCallbacks.isMultiPhoneSupportEnabled()).thenReturn(true);

        boolean result = mbluetoothProxy.isMaximumHfpConnected();
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_updateHfpProfilesCurrentStatus() throws Exception {
        mbluetoothProxy.updateHfpProfilesCurrentStatus();
    }

    @Test
    public void test_updatePbapProfilesCurrentStatus() throws Exception {
        mbluetoothProxy.updatePbapProfilesCurrentStatus();
    }

    @Test
    public void test_updateA2dpProfilesCurrentStatus() throws Exception {
        mbluetoothProxy.updateA2dpProfilesCurrentStatus();
    }

    @Test
    public void test_updateAvrcpProfilesCurrentStatus() throws Exception {
        mbluetoothProxy.updateAvrcpProfilesCurrentStatus();
    }

    @Test
    public void test_UpdatePairingConnectionStatus() throws Exception {
        when(mBtProfileQueueHandler.concatDeviceIdProfileName(anyString(), anyString(),
                anyBoolean(), anyString(), anyBoolean(), anyBoolean(), anyString())).thenReturn(
                "concatDeviceIdProfileNameResponse");

        mbluetoothProxy.updatePairingConnectionStatus("deviceAddress");
    }

    @Test
    public void test_performDisconnectDevice() throws Exception {
        mbluetoothProxy.performDisconnectDevice("deviceId", 0);
    }

    @Test
    public void test_performDisconnectDevicePBAP() throws Exception {
        mbluetoothProxy.performDisconnectDevice("deviceId", 1);
    }

    @Test
    public void test_performDisconnectDeviceA2DP() throws Exception {
        mbluetoothProxy.performDisconnectDevice("deviceId", 7);
    }

    @Test
    public void test_performDisconnectDeviceDefault() throws Exception {
        mbluetoothProxy.performDisconnectDevice("deviceId", 97);
    }

    @Test
    public void test_isOtherHfpConnected() throws Exception {
        boolean result = mbluetoothProxy.isOtherHfpConnected("deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_performRequestPbapConnectionChange() throws Exception {
        mbluetoothProxy.performRequestPbapConnectionChange("deviceId", true);
        mbluetoothProxy.performRequestPbapConnectionChange("deviceId", false);
        mbluetoothProxy.performRequestPbapConnectionChange(null, false);
    }

    @Test
    public void test_processProfileTypeA2dp() throws Exception {
        when(sPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(null,
                null, Arrays.<String>asList("String")));
        when(mBtProfileQueueHandler.concatDeviceIdProfileName(anyString(), anyString(),
                anyBoolean(), anyString(), anyBoolean(), anyBoolean(), anyString())).thenReturn(
                "concatDeviceIdProfileNameResponse");

        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:11:22:33:AA:BB");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_A2DP, DeviceConstants.ConnectionState.CONNECTING);
        deviceData.setProfileMap(profileMap);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        BluetoothDevice bluetoothDevice = ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB");

        when(mBtProfileQueueHandler
                .concatDeviceIdProfileName(bluetoothDevice.getAddress(), DeviceServiceConstants.PROFILE_TYPE_A2DP,
                        false,
                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false, false,
                        DeviceServiceConstants.STRING_EMPTY)).thenReturn("Test");

        mbluetoothProxy.processProfileTypeA2dp( DeviceConstants.ConnectionState.CONNECTED
                , bluetoothDevice, false);

        profileMap.clear();
        profileMap.put(DeviceConstants.PROFILE_A2DP, DeviceConstants.ConnectionState.DISCONNECTING);
        deviceData.setProfileMap(profileMap);

        mbluetoothProxy.processProfileTypeA2dp( DeviceConstants.ConnectionState.DISCONNECTED
                , bluetoothDevice, false);

    }

    @Test
    public void test_processProfileTypeAvrcp() throws Exception {
        when(sPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(null,
                null, Arrays.<String>asList("String")));

        mbluetoothProxy.processProfileTypeAvrcp(0, null);
    }

    @Test
    public void test_processProfileTypeAvrcp_nonNullCase() throws Exception {

        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:11:22:33:AA:BB");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_AVRCP, DeviceConstants.ConnectionState.CONNECTING);
        deviceData.setProfileMap(profileMap);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        BluetoothDevice bluetoothDevice = ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB");

        mbluetoothProxy.processProfileTypeAvrcp(DeviceConstants.ConnectionState.CONNECTED, bluetoothDevice);
        mbluetoothProxy.processProfileTypeAvrcp(DeviceConstants.ConnectionState.DISCONNECTED, bluetoothDevice);
    }

    @Test
    public void test_processProfileTypeHfp() throws Exception {

        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:11:22:33:AA:BB");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.CONNECTING);
        deviceData.setProfileMap(profileMap);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        BluetoothDevice bluetoothDevice = ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB");


        when(mBtProfileQueueHandler.concatDeviceIdProfileName(anyString(), anyString(),
                anyBoolean(), anyString(), anyBoolean(), anyBoolean(), anyString())).thenReturn(
                "concatDeviceIdProfileNameResponse");
        when(mConnectionServiceManagerCallbacks.isMultiPhoneSupportEnabled()).thenReturn(true);

        mbluetoothProxy.processProfileTypeHfp(DeviceConstants.ConnectionState.CONNECTED, bluetoothDevice, false);
        mbluetoothProxy.processProfileTypeHfp(DeviceConstants.ConnectionState.DISCONNECTED, bluetoothDevice, false);
    }

    @Test
    public void test_processProfileTypeHfp_nonNull() throws Exception {
        when(mBtProfileQueueHandler.concatDeviceIdProfileName(anyString(), anyString(),
                anyBoolean(), anyString(), anyBoolean(), anyBoolean(), anyString())).thenReturn(
                "concatDeviceIdProfileNameResponse");
        when(mConnectionServiceManagerCallbacks.isMultiPhoneSupportEnabled()).thenReturn(true);

        mbluetoothProxy.processProfileTypeHfp(0, null, false);
    }

    /**
     * @brief Test case for processProfileTypeMap
     */
    @Test
    public void test_processProfileTypeMap() {
        mbluetoothProxy.processProfileTypeMap(0, mBluetoothDevice);
    }

    /**
     * @brief Test case for processProfileTypeMap with parameter device null
     */
    @Test
    public void test_processProfileTypeMap_deviceNull() throws Exception {
        when(sPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(null,
                null, Arrays.<String>asList("String")));

        mbluetoothProxy.processProfileTypeMap(0, null);
    }

    /**
     * @brief Test case for processProfileTypeMap with parameter device null
     */
    @Test
    public void test_processProfileTypeMap_deviceNotNull() throws Exception {
        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:11:22:33:AA:BB");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_MAP, DeviceConstants.ConnectionState.CONNECTING);
        deviceData.setProfileMap(profileMap);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        BluetoothDevice bluetoothDevice = ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB");

        mbluetoothProxy.processProfileTypeMap(DeviceConstants.ConnectionState.CONNECTED, bluetoothDevice);
        mbluetoothProxy.processProfileTypeMap(DeviceConstants.ConnectionState.DISCONNECTED, bluetoothDevice);
    }

    /**
     * @brief Test case for processProfileTypePbap
     */
    @Test
    public void test_processProfileTypePbap() throws Exception {
        mbluetoothProxy.processProfileTypePbap(0, mBluetoothDevice);
    }

    /**
     * @brief Test case for processProfileTypePbap with parameter device null
     */
    @Test
    public void test_processProfileTypePbap_deviceNull() throws Exception {
        when(sPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(null,
                null, Arrays.<String>asList("String")));

        mbluetoothProxy.processProfileTypePbap(0, null);
    }

    /**
     * @brief Test case for processProfileTypePbap with parameter device null
     */
    @Test
    public void test_processProfileTypePbap_deviceNotNull() throws Exception {
        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:11:22:33:AA:BB");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_PBAP, DeviceConstants.ConnectionState.CONNECTING);
        deviceData.setProfileMap(profileMap);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        BluetoothDevice bluetoothDevice = ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB");


        mbluetoothProxy.processProfileTypePbap(DeviceConstants.ConnectionState.CONNECTED, bluetoothDevice);
        mbluetoothProxy.processProfileTypePbap(DeviceConstants.ConnectionState.DISCONNECTED, bluetoothDevice);
    }

    @Test
    public void test_removeBtSupportingProfiles() throws Exception {

        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:02:04");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_PBAP, DeviceConstants.ConnectionState.CONNECTED);
        deviceData.setProfileMap(profileMap);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

     /*   when(sPairedDeviceListMap.put(anyString(), any())).thenReturn(new DeviceData("deviceName"
                , "deviceId", Arrays.<String>asList("String")));
        when(sPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(
                "deviceName", "deviceId", Arrays.<String>asList("String")));*/

        mbluetoothProxy.removeBtSupportingProfiles("00:02:04");
        mbluetoothProxy.removeBtSupportingProfiles(null);
    }

    @Test
    public void test_setPhonebookAccessPermission() throws Exception {
        boolean result = mbluetoothProxy.setPhonebookAccessPermission(null);
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_removeConnectionStatusFromAllProfiles() throws Exception {
        mbluetoothProxy.removeConnectionStatusFromAllProfiles(ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB"));
    }

    @Test
    public void test_removeConnectionStatusFromAllProfiles_nullCases() throws Exception {
        setPrivateField("mHfpConnectionManager", null);
        setPrivateField("mPbapConnectionManager", null);
        setPrivateField("mMapConnectionManager", null);
        setPrivateField("mA2dpConnectionManager", null);
        setPrivateField("mAvrcpConnectionManager", null);
        mbluetoothProxy.removeConnectionStatusFromAllProfiles(ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB"));
        setPrivateField("mHfpConnectionManager", mHfpConnectionManager);
        setPrivateField("mPbapConnectionManager", mPbapConnectionManager);
        setPrivateField("mMapConnectionManager", mMapConnectionManager);
        setPrivateField("mA2dpConnectionManager", mA2dpConnectionManager);
        setPrivateField("mAvrcpConnectionManager", mAvrcpConnectionManager);
    }

    @Test
    public void test_replaceA2dpConnectedDevice() throws Exception {
        mbluetoothProxy.replaceA2dpConnectedDevice("deviceIdToDisconnect", "deviceIdToConnect");
    }

    @Test
    public void test_setBluetoothOobInfo() throws Exception {
        when(mBluetoothCallbackManager.getIBluetooth()).thenReturn(null);

        boolean result = mbluetoothProxy.setBluetoothOobInfo("name", "mac", "linkKey", 0);
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_initializeLastDisconnectedHfpData() throws Exception {
        mbluetoothProxy.initializeLastDisconnectedHfpData();
    }

    @Test
    public void test_setLastDisconnectedHfpData() throws Exception {
        mbluetoothProxy.setLastDisconnectedHfpData(0, 0, "deviceId");
    }

    @Test
    public void test_stopAutoConnectionAfterValidation() throws Exception {
        when(mBtProfileQueueHandler.isAutoConnection()).thenReturn(true);

        mbluetoothProxy.stopAutoConnectionAfterValidation();
    }

    @Test
    public void test_stopAutoConnection() throws Exception {
        mbluetoothProxy.stopAutoConnection();
    }

    @Test
    public void test_stopAutoConnectionFromHmi() throws Exception {
        when(mBtProfileQueueHandler.isAutoConnection()).thenReturn(true);

        mbluetoothProxy.stopAutoConnectionFromHmi();
    }

    @Test
    public void test_createBond() throws Exception {
        boolean result = mbluetoothProxy.createBond("deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_createBond_withDevice() throws Exception {
        HashMap<String, BluetoothDevice> mFoundBluetoothDeviceListMap = new HashMap<>();
        mFoundBluetoothDeviceListMap.put("00:02:04", ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB"));
        setPrivateField("mFoundBluetoothDeviceListMap", mFoundBluetoothDeviceListMap);
        mbluetoothProxy.createBond("00:02:04");
    }

    @Test
    public void test_startAuthenticationWaitTimer() throws Exception {
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        mbluetoothProxy.startAuthenticationWaitTimer(deviceData);
    }

    @Test
    public void test_cancelAuthenticationWaitTimer() throws Exception {
        mbluetoothProxy.cancelAuthenticationWaitTimer();
    }

    @Test
    public void test_setDiscoveryMode() throws Exception {
        boolean result = mbluetoothProxy.setDiscoveryMode(true);
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_setDiscoveryMode_withMockHandler() throws Exception {
        setPrivateField("mDiscoveryModeTimeHandler", mock(Handler.class));
        mbluetoothProxy.setDiscoveryMode(true);
    }

    @Test
    public void test_forceDisconnectProfile() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:02:04");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.CONNECTED);
        profileMap.put(DeviceConstants.PROFILE_PBAP, DeviceConstants.ConnectionState.CONNECTED);
        profileMap.put(DeviceConstants.PROFILE_MAP, DeviceConstants.ConnectionState.CONNECTED);
        profileMap.put(DeviceConstants.PROFILE_A2DP, DeviceConstants.ConnectionState.CONNECTED);
        profileMap.put(DeviceConstants.PROFILE_AVRCP, DeviceConstants.ConnectionState.CONNECTED);
        profileMap.put(DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.ConnectionState.CONNECTED);
        deviceData.setProfileMap(profileMap);

        HashMap<String, BluetoothDevice> sBluetoothDeviceListMap = new HashMap<>();
        sBluetoothDeviceListMap.put("00:02:04", ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB"));
        setPrivateField("sBluetoothDeviceListMap", sBluetoothDeviceListMap);

        when(mConnectionServiceManagerCallbacks.getDeviceData(anyString())).thenReturn(deviceData);
        mbluetoothProxy.forceDisconnectProfile("00:02:04", "HFP");
        mbluetoothProxy.forceDisconnectProfile("00:02:04", "PBAP");
        mbluetoothProxy.forceDisconnectProfile("00:02:04", "MAP");
        mbluetoothProxy.forceDisconnectProfile("00:02:04", "A2DP");
        mbluetoothProxy.forceDisconnectProfile("00:02:04", "AVRCP");
        mbluetoothProxy.forceDisconnectProfile("00:02:04", "CAR_PLAY");
    }

    @Test
    public void test_cancelTimer() throws Exception {
        mBluetoothDevice = mock(BluetoothDevice.class);
        when(mBluetoothDevice.getAddress()).thenReturn("1");
        setPrivateField("mCurrentBondingDevice", "1");
        mbluetoothProxy.cancelTimer(mBluetoothDevice);
        setPrivateField("mBondingStartedTimer", mock(Timer.class));
        mbluetoothProxy.cancelTimer(mBluetoothDevice);
    }

    @Test
    public void test_cancelTimer_withTwoParameter() throws Exception {
        when(mBtProfileQueueHandler.getDeviceId(anyString())).thenReturn("getDeviceIdResponse");
        when(mBtProfileQueueHandler.getProfileName(anyString())).thenReturn(
                "getProfileNameResponse");
        when(mBtProfileQueueHandler.getConnectionProgress()).thenReturn(
                "getConnectionProgressResponse");
        DeviceData deviceData = mock(DeviceData.class);
        when(deviceData.getDeviceId()).thenReturn("5465");

        mbluetoothProxy.cancelTimer(deviceData, 0);
    }

    @Test
    public void test_checkAndUpdatePbapStatus() throws Exception {
        mbluetoothProxy.checkAndUpdatePbapStatus("address", true);
    }

    @Test
    public void test_handlePbapConnect() throws Exception {
        when(sPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(null,
                null, Arrays.<String>asList("String")));
        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:02:04");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_PBAP, DeviceConstants.ConnectionState.CONNECTED);
        deviceData.setProfileMap(profileMap);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        setPrivateField("mDownloadData", true);
        mbluetoothProxy.handlePbapConnect("00:02:04", true);
        mbluetoothProxy.handlePbapConnect("00:02:05", true);
    }

    @Test
    public void test_isBtProfilesSupported() throws Exception {
        boolean result =
                mbluetoothProxy.isBtProfilesSupported(Arrays.<Integer>asList(DeviceConstants.PROFILE_MAP));
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_isBtProfilesSupportedElse() throws Exception {
        mbluetoothProxy.isBtProfilesSupported(null);
    }

    @Test
    public void test_clearConnectionProgress() throws Exception {
        mbluetoothProxy.clearConnectionProgress();
    }

    @Test
    public void test_getLostPopupConnectionProgress() throws Exception {
        when(mBtProfileQueueHandler.getLostPopupConnectionProgress()).thenReturn(
                "getLostPopupConnectionProgressResponse");

        String result = mbluetoothProxy.getLostPopupConnectionProgress();
        Assert.assertEquals("getLostPopupConnectionProgressResponse", result);
    }

    @Test
    public void test_updateConnectionProgress() throws Exception {
        mbluetoothProxy.updateConnectionProgress("deviceIdToRemove", "btAddress");
    }

    @Test
    public void test_handleAclStateChange() throws Exception {
        mbluetoothProxy.handleAclStateChange("action", "address");
    }

    @Test
    public void test_isAclListContainsDeviceId() throws Exception {
        boolean result = mbluetoothProxy.isAclListContainsDeviceId("deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_removeDeviceFromHfpMap() throws Exception {
        mbluetoothProxy.removeDeviceFromHfpMap("address");
    }


    @Test
    public void test_isDevicePresentInHfpConnectedMap() throws Exception {
        boolean result = mbluetoothProxy.isDevicePresentInHfpConnectedMap("deviceId");
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_handleTbmCallStatusChanged() throws Exception {
        when(sPairedDeviceListMap.values()).thenReturn(Arrays.<DeviceData>asList(new DeviceData(
                "deviceName", "deviceId", Arrays.<String>asList("String"))));
        when(mConnectionServiceManagerCallbacks.getMarketType()).thenReturn(0);
        when(mConnectionServiceManagerCallbacks.getConnectedDeviceList(anyInt())).thenReturn(Arrays.<DeviceData>asList(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String"))));


        for (int i = 0; i < 8; i++) {
            try {
                mbluetoothProxy.handleTbmCallStatusChanged(0, i);
            } catch (Exception ex) {

            }
        }

    }

    @Test
    public void test_clearLastActiveProjectionDetails() throws Exception {
        mbluetoothProxy.clearLastActiveProjectionDetails();
    }

    @Test
    public void test_cancelBond() throws Exception {
        mbluetoothProxy.cancelBond("currentBondingDevice");
    }

    /**
     * @brief Test case for ProjectionAutoConnectionForSameDevice
     */
    @Test
    public void test_isProjectionAutoConnectionForSameDevice() {
        String deviceId = "00:12:46:55";
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        mbluetoothProxy.isProjectionAutoConnectionForSameDevice(deviceId, profileType);
    }

    /**
     * @brief Test case for Phonebook downloading
     */
    @Test
    public void test_isPbapDownloading() {
        mbluetoothProxy.isPbapDownloading();
    }

    /**
     * @brief Test case for fetchUuidsWithSdp
     */
    @Test
    public void test_fetchUuidsWithSdp() {
        mbluetoothProxy.fetchUuidsWithSdp(mBluetoothDevice);
    }


    /**
     * @brief Test case for fetchUuidsWithSdp with parameter null
     */
    @Test
    public void test_fetchUuidsWithSdp_parameterNull() {
        mbluetoothProxy.fetchUuidsWithSdp(null);
    }

    /**
     * @brief Test case for checkPbapConnectionValidity
     */
    @Test
    public void test_checkPbapConnectionValidity() {
        Boolean result = mbluetoothProxy.checkPbapConnectionValidity("deviceId",
                DeviceServiceConstants.MARKET_TYPE_EMEA,
                true);
        //  Assert.assertEquals(false,result);
    }

    /**
     * @brief Test case for checkPbapConnectionValidity with device Id null
     */
    @Test
    public void test_checkPbapConnectionValidity_deviceIdNull() {
        Boolean result = mbluetoothProxy.checkPbapConnectionValidity(null, 945,
                true);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for getBluetoothFoundDeviceList
     */
    @Test
    public void test_getBluetoothFoundDeviceList() {
        ArrayList<DeviceData> result = mbluetoothProxy.getBluetoothFoundDeviceList();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case for setConnectionManager
     */
    @Test
    public void test_setConnectionManager() {
        mbluetoothProxy.setConnectionManager(mConnectionManager);
    }

    /**
     * @brief Test case for isCtsOnTop
     */
    @Test
    public void test_isCtsOnTop() throws NoSuchFieldException, IllegalAccessException {
        ActivityManager activityManager = Mockito.mock(ActivityManager.class);
        when(mContext.getSystemService(Context.ACTIVITY_SERVICE)).thenReturn(activityManager);
        Boolean result = mbluetoothProxy.isCtsOnTop(mContext);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for isCtsOnTop
     */
    @Test
    public void test_isCtsOnTop_withtaskInfo() throws NoSuchFieldException, IllegalAccessException {
        ActivityManager activityManager = Mockito.mock(ActivityManager.class);
        when(mContext.getSystemService(Context.ACTIVITY_SERVICE)).thenReturn(activityManager);
        List<ActivityManager.RunningTaskInfo> taskInfos = new ArrayList<>();
        ActivityManager.RunningTaskInfo runningTaskInfo = new ActivityManager.RunningTaskInfo();
        runningTaskInfo.topActivity = mock(ComponentName.class);
        when(runningTaskInfo.topActivity.getClassName()).thenReturn("com.android.cts.verifier.bluetooth.SecureServerActivity");
        ActivityManager.RunningTaskInfo runningTaskInfo2 = new ActivityManager.RunningTaskInfo();
        runningTaskInfo2.topActivity = mock(ComponentName.class);
        when(runningTaskInfo2.topActivity.getClassName()).thenReturn("com.android.cts.verifier.bluetooth.SecureClientActivityy");
        taskInfos.add(runningTaskInfo);
        taskInfos.add(runningTaskInfo2);
        when(activityManager.getRunningTasks(DeviceConstants.CONST_MAX_RUNNING_TASK)).thenReturn(taskInfos);
        mbluetoothProxy.isCtsOnTop(mContext);
    }

    /**
     * @brief Test case for checkAndConnectHfpAfterPairing
     */
    @Test
    public void test_checkAndConnectHfpAfterPairing() {
        mbluetoothProxy.checkAndConnectHfpAfterPairing("deviceId");
    }

    /**
     * @brief Test case for checkAndConnectHfpAfterPairing
     */
    @Test
    public void test_checkAndConnectHfpAfterPairing_withDeviceData() throws NoSuchFieldException, IllegalAccessException {
        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:02:04");
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(DeviceConstants.PROFILE_HFP);
        deviceData.setSupportingProfiles(supportingProfiles);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        setPrivateField("mCurrentBondingDevice", "00:02:04");
        mbluetoothProxy.checkAndConnectHfpAfterPairing("00:02:04");
    }

    /**
     * @brief Test case for removeDeviceStatusEntry
     */
    @Test
    public void test_removeDeviceStatusEntry() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mHfpConnectionManager", mock(HfpConnectionManager.class));
        mbluetoothProxy.removeDeviceStatusEntry("deviceId");
    }

    /**
     * @brief Test case for getPairingProgressStatus
     */
    @Test
    public void test_getPairingProgressStatus() {
        Boolean result = mbluetoothProxy.getPairingProgressStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for setPairingProgressStatus
     */
    @Test
    public void test_setPairingProgressStatus() {
        mbluetoothProxy.setPairingProgressStatus(true);
    }

    /**
     * @brief Test case for getECallStatus
     */
    @Test
    public void getECallStatus() {
        int result = mbluetoothProxy.getECallStatus();
        Assert.assertNotNull(result);
    }


    /**
     * @brief Test case to handle isMaximumBtsaConnectedExcludedDeviceId
     * .
     */
    @Test
    public void test_isMaximumBtsaConnectedExcludedDeviceId() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("isMaximumBtsaConnectedExcludedDeviceId", String.class);
        method.setAccessible(true);
        method.invoke(mbluetoothProxy, "deviceid");

    }

    /**
     * @brief Test case to handle addDeviceFromHfpMap
     * .
     */
    @Test
    public void test_addDeviceFromHfpMap() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("addDeviceFromHfpMap", String.class);
        method.setAccessible(true);
        method.invoke(mbluetoothProxy, "Adreess");

    }

    /**
     * @brief Test case to handle updateHfpProfileEnableStatusTrue
     * .
     */
    @Test
    public void test_updateHfpProfileEnableStatusTrue() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("updateHfpProfileEnableStatusTrue");
        method.setAccessible(true);

        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(mDeviceAddress);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, false);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        method.invoke(mbluetoothProxy);

    }

    /**
     * @brief Test case to handle updateHfpProfileEnableStatusTrue
     * .
     */
    @Test
    public void test_disconnectProjectionTbmFailed() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("disconnectProjectionTbmFailed");
        method.setAccessible(true);
        setPrivateField("mConnectionManager", mConnectionManager);

        List<DeviceInformation> list = new ArrayList<>();
        list.add(mDeviceInformation);
        Mockito.when(mConnectionManager.getActiveProjectionList()).thenReturn(list);
        Mockito.when(mConnectionManager.getActiveProjectionProfile()).thenReturn(DeviceConstants.PROFILE_HFP);
        Mockito.when(mConnectionManager.getActiveProjectionDeviceId()).thenReturn(mDeviceAddress);

        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(mDeviceAddress);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_ANDROID_AUTO, false);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        method.invoke(mbluetoothProxy);

    }

    /**
     * @brief Test case to handle disconnectAllConnectedDevices
     * .
     */
    @Test
    public void test_disconnectAllConnectedDevices() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("disconnectAllConnectedDevices");
        method.setAccessible(true);
        method.invoke(mbluetoothProxy);

    }

    /**
     * @brief Test case to handle startBondingStartedTimer
     * .
     */
    @Test
    public void test_startBondingStartedTimer() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("startBondingStartedTimer");
        method.setAccessible(true);
        method.invoke(mbluetoothProxy);

    }

    /**
     * @brief Test case for isConnectionRequestedForSameDevice null case
     */
    @Test
    public void test_isConnectionRequestedForSameDevice() {
        mbluetoothProxy.isConnectionRequestedForSameDevice(null);
    }

    /**
     * @brief Test case for isConnectionRequestedForSameDevice
     */
    @Test
    public void test_isConnectionRequestedForSameDeviceNormal() {
        when(mBtProfileQueueHandler.getDeviceId(anyString())).thenReturn("00:12:46:55");
        when(mBtProfileQueueHandler.getConnectionProgress()).thenReturn(
                "00:12:46:55");
        when(mBtProfileQueueHandler.getIsUserRequest("00:12:46:55"))
                .thenReturn(true);
        mbluetoothProxy.isConnectionRequestedForSameDevice("00:12:46:55");
    }

    /**
     * @brief Test case to handle isProjectionOnlySupport
     */
    @Test
    public void test_isProjectionOnlySupport() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(mDeviceAddress);
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(DeviceConstants.PROFILE_CAR_PLAY);
        deviceData.setSupportingProfiles(supportingProfiles);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("isProjectionOnlySupport", String.class);
        method.setAccessible(true);
        method.invoke(mbluetoothProxy, mDeviceAddress);
    }

    /**
     * @brief Test case for checkConnectionLostForHfp
     */
    @Test
    public void test_checkConnectionLostForHfp() throws NoSuchFieldException, IllegalAccessException {
        IConnectionServiceManagerCallbacks connectionServiceManagerCallbacks = mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionServiceManagerCallbacks", connectionServiceManagerCallbacks);;
        when(connectionServiceManagerCallbacks.getDeviceData(anyString())).thenReturn(new DeviceData());
        mbluetoothProxy.checkConnectionLostForHfp("deviceid", 2, "devicename");
    }

    /**
     * @brief Test case for checkConnectionLostForHfp
     */
    @Test
    public void test_checkConnectionLostForHfp_elseCase() throws NoSuchFieldException, IllegalAccessException {

        when(mLastDisconnectedHfpData.getPrvDisconnectedId(12)).thenReturn(mDeviceAddress);
        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(mDeviceAddress);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, false);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        PreviousConnectionData previousConnectionData = new PreviousConnectionData();
        previousConnectionData.setPreviousA2dpDeviceId(DeviceServiceConstants.STRING_EMPTY);
        previousConnectionData.setHfpConnectedId(mDeviceAddress);
        previousConnectionData.setPreviousProfile(DeviceConstants.PROFILE_HFP);
        previousConnectionData.setPreviousA2dpProfile(DeviceConstants.PROFILE_A2DP);
        previousConnectionData.setIsA2dpInQueue(true);
        setPrivateField("mLastDisconnectedHfpData", previousConnectionData);

        HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
        mConnectedDeviceMap.put(mDeviceAddress, mock(BluetoothDevice.class));
        mHfpConnectionManager = mock(HfpConnectionManager.class);
        setPrivateField("mHfpConnectionManager", mHfpConnectionManager);
        when(mHfpConnectionManager.getHfpConnectionMap()).thenReturn(mConnectedDeviceMap);

        when(mConnectionServiceManagerCallbacks.getDeviceData(mDeviceAddress)).thenReturn(deviceData);

        mbluetoothProxy.checkConnectionLostForHfp(mDeviceAddress, 2, "devicename");
        previousConnectionData.setPreviousA2dpProfile(DeviceConstants.PROFILE_HFP);
        mbluetoothProxy.checkConnectionLostForHfp(mDeviceAddress, 2, "devicename");
    }

    /**
     * @brief Test case to handle connLostCheckA2dpForHfpProfile
     * .
     */
    @Test
    public void test_connLostCheckA2dpForHfpProfile() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("connLostCheckA2dpForHfpProfile", String.class);
        method.setAccessible(true);
        DeviceData deviceData = new DeviceData();
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_A2DP, true);
        when(mConnectionServiceManagerCallbacks.getDeviceData(mDeviceAddress)).thenReturn(deviceData);
        method.invoke(mbluetoothProxy, mDeviceAddress);

    }

    /**
     * @brief Test case to handle isBothProfilesDisconnected
     * .
     */
    @Test
    public void test_isBothProfilesDisconnected() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("isBothProfilesDisconnected");
        method.setAccessible(true);
        method.invoke(mbluetoothProxy);

    }

    /**
     * @brief Test case to handle checkConnectionLostForA2dp
     * .
     */
    @Test
    public void test_checkConnectionLostForA2dp() throws InvocationTargetException,
            IllegalAccessException, NoSuchMethodException, NoSuchFieldException {
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("checkConnectionLostForA2dp", String.class, int.class, String.class);
        method.setAccessible(true);

        when(mLastDisconnectedHfpData.getPrvDisconnectedId(12)).thenReturn(mDeviceAddress);
        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(mDeviceAddress);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        PreviousConnectionData previousConnectionData = new PreviousConnectionData();
        previousConnectionData.setPreviousA2dpDeviceId(DeviceServiceConstants.STRING_EMPTY);
        previousConnectionData.setHfpConnectedId(mDeviceAddress);
        previousConnectionData.setPreviousProfile(DeviceConstants.PROFILE_HFP);
        previousConnectionData.setIsA2dpInQueue(true);
        setPrivateField("mLastDisconnectedHfpData", previousConnectionData);

        HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
        mConnectedDeviceMap.put(mDeviceAddress, mock(BluetoothDevice.class));
        mHfpConnectionManager = mock(HfpConnectionManager.class);
        setPrivateField("mHfpConnectionManager", mHfpConnectionManager);
        when(mHfpConnectionManager.getHfpConnectionMap()).thenReturn(mConnectedDeviceMap);

        when(mConnectionServiceManagerCallbacks.getDeviceData(mDeviceAddress)).thenReturn(deviceData);

        method.invoke(mbluetoothProxy, mDeviceAddress, 2,
                "devepanel");
    }

    /**
     * @brief Test case to handle checkConnectionLostForA2dp
     * .
     */
    @Test
    public void test_checkConnectionLostForA2dp_elseCaseForConnLost() throws InvocationTargetException,
            IllegalAccessException, NoSuchMethodException, NoSuchFieldException {
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("checkConnectionLostForA2dp", String.class, int.class, String.class);
        method.setAccessible(true);

        when(mLastDisconnectedHfpData.getPrvDisconnectedId(12)).thenReturn(mDeviceAddress);
        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(mDeviceAddress);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, false);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        PreviousConnectionData previousConnectionData = new PreviousConnectionData();
        previousConnectionData.setPreviousA2dpDeviceId(DeviceServiceConstants.STRING_EMPTY);
        previousConnectionData.setHfpConnectedId(mDeviceAddress);
        previousConnectionData.setPreviousProfile(DeviceConstants.PROFILE_HFP);
        previousConnectionData.setPreviousA2dpProfile(DeviceConstants.PROFILE_A2DP);
        previousConnectionData.setIsA2dpInQueue(true);
        setPrivateField("mLastDisconnectedHfpData", previousConnectionData);

        HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
        mConnectedDeviceMap.put(mDeviceAddress, mock(BluetoothDevice.class));
        mHfpConnectionManager = mock(HfpConnectionManager.class);
        setPrivateField("mHfpConnectionManager", mHfpConnectionManager);
        when(mHfpConnectionManager.getHfpConnectionMap()).thenReturn(mConnectedDeviceMap);

        when(mConnectionServiceManagerCallbacks.getDeviceData(mDeviceAddress)).thenReturn(deviceData);

        method.invoke(mbluetoothProxy, mDeviceAddress, 2,
                "devepanel");
    }

    /**
     * @brief Test case to handle handleTbmTerminated
     * .
     */
    @Test
    public void test_handleTbmTerminated() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("handleTbmTerminated");
        method.setAccessible(true);
        method.invoke(mbluetoothProxy);

    }

    /**
     * @brief Test case to handle handleTbmTerminated
     * .
     */
    @Test
    public void test_handleTbmTerminated_mTbmFailed() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {

        setPrivateField("mTbmFailed", true);
        setPrivateField("mLastProjectionActive", true);
        setPrivateField("mLastProjectionConnectionManagerId", 1);
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("handleTbmTerminated");
        method.setAccessible(true);
        List<CallData> callDataList = new ArrayList<>();
        when(mConnectionServiceManagerCallbacks.getCurrentCallList()).thenReturn(callDataList);
        DeviceData deviceData = new DeviceData();
        when(mConnectionServiceManagerCallbacks.getDeviceDataFromDevId(1)).thenReturn(deviceData);
        method.invoke(mbluetoothProxy);

    }

    /**
     * @brief Test case to handle handleTbmTerminated
     * .
     */
    @Test
    public void test_handleCallAtTbmStart() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("handleCallAtTbmStart");
        method.setAccessible(true);
        CallData callData = mock(CallData.class);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        when(mConnectionServiceManagerCallbacks.getCurrentCallList()).thenReturn(callDataList);
        method.invoke(mbluetoothProxy);

    }

    /**
     * @brief Test case to handle connLostCheckHfpForA2dpProfile
     * .
     */
    @Test
    public void test_connLostCheckHfpForA2dpProfile() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("connLostCheckHfpForA2dpProfile", String.class);
        method.setAccessible(true);
        DeviceData deviceData = new DeviceData();
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        when(mConnectionServiceManagerCallbacks.getDeviceData(mDeviceAddress)).thenReturn(deviceData);
        method.invoke(mbluetoothProxy, mDeviceAddress);
    }

    /**
     * @brief Test case to setPbapConnectedDevice
     * .
     */
    @Test
    public void test_setPbapConnectedDevice() throws Exception {
        mbluetoothProxy.setPbapConnectedDevice("devepanel");

    }


    /**
     * @brief Test case to handle disconnectAllProfilesIfEcallActive
     * .
     */
    @Test
    public void test_disconnectAllProfilesIfEcallActive() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("disconnectAllProfilesIfEcallActive");
        method.setAccessible(true);
        method.invoke(mbluetoothProxy);

    }

    /**
     * @brief Test case to isDeviceA2dpPreviouslyConnected
     * .
     */
    @Test
    public void test_isDeviceA2dpPreviouslyConnected() throws NoSuchFieldException, IllegalAccessException {
        mbluetoothProxy.isDeviceA2dpPreviouslyConnected(mDeviceAddress);
        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(mDeviceAddress);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        mbluetoothProxy.isDeviceA2dpPreviouslyConnected(mDeviceAddress);

    }

    /**
     * @brief Test case to handleTbmFailed
     * .
     */
    @Test
    public void test_handleTbmFailed() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("handleTbmFailed", int.class);
        method.setAccessible(true);
        method.invoke(mbluetoothProxy, 1);

    }


    /**
     * @brief Test case to handleTbmCallStatusChanged
     * .
     */
    @Test
    public void test_handleTbmCallStatusChanged_withCallStatus() throws Exception {
        when(sPairedDeviceListMap.values()).thenReturn(Arrays.<DeviceData>asList(new DeviceData(
                "deviceName", "deviceId", Arrays.<String>asList("String"))));
        when(mConnectionServiceManagerCallbacks.getMarketType()).thenReturn(0);
        when(mConnectionServiceManagerCallbacks.getConnectedDeviceList(anyInt())).thenReturn(Arrays.<DeviceData>asList(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String"))));


        for (int i = 1; i < 8; i++) {
            try {
                mbluetoothProxy.handleTbmCallStatusChanged(0, i);
            } catch (Exception ex) {

            }
        }

    }

    /**
     * @brief Test case for isPbapRequestedFromDM
     */
    @Test
    public void test_isPbapRequestedFromDM() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mPbapConnectionManager", mPbapConnectionManager);
        Boolean result = mbluetoothProxy.isPbapRequestedFromDm("deviceid");
        Assert.assertEquals(false, result);
    }


    /**
     * @brief Test case for setWiredDeviceInfoEcall
     */
    @Test
    public void test_setWiredDeviceInfoEcall() {
        mbluetoothProxy.setWiredDeviceInfoEcall(mDeviceInformation);
    }

    /**
     * @brief Test case for sdpSearch
     */
    @Test
    public void test_sdpSearch() throws NoSuchMethodException {
        BluetoothDevice bluetoothDevice = ShadowBluetoothDevice.newInstance("00:11:22:33:AA:BB");
        mbluetoothProxy.sdpSearch(bluetoothDevice);
    }

    /**
     * @brief Test case for getVendorStatusInfo
     */
    @Test
    public void test_getVendorStatusInfo() {
        Boolean result = mbluetoothProxy.getVendorStatusInfo(mBluetoothDevice,
                "Siri commands");
        Assert.assertEquals(false, result);

    }

    /**
     * @brief Test case for unsetCurrentBondingDevice
     */
    @Test
    public void test_unsetCurrentBondingDevice() {
        mbluetoothProxy.unsetCurrentBondingDevice("btAddress");
    }

    /**
     * @brief Test case for setCurrentBondingDevice
     */
    @Test
    public void test_setCurrentBondingDevice() {
        mbluetoothProxy.setCurrentBondingDevice("btAddress");
    }

    /**
     * @brief Test case for getBtConnectedDeviceList
     */
    @Test
    public void test_getBtConnectedDeviceList() {
        mbluetoothProxy.getBtConnectedDeviceList(DeviceConstants.PROFILE_HFP);
        mbluetoothProxy.getBtConnectedDeviceList(DeviceConstants.PROFILE_MAP);
        mbluetoothProxy.getBtConnectedDeviceList(DeviceConstants.PROFILE_A2DP);
        mbluetoothProxy.getBtConnectedDeviceList(DeviceConstants.PROFILE_AVRCP);
        mbluetoothProxy.getBtConnectedDeviceList(DeviceConstants.PROFILE_PBAP);
        mbluetoothProxy.getBtConnectedDeviceList(5);
    }

    /**
     * @brief Test case for setBtOnStatus
     */
    @Test
    public void test_setBtOnStatus() {
        mbluetoothProxy.setBtOnStatus(true);
    }

    /**
     * @brief Test case for setLastDisconnectedA2dpData
     */
    @Test
    public void test_setLastDisconnectedA2dpData() {
        mbluetoothProxy.setLastDisconnectedA2dpData(1, 1, "Device Id");
    }


    /**
     * @brief Test case for isBtsaConnected
     */
    @Test
    public void test_isBtsaConnected() throws NoSuchFieldException, IllegalAccessException {

        HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
        mConnectedDeviceMap.put(mDeviceAddress, mock(BluetoothDevice.class));
        mA2dpConnectionManager = mock(A2dpConnectionManager.class);
        mAvrcpConnectionManager = mock(AvrcpConnectionManager.class);
        setPrivateField("mA2dpConnectionManager", mA2dpConnectionManager);
        setPrivateField("mAvrcpConnectionManager", mAvrcpConnectionManager);
        when(mA2dpConnectionManager.getA2dpConnectionMap()).thenReturn(mConnectedDeviceMap);
        when(mAvrcpConnectionManager.getAvrcpConnectionMap()).thenReturn(mConnectedDeviceMap);

        Boolean result = mbluetoothProxy.isBtsaConnected(mDeviceAddress);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test case for isBtsaConnected with mA2dpConnectionManager set to null
     */
    @Test
    public void test_isBtsaConnected_a2dpConnectionManagerNull() throws IllegalAccessException,
            NoSuchFieldException {
        setPrivateField("mA2dpConnectionManager", null);
        mbluetoothProxy.isBtsaConnected("Device Id");
    }

    /**
     * @brief Test case for setPlatformRequested
     */
    @Test
    public void test_setPlatformRequested() {
        mbluetoothProxy.setPlatformRequested(true);
    }

    /**
     * @brief Test case for setDmDisconnectedDevice
     */
    @Test
    public void test_setDmDisconnectedDevice() {
        mbluetoothProxy.setDmDisconnectedDevice("00:12:46:55");

    }

    /**
     * @brief Test case for getPlatformRequested
     */
    @Test
    public void test_getPlatformRequested() {
        mbluetoothProxy.setPlatformRequested(true);
        Boolean result = mbluetoothProxy.getPlatformRequested();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test case for getDmDisconnectedDevice
     */
    @Test
    public void test_getDmDisconnectedDevice() {
        mbluetoothProxy.getDmDisconnectedDevice();
    }


    /**
     * @brief Test case for checkAndDisconnectIfAnyHfpRequest for HFP profile
     */
    @Test
    public void test_checkAndDisconnectIfAnyHfpRequest_HFP() throws IllegalAccessException,
            NoSuchFieldException {
        BtProfileQueueHandler btProfileQueueHandler = mock(BtProfileQueueHandler.class);
        setPrivateField("mBtProfileQueueHandler", btProfileQueueHandler);
        Map<String, Integer> lastConnectMap = new HashMap<>();
        lastConnectMap.put("t", 1);
        when(btProfileQueueHandler.getLastConnectionMap()).thenReturn(lastConnectMap);
        String connectionProgress = mBtProfileQueueHandler.concatDeviceIdProfileName
                (mDeviceAddress, DeviceServiceConstants.PROFILE_TYPE_HFP, false,
                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                        false, false, DeviceServiceConstants.STRING_EMPTY);
        Map<String, Integer> hashmap = new HashMap<>();
        hashmap.put(connectionProgress, DeviceConstants.ConnectionState.CONNECTED);
        when(mBtProfileQueueHandler.getLastConnectionMap()).thenReturn(hashmap);
        mbluetoothProxy.checkAndDisconnectIfAnyHfpRequest();
    }

    /**
     * @brief Test case for checkAndDisconnectIfAnyHfpRequest for BTSA
     */
    @Test
    public void test_checkAndDisconnectIfAnyHfpRequest_BTSA() throws IllegalAccessException,
            NoSuchFieldException {
        setPrivateField("mBtProfileQueueHandler", mock(BtProfileQueueHandler.class));
        String connectionProgress = mBtProfileQueueHandler.concatDeviceIdProfileName
                (mDeviceAddress, DeviceServiceConstants.PROFILE_TYPE_A2DP, false,
                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                        false, false, DeviceServiceConstants.STRING_EMPTY);
        Map<String, Integer> hashmap = new HashMap<>();
        hashmap.put(connectionProgress, DeviceConstants.ConnectionState.CONNECTED);
        when(mBtProfileQueueHandler.getLastConnectionMap()).thenReturn(hashmap);
        mbluetoothProxy.checkAndDisconnectIfAnyHfpRequest();
    }

    /**
     * @brief Test case for checkPendingOnDeviceDisconnection for HFP Connected status
     */
    @Test
    public void test_checkPendingOnDeviceDisconnection_for_HFP() throws Exception {
        PreviousConnectionData previousConnectionData = new PreviousConnectionData();
        previousConnectionData.setPreviousA2dpDeviceId(DeviceServiceConstants.STRING_EMPTY);
        previousConnectionData.setHfpConnectedId(mDeviceAddress);
        previousConnectionData.setIsA2dpInQueue(true);
        setPrivateField("mLastDisconnectedHfpData", previousConnectionData);
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        when(bluetoothProxy.getLastDisconnectedHfpAndA2dpData()).thenReturn(previousConnectionData);
        when(mConnectionServiceManagerCallbacks.getDeviceData(mDeviceAddress)).thenReturn(mock(DeviceData.class));
        mbluetoothProxy.checkPendingOnDeviceDisconnection(mDeviceAddress, DeviceConstants.PROFILE_A2DP);
    }

    /**
     * @brief Test case for clearPreviousDetails for A2DP Device Notification status
     */
    @Test
    public void test_clearPreviousDetails_For_BTSA() throws Exception {
        setPrivateField("mLastDisconnectedHfpData", mock(PreviousConnectionData.class));
        mBluetoothProxy.clearPreviousDetails(DeviceConstants.AUDIO);
    }

    /**
     * @brief Test case for clearPreviousDetails for HFP Device Notification status
     */
    @Test
    public void test_clearPreviousDetails_For_Phone() throws Exception {
        setPrivateField("mLastDisconnectedHfpData", mock(PreviousConnectionData.class));
        mBluetoothProxy.clearPreviousDetails(DeviceConstants.PHONE);
    }

    /**
     * @brief Test case for isMaxLimitReachedOnThisConnection for HFP Device
     */
    @Test
    public void test_isMaxLimitReachedOnThisConnection() throws Exception {
        ArrayList<String> hfpConnectedList = new ArrayList();
        hfpConnectedList.add(mDeviceAddress);
        mHfpConnectionMapTriggeredFromDm.add("00:11:22:25");
        mbluetoothProxy.isMaxLimitReachedOnThisConnection(mDeviceAddress, DeviceConstants.PROFILE_HFP);
    }

    /**
     * @brief Test case for isMaxLimitReachedOnThisConnection for HFP Device when max limit is
     * reached
     */
    @Test
    public void test_isMaxLimitReachedOnThisConnection_Exceeded() throws Exception {
        ArrayList<String> hfpConnectedList = new ArrayList();
        hfpConnectedList.add("00:11:22:25");
        DeviceData deviceData = new DeviceData();
        HfpConnectionManager hfpConnectionManager = mock(HfpConnectionManager.class);
        setPrivateField("mHfpConnectionManager", hfpConnectionManager);
//        when(hfpConnectionManager.getHfpConnectionMap().keySet()).thenReturn((Set<String>) hfpConnectedList);
        mHfpConnectionMapTriggeredFromDm.add("00:11:22:50");
        mbluetoothProxy.isMaxLimitReachedOnThisConnection(mDeviceAddress, DeviceConstants.PROFILE_HFP);
    }

    /**
     * @brief Test case for clearHfpConnectionMapTriggeredFromDm method
     */
    @Test
    public void test_clearHfpConnectionMapTriggeredFromDm() throws Exception {
        mbluetoothProxy.clearHfpConnectionMapTriggeredFromDm();
    }

    /**
     * @brief Test case to test setHeadUnitName
     */
    @Test
    public void test_setHeadUnitName() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("setHeadUnitName", String.class);
        method.setAccessible(true);
        method.invoke(mbluetoothProxy, "huSerialNumber");
    }

    @Test
    public void test_setHeadUnitNameElse() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("setHeadUnitName", String.class);
        method.setAccessible(true);
        method.invoke(mbluetoothProxy, "abc");
    }


    /**
     * @brief Test case to test fetchEcuSerialNumber
     */
    @Test
    public void test_fetchEcuSerialNumber() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        when(vehicleConfigManager.getString(anyString(), any())).thenReturn(1);
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("fetchEcuSerialNumber");
        method.setAccessible(true);
        method.invoke(mbluetoothProxy);
    }


    /**
     * @brief Test case to test fetchEcuSerialNumberIfEmpty
     */
    @Test
    public void test_fetchEcuSerialNumberIfEmpty() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        when(vehicleConfigManager.getString(anyString(), any())).thenReturn(1);
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("fetchEcuSerialNumberIfEmpty");
        method.setAccessible(true);
        method.invoke(mbluetoothProxy);
    }

    /**
     * @brief Test case to test getEcuSerialNumber
     */
    @Test
    public void test_getEcuSerialNumber() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("getEcuSerialNumber");
        method.setAccessible(true);
        method.invoke(mbluetoothProxy);
    }

    /**
     * @brief Test case to test startBtHuNameTimer
     */
    @Test
    public void test_startBtHuNameTimer() throws Exception {
        mbluetoothProxy.startBtHuNameTimer();
    }

    /**
     * @brief Test case to test cancelBtHuNameTimer
     */
    @Test
    public void test_cancelBtHuNameTimer() throws Exception {
        mbluetoothProxy.cancelBtHuNameTimer();
    }

    /**
     * @brief Test case to test cancelBtHuNameTimer
     */
    @Test
    public void test_getHuNameTimerInstance() throws Exception {
        Timer t1 = new Timer();
        setPrivateField("mBtHuNameTimer", t1);
//        when(mbluetoothProxy.getHuNameTimerInstance()).thenReturn(t1);
        Timer t2 = mbluetoothProxy.getHuNameTimerInstance();
        Assert.assertEquals(t1, t2);
    }

    /**
     * @brief Test case for reGetProfileProxy
     */
    @Test
    public void test_getProfileProxyWhenBtOn() {
        mbluetoothProxy.getProfileProxyWhenBtOn();
    }

    /**
     * @brief Test case for closeProfileProxy
     */
    @Test
    public void test_closeProfileProxy() {
        mbluetoothProxy.closeProfileProxy();
    }

    /**
     * @brief Test case to test checkAndUpdateSupportingProfiles when profile is HFP
     */
    @Test
    public void test_checkAndUpdateSupportingProfiles_HFP() throws Exception {
        DeviceData deviceData = new DeviceData();
        String deviceId = "00:54:65:78";
        List<Integer> supportingProfiles = new ArrayList<>();
//        supportingProfiles.add(0);
        supportingProfiles.add(1);
        supportingProfiles.add(2);
        supportingProfiles.add(7);
        deviceData.setSupportingProfiles(supportingProfiles);
        deviceData.setProfileEnableStatus(0, true);
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("checkAndUpdateSupportingProfiles", int.class, String.class, DeviceData.class);
        method.setAccessible(true);
        method.invoke(mbluetoothProxy, 0, deviceId, deviceData);
    }

    /**
     * @brief Test case to test checkAndUpdateSupportingProfiles when profile is A2DP
     */
    @Test
    public void test_checkAndUpdateSupportingProfiles_A2DP() throws Exception {
        DeviceData deviceData = new DeviceData();
        String deviceId = "00:54:65:78";
        List<Integer> supportingProfiles = new ArrayList<>();
//        supportingProfiles.add(0);
        supportingProfiles.add(1);
        supportingProfiles.add(2);
//        supportingProfiles.add(7);
        deviceData.setProfileEnableStatus(7, true);
        deviceData.setSupportingProfiles(supportingProfiles);
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("checkAndUpdateSupportingProfiles", int.class, String.class, DeviceData.class);
        method.setAccessible(true);
        method.invoke(mbluetoothProxy, 7, deviceId, deviceData);
    }

    @Test
    public void test_checkAndUpdateSupportingProfiles_null() throws Exception {
        DeviceData deviceData = new DeviceData();
        String deviceId = "00:54:65:78";
        List<Integer> supportingProfiles = new ArrayList<>();
//        supportingProfiles.add(0);
        supportingProfiles.add(1);
        supportingProfiles.add(2);
//        supportingProfiles.add(7);
        deviceData.setProfileEnableStatus(7, true);
        deviceData.setSupportingProfiles(supportingProfiles);
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("checkAndUpdateSupportingProfiles", int.class, String.class, DeviceData.class);
        method.setAccessible(true);
        method.invoke(mbluetoothProxy, 7, deviceId, null);
    }


    /**
     * @brief Test case for checkIfDeletionRequired
     */
    @Test
    public void test_checkIfDeletionRequired() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mBtProfileQueueHandler", mBtProfileQueueHandler);
        when(mBtProfileQueueHandler.checkIfDeletionRequired("deviceId"))
                .thenReturn(true);
        Boolean result = mbluetoothProxy.checkIfDeletionRequired("deviceId");
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test case to test startReauthenticationTimer
     */
    @Test
    public void test_startReauthenticationTimer() throws Exception {
        mbluetoothProxy.startReauthenticationTimer();
    }

    /**
     * @brief Test case to test cancelReauthenticationTimer
     */
    @Test
    public void test_cancelReauthenticationTimer() throws Exception {
        setPrivateField("mReauthenticationTimer", mock(Timer.class));
        mbluetoothProxy.cancelReauthenticationTimer();
    }

    /**
     * @brief Test case to test setReAuthenticateIntent
     */
    @Test
    public void test_setReAuthenticateIntent() throws Exception {
        Intent intent = Mockito.mock(Intent.class);
        mbluetoothProxy.setReAuthenticateIntent(intent);
    }

    /**
     * @brief Test case to test setReAuthenticateDeviceData
     */
    @Test
    public void test_setReAuthenticateDeviceData() throws Exception {
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        mbluetoothProxy.setReAuthenticateDeviceData(deviceData);
    }

    /**
     * @brief Test case to test setReAuthenticateDeviceId
     */
    @Test
    public void test_setReAuthenticateDeviceId() throws Exception {
        mbluetoothProxy.setReAuthenticateDeviceId("AA:BB:CC:DD");
    }

    /**
     * @brief Test case to test setReAuthenticateDevice
     */
    @Test
    public void test_setReAuthenticateDevice() throws Exception {
        BluetoothDevice device = Mockito.mock(BluetoothDevice.class);
        mbluetoothProxy.setReAuthenticateDevice(device);
    }

    /**
     * @brief Test case to test startBondedUuidTimer
     */
    @Test
    public void test_startBondedUuidTimer_if() throws Exception {
        BluetoothDevice device = Mockito.mock(BluetoothDevice.class);
        mbluetoothProxy.startBondedUuidTimer(device);
    }

    @Test
    public void test_startBondedUuidTimer_else() throws Exception {
        mbluetoothProxy.startBondedUuidTimer(null);
    }

    /**
     * @brief Test case to test cancelStartBondedUuidTimer
     */
    @Test
    public void test_cancelStartBondedUuidTimer() throws Exception {
        Timer bondedStartedTimer = new Timer();
        setPrivateField("mBondedStartedTimer", bondedStartedTimer);
        Method method = mbluetoothProxy.getClass().getDeclaredMethod("cancelStartBondedUuidTimer");
        method.setAccessible(true);
        method.invoke(mbluetoothProxy);
    }

    /**
     * @brief Test case to test checkAndClearPreviousConnectionDetails
     */
    @Test
    public void test_checkAndClearPreviousConnectionDetails_HFP() throws Exception {
        setPrivateField("mLastDisconnectedHfpData", mock(PreviousConnectionData.class));
        mbluetoothProxy.checkAndClearPreviousConnectionDetails("deviceId", 0, 0);
    }

    @Test
    public void test_checkAndClearPreviousConnectionDetails_A2DP() throws Exception {
        setPrivateField("mLastDisconnectedHfpData", mock(PreviousConnectionData.class));
        mbluetoothProxy.checkAndClearPreviousConnectionDetails("deviceId", 0, 7);
    }

    /**
     * @brief Test case to test clearPreviousDetails
     */
    @Test
    public void test_clearPreviousDetails() throws Exception {
        PreviousConnectionData mLastDisconnectedHfpData = mock(PreviousConnectionData.class);
        setPrivateField("mLastDisconnectedHfpData", mLastDisconnectedHfpData);
        mbluetoothProxy.clearPreviousDetails(DeviceConstants.PHONE);
        mbluetoothProxy.clearPreviousDetails(DeviceConstants.AUDIO);
    }

    /**
     * @brief Test case to test isUserRequestedConnection
     */
    @Test
    public void test_isUserRequestedConnection() throws Exception {
        mbluetoothProxy.isUserRequestedConnection();
    }

    /**
     * @brief Test case to test getPreviousConnectedName
     */
    @Test
    public void test_getPreviousConnectedName() throws Exception {
        Method method = mbluetoothProxy.getClass().getDeclaredMethod("getPreviousConnectedName",
                PreviousConnectionData.class, int.class);
        method.setAccessible(true);
        when(mLastDisconnectedHfpData.getPrvDisconnectedId(12)).thenReturn(mDeviceAddress);
        DeviceDataMap mPairedDeviceListMap = new DeviceDataMap();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(mDeviceAddress);
        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);
        method.invoke(mbluetoothProxy, mLastDisconnectedHfpData, 12);
    }

    /**
     * @brief Test case to test disconnectProjectionAndStore
     */
    @Test
    public void test_disconnectProjectionAndStore() throws Exception {
        DeviceData deviceData = new DeviceData();
        Method method = mbluetoothProxy.getClass().getDeclaredMethod("disconnectProjectionAndStore",
                DeviceData.class, int.class);
        method.setAccessible(true);
        method.invoke(mbluetoothProxy, deviceData, 12);
    }

    /**
     * @brief Test case to test setLostPopupDisconnectionProgress
     */
    @Test
    public void test_setLostPopupDisconnectionProgress() throws Exception {
        mbluetoothProxy.setLostPopupDisconnectionProgress("disconnectionProgress");
    }

    /**
     * @brief Test case to test getLostPopupDisconnectionProgress
     */
    @Test
    public void test_getLostPopupDisconnectionProgress() throws Exception {
        mbluetoothProxy.getLostPopupDisconnectionProgress();
    }

    /**
     * @brief Test case for startPairingSuccessTimer
     */
    @Test
    public void test_startPairingSuccessTimer_if() throws Exception {
        mbluetoothProxy.startPairingSuccessTimer(mBluetoothDevice);
    }

    @Test
    public void test_startPairingSuccessTimer_else() throws Exception {
        mbluetoothProxy.startPairingSuccessTimer(null);
    }

    /**
     * @brief Test case for cancelPairingSuccessTimer
     */
    @Test
    public void test_cancelPairingSuccessTimer_if() throws Exception {
        setPrivateField("mPairingSuccessTimer", mock(Timer.class));
        setPrivateField("mBluetoothAddress", "btAddress");

        mbluetoothProxy.cancelPairingSuccessTimer("btAddress");
    }

    @Test
    public void test_cancelPairingSuccessTimer_else() throws Exception {
        mbluetoothProxy.cancelPairingSuccessTimer("btAddress");
    }

    /**
     * @brief Test case to test setPbapDownloadStatus
     */
    @Test
    public void test_setPbapDownloadStatus() throws Exception {
        mbluetoothProxy.setPbapDownloadStatus(true);
    }

    /**
     * @brief Test case to test getMaxHfpCount
     */
    @Test
    public void test_getMaxHfpCount() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("getMaxHfpCount");
        method.setAccessible(true);
        method.invoke(mbluetoothProxy);
    }

    /**
     * @brief Test case to test isMaximumHfpConnectedExcludedDeviceId
     */
    @Test
    public void test_isMaximumHfpConnectedExcludedDeviceId() throws Exception {
        Method method = mbluetoothProxy.getClass().getDeclaredMethod
                ("isMaximumHfpConnectedExcludedDeviceId", String.class);
        method.setAccessible(true);
        method.invoke(mbluetoothProxy, "deviceId");
    }

    @Test
    public void test_checkIfUuidsPresent_if() {

        BluetoothDevice bluetoothDevice = mock(BluetoothDevice.class);
        ParcelUuid[] parcelUuids = new ParcelUuid[5];

        when(bluetoothDevice.getUuids()).thenReturn(parcelUuids);
        mbluetoothProxy.checkIfUuidsPresent(bluetoothDevice);
    }

    @Test
    public void test_checkIfUuidsPresent() {
        BluetoothDevice bluetoothDevice = mock(BluetoothDevice.class);
        mbluetoothProxy.checkIfUuidsPresent(bluetoothDevice);
    }

    /**
     * @brief Test case to check run() method in DiscoveryModeTimeout inner class
     */
    @Test
    public void test_discoveryModeTimeoutRun() throws Exception {
        Object discoveryModeTimeout = innerClassCreation_discoveryModeTimeout();
        Method mMethod = discoveryModeTimeout.getClass().getDeclaredMethod("run");
        setPrivateField("mCurrentDiscoveryModeStatus", true);
        mMethod.setAccessible(true);
        mMethod.invoke(discoveryModeTimeout);
    }

    /**
     * @brief inner class creation for DiscoveryModeTimeout
     */
    private Object innerClassCreation_discoveryModeTimeout() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.BluetoothProxy$DiscoveryModeTimeout");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(BluetoothProxy.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mbluetoothProxy);
    }
}
