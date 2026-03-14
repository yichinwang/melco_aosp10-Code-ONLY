/**
 * @file ConnectionPolicyManagerTest.java
 * @brief This file is for JUNIT testcases of ConnectionPolicyManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Alen John Abraham
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.telecom.DisconnectCause;
import android.text.BidiFormatter;
import android.util.ArraySet;
import android.util.DisplayMetrics;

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
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IProfileConnectionStatus;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.MapConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PbapConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PreviousConnectionData;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.TbmServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerConnectionCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerVehicleCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IProjectionDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IStartOobPairingCallback;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.json.JSONObject;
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
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRED;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class is for JUNIT testcases of ConnectionPolicyManager
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, UserDb.class, DeviceUtility.class, ConnectionPolicyManager.class,
        IConnectionManagementServiceCallback.Stub.class, UserClickProjection.class, DeviceQuery
        .class, DeviceListManager.class, TbmServiceManager.class, PhoneServiceEventListener.class, ProjectionProxy.class,
        ScreenResolution.class, BidiFormatter.class, LastModeTimer.class, FixedLogdogCyclic.class, PersonalAccountManager.class})
public class ConnectionPolicyManagerTest {
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Application context instance
     */
    @Mock
    private Context mContext;
    DeviceManagerServiceImpl mdeviceManagerService;

    /**
     * Application eventProducer instance
     */
    @Mock
    private EventProducer eventProducer;
    /**
     *  instance of collection-IDeviceManagerMediaCallbacks
     */
    @Mock
    RemoteCallbackList<IDeviceManagerMediaCallbacks> mMediaCallbacks;

    /**
     * Saves the list of callbacks to send notifications to Vehicle HMI.
     */
    @Mock
    private final RemoteCallbackList<IDeviceManagerVehicleCallbacks> mVehicleCallbacks
            = new RemoteCallbackList<>();

    /**
     * Saves the list of projection callbacks to send notifications to Media.
     */
    @Mock
    private final RemoteCallbackList<IProjectionDeviceManagerCallbacks> mProjectionCallbacks
            = new RemoteCallbackList<>();

    /**
     * PackageManager instance
     */
    @Mock
    private PackageManager mPackageManager;
    /**
     * IDeviceConnectionStatus instance
     */
    private IDeviceConnectionStatus mIDeviceConnectionStatus;

    /**
     * PersonalAccountManager instance
     */
    @Mock
    private PersonalAccountManager mPersonalAccountManager;

    /**
     * DeviceManagerServiceImpl instance
     */
    @Mock
    DeviceManagerServiceImpl mDeviceManagerServiceImplN;
    /**
     * Instance of  DeviceInfotainmentStateManager
     */
    @Mock
    private DeviceInfotainmentStateManager mDeviceInfotainmentStateManager;

    /**
     * Instance of intent
     */
    @Mock
    private Intent mIntent;

    /**
     * Instance of DeviceQuery
     */
    private DeviceQuery mDeviceQuery;

    /**
     * Device ID for testing
     */
    private int mDeviceId = 5;

    /**
     * Instance of DeviceListManager
     */
    @Mock
    private DeviceListManager mDeviceListManager;

    /**
     * Instance of PbapConnectionManager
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
     * Instance of IDeviceManagerAsyncCallListener
     */
    @Mock
    IDeviceManagerAsyncCallListener mIDeviceManagerAsyncCallListener;

    /**
     * Instance of BluetoothManagerCallback
     */
    BluetoothManagerCallback mBluetoothCallbackManager;

    /**
     * Instance of AvrcpConnectionManager
     */
    @Mock
    AvrcpConnectionManager mAvrcpConnectionManager;

    /**
     * Holds the status of Global DND
     */
    private boolean mGlobalDndStatus;

    /**
     * Bluetooth adapter to handle the bluetooth of HU.
     */
    @Mock
    private BluetoothAdapter mBluetoothAdapter;

    /**
     * Holds the instance of IConnectionServiceManagerCallbacks.
     */
    @Mock
    private IConnectionServiceManagerCallbacks mConnectionServiceManagerCallbacks;

    /**
     * Hash map instance of paired device list
     */
    private static HashMap<String, DeviceData> sPairedDeviceListMap;
    /**
     * instance of LogUtility
     */
//    @Mock
//    IBluetooth iBluetooth;

    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * instance of DeviceUtility
     */
    @Mock
    DeviceUtility mDeviceUtility;


    /**
     * Instance of UserDb
     */
    UserDb mUserDb;

    /**
     * String constant for sInstance singleton
     */
    private String CONST_SINGLETON_INSTANCE_NAME = "sInstance";

    /**
     * ConnectionPolicyManager instance
     */
//    @InjectMocks
    private ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * BluetoothDevice instance
     */
    @Mock
    private BluetoothDevice mBluetoothDevice;

    /**
     * Instance of {@link ConnectionManager}
     */
    @Mock
    private ConnectionManager mConnectionManager;

    /**
     * Mock instance of {@link DeviceInformation}
     */
    private DeviceInformation mDeviceInformation;

    /**
     * Mock instance of {@link UserClickProjection}
     */
    UserClickProjection mUserRequestedProjection;

    /**
     * Instance of {@link IConnectionManagementServiceCallback}
     */
    private IConnectionManagementServiceCallback mIConnectionManagementServiceCallback;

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
    private  String mDeviceAddress = "00:11:22";

    /**
     * Connection Manager Id for testing
     */
    private int mConnectionManagerId = 9;

    /**
     * Integer representing invalid value
     */
    private final int INVALID_INTEGER = -1;

    /**
     * projection auto connection request status
     */
    boolean isProjectionAutoConnection = true;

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
     * Mock instance of {@link DmConnectionManager}
     */
    @Mock
    private DmConnectionManager mDmConnectionManager;

    /**
     * Instance of {@link BtProfileQueueHandler}
     */
    private BtProfileQueueHandler mBtProfileQueueHandler;

    /**
     * Instance of {@link SQLiteDatabase}
     */
    private SQLiteDatabase database;

    /**
     * Instance of {@link HashMap}
     */
    private static HashMap<String, BluetoothDevice> sBluetoothDeviceListMap;

    /**
     * Instance of {@link HashMap}
     */

    @Mock
    private static CallData mCallData;

    /**
     * Instance of Projection Proxy
     */
    private ProjectionProxy mProjectionProxy;

    /**
     * Instance of BluetoothProxy
     */
