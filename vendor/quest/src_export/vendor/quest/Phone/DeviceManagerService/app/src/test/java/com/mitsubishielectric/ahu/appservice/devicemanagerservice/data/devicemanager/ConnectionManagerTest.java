/**
 * @file ConnectionManagerTest.java
 * @brief Class containing unit tests for ConnectionManager.java
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Joshua Gomez
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.app.Application;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.hardware.usb.UsbDevice;
import android.net.wifi.WifiConfiguration;
import android.os.Bundle;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.text.BidiFormatter;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionManagerEventHandler;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionPolicyManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerData;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceImpl;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.EventProducer;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ProjectionProxy;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.UserDb;
import com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.Assert;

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
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowResolveInfo;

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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CMS_SERVICE;
import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

/*
import org.mockito.internal.util.reflection.FieldSetter;
*/

/**
 * Verifies normal working of the ConnectionManager.java class.
 * Please run all tests in this class if ConnectionManager.java file is modified,
 * to ensure that functionality of the code is not compromised.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, DeviceData.class, ExtSrvManager.class, UserDb.class,
        ConnectionManager.class, UsbDevice.class,
        DeviceQuery.class, IConnectionManagementServiceCallback.class,
        ConnectionManager.ForceCapUpdateTask.class,
        BidiFormatter.class, ConnectionManagementServiceManager.class})
public class ConnectionManagerTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * String constant holding CMS package name
     */
    private static final String CMS_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementService";

    /**
     * Application LogUtility instance
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Application context instance
     */
    @Mock
    private Context mContext;
    /**
     * Application context instance
     */
    @Mock
    private EventProducer eventProducer;

    /**
     * Instance of CallData.
     */
    private CallData mCallData;

    private ConnectionPolicyManager connectionPolicyManager;

    /**
     * Application ExtSrvManager instance
     */
    private ExtSrvManager extSrvManager;

    /**
     * Instance of testing class {@link ConnectionManager}
     */
    private ConnectionManager mConnectionManager;

    private DeviceManagerServiceImpl mDeviceManagerServiceImpl;

    /**
     * Integer representing an invalid value
     */
    private final int INVALID_INTEGER = -1;


    /**
     * Instance of {@link ConnectionPolicyManager}
     */
    @Mock
    private ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * Instance of {@link DeviceManagerServiceImpl}
     */
    private DeviceManagerServiceImpl mDsInterface;

    /**
     * Instance of {@link ConnectionManagementServiceManager}
     */
    @Mock
    private ConnectionManagementServiceManager mCmsManager;

    /**
     * Instance of DeviceQuery
     */
    private DeviceQuery mDeviceQuery;

    /**
     * Instance of {@link DeviceInformation}
     */
    @Mock
    private DeviceInformation mDeviceInformation;

    /**
     * Instance of {@link IConnectionManagementServiceCallback}
     */
    @Mock
    private IConnectionManagementServiceCallback mIConnectionManagementServiceCallback;

    /**
     * Instance of {@link UsbDevice}
     */
    @Mock
    private UsbDevice mUsbDevice;

    /**
     * PackageManager instance
     */
    @Mock
    private PackageManager mPackageManager;

    /**
     * Instance of intent
     */
    @Mock
    private Intent mIntent;

    /**
     * Instance of {@link WifiConfiguration}
     */
    @Mock
    private WifiConfiguration mWifiConfiguration;

    /**
     * Device ID for testing
     */
    private int mDeviceId = 5;

    /**
     * Usb ID for testing
     */
    private String mUsbId = "803KPYR1598050";

    /**
     * String constant holding instance name of {@link ConnectionManagementServiceManager}
     * in {@link ConnectionManager}
     */
    private final String CMS_MANAGER_FIELD_NAME = "mConnectionManagementServiceManager";

    /**
     * Mac Address for testing
     */
    private final String mMacAddress = "00:11:22";

    /**
     * Instance of BluetoothDevice
     */
    private BluetoothDevice mBluetoothDevice;

    /**
     * Instance of ConnectionManagerEventHandler
     */
    @Mock
    ConnectionManagerEventHandler mConnectionManagerEventHandler;

    /**
     * Instance of ConnectionManagementServiceListener
     */
    ConnectionManagementServiceListener mCmsListener;

    /**
     * Instance of DeviceData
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
     * Connection Manager Id for testing
     */
    private int mConnectionManagerId = 9;

    /**
     * Instance of forceCapUpdateTask
     */
    private ConnectionManager.ForceCapUpdateTask forceCapUpdateTask;

    /**

     * Instance of DeviceInformation
     */
    List<DeviceInformation> deviceInformations = new ArrayList<>();

    /**
     * Instance of PendingWiredDeviceInfoList
     */
    private ArrayList<DeviceInformation> mPendingWiredDeviceInfoList = new ArrayList<>();

    /**
     * List of devices for which projection request is ongoing
     */
    private CopyOnWriteArrayList<Integer> mProjectionRequestOngoingDevices =
            new CopyOnWriteArrayList<>();


    /**
     * @brief Method for mocking fields with usb related return data
     */
    private void mockUsbConnection() {
        List<UsbDevice> usbConnectedDevices = new ArrayList<>();
        deviceInformations.add(mDeviceInformation);
        mUsbDevice = Mockito.mock(UsbDevice.class);
//        mDeviceQuery = Mockito.mock(DeviceQuery.class);

        /*PowerMockito.mockStatic(DeviceQuery.class);
        mDeviceQuery = mock(DeviceQuery.class);
        try {
            FieldSetter.setField(mConnectionManager,
                    ConnectionManager.class.getDeclaredField("mDeviceQuery"),
                    mDeviceQuery);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }*/

        when(mUsbDevice.getSerialNumber()).thenReturn(mUsbId);
        usbConnectedDevices.add(mUsbDevice);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.USB_ID)).thenReturn
                (mUsbId);
        when(mCmsManager.getUsbConnectedDevices()).thenReturn(usbConnectedDevices);
        when(mCmsManager.getDevicesByQuery(anyObject())).thenReturn(deviceInformations);

    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in ConnectionManager class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field field = mConnectionManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mConnectionManager, value);

    }

    /**
     * @brief Private Method used to initialize the data members in ConnectionPolicyManager_getInstance
     */
    private ConnectionPolicyManager ConnectionPolicyManager_getInstance() throws Exception {
        mBluetoothDevice = Mockito.mock(BluetoothDevice.class);
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        //PowerMockito.whenNew(ConnectionManager.class).withArguments(mContext,
        // ConnectionPolicyManager.class).thenReturn(mConnectionManager);
        PowerMockito.whenNew(DeviceInfotainmentStateManager.class).withArguments(mContext,
                ConnectionPolicyManager.class).thenReturn(null);
        return new ConnectionPolicyManager(mContext, eventProducer);
    }


    /**
     * @throws Exception: throws Exception
     * @brief Setup method for initialising test class members
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        Application application = RuntimeEnvironment.application;
        extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        IBinder binder = mock(IBinder.class);
        when(extSrvManager.getService(CMS_SERVICE_PACKAGE_NAME)).thenReturn(binder);
//        PowerMockito.mockStatic(ConnectionManagementServiceManager.class);

        // PowerMockito.suppress(DeviceQuery.class.getConstructor());
        // PowerMockito.suppress(methodsDeclaredIn(DeviceQuery.class));

        mConnectionManagerEventHandler = mock(ConnectionManagerEventHandler.class);
        mContext = mock(Context.class);
        mCmsListener = PowerMockito.mock(ConnectionManagementServiceListener.class);
        IConnectionManagementServiceListener.Stub stub =
                Mockito.mock(IConnectionManagementServiceListener.Stub.class);
        when(extSrvManager.getService(CMS_SERVICE)).thenReturn(null);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        mConnectionManager = new ConnectionManager(mContext, mConnectionPolicyManager,
                mDeviceManagerServiceImpl);
        setPrivateField("sLogUtility", mLogUtility);

        //mCmsManager = mock(ConnectionManagementServiceManager.class);
        // setPrivateField("mCmsManager", mCmsManager);
        PowerMockito.mockStatic(ConnectionManagementServiceManager.class);
        mCmsManager = mock(ConnectionManagementServiceManager.class);
/*
        FieldSetter.setField(mConnectionManager,
                ConnectionManager.class.getDeclaredField("mCmsManager"),
                mCmsManager);
*/

        /*PowerMockito.mockStatic(DeviceQuery.class);
        mDeviceQuery = mock(DeviceQuery.class);
        FieldSetter.setField(mConnectionManager,
                ConnectionManager.class.getDeclaredField("mDeviceQuery"),
                mDeviceQuery);*/

        mPackageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(mPackageManager);
        ResolveInfo resolveInfo;
        resolveInfo = Mockito.mock(ResolveInfo.class);
        List<ResolveInfo> list = new ArrayList<>();
        list.add(resolveInfo);
        mDeviceInformation = mock(DeviceInformation.class);
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId(mDeviceAddress);
        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        mDeviceData.setBluetoothAddress("Address");
        mDeviceData.setProfileEnableStatus(0, true);
        List<Integer> profileList = new ArrayList<>();
        profileList.add(0);
        profileList.add(4);
        profileList.add(7);
        profileList.add(5);
        mDeviceData.setSupportingProfiles(profileList);

        List<BluetoothDevice> bluetoothlist = new ArrayList<>();
        bluetoothlist.add(mBluetoothDevice);


    }

    /**
     * @brief Method to test getDeviceInfo() when mCmsManager is not null
     */
    @Test
    public void test_getDeviceInfo_mCmsManagerNotNull() {
        // mocking
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);

        // method call
//        assertEquals(mDeviceInformation, mConnectionManager.getDeviceInfo(mDeviceId));
    }

    /**
     * @brief Method to test getDeviceInfo() when mCmsManager is null
     */
    @Test
    public void test_getDeviceInfo_mCmsManagerNull() {

        assertNull(mConnectionManager.getDeviceInfo(mDeviceId));
    }

    /**
     * @brief Method to test changedDeviceStatus() when USB is connected
     */
    @Test
    public void test_changedDeviceStatus_usbChangedCapability() throws Exception {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        int connectionType = DeviceServiceConstants.ConnectionType.USB;

        // mocking
        mockUsbConnection();
        setPrivateField("mCmsManager",mCmsManager);

        // method call
        mConnectionManager.changedDeviceStatus(mDeviceId, reason, null);
    }

    /**
     * @brief Method to test getDeviceInfo() when deviceInfo is not null
     */
    @Test
    public void test_changedDeviceStatus_deviceInfoNull() throws Exception {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        mDeviceInformation = null;
        setPrivateField("mCmsManager",mCmsManager);
        // mocking
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        // method call
        mConnectionManager.changedDeviceStatus(mDeviceId, reason, mDeviceInformation);
        // verify
        verifyZeroInteractions(mConnectionPolicyManager);
    }

    /**
     * @brief Method to test changedDeviceStatus() when mCmsManager is null
     */
    @Test
    public void test_changedDeviceStatus_mCmsManagerNull() {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
//        mCmsManager = null;
//        Whitebox.setInternalState(mConnectionManager, CMS_MANAGER_FIELD_NAME, mCmsManager);

        // method call
        mConnectionManager.changedDeviceStatus(mDeviceId, reason, null);

        verifyZeroInteractions(mConnectionPolicyManager);
    }

    /**
     * @brief Method to test changedDeviceStatus() with invalid params
     */
    @Test
    public void test_changedDeviceStatus_invalidParams() throws Exception {
        int reason = INVALID_INTEGER;
        mDeviceId = INVALID_INTEGER;

        // method call
        setPrivateField("mCmsManager",mCmsManager);
        mConnectionManager.changedDeviceStatus(mDeviceId, reason, mDeviceInformation);

        verifyZeroInteractions(mConnectionPolicyManager);
    }


    /**
     * @brief Method to test requestProjection() when USB starts AA
     */
    @Test
    public void test_requestProjection_usbStartAA() throws Exception {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;
        int operation = DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE;
//        PowerMockito.whenNew(DeviceQuery.class).withNoArguments().thenReturn(mDeviceQuery);


        Method privateMethod = ConnectionManager.class.getDeclaredMethod("getUsbConnectedDevices");
        privateMethod.setAccessible(true);
        mockUsbConnection();

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                mIConnectionManagementServiceCallback);

        // verify
//        verify(mCmsManager, times(1)).requestProjection(
//                eq(mDeviceId), eq(operation), any());
    }

    /**
     * @brief Method to test requestProjection()
     */
    @Test
    public void test_requestProjection() throws Exception {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;
        int operation = DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE;
        // PowerMockito.whenNew(DeviceQuery.class).withNoArguments().thenReturn(mDeviceQuery);


        Method privateMethod = ConnectionManager.class.getDeclaredMethod("getUsbConnectedDevices");
        privateMethod.setAccessible(true);
        mockUsbConnection();

        setPrivateField("mCmsManager",mCmsManager);
        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                mIConnectionManagementServiceCallback);

        // verify
//        verify(mCmsManager, times(1)).requestProjection(
//                eq(mDeviceId), eq(operation), any());
    }

    /**
     * @brief Method to test requestProjection() when USB stops AA
     */
    @Test
    public void test_requestProjection_usbStopAA() {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        int operation = DeviceServiceConstants.RequestAction.EV_STOP_ANDROID_AUTO_FORCE;

        // mocking
        mockUsbConnection();

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                mIConnectionManagementServiceCallback);

        // verify
//        verify(mCmsManager, times(1)).requestProjection(
//                eq(mDeviceId), eq(operation), any());
    }

    /**
     * @brief Method to test requestProjection() when USB starts CP
     */
    @Test
    public void test_requestProjection_usbStartCP() {
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;
        int operation = DeviceServiceConstants.RequestAction.EV_START_CARPLAY_FORCE;

        // mocking
        mockUsbConnection();

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                mIConnectionManagementServiceCallback);

        // verify
//        verify(mCmsManager, times(1)).requestProjection(
//                eq(mDeviceId), eq(operation), any());
    }

    /**
     * @brief Method to test requestProjection() when USB stops CP
     */
    @Test
    public void test_requestProjection_usbStopCP() {
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        int profileStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        int operation = DeviceServiceConstants.RequestAction.EV_STOP_CARPLAY_FORCE;

        // mocking
        mockUsbConnection();

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                mIConnectionManagementServiceCallback);

        // verify
//        verify(mCmsManager, times(1)).requestProjection(
//                eq(mDeviceId), eq(operation), any());
    }

    /**
     * @brief Method to test requestProjection() when USB stops CL
     */
    @Test
    public void test_requestProjection_usbStopCL() {
        int profileType = DeviceConstants.PROFILE_CAR_LIFE;
        int profileStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        int operation = DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE;

        // mocking
        mockUsbConnection();

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                mIConnectionManagementServiceCallback);

        // verify
//        verify(mCmsManager, times(1)).requestProjection(
//                eq(mDeviceId), eq(operation), any());
    }

    /**
     * @brief Method to test requestProjection() when USB requests AA with invalid profile
     */
    @Test
    public void test_requestProjection_usbStartAAInvalidProfileStatus() {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = INVALID_INTEGER;
        int operation = DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE;


        // mocking
        mockUsbConnection();

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                mIConnectionManagementServiceCallback);

        // verify
        verify(mCmsManager, times(0)).requestProjection(
                eq(mDeviceId), eq(operation), any());
    }

    /**
     * @brief Method to test requestProjection() when USB starts AA with invalid connection type
     */
    @Test
    public void test_requestProjection_usbStartAAInvalidConnection() {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;
        int operation = DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE;

        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus
                , mIConnectionManagementServiceCallback);

        // verify
        verify(mCmsManager, times(0)).requestProjection(
                eq(mDeviceId), eq(operation), any());
    }

    /**
     * @brief Method to test requestProjection() with invalid profile
     */
    @Test
    public void test_requestProjection_stopInvalidProfile() {
        int profileType = INVALID_INTEGER;
        int profileStatus = DeviceConstants.ConnectionState.DISCONNECTED;

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                mIConnectionManagementServiceCallback);

        // verify
        verify(mCmsManager, times(0)).requestProjection(
                anyInt(), anyInt(), any());
    }

    /**
     * @brief Method to test requestProjection() when deviceInfo is null
     */
    @Test
    public void test_requestProjection_deviceInfoNull() {
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        int profileStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        mDeviceInformation = null;

        // mocking
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                mIConnectionManagementServiceCallback);

        // verify
        verify(mCmsManager, times(0)).requestProjection(
                anyInt(), anyInt(), any());
    }

    /**
     * @brief Method to test requestProjection() when mCmsManager is null
     */
    @Test
    public void test_requestProjection_mCmsManagerNull() {
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        int profileStatus = DeviceConstants.ConnectionState.DISCONNECTED;

//        mCmsManager = null;
//        Whitebox.setInternalState(mConnectionManager, CMS_MANAGER_FIELD_NAME, mCmsManager);

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                mIConnectionManagementServiceCallback);

        // re-mocking to remove null assignment
        mCmsManager = PowerMockito.mock(ConnectionManagementServiceManager.class);

        // verify
