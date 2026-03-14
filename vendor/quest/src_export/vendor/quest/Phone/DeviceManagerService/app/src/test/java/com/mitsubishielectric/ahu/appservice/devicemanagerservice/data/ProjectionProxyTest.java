/**
 * @file ProjectionProxyTest.java
 * @brief This file is for JUNIT testcases of ProjectionProxy
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jaison Peter
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DmConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.HeadUnitTopActivityListener;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IConnectionServiceManagerCallbacks;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IStartOobPairingCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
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
import org.robolectric.shadows.ShadowResolveInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/*
 *@brief   This class is for JUNIT testcases of  ProjectionProxy.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*,org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({ProjectionProxy.class, UserClickProjection.class, HeadUnitTopActivityListener.class, ActivityManager.class, LogUtility.class, BluetoothAdapter.class, GlobalConstants.class, BidiFormatter.class,  ProjectionProxy.class, DeviceData.class, DeviceUtility.class})
public class ProjectionProxyTest {

    /**
     * Variable to store the object of IActivityManager.
     */
    @Mock
    private IActivityManager mIActivityManager;

    /**
     * Variable to store the object of LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;

    /*
     * Instance of  DeviceDataMap
     */
    @Mock
    DeviceDataMap mPairedDeviceListMap;

    /*
     * Instance of  application context
     */
    @Mock
    Context mContext;

    /*
     * Instance of  EventProducer
     */
    @Mock
    EventProducer mEventProducer;

    /*
     * Instance of  BluetoothDevice
     */