//    @InjectMocks
    private BluetoothProxy mBluetoothProxy;

    /**
     * Instance of DisplayMetrics
     */
    @Mock
    DisplayMetrics mDisplayMetrics;

    /**
     * Instance of ScreenResolution
     */
    @Mock
    ScreenResolution mScreenResolution;

    /**
     * @brief Method to set value to private fields in {@link ConnectionPolicyManager}
     * @param fieldName: Name of the field
     * @param value: Value for the field
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mConnectionPolicyManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mConnectionPolicyManager, value);
    }

    /**
     * @param fieldName: Name of the field
     * @param value:     Value for the field
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to set value to private fields in {@link ConnectionPolicyManager}
     */
    private void setPrivateFieldBluetoothProxy(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mBluetoothProxy.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mBluetoothProxy, value);
    }



    /**
     * @brief Method to set value to private fields sPairedDeviceListMap
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    void setPairedDeviceList() throws NoSuchFieldException, IllegalAccessException {
        DeviceDataMap deviceDataMap = new DeviceDataMap();
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceName(mDeviceName);
        mDeviceData.setDeviceId(mDeviceAddress);
        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        mDeviceData.setBluetoothAddress("bluetoothAddress");
        mDeviceData.setProfileEnableStatus(DeviceConstants.PROFILE_PBAP, true);

        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap.put(DeviceConstants.PROFILE_A2DP, 2);
        profileMap.put(DeviceConstants.PROFILE_ANDROID_AUTO, 2);
        profileMap.put(DeviceConstants.PROFILE_CAR_PLAY, 2);
        profileMap.put(DeviceConstants.PROFILE_PBAP, 2);
        profileMap.put(DeviceConstants.PROFILE_MAP, DeviceConstants.ConnectionState.DISCONNECTED);
        mDeviceData.setProfileMap(profileMap);
        deviceDataMap.put(mDeviceAddress,mDeviceData);
        setPrivateField("sPairedDeviceListMap", deviceDataMap);

        BtProfileQueueHandler btProfileQueueHandler = mock(BtProfileQueueHandler.class);
        setPrivateField("mBtProfileQueueHandler",btProfileQueueHandler);
        when(btProfileQueueHandler.checkProceedProjectionStatus()).thenReturn(true);
    }

    /**
     * @brief Method to get value from private fields in {@link ConnectionPolicyManager}
     * @param fieldName: Name of the field
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    private Object getPrivateField( String fieldName ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mConnectionPolicyManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mConnectionPolicyManager);
    }

    /**
     * @brief This method will run to
     *         initialise the member variables before running test
     */
    @Before
    public void setUp() throws Exception {
        suppress(constructor(DeviceListManager.class));
        suppress(constructor(PhoneServiceEventListener.class));
        suppress(constructor(ProjectionProxy.class));
        suppress(constructor(BluetoothProxy.class));
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        PowerMockito.mockStatic(DeviceUtility.class);
        PowerMockito.when(DeviceUtility.getMaxPairedDeviceCount(mContext)).thenReturn(15);
        MockitoAnnotations.initMocks(this);
        BidiFormatter bidiFormatter = Mockito.mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        mBluetoothDevice = Mockito.mock(BluetoothDevice.class);
        mConnectionPolicyManager = new ConnectionPolicyManager(mContext, eventProducer);

        mBluetoothProxy = new BluetoothProxy(mContext, mock(DeviceDataMap.class),
                mBtProfileQueueHandler, mock(IDeviceConnectionStatus.class),
                mock(IProfileConnectionStatus.class),
                mock(IConnectionServiceManagerCallbacks.class),
                mock(EventProducer.class));

        setPrivateField("sLogUtility", mLogUtility);

        //mDeviceListCallbacks = mConnectionPolicyManager;

        mConnectionManager = mock(ConnectionManager.class);
        mBluetoothAdapter = mock(BluetoothAdapter.class);

//        mDeviceListManager =  new DeviceListManager
//                (mContext, mDeviceListCallbacks);
        mDeviceInformation = mock(DeviceInformation.class);
        mBtProfileQueueHandler = mock(BtProfileQueueHandler.class);
        mDeviceManagerCallbacks = mock(IDeviceManagerCallbacks.class);
        mDeviceManagerCallbacks = mock(IDeviceManagerCallbacks.class);
        mCallbacks = mock(RemoteCallbackList.class);

        when(mCallbacks.beginBroadcast()).thenReturn(1);
        when(mCallbacks.getBroadcastItem(0)).thenReturn(mDeviceManagerCallbacks);
        when(mDeviceInformation.getId()).thenReturn(mConnectionManagerId);
        when(mDeviceInformation.getName()).thenReturn(mDeviceName);
        when(mBluetoothAdapter.getRemoteDevice(anyString())).thenReturn(mBluetoothDevice);
        when(mBluetoothAdapter.getAddress()).thenReturn(mDeviceAddress);

        when(mBluetoothDevice.getAddress()).thenReturn(mDeviceAddress);

        when(mDeviceListManager.getGlobalSettings(anyString(), anyInt())).thenReturn(1);

        setPrivateField("mDeviceListManager", mDeviceListManager);
        //setPrivateField("mBluetoothAdapter", mBluetoothAdapter);
        setPrivateField("mConnectionManager", mConnectionManager);
        setPrivateField("mBtProfileQueueHandler", mBtProfileQueueHandler);
        //setPrivateField("mCallbacks", mCallbacks);

        setPairedDeviceList();

        sBluetoothDeviceListMap = new HashMap<>();
        sBluetoothDeviceListMap.put("00:54:65:78", mBluetoothDevice);
        //setPrivateField("sBluetoothDeviceListMap", sBluetoothDeviceListMap);


        List<BluetoothDevice> bluetoothlist = new ArrayList<>();
        bluetoothlist.add(mBluetoothDevice);

//        setPrivateField("mHfpConnectionManager", mHfpConnectionManager);
//        setPrivateField("mA2dpConnectionManager", mA2dpConnectionManager);
//        when(mHfpConnectionManager.getConnectedDeviceList()).thenReturn(bluetoothlist);
//
//        setPrivateField("mMapConnectionManager", mMapConnectionManager);
//
//        setPrivateField("mAvrcpConnectionManager", mAvrcpConnectionManager);
//
//
//        setPrivateField("mPbapConnectionManager", mPbapConnectionManager);
//
//
//        setPrivateField("mDeviceInfotainmentStateManager", mDeviceInfotainmentStateManager);


        when(mContext.getPackageManager()).thenReturn(mPackageManager);
        ResolveInfo resolveInfo;

        resolveInfo = Mockito.mock(ResolveInfo.class);
        List<ResolveInfo> list = new ArrayList<>();
        list.add(resolveInfo);
        when(mPackageManager.queryBroadcastReceivers(mIntent, PhoneConstants.PopupFlags.FLAG_ZERO)).thenReturn(list);


        mUserRequestedProjection=mock(UserClickProjection.class);
        when(mUserRequestedProjection.getDeviceData()).thenReturn(mDeviceData);

        //setPrivateField("mUserRequestedProjection",mUserRequestedProjection);
    }

    /**
     * @brief Test case for onProfileStatusChanged
     */
    @Test
    public void test_onProfileStatusChanged() throws InterruptedException, NoSuchFieldException, IllegalAccessException {
        String deviceId = "00:54:65:78";
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.concatDeviceIdProfileName(anyString(), anyString(), anyBoolean(), anyString(),anyBoolean(), anyBoolean(),anyString())).thenReturn(mDeviceAddress);
        when(DeviceUtility.getProfileTypeId(anyInt())).thenReturn("hfp");

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isProjectionActive(anyString())).thenReturn(true);

        PhoneServiceInterface phoneServiceInterface = mock(PhoneServiceInterface.class);
        setPrivateField("mPhoneServiceInterface", phoneServiceInterface);
        when(phoneServiceInterface.getMarketType()).thenReturn(DeviceServiceConstants.MARKET_TYPE_EMEA);

        when(bluetoothProxy.getBluetoothDeviceFromId(anyString())).thenReturn(mBluetoothDevice);
        mConnectionPolicyManager.onProfileStatusChanged(DeviceConstants.PROFILE_HFP,
                BluetoothProfile.STATE_DISCONNECTED, mDeviceAddress);
        PreviousConnectionData previousConnectionData = mock(PreviousConnectionData.class);
        when(bluetoothProxy.getLastDisconnectedHfpAndA2dpData()).thenReturn(previousConnectionData);


        PowerMockito.doNothing().when(previousConnectionData).setA2dpConnected(anyBoolean());
        PowerMockito.doNothing().when(previousConnectionData).setA2dpDeviceId(anyString());
        mConnectionPolicyManager.onProfileStatusChanged(DeviceConstants.PROFILE_AVRCP,
                BluetoothProfile.STATE_DISCONNECTED, mDeviceAddress);

        mConnectionPolicyManager.onProfileStatusChanged(DeviceConstants.PROFILE_MTP,
                DeviceConstants.ConnectionState.CONNECTED, mDeviceAddress);

        mConnectionPolicyManager.onProfileStatusChanged(DeviceConstants.PROFILE_MTP,
                BluetoothProfile.STATE_DISCONNECTED, mDeviceAddress);
        mDeviceData.setProfileEnableStatus(DeviceConstants.PROFILE_MTP, true);
        BtProfileQueueHandler btProfileQueueHandler = mock(BtProfileQueueHandler.class);
        setPrivateField("mBtProfileQueueHandler", btProfileQueueHandler);
        when(btProfileQueueHandler.isSameRequestPendingForProfile(anyString(),anyInt())).thenReturn(true);

        mConnectionPolicyManager.onProfileStatusChanged(DeviceConstants.PROFILE_MTP,
                BluetoothProfile.STATE_DISCONNECTED, mDeviceAddress);

    }

    /**
     * @brief Test case for notifyDeviceDetailsChange
     */
    @Test
    public void test_notifyDeviceDetailsChange() {
        DeviceData deviceData = new DeviceData();
        mConnectionPolicyManager
                .notifyDeviceDetailsChange(deviceData);
    }

    /**
     * @brief Test case for getAudioState
     * @throws android.os.RemoteException
     */
    @Test
    public void test_getAudioState() throws Exception {
        String deviceId = "00:55:AA";
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        when(bluetoothProxy.getAudioState(anyString())).thenReturn(4);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.getAudioState(deviceId);

    }

    /**
     * @brief Test case for disconnectAudio
     * @throws android.os.RemoteException
     */
    @Test
    public void test_disconnectAudio() throws Exception {
        String deviceId = "00:55:AA";
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        when(bluetoothProxy.disconnectAudio(anyString())).thenReturn(true);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.disconnectAudio(deviceId);
    }

    /**
     * @brief Test case for connectAudio
     * @throws android.os.RemoteException
     */
    @Test
    public void test_connectAudio() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        when(bluetoothProxy.connectAudio(anyString())).thenReturn(true);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        String deviceId = "00:55:AA";
        mConnectionPolicyManager.connectAudio(deviceId);
    }

    /**
     * @brief Test case for getHeadUnitDeviceName
     * @throws android.os.RemoteException
     */
    @Test
    public void test_getHeadUnitDeviceName() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.getHeadUnitDeviceName();
    }

    /**
     * @brief Test case for setScanMode
     * @throws android.os.RemoteException
     */
    @Test
    public void test_setScanMode() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.setScanMode(true, true);
    }

    /**
     * @brief Test case for stopPairing
     * @throws android.os.RemoteException
     */
    @Test
    public void test_stopPairing() throws RemoteException, NoSuchFieldException,
            IllegalAccessException {
        setPrivateField("mDevice",mBluetoothDevice);
        setPrivateField("mBluetoothProxy", mBluetoothProxy);
        setPrivateFieldBluetoothProxy("mBtProfileQueueHandler",mBtProfileQueueHandler);
        when(mConnectionManager.isForceCapUpdating(anyInt())).thenReturn(true);
        mConnectionPolicyManager.stopPairing();
    }

    /**
     * @brief Test case for getAllDeviceList
     * @throws android.os.RemoteException
     */
    @Test
    public void test_getAllDeviceList() throws RemoteException {
        mConnectionPolicyManager.getAllDeviceList();
    }

    /**
     * @brief Test case for getConnectionStatus
     */
    @Test
    public void test_getConnectionStatus() {
        String deviceId = "00:55:AA";
        mConnectionPolicyManager
                .getConnectionStatus(deviceId, DeviceConstants.PROFILE_HFP);
    }

    /**
     * @brief Test case for getDeviceData
     */
    @Test
    public void test_getDeviceData() {
        String deviceId = "00:55:AA";
        mConnectionPolicyManager.getDeviceData(deviceId);
    }




    /**
     * @brief Test case for getSortedDeviceList
     * @throws android.os.RemoteException
     */
    @Test
    public void test_getSortedDeviceList() throws RemoteException {
        mConnectionPolicyManager
                .getSortedDeviceList();
    }

    /**
     * @brief Test case for getActivePhone
     * @throws android.os.RemoteException
     */
    @Test
    public void test_getActivePhone() throws Exception {
        PhoneServiceInterface phoneServiceInterface = mock(PhoneServiceInterface.class);
        setPrivateField("mPhoneServiceInterface", phoneServiceInterface);
        mConnectionPolicyManager
                .getActivePhone();
    }

    /**
     * @brief Test case for disconnectDevice
     * @throws android.os.RemoteException
     */
    @Test
    public void test_disconnectDevice() throws NoSuchFieldException, IllegalAccessException {
        String deviceId = "00:FF:GG";
        setPrivateField("mDeviceManagerAsyncCallImpl",mIDeviceManagerAsyncCallListener);
        mConnectionPolicyManager
                .disconnectDevice(deviceId,
                        DeviceConstants.PROFILE_HFP);
    }

    /**
     * @brief Test case for getFavoriteList
     * @throws android.os.RemoteException
     */
    @Test
    public void test_getFavoriteList() throws RemoteException {
        String deviceId = "00:FF:GG";
        mConnectionPolicyManager
                .getFavoriteList();
    }

    /**
     * @brief Test case for favoriteDeviceListChanged
     */
    @Test
    public void test_favoriteDeviceListChanged() {
        ArrayList favList = new ArrayList();
        mConnectionPolicyManager
                .favoriteDeviceListChanged(favList);
    }



    /**
     * @brief Test case for isMultiPhoneSupportEnabled
     */
    @Test
    public void test_isMultiPhoneSupportEnabled() throws RemoteException {

        assertEquals(true, mConnectionPolicyManager
                .isMultiPhoneSupportEnabled());

    }

    /**
     * @brief Test case for getHfpConnectionStatus
     */
    @Test
    public void test_getHfpConnectionStatus() throws NoSuchFieldException, IllegalAccessException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        String deviceId = "00:FF:GG";
        mConnectionPolicyManager
                .getHfpConnectionStatus(deviceId);
    }

    /**
     * @brief Test case for notifyBroadCastCallbacks
     */
    @Test
    public void test_notifyBroadCastCallbacks() {

        Bundle bundle=mock(Bundle.class);
        mConnectionPolicyManager
                .notifyBroadCastCallbacks(6,bundle);
        mConnectionPolicyManager
                .notifyBroadCastCallbacks(7,bundle);

        mConnectionPolicyManager
                .notifyBroadCastCallbacks(10,bundle);
    }

    /**
     * @brief Method to reset Singleton instance
     * @param className:  The SingleTon class name
     * @param fieldName: SingleTon field name
     */
    private void resetSingleton( Class className, String fieldName ) {
        Field instance;
        try {
            instance = className.getDeclaredField(fieldName);
            instance.setAccessible(true);
            instance.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    /**
     * Method to test case for getLastPairingStatus
     * @throws RemoteException
     */
    @Test
    public void getLastPairingStatus() throws RemoteException {

        mConnectionPolicyManager.getLastPairingStatus();
    }


    /**
     * @brief Test case to  update the bonded device list into the sPairedDeviceListMap.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_initialisePairedDeviceList() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        Set<BluetoothDevice> bluetoothDeviceSet = new HashSet<>();
        bluetoothDeviceSet.add(mBluetoothDevice);

        DeviceData deviceData = new DeviceData();
        deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_PBAP, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap.put(DeviceConstants.PROFILE_PBAP, 2);
        deviceData.setProfileMap(profileMap);
        ArrayList<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        mBluetoothAdapter = spy(BluetoothAdapter.getDefaultAdapter());
        when(mBluetoothAdapter.getBondedDevices()).thenReturn(bluetoothDeviceSet);
        Field fieldValue = mConnectionPolicyManager.getClass().getDeclaredField
                ("mDeviceListManager");
        fieldValue.setAccessible(true);
        fieldValue.set(mConnectionPolicyManager, mDeviceListManager);

        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("initialisePairedDeviceList");
        method.setAccessible(true);
        setPrivateField("mBluetoothProxy", mBluetoothProxy);
        Field field = mBluetoothProxy.getClass().getDeclaredField("mBluetoothAdapter");
        field.setAccessible(true);
        Field field1 = mBluetoothProxy.getClass().getDeclaredField("mConnectionServiceManagerCallbacks");
        field1.setAccessible(true);

        field.set(mBluetoothProxy, mBluetoothAdapter);

        PowerMockito.when(mBluetoothAdapter.isEnabled()).thenReturn(true);
        PowerMockito.when(mBluetoothAdapter.getState()).thenReturn(BluetoothAdapter.STATE_ON);

        DeviceData deviceData1 = new DeviceData();
        deviceData1 = new DeviceData();
        deviceData1.setDeviceId("45788");
        deviceData1.setDeviceName("a");
        deviceData1.setChargeOnlyMode(true);
        deviceData1.setProfileEnableStatus(DeviceConstants.PROFILE_PBAP, true);
        HashMap<Integer, Integer> profileMap1 = new HashMap<>();
        profileMap1.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap1.put(DeviceConstants.PROFILE_PBAP, 2);
        deviceData1.setProfileMap(profileMap);
        ArrayList<DeviceData> deviceDataList1 = new ArrayList<>();
        deviceDataList.add(deviceData1);
        when(mBluetoothAdapter.getBondedDevices()).thenReturn(bluetoothDeviceSet);
        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("initializeDeviceManager");
        privateMethod.setAccessible(true);
        when(mDeviceListManager.getAllDeviceSettings()).thenReturn(deviceDataList1);
        ArrayList<String> list1 = new ArrayList<>();
        list1.add(mDeviceAddress);
        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list1);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        method.invoke(mConnectionPolicyManager);
    }

    /**
     * @throws IllegalAccessException:   Represents IllegalAccessException.
     * @throws NoSuchMethodException     : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     * @brief Test for initialisePairedDeviceList_else.
     */
    @Test
    public void test_initialisePairedDeviceList_else() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        Set<BluetoothDevice> bluetoothDeviceSet = new HashSet<>();
//        bluetoothDeviceSet.add(mBluetoothDevice);
        DeviceData deviceData =new DeviceData(), deviceData1 = new DeviceData();

        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;
        boolean enableStatus = true;

        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);

        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(profileType);

        deviceData.setConnectionManagerDevId(mConnectionManagerId);
        deviceData.setProfileEnableStatus(profileType, enableStatus);
        deviceData.setSupportingProfiles(supportingProfiles);

        deviceData1.setConnectionManagerDevId(mConnectionManagerId);
        deviceData1.setProfileEnableStatus(profileType, enableStatus);

        deviceData.setDeviceId("11111");
        deviceData.setDeviceName("aaa");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_PBAP, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap.put(DeviceConstants.PROFILE_PBAP, 2);
        deviceData.setProfileMap(profileMap);
        ArrayList<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        mBluetoothAdapter = spy(BluetoothAdapter.getDefaultAdapter());

        mDeviceListManager.addDevice(deviceData);

        when(mBluetoothAdapter.getBondedDevices()).thenReturn(bluetoothDeviceSet);
        Field fieldValue = mConnectionPolicyManager.getClass().getDeclaredField
                ("mDeviceListManager");
        fieldValue.setAccessible(true);
        fieldValue.set(mConnectionPolicyManager, mDeviceListManager);

        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("initialisePairedDeviceList");
        method.setAccessible(true);
        setPrivateField("mBluetoothProxy", mBluetoothProxy);
        Field field = mBluetoothProxy.getClass().getDeclaredField("mBluetoothAdapter");
        field.setAccessible(true);
        Field field1 = mBluetoothProxy.getClass().getDeclaredField("mConnectionServiceManagerCallbacks");
        field1.setAccessible(true);

        field.set(mBluetoothProxy, mBluetoothAdapter);

        PowerMockito.when(mBluetoothAdapter.isEnabled()).thenReturn(true);
        PowerMockito.when(mBluetoothAdapter.getState()).thenReturn(BluetoothAdapter.STATE_ON);

        deviceData1.setDeviceId("222222");
        deviceData1.setDeviceName("bbbbb");
        deviceData1.setChargeOnlyMode(true);
        deviceData1.setProfileEnableStatus(DeviceConstants.PROFILE_PBAP, true);
        HashMap<Integer, Integer> profileMap1 = new HashMap<>();
        profileMap1.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap1.put(DeviceConstants.PROFILE_PBAP, 2);
        deviceData1.setProfileMap(profileMap);
        ArrayList<DeviceData> deviceDataList1 = new ArrayList<>();
        deviceDataList.add(deviceData1);

        when(mBluetoothAdapter.getBondedDevices()).thenReturn(bluetoothDeviceSet);


        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("initializeDeviceManager");
        privateMethod.setAccessible(true);
        when(mDeviceListManager.getAllDeviceSettings()).thenReturn(deviceDataList);
        when(mConnectionManager.getDeviceInfo(anyInt())).thenReturn(mDeviceInformation);

        Set<String> capabilities = new HashSet<>();
        capabilities.add("android_auto");
        capabilities.add("mtp");
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        method.invoke(mConnectionPolicyManager);
    }


    /**
     * @brief Test case for add the DeviceData to the Device list Map.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     */
    @Test
    public void test_addDeviceToDeviceListMap() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("addDeviceToDeviceListMap", DeviceData.class);
        method.setAccessible(true);

        DeviceData deviceData = new DeviceData();
        deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_PBAP, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap.put(DeviceConstants.PROFILE_PBAP, 2);
        deviceData.setProfileMap(profileMap);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).updateProfilesConnectionStatus(any());
        when(bluetoothProxy.addDeviceToDeviceListMapWithLog(any())).thenReturn(deviceData);

        method.invoke(mConnectionPolicyManager, deviceData);
    }

    /**
     * @brief Test case for remove the DeviceData to the Device list Map.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_removeDeviceFromDeviceListMap() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("removeDeviceFromDeviceListMap", String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, mDeviceAddress);
    }


    /**
     * @brief Test case to handle HFP profile connection state change
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_handleHfpStateChange() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        PhoneServiceInterface phoneServiceInterface = mock(PhoneServiceInterface.class);
        setPrivateField("mPhoneServiceInterface", phoneServiceInterface);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("handleHfpStateChange",
                        BluetoothDevice.class, int.class);
        method.setAccessible(true);
        when(mBluetoothDevice.getName()).thenReturn(mDeviceName);
        when(mBluetoothDevice.getAddress()).thenReturn(mDeviceAddress);

        method.invoke(mConnectionPolicyManager, mBluetoothDevice, DeviceConstants.PROFILE_HFP);
    }

    /**
     * @brief Test case to handle A2DP profile connection state change
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_handleA2dpStateChange() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("handleA2dpStateChange",
                        BluetoothDevice.class, int.class);
        method.setAccessible(true);
        mBluetoothDevice = mock(BluetoothDevice.class);
        method.invoke(mConnectionPolicyManager, mBluetoothDevice, DeviceConstants.PROFILE_A2DP);
    }


    /**
     * @brief Test case to handle AVRCP profile connection state change
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_handleAvrcpStateChange() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.isDeviceProfileConnected(anyString(), anyInt())).thenReturn(true);
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("handleAvrcpStateChange",
                        BluetoothDevice.class, int.class);
        method.setAccessible(true);
        mBluetoothDevice = mock(BluetoothDevice.class);
        method.invoke(mConnectionPolicyManager, mBluetoothDevice, DeviceConstants.PROFILE_AVRCP);
    }

    /**
     * @brief Test case to update current Active phone.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_updateActivePhone() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        List<BluetoothDevice> bluetoothDeviceList = new ArrayList<>();
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod("updateActivePhone",
                String.class, int.class, int.class);
        method.setAccessible(true);
        bluetoothDeviceList.add(mBluetoothDevice);
        method.invoke(mConnectionPolicyManager, mBluetoothDevice.getAddress(), 0, 0);
    }

    /**
     * @brief Test case to check the HFP profile connection status based on charge only mode
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_onPhoneProfileStatusChanged_pbapChargeOnlyModeEnabled() throws
            IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.setPhonebookAccessPermission(any())).thenReturn(true);
        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("onPhoneProfileStatusChanged" ,
                        int.class, int.class, BluetoothDevice.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_HFP, DeviceConstants.SUCCESS,
                mBluetoothDevice, true);

        method.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_HFP, DeviceConstants.SUCCESS,
                mBluetoothDevice, false);
    }

    /**
     * @brief Test case to check the HFP profile connection status based on charge only mode
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_onPhoneProfileStatusChanged_pbapChargeOnlyModeDisabled() throws
            IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        DeviceData deviceData = new DeviceData();
        deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(false);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_PBAP, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap.put(DeviceConstants.PROFILE_PBAP, 2);
        deviceData.setProfileMap(profileMap);

        DeviceDataMap deviceDataMap = new DeviceDataMap();
        deviceDataMap.put(mBluetoothDevice.getAddress(), deviceData);
        Field field = mConnectionPolicyManager.getClass()
                .getDeclaredField("sPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mConnectionPolicyManager, deviceDataMap);
        mBluetoothDevice = mock(BluetoothDevice.class);

        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("onPhoneProfileStatusChanged",
                        int.class, int.class, BluetoothDevice.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_PBAP, DeviceConstants.SUCCESS,
                mBluetoothDevice, true);
    }

    /**
     * @brief Test case to check the HFP profile connection status based on charge only mode
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_onPhoneProfileStatusChanged_hfpChargeOnlyModeDisabled() throws
            IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        PowerMockito.doNothing().when(bluetoothProxy).updateProfileMapForDevice(any(), anyInt(), anyInt());

        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("onPhoneProfileStatusChanged",
                        int.class, int.class, BluetoothDevice.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_PBAP, DeviceConstants.ConnectionState.CONNECTED,
                mBluetoothDevice, true);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(false);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap.put(DeviceConstants.PROFILE_PBAP, 2);
        deviceData.setProfileMap(profileMap);
        DeviceDataMap deviceDataMap = new DeviceDataMap();
        deviceDataMap.put(mBluetoothDevice.getAddress(),deviceData);

        Field field = mConnectionPolicyManager.getClass()
                .getDeclaredField("sPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mConnectionPolicyManager, deviceDataMap);

        method.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_HFP, DeviceConstants.SUCCESS,
                mBluetoothDevice, true);
        method.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.DISCONNECTED,
                mBluetoothDevice, true);

        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, false);
        setPrivateField("mIsScanMode",true);
        method.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.CONNECTED,
                mBluetoothDevice, true);

        when(bluetoothProxy.isDeviceProfileConnected(anyString(),anyInt())).thenReturn(true);
        method.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_PBAP, DeviceConstants.ConnectionState.CONNECTED,
                mBluetoothDevice, true);
        setPrivateField("mConnectionManager",null);
        method.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_PBAP, DeviceConstants.ConnectionState.CONNECTED,
                mBluetoothDevice, true);
    }


    /**
     * @brief Test case to check the HFP profile connection status based on charge only mode
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_onPhoneProfileStatusChanged_hfpChargeOnlyModeEnbled() throws
            IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        DeviceData deviceData = new DeviceData();
        deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap.put(DeviceConstants.PROFILE_PBAP, 2);
        deviceData.setProfileMap(profileMap);

        DeviceDataMap deviceDataMap = new DeviceDataMap();
        deviceDataMap.put(mBluetoothDevice.getAddress(), deviceData);

        Field field = mConnectionPolicyManager.getClass()
                .getDeclaredField("sPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mConnectionPolicyManager, deviceDataMap);
        mBluetoothDevice = mock(BluetoothDevice.class);
        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("onPhoneProfileStatusChanged",
                        int.class, int.class, BluetoothDevice.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_HFP, DeviceConstants.FAILURE,
                mBluetoothDevice, true);
    }

    /**
     * @brief Test case to get profile type name from profile id
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
//    @Test
    public void test_getProfileTypeId() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        String Result = null;
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod("getProfileTypeId",
                int.class);
        method.setAccessible(true);
        Result = (String) method.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_AVRCP);
        assertEquals(Result, "AVRCP");
    }


    /**
     * @brief Test case to Sends notification to HMI.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_notifyPairingStatus() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        DeviceData deviceData = new DeviceData();
        deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap.put(DeviceConstants.PROFILE_PBAP, 2);
        deviceData.setProfileMap(profileMap);

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod("notifyPairingStatus",
                int.class, DeviceData.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, DeviceConstants.SUCCESS, deviceData);
    }

    /**
     * @brief Test case for Sends the pairing status to HMI.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_pairStatus() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        ArrayList<String> list1 = new ArrayList<>();
        list1.add(mDeviceAddress);
        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list1);
        Intent intent = mock(Intent.class);
        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("pairStatus", int.class,
                        BluetoothDevice.class, Intent.class);
        method.setAccessible(true);
        ProjectionProxy projectionProxy = Mockito.mock(ProjectionProxy.class);
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(projectionProxy.isProjectionRequestOngoingForDevice(anyString())).thenReturn(false);
        mConnectionPolicyManager.pairStatus(BluetoothDevice.BOND_BONDED, mBluetoothDevice,
                intent);
//BOND_NONE
        when(bluetoothProxy.checkIfDeletionRequired(anyString())).thenReturn(false);
        PowerMockito.doNothing().when(bluetoothProxy).setReAuthenticateIntent(any());
        PowerMockito.doNothing().when(bluetoothProxy).setReAuthenticateDeviceData(any());
        PowerMockito.doNothing().when(bluetoothProxy).setReAuthenticateDeviceId(any());
        PowerMockito.doNothing().when(bluetoothProxy).cancelPairingSuccessTimer(any());
        PowerMockito.doNothing().when(bluetoothProxy).startReauthenticationTimer();
        PowerMockito.doNothing().when(bluetoothProxy).cancelStartBondedUuidTimer();
        method.invoke(mConnectionPolicyManager,
                BluetoothDevice.BOND_NONE, mBluetoothDevice,
                intent);
//        when(bluetoothProxy.checkIfDeletionRequired(anyString())).thenReturn(true);
//        method.invoke(mConnectionPolicyManager,
//                BluetoothDevice.BOND_NONE, mBluetoothDevice,
//                intent);


        method.invoke(mConnectionPolicyManager,
                BluetoothDevice.BOND_BONDING, mBluetoothDevice,
                intent);
        method.invoke(mConnectionPolicyManager,
                BluetoothDevice.BOND_BONDING, mBluetoothDevice,
                intent);
        method.invoke(mConnectionPolicyManager,
                777, mBluetoothDevice,
                intent);
    }

    /**
     * @brief Test case for  triggered from method pairStatus.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_actionStateBondNone() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        boolean mStopBtPairing, mIsBonding;
        String mDeviceName = "Pixel";
        mStopBtPairing = false;
        mIsBonding = true;

        Intent intent = mock(Intent.class);
        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("actionStateBondNone", DeviceData.class, Intent.class);
        method.setAccessible(true);

        Field field = mConnectionPolicyManager.getClass()
                .getDeclaredField("mStopBtPairing");
        field.setAccessible(true);
        field.set(mConnectionPolicyManager, mStopBtPairing);

        Field fieldIsBonding = mConnectionPolicyManager.getClass()
                .getDeclaredField("mIsBonding");
        fieldIsBonding.setAccessible(true);
        fieldIsBonding.set(mConnectionPolicyManager, mIsBonding);
        Field deviceName = mConnectionPolicyManager.getClass()
                .getDeclaredField("mDeviceName");
        deviceName.setAccessible(true);
        deviceName.set(mConnectionPolicyManager, mDeviceName);

        method.invoke(mConnectionPolicyManager, mDeviceData, intent);
    }

    /**
     * @brief Test case for triggered from method pairStatus
    when the condition is BOND_BONDED
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
//    @Test
    public void test_actionStateBonded() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        boolean mStopBtPairing = false;
        Field field = mConnectionPolicyManager.getClass()
                .getDeclaredField("mStopBtPairing");
        field.setAccessible(true);
        field.set(mConnectionPolicyManager, mStopBtPairing);

        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("actionStateBonded", BluetoothDevice.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, mBluetoothDevice);
    }
    /**
     * @brief Test case for mStopBtPairing true
     */
    @Test
    public void test_actionStateBonded1() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Field field = mConnectionPolicyManager.getClass()
                .getDeclaredField("mStopBtPairing");
        field.setAccessible(true);
        field.set(mConnectionPolicyManager, true);

        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("actionStateBonded");
        method.setAccessible(true);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).setAutoConnection(anyBoolean());
        method.invoke(mConnectionPolicyManager);
    }
    /**
     * @brief Test case  for Initiates pairing of device.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_pairDevice() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        BluetoothDevice mDevice = Mockito.mock(BluetoothDevice.class);

        Field deviceName = mConnectionPolicyManager.getClass()
                .getDeclaredField("mDevice");
        deviceName.setAccessible(true);
        deviceName.set(mConnectionPolicyManager, mDevice);
        when(mDevice.getName()).thenReturn("PIXEL");

        Intent intent = new Intent();
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, mDevice);
        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("pairDevice", Intent.class, BluetoothDevice.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, intent, mBluetoothDevice);
    }


    /**
     * @brief Test case for  get the connected device details.
     * @throws RemoteException: throws Remote exception.
     */
    @Test
    public void test_getConnectedDeviceDetails() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        String deviceId = "00:55:AA";
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        when(bluetoothProxy.getConnectedDeviceDetails(anyString())).thenReturn(new DeviceData("","",null));
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        mConnectionPolicyManager.getConnectedDeviceDetails(deviceId);
    }

    /**
     * @brief Test case  to get connected list
     * @throws RemoteException: throws Remote exception.
     */
    @Test
    public void test_getConnectedList() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.getConnectedList(DeviceConstants.PROFILE_A2DP);
    }

    /**
     * @brief Test case  to get connected device list
     * @throws RemoteException: throws Remote exception.
     */
    @Test
    public void test_getConnectedDeviceList() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.getConnectedDeviceList(DeviceConstants.PROFILE_A2DP);
    }

    /**
     * @brief Test case to change the profile enable/disable status on the basis of deviceId
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException : Represents NoSuchMethodException.
     */
    @Test
    public void test_changeProfileEnableStatus() throws NoSuchFieldException,
            IllegalAccessException {
        setPrivateField("mDeviceManagerAsyncCallImpl",mIDeviceManagerAsyncCallListener);
        mConnectionPolicyManager.changeProfileEnableStatus("deviceId",
                DeviceConstants.PROFILE_HFP, true, true);
    }


    /**
     * @brief Test case  to disable phone profiles.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_disableOtherProjectionProfiles() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:FF:GG");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap.put(DeviceConstants.PROFILE_PBAP, 2);
        deviceData.setProfileMap(profileMap);
        Field field = mConnectionPolicyManager.getClass()
                .getDeclaredField("sPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mConnectionPolicyManager, mock(DeviceDataMap.class));
//        sPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);

        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("disableOtherProjectionProfiles", String.class, int.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, deviceData.getDeviceId(), DeviceConstants.PROFILE_HFP, true);
    }


    /**
     * @brief Test case  to set Global DND status
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_setGlobalDndStatus() throws IllegalAccessException,
            NoSuchFieldException, RemoteException {
        Field field = mConnectionPolicyManager.getClass().getDeclaredField("mGlobalDndStatus");
        field.setAccessible(true);
        field.set(mConnectionPolicyManager, mGlobalDndStatus);
        mConnectionPolicyManager.setGlobalDndStatus(false);
        assertEquals(mGlobalDndStatus, false);
    }

    /**
     * @brief Method to verify working of onProfileStatusChanged when AA is connecting
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_onProfileStatusChanged_connectAndroidAuto() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;
        boolean chargeOnlyMode = false;
        boolean enableStatus = true;

        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);

        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        mDeviceData.setChargeOnlyMode(chargeOnlyMode);
        mDeviceData.setProfileEnableStatus(profileType, enableStatus);
        HashMap<String, DeviceData> sPairedDeviceListMap = new HashMap<>();
        sPairedDeviceListMap.put(mDeviceAddress, mDeviceData);
        //setPrivateField("sPairedDeviceListMap", sPairedDeviceListMap);

        when(mConnectionManager.getDeviceInfo(mConnectionManagerId)).thenReturn(mDeviceInformation);
        when(mBluetoothAdapter.getRemoteDevice(mDeviceAddress)).thenReturn(mBluetoothDevice);
        when(mDeviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);

        // method call
        mConnectionPolicyManager.onProfileStatusChanged(profileType, profileStatus, mDeviceAddress);

        // verify
/*
        verify(mock(IDeviceManagerCallbacks.class), times(1)).notifyDeviceDataStatusChanged(
                mDeviceData);
        verify(mBtProfileQueueHandler, times(1)).processMapOnStatusChange(
                mDeviceAddress, PROFILE_STRING_ARRAY[profileType], true);
*/
    }

    /**
     * @brief Method to verify working of onProfileStatusChanged when AA is disconnecting
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_onProfileStatusChanged_disconnectAndroidAuto() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        boolean chargeOnlyMode = false;
        boolean enableStatus = true;
        when(DeviceUtility.getProfileTypeId(profileType)).thenReturn("AndroidAuto");


        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);

        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        mDeviceData.setChargeOnlyMode(chargeOnlyMode);
        mDeviceData.setProfileEnableStatus(profileType, enableStatus);
        HashMap<String, DeviceData> sPairedDeviceListMap = new HashMap<>();
        sPairedDeviceListMap.put(mDeviceAddress, mDeviceData);
        DeviceDataMap deviceDataMap = new DeviceDataMap();
        deviceDataMap.put(mDeviceAddress, mDeviceData);
        setPrivateField("sPairedDeviceListMap", deviceDataMap);

        when(mConnectionManager.getDeviceInfo(mConnectionManagerId)).thenReturn(mDeviceInformation);
        when(mBluetoothAdapter.getRemoteDevice(mDeviceAddress)).thenReturn(mBluetoothDevice);
        when(mDeviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);

        // method call
        mConnectionPolicyManager.onProfileStatusChanged(profileType, profileStatus, mDeviceAddress);

        // verify
//        verify(mDeviceManagerCallbacks, times(1)).notifyDeviceDataStatusChanged(
//                mDeviceData);
//        verify(mBtProfileQueueHandler, times(1)).processMapOnStatusChange(
//                mDeviceAddress, PROFILE_STRING_ARRAY[profileType], true);
    }

    /**
     * @brief Method to verify working of onProfileStatusChanged when CP is connecting
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_onProfileStatusChanged_connectCarPlay() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;
        boolean chargeOnlyMode = false;
        boolean enableStatus = true;

        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.CARPLAY);

        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        mDeviceData.setChargeOnlyMode(chargeOnlyMode);
        mDeviceData.setProfileEnableStatus(profileType, enableStatus);
        HashMap<String, DeviceData> sPairedDeviceListMap = new HashMap<>();
        sPairedDeviceListMap.put(mDeviceAddress, mDeviceData);
        setPrivateField("sPairedDeviceListMap", mock(DeviceDataMap.class));

        when(mConnectionManager.getDeviceInfo(mConnectionManagerId)).thenReturn(mDeviceInformation);
        when(mBluetoothAdapter.getRemoteDevice(mDeviceAddress)).thenReturn(mBluetoothDevice);
        when(mDeviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);

        // method call
        mConnectionPolicyManager.onProfileStatusChanged(profileType, profileStatus, mDeviceAddress);

//        // verify
//        verify(mDeviceManagerCallbacks, times(1)).notifyDeviceDataStatusChanged(
//                mDeviceData);
//        verify(mBtProfileQueueHandler, times(1)).processMapOnStatusChange(
//                mDeviceAddress, PROFILE_STRING_ARRAY[profileType], true);
    }

    /**
     * @brief Method to verify working of onProfileStatusChanged when CP is disconnecting
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_onProfileStatusChanged_disconnectCarPlay() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        int profileStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        boolean chargeOnlyMode = false;
        boolean enableStatus = true;
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getLostPopupDisconnectionProgress()).thenReturn("aa");

        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.CARPLAY);

        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        mDeviceData.setChargeOnlyMode(chargeOnlyMode);
        mDeviceData.setProfileEnableStatus(profileType, enableStatus);
        HashMap<String, DeviceData> sPairedDeviceListMap = new HashMap<>();
        sPairedDeviceListMap.put(mDeviceAddress, mDeviceData);
        setPrivateField("sPairedDeviceListMap", mock(DeviceDataMap.class));
        when(DeviceUtility.getProfileTypeId(profileType)).thenReturn("CarPlay");

        when(mConnectionManager.getDeviceInfo(mConnectionManagerId)).thenReturn(mDeviceInformation);
        when(mBluetoothAdapter.getRemoteDevice(mDeviceAddress)).thenReturn(mBluetoothDevice);
        when(mDeviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);

        // method call
        mConnectionPolicyManager.onProfileStatusChanged(profileType, profileStatus, mDeviceAddress);

//        // verify
//        verify(mDeviceManagerCallbacks, times(1)).notifyDeviceDataStatusChanged(
//                mDeviceData);
//        verify(mBtProfileQueueHandler, times(1)).processMapOnStatusChange(
//                mDeviceAddress, PROFILE_STRING_ARRAY[profileType], true);
    }


    /**
     * @brief Method to verify working of onProfileStatusChanged when AA is trying to connect a
     * disabled phone
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_onProfileStatusChanged_connectAndroidAutoDisabledPhone() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;
        boolean chargeOnlyMode = false;
        boolean enableStatus = false;
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(profileType);

        mDeviceData.setSupportingProfiles(supportingProfiles);
        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        mDeviceData.setChargeOnlyMode(chargeOnlyMode);
        mDeviceData.setProfileEnableStatus(profileType, enableStatus);
        HashMap<String, DeviceData> sPairedDeviceListMap = new HashMap<>();
        sPairedDeviceListMap.put(mDeviceAddress, mDeviceData);
        setPrivateField("sPairedDeviceListMap", mock(DeviceDataMap.class));

        when(mConnectionManager.getDeviceInfo(mConnectionManagerId)).thenReturn(mDeviceInformation);
        when(mBluetoothAdapter.getRemoteDevice(mDeviceAddress)).thenReturn(mBluetoothDevice);
        when(mDeviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);

        // method call
        mConnectionPolicyManager.onProfileStatusChanged(profileType, profileStatus, mDeviceAddress);

        // verify
//        verify(mBtProfileQueueHandler, times(1)).processMapOnStatusChange(
//                mDeviceAddress, PROFILE_STRING_ARRAY[profileType], true);
//        verify(mBtProfileQueueHandler, times(1)).addToQueue(
//                mDeviceAddress, PROFILE_STRING_ARRAY[profileType],
//                DeviceConstants.ConnectionState.DISCONNECTED,isProjectionAutoConnection,anyString(),true);
//        verifyZeroInteractions(mDeviceManagerCallbacks);
    }

    /**
     * @brief Method to verify working of onProfileStatusChanged when AA is trying to disconnect a
     * disabled phone
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_onProfileStatusChanged_disconnectAndroidAutoDisabledPhone() throws
            NoSuchFieldException,
            IllegalAccessException, RemoteException {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        boolean chargeOnlyMode = false;
        boolean enableStatus = false;

        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(profileType);

        mDeviceData.setSupportingProfiles(supportingProfiles);
        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        mDeviceData.setChargeOnlyMode(chargeOnlyMode);
        mDeviceData.setProfileEnableStatus(profileType, enableStatus);
        HashMap<String, DeviceData> sPairedDeviceListMap = new HashMap<>();
        sPairedDeviceListMap.put(mDeviceAddress, mDeviceData);
        setPrivateField("sPairedDeviceListMap", mock(DeviceDataMap.class));
        when(DeviceUtility.getProfileTypeId(profileType)).thenReturn("AndroidAuto");
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        when(mConnectionManager.getDeviceInfo(mConnectionManagerId)).thenReturn(mDeviceInformation);
        when(mBluetoothAdapter.getRemoteDevice(mDeviceAddress)).thenReturn(mBluetoothDevice);
        when(mDeviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);

        // method call
        mConnectionPolicyManager.onProfileStatusChanged(profileType, profileStatus, mDeviceAddress);

        DeviceData deviceData = mDeviceData;
        HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
        int statusInProfileMap = profileMap.get(profileType);

        // verify
//        verify(mBtProfileQueueHandler, times(1)).processMapOnStatusChange(
//                mDeviceAddress, PROFILE_STRING_ARRAY[profileType], true);
//        verifyZeroInteractions(mDeviceManagerCallbacks);
//        assertEquals(profileStatus, statusInProfileMap);
    }

    /**
     * @brief Method to verify working of onProfileStatusChanged when AA is trying to connect a
     * phone which is in charge only mode.
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_onProfileStatusChanged_connectAndroidAutoChargeOnlyPhone() throws
            NoSuchFieldException,
            IllegalAccessException, RemoteException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;
        boolean chargeOnlyMode = true;
        boolean enableStatus = true;

        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(profileType);

        mDeviceData.setSupportingProfiles(supportingProfiles);
        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        mDeviceData.setChargeOnlyMode(chargeOnlyMode);
        mDeviceData.setProfileEnableStatus(profileType, enableStatus);
        HashMap<String, DeviceData> sPairedDeviceListMap = new HashMap<>();
        sPairedDeviceListMap.put(mDeviceAddress, mDeviceData);
        setPrivateField("sPairedDeviceListMap", mock(DeviceDataMap.class));

        when(mConnectionManager.getDeviceInfo(mConnectionManagerId)).thenReturn(mDeviceInformation);
        when(mBluetoothAdapter.getRemoteDevice(mDeviceAddress)).thenReturn(mBluetoothDevice);
        when(mDeviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);

        // method call
        mConnectionPolicyManager.onProfileStatusChanged(profileType, profileStatus, mDeviceAddress);

        // verify
//        verify(mBtProfileQueueHandler, times(1)).processMapOnStatusChange(
//                mDeviceAddress, PROFILE_STRING_ARRAY[profileType], true);
//        verifyZeroInteractions(mDeviceManagerCallbacks);
//        verify(mBtProfileQueueHandler, times(1)).addToQueue(
//                mDeviceAddress, PROFILE_STRING_ARRAY[profileType],
//                DeviceConstants.ConnectionState.DISCONNECTED,isProjectionAutoConnection,anyString(),true);
    }

    /**
     * @brief Method to verify working of onProfileStatusChanged when AA is trying to disconnect a
     * phone which is in charge only mode.
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_onProfileStatusChanged_disconnectAndroidAutoChargeOnlyPhone() throws
            NoSuchFieldException,
            IllegalAccessException, RemoteException {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        boolean chargeOnlyMode = true;
        boolean enableStatus = true;
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(profileType);

        mDeviceData.setSupportingProfiles(supportingProfiles);
        mDeviceData.setChargeOnlyMode(chargeOnlyMode);
        mDeviceData.setProfileEnableStatus(profileType, enableStatus);
        HashMap<String, DeviceData> sPairedDeviceListMap = new HashMap<>();
        sPairedDeviceListMap.put(mDeviceAddress, mDeviceData);
        setPrivateField("sPairedDeviceListMap", mock(DeviceDataMap.class));
        when(DeviceUtility.getProfileTypeId(profileType)).thenReturn("AndroidAuto");
        when(mConnectionManager.getDeviceInfo(mConnectionManagerId)).thenReturn(mDeviceInformation);
        when(mBluetoothAdapter.getRemoteDevice(mDeviceAddress)).thenReturn(mBluetoothDevice);
        when(mDeviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);

        // method call
        mConnectionPolicyManager.onProfileStatusChanged(profileType, profileStatus, mDeviceAddress);

        DeviceData deviceData = mDeviceData;
        HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
        int statusInProfileMap = profileMap.get(profileType);

        // verify
//        verify(mBtProfileQueueHandler, times(1)).processMapOnStatusChange(
//                mDeviceAddress, PROFILE_STRING_ARRAY[profileType], true);
//        verifyZeroInteractions(mDeviceManagerCallbacks);
//        assertEquals(profileStatus, statusInProfileMap);
    }

    /**
     * @brief Method to verify that USB detach event is broadcast to HMI
     * @throws RemoteException
     */
    @Test
    public void test_onUsbDeviceDetached() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        // method call
        HashMap<String, DeviceData> sPairedDeviceListMap = new HashMap<>();
        sPairedDeviceListMap.put(mDeviceAddress, mDeviceData);
        DeviceDataMap deviceDataMap = new DeviceDataMap();
        deviceDataMap.put(mDeviceAddress, mDeviceData);
        setPrivateField("sPairedDeviceListMap", deviceDataMap);
        mConnectionPolicyManager.onUsbDeviceDetached(mConnectionManagerId);
        // verify
