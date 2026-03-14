/**
 * @file DeviceManagerServiceImplTest.java
 * @brief This file is for JUNIT testcases of DeviceManagerServiceImpl
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jaison Peter
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.A2dpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.AvrcpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.BluetoothManagerCallback;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceListManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DmConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.HfpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IDeviceListCallbacks;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.MapConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PbapConnectionManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerConnectionCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IStartOobPairingCallback;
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

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief This class is for JUNIT testcases of DeviceManagerServiceImpl
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, UserDb.class, DeviceManagerServiceImpl.class, ConnectionPolicyManager.class, EventProducer.class, IConnectionManagementServiceCallback.Stub.class, UserClickProjection.class, DeviceQuery.class})
public class DeviceManagerServiceImplTest {

    /**
     * Instance of {@link HashMap}
     */
    private static HashMap<String, BluetoothDevice> sBluetoothDeviceListMap;
    /**
     * Hash map instance of paired device list
     */
    private static HashMap<String, DeviceData> sPairedDeviceListMap;
    /**
     * Device name for testing
     */
    private final String mDeviceName = "Melco Device";
    /**
     * Device address for testing
     */
    private final String mDeviceAddress = "00:11:22";
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of  LogUtility
     */
    @Mock
    LogUtility sLogUtility;
    /**
     * Instance of  ConnectionPolicyManager
     */
    @Mock
    ConnectionPolicyManager mConnectionPolicyManager;
    /**
     * Instance of  EventProducer
     */
    @Mock
    EventProducer mEventProducer;
    /**
     * Instance of  context
     */
    @Mock
    Context mContext;
    /**
     * Instance of  DeviceManagerAsyncCallImpl
     */
    @Mock
    DeviceManagerAsyncCallImpl mDeviceManagerAsyncCallImpl;
    /**
     * Instance of  DeviceManagerServiceImpl
     */
    @InjectMocks
    DeviceManagerServiceImpl mDeviceManagerServiceImpl;
    /**
     * Instance of  PbapConnectionManager
     */
    @Mock
    PbapConnectionManager mPbapConnectionManager;
    /**
     * Instance of mHfpConnectionManager
     */
    @Mock
    HfpConnectionManager mHfpConnectionManager;
    /**
     * Instance of mMapConnectionManager
     */
    @Mock
    MapConnectionManager mMapConnectionManager;
    /**
     * Instance of A2dpConnectionManager
     */
    @Mock
    A2dpConnectionManager mA2dpConnectionManager;
    /**
     * Instance of AvrcpConnectionManager
     */
    @Mock
    AvrcpConnectionManager mAvrcpConnectionManager;
    /**
     * Instance of BluetoothManagerCallback
     */
    BluetoothManagerCallback mBluetoothCallbackManager;
    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;
    /**
     * Instance of UserDb
     */
    UserDb mUserDb;
    HashMap hashMap;
    /**
     * Instance of BroadcastReceiver
     */
    @Mock
    BroadcastReceiver mBtReceiver;
    /**
     * Instance of {@link DeviceData}
     */
    private DeviceData mDeviceData;
    /**
     * Instance of DeviceListManager
     */
    @Mock
    private DeviceListManager mDeviceListManager;
    /**
     * Mock instance of {@link DmConnectionManager}
     */
    @Mock
    private DmConnectionManager mDmConnectionManager;
    /**
     * Mock instance of {@link DeviceInfotainmentStateManager}
     */
    @Mock
    private DeviceInfotainmentStateManager mDeviceInfotainmentStateManager;
    /**
     * Instance of {@link BtProfileQueueHandler}
     */
    private BtProfileQueueHandler mBtProfileQueueHandler;
    /**
     * Instance of {@link ConnectionManager}
     */
    private ConnectionManager mConnectionManager;
    /**
     * Mock instance of RemoteCallbackList<IDeviceManagerCallbacks>
     */
    private RemoteCallbackList<IDeviceManagerCallbacks> mCallbacks;
    /**
     * Mock instance of RemoteCallbackList<IDeviceManagerConnectionCallbacks>
     */
    @Mock
    private RemoteCallbackList<IDeviceManagerConnectionCallbacks> mConnectionCallbacks;
    /**
     * Mock instance of {@link IDeviceManagerCallbacks}
     */
    private IDeviceManagerCallbacks mDeviceManagerCallbacks;
    /**
     * Instance of {@link IDeviceListCallbacks}
     */
    private IDeviceListCallbacks mDeviceListCallbacks;
    /**
     * BluetoothDevice instance
     */
    @Mock
    private BluetoothDevice mBluetoothDevice;
    /**
     * Bluetooth adapter to handle the bluetooth of HU.
     */
    @Mock
    private BluetoothAdapter mBluetoothAdapter;
    /**
     * Mock instance of {@link DeviceInformation}
     */
    private DeviceInformation mDeviceInformation;
    /**
     * Connection Manager Id for testing
     */
    private int mConnectionManagerId = 9;

    /**
     * @param fieldName: Name of the field
     * @param value:     Value for the field
     * @brief Method to set value to private fields in {@link ConnectionPolicyManager}
     */
    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mDeviceManagerServiceImpl.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mDeviceManagerServiceImpl, value);

    }

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mBluetoothDevice = Mockito.mock(BluetoothDevice.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        setPrivateField("mDeviceManagerAsyncCallImpl", mDeviceManagerAsyncCallImpl);
        setPrivateField("mConnectionPolicyManager", mConnectionPolicyManager);
        setPrivateField("sLogUtility", mLogUtility);
        setPrivateField("mEventProducer", mEventProducer);
    }

    @Test
    public void test_initializeOnExtServiceConnection() throws Exception {
        mDeviceManagerServiceImpl.initializeOnExtServiceConnection();
    }

    @Test
    public void test_onDestroy() throws Exception {
        setPrivateField("mContext", mContext);
        mDeviceManagerServiceImpl.onDestroy();
    }

    @Test
    public void test_setIgnitionStatus() throws Exception {
        mDeviceManagerServiceImpl.setIgnitionStatus(true);
    }

    @Test
    public void test_handleOnAppEvents() throws Exception {
        mDeviceManagerServiceImpl.handleOnAppEvents(true);
    }

    @Test
    public void test_insertDisconnectionsCountTable() throws Exception {
        mDeviceManagerServiceImpl.insertDisconnectionsCountTable();
    }

    @Test
    public void test_resetDisconnectionCount() throws Exception {
        mDeviceManagerServiceImpl.resetDisconnectionCount();
    }

    @Test
    public void test_notifyOnAppStop() throws Exception {
        mConnectionPolicyManager.notifyOnAppStop();
    }

    @Test
    public void test_releaseResources() throws Exception {
        mDeviceManagerServiceImpl.releaseResources();
    }

    @Test
    public void test_registerCallbacks() throws Exception {
        mDeviceManagerServiceImpl.registerCallbacks(null);
    }

    @Test
    public void test_unregisterCallbacks() throws Exception {
        mDeviceManagerServiceImpl.unregisterCallbacks(null);
    }

    @Test
    public void test_registerMediaCallbacks() throws Exception {
        mDeviceManagerServiceImpl.registerMediaCallbacks(null);
    }

    @Test
    public void test_unregisterMediaCallbacks() throws Exception {
        mDeviceManagerServiceImpl.unregisterMediaCallbacks(null);
    }

    @Test
    public void test_registerVehicleCallbacks() throws Exception {
        mDeviceManagerServiceImpl.registerVehicleCallbacks(null);
    }

    @Test
    public void test_unregisterVehicleCallbacks() throws Exception {
        mDeviceManagerServiceImpl.unregisterVehicleCallbacks(null);
    }

    @Test
    public void test_registerTbmDeviceManagerCallbacks() throws Exception {
        mDeviceManagerServiceImpl.registerTbmDeviceManagerCallbacks(null);
    }

    @Test
    public void test_unregisterTbmDeviceManagerCallbacks() throws Exception {
        mDeviceManagerServiceImpl.unregisterTbmDeviceManagerCallbacks(null);
    }

    @Test
    public void test_changePrimaryPhone() throws Exception {
        mDeviceManagerServiceImpl.changePrimaryPhone("deviceId");
    }

    @Test
    public void test_changeSecondaryPhone() throws Exception {
        mDeviceManagerServiceImpl.changeSecondaryPhone("deviceId");
    }

    @Test
    public void test_enableSettings() throws Exception {
        mDeviceManagerServiceImpl.enableSettings(0, "deviceId", true);
    }

    @Test
    public void test_deviceConnectionStatusChange() throws Exception {
        mDeviceManagerServiceImpl.deviceConnectionStatusChange("deviceId", 0, 0, true);
    }

    @Test
    public void test_getActivePhoneDndStatus() throws Exception {
        boolean result = mDeviceManagerServiceImpl.getActivePhoneDndStatus();
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_setActivePhoneDndStatus() throws Exception {
        mDeviceManagerServiceImpl.setActivePhoneDndStatus(true);
    }

    @Test
    public void test_getAudioState() throws Exception {
        when(mConnectionPolicyManager.getAudioState(anyString())).thenReturn(0);

        int result = mDeviceManagerServiceImpl.getAudioState("deviceId");
        Assert.assertEquals(0, result);
    }

    @Test
    public void test_disconnectAudio() throws Exception {
        when(mConnectionPolicyManager.disconnectAudio(anyString())).thenReturn(true);

        boolean result = mDeviceManagerServiceImpl.disconnectAudio("deviceId");
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_connectAudio() throws Exception {
        when(mConnectionPolicyManager.connectAudio(anyString())).thenReturn(true);

        boolean result = mDeviceManagerServiceImpl.connectAudio("deviceId");
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_getHeadUnitDeviceName() throws Exception {
        when(mConnectionPolicyManager.getHeadUnitDeviceName()).thenReturn(
                "getHeadUnitDeviceNameResponse");

        String result = mDeviceManagerServiceImpl.getHeadUnitDeviceName();
        Assert.assertEquals("getHeadUnitDeviceNameResponse", result);
    }

    @Test
    public void test_notifyCallbacks() throws Exception {
        HashMap hashMap = new HashMap() {{
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.PHONE_BROADCAST_KEY_DATA, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.MEDIA_BROADCAST_KEY_DATA, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.VEHICLE_BROADCAST_KEY_DATA, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CHANGE_PROFILE_ENABLE_STATUS, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.START_PROJECTION, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CHANGE_PROFILE_CONNECTION_STATUS, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.DEVICE_CONNECTION_BROADCAST_KEY_DATA, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CPM_START_PROJECTION_CONN_ID, 0);
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CPM_START_PROJECTION_PROFILE, 0);
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_CUSTOM_AUTO_REPLY_MSG, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_DEVICE_FAVORITE, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.REPLACE_DEVICE, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_ACTIVE_PHONE, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.DISCONNECT_DEVICE, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_MULTIPHONE_SUPPORT, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CHANGE_COM, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CHANGE_DEV_CONNECTION_STATUS, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.REQ_PBAP_CONN_STATE_CHANGE, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_DEVICE_DND_STATUS, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_AUTO_REPLY_STATUS, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_AUTO_REPLY_TYPE, mock(DeviceManagerData.class));
            put(DeviceServiceConstants.DeviceManagerHandlerKeyData.TBM_DEVICE_MANAGER_KEY_DATA, mock(DeviceManagerData.class));


        }};
        for (int i = 1; i < 29; i++) {
            mDeviceManagerServiceImpl.notifyCallbacks(i, hashMap);

        }
        mDeviceManagerServiceImpl.notifyCallbacks(91, null);

    }

    @Test
    public void test_notifyCallbacksCase7Else() {
        HashMap hashMap = new HashMap() {{
            put(null, mock(DeviceManagerData.class));
        }};
        mDeviceManagerServiceImpl.notifyCallbacks(7, hashMap);
    }

    @Test
    public void test_notifyCallbacksCase8Else() {
        HashMap hashMap = new HashMap() {{
            put(null, mock(DeviceManagerData.class));
        }};
        mDeviceManagerServiceImpl.notifyCallbacks(8, hashMap);
    }

    @Test
    public void test_notifyCallbacksCase27Else() {
        HashMap hashMap = new HashMap() {{
            put(null, mock(DeviceManagerData.class));
        }};
        mDeviceManagerServiceImpl.notifyCallbacks(27, hashMap);
    }

    @Test
    public void test_setScanMode() throws Exception {
        when(mConnectionPolicyManager.setScanMode(anyBoolean(), anyBoolean())).thenReturn(true);

        boolean result = mConnectionPolicyManager.setScanMode(true, true);
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_stopPairing() throws Exception {
        mConnectionPolicyManager.stopPairing();
    }

    @Test
    public void test_getAllDeviceList() throws Exception {
        when(mDeviceManagerServiceImpl.getAllDeviceList()).thenReturn(new HashMap<String,
                DeviceData>() {{
            put("String", null);
        }});

        HashMap<String, DeviceData> result = mDeviceManagerServiceImpl.getAllDeviceList();
        Assert.assertEquals(new HashMap<String, DeviceData>() {{
            put("String", null);
        }}, result);
    }

    @Test
    public void test_setDiscoveryMode() throws Exception {
        when(mDeviceManagerServiceImpl.setDiscoveryMode(anyBoolean())).thenReturn(true);
        boolean result = mDeviceManagerServiceImpl.setDiscoveryMode(true);
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_registerProjectionCallbacks() throws Exception {
        mDeviceManagerServiceImpl.registerProjectionCallbacks(null);
    }

    @Test
    public void test_unregisterProjectionCallbacks() throws Exception {
        mDeviceManagerServiceImpl.unregisterProjectionCallbacks(null);
    }

    @Test
    public void test_registerDeviceConnectionCallbacks() throws Exception {
        mDeviceManagerServiceImpl.registerDeviceConnectionCallbacks(null);
    }

    @Test
    public void test_unregisterDeviceConnectionCallbacks() throws Exception {
        mDeviceManagerServiceImpl.unregisterDeviceConnectionCallbacks(null);
    }

    @Test
    public void test_startProjectionWithId() throws Exception {
        mDeviceManagerServiceImpl.startProjectionWithId(0, 0);
    }

    @Test
    public void test_startProjection() throws Exception {
        mDeviceManagerServiceImpl.startProjection(null, 0);
    }

    @Test
    public void test_stopProjection() throws Exception {
        mDeviceManagerServiceImpl.stopProjection(null, 0);
    }

    @Test
    public void test_acceptPairingRequest() throws Exception {
        mDeviceManagerServiceImpl.acceptPairingRequest(null);
    }

    @Test
    public void test_changeDeviceConnectionStatus_false() throws RemoteException {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:FF:GG");
        mDeviceManagerAsyncCallImpl.changeDeviceConnectionStatus(deviceData.getDeviceId(),
                false);
    }

    @Test
    public void test_setGlobalDndStatus() throws Exception {
        mDeviceManagerServiceImpl.setGlobalDndStatus(true);
    }

    @Test
    public void test_getGlobalDndStatus() throws Exception {
        when(mDeviceManagerServiceImpl.getGlobalDndStatus()).thenReturn(true);
        boolean result = mDeviceManagerServiceImpl.getGlobalDndStatus();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_setAutoReplyMsgOptionStatus() throws Exception {
        mDeviceManagerServiceImpl.setAutoReplyMsgOptionStatus("deviceId", 0);
    }

    @Test
    public void test_setAutoReplyType() throws Exception {
        mDeviceManagerServiceImpl.setAutoReplyType("deviceId", 0);
    }

    @Test
    public void test_setAutoReplyStatus() throws Exception {
        mDeviceManagerServiceImpl.setAutoReplyStatus("deviceId", true);
    }

    @Test
    public void test_setDndStatus() throws Exception {
        mDeviceManagerServiceImpl.setDndStatus("deviceId", true);
    }

    @Test
    public void test_unPairDevice() throws Exception {
        mDeviceManagerServiceImpl.unPairDevice("deviceId");
    }

    @Test
    public void test_setAutoDownloadStatus() throws Exception {
        mDeviceManagerServiceImpl.setAutoDownloadStatus(true);
    }

    @Test
    public void test_requestPbapConnectionChange() throws Exception {
        mDeviceManagerServiceImpl.requestPbapConnectionChange("deviceId", true);
    }

    @Test
    public void test_setBluetoothOobInfo() throws Exception {
        when(mDeviceManagerServiceImpl.setBluetoothOobInfo(anyString(), anyString(), anyString(),
                anyInt())).thenReturn(true);
        boolean result = mDeviceManagerServiceImpl.setBluetoothOobInfo("name", "mac", "linkKey", 0);
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_changeDeviceConnectionStatus() throws Exception {
        mDeviceManagerServiceImpl.changeDeviceConnectionStatus("deviceId", true);
    }

    @Test
    public void test_changeChargeOnlyMode() {
        mDeviceManagerServiceImpl.changeChargeOnlyMode("deviceId", true,
                true);
    }

    @Test
    public void test_changeProfileEnableStatus() throws Exception {
        mDeviceManagerServiceImpl.changeProfileEnableStatus("deviceId", 0, true, true);
    }

    @Test
    public void test_pairRequestAccept() throws Exception {
        mDeviceManagerServiceImpl.pairRequestAccept(true);
    }

    /**
     * @brief Test case for enforcePersonalInfoPermission
     */
    @Test
    public void test_enforcePersonalInfoPermission() throws Exception {
        Method method = mDeviceManagerServiceImpl.getClass().getDeclaredMethod("enforcePersonalInfoPermission", String.class);
        method.setAccessible(true);
        method.invoke(mDeviceManagerServiceImpl, "fgvahc");
    }

    @Test
    public void test_getConnectedDeviceDetails() throws Exception {
        mDeviceManagerServiceImpl.getConnectedDeviceDetails("deviceId");
    }

    @Test
    public void test_getHfpConnectionStatus() throws Exception {
        when(mConnectionPolicyManager.getHfpConnectionStatus(anyString())).thenReturn(0);

        int result = mDeviceManagerServiceImpl.getHfpConnectionStatus("deviceId");
        Assert.assertEquals(0, result);
    }

    @Test
    public void test_isMultiPhoneSupportEnabled() throws Exception {
        when(mConnectionPolicyManager.isMultiPhoneSupportEnabled()).thenReturn(true);

        boolean result = mDeviceManagerServiceImpl.isMultiPhoneSupportEnabled();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_setMultiPhoneSupport() throws Exception {
        PowerMockito.mockStatic(Binder.class);
        when(Binder.getCallingUid()).thenReturn(123);
        mDeviceManagerServiceImpl.setMultiPhoneSupport(true);
    }

    @Test
    public void test_getPairedDeviceList() throws Exception {
        when(mConnectionPolicyManager.getPairedDeviceList()).thenReturn(Arrays.<DeviceData>asList(new DeviceData(null, null, Arrays.<String>asList("String"))));

        mDeviceManagerServiceImpl.getPairedDeviceList();
    }

    @Test
    public void test_getIAvrcpController() throws Exception {
        mDeviceManagerServiceImpl.getIAvrcpController();
    }

    @Test
    public void test_cancelBond() throws Exception {
        mDeviceManagerServiceImpl.cancelBond();
    }

    @Test
    public void test_getBtMacAddress() throws Exception {
        when(mConnectionPolicyManager.getBtMacAddress()).thenReturn("getBtMacAddressResponse");

        String result = mDeviceManagerServiceImpl.getBtMacAddress();
        Assert.assertEquals("getBtMacAddressResponse", result);
    }

    @Test
    public void test_getLastPairingStatus() throws Exception {
        when(mConnectionPolicyManager.getLastPairingStatus()).thenReturn(0);

        int result = mDeviceManagerServiceImpl.getLastPairingStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void test_getTotalNumberOfDisconnections() throws Exception {
        when(mConnectionPolicyManager.getTotalNumberOfDisconnections()).thenReturn(new byte[]{(byte) 0});

        byte[] result = mDeviceManagerServiceImpl.getTotalNumberOfDisconnections();
        Assert.assertArrayEquals(new byte[]{(byte) 0}, result);
    }

    @Test
    public void test_getBluetoothDeviceFromId() throws Exception {
        when(mConnectionPolicyManager.getBluetoothDeviceFromId(anyString())).thenReturn(null);

        BluetoothDevice result = mDeviceManagerServiceImpl.getBluetoothDeviceFromId("deviceId");
        Assert.assertEquals(null, result);
    }


    @Test
    public void test_getSortedDeviceList() throws Exception {
        when(mConnectionPolicyManager.getSortedDeviceList()).thenReturn(Arrays.<String>asList(
                "String"));

        List<String> result = mDeviceManagerServiceImpl.getSortedDeviceList();
        Assert.assertEquals(Arrays.<String>asList("String"), result);
    }

    /**
     * @brief Test case for replaceDevice
     */
    @Test
    public void test_replaceDevice() throws Exception {
        mDeviceManagerServiceImpl.replaceDevice("deviceIdToDisconnect", "deviceIdToConnect", 0);
    }

    @Test
    public void test_setDeviceFavorite() throws Exception {
        mDeviceManagerServiceImpl.setDeviceFavorite(0, "deviceId");
    }

    @Test
    public void test_setCustomAutoReplyMessage() throws Exception {
        mDeviceManagerServiceImpl.setCustomAutoReplyMessage(new DeviceData(null, null,
                Arrays.<String>asList("String")));
    }

    @Test
    public void test_showProjection() throws Exception {
        mDeviceManagerServiceImpl.showProjection(0);
    }

    @Test
    public void test_isProjectionActive() throws Exception {
        when(mConnectionPolicyManager.isProjectionActive(anyString())).thenReturn(true);

        boolean result = mConnectionPolicyManager.isProjectionActive("deviceId");
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_getAvailableWirelessProjectionDevices() throws Exception {
        when(mConnectionPolicyManager.getAvailableWirelessProjectionDevices()).thenReturn(Arrays.<DeviceData>asList(new DeviceData(null, null, Arrays.<String>asList("String"))));

        mDeviceManagerServiceImpl.getAvailableWirelessProjectionDevices();
    }

    @Test
    public void test_getAvailableWiredProjectionDevices() throws Exception {
        when(mConnectionPolicyManager.getAvailableWiredProjectionDevices()).thenReturn(Arrays.<DeviceData>asList(new DeviceData(null, null, Arrays.<String>asList("String"))));

        mDeviceManagerServiceImpl.getAvailableWiredProjectionDevices();
    }

    @Test
    public void test_getActiveProjectionProfile() throws Exception {
        mDeviceManagerServiceImpl.getActiveProjectionProfile();
    }

    @Test
    public void test_isAnyProjectionActiveForMenuBarIconStatus() throws Exception {
        when(mConnectionPolicyManager.isAnyProjectionActiveForMenuBarIconStatus()).thenReturn(true);

        boolean result = mConnectionPolicyManager.isAnyProjectionActiveForMenuBarIconStatus();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_getECallStatus() throws Exception {
        when(mConnectionPolicyManager.getECallStatus()).thenReturn(0);
        mDeviceManagerServiceImpl.getECallStatus();
    }

    @Test
    public void test_showFunctionNotAvailablePopup() throws Exception {
        when(mConnectionPolicyManager.getECallStatus()).thenReturn(0);

        mDeviceManagerServiceImpl.showFunctionNotAvailablePopup(0);
    }

    @Test
    public void test_getCarLifeSupportedDeviceList() throws Exception {
        mDeviceManagerServiceImpl.getCarLifeSupportedDeviceList();
    }

    @Test
    public void test_checkAndNotifyCallScreenShowStatusToService() throws Exception {
        mDeviceManagerServiceImpl.checkAndNotifyCallScreenShowStatusToService(true);
    }

    @Test
    public void test_isProjectionRequestOngoingForDevice() throws Exception {
        when(mConnectionPolicyManager.isProjectionRequestOngoingForDevice(anyString())).thenReturn(true);

        boolean result = mDeviceManagerServiceImpl.isProjectionRequestOngoingForDevice("deviceId");
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_createBond() throws Exception {
        when(mConnectionPolicyManager.createBond(anyString())).thenReturn(true);

        boolean result = mDeviceManagerServiceImpl.createBond("deviceId");
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_showOrHideProjectionScreen() throws Exception {
        mDeviceManagerServiceImpl.showOrHideProjectionScreen(true);
    }

    @Test
    public void test_isProjectionScreenOnTop() throws Exception {
        when(mConnectionPolicyManager.isProjectionScreenOnTop()).thenReturn(true);

        boolean result = mDeviceManagerServiceImpl.isProjectionScreenOnTop();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_getOwnPhoneNumber() throws Exception {
        when(mConnectionPolicyManager.getOwnPhoneNumber(anyString())).thenReturn(
                "getOwnPhoneNumberResponse");

        String result = mDeviceManagerServiceImpl.getOwnPhoneNumber("deviceId");
        Assert.assertEquals("getOwnPhoneNumberResponse", result);
    }

    @Test
    public void test_onProjectionSwitchPopupNoPressed() throws Exception {
        mDeviceManagerServiceImpl.onProjectionSwitchPopupNoPressed();
    }

    @Test
    public void test_onSwitchProjectionPopupClick() throws Exception {
        mDeviceManagerServiceImpl.onSwitchProjectionPopupClick(0, 0, 0);
    }

    @Test
    public void test_geSupportedDeviceList() throws Exception {
        mDeviceManagerServiceImpl.geSupportedDeviceList(0);

    }

    @Test
    public void test_isAnyProjectionDeviceActive() throws Exception {
        when(mConnectionPolicyManager.isAnyProjectionDeviceActive()).thenReturn(true);

        boolean result = mDeviceManagerServiceImpl.isAnyProjectionDeviceActive();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_getDndStatus() throws Exception {
        when(mConnectionPolicyManager.getDndStatus(anyString())).thenReturn(true);

        boolean result = mDeviceManagerServiceImpl.getDndStatus("deviceId");
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_setDevicePairStatus() throws Exception {
        mDeviceManagerServiceImpl.setDevicePairStatus(true);
    }

    /**
     * @brief Test case  to  resetAutoConnection .
     */
    @Test
    public void test_resetAutoConnection() throws Exception {
        mDeviceManagerServiceImpl.resetAutoConnection();
    }

    @Test
    public void test_getDevicePortNumber() throws Exception {
        when(mConnectionPolicyManager.getDevicePortNumber(anyInt())).thenReturn(0);

        int result = mDeviceManagerServiceImpl.getDevicePortNumber(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void test_onProjectionSwitchPopupYesPressed() throws Exception {
        mDeviceManagerServiceImpl.onProjectionSwitchPopupYesPressed(0, 0);
    }

    @Test
    public void test_onCallTransferPopupWaitPressed() throws Exception {
        mDeviceManagerServiceImpl.onCallTransferPopupWaitPressed(0, 0);
    }

    @Test
    public void test_setHCICommandLog() throws Exception {
        mDeviceManagerServiceImpl.setHCICommandLog(true);
    }

    @Test
    public void test_getHCICommandLog() throws Exception {
        when(mConnectionPolicyManager.getHciCommandLog()).thenReturn(true);

        boolean result = mDeviceManagerServiceImpl.getHCICommandLog();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_getBtsaSupport() throws Exception {
        when(mConnectionPolicyManager.getBtsaSupport()).thenReturn(true);

        boolean result = mDeviceManagerServiceImpl.getBtsaSupport();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_getFavoriteList() throws Exception {
        when(mConnectionPolicyManager.getFavoriteList()).thenReturn(Arrays.<String>asList("String"
        ));

        List<String> result = mDeviceManagerServiceImpl.getFavoriteList();
        Assert.assertEquals(Arrays.<String>asList("String"), result);
    }

    @Test
    public void test_getDeviceData() throws Exception {
        mDeviceManagerServiceImpl.getDeviceData("deviceId");
    }

    @Test
    public void test_getActivePhone() throws Exception {
        when(mDeviceManagerServiceImpl.getActivePhone()).thenReturn("getActivePhoneResponse");
        String result = mDeviceManagerServiceImpl.getActivePhone();
        Assert.assertEquals("getActivePhoneResponse", result);
    }

    @Test
    public void test_getConnectedDeviceList() throws Exception {
        mDeviceManagerServiceImpl.getConnectedDeviceList(0);

    }

    @Test
    public void test_asInterface() throws Exception {
        IDeviceManagerService result = mDeviceManagerServiceImpl.asInterface(null);
        Assert.assertEquals(null, result);
    }

    @Test
    public void test_asBinder() throws Exception {
        IBinder result = mDeviceManagerServiceImpl.asBinder();
        Assert.assertNotNull(result);
    }

    @Test
    public void test_onTransact() throws Exception {
        boolean result = mDeviceManagerServiceImpl.onTransact(0, null, null, 0);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for changeProfileConnectionState
     */
    @Test
    public void test_changeProfileConnectionState() {
        String deviceId = "00:55:AA";
        mDeviceManagerServiceImpl
                .changeProfileConnectionState(deviceId,
                        DeviceConstants.PROFILE_HFP,
                        BluetoothProfile.STATE_CONNECTED);
    }


    /**
     * @brief Test case for getBtStatusForHMI
     */
    @Test
    public void test_getBtStatusForHMI() throws Exception {
        Boolean result = mConnectionPolicyManager.getBtOnStatus();
        when(mDeviceManagerServiceImpl.getBtStatusForHMI()).thenReturn(result);
        mDeviceManagerServiceImpl.isAnyProjectionActiveForMenuBarIconStatus();
        mDeviceManagerServiceImpl.getActiveProjectionProfile();
        mDeviceManagerServiceImpl.isProjectionActive("deviceid");
    }

    /**
     * @brief Test case to handle handleConnectProjectionProfiles
     */
    @Test
    public void test_handleConnectProjectionProfiles() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Intent intent = mock(Intent.class);

        Method method = mDeviceManagerServiceImpl.getClass().getDeclaredMethod
                ("handleDeviceActionChanges",
                        Intent.class);
        method.setAccessible(true);
        method.invoke(mDeviceManagerServiceImpl, intent);

    }


    /**
     * @brief test case for setActivePhone
     */
    @Test
    public void test_setActivePhone() throws Exception {
        mDeviceManagerServiceImpl.setActivePhone("deviceid");
    }

    /**
     * @brief test case for stopairing
     */
    @Test
    public void test_stopairing() throws Exception {
        mDeviceManagerServiceImpl.stopPairing();
    }

    /**
     * @brief test case for setscanmode
     */
    @Test
    public void test_setscanmode() throws Exception {
        mDeviceManagerServiceImpl.setScanMode(true, false);
    }

    /**
     * @brief test case for setDiscoveryPopupDisplayStatus
     */
    @Test
    public void test_setDiscoveryPopupDisplayStatus() throws Exception {
        mDeviceManagerServiceImpl.setDiscoveryPopupDisplayStatus(2);
    }

    /**
     * @brief Method used to test setGlobalDndForceStatus() method.
     */
    @Test
    public void test_setGlobalDndForceStatus() throws RemoteException {
        mDeviceManagerServiceImpl.setGlobalDndForceStatus(false);
    }

    /**
     * @brief test case for launchDeviceManager
     */
    @Test
    public void test_setMenuBarHighlight() throws Exception {
        mDeviceManagerServiceImpl.launchDeviceManager("com.mea.meaa.launcher");
    }

    /**
     * @brief test case for setDmPhoneBindStatus
     */
    @Test
    public void test_setDmPhoneBindStatus() throws Exception {
        mDeviceManagerServiceImpl.setDmPhoneBindStatus(true);
    }

    /**
     * @brief test case for startOobPairing
     */
    @Test
    public void test_startOobPairing() throws Exception {
        IStartOobPairingCallback iStartOobPairingCallback = Mockito.mock(IStartOobPairingCallback.class);
        mDeviceManagerServiceImpl.startOobPairing(iStartOobPairingCallback, 13);
    }

    /**
     * @brief test case for checkUsbConnectionStatusProjection
     */
    @Test
    public void test_checkUsbConnectionStatusProjection() throws Exception {
        mDeviceManagerServiceImpl.checkUsbConnectionStatusProjection();
    }

    /**
     * @brief test case for isSystemSleepOrStandby
     */
    @Test
    public void test_isSystemSleepOrStandby() {
        mDeviceManagerServiceImpl.isSystemSleepOrStandby();
    }

    /**
     * @brief test case for notifyCallStateToDMM
     */
    @Test
    public void test_notifyCallStateToDMM() throws RemoteException {
        mDeviceManagerServiceImpl.notifyCallStateToDMM(true);
    }

    /**
     * @brief test case for startWifiAaFromMd
     */
    @Test
    public void test_startWifiAaFromMd() throws RemoteException {
        mDeviceManagerServiceImpl.startWifiAaFromMd(12);
    }

    /**
     * @brief test case for getSupportedProfiles method.
     */
    @Test
    public void test_getSupportedProfiles() {
        mDeviceManagerServiceImpl.getSupportedProfiles(12);
    }

    /**
     * @brief test case for launchPhoneHmi method.
     */
    @Test
    public void test_launchPhoneHmi() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mDeviceManagerServiceImpl.getClass().getDeclaredMethod("launchPhoneHmi");
        method.setAccessible(true);
        setPrivateField("mContext", mContext);
        when(mContext.getApplicationContext()).thenReturn(mContext);
        PackageManager mPackageManager;
        mPackageManager = mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(mPackageManager);
        PowerMockito.doNothing().when(mContext).startActivity(any());
        method.invoke(mDeviceManagerServiceImpl);
    }

    /**
     * @brief test case for switchToHfp method.
     */
    @Test
    public void test_switchToHfp() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setPrivateField("mContext", mContext);
        when(mContext.getApplicationContext()).thenReturn(mContext);
        PackageManager mPackageManager;
        mPackageManager = mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(mPackageManager);
        PowerMockito.doNothing().when(mContext).startActivity(any());
        mDeviceManagerServiceImpl.switchToHfp(12);
    }

    /**
     * @brief test case for resetPairingProgressStatus method.
     */
    @Test
    public void test_resetPairingProgressStatus() throws RemoteException {
        mDeviceManagerServiceImpl.resetPairingProgressStatus();
    }

    /**
     * @brief test case for performClickNoMaxPaired method.
     */
    @Test
    public void test_performClickNoMaxPaired() throws RemoteException {
        mDeviceManagerServiceImpl.performClickNoMaxPaired("deviceId", true);
    }

    /**
     * @brief test case for performClickYesMaxPaired method.
     */
    @Test
    public void test_performClickYesMaxPaired() throws RemoteException {
        mDeviceManagerServiceImpl.performClickYesMaxPaired("deviceId", true);
    }

    /**
     * @brief test case for getActiveProjectionDeviceId method.
     */
    @Test
    public void test_getActiveProjectionDeviceId() throws RemoteException {
        mDeviceManagerServiceImpl.getActiveProjectionDeviceId();
    }

    /**
     * @brief test case for onWifiTurnedOn method.
     */
    @Test
    public void test_onWifiTurnedOn() throws RemoteException {
        mDeviceManagerServiceImpl.onWifiTurnedOn(23);
    }

    /**
     * @brief test case for stopActiveProjection method.
     */
    @Test
    public void test_stopActiveProjection() throws RemoteException {
        mDeviceManagerServiceImpl.stopActiveProjection();
    }

    /**
     * @brief test case for isProjectionActiveOrRequestOngoingForAnyDevice method.
     */
    @Test
    public void test_isProjectionActiveOrRequestOngoingForAnyDevice() throws RemoteException {
        mDeviceManagerServiceImpl.isProjectionActiveOrRequestOngoingForAnyDevice();
    }

    /**
     * @brief test case for isWirelessCpWifeModeSupportedDeviceActive method.
     */
    @Test
    public void test_isWirelessCpWifeModeSupportedDeviceActive() throws RemoteException {
        mDeviceManagerServiceImpl.isWirelessCpWifeModeSupportedDeviceActive();
    }

    /**
     * @brief test case for getCarplayFavortieStatus method.
     */
    @Test
    public void test_getCarplayFavortieStatus() throws RemoteException {
        mDeviceManagerServiceImpl.getCarplayFavortieStatus();
    }

    /**
     * @brief test case for getECallType method.
     */
    @Test
    public void test_getECallType() throws RemoteException {
        mDeviceManagerServiceImpl.getECallType();
    }

    /**
     * @brief test case for registerIntentFilters method.
     */
    @Test
    public void test_registerIntentFilters() throws RemoteException, NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mDeviceManagerServiceImpl.getClass()
                .getDeclaredMethod("registerIntentFilters");
        method.setAccessible(true);
        setPrivateField("mContext", mContext);
        method.invoke(mDeviceManagerServiceImpl);

    }

    /**
     * @brief test case to getDeviceDndStatus when deviceData is not null and dnd status is true.
     */
    @Test
    public void test_getDeviceDndStatus_deviceData_notNull_dndStatusTrue() throws RemoteException {
        DeviceData deviceData = new DeviceData();
        deviceData.setConnectionManagerDevId(10);
        deviceData.setDndStatus(true);
        when(mConnectionPolicyManager.getDeviceDataFromDevId(10)).thenReturn(deviceData);
        boolean dndStatus = mDeviceManagerServiceImpl.getDeviceDndStatus(10);
        Assert.assertEquals(true, dndStatus);
    }

    /**
     * @brief test case to getDeviceDndStatus when deviceData is not null and dnd status is false.
     */
    @Test
    public void test_getDeviceDndStatus_deviceData_notNull_dndStatusFalse() throws RemoteException {
        DeviceData deviceData = new DeviceData();
        deviceData.setConnectionManagerDevId(10);
        deviceData.setDndStatus(false);
        when(mConnectionPolicyManager.getDeviceDataFromDevId(10)).thenReturn(deviceData);
        boolean dndStatus = mDeviceManagerServiceImpl.getDeviceDndStatus(10);
        Assert.assertEquals(false, dndStatus);
    }

    /**
     * @brief test case to getDeviceDndStatus when deviceData is null.
     */
    @Test
    public void test_getDeviceDndStatus_deviceData_null() throws RemoteException {
        DeviceData deviceData = null;
        when(mConnectionPolicyManager.getDeviceDataFromDevId(10)).thenReturn(deviceData);
        boolean dndStatus = mDeviceManagerServiceImpl.getDeviceDndStatus(10);
        Assert.assertEquals(false, dndStatus);
    }
}