//        verifyZeroInteractions(mCmsManager);
    }

    /**
     * @brief Method to test requestProjection() when connected devices are empty
     */
    @Test
    public void test_requestProjection_usbStartAAConnectedDevicesEmpty() {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                mIConnectionManagementServiceCallback);

        // verify
        verify(mCmsManager, times(0)).requestProjection(
                anyInt(), anyInt(), any());
    }

    /**
     * @brief Method to test requestProjection() when connected devices are empty
     */
    @Test
    public void test_requestProjection_wifiAaProjectRequest() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;
        when(mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd()).thenReturn(true);

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                null);
    }

    /**
     * @brief Method to test requestProjection() when connected devices are empty
     */
    @Test
    public void test_requestProjection_nullConnectionManagerService() throws Exception {
        setPrivateField("mCmsManager", mCmsManager);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int profileStatus = DeviceConstants.ConnectionState.CONNECTED;

        // method call
        mConnectionManager.requestProjection(mDeviceId, profileType, profileStatus,
                null);
    }

    /**
     * @brief Method to test changedDeviceList() with BT connected AA
     */
    @Test
    public void test_changedDeviceList_btAA() throws RemoteException {
        // mocking
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        List<DeviceInformation> deviceInformationList = new ArrayList<>();
        deviceInformationList.add(mDeviceInformation);
        when(mCmsManager.getDevices()).thenReturn(deviceInformationList);


        // method call
        try {
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", mDeviceId);
        } catch (Exception e) {
            e.printStackTrace();
        }

        HashMap<String, DeviceInformation> deviceInformationMap = new HashMap<>();
        deviceInformationMap.put(mMacAddress, mDeviceInformation);

        // verify
        // verify(mConnectionPolicyManager, times(1)).onConnectionManagerDeviceListUpdated(
        // deviceInformationMap);
    }

    /**
     * @brief Method to test changedDeviceList() with BT connected CP
     */
    @Test
    public void test_changedDeviceList_btCP() throws RemoteException {
        // mocking
        Set<String> capabilities = new HashSet<>();
        DeviceEvent mDeviceEvent = new DeviceEvent(1, 2);
        capabilities.add(DeviceInformation.DeviceCapability.CAP_CARPLAY);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        List<DeviceInformation> deviceInformationList = new ArrayList<>();
        deviceInformationList.add(mDeviceInformation);
        when(mCmsManager.getDevices()).thenReturn(deviceInformationList);


        // method call
        try {
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", mDeviceId);
        } catch (Exception e) {
            e.printStackTrace();
        }

        HashMap<String, DeviceInformation> deviceInformationMap = new HashMap<>();
        deviceInformationMap.put(mMacAddress, mDeviceInformation);

        // verify
        // verify(mConnectionPolicyManager, times(1)).onConnectionManagerDeviceListUpdated(
        // deviceInformationMap);
    }

    /**
     * @brief Method to test changedDeviceList() with USB connected AA
     */
    @Test
    public void test_changedDeviceList_usbAA() throws RemoteException {
        // mocking
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.USB_ID)).thenReturn(
                mMacAddress);

        List<DeviceInformation> deviceInformationList = new ArrayList<>();
        deviceInformationList.add(mDeviceInformation);
        when(mCmsManager.getDevices()).thenReturn(deviceInformationList);


        // method call
        try {
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", mDeviceId);
        } catch (Exception e) {
            e.printStackTrace();
        }

        HashMap<String, DeviceInformation> deviceInformationMap = new HashMap<>();
        deviceInformationMap.put(mMacAddress, mDeviceInformation);

        // verify
        // verify(mConnectionPolicyManager, times(1)).onConnectionManagerDeviceListUpdated(
        // deviceInformationMap);
    }

    /**
     * @brief Method to test changedDeviceList() with USB connected CL
     */
    @Test
    public void test_changedDeviceList_usbCL() throws RemoteException {
        // mocking
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_CARLIFE);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.USB_ID)).thenReturn(
                mMacAddress);

        List<DeviceInformation> deviceInformationList = new ArrayList<>();
        deviceInformationList.add(mDeviceInformation);
        when(mCmsManager.getDevices()).thenReturn(deviceInformationList);


        // method call
        try {
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", mDeviceId);
        } catch (Exception e) {
            e.printStackTrace();
        }

        HashMap<String, DeviceInformation> deviceInformationMap = new HashMap<>();
        deviceInformationMap.put(mMacAddress, mDeviceInformation);

        // verify
        // verify(mConnectionPolicyManager, times(1)).onConnectionManagerDeviceListUpdated(
        // deviceInformationMap);
    }

    /**
     * @brief Method to test changedDeviceList() with BT connected AA but capabilities
     * returned if null
     */
    @Test
    public void test_changedDeviceList_btAndroidAutoNullCapabilities() throws RemoteException {
        // mocking
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        List<DeviceInformation> deviceInformationList = new ArrayList<>();
        deviceInformationList.add(mDeviceInformation);
        when(mCmsManager.getDevices()).thenReturn(deviceInformationList);

        // method call
        try {
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", mDeviceId);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // verify
        verifyZeroInteractions(mConnectionPolicyManager);
    }

    /**
     * @brief Method to test changedDeviceList() with BT connected AA
     */
    @Test
    public void test_changedDeviceList_btAndroidAutoNullDeviceinfoKey() throws RemoteException {
        // mocking
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);

        List<DeviceInformation> deviceInformationList = new ArrayList<>();
        deviceInformationList.add(mDeviceInformation);
        when(mCmsManager.getDevices()).thenReturn(deviceInformationList);


        // method call
        try {
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", mDeviceId);
        } catch (Exception e) {
            e.printStackTrace();
        }

        HashMap<String, DeviceInformation> deviceInformationMap = new HashMap<>();
        deviceInformationMap.put(mMacAddress, mDeviceInformation);

        // verify
        verifyZeroInteractions(mConnectionPolicyManager);
    }

    /**
     * @brief Method to test changedDeviceList() with empty devices
     */
    @Test
    public void test_changedDeviceList_emptyDevices() throws RemoteException {
        // mocking
        List<DeviceInformation> deviceInformationList = null;
        when(mCmsManager.getDevices()).thenReturn(deviceInformationList);

        // method call
        try {
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", mDeviceId);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // verify
        verifyZeroInteractions(mConnectionPolicyManager);
    }

    /**
     * @brief Method to test changedDeviceList() with empty devices
     */
    @Test
    public void test_changedDeviceList_mCmsManagerNull() throws RemoteException {
        // mocking
//        mCmsManager = null;
//        Whitebox.setInternalState(mConnectionManager, CMS_MANAGER_FIELD_NAME, mCmsManager);

        // method call
        try {
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", mDeviceId);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // verify
        verifyZeroInteractions(mConnectionPolicyManager);
    }

    /**
     * @brief Method to test changedDeviceList() with BT connected AA
     */
    @Test
    public void test_changedDeviceList_deviceEvent() {
        try {
            DeviceEvent deviceEvent = mock(DeviceEvent.class);
            DeviceInformation deviceInformation = mock(DeviceInformation.class);
            when(deviceEvent.getReason()).thenReturn(96);
            when(deviceEvent.getDeviceInformation()).thenReturn(deviceInformation);
            HashMap<String, String> keySet = new HashMap<String, String>();
            keySet.put(Constants.DeviceInfoKey.MERGED_TO, "");
            keySet.put(Constants.DeviceInfoKey.MERGED_FROM, "");
            when(deviceInformation.getExtraData()).thenReturn(keySet);
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", deviceEvent);
            keySet.clear();
            keySet.put(Constants.DeviceInfoKey.MERGED_TO, "012345");
            keySet.put(Constants.DeviceInfoKey.MERGED_FROM, "012345");
            when(deviceInformation.getExtraData()).thenReturn(keySet);
            when(deviceInformation.getExtraData(Constants.DeviceInfoKey.MERGED_FROM)).thenReturn("0123");
            when(deviceInformation.getExtraData(Constants.DeviceInfoKey.MERGED_TO)).thenReturn("012345");
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", deviceEvent);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * @brief Method to test changedDeviceList() with deviceInfo null
     */
    @Test
    public void test_changedDeviceList_deviceInfoNull() {
        try {
            DeviceEvent deviceEvent = mock(DeviceEvent.class);
            when(deviceEvent.getReason()).thenReturn(96);
            when(deviceEvent.getDeviceInformation()).thenReturn(null);
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", deviceEvent);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * @brief Method to test changedDeviceList() with deviceEvent null
     */
    @Test
    public void test_changedDeviceList_deviceEventNull() throws RemoteException {
        try {
            DeviceEvent deviceEvent = null;
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", deviceEvent);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * @brief Method to test changedDeviceList() with deviceEvent null
     */
    @Test
    public void test_changedDeviceList_reasonRemoved() throws RemoteException {
        try {
            DeviceEvent deviceEvent = mock(DeviceEvent.class);
            when(deviceEvent.getReason()).thenReturn(Constants.ChangedStatusReason.DEVICE_REMOVED);
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", deviceEvent);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * @brief Method to test changedDeviceList() with deviceEvent null
     */
    @Test
    public void test_changedDeviceList_invalidOperation() throws RemoteException {
        try {
            DeviceEvent deviceEvent = mock(DeviceEvent.class);
            when(deviceEvent.getReason()).thenReturn(DeviceServiceConstants.INVALID_OPERATION);
            Whitebox.invokeMethod(mConnectionManager, "changedDeviceList", deviceEvent);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is active with AA
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_usbAndroidAutoActive() throws Exception {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int projectionState = DeviceInformation.DeviceCapabilityState.ACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.CONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.USB;
        String capability = DeviceServiceConstants.Capability.ANDROID_AUTO;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        setPrivateField("mCmsManager",mCmsManager);
        when(deviceData.getConnectionManagerDevId()).thenReturn(1);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(1)).thenReturn(deviceInformation);
        // method call
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        when(deviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
//        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is inactive with AA
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_usbAndroidAutoInactive() {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int projectionState = DeviceInformation.DeviceCapabilityState.DISACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.USB;
        String capability = DeviceServiceConstants.Capability.ANDROID_AUTO;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
//        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is active with CP
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_usbCarPlayActive() {
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        String capability = DeviceServiceConstants.Capability.CARPLAY;
        int projectionState = DeviceInformation.DeviceCapabilityState.ACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.CONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.USB;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
//        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is inactive with CP
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_usbCarPlayInactive() {
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        int projectionState = DeviceInformation.DeviceCapabilityState.DISACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.USB;
        String capability = DeviceServiceConstants.Capability.CARPLAY;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
//        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is active with CL
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_usbCarLifeActive() {
        int profileType = DeviceConstants.PROFILE_CAR_LIFE;
        String capability = DeviceServiceConstants.Capability.CARLIFE;
        int projectionState = DeviceInformation.DeviceCapabilityState.ACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.CONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.USB;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
//        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is inactive with CL
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_usbCarLifeInactive() {
        int profileType = DeviceConstants.PROFILE_CAR_LIFE;
        int projectionState = DeviceInformation.DeviceCapabilityState.DISACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.USB;
        String capability = DeviceServiceConstants.Capability.CARLIFE;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
//        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when BT is active with AA
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_btAndroidAutoActive() {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int projectionState = DeviceInformation.DeviceCapabilityState.ACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.CONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.BLUETOOTH;
        String capability = DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
        assertEquals(-1, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is inactive with AA
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_btAndroidAutoInactive() {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int projectionState = DeviceInformation.DeviceCapabilityState.DISACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.BLUETOOTH;
        String capability = DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
        assertEquals(-1, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is active with CP
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_btCarPlayActive() {
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        String capability = DeviceServiceConstants.Capability.WIFI_CARPLAY;
        int projectionState = DeviceInformation.DeviceCapabilityState.ACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.CONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.BLUETOOTH;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
//        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is inactive with CP
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_btCarPlayInactive() {
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        int projectionState = DeviceInformation.DeviceCapabilityState.DISACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.BLUETOOTH;
        String capability = DeviceServiceConstants.Capability.WIFI_CARPLAY;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
//        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is active with CL
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_btCarLifeActive() {
        int profileType = DeviceConstants.PROFILE_CAR_LIFE;
        String capability = DeviceServiceConstants.Capability.WIFI_CARLIFE;
        int projectionState = DeviceInformation.DeviceCapabilityState.ACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.CONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.BLUETOOTH;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
//        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is inactive with CL
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_btCarLifeInactive() {
        int profileType = DeviceConstants.PROFILE_CAR_LIFE;
        int projectionState = DeviceInformation.DeviceCapabilityState.DISACTIVE;
        int connectionStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        int connectionType = DeviceServiceConstants.ConnectionType.BLUETOOTH;
        String capability = DeviceServiceConstants.Capability.WIFI_CARLIFE;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
//        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when deviceInfo is null
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_nullDeviceInfo() {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int connectionStatus = DeviceConstants.ConnectionState.INVALID;
        int connectionType = DeviceServiceConstants.ConnectionType.USB;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        mDeviceInformation = null;
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when mCmsManager is null
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_mCmsManagerNull() {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int connectionStatus = DeviceConstants.ConnectionState.INVALID;

        DeviceData deviceData = PowerMockito.mock(DeviceData.class);

//        mCmsManager = null;
//        Whitebox.setInternalState(mConnectionManager, CMS_MANAGER_FIELD_NAME, mCmsManager);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is active with AA
     * but capability state is invalid
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_usbAndroidAutoInvalidCapabilityState() {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int projectionState = INVALID_INTEGER;
        int connectionStatus = DeviceConstants.ConnectionState.INVALID;
        int connectionType = DeviceServiceConstants.ConnectionType.USB;
        String capability = DeviceServiceConstants.Capability.ANDROID_AUTO;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getCapabilityState(capability)).thenReturn(projectionState);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is active with AA
     * but capability state is invalid
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_usbAndroidAutoInvalidConnectionType() {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        int connectionStatus = DeviceConstants.ConnectionState.INVALID;
        int connectionType = DeviceServiceConstants.ConnectionType.INVALID;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is active with CP
     * but capability state is invalid
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_usbCarPlayInvalidConnectionType() {
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        int connectionStatus = DeviceConstants.ConnectionState.INVALID;
        int connectionType = DeviceServiceConstants.ConnectionType.INVALID;

//        DeviceData deviceData = PowerMockito.mock(DeviceData.class);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        when(deviceData.getConnectionType()).thenReturn(connectionType);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);

        // method call
        int status = mConnectionManager
                .getProjectionProfileConnectionStatus(deviceData, profileType);

        // verify
        assertEquals(connectionStatus, status);
    }

    /**
     * @brief Method to test getProjectionProfileConnectionStatus() when USB is active with CL
     * but capability state is invalid
     */
    @Test
    public void test_getProjectionProfileConnectionStatus_usbCarLifeInvalidConnectionType() {
        int profileType = DeviceConstants.PROFILE_CAR_LIFE;
        DeviceData deviceData = PowerMockito.mock(DeviceData.class);

        // method call
        mConnectionManager.getProjectionProfileConnectionStatus(deviceData, profileType);

    }

    /**
     * @brief Method to test getConnectionType
     */
    @Test
    public void test_getConnectionType() {
        // mocking
        mockUsbConnection();

        // method call
        int connectionType = mConnectionManager.getConnectionType(mDeviceInformation);

        // verify
        assertEquals(DeviceServiceConstants.ConnectionType.INVALID, connectionType);
    }

    /**
     * @brief Method to test getConnectionType when serial number of usb is returned null
     */
    @Test
    public void test_getConnectionType_nullSerialNo() {
        // mocking
        List<UsbDevice> usbConnectedDevices = new ArrayList<>();
//        UsbDevice usbDevice = PowerMockito.mock(UsbDevice.class);
        UsbDevice usbDevice = Mockito.mock(UsbDevice.class);
        when(usbDevice.getSerialNumber()).thenReturn(null);
        usbConnectedDevices.add(usbDevice);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.USB_ID))
                .thenReturn(mUsbId);
        when(mCmsManager.getUsbConnectedDevices()).thenReturn(usbConnectedDevices);

        // method call
        int connectionType = mConnectionManager.getConnectionType(mDeviceInformation);

        // verify
        assertEquals(DeviceServiceConstants.ConnectionType.INVALID, connectionType);
    }

    /**
     * @brief test case for notifyCmsHandler()
     */
    @Test
    public void test_notifyCmsHandler() throws Exception {
        DeviceManagerData deviceManagerData = mock(DeviceManagerData.class);
        DeviceEvent deviceEvent = mock(DeviceEvent.class);
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        hashMap.put("CMS_ON_USB_ATTACH_KEY_DATA", deviceManagerData);

        hashMap.put("CMS_ON_USB_DEATTACH_KEY_DATA", deviceManagerData);
        hashMap.put("CMS_ON_REQUEST_CAPABILITIES_UPDATE_KEY_DATA", deviceManagerData);
        hashMap.put("CMS_ON_REQUEST_CAPABILITIES_UPDATE_DONE_KEY_DATA", deviceManagerData);
        hashMap.put("CMS_CHANGED_DEVICE_STATUS_KEY_DATA", deviceManagerData);

        HashMap<String, DeviceEvent> hashMap1 = new HashMap<>();
        for (int i = 4; i < 11; i++) {
            if (i == 8) {
                hashMap1.put("CMS_CHANGED_DEVICE_LIST_KEY_DATA", deviceEvent);
                mConnectionManager.notifyCmsHandler(i, hashMap1);
            } else {
                mConnectionManager.notifyCmsHandler(i, hashMap);
            }
        }
        mConnectionManager.notifyCmsHandler(0, null);
    }

    /**
     * @brief Method to test changedDeviceStatus()
     */
    @Test
    public void test_changedDeviceStatus() throws Exception {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        setPrivateField("mCmsManager", mCmsManager);



        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        // method call
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(null)).thenReturn(deviceInformations);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        when(mConnectionManagerCallbacks.isDeviceInDb(anyInt())).thenReturn(true);
        mDeviceData.setProjectionCapabilities("ANDROID_AUTO,CAR_PLAY");
////////
//        DeviceQuery deviceQuery = mock(DeviceQuery.class);
//        Parcel p = new Parcel();
//        Parcel p = mock(Parcel.class);
//        DeviceQuery deviceQuery = p.readParcelable(DeviceQuery.class.getClassLoader());
//        PowerMockito.whenNew(DeviceQuery.class).withNoArguments().thenReturn(deviceQuery);
//        when(deviceQuery).thenReturn(deviceQuery);
//        PowerMockito.mockStatic(DeviceQuery.class);
//        DeviceQuery deviceQuery =  Mockito.mock(DeviceQuery.class);
//        PowerMockito.whenNew(DeviceQuery.class).withNoArguments().thenReturn(deviceQuery);
//        setPrivateField("deviceQuery", deviceQuery);

        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);
        // when(mConnectionManager.getUsbConnectedDevices()).thenReturn(deviceInformationsNew);

        // when(mConnectionManager.getConnectionType(mDeviceInformation)).thenReturn(1);

        setPrivateField("mCmsManager",mCmsManager);
        mConnectionManager.changedDeviceStatus(mDeviceId, reason, mDeviceInformation);
    }

    /**
     * @brief Method to test changedDeviceStatus()
     */
    @Test
    public void test_changedDeviceStatus_notifyActiveCap() throws Exception {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_ACTIVE_CAPABILITY;
        setPrivateField("mCmsManager", mCmsManager);

        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        // method call
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(null)).thenReturn(deviceInformations);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        when(mConnectionManagerCallbacks.isDeviceInDb(anyInt())).thenReturn(true);
        mDeviceData.setProjectionCapabilities("ANDROID_AUTO,CAR_PLAY");

        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);

        setPrivateField("mCmsManager", mCmsManager);
        mConnectionManager.changedDeviceStatus(mDeviceId, reason, mDeviceInformation);
    }

    /**
     * @brief Method to test changedDeviceStatus()
     */
    @Test
    public void test_changedDeviceStatus_iPodDeviceInfo() throws Exception {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        setPrivateField("mCmsManager", mCmsManager);

        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        // method call
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(null)).thenReturn(deviceInformations);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        when(mConnectionManagerCallbacks.isDeviceInDb(anyInt())).thenReturn(true);
        mDeviceData.setProjectionCapabilities("ANDROID_AUTO,CAR_PLAY");

        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);

        setPrivateField("mCmsManager", mCmsManager);
        when(mConnectionPolicyManager.isIpodDeviceInfo(mDeviceInformation)).thenReturn(true);
        mConnectionManager.changedDeviceStatus(mDeviceId, reason, mDeviceInformation);
    }

    /**
     * @brief Method to test changedDeviceStatus()
     */
    @Test
    public void test_changedDeviceStatus_maxPaired() throws Exception {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        setPrivateField("mCmsManager", mCmsManager);

        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.CARPLAY);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        // method call
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(null)).thenReturn(deviceInformations);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        when(mConnectionManagerCallbacks.isDeviceInDb(anyInt())).thenReturn(true);
        mDeviceData.setProjectionCapabilities("ANDROID_AUTO,CAR_PLAY");

        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);

        setPrivateField("mCmsManager", mCmsManager);
        when(mConnectionPolicyManager.isIpodDeviceInfo(mDeviceInformation)).thenReturn(false);
        when(mConnectionPolicyManager.getLeastUsedDevice()).thenReturn("");
        when(mConnectionPolicyManager.checkIfMaxPaired(mDeviceInformation, mDeviceId, "")).thenReturn(true);

        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(anyObject())).thenReturn(deviceInformations);

        mConnectionManager.changedDeviceStatus(mDeviceId, reason, mDeviceInformation);
    }

    /**
     * @brief Method to test changedDeviceStatus()
     */
    @Test
    public void test_changedDeviceStatus_maxPairedElseCase() throws Exception {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        setPrivateField("mCmsManager", mCmsManager);

        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        // method call
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(null)).thenReturn(deviceInformations);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        when(mConnectionManagerCallbacks.isDeviceInDb(anyInt())).thenReturn(true);
        mDeviceData.setProjectionCapabilities("ANDROID_AUTO,CAR_PLAY");

        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);

        setPrivateField("mCmsManager", mCmsManager);
        when(mConnectionPolicyManager.isIpodDeviceInfo(mDeviceInformation)).thenReturn(false);
        when(mConnectionPolicyManager.getLeastUsedDevice()).thenReturn("");
        when(mConnectionPolicyManager.checkIfMaxPaired(mDeviceInformation, mDeviceId, "")).thenReturn(true);

        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(anyObject())).thenReturn(deviceInformations);

        mConnectionManager.changedDeviceStatus(mDeviceId, reason, mDeviceInformation);
    }

    /**
     * @brief Method to test changedDeviceStatus()
     */
    @Test
    public void test_changedDeviceStatus_deviceDataNull() throws Exception {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        setPrivateField("mCmsManager", mCmsManager);

        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.CARLIFE);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        // method call
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(null)).thenReturn(deviceInformations);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(null);
        when(mConnectionManagerCallbacks.isDeviceInDb(anyInt())).thenReturn(true);
        mDeviceData.setProjectionCapabilities("ANDROID_AUTO,CAR_PLAY");

        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);

        setPrivateField("mCmsManager", mCmsManager);
        when(mCmsManager.getDeviceInformation(0)).thenReturn(mDeviceInformation);
        when(mDeviceInformation.getExtraData(
                DeviceServiceConstants.DeviceInfo.USB_HUB_PORT_TYPE)).thenReturn(DeviceServiceConstants.USB_TYPE_UNKNOWN);

        mConnectionManager.changedDeviceStatus(mDeviceId, reason, mDeviceInformation);
    }

    /**
     * @brief Method to test changedDeviceStatus()
     */
    @Test
    public void test_changedDeviceStatus_notUsbDevice() throws Exception {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        setPrivateField("mCmsManager", mCmsManager);

        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceConstants.Capability.CARLIFE);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getId()).thenReturn(mDeviceId);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        // method call
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(null)).thenReturn(deviceInformations);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        when(mConnectionManagerCallbacks.isDeviceInDb(anyInt())).thenReturn(true);
        mDeviceData.setProjectionCapabilities("ANDROID_AUTO,CAR_PLAY");

        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);

        setPrivateField("mCmsManager",mCmsManager);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);
        when(deviceInformation.getExtraData(
                DeviceServiceConstants.DeviceInfo.USB_HUB_PORT_TYPE)).thenReturn(DeviceServiceConstants.USB_TYPE_UNKNOWN);

        mConnectionManager.changedDeviceStatus(mDeviceId, reason, mDeviceInformation);
    }

    /**
     * @brief Method to test changedDeviceStatus()
     */
    @Test
    public void test_changedDeviceStatus_withMockConnectionManager() throws Exception {

        ConnectionManager connectionManager = mock(ConnectionManager.class);
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        setPrivateField("mCmsManager", mCmsManager);
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        // method call
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(null)).thenReturn(deviceInformations);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        when(mConnectionManagerCallbacks.isDeviceInDb(anyInt())).thenReturn(true);
        mDeviceData.setProjectionCapabilities("ANDROID_AUTO,CAR_PLAY");

        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);
        when(connectionManager.getUsbConnectedDevices()).thenReturn(deviceInformationsNew);

        when(connectionManager.getConnectionType(mDeviceInformation)).thenReturn(1);

        setPrivateField("mCmsManager", mCmsManager);

        //whenNew(DeviceQuery.class).withNoArguments().thenReturn(mock(DeviceQuery.class));

        mConnectionManager.changedDeviceStatus(mDeviceId, reason, mDeviceInformation);
    }

    /**
     * @brief Method to test changedDeviceStatus()
     */
    @Test
    public void test_changedDeviceStatus_withUsbConnectionType() throws Exception {

        ConnectionManager connectionManager = mock(ConnectionManager.class);
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        setPrivateField("mCmsManager", mCmsManager);
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        // method call
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(null)).thenReturn(deviceInformations);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        when(mConnectionManagerCallbacks.isDeviceInDb(anyInt())).thenReturn(true);
        mDeviceData.setProjectionCapabilities("ANDROID_AUTO,CAR_PLAY");

        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);
        when(connectionManager.getUsbConnectedDevices()).thenReturn(deviceInformationsNew);

        when(connectionManager.getConnectionType(mDeviceInformation)).thenReturn(1);

        setPrivateField("mCmsManager", mCmsManager);

        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(anyObject())).thenReturn(deviceInformations);

        mConnectionManager.changedDeviceStatus(mDeviceId, reason, mDeviceInformation);
    }

    /**
     * @brief Method to test checkActiveCallStatus()
     */
    @Test
    public void test_checkActiveCallStatus() throws Exception {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        setPrivateField("mCmsManager", mCmsManager);


        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        mConnectionManager.projectionRequestAfterCheckActiveCallStatus(mDeviceId, 1, false);
        List<CallData> callDataList = new ArrayList<>();
        mCallData = mock(CallData.class);
        when(mCallData.getCallStatus()).thenReturn(CallData.CALL_STATE_DIALING);
        callDataList.add(mCallData);
        when(mConnectionManagerCallbacks.getCurrentCallList()).thenReturn(callDataList);

        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        mConnectionManager.projectionRequestAfterCheckActiveCallStatus(mDeviceId, 1, true);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(null);
        mConnectionManager.projectionRequestAfterCheckActiveCallStatus(mDeviceId, 1, false);

        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        when(mCallData.getDeviceId()).thenReturn(mDeviceData.getDeviceId());
        when(mCallData.getCallStatus()).thenReturn(CallData.CALL_STATE_ACTIVE);
        when(mConnectionManagerCallbacks.getCurrentCallList()).thenReturn(callDataList);

        mConnectionManager.projectionRequestAfterCheckActiveCallStatus(mDeviceId, 1, true);
        mConnectionManager.projectionRequestAfterCheckActiveCallStatus(mDeviceId, 1, false);
    }


    /**
     * @brief Method to test handleProjectionStart()
     */
    @Test
    public void test_handleProjectionStart() throws Exception {
        int reason = DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY;
        setPrivateField("mCmsManager", mCmsManager);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        List<CallData> callDataList = new ArrayList<>();
        mCallData = mock(CallData.class);
        when(mCallData.getCallStatus()).thenReturn(2);
        callDataList.add(mCallData);
        when(mConnectionManagerCallbacks.getCurrentCallList()).thenReturn(callDataList);

        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);

        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);
        mDeviceData.setProfileEnableStatus(5, true);
        mConnectionManager.handleProjectionStart(mDeviceId, mDeviceInformation, true);

        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