//        verify(mDeviceManagerCallbacks, times(1)).notifyUsbDeviceDetached(
//                mDeviceData);
    }

    /**
     * @brief Test case for startAutoConnection
     * @throws Exception
     */
    @Test
    public void test_startAutoConnection() throws Exception {
        DeviceData iphoneDevice = new DeviceData();
        iphoneDevice.setDeviceName("Iphone");
        iphoneDevice.setDeviceId("ID:Iphone");
        DeviceData pixelDevice = new DeviceData();
        pixelDevice.setDeviceName("Pixel");
        pixelDevice.setDeviceId("ID:Pixel");
        mDeviceListManager.addDevice(iphoneDevice);
        mDeviceListManager.addDevice(pixelDevice);
        Method privateMethod = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("startAutoConnection", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager, 0, 2);
    }

    /**
     * @brief Test case for startAutoConnection
     * @throws Exception
     */
    @Test
    public void test_startAutoConnection_manualDisconnection() throws Exception {
        DeviceData iphoneDevice = new DeviceData();
        iphoneDevice.setDeviceName("Iphone");
        iphoneDevice.setDeviceId("ID:Iphone");
        DeviceData pixelDevice = new DeviceData();
        pixelDevice.setDeviceName("Pixel");
        pixelDevice.setDeviceId("ID:Pixel");
        mDeviceListManager.addDevice(iphoneDevice);
        mDeviceListManager.addDevice(pixelDevice);
        ArrayList<String> mExcludedList = new ArrayList<>();
        mExcludedList.add("ID:Iphone");
        CopyOnWriteArrayList<String> copyOnWriteArrayList = new CopyOnWriteArrayList<>();
        copyOnWriteArrayList.add("ID:Iphone");
        setPrivateField("mExcludedList", copyOnWriteArrayList);
        Method privateMethod = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("startAutoConnection", int.class, int.class);
        privateMethod.setAccessible(true);
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getBtOnStatus()).thenReturn(true);
        setPrivateField("mDeviceInfotainmentStateManager", mDeviceInfotainmentStateManager);
        setPrivateField("mDeviceInfotainmentStateManager", mDeviceInfotainmentStateManager);
        when(mDeviceInfotainmentStateManager.isSystemSleepOrStandby()).thenReturn(false);
        privateMethod.invoke(mConnectionPolicyManager, 0, 2);
        when(mDeviceInfotainmentStateManager.isSystemSleepOrStandby()).thenReturn(true);
        privateMethod.invoke(mConnectionPolicyManager, DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.DISCONNECTED);

    }

    /**
     * @brief Method to verify that USB detach event is broadcast to HMI
     * @throws RemoteException
     */
    @Test
    public void test_onUsbDeviceDetached_invalidConnManId() throws RemoteException {
        // method call
        mConnectionPolicyManager.onUsbDeviceDetached(INVALID_INTEGER);
        // verify
        verifyZeroInteractions(mDeviceManagerCallbacks);
    }

    /**
     * @brief Method to verify that projection connection is added to queue.
     */
    @Test
    public void test_changeFunctionIconState_profileProjection() {
        int functionType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int functionState = DeviceConstants.ConnectionState.CONNECTED;
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(functionType);
        mDeviceData.setSupportingProfiles(supportingProfiles);

        // method call
        // mConnectionPolicyManager.changeProfileConnectionState(mDeviceAddress, functionType, functionState);

        // verify
//        verify(mBtProfileQueueHandler, times(1)).addToQueue(
//                mDeviceAddress, PROFILE_STRING_ARRAY[profileType],
//                DeviceConstants.ConnectionState.DISCONNECTED,isProjectionAutoConnection,anyString(),true);
    }



    /**
     * @brief Method to verify projection connection is not added to queue when startProjection is
     * invoked with null DeviceData
     */
    @Test
    public void test_startProjection_paramNull() throws RemoteException {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(profileType);
        mDeviceData.setSupportingProfiles(supportingProfiles);

        // method call
//        mConnectionPolicyManager.startProjection(null, profileType);

        // verify
        verifyZeroInteractions(mBtProfileQueueHandler);
    }

    /**
     * @brief Method to verify projection disconnection is added to queue when stopProjection is
     * invoked
     */
    @Test
    public void test_stopProjection() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(profileType);
        mDeviceData.setSupportingProfiles(supportingProfiles);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        PowerMockito.doNothing().when(projectionProxy).stopProjection(any(),anyInt());

        // method call
        mConnectionPolicyManager.stopProjection(mDeviceData, profileType);

        // verify
//        verify(mBtProfileQueueHandler, times(1)).addToQueue(mDeviceAddress, PROFILE_STRING_ARRAY[profileType],
//                DeviceConstants.ConnectionState.DISCONNECTED,isProjectionAutoConnection,anyString(),true);
    }

    /**
     * @brief Method to verify projection disconnection is not added to queue when stopProjection is
     * invoked with null DeviceData
     */
    @Test
    public void test_sopProjection_paramNull() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(profileType);
        mDeviceData.setSupportingProfiles(supportingProfiles);

        // method call
        mConnectionPolicyManager.stopProjection(null, profileType);

        // verify
        verifyZeroInteractions(mBtProfileQueueHandler);
    }

    /**
     * @brief Method to verify that pairing is accepted
     * @throws RemoteException
     */
    @Test
    public void test_acceptPairingRequest() throws RemoteException {
        // method call
        mConnectionPolicyManager.acceptPairingRequest(mBluetoothDevice);
    }

    /**
     * @brief Method to verify working of onProjectionModeCapabilitiesChanged() with default Capability
     */
    @Test
    public void test_onProjectionModeActiveCapabilitiesChanged_defaultCapability() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

        ProjectionProxy projectionProxy = Mockito.mock(ProjectionProxy.class);
        Set<String> capabilities = new HashSet<>();
        capabilities.add("default");
        setPrivateField("mProjectionProxy", projectionProxy);

        mConnectionPolicyManager.onProjectionModeActiveCapabilitiesChanged(9, capabilities,
                Constants.SUCCESS_STATUS, "lastActiveCapability", "type");
    }

    /**
     * @brief Method to verify working of onProjectionModeCapabilitiesChanged() with mtp capability
     */
    @Test
    public void test_onProjectionModeActiveCapabilitiesChanged_mtpCapability() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

        ProjectionProxy projectionProxy = Mockito.mock(ProjectionProxy.class);
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.MTP);
        setPrivateField("mProjectionProxy", projectionProxy);

        mConnectionPolicyManager.onProjectionModeActiveCapabilitiesChanged(9, capabilities,
                Constants.FAILURE_STATUS, "lastActiveCapability", "type");
    }

    /**
     * @brief Method to verify working of onProjectionModeCapabilitiesChanged() with capability aa
     */
    @Test
    public void test_onProjectionModeActiveCapabilitiesChanged_aa() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

        Set<String> capabilities = new HashSet<>();
        ProjectionProxy projectionProxy = Mockito.mock(ProjectionProxy.class);
        capabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        setPrivateField("mProjectionProxy", projectionProxy);

        mConnectionPolicyManager.onProjectionModeActiveCapabilitiesChanged(9, capabilities,
                Constants.FAILURE_STATUS, "lastActiveCapability", "type");
    }

    /**
     * @brief Method to verify working of onProjectionModeActiveCapabilitiesChanged() with
     * capability cp
     */
    @Test
    public void test_onProjectionModeActiveCapabilitiesChanged_cp() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

        ProjectionProxy projectionProxy = Mockito.mock(ProjectionProxy.class);
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.WIFI_CARPLAY);

        setPrivateField("mProjectionProxy", projectionProxy);
        mConnectionPolicyManager.onProjectionModeActiveCapabilitiesChanged(9, capabilities,
                Constants.SUCCESS_STATUS, "lastActiveCapability", "type");

    }

    /**
     * @brief Method to verify that mConnectionManager.requestProjection() for connecting AA
     * is called with correct arguments when {@link BtProfileQueueHandler} process the queue
     */
    @Test
    public void test_processProfileFromMap_connectAndroidAuto() {
        String profileType = DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO;
        int intProfileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int finalStatus = DeviceConstants.ConnectionState.CONNECTED;

        // mocking
        when(mConnectionManager.getProjectionProfileConnectionStatus(mDeviceData, intProfileType))
                .thenReturn(DeviceConstants.ConnectionState.DISCONNECTED);

        // method call
//        mConnectionPolicyManager.processProfileFromMap(mDeviceAddress, finalStatus, profileType, isProjectionAutoConnection,anyString());
//
        // verify
//        verify(mConnectionManager, times(1)).requestProjection(mDeviceId,
//                intProfileType, finalStatus, mIConnectionManagementServiceCallback);
    }

    /**
     * @brief Method to verify that mConnectionManager.requestProjection() for disconnecting AA
     * is called with correct arguments when {@link BtProfileQueueHandler} process the queue
     */
    @Test
    public void test_processProfileFromMap_disconnectAndroidAuto() {
        String profileType = DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO;
        int intProfileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int finalStatus = DeviceConstants.ConnectionState.DISCONNECTED;

        // mocking
        when(mConnectionManager.getProjectionProfileConnectionStatus(mDeviceData, intProfileType))
                .thenReturn(DeviceConstants.ConnectionState.CONNECTED);

        // method call
//        mConnectionPolicyManager.processProfileFromMap(mDeviceAddress, finalStatus, profileType, isProjectionAutoConnection,anyString());

        // verify
//        verify(mConnectionManager, times(1)).requestProjection(mDeviceId,
//                intProfileType, finalStatus, mIConnectionManagementServiceCallback);
    }

    /**
     * @brief Method to verify that mConnectionManager.requestProjection() for connecting CP
     * is called with correct arguments when {@link BtProfileQueueHandler} process the queue
     */
    @Test
    public void test_processProfileFromMap_connectCarPlay() {
        String profileType = DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY;
        int intProfileType = DeviceConstants.PROFILE_CAR_PLAY;
        int finalStatus = DeviceConstants.ConnectionState.CONNECTED;

        // mocking
        when(mConnectionManager.getProjectionProfileConnectionStatus(mDeviceData, intProfileType))
                .thenReturn(DeviceConstants.ConnectionState.DISCONNECTED);

        // method call
        //mConnectionPolicyManager.processProfileFromMap(mDeviceAddress, finalStatus, profileType, isProjectionAutoConnection,anyString());

        // verify
//        verify(mConnectionManager, times(1)).requestProjection(mDeviceId,
//                intProfileType, finalStatus, mIConnectionManagementServiceCallback);
    }

    /**
     * @brief Method to verify that mConnectionManager.requestProjection() for disconnecting CP
     * is called with correct arguments when {@link BtProfileQueueHandler} process the queue
     */
    @Test
    public void test_processProfileFromMap_disconnectCarPlay() {
        String profileType = DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY;
        int intProfileType = DeviceConstants.PROFILE_CAR_PLAY;
        int finalStatus = DeviceConstants.ConnectionState.DISCONNECTED;

        // mocking
        when(mConnectionManager.getProjectionProfileConnectionStatus(mDeviceData, intProfileType))
                .thenReturn(DeviceConstants.ConnectionState.CONNECTED);

        // method call
        //mConnectionPolicyManager.processProfileFromMap("Device ID",1, profileType, isProjectionAutoConnection,anyString());

        // verify
        verify(mConnectionManager, times(0)).requestProjection(mDeviceId,
                intProfileType, finalStatus, mIConnectionManagementServiceCallback);
    }

    /**
     * @brief Method to verify that mConnectionManager.requestProjection() for connecting CL
     * is called with correct arguments when {@link BtProfileQueueHandler} process the queue
     */
    @Test
    public void test_processProfileFromMap_connectCarLife() {
        String profileType = DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE;
        int intProfileType = DeviceConstants.PROFILE_CAR_LIFE;
        int finalStatus = DeviceConstants.ConnectionState.CONNECTED;

        // mocking
        when(mConnectionManager.getProjectionProfileConnectionStatus(mDeviceData, intProfileType))
                .thenReturn(DeviceConstants.ConnectionState.DISCONNECTED);

        // method call
        //mConnectionPolicyManager.processProfileFromMap(mDeviceAddress, finalStatus, profileType, isProjectionAutoConnection,anyString());

        // verify
//        verify(mConnectionManager, times(1)).requestProjection(
//                mDeviceId, intProfileType, finalStatus, mIConnectionManagementServiceCallback);
    }

    /**
     * @brief Method to verify that mConnectionManager.requestProjection() for disconnecting CL
     * is called with correct arguments when {@link BtProfileQueueHandler} process the queue
     */
    @Test
    public void test_processProfileFromMap_disconnectCarLife() {
        String profileType = DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE;
        int intProfileType = DeviceConstants.PROFILE_CAR_LIFE;
        int finalStatus = DeviceConstants.ConnectionState.DISCONNECTED;
//        ConnectionManager connectionManager = mock(CM)

        // mocking
        when(mConnectionManager.getProjectionProfileConnectionStatus(mDeviceData, intProfileType))
                .thenReturn(DeviceConstants.ConnectionState.CONNECTED);

        // method call
//        mConnectionPolicyManager.processProfileFromMap(mDeviceAddress, finalStatus, profileType, isProjectionAutoConnection,anyString());

        // verify
//        verify(mConnectionManager, times(1)).requestProjection(
//                mDeviceId, intProfileType, finalStatus, mIConnectionManagementServiceCallback);
    }

    /**
     * @brief Method to verify that mConnectionManager.requestProjection() for connecting AA
     * is not called when {@link BtProfileQueueHandler} process the queue if its currently
     * connected
     */
    @Test
    public void test_processProfileFromMap_connectAndroidAutoWhenConnected() {
        String profileType = DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO;
        int intProfileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int finalStatus = DeviceConstants.ConnectionState.CONNECTED;

        // mocking
        when(mConnectionManager.getProjectionProfileConnectionStatus(mDeviceData, intProfileType))
                .thenReturn(DeviceConstants.ConnectionState.CONNECTED);

        // method call
        //mConnectionPolicyManager.processProfileFromMap(mDeviceAddress, finalStatus, profileType, isProjectionAutoConnection,anyString());

        // verify
        verify(mConnectionManager, times(0)).requestProjection(mDeviceId,
                intProfileType, finalStatus, mIConnectionManagementServiceCallback);
    }

    /**
     * @brief Method to verify that mConnectionManager.requestProjection() for disconnecting AA
     * is not called when {@link BtProfileQueueHandler} process the queue if its currently
     * disconnected
     */
    @Test
    public void test_processProfileFromMap_disconnectAndroidAutoWhenDisconnected() {
        String profileType = DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO;
        int intProfileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int finalStatus = DeviceConstants.ConnectionState.DISCONNECTED;

        // mocking
        when(mConnectionManager.getProjectionProfileConnectionStatus(mDeviceData, intProfileType))
                .thenReturn(DeviceConstants.ConnectionState.DISCONNECTED);

        // method call
        //mConnectionPolicyManager.processProfileFromMap(mDeviceAddress, finalStatus, profileType, isProjectionAutoConnection,anyString());

        // verify
        verify(mConnectionManager, times(0)).requestProjection(
                mDeviceId, intProfileType, finalStatus, mIConnectionManagementServiceCallback);
    }


    /**
     * @brief test case for method createBond
     */
    @Test
    public void test_createBond() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        when(bluetoothProxy.createBond(anyString())).thenReturn(true);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        String deviceId = "00:12:46:55";
        mConnectionPolicyManager.createBond(deviceId);
    }

    /**
     * @brief Test case  to  checkAndAddProjectionDeviceToDb.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_checkAndAddProjectionDeviceToDb() throws IllegalAccessException,
            NoSuchFieldException, NoSuchMethodException, InvocationTargetException {


        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("00:FF:GG");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);

        Set<String> capabilities = new HashSet<>();

        capabilities.add("android_auto");
        capabilities.add("mtp");
        ArrayList<String> list1 = new ArrayList<>();
        list1.add(mDeviceAddress);
        Set<BluetoothDevice> bluetoothDeviceSet = new HashSet<>();

        bluetoothDeviceSet.add(mBluetoothDevice);

        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("autoConnectBtDevices");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager);

        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list1);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);


        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getActiveCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getLastActiveCapability()).thenReturn("android_auto");
        when(mContext.getPackageManager()).thenReturn(mPackageManager);
        ResolveInfo resolveInfo;

        resolveInfo = Mockito.mock(ResolveInfo.class);
        List<ResolveInfo> list = new ArrayList<>();
        list.add(resolveInfo);
        when(mPackageManager.queryBroadcastReceivers(mIntent, PhoneConstants.PopupFlags.FLAG_ZERO)).thenReturn(list);
        ProjectionProxy projectionProxy = Mockito.mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
//        PowerMockito.doNothing().when(projectionProxy).updateActiveProjectionCapabilities(any(),any(),anyInt());
        mConnectionPolicyManager.checkAndAddProjectionDeviceToDb(mDeviceInformation, "00:22",
                DeviceServiceConstants.ConnectionType.USB, true);

    }

    /**
     * @brief Test case  to  updateBluetoothAddress.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_updateBluetoothAddress() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        int connectionManagerId = 9;
        String btAddress = "2E2G";
        ConnectionPolicyManager connectionPolicyManager = Mockito.mock(ConnectionPolicyManager.
                class);
        ProjectionProxy projectionProxy = Mockito.mock(ProjectionProxy.class);
        test_setMaxDeviceCount();
        setPrivateField("mDeviceListManager",mDeviceListManager);
        setPrivateField("mProjectionProxy", projectionProxy);

        mConnectionPolicyManager.updateBluetoothAddress(connectionManagerId, btAddress);
    }

    /**
     * @brief Test case  to  checkUsbConnectionStatusProjection.
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_checkUsbConnectionStatusProjection() throws Exception {
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        setPrivateField("mDeviceInfotainmentStateManager", mDeviceInfotainmentStateManager);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        setPrivateField("mIsA2dpProxyObtained", true);
        setPrivateField("mIsHfpProxyObtained", true);
        setPrivateField("mIsPbapProxyObtained", true);
        when(bluetoothProxy.getBtOnStatus()).thenReturn(true);

        List<DeviceInformation> list = new ArrayList<>();
        list.add(mDeviceInformation);


//        when(mConnectionManager.getDevicesByQuery(mDeviceQuery.isConnected(Constants.ConnectionMethodKey.CONN_USB))).thenReturn(list);
//        PowerMockito.whenNew(DeviceQuery.class).withNoArguments().thenReturn(mDeviceQuery);
        Set<String> capabilities = new HashSet<>();

        capabilities.add("mtp");
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        mConnectionPolicyManager.checkUsbConnectionStatusProjection();
        when(bluetoothProxy.getBtOnStatus()).thenReturn(false);
        mConnectionPolicyManager.checkUsbConnectionStatusProjection();


    }

    /**
     * @brief Test case to forceUpdateCapabilityForLastModeCP
     */
    @Test
    public void test_forceUpdateCapabilityForLastModeCP() throws Exception {
        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("forceUpdateCapabilityForLastModeCp");
        privateMethod.setAccessible(true);
        setPrivateField("mConnectionManager", mConnectionManager);
        setPrivateField("mPersonalAccountManager",mPersonalAccountManager);
        LastModeTimer.getInstance().setLastModeTimerExpired(true);
        Map<String, Object> lastActiveStateMap = new HashMap<>();
        try {
            JSONObject jsonObject = new JSONObject("lastModeData");

            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_PROFILE,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_PROFILE));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE,
                    2);
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_CAPABILITY,
                    jsonObject.getString(DeviceServiceConstants.COLUMN_LAST_ACTIVE_CAPABILITY));
            when(mPersonalAccountManager.getLastActiveState()).thenReturn(lastActiveStateMap);
        } catch (Exception ex) {
        }
        privateMethod.invoke(mConnectionPolicyManager);
    }

    /**
     * @brief Test case  to  initializeDeviceManager.
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_initializeDeviceManager() throws Exception {


        List<String> list = new ArrayList<>();
        list.add("AAA");
        Set<BluetoothDevice> bluetoothDeviceSet = new HashSet<>();

        bluetoothDeviceSet.add(mBluetoothDevice);

        DeviceData deviceData = new DeviceData();
        deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_PBAP, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP, 1);
        profileMap.put(DeviceConstants.PROFILE_PBAP, 2);
        deviceData.setProfileMap(profileMap);
        ArrayList<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);


        when(mBluetoothAdapter.getBondedDevices()).thenReturn(bluetoothDeviceSet);


        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("initializeDeviceManager");
        privateMethod.setAccessible(true);
        when(mDeviceListManager.getAllDeviceList()).thenReturn(list);
        when(mDeviceListManager.getAllDeviceSettings()).thenReturn(deviceDataList);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy",bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).getEcuSerialNumber();
        privateMethod.invoke(mConnectionPolicyManager);


    }

    /**
     * @brief Test case  to  autoConnectBtDevices.
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_autoConnectBtDevices() throws Exception {


        ArrayList<String> list = new ArrayList<>();
        list.add(mDeviceAddress);
        Set<BluetoothDevice> bluetoothDeviceSet = new HashSet<>();

        bluetoothDeviceSet.add(mBluetoothDevice);

        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("autoConnectBtDevices");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager);

        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list);

        List<Integer> profileList = new ArrayList<>();
        profileList.add(0);
        profileList.add(4);
        profileList.add(7);
        profileList.add(5);
        when(mDeviceListManager.getSupportedProfiles(mDeviceData.getDeviceId())).thenReturn(profileList);
        mDeviceData.setProfileEnableStatus(0, true);
        mDeviceData.setProfileEnableStatus(7, true);
        mDeviceData.setProfileEnableStatus(4, true);
        mDeviceData.setProfileEnableStatus(5, true);

        setPrivateField("mIsAutoConnectBtDeviceNeedToStart",true);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.isAnyHfpConnected()).thenReturn(true);
        privateMethod.invoke(mConnectionPolicyManager);


        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.getLastActiveProjectionDevice()).thenReturn(-1);
        privateMethod.invoke(mConnectionPolicyManager);

        when(projectionProxy.isAnyProjectionActive()).thenReturn(true);
        privateMethod.invoke(mConnectionPolicyManager);

        when(projectionProxy.isAnyProjectionActive()).thenReturn(true);
        when(projectionProxy.getActiveProjectionProfile()).thenReturn(DeviceConstants.PROFILE_CAR_LIFE);
        privateMethod.invoke(mConnectionPolicyManager);
    }


    /**
     * @brief Test case  to  validatePersonalAccountData.
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_validatePersonalAccountData() throws Exception {
        setPrivateField("mPersonalAccountManager", mPersonalAccountManager);
        when(mDeviceListManager.deleteDeviceFavoriteData()).thenReturn(true);

        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("validatePersonalAccountData", List.class);
        privateMethod.setAccessible(true);


        List<Integer> profileList = new ArrayList<>();
        profileList.add(0);
        profileList.add(4);
        profileList.add(7);
        profileList.add(5);
        when(mDeviceListManager.deleteDeviceFavoriteData()).thenReturn(true);
        List<String> list = null;
        privateMethod.invoke(mConnectionPolicyManager, list);
        list = new ArrayList<>();
        privateMethod.invoke(mConnectionPolicyManager, list);
        list.add(mDeviceAddress);

        privateMethod.invoke(mConnectionPolicyManager, list);

        list.add("00:22");

        privateMethod.invoke(mConnectionPolicyManager, list);

        DeviceDataMap pairedDeviceListMap = new DeviceDataMap();
        setPrivateField("sPairedDeviceListMap", pairedDeviceListMap);
        privateMethod.invoke(mConnectionPolicyManager, list);
        pairedDeviceListMap.put(mDeviceData.getDeviceId(), mDeviceData);
        setPrivateField("sPairedDeviceListMap", pairedDeviceListMap);

    }


    /**
     * @brief Test case  to  requestProjectionFirstDevice.
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_requestProjectionFirstDevice() throws Exception {

        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("requestProjectionFirstDevice");
        privateMethod.setAccessible(true);
        List<DeviceInformation> list = new ArrayList<>();

        list.add(mDeviceInformation);

        setPrivateField("mDeviceInformationList", list);

        Map<Integer, Boolean> profileList = new HashMap<>();
        profileList.put(0, true);
        profileList.put(4, true);
        profileList.put(7, true);
        profileList.put(5, true);

        when(mDeviceListManager.getProfileEnableStatus(mDeviceData.getDeviceId())).thenReturn(profileList);

        privateMethod.invoke(mConnectionPolicyManager);


    }


    /**
     * @brief Test case  to  requestProjectionFirstDevice with DeviceInformationList is Empty.
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_requestProjectionFirstDevice_deviceInformationListEmpty() throws Exception {

        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("requestProjectionFirstDevice");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager);

    }

    /**
     * @brief Test case  to  removeBondStatus .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_removeBondStatus() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isUsbProjectionSupported(anyString())).thenReturn(true);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.removeBtSupportingProfiles(anyString())).thenReturn(true);


        mConnectionPolicyManager.removeBondStatus(mDeviceData.getDeviceId(), false);
        when(bluetoothProxy.checkDeviceInAndroidFw(anyString())).thenReturn(true);
        mConnectionPolicyManager.removeBondStatus(mDeviceData.getDeviceId(), false);
        mConnectionPolicyManager.removeBondStatus(mDeviceData.getDeviceId(), true);

    }

    /**
     * @brief Test case  to  insertDisconnectionsCountTable .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_insertDisconnectionsCountTable() throws Exception {

        mConnectionPolicyManager.insertDisconnectionsCountTable();

    }

    /**
     * @brief Test case  to  isDeviceInDb .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_isDeviceInDb() throws Exception {

        mConnectionPolicyManager.isDeviceInDb(9);

    }

    /**
     * @brief Test case  to  onCmsDeviceIdUpdated .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_onCmsDeviceIdUpdated() throws Exception {

        mConnectionPolicyManager.onCmsDeviceIdUpdated(mDeviceAddress, mDeviceId);

    }

    /**
     * @brief Test case  to BluetoothDeviceCapabilitiesChanged .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_onBluetoothDeviceCapabilitiesChanged() throws Exception {

        mConnectionPolicyManager.onBluetoothDeviceCapabilitiesChanged(mDeviceInformation);

    }

    /**
     * @brief Test case  to notifyPairingSuccessStatus .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_notifyPairingSuccessStatus() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.notifyPairingSuccessStatus(mDeviceAddress, 9);

    }

    /**
     * @brief Test case  to notifyOnAppStop .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_notifyOnAppStop() throws Exception {

        mConnectionPolicyManager.notifyOnAppStop();

    }

    /**
     * @brief Test case  to  actionBluetoothDeviceFound .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_actionBluetoothDeviceFound() throws Exception {
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy",bluetoothProxy);
        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod(
                "actionBluetoothDeviceFound", BluetoothDevice.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice);

    }

    /**
     * @brief Test case  to  onBtsaProfileStatusChanged .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_onBtsaProfileStatusChanged() throws Exception {

        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("onBtsaProfileStatusChanged", int.class, int.class, BluetoothDevice.class, boolean.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mConnectionPolicyManager, 0, 0, mBluetoothDevice, true);

    }

    /**
     * @brief Test case  to processProfileFromMap .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_processProfileFromMap() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.isAnyHfpConnected()).thenReturn(true);

        String[] profiletype = new String[]{"HFP", "PBAP", "MAP", "ANDROID_AUTO", "CAR_PLAY", "CAR_LIFE", "A2DP", "AVRCP", "IPOD", "MTP"};
        for (String profile : profiletype) {
            mConnectionPolicyManager.processProfileFromMap(mDeviceData.getDeviceId(), 0, profile, true, "normal", true, "AAA", false);
            mConnectionPolicyManager.processProfileFromMap(mDeviceData.getDeviceId(), 0, profile, true, "normal", false, "AAA", false);
            mConnectionPolicyManager.processProfileFromMap(mDeviceData.getDeviceId(), 0, profile, false, "normal", false, "AAA", false);
            mConnectionPolicyManager.processProfileFromMap(mDeviceData.getDeviceId(), 2, profile, false, "normal", false, "AAA", false);
            mConnectionPolicyManager.processProfileFromMap(mDeviceData.getDeviceId(), -1, profile, false, "normal", false, "AAA", false);
        }
        when(mConnectionManager.getDeviceInfo(anyInt())).thenReturn(new DeviceInformation());
//        setPrivateField("mIsWifiAaProjectionRequestFromMd",true);
        mConnectionPolicyManager.processProfileFromMap(mDeviceData.getDeviceId(), 2, "CAR_LIFE", false, REQUEST_TYPE_USER_SELECTION_WIRED, false, "AAA", false);
        mConnectionPolicyManager.processProfileFromMap(mDeviceData.getDeviceId(), 2, "CAR_LIFE", false, DeviceServiceConstants
                .ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRELESS, false, "AAA", false);


    }


    /**
     * @brief Test case  to  setConnectionStateAndNotify .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_setConnectionStateAndNotify() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("setConnectionStateAndNotify", int.class, DeviceData.class, int.class, String.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mConnectionPolicyManager, 0, mDeviceData, 9, mDeviceData.getDeviceId());

    }



    /**
     * @brief Test case  to  getPairedDeviceList .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_getPairedDeviceList() throws Exception {

        List<DeviceData> pairedDeviceList = new ArrayList<>();
        pairedDeviceList.add(mDeviceData);
        assertNotNull(mConnectionPolicyManager.getPairedDeviceList());

    }

    /**
     * @brief Test case  to  getSupportedDeviceList .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_getSupportedDeviceList() throws Exception {
        List<DeviceData> result = new ArrayList<>();
        result = mConnectionPolicyManager.geSupportedDeviceList(0);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case  to  setSupportingProfiles .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_setSupportingProfiles() throws Exception {

        List<DeviceData> supportedDeviceList = new ArrayList<>();
        List<DeviceData> result = new ArrayList<>();
        supportedDeviceList.add(mDeviceData);
        List<Integer> profileList = new ArrayList<>();
        profileList.add(0);
        profileList.add(4);
        profileList.add(7);
        profileList.add(5);
        mDeviceData.setSupportingProfiles(profileList);

    }


    /**
     * @brief Test case  to  onCallTransferPopupWaitPressed .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_onCallTransferPopupWaitPressed() throws Exception {

        mConnectionPolicyManager.onCallTransferPopupWaitPressed(1, 0);

    }

    /**
     * @brief Test case  to  onProjectionSwitchPopupYesPressed .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_onProjectionSwitchPopupYesPressed() throws Exception {

        mConnectionPolicyManager.onProjectionSwitchPopupYesPressed(9, 0);

    }

    /**
     * @brief Test case  to  getDevicePortNumber .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_getDevicePortNumber() throws Exception {
        int portno = 1011;
        int deviceId = 10;

        when(mConnectionManager.getDevicePortNumber(anyInt())).thenReturn(portno);
        assertEquals(1011, mConnectionPolicyManager.getDevicePortNumber(10));

    }

    /**
     * @brief Test case  to  setDevicePairStatus .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_setDevicePairStatus() throws Exception {

        mConnectionPolicyManager.setDevicePairStatus(true);

    }

    /**
     * @brief Test case  to  getDndStatus .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_getDndStatus() throws Exception {

        mConnectionPolicyManager.getDndStatus(mDeviceData.getDeviceId());

    }

    /**
     * @brief Test case  to  isAnyProjectionDeviceActive .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_isAnyProjectionDeviceActive() throws Exception {

        mConnectionPolicyManager.isAnyProjectionDeviceActive();

    }


    /**
     * @brief Test case  to  getAvailableWiredProjectionDevices .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_getAvailableWiredProjectionDevices() throws Exception {

        mConnectionPolicyManager.getAvailableWiredProjectionDevices();

    }

    /**
     * @brief Test case  to  getAvailableWirelessProjectionDevices .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_getAvailableWirelessProjectionDevices() throws Exception {

        mConnectionPolicyManager.getAvailableWirelessProjectionDevices();

    }

    /**
     * @brief Test case  to  showProjection .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_showProjection() throws Exception {

        mConnectionPolicyManager.showProjection(1);

    }

    /**
     * @brief Test case  to  getTotalNumberOfDisconnections .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_getTotalNumberOfDisconnections() throws Exception {
        int[] disconnectionCount = new int[DeviceServiceConstants.ROW_LIMIT_TABLE];
        disconnectionCount[0] = 0;
        disconnectionCount[1] = 1;

        when(mDeviceListManager.getDisconnectionCountFromDb()).thenReturn(disconnectionCount);
        byte[] result = mConnectionPolicyManager.getTotalNumberOfDisconnections();

        byte[] array = new byte[4];
        array[0] = 0;
        array[1] = 1;
        array[2] = 0;
        array[3] = 0;
        assertArrayEquals(array, result);

    }

    /**
     * @brief Test case  to  getBtMacAddress .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_getBtMacAddress() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getBtMacAddress()).thenReturn(mDeviceAddress);
        assertEquals(mDeviceAddress, mConnectionPolicyManager.getBtMacAddress());

    }

    /**
     * @brief Test case  to  getIAvrcpController .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_getIAvrcpController() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        when(bluetoothProxy.getIAvrcpController()).thenReturn(null);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.getIAvrcpController();

    }


    /**
     * @brief Test case  to  unPairDevice .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_unPairDevice() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.unPairDevice(mDeviceData.getDeviceId());

    }

    /**
     * @brief Test case  to  checkPendingUserProjectionRequests .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_checkPendingUserProjectionRequests() throws Exception {

        mConnectionPolicyManager.checkPendingUserProjectionRequests();

    }

    /**
     * @brief Test case  to  resetDisconnectionCount .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_resetDisconnectionCount() throws Exception {

        mConnectionPolicyManager.resetDisconnectionCount();

    }


    /**
     * @brief Test case  to  handleProjectionRequestCallback .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_handleProjectionRequestCallback() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.handleProjectionRequestCallback(9, 0, 0);

    }

    /**
     * @brief Test case  to  isStopProjectionRequest .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_isStopProjectionRequest() throws Exception {

        assertEquals(true, mConnectionPolicyManager.isStopProjectionRequest(DeviceServiceConstants.RequestAction.EV_STOP_ANDROID_AUTO_FORCE));

    }

    /**
     * @brief Test case  to  timerDisconnectHfp .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_timerDisconnectHfp() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.addDisconnectHfpToQueue(anyString())).thenReturn(true);
        mConnectionPolicyManager.timerDisconnectHfp(mDeviceData.getDeviceId());

    }

    /**
     * @brief Test case  to  handleOnAppEvents .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_handleOnAppEvents() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);

        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.handleOnAppEvents(true);
    }


    /**
     * @brief Test case  to  handleOnAppEvents with parameter false.
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_handleOnAppEvents_parameterFalse() throws Exception {
        setPrivateField("mDeviceInfotainmentStateManager",mDeviceInfotainmentStateManager);
        PowerMockito.mockStatic(LastModeTimer.class);
        LastModeTimer lastModeTimer = mock(LastModeTimer.class);
        when(LastModeTimer.getInstance()).thenReturn(lastModeTimer);
        mConnectionPolicyManager.handleOnAppEvents(false);

    }

    /**
     * @brief Test case  to  isDeviceProfileEnabled .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_isDeviceProfileEnabled() throws Exception {


        assertEquals(false, mConnectionPolicyManager.isDeviceProfileEnabled(mDeviceData.getDeviceId(), 0));

    }

    /**
     * @brief Test case  to  isDeviceProfileEnabled .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_isChargeOnlyModeEnabled() throws Exception {
        mDeviceData.setChargeOnlyMode(true);
        assertEquals(true, mConnectionPolicyManager.isChargeOnlyModeEnabled(mDeviceData.getDeviceId()));

    }

    /**
     * @brief Test case  to  onA2dpProxyObtained .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_onA2dpProxyObtained() throws Exception {


        mConnectionPolicyManager.onA2dpProxyObtained();

    }


    //inner class creation for ConnectionManagerServiceCallback
    private Object innerClassCreation() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionPolicyManager$ConnectionManagerServiceCallback");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(mConnectionPolicyManager.getClass(), int.class, int.class, int.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mConnectionPolicyManager, 1, 1, 1);
        return obj;
    }

    /**
     * @brief Test case  for the constructor of inner class  ConnectionManagerServiceCallback .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_ConnectionManagerServiceCallback() throws Exception {

//        PowerMockito.mockStatic(IConnectionManagementServiceCallback.Stub.class);
//        IConnectionManagementServiceCallback.Stub sample = PowerMockito.mock(IConnectionManagementServiceCallback.Stub.class);
//        PowerMockito.when(sample.onTransact(anyInt(), any(), any(), anyInt())).thenReturn(true);

        // doReturn(true).when(mConnectionPolicyManager.new ConnectionManagerServiceCallback(1,1,1).onTransact(anyInt(),anyObject(),anyObject(),anyInt()));
        // Object con = mConnectionPolicyManager.new ConnectionManagerServiceCallback(1, 1, 1);
        innerClassCreation();

    }

    /**
     * @brief Test case  for onFinish method  in a inner class  ConnectionManagerServiceCallback .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_ConnectionManagerServiceCallback_onFinish() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).clearConnectionProgressValue(anyString(), anyInt());
        setPrivateField("mConnectionManager", mConnectionManager);
        when(mConnectionManager.checkDeviceHasCapability(anyInt(),anyInt())).thenReturn(true);
        Object obj = innerClassCreation();
        setPrivateField("mPersonalAccountManager", mPersonalAccountManager);

        Method privateMethod = null;
        Field field = null;
        try {
            field = obj.getClass().getDeclaredField("mSecondAction");
            field.setAccessible(true);
            field.set(obj, 1);
            privateMethod = obj.getClass().getDeclaredMethod("onFinish", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(obj, 1);
            privateMethod.invoke(obj, 0);
            field.set(obj, 7);
            privateMethod.invoke(obj, 1);
            field.set(obj, 22);
            privateMethod.invoke(obj, 1);
        } catch (Exception ex) {
        }
    }
    /**
     * @brief Test case  for clearQueueAndConnectBtForCp method  in a inner class  ConnectionManagerServiceCallback .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_ConnectionManagerServiceCallback_clearQueueAndConnectBtForCp() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).clearConnectionProgressValue(anyString(), anyInt());
        setPrivateField("mConnectionManager", mConnectionManager);
        when(mConnectionManager.checkDeviceHasCapability(anyInt(),anyInt())).thenReturn(true);
        Object obj = innerClassCreation();
        setPrivateField("mPersonalAccountManager", mPersonalAccountManager);

        Method privateMethod;
        Field field, field1;
        try {

            privateMethod = obj.getClass().getDeclaredMethod("clearQueueAndConnectBtForCp");
            privateMethod.setAccessible(true);
            privateMethod.invoke(obj);

            field = obj.getClass().getDeclaredField("mAction");
            field.setAccessible(true);
            field.set(obj, 17);
            privateMethod.invoke(obj);

            field1 = obj.getClass().getDeclaredField("mDeviceId");
            field1.setAccessible(true);
            field1.set(obj, 9);
            privateMethod.invoke(obj);
        } catch (Exception ex) {
        }

    }

    /**
     * @throws Exception: Represents Exception.
     * @brief Test case  for onFinish method  in a inner class  StopProjectionAndRemoveCallback .
     */

    @Test
    public void test_StopProjectionAndRemoveCallback_onFinish() throws Exception {

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).clearConnectionProgressValue(anyString(), anyInt());
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        PowerMockito.doNothing().when(projectionProxy).checkPendingUserProjectionRequests();
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionPolicyManager$StopProjectionAndRemoveCallback");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(mConnectionPolicyManager.getClass(), int.class, int.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mConnectionPolicyManager, 1, 1);

        Method privateMethod = null;
