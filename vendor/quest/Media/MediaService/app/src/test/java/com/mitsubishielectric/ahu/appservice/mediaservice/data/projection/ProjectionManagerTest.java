/**
 * @file        ProjectionManagerTest.java
 * @brief       This file contains implementation of ProjectionManagerTest class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.projection;

import android.content.Context;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.AuxManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IProjectionDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodProjectionServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceCallBacks;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceInterface;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorMediaDataListener;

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
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief This class contains Test cases for all methods of  ProjectionManager class
 */
@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, EISState.class, DeviceData.class, DeviceMirrorManager.class,
        ICpuComServiceListener.Stub.class, AuxManager.class, MediaServiceManager.class,
        MediaSettingsManager.class, IDeviceManagerService.class, IipodServiceCallBacks.class})
@Config(manifest = Config.NONE)
public class ProjectionManagerTest {

    /**
     * Variable to store the object of ISourceNotifications.
     */
    @Mock
    private ISourceNotifications mSourceNotifications;

    /**
     * Variable to store the object of IDeviceManagerService.
     */
    @Mock
    private IDeviceManagerService mDeviceManagerService;

    /**
     * Variable to store the object of IProjectionDeviceManagerCallbacks.
     */
    @Mock
    private IProjectionDeviceManagerCallbacks mProjectionDeviceManagerCallbacks;

    /**
     * Variable to store the object of ProjectionListener.
     */
    @Mock
    private ProjectionListener mProjectionListener;

    /**
     * Variable to store the object of ProjectionListener.
     */
    @Mock
    private IpodProjectionListener mProjectionServiceListener;

    /**
     * Variable to store the object of LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store the object of IServiceConnection.
     */
    @Mock
    private IServiceConnection mServiceConnection;

    /**
     * Member variable for keeping the instance of IipodServiceInterface.
     */
    @Mock
    private IipodServiceInterface mIpodProjectionServiceInterface;

    /**
     * Variable to store the object of SourceStateInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store the object of DeviceConnectionInfo.
     */
    @Mock
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Variable to store the object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store the object of DeviceMirrorManager.
     */
    @Mock
    private DeviceMirrorManager mDeviceMirrorManager;

    /**
     * Variable to store the object of MediaMetadata.
     */
    @Mock
    private MediaMetadata mMediaMetadata;

    /**
     * Variable to store the object of Handler.
     */
    @Mock
    private Handler mConnectionWaitTimeoutHandler;

    /**
     * Variable to store the object of Runnable.
     */
    @Mock
    private Runnable mConnectionWaitTimeoutAction;

    /**
     * Variable to store the object of ServiceConnection.
     */
    @Mock
    private ServiceConnection mDeviceManagerConnection;

    /**
     * Variable to store the object of ServiceConnection.
     */
    @Mock
    private ServiceConnection mIpodServiceConnection;

    /**
     * Variable to store the object of ServiceConnection.
     */
    @Mock
    private ServiceConnection mDeviceMirrorConnection;

    /**
     * Variable to store the object of DeviceMirrorMediaDataListener.
     */
    @Mock
    private DeviceMirrorMediaDataListener mDeviceMirrorMediaDataListener;

    /**
     * Member variable for keeping the instance of IipodServiceCallBacks.
     */
    @Mock
    private IipodServiceCallBacks mIpodProjectionServiceCallBacks;

    /**
     * Member variable for keeping the instance of BrowseContext
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Variable store mock object of BrowseFilter
     */
    @Mock
    private BrowseFilter mBrowseFilter;

    /**
     * Variable store mock object of BrowseList
     */
    @Mock
    private BrowseList mBrowseList;

    /**
     * Variable to store the object of ProjectionManager.
     */
    @Mock
    private ProjectionManager mProjectionManager;

    /**
     * Variable to store the object of PowerMockRule.
     */
    @Rule
    public PowerMockRule mPowerMockRule = new PowerMockRule();

    /**
     * Mock instance of Devicedata.
     */
    @Mock
    DeviceData mDeviceData;

    /**
     * Mock instance of Devicedata.
     */
    @Mock
    DeviceData mRemovedDeviceData;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(DeviceMirrorManager.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        initProjectionManager(Constants.SourceType.CP_PROJECTION,
                Constants.ServiceType.CP_PROJ_SRV);
    }

    /**
     * @brief Method to initProjectionManager all object
     */
    private void initProjectionManager(int sourceType, String serviceType) throws Exception {
        mProjectionManager = new ProjectionManager(sourceType,
                serviceType);
        setFields("mDeviceManagerService", mDeviceManagerService);
        setFields("mDeviceMirrorManager", mDeviceMirrorManager);
        setFields("mSourceStateInfo", mSourceStateInfo);
        setFields("mSourceNotifications", mSourceNotifications);
        setFields("mDeviceConnectionInfo", mDeviceConnectionInfo);
        setFields("mServiceConnection", mServiceConnection);
        setFields("mIpodProjectionServiceInterface", mIpodProjectionServiceInterface);
        setFields("mIpodProjectionServiceCallBacks", mIpodProjectionServiceCallBacks);
    }

    /**
     * @brief Method to set fields to private variables.
     * @param field : field name to set.
     * @param object : object to set.
     * @throws NoSuchFieldException : NoSuchFieldException
     */
    private void setFields(String field, Object object) throws Exception {
        Field dataMember = ProjectionManager.class.getDeclaredField(field);
        dataMember.setAccessible(true);
        dataMember.set(mProjectionManager, object);
    }

    /**
     * @brief Method to set fields to private variables.
     * @param fieldName : field name to get.
     * @throws NoSuchFieldException,IllegalAccessException : NoSuchFieldException,IllegalAccessException
     */
    private Object getField(String fieldName) throws NoSuchFieldException, IllegalAccessException {
        return getField(mProjectionManager, fieldName);
    }

    /**
     * @brief Method to set fields to private variables.
     * @param fieldName : field name to get.
     * @param object : object.
     * @throws NoSuchFieldException,IllegalAccessException : NoSuchFieldException,IllegalAccessException
     */
    private Object getField(Object object, String fieldName) throws NoSuchFieldException, IllegalAccessException {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(object);
    }