//        when(mCmsManager.getDevicesByQuery(mDeviceQuery)).thenReturn(deviceInformationsNew);

        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);
        mConnectionManager.handleProjectionStart(mDeviceId, mDeviceInformation, true);
        deviceInformationsNew.add(mDeviceInformation);

        setPrivateField("mCmsManager", mCmsManager);
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(anyObject())).thenReturn(deviceInformations);
        when(deviceInformation.getId()).thenReturn(123);
        mConnectionManager.handleProjectionStart(DeviceConstants.PROFILE_HFP, deviceInformation, true);
        when(mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd()).thenReturn(false);
        mConnectionManager.handleProjectionStart(DeviceConstants.PROFILE_HFP, deviceInformation, false);
        when(mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd()).thenReturn(true);
        mConnectionManager.handleProjectionStart(DeviceConstants.PROFILE_IPOD, deviceInformation, false);
        mConnectionManager.handleProjectionStart(DeviceConstants.PROFILE_MTP, deviceInformation, false);

        when(mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd()).thenReturn(true);
        mConnectionManager.handleProjectionStart(mDeviceId, mDeviceInformation, true);
        when(mDeviceInformation.getId()).thenReturn(mDeviceId);
        DeviceData deviceData = mock(DeviceData.class);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(mDeviceId)).thenReturn(deviceData);
        HashMap<Integer, Boolean> profileEnableStatus = new HashMap<>();
        profileEnableStatus.put(DeviceConstants.PROFILE_HFP,false);
        when(deviceData.getProfileEnableStatus()).thenReturn(profileEnableStatus);
        mConnectionManager.handleProjectionStart(DeviceConstants.PROFILE_HFP, mDeviceInformation, true);

    }

    /**
     * @brief Method to test notifyActiveProjectionModeCapabilitiesChanged()
     */
    @Test
    public void test_notifyActiveProjectionModeCapabilitiesChanged() throws Exception {

        // when(mCmsManager.getDeviceInformation(anyInt())).thenReturn(mDeviceInformation);
        mConnectionManager.notifyActiveProjectionModeCapabilitiesChanged(mConnectionManagerId, 1,
                DeviceServiceConstants.ProjectionType.WIRELESS);
        setPrivateField("mCmsManager",mCmsManager);
        mConnectionManager.notifyActiveProjectionModeCapabilitiesChanged(mConnectionManagerId, 1,
                DeviceServiceConstants.ProjectionType.WIRELESS);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mConnectionManagerId)).thenReturn(deviceInformation);
        when(deviceInformation.getActiveCapabilities()).thenReturn(null);
        mConnectionManager.notifyActiveProjectionModeCapabilitiesChanged(mConnectionManagerId, 1,
                DeviceServiceConstants.ProjectionType.WIRELESS);
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add("wifi_AA");
        when(deviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);
        mConnectionManager.notifyActiveProjectionModeCapabilitiesChanged(mConnectionManagerId, 1,
                DeviceServiceConstants.ProjectionType.WIRELESS);
        mConnectionManager.notifyActiveProjectionModeCapabilitiesChanged(mConnectionManagerId, 1,
                DeviceServiceConstants.ProjectionType.WIRED);

    }

    /**
     * @brief test case for notifyHandler()
     */
    @Test
    public void test_notifyHandler() throws Exception {
        DeviceManagerData deviceManagerData = mock(DeviceManagerData.class);
        DeviceEvent deviceEvent = mock(DeviceEvent.class);
        HashMap<String, DeviceManagerData> hashMapDeviceManager = new HashMap<>();
        HashMap<String, Integer> hashMapInteger = new HashMap<>();
        HashMap<String, DeviceInformation> hashMapDeviceInformation = new HashMap<>();
        hashMapDeviceInformation.put("CONNECTION_MANAGER_ADD_DEVICE_INFO_TO_DB",
                mDeviceInformation);
        mConnectionManager.notifyHandler(1, hashMapDeviceInformation);
        hashMapInteger.put("CONNECTION_MANAGER_REQUEST_PROJECTION_FOR_IPOD", 123);
        mConnectionManager.notifyHandler(2, hashMapInteger);
        hashMapInteger.put("CONNECTION_MANAGER_REQUEST_PROJECTION_FOR_MTP", 123);
        mConnectionManager.notifyHandler(10, hashMapInteger);
        hashMapDeviceManager.put("CONNECTION_MANAGER_REQUEST_PROJECTION_WRAPPER",
                deviceManagerData);
        for (int i = 1; i < 11; i++) {
            try {
                mConnectionManager.notifyHandler(i, hashMapDeviceManager);
            } catch (Exception ex) {
                Log.i("Exception", "test_notifyHandler: ");
            }
        }


    }

    /**
     * @brief test case for notifyHandler()
     */
    @Test
    public void test_notifyHandler_hashmapisNull() throws Exception {
        DeviceManagerData deviceManagerData = mock(DeviceManagerData.class);
        DeviceEvent deviceEvent = mock(DeviceEvent.class);
        HashMap<String, DeviceManagerData> hashMapDeviceManager = new HashMap<>();
        HashMap<String, Integer> hashMapInteger = new HashMap<>();
        HashMap<String, DeviceInformation> hashMapDeviceInformation = new HashMap<>();
        DeviceQuery deviceQuery = mock(DeviceQuery.class);
//        PowerMockito.whenNew(DeviceQuery.class).withNoArguments().thenReturn(deviceQuery);
        hashMapDeviceInformation.put("CONNECTION_MANAGER_ADD_DEVICE_INFO_TO_DB",
                mDeviceInformation);

        mConnectionManager.notifyHandler(5, null);

    }

    /**
     * @brief Method to test notifyDevicePaired()
     */
    @Test
    public void test_notifyDevicePaired() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        mBluetoothDevice = Mockito.mock(BluetoothDevice.class);
        when(mBluetoothDevice.getAddress()).thenReturn(mMacAddress);
        when(mBluetoothDevice.getName()).thenReturn(mDeviceName);
        AddBtDeviceResult addBtDeviceResult = mock(AddBtDeviceResult.class);
        when(addBtDeviceResult.getDeviceId()).thenReturn(mDeviceId);
        //when(mCmsManager.addBtDevice(mDeviceName, mMacAddress)).thenReturn(addBtDeviceResult);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        //when(mCmsManager.getDeviceInformation(anyInt())).thenReturn(mDeviceInformation);
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mCmsManager.addBtDevice(mDeviceName, mMacAddress)).thenReturn(mock(AddBtDeviceResult.class));
        mConnectionManager.notifyDevicePaired(mBluetoothDevice);
    }

    /**
     * @brief Method to test getCmsDeviceName Method
     */
    @Test
    public void test_getCmsDeviceName() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mConnectionManagerId)).thenReturn(deviceInformation);
        mConnectionManager.getCmsDeviceName(mConnectionManagerId);
    }

    /**
     * @brief Method to test getCmsDeviceName Method
     */
    @Test
    public void test_getCmsDeviceName_nullDeviceInfo() throws Exception {
        setPrivateField("mCmsManager", mCmsManager);
        when(mCmsManager.getDeviceInformation(mConnectionManagerId)).thenReturn(null);
        mConnectionManager.getCmsDeviceName(mConnectionManagerId);
    }

    /**
     * @brief Method to test getCmsDeviceName Method
     */
    @Test
    public void test_getCmsDeviceName_nullCmsManager() throws Exception {
        setPrivateField("mCmsManager", null);
        mConnectionManager.getCmsDeviceName(mConnectionManagerId);
        setPrivateField("mCmsManager",mCmsManager);
    }

    /**
     * @brief Method to test createExplicitIntent Method
     */
    @Test
    public void test_createExplicitIntent() throws Exception {
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod("createExplicitIntent");
        privateMethod.setAccessible(true);
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = ShadowResolveInfo.newResolveInfo("com.m ", "com.m ", "com.m ");
        resolveInfoList.add(resolveInfo);
        when(packageManager.queryBroadcastReceivers(any(), anyInt())).thenReturn(resolveInfoList);
        privateMethod.invoke(mConnectionManager);
    }

    /**
     * @brief Method to test checkContains Method
     */
    @Test
    public void test_checkContains() throws Exception {
        List<DeviceInformation> projectionList = new ArrayList<>();
        projectionList.add(mDeviceInformation);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod("checkContains",
                DeviceInformation.class, List.class);
        privateMethod.setAccessible(true);
        assertEquals(true, privateMethod.invoke(mConnectionManager, mDeviceInformation,
                projectionList));
    }

    /**
     * @brief Method to test prepareCallTransferPopup Method
     */
    @Test
    public void test_prepareCallTransferPopup() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "prepareCallTransferPopup", int.class, int.class, CallData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, 2, 4, mCallData);
    }

    /**
     * @brief Method to test prepareProjectionUnavailablePopup Method
     */
    @Test
    public void test_prepareProjectionUnavailablePopup() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "prepareProjectionUnavailablePopup", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, mConnectionManagerId, 4);
    }

    /**
     * @brief Method to test sendUsbDetachEventToPopup Method
     */
    @Test
    public void test_sendUsbDetachEventToPopup() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "sendUsbDetachEventToPopup", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, mDeviceId);
    }

    /**
     * @brief Method to test updateDeviceName Method
     */
    @Test
    public void test_updateDeviceName() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod("updateDeviceName",
                DeviceInformation.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, mDeviceInformation);
    }

    /**
     * @brief Method to test updateDeviceName Method
     */
    @Test
    public void test_updateDeviceName_nullCase() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod("updateDeviceName",
                DeviceInformation.class);
        privateMethod.setAccessible(true);
        mDeviceInformation = null;
        privateMethod.invoke(mConnectionManager, mDeviceInformation);
        mDeviceInformation = mock(DeviceInformation.class);
    }

    /**
     * @brief Method to test isProjectionRequestOngoing Method
     */
    @Test
    public void test_isProjectionRequestOngoing() throws Exception {

        mConnectionManager.isProjectionRequestOngoing(mConnectionManagerId);
    }

    /**
     * @brief Method to test isProjectionRequestOngoingAnyOtherDevice Method
     */
    @Test
    public void test_isProjectionRequestOngoingAnyOtherDevice() throws Exception {

        mConnectionManager.isProjectionRequestOngoingAnyOtherDevice(mConnectionManagerId);
    }

    /**
     * @brief Method to test isProjectionRequestOngoingAnyOtherDevice Method
     */
    @Test
    public void test_isProjectionRequestOngoingAnyOtherDevice_notEmpty() throws Exception {
        CopyOnWriteArrayList<Integer> mProjectionRequestOngoingDevices = new CopyOnWriteArrayList<>();
        mProjectionRequestOngoingDevices.add(mConnectionManagerId);
        mProjectionRequestOngoingDevices.add(mDeviceId);
        setPrivateField("mProjectionRequestOngoingDevices",mProjectionRequestOngoingDevices);
        mConnectionManager.isProjectionRequestOngoingAnyOtherDevice(mConnectionManagerId);
    }

    /**
     * @brief Method to test notifyPairingRequest Method
     */
    @Test
    public void test_notifyPairingRequest() throws Exception {

        mConnectionManager.notifyPairingRequest(mDeviceAddress, "1234");
    }

    /**
     * @brief Method to test requestProjectionForIpod Method
     */
    @Test
    public void test_requestProjectionForIpod() throws Exception {
        mConnectionManager.requestProjectionForIpod(mDeviceId);
    }

    /**
     * @brief Method to test requestProjectionWrapper Method
     */
    @Test
    public void test_requestProjectionWrapper() throws Exception {
        IConnectionManagementServiceCallback mConnectionManagermentServiceCallbacks =
                mock(IConnectionManagementServiceCallback.class);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "requestProjectionWrapper", int.class, int.class,
                IConnectionManagementServiceCallback.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, mConnectionManagerId, 1,
                mConnectionManagermentServiceCallbacks);
    }

    /**
     * @brief Method to test getConnectionTypeFromDeviceId Method
     */
    @Test
    public void test_getConnectionTypeFromDeviceId() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        mConnectionManager.getConnectionTypeFromDeviceId(mDeviceId);
    }

    /**
     * @brief Method to test getWirelessDevices Method
     */
    @Test
    public void test_getWirelessDevices() throws Exception {
        List<DeviceInformation> deviceInformationList = new ArrayList<>();
        deviceInformationList.add(mDeviceInformation);
        setPrivateField("mCmsManager",mCmsManager);
        mConnectionManager.getWirelessDevices();
    }

    /**
     * @brief Method to test removeDeviceFromConnectionManagerList Method
     */
    @Test
    public void test_removeDeviceFromConnectionManagerList() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        mConnectionManager.removeDeviceFromConnectionManagerList(mConnectionManagerId);
    }

    /**
     * @brief Method to test removeDeviceFromConnectionManagerList Method
     */
    @Test
    public void test_removeDeviceFromConnectionManagerList_nullCmsManager() throws Exception {
        mConnectionManager.removeDeviceFromConnectionManagerList(mConnectionManagerId);
    }


    /**
     * @brief Method to test getProjectionConnectionType Method
     */
    @Test
    public void test_getProjectionConnectionType() throws Exception {
        IConnectionManagementServiceCallback mConnectionManagermentServiceCallbacks =
                mock(IConnectionManagementServiceCallback.class);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getProjectionConnectionType", DeviceInformation.class);
        privateMethod.setAccessible(true);

        Map<String, Integer> capabilities = new HashMap<>();
        capabilities.put(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO, 2);
        when(mDeviceInformation.getCapabilityStatus()).thenReturn(capabilities);
        Assert.assertEquals(1, privateMethod.invoke(mConnectionManager, mDeviceInformation));
    }

    private void setPrivateField1(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mConnectionManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mConnectionManager, value);

    }

    /**
     * @brief Method to test getProjectionConnectionType Method in
     * ConnectionManagerServiceCallback class
     */
    @Test(expected = Exception.class)
    public void test_onFinish() throws Exception {

        //ConnectionManager.ConnectionManagerServiceCallback
        // connectionManagerServiceCallback=mConnectionManager.new
        // ConnectionManagerServiceCallback(mDeviceId,1);
        ConnectionManager.ConnectionManagerServiceCallback connectionManagerServiceCallback =
                Whitebox.newInstance(ConnectionManager.ConnectionManagerServiceCallback.class);

        //ConnectionManager.ConnectionManagerServiceCallback connectionManagerServiceCallback=spy
        // (mConnectionManager.getClass());
        Field field = connectionManagerServiceCallback.getClass().getDeclaredField("mDeviceId");
        field.setAccessible(true);
        field.set(connectionManagerServiceCallback, mDeviceId);

        field = connectionManagerServiceCallback.getClass().getDeclaredField("mAction");
        field.setAccessible(true);
        field.set(connectionManagerServiceCallback, DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE);

        connectionManagerServiceCallback.onFinish(1);
    }

    /**
     * @brief Method to test getActiveProjectionCapability Method
     */
    @Test
    public void test_getActiveProjectionCapability() throws Exception {

        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add("wifi_AA");
        activeCapabilities.add(DeviceServiceConstants.Capability.WIFI_CARLIFE);
        activeCapabilities.add(DeviceServiceConstants.Capability.WIFI_CARPLAY);
        activeCapabilities.add(DeviceServiceConstants.Capability.CARPLAY);
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        activeCapabilities.add(DeviceServiceConstants.Capability.CARLIFE);
        activeCapabilities.add("Default");

        Assert.assertEquals("wifi_AA",
                mConnectionManager.getActiveProjectionCapability(activeCapabilities));
    }

    /**
     * @brief Method to test getActiveCapability Method
     */
    @Test
    public void test_getActiveCapability() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mConnectionManagerId)).thenReturn(deviceInformation);
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add("wifi_AA");
        when(deviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);
        mConnectionManager.getActiveCapability(mConnectionManagerId);
    }

    /**
     * @brief Test case for isPingTimeOutErrorReceived
     */
    @Test
    public void test_isPingTimeOutErrorReceived() {
        Boolean result = mConnectionManager.isPingTimeOutErrorReceived();
        org.junit.Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for setPingTimeOutErrorReceived
     */
    @Test
    public void test_setPingTimeOutErrorReceived() {
        mConnectionManager.setPingTimeOutErrorReceived(true);
    }

    /**
     * @brief Test case to setRequestReason
     */
    @Test
    public void test_setRequestReason() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "setRequestReason", int.class, boolean.class);
        privateMethod.setAccessible(true);
        mConnectionManager.createRequestReason(mDeviceId, "HFP");
        privateMethod.invoke(mConnectionManager, mDeviceId, false);
        privateMethod.invoke(mConnectionManager, mDeviceId, true);
    }

    /**
     * @brief Method to test removeProjectionActiveDevicesFromCms Method
     */
    @Test
    public void test_removeProjectionActiveDevicesFromCms() throws Exception {
        List<Integer> mProjectionActiveDevicesFromCms = new ArrayList<>();
        mProjectionActiveDevicesFromCms.add(mConnectionManagerId);
        setPrivateField("mProjectionActiveDevicesFromCms",mProjectionActiveDevicesFromCms);
        mConnectionManager.removeProjectionActiveDevicesFromCms(mConnectionManagerId);
    }

    /**
     * @brief Method to test addProjectionActiveDevicesFromCms Method
     */
    @Test
    public void test_addProjectionActiveDevicesFromCms() throws Exception {

        mConnectionManager.addProjectionActiveDevicesFromCms(mConnectionManagerId);
    }

    /**
     * @brief Method to test isProjectionActiveDeviceFromCms Method
     */
    @Test
    public void test_isProjectionActiveDeviceFromCms() throws Exception {

        mConnectionManager.isProjectionActiveDeviceFromCms(mConnectionManagerId);
    }

    /**
     * @brief Method to test  getAaConnectedDeviceList Method
     */
    @Test
    public void test_getAaConnectedDeviceList() throws Exception {

        mConnectionManager.getAaConnectedDeviceList();

    }

    /**
     * @brief Method to test  getCpConnectedDeviceList Method
     */
    @Test
    public void test_getCpConnectedDeviceList() throws Exception {

        mConnectionManager.getCpConnectedDeviceList();

    }

    /**
     * @brief Method to test  getClConnectedDeviceList Method
     */
    @Test
    public void test_getClConnectedDeviceList() throws Exception {
        mConnectionManager.getClConnectedDeviceList();
    }

    /**
     * @brief Method to test  isProjectionActiveForDevice Method
     */
    @Test
    public void test_isProjectionActiveForDevice() throws Exception {

        mConnectionManager.isProjectionActiveForDevice(mConnectionManagerId);
    }

    /**
     * @brief Method to test  isProjectionActiveForDevice Method
     */
   /* @Test
    public void test_isProjectionActiveForDeviceWithList() throws Exception {

        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationList = new ArrayList<>();
        deviceInformationList.add(deviceInformation);
        when(mConnectionManager.getActiveProjectionList()).thenReturn(deviceInformationList);
        mConnectionManager.isProjectionActiveForDevice(mConnectionManagerId);
    }*/

    /**
     * @brief Method to test  isProjectionActive Method
     */
    @Test
    public void test_isProjectionActive() throws Exception {

        mConnectionManager.isProjectionActive(mDeviceAddress);
    }

    /**
     * @brief Method to test  isProjectionActive Method
     */
    @Test
    public void test_isProjectionActiveNullAddress() throws Exception {

        mConnectionManager.isProjectionActive(null);
    }

    /**
     * @brief Method to test  isProjectionActive Method with device data
     */
    @Test
    public void test_isProjectionActiveWithDeviceData() throws Exception {

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceData(anyString())).thenReturn(mDeviceData);
        mConnectionManager.isProjectionActive(mDeviceAddress);
    }

    /**
     * @brief Method to test  requestProjectionForMtp Method
     */
    @Test
    public void test_requestProjectionForMtp() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);
        mConnectionManager.requestProjectionForMtp(mDeviceId);
    }

    /**
     * @brief Method to test  getUsbDeviceById Method
     */
    @Test
    public void test_getUsbDeviceById() throws Exception {

        mConnectionManager.getUsbDeviceById(mDeviceId);
    }

    /**
     * @brief Method to test  sendBroadcastIntent Method
     */
    @Test
    public void test_sendBroadcastIntent() throws Exception {

        when(mContext.getPackageManager()).thenReturn(mPackageManager);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.isDefault = true;
        ActivityInfo activityInfo = new ActivityInfo();
        ApplicationInfo applicationInfo = new ApplicationInfo();
        applicationInfo.packageName = "com.mitsubishielectric.ahu.appservice.devicemanagersrvice" +
                ".devicemanager";
        activityInfo.applicationInfo = applicationInfo;
        resolveInfo.activityInfo = new ActivityInfo();
        resolveInfo.activityInfo = activityInfo;
        resolveInfo.activityInfo.name = "Example";
        resolveInfoList.add(resolveInfo);
        when(mPackageManager.queryBroadcastReceivers(anyObject(), anyInt())).thenReturn(resolveInfoList);


        Bundle bundle = mock(Bundle.class);


        Method privateMethod = ConnectionManager.class.getDeclaredMethod("sendBroadcastIntent",
                Intent.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, mIntent);
    }

    /**
     * @brief Method to test  checkDeviceHasCapability Method
     */
    @Test
    public void test_checkDeviceHasCapability() throws Exception {

        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add("wifi_AA");
        activeCapabilities.add(DeviceServiceConstants.Capability.WIFI_CARLIFE);
        activeCapabilities.add(DeviceServiceConstants.Capability.WIFI_CARPLAY);
        activeCapabilities.add(DeviceServiceConstants.Capability.CARPLAY);
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        activeCapabilities.add(DeviceServiceConstants.Capability.CARLIFE);
        activeCapabilities.add("Default");
        when(mDeviceInformation.getCapabilities()).thenReturn(activeCapabilities);
        when(mCmsManager.getDeviceInformation(anyInt())).thenReturn(mDeviceInformation);
        for (int i = 0; i < 30; i++)
            mConnectionManager.checkDeviceHasCapability(mConnectionManagerId, i);
    }

    /**
     * @brief Method to test  requestClickedWifiStartProjection Method
     */
    @Test
    public void test_requestClickedWifiStartProjection() throws Exception {

//        mockUsbConnection();
        setPrivateField("mCmsManager",mCmsManager);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);

        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.WIFI_CARLIFE);
        capabilities.add(DeviceServiceConstants.Capability.WIFI_CARPLAY);
        capabilities.add(DeviceServiceConstants.Capability.CARPLAY);
        capabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        capabilities.add(DeviceServiceConstants.Capability.CARLIFE);

        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        //when(mCmsManager.getDeviceInformation(anyInt())).thenReturn(mDeviceInformation);
        for (int i = 4; i < 7; i++) {
            try {
                mConnectionManager.requestClickedWifiStartProjection(mDeviceData, i, capabilities);
            } catch (Exception ex) {
                Log.i("Exception", "test_requestClickedWifiStartProjection testcase: ");
            }
        }
    }

    /**
     * @brief Method to test  getProfileFromAction Method
     */
    @Test
    public void test_getProfileFromAction() throws Exception {
        for (int i = 4; i < 7; i++) {
            assertEquals(i, mConnectionManager.getProfileFromAction(i));
        }
    }

    /**
     * @brief Method to test  notifyCallEnded Method
     */
    @Test
    public void test_notifyCallEnded() throws Exception {

        mConnectionManager.notifyCallEnded();
    }

    /**
     * @brief Method to test  requestProjectionByType Method
     */
    @Test
    public void test_requestProjectionByType() throws Exception {
        mConnectionManager.requestProjectionByType(mDeviceId, 1, null);

    }

    /**
     * @brief Method to test  getConnectionTypeFromActiveCapabilities Method
     */
    @Test
    public void test_getConnectionTypeFromActiveCapabilities() throws Exception {

        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getConnectionTypeFromActiveCapabilities", DeviceInformation.class);
        privateMethod.setAccessible(true);
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add("wifi_AA");
        activeCapabilities.add(DeviceServiceConstants.Capability.WIFI_CARLIFE);
        activeCapabilities.add(DeviceServiceConstants.Capability.WIFI_CARPLAY);
        activeCapabilities.add(DeviceServiceConstants.Capability.CARPLAY);
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        activeCapabilities.add(DeviceServiceConstants.Capability.CARLIFE);
        activeCapabilities.add("Default");
        when(mDeviceInformation.getActiveCapabilities()).thenReturn(activeCapabilities);
        privateMethod.invoke(mConnectionManager, mDeviceInformation);

    }

    /**
     * @brief Method to test  requestForceCapabilitiesUpdate Method
     */
    @Test
    public void test_requestForceCapabilitiesUpdate() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mConnectionManagerId)).thenReturn(deviceInformation);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "requestForceCapabilitiesUpdate", String.class, int.class, boolean.class);
        privateMethod.setAccessible(true);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceData(mDeviceName)).thenReturn(mDeviceData);
        privateMethod.invoke(mConnectionManager, mDeviceName, mConnectionManagerId, true);
        mDeviceData.setProjectionCapabilities("ANDROID_AUTO,CAR_PLAY");
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.WIFI_CARPLAY);
        when(deviceInformation.getCapabilities()).thenReturn(capabilities);
        privateMethod.invoke(mConnectionManager, mDeviceName, mConnectionManagerId, false);

    }

    /**
     * @brief Method to test  getOperationTypeOfCarPlay Method
     */
    @Test
    public void test_getOperationTypeOfCarPlay_connectionTypeBluetooth() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getOperationTypeOfCarPlay", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.CONNECTED, DeviceServiceConstants.ConnectionType.BLUETOOTH);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.DISCONNECTED, DeviceServiceConstants.ConnectionType.BLUETOOTH);
        privateMethod.invoke(mConnectionManager, 1, DeviceServiceConstants.ConnectionType.BLUETOOTH);

    }

    /**
     * @brief Method to test  getOperationTypeOfCarPlay Method
     */
    @Test
    public void test_getOperationTypeOfCarPlay_bluetoothConnectionTypeUSB() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getOperationTypeOfCarPlay", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.CONNECTED, DeviceServiceConstants.ConnectionType.USB);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.DISCONNECTED, DeviceServiceConstants.ConnectionType.USB);
        privateMethod.invoke(mConnectionManager, 3, DeviceServiceConstants.ConnectionType.USB);


    }

    /**
     * @brief Method to test  getOperationTypeAndroidAuto Method
     */
    @Test
    public void test_getOperationTypeAndroidAuto_connectionTypeBluetooth() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getOperationTypeAndroidAuto", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.CONNECTED, DeviceServiceConstants.ConnectionType.BLUETOOTH);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.DISCONNECTED, DeviceServiceConstants.ConnectionType.BLUETOOTH);
        privateMethod.invoke(mConnectionManager, 1, DeviceServiceConstants.ConnectionType.BLUETOOTH);
        privateMethod.invoke(mConnectionManager, 1, DeviceServiceConstants.ConnectionType.INVALID);
    }

    /**
     * @brief Method to test  getOperationTypeAndroidAuto Method
     */
    @Test
    public void test_getOperationTypeAndroidAuto_bluetoothConnectionTypeUSB() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getOperationTypeAndroidAuto", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.CONNECTED, DeviceServiceConstants.ConnectionType.USB);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.DISCONNECTED, DeviceServiceConstants.ConnectionType.USB);
        privateMethod.invoke(mConnectionManager, 3, DeviceServiceConstants.ConnectionType.USB);

    }

    /**
     * @brief Method to test  getOperationTypeOfCarLife Method
     */
    @Test
    public void test_getOperationTypeOfCarLife_connectionTypeBluetooth() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getOperationTypeOfCarLife", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.CONNECTED, DeviceServiceConstants.ConnectionType.BLUETOOTH);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.DISCONNECTED, DeviceServiceConstants.ConnectionType.BLUETOOTH);
        privateMethod.invoke(mConnectionManager, 1, DeviceServiceConstants.ConnectionType.BLUETOOTH);
        privateMethod.invoke(mConnectionManager, 1, DeviceServiceConstants.ConnectionType.INVALID);
    }

    /**
     * @brief Method to test  getOperationTypeOfCarLife Method
     */
    @Test
    public void test_getOperationTypeOfCarLife_connectionTypeBluetoothConnectionTypeUSB() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getOperationTypeOfCarLife", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.CONNECTED, DeviceServiceConstants.ConnectionType.USB);
        privateMethod.invoke(mConnectionManager, DeviceConstants.ConnectionState.DISCONNECTED, DeviceServiceConstants.ConnectionType.USB);
        privateMethod.invoke(mConnectionManager, 3, DeviceServiceConstants.ConnectionType.USB);

    }

    /**
     * @throws Exception: Represents Exception.
     * @brief Test case  to  getDevicePortType .
     */
    @Test
    public void test_getDevicePortType() throws Exception {
        int deviceId = 10;
        Set<String> portType = new HashSet<>();
        portType.add("FRONT");
        portType.add("REAR");
        portType.add("UNKNOWN");
        Method privateMethod = ConnectionManager.class.getDeclaredMethod("getDevicePortType", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, deviceId);

    }

    /**
     * @brief Method to test  getCurrentProjectionType
     */
    @Test
    public void test_getCurrentProjectionType() throws Exception {

        String result = mConnectionManager.getCurrentProjectionType(0);
        assertEquals(DeviceServiceConstants.ProjectionType.WIRELESS, result);

    }

    /**
     * @brief Method to test  checkForIpod
     */
    @Test
    public void test_checkForIpod() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "checkForIpod", DeviceInformation.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mConnectionManager, mDeviceInformation);
    }

    /**
     * @brief Method to test  checkForIpod
     */
    @Test
    public void test_checkForIpod_deviceInformationNull() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "checkForIpod", DeviceInformation.class);
        privateMethod.setAccessible(true);