//    @Mock
    BluetoothDevice mBluetoothDevice;

    /*
     * Instance of  UserClickProjection
     */
    UserClickProjection mUserClickProjection;

    /*
     * Instance of  ConnectionManager
     */
    @Mock
    ConnectionManager mConnectionManager;

    /*
     * Instance of  DmConnectionManager
     */
    @Mock
    DmConnectionManager mDmConnectionManager;

    /*
     * Instance of  HeadUnitTopActivityListener
     */
    @Mock
    HeadUnitTopActivityListener mHeadUnitTopActivityListener;


    /*
     * Instance of  IConnectionServiceManagerCallbacks
     */
    @Mock
    IConnectionServiceManagerCallbacks mConnectionServiceManagerCallbacks;
    //Field mUserRequestedProjection of type UserClickProjection - was not mocked since Mockito
    // doesn't mock a Final class when 'mock-maker-inline' option is not set

    /**
     * Variable to store the object of Context.
     */
    private ProjectionProxy mProjectionProxy;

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
     * Connection Manager Id for testing
     */
    private int mConnectionManagerId = 9;


    /**
     * Mock instance of {@link DeviceInformation}
     */
    private DeviceInformation mDeviceInformation;

    /**
     * Instance of {@link IStartOobPairingCallback}
     */
    private IStartOobPairingCallback mIStartOobPairingCallback;

    /**
     * @brief This method will run to initialise the member variables before running test
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ActivityManager.class);
        PowerMockito.mockStatic(DeviceUtility.class);
        PowerMockito.mockStatic(UserClickProjection.class);
        PowerMockito.mockStatic(HeadUnitTopActivityListener.class);
        MockitoAnnotations.openMocks(this);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.when(HeadUnitTopActivityListener.getsInstance()).thenReturn(mHeadUnitTopActivityListener);
        mProjectionProxy = new ProjectionProxy(mContext, mEventProducer, mPairedDeviceListMap, mConnectionServiceManagerCallbacks);
        Whitebox.setInternalState(mProjectionProxy,
                "mHeadUnitTopActivityListener", mHeadUnitTopActivityListener);
        PowerMockito.when(ActivityManager.getService())
                .thenReturn(mIActivityManager);
        mDeviceData =  new DeviceData(mDeviceName, mDeviceAddress, null);
//        mDeviceData = spy (new DeviceData(mDeviceName, mDeviceAddress, null));
//        setPariedDeviceDetails(mDeviceData);
        mDeviceInformation = mock(DeviceInformation.class);
//        mDeviceData.setDeviceName(mDeviceName);
//        mDeviceData.setDeviceId(mDeviceAddress);
        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        mDeviceData.setBluetoothAddress("Address");
        mDeviceData.setProfileEnableStatus(0, true);
        List<Integer> profileList = new ArrayList<>();
        profileList.add(0);
        profileList.add(4);
        profileList.add(7);
        profileList.add(5);
        when(mDeviceInformation.getId()).thenReturn(mConnectionManagerId);
        when(mDeviceInformation.getName()).thenReturn(mDeviceName);

        mDeviceData.setSupportingProfiles(profileList);
        PowerMockito.suppress(methodsDeclaredIn(DeviceData.class));
        suppress(constructor(DmConnectionManager.class));
        // mDeviceInformation = mock(DeviceInformation.class);
//        mBtProfileQueueHandler = mock(BtProfileQueueHandler.class);
//        mDeviceManagerCallbacks = mock(IDeviceManagerCallbacks.class);
//        mDeviceManagerCallbacks = mock(IDeviceManagerCallbacks.class);
    }

    /**
     * @brief Method to set value to private fields in {@link ProjectionProxy}
     * @param fieldName: Name of the field
     * @param value: Value for the field
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mProjectionProxy.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mProjectionProxy, value);

    }

    private void setPariedDeviceDetails(DeviceData deviceData){
        HashMap<Integer, Integer> mProfileMap = new HashMap<>();
        ConcurrentHashMap<Integer, Boolean> mProfileConnectingTextStatusMap = new ConcurrentHashMap<>();
        HashMap<Integer, Boolean> mProfileEnableStatus = new HashMap<>();

        mProfileMap.put(DeviceConstants.PROFILE_HFP, BluetoothProfile.STATE_DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_PBAP, BluetoothProfile.STATE_DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_MAP, BluetoothProfile.STATE_DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_A2DP, BluetoothProfile.STATE_DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_AVRCP, BluetoothProfile.STATE_DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_ANDROID_AUTO, DeviceConstants.ConnectionState.DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.ConnectionState.DISCONNECTED);
        mProfileMap.put(DeviceConstants.PROFILE_CAR_LIFE, DeviceConstants.ConnectionState.DISCONNECTED);


        mProfileEnableStatus.put(DeviceConstants.PROFILE_HFP, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_PBAP, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_MAP, false);

        mProfileEnableStatus.put(DeviceConstants.PROFILE_A2DP, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_AVRCP, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_ANDROID_AUTO, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_CAR_PLAY, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_CAR_LIFE, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_IPOD, false);
        mProfileEnableStatus.put(DeviceConstants.PROFILE_MTP, false);

        mProfileConnectingTextStatusMap.put(DeviceConstants.PROFILE_HFP, false);
        mProfileConnectingTextStatusMap.put(DeviceConstants.PROFILE_A2DP, false);
        mProfileConnectingTextStatusMap.put(DeviceConstants.PROFILE_ANDROID_AUTO, false);
        mProfileConnectingTextStatusMap.put(DeviceConstants.PROFILE_CAR_PLAY, false);

    }

    /*
     *@brief Test case for Initialize
     */
    @Test
    public void test_initialize() throws Exception {
        mProjectionProxy.initialize(mConnectionManager);
    }

    /*
     *@brief Test case for CheckForNewDevicesFromCms
     */
    @Test
    public void test_checkForNewDevicesFromCms() throws Exception {
        when(mPairedDeviceListMap.getDeviceDataFromConnMgrDevId(anyInt())).thenReturn(mDeviceData);
        List<DeviceInformation> activeProjectionList = new ArrayList<>();
        activeProjectionList.add(mDeviceInformation);
        setPrivateField("mConnectionManager",mConnectionManager);
        mProjectionProxy.checkForNewDevicesFromCms(activeProjectionList);
    }

    /*
     *@brief Test case for ContainsWiredCapability
     */
    @Test
    public void test_containsWiredCapability() throws Exception {
        boolean result =
                mProjectionProxy.containsWiredCapability(new HashSet<String>(Arrays.asList("String"
                )));
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for ContainsWirelessCapability
     */
    @Test
    public void test_containsWirelessCapability() throws Exception {
        boolean result =
                mProjectionProxy.containsWirelessCapability(new HashSet<String>(Arrays.asList(
                        "String")));
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for getActiveProjectionProfile
     */
    @Test
    public void test_cetActiveProjectionProfile() throws Exception {
        setPrivateField("mConnectionManager",mConnectionManager);
        int result = mProjectionProxy.getActiveProjectionProfile();
        Assert.assertNotNull(result);
    }

    /*
     *@brief Test case for getEnabledProjectionProfileFromDevice
     */
    @Test
    public void test_getEnabledProjectionProfileFromDevice() throws Exception {
        when(mPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(null,
                null, Arrays.<String>asList("String")));

        int result = mProjectionProxy.getEnabledProjectionProfileFromDevice("deviceId");
        Assert.assertEquals(-1, result);
    }

    /*
     *@brief Test case for GetProjectionConnectedDeviceList
     */
    @Test
    public void test_getProjectionConnectedDeviceList() throws Exception {
        when(mPairedDeviceListMap.values()).thenReturn(Arrays.<DeviceData>asList(new DeviceData(null, null, Arrays.<String>asList("String"))));
//        when(mConnectionManager.getAaConnectedDeviceList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));
//        when(mConnectionManager.getCpConnectedDeviceList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));
//        when(mConnectionManager.getClConnectedDeviceList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));
        setPrivateField("mConnectionManager", mConnectionManager);
        List<DeviceData> result = mProjectionProxy.getProjectionConnectedDeviceList(1);
//        Assert.assertEquals(Arrays.<DeviceData>asList(mock(DeviceData.class)), result);

        mProjectionProxy.getProjectionConnectedDeviceList(4);
        mProjectionProxy.getProjectionConnectedDeviceList(5);
        mProjectionProxy.getProjectionConnectedDeviceList(6);
    }

    /*
     *@brief Test case for GetProjectionOperationstop
     */
    @Test
    public void test_getProjectionStopOperation() throws Exception {
//        when(mConnectionManager.getDeviceInfo(anyInt())).thenReturn(new DeviceInformation());
        when(mConnectionManager.getProfileConnectionStatus(anyInt())).thenReturn(0);

        int result = mProjectionProxy.getProjectionStopOperation(new DeviceData("deviceName",
                "deviceId", Arrays.<String>asList("String")));
        Assert.assertEquals(-1, result);
    }

    /*
     *@brief Test case for GetProjectionOperation
     */
    @Test
    public void test_getProjectionOperation() throws Exception {
//        when(mConnectionManager.getDeviceInfo(anyInt())).thenReturn(new DeviceInformation());
        when(mConnectionManager.getProfileConnectionStatus(anyInt())).thenReturn(0);

        int result = mProjectionProxy.getProjectionOperation(0, 0);
        Assert.assertEquals(-1, result);
    }

    /*
     *@brief Test case for GetProjectionProfileType
     */
    @Test
    public void test_getProjectionProfileType() throws Exception {
        int result = mProjectionProxy.getProjectionProfileType(0);
        Assert.assertEquals(-1, result);

        int result1 = mProjectionProxy.getProjectionProfileType(5);
        Assert.assertEquals(5, result1);

        int result2= mProjectionProxy.getProjectionProfileType(6);
        Assert.assertEquals(6, result2);
    }

    /*
     *@brief Test case for DmmShowStatus
     */
    @Test
    public void test_getDmmShowStatus() throws Exception {
//        when(mProjectionProxy.getDmmShowStatus()).thenReturn(true);
        boolean result = mProjectionProxy.getDmmShowStatus();
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for AnyProjectionActive
     */
    @Test
    public void test_isAnyProjectionActive() throws Exception {


        boolean result = mProjectionProxy.isAnyProjectionActive();

        Assert.assertEquals(false, result);

    }

    /*
     *@brief Test case for ProjectionActivetrue
     */
    @Test
    public void test_isAnyProjectionActive_true() throws Exception {
        HashMap<String, Object> objectHashMap = new HashMap<String, Object>();
        objectHashMap.put(DeviceServiceConstants.COLUMN_PROFILE, DeviceConstants.PROFILE_CAR_LIFE);
        objectHashMap.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE, DeviceConstants.ConnectionState.CONNECTED);

        boolean result = mProjectionProxy.isAnyProjectionActive(objectHashMap);
        Assert.assertEquals(true, result);
    }

    /*
     *@brief Test case for ProjectionActive
     */
    @Test
    public void test_isProjectionActive() throws Exception {
        when(mConnectionManager.isProjectionActive(anyString())).thenReturn(true);

        boolean result = mProjectionProxy.isProjectionActive("deviceId");
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for ProjectionEnabled
     */
    @Test
    public void test_isProjectionEnabled() throws Exception {
        DeviceData deviceData = mock(DeviceData.class);
        HashMap<Integer, Boolean> profileEnableStatus = new HashMap<>();
        profileEnableStatus.put(DeviceConstants.PROFILE_CAR_LIFE, true);
        profileEnableStatus.put(DeviceConstants.PROFILE_ANDROID_AUTO, false);
        profileEnableStatus.put(DeviceConstants.PROFILE_CAR_PLAY, false);
        when(deviceData.getProfileEnableStatus()).thenReturn(profileEnableStatus);
        boolean result = mProjectionProxy.isProjectionEnabled(deviceData);
        Assert.assertEquals(true, result);
    }


    /*
     *@brief Test case for ProjectionEnabled
     */
    @Test
    public void test_isProjectionEnabled_devicedataNull() throws Exception {
        boolean result = mProjectionProxy.isProjectionEnabled(null);
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for ProjectionProfile
     */
    @Test
    public void test_isProjectionProfile() throws Exception {
        boolean result = mProjectionProxy.isProjectionProfile(0);
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for ProjectionRequestOngoing
     */
    @Test
    public void test_isProjectionRequestOngoing() throws Exception {
        when(mConnectionManager.isProjectionRequestOngoing(anyInt())).thenReturn(true);

        boolean result = mProjectionProxy.isProjectionRequestOngoing(0);
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for isProjectionRequestOngoingForDevice
     */
    @Test
    public void test_isProjectionRequestOngoingForDevice() throws Exception {
        when(mPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(null,
                null, Arrays.<String>asList("String")));

        boolean result = mProjectionProxy.isProjectionRequestOngoingForDevice("deviceId");
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for isProjectionScreenOnTop
     */
    @Test
    public void test_isProjectionScreenOnTop() throws Exception {
        when(mHeadUnitTopActivityListener.isProjectionScreenShowing()).thenReturn(true);

        boolean result = mProjectionProxy.isProjectionScreenOnTop();
        Assert.assertEquals(true, result);
    }

    /*
     *@brief Test case for isProjectionScreenShowing
     */
    @Test
    public void test_isProjectionScreenShowing() throws Exception {
        when(mHeadUnitTopActivityListener.isProjectionScreenShowing()).thenReturn(true);
        when(mProjectionProxy.isProjectionScreenShowing()).thenReturn(true);

        boolean result = mProjectionProxy.isProjectionScreenShowing();
        Assert.assertEquals(true, result);
    }

    /*
     *@brief Test case for IsStopProjectionRequired
     */
    @Test
    public void test_isStopProjectionRequired() throws Exception {
        List<DeviceInformation> activeProjectionList = new ArrayList<>();
        activeProjectionList.add(mDeviceInformation);
        when(mPairedDeviceListMap.getDeviceDataFromConnMgrDevId(anyInt())).thenReturn(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String")));
        when(mConnectionManager.getActiveProjectionList()).thenReturn(activeProjectionList);
        setPrivateField("mConnectionManager",mConnectionManager);
        boolean result = mProjectionProxy.isStopProjectionRequired();
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for IsUsbProjectionSupported
     */
    @Test
    public void test_isUsbProjectionSupported() throws Exception {
        when(mPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(null,
                null, Arrays.<String>asList("String")));
        //when(mConnectionManager.getDeviceInfo(anyInt())).thenReturn(new DeviceInformation());

        boolean result = mProjectionProxy.isUsbProjectionSupported("deviceId");
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for IsWifiAndroidAutoSupported
     */
    @Test
    public void test_isUserClickedProjectionEnabled() throws Exception {
        mProjectionProxy.setUserRequestedProjection(mock(UserClickProjection.class));
//        when(mProjectionProxy.isUserClickedProjectionEnabled()).thenReturn(true);
        boolean result = mProjectionProxy.isUserClickedProjectionEnabled();
        Assert.assertEquals(true, result);
    }

    /*
     *@brief Test case for IsWifiAndroidAutoSupported
     */
    @Test
    public void test_isWifiAndroidAutoSupported() throws Exception {
        boolean result = mProjectionProxy.isWifiAndroidAutoSupported(new DeviceData(null, null,
                Arrays.<String>asList("String")));
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for SetConnectionStateAndNotify
     */
    @Test
    public void test_removeAndUpdateWirelessCapability() throws Exception {
        when(mPairedDeviceListMap.put(anyString(), any())).thenReturn(new DeviceData("deviceName"
                , "deviceId", Arrays.<String>asList("String")));
        when(mPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(
                "deviceName", "deviceId", Arrays.<String>asList("String")));

        mProjectionProxy.removeAndUpdateWirelessCapability("deviceId");
    }

    /*
     *@brief Test case for SetConnectionStateAndNotify
     */
    @Test
    public void test_setConnectionStateAndNotify() throws Exception {
//        when(mPairedDeviceListMap.put(anyString(), any())).thenReturn(new DeviceData("deviceName"
//                , "deviceId", Arrays.<String>asList("String")));

        mProjectionProxy.setConnectionStateAndNotify(0,  mock(DeviceData.class), 0, mDeviceAddress);
    }

    /*
     *@brief Test case for ShowOrHideProjectionScreen
     */
    @Test
    public void test_showOrHideProjectionScreen() throws Exception {
        mProjectionProxy.showOrHideProjectionScreen(true);
    }

    /*
     *@brief Test case for ShowProjection
     */
    @Test
    public void test_showProjection() throws Exception {
        mProjectionProxy.showProjection(0);
    }

    /*
     *@brief Test case for ShowMirrorHmi
     */
    @Test
    public void test_showMirrorHmi() throws Exception {
        mProjectionProxy.showMirrorHmi();
    }

    /*
     *@brief Test case for UpdateActiveProjectionCapabilities
     */
    @Test
    public void test_updateActiveProjectionCapabilities() throws Exception {
        when(mPairedDeviceListMap.put(anyString(), any())).thenReturn(new DeviceData("deviceName"
                , "deviceId", Arrays.<String>asList("String")));

        mProjectionProxy.updateActiveProjectionCapabilities(new DeviceData("deviceName", "deviceId"
                        , Arrays.<String>asList("String")), new HashSet<String>(Arrays.asList("String")),
                0);
    }

    /*
     *@brief Test case for GetCapabilitiesString
     */
    @Test
    public void test_getCapabilitiesString() throws Exception {
        String result = mProjectionProxy.getCapabilitiesString(new HashSet<String>(Arrays.asList(
                "String")));
    }

    /*
     *@brief Test case for UpdateProjectionCapabilities
     */
    @Test
    public void test_updateProjectionCapabilities() throws Exception {
        when(mPairedDeviceListMap.put(anyString(), any())).thenReturn(new DeviceData("deviceName"
                , "deviceId", Arrays.<String>asList("String")));

        mProjectionProxy.updateProjectionCapabilities(mock(DeviceData.class), new HashSet<String>(Arrays.asList("String")), 0);

    }

    /*
     *@brief Test case for UpdateProjectionCapabilities
     */
    @Test
    public void test_updateProjectionCapabilities_devicedataNull() throws Exception {
        when(mPairedDeviceListMap.put(anyString(), any())).thenReturn(new DeviceData("deviceName"
                , "deviceId", Arrays.<String>asList("String")));

        mProjectionProxy.updateProjectionCapabilities(null, new HashSet<String>(Arrays.asList("String")), 0);
    }

    /*
     *@brief Test case for CreateExplicitIntentForDmm
     */
    @Test
    public void test_createExplicitIntentForDmm() throws Exception {
        setPrivateField("mContext", mContext);
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        mProjectionProxy.createExplicitIntentForDmm();
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = ShadowResolveInfo.newResolveInfo("com.m ", "com.m ", "com.m ");
        resolveInfoList.add(resolveInfo);
        when(packageManager.queryBroadcastReceivers(any(), anyInt())).thenReturn(resolveInfoList);
        mProjectionProxy.createExplicitIntentForDmm();
    }

    /*
     *@brief Test case for OnSwitchProjectionPopupClick
     */
    @Test
    public void test_onSwitchProjectionPopupClick() throws Exception {
        when(mPairedDeviceListMap.getDeviceDataFromConnMgrDevId(anyInt())).thenReturn(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String")));
        when(mConnectionManager.projectionRequestAfterCheckActiveCallStatus(anyInt(), anyInt(),
                anyBoolean())).thenReturn(true);
        // when(mConnectionManager.getActiveProjectionList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));
        when(mConnectionServiceManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String")));
        when(mConnectionServiceManagerCallbacks.isSystemSleepOrStandby()).thenReturn(true);

        mProjectionProxy.onSwitchProjectionPopupClick(0, 0, 0);
    }

    /*
     *@brief Test case for OnProjectionSwitchPopupYesPressed
     */
    @Test
    public void test_onProjectionSwitchPopupYesPressed() throws Exception {
        when(mPairedDeviceListMap.getDeviceDataFromConnMgrDevId(anyInt())).thenReturn(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String")));
        when(mConnectionManager.projectionRequestAfterCheckActiveCallStatus(anyInt(), anyInt(),
                anyBoolean())).thenReturn(true);
        //when(mConnectionManager.getActiveProjectionList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));
        when(mConnectionServiceManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String")));
        when(mConnectionServiceManagerCallbacks.isSystemSleepOrStandby()).thenReturn(true);

        mProjectionProxy.onProjectionSwitchPopupYesPressed(0, 0);
    }

    /*
     *@brief Test case for StopActiveProjection
     */
    @Test
    public void test_stopActiveProjection() throws Exception {
        // when(mConnectionManager.getActiveProjectionList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));
        when(mConnectionServiceManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String")));
        when(mConnectionServiceManagerCallbacks.isSystemSleepOrStandby()).thenReturn(true);
        setPrivateField("mConnectionManager",mConnectionManager);
        mProjectionProxy.stopActiveProjection();
    }

    /*
     *@brief Test case for StopProjection
     */
    @Test
    public void test_stopProjection() throws Exception {
        when(mConnectionServiceManagerCallbacks.isSystemSleepOrStandby()).thenReturn(true);

        mProjectionProxy.stopProjection(new DeviceData("deviceName", "deviceId",
                Arrays.<String>asList("String")), 0);
    }

    /*
     *@brief Test case for AddStartAndroidAutoToQueue
     */
    @Test
    public void test_addStartAndroidAutoToQueue() throws Exception {
        mProjectionProxy.addStartAndroidAutoToQueue("deviceId");
    }

    /*
     *@brief Test case for AddStartCarPlayToQueue
     */
    @Test
    public void test_addStartCarPlayToQueue() throws Exception {
        when(mConnectionServiceManagerCallbacks.getDeviceData(anyString())).thenReturn(new DeviceData(null, null, Arrays.<String>asList("String")));
        when(mConnectionServiceManagerCallbacks.isSystemSleepOrStandby()).thenReturn(true);

        mProjectionProxy.addStartCarPlayToQueue("deviceId");
    }

    /*
     *@brief Test case for NotifyProjectionScreenShowing
     */
    @Test
    public void test_notifyProjectionScreenShowing() throws Exception {
        mProjectionProxy.notifyProjectionScreenShowing(true);
    }

    /*
     *@brief Test case for AndroidAutoDevice
     */
    @Test
    public void test_isAndroidAutoDevice() throws Exception {
        boolean result = mProjectionProxy.isAndroidAutoDevice(mDeviceData, 0);
        Assert.assertEquals(false, result);
    }


    /*
     *@brief Test case for SetProjectionActiveState
     */
    @Test
    public void test_setProjectionActiveState() throws Exception {
        mProjectionProxy.setProjectionActiveState(mDeviceData);
    }

    /*
     *@brief Test case for CheckForDeviceMerge
     */
    @Test
    public void test_checkForDeviceMerge() throws Exception {
        when(mPairedDeviceListMap.values()).thenReturn(Arrays.<DeviceData>asList(new DeviceData(
                "deviceName", "deviceId", Arrays.<String>asList("String"))));

        DeviceData result = mProjectionProxy.checkForDeviceMerge(new DeviceData("deviceName",
                "deviceId", Arrays.<String>asList("String")));
//        Assert.assertEquals(new DeviceData("deviceName", "deviceId", Arrays.<String>asList(
//                "String")), result);
    }

    /*
     *@brief Test case for CheckAndStopActiveProjection
     */
   /* @Test
    public void test_checkAndStopActiveProjection() throws Exception {
        when(mConnectionManager.getSupportedWifiMode()).thenReturn(0);
        when(mConnectionManager.getActiveProjectionDeviceId()).thenReturn(
                "getActiveProjectionDeviceIdResponse");
        when(mConnectionServiceManagerCallbacks.getDeviceDataFromDevId(anyInt())).thenReturn(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String")));
        when(mConnectionServiceManagerCallbacks.isSystemSleepOrStandby()).thenReturn(true);
        when( mConnectionManager.getActiveProjectionDeviceId()).thenReturn("DeviceId");
        setPrivateField("mConnectionManager",mConnectionManager);
        mProjectionProxy.checkAndStopActiveProjection(mBluetoothDevice);
    }*/

    /*
     *@brief Test case for CheckAndCloseCarlifeScreen
     */
    @Test
    public void test_checkAndCloseCarlifeScreen() throws Exception {
        //when(mConnectionManager.getActiveProjectionList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));
        when(mHeadUnitTopActivityListener.isProjectionScreenShowing()).thenReturn(true);
        List<DeviceInformation> activeProjectionList = new ArrayList<>();
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        activeProjectionList.add(deviceInformation);
        String cap = DeviceConstants.Capability.CARLIFE;
        Set<String> setCap = new HashSet<>();
        setCap.add(cap);
        when(deviceInformation.getActiveCapabilities()).thenReturn(setCap);


        when(mConnectionManager.getActiveProjectionList()).thenReturn(activeProjectionList);
        setPrivateField("mConnectionManager", mConnectionManager);
        mProjectionProxy.checkAndCloseCarlifeScreen();
    }

    /*
     *@brief Test case for IsCarlifeActive
     */
    @Test
    public void test_isCarlifeActive() throws Exception {
        Field field = mProjectionProxy.getClass().getDeclaredField("mConnectionManager");
        field.setAccessible(true);
        field.set(mProjectionProxy,mConnectionManager);
        boolean result = mProjectionProxy.isCarlifeActive();
        Assert.assertEquals(false, result);
    }

    /*
     *@brief Test case for IsWirelessCpWifeModeSupportedDeviceActive
     */
    @Test
    public void test_isWirelessCpWifeModeSupportedDeviceActive() throws Exception {
        // when(mConnectionManager.getActiveProjectionList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));
        when(mConnectionManager.getSupportedWifiMode()).thenReturn(0);

        boolean result = mProjectionProxy.isWirelessCpWifeModeSupportedDeviceActive();
        Assert.assertEquals(false, result);

        setPrivateField("mConnectionManager", mConnectionManager);
        List<DeviceInformation> activeProjectionList = new ArrayList<>();
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        activeProjectionList.add(deviceInformation);
        String cap = DeviceConstants.Capability.WIFI_CARPLAY;
        Set<String> setCap = new HashSet<>();
        setCap.add(cap);
        when(deviceInformation.getActiveCapabilities()).thenReturn(setCap);


        when(mConnectionManager.getActiveProjectionList()).thenReturn(activeProjectionList);
        when(mConnectionManager.getSupportedWifiMode()).thenReturn(8);
        mProjectionProxy.isWirelessCpWifeModeSupportedDeviceActive();
    }

    /*
     *@brief Test case for GetCarlifeActiveDevice
     */
    @Test
    public void test_getCarlifeActiveDevice() throws Exception {
        when(mPairedDeviceListMap.values()).thenReturn(Arrays.<DeviceData>asList(new DeviceData(
                "deviceName", "deviceId", Arrays.<String>asList("String"))));
//        when(mConnectionManager.getAaConnectedDeviceList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));
//        when(mConnectionManager.getCpConnectedDeviceList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));
//        when(mConnectionManager.getClConnectedDeviceList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));

        String result = mProjectionProxy.getCarlifeActiveDevice();
    }


    /*
     *@brief Test case for CheckAndNotifyFavoriteChangeStatusToDmm
     */
    @Test
    public void test_checkAndNotifyFavoriteChangeStatusToDmm() throws Exception {
//        when(mConnectionManager.getActiveProjectionList()).thenReturn(Arrays.<DeviceInformation>asList(new DeviceInformation()));

        mProjectionProxy.checkAndNotifyFavoriteChangeStatusToDmm();
        mDmConnectionManager.notifyChangeFavorite();
    }

    /*
     *@brief Test case for AddProjectionToQueue
     */
    @Test
    public void test_addProjectionToQueue() throws Exception {
        when(mConnectionServiceManagerCallbacks.isSystemSleepOrStandby()).thenReturn(true);

        mProjectionProxy.addProjectionToQueue(new DeviceData("deviceName", "deviceId",
                        Arrays.<String>asList("String")), 0, 0, "projectionRequestType", true,
                "lastActiveCapability");

    }

    /*
     *@brief Test case for CheckPendingUserProjectionRequests
     */
    @Test
    public void test_checkPendingUserProjectionRequests() throws Exception {
        UserClickProjection mUserClickProjection = mock(UserClickProjection.class);
        when(mConnectionServiceManagerCallbacks.isSystemSleepOrStandby()).thenReturn(true);
        setPrivateField("mUserRequestedProjection",mUserClickProjection);
        mProjectionProxy.checkPendingUserProjectionRequests();
    }


    /*
     *@brief Test case for getLastActiveProjectionCapability
     */
    @Test
    public void test_getLastActiveProjectionCapability() throws Exception {
        mProjectionProxy.getLastActiveProjectionCapability(2);
        mProjectionProxy.checkAndBringClScreenToFront("deviceid",true);

        mDeviceInformation=mConnectionManager.getDeviceInfo(mConnectionManagerId);
//        mProjectionProxy.handleProjectionDisconnection(mDeviceData);

    }

    /*
     *@brief Test case for handleProjectionDisconnection
     */
    @Test
    public void test_handleProjectionDisconnection() throws Exception {
        mProjectionProxy.handleProjectionDisconnection(mDeviceData, "99");


        setPrivateField("mConnectionManager",mConnectionManager);

        int deviceId = 1;
        Set<String> setCap = new HashSet<>();
        setCap.add(DeviceServiceConstants.Capability.CARPLAY);
        DeviceInformation deviceInfo = mock(DeviceInformation.class);

        when(deviceInfo.getCapabilities()).thenReturn(setCap);
        when(mConnectionManager.getDeviceInfo(anyInt())).thenReturn(deviceInfo);

        mProjectionProxy.handleProjectionDisconnection(mDeviceData, DeviceServiceConstants.Capability.ANDROID_AUTO);
//        mProjectionProxy.handleProjectionDisconnection(mDeviceData, "99");

    }

    /**
     *@brief test for notifyBtSupportToDmm
     * */
    @Test
    public void test_notifyBtSupportToDmm() throws NoSuchFieldException, IllegalAccessException {
        mProjectionProxy.notifyBtSupportToDmm(mDeviceAddress);
        when(mPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(mDeviceName, mDeviceAddress, Arrays.<String>asList("String")));
        setPrivateField("mDmConnectionManager", mDmConnectionManager);
        mProjectionProxy.notifyBtSupportToDmm(mDeviceAddress);

    }


    /*
     *@brief Test case for isProjectionStoppedByDm
     */
    @Test
    public void test_isProjectionStoppedByDm() throws Exception {

        Method method = mProjectionProxy.getClass().getDeclaredMethod
                ("isProjectionStoppedByDm", String.class);
        method.setAccessible(true);
        method.invoke(mProjectionProxy,"deviceid");

    }

    /*
     *@brief Test case for updateProjectionConnectionStatusFromDeviceInfo
     */
    @Test
    public void test_updateProjectionConnectionStatusFromDeviceInfo() throws Exception {

        mProjectionProxy.updateProjectionConnectionStatusFromDeviceInfo(mock(DeviceData.class),mDeviceInformation);
    }

    /*
     *@brief Test case for requestProjectionByUser
     */
    @Test
    public void test_requestProjectionByUser() throws Exception {

        Method method = mProjectionProxy.getClass().getDeclaredMethod
                ("requestProjectionByUser");
        method.setAccessible(true);
        method.invoke(mProjectionProxy);

    }

    /*
     *@brief Test case for notifyCarLifeConnectingScreenShowing
     */
    @Test
    public void test_notifyCarLifeConnectingScreenShowing() throws Exception {

        mProjectionProxy.notifyCarLifeConnectingScreenShowing(true);
    }

    /*
     *@brief Test case for getUserRequestedProjectionProfile
     */
    @Test
    public void test_getUserRequestedProjectionProfile() throws Exception {
        int result = mProjectionProxy.getUserRequestedProjectionProfile();
        Assert.assertEquals(-1, result);
    }

    /*
     *@brief Test case for sendSwitchIntentToDmm
     */
    @Test
    public void test_sendSwitchIntentToDmm() throws Exception {
        mProjectionProxy.sendSwitchIntentToDmm("intentAction");
    }

    /*
     *@brief Test case for checkAndSetLastActiveProjectionDevice
     */
    @Test
    public void test_checkAndSetLastActiveProjectionDevice() throws Exception {
        when(mConnectionServiceManagerCallbacks.getDeviceData("DeviceId"))
                .thenReturn(mDeviceData);
        mProjectionProxy.checkAndSetLastActiveProjectionDevice("DeviceId");
    }

    /*
     *@brief Test case for updateLastActiveProjectionCapability
     */
    @Test
    public void test_updateLastActiveProjectionCapability() throws Exception {
        Field field = mProjectionProxy.getClass().getDeclaredField("mConnectionManager");
        field.setAccessible(true);
        field.set(mProjectionProxy,mConnectionManager);
        when(mConnectionManager.getActiveCapability(212))
                .thenReturn("lastActiveCapability");
        mProjectionProxy.updateLastActiveProjectionCapability(212,
                "activeCapability");
    }

    /*
     *@brief Test case for notifyPackageNameOnTopActivityChange
     */
    @Test
    public void test_notifyPackageNameOnTopActivityChange() throws Exception {
        mProjectionProxy.notifyPackageNameOnTopActivityChange("PackageName");
    }

    /*
     *@brief Test case for setUserRequestedProjection
     */
    @Test
    public void test_setUserRequestedProjection() throws Exception {
        mProjectionProxy.setUserRequestedProjection(mUserClickProjection);
    }


    /*
     *@brief Test case for isOngoingProjectionRequestCarlife
     */
    @Test
    public void test_isOngoingProjectionRequestCarlife() throws Exception {
        setPrivateField("mConnectionManager",mConnectionManager);
        Boolean result = mProjectionProxy.isOngoingProjectionRequestCarlife();
        Assert.assertEquals(false,result);
    }

    /*
     *@brief Test case for isActiveProjectionCarlife
     */
    @Test
    public void test_isActiveProjectionCarlife() throws Exception {
        setPrivateField("mConnectionManager",mConnectionManager);
        when( mConnectionManager.getActiveProjectionProfile())
                .thenReturn(DeviceConstants.PROFILE_CAR_LIFE);
        Boolean result = mProjectionProxy.isActiveProjectionCarlife();
        Assert.assertEquals(true,result);

    }

    /*
     *@brief Test case for isProjectionActiveOrRequestOngoingForAnyDevice
     */
    @Test
    public void test_isProjectionActiveOrRequestOngoingForAnyDevice() throws Exception {
        setPrivateField("mConnectionManager",mConnectionManager);
        Boolean result = mProjectionProxy.isProjectionActiveOrRequestOngoingForAnyDevice();
        Assert.assertEquals(false,result);
    }

    /**
     * @brief Test true case when wired capability is present
     */
    @Test
    public void test_isCurrentlyWiredCapable_true() throws NoSuchFieldException, IllegalAccessException {
        mProjectionProxy.isCurrentlyWiredCapable(1);
        setPrivateField("mConnectionManager", mConnectionManager);
        int deviceId = 1;
        Set<String> setCap = new HashSet<>();
        when(mPairedDeviceListMap.getDeviceData(anyString())).thenReturn(new DeviceData(mDeviceName, mDeviceAddress, Arrays.<String>asList("String")));
        setCap.add(DeviceServiceConstants.Capability.MTP);
        DeviceInformation deviceInfo = mock(DeviceInformation.class);

        when(deviceInfo.getCapabilities()).thenReturn(setCap);
        when(mConnectionManager.getDeviceInfo(deviceId)).thenReturn(deviceInfo);

        Assert.assertTrue(mProjectionProxy.isCurrentlyWiredCapable(deviceId));
        when(deviceInfo.getCapabilities()).thenReturn(null);
        mProjectionProxy.isCurrentlyWiredCapable(deviceId);
    }


    /**
     * @brief Test case for notifyCallStateToDmm
     */
    @Test
    public void test_notifyCallStateToDmm() throws Exception{
        mProjectionProxy.notifyCallStateToDmm(true);
        setPrivateField("mDmConnectionManager",mDmConnectionManager);
        mProjectionProxy.notifyCallStateToDmm(true);
    }

    /**
     * @brief Test false case when wired capability is not present
     */
    @Test
    public void test_isCurrentlyWiredCapable_false() {
//        int deviceId = 1;
//        Set<String> setCap = new ArraySet<>();
//        setCap.add(DeviceServiceConstants.Capability.WIFI_CARPLAY);
//        DeviceInformation deviceInfo = mock(DeviceInformation.class);
//
//        when(deviceInfo.getCapabilities()).thenReturn(setCap);
//        when(mConnectionManager.getDeviceInfo(deviceId)).thenReturn(deviceInfo);

        Assert.assertFalse(mProjectionProxy.isCurrentlyWiredCapable(1));
    }

    /**
     *@brief Test case for startOobPairingCallback
     */
    @Test
    public void test_startOobPairingCallback()  {
        mProjectionProxy.startOobPairingCallback(true,6);
    }

    /**
     *@brief Test case for startOoBPairing
     */
    @Test
    public void test_startOoBPairing() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mConnectionManager", mConnectionManager);
        mProjectionProxy.startOoBPairing(mIStartOobPairingCallback,6 , "7");
    }

    /**
     *@brief Test case for startOoBPairing with null startOobPairing callback
     */
    @Test
    public void test_startOoBPairing_startOobPairingCallbackNull() throws NoSuchFieldException, IllegalAccessException {
        when(DeviceUtility.isType2TempDevice(any())).thenReturn(true);
        DeviceInformation deviceInfo = mock(DeviceInformation.class);
        when(mConnectionManager.getDeviceInfo(anyInt())).thenReturn(deviceInfo);

        setPrivateField("mConnectionManager", mConnectionManager);
        mProjectionProxy.startOoBPairing(null,6,
                "leastUsedDevice");
    }

    /**
     *@brief Test case for isIpodDevice
     */
    @Test
    public void test_isIpodDevice() throws NoSuchFieldException, IllegalAccessException {
        DeviceData deviceData = new DeviceData(mDeviceName, mDeviceAddress, Arrays.<String>asList("String"));
        setPrivateField("mPairedDeviceListMap", mPairedDeviceListMap);

        when(mPairedDeviceListMap.getDeviceDataFromConnMgrDevId(anyInt())).thenReturn(mock(DeviceData.class));
        mProjectionProxy.isIpodDevice(6);
    }

    /**
     *@brief Test case for isIpodDeviceInfo
     */
    @Test
    public void test_isIpodDeviceInfo() {
        mProjectionProxy.isIpodDeviceInfo(mDeviceInformation);
    }

    /*
     * @brief Test case  for getProjectionProfileConnectionStatus .
     */
    @Test
    public void test_getProjectionProfileConnectionStatus() throws Exception {
        HashMap<Integer, Integer> profileMap = mDeviceData.getProfileMap();
//        when(profileMap.get(DeviceConstants.PROFILE_ANDROID_AUTO)).thenReturn(0);

        int result = mProjectionProxy.getProjectionProfileConnectionStatus(new DeviceData("deviceName",
                "deviceId", Arrays.<String>asList("String")));
        Assert.assertEquals(-1, result);
    }

    /*
     *@brief Test case for updateSupportingProfiles
     */
    @Test
    public void test_updateSupportingProfiles() throws Exception {
        mProjectionProxy.updateSupportingProfiles(mDeviceInformation);
    }
}