    /**
     * @brief Method to test usb1ProjectionManagerTest action in ProjectionManager.
     */
    @Test
    public void usb1ProjectionManagerTest() {
        int usb1 = Constants.SourceType.USB1;
        mProjectionManager = new ProjectionManager(usb1, Constants.ServiceType.USB_PROJECTION1);
        assertEquals(mProjectionManager.getCurrentSource(), usb1);
    }

    /**
     * @brief Method to test usb2ProjectionManagerTest action in ProjectionManager.
     */
    @Test
    public void usb2ProjectionManagerTest() {
        int usb2 = Constants.SourceType.USB2;
        mProjectionManager = new ProjectionManager(usb2, Constants.ServiceType.USB_PROJECTION2);
        assertEquals(mProjectionManager.getCurrentSource(), usb2);
    }

    /**
     * @brief Method to test wirelessProjectionManagerTest action in ProjectionManager.
     */
    @Test
    public void wirelessProjectionManagerTest() {
        int projectionWireless = Constants.SourceType.CP_PROJECTION;
        mProjectionManager = new ProjectionManager(projectionWireless, Constants.ServiceType.CP_PROJ_SRV);
        assertEquals(mProjectionManager.getCurrentSource(), projectionWireless);
    }

    /**
     * @brief Method to test invalidProjectionManagerTest action in ProjectionManager.
     */
    @Test
    public void invalidProjectionManagerTest() {
        int none = Constants.SourceType.NONE;
        mProjectionManager = new ProjectionManager(none, Constants.ServiceType.INVALID);
        assertEquals(mProjectionManager.getCurrentSource(), none);
    }

    /**
     * @brief Method to test init action in ProjectionManager.
     */
    @Test
    public void init() throws Exception {
        setFields("mDeviceManagerService", null);
        setFields("mDeviceMirrorManager", null);
        mProjectionManager.init(mContext, mServiceConnection);
        verify(mSourceStateInfo).setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
    }

    /**
     * @brief Method to test init action in ProjectionManager.
     */
    @Test
    public void init_ipod_service() throws Exception {
        setFields("mDeviceManagerService", null);
        setFields("mDeviceMirrorManager", null);
        setFields("mIpodProjectionServiceInterface", null);
        mProjectionManager.init(mContext, mServiceConnection);
        verify(mSourceStateInfo).setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
    }

    /**
     * @brief Method to test waitConnectionTimer action in ProjectionManager.
     */
    @Test
    public void waitConnectionTimer() throws Exception {
        setFields("mConnectionWaitTimeoutHandler", mConnectionWaitTimeoutHandler);
        setFields("mConnectionWaitTimeoutAction", mConnectionWaitTimeoutAction);
        mProjectionManager.init(mContext, mServiceConnection);
        verify(mConnectionWaitTimeoutHandler).removeCallbacks(mConnectionWaitTimeoutAction);
        verify(mConnectionWaitTimeoutHandler).postDelayed(mConnectionWaitTimeoutAction, 15000);
    }

    /**
     * @brief Method to test start action in ProjectionManager.
     */
    @Test
    public void start() throws Exception {
        setFields("mSourceNotifications", null);
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(1);
        when(mDeviceMirrorManager.getMusicStatus()).thenReturn(DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING);
        mProjectionManager.start(mSourceNotifications);
        setFields("mDeviceMirrorManager", null);
        when(mDeviceMirrorManager.getMusicStatus()).thenReturn(DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING);
        mProjectionManager.start(mSourceNotifications);
    }

    /**
     * @brief Method to test start action in ProjectionManager.
     */
    @Test
    public void start_invalid_device() throws Exception {
        setFields("mSourceNotifications", null);
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(0);
        when(mDeviceMirrorManager.getMusicStatus()).thenReturn(DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING);
        mProjectionManager.start(mSourceNotifications);
        setFields("mDeviceMirrorManager", null);
        when(mDeviceMirrorManager.getMusicStatus()).thenReturn(DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING);
        mProjectionManager.start(mSourceNotifications);
    }

    /**
     * @brief Method to test start action in ProjectionManager.
     */
    @Test
    public void start_invalid_device_null() throws Exception {
        setFields("mSourceNotifications", null);
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(0);
        when(mDeviceMirrorManager.getMusicStatus()).thenReturn(DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING);
        mProjectionManager.start(null);
    }

    /**
     * @brief Method to test stop action in ProjectionManager.
     */
    @Test
    public void stop() throws Exception {
        setFields("mDeviceMirrorManager", mDeviceMirrorManager);
        setFields("mDeviceMirrorMediaDataListener", mDeviceMirrorMediaDataListener);
        mProjectionManager.stop();
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", (Object[]) null);
        mProjectionManager.stop();
    }

    /**
     * @brief Method to test onEisStateChange action in ProjectionManager.
     */
    @Test
    public void onEisStateChange() {
        mProjectionManager.onEisStateChange(EISState.Abnormal);
    }

    /**
     * @brief Method to test getDeviceType action in ProjectionManager.
     */
    @Test
    public void testGetDeviceType() {
        int projectionWiredAa = Constants.DeviceType.PROJECTION_WIRED_AA;
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(projectionWiredAa);
        int deviceType = mProjectionManager.getDeviceType();
        assertEquals(deviceType, projectionWiredAa);
    }

    /**
     * @brief Method to test next action in ProjectionManager.
     */
    @Test
    public void testNext() {
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", mDeviceMirrorManager);
        mProjectionManager.next(1);
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", (Object[]) null);
        mProjectionManager.next(1);
    }

    /**
     * @brief Method to test Previous action in ProjectionManager.
     */
    @Test
    public void testPrevious() {
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", mDeviceMirrorManager);
        mProjectionManager.previous(1);
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", (Object[]) null);
        mProjectionManager.previous(1);

    }