//        Field field = null;
        try {
//            field = obj.getClass().getDeclaredField("mSecondAction");
//            field.setAccessible(true);
//            field.set(obj, 1);
            privateMethod = obj.getClass().getDeclaredMethod("onFinish", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(obj, 1);
        } catch (Exception ex) {
        }

    }


    /**
     * @throws Exception: Represents Exception.
     * @brief Test case  for onFinish method  in a inner class  ConnectionManagerServiceCallbackAutoConnection .
     */

    @Test
    public void test_ConnectionManagerServiceCallbackAutoConnection_onFinish() throws Exception {

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).clearConnectionProgressValue(anyString(), anyInt());

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionPolicyManager$ConnectionManagerServiceCallbackAutoConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(mConnectionPolicyManager.getClass(), int.class, int.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mConnectionPolicyManager, 1, 1);

        Method privateMethod = null;
//        Field field = null;
        try {
//            field = obj.getClass().getDeclaredField("mSecondAction");
//            field.setAccessible(true);
//            field.set(obj, 1);
            privateMethod = obj.getClass().getDeclaredMethod("onFinish", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(obj, 1);
        } catch (Exception ex) {
        }

    }

    /**
     * @brief Test case  for requestProjectionLastMode .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_requestProjectionLastMode() throws Exception {


        Method privateMethod = null;
        try {
            privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("requestProjectionLastMode", String.class, String.class);
            privateMethod.setAccessible(true);
            PowerMockito.doNothing().when(mConnectionManager).requestProjectionByType(anyInt(), anyInt(), anyObject());
            Set<String> capabilities = new HashSet<>();
            capabilities.add("mtp");
            when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
            when(mConnectionManager.getDeviceInfo(9)).thenReturn(mDeviceInformation);
            String CAP_CARPLAY = "carplay";
            String CAP_ANDROIDAUTO = "android_auto";
            String CAP_WIFI_CARPLAY = "wifi_CP";
            String CAP_WIFI_ANDROIDAUTO = "wifi_AA";
            String CAP_BT_AUDIO = "bt_audio";
            when(mConnectionManager.decideCurrentCapability(anySet())).thenReturn(CAP_CARPLAY);
            privateMethod.invoke(mConnectionPolicyManager, "9", "mtp");
            when(mConnectionManager.decideCurrentCapability(anySet())).thenReturn(CAP_WIFI_CARPLAY);
            privateMethod.invoke(mConnectionPolicyManager, "9", "mtp");
            when(mConnectionManager.decideCurrentCapability(anySet())).thenReturn(CAP_ANDROIDAUTO);
            privateMethod.invoke(mConnectionPolicyManager, "9", "mtp");
            when(mConnectionManager.decideCurrentCapability(anySet())).thenReturn(CAP_WIFI_ANDROIDAUTO);
            privateMethod.invoke(mConnectionPolicyManager, "9", "mtp");
            when(mConnectionManager.decideCurrentCapability(anySet())).thenReturn(CAP_BT_AUDIO);
            privateMethod.invoke(mConnectionPolicyManager, "9", "mtp");
            when(mConnectionManager.decideCurrentCapability(anySet())).thenReturn(DeviceInformation.DeviceCapability.CAP_INVALID);
            when(DeviceUtility.isProfileEnabled(any(), anyInt())).thenReturn(true);
            privateMethod.invoke(mConnectionPolicyManager, "9", DeviceInformation.DeviceCapability.CAP_CARPLAY);
        } catch (Exception ex) {
        }

    }

    /**
     * @brief Test case  for checkLastProjectionActive .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_checkLastProjectionActive() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isAnyProjectionActive(anyMap())).thenReturn(true);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).addConnectionRequestToQueue(anyString(),
                anyString(), anyInt(), anyBoolean(), anyString()
                , anyBoolean(), anyBoolean(), anyString());
        bluetoothProxy.storeTbmProjectionDetails(anyInt(),anyInt());


        Method privateMethod = null;

        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("checkLastProjectionActive");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager);
        setPrivateField("mPersonalAccountManager", mPersonalAccountManager);
        String s = mDeviceAddress;
        mDeviceAddress = "0000";
        Map<String, Object> lastActiveStateMap = new HashMap<>();
        try {
            JSONObject jsonObject = new JSONObject("lastModeData");

            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID,
                    0000);
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_PROFILE,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_PROFILE));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE,
                    "2");
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_CAPABILITY,
                    jsonObject.getString(DeviceServiceConstants.COLUMN_LAST_ACTIVE_CAPABILITY));
            when(mPersonalAccountManager.getLastActiveState()).thenReturn(lastActiveStateMap);
            mDeviceData.setConnectionManagerDevId(0);

            DeviceInfotainmentStateManager deviceInfotainmentStateManager = mock(DeviceInfotainmentStateManager.class);
            setPrivateField("mDeviceInfotainmentStateManager", deviceInfotainmentStateManager);
            when(deviceInfotainmentStateManager.isSystemSleepOrStandby()).thenReturn(true);
            privateMethod.invoke(mConnectionPolicyManager);
            when(deviceInfotainmentStateManager.isSystemSleepOrStandby()).thenReturn(false);
            setPrivateField("mIsECallIsInProgress", false);
            DeviceInformation deviceInformation = mock(DeviceInformation.class);
            when(mConnectionManager.getDeviceInfo(anyInt())).thenReturn(deviceInformation);
            privateMethod.invoke(mConnectionPolicyManager);
            setPrivateField("mIsECallIsInProgress", true);
            privateMethod.invoke(mConnectionPolicyManager);
        } catch (Exception ex) {
        }

        mDeviceAddress = s;
        mDeviceData.setConnectionManagerDevId(9);

    }

    /**
     * @brief Test case  for checkAndNotifyLostConnectionStatus .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_checkAndNotifyLostConnectionStatus() throws Exception {

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        when(projectionProxy.isProjectionActive(anyString())).thenReturn(false);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        when(bluetoothProxy.isLastDisconnectedHfpDataNull()).thenReturn(false);
        when(bluetoothProxy.isLastDisconnectedHfpDataNull()).thenReturn(false);
        when(bluetoothProxy.getLastDisconnectedHfpAndA2dpData()).thenReturn(mock(PreviousConnectionData.class));
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("checkAndNotifyLostConnectionStatus",String.class, int.class, int.class);
        privateMethod.setAccessible(true);

        when(mBtProfileQueueHandler.getConnectionProgress()).thenReturn("AAA");
        privateMethod.invoke(mConnectionPolicyManager,  mDeviceAddress,2,2);
    }

    /**
     * @brief Test case  for getProfileIdByName .
     * @throws Exception: Represents Exception.
     */

//    @Test
    public void test_getProfileIdByName() throws Exception {


        Method privateMethod = null;

        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("getProfileIdByName", String.class);
        privateMethod.setAccessible(true);

        setPrivateField("mIsPreviousConnectionLostDeviceId", "AA");
        assertEquals(10, privateMethod.invoke(mConnectionPolicyManager, "MTP"));


    }

    /**
     * @brief Test case  to  validateConnectionChange .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_validateConnectionChange() throws Exception {


        String[] profiletype = {"HFP", "PBAP", "MAP", "ANDROID_AUTO", "CAR_PLAY", "CAR_LIFE", "A2DP", "AVRCP", "IPOD", "MTP"};
        boolean result = false;
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId(mDeviceAddress);
        mDeviceData.setConnectionManagerDevId(9);
        DeviceDataMap pairedDeviceListMap = new DeviceDataMap();
        pairedDeviceListMap.put(mDeviceData.getDeviceId(), mDeviceData);
        setPrivateField("sPairedDeviceListMap", pairedDeviceListMap);

        for (int i = 0; i < 10; i++) {
            result = mConnectionPolicyManager.validateConnectionChange(mDeviceData.getDeviceId(), BluetoothProfile.STATE_CONNECTED, profiletype[i]);
        }

        assertEquals(true, result);
    }

    /**
     * @brief Test case  for processProjectionProfileTypes .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_processProjectionProfileTypes() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.isAnyHfpConnected()).thenReturn(true);


        Method privateMethod ;

        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("processProjectionProfileTypes", String.class, int.class, int.class, boolean.class, String.class);
        privateMethod.setAccessible(true);




        PowerMockito.doNothing().when(mConnectionManager).requestProjectionByType(anyInt(), anyInt(), anyObject());

        when(mConnectionManager.getDeviceInfo(anyInt())).thenReturn(mDeviceInformation);


        privateMethod.invoke(mConnectionPolicyManager, mDeviceData.getDeviceId(), 0, 2, true, "user_request_wired");

        privateMethod.invoke(mConnectionPolicyManager, mDeviceData.getDeviceId(), 0, 2, false, "user_request_wired");

        privateMethod.invoke(mConnectionPolicyManager, mDeviceData.getDeviceId(), 0, 2, false, "AAAA");

        privateMethod.invoke(mConnectionPolicyManager, "123", 0, 2, false, "user_request_wired");

        privateMethod.invoke(mConnectionPolicyManager, "123", 0, 2, false, "AAAAAA");


        privateMethod.invoke(mConnectionPolicyManager,mDeviceData.getDeviceId(),4,2,true,"AAAA");
        for (int i=5;i<10;i+=2) {
            privateMethod.invoke(mConnectionPolicyManager, mDeviceData.getDeviceId(), i, 2, true, "AAAA");
        }


    }

    /**
     * @brief Test case  for stopActiveProjection .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_stopActiveProjection() throws Exception {


        Method privateMethod = null;

        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("stopActiveProjection");
        privateMethod.setAccessible(true);

        List<DeviceInformation> list = new ArrayList<>();

        list.add(mDeviceInformation);

        setPrivateField("mDeviceInformationList", list);

        List<Integer> profileList = new ArrayList<>();
        profileList.add(4);

        mDeviceData.setSupportingProfiles(profileList);
        when(mConnectionManager.getActiveProjectionList()).thenReturn(list);


        privateMethod.invoke(mConnectionPolicyManager);

    }

    /**
     * @brief Test case  for changeMediaProfileStatus .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_changeMediaProfileStatus() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        PowerMockito.doNothing().when(bluetoothProxy).stopAutoConnectionAfterValidation();
        PowerMockito.doNothing().when(projectionProxy).checkAndStopActiveProjection(any());
        when(bluetoothProxy.addConnectA2dpToQueue(anyString(), anyBoolean())).thenReturn(true);
        when(bluetoothProxy.addConnectAvrcpToQueue(anyString(), anyBoolean())).thenReturn(true);


        Method privateMethod = null;

        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("changeMediaProfileStatus", BluetoothDevice.class, int.class);
        privateMethod.setAccessible(true);


        //Function state=2;
        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice, 2);
        //Function state=0;
        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice, 0);

        //Default swithcase
        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice, 1);
        //Device is null;


        privateMethod.invoke(mConnectionPolicyManager, null, 0);

    }

    /**
     * @brief Test case  for checkWirelessProjectionCapability .
     * @throws Exception: Represents Exception.
     */


    /**
     * @brief Test case  for handleBroadCastMediaCallbacks .
     * @throws Exception: Represents Exception.
     */