//        privateMethod.invoke(mConnectionManager,null);
    }

    /**
     * @brief Method to test  requestProjectionDirectly
     */
    @Test
    public void test_requestProjectionDirectly() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "requestProjectionDirectly", DeviceInformation.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mConnectionManager, mDeviceInformation);


    }

    /**
     * @brief Method to test requestProjectionDirectly null call
     */
    @Test
    public void test_requestProjectionDirectlyNull() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "requestProjectionDirectly", DeviceInformation.class);
        privateMethod.setAccessible(true);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        deviceInformation = null;
        privateMethod.invoke(mConnectionManager, deviceInformation);
    }

    /**
     * @brief Method to test  isWiredProjection
     */
    @Test
    public void test_isWiredProjection() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "isWiredProjection", DeviceInformation.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mConnectionManager, mDeviceInformation);

    }

    /**
     * @brief Method to test  isNewCapabilityFoundOrNewDevice
     */
    @Test
    public void test_isNewCapabilityFoundOrNewDevice() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "isNewCapabilityFoundOrNewDevice", DeviceInformation.class, int.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mConnectionManager, mDeviceInformation, 2);


    }

    /**
     * @brief Method to test  getCapabilityStateOfAndroidAuto
     */
    @Test
    public void test_getCapabilityStateOfAndroidAuto() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getCapabilityStateOfAndroidAuto", DeviceInformation.class, int.class);
        privateMethod.setAccessible(true);
        for (int i = 0; i < 3; i++) {
            try {
                privateMethod.invoke(mConnectionManager, mDeviceInformation, i);
            } catch (Exception ex) {
                Log.i("Exception", "test_requestClickedWifiStartProjection testcase: ");
            }
        }


    }

    /**
     * @brief Method to test  getCapabilityStateOfAndroidAuto
     */
    @Test
    public void test_getCapabilityStateOfAndroidAuto_notpresent() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getCapabilityStateOfAndroidAuto", DeviceInformation.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, null, 0);


    }

    /**
     * @brief Method to test  getCapabilityStateOfAndroidAuto
     */
    @Test
    public void test_getCapabilityStateOfCarPlay() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getCapabilityStateOfCarPlay", DeviceInformation.class, int.class);
        privateMethod.setAccessible(true);

        for (int i = 0; i < 3; i++) {
            try {
                privateMethod.invoke(mConnectionManager, mDeviceInformation, i);
            } catch (Exception ex) {
                Log.i("Exception", "test_getCapabilityStateOfCarPlay: ");
            }
        }


    }

    /**
     * @brief Method to test  getCapabilityStateOfAndroidAuto
     */
    @Test
    public void test_getCapabilityStateOfCarPlay_deviceInformationNull() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getCapabilityStateOfCarPlay", DeviceInformation.class, int.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mConnectionManager, null, 0);

    }

    /**
     * @brief Method to test  getCapabilityStateOfCarLife
     */
    @Test
    public void test_getCapabilityStateOfCarLife() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getCapabilityStateOfCarLife", DeviceInformation.class, int.class);
        privateMethod.setAccessible(true);
        for (int i = 0; i < 3; i++) {
            try {
                privateMethod.invoke(mConnectionManager, mDeviceInformation, i);
            } catch (Exception ex) {
                Log.i("Exception", "test_getCapabilityStateOfCarLife: ");
            }
        }
        privateMethod.invoke(mConnectionManager, null, 0);

    }

    /**
     * @brief Method to test  getCapabilityStateOfCarLife
     */
    @Test
    public void test_getCapabilityStateOfCarLife_deviceInformationNull() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getCapabilityStateOfCarLife", DeviceInformation.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, null, 0);

    }

    /**
     * @brief Method to test  isProjectionStopOperation
     */
    @Test
    public void test_isProjectionStopOperation() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "isProjectionStopOperation", int.class);
        privateMethod.setAccessible(true);
        for (int i = 0; i < 26; i++) {
            privateMethod.invoke(mConnectionManager, i);
        }

    }


    /**
     * @brief Method to test  notifyCallEnded Method
     */
    @Test
    public void test_isIap2Supported() throws Exception {
        mBluetoothDevice = mock(BluetoothDevice.class);
        ParcelUuid[] uuids =
                new ParcelUuid[] {
                        ParcelUuid.fromString("00000000-1111-2222-3333-000000000011"),
                        ParcelUuid.fromString("00000000-1111-2222-3333-0000000000aa")
                };
        when(mBluetoothDevice.getUuids()).thenReturn(uuids);
        mConnectionManager.isIap2Supported(mBluetoothDevice);
    }

    /**
     * @brief Method to test  notifyCallEnded Method
     */
    @Test
    public void test_isIap2SupportedBluetoothNull() throws Exception {
        mConnectionManager.isIap2Supported(null);
    }

    /**
     * @brief Method to test  startHfpDisconnectTimer
     */
    @Test
    public void test_startHfpDisconnectTimer() throws Exception {

        mConnectionManager.startHfpDisconnectTimer(2, "deviceid");
    }

    /**
     * @brief Method to test  setProjectionRequestOngoingDevice
     */
    @Test
    public void test_setProjectionRequestOngoingDevice() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "setProjectionRequestOngoingDevice", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, 2, 34);
    }

    /**
     * @brief Method to test  getCapabilityFromOperation
     */
    @Test
    public void test_getCapabilityFromOperation() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getCapabilityFromOperation", int.class);
        privateMethod.setAccessible(true);
        for (int i = 0; i <= 26; i++) {
            privateMethod.invoke(mConnectionManager, i);
        }

    }

    /**
     * @brief Method to test  isCarLifeCapabilityFound
     */
    @Test
    public void test_isCarLifeCapabilityFound() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "isCarLifeCapabilityFound", DeviceInformation.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, mDeviceInformation);

    }


    /**
     * @brief Method to test  handleAddDeviceInfoToDb
     */
    @Test
    public void test_handleAddDeviceInfoToDb() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "handleAddDeviceInfoToDb", DeviceInformation.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, mDeviceInformation);

    }


    /**
     * @brief Method to test getProjectionActiveWiredDeviceProfile
     */
    @Test
    public void test_getProjectionActiveWiredDeviceProfile() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "getProjectionActiveWiredDeviceProfile", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mCmsManager",mCmsManager);
        privateMethod.invoke(mConnectionManager, 2);
    }


    /**
     * @brief Method to test  notifyUsbDeviceDetach
     */
    @Test
    public void test_notifyUsbDeviceDetach() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "notifyUsbDeviceDetach", int.class, UsbDevice.class, boolean.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, 2, mUsbDevice, true, 2);
        privateMethod.invoke(mConnectionManager, 2, mUsbDevice, false, 2);

    }

    /**
     * @brief Method to test  isCarLifeCapabilityFoundInRearPort
     */
    @Test
    public void test_isCarLifeCapabilityFoundInRearPort_notFound() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "isCarLifeCapabilityFoundInRearPort", DeviceInformation.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mConnectionManager, mDeviceInformation);
    }

    /**
     * @brief Method to test  isCarLifeCapabilityFoundInRearPort
     */
    @Test
    public void test_isCarLifeCapabilityFoundInUnknownPort() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "isCarLifeCapabilityFoundInRearPort", DeviceInformation.class);
        privateMethod.setAccessible(true);
        ConnectionManager manager = mock(ConnectionManager.class);
        Set<String> set = new HashSet<>();
        set.add(DeviceServiceConstants.Capability.CARLIFE);
        PowerMockito.when(mDeviceInformation, mDeviceInformation.getCapabilities()).thenReturn(set);
        PowerMockito.when(manager.getDevicePortType(anyInt()))
                .thenReturn(DeviceServiceConstants.USB_TYPE_UNKNOWN);
        privateMethod.invoke(manager, mDeviceInformation);
    }

    /**
     * @brief Method to test  isIpodProjectionRequired
     */
    @Test
    public void test_isIpodProjectionRequired() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "isIpodProjectionRequired", DeviceInformation.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, mDeviceInformation);
        Set<String> set = new HashSet<>();
        set.add(DeviceServiceConstants.Capability.IPOD);
        PowerMockito.when(mDeviceInformation, mDeviceInformation.getCapabilities()).thenReturn(set);
        //Mockito.when(mConnectionManager.getDevicePortType(anyInt(), eq(0))).thenReturn(DeviceServiceConstants.USB_TYPE_UNKNOWN);
        privateMethod.invoke(mConnectionManager, mDeviceInformation);


    }

    /**
     * @brief Method to test  getActiveProjectionList
     *//*
    @Test
    public void test_getActiveProjectionList() throws Exception {
        mDeviceQuery = PowerMockito.mock(DeviceQuery.class);
        doReturn(mDeviceQuery).when(mConnectionManager, "createActiveCapabilityQueryForProjection", ArgumentMatchers.anyString());
        mConnectionManager.getActiveProjectionList();
    }*/

    /**
     * @brief Method to test notifyRequestCapabilitiesUpdate
     */
    @Test
    public void test_notifyRequestCapabilitiesUpdate() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "notifyRequestCapabilitiesUpdate", int.class, IConnectionManagementServiceCallback.class);
        IConnectionManagementServiceCallback callback = mock(IConnectionManagementServiceCallback.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, 2, callback);

    }

    /**
     * @brief Method to test notifyRequestCapabilitiesUpdate null callback
     */
    @Test
    public void test_notifyRequestCapabilitiesUpdateNullCallback() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "notifyRequestCapabilitiesUpdate", int.class, IConnectionManagementServiceCallback.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, 2, null);

    }


    /**
     * @brief Method to test notifyRequestCapabilitiesUpdateDone
     */
    @Test
    public void test_notifyRequestCapabilitiesUpdateDone_nullDeviceData() throws Exception {
        mConnectionPolicyManager = mock(ConnectionPolicyManager.class);
        setPrivateField("mConnectionPolicyManager", mConnectionPolicyManager);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "notifyRequestCapabilitiesUpdateDone", int.class, int.class);
        privateMethod.setAccessible(true);
        forceCapUpdateTask = mock(ConnectionManager.ForceCapUpdateTask.class);
        privateMethod.invoke(mConnectionManager, 2, 2);

    }

    /**
     * @brief Method to test notifyRequestCapabilitiesUpdateDone
     */
    @Test
    public void test_notifyRequestCapabilitiesUpdateDone() throws Exception {
        mConnectionPolicyManager = mock(ConnectionPolicyManager.class);
        setPrivateField("mConnectionPolicyManager", mConnectionPolicyManager);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "notifyRequestCapabilitiesUpdateDone", int.class, int.class);
        privateMethod.setAccessible(true);
        forceCapUpdateTask = mock(ConnectionManager.ForceCapUpdateTask.class);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(mDeviceId)).thenReturn(mock(DeviceData.class));
        privateMethod.invoke(mConnectionManager, 5, 2);

    }

    /**
     * @brief Method to test isMtpSupported
     */
    @Test
    public void test_isMtpSupported() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "isMtpSupported", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mCmsManager",mCmsManager);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.CARLIFE);
        when(deviceInformation.getCapabilities()).thenReturn(capabilities);
        privateMethod.invoke(mConnectionManager, mDeviceId);

    }

    /**
     * @brief Method to test isMtpSupported
     */
    @Test
    public void test_isMtpSupported_mtpCapability() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "isMtpSupported", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mCmsManager", mCmsManager);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.MTP);
        when(deviceInformation.getCapabilities()).thenReturn(capabilities);
        privateMethod.invoke(mConnectionManager, mDeviceId);

    }

    /**
     * @brief Method to test isMtpSupported
     */
    @Test
    public void test_isMtpSupported_nullCase() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "isMtpSupported", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mCmsManager", mCmsManager);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(null);
        privateMethod.invoke(mConnectionManager, mDeviceId);

    }

    /**
     * @brief Method to test prepareProjectionSwitchNotificationPopup
     */
    @Test
    public void test_prepareProjectionSwitchNotificationPopup() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "prepareProjectionSwitchNotificationPopup", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, 2, 2);