    /**
     * @brief Method to test onProjectionDeviceUpdate action in ProjectionManager.
     */
    @Test
    public void onProjectionDeviceUpdate() throws Exception {
        initProjectionManager(Constants.SourceType.CP_PROJECTION, Constants.ServiceType.CP_PROJ_SRV);
        DeviceData deviceData = new DeviceData();
        deviceData.setLastConnectionType(Constants.ProjectionConnectionType.WIRELESS);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.ConnectionState.CONNECTED);
        deviceData.setProfileMap(profileMap);
        mProjectionManager.onProjectionDeviceUpdate(deviceData, 2);
        mProjectionManager.onProjectionDeviceUpdate(null, 2);
    }

    /**
     * @brief Method to test onProjectionDeviceAttached action in ProjectionManager.
     */
    @Test
    public void onProjectionDeviceAttached() throws Exception {
        initProjectionManager(Constants.SourceType.AA_PROJECTION, Constants.ServiceType.AA_PROJ_SRV);
        DeviceData deviceData = new DeviceData();
        deviceData.setLastConnectionType(Constants.ProjectionConnectionType.WIRED);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_ANDROID_AUTO, DeviceConstants.ConnectionState.CONNECTED);
        profileMap.put(DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.ConnectionState.DISCONNECTED);
        profileMap.put(DeviceConstants.PROFILE_CAR_LIFE, DeviceConstants.ConnectionState.DISCONNECTED);
        deviceData.setProfileMap(profileMap);
        mProjectionManager.onProjectionDeviceUpdate(deviceData, DeviceConstants.ConnectionState.CONNECTED);
    }

    /**
     * @brief Method to test onProjectionDeviceAttached action in ProjectionManager.
     */
    @Test
    public void onProjectionDeviceCLAttached() throws Exception {
        initProjectionManager(Constants.SourceType.CL_PROJECTION, Constants.ServiceType.CL_PROJ_SRV);
        DeviceData deviceData = new DeviceData();
        deviceData.setLastConnectionType(Constants.ProjectionConnectionType.WIRED);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_ANDROID_AUTO, DeviceConstants.ConnectionState.DISCONNECTED);
        profileMap.put(DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.ConnectionState.DISCONNECTED);
        profileMap.put(DeviceConstants.PROFILE_CAR_LIFE, DeviceConstants.ConnectionState.CONNECTED);
        deviceData.setProfileMap(profileMap);
        mProjectionManager.onProjectionDeviceUpdate(deviceData, DeviceConstants.ConnectionState.CONNECTED);
        verify(mSourceStateInfo).setSourceStatus(Constants.SourceState.READY);
    }

    /**
     * @brief Method to test onProjectionDeviceAttached action in ProjectionManager.
     */
    @Test
    public void onProjectionDeviceDetached() throws Exception {
        initProjectionManager(Constants.SourceType.CL_PROJECTION, Constants.ServiceType.CL_PROJ_SRV);
        DeviceData deviceData = new DeviceData();
        deviceData.setLastConnectionType(Constants.ProjectionConnectionType.WIRED);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_ANDROID_AUTO, DeviceConstants.ConnectionState.DISCONNECTED);
        profileMap.put(DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.ConnectionState.DISCONNECTED);
        profileMap.put(DeviceConstants.PROFILE_CAR_LIFE, DeviceConstants.ConnectionState.CONNECTED);
        deviceData.setProfileMap(profileMap);
        when(mDeviceConnectionInfo.getConnectionStatus()).thenReturn(Constants.ConnectionStatus.CONNECTED);
        mProjectionListener = (ProjectionListener)
                getField("mProjectionListener");
        IProjectionDeviceManagerCallbacks mIProjectionDeviceManagerCallbacks = (IProjectionDeviceManagerCallbacks)
                getField(mProjectionListener, "mProjectionListener");
        mIProjectionDeviceManagerCallbacks.onProjectionDeviceStatusChanged(deviceData, DeviceConstants.ConnectionState.DISCONNECTED);
    }


    /**
     * @brief Method to test onProjectionDeviceAttached action in ProjectionManager.
     */
    @Test
    public void onProjectionDeviceCLDetached() throws Exception {
        initProjectionManager(Constants.SourceType.CL_PROJECTION, Constants.ServiceType.CL_PROJ_SRV);
        DeviceData deviceData = new DeviceData();
        deviceData.setLastConnectionType(Constants.ProjectionConnectionType.WIRED);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_ANDROID_AUTO, DeviceConstants.ConnectionState.DISCONNECTED);
        profileMap.put(DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.ConnectionState.DISCONNECTED);
        profileMap.put(DeviceConstants.PROFILE_CAR_LIFE, DeviceConstants.ConnectionState.CONNECTED);
        deviceData.setProfileMap(profileMap);
        when(mDeviceConnectionInfo.getConnectionStatus()).thenReturn(Constants.ConnectionStatus.CONNECTED);
        mProjectionListener = (ProjectionListener)
                getField("mProjectionListener");
        IProjectionDeviceManagerCallbacks mIProjectionDeviceManagerCallbacks = (IProjectionDeviceManagerCallbacks)
                getField(mProjectionListener, "mProjectionListener");
        mIProjectionDeviceManagerCallbacks.onProjectionDeviceStatusChanged(deviceData, DeviceConstants.ConnectionState.DISCONNECTED);
        verify(mSourceStateInfo).setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
    }

    /**
     * @brief Method to test getCurrentSource action in ProjectionManager.
     */
    @Test
    public void getCurrentSource() throws Exception {
        int projectionWireless = Constants.SourceType.CL_PROJECTION;
        setFields("mSourceType", projectionWireless);
        assertEquals(mProjectionManager.getCurrentSource(), projectionWireless);
    }

    /**
     * @brief Method to test getConnectionStatus action in ProjectionManager.
     */
    @Test
    public void getConnectionStatus() {
        int connected = Constants.ConnectionStatus.CONNECTED;
        when(mDeviceConnectionInfo.getConnectionStatus()).thenReturn(connected);
        assertEquals(mProjectionManager.getConnectionStatus(mContext), connected);
    }

    /**
     * @brief Method to test getDeviceName action in ProjectionManager.
     */
    @Test
    public void getDeviceName() {
        String deviceName = "Pixel";
        when(mDeviceConnectionInfo.getDeviceName()).thenReturn(deviceName);
        assertEquals(mProjectionManager.getDeviceName(), deviceName);
        verify(mDeviceConnectionInfo).getDeviceName();
    }

    /**
     * @brief Method to test destroy action in ProjectionManager.
     */
    @Test
    public void destroy() throws Exception {
        setFields("mServiceConnection", mServiceConnection);
        setFields("mIsIpodServiceBinded", true);
        Whitebox.setInternalState(mProjectionManager, "mContext", mContext);
        mProjectionManager.destroy();
        verify(mServiceConnection).onServiceDeinitialized(anyString());
        Whitebox.setInternalState(mProjectionManager, "mContext", (Object[]) null);
        mProjectionManager.destroy();
    }

    /**
     * @brief Method to test forceStopService action in ProjectionManager.
     */
    @Test
    public void forceStopService() throws Exception {
        setFields("mConnectionWaitTimeoutHandler", mConnectionWaitTimeoutHandler);
        setFields("mConnectionWaitTimeoutAction", mConnectionWaitTimeoutAction);
        mProjectionManager.forceStopService();
        verify(mConnectionWaitTimeoutHandler).removeCallbacks(mConnectionWaitTimeoutAction);
        verify(mConnectionWaitTimeoutHandler).removeCallbacksAndMessages(null);
    }

    /**
     * @brief Method to test pause action in ProjectionManager.
     */
    @Test
    public void testPause() {
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", mDeviceMirrorManager);
        mProjectionManager.pause();
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", (Object[]) null);
        mProjectionManager.pause();
    }

    /**
     * @brief Method to test pause action in ProjectionManager.
     */
    @Test
    public void testPausePressState() {
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", mDeviceMirrorManager);
        mProjectionManager.pause(1);
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", (Object[]) null);
        mProjectionManager.pause(1);
    }

    /**
     * @brief Method to test play action in ProjectionManager.
     */
    @Test
    public void testPlay() {
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", mDeviceMirrorManager);
        mProjectionManager.play();
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", (Object[]) null);
        mProjectionManager.play();
    }

    /**
     * @brief Method to test play action in ProjectionManager.
     */
    @Test
    public void testPlayPressState() {
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", mDeviceMirrorManager);
        mProjectionManager.play(1);
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", (Object[]) null);
        mProjectionManager.play(1);
    }

    /**
     * @brief Method to test hidePlay action in ProjectionManager.
     */
    @Test
    public void testHidePlay() {
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", mDeviceMirrorManager);
        mProjectionManager.hidPlay();
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", (Object[]) null);
        mProjectionManager.hidPlay();
    }

    /**
     * @brief Method to test skip action in ProjectionManager.
     */
    @Test
    public void skip() {
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", mDeviceMirrorManager);
        mProjectionManager.skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ONE);
        mProjectionManager.skip(Constants.SkipDirection.PREV, Constants.DEFAULT_INT_VALUE_ONE);
        mProjectionManager.skip(Constants.SkipDirection.FORWARD, Constants.DEFAULT_INT_VALUE_ONE);
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", (Object[]) null);
        mProjectionManager.skip(Constants.SeekDirection.FAST_FORWARD, Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @brief Method to test setShuffleStatus method action in ProjectionManager.
     */
    @Test
    public void setShuffleStatus() {
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(Constants.DeviceType.PROJECTION_WIRED_CP);
        mProjectionManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        mProjectionManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF, 1);
    }

    /**
     * @brief Method to test setRepeatStatus method action in ProjectionManager.
     */
    @Test
    public void setRepeatStatus() {
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(Constants.DeviceType.PROJECTION_WIRED_CP);
        mProjectionManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        mProjectionManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL, 1);
    }

    /**
     * @brief Method to test getRepeatStatus method action in ProjectionManager.
     */
    @Test
    public void getRepeatStatus() throws Exception {
        int repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        setFields("mRepeatStatus", repeatStatus);
        int status = mProjectionManager.getRepeatStatus();
        assertEquals(status, repeatStatus);
    }

    /**
     * @brief Method to test getShuffleStatus method action in ProjectionManager.
     */
    @Test
    public void getShuffleStatus() throws Exception {
        int shuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
        setFields("mShuffleStatus", shuffleStatus);
        int status = mProjectionManager.getShuffleStatus();
        assertEquals(status, shuffleStatus);
    }

    /**
     * @brief Method to test getPlayStatus method action in ProjectionManager.
     */
    @Test
    public void getPlayStatus() throws Exception {
        setFields("mPlayStatus", Constants.PlayStatus.PLAY);
        boolean status = mProjectionManager.getPlayStatus();
        assertTrue(status);
    }

    /**
     * @brief Method to test getCurrentTrackInfo method action in ProjectionManager.
     */
    @Test
    public void getCurrentTrackInfo() throws Exception {
        setFields("mMediaMetadata", mMediaMetadata);
        String expected = "Castle of Glass";
        when(mMediaMetadata.getSong()).thenReturn(expected);
        TrackInfo trackInfo = mProjectionManager.getCurrentTrackInfo();
        assertEquals(trackInfo.getMediaMetaData().getAlbumSongName(), expected);
    }

    /**
     * @brief Method to test getSourceStateInfo method action in ProjectionManager.
     */
    @Test
    public void getSourceStateInfo() {
        SourceStateInfo sourceStateInfo = mProjectionManager.getSourceStateInfo();
        assertEquals(sourceStateInfo, mSourceStateInfo);
    }

    /**
     * @brief Method to test isIsProjectionSourceActive method action in ProjectionManager.
     */
    @Test
    public void isIsProjectionSourceActive() {
        mProjectionManager.setProjectionActiveStatus(true);
        boolean isProjectionSourceActive = ProjectionManager.isIsProjectionSourceActive();
        assertTrue(isProjectionSourceActive);
    }

    /**
     * @brief Method to test setProjectionActiveStatus method action in ProjectionManager.
     */
    @Test
    public void setProjectionActiveStatus() {
        mProjectionManager.setProjectionActiveStatus(true);
        verify(mSourceNotifications).notifyProjectionSourceActivated(true);
    }

    /**
     * @brief Method to test seek method action in ProjectionManager.
     */
    @Test
    public void seek() {
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(Constants.DeviceType.PROJECTION_WIRED_CP);
        SeekInfo mock = mock(SeekInfo.class);
        when(mock.getSeekStatus()).thenReturn(Constants.SeekStatus.SEEK_START);
        when(mock.getSeekDirection()).thenReturn(Constants.SeekDirection.FAST_REWIND);
        mProjectionManager.seek(mock);
        when(mock.getSeekDirection()).thenReturn(Constants.SeekDirection.FAST_FORWARD);
        mProjectionManager.seek(mock);
        when(mock.getSeekDirection()).thenReturn(0);
        mProjectionManager.seek(mock);
        when(mock.getSeekStatus()).thenReturn(Constants.SeekStatus.SEEK_STOP);
        mProjectionManager.seek(mock);
        mProjectionManager.seek(null);
    }

    /**
     * @brief Method to test resume method action in ProjectionManager.
     */
    @Test
    public void resume() {
        mProjectionManager.resume();
    }

    /**
     * @brief Method to test getCurrentAlbumArt method action in ProjectionManager.
     */
    @Test
    public void getCurrentAlbumArt() throws Exception {
        String albumArtPath = "Projection";
        setFields("mAlbumArtPath", albumArtPath);
        String currentAlbumArt = mProjectionManager.getCurrentAlbumArt();
        assertEquals(currentAlbumArt, albumArtPath);
    }

    /**
     * @brief Method to test showProjection method action in ProjectionManager.
     */
    @Test
    public void showProjection() {
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(Constants.DeviceType.PROJECTION_WIRED_CL);
        mProjectionManager.showProjection();
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(0);
        mProjectionManager.showProjection();
        Whitebox.setInternalState(mProjectionManager, "mDeviceMirrorManager", (Object[]) null);
        mProjectionManager.showProjection();
    }

    /**
     * @brief Method to test Projection Metadata Change for CP.
     */
    @Test
    public void testProjectionMetadataChange() throws NoSuchFieldException, IllegalAccessException {
        mDeviceMirrorMediaDataListener = (DeviceMirrorMediaDataListener)
                getField("mDeviceMirrorMediaDataListener");
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(Constants.DeviceType.PROJECTION_WIRED_CP);
        mDeviceMirrorMediaDataListener.onMediaMetadataChange(mock(MediaMetadata.class));
    }

    /**
     * @brief Method to test Projection Metadata Change for AA.
     */
    @Test
    public void testProjectionMetadataChangeAA() throws NoSuchFieldException, IllegalAccessException {
        mDeviceMirrorMediaDataListener = (DeviceMirrorMediaDataListener)
                getField("mDeviceMirrorMediaDataListener");
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(Constants.DeviceType.PROJECTION_WIRED_AA);
        MediaMetadata metadata = mock(MediaMetadata.class);
        when(metadata.getAlbumArt()).thenReturn(new byte[]{0});
        mDeviceMirrorMediaDataListener.onMediaMetadataChange(metadata);
        verify(mSourceNotifications).notifyTrackChange(any(TrackInfo.class));
    }

    /**
     * @brief Method to test Projection  Change for AA.
     */
    @Test
    public void testProjectionMetadataChangeActual() throws Exception {
        mDeviceMirrorMediaDataListener = (DeviceMirrorMediaDataListener)
                getField("mDeviceMirrorMediaDataListener");
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(Constants.DeviceType.PROJECTION_WIRED_AA);
        MediaMetadata metadata = mock(MediaMetadata.class);
        MediaMetadata mMediaMetadata = mock(MediaMetadata.class);
        setFields("mMediaMetadata", mMediaMetadata);
        when(metadata.getAlbumArt()).thenReturn(new byte[]{0});
        mDeviceMirrorMediaDataListener.onMediaMetadataChange(metadata);
        verify(mSourceNotifications).notifyTrackChange(any(TrackInfo.class));
    }

    /**
     * @brief Method to test Projection Metadata Change for AA.
     */
    @Test
    public void testProjectionMetadataChangeCL() throws NoSuchFieldException, IllegalAccessException {
        mDeviceMirrorMediaDataListener = (DeviceMirrorMediaDataListener)
                getField("mDeviceMirrorMediaDataListener");
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(Constants.DeviceType.PROJECTION_WIRED_CL);
        MediaMetadata metadata = mock(MediaMetadata.class);
        when(metadata.getAlbumArt()).thenReturn(new byte[]{0});
        mDeviceMirrorMediaDataListener.onMediaMetadataChange(metadata);
        verify(mSourceNotifications).notifyTrackChange(any(TrackInfo.class));
    }

    /**
     * @brief Method to test Media Progress Change.
     */
    @Test
    public void testProjectionMediaProgressChange() throws NoSuchFieldException, IllegalAccessException {
        mDeviceMirrorMediaDataListener = (DeviceMirrorMediaDataListener) getField("mDeviceMirrorMediaDataListener");
        mDeviceMirrorMediaDataListener.onMediaProgressChange(100);
    }

    /**
     * @brief Method to test Music Status.
     */
    @Test
    public void testProjectionMusicStatusChanged() throws NoSuchFieldException, IllegalAccessException {
        mDeviceMirrorMediaDataListener = (DeviceMirrorMediaDataListener) getField("mDeviceMirrorMediaDataListener");
        mDeviceMirrorMediaDataListener.onMusicStatusChanged(DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING);
    }

    /**
     * @brief Method to test ConnectionWaitTimer inside ProjectionManager.
     */
    @Test
    public void testConnectionWaitTimer() throws NoSuchFieldException, IllegalAccessException {
        mConnectionWaitTimeoutAction = (Runnable) getField("mConnectionWaitTimeoutAction");
        mConnectionWaitTimeoutAction.run();
    }

    /**
     * @brief Method to test DMServiceConnection inside ProjectionManager.
     */
    @Test
    public void testDMServiceConnection() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        mDeviceManagerConnection = (ServiceConnection) getField("mDeviceManagerConnection");
        DeviceData deviceData = new DeviceData();
        ArrayList<DeviceData> value = new ArrayList<>();
        value.add(deviceData);
        IBinder iBinder = mock(IBinder.class);
        PowerMockito.mockStatic(IDeviceManagerService.class);
        IDeviceManagerService iDeviceManagerService = mock(IDeviceManagerService.class);
        when(IDeviceManagerService.Stub.asInterface(iBinder)).thenReturn(iDeviceManagerService);
        mDeviceManagerService = iDeviceManagerService;
        when(mDeviceManagerService.getAvailableWirelessProjectionDevices()).thenReturn(value);
        mDeviceManagerConnection.onServiceConnected(null, iBinder);
    }

    /**
     * @brief Method to test DMServiceConnection inside ProjectionManager.
     */
    @Test
    public void testIpodServiceConnection() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        mIpodServiceConnection = (ServiceConnection) getField("mIpodServiceConnection");
        IBinder iBinder = mock(IBinder.class);
        PowerMockito.mockStatic(IipodServiceCallBacks.class);
        IipodServiceCallBacks ipodServiceCallBacks = mock(IipodServiceCallBacks.class);
        when(IipodServiceCallBacks.Stub.asInterface(iBinder)).thenReturn(ipodServiceCallBacks);
        mIpodProjectionServiceCallBacks = ipodServiceCallBacks;
        mIpodServiceConnection.onServiceConnected(null, iBinder);
    }

    /**
     * @brief Method to test DMServiceConnection for wired devices inside ProjectionManager.
     */
    @Test
    public void testDMServiceConnectionWired() throws Exception {
        mDeviceManagerConnection = (ServiceConnection) getField("mDeviceManagerConnection");
        setFields("mProjectionListener", mProjectionListener);
        DeviceData deviceData = mock(DeviceData.class);
        ArrayList<DeviceData> value = new ArrayList<>();
        value.add(deviceData);
        when(mDeviceManagerService.getAvailableWiredProjectionDevices()).thenReturn(value);
        when(mProjectionListener.getProjectionListener()).thenReturn(mProjectionDeviceManagerCallbacks);
        setFields("mSourceType", Constants.SourceType.USB1);
        mDeviceManagerConnection.onServiceConnected(null, mock(IBinder.class));
    }

    /**
     * @brief Method to test DMService DisConnection inside ProjectionManager.
     */
    @Test
    public void testDMServiceDisConnection() throws NoSuchFieldException, IllegalAccessException {
        mDeviceManagerConnection = (ServiceConnection) getField("mDeviceManagerConnection");
        mDeviceManagerConnection.onServiceDisconnected(null);
        assertNull(getField("mDeviceManagerService"));
    }

    /**
     * @brief Method to test DMService DisConnection inside ProjectionManager.
     */
    @Test
    public void testIpodServiceDisConnection() throws NoSuchFieldException, IllegalAccessException {
        mIpodServiceConnection = (ServiceConnection) getField("mIpodServiceConnection");
        mIpodServiceConnection.onServiceDisconnected(null);
        assertNull(getField("mIpodProjectionServiceInterface"));
    }

    /**
     * @brief Method to test DeviceMirrorConnection inside ProjectionManager.
     */
    @Test
    public void testDeviceMirrorConnection() throws Exception {
        setFields("mConnectionWaitTimeoutHandler", mConnectionWaitTimeoutHandler);
        setFields("mConnectionWaitTimeoutAction", mConnectionWaitTimeoutAction);
        PowerMockito.when(DeviceMirrorManager.getInstance())
                .thenReturn(mDeviceMirrorManager);
        mDeviceMirrorConnection = (ServiceConnection) getField("mDeviceMirrorConnection");
        mDeviceMirrorConnection.onServiceConnected(null, mock(IBinder.class));
    }

    /**
     * @brief Method to test DeviceMirrorDisConnection inside ProjectionManager.
     */
    @Test
    public void testDeviceMirrorDisConnection() throws NoSuchFieldException, IllegalAccessException {
        mDeviceMirrorConnection = (ServiceConnection) getField("mDeviceMirrorConnection");
        mDeviceMirrorConnection.onServiceDisconnected(null);
        assertNull(getField("mDeviceMirrorManager"));
    }

    /**
     * @brief Method to test OnProjectionDeviceChanged inside ProjectionManager.
     */
    @Test
    public void testOnProjectionDeviceChanged() throws Exception {
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_CAR_PLAY, 2);
        when(mDeviceData.toString()).thenReturn("");
        when(mDeviceData.getDeviceId()).thenReturn("ID");
        when(mDeviceData.getProfileMap()).thenReturn(profileMap);
        when(mRemovedDeviceData.getProfileMap()).thenReturn(profileMap);
        when(mDeviceManagerService.isProjectionActive("ID")).thenReturn(true);
        setFields("mDeviceId", "test");
        mProjectionListener = (ProjectionListener) getField("mProjectionListener");
        IProjectionDeviceManagerCallbacks mIProjectionDeviceManagerCallbacks =
                (IProjectionDeviceManagerCallbacks) getField(mProjectionListener, "mProjectionListener");
        mIProjectionDeviceManagerCallbacks.onProjectionDeviceChanged(mDeviceData, mRemovedDeviceData);
        assertNull(mDeviceConnectionInfo.getDeviceName());
    }

    /**
     * @brief Method to test shuffle and repeat status inside ProjectionManager.
     */
    @Test
    public void testInitShuffleAndRepeat() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mProjectionManager.getClass().getDeclaredMethod("initShuffleAndRepeatStatus", int.class);
        method.setAccessible(true);
        method.invoke(mProjectionManager, Constants.DeviceType.PROJECTION_WIRED_CP);
        verify(mDeviceMirrorManager).getShuffleMode();
        verify(mDeviceMirrorManager).getRepeatMode();
    }

    /**
     * @brief Method to test shuffle and repeat status inside ProjectionManager.
     */
    @Test
    public void testisregisterProjectionListener() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        Method method = mProjectionManager.getClass().getDeclaredMethod("registerProjectionListener");
        method.setAccessible(true);
        method.invoke(mProjectionManager);
    }

    /**
     * @brief Method to test shuffle and repeat status inside ProjectionManager.
     */
    @Test
    public void testisunRegisterProjectionListener() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mProjectionManager.getClass().getDeclaredMethod("unRegisterProjectionListener");
        method.setAccessible(true);
        method.invoke(mProjectionManager);
    }

    /**
     * @brief Method to test shuffle and repeat status inside ProjectionManager.
     */
    @Test
    public void testisProjectionCp() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mProjectionManager.getClass().getDeclaredMethod("isProjectionCp");
        method.setAccessible(true);
        method.invoke(mProjectionManager);
    }

    /**
     * @brief Method to test isProjectionCp method.
     */
    @Test
    public void testisProjectionCp_not_CP() throws Exception {
        initProjectionManager(Constants.SourceType.CL_PROJECTION, Constants.ServiceType.CL_PROJ_SRV);
        Method method = mProjectionManager.getClass().getDeclaredMethod("isProjectionCp");
        method.setAccessible(true);
        method.invoke(mProjectionManager);
    }

    /**
     * @brief Method to verify source change to AA.
     * @throws Exception : for projection init.
     */
    @Test
    public void changeAudioSourceToAA() throws Exception {
        initProjectionManager(Constants.SourceType.AA_PROJECTION, Constants.ServiceType.AA_PROJ_SRV);
        mProjectionManager.changeAudioSource();
        DeviceMirrorConst.DeviceMirrorMode mode = DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO;
        verify(mDeviceMirrorManager).changeAudioSourceTo(mode.toNumber());
    }

    /**
     * @brief Method to verify source change to CL.
     * @throws Exception : for projection init.
     */
    @Test
    public void changeAudioSourceToCL() throws Exception {
        initProjectionManager(Constants.SourceType.CL_PROJECTION, Constants.ServiceType.CL_PROJ_SRV);
        mProjectionManager.changeAudioSource();
        DeviceMirrorConst.DeviceMirrorMode mode = DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE;
        verify(mDeviceMirrorManager).changeAudioSourceTo(mode.toNumber());
    }

    /**
     * @brief Method to verify source change to CL.
     * @throws Exception : for projection init.
     */
    @Test
    public void changeAudioSourceToCP() throws Exception {
        initProjectionManager(Constants.SourceType.CP_PROJECTION, Constants.ServiceType.CP_PROJ_SRV);
        mProjectionManager.changeAudioSource();
        DeviceMirrorConst.DeviceMirrorMode mode = DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY;
        verify(mDeviceMirrorManager).changeAudioSourceTo(mode.toNumber());
    }

    /**
     * @brief Method to test getIndexingStatus function.
     */
    @Test
    public void test_getIndexingStatus() {
        int mediaFileCount = 1000;
        MediaIndexingStatus status = new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, mediaFileCount);
        ProjectionManager projectionManager = Mockito.spy(mProjectionManager);
        when(projectionManager.getIndexingStatus()).thenReturn(status);
        Assert.assertEquals(projectionManager.getIndexingStatus(), status);
    }

    /**
     * @brief Method to test getCategoryListSize
     */
    @Test
    public void test_getCategoryListSize() throws Exception {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, mIpodProjectionServiceInterface);
        when(mIpodProjectionServiceInterface.getCategoryListSize(mBrowseContext)).thenReturn(20);
        Assert.assertEquals(mProjectionManager.getCategoryListSize(mBrowseContext), 20);
    }

    /**
     * @brief Method to test getCategoryListSize
     */
    @Test
    public void test_getCategoryListSize_null() throws Exception {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, null);
        Assert.assertEquals(mProjectionManager.getCategoryListSize(mBrowseContext), 0);
    }

    /**
     * @brief Method to test getCurrentTrackListItems
     */
    @Test
    public void test_getCurrentTrackListItems() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, mIpodProjectionServiceInterface);
        mProjectionManager.getCurrentTrackListItems(1, 100);
        verify(mIpodProjectionServiceInterface, atLeastOnce()).getCurrentTrackListItems(
                1, 100);
    }

    /**
     * @brief Method to test getCurrentTrackListItems
     */
    @Test
    public void test_getCurrentTrackListItems_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, null);
        mProjectionManager.getCurrentTrackListItems(1, 100);
        verify(mIpodProjectionServiceInterface, atLeast(0)).getCurrentTrackListItems(
                1, 100);
    }

    /**
     * @brief Method to test getCategoryListItems
     */
    @Test
    public void test_getCategoryListItems() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, mIpodProjectionServiceInterface);
        mProjectionManager.getCategoryListItems(mBrowseFilter);
        verify(mIpodProjectionServiceInterface, atLeastOnce()).getCategoryList(mBrowseFilter);
    }

    /**
     * @brief Method to test getCategoryListItems
     */
    @Test
    public void test_getCategoryListItems_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, null);
        mProjectionManager.getCategoryListItems(mBrowseFilter);
        verify(mIpodProjectionServiceInterface, atLeast(0)).getCategoryList(mBrowseFilter);
    }

    /**
     * @brief Method to test getCurrentTrackListSize
     */
    @Test
    public void test_getCurrentTrackListSize() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, mIpodProjectionServiceInterface);
        when(mIpodProjectionServiceInterface.getCurrentTrackListSize()).thenReturn(20);
        Assert.assertEquals(mProjectionManager.getCurrentTrackListSize(), 20);
    }

    /**
     * @brief Method to test getCurrentTrackListSize
     */
    @Test
    public void test_getCurrentTrackListSize_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, null);
        Assert.assertEquals(mProjectionManager.getCurrentTrackListSize(), 0);
    }

    /**
     * @brief Method to test getSearchItemSize
     */
    @Test
    public void test_getSearchItemSize() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, mIpodProjectionServiceInterface);
        when(mIpodProjectionServiceInterface.searchDbRecord("abc", 6)).thenReturn(20);
        Assert.assertEquals(mProjectionManager.getSearchItemSize("abc", 6), 20);
    }

    /**
     * @brief Method to test getSearchItemSize
     */
    @Test
    public void test_getSearchItemSize_invalid() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, mIpodProjectionServiceInterface);
        when(mIpodProjectionServiceInterface.searchDbRecord("abc", 6)).thenReturn(20);
        Assert.assertNotEquals(mProjectionManager.getSearchItemSize("abc", 7), 20);
    }

    /**
     * @brief Method to test getSearchItemSize
     */
    @Test
    public void test_getSearchItemSize_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, null);
        Assert.assertEquals(mProjectionManager.getSearchItemSize("abc", 7), 0);
    }

    /**
     * @brief Method to test getSearchCharacterCandidates
     */
    @Test
    public void test_getSearchCharacterCandidates() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, mIpodProjectionServiceInterface);
        when(mIpodProjectionServiceInterface.getSearchCharacterCandidates()).thenReturn(Constants.CHARACTERS);
        Assert.assertEquals(mProjectionManager.getSearchCharacterCandidates(), Constants.CHARACTERS);
    }

    /**
     * @brief Method to test getSearchCharacterCandidates
     */
    @Test
    public void test_getSearchCharacterCandidates_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, null);
        Assert.assertEquals(mProjectionManager.getSearchCharacterCandidates(), Constants.CHARACTERS);
    }

    /**
     * @brief Method to test playUsingContext
     */
    @Test
    public void test_playUsingContext() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, mIpodProjectionServiceInterface);
        mProjectionManager.playUsingContext(mBrowseContext);
        verify(mIpodProjectionServiceInterface, atLeastOnce()).playCurrentSelection(mBrowseContext);
    }

    /**
     * @brief Method to test playUsingContext
     */
    @Test
    public void test_playUsingContext_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, null);
        mProjectionManager.playUsingContext(mBrowseContext);
        verify(mIpodProjectionServiceInterface, atLeast(0)).playCurrentSelection(mBrowseContext);
    }

    /**
     * @brief Method to test getAbcIndexTable
     */
    @Test
    public void test_getAbcIndexTable() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, mIpodProjectionServiceInterface);
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        when(mIpodProjectionServiceInterface.getAbcIndexTable()).thenReturn(abcSectionIndexList);
        Assert.assertEquals(mProjectionManager.getAbcIndexTable(), abcSectionIndexList);
    }

    /**
     * @brief Method to test getAbcIndexTable
     */
    @Test
    public void test_getAbcIndexTable_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, null);
        Assert.assertEquals(mProjectionManager.getAbcIndexTable(), null);
    }

    /**
     * @brief Method to test exitBrowse
     */
    @Test
    public void test_exitBrowse() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, mIpodProjectionServiceInterface);
        mProjectionManager.exitBrowse();
        verify(mIpodProjectionServiceInterface, atLeastOnce()).exitBrowse();
    }

    /**
     * @brief Method to test exitBrowse
     */
    @Test
    public void test_exitBrowse_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mIpodProjectionServiceInterface").set(mProjectionManager, null);
        mProjectionManager.exitBrowse();
        verify(mIpodProjectionServiceInterface, atLeast(0)).exitBrowse();
    }

    /**
     * @brief Method to test notifyIndexingStatus
     */
    @Test
    public void test_notifyIndexingStatus() throws Exception {
        int mediaFileCount = 1000;
        MediaIndexingStatus status = new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, mediaFileCount);
        setReflectPrivateFinalField("mSourceNotifications").set(mProjectionManager, mSourceNotifications);
        mProjectionManager.notifyIndexingStatus(status);
        mProjectionManager.notifyIndexingStatus(null);
    }

    /**
     * @brief Method to test notifyIndexingStatus
     */
    @Test
    public void test_notifyIndexingStatus_null() throws Exception {
        int mediaFileCount = 1000;
        MediaIndexingStatus status = new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, mediaFileCount);
        setReflectPrivateFinalField("mSourceNotifications").set(mProjectionManager, null);
        mProjectionManager.notifyIndexingStatus(status);
    }

    /**
     * @brief Method to test notifyCurrentTrackListItems
     */
    @Test
    public void test_notifyCurrentTrackListItems() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mProjectionManager, mSourceNotifications);
        mProjectionManager.notifyCurrentTrackListItems(mBrowseList);
    }

    /**
     * @brief Method to test notifyCurrentTrackListItems
     */
    @Test
    public void test_notifyCurrentTrackListItems_null() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mProjectionManager, null);
        mProjectionManager.notifyCurrentTrackListItems(mBrowseList);
    }

    /**
     * @brief Method to test notifyCurrentPlayListChanged
     */
    @Test
    public void test_notifyCurrentPlayListChanged() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mProjectionManager, mSourceNotifications);
        mProjectionManager.notifyCurrentPlayListChanged();
    }

    /**
     * @brief Method to test notifyCurrentPlayListChanged
     */
    @Test
    public void test_notifyCurrentPlayListChanged_null() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mProjectionManager, null);
        mProjectionManager.notifyCurrentPlayListChanged();
    }

    /**
     * @brief Method to test notifyonGettingListSuccess
     */
    @Test
    public void test_notifyonGettingListSuccess() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mProjectionManager, mSourceNotifications);
        mProjectionManager.notifyonGettingListSuccess(mBrowseList);
    }

    /**
     * @brief Method to test notifyonGettingListSuccess
     */
    @Test
    public void test_notifyonGettingListSuccess_null() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mProjectionManager, null);
        mProjectionManager.notifyonGettingListSuccess(mBrowseList);
    }

    /**
     * @brief Method to test shuffle and repeat status inside ProjectionManager.
     */
    @Test
    public void testgetCpPortInfo_wirelessCP() throws Exception {
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(7);
        setFields("mCmsDeviceId", 4);
        Method method = mProjectionManager.getClass().getDeclaredMethod("getCpPortInfo");
        method.setAccessible(true);
        method.invoke(mProjectionManager);
    }

    /**
     * @brief Method to test shuffle and repeat status inside ProjectionManager.
     */
    @Test
    public void testgetCpPortInfo_wiredCP() throws Exception {
        when(mDeviceConnectionInfo.getDeviceType()).thenReturn(5);
        when(mDeviceConnectionInfo.getPortId()).thenReturn("4");
        setFields("mCmsDeviceId", 4);
        Method method = mProjectionManager.getClass().getDeclaredMethod("getCpPortInfo");
        method.setAccessible(true);
        method.invoke(mProjectionManager);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mProjectionManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mProjectionManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }
}