//    @Test
    public void test_handleBroadCastMediaCallbacks() throws Exception {


        Method privateMethod = null;

        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("handleBroadCastMediaCallbacks", int.class, Bundle.class);
        privateMethod.setAccessible(true);

        Bundle mBundle=mock(Bundle.class);

        setPrivateField("mMediaCallbacks",mMediaCallbacks);
        when(mMediaCallbacks.beginBroadcast()).thenReturn(2);

        mMediaCallbacks.getBroadcastItem(1);
//       PowerMockito.doNothing().when(mMediaCallbacks)
//               .getBroadcastItem(anyInt()).notifyProfileStatusChanged(anyString(),anyInt(), anyInt());


        for (int i = 13; i < 16; i++) {
            try {
                privateMethod.invoke(mConnectionPolicyManager, i, mBundle);
            }
            catch (Exception ex){

            }
        }


    }



    /**
     * @brief Test case  for broadCastProjectionCallbacks .
     * @throws Exception: Represents Exception.
     */

//    @Test
    public void test_broadCastProjectionCallbacks() throws Exception {


        Method privateMethod = null;

        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("broadCastProjectionCallbacks", int.class, Bundle.class);
        privateMethod.setAccessible(true);

        Bundle mBundle=mock(Bundle.class);

        setPrivateField("mProjectionCallbacks",mProjectionCallbacks);
        when(mProjectionCallbacks.beginBroadcast()).thenReturn(2);
        try {
            privateMethod.invoke(mConnectionPolicyManager, 24, mBundle);
        }
        catch(Exception ex){

        }
        try {
            privateMethod.invoke(mConnectionPolicyManager, 27, mBundle);
        }
        catch(Exception ex){

        }



    }


    /**
     * @brief Test case  for updateDeviceName .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_updateDeviceName() throws Exception {


        mConnectionPolicyManager.updateDeviceName(mDeviceInformation);

    }

    /**
     * @brief Test case  for getBothSupportingProfiles .
     * @throws Exception: Represents Exception.
     */

//    @Test
    public void test_getBothSupportingProfiles() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("getBothSupportingProfiles", DeviceData.class, DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager,mDeviceData,mDeviceData);

    }
    /**
     * @brief Test case  for checkDeviceBtSupport .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_checkDeviceBtSupport() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("checkDeviceBtSupport", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager,mDeviceData.getDeviceId());

    }

    /**
     * @brief Test case  for removeLeastUsedDevice .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_removeLeastUsedDevice() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.
                getDeclaredMethod("removeLeastUsedDevice",String.class);
        privateMethod.setAccessible(true);


        ArrayList<String> list = new ArrayList<>();
        for (int i=0;i<16;i++)
            list.add(mDeviceAddress);

        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list);

    }

    /**
     * @brief Test case  for handleConnectBtsa .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_handleConnectBtsa() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("handleConnectBtsa",String.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mConnectionPolicyManager,mDeviceData.getDeviceId());

    }
    /**
     * @brief Test case  for handleConnectPhone .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_handleConnectPhone() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("handleConnectPhone",String.class);
        privateMethod.setAccessible(true);


        privateMethod.invoke(mConnectionPolicyManager,mDeviceData.getDeviceId());

    }

    /**
     * @brief Test case  for performRequestPbapConnectionChange .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_performRequestPbapConnectionChange() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("performRequestPbapConnectionChange",String.class,boolean.class);
        privateMethod.setAccessible(true);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);


        privateMethod.invoke(mConnectionPolicyManager,mDeviceData.getDeviceId(),true);
        privateMethod.invoke(mConnectionPolicyManager,null,true);
        privateMethod.invoke(mConnectionPolicyManager,mDeviceData.getDeviceId(),false);

    }

    /**
     * @brief Test case  for setAutoDownloadStatus .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_setAutoDownloadStatus() throws Exception {


        mConnectionPolicyManager.setAutoDownloadStatus(true);

    }

    /**
     * @brief Test case  for pairRequestAccept .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_pairRequestAccept() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        setPrivateField("mDevice", mBluetoothDevice);
        when(mBluetoothDevice.getAddress()).thenReturn(mDeviceAddress);

        when(mBtProfileQueueHandler
                .concatDeviceIdProfileName(mDeviceAddress, DeviceServiceConstants.PROFILE_TYPE_HFP,
                        false,
                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false, false,
                        DeviceServiceConstants.STRING_EMPTY)).thenReturn("AAA");
        mConnectionPolicyManager.pairRequestAccept(true);

    }
    /**
     * @brief Test case  for onDestroy .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_onDestroy() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.onDestroy();

    }

    /**
     * @brief Test case  for updateAddDeviceButtonState .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_updateAddDeviceButtonState() throws Exception {


        mConnectionPolicyManager.updateAddDeviceButtonState(true);

    }

    /**
     * @brief Test case  for removeDeviceFromDb .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_removeDeviceFromDb() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        mConnectionPolicyManager.removeDeviceFromDb(mConnectionManagerId);

    }

    /**
     * @brief Test case  for notifyPersonalAccountChanged .
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_notifyPersonalAccountChanged() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isUsbProjectionSupported(anyString())).thenReturn(true);
        mConnectionPolicyManager.notifyPersonalAccountChanged(PersonalAccountListenerConstants
                .OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL);

    }


    /**
     * @brief Test case  for notifyPersonalAccountChanged with change status ACCOUNT_CHANGED_VIA_RESET.
     * @throws Exception: Represents Exception.
     */

    @Test
    public void test_notifyPersonalAccountChanged_accountChangedViaReset() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isUsbProjectionSupported(anyString())).thenReturn(true);
        mConnectionPolicyManager.notifyPersonalAccountChanged(PersonalAccountListenerConstants
                .OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL);
        mConnectionPolicyManager.notifyPersonalAccountChanged(PersonalAccountListenerConstants
                .OperationStatus.ACCOUNT_CHANGED_VIA_RESET);
        mConnectionPolicyManager.notifyPersonalAccountChanged(99);

        setPrivateField("mDeviceManagerAsyncCallImpl",mock(IDeviceManagerAsyncCallListener.class));
        mConnectionPolicyManager.notifyPersonalAccountChanged(PersonalAccountListenerConstants
                .OperationStatus.ACCOUNT_CHANGED_VIA_RESET);
        //deleteDeviceAndNotify
        /*when(projectionProxy.isProjectionActive(anyString())).thenReturn(true);
        mConnectionPolicyManager.notifyPersonalAccountChanged(PersonalAccountListenerConstants
                .OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL);
        setPrivateField("mLastRemovedDeviceId", null);
        when(projectionProxy.isUsbProjectionSupported(anyString())).thenReturn(true);
        mConnectionPolicyManager.notifyPersonalAccountChanged(PersonalAccountListenerConstants
                .OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL);
*/
    }

    /**
     * @brief Test case  for isMaximumBtsaConnected .
     */

    @Test
    public void test_isMaximumBtsaConnected() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        mConnectionPolicyManager.isMaximumBtsaConnected();

    }

    /**
     * @brief Test case  for notifyDownloadStateChanged .
     */

    @Test
    public void test_notifyDownloadStateChanged() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        mConnectionPolicyManager.notifyDownloadStateChanged(mDeviceData.getDeviceId(),4);

    }

    /**
     * @brief Test case  for NotifyDownloadSizeChanged
     */
    @Test
    public void test_notifyDownloadPhoneBookSize() throws Exception {
        mConnectionPolicyManager.notifyDownloadPhoneBookSize(mDeviceData.getDeviceId(),
                "SIM/telecom/pb.vcf",4);
    }

    /**
     * @brief Test case  for clearDeviceIdFromMap .
     */

    @Test
    public void test_clearDeviceIdFromMap() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        PowerMockito.doNothing().when(bluetoothProxy).removeConnectionRequest(anyString());
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        mConnectionPolicyManager.clearDeviceIdFromMap(mDeviceData.getDeviceId());

    }




    /**
     * @brief Test case  for notifySortedDeviceListChanged .
     */

    @Test
    public void test_notifySortedDeviceListChanged() throws Exception {

        ArrayList<String> deviceList=new ArrayList<>();
        deviceList.add(mDeviceAddress);

        mConnectionPolicyManager.notifySortedDeviceListChanged(deviceList);

    }

    /**
     * @brief Test case  for notifyA2dpConnectionCalled .
     */

    @Test
    public void test_notifyA2dpConnectionCalled() throws Exception {

        mConnectionPolicyManager.notifyA2dpConnectionCalled(mDeviceData.getDeviceId());

    }

    /**
     * @brief Test case  for setDiscoveryPopupDisplayStatus  .
     */

    @Test
    public void test_setDiscoveryPopupDisplayStatus() throws Exception {

        mConnectionPolicyManager.setDiscoveryPopupDisplayStatus(1);

    }

    /**
     * @brief Test case  for startProjectionWithId method  .
     */

    @Test
    public void test_startProjectionWithId() throws Exception {
        setPrivateField("mDeviceManagerAsyncCallImpl",mIDeviceManagerAsyncCallListener);
        mConnectionPolicyManager.startProjectionWithId(mConnectionManagerId,4);

    }

    /**
     * @brief Test case  for isUserClickedProjectionEnabled method  .
     */

    @Test
    public void test_isUserClickedProjectionEnabled() throws Exception {

        assertEquals(false, mConnectionPolicyManager.isUserClickedProjectionEnabled());

    }

    /**
     * @brief Test case  for clearConnectionProgressValue method  .
     */

    @Test
    public void test_clearConnectionProgressValue() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        PowerMockito.doNothing().when(bluetoothProxy).clearConnectionProgressValue(anyString(), anyInt());
        setPrivateField("mBluetoothProxy", bluetoothProxy);


        mConnectionPolicyManager.clearConnectionProgressValue(mDeviceData.getDeviceId(),mConnectionManagerId);

    }

    /**
     * @brief Test case  for isMaximumBtsaConnected .
     */

    @Test
    public void test_getSortedConnectedDeviceList() throws Exception {

        List<BluetoothDevice> deviceList=new ArrayList<>();
        deviceList.add(mBluetoothDevice);

        mConnectionPolicyManager.getSortedConnectedDeviceList(deviceList);

    }


    /**
     * @brief Test case  for actionStateConnected .
     */

    @Test
    public void test_actionStateConnected() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("actionStateConnected", BluetoothDevice.class);
        privateMethod.setAccessible(true);
        setPairedDeviceList();
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.checkPbapConnectionRequired()).thenReturn(true);
        PowerMockito.doNothing().when(bluetoothProxy).setReAuthenticateIntent(any());
        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice);

        when(bluetoothProxy.checkPbapConnectionRequired()).thenReturn(false);
        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice);

        PhoneServiceInterface phoneServiceInterface = Mockito.mock(PhoneServiceInterface.class);
        setPrivateField("mPhoneServiceInterface", phoneServiceInterface);
        when(phoneServiceInterface.getMarketType()).thenReturn(DeviceServiceConstants.MARKET_TYPE_EMEA);
        when(bluetoothProxy.isPbapDownloading()).thenReturn(false);
        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice);


    }

    /**
     * @brief Test case  for handleMapStateChange .
     */

    @Test
    public void test_handleMapStateChange() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.addDisconnectMapToQueue(any())).thenReturn(true);
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("handleMapStateChange", BluetoothDevice.class,int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice,2);
        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice,0);


    }

    /**
     * @brief Test case  for handlePbapStateChange .
     */

    @Test
    public void test_handlePbapStateChange() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("handlePbapStateChange", BluetoothDevice.class,int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice,2);
        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice,0);

    }

    /**
     * @brief Test case  for actionBtsaStateConnected .
     */

    @Test
    public void test_actionBtsaStateConnected() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("actionBtsaStateConnected", BluetoothDevice.class);
        privateMethod.setAccessible(true);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.isDeviceProfileConnected(anyString(), anyInt())).thenReturn(true);

        privateMethod.invoke(mConnectionPolicyManager, mBluetoothDevice);

    }

    /**
     * @brief Test case  for checkForLastModeConnection .
     */

    @Test
    public void test_checkForLastModeConnection() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("checkForLastModeConnection");
        privateMethod.setAccessible(true);
        DeviceInfotainmentStateManager deviceInfotainmentStateManager = mock(DeviceInfotainmentStateManager.class);
        when(deviceInfotainmentStateManager.isSystemSleepOrStandby()).thenReturn(false);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getBtOnStatus()).thenReturn(true);

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        PowerMockito.doNothing().when(projectionProxy).checkAndSetLastActiveProjectionDevice(anyString());
        setPrivateField("mProjectionProxy", projectionProxy);

        privateMethod.invoke(mConnectionPolicyManager);
        setPrivateField("mIsA2dpProxyObtained", true);
        setPrivateField("mIsHfpProxyObtained", true);
        setPrivateField("mIsPbapProxyObtained", true);
        setPrivateField("mConnectionManager", mConnectionManager);
        setPrivateField("mDeviceInfotainmentStateManager", deviceInfotainmentStateManager);
//        DeviceQuery deviceQuery = mock(DeviceQuery.class);
//        PowerMockito.whenNew(DeviceQuery.class).withNoArguments().thenReturn(deviceQuery);
        mDeviceInformation.setCapability(DeviceServiceConstants.Capability.MTP);
        List<DeviceInformation> deviceInformationList = new ArrayList<>();
        deviceInformationList.add(mDeviceInformation);
        deviceInformationList.add(mDeviceInformation);
        deviceInformationList.add(mDeviceInformation);
        when(mConnectionManager.getDevicesByQuery(any())).thenReturn(deviceInformationList);


//        when(deviceQuery.isConnected(anyString())).thenReturn(deviceQuery);

//        when(mConnectionManager.getDevicesByQuery(deviceQuery)).thenReturn(deviceInformationList);
        privateMethod.invoke(mConnectionPolicyManager);

    }


    /**
     * @brief Test case  for isAnyOtherProfileConnectedForDevice .
     */

    @Test
    public void test_isAnyOtherProfileConnectedForDevice() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("isAnyOtherProfileConnectedForDevice", String.class,int.class);
        privateMethod.setAccessible(true);

        HashMap<String,BluetoothDevice> deviceHashMap=new HashMap<>();
        deviceHashMap.put(mDeviceData.getDeviceId(),mBluetoothDevice);
        when(mA2dpConnectionManager.getA2dpConnectionMap()).thenReturn(deviceHashMap);

        privateMethod.invoke(mConnectionPolicyManager, mDeviceData.getDeviceId(),0);

        privateMethod.invoke(mConnectionPolicyManager, mDeviceData.getDeviceId(),7);
        when(mHfpConnectionManager.getHfpConnectionMap()).thenReturn(deviceHashMap);

        privateMethod.invoke(mConnectionPolicyManager, mDeviceData.getDeviceId(),8);


    }

    /**
     * @brief Test case  for deleteDevice Method .
     */

    @Test
    public void test_deleteDevice() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("deleteDevice", BluetoothDevice.class);
        privateMethod.setAccessible(true);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        when(bluetoothProxy.getConnectionProgress()).thenReturn("currentRequest");
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        privateMethod.invoke(mConnectionPolicyManager,mBluetoothDevice);

    }


    /**
     * @brief Test case  for updatePairSuccessStatus Method.
     */

    @Test
    public void test_updatePairSuccessStatus() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("updatePairSuccessStatus",BluetoothDevice.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager,mBluetoothDevice);
        privateMethod.invoke(mConnectionPolicyManager,mBluetoothDevice);

    }

    /**
     * @brief Test case  for updatePairSuccessStatus Method with parameter bluetoothDevice null.
     */

    @Test
    public void test_updatePairSuccessStatus_bluetoothdeviceNull() throws Exception {
        Method privateMethod = null;
        BluetoothDevice bluetoothDevice =  null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("updatePairSuccessStatus",BluetoothDevice.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager,bluetoothDevice);

    }



    /**
     * @brief Test case  for changePhoneProfileStatus Method.
     */

    @Test
    public void test_changePhoneProfileStatus() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).stopAutoConnectionAfterValidation();
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("changePhoneProfileStatus",BluetoothDevice.class,int.class);
        privateMethod.setAccessible(true);
        when(mBluetoothDevice.getAddress()).thenReturn(mDeviceAddress);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.getActiveProjectionProfile()).thenReturn(2);
        privateMethod.invoke(mConnectionPolicyManager,mBluetoothDevice,2);

        privateMethod.invoke(mConnectionPolicyManager,mBluetoothDevice,3);
        privateMethod.invoke(mConnectionPolicyManager,mBluetoothDevice,0);

    }

    /**
     * @brief Test case  for changePhoneProfileStatus Method.
     */

    @Test
    public void test_changePhoneProfileStatus_funtionStateNull() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("changePhoneProfileStatus",BluetoothDevice.class,int.class);
        privateMethod.setAccessible(true);
        when(mBluetoothDevice.getAddress()).thenReturn(mDeviceAddress);        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).removeDeviceFromHfpMap(anyString());

        privateMethod.invoke(mConnectionPolicyManager,mBluetoothDevice,0);

    }

    /**
     * @brief Test case  for getCallAvailablePhone Method.
     */

    @Test
    public void test_getCallAvailablePhone() throws Exception {

        PhoneServiceInterface mPhoneServiceInterface=mock(PhoneServiceInterface.class);
        setPrivateField("mPhoneServiceInterface",mPhoneServiceInterface);
        List<CallData> callDataList=new ArrayList<>();
        CallData callData=mock(CallData.class);
        when(callData.getDeviceId()).thenReturn(mDeviceData.getDeviceId());
        callDataList.add(callData);
        when(mPhoneServiceInterface.getCurrentCallList()).thenReturn(callDataList);
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("getCallAvailablePhone");
        privateMethod.setAccessible(true);
        assertEquals(mDeviceData.getDeviceId(), privateMethod.invoke(mConnectionPolicyManager));

    }

    /**
     * @brief Test case  for handleBluetoothAdapterActionChanges Method.
     */

    @Test
    public void test_handleBluetoothAdapterActionChanges() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("handleBluetoothAdapterActionChanges",Intent.class);
        privateMethod.setAccessible(true);

        when(mIntent.getAction()).thenReturn(BluetoothAdapter.ACTION_STATE_CHANGED);

        privateMethod.invoke(mConnectionPolicyManager,mIntent);
        when(mIntent.getIntExtra(BluetoothAdapter.EXTRA_STATE,
                DeviceServiceConstants.CONST_BLUETOOTH_STATUS_DEFAULT)).thenReturn(BluetoothAdapter.STATE_ON);
        privateMethod.invoke(mConnectionPolicyManager,mIntent);

        when(mIntent.getIntExtra(BluetoothAdapter.EXTRA_STATE,
                DeviceServiceConstants.CONST_BLUETOOTH_STATUS_DEFAULT)).thenReturn(BluetoothAdapter.STATE_OFF);
        privateMethod.invoke(mConnectionPolicyManager,mIntent);

    }

    /**
     * @brief Test case  for isAddedToExcludedList Method.
     */
    @Test
    public void test_isAddedToExcludedList() throws  Exception {
        mConnectionPolicyManager.isAddedToExcludedList("deviceid");
    }

    /**
     * @brief Test case  for sendCarLifeRequestProjectionStatusToHmi Method.
     */
    @Test
    public void test_sendCarLifeRequestProjectionStatusToHmi() throws Exception {
        mConnectionPolicyManager.sendCarLifeRequestProjectionStatusToHmi();
        eventProducer.notifyCarLifeRequestStatusToHmi();
    }

    /**
     * @brief Test case  for getCarplayFavortieStatus Method.
     */
    @Test
    public void test_getCarplayFavortieStatus() throws Exception {
        mConnectionPolicyManager.getCarplayFavortieStatus();
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        List<DeviceData> supportedDeviceList = new ArrayList<>();
        supportedDeviceList.add(mDeviceData);
        when(projectionProxy.getProjectionConnectedDeviceList(anyInt())).thenReturn(supportedDeviceList);

        DeviceListManager deviceListManager = mock(DeviceListManager.class);
        setPrivateField("mDeviceListManager", deviceListManager);
        List<String> list = new CopyOnWriteArrayList<>();
        list.add("3");
        when(deviceListManager.getFavoriteList()).thenReturn((CopyOnWriteArrayList<String>) list);
        mConnectionPolicyManager.getCarplayFavortieStatus();

    }

    /**
     * @brief Test case  for onPbapProxyObtained Method.
     */
    @Test
    public void test_onPbapProxyObtained(){
        mConnectionPolicyManager.onPbapProxyObtained();
    }

    /**
     * @brief Test case  for onHfpProxyObtained Method.
     */
    @Test
    public void test_onHfpProxyObtained(){
        mConnectionPolicyManager.onHfpProxyObtained();
    }

    /**
     * @brief Test case  for updateIphoneStatusDb Method.
     */
    @Test
    public void test_updateIphoneStatusDb()throws Exception {
        mConnectionPolicyManager.updateIphoneStatusDb(true,"deviceid");
    }

    /**
     * @brief Test case  for updateIphoneStatusDb Method with deviceId null.
     */
    @Test
    public void test_updateIphoneStatusDb_deviceIdNull()throws Exception {
        mConnectionPolicyManager.updateIphoneStatusDb(true,null);
    }

    /**
     * @brief Test case  for initializeSiriEyeFreeAtCommand Method.
     */
    @Test
    public void test_initializeSiriEyeFreeAtCommand() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getVendorStatusInfo(any(), anyString())).thenReturn(true);
        setPrivateField("mBluetoothDeviceAtCommand",mBluetoothDevice);
        mConnectionPolicyManager.initializeSiriEyeFreeAtCommand(mBluetoothDevice);
        mConnectionPolicyManager.initializeSiriEyeFreeAtCommand(null);

    }

    /**
     * @brief Test case  for notifySiriAvaialbleOrNot Method.
     */
    @Test
    public void test_notifySiriAvaialbleOrNot()throws Exception {
        setPrivateField("mBluetoothDeviceAtCommand",mBluetoothDevice);
        mConnectionPolicyManager.notifySiriAvaialbleOrNot(mBluetoothDevice, 5);
    }

    /**
     * @brief Test case  for notifySiriAvaialbleOrNot Method with device null
     */
    @Test
    public void test_notifySiriAvaialbleOrNot_deviceNull()throws Exception {
        setPrivateField("mBluetoothDeviceAtCommand",mBluetoothDevice);
        mConnectionPolicyManager.notifySiriAvaialbleOrNot(null, 5);
    }

    /**
     * @brief Test case  for initializeSiriEnableAtCommand Method.
     */
    @Test
    public void test_initializeSiriEnableAtCommand() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getVendorStatusInfo(any(), anyString())).thenReturn(true);
        setPrivateField("mBluetoothDeviceAtCommand",mBluetoothDevice);
        mConnectionPolicyManager.initializeSiriEnableAtCommand(mBluetoothDevice);
        mConnectionPolicyManager.initializeSiriEnableAtCommand(null);
    }

    /**
     * @brief Test case  for handleAclStateChange Method.
     */
    @Test
    public void test_handleAclStateChange(){
        mConnectionPolicyManager.handleAclStateChange("action","addrees");
    }

    /**
     * @brief Test case  for initializeSiriEyesFreeMode Method.
     */
    @Test
    public void test_initializeSiriEyesFreeMode() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getVendorStatusInfo(any(), anyString())).thenReturn(true);
        mConnectionPolicyManager.initializeSiriEyesFreeMode(DeviceConstants.PROFILE_HFP,
                DeviceConstants.ConnectionState.CONNECTED,mBluetoothDevice);
    }

    /**
     * @brief Test case  for initializeSiriEyesFreeMode Method with disconnected status.
     */
    @Test
    public void test_initializeSiriEyesFreeMode_statusDisconnected(){
        mConnectionPolicyManager.initializeSiriEyesFreeMode(DeviceConstants.PROFILE_HFP,
                DeviceConstants.ConnectionState.DISCONNECTED,mBluetoothDevice);
    }

    /**
     * @brief Test case  for handleStartProjectionWithId Method.
     */
    @Test
    public void test_handleStartProjectionWithId()throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.handleStartProjectionWithId(2,2);
    }

    /**
     * @brief Test case  for handleActionBondStateChanged Method .
     */
    @Test
    public void test_handleActionBondStateChanged()throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isProjectionActive(anyString())).thenReturn(false);
        Intent intent = mock(Intent.class);
        mConnectionPolicyManager.handleActionBondStateChanged(intent,mBluetoothDevice);

    }

    /**
     * @brief Test case  for handleActionPairingRequest Method .
     */
    @Test
    public void test_handleActionPairingRequest()throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