//        privateMethod.invoke(mConnectionManager,null);

    }

    /**
     * @brief Method to test updateAddDeviceButtonState
     */
    @Test
    public void test_updateAddDeviceButtonState() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "updateAddDeviceButtonState", int.class, boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mConnectionManager, 2, true);
//        privateMethod.invoke(mConnectionManager,null);

    }

    /**
     * @brief Method to test  checkIPodCapabilities
     */
    @Test
    public void test_checkIPodCapabilities() throws Exception {

        mConnectionManager.checkIPodCapabilities(2);
    }


    /**
     * @brief Method to test checkHfpDisconnectTimer
     */
    @Test
    public void test_checkHfpDisconnectTimer() throws Exception {
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "checkHfpDisconnectTimer", int.class, int.class);
        privateMethod.setAccessible(true);
        Timer mHfpDisconnectTimer = mock(Timer.class);
        setPrivateField("mHfpDisconnectTimer",mHfpDisconnectTimer);
//        Object mHfpDisconnectTimerTask = ConnectionManager_hfpDisconnectTimerTask();
//        setPrivateField("mHfpDisconnectTimerTask",mHfpDisconnectTimerTask);

        privateMethod.invoke(mConnectionManager, 2, 2);

    }

    /**
     * @brief Private method to create innerclass object for HfpDisconnectTimerTask
     */

    private Object ConnectionManager_hfpDisconnectTimerTask() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager$HfpDisconnectTimerTask");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(mConnectionManager.getClass(), int.class, String.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mConnectionManager, mDeviceId, mDeviceAddress);

    }

    /**
     * @brief Method to test  isWiredOperation
     */
    @Test
    public void test_isWiredOperation() throws Exception {


        for (int i = 0; i < 26; i++) {
            mConnectionManager.isWiredOperation(i);
        }

    }


    /**
     * @brief Method to test checkUnknownDeviceCapabilityChange
     */
    @Test
    public void test_checkUnknownDeviceCapabilityChange() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        deviceInformations.add(mDeviceInformation);
        setPrivateField("mDeviceWithUnknownConnectionType", deviceInformations);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS))
                .thenReturn(mDeviceAddress);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod(
                "checkUnknownDeviceCapabilityChange", String.class);
        privateMethod.setAccessible(true);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        DeviceData deviceData = mock(DeviceData.class);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(
                mDeviceInformation.getId())).thenReturn(deviceData);
        List<Integer> mSupportingProfiles = new ArrayList<>();
        mSupportingProfiles.add(DeviceConstants.PROFILE_HFP);
        when(deviceData.getSupportingProfiles()).thenReturn(mSupportingProfiles);
        privateMethod.invoke(mConnectionManager, mDeviceAddress);

    }

    /**
     * @brief Method to test  getProjectionStatus
     */
    @Test
    public void test_getProjectionStatus() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        when(mCmsManager.getDeviceInformation(2)).thenReturn(mock(DeviceInformation.class));
        mConnectionManager.getProjectionStatus(2, 2, DeviceConstants.PROFILE_ANDROID_AUTO);
        mConnectionManager.getProjectionStatus(2, 2, DeviceConstants.PROFILE_CAR_PLAY);
        mConnectionManager.getProjectionStatus(2, 2, DeviceConstants.PROFILE_CAR_LIFE);
        mConnectionManager.getProjectionStatus(2, 2, 2);
    }

    /**
     * @brief Method to test  getProjectionStatus
     */
    @Test
    public void test_getProjectionStatus_nullDeviceInfo() throws Exception {
        setPrivateField("mCmsManager", mCmsManager);
//        when(mCmsManager.getDeviceInformation(2)).thenReturn(mock(null));
        mConnectionManager.getProjectionStatus(2, 2, DeviceConstants.PROFILE_ANDROID_AUTO);
    }

    /**
     * @brief Method to test  getActiveProjectionDeviceId
     */
    @Test
    public void test_getActiveProjectionDeviceId() throws Exception {
        setPrivateField("mCmsManager", mCmsManager);
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(anyObject())).thenReturn(deviceInformations);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        DeviceData deviceData = mock(DeviceData.class);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(
                mDeviceInformation.getId())).thenReturn(deviceData);
        when(deviceData.getDeviceId()).thenReturn("deviceData");
        mConnectionManager.getActiveProjectionDeviceId();
    }

    /**
     * @brief Method to test  requestProjectionWired
     */
    @Test
    public void test_requestProjectionWired() {
        when(mConnectionPolicyManager.isLastModeDevice(mDeviceId)).thenReturn(false);
        mConnectionManager.requestProjectionWired(mDeviceId, mDeviceInformation);

    }

    /**
     * @brief Method to test requestProjectionWired with lastModeStatus
     */
    @Test
    public void test_requestProjectionWiredWithLastModeStatus() {
        when(mConnectionPolicyManager.isLastModeDevice(mDeviceId)).thenReturn(true);
        mConnectionManager.requestProjectionWired(mDeviceId, mDeviceInformation);

    }

    /**
     * @brief Method to test  requestProjectionWired with SLEEP/STANDBY true
     */
    @Test
    public void test_requestProjectionWiredWithSleepTrue() throws Exception {
        when(mConnectionPolicyManager.isLastModeDevice(mDeviceId)).thenReturn(true);
        when(mConnectionPolicyManager.isSystemSleepOrStandby()).thenReturn(true);
        mConnectionManager.requestProjectionWired(mDeviceId, mDeviceInformation);

    }

    /**
     * @brief Method to test  requestProjectionWired with SLEEP/STANDBY false
     */
    @Test
    public void test_requestProjectionWiredWithSleepFalse() throws Exception {
        when(mConnectionPolicyManager.isLastModeDevice(mDeviceId)).thenReturn(true);
        when(mConnectionPolicyManager.isSystemSleepOrStandby()).thenReturn(false);
        mConnectionManager.requestProjectionWired(mDeviceId, mDeviceInformation);

    }

    /**
     * @brief Method to test  requestProjectionWired with Ecall check
     */
    @Test
    public void test_requestProjectionWiredWithEcallCheck() throws Exception {
        setPrivateField("mConnectionManagerCallbacks", null);
        when(mConnectionPolicyManager.getIsECallInProgress()).thenReturn(true);
        mConnectionManager.requestProjectionWired(mDeviceId, mDeviceInformation);

    }


    /**
     * @brief Method to test  clearPendingWiredDeviceInfoList
     */
    @Test
    public void test_clearPendingWiredDeviceInfoList() throws Exception {
        mConnectionManager.clearPendingWiredDeviceInfoList();
    }

    /**
     * @brief Method to test  isAnyProjectionRequestOngoing
     */
    @Test
    public void test_isAnyProjectionRequestOngoing() throws Exception {
        mConnectionManager.isAnyProjectionRequestOngoing();
    }

    /**
     * @brief Method to test  getSupportedWifiMode
     */
    @Test
    public void test_getSupportedWifiMode() throws Exception {
        mConnectionManager.getSupportedWifiMode();
    }

    /**
     * @brief Method to test  getCarLifeSupportedDevices
     */
    @Test
    public void test_getCarLifeSupportedDevices() throws Exception {
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);
        // when(mConnectionManager.getUsbConnectedDevices()).thenReturn(deviceInformationsNew);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod("getUsbConnectedDevices");
        privateMethod.setAccessible(true);
        mockUsbConnection();

        setPrivateField("mCmsManager", mCmsManager);
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(anyObject())).thenReturn(deviceInformations);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        DeviceData deviceData = mock(DeviceData.class);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(
                mDeviceInformation.getId())).thenReturn(deviceData);
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.CARLIFE);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);

        mConnectionManager.getCarLifeSupportedDevices();

    }

    /**
     * @brief Method to test  getCarLifeSupportedDevices
     */
    @Test
    public void test_getCarLifeSupportedDevices_nullCapabilities() throws Exception {
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);
        // when(mConnectionManager.getUsbConnectedDevices()).thenReturn(deviceInformationsNew);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod("getUsbConnectedDevices");
        privateMethod.setAccessible(true);
        mockUsbConnection();

        setPrivateField("mCmsManager", mCmsManager);
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(anyObject())).thenReturn(deviceInformations);
        when(mDeviceInformation.getCapabilities()).thenReturn(null);

        mConnectionManager.getCarLifeSupportedDevices();

    }

    /**
     * @brief Method to test  getCarLifeSupportedDevices
     */
    @Test
    public void test_getCarLifeSupportedDevices_nullDeviceData() throws Exception {
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);
        // when(mConnectionManager.getUsbConnectedDevices()).thenReturn(deviceInformationsNew);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod("getUsbConnectedDevices");
        privateMethod.setAccessible(true);
        mockUsbConnection();

        setPrivateField("mCmsManager", mCmsManager);
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(anyObject())).thenReturn(deviceInformations);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(
                mDeviceInformation.getId())).thenReturn(null);
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.CARLIFE);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);

        mConnectionManager.getCarLifeSupportedDevices();

    }

    /**
     * @brief Method to test  getCarLifeSupportedDevices
     */
    @Test
    public void test_getCarLifeSupportedDevices_emptyCapability() throws Exception {
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(10);
        deviceInformationsNew.add(deviceInformation);
        // when(mConnectionManager.getUsbConnectedDevices()).thenReturn(deviceInformationsNew);
        Method privateMethod = ConnectionManager.class.getDeclaredMethod("getUsbConnectedDevices");
        privateMethod.setAccessible(true);
        mockUsbConnection();

        setPrivateField("mCmsManager", mCmsManager);
        deviceInformations.add(mDeviceInformation);
        when(mCmsManager.getDevicesByQuery(anyObject())).thenReturn(deviceInformations);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        DeviceData deviceData = mock(DeviceData.class);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(
                mDeviceInformation.getId())).thenReturn(deviceData);
        Set<String> capabilities = new HashSet<>();
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);

        mConnectionManager.getCarLifeSupportedDevices();

    }

    /**
     * @brief Method to test  processPendingWiredProjection
     */
    @Test
    public void test_processPendingWiredProjection() throws Exception {
        deviceInformations.add(mDeviceInformation);
        setPrivateField("mPendingWiredDeviceInfoList", deviceInformations);
        mConnectionManager.processPendingWiredProjection();

    }

    /**
     * @brief Method to test  clearProjectionRequestedList
     */
    @Test
    public void test_clearProjectionRequestedList() throws Exception {

        mConnectionManager.clearProjectionRequestedList();
    }


    /**
     * @brief Method to test  unSetProjectionRequestOngoingDevice
     */
    @Test
    public void test_unSetProjectionRequestOngoingDevice() throws Exception {

        mConnectionManager.unSetProjectionRequestOngoingDevice(2);
    }

    /**
     * @brief Method to test  showDeviceListScreen
     */
    @Test
    public void test_showDeviceListScreen() throws Exception {
        mConnectionManager.showDeviceListScreen();
    }

    /**
     * @brief Method to test  getProfileConnectionStatus
     */
    @Test
    public void test_getProfileConnectionStatus() throws Exception {
        mConnectionManager.getProfileConnectionStatus(2);
    }

    /**
     * @brief Method to test  getProfileConnectionStatus
     */
    @Test
    public void test_getProfileConnectionStatus_stateNull() throws Exception {
        mConnectionManager.getProfileConnectionStatus(0);

    }

    /**
     * @brief Method to test  cancelProjectionRequest
     */
    @Test
    public void test_cancelProjectionRequest() throws Exception {
        mConnectionManager.cancelProjectionRequest("profile", "deviceid");

    }

    /**
     * @brief Test case to handle sendStopSwitchIntentToDmm
     */
    @Test
    public void test_sendStopSwitchIntentToDmm() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("sendStopSwitchIntentToDmm");
        method.setAccessible(true);
        method.invoke(mConnectionManager);
    }

    /**
     * @brief Test case to handle sendStopSwitchIntentToDmm with mIsStartSwitchToClIntentSend True
     */
    @Test
    public void test_sendStopSwitchIntentToDmm_mIsStartSwitchToClIntentSendTrue()
            throws Exception {

        setPrivateField("mIsStartSwitchToClIntentSend", true);
        ProjectionProxy mProjectionProxy = Mockito.mock(ProjectionProxy.class);
        // Field field = mConnectionPolicyManager.getClass().getDeclaredField("mProjectionProxy");
        // field.setAccessible(true);
        // field.set(mConnectionPolicyManager, mProjectionProxy);

        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("sendStopSwitchIntentToDmm");
        method.setAccessible(true);
        method.invoke(mConnectionManager);
    }

    /**
     * @brief Test case to handle checkAndUpdateProjectionConnectionStatus
     */
    @Test
    public void test_checkAndUpdateProjectionConnectionStatus() {
        DeviceData deviceData = mock(DeviceData.class);
        when(mConnectionPolicyManager.getDeviceDataFromDevId(mDeviceId)).thenReturn(deviceData);
        mConnectionManager.checkAndUpdateProjectionConnectionStatus(mDeviceId,
                Constants.FAILURE_STATUS, DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_AUTO);
        mConnectionManager.checkAndUpdateProjectionConnectionStatus(mDeviceId,
                Constants.FAILURE_STATUS, DeviceServiceConstants.RequestAction.EV_STOP_ANDROID_AUTO_FORCE);
    }

    /**
     * @brief Test case to handle createCallback
     */
    @Test
    public void test_createCallback() {
        IConnectionManagementServiceCallback iConnectionManagementServiceCallback;
        iConnectionManagementServiceCallback = mConnectionManager.createCallback(
                1, 2, 1);
        Assert.assertNotNull(iConnectionManagementServiceCallback);
    }

    /**
     * @brief Test case for removeTempDeviceAfterWiredRequestFailure.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_removeTempDeviceAfterWiredRequestFailure() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mConnectionManager.getClass()
                .getDeclaredMethod("removeTempDeviceAfterWiredRequestFailure", int.class, int.class);
        method.setAccessible(true);
        DeviceData deviceData = mock(DeviceData.class);
        when(mConnectionPolicyManager.getDeviceDataFromDevId(mDeviceId)).thenReturn(deviceData);
        when(deviceData.getCpProjectionRequestCalledMaxDevice()).thenReturn(true);
        method.invoke(mConnectionManager, mDeviceId,DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE);
    }

    /**
     * @throws NoSuchFieldException:     Represents NoSuchFieldException.
     * @throws IllegalAccessException:   Represents IllegalAccessException.
     * @throws NoSuchMethodException     : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     * @brief Test case for removeTempDeviceAfterWiredRequestFailure.
     */
    @Test
    public void test_removeTempDeviceAfterWiredRequestFailure_nullDeviceData() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mConnectionManager.getClass()
                .getDeclaredMethod("removeTempDeviceAfterWiredRequestFailure", int.class, int.class);
        method.setAccessible(true);
        when(mConnectionPolicyManager.getDeviceDataFromDevId(mDeviceId)).thenReturn(null);
        method.invoke(mConnectionManager, mDeviceId, DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE);
    }


    /**
     * @brief Test case to decideCurrentCapability
     */
    @Test
    public void test_decideCurrentCapability() {
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.WIFI_CARPLAY);
        String result = mConnectionManager.decideCurrentCapability(activeCapabilities);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case to getActiveProjectionListForMenubarIconStatus
     */
    @Test
    public void test_getActiveProjectionListForMenubarIconStatus() throws Exception {

        setPrivateField("mCmsManager", mCmsManager);

        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        when(mDeviceInformation.getCapabilityState(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)).thenReturn(DeviceConstants.ConnectionState.CONNECTED);
        when(mDeviceInformation.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS)).thenReturn(
                mMacAddress);

        // method call
        deviceInformations.add(mDeviceInformation);
        deviceInformations.add(null);
        when(mCmsManager.getDevicesByQuery(any())).thenReturn(deviceInformations);

        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        when(mConnectionManagerCallbacks.isDeviceInDb(anyInt())).thenReturn(true);
        mConnectionManager.getActiveProjectionListForMenubarIconStatus();
    }

    /**
     * @brief Test case to requestProjectionIgnoreEnableStatus
     */
    @Test
    public void test_requestProjectionIgnoreEnableStatus() {
        mConnectionManager.requestProjectionIgnoreEnableStatus(1, 1
                , mIConnectionManagementServiceCallback);
    }

    /**
     * @brief Test case to getDevicePortNumber
     */
    @Test
    public void test_getDevicePortNumber() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mock(DeviceInformation.class));
        int result = mConnectionManager.getDevicePortNumber(1);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case to getBluetoothAddress
     */
    @Test
    public void test_getBluetoothAddress() {

        String result = mConnectionManager.getBluetoothAddress(mDeviceInformation);
        Assert.assertNull(result);
    }

    /**
     * @brief Test case to isUsbConnectedDevice
     */
    @Test
    public void test_isUsbConnectedDevice() throws InvocationTargetException,
            IllegalAccessException, NoSuchMethodException {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("isUsbConnectedDevice", DeviceInformation.class);
        method.setAccessible(true);
        boolean result = (Boolean) method.invoke(mConnectionManager, mDeviceInformation);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case to getActiveProjectionProfile
     */
    @Test
    public void test_getActiveProjectionProfile() throws Exception {
        int result = mConnectionManager.getActiveProjectionProfile();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case to getConnectionProfileName
     */
    @Test
    public void test_getConnectionProfileName() throws Exception {
        mConnectionManager.getConnectionProfileName("profile name");
//        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case to checkIfMtpCapabilitiesOnly
     */
    @Test
    public void test_checkIfMtpCapabilitiesOnly() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("checkIfMtpCapabilitiesOnly", int.class);
        method.setAccessible(true);
        setPrivateField("mCmsManager",mCmsManager);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        boolean result = (Boolean) method.invoke(mConnectionManager, mDeviceId);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case to checkIfMtpCapabilitiesOnly
     */
    @Test
    public void test_checkIfMtpCapabilitiesOnly_mtp() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("checkIfMtpCapabilitiesOnly", int.class);
        method.setAccessible(true);
        setPrivateField("mCmsManager", mCmsManager);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);
        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.MTP);
        when(deviceInformation.getCapabilities()).thenReturn(capabilities);
        boolean result = (Boolean) method.invoke(mConnectionManager, mDeviceId);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test case to isProjectionEnabledOrNew
     */
    @Test
    public void test_isProjectionEnabledOrNew() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("isProjectionEnabledOrNew", int.class, int.class);
        method.setAccessible(true);
        boolean result = (Boolean) method.invoke(mConnectionManager, 1, 1);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test case to isProjectionEnabledOrNew
     */
    @Test
    public void test_isProjectionEnabledOrNewDefault() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("isProjectionEnabledOrNew", int.class, int.class);
        method.setAccessible(true);
        boolean result = (Boolean) method.invoke(mConnectionManager, 1, -1);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test case to setForceCapUpdatingDevice
     */
    @Test
    public void test_setForceCapUpdatingDevice() throws Exception {
        mConnectionManager.setForceCapUpdatingDevice(1);

    }

    /**
     * @brief Test case to setDeviceToDelete with ForceCapUpdateTask null
     */
    @Test
    public void test_setDeviceToDeleteForceCapUpdateTaskNull() throws Exception {
        mBluetoothDevice = mock(BluetoothDevice.class);
        mConnectionManager.setDeviceToDelete(mBluetoothDevice);
    }

    /**
     * @brief Test case to setDeviceToDelete
     */
    @Test
    public void test_setDeviceToDelete() throws Exception {
        forceCapUpdateTask = mock(ConnectionManager.ForceCapUpdateTask.class);
        setPrivateField("mForceCapUpdateTask", forceCapUpdateTask);
        mConnectionManager.setDeviceToDelete(mBluetoothDevice);
    }

    @RunWith(RobolectricTestRunner.class)
    @PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
    @PrepareForTest({ConnectionManager.ForceCapUpdateTask.class})
    public static class ForceCapUpdateTaskTest {

        /**
         * Instance of forceCapUpdateTask
         */
        private ConnectionManager.ForceCapUpdateTask forceCapUpdateTask;
        /**
         * Device ID for testing
         */
        private int mDeviceId = 5;

        @Test
        public void testSetter_deviceId() throws Exception {
            forceCapUpdateTask = mock(ConnectionManager.ForceCapUpdateTask.class);
            forceCapUpdateTask.setDeviceId(1234);
            mDeviceId = 1234;
            assertEquals("Fields didn't match", mDeviceId, 1234);
        }

        @Test
        public void testGetter_deviceId() throws Exception {
            forceCapUpdateTask = mock(ConnectionManager.ForceCapUpdateTask.class);
            forceCapUpdateTask.setDeviceId(0);
            mDeviceId = forceCapUpdateTask.getDeviceId();
            assertEquals("field wasn't retrieved properly", mDeviceId, 0);
        }

        /*@Test
        public void testForceCapUpdateTask_setDeviceToDelete() throws Exception {
            forceCapUpdateTask = mock(ConnectionManager.ForceCapUpdateTask.class);
            mBluetoothDevice = mock(BluetoothDevice.class);
            forceCapUpdateTask.setDeviceToDelete(mBluetoothDevice);
        }*/
    }

    /**
     * @brief Test case to runAndCancelForceCapUpdateTimer with forceCapUpdateTask null
     */
    @Test
    public void test_runAndCancelForceCapUpdateTimerForceCapUpdateTaskNull() throws Exception {
        setPrivateField("mForceCapUpdateTask", null);
        mConnectionManager.runAndCancelForceCapUpdateTimer();

    }

    /**
     * @brief Test case to runAndCancelForceCapUpdateTimer
     */
    @Test
    public void test_runAndCancelForceCapUpdateTimer_nullForceCapUpdateTimer() throws Exception {
        forceCapUpdateTask = mock(ConnectionManager.ForceCapUpdateTask.class);
        setPrivateField("mForceCapUpdateTask", forceCapUpdateTask);
        mConnectionManager.runAndCancelForceCapUpdateTimer();
    }

    /**
     * @brief Test case to runAndCancelForceCapUpdateTimer
     */
    @Test
    public void test_runAndCancelForceCapUpdateTimer() throws Exception {
        forceCapUpdateTask = mock(ConnectionManager.ForceCapUpdateTask.class);
        setPrivateField("mForceCapUpdateTask", forceCapUpdateTask);
        Timer mForceCapUpdateTimer = mock(Timer.class);
        setPrivateField("mForceCapUpdateTimer", mForceCapUpdateTimer);
        mConnectionManager.runAndCancelForceCapUpdateTimer();

    }

    /**
     * @brief Test case to checkAndCancelPairingSuccessTimer with mPairingSuccessTimer null
     */
    @Test
    public void test_checkAndCancelPairingSuccessTimermPairingSuccessTimerNull() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("checkAndCancelPairingSuccessTimer", int.class);
        method.setAccessible(true);
        method.invoke(mConnectionManager, 1);
    }

    /**
     * @brief Test case to checkAndCancelPairingSuccessTimer with DeviceData null
     */
    @Test
    public void test_checkAndCancelPairingSuccessTimerDeviceDataNull() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("checkAndCancelPairingSuccessTimer", int.class);
        method.setAccessible(true);
        Timer autoConnectionTimer = Mockito.mock(Timer.class);
        setPrivateField("mPairingSuccessTimer", autoConnectionTimer);
        int deviceId = 1234;
        setPrivateField("mPairingSucessDeviceId", deviceId);
        method.invoke(mConnectionManager, 1234);
    }

    /**
     * @brief Test case to checkAndCancelPairingSuccessTimer
     */
    @Test
    public void test_checkAndCancelPairingSuccessTimer() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("checkAndCancelPairingSuccessTimer", int.class);
        method.setAccessible(true);
        Timer autoConnectionTimer = Mockito.mock(Timer.class);
        setPrivateField("mPairingSuccessTimer", autoConnectionTimer);
        int deviceId = 1234;
        setPrivateField("mPairingSucessDeviceId", deviceId);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(mDeviceData);
        method.invoke(mConnectionManager, 1234);
    }

    /**
     * @brief Test case to getConnectionProgress
     */
    @Test
    public void test_getConnectionProgress() throws Exception {
        String result = mConnectionManager.getConnectionProgress();
        Assert.assertNull(result);
    }

    /**
     * @brief Test case to getCapabilitiesFromCms
     */
    @Test
    public void test_getCapabilitiesFromCms() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("getCapabilitiesFromCms", int.class, int.class, boolean.class);
        method.setAccessible(true);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> deviceInformationsNew = new ArrayList<>();
        when(deviceInformation.getId()).thenReturn(mDeviceId);
        deviceInformationsNew.add(deviceInformation);

        setPrivateField("mCmsManager", mCmsManager);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mDeviceInformation);

        Set<String> capabilities = new HashSet<>();
        capabilities.add(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        method.invoke(mConnectionManager, mDeviceId, DeviceServiceConstants
                .DEFAULT_INDEX_ZERO, true);
        capabilities.remove(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO);
        capabilities.add(DeviceServiceConstants.Capability.CARPLAY);
        when(mDeviceInformation.getCapabilities()).thenReturn(capabilities);
        method.invoke(mConnectionManager, mDeviceId, DeviceServiceConstants
                .DEFAULT_INDEX_ZERO, true);
        method.invoke(mConnectionManager, mDeviceId, DeviceServiceConstants
                .INDEX_MINUS_ONE, true);
        method.invoke(mConnectionManager, mDeviceId, DeviceServiceConstants
                .INDEX_MINUS_TWO, true);
    }

    /**
     * @brief Test case to handle isAaProjectionRequestOngoing
     */
    @Test
    public void test_isAaProjectionRequestOngoing() throws Exception {
        mConnectionManager.isAaProjectionRequestOngoing(mConnectionManagerId);
    }

    /**
     * @brief Test case to handle isAaProjectionRequestOngoing
     */
    @Test
    public void test_isAaProjectionRequestOngoingForAndroidAuto() throws Exception {
        ConcurrentHashMap<Integer, Integer> mProjectionRequestOngoingProfileMap = new ConcurrentHashMap<>();
        mProjectionRequestOngoingProfileMap.put(mConnectionManagerId, DeviceConstants.PROFILE_ANDROID_AUTO);
        setPrivateField("mProjectionRequestOngoingProfileMap", mProjectionRequestOngoingProfileMap);
        mConnectionManager.isAaProjectionRequestOngoing(mConnectionManagerId);
    }

    /**
     * @brief Method to check setCpProjectionRequestCalledMaxDevice
     */
    @Test
    public void test_setCpProjectionRequestCalledMaxDevice() throws Exception {
        mConnectionManager.setCpProjectionRequestCalledMaxDevice(true);
    }

    /**
     * @brief Method to check getCpProjectionRequestCalledMaxDevice
     */
    @Test
    public void test_getCpProjectionRequestCalledMaxDevice() throws Exception {
        mConnectionManager.getCpProjectionRequestCalledMaxDevice();
    }

    /**
     * @brief Test case for showMaxDevicePairedPopup
     */
    @Test
    public void test_showMaxDevicePairedPopup() throws Exception {
        mConnectionManager.showMaxDevicePairedPopup(String.valueOf(mDeviceId));
    }

    /**
     * @brief Test case for showMaxDevicePairedPopup with device data
     */
    @Test
    public void test_showMaxDevicePairedPopupWithDeviceData() throws Exception {
        when(mConnectionPolicyManager.getLeastUsedDevice()).thenReturn("1234");
        DeviceData deviceData = mock(DeviceData.class);
        when(mConnectionPolicyManager.getDeviceData(anyString())).thenReturn(deviceData);
        mConnectionManager.showMaxDevicePairedPopup(String.valueOf(mDeviceId));
    }

    /**
     * @brief Test case for checkIfMaxPaired
     */
    @Test
    public void test_checkIfMaxPaired() throws Exception {
        mConnectionManager.checkIfMaxPaired(mDeviceInformation, mDeviceId);
    }

    /**
     * @brief Test case for setExtraDataToCms
     */
    @Test
    public void test_setExtraDataToCms() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        mConnectionManager.setExtraDataToCms(mDeviceId, "key", "value");
    }

    /**
     * @brief Test case for setExtraDataToCms
     */
    @Test
    public void test_setExtraDataToCms_null() throws Exception {
        setPrivateField("mCmsManager", null);
        mConnectionManager.setExtraDataToCms(mDeviceId, "key", "value");
        setPrivateField("mCmsManager",mCmsManager);
    }


    /**
     * @brief Test case for createRequestReason
     */
    @Test
    public void test_createRequestReason() throws Exception {
        mConnectionManager.createRequestReason(mDeviceId, "value");
    }

    /**
     * @brief Test case to isAndroidAutoSupported
     */
    @Test
    public void test_isAndroidAutoSupported() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("isAndroidAutoSupported", int.class);
        method.setAccessible(true);
        boolean result = (Boolean) method.invoke(mConnectionManager, 12);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case to getRequestProjectionType
     */
    @Test
    public void test_getRequestProjectionType() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("getRequestProjectionType", int.class, int.class, int.class);
        method.setAccessible(true);
        for (int i = 4; i <= 10; i++) {
            method.invoke(mConnectionManager, i, 2, 3);
        }
    }

    /**
     * @brief Test case to checkShouldLaunchProjectionKey
     */
    @Test
    public void test_checkShouldLaunchProjectionKey() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("checkShouldLaunchProjectionKey", int.class, DeviceData.class);
        method.setAccessible(true);
        method.invoke(mConnectionManager, 3, mDeviceData);
    }

    /**
     * @brief Test case to handleRequestProjectionWrapper
     */
    @Test
    public void test_handleRequestProjectionWrapper() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("handleRequestProjectionWrapper", int.class, int.class,
                        IConnectionManagementServiceCallback.class);
        method.setAccessible(true);
        setPrivateField("mCmsManager",mCmsManager);
        method.invoke(mConnectionManager, 3, 23, mIConnectionManagementServiceCallback);
    }

    /**
     * @brief Test case for handleRequestProjectionForIpod
     */
    @Test
    public void test_handleRequestProjectionForIpod() throws Exception {
        mConnectionManager.handleRequestProjectionForIpod(12);
    }

    /**
     * @brief Test case to handleRequestProjectionMtp
     */
    @Test
    public void test_handleRequestProjectionMtp() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("handleRequestProjectionMtp", int.class);
        method.setAccessible(true);
        method.invoke(mConnectionManager, 3);
    }

    /**
     * @brief Test case to registerCmsIntentFilter
     */
    @Test
    public void test_registerCmsIntentFilter() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("registerCmsIntentFilter");
        method.setAccessible(true);
        method.invoke(mConnectionManager);
    }

    /**
     * @brief Test case to registerCmsIntentFilter when context is null
     */
    @Test
    public void test_registerCmsIntentFilterNullContext() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("registerCmsIntentFilter");
        method.setAccessible(true);
        setPrivateField("mContext", null);
        method.invoke(mConnectionManager);
    }

    /**
     * @brief Test case to registerToCms when context is null
     */
    @Test
    public void test_registerToCms() throws Exception {
        Method method = mConnectionManager.getClass().getDeclaredMethod
                ("registerToCms");
        method.setAccessible(true);
        //  PowerMockito.when(mConnectionManager, "bindCmsService").thenReturn(true);
        int mCmsRebindCount = 4;
        setPrivateField("mCmsRebindCount", mCmsRebindCount);
        mCmsManager = mock(ConnectionManagementServiceManager.class);

        extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(ConnectionManagementServiceManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(ConnectionManagementServiceManager.getInstance()).thenReturn(mCmsManager);
        IBinder binder = mock(IBinder.class);
        when(extSrvManager.getService(CMS_SERVICE)).thenReturn(binder);

        method.invoke(mConnectionManager);
    }

    /**
     * @brief Method to test test_notifyUsbDeviceAttach()
     */
    @Test
    public void test_notifyUsbDeviceAttach() throws Exception {
        setPrivateField("mCmsManager",mCmsManager);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(mock(DeviceInformation.class));
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(mDeviceId)).thenReturn(mock(DeviceData.class));
        mConnectionManager.notifyUsbDeviceAttach(mDeviceId, mUsbDevice, false, 122);
    }

    /**
     * @brief Test case for bindCmsService method.
     */
    @Test
    public void test_connectToVehicleConfigManager() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(ConnectionManagementServiceManager.class);
        ExtSrvManager extSrvManager = Mockito.mock(ExtSrvManager.class);
        ConnectionManagementServiceManager managementServiceManager = Mockito.mock(ConnectionManagementServiceManager.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        PowerMockito.when(ConnectionManagementServiceManager.getInstance()).thenReturn(managementServiceManager);
        PowerMockito.when(extSrvManager.getService(
                CMS_SERVICE)).thenReturn(mock(IBinder.class));
        Method method = mConnectionManager.getClass()
                .getDeclaredMethod("bindCmsService");
        method.setAccessible(true);
        method.invoke(mConnectionManager);
    }

    /**
     * @brief Method to test test_notifyUsbDeviceAttach()
     */
    @Test
    public void test_notifyUsbDeviceAttach_elseCase() throws Exception {
        setPrivateField("mCmsManager", mCmsManager);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        mConnectionManager.notifyUsbDeviceAttach(mDeviceId, mUsbDevice, false, 122);
    }

    /**
     * @brief Method to test test_notifyUsbDeviceAttach()
     */
    @Test
    public void test_notifyUsbDeviceAttach_nullCmsManager() throws Exception {
        setPrivateField("mCmsManager", null);
        mConnectionManager.notifyUsbDeviceAttach(mDeviceId, mUsbDevice, false, 122);
    }

    /**
     * @brief Test case to check onReceive() method in A2dpEventReceiver inner class with null action
     */
    @Test
    public void test_forceCapUpdateTaskSetDeviceToDelete() throws Exception {
        Object creationForceCapUpdateTask = innerClassCreation_forceCapUpdateTask();
        Method mMethod = creationForceCapUpdateTask.getClass().getDeclaredMethod("setDeviceToDelete", BluetoothDevice.class);
        mBluetoothDevice = mock(BluetoothDevice.class);
        mMethod.invoke(creationForceCapUpdateTask, mBluetoothDevice);
    }

    /**
     * @brief Test case to check onReceive() method in A2dpEventReceiver inner class with null action
     */
    @Test
    public void test_forceCapUpdateTaskSetDeviceToDelete_nullBluetoothDevice() throws Exception {
        Object creationForceCapUpdateTask = innerClassCreation_forceCapUpdateTask();
        Method mMethod = creationForceCapUpdateTask.getClass().getDeclaredMethod("setDeviceToDelete", BluetoothDevice.class);
        BluetoothDevice bluetoothDevice = null;
        mMethod.invoke(creationForceCapUpdateTask, bluetoothDevice);
    }

    /**
     * @brief Test case to check onReceive() method in A2dpEventReceiver inner class with null action
     */
    @Test
    public void test_forceCapUpdateTaskRun_nullDeviceToDelete() throws Exception {
        Object creationForceCapUpdateTask = innerClassCreation_forceCapUpdateTask();
        Method mMethod = creationForceCapUpdateTask.getClass().getDeclaredMethod("run");
        mMethod.invoke(creationForceCapUpdateTask);
    }

    /**
     * @brief Test case to check onReceive() method in A2dpEventReceiver inner class with null action
     */
    @Test
    public void test_forceCapUpdateTaskRun() throws Exception {
        Object creationForceCapUpdateTask = innerClassCreation_forceCapUpdateTask();
        BluetoothDevice mDeviceToDelete = mock(BluetoothDevice.class);
        Field field = creationForceCapUpdateTask.getClass().getDeclaredField("mDeviceToDelete");
        field.setAccessible(true);
        field.set(creationForceCapUpdateTask, mDeviceToDelete);
        Method mMethod = creationForceCapUpdateTask.getClass().getDeclaredMethod("run");
        mMethod.invoke(creationForceCapUpdateTask);
    }

    /**
     * @brief Test case to check onReceive() method in A2dpEventReceiver inner class with null action
     */
    @Test
    public void test_forceCapUpdateTaskGetDeviceId() throws Exception {
        Object creationForceCapUpdateTask = innerClassCreation_forceCapUpdateTask();
        Method mMethod = creationForceCapUpdateTask.getClass().getDeclaredMethod("getDeviceId");
        mMethod.invoke(creationForceCapUpdateTask);
    }

    /**
     * @brief Test case to check onReceive() method in A2dpEventReceiver inner class with null action
     */
    @Test
    public void test_forceCapUpdateTaskSetDeviceId() throws Exception {
        Object creationForceCapUpdateTask = innerClassCreation_forceCapUpdateTask();
        Method mMethod = creationForceCapUpdateTask.getClass().getDeclaredMethod("setDeviceId", int.class);
        mMethod.invoke(creationForceCapUpdateTask, mDeviceId);
    }

    /**
     * @brief   inner class creation for ForceCapUpdateTask
     */
    private Object innerClassCreation_forceCapUpdateTask() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager$ForceCapUpdateTask");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(ConnectionManager.class, int.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mConnectionManager, mDeviceId);
    }

    /**
     * @brief Test case to check ClickedRequestProjectionCallback inner class
     */
    @Test
    public void test_clickedRequestProjectionCallback() throws Exception {
        Object projectionCallback = innerClassCreation_clickedRequestProjectionCallback(DeviceConstants.PROFILE_CAR_LIFE,
                DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE, true);
        Method mMethod = projectionCallback.getClass().getDeclaredMethod("onFinish", int.class);
        Field mSecondTimeConnection =  projectionCallback.getClass().getDeclaredField("mSecondTimeConnection");
        mSecondTimeConnection.setAccessible(true);
        mSecondTimeConnection.set(projectionCallback,true);
        mMethod.invoke(projectionCallback, 1);
    }

    /**
     * @brief Test case to check ClickedRequestProjectionCallback inner class
     */
    @Test
    public void test_clickedRequestProjectionCallback_caseSusccess() throws Exception {
        Object projectionCallback = innerClassCreation_clickedRequestProjectionCallback(DeviceConstants.PROFILE_CAR_LIFE,
                DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE, true);
        Method mMethod = projectionCallback.getClass().getDeclaredMethod("onFinish", int.class);
        Field mSecondTimeConnection = projectionCallback.getClass().getDeclaredField("mSecondTimeConnection");
        mSecondTimeConnection.setAccessible(true);
        mSecondTimeConnection.set(projectionCallback, true);
        mMethod.invoke(projectionCallback, 0);
    }

    /**
     * @brief Test case to check ClickedRequestProjectionCallback inner class
     */
    @Test
    public void test_clickedRequestProjectionCallback_falseSecondTimeConnection() throws Exception {
        Object projectionCallback = innerClassCreation_clickedRequestProjectionCallback(DeviceConstants.PROFILE_CAR_LIFE,
                DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE, true);
        Method mMethod = projectionCallback.getClass().getDeclaredMethod("onFinish", int.class);

        setPrivateField("mCmsManager",mCmsManager);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);
        // method call
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.ANDROID_AUTO);
        when(deviceInformation.getCapabilities()).thenReturn(activeCapabilities);

        mMethod.invoke(projectionCallback, 1);
    }

    /**
     * @brief Test case to check ClickedRequestProjectionCallback inner class
     */
    @Test
    public void test_clickedRequestProjectionCallback_falseSecondTimeConnectionAndroidAuto() throws Exception {
        Object projectionCallback = innerClassCreation_clickedRequestProjectionCallback(DeviceConstants.PROFILE_ANDROID_AUTO,
                DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE, true);
        Method mMethod = projectionCallback.getClass().getDeclaredMethod("onFinish", int.class);

        setPrivateField("mCmsManager", mCmsManager);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);
        // method call
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO);
        when(deviceInformation.getCapabilities()).thenReturn(activeCapabilities);

        mMethod.invoke(projectionCallback, 1);
    }

    /**
     * @brief Test case to check ClickedRequestProjectionCallback inner class
     */
    @Test
    public void test_clickedRequestProjectionCallback_falseSecondTimeConnectionCarPlay() throws Exception {
        Object projectionCallback = innerClassCreation_clickedRequestProjectionCallback(DeviceConstants.PROFILE_CAR_PLAY,
                DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE, true);
        Method mMethod = projectionCallback.getClass().getDeclaredMethod("onFinish", int.class);

        setPrivateField("mCmsManager", mCmsManager);
        DeviceData deviceData = Mockito.mock(DeviceData.class);
        when(deviceData.getConnectionManagerDevId()).thenReturn(mDeviceId);
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        when(mCmsManager.getDeviceInformation(mDeviceId)).thenReturn(deviceInformation);
        // method call
        Set<String> activeCapabilities = new HashSet<>();
        activeCapabilities.add(DeviceServiceConstants.Capability.WIFI_CARPLAY);
        when(deviceInformation.getCapabilities()).thenReturn(activeCapabilities);

        mMethod.invoke(projectionCallback, 1);
    }

    /**
     * @brief Test case to check ClickedRequestProjectionCallback inner class
     */
    @Test
    public void test_clickedRequestProjectionCallback_failure11() throws Exception {
        Object projectionCallback = innerClassCreation_clickedRequestProjectionCallback(DeviceConstants.PROFILE_CAR_LIFE,
                DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE, false);
        Method mMethod = projectionCallback.getClass().getDeclaredMethod("onFinish", int.class);
        mMethod.invoke(projectionCallback, DeviceServiceConstants.FAILURE_STATUS_IS_11);
    }

    /**
     * @brief Test case to check ClickedRequestProjectionCallback inner class
     */
    @Test
    public void test_clickedRequestProjectionCallback_failure11ElseCase() throws Exception {
        Object projectionCallback = innerClassCreation_clickedRequestProjectionCallback(DeviceConstants.PROFILE_CAR_LIFE,
                DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARPLAY_FORCE, false);
        Method mMethod = projectionCallback.getClass().getDeclaredMethod("onFinish", int.class);
        mMethod.invoke(projectionCallback, DeviceServiceConstants.FAILURE_STATUS_IS_11);
    }

    /**
     * @brief Test case to check ClickedRequestProjectionCallback inner class
     */
    @Test
    public void test_clickedRequestProjectionCallback_failure11Else() throws Exception {
        Object projectionCallback = innerClassCreation_clickedRequestProjectionCallback(DeviceConstants.PROFILE_CAR_LIFE,
                DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE, true);
        Method mMethod = projectionCallback.getClass().getDeclaredMethod("onFinish", int.class);
        mMethod.invoke(projectionCallback, DeviceServiceConstants.FAILURE_STATUS_IS_11);
    }


    /**
     * @brief   inner class creation for ClickedRequestProjectionCallback
     * @param profile
     * @param operation
     * @param mProjectionRequestCalled
     */
    private Object innerClassCreation_clickedRequestProjectionCallback(int profile, int operation, boolean mProjectionRequestCalled) throws Exception {

        // suppress(constructor(IConnectionManagementServiceCallback.Stub.class));
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager$ClickedRequestProjectionCallback");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(ConnectionManager.class, int.class,
                int.class, int.class, boolean.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mConnectionManager, mDeviceId,profile, operation, mProjectionRequestCalled);
    }

    /**
     * @brief Test case to check ConnectionManagerServiceCallback inner class
     */
    @Test
    public void test_connectionManagerServiceCallback() throws Exception {
        Object projectionCallback = innerClassCreation_connectionManagerServiceCallback(
                DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE);
        Method mMethod = projectionCallback.getClass().getDeclaredMethod("onFinish", int.class);
        mMethod.invoke(projectionCallback, 0);
    }

    /**
     * @brief Test case to check ConnectionManagerServiceCallback inner class
     */
    @Test
    public void test_connectionManagerServiceCallback_stopProjectionRequest() throws Exception {
        Object projectionCallback = innerClassCreation_connectionManagerServiceCallback(
                DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE);
        Method mMethod = projectionCallback.getClass().getDeclaredMethod("onFinish", int.class);
        when(mConnectionPolicyManager.isStopProjectionRequest(
                DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE)).thenReturn(true);
        DeviceData deviceData = mock(DeviceData.class);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(mDeviceId)).thenReturn(deviceData);
        when(mConnectionPolicyManager.isUserClickedProjectionEnabled()).thenReturn(true);
        mMethod.invoke(projectionCallback, 0);
    }

    /**
     * @brief Test case to check ConnectionManagerServiceCallback inner class
     */
    @Test
    public void test_connectionManagerServiceCallback_stopProjectionRequestFalse() throws Exception {
        Object projectionCallback = innerClassCreation_connectionManagerServiceCallback(
                DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE);
        Method mMethod = projectionCallback.getClass().getDeclaredMethod("onFinish", int.class);
        when(mConnectionPolicyManager.isStopProjectionRequest(
                DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE)).thenReturn(true);
        DeviceData deviceData = mock(DeviceData.class);
        IConnectionServiceManagerCallbacks mConnectionManagerCallbacks =
                mock(IConnectionServiceManagerCallbacks.class);
        setPrivateField("mConnectionManagerCallbacks", mConnectionManagerCallbacks);
        when(mConnectionManagerCallbacks.getDeviceDataFromDevId(mDeviceId)).thenReturn(deviceData);
        when(mConnectionPolicyManager.isUserClickedProjectionEnabled()).thenReturn(false);
        mMethod.invoke(projectionCallback, 0);
    }


    /**
     * @param action
     * @brief inner class creation for ConnectionManagerServiceCallback
     */
    private Object innerClassCreation_connectionManagerServiceCallback(int action) throws Exception {

        Class<?> innerClass = Class.forName(
                "com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager$ConnectionManagerServiceCallback");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(ConnectionManager.class, int.class, int.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mConnectionManager, mDeviceId, action);
    }

}