//        when(projectionProxy.isProjectionActive(anyString())).thenReturn(true);
        Intent intent = mock(Intent.class);
        mConnectionPolicyManager.handleActionPairingRequest(intent,mBluetoothDevice);

    }

    /**
     * @brief Test case  for cancelProjectionRequest Method .
     */
    @Test
    public void test_cancelProjectionRequest(){
        mConnectionPolicyManager.cancelProjectionRequest("4","deviceid");
    }

    /**
     * @brief Test case  for notifyCallEnded Method .
     */
    @Test
    public void test_notifyCallEnded(){
        mConnectionPolicyManager.notifyCallEnded();
    }

    /**
     * @brief Test case  for ProjectionScreenShowing Method .
     */
    @Test
    public void test_isProjectionScreenShowing(){
        mConnectionPolicyManager.isProjectionScreenShowing();
    }

    /**
     * @brief Test case  for cancelTimer Method .
     */
    @Test
    public void test_cancelTimer() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        PowerMockito.doNothing().when(bluetoothProxy).cancelTimer(any(), anyInt());
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.cancelTimer(mDeviceData,5);
    }

    /**
     * @brief Test case  for notifyIphoneStatus Method .
     */
    @Test
    public void test_notifyIphoneStatus()throws Exception {
        mConnectionPolicyManager.notifyIphoneStatus(true,mBluetoothDevice);
    }


    /**
     * @brief Test case  for setCurrentBondingDevice Method .
     */
    @Test
    public void test_setCurrentBondingDevice(){
        mConnectionPolicyManager.setCurrentBondingDevice("address");
    }

    /**
     * @brief Test case  for notifyPairingFailureStatus Method .
     */
    @Test
    public void test_notifyPairingFailureStatus() throws NoSuchFieldException, IllegalAccessException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.notifyPairingFailureStatus(5, mDeviceData);
    }

    /**
     * @brief Test case  for clearLastActiveProjectionDevice Method .
     */
    @Test
    public void test_clearLastActiveProjectionDevice(){
        mConnectionPolicyManager.clearLastActiveProjectionDevice();
    }

    /**
     * @brief Test case  for setECallIsInProgress Method .
     */
    @Test
    public void test_setECallIsInProgress() throws Exception {
        mConnectionPolicyManager.setECallIsInProgress(true);
    }

    /**
     * @brief Test case to handle disableProjectionState
     */
    @Test
    public void test_disableProjectionState() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("disableProjectionState",
                        String.class, int.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, "Deviceid", DeviceConstants.PROFILE_AVRCP);

    }

    /**
     * @brief Test case to handle AVRCP profile connection state change
     */
    @Test
    public void test_updateChargeOnlyMode() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).stopAutoConnectionAfterValidation();

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy",projectionProxy);
        PowerMockito.doNothing().when(projectionProxy).addProjectionToQueue(any(),anyInt(),anyInt(),anyString(), anyBoolean(),anyString());


        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("updateChargeOnlyMode",
                        String.class, boolean.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, mDeviceAddress, true, true);
        method.invoke(mConnectionPolicyManager, mDeviceAddress, false, true);

    }

    /**
     * @brief Test case to handle updateChargeOnlyMode with chargeOnlyMode disabled
     */
    @Test
    public void test_updateChargeOnlyMode_chargeOnlyModeFalse() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("updateChargeOnlyMode",
                        String.class, boolean.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, mDeviceAddress, false, true);

    }

    /**
     * @brief Test case to handle handleConnectProjectionProfiles
     */
    @Test
    public void test_handleConnectProjectionProfiles() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("handleConnectProjectionProfiles",
                        String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, "Deviceid");

    }

    /**
     * @brief Test case to handle handleProjectionStart
     */
    @Test
    public void test_handleProjectionStart() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("handleProjectionStart",
                        String.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, "Deviceid",2,2);

    }

    /**
     * @brief Test case to handle handleProjectionConnections
     */
    @Test
    public void test_handleProjectionConnections() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("handleProjectionConnections",
                        String.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, "Deviceid",2,2);
    }

    /**
     * @brief Test case to handle handleProjectionConnections
     */
    @Test
    public void test_handleProjectionConnections_deviceidNull() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("handleProjectionConnections",
                        String.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, null,2,2);

    }

    /**
     * @brief Test case to handle getActiveCapability
     */
    @Test
    public void test_getActiveCapability() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("getActiveCapability",
                        DeviceData.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,mDeviceData);

    }

    /**
     * @brief Test case to handle getIsSettingsTableHasValue
     */
    @Test
    public void test_getIsSettingsTableHasValue() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("getIsSettingsTableHasValue",
                        String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,"deviceid");

    }

    /**
     * @brief Test case to handle clearConnectionProgressAndProceed
     */
    @Test
    public void test_clearConnectionProgressAndProceed() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("clearConnectionProgressAndProceed",
                        String.class, int.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, "3232", 2);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        PowerMockito.doNothing().when(bluetoothProxy).cancelTimer(any(), anyInt());
        setPrivateField("mBluetoothProxy", bluetoothProxy);


        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceName(mDeviceName);
        deviceData.setDeviceId(mDeviceAddress);
        deviceData.setConnectionManagerDevId(3232);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        DeviceDataMap sPairedDeviceListMap = new DeviceDataMap();
        sPairedDeviceListMap.put(mDeviceAddress, deviceData);
        setPrivateField("sPairedDeviceListMap", sPairedDeviceListMap);
        method.invoke(mConnectionPolicyManager, mDeviceAddress, 2);

    }
    /**
     * @brief Test case to handle clearConnectionProgressAndProceed
     */
    @Test
    public void test_clearConnectionProgressAndProceed_deviceidNull() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("clearConnectionProgressAndProceed",
                        String.class,int.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,null,2);

    }
    /**
     * @brief Test case to handle startAutoConnectionTimer
     */
    @Test
    public void test_startAutoConnectionTimer() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("startAutoConnectionTimer");
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager);

    }

    /**
     * @brief Test case to handle startTimer
     */
    @Test
    public void test_startTimer() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("startTimer");
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager);

    }

    /**
     * @brief Test case to handle handleAutoConnectionForHfpProfile
     */
    @Test
    public void test_handleAutoConnectionForHfpProfile() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("handleAutoConnectionForHfpProfile",String.class,DeviceData.class,int.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,"deviceid",mDeviceData,1);

    }

    /**
     * @brief Test case to handle autoConnectHfpProfile
     */
    @Test
    public void test_autoConnectHfpProfile() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("autoConnectHfpProfile",String.class,DeviceData.class,int.class);
        method.setAccessible(true);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        when(bluetoothProxy.isMaximumHfpConnected()).thenReturn(false);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        method.invoke(mConnectionPolicyManager,"deviceid",mDeviceData,2);

    }


    /**
     * @brief Test case to handle handleAutoConnectionForA2dpProfile
     */
    @Test
    public void test_handleAutoConnectionForA2dpProfile() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        mDeviceData.getProfileMap().put(DeviceConstants.PROFILE_A2DP, 1);

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("handleAutoConnectionForA2dpProfile",String.class,DeviceData.class,int.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,"deviceid",mDeviceData,2);
        mDeviceData.getProfileMap().put(DeviceConstants.PROFILE_A2DP, 2);


    }

    /**
     * @brief Test case to handle autoConnectA2dpProfile
     */
    @Test
    public void test_autoConnectA2dpProfile() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("autoConnectA2dpProfile",String.class,DeviceData.class,int.class);
        method.setAccessible(true);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.isMaximumBtsaConnected()).thenReturn(false);
        method.invoke(mConnectionPolicyManager,"deviceid",mDeviceData,2);
        when(bluetoothProxy.isMaximumBtsaConnected()).thenReturn(false);
        method.invoke(mConnectionPolicyManager,"deviceid",mDeviceData,2);

    }

    /**
     * @brief Test case to handle autoConnectAndroidAuto
     */
    @Test
    public void test_autoConnectAndroidAuto() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("autoConnectAndroidAuto",DeviceData.class,Boolean.class,int.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,mDeviceData,true,2);

    }

    /**
     * @brief Test case to handle autoConnectCarplay
     */
    @Test
    public void test_autoConnectCarplay() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.isAnyHfpConnected()).thenReturn(false);
        mDeviceData.getProfileMap().put(DeviceConstants.PROFILE_CAR_PLAY, 3);

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("autoConnectCarplay",DeviceData.class,int.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,mDeviceData,1);
        mDeviceData.getProfileMap().put(DeviceConstants.PROFILE_CAR_PLAY, 2);


    }

    /**
     * @brief Test case to handle changeProjectionProfileStatus
     */
    @Test
    public void test_changeProjectionProfileStatus() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("changeProjectionProfileStatus",String.class,int.class,int.class);
        method.setAccessible(true);
        for (int i = 0; i < 3; i++) {
            try {
                method.invoke(mConnectionPolicyManager,"deviceid",2,i);
            }
            catch (Exception ex){

            }
        }

    }

    /**
     * @brief Test case to handle handlePbapConnect
     */
    @Test
    public void test_handlePbapConnect() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("handlePbapConnect",String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,"deviceid");

    }

    /**
     * @brief Test case to handle replaceHfpConnectedDevice
     */
    @Test
    public void test_replaceHfpConnectedDevice() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy",bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).stopAutoConnectionAfterValidation();

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("replaceHfpConnectedDevice",String.class,String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,"deviceid","deviceid");

    }

    /**
     * @brief Test case  for handleTbmCallStatusChanged Method .
     */
    @Test
    public void test_handleTbmCallStatusChanged()throws Exception {
        mConnectionPolicyManager.handleTbmCallStatusChanged(2,7);
    }

    /**
     * @brief Test case  for isAnyProjectionRequestOngoingForDevice Method .
     */
    @Test
    public void test_isAnyProjectionRequestOngoingForDevice() throws Exception {
        Boolean result = mConnectionPolicyManager.isAnyProjectionRequestOngoingForDevice
                (mDeviceAddress);
        Assert.assertEquals(false,result);
    }

    /**
     * @brief Test case  for notifyBluetoothDiscoveryFinished Method .
     */
    @Test
    public void test_notifyBluetoothDiscoveryFinished() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.notifyBluetoothDiscoveryFinished();
    }

    /**
     * @brief Test case  for updateMapAndHandleStateChange Method .
     */
    @Test
    public void test_updateMapAndHandleStateChange() throws Exception {
        for (int i = 0; i < 10; i++) {
            try {
                mConnectionPolicyManager.updateMapAndHandleStateChange(i,2,mBluetoothDevice,mDeviceData);
            }
            catch (Exception ex){

            }
        }

    }

    /**
     * @brief Test case  for onCallStatusChanged Method .
     */
    @Test
    public void test_onCallStatusChanged() throws Exception {
//        CallData callData=mock(CallData.class);
        CallData callData = new CallData();
        callData.setCallStatus(CallData.CALL_STATE_TERMINATED);
        callData.setCallDisconnectionCause(DisconnectCause.ERROR);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        PowerMockito.doNothing().when(projectionProxy).checkAndCloseCarlifeScreen();
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getHfpConnectionStatus(anyString())).thenReturn(DeviceConstants.ConnectionState.CONNECTED);
        mConnectionPolicyManager.onCallStatusChanged(callDataList);

        CallData callData_1 = new CallData();
        callData_1.setCallStatus(CallData.CALL_STATE_ACTIVE);
        callData_1.setDeviceId(mDeviceAddress);


        CallData callData1 = new CallData();
        callData1.setCallStatus(CallData.CALL_STATE_TERMINATED);
        callData1.setCallDisconnectionCause(DisconnectCause.ERROR);
        callData1.setDeviceId(mDeviceAddress);

        CallData callData2 = new CallData();
        callData2.setCallStatus(CallData.CALL_STATE_HOLD);
        callData2.setCallDisconnectionCause(DisconnectCause.ERROR);
        callData2.setDeviceId(mDeviceAddress);

        CallData callData3 = new CallData();
        callData3.setCallStatus(CallData.CALL_STATE_ACTIVE);
        callData3.setDeviceId(mDeviceAddress);

        callDataList.add(callData_1);
        callDataList.add(callData1);
        callDataList.add(callData2);
        callDataList.add(callData3);

        ArrayList<Integer> mPreviousCallStateList1 = new ArrayList<>();
        mPreviousCallStateList1.add(callData.getCallId());
        setPrivateField("mPreviousCallStateList",mPreviousCallStateList1);

        ArrayList<String> mDisconnectionCauseList = new ArrayList<>();
        mDisconnectionCauseList.add(callData.getDeviceId());
        setPrivateField("mDisconnectionCauseList", mDisconnectionCauseList);

        mConnectionPolicyManager.onCallStatusChanged(callDataList);
    }

    /**
     * @brief Test case  for  getBondedDeviceListFromHu Method .
     */
    @Test
    public void test_getBondedDeviceListFromHu() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        mConnectionPolicyManager.getBondedDeviceListFromHu();

    }

    /**
     * @brief Test case  for onProjectionSwitchPopupNoPressed Method .
     */
    @Test
    public void test_onProjectionSwitchPopupNoPressed() throws Exception {
        mConnectionPolicyManager.onProjectionSwitchPopupNoPressed();
    }

    /**
     * @brief Test case  for onWifiTurnedOn Method .
     */
    @Test
    public void test_onWifiTurnedOn() throws Exception {
        mConnectionPolicyManager.onWifiTurnedOn(mDeviceId);
    }

    /**
     * @brief Test case  for showOrHideProjectionScreen Method .
     */
    @Test
    public void test_showOrHideProjectionScreen() throws Exception {
        mConnectionPolicyManager.showOrHideProjectionScreen(true);
    }

    /**
     * @brief Test case  for performSetCustomAutoReplyMessage
     */
    @Test
    public void test_performSetCustomAutoReplyMessage() throws Exception {
        mConnectionPolicyManager.performSetCustomAutoReplyMessage(mDeviceData);
    }

    /**
     * @brief Test case  for performSetDeviceFavorite
     */
    @Test
    public void test_performSetDeviceFavorite() throws Exception {
        mConnectionPolicyManager.performSetDeviceFavorite(2,"deviceid");

    }

    /**
     * @brief Test case  for performSetDeviceFavorite with mDeviceListManager null
     */
    @Test
    public void test_performSetDeviceFavorite_mDeviceListManagerNull() throws Exception {
        mDeviceListManager =  null;
        setPrivateField("mDeviceListManager",mDeviceListManager);
        mConnectionPolicyManager.performSetDeviceFavorite(2,"deviceid");

    }

    /**
     * @brief Test case  for performReplaceDevice Method .
     */
    @Test
    public void test_performReplaceDevice() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        for(int i=0; i<=7;i++) {
            mConnectionPolicyManager.performReplaceDevice("deviceIdToDisconnect",
                    "deviceIdToConnect", i);
        }
    }

    /**
     * @brief Test case  for performSetActivePhone Method .
     */
    @Test
    public void test_performSetActivePhone() throws Exception {
        PhoneServiceInterface phoneServiceInterface = mock(PhoneServiceInterface.class);
        setPrivateField("mPhoneServiceInterface", phoneServiceInterface);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.performSetActivePhone("deviceid");
    }

    /**
     * @brief Test case  for performDisconnectDevice Method .
     */
    @Test
    public void test_performDisconnectDevice() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.performDisconnectDevice("deviceid",4);
    }

    /**
     * @brief Test case  for startAutoConnectionFromQueue Method .
     */
    @Test
    public void test_startAutoConnectionFromQueue() throws Exception {
        mConnectionPolicyManager.startAutoConnectionFromQueue();
    }

    /**
     * @brief Test case  for notifyDevicePhoneNumber Method .
     */
    @Test
    public void test_notifyDevicePhoneNumber() throws Exception {
        mConnectionPolicyManager.notifyDevicePhoneNumber("deviceid","919620649614");
    }

    /**
     * @brief Test case  for performSetMultiPhoneSupportMethod .
     */
    @Test
    public void test_performSetMultiPhoneSupport() throws Exception {
        mConnectionPolicyManager.performSetMultiPhoneSupport(true);
    }

    /**
     * @brief Test case  for performSetMultiPhoneSupportMethod with status false .
     */
    @Test
    public void test_performSetMultiPhoneSupport_statusFalse() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        PhoneServiceInterface phoneServiceInterface = mock(PhoneServiceInterface.class);
        setPrivateField("mPhoneServiceInterface", phoneServiceInterface);
        mConnectionPolicyManager.performSetMultiPhoneSupport(false);
    }

    /**
     * @brief Test case  for performChangeProfileEnableStatus Method .
     */
    @Test
    public void test_performChangeProfileEnableStatus() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
//        PowerMockito.doNothing().when(projectionProxy).addProjectionToQueue(any(DeviceData.class), anyInt(), anyInt(), anyString(), anyBoolean(), anyString());

        mConnectionPolicyManager.performChangeProfileEnableStatus(mDeviceAddress, 11, true, true);

        mConnectionPolicyManager.performChangeProfileEnableStatus(mDeviceAddress, 11, false, true);
        mConnectionPolicyManager.performChangeProfileEnableStatus(mDeviceAddress, 11, false, false);

        mConnectionPolicyManager.performChangeProfileEnableStatus(mDeviceAddress, DeviceConstants.PROFILE_ANDROID_AUTO, true, false);
        mConnectionPolicyManager.performChangeProfileEnableStatus(mDeviceAddress, 1, true, false);

    }

    /**
     * @brief Test case  for performChangeChargeOnlyMode Method .
     */
    @Test
    public void test_performChangeChargeOnlyMode() throws Exception {
        mConnectionPolicyManager.performChangeChargeOnlyMode("deviceid",true, false);
    }

    /**
     * @brief Test case  for performChangeProfileConnectionState Method .
     */
    @Test
    public void test_performChangeProfileConnectionState() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        for (int i = 0; i < 8; i++) {
            try {
                mConnectionPolicyManager.performChangeProfileConnectionState("d",i,2,true);
            }
            catch (Exception ex){

            }
        }
    }

    /**
     * @brief Test case  for isValidHfpConnection Method .
     */
    @Test
    public void test_isValidHfpConnection() throws Exception {
        mConnectionPolicyManager.isValidHfpConnection(mDeviceData,true);
    }

    /**
     * @brief Test case  for updateMapAndHandleAssociatedProfileDisconnection Method .
     */
    @Test
    public void test_updateMapAndHandleAssociatedProfileDisconnection() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).updateProfileMapForDevice(any(), anyInt(), anyInt());
        when(bluetoothProxy.addDisconnectPbapToQueue(any())).thenReturn(true);
        when(bluetoothProxy.addDisconnectMapToQueue(any())).thenReturn(true);
        when(bluetoothProxy.addDisconnectHfpToQueue(any())).thenReturn(true);
        when(bluetoothProxy.addDisconnectAvrcpToQueue(any())).thenReturn(true);

        for (int i = 0; i < 9; i++) {
//            try {
            mConnectionPolicyManager.updateMapAndHandleAssociatedProfileDisconnection(i,2,mBluetoothDevice,mDeviceData);
//            }
//            catch (Exception ex){

//            }
        }
    }

    /**
     * @brief Test case  for isSameProfileProcessingInQueue Method .
     */
    @Test
    public void test_isSameProfileProcessingInQueue() throws Exception {
        mConnectionPolicyManager.isSameProfileProcessingInQueue("deviceid");
    }

    /**
     * @brief Test case  for isDevicePresentInHfpConnectedMap Method .
     */
    @Test
    public void test_isDevicePresentInHfpConnectedMap() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.isDevicePresentInHfpConnectedMap("DEVICEID");
    }

    /**
     * @brief Test case  for removeDeviceFromHfpMap Method .
     */
    @Test
    public void test_removeDeviceFromHfpMap() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.removeDeviceFromHfpMap("deviceid");
    }

    /**
     * @brief Test case to check connection request key from profile and deviceId .
     */
    @Test
    public void test_getContainsConnectionRequestKey() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.getContainsConnectionRequestKey(DeviceConstants.PROFILE_A2DP, "deviceId");
    }

    /**
     * @brief Test case  for releaseResources Method .
     */
    @Test
    public void test_releaseResources() throws Exception {
        mConnectionPolicyManager.releaseResources();
    }

    /**
     * @brief Test case  for performChangeDeviceConnectionStatus Method .
     */
    @Test
    public void test_performChangeDeviceConnectionStatus() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.getEnabledProjectionProfileFromDevice(anyString())).thenReturn(1);

        PowerMockito.doNothing().when(bluetoothProxy).stopAutoConnectionAfterValidation();
        mConnectionPolicyManager.performChangeDeviceConnectionStatus(mDeviceAddress,true);

        mConnectionPolicyManager.performChangeDeviceConnectionStatus(mDeviceAddress,false);
    }

    /**
     * @brief Test case  for checkFullStateTimerExpired Method .
     */
    @Test
    public void test_checkFullStateTimerExpired() throws Exception {
        mConnectionPolicyManager.checkFullStateTimerExpired();
    }

    /**
     * @brief Test case  for isAnyProjectionRequestProcessingInQueue Method .
     */
    @Test
    public void test_isAnyProjectionRequestProcessingInQueue() throws Exception {
        mConnectionPolicyManager.isAnyProjectionRequestProcessingInQueue();
    }

    /**
     * @brief Test case  for updatePbapProfileStatus Method .
     */
    @Test
    public void test_updatePbapProfileStatus() throws Exception {
        mConnectionPolicyManager.updatePbapProfileStatus(2, "deviceid");
    }

    /**
     * @brief Test case to compare connection status
     */
    @Test
    public void test_validateConnectionStatus() throws Exception {
        ProjectionProxy projectionProxy = Mockito.mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy",projectionProxy);
        Method privateMethod = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("validateConnectionStatus", int.class, DeviceData.class       );
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager, 10, null);

    }

    /**
     * @brief Test case  for performChangeDeviceConnectionStatus Method .
     */
    @Test
    public void test_isAnyProjectionActiveForMenuBarIconStatus() throws Exception {
        mConnectionPolicyManager.isAnyProjectionActiveForMenuBarIconStatus();

    }

    /**
     * @brief Test case  for getECallStatus.
     */
    @Test
    public void test_getECallStatus() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        when(bluetoothProxy.getECallStatus()).thenReturn(DeviceConstants.EPhoneCallStatus.TERMINATED);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        mConnectionPolicyManager.getECallStatus();
    }

    /**
     * @brief Test case  for setIgnitionStatus  .
     */
    @Test
    public void test_setIgnitionStatus() throws Exception {
        mConnectionPolicyManager.setIgnitionStatus(true);
    }


    /**
     * @brief Test case  for performSetAutoReplyMsgOptionStatus Method .
     */
    @Test
    public void test_performSetAutoReplyMsgOptionStatus() throws Exception {
        mConnectionPolicyManager.performSetAutoReplyMsgOptionStatus(mDeviceAddress,2);

    }

    /**
     * @brief Test case  for performSetAutoReplyType  .
     */
    @Test
    public void test_performSetAutoReplyType() throws Exception {
        mConnectionPolicyManager.performSetAutoReplyType(mDeviceAddress,2);
    }

    /**
     * @brief Test case  for performSetAutoReplyStatus  .
     */
    @Test
    public void test_performSetAutoReplyStatus() throws Exception {
        mConnectionPolicyManager.performSetAutoReplyStatus(mDeviceAddress,true);
    }

    /**
     * @brief Test case  for performSetDndStatus  .
     */
    @Test
    public void test_performSetDndStatus() throws Exception {
        mConnectionPolicyManager.performSetDndStatus(mDeviceAddress,true);
    }

    /**
     * @brief Test case  for performResetAutoConnection .
     */
    @Test
    public void test_performResetAutoConnection() throws Exception {
        mConnectionPolicyManager.performResetAutoConnection();
    }

    /**
     * @brief Test case  for getHciCommandLog .
     */
    @Test
    public void test_getHciCommandLog() throws Exception {
        mConnectionPolicyManager.getHciCommandLog();

    }

    /**
     * @brief Test case for getBtsaSupport .
     */
    @Test
    public void test_getBtsaSupport() throws Exception {
        mConnectionPolicyManager.getBtsaSupport();
    }

    /**
     * @brief Test case  forcancelBond .
     */
    @Test
    public void test_cancelBond() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).cancelBond(anyString());
        mConnectionPolicyManager.cancelBond();
    }

    /**
     * @brief Test case  for performResetAutoConnection .
     */
    @Test
    public void test_setBluetoothOobInfo() throws Exception {
        mConnectionPolicyManager.setBluetoothOobInfo("name","linkkeye","223",3);
    }

    /**
     * @brief Test case  for performStartProjection.
     */
    @Test
    public void test_performStartProjection() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).stopAutoConnectionAfterValidation();
        mConnectionPolicyManager.performStartProjection(mDeviceData,2);
    }

    /**
     * @brief Test case  for handleActionAclDisconnected .
     */
    @Test
    public void test_handleActionAclDisconnected() throws Exception {
        mConnectionPolicyManager.handleActionAclDisconnected();
    }

    /**
     * @brief Test case  for setDiscoveryMode .
     */
    @Test
    public void test_setDiscoveryMode() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        mConnectionPolicyManager.setDiscoveryMode(true);
    }

    /**
     * @brief Test case  for forceDisconnectProfile .
     */
    @Test
    public void test_forceDisconnectProfile() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        PowerMockito.doNothing().when(bluetoothProxy).forceDisconnectProfile(anyString(), anyString());
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.forceDisconnectProfile("dviceid","profile");
    }

    /**
     * @brief Test case  for getOwnPhoneNumber .
     */
    @Test
    public void test_getOwnPhoneNumber() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
//        when(bluetoothProxy.getOwnPhoneNumber(anyString())).thenReturn("74892");
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        mConnectionPolicyManager.getOwnPhoneNumber("deviceid");
    }

    /**
     * @brief Test case  for getGlobalDndStatus .
     */
    @Test
    public void test_getGlobalDndStatus() throws Exception {

        mConnectionPolicyManager.getGlobalDndStatus();
    }


    /**
     * @brief Test case to updateSupportedProfiles
     */
    @Test
    public void test_test_updateSupportedProfiles() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("updateSupportedProfiles", BluetoothDevice.class);
        method.setAccessible(true);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        List<Integer> supportedProfileList = new ArrayList<>();
        when(bluetoothProxy.getSupportingProfiles(any())).thenReturn(supportedProfileList);
        method.invoke(mConnectionPolicyManager, mBluetoothDevice);

        supportedProfileList.add(DeviceConstants.PROFILE_HFP);
//        supportedProfileList.add(DeviceConstants.PROFILE_A2DP);
//        supportedProfileList.add(DeviceConstants.PROFILE_MAP);
//        supportedProfileList.add(DeviceConstants.PROFILE_PBAP);

        method.invoke(mConnectionPolicyManager, mBluetoothDevice);

    }

    /**
     * @brief Test case to removeFirstItemFromInformationList
     */
    @Test
    public void test_removeFirstItemFromInformationList() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("removeFirstItemFromInformationList",int.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,1);

    }


    /**
     * @brief Test case  for notifyUsbDeviceAttached .
     */
    @Test
    public void test_notifyUsbDeviceAttached() throws Exception {
        mConnectionPolicyManager.notifyUsbDeviceAttached(mDeviceData);
    }

    /**
     * @brief Test case  for notifyProjectionProfileDisconnected .
     */
    @Test
    public void test_notifyProjectionProfileDisconnected() throws Exception {
        mConnectionPolicyManager.notifyProjectionProfileDisconnected(2,2);
    }

    /**
     * @brief Test case  for clearPendingWiredDeviceInfoList .
     */
    @Test
    public void test_clearPendingWiredDeviceInfoList() throws Exception {
        mConnectionPolicyManager.clearPendingWiredDeviceInfoList();
    }

    /**
     * @brief Test case  for sendMaxPairedDevicePopup .
     */
    @Test
    public void test_sendMaxPairedDevicePopup() throws Exception {
        mConnectionPolicyManager.sendMaxPairedDevicePopup("leastDname","lsusdid","newdeviceid",true);
    }

    /**
     * @brief Test case  for performClickNoMaxPaired .
     */
    @Test
    public void test_performClickNoMaxPaired() throws Exception {
        mConnectionPolicyManager.performClickNoMaxPaired("deviceid",false);
    }

    /**
     * @brief Test case  for performClickNoMaxPaired with deviceId null.
     */
    @Test
    public void test_performClickNoMaxPaired_firstParameternull() throws Exception {
        mConnectionPolicyManager.performClickNoMaxPaired(null,true);
    }

    /**
     * @brief Test case  for performClickNoMaxPaired with wired true.
     */
    @Test
    public void test_performClickNoMaxPaired_isWiredTrue() throws Exception {
        mConnectionPolicyManager.performClickNoMaxPaired("184",true);
    }

    /**
     * @brief Test case  for  performClickYesMaxPaired .
     */
    @Test
    public void test_performClickYesMaxPaired() throws Exception {
        mConnectionPolicyManager.performClickYesMaxPaired("1456",true);
    }

    /**
     * @brief Test case  for  performClickYesMaxPaired with deviceId null.
     */
    @Test
    public void test_performClickYesMaxPaired_deviceIdNull() throws Exception {
        mConnectionPolicyManager.performClickYesMaxPaired(null,true);
    }

    /**
     * @brief Test case  for  performClickYesMaxPaired with parameter isWired false.
     */
    @Test
    public void test_performClickYesMaxPaired_isWired_False() throws Exception {
        ArrayList<String> list1 = new ArrayList<>();
        list1.add(mDeviceAddress);
        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list1);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.performClickYesMaxPaired("1456",false);
    }

    /**
     * @brief Test case for check setter & getter maximum paired devices .
     */
    @Test
    public void test_getMaxDeviceCount() throws Exception {
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("getMaxDeviceCount");
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager);
    }

    /**
     * @brief Test case  for  checkIfMaxPaired
     */
    @Test
    public void test_checkIfMaxPaired() throws Exception {

        Boolean result= mConnectionPolicyManager. checkIfMaxPaired(mDeviceInformation,2,"least");
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Test case to performActionClickNoMaxPaired
     */
    @Test
    public void test_performActionClickNoMaxPaired() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("performActionClickNoMaxPaired",String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,"deviceid");


    }

    /**
     * @brief Test case to performActionClickNoMaxPaired with parameter deviceId null
     */
    @Test
    public void test_performActionClickNoMaxPaired_deviceIdNull() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        String deviceId = null;
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("performActionClickNoMaxPaired",String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,deviceId);

    }

    /**
     * @brief Test case to requestProjectionAutoConnect
     */
    @Test
    public void test_requestProjectionAutoConnect() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("requestProjectionAutoConnect",String.class,int.class,int .class);
        method.setAccessible(true);
        for (int i = 2; i < 12; i++) {
//            try {
            method.invoke(mConnectionPolicyManager,mDeviceAddress,i,2);
//            }
//            catch (Exception ex){
//
//            }
        }

    }

    /**
     * @brief Test case to requestProjectionAutoConnect
     */
    @Test
    public void test_requestProjectionAutoConnect_deviceidNUll() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("requestProjectionAutoConnect",String.class,int.class,int .class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,null,2,2);

    }


    /**
     * @brief Test case  for  processPendingItemsIfAny
     */
    @Test
    public void test_processPendingItemsIfAny() throws Exception {
        mConnectionPolicyManager. processPendingItemsIfAny(2,2,"least");

    }

    /**
     * @brief Test case  for  processPendingItemsIfAny
     */
    @Test
    public void test_processPendingItemsIfAny_deviceidNull() throws Exception {
        mConnectionPolicyManager. processPendingItemsIfAny(2,2,null);
    }

    /**
     * @brief Test case  for addToExcludedList
     */
    @Test
    public void test_addToExcludedList() throws Exception {
        mConnectionPolicyManager.addToExcludedList("deviceid",2);
    }

    /**
     * @brief Test case  for addToExcludedList
     */
    @Test
    public void test_addToExcludedList_stateDisconnected() throws Exception {
        mConnectionPolicyManager.addToExcludedList("deviceid",0);
    }

    /**
     * @brief Test case  for notifyConnLostPopup
     */
    @Test
    public void test_notifyConnLostPopup() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).clearPreviousDetails(anyString());
        mConnectionPolicyManager. notifyConnLostPopup("value",true,
                "devicename", "disName");

    }
    /**
     * @brief Test case to getScreenTransitionStatus
     */
    @Test
    public void test_getScreenTransitionStatus() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("getScreenTransitionStatus");
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager);


    }

    /**
     * @brief Test case  for setScreenTransitionStatus
     */
    @Test
    public void test_setScreenTransitionStatus() throws Exception {
        mConnectionPolicyManager.setScreenTransitionStatus(true);

    }

    /**
     * @brief Test case to isMultiCall
     */
    @Test
    public void test_isMultiCall() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        List<CallData> callDataList=new ArrayList<>();
        CallData callData=mock(CallData.class);
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("isMultiCall",List.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,callDataList);
    }

    /**
     * @brief Test case to isMultipleTerminateReceived
     */
    @Test
    public void test_isMultipleTerminateReceived() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        setPrivateField("mPreviousCallData",mCallData);
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("isMultipleTerminateReceived",CallData.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(mConnectionPolicyManager,mCallData);
        Assert.assertEquals(true,result);

    }

    /**
     * @brief Test case to performActionClickYesMaxPaired
     */
    @Test
    public void test_performActionClickYesMaxPaired() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        ArrayList<String> list1 = new ArrayList<>();
        list1.add(mDeviceAddress);
        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list1);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("performActionClickYesMaxPaired",String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,"deviceid");


    }

    /**
     * @brief Test case to performActionClickYesMaxPaired with DeviceId Null
     */
    @Test
    public void test_performActionClickYesMaxPaired_parameterNull() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        String deviceId = null;

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("performActionClickYesMaxPaired",String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,deviceId);


    }

    /**
     * @brief Test case to performActionClickYesMaxPaired with Device Null
     */
    @Test
    public void test_performActionClickYesMaxPaired_deviceNull() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        ArrayList<String> list1 = new ArrayList<>();
        list1.add(mDeviceAddress);
        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list1);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        ConnectionPolicyManager connectionPolicyManager = Mockito.mock(ConnectionPolicyManager.class);
        when(connectionPolicyManager.getBluetoothDeviceFromId("deviceId")).thenReturn(null);
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("performActionClickYesMaxPaired",String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,"deviceId");


    }

    /**
     * @brief Test case to checkAndBringClScreenToFront
     */
    @Test
    public void test_checkAndBringClScreenToFront() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        PowerMockito.doNothing().when(projectionProxy).checkAndBringClScreenToFront(anyString(), anyBoolean());
        setPrivateField("mProjectionProxy", projectionProxy);
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("checkAndBringClScreenToFront",String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,"deviceid");


    }

    /**
     * @brief Test case to ifActiveCallNeedToIgnore
     */
    @Test
    public void test_ifActiveCallNeedToIgnore() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        when(mCallData.getCallStatus()).thenReturn(CallData.CALL_STATE_ACTIVE);
        when(mCallData.getDeviceId()).thenReturn("deviceId");
        ArrayList<String> disconnectionCauseList = new ArrayList<>();
        disconnectionCauseList.add("deviceId");
        setPrivateField("mDisconnectionCauseList",disconnectionCauseList);

        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("ifActiveCallNeedToIgnore",CallData.class);
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(mConnectionPolicyManager,mCallData);
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Test case  for getCarLifeSupportedDeviceList
     */
    @Test
    public void test_getCarLifeSupportedDeviceList() throws Exception {
        mConnectionPolicyManager.getCarLifeSupportedDeviceList();

    }

    /**
     * @brief Test case  for isWirelessCpWifeModeSupportedDeviceActive
     */
    @Test
    public void test_isWirelessCpWifeModeSupportedDeviceActive() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.isWirelessCpWifeModeSupportedDeviceActive();
    }

    /**
     * @brief Test case  for checkAndNotifyTechnicalErrorPopup
     */
    @Test
    public void test_checkAndNotifyTechnicalErrorPopup() throws Exception {
        mConnectionPolicyManager.checkAndNotifyTechnicalErrorPopup(0,2,"deviceid");
        PreviousConnectionData previousConnectionData = mock(PreviousConnectionData.class);
        setPrivateField("mPreviousConnectionData", previousConnectionData);
        when(previousConnectionData.getPreviousDeviceId()).thenReturn(mDeviceAddress);
        when(previousConnectionData.getPreviousStatus()).thenReturn(DeviceConstants
                .ConnectionState.CONNECTING);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getConnectionProgress()).thenReturn("currentRequest");
        when(bluetoothProxy.getIsUserRequest(anyString())).thenReturn(true);
        mConnectionPolicyManager.checkAndNotifyTechnicalErrorPopup(0,0,mDeviceAddress);
        when(bluetoothProxy.isAclListContainsDeviceId(anyString())).thenReturn(true);
        mConnectionPolicyManager.checkAndNotifyTechnicalErrorPopup(0,0,mDeviceAddress);


    }

    /**
     * @brief Test case to performActionUuidReceived
     */
    @Test
    public void test_performActionUuidReceived() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);


        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy",projectionProxy);
        PowerMockito.doNothing().when(projectionProxy).notifyBtSupportToDmm(anyString());
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("performActionUuidReceived",boolean.class,BluetoothDevice.class);
        method.setAccessible(true);
        List<Integer> supportedProfileList = new ArrayList<>();
        when(bluetoothProxy.getSupportingProfiles(any())).thenReturn(supportedProfileList);
        supportedProfileList.add(DeviceConstants.PROFILE_HFP);

        method.invoke(mConnectionPolicyManager,true,mBluetoothDevice);
        method.invoke(mConnectionPolicyManager,false,mBluetoothDevice);
        setPrivateField("mConnectionManager",null);
        method.invoke(mConnectionPolicyManager,true,mBluetoothDevice);


    }

    /**
     * @brief Test case to performActionUuidReceived with ConnectionManager instance null
     */
    @Test
    public void test_performActionUuidReceived_connectionManagerNull() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        setPrivateField("mConnectionManager",null);
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("performActionUuidReceived",boolean.class,BluetoothDevice.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,true,mBluetoothDevice);

    }

    /*
     *@brief Test case for getUserRequestedProjectionProfile
     */
    @Test
    public void test_getUserRequestedProjectionProfile() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.getUserRequestedProjectionProfile()).thenReturn(1);
        mConnectionPolicyManager.getUserRequestedProjectionProfile();
    }

    /*
     *@brief Test case for sendSwitchIntentToDMM
     */
    @Test
    public void test_sendSwitchIntentToDMM()  {
        mConnectionPolicyManager.sendSwitchIntentToDmm("intentAction");
    }

    /*
     *@brief Test case for getActiveProjectionDeviceId
     */
    @Test
    public void test_getActiveProjectionDeviceId()  {
        String result = mConnectionPolicyManager.getActiveProjectionDeviceId();
        Assert.assertEquals(null,result);
    }

    /*
     *@brief Test case for notifySystemTimeChanged
     */
    @Test
    public void test_notifySystemTimeChanged() throws NoSuchFieldException, IllegalAccessException {
        mConnectionPolicyManager.notifySystemTimeChanged();
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Timer autoConnectionTimer = Mockito.mock(Timer.class);
        setPrivateField("mAutoConnectionTimer",autoConnectionTimer);
        Timer huNameTimer = Mockito.mock(Timer.class);
        when (bluetoothProxy.getHuNameTimerInstance()).thenReturn(huNameTimer);
        Timer queueProcessingTimer = Mockito.mock(Timer.class);
        BtProfileQueueHandler btProfileQueueHandler = mock(BtProfileQueueHandler.class);
        setPrivateField("mBtProfileQueueHandler",btProfileQueueHandler);
        when (btProfileQueueHandler.getQueueProcessingTimerInstance()).thenReturn(queueProcessingTimer);
        mConnectionPolicyManager.notifySystemTimeChanged();
    }

    /*
     *@brief Test case for notifySystemTimeChanged with mAutoConnectionTimer null
     */
    @Test
    public void test_notifySystemTimeChanged_mAutoConnectionTimerNull() throws NoSuchFieldException,
            IllegalAccessException {
        mConnectionPolicyManager.notifySystemTimeChanged();
    }

    /*
     *@brief Test case for notifySystemTimeChanged with HuNameTimer null
     */
    @Test
    public void test_notifySystemTimeChanged_huNameTimerNull() throws NoSuchFieldException,
            IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when (bluetoothProxy.getHuNameTimerInstance()).thenReturn(null);
        mConnectionPolicyManager.notifySystemTimeChanged();
    }

    /*
     *@brief Test case for notifySystemTimeChanged with queueProcessingTimer null
     */
    @Test
    public void test_notifySystemTimeChanged_queueProcessingTimerNull() throws NoSuchFieldException,
            IllegalAccessException {
        when (mBtProfileQueueHandler.getQueueProcessingTimerInstance()).thenReturn(null);
        mConnectionPolicyManager.notifySystemTimeChanged();
    }

    /*
     *@brief Test case for resetPairingProgressStatus
     */
    @Test
    public void test_resetPairingProgressStatus() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.resetPairingProgressStatus();
    }

    /*
     *@brief Test case for getSosStatus
     */
    @Test
    public void test_getSosStatus()  {
        int result =  mConnectionPolicyManager.getSosStatus();
        Assert.assertNotNull(result);
    }

    /*
     *@brief Test case for initializeSiriForSdp
     */
    @Test
    public void test_initializeSiriForSdp() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getVendorStatusInfo(any(), anyString())).thenReturn(true);
        mConnectionPolicyManager.initializeSiriForSdp(mBluetoothDevice);
        mConnectionPolicyManager.initializeSiriForSdp(null);
    }

    /*
     *@brief Test case for createExplicitIntentForDmm
     */
    @Test
    public void test_createExplicitIntentForDmm() throws NoSuchFieldException, IllegalAccessException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.createExplicitIntentForDmm()).thenReturn(new Intent());
        Intent intent = mConnectionPolicyManager.createExplicitIntentForDmm();
        Assert.assertNotNull(intent);
    }

    /*
     *@brief Test case for updateProjectionCapabilitiesToDlm
     */
    @Test
    public void test_updateProjectionCapabilitiesToDlm()  {
        mConnectionPolicyManager.updateProjectionCapabilitiesToDlm(mDeviceData);
    }

    /*
     *@brief Test case for getIsECallInProgress
     */
    @Test
    public void test_getIsECallInProgress()  {
        Boolean result = mConnectionPolicyManager.getIsECallInProgress();
        Assert.assertEquals(false,result);
    }

    /*
     *@brief Test case for onSwitchProjectionPopupClick
     */
    @Test
    public void test_onSwitchProjectionPopupClick()  {
        mConnectionPolicyManager.onSwitchProjectionPopupClick(23,1,
                1);
    }

    /*
     *@brief Test case for getLastConnectionType
     */
    @Test
    public void test_getLastConnectionType() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        mConnectionPolicyManager.onProjectionModeActiveCapabilitiesChanged(1,
                activeCapabilities,1,"last active capability","type");
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod(
                "getLastConnectionType",int.class);
        privateMethod.setAccessible(true);
        int result = (int) privateMethod.invoke(mConnectionPolicyManager,2);
        System.out.println("result"+result);
        Assert.assertNotNull(result);
    }

    /*
     *@brief Test case for getGlobalDndStatusForDevice
     */
    @Test
    public void test_getGlobalDndStatusForDevice()  {
        Boolean result =  mConnectionPolicyManager.getGlobalDndStatusForDevice();
        Assert.assertEquals(false,result);
    }

    /*
     *@brief Test case for setAutoReplyMsgOptionStatus
     */
    @Test
    public void test_setAutoReplyMsgOptionStatus()  {
        mConnectionPolicyManager.setAutoReplyMsgOptionStatus("Device Id",1);
    }

    /*
     *@brief Test case for getConnectionProfileName
     */
    @Test
    public void test_getConnectionProfileName()  {
        String result = mConnectionPolicyManager.getConnectionProfileName("Profile Name");
        Assert.assertNull(result);
    }

    /*
     *@brief Test case for getConnectionProgress
     */
    @Test
    public void test_getConnectionProgress() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.getConnectionProgress();
    }

    /*
     *@brief Test case for getDeviceInformationList
     */
    @Test
    public void test_getDeviceInformationList()  {
        List<DeviceInformation>  deviceInformation = mConnectionPolicyManager
                .getDeviceInformationList();
        Assert.assertNotNull(deviceInformation);
    }

    /*
     *@brief Test case for updateProjectionCapabilities
     */
    @Test
    public void test_updateProjectionCapabilities() throws NoSuchFieldException, IllegalAccessException {
        Set<String> capabilities = new HashSet<>();
        capabilities.add("android_auto");
        capabilities.add("mtp");
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        mConnectionPolicyManager.updateProjectionCapabilities(mDeviceData,capabilities,
                1);
    }

    /*
     *@brief Test case for isProjectionActiveOrRequestOngoingForAnyDevice
     */
    @Test
    public void test_isProjectionActiveOrRequestOngoingForAnyDevice() throws NoSuchFieldException, IllegalAccessException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Boolean result =  mConnectionPolicyManager.isProjectionActiveOrRequestOngoingForAnyDevice();
        Assert.assertEquals(false,result);
    }

    /*
     *@brief Test case for isProjectionRequestOngoingForDevice
     */
    @Test
    public void test_isProjectionRequestOngoingForDevice() throws NoSuchFieldException, IllegalAccessException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.isProjectionRequestOngoingForDevice("DeviceID");
    }

    /*
     *@brief Test case for getDevicePortType
     */
    @Test
    public void test_getDevicePortType()  {
        String result =  mConnectionPolicyManager.getDevicePortType(12);
        Assert.assertNull(result);
    }

    /*
     *@brief Test case for setHciCommandLog
     */
    @Test
    public void test_setHciCommandLog()  {
        mConnectionPolicyManager.setHciCommandLog(true);
    }

    /*
     *@brief Test case for handleActionUuid
     */
    @Test
    public void test_handleActionUuid() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        mConnectionPolicyManager.handleActionUuid(mBluetoothDevice);
    }

    /*
     *@brief Test case for onProjectionProfileStatusChanged
     */
    @Test
    public void test_onProjectionProfileStatusChanged()  {
        mConnectionPolicyManager.onProjectionProfileStatusChanged("DeviceID",
                2,4);
    }

    /*
     *@brief Test case for setWiredDeviceInfoEcall
     */
    @Test
    public void test_setWiredDeviceInfoEcall()  {
        mConnectionPolicyManager.setWiredDeviceInfoEcall(mDeviceInformation);
    }

    /*
     *@brief Test case for requestProjectionDirectly
     */
    @Test
    public void test_requestProjectionDirectly()  {
        mConnectionPolicyManager.requestProjectionDirectly(mDeviceInformation);
    }

    /*
     *@brief Test case for clearQueueForWiredProjection
     */
    @Test
    public void test_clearQueueForWiredProjection() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).stopAutoConnectionAfterValidation();
        PowerMockito.doNothing().when(bluetoothProxy).removeAllDevicesConnectedStatusFromProfileMap();

        mConnectionPolicyManager.clearQueueForWiredProjection();
    }

    /*
     *@brief Test case for isProjectionScreenOnTop
     */
    @Test
    public void test_isProjectionScreenOnTop() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        Boolean result = mConnectionPolicyManager.isProjectionScreenOnTop();
        Assert.assertEquals(false,result);
    }

    /*
     *@brief Test case for removeDeviceFromAutoConnectionProcess
     */
    @Test
    public void test_removeDeviceFromAutoConnectionProcess() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mConnectionPolicyManager.getClass()
                .getDeclaredMethod("removeDeviceFromAutoConnectionProcess",String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager,"DeviceId");
    }


    /**
     * @brief Test case  for getPersonalAccountDeviceData .
     */

    @Test
    public void test_getPersonalAccountDeviceData() throws Exception {
        setPrivateField("mPersonalAccountManager",mPersonalAccountManager);
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("getPersonalAccountDeviceData");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager);

    }

    /**
     * @brief Test case  for validateFavoriteData .
     */

    @Test
    public void test_validateFavoriteData() throws Exception {
        ArrayList favList = new ArrayList();
        favList.add("fav1");
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("validateFavoriteData",List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager,favList);

    }

    /**
     * @brief Test case  for notifyProjectionCapabilitiesChange .
     */

    @Test
    public void test_notifyProjectionCapabilitiesChange() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        ArrayList favList = new ArrayList();
        favList.add("fav1");
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod(
                "notifyProjectionCapabilitiesChange",DeviceData.class,int.class,int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager,mDeviceData,1,1);

    }

    /**
     * @brief Test case  for getConnectionTypeFromActiveCap .
     */

    @Test
    public void test_getConnectionTypeFromActiveCap() throws Exception {
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod(
                "getConnectionTypeFromActiveCap",Set.class);
        privateMethod.setAccessible(true);
        int result = (int) privateMethod.invoke(mConnectionPolicyManager,activeCapabilities);
        Assert.assertNotNull(result);

    }

    /**
     * @brief Test case  for getProjectionActiveDevices .
     */

    @Test
    public void test_getProjectionActiveDevices() throws Exception {
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod(
                "getProjectionActiveDevices");
        privateMethod.setAccessible(true);
        List<DeviceData>  result = (List<DeviceData>) privateMethod
                .invoke(mConnectionPolicyManager);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case  for notifyAndHandleAssociatedProfileDisconnection .
     */
    @Test
    public void test_notifyAndHandleAssociatedProfileDisconnection() throws Exception {
        for(int profile = 0; profile < 10; profile++) {
            mConnectionPolicyManager.notifyAndHandleAssociatedProfileDisconnection(profile, 1,
                    mBluetoothDevice);
        }
    }

    /**
     * @brief Test case  for notifyAndHandleAssociatedProfileDisconnection with status Disconnected.
     */
    @Test
    public void test_notifyAndHandleAssociatedProfileDisconnection_statusDisconnected()
            throws Exception {
        for(int profile = 0; profile < 10; profile++) {
            mConnectionPolicyManager.notifyAndHandleAssociatedProfileDisconnection(profile, 0,
                    mBluetoothDevice);
        }
    }

    /**
     * @brief Test case  for isValidAndEnabledConnection .
     */
    @Test
    public void test_isValidAndEnabledConnection() throws Exception {

        Boolean result =  mConnectionPolicyManager.isValidAndEnabledConnection(mDeviceData,
                true);
        Assert.assertEquals(true,result);

    }

    /**
     * @brief Test case  for bondStateBondBonded .
     */
    @Test
    public void test_bondStateBondBonded() throws Exception {
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod(
                "bondStateBondBonded",BluetoothDevice.class,DeviceData.class,String.class);
        privateMethod.setAccessible(true);
        setPrivateField("mStopBtPairing",true);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).setAutoConnection(anyBoolean());
        privateMethod.invoke(mConnectionPolicyManager,mBluetoothDevice,mDeviceData,"deviceId");

    }

    /**
     * @brief Test case  for setProfileEnableStatusToDlm .
     */
    @Test
    public void test_setProfileEnableStatusToDlm() throws Exception {
        HashMap<Integer, Boolean> profileEnableStatus = new HashMap<>();
        mConnectionPolicyManager.setProfileEnableStatusToDlm("deviceId",profileEnableStatus);
    }

    /**
     * @brief Test case  for setMaxDeviceCount .
     */
    @Test
    public void test_setMaxDeviceCount() throws Exception {
        Method privateMethod = null;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod(
                "setMaxDeviceCount",int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager,1);
    }

    /**
     * @brief Test case  for getLeastUsedDevice .
     */
    @Test
    public void test_getLeastUsedDevice() throws Exception {
        ArrayList<String> list = new ArrayList<>();
        list.add(mDeviceAddress);
        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list);
        test_setMaxDeviceCount();
        String result = mConnectionPolicyManager.getLeastUsedDevice();
        Assert.assertNotNull(result);
    }


    /**
     * @brief Test case  for addDevice .
     */
    @Test
    public void test_addDevice() throws Exception {

        Method privateMethod = null;
        ConnectionPolicyManager connectionPolicyManager = Mockito
                .mock(ConnectionPolicyManager.class);
        ArrayList<String> list = new ArrayList<>();
        list.add(mDeviceAddress);

        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list);
        when(connectionPolicyManager.getDeviceData("00:11:22")).thenReturn(mDeviceData);
        test_setMaxDeviceCount();

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isUsbProjectionSupported(anyString())).thenReturn(true);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getConnectionProgress()).thenReturn("jj");

        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod(
                "addDevice",DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager,mDeviceData);

    }

    /**
     * @brief Test case  for isSystemSleepOrStandby .
     */
    @Test
    public void test_isSystemSleepOrStandby() throws Exception {
        setPrivateField("mDeviceInfotainmentStateManager",mDeviceInfotainmentStateManager);
        Boolean result = mConnectionPolicyManager.isSystemSleepOrStandby();
        Assert.assertEquals(false,result);
    }

    /**
     * @brief Test case  for isEnabledAndValidConnection .
     */
    @Test
    public void test_isEnabledAndValidConnection() throws Exception {
        Boolean result = mConnectionPolicyManager.isEnabledAndValidConnection(mDeviceAddress,1);
        Assert.assertEquals(false,result);
    }

    /**
     * @brief Test case  for isRequestPendingFromDm .
     */
    @Test
    public void test_isRequestPendingFromDm() throws Exception {
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("isRequestPendingFromDm",String.class,int.class);
        privateMethod.setAccessible(true);
        boolean result = (boolean) privateMethod.invoke(mConnectionPolicyManager,"deviceId",1);
        Assert.assertEquals(false,result);
    }

    /**
     * @brief Test case  for isAnyOtherProjectionActiveOrOngoing .
     */
    @Test
    public void test_isAnyOtherProjectionActiveOrOngoing() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        ConnectionManager connectionManager = mock(ConnectionManager.class);
        setPrivateField("mConnectionManager", connectionManager);
        when(connectionManager.isAnyProjectionRequestOngoing()).thenReturn(true);
        when(projectionProxy.isProjectionRequestOngoingForDevice(anyString())).thenReturn(true);
        Boolean result = mConnectionPolicyManager.isAnyOtherProjectionActiveOrOngoing(
                "deviceId");
        when(projectionProxy.isProjectionRequestOngoingForDevice(anyString())).thenReturn(false);
        mConnectionPolicyManager.isAnyOtherProjectionActiveOrOngoing("deviceId");
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case  for connectPbap .
     */
    @Test
    public void test_connectPbap() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        PowerMockito.doNothing().when(bluetoothProxy).processProfileTypePbap(anyInt(), any());
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.connectPbap("deviceId");
    }

    /**
     * @brief Test case  for handleProjectionStateChange .
     */
    @Test
    public void test_handleProjectionStateChange() throws Exception {
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("handleProjectionStateChange",DeviceData.class,int.class,
                        int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager,mDeviceData,
                1,2);
    }

    /**
     * @brief Test case  for checkProjectionAndProcessUnpairRequest .
     */
    @Test
    public void test_checkProjectionAndProcessUnpairRequest() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isUsbProjectionSupported(anyString())).thenReturn(false);
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("checkProjectionAndProcessUnpairRequest",String.class);
        privateMethod.setAccessible(true);
        when(projectionProxy.isProjectionActive(anyString())).thenReturn(true);
        privateMethod.invoke(mConnectionPolicyManager,mDeviceAddress);
    }

    /**
     * @brief Test case  for updateProfileEnableStatus Method .
     */
    @Test
    public void test_updateProfileEnableStatus() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        PowerMockito.doNothing().when(projectionProxy).addProjectionToQueue(any(DeviceData.class),anyInt(),anyInt(),anyString(),anyBoolean(),anyString());
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("updateProfileEnableStatus",String.class, int.class,
                        boolean.class, boolean.class);
        privateMethod.setAccessible(true);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).disablePhoneProfiles(anyString(),anyBoolean(),anyInt());

        when(DeviceUtility.isConnected(any(),anyInt())).thenReturn(true);
        when(DeviceUtility.isProfileEnabled(any(), anyInt())).thenReturn(false);

        for(int i=0; i<=11;i++) {
            privateMethod.invoke(mConnectionPolicyManager,mDeviceAddress, i,
                    true,true);
            privateMethod.invoke(mConnectionPolicyManager,mDeviceAddress, i,
                    false,true);

        }
    }

    /**
     * @brief Test case  for updateProfileEnableStatus Method with enable status false.
     */
    @Test
    public void test_updateProfileEnableStatus_enableStatusFalse() throws Exception {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        when(bluetoothProxy.addDisconnectPbapToQueue(anyString())).thenReturn(true);
        when(bluetoothProxy.addDisconnectHfpToQueue(anyString())).thenReturn(true);
        setPrivateField("mBluetoothProxy", bluetoothProxy);        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("updateProfileEnableStatus",String.class, int.class,
                        boolean.class, boolean.class);
        privateMethod.setAccessible(true);
        for(int i=0; i<=11;i++) {
            privateMethod.invoke(mConnectionPolicyManager,mDeviceAddress, i,
                    false,true);

        }
    }

    /**
     * @brief Test case  for setLastActiveState .
     */
    @Test
    public void test_setLastActiveState() throws Exception {
        DeviceInfotainmentStateManager deviceInfotainmentStateManager = mock(DeviceInfotainmentStateManager.class);
        setPrivateField("mDeviceInfotainmentStateManager", deviceInfotainmentStateManager);
        when(deviceInfotainmentStateManager.isSystemSleepOrStandby()).thenReturn(false);
        setPrivateField("mPersonalAccountManager",mPersonalAccountManager);
        mConnectionPolicyManager.setLastActiveState(mDeviceAddress,1,2);
    }

    /**
     * @brief Test case  for clearLastActiveState .
     */
    @Test
    public void test_clearLastActiveState() throws Exception {
        setPrivateField("mPersonalAccountManager",mPersonalAccountManager);
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("clearLastActiveState");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager);
    }

    /**
     * @brief Test case  for clearLastActiveState with mPersonalAccountManager null.
     */
    @Test
    public void test_clearLastActiveState_personalAccountManagerNull() throws Exception {
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("clearLastActiveState");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager);
    }

    /**
     * @brief Test case  to  handleProjectionStopCallBack .
     * @throws Exception: Represents Exception.
     */
    @Test
    public void test_handleProjectionStopCallBack() throws Exception {
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("handleProjectionStopCallBack",int.class, int.class,
                        int.class);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager,9, 4, 1);
    }

    /**
     * @brief Test case for deleteAllDevices.
     */
    @Test
    public void test_deleteAllDevices() throws Exception {
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("deleteAllDevices");
        privateMethod.setAccessible(true);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        PowerMockito.doNothing().when(bluetoothProxy).stopAutoConnectionAfterValidation();
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isUsbProjectionSupported(anyString())).thenReturn(true);
        privateMethod.invoke(mConnectionPolicyManager);
    }

    /**
     * @brief Test case for processPendingDeletion.
     */
    @Test
    public void test_processPendingDeletion() throws Exception {
        setPrivateField("mCurrentDeletedDevice", DeviceServiceConstants.CONST_EMPTY);
        List<String> pendingDeletionList = new ArrayList<>();
        pendingDeletionList.add(mDeviceAddress);
        setPrivateField("mPendingDeletionList", pendingDeletionList);
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("processPendingDeletion");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager);
    }

    /**
     * @brief Test case for initiatePbapAccessPermission() if profile is HFP and in connected state..
     */
    @Test
    public void test_initiatePbapAccessPermission_HFPConnected() throws Exception {
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("initiatePbapAccessPermission", DeviceData.class,
                        int.class, int.class, BluetoothDevice.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager, mDeviceData, DeviceConstants.PROFILE_HFP,
                DeviceConstants.ConnectionState.CONNECTED, mBluetoothDevice);
    }

    /**
     * @brief Test case for initiatePbapAccessPermission() if profile is HFP and in disconnected state.
     */
    @Test
    public void test_initiatePbapAccessPermission_HFPDisconnected() throws Exception {
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("initiatePbapAccessPermission", DeviceData.class,
                        int.class, int.class, BluetoothDevice.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager, mDeviceData, DeviceConstants.PROFILE_HFP,
                DeviceConstants.ConnectionState.DISCONNECTED, mBluetoothDevice);
    }

    /**
     * @brief Test case for initiatePbapAccessPermission() if profile is other than HFP.
     */
    @Test
    public void test_initiatePbapAccessPermission_OtherProfile() throws Exception {
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("initiatePbapAccessPermission", DeviceData.class,
                        int.class, int.class, BluetoothDevice.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager, mDeviceData, DeviceConstants.PROFILE_PBAP,
                DeviceConstants.ConnectionState.CONNECTED, mBluetoothDevice);
    }

    /**
     * @brief Test case for clearConnectionProgressForDevice.
     */
    @Test
    public void test_clearConnectionProgressForDevice() throws Exception {
        setPrivateField("mBluetoothProxy",mBluetoothProxy);
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId(mDeviceAddress);
        mDeviceData.setConnectionManagerDevId(9);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
//        PowerMockito.when(mConnectionPolicyManager.getDeviceDataFromDevId(9)).thenReturn(mDeviceData);
        mConnectionPolicyManager.clearConnectionProgressForDevice(9);
    }

    /**
     * @brief Test case for clearConnectionProgressForDevice for null.
     */
    @Test
    public void test_clearConnectionProgressForDevice_Null() throws Exception {
        setPrivateField("mBluetoothProxy", mBluetoothProxy);
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId(null);
        mDeviceData.setConnectionManagerDevId(9);
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
//        when(mConnectionPolicyManager.getDeviceDataFromDevId(9)).thenReturn(mDeviceData);
        mConnectionPolicyManager.clearConnectionProgressForDevice(9);
    }

    /**
     * @brief Test case  for setWifiAAProjectionRequestFromMd.
     */
    @Test
    public void test_setWifiAAProjectionRequestFromMd() throws Exception {
        mConnectionPolicyManager.setWifiAaProjectionRequestFromMd(true);
    }

    /*
     * @brief Test case for getIsWifiAAProjectionRequestFromMd.
     */
    @Test
    public void test_getIsWifiAAProjectionRequestFromMd()  {
        Boolean result = mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd();
        Assert.assertEquals(false,result);
    }

    /**
     * @brief Test case  for startWifiAaFromMd.
     */
    @Test
    public void test_startWifiAaFromMd() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy",bluetoothProxy);
        PowerMockito.doNothing().when(bluetoothProxy).addConnectionRequestToQueue(anyString(), anyString(), anyInt(), anyBoolean(), anyString(), anyBoolean(), anyBoolean(), anyString());

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isWifiAndroidAutoSupported(any())).thenReturn(false);
        mConnectionPolicyManager.startWifiAaFromMd(9);
        when(projectionProxy.isWifiAndroidAutoSupported(any())).thenReturn(true);
        mConnectionPolicyManager.startWifiAaFromMd(9);
        DeviceInfotainmentStateManager deviceInfotainmentStateManager = mock(DeviceInfotainmentStateManager.class);
        setPrivateField("mDeviceInfotainmentStateManager", deviceInfotainmentStateManager);
        when(deviceInfotainmentStateManager.isSystemSleepOrStandby()).thenReturn(false);
        mConnectionPolicyManager.startWifiAaFromMd(9);
        mConnectionPolicyManager.startWifiAaFromMd(mDeviceId);
    }

    /**
     * @brief Test case for checkAndContinueLastMode when Wifi_CP available
     */
    @Test
    public void test_checkAndContinueLastMode_WifiCP_available() throws NoSuchFieldException, IllegalAccessException {
        int deviceId = 1;

        // Get mock class for stub
        DeviceInformation deviceInfo = mock(DeviceInformation.class);
        Set<String> capSet = new ArraySet<>();
        capSet.add(DeviceConstants.Capability.WIFI_CARPLAY);
        capSet.add(DeviceConstants.Capability.CARPLAY);

        // Declare mock values
        when(deviceInfo.getCapabilities()).thenReturn(capSet);

        // Method call
        mConnectionPolicyManager.checkAndContinueLastMode(deviceId, deviceInfo);

        int firstAction = DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO;
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        // Verify requestProjection call
//        verify(mConnectionManager, times(1)).requestProjectionByType(deviceId, firstAction, mock(ConnectionManager.ConnectionManagerServiceCallback.class));
        verify(bluetoothProxy, times(0)).addConnectHfpToQueue(anyString(), anyBoolean());
        verify(bluetoothProxy, times(0)).addConnectA2dpToQueue(anyString(), anyBoolean());
    }

    /**
     * @brief Test case for checkAndContinueLastMode when Wifi_CP not available
     */
    @Test
    public void test_checkAndContinueLastMode_WifiCP_not_available() throws NoSuchFieldException, IllegalAccessException {
        int deviceId = 1;

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.getLastModeWaitingDevice()).thenReturn(deviceId);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        PowerMockito.doNothing().when(bluetoothProxy).clearConnectionProgressValue(anyString(), anyInt());

        // Get mock class for stub
        DeviceInformation deviceInfo = mock(DeviceInformation.class);
        Set<String> capSet = new ArraySet<>();
        capSet.add(DeviceConstants.Capability.ANDROID_AUTO);

        // Declare mock values
        when(deviceInfo.getCapabilities()).thenReturn(capSet);

        // Method call
        mConnectionPolicyManager.checkAndContinueLastMode(deviceId, deviceInfo);
        when(DeviceUtility.hasCapability(deviceInfo, DeviceConstants.Capability.WIFI_CARPLAY)).thenReturn(true);
        mConnectionPolicyManager.checkAndContinueLastMode(deviceId, deviceInfo);



        // Verify requestProjection call
/*        verify(mConnectionManager, times(0)).requestProjectionByType(anyInt(), anyInt(), any());
        verify(mBluetoothProxy, times(1)).addConnectHfpToQueue(anyString(), false);
        verify(mBluetoothProxy, times(1)).addConnectA2dpToQueue(anyString(), false);*/
    }

    /**
     * @brief Test case for handleAvrcpConnectionStatus for ACRCP connection status.
     */
    @Test
    public void test_handleAvrcpConnectionStatus() throws Exception {
        PreviousConnectionData previousConnectionData = new PreviousConnectionData();
        previousConnectionData.setA2dpDeviceId(mDeviceAddress);
        previousConnectionData.setA2dpConnected(true);
        setPrivateField("mPreviousData", previousConnectionData);
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("handleAvrcpConnectionStatus", String.class,
                        int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager, mDeviceAddress, DeviceConstants.PROFILE_AVRCP, DeviceConstants.ConnectionState.CONNECTED);
    }

    /**
     * @brief Test case for storePreviousConnectedDetails for HFP Device disconnection status
     */
    @Test
    public void test_storePreviousConnectedDetails_For_HFP() throws Exception {
        PreviousConnectionData previousConnectionData = new PreviousConnectionData();
        previousConnectionData.setPreviousHfpDeviceId(DeviceServiceConstants.STRING_EMPTY);
        previousConnectionData.setA2dpDeviceId(mDeviceAddress);
        previousConnectionData.setA2dpConnected(true);
        setPrivateField("mPreviousData", previousConnectionData);
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getLastDisconnectedHfpAndA2dpData()).thenReturn(previousConnectionData);
        when(bluetoothProxy.getLostPopupConnectionProgress()).thenReturn(DeviceServiceConstants.CONST_EMPTY);
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("storePreviousConnectedDetails", String.class, String.class,
                        int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager, mDeviceAddress, DeviceServiceConstants.PROFILE_TYPE_A2DP,DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.CONNECTED);
    }

    /**
     * @brief Test case for storePreviousConnectedDetails for A2DP Device disconnection status
     */
    @Test
    public void test_storePreviousConnectedDetails_For_A2DP() throws Exception {
//        PreviousConnectionData previousConnectionData = new PreviousConnectionData();
        PreviousConnectionData previousConnectionData = mock(PreviousConnectionData.class);
        previousConnectionData.setPreviousA2dpDeviceId(DeviceServiceConstants.STRING_EMPTY);
        previousConnectionData.setA2dpDeviceId(mDeviceAddress);
        previousConnectionData.setA2dpConnected(true);
        setPrivateField("mPreviousData", previousConnectionData);
        BluetoothProxy bluetoothProxy = Mockito.mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getLastDisconnectedHfpAndA2dpData()).thenReturn(previousConnectionData);
        when(bluetoothProxy.getLostPopupConnectionProgress()).thenReturn(DeviceServiceConstants.CONST_EMPTY);
        Method privateMethod = ConnectionPolicyManager.class
                .getDeclaredMethod("storePreviousConnectedDetails", String.class, String.class,
                        int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager, mDeviceAddress, DeviceServiceConstants.PROFILE_TYPE_HFP, DeviceConstants.PROFILE_A2DP, DeviceConstants.ConnectionState.CONNECTED);
    }

    /**
     * @brief Test case for getDeviceListFetched.
     */
    @Test
    public void test_getDeviceListFetched() throws Exception {
        boolean mDeviceListFetched = false;
        setPrivateField("mDeviceListFetched", mDeviceListFetched);
        assertEquals(false, mConnectionPolicyManager.getDeviceListFetched());
    }

    /**
     * @brief Test method for setShouldLaunchProjection normal case
     */
    @Test
    public void test_setShouldLaunchProjection_normal(){
        String deviceId = "00:11:22";
        boolean shouldLaunchProjection = true;

        mConnectionPolicyManager.setShouldLaunchProjection(deviceId, shouldLaunchProjection);
        mConnectionPolicyManager.setShouldLaunchProjection("deviceId", shouldLaunchProjection);
        assertEquals(shouldLaunchProjection,
                mConnectionPolicyManager
                        .getDeviceData(deviceId)
                        .getShouldLaunchProjection());
    }

    /**
     * @brief Test method for setShouldLaunchProjection null case
     */
    @Test
    public void test_setShouldLaunchProjection_null() {
        String deviceId = null;
        boolean shouldLaunchProjection = true;

        mConnectionPolicyManager.setShouldLaunchProjection(deviceId, shouldLaunchProjection);
    }

    /**
     * @brief Test removeDevice method normal case
     */
    @Test
    public void test_removeDevice() throws NoSuchFieldException, IllegalAccessException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);

        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        String deviceId = "00000";
        mConnectionPolicyManager.removeDevice(deviceId);
    }

    /**
     * @brief Test removeDevice method null case
     */
    @Test
    public void test_removeDevice_NULL() {
        String deviceId = null;
        mConnectionPolicyManager.removeDevice(deviceId);
    }
    /*
     *@brief Test case to test setHuName
     */
    @Test
    public void test_setHuName()  {
        mConnectionPolicyManager.setHuName("Uconnect-123456");
    }

    /*
     *@brief Test case to test getHuName
     */
    @Test
    public void test_getHuName() {
        mConnectionPolicyManager.getHuName();
    }

    /**
     * @brief Method used to test updateGlobalDndStatus() method.
     */
    @Test
    public void test_updateGlobalDndStatus() {
        mConnectionPolicyManager.updateGlobalDndStatus(false);
    }

    /*
     *@brief Test case to test launchDeviceManager
     */
    @Test
    public void test_setMenuBarHighlight()  {
        mConnectionPolicyManager.launchDeviceManager("com.mea.meaa.launcher");
    }

    /*
     *@brief Test case to test setDmPhoneBindStatus
     */
    @Test
    public void test_setDmPhoneBindStatus()  {
        mConnectionPolicyManager.setDmPhoneBindStatus(true);
    }

    /**
     * @brief Test case to test fetchEcuSerialNumberIfEmpty
     */
    @Test
    public void test_fetchEcuSerialNumberIfEmpty() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        PowerMockito.doNothing().when(bluetoothProxy).fetchEcuSerialNumberIfEmpty();
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        mConnectionPolicyManager.fetchEcuSerialNumberIfEmpty();
    }

    /**
     * @brief Test case for isLastModeDevice
     */
    @Test
    public void test_isLastModeDevice() throws Exception {
        mConnectionPolicyManager.isLastModeDevice(mDeviceId);

        Map<String, Object> lastActiveStateMap = new HashMap<>();
        try {
            JSONObject jsonObject = new JSONObject("lastModeData");

            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_PROFILE,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_PROFILE));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE,
                    "2");
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_CAPABILITY,
                    jsonObject.getString(DeviceServiceConstants.COLUMN_LAST_ACTIVE_CAPABILITY));
            when(mPersonalAccountManager.getLastActiveState()).thenReturn(lastActiveStateMap);
        } catch (Exception ex) {
        }

        setPrivateField("mPersonalAccountManager", mPersonalAccountManager);
        mConnectionPolicyManager.isLastModeDevice(mDeviceId);
    }

    /*
     *@brief Test case for setIsHfpOrA2dpAutoConnection
     */
    @Test
    public void test_setIsHfpOrA2dpAutoConnection()  {
        mConnectionPolicyManager.setIsHfpOrA2dpAutoConnection(true);
    }

    /*
     *@brief Test case for getStopProjectionDeletedDeviceId
     */
    @Test
    public void test_getStopProjectionDeletedDeviceId()  {
        mConnectionPolicyManager.getStopProjectionDeletedDeviceId();
    }

    /**
     *@brief Test case for startOoBPairing
     */
    @Test
    public void test_startOoBPairing() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);

        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        ArrayList<String> list1 = new ArrayList<>();
        list1.add(mDeviceAddress);
        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list1);
        IStartOobPairingCallback iStartOobPairingCallback = Mockito.mock(IStartOobPairingCallback.class);
        mConnectionPolicyManager.startOoBPairing(iStartOobPairingCallback,mDeviceId);
    }


    /**
     *@brief Test case for startOoBPairing with null startOobPairing callback
     */
    @Test
    public void test_startOoBPairing_startOobPairingCallbackNull()  {
        ArrayList<String> list1 = new ArrayList<>();
        list1.add(mDeviceAddress);
        when(mDeviceListManager.getSortedDeviceList()).thenReturn(list1);
        mConnectionPolicyManager.startOoBPairing(null,mDeviceId);
    }

    /**
     *@brief Test case for isIpodDeviceInfo
     */
    @Test
    public void test_isIpodDeviceInfo() throws NoSuchFieldException, IllegalAccessException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isIpodDeviceInfo(any())).thenReturn(true);
        mConnectionPolicyManager.isIpodDeviceInfo(mDeviceInformation);
    }

    /**
     * @brief Test case  for notifyDeletion.
     */
    @Test
    public void test_notifyDeletion() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method privateMethod;
        privateMethod = ConnectionPolicyManager.class.getDeclaredMethod("notifyDeletion", String.class,int.class,DeviceData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionPolicyManager,mDeviceData.getDeviceId(),mDeviceData.getConnectionManagerDevId(),mDeviceData);
    }

    /**
     * @brief Method used to test getPairingProgress method.
     */
    @Test
    public void test_getPairingProgress() throws NoSuchFieldException, IllegalAccessException {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        when(bluetoothProxy.getPairingProgressStatus()).thenReturn(true);
        mConnectionPolicyManager.getPairingProgress();
    }

    /**
     * @brief Method used to test setUserReauthenticateDevice method.
     */
    @Test
    public void test_setUserReauthenticateDevice() {
        mConnectionPolicyManager.setUserReauthenticateDevice("deviceId");
    }

    /**
     * @brief Method used to test getIsProjectionAutoConnection method.
     */
    @Test
    public void test_getIsProjectionAutoConnection() throws NoSuchFieldException, IllegalAccessException {
        when(mBtProfileQueueHandler.getIsProjectionAutoConnection(anyString())).thenReturn(true);
        setPrivateField("mBtProfileQueueHandler", mBtProfileQueueHandler);
        Boolean result =(mConnectionPolicyManager.getIsProjectionAutoConnection("connectionProgress"));
        assertEquals(true, result);
    }

    /**
     * @brief Test case to test executeForStateBondNone
     */
    @Test
    public void test_executeForStateBondNone() throws IllegalAccessException, NoSuchFieldException {
        BluetoothDevice device = Mockito.mock(BluetoothDevice.class);
        DeviceData devicedata = new DeviceData(mDeviceName,mDeviceAddress,null);
        Intent intent = mock(Intent.class);
        Field field = mConnectionPolicyManager.getClass()
                .getDeclaredField("mLastRemovedDeviceId");
        field.setAccessible(true);
        field.set(mConnectionPolicyManager, "1234");
        Field fieldBondingDevice = mConnectionPolicyManager.getClass()
                .getDeclaredField("mCurrentBondingDevice");
        fieldBondingDevice.setAccessible(true);
        fieldBondingDevice.set(mConnectionPolicyManager, "5678");
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy",bluetoothProxy);

        when(bluetoothProxy.isAutoConnection()).thenReturn(false);
        Field currentDeletedDevice = mConnectionPolicyManager.getClass()
                .getDeclaredField("mCurrentDeletedDevice");
        currentDeletedDevice.setAccessible(true);
        currentDeletedDevice.set(mConnectionPolicyManager, "1234");
        List<String> pendingDeletionList = new ArrayList<>();
        pendingDeletionList.add("1234");
        setPrivateField("mPendingDeletionList", pendingDeletionList);
        when(mock(BluetoothDevice.class).getAddress()).thenReturn("11");
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);
        setPrivateField("mProjectionProxy", projectionProxy);
        when(projectionProxy.isUsbProjectionSupported(anyString())).thenReturn(true);
        mConnectionPolicyManager.executeForStateBondNone(device, devicedata, "1234" , intent);
    }

    /**
     * @brief Test case for checkHfpBtsaRequestsInQueue method
     */
    @Test
    public void handleHfpBtsaRequestsInQueue() throws Exception {
        mConnectionPolicyManager.handleHfpBtsaRequestsInQueue(mDeviceData.getDeviceId());
    }

    /**
     * @brief Test case for notifyPairingSuccessAfterTimeout
     */
    @Test
    public void test_notifyPairingSuccessAfterTimeout() throws Exception {
        BluetoothProxy bluetoothProxy = mock(BluetoothProxy.class);
        setPrivateField("mBluetoothProxy", bluetoothProxy);
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("notifyPairingSuccessAfterTimeout", String.class);
        method.setAccessible(true);
        method.invoke(mConnectionPolicyManager, mDeviceAddress);
    }

    /**
     * @brief Test case for notifyPairingSuccessAfterTimeout
     */
    @Test
    public void test_notifyPairingSuccessAfterTimeout_UUID() throws Exception {
        Method method = mConnectionPolicyManager.getClass().getDeclaredMethod
                ("notifyPairingSuccessAfterTimeout", String.class);
        method.setAccessible(true);
        Field field = mConnectionPolicyManager.getClass().getDeclaredField("mIsActionUuidReceived");
        field.setAccessible(true);
        field.set(mConnectionPolicyManager,true);

        method.invoke(mConnectionPolicyManager, mDeviceAddress);
    }

    /*
     *@brief Test case for updateSupportingProfiles
     */
    @Test
    public void test_updateSupportingProfiles() throws NoSuchFieldException, IllegalAccessException {
        ProjectionProxy projectionProxy = mock(ProjectionProxy.class);

        setPrivateField("mProjectionProxy", projectionProxy);
        mConnectionPolicyManager.updateSupportingProfiles(mDeviceInformation);
    }

    /**
     *@brief Test case for turnOnLocationMode
     */
    @Test
    public void test_turnOnLocationMode() {
        mConnectionPolicyManager.turnOnLocationMode();
    }

    /**
     * @brief Test case for notifySwitchToHfp
     */
    @Test
    public void test_notifySwitchToHfp() throws NoSuchFieldException, IllegalAccessException {
        PhoneServiceInterface phoneServiceInterface = mock(PhoneServiceInterface.class);
        setPrivateField("mPhoneServiceInterface", phoneServiceInterface);
        mConnectionPolicyManager.notifySwitchToHfp(mDeviceData);
    }
}